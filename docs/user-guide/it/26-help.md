## Guida e feedback {#help}

Nelle impostazioni di SandFly, **Guida e feedback** contiene queste voci.

- **Guida utente** apre questa guida. La voce non compare sugli smartwatch. Consulta [](#getting-started-user-guide).
- **Tutorial di SandFly** apre il tutorial interattivo. Consulta [](#help-tutorial).
- **Esercitati con i gesti** apre la lezione del tutorial dedicata ai gesti. Consulta [](#help-tutorial).
- **Pratica con la tastiera** avvia l'esercizio. SandFly annuncia ogni tasto premuto e il suo comando senza eseguirlo. La voce è disponibile mentre SandFly è attivo e non compare sugli smartwatch. Consulta [](#keyboards-practice).
- **Allenatore di gesti** propone esercizi che confrontano i gesti con i limiti usati da SandFly. La voce non compare su smartwatch e televisori. Consulta [](#gestures-trainer).
- **Invia feedback** permette di inviare segnalazioni e suggerimenti allo sviluppatore di SandFly e di leggerne le risposte. Consulta [](#help-feedback).
- **Condividi log** prepara il log di SandFly come file di testo da inviare tramite un'altra app. La voce non compare sugli smartwatch. Consulta [](#help-share-log).
- **Cronologia delle versioni** apre le note di rilascio di tutte le versioni di SandFly. Consulta [](#help-version-history).
- **Norme sulla privacy** apre le norme sulla privacy di SandFly. Consulta [](#help-version-history).

Le opzioni per lo sviluppo e la diagnosi dei problemi si trovano in **Impostazioni sviluppatore**. Consulta [](#help-developer).

### Tutorial ed esercizio sui gesti {#help-tutorial}

**Guida e feedback** > **Tutorial di SandFly** apre il tutorial di SandFly alla lezione che stavi seguendo. Su un dispositivo con touchscreen e tastiera fisica, propone prima **Tutorial sul tocco** e **Tutorial sulla tastiera**. Per l'elenco delle lezioni e il funzionamento del tutorial, consulta [](#getting-started-tutorial).

**Guida e feedback** > **Esercitati con i gesti** apre **Esercizio sui gesti**. Quando esegui un gesto, SandFly ne annuncia il nome e il comando assegnato senza eseguirlo. Per uscire, spostati su **Termina esercizio** e attivalo.

I comandi **Apri tutorial** ed **Esercitati con i gesti** aprono le stesse lezioni. **Esercitati con i gesti** non compare su smartwatch e televisori, che hanno tutorial propri. Sui televisori privi di tutorial, **Tutorial di SandFly** si chiama **Guida**. Consulta [](#devices).

### Inviare feedback {#help-feedback}

**Invia feedback** invia una segnalazione o un suggerimento allo sviluppatore di SandFly senza bisogno di un account. Lo sviluppatore può rispondere e le risposte arrivano in SandFly. Per aprirlo, vai in **Guida e feedback** > **Invia feedback** oppure scegli **Invia feedback** nel menu di SandFly.

La schermata **Invia feedback** contiene queste voci.

- **Nuovo feedback** avvia una nuova segnalazione.
- **Posta in arrivo** mostra il feedback che hai inviato, con lo stato di ogni segnalazione e le risposte.
- **Bozze** contiene le segnalazioni che hai iniziato a compilare e che non hai ancora inviato.

#### Inviare una segnalazione {#help-feedback-send}

1. Vai in **Guida e feedback** > **Invia feedback**.
2. Scegli **Nuovo feedback**.
3. Compila il modulo.
   - In **Tipo di feedback**, scegli **Comportamento errato**, **Arresto anomalo**, **Lento o non risponde** oppure **Suggerimento**. La scelta predefinita è **Comportamento errato**.
   - In **Ambito**, scegli la parte di SandFly interessata, per esempio **Voce**, **Gesti**, **Display braille** o **Aggiornamenti**.
   - In **Titolo**, inserisci un breve riepilogo. È obbligatorio.
   - In **App dove succede**, inserisci il nome dell'app se il problema si verifica in una singola app.
   - In **Descrizione**, spiega che cosa succede e che cosa ti aspettavi. È obbligatoria.
   - In **Passaggi per riprodurre**, indica che cosa fare per far comparire il problema. Il campo non compare per i suggerimenti.
   - **E-mail per risposte** è facoltativo. Le risposte arrivano in SandFly anche se lasci il campo vuoto.
   - **Includi informazioni sul dispositivo** è attivo per impostazione predefinita. Consulta [](#help-feedback-contents).
   - **Includi registro SandFly** è disattivato per impostazione predefinita. Consulta [](#help-feedback-contents).
4. Scegli **Invia**.

SandFly dice «Feedback inviato.» e la segnalazione passa in **Posta in arrivo**. Se l'invio non riesce, SandFly ne spiega il motivo, per esempio «Feedback non inviato. Controlla la connessione Internet.», e la segnalazione rimane tra le bozze.

Il testo che scrivi viene conservato come bozza finché non lo invii. **Elimina bozza** la elimina. L'indirizzo e-mail e lo stato delle due opzioni che iniziano con **Includi** vengono conservati per la segnalazione successiva.

#### Che cosa include una segnalazione {#help-feedback-contents}

Una segnalazione include sempre i campi che hai compilato, la versione e il numero di build di SandFly.

**Includi informazioni sul dispositivo** aggiunge la versione di Android, il produttore e il modello del dispositivo. L'interruttore mostra le informazioni che aggiunge.

**Includi registro SandFly** aggiunge il log recente di SandFly, che aiuta lo sviluppatore a individuare la causa del problema. Il log può contenere testo presente sullo schermo. Contiene queste informazioni.

- Il log recente di SandFly, acquisito quando apri **Invia feedback** per conservare i dati sul problema appena riscontrato. In schermo diviso, il log viene letto quando scegli **Invia**, così puoi prima riprodurre il problema nell'altra app.
- Gli ultimi gesti riconosciuti da SandFly e gli ultimi tentativi nell'allenatore di gesti, con il punto in cui ogni dito ha toccato e lasciato lo schermo, il tempo di contatto e la superficie di contatto massima.
- L'ultimo arresto anomalo, l'ultima disattivazione di SandFly e i momenti in cui SandFly ha smesso di rispondere per un breve periodo.
- I servizi di accessibilità attivi e le ultime pressioni dei tasti del volume e del tasto Invio.
- Gli ultimi annunci, notifiche, messaggi temporanei (toast) e nomi di finestre inviati dalle app, con l'app di provenienza e la parte iniziale del testo di ciascuno.
- Le finestre visibili ogni volta che hai aperto **Invia feedback** dal menu di SandFly o con il relativo comando, con il numero di elementi nelle finestre delle app. Il contenuto testuale degli elementi è escluso.
- Dove si è spostato il focus dopo Indietro, il tempo necessario per controllare le condizioni **Mostra in Azioni solo quando** delle macro, quali app riproducono o registrano audio e le digitazioni effettuate dalla finestra dei caratteri alternativi di Gboard.
- Il consumo di batteria di SandFly e come sono terminati i suoi ultimi processi.
- Ogni attivazione e pressione prolungata dell'elemento con il focus, gli spostamenti nel testo con i controlli di lettura, le modifiche nei campi di testo e il relativo feedback vocale, la digitazione, i tasti premuti nelle finestre delle scorciatoie da tastiera, i tocchi sui menu ai bordi, i tocchi terminati in ritardo e il comportamento dei campi di ricerca delle impostazioni.
- Quello che SandFly ha pronunciato a schermo spento, le notifiche delle chiamate in arrivo e gli annunci di chi chiama, e ogni verifica, download e installazione di aggiornamenti.
- I log degli altri processi di SandFly, per esempio dell'AI sul dispositivo.

Per segnalare un problema appena si verifica, apri **Invia feedback** prima di fare altro, così il log contiene ancora le informazioni sul problema.

#### Risposte e stato delle segnalazioni {#help-feedback-inbox}

**Posta in arrivo** elenca le segnalazioni che hai inviato con lo stato di ognuna e il numero di risposte che non hai ancora letto. Gli stati possibili sono i seguenti.

- **Aperto**.
- **Chiuso, completato**.
- **Chiuso, non pianificato**.
- **Chiuso, duplicato**.
- **Rimosso** indica che la segnalazione non è più sul server delle segnalazioni.

Scegli una segnalazione per aprirla. La schermata mostra **Stato**, **Il tuo feedback** e **Messaggi**. Per ogni risposta, tua o dello sviluppatore, trovi chi l'ha inviata e quando. Per rispondere, procedi così.

1. Scegli **La tua risposta** e digita il testo.
2. Scegli **Invia risposta**.

Quando SandFly è attivo, controlla la presenza di risposte e cambi di stato ogni ora e ogni volta che apri **Invia feedback**. Una risposta o un cambio di stato fa comparire una notifica con un suono. La notifica apre la segnalazione. SandFly continua a verificare le segnalazioni chiuse per 30 giorni. Le notifiche delle risposte rientrano nella categoria **Risposte al feedback** di SandFly.

**Rimuovi dalla posta in arrivo** toglie la segnalazione dal dispositivo e interrompe i controlli. Lo sviluppatore conserva la segnalazione.

#### Segnalare una risposta AI {#help-feedback-ai-response}

Il comando **Segnala la risposta AI** apre una nuova segnalazione con l'ultimo testo restituito da un modello AI, per esempio una descrizione di un'immagine o di una schermata, un risultato del riconoscimento dal vivo o il risultato di un'attività dell'agente. Usalo per segnalare una risposta errata o offensiva. SandFly conserva solo l'ultima risposta fino al suo arresto. Se non c'è ancora una risposta AI, SandFly lo annuncia. Assegna il comando a un gesto o a un tasto in **Comandi**. Consulta [](#commands) e [](#descriptions).

### Condividere il log {#help-share-log}

**Guida e feedback** > **Condividi log** salva in un file di testo lo stesso log che **Includi registro SandFly** aggiunge a una segnalazione e apre la schermata di condivisione di Android con quel file. Usalo per inviare il log a un'altra persona, per esempio all'autore di uno script, tramite un'app di messaggistica o di posta elettronica. All'inizio del file sono indicati la versione e il numero di build di SandFly, la versione di Android e il dispositivo.

SandFly legge il log quando scegli **Condividi log** e durante la lettura dice «Preparazione del log». La prima volta, una finestra ti avverte che il log può contenere testo presente sullo schermo e testo digitato. Scegli **Condividi** per continuare. SandFly conserva solo il file di log più recente.

### Cronologia delle versioni e norme sulla privacy {#help-version-history}

**Cronologia delle versioni** apre nel browser la [pagina delle versioni di SandFly](https://github.com/aaron-gh/SandFly/releases). Contiene le note di rilascio di ogni versione. **Norme sulla privacy** apre le [norme sulla privacy di SandFly](https://sandfly.dev/privacy). Sugli smartwatch senza browser, SandFly mostra l'indirizzo della pagina.

### Impostazioni sviluppatore {#help-developer}

**Impostazioni sviluppatore** contiene opzioni per la diagnosi dei problemi e per lo sviluppo. Alcune scrivono il contenuto dello schermo nel log di sistema, che può essere letto da altre app con accesso al log. Lasciale disattivate quando non ti servono.

- **Codice versione** mostra la versione e il codice versione di SandFly. Su Android 11 e versioni precedenti, la versione compare sotto il titolo della schermata.
- **Modalità di diagnostica** è disattivata per impostazione predefinita. SandFly chiede conferma prima di attivarla. Un tocco con quattro dita scrive il contenuto dello schermo nel log di sistema. Mentre la modalità è attiva, **Visualizza sintesi vocale**, **Ripeti voce riconosciuta**, **Attiva debug struttura ad albero dei nodi** e **Attiva overlay dei log di debug** si comportano come se fossero attivi. Mentre la modalità è attiva, queste quattro opzioni e **Livello di output del log** sono bloccati.
- **Visualizza sintesi vocale** è disattivato per impostazione predefinita. Mostra sullo schermo il testo pronunciato da SandFly.
- **Gestisci i gesti in SandFly** è attivo per impostazione predefinita. SandFly riconosce direttamente i gesti, senza delegarli ad Android. Molte funzioni dei gesti di SandFly richiedono questa opzione. Dopo averla cambiata, disattiva e riattiva SandFly. Richiede Android 13 o successivo. La voce non compare sui televisori.
- **Ignora limiti di memoria dell'AI sul dispositivo** è disattivato per impostazione predefinita. Elenca tutti i modelli AI sul dispositivo, compresi quelli che richiedono più memoria di quella disponibile, e carica il modello senza controllare la memoria libera. Consulta [](#descriptions).
- **Ripeti voce riconosciuta** è disattivato per impostazione predefinita. SandFly pronuncia il testo riconosciuto da un comando vocale. Consulta [](#voice-commands).
- **Attiva le statistiche sulle prestazioni** è disattivato per impostazione predefinita. SandFly raccoglie statistiche sui tempi, che il comando **Stampa le statistiche sulle prestazioni** scrive nel log di sistema. La raccolta usa più memoria ed energia. SandFly mostra una finestra di conferma.
- **Esplora al tocco** è attivo per impostazione predefinita. Se lo disattivi, SandFly smette di leggere gli elementi che tocchi e di gestire i gesti. SandFly mostra una finestra di conferma. La voce non compare sui televisori.
- **Attiva debug struttura ad albero dei nodi** è disattivato per impostazione predefinita. Il comando **Stampa struttura ad albero dei nodi** scrive l'albero degli elementi sullo schermo nel log di sistema. Quando attivi l'opzione, una finestra propone di assegnare **Stampa struttura ad albero dei nodi** al triplo tocco con quattro dita. Su un televisore, il tasto di ricerca del telecomando scrive l'albero nel log.
- **Attiva overlay dei log di debug** è disattivato per impostazione predefinita. Mostra sullo schermo il log di SandFly.
- **Livello di output del log** decide quanto SandFly scrive nel log di sistema, da **NONE** a **VERBOSE**. Il valore predefinito è **ERROR**. Il livello dettagliato richiede conferma perché può includere informazioni personali nel log.
- **Filtra logging eventi di accessibilità** sceglie i tipi di eventi di accessibilità che SandFly scrive nel log di sistema.
- **Compila con il profilo ART** compila SandFly con il suo profilo ART (Android Runtime) e annuncia «Compilato con il profilo ART» oppure «Impossibile compilare con il profilo ART». SandFly esegue questa operazione anche una volta per ogni nuova build. La voce compare solo con Shizuku o root. Consulta [](#updates-shizuku).

Per ispezionare un singolo elemento e copiarne i dettagli o copiare l'albero della schermata, usa i comandi descritti in [](#scripts).
