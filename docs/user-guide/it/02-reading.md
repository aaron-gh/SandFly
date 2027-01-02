## Esplorare e leggere lo schermo {#reading}

SandFly legge l'elemento su cui è posizionato il focus. Puoi spostare il focus toccando lo schermo, scorrendo con un dito oppure utilizzando una tastiera o un display braille. SandFly legge ogni elemento man mano che lo raggiungi. Questo capitolo spiega come esplorare il contenuto, leggere il testo per parti o in modo continuo e scorrere le liste. Descrive inoltre le impostazioni della sezione **Navigazione**.

I gesti descritti in questo capitolo appartengono allo schema predefinito, **Gesti SandFly**. Se in **Gesti** > **Schema dei gesti** hai selezionato **Gesti VoiceOver**, alcuni gesti sono diversi. Per conoscere tutti quelli predefiniti, consulta [](#appendix-gestures). Per modificarli, consulta [](#gestures).

### Il focus di SandFly {#reading-focus}

Il focus di SandFly identifica l'elemento che lo screen reader legge e sul quale agisce. Un rettangolo ne indica la posizione; per modificarne l'aspetto, consulta [](#display).

Il focus di SandFly è distinto dal focus di input, che identifica l'elemento in cui viene inserito il testo digitato con la tastiera. I campi di testo e alcuni contenuti web possono mantenere il focus di input anche quando quello di SandFly si trova altrove.

Un elemento può essere un pulsante, una riga di testo, una voce di una lista, un'immagine o qualsiasi altro contenuto mostrato da un'app. Sono le app a stabilire come suddividere i propri contenuti in elementi. Quando un elemento contiene altro testo, SandFly lo legge per intero come un unico elemento, a meno che in **Navigazione** > **Seleziona separatamente il testo all'interno degli elementi** non sia impostata un'opzione diversa da **Disattivato**. I pulsanti senza etichetta contenuti in un elemento vengono ignorati, a meno che non sia attiva l'opzione **Navigazione** > **Seleziona i pulsanti senza etichetta all'interno degli elementi**. Consulta [](#reading-navigation-settings).

SandFly legge come un documento un elemento che è più alto dello schermo, contiene intestazioni e non ha testo, stato o azioni propri. È il caso, ad esempio, di una risposta lunga in ChatGPT. Le intestazioni e i paragrafi ricevono il focus nell'ordine in cui compaiono nell'elemento. Se attivi un paragrafo, si attiva l'elemento che lo contiene.

### Esplorazione al tocco {#reading-explore}

Tocca lo schermo e muovi il dito. SandFly seleziona e legge l'elemento che si trova sotto il dito. Quando passi su una zona vuota, viene riprodotto un suono.

Dopo il tocco, SandFly attende un breve intervallo prima di selezionare l'elemento, per distinguere un gesto da un semplice tocco. Puoi modificare questo intervallo in **Tocco** > **Ritardo di selezione**. Il valore predefinito è 0,1 secondi. Le impostazioni del tocco sono descritte in [](#touch).

- Toccando lo spazio tra le icone della schermata Home non viene annunciata la pagina, ad esempio «Schermata Home 1 di 2». Puoi comunque raggiungerla con i gesti di scorrimento.
- Una finestra Picture-in-picture, ad esempio un video riprodotto sopra la schermata Home, costituisce un unico elemento, identificato dal nome dell'app seguito da «Picture in picture». I controlli della finestra sono disponibili come azioni dell'elemento. Puoi comunque raggiungere ciascun controllo direttamente al tocco.

### Spostarsi tra gli elementi {#reading-move}

- Per passare all'elemento successivo, scorri verso destra.
- Per passare all'elemento precedente, scorri verso sinistra.

Gli elementi vengono letti nell'ordine stabilito dall'app, generalmente dall'alto a sinistra verso il basso a destra. Se l'elemento successivo di una lista non è visibile, SandFly fa scorrere la lista. Consulta [](#reading-scroll).

Questi gesti non consentono di raggiungere la barra di stato o quella di navigazione. Puoi raggiungerle al tocco oppure mediante il controllo di lettura **Finestre**. I gesti di scorrimento all'interno dell'app non consentono di passare alla tastiera sullo schermo; consulta [](#typing).

Quando raggiungi l'ultimo elemento, un ulteriore gesto di scorrimento si ferma su di esso e riproduce un suono. Con il gesto successivo passi al primo elemento. Per modificare questo comportamento, consulta [](#reading-wrap).

I seguenti comandi permettono di raggiungere le estremità della schermata. Per impostazione predefinita non è associato loro alcun gesto:

- **Imposta lo stato attivo sul primo elemento sullo schermo**
- **Imposta lo stato attivo sull'ultimo elemento sullo schermo**

Per assegnare un gesto o una scorciatoia da tastiera a un comando, consulta [](#commands).

#### Navigazione circolare {#reading-wrap}

Quando **Navigazione** > **Navigazione circolare** è attiva, come avviene per impostazione predefinita, scorrendo oltre l'ultimo elemento si torna al primo e scorrendo prima del primo si raggiunge l'ultimo. L'elemento viene letto insieme al suono **Navigazione circolare**. Consulta [](#sound-navigation-sounds).

- **Navigazione** > **Fermati sull'ultimo elemento prima della navigazione circolare**: il primo gesto oltre l'ultimo o il primo elemento si ferma su di esso, riproducendo il suono di fine. Solo con il gesto successivo si passa all'estremità opposta. L'opzione è attiva per impostazione predefinita e non ha effetto se **Navigazione circolare** è disattivata.
- Se **Navigazione circolare** è disattivata, ogni gesto o pressione di un tasto oltre il primo o l'ultimo elemento legge nuovamente l'elemento, accompagnandolo con il suono di fine. Anche la navigazione per intestazioni, link o controlli nelle app si ferma alle estremità. Le pagine web possono comunque adottare autonomamente la navigazione circolare.

**Navigazione circolare** è anche un controllo di lettura, che puoi aggiungere nella sezione **Controlli di lettura** per attivare o disattivare questa funzione scorrendo verso l'alto o verso il basso. Consulta [](#reading-controls).

**Navigazione** > **Navigazione circolare nei controlli di lettura** stabilisce se i controlli che permettono di scorrere una lista di valori, come **Motore vocale**, **Dispositivo di uscita audio**, **Azioni**, **Indirizzi e numeri** o **Modalità audio**, passano dall'ultimo valore al primo. Quando l'opzione è disattivata, scorrendo oltre il primo o l'ultimo valore questo viene letto nuovamente, insieme al suono di fine. Finché non modifichi l'opzione, essa segue l'impostazione di **Navigazione circolare**. Puoi quindi configurare separatamente il comportamento per gli elementi e per i valori.

### Attivare un elemento {#reading-activate}

- Per attivare l'elemento selezionato, esegui un doppio tocco in qualsiasi punto dello schermo. Corrisponde al comando **Attiva**.
- Per eseguire una pressione prolungata sull'elemento selezionato, esegui un doppio tocco e mantieni il dito premuto. Corrisponde al comando **Tocca e tieni premuto**.

Il doppio tocco con pressione mantiene il contatto sull'elemento finché non sollevi il dito. Se esegui **Tocca e tieni premuto** mediante un altro gesto, un tasto o un menu, viene invece eseguito un clic prolungato. Fanno eccezione gli elementi dell'app Home, sui quali viene mantenuto il contatto per la durata di una pressione prolungata, in modo che le azioni rapide dell'app rimangano aperte.

Quando è selezionato il controllo di lettura **Azioni**, il doppio tocco esegue l'azione scelta al suo interno. Consulta [](#reading-controls).

Se in **Digitazione** è attiva l'opzione **Il tocco doppio sposta il cursore all'inizio o alla fine**, un doppio tocco sul campo di testo in cui stai scrivendo sposta il cursore all'inizio o alla fine del testo. Consulta [](#typing-double-tap-cursor).

In tutti questi casi, **Attiva** si comporta come un doppio tocco, indipendentemente dal gesto, dalla scorciatoia da tastiera, dal comando vocale, dal display braille o dallo script con cui lo esegui.

**Attiva con un tocco**, un comando privo di gesto predefinito, esegue un tocco al centro dell'elemento selezionato. È utile per gli elementi che rispondono soltanto al contatto di un dito. Richiede Android 11 o successivo; nelle versioni precedenti l'elemento viene attivato normalmente.

Per attivare gli elementi sollevando il dito o con un tocco singolo, consulta [](#touch).

### Controlli di lettura {#reading-controls}

Un controllo di lettura stabilisce l'effetto dei gesti di scorrimento verso l'alto e verso il basso. La maggior parte dei controlli permette di spostarsi per tipo di elemento o per unità di testo, ad esempio **Intestazioni** o **Parole**. Altri modificano un'impostazione, come **Velocità del parlato**.

- Per selezionare il controllo di lettura successivo, scorri verso il basso e poi verso l'alto, scorri verso destra o verso il basso con tre dita oppure ruota due dita in senso orario.
- Per selezionare quello precedente, scorri verso l'alto e poi verso il basso, scorri verso sinistra o verso l'alto con tre dita oppure ruota due dita in senso antiorario.
- Per selezionare il primo controllo di lettura della lista in uso, assegna un gesto o una scorciatoia da tastiera a **Primo controllo di lettura**. Per impostazione predefinita non ne ha.
- Per spostarti in base al controllo selezionato, scorri verso il basso per avanzare e verso l'alto per tornare indietro. Corrispondono ai comandi **Sposta il controllo di lettura verso il basso o in avanti** e **Sposta il controllo di lettura verso l'alto o indietro**.
- Con il profilo dei gesti **Controlli di lettura**, scorrendo verso il basso e verso l'alto selezioni il controllo di lettura successivo e precedente, e scorrendo verso destra e verso sinistra ti sposti in base a esso. Consulta [](#gestures-profiles).
- Nei controlli che modificano un valore, come **Regola il cursore**, **Regola il valore** e **Velocità del parlato**, la direzione del gesto determina la variazione, indipendentemente da quale dei due comandi venga eseguito: scorrendo verso l'alto o verso destra aumenti il valore, verso il basso o verso sinistra lo diminuisci. Questo vale per i gesti di scorrimento rettilinei da uno a quattro dita. Nelle lingue con scrittura da destra a sinistra, lo scorrimento verso sinistra aumenta il valore e quello verso destra lo diminuisce, a meno che **Gesti** > **Inverti i gesti nelle lingue da destra a sinistra** non sia disattivato. Con altri gesti, scorciatoie da tastiera e comandi del display braille, **Sposta il controllo di lettura verso l'alto o indietro** aumenta il valore e **Sposta il controllo di lettura verso il basso o in avanti** lo diminuisce.
- Anche il controllo di lettura **Scorri** segue la direzione del gesto rettilineo: verso l'alto o verso destra fa scorrere il contenuto in avanti, verso il basso o verso sinistra lo fa scorrere indietro. Nelle lingue con scrittura da destra a sinistra, lo scorrimento verso sinistra fa avanzare il contenuto e quello verso destra lo fa tornare indietro, a meno che **Inverti i gesti nelle lingue da destra a sinistra** non sia disattivato. Con altri gesti, scorciatoie da tastiera e comandi del display braille, **Sposta il controllo di lettura verso l'alto o indietro** fa scorrere in avanti e **Sposta il controllo di lettura verso il basso o in avanti** fa scorrere indietro.

SandFly annuncia il nome di ciascun controllo di lettura quando lo selezioni. Scorrendo verso destra e verso sinistra continui a spostarti per elemento, indipendentemente dal controllo selezionato, tranne quando utilizzi **Righe e colonne** in una tabella.

I controlli di lettura specifici di alcuni elementi, come **Azioni** per un elemento che dispone di azioni o **Righe e colonne** in una tabella, compaiono nella lista soltanto quando sono applicabili. **Controlli di lettura** > **Cambia automaticamente il controllo di lettura**, attiva per impostazione predefinita, seleziona automaticamente un controllo di questo tipo quando il focus raggiunge un elemento che lo utilizza, ad esempio **Azioni**, **Regola il cursore**, **Regola il valore** o **Correttore automatico**, e ripristina quello precedente quando il focus si sposta altrove. Disattiva l'opzione per mantenere il controllo che hai selezionato. Nelle tabelle, **Righe e colonne** viene selezionato automaticamente in questo modo soltanto se è attiva l'opzione **Navigazione** > **Passa alla navigazione tabella nelle tabelle**.

La sezione **Controlli di lettura** permette di stabilire quali controlli includere nella lista e in quale ordine. Comprende inoltre le liste di controlli di lettura, i controlli personalizzati e le lettere per il comando **Scrivere la lettera di un controllo di lettura**, che permette di selezionare un controllo scrivendo una lettera sullo schermo, ad esempio H per **Intestazioni**. Queste funzioni sono descritte in [](#commands).

Per impostazione predefinita, la lista comprende i seguenti controlli di navigazione: **Caratteri**, **Parole**, **Righe**, **Paragrafi**, **Intestazioni**, **Link**, **Controlli**, **Ricerca sullo schermo** e, nelle tabelle, **Righe e colonne**. Puoi aggiungere gli altri nella sezione **Controlli di lettura**.

#### Leggere il testo per parti {#reading-text}

Questi controlli di lettura permettono di spostarsi nel testo dell'elemento selezionato e poi di proseguire nell'elemento successivo o precedente:

- **Caratteri**: un carattere alla volta.
- **Parole**: una parola alla volta.
- **Righe**: una riga alla volta.
- **Frasi**: una frase alla volta. Una frase termina in corrispondenza dei segni di punteggiatura che ne indicano la fine, compresi quelli cinesi 。！？, oppure alla fine di una riga. Nelle pagine web, una frase che prosegue in un altro elemento, ad esempio un link al suo interno, viene letta in più parti. Questo controllo non è incluso nella lista per impostazione predefinita e non è disponibile nella modalità di selezione. I comandi **Frase successiva** e **Frase precedente**, nella categoria **Navigazione per testo**, consentono di spostarsi per frase senza utilizzare il controllo di lettura.
- **Paragrafi**: un paragrafo alla volta.

In un campo di testo in fase di modifica, questi controlli spostano il cursore e i gesti di scorrimento rimangono all'interno del campo. Per la modifica del testo, consulta [](#typing). Anche i gesti di un profilo, come **Navigazione per testo**, rimangono all'interno del testo dell'elemento selezionato. Consulta [](#gestures-profiles).

SandFly permette inoltre di spostarsi nel testo che un'app disegna direttamente e che non consente agli screen reader di esplorare, come i messaggi di Telegram. In questi testi, una riga termina in corrispondenza di un'interruzione di riga.

#### Spostarsi per tipo di elemento {#reading-kinds}

Questi controlli di lettura permettono di raggiungere l'elemento successivo o precedente di un determinato tipo. Scorri verso il basso per raggiungere il successivo e verso l'alto per raggiungere il precedente.

- **Navigazione predefinita**: un elemento alla volta, come quando scorri verso destra o sinistra. Non è incluso nella lista per impostazione predefinita.
- **Intestazioni**, **Link** e **Controlli**: intestazioni, link ed elementi interattivi, come pulsanti e campi di testo. Funzionano sia nelle app sia nelle pagine web. Con il controllo di lettura **Link**, se scorri verso il basso da un elemento che contiene link, il focus passa al primo link al suo interno prima di passare agli elementi successivi.
- **Finestre**: altre finestre presenti sullo schermo, come i controlli del volume o la barra di navigazione. Non è incluso nella lista per impostazione predefinita.
- **Contenitori**: esce dal contenitore corrente per raggiungere quello successivo o precedente. Sono contenitori le liste, le griglie, le aree scorrevoli, le barre degli strumenti, delle schede, di navigazione e di ricerca, nonché i riquadri. Una barra all'interno di un'altra, come una barra di ricerca in una barra degli strumenti, viene considerata un unico contenitore. Tornando indietro si raggiunge l'inizio del contenitore precedente, tranne nelle pagine web. Non è incluso nella lista per impostazione predefinita.
- **Navigazione verticale**: l'elemento sottostante o sovrastante. Consulta [](#reading-vertical).
- **Segnaposto**: gli elementi che hai contrassegnato sullo schermo. Consulta [](#reading-place-markers). Non è incluso nella lista per impostazione predefinita.
- **Ricerca sullo schermo**: i risultati dell'ultima ricerca. Consulta [](#reading-search).
- **Scorri**: fa avanzare la lista quando scorri verso l'alto o destra e la fa retrocedere quando scorri verso il basso o sinistra. Se una lista non risponde al comando di scorrimento, SandFly le invia direttamente un gesto di scorrimento. Non è incluso nella lista per impostazione predefinita.

I controlli di lettura presenti nelle categorie **Navigazione degli elementi** e **Livelli di intestazioni** della sezione **Controlli di lettura**, come **Punti di riferimento**, **Pulsanti**, **Modifica campi**, **Elenchi** e **Tabelle**, permettono di spostarsi tra gli elementi delle pagine web e funzionano anche nelle app. Consulta [](#web).

L'opzione **Controlli di lettura** > **Link e controlli solo nel contenuto web**, disattivata per impostazione predefinita, esclude **Link** e **Controlli** dalla lista quando non ti trovi in un contenuto web. I gesti e le scorciatoie da tastiera per raggiungere il link o il controllo successivo o precedente continuano a funzionare ovunque.

#### Spostarsi per testo o elemento senza utilizzare un controllo di lettura {#reading-navigation-commands}

Puoi assegnare un gesto o una scorciatoia da tastiera per raggiungere il carattere, la parola, la riga, il paragrafo, l'intestazione, il link, il controllo, il punto di riferimento, il pulsante, la casella di controllo, il pulsante di opzione, il campo di modifica, la casella combinata, l'elemento selezionabile, l'elemento grafico, la lista, l'elemento di una lista, la tabella, il link visitato, il link non visitato o l'intestazione di un determinato livello, successivo o precedente. Questi spostamenti non modificano il controllo di lettura selezionato. Nell'elenco dei comandi assegnabili a un gesto, li trovi nelle categorie **Navigazione per testo** e **Navigazione per elemento**. Consulta [](#gestures).

### Cursori {#reading-sliders}

**Regola il cursore** modifica il valore di un cursore di un incremento alla volta, mediante un gesto di scorrimento, una scorciatoia da tastiera, un comando del display braille oppure i tasti del volume, se è attiva l'opzione **I tasti del volume regolano i cursori**. Nella sezione **Navigazione**, sotto **Cursori**, trovi queste impostazioni:

- **Passo del cursore**: **Come impostato dall'app** (valore predefinito; un cursore Android standard si sposta del 5% del proprio intervallo), **1%** oppure **Passo più piccolo dell'intervallo**: 1 per un cursore con valori interi, 1% per gli altri. **1%** e **Passo più piccolo dell'intervallo** si applicano ai cursori di cui SandFly può impostare il valore; gli altri utilizzano l'incremento stabilito dall'app.
- **Salta i passi che non cambiano il valore**: se dopo un incremento il valore pronunciato rimane invariato, SandFly continua a spostare il cursore nella stessa direzione finché il valore cambia, viene raggiunto il limite dell'intervallo oppure sono stati effettuati 200 incrementi. Un tocco o uno spostamento del focus interrompe l'operazione. Disattivata per impostazione predefinita.

**Inserisci valore**, disponibile tra le azioni di un cursore di cui SandFly può impostare il valore, apre un campo in cui puoi inserire un numero compreso tra il minimo e il massimo indicati. Se il valore viene pronunciato in percentuale, come nel caso di un cursore del volume al 30%, il campo mostra tale percentuale e accetta un valore da 0 a 100, ad esempio 30 o 12,5.

### Lettura continua {#reading-continuous}

SandFly può leggere tutti gli elementi in successione, facendo scorrere le liste quando necessario:

- **Leggi dall'alto**: legge a partire dal primo elemento sullo schermo.
- **Leggi dall'elemento selezionato**: legge a partire dall'elemento che ha il focus. È presente nel menu SandFly per impostazione predefinita.
- **Leggi dall'elemento selezionato per controllo di lettura**: legge a partire dall'elemento che ha il focus, proseguendo soltanto con gli elementi del tipo corrispondente al controllo di lettura selezionato, ad esempio ogni intestazione o ogni link. Se il controllo non consente di spostarsi per tipo di elemento, vengono letti tutti gli elementi.

Questi comandi si trovano nella categoria **Lettura** e non hanno un gesto associato per impostazione predefinita. Puoi eseguirli dal menu SandFly, che si apre con un tocco con tre dita, oppure assegnarli a un gesto o a una scorciatoia da tastiera. Consulta [](#commands).

Durante la lettura continua:

- Scorri verso destra o sinistra per passare all'elemento successivo o tornare a quello precedente. La lettura prosegue da quel punto.
- Premi i tasti del volume per modificare il volume della voce.
- Per interrompere la lettura, tocca lo schermo o esegui un altro gesto.

La prima volta che avvii la lettura continua, SandFly mostra **Funzionamento della lettura continua**. Per visualizzare il messaggio ogni volta, seleziona **Mostra sempre questo messaggio**.

Durante la lettura SandFly mantiene acceso lo schermo. Consulta [](#speech-stop).

### Scorrimento {#reading-scroll}

Scorrendo verso destra o sinistra, le liste scorrono automaticamente quando l'elemento successivo non è visibile. Puoi anche farle scorrere manualmente:

- Per avanzare, scorri verso destra, poi verso sinistra. Il comando è **Scorri in avanti**.
- Per tornare indietro, scorri verso sinistra, poi verso destra. Il comando è **Scorri indietro**. All'inizio di una lista, **Scorri indietro** trascina la lista verso il basso, aggiornandola nella maggior parte delle app. Il trascinamento richiede Android 13 o versioni successive.
- Per far scorrere direttamente l'app, trascina due dita sullo schermo, come faresti con un solo dito senza SandFly.

Nello schema predefinito, i gesti di scorrimento con due dita vengono trasmessi all'app, facendola scorrere. Se attivi **Gesti** > **Gestisci in SandFly gli scorrimenti con 2 dita** nello schema **Gesti SandFly**, questi gesti eseguono dei comandi. I comandi predefiniti sono **Scorri verso l'alto**, **Scorri verso il basso**, **Scorri verso sinistra** e **Scorri verso destra**, che spostano il contenuto nella direzione del gesto. Modificano cursori, selettori numerici, di data e di ora soltanto quando questi hanno il focus. Se nessun elemento consente lo scorrimento orizzontale, **Scorri verso sinistra** e **Scorri verso destra** inviano uno scorrimento con un dito al contenitore a pagine in cui si trova l'elemento con il focus, come le schede delle cartelle in Solid Explorer. Se il focus non è in alcun contenitore a pagine e sullo schermo ne è presente uno solo, lo scorrimento viene inviato a quel contenitore. Questi quattro comandi richiedono Android 11 o versioni successive e non sono disponibili sugli orologi. Per le assegnazioni di **Gesti VoiceOver**, consulta [](#gestures-layout).

In un visualizzatore PDF che non offre azioni di scorrimento, come quello di Google Drive e di altre app che utilizzano la libreria Android per la visualizzazione dei PDF, **Scorri in avanti**, **Scorri indietro**, **Scorri verso l'alto**, **Scorri verso il basso**, **Scorri verso sinistra** e **Scorri verso destra** inviano invece un gesto con un dito sull'area del PDF: verso l'alto per **Scorri in avanti** e **Scorri verso l'alto**, verso il basso per **Scorri indietro** e **Scorri verso il basso**, verso sinistra o destra per i rispettivi comandi. Il gesto attraversa gran parte dell'area di visualizzazione, spostando il documento di quasi una schermata. È necessario Android 13 o versioni successive.

Se una lista a scorrimento verticale non risponde a **Scorri in avanti** o **Scorri indietro**, SandFly le invia direttamente un gesto verso l'alto o il basso, come avviene con il controllo di lettura **Scorri**. Questo comportamento non si applica alla schermata Home o a quella di blocco e richiede Android 13 o versioni successive.

Su un telefono, se uno scorrimento con due dita porta l'elemento selezionato fuori dall'area visibile, SandFly può spostare il focus su un elemento visibile della stessa lista. Quando esegui **Scorri in avanti** o **Scorri indietro** da un elemento di una lista, il focus si sposta insieme alla lista.

Quando non è possibile scorrere ulteriormente nella direzione richiesta, ad esempio alla fine di una lista, **Scorri in avanti**, **Scorri indietro** e i quattro comandi direzionali riproducono il suono **Azione completata o fine raggiunta**. All'inizio di una lista, **Scorri indietro** e **Scorri verso il basso** la trascinano invece verso il basso, senza riprodurre alcun suono. Se eseguiti da un display braille, **Scorri in avanti** e **Scorri indietro** riproducono invece il suono **Comando braille non riuscito**.

Questi comandi, nella categoria **Scorrimento**, non hanno un gesto associato per impostazione predefinita:

- **Scorri fino in cima** e **Scorri fino in fondo** fanno scorrere la lista che ha il focus fino all'inizio o alla fine, una pagina alla volta, quindi selezionano il primo o l'ultimo elemento. Un tocco, un gesto o la pressione di un tasto interrompe l'operazione. Non disponibili sugli orologi.
- **Aggiorna** porta la lista all'inizio e la trascina verso il basso. Richiede Android 13 o versioni successive.
- **Aumenta zoom** e **Riduci zoom** allontanano o avvicinano due dita sull'elemento selezionato oppure al centro dello schermo, in assenza di focus, come nelle mappe, nelle foto e in alcune schermate Home. Le dita si spostano lungo il lato più lungo dell'elemento, a una distanza di almeno 3 cm l'una dall'altra e senza uscire dallo schermo. Richiedono Android 11 o versioni successive.

Mentre scorri con due dita, SandFly riproduce il suono di scorrimento e una leggera vibrazione per ogni elemento che passa. Il tono del suono diventa più acuto man mano che procedi dall'inizio alla fine della lista. Gli scorrimenti automatici effettuati da SandFly per raggiungere l'elemento successivo non producono alcun suono. Per le impostazioni di suono e vibrazione, consulta [](#sound).

#### Scorrimento durante i gesti {#reading-scroll-swipes}

Queste impostazioni della sezione **Navigazione** modificano il comportamento delle liste durante i gesti di scorrimento:

- **Scorri in avanti fino all'elemento successivo**: quando l'elemento selezionato è l'ultimo visibile di una lista, SandFly fa avanzare la lista mentre lo legge, finché compare l'elemento successivo. In questo modo il gesto seguente non deve attendere lo scorrimento. Il focus rimane sull'elemento e non viene riprodotto alcun suono. Dopo uno spostamento all'indietro, SandFly fa invece retrocedere la lista. Lo scorrimento anticipato non avviene nei campi di testo, nei contenuti web o durante la lettura continua e si interrompe quando tocchi lo schermo, premi un tasto o cambia una finestra. Attiva per impostazione predefinita.
- **Leggi l'elemento successivo durante lo scorrimento**: quando un gesto richiede lo scorrimento della lista per raggiungere l'elemento successivo, SandFly lo seleziona e lo legge non appena diventa visibile, mentre la lista è ancora in movimento. Al limite di un'area scorrevole di Android, SandFly può proseguire non appena accerta che lo scorrimento è terminato. Disattiva l'opzione per attendere che la lista rallenti. Attiva per impostazione predefinita.
- **Pronuncia gli elementi prima che compaiano scorrendo**: quando un gesto raggiunge un elemento visibile solo in parte, SandFly lo legge immediatamente, comprese le parti ancora oltre il bordo della lista, senza attendere lo scorrimento. Disattivata per impostazione predefinita, perché alcune app mantengono il testo nascosto al di fuori dell'elemento anziché nasconderlo effettivamente, e in questo caso viene letto anche quel testo.

### Liste e tabelle {#reading-lists-tables}

Quando il focus entra o esce da una lista, SandFly legge informazioni sulla lista, come la posizione dell'elemento. Le opzioni **Preferenze di lettura** > **Pronuncia informazioni sulle liste**, **Pronuncia informazioni su griglie e tabelle** e **Leggi sempre il numero di voci elenco** determinano quali informazioni vengono lette. Consulta [](#verbosity).

Il controllo di lettura **Voci dell'elenco**, i relativi gesti e le scorciatoie da tastiera consentono di raggiungere l'elemento successivo o precedente della lista che ha il focus. Saltano i pulsanti e le altre parti interne di ciascun elemento, come il pulsante Condividi di un post, e fanno scorrere la lista quando l'elemento successivo non è visibile. Dopo l'ultimo elemento, passano alla lista successiva. Al di fuori di una lista, raggiungono l'elemento di lista successivo sullo schermo.

#### Navigare nelle tabelle {#reading-tables}

In una tabella, il controllo di lettura **Righe e colonne** permette di spostarsi tra le celle:

- Scorri verso il basso o verso l'alto per raggiungere la riga successiva o precedente.
- Scorri verso destra o sinistra per raggiungere la colonna successiva o precedente.

Quando è selezionato **Righe e colonne**, i gesti verso destra e sinistra spostano sempre il focus per colonna, indipendentemente dai comandi assegnati loro da un profilo di gesti, da un gesto specifico dell'app o da uno script. Quando il focus esce dalla tabella, SandFly ripristina il controllo di lettura precedente.

I controlli di lettura **Riga** e **Colonna** consentono di spostarsi soltanto per riga o per colonna con gesti verso il basso e verso l'alto. Non sono inclusi nella lista per impostazione predefinita. **Riga successiva**, **Riga precedente**, **Colonna successiva** e **Colonna precedente** sono anche comandi della categoria **Tabelle** che puoi assegnare ai gesti.

L'opzione **Navigazione** > **Passa alla navigazione tabella nelle tabelle**, disattivata per impostazione predefinita, seleziona **Righe e colonne** quando il focus entra in una tabella.

I controlli di lettura delle tabelle compaiono nella lista soltanto all'interno di una tabella. In Fogli Google, SandFly considera la griglia di celle come una tabella, quindi i relativi controlli di lettura e comandi permettono di spostarsi tra le celle. Tra le azioni di una cella sono disponibili **Modifica cella** e **Inserisci formula**.

Le opzioni **Preferenze di lettura** > **Pronuncia i numeri di riga e di colonna** e **Leggi le intestazioni delle colonne** determinano se SandFly legge queste informazioni insieme a ogni cella. Consulta [](#verbosity). I comandi da tastiera per leggere le intestazioni di riga e colonna sono descritti in [](#keyboards).

#### Leggere i nuovi elementi di una lista {#reading-new-list-items}

SandFly può leggere gli elementi che un'app aggiunge a una lista mentre ti occupi di altro, ad esempio i messaggi, i regali e gli ingressi degli utenti nella chat di una diretta TikTok.

1. Sposta il focus su un elemento della lista.
2. Apri il menu SandFly e scegli **Leggi i nuovi elementi di questo elenco**.

Da quel momento SandFly legge ogni elemento aggiunto alla lista ogni volta che l'app la visualizza, anche dopo il riavvio dell'app o del telefono. Per interrompere la lettura, seleziona un elemento della lista e scegli **Interrompi la lettura dei nuovi elementi di questo elenco** nel menu SandFly.

La voce compare nel menu SandFly soltanto quando l'elemento selezionato è una lista o si trova al suo interno. Per escluderla dal menu, rimuovila nella sezione **Menu SandFly**. Consulta [](#commands-edit-menu).

Il comando **Leggi i nuovi elementi di questo elenco**, nella categoria **Lettura**, svolge la stessa funzione per la lista dell'elemento selezionato: attiva o disattiva la lettura dei nuovi elementi. Al di fuori di una lista, annuncia **Non in un elenco**. Non ha un gesto o una scorciatoia da tastiera associati per impostazione predefinita.

- I nuovi elementi vengono letti al termine del messaggio vocale in corso, uno alla volta e al massimo due al secondo. Se ne arrivano più di quanti SandFly riesca a leggere, vengono scartati quelli in attesa da più tempo, in modo che ne rimangano al massimo cinque.
- Lo spostamento del focus o un altro messaggio vocale provocato da una tua azione interrompe la lettura dell'elemento corrente; il nuovo elemento successivo viene letto al termine del messaggio.
- SandFly confronta le righe visibili con quelle precedenti. Funziona sia con le liste che aggiungono elementi alla fine sia con quelle che li aggiungono all'inizio. Un elemento il cui testo cambia, come un contatore di regali, non viene letto nuovamente.
- Le righe che compaiono perché fai scorrere la lista non vengono lette.

**Preferenze di lettura** > **Leggi i nuovi elementi negli elenchi** mostra le liste per cui è attiva questa funzione, insieme al nome della rispettiva app. Per interrompere la lettura dei nuovi elementi, fai doppio tocco su una lista e scegli **Rimuovi**, oppure seleziona **Rimuovi** nelle relative **Azioni**. **Rimuovi tutti gli elenchi**, alla fine, le rimuove tutte.

#### Monitorare l'elemento selezionato {#reading-monitor-item}

Il comando **Attiva o disattiva il monitoraggio dell'elemento selezionato**, nella categoria **Lettura**, monitora l'elemento che ha il focus, ad esempio una barra di avanzamento o un testo di stato. SandFly annuncia **Monitoraggio elemento attivato** e da quel momento legge il testo dell'elemento ogni volta che cambia, anche dopo aver spostato il focus altrove. Esegui nuovamente il comando per interrompere il monitoraggio; SandFly annuncia **Monitoraggio elemento disattivato**. Non ha un gesto o una scorciatoia da tastiera associati per impostazione predefinita; consulta [](#gestures-change).

- SandFly legge il testo, la descrizione del contenuto e quella dello stato dell'elemento e degli elementi al suo interno, come la percentuale di una barra di avanzamento.
- Una modifica viene letta al termine del messaggio vocale in corso, al massimo due volte al secondo. Se il testo cambia nuovamente prima di essere letto, viene letto soltanto quello più recente.
- È possibile monitorare un solo elemento alla volta. Quando l'elemento o la relativa finestra non è più presente sullo schermo, il monitoraggio termina e SandFly annuncia **Elemento monitorato rimosso. Monitoraggio elemento disattivato**. Il monitoraggio termina anche quando SandFly viene messo in pausa.
- Se nessun elemento ha il focus, il comando annuncia **Nessun elemento attivo**.

### Finestre, contenitori ed elementi sottostanti {#reading-windows}

- Per passare alla finestra successiva, scorri verso il basso con quattro dita. Per passare alla precedente, scorri verso l'alto con quattro dita. I comandi corrispondenti sono **Finestra successiva** e **Finestra precedente**.
- Per passare al contenitore successivo, scorri verso destra con quattro dita. Per passare al precedente, scorri verso sinistra con quattro dita. I comandi **Contenitore successivo** e **Contenitore precedente** si fermano sugli stessi contenitori del controllo di lettura **Contenitori**.

**Navigazione** > **Passa dalla barra di stato e dalla barra di navigazione alle altre finestre**, disattivata per impostazione predefinita: quando il focus si trova nella barra di stato o nella barra di navigazione, ad esempio dopo averla toccata, scorrendo oltre il primo o l'ultimo elemento della barra si passa all'app. Se l'opzione è disattivata, la navigazione rimane all'interno della barra ed è circolare.

#### Navigazione verticale {#reading-vertical}

Il controllo di lettura **Navigazione verticale** passa all'elemento sottostante quando scorri verso il basso e a quello sovrastante quando scorri verso l'alto. Salta gli altri elementi della stessa riga, come i pulsanti accanto al titolo di un video o al nome di un file, e rimane nella colonna dell'elemento che ha il focus: da un tasto del tastierino numerico passa a quello immediatamente sopra o sotto. In una lista, rimane al suo interno e la fa scorrere di una pagina quando non ci sono altre righe visibili nella direzione scelta. Alla fine della lista, o al di fuori di essa, passa all'elemento sottostante o sovrastante sullo schermo e riproduce il suono di fine quando non ce ne sono altri.

I comandi **Vai all'elemento sotto** e **Vai all'elemento sopra** consentono gli stessi spostamenti tramite un gesto o una scorciatoia da tastiera, senza utilizzare il controllo di lettura. **Vai all'elemento a sinistra** e **Vai all'elemento a destra** raggiungono l'elemento più vicino nella direzione indicata. Nessuno di questi comandi ha un gesto associato per impostazione predefinita.

#### Segnaposto {#reading-place-markers}

Un segnaposto contrassegna un elemento che desideri ritrovare, come un'intestazione di una pagina web, il campo di scrittura di una chat o un singolo messaggio. Ogni schermata di un'app ha i propri segnaposto, numerati da 1 a 10. Per schermata si intende un'activity dell'app: in alcune applicazioni, come WhatsApp, tutte le chat condividono quindi gli stessi dieci segnaposto. Nel browser, ogni pagina web ha i propri.

I comandi si trovano nella categoria **Segnaposto**. Nessuno ha un gesto o una scorciatoia da tastiera associati per impostazione predefinita.

- **Imposta segnaposto** contrassegna l'elemento che ha il focus con il primo numero disponibile. Se tutti e dieci sono occupati, sposta il segnaposto utilizzato meno di recente e annuncia su quale elemento si trovava. Se l'elemento è già contrassegnato, ne annuncia il numero.
- Da **Imposta il segnaposto 1** a **Imposta il segnaposto 10**: contrassegnano l'elemento che ha il focus con il numero indicato. Se il numero era già assegnato, il segnaposto viene spostato su questo elemento; se l'elemento aveva un altro numero, riceve quello nuovo.
- Da **Vai al segnaposto 1** a **Vai al segnaposto 10**: raggiungono il segnaposto con il numero indicato.
- **Segnaposto successivo** e **Segnaposto precedente** raggiungono il segnaposto successivo o precedente nella schermata. Nelle liste con righe numerate, fanno scorrere la lista fino a un segnaposto più avanti o più indietro.
- **Torna dal segnaposto** ritorna all'elemento su cui ti trovavi prima di raggiungere un segnaposto. Consulta [](#reading-place-markers-return).
- **Elimina segnaposto** elimina il segnaposto dell'elemento che ha il focus, mentre **Elimina tutti i segnaposto di questa schermata** elimina quelli dell'intera schermata.
- **Gestisci segnaposto** elenca i segnaposto di tutte le schermate, consentendo di eliminarli. Consulta [](#reading-place-markers-manage).

Il controllo di lettura **Segnaposto** passa al segnaposto successivo quando scorri verso il basso e al precedente quando scorri verso l'alto, seguendo l'ordine degli elementi nella schermata. Quando non ce ne sono altri, riproduce il suono di fine. Attivalo in **Controlli di lettura**.

I segnaposto vengono conservati anche quando riavvii l'app o il telefono. SandFly ritrova l'elemento contrassegnato in base alla sua posizione e al suo testo, anche dopo aver ruotato lo schermo, aperto un telefono pieghevole o ricaricato una pagina web, purché l'elemento e quelli circostanti siano rimasti invariati. Se l'elemento si trova in una lista e non è visibile, SandFly fa scorrere la lista fino a raggiungerlo. Se la lista consente di raggiungere direttamente una riga, passa a quella in cui si trovava l'elemento. Altrimenti scorre una pagina alla volta, riproducendo un suono discreto per ciascuna pagina, fino a un massimo di dieci pagine dalla posizione iniziale: verso la riga dell'elemento se le righe sono numerate, oppure prima verso l'alto e poi verso il basso se non lo sono. SandFly non scorre verso una riga distante più di dieci pagine e non effettua alcuno scorrimento se la riga è oltre la fine della lista. Tocca lo schermo o premi un tasto per interrompere la ricerca. Se l'elemento non viene trovato, SandFly lo annuncia, riporta la lista alla posizione iniziale e lascia invariati il segnaposto e il focus. Il focus viene spostato soltanto quando un unico nodo corrisponde all'elemento: un messaggio con lo stesso testo in un'altra chat non viene confuso con quello contrassegnato e, se due elementi corrispondono in egual misura, nessuno dei due riceve il focus.

I segnaposto conservano il testo degli elementi contrassegnati, ma non quello digitato nei campi di testo né alcun contenuto dei campi password. Non sono inclusi nei backup o nei profili delle impostazioni e non possono essere utilizzati quando il telefono è bloccato. Subito dopo l'avvio di SandFly, la schermata di un'app viene riconosciuta soltanto quando l'app cambia finestra; nel browser, una pagina viene riconosciuta soltanto quando il suo indirizzo compare nella barra degli indirizzi. Fino a quel momento, SandFly annuncia **Schermata sconosciuta** quando imposti o elimini un segnaposto.

#### Gestire i segnaposto {#reading-place-markers-manage}

**Segnaposto**, nelle impostazioni di SandFly, elenca le schermate che contengono segnaposto. Il comando **Gestisci segnaposto**, nella categoria **Segnaposto**, apre la stessa lista mostrando per prima la schermata da cui è stato eseguito, con il nome **Questa schermata**. Seguono le altre, a partire da quella utilizzata più di recente. Per ciascuna vengono indicati il nome dell'app, il nome della schermata e il numero di segnaposto. Il nome della schermata corrisponde al titolo della finestra, o della pagina nel browser, al momento dell'ultima impostazione di un segnaposto. In assenza di un titolo viene utilizzato il nome della schermata dell'app, ad esempio **Conversazione**, oppure **Pagina** nel browser.

- Fai doppio tocco su una schermata per elencarne i segnaposto, con il numero e il testo di ciascuno. Se l'elemento non ha testo, viene indicato il suo tipo, ad esempio **Pulsante**.
- Fai doppio tocco su un segnaposto e scegli **Elimina segnaposto** per eliminarlo. Il comando è disponibile anche nelle **Azioni** di ciascun segnaposto.
- **Elimina tutti i segnaposto di questa schermata** elimina i segnaposto della schermata, chiedendo conferma se ce n'è più di uno. Si trova alla fine della relativa lista e nelle **Azioni** di ciascuna schermata elencata.
- **Elimina tutti i segnaposto**, alla fine della lista, elimina quelli di tutte le schermate dopo aver chiesto conferma.

La lista non può essere aperta quando il telefono è bloccato.

#### Tornare da un segnaposto {#reading-place-markers-return}

**Torna dal segnaposto**, nella categoria **Segnaposto**, riporta all'elemento su cui ti trovavi quando hai raggiunto un segnaposto con **Vai al segnaposto**, **Segnaposto successivo**, **Segnaposto precedente** o il controllo di lettura **Segnaposto**. Questo elemento costituisce la posizione di ritorno.

- Passando da un segnaposto a un altro, la posizione di ritorno viene mantenuta: **Torna dal segnaposto** ti riporta quindi al punto di partenza.
- Quando torni indietro, l'elemento che lasci diventa la nuova posizione di ritorno; eseguendo nuovamente il comando raggiungi quindi il segnaposto.
- Esiste una sola posizione di ritorno, nella schermata dell'ultimo salto. In un'altra schermata, SandFly annuncia **Nessuna posizione a cui tornare in questa schermata**.
- SandFly ritrova la posizione di ritorno come un segnaposto, facendo scorrere la lista se necessario. Se non la trova, annuncia **Posizione a cui tornare non trovata** e lascia il focus dov'è.

La posizione di ritorno non viene salvata e viene dimenticata quando disattivi SandFly.

### Il focus quando cambia la schermata {#reading-screen-changes}

Quando si apre una finestra o torni a una schermata precedente, SandFly sposta il focus al suo interno: sull'elemento su cui ti trovavi, sul campo di testo contenente il cursore oppure sul primo elemento. Questo vale anche per i menu e le finestre di dialogo di SandFly.

Dopo aver attivato un elemento di una lista, come una cartella nel gestore dei file o una pagina delle Impostazioni, tornando indietro il focus viene riportato su quell'elemento se ricompare nella lista entro due secondi. Questo funziona anche nelle app che modificano la lista senza aprire una nuova finestra.

Per lasciare il focus dov'è, disattiva **Navigazione** > **Sposta lo stato attivo su nuove finestre**. SandFly legge soltanto il nome della finestra e, al gesto di scorrimento successivo, passa al primo elemento. Il focus di accessibilità segue quello di input soltanto quando sposti quest'ultimo con un tasto, ad esempio una freccia o Tab. Sui televisori il focus viene sempre spostato nelle nuove finestre.

Quando l'elemento che ha il focus scompare, ad esempio perché una pubblicità si chiude o una riga viene rimossa dalla lista, SandFly sposta il focus sull'elemento che ne occupa ora la posizione e la lettura prosegue da lì.

### Cercare sullo schermo {#reading-search}

La ricerca sullo schermo consente di trovare gli elementi in base al loro testo.

1. Scorri verso sinistra, poi verso il basso. Questo è il comando **Ricerca sullo schermo**, nella categoria **SandFly**.
2. Digita una parola nel campo di ricerca. SandFly elenca gli elementi corrispondenti e annuncia il numero di risultati.
3. Fai doppio tocco su un risultato per spostarvi il focus.

La finestra di ricerca contiene anche **Schermata successiva** e **Schermata precedente**, che fanno scorrere il contenuto sottostante per cercare in altre parti di una lista, oltre a **Cancella testo inserito** e **Chiudi ricerca**.

Dopo una ricerca, il controllo di lettura **Ricerca sullo schermo** consente di spostarti tra i risultati: scorri verso il basso per il successivo e verso l'alto per il precedente. La ricerca sullo schermo non è disponibile sugli smartwatch.

### Indirizzi e numeri {#reading-addresses}

Il controllo di lettura **Indirizzi e numeri** elenca gli indirizzi web, gli indirizzi email, i numeri di telefono e i codici da quattro a otto cifre presenti nel testo dell'elemento che ha il focus, anche quando l'app non li rende collegamenti, ad esempio in un messaggio di chat o in una notifica contenente un codice monouso.

1. Nella schermata **Controlli di lettura**, aggiungi **Indirizzi e numeri**. È disattivato per impostazione predefinita.
2. Porta il focus sull'elemento e seleziona **Indirizzi e numeri**.
3. Scorri verso l'alto o verso il basso finché SandFly legge l'indirizzo o il numero desiderato.
4. Fai doppio tocco. Un indirizzo web viene aperto, un indirizzo email apre un nuovo messaggio, un numero di telefono viene aperto nell'app Telefono (**Chiama** seguito dal numero) e un codice viene copiato (**Copia** seguito dal codice).

**Indirizzi e numeri** è disponibile anche come voce del menu SandFly e come comando nella categoria **Attivazione**. **Controlli di lettura** > **Indirizzi e numeri da includere** consente di attivare o disattivare ciascun tipo: **Indirizzi web**, **Indirizzi email**, **Numeri di telefono** e **Codici**.

I numeri di telefono vengono individuati dal classificatore di testo di Android, che riconosce anche date, orari, indirizzi postali e numeri di volo. Le cifre contenute in questi elementi, così come quelle unite a una parola, a un nome utente, a un orario o a un importo, non vengono elencate come codici. Gli altri numeri da quattro a otto cifre, come un anno nel titolo di una notizia, vengono invece elencati come codici. Il testo viene analizzato quando utilizzi il controllo di lettura con un gesto di scorrimento o apri il menu SandFly; l'operazione può richiedere fino a un secondo. Su Android 8, oppure quando il classificatore non risponde entro un secondo, vengono elencati soltanto gli indirizzi web ed email.

### Matematica {#reading-math}

SandFly legge le espressioni matematiche in qualsiasi app:

- **Equazioni nelle pagine web**: MathML in Chrome, WebView e nelle app che mostrano pagine web, comprese quelle che utilizzano MathJax e KaTeX. Un'equazione costituisce un singolo elemento, viene letta come espressione matematica ed è seguita dalla parola «matematica», ad esempio «x al quadrato più 1 uguale 0, matematica».
- **LaTeX nel testo**: LaTeX racchiuso tra simboli `$`, `$$`, `\(` e `\)`, oppure `\[` e `\]`, o in un ambiente come `\begin{equation}`, nel testo di qualsiasi elemento, ad esempio una risposta in una chat con l'IA. **Preferenze di lettura** > **Leggi LaTeX come formula matematica** disattiva questa funzione. Spostandoti per carattere in un campo di testo vengono letti i singoli caratteri.

Viene letta anche la notazione scientifica:

- **Chimica**, mediante `\ce{…}` di LaTeX: «2 H 2 più O 2 produce 2 H 2 O», cariche come «S O 4 2 meno», stati come «acquoso» e la freccia di equilibrio.
- **Unità di misura** dopo i numeri, mediante `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}` o testo digitato come 9.8 m/s²: «9,8 metri al secondo quadrato».
- **Vettori**: lettere in grassetto («v in grassetto»), frecce («vettore v»), accenti circonflessi («i cappello»), prodotto scalare e prodotto vettoriale tra vettori e «modulo di» tra barre verticali.
- **Fisica**: derivate, come «derivata di y rispetto a x» e «derivata parziale seconda di f rispetto a x», i comandi `\dv`, `\pdv`, `\abs`, `\norm` e `\braket` del pacchetto physics, la notazione di Dirac («bra psi», «ket psi») e i nuclidi («C 14, numero atomico 6»).
- **Biologia**: sequenze di DNA, RNA e proteine nel testo, di almeno 12 basi o 20 amminoacidi. Consulta [](#reading-math-explore).

Le espressioni brevi vengono lette in forma concisa, ad esempio «x al quadrato», «a fratto b» e «radice quadrata di x». Una parte più lunga termina con «fine frazione», «fine radice», «fine esponente», «fine pedice» o «fine valore assoluto». Una matrice viene letta riga per riga, ad esempio «matrice 2 per 2; riga 1; a, b; riga 2; c, d»; per una matrice più grande o con elementi più lunghi viene indicata anche la colonna di ciascun elemento. Una funzione definita a tratti viene letta come «2 casi; caso 1; x se x è maggiore o uguale a 0; caso 2; …». Sul display braille, le equazioni e il LaTeX vengono rappresentati secondo il **Codice braille matematico**. Poiché il display braille ha una sola riga, le righe di una matrice vengono mostrate una dopo l'altra, ciascuna racchiusa tra parentesi ingrandite; nel codice UEB le righe sono separate dai punti 4-5-6 e da uno spazio. Consulta [](#braille-displays-settings).

#### Esplorare le espressioni matematiche {#reading-math-explore}

**Esplora formula** consente di spostarti tra le parti dell'equazione presente nell'elemento che ha il focus, come avviene con MathCAT in NVDA. Scegli **Matematica e scienze** > **Esplora formula** nel menu SandFly, oppure utilizza il comando **Esplora formula** nel gruppo **Lettura** di **Comandi**. SandFly annuncia «Esplorazione formula» e legge la prima parte.

- Scorri verso destra o sinistra: passa alla parte successiva o precedente dello stesso livello, ad esempio al termine successivo di una somma. Superata l'ultima parte di una frazione, di una radice o di un'altra espressione, l'esploratore ne esce e prosegue, ad esempio «fuori dal numeratore, nel denominatore, 2».
- Scorri verso il basso: entra nella parte corrente, ad esempio «nel numeratore, x più 1». Un numero o un nome composto da più caratteri, come 365 o sin, viene esplorato carattere per carattere.
- Scorri verso l'alto: torna alla parte che contiene quella corrente.
- Doppio tocco: legge l'intera equazione.

Quando entri in una parte, viene indicata anche la sua posizione: «nel numeratore», «nel denominatore», «nella base», «nell'esponente», «nel pedice», «nel radicando», «nell'indice», «nel limite inferiore», «nel limite superiore», «sotto» o «sopra», e «nella riga» e «nella colonna» per le matrici. Alle estremità dell'equazione SandFly annuncia «inizio della formula» o «fine della formula»; se una parte non contiene altre parti, «livello più interno»; se ti trovi sull'intera equazione, «livello più esterno». Qualsiasi altro gesto, o lo spostamento del focus su un altro elemento, termina l'esplorazione.

Sul display braille, durante l'esplorazione viene mostrata l'intera equazione nel **Codice braille matematico**, con i punti 7 e 8 sotto la prima e l'ultima cella della parte corrente.

Con una tastiera fisica, come con MathCAT in NVDA:

- Freccia destra e freccia sinistra: parte successiva o precedente.
- Freccia giù: entra nella parte corrente. Freccia su: torna al livello superiore.
- Home e Fine: prima o ultima parte dello stesso livello.
- Invio: indica la posizione della parte, ad esempio «nel numeratore, x».
- Spazio: legge nuovamente la parte corrente.
- Maiusc+Spazio: equivale al doppio tocco.
- Esc: termina l'esplorazione.

Vengono intercettati soltanto questi tasti quando non sono premuti insieme a Ctrl, Alt o al tasto SandFly; le scorciatoie da tastiera continuano a funzionare come prima. Con un display braille:

- Elemento successivo e precedente: parte successiva o precedente.
- Riga successiva e precedente: entra nella parte corrente o torna al livello superiore.
- Inizio e fine: prima o ultima parte dello stesso livello.
- Attiva (punto 8 per impostazione predefinita): equivale al doppio tocco.
- Pressione prolungata (Spazio con i punti 3 5 6 per impostazione predefinita): indica la posizione della parte.
- Un tasto di cursor routing: raggiunge la parte dell'equazione corrispondente alla cella.
- Indietro: termina l'esplorazione.

Lo scorrimento del display braille consente di spostarti lungo l'equazione. Qualsiasi altro gesto, tasto o comando del display termina l'esplorazione ed esegue poi la propria funzione abituale. Gli stessi tasti e comandi consentono di esplorare grafici e sequenze, il cui punto o codone corrente viene mostrato sul display in parole.

Su un elemento che contiene una sequenza di DNA, RNA o proteine, ma nessuna espressione matematica, **Matematica e scienze** offre **Esplora sequenza**: scorrendo verso destra o sinistra ti sposti di codone in codone, ad esempio «codone 1, A T G, metionina», oppure di amminoacido in amminoacido nel caso di una proteina; scorrendo verso il basso esplori un codone base per base, mentre il doppio tocco indica il tipo di sequenza, la lunghezza, il numero di codoni e il contenuto di GC.

In un elemento contenente testo, l'esploratore legge il LaTeX presente oppure le parti che contengono simboli matematici, come x² + 2x + 1 = 0, senza leggere le parole circostanti.

#### Copiare le espressioni matematiche {#reading-math-copy}

**Matematica e scienze**, nel menu SandFly, offre anche **Copia come LaTeX**, **Copia come braille Nemeth** e **Copia come testo semplice**, ad esempio x² + √2. La voce **Matematica e scienze** compare quando l'elemento che ha il focus contiene un'espressione matematica o una sequenza. Per scrivere espressioni matematiche, consulta [](#typing-math).

### Grafici {#reading-charts}

**Esplora grafico** consente di spostarti tra i dati di un grafico. Scegli **Matematica e scienze** > **Esplora grafico** nel menu SandFly oppure usa il comando **Esplora grafico** del gruppo **Lettura** in **Comandi**. SandFly individua i dati in:

- una tabella di numeri, con le etichette nella prima colonna e una serie di dati in ciascuna colonna numerica;
- un grafico le cui barre, punti o fette hanno etichette che ne indicano i valori, come avviene nelle pagine web che utilizzano librerie di grafici accessibili quali Highcharts;
- un elenco di valori con etichette all'interno di un testo, ad esempio «Gen: 32, Feb: 40, Mar: 28»;
- la descrizione di un elemento identificato come grafico, con un elenco di valori come «Veglia 19%, REM 6%, Sonno leggero 50%, Sonno profondo 23%», come in Samsung Health;
- un grafico rappresentato da un'immagine oppure un elemento di un'app la cui descrizione inizia con «Chart» o il cui ID risorsa identifica un grafico, senza dati nella descrizione: in questo caso la lettura è affidata al servizio AI per le descrizioni delle immagini, quando le risposte AI sul dispositivo o **Descrivi l'immagine** possono inviare immagini a tale servizio. Durante l'attesa, SandFly riproduce i suoni di avanzamento.

SandFly annuncia «Esplorazione grafico» e descrive ciò che il grafico rappresenta: il tipo, il titolo, il numero di barre, punti o fette, i valori minimo e massimo con le rispettive etichette e l'andamento dei valori, crescente, decrescente o senza una tendenza evidente. Per un grafico a torta indica anche la fetta più grande e la sua percentuale. A questo punto:

- Scorri verso destra o sinistra: raggiungi il punto successivo o precedente, ad esempio «Feb, 40». Viene riprodotto un suono la cui altezza aumenta in funzione del valore, da 220 Hz per il valore minimo del grafico a 1760 Hz per quello massimo. Nei grafici a linee viene poi annunciata la variazione rispetto al punto precedente, ad esempio «aumento di 8»; nei grafici a torta, la percentuale della fetta, ad esempio «25 percento».
- Scorri verso il basso o verso l'alto: passi alla serie successiva o precedente, mantenendo lo stesso punto, ad esempio «serie 2 di 3, Osaka».
- Doppio tocco: riproduce la serie sotto forma di grafico sonoro, con un suono per ciascun punto.

Qualsiasi altro gesto, oppure lo spostamento del focus su un altro elemento, termina l'esplorazione. La voce **Matematica e scienze** propone **Esplora grafico** quando l'elemento che ha il focus contiene dati di un grafico, è un'immagine identificata come tale, ad esempio «Grafico a barre delle vendite», oppure è un grafico di un'app, ad esempio «Grafico, ossigeno nel sangue». Il comando tenta comunque di analizzare qualsiasi immagine.

### Copiare il testo dallo schermo {#reading-copy-text}

**Copia testo dallo schermo**, un comando della categoria **Modifica del testo** a cui non è assegnato alcun gesto predefinito, apre una finestra contenente il testo visualizzato sotto forma di elenco di caselle di controllo.

Se è presente una lista o una pagina scorrevole, **Scorri verso l'alto**, sopra l'elenco, e **Scorri verso il basso**, sotto di esso, fanno scorrere il contenuto di una pagina oltre il testo già elencato e aggiungono quello della nuova pagina. SandFly annuncia «Aggiunti» e il numero di frammenti aggiunti. I frammenti selezionati rimangono tali. Quando si raggiunge l'inizio o la fine della lista, SandFly annuncia «Nessun altro testo». Alla chiusura della finestra, la lista torna alla posizione originale.

1. Esegui **Copia testo dallo schermo**.
2. In **Granularità**, scegli come suddividere il testo: **Indirizzi e numeri**, **Caratteri**, **Parole** o **Paragrafi**. Inizialmente è selezionato **Parole**.
3. Seleziona i frammenti desiderati. Per selezionare un intervallo, esegui un doppio tocco e tieni premuto sul primo frammento e poi sull'ultimo, oppure usa le azioni **Inizia selezione** e **Termina selezione**. **Seleziona tutto** seleziona tutti i frammenti.
4. Scegli **Copia**. I frammenti selezionati vengono copiati in ordine: le parole separate da uno spazio, i caratteri senza separatori, i paragrafi separati da una riga vuota e gli indirizzi e i numeri uno per riga.

**Indirizzi e numeri** elenca tutti gli indirizzi web, gli indirizzi e-mail, i numeri di telefono e i codici presenti, così come sono scritti, consentendoti ad esempio di copiare un numero di telefono anziché chiamarlo. Questa opzione compare solo se sono presenti elementi di questo tipo e li elenca tutti, indipendentemente dal valore di **Indirizzi e numeri da includere**. La loro individuazione può ritardare l'apertura della finestra fino a un secondo.

La finestra può contenere al massimo 1.000 frammenti. Se il testo è più lungo, SandFly annuncia «Elenco limitato a» seguito dal numero di elementi. Per altri metodi di copia del testo, consulta [](#typing).

### Leggere i widget delle app {#reading-app-widgets}

**Widget delle app**, nelle impostazioni di SandFly, aggiunge widget di altre app, come le previsioni del tempo, le prossime partenze da una fermata o l'avanzamento di un download, in modo che SandFly ne legga il testo senza passare alla schermata Home. I widget non vengono mostrati sullo schermo.

- **Aggiungi widget** elenca le app che hanno widget, poi i widget dell'app scelta. La prima volta, Android chiede se consentire a SandFly di creare widget e di accedere ai loro dati. Un widget con impostazioni, come la città di un widget meteo, le apre prima di essere aggiunto.
- Ogni widget prende il nome dalla sua app e dal widget, ad esempio «Meteo: Previsioni». Ha le azioni **Mostra testo**, che mostra il suo testo in una finestra di dialogo, **Impostazioni del widget**, per i widget le cui impostazioni si possono modificare dopo l'aggiunta, **Rinomina** e **Rimuovi**. Scegliendo un widget vengono elencate le stesse azioni.
- «Widget non disponibile» sotto un widget indica che la sua app al momento non lo mostra. Un widget la cui app viene disinstallata esce dall'elenco.

Ogni widget ha un comando **Leggi widget**, ad esempio **Leggi widget: Meteo: Previsioni**, nella categoria **Widget delle app**, senza gesto né scorciatoia da tastiera finché non ne assegni uno. Legge il testo mostrato dal widget, nell'ordine delle sue viste, ad esempio «Fermata A, 12:05, Linea 4», e la descrizione delle icone senza testo. Di una lista in un widget vengono letti al massimo i primi 30 elementi. Un widget con una lista caricata dalla sua app può richiedere fino a 2,5 secondi. Quando il widget non mostra testo, SandFly annuncia «Nessun testo nel widget»; quando non può essere letto, «Widget non disponibile».

Per aggiungere i widget a **Leggi stato**, attiva **Widget delle app** in **Preferenze di lettura** > **Lettura dello stato**. Consulta [](#verbosity-status-readout).

Gli script leggono i widget con `sf.widgets`. Consulta [](#api-scripting).

Un widget mostra ciò che la sua app ha inviato per ultimo; se un'app aggiorna il widget solo di tanto in tanto, anche lì le informazioni possono non essere aggiornate. **Widget delle app** non è disponibile sugli smartwatch e sui televisori.

### Impostazioni di navigazione {#reading-navigation-settings}

La schermata **Navigazione** delle impostazioni di SandFly contiene le seguenti opzioni:

- **Navigazione circolare**: scorrendo oltre l'ultimo elemento si torna al primo e, scorrendo prima del primo, si passa all'ultimo. Attiva per impostazione predefinita. Consulta [](#reading-wrap).
- **Fermati sull'ultimo elemento prima della navigazione circolare**: il primo gesto di scorrimento oltre la fine si ferma all'ultimo elemento; quello successivo torna al primo. Attiva per impostazione predefinita.
- **Navigazione circolare nei controlli di lettura**: i valori dei controlli di lettura passano dall'ultimo al primo. Segue l'impostazione **Navigazione circolare** finché non la modifichi.
- **Passa dalla barra di stato e dalla barra di navigazione alle altre finestre**: scorrendo oltre la fine di una barra di sistema si passa all'app. Disattiva per impostazione predefinita. Consulta [](#reading-windows).
- **Sposta lo stato attivo su nuove finestre**: il focus si sposta nelle finestre che si aprono. Attiva per impostazione predefinita. Consulta [](#reading-screen-changes).
- **Pronuncia gli elementi prima che compaiano scorrendo**: gli elementi parzialmente fuori dallo schermo vengono letti prima che la lista scorra. Disattiva per impostazione predefinita. Consulta [](#reading-scroll-swipes).
- **Scorri in avanti fino all'elemento successivo**: le liste scorrono in anticipo mentre viene letto l'ultimo elemento visibile. Attiva per impostazione predefinita.
- **Leggi l'elemento successivo durante lo scorrimento**: l'elemento successivo viene letto non appena compare. Attiva per impostazione predefinita.
- **Seleziona separatamente il testo all'interno degli elementi**: determina quali testi e stati all'interno di un elemento ricevono un focus indipendente, in modo da poterli raggiungere con i gesti di scorrimento o con l'esplorazione al tocco. Attivando una porzione di testo si attiva l'elemento che la contiene. Il comando **Seleziona separatamente il testo all'interno degli elementi**, nella categoria **Navigazione**, passa da un'opzione all'altra e annuncia quella scelta.
  - **Disattivato**, l'opzione predefinita: l'elemento viene letto come un tutt'uno.
  - **Solo il testo non presente nell'etichetta dell'elemento**: una porzione di testo o uno stato riceve un focus indipendente solo se l'elemento non lo annuncia già, ad esempio quando l'app assegna all'elemento un'etichetta che omette parte del testo visualizzato al suo interno. Nel confronto non si tiene conto di maiuscole, minuscole, punteggiatura e spazi. L'elemento rimane raggiungibile con il focus.
  - **Sempre**: ogni porzione di testo e ogni stato riceve un focus indipendente. L'elemento stesso rimane raggiungibile con il focus solo se possiede testo, uno stato o azioni propri.
- **Seleziona i pulsanti senza etichetta all'interno degli elementi**: un pulsante privo di etichetta contenuto in un altro elemento, ad esempio un'immagine senza etichetta resa cliccabile dall'app all'interno di una riga a sua volta cliccabile, riceve un focus indipendente, così da poterlo raggiungere con i gesti di scorrimento o con l'esplorazione al tocco. Viene letto come gli altri pulsanti senza etichetta e puoi assegnargli un'etichetta personalizzata; consulta [](#scripts-labels). Disattiva per impostazione predefinita. I pulsanti con etichetta contenuti negli elementi ricevono sempre un focus indipendente.
- **Passa alla navigazione tabella nelle tabelle**: quando il focus entra in una tabella, viene selezionato **Righe e colonne**. Disattiva per impostazione predefinita. Consulta [](#reading-tables).
- **Modalità navigazione intelligente** e **Ricorda la modalità di navigazione in ciascuna app**: consulta [](#web).
- **Passo del cursore** e **Salta i passi che non cambiano il valore**, nella sezione **Cursori**: consulta [](#reading-sliders).
- **Leggi le citazioni di risposta di Telegram con il messaggio**, nella sezione **App**: consulta [](#reading-telegram).

#### Telegram {#reading-telegram}

In Telegram e nelle app derivate, come Nekogram:

- Con **Navigazione** > **Leggi le citazioni di risposta di Telegram con il messaggio** attiva, come avviene per impostazione predefinita, SandFly legge anche la citazione del messaggio a cui si risponde, dopo l'ora, annunciando «in risposta a», il mittente e il testo. La citazione non riceve un focus indipendente; l'azione **Vai al messaggio citato**, disponibile tra le azioni del messaggio, mostra il messaggio citato. Disattiva l'impostazione per rendere la citazione un elemento indipendente; in tal caso l'azione **Vai al messaggio citato** non è disponibile.
- Il pulsante Condividi accanto a ciascun messaggio di un canale non riceve il focus durante i gesti di scorrimento o l'esplorazione al tocco. È disponibile tra le azioni del messaggio, con il nome assegnatogli da Telegram, ad esempio **Condividi**.
