## Tradução {#translation}

O SandFly pode traduzir o que ele falou por último, o texto de um campo de edição e, com a tradução automática, toda a fala e as notificações em outros idiomas. As traduções são feitas no telefone ou por um serviço de tradução ou serviço de IA que você escolhe. Os ajustes ficam em **Tradução**.

### Traduzir a última frase falada {#translation-last-phrase}

**Traduzir a última frase falada** traduz o que o SandFly falou por último e lê a tradução. Com o foco em um campo de edição, ela traduz o texto do campo, exceto em campos de senha.

O comando está na categoria **Leitura** em **Comandos** e não tem gesto por padrão. Atribua-o a um gesto ou a uma tecla ali. Consulte [](#commands).

1. Mova o foco para um item ou deixe o SandFly ler alguma coisa.
2. Execute **Traduzir a última frase falada**.

O SandFly lê a tradução. Quando o texto já está no idioma de destino, o SandFly diz "Já está em" e o idioma. Com **No dispositivo (ML Kit)** e **Detectar idioma**, um texto com letras de dois alfabetos, como um texto em inglês com a função dita em árabe, é traduzido a partir do idioma do alfabeto que tem mais letras. Quando não há nada para traduzir, o SandFly diz "Nada para traduzir".

Se você executar o comando de novo logo em seguida, o SandFly traduz o mesmo texto original outra vez, e não a tradução, de modo que um idioma que você mudou nesse meio-tempo passa a valer. Uma tradução é mantida até o texto ou os ajustes mudarem, então executar o comando de novo não envia o texto ao serviço outra vez.

A tradução é adicionada ao histórico de fala, de modo que os comandos que repetem, soletram e copiam a última frase falada funcionam com ela. Textos com mais de 5.000 caracteres são cortados.

### Traduzir o texto que você escreve {#translation-text-field}

**Traduzir campo de edição** substitui o texto do campo de edição com foco pela tradução dele, feita pelo serviço de tradução. Quando há texto selecionado, somente a seleção é traduzida. O comando não está disponível em campos de senha.

O comando está na categoria **Edição de texto** em **Comandos** e não tem gesto por padrão.

1. Escreva um texto em um campo de edição. Para traduzir uma parte dele, selecione essa parte.
2. Execute **Traduzir campo de edição**.
3. Escolha o idioma na lista. Os idiomas escolhidos antes vêm primeiro.

O SandFly lê a tradução. Para devolver o texto ao que era, execute o comando de novo antes de alterar o texto ou de selecionar qualquer parte dele.

Para usar sempre o mesmo idioma, escolha-o em **Tradução** > **Traduzir campos de texto para**. O padrão é **Perguntar sempre**. O idioma do texto é detectado; **Traduzir de** e **Traduzir para** não se aplicam.

Textos com mais de 5.000 caracteres não são traduzidos; selecione uma parte deles. Se o texto mudar enquanto está sendo traduzido, ele não é substituído.

### Escolher o serviço de tradução {#translation-service}

1. Vá para **Tradução** > **Serviço de tradução**.
2. Escolha o que traduz.

A lista tem, nesta ordem:

- **No dispositivo (ML Kit)**: traduz no telefone com idiomas baixados. É o padrão nos telefones. Não está disponível nos relógios. Consulte [](#translation-on-device).
- Os modelos que só traduzem, como **Hy-MT3 1.8B**, com o tamanho deles e a memória de que precisam. Consulte [](#translation-on-device-model).
- Os modelos baixados da IA no dispositivo, como **Gemma 4 E2B**. Consulte [](#translation-on-device-model).
- **O mesmo de Serviços de IA**: o que **Serviços de IA** usa: o modelo de IA no dispositivo enquanto **Usar IA no dispositivo** está ativado; caso contrário, o serviço de IA em uso, como o SandFly Pro, o Gemini ou o Claude. É o padrão nos relógios. Consulte [](#descriptions-ai-services).
- Os serviços de IA que estão configurados, como **Gemini** ou **Claude**. Depois de um serviço, escolha o modelo dele: **Modelo nas configurações de** **_serviço_**, um modelo da lista do serviço ou **Insira um nome de modelo**. O SandFly Pro não tem escolha de modelo. O serviço traduz também enquanto **Usar IA no dispositivo** está ativado.
- **Google Cloud Translation**, **DeepL** e **Microsoft Translator**: precisam da sua chave de API do serviço.
- **LibreTranslate**: precisa do endereço de um servidor LibreTranslate, como `https://libretranslate.com` ou o seu próprio servidor, e de uma chave de API se o servidor exigir uma.

**Serviço de tradução** mostra o que traduz, com o modelo de um serviço de IA quando um é escolhido. Quando você escolhe um serviço que precisa de uma chave de API ou de um endereço, o SandFly os pede na hora. Os ajustes do serviço ficam então em uma categoria própria na tela **Tradução**, como **Configurações do DeepL**:

- O item da chave de API, como **Chave de API do DeepL**: cole a chave e escolha **Salvar**. **Obter uma chave** abre o site do serviço, onde você cria uma chave. Para remover a chave, limpe o campo e escolha **Salvar**.
- **Endereço**, para o LibreTranslate: o endereço do servidor. Ele precisa começar com `https://`.
- **Região**, para o Microsoft Translator: a região do Azure do seu recurso do Translator, como `westeurope`. Deixe em branco para um recurso global (**Global**).

Um serviço que não está pronto mostra "não configurado" depois do nome. Um serviço de IA que deixou de estar configurado mostra "não configurado", e o serviço em **Serviços de IA** é usado. O texto que você traduz é enviado ao serviço, exceto com **No dispositivo (ML Kit)**, com um modelo no dispositivo ou com **O mesmo de Serviços de IA** enquanto a IA no dispositivo está ativada. As chaves de API ficam no telefone: os ajustes exportados não as incluem.

### Modelos de IA no dispositivo para tradução {#translation-on-device-model}

Um modelo em **Serviço de tradução** traduz no telefone, com **Usar IA no dispositivo** ativado ou desativado, e não precisa de nenhum outro modelo da IA no dispositivo. Ele não é usado para **Descrever imagem** nem para outras solicitações, a menos que também seja o modelo da IA no dispositivo.

Os modelos baixados da IA no dispositivo são listados. Baixe-os em **Serviços de IA** > **IA no dispositivo**. Consulte [](#descriptions-on-device-download). Quando o modelo escolhido é excluído, **Serviço de tradução** passa a ser **O mesmo de Serviços de IA**.

**Hy-MT3 1.8B** (1,8 GB, experimental) é um modelo de tradução da Tencent para cerca de 100 idiomas. Ele precisa de cerca de 4 GB de memória e é listado quando o telefone tem memória suficiente ou quando ele já está baixado. Quando você o escolhe e ele não está baixado, o SandFly o baixa; em dados móveis, o SandFly pergunta antes. **Serviço de tradução** mostra o progresso do download, e as traduções usam **O mesmo de Serviços de IA** até o download terminar. Exclua-o em **Serviços de IA** > **IA no dispositivo** > **Gerenciar modelos**.

**Hy-MT3 1.8B** recebe somente o idioma de destino. Quando **Traduzir de** é **Detectar idioma** e **Traduzir texto no idioma de destino para** define um idioma, o SandFly identifica no telefone o idioma do texto, como em **No dispositivo (ML Kit)**, e traduz para esse idioma o texto que já está no idioma de destino. Textos com mais de 1.500 caracteres são cortados nos primeiros 1.500 caracteres.

Somente um modelo de IA no dispositivo é carregado por vez. Quando o modelo da tradução é outro modelo que não o da IA no dispositivo, uma tradução descarrega o modelo da IA no dispositivo e carrega o modelo da tradução, e a próxima solicitação ao modelo da IA no dispositivo, como **Descrever imagem**, o descarrega de novo. O modelo que está carregado fica na memória conforme **Manter modelos de reconhecimento carregados** define. Consulte [](#descriptions-model-settings).

### Escolher os idiomas {#translation-languages}

- **Traduzir de**: **Detectar idioma** (o padrão) ou um idioma.
- **Traduzir para**: **Idioma do dispositivo** (o padrão) ou um idioma.
- **Traduzir texto no idioma de destino para**: um segundo idioma para textos que já estão no idioma de destino, ou **Não traduzir** (o padrão). Por exemplo, uma pessoa de língua inglesa que lê alemão e inglês pode escolher o alemão aqui. Aparece somente enquanto **Traduzir de** é **Detectar idioma**.
- **Inverter idiomas**: troca os idiomas de **Traduzir de** e **Traduzir para**, e o SandFly diz o novo par. Aparece somente enquanto **Traduzir de** é um idioma.

Com **No dispositivo (ML Kit)**, as listas mostram os idiomas que a tradução no dispositivo aceita. A detecção de idioma é feita no telefone. O bashkir só aparece com **Google Cloud Translation**, **Microsoft Translator** e um **Serviço de IA** que não seja um modelo no telefone. Na primeira vez, o SandFly pode dizer "A detecção de idioma está sendo baixada. Tente de novo em instantes."

### Idiomas no dispositivo {#translation-on-device}

Com **No dispositivo (ML Kit)** como serviço de tradução ou como serviço da tradução automática, a categoria **Configurações no dispositivo (ML Kit)** tem estes itens:

- **Idiomas no dispositivo**: lista os idiomas e quais estão baixados. Escolha um idioma que não está baixado para baixá-lo, cerca de 30 MB, ou um idioma baixado para excluí-lo.
- **Baixar todos os idiomas**: baixa todos os idiomas que ainda não foram baixados, um de cada vez, depois de uma caixa de diálogo com o número e o tamanho deles. Enquanto são baixados, o item mostra quantos já terminaram, e o SandFly anuncia cada quarto do progresso enquanto a tela **Tradução** está aberta. Os downloads continuam depois que você sai da tela. Escolha o item de novo para interrompê-los.
- **Baixar idiomas somente por Wi-Fi** (desativado por padrão): os idiomas são baixados somente por Wi-Fi.

Um idioma que é necessário e não está baixado é baixado na primeira vez em que é preciso, junto com o inglês, pelo qual os outros pares de idiomas são traduzidos. O SandFly diz quais idiomas estão sendo baixados.

### Tradução automática {#translation-automatic}

A categoria **Tradução automática** tem estes ajustes:

- **Tradução automática** (desativada por padrão): a fala em um idioma diferente de **Traduzir para** é traduzida antes de o SandFly a ler, inclusive as notificações.
- **Traduzir notificações** (desativado por padrão): traduz somente as notificações, enquanto **Tradução automática** está desativada.
- **Serviço da tradução automática**: **No dispositivo (ML Kit)**, **Google Cloud Translation**, **DeepL**, **Microsoft Translator** ou **LibreTranslate**. Modelos e serviços de IA não são oferecidos. O padrão é o serviço de tradução, ou **No dispositivo (ML Kit)** quando o serviço de tradução é um modelo ou serviço de IA.
- **Idiomas não traduzidos**: idiomas que o SandFly lê como estão, como idiomas que você entende. Nenhum por padrão.

Os dois últimos ajustes ficam disponíveis enquanto **Tradução automática** ou **Traduzir notificações** está ativada.

Para ativar e desativar a tradução automática sem abrir os ajustes, use o controle de leitura **Tradução automática**. Ele vem desativado por padrão; ative-o em **Controles de leitura**. O comando **Tradução automática**, na categoria **Leitura** em **Comandos**, faz o mesmo; ele não tem gesto por padrão. Consulte [](#commands).

#### Como a tradução automática funciona {#translation-automatic-details}

O SandFly identifica no telefone o idioma de cada enunciado. O texto que está no idioma de destino, em um dos **Idiomas não traduzidos** ou, quando **Traduzir de** é um idioma, em qualquer outro idioma, é lido como está e não é enviado a um serviço. O texto com menos de três letras não é verificado, nem o texto marcado com um idioma que não é traduzido, como as teclas do teclado e as letras fonéticas.

Os sons e as vibrações de um enunciado tocam na hora, e as palavras vêm depois, quando a tradução está pronta. Uma tradução que leva mais de 3 segundos, ou que falha, é substituída pelo texto original. O SandFly guarda as traduções recentes, de modo que voltar a um item não o traduz de novo.

Com **No dispositivo (ML Kit)**, um idioma que não está baixado começa a ser baixado quando o SandFly tem certeza dele. Enquanto ele é baixado, a fala é lida sem tradução, e, quando o download termina, o SandFly lê de novo, traduzido, o item em que você está, a menos que você tenha passado para outro. Uma notificação espera o download por até 30 segundos.

As notificações são traduzidas antes de entrar na fila, para manter o seu lugar. Uma notificação lida com um perfil de voz mantém a voz desse perfil. As notificações privadas não são traduzidas, de modo que o texto delas nunca é enviado a um serviço. Consulte [](#notifications).

### Como as traduções são lidas {#translation-speech}

A categoria **Fala** tem estes ajustes:

- **Usar uma voz do idioma de destino** (ativado por padrão): a tradução é marcada com o idioma dela, e o SandFly troca a voz como faz com outros textos nesse idioma, seguindo os ajustes de idioma em **Fala**. Consulte [](#speech).
- **Falar o idioma original** (desativado por padrão): o SandFly diz o idioma do texto original antes da tradução, como "Original em alemão:".
- **Copiar traduções para a área de transferência** (desativado por padrão): cada tradução é copiada para a área de transferência.

### Mensagens de erro da tradução {#translation-errors}

Quando uma tradução falha, o SandFly diz o motivo, por exemplo:

- Falta a chave de API ou o endereço do LibreTranslate: "Insira a chave de API do DeepL nas configurações de Tradução."
- O serviço não aceitou a chave de API, ou o limite de uso dele foi atingido.
- Não é possível acessar o serviço.
- O serviço não traduz o idioma.
- "Idioma não detectado".
- Os idiomas para a tradução no dispositivo ainda estão sendo baixados ou não puderam ser baixados.

Em outras falhas, o SandFly diz que o serviço não conseguiu traduzir o texto, com a mensagem do serviço.
