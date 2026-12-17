[English](../scope.md) | **Português brasileiro**

# Escopo do projeto e prioridades de engenharia

Touch of Cthulhu é destinado a jogadores que conhecem os controles do Terraria Mobile, mas desejam jogar sua própria cópia de desktop no GNU/Linux. O telefone é um controlador dedicado de tela sensível ao toque em paisagem com fundo escuro. O PC exibe o jogo.

## Requisitos originais e escopo de lançamento

- Entrada touchscreen do Android usando Kotlin e uma UI multitoque nativa.
- Receptor Linux em Go, com gamepad virtual via uinput.
- Redes locais; Wi-Fi exercitado, rede USB exploratória. Sem serviço de nuvem, root no Android ou necessidade de comprar a versão móvel do jogo.
- Compatibilidade dos controles principais com Terraria vanilla na Steam, sem mods ou alterações nos arquivos do jogo.
- Movimento, salto, mira, uso/ataque, seleção de hotbar e navegação de inventário; validar mapeamentos no jogo real.
- Priorize a capacidade de resposta de entrada e a liberação previsível de controles na desconexão.
- Não conceda acesso irrestrito ao uinput no eventual procedimento de instalação.

## Fora do escopo do lançamento inicial

- Dados de itens em tempo real ou inventário espelhado no telefone.
- Distribuição ou extração de ativos de jogos proprietários.
- Streaming de vídeo, crossplay, Bluetooth ou suporte para outros jogos.
- Adicionando Rust ou C sem necessidade medida.
- Reivindicações de latência zero ou compatibilidade completa antes da validação.

## Abordagem de validação (teste estendido adiado)

Meça a distribuição RTT de pacotes (mediana, p95, p99 e máximo), jitter, confirmações ausentes, entradas duplicadas e fora de ordem, comportamento de watchdog e resposta de toque para display separadamente. Teste toques simultâneos, pressionamentos breves de botões, interrupções de rede, sessões estendidas e jogabilidade real. Compare USB com Wi-Fi; não presuma que nenhum deles atenda a uma meta de latência sem medições.

## Licenciamento e recursos gráficos

A GPL-3.0 se aplica ao código original do projeto, não a ativos de jogos de terceiros. O APK oficial fornece arte de interface de usuário independente e oferece suporte à importação ZIP de textura local. Não copie sprites, logotipos, código-fonte, salvamentos ou arquivos de jogos proprietários no repositório ou nos pacotes de lançamento. Os usuários são responsáveis pelos direitos dos arquivos que importam. Veja o [guia de pacote de textura](usage.md#texturas-locais-dos-controles).

## Escolha da linguagem do receptor

Go continua sendo a linguagem principal do receptor Linux; Kotlin é a linguagem do cliente Android implementado. A prova de conceito em Rust é mantida para comparação, não como dependência de produção. Testes iniciais separados por Wi-Fi observaram medianas de RTT de 8,67 ms (Go) e 8,68 ms (Rust), utilizando o mesmo emissor Python baseado em polling. Isso não demonstra vantagem de desempenho de nenhuma das linguagens. Go foi escolhido pela movimentação já validada no jogo, simplicidade de implementação e facilidade de manutenção. Reavalie apenas se a análise de desempenho e benchmarks reproduzíveis demonstrarem uma limitação relevante.


## Arquitetura

| Componente | Tecnologia e função |
| --- | --- |
| Controlador Android | Kotlin: UI nativa, propriedade de toque e modos de entrada local |
| Receptor GNU/Linux | Go e uinput: validação de sessão e dispositivos virtuais |
| Comunicação em rede | [TOCP sobre UDP/IP](tocp.md), com pareamento de PIN TLS fixado sobre TCP |
| Diagnósticos e experimentos de protocolo | Rust: comparação histórica do receptor; diagnóstico independente adiado |
| Ferramentas auxiliares | Python: remetente histórico, experimentos e automação |

O destino de desktop inicial verificado é Linux amd64 (Fedora, Steam e vanilla Terraria). O receptor foi testado com acesso de uinput como usuário comum; a operação do receptor sem root depende das permissões corretas do dispositivo. A viabilidade da rede USB e do receptor Windows permanece exploratória.

## Controlador e controles publicados

Os testes do Galaxy A34 confirmaram multitoque básico, movimento, salto, mira e uso combinados e alternância de inventário. O layout móvel expandido adiciona dez atalhos de barra de atalho, ações rápidas, modo somente mira, uso independente de itens e um gesto experimental de início de voo em forma de chevron. A extensão do mouse Phase 3.3 adiciona um modo de navegação local explícito, touchpad relativo e cliques e pressionamentos contínuos independentes dos botões esquerdo e direito. O mantenedor aprovou os controles da Fase 3.5, alinhamento de layout, arte importada e personalização durante o jogo e também validou o mouse virtual fora do jogo.

Veja [design móvel e feedback real do dispositivo](design/README.md), [validação](validation.md) e [Compatibilidade do modo de pareamento](pairing.md). Mantenha o foco no jogo porque os eventos virtuais do teclado e do mouse podem atingir outros aplicativos. O telefone não lê o estado do jogo. O [Pré-lançamento experimental v0.0.1](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1) inclui um APK assinado e um pacote Linux. A validação completa do APK assinado em um dispositivo físico e os testes de regressão do receptor empacotado em uma LAN real continuam pendentes.

Para compilações e testes, siga o [receptor e instruções do Android](receiver/README.md). Provisione a impressão digital do receptor antes do pareamento; para o modo de mouse opcional, use o [auxiliar de sessão isolada](pairing.md#auxiliar-de-sessão-local-da-fase-33). Os sinalizadores de receptor `-mobile` e `-mouse` são modos separados. Selecione **Use classic control layout** e omita ambos os sinalizadores para o modo PIN clássico.

## Layout do repositório

| Caminho | Responsabilidade |
| --- | --- |
| android/ | Cliente Kotlin oficial, recursos e testes Android |
| receiver/ | Receptor Go, autenticação e vetores compartilhados de teste do formato de transmissão |
| start.sh, install.sh, build.sh | Iniciador Linux, instalação e compilação por usuário |
| scripts/release.sh | Pacote de distribuição Android e Linux assinado |
| assets/branding/ | Marca do projeto |
| docs/ | Guia do usuário, protocolo, arquitetura, design e evidências de teste |
| experiments/ | Experimentos históricos de Go, Python e Rust; não são necessários para executar a versão publicada |
| AGENTS.md, CODEX.md, .agents/skills/ | Continuidade do desenvolvimento interno |

O desenvolvimento inicial está completo; o trabalho exploratório não é um compromisso com lançamentos futuros.
