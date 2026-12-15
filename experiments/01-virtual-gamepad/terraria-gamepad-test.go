// Linux amd64 proof of concept; no third-party dependencies.
// Creates a temporary Xbox-compatible virtual gamepad using /dev/uinput.
package main

import (
	"encoding/binary"
	"fmt"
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
	stop := make(chan os.Signal, 1)
	signal.Notify(stop, os.Interrupt, syscall.SIGTERM)
	defer signal.Stop(stop)
	wait := func(d time.Duration) bool {
		select {
		case <-stop:
			return false
		case <-time.After(d):
			return true
		}
	}
	defer func() { _ = emit(3, 0, 0); _ = emit(1, 0x130, 0) }()
	fmt.Println("Controle criado. Volte ao Terraria e deixe o personagem em local seguro. Testes comecam em 15 segundos.")
	if !wait(15 * time.Second) {
		return nil
	}
	for i := 1; i <= 3; i++ {
		fmt.Printf("Teste %d/3: direita, esquerda, botao A.\n", i)
		for _, x := range []event{{Type: 3, Code: 0, Value: 25000}, {Type: 3, Code: 0, Value: 0}, {Type: 3, Code: 0, Value: -25000}, {Type: 3, Code: 0, Value: 0}, {Type: 1, Code: 0x130, Value: 1}, {Type: 1, Code: 0x130, Value: 0}} {
			if err := emit(x.Type, x.Code, x.Value); err != nil {
				return err
			}
			d := time.Second
			if x.Type == 1 {
				d = 250 * time.Millisecond
			}
			if !wait(d) {
				return nil
			}
		}
		if i < 3 && !wait(5*time.Second) {
			return nil
		}
	}
	fmt.Println("Teste concluido. O controle sera removido.")
	return nil
}
func main() {
	if err := run(); err != nil {
		fmt.Fprintln(os.Stderr, err)
		os.Exit(1)
	}
}
