[English](../ai-workflow.md) | **Português brasileiro**

# Desenvolvimento assistido por IA

Touch of Cthulhu usa um fluxo de trabalho de desenvolvimento liderado por mantenedor. As ferramentas de IA auxiliam no desenvolvimento e na revisão; eles não são dependências de tempo de execução.

## Equipe

```mermaid
flowchart TD
    M["Maintainer<br/>Direction and gameplay validation"]
    C["ChatGPT<br/>Planning, coordination and review"]
    Q{"Local executor needed?"}
    A{"Codex available?"}
    X["Codex CLI<br/>Primary executor"]
    subgraph O["OpenCode · fallback executor"]
        S["SubQ Savant 1.4<br/>Orchestrator"]
        D["DeepSeek V4.1 Flash<br/>Developer"]
        I["Iceman<br/>Independent reviewer"]
        S -->|Standard or critical work| D
        S -. Critical or requested review .-> I
    end
    R["Touch of Cthulhu<br/>Code and shared documentation"]
    M --> C --> Q
    Q -->|No, direct work| R
    Q -->|Yes| A
    A -->|Yes| X
    A -->|No, if justified| S
    X --> R
    D --> R
    I -. Findings .-> S
    S --> R
    R -. Handoff .-> C
```

Todos os agentes seguem o [Ponytail](https://github.com/DietrichGebert/ponytail) princípios em [AGENTS.md](AGENTS.md). OpenRouter é um provedor de modelo opcional; a equipe inicial do OpenCode usa modelos oferecidos diretamente pelo OpenCode.

## Fluxo de trabalho compartilhado

1. O mantenedor e o ChatGPT definem uma tarefa e seus critérios de aceitação.
2. ChatGPT lida com trabalho direto quando prático. Codex é preferido para implementação e testes locais. OpenCode é opcional quando realmente necessário, incluindo indisponibilidade do Codex; ele assume a mesma tarefa, não uma duplicata. Savant coordena o DeepSeek e solicita a revisão do Iceman somente quando justificado.
3. Leia AGENTS.md, [CODEX.md](CODEX.md) e a fonte relevante na branch real antes da edição. Inspecione o trabalho inacabado e preserve as alterações locais.
4. Implemente a menor mudança completa, execute testes específicos e revise as alterações críticas de forma independente.
5. Atualize o CODEX.md antes de cada transferência ou interrupção: filial/base, proprietário, trabalho realizado, resultados exatos dos testes, riscos pendentes e próxima ação. Atualize a documentação técnica afetada quando o comportamento mudar.

Troque de executores somente após reconciliar o trabalho atual. Não execute implementações sobrepostas nem repita auditorias sem motivo. Respeite a autorização do Git e obtenha aprovação para testes em dispositivos reais. Nunca exponha credenciais ou dados locais confidenciais.

## Níveis de execução

OpenCode seleciona o nível mais baixo suficiente para cada tarefa de acordo com [the routing policy in AGENTS.md](AGENTS.md#níveis-de-execução-opencode). O trabalho simples fica com o Savant, a implementação padrão usa o DeepSeek e a implementação crítica também recebe a revisão independente focada do Iceman. As permissões, propriedade, verificações de segurança e regras de transferência existentes permanecem inalteradas.

## Habilidades compartilhadas

As cinco pequenas habilidades no escopo do projeto abaixo são procedimentos originais e específicos do projeto informados por Superpowers, Matt Pocock Skills e Addy Osmani Agent Skills. Eles usam o [Padrão de habilidades do agente](https://agentskills.io/specification) e morar em [`.agents/skills/`](../../.agents/skills/). Codex e OpenCode podem descobrir esse diretório comum. ChatGPT lê os mesmos arquivos do GitHub durante a coordenação. Nenhum instalador externo, gancho, executável ou estrutura extra é necessário.

| Habilidade | Usar |
| --- | --- |
| [toc-plan](.agents/skills/toc-plan/SKILL.md) | Definir critérios de aceitação e coordenar propriedade/delegação |
| [toc-implement](.agents/skills/toc-implement/SKILL.md) | Implementar e verificar mudanças no escopo |
| [toc-debug](.agents/skills/toc-debug/SKILL.md) | Rastreie falhas e verifique as correções da causa raiz |
| [toc-review](.agents/skills/toc-review/SKILL.md) | Revise de forma independente as evidências e os riscos |
| [toc-handoff](.agents/skills/toc-handoff/SKILL.md) | Preservar o trabalho no CODEX.md em pontos de verificação e transferências |

| Colaborador | Responsabilidades e habilidades padrão |
| --- | --- |
| ChatGPT | `toc-plan`, `toc-review`, `toc-handoff`; usar habilidades de implementação/depuração ao implementar diretamente |
| CLI do Codex | `toc-plan`, `toc-implement`, `toc-debug`, `toc-review`, `toc-handoff` conforme necessário |
| SubQ Savant | `toc-plan`, `toc-review`, `toc-handoff`; delegar implementação/depuração quando benéfico |
| DeepSeek | `toc-implement`, `toc-debug`, `toc-handoff`; relatar evidências para Savant |
| Iceman | `toc-review`; relatar as descobertas para Savant, permanecendo somente leitura |

A tabela atribui responsabilidades, não novas permissões de ferramentas. Os agentes seguem AGENTS.md mesmo quando nenhuma habilidade é selecionada. O carregamento nativo é preferido; leia diretamente o SKILL.md nomeado se uma ferramenta de habilidade não estiver disponível ou for negada. Não ignore ferramentas ou permissões negadas. Não há necessidade de carregar todas as habilidades para cada tarefa. O mantenedor mantém a autoridade final e não precisa invocar habilidades manualmente.

### Adoção local

Quando o executor ativo tiver uma árvore de trabalho limpa ou reconciliada com segurança, traga esse commit de documentação para o branch de trabalho usando o fluxo de trabalho Git existente. Reinicie as sessões Codex/OpenCode, se necessário, para descoberta. Verifique se os cinco nomes de habilidades estão disponíveis (ou podem ser lidos diretamente) e execute um exercício de planejamento/revisão somente leitura antes de confiar na invocação nativa. A configuração local do OpenCode permanece intacta; as regras de permissão existentes ainda se aplicam. Não são necessários testes ao vivo ou alterações no produto.

### Referências upstream

- [Superpowers](https://github.com/obra/superpowers): planejamento, delegação de escopo, teste, depuração e verificação.
- [Habilidades de Matt Pocock](https://github.com/mattpocock/skills): transferência durável.
- [Habilidades do agente Addy Osmani](https://github.com/addyosmani/agent-skills): revisão de engenharia e qualidade.
