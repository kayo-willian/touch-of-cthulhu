[English](../pairing.md) | **Português brasileiro**

# Requisitos de pareamento

Status: modo PIN experimental incorporado ao main em 15/12/2026. O mantenedor validou o PIN correto, jogabilidade normal e comportamento de desconexão no Galaxy A34/Fedora. O teste de hardware negativo permanece pendente. Requisitos originais abaixo, seguidos do design implementado.

## Experiência do usuário

O mantenedor deseja parar de digitar manualmente um token hexadecimal temporário de 32 caracteres sempre que o controlador se conectar. Priorize um PIN numérico de seis dígitos mostrado pelo receptor Linux, incluindo zeros à esquerda, inserido na tela de conexão do Android. Mantenha inicialmente a seleção explícita de IPv4. Códigos QR, descoberta, dispositivos lembrados e reconexão automática podem ocorrer; não os torne pré-requisitos para o pareamento com PIN.

O aplicativo deve distinguir entre conectado, emparelhado, rejeitado, expirado e desconectado. Nunca exiba o pareamento bem-sucedido até que o par tenha realmente se autenticado. Em caso de falha ou desconexão, limpe a entrada pendente e exija novos toques.

## Segurança e compatibilidade

Um PIN de seis dígitos tem apenas um milhão de possibilidades. Não preencha, hash ou use-o diretamente como o token de jogo atual de 16 bytes. Não transmita em texto claro nem use apenas um MAC derivado de PIN como protocolo de autenticação; as transcrições capturadas podem permitir adivinhações offline. Avalie a troca de chaves autenticada por senha (PAKE) estabelecida, como [SPAKE2 (RFC 9382)](https://www.rfc-editor.org/rfc/rfc9382.html) e [SPAKE2+ (RFC 9383)](https://www.rfc-editor.org/rfc/rfc9383.html). Estes são candidatos, não uma dependência selecionada ou implementada. Revise as bibliotecas Go e Android interoperáveis do main, licenças, vetores de teste e custo de integração antes de escolher. Não implemente primitivas criptográficas do zero.

Gere PINs uniformemente com um gerador aleatório criptograficamente seguro. Política inicial proposta: janela de pareamento explícita de 120 segundos, no máximo cinco tentativas falhadas globalmente por janela, estado de handshake limitado, limitação de taxa, código de uso único bem-sucedido, reabertura local explícita com um novo código. Garanta que o tráfego malformado e as novas tentativas não possam ignorar os limites. Exija confirmação de chave, chaves de sessão fortes derivadas de forma independente, pacotes de jogo autenticados e proteção de repetição antes de chamar o novo transporte de seguro. Não envie um segredo recém-derivado no campo de token de texto claro herdado e afirme que isso protege a jogabilidade. Vincule a autenticação à sessão e ao peer; lidar com reconexão, reinicialização e perda com segurança.

O atual protótipo UDP de 30 bytes na porta 45678 usa um token de texto claro e não é autenticação de produção. Mantenha-o como uma linha de base experimental distinta com isolamento eficaz de pares e aceitação explícita durante a migração. Nenhum substituto inseguro automático. Mantenha o gesto validado e a lógica evdev independentes do pareamento. Especifique os requisitos de enquadramento de mensagens, compatibilidade, negociação e firewall antes de alterar a conexão. Os códigos QR não devem expor credenciais reutilizáveis em registros ou documentos públicos.

## Critérios de aceitação

- PIN válido, zeros à esquerda, PIN errado, expiração, esgotamento de tentativas e geração de novo código.
- Vetores de teste interoperáveis independentes; rejeitar mensagens malformadas, duplicadas, reproduzidas, não autenticadas e de versões mistas.
- Sem segredos em logs, capturas, commits ou exemplos públicos. Nenhuma entrada antes da autenticação confirmada.
- Preservar a neutralização e a capacidade de resposta em caso de cancelamento, desconexão, tempo limite e desligamento.
- Teste usando saída falsa e loopback antes de testar o hardware autorizado. Registrar resultados reais; distinguir o sucesso do pareamento do sucesso do jogo.

## Próxima decisão

Avalie uma implementação PAKE interoperável e mantida para confiança inicial somente com PIN. O candidato abaixo usa confiança pré-provisionada com TLS e HMAC padrão, sem nova dependência. Mantenha a linha de base da Fase 2 até que o candidato passe no teste de regressão.

## Candidato experimental implementado: TLS + PIN fixado

Fonte testada: `eeed01a`, mesclado em main via [PR #1](https://github.com/kayo-willian/touch-of-cthulhu/pull/1) em `a93bd0c`. Este candidato usa APIs TLS/criptografia padrão Go e Android, sem dependências de produção adicionais. **Não** é um PAKE baseado apenas no PIN: a impressão digital do certificado do computador deve ser autenticada por um canal independente uma vez e depois lembrada pelo aplicativo. Isto foi escolhido para evitar uma implementação criptográfica não revisada ou uma nova integração da biblioteca PAKE. A confiança inicial somente com PIN, o provisionamento de QR e a descoberta automática continuam sendo trabalhos futuros.

### Protocolo

#### Compatibilidade da Fase 3.2

Use as compilações correspondentes da Fase 3.2. Para o layout móvel padrão, opte por um segundo teclado de entrada restrito com `-mobile` no receptor Go. Mantenha o Terraria focado e feche o bate-papo antes de tocar no pad. Os eventos do teclado vão para o aplicativo em foco. Para o layout clássico, omita `-mobile`. O experimento herdado de texto claro explícito não pode ativar o teclado e mantém seus controles originais.

A solicitação TLS estendida começa com `TCP2` em vez de `TCP1`. Ambos os pares devem escolher o mesmo modo. Uma incompatibilidade rejeita a solicitação antes da entrega da chave. Os receptores mais antigos rejeitam o novo prefixo como um PIN inválido. Não há nova tentativa automática com outro formato. Os seis dígitos, autenticação TLS, chave de uso único, limites de tentativa, neutro inicial, sequência crescente, ACK autenticado e watchdogs permanecem inalterados.

A entrada estendida usa `TOC2` e 55 bytes. A sequência e os eixos mantêm seus deslocamentos. A máscara big endian no deslocamento 20 usa todos os 16 bits. Um byte no deslocamento 22 representa o botão da barra de atalhos mantido (0 liberado, 1 a 10 pressionado). Valores acima de 10 são inválidos. Os 32 bytes finais contêm HMAC-SHA256 nos bytes 0 a 22 inclusive. Uma mudança de slot é uma transição digital. Registros de estado repetidos de um botão pressionado não geram novos pressionamentos. Um toque cujo pacote se perdeu ainda pode deixar de ser registrado. Nunca deduza o slot selecionado do jogo a partir dessas amostras.

| Bit | Ação | Saída Linux para o perfil testado |
| ---: | --- | --- |
| 0–2 | Pular, usar, inventário | LT, RT, Y |
| 3–5 | Montaria, interação/ação secundária, fixar alvo | A, B, X |
| 6–7 | Smart Cursor, Smart Select | Clique do analógico esquerdo, clique do analógico direito |
| 8–9 | Mapa completo, estilo minimapa | Start, Back |
| 10–13 | Grapple, cura rápida, mana rápida, buff rápido | Teclas E, H, J, B |
| 14–15 | Aumentar e diminuir o zoom | teclas de igual e menos |

Aim Only é local para Android. Uso independente e uso automático do stick compartilham o bit 1. Somente as teclas listadas e os dígitos da linha superior estão disponíveis. O cliente não pode fornecer códigos de tecla arbitrários. Estas são tags de pacotes experimentais, não versões oficiais do TOCP.

#### Fase 3.1 e modo PIN clássico

- TCP 45678: TLS 1.3 com a impressão digital SHA-256 exata do certificado do receptor verificada antes de enviar o PIN. O aplicativo verifica as datas de validade do certificado e nunca aceita automaticamente um certificado não confiável. O PIN é aleatório, seis dígitos decimais ASCII, de uso único, válido por no máximo 120 segundos. Cada conexão TCP aceita consome uma das cinco tentativas totais, incluindo handshakes TLS com falha. Uma conexão por vez, com um prazo de E/S de cinco segundos limitado pela expiração da janela. O pareamento bem-sucedido fecha o ouvinte TCP. Reinicie o receptor para abrir outra janela.
- Dentro do TLS: o cliente envia quatro bytes ASCII `TCP1` seguidos por seis dígitos PIN ASCII. O servidor responde com um byte (0 rejeitado, 1 aceito); o sucesso é seguido por uma nova chave de sessão aleatória de 32 bytes. Nenhuma chave ou PIN é enviado na carga UDP. Não há substituto legado automático.
- UDP 45678: datagramas de entrada autenticados de 54 bytes, ordem de bytes da rede. Este é um formato experimental, não uma especificação TOCP congelada.

| Deslocamento | Bytes | Campo |
| --- | ---: | --- |
| 0 | 4 | TOC1 ASCII |
| 4 | 8 | Sequência sem sinal crescente diferente de zero (o Android usa Long com sinal positivo) |
| 12 | 8 | LX, LY, RX, RY, quatro valores assinados de 16 bits |
| 20 | 2 | Máscara de botão; bits existentes 0, 1, 2 apenas |
| 22 | 32 | HMAC-SHA256 nos bytes 0 a 21, usando a chave de sessão aleatória |

O receptor rejeita chaves incorretas, dados alterados, máscaras inválidas, comprimentos incorretos, sequências não crescentes e tráfego de outro IP. O primeiro datagrama aceito deve ser neutro e fixa a porta UDP de origem. Após aceitar um datagrama, o receptor responde a esse par com um ACK autenticado de 44 bytes: ASCII `TOCA`, a sequência uint64 confirmada e HMAC-SHA256 sobre esses 12 bytes usando a chave de sessão. Pacotes inválidos não recebem ACK. O emissor Android valida o ACK em uma thread de leitura e aceita apenas sequências não nulas e estritamente crescentes; ACKs repetidos ou antigos não renovam a atividade da sessão. Após cerca de dois segundos sem ACK válido, retorna à configuração com uma mensagem de desconexão. O watchdog nominal de neutralização de 150 ms permanece. Cinco segundos sem o primeiro datagrama autenticado, ou sem o primeiro ACK no Android, encerram a sessão inicial; após a autenticação, dois segundos sem tráfego aceito encerram a sessão. Ao parar, a thread de trabalho mantém o socket UDP aberto pelo tempo necessário para tentar enviar os estados neutros finais; o watchdog do receptor continua como mecanismo de segurança. Pausar a Activity interrompe o emissor e retorna à configuração. O buffer de entrada, o mapeamento uinput e o layout antigo permanecem inalterados. O UDP autenticado não é criptografado. A ordem das sequências não garante a atualidade de um datagrama atrasado que ainda não havia sido recebido. Um ACK confirma autenticação e recebimento por UDP, não a saída do gamepad nem o comportamento no jogo. Um par mal-intencionado pode esgotar a janela curta de pareamento; por isso, o isolamento efetivo continua necessário. Não exponha o receptor à internet.

### Construa e prepare (não é necessária interação com dispositivos para compilação)

Da raiz do repositório:

```sh
mkdir -p build
(cd receiver && go test -count=1 receiver.go pairing.go receiver_test.go pairing_test.go)
(cd receiver && go vet receiver.go pairing.go receiver_test.go pairing_test.go)
go build -o build/toc-receiver receiver/receiver.go receiver/pairing.go
(cd android && ~/.local/opt/gradle-9.3.1/bin/gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug)
```

Criação única da identidade do receptor, fora do repositório. Não substitua uma identidade existente, a menos que a gire deliberadamente.

```sh
(
  umask 077
  identity="$HOME/.config/touch-of-cthulhu"
  mkdir -p "$identity"
  if [ ! -e "$identity/receiver.pem" ] && [ ! -e "$identity/receiver-key.pem" ]; then
    openssl req -x509 -newkey ec -pkeyopt ec_paramgen_curve:prime256v1 \
      -nodes -days 365 -subj '/CN=Touch-of-Cthulhu' \
      -keyout "$identity/receiver-key.pem" -out "$identity/receiver.pem"
  else
    echo "Existing identity retained; verify both files exist."
  fi
)
```

Calcule a impressão digital localmente (resumo do certificado público, não um segredo de sessão reutilizável):

```sh
openssl x509 -in "$HOME/.config/touch-of-cthulhu/receiver.pem" -outform DER | sha256sum | cut -d' ' -f1
```

Copie essa impressão digital exata para **Advanced settings** no aplicativo uma vez ou provisione-o por meio de uma conexão ADB já autorizada após instalar o APK de depuração. O método ADB evita digitar os 64 caracteres no telefone:

```sh
adb shell run-as io.github.kayowillian.touchofcthulhu mkdir -p files
openssl x509 -in "$HOME/.config/touch-of-cthulhu/receiver.pem" -outform DER |
  sha256sum | cut -d' ' -f1 |
  adb shell -T "run-as io.github.kayowillian.touchofcthulhu sh -c 'cat > files/receiver.sha256'"
```

Para o layout padrão da Fase 3.2, adicione `-mobile` ao comando abaixo. O comando mostrado seleciona o formato PIN clássico. Inicie o receptor somente após autorização e verificação de que tanto o TCP quanto o UDP 45678 estão efetivamente restritos ao telefone pretendido. Substitua o espaço reservado de exemplo pelo endereço IPv4 local atual.

```sh
build/toc-receiver -listen LOCAL_IPV4 \
  -cert "$HOME/.config/touch-of-cthulhu/receiver.pem" \
  -key "$HOME/.config/touch-of-cthulhu/receiver-key.pem"
```

Mantenha a configuração em retrato. Escolha **Enable touchpad (-mouse)** para o receptor do mouse ou **Advanced settings** → **Use classic control layout** para o receptor em modo PIN sem flags. Com ambas as opções desativadas, use `-mobile`. O modo de token legado também está sob **Advanced settings** e envia um token de texto claro.

Digite o endereço Linux PC IPv4 e o PIN de seis dígitos. Após o primeiro reconhecimento UDP autenticado, os controles abrem em paisagem. Voltar ou desconexão retorna ao retrato. A impressão digital salva é reutilizada após o pareamento TLS bem-sucedido; o PIN e a chave de sessão não são persistidos. A identidade válida mais recente é preferida: uma impressão digital provisionada no `files/receiver.sha256` é comparada com a impressão digital salva usando o horário de modificação do arquivo e o horário em que o valor salvo foi validado após o pareamento. Isso permite que a rotação de certificados via ADB funcione sem remover a edição manual, e um arquivo mais antigo não pode substituir uma identidade validada posteriormente. A regra depende dos carimbos de data/hora do arquivo e do sistema: um arquivo reprovisionado que preserva um horário de modificação antigo ainda pode perder precedência. Android 10 (API 29) ou mais recente é necessário para TLS 1.3; versões mais antigas e provedores TLS 1.3 indisponíveis mostram uma mensagem clara. A rejeição do PIN, um certificado/impressão digital não confiável e um receptor inacessível são mostrados como erros distintos sem expor o PIN ou a chave de sessão. O modo de regressão legado deve ser selecionado explicitamente em ambas as extremidades: `-legacy-token` no receptor e a opção de modo legado no Android.

### Verificação em 2026-12-15

As alegações de teste de loopback Go/Kotlin e TLS isoladas anteriormente atribuídas ao ChatGPT não possuem registros de execução verificados e são retiradas como evidência de validação. Os resultados locais do OpenCode abaixo e as observações de hardware do mantenedor são a evidência deste candidato.

### Verificação de compilação local (OpenCode, 2026-12-15)

Executado por OpenCode em `feature/pin-pairing` em `ee2ae67` mais alterações não confirmadas, sem commits ou pushes: Go 1.27.5 passou no gofmt, vet, 12 testes e no detector de condições de corrida; o receptor construído. Gradle 9.3.1 offline executou `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug` com sucesso: 13 `InputBufferTest` e 6 `PinPairingTest` sem falhas, lint com 10 avisos e 0 erros e um APK de depuração assinado (SHA-256 `aa3d39d8b387855fc5cb6871f7c7af6ce4f4bfb061502aa83f3c01076b49e0b0`). O TLS fixado, o HMAC por sessão, a neutralização, o layout existente e o modo legado explícito foram preservados. Limitações conhecidas: um arquivo de certificado reprovisionado que preserva um horário de modificação antigo pode perder precedência; o ACK confirma o recebimento, não a jogabilidade; e esta execução automatizada não incluiu validação de dispositivo ou firewall.

### Validação e integração de hardware

O mantenedor testou posteriormente o PIN correto, conexão autenticada, controles Terraria comuns, Android Home/desconexão em segundo plano e desligamento do receptor via Ctrl+C no Galaxy A34. Todos foram relatados funcionais. Veja [validação de hardware](validation.md#experimento-04-pareamento-de-pin-2026-12-15). O código-fonte testado foi registrado em commit como `eeed01a` e integrada em `a93bd0c`; nenhum teste de hardware adicional foi realizado durante a integração. Testes de autenticação negativa, medição precisa de neutralização e jogabilidade mais longa permanecem pendentes.

## Extensão do mouse Fase 3.3

O pareamento explícito do mouse com PIN usa TCP3 em vez de TCP2 com a mesma troca TLS fixada. Selecione `-mouse` no receptor. O `-mobile` simples permanece TCP2. Clássico e legado não podem ativar o mouse. Sem negociação automática de um modo anterior. O ACK autenticado existente permanece inalterado.

```text
offset   0      4       12         20       22    23     27     31       32
         TOC3 | seq64 | LX LY RX RY | mask16 | slot | sumX32 sumY32 | mouse8 | HMAC-SHA256
```

64 bytes, big endian. Autentique todos os primeiros 32 bytes. As somas começam em zero e acumulam o deslocamento relativo com sinal, módulo 2^32, durante a sessão. Calcule apenas a diferença entre registros de estado aceitos sucessivamente. Isto recupera perdas intermediárias sem multiplicar o movimento em registros de estado repetidos. Os bits menos significativos 0 e 1 indicam, respectivamente, os botões esquerdo e direito mantidos pressionados. Outros bits reservados para zero. Não combine botões do mouse pressionados com campos de combate. A roda de rolagem não é suportada nesta revisão.

Uma sessão começa com um registro de estado zero. O receptor vincula o par PIN e a porta de origem UDP, verifica números de sequência estritamente crescentes e rejeita saltos acima d4096 contagens por eixo. Um registro de estado de combate avança a linha de base sem emitir movimento. Após 150 ms de silêncio, todas as saídas são liberadas e o TCP3 requer um registro de estado neutro para redefinir a referência. Solte todos os controles antes de retomar. Uma sessão estabelecida expira após dois segundos sem pacotes aceitos. O novo pareamento substitui a chave e os contadores.

O remetente Android preserva a posição cumulativa do último registro de estado transmitido no cancelamento. O movimento pendente é descartado. Cada mudança de botão do mouse carrega sua própria posição. Repita esse registro de estado com novos números de sequência até que um ACK autenticado cubra sua primeira sequência. O receptor aplica apenas a diferença na posição e no estado do botão, com movimento antes dos botões em um relatório do mouse. ACK indica apenas processamento do receptor. O limite existente de 32 transições, a idade da fila de 100 ms e o prazo de pulsação da UI de 150 ms têm prioridade sobre a entrega. Um prazo perdido cancela entradas pendentes. Perdas repetidas podem, portanto, cancelar cliques. Veja o [vetor sintético compartilhado](../../receiver/testdata/mouse-state.hex) com a tecla e sequência do vetor móvel, zero campos de combate, totais -17 e 42 e ambos os botões pressionados.

## Auxiliar de sessão local da Fase 3.3

Depois de provisionar a identidade do receptor fixado e verificar o acesso de entrada do usuário normal, execute a partir da raiz do repositório:

```sh
./install.sh
./start.sh
```

Insira a LAN IPv4 privada do telefone e inspecione a interface selecionada e o endereço do PC. O helper aceita `yes`, `YES` ou caixa mista sim; todas as outras respostas são canceladas. Ele instala um protetor de entrada nftables IPv4 temporário para TCP/UDP 45678 no IP do receptor escolhido, permite o telefone/interface especificado, descarta outro tráfego correspondente e tenta a limpeza na saída. As quedas de firewall existentes ainda se aplicam. Verifique as regras e a conectividade em uma rede confiável. Nunca execute o receptor como root ou o exponha à internet. Pare com Ctrl+C e verifique se a tabela temporária desapareceu. Uma falha forçada de eliminação ou limpeza pode exigir a remoção dessa tabela específica.

Habilitar **Enable touchpad (-mouse)** na tela de pareamento do Android e insira o novo PIN. A chave MOUSE/FIGHT do telefone altera apenas seu modo de entrada local. Nenhum estado do jogo está sincronizado.

## Segurança operacional e limitações

Não há versão estável ou período de suporte de segurança garantido. Teste apenas sistemas e dispositivos de propriedade ou autorizados para teste.

- O modo PIN experimental usa TLS 1.3 fixado e autenticação HMAC-SHA256 por sessão. A confiança inicial do certificado deve ser estabelecida por um canal independente.
- A entrada UDP é autenticada, não criptografada. A ordenação de sequência não garante a atualização de um datagrama atrasado invisível.
- O modo legado explícito usa um token de texto claro. Não há downgrade automático.
- Restrinja TCP e UDP 45678 efetivamente ao peer pretendido em uma rede local confiável. Nunca exponha o receptor à Internet.
- Use acesso de entrada com privilégio mínimo. Não torne os nós do dispositivo graváveis mundialmente.
- A validação de hardware é limitada; autenticação negativa e testes de confiabilidade estendidos estão pendentes.
