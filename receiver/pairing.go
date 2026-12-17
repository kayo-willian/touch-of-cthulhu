// SPDX-License-Identifier: GPL-3.0-only
package main

import (
	"crypto/hmac"
	"crypto/rand"
	"crypto/sha256"
	"crypto/subtle"
	"crypto/tls"
	"encoding/binary"
	"errors"
	"fmt"
	"io"
	"math/big"
	"net"
	"os"
	"time"
)

const (
	pinPacketSize    = 54
	mobilePacketSize = pinPacketSize + 1
	mousePacketSize  = mobilePacketSize + 9
	pinBodySize      = 22
	pinACKSize       = 44
	pinACKBodySize   = 12
	pinWindow        = 120 * time.Second
	pinAttempts      = 5
)

const pinRequestMagic = "TCP1"
const pinInputMagic = "TOC1"
const pinACKMagic = "TOCA"

type pinSession struct {
	key [32]byte
	ip  net.IP
}

func newPIN() (string, error) {
	n, err := rand.Int(rand.Reader, big.NewInt(1000000))
	if err != nil {
		return "", err
	}
	return fmt.Sprintf("%06d", n.Int64()), nil
}

// The caller must have authenticated the TLS server out of band on the client.
// This function only authenticates the client's short PIN inside that channel.
// Expired requests receive a rejection before any session key is generated.
func exchangePIN(conn io.ReadWriter, pin string, expires time.Time, mode string) ([32]byte, bool, error) {
	var key [32]byte
	var request [10]byte
	if _, err := io.ReadFull(conn, request[:]); err != nil {
		return key, false, err
	}
	validPIN := string(request[:4]) == mode &&
		subtle.ConstantTimeCompare(request[4:], []byte(pin)) == 1 &&
		time.Now().Before(expires)
	if !validPIN {
		_, err := conn.Write([]byte{0})
		return key, false, err
	}
	if _, err := rand.Read(key[:]); err != nil {
		return key, false, err
	}
	var response [33]byte
	response[0] = 1
	copy(response[1:], key[:])
	n, err := conn.Write(response[:])
	if err != nil {
		return [32]byte{}, false, err
	}
	if n != len(response) {
		return [32]byte{}, false, io.ErrShortWrite
	}
	return key, true, nil
}

// One active attempt at a time. Every accepted connection consumes an attempt,
// including malformed or failed TLS handshakes. No unbounded goroutines/state.
func earlier(a, b time.Time) time.Time {
	if a.Before(b) {
		return a
	}
	return b
}

func awaitPIN(listener *net.TCPListener, config *tls.Config, stop <-chan os.Signal, mode string) (pinSession, error) {
	pin, err := newPIN()
	if err != nil {
		return pinSession{}, err
	}
	expires := time.Now().Add(pinWindow)
	fmt.Printf("Pairing PIN: %s (valid for 120 seconds, 5 attempts)\n", pin)
	return acceptPIN(listener, config, stop, pin, expires, pinAttempts, mode)
}

func acceptPIN(listener *net.TCPListener, config *tls.Config, stop <-chan os.Signal, pin string, expires time.Time, maxAttempts int, mode string) (pinSession, error) {
	for attempts := 0; attempts < maxAttempts && time.Now().Before(expires); {
		select {
		case <-stop:
			return pinSession{}, errors.New("pairing canceled")
		default:
		}
		if err := listener.SetDeadline(earlier(expires, time.Now().Add(200*time.Millisecond))); err != nil {
			return pinSession{}, err
		}
		raw, err := listener.AcceptTCP()
		if err != nil {
			if ne, ok := err.(net.Error); ok && ne.Timeout() {
				continue
			}
			return pinSession{}, err
		}
		attempts++
		ip := append(net.IP(nil), raw.RemoteAddr().(*net.TCPAddr).IP...)
		// A slow or idle peer must not extend the PIN lifetime.
		if err := raw.SetDeadline(earlier(expires, time.Now().Add(5*time.Second))); err != nil {
			raw.Close()
			return pinSession{}, err
		}
		conn := tls.Server(raw, config)
		key, ok, err := exchangePIN(conn, pin, expires, mode)
		// Close the underlying socket rather than waiting for TLS close_notify.
		raw.Close()
		if err == nil && ok {
			return pinSession{key: key, ip: ip}, nil
		}
		fmt.Printf("Pairing attempt rejected (%d/%d)\n", attempts, maxAttempts)
	}
	return pinSession{}, errors.New("pairing window closed; restart receiver for a fresh PIN")
}

