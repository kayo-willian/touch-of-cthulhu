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
