// SPDX-License-Identifier: GPL-3.0-only
package main

import (
	"bytes"
	"crypto/ecdsa"
	"crypto/elliptic"
	"crypto/hmac"
	"crypto/rand"
	"crypto/sha256"
	"crypto/tls"
	"crypto/x509"
	"encoding/binary"
	"encoding/hex"
	"io"
	"math/big"
	"net"
	"os"
	"testing"
	"time"
)

func TestPINPacket(t *testing.T) {
	src, err := os.ReadFile("testdata/pin-state.hex")
	if err != nil {
		t.Fatal(err)
	}
	packet, err := hex.DecodeString(string(bytes.TrimSpace(src)))
	if err != nil {
		t.Fatal(err)
	}
	var key [32]byte
	for i := range key {
		key[i] = byte(i)
	}
	seq, got, ok := decodePIN(packet, key, pinRequestMagic)
	want := state{axes: [4]int32{-32768, 32767, -1, 0x1234}, buttons: 7}
	if !ok || seq != 0x0102030405060708 || got != want {
		t.Fatalf("decode: %v %x %+v", ok, seq, got)
	}
	for i := range packet {
		bad := bytes.Clone(packet)
		bad[i] ^= 1
		if _, _, ok := decodePIN(bad, key, pinRequestMagic); ok {
			t.Fatalf("accepted mutation at %d", i)
		}
	}
	for _, bad := range [][]byte{nil, packet[:30], packet[:53], append(bytes.Clone(packet), 0)} {
		if _, _, ok := decodePIN(bad, key, pinRequestMagic); ok {
			t.Fatal("accepted invalid length")
		}
	}
	for _, idx := range []int{4, 20} {
		bad := bytes.Clone(packet)
		if idx == 4 {
			clear(bad[4:12])
		} else {
			bad[20] = 0x80
		}
		mac := hmac.New(sha256.New, key[:])
		mac.Write(bad[:pinBodySize])
		copy(bad[pinBodySize:], mac.Sum(nil))
		if _, _, ok := decodePIN(bad, key, pinRequestMagic); ok {
			t.Fatal("accepted authenticated invalid state")
		}
	}
	key[0] ^= 1
	if _, _, ok := decodePIN(packet, key, pinRequestMagic); ok {
		t.Fatal("accepted incorrect key")
	}
}

func TestPINExchange(t *testing.T) {
	expires := time.Now().Add(time.Second)
	for _, request := range []string{"TCP1000042", "TCP1000043", "BAD1000042", "TCP1"} {
		buf := bytes.NewBufferString(request)
		key, ok, err := exchangePIN(buf, "000042", expires, pinRequestMagic)
		if request == "TCP1000042" {
			if err != nil || !ok || !bytes.Equal(buf.Bytes(), append([]byte{1}, key[:]...)) {
				t.Fatal("valid PIN failed")
			}
		} else if ok || (len(request) == 10 && !bytes.Equal(buf.Bytes(), []byte{0})) {
			t.Fatal("invalid PIN accepted")
		}
	}
	buf := bytes.NewBufferString("TCP1000042")
	if _, ok, err := exchangePIN(buf, "000042", time.Now().Add(-time.Second), pinRequestMagic); err != nil || ok || !bytes.Equal(buf.Bytes(), []byte{0}) {
		t.Fatal("expired PIN emitted a session key")
	}
}

func buildPINPacket(seq uint64, next state, key [32]byte) []byte {
	packet := make([]byte, pinPacketSize)
	copy(packet[:4], pinInputMagic)
	binary.BigEndian.PutUint64(packet[4:12], seq)
	for i, axis := range next.axes {
		binary.BigEndian.PutUint16(packet[12+2*i:], uint16(int16(axis)))
	}
	binary.BigEndian.PutUint16(packet[20:22], next.buttons)
	mac := hmac.New(sha256.New, key[:])
	mac.Write(packet[:pinBodySize])
	copy(packet[pinBodySize:], mac.Sum(nil))
	return packet
}

