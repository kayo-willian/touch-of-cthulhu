[English](../validation.md) | **Português brasileiro**

# Validação inicial (2026-12-14, hora local)

## Meio Ambiente

- Fedora 45, Linux 7.3.8-300.fc45.x86_64, Wayland.
- Go 1.27.5 (relatado pela máquina de teste).
- Terraria instalado através do Steam; Steam Linux Runtime 1.0 selecionado.
- Android/Termux em uma conexão Wi-Fi local de 5 GHz.
- /dev/uinput disponível; experimentos executados com permissões elevadas.

## Experimento 01: gamepad virtual local

Do gamepad virtual experiments/01:

```sh
go build -o terraria-gamepad-test terraria-gamepad-test.go
sudo ./terraria-gamepad-test
```

Concentre Terraria em 15 segundos, em um mundo de teste seguro. O programa envia três sequências de movimento horizontal e o botão A do gamepad. O Steam exibiu uma notificação de conexão do Controle do Xbox 360. O testador confirmou o movimento em duas execuções. O mapeamento individual de botões e todos os eixos analógicos não foram validados de forma independente.

## Experiência 02: entrada UDP

Do controle experiments/02-udp:

```sh
go build -o terraria-udp-test terraria-udp-test.go
sudo ./terraria-udp-test -listen <LINUX_LAN_IP>
```

Substitua o espaço reservado pelo endereço IPv4 da LAN real. Permitir temporariamente a porta UDP 45678 apenas do IP confiável do Android, se exigido pelo firewall local. Copie terraria-android-test.py para Termux usando SCP ou outro método de transferência local. Execute python terraria-android-test.py, insira o IP da LAN do PC e o token temporário do receptor e concentre o jogo. O remetente executa uma sequência de movimento automática. Pare o receptor com Ctrl+C após o teste. Nunca publique tokens de sessão ou logs brutos de rede privada.

Resultados observados relatados pelo testador:

| Métrica | Resultado |
| --- | ---: |
| Datagramas enviados | 1335 |
| Reconhecimentos correspondentes recebidos | 1334 |
| Taxa de reconhecimento | 99.925% |
| Mediana observada RTT | 8.67 ms |

O testador confirmou o movimento normal do personagem. Uma confirmação ausente não estabelece se o próprio datagrama de entrada foi perdido. O RTT inclui o intervalo de pesquisa de recebimento do Python e não é uma medida de latência unidirecional nem de latência de toque para exibição. Nenhum percentil, jitter, estabilidade estendida ou benchmark USB está disponível ainda. Os testes não validam o layout móvel completo, entradas de controle simultâneas ou inventário sincronizado.

## Próximos marcos no ponto de verificação inicial

1. Verifique os mapeamentos essenciais do gamepad e o comportamento do estado neutro sob interrupção.
2. Defina um protocolo de entrada versionado e meça a distribuição de latência sob carga.
3. Crie um controlador multitoque Kotlin mínimo e teste a jogabilidade manual real.
4. Compare redes Wi-Fi e USB; adicione controles personalizáveis e navegação de inventário.
5. Investigue a visualização opcional do inventário independentemente da entrada do jogo.

## Experimento 04 Fase 1 (2026-12-15)

Os resultados a seguir se aplicam ao commit `be012ef`, antes das mudanças de entrada da Fase 2. O receptor rodou em Fedora 45, Linux amd64. O Galaxy A34 usou ADB sem fio para instalação e rede local para tráfego do controlador. O perfil Terraria selecionado foi `Custom`. As configurações do Steam Input por jogo não foram verificadas de forma independente.

| Artefato | SHA-256 |
| --- | --- |
| Receptor Go | `4f95f77b22551a659ff54ccbee40f8735a8d5765f6b380da99b8699954f701c6` |
| APK de depuração do Android | `c11c510a006ddec98fca0c9ded65b1410c2c4ed5a899b15356d1486eb85c1a07` |

