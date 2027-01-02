## Comandi vocali {#voice-commands}

Con i comandi vocali puoi usare la voce per eseguire comandi di SandFly: spostare il focus, leggere, modificare il testo, aprire app, attivare elementi sullo schermo, chiamare un contatto, inviare un messaggio o descrivere lo schermo. Un comando vocale può contenere più comandi, uno dopo l'altro. In **Comandi vocali**, nelle impostazioni di SandFly, puoi attivare l'AI per i comandi che SandFly non comprende, impostare il limite di tempo della modifica vocale, gestire i comandi vocali che crei e consultare le frasi che SandFly non ha compreso.

Per l'elenco delle frasi, consulta [](#appendix-voice-commands).

### Avviare un comando vocale {#voice-commands-start}

1. Usa **Attiva comandi vocali**. Nello schema **Gesti SandFly**, scorri verso destra e poi verso l'alto. Consulta [](#appendix-gestures).
2. Pronuncia il comando.

SandFly mostra **Usa i comandi vocali per controllare SandFly** con esempi di cosa dire. Scegli **Usa i comandi vocali** per iniziare a registrare. Se vuoi che la finestra non ricompaia, deseleziona **Mostra sempre questo messaggio**.

I comandi vocali richiedono l'autorizzazione per il microfono. SandFly registra con il riconoscimento vocale scelto in **Digitazione** > **Dettatura**. Consulta [](#typing).

I comandi vocali non sono disponibili a schermo bloccato o durante la configurazione del dispositivo. Quando lo schermo è bloccato, SandFly te lo comunica e indica il gesto per aprire il menu SandFly.

Per elencare i comandi di' «Guida». SandFly apre **Panoramica dei comandi vocali**. In inglese puoi dire «Help» o «What can I say». Consulta la sezione SandFly dell’appendice sui comandi vocali.

