---
name: toc-debug
description: "Investigue sistematicamente uma falha ou regressão do Touch of Cthulhu antes de propor uma correção, especialmente problemas de entrada, UDP, TLS, ciclo de vida do Android ou receptor Linux."
---

[English](../../../../../.agents/skills/toc-debug/SKILL.md) | **Português brasileiro**

# Depurar com evidências

1. Leia AGENTS.md, CODEX.md e a implementação atual. Estabeleça o comportamento esperado e observado, o ambiente exato, a linha de base e uma reprodução segura. Se a reprodução não estiver disponível, indique isso.
2. Rastreie o limite da falha: evento de toque, estado lógico, buffer, serialização, transporte, validação de sessão, uinput, Steam Input ou jogabilidade visível. Não confunda reconhecimentos ou saída do evdev com comportamento do jogo.
3. Colete as evidências mínimas seguras e teste uma hipótese de cada vez. Prefira vetores sintéticos, saída falsa, loopback isolado e logs focados; não publique tokens reais ou capturas privadas. Não altere a configuração do dispositivo, firewall ou jogo sem permissão.
4. Demonstre a causa antes de soluções amplas. Adicione um teste de regressão focado quando possível e faça uma correção mínima. Se a causa permanecer desconhecida, relate a incerteza em vez de adivinhar.
5. Execute novamente a reprodução e as verificações de regressão relevantes usando o procedimento de verificação do toc-implement. Registre os riscos restantes no ponto de verificação.

Referência: [Superpowers na depuração sistemática](https://github.com/obra/superpowers/tree/main/skills/systematic-debugging).
