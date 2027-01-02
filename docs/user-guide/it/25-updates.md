## Aggiornamenti, Shizuku e root {#updates}

SandFly si aggiorna usando le build pubblicate su sandfly.dev oppure, se sandfly.dev non è raggiungibile, le versioni pubblicate su GitHub. Le impostazioni per gli aggiornamenti si trovano in **Aggiornamenti e installazione**.

Alcune funzioni richiedono autorizzazioni che Android concede solo tramite adb, Android Debug Bridge. SandFly può ottenerle tramite Shizuku o tramite root su un dispositivo con accesso root. L'impostazione per root è in **Shizuku e root**.

### Versioni stabili e build di sviluppo {#updates-channels}

SandFly viene pubblicato in due tipi di build.

- Le versioni stabili hanno nel nome il numero di versione, per esempio SandFly 0.6.0. Si trovano nella [pagina delle versioni di SandFly](https://github.com/aaron-gh/SandFly/releases).
- Le build di sviluppo vengono create a ogni modifica di SandFly. Ricevono le modifiche prima delle versioni stabili e vengono sottoposte a meno verifiche.

Ogni build ha un numero che aumenta a ogni modifica. **Aggiornamenti e installazione** > **Controlla gli aggiornamenti** mostra la versione e il numero di build di SandFly installato, per esempio «Versione 0.6.1, build 1234».

Per impostazione predefinita, SandFly propone solo versioni stabili. Per ricevere anche le build di sviluppo, attiva **Aggiornamenti e installazione** > **Build di sviluppo**. SandFly propone la build più recente, sia essa di sviluppo o stabile, e controlla gli aggiornamenti circa ogni ora invece che una volta al giorno.

### Controllare gli aggiornamenti {#updates-check}

1. Vai in **Aggiornamenti e installazione**.
2. Scegli **Controlla gli aggiornamenti**.

SandFly mostra «Controllo degli aggiornamenti», seguito da uno di questi risultati.

- «SandFly è aggiornato».
- La finestra **La build** *numero* **di SandFly è disponibile**, con le modifiche della nuova build. Per una versione stabile mostra le note di rilascio. Per una build di sviluppo mostra le modifiche dalla build installata. Scegli **Installa** per installarla oppure **Annulla**.
- «Impossibile verificare la presenza di aggiornamenti», quando SandFly non riesce a raggiungere né sandfly.dev né GitHub. Riprova più tardi.

Se è in corso la pubblicazione di una nuova build di sviluppo, SandFly attende e ripete il controllo per un massimo di un minuto.

### Controllare automaticamente gli aggiornamenti {#updates-automatic}

**Aggiornamenti e installazione** > **Controlla automaticamente gli aggiornamenti** è attivo per impostazione predefinita. Mentre SandFly è attivo, cerca una nuova build 30 secondi dopo l'avvio e poi una volta al giorno, oppure una volta all'ora con **Build di sviluppo** attivo. Quando è disponibile una nuova build, SandFly mostra la notifica **Aggiornamento di SandFly disponibile**, con le modifiche. Ogni build viene annunciata una sola volta.

Per mostrare la notifica, SandFly deve avere l'autorizzazione a inviare notifiche. Se le notifiche di SandFly sono disattivate, la build viene annunciata quando le attivi.

Disattiva **Controlla automaticamente gli aggiornamenti** per verificare la disponibilità solo con **Controlla gli aggiornamenti**.

### Installare automaticamente gli aggiornamenti {#updates-auto-install}

**Aggiornamenti e installazione** > **Installa automaticamente gli aggiornamenti** scarica e installa le nuove build senza la notifica **Aggiornamento di SandFly disponibile**. L'opzione è disattivata per impostazione predefinita. Mentre SandFly è attivo, cerca una nuova build al massimo una volta all'ora quando il dispositivo è in carica e inattivo, con lo schermo spento e una connessione non a consumo come il Wi-Fi. Installa la build mentre lo schermo resta spento. **Build di sviluppo** vale anche per questo controllo.

L'installazione automatica funziona solo quando Android può installare senza mostrare la richiesta di conferma. Da Android 12 in poi, questo avviene dopo che SandFly ha già installato un proprio aggiornamento. Avviene anche con Shizuku in esecuzione. Negli altri casi SandFly mostra la notifica **Aggiornamento di SandFly disponibile**, come dopo un controllo automatico.

### Installare un aggiornamento {#updates-install}

1. Tocca la notifica **Aggiornamento di SandFly disponibile** oppure scegli **Installa** nella finestra di **Controlla gli aggiornamenti**.
2. La prima volta Android apre l'impostazione che consente a SandFly di installare app. SandFly mostra «Consenti a SandFly di installare le app, quindi riprova a eseguire l'aggiornamento». Attiva l'impostazione, torna indietro e ripeti il passaggio 1.
3. SandFly mostra «Download dell'aggiornamento» e l'avanzamento in una notifica che indica la percentuale e, dopo qualche secondo, il tempo restante, per esempio «40%, 1 minuto e 20 secondi rimanenti».
4. Al termine del download si apre la finestra di installazione di Android. Seleziona l'opzione per aggiornare o installare, in genere **Aggiorna** o **Installa**. Da Android 12 in poi, una volta che SandFly ha installato un proprio aggiornamento, i successivi vengono installati senza la richiesta di conferma.

Se Shizuku è in esecuzione e autorizza SandFly, SandFly installa l'aggiornamento tramite Shizuku, senza i passaggi 2 e 4. Funziona anche dove Android rifiuta di installare o aggiornare app di sviluppatori non verificati. Se l'installazione tramite Shizuku non riesce, SandFly installa come descritto sopra.

SandFly si riavvia con la nuova build e conserva le impostazioni. Se la finestra di installazione non si apre, per esempio perché lo schermo si è spento durante il download, tocca la notifica **Aggiornamento di SandFly scaricato**. La notifica scompare dopo 10 minuti.

SandFly scarica da dl.sandfly.dev l'APK adatto al processore del dispositivo e lo verifica con il checksum SHA-256 pubblicato su sandfly.dev. Se il checksum non corrisponde, il file viene eliminato. Quando sandfly.dev non ha un APK per il dispositivo, SandFly scarica da GitHub quello valido per tutti i dispositivi. SandFly installa solo le proprie build firmate con la chiave di SandFly. Se il file scaricato è di altro tipo, SandFly mostra «Il file scaricato non è una build di questa app, quindi non è stato installato». Se la connessione cade, SandFly riprova fino a cinque volte, riprendendo il download dal punto in cui si era fermato. Se il download fallisce ancora, SandFly mostra «Impossibile scaricare l’aggiornamento». Se avvii di nuovo l'installazione della stessa build prima del riavvio di SandFly, il download riprende.

Una build che compili tu è firmata con una chiave diversa. Android non installa una versione ufficiale di SandFly sopra la tua build, né la tua build sopra una versione ufficiale. Disinstalla quella già presente prima di installare l'altra.

Per gli smartwatch, consulta [](#devices-watch-updates).

### Far risultare SandFly installato da Google Play {#updates-play-installer}

Alcune app, tra cui alcune app bancarie, disattivano i servizi di accessibilità che Android segnala come installati da una fonte diversa da Google Play. **Aggiornamenti e installazione** > **Sembra installato da Google Play** fa registrare Google Play come programma di installazione di SandFly, così queste app lasciano SandFly attivo. L'opzione è disattivata per impostazione predefinita e richiede Shizuku o root. È attiva quando Android registra Google Play come programma di installazione, per esempio dopo un'installazione da [sandfly.dev/install](https://sandfly.dev/install) con **Sembra installato da Google Play** selezionato.

Quando attivi l'opzione, SandFly reinstalla il proprio APK tramite Shizuku indicando Google Play come programma di installazione. SandFly si riavvia durante l'installazione, quindi la voce si interrompe per un momento. L'app e le impostazioni restano come prima. Cambia solo l'informazione sulla provenienza che le altre app ricevono. Un'app può ancora scoprire in altro modo che SandFly non è stato installato da Google Play.

Mentre l'opzione è attiva valgono queste regole.

- SandFly installa gli aggiornamenti tramite Shizuku, così Google Play rimane il programma di installazione registrato. Se l'operazione fallisce, SandFly installa l'aggiornamento con la finestra di installazione di Android.
- Se viene registrato un altro programma di installazione, per esempio dopo un aggiornamento installato mentre Shizuku non era in esecuzione, SandFly registra di nuovo Google Play alla prima occasione in cui Shizuku gli concede accesso. Nel frattempo l'impostazione mostra «Attivo, ma Google Play non è ancora registrato come programma di installazione. SandFly lo imposta quando Shizuku è disponibile.»
- Su alcuni telefoni, Android registra un altro programma di installazione anche dopo che SandFly si è reinstallato tramite Shizuku. In quel caso l'impostazione mostra «Attivo, ma Android non ha registrato Google Play come programma di installazione quando SandFly si è reinstallato tramite Shizuku.» SandFly riprova con la build successiva.

Disattivando l'opzione, viene registrato di nuovo il programma di installazione precedente.

Senza Shizuku, l'opzione non può cambiare il programma di installazione. L'azione **Copia comando** copia un comando adb che esegue la stessa operazione da un computer, nella cartella che contiene `sandfly.apk`.

```
adb install -r -i com.android.vending sandfly.apk
```

Per registrare di nuovo il programma di installazione come in un'installazione normale, esegui `adb install -r sandfly.apk`.

### Shizuku {#updates-shizuku}

[Shizuku](https://shizuku.rikka.app) è un'app che esegue comandi per altre app con le autorizzazioni di adb. Quando Shizuku è in esecuzione e autorizza SandFly, SandFly si concede autorizzazioni che Android assegna solo tramite adb ed esegue comandi riservati ad adb. SandFly richiede Shizuku 11 o successivo. Su alcuni telefoni MediaTek e Transsion, Shizuku 13.6.0 non riesce ad avviare il servizio di SandFly e SandFly dice «Shizuku non è riuscito ad avviare il servizio di SandFly»; su questi telefoni Shizuku 13.5.4 funziona.

#### Configurare Shizuku {#updates-shizuku-setup}

1. Installa e avvia Shizuku seguendo le istruzioni nell'app. Da Android 11 in poi, puoi avviare Shizuku con il debug wireless, senza computer. Su un dispositivo con accesso root puoi anche avviarlo tramite root.
2. Attiva SandFly, se è disattivato.
3. Quando Shizuku è in esecuzione e SandFly è attivo, Shizuku apre una finestra di autorizzazione. Scegli di autorizzare SandFly.

SandFly richiede l'accesso a Shizuku di propria iniziativa una sola volta. In seguito, la finestra di Shizuku si apre quando attivi una funzione che ne ha bisogno. Se hai negato l'accesso a SandFly scegliendo che non venga più richiesto, autorizzalo dall'app Shizuku.

Se avvii Shizuku con il debug wireless o con adb, si arresta quando il dispositivo si riavvia. Avvialo di nuovo nell'app Shizuku.

#### Funzioni che usano Shizuku o root {#updates-shizuku-features}

Senza Shizuku o root, le funzioni seguenti sono indisponibili o funzionano in modo limitato, come indicato nei rispettivi capitoli.

- **Tocco** > **Correggi l'esplorazione al tocco bloccata**, attivo per impostazione predefinita, richiede l'autorizzazione DUMP per correggere l'esplorazione al tocco quando Android lascia un tocco attivo. Senza l'autorizzazione, SandFly avvisa solo che l'esplorazione potrebbe essere bloccata. Consulta [](#touch).
- **Uscita audio** > **Altoparlante quando il telefono è lontano dall'orecchio** richiede l'autorizzazione per gestire le chiamate. Richiede Android 12 o successivo. Consulta [](#sound).
- **Uscita audio** > **Reimposta l'audio di accessibilità dopo le chiamate** funziona solo tramite Shizuku o root. Richiede Android 13 o successivo. Consulta [](#sound).
- **Tasti del volume** > **Scorciatoie dei tasti del volume a schermo spento** richiede Shizuku anche sui dispositivi con accesso root. Consulta [](#buttons).
- **Panoramica** > **Usa la panoramica di SandFly** legge le app recenti del sistema e chiude le app tramite Shizuku o root. In loro assenza, la panoramica di SandFly, **App precedente** e **App successiva** usano le app passate in primo piano dall'avvio di SandFly. Anche Alt+Tab e l'apertura di app in schermo diviso richiedono Shizuku o root. Consulta [](#display).
- Gli interruttori del pannello delle impostazioni rapide di SandFly, per esempio Wi-Fi, Bluetooth, dati mobili e modalità aereo, e i controlli di luminosità, rotazione automatica, luce notturna, attenuazione extra, colore e dimensioni di visualizzazione. Senza Shizuku o root, alcuni interruttori aprono le impostazioni di sistema. Consulta [](#display).
- La cronologia degli appunti aggiunge testo copiato in altre app solo tramite Shizuku o root, con **Aggiungi le copie dalle altre app** nelle **Impostazioni** della cronologia. Consulta [](#typing).
- Mentre esplori i tasti di Gboard, solo tramite Shizuku o root Gboard riproduce il proprio feedback, per esempio **Vibrazione tastiera**. Consulta [](#typing).
- I comandi che eseguono la scorciatoia di accessibilità di un altro servizio di accessibilità. Un servizio di accessibilità che non usa il pulsante Accessibilità, come TalkBack, viene attivato e disattivato senza Shizuku dopo che SandFly ha ottenuto l'autorizzazione a modificare le impostazioni protette. Consulta [](#commands).
- I comandi **Riquadri delle app** e **Riquadri di sistema** e l'azione **Aggiungi riquadro di sistema** nelle impostazioni del pannello rapido. Senza Shizuku o root, un riquadro funziona solo se è presente nelle impostazioni rapide di sistema. **Aggiungi riquadro di sistema** esamina quelle impostazioni rapide per trovare i riquadri. Consulta [](#commands-categories) e [](#display-quick-settings).
- Le scorciatoie app aggiunte da un'app mentre è in esecuzione e quelle che può aprire solo l'app della schermata Home sono elencate solo tramite Shizuku o root. Consulta [](#gestures-app-shortcuts).
- Gli script e le macro che premono tasti o digitano testo in assenza di un campo di testo e i passaggi delle macro che modificano i controlli rapidi indicati sopra. Consulta [](#scripts) e [](#macros).
- **Notifiche** > **Mostra i contenuti sensibili delle notifiche**. Richiede Android 15 o successivo. Consulta [](#notifications-sensitive).
- **Digitazione** > **Leggi i tasti delle password senza cuffie** richiede l'autorizzazione a modificare le impostazioni protette. Consulta [](#typing-password-keys).
- I comandi **Riavvia il telefono** e **Spegni il telefono**. Senza Shizuku o root, aprono il menu di alimentazione. Consulta [](#commands-categories).
- La modalità tocco del controllo remoto di SandFly Pro invia tocchi allo schermo del telefono controllato, con tutto il relativo audio e il microfono, solo se quel telefono ha Shizuku o root. Consulta [](#pro-remote).
- L'agente di SandFly Pro può digitare nelle app prive di un campo di testo e premere tasti diversi da Indietro, Home e Invio solo tramite Shizuku. Consulta [](#pro-agent-limits).
- **Aggiornamenti e installazione** > **Sembra installato da Google Play**. Consulta [](#updates-play-installer).
- **Impostazioni sviluppatore** > **Compila con il profilo ART**. Consulta [](#help-developer).

Quando SandFly si avvia con accesso a Shizuku o a root, si concede le autorizzazioni necessarie per le funzioni che hai attivato.

#### Concedere autorizzazioni tramite adb {#updates-adb}

Senza Shizuku, un'impostazione che richiede un'autorizzazione da concedere tramite adb mostra il comando adb nella descrizione. L'azione **Copia comando** copia il comando negli appunti. Eseguilo da un computer con adb, con il dispositivo collegato e il debug USB o wireless attivo, quindi torna all'impostazione.

Usa i comandi corrispondenti.

- Per **Correggi l'esplorazione al tocco bloccata**.

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
  ```

- Per **Altoparlante quando il telefono è lontano dall'orecchio**.

  ```
  adb shell appops set io.github.aaron_gh.sandfly MANAGE_ONGOING_CALLS allow
  ```

- Per **Mostra i contenuti sensibili delle notifiche**.

  ```
  adb shell appops set io.github.aaron_gh.sandfly RECEIVE_SENSITIVE_NOTIFICATIONS allow
  ```

- Per **Leggi i tasti delle password senza cuffie**, per trasferire le scorciatoie di accessibilità da Backtalk Aaron, consulta [](#getting-started-backtalk), e per attivare e disattivare i servizi di accessibilità senza Shizuku:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
  ```

Per **Reimposta l'audio di accessibilità dopo le chiamate**, adb non può concedere un'autorizzazione. Senza Shizuku, l'impostazione mostra un comando adb che reimposta una volta sola l'uscita audio di accessibilità, da usare quando dopo una chiamata la voce esce dall'auricolare. Il comando fa riferimento all'APK installato. Copialo di nuovo dopo un aggiornamento di SandFly.

### Usare root al posto di Shizuku {#updates-root}

Su un dispositivo con accesso root, SandFly può eseguire i propri comandi con root al posto di Shizuku. Attiva **Shizuku e root** > **Usa root invece di Shizuku**. L'opzione è disattivata per impostazione predefinita.

SandFly esegue quindi i comandi tramite `su` come utente shell, lo stesso utente usato da adb e Shizuku. Il gestore root del dispositivo, per esempio Magisk o KernelSU, apre una finestra per concedere a SandFly l'accesso root. Le funzioni che richiedono Shizuku usano root finché l'opzione è attiva. L'eccezione è **Scorciatoie dei tasti del volume a schermo spento**, che non compare in modalità root. Se `su` non concede l'accesso root, la panoramica e lo schermo diviso annunciano «Nessun accesso root».

Nota: Se sul dispositivo `su` non può eseguire i comandi come utente shell, SandFly li esegue come root. In tal caso l'aggiunta alla cronologia degli appunti di testo copiato in altre app e l'interruttore dell'hotspot non funzionano.
