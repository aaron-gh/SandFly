## Atualizações, Shizuku e root {#updates}

O SandFly se atualiza a partir das compilações do SandFly em sandfly.dev ou, quando sandfly.dev não pode ser acessado, a partir das versões do SandFly no GitHub. As configurações de atualização ficam em **Atualizações e instalação**.

Alguns recursos precisam de permissões que o Android concede somente pelo adb, o Android Debug Bridge. O SandFly pode obtê-las pelo Shizuku, ou por root em um dispositivo com root. A configuração de root fica em **Shizuku e root**.

### Versões estáveis e versões de desenvolvimento {#updates-channels}

O SandFly é publicado em dois tipos de compilação:

- Versões estáveis, identificadas pelo número da versão, como SandFly 0.6.0. Elas estão na [página de versões do SandFly](https://github.com/aaron-gh/SandFly/releases).
- Versões de desenvolvimento, compiladas a cada alteração no SandFly. Elas recebem as alterações antes das versões estáveis e são menos testadas.

Cada compilação tem um número de compilação, que aumenta a cada alteração. **Atualizações e instalação** > **Verificar atualizações** mostra a versão e o número de compilação do SandFly instalado, como "Versão 0.6.1, compilação 1234".

Por padrão, o SandFly oferece apenas versões estáveis. Para receber também as versões de desenvolvimento, ative **Atualizações e instalação** > **Versões de desenvolvimento**. O SandFly passa então a oferecer a compilação mais nova, seja uma versão de desenvolvimento ou uma versão estável, e verifica atualizações cerca de uma vez por hora, em vez de uma vez por dia.

### Verificar atualizações {#updates-check}

1. Vá para **Atualizações e instalação**.
2. Escolha **Verificar atualizações**.

O SandFly mostra "Verificando atualizações" e depois uma destas opções:

- "SandFly está atualizado".
- Uma caixa de diálogo **A compilação** *número* **do SandFly está disponível**, com as alterações da nova compilação. Para uma versão estável, as alterações são as notas da versão. Para uma versão de desenvolvimento, são as alterações desde a compilação instalada. Escolha **Instalar** para instalá-la ou **Cancelar**.
- "Não foi possível verificar atualizações", quando nem sandfly.dev nem o GitHub podem ser acessados. Tente de novo mais tarde.

Enquanto uma nova versão de desenvolvimento está sendo publicada, a verificação espera por ela e tenta de novo, por até um minuto.

### Verificações automáticas de atualização {#updates-automatic}

**Atualizações e instalação** > **Verificar atualizações automaticamente** vem ativado por padrão. Enquanto o SandFly está ativado, ele procura uma nova compilação 30 segundos depois de iniciar e depois uma vez por dia, ou uma vez por hora com **Versões de desenvolvimento** ativado. Quando há uma nova compilação, o SandFly mostra a notificação **Atualização do SandFly disponível**, com as alterações. Cada compilação é anunciada uma vez.

A notificação precisa da permissão para o SandFly mostrar notificações. Se as notificações estiverem desativadas para o SandFly, a compilação é anunciada quando elas forem ativadas.

Desative **Verificar atualizações automaticamente** para verificar somente com **Verificar atualizações**.

### Instalar atualizações automaticamente {#updates-auto-install}

**Atualizações e instalação** > **Instalar atualizações automaticamente** baixa e instala novas compilações sem a notificação **Atualização do SandFly disponível**. Vem desativado por padrão. Enquanto o SandFly está ativado, ele verifica se há uma nova compilação no máximo uma vez por hora, quando o dispositivo está carregando e ocioso, com a tela desligada e em uma rede sem limite de uso, como o Wi-Fi, e a instala enquanto a tela continua desligada. **Versões de desenvolvimento** vale como nas outras verificações.

Uma compilação é instalada desse modo somente quando o Android a instala sem a solicitação de instalação: no Android 12 e posteriores, depois que o SandFly instalou uma das próprias atualizações, ou com o Shizuku em execução. Caso contrário, o SandFly mostra a notificação **Atualização do SandFly disponível**, como depois de uma verificação automática.

### Instalar uma atualização {#updates-install}

1. Toque na notificação **Atualização do SandFly disponível** ou escolha **Instalar** na caixa de diálogo de **Verificar atualizações**.
2. Na primeira vez, o Android abre a configuração que permite ao SandFly instalar apps, e o SandFly mostra "Permita que o SandFly instale apps e tente atualizar novamente". Ative a configuração, volte e repita o passo 1.
3. O SandFly mostra "Baixando atualização" e o progresso do download em uma notificação: a porcentagem e, depois de alguns segundos, o tempo restante, como "40%, 1 minuto e 20 segundos restantes".
4. Quando o download termina, a solicitação de instalação do Android abre. Escolha **Atualizar** ou **Instalar**. No Android 12 e posteriores, depois que o SandFly instalou uma das próprias atualizações, as atualizações seguintes são instaladas sem a solicitação.

Com o Shizuku em execução e permitindo o SandFly, o SandFly instala a atualização pelo Shizuku, sem as etapas 2 e 4. Isso também funciona onde o Android se recusa a instalar ou atualizar apps de desenvolvedores não verificados. Se a instalação pelo Shizuku falhar, o SandFly instala como acima.

O SandFly reinicia com a nova compilação, com as mesmas configurações. Se a solicitação de instalação não abrir, como quando a tela desligou durante o download, toque na notificação **Atualização do SandFly baixada**. A notificação some depois de 10 minutos.

O SandFly baixa de dl.sandfly.dev o APK para o processador do dispositivo e o confere com a soma de verificação SHA-256 que sandfly.dev lista; um download que não corresponde é excluído. Quando sandfly.dev não tem APK para o dispositivo, o SandFly baixa do GitHub o APK que funciona em todos os dispositivos. O SandFly instala apenas compilações do SandFly assinadas com a chave do SandFly. Se o arquivo baixado for outra coisa, o SandFly mostra "O arquivo baixado não é uma versão deste app, por isso não foi instalado". Quando a conexão cai, o SandFly tenta de novo até cinco vezes e continua o download de onde parou. Se o download ainda assim falhar, o SandFly mostra "Não foi possível baixar a atualização". Instalar a mesma compilação de novo, antes de o SandFly reiniciar, continua o download.

Uma compilação do SandFly que você mesmo compila é assinada com outra chave. O Android não instala uma versão do SandFly por cima dela, nem o contrário. Desinstale uma antes de instalar a outra.

Em um relógio, veja [](#devices-watch-updates).

### Aparecer como instalado pelo Google Play {#updates-play-installer}

Alguns apps, como certos apps de bancos, desativam serviços de acessibilidade que o Android registra como instalados de qualquer lugar que não seja o Google Play. **Atualizações e instalação** > **Aparecer como instalado pelo Google Play** faz o Android registrar o Google Play como o instalador do SandFly, para que esses apps mantenham o SandFly ativado. A configuração vem desativada por padrão e precisa do Shizuku ou de root. Ela fica ativada quando o Android registra o Google Play como instalador, como depois de uma instalação a partir de [sandfly.dev/install](https://sandfly.dev/install) com **Aparecer como instalado pelo Google Play** selecionado.

Quando você ativa a configuração, o SandFly instala o próprio APK de novo pelo Shizuku, indicando o Google Play como instalador. O SandFly reinicia durante a instalação, e por isso a fala para por um momento. O app e as configurações dele continuam iguais. Muda apenas o que os outros apps são informados sobre o instalador. Um app ainda pode descobrir de outras maneiras que o SandFly não foi instalado pelo Google Play.

Enquanto a configuração está ativada:

- O SandFly instala as atualizações pelo Shizuku, para que o Google Play continue sendo o instalador registrado. Se isso falhar, o SandFly instala a atualização com a solicitação de instalação do Android.
- Se algo registrar outro instalador, como uma atualização instalada enquanto o Shizuku não estava em execução, o SandFly registra o Google Play de novo na próxima vez que o Shizuku permitir o SandFly. Até lá, a configuração mostra "Ativado, mas o Google Play ainda não está registrado como instalador. O SandFly define isso quando o Shizuku está disponível."
- Em alguns telefones, o Android registra outro instalador mesmo depois de o SandFly se reinstalar pelo Shizuku. A configuração mostra então "Ativado, mas o Android não registrou o Google Play como instalador quando o SandFly se reinstalou pelo Shizuku." O SandFly tenta de novo com a próxima compilação.

Desativar a configuração registra o instalador que o SandFly tinha antes.

Sem o Shizuku, a configuração não pode mudar o instalador. A ação **Copiar comando** dela copia um comando do adb que faz o mesmo a partir de um computador, na pasta que contém `sandfly.apk`:

```
adb install -r -i com.android.vending sandfly.apk
```

Para registrar o instalador como uma instalação normal de novo, execute `adb install -r sandfly.apk`.

### Shizuku {#updates-shizuku}

O [Shizuku](https://shizuku.rikka.app) é um app que executa comandos para outros apps com as permissões do adb. Com o Shizuku em execução e permitindo o SandFly, o SandFly concede a si mesmo permissões que o Android dá somente pelo adb e executa comandos que só o adb pode executar. O SandFly precisa do Shizuku na versão 11 ou posterior. O Shizuku 13.6.0 não consegue iniciar o serviço do SandFly em alguns celulares MediaTek e Transsion, e o SandFly então diz "O Shizuku não conseguiu iniciar o serviço do SandFly"; o Shizuku 13.5.4 funciona neles.

#### Configurar o Shizuku {#updates-shizuku-setup}

1. Instale o Shizuku e inicie-o, como o app Shizuku descreve. No Android 11 e posteriores, o Shizuku pode iniciar com a depuração sem fio, sem um computador. Em um dispositivo com root, o Shizuku também pode iniciar com root.
2. Ative o SandFly, se ele estiver desativado.
3. Quando o Shizuku está em execução enquanto o SandFly está ativado, o Shizuku mostra uma caixa de diálogo para permitir o SandFly. Escolha permitir.

O SandFly pede acesso ao Shizuku por conta própria apenas uma vez. Depois disso, a caixa de diálogo do Shizuku abre quando você ativa um recurso que precisa do Shizuku. Se você escolheu negar o SandFly e não perguntar de novo, permita o SandFly no app Shizuku.

O Shizuku iniciado com a depuração sem fio ou com o adb para quando o dispositivo reinicia. Inicie-o de novo no app Shizuku.

#### Recursos que usam Shizuku ou root {#updates-shizuku-features}

Sem o Shizuku ou root, estes recursos ficam indisponíveis ou funcionam de modo limitado, como descrito nos capítulos deles:

- **Toque** > **Corrigir exploração de toque travada**, ativado por padrão, precisa da permissão DUMP para corrigir a exploração por toque quando o Android deixa um toque pressionado. Sem ela, o SandFly diz apenas que a exploração por toque pode estar travada. Veja [](#touch).
- **Saída de áudio** > **Alto-falante quando longe do ouvido** precisa de permissão para gerenciar chamadas. Exige o Android 12 ou posterior. Veja [](#sound).
- **Saída de áudio** > **Redefinir o áudio de acessibilidade após chamadas** funciona somente pelo Shizuku ou root. Exige o Android 13 ou posterior. Veja [](#sound).
- **Teclas de volume** > **Atalhos das teclas de volume com a tela desligada** funciona somente pelo Shizuku, não por root. Veja [](#buttons).
- **Visão geral** > **Usar a visão geral do SandFly** lê os apps recentes do sistema e fecha apps, pelo Shizuku ou root. Sem eles, a visão geral do SandFly, **App anterior** e **Próximo app** usam os apps que vieram para o primeiro plano desde que o SandFly iniciou. Alt+Tab e abrir apps em tela dividida também precisam do Shizuku ou de root. Veja [](#display).
- Os interruptores do painel de configurações rápidas do SandFly, como Wi-Fi, Bluetooth, dados móveis e modo avião, e os controles dele de brilho, giro automático, luz noturna, escurecimento extra, cor e tamanho da tela. Sem o Shizuku ou root, alguns interruptores abrem as configurações do sistema. Veja [](#display).
- O histórico da área de transferência só adiciona textos copiados em outros apps pelo Shizuku ou root, com **Adicionar cópias de outros apps** em **Configurações** do histórico. Veja [](#typing).
- O Gboard toca o próprio feedback das teclas, como **Vibrar ao pressionar teclas**, enquanto você explora as teclas dele somente pelo Shizuku ou root. Veja [](#typing).
- Comandos que executam o atalho de acessibilidade de outro serviço de acessibilidade. Um serviço de acessibilidade que não usa o botão de acessibilidade, como o TalkBack, é ativado e desativado sem o Shizuku quando o SandFly tem a permissão para alterar configurações seguras. Veja [](#commands).
- Os comandos **Blocos de apps** e **Blocos do sistema**, e **Adicionar bloco do sistema** nas configurações do painel de configurações rápidas. Sem o Shizuku ou root, um bloco só funciona se estiver nas configurações rápidas do sistema, e **Adicionar bloco do sistema** procura os blocos nas configurações rápidas do sistema. Veja [](#commands-categories) e [](#display-quick-settings).
- Os atalhos de apps que um app adiciona enquanto está em execução, e os atalhos que só o app da tela inicial pode abrir, são listados somente pelo Shizuku ou root. Veja [](#gestures-app-shortcuts).
- Scripts e macros que pressionam teclas ou digitam texto onde não há campo de texto, e etapas de macros que alteram os controles de configurações rápidas listados acima. Veja [](#scripts) e [](#macros).
- **Notificações** > **Mostrar conteúdo sensível das notificações**. Exige o Android 15 ou posterior. Veja [](#notifications-sensitive).
- **Digitação** > **Falar teclas de senha sem fones de ouvido** precisa da permissão para alterar configurações seguras. Veja [](#typing-password-keys).
- Os comandos **Reiniciar o telefone** e **Desligar o telefone**. Sem o Shizuku ou root, eles abrem o menu de energia. Veja [](#commands-categories).
- O modo toque do controle remoto do SandFly Pro envia toques à tela do telefone controlado, com todo o áudio dele e o microfone, somente com o Shizuku ou root nesse telefone. Veja [](#pro-remote).
- O agente do SandFly Pro digita em apps sem campo de texto e pressiona teclas diferentes de Voltar, Início e Enter somente pelo Shizuku. Veja [](#pro-agent-limits).
- **Atualizações e instalação** > **Aparecer como instalado pelo Google Play**. Veja [](#updates-play-installer).
- **Configurações do desenvolvedor** > **Compilar com perfil ART**. Veja [](#help-developer).

Quando o SandFly inicia com o Shizuku ou root permitido, ele concede a si mesmo as permissões de que os recursos que você ativou precisam.

#### Conceder permissões com o adb {#updates-adb}

Sem o Shizuku, uma configuração que precisa de uma permissão do adb mostra o comando do adb na descrição, e a ação **Copiar comando** dela copia o comando para a área de transferência. Execute o comando em um computador com o adb, com o dispositivo conectado e a depuração USB ou a depuração sem fio ativada, e depois volte à configuração.

Os comandos são:

- Para **Corrigir exploração de toque travada**:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
  ```

- Para **Alto-falante quando longe do ouvido**:

  ```
  adb shell appops set io.github.aaron_gh.sandfly MANAGE_ONGOING_CALLS allow
  ```

- Para **Mostrar conteúdo sensível das notificações**:

  ```
  adb shell appops set io.github.aaron_gh.sandfly RECEIVE_SENSITIVE_NOTIFICATIONS allow
  ```

- Para **Falar teclas de senha sem fones de ouvido**, para mover atalhos de acessibilidade do Backtalk de Aaron, veja [](#getting-started-backtalk), e para ativar e desativar serviços de acessibilidade sem o Shizuku:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
  ```

**Redefinir o áudio de acessibilidade após chamadas** não tem permissão que o adb possa conceder. Sem o Shizuku, a configuração mostra um comando do adb que redefine uma vez a saída de áudio de acessibilidade, para quando a fala toca no fone de ouvido do telefone depois de uma chamada. O comando cita o APK instalado, por isso copie-o de novo depois que o SandFly for atualizado.

### Usar root em vez do Shizuku {#updates-root}

Em um dispositivo com root, o SandFly pode executar os comandos dele com root em vez do Shizuku. Ative **Shizuku e root** > **Usar root em vez do Shizuku**. A configuração vem desativada por padrão.

O SandFly então executa os comandos por meio de `su`, como o usuário shell, o usuário que o adb e o Shizuku usam. O gerenciador de root do dispositivo, como Magisk ou KernelSU, mostra uma caixa de diálogo para conceder root ao SandFly. Os recursos que precisam do Shizuku usam root enquanto a configuração está ativada, exceto **Atalhos das teclas de volume com a tela desligada**, que não aparece no modo root. Quando `su` não concede root, a visão geral e a tela dividida dizem "Sem acesso root".

Nota: Se `su` no dispositivo não puder executar comandos como o usuário shell, o SandFly os executa como root. Adicionar ao histórico da área de transferência cópias de outros apps e o interruptor do ponto de acesso não funcionam então.
