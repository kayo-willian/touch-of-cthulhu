**English** | [Português brasileiro](docs/pt-BR/CODEX.md)

# Touch of Cthulhu | Development context

Last reviewed on 2026-12-17. Read [AGENTS.md](AGENTS.md) first and verify the live branch and working tree before resuming.

## Brazilian Portuguese documentation (2026-12-17)

Codex prepared Brazilian Portuguese counterparts for all 22 Markdown documents under `docs/pt-BR/` on main at `64af69b`. ChatGPT reviewed the structure, code blocks, links and priority technical passages, correcting terminology. English remains the primary language; translations reuse the original shared assets. The documentation clarifies that installation supports Android 8 while PIN pairing requires Android 10. No code, binary or tag changed. A complete line-by-line linguistic review of historical records was not performed.

## Post-release documentation and repository presentation (2026-12-17)

At the maintainer's request, ChatGPT reorganized the README around the personal mobile-to-PC input problem, actual device captures, features, TOCP motivation and release download. Badge colors use a Moon Lord-inspired palette of teal, blue, purple and muted bone/bronze accents. A dedicated user guide covers pairing, controls, customization and the exact local texture ZIP requirements. The protocol and architecture documents now distinguish design rationale, implemented behavior, historical experiments and deferred work. Historical design notes were corrected where superseded, and the personal root opencode.json was added to .gitignore.

Documentation and ignore rules only; no application or receiver code, assets, release binaries or tag changed. No build or runtime tests were repeated. Initial development remains concluded. No outside contribution or maintenance commitment.

## v0.0.1 publication and development closure (2026-12-17)

The maintainer committed and pushed the final implementation as `e873ebf` and published [v0.0.1](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1) as an experimental pre-release targeting that commit. The maintainer's SHA256SUMS verification passed immediately before upload. ChatGPT verified the remote release metadata, three uploaded assets and complete source tree. No APK, private key, keystore, extracted theme directory or personal opencode.json was found in the source tree. Release asset digests are reported by GitHub; the binaries were not independently downloaded or executed by ChatGPT.

Initial development is concluded. No new work, general audits, issue creation or external contribution solicitation is planned. Retain the signing identity and offline backup. Full gameplay regression and installation of the release-signed APK on the A34 remain deferred, not passed. The earlier candidate notes below are historical. This final documentation update does not change source code, release assets or the v0.0.1 tag.

## First release candidate (2026-12-17)

Codex, main and origin/main `ba7315d`. Uncommitted Phase 3.5 and packaging changes. The maintainer approved real Galaxy A34 gameplay, imported textures, layout customization and GNU/Linux mouse use outside Terraria. Scope frozen. No commit, tag, push or publication. Keep personal opencode.json out of Git.

Go sources and vectors moved byte-for-byte to receiver/. Experiment 04 retains its historical record. No workflow files existed. The root build.sh, install.sh and start.sh support source use and user installation. The installed toc command uses mouse PIN mode. Release version 0.0.1, code 1, chosen for the first candidate. Increment versionCode for every update. The release script pins the public signing digest. Keep the original toc.p12 and password under ~/.config/touch-of-cthulhu/release/ outside Git and back them up securely offline. Never regenerate them for updates.

A fresh local clone with the pending source diff and new source files applied, excluding personal files and private assets, passed the following from its root. Android used cached SDK 36, Gradle 9.3.1 and JDK 25. Both lint variants reported 0 errors and 11 warnings. 51 Android tests and 21 Go tests passed, plus vet and race/checkptr. ShellCheck and git diff --check passed.

```sh
export GRADLE="$HOME/.local/opt/gradle-9.3.1/bin/gradle"
(cd android && "$GRADLE" --no-daemon --offline :app:testDebugUnitTest :app:lintDebug :app:assembleRelease :app:lintRelease)
(cd receiver && files="receiver.go pairing.go receiver_test.go pairing_test.go" && gofmt -l $files && go vet $files && go test -v -count=1 $files && go test -race -gcflags=all=-d=checkptr=2 -count=1 $files)
shellcheck start.sh build.sh install.sh scripts/release.sh
./scripts/release.sh --offline
(cd dist && sha256sum -c SHA256SUMS)
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose dist/toc-android.apk
```

Copied the verified APK, toc-linux-amd64.tar.gz and SHA256SUMS to the workspace dist/. The APK uses release signatures v2/v3. All 24 PNG names and visible pixels matched the official sources. AAPT changed RGB values only in 376 fully transparent logo pixels. No private texture pack. The approved debug install on A34 was preserved. Android cannot update that install in place with a different signer. The release APK itself has not been device-installed.

The local harness `(cd build/final && bash trial.sh toc-linux-amd64)` installed the extracted tarball twice in a disposable home and preserved the TLS identity. It tested cancellation and Ctrl+C with real nftables in an isolated network namespace, substituting namespace capabilities for sudo. No tables remained. A separate loopback TLS 1.3 PIN session on the packaged binary verified authenticated neutral UDP, ACK, loss expiry and shutdown. Non-neutral input and partial output failures used simulated writers. No host firewall edits, live LAN trial or new gameplay. The packaged installer also installed ~/.local/bin/toc for the maintainer. Port 45678 was free at completion.

Next, secure an offline signing backup and await maintainer approval for publication of the matching sources and artifacts.

## Phase 3.5 local texture import (2026-12-17)

