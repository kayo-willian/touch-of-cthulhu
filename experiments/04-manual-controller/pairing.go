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
	pinPacketSize = 54
	pinBodySize   = 22
	pinWindow     = 120 * time.Second
	pinAttempts   = 5
)

const pinRequestMagic = "TCP1"
const pinInputMagic = "TOC1"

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
func exchangePIN(conn io.ReadWriter, pin string) ([32]byte, bool, error) {
	var key [32]byte
	var request [10]byte
	if _, err := io.ReadFull(conn, request[:]); err != nil {
		return key, false, err
	}
	if string(request[:4]) != pinRequestMagic ||
		subtle.ConstantTimeCompare(request[4:], []byte(pin)) != 1 {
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

func awaitPIN(listener *net.TCPListener, config *tls.Config, stop <-chan os.Signal) (pinSession, error) {
	pin, err := newPIN()
	if err != nil {
		return pinSession{}, err
	}
	expires := time.Now().Add(pinWindow)
	fmt.Printf("Pairing PIN: %s (valid for 120 seconds, 5 attempts)\n", pin)
	return acceptPIN(listener, config, stop, pin, expires, pinAttempts)
}

func acceptPIN(listener *net.TCPListener, config *tls.Config, stop <-chan os.Signal, pin string, expires time.Time, maxAttempts int) (pinSession, error) {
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
		key, ok, err := exchangePIN(conn, pin)
		// Close the underlying socket rather than waiting for TLS close_notify.
		raw.Close()
		if err == nil && ok && time.Now().Before(expires) {
			return pinSession{key: key, ip: ip}, nil
		}
		fmt.Printf("Pairing attempt rejected (%d/%d)\n", attempts, maxAttempts)
	}
	return pinSession{}, errors.New("pairing window closed; restart receiver for a fresh PIN")
}

// TOC1 || uint64 sequence || 4 x int16 axes || uint16 buttons || HMAC-SHA256.
// Only the session key, not the PIN, authenticates these packets. Input is
// authenticated, not encrypted. No wrap or zero sequence is accepted.
func decodePIN(packet []byte, key [32]byte) (uint64, state, bool) {
	if len(packet) != pinPacketSize || string(packet[:4]) != pinInputMagic {
		return 0, state{}, false
	}
	mac := hmac.New(sha256.New, key[:])
	mac.Write(packet[:pinBodySize])
	if !hmac.Equal(packet[pinBodySize:], mac.Sum(nil)) {
		return 0, state{}, false
	}
	seq := binary.BigEndian.Uint64(packet[4:12])
	var next state
	for i := range next.axes {
		next.axes[i] = int32(int16(binary.BigEndian.Uint16(packet[12+2*i:])))
	}
	next.buttons = binary.BigEndian.Uint16(packet[20:22])
	return seq, next, seq != 0 && next.buttons&^7 == 0
}
