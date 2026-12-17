// SPDX-License-Identifier: GPL-3.0-only
// Manual controller experiment: Linux amd64, no third-party dependencies.
// Creates a temporary Xbox-compatible virtual gamepad using /dev/uinput.
package main

import (
	"crypto/rand"
	"crypto/subtle"
	"crypto/tls"
	"encoding/binary"
	"encoding/hex"
	"errors"
	"flag"
	"fmt"
	"io"
	"net"
	"os"
	"os/signal"
	"runtime"
	"syscall"
	"time"
	"unsafe"
)

const (
	uiDevCreate  = 0x5501
	uiDevDestroy = 0x5502
	uiDevSetup   = 0x405c5503
	uiAbsSetup   = 0x401c5504
	uiSetEvBit   = 0x40045564
	uiSetKeyBit  = 0x40045565
	uiSetRelBit  = 0x40045566
	uiSetAbsBit  = 0x40045567
)

type setup struct {
	Bus, Vendor, Product, Version uint16
	Name                          [80]byte
	FFMax                         uint32
}
type absSetup struct {
	Code                                    uint16
	Pad                                     uint16
	Value, Min, Max, Fuzz, Flat, Resolution int32
}
type event struct {
	Sec, Usec  int64
	Type, Code uint16
	Value      int32
}

func ioctl(f *os.File, req, arg uintptr) error {
	_, _, errno := syscall.Syscall(syscall.SYS_IOCTL, f.Fd(), req, arg)
	if errno != 0 {
		return fmt.Errorf("ioctl %#x: %w", req, errno)
	}
	return nil
}

// Keep the argument typed until the syscall itself (unsafe.Pointer rule 4).
func ioctlSetup[T setup | absSetup](f *os.File, req uintptr, arg *T) error {
	_, _, errno := syscall.Syscall(syscall.SYS_IOCTL, f.Fd(), req, uintptr(unsafe.Pointer(arg)))
	if errno != 0 {
		return fmt.Errorf("ioctl %#x: %w", req, errno)
	}
	return nil
}

const (
	evKey      = 1
	evRel      = 2
	evAbs      = 3
	absX       = 0
	absY       = 1
	absZ       = 2
	absRX      = 3
	absRY      = 4
	absRZ      = 5
	btnWest    = 0x134
	packetSize = 30
)

type state struct {
	axes    [4]int32
	buttons uint16
	slot    byte
	x, y    int32
	mouse   byte
}

func (s state) combat() bool { return s.axes != ([4]int32{}) || s.buttons != 0 || s.slot != 0 }

const (
	udpWatchdog       = 150 * time.Millisecond
	pinSessionLimit   = 2 * time.Second
	pinInitialTimeout = 5 * time.Second
)

func watchdogDue(last, now time.Time, connected bool) (neutral, expired bool) {
	elapsed := now.Sub(last)
	limit := pinInitialTimeout
	if connected {
		limit = pinSessionLimit
	}
	return elapsed >= udpWatchdog, elapsed >= limit
}

func decode(packet []byte, token [16]byte) (uint32, state, bool) {
	if len(packet) != packetSize || subtle.ConstantTimeCompare(packet[:16], token[:]) != 1 {
		return 0, state{}, false
	}
	var next state
	for i := range next.axes {
		next.axes[i] = int32(int16(binary.BigEndian.Uint16(packet[20+2*i:])))
	}
	next.buttons = binary.BigEndian.Uint16(packet[28:])
	return binary.BigEndian.Uint32(packet[16:]), next, next.buttons&^7 == 0
}

type gamepad struct {
	out       io.Writer
	keyboard  io.Writer
	mouse     io.Writer
	current   state
	uncertain bool
}

// Bits 0..9 are gamepad actions. Bits 10..15 are the only letter and
// zoom keys allowed on the separate keyboard. Slot 1..10 uses KEY_1..KEY_0.
var padButtons = [...]struct {
	kind, code uint16
	on         int32
}{
	{evAbs, absZ, 255}, {evAbs, absRZ, 255}, {evKey, btnWest, 1},
	{evKey, 0x130, 1}, {evKey, 0x131, 1}, {evKey, 0x133, 1}, // A, B, X
	{evKey, 0x13d, 1}, {evKey, 0x13e, 1}, // stick clicks
	{evKey, 0x13b, 1}, {evKey, 0x13a, 1}, // Start, Back
}
var keyboardKeys = [...]uint16{18, 35, 36, 48, 13, 12, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11}