func TestPINReceiverAcceptance(t *testing.T) {
	var key [32]byte
	for i := range key {
		key[i] = byte(i)
	}
	ip := net.IPv4(192, 0, 2, 10)
	port := 45678
	remote := &net.UDPAddr{IP: ip, Port: port}
	base := time.Unix(1000, 0)
	receiver := &pinReceiver{mode: pinRequestMagic, session: pinSession{key: key, ip: ip}}

	if _, _, ok := receiver.accept(&net.UDPAddr{IP: net.IPv4(192, 0, 2, 11), Port: port},
		buildPINPacket(1, state{}, key), base); ok {
		t.Fatal("accepted different IP")
	}
	nonNeutral := state{axes: [4]int32{1}, buttons: 2}
	if _, _, ok := receiver.accept(remote, buildPINPacket(1, nonNeutral, key), base); ok || receiver.peer != nil {
		t.Fatal("accepted non-neutral first packet")
	}
	badMAC := buildPINPacket(1, state{}, key)
	badMAC[20] ^= 1
	if _, _, ok := receiver.accept(remote, badMAC, base); ok {
		t.Fatal("accepted bad HMAC")
	}
	if _, _, ok := receiver.accept(remote, buildPINPacket(1, state{buttons: 8}, key), base); ok {
		t.Fatal("accepted invalid button mask")
	}
	if _, _, ok := receiver.accept(remote, buildPINPacket(0, state{}, key), base); ok {
		t.Fatal("accepted zero sequence")
	}
	next, ackSeq, ok := receiver.accept(remote, buildPINPacket(1, state{}, key), base)
	if !ok || next != (state{}) || ackSeq != 1 || receiver.peer == nil || receiver.peer.Port != port {
		t.Fatal("rejected neutral first packet")
	}
	if receiver.last != base {
		t.Fatal("did not record acceptance time")
	}
	for _, seq := range []uint64{1, 0} {
		if _, _, ok := receiver.accept(remote, buildPINPacket(seq, state{buttons: 1}, key), base.Add(time.Second)); ok {
			t.Fatalf("accepted non-increasing sequence %d", seq)
		}
	}
	badMAC = buildPINPacket(2, state{buttons: 1}, key)
	badMAC[12] ^= 1
	if _, _, ok := receiver.accept(remote, badMAC, base.Add(time.Second)); ok {
		t.Fatal("accepted modified packet")
	}
	if _, _, ok := receiver.accept(remote, buildPINPacket(2, state{buttons: 8}, key), base.Add(time.Second)); ok {
		t.Fatal("accepted invalid mask")
	}
	if _, _, ok := receiver.accept(&net.UDPAddr{IP: ip, Port: port + 1},
		buildPINPacket(2, state{buttons: 1}, key), base.Add(time.Second)); ok {
		t.Fatal("accepted different source port")
	}
	next, ackSeq, ok = receiver.accept(remote, buildPINPacket(2, state{buttons: 1}, key), base.Add(time.Second))
	if !ok || next.buttons != 1 || ackSeq != 2 || receiver.seq != 2 || !receiver.last.Equal(base.Add(time.Second)) {
		t.Fatal("rejected valid next packet")
	}
}

func TestPINACK(t *testing.T) {
	src, err := os.ReadFile("testdata/pin-ack.hex")
	if err != nil {
		t.Fatal(err)
	}
	want, err := hex.DecodeString(string(bytes.TrimSpace(src)))
	if err != nil {
		t.Fatal(err)
	}
	var key [32]byte
	for i := range key {
		key[i] = byte(i)
	}
	got := encodePINACK(0x0102030405060708, key)
	if len(got) != pinACKSize || !bytes.Equal(got, want) || string(got[:4]) != pinACKMagic {
		t.Fatalf("ACK = %x, want %x", got, want)
	}
}

