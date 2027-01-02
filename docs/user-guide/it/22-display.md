## Display, panoramica e impostazioni rapide {#display}

Nelle impostazioni di SandFly, **Display** permette di regolare l'indicatore dello stato attivo, le animazioni dello schermo, la luminosità dello schermo mentre SandFly è disattivato e lo sfondo di SandFly. Questo capitolo spiega anche come nascondere lo schermo, regolarne la luminosità, usare la **Panoramica** delle app recenti di SandFly, lo schermo diviso e il pannello **Impostazioni rapide** di SandFly.

### Modificare l'indicatore dello stato attivo {#display-focus-indicator}

L'indicatore dello stato attivo è il bordo che SandFly disegna attorno all'elemento con il focus di accessibilità. Da Android 12 in poi, le impostazioni si trovano in **Display** > **Indicatore dello stato attivo**.

- **Mostra l'indicatore dello stato attivo** disegna il bordo. È attivo per impostazione predefinita.
- **Bordi spessi** disegna un bordo più largo.
- **Colore** permette di scegliere tra **Predefinito**, **Rosso**, **Arancione**, **Giallo**, **Verde**, **Blu** e **Grigio**.

Il comando **Mostra l'indicatore dello stato attivo**, nel gruppo di comandi **SandFly**, attiva o disattiva l'indicatore. Consulta [](#commands).

### Disattivare le animazioni {#display-animations}

**Display** > **Disattiva le animazioni** disattiva le animazioni delle finestre su tutto il telefono, così SandFly legge prima le nuove schermate. L'opzione è attiva per impostazione predefinita. Da Android 13 in poi, SandFly disattiva le animazioni e ne ripristina le impostazioni precedenti quando disattivi l'opzione o SandFly.

### Nascondere lo schermo {#display-hide-screen}

Quando nascondi lo schermo, il display e la barra di navigazione diventano neri, così chi ti sta vicino non può vedere cosa c'è sullo schermo. SandFly e le app continuano a funzionare normalmente.

Per nascondere lo schermo, procedi così.

1. Apri il menu di SandFly. Consulta [](#commands).
2. Seleziona **Nascondi lo schermo**.
3. Nella finestra **Vuoi nascondere lo schermo?**, seleziona **OK**.

SandFly dice «Schermo nascosto» e riproduce un suono. Per rendere di nuovo visibile lo schermo, seleziona **Mostra lo schermo** nel menu di SandFly. SandFly dice «Visualizzazione dello schermo».

Puoi nascondere e mostrare lo schermo anche in questi modi.

- Usa il comando **Nascondi o mostra schermo**, nel gruppo di comandi **SandFly**. Puoi assegnarlo a un gesto o a una scorciatoia da tastiera. Consulta [](#commands).
- Usa il controllo di lettura **Nascondi lo schermo**, disattivato per impostazione predefinita. Attivalo in **Controlli di lettura**, poi scorri verso l'alto o verso il basso per nascondere o mostrare lo schermo.

Per evitare che la finestra si apra ogni volta, deseleziona **Mostra sempre questo avviso** nella finestra. SandFly dirà solo «Schermo nascosto», senza le istruzioni per mostrare lo schermo.

Mentre lo schermo è nascosto, SandFly porta il display alla luminosità minima.

Nota: Lo schermo resta nascosto dopo il riavvio di SandFly. Se però SandFly è stato disattivato meno di 10 secondi dopo aver nascosto lo schermo, all'avvio successivo disattiva la funzione e dice «Nascondi lo schermo è disattivato. SandFly è stato disattivato subito dopo che lo schermo è stato nascosto.» La funzione non è disponibile quando il telefono è bloccato. Prima di Android 14, le descrizioni delle immagini non sono disponibili mentre lo schermo è nascosto.

Per cambiare i suoni usati quando nascondi e mostri lo schermo, consulta [](#sound). Per far dire «Schermo nascosto» a SandFly quando lo schermo si accende, consulta [](#verbosity).

### Mantenere acceso lo schermo {#display-keep-screen-on}

Il comando **Mantieni lo schermo acceso o consenti il timeout dello schermo**, nel gruppo di comandi **SandFly**, impedisce che lo schermo si spenga allo scadere del timeout di Android o riattiva il timeout. SandFly dice «Schermo mantenuto acceso» o «Timeout dello schermo consentito». Puoi assegnare il comando a un gesto, a una scorciatoia da tastiera, alla pressione di un tasto del volume, ad **Attività rapide** o al menu di SandFly. Consulta [](#commands).

Il tasto di accensione può comunque spegnere lo schermo. Sulla schermata di blocco il timeout funziona come al solito. Dopo lo sblocco, lo schermo resta di nuovo acceso finché non esegui di nuovo il comando, metti SandFly in pausa o lo disattivi. Non servono autorizzazioni.

### Cambiare la luminosità dello schermo {#display-brightness}

Il controllo di lettura **Luminosità** modifica la luminosità di sistema dello schermo, anche mentre lo schermo è nascosto. È attivo per impostazione predefinita in **Controlli di lettura**.

1. Scorri verso l'alto o verso il basso per scegliere il controllo di lettura, finché SandFly dice «Luminosità». Consulta [](#reading).
2. Scorri verso l'alto per aumentare la luminosità o verso il basso per diminuirla.

Ogni passo corrisponde al 10 per cento della scala del cursore di sistema. SandFly annuncia il nuovo livello, per esempio «Luminosità 40 percento.» Per modificare la luminosità SandFly deve poter modificare le impostazioni di sistema. La prima volta apre la schermata di Android, dove puoi attivare **Consenti modifica impostazioni di sistema**. Il nome dell'opzione può variare in base al dispositivo. Quando la luminosità adattiva è attiva, SandFly dice «Disattiva la luminosità adattiva per modificare la luminosità.»

Se la luminosità è inferiore al 10 per cento, quando disattivi SandFly o lo metti in pausa SandFly la aumenta, così lo schermo resta visibile, e la ripristina quando SandFly torna in funzione. Il livello aumentato è quello che lo schermo aveva prima che il controllo di lettura **Luminosità** o il cursore della luminosità delle impostazioni rapide di SandFly lo abbassassero l'ultima volta, altrimenti la metà della scala del cursore di sistema. Se cambi la luminosità mentre SandFly è disattivato, SandFly lascia il tuo livello. Per mantenere la luminosità com'è, disattiva **Display** > **Aumenta la luminosità mentre SandFly è disattivato o in pausa**. L'impostazione è attiva per impostazione predefinita. Non cambia nulla mentre la luminosità adattiva è attiva o senza l'autorizzazione a modificare le impostazioni di sistema.

### Usare SandFly come sfondo {#display-wallpaper}

Alcuni telefoni, per esempio quelli di Vivo, arrestano SandFly in background anche quando è escluso dall'ottimizzazione della batteria. Android mantiene in esecuzione lo sfondo corrente e lo riavvia se si arresta. Lo sfondo animato di SandFly funziona all'interno di SandFly stesso. Su questi telefoni, quindi, SandFly continua a funzionare finché è usato come sfondo.

1. Vai in **Display** > **Usa SandFly come sfondo**.
2. Nella schermata di Android che si apre, imposta lo sfondo.

Mentre SandFly è usato come sfondo, sotto l'impostazione compare «SandFly è lo sfondo». Lo sfondo è nero. Per visualizzare un'immagine, vai in **Display** > **Immagine dello sfondo** e scegli un'immagine. SandFly dice «Immagine dello sfondo impostata» oppure «Impossibile usare questa immagine».

Queste impostazioni sono disponibili solo su telefoni e tablet.

### La panoramica di SandFly {#display-overview}

La panoramica di SandFly elenca le app recenti in una colonna o in una griglia che SandFly legge in ordine. Si apre al posto della panoramica di sistema quando attivi **Panoramica** > **Usa la panoramica di SandFly**. L'opzione è disattivata per impostazione predefinita.

Con Shizuku o root, la panoramica di SandFly elenca le app recenti del sistema. Consulta [](#updates). In loro assenza, elenca le ultime 20 app passate in primo piano dall'avvio di SandFly e apre quella che scegli. L'elenco esclude le app prive di icona nella schermata Home. Se scegli un'app del profilo di lavoro, si apre nel profilo personale. SandFly conserva l'elenco sul dispositivo, solo in memoria, e lo cancella quando disattivi SandFly. Se in elenco ci sono meno di due app, si apre la panoramica di sistema e SandFly dice «Shizuku non in esecuzione» oppure «Shizuku non consente SandFly». Dalla schermata di blocco si apre la panoramica di sistema.

In **Panoramica** trovi anche queste impostazioni.

- **App più recente in basso** mette l'app più recente in fondo e apre l'elenco già scorso fino alla fine. È disattivata per impostazione predefinita.
- Con **Colonne** impostato a 1, le app compaiono in un elenco. I valori 2, 3 e 4 mostrano una griglia con il numero di colonne scelto. L'impostazione predefinita è 1.

Queste impostazioni non sono disponibili sui televisori.

#### Usare la panoramica {#display-overview-use}

Quando **Usa la panoramica di SandFly** è attivo, il comando **Panoramica**, in **Azioni di sistema**, apre la panoramica di SandFly al posto di quella di sistema. La panoramica di SandFly si apre anche sopra quella di sistema quando apri quest'ultima con il gesto di navigazione o con il pulsante delle app recenti.

Nella panoramica puoi eseguire queste operazioni.

- Tocca due volte un'app per passare a quell'app.
- Apri il menu **Azioni** di un'app per trovare **Chiudi**, **Schermo diviso** e **Info app**. **Schermo diviso** affianca l'app selezionata a quella da cui hai aperto la panoramica. **Info app** apre la schermata di Android con le informazioni sull'app.
- Su una tastiera fisica, premi Canc per chiudere l'app con il focus.
- **Chiudi tutto**, in basso a sinistra, chiude tutte le app recenti.
- **Panoramica di sistema**, in basso a destra, apre la panoramica di sistema.

**Chiudi**, **Schermo diviso**, il tasto Canc e **Chiudi tutto** richiedono Shizuku o root.

Per passare all'app precedente, esegui di nuovo il comando **Panoramica** mentre la panoramica è aperta. Il comando **Panoramica di sistema** apre la panoramica di sistema anche quando **Usa la panoramica di SandFly** è attivo.

#### Passare da un'app recente all'altra {#display-switch-apps}

Questi comandi si trovano in **Azioni di sistema** e per impostazione predefinita non sono assegnati. Consulta [](#commands).

- **App precedente** apre l'app usata prima di quella attuale. Esegui di nuovo il comando per andare ancora più indietro. SandFly dice il nome di ogni app e, alla fine dell'elenco, «Nessuna app precedente».
- **App successiva** torna avanti dopo **App precedente**. SandFly dice «Nessuna app successiva» quando raggiungi l'app più recente.
- **Vai all'ultima app usata** passa all'app usata prima di quella attuale. Esegui di nuovo il comando per tornare indietro.

L'ordine delle app resta lo stesso finché non vai alla schermata Home o apri un'app in altro modo. A quel punto l'app in primo piano diventa la più recente.

Senza Shizuku o root, i comandi usano l'elenco di app descritto in [](#display-overview). Se l'elenco non contiene un'app precedente, per esempio subito dopo l'avvio di SandFly, **App precedente** e **Vai all'ultima app usata** aprono la panoramica di sistema e da lì passano all'app precedente.

In alcune versioni **App precedente** si chiamava **App meno recente** e **App successiva** si chiamava **App più recente**. Gesti, scorciatoie da tastiera e comandi vocali che usano questi nomi continuano a funzionare.

Con **Usa la panoramica di SandFly** attivo e Shizuku in esecuzione, su una tastiera fisica Alt+Tab permette di cambiare app senza aprire una finestra.

1. Tieni premuto Alt e premi Tab. SandFly dice il nome dell'app precedente a quella attuale.
2. Premi di nuovo Tab per passare alle app meno recenti, oppure Maiusc+Tab per tornare indietro.
3. Rilascia Alt per passare all'app annunciata da SandFly. Per restare nell'app attuale, premi Esc prima di rilasciare Alt.

Alt+Tab non è disponibile se Alt è il tasto SandFly. Consulta [](#keyboards).

Le schermate di SandFly, come le sue impostazioni, escono dall'elenco delle app recenti quando vai alla schermata Home dopo aver usato un'altra app. Su molti telefoni, **Chiudi tutto** nella panoramica di sistema arresta ogni app che chiude, quindi arresterebbe anche SandFly fino al riavvio da parte di Android. Se l'ultima app usata era una schermata di SandFly, questa resta nell'elenco. Restano anche le finestre aperte dagli script e le schermate di modifica del testo, per esempio quella per rispondere a una notifica. Questo comportamento non si applica a smartwatch e televisori.

#### Schermo diviso {#display-split-screen}

Per aprire due app in schermo diviso, scegli **Schermo diviso** nel menu **Azioni** di un'app nella panoramica di SandFly. Consulta [](#display-overview-use).

Quando è attivo lo schermo diviso, il menu di SandFly contiene la voce **Schermo diviso**, con **Vai al divisore** e le azioni del divisore, per esempio cambiare le dimensioni o scambiare le due app. Il comando **Schermo diviso**, in **Azioni di sistema**, apre lo stesso menu. Quando lo schermo diviso non è attivo, dice «Schermo diviso non attivo». In schermo diviso, il tasto Indietro e i tasti digitati vengono inviati all'ultima app in cui hai spostato il focus.

### Il pannello delle impostazioni rapide di SandFly {#display-quick-settings}

Il pannello delle impostazioni rapide di SandFly è una griglia di interruttori, cursori e pulsanti che puoi scegliere e disporre. Si apre al posto delle impostazioni rapide di sistema quando attivi **Impostazioni rapide** > **Utilizza le impostazioni rapide di SandFly**. L'opzione è disattivata per impostazione predefinita.

#### Usare il pannello delle impostazioni rapide {#display-quick-settings-use}

Il comando **Impostazioni rapide**, in **Azioni di sistema**, apre il pannello. Puoi aprirlo anche con il pulsante **Impostazioni rapide** nell'elenco delle notifiche di SandFly. Consulta [](#notifications). Dalla schermata di blocco si aprono le impostazioni rapide di sistema.

Nel pannello puoi fare quanto segue.

- SandFly legge la riga e la colonna di ogni elemento, il suo nome e il suo stato, per esempio il nome della rete Wi-Fi connessa.
- Tocca due volte un interruttore per attivarlo o disattivarlo. Tocca due volte un elemento con pochi valori, come **Modalità audio** o **Timeout dello schermo**, per passare al valore successivo.
- Scorri verso l'alto o verso il basso su un cursore, come **Luminosità** o **Volume multimediale**, per spostarlo di un passo.
- Per aprire le relative impostazioni di Android, tocca due volte l'elemento e mantieni il dito appoggiato al secondo tocco, oppure usa l'azione **Apri le impostazioni**.
- **Modifica** apre la schermata in cui scegli gli elementi. Consulta [](#display-quick-settings-edit).
- **Impostazioni rapide del sistema** apre le impostazioni rapide di sistema.

Il comando **Impostazioni rapide del sistema** apre le impostazioni rapide di sistema anche quando **Utilizza le impostazioni rapide di SandFly** è attivo.

Android consente solo al sistema e alla shell di cambiare alcune impostazioni. Con Shizuku in esecuzione, SandFly attiva e disattiva direttamente Wi-Fi, Bluetooth, dati mobili, hotspot, modalità aereo, posizione, NFC, risparmio batteria, tema oscuro, risparmio dati e accesso al microfono e alla fotocamera. Si concede inoltre le autorizzazioni necessarie per gli altri controlli. Senza Shizuku, questi interruttori aprono le relative impostazioni di Android. Consulta [](#updates).

SandFly aziona i riquadri delle app e di sistema nelle impostazioni rapide di sistema. Apre le impostazioni rapide, aziona il riquadro, le chiude senza leggerle e annuncia il nuovo stato del riquadro. Senza Shizuku, il riquadro funziona solo se è già presente nelle impostazioni rapide di sistema. Se non lo trova, SandFly dice «<name> non è nelle impostazioni rapide del sistema». Con Shizuku in esecuzione, SandFly aggiunge prima un riquadro dell'app alle impostazioni rapide di sistema se manca. Se non lo trova lì, lo aziona tramite Shizuku.

#### Scegliere cosa mostrare nel pannello {#display-quick-settings-edit}

Vai in **Impostazioni rapide** > **Pannello delle impostazioni rapide** oppure seleziona **Modifica** nel pannello. La schermata elenca gli elementi del pannello, ciascuno con riga e colonna.

- **Aggiungi controllo** elenca i controlli di SandFly che non sono nel pannello. Puoi trovare Wi-Fi, Bluetooth, Dati mobili, Hotspot, Modalità aereo, Risparmio dati, Non disturbare, Modalità audio, Torcia, Luminosità della torcia, Posizione, Rotazione automatica, Risparmio batteria, Tema oscuro, Luce notturna, Attenuazione extra, Inversione di colore, Correzione del colore, NFC, Accesso al microfono, Accesso alla fotocamera, Luminosità, Luminosità adattiva, Timeout dello schermo, Dimensione del carattere, Dimensioni di visualizzazione, Media, Uscita multimediale, Volume multimediale, Volume delle chiamate, Volume della suoneria, Volume delle notifiche, Volume sveglia, Volume Accessibilità, Volume dell'audio del sistema, Prossima sveglia, Batteria, Impostazioni e Menù di alimentazione. L'elenco mostra solo i controlli disponibili sul telefono.
- **Aggiungi il riquadro dell'app** elenca i riquadri delle impostazioni rapide offerti dalle app installate.
- **Aggiungi riquadro di sistema** elenca i riquadri delle impostazioni rapide di sistema. Se SandFly ha un controllo corrispondente a un riquadro, per esempio Hotspot, aggiunge quel controllo. Con Shizuku in esecuzione, SandFly si concede l'autorizzazione DUMP e l'accesso ai dati di utilizzo e legge l'elenco dal sistema. In assenza di Shizuku, esamina le impostazioni rapide di sistema e impiega qualche secondo.
- **Numero di colonne** imposta da 1 a 4 colonne nella griglia. L'impostazione predefinita è 2.

Per spostare o rimuovere un elemento, toccalo due volte oppure usa le sue azioni.

- **Sposta** elenca le celle della griglia. L'elemento occupa la cella che scegli e gli elementi intermedi si spostano di una cella per fargli spazio. SandFly dice quanti elementi sono stati spostati.
- **Rimuovi** toglie l'elemento dal pannello.

Per impostazione predefinita, il pannello contiene Wi-Fi, Bluetooth, Dati mobili, Modalità aereo, Non disturbare, Modalità audio, Torcia, Posizione, Rotazione automatica, Risparmio batteria, Luminosità, Volume multimediale, Volume della suoneria, Volume Accessibilità, Media e Batteria.
