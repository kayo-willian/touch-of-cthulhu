[English](../../../../experiments/03-rust-receiver/README.md) | **Português brasileiro**

# Experimento 03: receptor Rust

Status: Comunicação UDP validada na configuração de teste do Fedora/Android; confirmação de movimento no jogo pendente.

Este experimento Linux x86_64 livre de dependência transporta o receptor UDP para Rust usando o mesmo formato de pacote, identidade de gamepad virtual, mapeamentos de entrada, limite de watchdog e remetente Python do experimento 02. Não é um receptor de produção.

Da raiz do repositório:

```sh
mkdir -p build
rustc --edition=2024 --test experiments/03-rust-receiver/terraria-udp-rust.rs -o build/rust-receiver-tests
./build/rust-receiver-tests
rustc --edition=2024 -O experiments/03-rust-receiver/terraria-udp-rust.rs -o build/terraria-udp-rust
```

Pare o receptor anterior. Restrinja a porta UDP 45678 ao dispositivo de teste confiável usando o firewall local. Então execute:

```sh
sudo ./build/terraria-udp-rust -listen <LINUX_LAN_IP>
```

Use o remetente Python do experimento 02 existente no Termux com o novo token temporário. Mantenha o jogo em um mundo de teste seguro e pare o receptor após o teste.

Registre movimento, contagens de confirmação e RTT observado. O remetente antigo faz amostras de ACKs em seu intervalo de envio; testes repetidos com este remetente podem estabelecer compatibilidade básica, e não latência comparativa precisa. Um benchmark de desempenho justo requer recepção imediata de ACK, execuções repetidas sob condições equivalentes e medições de distribuição de latência. Nenhuma vantagem de desempenho foi estabelecida.

O token protótipo é transmitido em texto claro. Não use em redes não confiáveis nem exponha à Internet.

## Resultado inicial observado (2026-12-15, data local)

| Métrica | Go (execução anterior) | Rust |
| --- | ---: | ---: |
| RTT mediano observado | 8.67 ms | 8.68 ms |
| ACKs/datagramas enviados correspondentes | 1334 / 1335 | 1353 / 1354 |
| ACKs ausentes | 1 | 1 |

O remetente do Android relatou uma sessão de receptor Rust bem-sucedida. O movimento no jogo e o resultado do teste de unidade ainda não foram relatados para esta execução. Essas execuções separadas não estabelecem diferença de desempenho; o remetente pesquisa ACKs em aproximadamente 120 Hz e seu intervalo de pesquisa contribui para a medição. ACKs ausentes não significam necessariamente comandos de entrada perdidos. Credenciais de sessão e endereços privados são omitidos intencionalmente.
