## Gesti {#gestures}

SandFly esegue un comando per ogni gesto che compi sul touchscreen: scorrimenti, tocchi, movimenti a partire dai bordi, rotazioni con due dita e altro ancora. Alla maggior parte dei gesti puoi assegnare qualsiasi comando, modificandoli in **Gesti**. Questo capitolo descrive i diversi tipi di gesti, le relative impostazioni, i gesti specifici delle singole app e i profili dei gesti.

I comandi assegnati per impostazione predefinita a ciascun gesto sono elencati in [](#appendix-gestures). I singoli comandi sono descritti in [](#commands).

### Come SandFly riconosce i gesti {#gestures-recognition}

Quando appoggi un dito sullo schermo o lo muovi lentamente, esegui un'esplorazione al tocco: SandFly legge l'elemento sotto il dito. Un movimento rapido o una serie di tocchi costituisce invece un gesto. Per l'esplorazione al tocco, consulta [](#reading).

Da Android 13 in poi, SandFly riconosce direttamente i gesti. Molti di quelli descritti in questo capitolo richiedono questa modalità: il rotore, i gesti sui bordi e negli angoli, lo sfregamento, i gesti di avvicinamento e allontanamento delle dita, lo scorrimento con mantenimento, gli scorrimenti in tre direzioni, quelli in due tratti, i tocchi seguiti da uno scorrimento, i gesti con un dito mantenuto appoggiato, i gesti ad angolo con due dita, il triplo e il quadruplo tocco con un dito, il quadruplo tocco con tre dita, il doppio tocco con due dita alle estremità superiore e inferiore e i tocchi con quattro dita nella metà superiore o inferiore. Anche le impostazioni dei tempi nella schermata **Gesti** richiedono questa modalità. I gesti con due o più dita richiedono Android 11 o successivo.

Il riconoscimento diretto da parte di SandFly è controllato da **Impostazioni sviluppatore** > **Gestisci i gesti in SandFly**, attivo per impostazione predefinita. Se lo disattivi, sarà Android a riconoscere i gesti e quelli appena descritti, insieme alle relative impostazioni, non saranno disponibili. Dopo aver modificato questa impostazione, disattiva e riattiva SandFly.

### Tocchi {#gestures-taps}

- **Un dito**: il doppio tocco attiva l'elemento selezionato, mentre il doppio tocco mantenendo il dito appoggiato equivale a una pressione prolungata sull'elemento. Vedi **Doppio tocco e pressione** in [](#gestures-timing). Questi gesti non sono modificabili. **Triplo tocco** e **Tocca quattro volte**, nella categoria **1 dito**, non eseguono alcun comando per impostazione predefinita e funzionano ovunque sullo schermo. Non sono disponibili sugli smartwatch.
- **Due, tre e quattro dita**: con ciascun numero di dita puoi eseguire un tocco, un doppio tocco, un triplo tocco e un doppio tocco mantenendo le dita appoggiate. Con due e tre dita puoi anche eseguire un triplo tocco mantenendo le dita appoggiate; con tre dita sono disponibili anche il tocco prolungato e il quadruplo tocco.
- **Due dita in alto e in basso**: **Doppio tocco con 2 dita, in alto e in basso** è un gesto distinto. Quando gli è assegnato un comando, un doppio tocco con un dito nel terzo superiore e l'altro nel terzo inferiore esegue quel comando anziché quello di **Doppio tocco con 2 dita**. Le estremità superiore e inferiore sono quelle del dispositivo tenuto in verticale: su un telefono, quella dell'altoparlante per le chiamate e quella della porta di ricarica, anche quando il display è orientato orizzontalmente.
- **Quattro dita su metà dello schermo**: **Tocco con 4 dita nella metà superiore** e **Tocco con 4 dita nella metà inferiore** sono gesti distinti. Quando a uno di essi è assegnato un comando, un tocco con tutte e quattro le dita nella metà corrispondente lo esegue al posto di **Tocco con 4 dita**. Se le dita si trovano in entrambe le metà, viene riconosciuto **Tocco con 4 dita**.

Un tocco con due, tre o quattro dita esegue il comando quando sollevi le dita, a meno che non sia assegnato un comando a un gesto più lungo che inizia con gli stessi tocchi, come un ulteriore tocco, un tocco prolungato o un tocco seguito da uno scorrimento. In tal caso SandFly attende il tocco successivo. Se una qualsiasi delle dita si muove durante un tocco con più dita, il gesto non viene più considerato un tocco. Il quadruplo tocco con tre dita viene sempre eseguito immediatamente.

Il doppio tocco con un dito viene eseguito quando sollevi il dito, a meno che a **Triplo tocco** o **Tocca quattro volte** sia assegnato un comando. In tal caso SandFly attende un ulteriore tocco e l'attivazione mediante doppio tocco avviene al termine dell'attesa. Il triplo tocco comporta un'attesa solo se a **Tocca quattro volte** è assegnato un comando. Negli angoli in cui è configurato un gesto specifico, i tocchi vengono riconosciuti come tocchi nell'angolo; consulta [](#gestures-corners).

**Tempo tra i tocchi con un dito** stabilisce quanto SandFly attende un ulteriore tocco con un dito. Consulta [](#gestures-timing).

### Scorrimenti {#gestures-swipes}

Uno scorrimento consiste nel muovere rapidamente una o più dita in una direzione. Gli scorrimenti con un dito verso sinistra e destra portano all'elemento precedente e successivo, mentre quelli verso l'alto e il basso modificano il valore del controllo di lettura corrente. Consulta [](#reading).

Gli scorrimenti con due dita fanno scorrere il contenuto dell'app oppure eseguono comandi di SandFly; consulta [](#gestures-two-finger-swipes). Quelli con tre e quattro dita eseguono comandi di SandFly.

#### Gesti di andata e ritorno e gesti ad angolo {#gestures-two-direction}

Un gesto di andata e ritorno consiste nello scorrere in una direzione e poi in quella opposta senza sollevare il dito, come **Scorri verso l'alto, poi verso il basso**. Un gesto ad angolo consiste nello scorrere in una direzione e poi cambiare direzione formando un angolo retto, come **Scorri verso il basso, poi verso destra**. Si trovano nelle categorie **1 dito, avanti e indietro** e **1 dito, angolo retto** della schermata **Gesti**.

**2 dita, angolo retto** contiene otto gesti ad angolo con due dita, come **Scorri verso l'alto, poi verso destra con 2 dita**. Per impostazione predefinita non eseguono alcun comando, funzionano solo quando **Gestisci in SandFly gli scorrimenti con 2 dita** è attivo e sono nascosti quando è disattivato. Il movimento di andata e ritorno con due dita corrisponde allo sfregamento, perciò non esistono altri gesti di andata e ritorno con due dita.

**Riconosci gli scorrimenti prima del sollevamento** disattiva e nasconde i gesti di andata e ritorno e quelli ad angolo con un dito, oltre ai gesti ad angolo con due dita. Consulta [](#gestures-swipes-before-lift).

#### Scorrimenti in tre direzioni {#gestures-three-part}

Uno scorrimento in tre direzioni consiste nel muovere un dito senza sollevarlo, cambiando direzione a ogni tratto, come **Scorri verso destra, verso l'alto, poi verso destra** oppure **Scorri verso l'alto, verso il basso, poi verso l'alto**. I 36 gesti si trovano nella categoria **Scorrimenti in tre parti** della schermata **Gesti**. Per impostazione predefinita non eseguono alcun comando e, se non ne hanno uno assegnato, non vengono riconosciuti. Ogni tratto deve avere la stessa lunghezza minima di un tratto di un gesto ad angolo. **Riconosci gli scorrimenti prima del sollevamento** li disattiva e li nasconde. Non sono disponibili sugli smartwatch.

#### Scorrimento con mantenimento {#gestures-swipe-and-hold}

Ogni scorrimento con un dito, semplice, di andata e ritorno o ad angolo, ha una variante che termina mantenendo il dito appoggiato, come **Scorri verso destra e tieni premuto** o **Scorri verso sinistra, poi verso l'alto e tieni premuto**. Scorri, quindi tieni fermo il dito: il comando viene eseguito al termine del tempo di mantenimento, prima che tu sollevi il dito. Se lo sollevi prima, viene riconosciuto lo scorrimento normale. Dopo l'esecuzione del comando, con **Esplora dopo i gesti eseguiti prima di sollevare il dito** attivo, puoi muovere lo stesso dito per esplorare lo schermo, ad esempio nell'app che il comando ha aperto. Con **Solleva il dito per attivare** attivo, solleva il dito per attivare l'elemento sottostante. Se il comando ha aperto il menu circolare, il dito si muove nel menu.

Con **Esegui scorrimento e pressione dopo aver sollevato il dito**, il comando viene eseguito quando sollevi il dito dopo il tempo di mantenimento. Prima di sollevarlo, il dito non esplora lo schermo. Muoverlo dopo il tempo di mantenimento non cambia il gesto. L'interruttore si trova nella schermata **Gesti**, in ogni profilo dei gesti, in ogni app di **Gesti nelle app** e in ogni regola di **Gesti sugli elementi**. Inizialmente il suo valore segue quello della schermata **Gesti**. Lo scorrimento con mantenimento usa l'impostazione del profilo, dell'app o della regola che fornisce il comando. Se l'app o la regola segue l'impostazione generale, oppure se il comando viene dalla schermata **Gesti** o da uno script, decide il profilo in uso. In assenza di un valore specifico si applica quello della schermata **Gesti**. L'opzione è disattivata per impostazione predefinita.

**Esplora dopo i gesti eseguiti prima di sollevare il dito** si applica ai gesti che eseguono un comando mentre il dito è ancora appoggiato, come lo scorrimento con mantenimento o il doppio tocco e pressione impostato su **Comando assegnato**. Con l'opzione attiva puoi esplorare lo schermo muovendo il dito dopo l'esecuzione del comando. Uno scorrimento semplice che esegue il comando prima del sollevamento, ad esempio con **Riconosci gli scorrimenti prima del sollevamento**, non consente di esplorare con il resto del tocco. Con l'opzione disattivata, il resto del tocco non ha effetto fino a quando sollevi il dito. Se il comando ha aperto il menu circolare, il dito si muove nel menu in entrambi i casi. L'interruttore si trova nelle stesse schermate di **Esegui scorrimento e pressione dopo aver sollevato il dito** e segue lo stesso ordine di priorità. L'opzione è attiva per impostazione predefinita.

Una pausa più breve del tempo di mantenimento nel punto in cui un gesto ad angolo o di andata e ritorno cambia direzione rimane parte del gesto. Una pausa più lunga viene riconosciuta come scorrimento con mantenimento nella prima direzione, se a tale gesto è assegnato un comando.

Questi 16 gesti si trovano alla fine delle categorie **1 dito**, **1 dito, avanti e indietro** e **1 dito, angolo retto** e per impostazione predefinita non eseguono alcun comando. Uno scorrimento con mantenimento privo di comando non viene riconosciuto, quindi gli scorrimenti continuano a funzionare come prima finché non ne assegni uno. **Tempo di pausa dopo lo scorrimento** stabilisce la durata della pausa; consulta [](#gestures-timing). Non sono disponibili sugli smartwatch.

#### Scorrimenti in due tratti {#gestures-two-stroke}

Uno scorrimento in due tratti consiste in due scorrimenti con un dito, sollevandolo tra l'uno e l'altro, come **Scorri verso destra, solleva, quindi scorri verso l'alto**. Ciascuno dei due scorrimenti può essere semplice, di andata e ritorno o ad angolo, come **Scorri verso l'alto, poi verso sinistra, solleva, quindi scorri verso destra** oppure **Scorri verso l'alto, solleva, quindi scorri verso destra, poi verso il basso**. Si ottengono così 256 gesti, compresi quelli in cui ripeti lo stesso scorrimento. Per impostazione predefinita non eseguono alcun comando. Nella schermata **Gesti**, i 16 composti da scorrimenti in una sola direzione si trovano nella categoria **Scorrimenti in due tratti**; quelli che iniziano con uno scorrimento semplice e terminano con uno di andata e ritorno o ad angolo si trovano in **Scorrimenti in due tratti: fine avanti e indietro o angolo**. Gli altri sono raggruppati in una categoria per ciascuno scorrimento iniziale, come **Due tratti, prima Scorri verso l'alto, poi verso sinistra**.

Funzionano solo se è impostato **Tempo tra gli scorrimenti in due tratti**; consulta [](#gestures-timing). Quando è **Disattivato**, le relative categorie sono nascoste. Il secondo scorrimento deve iniziare entro il tempo stabilito dal momento in cui sollevi il dito al termine del primo. SandFly attende un secondo scorrimento solo se a uno dei gesti in due tratti che iniziano con quello appena eseguito è assegnato un comando, nell'insieme di gesti, nel profilo in uso o nei gesti dell'app; gli altri scorrimenti vengono eseguiti immediatamente. Quando il tempo scade, oppure il contatto successivo è un tocco, un'esplorazione al tocco o un gesto con più dita, il primo scorrimento viene eseguito come gesto normale.

Uno scorrimento in due tratti che inizia con un gesto di andata e ritorno o ad angolo non introduce alcuna attesa negli scorrimenti semplici. Puoi quindi assegnare comandi ai gesti in due tratti senza rallentare quelli semplici. Un gesto di andata e ritorno o ad angolo che fa parte di uno scorrimento in due tratti con un comando assegnato viene riconosciuto anche se non ha un comando proprio. **Riconosci gli scorrimenti prima del sollevamento** disattiva e nasconde gli scorrimenti in due tratti che comprendono gesti di andata e ritorno o ad angolo. Non sono disponibili sugli smartwatch.

### Rotore {#gestures-rotor}

Ruota due dita come se stessi girando una manopola per scegliere un controllo di lettura: in senso orario per il successivo e in senso antiorario per il precedente. Poi scorri verso l'alto o verso il basso per modificarne il valore. I controlli di lettura sono descritti in [](#commands).

Ogni scatto della rotazione passa a un altro controllo di lettura, quindi puoi continuare a ruotare per spostarti ulteriormente. **Gesti** > **Giro del rotore per passo**, nella categoria **2 dita**, permette di impostare l'angolo da 15 a 60 gradi. Il valore predefinito è 30 gradi, un dodicesimo di giro. Scegli un angolo maggiore se spesso oltrepassi il controllo di lettura desiderato. Lo scorrimento con due dita non aziona il rotore.

Puoi assegnare altri comandi a **Ruota in senso orario con 2 dita** e **Ruota in senso antiorario con 2 dita**.

### Sfregamento, avvicinamento e allontanamento delle dita {#gestures-scrub-pinch-spread}

Per eseguire uno sfregamento, muovi rapidamente due dita in una direzione e poi in quella opposta, percorrendo circa un centimetro per ciascun tratto. Per impostazione predefinita, lo sfregamento torna indietro. Muovendo due dita in una sola direzione continui invece a far scorrere il contenuto. Finché è ancora possibile riconoscere uno sfregamento, uno scorrimento orizzontale con due dita può impiegare fino a circa mezzo secondo prima di iniziare.

**Pizzicare con 2 dita**, **Allargare 2 dita** e gli stessi gesti con 3 e 4 dita non eseguono alcun comando per impostazione predefinita. Il gesto viene riconosciuto quando le dita si sono avvicinate o allontanate di circa mezzo centimetro rispetto al loro punto centrale, senza spostarsi insieme o ruotare sensibilmente. Quando a un gesto di avvicinamento o allontanamento con due dita è assegnato un comando, un movimento in cui prevale l'avvicinamento rispetto allo spostamento viene trasmesso all'app con un ritardo. Nelle app che consentono di ingrandire o ridurre con due dita, lo zoom potrebbe quindi non funzionare finché entrambi i gesti non sono impostati su **Non assegnato**.

Lo sfregamento e i gesti di avvicinamento e allontanamento delle dita non sono disponibili sugli smartwatch.

### Gesti sui bordi {#gestures-edges}

I gesti sui bordi iniziano proprio all'estremità dello schermo, ad esempio sulla barra di navigazione tramite gesti o sulla barra di stato. Si trovano nella categoria **Bordi** della schermata **Gesti** e non sono disponibili sugli smartwatch. **Usa i gesti di navigazione di Android** li disattiva e li nasconde; consulta [](#gestures-android-navigation).

#### Scorrere da un bordo verso l'interno {#gestures-edges-slide-in}

Fai scorrere un dito da un bordo verso l'interno:

- **Scorri verso l'alto dal bordo inferiore**: dopo circa 1 cm, SandFly riproduce uno scatto simile a quello del pulsante Home. Solleva il dito in quel punto per andare alla schermata Home. Continua a scorrere per altri 4 cm circa fino al secondo scatto e solleva il dito per eseguire **Scorri lungo verso l'alto dal bordo inferiore**, che apre le app recenti.
- **Scorri verso il basso dall'alto a sinistra** apre le notifiche e **Scorri verso il basso dall'alto a destra** apre le impostazioni rapide, dopo lo stesso primo scatto. **Scorrimento lungo verso il basso dall'alto a sinistra** e **Scorrimento lungo verso il basso dall'alto a destra**, in corrispondenza del secondo scatto, non eseguono alcun comando per impostazione predefinita.
- Verso destra dal bordo sinistro e verso sinistra dal bordo destro. La metà superiore e quella inferiore di ciascun bordo laterale corrispondono a gesti distinti, ognuno con uno scorrimento breve e uno lungo, come **Scorri verso destra dal bordo sinistro, metà superiore**. Per impostazione predefinita non eseguono alcun comando.

Solo gli scorrimenti a cui è assegnato un comando producono uno scatto. Se al primo scatto non corrisponde alcun comando, il movimento rimane uno scorrimento normale fino al secondo scatto; se allo scorrimento lungo non è assegnato alcun comando, il secondo scatto non viene prodotto. Sollevando il dito prima del primo scatto esegui uno scorrimento normale.

Tornando dal secondo al primo scatto viene riprodotto un breve segnale, mentre tornando fino al bordo ne vengono riprodotti due; sollevando il dito sul bordo annulli il gesto. Il contatto con il bordo, il primo scatto e il secondo scatto sono accompagnati da suoni di tonalità progressivamente più alta. Puoi disattivare i suoni e le vibrazioni in **Singoli suoni e vibrazioni**; consulta [](#sound).

Un movimento che inizia lontano dal bordo o impiega più di mezzo secondo circa per raggiungere il primo scatto viene riconosciuto come uno scorrimento normale o come esplorazione al tocco. Un dito mantenuto fermo sul bordo per 0,2 secondi avvia l'esplorazione al tocco.

Negli angoli, la direzione del movimento determina il gesto. Se il movimento corrisponde a due gesti, ha la precedenza quello del bordo superiore o inferiore; un movimento verso l'interno ha la precedenza su uno lungo il bordo.

#### Scorrere lungo un bordo {#gestures-edges-slide-along}

Puoi anche far scorrere un dito lungo un bordo: verso l'alto o il basso lungo il bordo sinistro o destro, oppure verso sinistra o destra lungo quello superiore o inferiore, come **Scorri verso l'alto lungo il bordo sinistro**. Parti proprio dal bordo e mantieni il dito vicino ad esso. Il comando viene eseguito quando sollevi il dito dopo aver percorso la distanza prevista per il primo scatto. Per impostazione predefinita questi gesti non eseguono alcun comando e non producono i suoni o le vibrazioni dei bordi.

#### Far scorrere il contenuto lungo un bordo {#gestures-edges-scroll}

Per far scorrere il contenuto delle app con un dito lungo un bordo, attiva **Scorri con un dito lungo il bordo sinistro**, **Scorri con un dito lungo il bordo destro**, **Scorri con un dito lungo il bordo superiore** o **Scorri con un dito lungo il bordo inferiore** nella categoria **Bordi**. Tutte queste impostazioni sono disattivate per impostazione predefinita. Il movimento lungo quel bordo sposta quindi il contenuto dell'app insieme al dito, come uno scorrimento con due dita: verso l'alto e il basso lungo i bordi laterali, verso sinistra e destra lungo quelli superiore e inferiore.

Quando un bordo è utilizzato per far scorrere il contenuto, i gesti lungo quel bordo non vengono utilizzati. I movimenti dal bordo verso l'interno rimangono gesti, così come quelli verso l'alto e il basso a partire dagli angoli.

#### Menu sui bordi {#gestures-edge-menus}

Ciascuno dei quattro bordi, sinistro, destro, superiore e inferiore, può diventare un menu di comandi. Per configurarlo:

1. Vai in **Gesti** > **Bordi** > **Menu del bordo sinistro**, **Menu del bordo destro**, **Menu del bordo superiore** o **Menu del bordo inferiore**.
2. Attiva **Usa il bordo sinistro come menu**, oppure l'interruttore corrispondente al bordo scelto.
3. Scegli **Aggiungi comando**, quindi seleziona un comando dalla stessa lista utilizzata per i gesti. I comandi già presenti nel menu non vengono mostrati. La lista rimane aperta, così puoi scegliere altri comandi; torna indietro quando hai terminato. Ogni menu può contenere fino a 20 comandi.

Per ciascun comando sono disponibili **Cambia comando**, **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine**, **Sposta prima di…** e **Rimuovi**. **Sposta prima di…** mostra gli altri elementi del menu e colloca il comando immediatamente prima di quello scelto. Dopo lo spostamento, SandFly annuncia la nuova posizione, ad esempio «Posizione 1 di 15».

Per utilizzare il menu, parti proprio dal bordo e fai scorrere il dito lungo di esso: verso l'alto o il basso sui bordi laterali, verso sinistra o destra su quelli superiore e inferiore. I comandi si dividono in parti uguali l'intera lunghezza del bordo, a partire dall'alto o da sinistra, così ciascun comando si trova sempre nella stessa posizione. Quando il dito raggiunge un comando, SandFly ne pronuncia il nome accompagnandolo con un breve suono; sollevando il dito lo esegui. I comandi che cambiano un profilo o aprono un'app iniziano con il nome, ad esempio «Spagnolo, profilo vocale» o «Gmail», mentre nei comandi che mostrano le liste del contenuto web viene omesso «Mostra», ad esempio «Elenco link». Allontanando il dito dal bordo di oltre tre volte la larghezza della zona del bordo, e comunque di almeno 1,5 cm, SandFly dice «Annulla»: se sollevi il dito non viene eseguito nulla; tornando verso il bordo ritrovi i comandi.

I menu dei bordi sinistro e destro iniziano lontano dagli angoli, che appartengono ai bordi superiore e inferiore. I menu di questi ultimi possono iniziare in qualsiasi punto del bordo, angoli compresi.

Quando un bordo è utilizzato come menu, i gesti lungo di esso e lo scorrimento del contenuto lungo quel bordo non sono disponibili. I movimenti dal bordo verso l'interno rimangono gesti, a meno che il menu non sia configurato per aprirsi verso l'interno, come descritto di seguito. Un movimento che inizia sulla tastiera non apre il menu, quindi i tasti situati sul bordo funzionano normalmente, anche in presenza di un menu sul bordo inferiore.

Per far scorrere il dito dal bordo verso l'interno, attiva **Scorri dal bordo verso l'interno** nella stessa schermata; puoi modificare questa impostazione mentre il bordo è utilizzato come menu. Ogni bordo ha un proprio interruttore, disattivato per impostazione predefinita. Parti proprio dal bordo e sposta il dito verso il centro. Il menu inizia alla distanza prevista per il primo scatto; i comandi si dividono in parti uguali lo spazio rimanente in larghezza, oppure in altezza per i bordi superiore e inferiore, dal punto del primo scatto fino al bordo opposto. Ogni comando si trova quindi sempre nella stessa posizione. Tornando verso il bordo ripercorri i comandi in ordine inverso. Se ti sposti trasversalmente rispetto alla direzione del movimento di oltre tre volte la larghezza della zona del bordo, e comunque di almeno 1,5 cm, SandFly dice «Annulla»; sollevando il dito non esegui nulla, mentre tornando sul percorso ritrovi i comandi. Il menu sostituisce così i gesti dal bordo verso l'interno, anche dagli angoli, e i gesti e gli script che li utilizzano, come Home e App recenti dal bordo inferiore o il pannello delle notifiche dal bordo superiore. Negli angoli, un gesto dal bordo laterale verso l'interno ha la precedenza su un menu lungo il bordo superiore o inferiore. I gesti lungo il bordo e lo scorrimento del contenuto lungo di esso tornano disponibili. Se quest'ultimo è attivo, un movimento verso l'interno che inizialmente devia lungo il bordo fa invece scorrere il contenuto.

#### Dividere in due metà il menu di un bordo laterale {#gestures-edge-menu-halves}

I menu dei bordi sinistro e destro possono essere divisi in una metà superiore e una inferiore, ciascuna con i propri comandi:

1. Vai in **Gesti** > **Bordi** > **Menu del bordo sinistro** o **Menu del bordo destro**.
2. Attiva **Dividi in metà superiore e inferiore**. Puoi modificare questa impostazione mentre il bordo è utilizzato come menu.

La schermata mostra quindi **Metà superiore** e **Metà inferiore**, ciascuna con i propri comandi e sottomenu, **Aggiungi comando** e **Aggiungi sottomenu**. I comandi già presenti nel menu vengono collocati nella metà superiore. Ogni metà può contenere fino a 20 elementi. Disattivando l'interruttore, la metà inferiore viene conservata, ma viene utilizzata soltanto quella superiore.

Con **Scorri dal bordo verso l'interno** attivo, un movimento dalla metà superiore del bordo percorre i comandi della metà superiore, mentre uno dalla metà inferiore percorre quelli della metà inferiore. Un movimento da una metà priva di comandi viene interpretato come un gesto sul bordo, ad esempio **Scorri verso destra dal bordo sinistro, metà inferiore**. Con **Scorri dal bordo verso l'interno** disattivato, i comandi di ciascuna metà si dividono in parti uguali la rispettiva metà del bordo; facendo scorrere il dito lungo il bordo passi da una metà all'altra.

**Aggiungi al menu dei bordi**, nella schermata di un comando, elenca separatamente le due metà, ad esempio **Menu del bordo sinistro** > **Metà superiore**. Un sottomenu aperto da una delle due metà, oppure dal bordo opposto, utilizza tutto il bordo fino al ritorno al menu originario.

#### Sottomenu sui bordi {#gestures-edge-submenus}

Un menu sul bordo può contenere sottomenu, che a loro volta possono contenere comandi e altri sottomenu. Scegli **Aggiungi sottomenu** nella schermata del menu e digita un nome. Un sottomenu può contenere fino a 20 elementi e occupa uno dei 20 posti disponibili nel menu che lo contiene. Per ogni sottomenu sono disponibili **Apri**, le stesse azioni di spostamento previste per i comandi, **Rinomina** ed **Elimina**. Nella schermata del sottomenu trovi **Apri sull'altro bordo**, disattivato per impostazione predefinita, **Aggiungi comando**, **Aggiungi sottomenu**, **Rinomina** ed **Elimina**.

SandFly pronuncia il nome del sottomenu seguito da «menu», ad esempio «Multimedia, menu». Sollevando il dito lo apri:

- Con **Apri sull'altro bordo** disattivato, gli elementi del sottomenu sostituiscono quelli presenti sullo stesso bordo.
- Con **Apri sull'altro bordo** attivo, gli elementi del sottomenu vengono collocati sul bordo opposto: a destra per quello sinistro, in basso per quello superiore, e viceversa. Quel bordo li mostra anche se normalmente non è utilizzato come menu. Il bordo da cui hai scelto il sottomenu conserva i propri elementi.

SandFly annuncia quindi il sottomenu e il relativo bordo, ad esempio «Multimedia, menu, bordo destro». Gli elementi si dividono il bordo come i comandi del menu principale e si percorrono lungo il bordo o verso l'interno, secondo la configurazione del menu da cui è stato aperto il sottomenu. Sollevando il dito su un comando lo esegui ed entrambi i bordi tornano ai rispettivi menu. Sollevando il dito dove SandFly dice «Annulla», quel bordo torna al menu precedente e ne viene pronunciato il nome. Qualsiasi altro tocco, come uno scorrimento o l'esplorazione al tocco, chiude tutti i sottomenu aperti. Un sottomenu privo di comandi non viene mostrato nel menu.

#### Impostazioni dei bordi {#gestures-edge-settings}

Nella categoria **Bordi** della schermata **Gesti**:

- **Larghezza del bordo**: la distanza massima dal bordo a cui può iniziare un tocco, da 0,2 a 2 cm. Il valore predefinito è 0,5 cm.
- **Distanza fino al primo clic**: la distanza da percorrere dal bordo verso l'interno, o lungo di esso, per raggiungere il primo scatto, da 0,5 a 2 cm. Il valore predefinito è 1 cm.
- **Distanza dal primo al secondo clic**: la distanza da percorrere ulteriormente per raggiungere il secondo scatto, da 1 a 5 cm. Il valore predefinito è 4 cm.
- **Leggi il comando a ogni clic**: a ogni scatto di un movimento dal bordo verso l'interno, SandFly pronuncia il comando che verrebbe eseguito sollevando il dito, ad esempio «Home». Disattivato per impostazione predefinita.

### Gesti negli angoli {#gestures-corners}

Ogni angolo dispone di cinque gesti con un dito, nella categoria **Angoli**: tocco, doppio tocco, triplo tocco, doppio tocco prolungato e triplo tocco prolungato, ad esempio **Tocca due volte l'angolo in alto a sinistra**. Per impostazione predefinita non eseguono alcun comando. **Usa i gesti di navigazione di Android** li disattiva e li nasconde; vedi [](#gestures-android-navigation).

Un angolo a cui non è assegnato alcun comando funziona normalmente. In un angolo con un comando assegnato, i tocchi non utilizzati da SandFly rimangono tocchi normali: un doppio tocco continua ad attivare l'elemento. Il doppio tocco attende un terzo tocco soltanto se all'angolo è assegnato un comando per il triplo tocco. Un tocco che si sposta, a cui si aggiunge un dito o che rimane fermo senza un gesto prolungato associato viene interpretato normalmente, quindi gli scorrimenti e i gesti sui bordi che partono dall'angolo continuano a funzionare. I gesti negli angoli non iniziano sulla tastiera.

- **Dimensione degli angoli**: la dimensione del quadrato in ciascun angolo, da 0,5 a 2 cm. Il valore predefinito è **Come la larghezza dei bordi**, con un minimo di 0,5 cm.
- **Tempo massimo del tocco negli angoli**: il tempo per cui un tocco può rimanere premuto prima di essere considerato prolungato, da 0,15 a 0,5 secondi. Il valore predefinito è **Predefinito di sistema**. Un tocco a cui è associato un comando prolungato viene riconosciuto come tale dopo il **Tempo di tocco e pressione**, se questo è inferiore.

Non disponibili sugli orologi.

### Tocco seguito da scorrimento {#gestures-tap-then-swipe}

La categoria **Tocco, poi scorrimento** comprende gesti in cui si tocca una, due o tre volte con due, tre o quattro dita e poi si scorre con lo stesso numero di dita, ad esempio **Doppio tocco, poi scorrimento verso l'alto con 2 dita**, nelle sottocategorie **2 dita**, **3 dita** e **4 dita**. La sottocategoria **Tocco con 2 dita, scorrimento con 1 dito** comprende gesti in cui si tocca con due dita e poi si scorre con un dito, ad esempio **Tocco con 2 dita, poi scorrimento verso l'alto con 1 dito**. Per impostazione predefinita non eseguono alcun comando.

Lo scorrimento deve essere il tocco successivo all'ultimo tocco e deve iniziare entro 0,25 secondi da quest'ultimo. Quando a uno di questi gesti è assegnato un comando, i tocchi iniziali rimangono in attesa dello scorrimento. Non disponibili sugli orologi.

### Gesti con un dito mantenuto premuto {#gestures-hold}

Questi gesti consistono nel tenere un dito appoggiato mentre con altre dita si tocca o si scorre, ad esempio **Tieni premuto, poi scorri verso destra con 1 dito**. Il primo dito rimane appoggiato, quindi puoi ripetere il gesto: tieni fermo un dito, scorri verso destra con un altro e scorri nuovamente verso destra. La categoria **Tieni premuto, poi gesto** comprende le sottocategorie **1 dito**, **2 dita**, **3 dita**, **Bordi** e **Angoli**:

- Con 1, 2 o 3 dita: tocco, doppio tocco e triplo tocco, scorrimenti verso l'alto, il basso, sinistra e destra, scorrimenti di andata e ritorno e ad angolo, ad esempio **Tieni premuto, poi scorri verso l'alto e poi verso sinistra con 2 dita**.
- Con 2 dita: **Tieni premuto, poi ruota in senso orario con 2 dita** e **Tieni premuto, poi ruota in senso antiorario con 2 dita**. Le due dita ruotano l'una attorno all'altra, come per il rotore. Il primo passo avviene dopo una rotazione di 20 gradi, quelli successivi secondo l'impostazione **Giro del rotore per passo**, senza sollevare le dita.
- Bordi: uno scorrimento da ciascun bordo verso l'interno e uno lungo ciascun bordo, ad esempio **Tieni premuto, poi scorri verso l'alto dal bordo inferiore** e **Tieni premuto, poi scorri verso il basso lungo il bordo destro**. Lo scorrimento inizia all'interno della zona del bordo; vedi [](#gestures-edge-settings).
- Angoli: tocco, doppio tocco e triplo tocco in ciascun angolo, ad esempio **Tieni premuto, poi tocca l'angolo in alto a sinistra**. La dimensione degli angoli è quella prevista per i gesti negli angoli.

Per impostazione predefinita non eseguono alcun comando. SandFly li riconosce soltanto quando almeno uno di essi ha un comando assegnato e il primo dito rimane appoggiato fuori dalla tastiera, senza scorrere, per il **Tempo tra i tocchi con un dito** più 0,05 secondi prima che l'altro dito tocchi lo schermo. Con le impostazioni predefinite, il primo dito deve rimanere appoggiato per 0,3 secondi. Il gesto viene eseguito quando sollevi le dita che lo compiono. Mentre le altre dita sono appoggiate, e dopo l'esecuzione del gesto finché il primo dito non si sposta di circa 1 cm, quest'ultimo non sposta il focus di accessibilità e sollevandolo non si attiva nulla.

Ciascuno di questi gesti può avere anche un comando specifico per la metà o il quarto della superficie in cui viene mantenuto il primo dito, nelle categorie **Tieni premuto nella metà superiore, poi gesto**, **Tieni premuto nella metà inferiore, poi gesto**, **Tieni premuto nella metà sinistra, poi gesto**, **Tieni premuto nella metà destra, poi gesto**, **Tieni premuto nel quarto in alto a sinistra, poi gesto**, **Tieni premuto nel quarto in alto a destra, poi gesto**, **Tieni premuto nel quarto in basso a sinistra, poi gesto** e **Tieni premuto nel quarto in basso a destra, poi gesto**, ad esempio **Tieni premuto nella metà superiore, poi scorri verso destra con 1 dito**. Conta la posizione del primo dito nel momento in cui si appoggiano le altre dita. Ha la precedenza il comando del quarto corrispondente; in sua assenza, quello della metà superiore o inferiore, poi quello della metà sinistra o destra e infine quello di **Tieni premuto, poi gesto**.

Un tocco con un dito è un tocco diviso, che attiva l'elemento sotto il dito mantenuto premuto, a meno che a **Tieni premuto, poi tocca con 1 dito** non sia assegnato un comando. Non disponibili sugli orologi.

Per esercitarti con questi gesti, utilizza i gruppi **Tieni premuto, poi gesto** e **Tieni premuto in una metà o in un quarto, poi gesto** dello strumento di allenamento dei gesti, oppure **Prova il gesto** nella lista dei comandi di uno di questi gesti. Vedi [](#gestures-trainer).

### Tocchi sul retro {#gestures-back-tap}

Tocca il retro del telefono due, tre o quattro volte con un dito per eseguire **Doppio tocco sul retro**, **Triplo tocco sul retro** o **Quadruplo tocco sul retro**, nella categoria **Tocco sul retro** della schermata **Gesti**. Per impostazione predefinita non eseguono alcun comando. SandFly rileva i tocchi mediante l'accelerometro, soltanto quando lo schermo è acceso, SandFly non è in pausa e a un gesto sul retro è assegnato un comando oppure uno script in esecuzione lo utilizza. I tocchi effettuati mentre tocchi lo schermo non vengono conteggiati.

**Sensibilità del tocco sul retro** determina la forza necessaria per il tocco: **Bassa** richiede tocchi più decisi, **Veloce** quelli più leggeri. Il valore predefinito è **Medio**. Aumentala se alcuni tocchi non vengono rilevati e diminuiscila se i comandi vengono eseguiti quando appoggi il telefono o lo trasporti. È un'unica impostazione per tutti i tocchi sul retro, compresi quelli assegnati nelle app. Compare anche nella categoria **Tocco sul retro** di ogni profilo dei gesti e nella schermata delle regole di **Gesti sugli elementi** che contengono un tocco sul retro.

I tocchi rimangono in attesa di un tocco successivo soltanto quando a un gesto con più tocchi è assegnato un comando o uno script in esecuzione lo utilizza: il doppio tocco viene eseguito prima quando **Triplo tocco sul retro** e **Quadruplo tocco sul retro** non hanno un comando assegnato. I tocchi sul retro non sono disponibili sugli orologi o sui televisori. Funzionano anche quando il tocco è bloccato; vedi [](#touch).

### Scuotimento {#gestures-shake}

Scuoti rapidamente il telefono avanti e indietro per eseguire **Scuotimento**, nella categoria **Scuotimento** della schermata **Gesti**. Per impostazione predefinita non esegue alcun comando. Sono necessari almeno due movimenti in ciascuna direzione entro circa due terzi di secondo. Se continui a scuotere il telefono, **Scuotimento** viene eseguito una sola volta; il gesto successivo viene riconosciuto dopo che il telefono è rimasto fermo per un momento. SandFly rileva gli scuotimenti mediante l'accelerometro, soltanto quando lo schermo è acceso, SandFly non è in pausa e a **Scuotimento** è assegnato un comando oppure uno script in esecuzione lo utilizza.

**Sensibilità dello scuotimento** determina la forza necessaria per scuotere il telefono: **Bassa** richiede movimenti più decisi, **Veloce** quelli più leggeri. Il valore predefinito è **Medio**. È un'unica impostazione per tutti gli scuotimenti, compresi quelli assegnati nelle app. Compare anche nella categoria **Scuotimento** di ogni profilo dei gesti e nella schermata delle regole di **Gesti sugli elementi** che contengono il gesto **Scuotimento**.

Lo scuotimento non è disponibile sugli orologi o sui televisori e funziona anche quando il tocco è bloccato.

### Gesti sul sensore di impronte digitali {#gestures-fingerprint}

Sui telefoni il cui sensore di impronte digitali rileva gli scorrimenti, la categoria **Gesti con sensore di impronte** comprende **Scorrimento verso l'alto sul sensore**, **Scorrimento verso il basso sul sensore**, **Scorrimento verso sinistra sul sensore** e **Scorrimento verso destra sul sensore**. Sugli altri telefoni la categoria è nascosta. I profili dei gesti non modificano questi gesti.

### La schermata Gesti {#gestures-screen}

In **Gesti**, nelle impostazioni di SandFly, trovi nell'ordine:

- **Cerca**: un campo che rimane in alto mentre scorri l'elenco. Durante la digitazione, al posto dell'elenco vengono mostrati i gesti che contengono tutte le parole digitate nel nome o nel comando associato. SandFly annuncia quanti ne ha trovati. Selezionando un gesto si apre il relativo elenco di comandi. Svuota il campo per tornare all'elenco iniziale. Vedi [](#getting-started-search).
- **Esegui gesto**: apre l'elenco dei comandi del gesto che esegui. Vedi [](#gestures-perform).
- **Esercitati con i gesti**: apre una pagina in cui SandFly ti dice cosa fa ogni gesto che esegui. Vedi [](#gestures-practice).
- **Allenatore di gesti**: vedi [](#gestures-trainer).
- **Ripristina le impostazioni dei gesti**: vedi [](#gestures-reset).
- **Esporta in file** e **Importa da file**: vedi [](#gestures-files).
- **Schema dei gesti** e **Gestisci in SandFly gli scorrimenti con 2 dita**: vedi [](#gestures-layout) e [](#gestures-two-finger-swipes).
- Le impostazioni temporali: vedi [](#gestures-timing).
- **Riconosci gli scorrimenti prima del sollevamento**: vedi [](#gestures-swipes-before-lift).
- **Usa i gesti di navigazione di Android**: vedi [](#gestures-android-navigation).
- **Inverti i gesti nelle lingue da destra a sinistra**: vedi [](#gestures-mirror-rtl).
- **Gesti nelle app**, **Gesti sugli elementi**, **Profili dei gesti**, **Ordine dei gesti**, **Attività rapide** e **Scorciatoie delle app**: vedi [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) e [](#gestures-app-shortcuts).
- Le categorie dei gesti: **1 dito**, **1 dito, avanti e indietro**, **1 dito, angolo retto**, **Bordi**, **Angoli**, **2 dita**, **2 dita, angolo retto**, **3 dita**, **4 dita**, **Tocco, poi scorrimento** (con **2 dita**, **3 dita**, **4 dita** e **Tocco con 2 dita, scorrimento con 1 dito** al suo interno), **Tieni premuto, poi gesto** e una categoria **Tieni premuto in …, poi esegui un gesto** per ogni metà e quarto dello schermo (ciascuna con **1 dito**, **2 dita**, **3 dita**, **Bordi** e **Angoli** al suo interno), **Gesti con sensore di impronte**, **Tocco sul retro**, **Scuotimento**, **Scorrimenti in tre parti**, **Scorrimenti in due tratti**, **Scorrimenti in due tratti: fine avanti e indietro o angolo** e una categoria **Due tratti, prima** per ogni scorrimento avanti e indietro o ad angolo.

Ogni volta che apri la schermata, le categorie sono compresse. Attiva una categoria per espanderla. Ogni gesto mostra il comando associato. Quando torni dall'elenco dei comandi di un gesto, anche se lo hai aperto con **Esegui gesto**, la relativa categoria rimane espansa e il focus si trova sul gesto. Quando torni ai risultati di **Cerca**, il focus si trova sul gesto che avevi scelto.

Sugli smartwatch è presente anche **Riserva i gesti per Vibration Watch**; vedi [](#devices).

#### Scegliere un gesto eseguendolo {#gestures-perform}

**Esegui gesto** permette di scegliere un gesto eseguendolo, anziché cercarlo in un elenco. Si trova all'inizio di:

- **Scegli un gesto** e **Scegli gesto per Attività rapide** nella schermata di un comando in **Comandi**. SandFly chiede quindi di assegnare il gesto o di sostituire il comando già associato. Vedi [](#commands-assign).
- **Scegli un gesto** nella schermata di una regola in **Gesti sugli elementi**. Si apre quindi l'elenco delle categorie di comandi, con il nome del gesto come titolo. Vedi [](#gestures-on-items).
- La schermata **Gesti**, quella di un profilo dei gesti, quella di un'app in **Gesti nelle app** e **Gesti** > **Attività rapide**. Si apre quindi l'elenco dei comandi del gesto.
- **Gesto** in **Predefiniti quando condiviso**, nella schermata di un comando di uno script creato con l'editor. SandFly chiede quindi di impostarlo come gesto predefinito. Vedi [](#scripts-builder-commands).

Dopo aver scelto **Esegui gesto**, si apre l'omonima finestra di dialogo. Esegui il gesto: il comando associato non viene eseguito.

Neanche un gesto assente dall'elenco esegue il proprio comando. SandFly dice «Impossibile assegnare» e il nome del gesto, quindi attende il successivo. Il doppio tocco attiva normalmente gli elementi, così puoi attivare **Annulla**. La finestra si chiude dopo 10 secondi senza gesti e SandFly dice «Nessun gesto in 10 secondi». Si chiude anche con **Annulla**, il pulsante Indietro, l'apertura di un'altra finestra in primo piano o lo spegnimento dello schermo.

Finché la finestra è aperta, SandFly riconosce tutti i gesti dell'elenco, anche quelli senza comando, come i gesti sui bordi, i pizzichi, gli scorrimenti con mantenimento, i tocchi sul retro e lo scuotimento. **Tocco con 4 dita nella metà superiore**, **Tocco con 4 dita nella metà inferiore** e **Doppio tocco con 2 dita, in alto e in basso** vengono riconosciuti solo se hanno un comando; altrimenti sono un normale tocco con quattro dita e un doppio tocco con due dita. Gli scorrimenti con due dita, quando servono a scorrere nell'app, non possono essere eseguiti qui: sceglili nell'elenco. I gesti sul sensore di impronte digitali vengono riconosciuti solo se almeno uno ha un comando. Su un bordo configurato come menu, si apre il menu e non viene scelto alcun gesto.

**Esegui gesto** è disponibile solo quando SandFly è attivo.

#### Schema dei gesti {#gestures-layout}

**Schema dei gesti** permette di scegliere la configurazione di partenza della schermata **Gesti**:

- **Gesti SandFly**: i gesti predefiniti di SandFly.
- **Gesti VoiceOver**: i gesti di VoiceOver su iPhone, come il tocco con due dita per mettere in pausa la sintesi vocale, il doppio tocco con due dita per **Detta, riproduci o metti in pausa contenuti multimediali**, gli scorrimenti con tre dita per scorrere e il tocco con tre dita per **Pronuncia la posizione**. I gesti che VoiceOver non prevede sono **Non assegnato** e puoi assegnarli.
- **Gesti BlackBerry**: gesti simili a quelli dello screen reader di BlackBerry 10 (BlackBerry 10 OS 10.3). Non tutti i gesti sono identici. Scorri a destra e a sinistra per spostarti secondo l'impostazione di navigazione; scorri in alto e in basso per scegliere l'impostazione di navigazione successiva e precedente, ad esempio caratteri, parole o righe. Scorri in basso e poi a sinistra per mettere in pausa la sintesi vocale, in basso e poi a destra per avviare le Attività rapide, in basso e poi in alto per ascoltare ora e data, in alto e poi in basso per ascoltare lo stato. Un tocco con due dita legge il titolo della schermata, un doppio tocco con due dita esegue **Detta, riproduci o metti in pausa contenuti multimediali**, che risponde e termina le chiamate, e un doppio tocco con due dita mantenendo il contatto termina una chiamata. Gli scorrimenti in alto e in basso con due dita fanno scorrere indietro e avanti; lo scorrimento in basso e poi a sinistra con due dita attiva o disattiva la sintesi vocale. Lo scorrimento in basso con tre dita legge dall'alto, mentre gli scorrimenti a destra e a sinistra con tre dita fanno scorrere a sinistra e a destra. **Scorri verso il basso dall'alto a sinistra** e **Scorri verso il basso dall'alto a destra** aprono le impostazioni rapide, mentre gli scorrimenti lunghi aprono le notifiche. I gesti che lo screen reader di BlackBerry 10 non prevede sono **Non assegnato** e puoi assegnarli. Vedi [](#gestures-quick-tasks). Se non hai mai usato BlackBerry 10, probabilmente questi gesti ti saranno poco familiari: scegliendoli si apre la finestra **Usare i gesti BlackBerry?**; seleziona **Usa** per confermare. Non sono presenti nella finestra **Scegli i gesti**.

Al primo avvio, SandFly apre la finestra **Scegli i gesti**, in cui puoi scegliere **Gesti SandFly** o **Gesti VoiceOver**. Ogni schema conserva le proprie modifiche, quindi tornando a quello precedente ritrovi i gesti come li avevi impostati. La scelta di uno schema attiva **Gestisci in SandFly gli scorrimenti con 2 dita** per **Gesti VoiceOver** e **Gesti BlackBerry**, e lo disattiva per **Gesti SandFly**. Con **Gesti VoiceOver** e **Gesti BlackBerry**, il comando **Home** nella schermata di blocco invia uno scorrimento verso l'alto, che sblocca il telefono o mostra la richiesta del PIN, della sequenza o della password. I gesti nelle app e i profili dei gesti si applicano a tutti gli schemi.

#### Attività rapide {#gestures-quick-tasks}

**Attività rapide** è una modalità simile a Quick Tasks dello screen reader di BlackBerry 10. SandFly dice «Attività rapide» e per 3 secondi i gesti di **Gesti** > **Attività rapide** eseguono i comandi impostati in quella sezione. Per impostazione predefinita, i gesti eseguono questi comandi:

| Gesto | Comando |
| --- | --- |
| Scorri in alto, scorri in basso | Alza il volume, Abbassa il volume |
| Scorri a destra, scorri a sinistra | Aumenta la velocità del parlato, Diminuisci la velocità del parlato |
| Scorri in alto con due dita | Ripeti l'ultima frase pronunciata |
| Scorri in basso con due dita | Fai lo spelling dell'ultima frase pronunciata |
| Tocca con due dita | Nascondi o mostra schermo |

Ognuno di questi gesti concede altri 3 secondi. Qualsiasi altro gesto termina le Attività rapide ed esegue il proprio comando. Allo scadere del tempo, SandFly riproduce il suono **Attività rapide terminate** e il telefono vibra. Nello schema BlackBerry, le Attività rapide si avviano scorrendo in basso e poi a destra. Negli altri schemi, assegna il comando nella schermata **Gesti**; si trova in **SandFly** nella schermata **Comandi**.

**Gesti** > **Attività rapide** elenca i gesti nelle categorie della schermata **Gesti**, ad eccezione dei tocchi sul retro, dello scuotimento e dei gesti sul sensore di impronte digitali. Gli scorrimenti con due dita e i gesti della categoria **2 dita, angolo retto** sono elencati anche quando **Gestisci in SandFly gli scorrimenti con 2 dita** è disattivato. Attiva un gesto per scegliere il relativo comando nelle Attività rapide oppure usa **Esegui gesto** all'inizio della schermata; vedi [](#gestures-perform). **Non incluso in Attività rapide**, all'inizio dell'elenco, esclude il gesto dalle Attività rapide. **Non assegnato** fa sì che il gesto non esegua nulla mentre le Attività rapide sono attive. **Reimposta Attività rapide** ripristina i gesti predefiniti. Per scegliere i gesti delle Attività rapide associati a un singolo comando, usa il gruppo **Attività rapide** del comando nella schermata **Comandi**; vedi [](#commands-assign). Quando sono attive le Attività rapide che comprendono uno scorrimento con due dita o un gesto ad angolo con due dita, SandFly intercetta gli scorrimenti con due dita anche se **Gestisci in SandFly gli scorrimenti con 2 dita** è disattivato; uno scorrimento con due dita non incluso nelle Attività rapide le termina, come gli altri gesti. Vedi [](#gestures-two-finger-swipes).

#### Gestisci in SandFly gli scorrimenti con 2 dita {#gestures-two-finger-swipes}

Quando **Gestisci in SandFly gli scorrimenti con 2 dita** è disattivato, gli scorrimenti con due dita vengono trasmessi all'app, che li usa per scorrere. I quattro scorrimenti con due dita nella schermata **Gesti** riportano «non personalizzabile», tranne quando sono attive le Attività rapide che comprendono uno scorrimento con due dita; vedi [](#gestures-quick-tasks). Quando l'impostazione è attiva, gli scorrimenti con due dita eseguono i comandi assegnati e sono disponibili i gesti della categoria **2 dita, angolo retto**. Nelle pagine della schermata Home, **Scorri verso sinistra** e **Scorri verso destra** inviano all'app Home uno scorrimento rapido con un dito, che sposta la pagina più velocemente. Questa impostazione richiede Android 11 o successivo.

Anche ogni profilo dei gesti, ogni app in **Gesti nelle app** e ogni regola di **Gesti sugli elementi** ha **Gestisci in SandFly gli scorrimenti con 2 dita**, che inizialmente è impostato come nella schermata **Gesti**. SandFly sceglie all'inizio di ogni tocco: tra il profilo dei gesti in uso, una regola la cui condizione è soddisfatta dall'elemento selezionato e l'app mostrata, nell'ordine di **Ordine dei gesti**, decide il primo il cui interruttore è impostato in modo opposto rispetto alla schermata **Gesti**; vedi [](#gestures-order). La schermata di un profilo, di un'app o di una regola elenca gli scorrimenti con due dita e i gesti della categoria **2 dita, angolo retto** quando il suo interruttore è attivo. Questi interruttori richiedono il riconoscimento dei gesti da parte di SandFly; vedi [](#gestures-recognition). Con il riconoscimento dei gesti di Android, l'interruttore della schermata **Gesti** vale ovunque.

Nella schermata di blocco e nella Home, i comandi di scorrimento inviano gesti di scorrimento, indipendentemente dal gesto che li esegue. Il gesto associato a **Scorri verso l'alto** invia uno scorrimento verso l'alto, che sblocca il telefono, mostra la richiesta del PIN, della sequenza o della password, oppure apre l'elenco delle app. Nella Home, il gesto associato a **Scorri verso il basso** invia uno scorrimento verso il basso, che apre il pannello delle notifiche se l'app Home lo prevede. **Scorri verso sinistra** e **Scorri verso destra** inviano uno scorrimento orizzontale quando non rimangono pagine verso cui scorrere, come per la pagina a sinistra della prima pagina in One UI Home. **Scorri in avanti** e **Scorri indietro**, associati a uno scorrimento in una sola direzione, si comportano come il comando di scorrimento corrispondente a quella direzione, ad esempio **Scorri verso l'alto** per lo scorrimento in alto con tre dita dello schema VoiceOver. Gli elenchi nell'app Home, come quello delle app, dei widget e delle impostazioni, scorrono come nelle altre app; lo stesso vale per un elenco nella schermata di blocco, come quello delle notifiche, fino a raggiungerne la fine.

#### Impostazioni temporali {#gestures-timing}

- **Tempo tra i tocchi con un dito**: quanto tempo SandFly attende un ulteriore tocco prima di stabilire che un gesto di tocco con un dito è terminato, da 0,1 a 2 secondi. Il valore predefinito è 0,25 secondi. Un tempo più breve rende più rapidi i doppi tocchi con un dito, ma un doppio tocco lento può essere interpretato come due tocchi separati. Con un tempo più lungo, due tocchi su un elemento entro quel tempo lo attivano; anche i tocchi negli angoli e i tocchi singoli con più dita attendono più a lungo. Con un tempo superiore a 0,3 secondi, un singolo tocco sposta il focus sull'elemento sotto il dito 0,25 secondi dopo averlo sollevato; un secondo tocco entro il tempo impostato attiva comunque quell'elemento. I tocchi con due o più dita consentono sempre almeno 0,25 secondi tra un tocco e l'altro.
- **Tocco più lungo con un dito**: per quanto tempo il dito può rimanere a contatto durante i tocchi di un doppio tocco, triplo tocco o doppio tocco con mantenimento con un dito: **Predefinito di sistema**, 0,15, 0,2 o 0,25 secondi. Il valore predefinito, **Predefinito di sistema**, usa il limite di durata del tocco di Android, 0,1 secondi sulla maggior parte dei telefoni, per ciascun tocco prima dell'ultimo. L'ultimo tocco può durare fino al **Tempo di tocco e pressione**. Un contatto più lungo del limite applicabile non viene considerato un tocco, quindi un doppio tocco che lo comprende non produce alcun effetto. Scegli un tempo più lungo se l'allenamento gesti indica che mantieni il dito a contatto troppo a lungo. Con un tempo più lungo, un dito mantenuto fermo avvia l'esplorazione al tocco solo dopo quel tempo, tranne sulla tastiera.
- **Tempo di pausa dopo lo scorrimento**: quanto tempo il dito rimane fermo dopo uno scorrimento per eseguire un gesto di scorrimento con mantenimento, da 0,1 a 0,5 secondi. Il valore predefinito è 0,25 secondi. Vedi [](#gestures-swipe-and-hold).
- **Esegui scorrimento e pressione dopo aver sollevato il dito**: i gesti di scorrimento con mantenimento vengono eseguiti quando sollevi il dito, dopo che è trascorso il tempo di mantenimento. Disattivato per impostazione predefinita. Vedi [](#gestures-swipe-and-hold).
- **Esplora dopo i gesti eseguiti prima di sollevare il dito**: muovi il dito per esplorare lo schermo dopo che un gesto ha eseguito il comando prima del sollevamento. Attivo per impostazione predefinita. Vedi [](#gestures-swipe-and-hold).
- **Tempo di tocco e pressione**: quanto dura l'ultimo tocco di un gesto di tocco con mantenimento prima che il gesto venga eseguito, ad esempio il doppio tocco con un dito mantenendo il contatto, che tiene premuto l'elemento selezionato, **Doppio tocco e pressione con 2 dita** o un doppio tocco con mantenimento in un angolo. Va da 0,2 a 2 secondi. Il valore predefinito, **Predefinito di sistema**, corrisponde al ritardo di pressione prolungata di Android. Il mantenimento con 2, 3 o 4 dita dura almeno 0,25, 0,35 o 0,45 secondi rispettivamente. Il mantenimento di 2 dita per 5 secondi per disattivare SandFly non cambia.
- **Doppio tocco e pressione**: stabilisce che cosa fa un doppio tocco con mantenimento con un dito. **Pressione prolungata e trascinamento**, il valore predefinito, mantiene il tocco sull'elemento selezionato finché tieni il dito appoggiato, così puoi trascinare l'elemento muovendo il dito. **Comando assegnato** esegue il comando del gesto, **Tocca e tieni premuto**, che applica una pressione prolungata all'elemento senza trascinarlo. Quando il controllo remoto passa l'input all'altro telefono in modalità comandi o schermo, il doppio tocco e pressione esegue sempre il comando.
- **Tempo di avvio del gesto**: quanto tempo può impiegare uno scorrimento con un dito per percorrere il primo centimetro, oppure 8,5 mm sugli smartwatch, prima che il contatto diventi esplorazione al tocco, da 0,15 a 2 secondi. Il valore predefinito è 0,15 secondi. Scegli un tempo più lungo se gli scorrimenti lenti avviano l'esplorazione al tocco.
- **Tempo tra gli scorrimenti in due tratti**: entro quanto tempo dal primo scorrimento può iniziare il secondo: **Disattivato**, 0,25, 0,5, 1, 1,5 o 2 secondi. Il valore predefinito è **Disattivato**, che disabilita gli scorrimenti in due tratti e ne nasconde le categorie. Vedi [](#gestures-two-stroke).

Queste impostazioni richiedono il riconoscimento dei gesti da parte di SandFly; vedi [](#gestures-recognition). **Tempo di pausa dopo lo scorrimento**, **Esegui scorrimento e pressione dopo aver sollevato il dito**, **Esplora dopo i gesti eseguiti prima di sollevare il dito**, **Tempo di tocco e pressione**, **Doppio tocco e pressione** e **Tempo tra gli scorrimenti in due tratti** non sono disponibili sugli smartwatch.

#### Riconosci gli scorrimenti prima del sollevamento {#gestures-swipes-before-lift}

Quando **Riconosci gli scorrimenti prima del sollevamento** è attivo, uno scorrimento con un dito esegue il proprio comando non appena il dito si è spostato di 1 cm, prima che tu lo sollevi. I gesti avanti e indietro e ad angolo iniziano come uno scorrimento semplice, quindi questa impostazione disattiva e nasconde le categorie **1 dito, avanti e indietro**, **1 dito, angolo retto**, **Scorrimenti in tre parti** e **2 dita, angolo retto**, nonché le categorie degli scorrimenti in due tratti che comprendono gesti avanti e indietro o ad angolo. Uno scorrimento attende comunque che tu sollevi il dito quando allo scorrimento con mantenimento nella stessa direzione è assegnato un comando o quando è ancora possibile un gesto sul bordo. L'impostazione è disattivata per impostazione predefinita.

Anche quando è disattivata, uno scorrimento viene eseguito prima che tu sollevi il dito se nessun gesto che inizia nella stessa direzione ha un comando: nessun gesto avanti e indietro o ad angolo, nessuno scorrimento con mantenimento di questi tipi e nessuno scorrimento in tre parti. Con **Gesti SandFly**, i gesti avanti e indietro hanno dei comandi; con **Gesti VoiceOver**, nessuno di questi gesti ne ha.

Ogni profilo dei gesti può attivare o disattivare questa impostazione indipendentemente; vedi [](#gestures-profiles). Non disponibile sugli smartwatch.

#### Usa i gesti di navigazione di Android {#gestures-android-navigation}

Quando **Usa i gesti di navigazione di Android** è attivo, i tocchi che iniziano nelle aree di navigazione tramite gesti di Android, lungo i bordi inferiore, sinistro e destro, vengono trasmessi ad Android senza esplorazione al tocco. I gesti di navigazione di Android funzionano quindi in tutte le app, compreso SandFly: scorri verso l'alto dal bordo inferiore per **Home**, scorri verso l'alto dal bordo inferiore e mantieni il contatto per **App recenti**, scorri verso l'interno dal bordo sinistro o destro per **Indietro**. Un tocco in queste aree può attivare ciò che si trova sotto il dito senza prima spostarvi il focus. Android stabilisce le dimensioni delle aree.

L'impostazione disattiva e nasconde le categorie **Bordi** e **Angoli**, nonché i gruppi relativi ai bordi e agli angoli nell'allenamento gesti. Si applica indipendentemente dalla modalità di navigazione usata da Android; con la navigazione a tre pulsanti, i tocchi sulla barra di navigazione vengono trasmessi ad Android senza esplorazione al tocco. È disattivata per impostazione predefinita. Richiede Android 11 o successivo. Non disponibile sugli smartwatch o sui televisori.

#### Inverti i gesti nelle lingue da destra a sinistra {#gestures-mirror-rtl}

Nelle lingue con scrittura da destra a sinistra, come l'ebraico o l'arabo, SandFly inverte i gesti così come viene invertito lo schermo: lo scorrimento verso sinistra esegue il comando di **Scorri verso destra** nella schermata **Gesti**, lo scorrimento verso destra quello di **Scorri verso sinistra**, e lo stesso vale per lo scorrimento verso sinistra e poi verso destra, per quello verso destra e poi verso sinistra e per la variante con mantenimento di ciascuno. Lo scorrimento verso sinistra quindi aumenta un valore e fa scorrere in avanti; vedi [](#reading-controls). Disattiva **Gesti** > **Inverti i gesti nelle lingue da destra a sinistra** perché ogni gesto esegua il proprio comando, come nelle lingue da sinistra a destra. È attivo per impostazione predefinita e non modifica nulla nelle lingue da sinistra a destra. Non disponibile sui televisori.

### Modificare la funzione di un gesto {#gestures-change}

1. Vai in **Gesti**.
2. Attiva la categoria del gesto, ad esempio **3 dita**, per espanderla.
3. Attiva il gesto. Si apre un elenco di comandi.
4. Scegli un comando. **Non assegnato** fa sì che il gesto non esegua alcuna azione.

Il campo **Cerca** in alto permette di trovare i comandi per nome o categoria; scegliendone uno lo assegni al gesto. L'elenco inizia con **Prova il gesto** e **Non assegnato**, seguiti dalle categorie dei comandi. **Prova il gesto** apre l'Allenatore di gesti direttamente all'esercizio corrispondente; con Indietro torni all'elenco. Questa voce compare solo per i gesti per i quali è disponibile un esercizio con le impostazioni in uso; vedi [](#gestures-trainer). Anche gli elenchi dei comandi dei profili dei gesti, delle app in **Gesti nelle app**, delle **Attività rapide** e delle regole di **Gesti sugli elementi** iniziano con **Prova il gesto**. All'apertura dell'elenco tutte le categorie sono compresse, tranne quella contenente il comando attualmente assegnato al gesto, che viene espansa con il focus su quel comando. Per trovare un gesto in base al comando che esegue, usa **Cerca** nella parte superiore della schermata **Gesti**.

Puoi assegnare un gesto a un comando anche dalla schermata **Comandi**; vedi [](#commands).

### Ripristinare i gesti {#gestures-reset}

**Gesti** > **Ripristina le impostazioni dei gesti** riporta tutti i gesti dello schema in uso ai rispettivi comandi predefiniti, dopo aver mostrato la finestra **Vuoi reimpostare i gesti?**. Scegli **Reimposta** (su smartwatch **Ok**) per confermare. I gesti nelle app, i profili dei gesti e le altre impostazioni della schermata non cambiano.

### Esportare e importare i gesti {#gestures-files}

**Gesti** > **Esporta in file** salva tutti i gesti dello schema in uso in un file di elementi, sotto forma di profilo dei gesti con il nome dello schema, ad esempio **Gesti SandFly**. Il file contiene il comando di ogni gesto e può quindi essere condiviso oppure importato come profilo in **Gesti** > **Profili dei gesti**.

**Gesti** > **Importa da file** apre la finestra **Sostituire i gesti?**. Scegli **Importa da file**, quindi seleziona il file. I gesti del primo profilo contenuto nel file sostituiscono quelli dello schema in uso. I gesti omessi dal file o impostati su **Predefinito** non cambiano. Gli altri profili dei gesti presenti nel file non vengono importati, mentre vengono importati gli altri elementi, come le macro. Vedi [](#profiles-item-files).

### Gesti nelle app {#gestures-in-apps}

Un gesto o una scorciatoia da tastiera può eseguire un comando diverso in una determinata app, quando questa è in primo piano. Nel pannello delle notifiche, nelle impostazioni rapide e nella schermata di blocco si applicano i gesti dell'app Interfaccia utente di sistema. L'ingrandimento e le altre finestre dell'interfaccia di sistema sovrapposte a un'app che non ricevono input lasciano quest'ultima in primo piano.

Per aggiungere gesti a un'app:

1. Vai in **Gesti** > **Gesti nelle app**.
2. Scegli **Aggiungi app** e seleziona l'app.
3. Modifica i gesti che vuoi usare nell'app, come nella schermata **Gesti**. I gesti sono suddivisi nelle stesse categorie della schermata **Gesti**, che si presentano chiuse ogni volta che apri la schermata dell'app. **Esegui gesto**, in cima alla schermata dell'app, apre l'elenco dei comandi del gesto che esegui. Vedi [](#gestures-perform).

Inizialmente ogni gesto nella schermata dell'app è impostato su **Predefinito** ed esegue il comando assegnato nella schermata **Gesti**. Se scegli un comando, il gesto lo esegue nell'app. **Non assegnato** fa sì che il gesto non esegua alcuna azione nell'app. La prima voce dell'elenco dei comandi è **Predefinito**, seguita dal nome del comando predefinito quando disponibile. Sceglila per rimuovere l'assegnazione specifica per l'app. Nella stessa schermata trovi anche **Esegui scorrimento e pressione dopo aver sollevato il dito** e **Esplora dopo i gesti eseguiti prima di sollevare il dito** per i gesti dell'app, vedi [](#gestures-swipe-and-hold), e **Gestisci in SandFly gli scorrimenti con 2 dita** per l'app, vedi [](#gestures-two-finger-swipes). In **Scorciatoie da tastiera**, **Aggiungi scorciatoia da tastiera** registra allo stesso modo i tasti per l'app. Vedi [](#keyboards). **Rimuovi app** elimina tutti i gesti e le scorciatoie da tastiera dell'app, chiedendo conferma quando ce n'è più di uno.

Il comando **Gesti per questa app** apre la schermata dell'app in primo piano, così puoi aggiungere un gesto mentre la utilizzi.

La categoria **Macro** della schermata di un'app elenca le macro eseguite solo in quell'app; vedi [](#macros). **Aggiungi macro** chiede un nome, crea una macro eseguita solo nell'app, aggiunge l'app a **Gesti nelle app** e apre la schermata della macro. Ogni macro apre la propria schermata e mostra i gesti e le scorciatoie da tastiera che la eseguono mentre l'app è in primo piano: quelli della schermata dell'app e quelli impostati altrove che l'app non modifica. Imposta i gesti di una macro in **Gesti e scorciatoia da tastiera** nella schermata della macro; vedi [](#commands-assign). **Rimuovi app** non elimina le macro dell'app.

**Esporta in file** e **Importa da file** consentono di salvare i gesti delle app in un file e di recuperarli; vedi [](#api-item-files). **Directory di SandFly** elenca i gesti e le scorciatoie da tastiera delle app caricati dagli utenti di SandFly; nella schermata di un'app mostra quelli relativi a quell'app. **Carica nella directory di SandFly**, nella schermata di un'app, ne carica i gesti e le scorciatoie da tastiera insieme alle macro che eseguono. Vedi [](#profiles-item-directory). Per impostazione predefinita, i profili dei gesti, gli script e i gesti sugli elementi hanno la precedenza sui gesti nelle app; vedi [](#gestures-order).

### Gesti sugli elementi {#gestures-on-items}

Un gesto può eseguire un comando diverso quando l'elemento selezionato soddisfa una condizione, ad esempio quando è un pulsante con un ID risorsa, appartiene a un elenco di una determinata app o al pannello delle notifiche. Ogni regola in **Gesti** > **Gesti sugli elementi** contiene una condizione, **Si applica quando**, e i gesti che eseguono altri comandi quando questa è soddisfatta. Un gesto non presente in alcuna regola relativa all'elemento selezionato esegue il comando assegnato nell'app o nella schermata **Gesti**. Per impostazione predefinita, i profili dei gesti e gli script hanno la precedenza sulle regole; vedi [](#gestures-order).

Per aggiungere una regola per un elemento:

1. Sposta il focus sull'elemento.
2. Esegui il comando **Gesti per questo elemento**, oppure apri il menu SandFly e scegli **Gesti per questo elemento**. Per impostazione predefinita la voce è disattivata nel menu SandFly; vedi [](#commands-edit-menu).
3. Si apre la schermata della regola, il cui nome deriva dalla descrizione, dal testo o dall'ID risorsa dell'elemento. Se esiste già una regola con la stessa condizione, si apre quella anziché crearne una nuova.
4. In **Gesti**, scegli **Aggiungi gesto**, seleziona una categoria della schermata **Gesti** e scegli un gesto al suo interno. Puoi anche scegliere **Esegui gesto** ed eseguirlo. Vedi [](#gestures-perform).
5. Scegli una categoria di comandi, quindi un comando. **Non assegnato** fa sì che il gesto non esegua alcuna azione sull'elemento. **Prova il gesto**, in cima all'elenco, apre l'Allenatore di gesti direttamente all'esercizio del gesto; con Indietro torni all'elenco.

La condizione della nuova regola contiene queste verifiche:

- **App in primo piano**, con l'app dell'elemento, quando questo si trova nella finestra di un'app. Gli elementi del pannello delle notifiche, della barra di stato e della barra di navigazione si trovano in finestre dell'interfaccia utente di sistema e non ricevono questa verifica.
- **Elemento selezionato**, con l'ID risorsa dell'elemento sotto forma di espressione regolare che corrisponde esclusivamente a quell'ID. Per un elemento privo di ID risorsa viene usata la descrizione oppure, in sua assenza, il testo.
- **La selezione è dentro un elemento**, con l'ID risorsa dell'elenco a cui appartiene l'elemento, quando questo si trova in un elenco dotato di ID risorsa.

Per aggiungere una regola senza partire da un elemento, vai in **Gesti** > **Gesti sugli elementi**, scegli **Aggiungi regola** e digita un nome oppure lascia quello suggerito. Scegli quindi **Si applica quando** e aggiungi le verifiche.

La schermata di una regola contiene:

- **Si applica quando**: la condizione. Le verifiche possono essere **Elemento selezionato**, **La selezione è dentro un elemento**, **App in primo piano**, **Tastiera mostrata** e **Schermo bloccato**; si aggiungono e si modificano come nelle macro. Vedi [](#macros-conditions). Una regola senza verifiche non si applica in nessun caso.
- **Rinomina**, **Sposta su**, **Sposta giù** ed **Elimina regola**.
- **Esegui scorrimento e pressione dopo aver sollevato il dito** e **Esplora dopo i gesti eseguiti prima di sollevare il dito** per i gesti della regola. Vedi [](#gestures-swipe-and-hold).
- **Gestisci in SandFly gli scorrimenti con 2 dita** mentre la condizione è soddisfatta. Vedi [](#gestures-two-finger-swipes).
- **Gesti**: **Aggiungi gesto** e ogni gesto della regola con il relativo comando. Attiva un gesto per accedere a **Scegli comando** e **Rimuovi**.

Puoi avere fino a 100 regole. Quando più regole relative all'elemento selezionato contengono lo stesso gesto, prevale quella che si trova più in alto nell'elenco. Per trovare gli ID risorsa di un elemento e degli elementi circostanti, usa **Esamina elemento selezionato**; vedi [](#macros-inspect). Per limitare una regola relativa a un pulsante della barra di navigazione alla sola barra, aggiungi **La selezione è dentro un elemento** con l'ID risorsa della barra, in **Cerca in** > **ID risorsa**.

### Profili dei gesti {#gestures-profiles}

Un profilo dei gesti è un insieme di gesti che eseguono comandi diversi mentre il profilo è in uso. **Predefinito** indica che non è attivo alcun profilo.

Tranne che su smartwatch e televisori, SandFly include tre profili dei gesti, **Navigazione per testo**, **Navigazione a oggetti** e **Controlli di lettura**. Puoi modificarli o eliminarli. SandFly non ricrea quelli eliminati. In tutti e tre i profili, **Riconosci gli scorrimenti prima del sollevamento** è disattivato.

| Gesto | Navigazione per testo | Navigazione a oggetti | Controlli di lettura |
| --- | --- | --- | --- |
| Scorri verso destra o sinistra | Carattere successivo o precedente | Vai al primo oggetto contenuto o all'oggetto contenitore | Sposta il controllo di lettura verso il basso o in avanti, o verso l'alto o indietro |
| Scorri verso il basso o l'alto | Riga successiva o precedente | Vai all'oggetto successivo o precedente | Controllo di lettura successivo o precedente |
| Scorri verso destra poi sinistra, o sinistra poi destra | Parola successiva o precedente | Predefinito | Predefinito |
| Scorri verso destra poi in basso, o sinistra poi in alto | Paragrafo successivo o precedente | Predefinito | Predefinito |
| Scorri verso l'alto poi in basso, o in basso poi in alto | Inizio o fine del testo | Predefinito | Predefinito |
| Scorri verso l'alto poi a destra | Avvia o termina la modalità di selezione | Predefinito | Predefinito |
| Scorri verso destra poi in alto | Copia | Predefinito | Predefinito |
| Scorri verso sinistra poi in basso | Usa il profilo dei gesti Predefinito | Usa il profilo dei gesti Predefinito | Usa il profilo dei gesti Predefinito |

Con **Controlli di lettura**, scorri verso il basso o verso l'alto per selezionare un controllo di lettura, come **Caratteri** o **Velocità del parlato**, poi scorri verso destra o verso sinistra per spostarti in base a esso o per modificarlo. Lo scorrimento verso destra aumenta un valore e quello verso sinistra lo diminuisce; vedi [](#reading-controls). Per spostarti per elemento in questo profilo, aggiungi **Navigazione predefinita** ai controlli di lettura; vedi [](#reading-kinds).

In un profilo dei gesti, i comandi che consentono di spostarsi per carattere, parola, riga, frase o paragrafo rimangono all'interno dell'elemento selezionato: oltre l'inizio o la fine del testo, ogni scorrimento riproduce il suono **Azione completata o fine raggiunta**. Per passare a un altro elemento, usa un altro profilo dei gesti oppure tocca lo schermo. Se SandFly non può navigare all'interno di un testo, passa all'elemento successivo o precedente, come avviene con i controlli di lettura.

Per aggiungere un profilo dei gesti:

1. Vai in **Gesti** > **Profili dei gesti**.
2. Scegli **Aggiungi profilo dei gesti** e digita un nome oppure lascia quello suggerito.
3. Apri il profilo e modifica i gesti desiderati, come nella schermata **Gesti**. **Esegui gesto**, nella parte superiore della schermata del profilo, apre l'elenco dei comandi del gesto che esegui; vedi [](#gestures-perform).

Inizialmente ogni gesto di un profilo è impostato su **Predefinito** ed esegue lo stesso comando che eseguirebbe senza il profilo: quello della schermata **Gesti**, di **Gesti nelle app**, di **Gesti sugli elementi** o di uno script. Un gesto a cui è assegnato un comando esegue quel comando, per impostazione predefinita con precedenza sugli script, sui gesti sugli elementi e sui gesti nelle app; vedi [](#gestures-order). La prima voce dell'elenco dei comandi è **Predefinito**.

La schermata **Profili dei gesti** contiene anche **Importa da file**, **Esporta in file**, che salva tutti i profili, e **Directory di SandFly**, con i profili caricati dagli utenti di SandFly. Vedi [](#profiles-item-files). La schermata di un profilo contiene inoltre **Rinomina**, **Sposta su**, **Sposta giù**, **Esporta in file**, **Carica nella directory di SandFly** ed **Elimina il profilo dei gesti**. Il profilo ha i propri interruttori **Riconosci gli scorrimenti prima del sollevamento**, **Esegui scorrimento e pressione dopo aver sollevato il dito**, **Esplora dopo i gesti eseguiti prima di sollevare il dito** e **Gestisci in SandFly gli scorrimenti con 2 dita**, che seguono le impostazioni della schermata **Gesti** finché non li modifichi.

Per cambiare il profilo in uso:

- **Gesti** > **Profili dei gesti** > **Profilo dei gesti in uso**.
- La voce **Profilo dei gesti** nel menu SandFly e il controllo di lettura **Profilo dei gesti**, disponibili quando esiste almeno un profilo. Il controllo di lettura è disattivato per impostazione predefinita.
- I comandi **Scegli il profilo dei gesti**, **Profilo dei gesti successivo** e **Profilo dei gesti precedente**, e **Usa il profilo dei gesti** per ogni profilo e per **Predefinito**. Puoi assegnarli a gesti, compresi quelli di un profilo, e a scorciatoie da tastiera.

SandFly pronuncia il nome del profilo quando cambia. I comandi successivo e precedente percorrono **Predefinito** e poi i profili nell'ordine della schermata **Profili dei gesti**. I profili non modificano i gesti sul sensore di impronte digitali né le scorciatoie da tastiera. I profili delle impostazioni, che modificano altre impostazioni, sono descritti in [](#profiles).

### Ordine di priorità dei gesti {#gestures-order}

Quando più di una tra queste fonti assegna un comando allo stesso gesto: il profilo dei gesti in uso, uno script in esecuzione, **Gesti sugli elementi** e **Gesti nelle app**, viene eseguito il comando della prima fonte nell'elenco **Gesti** > **Ordine dei gesti**. La schermata **Gesti** viene dopo tutte queste fonti. L'ordine predefinito è **Profili dei gesti**, **Script**, **Gesti sugli elementi**, **Gesti nelle app**.

Ogni voce dispone di **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine** e **Sposta prima di…**, e può essere trascinata. Il gesto assegnato a **Attiva o disattiva tutti gli script** non viene trasmesso agli script.

### Elencare i gesti {#gestures-list}

Il comando **Elenca i gesti** apre un elenco dei gesti a cui è assegnato un comando, suddivisi secondo le categorie della schermata **Gesti**, ciascuno con il relativo comando, ad esempio «Scorri verso l'alto, poi verso destra: Leggi dall'alto». Quando è in uso un profilo dei gesti, i gesti del profilo sostituiscono quelli della schermata **Gesti** e il titolo dell'elenco riporta il nome del profilo. Il comando **Elenca i gesti di questa app** elenca soltanto i gesti dell'app in primo piano configurati in **Gesti nelle app**, compresi quelli impostati su **Non assegnato**; quando l'app non ne ha, SandFly dice «Nessun gesto in questa app». Attiva un gesto in uno dei due elenchi per chiudere l'elenco ed eseguirne il comando nell'app. Entrambi i comandi si trovano nella categoria **SandFly** e non hanno un gesto assegnato per impostazione predefinita.

### Scorciatoie delle app {#gestures-app-shortcuts}

La categoria di comandi **Scorciatoie delle app** elenca le scorciatoie che compaiono toccando e tenendo premuta l'icona di un'app nella schermata Home, ad esempio per creare un nuovo messaggio, e quelle aggiunte nella schermata **Scorciatoie delle app**. Le scorciatoie aggiunte da un'app durante l'esecuzione, come le conversazioni recenti, e quelle che soltanto l'app della schermata Home può aprire vengono elencate solo a partire da Android 12, con Shizuku avviato tramite adb o debug wireless, oppure con accesso root. L'elenco dei comandi le rileva ogni volta che viene aperto. Puoi assegnarle a gesti, menu sui bordi e scorciatoie da tastiera.

Per aggiungere una scorciatoia che un'app crea per la schermata Home, come un contatto o una macro di un'altra app:

1. Vai in **Gesti** > **Scorciatoie delle app**.
2. Scegli **Aggiungi scorciatoia di un'app** e seleziona il tipo di scorciatoia.
3. Completa la procedura nella schermata aperta dall'app.

La scorciatoia viene aggiunta all'elenco, dove puoi rinominarla o eliminarla. Vedi [](#commands) per i comandi che aprono app e scorciatoie.

### Esercitarsi con i gesti {#gestures-practice}

**Gesti** > **Esercitati con i gesti** apre una pagina in cui puoi provare qualsiasi gesto. SandFly dice quale funzione svolge il gesto anziché eseguirla. Il comando **Esercitati con i gesti** apre la stessa pagina.

### Allenatore di gesti {#gestures-trainer}

**Gesti** > **Allenatore di gesti** e **Guida e feedback** > **Allenatore di gesti** misurano i gesti confrontandoli con i limiti utilizzati da SandFly in base alle tue impostazioni. Richiede Android 13 o successivo e non è disponibile sugli smartwatch o sui televisori.

1. Scegli un gruppo, ad esempio **Un dito**, **Menu dei bordi** o **Tocco sul retro**.
2. Leggi la descrizione del gesto e scegli **Inizia**.
3. Esegui il gesto 3 volte. Viene pronunciato il risultato di ogni tentativo.

Durante le prove ogni contatto costituisce un tentativo e i gesti non eseguono alcun comando. Un contatto che Android annulla prima che il dito venga sollevato, come accade quando lo interpreta come un contatto con il palmo della mano, non costituisce un gesto e il risultato del tentativo lo segnala. Dopo l'ultimo tentativo, vengono elencate le misurazioni di ogni prova, le correzioni da apportare e le impostazioni che modificano i limiti, ciascuna con un pulsante. **Ripeti** consente di ripetere le prove, **Esercizio successivo** passa al gesto seguente e **Sommario** elenca gli esercizi del gruppo.

**Statistiche**, disponibile nei risultati e nell'elenco dei gruppi, mostra i tentativi effettuati dall'apertura dell'allenamento, suddivisi per tipo di gesto e numero di dita: il numero di tentativi totali e riconosciuti, e i tempi minimo, mediano e massimo dal contatto del primo dito al sollevamento dell'ultimo. Per i gesti composti da più tocchi, come il doppio tocco, indica anche la durata di ciascun contatto. Le statistiche vengono azzerate alla chiusura dell'allenamento.

**Tieni premuto, poi gesto** contiene un esercizio per ciascun gesto di questo tipo, con il dito mantenuto premuto in qualsiasi punto. **Tieni premuto in una metà o in un quarto, poi gesto** contiene un esercizio per ciascuna metà e ciascun quarto dello schermo: un tocco con un dito mentre l'altro viene mantenuto premuto in quella zona. **Prova il gesto**, per un gesto con un dito mantenuto premuto in una metà o in un quarto, apre quel gruppo sostituendo il tocco previsto per la zona con il gesto scelto. Nell'allenamento SandFly riconosce il gesto dell'esercizio anche se non ha un comando assegnato. I risultati indicano se le altre dita hanno toccato troppo presto dopo il primo dito, se quest'ultimo è stato sollevato prima che le altre dita terminassero il gesto e se si trovava in un'altra metà o in un altro quarto.

Un gruppo omette i gesti disattivati dalle tue impostazioni e indica quale impostazione li disattiva. Il gruppo **Menu dei bordi** permette di esercitarsi con i menu dei bordi sinistro e destro. Se un bordo non dispone di un menu, vengono utilizzate voci di esempio che non eseguono alcun comando. Se per un menu è attiva l'opzione **Scorri dal bordo verso l'interno**, l'esercizio prevede uno scorrimento verso l'interno e il gruppo **Scorrimenti dai bordi** omette gli scorrimenti verso l'interno da quel bordo.