func TestWatchdogAndPINExpiry(t *testing.T) {
	base := time.Unix(1000, 0)
	for _, tc := range []struct {
		elapsed   time.Duration
		connected bool
		neutral   bool
		expired   bool
	}{
		{0, false, false, false},
		{149 * time.Millisecond, false, false, false},
		{150 * time.Millisecond, false, true, false},
		{1999 * time.Millisecond, true, true, false},
		{2 * time.Second, false, true, false},
		{2 * time.Second, true, true, true},
		{4999 * time.Millisecond, false, true, false},
		{5 * time.Second, false, true, true},
		{5 * time.Second, true, true, true},
	} {
		neutral, expired := watchdogDue(base, base.Add(tc.elapsed), tc.connected)
		if neutral != tc.neutral || expired != tc.expired {
			t.Fatalf("elapsed %v connected %v: neutral=%v expired=%v", tc.elapsed, tc.connected, neutral, expired)
		}
	}
}

func testTLS(t *testing.T) (*tls.Config, *tls.Config) {
	t.Helper()
	key, err := ecdsa.GenerateKey(elliptic.P256(), rand.Reader)
	if err != nil {
		t.Fatal(err)
	}
	now := time.Now()
	template := &x509.Certificate{SerialNumber: big.NewInt(1), NotBefore: now.Add(-time.Minute), NotAfter: now.Add(time.Minute), DNSNames: []string{"localhost"}, KeyUsage: x509.KeyUsageDigitalSignature, ExtKeyUsage: []x509.ExtKeyUsage{x509.ExtKeyUsageServerAuth}}
	der, err := x509.CreateCertificate(rand.Reader, template, template, &key.PublicKey, key)
	if err != nil {
		t.Fatal(err)
	}
	cert, err := x509.ParseCertificate(der)
	if err != nil {
		t.Fatal(err)
	}
	roots := x509.NewCertPool()
	roots.AddCert(cert)
	return &tls.Config{Certificates: []tls.Certificate{{Certificate: [][]byte{der}, PrivateKey: key}}, MinVersion: tls.VersionTLS13, MaxVersion: tls.VersionTLS13, SessionTicketsDisabled: true},
		&tls.Config{RootCAs: roots, ServerName: "localhost", MinVersion: tls.VersionTLS13, MaxVersion: tls.VersionTLS13}
}

func TestPINLoopbackAndAttemptLimit(t *testing.T) {
	server, client := testTLS(t)
	for _, tc := range []struct {
		prefix  string
		success bool
	}{{"TCP1", true}, {"TCP1", false}, {"TCP2", true}, {"TCP2", false}, {"TCP3", true}, {"TCP3", false}} {
		success := tc.success
		listener, err := net.ListenTCP("tcp4", &net.TCPAddr{IP: net.IPv4(127, 0, 0, 1)})
		if err != nil {
			t.Fatal(err)
		}
		defer listener.Close()
		type result struct {
			session pinSession
			err     error
		}
		done := make(chan result, 1)
		go func() {
			s, err := acceptPIN(listener, server, nil, "000042", time.Now().Add(5*time.Second), 2, tc.prefix)
			done <- result{s, err}
		}()
		var received [32]byte
		for i := 0; i < 2; i++ {
			conn, err := tls.DialWithDialer(&net.Dialer{Timeout: 2 * time.Second}, "tcp4", listener.Addr().String(), client)
			if err != nil {
				t.Fatal(err)
			}
			if err := conn.SetDeadline(time.Now().Add(2 * time.Second)); err != nil {
				t.Fatal(err)
			}
			pin := "000043"
			if success && i == 1 {
				pin = "000042"
			}
			if _, err := conn.Write([]byte(tc.prefix + pin)); err != nil {
				t.Fatal(err)
			}
			var status [1]byte
			if _, err := io.ReadFull(conn, status[:]); err != nil {
				t.Fatal(err)
			}
			if pin == "000042" {
				if status[0] != 1 {
					t.Fatal("valid PIN rejected")
				}
				if _, err := io.ReadFull(conn, received[:]); err != nil {
					t.Fatal(err)
				}
			} else if status[0] != 0 {
				t.Fatal("invalid PIN accepted")
			}
			conn.Close()
		}
		select {
		case got := <-done:
			if success {
				if got.err != nil || got.session.key != received || !got.session.ip.Equal(net.IPv4(127, 0, 0, 1)) {
					t.Fatal("session mismatch")
				}
			} else if got.err == nil {
				t.Fatal("attempt limit failed")
			}
		case <-time.After(6 * time.Second):
			t.Fatal("pairing window did not finish")
		}
		listener.Close()
	}
}