func (s state) keys() uint16 {
	mask := s.buttons >> 10
	if s.slot != 0 {
		mask |= 1 << (5 + s.slot)
	}
	return mask
}

// One write per changed device, including its own SYN_REPORT.
func writeFrame(out io.Writer, frame []event) error {
	if len(frame) == 0 {
		return nil
	}
	data, err := binary.Append(nil, binary.LittleEndian, append(frame, event{}))
	if err != nil {
		return err
	}
	written, err := out.Write(data)
	if err == nil && written != len(data) {
		err = io.ErrShortWrite
	}
	if err != nil {
		return fmt.Errorf("input frame (%d/%d bytes): %w", written, len(data), err)
	}
	return nil
}

// A partial write may have applied any prefix. On failure, exit and force
// all devices neutral even if the other device failed during cleanup.
func (g *gamepad) apply(next state) error {
	if next.mouse > 3 || ((next.mouse != 0 || next.x != 0 || next.y != 0) && (g.mouse == nil || next.combat())) {
		return errors.New("unsupported mouse state")
	}
	if next.slot > 10 || (g.keyboard == nil && (next.buttons&^7 != 0 || next.slot != 0)) {
		return errors.New("unsupported controls for output mode")
	}
	var pad [4 + len(padButtons) + 1]event
	frame := pad[:0]
	for i, code := range [...]uint16{absX, absY, absRX, absRY} {
		if g.uncertain || g.current.axes[i] != next.axes[i] {
			frame = append(frame, event{Type: evAbs, Code: code, Value: next.axes[i]})
		}
	}
	for i, b := range padButtons {
		if g.keyboard == nil && i >= 3 {
			break
		}
		mask := uint16(1 << i)
		if g.uncertain || (g.current.buttons^next.buttons)&mask != 0 {
			e := event{Type: b.kind, Code: b.code}
			if next.buttons&mask != 0 {
				e.Value = b.on
			}
			frame = append(frame, e)
		}
	}
	err := writeFrame(g.out, frame)
	if g.keyboard != nil && (err == nil || next == (state{})) {
		before, after := g.current.keys(), next.keys()
		var keys [len(keyboardKeys) + 1]event
		changes := keys[:0]
		// Release the old digit before pressing a new one in either direction.
		for _, value := range []int32{0, 1} {
			for i, code := range keyboardKeys {
				mask := uint16(1 << i)
				if (g.uncertain || (before^after)&mask != 0) && (after&mask != 0) == (value == 1) {
					changes = append(changes, event{Type: evKey, Code: code, Value: value})
				}
			}
		}
		err = errors.Join(err, writeFrame(g.keyboard, changes))
	}
	if g.mouse != nil && (err == nil || next == (state{})) {
		var events [5]event
		changes := events[:0]
		for i, delta := range [...]int32{next.x, next.y} {
			if delta != 0 {
				changes = append(changes, event{Type: evRel, Code: uint16(i), Value: delta})
			}
		}
		for i, code := range mouseButtons {
			if g.uncertain || (g.current.mouse^next.mouse)&(1<<i) != 0 {
				changes = append(changes, event{Type: evKey, Code: code, Value: int32(next.mouse >> i & 1)})
			}
		}
		err = errors.Join(err, writeFrame(g.mouse, changes))
	}
	g.uncertain = err != nil
	if err == nil {
		next.x, next.y = 0, 0 // relative events are never held
		g.current = next
	}
	return err
}

// Run before UI_DEV_DESTROY on every exit. If even a normal release fails,
// make one bounded, unconditional attempt to clear every mapped control.
func (g *gamepad) shutdown() error {
	wasUncertain := g.uncertain
	err := g.apply(state{})
	if err != nil && !wasUncertain {
		return errors.Join(err, g.apply(state{}))
	}
	return err
}

var mouseButtons = [...]uint16{0x110, 0x111} // BTN_LEFT, BTN_RIGHT

