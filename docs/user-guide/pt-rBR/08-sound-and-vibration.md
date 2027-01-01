## Som, vibração e saída de áudio {#sound}

O SandFly toca um som e uma vibração para ações e eventos, como mover o foco, ativar um item, rolar e abrir uma janela. **Som e vibração** nas configurações do SandFly ativa e desativa os sons e as vibrações, define o volume e a força deles e guarda os temas sonoros e os sons de controle. **Saída de áudio** define onde a fala e os sons tocam, em que volume, e o que acontece com outros áudios e com as chamadas enquanto o SandFly está ativado.

Para o mecanismo de fala, as vozes, a velocidade da fala, o volume da fala e os efeitos de voz, veja [](#speech). Para as teclas de volume e **Feedback de mudança de volume**, veja [](#buttons).

### Ativar ou desativar os sons {#sound-feedback}

O grupo **Sons** de **Som e vibração** tem estes ajustes:

- **Feedback de som**: toca os sons do SandFly. Ativado por padrão. Com ele desativado, as vibrações continuam tocando.
- **Vol. da resposta falada**: o volume dos sons, de 5 a 100 por cento, em passos de 5. O padrão é 50 por cento. Ative o controle deslizante para digitar uma porcentagem exata.
- **Temas sonoros**: abre os temas sonoros instalados, os sons de controle e o áudio 3D. Veja [](#sound-themes).
- **Sons de caixa de diálogo e popup substituem Mudança de janela**: quando o tema sonoro toca **Caixa de diálogo aberta**, **Popup aberto** ou **Popup fechado** para uma nova janela, o som **Mudança de janela** não toca para ela. A vibração **Mudança de janela** continua. Desativado por padrão. Veja [](#sound-themes-event-sounds).

O comando **Ativar ou desativar o feedback falado (ícones auditivos)**, no grupo de comandos **Fala**, ativa ou desativa o **Feedback de som**. Ele tem um atalho de teclado padrão. Veja [](#appendix-keyboard-shortcuts).

Para desativar um único som e manter os outros, veja [](#sound-individual).

### Alterar a vibração {#sound-vibration}

O grupo **Vibração** de **Som e vibração** tem estes ajustes. Em dispositivos sem vibrador, o grupo não aparece.

- **Feedback de vibração**: toca as vibrações do SandFly. Ativado por padrão. Com ele desativado, os sons continuam tocando.
- **Força de vibração**: a força das vibrações, de 1 a 200 por cento. O padrão é 100 por cento. Ative o controle deslizante para digitar uma porcentagem exata. O ajuste só aparece em dispositivos cujo vibrador pode variar a força.
- **Tipo de vibração**: como as vibrações são tocadas. A lista mostra apenas os tipos que o vibrador pode tocar, e o ajuste fica oculto quando só um tipo está disponível. Até você escolher um tipo, o SandFly usa o primeiro da lista.
  - **Efeitos hápticos**: efeitos compostos, como cliques e toques leves, no Android 11 e posterior, com um vibrador que os aceite.
  - **Pulsos**: vibrações de força variável, em vibradores que podem variar a força.
  - **Liga e desliga**: o vibrador liga e desliga na força máxima. Todos os vibradores podem tocar este tipo.
  - **Clique forte**: cada vibração toca como o clique forte predefinido do Android, no lugar do padrão dela. As vibrações desativadas continuam desativadas. **Força de vibração** não se aplica. No Android 10 e posterior.

Se as vibrações parecerem fracas com **Efeitos hápticos**, escolha **Pulsos** e aumente a **Força de vibração**.

As vibrações do SandFly tocam como vibrações de acessibilidade, então a intensidade da vibração de resposta ao toque nos ajustes do Android também altera a força delas.

O comando **Feedback de vibração**, no grupo de comandos **Fala**, ativa ou desativa o **Feedback de vibração**. Veja [](#commands).

### Sons e vibrações {#sound-events}

Cada som tem uma vibração própria, que toca junto com o som e também toca com o **Feedback de som** desativado. Você pode desativar todos os sons e ainda distinguir as ações pela vibração. Algumas vibrações, como a vibração de anúncio e as vibrações do teclado braille, tocam sem som.

Os sons, com os nomes mostrados em **Sons e vibrações individuais** e na lista de sons de um tema:

| Som | Toca quando |
| --- | --- |
| **Foco em um item** | O foco vai para um item. |
| **Foco em um item acionável** | O foco vai para um item que você pode ativar. |
| **Ações disponíveis** | O foco vai para um item com ações do próprio app, como Responder em uma mensagem de chat. Veja [](#sound-actions-available). |
| **Tocar em uma área vazia** | Seu dedo toca uma parte da tela sem item. |
| **Clique** | Um item é ativado. As teclas dos teclados na tela não tocam som nem vibração de clique. |
| **Toque e pressione** | Um item é tocado e mantido pressionado. |
| **A ação de arrastar foi iniciada**, **O item arrastado foi solto** e **A ação de arrastar foi cancelada** | Um app inicia, solta ou cancela uma ação de arrastar, com **Verbosidade** > **Anunciar arrastar e soltar** definido como **Tocar som** ou **Tocar som e falar**. Só os apps que usam o recurso de arrastar e soltar do Android informam isso, no Android 12L e posterior. Sem vibração embutida. |
| **Rolar** | Uma lista rola. |
| **Progresso alterado** | Uma barra de progresso que o SandFly acompanha, como a que está em foco, avança. O tom sobe com o progresso. Toca no máximo a cada 250 ms. Sem vibração embutida. |
| **Entrar em uma lista** e **Sair de uma lista** | O foco entra em uma lista ou sai dela. |
| **Ação concluída ou fim alcançado** | Uma ação termina ou o foco chega ao fim de uma lista. |
| **Mudança de janela** | Uma nova janela ou tela abre. |
| **Próximo controle de leitura** e **Controle de leitura anterior** | Outro controle de leitura é selecionado. |
| **Gesto de borda inferior**, **Gesto de borda no meio** e **Gesto de borda superior** | As etapas de um gesto de borda. Não existe em relógios. |
| **Ponto de inserção movido** | Mover por caractere, palavra, linha ou parágrafo move o cursor em um campo de texto que você edita. |
| **Avançar para a próxima linha** e **Voltar à linha anterior** | Um deslize move o foco para um item em uma linha abaixo ou acima. |
| **Navegação circular** | Um deslize passa do último item para o primeiro, ou do primeiro item para o último. Veja [](#reading-wrap). |
| **Tarefa do agente iniciada**, **Tarefa do agente concluída**, **Pergunta do agente**, **Agente parado em uma ação sensível** e **Falha na tarefa do agente** | O agente do SandFly Pro. Somente em versões com o SandFly Pro. Veja [](#pro). |
| **Erro de ortografia** | Uma palavra escrita errado. |
| **Link** | Um link em um texto. |
| **Texto formatado** | Texto formatado, como em negrito. |
| **Campo de senha** | O foco vai para um campo de senha. Toca junto com o som de foco. Sem vibração embutida. |
| **Campo obrigatório** | O foco vai para um campo que o app marca como obrigatório, no Android 16 e posterior. Toca junto com o som de foco. Sem vibração embutida. |
| **Emoji** | Depois de um emoji, com **Verbosidade** > **Após nomes de emoji** definido como **Reproduzir um som**. Sem vibração embutida; um tema sonoro pode dar uma a ele. Veja [](#verbosity-emoji). |
| **Tela desativada** e **Tela ativada** | A tela desliga ou liga, em todos os modos de campainha. **Tela desativada** toca com **Verbosidade** > **Tela ligada e desligada** > **Tela desligada** definido como **Tocar som** ou **Tocar som e falar**. **Tela ativada** toca quando a tela liga, antes de o telefone ser desbloqueado. Não existe em relógios. Veja [](#verbosity-screen-on-off). |
| **Desbloquear** | O telefone é desbloqueado, com **Verbosidade** > **Tela ligada e desligada** > **Dispositivo desbloqueado** definido como **Tocar som** ou **Tocar som e falar**. Sem som nem vibração embutidos; um tema sonoro pode dar os dois. Não existe em relógios. |
| **Tela oculta** e **Tela exibida** | A tela é ocultada ou mostrada de novo. Veja [](#display). |
| **Carregando** | Uma descrição ou outro resultado está carregando. |
| **Carregamento do modelo de IA no dispositivo** | O modelo de IA no dispositivo está carregando. |
| **Modo de navegação ativado** e **Modo de navegação desativado** | O modo de navegação é ativado ou desativado, com **Verbosidade** > **Anunciar quando o modo de navegação é ativado ou desativado** definido como **Tocar som** ou **Tocar som e falar**. Veja [](#web). |
| **Teclado aberto** e **Teclado fechado** | Um teclado na tela abre ou fecha, com **Verbosidade** > **Anunciar teclado exibido ou oculto** definido como **Tocar som** ou **Tocar som e falar**. |
| **Notificação do SandFly** | O SandFly publica uma notificação em um canal de notificação sem som. |
| **Notificação dispensada** e **Todas as notificações foram limpas** | Você dispensa uma notificação, ou todas com **Limpar tudo** no painel de notificações. Exige o acesso do SandFly às notificações. As notificações que o app delas ou um toque remove não tocam nada. Sem vibração embutida. |
| **Carga completa** | A bateria está totalmente carregada, com **Verbosidade** > **Anunciar carga completa** definido como **Tocar som** ou **Tocar som e falar**. Veja [](#verbosity-announcements). |
| **Carregamento iniciado** e **Carregamento interrompido** | Um carregador é conectado ou desconectado, com **Verbosidade** > **Anunciar início ou fim do carregamento** definido como **Tocar som** ou **Tocar som e falar**. Sem vibração embutida. Veja [](#verbosity-announcements). |
| **Bateria fraca** | O nível da bateria cai até o aviso de bateria fraca do celular. Sem vibração embutida. |
| **Tarefas rápidas encerradas** | As Tarefas rápidas terminam porque nenhum gesto de Tarefas rápidas foi feito a tempo. Toca com a vibração de clique. Veja [](#gestures-quick-tasks). |
| **Menu circular** | Os itens do menu circular, oito notas. |
| **Linha braille conectada**, **Linha braille desconectada**, **Falha no comando braille**, **Rolagem automática do braille ativada**, **Rolagem automática do braille desativada** e **Teclado em braille calibrado** | Linhas braille e o teclado braille. Veja [](#braille). |
| **Som de controle: botão** a **Som de controle: item de árvore** | Sons de controle, um para cada tipo de controle. Veja [](#sound-control-sounds). |

#### Sons de navegação {#sound-navigation-sounds}

O SandFly não toca nenhum som quando um gesto começa ou termina. Em vez disso, estes sons dão feedback durante a navegação:

- **Próximo controle de leitura** e **Controle de leitura anterior** tocam quando você seleciona outro controle de leitura com um gesto, o menu circular, um atalho de teclado ou o teclado braille.
- Os sons de gesto de borda tocam quando um dedo toca uma borda onde um gesto de borda começa (**Gesto de borda inferior**, um tique grave), quando o gesto chega à primeira etapa (**Gesto de borda no meio**) e quando chega à segunda etapa (**Gesto de borda superior**). Deslizar de volta toca o som da etapa para a qual o dedo volta. Levantar o dedo não toca nada. Para os gestos de borda, veja [](#gestures).
- **Avançar para a próxima linha** toca quando um deslize para a frente move o foco para um item em uma linha abaixo do item com foco, e **Voltar à linha anterior** quando um deslize para trás move o foco para um item em uma linha acima. Cada item de uma lista é uma linha própria. Itens lado a lado, como os ícones de uma tela inicial ou as células de uma tabela, dividem a mesma linha. O som toca junto com o som de foco, e a vibração dele substitui a vibração de foco. Ele não toca quando o foco vai para outra janela.
- **Navegação circular** toca quando um deslize, ou um movimento por título, link ou controle, passa do último item para o primeiro ou do primeiro item para o último, com **Navegação** > **Navegação circular** ativado. Ele toca junto com o som de foco no lugar de **Avançar para a próxima linha**, e a vibração dele substitui a vibração de foco. Ele não toca quando uma página da web dá a volta por conta própria.

#### Som de Ações disponíveis {#sound-actions-available}

O som **Ações disponíveis** toca para um item com ações do próprio app além das padrão, como Responder e Encaminhar em uma mensagem de chat em um app de mensagens. Ativar, tocar e segurar, rolar, expandir e outras ações padrão não contam, então um botão comum não toca o som **Ações disponíveis**. As teclas dos teclados na tela também não contam. As ações ficam no controle de leitura **Ações** e no menu do SandFly.

O som não tem vibração embutida; um tema sonoro pode dar uma a ele.

**Verbosidade** > **Ações disponíveis** define quando ele toca:

- **Tocar som ao focar**: depois do som de foco. O padrão. Uma vibração que o tema dá a ele toca no lugar da vibração de foco.
- **Tocar som depois da fala**: depois que a descrição do item foi falada até o fim. Se você seguir em frente antes disso, ele não toca. Enquanto a fala está desativada ou silenciada por um script, ele toca depois do som de foco.
- **Falar**: o SandFly diz "Ações disponíveis" depois do item, e o som não toca. Veja [](#verbosity-items).
- **Desativado**: nenhum dos dois.

#### Tiques ao rolar {#sound-scroll-ticks}

Enquanto você rola uma lista com dois dedos, o SandFly toca um tique leve para cada item que passa, então um arrasto lento faz tiques lentos e um arrasto rápido faz tiques rápidos. Em listas que não informam os itens delas, um tique toca a cada 48 dp de rolagem. O primeiro tique toca assim que o arrasto chega ao app. O som de rolagem toca junto com os tiques, no máximo a cada 250 ms, e o tom dele sobe do topo da lista até o fim. As rolagens que o próprio SandFly faz tocam somente o som de rolagem.

Enquanto uma mídia toca, as rolagens que nenhum dedo faz não tocam o som de rolagem. Enquanto um app toca outro áudio, como uma mensagem de voz, ou grava pelo microfone fora de uma chamada, as rolagens que o app faz sozinho não tocam o som de rolagem; as rolagens de comandos do SandFly ainda o tocam. Enquanto um botão que iniciou uma gravação é mantido pressionado com um toque duplo e segurar, as rolagens não tocam som.

### Desativar sons e vibrações individuais {#sound-individual}

**Som e vibração** > **Sons e vibrações individuais** tem um interruptor para cada som, em **Sons**, e para cada vibração, em **Vibrações**. Todos os interruptores vêm ativados por padrão. Desativar um som mantém a vibração dele, e desativar uma vibração mantém o som dela. **Feedback de som** e **Feedback de vibração** continuam desativando todos os sons ou todas as vibrações de uma vez.

Para tocar um som ou uma vibração antes de alterar o interruptor dele:

1. Mova o foco para o interruptor.
2. Abra o menu de ações.
3. Escolha **Visualizar**.

Alterar um interruptor não toca nada.

A lista **Vibrações** também tem interruptores para vibrações sem som: **Anúncio**, **Gesto de borda desliza para trás** e as vibrações do teclado braille, como **Teclado em braille: digitação de um caractere** e **Teclado em braille: nada a excluir**. O interruptor de uma vibração também desativa a vibração que um tema sonoro coloca no lugar dela.

### Temas sonoros {#sound-themes}

Um tema sonoro é um conjunto de sons e vibrações que substituem os embutidos. Cada tema também tem os próprios ajustes **Sons e vibrações dos controles**, **Áudio 3D** e **Também falar o tipo de controle**. Os sons embutidos são o tema **SandFly**, que não pode ser removido.

**Som e vibração** > **Temas sonoros** tem estas partes:

- **Criar novo tema**: cria um tema novo. Veja [](#sound-themes-create).
- **Temas instalados**: cada tema instalado. O tema em uso mostra "Em uso" no resumo. Escolha um tema para abrir os ajustes dele. Veja [](#sound-themes-manage).
- **Instalar um tema**: **De um arquivo**, **De um link**, **Diretório do SandFly** e **De uma fonte**. Veja [](#sound-themes-install).
- **Atualizações**: **Atualizar temas sonoros automaticamente**, **Verificar atualizações** e as atualizações que aguardam. Veja [](#sound-themes-updates).

#### Instalar um tema sonoro {#sound-themes-install}

Um arquivo de tema é um arquivo ZIP. Para instalar um, use uma destas opções:

- **De um arquivo**: escolha um arquivo de tema com o seletor de arquivos do sistema.
- **De um link**: digite ou cole um link para um arquivo de tema, ou para um repositório do GitHub com um tema dentro, e escolha **Instalar**. Os links devem começar com `https`.
- **Diretório do SandFly**: temas que usuários do SandFly enviaram. Selecione um tema e, depois, **Instalar**, **Avaliações** (veja [](#scripts-directory-reviews)) ou **Denunciar** para enviar um motivo ao desenvolvedor do SandFly. **Pesquisar** encontra temas por nome, autor ou quem enviou. **Categoria**, **Ordenar por**, entrar na conta, os envios, as categorias dos envios, **Seus envios** e **Notificações de avaliações** funcionam como para os scripts; veja [](#scripts-directory).
- **De uma fonte**: uma lista de repositórios no GitHub, GitLab, Codeberg, Gitea ou Bitbucket. Escolha **Adicionar fonte** e digite o endereço de um repositório, como `github.com/owner/repository`. Escolha uma fonte para listar os arquivos de tema dela e escolha um arquivo de tema para instalá-lo. A lista começa com o repositório de temas do SandFly. **Remover fonte** remove uma fonte da lista; os temas instalados a partir dela continuam instalados.
- Abra um arquivo de tema com o SandFly a partir de um gerenciador de arquivos ou dos downloads de um navegador, ou compartilhe um arquivo de tema ou um link com o SandFly a partir de outro app, e escolha **Instalar tema sonoro**.

Antes de instalar, o SandFly mostra o autor, a descrição, o número de sons e vibrações, a licença e os arquivos que deixou de fora. Escolha **Instalar e usar** para instalar o tema e usá-lo, ou **Instalar** para instalá-lo e manter em uso o tema atual. Um tema com o mesmo nome de um tema instalado o substitui.

Nota: Os relógios não têm seletor de arquivos. Em um relógio, instale os temas por um link. **Diretório do SandFly**, **De uma fonte** e as atualizações só estão disponíveis em telefones.

#### Escolher e gerenciar temas {#sound-themes-manage}

1. Vá para **Som e vibração** > **Temas sonoros**.
2. Em **Temas instalados**, escolha um tema. Os ajustes dele abrem:
   - **Usar este tema**: muda para o tema, com os ajustes próprios de sons de controle. Não aparece para o tema em uso.
   - **Sons e vibrações dos controles**, **Áudio 3D** e **Também falar o tipo de controle**: os ajustes de sons de controle do tema. Veja [](#sound-control-sounds).
   - **Sons**: os sons do tema. Veja [](#sound-themes-replace).
   - **Sobre este tema**: mostra o autor, a descrição, o número de sons e vibrações, a licença e o site.
   - **Salvar como arquivo de tema**: salva o tema como um arquivo ZIP que você pode compartilhar.
   - **Definir versão**: define a versão no `theme.json` do tema, como `1.2`.
   - **Enviar ao diretório do SandFly**: envia o tema. Um tema sem versão pede uma primeiro. Um tema é identificado pelo nome: a primeira conta a enviar um nome passa a ser dona dele, e cada envio precisa de uma versão mais alta. Um tema com os mesmos sons de um tema que já está no diretório é recusado, mesmo com outro nome.
   - **Remover**: remove o tema. Não está disponível para o tema **SandFly**.

Os ajustes e os sons de um tema que não está em uso podem ser alterados e ouvidos; o tema em uso continua em uso. O menu de ações de cada tema na lista tem **Usar este tema**, **Sons**, **Salvar como arquivo de tema** e **Remover**.

#### Atualizar temas sonoros {#sound-themes-updates}

O SandFly verifica uma vez por dia se há versões mais novas dos temas instalados pelo diretório do SandFly ou por uma fonte. Um tema é mais novo quando a `version` no `theme.json` dele é mais alta. Para verificar agora, vá para **Temas sonoros** > **Verificar atualizações**.

Com **Atualizar temas sonoros automaticamente** ativado, o SandFly instala as versões mais novas sem perguntar. Um tema em uso continua em uso, com os ajustes da nova versão. Com ele desativado, as versões mais novas aparecem em **Atualizações**; selecione uma para abrir a caixa de diálogo de instalação. Os temas instalados por um arquivo ou por um link não são atualizados.

#### Substituir sons individuais {#sound-themes-replace}

Você pode substituir qualquer som de um tema por um arquivo de som. Para substituir sons sem instalar um tema, use o tema **SandFly**.

1. Vá para **Som e vibração** > **Temas sonoros**.
2. Escolha um tema e, depois, **Sons**.
3. Escolha um som. O título da caixa de diálogo mostra o som e o nome do arquivo dele, como "Clique (tick)".
4. Escolha uma destas opções:
   - **Escolher um arquivo de som**: abre o seletor de arquivos. Um som pode ter até 5 MB, nos formatos WAV, OGG, MP3 ou FLAC.
   - **Escolher de uma pasta**: lista os arquivos de som e as subpastas de uma pasta. Na primeira vez, o seletor de pastas abre para você escolher a pasta. Veja [](#sound-themes-folder).
   - **Mudar de pasta**: abre o seletor de pastas para escolher outra pasta para **Escolher de uma pasta**. Aparece depois que uma pasta é escolhida.
   - **Ouvir**: toca o som.
   - **Sem som**: não toca nenhum som para o evento.
   - **Usar o som do SandFly**: volta ao som embutido.

O resumo de cada som mostra **Som de SandFly**, **Som do tema** ou **Sem som**. **Desbloquear**, que não tem som embutido, mostra **Sem som** até você escolher um arquivo para ele. As mesmas ações estão no menu de ações de cada som, como **Ouvir**, **Definir como sem som**, **Usar o som do SandFly** e **Escolher um arquivo de som**. **Usar os sons do SandFly para tudo** remove todos os sons do tema e usa os sons embutidos.

A lista de sons também tem sons que **Sons e vibrações individuais** não tem: **Mudança de volume**, que toca a cada passo de volume quando **Feedback de mudança de volume** está definido como um tom (veja [](#buttons)), e os sons de digitação do teclado braille, que tocam com **Sons de digitação** ativado nos ajustes do teclado braille (veja [](#braille)).

#### Sons para mais eventos {#sound-themes-event-sounds}

Abaixo dos sons embutidos, **Sons** lista eventos que não têm som embutido. Eles tocam apenas um som que você escolhe ou que um tema dá a eles, então nada muda até você escolher um. O resumo deles mostra **Sem som** ou **Som do tema**. **Sem som** remove o som. Eles não têm vibração nem interruptor em **Sons e vibrações individuais**.

- **Digitação**: **Caractere digitado**, **Letra maiúscula digitada**, **Espaço digitado**, **Nova linha digitada**, **Caractere digitado em campo de senha** e **Caractere apagado**. Tocam para todos os teclados, na tela ou físicos, exceto o teclado braille, que tem sons de digitação próprios. Uma palavra que um teclado substitui, como uma correção ou uma sugestão, não toca nenhum som de digitação. Enquanto **Caractere digitado em campo de senha** toca, o SandFly não diz "marcador" para cada caractere digitado em um campo de senha.
- **Edição de texto**: **Texto apagado**, para mais de um caractere apagado de uma vez; **Texto recortado**, **Texto copiado** e **Texto colado**, para os comandos **Recortar**, **Copiar** e **Colar** do SandFly.
- **Movimento pelo texto**: **Mover por caractere**, **Mover por palavra**, **Mover por linha** e **Mover por parágrafo**. Em um campo de texto que está sendo editado, o som toca no lugar de **Ponto de inserção movido**.
- **Item com foco**: **Título**, **Texto em negrito** e **Texto em itálico** (texto com uma parte em negrito ou itálico), **Item desativado**, **Marcado** e **Não marcado** (caixas de seleção e botões de opção), **Interruptor ativado** e **Interruptor desativado** (interruptores e botões de alternância) e **Primeiro item de uma lista** e **Último item de uma lista**. Tocam junto com o som de foco. **Marcado**, **Não marcado**, **Interruptor ativado** e **Interruptor desativado** também tocam quando um clique muda o estado, e quando um bloco de configurações rápidas informa o novo estado depois do clique. O último item de uma lista só conta quando o app informa o número de itens.
- **Mudanças de tela**: **Caixa de diálogo aberta**; **Popup aberto** e **Popup fechado**, para menus pop-up, listas suspensas e as opções de um app na tela inicial; **Seção expandida** e **Seção recolhida**, quando um clique expande ou recolhe um item; **Progresso concluído**, quando uma barra de progresso que o SandFly acompanha chega a 100%. **Popup fechado** só toca para um popup em uma janela própria. Os popups do teclado na tela não tocam nenhum dos dois. Com **Som e vibração** > **Sons de caixa de diálogo e popup substituem Mudança de janela** ativado, uma mudança de janela para a qual toca **Caixa de diálogo aberta**, **Popup aberto** ou **Popup fechado** não toca o som **Mudança de janela**.
- **SandFly**: **SandFly ativado** e **SandFly desativado**, **Fala ativada** e **Fala desativada** (o comando **Ativar ou desativar a fala**), **Toque direto ativado** e **Toque direto desativado**, **Tradução automática ativada** e **Tradução automática desativada** (o controle de leitura **Tradução automática**) e **Fala traduzida**, quando a tradução automática traduz a fala ou uma notificação.

#### Escolher sons de uma pasta {#sound-themes-folder}

**Escolher de uma pasta** lista uma pasta do telefone. Escolha um som e, depois, **Escolher de uma pasta**. Na primeira vez, escolha a pasta no seletor de pastas.

A lista mostra primeiro as subpastas e depois os arquivos de som, cada grupo em ordem de nome. São listadas até 2.000 entradas por pasta.

- O arquivo com o foco de acessibilidade toca. Mover o foco para fora do arquivo o interrompe.
- Escolha um arquivo para usá-lo no som.
- Escolha uma subpasta para listá-la. **Pasta superior** ou Voltar leva à pasta acima.

Se a pasta for removida ou o SandFly não conseguir mais lê-la, o seletor de pastas abre de novo.

#### Criar um tema sonoro {#sound-themes-create}

1. Vá para **Som e vibração** > **Temas sonoros**.
2. Escolha **Criar novo tema**.
3. Digite um **Nome**. O nome deve ser diferente dos nomes dos temas instalados. **Descrição**, **Autor**, **Versão** e **Site** são opcionais.
4. Escolha **OK**. O tema abre em uma lista dos sons dele.
5. Defina **Sons e vibrações dos controles**, **Áudio 3D** e **Também falar o tipo de controle** e escolha um arquivo de som para cada som que você quer substituir.
6. Escolha **Salvar** para salvar o tema e usá-lo, ou **Salvar como arquivo de tema** para salvá-lo como um arquivo ZIP sem usá-lo.

Para sair sem salvar, volte e escolha **Descartar**. **Continuar editando** volta ao tema. Se você deixar **Sons e vibrações dos controles** sem alterar, ele é ativado quando o tema salvo tem sons de controle.

#### Arquivos de tema {#sound-themes-files}

Um arquivo de tema é um arquivo ZIP com um arquivo `theme.json` e os arquivos de som, na mesma pasta. A pasta também pode estar dentro de uma pasta do arquivo ZIP, como em um ZIP que o GitHub cria de um repositório, então um repositório do GitHub com `theme.json` e os sons no nível superior é um tema. Um arquivo ZIP de sons sem `theme.json` também é instalado, com o nome do arquivo.

- Dê a cada arquivo de som o nome do som que ele substitui, com a extensão do formato dele, como `focus.wav` ou `tick.ogg`. A caixa de diálogo de cada som em **Sons** mostra o nome do arquivo dele. Um tema só precisa dos sons que altera.
- Arquivos WAV, OGG, MP3, FLAC, M4A, AAC e Opus funcionam, com até 5 MB cada e 50 MB por tema. Um arquivo que o Android não consegue tocar é deixado de fora na instalação.
- O `theme.json` pode definir o nome, o autor, a descrição, a licença e o site do tema, os ajustes de sons de controle, os sons definidos como sem som e as vibrações. Uma vibração pode ter até três formas, para os três tipos de vibração.
- Arquivos de licença e de leia-me, como `LICENSE.txt` ou `README.md`, são mantidos com o tema. Os outros arquivos são deixados de fora.

Para o formato completo do arquivo, com todos os nomes de sons e vibrações, veja [Temas sonoros](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Sons e vibrações dos controles {#sound-control-sounds}

Com os sons dos controles ativados, o foco em um controle toca um som e uma vibração do tipo daquele controle no lugar do som e da vibração de foco, e o SandFly não fala o tipo de controle, como "botão". Há sons para botões, caixas de seleção (também interruptores e botões de alternância), botões de opção, campos de edição, listas suspensas, controles deslizantes, barras de progresso, imagens, relógios, guias, itens de menu e itens de lista e, em páginas da web, links e itens de árvore.

Para ativar os sons dos controles:

1. Vá para **Som e vibração** > **Temas sonoros**.
2. Escolha o tema em uso e ative **Sons e vibrações dos controles**. Esse ajuste vem desativado por padrão.

Os ajustes de cada tema:

- **Sons e vibrações dos controles**: toca os sons e as vibrações dos controles.
- **Áudio 3D**: faz os sons dos controles tocarem a partir da posição do controle. Veja [](#sound-3d-audio).
- **Também falar o tipo de controle**: fala o tipo de controle depois do som dele. Vem ativado por padrão no tema **SandFly** e desativado nos outros temas, a menos que o tema defina o contrário.

Um item que não é um controle, como uma linha em Configurações, toca o som do primeiro controle que há nele, como o interruptor, e, se não houver, o som do tipo de item, como um item de lista. As teclas do teclado na tela mantêm o som de foco. A vibração de um controle toca com **Feedback de som** desativado, para que você possa distinguir os controles pela vibração. Um tipo de controle cujo som está desativado em **Sons e vibrações individuais**, ou sem som no tema, toca o som de foco, e o SandFly fala o tipo de controle.

Cada tema guarda os próprios ajustes de sons dos controles. Ao trocar de tema, esses ajustes também são trocados.

#### Áudio 3D {#sound-3d-audio}

Os sons dos controles tocam a partir da posição do controle na tela: pela esquerda para um controle à esquerda e de mais alto para um controle perto do topo. Com o áudio 3D, os sons usam medições de como a cabeça recebe o som de cada direção. Sem ele, os sons se movem apenas entre a esquerda e a direita.

**Áudio 3D** tem estas opções:

- **Com fones de ouvido**: o padrão. O áudio 3D toca quando o áudio do SandFly vai para fones de ouvido com fio ou USB, um headset ou fones Bluetooth, ou aparelhos auditivos. No Android 13 e posterior, o SandFly verifica onde o áudio dele toca, então um alto-falante Bluetooth ou um carro conectado que não toca o áudio do SandFly não conta. Em versões anteriores, qualquer fone de ouvido conectado conta.
- **Sempre**: o áudio 3D também no alto-falante do telefone.
- **Nunca, apenas esquerda e direita**: os sons se movem apenas entre a esquerda e a direita.
- **Com fones de ouvido, caso contrário no centro**: áudio 3D com fones de ouvido, como em **Com fones de ouvido**. No alto-falante do telefone e em outras saídas, os sons tocam no centro, sem se mover entre a esquerda e a direita.

### Ajustes da saída de áudio {#sound-audio-output}

**Saída de áudio** nos ajustes do SandFly tem estes ajustes:

- **Dispositivo de saída de áudio**: onde a fala e os sons tocam. Veja [](#sound-output-device).
- **Mudar a saída com estes dispositivos**: saídas que levam o áudio do SandFly para outra saída enquanto estão conectadas. Veja [](#sound-speaker-devices).
- **Saída com estes dispositivos**: onde o áudio do SandFly toca enquanto uma dessas saídas está conectada. Veja [](#sound-speaker-devices).
- **Alto-falante quando longe do ouvido**: alterna as chamadas entre o receptor e o alto-falante. Veja [](#sound-calls).
- **Manter a fala no telefone durante a transmissão**: veja [](#sound-casting).
- **Redefinir o áudio de acessibilidade após chamadas**: veja [](#sound-calls).
- **Canal de áudio do SandFly**: o volume em que a fala e os sons tocam. Veja [](#sound-speech-volume).
- **Redução de áudio**: veja [](#sound-ducking).
- **Nível de redução de áudio**: veja [](#sound-ducking).
- **Manter dispositivos Bluetooth ativos** e **Nível do ruído para manter ativo**: veja [](#sound-bluetooth-keep-awake).
- **Áudio de baixa latência**: veja [](#sound-low-latency).

### Escolher o dispositivo de saída de áudio {#sound-output-device}

**Saída de áudio** > **Dispositivo de saída de áudio** define onde a fala e os sons do SandFly tocam:

- **Padrão do sistema**: o padrão. O Android escolhe a saída.
- **Alto-falante do telefone**: o alto-falante do telefone, também enquanto fones Bluetooth ou com fio estão conectados.
- Um dispositivo conectado, pelo nome, como um dispositivo Bluetooth, com fio, USB ou um aparelho auditivo. A lista mostra os dispositivos conectados no momento.

Um dispositivo Bluetooth que você escolhe recebe o áudio pelo roteamento do Android, como em **Padrão do sistema**, então o dispositivo não muda para o modo de chamada. Se o Android roteia o áudio para outro dispositivo enquanto o dispositivo Bluetooth escolhido está conectado, o áudio fica no outro dispositivo. Dispositivos com fio, USB e aparelhos auditivos recebem o áudio diretamente.

A escolha permanece quando dispositivos se conectam ou desconectam e quando outros apps começam a tocar. Enquanto o dispositivo escolhido não está conectado, o ajuste mostra o nome dele com "(desconectado)", e o áudio segue o roteamento do Android até o dispositivo se conectar de novo. Durante chamadas telefônicas, e enquanto outro app usa o microfone para uma chamada ou um assistente de voz, o Android escolhe a saída.

O controle de leitura **Dispositivo de saída de áudio** altera o ajuste com um deslize para cima ou para baixo. Veja [](#sound-reading-controls).

### Mudar a saída com alguns dispositivos {#sound-speaker-devices}

**Saída de áudio** > **Mudar a saída com estes dispositivos** lista as saídas Bluetooth, com fio e USB conectadas no momento e as que foram conectadas antes enquanto o SandFly estava ativado. Enquanto um dispositivo marcado está conectado, o SandFly toca a fala e os sons na saída definida em **Saída com estes dispositivos**, seja qual for o ajuste de **Dispositivo de saída de áudio**. Por exemplo, marque um alto-falante Bluetooth para ter a fala no telefone enquanto a música toca no alto-falante, e deixe seus fones de ouvido sem marcar para ter a fala neles.

Os dispositivos são listados pelo nome, então dois dispositivos com o mesmo nome são uma só opção. Até que um dispositivo tenha sido conectado, o ajuste mostra "Nenhum dispositivo Bluetooth ou com fio conectado ainda".

**Saída de áudio** > **Saída com estes dispositivos** define onde a fala e os sons tocam enquanto um dispositivo marcado está conectado:

- **Alto-falante do telefone**: o padrão.
- **Fones de ouvido com fio**: fones de ouvido com fio ou USB, ou um dispositivo de áudio USB. Por exemplo, marque um alto-falante Bluetooth e escolha **Fones de ouvido com fio** para ter a fala nos fones com fio enquanto a música toca no alto-falante.
- Um dispositivo conectado, pelo nome. A lista mostra os dispositivos conectados no momento, exceto os marcados e os com fio.

Enquanto a saída escolhida não está conectada, a fala e os sons tocam no alto-falante do telefone. Um dispositivo Bluetooth que você escolhe recebe o áudio pelo roteamento do Android, como em **Dispositivo de saída de áudio**. O ajuste fica indisponível até que um dispositivo seja marcado em **Mudar a saída com estes dispositivos**.

### Escolher o canal de áudio do SandFly {#sound-speech-volume}

**Saída de áudio** > **Canal de áudio do SandFly** define o volume em que a fala e os sons do SandFly tocam:

- **Volume de acessibilidade**: o padrão.
- **Volume de mídia**.
- **Volume do toque**: a fala toca como um toque de chamada. Ela permanece no telefone enquanto a mídia é transmitida para outro dispositivo, pode tocar no alto-falante do telefone enquanto fones de ouvido estão conectados e fica em silêncio enquanto o toque está silenciado.
- **Volume da chamada, receptor**: a fala toca como uma chamada, no receptor quando nenhum headset está conectado.

Enquanto **Dispositivo de saída de áudio** envia o áudio para o alto-falante do telefone ou para um dispositivo com fio, USB ou um aparelho auditivo, a fala usa o volume de acessibilidade.

Enquanto a fala não usa o volume de acessibilidade, o Android toca os sons de acessibilidade de outros apps, como os tons da digitação por voz, no volume de mídia.

O controle de leitura **Canal de áudio do SandFly** alterna entre esses volumes, e o controle de leitura **Volume de acessibilidade** altera o volume de acessibilidade. Veja [](#sound-reading-controls).

O comando **Fala no receptor**, na categoria **Fala** dos comandos, muda **Canal de áudio do SandFly** para **Volume da chamada, receptor** e depois volta para o volume escolhido antes, ou para **Volume de acessibilidade** se esse for desconhecido. O SandFly anuncia o volume para o qual mudou. O comando não tem gesto por padrão; veja [](#gestures-change). Ele altera apenas onde a fala e os sons do SandFly tocam, não o áudio de outros apps.

### Diminuir o outro áudio enquanto o SandFly fala {#sound-ducking}

**Saída de áudio** > **Redução de áudio** diminui o volume de outro áudio, como música, enquanto o SandFly fala. Vem ativada por padrão. O controle de leitura **Redução de áudio** e o comando **Redução de áudio**, no grupo **Fala** dos comandos, ativam e desativam esse ajuste.

**Saída de áudio** > **Nível de redução de áudio** define quanto o outro áudio é diminuído:

- **Padrão do sistema**, o padrão: o Android diminui o outro áudio em uma quantidade fixa própria. Alguns apps pausam em vez disso.
- **Volume de mídia 90%** a **Volume de mídia 5%**: enquanto uma mídia toca e o SandFly fala, o SandFly diminui o volume de mídia para essa porcentagem do volume dela e o restaura 0,5 segundo depois que a fala termina. O volume de mídia fica em pelo menos um nível. Se você ou um app mudar o volume de mídia enquanto ele está diminuído, o novo volume fica. Se o SandFly parar enquanto o volume está diminuído, ele restaura o volume na próxima vez que iniciar, a menos que o volume tenha mudado. Enquanto o **Canal de áudio do SandFly** é **Volume de mídia**, a redução do Android é usada no lugar, porque diminuir o volume de mídia também diminuiria a fala. Veja [](#sound-speech-volume).

Para manter o outro áudio no volume dele, desative **Redução de áudio**.

O outro áudio mantém o volume enquanto a fala do SandFly toca em outra saída, como a fala no alto-falante do telefone enquanto a música toca em um alto-falante Bluetooth. Veja [](#sound-output-device) e [](#sound-speaker-devices).

### Áudio de baixa latência {#sound-low-latency}

**Saída de áudio** > **Áudio de baixa latência** toca os sons e a fala do SandFly pelo caminho de áudio mais rápido do dispositivo, para que comecem mais cedo. Vem ativado por padrão em telefones e tablets e desativado por padrão em relógios. Se a fala ou os sons falharem ou soarem estranhos, desative-o.

- A fala usa o caminho rápido no Android 11 e posterior. Em versões anteriores, apenas os sons o usam.
- A fala toca do modo usual durante chamadas, logo depois que uma chamada começa ou termina, enquanto um app grava com o microfone e com mecanismos de fala que tocam o próprio áudio. Enquanto uma chamada toca, a fala usa o caminho rápido, o que a mantém fora do receptor.
- Retomar a fala no meio de uma palavra depois de uma pausa exige **Áudio de baixa latência**. Veja [](#speech-pause). Com ele desativado, os efeitos de voz funcionam apenas onde o dispositivo os aceita como um efeito de áudio. Veja [](#voice-effects).

### Manter dispositivos Bluetooth ativos {#sound-bluetooth-keep-awake}

Alguns fones de ouvido e alto-falantes Bluetooth desligam o áudio depois de um tempo sem som e cortam o início da fala seguinte enquanto o áudio liga de novo. **Saída de áudio** > **Manter dispositivos Bluetooth ativos** toca uma faixa quase silenciosa enquanto a fala do SandFly toca em um dispositivo Bluetooth, para que o dispositivo mantenha o áudio ligado:

- **Desativado**: o padrão.
- **30 segundos**, **1 minuto**, **5 minutos** ou **15 minutos**: a faixa toca por esse tempo depois da última fala ou do último som do SandFly. A fala ou o som seguinte a inicia de novo.
- **Sempre enquanto conectado**: a faixa toca durante todo o tempo em que o áudio do SandFly vai para um dispositivo Bluetooth conectado.

A faixa toca como áudio de mídia, no volume de mídia. Ela para quando a mídia vai para outra saída, durante chamadas e enquanto um app grava com o microfone. Ela não diminui o outro áudio. O SandFly não a conta como mídia em reprodução: a condição **Reprodução de mídia** das regras e **Enquanto a mídia é reproduzida** para notificações e teclas de volume funcionam como sem ela. O Android e outros apps a contam como mídia em reprodução, então, com a tela desligada, as teclas de volume mudam o volume de mídia enquanto ela toca.

**Saída de áudio** > **Nível do ruído para manter ativo** define o que a faixa toca: **Silencioso**, o padrão, ou um ruído baixo de -90 a -50 dBFS. Alguns dispositivos tratam áudio muito baixo como silêncio e desligam o áudio mesmo assim; para eles, escolha um nível mais alto. Comece em -90 dBFS e escolha o nível seguinte até a fala começar por inteiro. O ajuste aparece enquanto **Manter dispositivos Bluetooth ativos** não está **Desativado**.

Enquanto a faixa toca, o telefone mantém aberta a conexão de áudio com o dispositivo. Fones de ouvido conectados a dois dispositivos ao mesmo tempo ficam com o telefone e podem não trocar para o áudio do outro dispositivo. A conexão aberta gasta mais bateria no telefone e no dispositivo, principalmente com **Sempre enquanto conectado**.

### Manter a fala no telefone durante a transmissão {#sound-casting}

**Saída de áudio** > **Manter a fala no telefone durante a transmissão** impede que a transmissão e o espelhamento de tela enviem a fala e os sons do SandFly para a TV ou o alto-falante. As gravações de tela também ficam sem o áudio do SandFly. Vem desativado por padrão. Requer o Android 10 ou posterior.

### Chamadas {#sound-calls}

**Saída de áudio** tem dois ajustes para chamadas.

**Alto-falante quando longe do ouvido** muda uma chamada para o alto-falante quando você afasta o telefone do ouvido e a devolve ao receptor quando você o aproxima de novo. Vem desativado por padrão e requer o Android 12 ou posterior. Funciona apenas enquanto o SandFly está ativado e não pausado, e só move a chamada entre o receptor e o alto-falante: headsets Bluetooth e com fio continuam em uso. Uma chamada que começa com o telefone longe do ouvido vai para o alto-falante.

O ajuste precisa de uma permissão que o Android não concede a leitores de tela. Até que a permissão seja concedida, o resumo mostra o comando que a concede. Para concedê-la, faça uma destas coisas:

- Com o Shizuku em execução, ative o ajuste. O SandFly concede a permissão pelo Shizuku. Veja [](#updates).
- Execute o comando com o adb. Para copiar o comando, abra o menu de ações do ajuste e escolha **Copiar comando**. Depois volte para **Saída de áudio**. Sem o Shizuku, o interruptor fica indisponível até que a permissão seja concedida.

O SandFly usa o sensor de proximidade para detectar o telefone junto ao seu ouvido.

**Redefinir o áudio de acessibilidade após chamadas** tira o áudio do SandFly do receptor quando o Android deixa o áudio de acessibilidade no receptor depois de uma chamada, como uma chamada em um app de mensagens. Vem desativado por padrão, requer o Android 13 ou posterior e funciona pelo Shizuku ou root. Ao ativá-lo, o SandFly pede ao Shizuku que o autorize. Sem o Shizuku, o resumo mostra um comando do adb que redefine o áudio uma vez; abra o menu de ações do ajuste e escolha **Copiar comando** para copiá-lo. O comando não funciona em todos os dispositivos.

### Controles de leitura de som e volume {#sound-reading-controls}

Estes controles de leitura alteram ajustes de som e volume com um deslize para cima ou para baixo. Adicione-os em **Controles de leitura**. Veja [](#commands).

- **Dispositivo de saída de áudio**: alterna entre as opções de **Dispositivo de saída de áudio**.
- **Canal de áudio do SandFly**: alterna entre as opções de **Canal de áudio do SandFly**.
- **Redução de áudio**: ativa ou desativa **Redução de áudio**.
- **Volume de acessibilidade**: aumenta ou diminui o volume de acessibilidade.
- **Volume de mídia**, **Volume da chamada**, **Volume do toque**, **Volume de notificação** e **Volume do alarme**: aumentam ou diminuem cada volume em um nível e falam o novo volume. Mudar o volume do toque ou de notificação para silencioso ou a partir de silencioso precisa do **Acesso ao Não perturbe**.
- **Modo de som**: define o toque como som, vibração ou silencioso. Ativar ou desativar o modo silencioso precisa do **Acesso ao Não perturbe**.

O comando **Ativar ou desativar Não perturbe**, em **Ações do sistema**, ativa ou desativa o Não perturbe e diz "Não perturbe ativado" ou "Não perturbe desativado". Ele não tem gesto por padrão. Precisa do **Acesso ao Não perturbe**; sem ele, o SandFly abre o ajuste que o concede. Veja [](#commands).
