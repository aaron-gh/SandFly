## Descrizioni di immagini e schermo {#descriptions}

SandFly può descrivere l'immagine con il focus, l'intero schermo e l'inquadratura della fotocamera posteriore, e rispondere a domande su ciò che vede. Le descrizioni possono provenire da:

- Un servizio AI, come Gemini, Claude o OpenAI, con la tua chiave API. Consulta [](#descriptions-ai-services).
- SandFly Pro, senza chiave API. Consulta [](#pro).
- Un modello che funziona sul telefono e non invia nulla in rete. Consulta [](#descriptions-on-device).

Il testo nelle immagini viene riconosciuto sul telefono senza bisogno di questi servizi o modelli.

Le impostazioni per le descrizioni si trovano in due schermate. **Descrizioni di immagini e schermo** attiva le descrizioni e apre **Riconoscimento dal vivo**. In **Servizi di intelligenza artificiale** scegli che cosa genera le descrizioni. Le descrizioni richiedono un telefono o un tablet e non sono disponibili su smartwatch e TV.

### Configurare le descrizioni di immagini e schermo {#descriptions-set-up}

1. Configura un servizio AI, SandFly Pro o AI sul dispositivo. Consulta [](#descriptions-set-up-service), [](#pro) o [](#descriptions-on-device-download).
2. Vai a **Descrizioni di immagini e schermo** e attiva **Descrizioni dettagliate delle immagini**.
3. Leggi nella finestra di dialogo che cosa viene inviato e a chi, poi scegli **Attiva**.

Se esegui **Descrivi l'immagine** mentre **Descrizioni dettagliate delle immagini** è disattivata, SandFly mostra la finestra **Vuoi ricevere descrizioni delle immagini dettagliate?**. **Attiva** abilita l'impostazione e descrive l'immagine. **No, grazie** lascia l'impostazione disattivata e SandFly legge soltanto il testo nell'immagine.

La prima volta che esegui **Descrivi la schermata**, SandFly mostra la finestra di dialogo **Descrizione della schermata** relativa allo screenshot inviato. Scegli **Attiva** per descrivere la schermata.

### Impostazioni delle descrizioni di immagini e schermo {#descriptions-settings}

**Descrizioni di immagini e schermo** ha queste impostazioni:

- **Descrizioni dettagliate delle immagini** (disattivata per impostazione predefinita): **Descrivi l'immagine** invia l'immagine con il focus al servizio AI per le descrizioni o la passa al modello sul dispositivo per una descrizione completa.
- **Servizio AI per le descrizioni**: il servizio e il modello usati per descrivere immagini e schermate, rispondere a domande e descrivere l'inquadratura con il riconoscimento dal vivo. Consulta [](#descriptions-service-per-use).
- **Salva descrizioni** (attiva per impostazione predefinita): conserva sul telefono le descrizioni ricevute da **Descrivi l'immagine** e **Descrivi la schermata**. Se richiedi di nuovo la descrizione della stessa immagine o schermata, ripropone quella salvata senza inviare una richiesta. Consulta [](#descriptions-describe-image).
- **Elimina descrizioni salvate**: cancella ogni descrizione salvata.
- **Descrizioni automatiche del testo nelle immagini**: SandFly legge il testo di un'immagine quando vi sposti il focus. Scegli **Tutte le immagini**, **Solo immagini senza etichette** (predefinito) o **Non descrivere le immagini**. Il testo viene riconosciuto sul telefono.
- **Sistema di scrittura per il riconoscimento del testo**: la scrittura che il riconoscimento del testo legge sul telefono per le lingue senza un modello di riconoscimento del testo. Puoi scegliere **Automatico** (predefinito), **Latino**, **Devanagari**, **Cinese**, **Giapponese** o **Coreano**. Consulta [](#descriptions-text-models).
- **Modelli di riconoscimento del testo**: scarica ed elimina i modelli per le lingue scritte in cirillico, arabo, ebraico, greco, thailandese e altri sistemi di scrittura. Consulta [](#descriptions-text-models). La voce non è disponibile sugli smartwatch.
- **Riconoscimento dal vivo**: apre la schermata omonima. Consulta [](#descriptions-live-recognition). Disponibile solo sui dispositivi con fotocamera.
- **Scatta una foto e descrivila** > **Guida all'inquadratura** (disattivato per impostazione predefinita) e **Accendi la torcia quando è buio** (disattivato per impostazione predefinita): consulta [](#descriptions-take-picture-framing). Solo su dispositivi con fotocamera.

### Modelli di riconoscimento del testo {#descriptions-text-models}

Il riconoscimento del testo sul telefono legge le scritture latina, cinese, giapponese, coreana e devanagari. Legge il cinese, il giapponese, il coreano o il devanagari se la lingua della voce o del telefono usa quella scrittura. Se usano tutte la scrittura latina, viene scelta la prima lingua di **Voce** > **Voci per lingua**, o di una tastiera attiva, che usa una di quelle quattro scritture, ad esempio il nepalese per il devanagari. Con ciascuna vengono lette anche le lettere latine. Per leggere una di queste scritture indipendentemente dalla lingua, selezionala in **Descrizioni di immagini e schermo** > **Sistema di scrittura per il riconoscimento del testo**. **Automatico** (predefinito) sceglie in base alle lingue. Per le altre scritture usa un modello per la lingua, da scaricare prima. Sono disponibili modelli per:

- Cirillico: russo, ucraino, bielorusso, bulgaro, serbo, macedone, kazako, kirghiso, tagico, mongolo, tartaro, uzbeko e azero in cirillico. Altre lingue scritte in cirillico usano il modello russo.
- Scrittura araba: arabo, persiano, urdu, pashto, sindhi e uiguro.
- Scrittura ebraica: ebraico e yiddish.
- Scritture dell'Asia meridionale e sud-orientale: bengalese, assamese, punjabi, gujarati, odia, tamil, telugu, kannada, malayalam, singalese, thailandese, lao, khmer, birmano, tibetano, dzongkha e dhivehi.
- Altre scritture: greco, armeno, georgiano, amarico, tigrino, siriaco, cherokee e inuktitut.

SandFly usa il modello della lingua della voce, o della prima lingua del telefono scritta in una di queste scritture, anche quando in **Sistema di scrittura per il riconoscimento del testo** hai scelto una scrittura specifica. Senza il modello, legge soltanto le lettere latine o la scrittura scelta nell'impostazione e annuncia una volta che il modello non è stato scaricato.

1. Vai a **Descrizioni di immagini e schermo** > **Modelli di riconoscimento del testo**.
2. Scegli la lingua. Sotto il nome trovi la dimensione del modello. Al primo download viene scaricato anche il modello per le lettere latine, così il testo viene riconosciuto in entrambe le scritture. Su rete dati compare prima una finestra di conferma con la dimensione.

Per interrompere il download, scegli di nuovo la lingua. Per eliminare un modello, scegli una lingua già scaricata, poi **Elimina**. Il modello per le lettere latine viene eliminato insieme all'ultima lingua.

I modelli provengono dal progetto Tesseract OCR e Tesseract li usa sul telefono. Il riconoscimento è più lento di quello delle altre scritture.

### Descrivere un'immagine {#descriptions-describe-image}

1. Sposta il focus su un'immagine.
2. Esegui **Descrivi l'immagine**. Si trova nel menu SandFly e puoi assegnarlo a un gesto o a un tasto. Consulta [](#descriptions-commands).

SandFly apre **Descrizione dell'immagine** con la descrizione e il testo trovato nell'immagine. Nella finestra puoi copiare o valutare la descrizione e fare domande sull'immagine. Consulta [](#descriptions-questions).

Quando non è possibile creare una descrizione dettagliata, SandFly legge il testo nell'immagine e spiega il motivo, ad esempio "Impossibile ottenere una descrizione dell'immagine più dettagliata" con il motivo oppure "Connettiti a Internet per una descrizione dell'immagine più dettagliata".

Per leggere la descrizione ad alta voce senza la finestra, esegui invece **Pronuncia la descrizione dell'immagine**.

Con un servizio AI o SandFly Pro, **Descrivi l'immagine**, **Pronuncia la descrizione dell'immagine**, **Descrivi la schermata** e **Pronuncia la descrizione della schermata** leggono la descrizione frase per frase man mano che arriva. La finestra si apre al primo testo e si riempie man mano. Alla fine vengono aggiunti il testo e le icone riconosciuti sul telefono. Uno scorrimento o un comando che interrompe il parlato ferma la lettura delle frasi rimanenti. La finestra riceve comunque la descrizione completa e SandFly la salva per intero. Le risposte alle domande, il riconoscimento dal vivo e l'AI sul dispositivo danno invece la risposta tutta insieme.

Con **Salva descrizioni** attiva, SandFly conserva ogni descrizione sul telefono. Quando esegui di nuovo **Descrivi l'immagine**, **Pronuncia la descrizione dell'immagine**, **Descrivi la schermata** o **Pronuncia la descrizione della schermata** sulla stessa immagine o schermata, SandFly mostra o pronuncia subito la descrizione salvata senza interpellare il servizio AI, SandFly Pro o il modello sul dispositivo. L'immagine è considerata la stessa se ogni pixel coincide. Se cambia la dimensione dell'immagine o se cambia una parte della schermata al di fuori della barra di stato e della barra di navigazione, viene creata una nuova descrizione. Una descrizione salvata viene riproposta soltanto se **Lingua delle risposte AI** corrisponde a quella con cui è stata creata.

Per ottenere una nuova descrizione, esegui di nuovo il comando entro 2 minuti. La nuova descrizione sostituisce quella salvata. SandFly ne conserva fino a 2.000 e, se il limite viene superato, elimina prima quelle meno usate. Le domande su un'immagine o sullo schermo vengono sempre inviate al servizio o al modello in uso.

### Descrivere lo schermo {#descriptions-describe-screen}

Esegui **Descrivi la schermata**. SandFly acquisisce una schermata, la invia al servizio scelto insieme agli elementi sullo schermo e apre **Descrizione della schermata**. Con l'AI sul dispositivo, l'elaborazione avviene sul telefono. Da qui puoi fare domande sullo schermo. Consulta [](#descriptions-questions).

Per leggere la descrizione ad alta voce senza la finestra, esegui invece **Pronuncia la descrizione della schermata**.

**Descrivi la schermata** è disponibile solo nelle lingue del telefono supportate. Non è possibile acquisire screenshot di finestre protette, come quelle di alcune app bancarie.

### Leggere il testo in un'immagine o sullo schermo {#descriptions-read-text}

**Leggi testo nell'immagine** legge il testo nell'elemento con il focus e **Leggi testo sullo schermo** legge quello dell'intero schermo. SandFly acquisisce una schermata, riconosce il testo sul telefono e lo legge dall'alto verso il basso. Per il testo in cirillico, arabo, ebraico, greco, thailandese e altre scritture serve il modello della lingua. Consulta [](#descriptions-text-models).

Il servizio AI per le descrizioni, SandFly Pro o il modello sul dispositivo trascrivono la schermata nei seguenti casi:

- Se il telefono non riconosce alcun testo.
- Come prima scelta, se la lingua della voce, di SandFly o del telefono usa una scrittura che il telefono non riconosce, ad esempio l'arabo se non hai scaricato il modello, oppure una scrittura per la quale non esiste un modello.

SandFly riproduce suoni di avanzamento finché non legge il testo. Invia l'immagine per **Leggi testo nell'immagine** o la schermata per **Leggi testo sullo schermo** solo dopo il tuo consenso. Attiva **Descrizioni dettagliate delle immagini** o scegli **Attiva** nella finestra **Descrizione della schermata**. Consulta [](#descriptions-set-up). Con l'AI sul dispositivo non viene inviato nulla in rete. Se non c'è testo o non è possibile trascriverlo, SandFly dice «Nessun testo trovato».

Entrambi i comandi richiedono Android 11 o versioni successive. Non è possibile acquisire screenshot di finestre protette, come quelle di alcune app bancarie.

### Leggere i sottotitoli {#descriptions-subtitles}

**Leggi sottotitoli** attiva o disattiva la lettura dei sottotitoli. Quando è attiva, SandFly acquisisce una schermata circa una volta al secondo, riconosce il testo del terzo inferiore dello schermo sul telefono e legge le righe che mancavano nell'acquisizione precedente. Tralascia il testo uguale o che differisce solo di poche lettere e le righe senza lettere, ad esempio il tempo di riproduzione di un video.

**Leggi sottotitoli nell'elemento selezionato** fa lo stesso per l'elemento con il focus, ad esempio un lettore video che non occupa l'intero schermo. Sposta prima il focus su quell'elemento.

SandFly dice "Lettura sottotitoli attivata" e "Lettura sottotitoli disattivata". La lettura dei sottotitoli si interrompe quando esegui nuovamente uno dei comandi, quando un'altra app viene in primo piano o quando lo schermo si spegne. Con **Traduzione automatica** attiva, i sottotitoli vengono tradotti. Vedi [](#translation-automatic).

Il testo viene riconosciuto come per **Leggi testo sullo schermo**, senza il servizio AI. Entrambi i comandi richiedono Android 11 o successivo. Nelle app che bloccano le acquisizioni, come alcune app di streaming, il testo non è disponibile. Da Android 14 SandFly dice «Questa app blocca gli screenshot, quindi i suoi sottotitoli non possono essere letti» quando inizi la lettura in una di queste app o quando una sua schermata passa in primo piano.

### Fare domande su un'immagine o sullo schermo {#descriptions-questions}

Le domande vanno allo stesso servizio AI o modello sul dispositivo della descrizione.

Nella finestra **Descrizione dell'immagine** o **Descrizione della schermata**:

- **Chiedi a voce** registra una domanda con il riconoscimento vocale scelto in **Digitazione** > **Dettatura**, la invia e legge la risposta. **Smetti di ascoltare** termina la registrazione. Consulta [](#typing).
- **Digita una domanda** apre un campo di testo. Digita la domanda e scegli **Chiedi**.

Ogni risposta rimane nella finestra, quindi puoi porre domande successive sulla stessa immagine o schermata.

Per chiedere senza prima aprire una descrizione, esegui **Chiedi informazioni sull'immagine** o **Chiedi informazioni sulla schermata**:

1. Per **Chiedi informazioni sull'immagine**, sposta il focus su un'immagine.
2. Esegui il comando. SandFly cattura uno screenshot dell'immagine o dello schermo e avvia la registrazione.
3. Di' la domanda. La registrazione si interrompe dopo una pausa nel parlato o quando esegui di nuovo il comando.

SandFly invia la domanda e legge la risposta. Se la registrazione non può iniziare, si apre un campo di testo. Digita la domanda e scegli **Chiedi**. Finché non acconsenti all'invio delle acquisizioni al servizio AI, questi comandi eseguono **Descrivi l'immagine** o **Descrivi la schermata**, con la relativa finestra di consenso.

### Comandi per le descrizioni {#descriptions-commands}

Questi comandi si trovano nella categoria **Descrizioni di immagini e schermo** in **Comandi**, dove puoi assegnarli a gesti e tasti e aggiungerli al menu SandFly. Consulta [](#commands).

- **Scatta una foto e descrivila**: scatta una foto con la fotocamera posteriore e la descrive. Consulta [](#descriptions-take-picture).
- **Descrivi l'immagine**, **Pronuncia la descrizione dell'immagine** e **Chiedi informazioni sull'immagine**: descrivono l'immagine con il focus in una finestra, ne pronunciano la descrizione o rispondono a una domanda vocale su di essa.
- **Descrivi la schermata**, **Pronuncia la descrizione della schermata** e **Chiedi informazioni sulla schermata**: lo stesso per tutto lo schermo.
- **Leggi testo nell'immagine** e **Leggi testo sullo schermo**: leggono il testo nell'elemento con il focus o sull'intero schermo. Consulta [](#descriptions-read-text).
- **Leggi sottotitoli** e **Leggi sottotitoli nell'elemento selezionato**: attivano o disattivano la lettura dei sottotitoli. Consulta [](#descriptions-subtitles).
- **Condividi immagine dell'elemento selezionato** e **Condividi screenshot**: acquisiscono l'elemento con il focus o l'intero schermo e aprono la schermata di condivisione di Android per inviare l'immagine a un'altra app. Richiedono Android 11 o successivo. Le finestre protette appaiono nere nell'immagine.
- **Salva screenshot dell'elemento selezionato**: salva uno screenshot dell'elemento con il focus come immagine PNG in Pictures/Screenshots, dove la galleria lo mostra insieme agli altri screenshot. SandFly dice «Screenshot salvato» oppure «Screenshot non riuscito». Richiede Android 11 o successivo. Da Android 14 in poi, invece di salvare l'immagine di una finestra protetta SandFly dice «Questa app blocca gli screenshot»; prima di Android 14 le finestre protette appaiono nere nell'immagine.
- **Segnala la risposta AI**: apre una segnalazione con l'ultimo testo fornito da un modello AI, ad esempio una descrizione o una risposta. Consulta [](#help).

Con SandFly Pro la categoria comprende anche i comandi di riconoscimento dello schermo, **Esplora schermata**, **Esplora immagine**, **Digita attività dell'agente AI**, **Crea uno script con SandFly Pro** e i comandi di controllo remoto. **Avvia o interrompi attività dell'agente AI** si trova nella categoria **SandFly**. Consulta [](#pro).

La categoria **Riconoscimento dal vivo** dispone di un comando per ciascuna modalità di riconoscimento dal vivo, come **Riconoscimento dal vivo: Scene** e **Interrompi il riconoscimento dal vivo**. Consulta [](#descriptions-live-recognition).

Per i gesti predefiniti e le scorciatoie da tastiera, consulta [](#appendix-gestures) e [](#appendix-keyboard-shortcuts).

#### Controllo di lettura Azioni AI {#descriptions-ai-actions}

Il controllo di lettura **Azioni AI** esegue **Descrivi la schermata**, **Pronuncia la descrizione della schermata**, **Chiedi informazioni sulla schermata**, **Descrivi l'immagine**, **Pronuncia la descrizione dell'immagine**, **Chiedi informazioni sull'immagine**, **Leggi testo nell'immagine**, **Leggi testo sullo schermo**, **Condividi immagine dell'elemento selezionato** e **Condividi screenshot**. Con SandFly Pro esegue anche **Esplora schermata**, **Esplora immagine**, **Avvia o interrompi attività dell'agente AI** e **Digita attività dell'agente AI**. Richiede Android 11 o successivo.

1. Scegli il controllo di lettura **Azioni AI**.
2. Scorri verso l'alto o verso il basso per scegliere un'azione.
3. Tocca due volte per eseguirla.

Il doppio tocco esegue l'azione annunciata dal controllo di lettura finché il focus resta sullo stesso elemento. **Azioni AI da includere**, in **Controlli di lettura**, imposta quali azioni propone il controllo. Per impostazione predefinita sono incluse tutte. Le azioni non disponibili vengono omesse. Per i controlli di lettura, consulta [](#commands).

### Scattare una foto e descriverla {#descriptions-take-picture}

**Scatta una foto e descrivila** apre una schermata che scatta una foto con la fotocamera posteriore e la descrive come fa **Descrivi l'immagine**, con la stessa finestra per le domande. È disponibile solo su dispositivi dotati di fotocamera.

1. Esegui **Scatta una foto e descrivila**. SandFly dice "Tieni fermo il telefono" e scatta la foto.
2. Leggi la descrizione e, se necessario, fai domande sull'immagine.
3. Per scattarne un'altra, scegli **Scatta un’altra foto**.

SandFly chiede l'autorizzazione alla fotocamera la prima volta.

#### Guida per l'inquadratura {#descriptions-take-picture-framing}

Con **Guida all'inquadratura** attiva in **Descrizioni di immagini e schermo** > **Scatta una foto e descrivila**, SandFly individua il testo nell'inquadratura prima di scattare e ti dice come spostare il telefono:

1. Esegui **Scatta una foto e descrivila**. SandFly dice «Inquadra il testo con la fotocamera».
2. Segui le indicazioni «Sposta a sinistra», «Sposta a destra», «Sposta in alto», «Sposta in basso», «Avvicina», «Allontana» o «Resta fermo». Alto e basso si riferiscono alla parte superiore e inferiore dello schermo. SandFly pronuncia un'indicazione appena cambia e comunque non più spesso di una volta ogni 1,5 secondi.
3. Quando il testo viene inquadrato e il telefono è rimasto fermo per circa un secondo, SandFly emette un suono e scatta la foto.

**Scatta foto** scatta la foto in qualsiasi momento. Se entro 5 secondi non trova testo, SandFly dice «Nessun testo trovato» una volta. In seguito scatta solo quando scegli **Scatta foto** o quando trova il testo e questo è inquadrato.

La casella **Guida all'inquadratura**, sotto il pulsante nella schermata per scattare e descrivere una foto, attiva o disattiva l'impostazione. Se la cambi prima dello scatto, la fotocamera si riavvia con o senza la guida e SandFly dice «Inquadra il testo con la fotocamera» o «Tieni fermo il telefono».

La guida usa il riconoscimento del testo sul telefono su pochi fotogrammi al secondo. L'eventuale invio avviene soltanto quando viene descritta l'immagine. La guida non rileva i bordi della pagina o il testo interamente fuori dall'inquadratura. Se il riconoscimento del testo non è disponibile, SandFly dice «Tieni fermo il telefono» e scatta come avviene senza la guida.

**Accendi la torcia quando è buio** funziona con **Guida all'inquadratura** attiva: quando il sensore di luminosità legge meno di 10 lux, SandFly accende la torcia. La torcia si spegne quando viene scattata la foto o si lascia lo schermo.

### Servizi di intelligenza artificiale {#descriptions-ai-services}

In **Servizi di intelligenza artificiale**, nelle impostazioni principali di SandFly, scegli che cosa descrive immagini e schermate e risponde alle domande. Lo stesso servizio è usato da Riconoscimento dal vivo, dalla traduzione con **Come in "Servizi di intelligenza artificiale"** e da altre funzioni che usano l'AI. Puoi scegliere un servizio diverso per le descrizioni e per la traduzione. Consulta [](#descriptions-service-per-use).

La schermata contiene:

- **Servizio AI**: il servizio in uso. Elenca solo i servizi configurati e **Nessuno**.
- Una voce per le impostazioni di ciascun servizio: **Impostazioni di SandFly Pro**, **Impostazioni di Gemini**, **Impostazioni di Claude**, **Impostazioni di OpenAI (ChatGPT)**, **Impostazioni di Mistral**, **Impostazioni di Groq**, **Impostazioni di OpenRouter**, **Impostazioni di Ollama Cloud**, **Impostazioni di Qwen**, **Impostazioni di Zhipu GLM**, **Impostazioni di Baichuan**, **Impostazioni di DeepSeek**, **Impostazioni di Kimi**, **Impostazioni di Hunyuan**, **Impostazioni di SiliconFlow** e **Impostazioni di Altro servizio**. La voce del servizio corrente indica **In uso**. La voce di un servizio ancora da configurare indica **Non impostato**. **Impostazioni di SandFly Pro** compare nelle versioni con SandFly Pro e apre la relativa schermata. Consulta [](#pro).
- **Lingua delle risposte AI**: la lingua delle descrizioni, delle risposte alle domande, dei risultati del riconoscimento dal vivo, delle risposte ai comandi vocali e dei messaggi dell'agente SandFly Pro. Puoi scegliere **Lingua del dispositivo** (predefinita, con il nome della lingua tra parentesi), **Lingua della domanda o del testo** o una lingua dall'elenco. Con **Lingua della domanda o del testo** viene usata la lingua della domanda, o per una descrizione senza domanda, quella del testo sullo schermo o nell'immagine. Se manca il testo, viene usata quella del dispositivo. Un modello sul dispositivo che non supporta la lingua risponde in inglese e il telefono traduce la risposta. La traduzione ha una propria lingua di destinazione. Consulta [](#translation).
- **AI sul dispositivo**: consulta [](#descriptions-on-device).
- **Mantieni caricati i modelli di riconoscimento** e **Server di download dei modelli**: consulta [](#descriptions-model-settings).

#### Configurare un servizio {#descriptions-set-up-service}

1. Vai in **Servizi di intelligenza artificiale** e apri le impostazioni di un servizio, ad esempio **Impostazioni di Claude**.
2. Per **Altro servizio**, scegli **Indirizzo** e inserisci l'indirizzo di un servizio con un'API di chat compatibile con OpenAI e input di immagini. L'indirizzo deve iniziare con `https://`.
3. Scegli la voce della chiave API, ad esempio **Chiave API di Claude**. Se il servizio offre chiavi, **Ottieni una chiave** apre il suo sito per crearne una. Ogni voce della chiave API accetta più chiavi, una per casella. **Incolla chiavi** aggiunge le chiavi presenti negli appunti, una per riga, ciascuna nella propria casella. Quando una chiave raggiunge il limite di utilizzo, SandFly usa la chiave successiva; una chiave che ha raggiunto il limite giornaliero viene usata di nuovo dopo la mezzanotte, ora del Pacifico. I limiti valgono per ogni progetto di un servizio, quindi le chiavi dello stesso progetto condividono un unico limite. I termini di alcuni servizi non consentono di usare più chiavi o account per superare i limiti. Scegli **Salva**.
4. Scegli la voce del modello, ad esempio **Modello Claude**. SandFly ottiene l'elenco dei modelli disponibili per la tua chiave. Scegli un modello o usa **Inserisci il nome del modello** e digitalo. Se non può ottenere l'elenco, SandFly indica il motivo e apre un campo per il nome del modello.

Il campo **Cerca modelli** sopra l'elenco, qui e in **Impostazioni di Gemini**, mostra solo i modelli il cui nome o ID contiene ogni parola digitata e SandFly dice quanti ne vengono trovati. **Automatico**, **Nessuno** e **Inserisci il nome del modello** vengono elencati solo quando il campo è vuoto.

L'elenco mostra solo i modelli che rispondono a richieste di chat e, se il servizio indica quali accettano immagini, solo quelli che le accettano. Sono esclusi i modelli di sintesi vocale, trascrizione, generazione di immagini, embedding e moderazione. Il modello in uso è sempre elencato. Per usare un modello assente dall'elenco, scegli **Inserisci il nome del modello**.

Un servizio è configurato quando ha un indirizzo, una chiave API e un modello. Se nessun altro servizio è in uso, SandFly lo usa appena lo configuri. Per rimuovere una chiave, svuota la sua casella e scegli **Salva**. Se il servizio in uso perde la chiave o il modello, SandFly passa al successivo servizio configurato o a **Nessuno**.

Le chiavi API rimangono nel telefono: le impostazioni esportate non le includono. Consulta [](#profiles).

#### Scegliere il servizio AI {#descriptions-choose-service}

1. Vai a **Servizi di intelligenza artificiale** > **Servizio AI**.
2. Scegli un servizio o **Nessuno** per disattivare le descrizioni AI.

Quando non è configurato alcun servizio, SandFly dice «Nessun servizio AI è impostato. Configurane uno nelle relative impostazioni di seguito».

Il controllo di lettura **Servizio AI**, disattivato per impostazione predefinita, modifica la stessa impostazione. Scorri verso l'alto o il basso per passare da un servizio configurato all'altro. SandFly ne pronuncia il nome. **Nessuno** e SandFly Pro senza licenza sono esclusi. Con meno di due servizi configurati, SandFly dice «Un solo servizio AI configurato» o «Nessun servizio AI configurato» e l'impostazione resta com'è. Aggiungi questo controllo in **Controlli di lettura**. Consulta [](#commands). I comandi **Servizio AI: valore successivo** e **Servizio AI: valore precedente**, in **Valori delle impostazioni**, fanno lo stesso senza selezionare il controllo.

#### Servizio AI per descrizioni e traduzione {#descriptions-service-per-use}

Le descrizioni e la traduzione possono utilizzare ciascuna un servizio diverso da quello in **Servizi di intelligenza artificiale** > **Servizio AI**, come Gemini per le descrizioni e DeepSeek per la traduzione:

1. Vai in **Descrizioni di immagini e schermo** > **Servizio AI per le descrizioni**. Per la traduzione scegli il servizio in **Traduzione** > **Servizio di traduzione**. Consulta [](#translation-service).
2. Scegli **Come in "Servizi di intelligenza artificiale"** (predefinito) o un servizio configurato.
3. Scegli il modello del servizio: **Modello nelle impostazioni di** seguito dal nome del servizio, un modello nel suo elenco, oppure **Inserisci il nome del modello**. SandFly Pro non offre una scelta del modello.

Se il servizio scelto perde la configurazione, dopo il nome del servizio compare «non impostato» e viene usato il servizio in **Servizi di intelligenza artificiale**. Con **Usa l'AI sul dispositivo** attiva, viene usato il modello sul dispositivo per le descrizioni e per la traduzione con **Come in "Servizi di intelligenza artificiale"**. Le altre funzioni, come i comandi vocali con AI, usano il servizio in **Servizi di intelligenza artificiale**. Il controllo di lettura **Servizio AI** modifica solo il servizio in **Servizi di intelligenza artificiale**.

#### Impostazioni di Gemini {#descriptions-gemini}

**Impostazioni di Gemini** ha tre elementi:

- **Chiave API Gemini**: la chiave di Google AI Studio. **Ottieni una chiave** apre la pagina per crearla.
- **Modello Gemini**: **Automatico** (predefinito) usa Gemini Flash e passa a **Modello Gemini di riserva** quando Flash è occupato. Puoi scegliere un altro modello dall'elenco fornito da Google per la tua chiave. SandFly passa al **Modello Gemini di riserva** quando quello scelto è occupato o impiega troppo tempo. L'elenco mostra solo i modelli Gemini che descrivono immagini e il modello in uso.
- **Modello Gemini di riserva**: **Automatico** (predefinito) usa Gemini Flash-Lite quando **Modello Gemini** è occupato, raggiunge un limite di utilizzo o impiega troppo tempo. Scegli **Nessuno** per usare solo **Modello Gemini**, oppure un altro modello dall'elenco fornito da Google per la tua chiave.

Nel livello gratuito dell'API Gemini, Google può conservare ciò che riceve e utilizzarlo per migliorare i propri prodotti.

#### Cosa viene inviato {#descriptions-privacy}

Le immagini, le acquisizioni dello schermo e le domande che invii vanno al servizio in uso. Prima del primo invio di un'immagine a un servizio, SandFly mostra una finestra con l'indirizzo, ad esempio api.anthropic.com. Si applicano i termini del servizio e la sua informativa sulla privacy. Con **Usa l'AI sul dispositivo** attiva, nulla viene inviato in rete.

### AI sul dispositivo {#descriptions-on-device}

L'AI sul dispositivo descrive immagini e schermate con un modello di visione sul telefono. Non occorre una chiave API e, dopo il download, nulla viene inviato in rete. Il modello è più lento di un servizio AI e consuma più batteria. Richiede un telefono con processore ARM a 64 bit e memoria sufficiente per il modello. Non è disponibile sugli smartwatch.

Con **Usa l'AI sul dispositivo** attiva, **Descrivi l'immagine**, **Descrivi la schermata**, le domande, il riconoscimento dal vivo e la traduzione con **Come in "Servizi di intelligenza artificiale"** usano il modello sul telefono al posto del servizio AI. Deve essere attiva anche **Descrizioni dettagliate delle immagini**. La traduzione può usare un altro modello scaricato anche se **Usa l'AI sul dispositivo** è disattivata. Consulta [](#translation-on-device-model).

#### Scaricare un modello {#descriptions-on-device-download}

1. Vai a **Servizi di intelligenza artificiale** > **AI sul dispositivo**.
2. Scegli **Modello**, poi un modello. L'elenco mostra per ognuno la dimensione, la memoria necessaria e una breve nota, con le indicazioni **scaricato** o **sperimentale** ove applicabili. Elenca solo i modelli per i quali il telefono ha memoria sufficiente e quelli già scaricati.
3. Scegli **Scarica modello**, che mostra la dimensione del download. Se usi la rete dati, SandFly chiede conferma.
4. Terminato il download, attiva **Usa l'AI sul dispositivo**.

**Gemma 4 E2B** è il modello consigliato e quello predefinito sui telefoni con memoria sufficiente. Su altri telefoni l'impostazione predefinita è il modello più grande adatto. I modelli sperimentali potrebbero non funzionare bene.

I modelli che traducono solo, come **Hy-MT3 1.8B**, non sono in questo elenco. Sceglili in **Traduzione** > **Servizio di traduzione**. Consulta [](#translation-on-device-model).

**LFM3-VL 2B** sostituisce **LFM2.5-VL 1.6B** e **LFM2.5-VL 3B** nell'elenco. Se avevi scelto uno di questi, **Modello** mostra **LFM3-VL 2B** e quello della serie LFM2.5-VL scaricato continua a descrivere le immagini finché non scarichi **LFM3-VL 2B**. A quel punto SandFly elimina il modello LFM2.5-VL. **LFM3-VL 2B** richiede circa 6 GB di memoria. Su un telefono con meno memoria, **LFM2.5-VL 1.6B**, se scaricato, resta in uso finché non lo elimini in **Gestisci modelli**. In sua assenza, il valore predefinito è il modello più grande che entra in memoria, ad esempio **Qwen2-VL 2B** su un telefono con 4 GB e **LLaVA-OneVision 0.5B** con 3 GB.

**LFM2.5-VL 450M** (0,4 GB) rimane nella lista come modello più piccolo accanto a **LFM3-VL 2B**. Il download di **LFM3-VL 2B** non lo elimina.

Alcuni modelli supportano solo alcune lingue. Ad esempio, i modelli **SmolVLM2** supportano solo l'inglese e **LFM3-VL 2B** non supporta l'olandese. Se il modello non supporta la lingua del telefono e l'hai scaricata in **Traduzione** > **Lingue sul dispositivo**, SandFly traduce sul telefono le domande in inglese e le risposte nella lingua del telefono per **Descrivi l'immagine**, **Descrivi la schermata**, le domande e il riconoscimento dal vivo. Senza la lingua scaricata, domande e risposte vengono scambiate con il modello senza traduzione. Consulta [](#translation-on-device).

Durante il download la voce mostra l'avanzamento e il tempo rimanente. SandFly annuncia l'avanzamento a ogni quarto e dice «Modello scaricato» al termine. Anche una notifica mostra l'avanzamento. Tocca la voce per interrompere il download. Quando lo riavvii, riprende da dove si era fermato. SandFly verifica il file e lo elimina se non corrisponde al modello.

Per utilizzare un file che hai scaricato tu stesso, scegli **Usa un file del modello dalla memoria** e scegli un file Gemma 4 `.litertlm`. SandFly dice "Modello installato" o che il file non è un modello supportato.

#### Impostazioni AI sul dispositivo {#descriptions-on-device-settings}

- **Usa l'AI sul dispositivo** (disattivata per impostazione predefinita): descrive con il modello sul telefono. È disponibile dopo aver scaricato un modello.
- **Modello**: il modello da utilizzare.
- **Scarica modello**: scarica il modello scelto. Visualizzato finché non viene scaricato.
- **Gestisci modelli**: elenca i modelli scaricati e i download non completati, con lo spazio di archiviazione utilizzato. Scegline uno ed **Elimina** per liberare spazio di archiviazione.
- **Usa un file del modello dalla memoria**: installa un file modello dalla memoria.
- **Tempo limite per le risposte**: quanto tempo SandFly attende una risposta, da 1 a 10 minuti. Il valore predefinito è 3 minuti. **Descrivi la schermata** impiega più tempo di **Descrivi l'immagine**.
- **Descrizioni della schermata più brevi** (disattivato per impostazione predefinita): **Descrivi la schermata** richiede meno dettagli, quindi la risposta arriva prima.
- **Processore**: **CPU**, **GPU** o **NPU**. Compare soltanto sui telefoni in cui il modello può usare la GPU o la NPU. Con **NPU**, SandFly usa il modello creato per quella NPU e **Modello** non è modificabile.

Mentre il modello si carica e funziona, SandFly riproduce un suono che si ripete. Puoi disattivare questi suoni in **Suono e vibrazione** > **Singoli suoni e vibrazioni**. Vedi [](#sound).

#### Memoria {#descriptions-on-device-memory}

Il modello viene caricato alla prima richiesta e viene eseguito in un processo proprio. Prima di caricarlo SandFly controlla la memoria libera e, se non basta, annuncia «Memoria libera insufficiente» e il nome del modello. SandFly annuncia anche se Android chiude il modello per mancanza di memoria. In entrambi i casi chiudi alcune app o scegli un modello più piccolo.

**Ignora limiti di memoria dell'AI sul dispositivo**, in **Impostazioni sviluppatore**, elenca tutti i modelli, ti consente di scegliere qualsiasi modello scaricato e di caricarlo senza verificare la memoria libera.

### Impostazioni del modello {#descriptions-model-settings}

Queste due impostazioni si trovano in **Servizi di intelligenza artificiale** e in **Digitazione** > **Dettatura** e si applicano ai modelli AI sul dispositivo e ai modelli di dettatura di riconoscimento vocale:

- **Mantieni caricati i modelli di riconoscimento**: quanto tempo i modelli rimangono in memoria dopo l'uso: **Scarica dopo l’uso** (predefinito), **5 minuti**, **15 minuti**, **30 minuti** o **Fino all'arresto di SandFly**. Il modello AI sul dispositivo rimane sempre caricato per almeno 2 minuti dopo una richiesta. Con **Fino all'arresto di SandFly**, il modello AI sul dispositivo viene caricato all'avvio di SandFly.
- **Server di download dei modelli**: **Hugging Face** (impostazione predefinita) o **hf-mirror.com**, per i luoghi in cui non è possibile raggiungere Hugging Face.

### Riconoscimento dal vivo {#descriptions-live-recognition}

La schermata **Riconoscimento dal vivo** descrive ciò che inquadra la fotocamera posteriore. Aprila in **Descrizioni di immagini e schermo** > **Riconoscimento dal vivo**, oppure con il controllo di lettura o i comandi di **Riconoscimento dal vivo**. La funzione non è disponibile su dispositivi senza fotocamera, smartwatch o TV.

Puoi attivare e disattivare ciascuna modalità separatamente con la sua casella di controllo:

- **Scene**: descrive ciò che inquadra la fotocamera.
- **Testo**: legge il testo nell'inquadratura. Il testo viene riconosciuto sul telefono.
- **Indica e leggi**: legge il testo che indichi con un dito nell'inquadratura. Scegli **Leggi sopra la punta del dito** (predefinito) o **Leggi sotto la punta del dito**.
- **Rilevamento persone**: descrive le persone nell'inquadratura.
- **Rilevamento porte**: descrive le porte nell'inquadratura.
- **Chiedi**: risponde a una domanda o richiesta per ogni nuova inquadratura, ad esempio «La luce è accesa?» o «Dimmi quando vedi il cartello della fermata dell'autobus». Consulta [](#descriptions-live-recognition-ask).
- **Rilevamento colori**: nomina i colori al centro dell'inquadratura, ad esempio «Blu scuro», «Grigio chiaro» o «Rosso e bianco». Dice «Colori misti» se nessun colore occupa un'area sufficiente. Pronuncia un colore quando cambia e resta stabile per circa mezzo secondo. La distinzione tra chiaro e scuro dipende dall'illuminazione e dall'esposizione automatica. I colori sono riconosciuti sul telefono.
- **Livello di luce**: legge il livello di luce dal sensore di luce: **Buio**, **Luce debole**, **Luce normale**, **Luce intensa** o **Luce molto intensa**. Non utilizza la fotocamera.
- **Tono del livello di luce**: riproduce un tono continuo la cui tonalità aumenta con la luminosità dell'inquadratura della fotocamera posteriore, da 200 Hz al buio a 1600 Hz alla luce del sole. Il tono viene riprodotto al volume dei suoni SandFly e si interrompe quando la modalità viene disattivata o lo schermo viene lasciato.

La riga di stato dice **Fotocamera attiva** o **Fotocamera disattivata**. SandFly richiede l'autorizzazione della fotocamera la prima volta che una modalità ne ha bisogno.

Sui dispositivi con flash, dopo le modalità compaiono due caselle di controllo. Consulta [](#descriptions-live-recognition-torch).

Le descrizioni possono essere errate. Non fare affidamento su di loro per spostarsi in sicurezza. Le persone e le porte sono descritte solo dall'immagine, senza distanze.

#### Usare il riconoscimento dal vivo {#descriptions-live-recognition-use}

1. Scegli il controllo di lettura **Riconoscimento dal vivo**. Richiede Android 11 o versioni successive.
2. Scorri verso l'alto o il basso per scegliere una modalità. SandFly dice quale modalità è selezionata e se è attiva.
3. Tocca due volte per attivarla o disattivarla. Se la schermata **Riconoscimento dal vivo** è chiusa, si apre.

Quando la schermata è aperta:

- Tocco con due dita: interrompe il parlato e legge il risultato successivo.
- Sfregamento con due dita, con un movimento rapido di andata e ritorno: disattiva tutte le modalità e chiude la schermata.

I risultati vengono letti con la voce di SandFly anche mentre viene riprodotto altro audio. Solo **Detta domanda** usa il microfono. La fotocamera si spegne quando esci dalla schermata, blocchi il telefono, metti SandFly in pausa o disattivi tutte le modalità.

#### Torcia {#descriptions-live-recognition-torch}

La schermata del riconoscimento dal vivo contiene due caselle di controllo per la torcia posteriore, disponibili solo sui dispositivi con flash.

- **Torcia**: accende o spegne la torcia mentre la fotocamera è attiva. Con la fotocamera spenta non puoi selezionarla. La torcia resta come l'hai impostata finché non spegni la fotocamera o attivi **Livello di luce** o **Tono del livello di luce**.
- **Accendi la torcia quando è buio** (disattivata per impostazione predefinita): mentre la fotocamera è attiva, SandFly accende la torcia sotto i 10 lux e la spegne quando il sensore di luce rileva 50 lux. SandFly annuncia «Torcia accesa» o «Torcia spenta». Usando **Torcia** manualmente sospendi l'automatismo finché non spegni la fotocamera. La torcia non si accende da sola con **Livello di luce** o **Tono del livello di luce** attivi, perché ne altererebbe la misurazione. Se attivi una di queste modalità, la torcia si spegne.

La torcia si spegne insieme alla fotocamera quando lasci la schermata, blocchi il telefono, metti in pausa o fermi SandFly, o disattivi tutte le modalità che usano la fotocamera.

#### Chiedere informazioni sull'inquadratura {#descriptions-live-recognition-ask}

Con **Chiedi** attiva, sotto la voce compare un campo **Domanda** con due pulsanti:

- **Imposta domanda**: usa come domanda il testo nel campo. Il tasto di conferma della tastiera fa lo stesso.
- **Detta domanda**: registra la domanda con la dettatura di SandFly, che si ferma dopo una pausa nel parlato, e la imposta. **Interrompi dettatura** ferma la registrazione. SandFly chiede l'autorizzazione per il microfono la prima volta.

SandFly invia la domanda con ogni immagine della fotocamera, alla stessa frequenza di **Scene**, e legge la risposta. Non ripete la stessa risposta per 30 secondi e non legge nulla se l'inquadratura non permette di rispondere. I risultati non vengono letti durante la registrazione della domanda. Una nuova domanda si applica subito e resta impostata finché non la cambi, anche dopo aver chiuso la schermata. Per rimuoverla, svuota il campo e scegli **Imposta domanda**.

Quando attivi **Chiedi**, SandFly pronuncia la domanda o **Nessuna domanda impostata**. Senza una domanda, **Chiedi** non invia nulla.

#### Che cosa descrive l'inquadratura {#descriptions-live-recognition-ai}

**Scene**, **Indica e leggi**, **Rilevamento persone**, **Rilevamento porte** e **Chiedi** usano lo stesso servizio o modello di **Descrivi l'immagine**:

- Con **Usa l'AI sul dispositivo** attiva, il modello sul telefono. Niente lascia il telefono.
- Altrimenti usano il servizio AI in uso, come SandFly Pro o Claude, che riceve un'immagine dalla fotocamera ogni pochi secondi.
- Se il servizio AI è Gemini, usano l'API Gemini Live, che riceve un'immagine dalla fotocamera ogni pochi secondi. SandFly legge il testo della risposta.

Prima dell'invio della prima immagine, SandFly mostra **Inviare immagini della fotocamera a Gemini?** o, per un altro servizio, **Inviare immagini della fotocamera a** con l'indirizzo del servizio, ad esempio api.anthropic.com. Scegli **Invia immagini**. Se la chiave API viene rifiutata, il limite di utilizzo è esaurito o si verificano errori ripetuti, SandFly disattiva le modalità che usano l'AI e lo annuncia.

### Messaggi di errore {#descriptions-errors}

Se una descrizione o una risposta non riesce, SandFly indica il motivo, ad esempio:

- Il servizio non ha accettato la chiave API. Controlla la chiave in **Servizi di intelligenza artificiale**.
- È stato raggiunto il limite di utilizzo del servizio o della chiave API.
- Il servizio è occupato o ha impiegato troppo tempo per rispondere.
- Non c'è connessione internet.
- «Nessun servizio AI è in uso. Configurane uno o scegline uno nelle impostazioni Servizi di intelligenza artificiale».

Per gli altri errori, SandFly dice il codice di errore e la prima frase del messaggio del servizio, in inglese.
