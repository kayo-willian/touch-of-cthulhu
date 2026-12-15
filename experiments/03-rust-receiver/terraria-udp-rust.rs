// SPDX-License-Identifier: GPL-3.0-only
// Experimental Linux x86_64 port of the Go UDP receiver.
// Uses the same 23-byte datagram, virtual gamepad identity and watchdog.
// No external Rust crates are required.
#[cfg(not(all(target_os = "linux", target_arch = "x86_64")))]
compile_error!("This experiment targets Linux x86_64.");

use std::env;
use std::ffi::{c_int, c_ulong};
use std::fs::{File, OpenOptions};
use std::io::{self, Read, Write};
use std::net::{Ipv4Addr, SocketAddr, UdpSocket};
use std::os::fd::AsRawFd;
use std::sync::atomic::{AtomicBool, Ordering};
use std::time::{Duration, Instant};

const PORT: u16 = 45678;
const WATCHDOG: Duration = Duration::from_millis(150);
const SESSION_TIMEOUT: Duration = Duration::from_secs(2);
const READ_TIMEOUT: Duration = Duration::from_millis(20);
const UI_DEV_CREATE: c_ulong = 0x5501;
const UI_DEV_DESTROY: c_ulong = 0x5502;
const UI_DEV_SETUP: c_ulong = 0x405c5503;
const UI_ABS_SETUP: c_ulong = 0x401c5504;
const UI_SET_EVBIT: c_ulong = 0x40045564;
const UI_SET_KEYBIT: c_ulong = 0x40045565;
const UI_SET_ABSBIT: c_ulong = 0x40045567;
const EV_KEY: u16 = 1;
const EV_ABS: u16 = 3;
const ABS_X: u16 = 0;
const BTN_SOUTH: u16 = 0x130;
static STOP: AtomicBool = AtomicBool::new(false);

unsafe extern "C" {
    fn ioctl(fd: c_int, request: c_ulong, ...) -> c_int;
    fn signal(sig: c_int, handler: extern "C" fn(c_int)) -> usize;
}

extern "C" fn stop_handler(_: c_int) {
    STOP.store(true, Ordering::Relaxed);
}

#[repr(C)]
struct Setup {
    bus: u16,
    vendor: u16,
    product: u16,
    version: u16,
    name: [u8; 80],
    ff_max: u32,
}

#[repr(C)]
struct AbsSetup {
    code: u16,
    pad: u16,
    value: i32,
    min: i32,
    max: i32,
    fuzz: i32,
    flat: i32,
    resolution: i32,
}

const _: () = assert!(std::mem::size_of::<Setup>() == 92);
const _: () = assert!(std::mem::size_of::<AbsSetup>() == 28);

fn check_ioctl(result: c_int) -> io::Result<()> {
    if result == -1 { Err(io::Error::last_os_error()) } else { Ok(()) }
}

fn ioctl_value(file: &File, request: c_ulong, value: c_ulong) -> io::Result<()> {
    // SAFETY: request and integer argument follow the Linux uinput ABI.
    check_ioctl(unsafe { ioctl(file.as_raw_fd(), request, value) })
}

fn ioctl_ptr<T>(file: &File, request: c_ulong, value: &T) -> io::Result<()> {
    // SAFETY: the caller supplies the matching repr(C) structure.
    check_ioctl(unsafe { ioctl(file.as_raw_fd(), request, value as *const T) })
}

struct Gamepad {
    file: File,
}

impl Gamepad {
    fn create() -> io::Result<Self> {
        let file = OpenOptions::new().write(true).open("/dev/uinput")?;
        for code in [EV_KEY, EV_ABS] {
            ioctl_value(&file, UI_SET_EVBIT, code.into())?;
        }
        for code in [0x130u16, 0x131, 0x133, 0x134, 0x136, 0x137, 0x13a, 0x13b, 0x13c, 0x13d, 0x13e] {
            ioctl_value(&file, UI_SET_KEYBIT, code.into())?;
        }
        for (code, min, max) in [
            (0u16, -32768, 32767), (1, -32768, 32767),
            (3, -32768, 32767), (4, -32768, 32767),
            (2, 0, 255), (5, 0, 255), (16, -1, 1), (17, -1, 1),
        ] {
            ioctl_value(&file, UI_SET_ABSBIT, code.into())?;
            let axis = AbsSetup { code, pad: 0, value: 0, min, max, fuzz: 0, flat: 0, resolution: 0 };
            ioctl_ptr(&file, UI_ABS_SETUP, &axis)?;
        }
        let mut setup = Setup {
            bus: 3, vendor: 0x045e, product: 0x028e, version: 0x0114,
            name: [0; 80], ff_max: 0,
        };
        let name = b"Terraria Prototype Gamepad";
        setup.name[..name.len()].copy_from_slice(name);
        ioctl_ptr(&file, UI_DEV_SETUP, &setup)?;
        ioctl_value(&file, UI_DEV_CREATE, 0)?;
        Ok(Self { file })
    }

    fn emit(&mut self, kind: u16, code: u16, value: i32) -> io::Result<()> {
        // Linux x86_64 input_event: timeval (16 bytes), type, code, value.
        let mut event = [0u8; 24];
        event[16..18].copy_from_slice(&kind.to_ne_bytes());
        event[18..20].copy_from_slice(&code.to_ne_bytes());
        event[20..24].copy_from_slice(&value.to_ne_bytes());
        self.file.write_all(&event)?;
        self.file.write_all(&[0; 24]) // EV_SYN / SYN_REPORT
    }

