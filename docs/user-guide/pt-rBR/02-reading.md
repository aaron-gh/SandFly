## Explorar e ler a tela {#reading}

O SandFly lê o item que tem o foco do SandFly. Você move o foco tocando na tela, deslizando, com um teclado ou com uma linha braille, e o SandFly lê cada item para o qual o foco vai. Este capítulo descreve como se mover pela tela, ler o texto em partes, ler continuamente e rolar, e lista os ajustes da tela **Navegação**.

Os gestos deste capítulo são os do layout de gestos padrão, **Gestos do SandFly**. Com **Gestos** > **Layout de gestos** definido como **Gestos do VoiceOver**, alguns gestos são diferentes. Para todos os gestos padrão, consulte [](#appendix-gestures). Para mudar os gestos, consulte [](#gestures).

### Foco do SandFly {#reading-focus}

O foco do SandFly é o item que o SandFly lê e no qual age. Um retângulo na tela mostra onde ele está; para mudar a aparência dele, consulte [](#display).

O foco do SandFly é separado do foco de entrada, o item que recebe o que você digita em um teclado. Campos de edição e alguns conteúdos da web podem ter o foco de entrada enquanto o foco do SandFly está em outro lugar.

Um item pode ser um botão, uma linha de texto, uma linha de lista, uma imagem ou qualquer outra coisa que um app mostre. Os apps decidem como as telas deles são divididas em itens. Quando um item contém outro texto, o SandFly lê tudo como um único item, a menos que **Navegação** > **Focar no texto dentro dos itens separadamente** esteja definido com uma opção diferente de **Desativado**. Botões sem etiqueta dentro de um item são ignorados, a menos que **Navegação** > **Focar em botões sem etiqueta dentro dos itens** esteja ativado. Consulte [](#reading-navigation-settings).

Um item que é mais alto que a tela, contém títulos e não tem texto, estado nem ações próprios, como uma resposta longa no ChatGPT, é lido como um documento: os títulos e parágrafos dele recebem o foco na ordem em que estão no item. Ativar um parágrafo ativa o item.

### Explorar por toque {#reading-explore}

Toque na tela e mova o dedo. O SandFly foca e lê o item sob o seu dedo. Quando o dedo passa por uma parte vazia da tela, o SandFly toca um som.

O SandFly espera um curto tempo depois que você toca na tela, para distinguir um gesto de um toque, antes de focar o item sob o seu dedo. Para mudar essa espera, vá para **Toque** > **Atraso do foco**. O padrão é 0,1 segundo. Os ajustes de toque são descritos em [](#touch).

- Tocar entre os ícones da tela inicial não lê a página, como "Tela inicial 1 de 2". Deslizar ainda chega a ela.
- Uma janela de imagem em imagem, como um vídeo que toca sobre a tela inicial, é um único item, com o nome do app e "imagem em imagem". Os controles da janela são ações desse item. O toque ainda chega a cada controle.

### Mover entre itens {#reading-move}

- Para ir para o próximo item, deslize para a direita.
- Para ir para o item anterior, deslize para a esquerda.

Os itens são lidos na ordem que o app define, que geralmente é do canto superior esquerdo ao canto inferior direito. Quando o próximo item de uma lista está fora da tela, o SandFly rola a lista. Consulte [](#reading-scroll).

Os deslizes não passam para a barra de status nem para a barra de navegação. Você chega a elas por toque ou com o controle de leitura **Janelas**. Os deslizes feitos a partir do app não passam para o teclado na tela; consulte [](#typing).

No fim da tela, um deslize além do último item para ali e toca um som. O deslize seguinte vai para o primeiro item. Para mudar isso, consulte [](#reading-wrap).

Estes comandos vão para as extremidades da tela. Eles não têm gesto por padrão:

- **Focar no primeiro item na tela**
- **Focar no último item na tela**

Para atribuir um gesto ou atalho de teclado a um comando, consulte [](#commands).

#### Navegação circular {#reading-wrap}

Com **Navegação** > **Navegação circular** ativada, que é o padrão, um deslize além do último item vai para o primeiro item, e um deslize além do primeiro item vai para o último. O item é lido com o som **Navegação circular**. Consulte [](#sound-navigation-sounds).

- **Navegação** > **Parar no último item antes da navegação circular**: O primeiro deslize além do último ou do primeiro item para ali com o som de fim, e só o deslize seguinte volta ao outro extremo. Ativado por padrão. Não tem efeito enquanto **Navegação circular** está desativada.
- Com **Navegação circular** desativada, cada deslize ou pressionamento de tecla além do primeiro ou do último item lê o item de novo com o som de fim. Mover por título, link ou controle nos apps também para nas extremidades. As páginas da web ainda podem dar a volta por conta própria.

**Navegação circular** também é um controle de leitura, que você pode adicionar na tela **Controles de leitura** para ativar ou desativar a navegação circular com um deslize para cima ou para baixo. Consulte [](#reading-controls).

**Navegação** > **Navegação circular nos controles de leitura** define se os controles de leitura que percorrem uma lista de valores, como **Motor de fala**, **Dispositivo de saída de áudio**, **Ações**, **Endereços e números** ou **Modo de som**, voltam do último valor para o primeiro. Quando está desativada, deslizar além do primeiro ou do último valor lê o valor de novo com o som de fim. Até você mudá-la, ela acompanha **Navegação circular**, para que itens e valores possam dar a volta de modos diferentes depois que você a definir.

### Ativar um item {#reading-activate}

- Para ativar o item em foco, toque duas vezes em qualquer lugar da tela. Esse é o comando **Ativar**.
- Para tocar e segurar o item em foco, como faz um toque longo, toque duas vezes e segure. Esse é o comando **Tocar e segurar**.

Tocar duas vezes e segurar mantém um toque no item enquanto o dedo ficar na tela. **Tocar e segurar** executado a partir de outro gesto, de uma tecla ou de um menu faz um toque longo no item, exceto em um item do app da tela inicial, em que mantém um toque no item durante o tempo do toque longo, para que as ações rápidas do app continuem abertas.

Quando o controle de leitura **Ações** está selecionado, um toque duplo executa a ação escolhida nele. Consulte [](#reading-controls).

Com **Digitação** > **Tocar duas vezes move o cursor para o início ou o fim** ativado, um toque duplo no campo de edição em que você está digitando move o cursor para o início ou o fim do texto. Consulte [](#typing-double-tap-cursor).

**Ativar** faz o que um toque duplo faz em todos esses casos, seja qual for o gesto, atalho de teclado, comando de voz, linha braille ou script que o execute.

**Ativar com um toque**, um comando sem gesto por padrão, toca no meio do item em foco na tela, para itens que respondem apenas a um dedo na tela. Ele exige o Android 11 ou posterior; caso contrário, o item é ativado como de costume.

Para ativar itens ao levantar o dedo ou com um único toque, consulte [](#touch).

### Controles de leitura {#reading-controls}

Um controle de leitura define o que um deslize para cima ou para baixo faz. A maioria dos controles de leitura move por um tipo de item ou parte do texto, como **Títulos** ou **Palavras**. Outros mudam um ajuste, como **Velocidade da fala**.

- Para selecionar o próximo controle de leitura, deslize para baixo e depois para cima, deslize para a direita ou para baixo com três dedos, ou gire dois dedos no sentido horário.
- Para selecionar o controle de leitura anterior, deslize para cima e depois para baixo, deslize para a esquerda ou para cima com três dedos, ou gire dois dedos no sentido anti-horário.
- Para selecionar o primeiro controle de leitura da lista em uso, atribua um gesto ou atalho de teclado a **Primeiro controle de leitura**. Ele não tem nenhum por padrão.
- Para mover pelo controle de leitura selecionado, deslize para baixo para avançar e deslize para cima para voltar. Esses são os comandos **Mover o controle de leitura para baixo ou para frente** e **Mover o controle de leitura para cima ou para trás**.
- Com o perfil de gestos **Controles de leitura**, deslizar para baixo e para cima seleciona o próximo controle de leitura e o anterior, e deslizar para a direita e para a esquerda move por ele. Consulte [](#gestures-profiles).
- Nos controles de leitura que mudam um valor, como **Ajuste o controle deslizante**, **Ajuste o valor** e **Velocidade da fala**, a direção do deslize define a mudança, seja qual for dos dois comandos que o deslize execute: um deslize para cima ou para a direita aumenta o valor, e um deslize para baixo ou para a esquerda o diminui. Isso vale para deslizes retos com um a quatro dedos. Em um idioma que se escreve da direita para a esquerda, um deslize para a esquerda aumenta o valor e um deslize para a direita o diminui, a menos que **Gestos** > **Espelhar gestos em idiomas da direita para a esquerda** esteja desativado. Com outros gestos, atalhos de teclado e comandos da linha braille, **Mover o controle de leitura para cima ou para trás** aumenta o valor e **Mover o controle de leitura para baixo ou para frente** o diminui.
- O controle de leitura **Rolar** também segue a direção de um deslize reto: um deslize para cima ou para a direita rola para a frente, e um deslize para baixo ou para a esquerda rola para trás. Em um idioma que se escreve da direita para a esquerda, um deslize para a esquerda rola para a frente e um deslize para a direita rola para trás, a menos que **Espelhar gestos em idiomas da direita para a esquerda** esteja desativado. Com outros gestos, atalhos de teclado e comandos da linha braille, **Mover o controle de leitura para cima ou para trás** rola para a frente e **Mover o controle de leitura para baixo ou para frente** rola para trás.

O SandFly lê o nome de cada controle de leitura quando você o seleciona. Deslizar para a direita e para a esquerda move por item, seja qual for o controle de leitura selecionado, exceto com **Linhas e colunas** em uma tabela.

Os controles de leitura que servem apenas para alguns itens, como **Ações** em um item com ações ou **Linhas e colunas** em uma tabela, aparecem na lista somente onde se aplicam. **Controles de leitura** > **Alterar o controle de leitura automaticamente**, ativado por padrão, seleciona esse controle de leitura quando o foco vai para um item que o usa, como **Ações**, **Ajuste o controle deslizante**, **Ajuste o valor** ou **Revisar**, e seleciona de novo o controle de leitura anterior quando o foco sai. Desative para manter o controle de leitura que você selecionou. Em tabelas, **Linhas e colunas** só é selecionado assim com **Navegação** > **Mudar para navegação de tabela em tabelas** ativado.

A tela **Controles de leitura** define quais controles de leitura estão na lista e em que ordem. Ela também tem listas de controles de leitura, controles de leitura personalizados e as letras de **Escrever a letra de um controle de leitura**, um comando que seleciona um controle de leitura pela letra que você escreve na tela, como H para **Títulos**. Eles são descritos em [](#commands).

Por padrão, a lista tem estes controles de leitura de navegação: **Caracteres**, **Palavras**, **Linhas**, **Parágrafos**, **Títulos**, **Links**, **Controles**, **Pesquisa direta** e, em tabelas, **Linhas e colunas**. Você pode adicionar os outros na tela **Controles de leitura**.

#### Ler o texto em partes {#reading-text}

Estes controles de leitura percorrem o texto do item em foco e depois passam para o próximo item ou o anterior:

- **Caracteres**: um caractere por vez.
- **Palavras**: uma palavra por vez.
- **Linhas**: uma linha por vez.
- **Frases**: uma frase por vez. Uma frase termina na pontuação de frase, incluindo 。！？ do chinês, e no fim de uma linha. Em páginas da web, uma frase que continua em outro item, como um link dentro dela, é lida em partes. Não está na lista por padrão e não está disponível no modo de seleção. Os comandos **Próxima frase** e **Frase anterior**, na categoria **Navegar por texto**, movem por frase sem o controle de leitura.
- **Parágrafos**: um parágrafo por vez.

Em um campo de edição que está sendo editado, esses controles de leitura movem o cursor, e os deslizes ficam no campo. Para editar texto, consulte [](#typing). Os gestos de um perfil de gestos, como **Navegar por texto**, também ficam no texto do item em foco. Consulte [](#gestures-profiles).

O SandFly também percorre o texto que um app desenha por conta própria e que não deixa os leitores de telas percorrerem, como as mensagens do Telegram. Nesse texto, uma linha termina em uma quebra de linha.

#### Mover por tipo de item {#reading-kinds}

Estes controles de leitura vão para o próximo item ou o anterior de um tipo. Deslize para baixo para o próximo e deslize para cima para o anterior.

- **Navegação padrão**: um item por vez, como deslizar para a direita e para a esquerda. Não está na lista por padrão.
- **Títulos**, **Links** e **Controles**: títulos, links e itens que você pode usar, como botões e campos de edição. Funcionam em apps e em páginas da web. Com **Links**, um deslize para baixo a partir de um item que tem links vai para o primeiro link dele antes dos itens seguintes.
- **Janelas**: outras janelas na tela, como os controles de volume ou a barra de navegação. Não está na lista por padrão.
- **Contêineres**: sai do contêiner atual para o próximo ou o anterior. Contêineres são listas, grades, áreas de rolagem, barras de ferramentas, barras de abas, barras de navegação, barras de pesquisa e painéis. Uma barra dentro de outra barra, como uma barra de pesquisa em uma barra de ferramentas, conta como uma só. Voltar vai para o início do contêiner anterior, exceto em páginas da web. Não está na lista por padrão.
- **Navegação vertical**: o item abaixo ou acima. Consulte [](#reading-vertical).
- **Marcas**: os itens que você marcou na tela. Consulte [](#reading-place-markers). Não está na lista por padrão.
- **Pesquisa direta**: os resultados da última pesquisa direta. Consulte [](#reading-search).
- **Rolar**: rola a lista para a frente quando você desliza para cima ou para a direita e para trás quando desliza para baixo ou para a esquerda. Quando uma lista não responde à rolagem, o SandFly envia um deslize à lista. Não está na lista por padrão.

Os controles de leitura em **Navegação por elementos** e **Níveis de título** na tela **Controles de leitura**, como **Pontos de referência**, **Botões**, **Editar campos**, **Listas** e **Tabelas**, movem pelos elementos de páginas da web e também funcionam em apps. Consulte [](#web).

**Controles de leitura** > **Links e controles apenas em conteúdo da web**, desativado por padrão, deixa **Links** e **Controles** fora da lista fora de conteúdo da web. Os gestos e atalhos de teclado para o próximo link ou controle e o anterior continuam funcionando em qualquer lugar.

#### Mover por texto ou elemento sem um controle de leitura {#reading-navigation-commands}

Você pode atribuir um gesto ou atalho de teclado para ir para o próximo ou o anterior caractere, palavra, linha, parágrafo, título, link, controle, ponto de referência, botão, caixa de seleção, botão de opção, campo de edição, caixa de combinação, item focalizável, imagem, lista, item de lista, tabela, link visitado, link não visitado ou título de um nível específico. Esses movimentos não mudam o controle de leitura selecionado. Na lista de comandos de um gesto, eles ficam em **Navegar por texto** e **Navegar por elemento**. Consulte [](#gestures).

### Controles deslizantes {#reading-sliders}

**Ajuste o controle deslizante** move um controle deslizante um passo por vez, por deslize, atalho de teclado, comando da linha braille ou teclas de volume com **As teclas de volume ajustam os controles deslizantes** ativado. A tela **Navegação** tem estes ajustes em **Controles deslizantes**:

- **Passo do controle deslizante**: **Como o app define** (o padrão; um controle deslizante padrão do Android move 5% do intervalo), **1%** ou **Menor passo do intervalo**: 1 em um controle deslizante de números inteiros, 1% nos outros controles deslizantes. **1%** e **Menor passo do intervalo** se aplicam a controles deslizantes cujo valor o SandFly consegue definir; os outros controles deslizantes usam o passo do app.
- **Pular passos que não mudam o valor**: depois de um passo que deixa o valor falado igual, o SandFly dá mais passos na mesma direção até o valor mudar, o controle deslizante chegar ao fim do intervalo ou 200 passos serem dados. Um toque ou uma mudança de foco o interrompe. Desativado por padrão.

**Inserir valor**, nas ações de um controle deslizante cujo valor o SandFly consegue definir, abre um campo para um valor entre o menor e o maior valores mostrados. Em um controle deslizante falado como porcentagem, como um controle deslizante de volume falado como 30%, o campo mostra essa porcentagem e aceita uma porcentagem de 0 a 100, como 30 ou 12,5.

### Ler continuamente {#reading-continuous}

O SandFly pode ler todos os itens, um após o outro, e rolar listas no caminho:

- **Ler desde o início**: lê a partir do primeiro item da tela.
- **Ler a partir do item em foco**: lê a partir do item em foco. Está no menu do SandFly por padrão.
- **Ler a partir do item em foco por controle de leitura**: lê a partir do item em foco e depois apenas os itens do controle de leitura selecionado, como cada título ou cada link. Um controle de leitura que não move entre itens de um tipo lê todos os itens.

Esses comandos estão na categoria **Leitura** de comandos e não têm gesto por padrão. Você pode executá-los pelo menu do SandFly, que um toque com três dedos abre, ou atribuí-los a um gesto ou a um atalho de teclado. Consulte [](#commands).

Enquanto o SandFly lê continuamente:

- Deslize para a direita ou para a esquerda para pular para o próximo item ou voltar ao anterior. A leitura continua a partir dali.
- Pressione as teclas de volume para mudar o volume da fala.
- Para parar a leitura, toque na tela ou use outro gesto.

Na primeira vez que você inicia a leitura contínua, o SandFly mostra **Como a leitura contínua funciona**. Para mostrar a mensagem toda vez, selecione **Sempre mostrar esta mensagem**.

O SandFly mantém a tela ligada enquanto lê. Consulte [](#speech-stop).

### Rolar {#reading-scroll}

Deslizar para a direita e para a esquerda rola as listas por si só quando o próximo item está fora da tela. Você também pode rolar por conta própria:

- Para rolar para a frente, deslize para a direita e depois para a esquerda. Esse é o comando **Rolar para a frente**.
- Para rolar para trás, deslize para a esquerda e depois para a direita. Esse é o comando **Rolar para trás**. No alto de uma lista, **Rolar para trás** puxa a lista para baixo, o que a atualiza na maioria dos apps. Puxar exige o Android 13 ou posterior.
- Para rolar o app diretamente, arraste dois dedos na tela, como você arrastaria um dedo sem o SandFly.

No layout de gestos padrão, os deslizes com dois dedos vão para o app e o rolam. Com **Gestos** > **Tratar no SandFly os deslizes com dois dedos** ativado, como no layout de gestos do VoiceOver, os deslizes com dois dedos executam comandos: por padrão **Rolar para cima**, **Rolar para baixo**, **Rolar para a esquerda** e **Rolar para a direita**, que movem o conteúdo na direção do deslize. Eles mudam controles deslizantes, seletores de número, seletores de data e seletores de hora somente quando estes têm o foco. Onde nenhum item da tela rola para os lados, **Rolar para a esquerda** e **Rolar para a direita** enviam um deslize com um dedo ao paginador em volta do item em foco, como as abas de pastas no Solid Explorer. Esses quatro comandos exigem o Android 11 ou posterior e não estão em relógios.

Em uma visualização de PDF que não oferece ações de rolagem, como o visualizador de PDF do Google Drive e de outros apps que usam a biblioteca de visualização de PDF do Android, **Rolar para a frente**, **Rolar para trás**, **Rolar para cima**, **Rolar para baixo**, **Rolar para a esquerda** e **Rolar para a direita** enviam um deslize com um dedo sobre a visualização do PDF: para cima em **Rolar para a frente** e **Rolar para cima**, para baixo em **Rolar para trás** e **Rolar para baixo**, e para a esquerda ou a direita em **Rolar para a esquerda** e **Rolar para a direita**. O deslize cobre a maior parte da visualização, então o documento se move quase uma tela. Isso exige o Android 13 ou posterior.

Quando uma lista que rola para cima e para baixo não se move com **Rolar para a frente** ou **Rolar para trás**, o SandFly envia um deslize para cima ou para baixo sobre a lista, como faz o controle de leitura **Rolar**. Isso não é feito na tela inicial nem na tela de bloqueio e exige o Android 13 ou posterior.

Em um celular, se uma rolagem com dois dedos tira o item em foco da visualização, o SandFly pode mover o foco para um item visível da mesma lista. Quando você executa **Rolar para a frente** ou **Rolar para trás** a partir de um item de lista, o foco se move com a lista.

Quando nada na tela pode rolar desse modo, como no fim de uma lista, **Rolar para a frente**, **Rolar para trás** e esses quatro comandos tocam o som **Ação concluída ou fim alcançado**. No alto de uma lista, **Rolar para trás** e **Rolar para baixo** puxam a lista para baixo, sem som. Em uma linha braille, **Rolar para a frente** e **Rolar para trás** tocam o som **Falha no comando braille**.

Estes comandos, na categoria **Rolagem**, não têm gesto por padrão:

- **Role para cima** e **Role para baixo** rolam a lista que tem o foco até o início ou o fim, uma página por vez, e depois focam o primeiro ou o último item. Um toque, gesto ou tecla os interrompe. Não estão em relógios.
- **Atualizar** rola a lista até o alto e a puxa para baixo. Exige o Android 13 ou posterior.
- **Aumentar zoom** e **Diminuir zoom** afastam dois dedos ou os aproximam, como em pinça, sobre o item em foco, ou no meio da tela sem foco, como em mapas, fotos e algumas telas iniciais. Os dedos se movem ao longo do lado maior do item, com pelo menos 3 cm de distância entre eles e dentro da tela. Exigem o Android 11 ou posterior.

Enquanto você rola com dois dedos, o SandFly toca o som de rolagem e uma vibração leve a cada item que passa. O tom do som de rolagem sobe do alto da lista para o fim. As rolagens que o SandFly faz para chegar ao próximo item não fazem som. Para os ajustes de som e vibração, consulte [](#sound).

#### Rolagem durante os deslizes {#reading-scroll-swipes}

Estes ajustes da tela **Navegação** mudam como os deslizes rolam as listas:

- **Rolar adiante até o próximo item**: Quando o item em foco é o último item de uma lista na tela, o SandFly rola a lista para a frente enquanto lê o item, até o próximo item estar na tela, para que o deslize seguinte não espere uma rolagem. O foco fica no item, e a rolagem não faz som. Depois de um movimento para trás, o SandFly rola para trás. Ele não rola adiante em campos de edição, em conteúdo da web nem durante a leitura contínua, e para quando você toca na tela, pressiona uma tecla ou uma janela muda. Ativado por padrão.
- **Falar o próximo item durante a rolagem**: Quando um deslize precisa rolar uma lista para chegar ao próximo item, o SandFly foca e lê o item assim que ele aparece na tela, enquanto a lista ainda se move. Na borda de uma área de rolagem do Android, o SandFly pode seguir adiante assim que confirma que a rolagem chegou ao fim. Desative para esperar até a lista desacelerar. Ativado por padrão.
- **Falar itens antes que apareçam ao rolar**: Quando um deslize vai para um item que está só em parte na tela, o SandFly o lê na hora, incluindo as partes ainda além da borda da lista, em vez de esperar a lista rolar. Desativado por padrão, porque alguns apps mantêm texto oculto fora de um item em vez de escondê-lo, e esse texto passa então a ser lido.

### Listas e tabelas {#reading-lists-tables}

Quando o foco entra em uma lista ou sai dela, o SandFly lê informações da lista, como a posição do item. **Verbosidade** > **Falar informações da lista**, **Falar informações de grades e tabelas** e **Sempre falar o número de itens na lista** definem o que é lido. Consulte [](#verbosity).

O controle de leitura **Itens em lista** e os gestos e atalhos de teclado de itens de lista vão para o próximo item da lista que tem o foco ou o anterior. Eles passam por cima dos botões e de outras partes dentro de cada item, como o botão Compartilhar de uma publicação, e rolam a lista quando o próximo item está fora da tela. Depois do último item, seguem para a próxima lista. Fora de uma lista, vão para o próximo item de lista na tela.

#### Navegar em tabelas {#reading-tables}

Em uma tabela, o controle de leitura **Linhas e colunas** move por célula:

- Deslize para baixo ou para cima para ir para a próxima linha ou a anterior.
- Deslize para a direita ou para a esquerda para ir para a próxima coluna ou a anterior.

Enquanto **Linhas e colunas** está selecionado, deslizar para a direita e para a esquerda sempre move por coluna, seja o que for que um perfil de gestos, um gesto de app ou um script atribua a esses deslizes. Quando o foco sai da tabela, o SandFly seleciona de novo o controle de leitura anterior.

Os controles de leitura **Linha** e **Coluna** movem somente por linha ou somente por coluna com deslizes para baixo e para cima. Eles não estão na lista por padrão. **Próxima linha**, **Linha anterior**, **Próxima coluna** e **Coluna anterior** também são comandos, na categoria **Tabelas**, que você pode atribuir a gestos.

**Navegação** > **Mudar para navegação de tabela em tabelas**, desativado por padrão, seleciona **Linhas e colunas** quando o foco entra em uma tabela.

Os controles de leitura de tabela aparecem na lista somente em tabelas. No Planilhas Google, o SandFly trata a grade de células como uma tabela, então os controles de leitura e comandos de tabela movem entre células, e as ações de uma célula incluem **Editar célula** e **Inserir fórmula**.

Se o SandFly lê os números de linha e coluna e os cabeçalhos de coluna com cada célula é definido por **Verbosidade** > **Falar números de linhas e colunas** e **Ler cabeçalhos de colunas**. Consulte [](#verbosity). Os comandos de teclado que leem os cabeçalhos de linha e coluna são descritos em [](#keyboards).

#### Ler novos itens em uma lista {#reading-new-list-items}

O SandFly pode ler os itens que um app acrescenta a uma lista enquanto você faz outra coisa, como as mensagens, os presentes e as entradas no bate-papo de uma transmissão ao vivo do TikTok.

1. Mova o foco para um item da lista.
2. Abra o menu do SandFly e escolha **Ler novos itens desta lista**.

O SandFly então lê cada item acrescentado a essa lista sempre que o app mostra a lista, também depois que o app ou o celular reinicia. Para parar, escolha **Parar de ler novos itens desta lista** no menu do SandFly em um item da lista.

O item está no menu do SandFly somente quando o item em foco está em uma lista ou é uma lista. Para deixá-lo fora do menu, remova-o em **Menu do SandFly**. Consulte [](#commands-edit-menu).

O comando **Ler novos itens desta lista**, na categoria **Leitura**, faz o mesmo para a lista do item em foco: ativa a leitura dos novos itens da lista, ou desativa quando eles estão sendo lidos. Fora de uma lista, diz **Fora de uma lista**. Ele não tem gesto nem atalho de teclado por padrão.

- Os novos itens são lidos depois da fala em andamento, um por vez e no máximo dois por segundo. Quando chegam mais itens do que o SandFly consegue ler, os mais antigos que esperam são descartados, de modo que no máximo cinco esperem.
- Mover o foco ou outra fala que você provoque interrompe o item que está sendo lido; o próximo novo item é lido depois dele.
- O SandFly compara as linhas da tela com as linhas anteriores. Funcionam tanto listas que acrescentam itens no fim quanto listas que os acrescentam no alto. Um item cujo texto muda, como um contador de presentes, não é lido de novo.
- As linhas que aparecem porque você rola a lista não são lidas.

**Verbosidade** > **Ler novos itens em listas** lista as listas cujos novos itens são lidos, com o nome do app de cada uma. Toque duas vezes em uma lista e escolha **Remover**, ou use **Remover** nas **Ações** dela, para parar de ler os novos itens dela. **Remover todas as listas**, no fim, remove todas as listas.

#### Monitorar o item em foco {#reading-monitor-item}

O comando **Ativar ou desativar o monitoramento do item em foco**, na categoria **Leitura**, monitora o item em foco, como uma barra de progresso ou um texto de status. O SandFly anuncia **Monitoramento de item ativado** e, a partir daí, lê o texto desse item sempre que ele muda, também depois que o foco passa para outros itens. Execute o comando de novo para parar; o SandFly anuncia **Monitoramento de item desativado**. Ele não tem gesto nem atalho de teclado por padrão; consulte [](#gestures-change).

- O SandFly lê o texto, a descrição do conteúdo e a descrição do estado do item e dos itens dentro dele, como a porcentagem de uma barra de progresso.
- Uma mudança é lida depois da fala em andamento, no máximo duas por segundo. Quando o texto muda de novo antes de ser lido, só o texto mais recente é lido.
- Um item é monitorado por vez. Quando o item ou a janela dele sai da tela, o monitoramento para e o SandFly anuncia **Item monitorado removido. Monitoramento de item desativado**. O monitoramento também para quando o SandFly é pausado.
- Sem um item em foco, o comando diz **Nenhum item tem foco**.

### Janelas, contêineres e itens abaixo {#reading-windows}

- Para ir para a próxima janela, deslize para baixo com quatro dedos. Para ir para a janela anterior, deslize para cima com quatro dedos. Esses são os comandos **Próxima janela** e **Janela anterior**.
- Para ir para o próximo contêiner, deslize para a direita com quatro dedos. Para ir para o contêiner anterior, deslize para a esquerda com quatro dedos. Esses são os comandos **Próximo contêiner** e **Contêiner anterior**, que param nos mesmos contêineres que o controle de leitura **Contêineres**.

**Navegação** > **Passar da barra de status e da barra de navegação para outras janelas**, desativado por padrão: Quando o foco está na barra de status ou na barra de navegação, como depois de você tocar nela, deslizar além do primeiro ou do último item da barra move para o app. Quando está desativado, os deslizes dão a volta na barra.

#### Navegação vertical {#reading-vertical}

O controle de leitura **Navegação vertical** vai para o item abaixo quando você desliza para baixo e para o item acima quando desliza para cima. Ele passa por cima dos outros itens da mesma linha, como os botões ao lado do título de um vídeo ou do nome de um arquivo, e fica na coluna do item em foco: a partir de uma tecla de um teclado numérico, vai para a tecla abaixo ou acima. Em uma lista, ele fica na lista e rola a lista uma página quando não há linha abaixo ou acima na tela. No fim da lista, ou fora de uma lista, vai para o item abaixo ou acima na tela e toca o som de fim quando não há nenhum.

Os comandos **Mover para o item abaixo** e **Mover para o item acima** fazem os mesmos movimentos a partir de um gesto ou atalho de teclado, sem o controle de leitura. **Mover para o item à esquerda** e **Mover para o item à direita** vão para o item mais próximo na tela naquela direção. Nenhum deles tem gesto por padrão.

#### Marcas {#reading-place-markers}

Uma marca assinala um item em uma tela ao qual você quer voltar, como um título de uma página da web, o campo de mensagem de um bate-papo ou uma mensagem. Cada tela de um app tem as próprias marcas, numeradas de 1 a 10. Uma tela é a atividade de um app, então em alguns apps, como o WhatsApp, todas as conversas compartilham um único conjunto de 10 marcas. Em uma página da web em um navegador, cada página tem o seu.

Os comandos estão na categoria **Marcas**. Nenhum tem gesto nem atalho de teclado por padrão.

- **Definir marca** marca o item em foco com o primeiro número livre. Quando os 10 estão em uso, move a marca que você usou há mais tempo e diz em qual item ela estava. Em um item que já tem uma marca, diz o número dela.
- **Definir a marca 1** a **Definir a marca 10** marcam o item em foco com esse número. Uma marca que tinha o número passa para este item, e um item que tinha outra marca recebe o novo número.
- **Ir para a marca 1** a **Ir para a marca 10** vão para a marca com esse número.
- **Próxima marca** e **Marca anterior** vão para a próxima marca da tela ou a anterior. Em uma lista, rolam até uma marca mais abaixo ou mais acima quando a lista numera as linhas.
- **Voltar da marca** volta ao item em que você estava antes de pular para uma marca. Consulte [](#reading-place-markers-return).
- **Excluir marca** exclui a marca do item em foco, e **Excluir todas as marcas desta tela** exclui as marcas da tela.
- **Gerenciar marcas** lista as marcas de todas as telas, para excluí-las. Consulte [](#reading-place-markers-manage).

O controle de leitura **Marcas** vai para a próxima marca quando você desliza para baixo e para a anterior quando desliza para cima, na ordem da tela, e toca o som de fim quando não há outra. Ative-o em **Controles de leitura**.

As marcas são mantidas quando o app ou o celular reinicia. O SandFly encontra o item de uma marca de novo pelo lugar dele na tela e pelo texto, então ele é encontrado depois que a tela gira ou o celular é desdobrado, e depois que uma página da web carrega de novo, desde que o item e os itens ao redor sejam os mesmos. Quando o item está em uma lista e não está na tela, o SandFly rola a lista até ele. Uma lista que pode pular para uma linha pula para a linha em que o item estava. Caso contrário, o SandFly rola uma página por vez, tocando um som discreto a cada página, no máximo 10 páginas a partir de onde a lista estava: em direção à linha do item quando a lista numera as linhas, e para cima e depois para baixo quando não numera. O SandFly não pagina em direção a uma linha a mais de 10 páginas de distância e não rola de modo algum para uma linha além do fim da lista. Toque na tela ou pressione uma tecla para parar. Quando o item não está lá, o SandFly diz que a marca não foi encontrada, devolve a lista ao ponto em que estava e deixa a marca e o foco como estavam. O foco só vai para um item que um único nó corresponde: uma mensagem com o mesmo texto em outra conversa não é tomada pela marcada, e quando dois itens correspondem igualmente, nenhum recebe o foco.

As marcas guardam o texto dos itens que marcam, mas não o que é digitado em campos de edição nem nada de campos de senha. Elas não são incluídas nos backups de configurações nem nos perfis de configurações e não podem ser usadas com o celular bloqueado. Logo depois que o SandFly inicia, a tela de um app só é conhecida quando o app muda de janela e, em um navegador, uma página só é conhecida quando a barra de endereço mostra o endereço dela. Até lá, o SandFly diz **Tela desconhecida** quando você define ou exclui uma marca.

#### Gerenciar marcas {#reading-place-markers-manage}

**Marcas**, nas configurações do SandFly, lista as telas que têm marcas. O comando **Gerenciar marcas**, na categoria **Marcas**, abre a mesma lista com a tela em que foi executado em primeiro lugar, chamada **Esta tela**. As outras telas vêm depois, a usada mais recentemente primeiro. Cada tela mostra o nome do app, o nome da tela e o número de marcas. O nome da tela é o título da janela dela, ou da página em um navegador, quando uma marca foi definida nela pela última vez. Sem título, é o nome da tela do app, como **Conversa**, ou **Página** em um navegador.

- Toque duas vezes em uma tela para listar as marcas dela, com o número e o texto de cada uma. Uma marca em um item sem texto mostra a função dele, como **Botão**.
- Toque duas vezes em uma marca e escolha **Excluir marca** para excluí-la. **Excluir marca** também está nas **Ações** de cada marca.
- **Excluir todas as marcas desta tela** exclui as marcas de uma tela, depois que você confirma quando ela tem mais de uma. Está no fim das marcas da tela e nas **Ações** de cada tela da lista.
- **Excluir todas as marcas**, no fim da lista, exclui as marcas de todas as telas depois que você confirma.

A lista não pode ser aberta com o celular bloqueado.

#### Voltar da marca {#reading-place-markers-return}

**Voltar da marca**, na categoria **Marcas**, volta ao item em que você estava quando pulou para uma marca com **Ir para a marca**, **Próxima marca**, **Marca anterior** ou o controle de leitura **Marcas**: a posição para onde voltar.

- Pular de uma marca para outra mantém a posição para onde voltar, então **Voltar da marca** leva você de volta ao ponto de partida.
- Ao voltar, o item que você deixa passa a ser a posição para onde voltar, então executar o comando de novo leva você de volta à marca.
- Há uma só posição para onde voltar, na tela do último pulo. Em outra tela, o SandFly diz **Nenhuma posição para onde voltar nesta tela**.
- O SandFly encontra a posição para onde voltar como uma marca, rolando uma lista até ela. Quando ela não está lá, o SandFly diz **Posição para onde voltar não encontrada** e deixa o foco onde está.

A posição para onde voltar não é salva e é esquecida quando o SandFly é desativado.

### Foco quando a tela muda {#reading-screen-changes}

Quando uma janela abre, ou você volta a uma tela, o SandFly move o foco para ela: para o item em que você estava, para o campo de edição com o cursor ou para o primeiro item. Isso vale também para os menus e caixas de diálogo do SandFly.

Depois que você ativa um item de uma lista, como uma pasta em um gerenciador de arquivos ou uma página nas Configurações, e volta, o foco retorna a esse item quando a lista o mostra de novo em até dois segundos. Isso também funciona em apps que mudam a lista sem abrir uma nova janela.

Para deixar o foco onde está, desative **Navegação** > **Mover o foco para novas janelas**. O SandFly então lê só o nome da janela, e o próximo deslize vai para o primeiro item. O foco acompanha o foco de entrada somente quando você move o foco de entrada com uma tecla, como uma tecla de seta ou Tab. Em TVs, o foco sempre vai para novas janelas.

Quando o item em foco desaparece, como um anúncio que se recolhe ou uma linha de lista que é removida, o SandFly foca o item que agora está no lugar dele, e a leitura continua dali.

### Pesquisar na tela {#reading-search}

A pesquisa direta encontra itens na tela pelo texto.

1. Deslize para a esquerda e depois para baixo. Esse é o comando **Pesquisa direta**, na categoria **SandFly**.
2. Digite uma palavra no campo de pesquisa. O SandFly lista os itens correspondentes e lê o número de correspondências.
3. Toque duas vezes em um resultado para mover o foco para ele.

A janela de pesquisa também tem **Próxima tela** e **Tela anterior**, que rolam a tela por trás dela para pesquisar mais de uma lista, **Limpar entrada** e **Fechar pesquisa**.

Depois de uma pesquisa, o controle de leitura **Pesquisa direta** move entre os resultados: deslize para baixo para o próximo resultado e deslize para cima para o anterior. A pesquisa direta não está em relógios.

### Endereços e números {#reading-addresses}

O controle de leitura **Endereços e números** lista os endereços da web, endereços de e-mail, números de telefone e códigos de 4 a 8 dígitos no texto do item em foco, também quando o app não os transforma em links, como em uma mensagem de bate-papo ou em uma notificação com um código de uso único.

1. Na tela **Controles de leitura**, adicione **Endereços e números**. Ele vem desativado por padrão.
2. Foque o item e selecione **Endereços e números**.
3. Deslize para cima ou para baixo até o SandFly ler o endereço ou número que você quer.
4. Toque duas vezes. Um endereço da web é aberto, um endereço de e-mail abre um novo e-mail, um número de telefone é aberto no app de telefone (**Ligar** e o número) e um código é copiado (**Copiar** e o código).

**Endereços e números** também é um item do menu do SandFly e um comando, na categoria **Ativação**. **Controles de leitura** > **Endereços e números incluídos** ativa ou desativa cada tipo: **Endereços da Web**, **Endereços de e-mail**, **Números de telefone** e **Códigos**.

Os números de telefone são encontrados pelo classificador de texto do Android, que também encontra datas, horários, endereços de ruas e números de voos. Os dígitos em qualquer um desses, e os dígitos ligados a uma palavra, um nome de usuário, um horário ou um valor, não são listados como códigos. Outros números de 4 a 8 dígitos, como um ano em uma manchete, são listados como códigos. O texto é lido quando você desliza pelo controle de leitura ou abre o menu do SandFly, o que pode levar até um segundo. No Android 8, e quando o classificador de texto não responde em um segundo, apenas endereços da web e de e-mail são listados.

### Matemática {#reading-math}

O SandFly lê matemática em qualquer app:

- **Equações em páginas da web**: MathML no Chrome, no WebView e em apps que mostram páginas da web, incluindo páginas com MathJax e KaTeX. Uma equação é um único item, lido como matemática e seguido de "matemática", como "x ao quadrado mais 1 igual a 0, matemática".
- **LaTeX no texto**: LaTeX entre sinais `$`, sinais `$$`, `\(` e `\)`, ou `\[` e `\]`, ou em um ambiente como `\begin{equation}`, no texto de qualquer item, como uma resposta de chat de IA. **Verbosidade** > **Ler LaTeX como matemática** desativa isso. Mover por caractere em um campo de edição lê os caracteres.

A notação científica também é lida:

- **Química**, a partir de `\ce{…}` do LaTeX: "2 H 2 mais O 2 produz 2 H 2 O", cargas como "S O 4 2 menos", estados como "aquoso" e a seta de equilíbrio.
- **Unidades** depois de números, a partir de `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}` ou de texto digitado como 9.8 m/s²: "9.8 metros por segundo ao quadrado".
- **Vetores**: letras em negrito ("v em negrito"), setas ("vetor v"), chapéus ("i chapéu"), "ponto" e "cruz" entre vetores e "módulo de" entre barras.
- **Física**: derivadas, como "a derivada de y em relação a x" e "a segunda derivada parcial de f em relação a x", os comandos `\dv`, `\pdv`, `\abs`, `\norm` e `\braket` do pacote physics, a notação de Dirac ("bra psi", "ket psi") e nuclídeos ("C 14, número atômico 6").
- **Biologia**: sequências de DNA, RNA e proteína no texto, com 12 bases ou 20 aminoácidos ou mais. Consulte [](#reading-math-explore).

Partes curtas são lidas em formas curtas, como "x ao quadrado", "a sobre b" e "raiz quadrada de x". Uma parte mais longa termina com "fim da fração", "fim da raiz", "fim da potência", "fim do índice" ou "fim do valor absoluto". Uma matriz é lida linha por linha, como "a matriz 2 por 2; linha 1; a, b; linha 2; c, d"; uma matriz maior, ou com entradas mais longas, diz a coluna de cada entrada. Uma função definida por casos é lida como "2 casos; caso 1; x se x maior ou igual a 0; caso 2; …". Em uma linha braille, equações e LaTeX aparecem no **Código braille matemático**. Uma linha braille tem uma única linha, então uma matriz aparece linha após linha, cada linha entre colchetes ampliados; no UEB, as linhas são separadas pelos pontos 4-5-6 e um espaço. Consulte [](#braille-displays-settings).

#### Explorar matemática {#reading-math-explore}

**Explorar matemática** percorre as partes da equação do item em foco, como o MathCAT faz no NVDA. Escolha **Matemática e ciências** > **Explorar matemática** no menu do SandFly, ou use o comando **Explorar matemática** do grupo **Leitura** de **Comandos**. O SandFly diz "Explorador de matemática" e a primeira parte.

- Deslize para a direita ou para a esquerda: a parte seguinte ou anterior no mesmo nível, como o próximo termo de uma soma. Depois da última parte de uma fração, raiz ou outra parte, o explorador sai dela e segue adiante, como "fora de numerador, em denominador, 2".
- Deslize para baixo: para dentro da parte atual, como "em numerador, x mais 1". Um número ou nome de vários caracteres, como 365 ou sen, é percorrido caractere por caractere.
- Deslize para cima: de volta para fora, para a parte que a envolve.
- Toque duplo: lê a equação inteira.

Uma parte é lida com o lugar dela quando você entra nela: "em numerador", "em denominador", "em base", "em expoente", "em índice inferior", "em radicando", "em índice", "em limite inferior", "em limite superior", "em abaixo" ou "em acima", e "em linha" e "em coluna" em uma matriz. Em qualquer extremidade da equação, o SandFly diz "início da matemática" ou "fim da matemática"; em uma parte sem nada dentro, "aproximado ao máximo"; e na equação inteira, "afastado ao máximo". Qualquer outro gesto, ou mover o foco para outro item, encerra o explorador.

Em uma linha braille, a equação inteira aparece no **Código braille matemático** enquanto você explora, com os pontos 7 e 8 sob a primeira e a última célula da parte atual.

Com um teclado físico, como com o MathCAT no NVDA:

- Seta para a direita e seta para a esquerda: a parte seguinte ou anterior.
- Seta para baixo: para dentro da parte atual. Seta para cima: de volta para fora.
- Home e End: a primeira ou a última parte no mesmo nível.
- Enter: onde está a parte, como "em numerador, x".
- Espaço: lê a parte atual de novo.
- Shift+Espaço: o que o toque duplo faz.
- Esc: encerra o explorador.

Somente essas teclas, sem Ctrl, Alt nem a tecla do SandFly, são usadas; os atalhos de teclado funcionam como antes. Com uma linha braille:

- Próximo item e item anterior: a parte seguinte ou anterior.
- Próxima linha e linha anterior: para dentro da parte atual, ou de volta para fora.
- Topo e base: a primeira ou a última parte no mesmo nível.
- Ativar (ponto 8 por padrão): o que o toque duplo faz.
- Toque longo (Espaço com pontos 3 5 6 por padrão): onde está a parte.
- Uma tecla de roteamento: vai para a parte da equação que está sob ela.
- Voltar: encerra o explorador.

Deslocar a linha braille percorre a equação. Qualquer outro gesto, tecla ou comando da linha braille encerra o explorador e depois faz o que normalmente faz. As mesmas teclas e comandos percorrem gráficos e sequências, cujo ponto ou códon atual aparece na linha braille em palavras.

Em um item com uma sequência de DNA, RNA ou proteína e sem matemática, **Matemática e ciências** tem **Explorar sequência**: deslizar para a direita ou para a esquerda percorre códon por códon, como "códon 1, A T G, metionina", ou aminoácido por aminoácido em uma proteína; deslizar para baixo entra em um códon base por base, e o toque duplo informa o tipo, o comprimento, o número de códons e o conteúdo de GC.

Em um item com texto, o explorador lê o LaTeX que há nele ou, se não houver, as partes do texto com símbolos matemáticos, como x² + 2x + 1 = 0, sem as palavras em volta.

#### Copiar matemática {#reading-math-copy}

**Matemática e ciências** no menu do SandFly também tem **Copiar como LaTeX**, **Copiar como braille Nemeth** e **Copiar como texto simples**, como x² + √2. O item **Matemática e ciências** aparece quando o item em foco tem matemática ou uma sequência. Para escrever matemática, consulte [](#typing-math).

### Gráficos {#reading-charts}

**Explorar gráfico** percorre os dados de um gráfico. Escolha **Matemática e ciências** > **Explorar gráfico** no menu do SandFly, ou use o comando **Explorar gráfico** do grupo **Leitura** de **Comandos**. O SandFly encontra os dados em:

- uma tabela de números, com etiquetas na primeira coluna e uma série em cada coluna de números;
- um gráfico cujas barras, pontos ou fatias têm etiquetas com os valores, como as bibliotecas de gráficos acessíveis, por exemplo o Highcharts, os etiquetam em páginas da web;
- uma lista de valores com etiquetas em um texto, como "Jan: 32, Fev: 40, Mar: 28";
- a descrição de um item chamado de gráfico, com valores em uma lista como "Acordado 19%, REM 6%, Leve 50%, Profundo 23%", como no Samsung Health;
- um gráfico desenhado como imagem, ou um item de um app cuja descrição começa com "Gráfico" ou cujo ID de recurso nomeia um gráfico, sem dados na descrição: lido pelo serviço de IA para descrições de imagens, quando a IA no dispositivo responde ou **Descrever imagem** pode enviar imagens a ele. O SandFly toca os tons de progresso enquanto espera.

O SandFly diz "Explorador de gráficos" e o que o gráfico mostra: o tipo, o título, o número de barras, pontos ou fatias, os valores mais baixo e mais alto com as etiquetas deles e se os valores são crescentes, decrescentes ou sem tendência clara; em um gráfico de pizza, a maior fatia e a participação dela. Depois:

- Deslize para a direita ou para a esquerda: o ponto seguinte ou anterior, como "Fev, 40", com um tom cuja altura sobe com o valor, de 220 Hz para o valor mais baixo do gráfico a 1760 Hz para o mais alto. Em um gráfico de linhas, vem em seguida a mudança em relação ao ponto anterior, como "subiu 8"; em um gráfico de pizza, a participação da fatia, como "25 por cento".
- Deslize para baixo ou para cima: a série seguinte ou anterior, no mesmo ponto, como "série 2 de 3, Osaka".
- Toque duplo: toca a série como tons, um para cada ponto, como um gráfico de áudio.

Qualquer outro gesto, ou mover o foco para outro item, encerra o explorador. O item **Matemática e ciências** oferece **Explorar gráfico** quando o item em foco tem dados de gráfico, é uma imagem chamada de gráfico, como "Gráfico de barras das vendas", ou é um gráfico de um app, como "Gráfico, Oxigênio no sangue"; o comando tenta qualquer imagem.

### Copiar texto da tela {#reading-copy-text}

**Copiar texto da tela**, um comando na categoria **Edição de texto** sem gesto por padrão, abre uma janela com o texto da tela como uma lista de caixas de seleção.

A janela lista o texto da tela. Quando a tela tem uma lista ou página que rola, **Rolar para cima** acima da lista e **Rolar para baixo** abaixo dela rolam essa lista uma página além do texto listado até agora e acrescentam o texto dessa página. O SandFly anuncia o número de partes acrescentadas, como "5 itens adicionados". As partes marcadas continuam marcadas. Quando a lista está no início ou no fim, o SandFly diz "Não há mais texto". A lista volta a rolar para onde estava quando a janela fecha.

1. Execute **Copiar texto da tela**.
2. Em **Granularidade**, escolha como o texto é dividido: **Endereços e números**, **Caracteres**, **Palavras** ou **Parágrafos**. **Palavras** vem selecionado primeiro.
3. Marque as partes que você quer. Para marcar um intervalo, toque duas vezes e segure a primeira parte e depois a última, ou use as ações **Iniciar seleção** e **Terminar seleção**. **Selecionar tudo** marca todas as partes.
4. Selecione **Copiar**. As partes marcadas são copiadas em ordem: palavras com um espaço entre elas, caracteres sem nada entre eles, parágrafos com uma linha em branco entre eles, e endereços e números um por linha.

**Endereços e números** lista todos os endereços da web, endereços de e-mail, números de telefone e códigos da tela como estão escritos, para que você possa copiar um número de telefone em vez de ligar para ele. Aparece somente quando a tela tem algum e lista todos os tipos, seja qual for o valor de **Endereços e números incluídos**. Encontrá-los pode fazer a janela levar até um segundo a mais para abrir.

A janela tem no máximo 1.000 partes; quando o texto é mais longo, ela lê "Lista cortada em" e o número de partes. Para outras formas de copiar texto, consulte [](#typing).

### Ler widgets de apps {#reading-app-widgets}

**Widgets de apps**, nas configurações do SandFly, adiciona widgets de outros apps, como a previsão do tempo, as próximas partidas de um ponto ou o progresso de um download, para que o SandFly leia o texto deles sem ir para a tela inicial. Os widgets não aparecem na tela.

- **Adicionar widget** lista os apps que têm widgets e depois os widgets do app que você escolher. Na primeira vez, o Android pergunta se o SandFly pode criar widgets e acessar os dados deles. Um widget com configurações, como a cidade de um widget de clima, abre essas configurações antes de ser adicionado.
- Cada widget tem o nome do app e do widget, como "Clima: Previsão". Ele tem as ações **Mostrar texto**, que mostra o texto dele em uma caixa de diálogo, **Configurações do widget**, para widgets cujas configurações podem ser alteradas depois de adicionados, **Renomear** e **Remover**. Escolher um widget lista as mesmas ações.
- "Widget indisponível" abaixo de um widget significa que o app dele não o mostra agora. Um widget cujo app é desinstalado sai da lista.

Cada widget tem um comando **Ler widget**, como **Ler widget: Clima: Previsão**, na categoria **Widgets de apps**, sem gesto nem atalho de teclado até você atribuir um. Ele lê o texto que o widget mostra, na ordem das visualizações do widget, como "Ponto A, 12:05, Linha 4", e a descrição dos ícones sem texto. Uma lista em um widget é lida até os primeiros 30 itens. Um widget com uma lista que o app carrega pode levar até 2,5 segundos. Quando o widget não mostra texto, o SandFly diz "Nenhum texto no widget"; quando não pode ser lido, "Widget indisponível".

Para adicionar widgets a **Falar status**, ative **Widgets de apps** em **Verbosidade** > **Leitura de status**. Consulte [](#verbosity-status-readout).

Os scripts leem widgets com `sf.widgets`. Consulte [](#api-scripting).

Um widget mostra o que o app dele enviou por último; um app que atualiza o widget só de vez em quando também mostra ali informações mais antigas. **Widgets de apps** não aparece em relógios e TVs.

### Ajustes de navegação {#reading-navigation-settings}

A tela **Navegação** nas configurações do SandFly tem estes ajustes:

- **Navegação circular**: Deslizar além do último item vai para o primeiro, e além do primeiro vai para o último. Ativado por padrão. Consulte [](#reading-wrap).
- **Parar no último item antes da navegação circular**: O primeiro deslize além do fim para ali; o seguinte dá a volta. Ativado por padrão.
- **Navegação circular nos controles de leitura**: Os valores dos controles de leitura voltam do último para o primeiro. Acompanha **Navegação circular** até você mudá-la.
- **Passar da barra de status e da barra de navegação para outras janelas**: Deslizar além do fim de uma barra do sistema move para o app. Desativado por padrão. Consulte [](#reading-windows).
- **Mover o foco para novas janelas**: O foco vai para as janelas que abrem. Ativado por padrão. Consulte [](#reading-screen-changes).
- **Falar itens antes que apareçam ao rolar**: Itens parcialmente fora da tela são lidos antes de a lista rolar. Desativado por padrão. Consulte [](#reading-scroll-swipes).
- **Rolar adiante até o próximo item**: As listas rolam adiante enquanto o último item da tela é lido. Ativado por padrão.
- **Falar o próximo item durante a rolagem**: O próximo item é lido assim que aparece na tela. Ativado por padrão.
- **Focar no texto dentro dos itens separadamente**: quais textos e estados dentro de um item recebem foco próprio, para que você possa chegar a eles por deslize e por toque. Ativar um trecho de texto dentro de um item ativa o item. O comando **Focar no texto dentro dos itens separadamente**, na categoria **Navegação**, percorre as opções e lê a escolhida.
  - **Desativado**, o padrão: o item é lido como um só.
  - **Somente o texto que não está na etiqueta do item**: um trecho de texto ou um estado recebe foco próprio somente quando o item ainda não o diz, como quando o app dá ao item uma etiqueta que deixa de fora um texto mostrado nele. Maiúsculas e minúsculas, pontuação e espaçamento são ignorados na comparação. O item mantém o foco.
  - **Sempre**: cada trecho de texto e cada estado recebe foco próprio. O item em si mantém o foco somente quando tem texto, estado ou ações próprios.
- **Focar em botões sem etiqueta dentro dos itens**: um botão sem etiqueta dentro de outro item, como uma imagem sem etiqueta que um app tornou clicável dentro de uma linha clicável, recebe foco próprio, para que você possa chegar a ele por deslize e por toque. Ele é lido como os outros botões sem etiqueta e pode receber uma etiqueta personalizada; consulte [](#scripts-labels). Desativado por padrão. Botões com etiqueta dentro de itens sempre recebem foco próprio.
- **Mudar para navegação de tabela em tabelas**: **Linhas e colunas** é selecionado quando o foco entra em uma tabela. Desativado por padrão. Consulte [](#reading-tables).
- **Modo de navegação inteligente** e **Lembrar o modo de navegação em cada app**: Consulte [](#web).
- **Passo do controle deslizante** e **Pular passos que não mudam o valor**, em **Controles deslizantes**: Consulte [](#reading-sliders).
- **Ler as citações de resposta do Telegram com a mensagem**, em **Apps**: Consulte [](#reading-telegram).

#### Telegram {#reading-telegram}

No Telegram e em apps criados a partir dele, como o Nekogram:

- Com **Navegação** > **Ler as citações de resposta do Telegram com a mensagem** ativado, que é o padrão, o SandFly lê com a mensagem a citação da mensagem à qual ela responde, depois do horário, como "em resposta a" o remetente e o texto. A citação não recebe foco próprio; **Ir para a mensagem citada**, nas ações da mensagem, mostra a mensagem citada. Desative o ajuste para ter a citação como um item próprio; **Ir para a mensagem citada** não é oferecido então.
- O botão Compartilhar ao lado de cada mensagem em um canal não recebe foco quando você desliza ou toca na tela. Ele está nas ações da mensagem, com o nome que o Telegram dá a ele, como **Compartilhar**.
