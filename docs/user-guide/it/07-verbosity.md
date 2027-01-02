## Preferenze di lettura {#verbosity}

La schermata **Preferenze di lettura** nelle impostazioni di SandFly permette di scegliere cosa dice SandFly su elementi, testo e simboli, tabelle e cambiamenti sullo schermo, e cosa omette nelle app che usano una voce propria. Contiene i gruppi **Elementi**, **Testo e simboli**, **Tabelle**, **Annunci** e **App con sintesi vocale propria**.

Le impostazioni di pronuncia del testo, come la pronuncia fonetica delle lettere e il dizionario vocale, sono nella schermata **Voce**. Consulta [](#speech). L'eco della tastiera è nella schermata **Digitazione**. Consulta [](#typing).

Il comando **Preferenze di lettura** apre questa schermata. Puoi anche aggiungere una voce **Preferenze di lettura** al menu SandFly. Consulta [](#commands).

### Elementi {#verbosity-items}

Il gruppo **Elementi** imposta cosa dice SandFly su ciascun elemento:

- **Leggi suggerimenti sull'utilizzo**: dopo aver descritto l'elemento, indica come usarlo, per esempio «Tocca due volte per attivare». È attivo per impostazione predefinita.
- **Leggi il tipo di elemento**: pronuncia il tipo di elemento, per esempio «Pulsante» o «Casella di controllo». È attivo per impostazione predefinita.
- **Pronuncia il tipo di elemento senza pausa**: tra il nome e il tipo dell'elemento inserisce uno spazio al posto della pausa. È disattivato per impostazione predefinita.
- **Tipi di elemento da leggere**: i tipi annunciati da **Leggi il tipo di elemento**, come **Pulsante**, **Link**, **Intestazione** e **Scheda**. Se deselezioni un tipo, SandFly legge comunque il nome, lo stato e il suggerimento d'uso dell'elemento e omette il tipo. **Altri tipi** comprende i tipi assegnati dalle app e assenti dall'elenco. Per impostazione predefinita tutti i tipi sono selezionati. L'opzione è disponibile mentre **Leggi il tipo di elemento** è attivo.
- **Azioni disponibili**: per un elemento con azioni dell'app, per esempio Rispondi su un messaggio di chat, puoi scegliere **Riproduci suono alla selezione**, l'opzione predefinita, **Riproduci suono dopo la lettura**, **Leggi** o **Disattivato**. **Leggi** dice «Azioni disponibili» dopo l'elemento, senza suono. Con **Riproduci suono alla selezione** o **Riproduci suono dopo la lettura**, SandFly dice «Azioni disponibili» anche se il suono non viene riprodotto perché **Feedback audio** è disattivato, il singolo suono è disattivato in **Singoli suoni e vibrazioni** o il tema sonoro non contiene un file per quel suono. Funziona con **Leggi suggerimenti sull'utilizzo** attivo o disattivato. Se i suggerimenti sono attivi, indicano solo il gesto per mostrare le azioni, per esempio «Usa Tocco con 2 dita per visualizzare le azioni». Consulta [](#sound-actions-available).
- **Leggi il punto di inserimento**: annuncia la posizione del cursore quando un campo di testo riceve il focus di input o viene attivato. Dice «Punto di inserimento all'inizio», «Punto di inserimento alla fine» o «Punto di inserimento prima di» seguito dalla parola o dal carattere successivo. In un campo password annuncia il numero del carattere, per esempio «Punto di inserimento al carattere 3 di 8». È disattivato per impostazione predefinita.
- **Pronuncia informazioni sulle liste**: annuncia la posizione e i dettagli negli elenchi. È attivo per impostazione predefinita.
- **Pronuncia informazioni su griglie e tabelle**: annuncia righe e colonne nelle griglie, nelle tabelle e nelle viste a più pagine disposte in righe e colonne, per esempio una cartella nella schermata Home. È attivo per impostazione predefinita. Le impostazioni di **Tabelle** si applicano solo quando è attivo. Consulta [](#verbosity-tables).
- **Ordine dei dettagli dell'elemento**: l'ordine del nome, della descrizione, del tipo e dello stato dell'elemento. Consulta [](#verbosity-item-order).
- **Leggi ID elementi**: legge gli ID dei pulsanti privi di etichetta. È disattivato per impostazione predefinita.
- **Leggi solo la cifra sui tasti del tastierino**: legge i tasti del tastierino delle app Telefono di Samsung e Google, anche durante le chiamate, come la sola cifra, per esempio «2» per un tasto con l'etichetta «2 ABC». È disattivato per impostazione predefinita.

#### Cambia l'ordine dei dettagli dell'elemento {#verbosity-item-order}

**Preferenze di lettura** > **Ordine dei dettagli dell'elemento** elenca **Stato**, **Nome**, **Descrizione** e **Tipo** nell'ordine in cui SandFly li legge. L'ordine predefinito è **Stato, nome, descrizione, tipo**.

Puoi spostare un dettaglio in due modi:

- Tocca e tieni premuto il dettaglio, poi trascinalo verso l'alto o verso il basso. Con SandFly attivo, tocca due volte il dettaglio mantenendo il dito appoggiato, poi trascinalo.
- Usa le azioni **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine** e **Sposta prima di…** del dettaglio. **Sposta prima di…** elenca gli altri dettagli e sposta il dettaglio subito prima di quello che scegli.

SandFly annuncia la posizione del dettaglio quando lo prendi, lo sposti e lo rilasci.

L'ordine si applica anche alle righe in cui la casella di controllo o l'interruttore non ha testo proprio. SandFly legge la riga come un controllo unico e usa il testo della riga come nome. Lo stesso ordine vale per i pulsanti e le schede la cui etichetta è un elemento separato al loro interno.

**Descrizione** è il testo di una riga, di un pulsante o di una scheda di questo tipo che segue il primo testo, per esempio il riepilogo sotto il titolo di una riga delle impostazioni. Il primo testo è il nome. Per esempio, con **Nome, stato, descrizione, tipo**, SandFly legge un interruttore delle impostazioni dicendo il titolo, lo stato, il riepilogo e infine «interruttore». Per gli altri elementi e quelli delle pagine web, SandFly legge la descrizione come parte del nome.

### Testo e simboli {#verbosity-text}

Il gruppo **Testo e simboli** imposta come vengono letti testo, punteggiatura, maiuscole ed emoji:

- **Leggi punteggiatura e simboli**: **Tutto** pronuncia ogni segno di punteggiatura e simbolo. **La maggior parte** pronuncia la maggior parte dei simboli, come & e @, ma lascia al motore vocale la punteggiatura comune, come virgole e apostrofi. **Una parte**, l'impostazione predefinita, lascia al motore vocale la punteggiatura e i simboli. **Nessuna** li omette dalla lettura, a eccezione dei caratteri letti singolarmente, per esempio spostandoti per carattere. Gli apostrofi e i trattini nelle parole, i separatori nei numeri e la punteggiatura alla fine di una parola vengono lasciati al motore vocale. **Scopri di più**, nell'elenco, apre una pagina web sui livelli di punteggiatura.
- **Leggi i simboli che cambiano il significato**, visibile con **Leggi punteggiatura e simboli** su **Nessuna**: lascia al motore vocale il segno più o meno subito prima di un numero, i simboli di grado, percentuale, per mille e valuta e i segni + − × ÷ = < > tra numeri. È disattivato per impostazione predefinita.
- **Leggi LaTeX come formula matematica**: legge il LaTeX nel testo come una formula matematica, per esempio `$x^2$` come «x al quadrato». È attivo per impostazione predefinita. Consulta [](#reading-math).
- **Lettere maiuscole**: stabilisce cosa fa SandFly per una maiuscola. Puoi scegliere **Non fare niente**, **Di' "maiuscola"**, l'opzione predefinita, **Cambia tono** o **Riproduci il suono**. Con qualsiasi opzione diversa da **Di' "maiuscola"**, SandFly invia al motore vocale in minuscolo una maiuscola letta da sola. **Fai lo spelling dell'ultima frase pronunciata** applica la variazione di tono o il suono a ciascuna maiuscola di cui fa lo spelling, lasciando inalterate le altre lettere.
- **Emoji**, **Conta le emoji ripetute** e **Dopo i nomi delle emoji**: consulta [](#verbosity-emoji).
- **Numero di simboli ripetuti**: quante volte deve ripetersi un simbolo perché SandFly annunci il numero di ripetizioni al posto dei singoli simboli. Le opzioni sono **Disattivato**, **2 o più**, **3 o più**, **4 o più**, l'impostazione predefinita, o **5 o più**.
- **Leggi la formattazione del testo** e **Opzioni di formattazione del testo**: consulta [](#verbosity-text-formatting).

Il controllo di lettura **Leggi punteggiatura e simboli** e la scorciatoia da tastiera **Livello di punteggiatura a rotazione** cambiano il livello della punteggiatura. Per sostituire i simboli con parole a tua scelta, usa **Voce** > **Dizionario dei simboli**. Consulta [](#speech-symbol-dictionary).

#### Emoji {#verbosity-emoji}

Alcuni motori vocali leggono male le emoji, usano nomi propri o le ignorano. **Preferenze di lettura** > **Emoji** permette di scegliere come SandFly le legge:

- **Letto dal motore vocale**: l'impostazione predefinita. Il motore vocale riceve le emoji così come sono.
- **Letti da SandFly**: sostituisce ogni emoji con il nome del repertorio Unicode CLDR, nella lingua in cui è letto il testo. Se il motore vocale dispone di una voce per quella lingua, usa la lingua indicata dall'app, rilevata da SandFly o selezionata da te in SandFly. Altrimenti, usa la lingua del motore vocale. Anche un'emoji con una tonalità della pelle, una famiglia, una bandiera o il simbolo di un tasto conta come una sola emoji e ha un solo nome. Se SandFly non conosce il nome di un'emoji, la lascia al motore vocale. Se manca un nome nella lingua in uso, la legge in inglese.
- **Nessuna**: omette le emoji, tranne quando il testo è composto solo da emoji, per esempio un pulsante di reazione, che viene comunque letto.

Altre due impostazioni dipendono da **Emoji**:

- **Conta le emoji ripetute**: con **Letti da SandFly**, pronuncia una sola volta un'emoji ripetuta di seguito, con il numero di ripetizioni, per esempio «3 faccine sorridenti». Scegli **Disattivato**, l'opzione predefinita, oppure un valore da **2 o più** a **6 o più**.
- **Dopo i nomi delle emoji**: stabilisce cosa segue ogni emoji. È indisponibile con **Nessuna**.
  - **Nessuno**: l'impostazione predefinita.
  - **Pronuncia "emoji"**: dice «emoji» dopo il nome di ogni emoji, per esempio «faccina sorridente emoji».
  - **Riproduci un suono**: riproduce il suono **Emoji** dopo ogni emoji o una volta sola dopo più emoji consecutive. Le emoji vengono pronunciate separatamente dal testo circostante. Un tema sonoro può sostituire il suono e **Singoli suoni e vibrazioni** può disattivarlo. Consulta [](#sound-events).

Con **Letti da SandFly**, spostandoti per carattere senti una sola volta il nome dell'intera emoji, e spostandoti per parola ti fermi anche sulle emoji. Con **Nessuna**, spostandoti per parola salti le emoji. Se copi l'ultima frase pronunciata o ne fai lo spelling, ottieni le emoji originali.

Il controllo di lettura **Emoji** e il comando **Emoji** cambiano questa impostazione. Per impostare voce e velocità delle emoji, vai in **Voce**. Consulta [](#speech-emoji).

#### Formattazione del testo {#verbosity-text-formatting}

**Preferenze di lettura** > **Leggi la formattazione del testo** annuncia i cambiamenti di formattazione, come grassetto e corsivo, mentre SandFly legge il testo. È disattivato per impostazione predefinita.

**Preferenze di lettura** > **Opzioni di formattazione del testo** è disponibile mentre **Leggi la formattazione del testo** è attivo. Contiene:

- **Stile dell'annuncio**: **Voce e suono**, l'opzione predefinita, **Solo voce** o **Solo suono**. La voce pronuncia annunci come «inizio grassetto, titolo, fine grassetto».
- **Annunci di formattazione del testo**: la formattazione da annunciare. Per impostazione predefinita, **Grassetto**, **Corsivo**, **Sottolineato**, **Barrato**, **Nome colore del testo**, **Dimensioni testo** e **Famiglia di caratteri** sono attivi, mentre **Valore esadecimale del colore del testo** è disattivato.

Il controllo di lettura e il comando **Leggi la formattazione del testo** attivano o disattivano questa impostazione. Il comando **Descrivi la formattazione del testo**, nella categoria **Lettura**, descrive la formattazione del testo selezionato.

### Tabelle {#verbosity-tables}

Il gruppo **Tabelle** si applica solo mentre **Pronuncia informazioni su griglie e tabelle** è attivo:

- **Pronuncia i numeri di riga e di colonna**: annuncia i numeri di riga e colonna per le celle delle tabelle. È attivo per impostazione predefinita. Disattivalo per ascoltare solo le intestazioni con un nome.
- **Leggi le intestazioni delle colonne**: **Dopo i dati della cella**, l'opzione predefinita, legge il contenuto della cella, poi le intestazioni o i numeri di riga e colonna. **Prima dei dati della cella** legge prima le intestazioni o i numeri, dicendo «Intestazione di colonna» o «Intestazione di riga» per le celle di intestazione. Vale anche per le griglie, perciò per una foto in una griglia annuncia prima riga e colonna. **Non leggere** omette le intestazioni delle colonne e pronuncia i numeri di colonna solo se **Pronuncia i numeri di riga e di colonna** è attivo.

### Annunci {#verbosity-announcements}

Il gruppo **Annunci** imposta cosa dice SandFly quando qualcosa cambia:

- **Nomi delle finestre**: quando annunciare il nome di una finestra. **Sempre** lo legge quando la finestra si apre e quando la selezione vi entra da un'altra finestra, prima del primo elemento. **Sempre, interrotto dal primo elemento**, l'opzione predefinita, fa lo stesso, ma il primo elemento selezionato nella nuova finestra interrompe l'annuncio del nome. **Solo quando si apre una finestra** lo annuncia solo all'apertura della finestra. **Mai** omette i nomi delle finestre.
- **Nomi delle finestre solo al cambio di app**: omette il nome della finestra quando appartiene alla stessa app dell'ultima finestra annunciata, per esempio passando da una schermata all'altra di un'app.
- **Leggi sempre il numero di voci elenco**: annuncia quali elementi sono visibili dopo ogni scorrimento. È disattivato per impostazione predefinita. Se è disattivato, SandFly omette la posizione nell'elenco durante lo scorrimento.
- **Leggi i nuovi elementi negli elenchi**: imposta gli elenchi i cui nuovi elementi vengono letti man mano che vengono aggiunti. Consulta [](#reading-new-list-items).
- **Annuncia la carica completa**: quando la batteria è carica e il caricatore è collegato, **Riproduci suono** riproduce una volta il suono **Carica completa** e **Leggi** dice una volta «Batteria completamente carica». L'opzione predefinita è **Disattivato**.
- **Annuncia inizio o fine della ricarica**: quando un caricatore viene collegato o scollegato, **Riproduci suono** riproduce il suono **Ricarica iniziata** o **Ricarica interrotta** e **Leggi**, l'opzione predefinita, dice «Ricarica iniziata» o «Ricarica interrotta» e il livello della batteria. Durante una chiamata non viene riprodotto né detto nulla.
- **Livello della batteria**: annuncia il livello della batteria, in carica o meno, ogni volta che raggiunge un multiplo di 5% o 10%, ogni 15 minuti, 30 minuti o un'ora oppure, con **Ai livelli scelti**, ogni volta che raggiunge uno dei livelli scelti in **Livelli della batteria da annunciare**. A schermo spento gli annunci sono sospesi. Se a schermo spento viene raggiunto un livello o scade un intervallo, SandFly lo annuncia quando lo schermo si accende. È disattivato per impostazione predefinita.
- **Livelli della batteria da annunciare**: compare con **Livello della batteria** su **Ai livelli scelti**. Imposta i livelli, da 5% a 95% con incrementi del 5%, ai quali viene annunciato il livello sia durante la carica sia mentre la batteria si scarica. Per impostazione predefinita non è selezionato alcun livello.
- **Voce del livello della batteria**: la voce di **Livello della batteria**. Puoi scegliere **Voce delle notifiche**, **La voce di SandFly**, l'opzione predefinita, o un profilo vocale. Consulta [](#notifications-voice).
- **Annuncia chi chiama**: quante volte SandFly annuncia chi chiama quando inizia a squillare una telefonata o una chiamata di un'app, per esempio WhatsApp. **Una volta**, l'opzione predefinita, annuncia chi chiama quando arriva la notifica di chiamata. **Due volte**, **Tre volte**, **Quattro volte** e **Cinque volte** lo annunciano il numero di volte indicato, compresa la notifica di chiamata. **Ripeti mentre squilla** ripete l'annuncio finché la chiamata squilla. Le ripetizioni sono distanziate di 5 secondi, dopo l'eventuale lettura in corso, e terminano quando la chiamata riceve risposta, viene rifiutata o termina. Per le chiamate delle app, le ripetizioni richiedono l'accesso alle notifiche per SandFly. Consulta [](#notifications-access). **Disattivato** omette la lettura della notifica di chiamata, mentre il comando **Leggi chi chiama** annuncia chi chiama su richiesta. Consulta [](#commands-calls).
- **Voce di chi chiama**: la voce che annuncia chi chiama. Puoi scegliere **La voce di SandFly**, l'opzione predefinita, o un profilo vocale. Si applica all'annuncio all'arrivo della notifica, alle ripetizioni mentre la chiamata squilla e al comando **Leggi chi chiama**. Si applicano la disattivazione o il silenziamento della voce, il filtro vocale, il dizionario e la cronologia vocale. Quando scegli **La voce di SandFly**, quando il profilo legge una notifica oppure quando SandFly usa già quel profilo per parlare, **Leggi chi chiama** viene letto con la voce impostata in **Voce** > **Voce per il feedback dei comandi e la modifica del testo**. In questi casi l'annuncio e le ripetizioni usano la voce di SandFly. **Canale audio di chi chiama** si applica a ogni voce. Consulta [](#speech-voice-profiles) e [](#speech-command-feedback).
- **Canale audio di chi chiama**: il volume a cui viene annunciato chi chiama, con la voce di SandFly o con un profilo vocale. Le opzioni sono **Uguale al canale audio di SandFly**, la predefinita, oppure il volume di accessibilità, multimediale o della suoneria. Con il volume della suoneria, l'annuncio si sente allo stesso volume della suoneria anche quando la voce ha un volume basso. Android può silenziarlo quando il telefono è in modalità silenziosa o vibrazione. Si applica anche quando la voce di SandFly annuncia chi chiama al posto del profilo, per esempio se il profilo sta leggendo una notifica o non si avvia in tempo. Durante una chiamata, anche per **Leggi chi chiama** o una notifica di chiamata che arriva nel frattempo, l'annuncio usa **Canale audio di SandFly**.
- **Annuncia la durata della chiamata**: alla fine di una telefonata annuncia quanto è durata, a partire dalla risposta o da quando hai composto il numero. Vengono annunciate solo le chiamate a cui è stato risposto. È disattivato per impostazione predefinita.
- **Annuncia tastiera mostrata o nascosta**: **Riproduci suono** riproduce i suoni **Tastiera aperta** e **Tastiera chiusa**. **Leggi**, l'opzione predefinita, dice «È visualizzata la finestra» seguito dal nome della tastiera, oppure «Tastiera nascosta».
- **La tastiera mostrata interrompe la voce**: l'annuncio «È visualizzata la finestra» seguito dal nome della tastiera interrompe la lettura in corso, per esempio la descrizione del campo di testo appena toccato due volte. «Tastiera nascosta» segue il comportamento abituale. L'opzione è disponibile con **Annuncia tastiera mostrata o nascosta** su **Leggi** o **Riproduci suono e leggi**. È disattivata per impostazione predefinita.
- **Annuncia il trascinamento**: quando un'app avvia, rilascia o annulla un trascinamento, **Riproduci suono** riproduce il suono **Trascinamento iniziato**, **Elemento trascinato rilasciato** o **Trascinamento annullato** e **Leggi**, l'opzione predefinita, dice «Trascinamento iniziato», «Elemento trascinato rilasciato» o «Trascinamento annullato». Lo segnalano solo le app che usano il trascinamento di Android, su Android 12L e versioni successive.
- **Annuncia attivazione e disattivazione della modalità navigazione**: annuncia il passaggio da o alla modalità di navigazione, tramite **Modalità navigazione intelligente**, **Attiva o disattiva modalità navigazione** oppure quando premi Esc per smettere di modificare un campo di testo o usare un controllo nel contenuto web. **Riproduci suono** riproduce i suoni **Modalità di navigazione attiva** e **Modalità di navigazione disattivata**. **Leggi**, l'opzione predefinita, dice «Modalità navigazione on» o «Modalità navigazione off». Consulta [](#keyboards-browse-mode).
- **Schermo acceso e spento**: cosa dice SandFly quando lo schermo si spegne o si accende e quando sblocchi il telefono. Consulta [](#verbosity-screen-on-off).
- **Formato ora**: **Usa il formato dell'ora del dispositivo**, l'opzione predefinita, **12 ore** o **24 ore**, per l'ora letta da SandFly.
- **Includi i secondi nell'ora**: è disattivato per impostazione predefinita.
- **Includi i secondi all'accensione dello schermo**: con **Includi i secondi nell'ora** attivo, include i secondi nell'ora annunciata all'accensione dello schermo. È attivo per impostazione predefinita.
- **Lettura dello stato**: le voci lette dal comando **Leggi stato**. Consulta [](#verbosity-status-readout).

**Annuncia la carica completa**, **Annuncia inizio o fine della ricarica**, **Annuncia tastiera mostrata o nascosta**, **Annuncia il trascinamento** e **Annuncia attivazione e disattivazione della modalità navigazione** hanno anche **Riproduci suono e leggi**, che riproduce il suono e legge l'annuncio. Con **Riproduci suono**, l'annuncio viene letto anche quando il suono non viene riprodotto, se **Feedback audio** è disattivato, il singolo suono è disattivato in **Singoli suoni e vibrazioni** o il tema sonoro non contiene un file per quel suono.

Sotto **Leggi data e ora correnti** trovi le impostazioni del comando omonimo:

- **Testo prima dell'ora** e **Testo dopo l'ora**: il testo che SandFly dice prima e dopo l'ora e la data, per esempio «Sono le». Per impostazione predefinita i campi sono vuoti.
- **Suono**: il suono riprodotto con l'ora e la data. Puoi scegliere **Nessuno**, l'opzione predefinita, oppure uno dei suoni elencati in **Suono e vibrazione** > **Singoli suoni e vibrazioni**. Scegliendo un suono, lo ascolti. Si applicano il tema sonoro e l'interruttore del singolo suono.

#### Accensione e spegnimento dello schermo {#verbosity-screen-on-off}

**Preferenze di lettura** > **Schermo acceso e spento** contiene tre gruppi: **Quando lo schermo si spegne**, **Quando lo schermo si accende** e **Quando il telefono viene sbloccato**. Su un telefono pieghevole a conchiglia, anche il risveglio dello schermo esterno vale come accensione dello schermo. Se apri subito il telefono, l'annuncio non viene ripetuto. I gruppi hanno le stesse voci, eccetto le prime e **Widget delle app**:

- **Schermo spento**: solo in **Quando lo schermo si spegne**. **Riproduci suono** riproduce il suono **Schermo spento**. **Leggi**, l'opzione predefinita, dice «Schermo spento».
- **Modalità suoneria**: solo in **Quando lo schermo si spegne**. Annuncia quando la suoneria è in modalità vibrazione o silenziosa. È attivo per impostazione predefinita.
- **Dispositivo sbloccato**: solo in **Quando il telefono viene sbloccato**. **Riproduci suono** riproduce il suono **Sblocco**, fornito solo da un tema sonoro. **Leggi**, l'opzione predefinita, dice «Dispositivo sbloccato».
- **Ora**: per impostazione predefinita è attivo quando lo schermo si accende e disattivato negli altri due gruppi.
- **Numero di notifiche**: per impostazione predefinita è attivo quando lo schermo si accende e disattivato negli altri due gruppi.
- **Batteria**: **Disattivato**, l'opzione predefinita, **Sempre** o **Solo durante la ricarica**.
- **Batteria scarica**: annuncia il livello della batteria sotto una soglia. Puoi scegliere **Disattivato**, l'opzione predefinita, oppure **Sotto il 10%**, **Sotto il 15%**, **Sotto il 20%**, **Sotto il 30%** o **Sotto il 50%**.
- **Schermo nascosto**: solo quando lo schermo è nascosto. È disattivato per impostazione predefinita. Consulta [](#display).
- **Wi-Fi**: nome della rete e intensità del segnale. È disattivato per impostazione predefinita.
- **Rete mobile**: operatore, tipo di rete e intensità del segnale. È disattivato per impostazione predefinita.
- **Suoneria e Non disturbare**: solo se la suoneria non è impostata per squillare o se è attiva la modalità Non disturbare. È disattivato per impostazione predefinita.
- **Modalità aereo**: solo quando è attiva la modalità aereo. È disattivato per impostazione predefinita.
- **Widget delle app**: solo in **Quando lo schermo si accende**, dopo le altre voci, anche nella schermata di blocco. Legge i widget scelti in **Preferenze di lettura** > **Lettura dello stato** > **Widget nella lettura dello stato**, ciascuno con il suo nome, con il testo che la sua app gli ha fornito per ultimo; SandFly non può far aggiornare il widget all'app. Quando un widget ha una lista caricata dalla sua app, i widget vengono letti dopo il resto dell'annuncio, entro 2,5 secondi. È disattivato per impostazione predefinita. Consulta [](#reading-app-widgets).

Anche **Schermo spento** e **Dispositivo sbloccato** hanno **Riproduci suono e leggi**, che riproduce il suono e dice «Schermo spento» o «Dispositivo sbloccato». Con **Riproduci suono** per **Schermo spento** o **Dispositivo sbloccato**, SandFly dice «Schermo spento» o «Dispositivo sbloccato» anche se il suono non viene riprodotto, se **Feedback audio** è disattivato, il singolo suono è disattivato in **Singoli suoni e vibrazioni** o il tema sonoro non contiene un file per quel suono.

**Leggi durante la riproduzione di contenuti multimediali**, sopra i gruppi, legge gli annunci di spegnimento dello schermo e di sblocco durante la riproduzione multimediale. È disattivato per impostazione predefinita. L'annuncio di accensione dello schermo viene letto sempre durante la riproduzione multimediale.

#### Lettura dello stato {#verbosity-status-readout}

**Preferenze di lettura** > **Lettura dello stato** elenca nell'ordine le voci lette dal comando **Leggi stato**: **Ora**, **Giorno della settimana**, **Data**, **Numero della settimana**, **Batteria**, **Wi-Fi**, **Rete mobile**, **Rete dati**, **Suoneria e Non disturbare**, **Modalità aereo**, **Schermo nascosto** e **Widget delle app**. Per impostazione predefinita, **Giorno della settimana**, **Data**, **Numero della settimana**, **Rete dati** e **Widget delle app** sono disattivate e le altre sono attive. **Numero della settimana** segue le regole della lingua e dell'area geografica del dispositivo, come le settimane ISO nella maggior parte dell'Europa. **Rete dati** annuncia la rete su cui Android invia i dati, per esempio «Dati tramite rete mobile» quando anche il Wi-Fi è connesso. Se usi una VPN, annuncia la rete sottostante. Le voci nel loro stato abituale vengono omesse, per esempio la suoneria quando è impostata per squillare.

**Widget delle app** legge i widget aggiunti in **Widget delle app** nelle impostazioni di SandFly, ciascuno con il suo nome, per esempio «Autobus: 12:05». Quando è attivo, oppure quando è attivo **Widget delle app** in **Schermo acceso e spento** > **Quando lo schermo si accende**, **Widget nella lettura dello stato**, subito dopo, sceglie quali widget leggono entrambi; finché non lo modifichi sono scelti tutti. **Leggi stato** attende i widget, fino a 2,5 secondi per i widget con liste caricate dalla loro app. Consulta [](#reading-app-widgets).

- Per attivare o disattivare una voce, sceglila.
- Per cambiare l'ordine, usa le azioni **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine** e **Sposta prima di…** della voce. **Sposta prima di…** elenca le altre voci e sposta la voce subito prima di quella che scegli.

**Lettura dello stato** è assente sui televisori.

### App con sintesi vocale propria {#verbosity-own-speech}

Alcune app e tastiere parlano autonomamente, per esempio un assistente che legge la propria risposta mentre sposta la selezione di accessibilità da una porzione di testo alla successiva, oppure una tastiera che legge i propri tasti. Il gruppo **App con sintesi vocale propria** omette la voce di SandFly per queste app, così lo stesso testo viene letto una sola volta. Viene omessa solo la voce. La selezione continua a spostarsi, e i suoni e le vibrazioni continuano a essere riprodotti. Le schermate di SandFly vengono sempre lette.

- **Leggi solo lo stato attivo spostato dall'utente**: **Disattivato**, l'opzione predefinita, **In tutte le app** o **Nelle app scelte**. Quando si applica, SandFly legge gli elementi che selezioni con tocchi, gesti, tasti, display braille, comandi o macro. Omette gli spostamenti di selezione causati dall'app o da uno script, gli annunci, le modifiche delle aree aggiornate in tempo reale, i nomi delle finestre e gli annunci di cambio finestra. La selezione spostata da SandFly dopo un cambio di finestra, dopo uno scorrimento o per seguire il focus di input è considerata spostata dall'app.
- **App scelte**: le app per **Nelle app scelte**. È disponibile solo quando **Leggi solo lo stato attivo spostato dall'utente** è su **Nelle app scelte**. Scegli **Aggiungi app** per aggiungerne una, o scegli un'app per rimuoverla.
- **Leggi solo lo stato attivo spostato dall'utente durante l'audio di un assistente o di una chiamata**: applica lo stesso comportamento in tutte le app mentre un'altra app riproduce audio come assistente o chiamata e mentre è visibile una finestra di un assistente, per esempio Gemini sopra un'app o la schermata di blocco. Una schermata dell'app di assistenza predefinita, per esempio Gemini nell'app Google, viene considerata anche quando appare sopra la schermata di blocco. A dispositivo sbloccato, viene considerata solo se è la finestra attiva e un'app sta registrando audio. In questi casi vengono omessi anche gli annunci di accensione dello schermo e di sblocco, e la voce si interrompe all'apertura della finestra dell'assistente. Gli elementi che selezioni tu vengono comunque letti. È disattivato per impostazione predefinita.
- **Tastiere con sintesi vocale propria**: mentre una tastiera di questo elenco è visibile, SandFly omette la lettura dei tasti, del testo digitato o eliminato e degli spostamenti del cursore nel campo modificabile. Gesti e comandi restano utilizzabili e SandFly continua a leggere quando ti sposti nel testo con i controlli di lettura. Scegli **Aggiungi tastiera** per aggiungerne una.

SandFly omette sempre gli annunci, le modifiche delle aree aggiornate in tempo reale, i cambi di finestra, i messaggi a comparsa e le notifiche di com.oplus.viewtalk, un servizio di accessibilità sui telefoni realme e OPPO che invia descrizioni delle immagini come «L'immagine potrebbe contenere…».

Il controllo di lettura **Leggi solo lo stato attivo spostato dall'utente** cambia la prima impostazione. Il relativo comando la disattiva o la riattiva su **Nelle app scelte** se hai scelto app, altrimenti su **In tutte le app**. Il controllo è assente dall'elenco predefinito. Consulta [](#commands).
