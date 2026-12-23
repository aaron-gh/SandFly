## NVDA Remote {#nvda-remote}

O NVDA Remote conecta o SandFly ao NVDA em um computador com Windows por meio de um servidor de retransmissão do NVDA Remote, do mesmo modo que o Acesso Remoto do NVDA e o complemento NVDA Remote. O NVDA no computador pode controlar o telefone, ou o telefone pode controlar o computador. Os ajustes ficam em **NVDA Remote**, nos ajustes principais do SandFly. Os relógios não têm o NVDA Remote.

O NVDA Remote funciona entre este telefone e o NVDA. Ele não conecta dois telefones; para isso, consulte [](#pro-remote).

### Conectar a um computador {#nvda-remote-connect}

1. No computador, conecte o Acesso Remoto do NVDA ou o complemento NVDA Remote a um servidor de retransmissão com uma chave. Para controlar o telefone a partir do computador, escolha o modo que controla outro computador. Para controlar o computador a partir do telefone, escolha o modo que permite que o computador seja controlado.
2. No telefone, vá para **NVDA Remote**.
3. Defina **Servidor de retransmissão** e **Porta** com o servidor e a porta que o NVDA usa.
4. Defina **Chave do canal** com a chave que o NVDA usa.
5. Defina **Modo** como **O computador controla este telefone** ou **Este telefone controla o computador**.
6. Escolha **Conectar**.

O SandFly diz "Conectando ao NVDA Remote" e depois "Conectado ao NVDA Remote" quando está no canal, e "Computador conectado" quando o NVDA no outro modo está no canal. Quando o NVDA sai do canal, o SandFly diz "Computador desconectado". Sem uma chave de canal, o SandFly diz "Nenhuma chave de canal. Defina uma nas configurações do NVDA Remote" e não se conecta.

Enquanto o NVDA Remote está em execução, uma notificação mostra o estado dele, com **Desconectar**. Para encerrar a sessão, escolha **Desconectar** na notificação ou em **NVDA Remote**.

Um computador que executa o próprio servidor no NVDA funciona do mesmo modo: defina **Servidor de retransmissão** como o endereço do computador e **Porta** como a porta do servidor dele.

Quando o servidor de retransmissão envia uma mensagem, o SandFly a fala depois de "Mensagem do servidor", uma vez para cada mensagem nova desse servidor, ou a cada vez que o servidor marca a mensagem para ser mostrada sempre.

Os comandos **Conectar ou desconectar o NVDA Remote** e **Alternar a entrada do NVDA Remote entre o telefone e o computador** ficam na categoria **SandFly** em **Comandos**. Eles não têm gestos nem teclas por padrão. Consulte [](#commands).

### Ajustes do NVDA Remote {#nvda-remote-settings}

- **Conectar**: conecta com os ajustes abaixo. Enquanto o NVDA Remote está em execução, ele vira **Desconectar**.
- **Servidor de retransmissão**: o nome do host ou o endereço do servidor de retransmissão. O padrão é `nvdaremote.com`.
- **Porta**: a porta do servidor de retransmissão. O padrão é 6837.
- **Chave do canal**: a chave do canal, a mesma do NVDA. A chave fica guardada somente neste telefone: os ajustes exportados, a sincronização de ajustes e os perfis de ajustes não a incluem.
- **Modo**: **O computador controla este telefone** ou **Este telefone controla o computador**. O padrão é **O computador controla este telefone**.
- **Conectar quando o SandFly iniciar**: conecta quando o SandFly inicia, com uma chave de canal definida. Desativado por padrão.

As mudanças valem na próxima vez em que o NVDA Remote se conectar.

### Segurança {#nvda-remote-security}

O SandFly se conecta ao servidor de retransmissão com TLS. Quando o Android confia no certificado do servidor para o nome dele, o SandFly se conecta. Caso contrário, o SandFly não envia nada e mostra **Certificado não confiável** com a impressão digital SHA-256 do certificado. **Confiar e conectar** guarda a impressão digital para esse servidor e essa porta e se conecta. As conexões seguintes a esse servidor se conectam enquanto o certificado dele tiver a mesma impressão digital; um certificado diferente mostra a caixa de diálogo de novo.

O servidor de retransmissão lê o que repassa: a fala, as teclas e o texto da área de transferência chegam a ele como texto simples. Use um servidor de retransmissão em que você confia.

Quando a conexão cai, o SandFly diz "Conexão com o NVDA Remote perdida. Reconectando" e se conecta de novo: depois de até 1 segundo no início, com esperas mais longas de até 5 minutos, e na hora quando o telefone muda de rede. Um erro do servidor de retransmissão encerra a sessão, e o SandFly diz "NVDA Remote desconectado. Erro do servidor" com o erro. Um erro que outro cliente envia pelo servidor não a encerra.

### O computador controla este telefone {#nvda-remote-controlled}

Quando o NVDA envia as teclas dele ao telefone, cada tecla funciona como uma tecla de um teclado no telefone. Os atalhos de teclado do SandFly funcionam com o mapa de teclas escolhido em **Atalhos do teclado**. As teclas que o SandFly não usa vão para o campo de edição que tem o foco de entrada:

- No Android 13 e posterior, todas as teclas, exceto Escape, vão para o campo de edição; assim, as setas, Backspace, Delete, Enter e atalhos como Ctrl+A funcionam ali.
- No Android 12 e anterior, somente caracteres, Backspace, Delete e Enter funcionam no campo de edição.
- Fora de um campo de edição, Enter ativa o item com o foco do SandFly.

As teclas que o SandFly não usa voltam e vão para a tela inicial como em um teclado conectado ao telefone:

- Escape e Windows+Backspace voltam.
- Alt+Escape e Windows+Enter vão para a tela inicial.
- No Android 13 e posterior, um app que recebe teclas sem um campo de edição, como um terminal, recebe Escape em vez disso.

Os caracteres são digitados como em um teclado dos EUA.

O que o SandFly fala é enviado ao NVDA, que o fala com a voz dele. O SandFly continua falando também no telefone. O texto da área de transferência que o NVDA envia substitui a área de transferência do telefone, e o SandFly diz "Área de transferência definida a partir do computador".

As teclas do NVDA executam somente alguns comandos do SandFly. Um comando conta como executado pelo NVDA quando uma tecla do NVDA o executa, ou quando ele é executado até 2 segundos depois de uma tecla do NVDA e ninguém tocou no telefone nem usou os teclados dele desde então, como um item de menu ativado com Enter. O NVDA pode executar:

- Os comandos das categorias **Navegação**, **Configuração de navegação**, **Navegação por objetos**, **Revisão de tela**, **Deslizes no item**, **Ativação**, **Rolagem**, **Navegar por texto**, **Navegar por elemento**, **Tabelas**, **Web**, **Leitura**, **Edição de texto**, **Ações do sistema**, **Mídia e volume** e **Notificações**, exceto os comandos delas que alteram ajustes, adicionam etiquetas, traduzem, gravam áudio, iniciam comandos de voz, bloqueiam a tela, reiniciam ou desligam o telefone, ou abrem o botão de acessibilidade, a ampliação ou a inversão de cores.
- **Pausar ou retomar a fala**.

Todos os outros comandos são recusados, e o SandFly diz "Indisponível pelo NVDA Remote": os comandos que alteram os ajustes do SandFly, scripts, macros, menus personalizados, gestos, ajustes e perfis de voz, blocos de Configurações rápidas, atalhos de apps e outros comandos que usam o Shizuku, descrições, braille, comandos de desenvolvedor, pausar e desativar o SandFly, e os comandos do NVDA Remote. Os scripts não recebem teclas do NVDA.

### Este telefone controla o computador {#nvda-remote-controls}

Quando o computador está no canal, a entrada vai para o computador. As teclas dos teclados conectados ao telefone vão para o NVDA como as teclas de um teclado do Windows; por isso, os comandos de teclado do NVDA funcionam, com a tecla NVDA definida no computador. As teclas do próprio telefone, como as teclas de volume, Voltar, Página inicial e o botão de ligar, ficam no telefone.

Estes comandos, vindos de gestos, de teclas ou de mostradores braille, enviam teclas ao computador:

| Comando | Teclas |
| --- | --- |
| **Próximo item** | Seta para baixo |
| **Item anterior** | Seta para cima |
| **Próximo pela configuração de navegação** | Seta para a direita |
| **Anterior pela configuração de navegação** | Seta para a esquerda |
| **Próximo contêiner** | Tab |
| **Contêiner anterior** | Shift+Tab |
| **Ativar** | Enter |
| **Tocar e segurar** | Aplicativos |
| **Voltar** | Escape |
| **Página inicial** | Windows |
| **Rolar para a frente** | Page Down |
| **Rolar para trás** | Page Up |
| **Focar no primeiro item na tela** | Ctrl+Home |
| **Focar no último item na tela** | Ctrl+End |
| **Pausar ou retomar a fala** | Ctrl |

Os outros comandos são executados no telefone, assim como os comandos que scripts e macros executam.

O que o NVDA fala, o SandFly fala. Onde o NVDA muda o idioma, o SandFly fala essa parte nesse idioma, quando o mecanismo de conversão de texto em fala tem uma voz para ele. O texto que o NVDA soletra é soletrado um caractere por vez. Os bipes do NVDA, como os das barras de progresso, tocam no telefone.

**Alternar a entrada do NVDA Remote entre o telefone e o computador** mantém as teclas e os gestos no telefone ou volta a enviá-los ao computador, e o SandFly diz "Entrada no telefone" ou "Entrada no computador". As teclas mantidas pressionadas no computador são soltas quando a entrada passa para o telefone. O atalho de teclado de um comando do NVDA Remote permanece no telefone, e a tecla do SandFly também, quando um desses atalhos a usa. No outro modo, o comando diz "Disponível apenas enquanto este telefone controla um computador".

### Limitações {#nvda-remote-limitations}

- O NVDA Remote e o controle remoto do SandFly Pro não funcionam ao mesmo tempo. Durante o controle remoto, o NVDA Remote não se conecta, e o SandFly diz "Indisponível enquanto o controle remoto está em execução". Quando o controle remoto começa, o NVDA Remote se desconecta.
- O braille não é enviado: o texto do mostrador braille do NVDA não chega ao telefone, e o do SandFly não chega ao NVDA.
- Os sons e as vibrações do SandFly não são enviados ao NVDA. Os arquivos de som do NVDA, como o som do modo de navegação, não tocam no telefone.
- Os toques na tela do telefone não são enviados ao computador.
- Pausar a fala no computador interrompe a fala no telefone.
- Ctrl+Alt+Delete pelo NVDA não faz nada no telefone.
- O telefone não executa um servidor de retransmissão por conta própria.
