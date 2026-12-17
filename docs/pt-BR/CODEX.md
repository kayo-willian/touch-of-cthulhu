[English](../../CODEX.md) | **Português brasileiro**

# Touch of Cthulhu | Contexto de desenvolvimento

Revisado pela última vez em 2026-12-17. Leia [AGENTS.md](AGENTS.md) primeiro e verifique a branch ativa e a árvore de trabalho antes de continuar.

## Documentação em português brasileiro (2026-12-17)

O Codex preparou as traduções dos 22 documentos Markdown em `docs/pt-BR/`, a partir de `64af69b`. O ChatGPT revisou a estrutura, os blocos de código, os links e trechos técnicos prioritários, corrigindo problemas terminológicos. O inglês continua sendo o idioma principal; as traduções reutilizam os recursos gráficos originais. A documentação esclarece que a instalação aceita Android 8, mas o pareamento por PIN exige Android 10. Nenhum código, binário ou tag foi alterado. Não foi feita uma revisão linguística linha a linha de todos os registros históricos.

## Documentação pós-lançamento e apresentação do repositório (2026-12-17)

A pedido do mantenedor, o ChatGPT reorganizou o README em torno do problema de entrada pessoal do celular para o PC, capturas reais do dispositivo, recursos, motivação do TOCP e download da versão. As cores do emblema usam uma paleta inspirada no Moon Lord com detalhes em azul-petróleo, azul, roxo e tons suaves de osso/bronze. Um guia do usuário dedicado cobre pareamento, controles, personalização e os requisitos exatos de ZIP de textura local. Os documentos de protocolo e arquitetura agora distinguem a lógica do projeto, o comportamento implementado, os experimentos históricos e o trabalho adiado. As notas históricas de design foram corrigidas onde foram substituídas, e a raiz pessoal opencode.json foi adicionada a .gitignore.

Apenas documentação e regras para ignorar; nenhum código de aplicativo ou receptor, ativos, binários de versão ou tag foram alterados. Nenhum teste de compilação ou tempo de execução foi repetido. O desenvolvimento inicial permanece concluído. Nenhuma contribuição externa ou compromisso de manutenção main.

## publicação v0.0.1 e encerramento do desenvolvimento (2026-12-17)

O mantenedor criou o commit e o enviou a implementação final como `e873ebf` e publicou [v0.0.1](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1) como um pré-lançamento experimental direcionado a esse commit. A verificação SHA256SUMS do mantenedor foi aprovada imediatamente antes do upload. ChatGPT verificou os metadados de lançamento remoto, três ativos carregados e a árvore de origem completa. Nenhum APK, chave privada, keystore, diretório de tema extraído ou opencode.json pessoal foi encontrado na árvore de origem. Os resumos de ativos de lançamento são relatados pelo GitHub; os binários não foram baixados ou executados de forma independente pelo ChatGPT.

O desenvolvimento inicial está concluído. Não estão planejados novos trabalhos, auditorias gerais, criação de questões ou solicitação de contribuições externas. Retenha a identidade de assinatura e o backup offline. A regressão completa da jogabilidade e a instalação do APK assinado no A34 permanecem adiadas, não aprovadas. As notas dos candidatos anteriores abaixo são históricas. Esta atualização final da documentação não altera o código-fonte, os recursos de lançamento ou a tag v0.0.1.

## Primeiro candidato a lançamento (2026-12-17)

Codex, main e origin/main `ba7315d`. Fase 3.5 não confirmada e alterações de embalagem. O mantenedor aprovou a jogabilidade real do Galaxy A34, texturas importadas, personalização de layout e uso de mouse GNU/Linux fora do Terraria. Escopo congelado. Sem commit, tag, push ou publicação. Mantenha o opencode.json pessoal fora do Git.

Fontes e vetores Go foram movidos byte por byte para receiver/. O Experimento 04 mantém seu registro histórico. Não existiam arquivos de fluxo de trabalho. A raiz build.sh, install.sh e start.sh suportam o uso da fonte e a instalação do usuário. O comando toc instalado usa o modo PIN do mouse. Versão de lançamento 0.0.1, código 1, escolhida para o primeiro candidato. Incrementar versionCode para cada atualização. O script de lançamento fixa o resumo de assinatura pública. Mantenha o toc.p12 e a senha originais em ~/.config/touch-of-cthulhu/release/ fora do Git e faça backup deles off-line com segurança. Nunca os regenere para atualizações.

Um novo clone local com a diferença de origem pendente e novos arquivos de origem aplicados, excluindo arquivos pessoais e ativos privados, passou o seguinte de sua raiz. O Android usou SDK 36 em cache, Gradle 9.3.1 e JDK 25. Ambas as variantes do lint relataram 0 erros e 11 avisos. 51 testes Android e 21 testes Go aprovados, além de vet e race/checkptr. ShellCheck e git diff --check foram aprovados.

```sh
export GRADLE="$HOME/.local/opt/gradle-9.3.1/bin/gradle"
(cd android && "$GRADLE" --no-daemon --offline :app:testDebugUnitTest :app:lintDebug :app:assembleRelease :app:lintRelease)
(cd receiver && files="receiver.go pairing.go receiver_test.go pairing_test.go" && gofmt -l $files && go vet $files && go test -v -count=1 $files && go test -race -gcflags=all=-d=checkptr=2 -count=1 $files)
shellcheck start.sh build.sh install.sh scripts/release.sh
./scripts/release.sh --offline
(cd dist && sha256sum -c SHA256SUMS)
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose dist/toc-android.apk
```

Copiou o APK verificado, toc-linux-amd64.tar.gz e SHA256SUMS para o espaço de trabalho dist/. O APK usa assinaturas de versão v2/v3. Todos os 24 nomes PNG e pixels visíveis correspondiam às fontes oficiais. AAPT alterou os valores RGB apenas em 376 pixels do logotipo totalmente transparentes. Nenhum pacote de textura privado. A instalação de depuração aprovada no A34 foi preservada. O Android não pode atualizar essa instalação com um assinante diferente. O APK de lançamento em si não foi instalado no dispositivo.

O script local de testes `(cd build/final && bash trial.sh toc-linux-amd64)` instalou o tarball extraído duas vezes em uma diretório pessoal descartável e preservou a identidade TLS. Ele testou o cancelamento e o Ctrl+C com nftables reais em um namespace de rede isolado, substituindo sudo por recursos de namespace. Nenhuma mesa permaneceu. Uma sessão separada de loopback TLS 1.3 PIN no binário empacotado verificou UDP neutro autenticado, ACK, expiração de perda e desligamento. Falhas de entrada não neutra e saída parcial usaram gravadores simulados. Sem edições no firewall do host, teste de LAN ao vivo ou nova jogabilidade. O instalador empacotado também instalou ~/.local/bin/toc para o mantenedor. A porta 45678 estava gratuita na conclusão.

Em seguida, proteja um backup de assinatura offline e aguarde a aprovação do mantenedor para publicação das fontes e artefatos correspondentes.

## Importação de textura local da Fase 3.5 (2026-12-17)

