## Páginas e elementos da web {#web}

O conteúdo da web é uma página em um navegador, como o Chrome, ou uma visualização da web dentro de um app. O SandFly lê o conteúdo da web com os mesmos gestos das outras telas e acrescenta formas de se mover por elemento: por título, link, ponto de referência, controle de formulário, lista ou tabela. Esses movimentos por elemento também funcionam em apps.

Para mover por item, os controles de leitura e a leitura contínua, consulte [](#reading). Os atalhos de teclado para páginas da web, incluindo os atalhos de uma só tecla do modo de navegação, são descritos em [](#keyboards).

### Ler uma página da web {#web-read}

- Deslize para a direita ou para a esquerda para ir ao item seguinte ou ao anterior da página. Um deslize além do último item da página continua nos itens que vêm depois do conteúdo da web, como a barra de ferramentas do navegador.
- Toque na tela para ler o item sob o seu dedo.
- Para ler a página inteira, use **Ler desde o início** ou **Ler a partir do item em foco**. Consulte [](#reading-continuous).

O SandFly obtém os itens seguinte e anterior a partir dos itens da página, na ordem da página, e só pede o item seguinte à página onde é necessário, para que os itens de uma página que acabou de abrir não sejam pulados.

Quando o foco vai para um item fora da parte visível da página, o SandFly rola a página até ele aparecer.

Quando você rola uma página por conta própria, com dois dedos ou com um comando de rolagem, e o item em foco sai da área visível, o SandFly move o foco para o primeiro item visível, ou para o último item visível quando você rola de volta. Quando uma página muda ou é recarregada e o item em foco desaparece, o SandFly coloca o foco no item que agora está no lugar dele.

Como alguns elementos são lidos:

- Um ponto de referência, como navegação ou principal, é lido pelo tipo e pelo nome, não com todo o seu conteúdo.
- Caixas de seleção e botões de opção são lidos com as suas etiquetas.
- Quando uma página move o foco para um elemento como uma publicação, como o Mastodon faz com as teclas J e K, o SandFly lê o texto dos links que há nele, como o autor, o horário e as hashtags, mas não os botões. Os espaços entre links não são lidos.
- Uma equação em MathML é um único item, lido como matemática, como "x ao quadrado mais 1 igual a 0, matemática". Para percorrer as partes dela, use **Explorar matemática**. Consulte [](#reading-math).
- Um gráfico cujos pontos têm etiquetas com os valores deles, como os gráficos do Highcharts, pode ser lido ponto a ponto com **Explorar gráfico**. Consulte [](#reading-charts).

Nota: Alguns mecanismos de voz, como o Gryphon, só param entre os trechos de texto que recebem. Se a fala do item seguinte começar tarde depois que você deslizar para sair de um parágrafo longo, ative **Fala** > **Enviar texto longo uma frase de cada vez**. Consulte [](#speech-pronunciation).

### Mover por elemento {#web-elements}

Para mover por um tipo de elemento, selecione o controle de leitura dele e deslize para baixo para ir ao seguinte e para cima para ir ao anterior. Quando não há mais elementos desse tipo, o SandFly lê, por exemplo, "Nenhum título a seguir".

Estes controles de leitura vêm ativados por padrão:

- **Títulos**: títulos de qualquer nível.
- **Links**: links.
- **Controles**: itens que você pode usar, como botões, caixas de seleção e campos de edição.

Você pode adicionar estes controles de leitura na tela **Controles de leitura**, em **Navegação por elementos** e **Níveis de título**:

- **Pontos de referência**: pontos de referência, como "principal" ou "navegação".
- **Botões**
- **Caixas de seleção**
- **Botões de opção**
- **Editar campos**
- **Caixas de combinação**: caixas de combinação, como menus suspensos.
- **Itens focalizáveis**: itens que podem receber o foco de entrada.
- **Imagens e vídeos**
- **Listas**
- **Itens em lista**
- **Tabelas**
- **Links visitados**: links para páginas que você abriu.
- **Links não visitados**: links para páginas que você não abriu.
- **Título 1** a **Título 6**: títulos de um nível.

Para adicionar um controle de leitura, consulte [](#commands). Para selecionar controles de leitura, consulte [](#reading-controls).

Você também pode mover por elemento sem mudar o controle de leitura: atribua gestos aos comandos da categoria **Navegar por elemento**, como **Próximo título**, **Título anterior** e **Próximo título 1**. Consulte [](#gestures). Em um teclado físico, cada elemento tem um atalho de teclado; consulte [](#keyboards).

O comando **Navegação**, que você pode adicionar ao menu do SandFly, lista tipos de navegação para escolher, como caracteres, títulos ou pontos de referência. Quando ele está no menu do SandFly, **Editar opções de navegação**, abaixo dele na tela **Menu do SandFly**, escolhe quais tipos ele lista. Consulte [](#commands).

#### Elementos em apps {#web-elements-in-apps}

Todo controle de leitura de elemento, gesto e atalho de teclado também funciona em apps, de modo que um só conjunto de comandos percorre páginas da web e apps. Nos apps, os elementos são:

| Elemento | Nos apps |
| --- | --- |
| Títulos, e Título 1 a Título 6 | Itens que o app marca como títulos. Os apps não informam níveis de título, então cada nível percorre todos os títulos. |
| Links | Links em texto. |
| Controles | Botões, caixas de seleção, interruptores, campos de edição, controles deslizantes e outros itens que você pode usar. |
| Pontos de referência | Barras de ferramentas, barras de guias, barras de navegação e barras de pesquisa, painéis com título e contêineres com título. |
| Botões | Botões, botões de imagem e botões de ação flutuantes. |
| Caixas de seleção | Caixas de seleção, interruptores e botões de alternância. |
| Botões de opção | Botões de opção. |
| Editar campos | Campos de edição. |
| Caixas de combinação | Listas suspensas. |
| Itens focalizáveis | Itens que podem receber o foco de entrada. |
| Imagens e vídeos | Imagens, incluindo imagens que você pode ativar. |
| Listas | Listas e coleções que não são tabelas. |
| Itens em lista | Linhas da lista que está com o foco. Consulte [](#reading-lists-tables). |
| Tabelas | Tabelas e grades com linhas e colunas. |
| Links visitados | Nenhum. Os apps não informam links visitados, então o SandFly lê "Nenhum próximo link visitado". |
| Links não visitados | Todos os links. |

Quando o elemento seguinte está fora da tela, o SandFly rola a lista em que ele está, até 10 vezes.

**Controles de leitura** > **Links e controles apenas em conteúdo da web**, desativado por padrão, deixa os controles de leitura **Links** e **Controles** fora da lista fora do conteúdo da web. Os gestos e os atalhos de teclado continuam funcionando em todo lugar.

Quando o reconhecimento de tela do SandFly Pro adiciona os elementos de um app que não os informa, esses elementos são lidos, encontrados por toque e percorridos como os itens do app. Consulte [](#pro).

### Tabelas em páginas da web {#web-tables}

Em uma página da web, o controle de leitura **Tabelas** move de tabela em tabela. Dentro de uma tabela, os controles de leitura **Linhas e colunas**, **Linha** e **Coluna** movem entre células, como em apps. Consulte [](#reading-tables).

Um teclado físico tem mais comandos de tabela, na categoria **Tabelas**, como ir ao início ou ao fim de uma linha, de uma coluna ou de uma tabela e ler o cabeçalho da linha ou da coluna. Consulte [](#keyboards).

### Ações em páginas da web {#web-actions}

Com **Controles de leitura** > **Alterar o controle de leitura automaticamente** ativado, o SandFly seleciona o controle de leitura **Ações** quando o foco vai para um item que tem ações. Em páginas da web, o SandFly o seleciona apenas em itens que têm ações próprias, não em texto nem em links dentro de texto, para que um controle de leitura que você selecionou, como **Títulos**, continue selecionado enquanto você lê. No item seguinte sem ações, o SandFly seleciona de novo o controle de leitura anterior. Quando **Ações** foi selecionado automaticamente e não tem nada para o item em foco, deslizar para cima ou para baixo usa o controle de leitura que ele substituiu.

### Modo de navegação {#web-browse-mode}

O modo de navegação muda o que as teclas de um teclado físico e os comandos de um mostrador braille fazem. Com o modo de navegação ativado, teclas isoladas movem por elemento, como H para o próximo título, em vez de ir para a página. Com o modo de navegação desativado, as teclas vão para a página, para digitar em campos de edição e para controles que usam as teclas de seta. O SandFly diz "Modo de navegação ativado" ou "Modo de navegação desativado" quando ele muda. **Verbosidade** > **Anunciar quando o modo de navegação é ativado ou desativado** define **Tocar som** para tocar um som no lugar, **Tocar som e falar** para os dois, ou **Desativado**.

Para ativar ou desativar o modo de navegação, use o comando **Ativar ou desativar o modo de navegação**, na categoria **Web**, que você pode atribuir a um gesto. Cada mapa de teclas também tem um atalho de teclado para ele. Consulte [](#keyboards).

No modo de navegação, a tecla de pesquisa rápida com uma letra ou um dígito move para o próximo item que começa com essa letra ou esse dígito. **Atalhos do teclado** > **Pesquisa rápida** > **Tecla de pesquisa rápida** escolhe a tecla; ela vem desativada por padrão. Consulte [](#keyboards-fast-search).

Estes ajustes ficam na tela **Navegação**:

- **Modo de navegação inteligente**: ativa ou desativa o modo de navegação para o item em foco. Ativado por padrão. O SandFly ativa o modo de navegação quando o foco vai para um item em conteúdo da web e o desativa em campos de edição e em controles que usam as teclas de seta, como controles deslizantes, caixas de lista, barras de menus, menus, visualizações em árvore, grades, caixas de combinação e botões giratórios. Quando um comando de teclado move o foco do SandFly para um desses itens, o foco de entrada também vai para lá. Onde **Atalhos do teclado** > **Comportamento do mapa de teclado** > **Iniciar a edição de texto** está em **Com Tab ou ao ativar** ou **Ao ativar**, ou enquanto a navegação com as teclas de seta está ativada, um campo de edição alcançado com o teclado não recebe o foco de entrada, e o modo de navegação continua ativado até você ativar o campo ou digitar nele; consulte [](#keyboards-text-field-editing). Quando você mesmo desativa o modo de navegação em conteúdo da web, mover o foco dentro do conteúdo da web não o ativa de novo. O modo de navegação também é desativado quando o foco de entrada vai para um campo de edição ou um controle deslizante em um app.
- **Lembrar o modo de navegação em cada app**: o SandFly mantém o modo de navegação como você o ativou ou desativou por último em cada app. Em um app em que você não o ativou nem desativou, o modo de navegação fica desativado, a menos que o **Modo de navegação inteligente** o ative em conteúdo da web. Desativado por padrão.

### Listas de elementos e endereços {#web-lists}

Com um teclado físico, estes comandos, na categoria **Web**, listam os elementos da página:

- **Mostrar lista de títulos**
- **Mostrar lista de pontos de referência**
- **Mostrar lista de links**
- **Mostrar lista de controles**
- **Mostrar lista de tabelas**

Cada um abre a pesquisa na tela com a lista de um tipo de elemento. Selecione um elemento para mover o foco para ele. Fora do conteúdo da web, a lista de links traz cada link do texto de um item, como os links de uma mensagem de bate-papo, listado pelo texto dele. Selecionar um move o foco para o item e abre o link. Um item cujo texto inteiro é um só link é listado como o item. Com um teclado físico conectado, a pesquisa na tela também tem os botões **Todos**, **Títulos**, **Pontos de referência**, **Links**, **Controles** e **Tabelas**, que mostram um tipo de elemento. Consulte [](#reading-search).

**Ler URL** lê o endereço do link em foco, e **Ler URL da página em voz alta** lê o endereço da página. Os dois são comandos de teclado. Consulte [](#keyboards).

Para encontrar os endereços da web, os endereços de e-mail e os números de telefone escritos no texto de um item, use o controle de leitura **Endereços e números**. Consulte [](#reading-addresses).

### Ajustes para conteúdo da web {#web-settings}

- **Navegação** > **Modo de navegação inteligente** e **Lembrar o modo de navegação em cada app**: consulte [](#web-browse-mode).
- **Controles de leitura** > **Links e controles apenas em conteúdo da web**: consulte [](#web-elements-in-apps).
- **Controles de leitura** > **Alterar o controle de leitura automaticamente**: consulte [](#web-actions).
- Um perfil de ajustes pode ser usado automaticamente enquanto o foco está em conteúdo da web, por exemplo para definir uma velocidade de fala diferente para páginas da web. Consulte [](#profiles).
