[English](../../design/README.md) | **Português brasileiro**

# Design móvel

Para o controlador liberado, siga o [guia do usuário](../usage.md). As seções abaixo preservam o histórico do projeto; as capturas anteriores não são capturas de tela do APK final assinado.

## Texturas de controle local

Antes de emparelhar, abra **Advanced settings → Import control textures (.zip)** e selecione um ZIP local contendo exatamente os 23 PNGs de controle mapeados em sua raiz. Use os nomes em [drawable-nodpi](../../../android/app/src/main/res/drawable-nodpi), excluindo o logotipo. O mapeamento local anterior usa 52 × 52 px, exceto `bag.png` (32 × 32), `flight.png` (28 × 28) e `slots.png` (520 × 52). O limite de ZIP é de 512 KiB e cada PNG deve caber em 64 KiB.

O aplicativo verifica o conjunto completo antes de substituir sua cópia local. **Use imported textures** alterna entre esta cópia e a arte incluída. A escolha persiste entre os lançamentos. Mantenha os arquivos proprietários fora dos commits e APKs do repositório.

## Configurações de controle da fase 3.5

Toque na engrenagem para liberar todas as entradas e abrir o menu do controlador. **Currículo** retorna ao mesmo modo. **Desconectar** encerra a sessão. O jogo para PC continua rodando.

