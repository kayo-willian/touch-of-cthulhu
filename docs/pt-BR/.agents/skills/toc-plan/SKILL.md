---
name: toc-plan
description: "Planeje ou coordene uma tarefa Touch of Cthulhu, decida se deve delegar e defina critérios de aceitação antes de uma implementação não trivial."
---

[English](../../../../../.agents/skills/toc-plan/SKILL.md) | **Português brasileiro**

# Planejar e coordenar

1. Leia AGENTS.md, CODEX.md do repositório, documentos relevantes e código atual. Confirme a branch, a árvore de trabalho e o proprietário atual da tarefa; distinguir o ponto de verificação da evidência real.
2. Estabeleça o resultado solicitado, os limites do escopo e os critérios de aceitação observáveis. Pergunte ao mantenedor somente quando uma decisão não resolvida alterar materialmente a tarefa ou exigir autorização.
3. Para alterações substanciais, identifique Kotlin, Go, TOCP ou interfaces de diagnóstico afetadas e proponha a menor sequência completa, incluindo testes focados e considerações de reversão. Não introduza abstrações especulativas.
4. Codex é o principal proprietário da implementação local enquanto estiver disponível; Savant assume quando designado. Selecione o nível de execução mais baixo suficiente definido em AGENTS.md antes de delegar. Savant lida com trabalhos simples diretamente dentro de suas permissões, delega implementação padrão ao DeepSeek e solicita revisão independente do Iceman para trabalhos críticos. Forneça a cada um a base, os arquivos, o escopo, os requisitos de segurança e as evidências esperadas. Não atribua gravações sobrepostas nem duplique a tarefa principal.
5. Registre decisões significativas na documentação do projeto existente. Use toc-handoff nas alterações do executor. Pare em um limite de autorização real; uma habilidade nunca concede permissões.

Referência: [Planejamento e delegação Superpowers](https://github.com/obra/superpowers).
