---
name: toc-implement
description: "Implemente uma tarefa aprovada do Touch of Cthulhu com alterações mínimas, testes focados e verificações de conclusão baseadas em evidências."
---

[English](../../../../../.agents/skills/toc-implement/SKILL.md) | **Português brasileiro**

# Implementar e verificar

1. Leia AGENTS.md e CODEX.md; inspecionar as alterações existentes e a origem e os chamadores afetados. Confirme o escopo, o proprietário e a base da tarefa antes de modificar qualquer coisa.
2. Siga a arquitetura existente e as regras do Ponytail. Para um novo comportamento, prefira um teste de falha focado ou uma verificação reproduzível primeiro, quando for prático, e depois a menor alteração correta. Mantenha os refatoradores não relacionados separados.
3. Preservar neutralização de entrada, transições limitadas, validação de sessão e privilégios mínimos. Verifique os vetores sintéticos finais e compartilhados ao alterar a serialização TOCP ou o comportamento da sessão. Nenhuma injeção de gamepad ao vivo, configurações do sistema ou testes de dispositivos sem autorização.
4. Execute formatações relevantes, verificações estáticas, testes unitários e compilações disponíveis no ambiente. Leia a saída real e relate comandos exatos, status de saída e falhas significativas. Execute novamente as verificações relevantes após as correções. Um resultado simulado, construção, instalação de dispositivo e validação de jogo são evidências distintas.
5. Atualize a documentação técnica afetada e use toc-handoff para marcos relevantes. Solicite toc-review para alterações críticas; não faça merge ou push sem a autorização aplicável. Nunca reivindique sucesso além das evidências observadas.

Referências: [Superpowers no desenvolvimento e verificação orientados a testes](https://github.com/obra/superpowers), [Ponytail](https://github.com/DietrichGebert/ponytail).
