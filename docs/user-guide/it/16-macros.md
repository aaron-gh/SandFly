## Macro {#macros}

Una macro è una sequenza con un nome. SandFly ne esegue un passaggio alla volta: comandi, tocchi sugli elementi, digitazione, attese e passaggi che verificano lo stato dello schermo e ripetono o saltano altri passaggi. Ogni macro è un comando che puoi eseguire con un gesto, una scorciatoia da tastiera, una voce di menu, un comando vocale o una scorciatoia sulla schermata Home.

Puoi creare macro in **Macro**, nelle impostazioni di SandFly, aggiungendo passaggi o registrando quello che fai. Sugli smartwatch mancano i passaggi che richiedono la versione per telefoni. Consulta [](#devices-watch-settings). Per gli script, che possono fare più delle macro, consulta [](#scripts).

### Creare una macro {#macros-add}

1. Nelle impostazioni SandFly, scegli **Macro**.
2. Scegli **Aggiungi macro** e inserisci un nome. SandFly apre la schermata della nuova macro.
3. Scegli **Aggiungi passaggio**, quindi il tipo di passaggio e inserisci cosa fa. Consulta [](#macros-steps).
4. Ripeti il passaggio 3 per ogni passaggio da aggiungere.
5. Per provare la macro, scegli **Esegui ora**.
6. Per eseguire la macro con un gesto o una scorciatoia da tastiera, scegli **Gesti e scorciatoia da tastiera**. Consulta [](#commands-assign).

Per registrare i passaggi mentre li esegui, consulta [](#macros-record).

Per creare una macro che venga eseguita solo nell'app in primo piano, apri il menu SandFly e scegli **Aggiungi macro per questa app** oppure esegui il comando con lo stesso nome. SandFly apre l'elenco delle macro di quell'app in **Macro** e chiede il nome della nuova macro. L'elemento non viene visualizzato nella schermata di blocco o mentre SandFly è in primo piano. **Aggiungi macro** nella categoria **Macro** della schermata di un'app in **Gesti** > **Gesti nelle app** fa lo stesso per quell'app; consulta [](#gestures-in-apps).

### La schermata Macro {#macros-screen}

La schermata **Macro** contiene:

- **Aggiungi macro**: crea una macro per tutte le app.
- **Aggiungi cartella**: crea una cartella per le macro e la apre. Vedi [](#macros-folders).
- **Aggiungi app**: sceglie un'app e apre l'elenco delle sue macro, dove **Aggiungi macro** crea una macro che viene eseguita solo in quell'app.
- **Importa da file** ed **Esporta in file**: importano le macro da un file oppure salvano tutte le macro in un file. Nell'elenco di un'app, **Esporta in file** salva le macro di quell'app. Consulta [](#api-item-files).
- **Directory di SandFly**: macro caricate dagli utenti SandFly. Vedi [](#profiles-item-directory).
- **Mostra come**: mostra cartelle, app e macro nelle schermate di gestione come **Elenco** o **Griglia**. Il valore predefinito è **Elenco**. In una griglia sono disposte in celle e i titoli e le azioni continuano a occupare tutta la larghezza della schermata.
- **Colonne**: mentre **Mostra come** è **Griglia**, il numero di celle di fila: **Automatico**, o da 2 a 6. **Automatico**, il valore predefinito, imposta due colonne, oppure tre sugli schermi larghi almeno 600 dp.
- **Cartelle**: le cartelle delle macro per tutte le app, con il numero di macro in ciascuna.
- **Tutte le app**: le macro per tutte le app che non si trovano in una cartella.
- **App**: ogni app che ha macro, con il numero delle sue macro. Scegli un'app per aprire il relativo elenco.

L'elenco di un'app contiene **Aggiungi macro**, **Aggiungi cartella**, **Esporta in file**, le cartelle delle macro di quell'app e le relative macro che non si trovano in una cartella.

Ogni macro di un elenco ha le azioni di accessibilità **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine** e **Sposta prima di…**, che la spostano in quell'elenco. **Sposta prima di…** elenca le altre macro dell'elenco e sposta la macro subito prima di quella che scegli. Una macro spostata si trova subito prima o dopo la macro che supera, anche nel menu **Azioni**, nel menu della sua cartella e nella categoria **Macro** di **Comandi**.

Le macro vengono salvate anche nei backup delle impostazioni. Consulta [](#profiles).

#### Cartelle {#macros-folders}

Le cartelle organizzano le macro di un elenco. Le macro per tutte le app e quelle di ciascuna app hanno cartelle distinte. Gesti, scorciatoie da tastiera, comandi vocali, menu e scorciatoie della schermata Home continuano a eseguire le macro spostate in cartella. Una cartella è anche un comando che apre un menu con le macro al suo interno. Consulta [](#macros-folder-command).

Per inserire una macro in una cartella, scegli **Cartella** nella schermata della macro, quindi la cartella. **Nessuna cartella** estrae la macro dalla sua cartella e **Aggiungi cartella** crea una cartella e inserisce la macro al suo interno. La modifica dell'**App** di una macro la rimuove dalla sua cartella.

La schermata di una cartella presenta:

- **Aggiungi macro**: crea una macro nella cartella.
- **Esporta in file**: salva le macro nella cartella. Vedi [](#api-item-files).
- **Gesti e scorciatoia da tastiera**: i gesti, le scorciatoie da tastiera e i menu che aprono il menu della cartella. Consulta [](#macros-folder-command).
- **Mostra il menu come**: mostra il menu della cartella come **Elenco** o **Griglia**. Se scegli **Griglia**, sotto questa voce trovi **Colonne**, per scegliere il numero di colonne. Consulta [](#commands-menu-grid).
- **Rinomina**: rinomina la cartella. Se le dai il nome di un'altra cartella nello stesso elenco, le macro vengono spostate nell'altra cartella e vengono rimosse le assegnazioni di gesti, tasti e menu della cartella rinominata.
- **Elimina cartella**: elimina la cartella dopo la conferma. Le macro al suo interno vengono riportate nell'elenco. Le assegnazioni dei gesti, dei tasti e dei menu che aprivano la cartella vengono rimosse.
- Le macro nella cartella.

Le cartelle sono conservate nei file degli elementi, nei backup e nella sincronizzazione delle impostazioni. Una macro importata da un file senza cartella resta nella cartella della macro che sostituisce. Le cartelle sono escluse dai caricamenti nella Directory di SandFly.

#### Eseguire una macro da una cartella {#macros-folder-command}

Ogni cartella è un comando della categoria **Macro**. Il comando ha il prefisso **Cartella di macro**, seguito dal nome della cartella e, se si tratta di una cartella di un'app, dal nome dell'app. Il comando apre il menu con le macro nell'ordine della schermata della cartella. Scegli una macro per eseguirla. Se la cartella è vuota, SandFly dice «Nessuna voce di menu».

Per assegnare un gesto o una scorciatoia da tastiera a una cartella:

1. Nelle impostazioni SandFly, scegli **Macro**, quindi la cartella. Per una cartella di un'app, scegli prima l'app.
2. Scegli **Gesti e scorciatoia da tastiera**.
3. Scegli **Aggiungi gesto** oppure scegli **Scorciatoia da tastiera**. Consulta [](#commands-assign).

Nella stessa schermata, **Aggiungi al menu SandFly** e **Aggiungi al menu dei bordi** aggiungono la cartella a un menu. Nel menu SandFly e nei menu personalizzati la cartella apre un sottomenu con le sue macro. Trovi le cartelle anche nella categoria **Macro** della schermata **Comandi** e negli elenchi di comandi per i menu, i controlli di lettura personalizzati e i comandi vocali.

Il menu elenca le macro nella cartella quando si apre, quindi le macro aggiunte alla cartella in seguito si trovano al suo interno. Rinominando la cartella si mantengono i gesti, i tasti e i menu.

### La schermata della macro {#macros-macro-screen}

La schermata di una macro ha:

- **Esegui ora**: esegue la macro. Se SandFly è disattivato, compare l'avviso «SandFly è disattivato».
- **Aggiungi passaggio**: aggiunge un passaggio. Sotto il comando, SandFly indica il punto di inserimento: **Alla fine**, **All'inizio** o dopo un passaggio. Il nuovo passaggio viene inserito dopo quello aggiunto per ultimo, così i passaggi che aggiungi dopo **Se** o dopo l'inizio di una ripetizione entrano nel blocco.
- **Registra passaggi**: registra i passaggi dove **Aggiungi passaggio** li aggiunge. Consulta [](#macros-record).
- **Esegui solo quando**: condizione da soddisfare per eseguire la macro. Il valore predefinito è **Sempre**. Se la condizione non è soddisfatta, la macro non esegue passaggi e **Esegui ora** annuncia «Macro non eseguita. Esegui solo quando: non soddisfatto». Consulta [](#macros-conditions).
- **App**: l'app in cui si esegue la macro oppure **Tutte le app**, il valore predefinito. Una macro associata a un'app si esegue soltanto mentre quell'app è in primo piano. Altrove, **Esegui ora** annuncia «Macro non eseguita. Viene eseguita solo in» e il nome dell'app.
- **Cartella**: la cartella in cui è elencata la macro o **Nessuna cartella**. Consulta [](#macros-folders).
- **Esegui quando si connette un dispositivo audio** e **Esegui quando si disconnette un dispositivo audio**: esegue la macro quando un dispositivo audio si connette o si disconnette: **Qualsiasi dispositivo**, **Dispositivo Bluetooth**, **Cuffie cablate**, che include dispositivi audio USB o un dispositivo per nome. L'elenco nomina i dispositivi collegati adesso e quelli collegati in precedenza. **Disattivato** per impostazione predefinita. Consulta [](#macros-audio-devices).
- **Mostra in Azioni**: aggiunge la macro al menu **Azioni** e al controllo di lettura **Azioni** di ogni elemento nell'app assegnata, o in ogni app con **Tutte le app**, dopo le azioni dell'app. Scegli la macro per eseguirla. Disattivato per impostazione predefinita.
- **Mostra in Azioni solo quando**: compare con **Mostra in Azioni** attiva. Imposta la condizione da soddisfare per mostrare la macro nelle azioni dell'elemento con il focus. Quando imposti una condizione e questa è soddisfatta, la macro conta come azione dell'elemento per **Cambia automaticamente il controllo di lettura**, che seleziona **Azioni**. Senza condizione, la macro non causa la selezione automatica.
- **Interrompi senza annuncio in caso di Non trovato o Tempo scaduto**: interrompe la macro senza annuncio quando un passaggio non trova il suo elemento o scade l'attesa di **Attendi finché**. Disattivato per impostazione predefinita.
- **Passaggi**: mostra i passaggi in ordine, con un rientro per quelli dentro **Se** o una ripetizione.
- **Gesti e scorciatoia da tastiera**: i gesti, i tasti freccia, le celle braille e la scorciatoia da tastiera che eseguono la macro.
- **Aggiungi alla schermata Home**: aggiunge una scorciatoia Home che esegue la macro nella schermata da cui la apri. Se rinomini la macro, rinomini la scorciatoia, e se la elimini, disabiliti la scorciatoia. Il supporto dipende dal launcher.
- **Rinomina**, **Esporta in file**, **Carica nella directory di SandFly** e **Elimina macro**. Un caricamento include le macro eseguite dalla macro. Consulta [](#profiles-item-directory).

Scegli un passaggio per queste azioni, disponibili anche come azioni di accessibilità sul passaggio: **Modifica**, **Aggiungi passaggio dopo**, **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine**, **Sposta prima di…** ed **Elimina**. **Sposta prima di…** elenca gli altri passaggi e sposta il passaggio subito prima di quello scelto. Se elimini **Se** o l'inizio di una ripetizione, elimini anche gli eventuali **Altrimenti se**, **Altrimenti** e i delimitatori finali, mentre i passaggi all'interno vengono conservati. Una macro può avere fino a 200 passaggi.

Quando i blocchi di una macro non corrispondono, ad esempio **Se** senza **Fine se**, lo schermo mostra il passaggio e il problema in **Passaggi** e la macro non viene eseguita.

### Passaggi {#macros-steps}

**Aggiungi passaggio** offre questi passaggi:

- **Esegui comando**: esegue qualsiasi comando tranne una macro. Scegli una categoria, quindi il comando.
- **Tocca elemento**: attiva il primo elemento sullo schermo il cui testo o descrizione contiene il testo richiesto, ignorando maiuscole e minuscole. Un elemento che corrisponde per intero ha la precedenza. SandFly attende che l'elemento compaia per il tempo impostato in **Secondi di attesa dell'elemento**, 3 secondi per impostazione predefinita.
- **Tocca in una posizione**: tocca lo schermo alle coordinate X e Y in pixel a partire dall'angolo superiore sinistro. Richiede Android 11 o successivo.
- **Tocca e tieni premuto elemento**: tocca il centro di un elemento per i **Secondi di pressione** impostati, 1 secondo per impostazione predefinita. Poi rilascia nello stesso punto o scorre verso l'alto, il basso, sinistra o destra della distanza in dp prima di rilasciare. Serve per i pulsanti che funzionano mentre li tieni premuti, come quello dei messaggi vocali in una chat. Richiede Android 11 o successivo.
- **Seleziona elemento**: trova un elemento come **Tocca elemento** e vi porta il focus di accessibilità, che ne provoca la lettura.
- **Leggi elemento**: trova un elemento come **Tocca elemento** e ne legge il nome senza spostare il focus.
- **Pressione prolungata o scorrimento di un elemento**: tiene premuto un elemento o lo scorre avanti o indietro per il numero di volte indicato. Se l'elemento non supporta l'azione, SandFly usa quello più vicino che la supporta, per esempio un cursore. Se ometti il testo, lo scorrimento interessa l'elenco più grande sullo schermo.
- **Leggi testo**: legge un testo.
- **Digita testo**: digita un testo all'altezza del cursore nel campo di testo con il focus. Con **Sostituisci il testo nel campo** sostituisce il contenuto del campo.
- **Apri l'app**: apre un'app.
- **Altri passaggi**: passaggi che agiscono al di fuori della schermata. Consulta [](#macros-more-steps).
- **Attendi**: attende un numero di secondi, fino a 600.
- **Attendi finché**: attende che una condizione sia soddisfatta. **Secondi di attesa** è impostato su 10 per impostazione predefinita. Allo scadere dell'attesa la macro si interrompe.
- **Se**, **Altrimenti se**, **Altrimenti** e **Fine se**: eseguono i passaggi del primo ramo la cui condizione è soddisfatta. Consulta [](#macros-if).
- **Ripeti**, **Ripeti finché**, **Fine ripetizione** ed **Esci dal ciclo**: consentono di ripetere i passaggi. Consulta [](#macros-repeat).
- **Interrompi macro**: interrompe la macro.

Quando un passaggio fallisce, SandFly dice «Macro interrotta. Non riuscito:» seguito dal passaggio e la macro si interrompe. Se un passaggio non trova l'elemento, SandFly dice «Macro interrotta. Non trovato:» seguito dal testo dell'elemento. Alla scadenza di **Attendi finché**, dice «Macro interrotta. Tempo scaduto:» seguito dal passaggio. Con **Interrompi senza annuncio in caso di Non trovato o Tempo scaduto** attiva, la macro si interrompe senza annuncio in questi ultimi due casi.

#### Trovare gli elementi {#macros-find-items}

I passaggi e i test che trovano un elemento hanno questi campi:

- **Testo dell'elemento**: il testo da cercare.
- **Espressione regolare**: legge **Testo dell'elemento** come un'espressione regolare, trovando la corrispondenza ovunque nel testo e ignorando le maiuscole e minuscole. I gruppi ripetuti non possono contenere ripetizioni o `|`, ad esempio `(a+)+`. Consulta [](#speech-regular-expressions).
- **Cerca in**: dove cercare. **Qualsiasi testo**, il valore predefinito o solo **Testo**, **Descrizione**, **Suggerimento**, **Stato**, **Descrizione comando** o **ID risorsa**. Un ID risorsa corrisponde con o senza il relativo pacchetto, quindi `send` corrisponde a `com.example:id/send`.
- **Tipo di elemento**, tranne in **La selezione è dentro un elemento**: **Qualsiasi tipo**, il valore predefinito, oppure **Cliccabile**, **Cliccabile a lungo**, **Modificabile**, **Scorrevole**, **Regolabile**, **Selezionabile**, **Selezionato** (casella spuntata o interruttore attivo), **Selezionato** (elemento in stato di selezione), **Intestazione** o **Abilitato**. Le due voci **Selezionato** corrispondono rispettivamente agli stati Android checked e selected. Scegliendo **Cliccabile**, **Tocca elemento** tocca un pulsante anche se c'è un'intestazione con lo stesso testo. I test chiedono il tipo di elemento dopo il testo.

Per vedere il contenuto dei campi di un elemento e i tipi a cui appartiene, usa **Esamina elemento selezionato**. Consulta [](#macros-inspect).

#### Altri passaggi {#macros-more-steps}

- **Riproduci il suono**: riproduce uno dei suoni di SandFly.
- **Vibra** e **Riproduci tono**.
- **Copia testo**: copia un testo negli appunti.
- **Apri link**: apre un indirizzo.
- **Apri pagina delle impostazioni**: apre una pagina di impostazioni Android, come Wi-Fi, Bluetooth o Batteria.
- **Condividi testo**: apre la schermata di condivisione con un testo.
- **Imposta volume**: imposta la percentuale del volume di un canale, come quello multimediale, della suoneria o di accessibilità.
- **Imposta modalità suoneria**: normale, vibrazione o silenzioso.
- **Impostazione dispositivo**: modifica un controllo del pannello delle impostazioni rapide di SandFly, come Wi-Fi, torcia, Non disturbare o luminosità. Per un interruttore scegli **Attiva**, **Disattiva** o **Attiva o disattiva**. Per un cursore scegli un numero, una percentuale come 50%, oppure +1 o -1. Per un controllo a scelta, indica il valore oppure passa al successivo. Consulta [](#display).
- **Tasto multimediale**: **Riproduci o metti in pausa**, **Riproduci**, **Metti in pausa**, **Avanti**, **Indietro**, **Interrompi**, **Riavvolgi** o **Avanti veloce**.
- **Imposta timer**: un numero di secondi, fino a 86.400, con etichetta opzionale.
- **Imposta sveglia**: un orario ad esempio 08:30, con etichetta opzionale.
- **Chiama**: chiama un numero di telefono.
- **Invia messaggio**: scrive un messaggio ad un numero di telefono.
- **Apri fotocamera**: per una foto o un video.
- **Premi tasti**: preme tasti, ad esempio `tab enter`. Richiede Shizuku. Consulta [](#updates-shizuku).
- **Mostra messaggio**: mostra una finestra di dialogo con un testo e attende finché non la chiudi.
- **Imposta valore**: memorizza un testo come valore associato a un nome.
- **Scarica link**: memorizza come valore il testo disponibile a un indirizzo HTTPS.
- **Traduci testo**: traduce un testo nella lingua del dispositivo e lo memorizza come valore. Consulta [](#translation).
- **Chiedi all'AI**: invia un testo come `Summarize this: {clipboard}` al servizio AI in uso e memorizza la risposta come valore. Invia solo testo, senza schermate. Con SandFly Pro la richiesta conta ai fini del limite di utilizzo mensile. Se manca un servizio AI o la richiesta fallisce, la macro si interrompe. Consulta [](#descriptions-ai-services).

I nomi dei valori possono contenere lettere, cifre, punti, trattini e trattini bassi. I valori sono condivisi fra tutte le macro e conservati da un'esecuzione all'altra.

I testi di **Leggi testo**, **Digita testo** e dei passaggi precedenti possono contenere valori come `{name}` e valori disponibili a ogni esecuzione: `{item}`, il testo dell'elemento con il focus, `{clipboard}`, `{time}`, `{date}`, `{battery}`, il livello della batteria, `{audio}`, i nomi dei dispositivi audio collegati, come le cuffie Bluetooth, separati da virgole, e `{device.wifi}` e simili, per lo stato di un'impostazione del dispositivo.

Per aggiungere un valore al testo, scegli **Inserisci valore** sotto il campo di testo e poi il valore. Quelli memorizzati dai passaggi compaiono per primi. SandFly digita il nome del valore fra parentesi graffe in corrispondenza del cursore. Un testo e un valore possono contenere ciascuno fino a 10.000 caratteri.

### Condizioni {#macros-conditions}

Una condizione è un elenco di test. **Se**, **Altrimenti se**, **Ripeti finché**, **Attendi finché**, **Esegui solo quando** e **Mostra in Azioni solo quando** hanno ciascuno una condizione. Scegli il passaggio o l'impostazione per aprirla.

La schermata della condizione presenta **Aggiungi test** e **Test** e, per **Attendi finché**, **Secondi di attesa**. Una condizione senza test è sempre soddisfatta.

I test sono:

- **Elemento sullo schermo**: verifica che ci sia un elemento con un dato testo sullo schermo e, se hai scelto un tipo, che sia di quel tipo. Consulta [](#macros-find-items).
- **Elemento selezionato**: verifica che l'elemento con il focus di accessibilità o uno degli elementi che contiene corrisponda al testo, al tipo o a entrambi. Il testo è facoltativo.
- **La selezione è dentro un elemento**: verifica che l'elemento con il focus sia all'interno di un elemento con il testo richiesto o che sia esso stesso quell'elemento. Puoi usarlo, per esempio, per un lettore video trovato con il suo ID risorsa.
- **App in primo piano**: davanti c'è un'app.
- **Tastiera mostrata**: viene mostrata la tastiera su schermo.
- **Schermo bloccato**: viene visualizzata la schermata di blocco.
- **Valore**: verifica che un valore contenga un testo o, se lasci vuoto **Contiene (vuoto: qualsiasi valore)**, che sia impostato. Il nome può essere anche un valore disponibile a ogni esecuzione, senza parentesi graffe, ad esempio `battery`, `audio` o `device.bluetooth`. Un'impostazione a interruttore vale `on` o `off`, quindi `device.bluetooth` indica se il Bluetooth è attivo, indipendentemente dal collegamento di un dispositivo. `audio` è impostato quando è collegato un dispositivo audio. Con **Espressione regolare** il testo è un'espressione regolare che può corrispondere in qualsiasi punto del valore e ignora maiuscole e minuscole. Consulta [](#speech-regular-expressions).

Quando una condizione prevede dei test, **Aggiungi test** richiede innanzitutto **Unisci con e** o **Unisci con o**. Scegli un test per queste azioni:

- **Modifica**.
- **Cambia in**: inverte il test, ad esempio **Tastiera nascosta**, **Schermo sbloccato**, **Nessun elemento sullo schermo** o **App non in primo piano**.
- **Unisci con e** o **Unisci con o**, per prove successive alla prima.
- **Sposta su**, **Sposta giù**, **Sposta all'inizio**, **Sposta alla fine**, **Sposta prima di…** e **Elimina**.

«E» ha la precedenza su «o». La condizione è soddisfatta se sono soddisfatti tutti i test di almeno uno dei gruppi separati da «o». Una condizione può avere fino a 20 test.

#### Se {#macros-if}

**Aggiungi passaggio** > **Se** chiede un test e aggiunge **Se** e il suo **Fine se**. I prossimi passaggi vengono inseriti fra i due. **Altrimenti se** aggiunge un ramo con un'altra condizione e **Altrimenti** aggiunge un ramo per quando nessuna delle condizioni precedenti è soddisfatta. Se aggiungi **Altrimenti se** o **Altrimenti** subito dopo **Fine se**, vengono inseriti prima di quest'ultimo.

#### Ripeti {#macros-repeat}

- **Ripeti**: esegue i passaggi fino a **Fine ripetizione** un numero di volte, da 1 a 1.000.
- **Ripeti finché**: esegue i passaggi fino a **Fine ripetizione** mentre la condizione è soddisfatta, fino a 1.000 volte per esecuzione. Dopo 1.000 ripetizioni, SandFly dice «Macro interrotta. Ripetuto 1000 volte:» seguito dal passaggio e interrompe la macro. Se un passaggio che usa un elemento fallisce all'interno di **Ripeti finché** e la condizione non è più soddisfatta, la ripetizione termina e la macro prosegue dopo **Fine ripetizione**.
- **Esci dal ciclo**: prosegue dopo il **Fine ripetizione** del ciclo in corso.

**Aggiungi passaggio** aggiunge una ripetizione con il suo **Fine ripetizione** e i passaggi che aggiungerai successivamente verranno inseriti al suo interno.

Per scorrere un elenco finché non viene visualizzato un elemento e quindi aprirlo:

1. Aggiungi **Ripeti finché** con il test **Elemento sullo schermo**, il testo dell'elemento e **Cambia in** in modo da ottenere **Nessun elemento sullo schermo**.
2. Aggiungi **Pressione prolungata o scorrimento di un elemento** e scegli **Scorri in avanti**, senza inserire il testo dell'elemento.
3. Dopo **Fine ripetizione**, aggiungi **Tocca elemento** con il testo dell'elemento.

### Registrare una macro {#macros-record}

SandFly può registrare i passaggi di una macro mentre li esegui nelle app.

Per registrare una nuova macro:

1. Vai alla schermata in cui inizia la macro.
2. Utilizza il comando **Registra una macro**, nella categoria **Macro**. Assegnalo prima a un gesto o aggiungilo al menu SandFly. Consulta [](#commands-assign) e [](#commands-edit-menu).
3. SandFly crea una macro chiamata «Registrata il» con data e ora e mostra la notifica **Registrazione dei passaggi della macro**.
4. Esegui i passaggi.
5. Per interrompere, esegui di nuovo **Registra una macro**, esegui **Interrompi macro** oppure apri la notifica. SandFly apre la macro ed elenca i passaggi registrati.
6. Scegli **Salva** per aggiungere i passaggi, **Registra di nuovo** per ricominciare o **Annulla**. **Annulla** cancella la macro.

Per registrare passaggi in una macro esistente, scegli **Registra passaggi** nella sua schermata. SandFly torna all'app che era aperta prima delle impostazioni o apre l'app assegnata alla macro e avvia la registrazione. I passaggi vengono inseriti nello stesso punto in cui **Aggiungi passaggio** li inserirebbe.

SandFly registra le pressioni e le pressioni prolungate sugli elementi, al tocco o tramite SandFly, gli scorrimenti, il testo digitato, le app aperte dal launcher e i comandi **Indietro**, **Home**, **Panoramica**, **Notifiche**, **Impostazioni rapide**, **Tutte le app**, **Seleziona tutto**, **Copia**, **Taglia** e **Incolla**. Se usi **Notifiche**, **Impostazioni rapide**, **Panoramica** o **Tutte le app** per terminare la registrazione, il comando finale viene omesso. SandFly non registra il testo digitato nei campi password né le schermate di SandFly.

SandFly ricava anche dei passaggi dalle azioni registrate:

- Se scorri un elenco e poi premi un elemento, SandFly crea un **Ripeti finché** che scorre fino alla comparsa dell'elemento, quindi aggiunge la pressione.
- Un'azione o una serie di azioni ripetuta di seguito diventa **Ripeti**, oppure **Ripeti finché** il primo elemento premuto è ancora sullo schermo, se era sparito dopo l'ultima ripetizione.
- La pressione che attiva o disattiva un interruttore o una casella viene eseguita soltanto se il controllo si trova nello stato opposto.
- Una pressione nel launcher che ha aperto un'app diventa **Apri l'app**.
- Quando la prima azione si trova nell'app che era in primo piano all'inizio, la macro apre per prima l'app quando non è in primo piano.

I passaggi registrati trovano gli elementi con un'espressione regolare che corrisponde al testo intero. Puoi modificarli in seguito per cercare solo una parte del testo.

### Eseguire una macro {#macros-run}

- Un gesto, una scorciatoia da tastiera, un tasto freccia o una cella braille ad esso assegnati. Vedi [](#commands-assign).
- Una voce di menu: aggiungi la macro al menu SandFly, un menu personalizzato o un controllo di lettura personalizzato dalla categoria **Macro**. Consulta [](#commands).
- Il menu **Azioni** o il controllo di lettura **Azioni**, con **Mostra in Azioni** attiva.
- Una scorciatoia della schermata iniziale, con **Aggiungi alla schermata Home**.
- Un comando vocale: pronuncia il nome della macro o «esegui la macro» seguito dal nome. Nella grammatica inglese la forma è «run the», seguita dal nome e poi da «macro». Puoi usare anche un comando vocale personalizzato. Consulta [](#voice-commands).
- Un dispositivo audio che si connette o si disconnette, con **Esegui quando si connette un dispositivo audio** o **Esegui quando si disconnette un dispositivo audio**. Vedi [](#macros-audio-devices).
- **Esegui ora** nella schermata macro.

Nella categoria **Macro** degli elenchi di comandi, ad esempio quando aggiungi un gesto, una scorciatoia da tastiera o i tasti del display braille, le macro sono elencate per cartella e app, in questo ordine:

- Ogni cartella delle macro per tutte le app, con **Cartella di macro** seguito dal nome della cartella.
- **Tutte le app**: le macro per tutte le app che non si trovano in una cartella.
- Per ogni app, ciascuna cartella con **Cartella di macro**, il nome della cartella e il nome dell'app, quindi l'app con le sue macro fuori dalle cartelle.
- **Macro**: i comandi delle cartelle, **Interrompi macro** e **Registra una macro**.

L'avvio di una macro interrompe la macro in esecuzione. Il comando **Interrompi macro** interrompe l'esecuzione della macro. L'eliminazione di una macro la rimuove dai gesti, dai tasti e dai menu che la eseguono.

### Eseguire una macro alla connessione di un dispositivo audio {#macros-audio-devices}

Per eseguire una macro quando le cuffie si connettono, ad esempio una con un passaggio **Leggi testo** che dice `{battery}` e un passaggio che esegue il comando **Leggi le notifiche**:

1. Apri la macro.
2. Scegli **Esegui quando si connette un dispositivo audio**.
3. Scegli **Qualsiasi dispositivo**, **Dispositivo Bluetooth**, **Cuffie cablate** o il nome del dispositivo.

La macro viene eseguita circa 1,5 secondi dopo la connessione, a schermo acceso o spento e anche a telefono bloccato. Una disconnessione seguita da una riconnessione entro quel tempo non avvia la macro. La macro non si avvia per i dispositivi già collegati all'avvio di SandFly, mentre SandFly è in pausa o mentre è in esecuzione un'altra macro. **Esegui solo quando** e **App** si applicano comunque. Se un dispositivo attiva più macro, vengono eseguite una dopo l'altra.

Un'esecuzione avviata così dispone di questi valori: `{audio.device}`, il nome del dispositivo, `{audio.type}`, `bluetooth` o `wired`, e `{audio.connected}`, `on` quando è connesso o `off` quando è disconnesso.

### Esaminare gli elementi per le macro {#macros-inspect}

**Esamina elemento selezionato**, nella categoria **Impostazioni sviluppatore**, apre **Dettagli elemento** per l'elemento con il focus. La finestra contiene le seguenti intestazioni:

- **Testi**: testo, descrizione, suggerimento e stato dell'elemento, con i nomi usati in **Cerca in**.
- **Tipi di elemento**: i tipi a cui l'elemento appartiene, ad esempio **Cliccabile** o **Intestazione**.
- **Elementi interni**: i testi degli elementi che contiene.
- **Dettagli per script**: l'ID della risorsa, il ruolo, la classe e altri dettagli utilizzati dagli script.
- **Proprietà**: stati, come selezionato, in grado di ricevere il focus o password, azioni con le etichette assegnate dall'app, riga e colonna in un elenco o in una tabella, limiti sullo schermo, tipo e titolo della finestra, numero di elementi contenuti direttamente e profondità, cioè il numero di elementi che lo contengono.
- **App**: l'app, l'attività e la finestra.

Attiva una riga per copiarne il valore. **Copia tutto** copia tutti i dettagli come testo. Nelle versioni che supportano gli script, **Aggiungi una regola per questo elemento** apre il generatore di script con l'elemento. Consulta [](#scripts).

**Copia dettagli elemento** copia gli stessi dettagli senza aprire la finestra e annuncia «Dettagli elemento copiati». **Copia albero della schermata** copia come testo tutti gli elementi sullo schermo, una riga per elemento con classe, ID, ruolo, stati e testi, da usare per scrivere script.

**Esamina elemento selezionato**, **Copia dettagli elemento** e **Copia albero della schermata** possono essere aggiunti al menu SandFly e sono esclusi per impostazione predefinita. Per esaminare un elemento, sposta il focus, apri il menu SandFly e scegli **Esamina elemento selezionato**. La finestra mostra l'elemento che aveva il focus prima che aprissi il menu.
