// SPDX-License-Identifier: GPL-3.0-only
package main

import (
	"bytes"
	"encoding/binary"
	"encoding/hex"
	"errors"
	"io"
	"os"
	"slices"
	"testing"
	"unsafe"
)

func TestManualPacket(t *testing.T) {
	src, err := os.ReadFile("testdata/manual-state.hex")
	if err != nil {
		t.Fatal(err)
	}
	packet, err := hex.DecodeString(string(bytes.TrimSpace(src)))
	if err != nil {
		t.Fatal(err)
	}
	var token [16]byte
	for i := range token {
		token[i] = byte(i)
	}
	seq, got, ok := decode(packet, token)
	want := state{axes: [4]int32{-32768, 32767, -1, 0x1234}, buttons: 7}
	if !ok || seq != 0xffffffff || got != want {
		t.Fatalf("%v %x %+v", ok, seq, got)
	}
	for _, invalid := range [][]byte{nil, packet[:23], packet[:29], append(bytes.Clone(packet), 0)} {
		if _, _, ok := decode(invalid, token); ok {
			t.Errorf("accepted %d bytes", len(invalid))
		}
	}
	for _, idx := range []int{0, 15, 28, 29} {
		invalid := bytes.Clone(packet)
		invalid[idx] ^= 0x80
		if _, _, ok := decode(invalid, token); ok {
			t.Errorf("accepted mutation at %d", idx)
		}
	}
}

func TestLinuxAMD64Layout(t *testing.T) {
	if unsafe.Sizeof(setup{}) != 92 || unsafe.Sizeof(absSetup{}) != 28 ||
		unsafe.Sizeof(event{}) != 24 || binary.Size(event{}) != 24 ||
		unsafe.Offsetof(absSetup{}.Value) != 4 || unsafe.Offsetof(event{}.Value) != 20 {
		t.Fatal("unexpected uinput layout")
	}
	// Exercise both pointer paths against a closed descriptor, never uinput.
	f, err := os.Open(os.DevNull)
	if err != nil {
		t.Fatal(err)
	}
	if err = f.Close(); err != nil {
		t.Fatal(err)
	}
	if ioctlSetup(f, uiDevSetup, &setup{}) == nil || ioctlSetup(f, uiAbsSetup, &absSetup{}) == nil {
		t.Fatal("accepted closed descriptor")
	}
}

type fakeDevice struct {
	writes [][]event
	fail   func(int, int) (int, error)
}

func (d *fakeDevice) Write(data []byte) (int, error) {
	frame := make([]event, len(data)/24)
	if err := binary.Read(bytes.NewReader(data), binary.LittleEndian, frame); err != nil {
		return 0, err
	}
	d.writes = append(d.writes, frame)
	if d.fail != nil {
		return d.fail(len(d.writes), len(data))
	}
	return len(data), nil
}

func checkFrame(t *testing.T, got []event, want ...event) {
	t.Helper()
	want = append(want, event{})
	if !slices.Equal(got, want) {
		t.Fatalf("frame = %+v, want %+v", got, want)
	}
}

func TestFrameGroupingAndRelease(t *testing.T) {
	d := new(fakeDevice)
	g := gamepad{out: d}
	aim := state{axes: [4]int32{0, 0, -100, 200}, buttons: 2}
	all := state{axes: [4]int32{1, -2, -100, 200}, buttons: 7}
	for _, s := range []state{{}, aim, aim, all, aim, {}, {}} {
		if err := g.apply(s); err != nil {
			t.Fatal(err)
		}
	}
	if err := g.shutdown(); err != nil {
		t.Fatal(err)
	}
	if len(d.writes) != 4 {
		t.Fatalf("writes = %d", len(d.writes))
	}
	checkFrame(t, d.writes[0], event{Type: 3, Code: 3, Value: -100}, event{Type: 3, Code: 4, Value: 200}, event{Type: 3, Code: 5, Value: 255})
	checkFrame(t, d.writes[1], event{Type: 3, Code: 0, Value: 1}, event{Type: 3, Code: 1, Value: -2}, event{Type: 3, Code: 2, Value: 255}, event{Type: 1, Code: 0x134, Value: 1})
	checkFrame(t, d.writes[2], event{Type: 3, Code: 0}, event{Type: 3, Code: 1}, event{Type: 3, Code: 2}, event{Type: 1, Code: 0x134})
	checkFrame(t, d.writes[3], event{Type: 3, Code: 3}, event{Type: 3, Code: 4}, event{Type: 3, Code: 5})
}