O mantenedor aprovou o alinhamento e a personalização e solicitou a restauração da arte local anterior. Codex, main `ba7315d` não confirmado. MainActivity, recursos de configuração, TexturePack e MobilePad adicionam [importação ZIP local](design/README.md#texturas-de-controle-local) antes de emparelhar. Um APK de depuração padrão, sem sobreposição do Gradle. Nenhuma alteração de geometria, entrada, editor ou protocolo neste acompanhamento.

O comando Android abaixo passou em 51 testes sem testes ignorados, lint 0 erros e 11 avisos. Dois novos testes cobrem mapeamento, limites e substituição com falha. As verificações de assinatura, instalação, inicialização e comparação foram aprovadas. APK SHA-256 `c940eb0141d175a64d86075560e79af75a814b67db51f94aa912ca02a23870a5` instalado.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
apk=android/app/build/outputs/apk/debug/app-debug.apk
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"
adb install -r "$apk"
bash android/test-startup.sh
git diff --check
```

Importou os 23 PNGs mapeados existentes através do seletor de documentos A34 do `Download/ToC-controls-35.zip`. A cópia privada correspondia ao ZIP por hash. A preferência sobreviveu à inicialização a frio. As verificações locais verificaram todos os drawables do APK em relação às fontes do repositório e todos os 23 arquivos importados em relação ao conjunto local anterior. Uma captura de loopback herdada real combinou 7.168 amostras de sprites opacos em MOVE, AIM, JUMP e BAG. Outras ações foram validadas apenas na importação. Deixado desconectado em retrato com texturas importadas habilitadas. Mantenha ZIPs e capturas locais. A seguir, avalie os controles estendidos com o mantenedor.

## Versão de teste oficial do Android da fase 3.5 (2026-12-17)

Codex, main `ba7315d` local, inalterado após `git fetch origin main && git merge --ff-only origin/main`. Sem commit. Preserve a configuração pessoal e os APKs históricos. Use apenas a versão normal do Android com arte versionada. Nenhuma sobreposição privada ou script de inicialização. Nenhuma alteração no TOCP, receptor, criptografia, configuração ou inicializador.

Os recursos MainActivity, PadInput, PadLayout, MobilePad e controlador implementam dimensionamento com reconhecimento de recorte, configurações, edição neutra e posicionamento local por painel. A revisão de nível 3 detectou uma restauração ausente da tela do mouse, perda de persistência entre painéis e alvos ocultos sob o equipamento. Corrigido todos os três. LayoutEditorTest adiciona sete casos. Uma afirmação inicial de meio eixo perdida por uma contagem após o arredondamento de coordenadas relativas. A tolerância final é a contagem de um eixo.

Os comandos abaixo foram aprovados. O comando Android também passou um novo clone local da base com apenas as alterações de origem Android pendentes copiadas, usando dependências em cache. Ambas as execuções passaram em 49 testes, sem testes ignorados, erros de lint 0 e 11 avisos, incluindo um aviso de ordem de botão sugerindo a ordem existente. Ambos os APKs tinham entradas descompactadas idênticas. Todos os 24 PNGs correspondiam às fontes do projeto. Veterinário Go, construção e 21 testes aprovados.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
(cd experiments/04-manual-controller && files="receiver.go pairing.go receiver_test.go pairing_test.go" && go vet $files && go test -count=1 -v $files && go build -o ../../build/phase35/toc-receiver receiver.go pairing.go)
apk=android/app/build/outputs/apk/debug/app-debug.apk
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose "$apk"
adb install -r "$apk"
bash android/test-startup.sh
git diff --check
```

Instalado SHA-256 `44bcf09010c0914c0036d3ae8dc099392f4b47951b89c6b664aad39e9e291fea`, assinatura de depuração v2. Lançamento a frio do A34 415 ms. [Geometria medida e teste do editor](validation.md#geometria-e-editor-do-galaxy-a34-da-fase-35) usou capturas reais e um coletor UDP sintético apenas para telefone. Layout padrão restaurado, desconectado em retrato. Nenhuma injeção de PC ou alterações de firewall. Em seguida, obtenha a aprovação do mantenedor no teste completo de combate/mouse com PIN. Use uma chave de assinatura de versão persistente para distribuição. Sem liberação, commit ou push.

## Aprovação e publicação do mantenedor da Fase 3.4

O mantenedor aprovou a nova configuração e aparência do iniciador no Galaxy A34, relatou que tudo funcionou normalmente e forneceu três capturas de tela reais do dispositivo (pareamento de retrato, configurações avançadas e ícone do iniciador). A implementação foi confirmada como `692b7fc` e as imagens como `2b8e9a1`, ambas no main remoto. O ponto de verificação local anterior abaixo registra a verificação automatizada pré-dispositivo, e não o estado de publicação atual. As imagens são JPEGs originais fornecidas e não devem ser substituídas por maquetes. Nenhum APK, diretório de recursos de tema extraído, arquivo de certificado/chave ou configuração pessoal do OpenCode foi encontrado na árvore remota verificada.

ChatGPT atualizou apenas documentação pública. Nenhum teste de dispositivo novo, automatizado ou instrumentado foi executado durante a publicação. A aprovação funcional do mantenedor encerra o trabalho visual da Fase 3.4; a rotação formal, o foco/neutralização e as verificações do modo de falha continuam a fazer parte da regressão final. Preserve a configuração e o ícone aprovados. Próximo: Fase 3.5, medir limites/inserções reais da paisagem e corrigir apenas o alinhamento de combate restante e ergonomia de toque e, em seguida, validação final do jogo da Fase 3.6. Sem expansão de escopo, questões públicas ou solicitações de contribuições externas.

## Configuração da fase 3.4 e identidade do aplicativo (2026-12-16)

O Codex possui as alterações locais não confirmadas no main. `git fetch origin main` e `git merge --ff-only origin/main` avançaram 04e1dc0 para 6fa2c28. A configuração pessoal não rastreada e o APK privado anterior foram preservados. Nenhum commit, push ou publicação autorizado.

- MainActivity e o manifesto mantêm a configuração e o pareamento em retrato. O retorno de chamada pronto existente solicita a orientação horizontal controlada pelo sensor após o reconhecimento UDP autenticado no modo PIN. O modo legado explícito mantém suas regras de prontidão originais. A rotação mantém a atividade e o remetente, reaplica inserções e deixa a redefinição do foco e o desligamento da pausa no lugar. O conteúdo precede o acesso ao WindowInsetsController.
- A configuração XML nativa inclui mão, campos roláveis, touchpad e opções avançadas recolhidas. Os recursos do inicializador adaptativo e substituto usam um link simbólico relativo ao PNG da marca original. O MobilePad lê a mesma imagem de amostra do drawable-nodpi para evitar empacotamento duplicado. Sem redesenho de controle, TOCP, criptografia ou alteração de receptor.
- A revisão independente de nível 3 identificou aceitação precoce do toque durante a rotação e um touchpad verificado enganosamente em modos incompatíveis. O pad agora aguarda as dimensões da paisagem e o foco antes de aceitar toques. Modos incompatíveis desmarcam a caixa de seleção. Uma janela forçada a permanecer em retrato não pode exibir o pad. O alvo é um telefone em tela cheia.
- O substituto anydpi inicial foi removido no minSdk 26. O substituto mdpi final e o recurso adaptativo anydpi-v26 estão presentes em ambos os APKs. AAPT2 confirmou o lançador adaptativo na versão privada.

A verificação local usou JDK 25, Gradle 9.3.1 e SDK 36. Os comandos abaixo terminaram com código de saída 0. Ambas as compilações passaram em 42 testes de unidade sem pular. A execução privada reutilizou a tarefa de teste e depois passou por uma nova execução forçada. Ambos os relatórios lint mostram 0 erros e 10 avisos, incluindo restrições de orientação, suporte a ícones monocromáticos e plataforma existente, gerenciador de confiança e avisos de acessibilidade. Ambas as assinaturas verificadas. O verificador local ignorado correspondeu ao logotipo original byte por byte e todos os 23 PNGs de controle por tema por RGBA. O conjunto de scripts locais aceitou a sequência esperada e rejeitou a recreação simulada, a desconexão precoce e as configurações legadas expostas.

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

APK privado SHA-256 `e9e5cc32b14b80f85cb0b4941208172ad112e664736505e0bb27f082a086ce53`. A seguir, após a autorização do dispositivo, execute o [Teste do Galaxy A34](validation.md#configuração-da-fase-34-e-teste-de-rotação-pendente). Nenhuma instalação ADB, inicialização de dispositivo, capturas de tela, pareamento ao vivo, continuidade de sessão, perda de foco, teclado, inicializador ou validação de jogo foram realizadas para este candidato.

## Backlog somente do mantenedor (2026-12-16)

O mantenedor solicitou a remoção do rastreamento público de issues e da solicitação de contribuições. As 18 questões foram exportadas para um backlog privado do Markdown e encerradas sem comentários públicos. Não abra novas edições nem busque contribuições externas, a menos que o mantenedor altere explicitamente esta decisão. Continue usando CODEX.md e documentação técnica para continuidade interna. O mantenedor posteriormente confirmou o modelo de projeto pessoal: a fonte permanece pública sob a GPL-3.0, sem uma estrutura de participação da comunidade. Arquivos independentes de contribuição, conduta, relatórios e política de acessibilidade são removidos; os requisitos técnicos de segurança e acessibilidade permanecem na documentação de pareamento e projeto. O conector não pode excluir permanentemente problemas ou alterar configurações de recursos do repositório; essas operações exigem a CLI ou configurações do GitHub do mantenedor.

## README e limpeza de documentação (2026-12-16)

ChatGPT reorganizou o README público no main a pedido do mantenedor. O protocolo agora tem seu próprio [Visão geral do TOCP](tocp.md), com pareamento detalhado e referências do formato de transmissão retidas. Arquitetura, modos de receptor e detalhes de validação são consolidados em [escopo](scope.md). A primeira página mantém a motivação original do projeto, capturas JPEG reais da Fase 3.3, um breve resumo de recursos/status e links essenciais. Os emblemas compartilham uma paleta e incluem ícones; Rust é rotulado apenas por linguagem, com sua função experimental declarada na documentação da arquitetura. Os emblemas de desenvolvimento público mostram apenas ChatGPT e Codex CLI. Os registros históricos do fluxo de trabalho do OpenCode e as permissões do agente não foram alterados. Nenhum código de aplicativo, imagens, APKs ou configuração de tempo de execução foram alterados; nenhum novo dispositivo ou teste de aplicativo foi necessário. Verifique o estado local e avance main antes de retomar o backlog de validação de jogo existente.

## Ponto de verificação de integração principal (2026-12-16)

O mantenedor publicou a revisão da Fase 3.2 e a implementação da Fase 3.3, incluindo a correção de inicialização do Android, em `da7d57f` (22 arquivos). ChatGPT verificou o commit remoto e a árvore, conciliou a documentação e preparou esta integração main. Os três commits móveis anteriores já foram avançados para main em `f91cc3f`. A origem do aplicativo permanece inalterada por esta documentação e atualização auxiliar. A árvore de trabalho local e o estado do dispositivo não foram inspecionados de forma independente durante a integração.

- O mantenedor exerceu FIGHT e MOUSE no Galaxy A34 e relatou uma experiência de jogo inicial utilizável. As capturas mostram ambos os modos, não ações individuais de itens do jogo. O alinhamento à direita permanece sem solução; alterações de inserção anteriores não corrigiram a geometria observada. Retenha essas verificações pendentes para validação focada.
- O mantenedor rejeitou as visualizações de layout reconstruídas do `b1897ff` e publicou três capturas de tela originais do Galaxy A34 no `68bbf0b`. O README agora usa o combate real e as capturas do mouse, e a documentação do design inclui a terceira captura sem a troca do mouse. Estas capturas de tela mostram o tema local opcional; a construção de fonte pública usa arte independente. Não substitua maquetes por capturas reais sem aprovação. As visualizações SVG geradas foram removidas da árvore atual. Nenhum APK ou recurso de tema extraído foi publicado.
- O público [ajudante de sessão](../../start.sh) preserva o consentimento explícito e aceita sim em qualquer caso. A sintaxe Bash e a correspondência de confirmação foram verificadas; a execução do firewall ao vivo do auxiliar revisado não foi executada. O receptor permanece sem privilégios.
- Verificações relatadas anteriormente: 42 testes Android, 21 testes Go, race/checkptr, vet, compilações assinadas e correção de inicialização de dispositivo real. Nenhuma versão nova do Android, pacote Go ou teste de jogabilidade foi executado durante a integração remota.
- O mantenedor autorizou a consolidação no main e a exclusão da branch de recursos após a integração. Verifique as referências antes de retomar, avance o main local, preserve a configuração pessoal não rastreada e os artefatos ignorados. Próxima tarefa: reproduzir janelas reais e geometria de toque, refinar a navegação do mouse e validar inventário/baús/voo.

## Correção de inicialização da Fase 3.3 (2026-12-16)

Codex, recurso local/experiência móvel em f91cc3f. O histórico de falhas do Android 17 (informações de saída de atividade e Dropbox) confirmou a falha em MainActivity.immersive. A instalação agora instala seu conteúdo antes de solicitar o controlador de inserções de janela. Ambas as chamadas no modo controlador já seguem a instalação do conteúdo.

As verificações a seguir terminaram com código de saída 0 com 42 testes aprovados, sem testes ignorados, erros de lint 0 e 10 avisos. O APK privado foi lançado em 491 ms no Galaxy A34 SM-A346M. MainActivity permaneceu reiniciada com o PIN de pareamento visível e nenhuma nova falha nas informações de saída. Isso substitui o status de instalação abaixo apenas para inicialização. O pareamento e a jogabilidade permanecem pendentes de validação separada.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon -I ../assets/terraria/theme/local-theme.gradle :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
cp android/app/build/outputs/apk/debug/app-debug.apk assets/terraria/theme/toc-private.apk
apk=assets/terraria/theme/toc-private.apk
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify "$apk"
adb install -r "$apk"
bash android/test-startup.sh
git diff --check
```

## Candidato local da Fase 3.3 (2026-12-16)

Codex possui a integração em `feature/mobile-experience`, HEAD e `f91cc3f` remoto. A árvore de trabalho da Fase 3.2 permanece não confirmada e sua arte aprovada permanece inalterada. Mantenha a configuração pessoal não rastreada. A aprovação visual cobre apenas o projeto anterior. Nova geometria, ergonomia, inventário e interações mundiais aguardam a aprovação do dispositivo e da jogabilidade.

- MainActivity usa barras visíveis, gestos obrigatórios e recortes físicos. A mudança observada é consistente com reservas de barras ocultas (42 px no topo, 67 px à direita em uma imagem de 1170 × 540), inferidas sem telemetria de tempo de execução. PadLayout agora permite que os sticks capturem pontos não reclamados em até 70 unidades. Nenhuma visualização da área de trabalho estabelece inserções reais.
- MobilePad e PadInput adicionam MOUSE/FIGHT local explícito, um pad relativo e cliques retidos independentes. BAG permanece Y e a mão permanece B. PinPairing e InputBuffer implementam o [Extensão TCP3/TOC3](pairing.md#extensão-do-mouse-fase-33). Go pairing.go e receiver.go adicionam o caminho do mouse opcional correspondente. Nem o antigo modo móvel nem o clássico permitem um mouse. Use `-mouse` sozinho com a caixa de seleção do telefone.
- A revisão independente de nível 3 cobriu autenticação, pedidos, manipulação de repetição ACK, gravações parciais e limpeza. A revisão identificou amostras de ponteiros finais descartadas nos limites de clique e elevação. MainActivity agora faz amostras de contatos de navegação antes dessas bordas. Nenhuma outra descoberta de bloqueio. O ciclo de vida real do Android e o comportamento de entrada permanecem não verificados. Os testes usam apenas saída simulada e loopback.
- Os comandos locais abaixo usaram JDK 25, Android SDK 36, Gradle 9.3.1 e Go 1.27.5. Os auxiliares em construção são artefatos locais ignorados.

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

Todos os comandos finais terminaram com código de saída 0. Go passou em 21 testes e race/checkptr com vet limpo e formatação. O Android passou em 42 testes (13 buffer, 6 mouse, 7 entradas de pad, 9 layout, 7 pareamento), sem testes ignorados. O lint inicial rejeitou uma constante obsoleta da barra do sistema. Após a correção, o lint relatou 0 erros e 10 avisos. Ambos os APKs verificados e todos os 23 PNGs drawable correspondiam às respectivas fontes RGBA privadas ou independentes. Apenas o logotipo do projeto apareceu nos ativos do APK. O APK privado anterior foi mantido separadamente. A sintaxe auxiliar da sessão foi verificada apenas. Sem instalação, inicialização do receptor, edições de firewall ou injeção ao vivo.

Em seguida, obtenha autorização separada para o [teste do dispositivo](validation.md#teste-de-navegação-local-fase-33). Verifique o isolamento da LAN, o perfil do jogo e o Steam Input antes de avaliar a sensibilidade do mouse, alternar dispositivos de entrada, voo sustentado e cancelamento.

## Candidato móvel revisado da Fase 3.2 (2026-12-16)

Codex possui a revisão não confirmada em `feature/mobile-experience`, cabeça local e remota `f91cc3f`. Ele se baseia em quatro edições existentes da árvore de trabalho. Deixe a configuração pessoal não rastreada em paz. A aprovação do dispositivo permanece pendente. Os resultados anteriores do dispositivo abaixo se aplicam ao candidato anterior.

- Android `PadLayout`, `MobilePad`, `PadInput`, o glifo de voo independente e dois conjuntos de testes implementam o [controles revisados](design/README.md#antevisão-da-fase-32). A solicitação descendente de duas colunas substitui a avaliação horizontal. O contorno do slot lembra apenas uma solicitação local. MOVE pode compartilhar o bit de salto existente com o botão dedicado. O deslocamento do stick permanece em 70 unidades lógicas. Os raios de toque iniciais são 57 para separar alvos adjacentes. Nenhum receptor, pareamento ou mudanças de fio.
- A revisão focada de nível 3 descobriu que o alvo de voo inicial se estendia até o centro do manche em repouso. Reduziu seu raio para 10 e testou a borda superior e a liberação independente. Uma inspeção de arte local separada verificou os sprites 1,573. Os recursos privados requerem ativação explícita da sobreposição de depuração. A comparação renderizada usa geometria compilada e recursos APK decodificados com um plano de fundo aproximado, sem inserções do sistema. Mantenha a comparação e o APK locais.
- A verificação da raiz do repositório usou JDK 25, Android SDK 36 e Go 1.27.5. Os scripts auxiliares temporários abaixo são apenas evidências locais.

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

Cheques aprovados. A formatação Go não listou diferenças. O Android executou 34 testes com zero pulos ou falhas (13 buffers, 7 entradas, 7 geometrias, 7 pareamentos). A compilação de depuração normal subsequente reutilizou o resultado do teste. Lint relatou 0 erros e 10 avisos. Ambas as assinaturas verificadas. Cada APK correspondeu a todos os 23 PNGs desenháveis esperados, pixel por pixel. A construção normal continha o conjunto independente e apenas o logotipo do projeto nos ativos.

Em seguida, com autorização de dispositivo separada, verifique as bordas seguras, ambos os grupos de polegares, todas as dez teclas, salto sustentado com dois polegares mais mira/uso oposto, cancelamento e reconecte em um mundo seguro. A interação permanece no gamepad B. Os equivalentes de clique no inventário e o arrasto do gancho permanecem abertos. Nenhuma instalação, sessão de receptor ao vivo ou teste de jogabilidade foi realizada para esta revisão.

## Experiência Móvel da Fase 3.2 (2026-12-16)

Codex possui o candidato local em `feature/mobile-experience` com base no commit aprovado `4cc8644`, também verificado como o chefe da filial remota. O mantenedor autorizou posteriormente o teste do Galaxy A34 com isolamento temporário de rede. A implementação permanece não comprometida. Preserve o `opencode.json` pessoal não rastreado. Os dez JPEGs de referência privados ficaram fora do projeto.

- Android `PadLayout`, `PadInput`, `MobilePad`, `MainActivity` e recursos drawable originais implementam o [layout expandido](design/README.md#antevisão-da-fase-32). A visualização usa geometria compilada e arte do projeto. A aprovação da Fase 3.1 continua sendo a linha de base.
- `InputBuffer` enfileira transições de slot ao longo das bordas dos botões. `PinPairing.kt` e Go `pairing.go` distinguem [PIN móvel](pairing.md#compatibilidade-da-fase-32) do clássico antes de entregar uma chave de sessão. O pacote móvel adiciona um byte. Os formatos clássicos de PIN e token manual permanecem separados. `receiver.go` cria um teclado restrito somente após o pareamento móvel bem-sucedido. Sem novas dependências.
- A revisão independente somente leitura de nível 3 cobriu transporte, propriedade, resultados mistos e limpeza de falhas. A revisão identificou truncamento de UDP no limite de recepção do ACK e falta de teste parcial de pressionamento do teclado. O Android agora recebe um byte extra para rejeitar ACKs superdimensionados. Uma gravação curta simulada no teclado após uma gravação bem-sucedida do gamepad verifica quadros neutros forçados em ambos os dispositivos. A reinspeção focada não encontrou nenhum bloqueador pendente.
- Mantenha o [requisitos futuros](design/README.md#future-improvements) separados dos controles implementados. Priorize jogabilidade, ergonomia e feedback. Estenda o TOCP apenas para atender a uma necessidade concreta da aplicação.

A verificação local usou Go 1.27.5, JDK 25, Gradle 9.3.1 e SDK 36. Os comandos foram executados a partir da raiz do repositório.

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

Todas as verificações foram aprovadas. Sem diferenças de gofmt. Go passou em 18 testes, incluindo loopback, saída simulada e race/checkptr. O Android passou em 31 testes sem testes ignorados (13 buffers, 6 ponteiros e ações, 5 geometrias, 7 pares). Ambas as suítes usam `testdata/mobile-state.hex`. Gradle executou 49 tarefas em 51 segundos. Lint relatou 0 erros e 10 avisos. O APK de depuração assinado SHA-256 era `097c0ae51febc2fd797afe4cc4ca0ba537f5f877926bf570f00d6e8c2c913602`.

**Parcialmente validado no Galaxy A34. A fase 3.2 permanece aberta.** O mantenedor aprovou o design geral, seleção direta de todos os dez slots, mapa completo, minimapa e abertura de inventário. O stick navega no inventário e pressionar o gancho funciona. Os efeitos de poções e buffs permanecem não verificados.

O [sessão fechada](validation.md#fase-32-de-teste-do-galaxy-a34) gravou gamepad 4,393 e 88 relatórios de teclado. Todas as prensas observadas tiveram lançamentos, o estado final foi neutro e nenhum SYN_DROPPED ocorreu. O traçado do slot cobriu apenas 1, 2, 3, 5, 9 e 10. Não foi observado LT e RT simultâneos. A tabela temporária do firewall e os dispositivos virtuais foram removidos, ambas as portas ficaram livres e o ADB foi desconectado.

A seguir, use o [Feedback do mantenedor](design/README.md#feedback-do-dispositivo-da-fase-32) para uma barra de atalhos horizontal de 1 a 10, controles menores e botões de zoom menores perto da parte inferior. O inventário ainda precisa de equivalentes de clique esquerdo e direito. Arrastar visando agarrar, pausar e configurações permanecem pendentes. Este ponto de verificação registra apenas feedback.

## Experiência Móvel da Fase 3.1 (2026-12-16)

**Aprovado pelo mantenedor no Galaxy A34.** O [registro de teste](validation.md#experiência-móvel-da-fase-31-2026-12-16) abrange a aprovação visual e funcional dos controles existentes, sua colocação e ergonomia inicial. O [Captura de tela do Android](../design/previews/terramobile.png) é uma cópia inalterada da captura do mantenedor.

Codex preparou a Fase 3.1 em `feature/mobile-experience` de `05626d3`. O mantenedor autorizou a instalação, um teste de PIN isolado e publicação apenas neste ramo de recursos. Preserve o `opencode.json` pessoal não rastreado e exclua as saídas de construção.

- `MainActivity.kt` usa como padrão o novo painel de paisagem. **Use classic control layout** seleciona a predefinição anterior de 800 × 360 para uma conexão, independente do modo de pareamento. `PadLayout.kt` compartilha posições entre toque e desenho e ajusta os novos controles dentro de barras estáveis, recortes e margens de gestos. O caminho de redefinição existente é executado quando a geometria é alterada.
- `MobilePad.kt` desenha a mão do projeto, duas baquetas, JUMP superior externo e BAG superior esquerdo. Turquesa mostra toque e âmbar mostra USE local. Os cinco PNGs originais em `res/drawable-nodpi`, a opção de layout em `res/values/strings.xml` e o PNG de marca existente empacotado por meio de `android/app/build.gradle.kts` não precisam de novas dependências. Atualizado o público e o experimento 04 READMEs.
- Os mapeamentos de comando, deslocamento do stick de 70 unidades, limites de USE, liberação de ponteiro e lógica de neutralização são preservados. Sem novos gestos, comandos, alterações de transporte, PIN, TOCP ou Go. As visualizações da área de trabalho usaram a geometria e a arte Kotlin apenas para inspeção visual.
- `PadLayoutTest.kt` cobre limites e separação seguros, teste de acerto circular e propriedade, ancoragem em tela ampla, predefinição clássica e zero espaço utilizável. Durante o desenvolvimento, uma decodificação de logotipo anulável falhou na compilação e a inserção da API 28/29 falhou na leitura do lint. Ambos foram corrigidos antes da reprise completa.

A verificação foi executada na raiz do repositório com JDK 25, Gradle 9.3.1 e Android SDK 36.

```sh
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --offline --no-daemon --rerun-tasks :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --continue)
~/Android/Sdk/build-tools/36.0.0/apksigner verify --verbose android/app/build/outputs/apk/debug/app-debug.apk
git diff --check
```

Todos os três comandos terminaram com código de saída 0. Gradle executou 49 tarefas em 41 segundos. Todos os 24 testes JVM foram aprovados (13 InputBuffer, 6 PIN e 5 layout), sem testes ignorados. Lint relatou 0 erros e 10 avisos. O APK de depuração passou na verificação de assinatura v2. A mão empacotada e cinco controles correspondiam aos PNGs de origem. O APK SHA-256 era `8030bcac339741e384cfb91c15d5e5d2e180552bc0120dd34154e6b1ae9bc20f`.

O APK instalado corresponde à versão testada. A identidade do receptor salva foi preservada. O pareamento por PIN e o UDP autenticado funcionaram com o receptor Go existente. A limpeza verificou que a tabela temporária do firewall estava ausente, o TCP e o UDP 45678 estavam livres e o gamepad virtual havia desaparecido. ADB foi desconectado.

Em seguida, combine o próximo controle ou melhoria de jogabilidade com o mantenedor usando o [pendências de projeto](design/README.md#future-improvements). Configurações, edição de controles individuais, personalização de ícones, botões adicionais, navegação de inventário, seleção de toque, interação no peito e refinamentos ergonômicos são apenas propostas. Evolua o TOCP apenas conforme surgirem as necessidades da aplicação.

## Ponto de verificação histórico do PIN (fim de 2026-12-15)

A auditoria anterior usou `666f3ea` local e `95b0fec` remoto.

Leia o [registro de alterações](CHANGELOG.md#não-lançado--2026-12-15) e [Registro de hardware PIN](validation.md#experimento-04-pareamento-de-pin-2026-12-15) primeiro. Este ponto de verificação substitui atribuições de tarefas anteriores e decisões provisórias de pareamento abaixo. O mantenedor validou o PIN correto, conexão UDP autenticada, controles Terraria comuns, Android Home/desconexão em segundo plano e retorno à configuração no desligamento do receptor. OpenCode relatou 12 testes Go aprovados e 19 testes Kotlin, compilações bem-sucedidas e lint com zero erros/10 avisos. Nenhuma certificação de hardware de autenticação negativa ou aceitação total de jogo móvel é reivindicada.

**Integração do PIN concluída.** O mantenedor confirmou e enviou o candidato testado como `eeed01a` (10 arquivos alterados). Solicitação pull [#1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1) fundido em main em `a93bd0c` após reconciliar a documentação compartilhada com main. Verificou SHAs de blob Git correspondentes para fontes de entrada e pareamento Kotlin/Go, testes de pareamento e vetores de estado/ACK PIN em relação ao `eeed01a`. Nenhuma modificação na fonte ou testes adicionais no telefone foram feitos durante a integração. A finalização da compra local ainda pode estar no pareamento de recursos/pinos; verifique o status, mude para main e avance a partir de origin/main antes de iniciar o trabalho. Preserve o `opencode.json` pessoal não rastreado; não faça isso. O mantenedor removeu a tabela temporária do firewall sem um erro relatado e desconectou o ADB. Verifique a limpeza e restabeleça o isolamento eficaz antes de quaisquer novos testes em tempo real.

**Próxima tarefa do produto:** Experiência móvel, ícones e botões originais em estilo pixel, geometria, salto superior externo, voo e mira com dois polegares e, em seguida, expansão de ação suportada. Mantenha a predefinição de trabalho e o transporte. Consulte [projeto](design/README.md). ChatGPT retoma coordenação e trabalho direto; Codex preferido para implementação/testes locais, OpenCode somente quando necessário. Não retome sessões interrompidas do agente nem repita auditorias automaticamente.

## Estágio atual (ponto de verificação histórico da Fase 2)

Fase 1 concluída em 15/12/2026 em `be012ef`. O mantenedor aprovou o [resultados da sessão](validation.md#experimento-04-fase-1-2026-12-15), incluindo AIM + USE combinado em Terraria. As mudanças da Fase 2 começaram a partir desse commit limpo, verificado no GitHub. Codex relatou cinco testes Go aprovados e treze testes Kotlin. A compilação foi instalada e exercida em hardware. Veja o [Registro da fase 2](validation.md#experimento-04-fase-2-2026-12-15). O mantenedor posteriormente enviou os commits da Fase 2 por meio do `4f7dbfb`. A revisão independente completa do patch não foi estabelecida.

## Ambiente de trabalho (observações datadas)

- Repositório local: `~/Projects/touch-of-cthulhu`, branch main. Estação de trabalho Fedora 45, linux/amd64, kernel 7.3.8-300.fc45 no momento da auditoria; Core i7-3770, GNOME/Wayland, tela 1366x768 a aproximadamente 60 Hz.
- Dispositivo de teste Android: Galaxy A34, Termux, ADB sem fio, Wi-Fi de 5 GHz em testes anteriores. Nenhum cabo USB compatível disponível para teste no ponto de verificação.
- Ferramentas observadas: Go 1.27.5, Rust/Cargo 1.100.0, Python 3.15.2, JDK 25, Gradle 9.3.1, AGP 9.1.1, plataforma SDK 36, Build Tools 36.0.0, Platform Tools 37.0.3. Confirme as versões atuais em vez de assumir.
- SDK Android: `~/Android/Sdk`; executável local do Gradle: `~/.local/opt/gradle-9.3.1/bin/gradle`. Gradle ainda estava fora do PATH durante a Fase 2. O SDK ADB e o ADB empacotado no Fedora coexistem.
- Terraria instalou metadados: 1.4.6.2, FNA 26.3.0.0 e SDL3 incluído. Bibliotecas carregadas em tempo de execução e o caminho Steam Input por jogo não são verificados.
- Diretório de configuração local do Terraria: `~/.local/share/Terraria/`. Leia apenas as configurações relevantes; faça backup antes das edições autorizadas. Nunca publique a configuração pessoal completa.

## Evidências e experimentos

| Experimentar | Resultado registrado |
| --- | --- |
| 01 Entrada Go/u | Controlador virtual do Xbox 360 reconhecido pelo Steam; Movimento Terraria confirmado |
| 02 Go + Python/Termux UDP | ACKs correspondentes a 1,334/1,335; RTT mediano observado 8.67 ms; movimento confirmado |
| 03 Rust UDP | ACKs correspondentes a 1,353/1,354; RTT mediano observado 8.68 ms; validação equivalente no jogo não estabelecida |
| 04 Manual Kotlin + Go | APK inicial instalado sem fio; movimento, USE separado, abertura de estoque, multitoque e liberação reportada funcionando |
| 04 revisão de salto | LT substituiu A; salto e voo de asa sustentado confirmados no modo Journey |
| 04 combinados AIM + USE | Após uma falha anterior do ADB, o APK reconstruído foi instalado através do ADB sem fio. SHA-256 compatível com A34. Mantenedor relatou uso bem-sucedido em Terraria |

O remetente Python pesquisa ACKs durante o envio e fecha sem um dreno final dedicado. Um ACK final ausente pode ser um artefato de medição, e não uma perda de rede demonstrada. Os números do Go/Rust não estabelecem a superioridade do idioma, o atraso unilateral ou a latência do toque para a tela.

A fase 1 foi executada sem sudo. Evdev mostrou todos os oito setores de mira com RT, movimento e mira opostos, 59 pressionamentos e liberações de RT, 71 ativações de LT e eixos neutros no final. Não foi observada LT + RT simultânea nos estados amostrados. O relatório de jogo não certifica todas as direções, itens ou combinações de voo.

A cadeia temporária de nftables contou correspondências telefônicas 31,262 e uma investigação local descartada. O receptor parou, o joystick virtual desapareceu, a porta foi liberada, a tabela temporária foi removida e o ADB foi desconectado. Restaure o isolamento efetivo dos pares antes de outra execução ao vivo. O firewall original permite um amplo alcance UDP.

O inventário abre, mas não é navegável confortavelmente. A escala da UI foi corrigida de aproximadamente 0.489 para 1.0 nas configurações locais do jogo.

## Implementação histórica antes do pareamento do PIN

- Kotlin: `android/app/src/main/java/io/github/kayowillian/touchofcthulhu/MainActivity.kt`. Native Canvas, MotionEvent, visualização de pulsação e remetente UDP dedicado. Adjacente `InputBuffer.kt` lida com estados imutáveis, transições ordenadas de botões, cancelamento e codificação big-endian.
- Go: `experiments/04-manual-controller/receiver.go`. Receptor UDP de ponto único e gamepad virtual.
- O aplicativo atual mostra MOVE, AIM + USE, JUMP e BAG em tela preta de paisagem. O controle direito aciona RT em deslocamento radial de 20% e libera em ou abaixo de 15%, ou ao liberar/cancelar. O relatório mantenedor da Fase 1 se aplica ao remetente e ao destinatário anteriores.
- Formato manual experimental: 30 bytes, big-endian, UDP 45678. Token 16 bytes, sequência uint32, LX/LY/RX/RY int16 cada, máscara de botão uint16. Os bits 0/1/2 são mapeados para LT/RT/Y. Nenhum campo ACK ou versão. Watchdog nominal 150 ms, expiração do par cerca de 2 s, remetente ocioso espera 8 ms (taxa não garantida de 125 Hz).
- O formato anterior de 23 bytes é incompatível; veja [protocolo PoC](protocol-poc.md) e [experimento manual](experiments/04-manual-controller/README.md).

## Ligações de jogo conhecidas

O perfil personalizado foi reconfirmado antes da Fase 1. Reinspecione antes do teste.

| Ação | Gameplay | IU do gamepad |
| --- | --- | --- |
| Uso primário/confirmação | RT | A |
| Uso secundário | B | LB |
| Movimento / navegação | Controle esquerdo | Controle esquerdo / D-pad |
| Salte | LT | Nenhuma ligação direta encontrada |
| Inventário | Y | B ou Y |
| Hotbar anterior/próximo | LB/RB | LT/RT |
| Smart Select | Clique com o botão direito | Voltar |
| Smart Cursor | Clique com o controle esquerdo | RB |
| Agarrar | B | X |
| Montar | A | Clique com o botão direito |
| Bloqueio | X | Não mapeado |

As zonas mortas do perfil do controle direito eram zero. InvisibleCursorForGamepad e SmartCursorToggle eram verdadeiros. Nenhum prova a causa da mira ineficaz. O modo UI atual não possui A e RT pode alterar a seleção da barra de atalhos no inventário. O futuro modo de navegação explícito precisa de um mecanismo de ressincronização acessível ao usuário porque a abertura/fechamento pode ser ignorada pelo jogo.

## Pendências e prioridades de auditoria

| ID | Encontrando | Estado |
| --- | --- | --- |
| H01 | A zona FedoraWorkstation permitia amplos intervalos de portas altas TCP/UDP, incluindo UDP 45678. Uma regra de permissão restrita por si só era insuficiente para restringir o acesso de pares. | Mitigado temporariamente em ambas as sessões. Repita a verificação de isolamento antes de cada execução ao vivo |
| H02 | A regra Steam udev uaccess e ACL permitiram ao usuário atual acesso de gravação em /dev/uinput. | Criação de gamepad sem privilégios confirmada em ambas as fases. Verifique novamente a ACL a cada sessão |
| H03 | O token de texto claro não possui autenticação/integridade criptográfica de produção. | Limitação experimental; nenhuma implantação não confiável |
| H04 | A publicação Kotlin do estado mais recente pode apagar pares rápidos de imprensa/lançamento. | Todas as tentativas de alternância de BAG foram relatadas com sucesso. Nenhuma correlação por toque ou garantia para entradas mais breves |
| H05 | Uma UI paralisada pode deixar o remetente retransmitindo um estado obsoleto e não neutro, satisfazendo o watchdog da rede. | Correção local com pulsação de UI independente e redefinição de gestos obsoletos. Teste de travamento da IU real pendente |
| H06 | Go emite SYN_REPORTs individuais para cada alteração de eixo/botão. | Relatórios agrupados observados no hardware. Recuperação parcial de gravação testada com um gravador falso |
| H07 | A conversão de ponteiro para uintptr por meio do auxiliar ioctl precisa de uma revisão de segurança de memória Go. | Argumentos de configuração digitados convertidos apenas em syscall.Syscall. A criação do gamepad foi bem-sucedida com as chamadas revisadas |
| H08 | A combinação AIM + USE precisava de validação de jogo. | Relatórios positivos em ambas as fases. Rotas individuais verificadas somente na evdev |
| H09 | A jogabilidade e os mapeamentos de inventário são diferentes. | Precisa de navegação explícita na interface do usuário/confirm/cancel |
| H10 | Movimento, salto e mira separados requerem três contatos para voo/combate simultâneos. | Precisa de gesto configurável de salto/voo com dois polegares |

## Implementação local da Fase 2 (2026-12-15)

- H04/H05. Um FIFO contém no máximo 32 transições de máscara de botão. As alterações puras do eixo atualizam o estado mais recente. Aos 100 ms de idade na fila, estouro ou intervalo de pulsação da UI de 150 ms, o trabalho pendente é descartado e a saída retorna ao neutro. Uma pulsação de thread main de 32 ms mantém uma retenção estacionária válida. A redefinição limpa a propriedade do ponteiro e rejeita gestos antigos. Os limites são provisórios. O desligamento do remetente tenta três datagramas neutros, inclusive após uma falha no envio.
- H06/H07. O receptor valida seu endereço de ligação e abre o soquete UDP antes de criar a entrada u. Uma gravação contém todo o quadro alterado. Em uma gravação curta ou com falha, o receptor sai e tenta um quadro totalmente neutro antes da destruição do dispositivo. Uma falha de gravação persistente ainda pode impedir a neutralização. A conversão do ponteiro Go agora segue [inseguro.Regra de ponteiro 4](https://pkg.go.dev/unsafe#Pointer).
- O layout, a histerese, as atribuições dos botões e o pacote de 30 bytes permanecem inalterados. Ambas as suítes usam `experiments/04-manual-controller/testdata/manual-state.hex`. JUnit 4.13.2 é uma dependência somente de teste. Nenhuma dependência de produção foi adicionada.
- Os artefatos de linha de base foram preservados localmente sob `build/phase1/` ignorado antes de reconstruir as saídas padrão. Veja o [registro de validação](validation.md#experimento-04-fase-1-2026-12-15) para hashes de linha de base. O código da versão inalterado por si só não consegue identificar qual compilação está instalada.

### Verificação local

Na raiz do repositório, as verificações a seguir foram passadas em 2026-12-15. Go realizou cinco testes, também repetidos com o detector de condições de corrida e verificação rigorosa do ponteiro. Go vet não relatou problemas e gofmt não listou nenhum arquivo. Treze testes Kotlin JVM foram aprovados sem falhas. Gradle executou 49 tarefas em 47 segundos. O Android lint relatou zero erros e nove avisos. A compilação também alertou sobre a compatibilidade do SDK XML e o manuseio obsoleto. A verificação da assinatura do APK v2 foi aprovada.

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

A execução inicial do Gradle resolveu dependências de teste e lint online. A reprodução offline requer um cache preenchido. Os testes usaram um relógio simulado, remetente e gravador de saída. Essas verificações automatizadas precederam a sessão de hardware separada abaixo.

| Artefato local da Fase 2 | SHA-256 |
| --- | --- |
| Receptor Go | `9fef1df83663ec6e1a831e67ac1e93ba005579808cec494b67f3bde96fc22a34` |
| Depurar APK | `6e09cb2f7e9040aa7820c3ee43748cc92f4165e20e3c5a12f4a757c9a6de2672` |

## Regressão de hardware de fase 2

Os commits de origem `4b87054` e `685937b` correspondem à implementação revisada. O hash do APK acima corresponde ao APK base instalado. O Linux registrou 24 pares Y completos, 46 pares LT e cinco pares RT, oito setores de mira com RT e movimento oposto à mira. Não houve sobreposição de LT + RT nos relatos observados. O mantenedor relatou que cada tentativa de toque no BAG alternava o inventário, JUMP e AIM + USE funcionavam e nenhuma entrada travava. Nenhuma contagem independente no jogo foi registrada. O último estado era neutro. A proteção temporária foi removida após o desligamento. Verifique novamente o isolamento antes de executar outra operação do receptor.

## Transferência ChatGPT: Fase 3 e pareamento (2026-12-15)

O Codex está temporariamente fechado porque sua cota de cinco horas é baixa. ChatGPT está coordenando os próximos trabalhos; não assuma implementação local paralela. O mantenedor solicitou que todas as decisões e implementações significativas fossem registradas aqui antes que o Codex fosse retomado.

- A Fase 2 é a linha de base de trabalho. Preservar o layout existente como substituto, o buffer de entrada, relatórios evdev agrupados, watchdogs e o formato experimental de 30 bytes para o primeiro trabalho de layout.
- A Codex concluiu um relatório de pesquisa de design móvel no `~/Downloads/toc-mobile-design.md` local do mantenedor (reportou 7.253 palavras e 39 referências). ChatGPT revisou o relatório fornecido e verificou o decodificador Go relevante e o código do buffer Kotlin em `ca01232`; as referências externas não foram todas revalidadas de forma independente. O relatório é uma proposta, não um layout implementado ou testado. Não publique artefatos locais privados indiscriminadamente.
- O mantenedor aprovou o conceito de layout móvel: veja [direção de projeto](design/README.md), imagem pretendida `docs/design/mobile-layout-v1.png`. Verifique se o PNG existe na branch real. Preserve o logotipo da mão independente, a marca nominativa e o README público com tema conciso.
- Primeiras mudanças na jogabilidade: layout ancorado em escala de altura respeitando inserções seguras, salto superior-externo, controles originais em estilo de pixel, deslizar/manter LT com o polegar esquerdo opcional enquanto se move e Aim Only/Aim + Use. Mantenha os botões não suportados ocultos; nenhum inventário ao vivo simulado. Valide LT/RT simultâneos e eixos opostos, retenções estacionárias, cancelamento e rotação na A34. A geometria exata e os limites permanecem propostos enquanto se aguardam os testes do dispositivo.
- **Nova prioridade do mantenedor: substituir a entrada manual do token temporário de 32 caracteres por um PIN de seis dígitos o mais rápido possível. O código QR é uma opção posterior.** O pareamento é um fluxo de trabalho separado e não uma permissão para enfraquecer a autenticação. Veja [requisitos de pareamento](pairing.md). Manter o caminho do token existente até que o novo caminho seja implementado, revisado e validado; não volte silenciosamente para um modo mais fraco. Esse foi o ponto de verificação pré-implementação; veja a transferência de PIN subsequente.

## Transferência de implementação de pareamento de PIN (2026-12-15)

ChatGPT implementou o candidato experimental em [feature/pin-pairing](https://github.com/kayo-willian/touch-of-cthulhu/tree/feature/pin-pairing), com base em main `e135b46`. Ponto de verificação da documentação de origem e teste: `0e8e98b7a857`. Principal continua sendo a linha de base de trabalho da Fase 2; não mescle até que a compilação completa e a regressão de hardware tenham sido revisadas. Nenhuma tarefa do Codex foi emitida. Nenhuma alteração de dispositivo local, firewall ou entrada foi feita.

- Selecionou um design de transição livre de dependência: pré-provisione a impressão digital exata do certificado do receptor SHA-256 uma vez e, em seguida, autentique o PIN de seis dígitos sobre TLS 1.3 fixado em TCP 45678. Esta não é a primeira confiança somente PIN ou PAKE; QR e PAKE continuam sendo opções futuras. Fornecimento via ADB confiável ou cópia manual, retenha a identidade fora do repositório. O aplicativo lembra a impressão digital, não o PIN. Cinco tentativas de TCP aceitas no total e uma janela de uso único de 120 segundos.
- Nova chave de sessão aleatória de 32 bytes entregue apenas dentro de TLS; entrada UDP experimental de 54 bytes incompatível (TOC1, sequência uint64, quatro eixos, máscara de botão, HMAC-SHA256). Os mesmos três botões mapeados e implementação de InputBuffer/gamepad da Fase 2. A sessão é vinculada ao IP de origem autenticado e à primeira porta de origem UDP neutra. Sequência não crescente e HMAC errado são rejeitados; watchdog permanece 150 ms nominais, a sessão PIN termina após 2 s de inatividade. O conteúdo do datagrama é autenticado, não criptografado. Pacotes atrasados anteriormente não recebidos, atividade/ACK autenticado contínuo e UI de desconexão detalhada são limitações abertas.
- Arquivos: `experiments/04-manual-controller/{receiver.go,pairing.go,pairing_test.go,testdata/pin-state.hex}`, Android `{MainActivity.kt,PinPairing.kt}` e `PinPairingTest.kt`. Ramo de recursos atualizado AGENTS.md, README de experimento manual e [design/configuração de pareamento](https://github.com/kayo-willian/touch-of-cthulhu/blob/feature/pin-pairing/docs/pairing.md). O modo legado explícito em ambas as extremidades permanece disponível.
- Correção de evidências (15/12/2026): reivindicações anteriores de chicote ChatGPT Go/Kotlin executadas de forma independente e verificações de loopback TLS não possuem um registro de execução verificado e são retiradas como evidência de validação. Use o relatório de teste local OpenCode posterior e as observações de hardware mantenedor.
- Próximo: em uma busca de árvore local limpa e verifique o branch de recurso, execute testes/compilação Go completos e teste/montagem/lint do Android usando os comandos em seu pairing.md. Revise a diferença de origem, incluindo ciclo de vida e limites. Antes de qualquer execução ao vivo autorizada, restrinja AMBOS o TCP e o UDP 45678 ao par pretendido, provisione a identidade, instale o APK de depuração e valide o pareamento e as regressões da Fase 2. Confirme o comportamento de desconexão e considere o UDP ACK autenticado inicial antes da fusão. Nenhuma alteração de geometria/gesto móvel ainda. Não gaste a cota do Codex antes que o mantenedor a reinicie.

## Notas de planejamento anteriores (2026-12-15)

1. Priorize o layout, a aparência e os gestos dos controles do Terraria Mobile com arte desenhada de forma independente; reter o transporte de PIN experimental integrado. Concentre-se na navegação de inventário e movimento de dois polegares, voo e uso direcional. Preserve as ligações validadas como linha de base.
2. Mantenha o modo de inventário manual recuperável quando o jogo e o controlador divergirem. O controlador não pode inferir o estado do inventário ativo. Compare a entrada pretendida, os relatórios evdev e a jogabilidade visível separadamente para toques curtos e controles simultâneos.
3. Mantenha a paralisação da IU e a simulação de falha de saída distintas das evidências do dispositivo. Verifique novamente a perda de foco, retenção prolongada e desconecte com a participação do mantenedor quando autorizado.
4. Desenvolva requisitos de TOCP à medida que surgem necessidades de jogabilidade e confiabilidade. Reserve uma seção dedicada de protocolo/especificação e rede. Avalie registros de estado analógicos contínuos, além de ações discretas identificáveis, controle de versão, sessões, proteção de reprodução e segurança estabelecida (por exemplo, DTLS como candidato, não um design selecionado). Adicione vetores de teste compartilhados, exemplos de captura sintética, metodologia de desempenho e decodificação Wireshark.
5. Crie Rust toc-diagnostics independente de forma incremental: decodificação/conformidade offline, depois sequência de métricas, relatórios estruturados, evdev e benchmarks conforme justificado. Nenhum segundo receptor de produção. USB, testes de longa duração e aceitação do chefe permanecem como validação futura.

## Testes e decisões abertas

- Kotlin: normalização, histerese, ciclo de vida do ponteiro, cancelamento, transições rápidas, capacidade de resposta da UI, reconexão.
- Go: limites do decodificador, pacotes inválidos, quebra de sequência modular, propriedade de pares, watchdog, saída agrupada e falhas parciais com saída falsa.
- Linguagem cruzada: vetores comuns; entrada inválida e difusão limitada em testes isolados.
- Rede: contagem de estados enviados, recebidos, aceitos, descartados e aplicados separadamente; relatar distribuições e intervalos RTT sem compará-los à latência ponta a ponta.
- Decisões abertas: origem de mira fixa versus dinâmica, comportamento de cruzamento central, gesto de salto, sincronização de inventário, representação de ação lógica versus física, implementação de pareamento e segurança (UX selecionado primeiro com PIN; mecanismo de segurança aberto), plataformas suportadas. Não trate as sugestões como requisitos congelados.

## Política de agente compartilhado (2026-12-15)

O mantenedor aprovou o Ponytail como abordagem de engenharia padrão para ChatGPT, Codex e OpenCode (incluindo todos os subagentes). Siga a seção de simplicidade em [AGENTS.md](AGENTS.md); é a fonte compartilhada da verdade, não uma nova dependência de tempo de execução. O teste multiagente somente leitura do OpenCode relatou delegação e consolidação bem-sucedidas no main `f35ab05` local; ele não testou nem revisou a branch do recurso PIN. Prefira as próximas tarefas focadas, mudanças completas mínimas e revisões baseadas em evidências. Nenhuma alteração no código do aplicativo ou na configuração do agente local foi feita para esta política.

## Transferência de conclusão do PIN (substituída pelo ponto de verificação de final do dia)

OpenCode concluiu a implementação do escopo e a revisão focada, então o mantenedor interrompeu sua lenta sessão de hardware. ChatGPT e mantenedor finalizaram os testes manuais positivos. O candidato local final inclui ACKs autenticados, primeira porta ACK, prazo de inicialização de cinco segundos, atividade ativa de dois segundos, desligamento sem bloqueio do remetente com tentativas finais neutras e precedência explícita de impressão digital do certificado. O candidato testado já foi integrado ao main; a próxima ação é a experiência móvel, não outra auditoria completa. Consulte o ponto de verificação de final de dia e o registro de validação acima.

## Fluxo de trabalho do agente

Habilidades de projeto compartilhadas são rastreadas no `.agents/skills/`; consulte [a atribuição de função e os gatilhos](ai-workflow.md#habilidades-compartilhadas). Aplique `toc-handoff` a marcos relevantes e alterações de executor. As competências estão agora presentes no main juntamente com a implementação do PIN; a descoberta de habilidades locais não foi certificada. Sincronize o main local com segurança antes de usar.

ChatGPT coordena com o mantenedor e implementa diretamente quando prático. Codex é preferido para implementação e testes locais substanciais; OpenCode é opcional quando é realmente necessário, incluindo a indisponibilidade do Codex. Savant coordena DeepSeek para implementação e Iceman para revisões independentes focadas. Apenas um proprietário de implementação por vez. Atualize este arquivo antes de trocar de executores, incluindo trabalho interrompido, filial/base real, alterações locais, evidências de teste, riscos e próxima ação. Ver [Fluxo de trabalho de IA](ai-workflow.md). O mantenedor aprova validação de escopo e hardware.

Cada transferência deve indicar o commit base atual, tarefa, arquivos relevantes, restrições, testes, resultados reais e bloqueadores restantes. Atualize este ponto de verificação após um trabalho significativo. Mantenha relatórios completos de auditoria privada e credenciais locais fora do repositório público. A evidência histórica pertence à documentação do experimento; o status do projeto público pertence a README.md.

## Referências

- [Diretrizes do agente](AGENTS.md)
- [Status do projeto público](README.md)
- [Registro de alterações](CHANGELOG.md)
- [Escopo](scope.md)
- [Validação](validation.md)
- [Protocolo inicial](protocol-poc.md)
- [Experiência Rust](experiments/03-rust-receiver/README.md)
- [Controlador manual](experiments/04-manual-controller/README.md)
- [Pesquisa de controle móvel](mobile-controls-research.md)
