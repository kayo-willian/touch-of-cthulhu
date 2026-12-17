# Touch of Cthulhu for GNU/Linux

Linux x86_64 requires Bash, OpenSSL, iproute2, nftables, sudo, coreutils and normal-user write access to /dev/uinput. Run the receiver as your desktop user. Never expose it to the Internet.

## Install and run

Verify the downloaded files with `sha256sum -c SHA256SUMS` before extracting the Linux archive. In the extracted directory or repository root run:

```sh
./install.sh
toc
```

The installer copies the launcher and receiver into ~/.local/lib/touch-of-cthulhu and links ~/.local/bin/toc. Include ~/.local/bin in PATH. You can also run `./start.sh` here after provisioning the receiver identity. The installer creates a one-year identity only if both files are absent. Back up ~/.config/touch-of-cthulhu securely.

Install toc-android.apk. Enter the printed SHA-256 fingerprint once under Advanced settings. Select Enable touchpad (-mouse). On a trusted LAN, enter the phone IPv4 at the terminal, verify the route and approve the temporary nftables guard. Enter the PC IPv4 and the fresh PIN on Android. UDP input is authenticated but unencrypted.

MOUSE controls the desktop pointer and can click in other applications. Check which window is active. To finish, disconnect and press Ctrl+C. Verify the temporary table disappears. A forced kill or failed sudo prompt may require manual cleanup of the named table.

## Build and test

From the source root with Go installed, run `./build.sh`. The output is build/toc-receiver. For Android use SDK 36, Gradle 9.3.1 and JDK 25.

```sh
(cd receiver && go test receiver.go pairing.go receiver_test.go pairing_test.go)
(cd android && gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug)
```

See docs/pairing.md in the source for certificate rotation, protocol details and other receiver modes.
