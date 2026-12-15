// Linux amd64 proof of concept; no third-party dependencies.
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
	addr := flag.String("listen", "", "IPv4 local do Fedora, ex. 192.168.1.10")
	flag.Parse()
	ip := net.ParseIP(*addr)
	if ip == nil || ip.To4() == nil || ip.IsUnspecified() || ip.IsMulticast() {
		return fmt.Errorf("use -listen com o IPv4 local do Fedora")
	}
	var token [16]byte
	if _, err := rand.Read(token[:]); err != nil {
		return err
	}
	conn, err := net.ListenUDP("udp4", &net.UDPAddr{IP: ip, Port: 45678})
	if err != nil {
		return err
	}
	defer conn.Close()
	stop := make(chan os.Signal, 1)
	signal.Notify(stop, os.Interrupt, syscall.SIGTERM)
	defer signal.Stop(stop)
	defer func() { _ = emit(3, 0, 0); _ = emit(1, 0x130, 0) }()
	fmt.Printf("Controle criado. IP: %s:45678\nChave temporaria: %s\nCtrl+C para encerrar.\n", ip, hex.EncodeToString(token[:]))
	var peer *net.UDPAddr
	var lastSeq uint32
	var lastTime time.Time
	var x int32
	var button int32
	var buf [128]byte
	for {
		select {
		case <-stop:
			return nil
		default:
		}
		if peer != nil && time.Since(lastTime) > 150*time.Millisecond {
			if x != 0 {
				if err := emit(3, 0, 0); err != nil {
					return err
				}
				x = 0
			}
			if button != 0 {
				if err := emit(1, 0x130, 0); err != nil {
					return err
				}
				button = 0
			}
			if time.Since(lastTime) > 2*time.Second {
				peer = nil
				fmt.Println("Sessao encerrada; controle neutro.")
			}
		}
		if err := conn.SetReadDeadline(time.Now().Add(20 * time.Millisecond)); err != nil {
			return err
		}
		n, from, err := conn.ReadFromUDP(buf[:])
		if err != nil {
			if ne, ok := err.(net.Error); ok && ne.Timeout() {
				continue
			}
			return err
		}
		if n != 23 || subtle.ConstantTimeCompare(buf[:16], token[:]) != 1 {
			continue
		}
		seq := binary.BigEndian.Uint32(buf[16:20])
		nx := int32(int16(binary.BigEndian.Uint16(buf[20:22])))
		nb := int32(buf[22])
		if nb > 1 {
			continue
		}
		if peer == nil {
			peer = from
			lastSeq = seq
			fmt.Println("Celular conectado:", from)
		} else {
			if !peer.IP.Equal(from.IP) || peer.Port != from.Port || int32(seq-lastSeq) <= 0 {
				continue
			}
			lastSeq = seq
		}
		lastTime = time.Now()
		if nx != x {
			if err := emit(3, 0, nx); err != nil {
				return err
			}
			x = nx
		}
		if nb != button {
			if err := emit(1, 0x130, nb); err != nil {
				return err
			}
			button = nb
		}
		_, _ = conn.WriteToUDP(buf[16:20], from)
	}
}

func main() {
	if err := run(); err != nil {
		fmt.Fprintln(os.Stderr, err)
		os.Exit(1)
	}
}
