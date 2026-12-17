---
name: toc-review
description: "Revise de forma independente uma alteração no Touch of Cthulhu quanto à correção, segurança, segurança de entrada, facilidade de manutenção e evidências de teste; use revisão somente leitura quando atribuído ao Iceman."
---

[English](../../../../../.agents/skills/toc-review/SKILL.md) | **Português brasileiro**

# Revisão independente focada

1. Leia AGENTS.md, CODEX.md, a diferença real em relação à sua base declarada, chamadores relevantes e os critérios de aceitação. Revise apenas o escopo atribuído; não repita uma auditoria de todo o projeto sem motivo.
2. Verifique comportamento e casos extremos, compatibilidade e limites de protocolo, simultaneidade e ciclo de vida do Android, neutralização de entrada e falhas parciais, limites de segurança e privilégios, simplicidade e testes/documentação.
3. Examine as evidências exatas do executor. Se permitido, execute verificações independentes focadas; caso contrário, identifique explicitamente reivindicações não verificadas. Iceman é somente leitura: não edite ou execute comandos shell. Nunca infira a jogabilidade a partir de compilação ou saída de rede.
4. Relate primeiro as descobertas acionáveis, ordenadas por gravidade, com referência de arquivo/linha ou código, impacto, condição de acionamento e uma correção proposta. Separe os bloqueadores das melhorias opcionais e indique o escopo inspecionado.
5. Relate se as evidências revisadas apoiam os critérios de aceitação, o que permanece não verificado e qualquer decisão que exija minha aprovação. Devolva as descobertas ao proprietário da implementação; nunca mescle, implante ou altere permissões de forma independente.

Referências: [Revisão e qualidade do código Addy Osmani](https://github.com/addyosmani/agent-skills/tree/main/skills/code-review-and-quality), [Verificação Superpowers](https://github.com/obra/superpowers/tree/main/skills/verification-before-completion).
