**English** | [Português brasileiro](pt-BR/usage.md)

# User guide

Touch of Cthulhu is a touchscreen peripheral, not a mobile port or a screen-streaming client. Keep Terraria visible on the PC. The phone sends input over your local network.

## Requirements

- Android 10 or later (API 29) for PIN pairing with TLS 1.3; a landscape-capable phone. The APK can be installed on Android 8.0 (API 26) or later, but PIN mode does not work below Android 10.
- GNU/Linux x86-64, Bash, OpenSSL, iproute2, nftables, sudo and coreutils.
- Normal-user write access to /dev/uinput. Use your distribution's least-privilege device permission mechanism. Do not run the receiver as root or make the device world-writable.
- Both devices on a trusted local IPv4 network with effective peer isolation. Wi-Fi was exercised; USB networking is not validated.
- A local PC copy of Terraria. Steam Input and in-game bindings can affect behavior.

The Galaxy A34 and Fedora are the tested environment; other devices and distributions are not comprehensively validated.

## Install

Download the APK, Linux archive and checksum manifest from [v0.0.1](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1) into one directory.

```bash
sha256sum -c SHA256SUMS
tar -xzf toc-linux-amd64.tar.gz
cd toc-linux-amd64
./install.sh
```

Check that both files pass the integrity check before proceeding. The installer creates a local TLS receiver identity if none exists, prints its SHA-256 certificate fingerprint and installs the `toc` command under ~/.local/bin. Add that directory to PATH if needed. See the [receiver instructions](../receiver/README.md) for source builds and certificate management.

Install toc-android.apk on Android, granting the installer permission to install this APK if required. The release is signed with a different key from the earlier debug builds. Android cannot update those builds in place: preserve your texture ZIP and any settings you need before uninstalling a debug installation, which can erase app data.

## Connect

1. Open ToC in portrait. Under **Advanced settings**, enter the certificate fingerprint printed by the installer. Verify it against the trusted PC, not an untrusted network message.
2. Enable **Enable touchpad (-mouse)**. The installed launcher uses this receiver mode.
3. On Linux, run `toc`. Enter the phone's private LAN IPv4 address. Check the interface and PC IPv4 shown by the launcher. Confirm only if they are correct. The helper temporarily restricts TCP and UDP 45678 to that phone; existing firewall restrictions still apply.
4. Enter the PC's IPv4 and the fresh six-digit PIN on Android. Pair the controller. It switches to landscape after successful pairing.
5. Focus Terraria. On completion, disconnect in the app and stop the receiver with Ctrl+C. Verify the temporary firewall table was removed; see [pairing and operational security](pairing.md).

Do not forward the receiver ports to the internet. The PIN is temporary and the certificate fingerprint establishes receiver trust. The virtual keyboard and mouse are system-level devices, so clicks and keys can reach other applications.

## Combat and mouse

| Control | Purpose |
| --- | --- |
| MOVE | Character movement; start on the chevrons to hold jump while steering |
| AIM | Aim and use the equipped item, or switch to Aim Only |
| USE / JUMP | Independent item use and jump controls |
| BAG | Request the game's inventory toggle |
| Slots 1–10 | Direct hotbar key shortcuts |
| Auxiliary buttons | Quick heal/mana/buff, grapple, interaction, mount, cursor, map and zoom actions, subject to game bindings |
| MOUSE / FIGHT | Switch the phone between navigation and combat, independently of the inventory |

In mouse mode, slide on the touchpad to move the PC pointer. Tap LEFT or RIGHT to click, hold LEFT while sliding with another finger to drag, and return with FIGHT. Open inventory, chests or crafting panels in Terraria itself. ToC cannot see item contents, selected targets or the actual panel state. Detailed inventory actions and sustained combat still need full regression testing.

## Customize the layout

Tap the gear and choose **Customize layout**. Select and drag an individual control; use minus/plus to resize it from 65% to 160%, within the available space. Separate overlapping targets before saving. Save persists the changes, Cancel discards the draft and Reset layout restores the current panel's defaults when saved. Combat and mouse layouts are independent.

Opening the menu or editor releases all active inputs; the connection stays open and the game does not pause. Resume requires fresh touches. Disconnect ends the session.

## Local control textures

The official APK is a single distribution with its own bundled control artwork. **The original Terraria textures are supported through local import, not bundled or offered for download.** Use only files you are entitled to use. The repository does not provide an extraction or redistribution package.

Prepare a ZIP containing exactly the 23 mapped PNG files at the archive root, with these case-sensitive names and dimensions:

| Dimensions | Files |
| --- | --- |
| 52 × 52 | aim.png, aim_only.png, aim_use.png, buff.png, cursor.png, grapple.png, heal.png, interact.png, jump.png, lock_on.png, mana.png, minimap.png, mount.png, move.png, select_tool.png, stick_base.png, use_item.png, world_map.png, zoom_in.png, zoom_out.png |
| 32 × 32 | bag.png |
| 28 × 28 | flight.png |
| 520 × 52 | slots.png |

Use the [bundled control resources](../android/app/src/main/res/drawable-nodpi/) as the filename reference; exclude toc_logo.png. The entire ZIP must be at most 512 KiB, and each uncompressed PNG at most 64 KiB. No enclosing folder or extra files.

Before pairing, open **Advanced settings → Import control textures (.zip)** and select the ZIP. The app validates the complete set before replacing its local copy. Use **Use imported textures** to switch between imported and bundled artwork. The selection survives application restarts. Retain your ZIP separately, as uninstalling can remove imported textures and layout preferences.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| toc not found | ~/.local/bin is on PATH; run ./start.sh from an installed/extracted source directory after identity provisioning if needed |
| uinput unavailable | Normal-user write permission and kernel device availability |
| Pairing stays in portrait | PC address, receiver fingerprint, fresh PIN, matching mode, local firewall and network isolation |
| Controls act unexpectedly | Terraria focus, Steam Input and key bindings; phone does not read game state |
| Pointer moves outside Terraria | Expected system-level mouse behavior; disconnect before changing windows |
| ZIP rejected | Exact filenames, PNG dimensions, ZIP root layout and size limits |
| Release APK cannot update debug | Different signing identity; preserve local files before removing the old installation |

For advanced modes, wire details and the session helper, see [pairing](pairing.md) and [TOCP](tocp.md). See [validation](validation.md#v001-release-validation) for the tested scope and outstanding checks.
