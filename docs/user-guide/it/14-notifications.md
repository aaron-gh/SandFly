## Notifiche {#notifications}

SandFly legge le notifiche appena arrivano e può leggere quelle nell'area notifiche su richiesta o a un'ora prestabilita. In **Notifiche**, nelle impostazioni di SandFly, scegli quali notifiche leggere, che cosa pronunciare, con quale voce e quando. Puoi anche attivare l'elenco delle notifiche di SandFly, che può sostituire l'area notifiche.

Le chiamate in arrivo vengono annunciate indipendentemente dalle impostazioni delle notifiche. In **Preferenze di lettura** > **Annuncia chi chiama** puoi scegliere se annunciare chi chiama una volta, da due a cinque volte, per tutta la durata dello squillo oppure mai. Consulta [](#verbosity-announcements).

### Accesso alle notifiche {#notifications-access}

Alcune funzioni richiedono che tu conceda a SandFly l'accesso alle notifiche nelle impostazioni di Android:

- Lettura delle notifiche che Android non annuncia ai lettori di schermo. Vedi [](#notifications-not-announced).
- Lettura completa delle notifiche private mentre il telefono è bloccato.
- **Leggi ciò che Non disturbare consente**. Senza accesso alle notifiche, SandFly non legge le notifiche mentre la funzione Non disturbare è attiva con questa scelta.
- Interrompere la lettura di una notifica quando la rimuovi dall'area notifiche o la rimuove l'app.
- Leggere il riepilogo delle notifiche nell'area notifiche.
- L'elenco delle notifiche di SandFly.
- Terminare la chiamata in corso di un'app, come WhatsApp, con **Termina chiamata** o **Azione secondaria**. Consulta [](#commands-calls).
- Ripetere chi chiama da un'app quando è attiva l'opzione **Preferenze di lettura** > **Annuncia chi chiama**, e annunciare chi chiama al telefono a schermo bloccato quando l'app Telefono non rende questa informazione disponibile ai lettori di schermo. Consulta [](#verbosity-announcements).
- **Leggi le notifiche della schermata di blocco quando lo schermo si accende**. Consulta [](#notifications-summary).
- **Numero di notifiche**, detto quando lo schermo si accende. Consulta [](#verbosity-screen-on-off).
- **Riavvolgi** e **Avanti veloce** nella maggior parte delle app. Senza accesso alle notifiche, questi comandi inviano il tasto multimediale di riavvolgimento o avanzamento rapido, utilizzato da poche app.

Per concedere l'accesso, scegli **Attiva l'accesso alle notifiche** nella schermata **Quando leggere**, **Interrompere la lettura** o **Riepilogo e ora**, poi attiva SandFly nell'elenco. La voce compare solo quando SandFly non ha accesso alle notifiche. SandFly si collega alle notifiche soltanto mentre è attivo.

### Attivare o disattivare la lettura delle notifiche {#notifications-speech-on-off}

**Notifiche** > **Pronuncia le notifiche** attiva o disattiva la lettura delle nuove notifiche. È attivo per impostazione predefinita. Con l'opzione disattivata, le chiamate in arrivo vengono comunque annunciate in base a **Preferenze di lettura** > **Annuncia chi chiama**.

Puoi anche attivare o disattivare la lettura delle notifiche con:

- Il riquadro delle impostazioni rapide **Lettura delle notifiche**.
- Il comando **Attiva o disattiva la lettura delle notifiche**, che puoi assegnare a un gesto o a una scorciatoia da tastiera. SandFly dice «Lettura delle notifiche ad alta voce abilitata» o «Lettura delle notifiche ad alta voce disabilitata».
- Un'app di automazione. Consulta [](#notifications-automation).

### Comandi per le notifiche {#notifications-commands}

La categoria **Notifiche** in **Comandi** ha:

- **Leggi le notifiche**: legge le notifiche nell'area notifiche secondo le impostazioni in **Riepilogo e ora**. Consulta [](#notifications-summary).
- **Leggi di nuovo l'ultima notifica**: ripete l'ultima notifica letta da SandFly. SandFly dice «Nessuna notifica è stata letta» quando non ce n'è.
- **Interrompi la lettura della notifica**: interrompe la lettura in corso e annulla quella delle notifiche in coda.
- **Attiva o disattiva la lettura delle notifiche**
- **Annunci orari attivati o disattivati**: imposta **Annuncia l'ora ogni** su **Disattivato**, o torna all'intervallo precedente, o a 1 ora quando non ne era impostato nessuno. SandFly dice "Annunci orari attivati" o "Annunci orari disattivati".

Puoi assegnarli a gesti, scorciatoie da tastiera e altri input. Consulta [](#commands).

Se esegui un gesto, usi una scorciatoia da tastiera o premi un tasto mentre SandFly legge una notifica, la lettura si interrompe e SandFly annuncia l'esito del gesto o del tasto.

### Scegliere che cosa viene pronunciato {#notifications-reading}

**Notifiche** > **Lettura delle notifiche** imposta cosa dice SandFly per una notifica e come. Sotto **Ciò che viene detto**:

- **Formato della lettura**: il testo che SandFly dice per ogni notifica, composto da segnaposto: `{app}`, `{title}`, `{text}`, `{content}` (il testo intero), `{bigtext}`, `{subtext}`, `{ticker}`, `{category}` e `{time}`. Il valore predefinito è `{category}, {title}, {text}`.
- **Lettura delle notifiche private**: cosa dice SandFly al posto del contenuto di una notifica privata, con i segnaposto `{app}`, `{category}` e `{time}`. Il valore predefinito è `{app}`.

In **Testo**:

- **Ometti le emoji**: le emoji nelle notifiche non vengono lette. Disattivato per impostazione predefinita.
- **Leggi le maiuscole come parole**: le parole tutte in maiuscolo vengono lette come parole. Alcuni motori vocali altrimenti le pronunciano lettera per lettera. Disattivato per impostazione predefinita.
- **Leggere numeri lunghi cifra per cifra**: numeri come codici e numeri di telefono vengono letti una cifra alla volta. Disattivato per impostazione predefinita. **Numero minimo di cifre in un numero lungo** imposta da quante cifre, da 3 a 10, un numero viene letto così. Il valore predefinito è 5.
- **Link**: **Leggi tutto il link**, il valore predefinito, **Leggi solo il sito**, **Pronuncia il testo sotto** o **Ometti**. **Testo detto al posto di un link** è il testo per **Pronuncia il testo sotto**.
- **Salta le notifiche senza testo**: le notifiche senza testo non vengono lette. Disattivato per impostazione predefinita.

In **Lunghezza**, ogni opzione è **Disattivato** per impostazione predefinita:

- **Numero massimo di parole**: legge fino a 5, 10, 15, 20, 30, 50 o 100 parole.
- **Numero massimo di frasi**: legge fino a 1, 2, 3 o 5 frasi.
- **Numero massimo di caratteri di testo**: legge fino a 50, 100, 200, 300, 500 o 1000 caratteri.
- **Smetti di leggere dopo**: interrompe una notifica dopo 5-60 secondi.

Sotto **Tempistica**:

- **Attesa prima della lettura**: attende fino a 10 secondi prima di leggere una notifica. **Disattivato** per impostazione predefinita.
- **Quando viene letta un'altra notifica**: cosa succede quando arriva una notifica mentre ne viene letta un'altra: **Leggi dopo**, quella predefinita, **Interrompi**, oppure **Non leggere la nuova**.
- **Rileggi finché lo schermo non si accende**: ripete, ogni 1-30 minuti, le notifiche arrivate mentre lo schermo era spento, fino all'accensione dello schermo. **Disattivato** per impostazione predefinita.

Per le impostazioni vocali in questa schermata, consulta [](#notifications-voice).

### Voce delle notifiche {#notifications-voice}

Sotto **Notifiche** > **Lettura delle notifiche** > **Voce**:

- **Voce**: legge le notifiche con uno dei tuoi profili vocali, con tutte le sue impostazioni, come un altro motore vocale, velocità e tono. Il valore predefinito è **La voce di SandFly**.
- **Profili vocali**: apre i profili vocali, dove puoi crearli e modificarli. Consulta [](#speech-voice-profiles).
- **Leggi durante il parlato di SandFly con una voce diversa**: vedere sotto. Disattivato per impostazione predefinita.
- **Canale audio delle notifiche**: il canale di riproduzione delle notifiche. Puoi scegliere **Uguale al canale audio di SandFly**, il valore predefinito, **Volume Accessibilità**, **Volume multimediale**, **Volume delle notifiche**, **Volume della suoneria**, **Volume sveglia** o **Volume chiamata, auricolare**. **Uguale al canale audio di SandFly** segue **Uscita audio** > **Canale audio di SandFly**. Consulta [](#sound-speech-volume). Con un altro canale, le notifiche lette con la voce di SandFly usano una connessione propria al motore di sintesi e attendono che finisca il parlato in corso, anche con **Leggi durante il parlato di SandFly con una voce diversa** attiva. I riepiloghi, l'ora e il livello della batteria pronunciati con la voce delle notifiche usano la stessa connessione e la stessa coda. La voce delle notifiche non conta come audio di un'altra app: non ferma o silenzia il parlato di SandFly, **Durante la riproduzione di contenuti multimediali** non si applica e sul canale delle chiamate i tasti del volume non si comportano come durante una chiamata. La voce viene riprodotta sul dispositivo che Android usa per quel canale, indipendentemente dalla scelta in **Uscita audio**, e l'altro audio non viene abbassato. Ai canali notifiche, suoneria e sveglia si applicano la modalità silenziosa e Non disturbare secondo le regole di Android per ciascun canale. Il suono che precede le notifiche usa il volume dei suoni di SandFly.
- **Rileva la lingua**: dice ogni notifica nella lingua in cui è scritta. Richiede **Voce** > **Cambia lingua automaticamente**. Consulta [](#speech-languages). Disattivato per impostazione predefinita.
- **Suono prima delle notifiche**: riproduce un suono prima di ogni notifica. Disattivato per impostazione predefinita.

Le app e le regole possono avere una propria voce. Consulta [](#notifications-apps) e [](#notifications-rules).

Come vengono lette le notifiche con voci diverse:

- Una notifica con lo stesso profilo vocale di SandFly viene letta dopo il parlato in corso, nella stessa coda.
- Anche una notifica con una voce diversa attende la fine del parlato in corso, fino a 45 secondi, per evitare che due voci parlino insieme. Con **Leggi durante il parlato di SandFly con una voce diversa** attiva, viene letta subito sopra il parlato in corso.
- **Leggi durante il parlato di SandFly con una voce diversa** non si applica mentre **Leggi solo lo stato attivo spostato dall'utente** si applica all'app in primo piano o mentre un assistente o una chiamata riproduce l'audio. Consulta [](#verbosity-own-speech).
- Mentre si applica **Silenzioso durante la registrazione**, in **Voce**, non viene letta alcuna notifica. Vedi [](#speech).
- Quando le notifiche per voci diverse arrivano insieme, ognuna attende quella precedente.

Se il motore di un profilo vocale fallisce, SandFly legge la notifica con la propria voce.

### Impostazioni per app {#notifications-apps}

**Notifiche** > **App** imposta la modalità di lettura delle notifiche di ciascuna app.

- **Altre app**: come SandFly legge le notifiche delle app senza impostazioni proprie: **Leggi**, l'impostazione predefinita, **Solo nome dell'app**, o **Non leggere**.
- **App**: elenca per nome le app nel launcher, le app con impostazioni proprie e quelle nella cronologia. Per ciascuna puoi aprire le relative impostazioni.

Per un'app:

- **Notifiche**: **Come altre app**, il valore predefinito, **Leggi**, **Solo nome dell'app**, **Leggi prima** o **Non leggere**. Con **Solo nome dell'app** non viene mai letto il contenuto della notifica. Le notifiche di un'app con **Leggi prima** interrompono la notifica in lettura.
- **Nome parlato**: il nome dell'app pronunciato da SandFly.
- **Tempo tra le notifiche di un'app**: il tempo più breve tra due notifiche dell'app che vengono lette. **Come altre app** utilizza l'impostazione in **Ripetizioni**.
- **Formato della lettura**: un formato vocale per l'app. Consulta [](#notifications-reading).
- **Voce**: **Come altre app**, **La voce di SandFly** o un profilo vocale, come quello con un altro motore vocale.
- **Reimposta**: rimuove le impostazioni dell'app. Compare solo per le app con impostazioni proprie.

### Parole e sostituzioni {#notifications-words}

**Notifiche** > **Parole e sostituzioni** ha quattro elenchi. Ogni elemento può essere un'espressione regolare.

- **Leggere solo le notifiche contenenti**: quando la lista contiene parole vengono lette solo le notifiche che ne contengono una.
- **Non leggere le notifiche contenenti**: le notifiche che contengono una di queste parole non vengono lette.
- **Leggere solo il nome dell'app per le notifiche contenenti**: per le notifiche che contengono una di queste parole viene detto solo il nome dell'app.
- **Pronuncia diversa**: testo che SandFly pronuncia altrimenti, ad esempio «lol» come «laughing». Ogni sostituzione ha **Testo**, **Pronuncia come**, **Solo parole intere** (attivo per impostazione predefinita) ed **Espressione regolare**.

Per aggiungere una parola, scegli **Aggiungi una parola** nell'elenco corrispondente, inserisci il testo e conferma con **OK**. Per aggiungere una sostituzione, scegli **Aggiungi una sostituzione**. Scegli una voce per accedere a **Modifica** o **Rimuovi**.

### Tipi di notifiche {#notifications-kinds}

**Notifiche** > **Tipi di notifiche** esclude i tipi di notifiche:

- **Salta i lettori multimediali**: attivo per impostazione predefinita.
- **Salta le notifiche in corso**: come navigazione e timer.
- **Salta le notifiche delle app in esecuzione**: come una VPN o un registratore.
- **Salta le notifiche di avanzamento**
- **Salta i riepiloghi del gruppo**: ad esempio "3 nuovi messaggi".
- **Salta le notifiche a bassa priorità**
- **Salta le notifiche di sistema**

Tutti tranne **Salta i lettori multimediali** sono disattivati per impostazione predefinita.

### Quando leggere {#notifications-when}

**Notifiche** > **Quando leggere** imposta le condizioni in cui vengono lette le notifiche:

- **Mentre lo schermo è acceso**: attivo per impostazione predefinita.
- **Mentre lo schermo è spento**: disattivato per impostazione predefinita.
- **Mentre il telefono è bloccato**: attivo per impostazione predefinita.
- **Cuffie**: **Leggi ad alta voce con o senza cuffie**, il valore predefinito, **Solo con le cuffie** o **Solo senza cuffie**.
- **Durante la riproduzione di contenuti multimediali**: **Leggi**, il valore predefinito, **Metti in pausa i contenuti multimediali durante la lettura**, o **Non leggere**.
- **Non disturbare**: **Non leggere nessuna**, **Leggi ciò che Non disturbare consente**, il valore predefinito o **Leggi tutto**. **Leggi ciò che Non disturbare consente** necessita dell'accesso alle notifiche.
- **Mentre lo schermo viene toccato**: **Leggi subito**, **Leggi quando il tocco termina**, il valore predefinito, o **Non leggere**. Con **Leggi quando il tocco termina**, le notifiche che arrivano mentre tocchi lo schermo vengono lette mezzo secondo dopo che smetti di toccarlo e comunque entro 10 secondi dall'arrivo della prima.
- **Durante le chiamate**: legge le notifiche durante le chiamate. Disattivato per impostazione predefinita.
- **Non in modalità silenziosa**: disattivato per impostazione predefinita.
- **Non in modalità vibrazione**: disattivato per impostazione predefinita.
- **Non in modalità auto**: come con Android Auto, che legge autonomamente le notifiche. Disattivato per impostazione predefinita.
- **Ore tranquille**: nessuna notifica viene letta tra **Inizio** e **Fine**. Disattivato per impostazione predefinita; gli orari predefiniti sono 22:00 e 07:00.

### Regole {#notifications-rules}

**Notifiche** > **Regole** permette di cambiare come vengono lette le notifiche in determinate circostanze. Una regola ha condizioni e azioni. Se le condizioni sono soddisfatte, le azioni si applicano alla notifica. Una regola senza condizioni si applica a tutte le notifiche. La voce di una regola prevale sulla voce scelta per l'app.

Per aggiungere una regola:

1. Scegli **Aggiungi una regola**, inserisci un nome e conferma con **OK**. Puoi anche scegliere **Aggiungi una regola da un modello** e selezionare un modello.
2. In **Quando**, seleziona **Aggiungi una condizione** e scegli una condizione.
3. In **Poi**, seleziona **Aggiungi un'azione** e scegli un'azione.

Una regola ha:

- **Nome**
- **Attivata**
- **Condizioni**: **Tutte le condizioni devono essere soddisfatte** o **Almeno una condizione deve essere soddisfatta**.
- **Quando**: le condizioni. Seleziona una condizione per **Modifica**, **Inverti la condizione** per soddisfarla quando non lo è, ad esempio "Lo schermo è spento" al posto di "Lo schermo è acceso", oppure **Rimuovi**.
- **Poi**: le azioni. Seleziona un'azione per rimuoverla.
- **Elimina la regola**

Le condizioni sono **Dispositivo Bluetooth**, con un dispositivo scelto o **Qualsiasi dispositivo**, **Cuffie cablate**, **Rete Wi-Fi** per nome, **Ora del giorno** con **Da**, **Fino alle** e **Giorni**, **Schermo acceso**, **Telefono bloccato**, **Notifica da un'app**, **App in primo piano**, **La notifica contiene** con un testo o un'espressione regolare, **Livello della batteria inferiore a** con una percentuale, **In carica**, **Orizzontale**, **Modalità silenziosa o vibrazione** e **Riproduzione multimediale**. **Dispositivo Bluetooth** richiede l'autorizzazione per i dispositivi nelle vicinanze su Android 12 e successivi. **Rete Wi-Fi** richiede l'autorizzazione alla posizione. SandFly chiede l'autorizzazione quando aggiungi la condizione.

Le azioni sono **non leggere**, **leggere solo il nome dell'app**, **leggere per intero, anche se privata**, **usare un formato vocale**, **leggere fino a un certo numero di parole**, **leggere senza limiti di lunghezza**, **mantenere le emoji**, **tenere uniti i numeri**, **leggere per prima**, **leggere anche durante le ore tranquille e negli altri momenti in cui le notifiche non vengono lette** e **leggere con un profilo vocale**.

I modelli sono **Solo con le cuffie**, **Silenzio di notte** (dalle 22:00 alle 07:00), **Solo con lo schermo spento**, **Solo il nome dell'app quando il telefono è bloccato** e **Breve quando non è in carica** (fino a 15 parole).

### Gestire le notifiche ripetute {#notifications-repeats}

**Notifiche** > **Ripetizioni** gestisce le notifiche che ritornano e le app che ne pubblicano molte:

- **Salta la stessa notifica per**: una notifica con lo stesso testo di quella letta entro questo tempo non viene letta. Le scelte sono **Disattivato**, l'impostazione predefinita, da 10 secondi a 1 ora, e **Fino al riavvio di SandFly**.
- **I numeri contano come uguali**: le notifiche che differiscono solo nei numeri, come la percentuale di download, contano allo stesso modo. Disattivato per impostazione predefinita.
- **Tempo tra le notifiche di un'app**: il tempo più breve tra due notifiche di un'app che vengono lette, da 5 secondi a 15 minuti. **Disattivato** per impostazione predefinita. Ogni app può averne una propria. Consulta [](#notifications-apps).
- **Ometti l'inizio ripetuto**: tralascia l'inizio che si ripete nelle notifiche di un'app, ad esempio il nome di un gruppo in una chat. Disattivato per impostazione predefinita. **Ricorda l'inizio per** imposta per quanto tempo SandFly lo ricorda, da 30 secondi a 15 minuti. Il valore predefinito è 1 minuto.

SandFly legge inoltre una notifica una sola volta quando un'app la ripubblica con lo stesso titolo e testo entro 5 secondi, o pubblica lo stesso testo come riepilogo del gruppo.

### Interrompere la lettura {#notifications-stop}

**Notifiche** > **Interrompere la lettura** imposta cosa interrompe la lettura di una notifica:

- **Scuoti per fermare**: scuoti il telefono. In **Intensità dello scuotimento** scegli **Leggero**, **Medio** (predefinito) o **Forte**.
- **Agita la mano per fermare**: passa una mano davanti al sensore di prossimità. **Modalità tasca**, attiva per impostazione predefinita, evita che il sensore già coperto all'inizio della lettura, ad esempio quando il telefono è in tasca, la interrompa.
- **Premere entrambi i tasti del volume**
- **Interrompi all'eliminazione**: interrompe la lettura quando rimuovi la notifica dall'area notifiche. **Anche quando la notifica viene respinta su uno smartwatch**, attiva per impostazione predefinita, la interrompe anche se rimuovi la notifica su uno smartwatch collegato.
- **Interrompi quando l'app la rimuove**

Tutti tranne **Modalità tasca** e **Anche quando la notifica viene respinta su uno smartwatch** sono disattivati per impostazione predefinita. **Interrompi all'eliminazione** e **Interrompi quando l'app la rimuove** necessitano dell'accesso alle notifiche. Queste impostazioni si applicano anche durante la lettura di un riepilogo.

### Riepilogo e ora {#notifications-summary}

In **Notifiche** > **Riepilogo e ora** puoi far leggere le notifiche presenti nell'area notifiche e far annunciare l'ora a intervalli regolari. In **Riepilogo**:

- **Attiva l'accesso alle notifiche**: l'accesso è necessario per i riepiloghi. Compare solo se SandFly non ha ancora quell'accesso.
- **Leggi le notifiche adesso**: legge le notifiche nell'area notifiche. Richiede che SandFly sia attivo.
- **Leggi le notifiche ogni giorno**: legge le notifiche ogni giorno all'ora impostata in **Ora**, le 08:00 per impostazione predefinita.
- **Leggi le notifiche della schermata di blocco quando lo schermo si accende**: quando accendi lo schermo a telefono bloccato, SandFly legge una volta le notifiche mostrate sulla schermata di blocco, nell'ordine dell'area notifiche, dopo l'annuncio di accensione dello schermo. Legge il nome dell'app, il titolo e il testo di ciascuna notifica. Le notifiche in corso sono escluse e si applicano **App**, **Parole e sostituzioni**, **Tipi di notifiche** e **Regole**. La lettura rispetta le impostazioni della schermata di blocco di Android. Se non mostra notifiche, SandFly non ne legge. Se nasconde le notifiche silenziose, SandFly le omette. Se ne nasconde il contenuto, SandFly legge il nome dell'app secondo **Lettura delle notifiche private**. Se non ci sono notifiche o sblocchi prima il telefono, non legge nulla. Un tocco, un gesto, lo sblocco del telefono o lo spegnimento dello schermo interrompono la lettura. Disattivato per impostazione predefinita.
- **Prima il più recente**: legge prima la notifica più recente. Disattivato per impostazione predefinita.
- **Il tuo nome**: un nome per il saluto iniziale, ad esempio «Buongiorno. Sam.»
- **Pausa tra le notifiche**: da **Disattivato**, impostazione predefinita, a 5 secondi.

Un riepilogo inizia con un saluto e il numero di notifiche, ad esempio «Hai 5 notifiche», e legge per ognuna il nome dell'app, il titolo e il testo. I riepiloghi dei gruppi e le notifiche in corso vengono omessi. Si applicano **App**, **Parole e sostituzioni**, **Tipi di notifiche** e **Regole**, e le notifiche escluse da queste impostazioni non vengono contate.

Sotto **Annunci orari**:

- **Annuncia l'ora ogni**: **Disattivato**, impostazione predefinita, 15 minuti, 30 minuti, 1 ora o 3 ore.
- **Attiva Sveglie e promemoria**: apre l'impostazione disponibile da Android 12 che consente a SandFly di annunciare l'ora all'orario previsto. Senza questa autorizzazione, Android può ritardare gli annunci. Compare solo se **Annuncia l'ora ogni** ha un valore diverso da **Disattivato** e l'autorizzazione manca. SandFly apre anche questa impostazione quando scegli un intervallo in **Annuncia l'ora ogni** o attivi **Leggi le notifiche ogni giorno**, se l'autorizzazione manca.
- **Formato ora**: cosa dice SandFly, con i segnaposto `{time}`, `{date}` e `{battery}` (la percentuale della batteria). Il formato predefinito è «Sono le {time}».
- **Voce**: **Voce delle notifiche**, il predefinito, **La voce di SandFly** o un profilo vocale.
- **Ore tranquille**: l'ora non viene annunciata a intervalli tra **Inizio** e **Fine**, per impostazione predefinita le 22:00 e le 07:00. **Fine** può precedere **Inizio** per un periodo che attraversa la mezzanotte. L'annuncio all'orario di **Fine** viene comunque pronunciato. I comandi per sapere l'ora continuano a funzionare. Disattivato per impostazione predefinita.

I riepiloghi vengono letti con la voce delle notifiche.

Per farti annunciare il livello della batteria a intervalli regolari, vedi **Preferenze di lettura** > **Livello della batteria** in [](#verbosity-announcements).

### Cronologia {#notifications-history}

**Notifiche** > **Cronologia delle notifiche** elenca le ultime 100 notifiche arrivate dall'avvio di SandFly, con l'ora di arrivo, l'indicazione di lettura, il motivo di un'eventuale omissione, ad esempio «Non letta: Non disturbare», e quanto pronunciato da SandFly. La cronologia resta solo in memoria.

- **Salva la cronologia delle notifiche**: attivo per impostazione predefinita.
- **Cancella la cronologia**: cancella ogni notifica nella cronologia, dopo aver confermato quando ce n'è più di una.

Scegli una notifica per accedere a queste azioni. Le prime tre includono il nome dell'app, ad esempio «Chat»:

- **Non leggere Chat**: imposta l'app su **Non leggere**.
- **Leggi solo il nome di Chat**: imposta l'app su **Solo nome dell'app**.
- **Leggi prima Chat**: imposta l'app su **Leggi prima**.
- **Non leggere notifiche come questa**: aggiunge a **Non leggere le notifiche contenenti** un'espressione regolare corrispondente a notifiche simili.
- **Copia**: ne copia il titolo e il testo.

Per aprire la cronologia dalle impostazioni rapide del sistema, aggiungi il riquadro **Cronologia delle notifiche**. Mentre il telefono è bloccato, il riquadro apre la cronologia dopo lo sblocco.

### Testare le impostazioni {#notifications-test}

**Notifiche** > **Invia una notifica di prova** pubblica dopo 5 secondi una notifica di prova di SandFly. Nell'attesa puoi spegnere lo schermo o aprire un'altra app. SandFly la legge con le tue impostazioni. Serve l'autorizzazione a mostrare le notifiche.

### Automazione {#notifications-automation}

Le app di automazione, come Tasker o MacroDroid, possono controllare la lettura delle notifiche inviando intent broadcast a SandFly. Attiva prima **Notifiche** > **Consenti app di automazione**. Per impostazione predefinita è disattivato, perché qualsiasi app potrebbe inviare questi intent. **Notifiche** > **Automazione** elenca le azioni con il rispettivo identificatore per il broadcast, composto dal nome del pacchetto di SandFly seguito da un'azione come `.action.READ_NOTIFICATIONS`. Scegli un'azione per copiarne l'identificatore:

- **Attiva la lettura delle notifiche**
- **Disattiva la lettura delle notifiche**
- **Attiva o disattiva la lettura delle notifiche**
- **Interrompi la lettura della notifica**
- **Leggi le notifiche**

### Elenco delle notifiche di SandFly {#notifications-list}

Con **Notifiche** > **Utilizza l'elenco delle notifiche di SandFly** attivo, il comando **Notifiche** apre l'elenco di SandFly al posto dell'area notifiche di sistema. Su alcuni telefoni, ad esempio i Samsung con molte notifiche, l'area di sistema si aggiorna così spesso che la navigazione rallenta. Disattivato per impostazione predefinita. Richiede l'accesso alle notifiche.

Nella lista:

- Tocca due volte una notifica per aprirla.
- Un gruppo è un elemento. Toccalo due volte per mostrare le sue notifiche.
- Ogni notifica ha le sue azioni e, dove l'app la propone, un campo di risposta con **Invia**.
- Le notifiche multimediali mostrano **In riproduzione** o **In pausa**, con **Indietro**, **Riproduci** o **Metti in pausa** e **Avanti**.
- Di una notifica senza testo, come una notifica meteo con un proprio layout, SandFly legge il testo del layout, oppure il sottotesto, il testo informativo o quello di riepilogo.
- Le notifiche senza titolo e senza testo, che verrebbero lette solo come nome dell'app e ora della notifica, non sono elencate. Vengono elencate le notifiche multimediali.
- L'elenco esclude le notifiche che l'area di sistema nasconde: quelle delle app sospese, quelle nascoste da Non disturbare e, sui telefoni Xiaomi, quelle dei servizi in primo piano delle app di sistema Xiaomi, come Mi Connect.
- Il testo oltre circa 160 caratteri viene abbreviato. L'azione **Mostra tutto** legge il testo intero e **Mostra meno** lo abbrevia di nuovo.
- **Ignora** rimuove una notifica e **Cancella tutto** rimuove tutto ciò che può essere rimosso.
- **Impostazioni rapide** apre le impostazioni rapide.

A telefono bloccato, il comando **Notifiche** apre l'area di sistema, che rispetta le scelte della schermata di blocco. **Area notifiche di sistema** apre sempre l'area di sistema. L'elenco di SandFly si apre in una schermata propria e l'app in primo piano va in pausa. Alcune app interrompono l'operazione in corso quando vanno in pausa. Ad esempio, nelle Impostazioni l'abbinamento per il debug wireless fallisce se inserisci il codice di abbinamento dall'elenco di SandFly. In questi casi usa **Area notifiche di sistema**.

Impostazioni per l'elenco:

- **Elenca le notifiche dalla più recente, senza gruppi**: ogni notifica è un elemento a sé stante, prima la più recente, letta come app, ora, titolo e testo. Disattivato per impostazione predefinita.
- **Escludi i lettori multimediali dall'elenco delle notifiche**: lascia fuori le notifiche del lettore multimediale. Anche il conteggio delle notifiche annunciato all'accensione dello schermo le esclude. Disattivato per impostazione predefinita.
- **Dettagli della notifica**: quali parti di una notifica legge l'elenco e in quale ordine: **Titolo**, **Testo**, **Nome dell'app**, **Ora** e **In riproduzione o in pausa**. Ogni parte è una casella di controllo, tutte selezionate per impostazione predefinita, e presenta le azioni **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine** e **Sposta prima di…**.

#### Contenuti sensibili delle notifiche {#notifications-sensitive}

Da Android 15, Android nasconde alle app con accesso alle notifiche il testo che ritiene sensibile, ad esempio quello di una notifica con un codice di accesso. La notifica mostra il nome dell'app come titolo e un testo di sistema che indica che il contenuto sensibile è nascosto. In inglese il testo è «Sensitive notification content hidden».

SandFly può elencare il testo intero da quanto Android comunica ai lettori di schermo all'arrivo della notifica. Il testo non è disponibile con questo metodo se la notifica è arrivata a telefono bloccato o mentre SandFly era spento.

**Notifiche** > **Mostra i contenuti sensibili delle notifiche** consente a SandFly di ricevere il testo intero di ogni notifica. Attivando l'impostazione concedi l'operazione dell'app tramite Shizuku. Consulta [](#updates-shizuku). Senza Shizuku, esegui con adb il comando mostrato dall'impostazione e poi riapri **Notifiche**. Nel menu delle azioni dell'impostazione trovi **Copia comando**. L'impostazione resta attiva finché Android la consente e non è disattivabile in SandFly. Compare da Android 15.

### Notifiche che Android non annuncia {#notifications-not-announced}

Android segnala una nuova notifica ai lettori di schermo solo quando genera un avviso. Una notifica trattenuta da Non disturbare o un aggiornamento pubblicato senza un nuovo avviso, ad esempio quando l'app di un campanello sostituisce l'ultima segnalazione di movimento, non viene annunciato. Con accesso alle notifiche SandFly riceve anche queste notifiche e le legge secondo le impostazioni, compresa **Quando leggere** > **Non disturbare**. Le notifiche di avanzamento e quelle in corso sono escluse.

Mentre il telefono è bloccato, Android fornisce ai lettori di schermo solo la versione pubblica di una notifica privata, cosa che molte app non hanno. Con l'accesso alle notifiche, SandFly legge invece l'intera notifica, secondo le impostazioni delle notifiche, tra cui **Lettura delle notifiche private** e **Solo il nome dell'app quando il telefono è bloccato**.

### Altri comportamenti delle notifiche {#notifications-other}

- I toast, brevi messaggi che le app mostrano in fondo allo schermo, vengono letti anche quando è attivo Non disturbare. L'impostazione per Non disturbare si applica solo alle notifiche.
- Sulla schermata di blocco e nell'area notifiche, SandFly omette «compresso» per ciascuna notifica e dice «espanso» quando la espandi.
- Sui telefoni che mostrano il riquadro dell'area notifiche all'arrivo di una notifica a comparsa, come i telefoni Vivo, SandFly omette il nome del riquadro entro 3 secondi dall'arrivo della notifica, salvo che nel frattempo tu abbia toccato lo schermo, premuto un tasto, usato un display braille o dato un comando vocale.
- Puoi ignorare gli avvisi di SandFly, ad esempio per un aggiornamento o per gesti modificati, anche sulla schermata di blocco. Le notifiche per la pausa di SandFly e per il download di un modello sul dispositivo rimangono finché dura la pausa o il download.
- Sugli smartwatch Samsung, SandFly legge il nome dell'app e il titolo della scheda di notifica, poi il messaggio e infine l'ora, anche se l'etichetta della scheda omette il messaggio. Consulta [](#devices).
- Per tradurre le notifiche, consulta [](#translation).
