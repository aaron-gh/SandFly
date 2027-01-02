## Tastiere fisiche {#keyboards}

Puoi usare SandFly con una tastiera Bluetooth o USB oppure con la tastiera integrata di un telefono con tastiera. SandFly esegue comandi tramite scorciatoie da tastiera, si sposta con le frecce e con singole lettere nelle mappe che lo prevedono e può lasciare i tasti all'app che stai usando. Questo capitolo descrive **Scorciatoie da tastiera** nelle impostazioni di SandFly e le impostazioni della tastiera fisica in **Digitazione**. Per la scorciatoia predefinita di ciascun comando, consulta [](#appendix-keyboard-shortcuts).

Per imparare le scorciatoie da tastiera passo dopo passo, usa il tutorial della tastiera. Consulta [](#getting-started).

### Il tasto SandFly {#keyboards-sandfly-key}

La maggior parte delle scorciatoie da tastiera usa il tasto SandFly insieme ad altri tasti, per esempio tasto SandFly + Right Arrow per passare all'elemento successivo. Il tasto SandFly è un tasto o una coppia di tasti da tenere premuti insieme e lo puoi scegliere per ogni mappa. A seconda della mappa, puoi scegliere tra questi tasti:

- **Meta**: il tasto Windows, accanto al tasto Alt sinistro. Sulle tastiere Apple corrisponde al tasto Command.
- **Alt**
- **Ctrl + Alt**: tieni premuti entrambi i tasti.
- **Ctrl + Meta**: tieni premuti entrambi i tasti.
- **Ctrl**
- **Insert**: sulla maggior parte delle tastiere, è nel gruppo di sei tasti sopra le frecce.
- **Numpad Insert**: il tasto 0 del tastierino numerico, con Num Lock disattivato.
- **Sym**, **Right Alt**, **Right Shift** e **Fn**: tasti dei telefoni con tastiera. Consulta [](#keyboards-phones).

Android non tratta Insert, Numpad Insert, Sym, Right Alt, Right Shift e Fn come modificatori. SandFly li intercetta mentre sono premuti e non arrivano alle app.

Se Meta è il tasto SandFly, premendo Meta da solo una volta apri l'elenco di tutte le app, come in Android. Se premi due volte rapidamente il tasto SandFly, attivi o disattivi la modalità navigazione nelle mappe che usano questa scorciatoia. Consulta [](#keyboards-browse-mode).

Per scegliere il tasto SandFly, consulta [](#keyboards-choose-sandfly-key).

### Mappe dei tasti {#keyboards-keymaps}

Una mappa dei tasti è un insieme di scorciatoie da tastiera. SandFly offre queste mappe:

- **Mappa dei tasti SandFly**: è la mappa predefinita. Il suo tasto SandFly è Meta, Insert o Numpad Insert. Meta è il tasto predefinito.
- **Mappa dei tasti VoiceOver**: usa i comandi da tastiera di VoiceOver su iPhone, con il tasto SandFly al posto del tasto VO. Il suo tasto SandFly è Ctrl + Alt, Insert o Numpad Insert. Ctrl + Alt è la combinazione predefinita. Meta prende il posto di Command. In modalità navigazione, i tasti singoli si spostano come in Navigazione veloce con un solo tasto di VoiceOver.
- **Mappa dei tasti NVDA**: usa il layout di NVDA per portatili, che non richiede un tastierino numerico, con il tasto SandFly al posto del tasto NVDA. Il suo tasto SandFly è Insert, Numpad Insert o Meta. Insert è il tasto predefinito.
- **Mappa dei tasti JAWS**: usa le combinazioni di JAWS per computer fissi e i tasti del layout per portatili per clic e cursori, con il tasto SandFly al posto del tasto JAWS. Il suo tasto SandFly è Insert, Numpad Insert o Meta. Insert è il tasto predefinito.
- **Mappa dei tasti Orca**: usa il layout di Orca per portatili, con il tasto SandFly come modificatore di Orca. Il suo tasto SandFly è Insert, Numpad Insert, Meta o Alt. Insert è il tasto predefinito.
- **Mappa dei tasti per telefoni con tastiera**, **Mappa a tasto singolo per telefoni con tastiera** e **Mappa a una mano per telefoni con tastiera**: per i telefoni con una tastiera integrata priva di Ctrl, Meta e frecce. Consulta [](#keyboards-phones).
- **Mappa dei tasti BlackBerry**: usa tasti simili a quelli dello screen reader di BlackBerry 10 sui telefoni con tastiera. Su questi telefoni, la modalità BlackBerry sceglie questa mappa. Consulta [](#keyboards-phones) e [](#profiles-blackberry-mode).
- Le mappe che crei tu. Consulta [](#keyboards-custom-keymaps).

Nelle mappe NVDA, JAWS e Orca, le frecce e Tab permettono di spostarti senza il tasto SandFly, come su un computer. Consulta [](#keyboards-desktop). Il funzionamento dei tasti si imposta in **Comportamento della mappa dei tasti**, una sezione presente in ogni mappa. Consulta [](#keyboards-keymap-behavior).

Su un telefono con tastiera, la mappa predefinita è quella per telefoni con tastiera. Al primo avvio su quel telefono, SandFly passa una sola volta dalla mappa SandFly a quella per telefoni con tastiera.

#### Scegliere una mappa dei tasti {#keyboards-choose-keymap}

1. Nelle impostazioni di SandFly, apri **Scorciatoie da tastiera**.
2. Seleziona **Scegli una mappa dei tasti**.
3. Scegli una mappa dei tasti.

SandFly annuncia la mappa appena attivata. Ogni mappa conserva le sue scorciatoie, il suo tasto SandFly, le sue impostazioni di **Comportamento della mappa dei tasti** e le sue impostazioni di navigazione con le frecce. Se cambi mappa, le impostazioni delle altre mappe restano come le hai lasciate.

#### Scegliere il tasto SandFly {#keyboards-choose-sandfly-key}

1. Nelle impostazioni di SandFly, apri **Scorciatoie da tastiera**.
2. Seleziona **Scegli il tasto SandFly**.
3. Scegli un tasto.

**Scegli il tasto SandFly** imposta il tasto SandFly della mappa in uso. Elenca solo i tasti che mantengono utilizzabili tutte le scorciatoie predefinite della mappa. Una mappa che crei tu offre tutti i tasti SandFly. Ogni scorciatoia predefinita conserva la propria combinazione, sostituendo il vecchio tasto SandFly con quello nuovo. Le scorciatoie che hai modificato sono conservate separatamente per ogni tasto SandFly della mappa.

#### Mappe dei tasti personalizzate {#keyboards-custom-keymaps}

Puoi creare le tue mappe dei tasti. Una nuova mappa parte da una copia della mappa in uso, con le sue scorciatoie, il suo tasto SandFly e le sue impostazioni di **Comportamento della mappa dei tasti**, per esempio lo spostamento con le frecce come nella mappa NVDA.

Per creare una mappa:

1. Scegli la mappa da copiare. Consulta [](#keyboards-choose-keymap).
2. In **Scorciatoie da tastiera**, seleziona **Nuova mappa dei tasti**.
3. Inserisci un nome o lascia vuoto il campo per usare il nome proposto, per esempio «Copia di Mappa dei tasti NVDA».
4. Seleziona **OK**.

A questo punto la nuova mappa è in uso. In una mappa copiata da quella di SandFly o VoiceOver, **Tasti senza il tasto SandFly** è impostato su **Fuori dai campi di testo in modifica**. Le scorciatoie senza il tasto SandFly funzionano ovunque tranne in un campo di testo in modifica, dove i tasti vanno al campo. Le scorciatoie di questo tipo con Ctrl o Alt funzionano anche nei campi di testo. I modificatori premuti da soli vanno all'app, eccetto Ctrl. Consulta [](#keyboards-ctrl-in-apps).

Mentre usi una mappa creata da te, **Scorciatoie da tastiera** contiene anche:

- **Rinomina la mappa dei tasti**: cambia il nome della mappa.
- **Elimina la mappa dei tasti**: elimina la mappa dopo che confermi. SandFly passa alla mappa predefinita.

#### Esportare e importare mappe dei tasti {#keyboards-keymap-files}

- **Esporta in file**: salva in un file a tua scelta la mappa in uso, le sue scorciatoie e il tasto SandFly.
- **Importa da file**: aggiunge una mappa da un file.
- **Carica nella directory di SandFly**: carica la mappa in uso e le macro eseguite dalle sue scorciatoie.
- **Directory di SandFly**: elenca le mappe dei tasti caricate dagli utenti di SandFly.

Queste opzioni non sono disponibili sugli smartwatch. Per caricare e installare mappe, consulta [](#profiles-item-directory). Per il formato del file, consulta [](#api-item-files).

#### Ripristinare una mappa dei tasti {#keyboards-reset-keymap}

**Reimposta la mappa dei tasti** ripristina i tasti predefiniti per ogni scorciatoia della mappa in uso, i comandi predefiniti delle frecce e il valore **Predefinito** per ogni impostazione in **Comportamento della mappa dei tasti**. SandFly chiede prima conferma. Il ripristino è irreversibile.

### La schermata Scorciatoie da tastiera {#keyboards-settings}

Nelle impostazioni di SandFly, **Scorciatoie da tastiera** contiene:

- **Cerca**: un campo che resta in alto mentre scorri l'elenco. Mentre digiti, sostituisce l'elenco della schermata con i comandi e i tasti freccia che contengono nei nomi o nelle combinazioni tutte le parole digitate. SandFly annuncia quante corrispondenze ha trovato. Selezionane una per aprire la relativa scorciatoia. Svuota il campo per vedere di nuovo l'elenco della schermata. Consulta [](#getting-started-search).
- **Mappa dei tasti**: **Scegli una mappa dei tasti**, **Scegli il tasto SandFly**, **Reimposta la mappa dei tasti**, **Visualizza le scorciatoie da tastiera di sistema**, **Nuova mappa dei tasti**, **Esporta in file**, **Carica nella directory di SandFly**, **Directory di SandFly**, **Importa da file** e, per le mappe che hai creato, **Rinomina la mappa dei tasti** e **Elimina la mappa dei tasti**. **Visualizza le scorciatoie da tastiera di sistema** apre l'elenco delle scorciatoie da tastiera di Android e dell'app in uso.
- **Scorciatoie da tastiera nelle app**: scorciatoie che eseguono altri comandi in una singola app. Consulta [](#keyboards-app-shortcuts).
- **Ctrl nelle app**: le app che ricevono Ctrl. Consulta [](#keyboards-ctrl-in-apps).
- **Input da tastiera alle app**: le app che chiedono di ricevere i tasti. Consulta [](#keyboards-apps-take-keys).
- **Pratica con la tastiera**: attiva la pratica con la tastiera. Consulta [](#keyboards-practice).
- **Comportamento della mappa dei tasti**: come funzionano i tasti nella mappa in uso, più **Predefiniti per tutte le mappe dei tasti**. Consulta [](#keyboards-keymap-behavior).
- **Navigazione con i tasti freccia**: l'interruttore e il comando di ogni tasto freccia. Consulta [](#keyboards-arrow-keys).
- **Ricerca rapida**: **Tasto di ricerca rapida** e **Navigazione circolare**. Consulta [](#keyboards-fast-search).
- I comandi per categoria, ciascuno con la propria scorciatoia. Puoi aprire e chiudere ogni categoria. I comandi con una scorciatoia che funziona solo in modalità navigazione riportano «in modalità navigazione» dopo il nome, per esempio «Vai all'intestazione successiva in modalità navigazione».

Puoi cambiare le scorciatoie e ripristinare la mappa dei tasti solo mentre SandFly è attivo.

Puoi anche vedere e cambiare la scorciatoia di un comando dalla sua schermata in **Comandi**. Consulta [](#commands).

### Comportamento della mappa dei tasti {#keyboards-keymap-behavior}

Tutte le mappe dei tasti, integrate o create da te, hanno le stesse impostazioni in **Scorciatoie da tastiera** > **Comportamento della mappa dei tasti**. Le impostazioni si applicano alla mappa in uso:

- **Inizia la modifica dei campi di testo**: stabilisce quando un campo di testo raggiunto con la tastiera riceve il testo digitato e le frecce. Consulta [](#keyboards-text-field-editing).
- **Tasti senza il tasto SandFly**: stabilisce dove funzionano le scorciatoie premute senza il tasto SandFly.
  - **Solo in modalità navigazione**: come nelle mappe SandFly e VoiceOver.
  - **Fuori dai campi di testo in modifica**: in qualsiasi punto eccetto un campo di testo in modifica. Le scorciatoie con Ctrl o Alt funzionano anche nei campi di testo. Come nelle mappe copiate da quelle di SandFly e VoiceOver.
  - **Navigazione desktop**: come nelle mappe NVDA, JAWS e Orca. Consulta [](#keyboards-desktop).
  - **Tasti dei telefoni con tastiera**: come nelle mappe per telefoni con tastiera e nella mappa BlackBerry. Consulta [](#keyboards-phones).
- **Scorciatoie di due tasti in sequenza**: stabilisce se tasto SandFly + R o + O avvia una scorciatoia di due tasti. Consulta [](#keyboards-sequences). L'opzione è attiva nelle mappe SandFly e VoiceOver. Quando la attivi in una mappa dove tasto SandFly + R o + O è già assegnato, SandFly nomina i comandi che perdono quei tasti e chiede conferma.
- **Doppie pressioni e tasti tenuti premuti**: permette di usare come scorciatoie tasti premuti due volte, tasti tenuti premuti e modificatori premuti da soli. Consulta [](#keyboards-presses). L'opzione è attiva nelle mappe per telefoni con tastiera e nella mappa BlackBerry.
- **Predefiniti per tutte le mappe dei tasti**: le stesse impostazioni, i cui valori valgono per ogni mappa impostata su **Predefinito**.

Ogni impostazione di una mappa è su **Predefinito** finché non scegli un valore. **Predefinito** usa il valore scelto in **Predefiniti per tutte le mappe dei tasti**. Se qui hai scelto **Predefinito di ogni mappa dei tasti**, ogni mappa mantiene il proprio valore iniziale, indicato dopo **Predefinito**, per esempio «Predefinito (Al raggiungimento)». Per esempio, per iniziare la modifica dei campi di testo all'attivazione in tutte le mappe, imposta **Predefiniti per tutte le mappe dei tasti** > **Inizia la modifica dei campi di testo** su **All'attivazione**. Le mappe per le quali hai scelto un valore specifico lo mantengono.

In ogni mappa, una scorciatoia può usare qualsiasi tasto, con o senza il tasto SandFly. **Tasti senza il tasto SandFly** stabilisce dove funzionano le scorciatoie che non lo usano.

#### Iniziare a modificare i campi di testo {#keyboards-text-field-editing}

**Inizia la modifica dei campi di testo** ha questi valori:

- **Al raggiungimento**: quando sposti il focus di SandFly su un campo di testo con la tastiera, il campo riceve il focus di input, così puoi digitare subito e le frecce vanno al campo. Nei contenuti web, la modalità navigazione si disattiva mentre **Navigazione** > **Modalità navigazione intelligente** è attiva. È il valore predefinito delle mappe SandFly, VoiceOver, NVDA, JAWS e Orca. Mentre è attiva la navigazione con i tasti freccia, si comporta come **All'attivazione**.
- **Con Tab o attivazione**: le frecce, le lettere della modalità navigazione, come E per il prossimo campo di modifica, e gli altri comandi di spostamento leggono il campo senza dargli il focus di input e permettono di proseguire oltre il campo. Quando Tab e Shift + Tab sono scorciatoie, assegnano il focus di input al campo di testo che raggiungono e ne avviano la modifica, come in NVDA. È il valore predefinito di una mappa in cui Right Arrow o Left Arrow da soli, senza il tasto SandFly, portano all'elemento successivo o precedente.
- **All'attivazione**: i comandi di spostamento, inclusi Tab e Shift + Tab, leggono i campi di testo e permettono di proseguire oltre. È il valore predefinito delle mappe per telefoni con tastiera e della mappa BlackBerry.

Con **Con Tab o attivazione** e **All'attivazione**:

- Quando il focus di SandFly raggiunge un campo di testo, SandFly lo legge e le frecce e le lettere permettono di proseguire oltre, anche se l'app aveva già dato al campo il focus di input.
- Premendo Enter o eseguendo **Attiva** su quel campo, inizi a modificarlo e disattivi la modalità navigazione. Puoi iniziare a modificarlo anche digitando.
- Nei contenuti web, Escape dentro un campo che stai modificando termina la modifica. La modalità navigazione si attiva, il focus di SandFly resta sul campo e i tasti permettono di spostarti da lì. Se il campo mostra un elenco, per esempio di suggerimenti, il primo Escape viene passato alla pagina, che chiude l'elenco. Il successivo Escape termina la modifica.

Dove Tab e Shift + Tab sono scorciatoie, come in **Navigazione desktop**, partono dal focus di SandFly se il focus di input è altrove. Nei contenuti web, se entrambi i focus sono sullo stesso elemento, Tab e Shift + Tab vanno alla pagina, che sposta il focus di input secondo il proprio ordine di tabulazione. Dopo l'ultimo elemento di una pagina web, Tab passa ai controlli del browser e poi torna all'inizio della pagina. Se esci da un campo di testo con Tab e **Modalità navigazione intelligente** è attiva, la modalità navigazione si riattiva al successivo elemento nei contenuti web. Se Tab non è una scorciatoia, va all'app, che sposta il focus di input. Se raggiunge un campo di testo, inizia a modificarlo.

I controlli in cui i tasti servono a spostarsi al loro interno, come un cursore di regolazione e, nei contenuti web, un gruppo di pulsanti di opzione, un elenco di schede, una casella di riepilogo, un menu, un albero, una griglia, una casella combinata o un pulsante di incremento e decremento, ricevono le frecce, Home, End, Page Up e Page Down mentre interagisci con loro. Ciò avviene dopo che li attivi con Enter, Space o **Attiva** oppure quando li raggiungi con Tab nelle mappe in cui Tab avvia la modifica dei campi di testo. Quando il focus di SandFly lascia il controllo, l'interazione termina. Nei contenuti web puoi terminare l'interazione anche con Escape, che attiva la modalità navigazione. Se il controllo è espanso, come nel caso di una casella combinata aperta, Escape va alla pagina.

### Cambiare una scorciatoia da tastiera {#keyboards-change-shortcut}

1. Nelle impostazioni di SandFly, apri **Scorciatoie da tastiera**.
2. Apri la categoria del comando oppure digita il suo nome nel campo **Cerca**.
3. Seleziona il comando.
4. Premi i nuovi tasti.
5. Premi Enter o seleziona **Salva**.

Nella finestra di dialogo:

- Backspace cancella la scorciatoia e lascia il comando senza assegnazione. **Cancella** fa lo stesso.
- Ctrl + Backspace ripristina la scorciatoia predefinita nelle mappe in cui **Scorciatoie di due tasti in sequenza** è attiva.
- Escape o **Annulla** chiude la finestra senza modifiche.
- **Registra Invio, Backspace ed Esc** è disattivata ogni volta che apri la finestra. Quando la attivi, questi tasti vengono registrati come parte della scorciatoia, da soli o con altri tasti, per esempio Enter da solo in una mappa che hai creato oppure Ctrl + Backspace. Per eseguire le azioni della finestra, seleziona **Salva**, **Cancella** o **Annulla**, oppure premi Back per chiuderla.

Se i tasti sono già assegnati a un altro comando, SandFly mostra «Azione attualmente assegnata a» seguito dal nome di quel comando. Quando salvi, la finestra **Tasto già utilizzato** chiede se vuoi togliere i tasti a quel comando. Seleziona **OK** per assegnarli al comando che stai modificando.

Anche due pressioni del tasto SandFly possono essere la scorciatoia di **Attiva o disattiva modalità navigazione**. Premilo due volte entro mezzo secondo. Le combinazioni Ctrl + Alt e Ctrl + Meta non si possono usare con la doppia pressione.

#### Scorciatoie di due tasti in sequenza {#keyboards-sequences}

Nelle mappe in cui **Comportamento della mappa dei tasti** > **Scorciatoie di due tasti in sequenza** è attiva, come avviene per impostazione predefinita nelle mappe SandFly e VoiceOver, una scorciatoia può essere tasto SandFly + R o tasto SandFly + O seguito da un terzo tasto, per esempio tasto SandFly + O, poi H. Premi il terzo tasto entro 3 secondi, con o senza il tasto SandFly. Il terzo tasto non può essere Escape, Backspace, Enter o un modificatore.

Per registrare una scorciatoia di questo tipo, premi tasto SandFly + R o tasto SandFly + O, poi il terzo tasto.

#### Scorciatoie che funzionano solo durante la modifica {#keyboards-while-editing}

Nella finestra della scorciatoia, seleziona **Solo durante la modifica** per una scorciatoia che funziona solo mentre modifichi un campo di testo. Premi la scorciatoia senza il tasto SandFly. SandFly intercetta i suoi tasti prima che arrivino al campo di testo. Fuori dai campi di testo, i tasti funzionano come se la scorciatoia non fosse assegnata. La scorciatoia è indicata con «durante la modifica» dopo i tasti, per esempio «Alt + Space durante la modifica».

#### Scorciatoie che funzionano solo in modalità navigazione {#keyboards-in-browse-mode}

Nelle mappe in cui **Comportamento della mappa dei tasti** > **Tasti senza il tasto SandFly** è impostato su un valore diverso da **Solo in modalità navigazione**, seleziona **Solo in modalità navigazione** nella finestra di una scorciatoia per farla funzionare solo in modalità navigazione. La scorciatoia consiste in un tasto premuto una volta o tenuto premuto senza il tasto SandFly. In modalità navigazione, ha la precedenza su una scorciatoia con gli stessi tasti priva di **Solo in modalità navigazione**. Per eseguire quest'ultima in modalità navigazione, premi quei tasti con il tasto SandFly. Fuori dalla modalità navigazione, i tasti funzionano come se la scorciatoia non fosse assegnata. La scorciatoia è indicata con «in modalità navigazione» dopo i tasti, per esempio «B in modalità navigazione» o «B tenuti premuti in modalità navigazione».

#### Doppie pressioni e tasti tenuti premuti {#keyboards-presses}

Nelle mappe in cui **Comportamento della mappa dei tasti** > **Doppie pressioni e tasti tenuti premuti** è attiva, come avviene per impostazione predefinita nelle mappe per telefoni con tastiera e nella mappa BlackBerry, una scorciatoia può anche essere:

- Un modificatore premuto da solo, per esempio Sym da solo o Shift + Sym. La pressione arriva all'app se non ha una scorciatoia.
- Un tasto o una combinazione di modificatori premuti due volte rapidamente, per esempio Alt premuto due volte. La prima pressione arriva all'app come al solito e la seconda esegue la scorciatoia.
- Uno o più modificatori tenuti premuti da soli per mezzo secondo, per esempio Alt + Shift tenuti premuti.
- Un altro tasto tenuto premuto, per esempio K tenuto premuto. Mentre digiti, la pressione prolungata dei tasti funziona come al solito.

Per registrare queste scorciatoie, premi i tasti allo stesso modo nella finestra della scorciatoia. Con queste mappe, la finestra non registra scorciatoie di due tasti in sequenza. Premendo Enter una volta, salvi la scorciatoia dopo un breve intervallo. Premendo Enter due volte, registri una doppia pressione di Enter. Backspace cancella la scorciatoia. Con **Registra Invio, Backspace ed Esc** attiva, Enter e Backspace vengono registrati come gli altri tasti.

### Scorciatoie da tastiera nelle app {#keyboards-app-shortcuts}

**Scorciatoie da tastiera** > **Scorciatoie da tastiera nelle app** imposta le scorciatoie da tastiera di una singola app. Mentre l'app è visibile, queste scorciatoie hanno la precedenza su quelle della mappa. Una scorciatoia impostata su **Non assegnata** in un'app lascia i suoi tasti all'app.

1. In **Scorciatoie da tastiera**, seleziona **Scorciatoie da tastiera nelle app**.
2. Seleziona **Aggiungi app** e scegli l'app.
3. In **Scorciatoie da tastiera**, seleziona **Aggiungi scorciatoia da tastiera**, premi i tasti e seleziona **Salva**.
4. Scegli una categoria e poi un comando, oppure scegli **Non assegnata**.

**Aggiungi scorciatoia da tastiera** è disponibile solo mentre SandFly è attivo. Seleziona una scorciatoia per accedere a **Scegli comando** o **Rimuovi**. **Rimuovi app** rimuove i gesti e le scorciatoie dell'app. Se ce n'è più di uno, SandFly chiede conferma.

La stessa schermata contiene i gesti di ciascuna app. Per i gesti nelle app, consulta [](#gestures).

**Carica nella directory di SandFly** nella schermata di un'app carica i suoi gesti, le sue scorciatoie da tastiera e le macro che eseguono. **Directory di SandFly** elenca quelli caricati dagli utenti di SandFly. Consulta [](#profiles-item-directory).

### Trovare una scorciatoia da tastiera {#keyboards-shortcut-list}

**Mostra l'elenco delle scorciatoie da tastiera** apre un elenco ricercabile di tutti i comandi e delle rispettive scorciatoie. La sua scorciatoia predefinita è tasto SandFly + Shift + / nelle mappe SandFly, VoiceOver, NVDA, JAWS e Orca, tasto SandFly + Q nelle mappe per telefoni con tastiera e BlackBerry, e Q nelle mappe a tasto singolo e a una mano per telefoni con tastiera.

Il campo **Cerca** di **Scorciatoie da tastiera** trova nelle impostazioni un comando per nome o per tasti. Per le scorciatoie predefinite di ciascuna mappa, consulta [](#appendix-keyboard-shortcuts).

### Aprire un'app digitandone il nome {#keyboards-app-search}

**Digita il nome di un'app sulla tastiera per aprirla**, nel gruppo **Azioni di sistema** di **Comandi**, apre la ricerca di app in alto sullo schermo. Non ha una scorciatoia predefinita. Per assegnarne una, consulta [](#keyboards-change-shortcut).

Digita l'inizio del nome di un'app. SandFly annuncia ogni lettera e la prima app il cui nome, o una parola del nome, inizia con quelle lettere, per esempio «Calendario, 1 di 3». La ricerca ignora le differenze tra maiuscole e minuscole, gli spazi e gli accenti. Se una lettera non corrisponde ad alcuna app, SandFly la scarta e annuncia «Nessuna app».

- Premi Down Arrow o Up Arrow per passare all'app successiva o precedente.
- Premi Backspace per eliminare l'ultima lettera.
- Premi Enter per aprire l'app.
- Premi Escape per chiudere la ricerca. SandFly annuncia «Ricerca app chiusa».

Mentre la ricerca di app è aperta, i tasti non raggiungono l'app sullo schermo. I tasti premuti insieme al tasto SandFly, a Ctrl, a Meta o a Left Alt eseguono le loro scorciatoie. La ricerca di app si chiude quando tocchi lo schermo, quando si apre un'altra app e quando si spegne lo schermo.

Per la ricerca di app in braille, consulta [](#braille-commands-apps).

Per digitare un comando vocale sulla tastiera, consulta [](#voice-commands-typed).

### Pratica con la tastiera {#keyboards-practice}

Quando la pratica con la tastiera è attiva, SandFly annuncia ogni tasto premuto e il comando corrispondente senza eseguirlo. I tasti non raggiungono le app. Usa questa modalità per imparare i tasti della tastiera e le scorciatoie della tua mappa.

I nomi dei tasti sono nella lingua di SandFly, per esempio «Spazio», «Cerca» e «Punto». L'elenco delle scorciatoie da tastiera usa gli stessi nomi. Lettere, cifre e tasti funzione vengono chiamati come sulla tastiera. Per i tasti che non hanno un nome in SandFly, SandFly annuncia il nome di Android, in inglese.

- SandFly legge i tasti come nell'elenco delle scorciatoie da tastiera, seguiti dal relativo comando, per esempio «MAIUSC destro + W, Leggi il titolo della finestra». Se non c'è un comando, legge solo i tasti.
- Quando premi un modificatore, SandFly lo annuncia insieme al comando dei modificatori premuti da soli. Se premi il tasto SandFly da solo, lo annuncia anche come tasto SandFly, per esempio «MAIUSC destro, Tasto SandFly, Elemento successivo».
- Le doppie pressioni, i tasti mantenuti premuti e il secondo tasto di una scorciatoia di due tasti in sequenza sono annunciati insieme al loro comando, per esempio «Alt due volte» o «Alt + MAIUSC tenuti premuti».
- Mentre la navigazione con i tasti freccia è attiva, SandFly annuncia i tasti freccia con i relativi comandi di navigazione.
- SandFly annuncia una volta sola un tasto che tieni premuto.

Per iniziare la pratica con la tastiera, seleziona **Scorciatoie da tastiera** > **Pratica con la tastiera** o **Guida e feedback** > **Pratica con la tastiera**, oppure premi la scorciatoia di **Attiva o disattiva la pratica con la tastiera**. La scorciatoia è tasto SandFly + K nella mappa VoiceOver, tasto SandFly + 1 nelle mappe NVDA e JAWS, tasto SandFly + H nella mappa Orca, tasto SandFly + Shift + K nelle mappe per telefoni con tastiera, a tasto singolo per telefoni con tastiera e BlackBerry, e K tenuto premuto nella mappa a una mano per telefoni con tastiera. La mappa SandFly non ha una scorciatoia predefinita. SandFly annuncia «Pratica con la tastiera attivata».

Per disattivarla, premi di nuovo la scorciatoia, Back o Escape. SandFly annuncia «Pratica con la tastiera disattivata». La pratica si disattiva anche quando riavvii o sospendi SandFly.

**Attiva o disattiva la pratica con la tastiera** appartiene alla categoria **SandFly**. Puoi quindi assegnarle un gesto o aggiungerla al menu SandFly. Se premi i tasti del volume senza il tasto SandFly, il volume cambia come di consueto. La lezione **Esercizio sulla tastiera** del tutorial della tastiera annuncia solo le scorciatoie da tastiera e funziona nella schermata del tutorial. Per aprirla, scegli **Indice** nel tutorial della tastiera o esegui **Prova le scorciatoie da tastiera**, cioè tasto SandFly + 0 nella mappa SandFly.

### Modalità navigazione {#keyboards-browse-mode}

In modalità navigazione, i tasti singoli senza il tasto SandFly spostano il focus di SandFly come con uno screen reader su computer. Nella mappa SandFly, H porta all'intestazione successiva, K al link successivo, B al pulsante successivo, D al punto di riferimento successivo e F al controllo successivo. Premi Shift insieme al tasto per spostarti all'indietro. Le frecce spostano per riga e per carattere e Ctrl con Left Arrow o Right Arrow sposta per parola. La modalità navigazione funziona nei contenuti web e nelle app.

La scorciatoia predefinita di **Attiva o disattiva modalità navigazione** è:

| Mappa dei tasti | Scorciatoia |
| --- | --- |
| Mappa dei tasti SandFly | Tasto SandFly premuto due volte |
| Mappa dei tasti VoiceOver | Tasto SandFly + Q |
| Mappa dei tasti NVDA | Tasto SandFly + Space |
| Mappa dei tasti JAWS | Tasto SandFly + Z |
| Mappa dei tasti Orca | Tasto SandFly + A |
| Mappa a tasto singolo per telefoni con tastiera | Tasto SandFly premuto due volte oppure tasto SandFly + Q se il tasto SandFly è Alt |
| Mappa a una mano per telefoni con tastiera | Tasto SandFly tenuto premuto |

SandFly annuncia «Modalità navigazione on» o «Modalità navigazione off». Per riprodurre un suono, imposta **Preferenze di lettura** > **Annuncia attivazione e disattivazione della modalità navigazione** su **Riproduci suono**, oppure su **Riproduci suono e leggi** per entrambi.

Nelle mappe per telefoni con tastiera, i comandi che nelle altre mappe richiedono la modalità navigazione funzionano anche senza. Nella mappa a tasto singolo per telefoni con tastiera, la modalità navigazione cambia la funzione delle lettere. B, C, D, I, K, L, R, T, U, V, X e i tasti numerici da 1 a 6 spostano la selezione come nella modalità navigazione della mappa SandFly. H, F, E e G spostano rispettivamente per intestazione, controllo, campo di modifica ed elemento grafico, sia dentro sia fuori dalla modalità navigazione. Il tasto SandFly premuto con una di queste lettere esegue la scorciatoia assegnata alla lettera fuori dalla modalità navigazione, per esempio tasto SandFly + B per andare in fondo allo schermo e tasto SandFly + K per spostarti in base al controllo di lettura. In modalità navigazione, K e Shift + K corrispondono a **Vai al link successivo, secondo tasto** e **Vai al link precedente, secondo tasto** in **Scorciatoie da tastiera**. La mappa a una mano per telefoni con tastiera usa le stesse lettere. Per spostarti all'indietro tieni premuta la lettera invece di premere Shift insieme alla lettera, per esempio tieni premuto B per tornare al pulsante precedente. Per eseguire la scorciatoia di una lettera fuori dalla modalità navigazione, disattiva la modalità. Consulta [](#keyboards-phones).

Due impostazioni in **Navigazione** cambiano quando è attiva la modalità navigazione:

- **Navigazione** > **Modalità navigazione intelligente**: disattiva la modalità navigazione quando la selezione si sposta su un campo di testo nei contenuti web, così puoi digitare, e la riattiva quando la selezione si sposta su un elemento che non è un campo di testo. È attiva per impostazione predefinita. Se **Inizia la modifica dei campi di testo** è impostata su **Con Tab o attivazione** o **All'attivazione**, raggiungere un campo di testo non gli dà il focus di input. La modalità navigazione rimane quindi attiva finché non attivi il campo o, con **Con Tab o attivazione**, lo raggiungi con Tab. Consulta [](#keyboards-text-field-editing).
- **Navigazione** > **Ricorda la modalità di navigazione in ciascuna app**: mantiene per ciascuna app l'ultimo stato della modalità navigazione che hai impostato. Se non l'hai mai attivata o disattivata in un'app, la modalità navigazione è disattivata, a meno che **Modalità navigazione intelligente** la attivi nei contenuti web. È disattivata per impostazione predefinita.

Per spostarti per elementi web, consulta [](#web).

#### Ricerca rapida {#keyboards-fast-search}

In modalità navigazione, il tasto di ricerca rapida insieme a una lettera o una cifra sposta il focus di SandFly all'elemento successivo che inizia con quella lettera o cifra. Premi Shift insieme a entrambi i tasti per spostarti all'elemento precedente. La ricerca ignora gli accenti e le differenze tra maiuscole e minuscole. E trova sia «Email» sia «Écran».

Per scegliere il tasto, vai a **Scorciatoie da tastiera** > **Ricerca rapida** > **Tasto di ricerca rapida**. Per impostazione predefinita è su Disattivato. L'elenco comprende Alt, Ctrl, Meta e le relative varianti di sinistra e di destra, Sym e Fn, eccetto i tasti che fanno parte del tasto SandFly della mappa. Se scegli un tasto SandFly che include il tasto di ricerca rapida, la ricerca rapida viene disattivata per quella mappa.

La ricerca rapida non funziona in un campo di testo in cui stai digitando. Mentre tieni premuto il tasto di ricerca rapida, le lettere e le cifre che premi non eseguono altre scorciatoie.

**Scorciatoie da tastiera** > **Ricerca rapida** > **Navigazione circolare**: se nessun elemento dopo il focus di SandFly inizia con la lettera, la ricerca riprende dalla cima dello schermo, o dal fondo se ti sposti all'indietro. L'impostazione è attiva per impostazione predefinita. Se non trova nessun elemento, SandFly annuncia «Non trovato».

### Navigazione con i tasti freccia {#keyboards-arrow-keys}

Mentre la navigazione con i tasti freccia è attiva, le frecce eseguono comandi senza il tasto SandFly. Puoi premerle da sole, in coppia oppure con Ctrl o Alt. I comandi predefiniti sono quelli delle frecce in VoiceOver su iPhone:

| Tasti | Comando |
| --- | --- |
| Right Arrow, Left Arrow | Elemento successivo, elemento precedente |
| Down Arrow, Up Arrow | Modifica il controllo di lettura verso il basso o verso l'alto |
| Left Arrow + Right Arrow insieme | **Attiva o disattiva la navigazione con i tasti freccia** |
| Up Arrow + Down Arrow insieme | Attiva l'elemento |
| Up Arrow + Right Arrow, Up Arrow + Left Arrow insieme | Seleziona il controllo di lettura successivo o precedente |
| Ctrl + Up Arrow, Ctrl + Down Arrow | Primo elemento sullo schermo, ultimo elemento sullo schermo |
| Alt + Up Arrow, Alt + Down Arrow | Scorri indietro, scorri avanti |
| Alt + Left Arrow, Alt + Right Arrow | Scorri verso destra, scorri verso sinistra |

Down Arrow + Right Arrow, Down Arrow + Left Arrow, Ctrl + Left Arrow e Ctrl + Right Arrow non hanno alcun comando predefinito.

Per attivare o disattivare la navigazione con le frecce, premi contemporaneamente Left Arrow e Right Arrow oppure attiva o disattiva **Scorciatoie da tastiera** > **Navigazione con i tasti freccia** > **Navigazione con i tasti freccia**. Puoi anche assegnare il comando **Attiva o disattiva la navigazione con i tasti freccia** a un gesto. La navigazione con i tasti freccia è disattivata per impostazione predefinita, tranne quando **Comportamento della mappa dei tasti** > **Tasti senza il tasto SandFly** è impostato su **Tasti dei telefoni con tastiera**, come nelle mappe per telefoni con tastiera. In quel caso è attiva per le frecce inviate da un trackpad, come quello del Zinwa Q25.

Per cambiare il comando di un tasto freccia:

1. In **Scorciatoie da tastiera**, apri **Navigazione con i tasti freccia**.
2. Seleziona i tasti freccia, per esempio «Freccia su + Freccia giù».
3. Scegli un comando dall'elenco, che è lo stesso usato per assegnare i gesti.

Un tasto che fa parte di una coppia da premere simultaneamente esegue il proprio comando al rilascio, a meno che tu non prema prima il secondo tasto. Mentre modifichi un campo di testo, le singole frecce spostano il cursore. I tasti premuti insieme eseguono ancora i propri comandi e Left Arrow + Right Arrow disattiva la navigazione con i tasti freccia dopo che li tieni entrambi premuti per 0,4 secondi.

Con la navigazione con i tasti freccia attiva, quando raggiungi un campo di testo SandFly lo legge senza dargli il focus di input e le frecce passano oltre, anche se l'app aveva già dato al campo il focus di input e indipendentemente da **Inizia la modifica dei campi di testo**. Inizi a modificare il campo quando lo attivi, per esempio con Up Arrow + Down Arrow o Enter, oppure quando ci digiti dentro. Se una nuova schermata si apre con il focus di SandFly su un campo di testo che ha il focus di input, il campo si apre già in modifica. Nelle mappe per telefoni con tastiera, se all'apertura di una nuova schermata il focus di SandFly è su un altro elemento, le lettere vengono digitate nel campo di testo con il focus di input. Non appena digiti, anche le frecce vengono passate a quel campo. Mentre interagisci con un controllo, per esempio un cursore di regolazione, le singole frecce vanno al controllo. Consulta [](#keyboards-text-field-editing).

Ogni mappa ha i propri comandi per i tasti freccia e il proprio interruttore. Nelle mappe in cui le frecce spostano il focus di SandFly, per esempio nella mappa NVDA, la navigazione con i tasti freccia è disattivata per impostazione predefinita. Se la attivi, le frecce eseguono i comandi della funzione.

### Navigazione desktop {#keyboards-desktop}

Nelle mappe NVDA, JAWS e Orca, nelle mappe copiate da queste e nelle mappe in cui **Comportamento della mappa dei tasti** > **Tasti senza il tasto SandFly** è impostato su **Navigazione desktop**:

- Down Arrow e Up Arrow spostano all'elemento successivo e precedente. Left Arrow e Right Arrow spostano per carattere e, insieme a Ctrl, per parola. Ctrl + Home e Ctrl + End spostano al primo e all'ultimo elemento. Queste scorciatoie sono predefinite nelle mappe NVDA, JAWS e Orca.
- Tab e Shift + Tab portano all'elemento successivo o precedente che può ricevere il focus di input. Nei contenuti web partono dal focus di SandFly quando è diverso dal focus di input. Se entrambi sono sullo stesso elemento web, la pagina gestisce Tab e Shift + Tab nel proprio ordine di tabulazione. Con **Inizia la modifica dei campi di testo** su **All'attivazione**, puoi leggere un campo di testo e proseguire, oppure premere Enter per modificarlo. Consulta [](#keyboards-text-field-editing).
- Enter attiva l'elemento con il focus di SandFly, a meno che l'elemento non abbia già il focus di input.
- Escape equivale a Back.
- Mentre modifichi un campo di testo, questi tasti vengono passati al campo.

In modalità navigazione, le singole lettere spostano la selezione per elemento, come fanno la navigazione con lettere singole di NVDA, i tasti di navigazione rapida di JAWS e la navigazione strutturale di Orca.

Ctrl + Down Arrow e Ctrl + Up Arrow spostano al paragrafo successivo e precedente. Nella mappa NVDA, in modalità navigazione lo fanno anche P e Shift + P. Le voci corrispondenti sono **Vai al paragrafo successivo, secondo tasto** e **Vai al paragrafo precedente, secondo tasto** in **Scorciatoie da tastiera**, dove puoi cambiarle o assegnarle in altre mappe.

#### Navigazione a oggetti {#keyboards-object-navigation}

I comandi di **Navigazione a oggetti** spostano il focus di SandFly tra gli elementi secondo la struttura dell'app, compresi i contenitori normalmente saltati dal focus di SandFly:

- **Vai all'oggetto contenitore**
- **Vai al primo oggetto contenuto**
- **Vai all'oggetto successivo**
- **Vai all'oggetto precedente**

SandFly legge un contenitore senza etichetta come «Gruppo», seguito dal numero di elementi che contiene.

#### Cursore di revisione {#keyboards-review-cursor}

Il cursore di revisione legge il testo sullo schermo per riga, parola e carattere secondo la disposizione visiva, dall'alto verso il basso e da sinistra a destra, senza spostare il focus di SandFly. Gli elementi affiancati sullo schermo vengono letti come una sola riga. I comandi di **Revisione dello schermo** sono:

- **Rivedi la riga precedente**, **Rivedi la riga corrente**, **Rivedi la riga successiva**
- **Rivedi la parola precedente**, **Rivedi la parola corrente**, **Rivedi la parola successiva**
- **Rivedi il carattere precedente**, **Rivedi il carattere corrente**, **Rivedi il carattere successivo**
- **Rivedi la prima riga**, **Rivedi l'ultima riga**, **Rivedi l'inizio della riga**, **Rivedi la fine della riga**
- **Fai clic sul cursore di revisione**, **Clic lungo sul cursore di revisione**: fanno clic sull'elemento raggiunto dal cursore di revisione o toccano lo schermo in quel punto.
- **Sposta il cursore di revisione sul focus di SandFly**, **Sposta il focus di SandFly sul cursore di revisione**
- **Attiva il cursore di revisione**, **Disattiva il cursore di revisione**
- **Riconosci il testo sullo schermo**: riconosce il testo in una schermata acquisita e lo mostra per la revisione, compreso il testo che le app non segnalano. Richiede Android 11 o successivo.

I comandi di revisione partono dalla posizione del focus di SandFly se il cursore di revisione è disattivato. Mentre il cursore di revisione è attivo e mentre è visualizzato il testo riconosciuto, i seguenti tasti spostano il cursore di revisione ed eseguono clic con esso, senza essere passati all'app:

- Up Arrow e Down Arrow: riga precedente e successiva.
- Left Arrow e Right Arrow: carattere precedente e successivo. Con Ctrl: parola precedente e successiva.
- Home ed End: inizio e fine della riga. Con Ctrl: prima e ultima riga.
- Page Up e Page Down: prima e ultima riga.
- Enter: clic. Shift + Enter: clic lungo.
- Escape: chiude il testo riconosciuto.

Nella mappa JAWS, il cursore di revisione funziona come il cursore JAWS, nella mappa Orca come la revisione piana. Questi comandi hanno scorciatoie nelle mappe NVDA, JAWS e Orca. Nelle altre mappe puoi assegnarle in **Scorciatoie da tastiera**.

### Lasciare i tasti alle app {#keyboards-pass-keys}

Alcune app usano gli stessi tasti di SandFly. Questi comandi lasciano i tasti all'app:

- **Passare al sistema**: il prossimo tasto o gruppo di tasti premuti insieme dopo la scorciatoia va all'app e SandFly lo lascia passare. SandFly annuncia «La prossima pressione di tasti verrà ignorata».
- **Passa a questa app i tasti senza il tasto SandFly**: l'app visibile riceve ogni tasto premuto senza il tasto SandFly, per esempio le frecce e le lettere della modalità navigazione, finché non riesegui il comando in quell'app. SandFly annuncia «Tasti passati a» o «Tasti non passati a» seguito dal nome dell'app e conserva la scelta per ciascuna app. Quando il cursore di revisione è attivo, continua a intercettare i suoi tasti.
- **Attiva o disattiva l'input da tastiera di SandFly**: ogni tasto passa ad Android, anche le scorciatoie con il tasto SandFly, finché non premi nuovamente la scorciatoia di questo comando. SandFly annuncia «Input da tastiera di SandFly disattivato» o «Input da tastiera di SandFly attivato». Quando riavvii SandFly, l'input da tastiera è di nuovo attivo.

Le scorciatoie predefinite sono:

| Mappa dei tasti | Passare al sistema | Passa a questa app i tasti senza il tasto SandFly | Attiva o disattiva l'input da tastiera di SandFly |
| --- | --- | --- | --- |
| Mappa dei tasti SandFly | Tasto SandFly + Shift + Escape | Nessuna | Tasto SandFly + Shift + K |
| Mappa dei tasti VoiceOver | Nessuna | Nessuna | Tasto SandFly + Shift + ; |
| Mappa dei tasti NVDA | Tasto SandFly + F2 | Tasto SandFly + Shift + Space | Tasto SandFly + Shift + K |
| Mappa dei tasti JAWS | Tasto SandFly + 3 | Tasto SandFly + Shift + Z | Tasto SandFly + Shift + K |
| Mappa dei tasti Orca | Tasto SandFly + Backspace | Tasto SandFly + Shift + A | Tasto SandFly + Shift + ; |
| Mappa dei tasti per telefoni con tastiera | Tasto SandFly + P | Tasto SandFly + Shift + Q | Tasto SandFly + Shift + P |
| Mappa a tasto singolo per telefoni con tastiera | Tasto SandFly + P | Shift + Q | Tasto SandFly + Shift + P |
| Mappa a una mano per telefoni con tastiera | P | Q tenuto premuto | Tasto SandFly + P |

Questi comandi sono nella categoria **Attivazione**. Anche uno script può chiedere a SandFly di passare tutti i tasti alla propria app. Riattivando l'input da tastiera di SandFly, termini il passaggio dei tasti. Consulta [](#scripts).

#### Ctrl nelle app {#keyboards-ctrl-in-apps}

Premendo Ctrl da solo metti in pausa la sintesi vocale. SandFly intercetta la pressione e il rilascio di Ctrl, così le app come YouTube non mostrano l'elenco delle loro scorciatoie da tastiera. Le scorciatoie con Ctrl, come Ctrl + C, continuano ad arrivare alle app.

Le app che hanno bisogno di ricevere Ctrl da solo, come le app di desktop remoto e gli ambienti desktop Linux, possono riceverlo. Vai a **Scorciatoie da tastiera** > **Ctrl nelle app** e seleziona le app, oppure esegui il comando **Ctrl in questa app** nell'app. Il comando è privo di assegnazione predefinita. Annuncia «Ctrl va all'app» o «Ctrl mette solo in pausa la voce», oppure «Nessuna app in primo piano» quando nessuna app è in primo piano. In queste app, Ctrl da solo continua a mettere in pausa la voce. Mentre l'input da tastiera di SandFly è disattivato, Ctrl raggiunge tutte le app.

#### App che ricevono i tasti {#keyboards-apps-take-keys}

Le app possono chiedere a SandFly di lasciare loro i tasti, per esempio le app di desktop remoto e le app che associano tasti alle proprie azioni. Possono dichiararlo nel manifest o richiederlo durante l'esecuzione, per tutti i tasti o solo alcuni, mentre sono in primo piano o anche quando in primo piano c'è un'altra app. SandFly passa ad Android i tasti richiesti dalle app senza elaborarli. Quindi non esegue comandi e non interrompe la voce. I tasti del volume restano a SandFly, a meno che l'app li richieda esplicitamente.

Quando un'app inizia a ricevere tutti i tasti, SandFly annuncia «Input da tastiera a» seguito dal nome dell'app. Quando smette, annuncia «Input da tastiera di SandFly attivato». Quando il dispositivo è bloccato, solo l'app in primo piano può ricevere i tasti in questo modo.

- **Attiva o disattiva l'input da tastiera di SandFly** resta a SandFly. Se premi la scorciatoia mentre un'app riceve tutti i tasti, SandFly li riprende finché l'app non li richiede o non torna in primo piano. Premendo ancora la scorciatoia, li restituisce all'app.
- **Scorciatoie da tastiera** > **Input da tastiera alle app** elenca le app che richiedono i tasti. Deseleziona un'app per impedirle di riceverli.

Per l'API, consulta [](#api-keyboard-input).

### Mantenere un tocco {#keyboards-touch-hold}

**Mantieni un tocco sull'elemento selezionato** appoggia un tocco al centro dell'elemento selezionato come farebbe un dito e lo mantiene per tutto il tempo che scegli. Usalo per i pulsanti che agiscono finché un dito resta appoggiato, per esempio il pulsante dei messaggi vocali di Telegram. La registrazione prosegue mentre mantieni il tocco e il messaggio viene inviato quando il tocco viene rilasciato. **Tocca e tieni premuto** non mantiene il contatto in questo modo.

- Tieni premuti i tasti. Il tocco viene appoggiato e resta in posizione mentre tieni premuti i tasti. Rilascia l'ultimo tasto della scorciatoia, per esempio V, per sollevare il tocco. Puoi rilasciare prima il tasto SandFly. SandFly non fa annunci.
- Premi e rilascia i tasti entro mezzo secondo. Il tocco resta appoggiato anche dopo che li hai rilasciati. SandFly annuncia «Tocco mantenuto». Per sollevarlo, premi di nuovo la scorciatoia, Back o Escape. SandFly annuncia «Tocco rilasciato».

La scorciatoia predefinita è tasto SandFly + V nelle mappe per telefoni con tastiera, a tasto singolo e BlackBerry, e V nella mappa a una mano per telefoni con tastiera. Le altre mappe non hanno una scorciatoia. Mentre il tocco è mantenuto, gli altri tasti funzionano come di consueto e i tocchi su tutto lo schermo sono passati all'app. Il tocco viene sollevato dopo 10 minuti, quando l'elemento non è più sullo schermo o quando SandFly viene sospeso. Un altro tocco inviato allo schermo, per esempio con **Attiva con un tocco**, annulla il tocco mantenuto.

Il comando appartiene alla categoria **Attivazione**. Puoi assegnarlo a un gesto o aggiungerlo al menu SandFly. Quando lo esegui in questo modo, il tocco rimane appoggiato finché non riesegui il comando o non premi Back o Escape. Richiede Android 11 o successivo. Nelle versioni precedenti o quando l'elemento non è sullo schermo, SandFly annuncia «Non disponibile». Quando non è selezionato alcun elemento, SandFly annuncia «Nessun elemento attivo».

### Telefoni con tastiera {#keyboards-phones}

I telefoni con tastiera hanno una tastiera integrata con lettere, Shift, Alt e spesso Sym, senza Ctrl, Meta e frecce. Tra questi ci sono i telefoni Unihertz Titan, i BlackBerry KEYone, KEY2 e KEY2 LE e i telefoni Zinwa come il Q25. SandFly li riconosce e usa la **Mappa dei tasti per telefoni con tastiera**. Puoi scegliere qualsiasi mappa per telefoni con tastiera su qualsiasi telefono.

- **Mappa dei tasti per telefoni con tastiera**: le scorciatoie più usate sono pressioni di tasti non usati per digitare. Funzionano ovunque, anche nei campi di testo. Il tasto SandFly premuto da solo porta all'elemento successivo e Shift + tasto SandFly porta all'elemento precedente. Enter attiva l'elemento raggiunto dal focus di SandFly. Premendo Alt due volte, riproduci o metti in pausa i contenuti multimediali e rispondi alle chiamate. Tenendo premuti Alt + Shift, selezioni il controllo di lettura successivo. Le altre scorciatoie usano il tasto SandFly con una lettera, per esempio tasto SandFly + J, I e K per i controlli di lettura, e T e B per la cima e il fondo dello schermo.
- **Mappa dei tasti BlackBerry**: è la mappa per telefoni con tastiera con tasti simili a quelli impiegati dal lettore di schermo di BlackBerry 10 con una tastiera esterna, con il tasto SandFly al posto di Ctrl. Tasto SandFly + A legge dall'alto e tasto SandFly + Shift + A legge dall'elemento selezionato. Tasto SandFly + Enter legge l'elemento selezionato. Tasto SandFly + S mette in pausa la voce e tasto SandFly + Shift + S nasconde o mostra lo schermo. Tasto SandFly + . legge il titolo della schermata. Tasto SandFly + Shift + T avvia le **Attività rapide**. Consulta [](#gestures-quick-tasks). Le frecce, per esempio quelle del trackpad del Zinwa Q25, con Right e Left spostano secondo l'impostazione di navigazione e con Up e Down scelgono la successiva e la precedente. Cambiano le scorciatoie della mappa per telefoni con tastiera che usano questi tasti. La pressione prolungata passa a tasto SandFly + Shift + Enter, **Cerca un elemento sullo schermo** a tasto SandFly + Shift + Space, **Apri le impostazioni di SandFly** a tasto SandFly + Shift + O e **Descrivi l'immagine** a tasto SandFly + Z.
- **Mappa a tasto singolo per telefoni con tastiera**: i tasti singoli eseguono comandi, per esempio Space per l'elemento successivo e Shift + Space per quello precedente, H per l'intestazione successiva e J, L, I e K per i controlli di lettura. I tasti singoli funzionano fuori dai campi di testo in modifica. Il tasto SandFly con uno di questi tasti fa lo stesso ovunque, anche nei campi di testo, quindi tasto SandFly + Space esce da un campo di testo. Shift + Z blocca o sblocca il tocco. Premendo due volte il tasto SandFly attivi o disattivi la modalità navigazione. In modalità navigazione, le lettere spostano per elemento come nella mappa SandFly, per esempio B al pulsante successivo e K al link successivo. Il tasto SandFly con una lettera esegue la scorciatoia assegnata alla lettera fuori dalla modalità navigazione, per esempio tasto SandFly + T per la cima dello schermo. Consulta [](#keyboards-browse-mode).
- **Mappa a una mano per telefoni con tastiera**: serve per usare il telefono con una mano. Ogni scorciatoia è formata da un solo tasto, premuto, premuto due volte o tenuto premuto per mezzo secondo, senza premere due tasti insieme. I tasti sono quelli della mappa a tasto singolo per telefoni con tastiera. Tenere premuto un tasto equivale a premerlo con Shift in quella mappa, per esempio H per l'intestazione successiva e H tenuto premuto per la precedente, Del per Back e Del tenuto premuto per Home, ed Enter tenuto premuto per una pressione prolungata. Space sposta all'elemento successivo. Premendo due volte il tasto SandFly passi all'elemento precedente ovunque, anche nei campi di testo, quindi puoi uscire da un campo di testo. Se il tasto SandFly è Alt, per passare all'elemento precedente tieni premuto Space. Tenere premuto il tasto SandFly attiva o disattiva la modalità navigazione. Tenere premuto Z blocca o sblocca il tocco. Richiedono due tasti solo **Attiva o disattiva l'input da tastiera di SandFly**, tasto SandFly + P, e i comandi della tastiera SandFly nei campi di testo. I tasti singoli e quelli tenuti premuti funzionano fuori dai campi di testo in modifica.

In tutte e quattro le mappe e nelle altre mappe in cui **Comportamento della mappa dei tasti** > **Tasti senza il tasto SandFly** è impostato su **Tasti dei telefoni con tastiera**:

- Premendo Enter dopo che il focus di SandFly è arrivato su un elemento, attivi quell'elemento. Dopo che digiti, Enter viene passato all'app, che può così inviare un messaggio. Se il focus di SandFly è sul campo di testo in modifica, Enter viene passato all'app. Se hai appena spostato il focus di SandFly su un campo di testo, Enter lo attiva anche se ha già il focus di input.
- I comandi che nelle altre mappe richiedono la modalità navigazione funzionano anche senza.
- La navigazione con i tasti freccia è attiva per impostazione predefinita. Nelle quattro mappe, **Inizia la modifica dei campi di testo** è impostata su **All'attivazione** per impostazione predefinita. Premendo un trackpad che invia Enter, come quello del Zinwa Q25, attivi l'elemento.
- Se il tasto SandFly è Alt, Alt con una lettera digita la cifra o il simbolo corrispondente in un campo di testo in modifica.
- Le scorciatoie con Sym, Fn o Ctrl funzionano anche nei campi di testo.
- Tasto SandFly + L blocca o sblocca il tocco nelle mappe per telefoni con tastiera e BlackBerry, Shift + Z nella mappa a tasto singolo per telefoni con tastiera, e Z tenuto premuto nella mappa a una mano per telefoni con tastiera. Consulta [](#touch).
- Tasto SandFly + V, o V nella mappa a una mano per telefoni con tastiera, mantiene un tocco sull'elemento selezionato, per esempio il pulsante dei messaggi vocali di un'app di messaggistica. Consulta [](#keyboards-touch-hold).
- Tasto SandFly + Y fa lo spelling del campo password in modifica e tasto SandFly + C attiva o disattiva la modalità di modifica. Se il tasto SandFly è Alt, le combinazioni sono rispettivamente tasto SandFly + Shift + Space e tasto SandFly + Shift + Enter. Consulta [](#keyboards-passwords) e [](#keyboards-editing-mode).

Per l'elenco completo delle scorciatoie, consulta [](#appendix-keyboard-shortcuts).

#### Il tasto SandFly sui telefoni con tastiera {#keyboards-phone-sandfly-key}

Le mappe per telefoni con tastiera e la mappa BlackBerry offrono Sym, Ctrl, Right Shift, Fn, Right Alt, Alt e Meta come tasto SandFly. Per impostazione predefinita, SandFly sceglie un tasto che non serve per digitare sul telefono:

- Ctrl, sui telefoni Unihertz in cui le impostazioni della tastiera fanno funzionare il tasto Fn come Ctrl, eccetto il Titan 2 Elite.
- Right Shift, su Unihertz Titan 2 Elite, Zinwa Q25 e sui telefoni BlackBerry con un tasto Shift destro.
- Sym, sugli altri telefoni con un tasto Sym.
- Alt, sui telefoni senza tasto Sym, come il primo Unihertz Titan.

Se Sym è il tasto SandFly, con Sym non puoi accedere al livello dei simboli della tastiera. Sullo Zinwa Q25, il tasto con l'etichetta Sym invia Right Alt. Sul BlackBerry KEY2, Fn è il tasto Speed.

#### Impostazioni della tastiera fisica in Digitazione {#keyboards-typing-settings}

**Digitazione** > **Tastiera fisica** compare quando è collegata una tastiera fisica:

- **I tasti delle lettere premono i pulsanti del tastierino numerico**: sulle tastiere che riportano numeri sulle lettere, come quelle dei telefoni BlackBerry, Unihertz e Zinwa in cui W, E e R corrispondono a 1, 2 e 3, i tasti delle lettere premono i pulsanti del tastierino PIN nella schermata di blocco, del tastierino delle chiamate, dove riproducono i toni, e delle calcolatrici, dove i caratteri prodotti dalle lettere con Alt, per esempio + e -, premono i pulsanti degli operatori. Nella schermata di blocco, anche i tasti delle cifre premono i pulsanti del tastierino PIN e Enter e Backspace premono i suoi pulsanti Enter e Delete. Se premi una lettera o una cifra prima che compaia il tastierino PIN, lo apri e digiti la cifra, oppure sblocchi il dispositivo se non serve un PIN, per esempio quando lo mantiene sbloccato Sblocco esteso. L'impostazione lascia passare i tasti premuti con un modificatore, le cifre premute fuori dalla schermata di blocco e i tasti digitati in un campo di testo, per esempio nel campo password della schermata di blocco. È attiva per impostazione predefinita e compare solo con queste tastiere.
- **Il tasto Invio invia i messaggi**: in un campo dei messaggi che contiene testo, in un'app di messaggistica come Messaggi, WhatsApp, Telegram, Signal o Slack, Enter preme il pulsante Invia dell'app. Shift + Enter e Alt + Enter vanno all'app, che inserisce una nuova riga. Con **Inizia la modifica dei campi di testo** su **Con Tab o attivazione** o **All'attivazione**, e mentre è attiva la navigazione con i tasti freccia, se premi Enter su un campo dei messaggi appena raggiunto dal focus di SandFly, attivi il campo. Funziona con qualsiasi tastiera fisica ed è disattivata per impostazione predefinita. Il tasto Send di un telefono con tastiera, per esempio il tasto verde delle chiamate del Zinwa Q25, preme il pulsante Invia negli stessi campi dei messaggi, indipendentemente da questa impostazione. In queste app preme anche un pulsante Invia mostrato fuori dal campo, per esempio quello di un messaggio vocale in registrazione. Altrove il tasto va al telefono come di consueto.
- **Tastiera SandFly**: apre l'elenco delle tastiere nelle impostazioni di Android, dove puoi attivare la tastiera SandFly. Consulta [](#keyboards-sandfly-keyboard).
- **Digitazione con tasto premuto**: stabilisce cosa digita un tasto tenuto premuto con la tastiera SandFly.
- **Caratteri con doppia pressione**: stabilisce cosa digita un tasto premuto due volte con la tastiera SandFly. Consulta [](#keyboards-double-press).
- **Il doppio spazio inserisce un punto**: con la tastiera SandFly, premendo Space due volte dopo una parola digiti un punto e uno spazio. È disattivata per impostazione predefinita.
- **Input braille**, **Pressioni dei tasti braille** e **Tasti braille**: sei tasti digitano celle braille. **Input braille** è disattivata per impostazione predefinita. Consulta [](#keyboards-braille-input).
- **Contrazioni UEB** e **Abbreviazioni**: con la tastiera SandFly, Space o Enter dopo un'abbreviazione digita il testo per cui sta, per esempio today per td. **Contrazioni UEB** è disattivata per impostazione predefinita. Consulta [](#keyboards-abbreviations).
- **Correzione automatica**, **Suggerimenti di parole**, **Suggerimenti della parola successiva**, **Pronuncia suggerimento**, **Invio digita il suggerimento pronunciato**, **Lingua dell'elenco di parole** e **Elimina parole apprese**: correzioni e suggerimenti per la parola che stai digitando con la tastiera SandFly e per le parole che più probabilmente la seguono. **Correzione automatica**, **Suggerimenti di parole** e **Suggerimenti della parola successiva** sono disattivate per impostazione predefinita. Consulta [](#keyboards-word-suggestions).
- **Lingue della tastiera**: le lingue tra cui puoi passare con Ctrl + Space sulla tastiera SandFly. Per impostazione predefinita non ne è selezionata alcuna. Consulta [](#keyboards-languages).
- **Pronuncia i caratteri delle password**: con la tastiera SandFly, nei campi password SandFly annuncia i singoli caratteri digitati, eliminati o attraversati dal cursore al posto di «punto elenco». L'impostazione è disattivata per impostazione predefinita. Consulta [](#keyboards-passwords).
- **Impostazioni della tastiera fisica di Android**: apre le impostazioni della tastiera fisica di Android, per esempio il layout della tastiera.

### La tastiera SandFly {#keyboards-sandfly-keyboard}

La tastiera SandFly è un metodo di input per tastiere fisiche. Non mostra tasti sullo schermo. I tasti digitano come di consueto e la tastiera SandFly aggiunge:

- Informazioni precise su quando un campo di testo riceve ciò che digiti, così le scorciatoie a tasto singolo e Enter nelle mappe per telefoni con tastiera funzionano dove previsto.
- La digitazione del carattere Alt o della lettera maiuscola di un tasto tenendolo premuto.
- La possibilità di premere e rilasciare Shift prima di un tasto per digitare quel tasto come con Shift, come sulle tastiere BlackBerry. Premere e rilasciare di nuovo Shift prima del tasto annulla l'effetto.
- Le doppie pressioni per digitare altri caratteri, per esempio G G per ğ, e un punto premendo Space due volte.
- Le abbreviazioni, incluse le contrazioni di Unified English Braille, per esempio td per today.
- L'input braille con sei tasti della tastiera.
- La ricerca di emoji e l'elenco dei simboli.
- La modalità di modifica, in cui i singoli tasti spostano il cursore e permettono di selezionare, copiare, tagliare e incollare.
- La correzione automatica e i suggerimenti di parole.
- Più lingue, che puoi alternare con Ctrl + Space.
- La lettura dei caratteri dei campi password, che Android comunica agli screen reader solo come punti elenco.

La tastiera SandFly non è disponibile sugli smartwatch e sulle TV.

#### Attivare la tastiera SandFly {#keyboards-turn-on-sandfly-keyboard}

1. Collega la tastiera oppure usa quella integrata di un telefono con tastiera.
2. Nelle impostazioni di SandFly, apri **Digitazione** > **Tastiera fisica** > **Tastiera SandFly**.
3. Attiva **Tastiera SandFly** nell'elenco delle tastiere.
4. In un campo di testo, passa alla tastiera SandFly con il selettore delle tastiere di Android oppure con il comando **Cambia tastiera**, che passa alla tastiera abilitata successiva. **Cambia tastiera** richiede Android 11 o successivo.

Mentre la tastiera SandFly è in uso, non compare alcuna tastiera sullo schermo.

#### Tasti tenuti premuti {#keyboards-held-keys}

**Digitazione** > **Tastiera fisica** > **Digitazione con tasto premuto** stabilisce cosa digita un tasto che produce un carattere quando lo tieni premuto con la tastiera SandFly:

- **Carattere Alt**: digita il carattere del tasto con Alt, come sulle tastiere BlackBerry, o la lettera maiuscola se il tasto non ha un carattere Alt. È il valore predefinito.
- **Lettera maiuscola**: digita la lettera maiuscola del tasto.
- **Carattere ripetuto**: ripete il carattere, come quando non usi la tastiera SandFly.

Il tasto digita prima il proprio carattere. Quando Android inizia a ripeterlo, la tastiera SandFly sostituisce quel carattere con quello della pressione prolungata.

#### Doppie pressioni {#keyboards-double-press}

**Digitazione** > **Tastiera fisica** > **Caratteri con doppia pressione** elenca i tasti e ciò che ognuno digita quando lo premi due volte con la tastiera SandFly, per esempio ğ per G, ö per O o ä per E. Per aggiungerne uno, scegli **Aggiungi un tasto**. Inserisci il carattere del tasto in **Tasto** e da 1 a 16 caratteri in **La doppia pressione digita**. Seleziona un tasto per accedere a **Modifica** o **Rimuovi**. L'elenco inizialmente è vuoto.

La prima pressione digita il carattere del tasto. Una seconda pressione dello stesso tasto entro 350 millisecondi, senza altri tasti o spostamenti del cursore nel frattempo, lo sostituisce con i caratteri della doppia pressione. Dopo una lettera maiuscola, per esempio digitata con Shift, la doppia pressione digita la maiuscola corrispondente, come Ğ. I tasti assenti dall'elenco digitano come al solito.

Con **Il doppio spazio inserisce un punto** attiva, premi Space due volte dopo una lettera o una cifra per sostituire il primo spazio con un punto e uno spazio.

Le doppie pressioni non si applicano nei campi password.

#### Input braille {#keyboards-braille-input}

Con **Digitazione** > **Tastiera fisica** > **Input braille** attiva, sei tasti della tastiera fisica svolgono la funzione di tasti braille e digitano in braille nei campi di testo. Da Android 13 in poi funziona con qualsiasi tastiera in uso; fino ad Android 12 richiede la tastiera SandFly. Le celle sono interpretate con la tabella e il grado della tastiera braille, quindi il braille contratto funziona come sullo schermo. Consulta [](#braille-keyboard-languages). L'input braille è disattivato per impostazione predefinita.

**Tasti braille** stabilisce quali tasti corrispondono ai punti:

- **Layout Perkins: F D S J K L**, il valore predefinito. F, D e S corrispondono ai punti 1, 2 e 3, e J, K e L ai punti 4, 5 e 6, come su una dattilobraille Perkins. A e il punto e virgola corrispondono ai punti 7 e 8. Con **Un tasto alla volta**, puoi usare questi tasti anche con una mano.
- **Mano sinistra: Q W E A S D**. Q, W ed E corrispondono ai punti 1, 2 e 3, e A, S e D ai punti 4, 5 e 6.
- **Mano destra: Y U I H J K**. Y, U e I corrispondono ai punti 1, 2 e 3, e H, J e K ai punti 4, 5 e 6.

I tasti corrispondono a quelli di una tastiera statunitense, indipendentemente dal layout usato per digitare.

**Pressioni dei tasti braille** stabilisce come digitare una cella:

- **Tasti insieme**, il valore predefinito. Premi insieme i tasti di una cella. La cella viene digitata quando rilasci l'ultimo tasto.
- **Un tasto alla volta**. Ciascun tasto braille aggiunge il proprio punto alla cella e SandFly legge i punti, per esempio «i punti 1 4». Premi di nuovo un tasto per togliere il suo punto. Space digita la cella, oppure uno spazio se non ci sono punti. Backspace svuota la cella e SandFly annuncia «Nessun punto». Le tastiere che non registrano più tasti contemporaneamente, come quelle di alcuni telefoni con tastiera, usano questo metodo per digitare in braille.

Space digita uno spazio e Backspace e Delete eliminano. Enter termina la parola digitata in braille e inserisce una nuova riga nei campi con più righe, come quelli dei messaggi. Negli altri campi, per esempio quelli di ricerca, ha lo stesso effetto che ha senza l'input braille. Con **Il tasto Invio invia i messaggi** attiva, Enter in un campo dei messaggi invia il messaggio. Gli altri tasti terminano la parola digitata in braille e poi eseguono la loro azione. I tasti delle lettere che non sono tasti braille digitano le rispettive lettere. I tasti con Shift, Alt, Ctrl o un altro modificatore vanno all'app e a SandFly come quando l'input braille è disattivato.

**Attiva o disattiva l'input braille**, nella categoria dei comandi **Modifica del testo**, attiva o disattiva l'impostazione. SandFly annuncia «Input braille attivo» o «Input braille disattivato». Il comando non ha una scorciatoia predefinita. Puoi assegnarla in **Scorciatoie da tastiera**.

SandFly legge le celle e le parole secondo l'impostazione **Eco della tastiera Braille**. Consulta [](#typing-keyboard-echo). Puoi usare l'input braille nei campi di testo, esclusi i campi per numeri, telefono e data.

#### Abbreviazioni {#keyboards-abbreviations}

Con la tastiera SandFly, premi Space o Enter dopo un'abbreviazione per sostituirla con il testo che rappresenta. SandFly legge il testo. In mezzo può esserci anche la punteggiatura. Per esempio, td. seguito da Space digita "today. ".

- **Digitazione** > **Tastiera fisica** > **Contrazioni UEB**, disattivata per impostazione predefinita: puoi digitare le contrazioni di Unified English Braille usando le lettere delle relative celle. Sono i segni alfabetici di parola, per esempio b per but, c per can e x per it, poi ch per child, sh per shall, th per this, wh per which, ou per out, st per still ed en per enough, e le forme abbreviate, per esempio td per today, abv per above e brl per braille. Per digitare una cella di contrazione all'interno di una forma abbreviata, usa le lettere della cella, per esempio sch per such, shd per should e themvs per themselves. Le contrazioni che contengono celle diverse dalle lettere, come punti 5-6 + n per -ation, non sono disponibili con questo metodo. Le forme abbreviate bet, ben e alt sono escluse perché sono parole a sé.
- **Digitazione** > **Tastiera fisica** > **Abbreviazioni** elenca le abbreviazioni che aggiungi. Per aggiungerne una, scegli **Aggiungi un'abbreviazione**. Inserisci da 1 a 32 lettere in **Abbreviazione** e fino a 500 caratteri su una sola riga in **Testo**. Seleziona un'abbreviazione per accedere a **Modifica** o **Rimuovi**. Le tue abbreviazioni hanno la precedenza sulle contrazioni UEB. Per impedire l'espansione di una contrazione, aggiungila come abbreviazione con lo stesso testo, per esempio st per st.

Un'abbreviazione digitata in minuscolo si espande così com'è. Se la digiti con l'iniziale maiuscola, si espande con la maiuscola solo a inizio frase, per esempio B per But. Le abbreviazioni digitate tutte in maiuscolo, come TD, restano come le hai digitate. Un'abbreviazione si espande solo dopo uno spazio, virgolette o parentesi di apertura, oppure all'inizio del testo. Quindi e.g. e 4th restano come li hai digitati. Ai segni di parola e alle forme abbreviate puoi aggiungere 's, 'd, 'll, 're e 've, per esempio y'll per you'll e x's per it's.

Per annullare un'espansione, premi Backspace subito dopo. Torna l'abbreviazione così come l'hai digitata, con lo spazio, e SandFly annuncia «td, espansione annullata».

Con **Pronuncia suggerimento** attiva, la tastiera legge il testo dell'abbreviazione mentre la digiti. **Correzione automatica** lascia le abbreviazioni come le hai digitate. Le abbreviazioni non vengono usate nei campi per password, indirizzi di posta elettronica, indirizzi web e numeri, né in quelli impostati senza suggerimenti.

Con **Braille** > **Tastiera braille** > **Espandi le abbreviazioni** attiva, anche la tastiera braille sullo schermo espande le tue abbreviazioni, senza le contrazioni UEB. Consulta [](#braille-keyboard-abbreviations).

#### Cercare emoji e scegliere simboli {#keyboards-emoji}

**Cerca emoji** e **Scegli un simbolo** aprono un elenco nel campo di testo in modifica:

1. Esegui **Cerca emoji** o **Scegli un simbolo**. SandFly annuncia «Ricerca di emoji» o «Simboli». I caratteri che hai scelto più di recente compaiono per primi.
2. Digita parole del nome del carattere, per esempio "thumbs up". Ogni parola digitata deve corrispondere all'inizio di una parola del nome. I nomi delle emoji sono nella lingua del telefono.
3. Premi le frecce oppure Tab e Shift + Tab per spostarti tra le corrispondenze. SandFly legge ogni corrispondenza e la sua posizione, per esempio «1 di 5».
4. Premi Enter per digitare il carattere.

Alt + Space passa dalla ricerca di emoji all'elenco di simboli e viceversa. Backspace elimina l'ultima lettera digitata e, quando non c'è testo, chiude l'elenco. Anche Back o Escape chiude l'elenco. Se non stai usando la tastiera SandFly in un campo di testo, i comandi annunciano «Richiede la tastiera SandFly in un campo di testo».

Nelle mappe per telefoni con tastiera, **Cerca emoji** è tasto SandFly + O e **Scegli un simbolo** è Alt + Space durante la modifica. Anche sullo Zinwa Q25, Alt + Space apre l'elenco dei simboli. Quando il tasto SandFly è Alt, tasto SandFly + O digita un carattere in un campo di testo. Per la ricerca di emoji, premi Alt + Space, poi di nuovo Alt + Space. Nelle altre mappe, puoi assegnare questi comandi in **Scorciatoie da tastiera**, nella categoria **Modifica del testo**.

#### Modalità di modifica {#keyboards-editing-mode}

**Attiva o disattiva la modalità di modifica** attiva la modalità di modifica nel campo di testo in modifica. SandFly annuncia «Modalità di modifica attivata». In questa modalità, i singoli tasti spostano il cursore e modificano il testo senza digitare caratteri. SandFly legge gli spostamenti:

- J e L, oppure Left Arrow e Right Arrow: carattere precedente e successivo.
- I e K, oppure Up Arrow e Down Arrow: riga precedente e successiva.
- U e O: parola precedente e successiva.
- Alt + J e Alt + L: inizio e fine della riga. Alt + I e Alt + K: inizio e fine del testo.
- T e B: inizio e fine del testo.
- Home ed End: inizio e fine della riga. Con Ctrl: inizio e fine del testo.
- Shift con un comando di spostamento seleziona il testo. S avvia la selezione e SandFly annuncia «Selezione attivata». Premi di nuovo S per terminare la selezione.
- A seleziona tutto, C copia, X taglia e V incolla.
- Z annulla, Shift + Z ripete.
- R legge la selezione o, se non hai selezionato nulla, la riga.
- I tasti di eliminazione eliminano.
- Enter, Escape o Back disattivano la modalità di modifica.

Gli altri tasti usati per digitare non producono effetti in modalità di modifica. In un campo password, R annuncia «Non letto nei campi password» e C copia il testo senza leggerlo. La modalità di modifica richiede la tastiera SandFly. Nelle mappe per telefoni con tastiera, la scorciatoia è tasto SandFly + C, oppure tasto SandFly + Shift + Enter se il tasto SandFly è Alt.

#### Correzione automatica e suggerimenti di parole {#keyboards-word-suggestions}

La tastiera SandFly può correggere la parola che digiti e suggerirti parole. Entrambe le funzioni sono disattivate per impostazione predefinita, in **Digitazione** > **Tastiera fisica**:

- **Correzione automatica**: se digiti Space, un segno di punteggiatura o Enter dopo una parola scritta male, SandFly la sostituisce con la correzione e la legge, per esempio «receive, corretto». Le parole con l'iniziale maiuscola a metà frase, con maiuscole dopo la prima lettera e quelle digitate tutte in maiuscolo rimangono come le hai scritte. Anche le parole scritte correttamente, come gestures e swipes, rimangono come le hai digitate. In inglese, i, im e dont diventano I, I'm e don't.
- **Suggerimenti di parole**: mentre digiti una parola, Up Arrow e Down Arrow passano tra le correzioni e le parole più lunghe che iniziano con ciò che hai digitato, per esempio «keyboard, 1 di 8» per "keyb". Sullo Zinwa Q25, il trackpad invia questi tasti. Enter o un clic sul trackpad digita il suggerimento seguito da uno spazio. Space o un segno di punteggiatura lo digita seguito da quel carattere. Back o Escape chiude l'elenco e mantiene la parola come l'hai digitata. Qualsiasi altro tasto chiude l'elenco ed esegue la propria azione, quindi Backspace elimina una lettera e il tasto di una lettera la digita. Quando non stai digitando una parola, per esempio dopo Space, un segno di punteggiatura o uno spostamento del cursore, Up Arrow e Down Arrow si spostano nel testo come di consueto.
- **Suggerimenti della parola successiva**: dopo una parola e uno spazio, o all'inizio di una frase, i comandi **Suggerimento di parola successivo**, **Suggerimento di parola precedente** e **Digita suggerimento di parola** e il controllo di lettura **Suggerimenti di parole** permettono di passare tra le parole che più probabilmente vengono dopo, per esempio "you" dopo "thank". **Digita suggerimento di parola** digita la parola con uno spazio. In quel punto, Up Arrow e Down Arrow continuano a spostarsi nel testo. Funziona mentre **Suggerimenti di parole** è attiva e richiede il modello contestuale della lingua, che trovi nel dizionario scaricato. Imposta **Digitazione** > **Ortografia** > **Controllo ortografico** su **Dizionario scaricato** e scegli **Scarica dizionario**. Il modello contestuale rimane disponibile anche quando scegli un altro correttore ortografico. Se manca, SandFly annuncia «Nessun suggerimento».

**Pronuncia suggerimento**: mentre digiti una parola, la tastiera legge con un tono più grave la correzione che Space digiterebbe, per esempio «receive, correzione», oppure il primo suggerimento, per esempio "keyboard" per "keyboa". Continua a digitare per conservare la parola, premi Down Arrow per altri suggerimenti oppure Space per accettare la correzione. Il tasto successivo interrompe l'annuncio. Puoi scegliere quando annunciarlo:

- **Immediatamente**: dopo ogni tasto, subito dopo l'eco del tasto o immediatamente se l'eco tastiera è disattivato.
- Da 0,25 a 3 secondi: quando smetti di digitare all'interno della parola per l'intervallo scelto. Il valore predefinito è 1 secondo.
- **Disattivato**: non annuncia i suggerimenti.

L'impostazione si applica mentre **Correzione automatica** o **Suggerimenti di parole** è attiva.

**Invio digita il suggerimento pronunciato**, disattivata per impostazione predefinita: dopo l'annuncio di una correzione o di un suggerimento, Enter digita la parola seguita da uno spazio, purché tu non riprenda a digitare o non sposti il cursore. Sullo Zinwa Q25 un clic sul trackpad invia Enter, quindi digita la parola. Un secondo Enter arriva all'app, per esempio per inviare un messaggio. Dopo l'annuncio, Down Arrow apre l'elenco sul suggerimento successivo a quello pronunciato. Con l'interruttore disattivato, Enter va all'app come prima e il primo Down Arrow apre l'elenco sul primo suggerimento, mentre il primo Up Arrow lo apre sull'ultimo.

Uno scorrimento sul trackpad invia due o più pressioni di frecce. Nell'elenco, le pressioni nella stessa direzione a meno di 0,1 secondi di distanza producono un solo spostamento.

Per annullare una correzione, premi Backspace subito dopo. SandFly pronuncia la parola come l'hai digitata, per esempio «recieve, correzione annullata», e quella parola non sarà più corretta.

Le parole che digiti e scegli compaiono prima tra i suggerimenti. Le parole apprese e quelle di cui hai annullato la correzione sono conservate solo sul telefono, separatamente per ogni lingua. **Elimina parole apprese** le elimina dopo che confermi. SandFly non apprende parole nei campi password e in quelli che disattivano l'apprendimento, per esempio durante la navigazione privata.

**Lingua dell'elenco di parole** imposta la lingua delle parole. Puoi scegliere **Lingua del sistema**, il valore predefinito, oppure inglese (Stati Uniti), inglese (Regno Unito), tedesco, spagnolo, francese, portoghese (Brasile), portoghese (Portogallo), ungherese, turco, russo, ucraino o arabo. Ogni lingua compare con il proprio nome, per esempio Deutsch. Se manca un elenco di parole per la lingua di sistema, non ci sono correzioni o suggerimenti finché non ne scegli una. Le correzioni tengono conto dei tasti del layout della tastiera. Hanno la precedenza le correzioni che sostituiscono una lettera con quella del tasto vicino. Viene corretta anche una lettera digitata senza accento, per esempio fur al posto di für.

**Digitazione** > **Ortografia** contiene le impostazioni del controllo ortografico, che si applicano alla tastiera SandFly, al controllo degli errori, alla tastiera braille e alla tastiera per la scrittura a mano, con o senza una tastiera fisica. **Controllo ortografico** stabilisce cosa verifica l'ortografia di una parola. Puoi scegliere **Controllo ortografico di Android**, il valore predefinito, cioè il correttore scelto nelle impostazioni di Android, per esempio quello di Gboard, **Dizionario scaricato**, un dizionario Hunspell da 0,5 a 9 MB che scarichi in SandFly, oppure **Disattivato**, per usare solo l'elenco di parole. La maggior parte dei correttori Android accetta tutte le parole digitate con un'altra tastiera. Quello di Gboard esegue il controllo solo mentre usi Gboard, mentre quello di Samsung accetta tutte le parole. SandFly lo verifica con una parola inventata. Se il correttore l'accetta, SandFly usa solo l'elenco di parole. **Lingua del controllo ortografico** stabilisce quale lingua controllare. Puoi scegliere **Lingua dell'elenco di parole**, il valore predefinito, oppure una delle lingue degli elenchi di parole, per esempio l'inglese (Regno Unito) su un telefono impostato sull'inglese (Stati Uniti). Con **Dizionario scaricato**, scegli **Scarica dizionario**, che indica la lingua e le dimensioni prima di scaricarlo. Fino al download, il controllo ortografico non viene eseguito. Insieme al dizionario viene scaricato un modello contestuale della lingua, da 1 a 2 MB, che ordina le correzioni in base alla parola precedente, qualunque sia il correttore scelto. **Elimina dizionario** elimina entrambi. Con **Dizionario scaricato**, il dizionario trova anche le parole scritte male per il controllo di lettura **Correttore automatico**, gli avvisi di errore e il menu dei suggerimenti, anche nella tastiera braille. La tastiera per la scrittura a mano mette al primo posto tra le interpretazioni una parola scritta correttamente. Negli altri casi, queste funzioni usano il correttore di Android, se disponibile, come di consueto. Se scegli un'altra opzione, non viene scaricato nulla.

La correzione automatica e i suggerimenti di parole non sono usati nei campi per password, indirizzi di posta elettronica, indirizzi web e numeri, né in quelli impostati senza suggerimenti.

La tastiera braille usa gli stessi elenchi per i propri suggerimenti di parole, che hanno un'impostazione separata. Consulta [](#braille-keyboard-suggestions).

Se non hai i tasti freccia, usa i comandi **Suggerimento di parola successivo**, **Suggerimento di parola precedente** e **Digita suggerimento di parola** nella categoria **Modifica del testo**. Non hanno scorciatoie predefinite. Puoi assegnarle in **Scorciatoie da tastiera**, dove **Solo durante la modifica** conserva il funzionamento normale dei tasti altrove, oppure puoi assegnare i comandi a gesti. **Digita suggerimento di parola** digita l'ultimo suggerimento pronunciato o il primo suggerimento per la parola digitata. Con il tocco, aggiungi il controllo di lettura **Suggerimenti di parole** nel gruppo **Azioni per l'elemento corrente** di **Controlli di lettura**. Mentre digiti una parola, scorri verso l'alto o verso il basso per passare tra i suggerimenti e tocca due volte per digitare quello pronunciato da SandFly. Il controllo è disattivato per impostazione predefinita e richiede Android 11 o successivo.

#### Lingue della tastiera {#keyboards-languages}

Per digitare in più lingue con la tastiera SandFly, seleziona almeno due lingue in **Digitazione** > **Tastiera fisica** > **Lingue della tastiera**. Sono le stesse lingue degli elenchi di parole.

Mentre digiti in un campo di testo con la tastiera SandFly, Ctrl + Space passa alla lingua successiva e Ctrl + Shift + Space a quella precedente. SandFly pronuncia il nome della lingua, per esempio «Español». La lingua diventa quella di **Lingua dell'elenco di parole**. La correzione automatica e i suggerimenti usano quindi le sue parole, come il controllo ortografico mentre **Lingua del controllo ortografico** è impostata su **Lingua dell'elenco di parole**. L'eco tastiera dei caratteri e delle parole che digiti ed elimini viene letto con la voce della lingua, se la lingua è in **Voce** > **Voci per lingua** e **Cambia lingua automaticamente** è attiva. Consulta [](#speech-voices-by-language).

Da Android 14 in poi, la tastiera SandFly ha una voce per ognuna di queste lingue nel selettore delle tastiere di Android. Il layout della tastiera fisica cambia con la lingua. Se la **Lingua dell'elenco di parole** non è selezionata tra le lingue della tastiera, passa alla prima lingua selezionata. Per una tastiera senza un proprio layout, Android sceglie quello della lingua, per esempio il layout spagnolo per Español. Per sceglierne un altro, apri **Digitazione** > **Tastiera fisica** > **Impostazioni della tastiera fisica di Android**, seleziona la tastiera e scegli un layout per ciascuna lingua della tastiera SandFly. Puoi cambiare lingua anche scegliendo una lingua della tastiera SandFly nel selettore delle tastiere di Android. Nelle versioni precedenti di Android, per ogni lingua resta in uso lo stesso layout scelto nelle impostazioni di Android.

Se hai selezionato meno di due lingue, se usi un'altra tastiera o se sei in una delle app in **Scorciatoie da tastiera** > **Ctrl nelle app**, Ctrl + Space va all'app e ad Android come prima. Una scorciatoia assegnata a Ctrl + Space nella tua mappa ha la precedenza. Se Ctrl è il tasto SandFly, Ctrl + Space è una scorciatoia con il tasto SandFly. I comandi **Lingua della tastiera successiva** e **Lingua della tastiera precedente**, nella categoria **Modifica del testo**, equivalgono a Ctrl + Space e Ctrl + Shift + Space. Non hanno scorciatoie predefinite. Puoi assegnarle in **Scorciatoie da tastiera** oppure assegnare i comandi a gesti. Funzionano quando la tastiera SandFly è in uso, anche fuori dai campi di testo.

#### Campi password {#keyboards-passwords}

Android fornisce agli screen reader solo punti elenco per il testo di un campo password, quindi SandFly annuncia «punto elenco» per ciascun carattere digitato. Quando è impostato il suono **Carattere digitato in un campo password** e i suoni sono attivi, viene riprodotto quel suono al posto dell'annuncio, eccetto con la tastiera braille. Consulta [](#sound-themes-event-sounds). La tastiera SandFly legge il contenuto del campo in cui digita e SandFly può annunciare i caratteri in due modi.

**Digitazione** > **Tastiera fisica** > **Pronuncia i caratteri delle password** è disattivata per impostazione predefinita. Se la attivi, in un campo password in modifica con la tastiera SandFly, SandFly annuncia:

- Ogni carattere digitato, per esempio «P maiuscola», «chiocciola» o «1». I caratteri vengono nominati come negli altri campi di testo. Per le lettere maiuscole, segue **Preferenze di lettura** > **Lettere maiuscole**.
- Ogni carattere eliminato con Backspace o Delete, per esempio «a eliminato».
- Il carattere attraversato dal cursore con Left Arrow o Right Arrow, il trackpad o la modalità di modifica.
- Quando tieni premuto un tasto per il suo carattere Alt, il carattere digitato e quello che ha sostituito, per esempio «chiocciola ha sostituito a».

Il testo incollato o compilato automaticamente, un campo svuotato, una selezione e gli spostamenti di più di un carattere vengono annunciati come prima, usando i punti elenco.

**Fai lo spelling del campo password**, nella categoria dei comandi **Modifica del testo**, fa lo spelling dell'intero testo del campo password in modifica, indicando ciascun carattere con la sua posizione, per esempio «1 P maiuscola, 2 a, 3 chiocciola, 4 1». Per le lettere maiuscole annuncia sempre «maiuscola». Il comando funziona anche con **Pronuncia i caratteri delle password** disattivata. In un campo di testo diverso da un campo password annuncia «Non è un campo password». Se non usi la tastiera SandFly in un campo di testo, annuncia «Richiede la tastiera SandFly in un campo di testo». Nelle mappe per telefoni con tastiera, la scorciatoia è tasto SandFly + Y o, se il tasto SandFly è Alt, tasto SandFly + Shift + Space. Nelle altre mappe, assegnala in **Scorciatoie da tastiera**. Puoi anche assegnare il comando a un gesto o aggiungerlo al menu SandFly.

SandFly annuncia i caratteri delle password solo in questi due modi. Non li conserva per **Ripeti l'ultima frase pronunciata**, **Fai lo spelling dell'ultima frase pronunciata**, **Copia l'ultima frase pronunciata** o **Cronologia vocale**, e registra nel log solo il numero dei caratteri del campo.

I campi di testo standard di Android e quelli della maggior parte delle app forniscono il proprio testo alla tastiera SandFly. Se un'app non lo fornisce, SandFly annuncia «punto elenco» come di consueto e **Fai lo spelling del campo password** annuncia «Testo del campo password non disponibile».

### Altre impostazioni della tastiera {#keyboards-other-settings}

- **Digitazione** > **Eco tastiera** > **Tastiera fisica** stabilisce cosa annuncia SandFly mentre digiti su una tastiera fisica. Consulta [](#typing).
- Ogni tasto di una tastiera fisica interrompe la voce, eccetto i modificatori come Shift, Caps Lock, Num Lock e Scroll Lock e i tasti del volume. **Voce** > **Interrompi la voce durante la digitazione** stabilisce quando i caratteri digitati interrompono la voce e **Voce** > **Interrompi la voce con Invio** stabilisce se Enter la interrompe. Ctrl premuto da solo sospende o riprende la voce. Consulta [](#speech-stop).
- Backspace su una tastiera fisica riproduce il suono **Azione completata o fine raggiunta** quando il campo di testo è vuoto o il cursore è all'inizio del testo.
- Se una tastiera fisica è collegata al primo avvio di SandFly, si apre il tutorial della tastiera al posto di quello sul tocco. Se apri il tutorial in seguito con una tastiera collegata a un dispositivo con schermo tattile, SandFly offre **Tutorial sul tocco** e **Tutorial sulla tastiera**. Consulta [](#getting-started).