func checkFullNeutral(t *testing.T, got []event) {
	t.Helper()
	checkFrame(t, got, event{Type: 3, Code: 0}, event{Type: 3, Code: 1}, event{Type: 3, Code: 3}, event{Type: 3, Code: 4},
		event{Type: 3, Code: 2}, event{Type: 3, Code: 5}, event{Type: 1, Code: 0x134})
}

func TestPartialFrameForcesFullNeutral(t *testing.T) {
	failure := errors.New("device failure")
	for _, tc := range []struct {
		n   int
		err error
	}{{0, nil}, {1, nil}, {24, nil}, {48, failure}, {72, failure}, {0, failure}} {
		d := &fakeDevice{fail: func(call, size int) (int, error) {
			if call == 1 {
				return tc.n, tc.err
			}
			return size, nil
		}}
		g := gamepad{out: d}
		want := tc.err
		if want == nil {
			want = io.ErrShortWrite
		}
		err := g.apply(state{buttons: 3})
		if !errors.Is(err, want) || !g.uncertain || g.current != (state{}) {
			t.Fatalf("write %d: %v, %+v", tc.n, err, g)
		}
		if err := g.shutdown(); err != nil || g.uncertain || len(d.writes) != 2 {
			t.Fatalf("cleanup: %v, %+v", err, g)
		}
		checkFullNeutral(t, d.writes[1])
	}
}

func TestFailedShutdownIsBounded(t *testing.T) {
	failure := errors.New("release failed")
	for _, permanent := range []bool{true, false} {
		d := &fakeDevice{fail: func(call, size int) (int, error) {
			if call == 2 || (call > 2 && permanent) {
				return 24, failure
			}
			return size, nil
		}}
		g := gamepad{out: d}
		if err := g.apply(state{buttons: 4}); err != nil {
			t.Fatal(err)
		}
		if err := g.shutdown(); !errors.Is(err, failure) || g.uncertain != permanent || len(d.writes) != 3 {
			t.Fatalf("cleanup: %v, %+v", err, g)
		}
		checkFullNeutral(t, d.writes[2])
	}
}

func TestMobileControlsAndRelease(t *testing.T) {
	pad, keyboard := new(fakeDevice), new(fakeDevice)
	g := gamepad{out: pad, keyboard: keyboard}
	held := state{buttons: 0xffff, slot: 10, axes: [4]int32{1, 2, 3, 4}}
	for _, next := range []state{held, held, {buttons: 0xffff, slot: 1, axes: held.axes}, {}, {}} {
		if err := g.apply(next); err != nil {
			t.Fatal(err)
		}
	}
	if len(pad.writes) != 2 || len(keyboard.writes) != 3 {
		t.Fatal("duplicate output")
	}
	padEvents := []event{{Type: 3, Code: 0, Value: 1}, {Type: 3, Code: 1, Value: 2}, {Type: 3, Code: 3, Value: 3}, {Type: 3, Code: 4, Value: 4}, {Type: 3, Code: 2, Value: 255}, {Type: 3, Code: 5, Value: 255}}
	for _, code := range []uint16{0x134, 0x130, 0x131, 0x133, 0x13d, 0x13e, 0x13b, 0x13a} {
		padEvents = append(padEvents, event{Type: 1, Code: code, Value: 1})
	}
	checkFrame(t, pad.writes[0], padEvents...)
	for i := range padEvents {
		padEvents[i].Value = 0
	}
	checkFrame(t, pad.writes[1], padEvents...)
	var keyEvents []event
	for _, code := range []uint16{18, 35, 36, 48, 13, 12, 11} {
		keyEvents = append(keyEvents, event{Type: 1, Code: code, Value: 1})
	}
	checkFrame(t, keyboard.writes[0], keyEvents...)
	checkFrame(t, keyboard.writes[1], event{Type: 1, Code: 11}, event{Type: 1, Code: 2, Value: 1})
	for i := range keyEvents {
		keyEvents[i].Value = 0
	}
	keyEvents[6].Code = 2
	checkFrame(t, keyboard.writes[2], keyEvents...)
}

func TestTopRowAndLegacyIsolation(t *testing.T) {
	pad, keyboard := new(fakeDevice), new(fakeDevice)
	g := gamepad{out: pad}
	for _, bad := range []state{{slot: 1}, {buttons: 8}, {buttons: 0x400}} {
		if g.apply(bad) == nil {
			t.Fatal("extended output without keyboard")
		}
	}
	g.keyboard = keyboard
	if g.apply(state{slot: 11}) == nil {
		t.Fatal("unknown slot")
	}
	for i := 1; i <= 10; i++ {
		if err := g.apply(state{slot: byte(i)}); err != nil {
			t.Fatal(err)
		}
		if err := g.shutdown(); err != nil {
			t.Fatal(err)
		}
		checkFrame(t, keyboard.writes[2*i-2], event{Type: 1, Code: uint16(i + 1), Value: 1})
		checkFrame(t, keyboard.writes[2*i-1], event{Type: 1, Code: uint16(i + 1)})
	}
	if len(pad.writes) != 0 {
		t.Fatal("keyboard-only input changed gamepad")
	}
}