func TestPINExpiryAndCancellation(t *testing.T) {
	server, _ := testTLS(t)
	listener, err := net.ListenTCP("tcp4", &net.TCPAddr{IP: net.IPv4(127, 0, 0, 1)})
	if err != nil {
		t.Fatal(err)
	}
	defer listener.Close()
	if _, err := acceptPIN(listener, server, nil, "000042", time.Now().Add(20*time.Millisecond), 2, pinRequestMagic); err == nil {
		t.Fatal("expired PIN accepted")
	}
	stop := make(chan os.Signal)
	close(stop)
	if _, err := acceptPIN(listener, server, stop, "000042", time.Now().Add(time.Second), 2, pinRequestMagic); err == nil {
		t.Fatal("cancellation ignored")
	}
	for i := 0; i < 32; i++ {
		pin, err := newPIN()
		if err != nil || len(pin) != 6 || pin < "000000" || pin > "999999" {
			t.Fatal("invalid generated PIN")
		}
	}
}

func TestMobilePINModes(t *testing.T) {
	for _, mode := range []string{"TCP1", "TCP2", "TCP3"} {
		for _, prefix := range []string{"TCP1", "TCP2", "TCP3"} {
			buf := bytes.NewBufferString(prefix + "123456")
			_, ok, err := exchangePIN(buf, "123456", time.Now().Add(time.Second), mode)
			if err != nil || ok != (mode == prefix) || (!ok && !bytes.Equal(buf.Bytes(), []byte{0})) {
				t.Fatal("mode mismatch", mode, prefix)
			}
		}
	}
}

func TestMobilePacket(t *testing.T) {
	src, err := os.ReadFile("testdata/mobile-state.hex")
	if err != nil {
		t.Fatal(err)
	}
	data, err := hex.DecodeString(string(bytes.TrimSpace(src)))
	if err != nil {
		t.Fatal(err)
	}
	var key [32]byte
	for i := range key {
		key[i] = byte(i)
	}
	seq, got, ok := decodePIN(data, key, "TCP2")
	if !ok || seq != 0x0102030405060708 || got != (state{axes: [4]int32{-32768, 32767, -1, 0x1234}, buttons: 0xffff, slot: 10}) {
		t.Fatal(seq, got, ok)
	}
	if _, _, ok := decodePIN(data, key, pinRequestMagic); ok {
		t.Fatal("extended packet in classic mode")
	}
	for i := range data {
		bad := bytes.Clone(data)
		bad[i] ^= 1
		if _, _, ok := decodePIN(bad, key, "TCP2"); ok {
			t.Fatal("mutation", i)
		}
	}
	for _, bad := range [][]byte{nil, data[:54], append(bytes.Clone(data), 0), buildPINPacket(1, state{}, key)} {
		if _, _, ok := decodePIN(bad, key, "TCP2"); ok {
			t.Fatal("wrong length or format")
		}
	}
	sign := func(seq uint64, slot byte) []byte {
		packet := make([]byte, 23)
		copy(packet, "TOC2")
		binary.BigEndian.PutUint64(packet[4:], seq)
		packet[22] = slot
		mac := hmac.New(sha256.New, key[:])
		mac.Write(packet)
		return mac.Sum(packet)
	}
	peer := &net.UDPAddr{IP: net.IPv4(192, 0, 2, 5), Port: 12345}
	r := pinReceiver{mode: "TCP2", session: pinSession{key: key, ip: peer.IP}}
	now := time.Now()
	for _, test := range []struct {
		seq  uint64
		slot byte
		want bool
	}{
		{0, 0, false}, {1, 1, false}, {1, 0, true}, {2, 11, false}, {2, 255, false}, {2, 10, true}, {2, 10, false}, {1, 1, false}, {3, 0, true},
	} {
		next, ack, ok := r.accept(peer, sign(test.seq, test.slot), now)
		if ok != test.want || ok && (next.slot != test.slot || ack != test.seq) {
			t.Fatal(test, ok)
		}
	}
}

