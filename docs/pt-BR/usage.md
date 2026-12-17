[English](../usage.md) | **Português brasileiro**

# Guia de uso

O Touch of Cthulhu é um periférico com tela sensível ao toque. Não é uma versão do jogo para celular nem um cliente de transmissão de vídeo. Mantenha Terraria visível no PC. O celular envia comandos pela rede local.

## Requisitos

- Android 10 ou posterior (API 29) para pareamento por PIN com TLS 1.3, em um celular que permita usar a tela na horizontal. O APK pode ser instalado a partir do Android 8.0 (API 26), mas o modo PIN não funciona abaixo do Android 10.
- GNU/Linux x86-64, Bash, OpenSSL, iproute2, nftables, sudo e coreutils.
- Permissão de escrita em /dev/uinput para o usuário comum. Use o mecanismo de permissões da sua distribuição e conceda apenas o acesso necessário. Não execute o receptor como root nem dê permissão de escrita a todos os usuários.
- Ambos os dispositivos em uma rede IPv4 local confiável, com isolamento efetivo entre pares. A conexão por Wi-Fi foi testada. A rede via USB ainda não foi validada.
- Uma cópia local de Terraria para PC. O Steam Input e os mapeamentos dentro do jogo podem afetar o comportamento.

Os testes foram realizados com o Galaxy A34 e o Fedora. Outros aparelhos e distribuições ainda não passaram por validação abrangente.

## Instalar

