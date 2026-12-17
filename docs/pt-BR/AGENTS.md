[English](../../AGENTS.md) | **Português brasileiro**

# Touch of Cthulhu | Diretrizes do agente

## Objetivo e escopo

Touch of Cthulhu (ToC) é um periférico touchscreen Android independente para vanilla Terraria no GNU/Linux. A experiência deve se assemelhar muito aos controles do Terraria Mobile enquanto o PC renderiza o jogo. Não é um gamepad genérico ou aplicativo de streaming.

- Preserve o funcionamento no Android sem root, a rede local e o jogo vanilla, sem mods obrigatórios ou servidores externos.
- Priorize entradas previsíveis, baixa latência, liberação segura e combate confortável com dois polegares. O caso de uso do Summoner (chicotes direcionais, movimento e voo sustentado das asas juntos) é um cenário central de aceitação.
- Trate o layout móvel, a arte original em estilo pixel, os gestos e a ergonomia como requisitos do produto, não como polimento decorativo. Evolua-os junto com a validação funcional.
- O controle externo não conhece o estado interno do jogo. Não sugira inventário ao vivo, mira automática nem estado confirmado do jogo ou da interface. Integrações opcionais exigem uma decisão separada.

## Colaboração e continuidade

O repositório é um projeto pessoal de código aberto, não uma iniciativa de desenvolvimento comunitário. Não solicite contribuições externas, testes, feedback ou assistência, crie issues públicas ou estabeleça fluxos de trabalho comunitários, a menos que o mantenedor solicite explicitamente. Mantenha o planejamento técnico e a validação nos documentos de projeto existentes e no backlog local. Preservar a licença GPL-3.0 e atribuição histórica.

ChatGPT, Codex CLI e OpenCode são colaboradores de desenvolvimento. A equipe experimental do OpenCode usa SubQ Savant como orquestrador, DeepSeek como desenvolvedor e Iceman como revisor; papéis e modelos podem mudar. Todos os agentes devem seguir este arquivo, incluindo tarefas delegadas. O mantenedor é responsável pelas decisões de produto e pela validação no jogo real.

- ChatGPT pode pesquisar, projetar, revisar, documentar e implementar alterações por meio do GitHub.
- Codex CLI é um parceiro ativo de implementação e revisão, especialmente para tarefas extensas, desenvolvimento local, depuração, compilações, testes automatizados, criação de perfil, refatoração e inspeção de ambiente. Também pode propor arquitetura e contestar decisões anteriores. Não se limita a auditorias.
- ChatGPT pode implementar diretamente quando for adequado. Codex é o executor local preferido; OpenCode é opcional quando realmente necessário, incluindo o esgotamento da cota do Codex, e não um estágio automático ou obrigatório. ChatGPT coordena com o mantenedor. Savant delega a implementação ao DeepSeek e solicita revisão do Iceman quando justificado. Um responsável ativo pela implementação e uma tarefa por vez. Antes de trocar de executores, registre trabalho inacabado, branch/base, resultados exatos de testes, bloqueadores e próxima ação em CODEX.md. Nunca presuma que outro agente tenha a mesma sessão ou estado local.
- Antes de trabalhar, leia este arquivo e [CODEX.md](CODEX.md), inspecione a fonte e a documentação relevantes e verifique a branch real, a árvore de trabalho e o estado remoto. Trate CODEX.md como um ponto de verificação datado, não como uma prova do estado atual.
- Coordene a propriedade de arquivos sobrepostos antes de alterações paralelas. Reconcilie diferenças reais e resultados de testes; não substitua o trabalho de outro agente ou do mantenedor.
- Relate alterações, evidências, comandos, bloqueadores, validação pendente e próximos passos de forma concisa. Atualize CODEX.md quando um marco ou decisão técnica mudar; mantenha o status público em README.md. Relatórios longos podem ser artefatos separados.
- Não solicite novamente uma auditoria geral quando as evidências existentes e uma inspeção focada forem suficientes.

## Níveis de execução OpenCode

