// SPDX-License-Identifier: GPL-3.0-only
// Manual controller experiment: Linux amd64, no third-party dependencies.
// Creates a temporary Xbox-compatible virtual gamepad using /dev/uinput.
package main

import (
	"crypto/rand"
	"crypto/subtle"
	"encoding/binary"
	"encoding/hex"
	"flag"
	"fmt"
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
func run() error {
	if runtime.GOARCH != "amd64" {
		return fmt.Errorf("this prototype targets Linux amd64")
	}
	f, err := os.OpenFile("/dev/uinput", os.O_WRONLY, 0)
	if err != nil {
		return err
	}
	defer f.Close()
	must := func(req, arg uintptr) error { return ioctl(f, req, arg) }
	for _, e := range []uintptr{1, 3} {
		if err := must(uiSetEvBit, e); err != nil {
			return err
		}
	}
	for _, k := range []uintptr{0x130, 0x131, 0x133, 0x134, 0x136, 0x137, 0x13a, 0x13b, 0x13c, 0x13d, 0x13e} {
		if err := must(uiSetKeyBit, k); err != nil {
			return err
		}
	}
	for _, a := range []absSetup{
		{Code: 0, Min: -32768, Max: 32767}, {Code: 1, Min: -32768, Max: 32767},
		{Code: 3, Min: -32768, Max: 32767}, {Code: 4, Min: -32768, Max: 32767},
		{Code: 2, Min: 0, Max: 255}, {Code: 5, Min: 0, Max: 255},
		{Code: 16, Min: -1, Max: 1}, {Code: 17, Min: -1, Max: 1},
	} {
		if err := must(uiSetAbsBit, uintptr(a.Code)); err != nil {
			return err
		}
		err := ioctl(f, uiAbsSetup, uintptr(unsafe.Pointer(&a)))
		runtime.KeepAlive(&a)
		if err != nil {
			return err
		}
	}
	s := setup{Bus: 3, Vendor: 0x045e, Product: 0x028e, Version: 0x0114}
	copy(s.Name[:], "Terraria Prototype Gamepad")
	err = ioctl(f, uiDevSetup, uintptr(unsafe.Pointer(&s)))
	runtime.KeepAlive(&s)
	if err != nil {
		return err
	}
	if err = must(uiDevCreate, 0); err != nil {
		return err
	}
	defer must(uiDevDestroy, 0)
	emit := func(t, c uint16, v int32) error {
		if err := binary.Write(f, binary.LittleEndian, event{Type: t, Code: c, Value: v}); err != nil {
			return err
		}
		return binary.Write(f, binary.LittleEndian, event{})
	}
	addr := flag.String("listen", "", "local IPv4 address")
	flag.Parse()
	ip := net.ParseIP(*addr)
	if ip == nil || ip.To4() == nil || ip.IsUnspecified() || ip.IsMulticast() {
		return fmt.Errorf("use -listen with the local IPv4 address")
	}
	var token [16]byte
	if _, err := rand.Read(token[:]); err != nil { return err }
	conn, err := net.ListenUDP("udp4", &net.UDPAddr{IP: ip, Port: 45678})
	if err != nil { return err }
	defer conn.Close()
	stop := make(chan os.Signal, 1)
	signal.Notify(stop, os.Interrupt, syscall.SIGTERM)
	defer signal.Stop(stop)
	type state struct { axes [4]int32; buttons uint16 }
	var current state
	apply := func(next state) error {
		for i, code := range []uint16{0, 1, 3, 4} {
			if current.axes[i] != next.axes[i] {
				if err := emit(3, code, next.axes[i]); err != nil { return err }
			}
		}
		for _, b := range []struct{mask, kind, code uint16; on int32}{
			{1,1,0x130,1}, {2,3,5,255}, {4,1,0x134,1},
		} {
			if current.buttons & b.mask != next.buttons & b.mask {
				var value int32
				if next.buttons & b.mask != 0 { value = b.on }
				if err := emit(b.kind,b.code,value); err != nil { return err }
			}
		}
		current = next
		return nil
	}
	defer func(){ _ = apply(state{}) }()
	fmt.Printf("Manual controller ready at %s:45678\nTemporary token: %s\nCtrl+C to stop.\n",ip,hex.EncodeToString(token[:]))
	var peer *net.UDPAddr
	var seq uint32
	var last time.Time
	var buf [128]byte
	for {
		select { case <-stop: return nil; default: }
		if peer != nil && time.Since(last) >= 150*time.Millisecond {
			if err := apply(state{}); err != nil { return err }
			if time.Since(last) >= 2*time.Second { peer = nil }
		}
		if err := conn.SetReadDeadline(time.Now().Add(10*time.Millisecond)); err != nil { return err }
		n, from, err := conn.ReadFromUDP(buf[:])
		if err != nil {
			if ne,ok := err.(net.Error); ok && ne.Timeout() { continue }
			return err
		}
		if n != 30 || subtle.ConstantTimeCompare(buf[:16],token[:]) != 1 { continue }
		s := binary.BigEndian.Uint32(buf[16:20])
		var next state
		for i := range next.axes { next.axes[i] = int32(int16(binary.BigEndian.Uint16(buf[20+2*i:22+2*i]))) }
		next.buttons = binary.BigEndian.Uint16(buf[28:30])
		if next.buttons &^ 7 != 0 { continue }
		if peer != nil {
			if !peer.IP.Equal(from.IP) || peer.Port != from.Port || int32(s-seq) <= 0 { continue }
		} else {
			peer = from
			fmt.Println("Controller paired")
		}
		seq, last = s,time.Now()
		if err := apply(next); err != nil { return err }
	}
}

func main() {
	if err := run(); err != nil { fmt.Fprintln(os.Stderr,err); os.Exit(1) }
}
