[English](../mobile-controls-research.md) | **Português brasileiro**

# Controles de toque inspirados em Terraria: pesquisa e design

Data da pesquisa: 2026-12-15. Esta é uma especificação comportamental independente baseada em documentação pública, não uma cópia do código-fonte ou arte do Terraria. A documentação de lançamento móvel 1.4.5 é a linha de base do design; A versão exata do PC instalada e o perfil de controle ativo ainda precisam ser verificados.

## Achados históricos e arquitetônicos

A declaração da DR Studios de fevereiro de 2026 explica que seu lançamento móvel de 2019 usou a fonte do jogo para PC como base para uma nova interface touchscreen; a equipe posteriormente usou o código do jogo compartilhado para o trabalho no console. A versão 1.4.5 reconstruiu o editor de toque e introduziu entradas radiais personalizáveis, multitoque deslizante e alternância de ação primária/secundária. Isso explica por que os controles móveis nativos podem depender do estado do jogo. ToC é um periférico de entrada externo e não recebe esse estado.

No Linux, a porta nativa do PC usa tecnologia relacionada a FNA/XNA (detecção SteamDB); FNA documenta suporte ao controlador SDL. A versão exata da biblioteca e se o Steam Input está traduzindo eventos na máquina de teste não foram estabelecidos. A validação uinput/Steam/evtest existente é uma evidência mais forte de compatibilidade nessa máquina do que suposições genéricas sobre o tempo de execução.

## Comportamento de referência e plano de implementação

| Recurso | Comportamento móvel nativo | Abordagem/limitação do ToC |
| --- | --- | --- |
| Controle esquerdo | Movimento e gestos ascendentes opcionais para saltar/voar | Preservar o movimento analógico funcional; adicionar salto swipe/single/double-up opcional e botão de salto independente; testar cordas e plataformas |
| Manípulo direito | Mira direcional e uso de itens; modos somente de mira disponíveis | O experimento atual de bastão combinado emite eixos direitos e RT; validar a segmentação real, adicionar alternância somente de mira controlada pelo usuário |
| Salte e voe | Mantenha ou cole gestos, configuráveis | Porão de LT existente validado, incluindo asas |
| Ação secundária | A alternância de ação na versão 1.4.5 altera o comportamento de uso de itens | Alternação explícita e ação alternativa vinculada separadamente; nenhum conhecimento automático de itens |
| Cursor inteligente | Segmentação sensível ao contexto pelo jogo | Mapear para ligação do Smart Cursor do gamepad nativo; modo de controles do usuário |
| Bloqueio | Selecione/cicle o alvo usando o comportamento de jogo integrado | Vincular bloqueio nativo; não implemente detecção de alvo ou combate automatizado |
| Cura/mana/buff | Ações rápidas | Verifique as ligações do gamepad; atribuir através de um perfil de PC dedicado configurável pelo usuário |
| Garra/mount/interact | Controles dedicados | Mapear através do perfil do PC; validar comportamento direcional |
| Barra de atalho | Seleção por toque de slots visíveis | Primeiro implemente a seleção nativa anterior/próxima ou radial; seleção direta de slots investiga ligações de PC ou backend de teclado, sem fingir saber o slot real selecionado |
| Inventário | Grade de item real, arrastar/soltar e ações contextuais | Modo de inventário/navegação manual explícito: direção, confirmação, cancelamento, clique alternativo. Nenhum ícone ou contagem de itens ativos sem integração com o jogo |
| Mapa/zoom | Controles e gestos do mapa | Vincule ações de PC disponíveis; mapeamento de pinça opcional |
| Radiais | Até quatro ações direcionais em um botão | Gesto de quatro direções configurável com semântica de liberação/cancelamento |
| Multitoque deslizante | O botão inicial pode permanecer pressionado enquanto o dedo se move por outros controles habilitados | Rastreie ações realizadas por ponteiro e libere em caso de perda up/cancel/focus; opt-in por controle; testar voo e ataque com dois polegares |
| Disposição | Manípulos móveis/redimensionáveis, botões, radiais, carregamentos múltiplos | Coordenadas normalizadas, reconhecimento de área segura, ícones de autoria independente, importação/exportação de perfil e editor de layout |

