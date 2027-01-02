## NVDA Remote {#nvda-remote}

NVDA Remote collega SandFly a NVDA su un computer Windows tramite un server relay NVDA Remote, come fanno Accesso remoto di NVDA e il componente aggiuntivo NVDA Remote. NVDA sul computer può controllare il telefono, oppure il telefono può controllare il computer. Nelle impostazioni principali di SandFly trovi la voce **NVDA Remote**. NVDA Remote non è disponibile sugli smartwatch.

NVDA Remote funziona tra questo telefono e NVDA. Per collegare due telefoni, consulta [](#pro-remote).

### Collegarsi a un computer {#nvda-remote-connect}

1. Sul computer, connetti Accesso remoto di NVDA o il componente aggiuntivo NVDA Remote a un server relay usando una chiave. Per controllare il telefono dal computer, scegli la modalità che controlla un altro computer. Per controllare il computer dal telefono, scegli la modalità che permette di controllare il computer.
2. Sul telefono, vai in **NVDA Remote**.
3. In **Server relay** e **Porta**, inserisci il server e la porta usati da NVDA.
4. In **Chiave del canale**, inserisci la chiave usata da NVDA.
5. In **Modalità**, scegli **Il computer controlla questo telefono** o **Questo telefono controlla il computer**.
6. Seleziona **Connetti**.

SandFly dice «Connessione a NVDA Remote», poi «Connesso a NVDA Remote» quando entra nel canale e «Computer connesso» quando nel canale è presente NVDA nell'altra modalità. Quando NVDA esce dal canale, SandFly dice «Computer disconnesso». Se la chiave del canale manca, SandFly dice «Nessuna chiave del canale. Impostane una nelle impostazioni di NVDA Remote» e la connessione non viene avviata.

Mentre NVDA Remote è in uso, una notifica ne mostra lo stato e offre il pulsante **Disconnetti**. Per terminare la sessione, seleziona **Disconnetti** nella notifica o in **NVDA Remote**.

Puoi collegarti allo stesso modo a un computer che esegue un proprio server in NVDA. In **Server relay**, inserisci l'indirizzo del computer e in **Porta** il numero di porta del server di NVDA.

Quando riceve un messaggio dal server relay, SandFly lo legge dopo «Messaggio del server:». Lo legge una volta per ogni nuovo messaggio di quel server, oppure a ogni ricezione se il server lo contrassegna perché sia mostrato ogni volta.

I comandi **Connetti o disconnetti NVDA Remote**, **Connetti con link di NVDA Remote**, **Passa l'input di NVDA Remote tra telefono e computer** e **Attiva o disattiva i tasti dei gesti di NVDA Remote** sono nella categoria **SandFly** in **Comandi**. Per impostazione predefinita non sono associati a gesti o tasti. Consulta [](#commands).

### Connettersi con un link {#nvda-remote-link}

NVDA può copiare un link alla propria connessione, come `nvdaremote://nvdaremote.com:6837?key=abc&mode=follower`, da inviare a chi si collega. **Connetti con link di NVDA Remote** cerca un link di questo tipo nel testo dell'elemento selezionato, come un messaggio, oppure negli appunti, e si connette con il server relay, la porta, la chiave del canale e la modalità del link. Il link non viene salvato: le impostazioni di **NVDA Remote** restano invariate. Una sessione in corso termina prima. Senza un link valido, SandFly dice «Nessun link di NVDA Remote nell'elemento selezionato o negli appunti».

Quando la modalità del link consente al computer di controllare questo telefono, SandFly chiede prima «Consentire a» seguito dal server relay e da «di controllare questo telefono?». **Sì** avvia la connessione; **No** non connette nulla. Un link che consente a questo telefono di controllare il computer si connette senza chiedere.

### Impostazioni di NVDA Remote {#nvda-remote-settings}

- **Connetti** avvia la connessione con le impostazioni qui sotto. Mentre NVDA Remote è in uso, la voce diventa **Disconnetti**.
- **Server relay** è il nome host o l'indirizzo del server relay. Il valore predefinito è `nvdaremote.com`.
- **Porta** è la porta del server relay. Il valore predefinito è 6837.
- **Chiave del canale** è la stessa chiave usata in NVDA. Rimane solo su questo telefono ed è esclusa dalle impostazioni esportate, dalla sincronizzazione delle impostazioni e dai profili di impostazioni.
- **Modalità** permette di scegliere **Il computer controlla questo telefono** o **Questo telefono controlla il computer**. L'opzione predefinita è **Il computer controlla questo telefono**.
- **Profili di connessione**: connessioni salvate, ciascuna con il proprio server relay, la propria porta, la propria chiave del canale e la propria modalità. Consulta [](#nvda-remote-profiles).
- **Usa i tasti dei gesti** attiva o disattiva i tasti dei gesti mentre questo telefono controlla un computer. Consulta [](#nvda-remote-gesture-keys).
- **Tasti dei gesti**: il tasto che ogni gesto invia al computer mentre i tasti dei gesti sono attivi.
- **Connetti all'avvio di SandFly** avvia la connessione quando SandFly si avvia, se hai impostato una chiave del canale. È disattivata per impostazione predefinita.

Le modifiche alle impostazioni di connessione si applicano alla connessione successiva di NVDA Remote.

### Profili di connessione {#nvda-remote-profiles}

I profili di connessione conservano le impostazioni di più computer o server. In **NVDA Remote** > **Profili di connessione**, **Aggiungi profilo di connessione** aggiunge un profilo con il server relay, la porta, la chiave del canale e la modalità della schermata **NVDA Remote**. Scegli un profilo per cambiarne **Server relay**, **Porta**, **Chiave del canale** e **Modalità**, per **Rinomina** o **Elimina**, oppure per **Connetti** con quel profilo.

Con i profili di connessione, **Connetti** nella schermata **NVDA Remote** chiede quale connessione avviare: **Predefinito**, cioè le impostazioni della schermata **NVDA Remote**, oppure un profilo. **Connetti** mostra l'ultima connessione scelta. Anche **Connetti o disconnetti NVDA Remote** e **Connetti all'avvio di SandFly** la usano. Le chiavi del canale dei profili restano solo su questo telefono, come la chiave del canale della schermata **NVDA Remote**: le impostazioni esportate, la sincronizzazione delle impostazioni e i profili di impostazioni contengono i profili senza le chiavi.

### Sicurezza {#nvda-remote-security}

SandFly si connette al server relay tramite TLS. Se Android considera attendibile il certificato per il nome del server, SandFly si connette. Altrimenti, prima di inviare dati al server, mostra **Certificato non attendibile** con l'impronta SHA-256 del certificato. **Considera attendibile e connetti** memorizza l'impronta per quel server e quella porta, poi avvia la connessione. Le connessioni successive a quel server riescono se il certificato ha la stessa impronta. Se cambia, la finestra di dialogo ricompare.

Il server relay può leggere ciò che inoltra. La voce, i tasti e il testo degli appunti gli arrivano in chiaro. Usa un server relay di cui ti fidi.

Se cade la connessione, SandFly dice «Connessione a NVDA Remote persa. Riconnessione» e si riconnette, inizialmente entro 1 secondo, poi con attese crescenti fino a 5 minuti e subito se il telefono cambia rete. Un errore del server relay termina la sessione e SandFly dice «NVDA Remote disconnesso. Errore del server:» seguito dall'errore. Se l'errore proviene da un altro client e il server si limita a inoltrarlo, la sessione prosegue.

### Il computer controlla questo telefono {#nvda-remote-controlled}

Quando NVDA invia un tasto al telefono, il tasto funziona come quello di una tastiera collegata al telefono. Le scorciatoie di SandFly usano la mappa scelta in **Scorciatoie da tastiera**. I tasti che SandFly non usa vengono passati al campo di testo con il focus di input:

- Su Android 13 e versioni successive, il campo riceve tutti i tasti tranne Esc. Funzionano quindi le frecce, Backspace, Canc, Invio e scorciatoie come Ctrl+A.
- Su Android 12 e versioni precedenti, nel campo funzionano solo i caratteri, Backspace, Canc e Invio.
- Fuori da un campo di testo, Invio attiva l'elemento con il focus di SandFly.

I tasti che SandFly non usa consentono di tornare indietro e di andare alla schermata Home, come con una tastiera collegata al telefono:

- Esc e Windows+Backspace tornano indietro.
- Alt+Esc e Windows+Invio portano alla schermata Home.
- Su Android 13 e versioni successive, un'app che riceve i tasti senza un campo di testo, come un terminale, riceve invece Esc.

I caratteri vengono digitati con la disposizione della tastiera statunitense.

Ciò che SandFly legge viene inviato a NVDA, che lo legge con la propria voce. SandFly continua a leggere anche sul telefono. Il testo degli appunti inviato da NVDA sostituisce gli appunti del telefono e SandFly dice «Appunti impostati dal computer».

I tasti di NVDA eseguono solo alcuni comandi di SandFly. Un comando è considerato eseguito da NVDA se viene eseguito da un tasto di NVDA oppure entro 2 secondi da quel tasto, purché nel frattempo nessuno tocchi il telefono o usi le sue tastiere. Un esempio è l'attivazione di una voce di menu con Invio. NVDA può eseguire:

- I comandi delle categorie **Navigazione**, **Impostazione di navigazione**, **Navigazione a oggetti**, **Revisione dello schermo**, **Scorrimenti sull'elemento**, **Attivazione**, **Scorrimento**, **Navigazione per testo**, **Navigazione per elemento**, **Tabelle**, **Web**, **Lettura**, **Modifica del testo**, **Azioni di sistema**, **Media e volume** e **Notifiche**, tranne i comandi che cambiano impostazioni, aggiungono etichette, traducono, registrano audio, avviano i comandi vocali, bloccano lo schermo, riavviano o spengono il telefono o aprono il pulsante Accessibilità, l'ingrandimento o l'inversione dei colori.
- **Metti in pausa o riprendi la funzione di lettura vocale**.

Per tutti gli altri comandi, SandFly dice «Non disponibile da NVDA Remote». Sono esclusi i comandi relativi alla modifica delle impostazioni di SandFly, agli script, alle macro, ai menu personalizzati, ai profili di gesti, di impostazioni e voce, ai riquadri delle Impostazioni rapide, alle scorciatoie delle app e agli altri comandi che usano Shizuku, alle descrizioni, al braille, alle funzioni per sviluppatori, alla sospensione e alla disattivazione di SandFly e a NVDA Remote. Gli script non ricevono i tasti di NVDA.

### Questo telefono controlla il computer {#nvda-remote-controls}

Quando il computer è nel canale, l'input va al computer. NVDA riceve i tasti delle tastiere collegate al telefono come tasti di una tastiera Windows. Puoi quindi usare i comandi da tastiera di NVDA con il tasto NVDA impostato sul computer. I tasti del telefono, come quelli del volume, Indietro, Home e il tasto di accensione, continuano ad agire sul telefono.

Questi comandi, eseguiti tramite gesti, tasti o display braille, inviano tasti al computer:

| Comando | Tasti |
| --- | --- |
| **Elemento successivo** | Freccia giù |
| **Elemento precedente** | Freccia su |
| **Successivo per impostazione di navigazione** | Freccia destra |
| **Precedente per impostazione di navigazione** | Freccia sinistra |
| **Contenitore successivo** | Tab |
| **Contenitore precedente** | Maiusc+Tab |
| **Attiva** | Invio |
| **Tocca e tieni premuto** | Menu contestuale |
| **Indietro** | Esc |
| **Home** | Windows |
| **Scorri in avanti** | Pagina giù |
| **Scorri indietro** | Pagina su |
| **Imposta lo stato attivo sul primo elemento sullo schermo** | Ctrl+Home |
| **Imposta lo stato attivo sull'ultimo elemento sullo schermo** | Ctrl+Fine |
| **Metti in pausa o riprendi la funzione di lettura vocale** | Ctrl |

Gli altri comandi, compresi quelli eseguiti da script e macro, si eseguono sul telefono.

SandFly legge ciò che legge NVDA. Quando NVDA cambia lingua, SandFly legge quella parte nella lingua corrispondente, se il motore di sintesi vocale dispone di una voce adatta. Se NVDA scandisce un testo, SandFly lo legge un carattere alla volta. Il telefono riproduce i segnali acustici di NVDA, come quelli delle barre di avanzamento.

**Passa l'input di NVDA Remote tra telefono e computer** fa elaborare tasti e gesti sul telefono o li rimanda al computer. SandFly dice «Input al telefono» o «Input al computer». Quando l'input torna al telefono, i tasti tenuti premuti sul computer vengono rilasciati. Le scorciatoie dei comandi di NVDA Remote restano sul telefono, compreso il tasto SandFly se una di queste scorciatoie lo usa. Nell'altra modalità, il comando fa dire a SandFly «Disponibile solo mentre questo telefono controlla un computer».

#### Tasti dei gesti {#nvda-remote-gesture-keys}

Con i tasti dei gesti attivi, i gesti inviano tasti al computer, così puoi usare NVDA senza tastiera. Ogni gesto con un tasto in **NVDA Remote** > **Tasti dei gesti** invia quel tasto invece di eseguire il proprio comando. I gesti senza tasto eseguono i loro comandi come prima. Per impostazione predefinita:

| Gesto | Tasti |
| --- | --- |
| Scorrimento verso destra | Freccia destra |
| Scorrimento verso sinistra | Freccia sinistra |
| Scorrimento verso l'alto | Freccia su |
| Scorrimento verso il basso | Freccia giù |
| Doppio tocco | Invio |
| Scorrimento verso destra con due dita | Tab |
| Scorrimento verso sinistra con due dita | MAIUSC + Tab |
| Tocco con due dita | Esc |

Per attivare o disattivare i tasti dei gesti, esegui **Attiva o disattiva i tasti dei gesti di NVDA Remote** oppure scegli **Usa i tasti dei gesti** in **NVDA Remote**. SandFly dice «Tasti dei gesti attivati» o «Tasti dei gesti disattivati». Attivare i tasti dei gesti invia anche l'input al computer. Mentre l'input va al telefono, i gesti eseguono i loro comandi sul telefono. I tasti dei gesti si disattivano quando il computer lascia il canale, quando la connessione cade e quando NVDA Remote si disconnette.

Un gesto che esegue un comando di NVDA Remote lo esegue sempre sul telefono, anche se ha un tasto in **Tasti dei gesti**. Per disattivare i tasti dei gesti con un gesto, assegna un gesto a **Attiva o disattiva i tasti dei gesti di NVDA Remote** prima di attivarli. Se nessun gesto esegue un comando di NVDA Remote, i tasti dei gesti restano disattivati e SandFly dice «Prima assegna un gesto a Attiva o disattiva i tasti dei gesti di NVDA Remote».

**Tasti dei gesti** elenca i gesti nelle categorie della schermata **Gesti**, esclusi i tocchi sul retro, lo scuotimento e i gesti sul sensore di impronte digitali. Scegli un gesto, poi un tasto, poi i tasti modificatori da premere insieme: **NVDA**, **CTRL**, **Alt**, **MAIUSC** e **Windows**. Per esempio, **NVDA** con **Freccia giù** è la lettura continua di NVDA nel layout desktop. **NVDA** viene inviato come Ins. I tasti del tastierino numerico vengono inviati come con Bloc Num disattivato, come li usa il layout desktop di NVDA. **Non assegnata** toglie il tasto al gesto. **Esegui gesto** apre il gesto che esegui e **Reimposta i tasti dei gesti** riassegna ai gesti i tasti predefiniti. Mentre i tasti dei gesti sono attivi, gli scorrimenti con due dita che hanno un tasto vengono sottratti all'app, anche se **Gestisci in SandFly gli scorrimenti con 2 dita** è disattivato.

### Limitazioni {#nvda-remote-limitations}

- NVDA Remote e il controllo remoto di SandFly Pro si usano separatamente. Se il controllo remoto è in uso, NVDA Remote non si connette e SandFly dice «Non disponibile mentre è in uso il controllo remoto». Quando parte il controllo remoto, NVDA Remote si disconnette.
- Il testo destinato al display braille resta sul dispositivo di origine, sia da NVDA verso il telefono sia da SandFly verso NVDA.
- I suoni e le vibrazioni di SandFly restano sul telefono. I file audio di NVDA, per esempio il suono della modalità navigazione, restano sul computer.
- I tocchi sullo schermo del telefono non vengono inviati al computer come tocchi. I gesti inviano tasti solo tramite i comandi descritti sopra e i tasti dei gesti.
- Mettere in pausa la voce sul computer interrompe la lettura sul telefono.
- Ctrl+Alt+Canc da NVDA non ha effetto sul telefono.
- Il telefono non può fare da server relay.
