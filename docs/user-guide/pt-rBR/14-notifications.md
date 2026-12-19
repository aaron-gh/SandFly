## Notificações {#notifications}

O SandFly lê as notificações novas assim que chegam e pode ler as notificações do painel de notificações sob demanda ou em um horário definido. **Notificações**, nos ajustes do SandFly, define quais notificações o SandFly lê, o que ele diz, com qual voz e quando. Também ativa a lista de notificações do SandFly, que pode ocupar o lugar do painel de notificações.

As chamadas recebidas são lidas, quaisquer que sejam os ajustes de notificações. **Verbosidade** > **Anunciar quem está ligando** define se quem está ligando é dito uma vez, de duas a cinco vezes, repetido enquanto a chamada toca, ou não é dito. Consulte [](#verbosity-announcements).

### Acesso às notificações {#notifications-access}

Alguns recursos precisam de acesso às notificações para o SandFly, que os ajustes do Android concedem:

- Ler notificações que o Android não anuncia aos leitores de tela. Consulte [](#notifications-not-announced).
- Ler notificações privadas por completo enquanto o celular está bloqueado.
- **Ler notificações permitidas pelo modo Não perturbe**. Sem acesso às notificações, o SandFly não lê nenhuma notificação enquanto o modo Não perturbe está ativado com esta opção.
- Interromper uma notificação quando ela é dispensada ou removida.
- Resumos das notificações do painel de notificações.
- A lista de notificações do SandFly.
- Encerrar a chamada em andamento de um app, como o WhatsApp, com **Encerrar chamada** ou **Ação secundária**. Consulte [](#commands-calls).
- Repetir quem está ligando na chamada de um app com **Verbosidade** > **Anunciar quem está ligando**, e dizer quem está ligando em uma chamada telefônica enquanto o celular está bloqueado, quando o app de telefone oculta o autor da chamada dos leitores de tela. Consulte [](#verbosity-announcements).
- **Ler notificações da tela de bloqueio quando a tela é ligada**. Consulte [](#notifications-summary).
- **Número de notificações**, dito quando a tela é ligada. Consulte [](#verbosity-screen-on-off).
- **Retroceder** e **Avançar** na maioria dos apps. Sem acesso às notificações, esses comandos enviam a tecla de mídia de retroceder ou de avançar, que poucos apps aceitam.

Para conceder acesso às notificações, selecione **Ativar acesso às notificações** na tela **Quando ler**, **Parar a leitura** ou **Resumo e hora** e ative o SandFly na lista. O item só é mostrado enquanto o SandFly não tem acesso às notificações. O SandFly só se conecta às notificações enquanto o SandFly está ativado.

### Ativar ou desativar a leitura de notificações {#notifications-speech-on-off}

**Notificações** > **Falar notificações** ativa ou desativa a leitura de notificações novas. Vem ativado por padrão. As chamadas recebidas são lidas enquanto ele está desativado, conforme **Verbosidade** > **Anunciar quem está ligando** define.

Você também pode ativar ou desativar a leitura de notificações com:

- O bloco de configurações rápidas **Leitura de notificações**.
- O comando **Ativar ou desativar a leitura de notificações**, que você pode atribuir a um gesto ou a um atalho de teclado. O SandFly diz "Leitura de notificações ativada" ou "Leitura de notificações desativada".
- Um app de automação. Consulte [](#notifications-automation).

### Comandos para notificações {#notifications-commands}

A categoria **Notificações** em **Comandos** tem:

- **Ler notificações**: lê as notificações do painel de notificações, conforme **Resumo e hora** define. Consulte [](#notifications-summary).
- **Ler novamente a última notificação**: diz de novo a última notificação que o SandFly leu. O SandFly diz "Nenhuma notificação foi lida" quando não há nenhuma.
- **Parar a leitura da notificação**: interrompe a notificação que está sendo lida e as que aguardam para ser lidas.
- **Ativar ou desativar a leitura de notificações**
- **Anúncios de hora ativados ou desativados**: define **Falar a hora a cada** como **Desativado**, ou de volta ao intervalo que tinha antes, ou a 1 hora quando nenhum havia sido definido. O SandFly diz "Anúncios de hora ativados" ou "Anúncios de hora desativados".

Você pode atribuí-los a gestos, atalhos de teclado e outras entradas. Consulte [](#commands).

Um gesto, atalho de teclado ou tecla que você usa enquanto uma notificação é lida a interrompe, e o SandFly diz o que o gesto ou a tecla faz.

### Mudar o que é dito {#notifications-reading}

**Notificações** > **Leitura de notificações** define o que o SandFly diz para uma notificação e como. Em **O que é dito**:

- **Formato de fala**: o texto que o SandFly diz para cada notificação, formado por marcadores de posição: `{app}`, `{title}`, `{text}`, `{content}` (o texto inteiro), `{bigtext}`, `{subtext}`, `{ticker}`, `{category}` e `{time}`. O padrão é `{category}, {title}, {text}`.
- **Leitura de notificações privadas**: o que o SandFly diz no lugar do conteúdo de uma notificação privada, com os marcadores de posição `{app}`, `{category}` e `{time}`. O padrão é `{app}`.

Em **Texto**:

- **Omitir emojis**: os emojis das notificações não são lidos. Desativado por padrão.
- **Ler maiúsculas como palavras**: as palavras em letras maiúsculas são lidas como palavras. Alguns mecanismos de voz as soletram letra por letra. Desativado por padrão.
- **Ler números longos dígito por dígito**: números como códigos e números de telefone são lidos um dígito por vez. Desativado por padrão. **Número mínimo de dígitos em um número longo** define quantos dígitos um número precisa ter para ser lido assim, de 3 a 10; o padrão é 5.
- **Links**: **Ler o link inteiro**, o padrão, **Ler apenas o site**, **Dizer o texto abaixo** ou **Omitir**. **Texto dito no lugar de um link** é o texto para **Dizer o texto abaixo**.
- **Ignorar notificações sem texto**: as notificações sem texto não são lidas. Desativado por padrão.

Em **Comprimento**, cada ajuste vem **Desativado** por padrão:

- **Número máximo de palavras**: lê até 5, 10, 15, 20, 30, 50 ou 100 palavras.
- **Número máximo de frases**: lê até 1, 2, 3 ou 5 frases.
- **Número máximo de caracteres de texto**: lê até 50, 100, 200, 300, 500 ou 1000 caracteres.
- **Parar de ler após**: interrompe uma notificação após 5 a 60 segundos.

Em **Tempo**:

- **Esperar antes de ler**: espera até 10 segundos antes de ler uma notificação. **Desativado** por padrão.
- **Quando outra notificação é lida**: o que acontece quando uma notificação chega enquanto outra é lida: **Ler depois**, o padrão, **Interromper** ou **Não ler a nova**.
- **Ler novamente até a tela ligar**: diz de novo, a cada 1 a 30 minutos, as notificações que chegaram enquanto a tela estava desligada, até a tela ligar. **Desativado** por padrão.

Para os ajustes de voz desta tela, consulte [](#notifications-voice).

### Voz das notificações {#notifications-voice}

Em **Notificações** > **Leitura de notificações** > **Voz**:

- **Voz**: lê as notificações com um dos seus perfis de voz, com todos os ajustes dele, como outro mecanismo de voz, velocidade e tom. O padrão é **Voz do SandFly**.
- **Perfis de voz**: abre os perfis de voz, onde você os cria e os altera. Consulte [](#speech-voice-profiles).
- **Ler durante a fala do SandFly com uma voz diferente**: veja abaixo. Desativado por padrão.
- **Canal de áudio das notificações**: o volume em que as notificações são lidas: **Igual ao canal de áudio do SandFly**, o padrão, **Volume de acessibilidade**, **Volume de mídia**, **Volume de notificação**, **Volume do toque**, **Volume do alarme** ou **Volume da chamada, receptor**. **Igual ao canal de áudio do SandFly** segue **Saída de áudio** > **Canal de áudio do SandFly**. Consulte [](#sound-speech-volume). Com outro volume, uma notificação na voz do SandFly é lida em uma conexão própria com o mecanismo de voz, depois da fala atual, também com **Ler durante a fala do SandFly com uma voz diferente** ativado. Os resumos, a hora e o nível da bateria na voz das notificações são ditos na mesma conexão, em uma só fila. A leitura de notificações não conta como áudio de outro app: ela não interrompe nem silencia a fala do SandFly, **Enquanto a mídia é reproduzida** não se aplica a ela, e no volume da chamada as teclas de volume não agem como em uma chamada. Ela é reproduzida no dispositivo que o Android usa para esse volume, não em um escolhido em **Saída de áudio**, e outros áudios não são abaixados enquanto ela é reproduzida. Os volumes de notificação, do toque e do alarme seguem o modo silencioso e o modo Não perturbe como o Android os aplica a esse volume. O som antes das notificações é reproduzido no volume dos sons do SandFly.
- **Detectar idioma**: diz cada notificação no idioma em que ela está escrita. Exige **Fala** > **Alternar idioma automaticamente**. Consulte [](#speech-languages). Desativado por padrão.
- **Som antes das notificações**: reproduz um som antes de cada notificação. Desativado por padrão.

Apps e regras podem ter uma voz própria. Consulte [](#notifications-apps) e [](#notifications-rules).

Como as notificações em vozes diferentes são lidas:

- Uma notificação no perfil de voz com o qual o SandFly fala é lida depois da fala atual, na mesma fila de fala.
- Uma notificação em uma voz diferente também é lida depois da fala atual, para que duas vozes não falem ao mesmo tempo. Ela espera até 45 segundos. Com **Ler durante a fala do SandFly com uma voz diferente** ativado, ela é lida na hora, sobre a fala atual.
- **Ler durante a fala do SandFly com uma voz diferente** não se aplica enquanto **Falar somente o foco movido pelo usuário** se aplica ao app em primeiro plano, nem enquanto um assistente ou uma chamada reproduz áudio. Consulte [](#verbosity-own-speech).
- Enquanto **Silencioso durante a gravação**, em **Fala**, se aplica, nenhuma notificação é lida. Consulte [](#speech).
- Quando chegam juntas notificações para vozes diferentes, cada uma espera pela anterior.

Se o mecanismo de um perfil de voz falhar, o SandFly lê a notificação na própria voz.

### Apps {#notifications-apps}

**Notificações** > **Apps** define como as notificações de cada app são lidas.

- **Outros apps**: como o SandFly lê as notificações de apps sem ajustes próprios: **Ler**, o padrão, **Somente nome do app** ou **Não ler**.
- **Apps**: os apps do iniciador, os apps com ajustes e os apps do histórico, por nome. Cada um mostra os ajustes dele.

Para um app:

- **Notificações**: **Como os outros apps**, o padrão, **Ler**, **Somente nome do app**, **Ler primeiro** ou **Não ler**. **Somente nome do app** nunca diz o que a notificação diz. As notificações de **Ler primeiro** interrompem uma notificação que está sendo lida.
- **Nome falado**: o nome que o SandFly diz para o app.
- **Tempo entre as notificações de um app**: o menor tempo entre duas notificações do app que são lidas. **Como os outros apps** usa o ajuste de **Repetições**.
- **Formato de fala**: um formato de fala para o app. Consulte [](#notifications-reading).
- **Voz**: **Como os outros apps**, **Voz do SandFly** ou um perfil de voz, como um com outro mecanismo de voz.
- **Redefinir**: remove os ajustes do app. Mostrado apenas para um app com ajustes.

### Palavras e substituições {#notifications-words}

**Notificações** > **Palavras e substituições** tem quatro listas. Cada item pode ser uma expressão regular.

- **Ler apenas notificações que contêm**: quando a lista tem palavras, só são lidas as notificações que contêm uma delas.
- **Não ler notificações que contêm**: as notificações que contêm uma destas palavras não são lidas.
- **Ler apenas o nome do app para notificações que contêm**: para as notificações que contêm uma destas palavras, só o nome do app é dito.
- **Pronúncia diferente**: texto que o SandFly diz de outra forma, como "lol" como "rindo". Cada substituição tem **Texto**, **Pronunciar como**, **Somente palavras inteiras**, ativado por padrão, e **Expressão regular**.

Para adicionar uma palavra, selecione **Adicionar uma palavra** sob a lista dela, digite o texto e selecione **OK**. Para adicionar uma substituição, selecione **Adicionar um substituto**. Selecione um item para **Editar** ou **Remover**.

### Tipos de notificações {#notifications-kinds}

**Notificações** > **Tipos de notificações** omite tipos de notificações:

- **Ignorar reprodutores de mídia**: ativado por padrão.
- **Ignorar notificações em andamento**: como navegação e cronômetros.
- **Pular notificações de apps em execução**: como uma VPN ou um gravador.
- **Ignorar notificações de progresso**
- **Ignorar resumos de grupo**: como "3 novas mensagens".
- **Ignorar notificações de baixa prioridade**
- **Ignorar notificações do sistema**

Todos, exceto **Ignorar reprodutores de mídia**, vêm desativados por padrão.

### Quando ler {#notifications-when}

**Notificações** > **Quando ler** define as condições em que as notificações são lidas:

- **Enquanto a tela estiver ligada**: ativado por padrão.
- **Enquanto a tela está desligada**: desativado por padrão.
- **Enquanto o telefone está bloqueado**: ativado por padrão.
- **Fones de ouvido**: **Leia em voz alta com ou sem fones de ouvido**, o padrão, **Somente com fones de ouvido** ou **Somente sem fones de ouvido**.
- **Enquanto a mídia é reproduzida**: **Ler**, o padrão, **Pausar a mídia durante a leitura** ou **Não ler**.
- **Não perturbe**: **Não ler nenhuma**, **Ler notificações permitidas pelo modo Não perturbe**, o padrão, ou **Ler tudo**. **Ler notificações permitidas pelo modo Não perturbe** exige acesso às notificações.
- **Enquanto a tela é tocada**: **Ler imediatamente**, **Ler quando o toque terminar**, o padrão, ou **Não ler**. Com **Ler quando o toque terminar**, as notificações que chegam enquanto você toca na tela são lidas meio segundo depois que o toque termina, e no máximo 10 segundos depois que a primeira delas chegou.
- **Durante chamadas**: lê notificações durante chamadas. Desativado por padrão.
- **Não no modo silencioso**: desativado por padrão.
- **Não no modo de vibração**: desativado por padrão.
- **Não no modo carro**: como no Android Auto, que lê as notificações por conta própria. Desativado por padrão.
- **Horas tranquilas**: nenhuma notificação é lida entre **Início** e **Fim**. Desativado por padrão; os horários padrão são 22:00 e 07:00.

### Regras {#notifications-rules}

**Notificações** > **Regras** muda a forma como as notificações são lidas em algumas condições. Uma regra tem condições e ações: quando as condições dela são satisfeitas, as ações dela se aplicam à notificação. Uma regra sem condições se aplica a todas as notificações. A voz de uma regra ocupa o lugar da voz do app.

Para adicionar uma regra:

1. Selecione **Adicionar uma regra**, digite um nome e selecione **OK**. Ou selecione **Adicionar uma regra de um modelo** e escolha um modelo.
2. Em **Quando**, selecione **Adicionar uma condição** e escolha uma condição.
3. Em **Então**, selecione **Adicionar uma ação** e escolha uma ação.

Uma regra tem:

- **Nome**
- **Ativada**
- **Condições**: **Todas as condições devem ser satisfeitas** ou **Pelo menos uma condição deve ser satisfeita**.
- **Quando**: as condições. Selecione uma condição para **Editar**, **Inverter a condição** para que ela seja satisfeita quando não é, como "A tela está desligada" no lugar de "A tela está ligada", ou **Remover**.
- **Então**: as ações. Selecione uma ação para removê-la.
- **Excluir a regra**

As condições são **Dispositivo Bluetooth**, um dispositivo que você escolhe ou **Qualquer dispositivo**, **Fones de ouvido com fio**, **Rede Wi-Fi**, por nome, **Hora do dia**, com **De**, **Até** e **Dias**, **Tela ligada**, **Telefone bloqueado**, **Notificação de um app**, **App em primeiro plano**, **A notificação contém**, um texto ou uma expressão regular, **Nível da bateria abaixo de**, uma porcentagem, **Carregando**, **Paisagem**, **Modo silencioso ou vibração** e **Reprodução de mídia**. **Dispositivo Bluetooth** exige a permissão de Dispositivos por perto no Android 12 e posterior, e **Rede Wi-Fi** exige a permissão de localização; o SandFly pede essas permissões quando você adiciona a condição.

As ações são: não ler, ler apenas o nome do app, ler por completo, mesmo que seja privada, usar um formato de fala, ler até um número de palavras, ler sem limites de comprimento, manter os emojis, manter os números juntos, ler primeiro, ler mesmo nas horas tranquilas e em outros momentos em que as notificações não são lidas, e ler com um perfil de voz.

Os modelos são **Somente com fones de ouvido**, **Silêncio à noite** (22:00 às 07:00), **Somente com a tela desligada**, **Apenas o nome do app quando o telefone está bloqueado** e **Curto quando não está carregando** (até 15 palavras).

### Repetições {#notifications-repeats}

**Notificações** > **Repetições** trata notificações que voltam e apps que publicam muitas:

- **Pular a mesma notificação por**: uma notificação com o mesmo texto de uma lida dentro deste tempo não é lida. As opções são **Desativado**, o padrão, de 10 segundos a 1 hora, e **Até o SandFly reiniciar**.
- **Números contam como iguais**: as notificações que diferem apenas nos números, como a porcentagem de um download, contam como iguais. Desativado por padrão.
- **Tempo entre as notificações de um app**: o menor tempo entre duas notificações de um app que são lidas, de 5 segundos a 15 minutos. **Desativado** por padrão. Cada app pode ter o seu. Consulte [](#notifications-apps).
- **Omitir o início repetido**: omite um início que se repete nas notificações de um app, como o nome de um grupo em um bate-papo. Desativado por padrão. **Lembrar o início por** define por quanto tempo o SandFly guarda o início: de 30 segundos a 15 minutos, 1 minuto por padrão.

O SandFly também lê uma notificação uma só vez quando um app a publica de novo com o mesmo título e texto em até 5 segundos, ou publica o mesmo texto como resumo de grupo.

### Parar a leitura {#notifications-stop}

**Notificações** > **Parar a leitura** define o que interrompe a leitura de uma notificação:

- **Agite para parar**: agite o celular. **Intensidade de agitação**: **Suave**, **Médio**, o padrão, ou **Forte**.
- **Acenar para parar**: mova uma mão sobre o sensor de proximidade. **Modo bolso**, ativado por padrão, impede que um sensor que está coberto quando a leitura começa, como em um bolso, interrompa a leitura.
- **Pressionar as duas teclas de volume**
- **Parar ao dispensar**: interrompe a notificação quando você a dispensa. **Também quando dispensada em um relógio**, ativado por padrão, também a interrompe quando você a dispensa em um relógio conectado.
- **Parar quando o app remover a notificação**

Todos, exceto **Modo bolso** e **Também quando dispensada em um relógio**, vêm desativados por padrão. **Parar ao dispensar** e **Parar quando o app remover a notificação** exigem acesso às notificações. Estes ajustes também valem enquanto um resumo é lido.

### Resumo e hora {#notifications-summary}

**Notificações** > **Resumo e hora** lê as notificações do painel de notificações e diz a hora em um intervalo. Em **Resumo**:

- **Ativar acesso às notificações**: os resumos exigem esse acesso. Mostrado apenas enquanto o SandFly não tem acesso às notificações.
- **Ler as notificações agora**: lê as notificações do painel de notificações. Exige que o SandFly esteja ativado.
- **Ler notificações todos os dias**: lê as notificações todos os dias em **Hora**, 08:00 por padrão.
- **Ler notificações da tela de bloqueio quando a tela é ligada**: quando a tela é ligada com o celular bloqueado, lê as notificações que a tela de bloqueio mostra, uma vez, na ordem do painel de notificações, depois do anúncio de tela ligada. Cada uma é lida como app, título e texto. As notificações em andamento ficam de fora, e **Apps**, **Palavras e substituições**, **Tipos de notificações** e **Regras** se aplicam. Só é lido o que os ajustes da tela de bloqueio do Android mostram: nada quando a tela de bloqueio não mostra notificações, nenhuma notificação silenciosa quando ela as oculta, e apenas o app de uma notificação cujo conteúdo ela oculta, como **Leitura de notificações privadas** define. Nada é lido quando não há notificações ou quando o celular é desbloqueado antes. Um toque, um gesto, o desbloqueio do celular ou o desligamento da tela interrompe a leitura. Desativado por padrão.
- **O mais novo primeiro**: lê primeiro a notificação mais nova. Desativado por padrão.
- **Seu nome**: um nome para a saudação do início, como "Bom dia. Sam."
- **Pausa entre notificações**: de **Desativado**, o padrão, a 5 segundos.

Um resumo começa com uma saudação e o número de notificações, como "Você tem 5 notificações.", e lê cada notificação como app, título e texto. Resumos de grupo e notificações em andamento ficam de fora. **Apps**, **Palavras e substituições**, **Tipos de notificações** e **Regras** se aplicam, e as notificações que eles omitem não são contadas.

Em **Anúncios de horário**:

- **Falar a hora a cada**: **Desativado**, o padrão, 15 minutos, 30 minutos, 1 hora ou 3 horas.
- **Ativar Alarmes e lembretes**: abre o ajuste do Android que permite ao SandFly dizer a hora exatamente no horário. Sem ele, o Android pode atrasar os anúncios. Mostrado apenas enquanto **Falar a hora a cada** não está em **Desativado** e o ajuste está desativado. O SandFly também abre esse ajuste do Android quando você escolhe um intervalo para **Falar a hora a cada** ou ativa **Ler notificações todos os dias**, a menos que ele já esteja ativado.
- **Formato de hora**: o que o SandFly diz, com os marcadores de posição `{time}`, `{date}` e `{battery}`, a porcentagem da bateria. O padrão é "São {time}".
- **Voz**: **Voz das notificações**, o padrão, **Voz do SandFly** ou um perfil de voz.
- **Horas tranquilas**: a hora não é dita nos intervalos de **Início** até **Fim**, 22:00 e 07:00 por padrão. **Fim** pode ser anterior a **Início**, para um período que passa da meia-noite. A hora ainda é dita em **Fim**. Os comandos que dizem a hora não são afetados. Desativado por padrão.

Os resumos são lidos na voz das notificações.

Para que o nível da bateria seja dito em um intervalo, consulte **Verbosidade** > **Nível da bateria** em [](#verbosity-announcements).

### Histórico {#notifications-history}

**Notificações** > **Histórico de notificações** lista as últimas 100 notificações que chegaram desde que o SandFly iniciou, com a hora em que cada uma chegou, se foi lida, por que não foi, como "Não lida: Não perturbe", e o que o SandFly disse. O histórico fica guardado apenas na memória.

- **Salvar histórico de notificações**: ativado por padrão.
- **Limpar o histórico**: exclui todas as notificações do histórico, depois que você confirma quando há mais de uma.

Selecione uma notificação para ver estas ações, mostradas com o nome do app dela, como Chat:

- **Não ler Chat**: define o app como **Não ler**.
- **Leia apenas o nome de Chat**: define o app como **Somente nome do app**.
- **Ler Chat primeiro**: define o app como **Ler primeiro**.
- **Não leia notificações como esta**: adiciona a **Não ler notificações que contêm** uma expressão regular que corresponde a notificações como ela.
- **Copiar**: copia o título e o texto dela.

Para abrir o histórico a partir das configurações rápidas do sistema, adicione o bloco **Histórico de notificações**. Enquanto o celular está bloqueado, o bloco abre o histórico depois que você o desbloqueia.

### Testar os ajustes {#notifications-test}

**Notificações** > **Enviar uma notificação de teste** publica uma notificação de teste do SandFly depois de 5 segundos, para que você possa desligar a tela ou abrir outro app antes. O SandFly a lê com os seus ajustes de notificações. O SandFly precisa de permissão para mostrar notificações.

### Automação {#notifications-automation}

Apps de automação, como o Tasker ou o MacroDroid, podem controlar a leitura de notificações com transmissões (broadcasts) enviadas ao SandFly. Ative antes **Notificações** > **Permitir apps de automação**; ele vem desativado por padrão, pois qualquer app pode enviá-las. **Notificações** > **Automação** lista as ações, cada uma com a ação de transmissão dela: o nome do pacote do SandFly seguido de uma ação como `.action.READ_NOTIFICATIONS`. Selecione uma ação para copiar a ação de transmissão dela:

- **Ativar a leitura de notificações**
- **Desativar a leitura de notificações**
- **Ativar ou desativar a leitura de notificações**
- **Interromper a leitura da notificação**
- **Ler notificações**

### Lista de notificações do SandFly {#notifications-list}

Com **Notificações** > **Usar a lista de notificações do SandFly** ativado, o comando **Notificações** abre uma lista do SandFly em vez do painel de notificações do sistema. Em alguns celulares, como os Samsung com muitas notificações, o painel do sistema é redesenhado com tanta frequência que percorrê-lo fica lento. Vem desativado por padrão e exige acesso às notificações.

Na lista:

- Toque duas vezes em uma notificação para abri-la.
- Um grupo é um só item. Toque duas vezes nele para mostrar as notificações dele.
- Cada notificação tem as suas ações e, onde o app oferece, um campo de resposta com **Enviar**.
- As notificações de mídia mostram **Reproduzindo** ou **Pausado**, com **Faixa anterior**, **Reproduzir** ou **Pausar**, e **Próxima faixa**.
- Uma notificação sem texto, como uma notificação do clima com layout próprio, é lida com o texto do layout dela, ou então com o subtexto, o texto de informação ou o texto de resumo.
- As notificações sem título e sem texto, que seriam lidas apenas como o nome do app e a hora, não são listadas. As notificações de mídia são listadas.
- As notificações que o painel do sistema oculta não são listadas: as de apps suspensos, as que o modo Não perturbe oculta e, em celulares Xiaomi, as notificações de serviços em primeiro plano de apps de sistema da Xiaomi, como o Mi Connect.
- Um texto com mais de cerca de 160 caracteres é cortado. A ação **Mostrar tudo** lê o texto inteiro, e **Mostrar menos** o corta de novo.
- **Dispensar** remove uma notificação, e **Limpar tudo** remove todas as que podem ser removidas.
- **Configurações rápidas** abre as configurações rápidas.

Enquanto o celular está bloqueado, o comando **Notificações** abre o painel do sistema, que oculta o que você escolheu ocultar na tela de bloqueio. O comando **Painel de notificações do sistema** sempre abre o painel do sistema. A lista do SandFly abre como uma tela própria, então o app em primeiro plano fica em pausa. Alguns apps encerram o que estão fazendo quando ficam em pausa: o pareamento da depuração sem fio nos Ajustes falha quando o código de pareamento é digitado a partir da lista do SandFly. Use **Painel de notificações do sistema** nesses casos.

Ajustes da lista:

- **Listar notificações da mais recente para a mais antiga, sem grupos**: cada notificação é um item próprio, da mais nova para a mais antiga, lida como app, hora, título e texto. Desativado por padrão.
- **Deixar os players de mídia fora da lista de notificações**: omite as notificações de reprodutores de mídia. A contagem de notificações lida quando a tela liga também as omite. Desativado por padrão.
- **Detalhes da notificação**: quais partes de uma notificação a lista lê e em que ordem: **Título**, **Texto**, **Nome do app**, **Hora** e **Reproduzindo ou pausado**. Cada parte é uma caixa de seleção, todas marcadas por padrão, e tem as ações **Mover para cima**, **Mover para baixo**, **Mover para o início**, **Mover para o fim** e **Mover antes de…**.

#### Conteúdo sensível das notificações {#notifications-sensitive}

A partir do Android 15, o Android oculta, dos apps com acesso às notificações, o texto das notificações que ele considera sensíveis, como as notificações com um código de login. Uma notificação assim tem o nome do app como título e o texto "Conteúdo sensível da notificação oculto".

O SandFly lista o texto inteiro dessas notificações a partir do que o Android informa aos leitores de tela quando uma notificação chega. Isso não funciona para uma notificação que chegou enquanto o celular estava bloqueado, ou enquanto o SandFly estava desativado.

**Notificações** > **Mostrar conteúdo sensível das notificações** permite que o SandFly receba o texto inteiro de todas as notificações. Ativá-lo permite a operação do app por meio do Shizuku; consulte [](#updates-shizuku). Sem o Shizuku, execute com o adb o comando que o ajuste mostra e depois abra os ajustes de **Notificações** de novo; o menu de ações do ajuste tem **Copiar comando**. O ajuste fica ativado enquanto o Android o permite e não pode ser desativado no SandFly. Ele não é mostrado antes do Android 15.

### Notificações que o Android não anuncia {#notifications-not-announced}

O Android informa os leitores de tela sobre uma notificação nova apenas quando ela alerta. Uma notificação que o modo Não perturbe retém, ou uma atualização que um app publica sem alertar de novo, como um app de campainha que substitui o último alerta de movimento, não é anunciada. Quando o SandFly tem acesso às notificações, ele também recebe essas notificações e as lê como os ajustes de notificações definem, então **Quando ler** > **Não perturbe** também se aplica a elas. As notificações de progresso e as em andamento ficam de fora.

Enquanto o celular está bloqueado, o Android entrega aos leitores de tela apenas a versão pública de uma notificação privada, que muitos apps não têm. Com acesso às notificações, o SandFly lê a notificação inteira, conforme os ajustes de notificações definem, como **Leitura de notificações privadas** e **Apenas o nome do app quando o telefone está bloqueado**.

### Outros comportamentos das notificações {#notifications-other}

- Os toasts, as mensagens curtas que os apps mostram na parte de baixo da tela, são lidos enquanto o modo Não perturbe está ativado. Os ajustes do modo Não perturbe se aplicam apenas às notificações.
- Na tela de bloqueio e no painel de notificações, o SandFly não diz "recolhido" para cada notificação. Ele diz "expandido" quando você expande uma notificação.
- Em celulares que mostram o painel de notificações quando chega uma notificação em destaque, como os celulares Vivo, o SandFly não diz o nome do painel nos 3 segundos depois que uma notificação chega, a menos que você tenha tocado na tela, pressionado uma tecla, usado um mostrador braille ou dado um comando de voz depois dela.
- Você pode dispensar os avisos do SandFly, como os sobre uma atualização ou gestos alterados, também na tela de bloqueio. As notificações de pausa do SandFly e de download de um modelo no dispositivo permanecem enquanto essas operações continuam.
- Em relógios Samsung, o SandFly lê um cartão de notificação como app e título, depois a mensagem, depois a hora, também onde a etiqueta do cartão omite a mensagem. Consulte [](#devices).
- Para que as notificações sejam traduzidas, consulte [](#translation).