O Savant deve selecionar o nível de execução mais baixo suficiente antes de delegar. Esta é uma decisão de roteamento, não uma fase de planejamento separada.

| Nível | Equipe | Quando usar |
| --- | --- | --- |
| 1 - Simples | Savant sozinho | Pequenas alterações na documentação, perguntas diretas, inspeção focada e edições triviais de baixo risco dentro de suas permissões. |
| 2 - Padrão | Savant + DeepSeek | Implementação com escopo definido, correções de bugs comuns, novos testes ou tarefas que precisam de um desenvolvedor. Savant verifica as diferenças e as evidências sem solicitar uma auditoria duplicada. |
| 3 - Crítico | Savant + DeepSeek + Iceman | Segurança, autenticação, alterações de sessão/ligação TOCP, simultaneidade, neutralização de entrada, alterações arquiteturais arriscadas ou outros trabalhos de alto impacto. Iceman realiza uma revisão independente e focada somente leitura antes da conclusão. |

- Para tarefas somente de revisão, use apenas o revisor necessário; não convoque um desenvolvedor a menos que uma correção seja atribuída. Se o Savant não tiver permissão para editar no nível 1, delegue ao DeepSeek no nível 2 em vez de ignorar as permissões.
- Escale quando o escopo, a incerteza, a falha na verificação ou o risco o justificarem. Não faça downgrade de trabalhos críticos para economizar tempo. Se um revisor essencial ou uma verificação obrigatória não estiver disponível, relate a validação restante como pendente.
- Mantenha um proprietário de implementação, um briefing limitado por delegação e carregue apenas habilidades relevantes. Evite planejamento redundante, revisões completas repetidas e ciclos entre agentes. Após uma correção, verifique novamente as descobertas afetadas em vez de reiniciar uma auditoria.
- Informar o nível selecionado e um breve motivo com o resultado da tarefa; nenhum documento de roteamento separado. O mantenedor pode solicitar revisão adicional. O Codex continua sendo o executor principal e segue os mesmos requisitos de proporcionalidade e revisão independente, quando aplicável.

## Habilidades compartilhadas

