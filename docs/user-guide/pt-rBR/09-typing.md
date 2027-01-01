## Digitar e editar texto {#typing}

O SandFly lê o teclado na tela enquanto você o explora, digita a tecla que está sob o seu dedo e lê o que você digita. Você também pode ditar texto, escrevê-lo à mão na tela ou digitar em braille. Este capítulo descreve os ajustes de **Digitação**, a digitação no teclado na tela, o movimento do cursor, a seleção e a cópia de texto, o histórico da área de transferência, a edição por partes, o ditado e o teclado de escrita manual.

O teclado em braille é descrito em [](#braille), e os teclados físicos e o método de entrada do teclado do SandFly em [](#keyboards).

### Ajustes de digitação {#typing-settings}

Para abrir os ajustes de digitação, vá para **Digitação** nos ajustes do SandFly. A tela tem:

- **Teclado falado**: o que o SandFly lê enquanto você digita com cada tipo de teclado. Veja [](#typing-keyboard-echo).
- **Tocar duas vezes move o cursor para o início ou o fim**. Veja [](#typing-double-tap-cursor).
- **Teclado na tela**: **Método de digitação** (com **Digitação no teclado de PIN**), **Métodos de digitação para alternar**, **Deslizar de tecla em tecla com qualquer método de digitação**, **Atraso do gesto de tocar e segurar ao digitar**, **Manter as teclas pressionadas após o atraso do gesto de tocar e segurar**, **Atraso do foco de digitação**, **Anunciar teclas do teclado mais rapidamente**, **Sons de digitação** e **Falar teclas de senha sem fones de ouvido**. Veja [](#typing-on-screen-keyboard).
- **Teclado físico**: aparece apenas enquanto um teclado físico está conectado. Veja [](#typing-physical-keyboard).
- **Ortografia**: **Corretor ortográfico**, **Idioma do corretor ortográfico** e **Baixar dicionário** ou **Excluir dicionário**. Veja [](#keyboards-word-suggestions).
- **Outras maneiras de digitar**: **Ditado**, **Teclado de escrita manual**, **Espera após escrever** e **Gestos do teclado de escrita manual**. Veja [](#typing-dictation) e [](#typing-handwriting).

### Digitar no teclado na tela {#typing-on-screen-keyboard}

Toque no teclado e deslize o dedo sobre as teclas. O SandFly lê cada tecla sob o seu dedo. A forma de digitar uma tecla depende do método de digitação.

#### Escolher um método de digitação {#typing-method}

1. Vá para **Digitação** > **Método de digitação**.
2. Escolha um dos métodos:
   - **Pressionar uma tecla para selecionar e depois tocar duas vezes**: levante o dedo e toque duas vezes em qualquer lugar para digitar a tecla que o SandFly leu por último.
   - **Pressionar uma tecla de letra para selecionar e depois soltar. Tocar duas vezes para selecionar outras teclas.**: levantar o dedo digita uma tecla de letra. As outras teclas, como Apagar ou Enter, precisam de um toque duplo. Este é o padrão.
   - **Pressionar uma tecla para selecionar e depois levantar o dedo**: levantar o dedo digita qualquer tecla. Este método tem o menor atraso.
   - **Segure o dedo para selecionar qualquer tecla e levante. Toque duas vezes para Enter, Concluído ou Enviar.**: levantar o dedo digita qualquer tecla, exceto a tecla que envia ou confirma, como Enter, Concluído, Enviar, Pesquisar ou Ir, que precisa de um toque duplo. O SandFly reconhece essa tecla no Gboard. Em outros teclados, todas as teclas são digitadas quando você levanta o dedo.
   - **Toque em qualquer tecla para digitá-la ou segure o dedo para selecionar qualquer tecla e levante**: um toque rápido em uma tecla a digita na hora, então letras duplas rápidas são digitadas duas vezes. Manter um dedo no teclado explora as teclas, e levantar digita a tecla sob o dedo. Este método está disponível no Android 13 e posterior.
   - **Toque em qualquer tecla ou levante o dedo sobre ela para digitá-la, sem gestos no teclado**: um toque que começa no teclado nunca é um gesto, então o SandFly lê a tecla sob o seu dedo assim que ele toca a tela, sem esperar o **Atraso do foco de digitação**. Levantar o dedo digita a tecla, então um toque também a digita. O toque dividido continua digitando. Deslizes e toques duplos que começam no teclado não fazem nada. Este método está disponível no Android 13 e posterior.
   - **Toque em qualquer tecla ou levante o dedo sobre ela para digitá-la, sem exploração de toque no teclado**: o teclado recebe os toques diretamente, como com o SandFly desativado. Um toque em uma tecla a digita, e levantar o dedo sobre uma tecla depois de deslizar até ela também. As teclas sob o seu dedo não são lidas; os caracteres digitados são falados conforme o ajuste em **Digitação** > **Teclado falado**, e **Digitação** > **Sons de digitação** toca um som para cada um (veja [](#typing-sounds)). Os gestos e a exploração de toque funcionam no resto da tela. Os teclados do próprio SandFly mantêm a exploração de toque. Este método está disponível no Android 11 e posterior.

Com qualquer método, você também pode usar o toque dividido: mantenha um dedo em uma tecla e toque na tela com outro dedo para digitá-la.

**Digitação** > **Método de digitação** > **Digitação no teclado de PIN** define como as teclas de um teclado de PIN fora do teclado são digitadas, como o teclado de PIN da tela de bloqueio:

- **Igual ao teclado**: levantar o dedo digita uma tecla, exceto com o método de digitação **Pressionar uma tecla para selecionar e depois tocar duas vezes**, em que uma tecla precisa de um toque duplo. Este é o padrão.
- **Levantar para digitar**: levantar o dedo digita uma tecla, seja qual for o método de digitação.
- **Tocar duas vezes**: uma tecla precisa de um toque duplo, seja qual for o método de digitação.

Alguns teclados criados a partir de versões mais antigas do teclado de código aberto do Android, como HeliBoard e OpenBoard, digitam eles mesmos a tecla sob o seu dedo quando você o levanta, seja qual for o método de digitação. Com esses teclados, o SandFly não digita a tecla de novo ao levantar o dedo.

No Android 13 e posterior, escolher **Pressionar uma tecla para selecionar e depois levantar o dedo**, **Segure o dedo para selecionar qualquer tecla e levante. Toque duas vezes para Enter, Concluído ou Enviar.** ou **Toque em qualquer tecla para digitá-la ou segure o dedo para selecionar qualquer tecla e levante** define o **Atraso do foco de digitação** como 0,15 segundo. Veja [](#typing-focus-delay).

#### Alternar métodos de digitação {#typing-method-switch}

**Digitação** > **Métodos de digitação para alternar** escolhe os métodos de digitação que o comando **Menu de métodos de digitação** e o controle de leitura **Método de digitação** oferecem, na ordem de **Digitação** > **Método de digitação**. Todos os métodos vêm incluídos por padrão.

- **Menu de métodos de digitação**, no grupo **Edição de texto** de **Comandos**, abre um menu com esses métodos, com ", em uso" depois do método em uso. Escolher um define **Digitação** > **Método de digitação**, e o SandFly diz o nome dele. Ele não tem gesto até você atribuir um.
- O controle de leitura **Método de digitação**, desativado por padrão, define o próximo ou o anterior desses métodos com um deslize para cima ou para baixo, e o SandFly diz o nome dele. Com menos de dois métodos, o SandFly diz "Só um método de digitação para alternar" ou "Nenhum método de digitação para alternar" e o ajuste não muda. Adicione-o em **Controles de leitura**; veja [](#commands). Os comandos **Método de digitação: próximo valor** e **Método de digitação: valor anterior**, em **Valores de configurações**, fazem o mesmo sem selecionar o controle de leitura.

#### Tocar e segurar uma tecla {#typing-touch-and-hold}

**Digitação** > **Atraso do gesto de tocar e segurar ao digitar** define por quanto tempo você mantém o dedo em uma tecla antes de o SandFly fazer um toque longo nela, por exemplo, para abrir os caracteres alternativos de uma tecla. As opções são **Desativado** e 0,5, 1, 2, 3 e 5 segundos; o padrão é 3 segundos. Com **Desativado**, uma tecla mantida pressionada nunca recebe um toque longo, e levantar o dedo a digita. O ajuste não está disponível com o método de digitação **Pressionar uma tecla para selecionar e depois tocar duas vezes**.

Com **Digitação** > **Manter as teclas pressionadas após o atraso do gesto de tocar e segurar** ativado, o SandFly pressiona a tecla no fim do atraso e passa o resto do toque para o teclado, como faz um toque duplo seguido de toque e segure. O teclado então trata o toque como um toque longo próprio, como uma tecla Apagar que se repete enquanto é mantida pressionada. Isso vale com os métodos de digitar ao levantar o dedo, em todos os teclados, exceto o Gboard e o Pixelboard: nesses, as teclas recebem um toque longo, que abre o menu de caracteres alternativos. Não tem efeito enquanto **Atraso do gesto de tocar e segurar ao digitar** está **Desativado**. Vem desativado por padrão.

#### Caracteres alternativos no Gboard {#typing-gboard-alternatives}

Quando você mantém uma tecla pressionada no Gboard, o SandFly faz um toque longo nela depois do atraso do gesto de tocar e segurar, e o Gboard abre um menu de caracteres alternativos. O SandFly lê o caractere selecionado, como "Vírgula", assim que o menu abre. Deslize o dedo até os outros caracteres para ouvi-los e levante o dedo para digitar aquele em que você está.

O Gboard 18.8 e posterior recebe os toques pela exploração de toque do Android, como os outros teclados. Com versões anteriores do Gboard e do Pixelboard, que é criado a partir do Gboard, o SandFly explora sozinho os toques no teclado no Android 11 e posterior. Enquanto o menu dessas versões está aberto, o seu dedo seleciona um dos caracteres dele onde quer que esteja, o mais próximo quando o dedo está fora do menu, e levantar o dedo digita o caractere e fecha o menu. Quando o seu dedo sai do teclado sem nenhum menu aberto, a exploração de toque assume no resto da tela, e levantar o dedo ali não digita nada. Isso não vale com o método de digitação **Pressionar uma tecla para selecionar e depois tocar duas vezes**.

#### Vibração das teclas do Gboard {#typing-gboard-vibration}

O Gboard 18.8 e posterior tocam o feedback de teclas definido nos ajustes do Gboard, como **Vibrar ao pressionar teclas**.

As versões do Gboard e do Pixelboard anteriores à 18.8 tocam o feedback de teclas apenas quando uma tecla recebe eventos de passagem (hover), que um toque explorado pelo próprio SandFly não envia. Quando o Shizuku ou o root está configurado para o SandFly, o SandFly envia esses eventos de passagem ao teclado, para que ele toque o feedback definido nos próprios ajustes. Sem o Shizuku ou o root, essas versões não tocam nenhum feedback de teclas enquanto o SandFly explora o teclado. Não há um ajuste para isso. Para configurar o Shizuku ou o root, veja [](#updates).

#### Alterar o atraso do foco de digitação {#typing-focus-delay}

**Digitação** > **Atraso do foco de digitação** define com que rapidez o SandFly lê uma tecla depois que você toca no teclado: **Sem atraso (0,01 segundos)**, 0,025, 0,05, 0,1, 0,15, 0,2, 0,25 ou 0,3 segundo. O padrão é 0,3 segundo. Um atraso menor lê as teclas mais cedo. Enquanto uma tecla tem o foco, um deslize que começa a se mover depois do atraso é exploração de toque, então os atrasos mais curtos são para digitar sem deslizes. O ajuste está disponível no Android 13 e posterior.

Você também pode alterar o atraso enquanto digita com o controle de leitura **Atraso do foco de digitação**, no grupo **Toque** de **Controles de leitura**. Veja [](#commands).

#### Anunciar as teclas do teclado mais rapidamente {#typing-faster-keys}

**Digitação** > **Anunciar teclas do teclado mais rapidamente** prepara a fala das teclas do teclado com antecedência, para reduzir o atraso antes de uma tecla ser lida. Vem desativado por padrão e só está disponível quando o Google Text-to-Speech é o mecanismo de fala.

#### Sons de digitação {#typing-sounds}

Com **Digitação** > **Sons de digitação** ativado, o SandFly toca um som para cada caractere que você digita ou exclui enquanto um teclado na tela está visível, com qualquer método de digitação: os sons de digitação do teclado em braille para um caractere, um espaço, uma nova linha e um caractere excluído. Isso é útil com **Toque em qualquer tecla ou levante o dedo sobre ela para digitá-la, sem exploração de toque no teclado**, em que o SandFly não lê as teclas sob o seu dedo. Uma palavra que o teclado substitui, como uma correção ou uma sugestão, não toca som. Os sons tocam enquanto o feedback de som está ativado, no volume dos sons do SandFly, e um tema sonoro pode substituí-los. Um som que o tema dá a **Caractere digitado** ou a outro som de digitação em **Sons para mais eventos** toca no lugar dele (veja [](#sound-themes-event-sounds)). O teclado em braille tem o próprio ajuste **Sons de digitação**. Vem desativado por padrão. Não existe em relógios.

#### Falar teclas de senha sem fones de ouvido {#typing-password-keys}

Em um campo de senha, o teclado AOSP e outros teclados criados a partir dele dão a todas as teclas o nome "Ponto" enquanto nenhum fone de ouvido está conectado, e por isso o SandFly diz "Ponto" para cada tecla que você explora. **Digitação** > **Falar teclas de senha sem fones de ouvido** ativa o ajuste do Android que faz esses teclados darem nome às teclas, como fazem com fones de ouvido, também pelo alto-falante do telefone. Desativá-lo desativa de novo o ajuste do Android. Os teclados que não leem o ajuste do Android não são afetados. Vem desativado por padrão.

O ajuste precisa da permissão para alterar configurações seguras. Com o Shizuku em execução, ativar o interruptor concede essa permissão. Sem o Shizuku, o interruptor fica indisponível, e a descrição dele tem o comando adb que concede a permissão. Veja [](#updates-adb).

#### Deslizes e o teclado {#typing-swipes-keyboard}

Deslizes a partir de um app, da barra de status ou da barra de navegação nunca movem o foco para o teclado. Com qualquer método de digitação, exceto **Pressionar uma tecla para selecionar e depois tocar duas vezes**, um deslize enquanto o foco está em uma tecla continua no app, a partir do campo de edição em que você está digitando. Com o método de toque duplo, os deslizes percorrem as teclas. Com **Digitação** > **Deslizar de tecla em tecla com qualquer método de digitação** ativado, os deslizes percorrem as teclas com qualquer método de digitação. Vem desativado por padrão. Deslizes a partir de dentro do teclado ainda podem sair dele. Um deslize a partir de um item de uma lista no teclado, como uma sugestão de palavra ou um emoji, percorre a lista com qualquer método de digitação.

### Teclado falado {#typing-keyboard-echo}

O teclado falado define o que o SandFly lê enquanto você digita. Cada tipo de teclado tem o próprio ajuste.

1. Vá para **Digitação** > **Teclado falado**.
2. Escolha um teclado: **Teclado na tela**, **Teclado físico**, **Teclado em braille**, **Linha braille** ou **Teclado de escrita manual**.
3. Escolha **Nenhum**, **Caracteres**, **Palavras** ou **Caracteres e palavras**. O padrão de cada um é **Caracteres e palavras**.

O eco de palavras lê a palavra inteira como está no campo, até o último espaço. Palavras com apóstrofos ou hifens, como "d'água", são uma só palavra, e um endereço da web ou de e-mail é uma só palavra. Quando um teclado acrescenta de uma vez uma palavra, a pontuação dela e um espaço, como o teclado em braille faz no braille contraído, o SandFly lê a palavra.

Cada ajuste de eco também é um controle de leitura, um item do menu do SandFly e um comando no grupo **Fala** dos comandos: **Eco do teclado na tela**, **Eco do teclado físico**, **Eco do teclado em braille**, **Eco da linha braille** e **Eco do teclado de escrita manual**. Os controles de leitura e os itens de menu vêm desativados por padrão. Para adicioná-los, vá para **Controles de leitura** ou **Menu do SandFly** e ative-os no grupo **Teclado falado**. Veja [](#commands).

O atalho de teclado **Mudar a forma de interação do teclado falado** muda **Teclado físico** para a próxima opção. Veja [](#appendix-keyboard-shortcuts).

**Fala** > **Voz para o eco do teclado** define o perfil de voz que o teclado falado usa. Veja [](#speech-keyboard-echo).

### Mover o cursor {#typing-move-cursor}

Quando o foco está em um campo de edição, os controles de leitura **Caracteres**, **Palavras**, **Linhas**, **Frases** e **Parágrafos** movem o cursor pelo texto, e o SandFly lê o texto por onde passa. Com os gestos padrão:

1. Deslize para cima e depois para baixo, ou para baixo e depois para cima, para escolher um controle de leitura. Você também pode deslizar para cima ou para baixo com três dedos.
2. Deslize para baixo para mover o cursor para a frente ou deslize para cima para movê-lo para trás.

Os comandos **Início do texto** e **Fim do texto** no grupo **Navegar por texto** de **Comandos** movem o cursor para o início ou o fim do texto. **Mover o cursor até o início** e **Mover o cursor até o final** nas ações de um campo de edição fazem o mesmo. Veja [](#typing-editing-actions).

Para os gestos padrão, veja [](#appendix-gestures). Para os controles de leitura, veja [](#commands).

#### Tocar duas vezes para mover o cursor para o início ou o fim {#typing-double-tap-cursor}

Com **Digitação** > **Tocar duas vezes move o cursor para o início ou o fim** ativado, um toque duplo no campo de edição em que você está digitando move o cursor:

- Quando o cursor não está no início, um toque duplo o move para o início do texto, e o SandFly anuncia "Início do campo".
- Quando o cursor está no início, um toque duplo o move para o fim, e o SandFly anuncia "Fim do campo".

O comando **Ativar** faz o mesmo quando é executado a partir de outro gesto, um atalho de teclado, um comando de voz, uma linha braille ou um script.

Com o controle de leitura **Ações** selecionado, isso funciona enquanto a ação escolhida é **Ativar**; outra ação escolhida é executada no lugar.

Em qualquer outro controle, ou em um campo de edição sem foco de entrada e sem teclado visível, um toque duplo ativa o item como de costume. O ajuste vem desativado por padrão e está disponível no Android 13 e posterior.

### Selecionar, copiar, recortar e colar {#typing-select-copy-paste}

#### Selecionar texto {#typing-select-text}

1. Mova o cursor até onde a seleção começa.
2. Execute **Iniciar ou encerrar o modo de seleção**. O SandFly anuncia "Modo de seleção ativado".
3. Mova o cursor com um controle de leitura, como **Caracteres** ou **Palavras**. O texto por onde o cursor passa é selecionado.
4. Execute **Iniciar ou encerrar o modo de seleção** de novo para encerrar o modo de seleção.

No mapa de teclas do NVDA, **Iniciar ou encerrar o modo de seleção** é tecla SandFly + F9. No mapa de teclas do SandFly, é tecla SandFly + Shift + S.

**Selecionar tudo** seleciona todo o texto do campo, e **Limpar seleção** remove a seleção.

**Início do texto** e **Fim do texto** também vão para o início ou o fim do texto de um item com foco que não é um campo de edição, como uma mensagem, ou então do campo de edição com foco de entrada ou do primeiro da tela. No modo de seleção, eles selecionam o texto até ali.

O modo de seleção também funciona em texto que não está em um campo de edição, como uma mensagem ou uma página da web, e entre itens. O SandFly mantém essa seleção por conta própria: apenas o texto por onde o cursor passa é selecionado, e ir para outro item começa outro trecho ali. **Copiar** então copia todos os trechos, um trecho por linha.

#### Copiar, recortar e colar {#typing-copy-cut-paste}

- **Copiar** copia o texto selecionado ou o texto do item com foco.
- **Adicionar à área de transferência** adiciona o texto selecionado, ou o texto do item com foco, ao fim do texto da área de transferência, em uma nova linha.
- **Recortar** recorta o texto selecionado em um campo de edição.
- **Colar** cola a área de transferência no campo de edição, no cursor.

Por padrão, um toque duplo e segure com três dedos executa **Recortar**, e um toque triplo e segure com três dedos executa **Colar**. Você pode atribuir um gesto a qualquer um desses comandos. Veja [](#appendix-gestures) e [](#commands).

#### Ações de edição e o menu de edição {#typing-editing-actions}

Quando o foco está em um campo de edição, o controle de leitura **Ações** e o item **Ações** do menu do SandFly incluem ações de edição: **Mover o cursor até o início**, **Mover o cursor até o final**, **Recortar**, **Copiar**, **Colar**, **Selecionar tudo**, **Edição por partes**, **Inserir matemática** e **Iniciar ou encerrar o modo de seleção**, que é **Encerrar modo de seleção** enquanto o modo de seleção está ativado. **Edição por partes** e **Inserir matemática** não são oferecidas em campos de senha.

O comando **Menu de edição** abre um menu com **Histórico da área de transferência**, **Copiar**, **Adicionar à área de transferência**, **Recortar**, **Colar**, **Limpar texto**, **Selecionar tudo** e **Iniciar ou encerrar o modo de seleção**.

#### Outros comandos de edição de texto {#typing-editing-commands}

O grupo **Edição de texto** de **Comandos** também tem:

- **Enviar texto**: pressiona a tecla do teclado que envia ou confirma o texto, como Enviar, Pesquisar ou Concluído.
- **Nova linha**: faz o que o Enter faz. Em um campo de edição de várias linhas, digita uma nova linha no cursor e o SandFly diz "Nova linha". Em um campo de edição de uma linha, executa a ação do campo, como Pesquisar ou Avançar, ou então faz o que **Enviar texto** faz. Por voz, também "novo parágrafo" ou "pressionar enter".
- **Limpar texto**: exclui todo o texto do campo de edição.
- **Copiar até o início do documento** e **Copiar até o fim do documento**: copiam o texto do cursor até o início ou o fim do texto no campo de edição, sem os espaços e as novas linhas das pontas. Com texto selecionado, a partir do início ou do fim da seleção.
- **Excluir até o início do documento** e **Excluir até o fim do documento**: excluem o texto do cursor até o início ou o fim do texto no campo de edição, e o SandFly fala o texto excluído. Funcionam apenas no campo em que você está digitando; em outro campo, ou em um sem cursor, o SandFly diz "Nenhum cursor neste campo". Esses quatro comandos não funcionam em campos de senha, e quando o cursor já está no início ou no fim o SandFly diz "Início do campo" ou "Fim do campo". Os comandos de voz "copiar até o início" e "excluir até o fim" fazem o mesmo. Veja [](#voice-commands-editing).
- **Contagem de caracteres**: lê o tamanho do texto, como "12 caracteres, 3 palavras". Em um campo de senha, apenas os caracteres são contados. Com texto selecionado, o SandFly também diz quantos caracteres estão selecionados, como "120 caracteres, 20 palavras, 5 selecionados".
- **Contagem de caracteres do item em foco**: lê o tamanho do texto do item em foco, como uma mensagem em uma lista, como faz **Contagem de caracteres**. Um item sem texto próprio, como uma linha de uma lista, conta os textos dos itens dentro dele. Em um campo de texto, ou em uma tecla do teclado, conta o campo de texto. Sem item em foco, o SandFly diz "Nenhum item tem foco". Para adicioná-lo ao menu do SandFly, veja [](#commands-edit-menu).
- **Ler campo de edição**: lê todo o texto do campo de edição, ou "Vazio" e a dica quando ele não tem texto.
- **Traduzir campo de edição**: substitui o texto do campo de edição, ou o texto selecionado, pela tradução dele. Veja [](#translation-text-field).
- **Sugestões de ortografia/gramática**: abre as sugestões para o erro de digitação no cursor. O controle de leitura **Revisar** se move entre os erros. **Digitação** > **Ortografia** define qual corretor ortográfico os encontra; veja [](#keyboards-word-suggestions).
- **Ditar**: veja [](#typing-dictate).
- **Iniciar edição por voz**: grava comandos de voz para o campo de edição, um após o outro. Veja [](#voice-commands-editing).
- **Trocar de teclado**: muda para o próximo teclado. Os métodos de entrada de digitação por voz, como a digitação por voz do Google, são ignorados. Disponível no Android 11 e posterior.
- **Teclado anterior**: muda para o teclado anterior ao atual, o outro sentido pelos teclados em relação a **Trocar de teclado**. Disponível no Android 11 e posterior.
- **Pesquisar emojis**, **Escolher um símbolo**, **Ativar ou desativar o modo de edição**, **Soletrar o campo de senha**, **Ativar ou desativar a entrada em braille**, **Próxima sugestão de palavra**, **Sugestão de palavra anterior**, **Digitar sugestão de palavra**, **Próximo idioma do teclado** e **Idioma anterior do teclado**: comandos do teclado do SandFly. Veja [](#keyboards).

Nenhum desses comandos tem um gesto por padrão. Para atribuir um gesto a um deles, veja [](#commands).

#### Comandos com o foco fora de um campo de edição {#typing-editing-no-field}

Quando o foco não está em um campo de edição, **Colar**, **Recortar**, **Limpar texto**, **Nova linha**, **Copiar até o início do documento**, **Copiar até o fim do documento**, **Excluir até o início do documento**, **Excluir até o fim do documento**, **Contagem de caracteres**, **Ler campo de edição** e **Ditar** agem no campo de edição com foco de entrada ou, se não houver, no primeiro campo de edição da janela atual na ordem de leitura. O foco não se move. Sem nenhum campo de edição na tela, o SandFly diz "Não editável".

### Histórico da área de transferência {#typing-clipboard-history}

O SandFly mantém um histórico dos textos copiados, do mais novo para o mais antigo: até 50 textos, a menos que **Configurações** no histórico esteja definido de outra forma. Cada texto é mantido até 200.000 caracteres, e o histórico até 1.000.000 de caracteres no total: textos mais antigos além disso são removidos. **Adicionar à área de transferência** também para em 200.000 caracteres. O histórico guarda os textos que o SandFly copia e os textos que outros apps copiam enquanto uma janela do SandFly tem o foco. O Android não deixa os apps lerem a área de transferência em segundo plano, então, com o Shizuku ou o root, o interruptor **Adicionar cópias de outros apps** em **Configurações** do histórico adiciona todo texto que outros apps copiam. O histórico é mantido separado dos ajustes e não é incluído no backup dos ajustes.

Para abrir o histórico, execute **Histórico da área de transferência**, a partir dos comandos de **Edição de texto** ou do **Menu de edição**. O histórico abre sobre a tela atual.

- O campo de pesquisa no alto lista apenas os textos que contêm o que foi digitado nele, sem diferenciar maiúsculas de minúsculas, e o SandFly lê quantos foram encontrados. Limpe o campo para listar todos os textos de novo. Durante uma pesquisa, **Selecionar** e **Exportar para arquivo** usam os textos encontrados, e **Limpar histórico** não aparece.
- Toque duas vezes em um texto para colá-lo no campo de edição de onde o histórico foi aberto. Quando o histórico foi aberto sem um campo de edição, o toque duplo abre as ações do texto.
- Toque duas vezes e segure em um texto para abrir as ações dele: **Colar**, **Copiar** de novo, **Adicionar à área de transferência**, **Editar** o texto, **Exportar para arquivo** ou **Remover**. As ações também estão em **Ações** de cada texto.
- **Selecionar** mostra os textos como caixas de seleção. Toque duas vezes nos textos para marcá-los e depois escolha **Remover** ou **Exportar para arquivo** para os textos marcados. Com mais de um texto marcado, **Remover** pede que você confirme antes.
- **Exportar para arquivo** salva o histórico inteiro como um arquivo de texto. Vários textos são separados por uma linha de três hifens entre linhas em branco.
- **Limpar histórico** remove todos os textos, depois que você confirma quando há mais de um.
- **Configurações** define **Máximo de textos**, de 1 a 5000, e **Dias mantidos**. Os textos copiados há mais dias do que esse número são excluídos, mesmo quando o histórico tem menos textos do que o máximo. Copiar um texto de novo reinicia a contagem de dias dele. Deixe **Dias mantidos** vazio para manter os textos até que sejam removidos. Com o Shizuku ou o root, **Configurações** também tem **Adicionar cópias de outros apps**. **Salvar** aplica as alterações.

Para colar sem abrir o histórico, adicione o controle de leitura **Histórico da área de transferência**, no grupo **Ações para o item atual** de **Controles de leitura**. Em um campo de edição, deslize para cima ou para baixo para percorrer os textos do histórico e toque duas vezes para colar o texto que o SandFly leu por último. O controle de leitura vem desativado por padrão. Veja [](#commands).

### Copiar texto da tela {#typing-copy-from-screen}

Estes comandos estão no grupo **Edição de texto** de **Comandos**:

- **Copiar última frase falada**: copia o último texto que o SandFly leu. Por padrão, um toque triplo com três dedos o executa.
- **Adicionar última frase falada à área de transferência**: adiciona o último texto que o SandFly leu ao fim do texto da área de transferência, em uma nova linha, como **Adicionar à área de transferência** faz.
- **Selecionar última frase palavra por palavra**: abre uma lista com as palavras da última frase, para marcar as palavras a copiar.
- **Copiar texto da tela**: abre uma lista com o texto da tela, dividido em endereços e números, caracteres, palavras ou parágrafos, para marcar as partes a copiar. Veja [](#reading-copy-text).
- **Cópia contínua**: move o foco do item com foco por todos os itens depois dele, sem fala, rolando listas e páginas pelo caminho, e coleta o texto de cada item. O SandFly diz "Copiando" no início e toca o som de rolagem a cada rolagem. Toque na tela, pressione uma tecla ou execute outro comando para parar; o título da janela então começa com "Cópia interrompida". No fim, os textos aparecem com uma caixa de seleção cada um; marque os que deseja copiar e escolha **Salvar**. O título mostra quantos textos estão marcados, e **Salvar** mostra o número de caracteres que copia. **A caixa de seleção altera** define o que uma caixa de seleção altera: **Este item**, **Este item e todos abaixo** ou **Todos os itens deste tipo**, os itens do mesmo tipo de controle e ID de visualização no app, como as mensagens de uma conversa. **Selecionar mais** fecha a janela e continua coletando a partir do item depois do último texto, como faz o comando; a janela então mostra os textos de ambas as coletas, com os anteriores marcados como estavam. A cópia contínua para depois de 2.000 itens ou 10 minutos.

Nessas listas, as ações **Iniciar seleção** e **Terminar seleção** de um item marcam todos os itens entre dois itens. Tocar duas vezes e segurar em um item faz o mesmo.

### Edição por partes {#typing-granular-editing}

A edição por partes abre o texto do campo de edição com foco, ou de qualquer item com foco que tenha texto, em uma tela própria, dividido em partes. Para abri-la, escolha **Edição por partes** nas ações de um campo de edição ou execute o comando **Edição por partes** do grupo **Edição de texto** de **Comandos**. Campos de senha não podem ser abertos.

- **Dividir por** escolhe as partes: **Caracteres**, **Palavras**, **Frases**, **Linhas** ou **Parágrafos**. O padrão é **Palavras**, e o SandFly guarda a sua última escolha.
- Toque duas vezes em uma parte para editá-la. Deixá-la vazia a exclui.
- As ações de uma parte são **Selecionar**, **Inserir antes**, **Inserir depois** e **Excluir**. Toque duas vezes e segure em uma parte para abri-las em uma caixa de diálogo. **Iniciar seleção** e **Terminar seleção** selecionam todas as partes entre duas partes.
- Espaços, tabulações e quebras de linha entre as partes são partes à parte, como "2 espaços" ou "Nova linha", e uma linha em branco é lida como "Linha em branco". Um espaço entre duas palavras ou frases, e uma linha em branco entre dois parágrafos, não são partes à parte; eles são excluídos junto com a parte que vem antes.
- **Copiar** copia as partes selecionadas, ou todo o texto quando nenhuma parte está selecionada.
- **Mais** tem **Desfazer**, **Refazer**, **Localizar**, **Localizar próximo**, **Localizar anterior**, **Substituir**, **Adicionar texto no final**, **Selecionar tudo**, **Limpar seleção**, **Cortar o texto selecionado** e **Excluir seleção**. **Substituir** substitui todas as ocorrências, sem diferenciar maiúsculas de minúsculas.
- **Salvar** grava o texto de volta no campo de edição e fecha a tela. Se o campo de edição não existe mais, o texto é copiado.
- Voltar abre uma caixa de diálogo para salvar ou descartar as alterações.

Um texto que não está em um campo de edição, como uma mensagem, pode ser editado e copiado, mas não salvo.

### Inserir matemática {#typing-math}

**Inserir matemática** escreve matemática no campo de edição com foco, como LaTeX ou outra forma, sem que você precise saber LaTeX. Escolha **Inserir matemática** nas ações de um campo de edição, ou use o comando **Inserir matemática** do grupo **Edição de texto** de **Comandos**. O texto selecionado no campo abre para edição e é substituído.

Escreva a matemática no campo **Matemática**, digitada, ditada ou em braille, em qualquer uma destas formas:

- **Palavras**: "x ao quadrado mais 2 x mais 1 igual a 0", "a sobre b", "x elevado a n", "x índice 1", "raiz quadrada de x", "raiz cúbica de 8", "valor absoluto de x", "f de x", "seno de x", "logaritmo natural de x", "somatório de i igual a 1 até n de i ao quadrado", "integral de 0 a 1 de x d x", "limite quando x tende a 0 de …", "mais ou menos", "é menor ou igual a", "pi", "infinito", nomes de letras gregas como "teta", e "delta maiúsculo".
- **Palavras de ciências**: unidades depois de um número, como "9,8 metros por segundo ao quadrado" ou "9.8 m/s^2"; "vetor v", "v em negrito", "vetor unitário i" ou "i chapéu", "cruz" e "ponto" entre vetores, e "módulo de v". Um símbolo de unidade de uma letra, como m, precisa de um espaço depois do número: "2 m" é 2 metros, "2m" é 2 vezes m.
- **Símbolos**: `x^2 + 1`, `(x+1)/2`, `sqrt(x)`, `x_1`, `<=`, `>=`, `!=`, `+-`, `->`, e caracteres matemáticos como ² e √.
- **LaTeX**, incluindo `\ce{…}` para química e `\SI{…}{…}` para unidades.
- **Braille Nemeth**: ative **Digite em braille Nemeth** e digite no teclado braille do SandFly, que digita celas braille neste campo seja qual for a tabela braille dele. Sinais de comparação, como o de igual, precisam de um espaço de cada lado.

**sobre** e `/` pegam o único item de cada lado: "1 sobre 2 x" é metade de x. Para partes mais longas, use parênteses, que não são escritos quando envolvem um numerador, denominador, expoente ou raiz inteiros, ou "fração … sobre … fim da fração". **elevado a**, **índice**, **raiz quadrada de** e **valor absoluto de** pegam um item, ou tudo até **fim da potência**, **fim do índice**, **fim da raiz** ou **fim do valor absoluto**.

**Falado** mostra como o SandFly lê a matemática, e **Texto a inserir** o texto que **Inserir** escreve. **Escrever como** escolhe a forma: **LaTeX entre sinais $**, o padrão, **LaTeX entre sinais $$**, **LaTeX entre \( e \)**, **LaTeX sem delimitadores**, **Texto simples**, como x² + √2, **Braille Nemeth** ou **Braille UEB**. O SandFly guarda a sua última escolha.

**Inserir** escreve o texto no cursor do campo de edição e fecha a tela. Se o campo de edição não existir mais, o texto é copiado. **Copiar** o copia. Quando aberta com o foco fora de um campo de edição, a tela não tem **Inserir**.

### Ditado {#typing-dictation}

#### Ditar em um campo de edição {#typing-dictate}

O comando **Ditar** digita o que você diz no campo de edição com foco, no cursor. Quando o foco não está em um campo de edição, ele digita no campo de edição com foco de entrada ou, se não houver, no primeiro campo de edição da janela atual na ordem de leitura, como **Colar** faz; veja [](#typing-editing-no-field). Em um campo de edição sem foco de entrada, o texto vai para o cursor do campo, ou para o início do texto dele quando não há cursor.

1. Mova o foco para um campo de edição, ou para qualquer item de uma tela com um campo de edição.
2. Execute **Ditar**. Toca um sinal sonoro e a gravação começa. A fala fica em silêncio enquanto o SandFly grava.
3. Fale. A gravação continua durante as pausas.
4. Execute **Ditar** de novo. Toca um segundo sinal sonoro e o SandFly digita o texto.

A gravação para sozinha depois de 15 minutos, ou depois de um tempo de silêncio que você define. Veja [](#typing-dictation-settings).

Por padrão, um toque duplo com dois dedos executa **Ditar, iniciar ou pausar mídia**. Ele inicia **Ditar** quando um campo de edição tem foco de entrada, um teclado está visível ou conectado e nenhuma chamada está ativa; para um ditado que está gravando; caso contrário, inicia ou pausa a mídia. Para os gestos padrão, veja [](#appendix-gestures).

No teclado em braille, mantenha o ponto 4 e deslize para a direita para iniciar e parar **Ditar**. Veja [](#braille-keyboard-dictate).

Em telefones com uma tecla de silenciar, como o Zinwa Q25, mantenha a tecla de silenciar pressionada em um campo de edição para ditar: a gravação começa quando você pressiona a tecla e para quando você a solta. O ajuste é **Teclas de volume** > **Manter pressionada a tecla de silenciar para ditar em campos de texto**, ativado por padrão. Veja [](#buttons-mute-key).

#### Escolher como a fala é reconhecida {#typing-speech-recognition}

Vá para **Digitação** > **Ditado** > **Reconhecimento de fala** e escolha uma das opções a seguir:

- **Automático**: o padrão. O SandFly usa o reconhecimento de fala do Google no dispositivo quando ele está instalado e tem o idioma do telefone; caso contrário, o Rambler, quando há uma chave de API do Gemini e o Rambler aceita o idioma; caso contrário, o GigaAM, para russo quando um modelo GigaAM está baixado ou foi adicionado como arquivo de modelo; caso contrário, o Parakeet, para os idiomas dele quando um modelo Parakeet está baixado; caso contrário, o Whisper, quando um modelo está baixado; caso contrário, o reconhecimento de fala do Android. A tela mostra qual está em uso, como "Automático: Rambler".
- **Reconhecimento de fala do Google no dispositivo**: o reconhecedor do app Reconhecimento e síntese de fala, com os pacotes de idioma offline dele, no idioma do telefone. No Android 13 e posterior, ele acrescenta pontuação e letras maiúsculas enquanto **Pontuação automática** está ativada. Quando o idioma do telefone não tem pacote de idioma, a linha **Baixar** (idioma) **para reconhecimento no dispositivo** abre a tela de download do Reconhecimento e síntese de fala.
- **Rambler (API do Gemini)**: o modelo Gemini 3.5 Transcribe, pela chave de API do Gemini definida em Serviços de IA. Ele remove palavras de preenchimento, resolve autocorreções e formata pontuação, números e listas. Para a chave de API do Gemini, veja [](#descriptions).
- **Whisper**: reconhecimento no telefone, com um modelo Whisper baixado. Veja [](#typing-whisper-models).
- **GigaAM (russo)**: reconhecimento de russo no telefone, com um modelo GigaAM baixado ou um arquivo de modelo GigaAM. O ditado em outros idiomas usa a próxima opção na ordem de **Automático**. Veja [](#typing-gigaam-models).
- **Parakeet (25 idiomas)**: reconhecimento de 25 idiomas europeus no telefone, com um modelo Parakeet baixado. Aparece apenas em telefones com processador ARM de 64 bits e 6 GB de memória ou mais. O Parakeet detecta qual dos idiomas dele está sendo falado. Ele é usado quando o idioma do teclado ou do telefone é um dos idiomas dele; o ditado em outros idiomas usa a próxima opção na ordem de **Automático**. Veja [](#typing-parakeet-models).
- **Reconhecimento de fala do Android**: o serviço de reconhecimento de fala escolhido nas configurações do Android.

Uma opção que não pode ser usada recorre à mesma ordem de **Automático**. O reconhecimento de fala do Android recomeça depois de cada pausa até você parar o ditado e pode tocar o som de início a cada vez. O reconhecimento de fala do Google no dispositivo, e o reconhecimento de fala do Android quando o serviço do Google é o escolhido nas configurações do Android, continuam durante as pausas no Android 13 e posterior e recomeçam a cada cinco minutos; em versões anteriores, recomeçam depois de cada pausa. Se o reconhecedor continua terminando na hora, sem nenhum texto, o ditado para. Se o Rambler não responde, a gravação é transcrita no telefone: russo com o GigaAM quando um modelo GigaAM está baixado; caso contrário, com o Parakeet para os idiomas dele quando um modelo Parakeet está baixado; caso contrário, com o Whisper quando um modelo está baixado.

**Ditar** reconhece o idioma do teclado, como o idioma escolhido no Gboard, quando ele é diferente do idioma do telefone. Com **Idiomas de ditado** escolhidos, um idioma do teclado que não é um deles não é usado: **Ditar** reconhece o idioma do telefone ou, quando esse também não é um deles e só um está escolhido, esse idioma. O reconhecimento de fala do Google no dispositivo então precisa de um pacote de idioma para o idioma do teclado; sem ele, usa-se a próxima forma de reconhecer fala na ordem de **Automático**. Com dois ou mais **Idiomas de ditado** escolhidos, o reconhecimento de fala do Google no dispositivo alterna entre esse idioma e os outros idiomas escolhidos que têm um pacote de idioma, no Android 14 e posterior. Os comandos de voz e outras entradas de voz usam o idioma do telefone.

Com **Transcrição ao vivo do Rambler** ativada, o SandFly envia a gravação em fluxo enquanto você fala e recebe o texto até o momento a cada pausa, para que o texto seja digitado mais cedo depois que você parar. Se o fluxo falha, o SandFly envia a gravação inteira quando você para. Vem ativada por padrão e só aparece quando há uma chave de API do Gemini.

Nota: Com o Rambler, a gravação é enviada ao Google. Com uma chave de API do Gemini do nível gratuito, o Google pode usar o áudio e o texto para melhorar os produtos dele; com uma chave do nível pago, não usa.

#### Modelos do Whisper {#typing-whisper-models}

O Whisper reconhece a fala no telefone, então a gravação fica no telefone. **Digitação** > **Ditado** > **Modelos do Whisper** lista os modelos para baixar:

- **Whisper Tiny** (32 MB), **Whisper Base** (60 MB), **Whisper Small** (190 MB) e **Whisper Large v3 Turbo** (574 MB): modelos multilíngues. Um modelo maior é mais preciso e mais lento.
- **FUTO Tiny**, **FUTO Base** e **FUTO Small**, e versões apenas em inglês de cada um: modelos da FUTO.

Para usar um modelo:

1. Escolha um modelo. O SandFly o baixa, depois de uma confirmação quando se usa dados móveis.
2. Para mudar para outro modelo baixado, escolha-o e depois escolha **Usar**. Para remover um modelo, escolha-o e depois escolha **Excluir**.

O primeiro modelo que você baixa é o que é usado. O Whisper reconhece o idioma descrito em [](#typing-speech-recognition). Com dois ou mais **Idiomas de ditado** escolhidos, um modelo multilíngue detecta qual deles está sendo falado e reconhece esse idioma. Os modelos apenas em inglês reconhecem inglês.

**Arquivo de modelo** adiciona um modelo Whisper seu, no formato whisper.cpp, como um treinado para um idioma, a partir dos arquivos do telefone, com até 4 GB. Depois de adicionado, você pode usá-lo, substituí-lo com **Escolher outro arquivo** ou excluí-lo. Um arquivo que não é um modelo whisper.cpp é recusado.

**Processador**, mostrado apenas em telefones com uma GPU Adreno e um driver OpenCL, escolhe se o Whisper roda na **CPU** ou na **GPU**. Se o Whisper não pode rodar na GPU, ele roda na CPU.

#### Modelos do GigaAM {#typing-gigaam-models}

O GigaAM, da Sber, reconhece russo no telefone, com pontuação, letras maiúsculas e números como dígitos, então a gravação fica no telefone. **Digitação** > **Ditado** > **Modelos GigaAM (russo)** lista os modelos para baixar:

- **GigaAM v4 (8-bit)** (263 MB): a versão mais recente, que também reconhece palavras em inglês.
- **GigaAM v3 (8-bit)** (249 MB): mais preciso que a versão de 4 bits.
- **GigaAM v3 (4-bit)** (154 MB): menor, com uma letra maiúscula faltando de vez em quando.

Baixe, troque e exclua os modelos como com os modelos do Whisper. O primeiro modelo que você baixa é o que é usado. O GigaAM roda na CPU e transcreve gravações longas em partes de até 20 segundos, divididas nas pausas.

**Arquivo de modelo** adiciona um modelo GigaAM v3 ou v4 próprio no formato GGUF do CrispASR, como outra quantização ou uma versão sem pontuação, a partir dos arquivos do telefone, com até 4 GB. Depois de adicionado, você pode usá-lo, substituí-lo com **Escolher outro arquivo** ou excluí-lo. Um arquivo que o GigaAM não consegue carregar é recusado.

#### Modelos do Parakeet {#typing-parakeet-models}

O Parakeet TDT v3, da NVIDIA, reconhece fala no telefone em 25 idiomas europeus, com pontuação e letras maiúsculas, então a gravação fica no telefone. Ele detecta o idioma falado, então você pode ditar em qualquer um dos idiomas dele sem mudar o idioma do teclado. Os idiomas são búlgaro, croata, tcheco, dinamarquês, holandês, inglês, estoniano, finlandês, francês, alemão, grego, húngaro, italiano, letão, lituano, maltês, polonês, português, romeno, russo, eslovaco, esloveno, espanhol, sueco e ucraniano.

O Parakeet precisa de um telefone com processador ARM de 64 bits e 6 GB de memória ou mais. Em outros telefones, a opção Parakeet e os modelos não aparecem, e **Automático** não usa o Parakeet.

**Digitação** > **Ditado** > **Modelos do Parakeet (25 idiomas)** lista **Parakeet TDT 0.6B v3 (8-bit)** (671 MB). Baixe e exclua como com os modelos do Whisper. O Parakeet roda na CPU e transcreve gravações longas em partes de até 20 segundos, divididas nas pausas.

#### Corrigir o ditado com IA {#typing-dictation-correction}

Com **Digitação** > **Ditado** > **Corrigir ditado com IA** ativado, o SandFly envia o texto do reconhecimento do Google no dispositivo, do GigaAM, do Parakeet, do Whisper ou do reconhecimento de fala do Android a um serviço de IA antes de digitá-lo, com até 300 caracteres do texto antes do cursor. O serviço remove palavras de preenchimento, gagueiras e começos falsos, resolve autocorreções ("dois, não, três" vira "três"), acrescenta pontuação e letras maiúsculas, corrige palavras mal ouvidas e formata números, datas e listas. Vem ativado por padrão. O texto do Rambler não é enviado de novo, por isso as **Instruções de correção** não valem para ele, e o ditado em um campo de senha não é enviado.

- **Serviço de IA para ditado**: **O mesmo de Serviços de IA** (o padrão), qualquer serviço de IA configurado ou **IA no dispositivo** quando o modelo dela está baixado. Com a IA no dispositivo, todo o ditado fica no telefone. Veja [](#descriptions).
- **Instruções de correção**: as instruções que o serviço de IA recebe, como um idioma ou um estilo. O campo começa com as instruções internas. Salvá-lo sem alterações ou vazio mantém as instruções internas. As instruções substituem as internas; depois delas vêm o texto antes do cursor, após "Text already in the field before the cursor, for context only:", e a fala reconhecida, após "Recognized speech:", cada um entre aspas triplas ("""). Instruções que se referem ao texto por outros marcadores, como tags, precisam se referir a estes no lugar.
- **Idiomas de ditado**: os idiomas em que você dita. Eles são enviados ao Rambler e ao serviço de IA que corrige o ditado, para que a fala seja escrita no próprio idioma e na própria escrita, limitam o idioma do teclado que **Ditar** reconhece (veja [](#typing-dictation)) e, com dois ou mais escolhidos, o Whisper detecta qual deles está sendo falado (veja [](#typing-whisper-models)) e, no Android 14 e posterior, o reconhecimento de fala do Google no dispositivo alterna entre os que têm um pacote de idioma enquanto você fala, para que você possa misturá-los em um só ditado. Nenhum por padrão: o idioma é detectado. Se o Rambler não aceita um dos idiomas escolhidos, ele detecta o idioma. Os comandos de voz não usam esse ajuste.

Se o serviço não responde em 20 segundos (60 segundos para a IA no dispositivo), ou devolve um texto muito mais longo que a fala, o SandFly digita o texto como foi reconhecido. Executar **Ditar** antes de o serviço responder faz o mesmo na hora.

#### Outros ajustes de ditado {#typing-dictation-settings}

Em **Digitação** > **Ditado**:

- **Pontuação automática**: o reconhecimento de fala do Google acrescenta pontuação e letras maiúsculas. Ativada por padrão. Aparece no Android 13 ou posterior com o reconhecimento de fala do Google instalado.
- **Bloquear palavras ofensivas**: o reconhecimento de fala do Google oculta palavras ofensivas. Ativado por padrão. Aparece com **Pontuação automática**.
- **Parada automática após silêncio**: para a gravação depois de 1, 2, 3, 5, 10, 15 ou 30 segundos, ou 1 minuto, sem fala. O padrão é **Desativado**.
- **Falar texto ditado**: lê o texto depois que o SandFly o digita, exceto em campos de senha. Ativado por padrão.
- **Manter modelos de reconhecimento carregados**: por quanto tempo um modelo Whisper, GigaAM ou Parakeet e o modelo da IA no dispositivo ficam na memória depois do uso: **Descarregar após o uso** (o padrão), 5, 15 ou 30 minutos, ou **Até o SandFly parar**. Um modelo carregado começa mais cedo e usa memória.
- **Servidor de download de modelos**: de onde os modelos são baixados, **Hugging Face** (o padrão) ou **hf-mirror.com**.

### Teclado de escrita manual {#typing-handwriting}

A escrita à mão do SandFly é um teclado que digita o que você escreve na tela com um dedo. Está disponível em telefones e tablets com Android 11 ou posterior. O teclado ocupa a tela inteira e, enquanto o SandFly está ativado, os toques nele vão direto para ele, em vez de passar pela exploração de toque.

#### Ativar o teclado de escrita manual {#typing-handwriting-turn-on}

1. Vá para **Digitação** > **Teclado de escrita manual**. Os ajustes de teclado do Android abrem.
2. Ative **Escrita à mão SandFly**.
3. Em um campo de edição, escolha **Escrita à mão SandFly** como teclado, por exemplo, com o comando **Trocar de teclado** ou com o seletor de teclado do Android.

Na primeira vez que o teclado abre, um tutorial percorre a escrita de uma letra, de uma palavra e de cada gesto, e avança quando você faz cada etapa. Nada é digitado no campo durante o tutorial. Para encerrá-lo antes, deslize para baixo com três dedos. Para abri-lo de novo, toque com três dedos.

A escrita à mão é reconhecida no telefone pelo Google ML Kit, no idioma do telefone. Na primeira vez, o SandFly mostra uma caixa de diálogo para baixar o modelo de reconhecimento, de cerca de 20 MB, e anuncia quando o download termina.

#### Escrever com o teclado de escrita manual {#typing-handwriting-write}

Escreva uma letra, várias letras ou uma palavra inteira em qualquer lugar da tela. Os traços que se seguem dentro do tempo de espera formam uma só escrita, que então é digitada e lida. Pontos, como o de um i, contam como traços.

**Digitação** > **Espera após escrever** define a espera, de 0,2 a 1 segundo; o padrão é 0,6 segundo. Uma espera menor digita mais cedo, mas cada traço de uma letra com vários traços, como o H, precisa começar dentro dela. O ajuste também vale para os comandos **Escrever a letra de um controle de leitura** e **Escrever o nome de um app para abri-lo**. Veja [](#commands).

Um dedo escreve. Gestos com dois a quatro dedos executam ações. Estes são os gestos padrão; para alterá-los, veja [](#typing-handwriting-gestures).

| Gesto | Ação |
| --- | --- |
| Deslizar para a direita com dois dedos | Digitar um espaço |
| Deslizar para a esquerda com dois dedos | Excluir o caractere antes do cursor |
| Deslizar para baixo com dois dedos | Nova linha, ou a ação do campo, como Enviar, Pesquisar ou Concluído |
| Deslizar para cima com dois dedos | Substituir a última escrita pela próxima interpretação do mesmo tamanho, como "h" no lugar de "H" |
| Toque com dois dedos | Ler o texto antes do cursor |
| Deslizar para baixo com três dedos | Ocultar o teclado |
| Deslizar para a direita ou para a esquerda com três dedos | Mudar para o próximo teclado ou para o anterior (Android 9 e posterior) |
| Toque com três dedos | Abrir o tutorial |

**Digitação** > **Teclado falado** > **Teclado de escrita manual** define o que o teclado lê enquanto você digita: cada escrita, cada palavra quando um espaço ou uma nova linha a termina, ambas ou nada. Os caracteres excluídos e as interpretações que substituem a última escrita são lidos seja qual for o eco. Em campos de edição do SandFly, o texto antes do cursor não é lido, e uma exclusão é lida apenas como "Excluído".

Enquanto o teclado de escrita manual está visível, só são executados os comandos que não abrem nenhuma janela, como os de navegação e os controles de leitura, também quando gestos do teclado de escrita manual os executam.

#### Alterar os gestos do teclado de escrita manual {#typing-handwriting-gestures}

**Digitação** > **Gestos do teclado de escrita manual** define o que cada gesto executa: um toque, toque duplo ou toque triplo, ou um deslize para cima, para baixo, para a esquerda ou para a direita, com dois, três ou quatro dedos. Escolha uma ação do teclado, ou **Comando do SandFly** e depois um comando nas listas de comandos do SandFly. Os gestos que não estão na tabela acima vêm com **Nenhuma ação** por padrão. O teclado lê os gestos quando abre.

Quando um toque duplo ou triplo tem uma ação, um toque com o mesmo número de dedos espera o próximo toque antes de executar a ação dele.

As ações são:

- **Digitar um espaço**, **Excluir o caractere antes do cursor**, **Nova linha ou ação do campo** e **Próxima interpretação da última escrita**.
- **Ler o texto antes do cursor** e **Ler todo o texto**.
- **Ir para o próximo caractere**, **Ir para o caractere anterior**, **Ir para a próxima palavra**, **Ir para a palavra anterior**, **Ir para a próxima frase**, **Ir para a frase anterior**, **Ir para o próximo parágrafo** e **Ir para o parágrafo anterior**. O SandFly lê o caractere, a palavra, a frase ou o parágrafo por onde passou, ou "Início do campo" ou "Fim do campo". Um parágrafo termina em uma quebra de linha.
- **Ir para o início do texto** e **Ir para o fim do texto**.
- **Ativar ou desativar o modo de seleção**. Enquanto o modo de seleção está ativado, os movimentos do cursor selecionam texto, e o SandFly lê o texto selecionado ou desmarcado. Digitar, excluir, recortar, copiar e colar desativam o modo de seleção.
- **Selecionar tudo**, que também ativa o modo de seleção, **Recortar**, **Copiar**, **Colar** e **Selecionar tudo e excluir**. Recortar e copiar colocam o texto no histórico da área de transferência. Veja [](#typing-clipboard-history).
- **Abrir o tutorial**, **Ocultar o teclado**, **Próximo teclado** e **Teclado anterior**.

Um gesto que recebe um comando do SandFly o executa como um gesto do SandFly, se o comando não abre nenhuma janela. Os comandos de controle de leitura agem no campo de texto, como com outros teclados: por exemplo, dê a dois gestos **Mover o controle de leitura para baixo ou para frente** e **Mover o controle de leitura para cima ou para trás** para mover por caracteres, palavras, linhas ou parágrafos, e escolha o controle de leitura com **Próximo controle de leitura** e **Controle de leitura anterior**. Um comando também pode receber um gesto do teclado de escrita manual em **Comandos** > um comando > **Gestos do teclado de escrita manual**. Veja [](#commands).

O tutorial ensina os gestos padrão. Em campos de edição do SandFly, das ações só são executadas **Selecionar tudo**, **Recortar**, **Copiar**, **Colar** e **Selecionar tudo e excluir**, e nada é lido.

### Teclados físicos {#typing-physical-keyboard}

Enquanto um teclado físico está conectado, o grupo **Teclado físico** de **Digitação** tem **As teclas de letras pressionam os botões do teclado numérico**, **Enter envia mensagens**, **Teclado SandFly**, **Digitação ao manter uma tecla pressionada**, **Caracteres por pressionamento duplo**, **Espaço duplo digita um ponto final**, **Entrada em braille**, **Pressionamentos das teclas braille**, **Teclas braille**, **Contrações UEB**, **Abreviações**, **Correção automática**, **Sugestões de palavras**, **Sugestões da próxima palavra**, **Falar sugestão**, **Enter digita a sugestão falada**, **Idioma da lista de palavras**, **Idiomas do teclado**, **Excluir palavras aprendidas**, **Falar caracteres de senhas** e **Configurações do teclado físico do Android**. Esses ajustes são descritos em [](#keyboards).

O grupo **Ortografia** de **Digitação** tem **Corretor ortográfico**, **Idioma do corretor ortográfico** e **Baixar dicionário** ou **Excluir dicionário**, para o teclado do SandFly, a revisão, o teclado em braille e o teclado de escrita manual, com ou sem um teclado físico. Eles são descritos em [](#keyboards-word-suggestions).
