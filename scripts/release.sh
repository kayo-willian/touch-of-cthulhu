#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
set -euo pipefail
cd "$(dirname "$(realpath "$0")")/.."
keys="$HOME/.config/touch-of-cthulhu/release"
signer="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/36.0.0/apksigner"
expected=b2e1308cf3f429199bce45776bb236469aa3c07bbc96ac13bd1bbfdac35ab2f7
./build.sh
(cd android && "${GRADLE:-gradle}" --no-daemon :app:assembleRelease "$@")
mkdir -p dist
"$signer" sign --ks "$keys/toc.p12" --ks-key-alias toc --ks-pass "file:$keys/password" \
  --v4-signing-enabled false --out build/toc-android.apk android/app/build/outputs/apk/release/app-release-unsigned.apk
"$signer" verify --print-certs build/toc-android.apk | grep -Fx "Signer #1 certificate SHA-256 digest: $expected"
mv build/toc-android.apk dist/
tar -czf dist/toc-linux-amd64.tar.gz --transform='s,^,toc-linux-amd64/,' \
  start.sh install.sh build/toc-receiver LICENSE receiver/README.md
(cd dist && sha256sum toc-android.apk toc-linux-amd64.tar.gz >SHA256SUMS && sha256sum -c SHA256SUMS)