func setupPeripheral(f *os.File, name string, keys []uint16, relative bool) error {
	if relative {
		if err := ioctl(f, uiSetEvBit, evRel); err != nil {
			return err
		}
		for _, axis := range []uintptr{0, 1} {
			if err := ioctl(f, uiSetRelBit, axis); err != nil {
				return err
			}
		}
	}
	if err := ioctl(f, uiSetEvBit, evKey); err != nil {
		return err
	}
	for _, code := range keys {
		if err := ioctl(f, uiSetKeyBit, uintptr(code)); err != nil {
			return err
		}
	}
	s := setup{Bus: 0x06, Version: 1} // BUS_VIRTUAL
	copy(s.Name[:], "Touch of Cthulhu "+name)
	if err := ioctlSetup(f, uiDevSetup, &s); err != nil {
		return err
	}
	return ioctl(f, uiDevCreate, 0)
}

func run() (result error) {
	if runtime.GOOS != "linux" || runtime.GOARCH != "amd64" {
		return fmt.Errorf("this prototype targets Linux amd64")
	}
	addr := flag.String("listen", "", "local IPv4 address")
	mobile := flag.Bool("mobile", false, "enable Phase 3.2 PIN controls and restricted virtual keyboard")
	mouse := flag.Bool("mouse", false, "enable Phase 3.3 PIN controls including virtual mouse and keyboard")
	legacy := flag.Bool("legacy-token", false, "explicitly enable the insecure historical token mode")
	certPath := flag.String("cert", "", "trusted receiver TLS certificate (PEM)")
	keyPath := flag.String("key", "", "receiver TLS private key (PEM)")
	flag.Parse()
	mode := pinRequestMagic
	if *mobile {
		mode = "TCP2"
	}
	if *mouse {
		mode = "TCP3"
	}
	if *legacy && mode != pinRequestMagic || *mouse && *mobile {
		return errors.New("select only one of -mobile, -mouse, -legacy-token")
	}
	if *legacy && (*certPath != "" || *keyPath != "") {
		return fmt.Errorf("legacy mode cannot be combined with TLS settings")
	}
	if !*legacy && (*certPath == "" || *keyPath == "") {
		return fmt.Errorf("PIN mode requires -cert and -key; use -legacy-token only for regression tests")
	}
	ip := net.ParseIP(*addr)
	if ip == nil || ip.To4() == nil || ip.IsUnspecified() || ip.IsMulticast() {
		return fmt.Errorf("use -listen with the local IPv4 address")
	}
	var token [16]byte
	var listener *net.TCPListener
	var config *tls.Config
	if *legacy {
		if _, err := rand.Read(token[:]); err != nil {
			return err
		}
	} else {
		cert, err := tls.LoadX509KeyPair(*certPath, *keyPath)
		if err != nil {
			return err
		}
		config = &tls.Config{
			Certificates: []tls.Certificate{cert}, MinVersion: tls.VersionTLS13,
			MaxVersion: tls.VersionTLS13, SessionTicketsDisabled: true,
		}
		listener, err = net.ListenTCP("tcp4", &net.TCPAddr{IP: ip, Port: 45678})
		if err != nil {
			return err
		}
		defer listener.Close()
	}
	conn, err := net.ListenUDP("udp4", &net.UDPAddr{IP: ip, Port: 45678})
	if err != nil {
		return err
	}
	defer conn.Close()
	stop := make(chan os.Signal, 1)
	signal.Notify(stop, os.Interrupt, syscall.SIGTERM)
	defer signal.Stop(stop)
	f, err := os.OpenFile("/dev/uinput", os.O_WRONLY, 0)
	if err != nil {
		return err
	}
	defer f.Close()
	control := func(req, arg uintptr) error { return ioctl(f, req, arg) }
	for _, e := range []uintptr{evKey, evAbs} {
		if err := control(uiSetEvBit, e); err != nil {
			return err
		}
	}
	for _, k := range []uintptr{0x130, 0x131, 0x133, btnWest, 0x136, 0x137, 0x13a, 0x13b, 0x13c, 0x13d, 0x13e} {
		if err := control(uiSetKeyBit, k); err != nil {
			return err
		}
	}
	for _, a := range []absSetup{
		{Code: absX, Min: -32768, Max: 32767}, {Code: absY, Min: -32768, Max: 32767},
		{Code: absRX, Min: -32768, Max: 32767}, {Code: absRY, Min: -32768, Max: 32767},
		{Code: absZ, Min: 0, Max: 255}, {Code: absRZ, Min: 0, Max: 255},
		{Code: 16, Min: -1, Max: 1}, {Code: 17, Min: -1, Max: 1},
	} {
		if err := control(uiSetAbsBit, uintptr(a.Code)); err != nil {
			return err
		}
		err := ioctlSetup(f, uiAbsSetup, &a)
		if err != nil {
			return err
		}
	}
	s := setup{Bus: 3, Vendor: 0x045e, Product: 0x028e, Version: 0x0114}
	copy(s.Name[:], "Terraria Prototype Gamepad")
	err = ioctlSetup(f, uiDevSetup, &s)
	if err != nil {
		return err
	}
	if err = control(uiDevCreate, 0); err != nil {
		return err
	}
	pad := gamepad{out: f}
	var devices []*os.File
	defer func() {
		neutralErr := pad.shutdown()
		destroyErr := control(uiDevDestroy, 0)
		result = errors.Join(result, neutralErr, destroyErr)
		for _, dev := range devices {
			result = errors.Join(result, ioctl(dev, uiDevDestroy, 0), dev.Close())
		}
	}()
	var pin *pinReceiver
	var last time.Time
	if *legacy {
		fmt.Printf("Legacy controller ready at %s:45678\nTemporary token: %s\nCtrl+C to stop.\n", ip, hex.EncodeToString(token[:]))
	} else {
		fmt.Printf("PIN controller ready at %s:45678 (TCP pairing, UDP input)\n", ip)
		session, err := awaitPIN(listener, config, stop, mode)
		listener.Close()
		if err != nil {
			return err
		}
		openDevice := func(name string, keys []uint16, relative bool) (io.Writer, error) {
			dev, err := os.OpenFile("/dev/uinput", os.O_WRONLY, 0)
			if err != nil {
				return nil, err
			}
			if err := setupPeripheral(dev, name, keys, relative); err != nil {
				return nil, errors.Join(err, dev.Close())
			}
			devices = append(devices, dev)
			return dev, nil
		}
		if mode != pinRequestMagic {
			pad.keyboard, err = openDevice("Keyboard", keyboardKeys[:], false)
			if err != nil {
				return err
			}
		}
		if *mouse {
			pad.mouse, err = openDevice("Mouse", mouseButtons[:], true)
			if err != nil {
				return err
			}
		}
		pin = &pinReceiver{mode: mode, session: session, last: time.Now()}
		fmt.Println("PIN accepted; waiting for authenticated UDP input")
	}
	var peer *net.UDPAddr
	var seq uint32
	var buf [128]byte
	for {
		select {
		case <-stop:
			return nil
		default:
		}
		if !*legacy {
			neutral, expired := watchdogDue(pin.last, time.Now(), pin.peer != nil)
			if neutral {
				if err := pad.apply(state{}); err != nil {
					return err
				}
				if expired {
					fmt.Println("PIN session expired; restart for a fresh PIN")
					return nil
				}
			}
		} else if peer != nil {
			neutral, expired := watchdogDue(last, time.Now(), true)
			if neutral {
				if err := pad.apply(state{}); err != nil {
					return err
				}
				if expired {
					peer = nil
				}
			}
		}
		if err := conn.SetReadDeadline(time.Now().Add(10 * time.Millisecond)); err != nil {
			return err
		}
		n, from, err := conn.ReadFromUDP(buf[:])
		if err != nil {
			if ne, ok := err.(net.Error); ok && ne.Timeout() {
				continue
			}
			return err
		}
		if !*legacy {
			first := pin.peer == nil
			next, ackSeq, accepted := pin.accept(from, buf[:n], time.Now())
			if !accepted {
				continue
			}
			if first {
				fmt.Println("Authenticated controller connected")
			}
			if err := pad.apply(next); err != nil {
				return err
			}
			if _, err := conn.WriteToUDP(encodePINACK(ackSeq, pin.session.key), pin.peer); err != nil {
				return err
			}
			continue
		}
		s, next, valid := decode(buf[:n], token)
		if !valid {
			continue
		}
		if peer != nil {
			if !peer.IP.Equal(from.IP) || peer.Port != from.Port || int32(s-seq) <= 0 {
				continue
			}
		} else {
			peer = from
			fmt.Println("Controller paired")
		}
		seq, last = s, time.Now()
		if err := pad.apply(next); err != nil {
			return err
		}
	}
}

func main() {
	if err := run(); err != nil {
		fmt.Fprintln(os.Stderr, err)
		os.Exit(1)
	}
}
