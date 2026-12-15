# Contributing

Touch of Cthulhu is an experimental Android controller for vanilla Terraria on GNU/Linux. Read the [scope](docs/scope.md), [changelog](CHANGELOG.md), [agent guidelines](AGENTS.md) and [code of conduct](CODE_OF_CONDUCT.md) before contributing.

## Workflow

1. Check existing issues and discuss substantial features or protocol changes before implementing them.
2. Fork the repository, branch from current main and keep the change focused.
3. Follow the existing Kotlin/Go architecture and the Ponytail simplicity rules in AGENTS.md. Avoid unnecessary dependencies and unrelated refactors.
4. Add focused tests, update affected documentation and submit a pull request in English. Describe actual results and untested behavior.
5. Disclose material AI assistance and review all generated changes yourself. The author remains responsible for correctness, security and licensing.

## Local checks

From the repository root, using the documented Go, JDK, Android SDK and Gradle setup:

```sh
(cd experiments/04-manual-controller && gofmt -l .)
(cd experiments/04-manual-controller && go vet receiver.go pairing.go receiver_test.go pairing_test.go)
(cd experiments/04-manual-controller && go test -race -count=1 receiver.go pairing.go receiver_test.go pairing_test.go)
mkdir -p build
go build -o build/toc-manual experiments/04-manual-controller/receiver.go experiments/04-manual-controller/pairing.go
(cd android && gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug)
```

See [pairing](docs/pairing.md) for the current build and trusted local test setup. Do not perform real-device or firewall changes without the device owner's permission. Automated tests, evdev observations and gameplay results are different evidence levels.

## Security and assets

Report vulnerabilities using [SECURITY.md](SECURITY.md), not public issue templates. Never commit credentials, PINs, session keys, personal configurations, raw private captures, game saves or generated build artifacts. Use original or appropriately licensed artwork; do not redistribute extracted Terraria assets.

Contributions to project code must be compatible with [GPL-3.0](LICENSE). Identify third-party material and its license. Preserve existing attribution and license notices.
