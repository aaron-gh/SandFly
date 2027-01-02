## Pagine ed elementi web {#web}

Il contenuto web può essere una pagina in un browser, come Chrome, o una vista web all'interno di un'app. SandFly lo legge con gli stessi gesti delle altre schermate e aggiunge modi per spostarti per elemento: per intestazione, link, punto di riferimento, controllo di un modulo, elenco o tabella. Questi spostamenti funzionano anche nelle app.

Per spostarti per elemento, usare i controlli di lettura e leggere in modo continuo, consulta [](#reading). Per le scorciatoie da tastiera delle pagine web, comprese quelle a tasto singolo della modalità navigazione, consulta [](#keyboards).

### Leggere una pagina web {#web-read}

- Scorri verso destra o sinistra per passare all'elemento successivo o precedente della pagina. Se scorri oltre l'ultimo elemento della pagina, passi agli elementi che seguono il contenuto web, ad esempio alla barra degli strumenti del browser.
- Tocca lo schermo per leggere l'elemento sotto il dito.
- Per leggere l'intera pagina usa **Leggi dall'alto** o **Leggi dall'elemento selezionato**. Consulta [](#reading-continuous).

SandFly ricava gli elementi successivi e precedenti dagli elementi della pagina, nel loro ordine, e chiede alla pagina quale sia l'elemento successivo solo quando è necessario. In questo modo non salta elementi di una pagina appena aperta.

Se il focus passa a un elemento fuori dalla parte visibile, SandFly scorre la pagina per mostrarlo.

Quando scorri la pagina con due dita o con un comando di scorrimento e l'elemento con il focus esce dalla parte visibile, SandFly sposta il focus al primo elemento visibile, o all'ultimo se scorri all'indietro. Se la pagina cambia o si ricarica e l'elemento con il focus sparisce, SandFly porta il focus sull'elemento che ora si trova al suo posto.

Come vengono letti alcuni elementi:

- Di un punto di riferimento, ad esempio quello di navigazione o quello principale, senti il tipo e il nome. Il contenuto si legge separatamente.
- Le caselle di controllo e i pulsanti di opzione vengono letti con le relative etichette.
- Quando la pagina sposta il focus su un elemento, ad esempio su un post con i tasti J e K di Mastodon, SandFly legge il testo dei link che contiene, come l'autore, l'ora e gli hashtag. I pulsanti e gli spazi tra i link non vengono letti.
- Un'equazione in MathML costituisce un solo elemento e viene letta come formula, ad esempio «x al quadrato più 1 uguale 0, formula». Per spostarti tra le sue parti usa **Esplora formula**. Consulta [](#reading-math).
- Un grafico i cui punti sono etichettati con i rispettivi valori, come nei grafici Highcharts, si può leggere punto per punto con **Esplora grafico**. Consulta [](#reading-charts).

Nota: alcuni motori di sintesi, come Gryphon, si fermano soltanto tra le parti di testo che ricevono. Se, dopo aver lasciato un paragrafo lungo con uno scorrimento, la voce dell'elemento successivo parte in ritardo, attiva **Voce** > **Invia il testo lungo una frase alla volta**. Consulta [](#speech-pronunciation).

### Spostarsi per tipo di elemento {#web-elements}

Scegli il controllo di lettura del tipo di elemento, poi scorri verso il basso per passare al successivo e verso l'alto per tornare al precedente. Se non ci sono altri elementi di quel tipo, SandFly lo annuncia, ad esempio «Nessun elemento intestazione successivo».

Questi controlli di lettura sono attivi per impostazione predefinita:

- **Intestazioni**: intestazioni di qualsiasi livello.
- **Link**: collegamenti.
- **Controlli**: elementi con cui puoi interagire, come pulsanti, caselle di controllo e campi di testo.

Puoi aggiungere questi controlli in **Controlli di lettura**, nelle categorie **Navigazione degli elementi** e **Livelli di intestazioni**:

- **Punti di riferimento**: punti di riferimento come quello principale o quello di navigazione.
- **Pulsanti**
- **Caselle di controllo**
- **Pulsanti di opzione**
- **Modifica campi**
- **Casella combinate**: caselle combinate, come i menu a discesa.
- **Elementi selezionabili**: elementi che possono ricevere il focus di input.
- **Immagini e video**
- **Elenchi**
- **Voci dell'elenco**
- **Tabelle**
- **Link visitati**: link a pagine che hai aperto.
- **Link non visitati**: link a pagine che non hai aperto.
- Da **Intestazione 1** a **Intestazione 6**: intestazioni di uno specifico livello.

Per aggiungere un controllo, consulta [](#commands). Per selezionare un controllo, consulta [](#reading-controls).

Puoi anche spostarti per elemento senza cambiare il controllo di lettura. Assegna gesti ai comandi della categoria **Navigazione per elemento**, come **Intestazione successiva**, **Intestazione precedente** e **Intestazione 1 successiva**. Consulta [](#gestures). Su una tastiera fisica ogni tipo di elemento ha una scorciatoia. Consulta [](#keyboards).

Il comando **Navigazione**, che puoi aggiungere al menu SandFly, elenca i tipi di navigazione tra cui scegliere, ad esempio per carattere, intestazione o punto di riferimento. Se è presente nel menu SandFly, usa **Modifica opzioni di navigazione**, sotto il comando nella schermata **Menu SandFly**, per scegliere i tipi elencati. Consulta [](#commands).

#### Elementi nelle app {#web-elements-in-apps}

Tutti i controlli di lettura, i gesti e le scorciatoie da tastiera per tipo di elemento funzionano anche nelle app, così puoi usare gli stessi comandi nelle pagine web e nelle app. Nelle app gli elementi sono:

| Elemento | Nelle app |
| --- | --- |
| Intestazioni e livelli da Intestazione 1 a Intestazione 6 | Elementi contrassegnati come intestazioni dall'app. Le app non segnalano i livelli, quindi ogni livello passa per tutte le intestazioni. |
| Link | Link nel testo. |
| Controlli | Pulsanti, caselle di controllo, interruttori, campi di testo, cursori e altri elementi interattivi. |
| Punti di riferimento | Barre degli strumenti, delle schede, di navigazione e di ricerca, riquadri con un titolo e contenitori con un titolo. |
| Pulsanti | Pulsanti, pulsanti con immagine e pulsanti di azione flottanti. |
| Caselle di controllo | Caselle di controllo, interruttori e pulsanti di commutazione. |
| Pulsanti di opzione | Pulsanti di opzione. |
| Modifica campi | Campi di testo. |
| Casella combinate | Elenchi a discesa. |
| Elementi selezionabili | Elementi che possono ricevere il focus di input. |
| Immagini e video | Immagini, comprese quelle che puoi attivare. |
| Elenchi | Elenchi e raccolte diversi dalle tabelle. |
| Voci dell'elenco | Righe dell'elenco con il focus. Consulta [](#reading-lists-tables). |
| Tabelle | Tabelle e griglie con righe e colonne. |
| Link visitati | Nessuno. Le app non segnalano i link visitati, quindi SandFly annuncia «Nessun elemento link visitato successivo». |
| Link non visitati | Tutti i link. |

Quando l'elemento successivo è fuori dallo schermo, SandFly fa scorrere l'elenco che lo contiene fino a 10 volte.

**Controlli di lettura** > **Link e controlli solo nel contenuto web**, disattivato per impostazione predefinita, omette **Link** e **Controlli** dall'elenco dei controlli di lettura quando sei fuori dal contenuto web. I gesti e le scorciatoie da tastiera restano disponibili ovunque.

Quando il riconoscimento dello schermo di SandFly Pro aggiunge gli elementi di un'app che non li segnala, puoi leggerli, trovarli al tocco e spostarti tra di loro come tra gli elementi segnalati dall'app. Consulta [](#pro).

### Tabelle nelle pagine web {#web-tables}

In una pagina web, il controllo di lettura **Tabelle** passa da una tabella all'altra. All'interno di una tabella, **Righe e colonne**, **Riga** e **Colonna** ti spostano tra le celle, come nelle app. Consulta [](#reading-tables).

Con una tastiera fisica hai altri comandi nella categoria **Tabelle**, ad esempio per andare all'inizio o alla fine di una riga, di una colonna o della tabella, o per leggere l'intestazione di riga o colonna. Consulta [](#keyboards).

### Azioni nelle pagine web {#web-actions}

Con **Controlli di lettura** > **Cambia automaticamente il controllo di lettura** attivo, SandFly seleziona il controllo **Azioni** quando il focus passa a un elemento che ha azioni. Nelle pagine web lo fa solo sugli elementi che hanno azioni proprie. Sul testo e sui link al suo interno, il controllo che avevi selezionato, ad esempio **Intestazioni**, resta selezionato durante la lettura. Al successivo elemento privo di azioni, SandFly seleziona di nuovo il controllo precedente. Quando **Azioni** è stato selezionato automaticamente e non ha azioni per l'elemento con il focus, gli scorrimenti verso l'alto o il basso usano il controllo che era stato sostituito.

### Modalità navigazione {#web-browse-mode}

La modalità navigazione cambia il funzionamento dei tasti di una tastiera fisica e dei comandi di un display braille. Quando è attiva, i tasti singoli spostano il focus per tipo di elemento, ad esempio H passa all'intestazione successiva, e la pagina non riceve la pressione. Quando è disattivata, i tasti passano alla pagina, per digitare nei campi di testo e usare i controlli che si servono delle frecce. Quando cambia, SandFly dice «Modalità navigazione on» o «Modalità navigazione off». In **Preferenze di lettura** > **Annuncia attivazione e disattivazione della modalità navigazione** puoi scegliere **Riproduci suono** per riprodurre un suono, **Riproduci suono e leggi** per entrambi, oppure **Disattivato**.

Per attivare o disattivare la modalità navigazione, usa **Attiva o disattiva modalità navigazione**, nella categoria **Web**. Puoi assegnarlo a un gesto. Ogni mappa dei tasti ha anche una scorciatoia da tastiera per questo comando. Consulta [](#keyboards).

In modalità navigazione, il tasto di ricerca rapida abbinato a una lettera o a una cifra passa all'elemento successivo che inizia con quella lettera o cifra. In **Scorciatoie da tastiera** > **Ricerca rapida** > **Tasto di ricerca rapida** puoi scegliere il tasto. Per impostazione predefinita è disattivato. Consulta [](#keyboards-fast-search).

Queste impostazioni si trovano nella schermata **Navigazione**:

- **Modalità navigazione intelligente**: attiva o disattiva la modalità navigazione in base all'elemento con il focus. Attiva per impostazione predefinita. SandFly attiva la modalità quando il focus passa a un elemento nel contenuto web e la disattiva sui campi di testo e sui controlli che usano le frecce, ad esempio cursori, caselle di riepilogo, barre dei menu, menu, viste ad albero, griglie, caselle combinate e pulsanti di incremento e decremento. Quando un comando da tastiera sposta il focus di SandFly su uno di questi elementi, vi passa anche il focus di input. Se **Scorciatoie da tastiera** > **Comportamento della mappa dei tasti** > **Inizia la modifica dei campi di testo** è impostato su **Con Tab o attivazione** o **All'attivazione**, oppure se è attiva la navigazione con le frecce, un campo di testo raggiunto da tastiera non riceve il focus di input. La modalità navigazione resta attiva finché non attivi il campo o inizi a digitare. Consulta [](#keyboards-text-field-editing). Se disattivi la modalità nel contenuto web, spostare il focus al suo interno non la riattiva. La modalità si disattiva anche quando il focus di input passa a un campo di testo o a un cursore in un'app.
- **Ricorda la modalità di navigazione in ciascuna app**: SandFly ricorda l'ultima scelta di attivazione o disattivazione per ciascuna app. Se in un'app non hai fatto una scelta, la modalità è disattivata, salvo che **Modalità navigazione intelligente** la attivi nel contenuto web. Disattivato per impostazione predefinita.

### Elenchi di elementi e indirizzi {#web-lists}

Con una tastiera fisica puoi usare questi comandi della categoria **Web** per elencare gli elementi della pagina:

- **Mostra elenco intestazioni**
- **Mostra elenco punti di riferimento**
- **Mostra elenco link**
- **Mostra elenco controlli**
- **Mostra elenco tabelle**

Ognuno apre la ricerca sullo schermo con l'elenco degli elementi di un tipo. Scegli un elemento per portarvi il focus. Fuori dal contenuto web, nell'elenco dei link compare, con il proprio testo, ciascun link contenuto nel testo di un elemento, ad esempio i link in un messaggio di chat. Selezionandone uno porti il focus sull'elemento e apri il link. Se tutto il testo di un elemento è un solo link, nell'elenco compare l'elemento. Con una tastiera fisica collegata, la ricerca sullo schermo offre anche i pulsanti **Tutti gli elementi**, **Intestazioni**, **Punti di riferimento**, **Link**, **Controlli** e **Tabelle**, per scegliere gli elementi da mostrare. Consulta [](#reading-search).

**Leggi l'URL** legge l'indirizzo del link con il focus e **Leggi l'URL della pagina** quello della pagina. Entrambi sono comandi da tastiera. Consulta [](#keyboards).

Per trovare indirizzi web, indirizzi email e numeri di telefono scritti nel testo di un elemento, usa il controllo di lettura **Indirizzi e numeri**. Consulta [](#reading-addresses).

### Impostazioni del contenuto web {#web-settings}

- **Navigazione** > **Modalità navigazione intelligente** e **Ricorda la modalità di navigazione in ciascuna app**: consulta [](#web-browse-mode).
- **Controlli di lettura** > **Link e controlli solo nel contenuto web**: consulta [](#web-elements-in-apps).
- **Controlli di lettura** > **Cambia automaticamente il controllo di lettura**: consulta [](#web-actions).
- È possibile applicare automaticamente un profilo di impostazioni quando il focus è nel contenuto web, ad esempio per impostare una velocità del parlato diversa nelle pagine web. Consulta [](#profiles).
