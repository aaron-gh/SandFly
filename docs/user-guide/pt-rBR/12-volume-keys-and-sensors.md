## Teclas de volume e sensores {#buttons}

**Teclas de volume**, nos ajustes do SandFly, define o que as teclas de volume fazem enquanto o SandFly está ativado: ajustar controles deslizantes, mover o cursor, percorrer o texto, executar comandos, e o feedback das mudanças de volume. A última seção deste capítulo lista os recursos que usam os sensores do celular.

### Teclas de volume e volume da fala {#buttons-speech-volume}

Para mudar o volume da fala em qualquer tela, mantenha um dedo na tela e pressione aumentar volume ou diminuir volume. Manter a tecla pressionada, em vez disso, pode executar um comando; consulte [](#buttons-commands). As teclas de volume também mudam o volume da fala durante a leitura contínua. O volume da fala e os outros ajustes de volume são descritos em [](#sound).

Pressionar as duas teclas de volume juntas desbloqueia o toque enquanto o toque está bloqueado; consulte [](#touch-lock). Caso contrário, executa o comando de **Aumentar e diminuir o volume juntos**, se ele tiver um; consulte [](#buttons-commands). Manter as duas teclas pressionadas para o atalho de acessibilidade do Android não executa nenhum comando do SandFly.

### Ajustar controles deslizantes e mover o cursor {#buttons-sliders-cursor}

- **As teclas de volume ajustam os controles deslizantes**: quando um controle deslizante está com o foco, aumentar volume e diminuir volume mudam o valor dele em vez do volume, e o SandFly fala o novo valor. Mantenha uma tecla pressionada para continuar mudando o valor. Desativado por padrão.
- **As teclas de volume movem o cursor**: quando um campo de edição está com o foco, aumentar volume move o cursor um caractere para trás e diminuir volume o move um caractere para a frente, e o SandFly fala o caractere. Desativado por padrão.
- **Teclas de volume percorrem o texto**: enquanto o controle de leitura é **Caracteres**, **Palavras**, **Linhas**, **Frases** ou **Parágrafos**, aumentar volume vai para o caractere, a palavra, a linha, a frase ou o parágrafo anterior, e diminuir volume vai para o próximo, como deslizar para cima e para baixo faz com esse controle de leitura. Em um campo de edição, isso move o cursor. O mesmo vale enquanto você percorre o texto de um item pela configuração de navegação, como com **Próximo pela configuração de navegação** em um teclado. Com qualquer outro controle de leitura, as teclas de volume mudam o volume. Desativado por padrão.

Quando um controle deslizante está com o foco, **As teclas de volume ajustam os controles deslizantes** vem primeiro; em um campo de edição, **Teclas de volume percorrem o texto** vem antes de **As teclas de volume movem o cursor**.

Quando uma tecla também tem um comando para um dos pressionamentos dela (consulte [](#buttons-commands)), os pressionamentos dela executam os comandos, e um pressionamento que não executa nenhum comando ajusta o controle deslizante, percorre o texto ou move o cursor uma vez quando termina, em vez de mudar o volume.

Quando o foco está em qualquer outra coisa, ou a tela está desligada, as teclas de volume mudam o volume como de costume. Com um dedo na tela ou durante a leitura contínua, elas continuam mudando o volume da fala.

### Executar comandos com as teclas de volume {#buttons-commands}

Cada tecla de volume pode executar um comando para um pressionamento duplo, um triplo, um longo e um longo com um dedo na tela: **Pressionar duas vezes o botão de aumentar volume**, **Pressionar três vezes o botão de aumentar volume**, **Manter pressionado o botão de aumentar volume**, **Pressionar duas vezes o botão de diminuir volume**, **Pressionar três vezes o botão de diminuir volume**, **Manter pressionado o botão de diminuir volume**, **Manter pressionado o botão de aumentar volume enquanto toca na tela** e **Manter pressionado o botão de diminuir volume enquanto toca na tela**. Todos vêm sem atribuição por padrão.

Para atribuir um comando a um pressionamento:

1. Vá para **Teclas de volume**.
2. Escolha o pressionamento, como **Pressionar duas vezes o botão de diminuir volume**.
3. Escolha um comando na lista, que é a mesma dos gestos. Consulte [](#commands).

Uma tecla sem comando para nenhum pressionamento muda o volume na hora, como de costume. Quando uma tecla tem um comando de pressionamento duplo ou triplo, um pressionamento simples muda o volume 0,3 segundo depois que você solta a tecla, desde que nenhum outro pressionamento venha em seguida. Quando uma tecla tem um comando de pressionamento longo, mantê-la pressionada executa o comando em vez de mudar o volume repetidamente.

**Duração do toque longo nas teclas de volume** define por quanto tempo você mantém uma tecla pressionada para o pressionamento longo: **Padrão do sistema**, ou de 0,3 a 1 segundo.

**Manter pressionado o botão de aumentar volume enquanto toca na tela** e **Manter pressionado o botão de diminuir volume enquanto toca na tela** executam os comandos deles quando você mantém um dedo na tela e mantém a tecla de volume pressionada, como **Aumentar velocidade da fala** e **Diminuir velocidade da fala**. O comando é executado uma vez para cada pressionamento longo. Um pressionamento mais curto muda o volume da fala, como com um dedo na tela. Depois do comando, levantar o dedo não ativa nada e não digita nada. Durante uma chamada, eles só são executados com **Comandos das teclas de volume durante chamadas** ativado.

**Aumentar e diminuir o volume juntos** executa o comando dele, como **Bloquear ou desbloquear o toque**, quando você pressiona as duas teclas de volume com até um quarto de segundo de diferença entre elas e solta uma delas em até um segundo. Vem sem atribuição por padrão. Enquanto o toque está bloqueado, as duas teclas desbloqueiam o toque. Manter as duas teclas pressionadas por mais tempo, como para o atalho de acessibilidade do Android, não executa nada. O pressionamento da primeira tecla vai para onde iria sozinho: sem comando para essa tecla, ele muda o volume em um passo. O comando só é executado enquanto a tela está ligada ou a tela de bloqueio aparece em um display sempre ativo, e não enquanto o SandFly está pausado, durante uma chamada, durante a leitura contínua, nem com um dedo na tela.

Nestes casos, os pressionamentos não executam comandos, e as teclas mudam o volume como de costume:

- Enquanto a tela está desligada, a menos que a tela de bloqueio apareça em um display sempre ativo, ou que **Atalhos das teclas de volume com a tela desligada** esteja ativado. Consulte [](#buttons-screen-off).
- Durante uma chamada telefônica, ou enquanto um app reproduz o áudio de uma chamada, a menos que **Comandos das teclas de volume durante chamadas** esteja ativado.
- Enquanto um assistente de voz, como o Gemini, fala no volume do assistente, que só o Android pode mudar.
- Enquanto há um dedo na tela, exceto nos pressionamentos longos enquanto toca na tela, ou durante a leitura contínua.
- Enquanto o app Menu de atalhos é exibido, ou um app marcado em **Ignorar as teclas de volume em apps**. Consulte [](#buttons-ignored-apps).

**Comandos das teclas de volume durante chamadas**: durante uma chamada telefônica, ou enquanto um app como o WhatsApp ou o Telegram reproduz o áudio de uma chamada, os pressionamentos duplos, triplos e longos executam os comandos deles. Os pressionamentos simples, e um pressionamento que não forma nenhum comando, mudam o volume da chamada, 0,3 segundo depois que você solta a tecla quando ela tem um comando de pressionamento duplo ou triplo. **Pressionar a tecla de aumentar volume** e **Pressionar a tecla de diminuir volume** não são executados durante chamadas. Uma tecla sem comando de pressionamento duplo, triplo ou longo muda o volume da chamada na hora. Desativado por padrão. Enquanto a tela está desligada durante uma chamada, como com o celular junto ao ouvido, as teclas mudam o volume como de costume.

Na maioria dos celulares, enquanto uma chamada telefônica toca, o Android usa cada pressionamento de tecla de volume para silenciar o toque, e o pressionamento não chega ao SandFly. Para atender uma chamada telefônica, atribua **Atender chamada** a um gesto; consulte [](#commands-assign). Nos celulares em que os pressionamentos chegam ao SandFly, apenas uma tecla de volume que tenha o comando **Atender chamada**, **Encerrar chamada** ou **Falar quem está ligando** atribuído a um dos pressionamentos dela executa comandos enquanto uma chamada telefônica toca.

#### Comandos enquanto a tela está bloqueada {#buttons-commands-locked}

A categoria **Quando a tela está bloqueada** na tela **Teclas de volume** tem um segundo conjunto de pressionamentos: **Pressionar a tecla de aumentar volume**, **Pressionar duas vezes o botão de aumentar volume**, **Pressionar três vezes o botão de aumentar volume**, **Manter pressionado o botão de aumentar volume**, o mesmo para diminuir volume, e **Aumentar e diminuir o volume juntos**. Enquanto a tela de bloqueio aparece, um pressionamento com um comando ali executa esse comando; um pressionamento sem atribuição ali executa o comando dele a partir dos pressionamentos acima. O primeiro pressionamento de uma tecla decide qual conjunto se aplica, até que os pressionamentos dela terminem. Todos vêm sem atribuição por padrão, de modo que as teclas de volume funcionam do mesmo jeito com o celular bloqueado e desbloqueado até você atribuir um. **Pressionar a tecla de aumentar volume** e **Pressionar a tecla de diminuir volume** aparecem apenas com **O SandFly processa todos os pressionamentos das teclas de volume** ativado. Com **Atalhos das teclas de volume com a tela desligada** ativado, os pressionamentos com o display desligado também usam este conjunto, exceto **Aumentar e diminuir o volume juntos**, que não é executado com o display desligado. Enquanto o toque está bloqueado, as duas teclas de volume desbloqueiam o toque em vez de executar **Aumentar e diminuir o volume juntos**. Os casos acima, em que os pressionamentos não executam comandos, também se aplicam a este conjunto.

### Impedir que o Android receba os pressionamentos das teclas de volume {#buttons-take-all}

- **O SandFly processa todos os pressionamentos das teclas de volume**: enquanto a tela está ligada, todo pressionamento de tecla de volume vai para o SandFly. Os pressionamentos com um comando o executam, e os outros pressionamentos, inclusive manter uma tecla pressionada, não mudam nenhum volume. Enquanto este ajuste está ativado, **Pressionar a tecla de aumentar volume** e **Pressionar a tecla de diminuir volume** aparecem e executam um comando para um pressionamento simples. Desativado por padrão.
- **Ocultar painel de volume**: enquanto a tela está ligada, os pressionamentos sem comando mudam o volume sem mostrar o painel de volume do Android. Desativado por padrão. Com os dois ajustes ativados, os pressionamentos sem comando não mudam nenhum volume.

Os dois ajustes deixam as teclas para o Android enquanto a tela está desligada, durante uma chamada telefônica ou enquanto um app reproduz o áudio de uma chamada, enquanto um assistente de voz fala no volume do assistente, enquanto uma chamada toca, enquanto o SandFly está pausado e quando as duas teclas de volume são mantidas pressionadas. O ajuste de controles deslizantes, o movimento do cursor e o volume da fala com um dedo na tela continuam funcionando.

### Ignorar as teclas de volume em apps {#buttons-ignored-apps}

**Ignorar as teclas de volume em apps** lista os apps, cada um com uma caixa de seleção. Enquanto um app marcado está em primeiro plano, o SandFly deixa todo pressionamento e toda soltura de tecla de volume para o Android. Os pressionamentos não executam comandos, não mudam o volume da fala, mesmo com um dedo na tela, e não ajustam controles deslizantes, não percorrem o texto nem movem o cursor. **O SandFly processa todos os pressionamentos das teclas de volume** e **Ocultar painel de volume** não se aplicam. Use para apps que usam as próprias teclas de volume, como outro leitor de telas. Pressionar as duas teclas de volume ainda desbloqueia o toque enquanto o toque está bloqueado (consulte [](#touch-lock)), e **Pressionamento da tecla de volume para retomar** ainda retoma o SandFly enquanto ele está pausado (consulte [](#pause-resume)). Nenhum app vem marcado por padrão.

### Atalhos das teclas de volume com a tela desligada {#buttons-screen-off}

Com **Atalhos das teclas de volume com a tela desligada** ativado, os pressionamentos das teclas de volume que têm comandos os executam enquanto o display está desligado, com os comandos de **Quando a tela está bloqueada** onde eles estão atribuídos; consulte [](#buttons-commands-locked). Os pressionamentos sem comando mudam o volume. O ajuste exige o Shizuku e não é mostrado quando o SandFly usa root em vez do Shizuku, nem em relógios; consulte [](#updates-shizuku). Na primeira vez que você o ativa, o Shizuku mostra uma solicitação para permitir o SandFly. Ele vem desativado por padrão.

### Tecla de silenciar {#buttons-mute-key}

Em celulares com tecla de silenciar, como o Zinwa Q25, **Teclas de volume** tem mais dois ajustes:

- **Manter pressionada a tecla de silenciar para ditar em campos de texto**: quando um campo de edição tem o foco de entrada, um teclado está sendo mostrado ou está conectado e nenhuma chamada está ativa, manter a tecla de silenciar pressionada executa **Ditar**: a gravação começa quando você pressiona a tecla e termina quando você a solta, e o SandFly digita o texto. Pressionar a tecla durante um ditado em um campo de edição interrompe esse ditado. Ativado por padrão. Consulte [](#typing-dictate).
- **Pressionar a tecla de silenciar**: o comando que um pressionamento da tecla de silenciar executa em todos os outros lugares. A lista é a mesma dos gestos. Sem atribuição por padrão.

Quando nenhum dos dois ajustes aceita um pressionamento, ele vai para o mapa de teclas, onde a tecla de silenciar pode ser um atalho de teclado próprio nos mapas de teclas de celulares com teclado e em mapas de teclas personalizados (consulte [](#keyboards-keymaps)), e depois para o Android.

### Volume da fala enquanto o SandFly fala {#buttons-samsung}

Fora da leitura contínua, e sem nenhum dedo na tela, as teclas de volume mudam o mesmo volume enquanto o SandFly fala e quando ele está em silêncio, como o volume de mídia.

Para que elas mudem o volume da fala enquanto o SandFly fala, ative **As teclas de volume mudam o volume da fala enquanto ela é reproduzida**. Os pressionamentos que se seguem em até um segundo mudam o mesmo volume. Desativado por padrão.

Os celulares Samsung, e alguns outros, mudam o volume da fala quando você pressiona uma tecla de volume enquanto o SandFly fala, e por um segundo depois. O SandFly impede que o Android receba esses pressionamentos e muda o volume de mídia no lugar, ou o volume do toque onde a One UI o usa. Com o ajuste ativado, ele faz isso apenas depois que a fala termina. Enquanto um app reproduz mídia e o SandFly tem acesso às notificações, ou enquanto um assistente de voz fala no volume do assistente, os pressionamentos vão para o Android e mudam o volume desse app. Em um app de câmera, os pressionamentos vão para o app, que tira uma foto ou começa a gravar com eles. Um pressionamento de tecla de volume que tem um comando em **Teclas de volume** ainda executa o comando em todos os apps.

### Feedback de mudança de volume {#buttons-feedback}

**Feedback de mudança de volume** define o que o SandFly reproduz quando um volume muda:

- **Desativado**.
- **Tom**: um tom curto a cada passo de volume, no volume que está sendo mudado.
- **Fala**: o novo nível e o volume que mudou, como "60 por cento, volume de mídia", depois do último passo. Este é o padrão. Quando o mesmo volume muda de novo em até 3 segundos, só o nível é dito, como "50 por cento". O nome é dito de novo para outro volume ou depois de uma pausa.
- **Tom e fala**.

Com um tom, **Silenciar o tom durante a reprodução de mídia** desativa o tom enquanto um app reproduz mídia. Com fala, **Silenciar a fala durante a reprodução de mídia** desativa o anúncio enquanto um app reproduz mídia, e **Interromper a fala para anunciar o volume** interrompe a fala que está sendo reproduzida para anunciar o volume. Os dois interruptores de mídia vêm desativados por padrão, e **Interromper a fala para anunciar o volume** vem ativado.

Com fala, **Falar mudanças de volume com a tela bloqueada** anuncia o volume enquanto a tela de bloqueio aparece. Quando ele está desativado, as mudanças de volume na tela de bloqueio não são anunciadas; o tom ainda é reproduzido, se escolhido. Ativado por padrão.

Com fala, **Mudar o volume da fala sem anunciar durante a fala** omite o anúncio quando as teclas de volume mudam o volume da fala enquanto o SandFly fala ou tem fala na fila, de modo que a fala continua no novo volume. Os pressionamentos que se seguem em até um segundo contam como uma série só, que permanece em silêncio depois que a fala termina. O tom ainda é reproduzido, se escolhido. Os pressionamentos enquanto há um dedo na tela, os pressionamentos enquanto o SandFly está em silêncio e as mudanças feitas pelo painel de volume ou por apps são anunciados. Fora da leitura contínua, as teclas mudam o volume da fala enquanto o SandFly fala somente com **As teclas de volume mudam o volume da fala enquanto ela é reproduzida** ativado. Desativado por padrão.

As mudanças de volume que o próprio SandFly faz, como com um comando de volume, não têm feedback. As mudanças de volume que outros apps fazem têm. Durante uma chamada telefônica, e enquanto uma chamada toca, não há tom nem anúncio. Não há tom durante uma chamada de app nem enquanto o SandFly está pausado.

### Sensores {#buttons-sensors}

Estes recursos usam os sensores do celular. Cada um é definido na tela indicada aqui.

- **Toque na parte de trás**: dois, três ou quatro toques na parte de trás do celular executam comandos. **Gestos** > **Toque na parte de trás**; consulte [](#gestures-back-tap).
- **Agitar**: agitar o celular executa um comando. **Gestos** > **Agitar**; consulte [](#gestures-shake).
- **Cobrir sensor de proximidade para interromper a fala**: cobrir o sensor de proximidade interrompe a fala. Desativado por padrão. **Fala** > **Cobrir sensor de proximidade para interromper a fala**; consulte [](#speech-stop).
- **Bloquear o toque automaticamente** > **Enquanto o sensor de proximidade está coberto**: o toque fica bloqueado enquanto algo cobre o sensor de proximidade. **Enquanto o sensor de proximidade está coberto durante uma chamada** faz o mesmo apenas durante chamadas. Consulte [](#touch-lock).
- **Agite para parar** e **Acenar para parar**: agitar o celular, ou mover uma mão sobre o sensor de proximidade, interrompe a leitura de uma notificação. **Notificações** > **Parar a leitura**; consulte [](#notifications-stop).
- **Alto-falante quando longe do ouvido**: uma chamada passa para o alto-falante quando você afasta o celular do ouvido e volta para o fone do aparelho quando você o aproxima. **Saída de áudio** > **Alto-falante quando longe do ouvido**. Exige o Android 12 ou posterior. Consulte [](#sound-calls).