// TOC2 adds one authenticated slot byte after the TOC1 button mask.
// Only the session key, not the PIN, authenticates these packets. Input is
// authenticated, not encrypted. No wrap or zero sequence is accepted.
func decodePIN(packet []byte, key [32]byte, mode string) (uint64, state, bool) {
	size, magic := pinPacketSize, pinInputMagic
	switch mode {
	case pinRequestMagic:
	case "TCP2":
		size, magic = mobilePacketSize, "TOC2"
	case "TCP3":
		size, magic = mousePacketSize, "TOC3"
	default:
		return 0, state{}, false
	}
	if len(packet) != size || string(packet[:4]) != magic {
		return 0, state{}, false
	}
	mac := hmac.New(sha256.New, key[:])
	body := size - sha256.Size
	mac.Write(packet[:body])
	if !hmac.Equal(packet[body:], mac.Sum(nil)) {
		return 0, state{}, false
	}
	seq := binary.BigEndian.Uint64(packet[4:12])
	var next state
	for i := range next.axes {
		next.axes[i] = int32(int16(binary.BigEndian.Uint16(packet[12+2*i:])))
	}
	next.buttons = binary.BigEndian.Uint16(packet[20:22])
	if mode != pinRequestMagic {
		next.slot = packet[22]
		if mode == "TCP3" {
			next.mouse = packet[31]
			if next.mouse > 3 || next.mouse != 0 && next.combat() {
				return 0, state{}, false
			}
			next.x = int32(binary.BigEndian.Uint32(packet[23:27]))
			next.y = int32(binary.BigEndian.Uint32(packet[27:31]))
		}
		return seq, next, seq != 0 && next.slot <= 10
	}
	return seq, next, seq != 0 && next.buttons&^7 == 0
}

// TOCA || uint64 confirmed sequence || HMAC-SHA256 over both fields.
func encodePINACK(seq uint64, key [32]byte) []byte {
	packet := make([]byte, pinACKSize)
	copy(packet[:4], pinACKMagic)
	binary.BigEndian.PutUint64(packet[4:12], seq)
	mac := hmac.New(sha256.New, key[:])
	mac.Write(packet[:pinACKBodySize])
	copy(packet[pinACKBodySize:], mac.Sum(nil))
	return packet
}

// Authenticated UDP receiver state. The first accepted datagram must be
// neutral and fixes the source port; later packets need a strictly increasing
// sequence from the same session IP and port.
type pinReceiver struct {
	mode    string
	x, y    int32 // cumulative mouse counts in this session
	session pinSession
	peer    *net.UDPAddr
	seq     uint64
	last    time.Time
}

func (r *pinReceiver) accept(from *net.UDPAddr, packet []byte, now time.Time) (state, uint64, bool) {
	if from == nil || !r.session.ip.Equal(from.IP) {
		return state{}, 0, false
	}
	if r.peer != nil && r.peer.Port != from.Port {
		return state{}, 0, false
	}
	seq, next, ok := decodePIN(packet, r.session.key, r.mode)
	if !ok || seq <= r.seq {
		return state{}, 0, false
	}
	first := r.peer == nil
	if first {
		if next != (state{}) {
			return state{}, 0, false
		}
		r.peer = &net.UDPAddr{IP: append(net.IP(nil), from.IP...), Port: from.Port, Zone: from.Zone}
	}
	if r.mode == "TCP3" && !first {
		// Signed subtraction handles a wrapping 32-bit count. Only advance
		// the baseline after authentication, sequence and range validation.
		dx, dy := next.x-r.x, next.y-r.y
		elapsed := now.Sub(r.last)
		if elapsed >= pinSessionLimit {
			return state{}, 0, false
		}
		if elapsed >= udpWatchdog {
			if next.mouse != 0 || next.combat() {
				return state{}, 0, false
			}
			dx, dy = 0, 0
		}
		if dx < -4096 || dx > 4096 || dy < -4096 || dy > 4096 {
			return state{}, 0, false
		}
		r.x, r.y = next.x, next.y
		if next.combat() {
			dx, dy = 0, 0
		}
		next.x, next.y = dx, dy
	}
	r.seq = seq
	r.last = now
	return next, seq, true
}
