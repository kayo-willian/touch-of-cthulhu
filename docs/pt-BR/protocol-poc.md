[English](../protocol-poc.md) | **Português brasileiro**

# Protocolo UDP experimental

Este documento descreve o experimento 02. Ele não é uma especificação de produção.

O receptor escuta na porta UDP 45678 de um endereço IPv4 selecionado explicitamente. Cada datagrama de entrada ocupa 23 bytes, na ordem de bytes da rede:

| Deslocamento | Tamanho | Campo |
| ---: | ---: | --- |
| 0 | 16 | Token aleatório temporário |
| 16 | 4 | Número de sequência sem sinal |
| 20 | 2 | Eixo horizontal com sinal |
| 22 | 1 | Estado do botão A (0 ou 1) |

O receptor responde com uma confirmação que contém um número de sequência de 4 bytes. O emissor de teste agenda atualizações periódicas a 120 Hz. O receptor rejeita tokens diferentes do esperado, estados inválidos do botão e números de sequência antigos. A sessão fica vinculada ao endereço e à porta de origem do primeiro pacote aceito. Após 150 ms sem aceitar pacotes, o receptor tenta neutralizar as entradas ativas. Após dois segundos, descarta o vínculo com o par. O comportamento real desses prazos sob carga ainda não foi medido.

O formato não tem campo de versão, criptografia, confirmações autenticadas nem negociação de sessão resistente à repetição de mensagens. Apenas um eixo e um botão são transmitidos. O token é enviado em texto claro e não serve como autenticação em produção. Restrinja o uso a um ambiente local de teste confiável.

A próxima versão do protocolo deve transportar o estado completo do controle, números de sequência e autenticação de sessão, além de tratar explicitamente transições rápidas dos botões. Meça a latência e a perda antes de escolher frequências de transmissão ou prazos de expiração.
