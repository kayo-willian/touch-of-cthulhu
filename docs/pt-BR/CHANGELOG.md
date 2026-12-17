[English](../../CHANGELOG.md) | **Português brasileiro**

# Registro de alterações

Este log de desenvolvimento registra trabalhos concluídos, evidências e integração pendente. Nenhuma versão estável ou versão normativa do TOCP está implícita.

## v0.0.1 — Versão experimental inicial (2026-12-17)

- Publicou o APK Android assinado, o arquivo AMD64 do GNU/Linux e o SHA256SUMS do commit de origem `e873ebf` como um [pre-release](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1).
- Relatou 51 testes Android e 21 Go aprovados, compilações isoladas bem-sucedidas, verificação de assinatura e verificações de pareamento e neutralização autenticadas por loopback. O mantenedor verificou ambas as somas de verificação do artefato antes do upload.
- A regressão completa da jogabilidade e a instalação do APK assinado em um telefone físico permanecem pendentes. O desenvolvimento inicial é concluído sem uma reivindicação de lançamento estável.

- A Fase 3.5 adiciona edição de layout local e importação de textura e corrige o alinhamento da paisagem. O mantenedor aprovou a jogabilidade no Galaxy A34 e testou o controle do mouse de desktop fora do Terraria.
- Movemos o receptor Go, testes e vetores para receiver/. Adicionada instalação por usuário, o comando toc e pacote Android e Linux assinado.

## Não lançado (2026-12-16)

### Fase 3.4 Interface de configuração e identidade do aplicativo

- Adicionada configuração de conexão retrato, controles automáticos de paisagem após pareamento bem-sucedido e retorno à configuração retrato ao desconectar.
- Redesenhada a interface de conexão nativa com o logotipo original da mão, uma paleta escura, texto Linux PC IPv4 e configurações avançadas recolhidas.
- Adicionados ícones de inicialização adaptativos e substitutos usando o recurso de marca original. O design existente de combate/mouse, TOCP, receptor Go e criptografia permanecem inalterados.
- Codex relatou 42/42 testes Android para compilações públicas e privadas, assinaturas APK válidas e lint com 0 erros e 10 avisos. O mantenedor posteriormente aprovou a aparência e relatou operação normal no Galaxy A34.
- Publicada a implementação em `692b7fc` e três capturas de dispositivos originais em `2b8e9a1`. Nenhum APK distribuído. O ciclo de vida final instrumentado e a regressão da jogabilidade permanecem excelentes.

### Organização do repositório

- Fonte pública GPL-3.0 e documentação técnica retidas como um projeto pessoal.
- Documentos de participação da comunidade, convites para relatórios públicos e modelos de solicitação de emissão/pull foram removidos. Requisitos técnicos consolidados de segurança e acessibilidade na documentação de pareamento e design móvel.

### Fase 3.3 Inventário e Interação Mundial

- Adicionada alternância explícita de FIGHT/MOUSE, touchpad relativo e cliques e segurações independentes entre esquerda e direita do mouse. BAG continua sendo um comando separado; o telefone não lê o estado do jogo.
- Adicionado mouse de entrada opcional e registros de estado TOC3 autenticados de 64 bytes com movimento cumulativo, transições de botão reconhecidas locais e neutralização. Os formatos anteriores de PIN e legados permanecem explícitos.
- Corrigida a ordem de inicialização do Android após uma falha do WindowInsetsController em um dispositivo real e adicionado um teste básico de funcionamento de inicialização. O teste subsequente do Galaxy A34 mostrou ambas as interfaces e o mantenedor relatou uma experiência inicial utilizável. O alinhamento do lado direito, ações de inventário detalhadas e combate sustentado permanecem em aberto.
- Verificações relatadas: 42 testes Android, 21 testes Go, race/checkptr, vet, compilações públicas/privadas assinadas e lint (0 erros, 10 avisos). A correção de inicialização foi testada separadamente no A34. Nenhuma reivindicação de lançamento estável.
- Consolidou o histórico de desenvolvimento móvel, documentou o backlog de contribuições públicas e adicionou confirmação que não diferencia maiúsculas de minúsculas ao auxiliar de sessão isolado. Substituídas as visualizações reconstruídas pelas capturas de tela reais do Galaxy A34 do mantenedor do `68bbf0b`. As capturas de tela mostram o tema local opcional; nenhum APK ou recurso de tema extraído foi publicado.

