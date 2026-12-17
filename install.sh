#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
set -euo pipefail
cd "$(dirname "$(realpath "$0")")"
[[ $EUID != 0 && $(uname -sm) == "Linux x86_64" ]] || { echo "Install as a regular Linux x86_64 user." >&2; exit 1; }
target="$HOME/.local/lib/touch-of-cthulhu"
command="$HOME/.local/bin/toc"
if [[ -e $command || -L $command ]]; then
  [[ $(readlink "$command") == "$target/start.sh" ]] || { echo "Existing toc command preserved." >&2; exit 1; }
fi
if [[ -x ./build.sh ]]; then ./build.sh; fi
install -d "$target/build" "$HOME/.local/bin"
install -m 755 start.sh "$target/"
install -m 755 build/toc-receiver "$target/build/"
install -m 644 LICENSE "$target/"
umask 077
identity="$HOME/.config/touch-of-cthulhu"
mkdir -p "$identity"
cert="$identity/receiver.pem"
key="$identity/receiver-key.pem"
if [[ ! -e $cert && ! -L $cert && ! -e $key && ! -L $key ]]; then
  openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 -nodes -days 365 \
    -subj '/CN=Touch-of-Cthulhu' -keyout "$key" -out "$cert"
fi
[[ -r $cert && -r $key ]] || { echo "Incomplete receiver identity preserved." >&2; exit 1; }
echo "Android Advanced settings: trusted certificate SHA-256"
openssl x509 -in "$cert" -outform DER | sha256sum | cut -d' ' -f1
if [[ ! -L $command ]]; then ln -s "$target/start.sh" "$command"; fi
echo "Run toc with ~/.local/bin on PATH."