    fn neutral(&mut self) {
        let _ = self.emit(EV_ABS, ABS_X, 0);
        let _ = self.emit(EV_KEY, BTN_SOUTH, 0);
    }
}

impl Drop for Gamepad {
    fn drop(&mut self) {
        self.neutral();
        let _ = ioctl_value(&self.file, UI_DEV_DESTROY, 0);
    }
}

#[derive(Debug, PartialEq, Eq)]
struct Input {
    seq: u32,
    x: i32,
    button: i32,
}

fn decode(data: &[u8], token: &[u8; 16]) -> Option<Input> {
    if data.len() != 23 || data[22] > 1 {
        return None;
    }
    // Experimental plaintext token; not production authentication.
    let diff = data[..16].iter().zip(token).fold(0u8, |acc, (a, b)| acc | (*a ^ *b));
    if diff != 0 {
        return None;
    }
    Some(Input {
        seq: u32::from_be_bytes(data[16..20].try_into().ok()?),
        x: i16::from_be_bytes(data[20..22].try_into().ok()?) as i32,
        button: data[22] as i32,
    })
}

fn newer(seq: u32, previous: u32) -> bool {
    (seq.wrapping_sub(previous) as i32) > 0
}

fn run() -> Result<(), Box<dyn std::error::Error>> {
    let mut args = env::args().skip(1);
    if args.next().as_deref() != Some("-listen") {
        return Err("Usage: terraria-udp-rust -listen <LINUX_LAN_IP>".into());
    }
    let ip: Ipv4Addr = args.next().ok_or("Missing local IPv4 address")?.parse()?;
    if args.next().is_some() || ip.is_unspecified() || ip.is_multicast() || ip.is_broadcast() {
        return Err("Use an explicit local IPv4 address".into());
    }
    let mut token = [0u8; 16];
    File::open("/dev/urandom")?.read_exact(&mut token)?;
    let socket = UdpSocket::bind((ip, PORT))?;
    socket.set_read_timeout(Some(READ_TIMEOUT))?;
    // SAFETY: Linux signal numbers; the handler only sets a lock-free atomic.
    unsafe {
        if signal(2, stop_handler) == usize::MAX || signal(15, stop_handler) == usize::MAX {
            return Err(io::Error::last_os_error().into());
        }
    }
    let mut pad = Gamepad::create()?;
    let hex: String = token.iter().map(|b| format!("{b:02x}")).collect::<Vec<_>>().join("");
    println!("Controle criado. IP: {ip}:{PORT}");
    println!("Chave temporaria: {hex}");
    println!("Ctrl+C para encerrar.");

    let mut peer: Option<SocketAddr> = None;
    let mut last_seq = 0u32;
    let mut last_time = Instant::now();
    let mut x = 0;
    let mut button = 0;
    let mut buf = [0u8; 128];

    while !STOP.load(Ordering::Relaxed) {
        if peer.is_some() && last_time.elapsed() > WATCHDOG {
            if x != 0 { pad.emit(EV_ABS, ABS_X, 0)?; x = 0; }
            if button != 0 { pad.emit(EV_KEY, BTN_SOUTH, 0)?; button = 0; }
            if last_time.elapsed() > SESSION_TIMEOUT {
                peer = None;
                println!("Sessao encerrada; controle neutro.");
            }
        }
        let (len, from) = match socket.recv_from(&mut buf) {
            Ok(result) => result,
            Err(e) if matches!(e.kind(), io::ErrorKind::WouldBlock | io::ErrorKind::TimedOut | io::ErrorKind::Interrupted) => continue,
            Err(e) => return Err(e.into()),
        };
        let Some(input) = decode(&buf[..len], &token) else { continue };
        if let Some(current) = peer {
            if current != from || !newer(input.seq, last_seq) { continue; }
        } else {
            peer = Some(from);
            println!("Celular conectado: {from}");
        }
        last_seq = input.seq;
        last_time = Instant::now();
        if input.x != x {
            pad.emit(EV_ABS, ABS_X, input.x)?;
            x = input.x;
        }
        if input.button != button {
            pad.emit(EV_KEY, BTN_SOUTH, input.button)?;
            button = input.button;
        }
        let _ = socket.send_to(&buf[16..20], from);
    }
    Ok(())
}

fn main() {
    if let Err(e) = run() {
        eprintln!("{e}");
        std::process::exit(1);
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn decodes_signed_axis_and_sequence() {
        let key = [42u8; 16];
        let mut packet = [0u8; 23];
        packet[..16].copy_from_slice(&key);
        packet[16..20].copy_from_slice(&123u32.to_be_bytes());
        packet[20..22].copy_from_slice(&(-25000i16).to_be_bytes());
        packet[22] = 1;
        assert_eq!(decode(&packet, &key), Some(Input { seq: 123, x: -25000, button: 1 }));
        assert_eq!(decode(&packet, &[0; 16]), None);
        assert_eq!(decode(&packet[..22], &key), None);
        packet[22] = 2;
        assert_eq!(decode(&packet, &key), None);
    }

    #[test]
    fn rejects_stale_sequences_and_handles_wrap() {
        assert!(newer(2, 1));
        assert!(!newer(1, 1));
        assert!(!newer(1, 2));
        assert!(newer(0, u32::MAX));
    }
}
