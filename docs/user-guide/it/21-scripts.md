## Script ed etichette personalizzate {#scripts}

Uno script modifica il funzionamento di SandFly in una o in tutte le app, oppure aggiunge comandi a SandFly. Può cambiare le etichette degli elementi o nasconderli, modificare ciò che SandFly dice, aggiungere azioni, gesti e scorciatoie da tastiera ed eseguire passaggi quando succede qualcosa sullo schermo. Puoi installare script scritti da altre persone o crearne di tuoi nel generatore di script senza scrivere codice.

Un'etichetta personalizzata è un nome che assegni a un elemento senza nome o con un nome errato, per esempio a un pulsante senza etichetta.

Gli script funzionano solo su telefoni e tablet. Sugli smartwatch e sui televisori, SandFly dice «Gli script non sono disponibili su questo dispositivo».

Per scrivere script in Lua, consulta [](#api-scripting).

### Script {#scripts-overview}

Nelle impostazioni di SandFly, **Script** elenca gli script installati in due gruppi:

- **Script delle app** contiene gli script che si eseguono nelle app che indicano.
- **Plug-in globali** contiene gli script che si eseguono in tutte le app.

Per ogni script vedi se è attivo, dove viene eseguito e la sua versione. Seleziona uno script per aprirne la pagina. Consulta [](#scripts-manage).

Nella schermata **Script** trovi anche:

- **Disattiva tutti gli script** interrompe tutti gli script. Gli script restano installati e ciascuno conserva la sua impostazione di attivazione.
- **Nuovo script** crea uno script nel generatore di script. Consulta [](#scripts-builder).
- **Nuovo script da codice** installa uno script a partire dal codice che inserisci. Consulta [](#scripts-code).
- **Crea uno script con SandFly Pro** chiede a SandFly Pro di scrivere uno script a partire dalla tua descrizione. Consulta [](#scripts-builder-pro).
- **Importa script** installa uno script da un file. Consulta [](#scripts-install).
- **Directory di SandFly** raccoglie gli script caricati dagli utenti di SandFly. Consulta [](#scripts-directory).
- **Origini degli script** elenca dove trovare gli script. Consulta [](#scripts-sources).
- **Aggiorna gli script automaticamente** e **Controlla gli aggiornamenti**. Consulta [](#scripts-updates).
- **Aggiungi lo script di esempio** installa uno script di esempio che annuncia il nome di ogni app quando ci passi. Puoi usarlo come punto di partenza. La voce scompare dopo l'installazione.

Gli script non modificano le schermate di SandFly, per esempio quella delle impostazioni. Si fermano quando SandFly è in pausa e quando lo schermo è spento, a meno che tu non consenta loro di continuare con lo schermo spento.

### Installa uno script {#scripts-install}

Uno script è un file `.lua` di massimo 1 MB o un file `.zip` di massimo 5 MB che contiene un file `main.lua`.

Per installare uno script da un file:

1. Vai in **Script** > **Importa script**.
2. Scegli il file `.lua` o `.zip`.
3. Controlla la finestra di installazione, poi seleziona **Installa**. Consulta [](#scripts-install-dialog).

Puoi anche aprire o condividere un file di script o un link `https` al file con **Installa script SandFly**, per esempio da un'app di messaggistica, da un gestore di file o dai download di un browser. Quando un'altra app invia un link, SandFly mostra l'indirizzo e scarica lo script solo dopo che selezioni **Scarica**. Se il link punta all'intero repository, apri lo script nel repository e condividi il link al file.

#### Trova gli script nelle origini degli script {#scripts-sources}

Un'origine degli script è un repository pubblico di script su GitHub, GitLab, Codeberg, Gitea o Bitbucket. **Script** > **Origini degli script** elenca le origini. Il repository di script di SandFly compare nell'elenco per impostazione predefinita.

Per aggiungere un'origine:

1. Vai in **Script** > **Origini degli script** > **Aggiungi origine**.
2. Inserisci l'indirizzo del repository o di un suo ramo o cartella, per esempio `github.com/owner/repository`.
3. Seleziona **Aggiungi**.

Seleziona un'origine per elencarne gli script. Seleziona uno script per scaricarlo e aprire la finestra di installazione. Se l'elenco non si carica, seleziona **Riprova**. **Rimuovi origine** rimuove l'origine dall'elenco. Gli script che hai installato da quell'origine restano installati.

#### Directory di SandFly {#scripts-directory}

La directory di SandFly raccoglie script, temi sonori ed elementi di SandFly, come le macro, caricati dagli utenti. Per gli elementi, consulta [](#profiles-item-directory). **Script** > **Directory di SandFly** elenca gli script della directory e mostra la versione, l'eventuale firma di SandFly, chi li ha caricati, la categoria, la valutazione e la descrizione. **Cerca** cerca per nome, autore o utente che ha caricato lo script. **Categoria** elenca gli script di una categoria o quelli senza categoria. **Ordina per** permette di scegliere tra **Nome, dalla A alla Z**, **Nome, dalla Z alla A**, **Aggiunti più di recente**, **Aggiornati di recente**, **Valutazione più alta** e **Più scaricati**. L'ordine si applica a tutti gli elenchi della directory. **Mostra altro** carica i 50 risultati successivi.

Seleziona uno script, poi scegli:

- **Installa** per scaricarlo e aprire la finestra di installazione.
- **Recensioni** per elencare le recensioni. Consulta [](#scripts-directory-reviews).
- **Segnala** per inviare una segnalazione con il motivo allo sviluppatore di SandFly, per esempio per codice dannoso o contenuti estranei alla directory.

Per caricare uno script, apri la sua pagina in **Script** e seleziona **Carica nella directory di SandFly**. Serve un account SandFly. Se non hai eseguito l'accesso, SandFly te lo chiede prima di caricare lo script. Consulta [](#sandfly-account).

Prima di ogni caricamento, SandFly mostra un messaggio sul diritto di distribuzione. Carica solo contenuti che hai creato o che hai il permesso di condividere. Per caricarli, seleziona **Accetta e carica**. Se il caricamento contiene file che SandFly indica come non appartenenti a chi li carica, per esempio i suoni di un altro lettore di schermo, il caricamento viene rifiutato e viene aggiunto un avviso all'account.

Ogni script è identificato dall'`id` nel suo manifest. Il primo account che carica un determinato `id` ne diventa il proprietario ed è l'unico a poterne caricare versioni più recenti. Ogni caricamento richiede un valore di `version` maggiore dei precedenti. Gli script identici a uno già nella directory vengono rifiutati anche se hanno un altro `id` o nome.

Dopo aver caricato un elemento senza categoria, seleziona **Scegli categoria** per inserirlo in una categoria. Lo sviluppatore di SandFly gestisce l'elenco delle categorie e può spostare un caricamento in un'altra categoria. Ogni nuova versione mantiene la categoria di quella precedente.

In **Caricamenti**, **Account SandFly** ti permette di accedere, cambiare il nome mostrato nei caricamenti o uscire dall'account. **I tuoi caricamenti** elenca ciò che hai caricato con categoria, numero di download e valutazione. Seleziona un elemento, poi **Recensioni** per leggere le recensioni, **Categoria** per cambiare categoria o **Elimina** per eliminarlo dalla directory. Le copie già installate restano installate. **Notifiche delle recensioni** elenca le notifiche dell'account con cui hai eseguito l'accesso. Consulta [](#scripts-directory-reviews).

Lo sviluppatore di SandFly può firmare gli script nella directory, rimuovere i caricamenti e impedire a certi account di caricare. Gli account esclusi dai caricamenti possono continuare a sincronizzare le impostazioni. Lo sviluppatore deve firmare ogni nuova versione di uno script. Consulta [](#scripts-updates).

Quando lo sviluppatore di SandFly elimina, ripristina, firma o rimuove la firma da un tuo caricamento, ricevi un'email all'indirizzo del tuo account SandFly. **I tuoi caricamenti** mostra il motivo di un'eliminazione.

#### Recensioni nella directory di SandFly {#scripts-directory-reviews}

Puoi assegnare da 1 a 5 stelle e recensire ogni script, tema sonoro ed elemento della directory di SandFly. Gli elenchi mostrano per ogni caricamento la valutazione media e il numero di recensioni. **Recensioni** elenca le recensioni di un caricamento a partire dalla più recente, con valutazione, autore, data, versione recensita e risposta di chi ha caricato l'elemento.

- Con **Scrivi una recensione**, scegli una **Valutazione** e inserisci il **Testo della recensione**, che può anche essere vuoto. Per scrivere recensioni serve un account SandFly. Puoi recensire ogni caricamento una volta per account, tranne quelli che hai caricato tu. Dopo averla scritta, **La tua recensione** compare per prima.
- Seleziona una recensione per aprirla. Selezionala di nuovo per scegliere **Modifica recensione** e **Elimina recensione** (per la tua recensione), **Rispondi** (se hai caricato tu l'elemento) o **Segnala**. In **Risposta**, chi ha caricato l'elemento può modificare o eliminare la propria risposta e le altre persone possono segnalarla.
- Le modifiche vengono conservate. **Versioni della recensione** e **Versioni della risposta** elencano tutte le versioni di una recensione o risposta, con data e valutazione. Le versioni scritte dallo sviluppatore di SandFly riportano **modificata da SandFly**.
- Se elimini la tua recensione o risposta, elimini anche le versioni precedenti. Quando elimini una recensione, viene eliminata anche la sua risposta.

Lo sviluppatore di SandFly può modificare ed eliminare recensioni e risposte e cancellarne le versioni precedenti. Se elimina una recensione o una risposta, l'autore vede **Rimosso da SandFly** con il motivo e non può più modificarla o riscriverla.

**Notifiche delle recensioni**, in **Caricamenti**, elenca:

- le recensioni nuove e modificate dei tuoi caricamenti;
- le risposte nuove e modificate alle tue recensioni;
- le modifiche dello sviluppatore di SandFly alle tue recensioni e risposte, con il motivo.

Seleziona una notifica per aprire la recensione. Quando SandFly è attivo e hai eseguito l'accesso a un account, SandFly controlla ogni ora se ci sono nuove notifiche e mostra ciascuna come notifica Android nel canale **Directory di SandFly**. Se ne arrivano più di 5 alla volta, vengono raggruppate in una sola. Le notifiche precedenti all'accesso all'account su questo telefono compaiono solo nell'elenco. Apri **Notifiche delle recensioni** per contrassegnarle come lette.

#### Controlla uno script prima di installarlo {#scripts-install-dialog}

Prima di installare uno script, la finestra di installazione mostra:

- Da dove arriva lo script, per esempio un file, un link, un'origine degli script, la directory di SandFly oppure **Incluso in SandFly.**
- Se SandFly ha firmato lo script. SandFly firma gli script del proprio repository e quelli della directory controllati dallo sviluppatore. Uno script firmato mostra **Firmato da SandFly.** qualunque sia la sua provenienza. Gli altri mostrano **Non firmato da SandFly.** Se uno script firmato viene modificato dopo la firma, SandFly segnala che la firma non corrisponde. Chi scrive uno script può indicare qualsiasi nome come autore. Solo la firma dimostra che lo script proviene da SandFly.
- **Può:** elenca le autorizzazioni richieste dallo script. Quelle contrassegnate con «Consenti solo per script attendibili» danno accesso a dati sensibili o a tutte le funzioni di SandFly. Consulta [](#scripts-permissions).
- **Aggiunge:** elenca i comandi aggiunti dallo script, con i relativi gesti, tasti, voci del menu SandFly e controlli di lettura.

Se lo script è stato creato per un'altra versione di SandFly, la finestra avverte che alcune parti potrebbero non funzionare e il pulsante diventa **Installa comunque**.

Se importi uno script già installato, lo aggiorni conservandone dati e impostazioni. La finestra indica quale versione viene sostituita, elenca le nuove autorizzazioni e avverte se la nuova versione indica un autore diverso.

### Aggiorna gli script {#scripts-updates}

Quando **Aggiorna gli script automaticamente** è attivo, SandFly controlla una volta al giorno se nelle origini degli script installati ci sono nuove versioni. Per controllare subito, vai in **Script** > **Controlla gli aggiornamenti**.

Quando **Aggiorna gli script automaticamente** è attivo, SandFly installa una versione più recente senza chiedere conferma se ha lo stesso autore, non richiede nuove autorizzazioni, è fatta per questa versione di SandFly e proviene dall'origine dello script. Una versione più recente dal repository di SandFly o dalla directory di SandFly viene installata senza conferma solo se ha la firma di SandFly. In tal caso può avere un autore diverso.

Gli script installati dal repository di SandFly si aggiornano dalla directory di SandFly quando vi compare uno script con lo stesso ID firmato da SandFly. Gli script pubblicati da SandFly sono mantenuti lì da altre persone. **Aggiorna gli script automaticamente** è attivo per impostazione predefinita.

Le altre nuove versioni sono elencate in **Aggiornamenti** nella schermata **Script**. Selezionane una per aprire la finestra di installazione.

### Gestisci uno script installato {#scripts-manage}

Vai in **Script** e seleziona lo script. Nella sua pagina trovi:

- **Attiva** attiva o disattiva lo script.
- **Continua l'esecuzione con lo schermo spento** mantiene in esecuzione lo script anche quando lo schermo è spento, per esempio per un orologio parlante. Compare solo per gli script che offrono questa possibilità ed è disattivata quando installi lo script.
- Il nome, la descrizione, la versione e l'autore dello script e dove viene eseguito.
- **Visualizza codice** mostra il file `main.lua` dello script con il manifest. Consulta [](#scripts-code).
- **Modifica codice** modifica il codice dello script. La voce è assente per gli script creati nel generatore di script. Consulta [](#scripts-code).
- **Modifica nel generatore di script** per gli script creati nel generatore di script oppure **Copia nel generatore di script** per gli altri. Consulta [](#scripts-builder-manage).
- **Modifica con SandFly Pro** compare per gli script creati nel generatore di script, con SandFly Pro. Consulta [](#scripts-builder-pro).
- **Condividi** invia il file dello script a un'altra app tramite il pannello di condivisione di Android. Invia un file `.lua` oppure un file `.zip` per uno script di più file. Per installarlo usa **Importa script**.
- **Compatibilità** compare quando lo script è stato creato per una versione diversa di SandFly.
- **Apri home page** apre la pagina web dello script dopo che confermi l'indirizzo.
- **Impostazioni** contiene le impostazioni dello script, se ne ha. Un'impostazione di tipo comando apre l'elenco dei comandi usato per i gesti, con la ricerca e, all'inizio, le opzioni dello script.
- **Autorizzazioni** contiene un interruttore per ogni autorizzazione richiesta dallo script. Consulta [](#scripts-permissions).
- **Comandi** contiene i comandi dello script e i relativi gesti e tasti. Consulta [](#scripts-commands).
- **Esegui prima** e **Esegui dopo** cambiano l'ordine degli script che modificano lo stesso testo letto da SandFly. Gli script delle app si eseguono per primi.
- **Log** mostra l'output e gli errori dello script dall'avvio di SandFly. Consulta [](#scripts-log).
- **Cancella dati memorizzati** elimina i dati salvati dallo script dopo una conferma.
- **Rimuovi** elimina lo script con il suo codice, i dati e le impostazioni dopo una conferma.

#### Visualizza e modifica il codice di uno script {#scripts-code}

**Visualizza codice**, nella pagina di uno script, mostra il file `main.lua` con il manifest all'inizio. Puoi selezionare il testo e leggerlo per riga, parola o carattere.

**Modifica codice**, nella pagina di uno script creato fuori dal generatore di script, apre lo stesso file in un campo di testo. **Salva** controlla il codice come fa **Importa script** e sostituisce il codice dello script installato. Lo script conserva lo stato di attivazione, le autorizzazioni, i gesti, i tasti, le impostazioni e i dati memorizzati e riparte con il nuovo codice. L'`id` nel manifest deve rimanere lo stesso. Se il codice richiede nuove autorizzazioni, vengono elencate prima nella finestra di installazione. Consulta [](#scripts-install-dialog). Gli altri file di uno script in formato `.zip` rimangono invariati.

**Nuovo script da codice**, nella schermata **Script**, apre un campo di testo vuoto. Inserisci un file `main.lua` completo, con `local manifest = { ... }` prima del codice e seleziona **Salva**. SandFly controlla il codice come fa con un file di script e mostra la finestra di installazione. Un manifest con l'`id` di uno script già installato aggiorna quello script.

Se il codice non può essere installato, **Script non salvato** mostra il motivo e il codice resta aperto per consentirti di modificarlo. Se torni indietro con modifiche non salvate, si apre **Scartare le modifiche?**. Scegli **Scarta** o **Continua a modificare**.

Quando **Aggiorna gli script automaticamente** è attivo, una versione più recente dall'origine dello script sostituisce il codice modificato con **Modifica codice**. Consulta [](#scripts-updates).

Per scrivere script, consulta [](#api-scripting).

#### Autorizzazioni degli script {#scripts-permissions}

Uno script può usare solo le autorizzazioni che dichiara. Nella pagina di uno script, in **Autorizzazioni**, puoi disattivare ogni autorizzazione. Quando ne disattivi una, si interrompono le parti dello script che la richiedono.

Le autorizzazioni sono:

- **Leggere lo schermo**
- **Fare clic, scorrere, digitare e spostare lo stato attivo**
- **Leggere e modificare la sintesi vocale di SandFly**
- **Leggere i campi password**: comprende anche le password copiate che un'app contrassegna come sensibili. Senza questa autorizzazione, le macro di uno script si fermano a un passaggio che usa `{clipboard}` o verifica gli appunti quando SandFly vi trova una password di questo tipo. Per uno script creato con il generatore di script, aggiungi l'autorizzazione in **Codice** > **Autorizzazioni aggiuntive**.
- **Aggiungere gesti, tasti, voci di menu e controlli di lettura ed eseguire i comandi di SandFly**
- **Usare internet**
- **Leggere e modificare gli appunti**
- **Tornare indietro o alla schermata Home, aprire notifiche, elencare e aprire app, impostazioni e link, inviare intent alle app, modificare il volume, la modalità suoneria e le impostazioni del dispositivo come Wi-Fi e torcia, controllare i contenuti multimediali, impostare timer e sveglie e avviare chiamate e messaggi**
- **Leggere e modificare le notifiche lette ad alta voce**
- **Vedere tutta l'attività in ogni app, digitazione inclusa**
- **Mostrare finestre di dialogo sopra qualsiasi app**. Uno script può anche aprire finestre proprie e comparire con il suo nome nelle app recenti.
- **Leggere, modificare ed eliminare file nella memoria condivisa**. La prima volta che usi una parte dello script che richiede questa autorizzazione, una finestra di dialogo indica «Questo script richiede “Accesso a tutti i file” per SandFly.» Seleziona **Apri le impostazioni**, poi attiva **Accesso a tutti i file** per SandFly nelle impostazioni di Android. Anche gli script che eseguono codice Java ricevono questo accesso e sono elencati nella finestra. Le cartelle delle app sono escluse. Richiede Android 11 o successivo.
- **Eseguire codice Java con tutti gli accessi di SandFly, in ogni app**. Nessun'altra autorizzazione limita uno script con questa autorizzazione.

Concedi le autorizzazioni per internet, appunti, password, azioni di sistema, notifiche, tutta l'attività, finestre di dialogo, memoria condivisa e codice Java solo a script di persone di cui ti fidi.

#### Comandi degli script {#scripts-commands}

Uno script può aggiungere comandi che puoi eseguire con un gesto, una scorciatoia da tastiera, il menu SandFly o i controlli di lettura. I comandi degli script installati compaiono anche nel gruppo **Script** in **Comandi**, dove puoi assegnarli come gli altri comandi. Consulta [](#commands). Gli elenchi di comandi, per esempio quello per assegnare un gesto, quelli di **Gesti nelle app**, delle scorciatoie da tastiera, dei menu, delle macro e dei comandi vocali, mostrano gli script in **Script**, ciascuno con i suoi comandi. Altrove, per esempio nel comando associato a un gesto e nei risultati di ricerca, il nome del comando ha il formato «Nome dello script: comando».

Uno script può anche aggiungere controlli di lettura che elencano le azioni dell'elemento con il focus, per esempio i controlli di riproduzione di un messaggio vocale. **Controlli di lettura** li elenca in **Script**, dove puoi aggiungerli, rimuoverli e spostarli. Consulta [](#commands-reading-control-groups).

Per cambiare i gesti e i tasti di un comando di uno script:

1. Vai in **Script**, seleziona lo script e poi il comando in **Comandi**.
2. Scegli una di queste opzioni:
   - Un gesto o un tasto nell'elenco. **Disattiva** ripristina il comando di SandFly associato al gesto o al tasto. **Rimuovi** toglie l'assegnazione dal comando dello script.
   - **Esegui il gesto o premi i tasti** assegna il prossimo gesto che esegui o i tasti che premi con il modificatore SandFly.
   - **Scegli gesto** elenca i gesti.
   - **Digita tasti** ti permette di inserire tasti come `sf+shift+n`, `sf+t`, `s` o `shift+n`.
   - **Ripristina predefiniti** ripristina i gesti e i tasti dello script. Compare dopo che li hai cambiati.

Mentre lo script è in esecuzione, i suoi tasti hanno la priorità su quelli di SandFly e i suoi gesti precedono quelli di SandFly nell'ordine indicato in **Gesti** > **Ordine dei gesti**. Consulta [](#gestures-order). Alcuni script vengono caricati solo per eseguire un comando. I loro comandi compaiono solo in **Comandi**. Se esegui un comando di uno script che non è in esecuzione nella schermata attuale, SandFly dice «Script non in esecuzione su questa schermata».

#### Log ed errori degli script {#scripts-log}

**Log**, nella pagina di uno script, elenca l'output e gli errori dall'avvio di SandFly, con l'ora di ogni voce. **Copia log** copia il log per permetterti, ad esempio, di inviarlo all'autore dello script. **Cancella log** lo svuota.

Se uno script genera ripetutamente errori, viene disattivato. SandFly dice «<name> disattivato dopo errori ripetuti. Consulta il log in Script.»

### Disattiva gli script {#scripts-turn-off}

- Per disattivare un solo script, disattiva **Attiva** nella sua pagina.
- Per disattivare tutti gli script, attiva **Script** > **Disattiva tutti gli script**. Ogni script conserva il proprio stato di attivazione, che torna a valere quando riattivi gli script.

Il comando **Attiva o disattiva tutti gli script**, nel gruppo di comandi **SandFly**, equivale a **Disattiva tutti gli script** e fa dire a SandFly «Script disattivati» o «Script attivati». Usalo se uno script ti impedisce di usare un'app. Consulta [](#commands).

### Crea uno script {#scripts-builder}

Il generatore di script ti permette di creare uno script senza scrivere codice. Per iniziare:

1. Vai in **Script** > **Nuovo script**.
2. Inserisci un nome, poi seleziona **OK**.

Si apre il generatore di script. Ogni modifica viene salvata e si applica subito. Le parti dello script sono suddivise in gruppi:

- **Nome** è il nome dello script.
- **App** elenca le app in cui si esegue lo script. Se l'elenco è vuoto, si esegue in **Tutte le app**. **Aggiungi app** aggiunge un'app. Puoi limitare ogni app con **Solo nell'attività** o **Solo nella finestra**.
- **Regole** modifica gli elementi. Consulta [](#scripts-builder-rules).
- **Controlli di lettura** contiene i controlli di lettura che permettono di spostarti tra elementi di uno stesso tipo. **Aggiungi controllo di lettura** aggiunge un controllo e ti permette di indicare l'elemento su cui si sposta.
- **Comandi** contiene i passaggi che si eseguono tramite un gesto, i tasti, il menu SandFly o un controllo di lettura. Consulta [](#scripts-builder-commands).
- **Attivatori** contiene i passaggi che si eseguono da soli. Consulta [](#scripts-builder-triggers).
- **Modifiche alla voce** cambia ciò che SandFly dice. Consulta [](#scripts-builder-speech).
- **Impostazioni**, **Informazioni** e **Codice**. Consulta [](#scripts-builder-settings).
- **Script** contiene **Esporta script** e **Duplica script**. Consulta [](#scripts-builder-manage).

**Pagina dello script** apre la pagina dello script, con l'interruttore di attivazione, le autorizzazioni e il log. Quando una parte è incompleta, il generatore indica cosa le manca, per esempio «Non usato: imposta l'elemento», e la esclude dallo script finché non è completa.

#### Regole {#scripts-builder-rules}

Una regola individua un elemento e lo modifica. Seleziona **Aggiungi regola** per aggiungerne una.

**Elemento** descrive gli elementi a cui si applica la regola usando gli stessi criteri delle macro. Puoi usare il testo con **Cerca in** e **Espressione regolare**, i tipi di elemento e le opzioni **Testo esatto**, **ID risorsa**, **ID risorsa dell'elemento padre**, **Nome della classe**, **Ruolo**, **Stati**, **Dentro un elemento** e **Contiene un elemento**. Consulta [](#macros). **Usa l'elemento esaminato** compila i criteri con i dati dell'ultimo elemento mostrato con **Esamina elemento selezionato** o **Copia dettagli elemento**. Consulta [](#scripts-inspect).

In **Modifiche** scegli cosa fa la regola all'elemento:

- **Etichetta**, **Leggi invece**, **Suggerimento sull'utilizzo**, **Stato**, **Ruolo** e **Intestazione**.
- In **Nascondi**, scegli **Nascondi l'elemento** o **Nascondi l'elemento e gli elementi al suo interno**.
- **Silenzia modifiche** impedisce a SandFly di leggere le modifiche dell'elemento o anche quelle degli elementi al suo interno.
- **Leggi come un unico elemento** legge l'elemento e quelli al suo interno come un unico elemento.
- In **Ordine di lettura**, scegli **Leggi prima di un elemento** o **Leggi dopo un elemento**.
- Con **Il doppio tocco attiva** puoi indicare un altro elemento da attivare. Puoi anche usare **Solleva il dito per attivare**, **Pressione prolungata dopo (ms)** e **Tocca sullo schermo per attivare**.
- **Modifica la voce** rimuove, sostituisce o riordina ciò che SandFly dice per l'elemento. Consulta [](#scripts-builder-speech).
- **Organizza ciò che viene letto** sceglie quali parti SandFly legge per l'elemento e in quale ordine. **Aggiungi una parte** aggiunge un testo dell'elemento, un testo a sé stante o un elemento al suo interno.

**Azioni** aggiunge voci al menu Azioni dell'elemento. Con **Aggiungi azione** scegli **Cosa fa** tra **Fai clic su un elemento**, **Fai clic prolungato su un elemento**, **Seleziona un elemento**, **Scorri un elemento in avanti**, **Scorri un elemento indietro**, **Leggi testo** e **Leggi il testo di un elemento**. Scegli anche se l'azione compare prima o dopo quelle dell'app. **Pulsanti interni come azioni** rende disponibili come azioni i pulsanti all'interno dell'elemento, con la possibilità di escluderne alcuni tramite **Pulsanti da escludere**.

Per registrare un'azione:

1. In **Azioni**, seleziona **Registra un'azione**. Si apre l'app dello script.
2. Premi o tieni premuto l'elemento individuato dalla regola, poi fai lo stesso per ogni elemento successivo, come le voci di un menu che si apre. Puoi farlo con SandFly o con il tocco. Vengono registrati come passaggi anche i comandi di **Azioni di sistema**, come **Impostazioni rapide**, **Notifiche**, **Indietro** e **Home**, se li esegui con un gesto, con i tasti o con il menu SandFly.
3. Apri la notifica **Registrazione di un'azione**.
4. Seleziona **Salva** o **Registra di nuovo**.

Le pressioni e i comandi precedenti alla pressione sull'elemento della regola non vengono registrati. Se non premi quell'elemento, la registrazione termina con **Nessun passaggio registrato**. Se l'elemento della regola è sullo schermo ma non è premibile, come un'icona della barra di stato, la registrazione inizia dal primo comando o dalla prima pressione. Le pressioni in SandFly, nell'interfaccia di sistema e nell'app della schermata Home non vengono registrate, salvo quando l'elemento della regola si trova in una di esse. La pressione sulla notifica **Registrazione di un'azione** viene sempre esclusa. Le pressioni nell'interfaccia di sistema si registrano dopo un comando che apre il pannello delle notifiche o le Impostazioni rapide. Un'azione può quindi aprire le Impostazioni rapide e premere un riquadro. Vengono registrate le pressioni in altre app, per esempio nel pannello di condivisione. Se un elemento non ha né un ID né un'etichetta, l'azione non può ritrovarlo. La sua pressione viene esclusa e alla fine dei passaggi registrati compare una nota. I comandi che aprono il pannello delle notifiche, le Impostazioni rapide, le app recenti o tutte le app alla fine della registrazione vengono scartati perché servono a terminare la registrazione. Lo stesso vale per **Indietro** se eseguito subito prima della fine. I comandi eseguiti nelle schermate di SandFly, come **Home** per uscire da SandFly, non avviano la registrazione, salvo quelli che aprono il pannello delle notifiche o le Impostazioni rapide. **Riavvia il telefono**, **Spegni il telefono** e le azioni di sistema che aprono una finestra di SandFly non vengono registrati.

Quando esegui un'azione, ogni passaggio attende il suo elemento per un massimo di 2 secondi, o di 3 secondi se il passaggio segue un comando. Se un passaggio deve premere un elemento all'interno di quello della regola e quest'ultimo non c'è più, per esempio perché un passaggio ha aperto un'altra schermata, l'azione cerca in tutto lo schermo. Se un passaggio non trova il suo elemento, l'azione si ferma e riproduce un suono. Il comando Indietro chiude ciò che i passaggi precedenti avevano aperto e il log dello script indica il passaggio.

Quando la regola individua l'elemento che hai esaminato, il gruppo **Elemento esaminato** contiene **Leggi come un unico elemento, con i suoi pulsanti come azioni** e **Scegli cosa viene letto**. Quest'ultima voce elenca le parti che SandFly legge per l'elemento. Se deselezioni alcune parti, vengono omesse per tutti gli elementi di quel tipo. In **Regola per**, scegli se la regola individua **Ogni riga come quella in cui si trova** o **Ogni elemento come l'elemento esaminato**.

**Duplica regola** copia la regola nello stesso script, **Copia regola in uno script** la copia in un altro script creato con il generatore e **Elimina regola** la rimuove.

#### Comandi {#scripts-builder-commands}

**Aggiungi comando** aggiunge un comando con un titolo. Nella schermata di un comando trovi:

- **Steps** contiene i passaggi che il comando esegue. Puoi crearli nello stesso editor usato per quelli delle macro. Consulta [](#macros).
- **Gesti e scorciatoia da tastiera** assegna il comando su questo telefono. Consulta [](#scripts-commands).
- **Predefiniti quando condiviso** stabilisce il gesto, i tasti e le opzioni **Nel menu SandFly** e **Come controllo di lettura** che il comando avrà dove viene installato lo script. **Esegui gesto**, all'inizio dell'elenco di **Gesto**, seleziona il gesto che esegui. Consulta [](#gestures-perform).
- **Rinomina** e **Elimina**.

#### Attivatori {#scripts-builder-triggers}

**Aggiungi attivatore** aggiunge passaggi che si eseguono automaticamente:

- **Quando un elemento viene selezionato**
- **Quando l'app si apre** e **Quando l'app si chiude**
- **Quando una finestra cambia**
- **Quando un annuncio contiene un testo** e **Quando una notifica contiene un testo**
- **Quando il testo cambia**, **Quando lo schermo cambia**, **Quando un elenco scorre**, **Quando il cursore si sposta**, **Quando si fa clic su un elemento**, **Quando si fa clic prolungato su un elemento** e **Quando un campo di modifica riceve il focus di input**, per qualunque elemento o per un elemento specifico
- **A intervalli di minuti** e **Ogni giorno a un'ora**
- **Quando si preme un'impostazione pulsante**
- **Quando si connette un dispositivo audio** e **Quando si disconnette un dispositivo audio**, con **Nome del dispositivo**, dove puoi inserire un testo contenuto nel nome del dispositivo, oppure lasciare il campo vuoto per qualsiasi dispositivo. I passaggi hanno a disposizione i valori `{audio.device}`, `{audio.type}` e `{audio.connected}`, come in [](#macros-audio-devices).

Gli attivatori a tempo e quelli legati ai dispositivi audio funzionano solo mentre lo script è in esecuzione. Per eseguirli con lo schermo spento, attiva **Continua l'esecuzione con lo schermo spento** in **Informazioni**, poi nella pagina dello script.

Un attivatore non viene eseguito mentre è in esecuzione una macro, per esempio un comando il cui primo passaggio ha aperto una finestra o spostato il focus. Un comando o un'impostazione di tipo pulsante interrompe la macro in esecuzione.

#### Modifiche alla voce {#scripts-builder-speech}

**Aggiungi modifica alla voce** modifica ciò che SandFly dice. In **Voce da modificare**, scegli **Voce di un elemento**, **Notifiche**, facoltativamente di una determinata **App**, **Annunci** o **Tutta la voce**, con **Contiene il testo (vuoto: qualsiasi)**.

**Modifiche** applica queste modifiche in ordine: **Rimuovi testo**, **Sostituisci testo**, **Rimuovi parti ripetute**, **Rimuovi parti che contengono un testo**, **Mantieni le prime parti**, **Pronuncia invece**, **Pronuncia prima**, **Pronuncia dopo** e **Non pronunciare nulla**. Le parti sono i segmenti separati da virgole. In **Pronuncia invece**, **Pronuncia prima** e **Pronuncia dopo**, `{text}` corrisponde a ciò che SandFly direbbe. **Anteprima sull'elemento esaminato** mostra il risultato per l'ultimo elemento che hai esaminato.

#### Impostazioni, Informazioni e Codice {#scripts-builder-settings}

- **Impostazioni** > **Aggiungi impostazione** aggiunge alla pagina dello script un'impostazione di tipo **Interruttore**, **Elenco**, **Testo**, **Numero**, **Pulsante** o **Comando**. I passaggi usano il valore di un'impostazione e un pulsante esegue un attivatore. Un'impostazione di tipo comando permette di scegliere un comando di SandFly come per un gesto, con le opzioni dell'impostazione all'inizio dell'elenco. Puoi eseguirlo in **Codice Lua** con `sf.commands.run`.
- **Informazioni** contiene **Descrizione**, **Versione**, **Home page**, **Carica solo per eseguire un comando** e **Continua l'esecuzione con lo schermo spento**.
- **Codice** contiene **Codice Lua** aggiunto alla fine dello script, che SandFly controlla prima di salvarlo, ed **Autorizzazioni aggiuntive** richieste dal codice.

#### Esporta, duplica e copia gli script {#scripts-builder-manage}

- **Esporta script**, nel generatore, salva lo script in un file `.zip`. **Importa script** lo installa e puoi ancora modificarlo nel generatore.
- **Duplica script** crea una copia dello script.
- **Copia nel generatore di script**, nella pagina di uno script creato fuori dal generatore, crea una copia che puoi modificare nel generatore.
- **Modifica nel generatore di script**, nella pagina di uno script creato nel generatore, lo apre nel generatore.

#### Crea uno script con SandFly Pro {#scripts-builder-pro}

Con SandFly Pro, **Crea uno script con SandFly Pro**, nella schermata **Script**, scrive uno script a partire dalla descrizione che gli dai. **Modifica con SandFly Pro**, nella pagina di uno script creato nel generatore e nel generatore stesso, modifica lo script. SandFly Pro legge la schermata attuale e prova lo script. Nella sua notifica, SandFly Pro può chiederti di aprire altre schermate o di provare parti dello script. Una volta fatto, seleziona **Fine** o **Rispondi** nella notifica.

Lo script si apre quindi nel generatore in **Scritto da SandFly Pro**, con un riepilogo e le opzioni **Accetta**, **Chiedi modifiche** e **Scarta**. Finché non lo accetti, lo script viene eseguito senza autorizzazioni per internet, memoria condivisa e codice Java. Creare uno script incide molto di più sul limite di utilizzo mensile di SandFly Pro rispetto ad altre operazioni. Consulta [](#pro-scripts).

### Esamina gli elementi {#scripts-inspect}

Questi comandi mostrano i dettagli che script e macro usano per identificare gli elementi. Si trovano nel gruppo di comandi **Impostazioni sviluppatore**. Per impostazione predefinita non sono assegnati e puoi aggiungerli al menu SandFly. Consulta [](#commands).

- **Esamina elemento selezionato** apre la finestra **Dettagli elemento** per l'elemento con il focus, con **Testi**, **Tipi di elemento**, **Elementi interni**, **Dettagli per script**, **Proprietà** e **App**. Tocca due volte una riga per copiarne il valore. **Copia tutto** copia tutti i dettagli. **Aggiungi una regola per questo elemento** aggiunge una regola per l'elemento a uno script del generatore o a un nuovo script per la sua app, poi apre la regola.
- **Copia dettagli elemento** copia gli stessi dettagli come testo e fa dire a SandFly «Dettagli elemento copiati».
- **Copia albero della schermata** copia come testo tutti gli elementi sullo schermo, uno per riga, e fa dire a SandFly quanti elementi ha copiato.

Se non c'è nessun elemento da esaminare, SandFly dice «Nessun elemento attivo».

### Etichette personalizzate {#scripts-labels}

Un'etichetta personalizzata sostituisce il nome di un elemento, per esempio di un pulsante senza etichetta in un'app. SandFly legge l'etichetta ogni volta che legge l'elemento. Puoi etichettare elementi che nell'app hanno un ID risorsa e controlli senza etichetta privi di ID.

L'etichetta di un controllo senza ID risorsa viene memorizzata in base alla posizione del controllo. Il percorso parte dall'elemento con ID risorsa più vicino sopra di esso, o dal livello più alto della finestra, e indica il tipo e la posizione tra gli elementi dello stesso tipo a ogni passaggio. La finestra **Aggiungi etichetta** mostra questa posizione. SandFly legge questa etichetta solo finché il controllo non ha un testo proprio. Se l'app cambia gli elementi tra il controllo e quell'elemento, l'etichetta non viene più letta. Viene letta per un altro controllo se l'app aggiunge o rimuove elementi dello stesso tipo prima del controllo o mostra un altro controllo nella stessa posizione. Questo metodo non si applica ai controlli delle pagine web.

#### Aggiungi o modifica un'etichetta {#scripts-labels-add}

1. Sposta il focus sull'elemento.
2. Esegui il comando **Aggiungi o modifica etichette**, nel gruppo di comandi **Attivazione**. Consulta [](#commands).
3. Nella finestra **Aggiungi etichetta** o **Modifica etichetta**, inserisci l'etichetta, poi seleziona **OK**.

Per rimuovere un'etichetta, esegui **Aggiungi o modifica etichette** sull'elemento, poi seleziona **Rimuovi etichetta**. Se un elemento non può essere etichettato, SandFly dice «Impossibile etichettare».

Per assegnare etichette dal menu SandFly, attiva **Aggiungi o modifica etichette** in **Menu SandFly**. La voce è disattivata per impostazione predefinita. Il menu SandFly mostra quindi **Etichette** per gli elementi che puoi etichettare. Quando il focus è su un elemento senza etichetta, SandFly annuncia che sono disponibili le etichette.

#### Gestisci le etichette personalizzate {#scripts-labels-manage}

**Etichette personalizzate**, nelle impostazioni di SandFly, elenca le app con etichette personalizzate. Seleziona un'app per elencarne le etichette e vedere quando è stata modificata l'ultima volta ciascuna di esse. Seleziona un'etichetta per modificarla o rimuoverla.

#### Esporta e importa etichette personalizzate {#scripts-labels-export}

**Backup e ripristino** > **Esporta impostazioni** include le etichette personalizzate. Consulta [](#profiles-export). Per condividere solo le etichette, esportale in un file.

- **Esporta etichette personalizzate** salva tutte le etichette personalizzate in un file e apre il pannello di condivisione di Android, dove scegli dove inviarlo o salvarlo. Se non hai etichette, SandFly dice «Niente da esportare. Non hai aggiunto etichette».
- **Importa etichette personalizzate** legge un file di etichette. Nella finestra **Importa etichette personalizzate in SandFly**, se lo stesso elemento ha un'etichetta sia nelle impostazioni sia nel file, scegli **Sostituisci** per sostituire le tue etichette con quelle del file o **Salta** per mantenere le tue.
- **Ripristina etichette importate** elimina le etichette importate e ripristina quelle sostituite dall'importazione. Compare dopo un'importazione.