Use o escopo do projeto [habilidades do agente](ai-workflow.md#habilidades-compartilhadas) em `.agents/skills/`. Os seus procedimentos aplicam-se a todos os colaboradores, incluindo tarefas delegadas. Carregue apenas o que for relevante; para planejamento ou delegação não trivial use `toc-plan`, para implementação e evidência use `toc-implement`, para falhas use `toc-debug`, para revisão independente use `toc-review`, e para marcos relevantes ou trocas de executor use `toc-handoff`. Se a descoberta de habilidades nativas não estiver disponível, leia diretamente o SKILL.md correspondente. ChatGPT lê os mesmos procedimentos do GitHub ao coordenar o trabalho do projeto. As habilidades não alteram a autorização, a propriedade, as regras de segurança ou as permissões existentes do agente.

## Simplicidade (Ponytail)

Aplique a abordagem [Ponytail](https://github.com/DietrichGebert/ponytail), aprovada pelo mantenedor, a cada tarefa, incluindo planejamento, implementação, revisões e documentação, independentemente do agente ou modelo.

- Leia primeiro o código e os chamadores afetados. Resolva todo o problema solicitado, mas não amplie seu escopo.
- Prefira, na ordem: nenhum código novo quando desnecessário; código de projeto existente; biblioteca padrão ou recursos de plataforma nativa; dependências instaladas; código novo mínimo legível. Justifique qualquer nova dependência ou abstração por um requisito atual.
- Sem recursos especulativos, configuração não utilizada, wrappers redundantes, clichê, relatórios duplicados ou refatoradores não relacionados. Prefira a exclusão quando preservar o comportamento necessário. A clareza é mais importante do que a contagem de linhas.
- Corrija as causas raízes em vez de adicionar camadas de soluções alternativas. Preservar convenções, interfaces, comportamento e tratamento de erros durante a simplificação. Mantenha os refatoradores não relacionados separados.
- Nunca reduza a segurança, a validação de limites de confiança, a liberação segura de entradas, a acessibilidade, a calibração de dispositivos reais ou os testes necessários para economizar código ou tokens. Teste nova lógica não trivial, especialmente análise, simultaneidade e segurança de sessão.
- Marque atalhos limitados deliberados com `shortcut: <limit>, <when to upgrade>`. Não esconda o trabalho inacabado.
- Delegar apenas quando a tarefa for beneficiada por outro agente; evite auditorias completas repetidas ou trabalho duplicado. Relate brevemente alterações concretas, resultados de testes, o que não foi verificado e riscos remanescentes.

## Arquitetura

| Componente | Responsabilidade |
| --- | --- |
| Kotlin/Android | Manipulação de toque nativo, multitoque, renderização, gestos, layouts, estado de ação e cliente de rede |
| Go/Linux | Receptor oficial, sessões TOCP, validação, mapeamento de ações e saída de entrada |
| Rust | Diagnósticos independentes, conformidade de protocolo, benchmarks e testes de robustez; histórico receptor Rust continua sendo um experimento |
| Python | Histórico de remetente, testes auxiliares e automação; não é uma dependência de tempo de execução necessária |
| TOCP | Protocolo Touch of Cthulhu, um protocolo de camada de aplicação específico do projeto sobre UDP/IP |

Mantenha o processamento de gestos, a entrada lógica, a serialização, o tratamento de sessões, as ligações de jogos e a saída do kernel separáveis. Introduza módulos de forma incremental conforme necessário. Não substitua Kotlin/Go, adicione um segundo receptor de produção ou introduza uma estrutura apenas para estatísticas de linguagem. Proponha mudanças substanciais na arquitetura com evidências e obtenha a aprovação do mantenedor.

O destino inicial do Linux é linux/amd64. Outras plataformas, versões do Android e redes USB não são verificadas apenas porque são plausíveis.

## Regras de segurança e protocolo

- Use o princípio do menor privilégio. Confira o acesso real ao uinput antes de solicitar elevação; nunca permita que qualquer usuário escreva no dispositivo.
- O token UDP herdado explícito é texto claro e não é autenticação de produção. O modo PIN experimental padrão usa TLS 1.3 fixado e UDP autenticado e não criptografado; veja [pareamento](pairing.md). Restrinja o acesso experimental de forma eficaz a um par/rede de teste confiável. Uma regra de permissão restrita não substitui uma regra de permissão ampla existente. Não exponha o receptor à Internet.
- Não altere firewall, udev, Steam, Terraria, pacotes de sistema ou configurações de dispositivos sem autorização. Não inicie injeção real de gamepad, instalação de ADB ou testes de integração de dispositivos sem permissão para essa tarefa.
- Preservar a neutralização em caso de cancelamento, desconexão, perda de foco, falha do receptor e desligamento. Distinguir a vivacidade do transporte da capacidade de resposta da UI; uma entrada retida não deve expirar simplesmente porque o dedo permanece imóvel.
- Preservar transições digitais curtas, bem como um novo estado contínuo. Evite ações obsoletas, execução duplicada e filas ilimitadas. Publique alterações relacionadas ao evdev em um SYN_REPORT lógico. Falha no teste e tratamento de gravação parcial.
- Trate os formatos de 23 e 30 bytes como protótipos históricos separados, não como versões oficiais do TOCP. Documente alterações e compatibilidade antes de alterar o formato da ligação. Use vetores de teste sintéticos compartilhados entre implementações.
- Avalie os mecanismos de segurança de datagramas estabelecidos antes de escolher um projeto de produção; não invente a criptografia. Use tokens sintéticos em exemplos públicos. Nunca publique segredos, tokens de sessão reais, detalhes de redes privadas, capturas pessoais brutas ou jogos salvos.

## TOCP e diagnóstico

TOCP é um produto de rede de primeira classe para o portfólio do mantenedor. Desenvolva uma seção README dedicada e estabeleça progressivamente um diretório protocol/ com uma especificação normativa versionada, diagramas de bytes, sessões, autenticação, transporte, confiabilidade, compatibilidade, desempenho, vetores de teste, benchmarks e um dissecador Wireshark. Mantenha os formatos históricos distinguíveis da nova especificação. Derive requisitos de experimentos; não congele prematuramente o formato do fio.

A ferramenta Rust planejada, provisoriamente toc-diagnostics, deve ser útil de forma independente: análise offline e conformidade primeiro, depois análise de sequência/intervalo, inspeção evdev, resultados estruturados e testes de robustez isolados conforme justificado. Use Cargo e um lockfile quando ele se tornar um executável real. Rust não é uma dependência obrigatória da jogabilidade. Distinguir RTT, variação entre chegadas, latência unidirecional e latência de toque para display; usar métodos de temporização válidos e relatar incertezas.

## Construir e testar

Comandos de compilação de origem atuais, da raiz do repositório:

```sh
mkdir -p build
./build.sh
cd android
gradle --no-daemon :app:assembleDebug
```

Use a instalação local documentada do Gradle se o gradle não estiver no PATH (consulte CODEX.md). Verifique as versões da ferramenta e a configuração do SDK. Não afirme que um Gradle Wrapper, módulo Go, projeto Cargo ou CI exista até que isso aconteça.

Para cada alteração, execute formatação relevante, verificações estáticas, compilação e testes automatizados sempre que possível. Adicione testes focados para novos comportamentos. Prefira testes puros e saída simulada para lógica protocol/session/input. Registre comandos e resultados exatos; não relate um teste como aprovado se não tiver sido executado. Uma compilação não é instalação, a saída do evdev não é um comportamento no jogo e um ACK não é prova de entrada do jogo.

Os testes de jogabilidade exigem um mundo de teste seguro e o envolvimento do mantenedor. Valide mira em oito direções, movimento/mira oposta, voo sustentado, combate com dois polegares, confirmação/cancelamento de inventário, toques curtos, perda de foco e desconexão. Verifique o perfil do jogo ativo e a configuração da entrada Steam por jogo antes de atribuir falhas ao transporte de rede. Altere uma variável de diagnóstico por vez.

## Repositório e publicação

- Preservar experimentos históricos e resultados datados. As correções devem ser explícitas, em vez de reescrever as evidências. Não reorganize todo o projeto sem uma necessidade clara.
- Use inglês para código, mensagens de commit e documentação original. Mantenha as traduções em português brasileiro em docs/pt-BR/ e sincronize os links de idioma. Comunique-se com o mantenedor em português brasileiro. Mantenha a prosa clara e concisa; evite emojis e travessões decorativos.
- Preserve a licença GPL-3.0 e os identificadores SPDX GPL-3.0-only consistentes para o código original, quando aplicável. Não copie ou distribua arte, fontes, áudio, código ou recursos extraídos de propriedade da Terraria. Use recursos visuais de autoria independente.
- Verifique o status, o HEAD remoto e as diferenças antes de confirmar. Nunca execute reset, clean ou force push, descarte alterações ou exponha segredos sem autorização explícita. Mantenha os commits coerentes. Os commits diretos do main por ChatGPT foram autorizados para este projeto; Codex e OpenCode devem seguir a autorização Git da tarefa atual e não devem assumir permissão para enviar por push. Nenhuma gravação descoordenada simultânea.
- Não publique recursos não testados como suportados nem transforme propostas de roteiro em afirmações factuais. Registre a implementação, a construção, a instalação do dispositivo e a jogabilidade real como níveis de evidência distintos.
- Se uma dependência, alteração de sistema, decisão de licença ou alteração de arquitetura exceder o escopo da tarefa, explique a compensação e obtenha aprovação. Caso contrário, conclua o trabalho autorizado e forneça as próximas etapas viáveis.

Veja [CODEX.md](CODEX.md) para a transferência atual, [escopo](scope.md), [validação](validation.md), [pesquisa móvel](mobile-controls-research.md) e o [experimento de controlador manual](experiments/04-manual-controller/README.md).