- **Construa e instale.** O Gradle 9.3.1 executou 34 tarefas em 27 segundos. A verificação da assinatura do APK foi aprovada. O Wireless `adb install -r` foi bem-sucedido e o APK básico instalado correspondeu ao SHA-256 local.
- **Isolamento.** A zona padrão permitia UDP 1025-65535. Antes da inicialização, uma cadeia de entrada nftables temporária restringia o receptor IPv4 e a porta UDP 45678 ao telefone IPv4 na interface LAN pretendida. A cadeia correu à frente do firewalld. Seus contadores registraram pacotes 31,262 correspondentes a essa exceção e uma investigação local bloqueada deliberadamente. Estas são contagens de firewall. A aceitação do aplicativo, a perda de pacotes e a latência não foram medidas.
- **Entrada Linux.** O receptor criou um joystick virtual compatível com Xbox sem sudo usando a ACL uinput do usuário ativo. Durante cerca de 369 segundos de observação, o evdev mostrou todos os oito setores de mira com RT ativo, movimento horizontal oposto e mira, 59 ativações de RT e 59 liberações, 71 ativações de LT e eixos neutros no final. O observador amostrou o estado após lotes de eventos. Não foi observado LT e RT simultâneos ou movimento com ambos os gatilhos.
- **Jogabilidade.** O mantenedor informou que AIM + USE funcionou em Terraria. Direções individuais, comportamento específico de item e voo e ataque simultâneos não foram confirmados separadamente no jogo. O voo de asa sustentado anterior com LT permanece um resultado separado.
- **Limpar.** Após o SIGINT o joystick desapareceu e o UDP 45678 ficou livre. A tabela temporária foi removida e sua ausência verificada. O transporte ADB foi desconectado. A ampla política original de firewall está de volta em vigor. Restabeleça e verifique o isolamento antes de outra execução ao vivo.

### Plano de regressão da Fase 1

Repita a linha de base com a construção da Fase 2 em um mundo seguro. Verifique toques curtos, sustentações estacionárias, oito direções, movimento oposto à mira e voo enquanto mira e usa um item. Grave eventos do Linux separadamente das observações do jogo. Verifique a liberação em caso de cancelamento, perda de foco, travamento da interface do usuário, perda de transporte e desligamento antes de sessões mais longas.

## Experimento 04 Fase 2 (2026-12-15)

A fonte testada correspondeu ao patch revisado acima do `be012ef`, posteriormente confirmado como `4b87054` e `685937b`. O Galaxy A34 recebeu o APK de depuração via wireless `adb install -r`. Seu SHA-256 instalado corresponde à construção local assinada. O arquivo de perfil selecionado `Custom`.

| Artefato | SHA-256 |
| --- | --- |
| Receptor Go | `9fef1df83663ec6e1a831e67ac1e93ba005579808cec494b67f3bde96fc22a34` |
| APK de depuração do Android | `6e09cb2f7e9040aa7820c3ee43748cc92f4165e20e3c5a12f4a757c9a6de2672` |

O receptor funcionou sem sudo depois que uma cadeia de entrada temporária isolada restringiu sua LAN IPv4 e UDP 45678 ao telefone e interface pretendidos. Uma sonda local atingiu a regra de descarte antes da inicialização. A regra telefônica contou datagramas correspondentes 19,217. Este contador não mede entradas ou perdas aceitas.

### Observações do Linux

O observador seguiu apenas o joystick virtual e avaliou o estado em cada SYN_REPORT. Ele viu relatórios 3,798, incluindo 3,311 com múltiplas alterações mapeadas e zero indicações de SYN_DROPPED. O estado final foi neutro.

| Controle | Prensas | Lançamentos |
| --- | ---: | ---: |
| BAG (Y) | 24 | 24 |
| JUMP (LT) | 46 | 46 |
| AIM + USE (RT) | 5 | 5 |

- Os intervalos de pressão para lançamento medidos a partir de carimbos de data/hora evdev variaram de 61.19 a 185.75 ms, com uma mediana de cerca de 99.22 ms. Treze duraram menos de 100 ms. Estas são as durações dos botões do Linux, independentes da duração do toque físico e da amostragem do jogo. A sessão não exerceu pulsos do subquadro Y a 60 Hz.
- Todos os oito setores de mira ocorreram com o RT ativo. Observou-se movimento horizontal oposto à mira. Nenhum relatório mostrou LT e RT mantidos juntos, inclusive durante o movimento.
- SIGINT parou o receptor. O dispositivo virtual desapareceu, o UDP 45678 estava livre, a remoção da tabela de sessões foi verificada e o transporte ADB foi desconectado. A ampla política original de firewall permanece em vigor.

### Relatório de jogo

