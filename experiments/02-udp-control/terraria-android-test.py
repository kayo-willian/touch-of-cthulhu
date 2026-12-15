#!/usr/bin/env python3
"""Temporary UDP gamepad test; standard library only."""
import ipaddress
import socket
import statistics
import struct
import time

ip = str(ipaddress.IPv4Address(input('IPv4 do Fedora: ').strip()))
key = bytes.fromhex(input('Chave temporaria: ').strip())
if len(key) != 16:
    raise SystemExit('Chave invalida.')
s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
s.connect((ip, 45678))
s.setblocking(False)
seq = 0
pending = {}
rtts = []

def send(x, button):
    global seq
    seq += 1
    pending[seq] = time.monotonic_ns()
    s.send(struct.pack('!16sIhB', key, seq, x, button))
    while True:
        try:
            ack = s.recv(64)
        except BlockingIOError:
            break
        if len(ack) == 4:
            sent = pending.pop(struct.unpack('!I', ack)[0], None)
            if sent is not None:
                rtts.append((time.monotonic_ns() - sent) / 1e6)

def hold(x, button, duration):
    deadline = time.monotonic() + duration
    next_send = time.monotonic()
    while time.monotonic() < deadline:
        send(x, button)
        next_send += 1 / 120
        time.sleep(max(0, next_send - time.monotonic()))

try:
    print('Verificando conexao...')
    hold(0, 0, 1)
    if not rtts:
        raise SystemExit('Sem resposta: confira IP, chave, Wi-Fi e firewall.')
    print('Conectado! Deixe o Terraria em foco no PC.')
    hold(0, 0, 5)
    for name, x, b, seconds in [('Direita', 25000, 0, 1), ('Parar', 0, 0, 1), ('Esquerda', -25000, 0, 1), ('Parar', 0, 0, 1), ('Botao A', 0, 1, .25), ('Neutro', 0, 0, 1)]:
        print(name, flush=True)
        hold(x, b, seconds)
finally:
    try:
        hold(0, 0, .1)
    except OSError:
        pass
    s.close()
    if rtts:
        print(f'ACKs: {len(rtts)}/{seq}; RTT observado mediano: {statistics.median(rtts):.2f} ms (inclui intervalo de leitura no Python; nao mede toque ate tela).')
