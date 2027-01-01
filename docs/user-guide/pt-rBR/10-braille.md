## Braille {#braille}

O SandFly tem um teclado em braille na tela para digitar em braille de seis ou oito pontos, comandos braille que executam comandos do SandFly a partir de celas braille digitadas na tela e suporte a linhas braille atualizáveis conectadas por Bluetooth ou USB, ou fornecidas por outro app.

Para abrir os ajustes de braille, vá para **Braille** nos ajustes do SandFly. A tela tem:

- **Linha braille**: veja [](#braille-displays).
- **Teclado em braille**: veja [](#braille-keyboard). Se o dispositivo não consegue rastrear cinco ou mais dedos ao mesmo tempo, o item fica indisponível, com o resumo "Incompatível com teclado em braille", a menos que uma linha braille esteja conectada.
- **Notas em braille**: veja [](#braille-notes).
- **Comandos braille**: veja [](#braille-commands).
- **Dicionário braille** e **Dicionário de símbolos**: veja [](#braille-dictionaries).

O teclado falado do teclado em braille e das linhas braille é definido em **Digitação** > **Teclado falado**. Veja [](#typing).

### Teclado em braille {#braille-keyboard}

O teclado em braille é um método de entrada, o **Teclado em braille do SandFly**, que cobre a tela com seis ou oito pontos. Você digita uma cela braille tocando nos pontos dela ao mesmo tempo e usa deslizes para adicionar espaços, excluir, mover o cursor e mais.

#### Configurar o teclado em braille {#braille-keyboard-set-up}

1. Vá para **Braille** > **Teclado em braille** > **Configurar teclado em braille**.
2. No Android 13 e posterior, escolha **Ativar**. Em versões anteriores, escolha **Configurações** e ative **Teclado em braille do SandFly** nos ajustes de teclado do Android.
3. Abra um campo de edição. No teclado, escolha o botão que troca de teclado, geralmente no canto inferior direito, e escolha **Teclado em braille do SandFly**.

Depois que o teclado é ativado, o primeiro item é **Como usar o teclado em braille**, que mostra a etapa 3.

O comando **Usar teclado em braille**, no grupo **Braille** de **Comandos**, muda para o teclado em braille a partir de qualquer teclado. No Android 13 e posterior, ele ativa primeiro o teclado em braille se estiver desativado. Por padrão, um toque duplo e segure com dois dedos o executa. Requer o Android 11 ou posterior. Veja [](#commands).

Na primeira vez que o teclado abre, um tutorial começa. Para abrir o teclado sem ele, escolha **Pular tutorial** na primeira página.

#### Segurar o dispositivo {#braille-keyboard-hold}

Você pode digitar de cinco formas, definidas em **Braille** > **Teclado em braille** > **Layout**:

- **Adapte à forma como eu seguro o dispositivo**: o SandFly usa o modo tela de costas enquanto você segura o dispositivo no alto com a tela voltada para longe de você, e o modo de mesa enquanto ele está deitado. Este é o padrão em telefones.
- **Modo tela de costas**: segure o dispositivo com a tela para longe de você e digite com os dedos das duas mãos nas bordas de trás.
- **Modo de mesa**: deite o dispositivo em uma mesa à sua frente. Este é o padrão em tablets.
- **Modo reglete e punção**: segure o dispositivo na vertical com a tela voltada para você, ou deite-o. Os pontos ficam em duas colunas ao longo da tela: 4, 5 e 6 à esquerda e 1, 2 e 3 à direita, de cima para baixo, como uma cela é escrita com reglete e punção. Com braille de oito pontos, o ponto 8 fica abaixo do ponto 6 e o ponto 7 abaixo do ponto 3.
- **Modo reglete e punção invertido**: como o modo reglete e punção, com 1, 2 e 3 à esquerda e 4, 5 e 6 à direita, como uma cela é lida.

Nos modos reglete e punção, os pontos ficam onde estão desenhados na tela como ela é exibida: eles não giram com o dispositivo, a calibração e o rastreamento dos pontos não os movem, e os deslizes vão no sentido em que aparecem na tela. As celas são formadas um ponto por vez, e o teclado usa os gestos de uma mão; veja [](#braille-keyboard-type).

O SandFly mantém os pontos sob os seus dedos seja qual for a forma como você segura o dispositivo, com a rotação automática ativada ou desativada. Veja [](#braille-keyboard-orientation).

#### Digitar braille {#braille-keyboard-type}

Toque nos pontos de uma cela ao mesmo tempo e depois levante os dedos. O SandFly digita o caractere e o lê, conforme definido em **Digitação** > **Teclado falado** > **Teclado em braille**.

Com **Braille** > **Teclado em braille** > **Incluir todos os pontos pressionados** ativado, cada ponto em que você toca faz parte da cela, mesmo que você o levante antes de tocar nos outros pontos. Vem ativado por padrão.

Com **Braille** > **Teclado em braille** > **Separar combinações de pontos sobrepostas** ativado, você pode apoiar a próxima cela antes de levantar todos os dedos da cela anterior: um dedo que toca a tela depois que um dedo da cela foi levantado inicia a próxima cela, e a cela anterior é digitada quando o último dedo dela é levantado. Enquanto **Incluir todos os pontos pressionados** está ativado, apenas um dedo em um ponto que um dedo levantado da cela usou inicia a próxima cela; os outros dedos ainda entram na cela. Celas cujos dedos estão todos na tela ao mesmo tempo viram uma só cela. Vem ativado por padrão.

Com **Braille** > **Teclado em braille** > **Formar celas um ponto por vez** ativado, um toque adiciona os pontos dele à cela em vez de digitá-la, e o SandFly fala os pontos, como "pontos 1 4". Tocar em um ponto de novo o retira. Deslize para a direita, o gesto de espaço padrão, para digitar a cela; sem pontos, digita um espaço. Deslize para a esquerda, o gesto de excluir padrão, para limpar a cela; o SandFly diz "Nenhum ponto". Qualquer outro gesto digita a cela antes de agir. Vem desativado por padrão. Com um modo reglete e punção, as celas são sempre formadas assim.

Com um modo reglete e punção, ou com **Formar celas um ponto por vez** ativado, o teclado usa **Braille** > **Teclado em braille** > **Gestos com uma mão** no lugar dos outros gestos, já que só uma mão está na tela. Eles começam como os deslizes padrão com um, dois e três dedos. Deslizes com quatro dedos para cima, para baixo, para a direita e para a esquerda mudam para a próxima tabela braille, mudam para o próximo modo braille, iniciam ou param o ditado e pesquisam emojis. As outras ações de gestos com pontos mantidos, como mover por palavra ou linha, selecionar, recortar, copiar e colar, ficam sem atribuição: atribua-as na tela **Gestos com uma mão**, que aceita deslizes de até quatro dedos.

O teclado em braille tem gestos próprios. Os mais comuns, com os gestos padrão:

| Gesto | Ação |
| --- | --- |
| Deslizar para a direita | Adicionar espaço |
| Deslizar para a esquerda | Excluir |
| Deslizar para cima | Mover o cursor para trás |
| Deslizar para baixo | Mover o cursor para frente |
| Deslizar para a direita com dois dedos | Adicionar linha |
| Deslizar para a esquerda com dois dedos | Excluir palavra |
| Deslizar para cima com dois dedos | Enviar texto |
| Deslizar para baixo com dois dedos | Ocultar teclado |
| Deslizar para cima com três dedos | Ajuda e outras opções |
| Deslizar para baixo com três dedos | Usar o próximo teclado |
| Deslizar para a direita ou para a esquerda com três dedos | Mudar para a próxima granularidade ou para a anterior |

Os gestos que começam com pontos mantidos, como manter o ponto 4, 5 ou 6 e deslizar para cima ou para baixo, movem por linha, palavra ou caractere e selecionam texto. Manter o ponto 4 e deslizar com três dedos recorta, copia, cola ou seleciona tudo, e manter o ponto 4 e deslizar para a direita inicia ou para o ditado; veja [](#braille-keyboard-dictate). Manter os pontos 4, 5 e 6 e deslizar executa estas ações:

| Gesto | Ação |
| --- | --- |
| Manter os pontos 4, 5 e 6, deslizar para cima | Bloquear ou desbloquear orientação |
| Manter os pontos 4, 5 e 6, deslizar para baixo | Mudar para a próxima tabela braille |
| Manter os pontos 4, 5 e 6, deslizar para a direita | Pesquisar emojis |
| Manter os pontos 4, 5 e 6, deslizar para a esquerda | Próximo modo braille |

Manter os pontos 5 e 6 e deslizar percorre as sugestões de preenchimento automático do app, ou as sugestões de palavras; veja [](#braille-keyboard-suggestions).

Cada gesto com pontos mantidos também funciona com os pontos correspondentes da outra mão, como os pontos 1, 2 e 3 para os pontos 4, 5 e 6. Um deslize conta quando se afasta até cerca de 35 graus da horizontal ou da vertical.

De um a três pontos contam como mantidos quando ficam pressionados, sem nenhum dedo a mais nem a menos, pelo tempo definido em **Braille** > **Teclado em braille** > **Atraso para segurar pontos**, de 250 ms a 1500 ms. Os pontos mantidos vibram e não digitam nada. Com um atraso menor, os gestos com pontos mantidos começam antes, mas um ponto que você pressiona por mais tempo que o atraso fica mantido em vez de ser digitado. O padrão, **Padrão do sistema**, é o atraso de tocar e manter pressionado das configurações de acessibilidade do Android.

O deslize para cima com três dedos abre **Opções do teclado em braille**: **Mudar para o próximo idioma**, **Mudar para braille abreviado** ou **Mudar para braille integral**, **Atualizar posições dos pontos**, **Acessar gestos**, **Abrir o tutorial** e **Configurações**.

Em campos sem ação própria ou com uma ação de envio, como os campos de mensagem do Telegram, do WhatsApp e do Mensagens, Enviar texto pressiona o botão de enviar ao lado do campo e, com **Manter o teclado aberto após o envio** ativado, o teclado em braille continua aberto para a próxima mensagem. Em outros campos, ou quando não há botão de enviar, Enviar texto executa a ação do campo, como pesquisar ou avançar, ou pressiona Enter, e oculta o teclado em braille, para que o foco possa seguir adiante.

Quando você desliza para outro controle antes de o teclado em braille abrir, o SandFly move o foco de volta para o campo de edição antes de cada comando, de modo que o movimento do cursor e a edição se apliquem ao campo de edição.

#### Alterar os gestos do teclado em braille {#braille-keyboard-gestures}

1. Vá para **Braille** > **Teclado em braille** > **Gestos**.
2. Escolha um grupo: **Controles básicos**, **Movimento do cursor**, **Seleção e edição de texto** ou **Revisão**.
3. Escolha uma ação e depois escolha **Mudar gesto**, **Restaurar padrão** ou **Remover gesto**.
4. Para **Mudar gesto**, o teclado em braille abre. Faça o novo gesto e depois faça-o de novo para confirmar. Para cancelar, deslize para baixo com dois dedos.
5. Uma caixa de diálogo oferece também o gesto espelhado para a ação. Escolha **Usar o gesto espelhado** ou **Pular**.

Um deslize a partir de um ponto, como **Deslizar para a direita a partir do ponto 4**, é um deslize com um dedo que começa onde um toque digita esse ponto. Para dar um a uma ação, escolha a ação, depois **Deslizar a partir de um ponto**, depois a direção, como **Deslizar para a direita**, e o ponto, como **Deslizar para a direita a partir do ponto 4**. Se o gesto executa outra ação ou comando, o SandFly pergunta se deve substituí-lo. Os deslizes a partir de um ponto não têm ação até você dar uma a eles. Um deslize a partir de um ponto que tem uma ação a executa em vez do deslize sozinho; o deslize sozinho mantém a ação dele a partir dos outros pontos. Isso também vale para os gestos com uma mão e nos comandos braille.

Se o gesto executa outra ação, o SandFly anuncia a ação; faça o gesto de novo para substituí-la. **Redefinir todos os gestos** devolve a cada ação o gesto padrão dela e tira os comandos do SandFly dos gestos.

Qualquer deslize com um a quatro dedos, deslize a partir de um ponto ou deslize com um a três dedos enquanto se mantêm pontos da outra mão também pode executar qualquer comando do SandFly, no teclado em braille e nos comandos braille. Dê um gesto a um comando em qualquer um destes lugares:

- **Braille** > **Teclado em braille** > **Gestos** > **Comandos do SandFly**: escolha **Adicionar comando**, escolha o comando e depois faça o gesto duas vezes. Escolha um comando na lista para mudar o gesto dele, dar a ele um deslize a partir de um ponto, mudar o comando ou removê-lo.
- **Comandos** > um comando > **Gestos em braille**: escolha **Adicionar gesto em braille** e faça o gesto nos comandos braille, que abrem para isso. Veja [](#commands).

Um gesto que recebe um comando deixa de executar a ação do teclado em braille que tinha. Com um layout de reglete ou com **Formar celas um ponto por vez** ativado, os gestos com uma mão têm comandos próprios.

#### Atualizar as posições dos pontos {#braille-keyboard-dot-positions}

O SandFly coloca os pontos onde os seus dedos pousam quando você atualiza as posições dos pontos. As posições são salvas para cada layout.

- Mantenha seis dedos na tela (oito com braille de oito pontos) por 2 segundos.
- Ou escolha **Atualizar posições dos pontos** em **Opções do teclado em braille** e siga as etapas de cada mão.
- Com **Braille** > **Teclado em braille** > **Atualizar posições dos pontos com uma mão e depois com a outra** ativado, mantenha três dedos de uma mão na tela por pelo menos 0,4 segundo, depois apoie os três dedos da outra mão e mantenha os seis parados por 0,65 segundo. Qualquer uma das mãos pode ir primeiro. Com braille de oito pontos, use quatro dedos de cada mão. Seis dedos que pousam juntos, ou que são levantados antes, digitam uma cela. Isso só funciona enquanto **Incluir todos os pontos pressionados** está desativado, o que não é o padrão. O ajuste vem ativado por padrão.

Com **Braille** > **Teclado em braille** > **Atualizar posições dos pontos durante a digitação** ativado, cada cela digitada move um pouco os pontos na direção de onde os seus dedos pousam, para que os pontos acompanhem as mãos que se deslocam enquanto você digita. As posições são salvas e usadas na próxima vez. O ajuste vem ativado por padrão.

- Um toque só move os pontos quando está claramente mais perto do próprio ponto do que de qualquer outro. Quando um dedo se deslocou o bastante para digitar o ponto errado, atualize as posições dos pontos.
- Os pontos não saem da tela, não ficam mais próximos que a largura de um ponto e não passam para uma ordem que mude os números deles.
- Apenas as celas digitadas movem os pontos. Gestos, toques mantidos e o tutorial não movem.

#### Pontos que acompanham a forma como você segura o dispositivo {#braille-keyboard-orientation}

O SandFly registra como você segurou o dispositivo por último no alto, durante todo o tempo em que a tela está ligada, como faz a rotação automática.

- No modo tela de costas, os pontos acompanham a forma como você segura o dispositivo.
- No modo de mesa, deitar o dispositivo mantém o lado com que você o segurava no alto, mesmo de antes de o teclado abrir, e girá-lo na mesa gira os pontos com ele.
- Em um telefone, os pontos giram quando a porta de carregamento passa para o seu outro lado. Depois de um quarto de volta no meio do caminho, o SandFly anuncia "Porta de carregamento voltada para você" ou "Porta de carregamento longe de você".
- Em um tablet ou em um dobrável aberto, os pontos giram em quartos de volta, inclusive de cabeça para baixo.

O SandFly anuncia onde está a porta de carregamento quando o modo muda e depois de cada giro, como "Modo de mesa, porta de carregamento à esquerda".

Para manter os pontos voltados para onde estão, mantenha os pontos 4, 5 e 6 e deslize para cima. O SandFly anuncia "Orientação bloqueada". Faça o mesmo de novo para desbloquear. Há um bloqueio para cada tamanho de tela e modo, então você pode bloquear um dobrável de um jeito quando ele está fechado e de outro quando está aberto.

Você também pode definir os bloqueios em **Braille** > **Teclado em braille** > **Bloqueio de orientação no modo tela de costas** e **Bloqueio de orientação no modo de mesa**: **Desbloqueada**, ou o lado da porta de carregamento, como **Porta de carregamento à esquerda**. Em um telefone, a porta pode ficar à esquerda ou à direita; em um tablet, também apontando para baixo ou para cima no modo tela de costas, e voltada para você ou para longe de você no modo de mesa. Um tablet cuja orientação natural é paisagem lista rotações de tela, como **Rotação da tela 90°**. Os ajustes alteram os bloqueios do tamanho de tela em uso, fechado ou aberto, e o gesto altera os mesmos bloqueios.

Quando você deita um telefone depois de segurá-lo no alto, o SandFly presume que ele estava voltado para você, a menos que você tenha digitado nele no modo tela de costas. Um tablet, ou um dobrável aberto, segurado em retrato é presumido voltado para você, e um segurado de lado é presumido voltado para longe, como ao digitar com a tela de costas. Se você segura ou apoia um tablet voltado para você, desative **Braille** > **Teclado em braille** > **Tablet levantado com a tela para fora**. Um tablet levantado de qualquer jeito passa então a usar o layout de mesa voltado para você, com os polegares na borda de baixo. O ajuste vem ativado por padrão e também é um controle de leitura, no grupo **Exibição** de **Controles de leitura**.

Limitações:

- Um telefone aberto deitado, que não foi segurado no alto desde que a tela ligou, segue a rotação da tela e, com a rotação automática desativada, espera a porta de carregamento à esquerda. Girá-lo na mesa, ou bloquear a orientação, corrige isso.
- Um telefone segurado no alto com a tela de costas e deitado sem digitar é presumido voltado para você. Bloquear a orientação corrige isso.
- Os giros na mesa exigem um sensor de vetor de rotação de jogo. Dispositivos sem um continuam acompanhando a forma como são segurados no alto.
- Registrar como o dispositivo é segurado mantém o acelerômetro ligado enquanto a tela está ligada.

#### Bordas ignoradas {#braille-keyboard-ignored-edges}

Para impedir que as mãos que seguram o dispositivo digitem, defina uma largura para cada borda do teclado em braille no grupo **Bordas ignoradas** de **Braille** > **Teclado em braille**: **Borda superior**, **Borda inferior**, **Borda esquerda** e **Borda direita**, de **Desativada** a 3 cm. Um dedo que toca a tela dentro dessa distância da borda é ignorado até ser levantado, mesmo que se mova para dentro: ele não digita pontos, não faz gesto e não conta para os dedos de um gesto, de um toque mantido ou de uma atualização das posições dos pontos. Os outros dedos digitam normalmente. As quatro vêm desativadas por padrão.

As bordas são nomeadas conforme você segura o dispositivo, como os deslizes: a borda superior é aquela para a qual um deslize para cima se move.

- No modo tela de costas, a borda esquerda fica à sua esquerda quando você segura o dispositivo, que é o lado direito da tela visto de frente.
- No modo de mesa, a borda inferior é a mais próxima de você.
- Nos modos reglete e punção, as bordas são as da tela como ela é exibida.
- Quando os pontos giram com o dispositivo, as bordas giram com eles.

Larguras que juntas cobrem toda a largura ou toda a altura do teclado não são aplicadas.

#### Idiomas do braille {#braille-keyboard-languages}

- **Idiomas**: as tabelas braille que o teclado e as linhas braille podem usar. Escolha **Adicionar um idioma** para adicionar um. O braille japonês precisa de um dicionário de cerca de 15 MB, que o SandFly baixa quando você adiciona o idioma. **Romeno** é braille integral de 6 pontos: pontos 46 letra maiúscula, pontos 56 palavra em maiúsculas, pontos 3456 sinal de número, pontos 2356 parênteses e sinais UEB para operadores; **Braille computacional de oito pontos em romeno** usa uma cela de 8 pontos por caractere. **Indonésio** segue o padrão indonésio, com o Tusing como braille abreviado: ponto 6 letra maiúscula, pontos 3456 sinal de número, ponto 2 separador de milhares e pontos 46 vírgula decimal. **Africâner** segue o Código Braille Unificado da África do Sul: o braille integral é o UEB grau 1, e o braille abreviado tem as contrações do africâner. **Georgiano** é braille integral de 6 pontos, com os pontos 3456 como sinal de número. **Adicionar um idioma** > **Braille Unicode**, no fim da lista, tem **Braille Unicode** e **Braille de oito pontos Unicode**, que digitam cada cela como o caractere braille Unicode dela, como ⠞ para os pontos 2, 3, 4 e 5; um espaço é a cela braille vazia U+2800, que o SandFly fala como "célula braille vazia". Eles servem apenas para digitar e não são opções de **Idioma de leitura preferido** nas linhas braille.
- **Idioma de digitação preferido**: a tabela com que o teclado começa.
- **Grau de braille preferencial**: **Braille abreviado** ou **Braille integral**. O padrão é o integral.

Para mudar para o próximo idioma enquanto você digita, mantenha os pontos 4, 5 e 6 e deslize para baixo. O SandFly ativa ou desativa o braille abreviado como estava quando você usou esse idioma pela última vez e anuncia o idioma e o grau. A fala muda para o seu primeiro perfil de voz nesse idioma, se você tiver um, e volta para **Padrão do SandFly** quando o novo idioma não tem nenhum. O braille Unicode mantém a voz em uso. Veja [](#speech). O teclado falado dos caracteres que você digita e exclui é lido na voz do idioma da tabela, quando o idioma está em **Fala** > **Vozes por idioma** e **Alternar idioma automaticamente** está ativado. Veja [](#speech-voices-by-language).

**Braille** > **Teclado em braille** > **Idiomas** > **Tabelas importadas** lista as tabelas braille do liblouis que você importou de arquivos, e os arquivos que elas incluem. Cada tabela é um idioma do teclado em braille e das linhas braille.

1. Escolha **Importar de arquivo**.
2. Selecione a tabela, um arquivo `.ctb`, `.utb` ou `.tbl`, junto com os arquivos `.cti`, `.uti` e `.dis` que ela inclui e que não são tabelas do liblouis embutidas.

O SandFly compila cada tabela com o liblouis antes de importar os arquivos e não importa nenhum deles se uma tabela inclui um arquivo que está faltando ou que não compila. Uma nova tabela importada é adicionada a **Idiomas**. Para adicioná-la de novo depois de removê-la, escolha **Adicionar um idioma** > **Tabelas importadas**. Importar um arquivo com o nome de um arquivo importado o substitui. Um arquivo pode ter no máximo 4 MB, e pode haver no máximo 30 tabelas, 200 arquivos e 32 MB no total. Uma tabela que o liblouis leva mais de 2 minutos para compilar não é importada. Uma tabela grande pode levar um minuto ou mais para compilar na primeira vez que o teclado em braille ou uma linha braille a usa depois que o SandFly inicia. Para excluir uma tabela ou um arquivo, escolha-o e depois **Excluir**.

A tabela recebe o nome da linha `#-display-name:` dela ou, se não houver, o nome do arquivo sem a extensão. Uma tabela com `#+dots: 8` usa o teclado de oito pontos, uma com `#+contraction: full` ou `#+contraction: partial` é digitada como braille abreviado, e uma com `#+language:` muda o idioma da voz e do teclado como as outras tabelas fazem. As tabelas importadas não fazem parte dos backups dos ajustes.

#### Caracteres braille personalizados {#braille-keyboard-custom-characters}

**Braille** > **Teclado em braille** > **Caracteres braille personalizados** lista caracteres ou textos digitados com celas braille que você escolhe, cada um para uma tabela braille. Uma entrada tem precedência sobre as regras da tabela, no teclado em braille e em uma linha braille, para a digitação e para o braille mostrado.

1. Escolha **Adicionar caractere**.
2. Digite o **Caractere ou texto**.
3. Digite os **Pontos** de cada cela, com as celas separadas por hifens, como `2356` ou `456-2356`.
4. Escolha a **Tabela braille**.

Digitar um caractere de novo para a mesma tabela substitui a entrada anterior. Regras da tabela que cobrem mais celas, como as contrações, e regras para caracteres dentro de números ainda podem ter precedência. **Exportar para arquivo** e **Importar de arquivo** salvam e leem a lista como um arquivo de itens; veja [](#api-item-files).

#### Pesquisar emojis {#braille-keyboard-emoji}

1. Mantenha os pontos 4, 5 e 6 e deslize para a direita.
2. Digite palavras do nome do emoji em braille integral do idioma do teclado. O SandFly lê cada caractere e o primeiro emoji cujo nome contém todas as palavras, com o número de resultados. Um caractere que não deixa nenhum emoji é descartado.
3. Deslize para baixo ou para cima para ir ao emoji seguinte ou ao anterior. Deslize para a direita para um espaço entre palavras e para a esquerda para excluir.
4. Deslize para a direita com dois dedos para inserir o emoji. A pesquisa continua aberta para outro.

Qualquer outro gesto fecha a pesquisa. Os nomes são os nomes do Unicode CLDR no idioma da tabela braille, ou em inglês onde o CLDR não tem nenhum. Variações de tom de pele não são oferecidas, e uma pesquisa encontra no máximo 100 emojis.

#### Ditar {#braille-keyboard-dictate}

1. Mantenha o ponto 4 e deslize para a direita. Toca um sinal sonoro e a gravação começa.
2. Fale.
3. Mantenha o ponto 4 e deslize para a direita de novo. Toca um segundo sinal sonoro e o SandFly digita o texto no cursor, depois do braille digitado até então.

O teclado em braille continua aberto. O ditado usa os ajustes em **Digitação** > **Ditado**; veja [](#typing-dictate). Para alterar o gesto, vá para **Braille** > **Teclado em braille** > **Gestos** > **Controles básicos** > **Ditar**.

#### Sugestões de preenchimento automático {#braille-keyboard-suggestions}

Alguns apps mostram sugestões para o texto que você digita, como contatos filtrados pelo nome digitado no campo de destinatário do Mensagens, a lista suspensa de um campo ou sugestões de preenchimento automático e de lista de dados em páginas da web. O teclado em braille as cobre, então tem gestos para elas:

| Gesto | Ação |
| --- | --- |
| Manter os pontos 5 e 6, deslizar para baixo | Próxima sugestão de preenchimento automático |
| Manter os pontos 5 e 6, deslizar para cima | Sugestão de preenchimento automático anterior |
| Manter os pontos 5 e 6, deslizar para a direita | Escolher sugestão de preenchimento automático |

Os gestos de próxima e anterior leem a sugestão. Na primeira ou na última sugestão, o SandFly a lê de novo. **Escolher sugestão de preenchimento automático** digita no campo o braille digitado até então, clica na sugestão para a qual você se moveu, ou na primeira, e a lê. Sem sugestões, o SandFly anuncia "Nenhuma sugestão de preenchimento automático". Manter os pontos 2 e 3 funciona do mesmo jeito.

Com **Braille** > **Teclado em braille** > **Sugestões de palavras** ativado, os mesmos gestos percorrem sugestões de palavras onde o app não mostra sugestões de preenchimento automático: correções e palavras mais longas para a palavra que você digita, como "teclado" para "tecl", a partir das listas de palavras do teclado do SandFly. **Escolher sugestão de preenchimento automático** digita no campo o braille digitado até então, coloca no lugar da palavra a sugestão de palavra para a qual você se moveu, ou a primeira, seguida de um espaço, e a lê. Onde o app mostra sugestões de preenchimento automático, os gestos percorrem essas. **Sugestões de palavras** vem desativado por padrão.

Com **Braille** > **Teclado em braille** > **Sugestões da próxima palavra** também ativado, depois de uma palavra e um espaço, ou no início de uma frase, os gestos percorrem as palavras mais prováveis de vir a seguir, como "favor" depois de "por", e **Escolher sugestão de preenchimento automático** digita a palavra com um espaço depois dela. Isso precisa do modelo de contexto do idioma, que vem com o dicionário baixado: defina **Digitação** > **Ortografia** > **Corretor ortográfico** como **Dicionário baixado** e escolha **Baixar dicionário**. **Sugestões da próxima palavra** vem desativado por padrão.

As sugestões de palavras usam a lista de palavras do idioma de digitação em braille, ou o **Idioma da lista de palavras** quando é o mesmo idioma, como o inglês (Reino Unido) com o Braille Unificado Inglês. Idiomas de digitação em braille sem uma lista de palavras não têm sugestões de palavras. Valem os ajustes do corretor ortográfico em **Digitação** > **Ortografia**. As sugestões de palavras não são usadas em campos de senha, de endereço de e-mail, de endereço da web e de número, nem em campos marcados para não ter sugestões. Veja [](#keyboards-word-suggestions).

Quando o número de sugestões muda enquanto você digita, o SandFly o anuncia, como "3 sugestões de preenchimento automático". Para desativar isso, desative **Braille** > **Teclado em braille** > **Anunciar sugestões de preenchimento automático**. Vem ativado por padrão.

O SandFly considera como sugestões uma janela flutuante sobre o app, como uma lista suspensa, ou então a primeira lista depois do campo de edição na janela dele. Só as sugestões que estão na tela podem ser alcançadas; o número anunciado pode incluir sugestões mais abaixo na lista. Para alterar os gestos, vá para **Braille** > **Teclado em braille** > **Gestos** > **Controles básicos**.

#### Abreviações {#braille-keyboard-abbreviations}

Com **Braille** > **Teclado em braille** > **Expandir abreviações** ativado, um espaço ou uma nova linha digitados depois de uma abreviação colocam no lugar dela o texto que ela representa, e o SandFly diz o texto. A abreviação é comparada com o texto para o qual o braille foi traduzido, não com as células, por isso funciona em braille integral e abreviado com qualquer tabela braille. Pode haver pontuação entre elas: almt. seguido de um espaço digita o texto seguido de ". ". **Expandir abreviações** vem desativado por padrão.

Para desfazer uma expansão, deslize para a esquerda, o gesto padrão de excluir, logo depois dela. A abreviação volta como foi digitada, com o espaço ou a nova linha, e o SandFly diz "almt, expansão desfeita". **Enviar texto** deixa uma abreviação no fim do texto como foi digitada.

**Braille** > **Teclado em braille** > **Abreviações** abre a lista de abreviações do teclado do SandFly, também em **Digitação** > **Teclado físico** > **Abreviações**: as abreviações que você adiciona ali funcionam com os dois teclados. Elas são expandidas como no teclado do SandFly, incluindo as regras para maiúsculas; veja [](#keyboards-abbreviations). As contrações UEB do teclado do SandFly não são usadas, já que as tabelas braille têm as próprias. As abreviações não são usadas em campos de senha, de endereço de e-mail, de endereço da web e de número, nem em campos marcados para não ter sugestões.

#### Outros ajustes do teclado em braille {#braille-keyboard-settings}

Em **Braille** > **Teclado em braille**:

- **Trocar pontos esquerdo e direito**: os pontos 1, 2 e 3 trocam de lugar com os pontos 4, 5 e 6. Desativado por padrão.
- **Trocar pontos superiores e inferiores**: o ponto 1 troca de lugar com o ponto 3, e o ponto 4 com o ponto 6. Desativado por padrão. Você pode ativar as duas trocas.
- **Sons de digitação**: toca um som para cada caractere, e um som para cada um de espaço, excluir e nova linha, no volume de som do SandFly. Um tema sonoro pode substituí-los. Desativado por padrão. Veja [](#sound).
- **Falar "Enviando texto"**: anuncia "Enviando texto" quando você envia o texto com um deslize para cima com dois dedos. Ativado por padrão.
- **Manter o teclado aberto após o envio**: o teclado em braille continua aberto depois que Enviar texto pressiona o botão de enviar ao lado do campo. Desativado, ele se oculta depois de cada Enviar texto. Desativado por padrão.
- **Anunciar sugestões de preenchimento automático**: anuncia o número de sugestões de preenchimento automático do app quando ele muda. Ativado por padrão. Veja [](#braille-keyboard-suggestions).
- **Sugestões de palavras**: os gestos de sugestão de preenchimento automático percorrem correções e palavras mais longas para a palavra digitada onde o app não mostra sugestões. Desativado por padrão. Veja [](#braille-keyboard-suggestions).
- **Sugestões da próxima palavra**: com **Sugestões de palavras** ativado, os gestos percorrem as palavras prováveis de vir a seguir depois de uma palavra e um espaço. Desativado por padrão. Veja [](#braille-keyboard-suggestions).
- **Expandir abreviações**: um espaço ou uma nova linha depois de uma abreviação de **Abreviações** coloca no lugar dela o texto que ela representa. Desativado por padrão. Veja [](#braille-keyboard-abbreviations).
- **Abreviações**: as abreviações e o texto que cada uma representa, a mesma lista de **Digitação** > **Teclado físico**. Veja [](#braille-keyboard-abbreviations).
- **Voltar ao teclado anterior**: quando você oculta o teclado em braille com **Ocultar teclado**, ou sai do campo de edição dele, o SandFly volta para o teclado que você usava antes. **Usar o próximo teclado** também volta para ele. Enviar texto, desligar a tela e girar a tela não mudam o teclado. Abra o teclado em braille de novo com **Usar teclado em braille**. Não vale enquanto uma linha braille está conectada. Desativado por padrão.
- **Colocar frases em maiúscula**: digita a primeira letra de uma frase como maiúscula, no início de um campo, depois de uma nova linha e depois de um ponto final, ponto de interrogação ou ponto de exclamação seguido de um espaço. Não altera campos de senha, de endereço de e-mail, de endereço da web nem de número. Desativado por padrão.

O teclado em braille usa os mesmos efeitos de vibração do resto do SandFly. Enviar texto vibra como ao fechar ou trocar o teclado. Excluir um caractere tem uma vibração própria. Excluir em um campo vazio toca uma vibração suave que se apaga aos poucos.

Enquanto o teclado em braille está visível, os gestos executam apenas comandos que não abrem nenhuma janela, como navegação, controles de leitura e **Ditar**, para que nenhuma janela se abra sobre o teclado. Os comandos braille ainda abrem sobre ele. Veja [](#braille-commands).

### Comandos braille {#braille-commands}

Os comandos braille permitem executar comandos do SandFly digitando células braille na tela, como no teclado braille. Com os comandos braille, você também pode pesquisar um app pelo nome, localizar texto na tela e digitar em campos de edição. Os comandos braille exigem o Android 11 ou posterior e não estão disponíveis em relógios.

#### Usar os comandos braille {#braille-commands-use}

Para mostrar os comandos braille, faça uma destas coisas:

- Execute o comando **Comandos braille**, no grupo **Braille** de **Comandos**. Ele não tem gesto por padrão. Veja [](#commands).
- No teclado braille, mantenha pressionados os pontos 4, 5 e 6 e deslize para a esquerda.

Toca um sinal sonoro, e o SandFly anuncia "Comandos braille", com o nome do perfil de comandos braille em uso. Os pontos cobrem a tela, dispostos como no teclado braille. Digite uma célula para executar o comando dela. Para uma célula sem comando, o SandFly anuncia "Nenhum comando para" e os pontos.

Os comandos braille continuam abertos depois de cada comando, até você deslizar para baixo com dois dedos ou a tela apagar. Um comando que abre um menu ou uma caixa de diálogo do SandFly sobre eles os fecha. Eles não aparecem sobre a tela de bloqueio.

Mantenha pressionados os pontos 4, 5 e 6 e deslize para a esquerda para passar ao próximo modo: dos comandos braille para a pesquisa de apps, depois para a digitação quando um campo de edição está ativo e, caso contrário, de volta aos comandos braille.

No Android 13 e posterior, os pontos continuam na tela para digitar. Quando um campo de edição recebe entrada, como depois de você ativá-lo com os pontos 3 6, o SandFly anuncia "Digitação", e as células digitam no campo com a tabela braille e o grau do teclado em braille. Os gestos são os do teclado em braille, e os gestos que receberam comandos do SandFly os executam; veja [](#braille-keyboard-gestures). Quando o campo deixa de receber entrada, os comandos braille voltam a aparecer. Os outros teclados na tela ficam ocultos enquanto os pontos aparecem, e o teclado em uso não muda.

No Android 12 e anterior, a digitação passa para o teclado em braille, e os comandos braille voltam a aparecer quando ele fecha.

Nos comandos braille, deslizar para a direita e para a esquerda vai para o próximo item e para o anterior, deslizar para cima e para baixo move pelo controle de leitura, deslizar com três dedos para a direita e para a esquerda escolhe o controle de leitura, e deslizar para cima com três dedos abre o menu do SandFly, seguindo os gestos do teclado em braille para espaço, excluir, o cursor, a granularidade e as opções.

As células padrão são os acordes com Espaço de uma linha braille sem o Espaço, de modo que uma célula executa o que Espaço com os mesmos pontos executa em uma linha braille. Veja [](#braille-displays-commands). As células padrão são:

| Célula | Comando |
| --- | --- |
| Ponto 1 | **Item anterior** |
| Ponto 4 | **Próximo item** |
| Pontos 1 2 | **Voltar** |
| Pontos 1 6 | **Localizar texto anterior** |
| Pontos 2 3 | **Controle de leitura anterior** |
| Pontos 2 5 | **Localizar próximo texto** |
| Pontos 2 6 | **Mover o controle de leitura para baixo ou para frente** |
| Pontos 3 4 | **Pesquisa direta** |
| Pontos 3 5 | **Mover o controle de leitura para cima ou para trás** |
| Pontos 3 6 | **Ativar** |
| Pontos 4 5 | **Pressionar Tab** |
| Pontos 5 6 | **Próximo controle de leitura** |
| Pontos 1 2 3 | **Focar no primeiro item na tela** |
| Pontos 1 2 4 | **Localizar texto** |
| Pontos 1 2 5 | **Página inicial** |
| Pontos 1 3 4 | **Abrir o menu do SandFly** |
| Pontos 1 3 5 | **Rolar para a frente** |
| Pontos 1 5 6 | **Iniciar ou pausar mídia** |
| Pontos 2 3 4 | **Ativar ou desativar a fala** |
| Pontos 2 4 5 | **Pressionar Shift+Tab** |
| Pontos 2 4 6 | **Rolar para trás** |
| Pontos 3 5 6 | **Tocar e segurar** |
| Pontos 4 5 6 | **Focar no último item na tela** |
| Pontos 1 2 3 4 | **Todos os apps** |
| Pontos 1 2 3 5 | **Visão geral** |
| Pontos 1 2 5 6 | **Janela anterior** |
| Pontos 1 3 4 5 | **Notificações** |
| Pontos 2 3 4 5 | **Próxima janela** |
| Pontos 1 2 3 4 5 | **Configurações Rápidas** |

**Localizar texto**, **Localizar próximo texto**, **Localizar texto anterior** e **Ativar** usam células que não executam nada em uma linha braille.

#### Pesquisar um app {#braille-commands-apps}

Na pesquisa de apps, digite o nome de um app em braille integral do idioma do teclado braille. O SandFly anuncia o primeiro app cujo nome, ou uma palavra dele, começa com as letras digitadas, como "Calendário, 1 de 3". Uma célula que não corresponde a nenhum app é descartada, e o SandFly anuncia "Nenhum app".

- Deslize para baixo ou para cima para ir ao próximo app ou ao app anterior.
- Deslize para a esquerda para apagar a última célula e deslize para a esquerda com dois dedos para limpar.
- Deslize para cima com dois dedos para abrir o app, ou deslize para cima com três dedos para abri-lo em tela dividida. Quando você entrou na pesquisa de apps a partir dos comandos braille, os comandos braille voltam a aparecer sobre o app.
- Deslize para a direita para listar os atalhos do app, que tocar e segurar o ícone dele na tela inicial mostra, como uma nova mensagem. O SandFly anuncia o primeiro atalho, como "Escrever, 1 de 3", ou "Nenhum atalho". Deslize para baixo ou para cima para ir ao próximo atalho ou ao anterior, deslize para cima com dois dedos para abri-lo e deslize para a esquerda para voltar ao app. Digitar uma célula também volta à pesquisa de apps. Os atalhos que um app adiciona enquanto está em execução aparecem como nos comandos de **Atalhos de apps**; veja [](#gestures-app-shortcuts).
- Mantenha pressionados os pontos 4, 5 e 6 e deslize para baixo para passar ao próximo idioma do teclado braille, como no teclado braille. As células digitadas até então são apagadas.
- Deslize para baixo com dois dedos para fechar.

A pesquisa de apps fecha após 15 segundos sem toque. Para abrir a pesquisa de apps diretamente, execute **Digitar o nome de um app em braille para abri-lo**, no grupo **Ações do sistema** de **Comandos**. Para digitar o nome de um app em um teclado físico, veja [](#keyboards-app-search).

#### Localizar texto na tela {#braille-commands-find}

**Localizar texto**, **Localizar próximo texto** e **Localizar texto anterior** estão no grupo **Braille** de **Comandos** e têm células braille por padrão.

1. Execute **Localizar texto**. O SandFly anuncia "Digite o texto a localizar".
2. Digite o texto em braille integral. Deslize para a direita para inserir um espaço, deslize para a esquerda para apagar e deslize para a esquerda com dois dedos para limpar. Mantenha pressionados os pontos 4, 5 e 6 e deslize para baixo para passar ao próximo idioma do teclado braille, o que limpa o texto digitado até então.
3. Deslize para cima ou para a direita com dois dedos. O foco vai para o próximo item que contém o texto.

**Localizar texto** continua a partir do topo da tela quando chega ao fim, e o SandFly anuncia "Voltou ao início". **Localizar próximo texto** e **Localizar texto anterior** procuram o mesmo texto de novo, depois ou antes do item com foco, sem voltar ao início. Quando nenhum texto foi localizado ainda, eles começam como **Localizar texto**. Deslize para baixo com dois dedos para sair sem localizar. O SandFly guarda o texto até os comandos braille fecharem.

#### Digitar um comando {#braille-commands-command-line}

**Digitar um comando em braille**, no grupo **Ações do sistema** de **Comandos**, executa um comando de voz digitado em braille. Ele não tem gesto por padrão, e você pode dar a ele uma célula braille. Veja [](#braille-commands-cells).

1. Execute **Digitar um comando em braille**. O SandFly anuncia "Digite um comando".
2. Digite o comando em braille integral, como "ligar para Ana" ou o nome de uma macro. Deslize para a direita para inserir um espaço, deslize para a esquerda para apagar e deslize para a esquerda com dois dedos para limpar. Mantenha pressionados os pontos 4, 5 e 6 e deslize para baixo para passar ao próximo idioma do teclado em braille, o que limpa o texto digitado até então.
3. Deslize para cima ou para a direita com dois dedos. O comando é executado como as mesmas palavras ditas como comando de voz. Veja [](#voice-commands-typed).

Deslize para cima com um dedo para o comando digitado antes, e de novo para os mais antigos, e deslize para baixo para os mais recentes. O SandFly guarda os últimos 20 comandos digitados em braille ou em um teclado até o SandFly parar.

Deslize para baixo com dois dedos para fechar sem executar um comando, e o SandFly anuncia "Entrada de comando fechada". Quando você começou a partir dos comandos braille, os comandos braille voltam a aparecer no lugar, também depois que o comando é executado. A linha de comando fecha após 15 segundos sem toque.

#### Alterar as células {#braille-commands-cells}

Vá para **Braille** > **Comandos braille**. A tela lista cada célula com seu comando, como "Pontos 1 2 5: Página inicial".

- Para adicionar uma célula, escolha **Adicionar comando braille**, escolha um grupo e um comando e digite a célula. O SandFly mostra os pontos para digitá-la.
- Para alterar uma célula, escolha-a e depois **Escolher comando**, **Alterar célula braille** ou **Remover**.
- Se a célula já executa outro comando, uma caixa de diálogo oferece usá-la para o novo comando. Escolha **Substituir**.
- **Redefinir para o padrão**, mostrado depois que você altera as células, devolve às células seus valores padrão.

Você também pode atribuir uma célula a um comando na tela dele em **Comandos**, na seção **Células braille**. Veja [](#commands).

#### Comandos braille em apps e perfis {#braille-commands-profiles}

Uma célula executa o comando do perfil de comandos braille em uso; se não houver, o comando que o app em primeiro plano atribui a ela; se também não houver, o comando padrão.

- **Comandos braille em apps**: escolha **Adicionar app**, escolha um app e adicione células como nos padrões. Em um app, **Não atribuído** impede que uma célula execute o comando padrão. **Remover app** remove o app e suas células, depois que você confirma quando ele tem mais de uma célula.
- **Perfis de comandos braille**: escolha **Adicionar perfil de comandos braille**, digite um nome e adicione células. Em um perfil, escolha **Renomear** ou **Excluir perfil de comandos braille**.
- **Perfil de comandos braille em uso**: aparece quando há um perfil. Escolha **Padrão** ou um perfil.

Os comandos **Escolher perfil de comandos braille**, **Próximo perfil de comandos braille** e **Perfil de comandos braille anterior** estão no grupo **Braille** de **Comandos**, e cada perfil tem um comando **Usar perfil de comandos braille** no grupo **Perfis de comandos braille**. Você pode atribuir a eles gestos, teclas ou células braille. Veja [](#commands).

### Linhas braille {#braille-displays}

O SandFly mostra texto em linhas braille atualizáveis e recebe comandos e digitação pelas teclas delas. Ele é compatível com linhas conectadas por Bluetooth ou USB e com linhas fornecidas por outros apps.

No Android 13 e posterior, o que você digita na linha vai para o campo de edição em foco com qualquer teclado em uso, e conectar uma linha não muda o teclado. No Android 12 e anterior, digitar na linha exige o teclado em braille, e o SandFly muda para ele quando uma linha se conecta.

#### Conectar uma linha braille {#braille-displays-connect}

1. Vá para **Braille** > **Linha braille**.
2. Ative **Usar a linha braille**. Se o SandFly precisa de uma permissão, como Dispositivos próximos, ou se o Bluetooth está desativado, um aviso no topo mostra o que fazer.
3. Ative o Bluetooth na linha ou conecte-a com um cabo USB.
4. Em **Dispositivos**, escolha a linha e depois **Conectar**. Se a linha não aparece na lista, escolha **Procurar novo dispositivo**.

Uma linha da lista fica **Ativo** quando está conectada, **Salvo, disponível** ou **Disponível** quando pode se conectar, ou **Salvo** quando está fora de alcance. Escolha uma linha salva para **Desconectar** ou **Esquecer** a linha. Com **Conexão automática** ativada, as linhas salvas se conectam quando estão por perto. Ela vem ativada por padrão.

No Android 15 e posterior, o SandFly também se conecta a linhas que usam o padrão HID braille, por Bluetooth ou USB. A lista mostra todos os dispositivos Bluetooth que oferecem HID, então outros dispositivos HID, como teclados, podem aparecer nela; ao conectar, o SandFly confere se o dispositivo é uma linha braille. Um dispositivo USB que o SandFly não conhece, mas que pode ser uma linha braille HID, se conecta quando é ligado enquanto **Usar a linha braille** está ativado e nenhuma linha está conectada; o Android pede permissão para o SandFly usá-lo. Teclados e mouses não são testados.

As linhas EuroBraille são compatíveis, incluindo b.note, b.note 2, b.book e b.book 2, com seus teclados e teclas de navegação.

#### Linhas braille de várias linhas {#braille-displays-multi-line}

O SandFly usa todas as linhas de uma linha braille com várias fileiras de celas.

- **Canute 360** (USB) e linhas braille com várias fileiras que usam o padrão HID para braille, como a Monarch: a fileira de cima é a linha braille. As fileiras abaixo dela mostram o resto do item e depois os itens que vêm em seguida na tela, cada um começando em uma nova fileira. A rolagem avança uma página. Quando o resto do item está sendo mostrado, rolar para baixo vai para o primeiro item que a página não mostra por inteiro. Em uma Canute, a tecla à esquerda de uma fileira vai para o item dessa fileira; a tecla da fileira de cima ativa o item. Voltar e Avançar rolam, Menu ativa, Menu com Voltar ou Avançar vai para o item anterior ou para o próximo, e Atualizar com Voltar ou Avançar vai para o topo ou para o fim da página. Ajuda abre a ajuda da linha braille, e Ajuda com Voltar, Menu ou Avançar volta, vai para a tela inicial ou abre o menu do SandFly. O cursor não pisca em uma Canute, porque as fileiras dela se atualizam devagar.
- **Dot Pad** (USB ou Bluetooth): a linha de texto braille é a linha braille. **Área gráfica do Dot Pad** define o que a área de pinos acima dela mostra: **Texto**, o resto do item e os itens seguintes em 7 fileiras de braille, ou **Imagem do item em foco**, uma imagem tátil do item em foco feita a partir da tela. Um Dot Pad se conecta por Bluetooth sem pareamento. As teclas de rolagem dele rolam. Das quatro teclas de função, F1 e F4 vão para o item anterior e para o próximo, F2 e F3 rolam, F1 com F4 ativa, e F2 com F3 volta.

**Mostrar os itens seguintes em linhas braille de várias linhas** desativa os itens depois do item em foco, para que as outras fileiras mostrem só o resto do item. Vem ativado por padrão.

Limitações: as imagens são feitas a partir da tela só pelo contraste, então fotos aparecem como contornos e formas. Um Dot Pad sem linha de texto braille usa a área de pinos como fileiras de texto. As teclas de roteamento em fileiras que não sejam a de cima só funcionam onde a linha braille as informa.

#### Ajustes da linha braille {#braille-displays-settings}

Em **Braille** > **Linha braille**, o grupo **Idiomas e comandos** tem:

- **Idiomas**: as tabelas braille em uso, compartilhadas com o teclado braille. Veja [](#braille-keyboard-languages).
- **Idioma de leitura preferido** e **Idioma de digitação preferido**: as tabelas para o texto mostrado na linha e para a digitação nela. Enquanto você digita em braille Unicode, a linha mostra o texto do campo no idioma de leitura.
- **Tabela braille secundária**: uma segunda tabela, escolhida entre **Idiomas**, para caracteres que a tabela do idioma de leitura não define, como caracteres chineses em texto em inglês. As outras letras do mesmo alfabeto em uma palavra com esse caractere, como uma palavra grega com acento, também são mostradas nela. Os campos de edição, a digitação e o teclado braille usam apenas os idiomas de leitura e de digitação. **Nenhuma** por padrão.
- **Grau de braille preferencial**: **Braille abreviado** ou **Braille integral**.
- **Mostrar a palavra do cursor em braille integral**: em braille abreviado, mostra em braille integral a palavra do cursor de um campo de edição. Desativado por padrão.
- **Código braille matemático**: **Nemeth** ou **UEB técnico**, para equações e LaTeX na linha. **Nemeth** por padrão quando o idioma do dispositivo é inglês (Estados Unidos); caso contrário, **UEB técnico**. Veja [](#reading-math). Para percorrer uma equação com as teclas da linha, veja [](#reading-math-explore).
- **Mostrar LaTeX como matemática**: mostra o LaTeX em itens que não são campos de edição como braille matemático, Nemeth entre os indicadores de abertura e fechamento do Código Nemeth. Vem ativado por padrão; desativado, mostra os caracteres do LaTeX.
- **Mostrar letras estilizadas como letras simples**: mostra letras e dígitos estilizados com caracteres Unicode, como letras matemáticas em negrito, itálico, cursivas ou de traço duplo (𝐁, 𝑥, ℝ), letras de largura total, letras circuladas e ligaduras como ﬁ, como as letras simples. As tabelas braille não têm células para esses caracteres. Ativado por padrão. Os campos de edição mostram o texto como ele é.
- **Comandos da linha braille**: as teclas de cada comando. Veja [](#braille-displays-keys).
- **Elementos em braille**: as abreviações que a linha mostra para elementos na tela, como "btn" para um botão ou "lnk" para um link.
- **Praticar comandos da linha braille**: com uma linha conectada, pressione uma tecla para ouvir o comando dela.

O grupo **Geral** tem:

- **Conexão automática**: veja [](#braille-displays-connect).
- **Ocultar o teclado na tela**: mantém ocultos os outros teclados na tela enquanto uma linha braille está conectada. No Android 12 e anterior, o teclado em braille continua mostrando sua faixa, porque a digitação na linha chega aos campos de edição por meio dele. Desativado por padrão.
- **Mostrar a fala na linha braille**: a linha mostra o que o SandFly fala em vez do item em foco, também enquanto a fala está desativada. A fala enfileirada em até 2 segundos é acrescentada ao que aparece; as outras falas substituem o que aparece. Os campos de edição continuam mostrando o texto deles enquanto você digita neles. O comando **Ativar ou desativar a fala na linha braille**, no grupo **Braille** de **Comandos**, ativa e desativa o ajuste. Desativado por padrão.
- **O braille segue**: com o que o foco do braille, o item que a linha mostra, se move. Veja [](#braille-displays-object-navigation).
- **Desativar a fala enquanto uma linha braille estiver conectada**: a fala do SandFly é desativada quando uma linha se conecta e ativada de novo quando ela se desconecta, a menos que você tenha ativado a fala nesse meio-tempo. Desativado por padrão.
- **Bloquear o toque enquanto uma linha braille estiver conectada**: o toque é bloqueado quando uma linha se conecta e desbloqueado quando ela se desconecta, no Android 13 e posterior; veja [](#touch-lock). O comando **Bloquear ou desbloquear o toque** e as duas teclas de volume o desbloqueiam até a linha se conectar de novo. Desativado por padrão.
- **Formar celas um ponto por vez**: cada pressionamento de teclas de pontos adiciona os pontos dele a uma célula, ou os tira quando pressionadas de novo, e o SandFly diz os pontos, como "Pontos 1 4". Espaço digita a célula. O ponto 7 limpa uma célula em formação; sem pontos, o ponto 7 exclui e o ponto 8 pressiona Enter como de costume. Espaço com pontos executa o comando dele como de costume. Desativado por padrão.
- **Falar o caractere da tecla de roteamento**: em um campo de edição, uma tecla de roteamento fala o caractere para o qual move o cursor. Desativado por padrão; os campos de senha nunca são falados.
- **Visão geral de itens**: veja [](#braille-displays-item-overview).
- **Mostrar os itens seguintes em linhas braille de várias linhas** e **Área gráfica do Dot Pad**: veja [](#braille-displays-multi-line).
- **Rolagem automática**: avança a linha em uma velocidade definida. Pressione Espaço com os pontos 1, 2, 4, 5 e 6 para ativá-la ou desativá-la, e o ponto 4 ou o ponto 1 para aumentar ou diminuir a duração. **Ajustar automaticamente a duração da exibição** muda a duração conforme o tamanho do texto, e **Duração padrão da exibição** a define.
- **Linhas de outros apps**: veja [](#braille-displays-other-apps).
- **Apps que usam a linha braille**: veja [](#braille-display-for-apps).
- **Configurações avançadas**: **Reverter botões de mover para cima e para baixo**, **Mostrar saída de braile na tela**, **Duração da mensagem** (**Curta**, **Média**, **Longa** ou **Até ser dispensada**, que mantém uma mensagem na linha até você pressionar uma tecla), **O cursor pisca a cada** (de **Nunca** a 2 segundos; o padrão é 0,75 segundo), **Célula de status** (veja [](#braille-displays-status-cell)), **Quebra de palavras**, ativado por padrão, que termina uma linha antes de uma palavra que não cabe e, quando desativado, preenche a linha, com o resto da palavra na linha seguinte (os campos de edição sempre mantêm as palavras inteiras), **Pontos do cursor** (**Pontos 7 e 8**, **Ponto 8** ou **Todos os pontos**), **Pontos do cursor de revisão**, as mesmas opções para o cursor de revisão quando **O braille segue** está em **Cursor de revisão** (**Todos os pontos** por padrão), **Mostrar o cursor em itens não editáveis** (ativado por padrão), **Mostrar mensagens do dispositivo**, que mostra na linha mensagens como notificações e chamadas recebidas, e **Salvar mensagens do dispositivo**, que guarda uma lista delas para abrir com Espaço e os pontos 1, 3, 4, 5 e 6.

O comando **Acessar configurações da linha braille**, no grupo **Braille** de **Comandos**, abre estes ajustes. Os atalhos de teclado **Trocar entre braille abreviado (grau 2) e integral (grau 1)** e **Mostrar ou ocultar braille na tela para as linhas conectadas** alteram o grau do braille e **Mostrar saída de braile na tela** a partir de um teclado físico. Veja [](#appendix-keyboard-shortcuts).

#### Visão geral de itens {#braille-displays-item-overview}

**Visão geral de itens** mostra o item em foco e os itens depois dele na linha braille, cada um no número de células que você escolher, de **6 células por item** a **20 células por item**, com uma célula em branco entre os itens. Rolar a linha vai para o item anterior ou para o próximo. Uma tecla de roteamento em outro item move o foco para ele; mantida pressionada, toca e segura o item. Os campos de edição e as mensagens aparecem como de costume. As linhas braille de várias linhas mostram os itens seguintes nas fileiras delas no lugar. **Ativar ou desativar a visão geral de itens**, no grupo **Configurações de braille** dos comandos da linha braille, ativa o recurso com o último número de células; ele não tem teclas até você atribuí-las. Desativado por padrão.

#### Célula de status {#braille-displays-status-cell}

**Célula de status**, em **Configurações avançadas**, mostra o estado do SandFly em uma célula: **Extremidade esquerda** ou **Extremidade direita** da linha braille, que então fica com uma célula a menos para o texto. Em uma linha com células de status, o SandFly usa a primeira célula de status no lugar. Em uma linha braille de várias linhas, a célula de status fica na primeira fileira. Os pontos dela:

| Ponto | Significado |
| --- | --- |
| 1 | Mais texto antes: rolar a linha para trás mostra mais do item |
| 4 | Mais texto depois: rolar a linha para a frente mostra mais do item |
| 2 | O modo de navegação está ativado |
| 5 | Braille abreviado |
| 7 | A fala do SandFly está desativada |
| 8 | Control, Alt ou Shift está ativado para a próxima tecla |

A tecla de roteamento da célula de status fala o que os pontos dela significam.

**Braille dividido**, em **Configurações avançadas**, mostra outro texto em uma parte da linha enquanto o resto mostra a tela: **Fala**, o que o SandFly fala, ou **Legenda Instantânea**, o fim das legendas da Legenda Instantânea à medida que mudam. Ele ocupa a metade direita da linha braille, depois de uma célula com os pontos 4 5 6 8, ou a última fileira de uma linha braille de várias linhas. Uma tecla de roteamento nele mostra a próxima parte do texto e, depois do fim, o início. Desativado por padrão.

#### Foco do braille e navegação por objetos {#braille-displays-object-navigation}

Os comandos de navegação por objetos percorrem os itens como o app os organiza, incluindo os contêineres que o foco do SandFly normalmente pula: **Mover para o objeto anterior** (Espaço com os pontos 1 7), **Mover para o próximo objeto** (Espaço com os pontos 4 7), **Mover para o objeto que contém** (Espaço com os pontos 3 7) e **Mover para o primeiro objeto contido** (Espaço com os pontos 6 7). Um contêiner sem texto aparece como "Grupo" com o número de itens dele.

**O braille segue**, nos ajustes de **Linha braille**, define com o que o foco do braille se move:

- **Foco do SandFly**, o padrão: a linha mostra o foco do SandFly, e os comandos de navegação por objetos movem o foco do SandFly.
- **Cursor de revisão**: a linha mostra a linha de texto do cursor de revisão, com o cursor no caractere dele; veja [](#keyboards-review-cursor). Item anterior e próximo item, ou linha anterior e próxima linha, o movem por linha de texto, Espaço com os pontos 2 e 5 por palavra, Espaço com os pontos 3 e 6 por caractere, e Espaço com os pontos 1 2 3 e 4 5 6 para o início e o fim. Uma tecla de roteamento o move para aquele caractere, e o ponto 8 clica ali. Rolar a linha além do fim da linha de texto continua na linha seguinte. Quando o foco do SandFly se move, o cursor de revisão recomeça ali. Os campos de edição continuam mostrando o texto deles enquanto você digita neles.
- **Navegação por objetos**: os comandos de navegação por objetos movem o foco do braille sem mover o foco do SandFly. Quando o foco do SandFly se move, o foco do braille vai para ele.
- **Nada**: o foco do braille só se move com os comandos da linha braille. Ele começa onde está o foco do SandFly; o toque, os gestos e os comandos de fala movem o foco do SandFly sem mudar a linha. **Item anterior**, **Próximo item**, rolar a linha além de um item e as teclas de roteamento em outros itens movem o foco do braille.

Enquanto o foco do braille está separado do foco do SandFly, o ponto 8 ativa o item que a linha mostra, e **Tocar no item atual e o manter pressionado** toca e segura esse item. **Mover o foco do SandFly para o foco do braille** e **Mover o foco do braille para o foco do SandFly**, no grupo **Navegação por objetos** dos comandos da linha braille, não têm teclas até você atribuí-las.

#### Área de trabalho braille {#braille-workspace}

A área de trabalho braille tem notas, uma calculadora, as mensagens do dispositivo, o histórico de fala, a área de transferência, a hora e a bateria, um timer e um cronômetro, os itens da tela, as legendas da Legenda Instantânea e os apps, só na linha braille. Enquanto ela está aberta, a linha mostra a área de trabalho e as teclas dela funcionam ali; a tela, os gestos de toque e a fala funcionam como de costume. Espaço com os pontos 7 e 8 a abre e fecha, de qualquer lugar.

A área de trabalho abre em um menu: **Notas**, **Calculadora**, **Mensagens do dispositivo**, **Histórico de fala**, **Área de transferência**, **Hora e bateria**, **Timer e cronômetro**, **Itens na tela**, **Legenda Instantânea**, **Apps** e **Fechar a área de trabalho braille**. No menu e nas listas dele:

- Espaço com o ponto 4 e Espaço com o ponto 1 vão para o próximo item e para o anterior. Rolar a linha percorre um item longo, como uma mensagem, e depois vai para o próximo item ou para o anterior; Espaço com os pontos 1 2 3 e Espaço com os pontos 4 5 6 vão para o primeiro e para o último item.
- Uma letra vai para o próximo item que começa com ela.
- O ponto 8 ou uma tecla de roteamento escolhe o item. Espaço com os pontos 1 2 ou o ponto 7 volta.
- Em uma linha braille de várias linhas, a primeira fileira mostra o item atual e cada fileira abaixo dela, o item seguinte. Uma tecla de roteamento em uma fileira escolhe o item dessa fileira.

**Notas** lista **Nova nota** e as notas em braille, as mesmas de **Braille** > **Notas em braille** (veja [](#braille-notes)). Uma nota abre para edição:

- Os pontos digitam como em um campo de edição, no seu idioma de digitação, em braille abreviado ou não. O ponto 7 exclui, e o ponto 8 inicia uma nova linha.
- Espaço com o ponto 3 ou o ponto 6, o ponto 2 ou o ponto 5, e os pontos 1 3 ou os pontos 4 6 movem o cursor por caractere, palavra ou linha, que é falado. Espaço com os pontos 1 2 3 e Espaço com os pontos 4 5 6 vão para o início e o fim. As teclas de roteamento movem o cursor.
- Espaço com os pontos 1 2 4 localiza texto: digite-o e pressione o ponto 8. Espaço com os pontos 2 5 e Espaço com os pontos 1 6 o localizam de novo depois e antes do cursor.
- Espaço com os pontos 1 4 copia a nota, ou o texto selecionado dela, e Espaço com os pontos 1 2 3 6 cola.
- Espaço com os pontos 1 2 4 5 6 ativa a rolagem automática, que percorre a nota e para no fim dela; qualquer tecla a interrompe.
- Espaço com os pontos 1 3 5 6 desfaz a última alteração, como a última palavra digitada ou uma exclusão, e Espaço com os pontos 2 3 4 6 a refaz.
- Uma nota longa aparece uma página por vez, de cerca de 1.000 caracteres, quebrada no fim de uma linha; o SandFly diz "Página 2 de 12" quando outra página aparece. Rolar a linha além do fim ou do início de uma página continua na próxima página ou na anterior, e Espaço com os pontos 1 3 5 e Espaço com os pontos 2 4 6 avançam e voltam uma página.
- Espaço com os pontos 1 3 4 abre o menu da nota: **Adicionar favorito** (ou **Remover favorito** em uma linha que tem um), **Favoritos**, que os lista por página e linha para ir até eles, **Ir para a página**, que lista as páginas pela primeira linha delas, e **Excluir nota**, que pergunta **Manter a nota** ou **Excluir a nota**. Os favoritos se movem com o texto enquanto você o edita.
- Em uma linha braille de várias linhas, a nota ocupa todas as fileiras, e rolar a linha avança pelas fileiras mostradas.
- Uma nota abre onde estava o cursor dela quando você a deixou pela última vez, ou no início quando ela é longa e nova na área de trabalho.
- Espaço com os pontos 1 2 salva a nota e volta à lista. Uma nota deixada vazia é excluída.

**Calculadora** calcula a linha que você digita quando você pressiona o ponto 8, como `12*4+3`, e mostra e fala o resultado depois de um sinal de igual: `+`, `-`, `*` ou `x`, `/`, `^` para potências, `%`, `!`, parênteses, frações, raízes quadradas, π e e. Quando **Código braille matemático** é **Nemeth**, você digita o cálculo no Código Nemeth, e a linha e o resultado aparecem em Nemeth; os sinais de comparação precisam de um espaço de cada lado. Os cálculos ficam até a área de trabalho fechar.

**Mensagens do dispositivo** lista as mensagens do dispositivo da última hora, das mais recentes para as mais antigas, quando **Salvar mensagens do dispositivo** está ativado. As mensagens que chegam enquanto a área de trabalho está aberta aparecem na linha quando **Mostrar mensagens do dispositivo** está ativado; uma tecla as dispensa.

**Histórico de fala** lista as últimas 100 coisas que o SandFly falou, das mais recentes para as mais antigas, exceto os campos de senha. O que a área de trabalho fala enquanto a lista aparece não é acrescentado.

**Área de transferência** lista o histórico da área de transferência, do mais recente para o mais antigo; escolher uma entrada a copia de novo, para colar em uma nota com Espaço com os pontos 1 2 3 6.

**Hora e bateria** mostra a hora, a data e o nível da bateria.

**Timer e cronômetro** tem **Definir um timer**: digite os minutos, como 5, 1.5 ou 90/60, e pressione o ponto 8. Enquanto o timer corre, a lista mostra o tempo que falta, em contagem regressiva a cada segundo, **Pausar o timer** (ou **Retomar o timer**) e **Cancelar o timer**. Quando ele termina, o SandFly diz "Timer concluído" e mostra isso na linha, também com a área de trabalho fechada. **Iniciar o cronômetro**, **Parar o cronômetro**, **Retomar o cronômetro** e **Zerar o cronômetro** medem um tempo; a lista mostra o tempo do cronômetro, contando a cada segundo. Os dois continuam correndo enquanto a área de trabalho está fechada.

**Itens na tela** lista os itens da tela na ordem de leitura, a partir do item com foco. Escolher um fecha a área de trabalho e move o foco para ele.

**Legenda Instantânea** mostra as legendas da Legenda Instantânea do Android à medida que mudam: o fim das legendas que cabe na linha, em todas as fileiras de uma linha braille de várias linhas. Ative a Legenda Instantânea nas configurações do Android ou com o botão Legenda Instantânea abaixo dos controles de volume. As legendas não são faladas. Espaço com os pontos 1 2 ou o ponto 7 volta.

**Fixar a hora**, em **Hora e bateria**, e **Fixar o timer** e **Fixar o cronômetro**, em **Timer e cronômetro**, mantêm esse tempo na **Extremidade esquerda** ou na **Extremidade direita** da linha braille, com uma célula em branco entre ele e o texto, também enquanto a área de trabalho está fechada, até você escolher **Desafixar** ou o SandFly parar. Só um tempo fica fixado por vez, e ele se atualiza à medida que muda; o timer só aparece enquanto está definido. Uma tecla de roteamento sobre o tempo fixado pausa ou retoma o timer ou o cronômetro, ou diz a hora e a data. Em uma linha braille de várias linhas, ele fica na primeira fileira, como a célula de status.

**Apps** lista os apps. Escolher um fecha a área de trabalho e abre o app na tela.

A área de trabalho fala cada item que mostra. Fechá-la, ou desconectar a linha, salva a nota que está sendo editada.

#### Comandos da linha braille {#braille-displays-commands}

Os comandos são executados com Espaço e pontos, que podem incluir os pontos 7 e 8. Os comandos são os mesmos em todas as linhas com teclado braille. Pontos sem Espaço digitam nos campos de edição. Fora dos campos de edição:

- O ponto 7 exclui, e o ponto 8 pressiona Enter ou ativa o item.
- No modo de navegação, uma letra vai para o próximo elemento do tipo dela, como os pontos 1 2 5 para o próximo título. Com o ponto 7, vai para o anterior.

Os comandos padrão são:

| Teclas | Comando |
| --- | --- |
| Espaço com o ponto 1 | **Item anterior** |
| Espaço com o ponto 2 | **Palavra anterior** |
| Espaço com o ponto 3 | **Caractere anterior** |
| Espaço com o ponto 4 | **Próximo item** |
| Espaço com o ponto 5 | **Próxima palavra** |
| Espaço com o ponto 6 | **Próximo caractere** |
| Espaço com os pontos 1 2 | **Voltar** |
| Espaço com os pontos 1 3 | **Linha anterior** |
| Espaço com os pontos 1 4 | **Copiar texto** |
| Espaço com os pontos 1 5 | **Parar de ler** |
| Espaço com os pontos 2 3 | **Controle de leitura anterior** |
| Espaço com os pontos 2 4 | **Mudar para o próximo idioma de digitação** |
| Espaço com os pontos 2 6 | **Mover o foco da navegação para frente ou ajustar o controle de leitura para cima** |
| Espaço com os pontos 3 4 | **Abrir a Pesquisa direta** |
| Espaço com os pontos 3 5 | **Mover o foco da navegação para trás ou ajustar o controle de leitura para baixo** |
| Espaço com os pontos 4 5 | **Pressionar Tab** |
| Espaço com os pontos 4 6 | **Próxima linha** |
| Espaço com os pontos 5 6 | **Próximo controle de leitura** |
| Espaço com os pontos 1 2 3 | **Parte de cima da página ou início do texto** |
| Espaço com os pontos 1 2 5 | **Ir para a página inicial** |
| Espaço com os pontos 1 2 6 | **Linha anterior da tabela** |
| Espaço com os pontos 1 3 4 | **Abrir o menu do SandFly** |
| Espaço com os pontos 1 3 5 | **Rolar para frente** |
| Espaço com os pontos 1 3 6 | **Cortar texto** |
| Espaço com os pontos 1 4 5 | **Excluir uma palavra** |
| Espaço com os pontos 1 4 6 | **Usar o próximo teclado** |
| Espaço com os pontos 1 5 6 | **Tocar ou pausar mídia** |
| Espaço com os pontos 2 3 4 | **Ativar ou desativar a fala do SandFly** |
| Espaço com os pontos 2 3 5 | **Selecionar o caractere anterior** |
| Espaço com os pontos 2 3 6 | **Coluna anterior** |
| Espaço com os pontos 2 4 5 | **Pressionar Shift+Tab** |
| Espaço com os pontos 2 4 6 | **Rolar para trás** |
| Espaço com os pontos 2 5 6 | **Selecionar o próximo caractere** |
| Espaço com os pontos 3 4 5 | **Próxima linha da tabela** |
| Espaço com os pontos 3 4 6 | **Próxima coluna** |
| Espaço com os pontos 3 5 6 | **Tocar no item atual e o manter pressionado** |
| Espaço com os pontos 4 5 6 | **Parte de baixo da página ou final do texto** |
| Espaço com os pontos 1 2 3 4 | **Abrir todos os apps** |
| Espaço com os pontos 1 2 3 5 | **Abrir apps recentes** |
| Espaço com os pontos 1 2 3 6 | **Colar texto** |
| Espaço com os pontos 1 2 4 5 | **Alternar entre braille contraído e não contraído** |
| Espaço com os pontos 1 2 4 6 | **Abrir as configurações da linha braille** |
| Espaço com os pontos 1 2 5 6 | **Janela anterior** |
| Espaço com os pontos 1 3 4 5 | **Abrir as notificações** |
| Espaço com os pontos 1 3 4 6 | **Entrar ou sair do modo de navegação** |
| Espaço com os pontos 1 3 5 6 | **Mudar para o próximo idioma de leitura** |
| Espaço com os pontos 1 4 5 6 | **Abrir os comandos da linha braille** |
| Espaço com os pontos 2 3 4 5 | **Próxima janela** |
| Espaço com os pontos 2 3 4 6 | **Abrir as configurações do SandFly** |
| Espaço com os pontos 2 3 5 6 | **Selecionar todo o texto** |
| Espaço com os pontos 2 4 5 6 | **Selecionar do cursor até o final da caixa de texto** |
| Espaço com os pontos 3 4 5 6 | **Selecionar do cursor até o início da caixa de texto** |
| Espaço com os pontos 1 2 3 4 5 | **Abrir as Configurações Rápidas** |
| Espaço com os pontos 1 2 3 4 6 | **Editar marcador personalizado** |
| Espaço com os pontos 1 2 3 5 6 | **Selecionar a palavra anterior** |
| Espaço com os pontos 1 2 4 5 6 | **Ativar ou desativar a rolagem automática** |
| Espaço com os pontos 1 3 4 5 6 | **Mostrar mensagens recentes do dispositivo** |
| Espaço com os pontos 2 3 4 5 6 | **Selecionar a próxima palavra** |
| Espaço com os pontos 1 2 3 4 5 6 | **Desativar a linha braille** |
| Espaço com os pontos 7 8 | **Abrir ou fechar a área de trabalho braille** |
| Espaço com os pontos 1 7 | **Mover para o objeto anterior** |
| Espaço com os pontos 4 7 | **Mover para o próximo objeto** |
| Espaço com os pontos 3 7 | **Mover para o objeto que contém** |
| Espaço com os pontos 6 7 | **Mover para o primeiro objeto contido** |

Espaço com os pontos 4 5 pressiona Tab, e Espaço com os pontos 2 4 5 pressiona Shift+Tab. Veja [](#commands-keyboard-keys) para as outras teclas, e para Control, Alt e Shift. Espaço com os pontos 1 6, 2 5, 3 6 e 1 2 4 não executam nada até você atribuir um comando a eles.

Em braille abreviado, uma palavra é traduzida quando você digita Espaço. **Traduzir agora o braille digitado**, no grupo **Edição de texto**, traduz o que você digitou até então sem digitar Espaço. Ele não tem teclas até você atribuí-las.

**Bloquear ou desbloquear as teclas da linha braille**, no grupo **Controles básicos**, bloqueia as teclas da linha, para que não executem nada até você executar o comando de novo, por exemplo enquanto carrega a linha. As teclas são desbloqueadas quando a linha se conecta de novo. O comando não tem teclas até você atribuí-las.

Para alterar as teclas de qualquer comando, veja [](#braille-displays-keys).

#### Escolher as teclas de um comando {#braille-displays-keys}

1. Conecte a linha.
2. Vá para **Braille** > **Linha braille** > **Comandos da linha braille**.
3. Escolha um grupo e depois um comando.
4. Escolha **Mudar teclas** e pressione as novas teclas na linha: uma das teclas dela, Espaço com pontos ou, nas linhas EuroBraille, Backspace com pontos.

Se as teclas já executam outro comando, uma caixa de diálogo oferece movê-las para o novo comando; o outro comando fica então sem teclas. Cada acorde com Espaço, e cada tecla ou conjunto de teclas da linha, como uma barra basculante ou uma direção de joystick, é uma tecla própria, então dar outro comando a ela deixa as outras teclas do comando dela como estão. **Redefinir** devolve a um comando suas teclas padrão, e **Redefinir todas as teclas** faz isso para todos os comandos.

**Comandos do SandFly** lista, por grupo, os comandos que os gestos executam, como **Abrir o menu do SandFly**, **Notificações** ou **Ler desde o início**, para que você possa atribuir teclas da linha a cada um. **Macros** e **Scripts** listam primeiro os grupos deles, como cada pasta de macros e cada app. Os comandos sem teclas na linha conectada aparecem com "Nenhuma tecla".

As teclas de rolagem e de roteamento não podem ser alteradas, exceto o joystick direito para a esquerda e para a direita nas linhas EuroBraille e o direcional de navegação para a esquerda e para a direita no Orbit Reader e no Orbit Writer. As teclas sem Espaço continuam digitando seus pontos nos campos de edição. Enter e o ponto 8 sozinhos iniciam uma nova linha em campos com várias linhas, como os de mensagens; em outros campos, como os de pesquisa, eles pressionam Enter.

Nas linhas EuroBraille, Backspace com pontos não executa nada até você atribuir um comando a ele. As teclas de roteamento do cursor movem o cursor e ativam itens. Pressionar o joystick direito ativa, e para a esquerda e para a direita nele rolam a linha. No joystick esquerdo, para a esquerda e para a direita movem por caractere, e para cima e para baixo, por palavra.

Nas linhas Papenmeier BRAILLEX com chaves, como os modelos EL e Elba, conectadas por USB, as chaves esquerda e direita definem o que a barra faz enquanto uma chave está empurrada para trás ou para a frente. Com as duas chaves no centro, ou as duas afastadas dele, a barra mantém os comandos usuais.

| Chave | Barra para cima e para baixo 1 | Barra para cima e para baixo 2 | Barra para a esquerda e para a direita 1 | Barra para a esquerda e para a direita 2 |
| --- | --- | --- | --- | --- |
| Chave esquerda para trás | **Mover o foco da navegação para trás ou ajustar o controle de leitura para baixo** e para frente | **Controle de leitura anterior** e **Próximo controle de leitura** | Título anterior e próximo | Controle anterior e próximo |
| Chave esquerda para a frente | **Abrir a Pesquisa direta** e **Mostrar mensagens recentes do dispositivo** | **Abrir os comandos da linha braille** e **Abrir as configurações da linha braille** | **Caractere anterior** e **Próximo caractere** | **Palavra anterior** e **Próxima palavra** |
| Chave direita para trás | **Linha anterior** e **Próxima linha** | **Rolar para trás** e **Rolar para frente** | **Janela anterior** e **Próxima janela** | **Parte de cima da página ou início do texto** e **Parte de baixo da página ou final do texto** |
| Chave direita para a frente | **Pressionar seta para cima** e **Pressionar seta para baixo** | **Pressionar Page Up** e **Pressionar Page Down** | **Pressionar seta para a esquerda** e **Pressionar seta para a direita** | **Pressionar Home** e **Pressionar End** |

Cada posição da barra com uma chave é uma tecla própria em **Comandos da linha braille**, como "BarUp1+LeftSwitchRear".

No Orbit Reader e no Orbit Writer, o centro do direcional de navegação ativa, esquerda e direita rolam a linha, e para cima e para baixo movem por linha de texto. Cada uma das cinco teclas pode ser atribuída separadamente das outras teclas do seu comando.

#### Linhas de outros apps {#braille-displays-other-apps}

Um app pode fornecer ao SandFly uma linha braille à qual o SandFly não consegue se conectar sozinho, como as teclas e células embutidas de um anotador braille. O SandFly a usa como uma linha conectada. Uma linha com teclas e sem células também funciona.

O SandFly só usa uma linha de um app depois que você permite. Quando o SandFly encontra um app desse tipo, ele mostra a caixa de diálogo "Permitir que" (app) "seja uma linha braille para o SandFly?", com um aviso de que o app poderá ler tudo o que for mostrado em braille e controlar o dispositivo. Escolha **Permitir** ou **Não permitir**. **Braille** > **Linha braille** > **Linhas de outros apps** lista esses apps, para permitir ou deixar de permitir cada um. Enquanto o SandFly usa uma linha, uma notificação mostra qual é o app.

Uma linha conectada por Bluetooth ou USB tem prioridade. O SandFly só usa uma linha de um app enquanto nenhuma outra linha estiver conectada.

**Espelhar a linha em uso**, no topo de **Linhas de outros apps**, mostra as células da linha em uso em todas as outras linhas de apps ao mesmo tempo, e as teclas delas também funcionam. Cada uma mostra quantas células tiver; a rolagem acompanha a linha em uso. Desativado por padrão. O SandFly conecta uma linha por Bluetooth ou USB por vez.

Para desenvolvedores, a API está descrita em [](#api-braille-display).

#### Apps que usam a linha braille {#braille-display-for-apps}

Um app pode usar a linha braille conectada com um BRLTTY próprio, como o LinDeck, que entrega a linha ao leitor de telas da sua área de trabalho Linux. Enquanto o app está com a linha, o SandFly não a usa, e o app recebe as teclas da linha como o BRLTTY de um computador as recebe, com as atribuições de teclas do leitor de telas dele.

O SandFly só empresta a linha a um app depois que você permite. Na primeira vez que um app pede, o SandFly mostra a notificação "Permitir que" (app) "use sua linha braille?". Ela abre um aviso de que o app receberá todas as teclas pressionadas na linha, inclusive o que você digita. Escolha **Permitir** ou **Não permitir**. **Braille** > **Linha braille** > **Apps que usam a linha braille** lista esses apps, para permitir ou deixar de permitir cada um.

O SandFly pega a linha de volta quando o app a devolve ou é encerrado, e enquanto o dispositivo está bloqueado.

Para desenvolvedores, a API está descrita em [Como usar a linha braille a partir de outro app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Notas em braille {#braille-notes}

As notas em braille são notas de texto guardadas no SandFly, para escrever e ler com uma linha braille ou com o teclado em braille. Vá para **Braille** > **Notas em braille** nos ajustes do SandFly ou execute **Abrir as notas em braille**: um comando do SandFly no grupo **Braille** de **Comandos** e um comando da linha braille no grupo **Controles básicos**. Os dois não têm gesto nem teclas até você atribuí-los.

- **Nova nota** abre uma nota vazia.
- **Abrir um arquivo** cria uma nota a partir de um arquivo de texto ou de um arquivo BRF de até 2 MB. Um arquivo BRF aparece na linha braille como as células dele, sem tradução. As linhas dele são unidas onde foram quebradas só para caber no comprimento de linha dele, para que o texto se ajuste às células da sua linha; parágrafos, linhas em branco e linhas recuadas ficam como estão, e as quebras de página são descartadas.
- Cada nota aparece pela primeira linha dela, com a hora em que mudou pela última vez.

Uma nota é um campo de edição, salvo quando você sai dele. Uma nota deixada vazia é excluída. O menu **Mais opções** tem **Compartilhar**, que envia o texto para outro app, **Compartilhar como BRF**, que o envia como um arquivo BRF no idioma de leitura e no grau de braille da linha braille, e **Excluir**. **Compartilhar como BRF** pede **Células por linha** e **Linhas por página** (0 para sem quebras de página), 40 e 25 na primeira vez e depois os números que você escolheu por último; as linhas são quebradas entre palavras.

### Dicionário braille e dicionário de símbolos {#braille-dictionaries}

**Braille** > **Dicionário braille** altera o texto em uma linha braille, como um símbolo em uma palavra, ou deixa texto de fora da linha. As entradas dele são separadas do dicionário de fala, que altera como o texto é falado.

1. Escolha **Adicionar um substituto**.
2. Digite o **Texto** e, em **Pronunciar como**, o que mostrar no lugar. Deixe **Pronunciar como** vazio para deixar o texto fora da linha.
3. Para usar a entrada em apenas um app, escolha **Todos os apps** em **App** e depois o app.
4. Escolha **Somente palavras inteiras** ou **Expressão regular**, se necessário. Veja [](#speech-regular-expressions).
5. Escolha **OK**.

As entradas se aplicam em ordem. Como no dicionário de fala, a tela lista **Todos os apps** e cada app que tem entradas, com o número de entradas. Escolha um para abrir as entradas dele. O texto que está sendo digitado e as telas dos dicionários de fala, de símbolos e braille aparecem como são. **Exportar para arquivo** e **Importar de arquivo** salvam e leem a lista.

**Braille** > **Dicionário de símbolos** abre a mesma lista que **Fala** > **Dicionário de símbolos**: símbolos ou sequências de símbolos a substituir na fala e em uma linha braille, como um ponto final trocado por um espaço. Uma entrada corresponde ao texto exato dela em qualquer lugar, inclusive logo depois de uma palavra, e se aplica depois do dicionário braille. Veja [](#speech).
