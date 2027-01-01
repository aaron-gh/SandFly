## Descrições de imagens e da tela {#descriptions}

O SandFly pode descrever a imagem em foco, a tela inteira e a visão da câmera traseira, e responder a perguntas sobre elas. As descrições vêm de uma destas fontes:

- Um serviço de IA, como Gemini, Claude ou OpenAI, com a sua própria chave de API. Consulte [](#descriptions-ai-services).
- O SandFly Pro, sem chave de API. Consulte [](#pro).
- Um modelo que é executado no telefone, sem nada enviado pela rede. Consulte [](#descriptions-on-device).

O texto em imagens é reconhecido no telefone e não precisa de nenhuma delas.

Os ajustes das descrições ficam em duas telas: **Descrições de imagens e da tela** ativa as descrições e abre o Reconhecimento ao vivo; **Serviços de IA** escolhe o que faz as descrições. As descrições precisam de um telefone ou tablet: não estão disponíveis em relógios nem em TVs.

### Configurar as descrições de imagens e da tela {#descriptions-set-up}

1. Configure um serviço de IA, o SandFly Pro ou a IA no dispositivo. Consulte [](#descriptions-set-up-service), [](#pro) ou [](#descriptions-on-device-download).
2. Vá para **Descrições de imagens e da tela** e ative **Descrições detalhadas de imagens**.
3. Leia a caixa de diálogo sobre o que é enviado e a quem, e escolha **Ativar**.

Se você executar **Descrever imagem** com **Descrições detalhadas de imagens** desativado, o SandFly mostra a caixa de diálogo **Ativar as descrições detalhadas de imagens?**. **Ativar** ativa o ajuste e descreve a imagem; **Agora não** o mantém desativado, e o SandFly lê apenas o texto da imagem.

Na primeira vez que você executa **Descrever a tela**, o SandFly mostra a caixa de diálogo **Descrição da tela** sobre a captura de tela que é enviada. Escolha **Ativar** para descrever a tela.

### Ajustes das descrições de imagens e da tela {#descriptions-settings}

**Descrições de imagens e da tela** tem estes ajustes:

- **Descrições detalhadas de imagens** (desativado por padrão): **Descrever imagem** envia a imagem em foco ao serviço de IA, ou ao modelo no dispositivo, para obter uma descrição completa.
- **Serviço de IA para descrições**: o serviço de IA e o modelo que descrevem imagens e telas, respondem a perguntas sobre elas e descrevem a visão da câmera no Reconhecimento ao vivo. Consulte [](#descriptions-service-per-use).
- **Salvar descrições** (ativado por padrão): o SandFly guarda no telefone as descrições que **Descrever imagem** e **Descrever a tela** obtêm, e dá de novo uma descrição salva para a mesma imagem ou tela sem enviar uma solicitação. Consulte [](#descriptions-describe-image).
- **Excluir descrições salvas**: exclui todas as descrições salvas.
- **Descrições automáticas de texto em imagens**: o SandFly lê o texto de uma imagem quando o foco se move para ela. Escolha **Todas as imagens**, **Apenas imagens sem etiquetas** (o padrão) ou **Não descrever imagens**. O texto é reconhecido no telefone.
- **Sistema de escrita do reconhecimento de texto**: o sistema de escrita que o reconhecimento de texto no telefone lê para idiomas sem um modelo de reconhecimento de texto: **Automático** (o padrão), **Latino**, **Devanágari**, **Chinês**, **Japonês** ou **Coreano**. Consulte [](#descriptions-text-models).
- **Modelos de reconhecimento de texto**: baixa e exclui os modelos de reconhecimento de texto para idiomas escritos em cirílico, árabe, hebraico, grego, tailandês e outros sistemas de escrita. Consulte [](#descriptions-text-models). Não existe em relógios.
- **Reconhecimento ao vivo**: abre a tela Reconhecimento ao vivo. Consulte [](#descriptions-live-recognition). Somente em dispositivos com câmera.
- **Tirar foto e descrever** > **Orientação de enquadramento** (desativado por padrão) e **Ligar a lanterna quando estiver escuro** (desativado por padrão): consulte [](#descriptions-take-picture-framing). Somente em dispositivos com câmera.

### Modelos de reconhecimento de texto {#descriptions-text-models}

O reconhecimento de texto no telefone lê letras latinas, chinês, japonês, coreano e devanágari. Chinês, japonês, coreano ou devanágari é lido quando o idioma da fala ou um idioma do telefone é escrito nele. Quando todos esses idiomas são escritos em letras latinas, o primeiro idioma de **Fala** > **Vozes por idioma**, ou de um teclado ativado, que seja escrito em um desses quatro sistemas de escrita o escolhe, como o nepalês para o devanágari. As letras latinas são lidas junto com cada um deles. Para ler um desses sistemas de escrita independentemente dos idiomas, escolha-o em **Descrições de imagens e da tela** > **Sistema de escrita do reconhecimento de texto**; **Automático** (o padrão) o escolhe a partir dos idiomas. Para outros sistemas de escrita, o reconhecimento de texto usa um modelo do idioma, que você baixa antes. Há modelos para:

- Cirílico: russo, ucraniano, bielorrusso, búlgaro, sérvio, macedônio, cazaque, quirguiz, tajique, mongol, tártaro, e uzbeque e azerbaijano em cirílico. Os outros idiomas escritos em cirílico usam o modelo de russo.
- Escrita árabe: árabe, persa, urdu, pachto, sindi e uigur.
- Escrita hebraica: hebraico e iídiche.
- Sistemas de escrita do Sul e do Sudeste da Ásia: bengali, assamês, punjabi, gujarati, odia, tâmil, telugo, canarês, malaiala, cingalês, tailandês, laosiano, khmer, birmanês, tibetano, dzongkha e divehi.
- Outros sistemas de escrita: grego, armênio, georgiano, amárico, tigrínia, siríaco, cheroqui e inuktitut.

O SandFly usa o modelo do idioma da fala, ou do primeiro idioma do telefone, que é escrito em um desses sistemas de escrita, também quando **Sistema de escrita do reconhecimento de texto** está definido para um sistema de escrita. Sem o modelo, somente as letras latinas, ou o sistema de escrita escolhido em **Sistema de escrita do reconhecimento de texto**, são lidos, e o SandFly diz uma vez que o modelo não foi baixado.

1. Vá para **Descrições de imagens e da tela** > **Modelos de reconhecimento de texto**.
2. Escolha o idioma. O tamanho do modelo aparece abaixo dele. O modelo é baixado, junto com o das letras latinas na primeira vez, para que o texto nos dois seja lido. Em dados móveis, primeiro abre uma caixa de diálogo de confirmação com o tamanho.

Para interromper um download, escolha o idioma de novo. Para excluir um modelo, escolha um idioma baixado e depois **Excluir**. O modelo das letras latinas é excluído junto com o último idioma.

Os modelos vêm do projeto Tesseract OCR e são lidos pelo Tesseract no telefone. O reconhecimento é mais lento do que para outros sistemas de escrita.

### Descrever uma imagem {#descriptions-describe-image}

1. Mova o foco para uma imagem.
2. Execute **Descrever imagem**. Ele está no menu do SandFly, e você pode atribuí-lo a um gesto ou a uma tecla. Consulte [](#descriptions-commands).

O SandFly abre a janela **Descrição da imagem** com a descrição e o texto encontrado na imagem. Na janela, você pode copiar a descrição, avaliá-la e fazer perguntas sobre a imagem. Consulte [](#descriptions-questions).

Quando não é possível fazer uma descrição detalhada, o SandFly lê o texto da imagem e diz o motivo, por exemplo "Não é possível obter uma descrição mais detalhada da imagem" com o motivo, ou "Conecte-se à Internet para ver uma descrição mais detalhada da imagem."

Para ouvir a descrição sem abrir a janela, execute **Falar a descrição da imagem**.

Com um serviço de IA ou o SandFly Pro, **Descrever imagem**, **Falar a descrição da imagem**, **Descrever a tela** e **Falar a descrição da tela** leem a descrição frase por frase à medida que ela chega. A janela abre com o primeiro texto e vai sendo preenchida conforme o resto chega; o texto e os ícones reconhecidos no telefone são acrescentados no fim. Um deslize ou um comando que interrompe a fala interrompe o restante das frases, mas a janela ainda recebe a descrição inteira, e a descrição inteira é salva. As respostas a perguntas, o Reconhecimento ao vivo e a IA no dispositivo dão a resposta inteira de uma vez.

Com **Salvar descrições** ativado, o SandFly guarda cada descrição no telefone. Quando você executa de novo **Descrever imagem**, **Falar a descrição da imagem**, **Descrever a tela** ou **Falar a descrição da tela** exatamente na mesma imagem ou tela, o SandFly mostra ou diz a descrição salva na hora, sem enviar uma solicitação ao serviço de IA, ao SandFly Pro ou ao modelo no dispositivo. Uma imagem só conta como a mesma quando todos os pixels são iguais, então a mesma imagem mostrada em outro tamanho, ou uma tela em que mudou qualquer coisa além da barra de status e da barra de navegação, recebe uma nova descrição. Uma descrição salva só é dada enquanto **Idioma das respostas da IA** é o mesmo de quando ela foi feita.

Para obter uma nova descrição em vez de uma salva, execute o comando de novo em até 2 minutos. A nova descrição substitui a salva. O SandFly guarda até 2.000 descrições; quando há mais, ele exclui primeiro as menos usadas. As perguntas sobre uma imagem ou a tela sempre são enviadas.

### Descrever a tela {#descriptions-describe-screen}

Execute **Descrever a tela**. O SandFly tira uma captura de tela, a envia junto com os itens da tela e abre a janela **Descrição da tela** com uma descrição da tela. Na janela, você pode fazer perguntas sobre a tela. Consulte [](#descriptions-questions).

Para ouvir a descrição sem abrir a janela, execute **Falar a descrição da tela**.

**Descrever a tela** está disponível apenas nos idiomas do telefone que ele aceita. Não é possível tirar capturas de tela de janelas seguras, como as de alguns apps de bancos.

### Ler o texto de uma imagem ou da tela {#descriptions-read-text}

**Ler texto na imagem** lê o texto do item em foco, e **Ler texto na tela**, o texto da tela inteira. O SandFly tira uma captura de tela, reconhece o texto no telefone e o lê, de cima para baixo. Texto em cirílico, árabe, hebraico, grego, tailandês e outros sistemas de escrita precisa do modelo do idioma. Consulte [](#descriptions-text-models).

O serviço de IA para descrições, o SandFly Pro ou o modelo no dispositivo transcreve a captura de tela em vez disso:

- quando nenhum texto é reconhecido no telefone
- primeiro, quando o idioma da fala, o idioma do SandFly ou o idioma do telefone é escrito em um sistema de escrita que não é reconhecido no telefone: um sistema com um modelo que não foi baixado, como o árabe antes de o modelo ser baixado, ou um sistema sem modelo

O SandFly toca sons de progresso até o texto ser lido. A captura de tela é enviada somente depois de você concordar em enviar imagens, para **Ler texto na imagem**, ou capturas de tela, para **Ler texto na tela**: ative **Descrições detalhadas de imagens** ou escolha **Ativar** na caixa de diálogo **Descrição da tela**. Consulte [](#descriptions-set-up). Com a IA no dispositivo, nada é enviado. Quando não há texto, ou nenhum deles consegue transcrevê-lo, o SandFly diz "Nenhum texto encontrado".

Os dois comandos precisam do Android 11 ou posterior. Não é possível tirar capturas de tela de janelas seguras, como as de alguns apps de bancos.

### Ler legendas {#descriptions-subtitles}

**Ler legendas** ativa ou desativa a leitura de legendas. Enquanto ela está ativada, o SandFly tira uma captura de tela cerca de uma vez por segundo, reconhece no telefone o texto do terço inferior da tela e lê as linhas que não estavam na captura de tela anterior. O texto igual ao de antes, ou que difere apenas em algumas letras, não é lido de novo. As linhas sem letras, como o tempo de um vídeo, não são lidas.

**Ler legendas no item em foco** faz o mesmo no item em foco, como um reprodutor de vídeo que não ocupa a tela inteira. Mova o foco para o item antes.

O SandFly diz "Leitura de legendas ativada" e "Leitura de legendas desativada". A leitura de legendas para quando você executa de novo um dos dois comandos, quando outro app passa para o primeiro plano ou quando a tela se apaga. Com **Tradução automática** ativada, as legendas são traduzidas. Consulte [](#translation-automatic).

O texto é reconhecido como em **Ler texto na tela**, sem o serviço de IA. Os dois comandos precisam do Android 11 ou posterior. Os apps que bloqueiam capturas de tela, como alguns apps de streaming de vídeo, não mostram texto. No Android 14 e posterior, o SandFly diz "Este app bloqueia capturas de tela, então não é possível ler as legendas dele" quando a leitura de legendas começa em um app assim ou quando uma das telas dele passa para o primeiro plano.

### Fazer perguntas sobre uma imagem ou a tela {#descriptions-questions}

As perguntas vão para o mesmo serviço de IA ou modelo no dispositivo que fez a descrição.

Na janela **Descrição da imagem** ou **Descrição da tela**:

- **Pergunte por voz** grava uma pergunta com o reconhecedor de fala escolhido em **Digitação** > **Ditado**, a envia e lê a resposta. **Parar de ouvir** encerra a gravação. Consulte [](#typing).
- **Digite uma pergunta** abre um campo de edição. Digite a pergunta e escolha **Perguntar**.

Cada resposta fica na janela, de modo que você pode fazer perguntas de acompanhamento sobre a mesma imagem ou tela.

Para perguntar sem abrir antes uma descrição, execute **Perguntar sobre a imagem** ou **Perguntar sobre a tela**:

1. Mova o foco para uma imagem, no caso de **Perguntar sobre a imagem**.
2. Execute o comando. O SandFly tira uma captura de tela da imagem ou da tela e começa a gravar.
3. Diga a pergunta. A gravação termina após uma pausa na fala ou quando você executa o comando de novo.

O SandFly envia a pergunta e lê a resposta. Quando a gravação não pode começar, um campo de edição se abre: digite a pergunta e escolha **Perguntar**. Enquanto você não concordar em enviar capturas de tela ao serviço de IA, estes comandos executam **Descrever imagem** ou **Descrever a tela**, que mostram a caixa de diálogo desse consentimento.

### Comandos para descrições {#descriptions-commands}

Estes comandos estão na categoria **Descrições de imagens e da tela** em **Comandos**, onde você pode atribuí-los a gestos e teclas e adicioná-los ao menu do SandFly. Consulte [](#commands).

- **Tirar foto e descrever**: tira uma foto com a câmera traseira e a descreve. Consulte [](#descriptions-take-picture).
- **Descrever imagem**, **Falar a descrição da imagem** e **Perguntar sobre a imagem**: descrevem a imagem em foco em uma janela, a descrevem em voz alta ou respondem a uma pergunta falada sobre ela.
- **Descrever a tela**, **Falar a descrição da tela** e **Perguntar sobre a tela**: o mesmo para a tela inteira.
- **Ler texto na imagem** e **Ler texto na tela**: leem o texto do item em foco ou da tela inteira. Consulte [](#descriptions-read-text).
- **Ler legendas** e **Ler legendas no item em foco**: ativam ou desativam a leitura de legendas. Consulte [](#descriptions-subtitles).
- **Compartilhar imagem do item em foco** e **Compartilhar captura de tela**: tiram uma captura de tela do item em foco ou da tela inteira e abrem com ela a planilha de compartilhamento do Android, para enviá-la a outro app. Requer Android 11 ou posterior. As janelas seguras aparecem pretas na captura de tela.
- **Salvar captura de tela do item em foco**: salva uma captura de tela do item em foco como uma imagem PNG em Pictures/Screenshots, onde a galeria a mostra com as outras capturas de tela. O SandFly diz "Captura de tela salva" ou "Falha na captura de tela". Requer Android 11 ou posterior. No Android 14 e posterior, o SandFly diz "Este app bloqueia capturas de tela" em vez de salvar a imagem de uma janela segura; antes do Android 14, as janelas seguras aparecem pretas na imagem.
- **Informar uma resposta da IA**: abre um relatório de problema com o último texto que um modelo de IA deu, como uma descrição ou uma resposta. Consulte [](#help).

Com o SandFly Pro, a categoria também tem os comandos do SandFly Pro: os comandos de reconhecimento de tela, **Explorar tela**, **Explorar imagem**, **Digitar tarefa do agente de IA**, **Criar um script com o SandFly Pro** e os comandos de controle remoto. **Iniciar ou parar tarefa do agente de IA** está na categoria **SandFly**. Consulte [](#pro).

A categoria **Reconhecimento ao vivo** tem um comando para cada modo do Reconhecimento ao vivo, como **Reconhecimento ao vivo: Cenas**, e **Parar o Reconhecimento ao vivo**. Consulte [](#descriptions-live-recognition).

Para ver os gestos e atalhos de teclado padrão, consulte [](#appendix-gestures) e [](#appendix-keyboard-shortcuts).

#### Controle de leitura Ações de IA {#descriptions-ai-actions}

O controle de leitura **Ações de IA** executa **Descrever a tela**, **Falar a descrição da tela**, **Perguntar sobre a tela**, **Descrever imagem**, **Falar a descrição da imagem**, **Perguntar sobre a imagem**, **Ler texto na imagem**, **Ler texto na tela**, **Compartilhar imagem do item em foco** e **Compartilhar captura de tela** e, com o SandFly Pro, **Explorar tela**, **Explorar imagem**, **Iniciar ou parar tarefa do agente de IA** e **Digitar tarefa do agente de IA**. Ele precisa do Android 11 ou posterior.

1. Escolha o controle de leitura **Ações de IA**.
2. Deslize para cima ou para baixo para escolher uma ação.
3. Toque duas vezes para executá-la.

O toque duplo executa a ação que o controle de leitura anunciou até o foco se mover. **Ações de IA incluídas**, em **Controles de leitura**, escolhe quais ações o controle de leitura oferece; todas são incluídas por padrão. As ações que não estão disponíveis ficam de fora. Para os controles de leitura, consulte [](#commands).

### Tirar uma foto e descrevê-la {#descriptions-take-picture}

**Tirar foto e descrever** abre uma tela que tira uma foto com a câmera traseira e a descreve como **Descrever imagem** faz, com a mesma janela para perguntas. Está disponível apenas em dispositivos com câmera.

1. Execute **Tirar foto e descrever**. O SandFly diz "Mantenha o telefone firme" e tira a foto.
2. Leia a descrição e, se precisar, faça perguntas sobre a foto.
3. Para tirar outra, escolha **Tirar outra foto**.

O SandFly pede a permissão de câmera na primeira vez.

#### Orientação de enquadramento {#descriptions-take-picture-framing}

Com **Orientação de enquadramento** ativada, em **Descrições de imagens e da tela** > **Tirar foto e descrever**, o SandFly encontra o texto na visão da câmera antes de tirar a foto e diz como mover o telefone:

1. Execute **Tirar foto e descrever**. O SandFly diz "Aponte a câmera para o texto".
2. Siga as instruções: "Mova para a esquerda", "Mova para a direita", "Mova para cima", "Mova para baixo", "Aproxime", "Afaste" ou "Fique parado". Cima e baixo são em direção ao topo e à parte de baixo da tela. Uma instrução é falada quando muda, no máximo a cada 1,5 segundo.
3. Quando o texto está enquadrado e o telefone está parado há cerca de um segundo, o SandFly toca um som e tira a foto.

**Tirar foto** tira a foto a qualquer momento. Quando nenhum texto é encontrado em 5 segundos, o SandFly diz "Nenhum texto encontrado" uma vez; a foto passa a ser tirada somente com **Tirar foto**, ou quando um texto é encontrado e enquadrado.

A caixa de seleção **Orientação de enquadramento**, abaixo do botão na tela Tirar foto e descrever, ativa ou desativa o ajuste. Quando ela muda antes de a foto ser tirada, a câmera recomeça com ou sem orientação, e o SandFly diz "Aponte a câmera para o texto" ou "Mantenha o telefone firme".

A orientação usa o texto que o reconhecimento de texto encontra no telefone, em alguns quadros por segundo; nada é enviado até a foto ser descrita. Ela não consegue ver as bordas de uma página nem um texto totalmente fora da visão. Quando o reconhecimento de texto não está disponível, o SandFly diz "Mantenha o telefone firme" e tira a foto como sem orientação.

**Ligar a lanterna quando estiver escuro** funciona com **Orientação de enquadramento** ativada: quando o sensor de luz indica menos de 10 lux, o SandFly liga a lanterna. A lanterna se apaga quando a foto é tirada ou a tela é fechada.

### Serviços de IA {#descriptions-ai-services}

**Serviços de IA**, nos ajustes principais do SandFly, escolhe o que descreve imagens e telas e responde a perguntas sobre elas. O mesmo serviço é usado pelo Reconhecimento ao vivo, pela tradução com **O mesmo de Serviços de IA** e por outros recursos que usam IA. As descrições e a tradução podem usar cada uma outro serviço; consulte [](#descriptions-service-per-use).

A tela tem estes itens:

- **Serviço de IA**: o serviço em uso. Lista somente os serviços configurados e **Nenhum**.
- Um item de ajustes para cada serviço: **Configurações do SandFly Pro**, **Configurações do Gemini**, **Configurações do Claude**, **Configurações do OpenAI (ChatGPT)**, **Configurações do Mistral**, **Configurações do Groq**, **Configurações do OpenRouter**, **Configurações do Ollama Cloud**, **Configurações do Qwen**, **Configurações do Zhipu GLM**, **Configurações do Baichuan**, **Configurações do DeepSeek**, **Configurações do Kimi**, **Configurações do Hunyuan**, **Configurações do SiliconFlow** e **Configurações do Outro serviço**. O item do serviço em uso diz **Em uso**; o item de um serviço que não está configurado diz **Não configurado**. **Configurações do SandFly Pro** existe nas versões com o SandFly Pro e abre a tela do SandFly Pro. Consulte [](#pro).
- **Idioma das respostas da IA**: o idioma das descrições, das respostas a perguntas, dos resultados do Reconhecimento ao vivo, das respostas a comandos de voz e das mensagens do agente do SandFly Pro. **Idioma do dispositivo** (o padrão); **Idioma da pergunta ou do texto**, o idioma da pergunta ou, para uma descrição sem pergunta, do texto da tela ou da imagem, e o idioma do dispositivo quando não há texto; ou um idioma da lista. Um modelo no dispositivo que não aceita o idioma responde em inglês, traduzido no telefone. A tradução usa o próprio idioma de destino; consulte [](#translation).
- **IA no dispositivo**: consulte [](#descriptions-on-device).
- **Manter modelos de reconhecimento carregados** e **Servidor de download de modelos**: consulte [](#descriptions-model-settings).

#### Configurar um serviço {#descriptions-set-up-service}

1. Vá para **Serviços de IA** e abra os ajustes de um serviço, como **Configurações do Claude**.
2. Para **Outro serviço**, escolha **Endereço** e digite o endereço de um serviço com uma API de bate-papo compatível com a OpenAI e entrada de imagem. O endereço deve começar com `https://`.
3. Escolha o item da chave de API, como **Chave de API do Claude**. Escolha **Obter uma chave** para abrir o site do serviço e criar uma chave, quando o serviço oferece uma. Cada item de chave de API aceita várias chaves, uma por caixa. **Colar chaves** adiciona as chaves da área de transferência, uma por linha, cada uma na própria caixa. Quando uma chave atinge o limite de uso dela, o SandFly usa a próxima chave; uma chave cujo limite diário foi atingido volta a ser usada depois da meia-noite no horário do Pacífico. Os limites valem para cada projeto de um serviço, então chaves do mesmo projeto compartilham um limite. Os termos de alguns serviços não permitem usar mais chaves ou contas para contornar os limites deles. Escolha **Salvar**.
4. Escolha o item do modelo, como **Modelo Claude**. O SandFly obtém a lista de modelos para a sua chave. Escolha um modelo ou escolha **Insira um nome de modelo** e digite-o. Quando a lista não pode ser obtida, o SandFly mostra o motivo e abre um campo para o nome do modelo.

O campo **Buscar modelos** acima da lista, aqui e em **Configurações do Gemini**, mostra somente os modelos cujo nome ou ID contém todas as palavras que você digita, e o SandFly diz quantos foram encontrados. **Automático**, **Nenhum** e **Insira um nome de modelo** aparecem somente enquanto o campo está vazio.

A lista mostra somente modelos que respondem a solicitações de bate-papo e, quando o serviço informa quais modelos aceitam imagens, somente os que aceitam. Modelos para fala, transcrição, geração de imagens, embeddings e moderação não aparecem. O modelo em uso sempre aparece. Para usar um modelo que não está na lista, escolha **Insira um nome de modelo**.

Um serviço está configurado quando tem um endereço, uma chave de API e um modelo. Se nenhum outro serviço está em uso, o SandFly usa um serviço assim que ele é configurado. Para remover uma chave, limpe a caixa dela e escolha **Salvar**. Quando o serviço em uso perde a chave ou o modelo, o SandFly usa o próximo serviço configurado, ou **Nenhum**.

As chaves de API ficam no telefone: os ajustes exportados não as incluem. Consulte [](#profiles).

#### Escolher o serviço de IA {#descriptions-choose-service}

1. Vá para **Serviços de IA** > **Serviço de IA**.
2. Escolha um serviço, ou **Nenhum** para desativar as descrições por IA.

Quando nenhum serviço está configurado, o SandFly diz "Nenhum serviço de IA está configurado. Configure um nas configurações abaixo."

O controle de leitura **Serviço de IA**, desativado por padrão, altera o mesmo ajuste. Deslize para cima ou para baixo para alternar entre os serviços configurados; o SandFly diz o nome do serviço. **Nenhum** e o SandFly Pro sem licença não entram nele. Com menos de dois serviços configurados, o SandFly diz "Apenas um serviço de IA configurado" ou "Nenhum serviço de IA configurado" e o ajuste não muda. Adicione-o em **Controles de leitura**; consulte [](#commands). Os comandos **Serviço de IA: próximo valor** e **Serviço de IA: valor anterior**, em **Valores de configurações**, fazem o mesmo sem selecionar o controle de leitura.

#### Serviço de IA para descrições e tradução {#descriptions-service-per-use}

As descrições e a tradução podem usar cada uma um serviço diferente do que está em **Serviços de IA** > **Serviço de IA**, como o Gemini para descrições e o DeepSeek para tradução:

1. Vá para **Descrições de imagens e da tela** > **Serviço de IA para descrições**. Para a tradução, escolha o serviço em **Tradução** > **Serviço de tradução**; consulte [](#translation-service).
2. Escolha **O mesmo de Serviços de IA** (o padrão) ou um serviço que esteja configurado.
3. Para um serviço, escolha o modelo dele: **Modelo nas configurações de** **_serviço_**, um modelo da lista do serviço ou **Insira um nome de modelo**. O SandFly Pro não tem escolha de modelo.

Quando o serviço escolhido não está mais configurado, o ajuste mostra "não configurado", e o serviço de **Serviços de IA** é usado. Enquanto **Usar IA no dispositivo** está ativado, o modelo no dispositivo é usado para as descrições e para a tradução com **O mesmo de Serviços de IA**. Outros recursos, como os comandos de voz com IA, usam o serviço de **Serviços de IA**. O controle de leitura **Serviço de IA** altera somente o serviço de **Serviços de IA**.

#### Configurações do Gemini {#descriptions-gemini}

**Configurações do Gemini** tem três itens:

- **Chave de API do Gemini**: a chave do Google AI Studio. **Obter uma chave** abre a página que cria uma.
- **Modelo Gemini**: **Automático** (o padrão) usa o Gemini Flash e o **Modelo reserva do Gemini** quando o Flash está ocupado. Você pode escolher outro modelo da lista que o Google fornece para a sua chave; o SandFly consulta o **Modelo reserva do Gemini** quando esse modelo está ocupado ou demora demais. A lista mostra somente modelos Gemini que descrevem imagens e o modelo em uso.
- **Modelo reserva do Gemini**: **Automático** (o padrão) usa o Gemini Flash-Lite quando o **Modelo Gemini** está ocupado, atinge um limite de uso ou demora demais. Escolha **Nenhum** para parar depois do **Modelo Gemini**, ou escolha outro modelo da lista que o Google fornece para a sua chave.

No nível gratuito da API do Gemini, o Google pode guardar o que recebe e usar isso para melhorar os produtos dele.

#### O que é enviado {#descriptions-privacy}

As imagens, as capturas de tela e as perguntas que você envia vão para o serviço em uso. Antes de a primeira imagem ir para um serviço, o SandFly mostra uma caixa de diálogo com o endereço do serviço, como api.anthropic.com; os termos e a política de privacidade do próprio serviço se aplicam. Com **Usar IA no dispositivo** ativado, nada é enviado.

### IA no dispositivo {#descriptions-on-device}

A IA no dispositivo descreve imagens e telas com um modelo de visão no telefone, sem chave de API e sem nada enviado pela rede depois do download. É mais lenta do que um serviço de IA e usa mais bateria. Ela precisa de um telefone com processador ARM de 64 bits e memória suficiente para o modelo, e não está disponível em relógios.

Enquanto **Usar IA no dispositivo** está ativado, **Descrever imagem**, **Descrever a tela**, as perguntas, o Reconhecimento ao vivo e a tradução com **O mesmo de Serviços de IA** usam o modelo do telefone em vez do serviço de IA. **Descrições detalhadas de imagens** também precisa estar ativado. A tradução pode usar outro modelo baixado, também enquanto **Usar IA no dispositivo** está desativado; consulte [](#translation-on-device-model).

#### Baixar um modelo {#descriptions-on-device-download}

1. Vá para **Serviços de IA** > **IA no dispositivo**.
2. Escolha **Modelo** e depois um modelo. A lista mostra o tamanho de cada modelo, a memória de que ele precisa e uma breve observação, e marca com **baixado** ou **experimental** os modelos que se enquadram. Ela lista somente os modelos para os quais o telefone tem memória suficiente e os que já foram baixados.
3. Escolha **Baixar modelo**, que mostra o tamanho do download. Em dados móveis, o SandFly pergunta antes.
4. Quando o download terminar, ative **Usar IA no dispositivo**.

**Gemma 4 E2B** é o modelo recomendado e o padrão em telefones com memória suficiente para ele. Em outros telefones, o padrão é o maior modelo que cabe. Os modelos experimentais podem não funcionar bem.

Os modelos que só traduzem, como **Hy-MT3 1.8B**, não estão nesta lista. Escolha-os em **Tradução** > **Serviço de tradução**. Consulte [](#translation-on-device-model).

**LFM3-VL 2B** substitui **LFM2.5-VL 1.6B** e **LFM2.5-VL 3B**, que não estão mais na lista. Quando um deles é o modelo escolhido, **Modelo** mostra **LFM3-VL 2B**, e o modelo LFM2.5-VL baixado descreve imagens até **LFM3-VL 2B** ser baixado. O SandFly então exclui o modelo LFM2.5-VL. **LFM3-VL 2B** precisa de cerca de 6 GB de memória. Em um telefone com menos, um **LFM2.5-VL 1.6B** baixado continua em uso até você excluí-lo em **Gerenciar modelos**; sem ele, o padrão é o maior modelo que cabe, como **Qwen2-VL 2B** em um telefone com 4 GB e **LLaVA-OneVision 0.5B** em um telefone com 3 GB.

**LFM2.5-VL 450M** (0,4 GB) continua na lista como um modelo menor ao lado de **LFM3-VL 2B**. Baixar **LFM3-VL 2B** não o exclui.

Alguns modelos aceitam apenas alguns idiomas. Por exemplo, os modelos **SmolVLM2** aceitam apenas inglês, e **LFM3-VL 2B** não aceita holandês. Quando o idioma do telefone não é aceito pelo modelo e o idioma foi baixado em **Tradução** > **Idiomas no dispositivo**, o SandFly traduz as perguntas para o inglês no telefone e as respostas de volta para o idioma do telefone, em **Descrever imagem**, **Descrever a tela**, perguntas e Reconhecimento ao vivo. Sem o idioma baixado, as perguntas e as respostas vão para o modelo sem tradução. Consulte [](#translation-on-device).

Enquanto o modelo é baixado, o item mostra o andamento e o tempo restante, e o SandFly anuncia cada quarto do download e "Modelo baixado" no fim. Uma notificação mostra o progresso. Toque no item para parar; o download continua de onde parou quando você o inicia de novo. O SandFly verifica o arquivo baixado e o exclui se ele não corresponder ao modelo.

Para usar um arquivo que você mesmo baixou, escolha **Usar um arquivo de modelo do armazenamento** e selecione um arquivo `.litertlm` do Gemma 4. O SandFly diz "Modelo instalado" ou que o arquivo não é um modelo aceito.

#### Ajustes da IA no dispositivo {#descriptions-on-device-settings}

- **Usar IA no dispositivo** (desativado por padrão): descreve com o modelo do telefone. Disponível depois que um modelo é baixado.
- **Modelo**: o modelo a usar.
- **Baixar modelo**: baixa o modelo escolhido. Aparece até ele ser baixado.
- **Gerenciar modelos**: lista os modelos baixados e os downloads não concluídos, com o armazenamento que usam. Escolha um e **Excluir** para liberar o armazenamento dele.
- **Usar um arquivo de modelo do armazenamento**: instala um arquivo de modelo do armazenamento.
- **Tempo limite para respostas**: quanto tempo o SandFly espera por uma resposta, de 1 a 10 minutos. O padrão é 3 minutos. **Descrever a tela** demora mais do que **Descrever imagem**.
- **Descrições de tela mais curtas** (desativado por padrão): **Descrever a tela** pede menos detalhes, de modo que a resposta chega mais cedo.
- **Processador**: **CPU**, **GPU** ou **NPU**. Aparece somente em telefones em que o modelo pode ser executado na GPU ou na NPU. Com **NPU**, o SandFly usa o modelo criado para essa NPU, e **Modelo** não pode ser alterado.

Enquanto o modelo carrega e trabalha, o SandFly toca um som que se repete. Você pode desativar esses sons em **Som e vibração** > **Sons e vibrações individuais**. Consulte [](#sound).

#### Memória {#descriptions-on-device-memory}

O modelo é carregado na primeira solicitação e é executado em um processo próprio. Antes de carregar um modelo, o SandFly verifica se o telefone tem memória livre suficiente e, se não tiver, diz "Não há memória livre suficiente" com o nome do modelo. Se o Android interrompe o modelo por falta de memória, o SandFly avisa. Nos dois casos, feche alguns apps ou escolha um modelo menor.

**Ignorar os limites de memória da IA no dispositivo**, em **Configurações do desenvolvedor**, lista todos os modelos, permite escolher qualquer um que tenha sido baixado e o carrega sem verificar a memória livre.

### Ajustes de modelos {#descriptions-model-settings}

Estes dois ajustes estão em **Serviços de IA** e em **Digitação** > **Ditado**, e valem para os modelos de IA no dispositivo e para os modelos de reconhecimento de fala do ditado:

- **Manter modelos de reconhecimento carregados**: quanto tempo os modelos ficam na memória depois do uso: **Descarregar após o uso** (o padrão), **5 minutos**, **15 minutos**, **30 minutos** ou **Até o SandFly parar**. O modelo de IA no dispositivo sempre fica carregado por pelo menos 2 minutos depois de uma solicitação. Com **Até o SandFly parar**, o modelo de IA no dispositivo é carregado quando o SandFly inicia.
- **Servidor de download de modelos**: **Hugging Face** (o padrão) ou **hf-mirror.com**, para lugares onde o Hugging Face não pode ser acessado.

### Reconhecimento ao vivo {#descriptions-live-recognition}

A tela **Reconhecimento ao vivo** descreve o que a câmera traseira vê. Abra-a em **Descrições de imagens e da tela** > **Reconhecimento ao vivo**, ou com o controle de leitura ou os comandos **Reconhecimento ao vivo**. Ela não está disponível em dispositivos sem câmera, em relógios nem em TVs.

Cada modo é ativado e desativado por conta própria, com uma caixa de seleção na tela:

- **Cenas**: descreve o que a câmera vê.
- **Texto**: lê o texto na visão da câmera. O texto é reconhecido no telefone.
- **Apontar e ler**: lê o texto na ponta do seu dedo na visão da câmera. Escolha **Ler acima da ponta do dedo** (o padrão) ou **Ler abaixo da ponta do dedo**.
- **Detecção de pessoas**: descreve as pessoas na visão da câmera.
- **Detecção de portas**: descreve as portas na visão da câmera.
- **Perguntar**: responde a uma pergunta ou a um pedido sobre cada nova visão da câmera, como "A luz está acesa?" ou "Avise quando você vir uma placa de ponto de ônibus". Consulte [](#descriptions-live-recognition-ask).
- **Detecção de cores**: diz os nomes das cores no centro da visão da câmera, como "Azul-escuro", "Cinza-claro" ou "Vermelho e branco", ou diz "cores mistas" quando nenhuma cor cobre uma parte suficiente dela. Uma cor é falada quando muda e se mantém por cerca de meio segundo. Claro e escuro dependem da luz e da exposição automática da câmera. As cores são reconhecidas no telefone.
- **Nível de luz**: lê o nível de luz do sensor de luz: **Escuro**, **Luz fraca**, **Luz normal**, **Luz forte** ou **Luz muito forte**. Não usa a câmera.
- **Tom do nível de luz**: toca um tom contínuo cuja altura aumenta com o brilho da visão da câmera traseira, de 200 Hz no escuro a 1600 Hz sob o sol. O tom toca no volume dos sons do SandFly e para quando o modo é desativado ou a tela é fechada.

A linha de status diz **Câmera ativada** ou **Câmera desativada**. O SandFly pede a permissão de câmera na primeira vez que um modo precisa dela.

Em dispositivos com flash de câmera, duas caixas de seleção vêm depois dos modos. Consulte [](#descriptions-live-recognition-torch).

As descrições podem estar erradas. Não confie nelas para se locomover com segurança. Pessoas e portas são descritas somente a partir da imagem, sem distâncias.

#### Usar o Reconhecimento ao vivo {#descriptions-live-recognition-use}

1. Escolha o controle de leitura **Reconhecimento ao vivo**. Ele precisa do Android 11 ou posterior.
2. Deslize para cima ou para baixo para escolher um modo. O SandFly diz o modo e se ele está ativado.
3. Toque duas vezes para ativar ou desativar o modo. A tela Reconhecimento ao vivo se abre se não estiver aberta.

Enquanto a tela está aberta:

- Toque com dois dedos: interrompe a fala e lê o próximo resultado.
- Esfregue com dois dedos: desativa todos os modos e fecha a tela.

Os resultados são lidos com a voz do SandFly, também enquanto outro áudio toca. O microfone é usado somente por **Ditar pergunta**. Sair da tela, bloquear o telefone, pausar o SandFly ou desativar todos os modos desativa a câmera.

#### Lanterna {#descriptions-live-recognition-torch}

A tela Reconhecimento ao vivo tem duas caixas de seleção para a lanterna da câmera traseira. Elas existem somente em dispositivos com flash de câmera.

- **Lanterna**: liga ou desliga a lanterna enquanto a câmera está ativada. Não pode ser marcada com a câmera desativada. A lanterna fica como foi definida até a câmera se desativar, ou até **Nível de luz** ou **Tom do nível de luz** ser ativado.
- **Ligar a lanterna quando estiver escuro** (desativado por padrão): enquanto a câmera está ativada, o SandFly liga a lanterna quando o sensor de luz indica menos de 10 lux e a desliga quando a leitura chega a 50 lux. O SandFly diz "Lanterna, ativada" ou "Lanterna, desativada" quando faz isso. Escolher **Lanterna** manualmente interrompe esse comportamento até a câmera se desativar. A lanterna não liga por conta própria enquanto **Nível de luz** ou **Tom do nível de luz** está ativado, porque a luz da lanterna muda o que eles medem, e ativar um deles desliga a lanterna.

A lanterna se desliga junto com a câmera: quando a tela é fechada, o telefone é bloqueado, o SandFly é pausado ou parado, ou todos os modos que usam a câmera são desativados.

#### Perguntar {#descriptions-live-recognition-ask}

Enquanto **Perguntar** está ativado, a tela Reconhecimento ao vivo mostra um campo **Pergunta** abaixo dele, com dois botões:

- **Definir pergunta**: transforma o texto do campo na pergunta. **Concluída** no teclado faz o mesmo.
- **Ditar pergunta**: grava a pergunta com o ditado do SandFly, que termina após uma pausa na fala, e a define. **Parar ditado** interrompe a gravação. O SandFly pede a permissão de microfone na primeira vez.

A pergunta é enviada com cada imagem da câmera, na mesma frequência de **Cenas**, e a resposta é lida. A mesma resposta não é lida de novo por 30 segundos, e nada é lido quando a visão não responde à pergunta. Os resultados não são lidos enquanto a pergunta é gravada. Uma nova pergunta vale na hora e permanece definida até ser alterada, também depois de a tela ser fechada. Limpar o campo e escolher **Definir pergunta** remove a pergunta.

Quando **Perguntar** é ativado, o SandFly diz a pergunta, ou **Nenhuma pergunta definida**. Sem uma pergunta, **Perguntar** não envia nada.

#### O que descreve a visão da câmera {#descriptions-live-recognition-ai}

**Cenas**, **Apontar e ler**, **Detecção de pessoas**, **Detecção de portas** e **Perguntar** usam o mesmo que **Descrever imagem**:

- Com **Usar IA no dispositivo** ativado, o modelo do telefone. Nada sai do telefone.
- Caso contrário, o serviço de IA em uso, como o SandFly Pro ou o Claude, que recebe uma imagem da câmera a cada poucos segundos.
- Com o Gemini como serviço de IA, a API Gemini Live, que recebe uma imagem da câmera a cada poucos segundos. O SandFly lê o texto da resposta.

Antes de a primeira imagem da câmera ir para um serviço, o SandFly mostra a caixa de diálogo **Enviar imagens da câmera ao Gemini?** ou, para outros serviços, **Enviar imagens da câmera para** e o endereço do serviço, como api.anthropic.com. Escolha **Enviar imagens**. Uma chave de API rejeitada, um limite de uso esgotado ou falhas repetidas desativam os modos que usam IA, e o SandFly avisa.

### Mensagens de erro {#descriptions-errors}

Quando uma descrição ou resposta falha, o SandFly diz o que falhou, por exemplo:

- O serviço não aceitou a chave de API. Verifique a chave em **Serviços de IA**.
- O limite de uso do serviço ou da chave de API foi atingido.
- O serviço está ocupado ou demorou demais para responder.
- Não há conexão com a Internet.
- "Nenhum serviço de IA está em uso. Configure um ou escolha um nas configurações de Serviços de IA."

Para outros erros, o SandFly diz o código do erro e a primeira frase da mensagem do serviço, em inglês.
