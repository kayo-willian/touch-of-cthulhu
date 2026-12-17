[English](../../../../experiments/04-manual-controller/README.md) | **Português brasileiro**

# Experimento 04: controlador touchscreen manual

> Registro histórico. O [receptor oficial e instruções de instalação](../../receiver/README.md) agora mora em receiver/.

> A Fase 3.3 adiciona um mouse virtual opcional junto com o gamepad e o teclado restrito. O mantenedor testou as interfaces FIGHT/MOUSE no Android; ações individuais de jogo e alinhamento exato permanecem em aberto. Leia o [regras de pareamento e compatibilidade](../../pairing.md#extensão-do-mouse-fase-33).

O mantenedor relatou combinação de AIM + USE trabalhando em Terraria durante [Fase 1](../../validation.md#experimento-04-fase-1-2026-12-15). Durante o [Regressão de fase 2](../../validation.md#experimento-04-fase-2-2026-12-15), o mantenedor relatou alternâncias de BAG, JUMP e AIM + USE bem-sucedidas sem comandos travados. O observador Linux registrou 24 pares Y completos e nenhum LT e RT simultâneos.

O layout padrão do Android tem dois controles multitoque (MOVE e AIM + USE), uma divisa dupla para JUMP acima e fora do controle direito e uma bolsa para BAG no canto superior esquerdo. Um anel turquesa indica contato. Um anel âmbar no AIM indica entrada USE local. Selecione **Use classic control layout** antes de conectar para restaurar o layout anterior dessa sessão. O layout clássico usa o receptor original apenas para gamepad. O modo token legado mantém apenas a Fase 3.1 ou controles clássicos. Nenhuma arte proprietária ou dados do jogo estão incluídos. O receptor cria um gamepad virtual usando a mesma configuração de entrada Linux amd64 dos experimentos Go anteriores. Este é um experimento temporário, não o protocolo de produção.

## Wire format

| Seleção Android | Opção de receptor | Entrada | Saída |
| --- | --- | --- | --- |
| PIN do mouse | `-mouse` | TOC3 de 64 bytes | Gamepad, teclado e mouse restritos |
| PIN móvel | `-mobile` | TOC2 de 55 bytes | Gamepad e teclado restrito |
| PIN clássico | Nenhuma bandeira adicional | TOC1 de 54 bytes | Gamepad |
| Token legado explícito | `-legacy-token` | Protótipo de 30 bytes | Gamepad |

Todos os três modos PIN usam as mesmas credenciais TLS e ACK autenticado de 44 bytes. Veja [pareamento](../../pairing.md#protocolo) para os layouts exatos. A tabela a seguir descreve apenas o modo legado explícito.

Porta UDP 45678; 30 bytes, ordem de bytes da rede:

| Deslocamento | Campo |
| ---: | --- |
| 0 | Token temporário de 16 bytes |
| 16 | sequência uint32 |
| 20 | int16 deixou X |
| 22 | int16 deixou Y |
| 24 | int16 direito X |
| 26 | int16 direita Y |
| 28 | máscara de botão uint16 (bit 0 gatilho esquerdo, bit 1 gatilho direito, bit 2 Y) |

O receptor rejeita pacotes inválidos e números de sequência obsoletos, liga-se a um único ponto e tenta neutralizar as entradas após 150 ms de silêncio. O remetente Android envia o estado atual nas alterações de entrada e periodicamente, com um intervalo de inatividade nominal de 8 ms. O remetente agora preserva as transições dos botões dentro dos limites locais. Perda UDP, reordenação ou pesquisa de jogo ainda podem ocultar um toque curto. O modo legado não possui reconhecimento ou indicador de conexão verificada. Nenhuma reivindicação de desempenho é feita.

## Construir e testar

Da raiz do repositório:

```sh
mkdir -p build
go build -o build/toc-receiver receiver/receiver.go receiver/pairing.go
# Default PIN mode: follow ../../docs/pairing.md for certificate provisioning and launch.
# Legacy mode only, after verifying effective network restrictions and uinput access:
./build/toc-receiver -listen LOCAL_IPV4 -legacy-token
```

Crie o único APK de teste oficial do Android a partir da finalização da compra do repositório. A compilação padrão usa apenas a arte finalizada e não precisa de tema local ou script de inicialização. Use Android SDK 36 e Gradle 9.3.1 (AGP 9.1.1, Kotlin integrado). Se o Gradle não estiver no PATH, use a instalação descrita em [CODEX.md](../../CODEX.md):

```sh
cd android
gradle --no-daemon :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Verifique se a política de firewall eficaz restringe o UDP 45678 ao telefone confiável pretendido antes de iniciar o receptor. Uma regra de permissão restrita por si só não substitui as permissões amplas existentes. Para regressão herdada, marque explicitamente a caixa de seleção herdada do aplicativo, insira o IPv4 local do receptor e o token temporário e concentre o Terraria em um mundo de teste seguro. Teste os dois manípulos, os toques simultâneos e cada botão. JUMP mapeia para LT; o controle direito combina mira analógica e uso de RT; BAG mapeia para Y. O comportamento real do Terraria deve ser verificado. Pare o receptor após o teste.

Este protótipo requer acesso ao uinput. O modo legado usa um token não criptografado; O modo PIN usa UDP autenticado e não criptografado. A sessão 2026-12-15 confirmou a criação do gamepad sem sudo na máquina de teste. Não use sudo como padrão nem torne o dispositivo gravável mundialmente. Nunca o exponha fora de uma rede de teste local confiável. O espelhamento de inventário, os modos de precisão, a latência medida e a validação de USB são adiados.

## Navegação do mouse da Fase 3.3

Compile `build/toc-receiver` e use o [auxiliar de sessão isolada](../../pairing.md#auxiliar-de-sessão-local-da-fase-33). Selecione **Enable touchpad (-mouse)** no Android. Não combine `-mouse` com `-mobile`. MOUSE/FIGHT alterna localmente, com BAG permanecendo independente. O receptor emite movimento relativo e botões esquerdo/direito por meio de entrada. Veja [Formato TOC3 e confiabilidade](../../pairing.md#extensão-do-mouse-fase-33), o [vetor compartilhado](../../../../receiver/testdata/mouse-state.hex) e [teste do dispositivo](../../validation.md#teste-de-navegação-local-fase-33). A roda e a garra direcional permanecem adiadas.

## Tratamento de entrada da Fase 3.2

Com `-mobile`, uma troca de PIN bem-sucedida permite um segundo [dispositivo de entrada](https://docs.kernel.org/input/uinput.html) com apenas 16 chaves permitidas. O receptor Go compara os estados retidos e grava as alterações em um quadro por dispositivo. Não há commit atômico em dois dispositivos. Uma gravação com falha interrompe a sessão e força uma tentativa de liberação completa em ambas. O watchdog, o caminho de desligamento e a redefinição do ponteiro do Android cobrem o teclado e também o gamepad. Eventos importantes podem atingir outro aplicativo se o foco do PC mudar.

A fila limitada existente agora rastreia as bordas da hotbar junto com as alterações dos botões. O [vetor móvel compartilhado](../../../../receiver/testdata/mobile-state.hex) usa uma chave sintética de 32 bytes contando de 0 a 31, sequência `0102030405060708` (hex), eixos −32768, 32767, −1 e 4660, todos os 16 bits definidos e slot 10.

## Tratamento de entrada da fase 2

- O remetente enfileira até 32 alterações de máscara de botão em ordem. Cada transição concluída carrega seus eixos originais. A máscara atual usa os eixos mais recentes. As alterações pendentes são drenadas sem a espera ociosa de 8 ms. Uma redefinição descarta entradas enfileiradas e envia neutro antes de qualquer novo gesto.
- Enquanto o pad está conectado, o thread main agenda uma pulsação a cada 32 ms. Um intervalo de 150 ms, uma alteração na fila com 100 ms ou estouro de fila invalidam o gesto. A thread de trabalho envia neutro até que a visualização limpe a propriedade do ponteiro. É necessário um toque novo. As retenções estacionárias permanecem válidas enquanto a IU responde. Estes são limites provisórios, sujeitos a agendamento de threads.
- O receptor Go envia eixos e botões alterados em uma gravação, terminando em um SYN_REPORT. Registros de estado inalterados não produzem eventos. Uma gravação falhada ou curta encerra a sessão e aciona um quadro totalmente neutro de melhor esforço antes da destruição do dispositivo. Um erro de saída persistente pode impedir a entrega da versão.
- O formato da ligação, os mapeamentos de gatilho e os limites de 20%/15% AIM + USE permanecem inalterados. Ambos os conjuntos de testes usam [o mesmo vetor sintético de 30 bytes](../../../../receiver/testdata/manual-state.hex).

Execute os testes locais na raiz do repositório. Os testes TLS usam um ouvinte de loopback temporário. Nenhum telefone ou acesso de entrada é necessário. JUnit é usado apenas pelos testes JVM do Android.

```sh
(cd receiver && go test receiver.go pairing.go receiver_test.go pairing_test.go && go vet receiver.go pairing.go receiver_test.go pairing_test.go)
(cd android && gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug)
```

## Resultado inicial da compilação do Android

O testador relatou `BUILD SUCCESSFUL in 2m 8s` com 34 tarefas acionáveis executadas usando Gradle 9.3.1. A compilação Kotlin emitiu um aviso de descontinuação para `onBackPressed()`, não uma falha de compilação. Naquele ponto de verificação histórico, a instalação e a jogabilidade do APK ainda não haviam sido verificadas; veja os relatórios subsequentes abaixo.

## Relatório inicial de jogo manual

O APK de depuração foi instalado via ADB sem fio. O testador relatou boa movimentação, uso/ataque e abertura de inventário bem-sucedidos, toques simultâneos e liberação bem-sucedida de controles. O botão de pular não funcionou; apesar de inicialmente marcar a mira como funcionando, o testador esclareceu que o stick AIM não teve efeito perceptível. A navegação no inventário era difícil. Trate a mira eficaz e o movimento/mira simultâneos como não verificados até ser testado novamente. Não há suporte para latência ponta a ponta, confiabilidade sustentada ou declarações de mapeamento completo. Próximo: inspecione eventos de entrada brutos do Linux e ligações no jogo/Steam antes de alterar os códigos dos botões; em seguida, melhore o layout de toque e a interação do inventário.

## Verificação de entrada bruta do Linux

Uma captura de teste subsequente do gamepad virtual mostrou cinco pares de pressão/liberação BTN_SOUTH, 352 alterações ABS_RX e 352 ABS_RY, doze pares de ativação/liberação ABS_RZ, 133 alterações ABS_X e 119 ABS_Y e quatro pares de pressão/liberação BTN_WEST. Todos os eixos testados terminaram em zero. Isso verifica a entrega de entrada para evdev nesta captura, não as ligações Steam ou Terraria ou a latência ponta a ponta. A próxima etapa de diagnóstico é o testador de entrada de dispositivo do Steam, seguido pela verificação das ligações ativas do controlador de jogo Terraria (particularmente salto e mira com o botão direito). Nenhuma alteração de mapeamento foi feita nesta etapa de diagnóstico.

## Teste de entrada do dispositivo Steam

Uma gravação de tela de segundo 16.8 mostra o Steam reconhecendo o controlador virtual do Xbox 360, relatando valores diferentes de zero em ambos os manípulos, destacando A e relatando um valor de gatilho direito completo. O mapeamento SDL fornecido atribui o controle esquerdo a a0/a1, o controle direito a a3/a4 e os gatilhos a a2/a5. Essas observações apoiam a entrega correta dos controles testados através do testador de dispositivos do Steam, mas não estabelecem o layout Steam Input por jogo ou as ligações ativas do Terraria. Em seguida, verifique o perfil do controlador no jogo e teste a mira com uma arma de longo alcance. Nenhuma alteração de código foi feita.

## Revisão do mapeamento de salto

O bit de salto agora emite ABS_Z (gatilho esquerdo) em vez de BTN_SOUTH (A), para testar o perfil do controlador Terraria que usa LT para salto. O formato de ligação do Android permanece inalterado, portanto, a reconstrução do APK é desnecessária. As observações anteriores do Steam e do evdev se aplicam ao mapeamento A anterior. O testador confirmou que o novo mapeamento funciona no modo Journey, incluindo voo sustentado de asa enquanto segura JUMP. O objetivo permanece sem solução.

O testador também relatou uma interface Terraria incomumente pequena, com `UIScale` definido como `0.4888889`. Este é um problema de configuração local do jogo que deve ser investigado separadamente do controlador. Nenhuma medida de latência ou confiabilidade de longa duração foi feita.

## Revisão combinada de objetivo e uso (antes da Fase 1)

O botão USE independente foi removido. O controle direito agora define o bit de uso existente quando seu deslocamento radial atinge 20% do deslocamento nominal, limpa-o abaixo ou em 15% e limpa-o imediatamente ao liberar ou cancelar o toque. A histerese é uma opção provisória da UI para reduzir a alternância acidental. O protocolo existente de 30 bytes e o receptor Go permanecem inalterados. JUMP permanece LT e BAG permanece Y. Reconstrua e reinstale o APK do Android. O testador posteriormente relatou uma compilação bem-sucedida de 23 segundos, mas a instalação falhou com adb: nenhum dispositivo/emulador encontrado. A auditoria local identificou conteúdo APK correspondente; a instalação e a jogabilidade desta revisão permanecem não verificadas. Esta revisão não resolve de forma independente a falta de mira visível relatada anteriormente em Terraria. O comportamento do inventário do jogo com RT também precisa de um modo de navegação separado em uma revisão futura.
