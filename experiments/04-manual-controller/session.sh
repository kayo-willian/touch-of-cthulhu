#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Run from the repository root on a trusted LAN. Only nft needs elevation.
set -euo pipefail
if [[ $EUID == 0 || ! -w /dev/uinput || ! -x build/toc-mouse ]]; then
  echo 'Run as a normal user with writable /dev/uinput and build/toc-mouse compiled.' >&2
  exit 1
fi
identity="$HOME/.config/touch-of-cthulhu"
if [[ ! -r $identity/receiver.pem || ! -r $identity/receiver-key.pem ]]; then
  echo 'Provision the receiver identity first; see docs/pairing.md.' >&2
  exit 1
fi
read -rp 'Phone LAN IPv4: ' phone
[[ $phone =~ ^([0-9]{1,3}\.){3}[0-9]{1,3}$ ]]
route=$(ip -4 route get "$phone")
[[ " $route " != *" via "* ]]
iface=$(awk 'NR==1{for(i=1;i<NF;i++) if($i=="dev") print $(i+1)}' <<<"$route")
pc=$(awk 'NR==1{for(i=1;i<NF;i++) if($i=="src") print $(i+1)}' <<<"$route")
[[ $iface =~ ^[a-zA-Z0-9_.-]+$ && $iface != lo && $pc != "$phone" ]]
private='^(10\.|192\.168\.|172\.(1[6-9]|2[0-9]|3[01])\.)'
[[ $pc =~ $private && $phone =~ $private ]]
echo "Check LAN interface $iface and PC $pc for phone $phone"
read -rp 'Type yes to isolate and start: ' answer
if [[ ${answer,,} != yes ]]; then
  echo 'Cancelled; no firewall changes made.'
  exit 0
fi
table=toc33_$$
sudo nft -f - <<RULES
create table ip $table
add chain ip $table guard { type filter hook input priority -100; policy accept; }
add rule ip $table guard ip daddr $pc meta l4proto { tcp, udp } th dport 45678 iifname "$iface" ip saddr $phone accept
add rule ip $table guard ip daddr $pc meta l4proto { tcp, udp } th dport 45678 counter drop
RULES
trap 'sudo nft delete table ip "$table"' EXIT
trap 'exit 130' INT
trap 'exit 143' TERM
sudo nft list table ip "$table"
build/toc-mouse -mouse -listen "$pc" \
  -cert "$identity/receiver.pem" \
  -key "$identity/receiver-key.pem"
