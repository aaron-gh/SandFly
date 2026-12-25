## Primeiros passos {#getting-started}

O SandFly é um leitor de telas para Android. Ele lê o que está na tela com conversão de texto em voz, toca sons e vibrações e muda o funcionamento dos gestos de toque, para que você possa usar o dispositivo sem ver a tela. O SandFly também pode mostrar a tela em uma linha braille e receber entrada de um teclado braille na tela ou de um teclado físico.

### Dispositivos e versões do Android {#getting-started-devices}

O SandFly funciona em:

- Celulares e tablets com Android 8 ou posterior.
- Relógios com Wear OS. Consulte [](#devices-watch).
- Android TV e Google TV. Consulte [](#devices-tv).

Alguns recursos exigem uma versão mais recente do Android, e outros exigem o Shizuku ou root, que dão ao SandFly permissões que o Android concede apenas pelo adb. As seções que descrevem esses recursos informam isso. Consulte [](#updates-shizuku). O SandFly Pro é uma assinatura que acrescenta recursos de IA. Consulte [](#pro).

### Instalar o SandFly {#getting-started-install}

O SandFly é publicado como um arquivo APK na [página de versões do SandFly](https://github.com/aaron-gh/SandFly/releases/latest). O `sandfly.apk` é para celulares, tablets e TVs, e o `sandfly-wear.apk` é para relógios.

As compilações de desenvolvimento e as versões posteriores à 0.8.0 também têm um APK menor para cada tipo de processador (ABI): `sandfly-arm64-v8a.apk`, `sandfly-armeabi-v7a.apk` e `sandfly-x86_64.apk`, e `sandfly-wear-` seguido dos mesmos nomes para relógios. A maioria dos celulares usa arm64-v8a. Um APK de outra ABI não é instalado.

Para instalar o SandFly em um celular ou tablet:

1. No celular, abra a [versão mais recente](https://github.com/aaron-gh/SandFly/releases/latest) em um navegador.
2. Baixe o `sandfly.apk`.
3. Abra o arquivo baixado.
4. Se o Android pedir, permita que o navegador ou o gerenciador de arquivos instale apps, depois volte e abra o arquivo novamente.
5. Escolha **Instalar**.

O SandFly é instalado como um app separado, com ajustes próprios, ao lado de qualquer outro leitor de telas do dispositivo. Depois disso, o SandFly instala as próprias atualizações. Consulte [](#updates).

Nota: No Android 13 e posterior, o Android pode bloquear serviços de acessibilidade instalados por um navegador ou gerenciador de arquivos. Se não for possível ativar o SandFly nos ajustes de acessibilidade, abra as informações do app SandFly nas configurações do Android, abra o menu **Mais** e escolha **Permitir configurações restritas**. Os nomes desses itens podem ser diferentes em alguns celulares.

#### Instalar a partir de um computador {#getting-started-install-computer}

A página [sandfly.dev/install](https://sandfly.dev/install) instala o SandFly por um cabo USB, a partir do Chrome ou do Edge em um computador, ou do Chrome em outro celular Android com um adaptador USB OTG. Ela exige que a **Depuração USB** esteja ativada nas **Opções do desenvolvedor** do celular; a página lista os passos. A página fica no idioma do navegador; para usar outro, escolha-o em **Idioma** e selecione **Mudar idioma**. A página tem estas opções:

- **Instalar o SandFly**, com **Versão estável** ou **Versão de desenvolvimento**. Ativada por padrão.
- **Remover uma versão mais recente instalada**: necessária para trocar de uma versão de desenvolvimento para a versão estável. Ela apaga os ajustes e os arquivos baixados do SandFly; para manter os ajustes, exporte-os antes. Consulte [](#profiles-export).
- **Conceder permissões do adb**: concede as permissões que o Android só dá pelo adb, como alterar ajustes protegidos. Ativada por padrão. Consulte [](#updates-adb).
- **Ativar o SandFly e desativar outros leitores de telas**.
- **Aparecer como instalado pelo Google Play**. Consulte [](#updates-play-installer).
- **Atalho das teclas de volume**: **Sem alteração**, o padrão, **SandFly** ou **Shortcut Menu**, que instala o Shortcut Menu, um menu que ativa e desativa leitores de telas.
- **Desativar a Depuração USB** e **Desativar as Opções do desenvolvedor** quando a instalação terminar. Ativadas por padrão.

Escolha **Conectar e instalar** e depois permita a depuração USB no celular.

### Ativar o SandFly {#getting-started-turn-on}

Desative qualquer outro leitor de telas antes de ativar o SandFly. Dois leitores de telas ativados ao mesmo tempo leem a tela e tratam os gestos, os dois.

1. Abra o app **Configurações** do Android.
2. Vá para **Acessibilidade**. Em alguns celulares, o SandFly fica em uma subseção como **Apps instalados** ou **Apps baixados**.
3. Escolha **SandFly**.
4. Ative o interruptor e confirme.

O SandFly diz "SandFly ativado". Na primeira vez, o SandFly abre a caixa de diálogo de layout de gestos e o tutorial. Consulte [](#getting-started-first-start).

#### Ativar e desativar o SandFly com o atalho de acessibilidade {#getting-started-shortcut}

O Android pode ativar e desativar o SandFly com um atalho de acessibilidade, como manter as duas teclas de volume pressionadas por alguns segundos, ou o botão de acessibilidade. Para configurar um deles, vá para **Configurações** > **Acessibilidade** > **SandFly** nas configurações do Android e ative o atalho do SandFly. Os atalhos disponíveis dependem da versão do Android e do celular.

### O que acontece na primeira vez {#getting-started-first-start}

Na primeira vez que o SandFly é ativado, ele abre estas telas, em ordem:

1. A caixa de diálogo **Escolher gestos**, em um dispositivo com tela sensível ao toque. Consulte [](#getting-started-gesture-layout).
2. O tutorial do SandFly. Consulte [](#getting-started-tutorial).

Se você usava uma versão anterior do SandFly, o SandFly abre as páginas sobre os novos recursos da atualização em vez do tutorial. Consulte [](#getting-started-new-features).

Se o Backtalk Aaron estiver instalado, o SandFly primeiro copia os ajustes e as etiquetas personalizadas dele. Consulte [](#getting-started-backtalk).

#### Escolher um layout de gestos {#getting-started-gesture-layout}

A caixa de diálogo **Escolher gestos** tem dois botões:

- **Gestos do SandFly**: os gestos padrão do SandFly. Os deslizes com dois dedos vão para o app, onde rolam a tela.
- **Gestos do VoiceOver**: gestos que correspondem aos do VoiceOver no iPhone. Os deslizes com dois dedos executam comandos do SandFly, como ler a partir do início da tela.

Fechar a caixa de diálogo sem escolher seleciona os gestos do SandFly. Se você sair da caixa de diálogo com o botão Início, ela abre novamente na próxima vez que o SandFly iniciar. O tutorial abre depois da escolha e ensina os gestos do layout que você escolheu.

Para mudar o layout depois, vá para **Gestos** > **Layout de gestos**. Consulte [](#gestures).

#### O tutorial do SandFly {#getting-started-tutorial}

O tutorial do SandFly ensina os gestos básicos com lições que você pratica na tela. Ele abre na primeira vez que o SandFly é ativado. Para abri-lo depois, vá para **Ajuda e feedback** > **Tutorial do SandFly**, ou use o comando **Abrir o tutorial**.

O tutorial tem 16 lições em cinco capítulos:

- **Noções básicas**: Boas-vindas, Explorar por toque, Mover entre itens, Ativar itens, Pausar a fala.
- **Leitura**: Controles de leitura, Títulos, Leitura contínua.
- **Controles e texto**: Rolar listas, Controles deslizantes, Ações, Digitação.
- **Navegação**: Voltar, Início e notificações, Menu do SandFly, Comandos úteis.
- **Prática**: Prática de gestos.

Cada lição dá uma instrução, espera até você executá-la com seus próprios gestos e depois dá a próxima. A instrução é o primeiro item depois do nome da lição. O SandFly fala cada instrução, também enquanto outro áudio toca, e a repete após 25 segundos sem gesto nem toque, até três vezes. As instruções citam os gestos atribuídos a cada ação nos ajustes de gestos. Se uma ação não tem gesto, a etapa informa isso, e **Pular etapa** continua sem ela.

Quando uma lição é concluída, o SandFly diz qual gesto inicia a próxima lição e move o foco para **Próxima lição**, seguido do nome da lição. A última lição tem **Concluir tutorial**.

Em uma lição, os gestos que sairiam do tutorial, como Voltar, Início, apps recentes e notificações, não saem dele. O SandFly diz o que o gesto teria feito. Desativar a fala e pausar o SandFly funcionam do mesmo modo. Voltar ainda fecha o teclado e os menus. Para escolher outra lição ou sair do tutorial, use **Conteúdo**, que lista as lições, diz quais estão concluídas e abre qualquer uma delas. **Fechar tutorial**, em **Conteúdo**, fecha o tutorial.

O tutorial abre sozinho apenas na primeira vez que o SandFly inicia. Quando aberto de novo, ele começa na lição em que você estava, ou na próxima lição se essa já estiver concluída.

Em **Prática de gestos**, cada gesto diz o próprio nome e o comando atribuído a ele, sem executar o comando. Mover para o próximo item e o anterior e ativar continuam funcionando, para que você possa chegar a **Encerrar prática**. Para abrir essa lição diretamente, use **Ajuda e feedback** > **Praticar gestos**, ou **Praticar gestos** no alto da tela **Gestos**.

Nota: O tutorial só aceita gestos que o SandFly reconhece. Se **Lidar com gestos no SandFly** estiver desativado em **Configurações do desenvolvedor**, o Android reconhece os gestos, e os gestos de navegação do Android podem sair do tutorial. As lições sobre controles deslizantes e ações exigem **Controles de leitura** > **Alterar o controle de leitura automaticamente**, que vem ativado por padrão.

#### Tutorial de teclado {#getting-started-keyboard-tutorial}

Em um dispositivo com teclado físico e sem tela sensível ao toque, o SandFly abre na primeira vez o **Tutorial de teclado do SandFly**. Ele ensina os atalhos de teclado do seu mapa de teclas em 15 lições, incluindo **Lista de atalhos do teclado**, **Modo de navegação** para páginas da web e **Prática de teclado**. Quando um dispositivo tem tela sensível ao toque e teclado físico, **Tutorial do SandFly** abre uma caixa de diálogo com **Tutorial com toque** e **Tutorial com teclado**. Consulte [](#keyboards).

Relógios e TVs têm tutoriais próprios. Consulte [](#devices).

#### Páginas de novos recursos {#getting-started-new-features}

Depois de uma atualização que acrescenta recursos, o SandFly abre páginas que os descrevem na próxima vez que inicia. Para lê-las de novo, escolha **Novos recursos no SandFly** no alto da tela principal de configurações do SandFly.

### Gestos básicos {#getting-started-basics}

Estes são os gestos do layout do SandFly. O layout do VoiceOver atribui alguns deles de modo diferente. Para todos os gestos padrão, consulte [](#appendix-gestures). Para mudar um gesto, consulte [](#gestures).

- **Explorar por toque**: Mova um dedo na tela. O SandFly lê o item sob o seu dedo.
- **Ir para o próximo item ou o anterior**: Deslize para a direita ou para a esquerda.
- **Ativar o item**: Toque duas vezes em qualquer lugar da tela. Toque duas vezes e segure para tocar e segurar o item.
- **Rolar**: Deslize para cima ou para baixo com dois dedos. O SandFly também rola uma lista quando você desliza depois do último item da tela.
- **Interromper a fala**: Toque com dois dedos. Toque com dois dedos de novo para continuar. Tocar duas vezes com três dedos desativa e ativa a fala.
- **Controles de leitura**: Deslize para baixo com três dedos, ou gire dois dedos no sentido horário na tela, para escolher o próximo controle de leitura, como **Palavras**, **Títulos** ou **Velocidade da fala**. Deslize para cima com três dedos, ou gire dois dedos no sentido anti-horário, para escolher o anterior. Depois, deslize para baixo ou para cima para mover pelo item escolhido ou mudar o ajuste escolhido. Consulte [](#reading).
- **Menu do SandFly**: Toque com três dedos, deslize para cima e depois para a direita, ou deslize para baixo e depois para a direita. Consulte [](#commands).
- **Voltar**: Deslize para baixo e depois para a esquerda, ou faça um vai-e-vem com dois dedos.
- **Início**: Deslize para cima e depois para a esquerda, ou deslize para cima a partir da borda inferior.
- **Apps recentes**: Deslize para a esquerda e depois para cima.
- **Notificações**: Deslize para a direita e depois para baixo.
- **Pesquisa direta**: Deslize para a esquerda e depois para baixo.

Para saber como o SandFly lê e como se mover por textos, listas e páginas da web, consulte [](#reading) e [](#web).

### Abrir as configurações do SandFly {#getting-started-settings}

Para abrir as configurações do SandFly, faça uma das seguintes ações:

- Abra o **SandFly** na lista de apps do dispositivo. O ícone do app abre as configurações com o SandFly ativado ou desativado, para que você possa mudar ajustes antes de ativá-lo.
- Escolha **Configurações do SandFly** no menu do SandFly.
- Nas configurações do Android, vá para **Acessibilidade** > **SandFly** > **Configurações**.

A tela principal de configurações lista as telas de ajustes: Fala, Verbosidade, Som e vibração, Saída de áudio, Toque, Gestos, Atalhos do teclado, Teclas de volume, Comandos, Controles de leitura, Menu do SandFly, Menus personalizados, Macros, Comandos de voz, Navegação, Digitação, Braille, Exibição, Notificações, Tradução, Descrições de imagens e da tela, Serviços de IA, SandFly Pro, Controle remoto, NVDA Remote, Scripts, Etiquetas personalizadas, Marcas, Grade da tela, Configurações rápidas, Visão geral, Pausar e desativar, Perfis de configurações, Backup e restauração, Atualizações e instalação, Shizuku e root, Ajuda e feedback e Configurações do desenvolvedor. Algumas telas não aparecem em relógios e TVs, nem em dispositivos sem o hardware de que um recurso precisa.

**Configurações de acessibilidade do Android**, depois de **Shizuku e root**, abre **Acessibilidade** nas configurações do Android. Voltar retorna às configurações do SandFly.

#### Pesquisar nas configurações {#getting-started-search}

O campo **Pesquisar** no alto da tela principal de configurações encontra ajustes e comandos em todas as telas de configurações. Ele fica no lugar enquanto a lista rola.

1. Toque duas vezes em **Pesquisar** e digite uma ou mais palavras.
2. Escolha um resultado.

Conforme você digita, a lista abaixo do campo mostra os resultados no lugar das telas de configurações, e o SandFly diz quantos encontrou. A tecla **Pesquisar** do teclado fecha o teclado. Limpe o campo para ver as telas de configurações de novo.

Um resultado tem todas as palavras que você digitou no título ou na descrição, também dentro de uma palavra. Maiúsculas, minúsculas e acentos são ignorados. Os resultados cujos títulos correspondem melhor vêm primeiro: o título que você digitou, os títulos que começam com ele, os títulos com cada palavra como palavra inteira, depois os títulos com cada palavra dentro de uma palavra e, por fim, os resultados com palavras nas descrições. Palavras de quatro ou mais letras também são encontradas com um erro de digitação, como uma letra errada, faltando, a mais ou trocada de lugar (duas em palavras de oito ou mais letras); esses resultados vêm por último. Cada resultado mostra o título e as telas e categorias que levam a ele, como **Fala** > **Interromper a fala**. Escolher um ajuste abre a tela dele com o ajuste em foco. Escolher um comando o abre em **Comandos**. Ao voltar para a tela principal de configurações, o foco fica no resultado que você escolheu.

**Gestos**, **Atalhos do teclado**, **Comandos**, a lista de comandos de um gesto e as listas **Adicionar comando** dos menus têm um campo **Pesquisar** próprio, que funciona do mesmo modo. Em **Gestos** e **Atalhos do teclado**, ele encontra um gesto ou atalho pelo nome ou pelo comando atribuído a ele.

### O guia do usuário {#getting-started-user-guide}

Este guia abre em **Ajuda e feedback** > **Guia do usuário**, nas configurações do SandFly. Ele começa com um sumário, e os links no texto levam às seções que citam. O guia é mostrado no idioma do SandFly. Os capítulos que não estão traduzidos para esse idioma são mostrados em inglês.

A maioria das telas de configurações do SandFly tem **Ajuda** na barra do app, depois do título da tela. **Ajuda** abre a seção deste guia sobre essa tela. Os links da seção para outras seções abrem essas seções, e **Voltar ao sumário** abre o guia inteiro.

### Migrar do Backtalk Aaron {#getting-started-backtalk}

O SandFly substitui o Backtalk Aaron, que não recebe mais atualizações. A última versão do Backtalk Aaron oferece o SandFly como atualização, com a notificação ou caixa de diálogo **Backtalk Aaron é agora SandFly**.

1. No Backtalk Aaron, toque na notificação de atualização, ou escolha **Verificar atualizações** e depois **Instalar**.
2. O SandFly é instalado ao lado do Backtalk Aaron, e as configurações de acessibilidade do Android abrem.
3. Ative o SandFly. O SandFly copia os ajustes e as etiquetas personalizadas do Backtalk Aaron, e o Backtalk Aaron se desativa.
4. Toque na notificação **Configurações copiadas do Backtalk Aaron** para desinstalar o Backtalk Aaron.

O SandFly recebe versões estáveis. Para receber também versões de desenvolvimento, ative **Atualizações e instalação** > **Versões de desenvolvimento**. Consulte [](#updates-channels).

Os modelos de IA no dispositivo não são copiados. Baixe-os de novo no SandFly. Consulte [](#descriptions). Se você usava o teclado braille, ative-o de novo para o SandFly. Consulte [](#braille).

Se você usa um atalho de acessibilidade, conceda ao SandFly a permissão para alterar configurações seguras antes de ativá-lo. O SandFly então move os atalhos de acessibilidade, e o teclado braille, do Backtalk Aaron para si. Em um computador, execute:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

Sem essa permissão, defina o atalho de novo para o SandFly nas configurações de acessibilidade do Android.

Para usar um arquivo de configurações exportado do Backtalk, consulte [](#profiles).
