[English](../tocp.md) | **Português brasileiro**

# Protocolo Touch of Cthulhu (TOCP)

O TOCP é o protocolo experimental de camada de aplicação do projeto. Ele transmite comandos do Android para o GNU/Linux por UDP/IP, separando a interpretação dos toques no celular da geração de eventos de entrada virtuais no PC. O protocolo ainda não foi padronizado nem está pronto para uso em produção.

## Por que um protocolo dedicado?

O projeto nasceu de um problema prático: no celular, quem joga Terraria consegue se mover, mirar e atacar com os dois polegares. No PC, o jogo espera eventos de teclado, mouse ou gamepad. O celular precisa transmitir **a ação que o jogador quer executar**, sem enviar quadros de vídeo nem dados da memória do jogo. Cabe ao receptor converter essa ação em eventos de dispositivos virtuais do Linux, sem exigir um mod para Terraria.

Foi criado um protocolo compacto na camada de aplicação para representar esse modelo de entrada em uma rede local:

| Requisito | Solução no TOCP |
| --- | --- |
| Resposta rápida dos analógicos | Cada registro enviado por UDP informa as posições mais recentes dos analógicos, dispensando a retransmissão em ordem de todas as amostras anteriores |
| Toques rápidos e ações mantidas | Máscaras de bits, filas de transições de tamanho limitado e confirmações autenticadas preservam as transições úteis dentro dos limites de tempo |
| Navegação por mouse | O deslocamento relativo acumulado permite recuperar movimento intermediário em registros aceitos posteriormente. Cada registro indica quais botões continuam pressionados |
| Confiança na sessão | A comunicação é autenticada por meio da impressão digital do certificado provisionada separadamente, da troca do PIN em uma conexão TLS com impressão digital do certificado previamente fixada e de chaves HMAC por sessão |
| Segurança dos comandos | A verificação de sequência, a neutralização, os limites das filas e a expiração reduzem o risco de executar comandos antigos ou deixar controles presos |

O pareamento continua usando a entrega confiável do TCP. Para o fluxo contínuo de comandos, escolheu-se UDP porque a posição atual de um analógico costuma ser mais útil que uma posição antiga entregue com atraso. O UDP, por si só, não garante baixa latência, entrega nem segurança. O TOCP acrescenta apenas o comportamento de aplicação necessário ao controle. Ele funciona sobre a pilha TCP/IP existente, sem substituir UDP, TCP ou IP.

Essa escolha de engenharia atende a este projeto. Ela não implica que todo controle precise de um novo protocolo de uso geral. Sistemas de streaming e protocolos existentes de entrada remota poderiam funcionar com outras vantagens e limitações. Os experimentos e a evolução dos requisitos do controle levaram ao formato de transmissão atual, de escopo restrito.

## Transporte e sessão

```mermaid
flowchart LR
    A[Android / Kotlin] <-->|TCP: pinned TLS 1.3 and PIN pairing| B[GNU/Linux / Go]
    A -->|UDP: authenticated input snapshots| B
    B -->|UDP: authenticated ACKs| A
    B --> C[uinput]
    C --> D[Terraria]
```

- Os modos atuais de pareamento usam um PIN de seis dígitos, a impressão digital do certificado do receptor provisionada previamente e chaves HMAC-SHA256 por sessão. O PIN não é a chave da sessão.
- Os comandos e as confirmações por UDP são autenticados e **trafegam sem criptografia**. A verificação de sequência rejeita pacotes antigos. As filas limitadas, a expiração da sessão e os temporizadores de supervisão limitam a persistência de comandos antigos ou mantidos pressionados.
- O receptor escuta em um endereço IPv4 selecionado explicitamente. As sessões experimentais usam a porta 45678 em TCP e UDP. Restrinja o acesso ao celular autorizado em uma LAN confiável. Nunca exponha o receptor à internet.
- Um ACK confirma o processamento pelo receptor. Ele não comprova uma ação no jogo nem mede a latência entre o toque e a exibição na tela.

## Formatos implementados

| Identificador do pareamento | Identificador de entrada | Tamanho da entrada UDP | Modo do receptor | Saída |
| --- | --- | ---: | --- | --- |
| TCP1 | TOC1 | 54 bytes | PIN clássico | Gamepad |
| TCP2 | TOC2 | 55 bytes | `-mobile` | Gamepad + teclado restrito |
| TCP3 | TOC3 | 64 bytes | `-mouse` | Gamepad + teclado restrito + mouse |

Os três modos com PIN usam confirmações autenticadas de 44 bytes. Selecione o mesmo modo nas duas pontas. Não há retorno automático a um modo anterior. Os protótipos de 23 e 30 bytes com token em texto claro são experimentos históricos, sem status de versão oficial do protocolo.

### TOC3: extensão do mouse

O registro experimental de estado mais recente já implementado contém os eixos analógicos, uma máscara de ações digitais, o slot da barra de atalhos, o deslocamento relativo acumulado em X e Y com sinal e os botões do mouse. As posições acumuladas permitem recuperar movimentos intermediários perdidos sem repetir movimentos já executados. As transições dos botões do mouse são retransmitidas até serem cobertas por uma confirmação autenticada, respeitando os limites de tamanho da fila e de idade dos eventos. Em caso de cancelamento ou expiração, a prioridade é neutralizar a entrada.

```text
Offset  0      4       12          20       22    23      27      31      32
        TOC3 | seq64 | LX LY RX RY | mask16 | slot | sumX32 | sumY32 | mouse8 | HMAC-SHA256
```

São 64 bytes em ordem big-endian. O HMAC cobre os primeiros 32 bytes. Veja a [semântica detalhada do TOC3](pairing.md#extensão-do-mouse-fase-33) para o tratamento de estado, limites, confirmações, temporização e recuperação.

## Implementação e evidências

- [Cliente Android Kotlin](../../android/)
- [Receptor Go](../../receiver/) e [experimento de controlador histórico](experiments/04-manual-controller/README.md)
- [Pareamento de PIN, confiança, formatos exatos e configuração](pairing.md)
- [Vetores de entrada sintéticos compartilhados](../../receiver/testdata/)
- [Experimento UDP histórico (protótipo de 23 bytes)](protocol-poc.md)
- [Validação de hardware e testes restantes](validation.md)

Uma especificação normativa, diagnósticos independentes em Rust, testes de conformidade mais abrangentes, medições reproduzíveis de latência e perda e um dissector para Wireshark são ideias adiadas. Ainda não são recursos disponíveis nem trabalho agendado. A versão inicial continua experimental. As observações anteriores de RTT e suas limitações estão registradas no [escopo](scope.md) e na [validação](validation.md).
