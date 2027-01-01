## Comandos de voz {#voice-commands}

Os comandos de voz executam comandos do SandFly a partir da fala: mover o foco, ler, editar texto, abrir apps, ativar itens na tela, ligar para um contato, enviar uma mensagem ou descrever a tela. Um comando de voz pode conter vários comandos em sequência. **Comandos de voz**, nos ajustes do SandFly, ativa a IA para os comandos que o SandFly não entende, define o limite de tempo da edição por voz, guarda os comandos de voz que você cria e lista as frases que o SandFly não entende.

Para ver a lista completa de frases, consulte [](#appendix-voice-commands).

### Iniciar um comando de voz {#voice-commands-start}

1. Use o comando **Iniciar comando de voz**. No layout de gestos do SandFly, deslize para a direita e depois para cima. Consulte [](#appendix-gestures).
2. Diga o comando.

O SandFly mostra **Usar comandos de voz para controlar o SandFly** com exemplos do que dizer. Escolha **Usar comandos de voz** para começar a gravar. Para que a caixa de diálogo não seja exibida novamente, desmarque **Sempre mostrar esta mensagem**.

Os comandos de voz precisam da permissão de microfone. O SandFly grava com o reconhecedor de fala escolhido em **Digitação** > **Ditado**. Consulte [](#typing).

Os comandos de voz não estão disponíveis com a tela bloqueada nem durante a configuração do dispositivo. Com a tela bloqueada, o SandFly avisa e diz qual gesto abre o menu do SandFly.

Para listar os comandos, diga "Ajuda" ou "O que posso dizer". O SandFly abre **Visão geral dos comandos de voz**.

O comando **Iniciar comando de voz** também está na categoria **Ações do sistema**, de modo que um atalho de teclado ou um item de menu pode executá-lo. Para adicioná-lo ao menu do SandFly, consulte [](#commands-edit-menu).

### Digitar um comando {#voice-commands-typed}

**Digitar um comando em braille** e **Digitar um comando no teclado**, no grupo **Ações do sistema** de **Comandos**, recebem um comando de voz como texto em vez de fala. Nenhum dos dois tem gesto nem atalho de teclado por padrão. O texto é executado como as mesmas palavras ditas, com o mesmo retorno falado: nomes de comandos, os nomes de macros, menus personalizados e comandos de script, comandos de voz personalizados, padrões de frases como "ligar para Sam" ou "abrir Telegram", encadeamentos e o serviço de IA quando **Entender comandos de voz com IA** está ativado. Consulte [](#voice-commands-phrases). Os comandos digitados não precisam do microfone e não estão disponíveis enquanto a tela está bloqueada.

- **Digitar um comando em braille** mostra a superfície braille na tela inteira. Consulte [](#braille-commands-command-line).
- **Digitar um comando no teclado** abre um campo no topo da tela para um teclado físico. O SandFly anuncia cada caractere digitado. Backspace exclui o último caractere, Seta para cima e Seta para baixo vão para os comandos mais antigos e mais recentes digitados antes, e Enter executa o comando. Esc fecha o campo sem executá-lo, e o SandFly anuncia "Entrada de comando fechada". Enquanto o campo está aberto, as teclas não chegam ao app da tela, exceto as teclas pressionadas com a tecla do SandFly, Ctrl, Meta ou Alt esquerdo. Tocar na tela, outro app abrir e a tela desligar fecham o campo.

O SandFly guarda os últimos 20 comandos digitados em braille ou em um teclado até o SandFly parar. Eles não são salvos.

### O que você pode dizer {#voice-commands-phrases}

O SandFly interpreta o que você diz nesta ordem:

1. Um comando de voz personalizado, pela frase dele. Consulte [](#voice-commands-custom).
2. O nome de qualquer comando, como o SandFly o mostra na tela **Comandos**, por exemplo "Ler desde o início", "Descrever imagem" ou "Próximo título". Os nomes das suas macros, dos menus personalizados e dos comandos de script também valem. O nome de um app, como "Gmail", abre o app, a menos que um comando tenha esse nome. Consulte [](#commands-list).
3. Um padrão de frase, como "abrir Chrome", "tocar em Configurações", "ligar para Sam" ou "digitar olá". Consulte [](#voice-commands-sandfly).
4. Um dos comandos de voz originais, como "Encontre salvar", "Navegação por palavra", "Fale mais rápido" ou "Copiar". Consulte [](#appendix-voice-commands).
5. Com **Entender comandos de voz com IA** ativado, o serviço de IA. Consulte [](#voice-commands-ai).

Maiúsculas e minúsculas e a pontuação que o reconhecedor de fala acrescenta não importam. Palavras como "por favor", "você pode", "poderia", "eu quero" e "agora" no início, e "por favor", "para mim" e "agora" no fim, são ignoradas.

Quando o SandFly não entende um comando, ele diz "Não foi possível reconhecer o comando" e como obter a lista de comandos. Na terceira vez que não entende a mesma frase, ele também diz "Adicionada a Frases não entendidas". Consulte [](#voice-commands-not-understood).

#### Apps, itens e texto {#voice-commands-sandfly}

- **Abrir um app**: "abrir", "iniciar", "ir para" ou "mudar para" e o nome do app. O SandFly escolhe o app com esse nome inteiro; se não houver, um cujo nome comece com ele; se não houver, um que tenha uma palavra dele no nome. Quando nenhum app corresponde, ou vários correspondem igualmente, o SandFly executa o comando com esse nome, como "abrir notificações"; sem esse comando, o comando de voz não é entendido.
- **Ativar um item na tela**: "tocar", "tocar duas vezes", "clicar", "pressionar", "ativar" ou "selecionar" e o texto do item. O SandFly ativa o primeiro item cujo texto inteiro é esse texto; se não houver, o primeiro item cujo texto o contém. Quando não há nenhum, o SandFly diz "Não encontrado" e o texto. "Pressionar enter" executa **Nova linha**. "Selecionar" e um texto que o campo de edição em foco contém seleciona esse texto. Consulte [](#voice-commands-text).
- **Digitar texto**: "digitar", "escrever" ou "inserir" e o texto. O SandFly digita o texto no campo de edição em foco e diz o texto digitado, exceto em um campo de senha.
- **Executar um comando**: "executar" ou "fazer" e o nome de um comando, ou "executar a macro" e o nome de uma macro, como "executar a macro da manhã".
- **Aguardar**: "esperar", "esperar um segundo" ou "esperar" e um número de segundos, até 60. Use entre comandos de uma sequência.

#### Texto em um campo de edição {#voice-commands-text}

Estas frases atuam sobre o texto do campo de edição com o foco de entrada.

- **Mover o cursor**: "próximo", "anterior", "direita", "esquerda", "avançar" ou "recuar", um número e "caracteres", "palavras", "frases", "linhas" ou "parágrafos", como "próximas 3 palavras", "mover o cursor para a esquerda cinco palavras" ou "para trás duas linhas". "Mover o cursor" ou "ir" pode vir antes. O SandFly move o cursor e diz o texto que ele atravessou.
- **Início e fim**: "início de" ou "fim de" e "palavra", "frase", "linha", "parágrafo" ou "texto", como "para o fim da linha" ou "ir para o início da frase". "Para o início" e "para o fim" são o início e o fim do texto. O SandFly move o cursor até lá e diz o texto que ele atravessou. Quando o cursor já está no início ou no fim, ele vai para o início da unidade anterior ou para o fim da seguinte.
- **Selecionar, copiar, recortar ou excluir**: "selecionar", "copiar", "cortar" ou "apagar" e uma das frases acima, como "apagar próximas cinco palavras", "copiar 2 frases anteriores", "selecionar a próxima linha", "apagar última palavra" ou "apagar para o fim da linha". O SandFly diz "Texto selecionado" e o texto selecionado, "copiado" e o texto copiado, "recortado" e o texto recortado, ou o texto apagado e "apagado". Copiar deixa o cursor onde está.
- **Selecionar, copiar, recortar ou excluir um texto**: "selecionar", "copiar", "cortar" ou "apagar" e um texto do campo, como "selecionar crocodilo". O SandFly encontra o texto mais próximo do cursor, ignorando maiúsculas e minúsculas e a pontuação entre as palavras, e atua sobre ele. Quando o campo não tem o texto, o SandFly diz "Não encontrado" e o texto.

O número vai de 1 a 20, por extenso ou em algarismos; sem número, a frase atua sobre um, como em "selecionar palavra anterior". A palavra, a frase, a linha ou o parágrafo em que o cursor está conta como o primeiro, a partir do cursor. As palavras são contadas sem pontuação. Uma linha termina em uma quebra de linha. Excluir palavras, frases, linhas ou parágrafos inteiros também exclui o espaço ou a quebra de linha que sobra. Quando não há mais nada para percorrer, o SandFly diz "Início do campo" ou "Fim do campo".

Os nomes dos comandos têm prioridade: "Próxima palavra" e "Caractere anterior" executam esses comandos. Consulte [](#voice-commands-phrases).

Quando nenhum campo de edição tem o foco de entrada, "selecionar" e um texto ativa o item com esse texto, e as outras frases são interpretadas como os comandos de voz originais. "Selecionar" e um texto também ativa o item quando o campo de edição em foco é um campo de senha ou não tem o texto. Para as outras frases, em um campo de senha, o SandFly diz "Indisponível em campos de senha".

#### Chamadas e mensagens {#voice-commands-calls}

- **Ligar**: "ligar para", "telefonar para", "chamar" ou "discar" e o nome de um contato ou um número de telefone. O SandFly diz "Ligando para" e o nome e inicia a chamada. Na primeira vez, o SandFly pede a permissão para fazer chamadas telefônicas; diga o comando de novo depois de permitir. Sem a permissão, o app de telefone abre com o número.
- **Enviar uma mensagem**: como "enviar uma mensagem para Sam dizendo estou chegando", "mensagem para Sam estou chegando", "enviar uma mensagem para Sam no WhatsApp dizendo olá" ou "diga a Sam no Signal olá". Sem o texto, o SandFly diz "Mensagem para" e o nome, e grava o texto.

Para os nomes de contatos, o SandFly precisa da permissão para ler os contatos e a pede na primeira vez. Quando vários contatos têm o nome, o SandFly diz "Mais de um contato chamado" e os nomes completos deles; diga o nome completo. Quando nenhum contato tem o nome, o SandFly diz "Nenhum contato chamado" e o nome.

As mensagens vão para o app de SMS padrão, a menos que você diga o nome de um app. Com SMS ou WhatsApp, o SandFly abre a conversa com o texto, diz "Enviar para", o nome e o texto, e grava a resposta. Diga "sim", "enviar", "ok" ou "claro", e o SandFly pressiona **Enviar** e diz "Enviar pressionado". Qualquer outra resposta, ou nenhuma, deixa a mensagem sem enviar no app, e o SandFly diz "Mensagem não enviada". Os outros apps abrem a tela de compartilhamento com o texto, onde você escolhe a conversa.

#### Descrições {#voice-commands-describe}

- **Descrever a tela**: "descrever a tela" ou "o que tem na tela".
- **Descrever a imagem em foco**: "descrever esta imagem", "descrever a foto" ou "o que tem nesta imagem".
- **Copiar**: "copiar isso", "copiar a descrição" copia a descrição do comando anterior ou, se não houver, a última frase que o SandFly falou.
- **Enviar**: "enviar para Sam", "compartilhar com Sam" ou "enviar para Sam no WhatsApp" envia a descrição do comando anterior como mensagem ou, se não houver, a última frase que o SandFly falou. "Enviar a descrição da imagem para Sam" e "enviar a descrição da tela para Sam" descrevem e enviam em um só comando; o SandFly diz "Enviar para" e o nome antes de pressionar **Enviar**.

Estes comandos usam os serviços de IA ou as descrições no dispositivo configurados em **Descrições de imagens e da tela** e **Serviços de IA**. Consulte [](#descriptions).

### Encadear comandos {#voice-commands-chains}

Um comando de voz pode conter vários comandos, unidos por "e depois", "depois", "em seguida" ou "depois disso", como "abrir Mensagens e depois ligar para Sam". "E" também une comandos, quando cada parte é um comando: "ir para a tela inicial e abrir o Chrome" são dois comandos, enquanto "tocar em Sal e pimenta" é um só. O SandFly executa os comandos um após o outro, com uma pequena pausa depois de cada comando que muda a tela.

Quando um comando falha, por exemplo porque um item não foi encontrado, o SandFly diz o motivo e para. Uma parte que não é um comando é interpretada como um dos comandos de voz originais; quando também não é um deles, o SandFly diz "Não entendido" e a parte.

Para interromper um comando de voz enquanto ele é executado, inicie outro comando de voz e diga "parar", "cancelar", "sair" ou "deixa pra lá". Iniciar outro comando de voz também interrompe o que está em execução.

### Edição por voz {#voice-commands-editing}

**Iniciar edição por voz**, na categoria **Edição de texto**, grava comandos de voz para o campo de edição em foco, um após o outro, sem um gesto para cada comando. Ele não tem gesto por padrão. Consulte [](#commands-list).

1. Mova o foco para um campo de edição.
2. Execute **Iniciar edição por voz**. O SandFly diz "Edição por voz ativada", e um sinal sonoro toca quando a gravação começa.
3. Diga um comando. O SandFly o executa, fala o resultado e grava de novo quando a fala termina. O sinal sonoro toca novamente quando a gravação recomeça depois de um comando.

A edição por voz executa somente estes comandos:

- Os comandos das categorias **Edição de texto** e **Navegar por texto**, pelo nome, como "Selecionar tudo", "Copiar", "Colar", "Limpar texto", "Fim do texto", "Próxima palavra" ou "Caractere anterior". **Ditar** e **Iniciar edição por voz** não são executados. Consulte [](#typing-editing-commands).
- "Digitar", "escrever" ou "inserir" e um texto, que o SandFly digita no cursor e diz.
- "Nova linha", "novo parágrafo" ou "pressionar enter", que executam **Nova linha**.
- As frases para texto em um campo de edição, como "apagar próximas cinco palavras", "para o fim da linha" ou "selecionar crocodilo". Aqui, "selecionar" e um texto sempre atua sobre o texto do campo. Consulte [](#voice-commands-text).
- As frases de edição de texto dos comandos de voz originais, como "Selecionar", "Finalizar seleção", "Excluir", "Recortar" ou "Soletrar TEXTO". Aqui elas são comparadas como o comando inteiro. Consulte [](#appendix-voice-commands-text-editing).
- Comandos de voz personalizados que executam um destes comandos ou uma macro. Consulte [](#voice-commands-custom).
- Sequências destes comandos, como "selecionar tudo e depois recortar". Consulte [](#voice-commands-chains).

Qualquer outra coisa não é executada: o SandFly diz "Não entendido" e o que você disse, e grava de novo. O texto que não é um comando não é digitado; diga "digitar" antes dele.

A edição por voz termina, e o SandFly diz "Edição por voz desativada", quando:

- Você executa **Iniciar edição por voz** de novo.
- Você diz "parar edição", "parar edição por voz", "encerrar edição", "encerrar edição por voz", "desativar edição por voz", "parar", "cancelar", "sair" ou "deixa pra lá".
- O foco sai do campo de edição.
- Passa o tempo de **Comandos de voz** > **Limite de tempo da edição por voz** desde o início da edição por voz: 5, 10, 20 ou 30 minutos, sendo 10 o padrão.
- O reconhecimento de fala falha três vezes seguidas, ou falta a permissão de microfone.

A fala é silenciada enquanto o SandFly grava, para não ser gravada. Quando nada é dito, a gravação recomeça sem sinal sonoro. A edição por voz grava com o reconhecedor de fala escolhido em **Digitação** > **Ditado**, sem correção por IA. **Ditar**, **Ditar, iniciar ou pausar mídia** e **Iniciar comando de voz** encerram a edição por voz sem dizer "Edição por voz desativada".

### Entender comandos de voz com IA {#voice-commands-ai}

**Comandos de voz** > **Entender comandos de voz com IA** envia um comando de voz que o SandFly não entende, ou uma sequência que não é totalmente entendida, ao serviço de IA em uso, que a transforma em comandos. O SandFly envia o que você disse, os nomes dos comandos e os textos dos itens na tela. Desativado por padrão.

O interruptor precisa de um serviço de IA configurado em **Serviços de IA**: IA no dispositivo, SandFly Pro ou outro serviço com uma chave. Consulte [](#descriptions) e [](#pro). A resposta da IA pode executar comandos, ativar itens, abrir apps, digitar texto, aguardar, fazer chamadas, enviar mensagens, descrever a tela ou uma imagem, copiar ou falar uma resposta curta.

### Comandos de voz personalizados {#voice-commands-custom}

Um comando de voz personalizado é uma frase que executa um comando. Os comandos de voz personalizados têm prioridade sobre todos os outros comandos de voz.

1. Nos ajustes do SandFly, escolha **Comandos de voz**.
2. Em **Comandos de voz personalizados**, escolha **Adicionar comando de voz**.
3. Digite a frase, com até 200 caracteres.
4. Escolha uma categoria e depois o comando.

Escolha um comando de voz personalizado para usar **Alterar frase**, **Alterar comando** e **Excluir**. Dois comandos de voz personalizados não podem ter a mesma frase.

**Exportar para arquivo** salva os comandos de voz personalizados em um arquivo, e **Importar de arquivo** os adiciona a partir de um arquivo. Consulte [](#api-item-files).

Um comando de voz personalizado pode executar qualquer comando, inclusive uma macro ou um menu personalizado. Para executar várias etapas a partir de uma frase, crie uma macro e dê uma frase a ela. Consulte [](#macros).

### Frases não entendidas {#voice-commands-not-understood}

O SandFly conta os comandos de voz que não entende. Uma frase que não é entendida três vezes aparece em **Comandos de voz** > **Frases não entendidas**, e o SandFly diz "Adicionada a Frases não entendidas".

Para transformar uma frase da lista em um comando de voz personalizado:

1. Nos ajustes do SandFly, escolha **Comandos de voz**.
2. Em **Frases não entendidas**, escolha a frase.
3. Escolha **Adicionar comando de voz**.
4. Escolha uma categoria e depois o comando.

A frase sai da lista. **Excluir** remove uma frase da lista sem criar um comando de voz.

As frases são contadas do mesmo modo que os comandos de voz personalizados são comparados: maiúsculas e minúsculas, pontuação e palavras como "por favor" no início ou no fim não importam. Só conta um comando de voz inteiro, não uma parte de uma sequência. Não são contados:

- Comandos de voz ditos enquanto um campo de senha tem o foco de entrada.
- Frases que começam com "digitar", "escrever" ou "inserir".
- Frases com mais de 200 caracteres.
- Comandos ditos durante a edição por voz.

Uma contagem é esquecida 7 dias depois da última vez que a frase não foi entendida, e uma frase da lista, depois de 30 dias. O SandFly guarda até 50 frases. As frases ficam no dispositivo e não entram nos arquivos de ajustes nem nos perfis de ajustes.

**Salvar frases não entendidas** ativa e desativa a contagem. Ativado por padrão. Desativá-lo exclui as contagens e a lista.

### Idiomas {#voice-commands-languages}

Os comandos de voz usam o idioma do dispositivo. As frases dos comandos de voz originais, os padrões de frase e as palavras de ligação são traduzidos com o SandFly, e os nomes dos comandos são lidos no idioma em que o SandFly os mostra. As frases em [](#appendix-voice-commands) são as em inglês.
