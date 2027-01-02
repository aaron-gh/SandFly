## Suono, vibrazione e uscita audio {#sound}

SandFly riproduce un suono e una vibrazione per azioni ed eventi, per esempio quando sposti la selezione, attivi un elemento, scorri o apri una finestra. **Suono e vibrazione**, nelle impostazioni di SandFly, attiva o disattiva suoni e vibrazioni, ne imposta volume e intensità e contiene i temi sonori e i suoni dei controlli. **Uscita audio** stabilisce dove e a quale volume vengono riprodotti la voce e i suoni e cosa accade agli altri audio e alle chiamate mentre SandFly è attivo.

Per motore vocale, voci, velocità del parlato, volume della voce ed effetti vocali, consulta [](#speech). Per i tasti del volume e **Feedback sulla modifica del volume**, consulta [](#buttons).

### Attiva o disattiva i suoni {#sound-feedback}

Il gruppo **Suoni** di **Suono e vibrazione** contiene queste impostazioni:

- **Feedback audio**: riproduce i suoni di SandFly. È attivo per impostazione predefinita. Se lo disattivi, continuano a essere riprodotte le vibrazioni.
- **Volume feedback audio**: il volume dei suoni, da 5 a 100 percento con incrementi di 5. Il valore predefinito è 50 percento. Attiva il cursore per inserire una percentuale esatta.
- **Temi audio**: apre i temi sonori installati, i suoni dei controlli e l'audio 3D. Consulta [](#sound-themes).
- **I suoni di finestre di dialogo e popup sostituiscono Cambio di finestra**: quando il tema sonoro riproduce **Finestra di dialogo aperta**, **Popup aperto** o **Popup chiuso** per una nuova finestra, il suono **Cambio di finestra** non viene riprodotto per quella finestra. La vibrazione **Cambio di finestra** viene comunque riprodotta. È disattivato per impostazione predefinita. Consulta [](#sound-themes-event-sounds).

Il comando **Attiva o disattiva feedback audio (earcon)**, nella categoria **Voce**, attiva o disattiva **Feedback audio**. Ha una scorciatoia da tastiera predefinita. Consulta [](#appendix-keyboard-shortcuts).

Per disattivare un singolo suono, consulta [](#sound-individual).

### Modifica la vibrazione {#sound-vibration}

Il gruppo **Vibrazione** di **Suono e vibrazione** contiene queste impostazioni. Il gruppo è assente sui dispositivi privi di motorino di vibrazione.

- **Feedback con vibrazione**: riproduce le vibrazioni di SandFly. È attivo per impostazione predefinita. Se lo disattivi, continuano a essere riprodotti i suoni.
- **Forza delle vibrazioni**: l'intensità delle vibrazioni, da 1 a 200 percento. Il valore predefinito è 100 percento. Attiva il cursore per inserire una percentuale esatta. L'impostazione compare soltanto sui dispositivi con intensità di vibrazione regolabile.
- **Tipo di vibrazione**: come vengono riprodotte le vibrazioni. L'elenco mostra solo i tipi che il motorino può riprodurre e l'impostazione è nascosta se è disponibile un solo tipo. Finché non scegli un tipo, SandFly usa il primo dell'elenco.
  - **Effetti aptici**: effetti composti come clic e tic, da Android 11 in poi con un motorino di vibrazione che li supporta.
  - **Impulsi**: vibrazioni di intensità variabile, sui motorini di vibrazione con intensità regolabile.
  - **Solo accesa o spenta**: il motorino di vibrazione si accende alla massima intensità e si spegne. Tutti i motorini di vibrazione supportano questo tipo.
  - **Clic deciso**: per ogni vibrazione viene riprodotto il clic intenso predefinito di Android al posto della sequenza abituale. Le vibrazioni disattivate restano disattivate. **Forza delle vibrazioni** non si applica. Disponibile da Android 10 in poi.

Se le vibrazioni sono deboli con **Effetti aptici**, scegli **Impulsi** e aumenta **Forza delle vibrazioni**.

Le vibrazioni di SandFly vengono riprodotte come vibrazioni di accessibilità, quindi anche l'intensità della vibrazione del feedback al tocco nelle impostazioni di Android le modifica.

Il comando **Feedback con vibrazione**, nella categoria **Voce**, attiva o disattiva **Feedback con vibrazione**. Consulta [](#commands).

### Suoni e vibrazioni {#sound-events}

Ogni suono ha una vibrazione propria, riprodotta insieme al suono e anche con **Feedback audio** disattivato. Puoi disattivare tutti i suoni e continuare a distinguere le azioni dalle vibrazioni. Alcune vibrazioni, come quella degli annunci e quelle della tastiera braille, vengono riprodotte senza un suono.

I suoni, con i nomi mostrati in **Singoli suoni e vibrazioni** e nell'elenco dei suoni di un tema:

| Suono | Quando viene riprodotto |
| --- | --- |
| **Elemento attivo** | La selezione passa a un elemento. |
| **Elemento attivabile attivo** | La selezione passa a un elemento che puoi attivare. |
| **Azioni disponibili** | La selezione passa a un elemento con azioni dell'app, per esempio Rispondi su un messaggio di chat. Consulta [](#sound-actions-available). |
| **Tocco di un'area vuota** | Il dito tocca una parte dello schermo priva di elementi. |
| **Clic** | Viene attivato un elemento. I tasti delle tastiere sullo schermo sono privi del suono e della vibrazione del clic. |
| **Pressione prolungata** | Tocchi e tieni premuto un elemento. |
| **Trascinamento iniziato**, **Elemento trascinato rilasciato** e **Trascinamento annullato** | Un'app avvia, rilascia o annulla un trascinamento, con **Preferenze di lettura** > **Annuncia il trascinamento** su **Riproduci suono** o **Riproduci suono e leggi**. Lo segnalano solo le app che usano il trascinamento di Android, su Android 12L e versioni successive. Nessuna vibrazione integrata. |
| **Scorrimento** | Scorre un elenco. |
| **Avanzamento modificato** | Una barra di avanzamento seguita da SandFly, per esempio quella selezionata, avanza. Il tono sale con l'avanzamento. Viene riprodotto al massimo ogni 250 ms. Nessuna vibrazione integrata. |
| **Ingresso in un elenco** e **Uscita da un elenco** | La selezione entra in un elenco o ne esce. |
| **Azione completata o fine raggiunta** | Un'azione termina o la selezione raggiunge la fine di un elenco. |
| **Cambio di finestra** | Si apre una nuova finestra o schermata. |
| **Controllo di lettura successivo** e **Controllo di lettura precedente** | Selezioni un altro controllo di lettura. |
| **Gesto del bordo inferiore**, **Gesto del bordo al centro** e **Gesto del bordo superiore** | Le fasi di un gesto sul bordo. Assenti sugli smartwatch. |
| **Punto di inserimento spostato** | Spostandoti per caratteri, parole, righe o paragrafi, muovi il cursore nel campo di testo che stai modificando. |
| **Passaggio alla riga successiva** e **Ritorno alla riga precedente** | Uno scorrimento sposta la selezione su un elemento della riga sottostante o soprastante. |
| **Navigazione circolare** | Uno scorrimento supera l'ultimo elemento e raggiunge il primo, oppure supera il primo e raggiunge l'ultimo. Consulta [](#reading-wrap). |
| **Attività dell'agente avviata**, **Attività dell'agente completata**, **Domanda dell'agente**, **Agente fermato a un'azione sensibile** e **Attività dell'agente non riuscita** | Eventi dell'agente SandFly Pro. Solo nelle versioni con SandFly Pro. Consulta [](#pro). |
| **Errore ortografico** | Una parola scritta in modo errato. |
| **Link** | Un link nel testo. |
| **Testo formattato** | Testo formattato, per esempio in grassetto. |
| **Campo password** | Il focus passa a un campo password. Viene riprodotto insieme al suono della selezione. Nessuna vibrazione integrata. |
| **Campo obbligatorio** | Il focus passa a un campo che l'app indica come obbligatorio, su Android 16 e versioni successive. Viene riprodotto insieme al suono della selezione. Nessuna vibrazione integrata. |
| **Emoji** | Dopo un'emoji, con **Preferenze di lettura** > **Dopo i nomi delle emoji** su **Riproduci un suono**. Un tema sonoro può aggiungere una vibrazione, assente nel tema integrato. Consulta [](#verbosity-emoji). |
| **Schermo spento** e **Schermo attivato** | Lo schermo si spegne o si accende, in qualsiasi modalità della suoneria. **Schermo spento** viene riprodotto con **Preferenze di lettura** > **Schermo acceso e spento** > **Quando lo schermo si spegne** > **Schermo spento** su **Riproduci suono** o **Riproduci suono e leggi**. **Schermo attivato** viene riprodotto quando lo schermo si accende, prima dello sblocco. Assenti sugli smartwatch. Consulta [](#verbosity-screen-on-off). |
| **Sblocco** | Il telefono viene sbloccato, con **Preferenze di lettura** > **Schermo acceso e spento** > **Quando il telefono viene sbloccato** > **Dispositivo sbloccato** su **Riproduci suono** o **Riproduci suono e leggi**. Un tema sonoro può fornire suono e vibrazione, assenti nel tema integrato. Assente sugli smartwatch. |
| **Schermo nascosto** e **Schermo mostrato** | Lo schermo viene nascosto o mostrato di nuovo. Consulta [](#display). |
| **Caricamento** | È in corso il caricamento di una descrizione o di un altro risultato. |
| **Caricamento del modello AI sul dispositivo** | È in corso il caricamento del modello di IA sul dispositivo. |
| **Modalità di navigazione attiva** e **Modalità di navigazione disattivata** | La modalità di navigazione si attiva o si disattiva, con **Preferenze di lettura** > **Annuncia attivazione e disattivazione della modalità navigazione** su **Riproduci suono** o **Riproduci suono e leggi**. Consulta [](#web). |
| **Tastiera aperta** e **Tastiera chiusa** | Una tastiera sullo schermo si apre o si chiude, con **Preferenze di lettura** > **Annuncia tastiera mostrata o nascosta** su **Riproduci suono** o **Riproduci suono e leggi**. |
| **Notifica di SandFly** | SandFly pubblica una notifica su un canale di notifica privo di suono. |
| **Notifica ignorata** e **Tutte le notifiche cancellate** | Ignori una notifica, oppure tutte con **Cancella tutto** nell'area notifiche. Richiede l'accesso alle notifiche per SandFly. Le notifiche rimosse dalla loro app o da un tocco non riproducono nulla. Nessuna vibrazione integrata. |
| **Carica completa** | La batteria è completamente carica, con **Preferenze di lettura** > **Annuncia la carica completa** su **Riproduci suono** o **Riproduci suono e leggi**. Consulta [](#verbosity-announcements). |
| **Ricarica iniziata** e **Ricarica interrotta** | Un caricatore viene collegato o scollegato, con **Preferenze di lettura** > **Annuncia inizio o fine della ricarica** su **Riproduci suono** o **Riproduci suono e leggi**. Nessuna vibrazione integrata. Consulta [](#verbosity-announcements). |
| **Batteria in esaurimento** | Il livello della batteria scende alla soglia di avviso di batteria scarica del telefono. Nessuna vibrazione integrata. |
| **Attività rapide terminate** | Le Attività rapide terminano perché non è stato eseguito in tempo alcun gesto delle Attività rapide. Viene riprodotto con la vibrazione del clic. Consulta [](#gestures-quick-tasks). |
| **Menu circolare** | Le voci del menu circolare, con otto note. |
| **Display braille connesso**, **Display braille disconnesso**, **Comando braille non riuscito**, **Scorrimento braille automatico attivo**, **Scorrimento braille automatico disattivato** e **Tastiera braille calibrata** | Eventi dei display braille e della tastiera braille. Consulta [](#braille). |
| Da **Suono del controllo: pulsante** a **Suono del controllo: elemento dell'albero** | Suoni dei controlli, uno per ciascun tipo di controllo. Consulta [](#sound-control-sounds). |

#### Suoni di navigazione {#sound-navigation-sounds}

SandFly usa questi suoni per il feedback durante la navigazione. L'inizio e la fine di un gesto non hanno un suono proprio:

- **Controllo di lettura successivo** e **Controllo di lettura precedente** vengono riprodotti quando selezioni un altro controllo di lettura con un gesto, il menu circolare, una scorciatoia da tastiera o la tastiera braille.
- I suoni dei gesti sui bordi vengono riprodotti quando un dito tocca il bordo in cui inizia il gesto (**Gesto del bordo inferiore**, un tic grave), quando il gesto raggiunge la prima fase (**Gesto del bordo al centro**) e quando raggiunge la seconda (**Gesto del bordo superiore**). Facendo scivolare il dito indietro, ascolti il suono della fase a cui sei tornato. Sollevando il dito non viene riprodotto alcun suono. Per i gesti sui bordi, consulta [](#gestures).
- **Passaggio alla riga successiva** viene riprodotto quando uno scorrimento in avanti porta la selezione su un elemento della riga successiva. **Ritorno alla riga precedente** viene riprodotto quando uno scorrimento all'indietro la porta su un elemento della riga precedente. Ogni elemento di un elenco occupa una riga propria. Gli elementi affiancati, come le icone nella schermata Home o le celle di una tabella, condividono una riga. Il suono si aggiunge al suono della selezione e la sua vibrazione sostituisce la vibrazione della selezione. Il suono viene omesso quando la selezione passa a un'altra finestra.
- **Navigazione circolare** viene riprodotto quando con uno scorrimento o uno spostamento per intestazione, link o controllo superi l'ultimo elemento e raggiungi il primo, oppure superi il primo e raggiungi l'ultimo, con **Navigazione** > **Navigazione circolare** attivo. Si aggiunge al suono della selezione al posto di **Passaggio alla riga successiva** e la sua vibrazione sostituisce la vibrazione della selezione. Viene omesso quando è la pagina web stessa a tornare al primo o all'ultimo elemento.

#### Suono delle azioni disponibili {#sound-actions-available}

Il suono **Azioni disponibili** viene riprodotto per un elemento con azioni dell'app oltre a quelle standard, per esempio Rispondi e Inoltra su un messaggio di chat. Attivazione, pressione prolungata, scorrimento, espansione e altre azioni standard non contano, quindi per un pulsante ordinario il suono **Azioni disponibili** viene omesso. Lo stesso vale per i tasti delle tastiere sullo schermo. Trovi le azioni nel controllo di lettura **Azioni** e nel menu SandFly.

Un tema sonoro può aggiungere una vibrazione a questo suono, che nel tema integrato ne è privo.

**Preferenze di lettura** > **Azioni disponibili** imposta quando viene riprodotto:

- **Riproduci suono alla selezione**: dopo il suono della selezione. È l'opzione predefinita. L'eventuale vibrazione del tema sostituisce la vibrazione della selezione.
- **Riproduci suono dopo la lettura**: dopo che la descrizione dell'elemento è stata letta fino alla fine. Se passi oltre prima, il suono viene omesso. Se la voce è disattivata o silenziata da uno script, viene riprodotto dopo il suono della selezione.
- **Leggi**: SandFly dice «Azioni disponibili» dopo l'elemento, senza riprodurre il suono. Consulta [](#verbosity-items).
- **Disattivato**: omette suono e voce.

#### Tic durante lo scorrimento {#sound-scroll-ticks}

Quando scorri un elenco con due dita, SandFly riproduce un tic leggero per ogni elemento che oltrepassi. Se trascini lentamente, i tic sono più distanziati. Se trascini velocemente, sono più ravvicinati. Negli elenchi che non comunicano i propri elementi, viene riprodotto un tic ogni 48 dp di scorrimento. Il primo tic viene riprodotto appena il trascinamento raggiunge l'app. Il suono di scorrimento accompagna i tic, al massimo una volta ogni 250 ms, e il suo tono sale dall'inizio alla fine dell'elenco. Quando scorre SandFly, viene riprodotto solo il suono di scorrimento.

Durante la riproduzione di contenuti multimediali, gli scorrimenti non eseguiti con un dito non riproducono il suono di scorrimento. Mentre un'app riproduce altro audio, per esempio un messaggio vocale, o registra dal microfono al di fuori di una chiamata, gli scorrimenti che l'app esegue da sola non riproducono il suono di scorrimento; gli scorrimenti dei comandi di SandFly lo riproducono comunque. Mentre un pulsante che ha avviato una registrazione è tenuto premuto con un doppio tocco e pressione, gli scorrimenti non riproducono alcun suono.

### Disattiva singoli suoni e vibrazioni {#sound-individual}

**Suono e vibrazione** > **Singoli suoni e vibrazioni** contiene un interruttore per ogni suono, sotto **Suoni**, e per ogni vibrazione, sotto **Vibrazioni**. Tutti gli interruttori sono attivi per impostazione predefinita. Disattivando un suono, mantieni la sua vibrazione, e disattivando una vibrazione, mantieni il suo suono. Con **Feedback audio** e **Feedback con vibrazione** puoi ancora disattivare tutti i suoni o tutte le vibrazioni insieme.

Per riprodurre un suono o una vibrazione prima di modificare il relativo interruttore:

1. Sposta la selezione sull'interruttore.
2. Apri il menu delle azioni.
3. Scegli **Anteprima**.

Modificare l'interruttore non riproduce né suoni né vibrazioni.

L'elenco **Vibrazioni** ha anche interruttori per le vibrazioni senza suono: **Annuncio**, **Il gesto del bordo scorre indietro** e le vibrazioni della tastiera braille, come **Tastiera braille: digitazione di un carattere** e **Tastiera braille: niente da eliminare**. L'interruttore di una vibrazione disattiva anche la vibrazione che la sostituisce in un tema sonoro.

### Temi sonori {#sound-themes}

Un tema sonoro è un insieme di suoni e vibrazioni che sostituisce quelli integrati. Ogni tema ha anche impostazioni proprie per **Suoni e vibrazioni dei controlli**, **Audio 3D** e **Pronuncia comunque il tipo di controllo**. I suoni integrati formano il tema **SandFly**, che resta sempre disponibile.

**Suono e vibrazione** > **Temi audio** contiene queste parti:

- **Crea un nuovo tema**: crea un nuovo tema. Consulta [](#sound-themes-create).
- **Temi installati**: elenca tutti i temi installati. Il tema in uso mostra «In uso» nel riepilogo. Scegli un tema per aprirne le impostazioni. Consulta [](#sound-themes-manage).
- **Installa un tema**: **Da un file**, **Da un link**, **Directory di SandFly** e **Da una fonte**. Consulta [](#sound-themes-install).
- **Aggiornamenti**: **Aggiorna automaticamente i temi audio**, **Controlla gli aggiornamenti** e gli aggiornamenti in attesa. Consulta [](#sound-themes-updates).

#### Installa un tema sonoro {#sound-themes-install}

Un file tema è un file ZIP. Puoi installarlo in questi modi:

- **Da un file**: scegli un file tema con il selettore di file di sistema.
- **Da un link**: inserisci o incolla un link a un file tema o a un repository GitHub che contiene un tema e scegli **Installa**. I link devono iniziare con `https`.
- **Directory di SandFly**: contiene i temi caricati dagli utenti di SandFly. Seleziona un tema, poi scegli **Installa**, **Recensioni** (consulta [](#scripts-directory-reviews)) o **Segnala** per inviare allo sviluppatore di SandFly il motivo della segnalazione. **Cerca** cerca i temi per nome, autore o utente che li ha caricati. **Categoria**, **Ordina per**, l'accesso, i caricamenti, le categorie dei caricamenti, **I tuoi caricamenti** e **Notifiche delle recensioni** funzionano come per gli script. Consulta [](#scripts-directory).
- **Da una fonte**: elenca i repository su GitHub, GitLab, Codeberg, Gitea o Bitbucket. Scegli **Aggiungi origine** e inserisci l'indirizzo di un repository, per esempio `github.com/owner/repository`. Scegli una fonte per elencarne i file tema e scegli un file per installarlo. L'elenco contiene inizialmente il repository dei temi di SandFly. **Rimuovi origine** rimuove una fonte dall'elenco. I temi installati da quella fonte restano installati.
- Apri un file tema con SandFly da un gestore di file o dai download di un browser, oppure condividi con SandFly un file tema o un link da un'altra app, e scegli **Installa tema audio**.

Prima dell'installazione, SandFly mostra l'autore, la descrizione, il numero di suoni e vibrazioni, la licenza e gli eventuali file esclusi. Scegli **Installa e usa** per installare e usare il tema, oppure **Installa** per installarlo mantenendo quello in uso. Un tema con lo stesso nome di un tema installato lo sostituisce.

Nota: Gli smartwatch non dispongono di un selettore di file. Su uno smartwatch, installa i temi da un link. **Directory di SandFly**, **Da una fonte** e gli aggiornamenti sono disponibili solo sui telefoni.

#### Scegli e gestisci i temi {#sound-themes-manage}

1. Vai in **Suono e vibrazione** > **Temi audio**.
2. In **Temi installati**, scegli un tema. Si aprono le relative impostazioni:
   - **Usa questo tema**: passa al tema e alle relative impostazioni dei suoni dei controlli. La voce è assente per il tema in uso.
   - **Suoni e vibrazioni dei controlli**, **Audio 3D** e **Pronuncia comunque il tipo di controllo**: le impostazioni dei suoni dei controlli del tema. Consulta [](#sound-control-sounds).
   - **Suoni**: i suoni del tema. Consulta [](#sound-themes-replace).
   - **Informazioni sul tema**: mostra l'autore, la descrizione, il numero di suoni e vibrazioni, la licenza e il sito web.
   - **Salva come file del tema**: salva il tema come file ZIP che puoi condividere.
   - **Imposta versione**: imposta la versione del tema in `theme.json`, per esempio `1.2`.
   - **Carica nella directory di SandFly**: carica il tema. Se il tema è privo di una versione, SandFly ne chiede una prima del caricamento. Il nome identifica il tema. Il primo account che carica un tema con quel nome ne diventa il proprietario e per ogni caricamento serve una versione superiore. Se la directory contiene già un tema con gli stessi suoni, SandFly rifiuta il caricamento anche se il nome è diverso.
   - **Rimuovi**: rimuove il tema. È indisponibile per il tema **SandFly**.

Puoi modificare le impostazioni e i suoni di un tema e ascoltarne l'anteprima anche mentre ne usi un altro. Il menu delle azioni di ciascun tema nell'elenco contiene **Usa questo tema**, **Suoni**, **Salva come file del tema** e **Rimuovi**.

#### Aggiorna i temi sonori {#sound-themes-updates}

Una volta al giorno SandFly cerca nuove versioni dei temi installati dalla directory di SandFly o da una fonte. Un tema è più recente se la sua `version` in `theme.json` è superiore. Per controllare subito, vai in **Temi audio** > **Controlla gli aggiornamenti**.

Con **Aggiorna automaticamente i temi audio** attivo, SandFly installa le nuove versioni senza chiedere conferma. Se il tema è in uso, continui a usarlo con le impostazioni della nuova versione. Se l'opzione è disattivata, le nuove versioni sono elencate in **Aggiornamenti**. Selezionane una per aprire la finestra di installazione. I temi installati da un file o da un link sono esclusi dagli aggiornamenti.

#### Sostituisci singoli suoni {#sound-themes-replace}

Puoi sostituire qualsiasi suono di un tema con un file audio. Per sostituire suoni senza installare un tema, usa il tema **SandFly**.

1. Vai in **Suono e vibrazione** > **Temi audio**.
2. Scegli un tema, poi **Suoni**.
3. Scegli un suono. Nel titolo della finestra di dialogo compaiono il suono e il nome del file, per esempio «Clic (tick)».
4. Scegli una di queste opzioni:
   - **Scegli un file audio**: apre il selettore di file. Un suono può occupare fino a 5 MB ed essere in formato WAV, OGG, MP3 o FLAC.
   - **Scegli da cartella**: elenca i file audio e le sottocartelle di una cartella. La prima volta si apre il selettore di cartelle per scegliere la cartella. Consulta [](#sound-themes-folder).
   - **Cambia cartella**: apre il selettore di cartelle per scegliere un'altra cartella per **Scegli da cartella**. Compare dopo che scegli una cartella.
   - **Ascolta**: riproduce il suono.
   - **Nessun suono**: lascia l'evento senza suono.
   - **Usa il suono di SandFly**: torna al suono integrato.

Il riepilogo di ogni suono mostra **Suono di SandFly**, **Suono del tema** o **Nessun suono**. **Sblocco**, che è privo di suono integrato, mostra **Nessun suono** finché non scegli un file. Nel menu delle azioni di ogni suono trovi anche **Ascolta**, **Imposta su nessun suono**, **Usa il suono di SandFly** e **Scegli un file audio**. **Usa i suoni di SandFly per tutti** rimuove tutti i suoni del tema e usa quelli integrati.

L'elenco contiene anche suoni che non compaiono in **Singoli suoni e vibrazioni**. **Cambio del volume** viene riprodotto a ogni incremento o decremento di un livello del volume quando **Feedback sulla modifica del volume** è impostato su un tono (consulta [](#buttons)). I suoni di digitazione della tastiera braille vengono riprodotti con **Suoni di digitazione** attivo nelle impostazioni della tastiera braille (consulta [](#braille)).

#### Suoni per altri eventi {#sound-themes-event-sounds}

Sotto i suoni integrati, **Suoni** elenca gli eventi privi di suono integrato. Per questi eventi viene riprodotto solo un suono che scegli tu o che fornisce il tema. Finché non ne scegli uno, il comportamento resta quello abituale. Il riepilogo mostra **Nessun suono** o **Suono del tema**. **Nessun suono** rimuove il suono. Questi eventi sono privi di vibrazione e di interruttore in **Singoli suoni e vibrazioni**.

- **Digitazione**: **Carattere digitato**, **Lettera maiuscola digitata**, **Spazio digitato**, **Nuova riga digitata**, **Carattere digitato in un campo password** e **Carattere eliminato**. Vengono riprodotti con ogni tastiera, sullo schermo o fisica, eccetto la tastiera braille, che ha i propri suoni di digitazione. La sostituzione di una parola da parte della tastiera, per esempio con una correzione o un suggerimento, non riproduce un suono di digitazione. Quando viene riprodotto **Carattere digitato in un campo password**, SandFly omette l'annuncio «Punto elenco» per ogni carattere digitato in un campo password.
- **Modifica del testo**: **Testo eliminato**, se elimini più di un carattere alla volta, e **Testo tagliato**, **Testo copiato** e **Testo incollato**, per i comandi **Taglia**, **Copia** e **Incolla** di SandFly.
- **Spostamento nel testo**: **Spostamento per carattere**, **Spostamento per parola**, **Spostamento per riga** e **Spostamento per paragrafo**. In un campo di testo in modifica, il suono viene riprodotto al posto di **Punto di inserimento spostato**.
- **Elemento selezionato**: **Intestazione**, **Testo in grassetto** e **Testo in corsivo** (testo con una parte in grassetto o corsivo), **Elemento disattivato**, **Selezionato** e **Non selezionato** (caselle di controllo e pulsanti di opzione), **Interruttore attivo** e **Interruttore disattivo** (interruttori e pulsanti di attivazione) e **Primo elemento di un elenco** e **Ultimo elemento di un elenco**. Vengono riprodotti insieme al suono della selezione. **Selezionato**, **Non selezionato**, **Interruttore attivo** e **Interruttore disattivo** vengono riprodotti anche quando un clic cambia lo stato e quando un riquadro delle impostazioni rapide comunica il nuovo stato dopo il clic. L'ultimo elemento di un elenco conta solo quando l'app comunica il numero di elementi.
- **Modifiche dello schermo**: **Finestra di dialogo aperta**, **Popup aperto** e **Popup chiuso**, per menu a comparsa, elenchi a discesa e opzioni di un'app sulla schermata Home, **Espanso** e **Compresso**, quando un clic espande o comprime un elemento, e **Avanzamento completato**, quando una barra di avanzamento seguita da SandFly raggiunge 100%. **Popup chiuso** viene riprodotto solo per le finestre a comparsa che hanno una finestra propria. Le finestre a comparsa della tastiera sullo schermo sono prive di entrambi i suoni. Con **Suono e vibrazione** > **I suoni di finestre di dialogo e popup sostituiscono Cambio di finestra** attivo, un cambio di finestra per cui viene riprodotto **Finestra di dialogo aperta**, **Popup aperto** o **Popup chiuso** non riproduce il suono **Cambio di finestra**.
- **SandFly**: **SandFly attivato** e **SandFly disattivato**, **Voce attivata** e **Voce disattivata** (comando **Attiva o disattiva feedback vocale**), **Tocco diretto attivato** e **Tocco diretto disattivato**, **Traduzione automatica attivata** e **Traduzione automatica disattivata** (controllo di lettura **Traduzione automatica**) e **Voce tradotta**, quando la traduzione automatica traduce la voce o una notifica.

#### Scegli suoni da una cartella {#sound-themes-folder}

**Scegli da cartella** elenca una cartella del telefono. Scegli un suono e poi **Scegli da cartella**. La prima volta scegli la cartella con il selettore di cartelle.

L'elenco mostra prima le sottocartelle, poi i file audio, ciascun gruppo ordinato per nome. Per ogni cartella vengono elencate fino a 2.000 voci.

- Viene riprodotto il file selezionato con il focus di accessibilità. Sposta la selezione altrove per interrompere la riproduzione.
- Scegli un file per usarlo per il suono.
- Scegli una sottocartella per elencarne il contenuto. **Cartella superiore** o Indietro torna alla cartella di livello superiore.

Se la cartella viene rimossa o SandFly non riesce più a leggerla, il selettore di cartelle si riapre.

#### Crea un tema sonoro {#sound-themes-create}

1. Vai in **Suono e vibrazione** > **Temi audio**.
2. Scegli **Crea un nuovo tema**.
3. Inserisci un **Nome** diverso da quelli dei temi installati. **Descrizione**, **Autore**, **Versione** e **Sito web** sono facoltativi.
4. Scegli **OK**. Si apre l'elenco dei suoni del tema.
5. Imposta **Suoni e vibrazioni dei controlli**, **Audio 3D** e **Pronuncia comunque il tipo di controllo** e scegli un file audio per ciascun suono che vuoi sostituire.
6. Scegli **Salva** per salvare il tema e usarlo, oppure **Salva come file del tema** per salvarlo come file ZIP senza usarlo.

Per uscire senza salvare, torna indietro e scegli **Scarta**. **Continua a modificare** torna al tema. Se lasci **Suoni e vibrazioni dei controlli** com'è, l'opzione si attiva quando il tema salvato contiene suoni dei controlli.

#### File dei temi {#sound-themes-files}

Un file tema è un file ZIP che contiene un file `theme.json` e i file audio nella stessa cartella. La cartella può trovarsi anche dentro una cartella dello ZIP, come in uno ZIP creato da GitHub a partire da un repository. Un repository GitHub con `theme.json` e i suoni nella radice è quindi un tema. Puoi installare anche un file ZIP di suoni senza `theme.json`. Il tema usa il nome del file.

- Assegna a ogni file audio il nome del suono che sostituisce e l'estensione del suo formato, per esempio `focus.wav` o `tick.ogg`. La finestra di dialogo di ogni suono in **Suoni** mostra il suo nome di file. Un tema può includere solo i suoni che modifica.
- Sono supportati i file WAV, OGG, MP3, FLAC, M4A, AAC e Opus, fino a 5 MB per file e 50 MB per tema. SandFly esclude durante l'installazione i file che Android non riesce a riprodurre.
- `theme.json` può impostare nome, autore, descrizione, licenza e sito web del tema, le impostazioni dei suoni dei controlli, i suoni impostati come assenti e le vibrazioni. Una vibrazione può avere fino a tre forme, una per ciascuno dei tre tipi di vibrazione.
- I file di licenza e le note, come `LICENSE.txt` o `README.md`, vengono conservati con il tema. Gli altri file vengono esclusi.

Per il formato completo dei file, con tutti i nomi dei suoni e delle vibrazioni, consulta [Temi sonori](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Suoni e vibrazioni dei controlli {#sound-control-sounds}

Con i suoni dei controlli attivi, quando selezioni un controllo senti il suono e la vibrazione del suo tipo al posto di quelli della selezione, e SandFly omette il tipo di controllo, per esempio «pulsante». Sono disponibili suoni per pulsanti, caselle di controllo (compresi interruttori e pulsanti di attivazione), pulsanti di opzione, campi modificabili, elenchi a discesa, cursori, barre di avanzamento, immagini, orologi, schede, voci di menu e voci di elenco e, nelle pagine web, link ed elementi ad albero.

Per attivare i suoni dei controlli:

1. Vai in **Suono e vibrazione** > **Temi audio**.
2. Scegli il tema in uso, poi attiva **Suoni e vibrazioni dei controlli**. L'opzione è disattivata per impostazione predefinita.

Le impostazioni di ogni tema:

- **Suoni e vibrazioni dei controlli**: riproduce i suoni e le vibrazioni dei controlli.
- **Audio 3D**: imposta quando i suoni dei controlli provengono dalla posizione dei controlli. Consulta [](#sound-3d-audio).
- **Pronuncia comunque il tipo di controllo**: pronuncia il tipo del controllo dopo il suono. È attivo per impostazione predefinita nel tema **SandFly** e disattivato negli altri temi, a meno che il tema non lo abiliti.

Un elemento che non è di per sé un controllo, per esempio una riga di Impostazioni, riproduce il suono del primo controllo che contiene, per esempio il suo interruttore. Se non contiene controlli, riproduce il suono del tipo di elemento, per esempio una voce di elenco. I tasti della tastiera sullo schermo mantengono il suono di selezione. Una vibrazione di un controllo viene riprodotta anche con **Feedback audio** disattivato, così puoi distinguere i controlli dalla vibrazione. Se il suono di un tipo di controllo è disattivato in **Singoli suoni e vibrazioni** o impostato come assente dal tema, viene riprodotto il suono di selezione e SandFly pronuncia il tipo di controllo.

Ogni tema conserva le proprie impostazioni per i suoni dei controlli. Cambiando tema, passi alle relative impostazioni.

#### Audio 3D {#sound-3d-audio}

I suoni dei controlli provengono dalla posizione del controllo sullo schermo, per esempio da sinistra per un controllo a sinistra e da più in alto per uno vicino al bordo superiore. Con l'audio 3D, i suoni si basano su misurazioni del modo in cui la testa riceve il suono da ciascuna direzione. Senza audio 3D, i suoni si spostano solo tra sinistra e destra.

**Audio 3D** offre queste opzioni:

- **Con le cuffie**: l'opzione predefinita. L'audio 3D viene riprodotto quando l'audio di SandFly è inviato a cuffie cablate o USB, cuffie o auricolari Bluetooth oppure apparecchi acustici. Da Android 13 in poi, SandFly controlla dove viene riprodotto il suo audio. Un altoparlante Bluetooth o un'auto connessi che non riproducono l'audio di SandFly non contano. Nelle versioni precedenti, contano tutte le cuffie collegate.
- **Sempre**: audio 3D anche sull'altoparlante del telefono.
- **Mai, solo destra e sinistra**: i suoni si spostano solo tra sinistra e destra.
- **Con le cuffie, altrimenti al centro**: usa l'audio 3D con le cuffie, come **Con le cuffie**. Sull'altoparlante del telefono e sulle altre uscite, i suoni provengono dal centro e restano fermi.

### Impostazioni dell'uscita audio {#sound-audio-output}

**Uscita audio**, nelle impostazioni di SandFly, contiene queste voci:

- **Dispositivo di uscita audio**: dove riprodurre la voce e i suoni. Consulta [](#sound-output-device).
- **Cambia uscita con questi dispositivi**: le uscite che, finché sono collegate, spostano l'audio di SandFly su un'altra uscita. Consulta [](#sound-speaker-devices).
- **Uscita con questi dispositivi**: dove riprodurre l'audio di SandFly mentre una di quelle uscite è collegata. Consulta [](#sound-speaker-devices).
- **Altoparlante quando il telefono è lontano dall'orecchio**: sposta le chiamate tra auricolare interno e altoparlante. Consulta [](#sound-calls).
- **Mantieni la voce sul telefono durante la trasmissione**: consulta [](#sound-casting).
- **Reimposta l'audio di accessibilità dopo le chiamate**: consulta [](#sound-calls).
- **Canale audio di SandFly**: il volume a cui vengono riprodotti la voce e i suoni. Consulta [](#sound-speech-volume).
- **Attenuazione automatica audio**: consulta [](#sound-ducking).
- **Livello di attenuazione automatica audio**: consulta [](#sound-ducking).
- **Mantieni attivi i dispositivi Bluetooth** e **Livello del rumore di mantenimento**: consulta [](#sound-bluetooth-keep-awake).
- **Audio a bassa latenza**: consulta [](#sound-low-latency).

### Scegli il dispositivo di uscita audio {#sound-output-device}

**Uscita audio** > **Dispositivo di uscita audio** imposta dove riprodurre la voce e i suoni di SandFly:

- **Predefinito del sistema**: l'opzione predefinita. Android sceglie l'uscita.
- **Altoparlante del telefono**: l'altoparlante del telefono, anche quando sono collegate cuffie Bluetooth o cablate.
- Un dispositivo collegato, per nome, per esempio un dispositivo Bluetooth, cablato, USB o un apparecchio acustico. L'elenco mostra i dispositivi attualmente collegati.

Un dispositivo Bluetooth che scegli riceve l'audio tramite l'instradamento di Android, come con **Predefinito del sistema**, quindi il dispositivo non entra in modalità chiamata. Se Android indirizza l'audio a un altro dispositivo mentre il dispositivo Bluetooth scelto è collegato, l'audio resta sull'altro dispositivo. I dispositivi cablati, USB e gli apparecchi acustici ricevono l'audio direttamente.

La scelta resta in vigore quando colleghi o scolleghi dispositivi e quando altre app iniziano a riprodurre audio. Quando il dispositivo scelto è scollegato, l'impostazione ne mostra il nome con «(disconnesso)» e l'audio segue l'instradamento di Android fino a quando il dispositivo si ricollega. Durante le telefonate e mentre un'altra app usa il microfono per una chiamata o per un assistente vocale, Android sceglie l'uscita.

Il controllo di lettura **Dispositivo di uscita audio** cambia l'impostazione con uno scorrimento verso l'alto o verso il basso. Consulta [](#sound-reading-controls).

### Cambia uscita con alcuni dispositivi {#sound-speaker-devices}

**Uscita audio** > **Cambia uscita con questi dispositivi** elenca le uscite Bluetooth, cablate e USB collegate ora o in precedenza mentre SandFly era attivo. Mentre è collegato un dispositivo che hai selezionato, SandFly riproduce la voce e i suoni sull'uscita impostata in **Uscita con questi dispositivi**, indipendentemente da **Dispositivo di uscita audio**. Per esempio, seleziona un altoparlante Bluetooth per sentire la voce sul telefono mentre la musica suona dall'altoparlante. Lascia deselezionati gli auricolari per sentire la voce negli auricolari quando sono collegati.

I dispositivi sono elencati per nome, quindi due dispositivi con lo stesso nome costituiscono una sola opzione. Finché non colleghi un dispositivo, l'impostazione indica che nessun dispositivo Bluetooth o cablato è stato ancora collegato.

**Uscita audio** > **Uscita con questi dispositivi** imposta dove vengono riprodotti la voce e i suoni mentre un dispositivo selezionato è collegato:

- **Altoparlante del telefono**: l'opzione predefinita.
- **Cuffie cablate**: cuffie cablate o USB, oppure un dispositivo audio USB. Per esempio, seleziona un altoparlante Bluetooth e scegli **Cuffie cablate** per sentire la voce negli auricolari cablati mentre la musica viene riprodotta dall'altoparlante.
- Un dispositivo collegato, per nome. L'elenco mostra i dispositivi attualmente collegati, tranne quelli selezionati e quelli cablati.

Mentre l'uscita scelta è scollegata, la voce e i suoni vengono riprodotti sull'altoparlante del telefono. Un dispositivo Bluetooth che scegli riceve l'audio tramite l'instradamento di Android, come in **Dispositivo di uscita audio**. L'impostazione è indisponibile finché non selezioni un dispositivo in **Cambia uscita con questi dispositivi**.

### Scegli il canale audio di SandFly {#sound-speech-volume}

**Uscita audio** > **Canale audio di SandFly** imposta il volume a cui vengono riprodotti la voce e i suoni di SandFly:

- **Volume Accessibilità**: l'opzione predefinita.
- **Volume multimediale**.
- **Volume della suoneria**: la voce viene riprodotta come suoneria. Resta sul telefono quando riproduci contenuti multimediali su un altro dispositivo, può essere riprodotta dall'altoparlante del telefono con le cuffie collegate ed è silenziosa se la suoneria è silenziosa.
- **Volume chiamata, auricolare**: la voce viene riprodotta come una chiamata, tramite l'auricolare interno quando non sono collegate cuffie.

Quando **Dispositivo di uscita audio** invia l'audio all'altoparlante del telefono o a un dispositivo cablato, USB o a un apparecchio acustico, la voce usa il volume di accessibilità.

Quando la voce usa un volume diverso da quello di accessibilità, Android riproduce i suoni di accessibilità delle altre app, per esempio i toni della dettatura, al volume multimediale.

Il controllo di lettura **Canale audio di SandFly** passa da un canale all'altro e **Volume Accessibilità** modifica il volume di accessibilità. Consulta [](#sound-reading-controls).

Il comando **Voce sull'auricolare**, nella categoria **Voce**, imposta **Canale audio di SandFly** su **Volume chiamata, auricolare** e torna al volume scelto in precedenza, o a **Volume Accessibilità** se il valore precedente è sconosciuto. SandFly annuncia il volume a cui è passato. Per impostazione predefinita il comando è privo di gesto. Consulta [](#gestures-change). Il comando cambia soltanto dove vengono riprodotti la voce e i suoni di SandFly.

### Abbassa gli altri audio mentre SandFly parla {#sound-ducking}

**Uscita audio** > **Attenuazione automatica audio** abbassa il volume degli altri audio, per esempio la musica, mentre SandFly parla. È attivo per impostazione predefinita. Il controllo di lettura **Attenuazione automatica audio** e il comando **Attenuazione automatica audio**, nella categoria **Voce**, lo attivano e lo disattivano.

**Uscita audio** > **Livello di attenuazione automatica audio** imposta di quanto viene abbassato l'altro audio:

- **Predefinito del sistema**, l'opzione predefinita: Android abbassa l'altro audio di una quantità fissa. Alcune app invece vanno in pausa.
- Da **Volume multimediale 90%** a **Volume multimediale 5%**: mentre vengono riprodotti contenuti multimediali e SandFly parla, SandFly abbassa il volume multimediale a quella percentuale del suo valore e lo ripristina 0,5 secondi dopo la fine della voce. Il volume multimediale resta almeno a un livello. Se tu o un'app modificate il volume multimediale mentre è abbassato, resta il nuovo volume. Se SandFly si arresta mentre il volume è abbassato, lo ripristina al successivo avvio, a meno che il volume non sia cambiato. Quando **Canale audio di SandFly** è impostato su **Volume multimediale**, viene usata invece l'attenuazione di Android, perché abbassare il volume multimediale abbasserebbe anche la voce. Consulta [](#sound-speech-volume).

Per mantenere il volume dell'altro audio, disattiva **Attenuazione automatica audio**.

Gli altri audio mantengono il volume mentre la voce di SandFly viene riprodotta su un'altra uscita, per esempio quando ascolti la voce sull'altoparlante del telefono e la musica su un altoparlante Bluetooth. Consulta [](#sound-output-device) e [](#sound-speaker-devices).

### Audio a bassa latenza {#sound-low-latency}

**Uscita audio** > **Audio a bassa latenza** riproduce suoni e voce di SandFly attraverso il percorso audio più veloce del dispositivo, così iniziano prima. È attivo per impostazione predefinita su telefoni e tablet e disattivato sugli smartwatch. Se la voce o i suoni si interrompono o si sentono male, disattivalo.

- La voce usa il percorso rapido da Android 11 in poi. Nelle versioni precedenti lo usano solo i suoni.
- La voce viene riprodotta nel modo abituale durante le chiamate, subito dopo l'inizio o la fine di una chiamata, mentre un'app registra con il microfono e con i motori vocali che riproducono l'audio direttamente. Mentre una chiamata squilla, la voce usa il percorso rapido, che evita l'auricolare interno.
- Per riprendere la voce a metà parola dopo una pausa serve **Audio a bassa latenza**. Consulta [](#speech-pause). Se lo disattivi, gli effetti vocali funzionano soltanto quando il dispositivo li supporta come effetto audio. Consulta [](#voice-effects).

### Mantieni attivi i dispositivi Bluetooth {#sound-bluetooth-keep-awake}

Dopo un periodo senza suoni, alcune cuffie e alcuni altoparlanti Bluetooth spengono l'audio e, quando lo riaccendono, tagliano l'inizio della riproduzione vocale successiva. **Uscita audio** > **Mantieni attivi i dispositivi Bluetooth** riproduce una traccia quasi silenziosa mentre la voce di SandFly viene riprodotta su un dispositivo Bluetooth, per far sì che il dispositivo mantenga attivo l'audio:

- **Disattivato**: l'opzione predefinita.
- **30 secondi**, **1 minuto**, **5 minuti** o **15 minuti**: la traccia viene riprodotta per il tempo scelto dopo l'ultima riproduzione vocale o sonora di SandFly. La voce o il suono successivo la fa ripartire.
- **Sempre durante la connessione**: la traccia viene riprodotta per tutto il tempo in cui l'audio di SandFly è instradato verso un dispositivo Bluetooth collegato.

La traccia viene riprodotta come audio multimediale al volume multimediale. Si interrompe quando i contenuti multimediali passano a un'altra uscita, durante le chiamate e quando un'app registra con il microfono. Il volume degli altri audio resta invariato. SandFly esclude questa traccia dal rilevamento della riproduzione multimediale. La condizione **Riproduzione multimediale** delle regole, **Durante la riproduzione di contenuti multimediali** per le notifiche e i tasti del volume funzionano come se la traccia non ci fosse. Android e le altre app la considerano una riproduzione multimediale, quindi a schermo spento i tasti del volume modificano il volume multimediale mentre la traccia viene riprodotta.

**Uscita audio** > **Livello del rumore di mantenimento** imposta il contenuto della traccia: **Silenzioso**, l'opzione predefinita, oppure un rumore debole da -90 a -50 dBFS. Alcuni dispositivi considerano l'audio molto debole come silenzio e spengono comunque l'audio. In questi casi, scegli un livello più alto. Parti da -90 dBFS e passa al livello successivo finché la riproduzione della voce inizia per intero. L'impostazione compare quando **Mantieni attivi i dispositivi Bluetooth** è su un valore diverso da **Disattivato**.

Mentre la traccia viene riprodotta, il telefono tiene aperta la connessione audio al dispositivo. Le cuffie collegate a due dispositivi contemporaneamente rimangono connesse al telefono e potrebbero non passare all'audio dell'altro dispositivo. La connessione aperta consuma più batteria sul telefono e sul dispositivo, soprattutto con **Sempre durante la connessione**.

### Mantieni la voce sul telefono durante la trasmissione {#sound-casting}

**Uscita audio** > **Mantieni la voce sul telefono durante la trasmissione** evita che la trasmissione e la duplicazione dello schermo inviino la voce e i suoni di SandFly al televisore o all'altoparlante. In questo caso, anche le registrazioni dello schermo sono prive di audio di SandFly. È disattivato per impostazione predefinita. Richiede Android 10 o successivo.

### Chiamate {#sound-calls}

**Uscita audio** ha due impostazioni per le chiamate.

**Altoparlante quando il telefono è lontano dall'orecchio** passa all'altoparlante durante una chiamata quando allontani il telefono dall'orecchio e torna all'auricolare interno quando lo riavvicini. È disattivato per impostazione predefinita e richiede Android 12 o successivo. Funziona solo mentre SandFly è attivo e fuori dalla pausa e sposta la chiamata solo tra auricolare interno e altoparlante. Le cuffie Bluetooth e cablate restano in uso. Una chiamata che inizia con il telefono lontano dall'orecchio va all'altoparlante.

L'impostazione richiede un'autorizzazione che Android non concede ai lettori di schermo. Finché non è concessa, il riepilogo mostra il comando che la concede. Puoi concederla così:

- Con Shizuku in esecuzione, attiva l'impostazione. SandFly concede l'autorizzazione tramite Shizuku. Consulta [](#updates).
- Esegui il comando con adb. Per copiarlo, apri il menu delle azioni sull'impostazione e scegli **Copia comando**. Poi torna in **Uscita audio**. Senza Shizuku, l'interruttore è indisponibile finché non concedi l'autorizzazione.

SandFly usa il sensore di prossimità per rilevare quando tieni il telefono all'orecchio.

**Reimposta l'audio di accessibilità dopo le chiamate** sposta l'audio di SandFly su un'altra uscita quando Android lascia l'audio di accessibilità sull'auricolare interno dopo una chiamata, per esempio dopo una chiamata in un'app di messaggistica. È disattivato per impostazione predefinita, richiede Android 13 o successivo e funziona tramite Shizuku o root. Quando lo attivi, SandFly chiede a Shizuku l'autorizzazione. Senza Shizuku, il riepilogo mostra un comando adb che ripristina l'audio una volta. Apri il menu delle azioni sull'impostazione e scegli **Copia comando** per copiarlo. Il comando funziona solo su alcuni dispositivi.

### Controlli di lettura per suono e volume {#sound-reading-controls}

Questi controlli di lettura modificano le impostazioni del suono e del volume con uno scorrimento verso l'alto o il basso. Aggiungili in **Controlli di lettura**. Consulta [](#commands).

- **Dispositivo di uscita audio**: passa da un'opzione di **Dispositivo di uscita audio** all'altra.
- **Canale audio di SandFly**: passa da un'opzione di **Canale audio di SandFly** all'altra.
- **Attenuazione automatica audio**: attiva o disattiva **Attenuazione automatica audio**.
- **Volume Accessibilità**: aumenta o riduce il volume di accessibilità.
- **Volume multimediale**, **Volume delle chiamate**, **Volume della suoneria**, **Volume delle notifiche** e **Volume sveglia**: aumentano o riducono di un livello ciascun volume e annunciano il nuovo valore. Per passare da o alla modalità silenziosa con il volume della suoneria o delle notifiche serve **Accesso a Non disturbare**.
- **Modalità audio**: imposta la suoneria su suono, vibrazione o silenzioso. Per attivare o disattivare la modalità silenziosa serve **Accesso a Non disturbare**.

Il comando **Attiva o disattiva Non disturbare**, nella categoria **Azioni di sistema**, attiva o disattiva Non disturbare e annuncia «Non disturbare attivato» o «Non disturbare disattivato». Per impostazione predefinita il comando è privo di gesto. Richiede **Accesso a Non disturbare**. In assenza dell'autorizzazione, SandFly apre l'impostazione che permette di concederla. Consulta [](#commands).
