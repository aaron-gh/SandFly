## Macros {#macros}

Uma macro é uma lista de etapas com nome que o SandFly executa uma após a outra: comandos, toques em itens, texto digitado, esperas e etapas que verificam a tela e repetem ou ignoram outras etapas. Cada macro é um comando, de modo que um gesto, um atalho de teclado, um item de menu, um comando de voz ou um atalho na tela inicial pode executá-la.

Você cria macros em **Macros**, nos ajustes do SandFly, adicionando etapas ou gravando o que você faz. Nos relógios, as macros não oferecem as etapas que precisam da compilação para telefones; consulte [](#devices-watch-settings). Para scripts, que podem fazer mais do que as macros, consulte [](#scripts).

### Criar uma macro {#macros-add}

1. Nos ajustes do SandFly, escolha **Macros**.
2. Escolha **Adicionar macro** e digite um nome. O SandFly abre a tela da nova macro.
3. Escolha **Adicionar etapa**, depois o tipo de etapa, e preencha o que ela faz. Consulte [](#macros-steps).
4. Repita a etapa 3 para cada etapa.
5. Para testar a macro, escolha **Executar agora**.
6. Para executá-la com um gesto ou um atalho de teclado, escolha **Gestos e atalho do teclado**. Consulte [](#commands-assign).

Para criar as etapas fazendo-as em vez de adicioná-las, consulte [](#macros-record).

Para criar uma macro que é executada somente no app em primeiro plano, abra o menu do SandFly e escolha **Adicionar macro para este app**, ou execute o comando de mesmo nome. O SandFly abre a lista das macros desse app em **Macros** e pede o nome da nova macro. O item não é mostrado na tela de bloqueio nem enquanto o SandFly está em primeiro plano. **Adicionar macro** na categoria **Macros** da tela de um app em **Gestos** > **Gestos em apps** faz o mesmo para esse app; consulte [](#gestures-in-apps).

### A tela Macros {#macros-screen}

A tela **Macros** tem:

- **Adicionar macro**: cria uma macro para todos os apps.
- **Adicionar pasta**: cria uma pasta para macros e a abre. Consulte [](#macros-folders).
- **Adicionar app**: escolhe um app e abre a lista das macros dele, onde **Adicionar macro** cria uma macro que é executada somente nesse app.
- **Importar de arquivo** e **Exportar para arquivo**: leem macros de um arquivo ou salvam todas as macros em um. Na lista de um app, **Exportar para arquivo** salva as macros desse app. Consulte [](#api-item-files).
- **Diretório do SandFly**: macros que usuários do SandFly enviaram. Consulte [](#profiles-item-directory).
- **Mostrar como**: mostra as pastas, os apps e as macros das telas de Macros como uma **Lista** ou uma **Grade**. Lista por padrão. Em uma grade, eles aparecem como células; os títulos e as ações continuam ocupando toda a largura da tela.
- **Colunas**: enquanto **Mostrar como** está em **Grade**, o número de células em uma linha: **Automático**, ou de 2 a 6. **Automático**, o padrão, dá duas, ou três em telas com pelo menos 600 dp de largura.
- **Pastas**: as pastas das macros para todos os apps, com o número de macros em cada uma.
- **Todos os apps**: as macros para todos os apps que não estão em uma pasta.
- **Apps**: cada app que tem macros, com o número de macros dele. Escolha um app para abrir a lista dele.

A lista de um app tem **Adicionar macro**, **Adicionar pasta**, **Exportar para arquivo**, as pastas das macros desse app e as macros dele que não estão em uma pasta.

Cada macro de uma lista tem as ações de acessibilidade **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim** e **Mover antes de…**, que a movem nessa lista. **Mover antes de…** lista as outras macros da lista e move a macro para logo antes da que você escolher. Uma macro movida vai para logo antes ou depois da macro que ela ultrapassa, também no menu **Ações**, no menu da pasta dela e na categoria **Macros** de **Comandos**.

As macros também são salvas nos backups dos ajustes. Consulte [](#profiles).

#### Pastas {#macros-folders}

As pastas organizam as macros de uma lista. As macros para todos os apps e as macros de cada app têm pastas próprias. Gestos, atalhos de teclado, comandos de voz, menus e atalhos na tela inicial executam uma macro que está em uma pasta como antes. Uma pasta também é um comando, que abre um menu com as macros dela. Consulte [](#macros-folder-command).

Para colocar uma macro em uma pasta, escolha **Pasta** na tela da macro e depois a pasta. **Nenhuma pasta** tira a macro da pasta, e **Adicionar pasta** cria uma pasta e coloca a macro nela. Alterar o **App** de uma macro a tira da pasta.

A tela de uma pasta tem:

- **Adicionar macro**: cria uma macro na pasta.
- **Exportar para arquivo**: salva as macros da pasta. Consulte [](#api-item-files).
- **Gestos e atalho do teclado**: os gestos, o atalho de teclado e os menus que abrem o menu da pasta. Consulte [](#macros-folder-command).
- **Mostrar menu como**: mostra o menu da pasta como uma **Lista** ou uma **Grade**. Enquanto está em **Grade**, **Colunas** o acompanha e define o número de colunas. Consulte [](#commands-menu-grid).
- **Renomear**: renomeia a pasta. Renomeá-la com o nome de outra pasta da lista move as macros dela para essa pasta; os gestos, as teclas e os menus da pasta renomeada são removidos.
- **Excluir pasta**: exclui a pasta, depois que você confirma. As macros dela não são excluídas; elas saem da pasta. Os gestos, as teclas e os menus que abrem a pasta são removidos.
- As macros da pasta.

As pastas são salvas nos arquivos de itens, nos backups dos ajustes e na sincronização de ajustes. Uma macro importada de um arquivo sem pasta fica na pasta da macro que ela substitui. Os envios ao diretório do SandFly não incluem pastas.

#### Executar uma macro de uma pasta {#macros-folder-command}

Cada pasta é um comando na categoria **Macros**: **Pasta de macros** e o nome da pasta e, para as pastas de um app, o nome do app depois dele. O comando abre um menu com as macros da pasta, na ordem em que aparecem na tela da pasta. Escolher uma macro a executa. Uma pasta sem macros diz "Nenhum item de menu."

Para atribuir um gesto ou um atalho de teclado a uma pasta:

1. Nos ajustes do SandFly, escolha **Macros** e depois a pasta. Para uma pasta de um app, escolha primeiro o app.
2. Escolha **Gestos e atalho do teclado**.
3. Escolha **Adicionar gesto** ou escolha **Atalho do teclado**. Consulte [](#commands-assign).

Na mesma tela, **Adicionar ao menu do SandFly** e **Adicionar ao menu de borda** adicionam a pasta a um menu. No menu do SandFly e em menus personalizados, uma pasta é um submenu com as macros dela. Uma pasta também está na categoria **Macros** de **Comandos**, e nas listas de comandos de menus, de controles de leitura personalizados e de comandos de voz.

O menu lista as macros da pasta quando abre, de modo que as macros adicionadas depois à pasta aparecem nele. Renomear a pasta mantém os gestos, as teclas e os menus dela.

### A tela da macro {#macros-macro-screen}

A tela de uma macro tem:

- **Executar agora**: executa a macro. Quando o SandFly está desativado, ela mostra "O SandFly está desativado".
- **Adicionar etapa**: adiciona uma etapa. Abaixo dela, o SandFly mostra onde a etapa entra: **No fim**, **No início** ou depois de uma etapa. Uma nova etapa entra depois da última etapa que você adicionou, de modo que as etapas adicionadas depois de **Se** ou de uma repetição entram dentro do bloco dela.
- **Gravar etapas**: grava etapas onde **Adicionar etapa** as adiciona. Consulte [](#macros-record).
- **Executar somente quando**: uma condição que precisa ser atendida para a macro ser executada. **Sempre** por padrão. Quando a condição não é atendida, a macro não faz nada, e **Executar agora** diz "Macro não executada. Executar somente quando: não atendido". Consulte [](#macros-conditions).
- **App**: o app em que a macro é executada, ou **Todos os apps**, o padrão. Uma macro com um app é executada somente enquanto esse app está em primeiro plano; em outros lugares, **Executar agora** diz "Macro não executada. Só é executada em" e o nome do app.
- **Pasta**: a pasta em que a macro aparece na lista, ou **Nenhuma pasta**. Consulte [](#macros-folders).
- **Executar quando um dispositivo de áudio é conectado** e **Executar quando um dispositivo de áudio é desconectado**: executam a macro quando um dispositivo de áudio é conectado ou desconectado: **Qualquer dispositivo**, **Dispositivo Bluetooth**, **Fones de ouvido com fio**, que inclui dispositivos de áudio USB, ou um dispositivo pelo nome. A lista mostra os dispositivos conectados agora e os que foram conectados antes. **Desativado** por padrão. Consulte [](#macros-audio-devices).
- **Mostrar em Ações**: coloca a macro no menu **Ações** e no controle de leitura **Ações** de todos os itens do app dela, ou de todos os apps em **Todos os apps**, depois das ações do app. Escolhê-la ali executa a macro. Desativado por padrão.
- **Mostrar em Ações somente quando**: exibido com **Mostrar em Ações** ativado. Uma condição que precisa ser atendida para o item em foco listar a macro. Com uma condição, a macro conta como uma ação do item para **Alterar o controle de leitura automaticamente**, de modo que o controle de leitura **Ações** é selecionado nele; sem condição, não conta.
- **Parar em silêncio em Não encontrado ou Tempo esgotado**: a macro para sem fala quando o item de uma etapa não é encontrado ou um **Aguardar até** esgota o tempo. Desativado por padrão.
- **Etapas**: as etapas em ordem. As etapas dentro de um **Se** ou de uma repetição aparecem com recuo.
- **Gestos e atalho do teclado**: os gestos, as teclas de seta, as células braille e o atalho de teclado que executam a macro.
- **Adicionar à tela inicial**: adiciona um atalho na tela inicial que executa a macro na tela de onde você o abre. Renomear a macro renomeia o atalho; excluir a macro o desativa. Nem todo launcher aceita atalhos.
- **Renomear**, **Exportar para arquivo**, **Enviar ao diretório do SandFly** e **Excluir macro**. Um envio inclui as macros que a macro executa. Consulte [](#profiles-item-directory).

Escolha uma etapa para usar estas ações, que também são ações de acessibilidade da etapa: **Editar**, **Adicionar etapa após**, **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim**, **Mover antes de…** e **Excluir**. **Mover antes de…** lista as outras etapas e move a etapa para logo antes da que você escolher. Excluir um **Se** ou uma repetição também exclui os **Senão se**, o **Senão** e as etapas de fim dele, e mantém as etapas que estão dentro. Uma macro tem no máximo 200 etapas.

Quando os blocos de uma macro não combinam, como um **Se** sem **Fim do se**, a tela mostra a etapa e o problema em **Etapas**, e a macro não é executada.

### Etapas {#macros-steps}

**Adicionar etapa** oferece estas etapas:

- **Executar comando**: executa qualquer comando, exceto uma macro. Escolha uma categoria e depois o comando.
- **Tocar no item**: ativa o primeiro item na tela cujo texto ou descrição contém um texto, ignorando maiúsculas e minúsculas. Um item cujo texto inteiro é o texto vem primeiro. O SandFly espera o item aparecer, 3 segundos por padrão, definidos por **Segundos de espera pelo item**.
- **Tocar na posição**: toca na tela em um X e um Y em pixels a partir do canto superior esquerdo. Requer Android 11 ou posterior.
- **Tocar e segurar o item**: toca no centro de um item por **Segundos para segurar**, 1 segundo por padrão, e depois solta no mesmo lugar ou desliza para cima, para baixo, para a esquerda ou para a direita por uma distância em dp antes de soltar. Para botões que agem enquanto são mantidos pressionados, como o botão de mensagem de voz de um app de bate-papo. Requer Android 11 ou posterior.
- **Focar no item**: encontra um item como **Tocar no item** faz e move o foco de acessibilidade para ele, o que o lê.
- **Falar o item**: encontra um item como **Tocar no item** faz e lê o nome dele sem mover o foco.
- **Toque longo ou rolagem de um item**: dá um toque longo, rola para a frente ou rola para trás em um item um certo número de vezes. Para um item que não consegue fazer isso, o SandFly usa o item mais próximo ao redor que consegue, como uma barra de busca. Uma rolagem sem texto de item rola a maior lista da tela.
- **Falar o texto**: lê um texto.
- **Digitar texto**: digita um texto no campo de edição em foco, no cursor. Com **Substituir texto no campo**, o texto substitui o texto do campo.
- **Abrir app**: abre um app.
- **Mais etapas**: etapas que agem fora da tela. Consulte [](#macros-more-steps).
- **Aguardar**: espera um número de segundos, até 600.
- **Aguardar até**: espera até que uma condição seja atendida. **Segundos de espera** é 10 por padrão; a macro para quando o tempo se esgota.
- **Se**, **Senão se**, **Senão** e **Fim do se**: executam as etapas do primeiro ramo cuja condição é atendida. Consulte [](#macros-if).
- **Repetir**, **Repetir enquanto**, **Fim da repetição** e **Sair do loop**: executam etapas mais de uma vez. Consulte [](#macros-repeat).
- **Parar macro**: interrompe a macro.

Quando uma etapa falha, o SandFly diz "Macro interrompida. Falha:" e a etapa, e a macro para. Quando o item de uma etapa não é encontrado, o SandFly diz "Macro interrompida. Não encontrado:" e o texto do item. Um **Aguardar até** que esgota o tempo diz "Macro interrompida. Tempo esgotado:" e a etapa. Com **Parar em silêncio em Não encontrado ou Tempo esgotado** ativado, a macro para sem fala nesses dois casos.

#### Encontrar itens {#macros-find-items}

As etapas e os testes que encontram um item têm estes campos:

- **Texto do item**: o texto a procurar.
- **Expressão regular**: lê **Texto do item** como uma expressão regular, comparada em qualquer parte do texto e ignorando maiúsculas e minúsculas. Grupos repetidos não podem conter repetição nem `|`, como `(a+)+`. Consulte [](#speech-regular-expressions).
- **Corresponder em**: onde procurar. **Qualquer texto**, o padrão, ou somente **Texto**, **Descrição**, **Dica**, **Estado**, **Dica de ferramenta** ou **ID do recurso**. Um ID de recurso corresponde com ou sem o pacote, de modo que `send` corresponde a `com.example:id/send`.
- **Tipo de item**, exceto em **Foco dentro de um item**: **Qualquer tipo**, o padrão, ou somente itens que são **Clicável**, **Clicável com toque longo**, **Editável**, **Rolável**, **Ajustável**, **Marcável**, **Marcado**, **Selecionado**, **Título** ou **Ativado**. Com **Clicável**, **Tocar no item** toca em um botão e não em um título com o mesmo texto. Os testes pedem o tipo de item depois do texto.

Para ver o que um item tem em cada campo e quais tipos de item ele é, use **Inspecionar item em foco**. Consulte [](#macros-inspect).

#### Mais etapas {#macros-more-steps}

- **Tocar som**: toca um dos sons do SandFly.
- **Vibrar** e **Tocar tom**.
- **Copiar texto**: copia um texto para a área de transferência.
- **Abrir link**: abre um endereço.
- **Abrir página de configurações**: abre uma página das configurações do Android, como Wi-Fi, Bluetooth ou Bateria.
- **Compartilhar texto**: abre a tela de compartilhamento com um texto.
- **Definir volume**: define o volume de um fluxo em porcentagem, como mídia, toque ou acessibilidade.
- **Definir modo de campainha**: normal, vibrar ou silencioso.
- **Configuração do dispositivo**: altera um controle do painel de configurações rápidas do SandFly, como Wi-Fi, a lanterna, Não perturbe ou o brilho: **Ativar**, **Desativar** ou **Ativar ou desativar** para um interruptor; um número, uma porcentagem como 50% ou +1 ou -1 para um controle deslizante; uma opção, ou a próxima, para uma escolha. Consulte [](#display).
- **Tecla de mídia**: **Reproduzir ou pausar**, **Reproduzir**, **Pausar**, **Próxima faixa**, **Faixa anterior**, **Parar**, **Retroceder** ou **Avançar**.
- **Definir temporizador**: um número de segundos, até 86.400, com uma etiqueta opcional.
- **Definir alarme**: um horário como 08:30, com uma etiqueta opcional.
- **Ligar**: liga para um número de telefone.
- **Enviar mensagem**: escreve uma mensagem para um número de telefone.
- **Abrir câmera**: para uma foto ou um vídeo.
- **Pressionar teclas**: pressiona teclas, como `tab enter`. Requer o Shizuku. Consulte [](#updates-shizuku).
- **Mostrar mensagem**: mostra uma caixa de diálogo com um texto e espera até você fechá-la.
- **Definir valor**: guarda um texto como um valor com um nome.
- **Buscar link**: guarda como um valor o texto de um endereço https.
- **Traduzir texto**: traduz um texto para o idioma do dispositivo e o guarda como um valor. Consulte [](#translation).
- **Perguntar à IA**: envia um texto, como `Summarize this: {clipboard}`, ao serviço de IA em uso e guarda a resposta como um valor. Somente texto, sem captura de tela. Com o SandFly Pro, a solicitação conta para a cota mensal. Quando não há serviço de IA ou a solicitação falha, a macro para. Consulte [](#descriptions-ai-services).

Os nomes de valores usam letras, algarismos, pontos, hifens e sublinhados. Os valores são mantidos entre execuções, para todas as suas macros em conjunto.

Os textos de **Falar o texto**, **Digitar texto** e das etapas acima podem conter valores como `{name}`, e estes valores que toda execução tem: `{item}`, o texto do item em foco; `{clipboard}`; `{time}`; `{date}`; `{battery}`, o nível da bateria; `{audio}`, os nomes dos dispositivos de áudio conectados, como fones de ouvido Bluetooth, separados por vírgulas; e `{device.wifi}` e semelhantes, o estado de uma configuração do dispositivo.

Para adicionar um valor a um texto, escolha **Inserir valor** abaixo do campo de edição e depois o valor. Os valores que as suas etapas guardam aparecem primeiro. O SandFly digita o nome do valor no cursor, entre chaves. Um texto pode ter até 10.000 caracteres, e um valor também.

### Condições {#macros-conditions}

Uma condição é uma lista de testes. **Se**, **Senão se**, **Repetir enquanto**, **Aguardar até**, **Executar somente quando** e **Mostrar em Ações somente quando** têm uma cada. Escolha a etapa, ou o ajuste, para abrir a condição dela.

A tela da condição tem **Adicionar teste** e **Testes** e, para **Aguardar até**, **Segundos de espera**. Uma condição sem testes é sempre atendida.

Os testes são:

- **Item na tela**: um item na tela com um texto, e de um tipo de item se você escolher um. Consulte [](#macros-find-items).
- **Item focado**: o item com o foco de acessibilidade, ou os itens dentro dele, têm um texto, um tipo de item ou ambos. O texto é opcional.
- **Foco dentro de um item**: o item em foco está dentro de um item com um texto, ou é um, como um reprodutor de vídeo encontrado pelo ID do recurso.
- **App em primeiro plano**: um app está em primeiro plano.
- **Teclado visível**: o teclado na tela é exibido.
- **Tela bloqueada**: a tela de bloqueio é exibida.
- **Valor**: um valor contém um texto ou, com **Contém** vazio, está definido. O nome também pode ser um dos valores que toda execução tem, sem chaves, como `battery`, `audio` ou `device.bluetooth`; uma configuração do dispositivo que é um interruptor é `on` ou `off`, então `device.bluetooth` indica se o Bluetooth está ligado, e não se um dispositivo está conectado. `audio` está definido enquanto um dispositivo de áudio está conectado. Com **Expressão regular**, o texto é uma expressão regular, procurada em qualquer parte do valor e sem diferenciar maiúsculas de minúsculas. Consulte [](#speech-regular-expressions).

Quando uma condição tem testes, **Adicionar teste** pergunta primeiro **Unir com e** ou **Unir com ou**. Escolha um teste para usar estas ações:

- **Editar**.
- **Mudar para**: inverte o teste, como **Teclado oculto**, **Tela desbloqueada**, **Nenhum item na tela** ou **App fora de primeiro plano**.
- **Unir com e** ou **Unir com ou**, para os testes depois do primeiro.
- **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim**, **Mover antes de…** e **Excluir**.

O "e" vem antes do "ou": a condição é atendida quando todos os testes de um dos grupos que o "ou" separa são atendidos. Uma condição tem no máximo 20 testes.

#### Se {#macros-if}

**Adicionar etapa** > **Se** pede um teste e adiciona **Se** com o seu **Fim do se**. As etapas que você adiciona em seguida ficam entre eles. **Senão se** adiciona outro ramo com uma condição, e **Senão**, um ramo para quando nenhuma condição anterior é atendida. **Senão se** ou **Senão** adicionado logo depois de **Fim do se** entra antes dele.

#### Repetir {#macros-repeat}

- **Repetir**: executa as etapas até **Fim da repetição** um certo número de vezes, de 1 a 1.000.
- **Repetir enquanto**: executa as etapas até **Fim da repetição** enquanto uma condição é atendida, até 1.000 vezes em uma execução da macro. Depois de 1.000 vezes, o SandFly diz "Macro interrompida. Repetida 1000 vezes:" e a etapa, e a macro para. Quando uma etapa com um item falha dentro de **Repetir enquanto** e a condição deixa de ser atendida, a repetição termina e a macro continua depois de **Fim da repetição**.
- **Sair do loop**: continua depois do **Fim da repetição** da repetição em que está.

**Adicionar etapa** adiciona uma repetição com o seu **Fim da repetição**, e as etapas que você adiciona em seguida entram dentro dela.

Para rolar uma lista até um item aparecer e depois abri-lo:

1. Adicione **Repetir enquanto** com o teste **Item na tela**, o texto do item e **Mudar para**, de modo que apareça **Nenhum item na tela**.
2. Adicione **Toque longo ou rolagem de um item**, **Rolar para a frente**, sem texto de item.
3. Depois de **Fim da repetição**, adicione **Tocar no item** com o texto do item.

### Gravar uma macro {#macros-record}

O SandFly pode gravar as etapas de uma macro enquanto você as faz nos apps.

Para gravar uma nova macro:

1. Vá para a tela onde a macro começa.
2. Use o comando **Gravar uma macro**, na categoria **Macros**. Atribua-o antes a um gesto ou adicione-o ao menu do SandFly. Consulte [](#commands-assign) e [](#commands-edit-menu).
3. O SandFly cria uma macro chamada "Gravada em" com a data e a hora e mostra a notificação **Gravando etapas da macro**.
4. Faça as etapas.
5. Para parar, use **Gravar uma macro** de novo, use **Parar macro** ou abra a notificação. O SandFly abre a macro e lista as etapas gravadas.
6. Escolha **Salvar** para adicionar as etapas, **Gravar novamente** para recomeçar ou **Cancelar**. **Cancelar** exclui a macro.

Para gravar etapas em uma macro existente, escolha **Gravar etapas** na tela dela. O SandFly volta para o app que estava aberto antes dos ajustes, ou abre o app da macro, e grava. As etapas entram onde **Adicionar etapa** adiciona uma etapa.

O SandFly grava toques e toques longos em itens, por toque ou com o SandFly, rolagens, texto digitado, apps abertos pelo launcher e os comandos **Voltar**, **Página inicial**, **Visão geral**, **Notificações**, **Configurações Rápidas**, **Todos os apps**, **Selecionar tudo**, **Copiar**, **Recortar** e **Colar**. Um comando de notificações, Configurações Rápidas, visão geral ou todos os apps usado no fim para parar a gravação não é incluído. O texto digitado em campos de senha e as telas do SandFly não são gravados.

As etapas gravadas também guardam o que as ações implicam:

- Rolagens em uma lista seguidas de um toque em um item dela viram um **Repetir enquanto** que rola até o item estar na tela e depois o toque.
- Uma ação, ou uma sequência de ações, feita várias vezes seguidas vira um **Repetir**, ou um **Repetir enquanto** o primeiro item tocado está na tela quando ele tinha sumido depois da última vez.
- Um toque que ativa ou desativa um interruptor ou uma caixa de seleção é executado somente quando ele está desativado ou ativado.
- Um toque no launcher que abriu um app vira **Abrir app**.
- Quando a primeira ação está no app que estava em primeiro plano no início, a macro abre esse app primeiro quando ele não está em primeiro plano.

As etapas gravadas encontram os itens pelo texto inteiro, como uma expressão regular. Edite as etapas depois para que encontrem itens por parte do texto.

### Executar uma macro {#macros-run}

- Um gesto, atalho de teclado, tecla de seta ou célula braille atribuído a ela. Consulte [](#commands-assign).
- Um item de menu: adicione a macro ao menu do SandFly, a um menu personalizado ou a um controle de leitura personalizado, a partir da categoria **Macros**. Consulte [](#commands).
- O menu ou o controle de leitura **Ações**, com **Mostrar em Ações** ativado.
- Um atalho na tela inicial, com **Adicionar à tela inicial**.
- Um comando de voz: diga o nome da macro, ou "executar a macro" e o nome. Um comando de voz personalizado também pode executá-la. Consulte [](#voice-commands).
- Um dispositivo de áudio que se conecta ou se desconecta, com **Executar quando um dispositivo de áudio é conectado** ou **Executar quando um dispositivo de áudio é desconectado**. Consulte [](#macros-audio-devices).
- **Executar agora** na tela da macro.

Na categoria **Macros** das listas de comandos, como quando você adiciona um gesto, um atalho de teclado ou teclas da linha braille, as macros aparecem por pasta e por app, nesta ordem:

- Cada pasta das macros para todos os apps, com o nome **Pasta de macros** e o nome da pasta.
- **Todos os apps**: as macros para todos os apps que não estão em uma pasta.
- Para cada app: cada uma das suas pastas, com o nome **Pasta de macros**, o nome da pasta e o nome do app, e depois o app, com as macros dele que não estão em uma pasta.
- **Macros**: os comandos de pasta, **Parar macro** e **Gravar uma macro**.

Iniciar uma macro interrompe a macro que está em execução. O comando **Parar macro** interrompe a macro em execução. Excluir uma macro a remove dos gestos, das teclas e dos menus que a executam.

### Executar uma macro quando um dispositivo de áudio é conectado {#macros-audio-devices}

Para executar uma macro quando fones de ouvido são conectados, como uma com uma etapa **Falar o texto** que diz `{battery}` e uma etapa que executa o comando **Ler notificações**:

1. Abra a macro.
2. Escolha **Executar quando um dispositivo de áudio é conectado**.
3. Escolha **Qualquer dispositivo**, **Dispositivo Bluetooth**, **Fones de ouvido com fio** ou o nome do dispositivo.

A macro é executada cerca de 1,5 segundo depois que o dispositivo se conecta, com a tela ligada ou desligada, e também com o telefone bloqueado. Um dispositivo que se desconecta e se conecta de novo nesse intervalo não a executa. Ela não é executada para dispositivos já conectados quando o SandFly inicia, enquanto o SandFly está em pausa, nem enquanto outra macro é executada. **Executar somente quando** e **App** continuam valendo. Quando um dispositivo executa várias macros, elas são executadas uma depois da outra.

Uma execução iniciada dessa forma tem estes valores: `{audio.device}`, o nome do dispositivo; `{audio.type}`, `bluetooth` ou `wired`; e `{audio.connected}`, `on` quando ele se conectou e `off` quando se desconectou.

### Inspecionar itens para macros {#macros-inspect}

**Inspecionar item em foco**, um comando da categoria **Configurações do desenvolvedor**, abre **Detalhes do item** para o item em foco. A janela tem estes títulos:

- **Textos**: o texto, a descrição, a dica e o estado do item, com os nomes que **Corresponder em** usa.
- **Tipos de item**: os tipos de item que o item é, como **Clicável** ou **Título**.
- **Itens dentro**: os textos dos itens que estão dentro dele.
- **Detalhes do script**: o ID do recurso, a função, a classe e outros detalhes que os scripts usam.
- **Propriedades**: os estados, como marcado, que pode receber foco ou senha; as ações, com as etiquetas que o app dá a elas; a linha e a coluna em uma lista ou tabela; os limites na tela; o tipo e o título da janela; o número de itens diretamente dentro dele; e a profundidade, o número de itens dentro dos quais o item está.
- **App**: o app, a atividade e a janela.

Ative uma linha para copiar o valor dela. **Copiar tudo** copia todos os detalhes como texto. Em versões com scripts, **Adicionar regra para este item** abre o construtor de scripts com o item. Consulte [](#scripts).

**Copiar detalhes do item** copia os mesmos detalhes sem abrir a janela e diz "Detalhes do item copiados". **Copiar árvore de tela** copia todos os itens da tela como texto, uma linha para cada item com a classe, o ID, a função, os estados e os textos dele, para escrever scripts.

**Inspecionar item em foco**, **Copiar detalhes do item** e **Copiar árvore de tela** podem ser adicionados ao menu do SandFly; eles ficam desativados por padrão. Para inspecionar um item, mova o foco para ele, abra o menu do SandFly e escolha **Inspecionar item em foco**: a janela mostra o item que tinha o foco antes do menu.