O mantenedor relatou jogabilidade normal, uma alternância de inventário bem-sucedida para cada tentativa de toque no BAG, JUMP e AIM + USE funcionando e nenhum comando travado. O jogador não contou separadamente os toques nem distinguiu as séries normais e rápidas planejadas. Os 24 pares são uma contagem evdev. Não há registro de jogo quadro a quadro ou taxa de sucesso medida de ponta a ponta. Voo e ataque simultâneos, travamentos forçados da interface do usuário e a sequência precisa de perda de foco permanecem sem verificação.

## Experimento 04 Pareamento de PIN (2026-12-15)

O mantenedor testou o candidato `feature/pin-pairing` modificado localmente, com base no `ee2ae67`. Este é um teste funcional de hardware, não uma certificação de lançamento. As alterações finais na fonte foram posteriormente confirmadas como `eeed01a` e mescladas em main em `a93bd0c` ([PR #1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1)). Os SHAs do blob Git de origem e de vetor de teste verificados durante a integração corresponderam ao commit testado. Nenhum teste de hardware adicional foi realizado.

### Evidência automatizada

OpenCode relatou a compilação Go local final, gofmt, vet, 12 testes e aprovação no detector de condições de corrida (Go 1.27.5). Gradle 9.3.1/JDK 25 completou offline testDebugUnitTest, lintDebug e assembleDebug: 19 testes de unidade (13 InputBufferTest, 6 PinPairingTest), zero falhas, 10 avisos de lint e zero erros de lint. O agente relatou a instalação do APK de depuração no Galaxy A34 e o provisionamento da impressão digital do certificado fixado via ADB sem fio. O mantenedor reconstruiu de forma independente o receptor Go localmente e o iniciou sem sudo. Nenhuma comparação completa de hash APK no dispositivo instalado foi fornecida durante esta sessão manual final.

### Observações de hardware

| Caso | Resultado |
| --- | --- |
| PIN correto sobre TLS 1.3 fixado | PIN registrado do destinatário aceito |
| Conexão UDP autenticada inicial | O receptor registrou a conexão autenticada; o mantenedor observou os controles funcionando |
| Controles normais do Terraria | O mantenedor relatou que todos os controles testados estavam funcionando normalmente, sem erro aparente |
| Página inicial/plano de fundo do Android | O mantenedor relatou desconexão após alguns segundos |
| Desligamento do receptor via Ctrl+C | Após uma nova conexão PIN, mantenedor confirmou o retorno à configuração |

Uma cadeia nftables temporária restringiu TCP e UDP 45678 no receptor IPv4 ao telefone pretendido e à interface LAN. Contadores finais: pacotes 23,543/bytes 1,930,678 corresponderam à regra de peer permitida; zero pacotes atingem a regra de descarte. Estes são contadores de firewall TCP/UDP combinados, não ações de jogos, contagens de datagramas bem-sucedidas, medições de perda ou latência. O mantenedor executou o comando de remoção da tabela temporária sem um erro relatado e o ADB relatou desconexão. Nenhuma inspeção de tomada/mesa pós-limpeza foi fornecida; verifique antes de outra sessão.

### Cobertura restante

PIN errado/expirado, esgotamento de tentativas, certificado errado/girado, perda de ACK inicial, repetição controlada, travamento forçado da interface do usuário, neutralização medida, confiabilidade de longa duração, voo/ataque simultâneo, regressão de modo legado e USB com esta construção exata permanecem pendentes no hardware. A cobertura automatizada é diferente dessas verificações. A conhecida limitação de impressão digital baseada em carimbo de data e hora e a limitação de datagrama autenticado invisível e atrasado permanecem. Não publique PINs, chaves, endereços ou identificadores de dispositivos pessoais reais. Restabeleça o isolamento eficaz antes de cada operação do receptor ativo.

## Experiência Móvel da Fase 3.1 (2026-12-16)

**Aprovado no Galaxy A34.** O mantenedor testou a nova interface do Android e aprovou a aparência, posicionamento dos controles, ergonomia inicial e funcionamento de MOVE, AIM + USE, JUMP e BAG. O [captura de tela do dispositivo](../design/previews/terramobile.png) mostra o layout usado neste teste.

### Construção e instalação

Todos os 24 testes JVM do Android foram aprovados, incluindo cinco testes de geometria. Lint relatou zero erros e dez avisos. O APK de depuração passou na verificação de assinatura v2. O Wireless `adb install -r` preservou o UID do aplicativo e salvou a identidade do receptor. O APK base instalado corresponde ao resumo SHA-256 local `8030bcac339741e384cfb91c15d5e5d2e180552bc0120dd34154e6b1ae9bc20f`.

### Sessão de teste e limpeza

O receptor Go existente funcionou sem privilégios elevados. Uma cadeia nftables temporária restringiu TCP e UDP 45678 no endereço do receptor para o Galaxy A34 na interface LAN pretendida. As sondagens TCP e UDP locais foram bloqueadas antes da inicialização. O telefone foi emparelhado por PIN e estabeleceu uma sessão UDP autenticada.

Após a sessão, a rotina de limpeza excluiu a tabela temporária e verificou sua ausência na lista de tabelas nftables. O receptor havia desligado, ambas as portas estavam livres e o gamepad virtual havia sumido. A conexão sem fio ADB foi desconectada. Restaure o isolamento dos pares antes do próximo teste ao vivo.

A aprovação abrange o layout móvel atual e os controles existentes. Voo e combate sustentados com dois polegares, sessões longas e outros tamanhos de tela ainda precisam de avaliação separada. BAG alterna o inventário. [Navegação e seleção por toque](design/README.md#future-improvements) permanecem trabalhos futuros.

## Verificações de vinculação da Fase 3.2

No 2026-12-16, o perfil de entrada Terraria instalado selecionou `Custom`. A inspeção somente leitura confirmou essas ligações de jogo. O [guia de controle](design/README.md#antevisão-da-fase-32) mostra suas posições. As ligações estabelecem o que enviar. Somente um teste de jogo autorizado pode confirmar as ações resultantes.

| Ação | Vinculação de perfil | Conflito ou limite |
| --- | --- | --- |
| Hotbar 1 a 10 | D1–D9, D0 | Somente dígitos da linha superior. O perfil não possui seleção direta equivalente de gamepad. |
| Agarrar | E | O gamepad também mapeia B para Grapple. O gancho dedicado evita a ligação compartilhada. |
| Montar, travar | A, X | Na IU do gamepad, eles se tornam confirmação e luta. |
| Interagir / secundário | MouseRight no gamepad B | Compartilhado com garra. O contexto e o item determinam o efeito. Na interface do gamepad, B pode fechar o inventário. |
| Cura Rápida, Mana, Buff | H, J, B no teclado | O teclado B é diferente do gamepad B. Nenhum atalho de gamepad estava presente para esses três. |
| Smart Cursor, Smart Select | Cliques com o stick esquerdo e direito | A alternância Smart Cursor está habilitada. Clique com o botão direito nos mapas do stick para montar na interface do gamepad. |
| Ampliar, diminuir | ViewZoomIn / ViewZoomOut em OemPlus / OemMinus | Teste as posições de igual e menos no layout de teclado ativo. O zoom do mapa possui ligações de adição/subtração separadas. |
| Mapa completo, estilo minimapa | Start, Back | MapStyle alterna estilos. Voltar mapas para Smart Select na interface do gamepad. |
| Saltar, usar, inventariar | LT, RT, Y | Aim Only suprime o RT automático. Na UI do gamepad, os gatilhos navegam na barra de atalho. |

### Limites mistos de entrada e teste

Os gamepads foram ativados, a entrada desfocada do gamepad foi desativada e o cursor do gamepad foi definido como invisível. As configurações do Steam inspecionadas não estabeleceram uma substituição eficaz por jogo. [Steam Input pode remapear eventos do gamepad](https://partner.steamgames.com/doc/features/steam_controller/legacy_mode?language=english). Confirme a configuração ativa por jogo antes de atribuir um conflito ao transporte.

O teclado restrito pode afetar qualquer aplicativo específico, incluindo bate-papo. O receptor não consegue detectar o foco do PC, o estado do menu ou o modo de entrada ativo. Um atalho de teclado enquanto um stick é pressionado pode alterar o modo de entrada ou o comportamento do cursor. Real [descoberta de dispositivo por libinput](https://wayland.freedesktop.org/libinput/doc/latest/device-configuration-via-udev.html) e o atraso antes que um teclado recém-criado possa ser usado permanecem não verificados. Um ACK móvel sozinho não pode estabelecer a entrega de entrada de desktop.

O candidato da Fase 3.2 passou em 31 testes Android JVM e 18 testes Go, incluindo loopback TLS em ambos os modos PIN, um vetor móvel autenticado compartilhado, bordas de slot retidas e gravações curtas simuladas. Corrida, verificação rigorosa de ponteiro, veterinário, formatação, montagem de APK e verificação de assinatura v2 aprovada. Lint relatou zero erros e dez avisos. Essas verificações automatizadas precederam o teste do dispositivo autorizado separadamente.

### Fase 3.2 de teste do Galaxy A34

**Parcialmente validado em 2026-12-16.** O APK instalado corresponde à compilação local do SHA-256. O UID do aplicativo e a identidade do receptor confiável foram preservados. O telefone emparelhado por PIN com o receptor Go rodando com `-mobile` sob isolamento temporário de pares.

[Captura de tela real do controlador deste teste](../design/previews/phase-3.2-device.webp). Esta captura documenta a interface, não prova de ações individuais do jogo.

**Observações do mantenedor em Terraria.** O mantenedor aprovou o design geral, seleção direta de todos os dez slots de hotbar, mapa completo, minimapa e abertura de inventário. O stick navegou pelo inventário. Pegar e colocar itens ainda requer o equivalente ao clique com o botão esquerdo. Abrir presentes e sacolas de chefe requer um clique com o botão direito equivalente no inventário. Pressionar a garra funcionou. A mira de arrasto direcional, a pausa e as configurações permanecem ausentes. Os efeitos de poções e buffs permanecem não verificados. Veja o [revisões de layout](design/README.md#feedback-do-dispositivo-da-fase-32).

**Observações do evdev do Linux.** O monitor contou relatórios de gamepad 4,393 e 88 relatórios de teclado. As contagens abaixo são pares completos de imprensa/divulgação nos dispositivos virtuais. Eles não medem ações de jogo bem-sucedidas.

| Entrada | Pares observados |
| --- | --- |
| Barra de atalho | Slot 1 × 12, 2 × 2, 3 × 1, 5 × 1, 9 × 2, 10 × 2 |
| Atalhos de teclado | Agarrar 6, curar 1, mana 2, buff 0, diminuir zoom 12, aumentar zoom 3 |
| Gatilhos e inventário | LT 16, RT 8, BAG 7 |
| Outros botões do gamepad | Mapa 4, minimapa 5, montaria 1, interagir 1, travar 2 |

O resultado de dez slots vem do mantenedor. O monitor não registrou pares para os slots 4, 6, 7 ou 8. Observou movimento com mira, movimento com LT e movimento com RT, além de mira sem RT. Não registrou LT e RT juntos ou um slot mantido durante o movimento, mira ou uso do gatilho. Movimento, fuga e ataque simultâneos permanecem não verificados.

Cada imprensa observada teve um comunicado correspondente. A última amostra tinha zero eixos e nenhuma tecla ou botão pressionado. Nenhum SYN_DROPPED foi relatado. Isso não estabelece entrega UDP sem perdas. O receptor e o monitor foram encerrados, ambos os dispositivos virtuais desapareceram, o TCP e o UDP 45678 estavam livres, a rotina de limpeza verificou a remoção da tabela temporária do firewall e o ADB foi desconectado.

### Próxima avaliação de dispositivo autorizado

1. Verifique novamente o isolamento dos pares, as permissões de entrada, o perfil ativo e o Steam Input. Use um mundo seguro, feche o chat e mantenha o Terraria focado.
2. Verifique todos os dez pares de pressionar/liberar da linha superior e as alterações visíveis nos slots. Repita enquanto se move e mira. Compare a saída do evdev com o jogo e verifique a troca de modo.
3. Verifique a garra dedicada versus B no contexto, ações rápidas, montagem, travamento, cliques no stick, zoom e estilos de mapa. Compare Aim Only, uso combinado e uso independente com eixos opostos.
4. Verifique toques curtos, esperas longas e liberação simultânea do teclado/gamepad em caso de perda de foco, cancelamento, desconexão e parada do receptor do Android. Verifique novamente o layout clássico separadamente. Inspecione a limpeza após a sessão.

## Teste de navegação local Fase 3.3

O mantenedor aprovou a direção visual da Fase 3.2 em um Galaxy A34. O APK inicial da Fase 3.3 falhou durante a inicialização porque a configuração solicitou WindowInsetsController antes de instalar seu conteúdo. Codex corrigiu a ordem e relatou uma inicialização a frio de 491 ms no Galaxy A34 (Android 17), interface de usuário de pareamento visível, processo de primeiro plano estável, 42 testes Android aprovados e nenhuma nova falha observada. O mantenedor posteriormente emparelhou e testou ambas as interfaces, relatou o touchpad inicialmente utilizável e forneceu capturas de dispositivos. A posição do lado direito ainda parece muito para dentro; veja [comentários do dispositivo](design/README.md#feedback-do-dispositivo-da-fase-33). Nenhum inventário individual ou ação torácica, voo sustentado simultâneo, recuperação de perdas ou sessão de longa duração foram confirmados de forma independente neste estudo. A lista de verificação a seguir permanece aberta.

1. Verifique primeiro as ligações ativas do Terraria, o perfil Steam Input e o isolamento dos pares da LAN. Use um mundo seguro. O mouse virtual pode afetar qualquer aplicativo de desktop específico. Mantenha o Terraria focado e pare o receptor antes de trocar de janela.
2. Emparelhar com **Enable touchpad (-mouse)** e o receptor PIN correspondente. Verifique todas as quatro bordas da paisagem imersiva, incluindo o recorte da câmera, as barras transitórias e ambas as direções de rotação. Teste os dez slots do hotbar.
3. BAG solicita a ação Y existente. **MOUSE** troca o telefone localmente sem enviar um comando de inventário. Use qualquer uma das ordens. Em um baú ou painel de NPC já aberto, use apenas o MOUSE. **FIGHT** retorna localmente. Levante os contatos antes de alternar o BAG na navegação. A mão ainda envia o gamepad B, cujo significado depende do perfil e contexto atual.
4. Deslize o touchpad, levante e reposicione. Uma unidade lógica fornece três contagens relativas antes da aceleração do desktop. Experimente correções de célula única, varreduras longas e ambos os cliques. Segure LEFT com um polegar e mova o cursor com o outro. Experimente coleta, colocação, trocas, transferências para o hotbar, equipamentos e artesanato. Experimente o RIGHT tocar e segurar em pilhas, presentes e sacolas. Clique com o botão direito nas portas, baús, estações de artesanato e NPCs ao seu alcance.
5. Fique atento aos prompts do gamepad, cursor oculto, menus radiais ou mudanças de foco após Y ou B. O touchpad suprime a saída de combate e os relatórios de gamepad ocioso devem parar. Verifique se mover o ponteiro restaura a interação do mouse. Compare perfis do Steam Input somente com aprovação separada. Evite inferir uma falha de rede apenas pelo comportamento do menu.
6. Alterne os modos enquanto ataca, voa ou arrasta. Verifique a liberação em caso de cancelamento, perda de foco, parada, desconexão e novo pareamento. Verifique movimento e mira opostos, apoios estacionários, salto dedicado, voo em forma de chevron, ataques de chicote, gancho, ações rápidas e controles de mapa em combate.

Nenhum estado do jogo é lido. Terraria decide o que significam os cliques. Roda, modificadores, entrada de texto e arrastamento direcional do gancho permanecem fora desta revisão.

## Configuração da fase 3.4 e teste de rotação (pendente)

**Aprovação do mantenedor:** a compilação privada da Fase 3.4 foi exercida no Galaxy A34. O mantenedor aprovou a configuração do retrato e o ícone do iniciador, forneceu três [capturas reais](design/README.md#configuração-da-fase-34-e-identidade-do-aplicativo) e relatou operação normal. Os resultados automatizados anteriores do Codex foram 42/42 testes do Android em configurações de compilação, compilações bem-sucedidas, assinaturas válidas e 0 erros de lint/10 avisos. A implementação e as capturas são publicadas no main. Esta é uma validação funcional relatada pelo usuário, e não uma execução registrada independentemente do script de inicialização/sessão instrumentado abaixo. Retenha as verificações formais restantes para a regressão final.

Em um Galaxy A34 autorizado e desbloqueado com a versão privada instalada e sem sessão ativa, execute `bash android/test-startup.sh` para inicialização a frio. Use `bash android/test-startup.sh --session` para uma execução interativa com um receptor de teste isolado. O script verifica a geometria e a continuidade do processo. A execução da sessão também requer um ID de instância de atividade do dumpsys.

1. Inspecione o corte do iniciador e a configuração do retrato. Verifique a rolagem do teclado, recortes, texto grande, edição de certificados, exclusão do touchpad e aceitação legada explícita. Evite capturas de tela com detalhes de pareamento.
2. Confirme a rejeição e a ausência de um ACK inicial no retrato. Com um novo PIN, verifique ambas as direções horizontais sem reconectar. Verifique a continuidade do receptor de forma independente. Um PID estável por si só não pode estabelecer isso.
3. Verifique a neutralização da saída ao perder o foco, a necessidade de novos toques ao retornar e o encerramento da sessão ao enviar o aplicativo para segundo plano. Repita usando Back e simulando a perda do receptor. Confira se as barras do sistema reaparecem e se a tela de configuração retorna à orientação vertical a cada vez; então faça novo pareamento.

## Geometria e editor do Galaxy A34 da Fase 3.5

No 2026-12-17, o Galaxy A34 relatou um PadView de 2340 × 1080, um recorte esquerdo de 75 px e barras de status/navegação ocultas. Fontes de gestos obrigatórios ainda relataram 84 px na parte superior e 135 px à direita. Subtrair essas faixas de gestos da superfície reproduzível causou o deslocamento gravado. A tela imersiva agora reserva barras visíveis e o recorte. O desenho e o toque usam a mesma origem e escala.

Os centros a seguir vêm de limites de sprite visíveis em uma captura de tela real em resolução total do APK de depuração oficial, dividido por dois para comparação. Limites de pixel, assimetria de sprite e arredondamento limitam a precisão a cerca de um pixel de referência.

| Controle | Referência (1170 × 540) | Medição A34 |
| --- | --- | --- |
| MOVE | 221, 434 | 220.5, 433.5 |
| AIM | 990, 434 | 990, 433.5 |
| JUMP | 1096, 361 | 1096.5, 361.5 |
| BAG | 63, 25 | 63, 24.25 |

O teste do dispositivo usou entrada herdada sintética e um coletor UDP vinculado ao loopback telefônico. Ambas as varas produziram mudanças de eixo. JUMP e BAG produziram os bits de botão esperados. O tráfego de menu e edição permaneceu neutro. Mover JUMP, redimensionar para 105%, salvar, cancelar uma alteração posterior, colocar em segundo plano durante um rascunho, reiniciar a frio, redefinir, retomar e desconectar foram exercidos. O destino salvo sobreviveu à reinicialização. O padrão foi restaurado e a mesma atividade voltou ao retrato ao desconectar.

O teste de quatro controles exclui pareamento autenticado e jogabilidade estendida. Os testes unitários exercitam o layout estendido, modo mouse, dimensionamento, conflitos, cancelamento e vetores de fios compartilhados. Em seguida, valide a construção oficial com o receptor PIN isolado nos modos móvel e mouse. Verifique o voo sustentado de dois polegares, seleção da barra de atalho, cliques, perda de foco, perda do receptor durante a edição e ambas as direções da paisagem em um mundo seguro.

## Validação da versão v0.0.1

Publicado em 2026-12-17 como um pré-lançamento experimental do `e873ebf`. O mantenedor aprovou o comportamento funcional da Fase 3.5 e relatou uso bem-sucedido do mouse de desktop fora do Terraria. Codex relatou 51 testes Android e 21 Go aprovados, Go vet/race/checkptr, compilações de fontes isoladas, assinaturas APK v2/v3 válidas, lint com 0 erros e 11 avisos e limpeza real de nftables em um namespace isolado. O pareamento de PIN autenticado, ACK e neutralização de perdas foram testados em loopback. Ambas as somas de verificação de distribuição foram passadas na máquina do mantenedor antes do upload. Os metadados de lançamento e três ativos foram verificados remotamente. Nenhum novo dispositivo físico ou teste de jogabilidade foi realizado durante a publicação.

A instalação aprovada do dispositivo foi a compilação de depuração, não o APK assinado na versão. A regressão completa da jogabilidade, a instalação do APK de lançamento no hardware físico e uma regressão completa da LAN ao vivo do receptor empacotado permanecem não verificadas. Estas verificações são adiadas; o pré-lançamento não é apresentado como estável. O desenvolvimento inicial está concluído.