func TestMobilePartialFailureNeutralizesBoth(t *testing.T) {
	for _, padFails := range []bool{false, true} {
		pad, keyboard := new(fakeDevice), new(fakeDevice)
		g := gamepad{out: pad, keyboard: keyboard}
		if err := g.apply(state{slot: 9, buttons: 0xffff}); err != nil {
			t.Fatal(err)
		}
		broken := keyboard
		if padFails {
			broken = pad
		}
		broken.fail = func(call, size int) (int, error) { return 1, nil }
		if err := g.shutdown(); !errors.Is(err, io.ErrShortWrite) || !g.uncertain {
			t.Fatal(err)
		}
		for device, size := range map[*fakeDevice]int{pad: 15, keyboard: 17} {
			if len(device.writes) != 3 {
				t.Fatal("cleanup attempts", len(device.writes))
			}
			last := device.writes[2]
			if len(last) != size || last[size-1] != (event{}) {
				t.Fatal("missing full release")
			}
			for _, e := range last {
				if e.Value != 0 {
					t.Fatal(e)
				}
			}
		}
	}
}

func TestPartialKeyboardPressAfterGamepadWrite(t *testing.T) {
	pad := new(fakeDevice)
	keyboard := &fakeDevice{fail: func(call, size int) (int, error) {
		if call == 1 {
			return 24, nil
		}
		return size, nil
	}}
	g := gamepad{out: pad, keyboard: keyboard}
	if err := g.apply(state{buttons: 3, slot: 10}); !errors.Is(err, io.ErrShortWrite) || !g.uncertain || g.current != (state{}) {
		t.Fatal("partial frame committed", err)
	}
	if err := g.shutdown(); err != nil || g.uncertain {
		t.Fatal(err)
	}
	if err := g.shutdown(); err != nil {
		t.Fatal(err)
	}
	for device, size := range map[*fakeDevice]int{pad: 15, keyboard: 17} {
		if len(device.writes) != 2 || len(device.writes[1]) != size {
			t.Fatal("expected a single full neutral frame")
		}
		for _, e := range device.writes[1] {
			if e.Value != 0 {
				t.Fatal(e)
			}
		}
	}
}

func TestMouseDragAndRelease(t *testing.T) {
	m := new(fakeDevice)
	g := gamepad{out: new(fakeDevice), keyboard: new(fakeDevice)}
	if g.apply(state{x: 1}) == nil {
		t.Fatal("mouse without device")
	}
	g.mouse = m
	for _, s := range []state{{mouse: 1}, {mouse: 1}, {mouse: 3, x: 4, y: -7}, {mouse: 2, x: -1}} {
		if err := g.apply(s); err != nil {
			t.Fatal(err)
		}
	}
	if err := g.shutdown(); err != nil {
		t.Fatal(err)
	}
	if len(m.writes) != 4 {
		t.Fatal(m.writes)
	}
	checkFrame(t, m.writes[0], event{Type: 1, Code: 0x110, Value: 1})
	checkFrame(t, m.writes[1], event{Type: 2, Value: 4}, event{Type: 2, Code: 1, Value: -7}, event{Type: 1, Code: 0x111, Value: 1})
	checkFrame(t, m.writes[2], event{Type: 2, Value: -1}, event{Type: 1, Code: 0x110})
	checkFrame(t, m.writes[3], event{Type: 1, Code: 0x111})
}

func TestPartialMouseNeutralizesAll(t *testing.T) {
	pad, keyboard, m := new(fakeDevice), new(fakeDevice), new(fakeDevice)
	m.fail = func(call, size int) (int, error) {
		if call == 1 {
			return 24, nil
		}
		return size, nil
	}
	g := gamepad{out: pad, keyboard: keyboard, mouse: m}
	if err := g.apply(state{mouse: 3}); !errors.Is(err, io.ErrShortWrite) {
		t.Fatal(err)
	}
	if err := g.shutdown(); err != nil {
		t.Fatal(err)
	}
	if len(pad.writes) != 1 || len(keyboard.writes) != 1 || len(m.writes) != 2 {
		t.Fatal("missing forced release")
	}
	checkFrame(t, m.writes[1], event{Type: 1, Code: 0x110}, event{Type: 1, Code: 0x111})
}
