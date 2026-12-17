[English](../../../receiver/README.md) | **Português brasileiro**

# Touch of Cthulhu para GNU/Linux

O GNU/Linux x86_64 exige Bash, OpenSSL, iproute2, nftables, sudo, coreutils e permissão de escrita em /dev/uinput para o usuário comum. Execute o receptor como seu usuário de desktop. Nunca o exponha à Internet.

## Instalar e executar

Baixe o APK assinado, pacote Linux e SHA256SUMS da [versão experimental v0.0.1](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1). O [guia de uso completo](../usage.md) abrange configuração do Android, controles, edição de layout e importação de texturas.

Verifique os arquivos baixados com `sha256sum -c SHA256SUMS` antes de extrair o arquivo Linux. No diretório extraído ou na raiz do repositório, execute:

```sh
./install.sh
toc
```

O instalador copia o inicializador e o receptor em ~/.local/lib/touch-of-cthulhu e vincula ~/.local/bin/toc. Inclua ~/.local/bin em PATH. Você também pode executar `./start.sh` aqui após provisionar a identidade do receptor. O instalador cria uma identidade de um ano somente se ambos os arquivos estiverem ausentes. Faça backup de ~/.config/touch-of-cthulhu com segurança. A chave de assinatura é uma credencial separada, exclusiva do mantenedor; os usuários não precisam dela.

Instale toc-android.apk. Insira a impressão digital SHA-256 impressa uma vez em Advanced settings. Selecione Enable touchpad (-mouse). Em uma LAN confiável, insira o telefone IPv4 no terminal, verifique a rota e aprove a regra de proteção temporária do nftables. Insira o IPv4 do PC e o novo PIN no Android. A entrada UDP é autenticada, mas não criptografada.

MOUSE controla o ponteiro da área de trabalho e pode clicar em outros aplicativos. Verifique qual janela está ativa. Para finalizar, desconecte e pressione Ctrl+C. Verifique se a tabela temporária desaparece. Uma interrupção forçada ou um prompt sudo com falha pode exigir a limpeza manual da tabela nomeada.

## Compilar e testar

Na raiz de origem com Go instalado, execute `./build.sh`. A saída é build/toc-receiver. Para Android use SDK 36, Gradle 9.3.1 e JDK 25.

```sh
(cd receiver && go test receiver.go pairing.go receiver_test.go pairing_test.go)
(cd android && gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug)
```

Consulte o [documento de pareamento](../pairing.md) para rotação de certificados, detalhes de protocolo e outros modos de receptor.
