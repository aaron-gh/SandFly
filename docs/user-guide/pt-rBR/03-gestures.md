## Gestos {#gestures}

O SandFly executa um comando para cada gesto que você faz na tela sensível ao toque: deslizes, toques, deslizes a partir das bordas da tela, giros com dois dedos e mais. A maioria dos gestos pode executar qualquer comando, e você pode mudá-los em **Gestos**. Este capítulo descreve os tipos de gestos, os ajustes da tela **Gestos**, os gestos em apps específicos e os perfis de gestos.

Os comandos que cada gesto executa por padrão estão listados em [](#appendix-gestures). Os comandos em si são descritos em [](#commands).

### Como o SandFly reconhece gestos {#gestures-recognition}

Um toque que fica parado na tela ou se move devagar é exploração por toque: o SandFly lê o item sob o dedo. Um toque que se move depressa, ou um toque rápido, é um gesto. Consulte [](#reading) para a exploração por toque.

No Android 13 e posterior, o SandFly reconhece os gestos por conta própria. Muitos gestos deste capítulo exigem isso: o rotor, os gestos de borda, os gestos de canto, o gesto de esfregar, a pinça e o afastar, deslizar e segurar, os deslizes em três partes, os deslizes em dois movimentos, tocar e depois deslizar, os gestos de segurar, os gestos em ângulo com dois dedos, o toque triplo e o toque quádruplo com um dedo, o toque quádruplo com três dedos, o toque duplo com dois dedos no alto e embaixo da tela e os toques com quatro dedos na metade superior ou inferior da tela. Os ajustes de tempo da tela **Gestos** também exigem isso. Os gestos com dois ou mais dedos exigem o Android 11 ou posterior.

O reconhecimento pelo SandFly é controlado por **Configurações do desenvolvedor** > **Lidar com gestos no SandFly**, que vem ativado por padrão. Quando você o desativa, o Android reconhece os gestos, e os gestos e ajustes acima não ficam disponíveis. Desative e ative o SandFly de novo depois de mudar esse ajuste.

### Toques {#gestures-taps}

- **Um dedo**: o toque duplo ativa o item em foco, e tocar duas vezes e segurar toca e segura o item; consulte **Tocar duas vezes e manter a tela pressionada** em [](#gestures-timing). Esses gestos não podem ser mudados. **Tocar três vezes** e **Toque quádruplo**, na categoria **Um dedo**, não fazem nada por padrão e funcionam em qualquer lugar da tela. Não estão em relógios.
- **Dois, três e quatro dedos**: um toque, um toque duplo e um toque triplo com cada número de dedos, e toque duplo e segurar. Com dois e três dedos também há toque triplo e segurar, e com três dedos há tocar e segurar e um toque quádruplo.
- **Dois dedos no alto e embaixo**: **Tocar duas vezes com dois dedos, em cima e embaixo** é um gesto separado. Enquanto ele tem um comando, um toque duplo com dois dedos, com um dedo no terço superior da tela e o outro no terço inferior, executa esse comando em vez de **Tocar duas vezes com dois dedos**. O alto e o embaixo são as extremidades do dispositivo segurado em pé: em um celular, a extremidade do alto-falante de ouvido e a extremidade da porta de carregamento, também quando a tela está virada de lado.
- **Quatro dedos em metade da tela**: **Tocar com quatro dedos na metade superior** e **Tocar com quatro dedos na metade inferior** são gestos separados. Enquanto um deles tem um comando, um toque com quatro dedos, com os quatro dedos nessa metade, executa esse comando em vez de **Tocar com quatro dedos**. Um toque com quatro dedos com dedos nas duas metades é **Tocar com quatro dedos**.

Um toque com dois, três ou quatro dedos executa o comando dele quando os dedos se levantam, a menos que um gesto mais longo que começa com os mesmos toques tenha um comando, como um toque a mais, um toque e segurar ou um tocar e depois deslizar. Nesse caso, o SandFly espera o próximo toque. Quando qualquer dedo se move durante um toque com vários dedos, o toque deixa de ser um toque. Um toque quádruplo com três dedos sempre executa na hora.

Um toque duplo com um dedo executa quando o dedo se levanta, a menos que **Tocar três vezes** ou **Toque quádruplo** tenha um comando. Nesse caso, o SandFly espera mais um toque, e um toque duplo ativa depois dessa espera. Um toque triplo espera somente enquanto **Toque quádruplo** tem um comando. Em um canto com gesto de canto, os toques são toques de canto; consulte [](#gestures-corners).

**Tempo entre toques com um dedo** define quanto tempo o SandFly espera por mais um toque com um dedo. Consulte [](#gestures-timing).

### Deslizes {#gestures-swipes}

Um deslize move um ou mais dedos depressa pela tela em uma direção. Os deslizes com um dedo para a esquerda e para a direita vão para o item anterior e o próximo, e os deslizes para cima e para baixo mudam o valor do controle de leitura atual. Consulte [](#reading).

Os deslizes com dois dedos rolam o app ou executam comandos do SandFly; consulte [](#gestures-two-finger-swipes). Os deslizes com três e quatro dedos executam comandos do SandFly.

#### Gestos de vai-e-vem e em ângulo {#gestures-two-direction}

Um gesto de vai-e-vem desliza para um lado e volta sem levantar o dedo, como **Deslizar para cima e depois para baixo**. Um gesto em ângulo desliza para um lado e depois faz uma curva em ângulo reto, como **Deslizar para baixo e para a direita**. Eles ficam nas categorias **Gesto de vai-e-vem com um dedo** e **Um dedo em ângulo** da tela **Gestos**.

**Dois dedos em ângulo** tem oito gestos em ângulo com dois dedos, como **Deslizar para cima e para a direita com dois dedos**. Eles não fazem nada por padrão, funcionam somente enquanto **Tratar no SandFly os deslizes com dois dedos** está ativado e ficam ocultos enquanto ele está desativado. Dois dedos movidos para um lado e de volta são o gesto de esfregar, por isso não há gestos de vai-e-vem com dois dedos.

**Reconhecer deslizes antes de levantar o dedo** desativa e oculta os gestos de vai-e-vem e em ângulo com um dedo e os gestos em ângulo com dois dedos. Consulte [](#gestures-swipes-before-lift).

#### Deslizes em três partes {#gestures-three-part}

Um deslize em três partes move um dedo em três direções sem levantá-lo, cada parte fazendo uma curva em relação à anterior, como **Deslizar para a direita, para cima e depois para a direita** ou **Deslizar para cima, para baixo e depois para cima**. Os 36 gestos ficam na categoria **Deslizes em três partes** da tela **Gestos**. Eles não fazem nada por padrão, e um deslize em três partes sem comando não é reconhecido. Cada parte precisa ter o comprimento de uma parte de um gesto em ângulo. **Reconhecer deslizes antes de levantar o dedo** os desativa e oculta. Não estão em relógios.

#### Deslizar e segurar {#gestures-swipe-and-hold}

Cada deslize com um dedo, deslize de vai-e-vem e deslize em ângulo tem uma versão que termina com o dedo parado na tela, como **Deslizar para a direita e segurar** ou **Deslizar para a esquerda e para cima e segurar**. Deslize e depois mantenha o dedo parado: o comando executa quando o tempo de segurar termina, antes de você levantar o dedo. Levantar antes faz o deslize comum. Depois que o comando executa, com **Explorar depois de gestos executados antes de levantar o dedo** ativado, mover o mesmo dedo explora a tela, como o app que o comando abriu, e com **Levantar o dedo para ativar** levantar o dedo ativa o item sob ele; quando o comando abriu o menu circular, o dedo se move no menu.

**Executar deslizar e segurar depois de levantar o dedo** executa o comando quando você levanta o dedo depois do tempo de segurar, e o dedo não explora nada antes de levantar. Mover o dedo depois do tempo de segurar não muda o gesto. O interruptor fica na tela **Gestos**, e em cada perfil de gestos, em cada app de **Gestos em apps** e em cada regra de **Gestos em itens**, onde começa como está na tela **Gestos**. Um deslizar e segurar segue o interruptor do perfil, do app ou da regra que dá a ele o comando; para um comando da tela **Gestos** ou de um script, decide o perfil de gestos em uso. Ele vem desativado por padrão.

**Explorar depois de gestos executados antes de levantar o dedo** vale para todo gesto, exceto um deslize, que executa o comando com o dedo ainda na tela, como um deslizar e segurar ou um toque duplo e segurar definido como **Comando atribuído**. Ativado, mover o dedo depois que o comando executa explora a tela. Um deslize que executa antes de você levantar o dedo, como com **Reconhecer deslizes antes de levantar o dedo**, nunca explora com o resto do toque. Desativado, o resto do toque não faz nada até você levantar o dedo. Quando o comando abriu o menu circular, o dedo se move no menu nos dois casos. O interruptor fica nas mesmas telas que **Executar deslizar e segurar depois de levantar o dedo** e segue a mesma ordem. Ele vem ativado por padrão.

Uma pausa mais curta que o tempo de segurar no ponto em que um deslize em ângulo ou de vai-e-vem faz a curva continua sendo parte desse deslize. Uma pausa mais longa é o deslizar e segurar da primeira direção, quando ele tem um comando.

Esses 16 gestos ficam no fim das categorias **Um dedo**, **Gesto de vai-e-vem com um dedo** e **Um dedo em ângulo** e não fazem nada por padrão. Um deslizar e segurar sem comando não é reconhecido, então os deslizes funcionam como antes até você atribuir um. **Tempo para segurar após deslizar** define o resto; consulte [](#gestures-timing). Não estão em relógios.

#### Deslizes em dois movimentos {#gestures-two-stroke}

Um deslize em dois movimentos são dois deslizes com um dedo, com o dedo levantado entre eles, como **Deslizar para a direita, levantar o dedo e deslizar para cima**. Qualquer um dos deslizes pode ser em uma direção, de vai-e-vem ou em ângulo, como **Deslizar para cima e para a esquerda, levantar o dedo e deslizar para a direita** ou **Deslizar para cima, levantar o dedo e deslizar para a direita e para baixo**, o que dá 256 gestos, incluindo o mesmo deslize duas vezes. Eles não fazem nada por padrão. Na tela **Gestos**, os 16 feitos de deslizes em uma direção ficam na categoria **Deslizes em dois movimentos**, os que começam com um deslize em uma direção e terminam com um deslize de vai-e-vem ou em ângulo ficam em **Deslizes em dois movimentos terminando com vai-e-vem ou ângulo**, e os outros ficam em uma categoria para cada primeiro deslize, como **Dois movimentos começando com Deslizar para cima e para a esquerda**.

Eles funcionam somente enquanto **Tempo entre deslizes em dois movimentos** está definido; consulte [](#gestures-timing). Enquanto está **Desativado**, as categorias de deslizes em dois movimentos ficam ocultas. O segundo deslize precisa começar dentro desse tempo depois que o primeiro termina. Depois de um deslize, o SandFly espera um segundo deslize somente quando um deslize em dois movimentos que começa com esse deslize tem um comando, no layout de gestos, no perfil de gestos em uso ou nos gestos do app; os outros deslizes executam na hora. Quando o tempo passa, ou o toque seguinte é um toque, uma exploração por toque ou um gesto com mais dedos, o primeiro deslize executa como um deslize comum.

Um deslize em dois movimentos que começa com um deslize de vai-e-vem ou em ângulo não faz nenhum deslize em uma direção esperar por um segundo deslize, então é possível pôr comandos em deslizes em dois movimentos enquanto os deslizes em uma direção executam na hora. Um deslize de vai-e-vem ou em ângulo em um deslize em dois movimentos com comando é reconhecido mesmo quando não tem comando próprio. **Reconhecer deslizes antes de levantar o dedo** desativa e oculta os deslizes em dois movimentos com um deslize de vai-e-vem ou em ângulo. Não estão em relógios.

### Rotor {#gestures-rotor}

Gire dois dedos na tela como um botão giratório para escolher um controle de leitura: no sentido horário para o próximo controle de leitura e no sentido anti-horário para o anterior. Depois, deslize para cima ou para baixo para mudar o valor dele. Os controles de leitura são descritos em [](#commands).

Cada passo do giro move um controle de leitura, então você pode continuar girando para ir mais longe. **Gestos** > **Rotação do rotor por passo**, em **Dois dedos**, define o passo de 15 a 60 graus. O padrão é 30 graus, um doze avos de volta. Escolha um passo maior se você costuma passar do controle de leitura que quer. Rolar com dois dedos não gira o rotor.

Você pode atribuir outros comandos a **Gire no sentido horário com 2 dedos** e **Gire no sentido anti-horário com 2 dedos**.

### Esfregar, pinça e afastar {#gestures-scrub-pinch-spread}

Para esfregar, mova dois dedos depressa para um lado da tela e de volta, cada movimento com cerca de um centímetro. Por padrão, esfregar volta. Dois dedos movidos só para um lado ainda rolam. Enquanto um gesto de esfregar ainda é possível, uma rolagem para o lado com dois dedos pode esperar até cerca de meio segundo antes de começar.

**Fazer gesto de pinça com 2 dedos**, **Afastar 2 dedos** e os mesmos gestos com 3 e 4 dedos não fazem nada por padrão. Uma pinça ou um afastar conta quando os dedos se movem cerca de meio centímetro em direção ao meio deles ou para longe dele, sem se mover juntos nem girar muito. Enquanto uma pinça ou um afastar com dois dedos tem um comando, um movimento com dois dedos que faz mais pinça do que desloca espera antes de chegar ao app, então os apps que dão zoom com dois dedos podem não dar zoom até que ambos estejam definidos como **Não atribuído**.

O gesto de esfregar, a pinça e o afastar não estão em relógios.

### Gestos de borda {#gestures-edges}

Os gestos de borda começam na própria borda da tela, como na barra de navegação por gestos ou na barra de status. Eles ficam na categoria **Bordas** da tela **Gestos** e não estão em relógios. **Usar gestos de navegação do Android** os desativa e oculta; consulte [](#gestures-android-navigation).

#### Deslizar para dentro a partir de uma borda {#gestures-edges-slide-in}

Deslize um dedo para dentro a partir de uma borda:

- **Deslize para cima a partir da borda inferior**: depois de cerca de 1 cm, o SandFly toca um clique como o de um botão de início. Levante o dedo ali para ir para a tela inicial. Continue deslizando cerca de 4 cm até um segundo clique e levante o dedo ali para **Deslize longamente para cima a partir da borda inferior**, que abre os apps recentes.
- **Deslize para baixo do canto superior esquerdo** abre as notificações e **Deslize para baixo do canto superior direito** abre as configurações rápidas, depois do mesmo primeiro clique. **Deslize longamente para baixo a partir do canto superior esquerdo** e **Deslize longamente para baixo do canto superior direito**, no segundo clique, não fazem nada por padrão.
- Para a direita a partir da borda esquerda e para a esquerda a partir da borda direita. A metade superior e a metade inferior de cada borda lateral são gestos separados, cada um com um deslize curto e um longo, como **Deslize para a direita a partir da borda esquerda, metade superior**. Eles não fazem nada por padrão.

Somente os deslizes que têm um comando fazem clique. Um deslize sem comando no primeiro clique continua sendo um deslize comum até o segundo clique; um deslize longo sem comando não tem segundo clique. Levantar o dedo antes do primeiro clique faz um deslize comum.

Deslizar de volta do segundo clique para o primeiro toca um toque curto, e deslizar de volta até a borda toca dois; levantar o dedo na borda cancela o gesto. Tocar na borda, o primeiro clique e o segundo clique tocam, cada um, um som que sobe a cada etapa. Os sons e vibrações podem ser desativados em **Sons e vibrações individuais**; consulte [](#sound).

Um deslize que começa longe da borda, ou que leva mais de cerca de meio segundo para chegar ao primeiro clique, é um deslize comum ou uma exploração por toque. Um dedo que fica parado na borda por 0,2 segundo inicia a exploração por toque.

Em um canto, a direção do deslize escolhe o gesto. Um deslize que se encaixa em dois gestos usa a borda superior ou inferior, e um deslize para dentro vem antes de um deslize ao longo de uma borda.

#### Deslizar ao longo de uma borda {#gestures-edges-slide-along}

Você também pode deslizar um dedo ao longo de uma borda: para cima ou para baixo na borda esquerda ou direita, ou para a esquerda ou a direita ao longo da borda superior ou inferior, como **Deslize para cima ao longo da borda esquerda**. Comece na própria borda e mantenha o dedo perto dela. O comando executa quando você levanta o dedo depois de deslizar a distância até o primeiro clique. Esses gestos não fazem nada por padrão e não tocam sons nem vibrações de borda.

#### Rolar ao longo de uma borda {#gestures-edges-scroll}

Para rolar apps com um dedo ao longo de uma borda, ative **Rolar com um dedo ao longo da borda esquerda**, **Rolar com um dedo ao longo da borda direita**, **Rolar com um dedo ao longo da borda superior** ou **Rolar com um dedo ao longo da borda inferior** em **Bordas**. Todos vêm desativados por padrão. Um deslize ao longo dessa borda então move o conteúdo do app com o dedo, como um deslize com dois dedos faz: para cima e para baixo ao longo das bordas esquerda e direita, para a esquerda e para a direita ao longo das bordas superior e inferior.

Enquanto uma borda rola, os gestos que deslizam ao longo dela não são usados. Os deslizes para dentro a partir da borda continuam sendo gestos, e os deslizes para cima e para baixo a partir dos cantos também.

#### Menus de borda {#gestures-edge-menus}

As bordas esquerda, direita, superior e inferior podem ser, cada uma, um menu de comandos. Para configurar um menu de borda:

1. Vá para **Gestos** > **Bordas** > **Menu da borda esquerda**, **Menu da borda direita**, **Menu da borda superior** ou **Menu da borda inferior**.
2. Ative **Usar a borda esquerda como menu**, ou o interruptor dessa borda.
3. Escolha **Adicionar comando** e escolha um comando da mesma lista dos gestos. Os comandos que já estão no menu não são listados. A lista continua aberta, para que você possa escolher mais comandos; volte quando terminar. Um menu tem até 20 comandos.

Cada comando tem **Alterar comando**, **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim**, **Mover antes de…** e **Remover**. **Mover antes de…** lista os outros itens do menu e move o comando para logo antes do que você escolher. Depois de um movimento, o SandFly anuncia a nova posição, como "Posição 1 de 15".

Para usar o menu, comece na própria borda e deslize ao longo dela: para cima ou para baixo nas bordas esquerda e direita, para a esquerda ou a direita ao longo das bordas superior e inferior. Os comandos dividem o comprimento da borda em partes iguais, a partir do alto ou da esquerda, de modo que cada comando fica sempre no mesmo lugar. O SandFly fala o nome de cada comando com um tique quando o dedo chega a ele, e levantar o dedo executa o comando sob ele. Os comandos que mudam um perfil ou abrem um app começam com o nome, como "Espanhol, perfil de voz" ou "Gmail", e os comandos de lista da web omitem "Mostrar", como "Lista de links". Afastar-se da borda para dentro mais de três vezes a largura da borda, e pelo menos 1,5 cm, fala "Cancelar", e levantar o dedo ali não executa nada; voltar para a borda retorna aos comandos.

Os menus das bordas esquerda e direita começam longe dos cantos, que pertencem às bordas superior e inferior. Os menus das bordas superior e inferior começam em qualquer ponto ao longo delas, incluindo os cantos.

Enquanto uma borda é um menu, os gestos que deslizam ao longo dela e a rolagem ao longo dela não são usados. Os deslizes para dentro a partir dessa borda continuam sendo gestos, a menos que o menu entre a partir da borda, como descrito adiante. Um deslize que começa no teclado não é um menu, então as teclas na borda digitam como de costume, também em um menu da borda inferior.

Para deslizar para dentro a partir da borda, ative **Deslizar para dentro a partir da borda** na mesma tela; ele pode ser mudado enquanto a borda é um menu. Cada borda tem o próprio interruptor, desativado por padrão. Comece na própria borda e deslize para dentro, em direção ao meio da tela. O menu começa na distância até o primeiro clique, e os comandos dividem o restante da largura, ou da altura nas bordas superior e inferior, em partes iguais, da distância até o primeiro clique até a outra borda da tela, de modo que cada comando fica sempre no mesmo lugar. Deslizar de volta em direção à borda volta pelos comandos. Mover-se de lado no deslize mais de três vezes a largura da borda, e pelo menos 1,5 cm, fala "Cancelar", e levantar o dedo ali não executa nada; voltar retorna aos comandos. O menu então substitui os deslizes para dentro a partir dessa borda, incluindo a partir dos cantos dela, e os gestos e scripts que os usam, como Início e Visão geral a partir da borda inferior ou o painel de notificações a partir da borda superior. Em um canto, um deslize para dentro a partir da borda lateral com um gesto vem antes de um menu ao longo da borda superior ou inferior. Os gestos que deslizam ao longo da borda e a rolagem ao longo dela voltam a funcionar. Com a rolagem ao longo dessa borda ativada, um deslize para dentro que se desvia ao longo da borda no começo rola em vez disso.

#### Dividir o menu de uma borda lateral em metades {#gestures-edge-menu-halves}

Os menus das bordas esquerda e direita podem ser divididos em uma metade superior e uma metade inferior, cada uma com os próprios comandos:

1. Vá para **Gestos** > **Bordas** > **Menu da borda esquerda** ou **Menu da borda direita**.
2. Ative **Dividir em metades superior e inferior**. Ele pode ser mudado enquanto a borda é um menu.

A tela então mostra **Metade superior** e **Metade inferior**, cada uma com os próprios comandos e submenus, **Adicionar comando** e **Adicionar submenu**. Os comandos que o menu tinha antes vão para a metade superior. Cada metade comporta até 20 itens. Desativar o interruptor mantém a metade inferior, e só a metade superior é usada.

Com **Deslizar para dentro a partir da borda** ativado, um deslize para dentro a partir da metade superior da borda percorre os comandos da metade superior, e um deslize para dentro a partir da metade inferior percorre os da metade inferior. Um deslize para dentro a partir de uma metade sem comandos é um gesto de borda, como **Deslize para a direita a partir da borda esquerda, metade inferior**. Com **Deslizar para dentro a partir da borda** desativado, os comandos da metade superior dividem a metade superior da borda em partes iguais, e os da metade inferior dividem a metade inferior; deslizar ao longo da borda vai de uma metade para a outra.

**Adicionar ao menu de borda** na tela de um comando lista as metades separadamente, como **Menu da borda esquerda** > **Metade superior**. Um submenu aberto a partir de qualquer uma das metades, ou da outra borda, usa a borda inteira até a borda voltar ao próprio menu.

#### Submenus de borda {#gestures-edge-submenus}

Um menu de borda pode ter submenus, e um submenu pode ter comandos e mais submenus. Escolha **Adicionar submenu** na tela do menu e digite um nome. Um submenu comporta até 20 itens e é um dos 20 itens do menu que o contém. Cada submenu tem **Abrir**, as mesmas ações de mover de um comando, **Renomear** e **Excluir**. A tela de um submenu tem **Abrir na outra borda**, desativado por padrão, **Adicionar comando**, **Adicionar submenu**, **Renomear** e **Excluir**.

O SandFly fala um submenu com "menu" antes do nome dele, como "Menu Mídia". Levantar o dedo sobre ele o abre:

- Com **Abrir na outra borda** desativado, os itens do submenu substituem os itens da mesma borda.
- Com **Abrir na outra borda** ativado, os itens do submenu vão para a borda oposta: direita para esquerda, inferior para superior e vice-versa. Essa borda os mostra também quando não é um menu. A borda em que o submenu foi escolhido mantém os itens dela.

O SandFly então fala o submenu e a borda dele, como "Menu Mídia, borda direita". Os itens dividem a borda como os comandos do próprio menu e vão ao longo da borda ou para dentro a partir dela como o menu a partir do qual o submenu foi aberto. Levantar o dedo sobre um comando o executa, e as duas bordas voltam aos próprios menus. Levantar o dedo onde o SandFly diz "Cancelar" devolve essa borda ao menu anterior e fala o nome dele. Qualquer outro toque, como um deslize ou uma exploração por toque, fecha todos os submenus abertos. Um submenu sem comandos fica de fora do menu.

#### Ajustes de borda {#gestures-edge-settings}

Em **Bordas** na tela **Gestos**:

- **Largura da borda**: a que distância da borda um toque pode começar, de 0,2 a 2 cm. O padrão é 0,5 cm.
- **Distância até o primeiro clique**: quanto você desliza para dentro a partir da borda, ou ao longo dela, até o primeiro clique, de 0,5 a 2 cm. O padrão é 1 cm.
- **Distância do primeiro ao segundo clique**: quanto você desliza adiante até o segundo clique, de 1 a 5 cm. O padrão é 4 cm.
- **Falar o comando a cada clique**: a cada clique de um deslize para dentro a partir de uma borda, o SandFly fala o comando que levantar o dedo ali executa, como "Início". Desativado por padrão.

### Gestos de canto {#gestures-corners}

Cada canto da tela tem cinco gestos com um dedo, em **Cantos**: toque, toque duplo, toque triplo, toque duplo e segurar e toque triplo e segurar, como **Tocar duas vezes no canto superior esquerdo**. Eles não fazem nada por padrão. **Usar gestos de navegação do Android** os desativa e oculta; consulte [](#gestures-android-navigation).

Um canto sem comando atribuído funciona como de costume. Em um canto com um comando atribuído, os toques que o SandFly não usa são toques comuns: um toque duplo ainda ativa. Um toque duplo espera por um terceiro toque somente enquanto o canto tem um comando de toque triplo. Um toque que se move, acrescenta um dedo ou fica parado sem um gesto de segurar é um toque comum, então os deslizes e gestos de borda a partir do canto continuam funcionando. Os gestos de canto não começam no teclado.

- **Tamanho do canto**: o tamanho do quadrado em cada canto, de 0,5 a 2 cm. O padrão é **Igual à largura da borda**, que é de pelo menos 0,5 cm.
- **Limite de tempo do toque no canto**: quanto tempo um toque em um canto pode ficar pressionado antes de contar como um segurar, de 0,15 a 0,5 segundo. O padrão é **Padrão do sistema**. Um toque cujo gesto de segurar tem um comando é esse gesto de segurar depois de **Tempo para segurar após tocar** quando esse tempo é menor.

Não estão em relógios.

### Tocar e depois deslizar {#gestures-tap-then-swipe}

A categoria **Tocar e depois deslizar** tem gestos que tocam uma, duas ou três vezes com dois, três ou quatro dedos e depois deslizam com o mesmo número de dedos, como **Tocar duas vezes e depois deslizar para cima com dois dedos**, nas categorias **Dois dedos**, **Três dedos** e **Quatro dedos** dentro dela. A categoria **Tocar com dois dedos, deslizar com um dedo** tem gestos que tocam com dois dedos e depois deslizam com um dedo, como **Tocar com dois dedos e depois deslizar para cima com um dedo**. Eles não fazem nada por padrão.

O deslize é o toque seguinte ao último toque e precisa começar em até 0,25 segundo depois dele. Enquanto um desses gestos tem um comando, os toques com que ele começa esperam pelo deslize. Não estão em relógios.

### Gestos de segurar {#gestures-hold}

Um gesto de segurar é um dedo mantido na tela enquanto outros dedos tocam ou deslizam, como **Segurar e depois deslizar para a direita com um dedo**. O dedo que segura continua na tela, então o gesto pode ser repetido: segure um dedo, deslize para a direita com outro e deslize para a direita de novo. A categoria **Segurar e depois fazer um gesto** tem estes gestos em suas categorias **Um dedo**, **Dois dedos**, **Três dedos**, **Bordas** e **Cantos**:

- Com 1, 2 ou 3 dedos: toque, toque duplo e toque triplo, os deslizes para cima, para baixo, para a esquerda e para a direita, e os deslizes de vai-e-vem e em ângulo, como **Segurar e depois deslizar para cima e em seguida para a esquerda com dois dedos**.
- Com 2 dedos: **Segurar e depois girar no sentido horário com dois dedos** e **Segurar e depois girar no sentido anti-horário com dois dedos**. Os dois dedos giram um em volta do outro, como no rotor. O primeiro passo vem depois de uma volta de 20 graus, e cada passo seguinte depois de **Rotação do rotor por passo**, enquanto os dedos continuam na tela.
- Bordas: um deslize para dentro a partir de cada borda e um deslize ao longo de cada borda, como **Segurar e depois deslizar para cima a partir da borda inferior** e **Segurar e depois deslizar para baixo ao longo da borda direita**. O deslize começa dentro da zona da borda; consulte [](#gestures-edge-settings).
- Cantos: um toque, um toque duplo e um toque triplo em cada canto, como **Segurar e depois tocar no canto superior esquerdo**. O tamanho do canto é o dos gestos de canto.

Eles não fazem nada por padrão. O SandFly os reconhece somente enquanto um deles tem um comando, e somente quando o dedo que segura ficou na tela, fora do teclado e sem deslizar, por **Tempo entre toques com um dedo** mais 0,05 segundo, 0,3 segundo por padrão, antes de o próximo dedo tocar a tela. O gesto executa quando os dedos dele se levantam. Enquanto os outros dedos estão na tela, e depois que um gesto executa, até o dedo que segura se mover cerca de 1 cm, o dedo que segura não move o foco de acessibilidade, e levantá-lo não ativa nada.

Cada um desses gestos também pode ter um comando para o dedo mantido em uma metade ou em um quadrante da tela, nas categorias **Segurar na metade superior e depois fazer um gesto**, **Segurar na metade inferior e depois fazer um gesto**, **Segurar na metade esquerda e depois fazer um gesto**, **Segurar na metade direita e depois fazer um gesto**, **Segurar no quadrante superior esquerdo e depois fazer um gesto**, **Segurar no quadrante superior direito e depois fazer um gesto**, **Segurar no quadrante inferior esquerdo e depois fazer um gesto** e **Segurar no quadrante inferior direito e depois fazer um gesto**, como **Segurar na metade superior e depois deslizar para a direita com um dedo**. Vale a posição do dedo que segura quando os outros dedos tocam a tela. O comando do quadrante dele executa primeiro; sem um, executa o comando da metade superior ou inferior, depois o da metade esquerda ou direita e, por fim, o comando de **Segurar e depois fazer um gesto**.

Um toque com um dedo é um toque dividido, que ativa o item sob o dedo que segura, a menos que **Segurar e depois tocar com um dedo** tenha um comando. Não estão em relógios.

Para praticar os gestos de segurar, use os grupos **Segurar e depois fazer um gesto** e **Segurar em uma metade ou em um quadrante e depois fazer um gesto** do treinador de gestos, ou **Testar gesto** na lista de comandos de um gesto de segurar. Consulte [](#gestures-trainer).

### Toque na parte de trás {#gestures-back-tap}

Toque na parte de trás do celular duas, três ou quatro vezes com um dedo para executar **Tocar duas vezes na parte de trás**, **Tocar três vezes na parte de trás** ou **Tocar quatro vezes na parte de trás**, em **Toque na parte de trás** na tela **Gestos**. Eles não fazem nada por padrão. O SandFly detecta os toques com o acelerômetro, somente enquanto a tela está ligada, o SandFly não está pausado e um toque na parte de trás tem um comando ou é usado por um script em execução. Os toques feitos enquanto você toca na tela não contam.

**Sensibilidade do toque na parte de trás** define a força que um toque precisa ter: **Baixa** exige os toques mais fortes, **Alta** os mais leves. O padrão é **Média**. Aumente se os toques não forem detectados e diminua se os toques na parte de trás executarem quando você apoia o celular ou o carrega. É um único ajuste para todos os toques na parte de trás, mostrado também na categoria **Toque na parte de trás** de cada perfil de gestos, e na tela de um app em **Gestos em apps** ou de uma regra em **Gestos em itens** que tem um toque na parte de trás.

Os toques esperam por um toque seguinte somente enquanto um gesto com mais toques tem um comando ou é usado por um script em execução: um toque duplo executa mais cedo quando **Tocar três vezes na parte de trás** e **Tocar quatro vezes na parte de trás** não têm comando. O toque na parte de trás não está em relógios nem em TVs. Os toques na parte de trás ainda funcionam com o toque bloqueado; consulte [](#touch).

### Agitar {#gestures-shake}

Agite o celular depressa para a frente e para trás para executar **Agitar**, em **Agitar** na tela **Gestos**. Ele não faz nada por padrão. Uma agitação são pelo menos dois balanços para cada lado em cerca de dois terços de segundo. Uma agitação que continua executa **Agitar** uma vez; a agitação seguinte conta depois que o celular fica parado por um momento. O SandFly detecta as agitações com o acelerômetro, somente enquanto a tela está ligada, o SandFly não está pausado e **Agitar** tem um comando ou é usado por um script em execução.

**Sensibilidade da agitação** define a força com que o celular precisa ser agitado: **Baixa** exige as agitações mais fortes, **Alta** as mais leves. O padrão é **Média**. É um único ajuste para todas as agitações, mostrado também na categoria **Agitar** de cada perfil de gestos, e na tela de um app em **Gestos em apps** ou de uma regra em **Gestos em itens** que tem **Agitar**.

Agitar não está em relógios nem em TVs e funciona com o toque bloqueado.

### Gestos de impressão digital {#gestures-fingerprint}

Em celulares cujo sensor de impressão digital informa deslizes, a categoria **Gestos de impressão digital** tem **Deslizar para cima no sensor de impressão digital**, **Deslizar para baixo no sensor de impressão digital**, **Deslizar para a esquerda no sensor de impressão digital** e **Deslizar para a direita no sensor de impressão digital**. A categoria fica oculta em outros celulares. Os perfis de gestos não alteram os gestos de impressão digital.

### A tela Gestos {#gestures-screen}

**Gestos**, nos ajustes do SandFly, tem, de cima para baixo:

- **Pesquisar**: um campo que fica no topo enquanto a lista rola. Conforme você digita, ele lista, no lugar da lista da tela, os gestos que têm cada palavra digitada no nome ou nos comandos que executam, e o SandFly diz quantos encontrou. Ao escolher um gesto, abre-se a lista de comandos dele. Limpe o campo para ver de novo a lista da tela. Veja [](#getting-started-search).
- **Fazer gesto**: abre a lista de comandos do gesto que você fizer. Veja [](#gestures-perform).
- **Praticar gestos**: abre uma página em que o SandFly diz o que cada gesto que você faz executa. Veja [](#gestures-practice).
- **Treinador de gestos**: veja [](#gestures-trainer).
- **Redefinir configurações de gestos**: veja [](#gestures-reset).
- **Exportar para arquivo** e **Importar de arquivo**: veja [](#gestures-files).
- **Layout de gestos** e **Tratar no SandFly os deslizes com dois dedos**: veja [](#gestures-layout) e [](#gestures-two-finger-swipes).
- Os ajustes de tempo: veja [](#gestures-timing).
- **Reconhecer deslizes antes de levantar o dedo**: veja [](#gestures-swipes-before-lift).
- **Usar gestos de navegação do Android**: veja [](#gestures-android-navigation).
- **Espelhar gestos em idiomas da direita para a esquerda**: veja [](#gestures-mirror-rtl).
- **Gestos em apps**, **Gestos em itens**, **Perfis de gestos**, **Ordem dos gestos**, **Tarefas rápidas** e **Atalhos de apps**: veja [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) e [](#gestures-app-shortcuts).
- As categorias de gestos: **Um dedo**, **Gesto de vai-e-vem com um dedo**, **Um dedo em ângulo**, **Bordas**, **Cantos**, **Dois dedos**, **Dois dedos em ângulo**, **Três dedos**, **Quatro dedos**, **Tocar e depois deslizar** (com **Dois dedos**, **Três dedos**, **Quatro dedos** e **Tocar com dois dedos, deslizar com um dedo** dentro dela), **Segurar e depois fazer um gesto** e uma categoria **Segurar em … e depois fazer um gesto** para cada metade e cada quadrante da tela (cada uma com **Um dedo**, **Dois dedos**, **Três dedos**, **Bordas** e **Cantos** dentro dela), **Gestos de impressão digital**, **Toque na parte de trás**, **Agitar**, **Deslizes em três partes**, **Deslizes em dois movimentos**, **Deslizes em dois movimentos terminando com vai-e-vem ou ângulo** e uma categoria **Dois movimentos começando com** para cada deslize de vai-e-vem e de ângulo.

As categorias ficam recolhidas toda vez que a tela abre. Ative uma categoria para expandi-la. Cada gesto de uma categoria mostra o comando que executa. Ao voltar da lista de comandos de um gesto, inclusive de uma aberta com **Fazer gesto**, a categoria do gesto fica expandida e o foco fica no gesto. Ao voltar aos gestos que **Pesquisar** encontrou, o foco fica no gesto que você escolheu.

Em um relógio, a tela também tem **Reservar gestos para Vibration Watch**; veja [](#devices).

#### Escolher um gesto fazendo-o {#gestures-perform}

**Fazer gesto** escolhe um gesto fazendo-o, em vez de procurá-lo em uma lista. Ele fica no topo de:

- **Escolher gesto** e **Escolher gesto de Tarefas rápidas**, na tela de um comando em **Comandos**. O SandFly então pergunta se você quer atribuir o gesto ou substituir o comando que ele executa. Veja [](#commands-assign).
- **Escolher gesto**, na tela de uma regra em **Gestos em itens**. A lista de categorias de comandos então abre, com o nome do gesto como título. Veja [](#gestures-on-items).
- A tela **Gestos**, a tela de um perfil de gestos, a tela de um app em **Gestos em apps** e **Gestos** > **Tarefas rápidas**. A lista de comandos do gesto então abre.
- **Gesto**, em **Padrões ao compartilhar**, na tela de um comando de um script criado. O SandFly então pergunta se você quer torná-lo o gesto padrão. Veja [](#scripts-builder-commands).

Depois de escolher **Fazer gesto**, o diálogo **Fazer gesto** abre. Faça o gesto. O comando dele não é executado.

Um gesto que não está na lista também não executa o comando. O SandFly diz "Não é possível atribuir" e o nome do gesto, e espera o próximo gesto. Um toque duplo ativa normalmente, para que você possa ativar **Cancelar**. O diálogo fecha após 10 segundos sem gesto, e o SandFly diz "Nenhum gesto em 10 segundos". Ele também fecha com **Cancelar**, com o botão Voltar, quando outra janela fica na frente dele ou quando a tela desliga.

Enquanto o diálogo está aberto, o SandFly reconhece todos os gestos da lista, inclusive os que não têm comando, como gestos de borda, pinças, deslizar e segurar, toques na parte de trás e agitar. **Tocar com quatro dedos na metade superior**, **Tocar com quatro dedos na metade inferior** e **Tocar duas vezes com dois dedos, em cima e embaixo** só são reconhecidos enquanto têm um comando; caso contrário, são um toque com quatro dedos e um toque duplo com dois dedos. Deslizes com dois dedos enquanto rolam no app não podem ser feitos aqui; escolha-os na lista. Gestos de impressão digital só são reconhecidos enquanto um deles tem um comando. Em uma borda que é um menu de borda, o menu abre e nada é escolhido.

**Fazer gesto** só está disponível enquanto o SandFly está ativado.

#### Layout de gestos {#gestures-layout}

**Layout de gestos** escolhe os gestos a partir dos quais a tela **Gestos** começa:

- **Gestos do SandFly**: os gestos padrão do SandFly.
- **Gestos do VoiceOver**: os gestos do VoiceOver no iPhone, como um toque com dois dedos para pausar a fala, um toque duplo com dois dedos para **Ditar, iniciar ou pausar mídia**, deslizes com três dedos para rolar e um toque com três dedos para **Falar a posição**. Os gestos que o VoiceOver não tem ficam **Não atribuído**, e você pode atribuí-los.
- **Gestos do BlackBerry**: gestos parecidos com os do leitor de telas do BlackBerry 10 (BlackBerry 10 OS 10.3). Nem todos os gestos são iguais. Deslizar para a direita e para a esquerda move conforme o ajuste de navegação, e deslizar para cima e para baixo escolhe o próximo e o anterior ajuste de navegação, como caracteres, palavras ou linhas. Deslizar para baixo e depois para a esquerda pausa a fala, deslizar para baixo e depois para a direita inicia as Tarefas rápidas, deslizar para baixo e depois para cima diz a hora e a data, e deslizar para cima e depois para baixo diz o status. Um toque com dois dedos diz o título da tela, um toque duplo com dois dedos é **Ditar, iniciar ou pausar mídia**, que atende e encerra chamadas, e um toque duplo com dois dedos seguido de segurar encerra uma chamada. Deslizar para cima e para baixo com dois dedos rola para trás e para a frente, e deslizar para baixo e depois para a esquerda com dois dedos ativa ou desativa a fala. Deslizar para baixo com três dedos lê desde o início, e deslizar para a direita e para a esquerda com três dedos rola para a esquerda e para a direita. **Deslize para baixo do canto superior esquerdo** e **Deslize para baixo do canto superior direito** abrem as configurações rápidas, e os deslizes longos abrem as notificações. Os gestos que o leitor de telas do BlackBerry 10 não tem ficam **Não atribuído**, e você pode atribuí-los. Veja [](#gestures-quick-tasks). Esses gestos tendem a ser desconhecidos se você nunca usou o BlackBerry 10; por isso, ao escolhê-los, o diálogo **Usar os gestos do BlackBerry?** abre; selecione **Usar** para confirmar. Eles não estão no diálogo **Escolher gestos**.

Na primeira vez que o SandFly inicia, ele abre o diálogo **Escolher gestos**, em que você escolhe **Gestos do SandFly** ou **Gestos do VoiceOver**. Cada layout guarda as próprias alterações, e por isso voltar a um layout restaura os gestos como você os definiu. Ao escolher um layout, **Tratar no SandFly os deslizes com dois dedos** é ativado para **Gestos do VoiceOver** e **Gestos do BlackBerry**, e desativado para **Gestos do SandFly**. Com **Gestos do VoiceOver** e **Gestos do BlackBerry**, **Início** na tela de bloqueio envia um deslize para cima, que desbloqueia o celular ou mostra o PIN, o padrão ou a senha. Os gestos em apps e os perfis de gestos valem para todos os layouts.

#### Tarefas rápidas {#gestures-quick-tasks}

**Tarefas rápidas** é parecido com o modo Tarefas rápidas do leitor de telas do BlackBerry 10. O SandFly diz "Tarefas rápidas", e por 3 segundos os gestos de **Gestos** > **Tarefas rápidas** executam os comandos definidos ali. Por padrão, estes gestos executam estes comandos:

| Gesto | Comando |
| --- | --- |
| Deslizar para cima, deslizar para baixo | Aumentar volume, diminuir volume |
| Deslizar para a direita, deslizar para a esquerda | Aumentar velocidade da fala, diminuir velocidade da fala |
| Deslizar para cima com dois dedos | Repetir última frase falada |
| Deslizar para baixo com dois dedos | Soletrar última frase falada |
| Toque com dois dedos | Ocultar ou mostrar a tela |

Cada um desses gestos dá mais 3 segundos. Qualquer outro gesto encerra as Tarefas rápidas e executa o próprio comando. Quando o tempo acaba, o SandFly toca o som **Tarefas rápidas encerradas** e o celular vibra. No layout do BlackBerry, as Tarefas rápidas são deslizar para baixo e depois para a direita. Em outros layouts, atribua-as na tela **Gestos**; elas ficam em **SandFly** na tela **Comandos**.

**Gestos** > **Tarefas rápidas** lista os gestos nas categorias da tela **Gestos**, exceto toques na parte de trás, agitar e gestos de impressão digital. Os deslizes com dois dedos e os gestos de **Dois dedos em ângulo** são listados também com **Tratar no SandFly os deslizes com dois dedos** desativado. Ative um gesto para escolher o comando dele nas Tarefas rápidas, ou use **Fazer gesto**, no topo da tela; veja [](#gestures-perform). **Fora das Tarefas rápidas**, no topo da lista, tira o gesto das Tarefas rápidas. **Não atribuído** faz com que ele não execute nada enquanto as Tarefas rápidas estão ativadas. **Redefinir Tarefas rápidas** restaura os gestos padrão. Para escolher os gestos de Tarefas rápidas de um comando, use o grupo **Tarefas rápidas** do comando, na tela **Comandos**; veja [](#commands-assign). Enquanto as Tarefas rápidas com um deslize de dois dedos ou um gesto de dois dedos em ângulo estão ativadas, o SandFly assume os deslizes com dois dedos, também com **Tratar no SandFly os deslizes com dois dedos** desativado; um deslize com dois dedos que não seja uma das Tarefas rápidas as encerra, como fazem os outros gestos. Veja [](#gestures-two-finger-swipes).

#### Tratar no SandFly os deslizes com dois dedos {#gestures-two-finger-swipes}

Com **Tratar no SandFly os deslizes com dois dedos** desativado, os deslizes com dois dedos vão para o app, que rola com eles, e os quatro deslizes com dois dedos da tela **Gestos** mostram "não personalizável", exceto enquanto as Tarefas rápidas com um deslize de dois dedos estão ativadas; veja [](#gestures-quick-tasks). Com ele ativado, os deslizes com dois dedos executam os comandos atribuídos a eles, e os gestos de **Dois dedos em ângulo** ficam disponíveis. Nas páginas da tela inicial, **Rolar para a esquerda** e **Rolar para a direita** enviam um arremesso com um dedo ao app da tela inicial, que move a página mais rápido. Este ajuste exige Android 11 ou posterior.

Cada perfil de gestos, cada app em **Gestos em apps** e cada regra de **Gestos em itens** também tem **Tratar no SandFly os deslizes com dois dedos**, que começa como está na tela **Gestos**. O SandFly decide quando cada toque começa: entre o perfil de gestos em uso, uma regra cuja condição o item em foco atende e o app mostrado, na ordem de **Ordem dos gestos**, decide o primeiro cujo interruptor esteja definido de forma diferente da tela **Gestos**; veja [](#gestures-order). A tela de um perfil, app ou regra lista os deslizes com dois dedos e os gestos de **Dois dedos em ângulo** enquanto o interruptor dela está ativado. Esses interruptores exigem o reconhecimento de gestos pelo SandFly; veja [](#gestures-recognition). Com o reconhecimento de gestos do Android, o interruptor da tela **Gestos** vale em todo lugar.

Na tela de bloqueio e na tela inicial, os comandos de rolagem enviam deslizes, qualquer que seja o gesto que os execute. O gesto de **Rolar para cima** envia um deslize para cima, que desbloqueia o celular ou mostra o PIN, o padrão ou a senha, ou abre a lista de apps. Na tela inicial, o gesto de **Rolar para baixo** envia um deslize para baixo, que abre o painel de notificações quando o app da tela inicial faz isso, e **Rolar para a esquerda** e **Rolar para a direita** enviam um deslize na tela quando não há mais página para onde rolar, como a página à esquerda da primeira página no One UI Home. **Rolar para a frente** e **Rolar para trás** em um deslize reto fazem o mesmo que o comando de rolagem da direção desse deslize, como **Rolar para cima** no deslize para cima com três dedos do layout de gestos do VoiceOver. As listas do app da tela inicial, como a lista de apps, a lista de widgets e os ajustes, rolam como em outros apps, e o mesmo vale para uma lista na tela de bloqueio, como as notificações, até chegar ao fim.

#### Ajustes de tempo {#gestures-timing}

- **Tempo entre toques com um dedo**: quanto tempo o SandFly espera por outro toque antes de decidir que um gesto de toque com um dedo terminou, de 0,1 a 2 segundos. O padrão é 0,25 segundo. Um tempo menor faz os toques duplos com um dedo responderem mais rápido, mas um toque duplo lento pode então contar como dois toques. Com um tempo maior, dois toques em um item dentro desse tempo o ativam, e os toques em cantos e os toques únicos com vários dedos esperam mais. Com um tempo maior que 0,3 segundo, um toque único foca o item sob o dedo 0,25 segundo depois que o dedo se levanta, e um segundo toque dentro do tempo ainda ativa esse item. Toques com dois ou mais dedos sempre permitem pelo menos 0,25 segundo entre os toques.
- **Toque mais longo com um dedo**: quanto tempo o dedo pode ficar apoiado em cada toque de um toque duplo, um toque triplo ou um toque duplo seguido de segurar com um dedo: **Padrão do sistema**, 0,15, 0,2 ou 0,25 segundo. O padrão, **Padrão do sistema**, é o tempo limite de toque do Android, 0,1 segundo na maioria dos celulares. Um toque em que o dedo fica apoiado por mais tempo não é um toque, e por isso um toque duplo com ele não faz nada. Escolha um tempo maior se o treinador de gestos disser que o dedo fica apoiado por tempo demais em um toque. Com um tempo maior, um dedo parado inicia a exploração por toque só depois desse tempo, exceto no teclado.
- **Tempo para segurar após deslizar**: quanto tempo o dedo fica parado após um deslize, para um gesto de deslizar e segurar, de 0,1 a 0,5 segundo. O padrão é 0,25 segundo. Veja [](#gestures-swipe-and-hold).
- **Executar deslizar e segurar depois de levantar o dedo**: os gestos de deslizar e segurar são executados quando o dedo se levanta, e não quando o tempo para segurar termina. Vem desativado por padrão. Veja [](#gestures-swipe-and-hold).
- **Explorar depois de gestos executados antes de levantar o dedo**: mover o dedo depois que um gesto é executado antes de o dedo se levantar explora a tela. Vem ativado por padrão. Veja [](#gestures-swipe-and-hold).
- **Tempo para segurar após tocar**: quanto tempo o último toque de um gesto de tocar e segurar, como o toque duplo seguido de segurar com um dedo que toca e segura o item em foco, **Tocar duas vezes com dois dedos e pressionar** ou um toque duplo seguido de segurar em um canto, fica apoiado antes de o gesto ser executado, de 0,2 a 2 segundos. O padrão, **Padrão do sistema**, é o atraso de tocar e segurar do Android. Segurar com 2, 3 ou 4 dedos dura pelo menos 0,25, 0,35 ou 0,45 segundo. Segurar 2 dedos por 5 segundos para desativar o SandFly não muda.
- **Tocar duas vezes e manter a tela pressionada**: o que um toque duplo seguido de segurar com um dedo faz. **Toque longo e arrastar**, o padrão, mantém um toque no item em foco enquanto o dedo ficar apoiado, de modo que mover o dedo arrasta o item. **Comando atribuído** executa o comando do gesto, **Tocar e segurar**, que faz um toque longo no item sem arrastar. Enquanto o controle remoto passa a entrada ao outro celular no modo comandos ou no modo tela, um toque duplo seguido de segurar sempre executa o comando.
- **Tempo de início do gesto**: quanto tempo um deslize com um dedo pode levar para percorrer o primeiro centímetro, ou 8,5 mm em relógios, antes de o toque virar exploração por toque, de 0,15 a 2 segundos. O padrão é 0,15 segundo. Escolha um tempo maior se deslizes lentos iniciarem a exploração por toque.
- **Tempo entre deslizes em dois movimentos**: quanto tempo depois de um deslize o segundo deslize de um deslize em dois movimentos pode começar: **Desativado**, 0,25, 0,5, 1, 1,5 ou 2 segundos. O padrão é **Desativado**, que desativa os deslizes em dois movimentos e oculta as categorias deles. Veja [](#gestures-two-stroke).

Estes ajustes exigem o reconhecimento de gestos pelo SandFly; veja [](#gestures-recognition). **Tempo para segurar após deslizar**, **Executar deslizar e segurar depois de levantar o dedo**, **Explorar depois de gestos executados antes de levantar o dedo**, **Tempo para segurar após tocar**, **Tocar duas vezes e manter a tela pressionada** e **Tempo entre deslizes em dois movimentos** não existem em relógios.

#### Reconhecer deslizes antes de levantar o dedo {#gestures-swipes-before-lift}

Com **Reconhecer deslizes antes de levantar o dedo** ativado, um deslize com um dedo executa o comando assim que o dedo se move 1 cm, antes de você levantá-lo. Os gestos de vai-e-vem e de ângulo começam como um deslize simples, e por isso este ajuste desativa e oculta as categorias **Gesto de vai-e-vem com um dedo**, **Um dedo em ângulo**, **Deslizes em três partes** e **Dois dedos em ângulo** e as categorias de deslizes em dois movimentos com deslizes de vai-e-vem e de ângulo. Um deslize ainda espera o dedo ser levantado quando o deslizar e segurar da direção dele tem um comando, ou quando um gesto de borda ainda é possível. Vem desativado por padrão.

Com ele desativado, um deslize também executa antes de o dedo ser levantado quando nenhum gesto que começa na direção dele tem um comando: nenhum gesto de vai-e-vem ou de ângulo, nenhum deslizar e segurar de qualquer um dos dois, e nenhum deslize em três partes. Com **Gestos do SandFly**, os gestos de vai-e-vem têm comandos; com **Gestos do VoiceOver**, nenhum desses gestos tem.

Cada perfil de gestos pode ativar ou desativar este ajuste para si; veja [](#gestures-profiles). Não existe em relógios.

#### Usar gestos de navegação do Android {#gestures-android-navigation}

Com **Usar gestos de navegação do Android** ativado, os toques que começam nas áreas de navegação por gestos do Android, nas bordas inferior, esquerda e direita da tela, vão para o Android sem exploração por toque. Os gestos de navegação do Android então funcionam em todos os apps, inclusive no SandFly: deslize para cima a partir da borda inferior para **Início**, deslize para cima a partir da borda inferior e segure para **Apps recentes**, e deslize para dentro a partir da borda esquerda ou direita para **Voltar**. Um toque nessas áreas pode ativar o que está sob o dedo sem focá-lo antes. O Android define o tamanho das áreas.

O ajuste desativa e oculta as categorias **Bordas** e **Cantos**, e os grupos de bordas e de cantos do treinador de gestos. Ele vale seja qual for o modo de navegação que o Android usa; com a navegação por três botões, os toques na barra de navegação vão para o Android sem exploração por toque. Vem desativado por padrão. Exige Android 11 ou posterior. Não existe em relógios nem em TVs.

#### Espelhar gestos em idiomas da direita para a esquerda {#gestures-mirror-rtl}

Em um idioma que se escreve da direita para a esquerda, como hebraico ou árabe, o SandFly espelha os gestos assim como a tela é espelhada: deslizar para a esquerda executa o comando de **Deslizar para a direita** na tela **Gestos**, deslizar para a direita executa o de **Deslizar para a esquerda**, e o mesmo vale para deslizar para a esquerda e depois para a direita, deslizar para a direita e depois para a esquerda, e o deslizar e segurar de cada um. Deslizar para a esquerda então aumenta um valor e rola para a frente; veja [](#reading-controls). Desative **Gestos** > **Espelhar gestos em idiomas da direita para a esquerda** para que cada gesto execute o próprio comando, como nos idiomas da esquerda para a direita. Vem ativado por padrão e não muda nada nos idiomas da esquerda para a direita. Não existe em TVs.

### Alterar o que um gesto faz {#gestures-change}

1. Vá para **Gestos**.
2. Ative a categoria do gesto, como **Três dedos**, para expandi-la.
3. Ative o gesto. Uma lista de comandos abre.
4. Escolha um comando. **Não atribuído** faz com que o gesto não execute nada.

O campo **Pesquisar**, no topo, encontra comandos pelo nome ou pela categoria; ao escolher um, ele é atribuído. A lista começa com **Testar gesto** e **Não atribuído**, seguidos das categorias de comandos. **Testar gesto** abre o treinador de gestos no exercício do gesto; Voltar retorna à lista. Ele só aparece para gestos para os quais o treinador tem um exercício com os ajustes em uso; veja [](#gestures-trainer). As listas de comandos dos perfis de gestos, dos apps em **Gestos em apps**, das **Tarefas rápidas** e das regras de **Gestos em itens** também começam com **Testar gesto**. Cada categoria fica recolhida quando a lista abre, exceto a que tem o comando que o gesto executa agora, que fica expandida, com o foco nesse comando. Para encontrar um gesto pelo comando que ele executa, use **Pesquisar** no topo da tela **Gestos**.

Você também pode dar um gesto a um comando pela tela **Comandos**; veja [](#commands).

### Redefinir gestos {#gestures-reset}

**Gestos** > **Redefinir configurações de gestos** restaura todos os gestos do layout de gestos em uso para o comando padrão, depois do diálogo **Redefinir gestos?**. Escolha **Redefinir** para confirmar. Os gestos em apps, os perfis de gestos e os outros ajustes da tela não mudam.

### Exportar e importar gestos {#gestures-files}

**Gestos** > **Exportar para arquivo** salva todos os gestos do layout de gestos em uso em um arquivo de itens, como um perfil de gestos com o nome do layout, como **Gestos do SandFly**. Todos os gestos do arquivo têm o comando, e por isso o arquivo pode ser compartilhado ou importado como perfil em **Gestos** > **Perfis de gestos**.

**Gestos** > **Importar de arquivo** abre o diálogo **Substituir gestos?**. Escolha **Importar de arquivo** e depois escolha o arquivo. Os gestos do primeiro perfil de gestos do arquivo substituem os do layout de gestos em uso. Os gestos que o arquivo omite, ou define como **Padrão**, não mudam. Os outros perfis de gestos do arquivo não são importados; os outros itens, como macros, são. Veja [](#profiles-item-files).

### Gestos em apps {#gestures-in-apps}

Um gesto ou atalho de teclado pode executar um comando diferente em um app, enquanto esse app está na frente. No painel de notificações, nas configurações rápidas e na tela de bloqueio, valem os gestos do app System UI. A ampliação e outras janelas do System UI sobre um app que não recebem entrada deixam esse app na frente.

Para adicionar gestos a um app:

1. Vá para **Gestos** > **Gestos em apps**.
2. Escolha **Adicionar app** e escolha o app.
3. Altere os gestos que quiser, como na tela **Gestos**. Os gestos ficam nas categorias da tela **Gestos**, recolhidas toda vez que a tela abre. **Fazer gesto**, no topo da tela do app, abre a lista de comandos do gesto que você fizer; veja [](#gestures-perform).

Cada gesto na tela do app é **Padrão** no início e executa o comando dele na tela **Gestos**. Um gesto definido com um comando executa esse comando no app; **Não atribuído** faz com que ele não execute nada no app. A lista de comandos tem **Padrão** em primeiro lugar, que tira o gesto do app. A tela do app também tem **Executar deslizar e segurar depois de levantar o dedo** e **Explorar depois de gestos executados antes de levantar o dedo**, para os gestos dele, veja [](#gestures-swipe-and-hold), e **Tratar no SandFly os deslizes com dois dedos** para o app, veja [](#gestures-two-finger-swipes). Em **Atalhos do teclado**, **Adicionar atalho do teclado** grava teclas para o app da mesma forma; veja [](#keyboards). **Remover app** remove todos os gestos e atalhos de teclado do app, depois de você confirmar quando há mais de um.

O comando **Gestos para este app** abre a tela do app que está na frente, para que você possa adicionar um gesto enquanto usa o app.

A categoria **Macros** da tela de um app lista as macros que executam somente nesse app; veja [](#macros). **Adicionar macro** pede um nome, cria uma macro que executa somente no app, adiciona o app a **Gestos em apps** e abre a tela da macro. Cada macro abre a tela dela e mostra os gestos e atalhos de teclado que a executam enquanto o app está na frente: os da tela do app e os definidos em outros lugares que o app não altera. Defina os gestos de uma macro em **Gestos e atalho do teclado** na tela da macro; veja [](#commands-assign). **Remover app** não exclui as macros do app.

**Exportar para arquivo** e **Importar de arquivo** salvam os gestos dos apps em um arquivo e os leem de volta; veja [](#api-item-files). **Diretório do SandFly** lista os gestos e atalhos de teclado de apps que usuários do SandFly enviaram; na tela de um app, os desse app. **Enviar ao diretório do SandFly**, na tela de um app, envia os gestos e atalhos de teclado dele, com as macros que executam. Veja [](#profiles-item-directory). Por padrão, os perfis de gestos, os scripts e os gestos em itens têm prioridade sobre os gestos em apps; veja [](#gestures-order).

### Gestos em itens {#gestures-on-items}

Um gesto pode executar um comando diferente enquanto o item em foco atende a uma condição, como um botão com um ID de recurso, os itens de uma lista em um app ou os itens do painel de notificações. Cada regra de **Gestos** > **Gestos em itens** tem uma condição, **Aplica-se quando**, e gestos que executam outros comandos enquanto ela é atendida. Um gesto que nenhuma regra para o item em foco tem executa o que executa no app ou na tela **Gestos**. Por padrão, os perfis de gestos e os scripts têm prioridade sobre as regras; veja [](#gestures-order).

Para adicionar uma regra para um item:

1. Mova o foco para o item.
2. Execute o comando **Gestos para este item**, ou abra o menu do SandFly e escolha **Gestos para este item**. Ele vem desativado no menu do SandFly por padrão; veja [](#commands-edit-menu).
3. A tela da regra abre, com o nome da descrição, do texto ou do ID de recurso do item. Se já existe uma regra com a mesma condição, a tela dela abre no lugar de uma nova.
4. Em **Gestos**, escolha **Adicionar gesto**, depois escolha uma categoria da tela **Gestos** e um gesto nela, ou escolha **Fazer gesto** e faça o gesto. Veja [](#gestures-perform).
5. Escolha uma categoria de comandos e depois um comando. **Não atribuído** faz com que o gesto não execute nada no item. **Testar gesto**, no topo, abre o treinador de gestos no exercício do gesto; Voltar retorna à lista.

A condição da nova regra tem estes testes:

- **App em primeiro plano**, com o app do item, quando o item está na janela de um app. Os itens do painel de notificações, da barra de status e da barra de navegação estão em janelas do System UI e não recebem esse teste.
- **Item focado**, com o ID de recurso do item como uma expressão regular que corresponde apenas a esse ID. Um item sem ID de recurso recebe a descrição dele, ou então o texto, no lugar do ID.
- **Foco dentro de um item**, com o ID de recurso da lista em que o item está, quando ele está em uma lista com um ID de recurso.

Para adicionar uma regra sem um item, vá para **Gestos** > **Gestos em itens**, escolha **Adicionar regra** e digite um nome, ou deixe o nome sugerido. Depois escolha **Aplica-se quando** e adicione testes.

A tela de uma regra tem:

- **Aplica-se quando**: a condição. Os testes dela podem ser **Item focado**, **Foco dentro de um item**, **App em primeiro plano**, **Teclado visível** e **Tela bloqueada**, e são adicionados e alterados como em macros. Veja [](#macros-conditions). Uma regra sem testes não se aplica a lugar nenhum.
- **Renomear**, **Mover para cima**, **Mover para baixo** e **Excluir regra**.
- **Executar deslizar e segurar depois de levantar o dedo** e **Explorar depois de gestos executados antes de levantar o dedo**, para os gestos da regra. Veja [](#gestures-swipe-and-hold).
- **Tratar no SandFly os deslizes com dois dedos** enquanto a condição é atendida. Veja [](#gestures-two-finger-swipes).
- **Gestos**: **Adicionar gesto** e cada gesto da regra com o comando dele. Ative um gesto para ver **Escolher comando** e **Remover**.

Pode haver até 100 regras. Quando mais de uma regra para o item em foco tem um gesto, vale a regra que está mais acima na lista. Para achar os IDs de recurso de um item e dos itens ao redor dele, use **Inspecionar item em foco**; veja [](#macros-inspect). Para limitar uma regra de um botão da barra de navegação à barra de navegação, adicione **Foco dentro de um item** com o ID de recurso da barra, em **Corresponder em** > **ID do recurso**.

### Perfis de gestos {#gestures-profiles}

Um perfil de gestos é um conjunto de gestos que executam outros comandos enquanto o perfil está em uso. **Padrão** é nenhum perfil.

O SandFly vem com três perfis de gestos, **Navegar por texto**, **Navegação por objetos** e **Controles de leitura**, exceto em relógios e TVs. Você pode alterá-los ou excluí-los; o SandFly não adiciona de novo os que foram excluídos. Os três vêm com **Reconhecer deslizes antes de levantar o dedo** desativado.

| Gesto | Navegar por texto | Navegação por objetos | Controles de leitura |
| --- | --- | --- | --- |
| Deslizar para a direita ou para a esquerda | Próximo ou anterior caractere | Navegar para o primeiro objeto contido, ou para o objeto que o contém | Mover o controle de leitura para baixo ou para frente, ou para cima ou para trás |
| Deslizar para baixo ou para cima | Próxima ou anterior linha | Navegar para o próximo ou anterior objeto | Próximo controle de leitura ou controle de leitura anterior |
| Deslizar para a direita e depois para a esquerda, ou para a esquerda e depois para a direita | Próxima ou anterior palavra | Padrão | Padrão |
| Deslizar para a direita e depois para baixo, ou para a esquerda e depois para cima | Próximo ou anterior parágrafo | Padrão | Padrão |
| Deslizar para cima e depois para baixo, ou para baixo e depois para cima | Início ou fim do texto | Padrão | Padrão |
| Deslizar para cima e depois para a direita | Iniciar ou encerrar o modo de seleção | Padrão | Padrão |
| Deslizar para a direita e depois para cima | Copiar | Padrão | Padrão |
| Deslizar para a esquerda e depois para baixo | Usar o perfil de gestos Padrão | Usar o perfil de gestos Padrão | Usar o perfil de gestos Padrão |

Com **Controles de leitura**, deslize para baixo ou para cima para selecionar um controle de leitura, como **Caracteres** ou **Velocidade da fala**, e depois deslize para a direita ou para a esquerda para mover por ele ou alterá-lo. Um deslize para a direita aumenta um valor e um deslize para a esquerda o diminui; veja [](#reading-controls). Para mover por item neste perfil, adicione **Navegação padrão** aos controles de leitura; veja [](#reading-kinds).

Em um perfil de gestos, os comandos que se movem por caractere, palavra, linha, frase ou parágrafo ficam no item em foco: depois do início ou do fim do texto dele, cada deslize toca o som **Ação concluída ou fim alcançado**. Para ir a outro item, use outro perfil de gestos ou toque na tela. O texto pelo qual o SandFly não consegue se mover passa para o próximo ou anterior item, como nos controles de leitura.

Para adicionar um perfil de gestos:

1. Vá para **Gestos** > **Perfis de gestos**.
2. Escolha **Adicionar perfil de gestos** e digite um nome, ou deixe o nome sugerido.
3. Abra o perfil e altere os gestos que quiser, como na tela **Gestos**. **Fazer gesto**, no topo da tela do perfil, abre a lista de comandos do gesto que você fizer; veja [](#gestures-perform).

Cada gesto de um perfil é **Padrão** no início e executa o que executaria sem o perfil: o comando dele na tela **Gestos**, em **Gestos em apps**, em **Gestos em itens** ou em um script. Um gesto definido com um comando executa esse comando, por padrão antes dos scripts, dos gestos em itens e dos gestos em apps; veja [](#gestures-order). A lista de comandos tem **Padrão** em primeiro lugar.

A tela **Perfis de gestos** também tem **Importar de arquivo**, **Exportar para arquivo**, que salva todos os perfis, e **Diretório do SandFly**, com perfis de gestos que usuários do SandFly enviaram. Veja [](#profiles-item-files). A tela de um perfil também tem **Renomear**, **Mover para cima**, **Mover para baixo**, **Exportar para arquivo**, **Enviar ao diretório do SandFly** e **Excluir perfil de gestos**, e os próprios interruptores **Reconhecer deslizes antes de levantar o dedo**, **Executar deslizar e segurar depois de levantar o dedo**, **Explorar depois de gestos executados antes de levantar o dedo** e **Tratar no SandFly os deslizes com dois dedos**, que acompanham a tela **Gestos** até você alterá-los.

Para alterar o perfil em uso:

- **Gestos** > **Perfis de gestos** > **Perfil de gestos em uso**.
- O item **Perfil de gestos** do menu do SandFly e o controle de leitura **Perfil de gestos**, mostrado enquanto existe um perfil. O controle de leitura vem desativado por padrão.
- Os comandos **Escolher perfil de gestos**, **Próximo perfil de gestos** e **Perfil de gestos anterior**, e **Usar o perfil de gestos** para cada perfil e para **Padrão**. Você pode atribuí-los a gestos, inclusive a gestos de um perfil, e a atalhos de teclado.

O SandFly fala o nome do perfil quando ele muda. Próximo e anterior passam por **Padrão** e depois pelos perfis, na ordem da tela **Perfis de gestos**. Os perfis não alteram os gestos de impressão digital nem os atalhos de teclado. Os perfis de configurações, que alteram outros ajustes, são descritos em [](#profiles).

### Ordem dos gestos {#gestures-order}

Quando mais de um entre o perfil de gestos em uso, um script em execução, **Gestos em itens** e **Gestos em apps** dá um comando a um gesto, o primeiro deles em **Gestos** > **Ordem dos gestos** o executa. A tela **Gestos** vem depois de todos eles. A ordem padrão é **Perfis de gestos**, **Scripts**, **Gestos em itens**, **Gestos em apps**.

Cada item tem **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim** e **Mover antes de…**, e pode ser arrastado. O gesto atribuído a **Ativar ou desativar todos os scripts** não é dado aos scripts.

### Listar gestos {#gestures-list}

O comando **Listar gestos** abre uma lista dos gestos que executam um comando, pelas categorias da tela **Gestos**, cada um com o comando, como "Deslizar para cima e depois para a direita: Ler desde o início". Com um perfil de gestos em uso, os gestos do perfil substituem os da tela **Gestos**, e o título da lista nomeia o perfil. O comando **Listar gestos neste app** lista apenas os gestos do app que está na frente em **Gestos em apps**, inclusive os gestos definidos como **Não atribuído**; quando o app não tem nenhum, o SandFly diz "Nenhum gesto neste app". Ative um gesto em qualquer uma das listas para fechar a lista e executar o comando dele no app. Os dois comandos ficam na categoria **SandFly** e não têm gesto por padrão.

### Atalhos de apps {#gestures-app-shortcuts}

A categoria de comandos **Atalhos de apps** lista os atalhos que aparecem ao tocar e segurar o ícone de um app na tela inicial, como uma nova mensagem, e os atalhos que você adiciona na tela **Atalhos de apps**. Os atalhos que um app adiciona enquanto está em execução, como conversas recentes, e os atalhos que só o app da tela inicial pode abrir são listados apenas a partir do Android 12, com o Shizuku iniciado por adb ou depuração sem fio, ou com root. A lista de comandos os lê toda vez que abre. Você pode atribuí-los a gestos, menus de borda e atalhos de teclado.

Para adicionar um atalho que um app cria para a tela inicial, como um contato ou uma macro de outro app:

1. Vá para **Gestos** > **Atalhos de apps**.
2. Escolha **Adicionar atalho de app** e escolha o tipo de atalho.
3. Conclua a tela que o app abre.

O atalho é adicionado à lista, onde você pode renomeá-lo ou excluí-lo. Veja [](#commands) para os comandos que abrem apps e atalhos.

### Praticar gestos {#gestures-practice}

**Gestos** > **Praticar gestos** abre uma página em que você pode experimentar qualquer gesto. O SandFly diz o que o gesto faz, em vez de executá-lo. O comando **Praticar gestos** abre a mesma página.

### Treinador de gestos {#gestures-trainer}

**Gestos** > **Treinador de gestos** e **Ajuda e feedback** > **Treinador de gestos** medem os gestos em relação aos limites que o SandFly usa com os seus ajustes. Exige Android 13 ou posterior e não existe em relógios nem em TVs.

1. Escolha um grupo, como **Um dedo**, **Menus de borda** ou **Toque na parte de trás**.
2. Leia a descrição do gesto e escolha **Iniciar**.
3. Faça o gesto 3 vezes. O resultado de cada tentativa é falado.

Enquanto as tentativas são feitas, cada toque é uma tentativa, e os gestos não executam comandos. Um toque que o Android cancela antes de o dedo se levantar, como o Android faz com um toque que considera de palma da mão, não é um gesto, e o resultado da tentativa diz isso. Depois da última tentativa, a tela lista as medições de cada tentativa, o que alterar e os ajustes que mudam os limites, com um botão para cada um. **Repetir** refaz as tentativas, **Próximo exercício** vai para o próximo gesto e **Conteúdo** lista os exercícios do grupo.

**Estatísticas**, nos resultados e na lista de grupos, lista as tentativas feitas desde que o treinador abriu, por tipo de gesto e número de dedos: o número de tentativas e de tentativas reconhecidas, e o menor tempo, a mediana e o maior tempo desde o primeiro dedo tocar a tela até o último se levantar. Para gestos de vários toques, como um toque duplo, ela também informa o tempo de cada toque. As estatísticas são apagadas quando o treinador fecha.

**Segurar e depois fazer um gesto** tem um exercício para cada gesto de segurar com o dedo apoiado em qualquer lugar. **Segurar em uma metade ou em um quadrante e depois fazer um gesto** tem um exercício para cada metade e cada quadrante da tela: um toque com um dedo enquanto o dedo está segurado ali. **Testar gesto**, para um gesto de segurar em uma metade ou em um quadrante, abre esse grupo com o gesto no lugar do toque da metade ou do quadrante dele. No treinador, o SandFly reconhece sem comando o gesto de segurar do exercício. Os resultados dizem quando os outros dedos tocaram a tela cedo demais depois do dedo que segura, quando o dedo que segura se levantou antes de os outros dedos terminarem e quando ele estava em outra metade ou em outro quadrante.

Um grupo omite os gestos que os seus ajustes desativam e diz qual ajuste. O grupo **Menus de borda** pratica os menus de borda da esquerda e da direita. Uma borda sem menu de borda é praticada com itens de exemplo, que não executam comandos. Um menu de borda com **Deslizar para dentro a partir da borda** ativado é praticado deslizando para dentro a partir da borda, e **Deslizes a partir das bordas** omite os deslizes para dentro a partir dessa borda.
