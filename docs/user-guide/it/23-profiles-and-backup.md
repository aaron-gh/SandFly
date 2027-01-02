## Profili delle impostazioni e backup {#profiles}

Un profilo delle impostazioni è un insieme di impostazioni a cui dai un nome. Quando il profilo è in uso, SandFly applica quelle impostazioni al posto delle tue, ovunque oppure solo in alcune app e situazioni. **Backup e ripristino** salva tutte le impostazioni di SandFly in un file e le ripristina da un file. I file di elementi contengono singoli tipi di elementi, come macro o profili dei gesti, che puoi condividere o trasferire su un altro telefono.

Per i profili dei gesti, che cambiano solo i gesti, consulta [](#gestures). Per i profili vocali, consulta [](#speech).

### Profili delle impostazioni {#profiles-settings-profiles}

Un profilo contiene solo le impostazioni che hai modificato al suo interno. Tutte le altre impostazioni mantengono il valore che hanno senza profili. Nelle impostazioni di SandFly, **Profili delle impostazioni** elenca i profili e contrassegna quelli attivi con **In uso**.

Puoi usare un profilo in due modi.

- **Usa ora** applica il profilo ovunque finché non ne interrompi l'uso. Puoi usare un solo profilo alla volta in questo modo. Consulta [](#profiles-use).
- **Usa automaticamente** e **App** applicano il profilo nei contenuti web, durante la lettura continua, mentre modifichi il testo, in modalità di selezione, mentre sono visualizzati i comandi braille, nelle app che scegli o mentre è visibile una tastiera che hai scelto. Consulta [](#profiles-automatic).

Un profilo può contenere le impostazioni principali di SandFly, della tastiera braille e del display braille, tra cui gesti, scorciatoie da tastiera, profili dei gesti e profilo dei gesti in uso. Il profilo esclude le chiavi API, la licenza di SandFly Pro, l'ora dell'ultima verifica degli aggiornamenti, gli script installati e le loro impostazioni, le bozze dei temi sonori e lo stato del telefono, per esempio quali tutorial e finestre sono già stati mostrati.

### Modalità BlackBerry {#profiles-blackberry-mode}

**Modalità BlackBerry**, in fondo a **Profili delle impostazioni**, fa funzionare SandFly in modo simile allo screen reader di BlackBerry 10. Se non hai mai usato BlackBerry 10, potresti non conoscere questi gesti, tasti e suoni. Quando attivi l'opzione, si apre la finestra **Attivare la modalità BlackBerry?**. Seleziona **Attiva** per confermare. La prima volta, SandFly crea il profilo delle impostazioni **Modalità BlackBerry** e lo applica subito. Il profilo imposta quanto segue.

- SandFly seleziona **Gesti BlackBerry** in **Gesti** > **Schema dei gesti** e attiva **Gestisci in SandFly gli scorrimenti con 2 dita**. Consulta [](#gestures-layout).
- Sui telefoni con tastiera, SandFly imposta la **Mappa dei tasti BlackBerry**. Consulta [](#keyboards-phones).
- SandFly installa il tema sonoro **BlackBerry**, che usa suoni propri di SandFly, diversi da quelli di BlackBerry 10. Il focus si sposta in silenzio. Vengono riprodotti suoni per i cambi di schermata, i clic, lo scorrimento, la fine di un elenco, gli errori e la comparsa o scomparsa della tastiera. **Suoni e vibrazioni dei controlli** è disattivato. Consulta [](#sound).
- Disattiva i suggerimenti per l'uso e gli annunci della posizione negli elenchi e nelle griglie, delle azioni disponibili e della comparsa o scomparsa della tastiera. Rimangono attivi gli annunci del tipo di controllo e le variazioni di tono.

Tutte le altre impostazioni mantengono il loro valore. Per cambiare le impostazioni applicate dalla modalità BlackBerry, modifica il profilo **Modalità BlackBerry**. Consulta [](#profiles-change-settings). Quando disattivi la modalità BlackBerry, SandFly smette di usare il profilo. Se la riattivi, SandFly applica il profilo con le tue modifiche. Per ripartire dai valori predefiniti, elimina il profilo. In **Comandi** > **SandFly**, **Attiva o disattiva la modalità BlackBerry** fa la stessa cosa da un gesto o da un tasto e apre a sua volta la finestra di conferma prima di attivare la modalità.

La modalità BlackBerry si applica ovunque, come un profilo selezionato con **Usa ora**, e sostituisce un altro profilo usato in quel modo.

### Aggiungere un profilo delle impostazioni {#profiles-add}

1. Vai in **Profili delle impostazioni** > **Nuovo profilo delle impostazioni**.
2. Inserisci un nome o lascia il campo vuoto per usare quello suggerito, per esempio «Profilo 2».
3. Seleziona **OK**.

Il nuovo profilo è ancora vuoto. Per aggiungervi delle impostazioni, consulta [](#profiles-change-settings).

### Cambiare le impostazioni di un profilo {#profiles-change-settings}

1. Vai in **Profili delle impostazioni** e seleziona il profilo.
2. Seleziona **Cambia impostazioni**.

SandFly dice «Le modifiche vanno in <name>» e apre le proprie impostazioni con il profilo applicato. Ogni impostazione che cambi viene salvata nel profilo. Quando torni alla schermata del profilo o a **Profili delle impostazioni**, oppure apri un'altra app, SandFly dice «Modifiche salvate in <name>».

Se cambi un'impostazione che è già controllata da un profilo in uso, per esempio la velocità del parlato tramite i controlli di lettura, la modifica viene salvata in quel profilo. Le altre modifiche si applicano alle impostazioni senza profilo.

Per vedere le impostazioni di un profilo, apri la schermata del profilo. **Impostazioni in questo profilo** mostra il titolo e la posizione di ogni voce nelle impostazioni di SandFly. Per togliere un'impostazione dal profilo, selezionala e scegli **Rimuovi**. L'impostazione riprende il valore che avrebbe senza il profilo.

### Usare subito un profilo {#profiles-use}

1. Vai in **Profili delle impostazioni** e seleziona il profilo.
2. Seleziona **Usa ora**.

Il profilo si applica ovunque, anche nelle impostazioni di SandFly. Per interromperne l'uso, seleziona **Smetti di usare** nella stessa schermata.

Questi comandi del gruppo **SandFly** scelgono il profilo da usare ovunque. Per impostazione predefinita non sono assegnati. Consulta [](#commands).

- **Scegli profilo delle impostazioni** apre un menu con **Nessun profilo delle impostazioni** e l'elenco dei profili.
- **Profilo delle impostazioni successivo** e **Profilo delle impostazioni precedente** passano da un profilo all'altro, includendo **Nessun profilo delle impostazioni**.

SandFly annuncia il profilo, per esempio «Profilo Lettura», oppure dice «Nessun profilo delle impostazioni».

### Usare automaticamente un profilo {#profiles-automatic}

Nella schermata del profilo trovi queste opzioni.

- **Usa automaticamente** > **Contenuti web** applica il profilo quando il focus è nei contenuti web.
- **Usa automaticamente** > **Lettura continua** applica il profilo durante la lettura continua, per esempio con **Leggi dall'alto**.
- **Usa automaticamente** > **Modifica del testo** applica il profilo quando il focus è in un campo di modifica o sulla tastiera usata per scriverci.
- **Usa automaticamente** > **Modalità di selezione del testo** applica il profilo quando è attiva la modalità di selezione. Consulta [](#typing-select-text).
- **Usa automaticamente** > **Comandi braille** applica il profilo mentre i comandi braille sono visualizzati sullo schermo, compresi la ricerca di app e **Trova testo** avviati da lì. Smette quando i comandi braille si chiudono, anche quando si chiudono per la tastiera braille. Richiede Android 11 o successivo. Consulta [](#braille-commands).
- **App** > **Aggiungi app** applica il profilo mentre è visibile l'app che scegli. Per togliere un'app, selezionala e scegli **Rimuovi**.
- **Tastiere** > **Aggiungi tastiera** applica il profilo mentre è visibile la tastiera che scegli. L'elenco contiene le tastiere abilitate nelle impostazioni di Android. Per togliere una tastiera, selezionala e scegli **Rimuovi**.

I profili automatici non si applicano nelle impostazioni di SandFly, dove puoi quindi vedere i valori che hai scelto senza questi profili. Non si applicano neppure mentre SandFly è disattivato.

#### Quando più profili modificano la stessa impostazione {#profiles-order}

Puoi usare più profili contemporaneamente. Quando agiscono sulla stessa impostazione, ha la precedenza il profilo selezionato con **Usa ora**, seguito da quello più in alto nell'elenco **Profili delle impostazioni**. Per cambiare l'ordine, usa **Sposta su** e **Sposta giù** nella schermata di un profilo.

### Rinominare, spostare o eliminare un profilo {#profiles-manage}

La schermata di un profilo contiene anche queste azioni.

- **Rinomina** cambia il nome del profilo.
- **Sposta su** e **Sposta giù** spostano il profilo nell'elenco.
- **Esporta in file** salva il profilo in un file di elementi. Consulta [](#profiles-item-files).
- **Elimina** elimina il profilo dopo la tua conferma.

### Eseguire il backup e il ripristino delle impostazioni {#profiles-backup}

**Backup e ripristino** salva tutte le impostazioni e i contenuti personali di SandFly in un file e li sostituisce con quelli di un file, per esempio per configurare allo stesso modo un altro telefono. **Esporta impostazioni**, **Importa impostazioni** e **Riferimento del formato del file di esportazione** non sono disponibili sugli smartwatch.

Nelle versioni con SandFly Pro, in **Backup e ripristino** puoi anche sincronizzare le impostazioni (la funzione **Sincronizzazione impostazioni**), per mantenerle uguali su più dispositivi. Consulta [](#pro-sync).

#### Esportare le impostazioni {#profiles-export}

1. Vai in **Backup e ripristino** > **Esporta impostazioni**.
2. Scegli dove salvare il file. Il nome suggerito è `sandfly-settings.zip`.

SandFly dice «Impostazioni esportate. Le chiavi API non sono incluse».

Il file .zip contiene tutte le impostazioni di SandFly, oltre a questi elementi.

- Le etichette personalizzate.
- I profili delle impostazioni. Le impostazioni vengono salvate con i valori che hanno senza profili. I profili vengono salvati a parte.
- Gli script installati.
- I temi sonori e i suoni che hai modificato nel tema Backtalk.
- L'immagine dello sfondo.

Il file esclude questi elementi.

- Le chiavi API, così puoi condividere o sincronizzare il file.
- La licenza di SandFly Pro. Su un altro telefono, attiva SandFly Pro per quel dispositivo. Consulta [](#pro).
- L'ora dell'ultima verifica degli aggiornamenti.
- I modelli AI e di riconoscimento vocale scaricati, i log e le segnalazioni di problemi.
- Le bozze dei temi sonori.
- L'accesso all'account SandFly.
- I segnaposto. Consulta [](#reading-place-markers-manage).
- La chiave del canale NVDA Remote e i certificati relay considerati attendibili su questo telefono. Consulta [](#nvda-remote-settings).

#### Importare le impostazioni {#profiles-import}

1. Vai in **Backup e ripristino** > **Importa impostazioni**.
2. Scegli il file delle impostazioni.

Le impostazioni del file sostituiscono le tue e SandFly dice «Impostazioni importate». Le impostazioni assenti dal file e le chiavi API del telefono mantengono il valore corrente. I profili delle impostazioni in uso vengono riapplicati alle impostazioni importate.

Le etichette personalizzate, i profili delle impostazioni, gli script e i temi sonori del file vengono aggiunti. Ogni voce sostituisce quella corrispondente sul telefono per elemento, nome o ID. Le altre voci rimangono disponibili. L'immagine dello sfondo del file sostituisce quella sul telefono.

**Importa impostazioni** legge anche i file di impostazioni con estensione .json esportati da una versione precedente di SandFly e i file di impostazioni esportati da Backtalk. Le impostazioni del file Backtalk sostituiscono quelle di SandFly. Le impostazioni specifiche di SandFly mantengono il valore corrente.

Se SandFly dice «Questo file non è un file di impostazioni SandFly o Backtalk oppure non può essere letto», il file potrebbe essere di altro tipo o essere danneggiato. Potrebbe anche trattarsi di un file .json più grande di 5 MB o di un file .zip che, una volta decompresso, supera i 300 MB. In questi casi non viene modificato nulla.

### File di elementi {#profiles-item-files}

Un file di elementi contiene elementi di SandFly di uno o più tipi ed esclude il resto delle impostazioni. Puoi esportare gli elementi, condividerli, modificarli, scriverli a mano o con una chat AI e importarli su qualsiasi telefono con SandFly. Per un file di elementi usa **Importa da file**. **Importa impostazioni** è riservato ai file di impostazioni e **Importa da file** non li legge.

Ognuna di queste schermate contiene **Esporta in file** e **Importa da file**.

| Elementi | Schermata |
| --- | --- |
| Macro | **Macro** |
| Gesti | **Gesti** (esporta lo schema dei gesti in uso come profilo dei gesti) |
| Profili dei gesti | **Gesti** > **Profili dei gesti** |
| Gesti nelle app | **Gesti** > **Gesti nelle app** |
| Scorciatoie da tastiera nelle app | **Scorciatoie da tastiera** > **Scorciatoie da tastiera nelle app** |
| Mappe dei tasti | **Scorciatoie da tastiera** (esporta la mappa dei tasti in uso) |
| Profili delle impostazioni | **Profili delle impostazioni** |
| Dizionario vocale | **Voce** > **Dizionario vocale** |
| Dizionario dei simboli | **Voce** > **Dizionario dei simboli** |
| Dizionario braille | **Braille** > **Dizionario braille** |
| Caratteri braille personalizzati | **Braille** > **Tastiera braille** > **Caratteri braille personalizzati** |
| Comandi vocali personalizzati | **Comandi vocali** |

I file di elementi non sono disponibili sugli smartwatch.

#### Esportare elementi in un file {#profiles-item-export}

1. Vai alla schermata degli elementi.
2. Seleziona **Esporta in file**.
3. Scegli dove salvare il file.

In una schermata con un elenco, **Esporta in file** salva tutti gli elementi dell'elenco. Nella schermata di un singolo elemento, per esempio un profilo delle impostazioni, salva solo quell'elemento. SandFly dice «Esportato» oppure «Impossibile esportare».

#### Importare elementi da un file {#profiles-item-import}

1. Vai a una delle schermate nella tabella in [](#profiles-item-files).
2. Seleziona **Importa da file**.
3. Scegli il file di elementi.

SandFly importa tutti gli elementi del file, qualunque sia la schermata da cui li importi. Se importi dalla schermata **Gesti**, i gesti del primo profilo del file vengono applicati allo schema in uso. Il profilo stesso non viene aggiunto all'elenco. Consulta [](#gestures-files). SandFly dice che cosa ha importato, per esempio «Importato: 2 macro, 1 profilo dei gesti». Un elemento importato sostituisce quello dello stesso tipo con lo stesso nome, senza distinzione tra maiuscole e minuscole. Gli altri elementi rimangono disponibili. Le voci dei dizionari sostituiscono quelle con lo stesso testo da cercare nella stessa app e nello stesso motore di sintesi vocale. Se una di queste voci ha una sostituzione diversa, SandFly chiede prima: **Sostituisci** importa al loro posto le voci del file, **Mantieni esistenti** conserva le voci di questo telefono e importa solo le altre voci. I caratteri braille personalizzati sostituiscono quelli con lo stesso testo nella stessa tabella braille. I comandi vocali personalizzati sostituiscono quelli con la stessa frase. Le mappe dei tasti importate sono sempre mappe personalizzate.

Dopo l'importazione, SandFly elenca gli elementi esclusi, per esempio comandi, gesti, tasti e impostazioni sconosciuti ed espressioni regolari rifiutate. Se scegli un file di impostazioni, SandFly dice «Questo è un file di impostazioni. Importalo con Backup e ripristino > Importa impostazioni». I file di elementi sono testo UTF-8; SandFly non importa un file con un'altra codifica e dice «Questo file non è testo UTF-8 e non è stato importato». I messaggi su un file non importato o sugli elementi esclusi compaiono in una finestra di dialogo.

#### Condividere elementi nella directory di SandFly {#profiles-item-directory}

Puoi caricare macro, profili dei gesti, mappe dei tasti e gesti e scorciatoie da tastiera di una singola app nella directory di SandFly, dove chi usa SandFly può trovarli e installarli. Per caricare un elemento serve un account SandFly. Consulta [](#sandfly-account).

Per caricare un elemento, procedi così.

1. Apri la schermata corrispondente. Può essere quella di una macro, di un profilo dei gesti o di un'app in **Gesti nelle app** o **Scorciatoie da tastiera nelle app**. Per la mappa dei tasti in uso, apri **Scorciatoie da tastiera**.
2. Seleziona **Carica nella directory di SandFly**.
3. Digita una **Descrizione** o lascia il campo vuoto e seleziona **OK**.
4. Leggi il messaggio sul diritto di distribuzione e seleziona **Accetta e carica**.

Il caricamento include le macro eseguite dall'elemento e quelle a loro volta eseguite da tali macro. I caricamenti di ogni account si distinguono per tipo e nome. Nel caso di un'app, si usa il nome del pacchetto. Se carichi di nuovo lo stesso nome o la stessa app, crei la versione successiva del tuo caricamento. Le versioni sono numerate da 1 in poi. La directory rifiuta i caricamenti identici all'ultima versione. Altre persone possono caricare elementi con gli stessi nomi. Ogni caricamento resta distinto.

Per installare un elemento, seleziona **Directory di SandFly** nella schermata **Macro**, **Profili dei gesti**, **Gesti nelle app** o **Scorciatoie da tastiera nelle app**, oppure in **Mappa dei tasti** nella schermata **Scorciatoie da tastiera**. Nella schermata di un'app, **Directory di SandFly** elenca i caricamenti per quell'app. Seleziona un elemento, poi **Installa**, **Recensioni** o **Segnala**. L'installazione importa l'elemento e le sue macro come **Importa da file**. Se deve sostituire elementi omonimi sul telefono, SandFly li elenca e ti chiede conferma. Scegli **Sostituisci** per installare.

La versione degli elementi che installi dalla directory o che carichi compare nell'elenco. Quando viene caricata una versione più recente, l'elemento compare in **Aggiornamenti** in cima all'elenco. Per aggiornarlo, selezionalo e scegli **Installa**. Gli elementi installati non si aggiornano automaticamente.

**Cerca**, **Categoria**, **Ordina per**, **Mostra altro**, **Account SandFly**, **I tuoi caricamenti** e **Notifiche delle recensioni** funzionano come per gli script. Consulta [](#scripts-directory). Per le recensioni, consulta [](#scripts-directory-reviews).

#### Scrivere un file di elementi {#profiles-item-reference}

**Backup e ripristino** > **Riferimento del formato del file di esportazione** salva il documento `sandfly-file-format.md`. Il documento descrive i file di elementi e riporta i gesti, i comandi e le impostazioni del telefono, con il valore attuale di ciascuna impostazione. Per far scrivere degli elementi a una chat AI, forniscile questo file assieme a una descrizione degli elementi, salva la risposta in un file e importalo con **Importa da file**.

Il formato è descritto in [](#api-item-files).
