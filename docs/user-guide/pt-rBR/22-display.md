## Exibição, visão geral e configurações rápidas {#display}

**Exibição**, nos ajustes do SandFly, define o indicador de foco, as animações da tela, o brilho da tela enquanto o SandFly está desativado e o plano de fundo do SandFly. Este capítulo também trata de ocultar a tela, do brilho da tela, da visão geral do SandFly dos apps recentes (**Visão geral**), da tela dividida e do painel de configurações rápidas do SandFly (**Configurações rápidas**).

### Mudar o indicador de foco {#display-focus-indicator}

O indicador de foco é a borda que o SandFly desenha em volta do item com foco de acessibilidade. Os ajustes dele ficam em **Exibição** > **Indicador de foco**, no Android 12 e posterior:

- **Mostrar o indicador de foco**: desenha a borda. Vem ativado por padrão.
- **Bordas espessas**: desenha uma borda mais larga.
- **Cor**: a cor da borda: **Padrão**, **Vermelha**, **Laranja**, **Amarela**, **Verde**, **Azul** ou **Cinza**.

O comando **Mostrar o indicador de foco**, no grupo **SandFly** de comandos, ativa ou desativa o indicador de foco. Consulte [](#commands).

### Desativar animações {#display-animations}

**Exibição** > **Desativar animações** desativa as animações de janelas em todo o telefone, para que o SandFly leia as telas novas mais cedo. Vem ativado por padrão. O SandFly desativa as animações no Android 13 e posterior e as restaura como estavam quando você desativa o ajuste ou desativa o SandFly.

### Ocultar a tela {#display-hide-screen}

Ocultar a tela deixa o visor preto, inclusive a barra de navegação, para que as pessoas perto de você não vejam o que há nele. O SandFly e os apps continuam funcionando normalmente.

Para ocultar a tela:

1. Abra o menu do SandFly. Consulte [](#commands).
2. Selecione **Ocultar ou mostrar a tela**.
3. Na caixa de diálogo **Ocultar a tela?**, selecione **OK**.

O SandFly diz "Tela oculta" e toca um som. Para mostrar a tela de novo, selecione **Ocultar ou mostrar a tela** no menu do SandFly outra vez. O SandFly diz "Mostrando a tela".

Você também pode ocultar e mostrar a tela com:

- O comando **Ocultar ou mostrar a tela**, no grupo **SandFly** de comandos, que você pode atribuir a um gesto ou a um atalho de teclado. Consulte [](#commands).
- O controle de leitura **Ocultar tela**, desativado por padrão. Ative-o em **Controles de leitura** e depois deslize para cima ou para baixo para ocultar ou mostrar a tela.

Para que a caixa de diálogo não abra toda vez, desative **Sempre mostrar este aviso** na caixa de diálogo. O SandFly passa a dizer somente "Tela oculta", sem as instruções para mostrar a tela.

Enquanto a tela está oculta, o SandFly define o visor no brilho mínimo.

Nota: A tela continua oculta depois que o SandFly é reiniciado, exceto quando o SandFly foi desativado menos de 10 segundos depois de ocultar a tela: na próxima inicialização, o SandFly desativa Ocultar tela e diz "Ocultar tela está desativado. O SandFly foi desativado logo após a tela ser ocultada." Ocultar a tela não está disponível enquanto o telefone está bloqueado. Antes do Android 14, as descrições de imagens não estão disponíveis enquanto a tela está oculta.

Para mudar os sons de ocultar e mostrar a tela, consulte [](#sound). Para que o SandFly diga "Tela oculta" quando a tela ligar, consulte [](#verbosity).

### Manter a tela ligada {#display-keep-screen-on}

O comando **Manter a tela ligada ou permitir o tempo limite da tela**, no grupo **SandFly** de comandos, impede que a tela desligue depois do tempo limite da tela do Android e faz o tempo limite voltar a contar. O SandFly diz "Tela mantida ligada" ou "Tempo limite da tela permitido". Atribua o comando a um gesto, a um atalho de teclado, ao toque em uma tecla de volume, às Tarefas rápidas ou ao menu do SandFly; consulte [](#commands).

Enquanto a tela é mantida ligada, a tecla de energia ainda desliga a tela. Na tela de bloqueio, a tela esgota o tempo limite normalmente; depois que você desbloqueia o dispositivo, a tela é mantida ligada de novo, até você executar o comando outra vez, pausar o SandFly ou desativá-lo. Nenhuma permissão é necessária.

### Mudar o brilho da tela {#display-brightness}

O controle de leitura **Brilho** muda o brilho do sistema para a tela, mesmo enquanto a tela está oculta. Ele vem ativado por padrão em **Controles de leitura**.

1. Deslize para cima ou para baixo para escolher o controle de leitura, até o SandFly dizer "Brilho". Consulte [](#reading).
2. Deslize para cima para deixar a tela mais clara ou para baixo para deixá-la mais escura.

Cada passo muda o brilho em 10 por cento do controle deslizante de brilho do sistema, e o SandFly diz o novo nível, como "Brilho 40 por cento." O SandFly precisa da permissão **Modificar configurações do sistema** para mudar o brilho e abre a tela do Android para permiti-la na primeira vez. Enquanto o brilho adaptável está ativado, o SandFly diz "Desative o brilho adaptável para alterar o brilho."

Quando o brilho está abaixo de 10 por cento, o SandFly o aumenta quando você desativa ou pausa o SandFly, para que a tela possa ser vista, e o restaura quando o SandFly volta a funcionar. O nível aumentado é o nível que a tela tinha antes de o controle de leitura **Brilho** ou o controle deslizante de brilho das configurações rápidas do SandFly o diminuir pela última vez, ou então a metade do controle deslizante de brilho do sistema. Se você mudar o brilho enquanto o SandFly está desativado, o SandFly deixa o seu nível. Para manter o brilho como está, desative **Exibição** > **Aumentar o brilho enquanto o SandFly estiver desativado ou pausado**. Vem ativado por padrão. Nada muda enquanto o brilho adaptável está ativado, ou sem a permissão **Modificar configurações do sistema**.

### Usar o SandFly como plano de fundo {#display-wallpaper}

Alguns telefones, como os da Vivo, interrompem o SandFly em segundo plano mesmo quando ele está isento da otimização da bateria. O Android mantém em execução o plano de fundo atual e o reinicia se ele parar. O SandFly tem um plano de fundo animado que é executado no próprio SandFly, de modo que, nesses telefones, o SandFly continua em execução enquanto é o plano de fundo.

1. Vá para **Exibição** > **Usar o SandFly como plano de fundo**.
2. Na tela de planos de fundo do Android que abre, defina o plano de fundo.

Enquanto o SandFly é o plano de fundo, o ajuste diz "O SandFly é o plano de fundo". O plano de fundo é preto. Para mostrar uma imagem em vez disso, vá para **Exibição** > **Imagem do plano de fundo** e escolha uma imagem. O SandFly diz "Imagem do plano de fundo definida" ou "Não é possível usar esta imagem".

Estes ajustes existem somente em telefones e tablets.

### A visão geral do SandFly {#display-overview}

A visão geral do SandFly lista os apps recentes em uma coluna ou grade que o SandFly lê em ordem. Ela abre no lugar da visão geral do sistema quando você ativa **Visão geral** > **Usar a visão geral do SandFly**. O ajuste vem desativado por padrão.

Com o Shizuku ou o root, a visão geral do SandFly lista os apps recentes do sistema. Consulte [](#updates). Sem eles, ela lista os últimos 20 apps que passaram para o primeiro plano desde que o SandFly foi iniciado e abre o app que você escolher. Os apps que não têm ícone na tela inicial não aparecem nessa lista, e um app do perfil de trabalho abre no perfil pessoal. O SandFly guarda a lista no dispositivo, somente na memória, e a limpa quando você desativa o SandFly. Enquanto há menos de dois apps na lista, a visão geral do sistema abre, e o SandFly diz "Shizuku não está em execução" ou "Shizuku não permite o SandFly". Na tela de bloqueio, a visão geral do sistema abre.

Os outros ajustes de **Visão geral** são:

- **App mais recente na parte inferior**: lista o app mais recente por último e abre a lista rolada até o fim. Vem desativado por padrão.
- **Colunas**: 1 mostra uma lista. 2, 3 ou 4 mostram uma grade com esse número de colunas. O padrão é 1.

Estes ajustes não existem em TVs.

#### Usar a visão geral {#display-overview-use}

Com **Usar a visão geral do SandFly** ativado, o comando **Visão geral**, em **Ações do sistema**, abre a visão geral do SandFly em vez da visão geral do sistema. A visão geral do SandFly também abre sobre a visão geral do sistema quando você abre a visão geral do sistema com o gesto de navegação ou com o botão Recentes.

Na visão geral:

- Toque duas vezes em um app para mudar para ele.
- Abra o menu Ações de um app para **Fechar**, **Tela dividida** e **Informações do app**. **Tela dividida** mostra o app em tela dividida ao lado do app a partir do qual a visão geral foi aberta. **Informações do app** abre a página Informações do app do Android para o app.
- Em um teclado físico, pressione Delete para fechar o app em foco.
- **Fechar tudo**, no canto inferior esquerdo, fecha todos os apps recentes.
- **Visão geral do sistema**, no canto inferior direito, abre a visão geral do sistema.

**Fechar**, **Tela dividida**, a tecla Delete e **Fechar tudo** precisam do Shizuku ou do root.

Execute o comando **Visão geral** de novo enquanto a visão geral está aberta para mudar para o app anterior. O comando **Visão geral do sistema** abre a visão geral do sistema mesmo quando **Usar a visão geral do SandFly** está ativado.

#### Alternar entre os apps recentes {#display-switch-apps}

Estes comandos estão em **Ações do sistema**, sem atribuição por padrão. Consulte [](#commands).

- **App anterior**: abre o app usado antes do atual. Execute-o de novo para voltar mais. O SandFly diz o nome de cada app e "Nenhum app anterior" no fim da lista.
- **Próximo app**: avança de novo, depois de **App anterior**. O SandFly diz "Nenhum próximo app" no app mais recente.
- **Ir para o último app usado**: muda para o app usado antes do atual. Execute-o de novo para voltar.

A ordem dos apps permanece a mesma até você ir para a tela inicial ou abrir um app de outro modo. O app em primeiro plano passa então a ser o mais recente.

Sem o Shizuku ou o root, os comandos usam a lista de apps descrita em [](#display-overview). Quando essa lista não tem um app anterior, como depois que o SandFly é iniciado, **App anterior** e **Ir para o último app usado** abrem a visão geral do sistema e mudam para o app anterior ali.

**App anterior** se chamava **App mais antigo** em algumas versões, e **Próximo app** se chamava **App mais recente**. Os gestos, atalhos de teclado e comandos de voz que usam esses nomes continuam funcionando.

Com **Usar a visão geral do SandFly** ativado e o Shizuku em execução, Alt+Tab em um teclado físico alterna entre os apps sem abrir uma janela:

1. Mantenha pressionada a tecla Alt e pressione Tab. O SandFly diz o nome do app anterior ao atual.
2. Pressione Tab de novo para ir para apps mais antigos ou Shift+Tab para voltar.
3. Solte a tecla Alt para mudar para o app que o SandFly disse. Para ficar no app atual, pressione Escape antes de soltar a tecla Alt.

Alt+Tab não está disponível quando a tecla Alt é a tecla do SandFly. Consulte [](#keyboards).

As telas do SandFly, como os ajustes do SandFly, saem dos apps recentes quando você vai para a tela inicial depois de usar outro app. Em muitos telefones, **Fechar tudo** nos apps recentes do sistema encerra todos os apps que ele fecha, o que encerraria o SandFly até o Android iniciá-lo de novo. Uma tela do SandFly que foi o último app usado permanece, assim como as janelas que os scripts abrem e as telas que editam texto, como uma resposta a uma notificação. Não vale para relógios e TVs.

#### Tela dividida {#display-split-screen}

Para abrir dois apps em tela dividida, use **Tela dividida** no menu Ações de um app na visão geral do SandFly. Consulte [](#display-overview-use).

Enquanto a tela dividida é mostrada, o menu do SandFly tem um item **Tela dividida**, com **Ir para o divisor** e as ações do divisor, como os tamanhos dele e a troca dos apps. O comando **Tela dividida**, em **Ações do sistema**, abre o mesmo menu e diz "Fora da tela dividida" quando nenhuma tela dividida é mostrada. Na tela dividida, a tecla Voltar e as teclas digitadas vão para o app em que você moveu o foco por último.

### O painel de configurações rápidas do SandFly {#display-quick-settings}

O painel de configurações rápidas do SandFly é uma grade de interruptores, controles deslizantes e botões que você escolhe e organiza. Ele abre no lugar das configurações rápidas do sistema quando você ativa **Configurações rápidas** > **Usar as configurações rápidas do SandFly**. O ajuste vem desativado por padrão.

#### Usar o painel de configurações rápidas {#display-quick-settings-use}

O comando **Configurações Rápidas**, em **Ações do sistema**, abre o painel. O botão **Configurações rápidas** na lista de notificações do SandFly também o abre. Consulte [](#notifications). Na tela de bloqueio, as configurações rápidas do sistema abrem no lugar dele.

No painel:

- O SandFly diz a linha e a coluna de cada item, o nome dele e o estado dele, como a rede à qual o Wi-Fi está conectado.
- Toque duas vezes em um interruptor para ativá-lo ou desativá-lo. Toque duas vezes em um item com poucos valores, como **Modo de som** ou **Tempo limite da tela**, para ir para o valor seguinte.
- Deslize para cima ou para baixo em um controle deslizante, como **Brilho** ou **Volume de mídia**, para movê-lo um passo.
- Toque duas vezes e segure um item, ou use a ação **Abrir configurações** dele, para abrir os ajustes do Android correspondentes.
- **Editar** abre a tela que escolhe os itens. Consulte [](#display-quick-settings-edit).
- **Configurações rápidas do sistema** abre as configurações rápidas do sistema.

O comando **Configurações rápidas do sistema** abre as configurações rápidas do sistema mesmo quando **Usar as configurações rápidas do SandFly** está ativado.

O Android permite que somente o sistema e o shell mudem alguns ajustes. Com o Shizuku em execução, o SandFly ativa e desativa por conta própria o Wi-Fi, o Bluetooth, os dados móveis, o ponto de acesso, o modo avião, a localização, o NFC, a economia de bateria, o tema escuro, a economia de dados e o acesso ao microfone e à câmera, e concede a si mesmo as permissões de que precisa para os outros controles. Sem o Shizuku, esses interruptores abrem os ajustes do Android correspondentes. Consulte [](#updates).

O SandFly ativa os blocos de apps e os blocos do sistema nas configurações rápidas do sistema: ele as abre, ativa o bloco, as fecha sem lê-las e depois diz o novo estado do bloco. Sem o Shizuku, um bloco só funciona se estiver nas configurações rápidas do sistema, e o SandFly diz "<nome> não está nas configurações rápidas do sistema" quando não consegue encontrar o bloco. Com o Shizuku em execução, o SandFly primeiro adiciona um bloco de app às configurações rápidas do sistema quando ele não está lá e o ativa pelo Shizuku quando não o encontra ali.

#### Escolher o que o painel mostra {#display-quick-settings-edit}

Vá para **Configurações rápidas** > **Painel de configurações rápidas** ou selecione **Editar** no painel. A tela lista os itens do painel, cada um com a linha e a coluna dele.

- **Adicionar controle**: lista os controles do SandFly que não estão no painel: Wi-Fi, Bluetooth, dados móveis, ponto de acesso, modo avião, economia de dados, Não perturbe, modo de som, lanterna, brilho da lanterna, localização, giro automático, economia de bateria, tema escuro, Luz noturna, Escurecimento extra, inversão de cores, correção de cores, NFC, acesso ao microfone, acesso à câmera, brilho, brilho adaptável, tempo limite da tela, tamanho da fonte, tamanho da tela, mídia, saída de mídia, os volumes de mídia, de chamada, de toque, de notificação, de alarme, de acessibilidade e do sistema, próximo alarme, bateria, Configurações e menu de energia. Os controles que o telefone não tem não são listados.
- **Adicionar bloco de app**: lista os blocos de configurações rápidas que os apps instalados oferecem.
- **Adicionar bloco do sistema**: lista os blocos das configurações rápidas do sistema. Um bloco do sistema para o qual o SandFly tem um controle, como Ponto de acesso, é adicionado como esse controle. Com o Shizuku em execução, o SandFly concede a si mesmo DUMP e acesso ao uso e lê a lista do sistema; caso contrário, ele percorre as configurações rápidas do sistema, o que leva alguns segundos.
- **Colunas**: o número de colunas da grade, de 1 a 4. O padrão é 2.

Para mover ou remover um item, toque duas vezes nele ou use as ações dele:

- **Mover**: lista as células da grade. O item ocupa a célula que você escolher, e os itens do meio se movem uma célula para dar espaço. O SandFly diz quantos itens se moveram.
- **Remover**: remove o item do painel.

Por padrão, o painel tem Wi-Fi, Bluetooth, dados móveis, modo avião, Não perturbe, modo de som, lanterna, localização, giro automático, economia de bateria, brilho, volume de mídia, volume de toque, volume de acessibilidade, mídia e bateria.