The maintainer approved alignment and customization and requested restoration of the earlier local artwork. Codex, uncommitted main `ba7315d`. MainActivity, setup resources, TexturePack and MobilePad add [local ZIP import](docs/design/README.md#local-control-textures) before pairing. One standard debug APK, no Gradle overlay. No geometry, input, editor or protocol changes in this follow-up.

The Android command below passed 51 tests with no skips, lint 0 errors and 11 warnings. Two new tests cover mapping, limits and failed replacement. Signature, installation, startup and diff checks passed. Installed APK SHA-256 `c940eb0141d175a64d86075560e79af75a814b67db51f94aa912ca02a23870a5`.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
apk=android/app/build/outputs/apk/debug/app-debug.apk
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"
adb install -r "$apk"
bash android/test-startup.sh
git diff --check
```

Imported the existing 23 mapped PNGs through the A34 document picker from `Download/ToC-controls-35.zip`. The private copy matched the ZIP by hash. The preference survived cold startup. Local checks verified all APK drawables against repository sources and all 23 imported files against the earlier local set. A real legacy loopback capture matched 7,168 opaque sprite samples across MOVE, AIM, JUMP and BAG. Other actions were validated at import only. Left disconnected in portrait with imported textures enabled. Keep ZIPs and captures local. Next, evaluate the extended controls with the maintainer.

## Phase 3.5 official Android test build (2026-12-17)

Codex, local main `ba7315d`, unchanged after `git fetch origin main && git merge --ff-only origin/main`. Uncommitted. Preserve personal configuration and historical APKs. Use only the normal Android build with checked-in art. No private overlay or init script. No TOCP, receiver, cryptography, setup or launcher changes.

MainActivity, PadInput, PadLayout, MobilePad and controller resources implement cutout-aware scaling, settings, neutral editing and per-panel local placement. Level 3 review caught a missing mouse canvas restore, cross-panel persistence loss and targets hidden under the gear. Corrected all three. LayoutEditorTest adds seven cases. One initial half-axis assertion missed by one count after relative-coordinate rounding. Final tolerance is one axis count.

Commands below passed. The Android command also passed in a fresh local clone of the base with only the pending Android source changes copied in, using cached dependencies. Both runs passed 49 tests, no skips, lint 0 errors and 11 warnings including a button-order warning suggesting the existing order. Both APKs had identical uncompressed entries. All 24 PNGs matched the project sources. Go vet, build and 21 tests passed.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
(cd experiments/04-manual-controller && files="receiver.go pairing.go receiver_test.go pairing_test.go" && go vet $files && go test -count=1 -v $files && go build -o ../../build/phase35/toc-receiver receiver.go pairing.go)
apk=android/app/build/outputs/apk/debug/app-debug.apk
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose "$apk"
adb install -r "$apk"
bash android/test-startup.sh
git diff --check
```

Installed SHA-256 `44bcf09010c0914c0036d3ae8dc099392f4b47951b89c6b664aad39e9e291fea`, v2 debug signature. A34 cold launch 415 ms. [Measured geometry and editor trial](docs/validation.md#phase-35-galaxy-a34-geometry-and-editor) used real captures and a synthetic phone-only UDP sink. Default layout restored, disconnected in portrait. No PC injection or firewall changes. Next, obtain maintainer approval in the full PIN combat/mouse trial. Use a persistent release signing key for distribution. No release, commit or push.

## Phase 3.4 maintainer approval and publication

The maintainer approved the new setup and launcher appearance on the Galaxy A34, reported that everything worked normally, and supplied three actual device screenshots (portrait pairing, advanced settings and launcher icon). The implementation was committed as `692b7fc` and the images as `2b8e9a1`, both on remote main. The previous local checkpoint below records pre-device automated verification, not the current publication state. The images are original supplied JPEGs and must not be replaced by mockups. No APK, extracted theme resource directory, certificate/key file or personal OpenCode configuration was found in the verified remote tree.

ChatGPT updated public documentation only. No new build, automated or instrumented device test was executed during publication. The maintainer's functional approval closes the Phase 3.4 visual work; formal rotation, focus/neutralization and failure-mode checks remain part of the final regression. Preserve the approved setup and icon. Next: Phase 3.5, measure real landscape bounds/insets and correct only the remaining combat alignment and touch ergonomics, then Phase 3.6 final gameplay validation. No scope expansion, public issues or external contribution requests.

## Phase 3.4 setup and app identity (2026-12-16)

Codex owns the local, uncommitted changes on main. `git fetch origin main` and `git merge --ff-only origin/main` advanced 04e1dc0 to 6fa2c28. Personal untracked configuration and the earlier private APK were preserved. No commit, push or publication authorized.

- MainActivity and the manifest keep setup and pairing in portrait. The existing ready callback requests sensor landscape after authenticated UDP acknowledgement in PIN mode. Explicit legacy mode retains its original readiness rules. Rotation keeps the Activity and sender, reapplies insets and leaves focus reset and pause shutdown in place. Content precedes WindowInsetsController access.
- Native XML setup includes the hand, scrollable fields, touchpad and collapsed advanced options. The adaptive and fallback launcher resources use a relative symlink to the original branding PNG. MobilePad reads the same sampled image from drawable-nodpi to avoid duplicate packaging. No control redesign, TOCP, crypto or receiver change.
- Level 3 independent review identified early touch acceptance during rotation and a misleading checked touchpad in incompatible modes. The pad now waits for landscape dimensions and focus before accepting touches. Incompatible modes clear the checkbox. A window forced to remain portrait cannot display the pad. The target is a full-screen phone.
- The initial anydpi fallback was stripped at minSdk 26. The final mdpi fallback and anydpi-v26 adaptive resource are present in both APKs. AAPT2 confirmed the adaptive launcher on the private build.

Local verification used JDK 25, Gradle 9.3.1 and SDK 36. Commands below exited 0. Both builds passed 42 unit tests with no skips. The private run reused the test task, then passed a forced rerun. Both lint reports show 0 errors and 10 warnings, including orientation restrictions, monochrome icon support and existing platform, trust manager and accessibility warnings. Both signatures verified. The ignored local checker matched the original logo byte for byte and all 23 control PNGs per theme by RGBA. The local script harness accepted the expected sequence and rejected simulated recreation, early disconnect and exposed legacy settings.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
cp android/app/build/outputs/apk/debug/app-debug.apk build/phase34/public.apk
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon -I ../assets/terraria/theme/local-theme.gradle :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
cp android/app/build/outputs/apk/debug/app-debug.apk build/phase34/private.apk
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon -I ../assets/terraria/theme/local-theme.gradle :app:testDebugUnitTest --rerun)
for apk in build/phase34/{public,private}.apk; do "$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"; done
assets/terraria/.venv/bin/python build/phase34/check.py
cp -n build/phase34/private.apk assets/terraria/theme/toc-34-private.apk
cmp build/phase34/private.apk assets/terraria/theme/toc-34-private.apk
bash -n android/test-startup.sh
shellcheck android/test-startup.sh
git diff --check
```

Private APK SHA-256 `e9e5cc32b14b80f85cb0b4941208172ad112e664736505e0bb27f082a086ce53`. Next, after device authorization, run the [Galaxy A34 trial](docs/validation.md#phase-34-setup-and-rotation-trial-pending). No ADB installation, device startup, screenshots, live pairing, session continuity, focus loss, keyboard, launcher or gameplay validation was performed for this candidate.

## Maintainer-only backlog (2026-12-16)

The maintainer requested removal of public issue tracking and contribution solicitation. The 18 issues were exported to a private Markdown backlog and closed without public comments. Do not open new issues or seek external contributions unless the maintainer explicitly changes this decision. Continue using CODEX.md and technical documentation for internal continuity. The maintainer subsequently confirmed the personal-project model: the source remains public under GPL-3.0, without a community participation structure. Standalone contribution, conduct, reporting and accessibility-policy files are removed; technical safety and accessibility requirements remain in pairing and design documentation. The connector cannot permanently delete issues or change repository feature settings; those operations require the maintainer's GitHub CLI or settings.

## README and documentation cleanup (2026-12-16)

ChatGPT reorganized the public README on main at the maintainer's request. The protocol now has its own [TOCP overview](docs/tocp.md), with detailed pairing and wire references retained. Architecture, receiver modes and validation details are consolidated in [scope](docs/scope.md). The front page retains the original project motivation, actual Phase 3.3 JPEG captures, a short feature/status summary and essential links. Badges share one palette and include icons; Rust is labeled by language only, with its experimental role stated in the architecture documentation. Public development badges show ChatGPT and Codex CLI only. Historical OpenCode workflow records and agent permissions were not changed. No application code, images, APKs or runtime configuration were changed; no new device or application tests were needed. Verify local state and fast-forward main before resuming the existing gameplay validation backlog.

## Main integration checkpoint (2026-12-16)

The maintainer published the Phase 3.2 revision and Phase 3.3 implementation, including the Android startup fix, in `da7d57f` (22 files). ChatGPT verified the remote commit and tree, reconciled documentation and prepared this main integration. The earlier three mobile commits were already fast-forwarded into main at `f91cc3f`. Application source is unchanged by this documentation and helper update. Local working tree and device state were not independently inspected during integration.

- The maintainer exercised FIGHT and MOUSE on Galaxy A34 and reported a usable initial gameplay experience. Captures show both modes, not individual in-game item actions. Right-side alignment remains unresolved; prior inset changes did not fix the observed geometry. Retain these pending checks for focused validation.
- The maintainer rejected the reconstructed layout previews from `b1897ff` and published three original Galaxy A34 screenshots in `68bbf0b`. The README now uses the actual combat and mouse captures, and the design documentation includes the third capture without the mouse switch. These screenshots show the optional local theme; the public source build uses independent artwork. Do not substitute mockups for real captures without approval. The generated SVG previews were removed from the current tree. No APK or extracted theme resources were published.
- The public [session helper](start.sh) preserves explicit consent and accepts yes in any case. Bash syntax and confirmation matching were checked; live firewall execution of the revised helper was not performed. The receiver remains unprivileged.
- Previously reported checks: 42 Android tests, 21 Go tests, race/checkptr, vet, signed builds and real-device startup correction. No fresh Android build, Go suite or gameplay test was run during remote integration.
- The maintainer authorized consolidation on main and deletion of the feature branch after integration. Verify refs before resuming, fast-forward the local main, preserve personal untracked configuration and ignored artifacts. Next task: reproduce real window and touch geometry, then refine mouse navigation and validate inventory/chests/flight.

## Phase 3.3 startup fix (2026-12-16)

Codex, local feature/mobile-experience at f91cc3f. Android 17 crash history (activity exit-info and Dropbox) confirmed the failure in MainActivity.immersive. Setup now installs its content before requesting the window insets controller. Both controller-mode calls already follow content installation.

The following checks exited 0 with 42 tests passed, no skips, lint 0 errors and 10 warnings. The private APK launched cold in 491 ms on Galaxy A34 SM-A346M. MainActivity remained top resumed with the pairing PIN visible and no new crash in exit-info. This supersedes the installation status below for startup only. Pairing and gameplay remain pending separate validation.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon -I ../assets/terraria/theme/local-theme.gradle :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
cp android/app/build/outputs/apk/debug/app-debug.apk assets/terraria/theme/toc-private.apk
apk=assets/terraria/theme/toc-private.apk
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"
adb install -r "$apk"
bash android/test-startup.sh
git diff --check
```

## Phase 3.3 local candidate (2026-12-16)

Codex owns the integration on `feature/mobile-experience`, HEAD and remote `f91cc3f`. The Phase 3.2 working tree remains uncommitted and its approved artwork is unchanged. Keep the untracked personal configuration. Visual approval covers the prior design only. New geometry, ergonomics, inventory and world interactions await device and gameplay approval.

- MainActivity uses visible bars, mandatory gestures and physical cutouts. The observed shift is consistent with hidden bar reservations (42 px top, 67 px right on a 1170 × 540 image), inferred without runtime telemetry. PadLayout now lets sticks capture unclaimed points up to 70 units. No desktop preview establishes real insets.
- MobilePad and PadInput add explicit local MOUSE/FIGHT, a relative pad and independent held clicks. BAG remains Y and the hand remains B. PinPairing and InputBuffer implement the [TCP3/TOC3 extension](docs/pairing.md#phase-33-mouse-extension). Go pairing.go and receiver.go add the matching opt-in mouse path. Neither the old mobile mode nor classic enables a mouse. Use `-mouse` alone with the phone checkbox.
- Level 3 independent review covered authentication, ordering, ACK replay handling, partial writes and cleanup. The review identified final pointer samples discarded at click and lift boundaries. MainActivity now samples navigation contacts before those edges. No other blocking findings. Real Android lifecycle and uinput behavior remain unverified. Tests use simulated output and loopback only.
- Local commands below used JDK 25, Android SDK 36, Gradle 9.3.1 and Go 1.27.5. Helpers under build are ignored local artifacts.

```sh
(cd experiments/04-manual-controller && files="receiver.go pairing.go receiver_test.go pairing_test.go" && gofmt -l $files && go vet $files && go test -count=1 -v $files && go test -race -gcflags=all=-d=checkptr=2 -count=1 $files && go build -o ../../build/toc-mouse receiver.go pairing.go)
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon -I ../assets/terraria/theme/local-theme.gradle :app:testDebugUnitTest :app:assembleDebug)
cp android/app/build/outputs/apk/debug/app-debug.apk assets/terraria/theme/toc-private.apk
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue)
assets/terraria/.venv/bin/python build/mobile33/check.py both
for apk in assets/terraria/theme/toc-private.apk android/app/build/outputs/apk/debug/app-debug.apk; do "$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"; done
bash -n build/mobile33/session.sh
git diff --check
```

All final commands exited 0. Go passed 21 tests and race/checkptr with clean vet and formatting. Android passed 42 tests (13 buffer, 6 mouse, 7 pad input, 9 layout, 7 pairing), no skips. Initial lint rejected an obsolete system bar constant. After correction lint reported 0 errors and 10 warnings. Both APKs verified and all 23 drawable PNGs matched the respective private or independent RGBA sources. Only the project logo appeared under APK assets. The earlier private APK was retained separately. Session helper syntax was checked only. No install, receiver launch, firewall edits or live injection.

Next, obtain separate authorization for the [device trial](docs/validation.md#phase-33-local-navigation-trial). Check LAN isolation, the game profile and Steam Input before evaluating mouse sensitivity, switching input devices, sustained flight and cancellation.

## Phase 3.2 revised mobile candidate (2026-12-16)

Codex owns the uncommitted revision on `feature/mobile-experience`, local and remote head `f91cc3f`. It builds on four existing working-tree edits. Leave the personal untracked configuration alone. Device approval remains pending. Earlier device results below apply to the previous candidate.

- Android `PadLayout`, `MobilePad`, `PadInput`, the independent flight glyph and two test suites implement the [revised controls](docs/design/README.md#phase-32-preview). The descending two-column request supersedes the horizontal trial. The slot outline remembers a local request only. MOVE can share the existing jump bit with the dedicated button. Stick travel remains 70 logical units. Initial touch radii are 57 to separate adjacent targets. No receiver, pairing or wire changes.
- Level 3 focused review found that the initial flight target extended into the resting stick center. Reduced its radius to 10 and tested the upper edge and independent release. A separate local art inspection checked 1,573 sprites. Private resources require explicit debug overlay activation. The rendered comparison uses compiled geometry and decoded APK resources with an approximate background, without system insets. Keep the comparison and APK local.
- Verification from the repository root used JDK 25, Android SDK 36 and Go 1.27.5. The temporary helper scripts below are local evidence only.

```sh
(cd experiments/04-manual-controller && files="receiver.go pairing.go receiver_test.go pairing_test.go" && gofmt -l $files && go vet $files && go test -count=1 $files && go test -race -gcflags=all=-d=checkptr=2 -count=1 $files)
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon -I ../assets/terraria/theme/local-theme.gradle :app:testDebugUnitTest :app:assembleDebug)
cp android/app/build/outputs/apk/debug/app-debug.apk assets/terraria/theme/toc-private.apk
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue)
bash build/mobile32/layout.sh
assets/terraria/.venv/bin/python build/mobile32/check.py both
assets/terraria/.venv/bin/python build/mobile32/measure.py
for apk in assets/terraria/theme/toc-private.apk android/app/build/outputs/apk/debug/app-debug.apk; do "$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"; done
git diff --check
```

Checks passed. Go formatting listed no differences. Android ran 34 tests with zero skips or failures (13 buffer, 7 input, 7 geometry, 7 pairing). The subsequent normal debug build reused the test result. Lint reported 0 errors and 10 warnings. Both signatures verified. Each APK matched all 23 expected drawable PNGs pixel for pixel. The normal build contained the independent set and only the project logo under assets.

Next, with separate device authorization, verify the safe edges, both thumb groups, all ten keys, two-thumb sustained jump plus opposite aim/use, cancellation and reconnect on a safe world. Interaction remains gamepad B. Inventory click equivalents and hook drag remain open. No installation, live receiver session or gameplay test was performed for this revision.

## Phase 3.2 Mobile Experience (2026-12-16)

Codex owns the local candidate on `feature/mobile-experience` based on approved commit `4cc8644`, also verified as the remote branch head. The maintainer subsequently authorized the Galaxy A34 test with temporary network isolation. The implementation remains uncommitted. Preserve the personal untracked `opencode.json`. The ten private reference JPEGs stayed outside the project.

- Android `PadLayout`, `PadInput`, `MobilePad`, `MainActivity` and original drawable resources implement the [expanded layout](docs/design/README.md#phase-32-preview). The preview uses compiled geometry and project artwork. The Phase 3.1 approval remains the baseline.
- `InputBuffer` queues slot transitions alongside button edges. `PinPairing.kt` and Go `pairing.go` distinguish [mobile PIN](docs/pairing.md#phase-32-compatibility) from classic before delivering a session key. The mobile packet adds one byte. The classic PIN and manual token formats remain separate. `receiver.go` creates a restricted keyboard after successful mobile pairing only. No new dependencies.
- Level 3 independent read-only review covered transport, ownership, mixed output and failure cleanup. The review identified UDP truncation at the ACK receive boundary and a missing partial keyboard press test. Android now receives one extra byte to reject oversized ACKs. A simulated short keyboard write after a successful gamepad write verifies forced neutral frames on both devices. Focused reinspection found no outstanding blocker.
- Keep the [future requirements](docs/design/README.md#future-improvements) separate from implemented controls. Prioritize gameplay, ergonomics and feedback. Extend TOCP only to meet a concrete application need.

Local verification used Go 1.27.5, JDK 25, Gradle 9.3.1 and SDK 36. Commands ran from the repository root.

```sh
(
  cd experiments/04-manual-controller
  files="receiver.go pairing.go receiver_test.go pairing_test.go"
  gofmt -l $files
  go vet $files
  go test -count=1 -v $files
  go test -race -gcflags=all=-d=checkptr=2 -count=1 $files
  go build -o ../../build/toc-manual receiver.go pairing.go
)
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon --rerun-tasks :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue)
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose android/app/build/outputs/apk/debug/app-debug.apk
git diff --check
```

All checks passed. No gofmt differences. Go passed 18 tests including loopback, simulated output and race/checkptr. Android passed 31 tests with no skips (13 buffer, 6 pointer and action, 5 geometry, 7 pairing). Both suites use `testdata/mobile-state.hex`. Gradle executed 49 tasks in 51 seconds. Lint reported 0 errors and 10 warnings. The signed debug APK SHA-256 was `097c0ae51febc2fd797afe4cc4ca0ba537f5f877926bf570f00d6e8c2c913602`.

**Partially validated on the Galaxy A34. Phase 3.2 remains open.** The maintainer approved the overall design, direct selection of all ten slots, full map, minimap and inventory opening. The stick navigates inventory and pressing grapple works. Potion and buff effects remain unverified.

The [closed session](docs/validation.md#phase-32-galaxy-a34-trial) recorded 4,393 gamepad and 88 keyboard reports. All observed presses had releases, the final state was neutral and no SYN_DROPPED occurred. The slot trace covered only 1, 2, 3, 5, 9 and 10. Simultaneous LT and RT was not observed. The temporary firewall table and virtual devices were removed, both ports were free and ADB was disconnected.

Next, use the [maintainer feedback](docs/design/README.md#phase-32-device-feedback) for a horizontal 1–10 hotbar, smaller controls and smaller zoom buttons near the bottom. Inventory still needs left- and right-click equivalents. Drag aiming for grapple, pause and settings remain pending. This checkpoint records feedback only.

## Phase 3.1 Mobile Experience (2026-12-16)

**Approved by the maintainer on the Galaxy A34.** The [test record](docs/validation.md#phase-31-mobile-experience-2026-12-16) covers visual and functional approval of the existing controls, their placement and initial ergonomics. The [Android screenshot](docs/design/previews/terramobile.png) is an unchanged copy of the maintainer's capture.

Codex prepared Phase 3.1 on `feature/mobile-experience` from `05626d3`. The maintainer authorized installation, an isolated PIN test and publication on this feature branch only. Preserve the untracked personal `opencode.json` and exclude build outputs.

- `MainActivity.kt` defaults to the new landscape pad. **Use classic control layout** selects the previous 800 × 360 preset for one connection, independent of the pairing mode. `PadLayout.kt` shares positions between touch and drawing and fits the new controls inside stable bars, cutouts and gesture margins. The existing reset path runs when geometry changes.
- `MobilePad.kt` draws the project hand, two sticks, upper-outer JUMP and upper-left BAG. Turquoise shows touch and amber shows local USE. The five original PNGs in `res/drawable-nodpi`, the layout option in `res/values/strings.xml` and the existing branding PNG packaged through `android/app/build.gradle.kts` need no new dependencies. Updated the public and experiment 04 READMEs.
- The command mappings, 70-unit stick travel, USE thresholds, pointer release and neutralization logic are preserved. No new gestures, commands, transport, PIN, TOCP or Go changes. Desktop previews used the Kotlin geometry and artwork for visual inspection only.
- `PadLayoutTest.kt` covers safe bounds and separation, circular hit testing and ownership, wide-screen anchoring, the classic preset and zero usable space. During development a nullable logo decode failed compilation and API 28/29 inset reads failed lint. Both were corrected before the full rerun.

Verification ran from the repository root with JDK 25, Gradle 9.3.1 and Android SDK 36.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon --rerun-tasks :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue)
~/Android/Sdk/build-tools/36.0.0/apksigner verify --verbose android/app/build/outputs/apk/debug/app-debug.apk
git diff --check
```

All three commands exited 0. Gradle ran 49 tasks in 41 seconds. All 24 JVM tests passed (13 InputBuffer, 6 PIN and 5 layout), with no skips. Lint reported 0 errors and 10 warnings. The debug APK passed v2 signature verification. The packaged hand and five controls matched the source PNGs. APK SHA-256 was `8030bcac339741e384cfb91c15d5e5d2e180552bc0120dd34154e6b1ae9bc20f`.

The installed APK matched the tested build. The saved receiver identity was preserved. PIN pairing and authenticated UDP worked with the existing Go receiver. Cleanup verified the temporary firewall table was absent, TCP and UDP 45678 were free and the virtual gamepad was gone. ADB was disconnected.

Next, agree on the next control or gameplay improvement with the maintainer using the [design backlog](docs/design/README.md#future-improvements). Settings, individual control editing, icon customization, additional buttons, inventory navigation, touch selection, chest interaction and ergonomic refinements are proposals only. Evolve TOCP only as application needs arise.

## Historical PIN checkpoint (end of 2026-12-15)

The earlier audit used local `666f3ea` and remote `95b0fec`.

Read the [changelog](CHANGELOG.md#unreleased--2026-12-15) and [PIN hardware record](docs/validation.md#experiment-04-pin-pairing-2026-12-15) first. This checkpoint supersedes earlier task assignments and tentative pairing decisions below. The maintainer validated the correct PIN, authenticated UDP connection, ordinary Terraria controls, Android Home/background disconnection and return to setup on receiver shutdown. OpenCode reported 12 passing Go tests and 19 Kotlin tests, successful builds and lint with zero errors/10 warnings. No negative authentication hardware certification or full mobile gameplay acceptance is claimed.

**PIN integration complete.** The maintainer committed and pushed the tested candidate as `eeed01a` (10 changed files). Pull request [#1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1) merged into main at `a93bd0c` after reconciling shared documentation with main. Verified matching Git blob SHAs for the Kotlin/Go input and pairing sources, pairing tests and PIN state/ACK vectors against `eeed01a`. No source modifications or further phone tests were made during integration. The local checkout may still be on feature/pin-pairing; verify status, switch to main and fast-forward from origin/main before beginning work. Preserve the personal untracked `opencode.json`; do not stage it. The maintainer removed the temporary firewall table without a reported error and disconnected ADB. Verify cleanup and reestablish effective isolation before any new live tests.

**Next product task:** Mobile Experience, original pixel-style icons and buttons, geometry, upper-outer jump, two-thumb flight and aiming, then supported action expansion. Maintain the working preset and transport. Refer to [design](docs/design/README.md). ChatGPT resumes coordination and direct work; Codex preferred for local implementation/tests, OpenCode only when necessary. Do not resume interrupted agent sessions or repeat audits automatically.

## Current stage (historical Phase 2 checkpoint)

Phase 1 completed on 2026-12-15 at `be012ef`. The maintainer approved the [session results](docs/validation.md#experiment-04-phase-1-2026-12-15), including combined AIM + USE in Terraria. The Phase 2 changes started from that clean commit, verified against GitHub. Codex reported five passing Go tests and thirteen Kotlin tests. The build was installed and exercised on hardware. See the [Phase 2 record](docs/validation.md#experiment-04-phase-2-2026-12-15). The maintainer subsequently pushed the Phase 2 commits through `4f7dbfb`. Independent full patch review was not established.

## Working environment (dated observations)

- Local repository: `~/Projects/touch-of-cthulhu`, main branch. Fedora Workstation 45, linux/amd64, kernel 7.3.8-300.fc45 at audit time; Core i7-3770, GNOME/Wayland, 1366x768 display at approximately 60 Hz.
- Android test device: Galaxy A34, Termux, wireless ADB, 5 GHz Wi-Fi in previous tests. No compatible USB cable available for testing at the checkpoint.
- Observed tools: Go 1.27.5, Rust/Cargo 1.100.0, Python 3.15.2, JDK 25, Gradle 9.3.1, AGP 9.1.1, SDK platform 36, Build Tools 36.0.0, Platform Tools 37.0.3. Confirm current versions instead of assuming.
- Android SDK: `~/Android/Sdk`; local Gradle executable: `~/.local/opt/gradle-9.3.1/bin/gradle`. Gradle was still outside PATH during Phase 2. The SDK ADB and Fedora-packaged ADB coexist.
- Terraria installed metadata: 1.4.6.2, FNA 26.3.0.0 and bundled SDL3. Runtime-loaded libraries and the per-game Steam Input path are unverified.
- Local Terraria configuration directory: `~/.local/share/Terraria/`. Read relevant settings only; back up before authorized edits. Never publish full personal configuration.

## Evidence and experiments

| Experiment | Recorded result |
| --- | --- |
| 01 Go/uinput | Steam recognized virtual Xbox 360 controller; Terraria movement confirmed |
| 02 Go + Python/Termux UDP | 1,334/1,335 matching ACKs; observed median RTT 8.67 ms; movement confirmed |
| 03 Rust UDP | 1,353/1,354 matching ACKs; observed median RTT 8.68 ms; equivalent in-game validation not established |
| 04 Kotlin + Go manual | Initial APK installed wirelessly; movement, separate USE, inventory opening, multitouch and release reported working |
| 04 jump revision | LT replaced A; jump and sustained wing flight confirmed in Journey mode |
| 04 combined AIM + USE | After an earlier ADB failure, the rebuilt APK installed over wireless ADB. SHA-256 matched on the A34. Maintainer reported successful use in Terraria |

The Python sender polls ACKs during sending and closes without a dedicated final drain. An absent final ACK may be a measurement artifact, not demonstrated network loss. The Go/Rust figures do not establish either language's superiority, one-way delay or touch-to-display latency.

Phase 1 ran without sudo. Evdev showed all eight aim sectors with RT, opposite movement and aim, 59 RT presses and releases, 71 LT activations and neutral axes at the end. Simultaneous LT + RT was not observed in the sampled states. The gameplay report does not certify every direction, item or flight combination.

The temporary nftables chain counted 31,262 phone matches and one discarded local probe. The receiver stopped, the virtual joystick disappeared, the port was released, the temporary table was removed and ADB was disconnected. Restore effective peer isolation before another live run. The original firewall allows a broad UDP range.

Inventory opens but is not comfortably navigable. UI scale was corrected from approximately 0.489 to 1.0 in local game settings.

## Historical implementation before PIN pairing

- Kotlin: `android/app/src/main/java/io/github/kayowillian/touchofcthulhu/MainActivity.kt`. Native Canvas, MotionEvent, view heartbeat and dedicated UDP sender. Adjacent `InputBuffer.kt` handles immutable states, ordered button transitions, cancellation and big-endian encoding.
- Go: `experiments/04-manual-controller/receiver.go`. Single-peer UDP receiver and virtual gamepad.
- Current app shows MOVE, AIM + USE, JUMP and BAG on black landscape canvas. Right stick engages RT at 20% radial travel and releases at or below 15%, or on release/cancel. The Phase 1 maintainer report applies to the previous sender and receiver.
- Experimental manual format: 30 bytes, big-endian, UDP 45678. Token 16 bytes, sequence uint32, LX/LY/RX/RY int16 each, button mask uint16. Bits 0/1/2 map to LT/RT/Y. No ACK or version field. Nominal watchdog 150 ms, peer expiry about 2 s, idle sender wait 8 ms (not a guaranteed 125 Hz rate).
- Earlier 23-byte format is incompatible; see [protocol PoC](docs/protocol-poc.md) and [manual experiment](experiments/04-manual-controller/README.md).

## Known gameplay bindings

The Custom profile was reconfirmed before Phase 1. Reinspect before testing.

| Action | Gameplay | Gamepad UI |
| --- | --- | --- |
| Primary use / confirm | RT | A |
| Secondary use | B | LB |
| Movement / navigation | Left stick | Left stick / D-pad |
| Jump | LT | No direct binding found |
| Inventory | Y | B or Y |
| Hotbar previous/next | LB/RB | LT/RT |
| Smart Select | Right stick click | Back |
| Smart Cursor | Left stick click | RB |
| Grapple | B | X |
| Mount | A | Right stick click |
| Lock-on | X | Not mapped |

Right-stick profile deadzones were zero. InvisibleCursorForGamepad and SmartCursorToggle were true. None proves the cause of ineffective aiming. Current UI mode lacks A and RT may change hotbar selection in inventory. Future explicit navigation mode needs a user-accessible resynchronization mechanism because opening/closing may be ignored by the game.

## Audit backlog and priorities

| ID | Finding | Status |
| --- | --- | --- |
| H01 | FedoraWorkstation zone allowed broad TCP/UDP high-port ranges including UDP 45678. A narrow allow rule alone was insufficient to restrict peer access. | Mitigated temporarily in both sessions. Repeat the isolation check before each live run |
| H02 | Steam udev uaccess rule and ACL allowed current user write access to /dev/uinput. | Confirmed unprivileged gamepad creation in both phases. Recheck ACL each session |
| H03 | Plaintext token lacks production cryptographic authentication/integrity. | Experimental limitation; no untrusted deployment |
| H04 | Latest-state-only Kotlin publication can erase fast press/release pairs. | All attempted BAG toggles reported successful. No per-tap correlation or guarantee for briefer inputs |
| H05 | A stalled UI can leave sender retransmitting stale non-neutral state, satisfying network watchdog. | Local fix with independent UI heartbeat and stale gesture reset. Real UI stall test pending |
| H06 | Go emits individual SYN_REPORTs for each axis/button change. | Grouped reports observed on hardware. Partial write recovery tested with a fake writer |
| H07 | Pointer-to-uintptr conversion through ioctl helper needs Go memory-safety review. | Typed setup arguments converted only in syscall.Syscall. Gamepad creation succeeded with the revised calls |
| H08 | Combined AIM + USE needed gameplay validation. | Positive reports in both phases. Individual directions verified at evdev only |
| H09 | Gameplay and inventory mappings differ. | Need explicit UI navigation/confirm/cancel |
| H10 | Separate movement, jump and aim require three contacts for simultaneous flight/combat. | Need configurable two-thumb jump/flight gesture |

## Phase 2 local implementation (2026-12-15)

- H04/H05. A FIFO holds at most 32 button-mask transitions. Pure axis changes update the latest state. At 100 ms of queued age, overflow or a 150 ms UI heartbeat gap, pending work is discarded and output returns to neutral. A 32 ms main-thread heartbeat keeps a stationary hold valid. Reset clears pointer ownership and rejects old gestures. The limits are provisional. Sender shutdown attempts three neutral datagrams, including after a send failure.
- H06/H07. The receiver validates its bind address and opens the UDP socket before creating uinput. One write contains the entire changed frame. On a short or failed write, the receiver exits and attempts a full neutral frame before device destruction. A persistent write failure can still prevent neutralization. The Go pointer conversion now follows [unsafe.Pointer rule 4](https://pkg.go.dev/unsafe#Pointer).
- The layout, hysteresis, button assignments and 30-byte packet remain unchanged. Both suites use `experiments/04-manual-controller/testdata/manual-state.hex`. JUnit 4.13.2 is a test-only dependency. No production dependency was added.
- Baseline artifacts were preserved locally under ignored `build/phase1/` before rebuilding the default outputs. See the [validation record](docs/validation.md#experiment-04-phase-1-2026-12-15) for baseline hashes. The unchanged version code alone cannot identify which build is installed.

### Local verification

From the repository root, the following checks passed on 2026-12-15. Go ran five tests, also repeated with the race detector and strict pointer checking. Go vet reported no issues and gofmt listed no files. Thirteen Kotlin JVM tests passed with no skips. Gradle executed 49 tasks in 47 seconds. Android lint reported zero errors and nine warnings. The build also warned about SDK XML compatibility and deprecated back handling. APK v2 signature verification passed.

```sh
(
  cd experiments/04-manual-controller
  gofmt -l receiver.go receiver_test.go
  go vet receiver.go receiver_test.go
  go test -count=1 -v receiver.go receiver_test.go
  go test -race -gcflags=all=-d=checkptr=2 -count=1 receiver.go receiver_test.go
  go build -o ../../build/toc-manual receiver.go
)
(
  cd android
  ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon --rerun-tasks :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue
)
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose android/app/build/outputs/apk/debug/app-debug.apk
git diff --check
```

The initial Gradle run resolved test and lint dependencies online. Offline reproduction requires a populated cache. Tests used a simulated clock, sender and output writer. These automated checks preceded the separate hardware session below.

| Local Phase 2 artifact | SHA-256 |
| --- | --- |
| Go receiver | `9fef1df83663ec6e1a831e67ac1e93ba005579808cec494b67f3bde96fc22a34` |
| Debug APK | `6e09cb2f7e9040aa7820c3ee43748cc92f4165e20e3c5a12f4a757c9a6de2672` |

## Phase 2 hardware regression

Source commits `4b87054` and `685937b` match the reviewed implementation. The APK hash above matched the installed base APK. Linux recorded 24 complete Y pairs, 46 LT pairs and five RT pairs, eight aim sectors with RT and movement opposite to aim. There was no LT + RT overlap in the observed reports. The maintainer reported that every attempted BAG tap toggled the inventory, JUMP and AIM + USE worked and no input stuck. No independent in-game count was recorded. The last state was neutral. Temporary protection was removed after shutdown. Recheck isolation before another receiver run.

## ChatGPT handoff: Phase 3 and pairing (2026-12-15)

Codex is temporarily closed because its five-hour quota is low. ChatGPT is coordinating the next work; do not assume parallel local implementation. The maintainer requested that every meaningful decision and implementation be recorded here before Codex resumes.

- Phase 2 is the working baseline. Preserve the existing layout as a fallback, the input buffer, grouped evdev reports, watchdogs and the 30-byte experimental format for the first layout work.
- Codex completed a mobile design research report at the maintainer's local `~/Downloads/toc-mobile-design.md` (reported 7,253 words and 39 references). ChatGPT reviewed the provided report and checked relevant Go decoder and Kotlin buffer code at `ca01232`; the external references were not all independently revalidated. The report is a proposal, not an implemented or tested layout. Do not publish private local artifacts indiscriminately.
- The maintainer approved the mobile layout concept: see [design direction](docs/design/README.md), intended image `docs/design/mobile-layout-v1.png`. Verify the PNG exists on the actual branch. Preserve the independent hand logo, wordmark and concise themed public README.
- First gameplay changes: height-scaled anchored layout respecting safe insets, upper-outer jump, original pixel-style controls, opt-in left-thumb swipe/hold LT while moving, and Aim Only / Aim + Use. Keep unsupported buttons hidden; no simulated live inventory. Validate simultaneous LT/RT and opposing axes, stationary holds, cancellation and rotation on the A34. Exact geometry and thresholds remain proposed pending device trials.
- **New maintainer priority: replace manual entry of the 32-character temporary token with a six-digit PIN as early as practicable. QR code is a later option.** Pairing is a separate workstream, not permission to weaken authentication. See [pairing requirements](docs/pairing.md). Keep the existing token path until the new path is implemented, reviewed and validated; do not silently fall back to a weaker mode. That was the pre-implementation checkpoint; see the subsequent PIN handoff.

## PIN pairing implementation handoff (2026-12-15)

ChatGPT implemented the experimental candidate on [feature/pin-pairing](https://github.com/kayo-willian/touch-of-cthulhu/tree/feature/pin-pairing), based on main `e135b46`. Source and test documentation checkpoint: `0e8e98b7a857`. Main remains the working Phase 2 baseline; do not merge until the full build and hardware regression have been reviewed. No Codex tasks were issued. No local device, firewall, or uinput changes were made.

- Selected a dependency-free transitional design: pre-provision the exact receiver certificate SHA-256 fingerprint once, then authenticate the six-digit PIN over pinned TLS 1.3 on TCP 45678. This is not PIN-only first trust or PAKE; QR and PAKE remain future options. Provision via trusted ADB or manual copy, retain identity outside repository. The app remembers the fingerprint, not the PIN. Five total accepted TCP attempts and a 120-second single-use window.
- Fresh random 32-byte session key delivered only inside TLS; incompatible experimental 54-byte UDP input (TOC1, uint64 sequence, four axes, button mask, HMAC-SHA256). Same three mapped buttons and Phase 2 InputBuffer/gamepad implementation. Session binds to authenticated source IP and first neutral UDP source port. Non-increasing sequence and wrong HMAC are rejected; watchdog remains 150 ms nominal, PIN session ends after 2 s inactivity. Datagram content is authenticated, not encrypted. Delayed previously unreceived packets, ongoing authenticated liveness/ACK and detailed disconnect UI are open limitations.
- Files: `experiments/04-manual-controller/{receiver.go,pairing.go,pairing_test.go,testdata/pin-state.hex}`, Android `{MainActivity.kt,PinPairing.kt}` and `PinPairingTest.kt`. Updated feature branch AGENTS.md, manual experiment README and [pairing design/setup](https://github.com/kayo-willian/touch-of-cthulhu/blob/feature/pin-pairing/docs/pairing.md). Explicit legacy mode on both ends remains available.
- Evidence correction (2026-12-15): earlier claims of independently executed ChatGPT Go/Kotlin harness and TLS loopback checks lack a verified execution record and are withdrawn as validation evidence. Use the later OpenCode local test report and maintainer hardware observations instead.
- Next: on a clean local tree fetch and check out the feature branch, run full Go tests/build and Android test/assemble/lint using the commands in its pairing.md. Review source diff, including lifecycle and bounds. Before any authorized live run restrict BOTH TCP and UDP 45678 to the intended peer, provision identity, install debug APK and validate pairing and Phase 2 regressions. Confirm disconnect behavior and consider initial authenticated UDP ACK prior to merge. No mobile geometry/gesture changes yet. Do not spend Codex quota before the maintainer resumes it.

## Earlier planning notes (2026-12-15)

1. Prioritize the Terraria Mobile control layout, appearance and gestures with independently drawn artwork; retain the integrated experimental PIN transport. Focus on inventory navigation and two-thumb movement, flight and directional use. Preserve the validated bindings as a baseline.
2. Keep manual inventory mode recoverable when game and controller diverge. The controller cannot infer live inventory state. Compare intended input, evdev reports and visible gameplay separately for short taps and simultaneous controls.
3. Keep UI stall and output failure simulation distinct from device evidence. Recheck focus loss, long holds and disconnect with maintainer participation when authorized.
4. Develop TOCP requirements as gameplay and reliability needs emerge. Reserve a dedicated protocol/ specification and networking section. Evaluate continuous analog snapshots plus identifiable discrete actions, versioning, sessions, replay protection and established security (e.g. DTLS as a candidate, not a selected design). Add shared test vectors, synthetic capture examples, performance methodology and Wireshark decoding.
5. Build independent Rust toc-diagnostics incrementally: offline decoding/conformance, then sequence metrics, structured reports, evdev and benchmarks as justified. No second production receiver. USB, long-duration testing and boss acceptance remain future validation.

## Testing and open decisions

- Kotlin: normalization, hysteresis, pointer lifecycle, cancellation, fast transitions, UI responsiveness, reconnection.
- Go: decoder bounds, invalid packets, modular sequence wrap, peer ownership, watchdog, grouped output and partial failures with fake output.
- Cross-language: common vectors; invalid input and bounded fuzzing in isolated tests.
- Network: count sent, received, accepted, discarded and applied states separately; report RTT distributions and intervals without equating them to end-to-end latency.
- Open decisions: fixed vs dynamic aim origin, center-crossing behavior, jump gesture, inventory synchronization, logical-vs-physical action representation, pairing implementation and security (PIN-first UX selected; security mechanism open), supported platforms. Do not treat suggestions as frozen requirements.

## Shared agent policy (2026-12-15)

The maintainer approved Ponytail as the default engineering approach for ChatGPT, Codex and OpenCode (including all subagents). Follow the simplicity section in [AGENTS.md](AGENTS.md); it is the shared source of truth, not a new runtime dependency. OpenCode's read-only multiagent trial reported successful delegation and consolidation on local main `f35ab05`; it did not test or review the PIN feature branch. Prefer focused next tasks, minimal complete changes and evidence-based reviews. No changes to application code or local agent configuration were made for this policy.

## PIN completion handoff (superseded by end-of-day checkpoint)

OpenCode completed the scoped implementation and focused review, then the maintainer interrupted its slow hardware session. ChatGPT and the maintainer finished the manual positive tests. The final local candidate includes authenticated ACKs, first-ACK gating, five-second startup deadline, two-second active liveness, nonblocking sender shutdown with final neutral attempts and explicit certificate fingerprint precedence. The tested candidate has since been integrated into main; the next action is Mobile Experience, not another full audit. See the end-of-day checkpoint and validation record above.

## Agent workflow

Shared project skills are tracked in `.agents/skills/`; consult [the role assignment and triggers](docs/ai-workflow.md#shared-skills). Apply `toc-handoff` to material checkpoints and executor changes. The skills are now present on main alongside the PIN implementation; local skill discovery has not been certified. Sync local main safely before use.

ChatGPT coordinates with the maintainer and implements directly when practical. Codex is preferred for substantial local implementation and tests; OpenCode is optional when it is genuinely needed, including Codex unavailability. Savant coordinates DeepSeek for implementation and Iceman for focused independent reviews. Only one implementation owner at a time. Update this file before switching executors, including interrupted work, actual branch/base, local changes, test evidence, risks and next action. See [AI workflow](docs/ai-workflow.md). The maintainer approves scope and hardware validation.

Each handoff should state the current base commit, task, relevant files, constraints, tests, actual results and remaining blockers. Update this checkpoint after meaningful work. Keep full private audit reports and local credentials out of the public repository. Historical evidence belongs in experiment documentation; public project status belongs in README.md.

## References

- [Agent guidelines](AGENTS.md)
- [Public project status](README.md)
- [Changelog](CHANGELOG.md)
- [Scope](docs/scope.md)
- [Validation](docs/validation.md)
- [Initial protocol](docs/protocol-poc.md)
- [Rust experiment](experiments/03-rust-receiver/README.md)
- [Manual controller](experiments/04-manual-controller/README.md)
- [Mobile control research](docs/mobile-controls-research.md)
