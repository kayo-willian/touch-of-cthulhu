---
name: toc-handoff
description: "Preservar a continuidade do projeto em um ponto de verificação de tarefa, interrupção, troca de agente ou final de sessão; atualize o CODEX.md e a documentação relevante sem inventar evidências."
---

[English](../../../../../.agents/skills/toc-handoff/SKILL.md) | **Português brasileiro**

# Trabalho de transferência

1. Inspecione a branch atual, base/HEAD, status e diferenças relevantes com as ferramentas disponíveis. Rotule explicitamente qualquer visualização somente remota ou estado local inacessível.
2. Atualize o ponto de verificação CODEX.md existente (não crie um arquivo de memória concorrente): proprietário e tarefa atuais, branch/base, trabalho concluído e inacabado, arquivos afetados, decisões, restrições, testes e resultados exatos executados, bloqueadores e uma próxima ação concreta.
3. Atualizar a documentação técnica relevante quando o comportamento mudar; atualize README.md apenas para status público verificado. Mantenha as evidências históricas intactas. Não inclua segredos, registros privados ou capturas pessoais.
4. Ao transferir para outro agente, identifique a próxima habilidade necessária e os critérios de aceitação. Reconcilie as edições atuais e entregue a mesma tarefa em vez de reiniciá-la. Se for somente leitura, devolva o ponto de verificação ao proprietário para gravação.
5. Nunca apresente o trabalho planejado como implementado ou implique que ocorreu um commit, build, verificação de hardware ou teste de jogabilidade, a menos que verificado. Respeite as permissões existentes do Git e do dispositivo.

Referência: [Transferência de Matt Pocock](https://github.com/mattpocock/skills/tree/main/skills/productivity/handoff).
