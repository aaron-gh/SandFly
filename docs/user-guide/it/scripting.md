# Scrivi script per SandFly {#writing-sandfly-scripts}

Questo documento è il riferimento dell'API di scripting di SandFly, versione 14. Uno script è un programma Lua che cambia il comportamento di SandFly in una singola app o in tutte le app, oppure aggiunge comandi a SandFly. Per installare e gestire gli script o crearne uno senza codice con il generatore di script, consulta il capitolo [Script ed etichette personalizzate](user-guide/en/21-scripts.md) della Guida utente di SandFly.

## Panoramica {#overview}

Gli script funzionano su telefoni e tablet. Sono indisponibili su smartwatch e televisori.

### Cosa può fare uno script {#what-a-script-can-do}

*   Modificare gli elementi senza codice, con le [regole](#rules): cambiare l'etichetta di un elemento o nasconderlo, leggere una riga come un solo elemento, modificare l'ordine di lettura, leggere soltanto alcune parti di un elemento e aggiungere voci al menu Azioni di un elemento.
*   Cambiare ciò che SandFly dice per un elemento, un annuncio, una notifica o per qualsiasi testo pronunciato, con gli [hook del parlato](#speech-hooks).
*   Eseguire codice quando accade qualcosa, per esempio quando si apre un'app, si sposta il focus, cambia il testo, scorre un elenco o arriva una notifica. Consulta [Hook](#hooks).
*   Aggiungere [comandi](#commands) eseguiti da un gesto, una scorciatoia da tastiera, il menu SandFly o un controllo di lettura, [controlli di lettura](#navigation) che spostano il focus tra elementi dello stesso tipo e [controlli di lettura con azioni](#reading-controls-with-actions) per l'elemento selezionato.
*   Leggere lo schermo e interagire con esso: trovare elementi, fare clic, scorrere, digitare, toccare lo schermo, premere tasti, riconoscere testo in una parte dello schermo e leggere il testo dei [widget delle app](#widgets).
*   Parlare, riprodurre suoni e toni, vibrare e mostrare testo su un display braille.
*   Mostrare finestre di dialogo e finestre a tutto schermo, conservare dati e impostazioni, recuperare dati da Internet, tradurre testi, eseguire macro e comandi di SandFly, aprire app, link e pagine delle impostazioni e modificare impostazioni del dispositivo come il Wi-Fi o il volume.

### Limiti degli script {#what-a-script-cant-do}

*   Uno script può usare soltanto ciò che richiede nel manifest. L'utente vede le [autorizzazioni](#permissions) prima dell'installazione e può disattivarle singolarmente.
*   Le schermate di SandFly, come le sue impostazioni, sono escluse dalle modifiche. Consulta [Schermate di SandFly](#sandfly-screens).
*   Uno script può leggere i file del proprio pacchetto e, con l'autorizzazione `files`, leggere e scrivere file di testo nell'[archiviazione condivisa](#shared-storage). L'ambiente è privo di `io`, `os.execute`, `debug` e `package`.
*   Per chiamare Android o Java, lo script deve avere l'autorizzazione [`java`](#java).
*   Ogni chiamata a uno script ha a disposizione 2 secondi. Consulta [Limiti](#limits).
*   Uno script si ferma mentre SandFly è in pausa o mentre **Disattiva tutti gli script** è attivo. Si ferma anche a schermo spento, salvo se l'utente ne consente l'esecuzione. Consulta [A schermo spento](#with-the-screen-off).

### Versioni dell'API {#api-versions}

Questo documento descrive la versione 14 dell'API di scripting. `sf.apiVersion` restituisce la versione dell'API nell'installazione di SandFly che esegue lo script. Le funzionalità aggiunte dopo la versione 1 riportano la versione in cui sono state introdotte, per esempio *Versione 2*. Imposta `minApiVersion` nel manifest alla più alta versione indicata per le funzioni che lo script usa. Le versioni dalla 2 alla 14 aggiungono soltanto funzionalità alla versione 1. Tutte le funzionalità usate da uno script per la versione 1 conservano il comportamento originario, con due eccezioni. Dalla versione 11, `sf.clipboard.get()` restituisce a uno script per app specifiche ciò che hanno copiato altre app, come descritto in [Appunti](#clipboard), e restituisce `nil` per un contenuto contrassegnato come sensibile senza l'autorizzazione `passwords` e per un contenuto che non può essere letto, casi in cui prima generava un errore. Dalla versione 14, una macro senza l'autorizzazione `passwords` non riceve il testo di un contenuto degli appunti contrassegnato come sensibile.

## Scrivi il tuo primo script {#write-your-first-script}

Questo script dice «Hello from a script» quando si apre l'app Impostazioni di Android e aggiunge un comando che dice come è stato eseguito.

```lua
local manifest = {
  id = 'example.hello',
  name = 'Hello',
  author = 'Your name',
  version = '1',
  minApiVersion = 6,
  testedApiVersion = 8,
  apps = { 'com.android.settings' },
  permissions = { 'speech' },
  commands = {
    { id = 'hello', title = 'Say hello' },
  },
}

sf.onAppEnter(function(app)
  sf.speak('Hello from a script')
  print('Started in', app.package)
end)

sf.onCommand('hello', function(event)
  sf.speak('Hello, run from ' .. event.via)
end)
```

La tabella `manifest` indica cos'è lo script, dove viene eseguito e cosa può fare. SandFly la legge senza eseguire lo script. Il codice successivo viene eseguito ogni volta che lo script viene caricato. Aggiunge una funzione all'hook `onAppEnter` e una funzione che gestisce il comando `hello`.

1.  Salva lo script come file di testo con il nome `hello.lua` e copialo sul telefono, per esempio nella cartella Download.
2.  Nelle impostazioni di SandFly, vai in **Script** > **Importa script** e scegli `hello.lua`.
3.  Leggi la finestra di installazione, poi seleziona **Installa**. Dopo l'installazione, lo script è attivo.
4.  Apri l'app Impostazioni. SandFly dice «Hello from a script».
5.  Nelle impostazioni di SandFly, vai in **Script** > **Hello** > **Log**. Nel log trovi la riga scritta da `print`, `Started in com.android.settings`.
6.  Nelle impostazioni di SandFly, vai in **Comandi** > **Script**, espandi il gruppo **Hello** e assegna **Say hello** a un gesto. Apri l'app Impostazioni ed esegui il gesto. SandFly dice «Hello, run from command».

Per modificare lo script, aggiorna il file, incrementa `version` e importalo di nuovo. Uno script con lo stesso `id` sostituisce quello installato e conserva i dati memorizzati, le impostazioni e le scelte sulle autorizzazioni.

Il resto del documento è il riferimento. [Test e debug](#testing-and-debugging) descrive il log, gli errori e il ricaricamento. [Script di esempio](#example-scripts) elenca script più lunghi da cui partire.

## File degli script {#script-files}

Uno script può essere uno di questi file:

*   Un file `.lua` di massimo 1 MB. È il `main.lua` dello script.
*   Un file `.zip` con un file `main.lua` e tutto ciò che usa `main.lua`: altri file Lua, suoni, macro, file di dati e traduzioni. Il file ZIP può occupare al massimo 5 MB in forma compressa e 5 MB una volta estratto, e contenere fino a 200 file. `main.lua` può essere nella radice dello ZIP o in un'unica cartella che contiene anche tutti gli altri file. I file il cui nome inizia con `.` e la cartella `__MACOSX` vengono esclusi.

Il nome del file deve terminare con `.lua` o `.zip`. In un file ZIP, il codice accede agli altri file con [`require`](#lua-and-files), [`sf.readFile`](#lua-and-files), [`sf.playSound`](#speech-sound-and-vibration) e [`sf.macros.run`](#macros), e SandFly legge le [traduzioni](#translations) dalla cartella `locales`.

Per installare uno script, vai in **Script** > **Importa script**, oppure apri o condividi un file `.lua` o `.zip`, o un relativo link `https`, con **Installa script SandFly**. La finestra di installazione mostra la provenienza dello script, se SandFly lo ha firmato, le sue autorizzazioni e i suoi comandi. **Script** > **Nuovo script da codice** installa un `main.lua` inserito in un campo di testo, verificandolo allo stesso modo.

### L'ambiente Lua {#the-lua-environment}

Gli script vengono eseguiti in [Lua 5.4](https://www.lua.org/manual/5.4/) tramite [LuaJava](https://github.com/gudzpoz/luajava). SandFly carica solo il codice Lua in formato testuale. Uno script dispone di:

*   Funzioni di base: `assert`, `error`, `ipairs`, `next`, `pairs`, `pcall`, `xpcall`, `print`, `rawequal`, `rawget`, `rawlen`, `rawset`, `select`, `tonumber`, `tostring`, `type`, `getmetatable`, `setmetatable`, `load`, `require`, `collectgarbage`, `_G` e `_VERSION`.
*   Le librerie `string`, `table`, `math`, `utf8` e `coroutine`.
*   `os.time`, `os.clock`, `os.date` e `os.difftime`.
*   `json`, per il testo JSON, e `sf`, descritto nel resto del documento.

Alcune di queste funzioni si comportano diversamente:

*   `load` accetta testo o una funzione e carica il blocco di codice nell'ambiente dello script. Puoi indicare un ambiente diverso. Il codice Lua compilato viene rifiutato.
*   `setmetatable` rifiuta le metatabelle con `__gc`.
*   `collectgarbage` accetta soltanto `'collect'`, `'count'` e `'step'`.
*   `string.dump` è assente, e `string.rep` rifiuta di creare testo più lungo di 8 MB.
*   `pcall` e `xpcall` non possono intercettare gli errori che interrompono uno script quando esaurisce il tempo o la memoria.
*   Le coroutine create dallo script possono chiamare funzioni che [attendono](#waiting), purché il codice che le riprende venga eseguito in un'attività.

Sono assenti `io`, `debug`, `package`, `dofile`, `loadfile` e tutte le altre funzioni di `os`.

## Il manifest {#the-manifest}

`main.lua` deve contenere `local manifest = { ... }` prima del codice. SandFly legge la tabella senza eseguire lo script, quindi può contenere solo valori semplici: testo, numeri, `true`, `false`, `nil` e tabelle. Variabili, chiamate di funzione e `..` sono vietati. I commenti sono ammessi.

Una tabella con soli valori elencati, per esempio `{ 'speech', 'screen' }`, è una lista. Una tabella con soli campi con nome, per esempio `{ id = 'x' }`, è un record. Una tabella può essere di un solo tipo. Una tabella vuota `{}` è una lista vuota.

`sf.manifest()` rende il manifest disponibile al codice dello script.

| Campo | Tipo | Significato |
|---|---|---|
| `id` | testo | Obbligatorio. Lettere minuscole, cifre, `.`, `-` e `_`, con una lettera o una cifra all'inizio, fino a 64 caratteri. Uno script con lo stesso ID sostituisce quello installato. |
| `name` | testo | Obbligatorio. Compare nell'elenco degli script e all'inizio del titolo di ogni finestra di dialogo mostrata dallo script. |
| `author` | testo | Obbligatorio. |
| `minApiVersion` | numero | Obbligatorio. La [versione dell'API](#api-versions) più bassa con cui funziona lo script. |
| `testedApiVersion` | numero | Obbligatorio. La versione più alta dell'API con cui hai eseguito i test. Deve essere almeno pari a `minApiVersion`. SandFly mostra un avviso per gli script provati soltanto su una versione precedente all'ultima che ha modificato chiamate esistenti. Finora, dopo la versione 1, non ci sono state modifiche di questo tipo, quindi l'avviso non compare ancora per nessuno script. |
| `version` | testo | La versione dello script, per esempio `'1.2'`. L'impostazione predefinita è `'1'`. Le versioni vengono confrontate numero per numero, quindi `'1.10'` è più recente di `'1.9'`. Aumentala a ogni modifica, così gli [aggiornamenti](#publish-a-script) raggiungono gli utenti. |
| `description` | testo | Compare nella pagina dello script e nella finestra di installazione. |
| `homepage` | testo | Un indirizzo `http` o `https`. Nella pagina dello script compare **Apri home page**. |
| `apps` | testo o lista | Dove viene eseguito lo script. Omettilo per uno script che funziona in tutte le app. Consulta [Dove viene eseguito uno script](#where-a-script-runs). |
| `permissions` | lista | Le [autorizzazioni](#permissions) richieste dallo script. |
| `settings` | lista | Le [impostazioni](#settings) nella pagina dello script. |
| `rules` | lista | Le [regole](#rules) che modificano gli elementi senza codice. |
| `commands` | lista | I [comandi](#commands) che l'utente può eseguire. |
| `navigation` | lista | I [controlli di lettura](#navigation) che spostano la selezione tra elementi di uno stesso tipo. |
| `readingControls` | lista | *Versione 8.* [Controlli di lettura con azioni](#reading-controls-with-actions) per l'elemento selezionato. |
| `onDemand` | `true` o `false` | *Versione 4.* Carica lo script soltanto per eseguire uno dei suoi comandi. Consulta [Script caricati su richiesta](#scripts-loaded-on-demand). |
| `keepLoaded` | `true` o `false` | *Versione 5.* Aggiunge **Continua l'esecuzione con lo schermo spento** alla pagina dello script. Consulta [A schermo spento](#with-the-screen-off). |

SandFly ignora gli altri campi. Rifiuta un manifest che contiene campi sconosciuti all'interno di regole, query, azioni, voci di navigazione o controlli di lettura, e indica il campo errato.

Se `minApiVersion` è più alta della versione dell'API nell'installazione corrente di SandFly, la finestra di installazione, la pagina dello script e il log avvisano che alcune parti potrebbero non funzionare. Puoi comunque installarlo.

### Dove viene eseguito uno script {#where-a-script-runs}

`apps` è un nome di pacchetto o una lista. Ogni voce della lista è un nome di pacchetto o un record:

```lua
apps = {
  'com.example.mail',
  { package = 'com.example.chat', activity = '.ConversationActivity' },
  { package = 'com.example.chat', window = 'Settings' },
},
```

*   `activity` limita lo script a una schermata dell'app: è il nome completo della classe dell'attività o la parte finale del nome. SandFly ricava l'attività dai cambi di finestra dell'app. Finché non ne rileva uno, per esempio subito dopo essersi avviato con l'app già aperta, esegue lo script in tutte le schermate dell'app.
*   `window` limita lo script alle finestre il cui titolo contiene il testo, ignorando la differenza tra maiuscole e minuscole.

Uno script con `apps` viene caricato quando una delle app indicate passa in primo piano e scaricato quando l'app lascia il primo piano. Ogni caricamento riavvia lo script e i dati nelle variabili vengono persi. Usa [`sf.storage`](#storage) per i dati da conservare. Una voce senza `activity` o `window` carica lo script anche quando il focus di SandFly è in una finestra dell'app diversa da quella attiva, per esempio la finestra di un'app tastiera.

Uno script privo di `apps` funziona in ogni app e resta caricato mentre è attivo, salvo se è [caricato su richiesta](#scripts-loaded-on-demand).

Gli script vengono scaricati mentre SandFly è in pausa, mentre **Disattiva tutti gli script** è attivo e a schermo spento, eccetto gli script mantenuti in esecuzione a schermo spento. Timer, richieste, finestre di dialogo e finestre terminano quando lo script viene scaricato.

### Schermate di SandFly {#sandfly-screens}

Le schermate di SandFly sono escluse dalle modifiche degli script, così **Script** nelle impostazioni di SandFly funziona sempre, qualunque cosa faccia uno script. Quando una schermata di SandFly è in primo piano:

*   SandFly sospende le regole, gli hook del parlato, le azioni, i gesti, i tasti, le voci di menu e i controlli di lettura degli script e non invia eventi agli script.
*   Le chiamate che richiedono l'autorizzazione `screen`, `actions`, `system` o `dialogs` generano un errore, come `sf.commands.run`, `sf.macros.run`, `sf.feedback.mute` e `sf.touch.lock`. Questi errori non contribuiscono alla disattivazione dello script.
*   `sf.speak` lascia terminare il parlato in corso e `sf.speech.stop` non ha effetto.

Le [finestre in un'attività](#windows-in-an-activity) sono distinte dalle schermate di SandFly.

Uno script non può indicare SandFly in `apps`. Gli script per tutte le app restano caricati, affinché le relative impostazioni continuino a funzionare. Uno script con l'autorizzazione `java` può superare queste limitazioni.

### A schermo spento {#with-the-screen-off}

*Versione 5.* Uno script con `keepLoaded = true`, come un orologio parlante o dei promemoria, può restare caricato mentre lo schermo è spento. L'utente lo attiva con **Continua l'esecuzione con lo schermo spento** nella pagina dello script. All'installazione l'opzione è disattivata e lo script non può attivarla. Solo gli script privi di `apps` e di `onDemand` possono usare `keepLoaded`.

A schermo spento funzionano i timer, le richieste, `sf.speak` e `onAudioDevice`, mentre gli hook dello schermo, come `onFocus`, sono sospesi. I timer non risvegliano il telefono, perciò possono essere eseguiti in ritardo quando il telefono è in sospensione.

### Script caricati su richiesta {#scripts-loaded-on-demand}

*Versione 4.* Con `onDemand = true`, uno script non occupa memoria finché non viene eseguito uno dei suoi comandi. SandFly carica lo script, esegue il comando e lo scarica circa 2 secondi dopo che si sono chiuse tutte le finestre, comprese quelle di dialogo, e sono terminati tutti i timer e le attese, purché non restino [oggetti `java.proxy`](#java) da chiamare.

Le variabili vengono perse quando lo script viene scaricato, quindi usa [`sf.storage`](#storage) per conservare i dati. Gli hook vengono eseguiti solo mentre lo script è caricato. Uno script caricato su richiesta:

*   Richiede almeno un comando. Ogni comando ha solo `id` e `title`. L'utente assegna i comandi in **Comandi**.
*   Esclude `apps`, `rules`, `navigation`, `readingControls` e le impostazioni dei pulsanti.
*   Non può chiamare `sf.bind` o `sf.unbind`.

[examples/wikipedia-search.lua](scripting/examples/wikipedia-search.lua) è uno script caricato su richiesta.

### Autorizzazioni {#permissions}

Uno script può usare solo le autorizzazioni nel proprio manifest. La finestra di installazione le elenca e l'utente può disattivarle singolarmente nella pagina dello script. L'installazione concede ogni autorizzazione del manifest. Un aggiornamento conserva le autorizzazioni che l'utente ha disattivato e concede quelle nuove dopo averle elencate nella finestra di installazione.

Una chiamata che richiede un'autorizzazione assente genera l'errore «This script needs the *name* permission». Se un hook, una regola, un'azione o un'assegnazione di comando richiedono un'autorizzazione assente, SandFly li salta e scrive un avviso nel log.

| Autorizzazione | Cosa consente |
|---|---|
| `screen` | Leggere lo schermo: `sf.screen`, i metodi degli [elementi](#items) che leggono lo schermo, `sf.speech.last()`, il riconoscimento del testo, `sf.chart.explore`, *Versione 13:* `sf.widgets`, e gli elementi passati a hook, comandi e azioni, che senza l'autorizzazione valgono `nil`. Consente gli hook `onFocus`, `onAnnouncement`, `onTextChange`, `onContentChange`, `onScroll`, `onSelectionChange`, `onClick`, `onLongClick` e `onInputFocus`. Uno script per tutte le app ne ha bisogno anche per sapere quale app è in primo piano: `sf.app()`, `onAppEnter`, `onAppLeave` e `onWindowChange`. Consente anche le azioni delle regole che leggono il testo di un elemento. |
| `actions` | Agire sullo schermo: le azioni degli elementi, `item:focus()`, `item:setText()`, `item:tap()` e gli altri tocchi, `sf.screen.click`, `sf.touch`, `sf.keys.type`, `sf.keys.press`, le azioni delle regole diverse dalla lettura vocale e `buttonActions`. |
| `speech` | `sf.speak`, `sf.message`, `sf.speech.stop`, `sf.braille.show`, `sf.feedback.mute`, le regole che modificano un elemento, `sf.rules`, la modifica del parlato da un hook del parlato e l'hook `onSpeech`. |
| `passwords` | Il testo dei campi password, negli elementi e negli eventi, e *Versione 11:* dei contenuti degli appunti contrassegnati come sensibili, come una password copiata, in `sf.clipboard`. Senza questa autorizzazione quel testo vale `nil`. *Versione 14:* mentre SandFly può leggere un contenuto di questo tipo, una macro si ferma a un passaggio con `{clipboard}` o la cui condizione dipende da esso, non viene eseguita quando la sua condizione dipende da esso e attende a **Attendi finché** un altro contenuto degli appunti. |
| `input` | I comandi con un proprio `gesture`, `keys`, `menu` o `control`, `sf.bind`, `sf.unbind`, `navigation`, `readingControls`, `sf.commands.run`, `sf.keys.passAll`, l'hook `onActions` e le azioni nelle regole. *Versione 6:* i comandi che non hanno assegnazioni proprie possono essere eseguiti senza autorizzazione. Prima tutti i comandi richiedevano `input`. |
| `network` | `sf.fetch` e `sf.translate`. |
| `clipboard` | `sf.clipboard`. *Versione 11:* uno script per app specifiche riceve anche ciò che hanno copiato altre app, mentre una delle sue app è in primo piano. |
| `system` | `sf.system`, `sf.resume`, `sf.device.setVolume`, `sf.device.setRingerMode`, `sf.device.set` e `sf.device.media`. |
| `notifications` | L'hook `onNotification`, che riceve le notifiche di ogni app. |
| `events` | L'hook `onEvent`, che riceve ogni evento di accessibilità di ogni app, compresa la digitazione. |
| `dialogs` | `sf.ui`. |
| `files` | *Versione 8.* `sf.files`. Consulta [Archiviazione condivisa](#shared-storage). |
| `java` | Il modulo `java` di LuaJava. Consulta [Java](#java). |

Suoni, toni e vibrazione, `sf.speech.isSpeaking`, lettura delle informazioni del dispositivo, archiviazione, impostazioni, timer, `sf.text`, `sf.readFile`, `require`, `sf.commands.list`, scrittura nel log, JSON e traduzioni non richiedono autorizzazioni. Lo stesso vale per `sf.app()` in uno script con `apps`.

SandFly indica che `passwords`, `network`, `clipboard`, `system`, `notifications`, `events`, `dialogs`, `files` e `java` sono autorizzazioni da concedere soltanto a script attendibili. SandFly rifiuta un manifest che contiene `navigation` o `readingControls`, o comandi con un proprio `gesture`, `keys`, `menu` o `control`, senza `input`.

### Java {#java}

Con l'autorizzazione `java`, uno script dispone del [modulo `java`](https://luajava.iroiro.party/api.html) di LuaJava: `java.import`, `java.new`, `java.proxy` e le altre funzioni. Può chiamare qualsiasi classe Java in SandFly, con tutti gli accessi di SandFly, in qualsiasi app, senza limitazioni imposte da altre autorizzazioni. Le operazioni che `sf` non offre richiedono questa autorizzazione, per esempio salvare una cattura dello schermo in un file o condividere un file con un'altra app.

Questo vale anche per l'archiviazione condivisa. Dopo che l'utente concede a SandFly l'autorizzazione Accesso a tutti i file per uno script con l'autorizzazione `files`, anche il codice Java di ogni script con l'autorizzazione `java` può accedervi. Prima che l'utente conceda l'autorizzazione, SandFly elenca quegli script. Uno script che usa l'archiviazione condivisa chiede `files`, con o senza `java`, perché SandFly apre l'impostazione di Android soltanto per quell'autorizzazione.

```lua
local Build = java.import('android.os.Build')
sf.speak('This is a ' .. Build.MODEL)
```

Le chiamate allo script tengono occupato lo stato Lua. Se un altro thread chiama un metodo di un oggetto Java creato con `java.proxy`, deve attendere che termini la chiamata corrente allo script. Evita di attendere nello script operazioni che richiedono il thread principale di SandFly. Dopo che lo script è stato scaricato, la chiamata a un metodo di un oggetto creato con `java.proxy` non esegue operazioni e restituisce `nil`, 0 o `false`. Rimuovi quindi tutto ciò che lo script ha registrato in Android prima che venga scaricato, per esempio in `onAppLeave`.

In uno script [caricato su richiesta](#scripts-loaded-on-demand), ogni oggetto creato con `java.proxy` mantiene lo script caricato fino al termine della prima chiamata a uno dei suoi metodi, o per 30 secondi, per un massimo di 100 oggetti contemporaneamente. Un listener che resta registrato richiede uno script privo di `onDemand`. Una tabella o una funzione passata direttamente a un metodo Java non mantiene caricato lo script. In questi casi usa `java.proxy`.

## Regole {#rules}

Una regola modifica un elemento senza eseguire codice. Le regole sono il modo meno oneroso per correggere un'app e continuano a funzionare mentre il codice dello script è occupato. Le regole che modificano un elemento richiedono l'autorizzazione `speech`. Le regole con azioni richiedono `input`.

```lua
rules = {
  { id = 'send_button', label = 'Send' },
  { match = { className = 'ImageView', parentId = 'toolbar' }, hide = true },
  { id = 'row', group = true, hint = 'Double-tap to open' },
},
```

Una regola identifica il proprio elemento con `id`, con `match` o con entrambi:

*   `id` è l'ID della vista dell'elemento, nella forma breve (`send_button`) o nella forma completa (`com.example:id/send_button`).
*   `match` è una [query](#queries).

`window` limita una regola alle finestre il cui titolo contiene il testo, ignorando la differenza tra maiuscole e minuscole, e `activity` a un'attività il cui nome di classe termina con quel testo. Una regola con `activity` si applica anche finché l'attività non è ancora nota, come descritto in [Dove viene eseguito uno script](#where-a-script-runs).

Una regola deve impostare almeno uno di questi campi:

| Campo | Valore | Effetto |
|---|---|---|
| `label` | testo | Il nome che SandFly legge per l'elemento, al posto del nome fornito dall'app. |
| `speak` | testo | Tutto ciò che SandFly dice per l'elemento, al posto di nome, ruolo e stato. |
| `hide` | `true` o `'all'` | `true` nasconde l'elemento, così gli scorrimenti lo saltano. `'all'` nasconde anche gli elementi al suo interno. L'elemento nascosto resta sullo schermo, perciò uno script può fare clic su di esso. |
| `silence` | `true` o `'all'` | `true` fa omettere a SandFly i cambiamenti, le selezioni e gli annunci dell'elemento, per esempio gli aggiornamenti di una barra di avanzamento. `'all'` silenzia anche gli elementi al suo interno, come il cursore in una riga raggruppata. Quando selezioni l'elemento, SandFly lo legge comunque. |
| `role` | testo | Il ruolo dell'elemento, per esempio `'button'`. Un ruolo sconosciuto genera un errore che elenca i ruoli. |
| `state` | testo | Lo stato dell'elemento, per esempio `'Selected'`. |
| `hint` | testo | Il suggerimento d'uso. |
| `heading` | `true` o `false` | Indica se l'elemento è un'intestazione. |
| `group` | `true` | Legge l'elemento e tutto ciò che contiene come un solo elemento. Se l'elemento ha una descrizione o un testo proprio, legge quello e omette il testo degli elementi interni. |
| `readBefore`, `readAfter` | ID o query | Sposta l'elemento nell'ordine di lettura subito prima o subito dopo un altro elemento. Usane uno solo. |
| `activate` | query | L'elemento interno premuto con un doppio tocco, per esempio la parte di un post raggruppato che apre il post. |
| `liftToActivate` | `true` | Attiva l'elemento quando sollevi il dito dopo averlo toccato, come fa **Solleva il dito per attivare**, qualunque sia il valore di quell'impostazione. |
| `longPressAfter` | numero | Per un elemento con `liftToActivate`, un numero di millisecondi da 100 a 10.000. Se tieni il dito sull'elemento per quel tempo, esegui una pressione prolungata. Sollevando il dito dopo, non esegui altre azioni. Gli elementi privi di pressione prolungata restano come sono. |
| `touchToActivate` | `true` | Attiva l'elemento toccandolo sullo schermo, senza inviare il clic di accessibilità, per i controlli che ignorano quel clic. Richiede Android 11 o successivo. Nelle versioni precedenti, SandFly fa clic sull'elemento come di consueto. |
| `read` | lista | *Versione 6.* Ciò che SandFly legge per l'elemento al posto dell'annuncio abituale, in un massimo di 12 parti separate da virgole. Consulta la descrizione qui sotto. |
| `actions` | lista | Fino a 10 voci da aggiungere al menu Azioni dell'elemento. Consulta [Azioni nelle regole](#actions-in-rules). |
| `buttonActions` | `true` | *Versione 6.* Quando si apre il menu Azioni dell'elemento, vi aggiunge ogni pulsante al suo interno, identificandolo con la descrizione, il testo o il primo testo al suo interno: fino a 20 pulsanti e fino a 8 livelli di profondità. Per un pulsante dentro un altro, usa soltanto quello esterno. Richiede `actions` e `input`. |
| `skipButtons` | lista di testi | *Versione 6.* Fino a 20 testi dei pulsanti che `buttonActions` deve omettere. Un pulsante viene omesso se il nome ne contiene uno, ignorando maiuscole e minuscole. |

Ogni parte di `read` è una delle seguenti, con `before` e `fromAbove` facoltativi:

*   `{ path = { 2, 1 } }`: l'elemento raggiunto seguendo quei numeri di elementi figli, contati da 1, a partire dall'elemento della regola. Contano solo gli elementi visibili, in ordine di lettura, come elencati in **Elementi interni** di **Esamina elemento selezionato**. Fino a 12 numeri.
*   `{ from = query }`: il primo elemento che la query trova dentro l'elemento. `{ from = {} }` è il testo proprio dell'elemento.
*   `before = 'in reply to'` viene pronunciato prima della parte.
*   `fromAbove = true` riempie una parte vuota prendendola dal più vicino dei 4 elementi precedenti dello stesso elenco che la contiene, per esempio il mittente di un messaggio di chat.

```lua
{ id = 'message_row', read = {
  { from = 'sender', fromAbove = true },
  { from = 'body' },
  { from = 'time', before = 'sent' },
} }
```

Quando più regole corrispondono a un elemento, per ogni campo prevale la prima regola che lo imposta. `group`, `liftToActivate` e `touchToActivate` si applicano se almeno una regola li imposta. Le regole degli script per le singole app precedono quelle degli script per tutte le app. Poi vale l'ordine degli script impostato con **Esegui prima** ed **Esegui dopo** nelle relative pagine. In uno script, le regole di `sf.rules.add` precedono quelle del manifest.

Un manifest può avere fino a 500 regole, di cui 100 con `match`.

### Azioni nelle regole {#actions-in-rules}

```lua
{
  id = 'message_row',
  actions = {
    { title = 'Archive', click = 'archive_button' },
    { title = 'Read time', speak = { textOf = 'timestamp' } },
  },
}
```

Ogni azione ha un `title` e uno di questi campi:

| Campo | Valore | Funzione |
|---|---|---|
| `click`, `longClick` | ID o query | Fa clic o esegue un clic prolungato sull'elemento. |
| `touchHold` | ID o query | *Versione 6.* Mantiene un tocco sull'elemento per un secondo, inoltrandolo all'app come un doppio tocco con il dito mantenuto appoggiato. Serve per i pulsanti che reagiscono solo a un tocco mantenuto, come un pulsante Mi piace che mostra le reazioni. |
| `focus` | ID o query | Sposta il focus di SandFly sull'elemento. |
| `scrollForward`, `scrollBackward` | ID o query | Fa scorrere l'elemento avanti o indietro. |
| `speak` | testo o `{ textOf = item }` | Legge il testo, oppure il testo di un elemento identificato per ID o query. `textOf` richiede `screen`. |
| `steps` | lista | *Versione 6.* Fino a 10 passaggi eseguiti in ordine. Consulta la descrizione qui sotto. |

Tutti i campi tranne `speak` richiedono l'autorizzazione `actions`. *Versione 5:* `first = true` colloca l'azione prima di quelle dell'app: `{ title = 'Archive', click = 'archive_button', first = true }`. Altrimenti, le azioni dello script seguono quelle dell'app.

SandFly cerca l'elemento all'interno di quello a cui appartiene il menu Azioni, poi nell'intera finestra. Se l'elemento non può eseguire l'azione, per esempio se è il testo di un pulsante, la esegue l'elemento contenitore più vicino che la supporta, fino a 6 livelli più in alto. Se SandFly non trova l'elemento, riproduce un suono e scrive un avviso nel log. In un elenco in cui ogni riga ha lo stesso pulsante, la ricerca nell'intera finestra trova il pulsante della prima riga. In quel caso usa l'[hook `onActions`](#hooks) e cerca a partire dalla riga.

*Versione 6.* Ogni passaggio di `steps` è `{ click = item, where = 'item' }`, oppure usa `longClick`, `touchHold`, `focus`, `scrollForward` o `scrollBackward` al posto di `click`. `item` è una query, una lista di massimo 6 query provate in sequenza o `{}` per l'elemento dell'azione stessa. `where = 'item'`, il valore predefinito, cerca l'elemento dentro quello dell'azione. `where = 'screen'` lo cerca in qualsiasi finestra dell'app, per esempio una voce del menu aperto dal passaggio precedente. SandFly chiude prima il proprio menu Azioni. Ogni passaggio aspetta fino a 2 secondi il proprio elemento. Se non lo trova e un passaggio precedente è stato eseguito, SandFly preme Indietro, poi riproduce un suono. Se nessun passaggio è stato eseguito, riproduce solo il suono.

```lua
{ title = 'Add to queue', steps = {
  { longClick = {} },
  { click = { text = 'Add to queue' }, where = 'screen' },
} }
```

*Versione 8.* Un passaggio può anche essere `{ command = id }`, che esegue un comando di SandFly, per esempio `'QUICK_SETTINGS'` o `'BACK'`, come fa [`sf.commands.run`](#run-sandfly-commands), con le autorizzazioni richieste dal comando. Il passaggio dopo un comando aspetta fino a 3 secondi il proprio elemento, perché il comando può aprire una finestra, per esempio Impostazioni rapide. Un'azione con un comando che `sf.commands.run` non può eseguire, con una macro o con il menu Azioni non fa nulla e SandFly scrive un avviso nel log.

```lua
{ title = 'Hotspot', steps = {
  { command = 'QUICK_SETTINGS' },
  { click = { contentDescription = 'Hotspot' }, where = 'screen' },
  { command = 'BACK' },
} }
```

### Trova i dettagli di un elemento {#find-the-details-of-an-item}

Per scrivere una regola o una query ti servono l'ID, la classe, il ruolo e i testi dell'elemento. Li puoi vedere con questi comandi, nella categoria **Impostazioni sviluppatore** di **Comandi**. Assegnali a un gesto o aggiungili al menu SandFly:

*   **Esamina elemento selezionato** apre la finestra **Dettagli elemento** dell'elemento selezionato. In **Elementi interni** trovi gli elementi al suo interno in ordine di lettura, ognuno con il livello (1 per gli elementi figli diretti), la classe, l'indicazione se è cliccabile e i testi. Puoi così distinguere un testo da un pulsante con lo stesso testo. In **Proprietà** trovi stati, azioni, posizione nell'elenco, limiti sullo schermo, finestra e profondità dell'elemento.
*   **Copia dettagli elemento** copia gli stessi dettagli come testo.
*   **Copia albero della schermata** copia ogni elemento della finestra, dopo alcune righe che indicano app, attività e titolo della finestra. Viene copiata una riga per elemento, in ordine, con ogni elemento prima di quelli al suo interno. Ogni riga contiene il livello (0 per l'elemento radice della finestra), classe, ID, ruolo, stati, testi, azioni con nome e regole dello script che si applicano, per esempio `level 5: Button; id: send; clickable, focusable; description: Send`. Ogni elemento è figlio dell'elemento nella riga precedente più vicina con un numero di livello inferiore.

## Query {#queries}

Una query trova elementi nelle regole, nelle voci di navigazione e nel codice. Può essere un ID come testo o un record con uno o più campi tra i seguenti. Un elemento deve corrispondere a tutti i campi indicati.

| Campo | Corrispondenza |
|---|---|
| `id` | L'ID della vista. Un ID breve (`send`) corrisponde alla fine dell'ID completo dopo `:id/`. Un ID con `:` deve corrispondere esattamente. |
| `text` | Il testo esatto dell'elemento. |
| `textContains` | Parte del testo o della descrizione del contenuto, ignorando maiuscole e minuscole. |
| `contentDescription` | La descrizione esatta del contenuto. |
| `className` | La parte finale del nome della classe, quindi `'Button'` corrisponde a `android.widget.Button`. |
| `role` | Il ruolo derivato dalla classe dell'elemento, per esempio `'button'` o `'check_box'`, come restituito dal campo `role` di un elemento. |
| `clickable` | `true` o `false`. |
| `parentId` | L'ID della vista genitore, breve o completo. |
| `inside` | Una query a cui deve corrispondere uno degli elementi che contengono l'elemento: il genitore, il genitore del genitore e così via. `{ className = 'Button', inside = { textContains = 'play video' } }` corrisponde a ogni pulsante nella riga di un video, escludendo la riga stessa. `inside` non può contenere `inside` o `has`. *Versione 2:* una lista di un massimo di 4 query. A ciascuna deve corrispondere uno degli elementi che contengono l'elemento. `{ clickable = true, inside = { { clickable = true }, { id = 'results' } } }` corrisponde a ogni elemento cliccabile dentro un altro elemento cliccabile nell'elenco `results`, escludendo le righe dell'elenco. |
| `has` | Una query a cui deve corrispondere uno degli elementi interni all'elemento, fino a 6 livelli di profondità e 60 elementi, a partire dai più vicini. `{ parentId = 'results', has = { textContains = 'Subscribe to' } }` corrisponde a una riga di un elenco che contiene un pulsante di iscrizione. `has` non può contenere `has` o `inside`. *Versione 6:* `hasDepth`, da 1 a 6, limita il numero di livelli controllati. Con 1 vengono considerati solo gli elementi figli diretti, così corrisponde una riga di un elenco lasciando fuori la scheda che contiene l'elenco. |
| `checkable`, `checked`, `longClickable`, `focusable`, `focused`, `selected`, `enabled`, `editable`, `scrollable`, `visible`, `heading`, `password` | *Versione 2.* `true` o `false`. `{ className = 'CheckBox', checked = false }` corrisponde alle caselle di controllo non selezionate. |
| `hint`, `stateDescription` | *Versione 6.* Il suggerimento o lo stato esatto. |
| `contains` | *Versione 6.* Parte del testo, della descrizione del contenuto, del suggerimento, dello stato o del suggerimento a comparsa, ignorando maiuscole e minuscole, come nella verifica di una macro con **Qualsiasi testo**. Con `field`, cerca la parte in quel solo testo. |
| `matches` | *Versione 6.* Un'espressione regolare trovata nel testo, nella descrizione del contenuto, nel suggerimento, nello stato o nel suggerimento a comparsa, ignorando maiuscole e minuscole, come fa la casella **Espressione regolare** nella verifica di una macro. Con `field`, cerca in quel solo testo. `{ matches = '^new post$', field = 'contentDescription' }` corrisponde a un elemento descritto esattamente come «New post». I gruppi ripetuti non possono contenere ripetizioni o `\|` e la ricerca si limita ai primi 1.000 caratteri del testo. |
| `field` | *Versione 6.* Il solo testo in cui `contains` e `matches` cercano, come **Cerca in** nella verifica di una macro: `'text'`, `'contentDescription'` (o `'description'`), `'hint'`, `'stateDescription'` (o `'state'`), `'tooltip'` o `'id'`. Un ID viene confrontato con e senza il pacchetto, perciò `'^send$'` corrisponde a `com.example:id/send`. |
| `kind` | *Versione 6.* Un tipo di elemento delle macro o una lista di tipi, che l'elemento deve soddisfare tutti: `'clickable'`, `'longClickable'`, `'editable'`, `'scrollable'`, `'adjustable'`, `'checkable'`, `'checked'`, `'selected'`, `'heading'` o `'enabled'`. La corrispondenza funziona come nella verifica di una macro. Per `'clickable'` e `'longClickable'` conta anche un elemento contenitore fino a 6 livelli più in alto che supporta rispettivamente il clic o il clic prolungato, dato che il testo di un pulsante è spesso un elemento al suo interno. `'scrollable'` corrisponde a un elemento con un'azione di scorrimento. `'adjustable'` corrisponde a un cursore o a una barra di avanzamento. `{ contains = 'new post', field = 'description', kind = 'clickable' }` equivale alla verifica della macro «Elemento sullo schermo: new post (Descrizione), Cliccabile». |

I campi di testo confrontano il testo dell'elemento senza rimuovere gli spazi iniziali e finali, eccetto `contains` e `matches`, che li rimuovono. Una query nel manifest richiede almeno un campo. Le query nel codice vengono verificate quando vengono usate. Un `kind` o `field` sconosciuto o un'espressione regolare che SandFly non può usare genera un errore.

## Elementi {#items}

Gli hook, i comandi, le azioni e `sf.screen` restituiscono elementi. Un elemento è un'istantanea: i suoi campi non cambiano al cambiare dello schermo. Chiama `item:refresh()` per ottenere una nuova istantanea. Un campo assente nell'elemento vale `nil`.

*Versione 10.* Gli elementi passati a `onFocus`, `onActions` e ai controlli di lettura con azioni recuperano ogni campo da SandFly al primo utilizzo nello script. Un campo usato per la prima volta dopo `item:refresh()` o dopo che un'altra chiamata ha restituito lo stesso elemento ha quindi il valore più recente. `rawget` e `next` su un elemento del genere restituiscono solo i campi usati fino a quel momento. `pairs` e `json.encode` li restituiscono tutti. SandFly conserva gli ultimi 500 elementi forniti a uno script. Un campo usato per la prima volta dopo che il relativo elemento è stato scartato vale `nil`.

| Campo | Valore |
|---|---|
| `text`, `contentDescription`, `hint`, `stateDescription` | Testo. Il testo di un campo password è `nil` senza l'autorizzazione `passwords`. |
| `id` | L'ID completo della vista, ad esempio `com.example:id/send`. |
| `className`, `packageName` | Testo. |
| `role` | Il ruolo ricavato dalla classe dell'elemento, ad esempio `'button'`, `'edit_text'` o `'none'`. |
| `windowId`, `childCount` | Numeri. |
| `bounds` | `{ left, top, right, bottom }`, in pixel dello schermo. |
| `selectionStart`, `selectionEnd` | La selezione in un campo di testo, con posizioni a partire da 0, oppure -1. |
| `checkable`, `checked`, `clickable`, `longClickable`, `focusable`, `focused`, `accessibilityFocused`, `selected`, `enabled`, `editable`, `password`, `scrollable`, `visible`, `heading` | `true` o `false`. `focused` indica il focus di input e `accessibilityFocused` quello di SandFly. |
| `actions` | Un elenco di `{ id, label }`: le azioni dell'elemento che hanno un'etichetta o un nome in `item:perform`. |
| `roleDescription` | *Versione 2.* Il ruolo assegnato dall'app, ad esempio `"tab"` su una pagina web. |
| `error` | *Versione 2.* Il testo dell'errore di un campo. |
| `tooltip`, `paneTitle`, `containerTitle` | *Versione 2.* Testo. |
| `uniqueId` | *Versione 2.* Un ID che resta invariato finché esiste l'elemento, da Android 13. |
| `multiLine`, `dismissable`, `contentInvalid`, `textSelectable`, `importantForAccessibility`, `screenReaderFocusable` | *Versione 2.* `true` o `false`. |
| `maxTextLength`, `inputType`, `drawingOrder` | *Versione 2.* Numeri. |
| `liveRegion` | *Versione 2.* `'polite'`, `'assertive'` o `nil`. |
| `range` | *Versione 2.* Per cursori e barre di avanzamento: `{ min, max, current, type }`, dove `type` è `'integer'`, `'float'`, `'percent'` o `'indeterminate'`. |
| `collection` | *Versione 2.* Per elenchi, griglie e tabelle: `{ rows, columns, hierarchical }`. |
| `collectionItem` | *Versione 2.* Per righe e celle: `{ row, column, rowSpan, columnSpan, heading, rowTitle, columnTitle }`. `row` e `column` contano da 1. |

`a == b` è vero quando due istantanee rappresentano lo stesso elemento. `tostring(item)` restituisce il primo campo disponibile tra testo, descrizione, ID e classe.

### Leggere gli elementi correlati {#reading-around-an-item}

Queste funzioni richiedono l'autorizzazione `screen`.

* `item:parent()` restituisce l'elemento genitore oppure `nil`.
* `item:children()` restituisce l'elenco dei figli diretti. `item:child(index)` ne restituisce uno, con indice a partire da 1.
* `item:find(query)` restituisce il primo elemento che soddisfa la [query](#queries), cercando nell'elemento stesso e in tutti quelli al suo interno, oppure `nil`. `item:findAll(query, limit)` restituisce fino a `limit` elementi, 50 se omesso, al massimo 200.
* `item:refresh()` restituisce una nuova istantanea, oppure `nil` se l'elemento è scomparso.
* `item:labeledBy()` e `item:labelFor()` *Versione 2* restituiscono rispettivamente l'elemento che fa da etichetta all'elemento corrente e l'elemento a cui quello corrente fa da etichetta, oppure `nil`.
* `item:recognizeText()` *Versione 2* [riconosce il testo](#recognizing-text) nella parte dello schermo occupata dall'elemento.

### Agire su un elemento {#acting-on-an-item}

Queste chiamate richiedono l'autorizzazione `actions`. [Attendono](#waiting) il risultato e restituiscono `true` o `false`. Dove lo script non può attendere, ad esempio in un hook del parlato, eseguono comunque l'azione e restituiscono `nil`.

* `item:click()`, `item:longClick()`, `item:scrollForward()` e `item:scrollBackward()` eseguono l'azione.
* `item:showOnScreen()`, `item:expand()`, `item:collapse()` e `item:dismiss()` *Versione 2* eseguono l'azione.
* `item:focus()` sposta il focus di SandFly sull'elemento.
* `item:setText(text)` sostituisce il testo di un campo di testo modificabile.
* `item:setSelection(start, end)` *Versione 2* seleziona il testo in un campo di testo o sposta il cursore quando ometti `end`. Le posizioni partono da 0.
* `item:moveCursor(unit, direction, extend)` *Versione 2* sposta il cursore per `'character'` (predefinito), `'word'`, `'line'`, `'paragraph'` o `'page'`. `direction` è `'next'` (predefinito) o `'previous'`. `extend = true` seleziona il testo attraversato.
* `item:setProgress(value)` *Versione 2* imposta un cursore su un numero compreso tra `range.min` e `range.max`.
* `item:scrollTo(row, column)` *Versione 2* scorre un elenco o una griglia su una riga e una colonna, contate da 1.
* `item:nextHtmlElement(element, direction)` *Versione 2* passa nel contenuto web all'elemento successivo o precedente del tipo indicato, come `'HEADING'`, `'LINK'`, `'BUTTON'`, `'LANDMARK'` o `'TABLE'`.
* `item:tap()`, `item:doubleTap()` e `item:longPress(ms)` *Versione 2* toccano il centro dell'elemento sullo schermo come farebbe un dito, per gli elementi senza azione di clic. `ms` vale 1.000 se omesso. Funzionano come [`sf.touch`](#touch-and-keys) e generano un errore se l'elemento non ha una posizione sullo schermo.
* `item:perform(action, args)` esegue un'azione per nome, per l'etichetta di un'azione personalizzata (ignorando maiuscole e minuscole) o per numero:
    * Senza `args`: `click`, `longClick`, `scrollForward`, `scrollBackward`, `expand`, `collapse`, `dismiss`, `copy`, `cut`, `paste` e `select`. *La versione 2* aggiunge `clearSelection`, `focusInput`, `clearFocus`, `showOnScreen`, `scrollUp`, `scrollDown`, `scrollLeft`, `scrollRight`, `pageUp`, `pageDown`, `pageLeft`, `pageRight`, `contextClick`, `imeEnter`, `pressAndHold`, `showTooltip`, `hideTooltip` e `showTextSuggestions`.
    * *Versione 2*, con `args`: `setText` (`text`), `setSelection` (`start`, `end`), `setProgress` (`value`), `scrollToPosition` (`row`, `column`, da 1), `nextAtGranularity` e `previousAtGranularity` (`unit`, `extend`), e `nextHtmlElement` e `previousHtmlElement` (`element`).

```lua
local field = sf.screen.find({ className = 'EditText', editable = true })
if field then
  field:setText('Hello')
  field:perform('imeEnter')
end
```

SandFly conserva gli ultimi 500 elementi usati da uno script. Usarne uno precedente genera l'errore «That item is no longer available».

## Attesa {#waiting}

Alcune chiamate attendono una risposta: le finestre di dialogo, `sf.fetch`, `sf.sleep`, le azioni sugli elementi, i tocchi e i tasti, `sf.commands.run`, `sf.screen.waitFor`, il riconoscimento del testo, `sf.translate`, `sf.speech.last`, `sf.widgets.text`, `sf.device.set`, `sf.system.openApp`, le azioni di sistema, `sf.playSound` e `sf.speak` quando usi l'opzione `wait`.

Uno script può attendere soltanto dove SandFly lo esegue come attività: il file principale, gli hook, esclusi i quattro hook del parlato e il gestore che restituisce le azioni in `onActions`, i comandi, le azioni, i timer, le callback delle finestre di dialogo e le funzioni passate a `sf.run`. Mentre un'attività attende, le altre attività dello script vengono eseguite. Anche le coroutine create dallo script possono attendere, all'interno di un'attività.

```lua
sf.onCommand('delete', function()
  if sf.ui.confirm('Delete the message?') then
    sf.screen.click('delete_button')
  end
end)
```

Quando lo script non può attendere, ad esempio in `onFocus`, che deve rispondere subito:

* Le azioni sugli elementi, i tocchi, i tasti, `sf.commands.run`, `sf.device.set`, `sf.system.openApp`, le azioni di sistema e `sf.playSound` agiscono comunque e restituiscono `nil`.
* Le altre chiamate che richiedono un'attesa generano l'errore «This waits for an answer, so call it from an event handler, a command, a timer or sf.run».

Avvia un'attività con `sf.run(function() ... end)` per eseguire un'operazione che richiede un'attesa.

## Hook {#hooks}

Ogni hook accetta una funzione e restituisce una funzione che la rimuove nuovamente. Uno script può aggiungere diverse funzioni a un hook.

```lua
local stop = sf.onAppEnter(function(app) print(app.package) end)
stop() -- removes it
```

| Hook | Quando viene chiamato | Argomenti | Autorizzazione |
|---|---|---|---|
| `sf.onFocus` | Prima che SandFly legga un elemento con il focus. *Versione 10:* se fornisci un [filtro](#filters-on-items), solo per gli elementi accettati. | L'elemento e il testo che SandFly pronuncerà. | `screen` |
| `sf.onSpeech` | Prima che SandFly dica qualcosa. | Il testo. | `speech` |
| `sf.onNotification` | Prima che SandFly legga una notifica o un toast di qualsiasi app. | `{ package, toast, title, text, category }` e il testo. `toast` vale `true` per un toast. | `notifications` |
| `sf.onAnnouncement` | Prima che SandFly legga un annuncio di un'app in cui si esegue lo script. | `{ package, text }` e il testo. | `screen` |
| `sf.onAppEnter`, `sf.onAppLeave` | Quando lo script viene caricato o rimosso dalla memoria e, negli script per tutte le app, quando cambia l'app in primo piano. | `{ package, activity, window, meta }`, come restituito da `sf.app()` senza `label`. | `screen` per gli script per tutte le app |
| `sf.onWindowChange` | Quando una finestra si apre o cambia. | `{ package, activity, window, meta }`. | `screen` per script per tutte le app |
| `sf.onTextChange` | Quando cambia il testo in un campo di testo. | `{ package, node, text, before, from, added, removed, password }`. `before` è il testo prima della modifica. `from` è la posizione da cui è cambiato, a partire da 0. | `screen` |
| `sf.onContentChange` | 200 millisecondi dopo che parte dello schermo cambia, una volta per ciascuna app. | `{ package, node, changeTypes }`. | `screen` |
| `sf.onScroll` | *Versione 2.* 150 millisecondi dopo lo scorrimento di un elenco o di una pagina, per l'ultimo scorrimento. | `{ package, node, from, to, count, scrollX, scrollY, deltaX, deltaY }`. Se l'app li fornisce, `from` e `to` sono il primo e l'ultimo elemento mostrato, contati da 1, e `count` è il numero di elementi. | `screen` |
| `sf.onSelectionChange` | *Versione 2.* Quando il cursore si sposta o la selezione cambia in un testo. | `{ package, node, text, start, end, length, password }`. | `screen` |
| `sf.onClick`, `sf.onLongClick` | *Versione 2.* Quando qualcuno esegue un clic o un clic prolungato su un elemento. | `{ package, node }`. | `screen` |
| `sf.onInputFocus` | *Versione 2.* Quando un elemento riceve il focus di input, ad esempio un campo in cui digita la tastiera. | `{ package, node }`. | `screen` |
| `sf.onEvent` | Per ogni evento di accessibilità in ogni app. | `{ type, package, className, text, contentDescription, beforeText, password, windowId, time }`, con `changeTypes` per le modifiche a contenuto e finestre, e `notification` (come passato a `onNotification`) per le notifiche. `type` è il tipo di evento in lower camel case, ad esempio `'viewClicked'` o `'windowStateChanged'`. | `events` |
| `sf.onSettingChange` | Quando una delle impostazioni dello script cambia, per una modifica dell'utente o una chiamata a `sf.settings.set`. | La chiave e il nuovo valore. | nessuna |
| `sf.onButton` | Quando l'utente preme il pulsante di un'impostazione dello script. | La chiave. | nessuna |
| `sf.onAudioDevice` | *Versione 9.* Circa 1,5 secondi dopo la connessione o disconnessione di un'uscita audio, come cuffie Bluetooth o cablate. Non contano le uscite già collegate all'avvio di SandFly né quelle che si scollegano e ricollegano entro quell'intervallo. | `{ name, type, connected }`. `type` è `'bluetooth'`, che comprende gli apparecchi acustici, oppure `'wired'`, che comprende l'audio USB. `connected` vale `false` dopo la disconnessione. | nessuna |
| `sf.onActions` | Quando SandFly costruisce il menu Azioni di un elemento. *Versione 10:* se fornisci un [filtro](#filters-on-items), solo per gli elementi accettati. | L'elemento. Restituisci una lista di `{ title, run }`. | `input` |

`node` è l'elemento da cui proviene l'evento oppure `nil`. Il testo di un campo password vale `nil` senza l'autorizzazione `passwords`. Gli hook con `node` ricevono eventi solo dalle app in cui viene eseguito lo script. Gli eventi di SandFly stesso non raggiungono mai gli script. SandFly scarta gli eventi `onEvent` quando 100 sono già in attesa dello script.

`onAppEnter` viene eseguito anche al caricamento dello script, con l'app in primo piano. `onAppLeave` viene eseguito anche quando uno script con `apps` viene rimosso dalla memoria. In quel caso `onAppLeave` ha a disposizione 250 millisecondi.

`sf.onActions` risponde subito e non può attendere. Ogni funzione `run` viene chiamata con l'elemento ed eseguita come attività, quindi può attendere. Le azioni seguono quelle dell'app. *Versione 5:* con `first = true` ne collochi una prima di quelle dell'app. Per elencare tutte le azioni dello script prima di quelle dell'app, assegna a ciascuna `first = true`. L'ordine è lo stesso nel menu e nel controllo di lettura **Azioni**. La risposta deve arrivare entro 50 millisecondi, altrimenti il menu si apre senza le azioni dello script. Per tenere un elenco lungo fuori da Azioni, usa un [controllo di lettura con azioni](#reading-controls-with-actions).

```lua
-- Needs screen, actions and input.
sf.onActions(function(row)
  local reply = row:find('reply_button')
  if reply then
    return { { title = 'Reply', first = true, run = function() reply:click() end } }
  end
end)
```

### Filtri sugli elementi {#filters-on-items}

*Versione 10.* `sf.onFocus` e `sf.onActions` accettano un filtro prima della funzione: `sf.onFocus(filter, fn)`. La funzione viene chiamata solo per gli elementi con un ID accettato dal filtro. SandFly non chiama lo script per un elemento che nessuna funzione dell'hook accetta. Senza filtro, la funzione viene chiamata per ogni elemento e SandFly chiama lo script per ogni elemento.

| Chiave | Valore | Accetta un elemento |
|---|---|---|
| `id` | testo o un elenco di testi | il cui ID è uno di questi. Un ID senza due punti viene confrontato con la parte successiva a `:id/`, come nelle regole. |
| `idContains` | testo o un elenco di testi | il cui ID contiene uno dei valori, rispettando maiuscole e minuscole. |

Un filtro richiede `id`, `idContains` o entrambi, ciascuno con un massimo di 100 valori di testo. Un elemento senza ID è escluso, e senza l'autorizzazione `screen` sono esclusi tutti gli elementi.

```lua
sf.onFocus({ id = 'timestamp' }, function(item, text)
  return { before = 'Sent' }
end)
```

### Hook del parlato {#speech-hooks}

`onFocus`, `onSpeech`, `onNotification` e `onAnnouncement` possono cambiare ciò che SandFly pronuncia. Restituisci:

* Un testo, o `{ speak = text }`, per pronunciarlo al posto del testo originale.
* `{ before = text, after = text }` per aggiungere testo prima e dopo, separato da spazi.
* `false` o `{ silent = true }` per non parlare.
* Nessun valore, per lasciare il testo com'è.

```lua
sf.onFocus(function(item, text)
  if item.id and item.id:find(':id/timestamp$') then
    return { before = 'Sent' }
  end
end)
```

Per modificare il parlato serve l'autorizzazione `speech`. Quando più funzioni o script modificano lo stesso parlato, ciascuno riceve il testo prodotto dal precedente. Passano prima gli script dell'app, poi si segue l'ordine impostato con **Esegui prima** ed **Esegui dopo**.

SandFly attende al massimo 30 millisecondi per tutti gli hook del parlato, poi parla senza applicarli. Mantienili rapidi. Non possono [attendere](#waiting). Vengono eseguiti prima delle altre operazioni in coda, ma non possono interrompere il codice Lua già in esecuzione. Se lo script sta facendo qualcosa di più lungo, come eseguire un comando, SandFly non attende. [`sf.text.edit`](#text) applica le modifiche al parlato definite nel generatore di script.

## Comandi {#commands}

Un comando è qualcosa che l'utente esegue: con un gesto, i tasti, il menu SandFly, un controllo di lettura o un'assegnazione in **Comandi**. Dichiara ogni comando nel manifest, quindi gestiscilo nel codice:

```lua
commands = {
  { id = 'unread', title = 'Next unread', gesture = 'swipeUpThenRight', keys = 'sf+u' },
  { id = 'summary', title = 'Read summary', menu = true },
  { id = 'messages', title = 'Messages', control = true },
  { id = 'search', title = 'Search' },
},
```

| Campo | Significato |
|---|---|
| `id` | Obbligatorio. Un identificatore univoco nello script, con lettere, cifre, `.`, `-` e `_`, fino a 64 caratteri. |
| `title` | Obbligatorio. Il nome che l'utente vede, in **Comandi**, nel menu SandFly e nei controlli di lettura. |
| `gesture` | Un nome di gesto o un elenco di nomi. I nomi sono elencati in [Gesti](#gestures). |
| `keys` | Una combinazione di tasti o un elenco di combinazioni. Consulta [Tasti](#keys). |
| `menu` | `true` aggiunge il comando al menu SandFly. |
| `control` | `true` lo aggiunge ai controlli di lettura. Scorrendo verso l'alto o verso il basso con il controllo selezionato viene eseguito il comando con `direction` impostato rispettivamente su `'previous'` o `'next'`. |
| `overKeyboard` | *Versione 7.* `true` permette di eseguire il comando da un'assegnazione in **Comandi** mentre è visualizzata la tastiera braille sullo schermo e consente ai suoi tocchi di raggiungere l'app sotto la tastiera. Consulta [Sopra la tastiera braille](#over-the-braille-keyboard). |

Un comando con `gesture`, `keys`, `menu` o `control` richiede l'autorizzazione `input`. *Versione 6:* un comando con solo `id` e `title` non richiede autorizzazioni. Nelle versioni precedenti ogni comando richiedeva `input`. Uno script che esegue un'operazione tramite il proprio comando, ad esempio accende la torcia, elenca solo le autorizzazioni per quell'operazione. Un manifest può contenere fino a 50 comandi.

`sf.onCommand(id, fn)` gestisce un comando e restituisce una funzione che rimuove il gestore. Genera un errore per un ID che il manifest non dichiara. Un comando non fa nulla finché non ha un gestore.

```lua
sf.onCommand('unread', function(event)
  -- event.id, event.via, event.direction, event.node
end)
```

La funzione riceve un record con questi campi:

* `id`: l'ID del comando.
* `via`: `'gesture'`, `'keys'`, `'menu'`, `'control'` o `'command'` per un'assegnazione in **Comandi**.
* `direction`: `'next'` o `'previous'` per un controllo di lettura, altrimenti `nil`.
* `node`: l'elemento con il focus. Per il menu SandFly, l'elemento su cui è stato aperto il menu. Vale `nil` senza l'autorizzazione `screen`.

Restituisci `false` prima di effettuare chiamate che attendono, così SandFly esegue l'azione che il gesto o i tasti avrebbero senza lo script.

Mentre lo script è in esecuzione, i suoi tasti hanno la precedenza su quelli di SandFly. La priorità dei suoi gesti rispetto a quelli di SandFly segue l'ordine scelto dall'utente in **Gesti** > **Ordine dei gesti**. Per impostazione predefinita vengono dopo il profilo dei gesti in uso e prima di **Gesti sugli elementi**, **Gesti nelle app** e della schermata **Gesti**. Il gesto assegnato a **Attiva o disattiva tutti gli script** non viene mai inoltrato agli script. Quando due script intercettano lo stesso gesto o gli stessi tasti, hanno precedenza gli script dell'app, poi si segue l'ordine impostato con **Esegui prima** ed **Esegui dopo** nelle pagine degli script. Nella pagina di uno script, l'utente può disattivare ciascun gesto e ciascuna assegnazione di tasti, o assegnarne altri.

*Versione 4.* Ogni comando di uno script attivo compare in **Comandi** > **Script**, nel gruppo con il nome dello script, per esempio **Hello**, con il titolo del comando, per esempio **Say hello**. Negli elenchi senza gruppi, l'etichetta completa è **Hello: Say hello**. Da qui l'utente può assegnarlo a un gesto, a una scorciatoia da tastiera, al menu SandFly, a un menu personalizzato, a un controllo di lettura personalizzato o ai gesti di un'app, come per i comandi di SandFly. In tal caso `event.via` vale `'command'`. Queste assegnazioni non compaiono nella pagina dello script.

Se un comando viene eseguito mentre il suo script è disattivato, in un'app in cui lo script non viene eseguito o in una schermata di SandFly, SandFly dice «Script non in esecuzione su questa schermata».

### Sopra la tastiera braille {#over-the-braille-keyboard}

*Versione 7.* Quando è visibile la tastiera braille sullo schermo, la modalità di input braille sullo schermo o la scrittura a mano, un comando assegnato in **Comandi** non viene eseguito. SandFly riproduce solo un suono, perché una finestra aperta sopra la tastiera la coprirebbe. Con `overKeyboard = true`, il comando viene eseguito sopra la tastiera braille sullo schermo. Resta indisponibile sopra l'input braille sullo schermo e la scrittura a mano. Usalo solo per comandi che non aprono finestre di dialogo, ad esempio per premere un pulsante. Le assegnazioni `gesture` e `keys` del manifest non sono soggette a questo blocco, con o senza `overKeyboard`.

Un tocco eseguito da un comando `overKeyboard` con `sf.touch` o `item:tap()` passa all'app sotto la tastiera braille senza digitare un punto, fino al rilascio del tocco. Passano soltanto i tocchi eseguiti dal gestore del comando, anche dopo un'[attesa](#waiting). I tocchi di hook, regole, timer e attività `sf.run` avviati dal gestore digitano punti, così come i tocchi di altri comandi.

### Tasti {#keys}

Puoi indicare una combinazione o due combinazioni consecutive separate da una virgola. In una combinazione i modificatori e il tasto sono uniti da `+`:

* `sf` è il modificatore SandFly. *Versione 2:* puoi ometterlo.
* I modificatori sono `shift`, `ctrl` (o `control`), `alt` e `meta` (o `search`).
* Il tasto è una lettera, una cifra o un simbolo (`.` `/` `;` `'` `-` `=` `[` `]` `\` `` ` ``), il nome di un tasto Android senza `KEYCODE_`, come `space`, `enter`, `tab` o `f5`, oppure uno fra `up`, `down`, `left`, `right`, `backspace`, `delete`, `esc`, `home`, `end`, `pageup`, `pagedown` e `return`.

Esempi: `'sf+shift+n'`, `'sf+t, s'`, `'k'`, `'shift+n'`, `'space'`, `'t, s'`. Solo la prima combinazione può includere `sf`. Nelle sequenze di due combinazioni, SandFly riproduce un suono dopo la prima e aspetta 3 secondi per la seconda. Se nessun comando è assegnato alla sequenza risultante, riproduce un altro suono.

*Versione 2.* Le combinazioni senza `sf` non si applicano quando un campo di testo ha il focus di input. Per queste combinazioni SandFly attende la risposta del comando fino a 30 millisecondi. Se entro quel tempo il comando restituisce `false` senza aver atteso, i tasti passano all'app. Altrimenti non passano e restituire `false` dopo quel tempo non ha effetto. Tenendo premuti i tasti esegui il comando a ogni ripetizione del tasto. Quando la navigazione con le frecce è attiva, intercetta i tasti freccia prima degli script.

### Assegnare gesti e tasti dal codice {#assign-gestures-and-keys-from-code}

`sf.bind(command, assignment)` aggiunge un gesto o una combinazione di tasti a un comando dichiarato e `sf.unbind(command, assignment)` la rimuove. `assignment` è `{ gesture = name }` o `{ keys = keys }`. La modifica viene conservata e compare nella pagina dello script. Entrambe le chiamate richiedono l'autorizzazione `input` e generano un errore negli script caricati su richiesta, se il comando non è dichiarato, o se il gesto o i tasti sono sconosciuti.

```lua
sf.bind('unread', { gesture = 'twoFingerSwipeUpThenRight' })
```

## Navigazione {#navigation}

```lua
navigation = {
  { title = 'Unread messages', match = { className = 'UnreadRow' } },
  { title = 'Headlines', id = 'headline' },
},
```

Ogni voce diventa un controllo di lettura con il proprio `title`. Quando il controllo è selezionato, gli scorrimenti verticali spostano il focus di SandFly all'elemento visibile successivo o precedente della finestra che corrisponde a `id`, `match` o entrambi. Se non c'è un elemento corrispondente, SandFly riproduce un suono. La navigazione richiede l'autorizzazione `input`. Un manifest può contenere fino a 20 voci.

## Controlli di lettura con azioni {#reading-controls-with-actions}

*Versione 8.* Un controllo di lettura con azioni funziona come il controllo **Azioni**, con azioni che lo script fornisce per l'elemento con il focus. Usalo per tenere un gruppo di azioni fuori dal controllo Azioni, per esempio i controlli di riproduzione per un messaggio vocale. Dichiara ogni controllo nel manifest e fornisci le azioni nel codice:

```lua
readingControls = {
  { id = 'audio', title = 'Audio controls' },
},
```

```lua
-- Needs screen, actions and input.
sf.onReadingControl('audio', function(row)
  local play = row:find({ textContains = 'Play' })
  local forward = row:find('forward_button')
  if not play or not forward then
    return nil
  end
  return {
    { title = 'Play', run = function() play:click() end },
    { title = 'Seek forward', run = function() forward:click() end },
  }
end)
```

| Campo | Significato |
|---|---|
| `id` | Necessario. Lettere, cifre, `.`, `-` e `_`, fino a 64 caratteri, univoci nel manifest. |
| `title` | Obbligatorio. Il nome del controllo di lettura. |

**`sf.onReadingControl(id, fn)`** fornisce le azioni del controllo `id`, che va dichiarato nel manifest. `fn` riceve l'elemento con il focus e restituisce una lista di `{ title, run }`, come [`sf.onActions`](#hooks), oppure `nil`. Se effettui una nuova chiamata con lo stesso `id`, sostituisci la funzione. La funzione restituita consente di rimuoverla.

* Il controllo compare fra i controlli di lettura solo durante l'esecuzione dello script e se per l'elemento con il focus `fn` restituisce almeno un'azione. Senza un elemento con il focus, il controllo non compare.
* Quando il controllo è selezionato, scorri verso il basso o verso l'alto per ascoltare l'azione successiva o precedente e tocca due volte per eseguire l'ultima azione pronunciata. Prima di uno scorrimento o dopo che il focus si è spostato, il doppio tocco attiva l'elemento.
* `fn` risponde subito e non può attendere. Deve rispondere entro 50 millisecondi, condivisi fra i controlli di lettura di tutti gli script per un gesto, altrimenti il controllo non viene proposto per l'elemento. SandFly conserva la risposta per un elemento per 1 secondo e più a lungo quando si esauriscono i 50 millisecondi. Ogni funzione `run` viene chiamata con l'elemento come attività, quindi può attendere.
* L'utente può disattivare o spostare ogni controllo in **Controlli di lettura**, dove compare sotto **Script** nel formato «Nome dello script: titolo». Se l'utente non lo sposta, il controllo compare dopo i controlli di SandFly e quelli personalizzati.

I controlli di lettura con azioni richiedono l'autorizzazione `input`. Un manifest può contenerne fino a 20. Serve Android 11 o successivo.

## Voce, suoni e vibrazione {#speech-sound-and-vibration}

**`sf.speak(text, options)`** pronuncia `text`. `options` è un record che può contenere uno o più campi:

* `interrupt` (booleano, predefinito `false`): interrompe prima il parlato in corso. Altrimenti il testo va in coda.
* `rate` e `pitch` (numeri da 0,25 a 4, predefinito 1): moltiplicano la velocità e il tono della voce impostati dall'utente.
* `language` (testo): un tag di lingua come `'de'`, per il testo.
* `wait` (booleano): [attende](#waiting) che venga pronunciato il testo e restituisce `true`, oppure `false` se è stato interrotto, silenziato o non pronunciato entro 2 minuti.

Il testo viene pronunciato durante la riproduzione multimediale, le chiamate, la registrazione dal microfono da parte di un'altra app e la dettatura. Se il parlato di SandFly è silenziato, il testo non viene pronunciato. Richiede `speech`.

```lua
-- In a command: wait for Done to be said, then play a sound.
sf.speak('Downloading', { interrupt = true })
if sf.speak('Done', { wait = true }) then sf.playSound('end') end
```

**`sf.message(text, options)`** *Versione 2* dice il testo e lo mostra su un display braille collegato. `interrupt` è `true` se omesso. Richiede `speech`.

**`sf.speech.stop()`** *Versione 2* interrompe ciò che SandFly sta dicendo. Richiede `speech`.

**`sf.speech.isSpeaking()`** *Versione 2* indica se SandFly sta parlando.

**`sf.speech.last()`** *Versione 2* [attende](#waiting) e fornisce il testo dell'ultima cosa che SandFly ha detto, oppure `nil` se non c'è testo. Richiede `screen`.

**`sf.braille.show(text)`** *Versione 2* mostra temporaneamente fino a 1.000 caratteri su un display braille collegato, come per gli annunci di SandFly. Richiede `speech`.

**`sf.playSound(name)`** riproduce un suono di SandFly o un file audio incluso nel pacchetto dello script, per esempio `'sounds/chime.wav'`. I suoni di SandFly sono `focus`, `actionable`, `click`, `longClick`, `scroll`, `listEnter`, `listExit`, `end`, `enter`, `typo` e `beep`. In un'attività indica se il suono è stato riprodotto. Se è un file, attende la fine della riproduzione.

**`sf.playTone(frequency, ms, options)`** riproduce un tono sinusoidale. `frequency` è in hertz e vale 440 se omesso. `ms` vale 100 se omesso. `options.volume` è compreso fra 0 e 1 e vale 0,5 se omesso.

**`sf.playAudio(samples, options)`** riproduce un elenco di campioni da -1 a 1, fino a 10 secondi. `options.sampleRate` va da 8.000 a 48.000, 22.050 se omesso; `options.volume` va da 0 a 1, 1 se omesso.

**`sf.vibrate(pattern)`** vibra per un numero di millisecondi, 50 se omesso, o per un elenco di un massimo di 20 numeri che alternano vibrazione e pausa, iniziando con vibrazione. Ciascuno dura al massimo 2.000 millisecondi e tutti insieme al massimo 5.000.

Suoni, toni e vibrazioni non richiedono autorizzazioni. Seguono **Feedback audio** e **Feedback con vibrazione** nelle impostazioni di SandFly e non vengono riprodotti quando SandFly è in pausa o silenziato. Uno script può riprodurre fino a 4 file audio, toni o sequenze di campioni alla volta. Quelli in eccesso vengono saltati.

**`sf.feedback.mute(what, ms)`** *Versione 6* silenzia il parlato, i suoni o la vibrazione di SandFly per `ms` millisecondi, fino a 10.000. `what` ha i campi `speech`, `sounds` e `vibration`. Imposta ciascuno su `true` per silenziare il relativo feedback e impostane almeno uno su `true`. Il parlato in corso si interrompe e il parlato, i suoni e le vibrazioni che SandFly produrrebbe durante il silenziamento vengono scartati senza metterli in coda, compresi `sf.speak` e i suoni dello script. La chiamata restituisce un oggetto con `release()` per terminare il silenziamento. Richiede `speech`.

**`sf.feedback.unmute()`** *Versione 6* termina il silenziamento avviato dallo script.

Il silenziamento termina anche quando lo script viene rimosso dalla memoria o genera un errore, quando l'app in cui è iniziato lascia lo schermo o quando l'utente tocca lo schermo, fa un gesto o preme un tasto. I tocchi e i tasti inviati dallo script non lo terminano. Ogni nuovo silenziamento, da questo o da un altro script, sostituisce quello precedente. Gli script non possono silenziare SandFly nelle sue schermate.

```lua
-- In a command: silence SandFly while the script pages through a list.
local list = sf.screen.find({ scrollable = true })
if list then
  local mute = sf.feedback.mute({ speech = true, sounds = true }, 3000)
  for _ = 1, 5 do list:scrollForward() end
  mute.release()
end
```

## Schermo {#screen}

Queste funzioni richiedono l'autorizzazione `screen`. Cercano nella finestra attiva e generano un errore quando è in primo piano una schermata di SandFly.

**`sf.screen.focused()`** restituisce l'elemento con il focus di SandFly o `nil`.

**`sf.screen.inputFocused()`** *Versione 2* restituisce l'elemento con il focus di input, ad esempio il campo in cui digita la tastiera, o `nil`.

**`sf.screen.root()`** restituisce l'elemento radice della finestra attiva o `nil`.

**`sf.screen.find(query)`** restituisce il primo elemento della finestra attiva che soddisfa la [query](#queries), o `nil`. **`sf.screen.findAll(query, limit)`** restituisce un elenco di al massimo `limit` elementi, 50 se omesso, al massimo 200. La ricerca percorre gli elementi in ordine, ciascuno prima dei propri discendenti, e ne esamina fino a 3.000. Si interrompe quando la chiamata esaurisce il [tempo](#limits) disponibile.

**`sf.screen.at(x, y)`** *Versione 2* restituisce l'elemento visibile più interno nelle coordinate indicate in pixel, nella finestra che in quel punto è sopra le altre.

**`sf.screen.windows()`** *Versione 2* elenca le finestre sullo schermo, a partire da quella più in alto. Ogni finestra è rappresentata da `{ id, type, title, layer, active, focused, bounds, root }`. `type` è `'application'`, `'inputMethod'`, `'system'`, `'accessibilityOverlay'`, `'splitScreenDivider'` o `'magnificationOverlay'`. `root` è l'elemento radice della finestra. `window.root:find(query)` cerca in una finestra che non è attiva, ad esempio quella della tastiera. Le finestre di SandFly, come il suo menu, sono escluse dall'elenco.

**`sf.screen.waitFor(query, timeout, interval)`** *Versione 2* [attende](#waiting) che nella finestra attiva compaia un elemento corrispondente alla query e lo restituisce, oppure restituisce `nil` dopo `timeout` millisecondi (5.000 se omesso, fino a 60.000). Cerca ogni `interval` millisecondi (250 se omesso, almeno 100).

**`sf.screen.click(query)`** *Versione 2* cerca un elemento, o ne riceve uno, ed esegue un clic sull'elemento o un tocco se non ha un'azione di clic. Indica se l'azione è riuscita. Se non trova un elemento corrispondente, restituisce `false`. Richiede anche `actions`.

**`sf.screen.recognizeText()`** *Versione 2* [riconosce il testo](#recognizing-text) sull'intero schermo.

**`sf.app()`** restituisce `{ package, label, activity, window, meta }` per l'app in primo piano. `label` è il nome dell'app. `activity` è `nil` finché SandFly non rileva nell'app un cambio di finestra. `window` è il titolo della finestra attiva. `meta` contiene i metadati del manifest dell'app con valori booleani, numerici o di testo, ad esempio `sf.app().meta['com.example.flag']`. Per usarlo, uno script per tutte le app richiede `screen`.

```lua
sf.run(function()
  local button = sf.screen.waitFor({ text = 'Continue' }, 10000)
  if button then button:click() else sf.speak('No Continue button') end
end)
```

### Riconoscere il testo {#recognizing-text}

*Versione 2.* `sf.screen.recognizeText()` e `item:recognizeText()` acquisiscono una schermata e ne riconoscono il testo sul dispositivo. SandFly usa il riconoscitore adatto al sistema di scrittura della lingua della voce e delle lingue del dispositivo: latina, cinese, giapponese, coreana, devanagari o un altro sistema di scrittura, come cirillica o araba, dopo aver scaricato il modello della lingua in **Descrizioni di immagini e schermo** > **Modelli di riconoscimento del testo**. Le chiamate [attendono](#waiting), richiedono `screen` e Android 11 o successivo e restituiscono `{ text, blocks }`. Ogni blocco è `{ text, bounds, lines }` e ogni riga è `{ text, bounds }`, con coordinate in pixel dello schermo, così lo script può toccare una riga con `sf.touch.tap`.

Uno script può eseguire due riconoscimenti contemporaneamente. Android permette solo poche acquisizioni al secondo. Se Android ne rifiuta una, SandFly riprova due volte e poi genera un errore. Il riconoscimento genera un errore anche se l'elemento è fuori dallo schermo.

```lua
-- In a command: tap the first line that says Skip.
local result = sf.screen.recognizeText()
for _, block in ipairs(result.blocks) do
  for _, line in ipairs(block.lines) do
    if line.text:find('Skip') then
      local b = line.bounds
      sf.touch.tap((b.left + b.right) // 2, (b.top + b.bottom) // 2)
      return
    end
  end
end
```

## Tocco e tasti {#touch-and-keys}

*Versione 2.* Queste operazioni richiedono l'autorizzazione `actions`. Quando possono, [attendono](#waiting) il risultato e indicano se sono riuscite.

### Tocca lo schermo {#touch-the-screen}

Per toccare lo schermo occorre Android 11 o successivo. Le coordinate dei punti sono espresse in pixel dello schermo, a partire da 0. Mentre è in corso un tocco dello script, i tocchi sullo schermo passano alle app, così SandFly non interpreta i tocchi dello script come gesti. Da Android 13 il tocco inizia quando sullo schermo non c'è più alcun dito. Perciò il comando di un gesto che termina mantenendo il dito appoggiato, come **Scorri verso il basso, poi verso sinistra e tieni premuto**, esegue il tocco dopo che sollevi il dito. Se un dito rimane sullo schermo per 10 secondi, il tocco non viene eseguito e la funzione restituisce `false`. Anche il tocco di un comando con `overKeyboard` attraversa la tastiera braille sullo schermo. Consulta [Sopra la tastiera braille](#over-the-braille-keyboard).

*   `sf.touch.tap(x, y)` tocca un punto.
*   `sf.touch.doubleTap(x, y)` tocca due volte un punto.
*   `sf.touch.longPress(x, y, ms)` tiene premuto un punto per `ms` millisecondi, 1.000 se omesso.
*   `sf.touch.swipe(x1, y1, x2, y2, ms)` sposta un dito da un punto all'altro in `ms` millisecondi, 300 se omesso.
*   `sf.touch.gesture(strokes)` esegue fino a 10 tratti contemporaneamente, per i gesti con più dita. Ogni tratto è `{ points, start, duration }`. La lista contiene da 1 a 100 punti `{ x, y }` da percorrere in `duration` millisecondi (da 1 a 10.000, 50 se omesso), a partire da `start` millisecondi dopo l'inizio del gesto (da 0 a 10.000).

```lua
-- A two-finger swipe up in the middle of a 1080-pixel-wide screen.
sf.touch.gesture({
  { points = { { x = 440, y = 1600 }, { x = 440, y = 800 } }, duration = 300 },
  { points = { { x = 640, y = 1600 }, { x = 640, y = 800 } }, duration = 300 },
})
```

*Versione 6.* `sf.touch.lock(ms)` blocca il tocco per `ms` millisecondi, al massimo 10.000. I tocchi e i gesti dell'utente sullo schermo non hanno effetto e non raggiungono l'app, mentre i gesti `sf.touch` dello script continuano a raggiungerla. Restituisce un oggetto il cui metodo `release()` termina il blocco. Anche `sf.touch.unlock()` termina un blocco avviato dallo script. Il blocco termina inoltre quando lo script viene scaricato o genera un errore, quando l'app in cui è iniziato lascia lo schermo e quando l'utente preme insieme i due tasti del volume o esegue **Blocca o sblocca il tocco**. Un nuovo blocco, avviato dallo stesso script o da un altro, sostituisce il precedente. Gli script non possono bloccare il tocco nelle schermate di SandFly. Il blocco richiede Android 13 o successivo e **Gestisci i gesti in SandFly**. Fuori da queste condizioni il tocco resta disponibile.

### Digita e premi tasti {#type-and-press-keys}

*   `sf.keys.type(text)` digita fino a 2.000 caratteri nella posizione del cursore nel campo di modifica con il focus di input, sostituendo l'eventuale selezione. In un campo password o in assenza di un campo di modifica, digita tramite Shizuku. Le interruzioni di riga e le tabulazioni diventano pressioni di Invio e Tab, mentre gli altri caratteri di controllo vengono omessi.
*   `sf.keys.press(keys)` preme i tasti uno dopo l'altro tramite Shizuku. `keys` è una lista o una sequenza di nomi separati da spazi, da 1 a 100 nomi di tasti Android, con o senza `KEYCODE_` e senza distinzione tra maiuscole e minuscole, come `'enter'`, `'tab'` o `'KEYCODE_MEDIA_PLAY_PAUSE'`, oltre a `up`, `down`, `left`, `right`, `center`, `backspace`, `delete`, `esc`, `return`, `home`, `end`, `pageup`, `pagedown`, `playpause`, `next`, `previous`, `volumeup` e `volumedown`. `home` e `end` spostano il cursore all'inizio o alla fine della riga. Per il pulsante Home, usa `sf.system.home()`.

Per premere tasti e digitare tramite Shizuku, Shizuku deve essere in esecuzione e devi autorizzare SandFly in **Shizuku e root**. Altrimenti le funzioni generano un errore.

```lua
sf.keys.type('Meeting at 3')
sf.keys.press('enter')
```

### Passa tutti i tasti all'app {#pass-every-key-to-the-app}

*Versione 3.* `sf.keys.passAll(on)` passa tutti i tasti ad Android e all'app in primo piano, come **Attiva o disattiva l'input da tastiera di SandFly**. Passa il tasto SandFly e le relative scorciatoie, i tasti della modalità navigazione, la navigazione con le frecce, il cursore di revisione e i tasti degli script, compresi quelli di questo script. Continuano a funzionare solo i tasti di **Attiva o disattiva l'input da tastiera di SandFly**. `sf.keys.passAll()` o `sf.keys.passAll(true)` avvia il passaggio, mentre `sf.keys.passAll(false)` lo interrompe. Richiede `input`.

Il passaggio dura finché lo script è caricato. Uno script con `apps` smette di passare i tasti quando la sua app lascia il primo piano, mentre uno script per tutte le app li passa in qualsiasi app finché non termina. I tasti non vengono mai passati nelle schermate di SandFly o nella schermata di blocco. I tasti di **Attiva o disattiva l'input da tastiera di SandFly** interrompono il passaggio finché lo script non chiama di nuovo `sf.keys.passAll`. SandFly non annuncia quando uno script avvia o interrompe il passaggio dei tasti, quindi avvisa l'utente.

```lua
-- A game that uses every key.
local manifest = {
  id = 'example.game-keys', name = 'Game keys', author = 'Example',
  minApiVersion = 3, testedApiVersion = 6,
  apps = 'com.example.game',
  permissions = { 'input', 'speech' },
}

sf.keys.passAll()
sf.message('Keys go to the game')
```

## Macro {#macros}

*Versione 6.* **`sf.macros.run(file, values, opts)`** esegue la macro in un file dello script, come `'macros/reply.json'`, nello stesso modo in cui SandFly esegue le macro dell'utente. Il file può essere di massimo 1 MB, ha il formato delle macro di **Esporta in file** e SandFly esegue la prima macro che contiene. Consulta la sezione sulle macro nel [riferimento dei file di elementi](reference/item-files.md#macros).

*   Interrompe l'eventuale macro in esecuzione e restituisce subito `true`. I passaggi vengono eseguiti dopo che lo script ha ripreso l'esecuzione, quindi puoi chiamarla da qualsiasi hook.
*   *Versione 8.* Con `opts.ifNoneRunning = true`, se una macro è già in esecuzione, la lascia proseguire senza avviarne un'altra e restituisce `false`. Usa questa opzione negli hook che un passaggio può attivare, come `sf.onFocus` e `sf.onWindowChange`. Senza l'opzione, un passaggio che sposta il focus o apre una finestra esegue l'hook, che interrompe la macro dopo quel passaggio.
*   `values` è un record di testi che i passaggi usano come `{name}`, ad esempio `{ text = item.text }`. Può contenere fino a 200 nomi, ciascuno di massimo 64 caratteri tra lettere, cifre, `.`, `-` e `_`, con valori di massimo 10.000 caratteri. La macro dispone anche dei valori conservati dalle macro dello script con **Imposta valore**, **Scarica link**, **Traduci testo** e **Chiedi all'AI**.
*   Genera un errore nelle schermate di SandFly, per un file che non contiene macro e per una macro che esegue **Attiva o disattiva tutti gli script** o **Attiva o disattiva l'input da tastiera di SandFly**.

Lo script deve avere le autorizzazioni richieste dai passaggi. Occorrono `screen` per i passaggi e le verifiche che leggono lo schermo, usano `{item}` o verificano il valore `item`, e `screen` e `actions` per i passaggi che premono un elemento, lo tengono premuto, gli danno il focus o eseguono un'azione su di esso. Occorrono `actions` per toccare una posizione, digitare testo o premere tasti, `speech` per pronunciare testo e `input` per eseguire comandi, insieme alle autorizzazioni richieste dai singoli comandi come per [`sf.commands.run`](#run-sandfly-commands). Occorrono `system` per aprire app, link, pagine delle impostazioni e il pannello di condivisione, impostare volume, modalità suoneria o controlli del dispositivo, premere tasti multimediali, impostare timer e sveglie, chiamare, inviare messaggi e aprire la fotocamera, `clipboard` per copiare testo, usare `{clipboard}` o verificare il valore `clipboard`, `passwords` per usare o verificare un contenuto degli appunti contrassegnato come sensibile, `dialogs` per mostrare un messaggio, `network` per scaricare un link o tradurre testo e `network` e `system` per chiedere all'AI.

**`sf.macros.stop()`** interrompe una macro avviata da questo script.

Il generatore di script conserva i passaggi di ogni comando e di ogni attivatore in un file in `macros/` e li esegue con `sf.macros.run`. Gli attivatori, a eccezione delle impostazioni di tipo pulsante, eseguono la macro con `ifNoneRunning`.

## Esegui i comandi di SandFly {#run-sandfly-commands}

*Versione 2.* Uno script può eseguire qualsiasi comando di SandFly a cui si può assegnare un gesto o una combinazione di tasti, per esempio per passare all'intestazione successiva, leggere dall'inizio o cambiare il controllo di lettura.

**`sf.commands.list()`** restituisce la lista dei comandi, `{ id, title, category }`, nell'ordine di **Comandi** nelle impostazioni di SandFly. Esclude **Attiva o disattiva tutti gli script**, **Attiva o disattiva l'input da tastiera di SandFly**, **Apri l'app**, i comandi delle scorciatoie delle app e i comandi degli script.

**`sf.commands.run(id)`** esegue un comando della lista, come farebbe il gesto associato, e indica se è stato eseguito. Genera un errore per un ID assente dalla lista e nelle schermate di SandFly. Richiede `input`. Questi comandi richiedono anche le seguenti autorizzazioni.

*   `system` per i comandi che mettono in pausa o silenziano SandFly, attivano o disattivano le notifiche pronunciate, agiscono sul sistema (Indietro, Home, app recenti, app precedente, notifiche, impostazioni rapide, screenshot, schermata di blocco, menu di accensione, riavvio e spegnimento, tutte le app, pulsante di accessibilità), rispondono a una chiamata o la terminano, cambiano il volume, cambiano tastiera, usano il microfono (dettatura, comandi vocali), attivano o disattivano l'ingrandimento, la modalità Non disturbare, l'esplorazione al tocco, il mantenimento dello schermo acceso, il display braille, il passaggio del gesto o il tocco diretto, e per i comandi di SandFly Pro.
*   `clipboard` per i comandi che copiano, tagliano, incollano o aggiungono agli appunti, copiano testo dalla schermata, l'ultimo annuncio, l'albero della schermata o i dettagli dell'elemento, selezionano l'ultima frase pronunciata e aprono la cronologia degli appunti o del parlato.

```lua
sf.commands.run('NEXT')          -- Next item
sf.commands.run('READ_FROM_TOP') -- Read from top
```

## Regole da codice {#rules-from-code}

Queste funzioni richiedono l'autorizzazione `speech`.

*   **`sf.rules.add(rule)`** aggiunge una [regola](#rules), convalidata con gli stessi criteri di una regola del manifest, e restituisce un numero per `sf.rules.remove`. Uno script può aggiungerne fino a 200.
*   **`sf.rules.remove(number)`** rimuove una regola aggiunta dallo script.
*   **`sf.rules.clear()`** rimuove tutte le regole aggiunte dallo script.

Le regole aggiunte restano valide finché lo script è caricato e precedono le regole del manifest.

```lua
local rule = sf.rules.add({ id = 'promo_banner', hide = 'all' })
```

## Dati memorizzati {#storage}

`sf.storage` conserva i dati finché lo script è installato, tra un caricamento e l'altro e tra gli aggiornamenti. I valori sono testi, numeri, `true`, `false` e tabelle che li contengono. Le chiavi sono lunghe da 1 a 200 caratteri.

*   **`sf.storage.get(key, fallback)`** restituisce il valore memorizzato oppure `fallback` se non c'è.
*   **`sf.storage.set(key, value)`** memorizza un valore. `nil` lo rimuove. Genera l'errore «Storage is full» quando le chiavi e i valori dello script supererebbero 524.288 caratteri come testo JSON.
*   **`sf.storage.remove(key)`** rimuove un valore.
*   **`sf.storage.keys()`** restituisce una lista delle chiavi.
*   **`sf.storage.clear()`** rimuove tutti i dati.

L'utente può eliminarli con **Cancella dati memorizzati** nella pagina dello script.

```lua
local count = sf.storage.get('count', 0) + 1
sf.storage.set('count', count)
```

## Impostazioni {#settings}

Le impostazioni si trovano nella schermata **Impostazioni** della pagina dello script.

```lua
settings = {
  { key = 'sayApp', type = 'switch', title = 'Say the app', default = true },
  { key = 'voice', type = 'list', title = 'Voice', options = { 'low', { value = 'hi', label = 'High' } } },
  { key = 'name', type = 'text', title = 'Your name', summary = 'Used in greetings' },
  { key = 'count', type = 'number', title = 'How many' },
  { key = 'reset', type = 'button', title = 'Reset counts' },
  { key = 'onUnlock', type = 'command', title = 'When unlocked', default = 'TOGGLE_TOUCH_LOCK',
    options = { { value = 'vibrate', label = 'Vibrate the time' } } },
},
```

| Campo | Significato |
|---|---|
| `key` | Obbligatorio. Lettere, cifre, `.`, `-` e `_`, fino a 64 caratteri. Deve essere univoco nello script. |
| `type` | `'switch'` (predefinito), `'list'`, `'text'`, `'number'`, `'button'` o `'command'` (*Versione 7*). |
| `title` | Obbligatorio. |
| `summary` | Testo sotto il titolo. Una lista mostra al suo posto l'opzione scelta e un'impostazione di tipo comando mostra il comando scelto. |
| `default` | Valore prima che l'utente lo cambi. Se omesso, è `false` per un interruttore, la prima opzione per una lista, `''` per il testo, 0 per un numero e `''` (nessun comando) per un'impostazione di tipo comando. |
| `options` | Obbligatorio per una lista. Valori o record `{ value, label }`. Per un'impostazione di tipo comando, contiene le scelte definite dallo script, nello stesso formato. |

*Versione 7.* Un'impostazione di tipo comando consente all'utente di scegliere un comando di SandFly dalla lista usata per assegnare un comando a un gesto o alla pressione di un tasto del volume, con le relative categorie e il campo di ricerca. La lista mostra prima le `options` dell'impostazione, poi **Non assegnato** e infine i comandi di [`sf.commands.list()`](#run-sandfly-commands). Il valore è l'ID del comando, accettato da [`sf.commands.run`](#run-sandfly-commands), il valore di un'opzione o `''` per **Non assegnato**. Il valore di un'opzione deve quindi essere diverso dalla stringa vuota. `sf.commands.run` richiede l'autorizzazione `input` e quelle richieste da alcuni comandi, come `system`. Lo script gestisce direttamente le proprie opzioni, come nell'esempio seguente.

```lua
local command = sf.settings.get('onUnlock')
if command == 'vibrate' then
  vibrateTime()
elseif command ~= '' then
  sf.commands.run(command)
end
```

Un pulsante non ha un valore. La pressione chiama [`sf.onButton`](#hooks) con la chiave del pulsante. Se lo script è disattivato, SandFly mostra «Attiva prima lo script».

*   **`sf.settings.get(key)`** restituisce il valore di un'impostazione. Genera un errore per una chiave assente dal manifest o per un pulsante.
*   **`sf.settings.all()`** restituisce un record con tutti i valori, indicizzati per chiave.
*   **`sf.settings.set(key, value)`** cambia un valore, fino a 16.384 caratteri come JSON, e chiama `onSettingChange`.
*   **`sf.settings.setOptions(key, options)`** sostituisce le opzioni di una lista, da 1 a 500 opzioni per un totale di massimo 16.384 caratteri.
*   **`sf.settings.setTitle(key, text)`** e **`sf.settings.setSummary(key, text)`** *Versione 3* cambiano il titolo o il riepilogo mostrato da un'impostazione, fino a 500 caratteri. Per esempio, un pulsante può mostrare «Slot 1: Rewind, YouTube». `nil` ripristina il testo del manifest.

## Finestre di dialogo e finestre a schermo intero {#dialogs-and-windows}

Queste funzioni richiedono l'autorizzazione `dialogs`. Il titolo di ogni finestra di dialogo e finestra a schermo intero inizia con il nome dello script, nel formato «*nome*: *titolo*», così l'utente può distinguerla da una finestra di dialogo dell'app o del sistema. I testi vengono troncati a 20.000 caratteri.

*   **`sf.ui.alert(message, options)`** mostra un messaggio con un pulsante OK e attende che si chiuda. `options.title` è il titolo.
*   **`sf.ui.confirm(message, options)`** mostra un messaggio con i pulsanti OK e Annulla e restituisce `true` per OK, altrimenti `false`. `options` contiene `title`, oltre a `ok` e `cancel` per i testi dei pulsanti.
*   **`sf.ui.prompt(title, options)`** mostra un campo di testo e restituisce il testo inserito o `nil` in caso di annullamento. `options` contiene `text`, il testo iniziale, e `hint`.
*   **`sf.ui.choose(title, choices, options)`** mostra una lista da 1 a 5.000 scelte (500 prima di SandFly 27.0), come valori o record `{ value, label }`, e restituisce il valore scelto oppure `nil`. `options.selected` è il valore selezionato inizialmente. Una lista con più di 10 opzioni ha un campo per filtrarla.
*   **`sf.ui.text(title, text)`** *Versione 2* mostra testo che puoi leggere per riga, parola o carattere e selezionare, quindi attende che la finestra si chiuda. Usala per risultati troppo lunghi da pronunciare.
*   **`sf.ui.dialog(form)`** mostra un modulo e lo restituisce subito, senza attendere.
*   **`sf.ui.window(form)`** *Versione 2* fa lo stesso in una finestra a schermo intero, per uno script che funziona come un'app a sé, per esempio un blocco note. Indietro la chiude.

Tutte le funzioni eccetto `dialog` e `window` [attendono](#waiting). *Versione 2.* Le finestre di dialogo e le finestre a schermo intero si aprono sopra quelle già aperte. Uno script può quindi chiamare `sf.ui.confirm` da una finestra, che resta aperta sotto il dialogo. Ne possono rimanere aperte fino a 8 contemporaneamente. Aprirne un'altra chiude la più vecchia. Si chiudono quando lo script viene scaricato, per esempio quando la sua app lascia lo schermo. Conserva quindi ciò che l'utente ha digitato in [`sf.storage`](#storage).

### Finestre in un'attività {#windows-in-an-activity}

*Versione 8.* Con `activity = true` il modulo si apre in un'attività dello script, sia con `sf.ui.window` sia con `sf.ui.dialog`. L'attività ha una voce propria nelle app recenti, con il nome dello script. I link, le impostazioni e le app aperti dallo script la coprono, ma puoi riaprirla dalle app recenti.

```lua
-- In a command.
sf.ui.window({
  title = 'Links',
  activity = true,
  items = {
    { type = 'button', label = 'Open the web page', onClick = function()
      sf.system.openUrl('https://example.com')
    end },
  },
})
```

*   Si apre solo in risposta a un'azione dell'utente nello script, da un comando, da una voce del menu **Azioni** aggiunta dallo script o da una funzione chiamata da un elemento di un modulo. Il codice può prima [attendere](#waiting), fino a 60 secondi dall'ultima azione dell'utente. Negli altri casi, per esempio negli hook, nei timer e quando il dispositivo è bloccato, la chiamata genera un errore. Mentre l'attività è in primo piano, lo script può aprirvi altre finestre da qualsiasi punto del codice.
*   Le altre finestre di dialogo e finestre a schermo intero che lo script apre mentre la sua attività è in primo piano appartengono all'attività e vengono coperte insieme a essa. Quando un'altra app è in primo piano, si aprono sopra quell'app.
*   Indietro chiude la finestra in primo piano e, dopo l'ultima, l'attività. Rimuovere la voce dalle app recenti le chiude tutte. Ogni finestra che si chiude chiama il proprio `onClose`.
*   Le finestre si chiudono quando lo script viene scaricato. Succede quando lo schermo si spegne, salvo che lo script [rimanga in esecuzione](#with-the-screen-off), e quando SandFly viene messo in pausa o disattivato. Ruotare il dispositivo non le chiude.
*   Uno script con `apps` non può usare questa funzione.

### Moduli {#forms}

Un modulo è `{ title, items, onClose, activity }`. `items` è una lista da 1 a 50 elementi, in cui una `row` conta come un elemento e ciascun elemento al suo interno come un altro. Alla chiusura del modulo viene chiamato `onClose` con i valori. Per `activity` consulta [Finestre in un'attività](#windows-in-an-activity). Ogni elemento ha un `type`, un `id` (univoco nel modulo, `item1`, `item2` e così via se omesso) e in genere una `label`. Qualsiasi elemento può avere `enabled = false` o `visible = false`.

| Tipo | Altri campi |
|---|---|
| `label` | `label` è il testo. *Versione 2.* `selectable = true` permette di leggerlo per carattere, parola e riga e di selezionarlo. |
| `heading` | *Versione 2.* Un'etichetta che funge da intestazione per spostarsi tra le parti di una finestra. |
| `edit` | `value`, `hint`, `number`, `password`, `multiline`, `onChange`. *Versione 2.* Con `readOnly = true` il campo contiene testo di sola lettura che puoi selezionare. In un campo di una sola riga, `onSubmit` viene chiamato con il testo quando premi Fine o Invio sulla tastiera. |
| `switch` | `value`, `onChange`. |
| `list` | `items`, fino a 5.000 valori o record `{ value, label }` (500 prima di SandFly 27.0), `value`, il valore scelto, e `onChange`. Puoi scegliere un solo elemento. |
| `items` | *Versione 2.* Righe da aprire, per esempio le note di un blocco note. `items` contiene fino a 5.000 valori o record `{ value, label }` (500 prima di SandFly 27.0), `empty` è il testo mostrato quando non ce ne sono e `actions` contiene i nomi delle azioni per ogni riga, nel menu **Azioni** di SandFly. `onSelect` viene chiamato con il valore di una riga al doppio tocco, `onLongPress` alla pressione prolungata e `onAction` con l'azione e il valore della riga. |
| `slider` | *Versione 2.* `min`, `max` e `step`, rispettivamente 0, 100 e 1 se omessi, fino a 10.000 incrementi. `value` vale `min` se omesso. È disponibile anche `onChange`. |
| `button` | `onClick`. Con `close = true` il modulo si chiude dopo la chiamata. |
| `row` | *Versione 12.* `items`, da 2 a 5 elementi dei tipi `button`, `label`, `edit` e `switch`, mostrati uno accanto all'altro in una riga. Ognuno ha il proprio `id` (*id della riga*`_1`, *id della riga*`_2` e così via se omesso) per `form:get`, `form:set` e `form:focus` e le proprie funzioni. Scorrendo li attraversi da sinistra a destra, poi passi alla riga successiva. `enabled` e `visible` della riga valgono per tutti i suoi elementi. |

Se un elemento `list` o `items` è più alto del modulo, puoi scorrerlo all'interno del modulo.

`onChange` viene chiamato con il nuovo valore e il modulo, `onClick` con il modulo, `onSelect`, `onLongPress` e `onSubmit` con il valore e il modulo, e `onAction` con l'azione, il valore e il modulo. Tutti vengono eseguiti come attività e possono [attendere](#waiting).

Un modulo ha i metodi seguenti.

*   `form:get(id)` restituisce il valore di un elemento. `form:values()` restituisce tutti i valori, indicizzati per ID.
*   `form:set(id, changes)` cambia un elemento. Puoi cambiare `value`, `label`, `hint`, `items`, `actions`, `empty`, `min`, `max`, `step`, `enabled` e `visible`.
*   `form:close()` chiude il modulo. `form.closed` vale `true` dopo la chiusura.
*   `form:wait()` [attende](#waiting) che il modulo si chiuda e restituisce i valori.
*   `form:add(item, options)` *Versione 2* aggiunge un elemento in fondo o dopo l'elemento con ID `options.after` e restituisce l'ID del nuovo elemento. Non aggiunge nulla quando il modulo supererebbe i 50 elementi. Dopo un elemento di una riga, aggiunge l'elemento dopo la riga.
*   `form:remove(id)` *Versione 2* rimuove un elemento, oppure una `row` con i suoi elementi.
*   `form:focus(id)` *Versione 2* sposta il focus di SandFly su un elemento o sulla prima riga di una lista `items`.
*   `form:setTitle(title)` *Versione 2* cambia il titolo.

```lua
-- In a command: ask for a number of minutes.
local form = sf.ui.dialog({
  title = 'Timer',
  items = {
    { type = 'slider', id = 'minutes', label = 'Minutes', min = 1, max = 60, value = 5 },
    { type = 'button', id = 'start', label = 'Start', close = true },
  },
})
local values = form:wait()
```

```lua
-- Version 12: playback buttons in one row, with functions defined before.
sf.ui.window({
  title = 'Player',
  items = {
    { type = 'row', id = 'controls', items = {
      { type = 'button', id = 'previous', label = 'Previous', onClick = previousTrack },
      { type = 'button', id = 'play', label = 'Play', onClick = play },
      { type = 'button', id = 'next', label = 'Next', onClick = nextTrack },
    } },
  },
})
```

[examples/notepad.lua](scripting/examples/notepad.lua) è un blocco note. Una finestra elenca le note, un doppio tocco su una nota la apre in una finestra propria e dal menu Azioni puoi copiarla o eliminarla.

## Appunti {#clipboard}

Queste funzioni richiedono l'autorizzazione `clipboard`.

*   **`sf.clipboard.get()`** restituisce il testo negli appunti oppure `nil`. Da Android 10, Android consente a SandFly di leggere gli appunti solo mentre una delle sue finestre ha il focus o mentre è in uso la sua tastiera; negli altri casi `get()` restituisce `nil`. *Versione 11:* uno script per app specifiche, con una di esse in primo piano, riceve anche il testo dell'ultima copia dall'avvio di SandFly o di Shizuku, fino a 10.000 caratteri e non se è contrassegnata come sensibile, mentre il telefono è sbloccato e la cronologia degli appunti aggiunge le copie dalle altre app (**Aggiungi le copie dalle altre app** nelle sue **Impostazioni**, che richiede Shizuku). Subito dopo la pressione del pulsante Copia di un'app, può trattarsi ancora della copia precedente. *Versione 11:* senza l'autorizzazione `passwords`, `get()` restituisce `nil` per un contenuto contrassegnato come sensibile, come una password copiata.
*   **`sf.clipboard.set(text)`** inserisce testo negli appunti e lo aggiunge alla cronologia degli appunti. Un testo vuoto svuota gli appunti.
*   **`sf.clipboard.save()`** *Versione 11.* restituisce ciò che si trova negli appunti, per `restore`, senza aggiungerlo alla cronologia degli appunti: il testo e la formattazione HTML, oppure il fatto che gli appunti sono vuoti. Con un'altra app in primo piano, e per appunti vuoti, richiede quanto richiede `get()` con un'altra app in primo piano e omette la formattazione più lunga di 10.000 caratteri. Restituisce `nil` quando non può stabilire cosa si trova negli appunti e per un contenuto che non è solo testo, come un'immagine, o più lungo di quanto restituisce `get()`. Senza l'autorizzazione `passwords`, un contenuto contrassegnato come sensibile viene restituito senza il testo; SandFly conserva i 16 più recenti per `restore`.
*   **`sf.clipboard.restore(saved)`** *Versione 11.* ripristina ciò che ha restituito `save()`, senza aggiungerlo alla cronologia degli appunti, e restituisce `true`. Lascia gli appunti invariati e restituisce `false` per `nil`, per un contenuto contrassegnato come sensibile che SandFly non conserva più e per appunti vuoti quando dopo `save()` non è stato copiato né inserito nulla. Qualsiasi altro valore genera un errore.

```lua
local copy = sf.screen.find({ contentDescription = 'Copy' })
if copy then
  local saved = sf.clipboard.save()
  copy:click()
  sf.sleep(500)
  sf.speak(sf.clipboard.get() or 'Nothing copied')
  sf.clipboard.restore(saved)
end
```

La versione per Google Play legge le copie nelle altre app tramite il componente aggiuntivo di SandFly. Con un componente aggiuntivo precedente, finché non viene aggiornato, `get()` e `save()` restituiscono `nil` con un'altra app in primo piano e la cronologia degli appunti aggiunge il contenuto ripristinato da `restore()`.

## Widget {#widgets}

*Versione 13.* Queste funzioni richiedono l'autorizzazione `screen`. Leggono i widget aggiunti in **Widget delle app** nelle impostazioni di SandFly, che uno script non può aggiungere né rimuovere. Consulta il capitolo [Esplorare e leggere lo schermo](user-guide/en/02-reading.md) della Guida utente di SandFly.

*   **`sf.widgets.list()`** restituisce una lista dei widget, nell'ordine di **Widget delle app**: `{ id, name, package, available }`. `name` è il nome del widget in **Widget delle app**, `package` il nome del pacchetto della sua app e `available` vale `false` quando al momento il widget non può essere letto, per esempio quando la sua app non lo mostra.
*   **`sf.widgets.text(id)`** [attende](#waiting) e restituisce il testo mostrato dal widget, una riga per ogni testo nell'ordine delle sue viste, un testo vuoto quando non ne mostra alcuno oppure `nil` quando non può essere letto. Di una lista in un widget restituisce i primi 30 elementi. Il testo viene troncato a 3.000 caratteri. Un widget con una lista caricata dalla sua app può richiedere fino a 2,5 secondi. Un `id` che non si trova in `sf.widgets.list()` genera un errore.

Un widget mostra ciò che la sua app ha inviato per ultimo, che può essere meno recente di quanto mostra l'app.

```lua
sf.onCommand('nextBus', function()
  for _, widget in ipairs(sf.widgets.list()) do
    if widget.package == 'com.example.transit' then
      local text = sf.widgets.text(widget.id)
      sf.speak(text and text:match('[^\n]+') or 'No departures')
      return
    end
  end
end)
```

## Sistema {#system}

Queste funzioni richiedono l'autorizzazione `system`.

**`sf.system.back()`**, **`home()`**, **`recents()`**, **`notifications()`**, **`quickSettings()`**, **`powerDialog()`**, **`lockScreen()`**, **`takeScreenshot()`** e **`allApps()`** eseguono l'azione di sistema e, in un'attività, indicano se è riuscita. `takeScreenshot()` acquisisce uno screenshot di Android. L'immagine non viene inviata allo script.

**`sf.system.openApp(packageName)`** apre un'app e, in un'attività, indica se si è aperta.

**`sf.system.apps()`** *Versione 2* restituisce una lista delle app che hanno un'icona nel launcher, come record `{ package, label }` ordinati per nome.

**`sf.system.shizuku()`** *Versione 7* indica se SandFly può eseguire comandi tramite Shizuku senza chiedere nulla all'utente. Restituisce `'ready'`, `'not running'` o `'not allowed'`. Con **Usa root invece di Shizuku** attivo, `'ready'` significa che su ha concesso a SandFly i permessi di root, e `'not allowed'` che non li ha ancora concessi. L'edizione di Google Play senza il componente aggiuntivo di SandFly restituisce `'not running'`. Uno script può usare le funzioni che richiedono Shizuku, come `sf.keys.press`, quando riceve `'ready'`. Altrimenti può procedere in un altro modo.

```lua
if sf.system.shizuku() == 'ready' then
  sf.keys.press('enter')
else
  -- Press the app's Send button instead.
end
```

**`sf.system.openUrl(url)`** *Versione 2* apre un indirizzo `http`, `https`, `mailto`, `tel`, `sms`, `smsto`, `geo` o `market` nell'app che lo gestisce e indica se un'app l'ha aperto.

**`sf.system.share(text, options)`** *Versione 2* apre il pannello di condivisione di Android con il testo e indica se si è aperto. `options` contiene `title`, il titolo del pannello di condivisione, e `subject`.

**`sf.system.openSettings(page, packageName)`** *Versione 2* apre una pagina delle impostazioni di Android. Le pagine sono `settings` (predefinita), `wifi`, `bluetooth`, `mobileData`, `airplaneMode`, `nfc`, `location`, `sound`, `display`, `battery`, `batterySaver`, `accessibility`, `apps`, `defaultApps`, `notifications`, `doNotDisturb`, `dateTime`, `language`, `keyboard`, `storage`, `security`, `privacy`, `developer`, `about`, `castScreen` o `hotspot`. Con il nome di un pacchetto puoi anche usare `app` o `appNotifications` per una singola app. Indica se la pagina si è aperta.

**`sf.system.startActivity(intent)`** e **`sf.system.sendBroadcast(intent)`** *Versione 2* inviano un intent, `{ action, data, type, package, className, categories, extras }`. Un intent richiede `action` o `className`, e `className` richiede `package`. `extras` contiene testi, numeri, `true` e `false`. Un broadcast richiede `package`. Nessuno dei due può raggiungere SandFly. `startActivity` indica se un'app l'ha aperto.

```lua
sf.system.startActivity({
  action = 'android.intent.action.VIEW',
  data = 'https://example.com',
  package = 'com.android.chrome',
})
```

*Versione 6.* Queste funzioni passano per l'app che le gestisce e indicano se un'app ha accettato la richiesta.

*   **`sf.system.setTimer(seconds, label)`** avvia un timer da 1 a 86.400 secondi nell'app orologio, senza aprirla se l'app lo permette.
*   **`sf.system.setAlarm(hour, minute, label)`** imposta una sveglia nell'app orologio, senza aprirla se l'app lo permette.
*   **`sf.system.call(number)`** chiama un numero o lo apre nel tastierino telefonico quando SandFly non è autorizzato a effettuare chiamate.
*   **`sf.system.message(number, text)`** apre l'app di messaggistica con un messaggio da inviare.
*   **`sf.system.camera(video)`** apre la fotocamera, in modalità video quando `video` vale `true`.

**`sf.resume()`** riattiva SandFly quando è in pausa.

## Rete {#network}

Queste funzioni richiedono l'autorizzazione `network`.

**`sf.fetch(url, options)`** [attende](#waiting) l'esito di una richiesta a un indirizzo `https` e restituisce la risposta. `options` può contenere i campi seguenti.

*   `method` può essere `GET` (predefinito), `POST`, `PUT`, `DELETE`, `HEAD` o `OPTIONS`.
*   `headers` è un record con i nomi e i valori delle intestazioni.
*   `body` accetta testo o una tabella. La tabella viene convertita in JSON. Si usa `Content-Type: application/json` salvo che `headers` imposti un altro tipo. Fino a 1 MB.
*   `timeout` è il tempo in millisecondi per la connessione e la lettura, 30.000 se omesso e al massimo 60.000.

La risposta contiene `status`, `statusText`, `ok` (`true` per uno stato da 200 a 299), `url`, `headers` (con i nomi in minuscolo e i valori multipli di un'intestazione uniti da `, `), `body` (testo), `response:json()`, che decodifica il corpo, e `response:text()`. Una risposta può arrivare a 5 MB. Uno script può avere fino a 8 richieste in corso contemporaneamente. Un codice di stato come 404 produce una risposta. Una connessione fallita genera un errore che inizia con «Network error».

```lua
-- In a command, a hook or sf.run.
local ok, response = pcall(sf.fetch, 'https://api.example.com/items', {
  method = 'POST',
  body = { name = 'Test' },
})
if ok and response.ok then
  local data = response:json()
end
```

### Traduci testo {#translating-text}

*Versione 2.* **`sf.translate(text, options)`** [attende](#waiting) e restituisce `{ text, from, to }`, con il testo tradotto dal servizio scelto in **Traduzione** nelle impostazioni di SandFly. `options.from` e `options.to` sono tag di lingua come `'fr'`. Senza `from`, il servizio rileva la lingua. Senza `to`, il testo viene tradotto nella lingua scelta in quelle impostazioni. Se il servizio non è configurato o non riesce a tradurre, genera un errore. Con la traduzione sul dispositivo, attende il completamento del download delle lingue. Richiede `network`.

## Dispositivo {#device}

*Versione 2.* La lettura di queste informazioni non richiede autorizzazioni.

*   **`sf.device.info()`** restituisce `{ manufacturer, model, androidVersion, sdk, sandflyVersion, screen }`, dove `screen` è `{ width, height, density, orientation }` e `orientation` è `'portrait'` o `'landscape'`.
*   **`sf.device.battery()`** restituisce `{ level, charging, full, plugged }`. `level` è una percentuale e `plugged` è `'ac'`, `'usb'`, `'wireless'`, `'dock'` o `nil`.
*   **`sf.device.network()`** restituisce `{ connected, wifi, cellular, ethernet, vpn, metered }`.
*   **`sf.device.volume(stream)`** restituisce `{ level, min, max, muted }` per il flusso `'media'` (predefinito), `'ring'`, `'notification'`, `'alarm'`, `'call'`, `'system'` o `'accessibility'`.
*   **`sf.device.ringerMode()`** restituisce `'normal'`, `'vibrate'` o `'silent'`.

Le funzioni seguenti richiedono l'autorizzazione `system`.

*   **`sf.device.setVolume(stream, level)`** imposta il volume di un flusso, entro i limiti `min` e `max`.
*   **`sf.device.setRingerMode(mode)`** imposta la modalità suoneria. Quando è attiva la modalità Non disturbare, Android rifiuta alcune modifiche e in questi casi la chiamata genera un errore.
*   **`sf.device.media(key)`** *Versione 6* preme un tasto multimediale per l'app che riproduce i contenuti. Accetta `'playPause'`, `'play'`, `'pause'`, `'next'`, `'previous'`, `'stop'`, `'rewind'` o `'fastForward'`.

### Controlli del dispositivo {#device-controls}

*Versione 6.* Queste funzioni accedono ai controlli del pannello delle impostazioni rapide di SandFly per nome. I nomi sono `wifi`, `bluetooth`, `mobileData`, `hotspot`, `airplaneMode`, `dataSaver`, `doNotDisturb`, `soundMode`, `flashlight`, `flashlightBrightness`, `location`, `autoRotate`, `batterySaver`, `darkTheme`, `nightLight`, `extraDim`, `colorInversion`, `colorCorrection`, `nfc`, `microphoneAccess`, `cameraAccess`, `brightness`, `adaptiveBrightness`, `screenTimeout`, `fontSize`, `displaySize` e, per i volumi, `mediaVolume`, `callVolume`, `ringVolume`, `notificationVolume`, `alarmVolume`, `accessibilityVolume` e `systemVolume`.

*   **`sf.device.controls()`** restituisce una lista dei nomi dei controlli disponibili sul dispositivo.
*   **`sf.device.get(name)`** legge un controllo. Restituisce `true` o `false` per un interruttore, `{ value, min, max }` per un cursore, `{ value, label, options }` per un selettore, con `min` e `max` se accetta anche qualsiasi numero tra i due, oppure `nil` se il controllo manca o non è possibile leggerlo.
*   **`sf.device.set(name, value)`** [attende](#waiting) e modifica un controllo. Per un interruttore accetta `true`, `false`, `'on'`, `'off'` o `'toggle'`. Per un cursore accetta un numero, una percentuale del suo intervallo come `'50%'` o uno spostamento in incrementi, come `'+1'` o `'-1'`. Per un selettore accetta il valore o l'etichetta di un'opzione, o `'next'`. Restituisce `true` se la modifica riesce. Se il controllo non può essere modificato, genera un errore con il motivo. Succede per esempio con il Wi-Fi senza Shizuku o quando SandFly non ha l'autorizzazione richiesta da un'impostazione, nel qual caso si apre la relativa pagina di Android. Richiede `system`.

`fontSize` accetta anche qualsiasi percentuale da 25 a 200, o fino a 130 prima di Android 14, come `50` o `'50%'`, comprese le dimensioni inferiori all'85% offerto dalle impostazioni di Android. `displaySize` esprime la dimensione di visualizzazione come percentuale della densità predefinita, come fa l'impostazione Dimensioni di visualizzazione di Android. Accetta qualsiasi percentuale da `min`, che mantiene il lato minore dello schermo sotto i 600 dp, soglia alla quale le app passano al layout per tablet, a `max`, che lo mantiene ad almeno 320 dp. Per impostarla occorre Shizuku. Alcune app cambiano layout a una dimensione inferiore, perciò le regole che corrispondono a un'attività o agli elementi di una lista possono smettere di corrispondere.

```lua
sf.run(function()
  local ok, why = pcall(sf.device.set, 'flashlight', 'toggle')
  if not ok then sf.speak(why) end
end)
```

## Traduzioni {#translations}

Nella cartella `locales` dello zip inserisci un file JSON per ogni lingua e usa il tag della lingua come nome, per esempio `locales/de.json` e `locales/pt-BR.json`. Ogni file associa il testo inglese alla traduzione. A un testo con forme plurali corrisponde un record con le forme usate dalla lingua, tra `zero`, `one`, `two`, `few`, `many` e `other`.

```json
{
  "Next unread": "Nächste ungelesene",
  "{count} message": { "one": "{count} Nachricht", "other": "{count} Nachrichten" }
}
```

SandFly legge il file della lingua del dispositivo e quello della stessa lingua senza la regione, dando precedenza al file più specifico. Traduce il nome e la descrizione dello script, i titoli, i riepiloghi e le etichette delle opzioni delle impostazioni, le etichette, il parlato, gli stati, i suggerimenti, i titoli delle azioni e i testi che precedono le parti lette nelle regole, nonché i titoli dei comandi e delle voci di navigazione. Nel codice puoi usare le funzioni seguenti.

*   **`sf._(text, params)`** restituisce la traduzione di `text`, o `text` se manca, sostituendo i segnaposto `{name}` con i valori di `params`.
*   **`sf.ngettext(singular, plural, count, params)`** restituisce la forma plurale della lingua corrispondente a `count`, sostituendo `{count}` e gli altri segnaposto. Cerca la traduzione usando `singular`.
*   **`sf.locale()`** restituisce il tag della lingua del dispositivo, per esempio `'de-DE'`. **`sf.language()`** restituisce il tag della lingua usato per leggere le traduzioni.

```lua
local n = 3
sf.speak(sf.ngettext('{count} message', '{count} messages', n)) -- '3 messages'
```

## Testo {#text}

*Versione 6.* Queste funzioni non richiedono autorizzazioni. Le espressioni regolari usano la sintassi Java e la ricerca ignora maiuscole e minuscole, come nelle macro. I gruppi ripetuti non possono contenere ripetizioni o `|`. I testi vengono troncati a 10.000 caratteri.

*   **`sf.text.replace(text, pattern, with)`** sostituisce ogni corrispondenza di `pattern`. In `with` puoi usare `$1` per il primo gruppo.
*   **`sf.text.find(text, pattern)`** indica se `pattern` è presente nel testo.
*   **`sf.text.edit(text, edits)`** applica nell'ordine le modifiche del parlato del generatore di script e restituisce `{ text = ... }` con il nuovo testo, `{ silent = true }` quando non deve essere pronunciato nulla oppure `nil` se l'elaborazione non ha modificato nulla. Un hook del parlato restituisce `result.text`, oppure `false` per `{ silent = true }`. Ogni modifica è un record con `op`.
    *   `remove` e `replace` rimuovono o sostituiscono `find`. Con `regex = true`, `find` è un'espressione regolare e `with` può usare `$1`.
    *   `removeRepeats` rimuove le parti ripetute. Le parti sono i segmenti tra le virgole.
    *   `removeParts` rimuove le parti che contengono `find` (o che vi corrispondono, con `regex = true`).
    *   `keepParts` conserva le prime `count` parti.
    *   `say`, `before` e `after` pronunciano `text` al posto del testo originale, prima o dopo. Al suo interno, `{text}` rappresenta ciò che SandFly pronuncerebbe.
    *   `silence` sopprime il parlato.

```lua
sf.onNotification(function(n, said)
  local result = sf.text.edit(said, {
    { op = 'remove', find = 'new message from' },
    { op = 'keepParts', count = 2 },
  })
  if result == nil then return nil end -- unchanged
  if result.silent then return false end
  return result.text
end)
```

## Matematica e scienze {#math-and-science}

*Versione 9.* Queste funzioni non richiedono autorizzazioni, eccetto `item:math()`, `item:chart()` e `sf.chart.explore`, che richiedono `screen`. Puoi scrivere la matematica in qualsiasi forma letta da SandFly, come LaTeX (con o senza i segni `$`, compresi `\ce{…}` per la chimica e `\SI{…}{…}` per le unità), espressioni digitate come `x^2/2`, parole come «x squared over 2» o braille Nemeth in caratteri braille Unicode. I testi vengono troncati a 20.000 caratteri.

*   **`sf.math.parse(text)`** restituisce `{ latex = ..., speech = ..., nemeth = ..., ueb = ..., text = ... }` con l'espressione in LaTeX, nella forma pronunciata da SandFly, in braille Nemeth e UEB e come testo semplice con caratteri matematici, per esempio `x² + 1`. Per un testo vuoto restituisce `nil`.
*   **`sf.math.latex(text)`**, **`sf.math.speak(text)`**, **`sf.math.nemeth(text)`**, **`sf.math.ueb(text)`** e **`sf.math.text(text)`** restituiscono una di queste forme. `sf.math.speak` restituisce le parole in forma di testo.
*   **`sf.math.find(text)`** elenca le parti in LaTeX di un testo, come `$x^2$` in una risposta in chat. Restituisce record `{ start = ..., stop = ..., latex = ..., speech = ... }`, con `start` e `stop` che indicano le posizioni della parte inclusi i delimitatori, a partire da 1, come le accetta `string.sub`.
*   **`sf.math.has(text)`** indica se il testo contiene matematica, come LaTeX, caratteri matematici tra cui ² e √, o un'equazione.
*   **`item:math()`** restituisce la matematica di un elemento, come `sf.math.parse`. Può essere l'equazione MathML in cui si trova o che contiene, oppure la matematica nel suo testo. Restituisce `nil` se non ne contiene.
*   **`sf.science.sequences(text)`** elenca le sequenze di DNA, RNA e proteine presenti in un testo. Ogni record `{ kind = 'dna', residues = ..., summary = ..., gc = ... }` contiene `kind` (`dna`, `rna` o `protein`), le lettere senza spazi o numeri, ciò che SandFly pronuncia al doppio tocco in **Esplora sequenza** e la percentuale di GC.
*   **`item:chart()`** restituisce il grafico di un elemento come lo rileva **Esplora grafico**, nel formato `{ kind = 'bar', title = ..., x = ..., y = ..., series = { { name = ..., points = { { label = ..., value = ..., text = ... } } } } }`. `kind` è `bar`, `line`, `pie`, `scatter` o `unknown`, e `text` è il valore come è scritto, per esempio `45%`. Restituisce `nil` se l'elemento non ha grafici. I grafici rappresentati come immagini non vengono letti.
*   **`sf.chart.parse(text)`** restituisce il grafico di una lista di valori etichettati in un testo, come `'Jan: 32, Feb: 40, Mar: 28'`, oppure `nil`.
*   **`sf.chart.summary(chart)`** restituisce ciò che SandFly pronuncia per un grafico, ossia il tipo, i punti, i valori minimo e massimo e l'andamento.
*   **`sf.chart.explore(chart)`** avvia l'esplorazione di un grafico sull'elemento con il focus, per esempio un grafico che lo script costruisce a partire dai dati dell'app. Restituisce `false` quando nessun elemento ha il focus.
*   **`sf.science.protein(text)`** restituisce la proteina codificata dalla prima sequenza di DNA o RNA in un testo, usando i codici a una lettera fino al primo codone di stop.

```lua
sf.onFocus(function(item)
  local math = item:math()
  if math then sf.log(math.latex) end
end)

sf.speak(sf.math.speak('\\frac{1}{2}'))   -- one over two
sf.speak(sf.math.nemeth('x squared'))      -- ⠭⠘⠆
```

## Log, timer, file e JSON {#logs-timers-files-and-json}

*   **`print(...)`** e **`sf.log(...)`** scrivono i propri argomenti, separati da spazi, nel **Log** dello script al livello info. **`sf.log.debug`**, **`sf.log.info`**, **`sf.log.warn`** e **`sf.log.error`** scrivono ai rispettivi livelli. Le tabelle senza metatabella vengono scritte come JSON. Consulta [Test e debug](#testing-and-debugging).
*   **`sf.setTimeout(fn, ms, ...)`** esegue `fn` una volta, dopo `ms` millisecondi, con gli altri argomenti, e **`sf.setInterval(fn, ms, ...)`** la esegue ogni `ms` millisecondi, con un minimo di 10. Entrambe restituiscono un numero da passare a **`sf.clearTimer(number)`**. Uno script può avere fino a 100 timer contemporaneamente. I timer vengono eseguiti come attività.
*   **`sf.sleep(ms)`** [attende](#waiting) per `ms` millisecondi.
*   **`sf.run(fn, ...)`** esegue una funzione come attività, così la funzione può attendere.
*   **`sf.clock()`** *Versione 2* restituisce un conteggio in millisecondi che può solo aumentare, per misurare il tempo trascorso. `os.time()` e `os.date()` restituiscono la data e l'ora.
*   **`sf.apiVersion`** è la versione dell'API di scripting di questa installazione di SandFly.
*   **`sf.manifest()`** restituisce il manifest dello script.

### Lua e file {#lua-and-files}

*   **`require(name)`** carica un altro file Lua del pacchetto una sola volta e restituisce ciò che restituisce quel file. `require('lib.words')` carica `lib/words.lua`. I nomi possono contenere lettere, cifre, `_`, `-` e punti.
*   **`sf.readFile(path)`** *Versione 2* restituisce il testo di un file del pacchetto, per esempio `'data/words.txt'`, fino a 1 MB, oppure `nil` se il file non c'è.
*   **`json.encode(value)`** e **`json.decode(text)`**, disponibili anche come `sf.json`, convertono i valori Lua in testo JSON e viceversa. Una tabella vuota viene codificata come `[]`, una tabella con soli valori elencati viene codificata come lista e `json.null` rappresenta `null`. `json.decode` restituisce `nil` per `null`.

### Spazio di archiviazione condiviso {#shared-storage}

*Versione 8.* `sf.files` legge e modifica i file di testo nello spazio di archiviazione condiviso, dove si trovano cartelle come Documents e Download. Richiede l'autorizzazione `files` e **Accesso a tutti i file** per SandFly nelle impostazioni di Android. Senza questo accesso, la chiamata genera un errore. Se la chiamata proviene da un comando, da una voce del menu **Azioni** aggiunta dallo script o da un elemento di un modulo, SandFly mostra anche una finestra di dialogo con **Apri le impostazioni**, che apre la relativa pagina delle impostazioni di Android. Dopo aver consentito l'accesso, esegui di nuovo il comando.

*   **`sf.files.read(path)`** restituisce il testo di un file, fino a 1 MB, oppure `nil` se il file non c'è.
*   **`sf.files.write(path, text, options)`** salva il testo in un file, sostituendone il contenuto precedente, e crea le cartelle che lo contengono. `options.append = true` aggiunge il testo alla fine. Un file può arrivare a 1 MB.
*   **`sf.files.list(path)`** elenca per nome i file e le cartelle contenuti in una cartella, con record `{ name, folder, size, modified }`. `folder` vale `true` per una cartella, `size` è in byte e `modified` è un timestamp come quello restituito da `os.time()`. Restituisce `nil` se la cartella non esiste e genera un errore per più di 2.000 file. Senza `path`, elenca il contenuto della cartella principale.
*   **`sf.files.delete(path)`** elimina un file o una cartella vuota e indica se l'eliminazione è riuscita.

Il percorso parte dalla cartella principale dello spazio di archiviazione condiviso, come `'Documents/notes.txt'`, oppure è un percorso assoluto, come `'/storage/emulated/0/Documents/notes.txt'` o un percorso sulla scheda di memoria. L'accesso alla cartella `Android`, che contiene i file delle app, e a qualsiasi posizione fuori dallo spazio di archiviazione condiviso genera un errore.

```lua
-- In a command.
sf.files.write('Documents/log.txt', os.date() .. '\n', { append = true })
```

Lo spazio di archiviazione condiviso richiede Android 11 o successivo. Questa funzione non è disponibile nell'edizione di SandFly di Google Play.

## Gesti {#gestures}

Questi sono i nomi da usare per `gesture` nei comandi e in `sf.bind`. SandFly rifiuta un manifest che nomina un gesto sconosciuto e `sf.bind` genera un errore in quel caso.

`swipeUp`, `swipeDown`, `swipeLeft`, `swipeRight`, `swipeUpThenDown`, `swipeDownThenUp`, `swipeLeftThenRight`, `swipeRightThenLeft`, `swipeUpThenLeft`, `swipeUpThenRight`, `swipeDownThenLeft`, `swipeDownThenRight`, `swipeLeftThenUp`, `swipeLeftThenDown`, `swipeRightThenUp`, `swipeRightThenDown`, `doubleTap`, `doubleTapAndHold`, `twoFingerTap`, `twoFingerDoubleTap`, `twoFingerTripleTap`, `twoFingerTapAndHold`, `twoFingerDoubleTapAndHold`, `twoFingerTripleTapAndHold`, `twoFingerSwipeUp`, `twoFingerSwipeDown`, `twoFingerSwipeLeft`, `twoFingerSwipeRight`, `twoFingerSwipeUpThenLeft`, `twoFingerSwipeUpThenRight`, `twoFingerSwipeDownThenLeft`, `twoFingerSwipeDownThenRight`, `twoFingerSwipeLeftThenUp`, `twoFingerSwipeLeftThenDown`, `twoFingerSwipeRightThenUp`, `twoFingerSwipeRightThenDown`, `twoFingerRotateClockwise`, `twoFingerRotateCounterclockwise`, `threeFingerTap`, `threeFingerDoubleTap`, `threeFingerTripleTap`, `threeFingerQuadrupleTap`, `threeFingerTapAndHold`, `threeFingerDoubleTapAndHold`, `threeFingerTripleTapAndHold`, `threeFingerSwipeUp`, `threeFingerSwipeDown`, `threeFingerSwipeLeft`, `threeFingerSwipeRight`, `fourFingerTap`, `fourFingerDoubleTap`, `fourFingerTripleTap`, `fourFingerDoubleTapAndHold`, `fourFingerSwipeUp`, `fourFingerSwipeDown`, `fourFingerSwipeLeft`, `fourFingerSwipeRight`, `fingerprintSwipeUp`, `fingerprintSwipeDown`, `fingerprintSwipeLeft` e `fingerprintSwipeRight`.

SandFly riconosce i gesti seguenti solo mentre un comando o uno script li usa. `tripleTap`, `quadrupleTap`, `edgeSwipeUpFromBottom`, `edgeLongSwipeUpFromBottom`, `edgeSwipeDownFromTopLeft`, `edgeLongSwipeDownFromTopLeft`, `edgeSwipeDownFromTopRight`, `edgeLongSwipeDownFromTopRight`, `edgeSwipeRightFromLeftTop`, `edgeLongSwipeRightFromLeftTop`, `edgeSwipeRightFromLeftBottom`, `edgeLongSwipeRightFromLeftBottom`, `edgeSwipeLeftFromRightTop`, `edgeLongSwipeLeftFromRightTop`, `edgeSwipeLeftFromRightBottom`, `edgeLongSwipeLeftFromRightBottom`, `edgeSwipeUpAlongLeft`, `edgeSwipeDownAlongLeft`, `edgeSwipeUpAlongRight`, `edgeSwipeDownAlongRight`, `edgeSwipeLeftAlongTop`, `edgeSwipeRightAlongTop`, `edgeSwipeLeftAlongBottom`, `edgeSwipeRightAlongBottom`, `cornerTapTopLeft`, `cornerDoubleTapTopLeft`, `cornerTripleTapTopLeft`, `cornerDoubleTapAndHoldTopLeft`, `cornerTripleTapAndHoldTopLeft`, `cornerTapTopRight`, `cornerDoubleTapTopRight`, `cornerTripleTapTopRight`, `cornerDoubleTapAndHoldTopRight`, `cornerTripleTapAndHoldTopRight`, `cornerTapBottomLeft`, `cornerDoubleTapBottomLeft`, `cornerTripleTapBottomLeft`, `cornerDoubleTapAndHoldBottomLeft`, `cornerTripleTapAndHoldBottomLeft`, `cornerTapBottomRight`, `cornerDoubleTapBottomRight`, `cornerTripleTapBottomRight`, `cornerDoubleTapAndHoldBottomRight`, `cornerTripleTapAndHoldBottomRight`, `twoFingerTapThenSwipeUp`, `twoFingerTapThenSwipeDown`, `twoFingerTapThenSwipeLeft`, `twoFingerTapThenSwipeRight`, `twoFingerDoubleTapThenSwipeUp`, `twoFingerDoubleTapThenSwipeDown`, `twoFingerDoubleTapThenSwipeLeft`, `twoFingerDoubleTapThenSwipeRight`, `twoFingerTripleTapThenSwipeUp`, `twoFingerTripleTapThenSwipeDown`, `twoFingerTripleTapThenSwipeLeft`, `twoFingerTripleTapThenSwipeRight`, `threeFingerTapThenSwipeUp`, `threeFingerTapThenSwipeDown`, `threeFingerTapThenSwipeLeft`, `threeFingerTapThenSwipeRight`, `threeFingerDoubleTapThenSwipeUp`, `threeFingerDoubleTapThenSwipeDown`, `threeFingerDoubleTapThenSwipeLeft`, `threeFingerDoubleTapThenSwipeRight`, `threeFingerTripleTapThenSwipeUp`, `threeFingerTripleTapThenSwipeDown`, `threeFingerTripleTapThenSwipeLeft`, `threeFingerTripleTapThenSwipeRight`, `fourFingerTapThenSwipeUp`, `fourFingerTapThenSwipeDown`, `fourFingerTapThenSwipeLeft`, `fourFingerTapThenSwipeRight`, `fourFingerDoubleTapThenSwipeUp`, `fourFingerDoubleTapThenSwipeDown`, `fourFingerDoubleTapThenSwipeLeft`, `fourFingerDoubleTapThenSwipeRight`, `fourFingerTripleTapThenSwipeUp`, `fourFingerTripleTapThenSwipeDown`, `fourFingerTripleTapThenSwipeLeft`, `fourFingerTripleTapThenSwipeRight`, `twoFingerTapThenOneFingerSwipeUp`, `twoFingerTapThenOneFingerSwipeDown`, `twoFingerTapThenOneFingerSwipeLeft`, `twoFingerTapThenOneFingerSwipeRight`, `twoFingerDoubleTapThenOneFingerSwipeUp`, `twoFingerDoubleTapThenOneFingerSwipeDown`, `twoFingerDoubleTapThenOneFingerSwipeLeft`, `twoFingerDoubleTapThenOneFingerSwipeRight`, `twoFingerTripleTapThenOneFingerSwipeUp`, `twoFingerTripleTapThenOneFingerSwipeDown`, `twoFingerTripleTapThenOneFingerSwipeLeft`, `twoFingerTripleTapThenOneFingerSwipeRight`, `twoFingerPinch`, `twoFingerSpread`, `threeFingerPinch`, `threeFingerSpread`, `fourFingerPinch`, `fourFingerSpread`, `twoFingerScrub`, i gesti con un dito mantenuto appoggiato `holdThenTap`, `holdThenDoubleTap`, `holdThenTripleTap`, `holdThenSwipeUp`, `holdThenSwipeDown`, `holdThenSwipeLeft`, `holdThenSwipeRight`, `holdThenSwipeUpThenDown`, `holdThenSwipeDownThenUp`, `holdThenSwipeLeftThenRight`, `holdThenSwipeRightThenLeft`, `holdThenSwipeUpThenLeft`, `holdThenSwipeUpThenRight`, `holdThenSwipeDownThenLeft`, `holdThenSwipeDownThenRight`, `holdThenSwipeLeftThenUp`, `holdThenSwipeLeftThenDown`, `holdThenSwipeRightThenUp`, `holdThenSwipeRightThenDown`, `holdThenTwoFingerTap`, `holdThenTwoFingerDoubleTap`, `holdThenTwoFingerTripleTap`, `holdThenTwoFingerSwipeUp`, `holdThenTwoFingerSwipeDown`, `holdThenTwoFingerSwipeLeft`, `holdThenTwoFingerSwipeRight`, `holdThenTwoFingerSwipeUpThenDown`, `holdThenTwoFingerSwipeDownThenUp`, `holdThenTwoFingerSwipeLeftThenRight`, `holdThenTwoFingerSwipeRightThenLeft`, `holdThenTwoFingerSwipeUpThenLeft`, `holdThenTwoFingerSwipeUpThenRight`, `holdThenTwoFingerSwipeDownThenLeft`, `holdThenTwoFingerSwipeDownThenRight`, `holdThenTwoFingerSwipeLeftThenUp`, `holdThenTwoFingerSwipeLeftThenDown`, `holdThenTwoFingerSwipeRightThenUp`, `holdThenTwoFingerSwipeRightThenDown`, `holdThenThreeFingerTap`, `holdThenThreeFingerDoubleTap`, `holdThenThreeFingerTripleTap`, `holdThenThreeFingerSwipeUp`, `holdThenThreeFingerSwipeDown`, `holdThenThreeFingerSwipeLeft`, `holdThenThreeFingerSwipeRight`, `holdThenThreeFingerSwipeUpThenDown`, `holdThenThreeFingerSwipeDownThenUp`, `holdThenThreeFingerSwipeLeftThenRight`, `holdThenThreeFingerSwipeRightThenLeft`, `holdThenThreeFingerSwipeUpThenLeft`, `holdThenThreeFingerSwipeUpThenRight`, `holdThenThreeFingerSwipeDownThenLeft`, `holdThenThreeFingerSwipeDownThenRight`, `holdThenThreeFingerSwipeLeftThenUp`, `holdThenThreeFingerSwipeLeftThenDown`, `holdThenThreeFingerSwipeRightThenUp`, `holdThenThreeFingerSwipeRightThenDown`, `holdThenEdgeSwipeDownFromTop`, `holdThenEdgeSwipeUpFromBottom`, `holdThenEdgeSwipeRightFromLeft`, `holdThenEdgeSwipeLeftFromRight`, `holdThenEdgeSwipeUpAlongLeft`, `holdThenEdgeSwipeDownAlongLeft`, `holdThenEdgeSwipeUpAlongRight`, `holdThenEdgeSwipeDownAlongRight`, `holdThenEdgeSwipeLeftAlongTop`, `holdThenEdgeSwipeRightAlongTop`, `holdThenEdgeSwipeLeftAlongBottom`, `holdThenEdgeSwipeRightAlongBottom`, `holdThenCornerTapTopLeft`, `holdThenCornerDoubleTapTopLeft`, `holdThenCornerTripleTapTopLeft`, `holdThenCornerTapTopRight`, `holdThenCornerDoubleTapTopRight`, `holdThenCornerTripleTapTopRight`, `holdThenCornerTapBottomLeft`, `holdThenCornerDoubleTapBottomLeft`, `holdThenCornerTripleTapBottomLeft`, `holdThenCornerTapBottomRight`, `holdThenCornerDoubleTapBottomRight`, `holdThenCornerTripleTapBottomRight`, `holdThenTwoFingerRotateClockwise`, `holdThenTwoFingerRotateCounterclockwise`, gli stessi gesti con il dito mantenuto appoggiato in una metà o in un quarto dello schermo, denominati con `holdInTopHalf`, `holdInBottomHalf`, `holdInLeftHalf`, `holdInRightHalf`, `holdInTopLeftQuarter`, `holdInTopRightQuarter`, `holdInBottomLeftQuarter` o `holdInBottomRightQuarter` al posto di `hold`, come `holdInTopHalfThenSwipeRight`, e gli scorrimenti con mantenimento `swipeUpAndHold`, `swipeDownAndHold`, `swipeLeftAndHold`, `swipeRightAndHold`, `swipeUpThenDownAndHold`, `swipeDownThenUpAndHold`, `swipeLeftThenRightAndHold`, `swipeRightThenLeftAndHold`, `swipeUpThenLeftAndHold`, `swipeUpThenRightAndHold`, `swipeDownThenLeftAndHold`, `swipeDownThenRightAndHold`, `swipeLeftThenUpAndHold`, `swipeLeftThenDownAndHold`, `swipeRightThenUpAndHold` e `swipeRightThenDownAndHold`, e gli scorrimenti in tre direzioni, denominati allo stesso modo, come `swipeRightThenUpThenRight` e `swipeUpThenDownThenUp`, e gli scorrimenti in due tratti, come `swipeRightLiftSwipeUp`, `swipeDownLiftSwipeDown`, `swipeUpThenLeftLiftSwipeRight` e `swipeUpLiftSwipeRightThenDown`, per i quali occorre anche impostare **Tempo tra gli scorrimenti in due tratti**. Gli scorrimenti lungo un bordo a cui è associato un menu vengono gestiti dal menu. Lo stesso vale per gli scorrimenti da quel bordo verso l'interno quando il menu si apre con quel gesto e **Scorri dal bordo verso l'interno** è attivo.

SandFly rileva i tocchi sul retro (`backDoubleTap`, `backTripleTap` e `backQuadrupleTap`) e lo scuotimento (`shake`) tramite l'accelerometro, solo mentre un comando o uno script caricato li usa.

## Test e debug {#testing-and-debugging}

### Il log {#the-log}

**Log**, nella pagina dello script, elenca ciò che lo script ha scritto con `print` e `sf.log`, tutti gli errori e gli avvisi di SandFly. Mostra le voci più recenti per prime, con l'ora e il livello di ciascuna. Conserva le ultime 300 voci di ogni script, fino a 4.000 caratteri ciascuna, dall'avvio di SandFly. **Copia log** lo copia partendo dalle voci più vecchie. **Cancella log** lo svuota.

SandFly scrive nel log anche queste voci.

*   «Loaded for *package*» ogni volta che lo script viene caricato, al livello debug.
*   Un solo avviso per ogni hook, regola, azione o assegnazione ignorati per un'autorizzazione mancante, per esempio «onFocus needs the screen permission, so it is not used».
*   Un avviso per ogni azione di una regola il cui elemento non viene trovato e un solo avviso per ogni hook del parlato che supera il tempo a disposizione.
*   Un avviso quando le versioni dell'API dichiarate nel manifest non sono compatibili con questa installazione di SandFly.

Le voci arrivano al log di sistema di Android con il tag `SandFlyScript`, secondo il livello impostato in **Impostazioni sviluppatore** > **Livello di output del log**. Possono contenere ciò che appare sullo schermo. Perciò il log dello script le contiene sempre e quello di sistema, per impostazione predefinita, non le contiene.

### Errori {#errors}

Gli errori in un hook, un comando, un timer o una funzione di callback finiscono nel log con il punto in cui si sono verificati, per esempio `onFocus:` o `command unread:`, il messaggio e la traccia dello stack. Lo script resta caricato e gli altri hook continuano a funzionare. Un errore durante l'esecuzione di `main.lua` in fase di caricamento compare nel log con il prefisso `Loading:` e impedisce il caricamento dello script.

L'importazione rifiuta uno script con un manifest che SandFly non riesce a leggere e mostra il motivo, per esempio «The manifest needs author» o «Unknown rule fields: lable».

SandFly disattiva lo script dopo 5 errori in un minuto o quando supera il tempo a disposizione 3 volte in 5 minuti, pronuncia «*nome* disattivato dopo errori ripetuti. Consulta il log in Script.» e scrive «Turned off after repeated errors» nel log. Disattiva lo script anche quando una singola chiamata blocca tutti gli script per più di 20 secondi e riavvia gli altri script. Dopo aver corretto l'errore, riattiva lo script dalla sua pagina.

### Ricarica uno script {#reload-a-script}

*   Importa nuovamente il file con **Importa script**. Il nuovo codice sostituisce il precedente e vengono conservati i dati memorizzati, le impostazioni e le scelte sulle autorizzazioni.
*   Cambia il codice con **Modifica codice** nella pagina dello script e seleziona **Salva**. Come con **Importa script**, vengono conservati i dati memorizzati, le impostazioni e le scelte sulle autorizzazioni.
*   Disattiva e riattiva lo script usando l'interruttore **Attiva** nella sua pagina. Lo script viene ricaricato e le sue variabili vengono reinizializzate.
*   Uno script con `apps` viene ricaricato ogni volta che la sua app torna in primo piano.

### Suggerimenti {#tips}

*   Prima di provare uno script di cui ancora non ti fidi, assegna **Attiva o disattiva tutti gli script** a un gesto. Gli script non possono intercettare il gesto assegnato a questo comando. **Script** > **Disattiva tutti gli script** ha lo stesso effetto.
*   Usa **Esamina elemento selezionato**, **Copia dettagli elemento** e **Copia albero della schermata** per trovare ID e testi per le query. Consulta [Trova i dettagli di un elemento](#find-the-details-of-an-item).
*   Usa `print` con le tabelle per vedere cosa riceve un hook. `sf.onScroll(function(e) print(e) end)` scrive l'evento come JSON.
*   Racchiudi le chiamate che possono fallire, come `sf.fetch` e `sf.device.set`, in `pcall`.
*   Mantieni brevi gli hook del parlato. Esegui le operazioni lente in `onAppEnter` o in un timer e conserva i risultati in variabili.

## Limiti {#limits}

*   Uno script ha 2 secondi per caricare il file principale e 2 secondi per ogni chiamata allo script, per esempio un hook o un comando. Gli hook del parlato si dividono 30 millisecondi. Le funzioni `onActions` e `sf.onReadingControl` dispongono di 250 millisecondi, e le loro azioni vengono usate solo se rispondono entro 50 millisecondi. La ricerca sullo schermo rientra in quel tempo e si ferma allo scadere.
*   Mentre un'attività attende, l'attesa non viene conteggiata. Ogni tratto tra un'attesa e l'altra ha a disposizione 2 secondi.
*   Uno script può usare 32 MB di memoria. `string.rep` può creare testo fino a 8 MB.
*   SandFly controlla tempo e memoria ogni 10.000 istruzioni Lua e interrompe la chiamata con un errore che `pcall` non può intercettare. Una singola chiamata a una funzione di libreria, per esempio una ricerca di corrispondenze su un testo lungo con più `.-` o `.*`, viene eseguita fino alla fine. Usa quindi pattern semplici sui testi lunghi.
*   Un manifest può contenere fino a 500 regole, di cui 100 con `match`, 50 comandi, 20 voci di navigazione e 20 controlli di lettura. Una regola può contenere fino a 10 azioni, un'azione fino a 10 passaggi e `read` fino a 12 parti.
*   Uno script può aggiungere 200 regole, avere contemporaneamente 100 timer, 8 richieste, 8 finestre di dialogo e finestre a schermo intero 2 operazioni di riconoscimento del testo e 4 letture di widget, e conservare 524.288 caratteri nei dati memorizzati.
*   Il testo per il parlato e le finestre di dialogo viene troncato a 20.000 caratteri, il testo braille a 1.000, i messaggi del log a 4.000 e i testi per `sf.text` a 10.000. Le chiavi in `sf.storage` possono contenere da 1 a 200 caratteri. Le chiavi delle impostazioni e gli ID dei comandi possono contenerne fino a 64.
*   Un file `.lua` può arrivare a 1 MB. Un file `.zip` può arrivare a 5 MB e contenere fino a 200 file, per un totale di 5 MB dopo l'estrazione. Le letture di `sf.readFile`, `sf.files` e dei file delle macro arrivano fino a 1 MB.

## Pubblica uno script {#publish-a-script}

Per condividere uno script, caricalo nella directory di SandFly. Apri la sua pagina in **Script** e seleziona **Carica nella directory di SandFly**. Il primo account che carica un `id` del manifest ne diventa il proprietario. Ogni caricamento richiede una `version` superiore e viene rifiutata una copia di uno script già presente nella directory. Le righe `-- SandFly signature:` vengono rimosse al caricamento. Lo sviluppatore di SandFly firma gli script della directory dopo averli controllati e solo le versioni firmate aggiornano automaticamente le copie installate.

Puoi anche mettere il file `.lua` o `.zip` in un repository pubblico su GitHub, GitLab, Codeberg, Gitea (gitea.com) o Bitbucket. Gli utenti aggiungono il repository, o un ramo o una cartella al suo interno, come origine degli script in **Script** > **Origini degli script** > **Aggiungi origine**.

*   `github.com/owner/repository` o `github.com/owner/repository/tree/main/scripts`
*   `gitlab.com/group/repository` o `gitlab.com/group/subgroup/repository/-/tree/main/scripts`
*   `codeberg.org/owner/repository` o `codeberg.org/owner/repository/src/branch/main/scripts`
*   `gitea.com/owner/repository`, con la stessa sintassi di Codeberg
*   `bitbucket.org/workspace/repository` o `bitbucket.org/workspace/repository/src/main/scripts`

Un'origine elenca fino a 200 file `.lua` e `.zip` presenti direttamente nella cartella. L'utente può installare uno script anche da un link `https` al file.

SandFly controlla una volta al giorno se esiste una `version` più recente degli script installati, nell'origine da cui è stato installato ciascuno script e con lo stesso nome di file. Uno script installato senza un'origine nota viene trovato tramite un file che prende il nome dal suo `id`, per esempio `my-script.lua`. Con **Aggiorna gli script automaticamente** attivo, SandFly installa una versione più recente senza chiedere conferma quando ha lo stesso `author`, non richiede nuove autorizzazioni, è compatibile con la versione dell'API di questa installazione di SandFly e proviene dall'origine dello script. Le altre versioni più recenti sono elencate in **Aggiornamenti** nella schermata **Script** e vengono installate dopo aver confermato nella finestra di installazione, che elenca le nuove autorizzazioni e avvisa se è cambiato l'autore.

SandFly firma gli script nel proprio repository, [aaron-gh/sandfly-scripts](https://github.com/aaron-gh/sandfly-scripts). La firma è l'ultima riga di `main.lua`, inizia con `-- SandFly signature:` e copre tutti i file dello script. La finestra di installazione mostra **Firmato da SandFly.** per uno script firmato, avverte che la firma non corrisponde se uno script firmato è stato cambiato dopo la firma e mostra **Non firmato da SandFly.** per gli altri script. Una versione più recente dal repository di SandFly viene installata senza conferma solo se SandFly l'ha firmata.

## Il generatore di script {#the-script-builder}

**Script** > **Nuovo script** ti permette di creare uno script senza scrivere codice. Puoi configurare app, regole, controlli di lettura, comandi, attivatori, modifiche del parlato e impostazioni e aggiungere codice Lua. Il capitolo [Script ed etichette personalizzate](user-guide/en/21-scripts.md) della guida utente di SandFly lo descrive in **Crea uno script**. Per chi scrive script valgono anche i dettagli seguenti.

*   Uno script creato con il generatore è uno script normale. Il generatore scrive in `main.lua` il manifest, una riga di Lua per ogni comando, attivatore e modifica del parlato e, in fondo, il testo di **Codice** > **Codice Lua**. Conserva i passaggi di ogni comando e attivatore in un file in `macros/`. Lo script esegue i passaggi con [`sf.macros.run`](#macros).
*   Il generatore aggiunge al manifest le autorizzazioni richieste dalle varie parti dello script. **Codice** > **Autorizzazioni aggiuntive** ne aggiunge altre, per esempio `java`. La sintassi del codice Lua viene verificata prima del salvataggio.
*   Se una modifica rende il manifest inaccettabile per SandFly, per esempio aggiungendo regole a uno script caricato su richiesta, SandFly indica il motivo e non salva la modifica.
*   **Copia nel generatore di script**, nella pagina di uno script creato fuori dal generatore, crea una copia modificabile nel generatore, con il manifest suddiviso nelle parti del generatore, il codice come codice Lua e gli altri file dello script.
*   **Esporta script** salva uno script creato con il generatore come file `.zip`. **Importa script** lo installa e lo script resta modificabile nel generatore.
*   **Crea uno script con SandFly Pro** e **Modifica con SandFly Pro** scrivono uno script nel generatore a partire da una descrizione. Finché l'utente non seleziona **Accetta**, lo script viene eseguito senza le autorizzazioni `network`, `files` e `java`.

## Script di esempio {#example-scripts}

Gli esempi si trovano in [docs/scripting/examples](scripting/examples).

*   [example-plugin.lua](scripting/examples/example-plugin.lua) pronuncia il nome di ogni app quando passi a essa e conta quante volte viene aperta. Mostra `onAppEnter`, `sf.storage` e le impostazioni di tipo interruttore. È incluso in SandFly e puoi installarlo con **Script** > **Aggiungi lo script di esempio**.
*   [notepad.lua](scripting/examples/notepad.lua) è un blocco note nelle finestre di SandFly, che puoi aprire dal menu di SandFly o con il modificatore SandFly e N. Mostra `sf.ui.window`, le liste `items` con azioni, `sf.ui.confirm` sopra una finestra e la memorizzazione dei dati.
*   [wikipedia-search.lua](scripting/examples/wikipedia-search.lua) cerca in Wikipedia e apre l'articolo scelto. Mostra uno script caricato su richiesta, `sf.ui.prompt`, `sf.fetch` con JSON, `sf.ui.choose` e `sf.system.openUrl`.
*   [talking-clock.lua](scripting/examples/talking-clock.lua) pronuncia l'ora ogni ora o mezz'ora e su comando. Mostra `keepLoaded`, le impostazioni di tipo lista, `onSettingChange` e i timer.
