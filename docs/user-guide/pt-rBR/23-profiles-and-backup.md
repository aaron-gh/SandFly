## Perfis de configurações e backups {#profiles}

Um perfil de configurações é um conjunto de configurações com nome que o SandFly usa no lugar das suas configurações enquanto o perfil está em uso, em todo lugar ou só em alguns apps e situações. **Backup e restauração** salva todas as configurações do SandFly em um arquivo e as restaura a partir de um arquivo. Os arquivos de itens guardam um só tipo de item, como macros ou perfis de gestos, para você compartilhá-los ou levá-los a outro telefone.

Para os perfis de gestos, que mudam apenas os gestos, veja [](#gestures). Para os perfis de voz, veja [](#speech).

### Perfis de configurações {#profiles-settings-profiles}

Um perfil de configurações guarda apenas as configurações alteradas nele. Todas as outras configurações ficam como estão sem perfis. **Perfis de configurações**, nas configurações do SandFly, lista os perfis e marca com **Em uso** os que estão em uso.

Um perfil pode ser usado de duas maneiras:

- **Usar agora** usa o perfil em todo lugar, até você parar. Só um perfil por vez é usado dessa maneira. Veja [](#profiles-use).
- **Usar automaticamente** e **Apps** usam o perfil em conteúdo da Web, durante a leitura contínua, ao editar texto, no modo de seleção, enquanto os comandos braille são exibidos, nos apps que você escolher ou enquanto um teclado que você escolher é exibido. Veja [](#profiles-automatic).

Um perfil pode guardar as configurações principais do SandFly, as do teclado em braille e as da linha braille, incluindo gestos, atalhos do teclado, perfis de gestos e o perfil de gestos em uso. Um perfil não guarda chaves de API, a licença do SandFly Pro, a hora da última verificação de atualização, os scripts instalados e suas configurações, os rascunhos de temas de som nem o estado deste telefone, como quais tutoriais e caixas de diálogo já foram exibidos.

### Modo BlackBerry {#profiles-blackberry-mode}

O **Modo BlackBerry**, no final de **Perfis de configurações**, faz o SandFly funcionar de modo parecido com o leitor de telas do BlackBerry 10. Os gestos, as teclas e os sons provavelmente vão parecer estranhos se você nunca usou o BlackBerry 10. Ao ativá-lo, abre-se a caixa de diálogo **Ativar o modo BlackBerry?**; selecione **Ativar** para confirmar. Na primeira vez, o SandFly cria um perfil de configurações, **Modo BlackBerry**, e o usa agora. O perfil define:

- **Gestos** > **Layout de gestos** como **Gestos do BlackBerry**, com **Tratar no SandFly os deslizes com dois dedos** ativado. Veja [](#gestures-layout).
- Em telefones com teclado, o **Mapa de teclado do BlackBerry**. Veja [](#keyboards-phones).
- O tema de som **BlackBerry**, que o SandFly instala. O tema tem sons do SandFly, não os sons do BlackBerry 10: nenhum som quando o foco se move, e sons para mudanças de tela, cliques, rolagem, fim de uma lista, erros e para quando o teclado aparece ou some. **Sons e vibrações dos controles** ficam desativados. Veja [](#sound).
- Sem dicas de uso, posições em listas e grades, ações disponíveis nem anúncios de teclado exibido e ocultado. Os tipos de controle continuam sendo falados, e as mudanças de tom ficam ativadas.

Todas as outras configurações ficam como estão. Para mudar o que o modo BlackBerry define, altere as configurações do perfil **Modo BlackBerry**; veja [](#profiles-change-settings). Desativar o modo BlackBerry para de usar o perfil, e ativá-lo de novo usa o perfil com as suas alterações. Para recomeçar com os padrões, exclua o perfil. **Ativar ou desativar o modo BlackBerry**, em **SandFly** na tela **Comandos**, faz o mesmo a partir de um gesto ou de uma tecla, e também abre a caixa de diálogo antes de ativar.

O modo BlackBerry é usado em todo lugar, como **Usar agora** usa um perfil, e por isso substitui outro perfil usado dessa maneira.

### Adicionar um perfil de configurações {#profiles-add}

1. Vá para **Perfis de configurações** > **Novo perfil de configurações**.
2. Digite um nome ou deixe o campo vazio para usar o nome sugerido, como "Perfil 2".
3. Selecione **OK**.

O novo perfil ainda não define nada. Para adicionar configurações a ele, veja [](#profiles-change-settings).

### Alterar as configurações de um perfil {#profiles-change-settings}

1. Vá para **Perfis de configurações** e selecione o perfil.
2. Selecione **Alterar configurações**.

O SandFly diz "As alterações vão para <nome>" e abre as configurações do SandFly com o perfil aplicado. Toda configuração que você alterar vai para o perfil. Quando você volta para a tela do perfil ou para **Perfis de configurações**, ou abre outro app, o SandFly diz "Alterações salvas em <nome>".

Uma configuração alterada enquanto um perfil em uso a define, como a velocidade da fala alterada com os controles de leitura, também é salva nesse perfil. As outras configurações que você altera se aplicam sem perfis.

Para ver as configurações de um perfil, vá para a tela do perfil. **Configurações neste perfil** lista cada configuração pelo título e pelo lugar dela nas configurações do SandFly. Para remover uma configuração do perfil, selecione-a e depois selecione **Remover**. A configuração passa então a ter o valor que tem sem o perfil.

### Usar um perfil agora {#profiles-use}

1. Vá para **Perfis de configurações** e selecione o perfil.
2. Selecione **Usar agora**.

O perfil é usado em todo lugar, inclusive nas configurações do SandFly. Para parar de usá-lo, selecione **Parar de usar** na mesma tela.

Estes comandos, no grupo **SandFly** de comandos, escolhem o perfil usado em todo lugar. Eles não vêm atribuídos por padrão. Veja [](#commands).

- **Escolher perfil de configurações**: abre um menu com **Nenhum perfil de configurações** e os perfis.
- **Próximo perfil de configurações** e **Perfil de configurações anterior**: percorrem os perfis e **Nenhum perfil de configurações**.

O SandFly diz o nome do perfil, como "Perfil de leitura", ou "Nenhum perfil de configurações".

### Usar um perfil automaticamente {#profiles-automatic}

Na tela de um perfil:

- **Usar automaticamente** > **Conteúdo da Web**: usa o perfil enquanto o foco está em conteúdo da Web.
- **Usar automaticamente** > **Leitura contínua**: usa o perfil durante a leitura contínua, como Ler desde o início.
- **Usar automaticamente** > **Edição de texto**: usa o perfil enquanto o foco está em um campo de edição ou no teclado que digita nele.
- **Usar automaticamente** > **Modo de seleção de texto**: usa o perfil enquanto o modo de seleção está ativado. Veja [](#typing-select-text).
- **Usar automaticamente** > **Comandos braille**: usa o perfil enquanto os comandos braille são exibidos na tela, incluindo a pesquisa de apps e **Localizar texto** iniciados a partir deles. Ele deixa de ser usado quando os comandos braille fecham, também quando fecham para dar lugar ao teclado em braille. Requer o Android 11 ou posterior. Veja [](#braille-commands).
- **Apps** > **Adicionar app**: usa o perfil enquanto o app que você escolher é exibido. Para remover um app, selecione-o e depois selecione **Remover**.
- **Teclados** > **Adicionar teclado**: usa o perfil enquanto o teclado que você escolher é exibido. A lista tem os teclados ativados nas configurações do Android. Para remover um teclado, selecione-o e depois selecione **Remover**.

Os perfis usados automaticamente não são usados nas configurações do SandFly, para que elas mostrem as suas configurações sem eles. Também não são usados enquanto o SandFly está desativado.

#### Quando perfis definem a mesma configuração {#profiles-order}

Vários perfis podem estar em uso ao mesmo tempo. Quando eles definem a mesma configuração, vale o perfil usado com **Usar agora** e, depois, o perfil que está mais acima na lista em **Perfis de configurações**. Para mudar a ordem, use **Mover para cima** e **Mover para baixo** na tela de um perfil.

### Renomear, mover ou excluir um perfil {#profiles-manage}

A tela de um perfil também tem:

- **Renomear**: muda o nome do perfil.
- **Mover para cima** e **Mover para baixo**: movem o perfil na lista.
- **Exportar para arquivo**: salva o perfil em um arquivo de itens. Veja [](#profiles-item-files).
- **Excluir**: exclui o perfil, depois que você confirma.

### Fazer backup e restaurar as configurações {#profiles-backup}

**Backup e restauração** salva em um arquivo todas as configurações do SandFly e o seu conteúdo próprio e as substitui pelas de um arquivo, por exemplo para configurar outro telefone do mesmo jeito. **Exportar configurações**, **Importar configurações** e **Referência do formato do arquivo de exportação** não existem nos relógios.

Em versões com o SandFly Pro, **Backup e restauração** também tem **Sincronização de configurações**, que mantém as configurações iguais em vários dispositivos. Consulte [](#pro-sync).

#### Exportar configurações {#profiles-export}

1. Vá para **Backup e restauração** > **Exportar configurações**.
2. Escolha onde salvar o arquivo. O nome sugerido é `sandfly-settings.zip`.

O SandFly diz "Configurações exportadas. As chaves de API não estão incluídas".

O arquivo .zip contém todas as configurações do SandFly e também:

- Etiquetas personalizadas.
- Perfis de configurações. As configurações são salvas como estão sem perfis, e os perfis são salvos separadamente.
- Scripts instalados.
- Temas de som e os sons que você alterou no tema Backtalk.
- A imagem do papel de parede.

Ele deixa de fora:

- As chaves de API, para que você possa compartilhar ou sincronizar o arquivo.
- A licença do SandFly Pro. Em outro telefone, ative o SandFly Pro como um dispositivo à parte. Veja [](#pro).
- A hora da última verificação de atualização.
- Modelos de IA e de reconhecimento de fala baixados, registros e relatórios de problemas.
- Rascunhos de temas de som.
- O login da conta do SandFly.
- As Marcas. Veja [](#reading-place-markers-manage).
- A chave do canal do NVDA Remote e os certificados de relay em que este telefone confia. Veja [](#nvda-remote-settings).

#### Importar configurações {#profiles-import}

1. Vá para **Backup e restauração** > **Importar configurações**.
2. Escolha o arquivo de configurações.

As configurações do arquivo substituem as suas, e o SandFly diz "Configurações importadas". As configurações que o arquivo não contém e as chaves de API deste telefone ficam como estão. Os perfis de configurações em uso são aplicados de novo sobre as configurações importadas.

As etiquetas personalizadas, os perfis de configurações, os scripts e os temas de som do arquivo são adicionados. Cada um substitui o deste telefone que tiver o mesmo item, nome ou ID; os outros ficam. A imagem do papel de parede do arquivo substitui a deste telefone.

**Importar configurações** também lê um arquivo de configurações com a extensão .json, exportado por uma versão anterior do SandFly, e um arquivo de configurações exportado do Backtalk. As configurações de um arquivo do Backtalk substituem as do SandFly, e as configurações que só o SandFly tem ficam como estão.

Se o SandFly disser "Este arquivo não é um arquivo de configurações SandFly ou Backtalk ou não pôde ser lido", o arquivo não é um arquivo de configurações ou está danificado, um arquivo .json tem mais de 5 MB, ou um arquivo .zip tem mais de 300 MB depois de descompactado. Nada é alterado.

### Arquivos de itens {#profiles-item-files}

Um arquivo de itens guarda itens do SandFly de um ou mais tipos, sem outras configurações. Você pode exportar itens, compartilhá-los, editá-los, escrevê-los à mão ou com um chat de IA e importá-los em qualquer telefone com o SandFly. Um arquivo de itens não é um arquivo de configurações: **Importar configurações** não o lê, e **Importar de arquivo** não lê um arquivo de configurações.

Cada uma destas telas tem **Exportar para arquivo** e **Importar de arquivo**:

| Itens | Tela |
| --- | --- |
| Macros | **Macros** |
| Gestos | **Gestos** (exporta o layout de gestos em uso como um perfil de gestos) |
| Perfis de gestos | **Gestos** > **Perfis de gestos** |
| Gestos em apps | **Gestos** > **Gestos em apps** |
| Atalhos do teclado em apps | **Atalhos do teclado** > **Atalhos do teclado em apps** |
| Mapas de teclado | **Atalhos do teclado** (exporta o mapa de teclado em uso) |
| Perfis de configurações | **Perfis de configurações** |
| Dicionário de fala | **Fala** > **Dicionário de fala** |
| Dicionário de símbolos | **Fala** > **Dicionário de símbolos** |
| Dicionário braille | **Braille** > **Dicionário braille** |
| Caracteres braille personalizados | **Braille** > **Teclado em braille** > **Caracteres braille personalizados** |
| Comandos de voz personalizados | **Comandos de voz** |

Os arquivos de itens não estão disponíveis nos relógios.

#### Exportar itens para um arquivo {#profiles-item-export}

1. Vá para a tela dos itens.
2. Selecione **Exportar para arquivo**.
3. Escolha onde salvar o arquivo.

**Exportar para arquivo** em uma tela de lista salva todos os itens da lista. Na tela de um único item, como um perfil de configurações, salva esse item. O SandFly diz "Exportado" ou "Não foi possível exportar".

#### Importar itens de um arquivo {#profiles-item-import}

1. Vá para qualquer uma das telas da tabela em [](#profiles-item-files).
2. Selecione **Importar de arquivo**.
3. Escolha o arquivo de itens.

O SandFly importa todos os itens do arquivo, não importa de qual tela você os importe, exceto na tela **Gestos**, onde um perfil de gestos altera os gestos do layout em uso; veja [](#gestures-files). O SandFly diz o que importou, como "Importado: 2 macros, 1 perfil de gestos". Um item importado substitui o item do mesmo tipo com o mesmo nome, sem diferenciar maiúsculas de minúsculas. Os outros itens ficam. As entradas de dicionário substituem as entradas com o mesmo texto a procurar no mesmo app e no mesmo mecanismo de conversão de texto em fala. Quando uma dessas entradas tem outra substituição, o SandFly pergunta antes: **Substituir** importa no lugar delas as entradas do arquivo, e **Manter as existentes** mantém as entradas deste telefone e importa só as outras entradas. Os caracteres braille personalizados substituem os que têm o mesmo texto na mesma tabela braille. Os comandos de voz personalizados substituem os que têm a mesma frase. Os mapas de teclado importados são sempre mapas de teclado personalizados.

Depois de uma importação, o SandFly lista o que deixou de fora, como comandos, gestos, teclas e configurações desconhecidos, e expressões regulares que recusa. Se o arquivo for um arquivo de configurações, o SandFly diz "Este é um arquivo de configurações. Importe-o em Backup e restauração > Importar configurações". Os arquivos de itens são texto UTF-8; o SandFly não importa um arquivo em outra codificação e diz "Este arquivo não é texto UTF-8 e não foi importado". As mensagens sobre um arquivo que não foi importado, ou sobre itens deixados de fora, aparecem em uma caixa de diálogo.

#### Compartilhar itens no diretório do SandFly {#profiles-item-directory}

Macros, perfis de gestos, mapas de teclado e os gestos e atalhos do teclado de um app podem ser enviados ao diretório do SandFly, onde outros usuários do SandFly os encontram e instalam. Os envios exigem uma conta do SandFly; veja [](#sandfly-account).

Para enviar um item:

1. Abra a tela dele: uma macro, um perfil de gestos, um app em **Gestos em apps** ou **Atalhos do teclado em apps**, ou **Atalhos do teclado** com o mapa de teclado em uso.
2. Selecione **Enviar ao diretório do SandFly**.
3. Digite uma **Descrição** ou deixe-a vazia e selecione **OK**.
4. Leia a mensagem sobre o direito de distribuição e selecione **Concordar e enviar**.

Um envio inclui as macros que o item executa e as macros que essas executam. Os envios de cada conta são identificados por tipo e nome, e os de um app, pelo pacote dele. Enviar o mesmo nome ou app de novo cria a versão seguinte do seu envio, numerada 1, 2 e assim por diante. Um envio igual à sua última versão é recusado. Outras pessoas podem enviar itens com os mesmos nomes; cada um é um item separado.

Para instalar um item, selecione **Diretório do SandFly** na tela **Macros**, **Perfis de gestos**, **Gestos em apps** ou **Atalhos do teclado em apps**, ou em **Mapa de teclado** na tela **Atalhos do teclado**. Na tela de um app, **Diretório do SandFly** lista os envios para esse app. Selecione um item e depois **Instalar**, **Avaliações** ou **Denunciar**. Instalar importa o item e as macros dele como **Importar de arquivo** faz. Quando ele substitui itens deste telefone com os mesmos nomes, o SandFly os lista e pergunta antes; escolha **Substituir** para instalar.

Os itens instalados do diretório e os itens que você enviou mostram a versão deles na lista. Quando uma versão mais nova é enviada, o item aparece em **Atualizações**, no alto da lista. Selecione-o e escolha **Instalar** para atualizá-lo. Os itens instalados não são atualizados automaticamente.

**Pesquisar**, **Categoria**, **Ordenar por**, **Mostrar mais**, **Conta do SandFly**, **Seus envios** e **Notificações de avaliações** funcionam como nos scripts; veja [](#scripts-directory). Sobre as avaliações, veja [](#scripts-directory-reviews).

#### Escrever um arquivo de itens {#profiles-item-reference}

**Backup e restauração** > **Referência do formato do arquivo de exportação** salva um documento, `sandfly-file-format.md`, que descreve os arquivos de itens, seguido dos gestos, comandos e configurações deste telefone, com o valor que cada configuração tem agora. Para que um chat de IA escreva itens para você, dê a ele este arquivo com uma descrição dos itens, salve a resposta como um arquivo e importe-o com **Importar de arquivo**.

O formato é descrito em [](#api-item-files).