Baixe o APK, o pacote para Linux e o arquivo de somas de verificação da [v0.0.1](https://github.com/kayo-willian/touch-of-cthulhu/releases/tag/v0.0.1) no mesmo diretório.

```bash
sha256sum -c SHA256SUMS
tar -xzf toc-linux-amd64.tar.gz
cd toc-linux-amd64
./install.sh
```

Antes de prosseguir, confira se os dois arquivos passaram na verificação de integridade. Se ainda não houver uma identidade TLS local para o receptor, o instalador cria uma. Ele exibe a impressão digital SHA-256 do certificado e instala o comando `toc` em ~/.local/bin. Adicione esse diretório ao PATH se necessário. Consulte as [instruções do receptor](receiver/README.md) para compilar a partir do código-fonte ou gerenciar o certificado.

Instale toc-android.apk no Android. Se necessário, autorize o instalador a instalar esse APK. A versão distribuída foi assinada com uma chave diferente da usada nas compilações de depuração anteriores. O Android não consegue atualizá-las diretamente. Guarde o ZIP das texturas e as configurações de que precisar antes de desinstalar a versão de depuração, pois a desinstalação pode apagar os dados do aplicativo.

## Conectar

1. Abra o ToC com o celular na vertical. Em **Advanced settings**, informe a impressão digital do certificado exibida pelo instalador. Confira o valor diretamente no PC confiável. Uma mensagem recebida pela rede sem verificação não serve de referência.
2. Marque **Enable touchpad (-mouse)**. O inicializador instalado usa esse modo do receptor.
3. No Linux, execute `toc`. Informe o IPv4 privado do celular na LAN. Confira a interface de rede e o IPv4 do PC exibidos pelo inicializador. Confirme somente se estiverem corretos. O utilitário restringe temporariamente a porta 45678 em TCP e UDP àquele celular. As restrições de firewall existentes continuam válidas.
4. No Android, informe o IPv4 do PC e o PIN de seis dígitos recém-gerado. Faça o pareamento do controle. Após o pareamento bem-sucedido, a tela muda para a horizontal.
5. Coloque Terraria em foco. Ao terminar, desconecte pelo aplicativo e encerre o receptor com Ctrl+C. Confira se a tabela temporária do firewall foi removida. Veja [pareamento e segurança operacional](pairing.md).

Não encaminhe as portas do receptor para a internet. O PIN é temporário. A impressão digital do certificado permite verificar a identidade do receptor. O teclado e o mouse virtuais funcionam no sistema inteiro. Por isso, cliques e teclas podem alcançar outros aplicativos.

## Combate e mouse

| Controle | Objetivo |
| --- | --- |
| MOVE | Move o personagem. Comece o gesto sobre as setas para manter o salto pressionado enquanto muda de direção |
| AIM | Mira e usa o item equipado. Para apenas mirar, alterne para Aim Only |
| USE / JUMP | Controles independentes de uso de item e salto |
| BAG | Solicita ao jogo que abra ou feche o inventário |
| Slots 1–10 | Atalhos de teclado para seleção direta na barra de itens |
| Botões auxiliares | Cura, mana e efeitos rápidos, gancho, interação, montaria, cursor, mapa e zoom, conforme os mapeamentos do jogo |
| MOUSE / FIGHT | Alterna entre navegação e combate no celular, independentemente do inventário |

No modo mouse, deslize o dedo no touchpad para mover o ponteiro do PC. Toque em LEFT ou RIGHT para clicar. Para arrastar, mantenha LEFT pressionado e deslize com outro dedo. Volte ao combate com FIGHT. Abra o inventário, os baús ou os painéis de criação no próprio Terraria. O ToC não tem acesso ao conteúdo dos itens, aos alvos selecionados nem ao estado real do painel. As ações detalhadas de inventário e o combate prolongado ainda precisam de testes completos de regressão.

## Personalize o layout

Toque na engrenagem e escolha **Customize layout**. Selecione e arraste cada controle. Use os botões de menos e mais para ajustar o tamanho de 65% a 160%, dentro do espaço disponível. Separe as áreas de toque sobrepostas antes de salvar. **Save** salva as alterações, **Cancel** descarta o rascunho e **Reset layout** restaura os padrões do painel atual quando você salva. Os modos combate e mouse têm disposições independentes.

Abrir o menu ou o editor libera todos os controles pressionados. A conexão permanece aberta e o jogo continua rodando. Para voltar a enviar comandos, é preciso tocar novamente na tela. Disconnect encerra a sessão.

## Texturas locais dos controles

O APK oficial tem uma única distribuição, com arte própria para os controles. **O app aceita as texturas originais de Terraria por importação local. Elas não acompanham o APK nem são oferecidas para download.** Use somente arquivos que você tem direito de usar. O repositório não fornece pacote de extração ou redistribuição.

Prepare um ZIP com exatamente os 23 arquivos PNG mapeados na raiz do arquivo compactado. Respeite os nomes, inclusive maiúsculas e minúsculas, e as dimensões abaixo:

| Dimensões | Arquivos |
| --- | --- |
| 52 × 52 | aim.png, aim_only.png, aim_use.png, buff.png, cursor.png, grapple.png, heal.png, interact.png, jump.png, lock_on.png, mana.png, minimap.png, mount.png, move.png, select_tool.png, stick_base.png, use_item.png, world_map.png, zoom_in.png, zoom_out.png |
| 32 × 32 | bag.png |
| 28 × 28 | flight.png |
| 520 × 52 | slots.png |

Use os [recursos dos controles incluídos no app](../../android/app/src/main/res/drawable-nodpi/) como referência para os nomes dos arquivos. Exclua toc_logo.png. O ZIP inteiro deve ter no máximo 512 KiB. Cada PNG descompactado pode ter até 64 KiB. Não inclua pasta externa nem arquivos extras.

Antes do pareamento, abra **Advanced settings → Import control textures (.zip)** e selecione o ZIP. O aplicativo valida o conjunto inteiro antes de substituir a cópia local. Use **Use imported textures** para alternar entre a arte importada e a incluída no app. A seleção persiste após reiniciar o aplicativo. Guarde o ZIP separadamente. A desinstalação pode remover as texturas importadas e as preferências de layout.

## Solução de problemas

| Sintoma | Verifique |
| --- | --- |
| Comando toc não encontrado | Confira se ~/.local/bin está no PATH. Se necessário, após provisionar a identidade, execute ./start.sh no diretório do código-fonte ou do pacote extraído |
| uinput indisponível | Verifique a permissão de escrita do usuário comum e a disponibilidade do dispositivo no kernel |
| O pareamento continua na vertical | Confira o endereço do PC, a impressão digital do receptor, a validade do PIN, o modo nas duas pontas, o firewall local e o isolamento da rede |
| Os controles agem de forma inesperada | Confira se Terraria está em foco, o Steam Input e os mapeamentos das teclas. O celular não lê o estado do jogo |
| O ponteiro sai da janela de Terraria | Comportamento esperado de um mouse do sistema. Desconecte antes de trocar de janela |
| ZIP rejeitado | Confira os nomes exatos, as dimensões dos PNGs, a estrutura da raiz do ZIP e os limites de tamanho |
| O APK de distribuição não atualiza a versão de depuração | As assinaturas são diferentes. Guarde seus arquivos locais antes de remover a instalação antiga |

Para os modos avançados, os detalhes do formato de transmissão e o utilitário de sessão, veja [pareamento](pairing.md) e [TOCP](tocp.md). Consulte a [validação](validation.md#validação-da-versão-v001) para conhecer o escopo testado e as verificações pendentes.