### Candidato móvel revisado da Fase 3.2

- Reformulado o hotbar em linhas descendentes de duas colunas (10/9 a 2/1), adicionado feedback de seleção local, geometria revisada do stick e voo experimental com início em chevron. O mantenedor aprovou a direção visual. O combate total e o posicionamento exato do dispositivo permanecem abertos.

### Candidato inicial da Fase 3.2

- Adicionado um [hotbar de duas colunas e controles expandidos](design/README.md#antevisão-da-fase-32), Aim Only e uso independente de itens. Os slots numerados mostram feedback de toque local.
- Adicionado um teclado de entrada restrito opcional ao lado do gamepad. O PIN móvel usa o sinalizador do receptor `-mobile` e um byte autenticado extra. Os caminhos clássico e legado mantêm seus formatos originais.
- Saída e liberação simuladas verificadas, incluindo falhas parciais. [Teste de entrada mista em dispositivos reais](validation.md#verificações-de-vinculação-da-fase-32) está pendente.

### Fase 3.1 Experiência Móvel

- Tornou o layout móvel o padrão do Android. Adicionados controles originais em estilo pixel, feedback de toque, posicionamento de área segura e uma opção de layout clássico no momento da conexão.
- Manteve MOVE, AIM + USE, JUMP e BAG, suas ligações, pareamento, transporte e comportamento de liberação de entrada inalterados.
- O mantenedor aprovou a aparência, posicionamento dos controles, ergonomia inicial e operação de todos os quatro controles do Galaxy A34. Veja o [Captura de tela do Android](../design/previews/terramobile.png) e [registro de teste](validation.md#experiência-móvel-da-fase-31-2026-12-16).
- Documentado [melhorias futuras](design/README.md#future-improvements) para personalização, inventário, interação com baús e controles contextuais.

## Não lançado – 2026-12-15

### Posto de controle no final do dia

O controlador Android agora tem um candidato experimental de pareamento de PIN funcional. O mantenedor confirmou o pareamento correto do PIN, controles normais do Terraria, desconexão no Android Home e retorno à configuração após o desligamento do receptor em um sistema Galaxy A34/Fedora real. Mobile Experience é o próximo pacote de trabalho do produto.

**Situação da publicação:** o mantenedor confirmou e enviou o candidato a PIN testado como `eeed01a` (10 arquivos alterados, 538 inserções, 73 exclusões). Solicitação pull [#1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1) mesclou-o no main em `a93bd0c`. A documentação compartilhada foi reconciliada com main antes da fusão, preservando as habilidades e o changelog. As fontes de entrada/pareamento Kotlin e Go, os testes de pareamento e ambos os vetores de teste PIN foram verificados em relação ao commit testado pelo Git blob SHA e combinados. A configuração pessoal do OpenCode não foi confirmada. Nenhum novo teste de telefone foi realizado após a integração.

### Adicionado: base do controlador e experimentos

- Estabeleceu o periférico touchscreen Android independente para vanilla Terraria no GNU/Linux, sem streaming de jogos, mods obrigatórios ou root do Android.
- Go/uinput gamepad virtual compatível com Xbox reconhecido pelo Steam; movimento testado em Terraria. Experimentos Python/Termux UDP e receptores independentes Rust forneceram evidências preliminares de transporte.
- Controlador de paisagem Kotlin nativo com dois manípulos analógicos, movimento, combinado AIM + USE, JUMP e BAG. Salto corrigido de A para LT; o voo sustentado das asas foi observado no jogo anterior. A ativação do RT com o botão direito usa 20% de engajamento e 15% de histerese de liberação.
- Nomeado protocolo experimental Touch of Cthulhu de transporte de camada de aplicação (TOCP); documentou formatos históricos de 23 bytes e 30 bytes separadamente. Kotlin/Go continua sendo a direção de produção; Os diagnósticos do Rust estão planejados, o Python permanece auxiliar.
- Observações UDP RTT anteriores: mediana de ms Go/Python 8.67 e mediana de ms Rust 8.68. As contagens de ACK correspondentes foram 1,334/1,335 e 1,353/1,354, respectivamente. O ACK final pode não ter sido drenado; isso não estabelece perda de pacotes, latência unidirecional, latência ponta a ponta ou vantagem de desempenho de linguagem.

### Alterado: confiabilidade da Fase 1 e Fase 2

- Validação combinada AIM + USE concluída em `be012ef`. Eixos de movimento/objetiva separados preservados e mapeamento LT/RT/Y existente.
- Implementado um FIFO limitado de 32 transições de máscara de botão, estado de eixo contínuo mais recente, limite de idade na fila de 100 ms, pulsação de UI de 32 ms e neutralização de inatividade de UI de 150 ms. A redefinição cancela a propriedade antiga do toque; shutdown tenta três datagramas neutros.
- Alterações de entrada relacionadas ao Linux agrupadas em um SYN_REPORT; tratamento aprimorado de falhas de gravação parcial e conversão de ponteiro ioctl digitado. Retido o watchdog do receptor de 150 ms e o acesso de entrada de privilégio mínimo.
- Implementação da Fase 2 Go e Kotlin confirmada como `4b87054` e `685937b`, com documentação por meio de `4f7dbfb`, enviada pelo mantenedor.
- Relatou cinco testes Go e treze testes Kotlin aprovados; verificações de corrida/checkptr, vet, formatação e compilação do Android aprovadas; lint teve zero erros e nove avisos. Hardware: 24 Y, 46 LT e cinco pares completos de imprensa/liberação RT, relatórios 3,798 evdev incluindo relatórios de múltiplas alterações 3,311, zero SYN_DROPPED e um estado final neutro. Todas as tentativas de toque no BAG e controles básicos relataram funcionar. Não foi observado LT/RT simultâneo; a parada deliberada da interface do usuário não foi testada.
- Corrigimos a escala da IU do jogo local e pesquisamos as diferentes ligações de jogabilidade e inventário. A navegação completa do inventário permanece incompleta.

### Adicionado: pareamento experimental de PIN

- Substituição da entrada manual de um token de 32 caracteres no novo modo por um PIN aleatório de seis dígitos de uso único, válido por 120 segundos e cinco tentativas de TCP aceitas. O modo legado explícito permanece disponível; sem downgrade automático.
- TLS 1.3 fixado selecionado sobre TCP 45678 usando uma impressão digital de certificado de receptor SHA-256 anteriormente confiável. Entregue uma chave de sessão aleatória de 32 bytes dentro do TLS. Esta não é uma primeira confiança apenas com PIN ou PAKE. A identidade do certificado persiste fora do repositório; o PIN é temporário.
- Adicionada entrada UDP autenticada de 54 bytes (`TOC1`, sequência uint64, quatro eixos int16, máscara uint16, HMAC-SHA256) e ACK autenticado de 44 bytes (`TOCA`, sequência uint64, HMAC-SHA256). Sessão vinculada ao IP autenticado e à primeira porta de origem UDP neutra, rejeita sequências não crescentes, MACs inválidos e bits de máscara não suportados. O UDP é autenticado, não criptografado.
- Adicionada confirmação de conexão inicial autenticada: retransmite estados neutros com uma espera de 8 ms até o primeiro ACK válido; o controle fica visível somente após a confirmação. Tempo limite inicial de cinco segundos em ambos os lados; Watchdog de entrada de 150 ms e limites de inatividade de sessão ativa/ACK de dois segundos.
- Valores de sequência ACK repetidos e zero rejeitados; ordenação de expiração de pareamento corrigida e mapeamento de erros; adicionado portão de capacidade API 29+ TLS; preferência de rotação de certificados adicionada com base nos carimbos de data/hora de provisionamento/validação mais recentes, sem aceitar certificados desconhecidos automaticamente.
- Parou o remetente em segundo plano/saída sem junções de thread de UI; trabalhador tenta estados neutros finais antes de fechar o soquete UDP. Watchdog permanece substituto. Layout da Fase 2 preservado e segurança de entrada.
- Adicionados testes focados de sessão, tempo limite, autenticação e vetores entre idiomas (incluindo `pin-ack.hex`). Nenhuma nova dependência de produção relatada.
- ChatGPT implementou inicialmente o candidato no ramo de recursos. OpenCode realizou revisão somente leitura, implementação, revisão independente focada e correções de acompanhamento. Savant verificou compilações relatadas; DeepSeek implementado, Iceman revisou os caminhos críticos. ChatGPT coordenou as quatro correções finais: primeira porta ACK, inicialização limitada, desligamento sem bloqueio com neutralização e precedência de impressão digital.
- As asserções de teste isoladas anteriores do ChatGPT não possuem registros de execução verificados e são retiradas como evidência de validação. Os resultados automatizados locais atuais são atribuídos aos relatórios OpenCode, não a uma nova execução independente do ChatGPT.

### Verificado: candidato final ao PIN

- OpenCode relatou 12 testes Go aprovados, detector de condições de corrida, veterinário, gofmt e construção de receptor com sucesso; 19 testes Kotlin/JVM aprovados (13 buffer de entrada, seis pares), Android lint zero erros/10 avisos, APK de depuração assinado construído. Execução final offline do Gradle: 49 tarefas, 43 segundos.
- Exportou `toc-pin-report.md` e `toc-pin-review.patch` para o diretório de downloads do mantenedor. As últimas cópias fornecidas têm prefixos SHA-256 `d4de09ef` e `c630a585` respectivamente. O patch inclui dez diferenças; configuração local e artefatos de construção excluídos. Esses identificadores de artefatos são relatados pelo OpenCode; a verificação de hash independente não foi estabelecida.
- Savant instalou o APK e provisionou o certificado via ADB sem fio; relatou acesso não privilegiado à entrada. OpenCode foi interrompido durante a sessão de hardware devido a atraso excessivo. O mantenedor e o ChatGPT concluíram os testes positivos manuais sem delegação adicional de multiagentes.
- O mantenedor reconstruiu e iniciou o receptor, viu o PIN bem-sucedido e os logs de conexão UDP autenticados, jogou Terraria normalmente, testou a desconexão inicial/em segundo plano, depois emparelhou novamente e parou o receptor com Ctrl+C; o aplicativo voltou à configuração.
- Contadores de firewall temporários: 23,543 permitiu correspondências de pares, bytes 1,930,678, zero quedas. O mantenedor executou a remoção da tabela temporária e desconectou o ADB. Estes são apenas contadores de firewall; verifique o estado pós-limpeza antes do próximo teste.
- Veja [validação](validation.md#experimento-04-pareamento-de-pin-2026-12-15) para limites de evidências e cobertura restante.

### Adicionado: branding e design de experiência móvel

- Nome Touch of Cthulhu selecionado e um logotipo original de mão/olho em pixel art com motivo de tela sensível ao toque, paleta azul-petróleo/beige/brown. Criou marca nominativa original em estilo pixel, layout de logotipo/título embutido e emblemas README temáticos.
- README refinado: projeto em desenvolvimento, tecnologias suportadas, TOCP experimental, escopo, validação e ferramentas de contribuição; adicionado link de fluxo de trabalho de IA e seis emblemas de desenvolvimento.
- A Codex produziu um relatório detalhado de pesquisa sobre controles móveis (relatado com 7.253 palavras, 39 referências); design revisado e conceito selecionado por mantenedor. Veja [pesquisa móvel](mobile-controls-research.md) e [projeto](design/README.md). O conceito não é uma captura de tela implementada.
- Geometria de referência proposta de 800 x 360, inserções seguras, dimensionamento de altura e ancoragem de borda, controles circulares originais em estilo pixel em torno de dois polegares, salto superior-externo, centro preto desobstruído e deslizar/manter voo com o polegar esquerdo enquanto mira/usa com o polegar direito. Mantenha a predefinição de trabalho atual como alternativa.
- Aim Only / Aim + Use proposto, cinto hotbar, heal/mana/buff, gancho, montagem, bloqueio, cursor / seleção inteligente, mapa e navegação de inventário. Os botões além das ligações suportadas permanecem conceituais; não representam o estado do jogo ao vivo ou arte extraída do Terraria. Nenhum layout móvel ou implementação de ícone no candidato a PIN.

### Adicionado: fluxo de trabalho e habilidades de desenvolvimento

- Trabalho coordenado por meio de AGENTS.md (regras permanentes), CODEX.md (transferência atual) e docs/ai-workflow.md (diagrama de colaboração da sereia). Ponytail adotado: menor alteração completa, reutilização de código existente, sem recursos especulativos, sem agentes desnecessários, nunca cortando segurança ou testes.
- OpenCode configurado localmente com SubQ Savant 1.4 Free como orquestrador, DeepSeek V4.1 Flash Free como desenvolvedor e Iceman Free como revisor somente leitura; OpenRouter é opcional, esses modelos iniciais foram oferecidos pela OpenCode. Codex e OpenCode CLI são executados localmente com inferência remota.
- Adicionadas cinco habilidades no escopo do projeto: toc-plan, toc-implement, toc-debug, toc-review e toc-handoff. Adicionados três níveis de execução OpenCode: simples (Savant), padrão (Savant + DeepSeek), crítico (mais Iceman), documentado através do commit main `1b30951`. As habilidades não são dependências de tempo de execução; a descoberta nativa e a sincronização de branch devem ser verificadas quando seguras.
- Decisão de fim de dia: ChatGPT é o coordenador padrão e pode implementar diretamente; Codex é preferido para implementação e testes locais substanciais; OpenCode está disponível apenas quando necessário, não como um substituto obrigatório ou estágio de revisão. Um proprietário de implementação ativo, uma tarefa com escopo definido, documentação atualizada antes de cada transferência. A coordenação multiagente provou ser demorada nesta sessão.

### Adicionado: padrões da comunidade

- Adicionado código de conduta específico do projeto, diretrizes de contribuição, política de segurança, declaração de acessibilidade, modelos de problemas de bugs e recursos e um modelo de solicitação pull. Estas são adições apenas de documentação. A disponibilidade de relatórios de vulnerabilidades privadas e o reconhecimento do perfil da comunidade do GitHub ainda precisam ser verificados.

### Próxima sessão

1. Sincronize a branch local do main com o origin/main usando uma atualização rápida, preservando a configuração pessoal não rastreada. A integração do PIN está completa; a revisão fonte testada é `eeed01a`, mesclada em `a93bd0c`.
2. Concluir excelentes testes negativos/de segurança e de regressão direcionados, conforme justificado; não repita auditorias completas. Limitações conhecidas: provisionamento confiável, UDP autenticado em texto claro, pacotes de sequência superior invisíveis e atrasados, rotação de certificados baseada em carimbo de data/hora, suporte para Android TLS e nenhuma implantação certificada na Internet.
3. Comece a experiência móvel: crie ícones originais e melhore botões/joysticks, layout e alvos de toque primeiro. Teste o salto superior externo, gesto configurável de salto/voo com o polegar esquerdo e controle independente do botão direito Aim Only / Aim + Use com ambos os polegares. Mantenha a linha de base funcional disponível; teste em A34 com liberação de entrada segura.
4. Estenda ligações e protocolo somente quando necessário para navegação/confirmação de inventário, hotbar, outras ações, ressincronização, personalização de layout. Nenhum estado de jogo fabricado. Preservar o transporte do PIN e a linha de base de segurança.
5. Posteriormente: especificação TOCP versionada, vetores compartilhados, dissector Wireshark, diagnóstico de rede medido em Rust, tethering USB, longa duração e aceitação de chefe/voo. O pareamento QR continua sendo um trabalho futuro opcional.

Veja [contexto de desenvolvimento](CODEX.md), [diretrizes do agente](AGENTS.md) e [Fluxo de trabalho de IA](ai-workflow.md).
