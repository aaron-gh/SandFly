## Traduzione {#translation}

SandFly può tradurre l'ultima frase pronunciata, il testo di un campo di testo e, con la traduzione automatica, tutto ciò che legge e le notifiche in altre lingue. La traduzione avviene sul telefono oppure tramite un servizio di traduzione o un servizio AI a tua scelta. Le impostazioni si trovano in **Traduzione**.

### Traduci l'ultima frase pronunciata {#translation-last-phrase}

**Traduci l'ultima frase pronunciata** traduce l'ultima frase detta da SandFly e legge la traduzione. Se il focus è in un campo di testo, traduce il contenuto del campo, tranne nei campi password.

Il comando si trova nella categoria **Lettura** in **Comandi** e per impostazione predefinita non è associato a un gesto. Da lì puoi assegnarlo a un gesto o a un tasto. Consulta [](#commands).

1. Sposta il focus su un elemento o lascia che SandFly legga qualcosa.
2. Esegui **Traduci l'ultima frase pronunciata**.

SandFly legge la traduzione. Se il testo è già nella lingua di destinazione, SandFly dice «Già in» seguito dalla lingua. Con **Sul dispositivo (ML Kit)** e **Rileva lingua**, se il testo contiene lettere di due sistemi di scrittura, per esempio un testo in inglese il cui ruolo è annunciato in arabo, la lingua di partenza è quella del sistema di scrittura con più lettere nel testo. Se non c'è nulla da tradurre, SandFly dice «Niente da tradurre».

Se esegui di nuovo il comando subito dopo, SandFly traduce ancora il testo di partenza. In questo modo può applicare un cambio di lingua fatto nel frattempo. La traduzione resta memorizzata finché il testo o le impostazioni non cambiano, perciò ripetere il comando non invia nuovamente il testo al servizio.

La traduzione viene aggiunta alla cronologia vocale, quindi puoi usare i comandi per ripetere, scandire lettera per lettera e copiare l'ultima frase pronunciata. Il testo viene troncato a 5.000 caratteri.

### Traduci il testo che scrivi {#translation-text-field}

**Traduci campo di testo** sostituisce il testo del campo con il focus con la traduzione prodotta dal servizio di traduzione. Se hai selezionato del testo, viene tradotta solo la selezione. Il comando non è disponibile nei campi password.

Il comando si trova nella categoria **Modifica del testo** in **Comandi** e per impostazione predefinita non è associato a un gesto.

1. Scrivi in un campo di testo. Per tradurre solo una parte del testo, selezionala.
2. Esegui **Traduci campo di testo**.
3. Scegli la lingua dall'elenco. Le lingue già scelte in precedenza compaiono per prime.

SandFly legge la traduzione. Per ripristinare il testo originale, esegui di nuovo il comando prima di modificare il testo o di selezionarne una parte.

Per usare sempre la stessa lingua, sceglila in **Traduzione** > **Traduci i campi di testo in**. L'impostazione predefinita è **Chiedi ogni volta**. La lingua del testo viene rilevata automaticamente. Le impostazioni **Traduci da** e **Traduci in** non si applicano.

Se il testo supera i 5.000 caratteri, selezionane una parte per tradurla. Se il testo cambia mentre la traduzione è in corso, SandFly lascia il campo com'è.

### Scegli il servizio di traduzione {#translation-service}

1. Vai in **Traduzione** > **Servizio di traduzione**.
2. Scegli a cosa affidare la traduzione.

L'elenco contiene, nell'ordine:

- **Sul dispositivo (ML Kit)**, che traduce sul telefono usando le lingue scaricate. È l'opzione predefinita sui telefoni. Non è disponibile sugli smartwatch. Consulta [](#translation-on-device).
- I modelli dedicati alla traduzione, come **Hy-MT3 1.8B**, con le dimensioni e la memoria richiesta. Consulta [](#translation-on-device-model).
- I modelli scaricati di AI sul dispositivo, come **Gemma 4 E2B**. Consulta [](#translation-on-device-model).
- **Come in "Servizi di intelligenza artificiale"** usa ciò che è configurato in **Servizi di intelligenza artificiale**. Usa il modello locale quando **Usa l'AI sul dispositivo** è attivo, altrimenti il servizio AI in uso, come SandFly Pro, Gemini o Claude. È l'opzione predefinita sugli smartwatch. Consulta [](#descriptions-ai-services).
- I servizi AI configurati, come **Gemini** e **Claude**. Una volta scelto il servizio, scegli un modello. Puoi usare **Modello nelle impostazioni di** _nome del servizio_, scegliere dall'elenco del servizio o selezionare **Inserisci il nome del modello**. Per SandFly Pro non puoi scegliere il modello. Il servizio traduce anche quando **Usa l'AI sul dispositivo** è attivo.
- **Google Cloud Translation**, **DeepL** e **Microsoft Translator** richiedono la chiave API del servizio.
- **LibreTranslate** richiede l'indirizzo di un server LibreTranslate, per esempio `https://libretranslate.com` o un tuo server, e una chiave API se il server la richiede.

**Servizio di traduzione** mostra cosa traduce e, se hai scelto un modello per un servizio AI, anche quel modello. Quando scegli un servizio che richiede una chiave API o un indirizzo, SandFly te li chiede subito. Le impostazioni del servizio compaiono poi in una categoria dedicata nella schermata **Traduzione**, per esempio **Impostazioni di DeepL**:

- Nella voce per la chiave API, per esempio **Chiave API di DeepL**, incolla la chiave e seleziona **Salva**. **Ottieni una chiave** apre il sito del servizio, dove puoi crearne una. Per rimuoverla, svuota il campo e seleziona **Salva**.
- **Indirizzo**, per LibreTranslate, è l'indirizzo del server. Deve iniziare con `https://`.
- **Regione**, per Microsoft Translator, è la regione Azure della tua risorsa Translator, per esempio `westeurope`. Lascia il campo vuoto per una risorsa globale (**Globale**).

Se un servizio non è pronto, dopo il suo nome compare «non configurato». Se un servizio AI scelto direttamente perde la configurazione, compare «non impostato» e viene usato il servizio in **Servizi di intelligenza artificiale**. Il testo da tradurre viene inviato al servizio, tranne se usi **Sul dispositivo (ML Kit)**, un modello locale o **Come in "Servizi di intelligenza artificiale"** con l'AI sul dispositivo attiva. Le chiavi API restano sul telefono e sono escluse dalle impostazioni esportate.

### Modelli AI sul dispositivo per la traduzione {#translation-on-device-model}

Un modello scelto in **Servizio di traduzione** traduce sul telefono sia quando **Usa l'AI sul dispositivo** è attivo sia quando è disattivato, senza richiedere altri modelli dell'AI sul dispositivo. Viene usato per **Descrivi l'immagine** e altre richieste solo se è anche il modello scelto per l'AI sul dispositivo.

L'elenco mostra i modelli scaricati dell'AI sul dispositivo. Puoi scaricarli in **Servizi di intelligenza artificiale** > **AI sul dispositivo**. Consulta [](#descriptions-on-device-download). Se elimini il modello scelto, **Servizio di traduzione** torna a **Come in "Servizi di intelligenza artificiale"**.

**Hy-MT3 1.8B** (1,8 GB, sperimentale) è un modello di traduzione di Tencent per circa 100 lingue. Richiede circa 4 GB di memoria e compare nell'elenco se il telefono ha memoria sufficiente o se il modello è già scaricato. Quando lo scegli, SandFly lo scarica se necessario e ti chiede conferma prima di usare i dati mobili. **Servizio di traduzione** mostra l'avanzamento del download. Nel frattempo la traduzione usa **Come in "Servizi di intelligenza artificiale"**. Puoi eliminare il modello in **Servizi di intelligenza artificiale** > **AI sul dispositivo** > **Gestisci modelli**.

**Hy-MT3 1.8B** riceve solo la lingua di destinazione. Quando **Traduci da** è su **Rileva lingua** e in **Traduci il testo già nella lingua di destinazione in** è scelta una lingua, SandFly rileva la lingua del testo sul telefono, come con **Sul dispositivo (ML Kit)**, e traduce in quella seconda lingua il testo che è già nella lingua di destinazione. Se il testo supera i 1.500 caratteri, viene troncato ai primi 1.500.

In memoria può esserci un solo modello dell'AI sul dispositivo alla volta. Se i due modelli sono diversi, quando traduci SandFly scarica dalla memoria il modello dell'AI sul dispositivo e carica quello di traduzione. La richiesta successiva che usa il modello dell'AI sul dispositivo, come **Descrivi l'immagine**, scarica dalla memoria il modello di traduzione. Il modello caricato resta in memoria secondo l'impostazione **Mantieni caricati i modelli di riconoscimento**. Consulta [](#descriptions-model-settings).

### Scegli le lingue {#translation-languages}

- **Traduci da**. Scegli **Rileva lingua** (impostazione predefinita) o una lingua.
- **Traduci in**. Scegli **Lingua del dispositivo** (impostazione predefinita, con il nome della lingua tra parentesi) o una lingua.
- **Traduci il testo già nella lingua di destinazione in**. Scegli una seconda lingua per il testo che è già nella lingua di destinazione oppure **Non tradurre** (impostazione predefinita). Per esempio, una persona di lingua inglese che legge in tedesco e in inglese può scegliere il tedesco. Compare solo quando **Traduci da** è su **Rileva lingua**.
- **Inverti le lingue** scambia le lingue di **Traduci da** e **Traduci in**. SandFly annuncia la nuova coppia. Compare solo quando in **Traduci da** è scelta una lingua.

Con **Sul dispositivo (ML Kit)**, gli elenchi mostrano le lingue supportate dalla traduzione sul dispositivo. La lingua viene rilevata sul telefono. Il baschiro compare solo con **Google Cloud Translation**, **Microsoft Translator** e un **Servizio AI** che non sia un modello sul telefono. Al primo utilizzo SandFly può dire «Download del rilevamento della lingua in corso. Riprova tra un momento.»

### Lingue sul dispositivo {#translation-on-device}

Se **Sul dispositivo (ML Kit)** è il servizio di traduzione o il servizio di traduzione automatica, la categoria **Impostazioni di Sul dispositivo (ML Kit)** contiene queste voci:

- **Lingue sul dispositivo** elenca le lingue e indica quali sono già scaricate. Scegli una lingua da scaricare, circa 30 MB, o una già scaricata per eliminarla.
- **Scarica tutte le lingue** scarica una alla volta le lingue mancanti, dopo averne mostrato numero e dimensioni in una finestra di dialogo. Durante il download la voce indica quante lingue sono state scaricate. Se la schermata **Traduzione** è aperta, SandFly annuncia ogni quarto di avanzamento. I download proseguono quando esci dalla schermata. Seleziona di nuovo la voce per interromperli.
- **Scarica le lingue solo con Wi-Fi** (disattivato per impostazione predefinita) limita il download delle lingue alle connessioni Wi-Fi.

Quando serve una lingua che non è ancora scaricata, SandFly la scarica insieme all'inglese, che fa da lingua intermedia per le altre coppie di lingue. SandFly annuncia le lingue in corso di download.

### Traduzione automatica {#translation-automatic}

La categoria **Traduzione automatica** contiene queste impostazioni:

- **Traduzione automatica** (disattivata per impostazione predefinita) fa tradurre il testo in una lingua diversa da quella scelta in **Traduci in** prima che SandFly lo legga, comprese le notifiche.
- **Traduci le notifiche** (disattivato per impostazione predefinita) traduce solo le notifiche quando **Traduzione automatica** è disattivata.
- **Servizio di traduzione automatica** offre **Sul dispositivo (ML Kit)**, **Google Cloud Translation**, **DeepL**, **Microsoft Translator** e **LibreTranslate**. I modelli e i servizi AI sono esclusi. Per impostazione predefinita usa il servizio di traduzione, oppure **Sul dispositivo (ML Kit)** se è stato scelto un modello o un servizio AI.
- **Lingue non tradotte** contiene le lingue che SandFly legge così come sono, per esempio quelle che capisci. Per impostazione predefinita non ne è selezionata alcuna.

Le ultime due impostazioni sono disponibili quando **Traduzione automatica** o **Traduci le notifiche** è attivo.

Per attivare o disattivare la traduzione automatica senza aprire le impostazioni, usa il controllo di lettura **Traduzione automatica**. Per impostazione predefinita il controllo è disattivato. Puoi attivarlo in **Controlli di lettura**. Puoi anche usare il comando **Traduzione automatica**, nella categoria **Lettura** in **Comandi**. Per impostazione predefinita non è associato a un gesto. Consulta [](#commands).

#### Come funziona la traduzione automatica {#translation-automatic-details}

SandFly rileva sul telefono la lingua di ogni frase da leggere. Il testo viene letto così com'è e non viene inviato al servizio se è già nella lingua di destinazione o in una delle **Lingue non tradotte**. Inoltre, se in **Traduci da** hai scelto una lingua, SandFly legge così com'è qualsiasi testo in un'altra lingua. Il rilevamento esclude i testi con meno di tre lettere e quelli contrassegnati con una lingua da non tradurre, come i nomi dei tasti e le lettere dell'alfabeto fonetico.

SandFly riproduce subito i suoni e le vibrazioni associati a una frase e legge le parole quando la traduzione è pronta. Se la traduzione richiede più di 3 secondi o non riesce, legge il testo originale. SandFly conserva le traduzioni recenti, perciò se torni a un elemento non lo traduce di nuovo.

Con **Sul dispositivo (ML Kit)**, il download di una lingua mancante inizia non appena SandFly la identifica con certezza. Durante il download, SandFly legge il testo originale. Una volta completato, rilegge l'elemento tradotto se sei ancora su quell'elemento. Una notifica aspetta il download per un massimo di 30 secondi.

Le notifiche vengono tradotte prima di essere messe in coda, così mantengono il loro ordine. Una notifica letta con un profilo voce mantiene la voce di quel profilo. Le notifiche private sono escluse dalla traduzione e il loro testo resta sul dispositivo. Consulta [](#notifications).

### Come vengono lette le traduzioni {#translation-speech}

La categoria **Voce** contiene queste impostazioni:

- **Usa una voce della lingua di destinazione** (attiva per impostazione predefinita) contrassegna la traduzione con la sua lingua. SandFly cambia quindi voce come per gli altri testi in quella lingua, secondo le impostazioni delle lingue in **Voce**. Consulta [](#speech).
- **Pronuncia la lingua originale** (disattivata per impostazione predefinita) annuncia la lingua del testo originale prima della traduzione, per esempio «Da tedesco:».
- **Copia le traduzioni negli appunti** (disattivata per impostazione predefinita) copia ogni traduzione negli appunti.

### Messaggi di errore della traduzione {#translation-errors}

Se la traduzione non riesce, SandFly ne indica il motivo. Per esempio:

- Manca la chiave API o l'indirizzo di LibreTranslate. Esempio: «Inserisci la chiave API di DeepL nelle impostazioni Traduzione.»
- Il servizio ha rifiutato la chiave API o è stato raggiunto il suo limite di utilizzo.
- Impossibile raggiungere il servizio.
- Il servizio non supporta la lingua.
- «Lingua non rilevata».
- Il download delle lingue per la traduzione sul dispositivo è ancora in corso o non è riuscito.

Per gli altri errori, SandFly indica che il servizio non è riuscito a tradurre il testo e riporta il messaggio del servizio.
