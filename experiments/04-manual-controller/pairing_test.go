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
	seq, got, ok := decodePIN(packet, key)
	want := state{axes: [4]int32{-32768, 32767, -1, 0x1234}, buttons: 7}
	if !ok || seq != 0x0102030405060708 || got != want {
		t.Fatalf("decode: %v %x %+v", ok, seq, got)
	}
	for i := range packet {
		bad := bytes.Clone(packet)
		bad[i] ^= 1
		if _, _, ok := decodePIN(bad, key); ok {
			t.Fatalf("accepted mutation at %d", i)
		}
	}
	for _, bad := range [][]byte{nil, packet[:30], packet[:53], append(bytes.Clone(packet), 0)} {
		if _, _, ok := decodePIN(bad, key); ok {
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
		if _, _, ok := decodePIN(bad, key); ok {
			t.Fatal("accepted authenticated invalid state")
		}
	}
	key[0] ^= 1
	if _, _, ok := decodePIN(packet, key); ok {
		t.Fatal("accepted incorrect key")
	}
}

func TestPINExchange(t *testing.T) {
	for _, request := range []string{"TCP1000042", "TCP1000043", "BAD1000042", "TCP1"} {
		buf := bytes.NewBufferString(request)
		key, ok, err := exchangePIN(buf, "000042")
		if request == "TCP1000042" {
			if err != nil || !ok || !bytes.Equal(buf.Bytes(), append([]byte{1}, key[:]...)) {
				t.Fatal("valid PIN failed")
			}
		} else if ok || (len(request) == 10 && !bytes.Equal(buf.Bytes(), []byte{0})) {
			t.Fatal("invalid PIN accepted")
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
	for _, success := range []bool{true, false} {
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
			s, err := acceptPIN(listener, server, nil, "000042", time.Now().Add(5*time.Second), 2)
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
			if _, err := conn.Write([]byte("TCP1" + pin)); err != nil {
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
	if _, err := acceptPIN(listener, server, nil, "000042", time.Now().Add(20*time.Millisecond), 2); err == nil {
		t.Fatal("expired PIN accepted")
	}
	stop := make(chan os.Signal)
	close(stop)
	if _, err := acceptPIN(listener, server, stop, "000042", time.Now().Add(time.Second), 2); err == nil {
		t.Fatal("cancellation ignored")
	}
	for i := 0; i < 32; i++ {
		pin, err := newPIN()
		if err != nil || len(pin) != 6 || pin < "000000" || pin > "999999" {
			t.Fatal("invalid generated PIN")
		}
	}
}