- **Customize layout** edita o painel atual. Toque em um alvo ou arraste-o e use menos ou mais para alterar seu tamanho (65% a 160%, dependendo do espaço disponível). A engrenagem oculta ou revela a barra de ferramentas. O destaque segue a área de toque. Separe os alvos vermelhos antes de salvar.
- **Salvar** mantém as alterações localmente. **Cancelar** ou Voltar descarta o rascunho. **Reset layout** visualiza os padrões do painel atual. Salve para confirmar.
- As posições são relativas à tela utilizável. O aplicativo limita o movimento nas bordas e mantém o equipamento acessível. Se uma alteração na janela fizer com que os alvos se sobreponham, o painel afetado usará os padrões até que as posições salvas se ajustem novamente ou o jogador salve um novo layout. As edições de combate e mouse permanecem independentes.
- O receptor continua recebendo estado neutro durante a configuração. Voltar ao jogo requer novos toques. [Medições do dispositivo](../validation.md#geometria-e-editor-do-galaxy-a34-da-fase-35) substituirá a investigação de compensação da Fase 3.3 abaixo.

## Configuração da Fase 3.4 e identidade do aplicativo

O mantenedor aprovou a nova configuração de retrato, configurações avançadas e ícone do iniciador no Galaxy A34 e relatou operação normal. O controlador gira para paisagem após o pareamento bem-sucedido. A mão original é compartilhada entre recursos de marca, configuração e inicializador.

<p align="center">
  <img src="../../design/previews/phase-3.4-pairing.jpg" alt="Tela de conexão retrato" width="230" />
  <img src="../../design/previews/phase-3.4-advanced.jpg" alt="Advanced settings expandido" width="230" />
  <img src="../../design/previews/phase-3.4-app-icon.jpg" alt="Ícone real do iniciador do Android" width="230" />
</p>

*Capturas originais do Galaxy A34 fornecidas pelo mantenedor do teste da Fase 3.4. A aparência está aprovada; nenhuma outra reformulação está planejada para esta tela de configuração.*

Veja o [registro de validação](../validation.md#configuração-da-fase-34-e-teste-de-rotação-pendente) para resultados relatados e verificações formais restantes do ciclo de vida.

## Feedback do dispositivo da Fase 3.3

O mantenedor testou os modos de combate e navegação no Galaxy A34 em 16/12/2026. A direção visual aprovada é preservada. MOUSE/FIGHT é independente de BAG; o telefone não conhece o estado real do jogo.

![Modo de combate real da Fase 3.3 no Galaxy A34](../../design/previews/phase-3.3-combat.jpg)

![Modo real de navegação do mouse Fase 3.3 no Galaxy A34](../../design/previews/phase-3.3-mouse.jpg)

![Layout de combate real da Fase 3.3 sem modo mouse ativado](../../design/previews/phase-3.3-classic.jpg)

*Três capturas de tela originais do Android 1170 × 540 fornecidas e publicadas pelo mantenedor: combate com o botão MOUSE, navegação com mouse e layout de combate móvel sem o botão do mouse. Elas mostram um tema local anterior. A construção oficial envia obras de arte independentes e oferece suporte à importação local; o APK assinado é distribuído por meio de Releases, sem recursos extraídos do jogo.*

O mantenedor informou que o touchpad funciona bem o suficiente para jogar, embora exija alguma adaptação. Sua superfície retangular e a chave de modo podem ser refinadas posteriormente. A captura de combate da Fase 3.3 mostra o deslocamento interno histórico (corrigido na Fase 3.5): o centro do salto está próximo (1035, 375) em vez da referência móvel (1096, 361); o controle direito está próximo de (937, 442) em vez de (990, 434). A Fase 3.5 identificou inserções de gestos obrigatórias como a causa e corrigiu a geometria padrão; veja [resultados medidos](../validation.md#geometria-e-editor-do-galaxy-a34-da-fase-35).

Deslize no touchpad com um dedo e pressione LEFT/RIGHT com outro. Segure LEFT enquanto move para arrastar. Use FIGHT para retornar ao combate. A sensibilidade do mouse e as ações individuais de inventário, baús e itens ainda precisam de testes específicos.

## Feedback do dispositivo da Fase 3.2

**Parcialmente validado no Galaxy A34.** O mantenedor aprovou o design geral, seleção direta de todos os dez slots, mapa completo, minimapa e abertura de inventário. O [registro de sessão](../validation.md#fase-32-de-teste-do-galaxy-a34) separa observações de jogo de eventos de dispositivos virtuais. Os efeitos de poções e buffs ainda precisam de validação no jogo.

![Captura de tela real do Galaxy A34 do controlador Phase 3.2, com hotbar numerado, dois analógicos e botões de ação adicionais](../../design/previews/phase-3.2-device.webp)

*Captura de tela real do Android fornecida pelo mantenedor durante a avaliação do dispositivo em 16 de dezembro de 2026. Isso registra o layout parcialmente validado antes das revisões solicitadas, e não uma interface final aprovada.*

As solicitações a seguir registram esse julgamento. O candidato atual abaixo substitui a solicitação da barra de atalhos horizontal.

- Organize a barra de atalhos em uma linha horizontal, numerada de 1 a 10 da esquerda para a direita. Mantenha os atalhos diretos.
- Reduza o tamanho visual dos controles enquanto mantém alvos de toque confortáveis. Mova os botões de zoom menores perto da parte inferior, seguindo as referências móveis.
- Mantenha a navegação analógica do inventário. Adicione um clique com o botão esquerdo equivalente para pegar e colocar itens e um clique com o botão direito equivalente para abrir presentes, sacolas de chefe e outros itens utilizáveis. O botão de interação de jogo atual não cobre essas ações de inventário.
- Preserve o pressionar para agarrar e adicione mira direcional arrastando o controle do gancho em uma iteração posterior.
- Adicione controles de pausa e configurações.

## Antevisão da Fase 3.2

![Duas colunas de botões da barra de atalhos com grupos de ação em torno de ambos os analógicos](../../design/previews/phase-3.2.png)

*Renderização anterior da área de trabalho usando a arte do Android e layout Kotlin compilado em 1170 × 540. Esta visualização pressupõe zero inserções do sistema. O [Captura da Fase 3.1](#fase-31-no-android) abaixo é de um telefone real.*

O layout móvel padrão precisa de pareamento de PIN com o [modo receptor correspondente](../pairing.md#compatibilidade-da-fase-32). O candidato atual coloca os analógicos próximos aos cantos inferiores e move os botões de zoom para dentro de cada grupo de polegares. O recorte esquerdo conta para a margem do polegar. Em janelas estreitas, o layout é reduzido como uma unidade para manter os dois grupos separados.

| Posição | Ação de toque |
| --- | --- |
| Canto superior esquerdo, ao lado de BAG | As linhas de cima para baixo são 10/9, 8/7, 6/5, 4/3 e 2/1. Cada um envia sua chave de linha numérica, com 0 para o slot 10. O contorno amarelo lembra o último slot local pressionado até ser redefinido. A chave é liberada no elevador. Levante antes de escolher outro slot. |
| Fora do MOVE, de cima para baixo | Interação / Ação Secundária (mão), Smart Select (escolha), modo Mira |
| Dentro do MOVE, de cima para baixo | Cura Rápida, Mana Rápida, Buff Rápido |
| Dentro do AIM, de cima para baixo | Garra, item de uso independente, trava |
| Fora do AIM, de cima para baixo | Salte, monte, Smart Cursor |
| Canto superior direito, esquerda para direita | Estilo de minimapa de ciclo, mapa completo |
| Abaixo, dentro dos grupos de polegares | Diminua o zoom à esquerda, aumente o zoom à direita |

Comece um toque nas pequenas divisas acima do centro do MOVE para segurar o Jump enquanto dirige. Mantenha esse dedo pressionado e use AIM com o outro polegar. Deslizar pelas divisas depois de começar em outro lugar não ativa o Salto. Levantar o dedo em movimento libera sua solicitação de salto. O botão Jump dedicado funciona de forma independente.

A centelha dourada na mira significa **Aim + Use**. Toque para mudar para **Aim Only** (anel verde-azulado). Isso muda apenas a forma como o telefone interpreta o controle direito. No modo combinado, USE envolve 20% do deslocamento e libera 15%. O botão de uso separado mantém o mesmo gatilho em qualquer modo. Liberar uma fonte deixa a outra ativa. Uma nova sessão é iniciada no modo combinado.

A mão envia a ligação do gamepad B do perfil. Terraria decide se isso significa interação, uso alternativo ou luta. O gancho dedicado usa E. Verifique o [conflitos vinculativos](../validation.md#verificações-de-vinculação-da-fase-32) antes de testar. O feedback reflete as prensas locais, o último slot solicitado e o modo de mira. Ele não pode exibir conteúdo de itens, disponibilidade, tempos de espera, alvos ativos ou o slot selecionado do jogo.

### Observações de referência

O mantenedor forneceu dez capturas de tela móveis privadas. Quatro visualizações de jogo mostram uma barra de atalhos de duas colunas e cinco fileiras, botões menores flanqueando os analógicos e diferentes faces de mira, opções de itens, níveis de zoom e visibilidade do mapa. Uma visualização de inventário mantém os controles abaixo da grade. Uma visualização de layout coloca o armazenamento do jogador e o armazenamento do baú lado a lado. Os quatro restantes mostram uma seleção predefinida, uma visão geral do editor e configurações individuais de movimento e mira. Eles expõem tipos analógicos, de botão e radiais, um controle deslizante de tamanho e uma opção multitoque por controle.

As duas cópias da Fase 3.1 aprovada capturam byte por byte. Seus bastões ocupam mais tela do que a referência móvel. O protótipo mantém esse alcance e substitui a esteira horizontal do conceito pela vertical. O par de zoom fica ao lado dos mapas para manter o centro inferior limpo. Nenhuma imagem de jogo, fonte ou arte extraída faz parte deste design.

## Fase 3.1 no Android

![Captura de tela do Galaxy A34 mostrando o controle de movimento, mirar e usar o controle, saltar divisas e bolsa](../../design/previews/terramobile.png)

*Captura de tela real do Android do Galaxy A34. O mantenedor [Fase 3.1 aprovada](../validation.md#experiência-móvel-da-fase-31-2026-12-16) em 2026-12-16.*

O controle esquerdo move o personagem. O controle direito mira e usa o item equipado. A divisa dupla acima e fora do controle direito controla o salto, e a mochila no canto superior esquerdo alterna o inventário. A mão no centro é o símbolo do projeto. Os controles deixam espaço para recortes de tela e gestos do sistema.

Um anel turquesa marca um controle mantido. O anel direito fica âmbar quando o controlador envia USE. Essas dicas descrevem a entrada local. O telefone não consegue ver qual item está equipado ou se o inventário está aberto.

Selecione **Use classic control layout** antes de conectar para usar o layout anterior para uma sessão.

<a id="future-improvements"></a>

## Ideias de design adiadas

A seguir estão propostas históricas e ideias de validação restantes, não desenvolvimento programado ou requisitos de lançamento.

- **Movimento e voo.** Avalie o gesto de início da divisa contra um deslizar para cima e segure. Verifique voo sustentado, plataformas, cordas e cancelamento.
- **Multitoque e radiais.** Deixe os jogadores ativarem o deslizamento por controle. Defina quais ações permanecem mantidas quando um dedo cruza outro alvo e libere todas as suas ações ao levantar ou cancelar. Suporta analógicos, botões digitais e setores radiais com centro neutro, seleção visível e gesto de cancelamento.
- **Inventário e cursor.** Refine o modo manual do mouse implementado, valide a precisão, coleta, posicionamento, transferência e cancelamento. Preservar a comutação e neutralização explícita de FIGHT/MOUSE. O jogador deve verificar o item real e o destino no PC.
- **Baús e artesanato.** Valide a abertura e fechamento de um baú, transitando entre armazenamento e inventário, depositando, retirando, escolhendo uma receita e elaborando. Exija confirmação deliberada para ações em massa. Mantenha-os separados da ligação de interação única atual. Não adivinhe qual painel está aberto.
- **Editor de configurações e layout.** A Fase 3.5 implementa posicionamento, dimensionamento e redefinição individuais. Propostas anteriores de perfis, remapeamento, remoção e desfazer estão fora da versão inicial.
- **Personalização.** Ofereça ícones cósmicos desenhados de forma independente inspirados em Terraria e Moon Lord. Refine o alcance e as ações contextuais em testes de dispositivos. Adicione botões somente após confirmar as ligações e seu comportamento no modo pretendido.

## Conceito v1

O mantenedor selecionou o [conceito original gerado por IA](../../design/mobile-layout-v1.png) em 2026-12-15 seguindo a pesquisa de controles móveis. Ele guiou o layout da paisagem escura, os controles circulares e a posição de salto superior externa. O conceito inclui controles adicionais além do conjunto implementado.

Veja [pesquisa de controles móveis](../mobile-controls-research.md), [validação](../validation.md) e [contexto de desenvolvimento](../CODEX.md).

## Acessibilidade e ergonomia

Touch of Cthulhu tem como objetivo tornar o PC Terraria jogável por meio de um confortável controlador de tela sensível ao toque Android. Acessibilidade e ergonomia são requisitos do produto, mas o projeto é experimental e não reivindica conformidade formal de acessibilidade.

### Ambiente atual e limitações

O protótipo foi testado em um Galaxy A34 com Fedora e vanilla Terraria. Seus controles de tela de paisagem usam toque e multitoque. O suporte ao leitor de tela, dispositivos de entrada alternativos, comportamento em textos grandes, acessibilidade à visão colorida e uso por jogadores com deficiências motoras não foram avaliados sistematicamente. A navegação de inventário completo e a regressão sustentada de voo/combate de dois polegares permanecem não verificadas.

### Prioridades de design

- Forneça ícones legíveis, de alto contraste e desenhados de forma independente, com rótulos claros ou descrições acessíveis, sempre que possível.
- Use alvos de toque suficientemente grandes, inserções de tela seguras e feedback consistente que não dependa apenas da cor.
- Reduza toques simultâneos desnecessários; torne os gestos de salto/voo e os layouts de controle configuráveis à medida que o desenvolvimento avança.
- Preserve liberação, cancelamento e neutralização previsíveis quando a entrada ou a conexão for perdida.

Estes são objetivos de desenvolvimento, não afirmações de que a versão atual os implementa.
