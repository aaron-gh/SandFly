## Scripts e etiquetas personalizadas {#scripts}

Um script muda o funcionamento do SandFly em um app ou em todos os apps, ou acrescenta comandos ao SandFly. Um script pode renomear ou ocultar itens, mudar o que o SandFly diz, adicionar ações, gestos e atalhos de teclado e executar etapas quando algo acontece na tela. Você pode instalar scripts que outras pessoas escrevem ou criar os seus no criador de scripts, sem escrever código.

Uma etiqueta personalizada é um nome que você dá a um item que não tem nome ou que tem um nome errado, como um botão sem etiqueta.

Os scripts são executados somente em telefones e tablets. Em relógios e TVs, o SandFly diz "Os scripts não estão disponíveis neste dispositivo".

Para escrever scripts em Lua, consulte [](#api-scripting).

### Scripts {#scripts-overview}

**Scripts**, nos ajustes do SandFly, lista os scripts instalados em dois grupos:

- **Scripts de apps**: scripts que são executados nos apps que eles nomeiam.
- **Plug-ins globais**: scripts que são executados em todos os apps.

Cada script mostra se está ativado, onde é executado e qual é a versão dele. Selecione um script para abrir a página dele. Consulte [](#scripts-manage).

A tela **Scripts** também tem:

- **Desativar todos os scripts**: interrompe todos os scripts. Os scripts continuam instalados e mantêm os próprios interruptores.
- **Novo script**: cria um script no criador de scripts. Consulte [](#scripts-builder).
- **Novo script a partir de código**: instala um script que você digita como código. Consulte [](#scripts-code).
- **Criar um script com o SandFly Pro**: o SandFly Pro escreve um script a partir da sua descrição. Consulte [](#scripts-builder-pro).
- **Importar script**: instala um arquivo de script. Consulte [](#scripts-install).
- **Diretório do SandFly**: scripts que usuários do SandFly enviaram. Consulte [](#scripts-directory).
- **Fontes de script**: lista os lugares onde encontrar scripts. Consulte [](#scripts-sources).
- **Atualizar scripts automaticamente** e **Verificar atualizações**. Consulte [](#scripts-updates).
- **Adicionar o script de exemplo**: instala um script que diz o nome de cada app para o qual você muda, como um script para você começar. Ele aparece até você instalá-lo.

Os scripts não alteram as telas do próprio SandFly, como os ajustes do SandFly. Os scripts param enquanto a tela está desligada, exceto os scripts que você permite que continuem em execução, e enquanto o SandFly está pausado.

### Instalar um script {#scripts-install}

Um script é um arquivo `.lua` de até 1 MB ou um arquivo `.zip` de até 5 MB com um arquivo `main.lua` dentro dele.

Para instalar um arquivo de script:

1. Vá para **Scripts** > **Importar script**.
2. Escolha o arquivo `.lua` ou `.zip`.
3. Revise a caixa de diálogo de instalação e selecione **Instalar**. Consulte [](#scripts-install-dialog).

Você também pode abrir ou compartilhar um arquivo de script, ou um link `https` para ele, com **Instalar script do SandFly**, por exemplo a partir de um app de mensagens, de um gerenciador de arquivos ou dos downloads de um navegador. Para um link que outro app envia, o SandFly mostra o endereço e só baixa o script depois que você seleciona **Fazer o download**. Um link para um repositório inteiro não funciona: abra o script no repositório e depois compartilhe o link dele.

#### Encontrar scripts em fontes de script {#scripts-sources}

Uma fonte de script é um repositório público de scripts no GitHub, no GitLab, no Codeberg, no Gitea ou no Bitbucket. **Scripts** > **Fontes de script** lista as fontes. O repositório de scripts do SandFly está na lista por padrão.

Para adicionar uma fonte:

1. Vá para **Scripts** > **Fontes de script** > **Adicionar fonte**.
2. Digite o endereço do repositório, ou de uma ramificação ou pasta dele, como `github.com/owner/repository`.
3. Selecione **Adicionar**.

Selecione uma fonte para listar os scripts dela. Selecione um script para baixá-lo e abrir a caixa de diálogo de instalação. Se a lista não puder ser carregada, selecione **Tentar novamente**. **Remover fonte** remove a fonte da lista; os scripts instalados a partir dela continuam instalados.

#### Diretório do SandFly {#scripts-directory}

O diretório do SandFly reúne scripts, temas de som e itens do SandFly, como macros, que usuários do SandFly enviam; para os itens, consulte [](#profiles-item-directory). **Scripts** > **Diretório do SandFly** lista os scripts dele, com a versão, se o SandFly os assinou, quem os enviou, a categoria, a nota e a descrição. **Pesquisar** encontra scripts por nome, autor ou quem os enviou. **Categoria** lista os scripts de uma categoria, ou os que não têm categoria. **Ordenar por** ordena a lista: **Nome, de A a Z**, **Nome, de Z a A**, **Adicionados mais recentemente**, **Atualizados recentemente**, **Mais bem avaliados** ou **Mais baixados**; a ordem vale para todas as listas do diretório. **Mostrar mais** carrega os 50 seguintes.

Selecione um script e depois:

- **Instalar**: baixa o script e abre a caixa de diálogo de instalação.
- **Avaliações**: lista as avaliações dele; consulte [](#scripts-directory-reviews).
- **Denunciar**: envia um motivo ao desenvolvedor do SandFly, como um malware ou um conteúdo que não pertence ao diretório.

Para enviar um script, abra a página dele em **Scripts** e selecione **Enviar ao diretório do SandFly**. Os envios precisam de uma conta do SandFly; se nenhuma estiver conectada, o SandFly pede que você entre primeiro. Consulte [](#sandfly-account).

Antes de cada envio, o SandFly mostra uma mensagem sobre o direito de distribuição. Envie somente conteúdo que você criou ou que você tem permissão para compartilhar. Para enviar, selecione **Concordar e enviar**. Um envio com arquivos que o SandFly lista como não pertencentes a quem envia, como os sons de outro leitor de tela, é recusado, e um aviso é adicionado à conta.

Um script é identificado pelo `id` do manifesto dele. A primeira conta que envia um `id` é a dona dele; somente essa conta pode enviar versões mais novas. Cada envio precisa de uma `version` maior do que as versões anteriores. Envios iguais a um script que já está no diretório são recusados, mesmo com outro `id` ou nome.

Depois de enviar um item sem categoria, selecione **Escolher categoria** para listá-lo em uma. O desenvolvedor do SandFly mantém a lista de categorias e pode mover um envio para outra categoria. Uma versão nova mantém a categoria da anterior.

Em **Envios**, **Conta do SandFly** permite entrar, mudar o nome mostrado nos envios ou sair. **Seus envios** lista o que você enviou, com a categoria, os downloads e a nota; selecione um item e depois **Avaliações** para ler as avaliações dele, **Categoria** para mudar a categoria dele ou **Excluir** para excluí-lo do diretório. As cópias instaladas continuam instaladas. **Notificações de avaliações** lista as notificações da conta conectada; consulte [](#scripts-directory-reviews).

O desenvolvedor do SandFly pode assinar scripts do diretório, remover envios e impedir que contas enviem conteúdo. Uma conta banida continua funcionando na sincronização de configurações. Uma versão nova de um script não é assinada até o desenvolvedor do SandFly assiná-la. Consulte [](#scripts-updates).

Quando o desenvolvedor do SandFly exclui, restaura, assina ou remove a assinatura de um envio seu, você recebe um e-mail no endereço da sua conta do SandFly. **Seus envios** mostra o motivo de uma exclusão.

#### Avaliações no diretório do SandFly {#scripts-directory-reviews}

Todo script, tema de som e item do diretório do SandFly pode receber uma nota de 1 a 5 estrelas e ser avaliado. As listas mostram a nota média e o número de avaliações de cada envio. **Avaliações** lista as avaliações de um envio, das mais novas para as mais antigas, cada uma com a nota, o autor, a data, a versão avaliada e a resposta de quem enviou.

- **Escrever uma avaliação**: escolha uma **Nota** e digite o **Texto da avaliação**, que pode ficar vazio. As avaliações precisam de uma conta do SandFly; uma avaliação por conta e por envio. Seus próprios envios não podem ser avaliados. Depois de escrita, **Sua avaliação** aparece em primeiro lugar na lista.
- Selecione uma avaliação para abri-la. Selecione a avaliação de novo para **Editar avaliação** e **Excluir avaliação** (a sua), **Responder** (quem enviou o item) ou **Denunciar**. Em **Resposta**, quem enviou edita ou exclui a própria resposta, e as outras pessoas a denunciam.
- Toda edição é guardada. **Versões da avaliação** e **Versões da resposta** listam todas as versões de uma avaliação ou resposta, com a data e a nota; as versões que o desenvolvedor do SandFly escreveu dizem **editada pelo SandFly**.
- Excluir sua avaliação ou resposta exclui também as versões anteriores dela. A resposta a uma avaliação excluída é excluída junto.

O desenvolvedor do SandFly pode editar e excluir avaliações e respostas e excluir as versões anteriores delas. Uma avaliação ou resposta excluída pelo SandFly é mostrada ao autor dela como **Removido pelo SandFly** com o motivo, e não pode ser editada nem escrita de novo.

**Notificações de avaliações**, em **Envios**, lista:

- avaliações novas e editadas dos seus envios;
- respostas novas e editadas às suas avaliações;
- alterações que o desenvolvedor do SandFly fez nas suas avaliações e respostas, com o motivo.

Selecione uma notificação para abrir a avaliação. Enquanto o SandFly está ativado e uma conta está conectada, o SandFly verifica a cada hora se há notificações novas e mostra cada uma como uma notificação do Android no canal **Diretório do SandFly**; mais de 5 de uma vez são mostradas como uma só. As notificações de antes de a conta ser conectada neste telefone aparecem na lista, mas não são mostradas. Abrir **Notificações de avaliações** as marca como lidas.

#### Revisar um script antes de instalar {#scripts-install-dialog}

Antes de instalar um script, o SandFly mostra na caixa de diálogo de instalação:

- De onde o script veio: um arquivo, um link, uma fonte de script, o diretório do SandFly ou **Incluído no SandFly.**
- Se o SandFly assinou o script. O SandFly assina os scripts do próprio repositório e os scripts do diretório do SandFly que o desenvolvedor do SandFly verificou. Um script assinado mostra **Assinado pelo SandFly.** não importa de onde veio. Os outros scripts mostram **Não assinado pelo SandFly.** Um script assinado que foi alterado depois da assinatura mostra que a assinatura não corresponde. O autor indicado em um script é o que a pessoa que o escreveu colocou ali; somente a assinatura mostra que um script vem do SandFly.
- **Pode:** as permissões de que o script precisa. As permissões marcadas com "Permita apenas para scripts confiáveis" dão ao script acesso a dados sensíveis ou a todo o SandFly. Consulte [](#scripts-permissions).
- **Acrescenta:** os comandos que o script acrescenta, com os gestos, as teclas, os itens do menu do SandFly e os controles de leitura deles.

Se o script foi feito para uma versão diferente do SandFly, a caixa de diálogo diz que partes dele podem não funcionar, e o botão passa a ser **Instalar mesmo assim**.

Importar um script que já está instalado o atualiza e mantém os dados e os ajustes dele. A caixa de diálogo diz qual versão ele substitui, lista as permissões novas e avisa quando a versão nova tem outro autor.

### Atualizar scripts {#scripts-updates}

Com **Atualizar scripts automaticamente** ativado, o SandFly verifica uma vez por dia se há versões mais novas dos scripts instalados nas fontes deles. Para verificar agora, vá para **Scripts** > **Verificar atualizações**.

Com **Atualizar scripts automaticamente** ativado, o SandFly instala uma versão mais nova sem perguntar quando ela tem o mesmo autor, não precisa de permissões novas, é feita para esta versão do SandFly e vem da fonte do script. Uma versão mais nova do repositório do SandFly ou do diretório do SandFly é instalada sem perguntar somente se o SandFly a assinou, e nesse caso ela pode ter outro autor.

Os scripts instalados a partir do repositório do SandFly são atualizados a partir do diretório do SandFly quando ele tem um script com o mesmo ID que o SandFly assinou. Os scripts que o SandFly publicou são mantidos ali por outras pessoas. **Atualizar scripts automaticamente** vem ativado por padrão.

As outras versões mais novas são listadas em **Atualizações** na tela **Scripts**. Selecione uma para abrir a caixa de diálogo de instalação.

### Gerenciar um script instalado {#scripts-manage}

Vá para **Scripts** e selecione o script. A página dele tem:

- **Ativar**: ativa ou desativa o script.
- **Continuar em execução com a tela desligada**: mantém o script em execução enquanto a tela está desligada, como em um relógio falante. Aparece somente para scripts que oferecem isso e vem desativado quando você instala o script.
- O nome, a descrição, a versão e o autor do script, e onde ele é executado.
- **Ver código**: mostra o arquivo `main.lua` do script, com o manifesto. Consulte [](#scripts-code).
- **Editar código**: altera o código do script. Não aparece para scripts criados no criador de scripts. Consulte [](#scripts-code).
- **Editar no criador de scripts**, para um script criado no criador de scripts, ou **Copiar para o criador de scripts** para os outros scripts. Consulte [](#scripts-builder-manage).
- **Alterar com o SandFly Pro**: aparece para um script criado no criador de scripts, com o SandFly Pro. Consulte [](#scripts-builder-pro).
- **Compartilhar**: envia o arquivo do script para outro app pela planilha de compartilhamento do Android: um arquivo `.lua` ou um arquivo `.zip` para um script de vários arquivos. O arquivo é instalado com **Importar script**.
- **Compatibilidade**: aparece quando o script foi feito para uma versão diferente do SandFly.
- **Abrir página inicial**: abre a página da web do script, depois que você confirma o endereço.
- **Configurações**: os ajustes do script, se ele tiver algum. Um ajuste de comando abre a lista de comandos usada para gestos, com a pesquisa dela e com as opções do próprio script em primeiro lugar.
- **Permissões**: um interruptor para cada permissão de que o script precisa. Consulte [](#scripts-permissions).
- **Comandos**: os comandos do script e os gestos e teclas deles. Consulte [](#scripts-commands).
- **Executar mais cedo** e **Executar mais tarde**: a ordem dos scripts que alteram a mesma fala. Os scripts de apps são executados primeiro.
- **Registro**: a saída e os erros do script desde que o SandFly foi iniciado. Consulte [](#scripts-log).
- **Limpar dados armazenados**: exclui os dados que o script salvou, depois que você confirma.
- **Remover**: exclui o script, com o código, os dados e os ajustes dele, depois que você confirma.

#### Ver e editar o código de um script {#scripts-code}

**Ver código**, na página de um script, mostra o arquivo `main.lua` dele, com o manifesto no início, como um texto que você pode ler por linha, palavra e caractere e selecionar.

**Editar código**, na página de um script que não foi criado no criador de scripts, abre o mesmo arquivo em um campo de edição. **Salvar** verifica o código como **Importar script** verifica um arquivo de script e substitui o código do script instalado. O script mantém o interruptor, as permissões, os gestos, as teclas, os ajustes e os dados armazenados, e é executado de novo com o código novo. O `id` do manifesto precisa continuar o mesmo. Se o código pedir permissões que o script não pedia, a caixa de diálogo de instalação as lista primeiro. Consulte [](#scripts-install-dialog). Os outros arquivos de um script que veio de um arquivo `.zip` permanecem como estão.

**Novo script a partir de código**, na tela **Scripts**, abre um campo de edição vazio. Digite um arquivo `main.lua` inteiro, com `local manifest = { ... }` antes do código, e selecione **Salvar**. O SandFly verifica o código como verifica um arquivo de script e mostra a caixa de diálogo de instalação. Um manifesto com o `id` de um script instalado atualiza esse script.

Se o código não puder ser instalado, **Script não salvo** mostra o motivo, e o código continua aberto para você alterá-lo. Se você voltar com alterações que não foram salvas, abre-se **Descartar alterações?**: escolha **Descartar** ou **Continuar editando**.

Com **Atualizar scripts automaticamente** ativado, uma versão mais nova da fonte do script substitui o código alterado com **Editar código**. Consulte [](#scripts-updates).

Para escrever scripts, consulte [](#api-scripting).

#### Permissões de scripts {#scripts-permissions}

Um script só pode usar as permissões listadas nele. Na página de um script, em **Permissões**, você pode desativar cada permissão. Desativar uma permissão interrompe as partes do script que precisam dela.

As permissões são:

- **Ler a tela**
- **Clicar, rolar, digitar e mover o foco**
- **Receber e alterar a fala do SandFly**
- **Ler campos de senha**: isso também cobre senhas copiadas que um app marca como confidenciais. Sem essa permissão, as macros de um script param em um passo que usa `{clipboard}` ou testa a área de transferência quando o SandFly encontra uma senha assim ali. Para um script feito no criador de scripts, adicione a permissão em **Código** > **Permissões extras**.
- **Adicionar gestos, teclas, itens de menu e controles de leitura, e executar os comandos do SandFly**
- **Usar a internet**
- **Ler e alterar a área de transferência**
- **Voltar ou ir para a tela inicial, abrir notificações, listar e abrir apps, configurações e links, enviar intents para apps, mudar o volume, o modo de campainha e configurações do dispositivo como Wi-Fi e lanterna, controlar mídia, definir temporizadores e alarmes e iniciar chamadas e mensagens**
- **Ler e alterar notificações lidas em voz alta**
- **Ver todas as atividades em todos os apps, incluindo a digitação**
- **Mostrar caixas de diálogo sobre qualquer app**: um script também pode abrir janelas próprias, com o nome do script nos apps recentes.
- **Ler, alterar e excluir arquivos no armazenamento compartilhado**: na primeira vez que você usa uma parte do script que precisa disso, uma caixa de diálogo diz "Este script precisa de “Acesso a todos os arquivos” para o SandFly." Selecione **Abrir configurações** e depois ative Acesso a todos os arquivos para o SandFly nos ajustes do Android. Os scripts que executam código Java também recebem esse acesso, e a caixa de diálogo os lista. As pastas dos apps ficam de fora. Precisa do Android 11 ou posterior.
- **Executar código Java com todo o acesso do SandFly, em qualquer app**: nenhuma outra permissão limita um script que tem esta permissão.

Permita as permissões de internet, área de transferência, senhas, ações do sistema, notificações, todas as atividades, caixas de diálogo, armazenamento compartilhado e código Java somente para scripts de pessoas em quem você confia.

#### Comandos de scripts {#scripts-commands}

Um script pode acrescentar comandos, que você pode executar com um gesto, um atalho de teclado, o menu do SandFly ou controles de leitura. Os comandos dos scripts instalados também estão no grupo **Scripts** de **Comandos**, onde você pode atribuí-los como os outros comandos. Consulte [](#commands). As listas de comandos, como a lista de um gesto, **Gestos em apps**, atalhos de teclado, menus, macros e comandos de voz, mostram os scripts em **Scripts**, cada um com os próprios comandos. Em outros lugares, como no comando que um gesto executa e nos resultados de pesquisa, um comando de script aparece com o nome "Nome do script: comando".

Um script também pode acrescentar controles de leitura que listam ações para o item com foco, como os controles de reprodução de uma mensagem de voz. **Controles de leitura** os lista em **Scripts**, onde você pode adicioná-los, removê-los e movê-los. Consulte [](#commands-reading-control-groups).

Para mudar os gestos e as teclas de um comando de script:

1. Vá para **Scripts**, selecione o script e depois selecione o comando em **Comandos**.
2. Escolha uma destas opções:
   - Um gesto ou uma tecla da lista: **Desativar** mantém o comando do SandFly desse gesto ou dessa tecla. **Remover** o remove do comando.
   - **Faça o gesto ou pressione as teclas**: atribui o próximo gesto que você fizer ou as teclas que você pressionar com o modificador do SandFly.
   - **Escolher gesto**: lista os gestos.
   - **Digitar teclas**: digite teclas como `sf+shift+n`, `sf+t`, `s` ou `shift+n`.
   - **Restaurar padrões**: devolve os gestos e as teclas do script. Aparece depois que você os altera.

Enquanto um script é executado, as teclas dele têm prioridade sobre as do SandFly, e os gestos dele têm prioridade sobre os do SandFly na ordem de **Gestos** > **Ordem dos gestos**; consulte [](#gestures-order). Alguns scripts são carregados somente para executar um comando; os comandos deles estão apenas em **Comandos**. Se você executar um comando de um script que não está em execução na tela atual, o SandFly diz "Script não está em execução nesta tela".

#### Registro e erros de scripts {#scripts-log}

**Registro**, na página de um script, lista a saída e os erros do script desde que o SandFly foi iniciado, com a hora de cada entrada. **Copiar registro** o copia, por exemplo para enviá-lo ao autor do script. **Limpar registro** o esvazia.

Um script que tem erros repetidos é desativado, e o SandFly diz "<nome> foi desativado após erros repetidos. Veja o registro em Scripts."

### Desativar scripts {#scripts-turn-off}

- Para desativar um script, desative **Ativar** na página dele.
- Para desativar todos os scripts, ative **Scripts** > **Desativar todos os scripts**. Cada script mantém o próprio interruptor para quando você ativar os scripts de novo.

O comando **Ativar ou desativar todos os scripts**, no grupo **SandFly** de comandos, faz o mesmo que **Desativar todos os scripts** e diz "Scripts desativados" ou "Scripts ativados". Use-o se um script impedir você de usar um app. Consulte [](#commands).

### Criar um script {#scripts-builder}

O criador de scripts cria um script sem código. Para começar um:

1. Vá para **Scripts** > **Novo script**.
2. Digite um nome e selecione **OK**.

O criador de scripts abre. Cada alteração é salva e vale na hora. As partes do script ficam em grupos na tela dele:

- **Nome**: o nome do script.
- **Apps**: os apps em que o script é executado. Sem nenhum, ele é executado em **Todos os apps**. **Adicionar app** adiciona um app; cada app pode ser limitado com **Somente na atividade** ou **Somente na janela**.
- **Regras**: alteram itens. Consulte [](#scripts-builder-rules).
- **Controles de leitura**: controles de leitura que se movem entre itens de um tipo. **Adicionar controle de leitura** adiciona um, com o item para o qual ele se move.
- **Comandos**: etapas executadas por um gesto, teclas, o menu do SandFly ou um controle de leitura. Consulte [](#scripts-builder-commands).
- **Gatilhos**: etapas executadas sozinhas. Consulte [](#scripts-builder-triggers).
- **Alterações na fala**: mudam o que o SandFly diz. Consulte [](#scripts-builder-speech).
- **Configurações**, **Sobre** e **Código**. Consulte [](#scripts-builder-settings).
- **Script**: **Exportar script** e **Duplicar script**. Consulte [](#scripts-builder-manage).

**Página do script** abre a página do script, com o interruptor, as permissões e o registro dele. Uma parte que não está terminada diz o que precisa, como "Não usado: defina o item", e fica fora do script até ser terminada.

#### Regras {#scripts-builder-rules}

Uma regra nomeia um item e o altera. Selecione **Adicionar regra** para adicionar uma.

**Item** nomeia os itens aos quais a regra se aplica, com os mesmos testes de uma macro: texto com **Corresponder em** e **Expressão regular**, tipos de item, **Texto exato**, **ID do recurso**, **ID do recurso do pai**, **Nome da classe**, **Função**, **Estados**, **Dentro de um item** e **Tem um item dentro**. Consulte [](#macros). **Usar o item inspecionado** preenche esses campos a partir do último item mostrado com **Inspecionar item em foco** ou **Copiar detalhes do item**. Consulte [](#scripts-inspect).

**Alterações** define o que a regra faz com o item:

- **Etiqueta**, **Falar em vez disso**, **Dica de uso**, **Estado**, **Função** e **Título**.
- **Ocultar**: **Ocultar o item** ou **Ocultar o item e os itens dentro dele**.
- **Silenciar alterações**: impede que o SandFly leia as alterações do item, ou também as dos itens dentro dele.
- **Ler como um só item**: lê o item e os itens dentro dele como um só item.
- **Ordem de leitura**: **Ler antes de um item** ou **Ler depois de um item**.
- **Tocar duas vezes ativa** outro item, **Levantar o dedo para ativar**, **Toque longo após (ms)** e **Tocar na tela para ativar**.
- **Alterar a fala**: remove, substitui ou reordena o que o SandFly diz para o item. Consulte [](#scripts-builder-speech).
- **Organizar o que é lido**: escolhe, em ordem, as partes que o SandFly lê para o item. **Adicionar uma parte** adiciona um texto do item, o texto próprio dele ou um item dentro dele.

**Ações** adiciona entradas ao menu Ações do item. **Adicionar ação** escolhe **O que faz**: **Clicar em um item**, **Toque longo em um item**, **Mover o foco para um item**, **Rolar um item para frente**, **Rolar um item para trás**, **Falar o texto** ou **Falar o texto de um item**, e se ela vem antes ou depois das ações do app. **Botões internos como ações** faz dos botões dentro do item as ações dele, com **Botões a omitir**.

Para gravar uma ação:

1. Em **Ações**, selecione **Gravar uma ação**. O app do script abre.
2. Pressione ou mantenha pressionado o item que a regra nomeia e depois cada item seguinte, como as entradas de um menu que abre, com o SandFly ou por toque. Os comandos de **Ações do sistema** que você executa com um gesto, teclas ou o menu do SandFly, como **Configurações Rápidas**, **Notificações**, **Voltar** e **Página inicial**, também são etapas.
3. Abra a notificação **Gravando uma ação**.
4. Selecione **Salvar** ou **Gravar novamente**.

Os toques e comandos anteriores ao toque no item da regra não são gravados; quando o item da regra não foi pressionado, a gravação termina com **Nenhuma etapa gravada**. Quando o item da regra está na tela e não pode ser pressionado, como o ícone da barra de status, a gravação começa com o primeiro comando ou toque. Os toques no SandFly, na interface do sistema e no app da tela inicial também não são gravados, a menos que o item da regra esteja em um deles, e o toque na notificação **Gravando uma ação** nunca é gravado. Os toques na interface do sistema são gravados depois de um comando que abre o painel de notificações ou as Configurações Rápidas, de modo que uma ação pode abrir as Configurações Rápidas e tocar em um bloco. Os toques em outros apps, como a planilha de compartilhamento, são gravados. Um toque em um item sem ID nem etiqueta não é gravado, porque a ação não consegue encontrar esse item de novo; as etapas gravadas terminam então com uma observação. Os comandos que abrem o painel de notificações, as Configurações Rápidas, os apps recentes ou todos os apps no final da gravação não são guardados, pois é assim que a gravação é encerrada, nem o **Voltar** executado pouco antes de a gravação terminar. Antes de a gravação começar, os comandos executados em telas do SandFly, como **Página inicial** para sair do SandFly, não a iniciam, exceto os que abrem o painel de notificações ou as Configurações Rápidas. **Reiniciar o telefone**, **Desligar o telefone** e as ações do sistema que abrem uma janela do SandFly não são gravados.

Quando uma ação é executada, cada etapa espera até 2 segundos pelo item dela, e uma etapa depois de um comando espera até 3 segundos. Uma etapa que pressiona um item dentro do item da regra procura na tela inteira quando o item da regra desaparece, como depois de uma etapa que abriu outra tela. Quando uma etapa não encontra nenhum item, a ação para e toca um som, Voltar fecha o que as etapas anteriores abriram, e o registro do script nomeia a etapa.

Quando a regra nomeia o item que você inspecionou, o grupo **Item inspecionado** tem **Ler como um só item, com os botões como ações** e **Escolher o que é lido**, que lista as partes que o SandFly lê para o item: as partes desmarcadas são removidas de todos os itens semelhantes a ele. **Regra para** escolhe se a regra nomeia **Cada linha como aquela em que está** ou **Cada item como o item inspecionado**.

**Duplicar regra** copia a regra no mesmo script, **Copiar regra para script** a copia para outro script criado e **Excluir regra** a remove.

#### Comandos {#scripts-builder-commands}

**Adicionar comando** adiciona um comando com um título. Na tela de um comando:

- **Etapas**: as etapas que o comando executa, criadas no mesmo editor das etapas de uma macro. Consulte [](#macros).
- **Gestos e atalho do teclado**: atribui o comando neste telefone. Consulte [](#scripts-commands).
- **Padrões ao compartilhar**: o gesto, as teclas, **No menu do SandFly** e **Como controle de leitura** que o comando tem onde o script é instalado. **Fazer gesto**, no início da lista de **Gesto**, escolhe o gesto que você faz; consulte [](#gestures-perform).
- **Renomear** e **Excluir**.

#### Gatilhos {#scripts-builder-triggers}

**Adicionar gatilho** adiciona etapas que são executadas sozinhas:

- **Quando o foco vai para um item**
- **Quando o app é aberto** e **Quando o app é fechado**
- **Quando uma janela muda**
- **Quando um anúncio tem um texto** e **Quando uma notificação tem um texto**
- **Quando o texto muda**, **Quando a tela muda**, **Quando uma lista rola**, **Quando o cursor se move**, **Quando um item é clicado**, **Quando um item recebe um toque longo** e **Quando um campo de edição recebe o foco de entrada**, para qualquer item ou para um item
- **A cada certo número de minutos** e **Todos os dias em um horário**
- **Quando uma configuração de botão é pressionada**
- **Quando um dispositivo de áudio é conectado** e **Quando um dispositivo de áudio é desconectado**, com **Nome do dispositivo**, um texto que o nome do dispositivo contém, ou vazio para qualquer dispositivo. As etapas têm os valores `{audio.device}`, `{audio.type}` e `{audio.connected}`, como em [](#macros-audio-devices).

Os gatilhos com horário e os gatilhos de dispositivo de áudio só são executados enquanto o script é executado. Para executá-los com a tela desligada, ative **Continuar em execução com a tela desligada** em **Sobre** e depois na página do script.

Um gatilho não é executado enquanto uma macro é executada, como um comando cuja primeira etapa abriu uma janela ou moveu o foco. Um comando ou uma configuração de botão interrompe a macro em execução.

#### Alterações na fala {#scripts-builder-speech}

**Adicionar alteração na fala** muda o que o SandFly diz. **Fala alterada** escolhe **Fala de um item**, **Notificações**, opcionalmente de um **App**, **Anúncios** ou **Toda a fala**, com **Tem o texto (vazio: qualquer)**.

**Edições** aplica estas alterações em ordem: **Remover texto**, **Substituir texto**, **Remover partes repetidas**, **Remover partes que têm um texto**, **Manter as primeiras partes**, **Falar em vez disso**, **Falar antes**, **Falar depois** e **Não falar nada**. As partes são os trechos entre vírgulas. Em **Falar em vez disso**, **Falar antes** e **Falar depois**, `{text}` é o que o SandFly diria. **Visualizar no item inspecionado** mostra o resultado para o último item que você inspecionou.

#### Configurações, Sobre e Código {#scripts-builder-settings}

- **Configurações** > **Adicionar configuração**: adiciona um **Interruptor**, uma **Lista**, um **Texto**, um **Número**, um **Botão** ou um **Comando** à página do script. As etapas usam o valor de um ajuste, e um botão executa um gatilho. Um comando permite que a pessoa escolha um comando do SandFly como para um gesto, com as opções do próprio ajuste em primeiro lugar; o **Código Lua** pode executá-lo com `sf.commands.run`.
- **Sobre**: **Descrição**, **Versão**, **Página inicial**, **Carregar só para executar um comando** e **Continuar em execução com a tela desligada**.
- **Código**: **Código Lua** adicionado ao final do script, que o SandFly verifica quanto a erros antes de salvá-lo, e **Permissões extras** de que o código precisa.

#### Exportar, duplicar e copiar scripts {#scripts-builder-manage}

- **Exportar script**, no criador de scripts, salva o script como um arquivo `.zip`. **Importar script** o instala, e ele ainda pode ser alterado no criador de scripts.
- **Duplicar script** cria uma cópia do script.
- **Copiar para o criador de scripts**, na página de um script que não foi criado no criador de scripts, cria uma cópia que você pode alterar no criador de scripts.
- **Editar no criador de scripts**, na página de um script criado, o abre no criador de scripts.

#### Criar um script com o SandFly Pro {#scripts-builder-pro}

Com o SandFly Pro, **Criar um script com o SandFly Pro**, na tela **Scripts**, escreve um script a partir da sua descrição do que ele deve fazer. **Alterar com o SandFly Pro**, na página de um script criado e no criador de scripts, altera um script. O SandFly Pro lê a tela que está em primeiro plano e testa o script. Na notificação dele, o SandFly Pro mostra pedidos para abrir outras telas ou para experimentar partes do script; selecione **Concluída** ou **Responder** ali quando você tiver feito isso.

O script abre então no criador de scripts em **Escrito pelo SandFly Pro**, com um resumo, **Aceitar**, **Pedir alterações** e **Descartar**. Até você aceitá-lo, o script é executado sem as permissões de internet, de armazenamento compartilhado e de código Java. Criar um script usa muito mais do limite mensal de uso do SandFly Pro do que as outras tarefas. Consulte [](#pro-scripts).

### Inspecionar itens {#scripts-inspect}

Estes comandos mostram os detalhes que os scripts e as macros usam para nomear itens. Eles estão no grupo **Configurações do desenvolvedor** de comandos, sem atribuição por padrão, e podem ser adicionados ao menu do SandFly. Consulte [](#commands).

- **Inspecionar item em foco**: abre a janela **Detalhes do item** do item com foco, com **Textos**, **Tipos de item**, **Itens dentro**, **Detalhes do script**, **Propriedades** e **App**. Toque duas vezes em uma linha para copiar o valor dela. **Copiar tudo** copia todos os detalhes. **Adicionar regra para este item** adiciona uma regra para o item a um script criado, ou a um script novo para o app dele, e o abre.
- **Copiar detalhes do item**: copia os mesmos detalhes como texto e diz "Detalhes do item copiados".
- **Copiar árvore de tela**: copia todos os itens da tela como texto, uma linha para cada item, e diz quantos itens copiou.

O SandFly diz "Nenhum item tem foco" quando não há nenhum item para inspecionar.

### Etiquetas personalizadas {#scripts-labels}

Uma etiqueta personalizada substitui o nome de um item, como um botão sem etiqueta em um app. O SandFly lê a etiqueta toda vez que lê o item. Você pode colocar etiquetas em itens que têm um ID de recurso no app e em controles sem etiqueta que não têm um.

Uma etiqueta de um controle sem ID de recurso é guardada pela posição do controle: o caminho a partir do item mais próximo acima dele que tem um ID de recurso, ou a partir do topo da janela, com o tipo de cada item do caminho e o lugar dele entre os itens do mesmo tipo. A caixa de diálogo **Adicionar etiqueta** mostra essa posição. O SandFly só lê uma etiqueta assim enquanto o controle não tem texto próprio. A etiqueta deixa de ser lida quando o app muda os itens entre o controle e esse item, e é lida para outro controle quando o app adiciona ou remove itens do mesmo tipo antes do controle, ou mostra outro controle na mesma posição. Controles em páginas da web não podem receber etiquetas desse modo.

#### Adicionar ou editar uma etiqueta {#scripts-labels-add}

1. Mova o foco para o item.
2. Execute o comando **Adicionar ou editar etiquetas**, no grupo **Ativação** de comandos. Consulte [](#commands).
3. Na caixa de diálogo **Adicionar etiqueta** ou **Editar etiqueta**, digite a etiqueta e selecione **OK**.

Para remover uma etiqueta, execute **Adicionar ou editar etiquetas** no item e selecione **Remover etiqueta**. O SandFly diz "Não é possível adicionar etiqueta" quando o item não pode receber uma etiqueta.

Para colocar etiquetas em itens pelo menu do SandFly, ative **Adicionar ou editar etiquetas** em **Menu do SandFly**. Ele vem desativado por padrão. O menu do SandFly passa então a ter **Etiquetas** para os itens que podem receber etiquetas. Quando o foco está em um item sem etiqueta, o SandFly diz que há etiquetas disponíveis.

#### Gerenciar etiquetas personalizadas {#scripts-labels-manage}

**Etiquetas personalizadas**, nos ajustes do SandFly, lista os apps que têm etiquetas personalizadas. Selecione um app para listar as etiquetas dele, com a hora da última alteração de cada uma. Selecione uma etiqueta para editá-la ou removê-la.

#### Exportar e importar etiquetas personalizadas {#scripts-labels-export}

**Backup e restauração** > **Exportar configurações** inclui as etiquetas personalizadas. Consulte [](#profiles-export). Para compartilhar somente as etiquetas, exporte-as para um arquivo.

- **Exportar etiquetas personalizadas**: salva todas as etiquetas personalizadas em um arquivo e abre a planilha de compartilhamento do Android, onde você escolhe para onde enviá-lo ou salvá-lo. O SandFly diz "Nada a exportar. Você não adicionou nenhuma etiqueta" quando não há nenhuma.
- **Importar etiquetas personalizadas**: lê um arquivo de etiquetas. Na caixa de diálogo **Importar etiquetas personalizadas para o SandFly**, escolha **Substituir** para trocar as suas etiquetas pelas do arquivo quando as duas etiquetam o mesmo item, ou **Pular** para manter as suas.
- **Desfazer importação de etiquetas**: exclui as etiquetas importadas e devolve as etiquetas que a importação substituiu. Aparece depois de uma importação.
