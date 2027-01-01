## Fala {#speech}

A tela **Fala** nas configurações do SandFly define o mecanismo de fala, a voz, a velocidade, o tom e o volume, os perfis de voz, os idiomas, a pronúncia e o que interrompe a fala. Ela tem os grupos **Voz**, **Idiomas**, **Pronúncia**, **Interromper a fala** e **Outros apps**.

Onde a fala toca, o volume em que ela toca, a redução do volume de outros áudios e o **Áudio de baixa latência** ficam na tela **Saída de áudio**. Veja [](#sound). O que o SandFly diz sobre cada item, como as dicas de uso, a pontuação e os emojis, fica na tela **Verbosidade**. Veja [](#verbosity).

### Escolher um mecanismo de fala {#speech-engine}

O SandFly tem o próprio ajuste de mecanismo de fala, separado do mecanismo padrão do Android.

1. Vá para **Fala** > **Mecanismo de conversão de texto em fala**.
2. Escolha um mecanismo instalado ou **Padrão do sistema** para usar o mecanismo definido no Android.

**Idioma** e **Voz**, abaixo de **Mecanismo de conversão de texto em fala**, definem o idioma e a voz do **Padrão do SandFly**:

- **Idioma**: **Padrão** ou um dos idiomas do mecanismo.
- **Voz**: **Padrão** ou uma das vozes do mecanismo no idioma escolhido. Escolher uma voz enquanto **Idioma** está em **Padrão** também define **Idioma** como o idioma da voz.

As duas listas mostram "Carregando" enquanto o SandFly inicia o mecanismo para listar os idiomas e as vozes dele. Escolher outro mecanismo define as duas como **Padrão**. Com as duas em **Padrão**, o SandFly fala no idioma definido para o mecanismo no Android ou, se não houver, no idioma do sistema. Textos em outros idiomas continuam mudando de idioma, e os idiomas que têm uma voz em **Vozes por idioma** usam essa voz. Veja [](#speech-voices-by-language).

**Fala** > **Configurações de conversão de texto em fala do sistema** abre as configurações de conversão de texto em fala do Android, onde você pode instalar vozes e definir o mecanismo padrão do sistema. Esse item não aparece em TVs.

O controle de leitura **Motor de fala** alterna entre os mecanismos instalados quando você desliza para cima ou para baixo. Ele muda o mecanismo do **Padrão do SandFly** e define **Idioma** e **Voz** como **Padrão**, por isso não está disponível enquanto um perfil de voz está em uso. Ele não faz parte dos controles de leitura por padrão. Para adicioná-lo, vá para **Controles de leitura**. Veja [](#commands).

Alguns mecanismos tocam o próprio áudio, como os que repassam o texto a outros mecanismos. O SandFly os detecta e toca a fala deles do modo usual, em vez de usar o **Áudio de baixa latência**. O Auto TTS, o Smart TTS e o Easy Voice sempre falam do modo usual.

### Alterar a velocidade, o tom e o volume da fala {#speech-rate}

Os controles deslizantes do grupo **Voz** definem a fala do **Padrão do SandFly**. Eles só ficam disponíveis enquanto o SandFly está ativado.

- **Velocidade da fala**: de 10% a 600%. O padrão é 100%.
- **Tom de fala**: de 20% a 200%. O padrão é 100%.
- **Volume da fala**: de 1 a 100. O padrão é 100.

**Passo da velocidade da fala**, abaixo de **Velocidade da fala**, define quanto a velocidade muda de cada vez com os controles deslizantes **Velocidade da fala** desta tela e dos perfis de voz, com o controle de leitura **Velocidade da fala** e com os comandos de velocidade da fala. **10% da velocidade**, o padrão, muda a velocidade em uso em um décimo dela. **1%**, **2%**, **5%**, **10%** e **20%** vão para o próximo múltiplo desse passo, como de 133% para 135% com **5%**.

**Aumento da velocidade da fala**, abaixo de **Passo da velocidade da fala**, faz a fala ficar de 1,25 a 6 vezes mais rápida que a velocidade da fala, com o mesmo tom. O padrão é **Desativado**. Com **Saída de áudio** > **Áudio de baixa latência** ativado, o SandFly acelera o áudio do mecanismo ao tocá-lo, a no máximo 6 vezes a velocidade do mecanismo. A fala que toca do modo usual, como durante uma chamada, enquanto o microfone está em uso ou com **Áudio de baixa latência** desativado, é enviada ao mecanismo na velocidade da fala vezes o aumento, até a velocidade máxima do mecanismo: 400% para o mecanismo de fala do Google e 600% para os outros mecanismos.

No Android 11 e posterior, quando o mecanismo do **Padrão do SandFly** é o mecanismo de fala do Google, **Manter o modelo de voz mais recente do Google** pede ao Google que sintetize a até o dobro da velocidade normal e com o tom normal. O SandFly aplica a velocidade e o tom selecionados durante a reprodução. O interruptor vem desativado por padrão, então o Google recebe diretamente a velocidade e o tom selecionados. Com o interruptor ativado, o SandFly toca a fala do Google mesmo quando o **Áudio de baixa latência** está desativado.

**Redefinir configurações de fala**, abaixo de **Volume da fala**, define a velocidade, o tom e o volume da fala como 100%, desativa **Aumento da velocidade da fala** e define a voz em uso como **Padrão do SandFly**, após uma confirmação. Ele não altera os perfis de voz, as vozes por idioma nem o mecanismo, o idioma e a voz da fala.

Enquanto um perfil de voz está em uso, o item **Perfis de voz** mostra "Em uso:" e o nome do perfil, e esses controles deslizantes não mudam o som dele. Nesse caso, alterar a velocidade ou o tom com comandos ou controles de leitura muda o perfil em uso. Veja [](#speech-voice-profiles).

Você também pode alterar a fala sem abrir as configurações:

- O controle de leitura **Velocidade da fala**, que faz parte dos controles de leitura por padrão: deslize para cima ou para baixo para alterar a velocidade.
- Os comandos **Aumentar velocidade da fala**, **Diminuir velocidade da fala**, **Aumentar o tom de voz** e **Diminuir o tom de voz**, para gestos, atalhos de teclado e menus.
- Os comandos **Aumentar o volume da fala**, **Diminuir volume da fala** e **Redefinir velocidade da fala e tom de voz**, no grupo de comandos **Fala**, que têm atalhos de teclado padrão. Veja [](#appendix-keyboard-shortcuts).

Para escolher se a fala toca no volume de acessibilidade, de mídia, do toque ou de chamada, veja [](#sound-speech-volume). Para alterar o volume da fala com as teclas de volume, veja [](#buttons-speech-volume).

### Fala antes do primeiro desbloqueio {#speech-before-first-unlock}

Depois que o dispositivo inicia, e até você desbloqueá-lo pela primeira vez, o Android executa apenas os mecanismos de fala que aceitam a inicialização direta, como o mecanismo que veio com o dispositivo. Se o **Mecanismo de conversão de texto em fala** não for um deles, o SandFly usa outro mecanismo instalado até o primeiro desbloqueio.

**Fala** > **Antes do primeiro desbloqueio** define a fala usada até o primeiro desbloqueio:

- **Mecanismo de conversão de texto em fala**: um dos mecanismos que podem rodar antes do primeiro desbloqueio.
- **Velocidade da fala**: de 10% a 600%.
- **Tom de fala**: de 20% a 200%.
- **Volume da fala**: de 1% a 100%.

Cada ajuste começa com **Igual a** e o nome do ajuste da tela **Fala**, como **Igual a Velocidade da fala**. Esse é o padrão e usa o ajuste da tela **Fala** ou do perfil de voz em uso. As outras opções valem por cima do perfil de voz em uso. Os efeitos de voz são os mesmos de depois do primeiro desbloqueio.

Quando você desbloqueia o dispositivo, o SandFly passa a usar o mecanismo, a velocidade, o tom e o volume usuais. Os comandos e controles de leitura de velocidade e tom da fala mudam os ajustes usuais, não estes.

### Repetir a última frase mais devagar {#speech-repeat-slower}

O comando **Repetir última frase falada mais devagar**, no grupo de comandos **Leitura**, diz de novo a última frase falada uma vez, mais devagar, com a mesma voz. A velocidade da fala não muda, então o próximo item é falado na velocidade usual.

**Fala** > **Repetir mais devagar em** define quanto mais devagar: 5%, 10%, 15%, 20%, 25%, 30%, 40% ou 50%. O padrão é 15%.

Para usar o comando, atribua-o a um gesto ou a um atalho de teclado, ou adicione-o a um menu. Veja [](#commands).

### Velocidade da fala ao soletrar {#speech-spelling-rate}

**Fala** > **Velocidade da fala ao soletrar**, no grupo **Voz**, define a velocidade de **Soletrar última frase falada** e de **Soletrar o campo de senha**, como porcentagem da velocidade da fala: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150% ou 200%. O padrão é 100%. A leitura por caractere não muda.

### Perfis de voz {#speech-voice-profiles}

Um perfil de voz é um conjunto de ajustes de fala para o qual você pode mudar de uma vez: um mecanismo de fala, idioma, voz, volume, velocidade, tom, efeitos de voz e **Enviar texto longo uma frase de cada vez**. Por exemplo, um perfil pode usar outro mecanismo para ler textos longos enquanto o **Padrão do SandFly** continua rápido.

O **Padrão do SandFly** está sempre na lista. Ele usa os ajustes da tela **Fala**. Enquanto um perfil está em uso, toda a fala usa o mecanismo e a voz do perfil, então o SandFly não muda de idioma nem de dialeto, exceto para os idiomas que têm uma voz própria em **Vozes por idioma**. Veja [](#speech-voices-by-language).

Os perfis de voz também são usados para emojis, números e idiomas: veja [](#speech-emoji), [](#speech-numbers) e [](#speech-voices-by-language).

#### Adicionar um perfil de voz {#speech-add-voice-profile}

1. Vá para **Fala** > **Perfis de voz**.
2. Escolha **Adicionar perfil de voz**.
3. Digite um nome ou deixe o campo vazio para usar o nome sugerido, como "Perfil de voz 1". Escolha **OK**.

O SandFly abre os ajustes do novo perfil. Um perfil novo começa com o volume, a velocidade, o tom, os efeitos de voz e o **Enviar texto longo uma frase de cada vez** do **Padrão do SandFly**, e com o idioma e a voz dele quando o perfil usa o mesmo mecanismo.

#### Ajustes de um perfil de voz {#speech-voice-profile-settings}

Para alterar um perfil, vá para **Fala** > **Perfis de voz** e escolha o perfil.

- **Nome**: renomeia o perfil.
- **Mecanismo de conversão de texto em fala**: o mecanismo do perfil. Um mecanismo que não está mais instalado aparece na lista com "não instalado".
- **Idioma** e **Voz**: como na tela **Fala**, para este perfil.
- **Volume da fala**, **Velocidade da fala**, **Aumento da velocidade da fala** e **Tom de fala**: como na tela **Fala**, para este perfil.
- **Reproduzir amostra**: fala uma frase de exemplo com o mecanismo, a voz, o volume, a velocidade, o tom e os efeitos de voz definidos aqui, no idioma do perfil quando o SandFly tem a frase nesse idioma. "Amostra não reproduzida" significa que o mecanismo não iniciou ou retornou um erro.
- **Efeitos de voz**: os efeitos de voz deste perfil. Veja [](#voice-effects). Não existe em relógios.
- **Enviar texto longo uma frase de cada vez**: como na tela **Fala**, para este perfil. Veja [](#speech-pronunciation).
- **Manter o modelo de voz mais recente do Google**: como na tela **Fala**, para este perfil. Aparece quando o mecanismo do perfil é o mecanismo de fala do Google, no Android 11 e posterior. Desativado por padrão.
- **Manter o motor iniciado**: mantém o mecanismo deste perfil em execução enquanto outro mecanismo está em uso e a tela está ligada, para que a troca para o perfil não espere o mecanismo iniciar. Cada mecanismo mantido iniciado roda como um processo próprio. Desativado por padrão.
- **Mover para cima** e **Mover para baixo**: somente em relógios. Em telefones, você move os perfis na lista.
- **Excluir perfil de voz**: exclui o perfil depois que você confirma.

#### Trocar de perfil de voz {#speech-switch-voice-profile}

- **Fala** > **Perfis de voz** > **Perfil de voz em uso**: escolha **Padrão do SandFly** ou um perfil.
- O controle de leitura **Perfil de voz**: deslize para cima ou para baixo para percorrer o **Padrão do SandFly** e os perfis, na ordem da tela **Perfis de voz**. Ele não faz parte dos controles de leitura por padrão. Para adicioná-lo, vá para **Controles de leitura**.
- Os comandos **Escolher perfil de voz**, **Próximo perfil de voz** e **Perfil de voz anterior**, no grupo de comandos **Fala**.
- Depois que você tem um perfil, o grupo de comandos **Perfis de voz** tem um comando **Usar perfil de voz** para o **Padrão do SandFly** e para cada perfil, para gestos, atalhos de teclado e menus.

Você também pode adicionar um item **Perfil de voz** ao menu do SandFly. Veja [](#commands).

#### Ordenar, renomear e excluir perfis de voz {#speech-manage-voice-profiles}

Na tela **Perfis de voz**:

- Para mover um perfil, toque e segure nele e arraste-o para cima ou para baixo, ou use as ações **Mover para cima** e **Mover para baixo** dele. O SandFly anuncia acima ou abaixo de qual perfil ele moveu.
- Para renomear ou excluir um perfil, use as ações **Renomear** e **Excluir** dele, ou toque e segure no perfil para abrir um menu com elas.

**Manter iniciado o motor do perfil de voz anterior**, na tela **Perfis de voz**, mantém em execução o mecanismo do perfil usado antes do atual enquanto a tela está ligada, para que a volta a ele não espere o mecanismo iniciar. Fica desativado por padrão.

### Voz e velocidade dos emojis {#speech-emoji}

Dois ajustes do grupo **Voz** mudam o som dos emojis:

- **Voz de emojis**: **Igual à fala**, o padrão, ou um perfil de voz com o qual falar os emojis.
- **Velocidade da fala de emojis**: a velocidade dos emojis como porcentagem da velocidade da fala, de 50% a 300%. O padrão é 100%.

Eles valem tanto quando o mecanismo de fala lê os emojis quanto quando o SandFly os substitui pelos nomes. Se os emojis são lidos, e como, é definido em **Verbosidade** > **Emoji**. Veja [](#verbosity-emoji).

### Voz dos números {#speech-numbers}

**Fala** > **Voz dos números** define um perfil de voz para os números escritos com dígitos ocidentais, como "2", "2:30", "1,000.5", "10-20" ou "2 PM", em um texto falado com outra voz, como um texto em bengali ou híndi com uma voz própria em **Vozes por idioma**. **Igual à fala**, o padrão, fala os números com a voz do texto ao redor.

Com um perfil de voz escolhido, cada número em um texto falado com outra voz é falado como uma fala separada, com a voz do perfil. Os números em um texto falado com a voz do perfil continuam no texto. Um número inclui a pontuação entre os dígitos (`:` `.` `,` `-` `/`), um `+` antes dele, um `%` depois dele e AM ou PM depois dele. Dígitos que fazem parte de uma palavra, como "mp3", não são números. Veja [](#speech-voices-by-language).

### Voz dos avisos de comandos e da edição de texto {#speech-command-feedback}

**Fala** > **Voz para avisos de comandos e edição de texto** define a voz que diz o que um comando ou uma edição de texto fez. Isso inclui as respostas dos comandos, como a hora e a data, o nível da bateria, o status e o título da janela, e o resultado de copiar, recortar e colar. Não inclui os comandos de voz, as perguntas e respostas da IA nem a fala das macros. A **Voz do SandFly**, o padrão, diz esses textos como sempre. Um perfil de voz os diz com a voz desse perfil. Veja [](#speech-voice-profiles).

Fala desativada ou silenciada, o filtro de fala e as reescritas de scripts, o dicionário de pronúncia e o histórico de fala valem como para qualquer fala, então **Repetir última frase falada** repete esses textos também. Um toque, um gesto ou uma tecla que interrompe a fala do SandFly interrompe também esta voz, e somente o que ela diz. Enquanto o perfil lê uma notificação, a voz do próprio SandFly diz o texto, para que a notificação não seja cortada. Os comandos que copiam, colam ou selecionam texto não interrompem uma notificação que um perfil de voz está lendo, como fazem os outros gestos e atalhos, para que a notificação continue.

**Ler avisos de comandos por cima da fala do SandFly** fica disponível enquanto um perfil de voz está escolhido. Desativado, o aviso espera na fila de fala do SandFly. Ativado, ele é dito na hora, por cima do que o SandFly está dizendo. Fica desativado por padrão.

**Enfileirar avisos de comandos** define o que acontece quando você dá um comando enquanto a resposta de um comando ainda está sendo dita, como a hora e a data, e depois o nível da bateria. Ativado, o padrão, a nova resposta espera a anterior. Desativado, ela substitui a anterior, e você ouve a resposta mais recente na hora. Só a resposta de um comando é substituída: a fala e as notificações ao redor continuam. Isso vale na voz do SandFly e em um perfil de voz, também com **Ler avisos de comandos por cima da fala do SandFly** ativado, em que a nova resposta interrompe a anterior no perfil e a fala do SandFly não é cortada. Isso inclui uma nova resposta dita na voz do SandFly, como enquanto o perfil lê uma notificação. As notificações têm um ajuste próprio, **Notificações** > **Quando outra notificação é lida**.

Se o mecanismo do perfil de voz não iniciar em 2 segundos, a voz do próprio SandFly diz o texto. Com **Ler avisos de comandos por cima da fala do SandFly** ativado, o texto é descartado.

### Voz dos popups {#speech-popups}

**Fala** > **Voz para popups** define a voz que diz os popups, as mensagens curtas que o Android e os apps mostram sobre a tela por alguns segundos, como "Pressione voltar novamente para sair". A **Voz do SandFly**, o padrão, os diz como sempre. Um perfil de voz os diz com a voz desse perfil. Veja [](#speech-voice-profiles).

Ela funciona como **Voz para avisos de comandos e edição de texto**: fala desativada ou silenciada, o filtro de fala, o dicionário e o histórico de fala valem, um toque ou um gesto que interrompe a fala do SandFly interrompe também esta voz, e as notificações lidas no mesmo perfil continuam.

**Ler popups por cima da fala do SandFly** fica disponível enquanto um perfil de voz está escolhido. Desativado, o popup espera na fila de fala do SandFly, depois do que o SandFly está dizendo e do que está na fila antes dele, e o que vem depois espera o popup terminar. Ativado, o popup ainda espera a vez dele na fila, mas a voz dele o diz por cima do que vem depois, que não espera por ele. Fica desativado por padrão.

**Enfileirar popups** define o que acontece quando chega um popup enquanto outro está sendo dito. Ativado, o padrão, o novo popup espera o anterior. Desativado, ele substitui o anterior. Com **Ler popups por cima da fala do SandFly** ativado, a voz para de dizer o antigo, também quando a voz do SandFly diz o novo popup. Só os popups são substituídos.

### Voz do teclado falado {#speech-keyboard-echo}

**Fala** > **Voz para o eco do teclado** define a voz que diz o que você digita e apaga com os teclados na tela, físico, braille e de escrita à mão e com uma linha braille. A **Voz do SandFly**, o padrão, diz isso como sempre. Um perfil de voz diz isso com a voz desse perfil. Veja [](#speech-voice-profiles). O que é dito enquanto você digita é definido em **Digitação** > **Teclado falado**. Veja [](#typing-keyboard-echo).

A tecla seguinte interrompe a voz. Enquanto o perfil lê uma notificação, a voz do próprio SandFly diz o texto.

### Efeitos de voz {#voice-effects}

**Fala** > **Efeitos de voz** define um equalizador de 11 bandas e efeitos de compressão para o **Padrão do SandFly**. **Efeitos de voz** na tela de um perfil de voz os define para esse perfil. Um perfil novo começa com os efeitos de voz do **Padrão do SandFly**, inclusive os efeitos separados de cada saída e de cada dispositivo Bluetooth. Os efeitos de voz não estão disponíveis em relógios.

A tela **Efeitos de voz** tem:

- **Usar efeitos de voz**: ativa ou desativa o equalizador e os efeitos sem alterá-los. Ativado por padrão.
- **Saída**: **Todas as saídas**, **Alto-falante do telefone**, **Fones de ouvido com fio**, **Bluetooth** e, depois, cada dispositivo Bluetooth pelo nome: os conectados agora e os que têm efeitos guardados. Os ajustes abaixo são os da saída ou do dispositivo escolhido. A saída e o dispositivo em que a fala toca agora aparecem marcados como "em uso". A tela abre com o dispositivo ou a saída em uso se tiver efeitos próprios; caso contrário, abre com **Todas as saídas**.
- **Efeitos próprios para esta saída**: aparece para todas as opções, exceto **Todas as saídas**. Ativado: a saída ou o dispositivo usa a própria predefinição, os próprios efeitos e as próprias bandas, que começam como os que ele usava antes. Desativado: uma saída usa os de **Todas as saídas** e um dispositivo Bluetooth usa os de **Bluetooth**; os dele são mantidos. Desativado por padrão.
- **Predefinição**: **Plano**, **Clareza**, **Reforço de graves**, **Redução de graves**, **Reforço de agudos**, **Redução de agudos**, **Quente**, **Reduzir aspereza**, **Reduzir sibilância**, **Alto-falante pequeno** ou **Graves profundos** e, depois, as suas predefinições salvas. Uma predefinição define as bandas e os efeitos. As bandas começam planas e os efeitos desativados. Alterar uma banda ou um efeito muda **Predefinição** para **Personalizada**.
- **Salvar como predefinição**: salva as bandas e os efeitos como uma predefinição com um nome. As predefinições salvas aparecem para o **Padrão do SandFly** e para todos os perfis de voz. Você pode salvar até 50 predefinições.
- **Predefinições salvas**: lista as predefinições salvas e depois **Importar de arquivo**. Escolha uma predefinição para ver **Renomear**, **Excluir** ou **Exportar para arquivo**, que salva a predefinição em um arquivo. **Importar de arquivo** adiciona as bandas e os efeitos de um arquivo salvo com **Exportar para arquivo** como uma predefinição salva, com um nome que começa como o nome do arquivo. Excluir uma predefinição não altera os efeitos de voz definidos com ela.
- **Exportar para arquivo**: salva as bandas e os efeitos da saída ou do dispositivo escolhido em um arquivo, para usar em outro celular ou com outra voz.
- **Importar de arquivo**: substitui as bandas e os efeitos da saída ou do dispositivo escolhido pelos de um arquivo salvo com **Exportar para arquivo**. **Usar efeitos de voz** e **Efeitos próprios para esta saída** não mudam.
- **Compressão de graves**, **Compressão de voz** e **Compressão de agudos**: **Desativado**, **Baixa**, **Média** ou **Alta**. Cada uma comprime a fala na sua faixa, abaixo de 200 Hz, de 200 Hz a 4 kHz ou acima de 4 kHz, e eleva o nível dela, para que as partes baixas da faixa fiquem mais altas. **Graves profundos** usa **Compressão de graves** em **Média**.
- **Equalizador**: um controle deslizante para cada banda: 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz e 16 kHz, cada um de -12 dB a +12 dB.

Quando uma banda reforça ou um efeito está ativado, um limitador impede que a fala distorça por saturação.

**Alto-falante do telefone** inclui o fone de ouvido do aparelho. **Fones de ouvido com fio** inclui fones e headsets USB. **Bluetooth** inclui alto-falantes Bluetooth e aparelhos auditivos. Um dispositivo Bluetooth é identificado pelo nome, então dois dispositivos com o mesmo nome compartilham os efeitos, e renomear um dispositivo o faz começar sem efeitos próprios. Um dispositivo aparece na lista enquanto está conectado e continua na lista depois que **Efeitos próprios para esta saída** é ativado para ele. Os efeitos são mantidos para até 50 dispositivos por voz; acima disso, o dispositivo cujos efeitos foram alterados há mais tempo é descartado, começando pelos que não têm efeitos próprios. Outras saídas, como HDMI e transmissão de tela, usam os efeitos de **Todas as saídas**. O SandFly verifica a saída quando uma saída é conectada ou removida e, no máximo, a cada 2 segundos quando a fala começa. Depois de uma mudança no seletor de saída do Android, a primeira fala ainda pode ter os efeitos da saída anterior.

Os efeitos de voz valem para a fala que o SandFly toca por **Saída de áudio** > **Áudio de baixa latência**. Com o **Áudio de baixa latência** desativado, eles valem como um efeito de áudio no Android 9 e posterior, quando o dispositivo oferece suporte. Caso contrário, o item **Efeitos de voz** diz "Requer Saída de áudio > Áudio de baixa latência". Os mecanismos que repassam o texto a outros mecanismos só aplicam o efeito se repassarem também a sessão de áudio. Veja [](#sound).

Controles de leitura: **Efeitos de voz** ativa ou desativa os efeitos de voz da voz em uso, e cada banda do equalizador tem um controle de leitura, como **Equalizador 1 kHz**. Deslize para cima ou para baixo para mudar a banda em 1 dB. Os controles de leitura das bandas mudam as bandas do dispositivo Bluetooth ou da saída em uso, se ele tiver efeitos próprios; caso contrário, mudam as de **Todas as saídas**. Eles não fazem parte dos controles de leitura por padrão. Para adicioná-los, vá para **Controles de leitura**. O comando **Usar efeitos de voz**, no grupo de comandos **Fala**, ativa ou desativa os efeitos de voz.

### Idiomas {#speech-languages}

Quando um app marca um texto como de outro idioma, o SandFly muda a voz para esse idioma. O grupo **Idiomas** define como:

- **Alternar idioma automaticamente**: muda para a voz de outro idioma para o texto nesse idioma. Ativado por padrão.
- **Mudar de dialeto automaticamente**: muda para outra forma regional do idioma da voz, como o inglês britânico para um texto marcado como inglês britânico enquanto a voz fala inglês americano. Ativado por padrão.
- **Vozes por idioma**: os idiomas que você lê, cada um com uma voz. Veja [](#speech-voices-by-language).
- **Identificar idiomas pelas palavras**: distingue pelas palavras os idiomas que usam o mesmo sistema de escrita, para textos que os apps não marcam. Desativado por padrão.

Com uma mudança desativada, o SandFly lê o texto com a voz em uso, sem pausas ao redor dele.

O SandFly encontra em segundo plano a voz do mecanismo para cada idioma e a guarda para a próxima vez que o SandFly iniciar, até que o mecanismo de fala seja atualizado. Quando o mecanismo inicia, o SandFly encontra as vozes dos idiomas em **Vozes por idioma**, dos idiomas do dispositivo e dos idiomas dos teclados ativados, e verifica de novo as que estavam guardadas. Para outro idioma, a voz é encontrada na primeira vez que um texto nesse idioma é lido. Até que a voz seja encontrada, o que pode levar alguns segundos, e para um idioma sem voz no mecanismo, o texto é lido com a voz em uso.

Com **Alternar idioma automaticamente** ativado, o SandFly também descobre o idioma de textos que os apps não marcam pelo sistema de escrita, como letras árabes ou gregas em um texto em inglês, e pelas letras que só um dos seus idiomas usa. Em um app definido com o próprio idioma de app, o texto que o app não marca é lido no idioma do app, a menos que outro idioma seja encontrado nele. Quando um app marca um texto com um idioma que não é escrito no sistema de escrita do texto, como um texto em cirílico marcado como inglês, o SandFly descobre o idioma como para um texto sem marca. Um texto em um sistema de escrita em que nenhum dos seus idiomas é escrito é lido no idioma cujas letras ele usa, como o ucraniano para o cirílico com є, ї ou ґ, e, caso contrário, no idioma mais escrito nesse sistema, como o russo para o cirílico. **Identificar idiomas pelas palavras** usa a identificação de idiomas no próprio dispositivo, para trechos de texto de pelo menos 12 letras. Quando as palavras de um trecho assim não são identificadas como de um dos seus idiomas, o trecho é lido no único dos seus idiomas cujas próprias letras ele usa, se houver apenas um.

Os comandos **Alternar idioma automaticamente** e **Identificar idiomas pelas palavras**, no grupo de comandos **Fala**, ativam ou desativam esses ajustes.

#### Vozes por idioma {#speech-voices-by-language}

**Fala** > **Vozes por idioma** lista os idiomas que você adiciona. Cada idioma é falado com o **Padrão do SandFly**, usando a voz do mecanismo para esse idioma, ou com um perfil de voz. Use um perfil quando o mecanismo padrão tiver uma voz para o idioma que você não quer usar.

Para adicionar um idioma:

1. Vá para **Fala** > **Vozes por idioma**.
2. Escolha **Adicionar idioma**. O SandFly lista os idiomas de todos os mecanismos instalados.
3. Escolha o idioma. O SandFly o adiciona com o **Padrão do SandFly**.
4. Para usar um perfil de voz, escolha o idioma na lista e, depois, escolha o perfil.

Para remover um idioma, escolha-o e escolha **Remover idioma**.

Quando dois ou mais dos idiomas da lista, ou um idioma da lista e o idioma da voz, usam o mesmo sistema de escrita, como inglês e francês no alfabeto latino, a tela mostra uma lista para esse sistema, como **Escrita latim**. Ela define o idioma do texto nesse sistema de escrita quando nada mais o identifica.

#### Mudar o idioma falado {#speech-spoken-language}

O controle de leitura **Idioma falado** e o comando **Mudar o idioma falado** mudam o idioma da fala do Padrão do SandFly. Enquanto um perfil de voz está em uso, o perfil define o idioma, e o controle de leitura fica sem valor. Um idioma instalado no mecanismo enquanto o SandFly roda é oferecido no segundo uso do controle de leitura ou do comando, um minuto ou mais depois de instalado. O controle de leitura não faz parte dos controles de leitura por padrão.

### Pronúncia {#speech-pronunciation}

O grupo **Pronúncia** tem:

- **Alterar tom de voz**: fala o texto apagado com um tom mais grave, em vez de dizer "excluído" depois dele. Ativado por padrão.
- **Falar letras foneticamente ao revisar**: para as letras sobre as quais você passa ou que seleciona por caractere, e para textos soletrados.
- **Falar letras foneticamente ao digitar**: para as teclas do teclado e as letras que você digita ou apaga.
- **Enviar texto longo uma frase de cada vez**: para mecanismos de fala que demoram a parar, como o Gryphon, para que um deslize interrompa o texto longo na hora. Muitos mecanismos fazem uma pausa maior entre frases enviadas separadamente, então deixe desativado se o seu mecanismo para rápido. Desativado por padrão.
- **Ler quebras de linha como espaços**: lê o texto sem as pausas nas quebras de linha. Desativado por padrão.
- **Usar dicionário de fala**, **Dicionário de fala** e **Dicionário de símbolos**: veja [](#speech-dictionary).

Os dois ajustes de letras fonéticas têm quatro opções cada:

- **Desativado**: diz apenas a letra.
- **Depois da letra, com pausa, como “h, hotel”**: o padrão. Quando você move por caractere, a palavra vem depois de uma pequena pausa, e seguir em frente antes disso a ignora.
- **Depois da letra, sem pausa, como “h hotel”**.
- **Em vez da letra, como “hotel”**.

As palavras fonéticas estão no idioma escolhido com o alternador de idioma e, na falta dele, no idioma do sistema. Uma letra para a qual esse idioma não tem palavra recebe uma no idioma em que a letra é falada, como o japonês para o kana. Nem todo idioma tem palavras fonéticas.

### Dicionário de fala {#speech-dictionary}

**Fala** > **Dicionário de fala** muda como o texto é falado em toda a fala, como uma palavra dita como outra palavra ou um símbolo dito como um espaço. As entradas são aplicadas em ordem, cada uma ao texto que a anterior deixou. Elas valem também nas configurações do SandFly, exceto nas telas dos dicionários de fala, de símbolos e de braille e nas caixas de diálogo delas, que são lidas como estão escritas.

Para adicionar uma entrada:

1. Vá para **Fala** > **Dicionário de fala**.
2. Escolha **Adicionar um substituto**.
3. Em **Texto**, digite o texto a ser encontrado. Em **Pronunciar como**, digite o que dizer no lugar. Deixe **Pronunciar como** vazio para omitir o texto.
4. Para usar a entrada em apenas um app, escolha **App: Todos os apps** e depois o app.
5. Em **Mecanismo de conversão de texto em fala: Todos os mecanismos**, escolha **Todos os mecanismos** ou o mecanismo para o qual a entrada vale.
6. Escolha **Somente palavras inteiras**, ativado por padrão, para corresponder apenas a palavras inteiras, e **Expressão regular** para corresponder a uma expressão regular. Veja [](#speech-regular-expressions).
7. Escolha **OK**.

A tela lista **Todos os apps** e depois cada app que tem entradas, pelo nome, com o número de entradas. Escolha um para abrir as entradas dele. **Adicionar um substituto** nessa tela adiciona uma entrada para esse app ou para **Todos os apps**.

**Todos os apps** e cada app têm as ações de acessibilidade **Excluir**, que exclui as entradas deles depois de perguntar, e **Exportar para arquivo**, que salva só as entradas deles. **Todos os apps** também tem **Importar de arquivo**. Depois de **Excluir** em um app, o foco vai para o próximo app, ou para o anterior quando ele era o último.

Escolha uma entrada para ver **Editar**, **Escolha um app** e **Remover**. **Escolha um app** limita a entrada a um app, ou a **Todos os apps**. Uma entrada de um app vale enquanto uma janela desse app é a última janela mostrada. As entradas são aplicadas na ordem em que foram adicionadas, seja qual for o app a que pertencem.

Uma entrada para um mecanismo de conversão de texto em fala vale apenas para o texto que esse mecanismo fala: como mecanismo do SandFly, como o mecanismo para o qual o SandFly muda quando um mecanismo falha, ou como o mecanismo de um perfil de voz que o fala, como um escolhido em **Voz para avisos de comandos e edição de texto**, **Voz de emojis** ou **Vozes por idioma**. Para esse mecanismo, ela substitui as entradas de **Todos os mecanismos** que encontram o mesmo texto. As entradas de um mecanismo são aplicadas depois das entradas de todos os mecanismos.

**Importar de arquivo** e **Exportar para arquivo** carregam e salvam as entradas em um arquivo, com o app e o mecanismo de conversão de texto em fala de cada entrada. Veja [](#api-item-files).

**Ignorar diacríticos e formas das letras árabes**, desativado por padrão, faz com que as entradas sem **Expressão regular** correspondam a texto árabe sem os diacríticos (tashkeel) e o tatweel, com أ, إ, آ e ٱ como ا, e ى como ي. Uma entrada então cobre todas as formas de escrever a palavra, como أحمد, احمد e أَحْمَد. Os diacríticos da última letra de uma correspondência são substituídos junto com ela; o texto ao redor mantém os diacríticos. O ajuste aparece na tela **Dicionário de fala** quando o SandFly ou o dispositivo está em árabe, ou quando uma entrada tem texto em árabe.

Para falar o texto sem as entradas, como para ouvir como o mecanismo de fala pronuncia uma palavra, desative **Fala** > **Usar dicionário de fala**. As entradas são mantidas. O comando **Ativar ou desativar o dicionário de fala**, na categoria **Fala**, ativa ou desativa o ajuste e anuncia "Dicionário de fala ativado" ou "Dicionário de fala desativado". O dicionário de símbolos continua valendo com o dicionário de fala desativado.

O dicionário braille, para linhas braille, fica nas configurações de braille. Veja [](#braille).

#### Expressões regulares {#speech-regular-expressions}

Com **Expressão regular** ativado, o texto a ser encontrado no dicionário de fala e no dicionário braille é uma expressão regular, assim como o texto do item dos passos e dos testes de macros com **Expressão regular** ativado. O SandFly usa expressões regulares do Java, como os apps do Android.

| Expressão | Corresponde a |
| --- | --- |
| `.` | Qualquer caractere. |
| `*` | O caractere ou grupo antes dele, qualquer número de vezes ou nenhuma. |
| `+` | O caractere ou grupo antes dele, uma vez ou mais. |
| `?` | O caractere ou grupo antes dele, uma vez ou nenhuma. |
| `{2,4}` | O caractere ou grupo antes dele, de 2 a 4 vezes. |
| `[abc]` | Um dos caracteres entre os colchetes. `[a-z]` é um intervalo. |
| `[^abc]` | Um caractere que não está entre os colchetes. |
| `\d` | Um dígito. |
| `\s` | Um espaço, uma tabulação ou uma quebra de linha. |
| `\w` | Uma letra, um dígito ou um sublinhado, em qualquer idioma. |
| `\b` | O início ou o fim de uma palavra. |
| `^` e `$` | O início e o fim do texto. |
| `(` e `)` | Um grupo: `(ha)+` corresponde a "ha", "haha" e "hahaha". |

Uma barra vertical corresponde ao que está de qualquer um dos lados dela: `cat|dog` corresponde a "cat" ou "dog", e `(Send|OK)` a qualquer uma das duas palavras dentro de uma expressão mais longa. Para corresponder a um dos próprios caracteres `.*+?^$|()[]{}\`, coloque uma barra invertida antes dele: `\.` corresponde a um ponto e `\?` a um ponto de interrogação.

Nos dicionários de fala e de braille, uma expressão regular corresponde às letras apenas na caixa em que você as digita. Para ignorar a diferença entre maiúsculas e minúsculas, comece com `(?i)`: `(?i)wifi` corresponde a "wifi", "WiFi" e "WIFI", também em outros alfabetos. As entradas sem **Expressão regular** sempre ignoram essa diferença. As macros também sempre a ignoram.

**Somente palavras inteiras** não vale para uma expressão regular. Coloque `\b` no início e no fim: `\bcat\b` corresponde a "cat", mas não a "category".

Em **Pronunciar como**, `$1` é o texto que o primeiro grupo encontrou, `$2` o do segundo e `$0` toda a correspondência. Para dizer um cifrão, digite `\$`; para uma barra invertida, digite `\\`. Uma entrada cuja substituição cita um grupo que a expressão não tem não muda nada.

Exemplos para o dicionário de fala:

- `(?i)\bwi-?fi\b`, pronunciado como `Wi-Fi`: "wifi", "WiFi" e "wi-fi" são todos ditos do mesmo jeito.
- `(\d+)%`, pronunciado como `$1 por cento`: "50%" é dito "50 por cento".
- `(\d+):(\d\d)`, pronunciado como `$1 horas e $2`: "10:30" é dito "10 horas e 30".
- `!{2,}`, pronunciado como `!`: "!!!" é dito como um único ponto de exclamação.
- `\b\d{6,}\b`, pronunciado como `número`: números de 6 dígitos ou mais são ditos "número".

Em uma macro, **Tocar no item** com o texto do item `^(Send|Submit)$` e **Expressão regular** ativado toca em um item cujo texto inteiro é "Send" ou "Submit", em qualquer caixa.

Uma entrada de dicionário muda todas as correspondências no texto. Um texto com mais de 5.000 caracteres, como uma página inteira lida de uma vez, não é pesquisado com expressões regulares. As macros pesquisam os primeiros 1.000 caracteres de cada texto. O SandFly recusa uma expressão que repete um grupo com repetição ou com uma barra vertical dentro dele, como `(a+)+`, em entradas de dicionário, arquivos importados e macros.

#### Dicionário de símbolos {#speech-symbol-dictionary}

**Fala** > **Dicionário de símbolos** substitui símbolos e sequências de símbolos, na fala e em uma linha braille. Uma entrada corresponde ao texto exato dela em qualquer lugar, inclusive a um ponto logo depois de uma palavra, e não tem a opção de palavras inteiras nem de expressão regular. As entradas são aplicadas em ordem, depois do dicionário de fala ou do dicionário braille. Você pode adicionar até 500 entradas.

Escolha **Adicionar um substituto**, digite o **Símbolo** e o que **Substituir por**, escolha o **App** se a entrada for para um app só e escolha **OK**. As entradas são listadas por app e têm as mesmas opções **Editar**, **Escolha um app**, **Remover**, **Importar de arquivo** e **Exportar para arquivo** do dicionário de fala.

Na fala, as entradas de pontuação que os mecanismos de fala não leem em voz alta, como um ponto ou uma vírgula, não valem enquanto **Verbosidade** > **Falar pontuações e símbolos** deixa essa pontuação de fora. Com **Nenhuma**, nenhuma entrada de um único símbolo vale no texto, exceto onde **Falar símbolos que mudam o sentido** mantém o símbolo. Veja [](#verbosity-text).

### Pausar e retomar a fala {#speech-pause}

O comando **Pausar ou retomar a fala** pausa a fala e a retoma. Por padrão, é um toque com dois dedos. Veja [](#appendix-gestures).

Quando a fala é retomada:

- Com **Saída de áudio** > **Áudio de baixa latência** ativado, a fala para no meio da palavra e é retomada do mesmo ponto. O SandFly guarda até 10 segundos de fala pausada.
- Caso contrário, com mecanismos que informam a posição das palavras, a fala é retomada da palavra em que parou.
- Com mecanismos que não informam a posição das palavras, como o RHVoice e o Gryphon, o SandFly estima até onde o mecanismo chegou pela velocidade com que ele falou os itens anteriores e retoma do início dessa frase ou expressão. Ele pode repetir algumas palavras, mas não pula nenhuma.

O SandFly não toca de novo o som e a vibração do item quando a fala é retomada.

O comando **Ativar ou desativar a fala** desativa e ativa toda a fala.

Em um teclado físico, pressionar Ctrl sozinho pausa a fala. Os apps não recebem Ctrl sozinho, exceto os apps em **Atalhos do teclado** > **Ctrl nos apps**. Veja [](#keyboards-ctrl-in-apps).

### Interromper a fala {#speech-stop}

O grupo **Interromper a fala** define o que interrompe a fala:

- **Parar a fala ao tocar na tela**: ativado por padrão. Desativado, um gesto que executa um comando interrompe a fala, exceto os comandos que ajustam a fala ou o áudio. Um toque duplo interrompe a fala quando o segundo toque encosta na tela. Veja [](#touch-speech).
- **Interromper a fala ao digitar**: quando um caractere digitado em um teclado físico interrompe a fala. **Sempre**, o padrão, **Em campos de edição** ou **Com eco do teclado**, somente quando o teclado falado fala o caractere ou a palavra que ele termina. Não existe em relógios.
- **Interromper a fala ao pressionar Enter**: Enter em um teclado físico interrompe a fala. Ativado por padrão. Não existe em relógios.
- **Cobrir sensor de proximidade para interromper a fala**: cobrir o sensor de proximidade interrompe a fala. Desativado por padrão. Não aparece em TVs nem em dispositivos sem sensor de proximidade.
- **Silencioso durante a gravação**: enquanto um app grava sem fones de ouvido conectados, o SandFly fala apenas até 2 segundos depois de um toque, gesto, tecla ou entrada braille, e fica em silêncio para outras falas, como as notificações, e para os sons dele, para que não sejam gravados. As vibrações continuam. Desativado por padrão.

Em um teclado físico, todas as teclas, exceto as teclas modificadoras, as teclas de trava e as teclas de volume, interrompem a fala, assim como todos os atalhos com Ctrl, Alt ou Meta. Os caracteres digitados e Enter seguem os ajustes acima. A barra de espaço fora de um campo de edição sempre interrompe a fala.

Enquanto outro app grava pelo microfone e durante chamadas, o SandFly ainda fala o que você pede com um gesto ou uma tecla, como a hora, o nível da bateria ou o título da janela.

Sem fones de ouvido, o SandFly para de falar quando um app grava entrada de voz, como um ditado ou um assistente de voz, por meio segundo.

Sem fones de ouvido, quando um app começa a gravar enquanto você mantém um botão pressionado com um toque duplo e segura, como o botão de mensagem de voz do WhatsApp, o SandFly para de falar e não diz mais nada, nem toca sons para o que deixa de falar, até você tocar na tela, fazer um gesto ou pressionar uma tecla de novo, qualquer que seja o ajuste **Silencioso durante a gravação**. Levantar o dedo do botão, o que trava a gravação no WhatsApp, não conta.

A tela não se desliga por tempo de inatividade enquanto o SandFly fala, e o tempo limite da tela recomeça quando a fala termina. Na tela de bloqueio, somente a fala do item com foco e as descrições de imagens mantêm a tela ligada, e a leitura de notificações nunca mantém. Desligar a tela, com a tecla liga/desliga ou pelo tempo limite, interrompe a fala.

### Histórico de fala {#speech-history}

O comando **Histórico de fala**, no grupo de comandos **Leitura**, abre uma lista dos últimos 100 textos que o SandFly falou, do mais novo para o mais antigo.

- Escolha um texto para ver **Copiar** e, quando a lista encurta o texto, **Mostrar tudo**.
- **Limpar histórico**, no fim da lista, remove todos os textos, depois que você confirma quando há mais de um.

O histórico é mantido apenas na memória, nunca é salvo nem registrado e é limpo quando o SandFly é desativado. Ele não inclui a fala enquanto um campo de senha tem o foco, nem a fala enquanto a lista está aberta. Cada texto é mantido com até 2.000 caracteres.

Para usar o comando, atribua-o a um gesto ou a um atalho de teclado, ou adicione-o a um menu. Veja [](#commands).

### Permitir que outros apps falem {#speech-other-apps}

Apps e scripts podem enviar texto ao SandFly para ser falado com a sua voz e os seus ajustes de fala do SandFly. **Fala** > **Permitir que outros apps falem** define quais apps podem:

- **Permitir que outros apps falem**: ativa ou desativa a fala de outros apps. Desativado por padrão.
- **Tocar um som antes de outros apps falarem**: toca um som antes de cada texto de outro app, para que ele não seja confundido com a fala do SandFly. Desativado por padrão.
- **Apps**: cada app que se conectou, com uma caixa de seleção para permiti-lo. Um app que pode falar com o dispositivo bloqueado também tem uma caixa de seleção com o nome dele e "com o dispositivo bloqueado". "Nenhum app se conectou ainda." significa que a lista está vazia.

Na primeira vez que um app tenta falar, o SandFly mostra uma notificação, "Permitir que" e o nome do app "fale através do SandFly?", com **Permitir** e **Não permitir**. Nada do app é falado até você permitir. Nada de outros apps é falado enquanto o SandFly está desativado ou pausado, e os apps não podem interromper nem substituir a fala do SandFly.

O teclado em uso pode falar sem estar na lista e pode desativar o teclado falado do SandFly para a digitação dele.

Para desenvolvedores, veja [](#api-speech).

### Comandos de fala e controles de leitura {#speech-commands}

O grupo de comandos **Fala** tem, entre outros: **Pausar ou retomar a fala**, **Ativar ou desativar a fala**, **Aumentar velocidade da fala**, **Diminuir velocidade da fala**, **Aumentar o tom de voz**, **Diminuir o tom de voz**, **Mudar o idioma falado**, **Alternar idioma automaticamente**, **Identificar idiomas pelas palavras**, **Ativar ou desativar o dicionário de fala**, **Fala no receptor**, **Escolher perfil de voz**, **Próximo perfil de voz**, **Perfil de voz anterior**, **Usar efeitos de voz**, **Redução de áudio**, **Feedback de vibração**, **Aumentar o volume da fala**, **Diminuir volume da fala**, **Redefinir velocidade da fala e tom de voz**, **Ativar ou desativar o feedback falado (ícones auditivos)** e **Abrir configurações de conversão de texto em voz**.

O grupo **Leitura** tem **Repetir última frase falada**, **Repetir última frase falada mais devagar**, **Soletrar última frase falada** e **Histórico de fala**.

Os controles de leitura de fala são **Velocidade da fala**, **Aumento da velocidade da fala**, **Idioma falado**, **Motor de fala**, **Perfil de voz**, **Efeitos de voz** e as bandas do equalizador. Somente **Velocidade da fala** faz parte dos controles de leitura por padrão. Os controles de leitura **Canal de áudio do SandFly** e **Dispositivo de saída de áudio** estão descritos em [](#sound-reading-controls). O grupo **Fala** de **Controles de leitura** também tem **Falar pontuações e símbolos**, **Emoji** e **Falar a formatação do texto** (veja [](#verbosity-text)), **Tradução automática** (veja [](#translation)) e **Falar somente o foco movido pelo usuário** (veja [](#verbosity-own-speech)).

Para atribuir comandos a gestos e atalhos de teclado e para adicionar controles de leitura, veja [](#commands).
