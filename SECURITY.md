# Security policy

## Supported versions

Touch of Cthulhu is under active development. There is no stable release or guaranteed security-support period. Report issues against current main, including the affected commit when possible. Historical experiments and explicit legacy plaintext-token mode are not recommended for untrusted networks.

## Reporting a vulnerability

Use [GitHub private vulnerability reporting](https://github.com/kayo-willian/touch-of-cthulhu/security/advisories/new) if available for this repository. If it is unavailable, request a private contact method from the maintainer without publishing the vulnerability details. Do not open a public issue containing exploit details or secrets.

Include the affected commit, component, impact, minimal reproduction on an authorized test environment and suggested mitigation if known. Remove real PINs, tokens, session keys, private keys, identifying logs and private network information. Coordinate disclosure with the maintainer. As this is a small project, no fixed response or remediation deadline is promised.

## Safe use and known limitations

- The experimental PIN mode uses pinned TLS 1.3 and per-session HMAC-SHA256 authentication. Initial certificate trust must be established out of band.
- UDP input is authenticated, not encrypted. Sequence ordering does not guarantee the freshness of an unseen delayed datagram.
- Explicit legacy mode uses a plaintext token. There is no automatic downgrade.
- Restrict TCP and UDP 45678 effectively to the intended peer on a trusted local network. Never expose the receiver to the internet.
- Use least-privilege uinput access. Do not make device nodes world-writable.
- Hardware validation is limited; negative authentication and extended reliability tests are pending.

See [pairing design](docs/pairing.md) and [validation](docs/validation.md) for current evidence and limitations. Only test systems and devices you own or are authorized to test.
