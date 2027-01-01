## Verbosidade {#verbosity}

A tela **Verbosidade** nas configurações do SandFly define o que o SandFly diz sobre itens, texto e símbolos, tabelas e mudanças na tela, e o que ele deixa de fora nos apps que falam por conta própria. Ela tem os grupos **Itens**, **Texto e símbolos**, **Tabelas**, **Anúncios** e **Apps com fala própria**.

Como o texto é pronunciado, como as letras fonéticas e o dicionário de fala, fica na tela **Fala**. Veja [](#speech). O teclado falado fica na tela **Digitação**. Veja [](#typing).

O comando **Verbosidade** abre esta tela. Você também pode adicionar um item **Verbosidade** ao menu do SandFly. Veja [](#commands).

### Itens {#verbosity-items}

O grupo **Itens** define o que o SandFly diz sobre cada item:

- **Falar dicas de uso**: depois que um item é descrito, diz como usá-lo, como "Toque duas vezes para ativar". Ativado por padrão.
- **Falar o tipo do elemento**: diz o tipo de um item, como "Botão" ou "Caixa de seleção". Ativado por padrão.
- **Falar o tipo do item sem pausa**: junta o nome e o tipo de um item com um espaço em vez de uma pausa. Desativado por padrão.
- **Tipos de elemento falados**: os tipos que **Falar o tipo do elemento** diz, como **Botão**, **Link**, **Título** e **Guia**. O tipo de um item cujo tipo está desmarcado não é falado; o nome, o estado e a dica de uso dele continuam sendo. **Outros tipos** vale para os tipos que os apps dão aos itens e que não estão na lista. Todos os tipos vêm marcados por padrão. Disponível enquanto **Falar o tipo do elemento** está ativado.
- **Ações disponíveis**: para um item com ações do próprio app, como Responder em uma mensagem de chat: **Tocar som ao focar**, o padrão, **Tocar som depois da fala**, **Falar** ou **Desativado**. **Falar** diz "Ações disponíveis" depois do item, sem o som. Com **Tocar som ao focar** ou **Tocar som depois da fala**, "Ações disponíveis" também é dito quando o som não toca: com **Feedback de som** desativado, com o som desativado em **Sons e vibrações individuais** ou quando o tema sonoro não tem um arquivo para ele. Funciona com **Falar dicas de uso** ativado ou desativado; com as dicas de uso ativadas, a dica dá apenas o gesto que mostra as ações, como "Use toque com 2 dedos para ver as ações". Veja [](#sound-actions-available).
- **Falar o ponto de inserção**: diz onde está o cursor quando um campo de edição recebe o foco de entrada ou é ativado: "Ponto de inserção no início", "Ponto de inserção no final" ou "Ponto de inserção antes de" a próxima palavra ou o próximo caractere. Em um campo de senha, o número do caractere é dito no lugar, como "Ponto de inserção no caractere 3 de 8". Desativado por padrão.
- **Falar informações da lista**: diz as posições na lista e os detalhes da lista. Ativado por padrão.
- **Falar informações de grades e tabelas**: diz as linhas e colunas em grades, tabelas e paginadores dispostos em linhas e colunas, como uma pasta na tela inicial. Ativado por padrão. Os ajustes de **Tabelas** só valem enquanto ele está ativado. Veja [](#verbosity-tables).
- **Ordem dos detalhes do item**: a ordem do nome, da descrição, do tipo e do estado de um item. Veja [](#verbosity-item-order).
- **Falar o ID dos elementos**: diz o ID dos botões que não têm etiqueta. Desativado por padrão.
- **Falar só o dígito nas teclas do teclado de discagem**: lê as teclas do discador dos apps Telefone da Samsung e do Google, também durante as chamadas, só como o dígito, como "2" para uma tecla com a etiqueta "2 ABC". Desativado por padrão.

#### Alterar a ordem dos detalhes do item {#verbosity-item-order}

**Verbosidade** > **Ordem dos detalhes do item** lista **Estado**, **Nome**, **Descrição** e **Tipo** na ordem em que o SandFly os diz. O padrão é **Estado, nome, descrição, tipo**.

Para mover um detalhe, faça uma das seguintes ações:

- Toque e segure no detalhe e arraste-o para cima ou para baixo. Com o SandFly ativado, toque duas vezes no detalhe e segure e, depois, arraste-o.
- Use as ações **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim** e **Mover antes de…** do detalhe. **Mover antes de…** lista os outros detalhes e move o detalhe para logo antes do que você escolher.

O SandFly anuncia a posição do detalhe quando você o pega, o move e o solta.

A ordem também vale para linhas cuja caixa de seleção ou interruptor não tem texto próprio, que o SandFly lê como um único controle com o texto da linha como nome, e para botões e guias cuja etiqueta é um item separado dentro deles.

**Descrição** é o texto de uma linha, botão ou guia assim depois do primeiro texto, como o resumo abaixo do título de uma linha de ajustes; o primeiro texto é o nome. Por exemplo, com **Nome, estado, descrição, tipo**, um interruptor de ajustes é lido como o título dele, o estado, o resumo e, depois, "interruptor". Os outros itens, e os itens em páginas da web, são lidos com a descrição como parte do nome.

### Texto e símbolos {#verbosity-text}

O grupo **Texto e símbolos** define como o texto, a pontuação, as letras maiúsculas e os emojis são falados:

- **Falar pontuações e símbolos**: **Todas** diz todas as pontuações e todos os símbolos. **A maioria** diz a maioria dos símbolos, como & e @, mas deixa a pontuação comum, como vírgulas e apóstrofos, para o mecanismo de fala. **Algumas**, o padrão, deixa a pontuação e os símbolos para o mecanismo de fala. **Nenhuma** deixa a pontuação e os símbolos fora da fala, exceto um caractere lido isoladamente, como quando você move por caractere. Apóstrofos e hifens dentro de palavras, separadores dentro de números e a pontuação que termina uma palavra ficam por conta do mecanismo de fala. **Saiba mais**, na lista, abre uma página da web sobre os níveis de pontuação.
- **Falar símbolos que mudam o sentido**, mostrado enquanto **Falar pontuações e símbolos** está em **Nenhuma**: deixa estes para o mecanismo de fala: um sinal de mais ou de menos logo antes de um número, os sinais de grau, porcentagem, por mil e de moeda, e + − × ÷ = < > entre números. Desativado por padrão.
- **Ler LaTeX como matemática**: lê o LaTeX em um texto como matemática, como `$x^2$` como "x ao quadrado". Ativado por padrão. Veja [](#reading-math).
- **Letras maiúsculas**: o que o SandFly faz para uma letra maiúscula: **Não fazer nada**, **Dizer "letra maiúscula"**, o padrão, **Mudar o tom de voz** ou **Tocar som**. Com qualquer opção que não seja **Dizer "letra maiúscula"**, o SandFly envia uma letra maiúscula isolada ao mecanismo de fala em minúscula. **Soletrar última frase falada** aplica o tom ou o som a cada letra maiúscula que soletra, e não às outras letras.
- **Emoji**, **Contar emojis repetidos** e **Após nomes de emoji**: veja [](#verbosity-emoji).
- **Contar símbolos repetidos**: quantas vezes um símbolo deve se repetir para o SandFly dizer o número no lugar de cada símbolo: **Desativado**, **2 ou mais**, **3 ou mais**, **4 ou mais**, o padrão, ou **5 ou mais**.
- **Falar a formatação do texto** e **Opções de formatação de texto**: veja [](#verbosity-text-formatting).

O controle de leitura **Falar pontuações e símbolos** e o atalho de teclado **Mudar o nível de pontuação** mudam o nível de pontuação. Para substituir símbolos por palavras suas, use **Fala** > **Dicionário de símbolos**. Veja [](#speech-symbol-dictionary).

#### Emoji {#verbosity-emoji}

Alguns mecanismos de fala leem mal os emojis, usam nomes próprios ou não os leem. **Verbosidade** > **Emoji** escolhe como o SandFly os fala:

- **Lidos pelo mecanismo de voz**: o padrão. O mecanismo de fala recebe os emojis como são.
- **Lidos pelo SandFly**: substitui cada emoji pelo nome dele no Unicode CLDR, no idioma em que o texto é falado: o idioma que o app marca, que o SandFly detecta ou que você escolhe no SandFly, se o mecanismo de fala tem uma voz para esse idioma; caso contrário, o idioma do mecanismo de fala. Um tom de pele, uma família, uma bandeira ou uma tecla é um único emoji com um único nome. Os emojis para os quais o SandFly não tem nome ficam por conta do mecanismo de fala, e os emojis sem nome no idioma são falados em inglês.
- **Nenhum**: deixa os emojis de fora, exceto em um texto que é só de emojis, como um botão de reação, que ainda é nomeado.

Mais dois ajustes dependem de **Emoji**:

- **Contar emojis repetidos**: com **Lidos pelo SandFly**, diz uma vez, com a contagem, um emoji repetido em sequência, como "3 rosto sorridente". Escolha **Desativado**, o padrão, ou de **2 ou mais** a **6 ou mais**.
- **Após nomes de emoji**: o que vem depois de cada emoji. Não está disponível com **Nenhum**.
  - **Nada**: o padrão.
  - **Dizer "emoji"**: diz "emoji" depois de cada emoji, como "rosto sorridente emoji".
  - **Reproduzir um som**: toca o som **Emoji** depois de cada emoji, ou uma vez depois de emojis vizinhos. Os emojis são então falados como falas separadas do texto ao redor. Um tema sonoro pode substituir o som, e **Sons e vibrações individuais** pode desativá-lo. Veja [](#sound-events).

Com **Lidos pelo SandFly**, mover por caractere nomeia um emoji inteiro uma vez, e mover por palavra para nos emojis. Com **Nenhum**, mover por palavra pula os emojis. Copiar ou soletrar a última frase falada fornece os emojis, não os nomes deles.

O controle de leitura **Emoji** e o comando **Emoji** mudam este ajuste. A voz e a velocidade dos emojis são definidas em **Fala**. Veja [](#speech-emoji).

#### Formatação do texto {#verbosity-text-formatting}

**Verbosidade** > **Falar a formatação do texto** anuncia mudanças na formatação do texto, como negrito e itálico, enquanto o SandFly lê o texto. Fica desativado por padrão.

**Verbosidade** > **Opções de formatação de texto** fica disponível enquanto **Falar a formatação do texto** está ativado. Ele tem:

- **Estilo da descrição**: **Fala e som**, o padrão, **Somente fala** ou **Somente som**. Com fala, o SandFly diz anúncios como "negrito, título, fim do negrito".
- **Avisos de formatação de texto**: as formatações a anunciar. **Negrito**, **Itálico**, **Sublinhado**, **Tachado**, **Nome da cor do texto**, **Tamanho do texto** e **Família de fontes** vêm ativados por padrão. **Valor hexadecimal da cor do texto** vem desativado por padrão.

O controle de leitura e o comando **Falar a formatação do texto** ativam ou desativam o ajuste. O comando **Descrever a formatação do texto**, no grupo de comandos **Leitura**, descreve a formatação do texto com foco.

### Tabelas {#verbosity-tables}

O grupo **Tabelas** só vale enquanto **Falar informações de grades e tabelas** está ativado:

- **Falar números de linhas e colunas**: diz os números de linha e de coluna das células de uma tabela. Ativado por padrão. Desative para ouvir apenas os títulos com nome.
- **Ler cabeçalhos de colunas**: **Depois dos dados da célula**, o padrão, diz o conteúdo de uma célula e, depois, os títulos ou números da linha e da coluna dela. **Antes dos dados da célula** diz primeiro os títulos ou números, com "Título da coluna" ou "Título de linha" para uma célula de título. Vale para grades e também para tabelas, então um item em uma grade de fotos diz primeiro a linha e a coluna dele. **Não ler** deixa de fora os títulos de colunas e diz os números das colunas somente enquanto **Falar números de linhas e colunas** está ativado.

### Anúncios {#verbosity-announcements}

O grupo **Anúncios** define o que o SandFly diz quando algo muda:

- **Nomes de janelas**: quando o SandFly diz o nome de uma janela. **Sempre** o diz quando uma janela abre e quando o foco passa para ela vindo de outra janela, antes do primeiro item. **Sempre, interrompido pelo primeiro item**, o padrão, faz o mesmo, mas o primeiro item que recebe o foco em uma janela nova interrompe o nome. **Somente quando uma janela abre** não o diz quando o foco passa para uma janela. **Nunca** não diz nenhum nome de janela.
- **Nomes de janelas só quando o app muda**: o nome de uma janela não é dito quando a janela é do mesmo app do último nome de janela dito, como ao passar entre as telas de um mesmo app.
- **Sempre falar o número de itens na lista**: diz quais itens estão aparecendo depois de cada rolagem. Desativado por padrão. Com ele desativado, o SandFly não diz nenhuma posição na lista quando uma lista rola.
- **Ler novos itens em listas**: as listas cujos novos itens o SandFly lê à medida que são adicionados. Veja [](#reading-new-list-items).
- **Anunciar carga completa**: uma vez, quando a bateria está cheia com o carregador conectado, **Tocar som** toca o som **Carga completa** e **Falar** diz "Bateria totalmente carregada". **Desativado** por padrão.
- **Anunciar início ou fim do carregamento**: quando um carregador é conectado ou desconectado, **Tocar som** toca o som **Carregamento iniciado** ou **Carregamento interrompido**, e **Falar**, o padrão, diz "Carregamento iniciado" ou "Carregamento interrompido" e o nível da bateria. Nada toca nem é dito durante uma chamada.
- **Nível da bateria**: diz o nível da bateria, carregando ou não, cada vez que ele atinge um múltiplo de 5% ou 10%, a cada 15 minutos, 30 minutos ou hora ou, com **Em níveis escolhidos**, cada vez que atinge um dos níveis escolhidos em **Níveis de bateria a anunciar**. Nada é dito enquanto a tela está desligada: um nível atingido ou um intervalo terminado enquanto ela estava desligada é dito quando a tela liga. Desativado por padrão.
- **Níveis de bateria a anunciar**: mostrado enquanto **Nível da bateria** está em **Em níveis escolhidos**. Os níveis, de 5% a 95% em passos de 5%, em que o nível da bateria é dito, em queda e durante o carregamento. Nenhum vem escolhido por padrão.
- **Voz do nível da bateria**: a voz para **Nível da bateria**: **Voz das notificações**, **Voz do SandFly**, o padrão, ou um perfil de voz. Veja [](#notifications-voice).
- **Anunciar quem está ligando**: com que frequência o SandFly diz quem está ligando quando uma chamada de telefone ou de um app, como uma chamada do WhatsApp, começa a tocar. **Uma vez**, o padrão, diz quando a notificação da chamada chega. **Duas vezes**, **Três vezes**, **Quatro vezes** e **Cinco vezes** dizem essa quantidade de vezes no total, contando a notificação da chamada. **Repetir enquanto toca** diz de novo enquanto a chamada toca. As repetições têm 5 segundos de intervalo, depois de qualquer fala em andamento, e terminam quando a chamada é atendida, recusada ou encerrada. Para as chamadas de apps, as repetições precisam do acesso do SandFly às notificações. Veja [](#notifications-access). **Desativado** deixa a notificação da chamada sem ser lida, e o comando **Falar quem está ligando** diz quem está ligando quando você pede. Veja [](#commands-calls).
- **Voz de quem liga**: a voz que diz quem está ligando: **Voz do SandFly**, o padrão, ou um perfil de voz. Ela vale para o anúncio quando a notificação da chamada chega, para as repetições enquanto a chamada toca e para o comando **Falar quem está ligando**. Fala desativada ou silenciada, o filtro de fala, o dicionário e o histórico de fala valem. Com a **Voz do SandFly**, enquanto o perfil lê uma notificação e quando é o perfil que o SandFly usa para falar, **Falar quem está ligando** é dito com a voz definida em **Fala** > **Voz para avisos de comandos e edição de texto**, e o anúncio e as repetições são ditos com a voz do SandFly. O **Canal de áudio de quem liga** vale em todas as vozes. Veja [](#speech-voice-profiles) e [](#speech-command-feedback).
- **Canal de áudio de quem liga**: o volume com que quem está ligando é dito, na voz do SandFly e em um perfil de voz: **Igual ao canal de áudio do SandFly**, o padrão, ou o volume de acessibilidade, de mídia ou do toque. Com o volume do toque, você ouve quem está ligando tão alto quanto o toque, mesmo com a fala baixa; o Android pode silenciá-lo enquanto o telefone está no silencioso ou no modo vibrar. Ele também vale quando a voz do SandFly diz quem está ligando no lugar do perfil, como quando o perfil está lendo uma notificação ou não inicia a tempo. Durante uma chamada, inclusive com **Falar quem está ligando** e uma notificação de chamada que chega durante uma chamada, quem está ligando é dito no **Canal de áudio do SandFly**.
- **Anunciar duração da chamada**: quando uma chamada de telefone termina, diz quanto tempo ela durou, desde que foi atendida ou discada. As chamadas não atendidas não são anunciadas. Desativado por padrão.
- **Anunciar teclado exibido ou oculto**: **Tocar som** toca os sons **Teclado aberto** e **Teclado fechado**; **Falar**, o padrão, diz "Mostrando" e o nome do teclado, ou "Teclado oculto".
- **Teclado exibido interrompe a fala**: "Mostrando" e o nome do teclado interrompem a fala em andamento, como a descrição do campo de edição em que você acabou de tocar duas vezes, em vez de serem ditos depois dela. "Teclado oculto" não muda. Disponível com **Anunciar teclado exibido ou oculto** em **Falar** ou **Tocar som e falar**. Desativado por padrão.
- **Anunciar arrastar e soltar**: quando um app inicia, solta ou cancela uma ação de arrastar, **Tocar som** toca o som **A ação de arrastar foi iniciada**, **O item arrastado foi solto** ou **A ação de arrastar foi cancelada**, e **Falar**, o padrão, diz "A ação de arrastar foi iniciada", "O item arrastado foi solto" ou "A ação de arrastar foi cancelada". Só os apps que usam o recurso de arrastar e soltar do Android informam isso, no Android 12L e posterior.
- **Anunciar quando o modo de navegação é ativado ou desativado**: quando o modo de navegação é ativado ou desativado, pelo **Modo de navegação inteligente**, por **Ativar ou desativar o modo de navegação** e quando Escape interrompe a edição de um campo de edição ou o uso de um controle em conteúdo da web. **Tocar som** toca os sons **Modo de navegação ativado** e **Modo de navegação desativado**; **Falar**, o padrão, diz "Modo de navegação ativado" e "Modo de navegação desativado". Veja [](#keyboards-browse-mode).
- **Tela ligada e desligada**: o que o SandFly diz quando a tela desliga ou liga e quando o telefone é desbloqueado. Veja [](#verbosity-screen-on-off).
- **Formato de hora**: **Usar o formato de hora do dispositivo**, o padrão, **12 horas** ou **24 horas**, para a hora que o SandFly diz.
- **Incluir segundos na hora**: desativado por padrão.
- **Incluir segundos quando a tela é ligada**: com **Incluir segundos na hora** ativado, inclui os segundos na hora dita quando a tela liga. Ativado por padrão.
- **Leitura de status**: os itens do comando **Falar status**. Veja [](#verbosity-status-readout).

**Anunciar carga completa**, **Anunciar início ou fim do carregamento**, **Anunciar teclado exibido ou oculto**, **Anunciar arrastar e soltar** e **Anunciar quando o modo de navegação é ativado ou desativado** também têm **Tocar som e falar**, que toca o som e fala o anúncio. Com **Tocar som**, o anúncio também é dito quando o som dele não toca: com **Feedback de som** desativado, com o som desativado em **Sons e vibrações individuais** ou quando o tema sonoro não tem um arquivo para ele.

Em **Falar a data e a hora atuais**, os ajustes do comando com esse nome:

- **Texto antes da hora** e **Texto depois da hora**: texto que o SandFly diz antes e depois da hora e da data, como "Agora são". Vazio por padrão.
- **Som**: o som que toca com a hora e a data: **Nenhum**, o padrão, ou um dos sons listados em **Som e vibração** > **Sons e vibrações individuais**. Escolher um som o toca. O tema sonoro e o interruptor desse som ali também valem.

#### Tela ligada e desligada {#verbosity-screen-on-off}

**Verbosidade** > **Tela ligada e desligada** tem três grupos: **Quando a tela desliga**, **Quando a tela liga** e **Quando o telefone é desbloqueado**. Em um celular dobrável, acordar a tela externa conta como a tela ligando, e abrir o telefone logo depois não diz isso de novo. Cada grupo tem os mesmos itens, exceto os primeiros e **Widgets de apps**:

- **Tela desligada**: somente em **Quando a tela desliga**. **Tocar som** toca o som **Tela desligada**; **Falar**, o padrão, diz "Tela desativada".
- **Modo de campainha**: somente em **Quando a tela desliga**. Diz quando a campainha está no modo vibrar ou silencioso. Ativado por padrão.
- **Dispositivo desbloqueado**: somente em **Quando o telefone é desbloqueado**. **Tocar som** toca o som **Desbloquear**, que só um tema sonoro fornece; **Falar**, o padrão, diz "Dispositivo desbloqueado".
- **Hora**: ativado por padrão quando a tela liga e desativado para os outros dois.
- **Número de notificações**: ativado por padrão quando a tela liga e desativado para os outros dois.
- **Bateria**: **Desativado**, o padrão, **Sempre** ou **Somente durante o carregamento**.
- **Bateria fraca**: diz o nível da bateria quando ele está abaixo de um nível: **Desativado**, o padrão, ou **Abaixo de 10%**, **Abaixo de 15%**, **Abaixo de 20%**, **Abaixo de 30%** ou **Abaixo de 50%**.
- **Tela oculta**: somente quando a tela está oculta. Desativado por padrão. Veja [](#display).
- **Wi-Fi**: nome da rede e intensidade do sinal. Desativado por padrão.
- **Rede móvel**: operadora, tipo de rede e intensidade do sinal. Desativado por padrão.
- **Toque e Não perturbe**: somente quando a campainha não está no modo tocar ou o Não perturbe está ativado. Desativado por padrão.
- **Modo avião**: somente quando o modo avião está ativado. Desativado por padrão.
- **Widgets de apps**: somente em **Quando a tela liga**, depois dos outros itens, também na tela de bloqueio. Lê os widgets escolhidos em **Verbosidade** > **Leitura de status** > **Widgets na leitura de status**, cada um com o nome dele, com o texto que o app dele forneceu por último; o SandFly não pode fazer o app atualizá-lo. Quando um widget tem uma lista que o app carrega, os widgets são lidos depois do resto do anúncio, em até 2,5 segundos. Desativado por padrão. Veja [](#reading-app-widgets).

**Tela desligada** e **Dispositivo desbloqueado** também têm **Tocar som e falar**, que toca o som e diz "Tela desativada" ou "Dispositivo desbloqueado". Com **Tocar som** em **Tela desligada** ou **Dispositivo desbloqueado**, "Tela desativada" ou "Dispositivo desbloqueado" também é dito quando o som não toca: com **Feedback de som** desativado, com o som desativado em **Sons e vibrações individuais** ou quando o tema sonoro não tem um arquivo para ele.

**Falar durante a reprodução de mídia**, acima dos grupos, fala os anúncios de tela desligada e de desbloqueio enquanto uma mídia toca. Desativado por padrão. O anúncio de tela ligada é sempre falado durante a reprodução de mídia.

#### Leitura de status {#verbosity-status-readout}

**Verbosidade** > **Leitura de status** lista os itens que o comando **Falar status** diz, em ordem: **Hora**, **Dia da semana**, **Data**, **Número da semana**, **Bateria**, **Wi-Fi**, **Rede móvel**, **Rede de dados**, **Toque e Não perturbe**, **Modo avião**, **Tela oculta** e **Widgets de apps**. **Dia da semana**, **Data**, **Número da semana**, **Rede de dados** e **Widgets de apps** vêm desativados por padrão; os outros vêm ativados. **Número da semana** segue as regras de semana do idioma e da região do dispositivo, como as semanas ISO na maior parte da Europa. **Rede de dados** nomeia a rede por onde o Android envia dados, como "Dados via dados móveis" enquanto o Wi-Fi também está conectado; em uma VPN, a rede que está por baixo dela. Os itens no estado usual, como a campainha quando toca, ficam de fora.

**Widgets de apps** lê os widgets adicionados em **Widgets de apps** nas configurações do SandFly, cada um com o nome dele, como "Ônibus: 12:05". Enquanto ele está ativado, ou **Widgets de apps** em **Tela ligada e desligada** > **Quando a tela liga** está ativado, **Widgets na leitura de status**, logo depois dele, escolhe quais deles os dois leem; todos vêm escolhidos até você mudar. **Falar status** espera pelos widgets, até 2,5 segundos para widgets com listas que o app carrega. Veja [](#reading-app-widgets).

- Para desativar ou ativar um item, escolha-o.
- Para mudar a ordem, use as ações **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim** e **Mover antes de…** de um item. **Mover antes de…** lista os outros itens e move o item para logo antes do que você escolher.

**Leitura de status** não aparece em TVs.

### Apps com fala própria {#verbosity-own-speech}

Alguns apps e teclados falam por conta própria, como um assistente que fala a resposta dele enquanto move o foco de acessibilidade para cada novo trecho de texto, ou um teclado que fala as teclas dele. O grupo **Apps com fala própria** deixa a fala do SandFly de fora para eles, para que o mesmo texto não seja falado duas vezes. Somente a fala é deixada de fora: o foco ainda se move, e os sons e as vibrações ainda tocam. As telas do SandFly são sempre faladas.

- **Falar somente o foco movido pelo usuário**: **Desativado**, o padrão, **Em todos os apps** ou **Nos apps escolhidos**. Enquanto ele vale, o SandFly fala o foco que você move por toque, gestos, teclas, uma linha braille, comandos ou macros. Ele não fala o foco que o app ou um script move, anúncios, mudanças em regiões dinâmicas, nomes de janelas nem anúncios de mudança de janela. O foco que o SandFly move depois de uma mudança de janela, depois de uma rolagem ou para acompanhar o foco de entrada conta como movido pelo app.
- **Apps escolhidos**: os apps para **Nos apps escolhidos**. Disponível somente enquanto **Falar somente o foco movido pelo usuário** está em **Nos apps escolhidos**. Escolha **Adicionar app** para adicionar um e escolha um app para removê-lo.
- **Falar somente o foco movido pelo usuário enquanto um assistente ou uma chamada reproduz áudio**: faz o mesmo em todos os apps enquanto outro app reproduz áudio como assistente ou como chamada, e enquanto uma janela de assistente, como o Gemini sobre um app ou sobre a tela de bloqueio, está sendo mostrada. Uma tela do app assistente padrão, como o Gemini no app Google, conta sobre a tela de bloqueio e, com o telefone desbloqueado, somente enquanto é a janela ativa e um app grava áudio. As leituras de tela ligada e de desbloqueio também ficam de fora nesse caso, e a fala é interrompida quando uma janela de assistente abre. O foco que você move continua sendo falado. Desativado por padrão.
- **Teclados com fala própria**: enquanto um teclado desta lista é mostrado, o SandFly não fala as teclas dele, o texto digitado ou apagado, nem o cursor se movendo no campo de edição. Os gestos e os comandos continuam funcionando, e mover pelo texto com os controles de leitura continua sendo falado. Escolha **Adicionar teclado** para adicionar um.

O SandFly nunca fala os anúncios, as mudanças em regiões dinâmicas, as mudanças de janela, os toasts nem as notificações de com.oplus.viewtalk, um serviço de acessibilidade em celulares realme e OPPO que envia descrições de imagens como "A imagem pode conter…".

O controle de leitura **Falar somente o foco movido pelo usuário** muda o primeiro ajuste. O comando dele desativa o ajuste, ou o ativa de novo com **Nos apps escolhidos** quando há apps escolhidos e **Em todos os apps** caso contrário. O controle de leitura não faz parte dos controles de leitura por padrão. Veja [](#commands).
