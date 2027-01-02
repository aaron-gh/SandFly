## Digitare e modificare il testo {#typing}

SandFly legge la tastiera sullo schermo mentre la esplori, digita il tasto sotto il dito e legge ciò che scrivi. Puoi anche dettare il testo, scriverlo a mano sullo schermo o digitarlo in braille. Questo capitolo descrive le impostazioni di **Digitazione**, come digitare sulla tastiera sullo schermo, muovere il cursore, selezionare e copiare il testo, consultare la cronologia degli appunti e usare la modifica granulare, la dettatura e la tastiera per la scrittura a mano.

Per la tastiera braille, consulta [](#braille). Per le tastiere fisiche e il metodo di input della tastiera SandFly, consulta [](#keyboards).

### Impostazioni di digitazione {#typing-settings}

Per aprire le impostazioni di digitazione, vai a **Digitazione** nelle impostazioni di SandFly. La schermata contiene:

- **Eco tastiera**: ciò che SandFly legge quando digiti con ciascun tipo di tastiera. Consulta [](#typing-keyboard-echo).
- **Il tocco doppio sposta il cursore all'inizio o alla fine**. Consulta [](#typing-double-tap-cursor).
- **Tastiera sullo schermo**: **Metodo di digitazione** (con **Digitazione sul tastierino PIN**), **Metodi di digitazione tra cui passare**, **Scorri da un tasto all'altro con ogni metodo di digitazione**, **Ritardo di tocco e pressione durante la digitazione**, **Tieni premuti i tasti dopo il ritardo di tocco e pressione**, **Ritardo di selezione della digitazione**, **Annuncia i tasti della tastiera più velocemente**, **Suoni di digitazione** e **Leggi i tasti delle password senza cuffie**. Consulta [](#typing-on-screen-keyboard).
- **Tastiera fisica**: compare solo quando è collegata una tastiera fisica. Consulta [](#typing-physical-keyboard).
- **Ortografia**: **Controllo ortografico**, **Lingua del controllo ortografico** e **Scarica dizionario** o **Elimina dizionario**. Consulta [](#keyboards-word-suggestions).
- **Altri modi di digitare**: **Dettatura**, **Tastiera per la scrittura a mano**, **Attesa dopo la scrittura** e **Gesti della tastiera per la scrittura a mano**. Consulta [](#typing-dictation) e [](#typing-handwriting).

### Digitare sulla tastiera sullo schermo {#typing-on-screen-keyboard}

Tocca la tastiera e fai scorrere il dito sui tasti. SandFly legge ogni tasto sotto il dito. Il modo in cui digiti un tasto dipende dal metodo di digitazione.

#### Scegliere un metodo di digitazione {#typing-method}

1. Vai a **Digitazione** > **Metodo di digitazione**.
2. Scegli uno dei metodi:
   - **Tieni premuto il dito per selezionare un tasto, poi tocca due volte**: solleva il dito, poi tocca due volte in un punto qualsiasi per digitare l'ultimo tasto letto da SandFly.
   - **Tieni premuto e solleva per tasto lettera. Doppio tocco per altri tasti.**: solleva il dito per digitare una lettera. Per gli altri tasti, come Canc o Invio, tocca due volte. È il metodo predefinito.
   - **Tieni premuto il dito per selezionare un tasto, poi solleva**: solleva il dito per digitare qualsiasi tasto. Questo metodo ha il ritardo più breve.
   - **Tieni premuto il dito per selezionare un tasto qualsiasi, quindi sollevalo. Tocca due volte per Invio, Fine o Invia.**: solleva il dito per digitare qualsiasi tasto. Fanno eccezione i tasti che inviano o confermano il testo, come Invio, Fine, Invia, Cerca o Vai, che richiedono un doppio tocco. SandFly riconosce questi tasti in Gboard. Nelle altre tastiere puoi digitare qualsiasi tasto sollevando il dito.
   - **Tocca un tasto qualsiasi per digitarlo oppure tieni premuto il dito per selezionare un tasto qualsiasi, quindi solleva**: un tocco rapido digita subito il tasto, quindi due tocchi rapidi sulla stessa lettera la digitano due volte. Tieni il dito appoggiato per esplorare i tasti e sollevalo per digitare quello sotto il dito. Questo metodo è disponibile da Android 13 in poi.
   - **Tocca un tasto qualsiasi o solleva il dito su di esso per digitarlo, senza gesti sulla tastiera**: se il contatto inizia sulla tastiera, SandFly legge il tasto sotto il dito appena tocchi lo schermo, senza riconoscere gesti né attendere il **Ritardo di selezione della digitazione**. Sollevando il dito digiti il tasto, quindi puoi digitarlo anche con un tocco. Il tocco diviso continua a funzionare. Gli scorrimenti e i doppi tocchi che iniziano sulla tastiera non producono effetti. Questo metodo è disponibile da Android 13 in poi.
   - **Tocca un tasto qualsiasi o solleva il dito su di esso per digitarlo, senza l'esplorazione al tocco sulla tastiera**: la tastiera riceve direttamente i tocchi, come quando SandFly è disattivato. Per digitare un tasto, toccalo oppure raggiungilo facendo scorrere il dito e poi sollevalo. SandFly legge i caratteri digitati secondo l'impostazione **Digitazione** > **Eco tastiera** e non legge i tasti sotto il dito. **Digitazione** > **Suoni di digitazione** riproduce un suono per ogni carattere (consulta [](#typing-sounds)). Sul resto dello schermo funzionano i gesti e l'esplorazione al tocco. Le tastiere di SandFly mantengono l'esplorazione al tocco. Questo metodo è disponibile da Android 11 in poi.

Con qualsiasi metodo puoi anche usare il tocco diviso. Tieni un dito appoggiato sul tasto e tocca lo schermo con un altro dito per digitarlo.

**Digitazione** > **Metodo di digitazione** > **Digitazione sul tastierino PIN** stabilisce come digitare i tasti di un tastierino PIN esterno alla tastiera, come quello della schermata di blocco:

- **Come la tastiera**: solleva il dito per digitare il tasto. Con il metodo **Tieni premuto il dito per selezionare un tasto, poi tocca due volte**, il tasto richiede un doppio tocco. È l'opzione predefinita.
- **Solleva per digitare**: solleva il dito per digitare il tasto, qualunque sia il metodo di digitazione.
- **Tocca due volte**: tocca due volte per digitare il tasto, qualunque sia il metodo di digitazione.

Alcune tastiere basate su versioni precedenti della tastiera open source di Android, come HeliBoard e OpenBoard, digitano il tasto sotto il dito quando lo sollevi, indipendentemente dal metodo di digitazione. Con queste tastiere, SandFly evita di digitare una seconda volta il tasto al sollevamento.

Da Android 13 in poi, se scegli **Tieni premuto il dito per selezionare un tasto, poi solleva**, **Tieni premuto il dito per selezionare un tasto qualsiasi, quindi sollevalo. Tocca due volte per Invio, Fine o Invia.** o **Tocca un tasto qualsiasi per digitarlo oppure tieni premuto il dito per selezionare un tasto qualsiasi, quindi solleva**, il **Ritardo di selezione della digitazione** viene impostato a 0,15 secondi. Consulta [](#typing-focus-delay).

#### Passare da un metodo di digitazione all'altro {#typing-method-switch}

**Digitazione** > **Metodi di digitazione tra cui passare** sceglie i metodi di digitazione offerti dal comando **Menu metodo di digitazione** e dal controllo di lettura **Metodo di digitazione**, nell'ordine di **Digitazione** > **Metodo di digitazione**. Per impostazione predefinita sono inclusi tutti i metodi.

- **Menu metodo di digitazione**, nel gruppo **Modifica del testo** di **Comandi**, apre un menu con questi metodi, con «, in uso» dopo il metodo in uso. Se ne scegli uno, SandFly imposta **Digitazione** > **Metodo di digitazione** e ne dice il nome. Il comando non ha un gesto finché non ne assegni uno.
- Il controllo di lettura **Metodo di digitazione**, disattivato per impostazione predefinita, imposta il metodo successivo o precedente fra questi con uno scorrimento verso l'alto o verso il basso, e SandFly ne dice il nome. Con meno di due metodi, SandFly dice «Un solo metodo di digitazione tra cui passare» o «Nessun metodo di digitazione tra cui passare» e l'impostazione non cambia. Aggiungilo in **Controlli di lettura**; consulta [](#commands). I comandi **Metodo di digitazione: valore successivo** e **Metodo di digitazione: valore precedente**, in **Valori delle impostazioni**, fanno lo stesso senza selezionare il controllo di lettura.

#### Toccare e tenere premuto un tasto {#typing-touch-and-hold}

**Digitazione** > **Ritardo di tocco e pressione durante la digitazione** stabilisce quanto devi tenere il dito appoggiato su un tasto prima che SandFly esegua una pressione prolungata, per esempio per aprire i caratteri alternativi del tasto. Puoi scegliere **Disattivato** oppure 0,5, 1, 2, 3 o 5 secondi. Il valore predefinito è 3 secondi. Con **Disattivato**, SandFly non esegue mai una pressione prolungata su un tasto tenuto premuto e il tasto viene digitato al sollevamento. L'impostazione non è disponibile con il metodo **Tieni premuto il dito per selezionare un tasto, poi tocca due volte**.

Se attivi **Digitazione** > **Tieni premuti i tasti dopo il ritardo di tocco e pressione**, allo scadere del ritardo SandFly preme il tasto e lascia che la tastiera gestisca il resto del contatto, come avviene con un doppio tocco mantenendo il dito appoggiato. La tastiera gestisce quindi la pressione prolungata, per esempio ripetendo l'azione del tasto Canc finché lo tieni premuto. Funziona con i metodi che digitano al sollevamento, su tutte le tastiere eccetto Gboard e Pixelboard. Su queste due, SandFly esegue una pressione prolungata che apre la finestra dei caratteri alternativi. Non ha effetto se **Ritardo di tocco e pressione durante la digitazione** è **Disattivato**. L'impostazione è disattivata per impostazione predefinita.

#### Caratteri alternativi in Gboard {#typing-gboard-alternatives}

Quando tieni il dito appoggiato su un tasto in Gboard, dopo il ritardo di tocco e pressione SandFly esegue una pressione prolungata e Gboard apre la finestra dei caratteri alternativi. SandFly legge il carattere selezionato, per esempio «Virgola», appena si apre la finestra. Fai scorrere il dito sugli altri caratteri per ascoltarli e sollevalo per digitare quello raggiunto.

Da Gboard 18.8 in poi, i tocchi arrivano attraverso l'esplorazione al tocco di Android, come nelle altre tastiere. Con le versioni precedenti di Gboard e di Pixelboard, che deriva da Gboard, SandFly gestisce direttamente l'esplorazione dei tocchi sulla tastiera da Android 11 in poi. Mentre la finestra di queste versioni è aperta, il dito seleziona un carattere ovunque si trovi. Se il dito esce dalla finestra, seleziona il carattere più vicino. Solleva il dito per digitare quel carattere e chiudere la finestra. Se esci dalla tastiera mentre non ci sono finestre dei caratteri aperte, riprende l'esplorazione al tocco sul resto dello schermo e al sollevamento non viene digitato nulla. Questo comportamento non si applica al metodo **Tieni premuto il dito per selezionare un tasto, poi tocca due volte**.

#### Vibrazione dei tasti in Gboard {#typing-gboard-vibration}

Da Gboard 18.8 in poi, il feedback dei tasti segue le impostazioni di Gboard, come **Vibrazione tastiera**.

Le versioni di Gboard e Pixelboard precedenti alla 18.8 producono il feedback dei tasti solo quando il tasto riceve eventi di passaggio del puntatore. Il tocco esplorato direttamente da SandFly non produce questi eventi. Quando SandFly usa Shizuku o root, invia gli eventi alla tastiera, che può così riprodurre il feedback secondo le proprie impostazioni. Senza Shizuku o root, queste versioni non producono feedback dei tasti durante l'esplorazione gestita da SandFly. Il comportamento è automatico. Per configurare Shizuku o root, consulta [](#updates).

#### Cambiare il ritardo di selezione della digitazione {#typing-focus-delay}

**Digitazione** > **Ritardo di selezione della digitazione** stabilisce dopo quanto tempo SandFly legge un tasto quando tocchi la tastiera. Puoi scegliere **Nessun ritardo (0,01 secondi)**, 0,025, 0,05, 0,1, 0,15, 0,2, 0,25 o 0,3 secondi. Il valore predefinito è 0,3 secondi. Con un ritardo più breve, i tasti vengono letti prima. Mentre un tasto è selezionato, uno scorrimento il cui movimento inizia dopo il ritardo viene riconosciuto come esplorazione al tocco. I ritardi più brevi sono quindi adatti a digitare senza scorrimenti. L'impostazione è disponibile da Android 13 in poi.

Puoi cambiare il ritardo anche mentre digiti con il controllo **Ritardo di selezione della digitazione**, nel gruppo **Tocco** di **Controlli di lettura**. Consulta [](#commands).

#### Annunciare più velocemente i tasti della tastiera {#typing-faster-keys}

**Digitazione** > **Annuncia i tasti della tastiera più velocemente** prepara in anticipo gli annunci dei tasti per ridurre il ritardo prima della lettura. L'impostazione è disattivata per impostazione predefinita ed è disponibile solo se usi la sintesi vocale di Google come motore vocale.

#### Suoni di digitazione {#typing-sounds}

Se attivi **Digitazione** > **Suoni di digitazione**, SandFly riproduce un suono per ogni carattere che digiti o elimini mentre è visibile una tastiera sullo schermo, con ogni metodo di digitazione: i suoni di digitazione della tastiera braille per un carattere, uno spazio, una nuova riga e un carattere eliminato. È utile con **Tocca un tasto qualsiasi o solleva il dito su di esso per digitarlo, senza l'esplorazione al tocco sulla tastiera**, con cui SandFly non legge i tasti sotto il dito. Una parola sostituita dalla tastiera, come una correzione o un suggerimento, non produce suoni. I suoni vengono riprodotti mentre il feedback sonoro è attivo, al volume dei suoni di SandFly, e un tema sonoro può sostituirli. Un suono che il tema assegna a **Carattere digitato** o a un altro suono di digitazione in **Suoni per altri eventi** viene riprodotto al suo posto (consulta [](#sound-themes-event-sounds)). La tastiera braille ha una propria impostazione **Suoni di digitazione**. L'impostazione è disattivata per impostazione predefinita. Non disponibile sugli smartwatch.

#### Leggere i tasti delle password senza cuffie {#typing-password-keys}

In un campo password, la tastiera AOSP e le altre tastiere basate su di essa chiamano ogni tasto «Pallino» finché non sono collegate cuffie, quindi SandFly dice «Pallino» per ogni tasto che esplori. **Digitazione** > **Leggi i tasti delle password senza cuffie** attiva l'impostazione di Android che fa leggere a queste tastiere il nome dei tasti, come con le cuffie, anche dall'altoparlante del telefono. Se la disattivi, SandFly disattiva di nuovo l'impostazione di Android. Le tastiere che non leggono l'impostazione di Android non cambiano comportamento. L'impostazione è disattivata per impostazione predefinita.

L'impostazione richiede l'autorizzazione a modificare le impostazioni protette. Con Shizuku in esecuzione, l'autorizzazione viene concessa quando attivi l'interruttore. Senza Shizuku, l'interruttore non è disponibile e la sua descrizione riporta il comando adb che concede l'autorizzazione. Consulta [](#updates-adb).

#### Scorrimenti e tastiera {#typing-swipes-keyboard}

Gli scorrimenti che partono da un'app, dalla barra di stato o dalla barra di navigazione non spostano la selezione sulla tastiera. Quando è selezionato un tasto, uno scorrimento riprende la navigazione nell'app dal campo di testo in cui stai digitando. Con il metodo **Tieni premuto il dito per selezionare un tasto, poi tocca due volte**, invece, gli scorrimenti si spostano tra i tasti. Se attivi **Digitazione** > **Scorri da un tasto all'altro con ogni metodo di digitazione**, gli scorrimenti si spostano tra i tasti con qualsiasi metodo di digitazione. L'impostazione è disattivata per impostazione predefinita. Puoi comunque uscire dalla tastiera con uno scorrimento che parte dal suo interno. Con qualsiasi metodo di digitazione, uno scorrimento da un elemento di un elenco della tastiera, come una parola suggerita o un'emoji, si sposta nell'elenco.

### Eco tastiera {#typing-keyboard-echo}

L'eco tastiera stabilisce ciò che SandFly legge mentre digiti. Ogni tipo di tastiera ha la propria impostazione.

1. Vai a **Digitazione** > **Eco tastiera**.
2. Scegli una tastiera: **Tastiera sullo schermo**, **Tastiera fisica**, **Tastiera braille**, **Display braille** o **Tastiera per la scrittura a mano**.
3. Scegli **Nessuna**, **Caratteri**, **Parole** o **Caratteri e parole**. Il valore predefinito per ognuna è **Caratteri e parole**.

L'eco delle parole legge la parola intera così com'è nel campo, risalendo fino all'ultimo spazio. Le parole con apostrofi o trattini, come «don't», contano come una sola parola, così come gli indirizzi web o di posta elettronica. Quando una tastiera aggiunge contemporaneamente una parola, la punteggiatura e uno spazio, come fa la tastiera braille con il braille contratto, SandFly legge la parola.

Ogni impostazione dell'eco è anche un controllo di lettura, una voce del menu SandFly e un comando del gruppo **Voce**: **Eco della tastiera su schermo**, **Eco della tastiera fisica**, **Eco della tastiera Braille**, **Eco del display Braille** e **Eco della tastiera della scrittura a mano**. I controlli di lettura e le voci di menu sono disattivati per impostazione predefinita. Per aggiungerli, vai a **Controlli di lettura** o **Menu SandFly** e attivali nel gruppo **Eco tastiera**. Consulta [](#commands).

La scorciatoia da tastiera **Imposta eco digitazione a rotazione** passa all'opzione successiva di **Tastiera fisica**. Consulta [](#appendix-keyboard-shortcuts).

**Voce** > **Voce per l'eco della tastiera** imposta il profilo vocale usato dall'eco tastiera. Consulta [](#speech-keyboard-echo).

### Spostare il cursore {#typing-move-cursor}

Quando è selezionato un campo di testo, i controlli di lettura **Caratteri**, **Parole**, **Righe**, **Frasi** e **Paragrafi** spostano il cursore nel testo e SandFly legge il testo attraversato. Con i gesti predefiniti:

1. Scorri verso l'alto e poi verso il basso, o verso il basso e poi verso l'alto, per scegliere un controllo di lettura. Puoi anche scorrere verso l'alto o verso il basso con tre dita.
2. Scorri verso il basso per spostare il cursore in avanti o verso l'alto per spostarlo indietro.

I comandi **Inizio del testo** e **Fine del testo** nel gruppo **Navigazione per testo** di **Comandi** spostano il cursore all'inizio o alla fine del testo. Le azioni **Sposta il cursore all'inizio** e **Sposta il cursore alla fine** di un campo di testo fanno lo stesso. Consulta [](#typing-editing-actions).

Per i gesti predefiniti, consulta [](#appendix-gestures). Per i controlli di lettura, consulta [](#commands).

#### Spostare il cursore all'inizio o alla fine con un doppio tocco {#typing-double-tap-cursor}

Se attivi **Digitazione** > **Il tocco doppio sposta il cursore all'inizio o alla fine**, un doppio tocco nel campo di testo in cui stai digitando sposta il cursore:

- Se il cursore è dopo l'inizio del testo, il doppio tocco lo porta all'inizio e SandFly annuncia «Inizio del campo».
- Se il cursore è già all'inizio, il doppio tocco lo porta alla fine e SandFly annuncia «Fine del campo».

Il comando **Attiva** fa lo stesso quando lo esegui con un altro gesto, una scorciatoia da tastiera, un comando vocale, un display braille o uno script.

Se hai selezionato il controllo di lettura **Azioni**, funziona quando l'azione scelta è **Attiva**. Se ne scegli un'altra, viene eseguita quell'azione.

In qualsiasi altro controllo, oppure in un campo di testo senza focus di input o con la tastiera nascosta, il doppio tocco attiva l'elemento come di consueto. L'impostazione è disattivata per impostazione predefinita ed è disponibile da Android 13 in poi.

### Selezionare, copiare, tagliare e incollare {#typing-select-copy-paste}

#### Selezionare il testo {#typing-select-text}

1. Sposta il cursore al punto iniziale della selezione.
2. Esegui **Attiva o disattiva modalità di selezione**. SandFly annuncia «Modalità di selezione attiva».
3. Sposta il cursore con un controllo di lettura, per esempio **Caratteri** o **Parole**. Il testo attraversato dal cursore viene selezionato.
4. Esegui di nuovo **Attiva o disattiva modalità di selezione** per uscire dalla modalità di selezione.

Nella mappa di tasti NVDA, **Attiva o disattiva modalità di selezione** corrisponde a tasto SandFly + F9. Nella mappa di tasti SandFly corrisponde a tasto SandFly + Shift + S.

**Seleziona tutto** seleziona tutto il testo del campo e **Cancella selezione** rimuove la selezione.

**Inizio del testo** e **Fine del testo** portano all'inizio o alla fine anche del testo di un elemento selezionato che non sia un campo di testo, per esempio un messaggio, oppure del campo di testo con il focus di input o del primo campo sullo schermo. In modalità di selezione, selezionano il testo fino a quel punto.

La modalità di selezione funziona anche con il testo che si trova fuori da un campo di testo, per esempio in un messaggio o in una pagina web, e può attraversare più elementi. In questi casi SandFly gestisce la selezione direttamente. Seleziona soltanto il testo attraversato dal cursore e, quando passi a un altro elemento, avvia un nuovo intervallo da lì. **Copia** copia quindi tutti gli intervalli, uno per riga.

#### Copiare, tagliare e incollare {#typing-copy-cut-paste}

- **Copia** copia il testo selezionato o il testo dell'elemento selezionato.
- **Aggiungi agli appunti** aggiunge il testo selezionato o il testo dell'elemento selezionato in una nuova riga alla fine del testo negli appunti.
- **Taglia** taglia il testo selezionato in un campo di testo.
- **Incolla** incolla gli appunti nel campo di testo, alla posizione del cursore.

Per impostazione predefinita, il doppio tocco con tre dita mantenendole appoggiate esegue **Taglia**, mentre il triplo tocco con tre dita mantenendole appoggiate esegue **Incolla**. Puoi assegnare un gesto a ciascuno di questi comandi. Consulta [](#appendix-gestures) e [](#commands).

#### Azioni di modifica e menu di modifica {#typing-editing-actions}

Quando è selezionato un campo di testo, il controllo di lettura **Azioni** e la voce **Azioni** del menu SandFly includono le azioni di modifica **Sposta il cursore all'inizio**, **Sposta il cursore alla fine**, **Taglia**, **Copia**, **Incolla**, **Seleziona tutto**, **Modifica per parti**, **Inserisci formula** e **Attiva o disattiva modalità di selezione**, che diventa **Chiudi modalità di selezione** quando la modalità di selezione è attiva. **Modifica per parti** e **Inserisci formula** non sono disponibili nei campi password.

Il comando **Menu di modifica** apre un menu con **Cronologia degli appunti**, **Copia**, **Aggiungi agli appunti**, **Taglia**, **Incolla**, **Cancella testo**, **Seleziona tutto** e **Attiva o disattiva modalità di selezione**.

#### Altri comandi di modifica del testo {#typing-editing-commands}

Il gruppo **Modifica del testo** di **Comandi** contiene anche:

- **Invia testo**: preme il tasto della tastiera che invia o conferma il testo, per esempio Invia, Cerca o Fine.
- **Nuova riga**: equivale a premere Invio. In un campo di testo con più righe, inserisce una nuova riga alla posizione del cursore e SandFly dice «Nuova riga». In un campo di testo di una sola riga, esegue l'azione del campo, per esempio Cerca o Avanti, oppure si comporta come **Invia testo**. Puoi anche dire «nuovo paragrafo» o «premi invio».
- **Cancella testo**: elimina tutto il testo del campo.
- **Copia fino all'inizio del documento** e **Copia fino alla fine del documento**: copiano il testo dal cursore fino all'inizio o alla fine del contenuto del campo, escludendo spazi e nuove righe alle estremità. Se hai selezionato del testo, la copia parte dall'inizio o dalla fine della selezione.
- **Elimina fino all'inizio del documento** e **Elimina fino alla fine del documento**: eliminano il testo dal cursore fino all'inizio o alla fine del contenuto del campo, e SandFly legge il testo eliminato. Funzionano solo nel campo in cui stai digitando. In un altro campo, o in un campo senza cursore, SandFly dice «Nessun cursore in questo campo». Questi quattro comandi non funzionano nei campi password. Se sei già all'inizio o alla fine, SandFly dice «Inizio del campo» o «Fine del campo». I comandi vocali «copia all'inizio» ed «elimina alla fine» fanno lo stesso. Consulta [](#voice-commands-editing).
- **Conteggio caratteri**: legge la lunghezza del testo, per esempio «12 caratteri, 3 parole». In un campo password conta solo i caratteri. Con del testo selezionato, SandFly dice anche quanti caratteri sono selezionati, per esempio «120 caratteri, 20 parole, 5 selezionati».
- **Numero di caratteri dell'elemento selezionato**: legge la lunghezza del testo dell'elemento selezionato, come un messaggio in un elenco, allo stesso modo di **Conteggio caratteri**. Per un elemento senza testo proprio, come una riga di un elenco, conta i testi degli elementi che contiene. Su un campo di testo o su un tasto della tastiera conta il campo di testo. Se nessun elemento è selezionato, SandFly dice «Nessun elemento selezionato». Per aggiungerlo al menu SandFly, consulta [](#commands-edit-menu).
- **Leggi il campo di testo**: legge tutto il contenuto del campo di testo, oppure «Vuoto» e il suggerimento se il campo non contiene testo.
- **Traduci campo di testo**: sostituisce il contenuto del campo o il testo selezionato con la traduzione. Consulta [](#translation-text-field).
- **Suggerimenti grammaticali/ortografici**: apre i suggerimenti per l'errore alla posizione del cursore. Il controllo di lettura **Correttore automatico** si sposta tra gli errori. In **Digitazione** > **Ortografia** scegli il correttore usato per rilevarli. Consulta [](#keyboards-word-suggestions).
- **Detta**: consulta [](#typing-dictate).
- **Avvia modifica vocale**: registra in successione comandi vocali per il campo di testo. Consulta [](#voice-commands-editing).
- **Cambia tastiera**: passa alla tastiera successiva. Salta i metodi di input per la digitazione vocale, come la digitazione vocale Google. È disponibile da Android 11 in poi.
- **Tastiera precedente**: passa alla tastiera precedente, scorrendo le tastiere in senso opposto a **Cambia tastiera**. È disponibile da Android 11 in poi.
- **Cerca emoji**, **Scegli un simbolo**, **Attiva o disattiva la modalità di modifica**, **Fai lo spelling del campo password**, **Attiva o disattiva l'input braille**, **Suggerimento di parola successivo**, **Suggerimento di parola precedente**, **Digita suggerimento di parola**, **Lingua della tastiera successiva** e **Lingua della tastiera precedente** sono comandi della tastiera SandFly. Consulta [](#keyboards).

Nessuno di questi comandi ha un gesto predefinito. Per assegnarne uno, consulta [](#commands).

#### Comandi con la selezione fuori da un campo di testo {#typing-editing-no-field}

Quando l'elemento selezionato non è un campo di testo, **Incolla**, **Taglia**, **Cancella testo**, **Nuova riga**, **Copia fino all'inizio del documento**, **Copia fino alla fine del documento**, **Elimina fino all'inizio del documento**, **Elimina fino alla fine del documento**, **Conteggio caratteri**, **Leggi il campo di testo** e **Detta** agiscono sul campo di testo con il focus di input. Se nessuno lo ha, agiscono sul primo campo di testo della finestra corrente, in ordine di lettura. La selezione non si sposta. Se sullo schermo non ci sono campi di testo, SandFly dice «Non modificabile».

### Cronologia degli appunti {#typing-clipboard-history}

SandFly conserva una cronologia dei testi copiati, dal più recente al più vecchio, fino a 50 testi, a meno che tu non scelga un altro limite nelle **Impostazioni** della cronologia. Conserva fino a 200.000 caratteri per testo e fino a 1.000.000 di caratteri in tutto. I testi meno recenti che eccedono il limite vengono rimossi. Anche **Aggiungi agli appunti** si ferma a 200.000 caratteri. La cronologia conserva i testi copiati da SandFly e quelli copiati da altre app mentre una finestra di SandFly è selezionata. Android non consente alle app di leggere gli appunti in secondo piano. Con Shizuku o root puoi quindi attivare **Aggiungi le copie dalle altre app** nelle **Impostazioni** della cronologia per aggiungere ogni testo copiato dalle altre app. SandFly conserva la cronologia separatamente dalle impostazioni e non la include nei backup delle impostazioni.

Per aprire la cronologia, esegui **Cronologia degli appunti** dai comandi di **Modifica del testo** o dal **Menu di modifica**. La cronologia si apre sopra la schermata corrente.

- Il campo di ricerca in alto elenca solo i testi che contengono ciò che digiti, senza distinguere maiuscole e minuscole. SandFly legge quanti testi ha trovato. Svuota il campo per tornare all'elenco di tutti i testi. Durante la ricerca, **Seleziona** e **Esporta in file** usano i testi trovati e **Cancella cronologia** è nascosto.
- Tocca due volte un testo per incollarlo nel campo da cui hai aperto la cronologia. Se hai aperto la cronologia senza un campo di testo, il doppio tocco apre le azioni del testo.
- Tocca due volte un testo mantenendo il dito appoggiato per aprirne le azioni. Puoi usare **Incolla**, **Copia** per copiarlo di nuovo, **Aggiungi agli appunti**, **Modifica** per modificarlo, **Esporta in file** o **Rimuovi** per rimuoverlo. Trovi le stesse azioni anche in **Azioni** per ogni testo.
- **Seleziona** mostra i testi come caselle di controllo. Tocca due volte i testi per selezionarli, poi scegli **Rimuovi** o **Esporta in file** per quelli selezionati. Se hai selezionato più testi, **Rimuovi** chiede conferma.
- **Esporta in file** salva tutta la cronologia in un file di testo. Quando ci sono più testi, il file li separa con una riga di tre trattini tra due righe vuote.
- **Cancella cronologia** rimuove tutti i testi. Se ce n'è più di uno, chiede conferma.
- In **Impostazioni** puoi impostare il **Numero massimo di testi**, da 1 a 5000, e i **Giorni di conservazione**. SandFly elimina i testi copiati da più giorni di quelli stabiliti, anche se la cronologia contiene meno testi del massimo. Se copi nuovamente un testo, il conteggio dei giorni riparte. Lascia vuoto **Giorni di conservazione** per conservare i testi finché non vengono rimossi. Con Shizuku o root, in **Impostazioni** trovi anche **Aggiungi le copie dalle altre app**. **Salva** applica le modifiche.

Per incollare senza aprire la cronologia, aggiungi il controllo di lettura **Cronologia degli appunti** dal gruppo **Azioni per l'elemento corrente** di **Controlli di lettura**. In un campo di testo, scorri verso l'alto o verso il basso per passare da un testo all'altro nella cronologia e tocca due volte per incollare l'ultimo testo letto da SandFly. Il controllo di lettura è disattivato per impostazione predefinita. Consulta [](#commands).

### Copiare testo dallo schermo {#typing-copy-from-screen}

Questi comandi sono nel gruppo **Modifica del testo** di **Comandi**:

- **Copia l'ultima frase pronunciata**: copia l'ultimo testo letto da SandFly. Per impostazione predefinita lo esegui con un triplo tocco con tre dita.
- **Aggiungi l'ultima frase pronunciata agli appunti**: aggiunge l'ultimo testo letto da SandFly in una nuova riga alla fine del testo negli appunti, come **Aggiungi agli appunti**.
- **Seleziona l'ultima frase parola per parola**: apre l'elenco delle parole dell'ultima frase, da cui puoi selezionare quelle da copiare.
- **Copia testo dallo schermo**: apre un elenco del testo sullo schermo, suddiviso in indirizzi e numeri, caratteri, parole o paragrafi, da cui puoi selezionare le parti da copiare. Consulta [](#reading-copy-text).
- **Copia continua**: sposta la selezione dall'elemento corrente a tutti quelli che seguono, senza lettura vocale, scorrendo elenchi e pagine e raccogliendo il testo di ciascun elemento. SandFly annuncia «Copia in corso. Tocca lo schermo per interrompere.» all'inizio e riproduce il suono di scorrimento a ogni scorrimento. Per interrompere, tocca lo schermo, premi un tasto o esegui un altro comando. Il titolo della finestra inizia quindi con «Copia interrotta». Alla fine, i testi sono visualizzati ciascuno con una casella di controllo. Seleziona quelli da copiare e scegli **Salva**. Il titolo indica quanti testi sono selezionati e **Salva** indica quanti caratteri copierà. **La casella di controllo cambia** stabilisce quali elementi modifica una casella di controllo: **Questo elemento**, **Questo elemento e tutti quelli sotto** oppure **Tutti gli elementi di questo tipo**, cioè gli elementi dello stesso tipo di controllo e con lo stesso ID di vista nell'app, per esempio i messaggi di una chat. **Seleziona altro** chiude la finestra e continua a raccogliere testo dall'elemento successivo all'ultimo testo, come fa il comando. La finestra mostra quindi i testi di entrambe le raccolte mantenendo le selezioni della prima. La copia continua si ferma dopo 2.000 elementi o 10 minuti.

In questi elenchi, le azioni **Inizia selezione** e **Termina selezione** di un elemento selezionano tutti gli elementi compresi tra due elementi. Anche il doppio tocco mantenendo il dito appoggiato su un elemento fa lo stesso.

### Modificare il testo per parti {#typing-granular-editing}

La modifica per parti apre in una schermata separata il testo del campo di testo selezionato o di qualsiasi elemento selezionato che contenga testo, dividendolo in parti. Per aprirla, scegli **Modifica per parti** nelle azioni di un campo di testo oppure esegui il comando **Modifica per parti** dal gruppo **Modifica del testo** di **Comandi**. I campi password non si possono aprire.

- **Suddividi per** stabilisce in quali parti suddividere il testo: **Caratteri**, **Parole**, **Frasi**, **Righe** o **Paragrafi**. Il valore predefinito è **Parole** e SandFly conserva l'ultima scelta.
- Tocca due volte una parte per modificarla. Se la lasci vuota, viene eliminata.
- Le azioni di una parte sono **Seleziona**, **Inserisci prima**, **Inserisci dopo** e **Elimina**. Tocca due volte una parte mantenendo il dito appoggiato per aprire le azioni in una finestra di dialogo. **Inizia selezione** e **Termina selezione** selezionano tutte le parti comprese tra due parti.
- Spazi, tabulazioni e interruzioni di riga tra le parti formano parti a sé, per esempio «2 spazi» o «Nuova riga». SandFly legge una riga vuota come «Riga vuota». Un singolo spazio tra due parole o due frasi e una singola riga vuota tra due paragrafi fanno parte del segmento precedente e vengono eliminati insieme a esso.
- **Copia** copia le parti selezionate oppure tutto il testo se non hai selezionato alcuna parte.
- **Altro** contiene **Annulla**, **Ripeti**, **Trova**, **Trova successivo**, **Trova precedente**, **Sostituisci**, **Aggiungi testo alla fine**, **Seleziona tutto**, **Deseleziona**, **Taglia il testo selezionato** e **Elimina selezione**. **Sostituisci** sostituisce tutte le corrispondenze senza distinguere maiuscole e minuscole.
- **Salva** riscrive il testo nel campo di testo e chiude la schermata. Se il campo non è più disponibile, SandFly copia il testo negli appunti.
- Il comando Indietro apre una finestra di dialogo per salvare o scartare le modifiche.

Puoi modificare e copiare il testo che non si trova in un campo di testo, per esempio un messaggio. In questi casi il salvataggio non è disponibile.

### Inserire formule {#typing-math}

**Inserisci formula** scrive formule nel campo di testo selezionato, in LaTeX o in un altro formato, senza che tu debba conoscere LaTeX. Scegli **Inserisci formula** nelle azioni di un campo di testo o esegui il comando **Inserisci formula** dal gruppo **Modifica del testo** di **Comandi**. Se hai selezionato del testo nel campo, quel testo si apre per la modifica e viene sostituito.

Scrivi la formula nel campo **Formula**, digitandola, dettandola o immettendola in braille, in uno di questi formati:

- **Parole**: "x squared plus 2 x plus 1 equals 0", "a over b", "x to the power of n", "x sub 1", "square root of x", "cube root of 8", "absolute value of x", "f of x", "sine of x", "natural log of x", "sum from i equals 1 to n of i squared", "integral from 0 to 1 of x d x", "limit as x approaches 0 of …", "plus or minus", "is less than or equal to", "pi", "infinity", nomi di lettere greche come "theta" e "capital delta".
- **Termini scientifici**: unità dopo un numero, per esempio "9.8 meters per second squared" o "9.8 m/s^2", poi espressioni come "vector v", "bold v", "unit vector i" o "i hat", "cross" e "dot" tra vettori e "magnitude of v". Se il simbolo dell'unità è di una sola lettera, come m, occorre uno spazio dopo il numero. "2 m" significa 2 metri e "2m" significa 2 per m.
- **Simboli**: `x^2 + 1`, `(x+1)/2`, `sqrt(x)`, `x_1`, `<=`, `>=`, `!=`, `+-`, `->` e caratteri matematici come ² e √.
- **LaTeX**, compresi `\ce{…}` per la chimica e `\SI{…}{…}` per le unità.
- **Braille Nemeth**: attiva **Digita in braille Nemeth** e digita sulla tastiera braille di SandFly, che in questo campo immette celle braille indipendentemente dalla tabella braille in uso. I segni di confronto, come quello di uguaglianza, richiedono uno spazio su entrambi i lati.

**over** e `/` prendono un solo elemento per lato. "1 over 2 x" equivale a metà di x. Per espressioni più lunghe, usa le parentesi, che vengono omesse quando contengono un intero numeratore, denominatore, esponente o radicando, oppure usa "fraction … over … end fraction". **to the power of**, **sub**, **square root of** e **absolute value of** prendono un elemento oppure tutto ciò che precede rispettivamente **end power**, **end sub**, **end root** o **end absolute value**.

**Lettura** mostra come SandFly legge la formula e **Testo da inserire** mostra il testo che **Inserisci** scrive. **Scrivi come** sceglie il formato: **LaTeX tra segni $**, quello predefinito, **LaTeX tra segni $$**, **LaTeX tra \( e \)**, **LaTeX senza delimitatori**, **Testo semplice**, per esempio x² + √2, **Braille Nemeth** o **Braille UEB**. SandFly conserva l'ultima scelta.

**Inserisci** scrive il testo alla posizione del cursore nel campo di testo e chiude la schermata. Se il campo non è più disponibile, SandFly copia il testo. **Copia** lo copia. Se apri la schermata mentre è selezionato un elemento diverso da un campo di testo, **Inserisci** non è disponibile.

### Dettatura {#typing-dictation}

#### Dettare in un campo di testo {#typing-dictate}

Il comando **Detta** digita ciò che dici nel campo di testo selezionato, alla posizione del cursore. Se hai selezionato un elemento diverso da un campo di testo, digita nel campo con il focus di input oppure, se nessuno lo ha, nel primo campo di testo della finestra corrente in ordine di lettura, come fa **Incolla**. Consulta [](#typing-editing-no-field). In un campo di testo senza il focus di input, il testo viene inserito alla posizione del cursore del campo. Se il campo non ha un cursore, viene inserito all'inizio del testo.

1. Seleziona un campo di testo o un elemento qualsiasi di una schermata che contiene un campo di testo.
2. Esegui **Detta**. Senti un suono e inizia la registrazione. La voce di SandFly tace durante la registrazione.
3. Parla. Durante le pause, la registrazione prosegue.
4. Esegui di nuovo **Detta**. Senti un secondo suono e SandFly digita il testo.

La registrazione si interrompe da sola dopo 15 minuti oppure dopo un intervallo di silenzio che puoi impostare. Consulta [](#typing-dictation-settings).

Per impostazione predefinita, il doppio tocco con due dita esegue **Detta, riproduci o metti in pausa contenuti multimediali**. Il gesto avvia **Detta** se un campo di testo ha il focus di input, una tastiera è visibile o collegata e non è in corso una chiamata. Se la dettatura è già in registrazione, la interrompe. Negli altri casi riproduce o mette in pausa i contenuti multimediali. Per i gesti predefiniti, consulta [](#appendix-gestures).

Sulla tastiera braille, tieni premuto il punto 4 e scorri verso destra per avviare e interrompere **Detta**. Consulta [](#braille-keyboard-dictate).

Sui telefoni con un tasto Muto, come Zinwa Q25, tieni premuto quel tasto in un campo di testo per dettare. La registrazione inizia quando premi il tasto e termina quando lo rilasci. L'impostazione è **Tasti del volume** > **Tieni premuto il tasto Muto per dettare nei campi di testo** ed è attiva per impostazione predefinita. Consulta [](#buttons-mute-key).

#### Scegliere come riconoscere il parlato {#typing-speech-recognition}

Vai a **Digitazione** > **Dettatura** > **Riconoscimento vocale** e scegli una delle seguenti opzioni:

- **Automatico**: è l'opzione predefinita. SandFly usa il riconoscimento vocale di Google sul dispositivo se è installato e dispone della lingua del telefono. Altrimenti prova, nell'ordine, Rambler se è disponibile una chiave API Gemini e Rambler supporta la lingua, GigaAM per il russo se hai scaricato o aggiunto come file un modello GigaAM, Parakeet per le lingue supportate se hai scaricato un modello Parakeet, Whisper se hai scaricato un modello Whisper e infine il riconoscimento vocale di Android. La schermata mostra quale metodo è in uso, per esempio «Automatico: Rambler».
- **Riconoscimento vocale Google sul dispositivo**: usa il riconoscimento dell'app Riconoscimento e sintesi vocale, con i pacchetti di lingua offline, nella lingua del telefono. Da Android 13 in poi aggiunge punteggiatura e maiuscole quando **Punteggiatura automatica** è attiva. Se manca il pacchetto della lingua del telefono, la voce **Scarica (lingua) per il riconoscimento sul dispositivo** apre la schermata di download di Riconoscimento e sintesi vocale.
- **Rambler (Gemini API)**: il modello Gemini 3.5 Transcribe, tramite la chiave API Gemini configurata nei servizi di intelligenza artificiale. Elimina le parole di riempimento, applica le autocorrezioni di chi parla e formatta punteggiatura, numeri ed elenchi. Per la chiave API Gemini, consulta [](#descriptions).
- **Whisper**: esegue il riconoscimento sul telefono, con un modello Whisper scaricato. Consulta [](#typing-whisper-models).
- **GigaAM (russo)**: riconosce il russo sul telefono, con un modello GigaAM scaricato o un file di modello GigaAM. Per dettare in altre lingue si passa al metodo successivo nell'ordine di **Automatico**. Consulta [](#typing-gigaam-models).
- **Parakeet (25 lingue)**: riconosce 25 lingue europee sul telefono, con un modello Parakeet scaricato. L'opzione compare solo sui telefoni con processore ARM a 64 bit e almeno 6 GB di memoria. Parakeet rileva quale delle lingue supportate stai parlando. Viene usato quando la lingua della tastiera o del telefono è fra quelle supportate. Se detti in altre lingue si passa al metodo successivo nell'ordine di **Automatico**. Consulta [](#typing-parakeet-models).
- **Riconoscimento vocale di Android**: usa il servizio di riconoscimento vocale scelto nelle impostazioni di Android.

Quando il metodo scelto non è utilizzabile, SandFly prova gli altri nello stesso ordine di **Automatico**. Il riconoscimento vocale di Android riparte dopo ogni pausa finché non interrompi la dettatura e può riprodurre ogni volta il suono di avvio. Il riconoscimento di Google sul dispositivo e il riconoscimento vocale di Android, se nelle impostazioni di Android hai scelto il servizio Google, proseguono durante le pause da Android 13 in poi e ripartono ogni cinque minuti. Nelle versioni precedenti ripartono dopo ogni pausa. Se il servizio di riconoscimento continua a fermarsi subito senza restituire testo, la dettatura termina. Se Rambler non risponde, la registrazione viene trascritta sul telefono. SandFly usa GigaAM per il russo se hai scaricato un modello GigaAM, altrimenti Parakeet per le sue lingue se hai scaricato un modello Parakeet, altrimenti Whisper se hai scaricato un modello Whisper.

**Detta** riconosce la lingua della tastiera, per esempio quella scelta in Gboard, quando è diversa da quella del telefono. Se hai impostato **Lingue di dettatura** e la lingua della tastiera non è tra quelle scelte, **Detta** riconosce la lingua del telefono. Se nemmeno questa è tra quelle scelte e ne hai scelta una sola, riconosce quella. Per riconoscere la lingua della tastiera, il riconoscimento di Google sul dispositivo richiede il relativo pacchetto di lingua. Se manca, SandFly usa il metodo successivo nell'ordine di **Automatico**. Se hai scelto due o più **Lingue di dettatura**, da Android 14 in poi il riconoscimento di Google sul dispositivo passa da quella lingua alle altre lingue scelte che hanno un pacchetto di lingua. I comandi vocali e gli altri input vocali usano la lingua del telefono.

Con **Trascrizione dal vivo di Rambler** attiva, SandFly invia la registrazione mentre parli e riceve il testo trascritto fino a quel momento a ogni pausa, così può digitarlo prima quando termini. Se la trasmissione fallisce, SandFly invia la registrazione intera quando ti fermi. L'impostazione è attiva per impostazione predefinita e compare solo se è configurata una chiave API Gemini.

Nota: Con Rambler la registrazione viene inviata a Google. Se usi una chiave API Gemini del piano gratuito, Google può usare l'audio e il testo per migliorare i propri prodotti. Con una chiave del piano a pagamento, Google non li usa a questo scopo.

#### Modelli Whisper {#typing-whisper-models}

Whisper riconosce il parlato sul telefono, quindi la registrazione resta sul dispositivo. In **Digitazione** > **Dettatura** > **Modelli Whisper** trovi i modelli da scaricare:

- **Whisper Tiny** (32 MB), **Whisper Base** (60 MB), **Whisper Small** (190 MB) e **Whisper Large v3 Turbo** (574 MB) sono modelli multilingue. Un modello più grande è più preciso e più lento.
- **FUTO Tiny**, **FUTO Base** e **FUTO Small**, e le varianti di ognuno per il solo inglese, sono i modelli di FUTO.

Per usare un modello:

1. Scegli un modello. SandFly lo scarica, chiedendoti prima conferma se usi i dati mobili.
2. Per passare a un altro modello scaricato, selezionalo e scegli **Usa**. Per rimuovere un modello, selezionalo e scegli **Elimina**.

SandFly usa il primo modello che scarichi. Whisper riconosce la lingua descritta in [](#typing-speech-recognition). Se hai selezionato due o più **Lingue di dettatura**, un modello multilingue rileva quale stai parlando e riconosce quella lingua. I modelli per il solo inglese riconoscono l'inglese.

**File del modello** aggiunge, dai file sul telefono, un tuo modello Whisper in formato whisper.cpp, per esempio uno addestrato per una lingua, fino a 4 GB. Dopo averlo aggiunto puoi usarlo, sostituirlo con **Scegli un altro file** o eliminarlo. SandFly accetta solo file di modello whisper.cpp.

**Processore**, visibile solo sui telefoni con GPU Adreno e driver OpenCL, stabilisce se Whisper viene eseguito sulla **CPU** o sulla **GPU**. Se Whisper non può essere eseguito sulla GPU, usa la CPU.

#### Modelli GigaAM {#typing-gigaam-models}

GigaAM di Sber riconosce il russo sul telefono, con punteggiatura, maiuscole e numeri in cifre, così la registrazione resta sul telefono. In **Digitazione** > **Dettatura** > **Modelli GigaAM (russo)** trovi i modelli da scaricare:

- **GigaAM v4 (8-bit)** (263 MB) è la versione più recente, che riconosce anche le parole inglesi.
- **GigaAM v3 (8-bit)** (249 MB) è più preciso della versione a 4 bit.
- **GigaAM v3 (4-bit)** (154 MB) è più piccolo e a volte tralascia una maiuscola.

Scarica, cambia ed elimina i modelli come per Whisper. SandFly usa il primo modello che scarichi. GigaAM viene eseguito sulla CPU e trascrive le registrazioni lunghe in segmenti di al massimo 20 secondi, suddivisi in corrispondenza delle pause.

**File del modello** aggiunge, dai file del telefono, un modello GigaAM v3 o v4 personale nel formato GGUF di CrispASR, come un'altra quantizzazione o una versione senza punteggiatura, fino a 4 GB. Dopo averlo aggiunto puoi usarlo, sostituirlo con **Scegli un altro file** o eliminarlo. Un file che GigaAM non riesce a caricare viene rifiutato.

#### Modelli Parakeet {#typing-parakeet-models}

Parakeet TDT v3 di NVIDIA riconosce il parlato sul telefono in 25 lingue europee, con punteggiatura e maiuscole, così la registrazione resta sul telefono. Rileva la lingua parlata, quindi puoi dettare in qualsiasi lingua supportata senza cambiare quella della tastiera. Le lingue sono bulgaro, croato, ceco, danese, neerlandese, inglese, estone, finlandese, francese, tedesco, greco, ungherese, italiano, lettone, lituano, maltese, polacco, portoghese, romeno, russo, slovacco, sloveno, spagnolo, svedese e ucraino.

Parakeet richiede un telefono con processore ARM a 64 bit e almeno 6 GB di memoria. Sugli altri telefoni l'opzione Parakeet e i modelli sono nascosti e **Automatico** non usa Parakeet.

In **Digitazione** > **Dettatura** > **Modelli Parakeet (25 lingue)** trovi **Parakeet TDT 0.6B v3 (8-bit)** (671 MB). Puoi scaricarlo ed eliminarlo come i modelli Whisper. Parakeet viene eseguito sulla CPU e trascrive le registrazioni lunghe in segmenti di al massimo 20 secondi, suddivisi in corrispondenza delle pause.

#### Correggere la dettatura con l'IA {#typing-dictation-correction}

Se attivi **Digitazione** > **Dettatura** > **Correggi la dettatura con l'IA**, prima di digitare SandFly invia a un servizio di intelligenza artificiale il testo restituito dal riconoscimento di Google sul dispositivo, da GigaAM, Parakeet, Whisper o dal riconoscimento vocale di Android. Invia anche fino a 300 caratteri di testo che precedono il cursore. Il servizio elimina parole di riempimento, balbettii e false partenze, applica le autocorrezioni («due, no, tre» diventa «tre»), aggiunge punteggiatura e maiuscole, corregge le parole riconosciute male e formatta numeri, date ed elenchi. L'impostazione è attiva per impostazione predefinita. SandFly non invia nuovamente il testo ricevuto da Rambler, quindi le **Istruzioni di correzione** non si applicano a questo testo, e non invia il testo dettato in un campo password.

- **Servizio AI per la dettatura**: puoi scegliere **Come in "Servizi di intelligenza artificiale"** (l'opzione predefinita), qualsiasi servizio di intelligenza artificiale configurato o **AI sul dispositivo** se hai scaricato il relativo modello. Con AI sul dispositivo, l'intera dettatura resta sul telefono. Consulta [](#descriptions).
- **Istruzioni di correzione**: le istruzioni che riceve il servizio di intelligenza artificiale, per esempio una lingua o uno stile. Inizialmente il campo contiene le istruzioni integrate. Se lo salvi senza modifiche o vuoto, le istruzioni integrate restano in uso. Le istruzioni sostituiscono quelle integrate e sono seguite dal testo prima del cursore, dopo "Text already in the field before the cursor, for context only:", e dal parlato riconosciuto, dopo "Recognized speech:", ciascuno tra virgolette triple ("""). Istruzioni che indicano il testo con altri contrassegni, come tag, devono indicare invece questi.
- **Lingue di dettatura**: le lingue in cui detti. SandFly le invia a Rambler e al servizio di intelligenza artificiale che corregge la dettatura, così il parlato viene scritto nella lingua e nella scrittura corrispondenti. La scelta limita inoltre le lingue della tastiera che **Detta** riconosce (consulta [](#typing-dictation)). Se ne scegli almeno due, Whisper rileva quale stai parlando (consulta [](#typing-whisper-models)) e, da Android 14 in poi, il riconoscimento di Google sul dispositivo passa da una all'altra di quelle che hanno un pacchetto di lingua mentre parli, così puoi mescolarle in una stessa dettatura. Per impostazione predefinita, non è selezionata alcuna lingua e il rilevamento è automatico. Se Rambler non supporta una delle lingue scelte, rileva la lingua. I comandi vocali non usano questa impostazione.

Se il servizio non risponde entro 20 secondi (60 secondi per AI sul dispositivo) o restituisce un testo molto più lungo di ciò che hai detto, SandFly digita il testo così come è stato riconosciuto. Se esegui **Detta** prima che il servizio risponda, SandFly digita subito il testo riconosciuto.

#### Altre impostazioni di dettatura {#typing-dictation-settings}

In **Digitazione** > **Dettatura**:

- **Punteggiatura automatica**: il riconoscimento vocale di Google aggiunge punteggiatura e maiuscole. È attiva per impostazione predefinita. Compare da Android 13 in poi quando è installato il riconoscimento vocale di Google.
- **Blocca le parole offensive**: il riconoscimento vocale di Google maschera le parole offensive. È attiva per impostazione predefinita. Compare insieme a **Punteggiatura automatica**.
- **Interruzione automatica dopo il silenzio**: termina la registrazione dopo 1, 2, 3, 5, 10, 15 o 30 secondi o 1 minuto senza parlato. Il valore predefinito è **Disattivata**.
- **Leggi il testo dettato**: legge il testo dopo che SandFly lo ha digitato, eccetto nei campi password. È attiva per impostazione predefinita.
- **Mantieni caricati i modelli di riconoscimento**: stabilisce per quanto tempo un modello Whisper, GigaAM o Parakeet o il modello dell'AI sul dispositivo resta in memoria dopo l'uso. Puoi scegliere **Scarica dopo l'uso** (l'opzione predefinita), 5, 15 o 30 minuti oppure **Fino all'arresto di SandFly**. Un modello in memoria si avvia prima e occupa memoria.
- **Server di download dei modelli**: stabilisce da dove scaricare i modelli, **Hugging Face** (l'opzione predefinita) o **hf-mirror.com**.

### Tastiera per la scrittura a mano {#typing-handwriting}

SandFly scrittura a mano è una tastiera che digita ciò che scrivi con un dito sullo schermo. È disponibile su telefoni e tablet da Android 11 in poi. La tastiera occupa tutto lo schermo. Quando SandFly è attivo, la tastiera riceve direttamente i tocchi senza passare per l'esplorazione al tocco.

#### Attivare la tastiera per la scrittura a mano {#typing-handwriting-turn-on}

1. Vai a **Digitazione** > **Tastiera per la scrittura a mano**. Si aprono le impostazioni delle tastiere di Android.
2. Attiva **SandFly scrittura a mano**.
3. In un campo di testo, scegli **SandFly scrittura a mano** come tastiera, per esempio con il comando **Cambia tastiera** o con il selettore delle tastiere di Android.

La prima volta che apri la tastiera, un tutorial ti guida nella scrittura di una lettera e di una parola e nell'esecuzione di ogni gesto. Il tutorial avanza man mano che completi i passaggi. Durante il tutorial non viene digitato nulla nel campo. Per concluderlo prima, scorri verso il basso con tre dita. Per riaprirlo, tocca con tre dita.

Google ML Kit riconosce la scrittura a mano sul telefono, nella lingua del telefono. Al primo utilizzo SandFly mostra una finestra di dialogo per scaricare il modello di riconoscimento, di circa 20 MB, e annuncia quando il download è terminato.

#### Scrivere con la tastiera per la scrittura a mano {#typing-handwriting-write}

Scrivi una lettera, più lettere o una parola intera in un punto qualsiasi dello schermo. I tratti che si susseguono entro la durata dell'attesa formano una singola porzione di scrittura, che viene digitata e letta. Anche i punti, per esempio quello sulla i, contano come tratti.

**Digitazione** > **Attesa dopo la scrittura** stabilisce l'attesa, da 0,2 a 1 secondo. Il valore predefinito è 0,6 secondi. Un'attesa più breve fa digitare prima il testo, ma nel caso di una lettera con più tratti, come H, devi iniziare ciascun tratto entro quell'intervallo. L'impostazione si applica anche ai comandi **Scrivere la lettera di un controllo di lettura** e **Scrivi il nome di un'app per aprirla**. Consulta [](#commands).

Scrivi con un dito. I gesti con due, tre o quattro dita eseguono azioni. La tabella mostra i gesti predefiniti. Per cambiarli, consulta [](#typing-handwriting-gestures).

| Gesto | Azione |
| --- | --- |
| Scorrimento verso destra con due dita | Inserisci uno spazio |
| Scorrimento verso sinistra con due dita | Elimina il carattere prima del cursore |
| Scorrimento verso il basso con due dita | Nuova riga o azione del campo, per esempio Invia, Cerca o Fine |
| Scorrimento verso l'alto con due dita | Sostituisci l'ultima scrittura con l'interpretazione successiva della stessa lunghezza, per esempio «h» al posto di «H» |
| Tocco con due dita | Leggi il testo prima del cursore |
| Scorrimento verso il basso con tre dita | Nascondi la tastiera |
| Scorrimento verso destra o sinistra con tre dita | Passa rispettivamente alla tastiera successiva o precedente (da Android 9 in poi) |
| Tocco con tre dita | Apri il tutorial |

**Digitazione** > **Eco tastiera** > **Tastiera per la scrittura a mano** stabilisce cosa legge la tastiera mentre scrivi: ogni porzione di scrittura, ogni parola quando termina con uno spazio o una nuova riga, entrambe le cose oppure nulla. I caratteri eliminati e le interpretazioni che sostituiscono l'ultima scrittura vengono letti a prescindere dall'eco. Nei campi di testo di SandFly, il testo prima del cursore non viene letto e la tastiera annuncia un'eliminazione solo con «Eliminato».

Mentre è visibile la tastiera per la scrittura a mano, funzionano solo i comandi che non aprono finestre, per esempio quelli di navigazione e i controlli di lettura, anche quando li eseguono i gesti della tastiera per la scrittura a mano.

#### Cambiare i gesti della tastiera per la scrittura a mano {#typing-handwriting-gestures}

In **Digitazione** > **Gesti della tastiera per la scrittura a mano** imposti cosa esegue ogni gesto, con due, tre o quattro dita: tocco, doppio tocco, triplo tocco o scorrimento verso l'alto, verso il basso, verso sinistra o verso destra. Scegli un'azione della tastiera oppure **Comando di SandFly** e poi un comando negli elenchi dei comandi di SandFly. Per impostazione predefinita i gesti assenti dalla tabella precedente sono impostati su **Nessuna azione**. La tastiera carica le assegnazioni dei gesti all'apertura.

Se a un doppio o triplo tocco è assegnata un'azione, un tocco con lo stesso numero di dita attende il tocco successivo prima di eseguire la propria azione.

Le azioni sono:

- **Inserisci uno spazio**, **Elimina il carattere prima del cursore**, **Nuova riga o azione del campo** e **Interpretazione successiva dell'ultima scrittura**.
- **Leggi il testo prima del cursore** e **Leggi tutto il testo**.
- **Vai al carattere successivo**, **Vai al carattere precedente**, **Vai alla parola successiva**, **Vai alla parola precedente**, **Vai alla frase successiva**, **Vai alla frase precedente**, **Vai al paragrafo successivo** e **Vai al paragrafo precedente**. SandFly legge il carattere, la parola, la frase o il paragrafo attraversati, oppure «Inizio del campo» o «Fine del campo». Un paragrafo termina con un'interruzione di riga.
- **Vai all'inizio del testo** e **Vai alla fine del testo**.
- **Attiva o disattiva la modalità di selezione**. Mentre è attiva la modalità di selezione, gli spostamenti del cursore selezionano il testo e SandFly legge il testo selezionato o deselezionato. Digitare, eliminare, tagliare, copiare o incollare disattiva la modalità di selezione.
- **Seleziona tutto**, che attiva anche la modalità di selezione, **Taglia**, **Copia**, **Incolla** e **Seleziona tutto ed elimina**. Tagliare e copiare aggiungono il testo alla cronologia degli appunti. Consulta [](#typing-clipboard-history).
- **Apri il tutorial**, **Nascondi la tastiera**, **Tastiera successiva** e **Tastiera precedente**.

Un gesto a cui assegni un comando di SandFly lo esegue come un gesto di SandFly, se il comando non apre finestre. I comandi dei controlli di lettura agiscono sul campo di testo, come con le altre tastiere: per esempio, assegna a due gesti **Sposta il controllo di lettura verso il basso o in avanti** e **Sposta il controllo di lettura verso l'alto o indietro** per spostarti per caratteri, parole, righe o paragrafi, e scegli il controllo di lettura con **Controllo di lettura successivo** e **Controllo di lettura precedente**. Puoi assegnare un gesto della tastiera per la scrittura a mano a un comando anche in **Comandi** > un comando > **Gesti della tastiera per la scrittura a mano**. Consulta [](#commands).

Il tutorial insegna i gesti predefiniti. Nei campi di testo di SandFly, fra le azioni funzionano solo **Seleziona tutto**, **Taglia**, **Copia**, **Incolla** e **Seleziona tutto ed elimina**, senza lettura vocale.

### Tastiere fisiche {#typing-physical-keyboard}

Quando è collegata una tastiera fisica, il gruppo **Tastiera fisica** di **Digitazione** contiene **I tasti delle lettere premono i pulsanti del tastierino numerico**, **Il tasto Invio invia i messaggi**, **Tastiera SandFly**, **Digitazione con tasto premuto**, **Caratteri con doppia pressione**, **Il doppio spazio inserisce un punto**, **Input braille**, **Pressioni dei tasti braille**, **Tasti braille**, **Contrazioni UEB**, **Abbreviazioni**, **Correzione automatica**, **Suggerimenti di parole**, **Suggerimenti della parola successiva**, **Pronuncia suggerimento**, **Invio digita il suggerimento pronunciato**, **Lingua dell'elenco di parole**, **Lingue della tastiera**, **Elimina parole apprese**, **Pronuncia i caratteri delle password** e **Impostazioni della tastiera fisica di Android**. Queste impostazioni sono descritte in [](#keyboards).

Il gruppo **Ortografia** di **Digitazione** contiene **Controllo ortografico**, **Lingua del controllo ortografico** e **Scarica dizionario** o **Elimina dizionario**, per la tastiera SandFly, il controllo degli errori, la tastiera braille e la tastiera per la scrittura a mano, con o senza una tastiera fisica collegata. Queste impostazioni sono descritte in [](#keyboards-word-suggestions).
