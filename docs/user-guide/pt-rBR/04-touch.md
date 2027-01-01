## Toque {#touch}

**Toque**, nos ajustes do SandFly, define como tocar na tela foca e ativa itens, quando o toque fica bloqueado e quais apps recebem os toques diretamente. Os gestos são descritos em [](#gestures), e a leitura da tela por toque em [](#reading).

### Focar e ativar itens {#touch-activation}

Por padrão, tocar em um item o foca e o SandFly o lê, e um toque duplo em qualquer lugar da tela ativa o item em foco. Os ajustes desta seção mudam isso.

#### Atraso do foco {#touch-focus-delay}

**Toque** > **Atraso do foco** define quanto tempo o dedo fica sobre um item antes de o SandFly focá-lo e lê-lo, de **Sem atraso** (0,01 segundo) a 2 segundos. O padrão é 0,1 segundo. Um atraso menor faz o SandFly falar mais cedo depois que você toca na tela. Um deslize que começa a se mover dentro do atraso continua sendo um deslize; com 0,05 segundo ou menos, um movimento de 0,4 mm dentro do atraso já conta. Esses atrasos curtos nunca são menores que o tempo que a tela de toque leva para informar que o dedo de um deslize se moveu, o que o SandFly aprende com os deslizes que reconhece; em alguns celulares isso é cerca de 0,05 segundo. Escolher um atraso menor que 0,1 segundo ativa **Tocar uma vez para ativar** e **Tocar duas vezes após deslizar**, depois de um aviso, já que um toque foca de imediato o item sob o dedo. Escolher 0,1 segundo ou mais desativa de novo o que foi ativado por ele, a menos que você o tenha alterado nesse meio-tempo. Com **Tocar uma vez para ativar** desativado de novo, um toque só foca o item sob o dedo e dois toques rápidos são dois toques, e por isso os itens são ativados por outro gesto, como um toque em um canto; no teclado, vale o método de digitação. Exige Android 13 ou posterior.

**Atraso do foco** também é um controle de leitura, desativado por padrão; veja [](#commands).

#### Tocar uma vez para ativar {#touch-single-tap}

Com **Toque** > **Tocar uma vez para ativar** ativado, um toque único sobre o item em foco o ativa. Vem desativado por padrão. Exige explorar por toque e não existe em TVs.

Com um **Atraso do foco** de 0,1 segundo ou mais, o toque primeiro espera **Tempo entre toques com um dedo** por um segundo toque. Um toque em outro item o coloca em foco, e um toque duplo em qualquer lugar da tela executa o comando de toque duplo, como com **Tocar uma vez para ativar** desativado.

Com um **Atraso do foco** menor, um toque único sobre o item em foco ou perto dele executa o comando de toque duplo quando o dedo se levanta. Um dedo parado ali pelo tempo de toque longo do Android executa o comando de toque duplo seguido de segurar. Um segundo toque dentro de **Tempo entre toques com um dedo** não faz nada, e por isso um toque duplo feito por hábito executa o comando uma vez. Um toque em outro lugar é falado quando o dedo se levanta, sem esperar um segundo toque, a menos que **Tocar duas vezes após deslizar** esteja ativado. Estas configurações só valem com um **Atraso do foco** menor que 0,1 segundo:

- **Distância do toque único**: a que distância do item em foco um toque ainda conta: **No item**, 0,5 cm, 1 cm, 1,5 cm ou 2 cm. O padrão é 0,5 cm. Ao redor de um item que cobre mais da metade da tela, só contam os toques no item. Um toque em outro item dentro da distância, ou em um controle dentro do item em foco, foca esse item. Só conta um item que você mesmo focou, não um que o SandFly ou o app focou, como o primeiro item de uma nova tela, e só enquanto ele ainda mostra o mesmo item.
- **Toque único só dentro do tempo entre toques**: um toque só conta dentro de **Tempo entre toques com um dedo** depois do toque anterior; um toque posterior foca o item sob o dedo. Vem desativado por padrão.
- **Tocar duas vezes após deslizar**: depois que um deslize ou um comando foca um item, ou que um deslize com um dedo se move dentro do item em foco, como por palavra ou linha, um toque duplo em qualquer lugar da tela executa nele o comando de toque duplo. Um toque no item ou longe dele então espera um possível segundo toque antes de ser explorado, de modo que um toque único não ativa o item; um dedo mantido parado sobre o item ainda executa o comando de toque duplo seguido de segurar. Um dedo mantido em outro lugar só é explorado depois de ficar apoiado por mais tempo que um toque, mesmo com um **Atraso do foco** menor. Isso termina quando você toca em um item. Vem desativado por padrão e é ativado com um **Atraso do foco** menor que 0,1 segundo.
- **Parar de aguardar o toque duplo após**: encerra **Tocar duas vezes após deslizar** 1, 2, 3 ou 5 segundos depois do deslize ou do comando, mesmo que você não tenha tocado em um item. O padrão é **Desativado**.

#### Levantar o dedo para ativar {#touch-lift-to-activate}

Com levantar o dedo para ativar, levantar o dedo depois de tocar em um item o ativa, como levantar o dedo digita uma tecla do teclado na tela. **Toque** > **Levantar o dedo para ativar** tem três opções:

- **Desativado**: o padrão.
- **Somente na barra de navegação**: apenas os botões Voltar, Início e Visão geral.
- **Tela inteira**: todos os itens.

**Levantar o dedo para ativar** também é um controle de leitura, desativado por padrão, e por isso você pode alterá-lo com um deslize para cima ou para baixo; veja [](#commands).

#### Cancelar uma ativação ao levantar o dedo {#touch-lift-cancel}

Enquanto **Levantar o dedo para ativar** está ativado, há duas maneiras de levantar o dedo sem ativar o item:

- Deslize o dedo para fora da borda inferior da tela. Levantar o dedo nos 3,5 mm inferiores da tela não ativa nada, também para as teclas do teclado que digitam ao levantar o dedo. O SandFly toca um som e vibra quando o dedo chega à borda inferior.
- Mantenha o dedo sobre o item. **Toque** > **Manter pressionado para cancelar** define por quanto tempo: **1 segundo**, **2 segundos**, **3 segundos** ou **5 segundos**. Depois desse tempo em um item, levantar o dedo não ativa nada, e o SandFly toca o mesmo som e vibra. O padrão é **Desativado**. As teclas do teclado que digitam ao levantar o dedo mantêm o próprio tocar e segurar.

#### Tocar para ativar {#touch-tap-to-activate}

Com **Toque** > **Tocar para ativar** ativado, um toque rápido que se levanta antes de o item sob o dedo ser focado ativa esse item. Enquanto o foco se moveu nos últimos 3 segundos, um toque espera antes por um segundo toque, e por isso um toque duplo ainda ativa o item em foco. Vem desativado por padrão.

#### Botões da barra de navegação {#touch-navigation-bar}

Com **Toque** > **Tocar para ativar os botões da barra de navegação** ativado, os toques na barra de navegação vão direto para o Android: um toque único pressiona um botão, e segurar Início o mantém pressionado. Vem desativado por padrão e exige Android 11 ou posterior. Enquanto está ativado, **Levantar o dedo para ativar** não vale para a barra de navegação.

O SandFly não lê os botões enquanto você os toca, mas fala o botão que um toque pressionou, como "Voltar" ou "Início". Para desativar isso, desative **Toque** > **Falar botões da barra de navegação**, que vem ativado por padrão.

#### Ativar com um toque {#touch-activate-with-tap}

Alguns controles ignoram a ativação que o SandFly envia e reagem apenas a um dedo na tela. O comando **Ativar com um toque**, não atribuído por padrão, toca no meio do item em foco. Atribua-o a um gesto ou atalho de teclado; veja [](#gestures). Um script pode fazer o mesmo para itens escolhidos sempre que eles são ativados; veja [](#scripts). Ambos exigem Android 11 ou posterior; caso contrário, o item é ativado normalmente.

Para apps em que ativar um item não faz nada, ative o app em **Toque** > **Tocar duas vezes toca na tela**, ou execute no app o comando **Tocar duas vezes toca na tela neste app**, não atribuído por padrão. Ativar um item nesse app passa então a tocar nele. Um item ao qual o app dá uma ação de ativação própria, com nome, como Reproduzir em uma mensagem de voz do Telegram, é ativado com essa ação, e só recebe um toque quando o app não a aceita. O comando diz "Tocar duas vezes toca na tela ativado" ou "Tocar duas vezes toca na tela desativado", ou "Nenhum app em primeiro plano" quando não há app na frente. Isso também exige Android 11 ou posterior e não existe em relógios nem em TVs.

#### Deslizar no item em foco {#touch-swipe-on-item}

Estes comandos, na categoria **Deslizes no item** e não atribuídos por padrão, enviam ao app um deslize com um dedo, começando no meio do item em foco:

- **Deslizar para cima no item**, **Deslizar para baixo no item**, **Deslizar para a esquerda no item** e **Deslizar para a direita no item** deslizam nessa direção, como ao deslizar uma mensagem para respondê-la.
- **Segurar e depois deslizar para cima no item**, **Segurar e depois deslizar para baixo no item**, **Segurar e depois deslizar para a esquerda no item** e **Segurar e depois deslizar para a direita no item** tocam no item, mantêm o toque pelo tempo do toque longo do Android e depois deslizam sem levantar o dedo. Por exemplo, foque o botão de mensagem de voz no WhatsApp e execute **Segurar e depois deslizar para cima no item** para gravar com a gravação travada.

**Deslizar para cima na tela**, **Deslizar para baixo na tela**, **Deslizar para a esquerda na tela** e **Deslizar para a direita na tela**, na mesma categoria, enviam o mesmo deslize a partir do meio da parte da tela ocupada pelo app, seja qual for o item em foco. Em apps que mostram um vídeo por vez, como TikTok, YouTube Shorts e Instagram Reels, **Deslizar para cima na tela** e **Deslizar para baixo na tela** vão para o próximo vídeo ou para o anterior. Para usar deslizes com um dedo para isso em um app assim, atribua-os em **Gestos** > **Gestos em apps**; veja [](#gestures-in-apps).

O deslize percorre metade da largura ou da altura da tela, um terço depois de segurar, rápido o bastante para que os apps o tratem como um arremesso, e para a 5 mm das bordas da tela. Nesses apps de vídeo, **Deslizar para cima no item** e **Deslizar para baixo no item** mudam o vídeo só com o foco em um item do vídeo, como a descrição dele, e não em uma guia das barras de guias do app. Para os comandos no item, o SandFly diz "Nenhum item está em foco" quando nenhum item tem foco, e "Não disponível" quando o item está na borda da tela na direção do deslize. Todos esses comandos exigem Android 11 ou posterior.

#### Fala enquanto você toca na tela {#touch-speech}

Por padrão, tocar na tela interrompe a fala. Para manter a fala até que o toque foque um item, desative **Fala** > **Interromper a fala** > **Parar a fala ao tocar na tela**. Com o ajuste desativado, um gesto que executa um comando ainda interrompe a fala, exceto comandos que ajustam a fala ou o áudio, como volume, velocidade da fala, tom, pausar ou retomar, e selecionar ou ajustar um controle de leitura que muda a fala ou o áudio. Um toque duplo interrompe a fala quando o segundo toque encosta na tela, antes de o toque duplo terminar; um toque duplo seguido de segurar também interrompe a fala nesse momento. Quando um toque triplo executa um comando que ajusta a fala ou o áudio, um toque duplo só interrompe a fala quando termina. Com **Toque** > **Tocar uma vez para ativar** ativado e um **Atraso do foco** menor que 0,1 segundo, só um toque duplo depois de um deslize interrompe a fala dessa forma. Interromper a fala no segundo toque exige Android 13 ou posterior e **Configurações do desenvolvedor** > **Lidar com gestos no SandFly**. Veja [](#speech).

### Bloquear o toque {#touch-lock}

Enquanto o toque está bloqueado, os toques e gestos na tela não fazem nada, e nada chega ao app. As teclas, os comandos das teclas de volume, os gestos de impressão digital, o toque na parte de trás e agitar continuam funcionando. Os comandos que tocam na tela, como **Ativar com um toque**, **Manter um toque no item em foco**, os comandos de deslizar no item e de deslizar na tela e os toques em macros, ainda chegam ao app. O bloqueio de toque exige Android 13 ou posterior e **Configurações do desenvolvedor** > **Lidar com gestos no SandFly**.

Para bloquear ou desbloquear o toque, use o comando **Bloquear ou desbloquear o toque**. O SandFly diz "Toque bloqueado" ou "Toque desbloqueado". Atribua o comando a um pressionamento de tecla de volume, a um atalho de teclado ou a um toque na parte de trás, para poder desbloquear o toque sem a tela; veja [](#buttons) e [](#gestures-back-tap). Pressionar as duas teclas de volume juntas sempre desbloqueia o toque. Para bloquear o toque também com as duas teclas de volume, atribua **Bloquear ou desbloquear o toque** a **Aumentar e diminuir o volume juntos** em **Teclas de volume**; veja [](#buttons-commands).

**Toque** > **Bloquear o toque automaticamente** bloqueia o toque sem o comando:

- **Nunca**: o padrão.
- **Quando a tela liga**: toda vez que a tela liga. Desbloqueie com o comando ou com as duas teclas de volume.
- **Na tela de bloqueio**: até você desbloquear o celular.
- **Enquanto o sensor de proximidade está coberto**: enquanto a tela está ligada e algo cobre o sensor de proximidade, como uma orelha ou um bolso.
- **Enquanto o sensor de proximidade está coberto durante uma chamada**: enquanto a tela está ligada e algo cobre o sensor de proximidade durante uma chamada atendida, em discagem ou em espera. Uma chamada tocando não bloqueia o toque. O SandFly usa o sensor de proximidade apenas durante chamadas. Ele precisa da permissão Telefone.

O SandFly não fala nada quando o toque é bloqueado automaticamente.

**Toque** > **Toques com o toque bloqueado** define o que um toque na tela bloqueada produz: **Nada**, o padrão, **Som** ou **Vibração**.

Os scripts também podem bloquear o toque por até 10 segundos; veja [](#scripts).

### Tocar para mover o foco {#touch-tap-to-move-focus}

Enquanto tocar para mover o foco está ativado, um toque com um dedo em qualquer lugar da tela executa o comando de um deslize para a direita com um dedo, como **Próximo item**. Depois de um deslize para a esquerda, os toques executam o comando de um deslize para a esquerda, como **Item anterior**, até o próximo deslize para a direita. Um toque move o foco depois que passa o tempo para um segundo toque, de modo que um toque duplo ainda executa o comando de toque duplo. Um dedo mantido na tela ou movido sobre ela ainda foca os itens sob ele. Os toques no teclado digitam ou focam teclas normalmente.

Para ativar ou desativar tocar para mover o foco, use o comando **Ativar ou desativar tocar para mover o foco**, na categoria **SandFly**. Ele não tem gesto por padrão. O SandFly diz "Tocar para mover o foco ativado" ou "Tocar para mover o foco desativado". **Tocar uma vez para ativar** e **Tocar para ativar** não valem enquanto ele está ativado. Ele vem desativado toda vez que o SandFly inicia. Exige Android 13 ou posterior e **Configurações do desenvolvedor** > **Lidar com gestos no SandFly**.

### Desativar Explorar por toque {#touch-explore-by-touch-off}

O comando **Ativar ou desativar Explorar por toque**, na categoria **SandFly**, desativa Explorar por toque sem um diálogo de confirmação, e o ativa de novo. Enquanto está desativado, o SandFly continua falando, os toques vão para os apps como se não houvesse leitor de telas, e os gestos de toque não fazem nada. As teclas, os comandos das teclas de volume, os gestos de impressão digital, o toque na parte de trás e agitar continuam funcionando, e por isso você pode atribuir o comando a um pressionamento de tecla de volume ou a um atalho de teclado para ativar Explorar por toque de novo; veja [](#buttons). Explorar por toque volta a ficar ativado quando o SandFly é desativado e ativado. O ajuste **Explorar por toque** em **Configurações do desenvolvedor** não muda. O comando não existe em relógios nem em TVs.

### Toque direto {#touch-direct-touch}

Alguns apps, como jogos de áudio, precisam dos toques como são feitos, mas Explorar por toque pega primeiro os toques e os deslizes. Com o toque direto, o SandFly passa os toques diretamente aos apps que você escolher, enquanto continua ativado e falando. O toque direto exige Android 11 ou posterior e não existe em relógios nem em TVs.

#### Ativar o toque direto para um app {#touch-direct-touch-apps}

1. Vá para **Toque** > **Toque direto**.
2. Em **Apps**, ative cada app que recebe o toque direto.

Quando um app que você escolheu vem para a frente, o SandFly diz "Toque direto ativado", e quando o toque volta ao SandFly, "Toque direto desativado".

A tela **Toque direto** tem:

- **Toque direto**: ativa ou desativa o recurso para todos os apps. Vem ativado por padrão.
- **Falar quando o toque direto mudar**: vem ativado por padrão.
- **Vibrar quando o toque direto muda**: vem desativado por padrão.
- **Fazer backup das configurações** e **Restaurar configurações**: salvam os ajustes do toque direto em um arquivo e os carregam, por exemplo em outro dispositivo.
- **Apps**: os apps e os teclados na tela, cada um com uma caixa de seleção.

**Buscar apps**, no topo da tela, lista, no lugar da lista da tela, os apps cujo nome, ou uma palavra posterior dele, começa com o texto que você digita, cada um com a caixa de seleção e as ações dele.

O comando **Ativar ou desativar o toque direto neste app** adiciona à lista o app que está na frente ou o remove, e ativa **Toque direto** quando ativa um app. Atribua-o a um pressionamento de tecla de volume, para que um ajudante que enxerga possa usar um app que não funciona com o SandFly enquanto o SandFly continua falando, e para que você possa desativar o toque direto sem tocar na tela. Com o SandFly ou o painel de notificações na frente, o SandFly diz "Nenhum app para o toque direto".

Para desativar e ativar o toque direto sem sair do app, adicione o bloco **Toque direto** às configurações rápidas.

#### Quando o SandFly retoma o toque {#touch-direct-touch-return}

O toque volta ao SandFly quando um diálogo abre, outro app abre por cima, o painel de notificações ou as configurações rápidas cobrem metade da tela ou mais, um campo de edição recebe o foco ou a tela desliga. O toque volta ao app quando eles somem. O teclado na tela sempre fica com o SandFly, e por isso você pode explorá-lo enquanto o resto da tela tem toque direto.

#### Digitação direta {#touch-direct-typing}

Para um app que desenha o próprio teclado, ative a digitação direta: na lista **Apps**, abra as ações do app e escolha **Ativar a digitação direta**. A área do teclado então também recebe o toque direto, e o app na lista mostra "Digitação direta ativada". **Desativar a digitação direta** a desativa.

#### Teclados que falam {#touch-direct-touch-keyboards}

Um teclado que fala por conta própria, como um app de teclado braille, precisa de toques em todos os apps. Ative-o na lista **Apps**. Enquanto ele aparece, os toques nele vão direto para ele em qualquer app, e o resto da tela continua com o SandFly. Um teclado que desenha as teclas em uma sobreposição de acessibilidade e tem um serviço de acessibilidade próprio ativado mantém a área de toque que define, sem estar na lista.

#### Apps que escolhem onde recebem o toque direto {#touch-direct-touch-areas}

Um app pode declarar que precisa de toque direto. O SandFly ativa esse app na primeira vez que ele vem para a frente; você pode desativá-lo na lista **Apps**. Um app também pode receber o toque direto apenas em partes da tela, como o tabuleiro de um jogo, enquanto Explorar por toque funciona no resto, e pode interromper o toque direto para si mesmo. Esses apps só funcionam enquanto estão ativados na lista **Apps**. Para desenvolvedores, a interface é descrita em [](#api-direct-touch).

### Grade da tela {#touch-screen-grid}

Alguns apps, como jogos, desenham os controles de um jeito que o SandFly não consegue ler, e por isso a exploração por toque não encontra nada nas telas deles. A grade da tela divide a tela em células que você pode explorar e tocar, e salva pontos com nome para cada tela de um app. Exige Android 11 ou posterior e não existe em relógios nem em TVs.

#### Usar a grade da tela {#touch-screen-grid-use}

1. Atribua o comando **Grade da tela**, na categoria **Ativação**, a um gesto, a um atalho de teclado ou a um pressionamento de tecla de volume. Ele não tem nenhum por padrão. Veja [](#commands-assign).
2. Abra o app e execute **Grade da tela**. O SandFly diz "Grade da tela" e move o foco para a primeira célula.

- Cada célula é lida como a linha e a coluna dela, como "Linha 3, coluna 2", seguidas dos nomes dos pontos salvos nela. Explore por toque, ou deslize para passar de célula em célula, da esquerda para a direita e de cima para baixo.
- Toque duas vezes em uma célula para fechar a grade e tocar na tela no centro da célula, para que você possa explorar o que o app mostra em seguida.
- Para salvar uma célula como ponto da tela, foque a célula, abra o menu do SandFly e escolha **Dê um nome a este ponto**. Digite um nome e escolha **OK**. O SandFly salva o centro da célula para a tela do app que está sob a grade. Quando o centro da célula já é um ponto da tela, o nome dele vem preenchido e o novo nome o substitui. **Dê um nome a este ponto** só está no menu do SandFly em uma célula da grade. Também é um comando na categoria **Ativação**.
- Para fechar a grade, use o gesto **Voltar**, pressione Voltar ou Esc, ou execute **Grade da tela** de novo. O SandFly diz "Grade da tela fechada".

A grade cobre a tela inteira, inclusive a barra de status e a barra de navegação. Ela desenha apenas linhas finas e translúcidas entre as células, e por isso o app continua visível sob ela e uma pessoa que enxerga pode dizer em que célula está um controle. As linhas, as colunas e os nomes dos pontos são falados, não mostrados. A grade fecha quando outro app vem para a frente, a tela desliga, uma chamada começa ou o SandFly pausa ou é desativado.

Quando o teclado na tela está visível, **Grade da tela** o oculta antes de a grade abrir, e **Pontos salvos** o oculta antes do toque, como faz Voltar. Um app pode mover os controles enquanto o teclado está visível, e por isso os pontos são salvos e tocados com o teclado oculto. Uma janela de teclado mais baixa que um sexto da tela, como uma barra de ferramentas mostrada com um teclado físico, permanece.

#### Tocar em um ponto salvo {#touch-screen-grid-tap-point}

O comando **Pontos salvos**, na categoria **Ativação**, abre um menu com os pontos salvos da tela que está na frente. Escolha um ponto para tocar na tela naquele lugar; o SandFly diz o nome do ponto e "tocado", como "Play tocado". Enquanto a grade está aberta, o menu tem os pontos da tela que está sob a grade, e escolher um ponto fecha a grade antes do toque. Quando o app não tem pontos, o SandFly diz "Nenhum ponto salvo neste app"; quando a tela não tem, "Nenhum ponto salvo".

Cada tela de um app, como a tela principal e uma tela de conversa, tem os próprios pontos. Um ponto salvo onde o SandFly não conhece a tela, como em um app que estava aberto antes de o SandFly iniciar, aparece em todas as telas do app, exceto onde há um ponto da tela no mesmo lugar. Um app que mostra todas as telas em uma única janela, como muitos jogos, tem um único conjunto de pontos.

Um ponto é guardado como uma fração da largura e da altura da tela, e por isso fica no mesmo lugar da tela depois que a tela gira ou o celular se desdobra. Um app que posiciona os controles de modo diferente em uma tela de outro formato precisa de pontos próprios para esse formato.

Para tocar em um ponto a partir de uma macro, adicione uma etapa **Tocar na posição** com a posição mostrada para o ponto em **Pontos salvos**. Veja [](#macros-steps).

#### Ajustes da grade da tela {#touch-screen-grid-settings}

Vá para **Grade da tela** nos ajustes do SandFly:

- **Colunas**: de 2 a 10. 4 por padrão.
- **Linhas**: de 2 a 20. 8 por padrão.
- **Pontos salvos**: os pontos salvos de cada app. Veja [](#touch-screen-grid-saved-points).

#### Gerenciar pontos salvos {#touch-screen-grid-saved-points}

**Grade da tela** > **Pontos salvos** lista os pontos sob o nome de cada app: primeiro os pontos de todas as telas, depois os de cada tela. Cada ponto mostra o nome, o nome da tela dele e a posição dele nesta tela em pixels, como "Principal, Tocar em 540, 1200". Toque duas vezes em um ponto e escolha **Renomear** ou **Excluir**. Ambos também estão nas **Ações** de cada ponto.

Cada app guarda até 100 pontos, de todas as telas juntas, e os pontos são guardados para até 200 apps; o app que recebeu um ponto há mais tempo é removido primeiro. Os pontos salvos entram nos backups de configurações, e os perfis de configurações não os alteram.

### Corrigir a exploração por toque travada {#touch-stuck}

Em alguns celulares, depois de um toque com vários dedos, o Android pode interromper a exploração por toque para todos os leitores de telas até o celular reiniciar. Os deslizes e os toques ainda funcionam, mas mover um dedo sobre a tela não lê nada.

**Toque** > **Corrigir exploração de toque travada**, ativado por padrão, detecta isso a partir de toques de exploração que não encontram nenhum item. Para corrigir, o SandFly precisa da permissão DUMP:

- Com o Shizuku em execução, o SandFly concede a permissão quando inicia e quando você ativa o ajuste; na primeira vez, o Shizuku mostra um pedido para permitir o SandFly. Veja [](#updates).
- Sem o Shizuku, conceda-a uma vez com o adb. Enquanto a permissão falta, o ajuste mostra o comando, e a ação **Copiar comando** dele o copia:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Com a permissão, o SandFly diz "Corrigindo a exploração de toque", encerra os toques que o Android deixou pressionados e diz "Exploração de toque corrigida". Um toque durante a correção vai direto para o app. Isso funciona em celulares que listam esses toques em `dumpsys input`, como os celulares Samsung.

Sem a permissão, ou em outros celulares, o SandFly só pode dizer que a exploração por toque pode estar travada, e você precisa reiniciar o celular. Explorar uma área sem nada para ler, como um jogo, também não encontra nenhum item, e por isso o aviso pode estar errado, no máximo uma vez a cada 10 minutos.

Quando a tela desliga durante um toque, o Android pode manter os dedos levantados como pressionados, e então só a exploração por toque funciona: os gestos e os toques duplos não fazem nada. O SandFly detecta isso quando a tela desliga durante um toque, ou quando dois toques seguidos terminam em exploração por toque, e desativa e ativa Explorar por toque de novo. Um toque que termina porque o próximo dedo toca a tela, como na digitação rápida, não conta. Isso não depende de **Corrigir exploração de toque travada** nem da permissão DUMP.

### Redefinir todas as configurações de atraso {#touch-reset-delays}

**Toque** > **Redefinir todas as configurações de atraso** restaura estes ajustes para os padrões, depois do diálogo **Redefinir as configurações de atraso?**:

- **Toque** > **Tocar uma vez para ativar** e **Atraso do foco**.
- **Exibição** > **Desativar animações**.
- **Digitação** > **Método de digitação**, **Atraso do gesto de tocar e segurar ao digitar**, **Atraso do foco de digitação** e **Anunciar teclas do teclado mais rapidamente**.
- **Navegação** > **Falar itens antes que apareçam ao rolar**.
- Se os controles de leitura **Atraso do foco** e **Atraso do foco de digitação** são mostrados.

Veja [](#typing) para os ajustes de digitação.