func TestMouseSession(t *testing.T) {
	var key [32]byte
	for i := range key {
		key[i] = byte(i)
	}
	sign := func(seq uint64, x, y int32, mask byte, buttons uint16) []byte {
		p := make([]byte, 32)
		copy(p, "TOC3")
		binary.BigEndian.PutUint64(p[4:], seq)
		binary.BigEndian.PutUint16(p[20:], buttons)
		binary.BigEndian.PutUint32(p[23:], uint32(x))
		binary.BigEndian.PutUint32(p[27:], uint32(y))
		p[31] = mask
		mac := hmac.New(sha256.New, key[:])
		mac.Write(p)
		return mac.Sum(p)
	}
	src, err := os.ReadFile("testdata/mouse-state.hex")
	if err != nil {
		t.Fatal(err)
	}
	data, err := hex.DecodeString(string(bytes.TrimSpace(src)))
	if err != nil || !bytes.Equal(data, sign(0x0102030405060708, -17, 42, 3, 0)) {
		t.Fatal("mouse vector", err)
	}
	for _, mode := range []string{"TCP1", "TCP2"} {
		if _, _, ok := decodePIN(data, key, mode); ok {
			t.Fatal(mode)
		}
	}
	peer := &net.UDPAddr{IP: net.IPv4(192, 0, 2, 5), Port: 12345}
	r := pinReceiver{mode: "TCP3", session: pinSession{key: key, ip: peer.IP}}
	now := time.Now()
	reject := func(p []byte) {
		t.Helper()
		before := r
		if _, _, ok := r.accept(peer, p, now); ok || before.peer != r.peer || before.seq != r.seq || before.x != r.x || before.y != r.y || before.last != r.last {
			t.Fatal("accepted or modified state", p)
		}
	}
	accept := func(p []byte, want state) {
		t.Helper()
		got, ack, ok := r.accept(peer, p, now)
		if !ok || got != want || ack != binary.BigEndian.Uint64(p[4:]) {
			t.Fatal(got, ack, ok)
		}
	}
	reject(data)
	reject(sign(1, 1, 0, 0, 0))
	accept(sign(1, 0, 0, 0, 0), state{})
	for i := range data {
		bad := bytes.Clone(data)
		bad[i] ^= 1
		reject(bad)
	}
	reject(data[:63])
	reject(append(bytes.Clone(data), 0))
	reject(sign(2, 0, 0, 4, 0))
	reject(sign(2, 0, 0, 1, 1))
	reject(sign(2, 0, -4097, 1, 0))
	accept(sign(3, 12, 5, 1, 0), state{x: 12, y: 5, mouse: 1})
	reject(sign(3, 12, 5, 1, 0))
	reject(sign(2, 7, 4, 0, 0))
	accept(sign(5, 19, -2, 1, 0), state{x: 7, y: -7, mouse: 1})
	accept(sign(6, 19, -2, 0, 0), state{})
	accept(data, state{x: -36, y: 44, mouse: 3})
	seq := r.seq + 1
	now = now.Add(udpWatchdog)
	reject(sign(seq, 80, 50, 1, 0))
	accept(sign(seq, 80, 50, 0, 0), state{})
	accept(sign(seq+1, 81, 50, 0, 0), state{x: 1})
	now = now.Add(pinSessionLimit)
	reject(sign(seq+2, 81, 50, 0, 0))
	r = pinReceiver{mode: "TCP3", session: pinSession{ip: peer.IP}}
	reject(sign(1, 0, 0, 0, 0))
}
