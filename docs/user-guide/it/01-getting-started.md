## Primi passi {#getting-started}

SandFly è uno screen reader per Android. Legge il contenuto dello schermo tramite la sintesi vocale, riproduce suoni e vibrazioni e modifica il funzionamento dei gesti sullo schermo, consentendoti di utilizzare il dispositivo senza vedere il display. SandFly può anche mostrare il contenuto delle videate su una barra braille e ricevere input da una tastiera braille sullo schermo o da una tastiera fisica.

### Dispositivi e versioni di Android {#getting-started-devices}

SandFly funziona su:

- Smartphone e tablet con Android 8 o versioni successive.
- Orologi Wear OS. Vedi [](#devices-watch).
- Android TV e Google TV. Vedi [](#devices-tv).

Alcune funzionalità richiedono una versione più recente di Android, mentre altre richiedono Shizuku o il root, che concedono a SandFly autorizzazioni che Android fornisce soltanto tramite adb. Le sezioni che descrivono queste funzionalità lo indicano esplicitamente. Vedi [](#updates-shizuku). SandFly Pro è un abbonamento che aggiunge funzionalità di intelligenza artificiale. Vedi [](#pro).

### Installare SandFly {#getting-started-install}

SandFly viene distribuito come file APK nella [pagina delle versioni di SandFly](https://github.com/aaron-gh/SandFly/releases/latest). `sandfly.apk` è destinato a smartphone, tablet e TV, mentre `sandfly-wear.apk` è destinato agli orologi.

Le build di sviluppo e le versioni successive alla 0.8.0 offrono anche un APK più piccolo per ogni tipo di processore (ABI). I file sono `sandfly-arm64-v8a.apk`, `sandfly-armeabi-v7a.apk` e `sandfly-x86_64.apk`. Per gli orologi, i nomi iniziano con `sandfly-wear-` seguito dalle stesse sigle. La maggior parte dei telefoni usa arm64-v8a. Un APK destinato a un'altra ABI non si installa.

Per installare SandFly su uno smartphone o un tablet:

1. Sul telefono, apri nel browser la pagina dell'[ultima versione](https://github.com/aaron-gh/SandFly/releases/latest).
2. Scarica `sandfly.apk`.
3. Apri il file scaricato.
4. Se Android lo richiede, autorizza il browser o il gestore dei file a installare applicazioni, quindi torna indietro e apri nuovamente il file.
5. Scegli **Installa**.

SandFly si installa come applicazione separata, con impostazioni proprie, accanto agli eventuali altri screen reader presenti sul dispositivo. Da quel momento, SandFly installa autonomamente i propri aggiornamenti. Vedi [](#updates).

Nota: su Android 13 e versioni successive, Android può bloccare i servizi di accessibilità installati tramite un browser o un gestore dei file. Se non riesci ad attivare SandFly nelle impostazioni di accessibilità, apri le informazioni sull'app SandFly nelle impostazioni di Android, apri il menu **Altro** e scegli **Consenti impostazioni con limitazioni**. Su alcuni telefoni i nomi di queste voci possono essere diversi.

#### Installare da un computer {#getting-started-install-computer}

Con la pagina [sandfly.dev/install](https://sandfly.dev/install) puoi installare SandFly tramite un cavo USB da Chrome o Edge su un computer, oppure da Chrome su un altro telefono Android con un adattatore USB OTG. Sul telefono su cui vuoi installare SandFly, attiva **Debug USB** in **Opzioni sviluppatore** seguendo i passaggi indicati nella pagina. La pagina si apre nella lingua del browser. Per usarne un'altra, sceglila in **Lingua** e seleziona **Cambia lingua**. Nella pagina trovi queste opzioni.

- **Installa SandFly** con **Versione stabile** o **Build di sviluppo**. È attiva per impostazione predefinita.
- Per passare da una build di sviluppo alla versione stabile, è necessario selezionare **Rimuovi una versione più recente installata**. Questa opzione elimina le impostazioni e i file scaricati di SandFly. Per conservare le impostazioni, esportale prima. Vedi [](#profiles-export).
- **Concedi le autorizzazioni adb** concede le autorizzazioni che Android fornisce solo tramite adb, come quella per modificare le impostazioni di sistema protette. È attiva per impostazione predefinita. Vedi [](#updates-adb).
- **Attiva SandFly e disattiva gli altri screen reader**.
- **Sembra installato da Google Play**. Vedi [](#updates-play-installer).
- In **Scorciatoia dei tasti del volume**, puoi scegliere **Invariata**, l'opzione predefinita, **SandFly** oppure **Shortcut Menu**. Quest'ultima opzione installa Shortcut Menu, un menu che consente di attivare e disattivare gli screen reader.
- **Disattiva il debug USB** e **Disattiva le Opzioni sviluppatore** al termine dell'installazione. Entrambe sono attive per impostazione predefinita.

Scegli **Connetti e installa**, poi consenti il debug USB sul telefono.

### Attivare SandFly {#getting-started-turn-on}

Prima di attivare SandFly, disattiva eventuali altri screen reader. Se due screen reader sono attivi contemporaneamente, entrambi leggono lo schermo e gestiscono i gesti.

1. Apri l'app **Impostazioni** di Android.
2. Vai in **Accessibilità**. Su alcuni telefoni, SandFly si trova in una sottosezione come **App installate** o **App scaricate**.
3. Scegli **SandFly**.
4. Attiva l'interruttore e conferma.

SandFly annuncia «SandFly attivato». Al primo avvio, SandFly apre la finestra di scelta dello schema dei gesti e il tutorial. Vedi [](#getting-started-first-start).

#### Attivare e disattivare SandFly con la scorciatoia di accessibilità {#getting-started-shortcut}

Android consente di attivare e disattivare SandFly tramite una scorciatoia di accessibilità, ad esempio tenendo premuti entrambi i tasti del volume per alcuni secondi oppure utilizzando il pulsante di accessibilità. Per configurarla, vai in **Impostazioni** > **Accessibilità** > **SandFly** nelle impostazioni di Android e attiva la scorciatoia per SandFly. Le scorciatoie disponibili dipendono dalla versione di Android e dal telefono.

### Cosa succede al primo avvio {#getting-started-first-start}

La prima volta che attivi SandFly, vengono aperte le seguenti schermate, nell'ordine:

1. La finestra **Scegli i gesti**, sui dispositivi dotati di schermo tattile. Vedi [](#getting-started-gesture-layout).
2. Il tutorial di SandFly. Vedi [](#getting-started-tutorial).

Se hai utilizzato una versione precedente di SandFly, al posto del tutorial vengono aperte le pagine dedicate alle nuove funzionalità dell'aggiornamento. Vedi [](#getting-started-new-features).

Se Backtalk Aaron è installato, SandFly copia prima le sue impostazioni e le etichette personalizzate. Vedi [](#getting-started-backtalk).

#### Scegliere uno schema dei gesti {#getting-started-gesture-layout}

La finestra **Scegli i gesti** contiene due pulsanti:

- **Gesti SandFly**: i gesti predefiniti di SandFly. Gli scorrimenti con due dita vengono trasmessi all'applicazione, consentendo di scorrerne il contenuto.
- **Gesti VoiceOver**: gesti che corrispondono a quelli di VoiceOver su iPhone. Gli scorrimenti con due dita eseguono comandi di SandFly, come la lettura dall'inizio dello schermo.

Se chiudi la finestra senza effettuare una scelta, vengono selezionati i gesti di SandFly. Se esci dalla finestra con il comando Home, questa si riapre al successivo avvio di SandFly. Dopo la scelta si apre il tutorial, che ti insegna i gesti dello schema selezionato.

Per cambiare successivamente lo schema dei gesti, vai in **Gesti** > **Schema dei gesti**. Vedi [](#gestures).

#### Il tutorial di SandFly {#getting-started-tutorial}

Il tutorial di SandFly insegna i gesti di base attraverso lezioni con esercizi da svolgere sullo schermo. Si apre la prima volta che attivi SandFly. Per aprirlo successivamente, vai in **Guida e feedback** > **Tutorial di SandFly**, oppure usa il comando **Apri tutorial**.

Il tutorial comprende 16 lezioni suddivise in cinque capitoli:

- **Nozioni di base**: Benvenuto, Esplorazione al tocco, Spostarsi tra gli elementi, Attivare elementi, Mettere in pausa la voce.
- **Lettura**: Controlli di lettura, Intestazioni, Lettura continua.
- **Controlli e testo**: Scorrere gli elenchi, Cursori, Azioni, Digitazione.
- **Spostarsi**: Indietro, Home e notifiche, Menu SandFly, Comandi utili.
- **Esercizio**: Esercizio sui gesti.

Ogni lezione fornisce un'istruzione, attende che tu la esegua utilizzando i tuoi gesti e poi passa all'istruzione successiva. L'istruzione è il primo elemento dopo il nome della lezione. SandFly legge ogni istruzione, anche durante la riproduzione di altri contenuti audio, e la ripete dopo 25 secondi senza gesti o tocchi, fino a tre volte. Le istruzioni indicano i gesti assegnati a ciascuna azione nelle tue impostazioni dei gesti. Se a un'azione non è assegnato alcun gesto, il passaggio lo segnala e **Salta passaggio** consente di proseguire senza eseguirla.

Al termine di una lezione, SandFly annuncia quale gesto avvia la lezione successiva e sposta il focus su **Lezione successiva**, seguito dal nome della lezione. Nell'ultima lezione è presente **Termina tutorial**.

Durante una lezione, i gesti che normalmente farebbero uscire dal tutorial, come Indietro, Home, App recenti e Notifiche, non provocano l'uscita. SandFly annuncia quale azione avrebbe eseguito il gesto. Lo stesso vale per la disattivazione della sintesi vocale e la sospensione di SandFly. Indietro continua comunque a chiudere la tastiera e i menu. Per scegliere un'altra lezione o uscire dal tutorial, usa **Indice**, che elenca le lezioni, indica quelle completate e consente di aprirne una qualsiasi. **Chiudi il tutorial**, nell'**Indice**, chiude il tutorial.

Il tutorial si apre automaticamente soltanto al primo avvio di SandFly. Quando lo riapri, riprende dalla lezione in cui ti trovavi, oppure da quella successiva se l'hai già completata.

In **Esercizio sui gesti**, ogni gesto fa annunciare il proprio nome e il comando a cui è assegnato, senza eseguire il comando. I gesti per spostarsi all'elemento successivo o precedente e per attivare gli elementi continuano a funzionare, così da consentirti di raggiungere **Termina esercizio**. Per aprire direttamente questa lezione, usa **Guida e feedback** > **Esercitati con i gesti**, oppure **Esercitati con i gesti** nella parte superiore della schermata **Gesti**.

Nota: il tutorial accetta soltanto i gesti riconosciuti da SandFly. Se **Gestisci i gesti in SandFly** è disattivato in **Impostazioni sviluppatore**, i gesti vengono riconosciuti da Android e i gesti di navigazione di Android possono farti uscire dal tutorial. Le lezioni sui cursori e sulle azioni richiedono che sia attiva l'opzione **Controlli di lettura** > **Cambia automaticamente il controllo di lettura**, attivata per impostazione predefinita.

#### Tutorial sulla tastiera {#getting-started-keyboard-tutorial}

Su un dispositivo dotato di tastiera fisica ma privo di schermo tattile, al primo avvio SandFly apre invece il **Tutorial della tastiera di SandFly**. Il tutorial insegna le scorciatoie della tua mappa dei tasti attraverso 15 lezioni, tra cui **Elenco delle scorciatoie da tastiera**, **Modalità navigazione** per le pagine web e **Pratica con la tastiera**. Se il dispositivo dispone sia di uno schermo tattile sia di una tastiera fisica, **Tutorial di SandFly** apre una finestra con le opzioni **Tutorial sul tocco** e **Tutorial sulla tastiera**. Vedi [](#keyboards).

Gli orologi e le TV dispongono di tutorial propri. Vedi [](#devices).

#### Pagine delle nuove funzionalità {#getting-started-new-features}

Dopo un aggiornamento che introduce nuove funzionalità, SandFly apre le pagine che le descrivono al successivo avvio. Per rileggerle, scegli **Nuove funzionalità in SandFly** nella parte superiore della schermata principale delle impostazioni di SandFly.

### Gesti di base {#getting-started-basics}

Questi sono i gesti dello schema **Gesti SandFly**. Lo schema **Gesti VoiceOver** assegna alcuni di essi in modo diverso. Per consultare tutti i gesti predefiniti, vedi [](#appendix-gestures). Per modificare un gesto, vedi [](#gestures).

- **Esplora al tocco**: sposta un dito sullo schermo. SandFly legge l'elemento sotto il dito.
- **Spostarsi all'elemento successivo o precedente**: scorri verso destra o verso sinistra.
- **Attivare l'elemento**: esegui un doppio tocco in qualsiasi punto dello schermo. Esegui un doppio tocco e mantieni il dito premuto per toccare e tenere premuto l'elemento.
- **Scorrere**: scorri verso l'alto o verso il basso con due dita. SandFly scorre anche un elenco quando, con un gesto di scorrimento, superi l'ultimo elemento visibile sullo schermo.
- **Interrompere la sintesi vocale**: tocca con due dita. Tocca nuovamente con due dita per riprendere la lettura. Un doppio tocco con tre dita disattiva o riattiva la sintesi vocale.
- **Controlli di lettura**: scorri verso il basso con tre dita, oppure ruota due dita sullo schermo in senso orario, per scegliere il controllo di lettura successivo, ad esempio **Parole**, **Intestazioni** o **Velocità del parlato**. Scorri verso l'alto con tre dita, oppure ruota due dita in senso antiorario, per scegliere quello precedente. Quindi scorri verso il basso o verso l'alto per spostarti in base al tipo di elemento scelto o modificare l'impostazione selezionata. Vedi [](#reading).
- **Menu SandFly**: tocca con tre dita, scorri verso l'alto e poi verso destra, oppure verso il basso e poi verso destra. Vedi [](#commands).
- **Indietro**: scorri verso il basso e poi verso sinistra, oppure strofina avanti e indietro con due dita.
- **Home**: scorri verso l'alto e poi verso sinistra, oppure scorri verso l'alto dal bordo inferiore.
- **App recenti**: scorri verso sinistra e poi verso l'alto.
- **Notifiche**: scorri verso destra e poi verso il basso.
- **Cercare sullo schermo**: scorri verso sinistra e poi verso il basso.

Per sapere come SandFly legge e come spostarti all'interno di testi, elenchi e pagine web, vedi [](#reading) e [](#web).

### Aprire le impostazioni di SandFly {#getting-started-settings}

Per aprire le impostazioni di SandFly, puoi procedere in uno dei seguenti modi:

- Apri **SandFly** nell'elenco delle applicazioni del dispositivo. L'icona dell'app apre le impostazioni sia quando SandFly è attivo sia quando è disattivato, consentendoti di modificare le impostazioni prima di attivarlo.
- Scegli **Impostazioni di SandFly** nel Menu SandFly.
- Nelle impostazioni di Android, vai in **Accessibilità** > **SandFly** > **Impostazioni**.

Nella schermata principale delle impostazioni trovi Voce, Preferenze di lettura, Suono e vibrazione, Uscita audio, Tocco, Gesti, Scorciatoie da tastiera, Tasti del volume, Comandi, Controlli di lettura, Menu SandFly, Menu personalizzati, Macro, Comandi vocali, Navigazione, Digitazione, Braille, Display, Notifiche, Traduzione, Descrizioni di immagini e schermo, Servizi di intelligenza artificiale, SandFly Pro, Remote control, NVDA Remote, Script, Etichette personalizzate, Segnaposto, Griglia dello schermo, Impostazioni rapide, Panoramica, Pausa e disattivazione, Profili delle impostazioni, Backup e ripristino, Aggiornamenti e installazione, Shizuku e root, Guida e feedback e Impostazioni sviluppatore. Alcune sezioni non vengono mostrate sugli orologi e sulle TV o sui dispositivi privi dei componenti hardware necessari per una funzionalità.

**Impostazioni di accessibilità di Android**, dopo **Shizuku e root**, apre la sezione **Accessibilità** delle impostazioni di Android. Il comando Indietro riporta alle impostazioni di SandFly.

#### Cercare nelle impostazioni {#getting-started-search}

Il campo **Cerca**, nella parte superiore della schermata principale delle impostazioni, consente di trovare impostazioni e comandi in tutte le schermate delle impostazioni. Rimane nella stessa posizione mentre l'elenco scorre.

1. Esegui un doppio tocco su **Cerca** e digita una o più parole.
2. Scegli un risultato.

Mentre digiti, l'elenco sotto il campo mostra i risultati al posto delle sezioni delle impostazioni e SandFly annuncia quanti ne ha trovati. Il tasto **Cerca** della tastiera chiude la tastiera. Svuota il campo per visualizzare nuovamente le sezioni delle impostazioni.

Un risultato contiene tutte le parole digitate nel titolo o nella descrizione, anche come parte di un'altra parola. Le differenze tra maiuscole e minuscole e gli accenti vengono ignorati. Compaiono prima i titoli che corrispondono esattamente al testo digitato, poi quelli che iniziano con quel testo, quelli che contengono tutte le parole intere, quelli in cui sono presenti tutte le parole digitate, anche come parti di parole, e infine i risultati con le parole nella descrizione. La ricerca trova anche parole di almeno quattro lettere con un errore di battitura, ad esempio una lettera sbagliata, mancante, in più o scambiata con quella vicina. Per le parole di almeno otto lettere sono ammessi fino a due errori. I risultati che corrispondono con errori di battitura compaiono per ultimi. Ogni risultato mostra il proprio titolo e le schermate e categorie che consentono di raggiungerlo, ad esempio **Voce** > **Interruzione della voce**. Scegliendo un'impostazione, si apre la relativa schermata con il focus sull'impostazione stessa. Scegliendo un comando, questo viene aperto in **Comandi**. Quando torni alla schermata principale delle impostazioni, il focus si trova sul risultato che avevi scelto.

Le schermate **Gesti**, **Scorciatoie da tastiera**, **Comandi**, l'elenco dei comandi associabili a un gesto e gli elenchi **Aggiungi comando** dei menu dispongono di un proprio campo **Cerca**, che funziona allo stesso modo. In **Gesti** e **Scorciatoie da tastiera**, puoi trovare un gesto o una scorciatoia in base al nome o al comando assegnato.

### La guida utente {#getting-started-user-guide}

Questa guida si apre da **Guida e feedback** > **Guida utente** nelle impostazioni di SandFly. Inizia con un sommario e i collegamenti nel testo portano alle sezioni indicate. La guida viene visualizzata nella lingua di SandFly. I capitoli non tradotti in quella lingua vengono mostrati in inglese.

La maggior parte delle schermate delle impostazioni di SandFly dispone del pulsante **Guida** nella barra dell'applicazione, dopo il titolo della schermata. **Guida** apre la sezione di questa guida relativa a quella schermata. I collegamenti presenti nella sezione aprono le altre sezioni a cui fanno riferimento, mentre **Torna al sommario** apre la guida completa.

### Passare da Backtalk Aaron a SandFly {#getting-started-backtalk}

SandFly sostituisce Backtalk Aaron, che non riceve più aggiornamenti. L'ultima versione di Backtalk Aaron propone SandFly come aggiornamento, tramite la notifica o la finestra **Backtalk Aaron ora si chiama SandFly**.

1. In Backtalk Aaron, tocca la notifica di aggiornamento oppure scegli **Controlla gli aggiornamenti**, quindi **Installa**.
2. SandFly si installa accanto a Backtalk Aaron e si aprono le impostazioni di accessibilità di Android.
3. Attiva SandFly. SandFly copia le impostazioni e le etichette personalizzate di Backtalk Aaron, che si disattiva automaticamente.
4. Tocca la notifica **Impostazioni copiate da Backtalk Aaron** per disinstallare Backtalk Aaron.

SandFly riceve versioni stabili. Per ricevere anche le versioni di sviluppo, attiva **Aggiornamenti e installazione** > **Build di sviluppo**. Vedi [](#updates-channels).

I modelli di intelligenza artificiale eseguiti sul dispositivo non vengono copiati. Scaricali nuovamente in SandFly. Vedi [](#descriptions). Se utilizzavi la tastiera braille, attivala nuovamente per SandFly. Vedi [](#braille).

Se utilizzi una scorciatoia di accessibilità, concedi a SandFly l'autorizzazione a modificare le impostazioni protette prima di attivarlo. SandFly trasferirà quindi a sé le scorciatoie di accessibilità e la tastiera braille di Backtalk Aaron. Da un computer, esegui:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

Senza questa autorizzazione, configura nuovamente la scorciatoia per SandFly nelle impostazioni di accessibilità di Android.

Per utilizzare un file delle impostazioni esportato da Backtalk, vedi [](#profiles).
