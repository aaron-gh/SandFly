## Relógios e TVs {#devices}

O SandFly funciona em relógios Wear OS e em Android TV e Google TV. Este capítulo descreve em que o SandFly é diferente neles em relação aos telefones. Todo o resto deste guia também vale para eles, exceto os recursos que precisam de uma tela sensível ao toque, de um telefone ou de hardware que o dispositivo não tem.

### Relógios Wear OS {#devices-watch}

Os relógios têm uma compilação própria do SandFly, `sandfly-wear.apk`. Ela tem as mesmas configurações dos telefones, exceto as configurações de recursos que os relógios não aceitam.

#### Instalar o SandFly em um relógio {#devices-watch-install}

Você instala `sandfly-wear.apk` a partir de um computador com o adb.

1. Baixe `sandfly-wear.apk` da [versão mais recente](https://github.com/aaron-gh/SandFly/releases/latest) para o computador.
2. No relógio, ative as opções do desenvolvedor e depois ative **Depuração ADB** e a depuração sem fio. Os passos dependem do relógio. Na maioria dos relógios, toque sete vezes no número da compilação nas configurações de **Sobre** para mostrar as opções do desenvolvedor.
3. No computador, conecte-se ao relógio com `adb connect` e o endereço que a configuração de depuração sem fio do relógio mostra. Alguns relógios precisam antes ser pareados com `adb pair`.
4. Execute:

   ```
   adb install sandfly-wear.apk
   ```

5. No relógio, ative o SandFly nas configurações de acessibilidade.

Para abrir as configurações do SandFly em um relógio, abra **SandFly** na lista de apps do relógio. Na primeira vez que o SandFly é ativado, ele abre o tutorial do relógio.

#### Gestos nos relógios {#devices-watch-gestures}

As telas dos relógios acompanham no máximo dois dedos, então os gestos com três ou quatro dedos não estão disponíveis. Os deslizes com dois dedos vão para o app, onde rolam a tela.

Os relógios usam os gestos padrão dos telefones, exceto:

| Gesto | Comando nos relógios |
| --- | --- |
| Tocar duas vezes com dois dedos e pressionar | Abrir o menu do SandFly |
| Tocar três vezes com dois dedos e manter a tela pressionada | Ativar ou desativar a fala |
| Deslizar para a esquerda e para cima | Repetir última frase falada |
| Deslizar para a direita e para cima | Aumentar volume |
| Deslizar para a direita e para baixo | Diminuir volume |
| Deslizar para a esquerda e para baixo | Não atribuído |

Para os gestos padrão dos telefones, veja [](#appendix-gestures). Para alterar um gesto, vá para **Gestos**. Veja [](#gestures).

#### Configurações e recursos nos relógios {#devices-watch-settings}

Nos relógios:

- Os controles de leitura incluem **Rolar** e **Volume de acessibilidade** por padrão. Veja [](#reading).
- O menu do SandFly rola, para que todos os itens possam ser alcançados. **Descrever a tela** não está no menu por padrão. O item que desativa o SandFly se chama **Desativar**. Veja [](#commands).
- **Novos recursos no SandFly** se chama **Novidades**.
- Pausar o SandFly não está disponível, e **Retomar o SandFly** não aparece. Veja [](#pause).
- **Praticar gestos** não aparece em **Ajuda e feedback** nem em **Gestos**.
- **Guia do usuário**, **Treinador de gestos**, **Prática de teclado** e **Compartilhar registro** não estão em **Ajuda e feedback**, e as telas de configurações não têm botão **Ajuda**.
- **Histórico de versões** e **Política de Privacidade** mostram o endereço da página quando o relógio não tem navegador.
- As macros não oferecem as etapas **Abrir página de configurações**, **Definir volume**, **Definir modo de campainha**, **Pressionar teclas**, **Mostrar mensagem**, **Buscar link**, **Traduzir texto** e **Compartilhar texto**. Veja [](#macros).

Estes recursos não estão disponíveis nos relógios, e as configurações deles não aparecem: scripts, Marcas, widgets de apps, a grade da tela, NVDA Remote, toque direto, **Tocar duas vezes toca na tela**, toque na parte de trás, sacudir, configurações de gestos de borda e de canto, os gestos **Segurar e depois fazer um gesto** e **Tocar e depois deslizar**, o teclado em braille, o teclado de escrita à mão, o teclado do SandFly, a IA no dispositivo, **Usar o SandFly como plano de fundo**, **Alto-falante quando longe do ouvido**, **Redefinir o áudio de acessibilidade após chamadas**, **Atalhos das teclas de volume com a tela desligada** e **Mostrar instruções para desativar o SandFly**.

Para as notificações em relógios Samsung, veja [](#notifications).

#### Atualizações nos relógios {#devices-watch-updates}

Um relógio é atualizado para as novas compilações para relógios, como descrito em [](#updates). O relógio baixa a atualização pelo próprio Wi-Fi quando o Wi-Fi está disponível, não pelo telefone, e mostra o progresso em uma notificação. Se a solicitação de instalação não abrir, como quando a tela desligou durante o download, toque na notificação **Atualização do SandFly baixada**.

### Android TV {#devices-tv}

O mesmo `sandfly.apk` dos telefones é instalado no Android TV e no Google TV.

#### Instalar o SandFly em uma TV {#devices-tv-install}

1. Na TV, ative as opções do desenvolvedor e a depuração pela rede. Os passos dependem da TV.
2. Em um computador na mesma rede, conecte-se à TV com `adb connect` e o endereço IP da TV.
3. Baixe `sandfly.apk` da [versão mais recente](https://github.com/aaron-gh/SandFly/releases/latest) e execute:

   ```
   adb install sandfly.apk
   ```

4. Na TV, ative o SandFly nas configurações de acessibilidade. Na maioria das TVs, elas ficam em **Configurações** > **Preferências do dispositivo** > **Acessibilidade**.

Em muitas TVs, pressionar e segurar juntos os botões Voltar e Para baixo do controle remoto por 3 segundos ativa ou desativa o SandFly. Este é o atalho de acessibilidade da TV, que você também pode definir nas configurações da TV.

Para abrir as configurações do SandFly, escolha **Configurações do SandFly** nos apps da tela inicial da TV.

#### Usar o controle remoto {#devices-tv-remote}

Em uma TV, o controle remoto move o foco:

- Os botões de seta movem o foco para o próximo item acima, abaixo, à esquerda ou à direita.
- Selecionar ativa o item em foco. Quando o item em foco não pode ser ativado, selecionar vai para o app.
- Pressione e segure selecionar para tocar e segurar o item em foco.
- Em um controle deslizante, selecionar inicia o modo de controle deslizante, e o SandFly diz "Modo de controle deslizante iniciado". Os botões de seta então alteram o valor. Pressione selecionar de novo para encerrar o modo de controle deslizante.
- Com **Configurações do desenvolvedor** > **Ativar depuração da árvore de nós** ativado, o botão de busca grava no registro do sistema a árvore de itens da tela. Veja [](#help-developer).

O SandFly não trata os botões de seta e de selecionar enquanto o teclado na tela está sendo exibido. Para teclados físicos, veja [](#keyboards).

#### Configurações e recursos nas TVs {#devices-tv-settings}

Nas TVs:

- As configurações de recursos que precisam de uma tela sensível ao toque ou de um telefone não aparecem, como **Gestos**, **Praticar gestos**, **Treinador de gestos**, **Toque direto**, **Grade da tela**, **Widgets de apps**, **Leitura de status**, **Usar a visão geral do SandFly**, **Usar a lista de notificações do SandFly**, **Alto-falante quando longe do ouvido** e **Descrições de imagens e da tela**. As telas de configurações **Menu do SandFly** e **Controles de leitura** também não aparecem.
- Pausar o SandFly não está disponível, e **Retomar o SandFly** não aparece. Veja [](#pause).
- **Ajuda e feedback** > **Tutorial do SandFly** abre o tutorial da TV quando a TV tem um. Caso contrário, o item se chama **Ajuda**.
- **Novos recursos no SandFly** não aparece.
- As TVs muitas vezes não mostram notificações, então a notificação de atualização pode não aparecer. Para atualizar, vá para **Atualizações e instalação** > **Verificar atualizações**. Veja [](#updates-check).
