## Ajuda e feedback {#help}

**Ajuda e feedback**, nas configurações do SandFly, tem:

- **Guia do usuário**: este guia. Não aparece nos relógios. Veja [](#getting-started-user-guide).
- **Tutorial do SandFly**: o tutorial interativo. Veja [](#help-tutorial).
- **Praticar gestos**: a lição de prática de gestos do tutorial. Veja [](#help-tutorial).
- **Prática de teclado**: ativa a prática de teclado. O SandFly diz cada tecla pressionada e o comando dela, e não executa nada. Disponível enquanto o SandFly está ativado; não aparece nos relógios. Veja [](#keyboards-practice).
- **Treinador de gestos**: exercícios que medem os gestos em relação aos limites que o SandFly usa. Não aparece nos relógios e nas TVs. Veja [](#gestures-trainer).
- **Enviar feedback**: relatórios de problemas e sugestões para o desenvolvedor do SandFly, e as respostas. Veja [](#help-feedback).
- **Compartilhar registro**: o registro do SandFly como arquivo de texto, para enviar com outro app. Não aparece nos relógios. Veja [](#help-share-log).
- **Histórico de versões**: as notas de versão de todas as versões do SandFly. Veja [](#help-version-history).
- **Política de Privacidade**: a política de privacidade do SandFly. Veja [](#help-version-history).

As configurações para desenvolvedores e para encontrar problemas ficam em **Configurações do desenvolvedor**. Veja [](#help-developer).

### Tutorial e prática de gestos {#help-tutorial}

**Ajuda e feedback** > **Tutorial do SandFly** abre o tutorial do SandFly na lição em que você estava. Em um dispositivo com tela sensível ao toque e teclado físico, ele oferece primeiro **Tutorial com toque** e **Tutorial com teclado**. Para saber mais sobre as lições e como o tutorial funciona, veja [](#getting-started-tutorial).

**Ajuda e feedback** > **Praticar gestos** abre **Prática de gestos**, em que cada gesto diz o nome dele e o comando atribuído a ele, sem executar o comando. Para sair, vá até **Encerrar prática** e ative-o.

Os comandos **Abrir tutorial** e **Praticar gestos** abrem as mesmas lições. **Praticar gestos** não aparece nos relógios e nas TVs, que têm tutoriais próprios. Em uma TV sem tutorial, **Tutorial do SandFly** se chama **Ajuda**. Veja [](#devices).

### Enviar feedback {#help-feedback}

**Enviar feedback** envia um relatório de problema ou uma sugestão ao desenvolvedor do SandFly, sem precisar de conta. O desenvolvedor pode responder, e as respostas chegam ao SandFly. Para abri-lo, vá para **Ajuda e feedback** > **Enviar feedback** ou escolha **Enviar feedback** no menu do SandFly.

A tela **Enviar feedback** tem:

- **Novo feedback**: um novo relatório.
- **Caixa de entrada**: o feedback que você enviou, com o status de cada relatório e as respostas.
- **Rascunhos**: relatórios que você começou e não enviou.

#### Enviar um relatório {#help-feedback-send}

1. Vá para **Ajuda e feedback** > **Enviar feedback**.
2. Escolha **Novo feedback**.
3. Preencha o formulário:
   - **Tipo de feedback**: **Comportamento incorreto**, **Falha**, **Lento ou sem resposta** ou **Sugestão**. O padrão é **Comportamento incorreto**.
   - **Área**: a parte do SandFly, como **Fala**, **Gestos**, **Linha braille** ou **Atualizações**.
   - **Título**: um resumo curto. Obrigatório.
   - **App onde isso acontece**: o nome do app, se o problema acontece em um só app.
   - **Descrição**: o que acontece e o que você esperava. Obrigatório.
   - **Passos para reproduzir**: o que fazer para o problema acontecer. Não aparece para sugestões.
   - **E-mail para respostas**: opcional. As respostas chegam ao SandFly, você informando um endereço ou não.
   - **Incluir informações do dispositivo**: ativado por padrão. Veja [](#help-feedback-contents).
   - **Incluir registro do SandFly**: desativado por padrão. Veja [](#help-feedback-contents).
4. Escolha **Enviar**.

O SandFly diz "Feedback enviado." e o relatório vai para a **Caixa de entrada**. Se o relatório não puder ser enviado, o SandFly diz o motivo, como "Feedback não enviado. Verifique a conexão com a internet.", e o relatório continua como rascunho.

O que você digita é mantido como rascunho até você enviar. **Excluir rascunho** o exclui. O endereço de e-mail e os dois interruptores **Incluir** são mantidos para o próximo relatório.

#### O que um relatório inclui {#help-feedback-contents}

Um relatório sempre inclui os campos que você preencheu e a versão e o número de compilação do SandFly.

**Incluir informações do dispositivo** acrescenta a versão do Android e o fabricante e o modelo do dispositivo. O interruptor mostra as informações que ele acrescenta.

**Incluir registro do SandFly** acrescenta o registro recente do SandFly, que ajuda o desenvolvedor a encontrar a causa de um problema. O registro pode incluir texto da tela. Ele inclui:

- O registro do SandFly desde o momento em que você abriu **Enviar feedback**, para que o problema que você quer relatar ainda esteja nele. Em tela dividida, o registro é lido quando você escolhe **Enviar**, para que você possa fazer o problema acontecer antes no outro app.
- Os últimos gestos que o SandFly reconheceu e as últimas tentativas no treinador de gestos, com o ponto onde cada dedo tocou e saiu da tela, o tempo dele na tela e a maior área de contato.
- A última falha e a última vez que o SandFly foi desativado, e os momentos em que o SandFly deixou de responder por um instante.
- Os serviços de acessibilidade que estão ativados e os últimos pressionamentos das teclas de volume e Enter.
- Os últimos anúncios, notificações, avisos temporários e nomes de janelas que os apps enviaram, com o app que enviou cada um e o início do texto.
- As janelas na tela cada vez que **Enviar feedback** foi aberto pelo menu do SandFly ou pelo comando dele, com o número de itens nas janelas dos apps, não o texto deles.
- Para onde o foco foi depois de Voltar, o tempo gasto para verificar as condições de **Mostrar em Ações somente quando** das macros, o que toca e grava áudio, e a digitação a partir do pop-up de caracteres alternativos do Gboard.
- O uso de bateria do SandFly e como terminaram os últimos processos do SandFly.
- Cada ativação e cada toque longo do item em foco, os movimentos pelo texto com os controles de leitura, as alterações de texto em campos de edição e a fala depois delas, a digitação, as teclas pressionadas em caixas de diálogo de atalhos de teclado, os toques nos menus de borda, os toques que terminaram tarde e o que os campos de pesquisa das configurações fizeram.
- O que o SandFly falou enquanto a tela estava desligada, as notificações de chamadas recebidas e os anúncios de quem liga, e cada verificação, download e instalação de atualização.
- Os registros dos outros processos do SandFly, como a IA no dispositivo.

Para relatar um problema logo depois que ele acontece, abra **Enviar feedback** antes de fazer qualquer outra coisa, para que o registro ainda o contenha.

#### Respostas e status {#help-feedback-inbox}

A **Caixa de entrada** lista os relatórios que você enviou, com o status de cada um e o número de respostas que você não leu. O status é um destes:

- **Aberto**.
- **Fechado, concluído**.
- **Fechado, não planejado**.
- **Fechado, duplicado**.
- **Removido**: o relatório não está mais no servidor de relatórios.

Escolha um relatório para abri-lo. Ele mostra **Status**, **Seu feedback** e **Mensagens**, as respostas do desenvolvedor e as suas, cada uma com quem a enviou e quando. Para responder:

1. Escolha **Sua resposta** e digite a resposta.
2. Escolha **Enviar resposta**.

Enquanto o SandFly está ativado, ele verifica respostas e mudanças de status a cada hora e cada vez que você abre **Enviar feedback**. Uma resposta ou uma mudança de status mostra uma notificação com som, que abre o relatório. Os relatórios fechados continuam sendo verificados por 30 dias. As notificações de respostas ficam na categoria de notificações **Respostas ao feedback** do SandFly.

**Remover da caixa de entrada** remove um relatório do dispositivo e interrompe as verificações. O desenvolvedor mantém o relatório.

#### Informar uma resposta da IA {#help-feedback-ai-response}

O comando **Informar uma resposta da IA** abre um novo relatório com o último texto que um modelo de IA deu, como uma descrição de imagem ou da tela, um resultado de reconhecimento ao vivo ou o resultado de uma tarefa de agente. Use-o para informar uma resposta errada ou ofensiva. O SandFly guarda apenas a última resposta, até o SandFly parar. Se não houve nenhuma resposta da IA, o SandFly diz isso. Atribua o comando a um gesto ou a uma tecla em **Comandos**. Veja [](#commands) e [](#descriptions).

### Compartilhar registro {#help-share-log}

**Ajuda e feedback** > **Compartilhar registro** grava em um arquivo de texto o registro que **Incluir registro do SandFly** acrescenta a um relatório e abre o menu de compartilhamento do Android com ele. Use-o para enviar o registro a alguém que não seja o desenvolvedor do SandFly, como o autor de um script, com um app de mensagens ou de e-mail. O arquivo começa com a versão e o número de compilação do SandFly, a versão do Android e o dispositivo.

O registro é lido quando você escolhe **Compartilhar registro**, e o SandFly diz "Preparando o registro" enquanto o lê. Na primeira vez, uma caixa de diálogo diz que o registro pode conter texto da tela e texto digitado; escolha **Compartilhar** para continuar. O SandFly guarda apenas o arquivo de registro mais novo.

### Histórico de versões e política de privacidade {#help-version-history}

**Histórico de versões** abre a [página de versões do SandFly](https://github.com/aaron-gh/SandFly/releases) no navegador. Ela tem as notas de cada versão. **Política de Privacidade** abre a [política de privacidade do SandFly](https://sandfly.dev/privacy). Em um relógio sem navegador, o SandFly mostra o endereço no lugar.

### Configurações do desenvolvedor {#help-developer}

**Configurações do desenvolvedor** tem configurações para encontrar problemas e para desenvolvimento. Algumas delas gravam o conteúdo da tela no registro do sistema, que outros apps com acesso ao registro podem ler. Deixe-as desativadas, a menos que precise delas.

- **Código da versão**: a versão do SandFly e o código da versão dele. No Android 11 e anteriores, a versão aparece sob o título da tela.
- **Modo diagnóstico**: desativado por padrão. Um toque com quatro dedos grava o conteúdo da tela no registro do sistema. Enquanto o modo está ativado, **Mostrar saída de voz**, **Repetir fala reconhecida**, **Ativar depuração da árvore de nós** e **Ativar sobreposição dos registros de depuração** funcionam como se estivessem ativados, e eles e **Registrar nível de saída** não podem ser alterados. O SandFly mostra uma caixa de diálogo de confirmação.
- **Mostrar saída de voz**: desativado por padrão. Mostra na tela o texto que o SandFly fala.
- **Lidar com gestos no SandFly**: ativado por padrão. O SandFly reconhece os gestos por conta própria, em vez de deixar isso para o Android. Muitos recursos de gestos do SandFly precisam disso. Desative e ative o SandFly de novo depois de alterar. Exige o Android 13 ou posterior. Não aparece nas TVs.
- **Ignorar os limites de memória da IA no dispositivo**: desativado por padrão. Lista todos os modelos de IA no dispositivo, também os que precisam de mais memória do que o dispositivo tem, e carrega um modelo sem verificar se há memória livre. Veja [](#descriptions).
- **Repetir fala reconhecida**: desativado por padrão. O SandFly fala o texto que reconheceu de um comando de voz. Veja [](#voice-commands).
- **Ativar estatísticas de desempenho**: desativado por padrão. O SandFly coleta estatísticas de tempo, que o comando **Imprimir estatísticas de desempenho** grava no registro do sistema. Usa mais memória e energia. O SandFly mostra uma caixa de diálogo de confirmação.
- **Explorar por toque**: ativado por padrão. Desativá-lo faz o SandFly deixar de ler os itens que você toca e de tratar gestos. O SandFly mostra uma caixa de diálogo de confirmação. Não aparece nas TVs.
- **Ativar depuração da árvore de nós**: desativado por padrão. O comando **Imprimir árvore de nós** grava a árvore de itens da tela no registro do sistema. Quando você o ativa, uma caixa de diálogo oferece atribuir **Imprimir árvore de nós** a um toque triplo com quatro dedos. Em uma TV, o botão de busca do controle remoto imprime a árvore.
- **Ativar sobreposição dos registros de depuração**: desativado por padrão. Mostra o registro do SandFly na tela.
- **Registrar nível de saída**: quanto o SandFly grava no registro do sistema, de **NONE** a **VERBOSE**. O padrão é **ERROR**. O registro detalhado, que pode colocar informações pessoais no registro, precisa de confirmação.
- **Filtrar registro de eventos de acessibilidade**: os tipos de eventos de acessibilidade que o SandFly grava no registro do sistema.
- **Compilar com perfil ART**: compila o SandFly com o perfil ART (Android Runtime) dele e diz "Compilado com perfil ART" ou "Não foi possível compilar com perfil ART". O SandFly também faz isso uma vez para cada nova compilação. Aparece somente com o Shizuku ou root. Veja [](#updates-shizuku).

Para inspecionar um único item e para copiar os detalhes de um item ou a árvore da tela, use os comandos descritos em [](#scripts).
