## Tocco {#touch}

La sezione **Tocco** delle impostazioni di SandFly permette di scegliere come selezionare e attivare gli elementi mediante il tocco, quando bloccare il tocco e quali app ricevono direttamente i tocchi. I gesti sono descritti in [](#gestures), mentre la lettura mediante il tocco è descritta in [](#reading).

### Selezionare e attivare gli elementi {#touch-activation}

Per impostazione predefinita, quando tocchi un elemento, SandFly lo seleziona e lo legge; un doppio tocco in qualsiasi punto dello schermo attiva l'elemento selezionato. Le impostazioni di questa sezione modificano tale comportamento.

#### Ritardo di selezione {#touch-focus-delay}

**Tocco** > **Ritardo di selezione** stabilisce quanto tempo il dito deve rimanere su un elemento prima che SandFly lo selezioni e lo legga, da **Nessun ritardo** (0,01 secondi) a 2 secondi. Il valore predefinito è 0,1 secondi. Con un ritardo minore SandFly parla prima dopo il tocco. Se inizi a muovere il dito entro questo intervallo, il gesto viene comunque riconosciuto come scorrimento; con 0,05 secondi o meno, è sufficiente uno spostamento di 0,4 mm entro l'intervallo. Questi ritardi brevi non sono mai inferiori al tempo necessario al touchscreen per segnalare il movimento del dito durante uno scorrimento, che SandFly apprende dai gesti riconosciuti; su alcuni telefoni è di circa 0,05 secondi. Scegliendo un ritardo inferiore a 0,1 secondi, dopo un avviso vengono attivate le opzioni **Tocca una volta per attivare l'elemento** e **Doppio tocco dopo uno scorrimento**, poiché un tocco seleziona immediatamente l'elemento sotto il dito. Tornando a 0,1 secondi o più, vengono disattivate le opzioni attivate in questo modo, a meno che tu non le abbia modificate nel frattempo. Se disattivi nuovamente **Tocca una volta per attivare l'elemento**, un tocco si limita a selezionare l'elemento sotto il dito e due tocchi rapidi vengono interpretati come due tocchi distinti. Per attivare gli elementi occorre quindi un altro gesto, ad esempio un tocco in un angolo; sulla tastiera si applica il metodo di digitazione. Richiede Android 13 o successivo.

**Ritardo di selezione** è anche un controllo di lettura, disattivato per impostazione predefinita; vedi [](#commands).

#### Attivazione con un solo tocco {#touch-single-tap}

Attivando **Tocco** > **Tocca una volta per attivare l'elemento**, un singolo tocco sull'elemento selezionato lo attiva. L'opzione è disattivata per impostazione predefinita. Richiede l'esplorazione al tocco e non è disponibile sui televisori.

Con un **Ritardo di selezione** di 0,1 secondi o superiore, il tocco attende prima un secondo tocco per il **Tempo tra i tocchi con un dito**. Un tocco su un altro elemento lo seleziona e un doppio tocco in qualsiasi punto dello schermo esegue il comando del doppio tocco, come con **Tocca una volta per attivare l'elemento** disattivato.

Con un **Ritardo di selezione** inferiore, un singolo tocco sull'elemento selezionato o vicino a esso esegue il comando del doppio tocco quando sollevi il dito. Mantenendo fermo il dito nello stesso punto per il tempo previsto da Android per la pressione prolungata, viene eseguito il comando del doppio tocco e pressione. Un secondo tocco entro il **Tempo tra i tocchi con un dito** non produce alcun effetto, quindi un doppio tocco eseguito per abitudine attiva il comando una sola volta. Un tocco altrove viene annunciato quando sollevi il dito, senza attendere un secondo tocco, a meno che sia attivo **Doppio tocco dopo uno scorrimento**. Queste impostazioni valgono solo con un **Ritardo di selezione** inferiore a 0,1 secondi:

- **Distanza del tocco singolo**: distanza massima dall'elemento selezionato entro cui il tocco è valido: **Sull'elemento**, 0,5 cm, 1 cm, 1,5 cm o 2 cm. Il valore predefinito è 0,5 cm. Se un elemento occupa più della metà dello schermo, sono validi solo i tocchi sull'elemento stesso. Se tocchi un altro elemento entro tale distanza oppure un controllo contenuto nell'elemento selezionato, la selezione si sposta su ciò che hai appena toccato. L'opzione vale soltanto per un elemento che hai selezionato personalmente, non per uno selezionato da SandFly o dall'app, come il primo elemento di una nuova schermata, e solo finché rimane lo stesso elemento.
- **Tocco singolo solo entro il tempo tra i tocchi**: il tocco è valido solo se avviene entro il **Tempo tra i tocchi con un dito** dal tocco precedente; un tocco successivo seleziona l'elemento sotto il dito. Disattivato per impostazione predefinita.
- **Doppio tocco dopo uno scorrimento**: dopo che uno scorrimento o un comando ha selezionato un elemento, oppure uno scorrimento con un dito ha spostato la posizione al suo interno, ad esempio per parola o riga, un doppio tocco in qualsiasi punto esegue il relativo comando sull'elemento. Un tocco sull'elemento o lontano da esso attende quindi un eventuale secondo tocco prima di avviare l'esplorazione, perciò un singolo tocco non attiva l'elemento; un dito mantenuto fermo sull'elemento esegue comunque il comando del doppio tocco e pressione. Un dito mantenuto altrove avvia l'esplorazione solo quando supera la durata di un tocco, anche con un **Ritardo di selezione** inferiore. Questo comportamento termina quando tocchi un elemento. L'opzione è disattivata per impostazione predefinita e si attiva con un **Ritardo di selezione** inferiore a 0,1 secondi.
- **Smetti di attendere un doppio tocco dopo**: termina il comportamento di **Doppio tocco dopo uno scorrimento** dopo 1, 2, 3 o 5 secondi dallo scorrimento o dal comando, anche se non hai toccato alcun elemento. Il valore predefinito è **Disattivato**.

#### Solleva il dito per attivare {#touch-lift-to-activate}

Con questa modalità, sollevare il dito dopo aver toccato un elemento lo attiva, come avviene quando si digita un tasto della tastiera virtuale sollevando il dito. **Tocco** > **Solleva il dito per attivare** offre tre possibilità:

- **Disabilitato**: il valore predefinito.
- **Solo sulla barra di navigazione**: soltanto i pulsanti Indietro, Home e App recenti.
- **Schermo intero**: tutti gli elementi.

**Solleva il dito per attivare** è anche un controllo di lettura, disattivato per impostazione predefinita, che puoi modificare scorrendo verso l'alto o verso il basso; vedi [](#commands).

#### Annullare l'attivazione al sollevamento {#touch-lift-cancel}

Quando **Solleva il dito per attivare** è attivo, puoi sollevare il dito senza attivare l'elemento in due modi:

- Fai scivolare il dito oltre il bordo inferiore. Sollevandolo negli ultimi 3,5 mm dello schermo non viene attivato nulla, nemmeno i tasti della tastiera che vengono digitati al sollevamento. SandFly riproduce un suono e una vibrazione quando il dito raggiunge il bordo inferiore.
- Mantieni il dito sull'elemento. **Tocco** > **Tieni premuto per annullare** stabilisce la durata: **1 secondo**, **2 secondi**, **3 secondi** o **5 secondi**. Trascorso questo tempo sullo stesso elemento, sollevando il dito non viene attivato nulla e SandFly riproduce lo stesso suono e la stessa vibrazione. Il valore predefinito è **Disattivato**. I tasti della tastiera digitati al sollevamento mantengono il proprio comportamento di tocco e pressione.

#### Tocca per attivare {#touch-tap-to-activate}

Attivando **Tocco** > **Tocca per attivare**, un tocco rapido che termina prima che l'elemento sotto il dito venga selezionato attiva quell'elemento. Se il focus si è spostato negli ultimi 3 secondi, il tocco attende prima un secondo tocco, così un doppio tocco continua ad attivare l'elemento selezionato. Disattivato per impostazione predefinita.

#### Pulsanti della barra di navigazione {#touch-navigation-bar}

Attivando **Tocco** > **Tocca per attivare i pulsanti della barra di navigazione**, i tocchi sulla barra di navigazione vengono passati direttamente ad Android: un tocco singolo preme un pulsante e una pressione prolungata su Home equivale a tenerlo premuto. Disattivato per impostazione predefinita, richiede Android 11 o successivo. Quando è attivo, **Solleva il dito per attivare** non si applica alla barra di navigazione.

SandFly non legge i pulsanti mentre li tocchi, ma annuncia quello premuto con un tocco, ad esempio «Indietro» o «Home». Per disabilitare questo comportamento, disattiva **Tocco** > **Pronuncia i pulsanti della barra di navigazione**, attivo per impostazione predefinita.

#### Attiva con un tocco {#touch-activate-with-tap}

Alcuni controlli ignorano il comando di attivazione inviato da SandFly e reagiscono soltanto al contatto di un dito. Il comando **Attiva con un tocco**, non assegnato per impostazione predefinita, simula invece un tocco al centro dell'elemento selezionato. Assegnalo a un gesto o a una scorciatoia da tastiera; vedi [](#gestures). Uno script può fare lo stesso per determinati elementi ogni volta che vengono attivati; vedi [](#scripts). Entrambi richiedono Android 11 o successivo; altrimenti l'elemento viene attivato normalmente.

Per le app in cui l'attivazione di un elemento non produce alcun effetto, abilita l'app in **Tocco** > **Il doppio tocco tocca lo schermo**, oppure esegui nell'app il comando **Il doppio tocco tocca lo schermo in questa app**, non assegnato per impostazione predefinita. L'attivazione di un elemento in quell'app simula quindi un tocco. Se l'app attribuisce all'elemento una propria azione di attivazione con un nome, come Riproduci su un messaggio vocale di Telegram, viene utilizzata tale azione e il tocco viene simulato solo se l'app non la accetta. Il comando annuncia «Il doppio tocco tocca lo schermo: attivato» o «Il doppio tocco tocca lo schermo: disattivato», oppure «Nessuna app in primo piano» quando non ce ne sono. Anche questa funzione richiede Android 11 o successivo e non è disponibile su smartwatch o televisori.

#### Scorrere sull'elemento selezionato {#touch-swipe-on-item}

Questi comandi, nella categoria **Scorrimenti sull'elemento** e non assegnati per impostazione predefinita, inviano all'app uno scorrimento con un dito a partire dal centro dell'elemento selezionato:

- **Scorri verso l'alto sull'elemento**, **Scorri verso il basso sull'elemento**, **Scorri verso sinistra sull'elemento** e **Scorri verso destra sull'elemento** scorrono nella direzione indicata, ad esempio per rispondere a un messaggio facendolo scorrere.
- **Tieni premuto e scorri verso l'alto sull'elemento**, **Tieni premuto e scorri verso il basso sull'elemento**, **Tieni premuto e scorri verso sinistra sull'elemento** e **Tieni premuto e scorri verso destra sull'elemento** toccano l'elemento, mantengono il contatto per il tempo previsto da Android per la pressione prolungata e poi scorrono senza sollevare il dito. Ad esempio, seleziona il pulsante del messaggio vocale in WhatsApp ed esegui **Tieni premuto e scorri verso l'alto sull'elemento** per registrare senza dover mantenere premuto il pulsante.

**Scorri verso l'alto sullo schermo**, **Scorri verso il basso sullo schermo**, **Scorri verso sinistra sullo schermo** e **Scorri verso destra sullo schermo**, nella stessa categoria, inviano lo stesso gesto dal centro dell'area occupata dall'app, indipendentemente dal focus. Nelle app che mostrano un video alla volta, come TikTok, YouTube Shorts e Instagram Reels, **Scorri verso l'alto sullo schermo** e **Scorri verso il basso sullo schermo** passano al video successivo o precedente. Per utilizzare gli scorrimenti con un dito a questo scopo in una di queste app, assegnali in **Gesti** > **Gesti nelle app**; vedi [](#gestures-in-apps).

Lo scorrimento percorre metà della larghezza o dell'altezza dello schermo, oppure un terzo dopo una pressione prolungata, abbastanza rapidamente da essere interpretato dalle app come uno scorrimento veloce, e si arresta a 5 mm dai bordi. Nelle app video citate, **Scorri verso l'alto sull'elemento** e **Scorri verso il basso sull'elemento** cambiano video soltanto se il focus si trova su un elemento del video, come la descrizione, e non su una scheda delle barre dell'app. Per i comandi sull'elemento, SandFly annuncia «Nessun elemento attivo» quando non c'è alcun elemento con il focus e «Non disponibile» quando l'elemento si trova al bordo nella direzione dello scorrimento. Tutti questi comandi richiedono Android 11 o successivo.

#### Sintesi vocale durante il tocco {#touch-speech}

Per impostazione predefinita, toccare lo schermo interrompe la sintesi vocale. Per continuare ad ascoltarla finché il tocco non seleziona un elemento, disattiva **Voce** > **Interruzione della voce** > **Interrompi la voce quando tocchi lo schermo**. Con l'opzione disattivata, un gesto che esegue un comando interrompe comunque la lettura, tranne i comandi che regolano la voce o l'audio, come volume, velocità del parlato, tono, pausa o ripresa, e la selezione o regolazione di un controllo di lettura relativo alla voce o all'audio. Un doppio tocco interrompe la lettura quando il secondo tocco raggiunge lo schermo, prima che il gesto termini; lo stesso vale per il doppio tocco e pressione. Se al triplo tocco è assegnato un comando che regola la voce o l'audio, il doppio tocco interrompe la lettura solo al termine del gesto. Con **Tocco** > **Tocca una volta per attivare l'elemento** attivo e un **Ritardo di selezione** inferiore a 0,1 secondi, soltanto un doppio tocco dopo uno scorrimento interrompe la lettura in questo modo. L'interruzione al secondo tocco richiede Android 13 o successivo e **Impostazioni sviluppatore** > **Gestisci i gesti in SandFly**. Vedi [](#speech).

### Bloccare il tocco {#touch-lock}

Quando il tocco è bloccato, tocchi e gesti sullo schermo non producono alcun effetto e non raggiungono l'app. Continuano a funzionare i tasti, i comandi dei tasti del volume, i gesti sul sensore di impronte digitali, i tocchi sul retro e lo scuotimento. I comandi che simulano un tocco, come **Attiva con un tocco**, **Mantieni un tocco sull'elemento selezionato**, i comandi di scorrimento sull'elemento o sullo schermo e i tocchi delle macro, raggiungono comunque l'app. Il blocco del tocco richiede Android 13 o successivo e **Impostazioni sviluppatore** > **Gestisci i gesti in SandFly**.

Per bloccare o sbloccare il tocco, usa il comando **Blocca o sblocca il tocco**. SandFly annuncia «Tocco bloccato» o «Tocco sbloccato». Assegna il comando alla pressione di un tasto del volume, a una scorciatoia da tastiera o a un tocco sul retro, così da poter sbloccare il tocco senza utilizzare lo schermo. Vedi [](#buttons) e [](#gestures-back-tap). Premendo contemporaneamente entrambi i tasti del volume si sblocca sempre il tocco. Per usare entrambi i tasti anche per bloccarlo, in **Tasti del volume** assegna **Blocca o sblocca il tocco** a **Volume su e Volume giù insieme**. Vedi [](#buttons-commands).

**Tocco** > **Blocca il tocco automaticamente** permette di bloccarlo senza eseguire il comando:

- **Mai**: il valore predefinito.
- **Quando lo schermo si accende**: a ogni accensione dello schermo. Sblocca il tocco con il comando o con entrambi i tasti del volume.
- **Nella schermata di blocco**: fino allo sblocco del telefono.
- **Quando il sensore di prossimità è coperto**: mentre lo schermo è acceso e qualcosa copre il sensore di prossimità, ad esempio un orecchio o una tasca.
- **Quando il sensore di prossimità è coperto durante una chiamata**: mentre lo schermo è acceso e qualcosa copre il sensore di prossimità durante una chiamata a cui hai risposto, in composizione o in attesa. Il solo squillo di una chiamata in arrivo non blocca il tocco. Con questa opzione SandFly usa il sensore di prossimità solo durante le chiamate. È necessaria l'autorizzazione **Telefono**.

SandFly non annuncia nulla quando il tocco viene bloccato automaticamente.

**Tocco** > **Tocchi con il tocco bloccato** stabilisce il riscontro prodotto da un tocco sullo schermo bloccato: **Nessuno**, valore predefinito, **Suono** o **Vibrazione**.

Anche gli script possono bloccare il tocco per un massimo di 10 secondi; vedi [](#scripts).

### Toccare per spostare il focus {#touch-tap-to-move-focus}

Quando il tocco per spostare il focus è attivo, un tocco con un dito in qualsiasi punto dello schermo esegue il comando dello scorrimento verso destra con un dito, ad esempio **Elemento successivo**. Dopo uno scorrimento verso sinistra con un dito, i tocchi eseguono il comando di quello scorrimento, ad esempio **Elemento precedente**, fino al successivo scorrimento verso destra con un dito. Il tocco sposta il focus una volta trascorso il tempo di attesa del secondo tocco, così un doppio tocco continua a eseguire il proprio comando. Se tieni un dito appoggiato sullo schermo o lo muovi sulla superficie, il focus continua a spostarsi sugli elementi sotto il dito. Sulla tastiera i tocchi continuano a digitare o selezionare i tasti come di consueto.

Per attivare o disattivare la funzione, usa il comando **Attiva o disattiva tocco per spostare il focus**, nella categoria **SandFly**. Per impostazione predefinita il comando non è associato a un gesto. SandFly annuncia «Tocco per spostare il focus attivato» o «Tocco per spostare il focus disattivato». Mentre la funzione è attiva, **Tocca una volta per attivare l'elemento** e **Tocca per attivare** non si applicano. La funzione è disattivata a ogni avvio di SandFly. Richiede Android 13 o successivo e **Impostazioni sviluppatore** > **Gestisci i gesti in SandFly**.

### Disattivare l'esplorazione al tocco {#touch-explore-by-touch-off}

Il comando **Attiva o disattiva Esplora al tocco**, nella categoria **SandFly**, disattiva l'esplorazione al tocco senza chiedere conferma e permette di riattivarla. Mentre è disattivata, SandFly continua a parlare, i tocchi raggiungono le app come se non fosse attivo alcuno screen reader e i gesti sul touchscreen non producono alcun effetto. Continuano a funzionare i tasti, i comandi dei tasti del volume, i gesti sul sensore di impronte digitali, i tocchi sul retro e lo scuotimento; assegna quindi il comando alla pressione di un tasto del volume o a una scorciatoia da tastiera per poter riattivare l'esplorazione al tocco; vedi [](#buttons). L'esplorazione al tocco si riattiva quando disattivi e riattivi SandFly. L'impostazione **Esplora al tocco** in **Impostazioni sviluppatore** non cambia. Il comando non è disponibile su smartwatch o televisori.

### Tocco diretto {#touch-direct-touch}

Alcune app, come i giochi audio, devono ricevere i tocchi così come vengono eseguiti, ma l'esplorazione al tocco intercetta prima i tocchi e gli scorrimenti. Con il tocco diretto, SandFly passa i tocchi direttamente alle app che scegli, rimanendo attivo e continuando a parlare. Il tocco diretto richiede Android 11 o successivo e non è disponibile su smartwatch o televisori.

#### Attivare il tocco diretto per un'app {#touch-direct-touch-apps}

1. Vai in **Tocco** > **Tocco diretto**.
2. In **App**, attiva ciascuna app che deve ricevere il tocco diretto.

Quando un'app che hai scelto passa in primo piano, SandFly annuncia «Tocco diretto attivato» e, quando riprende a gestire i tocchi, «Tocco diretto disattivato».

La schermata **Tocco diretto** contiene:

- **Tocco diretto**: attiva o disattiva la funzione per tutte le app. Attivo per impostazione predefinita.
- **Annuncia quando cambia il tocco diretto**: attivo per impostazione predefinita.
- **Vibra quando cambia il tocco diretto**: disattivato per impostazione predefinita.
- **Esegui il backup delle impostazioni** e **Ripristina le impostazioni**: salvano le impostazioni del tocco diretto in un file e permettono di ricaricarle, ad esempio su un altro dispositivo.
- **App**: le app e le tastiere virtuali, ciascuna con una casella di controllo.

**Cerca app**, in cima alla schermata, sostituisce l'elenco della schermata con le app il cui nome inizia con il testo digitato o contiene una parola successiva che inizia con quel testo. La ricerca trova anche le parti di parola che iniziano con una maiuscola, come «Tube» in «YouTube». Ogni risultato mantiene la sua casella di controllo e le sue azioni.

Il comando **Attiva o disattiva il tocco diretto per questa app** aggiunge all'elenco o rimuove l'app in primo piano e attiva **Tocco diretto** quando abilita un'app. Assegnalo alla pressione di un tasto del volume, così una persona vedente può utilizzare un'app che non funziona con SandFly mentre questo continua a parlare, e tu puoi disattivare il tocco diretto senza toccare lo schermo. Se in primo piano si trova SandFly o il pannello delle notifiche, SandFly annuncia «Nessuna app per il tocco diretto».

Per disattivare e riattivare il tocco diretto senza uscire dall'app, aggiungi il riquadro **Tocco diretto** alle impostazioni rapide.

#### Quando SandFly riprende a gestire il tocco {#touch-direct-touch-return}

SandFly riprende a gestire il tocco quando si apre una finestra di dialogo, un'altra app passa in primo piano, il pannello delle notifiche o le impostazioni rapide coprono almeno metà dello schermo, viene selezionato un campo di testo oppure lo schermo si spegne. Quando queste condizioni cessano, il tocco torna all'app. La tastiera virtuale rimane sempre sotto il controllo di SandFly, quindi puoi esplorarla mentre il resto dello schermo utilizza il tocco diretto.

#### Digitazione diretta {#touch-direct-typing}

Per un'app che disegna la propria tastiera, attiva la digitazione diretta: nell'elenco **App**, apri le azioni dell'app e scegli **Attiva la digitazione diretta**. Anche l'area della tastiera riceve quindi il tocco diretto e nell'elenco l'app riporta «Digitazione diretta attivata». **Disattiva la digitazione diretta** disabilita la funzione.

#### Tastiere dotate di sintesi vocale {#touch-direct-touch-keyboards}

Una tastiera che parla autonomamente, come un'app per la digitazione braille, deve ricevere i tocchi in tutte le app. Attivala nell'elenco **App**. Quando è visibile, i tocchi sulla tastiera le vengono passati direttamente in qualsiasi app, mentre il resto dello schermo rimane sotto il controllo di SandFly. Una tastiera che disegna i propri tasti in una sovrapposizione di accessibilità e dispone di un proprio servizio di accessibilità attivo mantiene l'area di tocco che ha impostato, senza dover essere presente nell'elenco.

#### App che scelgono dove ricevere il tocco diretto {#touch-direct-touch-areas}

Un'app può dichiarare di aver bisogno del tocco diretto. SandFly la abilita la prima volta che passa in primo piano; puoi disabilitarla nell'elenco **App**. Un'app può anche ricevere il tocco diretto soltanto in alcune aree, ad esempio il tabellone di un gioco, lasciando attiva l'esplorazione al tocco nel resto dello schermo, e può interrompere autonomamente il tocco diretto. Queste app funzionano in questo modo solo se sono abilitate nell'elenco **App**. Per gli sviluppatori, l'interfaccia è descritta in [](#api-direct-touch).

### Griglia dello schermo {#touch-screen-grid}

Alcune app, come i giochi, disegnano i propri controlli in un modo che SandFly non riesce a leggere, quindi l'esplorazione al tocco non trova nulla. La griglia divide lo schermo in celle che puoi esplorare e toccare, e permette di salvare punti con un nome per ciascuna schermata di un'app. Richiede Android 11 o successivo e non è disponibile su smartwatch o televisori.

#### Utilizzare la griglia {#touch-screen-grid-use}

1. Assegna il comando **Griglia dello schermo**, nella categoria **Attivazione**, a un gesto, a una scorciatoia da tastiera o alla pressione di un tasto del volume. Per impostazione predefinita non è assegnato. Vedi [](#commands-assign).
2. Apri l'app ed esegui **Griglia dello schermo**. SandFly annuncia «Griglia dello schermo» e sposta il focus sulla prima cella.

- Ogni cella viene annunciata con la relativa riga e colonna, ad esempio «Riga 3, colonna 2», seguite dai nomi dei punti salvati al suo interno. Esplora mediante il tocco oppure scorri per spostarti di cella in cella, da sinistra a destra e dall'alto in basso.
- Tocca due volte una cella per chiudere la griglia e simulare un tocco al centro della cella, così da poter esplorare ciò che l'app mostra successivamente.
- Per salvare una cella come punto dello schermo, selezionala, apri il menu SandFly e scegli **Assegna un nome a questo punto**. Inserisci un nome e scegli **OK**. SandFly salva il centro della cella per la schermata dell'app sottostante. Se il centro della cella corrisponde già a un punto salvato, il nome esistente viene inserito nel campo e quello nuovo lo sostituisce. **Assegna un nome a questo punto** compare nel menu SandFly soltanto quando è selezionata una cella della griglia. È anche un comando della categoria **Attivazione**.
- Per chiudere la griglia, usa il gesto **Indietro**, premi Indietro o Esc, oppure esegui nuovamente **Griglia dello schermo**. SandFly annuncia «Griglia dello schermo chiusa».

La griglia copre l'intero schermo, comprese la barra di stato e quella di navigazione. Disegna soltanto sottili linee semitrasparenti tra le celle, così l'app rimane visibile e una persona vedente può indicarti in quale cella si trova un controllo. Le righe, le colonne e i nomi dei punti vengono annunciati, non visualizzati. La griglia si chiude quando un'altra app passa in primo piano, lo schermo si spegne, inizia una chiamata oppure SandFly viene sospeso o disattivato.

Quando è visibile la tastiera virtuale, **Griglia dello schermo** la nasconde prima di aprire la griglia e **Punti salvati** la nasconde prima del tocco, come fa il comando Indietro. Un'app può spostare i propri controlli mentre la tastiera è visibile, quindi i punti vengono salvati e toccati con la tastiera nascosta. Una finestra della tastiera di altezza inferiore a un sesto dello schermo, come una barra degli strumenti mostrata con una tastiera fisica, rimane visibile.

#### Toccare un punto salvato {#touch-screen-grid-tap-point}

Il comando **Punti salvati**, nella categoria **Attivazione**, apre un menu dei punti salvati per la schermata in primo piano. Scegli un punto per simulare un tocco in quella posizione; SandFly annuncia «Toccato» e il nome del punto, ad esempio «Toccato Riproduci». Mentre la griglia è aperta, il menu contiene i punti della schermata sottostante e scegliendone uno la griglia si chiude prima del tocco. Se l'app non contiene punti, SandFly annuncia «Nessun punto salvato in questa app»; se non ce ne sono nella schermata, «Nessun punto salvato».

Ogni schermata di un'app, ad esempio quella principale e quella di una chat, ha i propri punti. Un punto salvato quando SandFly non conosce la schermata, ad esempio in un'app aperta prima dell'avvio di SandFly, compare in tutte le schermate dell'app, tranne quando nella stessa posizione è presente un punto specifico della schermata. Un'app che mostra tutte le proprie schermate in un'unica finestra, come molti giochi, dispone di un unico insieme di punti.

La posizione di un punto viene memorizzata in proporzione alla larghezza e all'altezza dello schermo, così rimane nella stessa posizione relativa quando lo schermo ruota o il telefono pieghevole viene aperto. Un'app che dispone diversamente i controlli su uno schermo di forma diversa richiede punti specifici per quella forma.

Per toccare un punto da una macro, aggiungi un passaggio **Tocca in una posizione** con la posizione indicata per il punto in **Punti salvati**. Vedi [](#macros-steps).

#### Impostazioni della griglia {#touch-screen-grid-settings}

Vai in **Griglia dello schermo** nelle impostazioni di SandFly:

- **Colonne**: da 2 a 10. Il valore predefinito è 4.
- **Righe**: da 2 a 20. Il valore predefinito è 8.
- **Punti salvati**: i punti salvati di ciascuna app. Vedi [](#touch-screen-grid-saved-points).

#### Gestire i punti salvati {#touch-screen-grid-saved-points}

**Griglia dello schermo** > **Punti salvati** elenca i punti sotto il nome di ciascuna app: prima quelli comuni a tutte le schermate, poi quelli specifici di ciascuna schermata. Ogni punto riporta il proprio nome, quello della schermata e la posizione in pixel, ad esempio «Principale, Tocca a 540, 1200». Tocca due volte un punto e scegli **Rinomina** o **Elimina**. Entrambe le opzioni sono disponibili anche nelle **Azioni** di ciascun punto.

Ogni app conserva fino a 100 punti complessivi, considerando tutte le sue schermate, e vengono conservati i punti di un massimo di 200 app; viene rimossa per prima l'app alla quale è stato aggiunto un punto meno recentemente. I punti salvati sono inclusi nei backup delle impostazioni e non vengono modificati dai profili delle impostazioni.

### Correggere l'esplorazione al tocco bloccata {#touch-stuck}

Su alcuni telefoni, dopo un tocco con più dita, Android può interrompere l'esplorazione al tocco per tutti gli screen reader fino al riavvio del telefono. Gli scorrimenti e i tocchi continuano a funzionare, ma spostando un dito sullo schermo non viene letto nulla.

**Tocco** > **Correggi l'esplorazione al tocco bloccata**, attivo per impostazione predefinita, rileva il problema quando i tocchi di esplorazione non trovano alcun elemento. Per risolverlo, SandFly necessita dell'autorizzazione DUMP:

- Con Shizuku in esecuzione, SandFly ottiene l'autorizzazione all'avvio e quando attivi l'impostazione; la prima volta Shizuku mostra una richiesta di autorizzazione per SandFly. Vedi [](#updates).
- Senza Shizuku, concedi l'autorizzazione una sola volta tramite adb. Finché manca l'autorizzazione, l'impostazione mostra il comando e la relativa azione **Copia comando** permette di copiarlo:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Con l'autorizzazione, SandFly annuncia «Correzione dell'esplorazione tattile», termina i tocchi che Android considera ancora in corso e annuncia «Risolto il problema relativo all'esplorazione tramite tocco». Un tocco durante il ripristino viene passato direttamente all'app. Questo funziona sui telefoni che riportano tali tocchi in `dumpsys input`, come quelli Samsung.

Senza l'autorizzazione, o su altri telefoni, SandFly può soltanto segnalare che l'esplorazione al tocco potrebbe essere bloccata e che occorre riavviare il telefono. Anche esplorando un'area priva di contenuti leggibili, come un gioco, non viene trovato alcun elemento, quindi l'avviso potrebbe essere errato; viene comunque emesso al massimo una volta ogni 10 minuti.

Quando lo schermo si spegne durante un tocco, Android può continuare a considerare appoggiate le dita che sono state sollevate. In questo caso funziona soltanto l'esplorazione al tocco: i gesti e i doppi tocchi non producono alcun effetto. SandFly rileva il problema quando lo schermo si spegne durante un tocco o quando due tocchi consecutivi terminano con l'esplorazione al tocco, e disattiva e riattiva l'esplorazione al tocco. Un tocco che termina perché viene appoggiato il dito successivo, come durante la digitazione rapida, non viene conteggiato. Questo comportamento non dipende da **Correggi l'esplorazione al tocco bloccata** né dall'autorizzazione DUMP.

### Ripristinare tutte le impostazioni del ritardo {#touch-reset-delays}

**Tocco** > **Ripristina tutte le impostazioni del ritardo** riporta le seguenti impostazioni ai valori predefiniti, dopo la finestra di dialogo **Ripristinare le impostazioni del ritardo?**:

- **Tocco** > **Tocca una volta per attivare l'elemento** e **Ritardo di selezione**.
- **Display** > **Disattiva le animazioni**.
- **Digitazione** > **Metodo di digitazione**, **Ritardo di tocco e pressione durante la digitazione**, **Ritardo di selezione della digitazione** e **Annuncia i tasti della tastiera più velocemente**.
- **Navigazione** > **Pronuncia gli elementi prima che compaiano scorrendo**.
- La visualizzazione dei controlli di lettura **Ritardo di selezione** e **Ritardo di selezione della digitazione**.

Vedi [](#typing) per le impostazioni di digitazione.
