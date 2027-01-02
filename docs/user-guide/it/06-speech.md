## Voce {#speech}

La schermata **Voce** nelle impostazioni di SandFly permette di scegliere motore vocale, voce, velocità, tono e volume, profili vocali, lingue, pronuncia e cosa interrompe la voce. Contiene i gruppi **Voce**, **Lingue**, **Pronuncia**, **Interruzione della voce** e **Altre app**.

Nella schermata **Uscita audio** puoi scegliere dove riprodurre la voce, a quale volume, l'attenuazione automatica audio e **Audio a bassa latenza**. Consulta [](#sound). Nella schermata **Preferenze di lettura** puoi impostare cosa dice SandFly su ciascun elemento, per esempio i suggerimenti d'uso, la punteggiatura e le emoji. Consulta [](#verbosity).

### Scegli un motore vocale {#speech-engine}

SandFly usa una propria impostazione per il motore vocale, indipendente dal motore predefinito di Android.

1. Vai in **Voce** > **Motore di sintesi vocale**.
2. Scegli un motore installato oppure **Predefinito del sistema** per usare il motore impostato in Android.

**Lingua** e **Voce**, sotto **Motore di sintesi vocale**, impostano la lingua e la voce di **Predefinito di SandFly**:

- **Lingua**: **Predefinita** o una delle lingue del motore.
- **Voce**: **Predefinita** o una delle voci del motore nella lingua scelta. Se scegli una voce con **Lingua** su **Predefinita**, anche **Lingua** passa alla lingua della voce.

Entrambi gli elenchi mostrano «Caricamento» mentre SandFly avvia il motore per elencarne le lingue e le voci. Quando scegli un altro motore, entrambe le impostazioni tornano su **Predefinita**. Se entrambe sono su **Predefinita**, SandFly parla nella lingua impostata per il motore in Android oppure in quella di sistema. Per un testo in un'altra lingua SandFly cambia comunque lingua e usa la voce eventualmente assegnata in **Voci per lingua**. Consulta [](#speech-voices-by-language).

**Voce** > **Impostazioni di sintesi vocale del sistema** apre le impostazioni della sintesi vocale di Android, da cui puoi installare voci e impostare il motore predefinito del sistema. Questa voce è assente sui televisori.

Con il controllo di lettura **Motore vocale**, scorri verso l'alto o verso il basso per passare da un motore installato all'altro. Il controllo cambia il motore di **Predefinito di SandFly** e riporta **Lingua** e **Voce** su **Predefinita**, quindi è indisponibile mentre usi un profilo vocale. Per impostazione predefinita è assente dai controlli di lettura. Per aggiungerlo, vai in **Controlli di lettura**. Consulta [](#commands).

Alcuni motori riproducono l'audio direttamente, per esempio quelli che inoltrano il testo ad altri motori. SandFly li riconosce e ne riproduce la voce nel modo consueto, senza usare **Audio a bassa latenza**. Auto TTS, Smart TTS ed Easy Voice parlano sempre nel modo consueto.

### Cambia velocità, tono e volume della voce {#speech-rate}

I cursori nel gruppo **Voce** regolano la voce di **Predefinito di SandFly**. Sono disponibili solo mentre SandFly è attivo.

- **Velocità del parlato**: da 10% a 600%. Il valore predefinito è 100%.
- **Tono della voce**: da 20% a 200%. Il valore predefinito è 100%.
- **Volume voce**: da 1 a 100. Il valore predefinito è 100.

**Incremento della velocità del parlato**, sotto **Velocità del parlato**, stabilisce di quanto varia la velocità a ogni regolazione con i cursori **Velocità del parlato** di questa schermata e dei profili vocali, con il controllo di lettura **Velocità del parlato** e con i comandi per la velocità del parlato. **10% della velocità**, l'opzione predefinita, varia la velocità in uso di un decimo. **1%**, **2%**, **5%**, **10%** e **20%** passano al multiplo successivo dell'incremento scelto, per esempio da 133% a 135% con **5%**.

**Accelerazione della voce**, sotto **Incremento della velocità del parlato**, moltiplica la velocità del parlato per un fattore da 1,25 a 6, mantenendo lo stesso tono. L'impostazione è su **Disattivato** per impostazione predefinita. Con **Uscita audio** > **Audio a bassa latenza** attivo, SandFly accelera l'audio del motore mentre lo riproduce, fino a 6 volte la velocità del motore. Quando la voce viene riprodotta nel modo consueto, per esempio durante una chiamata, quando è in uso il microfono o con **Audio a bassa latenza** disattivato, SandFly invia al motore la velocità del parlato moltiplicata per il fattore di accelerazione, fino al limite del motore: 400% per il motore vocale di Google e 600% per gli altri.

Da Android 11 in poi, quando **Predefinito di SandFly** usa il motore vocale di Google, **Mantieni il modello vocale più recente di Google** chiede a Google di sintetizzare fino al doppio della velocità normale e con il tono normale. SandFly applica durante la riproduzione la velocità e il tono selezionati. L'interruttore è disattivato per impostazione predefinita, quindi Google riceve direttamente la velocità e il tono selezionati. Quando l'interruttore è attivo, SandFly riproduce la voce di Google anche con **Audio a bassa latenza** disattivato.

**Reimposta impostazioni del parlato**, sotto **Volume voce**, dopo la tua conferma riporta velocità, tono e volume al 100%, disattiva **Accelerazione della voce** e imposta la voce in uso su **Predefinito di SandFly**. Mantiene i profili vocali, le voci per lingua, il motore vocale, la lingua e la voce.

Mentre usi un profilo vocale, la voce **Profili vocali** mostra «In uso:» e il nome del profilo, e i cursori di questa schermata non ne modificano la resa. In quel caso, le modifiche alla velocità o al tono tramite comandi o controlli di lettura si applicano al profilo in uso. Consulta [](#speech-voice-profiles).

Puoi regolare la voce anche senza aprire le impostazioni:

- Con il controllo di lettura **Velocità del parlato**, presente per impostazione predefinita, scorri verso l'alto o verso il basso per cambiare la velocità.
- Usa i comandi **Aumenta la velocità del parlato**, **Diminuisci la velocità del parlato**, **Aumenta tono voce** e **Diminuisci tono voce**, disponibili per gesti, scorciatoie da tastiera e menu.
- Usa i comandi **Aumenta volume lettura vocale**, **Abbassa volume lettura vocale** e **Reimposta velocità del parlato e tono della voce** nella categoria **Voce**, che hanno scorciatoie da tastiera predefinite. Consulta [](#appendix-keyboard-shortcuts).

Per riprodurre la voce al volume di accessibilità, multimediale, della suoneria o delle chiamate, consulta [](#sound-speech-volume). Per cambiare il volume della voce con i tasti del volume, consulta [](#buttons-speech-volume).

### Voce prima del primo sblocco {#speech-before-first-unlock}

Dopo l'avvio del dispositivo, finché non lo sblocchi per la prima volta, Android esegue soltanto i motori vocali che supportano l'avvio diretto, come quello fornito con il dispositivo. Se **Motore di sintesi vocale** è impostato su un motore che non lo supporta, SandFly usa un altro motore installato fino al primo sblocco.

**Voce** > **Prima del primo sblocco** configura la voce usata fino al primo sblocco:

- **Motore di sintesi vocale**: uno dei motori che possono funzionare prima del primo sblocco.
- **Velocità del parlato**: da 10% a 600%.
- **Tono della voce**: da 20% a 200%.
- **Volume voce**: da 1% a 100%.

La prima opzione di ciascuna impostazione è **Come** seguito dal nome dell'impostazione nella schermata **Voce**, per esempio **Come Velocità del parlato**. È l'opzione predefinita e usa l'impostazione della schermata **Voce** o del profilo vocale in uso. Le altre opzioni prevalgono su quelle del profilo in uso. Gli effetti vocali sono gli stessi di dopo il primo sblocco.

Quando sblocchi il dispositivo, SandFly torna al motore, alla velocità, al tono e al volume abituali. I comandi e i controlli di lettura per velocità e tono modificano le impostazioni abituali.

### Ripeti più lentamente l'ultima frase {#speech-repeat-slower}

Il comando **Ripeti più lentamente l'ultima frase pronunciata**, nella categoria **Lettura**, ripete una volta l'ultima frase pronunciata, più lentamente e con la stessa voce. La velocità del parlato resta invariata, quindi l'elemento successivo viene letto alla velocità abituale.

**Voce** > **Ripeti più lentamente di** imposta la riduzione di velocità: 5%, 10%, 15%, 20%, 25%, 30%, 40% o 50%. Il valore predefinito è 15%.

Per usare il comando, assegnalo a un gesto o a una scorciatoia da tastiera, oppure aggiungilo a un menu. Consulta [](#commands).

### Velocità del parlato per lo spelling {#speech-spelling-rate}

**Voce** > **Velocità del parlato per lo spelling**, nel gruppo **Voce**, imposta la velocità di **Fai lo spelling dell'ultima frase pronunciata** e **Fai lo spelling del campo password** come percentuale della velocità del parlato: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150% o 200%. Il valore predefinito è 100%. La lettura per carattere mantiene la sua velocità.

### Profili vocali {#speech-voice-profiles}

Un profilo vocale è un insieme di impostazioni della voce che puoi attivare tutte insieme: motore vocale, lingua, voce, volume, velocità, tono, effetti vocali e **Invia il testo lungo una frase alla volta**. Per esempio, un profilo può usare un altro motore per leggere testi lunghi, mentre **Predefinito di SandFly** mantiene una voce veloce.

**Predefinito di SandFly** compare sempre nell'elenco e usa le impostazioni della schermata **Voce**. Mentre usi un profilo, tutta la voce usa il motore e la voce del profilo. SandFly quindi mantiene la lingua e la variante regionale, salvo per le lingue che hanno una propria voce in **Voci per lingua**. Consulta [](#speech-voices-by-language).

I profili vocali vengono usati anche per emoji, numeri e lingue. Consulta [](#speech-emoji), [](#speech-numbers) e [](#speech-voices-by-language).

#### Aggiungi un profilo vocale {#speech-add-voice-profile}

1. Vai in **Voce** > **Profili vocali**.
2. Scegli **Aggiungi profilo vocale**.
3. Inserisci un nome o lascia vuoto il campo per usare il nome suggerito, per esempio «Profilo vocale 1». Scegli **OK**.

SandFly apre le impostazioni del nuovo profilo. Il nuovo profilo parte con il volume, la velocità, il tono, gli effetti vocali e l'impostazione **Invia il testo lungo una frase alla volta** di **Predefinito di SandFly**, e ne riprende la lingua e la voce se usa lo stesso motore.

#### Impostazioni di un profilo vocale {#speech-voice-profile-settings}

Per modificare un profilo, vai in **Voce** > **Profili vocali** e scegli il profilo.

- **Nome**: rinomina il profilo.
- **Motore di sintesi vocale**: il motore del profilo. Un motore che non è più installato compare con l'indicazione «non installato».
- **Lingua** e **Voce**: funzionano come nella schermata **Voce**, per questo profilo.
- **Volume voce**, **Velocità del parlato**, **Accelerazione della voce** e **Tono della voce**: funzionano come nella schermata **Voce**, per questo profilo.
- **Riproduci esempio**: legge una frase di esempio con il motore, la voce, il volume, la velocità, il tono e gli effetti vocali impostati qui. La legge nella lingua del profilo se SandFly dispone della frase in quella lingua. «Esempio non riprodotto» indica che il motore non si è avviato o ha restituito un errore.
- **Effetti vocali**: gli effetti vocali di questo profilo. Consulta [](#voice-effects). La voce è assente sugli smartwatch.
- **Invia il testo lungo una frase alla volta**: funziona come nella schermata **Voce**, per questo profilo. Consulta [](#speech-pronunciation).
- **Mantieni il modello vocale più recente di Google**: funziona come nella schermata **Voce**, per questo profilo. Compare quando il profilo usa il motore vocale di Google, da Android 11 in poi. È disattivato per impostazione predefinita.
- **Mantieni avviato il motore**: mantiene in esecuzione il motore del profilo mentre è in uso un altro motore e lo schermo è acceso. Puoi così passare al profilo senza attendere l'avvio del motore. Ogni motore mantenuto in esecuzione ha un processo proprio. È disattivato per impostazione predefinita.
- **Sposta su** e **Sposta giù**: disponibili solo sugli smartwatch. Sui telefoni sposti i profili nell'elenco.
- **Elimina il profilo vocale**: elimina il profilo dopo la tua conferma.

#### Cambia profilo vocale {#speech-switch-voice-profile}

- In **Voce** > **Profili vocali** > **Profilo vocale in uso**, scegli **Predefinito di SandFly** o un profilo.
- Con il controllo di lettura **Profilo vocale**, scorri verso l'alto o verso il basso per passare tra **Predefinito di SandFly** e i profili, nell'ordine della schermata **Profili vocali**. Il controllo è assente dall'elenco predefinito. Per aggiungerlo, vai in **Controlli di lettura**.
- Usa i comandi **Scegli il profilo vocale**, **Profilo vocale successivo** e **Profilo vocale precedente**, nella categoria **Voce**.
- Dopo aver creato un profilo, nella categoria **Profili vocali** compare un comando **Usa il profilo vocale** per **Predefinito di SandFly** e uno per ogni profilo. Puoi usarli con gesti, scorciatoie da tastiera e menu.

Puoi anche aggiungere una voce **Profilo vocale** al menu SandFly. Consulta [](#commands).

#### Ordina, rinomina ed elimina i profili vocali {#speech-manage-voice-profiles}

Nella schermata **Profili vocali**:

- Per spostare un profilo, toccalo e tienilo premuto, poi trascinalo verso l'alto o il basso. Puoi anche usare le azioni **Sposta su** e **Sposta giù**. SandFly annuncia sopra o sotto quale profilo lo ha spostato.
- Per rinominare o eliminare un profilo, usa le azioni **Rinomina** e **Elimina**, oppure tocca e tieni premuto il profilo per aprire un menu che le contiene.

**Mantieni avviato il motore del profilo vocale precedente**, nella schermata **Profili vocali**, mantiene in esecuzione il motore del profilo usato prima di quello attuale finché lo schermo è acceso, così quando torni al profilo non devi attendere l'avvio del motore. L'impostazione è disattivata per impostazione predefinita.

### Voce e velocità delle emoji {#speech-emoji}

Due impostazioni nel gruppo **Voce** cambiano come vengono pronunciate le emoji:

- **Voce delle emoji**: **Come la voce**, l'opzione predefinita, o un profilo vocale con cui pronunciare le emoji.
- **Velocità del parlato delle emoji**: la velocità di lettura delle emoji in percentuale rispetto alla velocità del parlato, da 50% a 300%. Il valore predefinito è 100%.

Si applicano sia quando il motore vocale legge le emoji sia quando SandFly le sostituisce con i loro nomi. In **Preferenze di lettura** > **Emoji** puoi scegliere se leggere le emoji e come farlo. Consulta [](#verbosity-emoji).

### Voce per i numeri {#speech-numbers}

**Voce** > **Voce dei numeri** imposta un profilo vocale per i numeri scritti in cifre occidentali, come «2», «2:30», «1,000.5», «10-20» o «2 PM», nei testi letti con un'altra voce, per esempio testo in bengalese o hindi con una voce propria in **Voci per lingua**. **Come la voce**, l'opzione predefinita, legge i numeri con la voce del testo circostante.

Se scegli un profilo vocale, ogni numero in un testo letto con un'altra voce viene pronunciato separatamente con la voce del profilo. I numeri nei testi letti con la voce del profilo restano nel testo. Un numero comprende la punteggiatura tra le cifre (`:` `.` `,` `-` `/`), un eventuale `+` iniziale, un eventuale `%` finale e AM o PM dopo le cifre. Le cifre che fanno parte di una parola, come «mp3», sono trattate come parte della parola. Consulta [](#speech-voices-by-language).

### Voce per il feedback dei comandi e la modifica del testo {#speech-command-feedback}

**Voce** > **Voce per il feedback dei comandi e la modifica del testo** imposta la voce che annuncia l'esito di un comando o di una modifica al testo. Si applica alle risposte dei comandi, per esempio ora e data, livello della batteria, stato e titolo della finestra, e al risultato di copia, taglia e incolla. Comandi vocali, domande e risposte dell'IA e voce delle macro mantengono le proprie impostazioni. **La voce di SandFly**, l'opzione predefinita, legge questi annunci come di consueto. Scegliendo un profilo vocale, li ascolti con la voce del profilo. Consulta [](#speech-voice-profiles).

Valgono le stesse impostazioni della voce ordinaria, fra cui la disattivazione o il silenziamento della voce, i filtri vocali, le riscritture degli script, il dizionario di pronuncia e la cronologia vocale. **Ripeti l'ultima frase pronunciata** ripete anche questi testi. Un tocco, un gesto o un tasto che interrompe la voce di SandFly interrompe anche questa voce, limitatamente a ciò che sta leggendo. Se il profilo sta leggendo una notifica, il testo viene pronunciato dalla voce di SandFly e la notifica prosegue. I comandi per copiare, incollare o selezionare il testo lasciano proseguire una notifica letta da un profilo vocale, mentre altri gesti e scorciatoie la interrompono.

**Leggi il feedback dei comandi durante il parlato di SandFly** è disponibile quando scegli un profilo vocale. Se è disattivata, il feedback aspetta il suo turno nella coda della voce di SandFly. Se è attivata, il feedback viene letto subito, sovrapponendosi a quanto SandFly sta dicendo. È disattivata per impostazione predefinita.

**Metti in coda il feedback dei comandi** stabilisce cosa accade se esegui un comando mentre viene ancora letta la risposta di un altro, per esempio se chiedi ora e data e poi il livello della batteria. Se è attiva, come avviene per impostazione predefinita, la nuova risposta aspetta che termini quella precedente. Se è disattivata, la sostituisce e senti subito l'ultima risposta. Viene sostituita soltanto la risposta del comando. La voce e le notifiche circostanti proseguono. L'impostazione vale per la voce di SandFly e per un profilo vocale, anche quando **Leggi il feedback dei comandi durante il parlato di SandFly** è attivo. In questo caso, la nuova risposta interrompe quella precedente nel profilo e la voce di SandFly prosegue. Vale anche quando la nuova risposta è letta dalla voce di SandFly, per esempio se il profilo sta leggendo una notifica. Per le notifiche c'è un'impostazione propria, **Notifiche** > **Quando viene letta un'altra notifica**.

Se il motore del profilo vocale non si avvia entro 2 secondi, SandFly legge il testo con la propria voce. Se **Leggi il feedback dei comandi durante il parlato di SandFly** è attivo, il testo viene omesso.

### Voce per i messaggi a comparsa {#speech-popups}

**Voce** > **Voce per i messaggi popup** imposta la voce che legge i messaggi a comparsa, brevi avvisi mostrati sullo schermo per pochi secondi da Android e dalle app, come «Premi di nuovo Indietro per uscire». **La voce di SandFly**, l'opzione predefinita, li legge come di consueto. Scegliendo un profilo vocale, li ascolti con la voce del profilo. Consulta [](#speech-voice-profiles).

Funziona come **Voce per il feedback dei comandi e la modifica del testo**. Si applicano la disattivazione o il silenziamento della voce, il filtro vocale, il dizionario e la cronologia vocale. Un tocco o un gesto che interrompe la voce di SandFly interrompe anche questa voce, e le notifiche lette con lo stesso profilo proseguono.

**Leggi i messaggi popup durante il parlato di SandFly** è disponibile quando scegli un profilo vocale. Se è disattivata, il messaggio aspetta nella coda della voce di SandFly dopo ciò che SandFly sta dicendo e ciò che è già in coda. Ciò che segue attende la fine del messaggio. Se è attivata, il messaggio aspetta comunque il suo turno, ma la sua voce si sovrappone a ciò che segue, che viene letto subito. È disattivata per impostazione predefinita.

**Metti in coda i messaggi popup** stabilisce cosa accade se arriva un messaggio a comparsa mentre ne viene letto un altro. Se è attiva, come avviene per impostazione predefinita, il nuovo messaggio aspetta che termini il precedente. Se è disattivata, lo sostituisce. Con **Leggi i messaggi popup durante il parlato di SandFly** attivo, la voce interrompe il vecchio messaggio anche quando quello nuovo viene letto dalla voce di SandFly. Vengono sostituiti solo i messaggi a comparsa.

### Voce per l'eco della tastiera {#speech-keyboard-echo}

**Voce** > **Voce per l'eco della tastiera** imposta la voce che legge ciò che digiti ed elimini con la tastiera sullo schermo, la tastiera fisica, la tastiera braille, la tastiera per la scrittura a mano o il display braille. **La voce di SandFly**, l'opzione predefinita, lo legge come di consueto. Scegliendo un profilo vocale, lo ascolti con la voce del profilo. Consulta [](#speech-voice-profiles). Per scegliere cosa viene letto durante la digitazione, vai in **Digitazione** > **Eco tastiera**. Consulta [](#typing-keyboard-echo).

Il tasto successivo interrompe la voce. Se il profilo sta leggendo una notifica, il testo viene letto dalla voce di SandFly.

### Effetti vocali {#voice-effects}

**Voce** > **Effetti vocali** configura un equalizzatore a 11 bande e gli effetti di compressione per **Predefinito di SandFly**. **Effetti vocali** nella schermata di un profilo vocale li configura per quel profilo. Un nuovo profilo riprende gli effetti vocali di **Predefinito di SandFly**, compresi gli effetti separati di ciascuna uscita e dispositivo Bluetooth. Gli effetti vocali sono indisponibili sugli smartwatch.

La schermata **Effetti vocali** contiene queste voci:

- **Usa effetti vocali**: attiva o disattiva l'equalizzatore e gli effetti mantenendone le impostazioni. È attivo per impostazione predefinita.
- **Uscita**: **Tutte le uscite**, **Altoparlante del telefono**, **Cuffie cablate**, **Bluetooth**, poi ogni dispositivo Bluetooth per nome, compresi quelli attualmente connessi e quelli con effetti memorizzati. Le impostazioni sottostanti si riferiscono all'uscita o al dispositivo scelto. L'uscita e il dispositivo che riproducono la voce sono contrassegnati come «in uso». La schermata si apre sul dispositivo o sull'uscita in uso se ha effetti separati, oppure su **Tutte le uscite**.
- **Effetti separati per questa uscita**: compare per ogni opzione eccetto **Tutte le uscite**. Se lo attivi, l'uscita o il dispositivo usa un proprio preset, effetti e bande, inizialmente uguali a quelli usati prima. Se lo disattivi, un'uscita usa quelli di **Tutte le uscite** e un dispositivo Bluetooth quelli di **Bluetooth**. Le impostazioni proprie vengono conservate. È disattivato per impostazione predefinita.
- **Preset**: **Piatto**, **Chiarezza**, **Potenziamento bassi**, **Riduzione bassi**, **Potenziamento alti**, **Riduzione alti**, **Caldo**, **Riduci asprezza**, **Riduci sibilanti**, **Altoparlante piccolo** o **Bassi profondi**, poi i preset che hai salvato. Un preset imposta bande ed effetti. Inizialmente le bande sono piatte e gli effetti disattivati. Se modifichi una banda o un effetto, **Preset** passa a **Personalizzato**.
- **Salva come preset**: salva le bande e gli effetti in un preset con un nome. I preset salvati sono elencati per **Predefinito di SandFly** e per ogni profilo vocale. Puoi salvare fino a 50 preset.
- **Preset salvati**: elenca i preset salvati, seguiti da **Importa da file**. Scegli un preset per **Rinomina**, **Elimina** o **Esporta in file**, che salva il preset in un file. **Importa da file** aggiunge come preset salvato le bande e gli effetti di un file salvato con **Esporta in file**, con un nome che inizialmente è quello del file. Gli effetti vocali impostati con un preset restano in uso anche se lo elimini.
- **Esporta in file**: salva in un file le bande e gli effetti dell'uscita o del dispositivo scelto, da usare su un altro telefono o con un'altra voce.
- **Importa da file**: sostituisce le bande e gli effetti dell'uscita o del dispositivo scelto con quelli di un file salvato con **Esporta in file**. **Usa effetti vocali** ed **Effetti separati per questa uscita** non cambiano.
- **Compressione dei bassi**, **Compressione della voce** e **Compressione degli acuti**: **Disattivato**, **Basso**, **Medio** o **Alto**. Ciascuna comprime la voce nella propria gamma, rispettivamente sotto 200 Hz, da 200 Hz a 4 kHz e sopra 4 kHz, e aumenta il livello per rendere più udibili le parti più deboli. **Bassi profondi** usa **Compressione dei bassi** su **Medio**.
- **Equalizzatore**: un cursore per ogni banda: 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz e 16 kHz, ognuno da -12 dB a +12 dB.

Quando una banda viene amplificata o un effetto è attivo, un limitatore evita che il segnale vocale vada in saturazione.

**Altoparlante del telefono** include l'auricolare interno. **Cuffie cablate** include gli auricolari e le cuffie USB. **Bluetooth** include gli altoparlanti e gli apparecchi acustici Bluetooth. SandFly distingue i dispositivi Bluetooth per nome, quindi due dispositivi con lo stesso nome condividono gli effetti e un dispositivo rinominato parte senza effetti propri. Il dispositivo compare mentre è connesso e resta nell'elenco dopo che attivi **Effetti separati per questa uscita** per quel dispositivo. SandFly conserva gli effetti di un massimo di 50 dispositivi per voce. Oltre tale limite rimuove il dispositivo con gli effetti modificati meno di recente, dando la precedenza a quelli senza effetti separati. Altre uscite, per esempio HDMI e la trasmissione a un altro dispositivo, usano gli effetti di **Tutte le uscite**. SandFly controlla l'uscita quando ne colleghi o scolleghi una e, all'inizio della riproduzione vocale, al massimo una volta ogni 2 secondi. Dopo un cambio nel selettore delle uscite audio di Android, la prima riproduzione vocale può ancora avere gli effetti dell'uscita precedente.

Gli effetti vocali si applicano alla voce riprodotta da SandFly con **Uscita audio** > **Audio a bassa latenza**. Con **Audio a bassa latenza** disattivato, si applicano come effetto audio da Android 9 in poi sui dispositivi che lo supportano. Altrimenti la voce **Effetti vocali** mostra «Richiede **Uscita audio** > **Audio a bassa latenza**». I motori che inoltrano il testo ad altri motori applicano gli effetti solo se inoltrano anche la sessione audio. Consulta [](#sound).

Il controllo di lettura **Effetti vocali** attiva o disattiva gli effetti vocali della voce in uso. Ogni banda dell'equalizzatore ha un controllo di lettura, per esempio **Equalizzatore 1 kHz**. Scorri verso l'alto o verso il basso per variare la banda di 1 dB. I controlli delle bande modificano le bande del dispositivo Bluetooth o dell'uscita in uso se hanno effetti separati. Negli altri casi modificano le bande di **Tutte le uscite**. Questi controlli sono assenti dall'elenco predefinito. Per aggiungerli, vai in **Controlli di lettura**. Il comando **Usa effetti vocali**, nella categoria **Voce**, attiva o disattiva gli effetti vocali.

### Lingue {#speech-languages}

Quando un'app contrassegna il testo come scritto in un'altra lingua, SandFly passa alla voce di quella lingua. Il gruppo **Lingue** imposta come avviene il passaggio:

- **Cambia lingua automaticamente**: passa alla voce di un'altra lingua per il testo in quella lingua. È attivo per impostazione predefinita.
- **Cambia dialetto automaticamente**: passa a un'altra variante regionale della lingua della voce, per esempio all'inglese britannico per un testo contrassegnato come inglese britannico quando la voce parla inglese statunitense. È attivo per impostazione predefinita.
- **Voci per lingua**: le lingue che leggi, ciascuna con una voce. Consulta [](#speech-voices-by-language).
- **Identifica le lingue dalle parole**: distingue dalle parole le lingue scritte nello stesso sistema di scrittura nei testi che le app non contrassegnano. È disattivato per impostazione predefinita.

Se disattivi un cambio, SandFly legge il testo con la voce in uso, senza fare pause prima e dopo.

SandFly trova in background la voce del motore per ogni lingua e la conserva per i successivi avvii di SandFly, finché il motore vocale non viene aggiornato. All'avvio del motore, SandFly trova le voci per le lingue in **Voci per lingua**, per le lingue del dispositivo e per quelle delle tastiere abilitate, e ricontrolla quelle già memorizzate. Per le altre lingue trova la voce la prima volta che legge un testo in quella lingua. Fino a quando non trova la voce, operazione che può richiedere alcuni secondi, e per le lingue per cui il motore non dispone di una voce, SandFly legge il testo con la voce in uso.

Con **Cambia lingua automaticamente** attivo, SandFly riconosce anche la lingua del testo che le app non contrassegnano, in base al sistema di scrittura, per esempio lettere arabe o greche in un testo inglese, e alle lettere che appartengono a una sola delle tue lingue. Se per un'app è impostata una lingua propria, SandFly legge il testo non contrassegnato nella lingua dell'app, salvo se ne riconosce un'altra nel testo. Se il sistema di scrittura del testo non corrisponde alla lingua indicata dall'app, per esempio testo cirillico contrassegnato come inglese, SandFly rileva la lingua come per un testo non contrassegnato. Per un testo in un sistema di scrittura che nessuna delle tue lingue usa, SandFly sceglie la lingua a cui appartengono le lettere, per esempio l'ucraino nel caso di cirillico con є, ї o ґ. In mancanza di lettere distintive sceglie la lingua più comunemente scritta con quel sistema, per esempio il russo per il cirillico. **Identifica le lingue dalle parole** usa il riconoscimento della lingua sul dispositivo per porzioni di testo di almeno 12 lettere. Se le parole non vengono riconosciute come appartenenti a una delle tue lingue, SandFly legge la porzione nella lingua che usa quelle lettere distintive, se è l'unica a usarle.

I comandi **Cambia lingua automaticamente** e **Identifica le lingue dalle parole**, nella categoria **Voce**, attivano o disattivano queste impostazioni.

#### Voci per lingua {#speech-voices-by-language}

**Voce** > **Voci per lingua** elenca le lingue che aggiungi. Ogni lingua viene letta con **Predefinito di SandFly**, usando la voce del motore per quella lingua, oppure con un profilo vocale. Usa un profilo quando il motore predefinito ha una voce per la lingua che preferisci evitare.

Per aggiungere una lingua:

1. Vai in **Voce** > **Voci per lingua**.
2. Scegli **Aggiungi lingua**. SandFly elenca le lingue di tutti i motori installati.
3. Scegli la lingua. SandFly la aggiunge con **Predefinito di SandFly**.
4. Per usare un profilo vocale, scegli la lingua nell'elenco e poi il profilo.

Per rimuovere una lingua, sceglila e poi scegli **Rimuovi lingua**.

Quando almeno due lingue dell'elenco, oppure una lingua dell'elenco e quella della voce, condividono un sistema di scrittura, per esempio inglese e francese nell'alfabeto latino, la schermata mostra un elenco per quel sistema, per esempio **Scrittura latino**. L'elenco imposta la lingua dei testi in quel sistema di scrittura quando SandFly non riesce a identificarla in altro modo.

#### Cambia la lingua parlata {#speech-spoken-language}

Il controllo di lettura **Lingua parlata** e il comando **Cambia lingua parlata** cambiano la lingua della voce predefinita di SandFly. Quando usi un profilo vocale, il profilo stabilisce la lingua e il controllo di lettura non ha un valore. Se installi una lingua nel motore mentre SandFly è in esecuzione, la trovi dalla seconda volta in cui usi il controllo di lettura o il comando, trascorso almeno un minuto dall'installazione. Il controllo è assente dall'elenco predefinito.

### Pronuncia {#speech-pronunciation}

Il gruppo **Pronuncia** contiene queste impostazioni:

- **Usa variazioni tono**: legge il testo eliminato con un tono più basso, senza dire «eliminato» dopo averlo letto. È attiva per impostazione predefinita.
- **Leggi le lettere in modo fonetico durante la revisione**: si applica alle lettere che attraversi o selezioni per carattere e ai testi di cui fai lo spelling.
- **Leggi le lettere in modo fonetico durante la digitazione**: si applica ai tasti della tastiera e alle lettere che digiti o elimini.
- **Invia il testo lungo una frase alla volta**: per motori vocali che impiegano tempo a fermarsi, come Gryphon, così con uno scorrimento puoi interrompere subito la lettura di un testo lungo. Molti motori fanno una pausa più lunga tra frasi inviate separatamente. Se il tuo motore si ferma rapidamente, lascia l'impostazione disattivata come da impostazione predefinita.
- **Leggi gli a capo come spazi**: legge il testo senza fare pause alle interruzioni di riga. È disattivata per impostazione predefinita.
- **Usa dizionario vocale**, **Dizionario vocale** e **Dizionario dei simboli**: consulta [](#speech-dictionary).

Le due impostazioni di pronuncia fonetica offrono quattro opzioni ciascuna:

- **Disattivato**: SandFly pronuncia soltanto la lettera.
- **Dopo la lettera, con pausa, come “h, hotel”**: è l'opzione predefinita. Quando ti sposti per carattere, la parola viene pronunciata dopo una breve pausa. Se avanzi prima che finisca la pausa, la parola viene saltata.
- **Dopo la lettera, senza pausa, come “h hotel”**.
- **Invece della lettera, come "hotel"**.

Le parole fonetiche sono nella lingua scelta con il selettore della lingua oppure nella lingua di sistema. Se per una lettera non c'è una parola in quella lingua, viene usata una parola nella lingua in cui la lettera è pronunciata, per esempio il giapponese per i kana. Le parole fonetiche sono disponibili solo in alcune lingue.

### Dizionario vocale {#speech-dictionary}

**Voce** > **Dizionario vocale** cambia il modo in cui il testo viene pronunciato da qualsiasi voce. Puoi far pronunciare una parola come un'altra o leggere un simbolo come uno spazio. Le voci si applicano in ordine, ciascuna al testo risultante dalla precedente. Si applicano anche nelle impostazioni di SandFly. Le schermate dei dizionari vocale, dei simboli e braille e le relative finestre di dialogo vengono lette come sono scritte.

Per aggiungere una voce:

1. Vai in **Voce** > **Dizionario vocale**.
2. Scegli **Aggiungi una sostituzione**.
3. In **Testo**, inserisci il testo da trovare. In **Pronuncia come**, inserisci cosa dire al suo posto. Lascia **Pronuncia come** vuoto per omettere il testo.
4. Per applicare la voce a una sola app, scegli **App: Tutte le app**, quindi scegli l'app.
5. In **Motore di sintesi vocale: Tutti i motori**, scegli **Tutti i motori** o il motore a cui si applica la voce.
6. Scegli **Solo parole intere**, attivo per impostazione predefinita, per trovare solo parole intere, e **Espressione regolare** per trovare il testo corrispondente a un'espressione regolare. Consulta [](#speech-regular-expressions).
7. Scegli **OK**.

La schermata elenca **Tutte le app**, poi le app che hanno voci, per nome e con il numero di voci. Scegline una per aprire le relative voci. **Aggiungi una sostituzione** in quella schermata aggiunge una voce per l'app o per **Tutte le app**.

**Tutte le app** e ogni app hanno le azioni di accessibilità **Elimina**, che dopo una conferma elimina le loro voci, ed **Esporta in file**, che salva solo le loro voci. **Tutte le app** ha anche **Importa da file**. Dopo **Elimina** su un'app, il focus passa all'app successiva, o a quella precedente se era l'ultima.

Scegli una voce per accedere a **Modifica**, **Scegli un'app** e **Rimuovi**. **Scegli un'app** applica la voce a una sola app oppure a **Tutte le app**. Una voce per una sola app si applica quando l'ultima finestra mostrata appartiene a quell'app. Le voci si applicano nell'ordine in cui sono state aggiunte, indipendentemente dall'app.

Una voce per un singolo motore di sintesi vocale si applica solo al testo pronunciato da quel motore. Può essere il motore di SandFly, quello a cui SandFly passa se un motore non funziona o quello di un profilo vocale che legge il testo, per esempio un profilo scelto in **Voce per il feedback dei comandi e la modifica del testo**, **Voce delle emoji** o **Voci per lingua**. Per quel motore, la voce sostituisce le voci di **Tutti i motori** che cercano lo stesso testo. Le voci per un singolo motore si applicano dopo quelle per tutti i motori.

**Importa da file** ed **Esporta in file** caricano e salvano le voci in un file, insieme all'app e al motore di sintesi vocale di ciascuna voce. Consulta [](#api-item-files).

**Ignora i segni diacritici e le forme delle lettere arabe**, disattivato per impostazione predefinita, fa sì che le voci senza **Espressione regolare** trovino il testo arabo senza i segni diacritici (tashkeel) e il tatweel, con أ, إ, آ e ٱ trattate come ا, e ى come ي. Una sola voce copre così tutti i modi in cui la parola è scritta, come أحمد, احمد e أَحْمَد. I segni diacritici dell'ultima lettera di una corrispondenza vengono sostituiti insieme alla corrispondenza; il testo circostante conserva i propri segni diacritici. L'impostazione si trova nella schermata **Dizionario vocale** quando SandFly o il dispositivo sono in arabo, o quando una voce contiene testo arabo.

Per leggere il testo senza applicare le voci del dizionario, per esempio per ascoltare come il motore vocale pronuncia una parola, disattiva **Voce** > **Usa dizionario vocale**. SandFly conserva le voci. Il comando **Attiva o disattiva dizionario vocale**, nella categoria **Voce**, attiva o disattiva l'impostazione e dice «Dizionario vocale attivato» o «Dizionario vocale disattivato». Il dizionario dei simboli continua ad applicarsi anche quando il dizionario vocale è disattivato.

Il dizionario braille, per i display braille, si trova nelle impostazioni del braille. Consulta [](#braille).

#### Espressioni regolari {#speech-regular-expressions}

Con **Espressione regolare** attivo, il testo da trovare nel dizionario vocale e nel dizionario braille è un'espressione regolare. Lo stesso vale per il testo dell'elemento nei passaggi e nelle verifiche delle macro con **Espressione regolare** attivo. SandFly usa le espressioni regolari di Java, come le app Android.

| Espressione | Corrispondenza |
| --- | --- |
| `.` | Un carattere qualsiasi. |
| `*` | Il carattere o il gruppo precedente, ripetuto zero o più volte. |
| `+` | Il carattere o il gruppo precedente, ripetuto una o più volte. |
| `?` | Il carattere o il gruppo precedente, presente una volta o assente. |
| `{2,4}` | Il carattere o il gruppo precedente, ripetuto da 2 a 4 volte. |
| `[abc]` | Uno dei caratteri tra parentesi quadre. `[a-z]` indica un intervallo. |
| `[^abc]` | Un carattere che non si trova tra le parentesi quadre. |
| `\d` | Una cifra. |
| `\s` | Uno spazio, una tabulazione o un’interruzione di riga. |
| `\w` | Una lettera, una cifra o un trattino basso, in qualsiasi lingua. |
| `\b` | L'inizio o la fine di una parola. |
| `^` and `$` | L'inizio e la fine del testo. |
| `(` and `)` | Un gruppo: `(ha)+` corrisponde a «ha», «haha» e «hahaha». |

Una barra verticale trova una corrispondenza con ciò che sta da una parte o dall'altra: `cat|dog` corrisponde a «cat» o «dog» e `(Send|OK)` trova una delle due parole all'interno di un'espressione più lunga. Per trovare letteralmente uno dei caratteri `.*+?^$|()[]{}\`, anteponi una barra rovesciata: `\.` corrisponde a un punto e `\?` a un punto interrogativo.

Nei dizionari vocale e braille, un'espressione regolare distingue le maiuscole e le minuscole che digiti. Per ignorare la differenza, anteponi `(?i)`: `(?i)wifi` corrisponde a «wifi», «WiFi» e «WIFI», anche in altri alfabeti. Le voci senza **Espressione regolare** ignorano sempre la differenza tra maiuscole e minuscole, come le macro.

Per cercare parole intere con un'espressione regolare, aggiungi `\b` all'inizio e alla fine al posto di **Solo parole intere**: `\bcat\b` corrisponde a «cat» ed esclude «category».

In **Pronuncia come**, `$1` rappresenta il testo trovato dal primo gruppo, `$2` quello del secondo e `$0` l'intera corrispondenza. Per far pronunciare il simbolo del dollaro, digita `\$`. Per la barra rovesciata, digita `\\`. Una voce la cui sostituzione richiama un gruppo assente dall'espressione lascia il testo invariato.

Esempi per il dizionario vocale:

- `(?i)\bwi-?fi\b`, pronunciato come `Wi-Fi`: «wifi», «WiFi» e «wi-fi» si pronunciano allo stesso modo.
- `(\d+)%`, pronunciato come `$1 percent`: «50%» viene pronunciato «50 percent».
- `(\d+):(\d\d)`, pronunciato come `$1 hours $2`: «10:30» viene pronunciato «10 hours 30».
- `!{2,}`, pronunciato come `!`: «!!!» viene pronunciato come un solo punto esclamativo.
- `\b\d{6,}\b`, pronunciato come `number`: i numeri di almeno 6 cifre vengono pronunciati «number».

In una macro, **Tocca elemento** con il testo dell'elemento `^(Send|Submit)$` e **Espressione regolare** attivato tocca un elemento il cui testo intero è «Send» o «Submit», indipendentemente da maiuscole e minuscole.

Una voce del dizionario modifica tutte le corrispondenze nel testo. La ricerca tramite espressioni regolari si applica a testi di massimo 5.000 caratteri. Un testo più lungo può essere, per esempio, un'intera pagina letta di seguito. Le macro cercano nei primi 1.000 caratteri di ogni testo. SandFly rifiuta, nelle voci del dizionario, nei file importati e nelle macro, le espressioni che ripetono un gruppo contenente una ripetizione o una barra verticale, per esempio `(a+)+`.

#### Dizionario dei simboli {#speech-symbol-dictionary}

**Voce** > **Dizionario dei simboli** sostituisce simboli e sequenze di simboli nella voce e sul display braille. Una voce corrisponde al suo testo esatto in qualsiasi posizione, anche a un punto subito dopo una parola. Le opzioni per parole intere ed espressioni regolari sono assenti. Le voci si applicano in ordine, dopo il dizionario vocale o il dizionario braille. Puoi aggiungere fino a 500 voci.

Scegli **Aggiungi una sostituzione**, compila i campi **Simbolo** e **Sostituisci con**. Se la voce vale per una sola app, scegli l'**App**. Poi scegli **OK**. Le voci sono elencate per app e offrono le stesse opzioni **Modifica**, **Scegli un'app**, **Rimuovi**, **Importa da file** ed **Esporta in file** del dizionario vocale.

Nella voce, le sostituzioni per la punteggiatura che i motori vocali non leggono ad alta voce, come il punto o la virgola, si applicano solo se **Preferenze di lettura** > **Leggi punteggiatura e simboli** include quei segni. Con **Nessuna**, le voci per singoli simboli nel testo si applicano solo dove **Leggi i simboli che cambiano il significato** conserva il simbolo. Consulta [](#verbosity-text).

### Metti in pausa e riprendi la voce {#speech-pause}

Il comando **Metti in pausa o riprendi la funzione di lettura vocale** mette in pausa e riprende la voce. Il gesto predefinito è un tocco con due dita. Consulta [](#appendix-gestures).

Quando la voce riprende:

- Con **Uscita audio** > **Audio a bassa latenza** attivo, la voce si ferma anche a metà parola e riprende dallo stesso punto. SandFly conserva fino a 10 secondi di voce in pausa.
- Altrimenti, con i motori che indicano la posizione delle parole, la voce riprende dalla parola su cui si è fermata.
- Con i motori che non indicano la posizione delle parole, come RHVoice e Gryphon, SandFly stima fin dove è arrivato il motore dalla velocità con cui ha letto gli elementi precedenti e riparte dall'inizio della frase o del passaggio. Può ripetere alcune parole e le legge tutte.

Alla ripresa della voce, SandFly riproduce soltanto la voce, senza ripetere il suono e la vibrazione dell'elemento.

Il comando **Attiva o disattiva feedback vocale** disattiva o riattiva tutta la voce.

Su una tastiera fisica, premi Ctrl da solo per mettere in pausa la voce. Solo le app elencate in **Scorciatoie da tastiera** > **Ctrl nelle app** ricevono la pressione del solo Ctrl. Consulta [](#keyboards-ctrl-in-apps).

### Interrompi la voce {#speech-stop}

Il gruppo **Interruzione della voce** imposta cosa interrompe la voce:

- **Interrompi la voce quando tocchi lo schermo**: è attivo per impostazione predefinita. Se lo disattivi, la voce si interrompe con i gesti che eseguono un comando, eccetto i comandi che regolano voce o audio. Con un doppio tocco, la voce si interrompe quando il secondo tocco raggiunge lo schermo. Consulta [](#touch-speech).
- **Interrompi la voce durante la digitazione**: stabilisce quando un carattere digitato su una tastiera fisica interrompe la voce. Le opzioni sono **Sempre**, l'opzione predefinita, **Nei campi di modifica** o **Sull'eco della tastiera**, solo quando l'eco della tastiera pronuncia il carattere o la parola che quel carattere conclude. La voce è assente sugli smartwatch.
- **Interrompi la voce con Invio**: il tasto Invio su una tastiera fisica interrompe la voce. È attivo per impostazione predefinita. La voce è assente sugli smartwatch.
- **Copri il sensore di prossimità per disattivare la voce**: coprendo il sensore di prossimità, interrompi la voce. È disattivato per impostazione predefinita. La voce è assente sui televisori e sui dispositivi senza un sensore di prossimità.
- **Silenzioso durante la registrazione**: mentre un'app registra senza cuffie collegate, SandFly parla solo entro 2 secondi da un tocco, un gesto, la pressione di un tasto o un input braille. Le altre letture, per esempio le notifiche, e i suoni di SandFly vengono silenziati per evitare che finiscano nella registrazione. Le vibrazioni restano attive. È disattivato per impostazione predefinita.

Su una tastiera fisica, tutti i tasti interrompono la voce tranne i modificatori, i tasti di blocco e quelli del volume. La interrompono anche tutte le scorciatoie con Ctrl, Alt o Meta. I caratteri digitati e Invio seguono le impostazioni descritte sopra. La barra spaziatrice, al di fuori di un campo modificabile, interrompe sempre la voce.

Mentre un'altra app registra dal microfono e durante le chiamate, SandFly continua a leggere ciò che richiedi con un gesto o un tasto, per esempio l'ora, il livello della batteria o il titolo della finestra.

Senza cuffie, SandFly smette di parlare quando un'app ha registrato mezzo secondo di input vocale, per esempio con la dettatura o un assistente vocale.

Senza cuffie, se un'app inizia a registrare mentre tieni premuto un pulsante con un doppio tocco mantenendo il dito appoggiato, per esempio il pulsante dei messaggi vocali di WhatsApp, SandFly smette di parlare e non riproduce i suoni di ciò che omette. Riprende solo se tocchi di nuovo lo schermo, esegui un gesto o premi un tasto, qualunque sia l'impostazione **Silenzioso durante la registrazione**. Sollevare il dito dal pulsante, come quando blocchi la registrazione in WhatsApp, non vale come nuovo tocco.

Lo schermo resta acceso mentre SandFly parla e il conteggio per lo spegnimento riparte quando la voce termina. Nella schermata di blocco, soltanto la voce dell'elemento selezionato e la descrizione delle immagini mantengono lo schermo acceso. La lettura delle notifiche non lo mantiene mai acceso. Quando lo schermo si spegne, per via del tasto di accensione o del timeout, la voce si interrompe.

### Cronologia vocale {#speech-history}

Il comando **Cronologia vocale**, nella categoria **Lettura**, apre un elenco degli ultimi 100 testi pronunciati da SandFly, dal più recente.

- Scegli un testo per accedere a **Copia** e a **Mostra tutto** quando l'elenco abbrevia il testo.
- **Cancella cronologia**, alla fine dell'elenco, rimuove tutti i testi. Se ce n'è più di uno, SandFly chiede conferma.

La cronologia è conservata solo in memoria, non viene mai salvata o registrata nei log e viene cancellata quando disattivi SandFly. Esclude la voce riprodotta mentre è selezionato un campo password o mentre l'elenco è aperto. Ogni testo viene conservato per un massimo di 2.000 caratteri.

Per usare il comando, assegnalo a un gesto o a una scorciatoia da tastiera, oppure aggiungilo a un menu. Consulta [](#commands).

### Consenti ad altre app di parlare {#speech-other-apps}

Le app e gli script possono inviare testo a SandFly perché lo legga con la tua voce e le tue impostazioni. In **Voce** > **Lascia parlare le altre app**, scegli quali app possono farlo:

- **Lascia parlare le altre app**: attiva o disattiva la voce delle altre app. È disattivato per impostazione predefinita.
- **Riproduci un suono prima che le altre app parlino**: riproduce un suono prima di ogni testo proveniente da un'altra app, così puoi distinguerlo dalla voce di SandFly. È disattivato per impostazione predefinita.
- **App**: elenca le app che si sono connesse, ciascuna con una casella di controllo per autorizzarla. Un'app che può parlare mentre il dispositivo è bloccato ha anche una casella con il suo nome e l'indicazione «con il dispositivo bloccato». Se l'elenco è vuoto, SandFly mostra «Nessuna app si è ancora connessa.»

La prima volta che un'app prova a parlare, SandFly mostra la notifica «Consentire a … di parlare tramite SandFly?», con il nome dell'app e i pulsanti **Consenti** e **Non permettere**. SandFly legge il testo dell'app solo dopo che l'hai autorizzata. Mentre SandFly è disattivato o in pausa, la voce delle altre app è silenziosa. Le app non possono interrompere o sostituire la voce di SandFly.

La tastiera in uso può parlare anche se è assente dall'elenco e può disattivare l'eco tastiera di SandFly per la propria digitazione.

Per gli sviluppatori, consulta [](#api-speech).

### Comandi e controlli di lettura della voce {#speech-commands}

La categoria **Voce** contiene, fra gli altri, **Metti in pausa o riprendi la funzione di lettura vocale**, **Attiva o disattiva feedback vocale**, **Aumenta la velocità del parlato**, **Diminuisci la velocità del parlato**, **Aumenta tono voce**, **Diminuisci tono voce**, **Cambia lingua parlata**, **Cambia lingua automaticamente**, **Identifica le lingue dalle parole**, **Attiva o disattiva dizionario vocale**, **Voce sull'auricolare**, **Scegli il profilo vocale**, **Profilo vocale successivo**, **Profilo vocale precedente**, **Usa effetti vocali**, **Attenuazione automatica audio**, **Feedback con vibrazione**, **Aumenta volume lettura vocale**, **Abbassa volume lettura vocale**, **Reimposta velocità del parlato e tono della voce**, **Attiva o disattiva feedback audio (earcon)** e **Apri le impostazioni di sintesi vocale**.

La categoria **Lettura** contiene **Ripeti l'ultima frase pronunciata**, **Ripeti più lentamente l'ultima frase pronunciata**, **Fai lo spelling dell'ultima frase pronunciata** e **Cronologia vocale**.

I controlli di lettura della voce sono **Velocità del parlato**, **Accelerazione della voce**, **Lingua parlata**, **Motore vocale**, **Profilo vocale**, **Effetti vocali** e le bande dell'equalizzatore. Solo **Velocità del parlato** è presente per impostazione predefinita nei controlli di lettura. I controlli **Canale audio di SandFly** e **Dispositivo di uscita audio** sono descritti in [](#sound-reading-controls). Il gruppo **Voce** di **Controlli di lettura** contiene anche **Leggi punteggiatura e simboli**, **Emoji** e **Leggi la formattazione del testo** (consulta [](#verbosity-text)), **Traduzione automatica** (consulta [](#translation)) e **Leggi solo lo stato attivo spostato dall'utente** (consulta [](#verbosity-own-speech)).

Per assegnare comandi a gesti e scorciatoie da tastiera o aggiungere controlli di lettura, consulta [](#commands).