## Arquitetura proposta

Mantenha a entrada/renderização nativa do Kotlin e Go/uinput. Separe a camada de gesto de toque, o estado de ação lógica, o transporte com versão, o perfil de ligação do PC e a saída de eventos do Linux. Mantenha um perfil de controlador em bom estado e evite codificar todas as ligações do Terraria. Publique apenas obras de arte originais; não distribua texturas de jogos, sprites, sons, fontes, código ou ativos extraídos. A GPL-3.0 se aplica ao nosso próprio código, não ao conteúdo proprietário da Terraria. A permissão para quaisquer ativos originais do jogo não foi estabelecida.

Use fundo preto, controles circulares azuis/ardósia, pictogramas originais em estilo de pixel, uma área central desobstruída e controles agrupados próximos aos polegares. Um perfil opcional orientado para Summoner deve priorizar o uso direcional, movimento, salto/voo contínuo, cura rápida, bloqueio e troca rápida de arma. Mantenha as variantes simplificadas e avançadas editáveis. A fidelidade visual não deve implicar inventário ao vivo ou sincronização do estado do jogo.

## Diagnóstico de perfil de PC

Inspecione o perfil selecionado no próprio `input profiles.json` do testador (não em um perfil de terceiros baixado). Compare a jogabilidade e as ligações da interface do usuário e as configurações relacionadas à mira. A captura atual prova que ABS_RX/ABS_RY alcança o testador do Linux e Steam, mas não que o jogo os utiliza corretamente. `InvisibleCursorForGamepad` era verdade; a visibilidade por si só não é prova de uma falha de mira. Teste um cursor visível, arma de longo alcance e chicote, Smart Cursor ligado/desligado, gamepad nativo vs Steam Input, se necessário. Mantenha um backup antes de qualquer edição de configuração. Evite ativar ataques automáticos no modo inventário.

## Marcos e aceitação

1. Combate: ataques direcionais de chicote, voo e movimento juntos, sem entradas presas, comportamento de mira/uso configurável. Teste todas as quatro direções e diagonais, movimento oposto e mira, desconexão e perda de foco.
2. Navegação: confirmação/cancelamento confiável, movimentação de estoque, troca de hotbar; não teste nenhum uso não intencional de itens enquanto estiver no modo de navegação.
3. Ações e layout avançados: posições/tamanhos configuráveis, ícones originais em estilo pixel, controles radiais, multitoque deslizante, perfis.
4. Proteção de transporte: sessões autenticadas com versão, transições curtas explícitas, watchdog neutro, distribuições e perdas de latência medidas, Wi-Fi e USB. Nenhuma reivindicação de latência não verificada.
5. Pesquisa opcional: integração do estado do jogo (separado, opcional, mudaria a restrição vanilla/no-mod). Não faça disso um pré-requisito.

O atual APK combinado de objetivo/uso ainda está sendo testado. Nenhum código ou configuração do jogo foi alterado como parte desta pesquisa.

## Fontes

- DR Studios, histórico de desenvolvimento de fevereiro de 2026: https://forums.terraria.org/index.php?threads/terraria-state-of-the-game-february-2026.148264/
- Postagem oficial de lançamento 1.4.5, recursos móveis e de console: https://forums.terraria.org/index.php?threads/terraria-1-4-5-bigger-boulder-available-now.145773/
- Visualização do editor de outubro de 2025: https://forums.terraria.org/index.php?threads/terraria-state-of-the-game-october-2025.145085/
- Controles oficiais do jogo wiki (a seção móvel contém material mais antigo): https://terraria.wiki.gg/wiki/Game_controls
- Histórico da versão móvel: https://terraria.wiki.gg/wiki/Mobile_version_history
- Configurações: https://terraria.wiki.gg/wiki/Settings
- Bloqueio: https://terraria.wiki.gg/wiki/Lock_on
- FNA controller documentation: https://github.com/FNA-XNA/docs/blob/main/docs/4%3A-FNA-and-Windows-API.md
- Detecção de tecnologia SteamDB (terceiros): https://steamdb.info/app/105600/config/