**Attiva comandi vocali** si trova anche nella categoria **Azioni di sistema**, perciò puoi eseguirlo con una scorciatoia da tastiera o una voce di menu. Per aggiungerlo al menu SandFly, consulta [](#commands-edit-menu).

### Digitare un comando {#voice-commands-typed}

**Digita un comando in braille** e **Digita un comando sulla tastiera**, nel gruppo **Azioni di sistema** di **Comandi**, ricevono un comando vocale come testo invece che come parlato. Per impostazione predefinita nessuno dei due ha un gesto o una scorciatoia da tastiera. Il testo viene eseguito come le stesse parole pronunciate, con lo stesso feedback vocale: nomi dei comandi, nomi di macro, menu personalizzati e comandi degli script, comandi vocali personalizzati, frasi come «chiama Anna» o «apri Telegram», sequenze di comandi e il servizio AI quando **Comprendi i comandi vocali con l'AI** è attivo. Consulta [](#voice-commands-phrases). I comandi digitati non richiedono il microfono e non sono disponibili mentre lo schermo è bloccato.

- **Digita un comando in braille** mostra la superficie braille su tutto lo schermo. Consulta [](#braille-commands-command-line).
- **Digita un comando sulla tastiera** apre un campo nella parte superiore dello schermo per una tastiera fisica. SandFly annuncia ogni carattere digitato. Backspace elimina l'ultimo carattere, Up Arrow e Down Arrow passano ai comandi digitati in precedenza, più vecchi e più recenti, e Enter esegue il comando. Escape chiude il campo senza eseguirlo e SandFly annuncia «Inserimento comando chiuso». Mentre il campo è aperto, i tasti non arrivano all'app sullo schermo, eccetto i tasti premuti con il tasto SandFly, Ctrl, Meta o Left Alt. Toccare lo schermo, l'apertura di un'altra app e lo spegnimento dello schermo chiudono il campo.

SandFly conserva gli ultimi 20 comandi digitati in braille o sulla tastiera finché SandFly non si arresta. Non vengono salvati.

### Che cosa puoi dire {#voice-commands-phrases}

SandFly interpreta ciò che dici in quest'ordine:

1. Un comando vocale personalizzato, in base alla sua frase. Consulta [](#voice-commands-custom).
2. Il nome di un comando, come compare nella schermata **Comandi**, per esempio «Leggi dall'alto», «Descrivi l'immagine» o «Intestazione successiva». Sono validi anche i nomi delle tue macro, dei menu personalizzati e dei comandi degli script. Il nome di un'app, come «Gmail», apre l'app, a meno che un comando abbia quel nome. Consulta [](#commands-list). In inglese puoi dire «Read from top», «Describe image», «Next heading», «Gmail».
3. Uno schema di frase, ad esempio «apri Chrome», «tocca Impostazioni», «chiama Sam» o «digita ciao». Consulta [](#voice-commands-sandfly). In inglese puoi dire «open Chrome», «tap Settings», «call Sam», «type hello».
4. Uno dei comandi vocali originali, ad esempio «Trova salva», «Navigazione per parole», «Più veloce» o «Copia». Consulta [](#appendix-voice-commands). In inglese puoi dire «Find save», «Words navigation», «Speak faster», «Copy».
5. Con **Comprendi i comandi vocali con l'AI** attivo, il servizio AI. Consulta [](#voice-commands-ai).

Maiuscole, minuscole e punteggiatura aggiunta dal riconoscimento vocale non sono significative. SandFly ignora espressioni come «per favore», «puoi», «potresti», «voglio» e «ora» all'inizio, e «per favore», «per me» e «ora» alla fine.

Se non comprende il comando, SandFly dice «Non è stato possibile riconoscere il comando» e spiega come ottenere l'elenco. La terza volta che non comprende la stessa frase dice anche «Aggiunta a Frasi non comprese». Consulta [](#voice-commands-not-understood).

#### Aprire app, attivare elementi e digitare testo {#voice-commands-sandfly}

- **Aprire un'app**: di' «apri», «lancia», «avvia», «passa a» o «vai su» e il nome dell'app. SandFly cerca prima una corrispondenza con il nome intero, poi un nome che inizi così e infine un nome che contenga una delle parole. Se non trova corrispondenze o ne trova più di una equivalente, cerca un comando con quel nome, ad esempio «notifiche» per «apri notifiche». In assenza di un comando, la frase non viene compresa. In inglese puoi dire «open notifications».
- **Attivare un elemento sullo schermo**: di' «tocca», «tocca due volte», «clicca», «premi», «attiva» o «seleziona» e il testo dell'elemento. SandFly attiva il primo elemento con quel testo esatto o, in mancanza, il primo elemento che lo contiene. Se non ce ne sono, dice «Non trovato: TESTO», dove TESTO è quello che hai pronunciato. «Premi Invio» esegue **Nuova riga**. Se il campo di testo con il focus contiene il testo richiesto da «seleziona», SandFly seleziona quel testo. Consulta [](#voice-commands-text). In inglese l’esempio per il tasto è «Press enter».
- **Digitare testo**: di' «digita», «scrivi» o «inserisci», poi il testo. SandFly lo digita nel campo con il focus e lo pronuncia, salvo nei campi password.
- **Eseguire un comando**: di' «esegui», «avvia» o «fai» e il nome del comando, oppure «esegui la macro» e il nome della macro, ad esempio «esegui la macro del mattino» se si chiama «del mattino». In italiano la parola «macro» precede il nome in questo schema. In inglese puoi dire «run the morning macro».
- **Attendere**: di' «aspetta» o «attendi» per una pausa di 1 secondo. Puoi anche dire «aspetta» o «attendi» e un numero di secondi fino a 60, seguito da «secondo» o «secondi». Il riconoscitore deve trascrivere il numero in cifre, come in «attendi 1 secondo». Se trascrive «un» in lettere, il comando con il numero non funziona. Usa l'attesa tra i comandi di una sequenza.

#### Modificare il testo in un campo di testo {#voice-commands-text}

Queste frasi operano sul testo del campo con il focus di input.

- **Spostare il cursore**: di' «successivo», «precedente», «a destra», «a sinistra», «avanti» o «indietro», poi un numero e «caratteri», «parole», «frasi», «righe» o «paragrafi». Ad esempio «avanti 3 parole», «sposta a sinistra cinque parole» o «vai indietro due righe». Puoi premettere «sposta», «sposta il cursore» o «vai». SandFly sposta il cursore e pronuncia il testo attraversato. In inglese puoi dire «next 3 words», «move left five words», «go back two lines».
- **Andare all'inizio o alla fine**: di' «inizio» o «fine», seguito dall'unità «parola», «frase», «riga», «paragrafo» o «testo», ad esempio «fine della riga» o «vai inizio della frase». Per l'inizio o la fine del testo intero puoi dire «inizio» o «alla fine». SandFly sposta il cursore e pronuncia il testo attraversato. Se il cursore è già all'inizio o alla fine dell'unità, passa all'inizio di quella precedente o alla fine di quella successiva. Consulta la sintassi italiana nell'appendice sui comandi vocali. In inglese puoi dire «end of line», «go to the start of the sentence».
- **Selezionare, copiare, tagliare o eliminare**: di' «seleziona», «copia», «taglia» o «elimina», poi una delle destinazioni precedenti, ad esempio «elimina successive cinque parole», «copia precedenti 2 frasi», «seleziona successiva riga», «elimina indietro una parola» o «elimina fine della riga». SandFly annuncia «Testo selezionato» e il testo selezionato, «copiato» e il testo copiato, «tagliato» e il testo tagliato, oppure il testo eliminato seguito da «eliminato». La copia lascia il cursore dov'è. In inglese puoi dire «delete next five words», «copy previous 2 sentences», «select the next line», «delete last word», «delete to end of line».
- **Selezionare, copiare, tagliare o eliminare un testo specifico**: di' «seleziona», «copia», «taglia» o «elimina» e un testo presente nel campo, ad esempio «seleziona coccodrillo». SandFly opera sulla corrispondenza più vicina al cursore, ignorando maiuscole, minuscole e punteggiatura tra le parole. Se il testo non è nel campo, SandFly dice «Non trovato: TESTO», dove TESTO è quello che hai pronunciato. In inglese puoi dire «select crocodile».

Se il riconoscitore trascrive il numero in lettere, SandFly riconosce le forme da «uno» a «venti» (da 1 a 20). Se lo trascrive in cifre, SandFly accetta anche quantità maggiori e le limita a 1.000 unità. Se ometti il numero, la frase agisce su una sola unità, come in «seleziona precedente parola». La parola, frase, riga o paragrafo in cui si trova il cursore conta come prima unità a partire dal cursore. La punteggiatura non conta come parola. Una riga termina con un a capo. Eliminando parole, frasi, righe o paragrafi interi elimini anche lo spazio o l'a capo che lasciano. Se non resta testo da attraversare, SandFly dice «Inizio del campo» o «Fine del campo». In inglese puoi dire «select previous word».

I nomi dei comandi hanno la precedenza: «Parola successiva» e «Carattere precedente» eseguono quei comandi. Consulta [](#voice-commands-phrases). In inglese puoi dire «Next word», «Previous character».

Se nessun campo di testo ha il focus di input, «seleziona» seguito da un testo attiva l'elemento con quel testo. Le altre frasi sono interpretate come comandi vocali originali. «Seleziona» seguito da un testo attiva l'elemento anche quando il focus è in un campo password o in un campo che non contiene il testo. Per le altre frasi in un campo password SandFly dice «Non disponibile nei campi password».

#### Chiamate e messaggi {#voice-commands-calls}

- **Chiamare**: di' «chiama», «telefona a» o «componi», quindi il nome di un contatto o un numero di telefono. SandFly dice «Chiamata a» seguito dal nome e avvia la chiamata. La prima volta SandFly chiede l'autorizzazione a effettuare chiamate. Una volta concessa, ripeti il comando. Senza autorizzazione, si apre l'app Telefono con il numero.
- **Inviare un messaggio**: per esempio «invia un messaggio a Sam che dice sto arrivando», «scrivi a Sam sto arrivando», «invia un messaggio a Sam su WhatsApp che dice ciao» o «di' a Sam su Signal ciao». Con uno schema senza testo, per esempio «invia un messaggio WhatsApp a Sam», SandFly dice «Messaggio per» seguito dal nome e registra il testo. In inglese puoi dire «message Sam saying I'm on my way», «text Sam I'm on my way», «send a message to Sam on WhatsApp saying hello», «tell Sam on Signal hello».

Per usare i nomi dei contatti, SandFly deve poter leggere i contatti e chiede l'autorizzazione la prima volta. Se più contatti hanno lo stesso nome, SandFly dice «Più contatti chiamati» e legge i nomi completi. Pronuncia quello desiderato. Se non trova il contatto, dice «Nessun contatto chiamato» seguito dal nome.

Se non indichi un'app, il messaggio va all'app SMS predefinita. Con gli SMS o WhatsApp, SandFly apre la conversazione con il testo, chiede «Inviare a» seguito dal nome e dal testo, e registra la risposta. Di' «sì», «invia», «OK» o «certo» e SandFly preme **Invia** e dice «Invio premuto». Con un'altra risposta, o senza risposta, il messaggio resta nell'app senza essere inviato e SandFly dice «Messaggio non inviato». Le altre app aprono la schermata di condivisione con il testo, in cui puoi scegliere la conversazione.

#### Descrizioni {#voice-commands-describe}

- **Descrivere lo schermo**: di' «descrivi lo schermo» o «cosa c'è sullo schermo». In inglese puoi dire «describe the screen», «what's on the screen».
- **Descrivere l'immagine con il focus**: di' «descrivi questa immagine», «descrivi la foto» o «cosa c'è in questa foto». In inglese puoi dire «describe this image», «describe the photo», «what's in this picture».
- **Copiare**: «copialo», «copia questo» o «copia la descrizione» copia la descrizione del comando precedente o, in sua assenza, l'ultima frase pronunciata da SandFly. In inglese puoi dire «copy it», «copy that», «copy the description».
- **Inviare**: «invialo a Sam», «condividilo con Sam» o «invialo a Sam su WhatsApp» invia come messaggio la descrizione del comando precedente o, in sua assenza, l'ultima frase pronunciata da SandFly. «Invia la descrizione dell'immagine a Sam» e «invia la descrizione dello schermo a Sam» descrivono e inviano con un solo comando. SandFly chiede «Inviare a» seguito dal nome prima di premere **Invia**. In inglese puoi dire «send it to Sam», «share it with Sam», «send it to Sam on WhatsApp», «Send the image description to Sam», «send the screen description to Sam».

Questi comandi usano i servizi AI o le descrizioni sul dispositivo configurati in **Descrizioni di immagini e schermo** e **Servizi di intelligenza artificiale**. Consulta [](#descriptions).

### Concatenare i comandi {#voice-commands-chains}

Un comando vocale può comprendere più comandi uniti da «poi», «e poi», «dopo», «dopodiché» o «e dopo», ad esempio «apri Messaggi poi chiama Sam». Anche «e» unisce più comandi quando ciascuna parte è un comando. «Home e apri Chrome» contiene due comandi, mentre «tocca Sale e pepe» ne contiene uno. SandFly esegue i comandi uno dopo l'altro, con una breve pausa dopo ciascun comando che cambia la schermata. In inglese puoi dire «open Messages then call Sam», «go home and open Chrome», «tap Salt and pepper».

Quando un comando non riesce, per esempio se un elemento non viene trovato, SandFly dice il motivo e si ferma. Una parte che non corrisponde a un comando viene interpretata secondo i comandi vocali originali. Se non corrisponde nemmeno a quelli, SandFly dice «Non compreso» e ripete quella parte.

Per interrompere un comando vocale in esecuzione, avvia un altro comando vocale e di' «stop», «annulla», «ferma» o «lascia stare». Anche avviare un altro comando vocale interrompe quello in corso.

### Modifica vocale {#voice-commands-editing}

**Avvia modifica vocale**, nella categoria **Modifica del testo**, registra i comandi vocali destinati al campo di testo con il focus uno dopo l'altro, senza richiedere un gesto per ogni comando. Per impostazione predefinita non ha un gesto assegnato. Consulta [](#commands-list).

1. Sposta il focus in un campo di testo.
2. Esegui **Avvia modifica vocale**. SandFly dice «Modifica vocale attivata» e, all'inizio della registrazione, riproduce un suono.
3. Pronuncia un comando. SandFly lo esegue, pronuncia il risultato e, terminato il parlato, torna a registrare. Il suono si ripete quando riprende la registrazione dopo un comando.

La modifica vocale esegue solo questi comandi:

- I comandi delle categorie **Modifica del testo** e **Navigazione per testo**, pronunciati con il loro nome, ad esempio «Seleziona tutto», «Copia», «Incolla», «Cancella testo», «Fine del testo», «Parola successiva» o «Carattere precedente». **Detta** e **Avvia modifica vocale** non vengono eseguiti come comandi di modifica. Consulta [](#typing-editing-commands). Gli esempi inglesi sono «Select all», «Copy», «Paste», «Clear text», «End of text», «Next word» e «Previous character».
- «Digita», «scrivi» o «inserisci» seguito da un testo, che SandFly digita in corrispondenza del cursore e pronuncia.
- «Nuova riga», «nuovo paragrafo» o «premi Invio», che eseguono **Nuova riga**.
- Le frasi per intervenire sul testo di un campo, ad esempio «elimina successive cinque parole», «fine della riga» o «seleziona coccodrillo». Qui «seleziona» seguito da un testo agisce sempre sul testo del campo. Consulta [](#voice-commands-text). In inglese puoi dire «delete next five words», «end of line», «select crocodile».
- Le frasi di modifica del testo dei comandi vocali originali, ad esempio «Seleziona», «Fine selezione», «Elimina», «Taglia» o «Fai lo spelling TESTO». In questa modalità devono corrispondere al comando intero, con il testo previsto se lo schema lo richiede. Consulta [](#appendix-voice-commands-text-editing). Gli esempi inglesi sono «Select», «Finish selection», «Delete», «Cut» e «Spell TEXT».
- I comandi vocali personalizzati che eseguono uno di questi comandi o una macro. Consulta [](#voice-commands-custom).
- Le sequenze di questi comandi, ad esempio «seleziona tutto poi taglia». Consulta [](#voice-commands-chains). In inglese puoi dire «select all then cut».

Quando dici altro, SandFly dice «Non compreso» seguito da ciò che hai detto e ricomincia a registrare. SandFly digita il testo solo se lo precedi con un comando di digitazione come «digita».

La modifica vocale termina e SandFly dice «Modifica vocale disattivata» quando:

- Esegui di nuovo **Avvia modifica vocale**.
- Dici «smetti di modificare», «interrompi modifica vocale», «fine modifica», «termina modifica vocale», «disattiva modifica vocale», «avvia modifica vocale» oppure una frase di annullamento come «stop», «annulla», «ferma» o «lascia stare».
- Il focus esce dal campo di testo.
- Dall'avvio trascorre il tempo impostato in **Comandi vocali** > **Limite di tempo della modifica vocale**. Puoi scegliere 5, 10, 20 o 30 minuti. Il valore predefinito è 10.
- Il riconoscimento vocale fallisce tre volte di seguito o manca l'autorizzazione per il microfono.

Il parlato è silenziato durante la registrazione per evitare che venga registrato. Se non dici nulla, la registrazione ricomincia senza il suono. La modifica vocale usa il riconoscimento scelto in **Digitazione** > **Dettatura** e non applica la correzione con l'AI. **Detta**, **Detta, riproduci o metti in pausa contenuti multimediali** e **Attiva comandi vocali** terminano la modifica vocale senza dire «Modifica vocale disattivata».

### Comprendere i comandi vocali con l'AI {#voice-commands-ai}

**Comandi vocali** > **Comprendi i comandi vocali con l'AI** invia al servizio AI in uso un comando vocale non compreso o una sequenza compresa soltanto in parte. Il servizio li trasforma in comandi. SandFly invia ciò che hai detto, i nomi dei comandi e il testo degli elementi sullo schermo. Disattivato per impostazione predefinita.

L'interruttore richiede un servizio configurato in **Servizi di intelligenza artificiale**: AI sul dispositivo, SandFly Pro o un altro servizio con una chiave. Consulta [](#descriptions) e [](#pro). La risposta dell'AI può eseguire comandi, attivare elementi, aprire app, digitare testo, attendere, effettuare chiamate, inviare messaggi, descrivere lo schermo o un'immagine, copiare o pronunciare una breve risposta.

### Creare comandi vocali personalizzati {#voice-commands-custom}

Un comando vocale personalizzato è una frase che esegue un comando. I comandi personalizzati hanno la precedenza su ogni altro comando vocale.

1. Nelle impostazioni di SandFly, scegli **Comandi vocali**.
2. In **Comandi vocali personalizzati**, scegli **Aggiungi comando vocale**.
3. Inserisci la frase, fino a 200 caratteri.
4. Scegli una categoria, poi il comando.

Scegli un comando vocale personalizzato per accedere a **Cambia frase**, **Cambia comando** ed **Elimina**. La stessa frase non può essere assegnata a due comandi personalizzati.

**Esporta in file** salva i comandi vocali personalizzati in un file e **Importa da file** li aggiunge da un file. Consulta [](#api-item-files).

Un comando vocale personalizzato può eseguire qualsiasi comando, compresa una macro o un menu personalizzato. Per eseguire più passaggi con una sola frase, crea una macro e assegnale una frase. Consulta [](#macros).

### Frasi non comprese {#voice-commands-not-understood}

SandFly conta i comandi vocali che non comprende. Una frase non compresa tre volte compare in **Comandi vocali** > **Frasi non comprese** e SandFly dice «Aggiunta a Frasi non comprese».

Per trasformare una frase dell'elenco in un comando vocale personalizzato:

1. Nelle impostazioni di SandFly, scegli **Comandi vocali**.
2. In **Frasi non comprese**, scegli la frase.
3. Scegli **Aggiungi comando vocale**.
4. Scegli una categoria, poi il comando.

La frase scompare dall'elenco. **Elimina** la rimuove senza creare un comando vocale.

Il conteggio usa le stesse corrispondenze dei comandi vocali personalizzati. Maiuscole, minuscole, punteggiatura e parole come «per favore» all'inizio o alla fine non contano. Viene contato soltanto il comando vocale intero, senza contare separatamente le parti di una sequenza. Sono esclusi:

- I comandi vocali pronunciati mentre il focus di input è in un campo password.
- Le frasi che iniziano con «digita», «scrivi» o «inserisci».
- Le frasi di oltre 200 caratteri.
- I comandi pronunciati durante la modifica vocale.

Il conteggio viene dimenticato dopo 7 giorni dall'ultima volta che la frase non è stata compresa. Per una frase già nell'elenco il periodo è di 30 giorni, sempre dall'ultima volta che non è stata compresa. SandFly conserva fino a 50 frasi. Le frasi restano sul dispositivo e sono escluse dai file e dai profili di impostazioni.

**Salva le frasi non comprese** attiva o disattiva il conteggio. Attivo per impostazione predefinita. Se lo disattivi, SandFly elimina i conteggi e l'elenco.

### Lingue {#voice-commands-languages}

I comandi vocali usano la lingua del dispositivo. Le frasi dei comandi vocali originali, gli schemi delle frasi e le congiunzioni sono tradotti con SandFly, e i nomi dei comandi si dicono nella lingua in cui SandFly li mostra. [](#appendix-voice-commands) riporta le frasi italiane e, tra parentesi, quelle inglesi.
