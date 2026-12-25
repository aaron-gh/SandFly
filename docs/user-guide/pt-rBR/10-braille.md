## Braille {#braille}

O SandFly tem um teclado em braille na tela para digitar em braille de seis ou oito pontos, comandos braille que executam comandos do SandFly a partir de celas braille digitadas na tela e suporte a linhas braille atualizáveis conectadas por Bluetooth ou USB, ou fornecidas por outro app.

Para abrir os ajustes de braille, vá para **Braille** nos ajustes do SandFly. A tela tem:

- **Linha braille**: veja [](#braille-displays).
- **Teclado em braille**: veja [](#braille-keyboard). Se o dispositivo não consegue rastrear cinco ou mais dedos ao mesmo tempo, o item fica indisponível, com o resumo "Incompatível com teclado em braille", a menos que uma linha braille esteja conectada.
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

O deslize para cima com três dedos abre **Opções do teclado em braille**: **Mudar para o próximo idioma**, **Mudar para braille abreviado** ou **Mudar para braille integral**, **Atualizar posições dos pontos**, **Acessar gestos**, **Abrir o tutorial** e **Configurações**.

Em campos sem ação própria ou com uma ação de envio, como os campos de mensagem do Telegram, do WhatsApp e do Mensagens, Enviar texto pressiona o botão de enviar ao lado do campo e, com **Manter o teclado aberto após o envio** ativado, o teclado em braille continua aberto para a próxima mensagem. Em outros campos, ou quando não há botão de enviar, Enviar texto executa a ação do campo, como pesquisar ou avançar, ou pressiona Enter, e oculta o teclado em braille, para que o foco possa seguir adiante.

Quando você desliza para outro controle antes de o teclado em braille abrir, o SandFly move o foco de volta para o campo de edição antes de cada comando, de modo que o movimento do cursor e a edição se apliquem ao campo de edição.

#### Alterar os gestos do teclado em braille {#braille-keyboard-gestures}

1. Vá para **Braille** > **Teclado em braille** > **Gestos**.
2. Escolha um grupo: **Controles básicos**, **Movimento do cursor**, **Seleção e edição de texto** ou **Revisão**.
3. Escolha uma ação e depois escolha **Mudar gesto**, **Restaurar padrão** ou **Remover gesto**.
4. Para **Mudar gesto**, o teclado em braille abre. Faça o novo gesto e depois faça-o de novo para confirmar. Para cancelar, deslize para baixo com dois dedos.
5. Uma caixa de diálogo oferece também o gesto espelhado para a ação. Escolha **Usar o gesto espelhado** ou **Pular**.

Se o gesto executa outra ação, o SandFly anuncia a ação; faça o gesto de novo para substituí-la. **Redefinir todos os gestos** devolve a cada ação o gesto padrão dela.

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

Para mudar para o próximo idioma enquanto você digita, mantenha os pontos 4, 5 e 6 e deslize para baixo. O SandFly ativa ou desativa o braille abreviado como estava quando você usou esse idioma pela última vez e anuncia o idioma e o grau. A fala muda para o seu primeiro perfil de voz nesse idioma, se você tiver um, e volta para **Padrão do SandFly** quando o novo idioma não tem nenhum. O braille Unicode mantém a voz em uso. Veja [](#speech).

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
- **Voltar ao teclado anterior**: quando você oculta o teclado em braille com **Ocultar teclado**, ou sai do campo de edição dele, o SandFly volta para o teclado que você usava antes. **Usar o próximo teclado** também volta para ele. Enviar texto, desligar a tela e girar a tela não mudam o teclado. Abra o teclado em braille de novo com **Usar teclado em braille**. Não vale enquanto uma linha braille está conectada. Desativado por padrão.
- **Colocar frases em maiúscula**: digita a primeira letra de uma frase como maiúscula, no início de um campo, depois de uma nova linha e depois de um ponto final, ponto de interrogação ou ponto de exclamação seguido de um espaço. Não altera campos de senha, de endereço de e-mail, de endereço da web nem de número. Desativado por padrão.

O teclado em braille usa os mesmos efeitos de vibração do resto do SandFly. Enviar texto vibra como ao fechar ou trocar o teclado. Excluir um caractere tem uma vibração própria. Excluir em um campo vazio toca uma vibração suave que se apaga aos poucos.

Enquanto o teclado em braille está visível, os gestos executam apenas comandos que não abrem nenhuma janela, como navegação, controles de leitura e **Ditar**, para que nenhuma janela se abra sobre o teclado. Os comandos braille ainda abrem sobre ele. Veja [](#braille-commands).

### Comandos braille {#braille-commands}

Os comandos braille permitem executar comandos do SandFly digitando células braille na tela, como no teclado braille. Com os comandos braille, você também pode pesquisar um app pelo nome, localizar texto na tela e passar para o teclado braille. Os comandos braille exigem o Android 11 ou posterior e não estão disponíveis em relógios.

#### Usar os comandos braille {#braille-commands-use}

Para mostrar os comandos braille, faça uma destas coisas:

- Execute o comando **Comandos braille**, no grupo **Braille** de **Comandos**. Ele não tem gesto por padrão. Veja [](#commands).
- No teclado braille, mantenha pressionados os pontos 4, 5 e 6 e deslize para a esquerda.

Toca um sinal sonoro, e o SandFly anuncia "Comandos braille", com o nome do perfil de comandos braille em uso. Os pontos cobrem a tela, dispostos como no teclado braille. Digite uma célula para executar o comando dela. Para uma célula sem comando, o SandFly anuncia "Nenhum comando para" e os pontos.

Os comandos braille continuam abertos depois de cada comando, até você deslizar para baixo com dois dedos ou a tela apagar. Um comando que abre um menu ou uma caixa de diálogo do SandFly sobre eles os fecha. Eles não aparecem sobre a tela de bloqueio.

Mantenha pressionados os pontos 4, 5 e 6 e deslize para a esquerda para passar ao próximo modo: dos comandos braille para a pesquisa de apps, depois para o teclado braille quando um campo de edição está ativo e, caso contrário, de volta aos comandos braille. Quando você abre um campo de edição a partir dos comandos braille, o teclado braille abre, e os comandos braille voltam a aparecer quando ele fecha.

As células padrão são:

| Célula | Comando |
| --- | --- |
| Ponto 4 | **Próximo item** |
| Ponto 1 | **Item anterior** |
| Pontos 5 6 | **Próximo controle de leitura** |
| Pontos 2 3 | **Controle de leitura anterior** |
| Ponto 5 | **Mover o controle de leitura para baixo ou para frente** |
| Ponto 2 | **Mover o controle de leitura para cima ou para trás** |
| Pontos 3 6 | **Ativar** |
| Pontos 1 2 | **Voltar** |
| Pontos 1 2 5 | **Página inicial** |
| Pontos 1 2 4 | **Localizar texto** |
| Pontos 1 2 4 6 | **Localizar próximo texto** |
| Pontos 1 3 4 5 | **Localizar texto anterior** |
| Pontos 1 2 3 5 | **Visão geral** |
| Pontos 1 2 3 4 5 | **Configurações Rápidas** |
| Pontos 2 3 4 5 | **Focar no primeiro item na tela** |
| Pontos 1 5 | **Focar no último item na tela** |
| Pontos 1 3 4 | **Abrir o menu do SandFly** |

#### Pesquisar um app {#braille-commands-apps}

Na pesquisa de apps, digite o nome de um app em braille integral do idioma do teclado braille. O SandFly anuncia o primeiro app cujo nome, ou uma palavra dele, começa com as letras digitadas, como "Calendário, 1 de 3". Uma célula que não corresponde a nenhum app é descartada, e o SandFly anuncia "Nenhum app".

- Deslize para baixo ou para cima para ir ao próximo app ou ao app anterior.
- Deslize para a esquerda para apagar a última célula e deslize para a esquerda com dois dedos para limpar.
- Deslize para cima com dois dedos para abrir o app, ou deslize para cima com três dedos para abri-lo em tela dividida. Quando você entrou na pesquisa de apps a partir dos comandos braille, os comandos braille voltam a aparecer sobre o app.
- Mantenha pressionados os pontos 4, 5 e 6 e deslize para baixo para passar ao próximo idioma do teclado braille, como no teclado braille. As células digitadas até então são apagadas.
- Deslize para baixo com dois dedos para fechar.

A pesquisa de apps fecha após 15 segundos sem toque. Para abrir a pesquisa de apps diretamente, execute **Digitar o nome de um app em braille para abri-lo**, no grupo **Ações do sistema** de **Comandos**. Para digitar o nome de um app em um teclado físico, veja [](#keyboards-app-search).

#### Localizar texto na tela {#braille-commands-find}

**Localizar texto**, **Localizar próximo texto** e **Localizar texto anterior** estão no grupo **Braille** de **Comandos** e têm células braille por padrão.

1. Execute **Localizar texto**. O SandFly anuncia "Digite o texto a localizar".
2. Digite o texto em braille integral. Deslize para a direita para inserir um espaço, deslize para a esquerda para apagar e deslize para a esquerda com dois dedos para limpar. Mantenha pressionados os pontos 4, 5 e 6 e deslize para baixo para passar ao próximo idioma do teclado braille, o que limpa o texto digitado até então.
3. Deslize para cima ou para a direita com dois dedos. O foco vai para o próximo item que contém o texto.

**Localizar texto** continua a partir do topo da tela quando chega ao fim, e o SandFly anuncia "Voltou ao início". **Localizar próximo texto** e **Localizar texto anterior** procuram o mesmo texto de novo, depois ou antes do item com foco, sem voltar ao início. Quando nenhum texto foi localizado ainda, eles começam como **Localizar texto**. Deslize para baixo com dois dedos para sair sem localizar. O SandFly guarda o texto até os comandos braille fecharem.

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

#### Conectar uma linha braille {#braille-displays-connect}

1. Vá para **Braille** > **Linha braille**.
2. Ative **Usar a linha braille**. Se o SandFly precisa de uma permissão, como Dispositivos próximos, ou se o Bluetooth está desativado, um aviso no topo mostra o que fazer.
3. Ative o Bluetooth na linha ou conecte-a com um cabo USB.
4. Em **Dispositivos**, escolha a linha e depois **Conectar**. Se a linha não aparece na lista, escolha **Procurar novo dispositivo**.

Uma linha da lista fica **Ativo** quando está conectada, **Salvo, disponível** ou **Disponível** quando pode se conectar, ou **Salvo** quando está fora de alcance. Escolha uma linha salva para **Desconectar** ou **Esquecer** a linha. Com **Conexão automática** ativada, as linhas salvas se conectam quando estão por perto. Ela vem ativada por padrão.

No Android 15 e posterior, o SandFly também se conecta a linhas que usam o padrão HID braille por Bluetooth. A lista mostra todos os dispositivos Bluetooth que oferecem HID, então outros dispositivos HID, como teclados, podem aparecer nela; ao conectar, o SandFly confere se o dispositivo é uma linha braille.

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
- **Código braille matemático**: **Nemeth** ou **UEB técnico**, para equações e LaTeX na linha. **Nemeth** por padrão quando o idioma do dispositivo é inglês (Estados Unidos); caso contrário, **UEB técnico**. Veja [](#reading-math). Para percorrer uma equação com as teclas da linha, veja [](#reading-math-explore).
- **Mostrar LaTeX como matemática**: mostra o LaTeX em itens que não são campos de edição como braille matemático, Nemeth entre os indicadores de abertura e fechamento do Código Nemeth. Vem ativado por padrão; desativado, mostra os caracteres do LaTeX.
- **Comandos da linha braille**: as teclas de cada comando. Veja [](#braille-displays-keys).
- **Elementos em braille**: as abreviações que a linha mostra para elementos na tela, como "btn" para um botão ou "lnk" para um link.
- **Praticar comandos da linha braille**: com uma linha conectada, pressione uma tecla para ouvir o comando dela.

O grupo **Geral** tem:

- **Conexão automática**: veja [](#braille-displays-connect).
- **Ocultar o teclado na tela**: mantém ocultos os outros teclados na tela enquanto uma linha braille está conectada. O teclado braille continua mostrando sua faixa, porque a digitação na linha chega aos campos de edição por meio dele. Desativado por padrão.
- **Mostrar os itens seguintes em linhas braille de várias linhas** e **Área gráfica do Dot Pad**: veja [](#braille-displays-multi-line).
- **Rolagem automática**: avança a linha em uma velocidade definida. Pressione Espaço com os pontos 1, 2, 4, 5 e 6 para ativá-la ou desativá-la, e o ponto 4 ou o ponto 1 para aumentar ou diminuir a duração. **Ajustar automaticamente a duração da exibição** muda a duração conforme o tamanho do texto, e **Duração padrão da exibição** a define.
- **Linhas de outros apps**: veja [](#braille-displays-other-apps).
- **Apps que usam a linha braille**: veja [](#braille-display-for-apps).
- **Configurações avançadas**: **Reverter botões de mover para cima e para baixo**, **Mostrar saída de braile na tela**, **Duração da mensagem** (**Curta**, **Média** ou **Longa**), **O cursor pisca a cada** (de **Nunca** a 2 segundos; o padrão é 0,75 segundo), **Mostrar o cursor em itens não editáveis** (ativado por padrão), **Mostrar mensagens do dispositivo**, que mostra na linha mensagens como notificações e chamadas recebidas, e **Salvar mensagens do dispositivo**, que guarda uma lista delas para abrir com Espaço e os pontos 1, 3, 4, 5, 7 e 8.

O comando **Acessar configurações da linha braille**, no grupo **Braille** de **Comandos**, abre estes ajustes. Os atalhos de teclado **Trocar entre braille abreviado (grau 2) e integral (grau 1)** e **Mostrar ou ocultar braille na tela para as linhas conectadas** alteram o grau do braille e **Mostrar saída de braile na tela** a partir de um teclado físico. Veja [](#appendix-keyboard-shortcuts).

#### Escolher as teclas de um comando {#braille-displays-keys}

1. Conecte a linha.
2. Vá para **Braille** > **Linha braille** > **Comandos da linha braille**.
3. Escolha um grupo e depois um comando.
4. Escolha **Mudar teclas** e pressione as novas teclas na linha: uma das teclas dela, Espaço com pontos ou, nas linhas EuroBraille, Backspace com pontos.

Se as teclas já executam outro comando, uma caixa de diálogo oferece movê-las para o novo comando; o outro comando fica então sem teclas. **Redefinir** devolve a um comando suas teclas padrão, e **Redefinir todas as teclas** faz isso para todos os comandos.

**Comandos do SandFly** lista, por grupo, os comandos que os gestos executam, como **Abrir o menu do SandFly**, **Notificações** ou **Ler desde o início**, para que você possa atribuir teclas da linha a cada um. **Macros** e **Scripts** listam primeiro os grupos deles, como cada pasta de macros e cada app. Os comandos sem teclas na linha conectada aparecem com "Nenhuma tecla".

As teclas de rolagem e de roteamento não podem ser alteradas, exceto o joystick direito para a esquerda e para a direita nas linhas EuroBraille e o direcional de navegação para a esquerda e para a direita no Orbit Reader e no Orbit Writer. As teclas sem Espaço continuam digitando seus pontos nos campos de edição. Enter e o ponto 8 sozinhos iniciam uma nova linha em campos com várias linhas, como os de mensagens; em outros campos, como os de pesquisa, eles pressionam Enter.

Nas linhas EuroBraille, Espaço com o ponto 2, 3, 5 ou 6 e Backspace com pontos não executam nada até você atribuir um comando a eles. As teclas de roteamento do cursor movem o cursor e ativam itens. Pressionar o joystick direito ativa, e para a esquerda e para a direita nele rolam a linha. No joystick esquerdo, para a esquerda e para a direita movem por caractere, e para cima e para baixo, por palavra.

No Orbit Reader e no Orbit Writer, o centro do direcional de navegação ativa, esquerda e direita rolam a linha, e para cima e para baixo movem por linha de texto. Cada uma das cinco teclas pode ser atribuída separadamente das outras teclas do seu comando.

#### Linhas de outros apps {#braille-displays-other-apps}

Um app pode fornecer ao SandFly uma linha braille à qual o SandFly não consegue se conectar sozinho, como as teclas e células embutidas de um anotador braille. O SandFly a usa como uma linha conectada. Uma linha com teclas e sem células também funciona.

O SandFly só usa uma linha de um app depois que você permite. Quando o SandFly encontra um app desse tipo, ele mostra a caixa de diálogo "Permitir que" (app) "seja uma linha braille para o SandFly?", com um aviso de que o app poderá ler tudo o que for mostrado em braille e controlar o dispositivo. Escolha **Permitir** ou **Não permitir**. **Braille** > **Linha braille** > **Linhas de outros apps** lista esses apps, para permitir ou deixar de permitir cada um. Enquanto o SandFly usa uma linha, uma notificação mostra qual é o app.

Uma linha conectada por Bluetooth ou USB tem prioridade. O SandFly só usa uma linha de um app enquanto nenhuma outra linha estiver conectada.

Para desenvolvedores, a API está descrita em [](#api-braille-display).

#### Apps que usam a linha braille {#braille-display-for-apps}

Um app pode usar a linha braille conectada com um BRLTTY próprio, como o LinDeck, que entrega a linha ao leitor de telas da sua área de trabalho Linux. Enquanto o app está com a linha, o SandFly não a usa, e o app recebe as teclas da linha como o BRLTTY de um computador as recebe, com as atribuições de teclas do leitor de telas dele.

O SandFly só empresta a linha a um app depois que você permite. Na primeira vez que um app pede, o SandFly mostra a notificação "Permitir que" (app) "use sua linha braille?". Ela abre um aviso de que o app receberá todas as teclas pressionadas na linha, inclusive o que você digita. Escolha **Permitir** ou **Não permitir**. **Braille** > **Linha braille** > **Apps que usam a linha braille** lista esses apps, para permitir ou deixar de permitir cada um.

O SandFly pega a linha de volta quando o app a devolve ou é encerrado, e enquanto o dispositivo está bloqueado.

Para desenvolvedores, a API está descrita em [Como usar a linha braille a partir de outro app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Dicionário braille e dicionário de símbolos {#braille-dictionaries}

**Braille** > **Dicionário braille** altera o texto em uma linha braille, como um símbolo em uma palavra, ou deixa texto de fora da linha. As entradas dele são separadas do dicionário de fala, que altera como o texto é falado.

1. Escolha **Adicionar um substituto**.
2. Digite o **Texto** e, em **Pronunciar como**, o que mostrar no lugar. Deixe **Pronunciar como** vazio para deixar o texto fora da linha.
3. Para usar a entrada em apenas um app, escolha **Todos os apps** em **App** e depois o app.
4. Escolha **Somente palavras inteiras** ou **Expressão regular**, se necessário. Veja [](#speech-regular-expressions).
5. Escolha **OK**.

As entradas se aplicam em ordem. Como no dicionário de fala, a tela lista **Todos os apps** e cada app que tem entradas, com o número de entradas. Escolha um para abrir as entradas dele. O texto que está sendo digitado e as telas dos dicionários de fala, de símbolos e braille aparecem como são. **Exportar para arquivo** e **Importar de arquivo** salvam e leem a lista.

**Braille** > **Dicionário de símbolos** abre a mesma lista que **Fala** > **Dicionário de símbolos**: símbolos ou sequências de símbolos a substituir na fala e em uma linha braille, como um ponto final trocado por um espaço. Uma entrada corresponde ao texto exato dela em qualquer lugar, inclusive logo depois de uma palavra, e se aplica depois do dicionário braille. Veja [](#speech).
