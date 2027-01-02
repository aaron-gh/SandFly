# File di elementi di SandFly {#sandfly-item-files}

Un file di elementi contiene elementi di SandFly come macro, profili dei gesti, mappe dei tasti, gesti e scorciatoie da tastiera nelle app, profili delle impostazioni, voci dei dizionari, caratteri braille personalizzati e comandi vocali personalizzati. Puoi esportare, condividere e modificare questi file, scriverli a mano o con una chat AI e importarli su qualsiasi telefono con SandFly.

Un file di elementi è testo UTF-8; un file con un'altra codifica non viene importato.

I file di elementi e i file di impostazioni sono due formati distinti. Un file di elementi contiene soltanto gli elementi che hai incluso. Per salvare tutte le impostazioni in un file di impostazioni, usa **Backup e ripristino** > **Esporta impostazioni**.

## Esportare e importare {#export-and-import}

Ogni schermata degli elementi contiene **Esporta in file** e **Importa da file**. In una schermata con un elenco, **Esporta in file** salva tutti gli elementi dell'elenco. Nella schermata di un singolo elemento salva soltanto quell'elemento.

| Elementi | Schermata |
| --- | --- |
| Macro | **Impostazioni** > **Macro** |
| Gesti | **Impostazioni** > **Gesti** (esporta lo schema dei gesti in uso come profilo dei gesti) |
| Profili dei gesti | **Impostazioni** > **Gesti** > **Profili dei gesti** |
| Gesti nelle app | **Impostazioni** > **Gesti** > **Gesti nelle app** |
| Scorciatoie da tastiera nelle app | **Impostazioni** > **Scorciatoie da tastiera** > **Scorciatoie da tastiera nelle app** |
| Mappe dei tasti | **Impostazioni** > **Scorciatoie da tastiera** (esporta la mappa dei tasti in uso) |
| Profili delle impostazioni | **Impostazioni** > **Profili delle impostazioni** |
| Dizionario vocale | **Impostazioni** > **Voce** > **Dizionario vocale** |
| Dizionario dei simboli | **Impostazioni** > **Voce** > **Dizionario dei simboli** |
| Dizionario braille | **Impostazioni** > **Braille** > **Dizionario braille** |
| Caratteri braille personalizzati | **Impostazioni** > **Braille** > **Tastiera braille** > **Caratteri braille personalizzati** |
| Comandi vocali personalizzati | **Impostazioni** > **Comandi vocali** |

**Importa da file** importa tutto il contenuto del file, qualunque sia la schermata da cui lo usi. Un elemento importato sostituisce quello dello stesso tipo con lo stesso nome, senza distinzione tra maiuscole e minuscole. Gli altri elementi rimangono disponibili. Le voci dei dizionari sostituiscono quelle con lo stesso testo da cercare nella stessa app e per lo stesso motore di sintesi vocale; quando una di queste voci ha una sostituzione diversa, SandFly chiede prima se sostituirla o mantenerla. I caratteri braille personalizzati sostituiscono quelli con lo stesso testo nella stessa tabella braille. I comandi vocali personalizzati sostituiscono quelli con la stessa frase.

Dopo l'importazione, SandFly elenca ciò che ha escluso, tra cui comandi, gesti, tasti e impostazioni sconosciuti, voci senza nome ed espressioni regolari rifiutate.

**Backup e ripristino** > **Riferimento del formato del file di esportazione** salva questo documento seguito dai gesti, dai comandi, dai tasti, dalle tastiere e dalle impostazioni del telefono, con il valore attuale di ciascuna impostazione. Per far scrivere degli elementi a una chat AI, forniscile questo file assieme a una descrizione degli elementi da scrivere.

## Il file {#the-file}

Un file di elementi è un oggetto JSON. Il valore di `format` è `"sandfly-items"` e quello di `version` è `1`. Ogni tipo di elemento ha un elenco con un nome proprio. Il file può contenere qualsiasi combinazione di questi elenchi, in qualsiasi ordine. Un file caricato nella directory di SandFly può contenere anche un testo `description`. La directory mostra la descrizione e l'importazione la ignora.

```json
{
  "format": "sandfly-items",
  "version": 1,
  "macros": [],
  "gestureProfiles": [],
  "keymaps": [],
  "apps": [],
  "settingsProfiles": [],
  "speechDictionary": [],
  "symbolDictionary": [],
  "brailleDictionary": [],
  "brailleCharacters": [],
  "voiceCommands": []
}
```

SandFly ignora il testo prima della prima `{` e dopo l'ultima `}`. Puoi quindi salvare e importare direttamente una risposta copiata da una chat AI, inclusi i delimitatori del blocco di codice. Puoi usare commenti che iniziano con `//` o `#`. Il file può occupare al massimo 2 MB e contenere fino a 1.000 elementi per elenco.

## Comandi {#commands}

I gesti, le scorciatoie da tastiera, i passaggi delle macro e i comandi vocali eseguono comandi. Scrivi il comando usando il suo valore, per esempio `"READ_FROM_TOP"` o `"NEXT"`. Il riferimento del formato dei file elenca il valore e il nome di ogni comando del telefono. Usa `"UNASSIGNED"` per evitare che un gesto o una combinazione di tasti esegua un comando in un'app o in un profilo.

Per il comando **Apri l'app**, scrivi `"OPEN_APP:"` seguito dal nome del pacchetto dell'app, per esempio `"OPEN_APP:com.google.android.gm"`, oppure dal componente elencato nel riferimento del formato dei file. L'app deve essere già installata quando importi il file.

Il comando di una macro è `"MACRO:"` seguito dal suo `id` nel file o dal suo nome, per esempio `"MACRO:Open mail"`. Il comando di un profilo dei gesti è `"GESTURE_PROFILE:"` seguito dal suo `id` o nome. Il solo `"GESTURE_PROFILE:"` passa al profilo **Predefinito**. I file esportati usano gli ID e includono le macro eseguite dagli elementi che contengono.

## Gesti {#gestures}

Scrivi il gesto usando la sua chiave, per esempio `"pref_shortcut_up"` per **Scorri verso l'alto**. Il riferimento del formato dei file elenca la chiave e il nome di ogni gesto.

## Scorciatoie da tastiera {#keyboard-shortcuts}

Scrivi la scorciatoia unendo i tasti con `+`, per esempio `"SandFly+Shift+Right"` o `"Ctrl+Alt+H"`. `SandFly` indica il tasto SandFly della mappa dei tasti. I modificatori sono `Shift`, `Ctrl`, `Alt`, `Meta`, `Sym` e `Fn`. Per un tasto usa una lettera, una cifra o uno dei nomi seguenti. Puoi usare `Left`, `Right`, `Up`, `Down`, `Center`, `Enter`, `Space`, `Backspace`, `Delete`, `Escape`, `Tab`, `PageUp`, `PageDown`, `Home`, `End`, `Insert`, `Menu`, `Grave`, `Minus`, `Equals`, `LeftBracket`, `RightBracket`, `Backslash`, `Semicolon`, `Apostrophe`, `Comma`, `Period`, `Slash`. Puoi anche usare il nome del tasto in Android senza `KEYCODE_`, per esempio `F5` o `Numpad_5`. I nomi non distinguono tra maiuscole e minuscole.

Una scorciatoia che funziona solo mentre modifichi un campo di testo termina con `while editing`, per esempio `"Ctrl+B while editing"`. Una che funziona solo in modalità navigazione termina con `in browse mode`, per esempio `"B in browse mode"`.

Per scrivere una sequenza come quelle della mappa dei tasti SandFly, indica i tasti iniziali, una virgola e il secondo tasto, per esempio `"SandFly+O, H"`. Per due pressioni del tasto SandFly scrivi `"SandFly twice"`.

La mappa dei tasti per telefoni con tastiera accetta anche diversi tipi di pressione. Per i soli modificatori usa il suffisso `alone`, come in `"SandFly alone"` e `"SandFly+Shift alone"`. Per un tasto o più modificatori premuti due volte di seguito usa `twice`, come in `"Enter twice"` e `"Alt alone twice"`. Per tenere premuti i soli modificatori o un tasto, usa `held`, come in `"Alt+Shift held"` e `"K held"`. Al di fuori della digitazione, tenendo premuto il tasto esegui la scorciatoia assegnata alla pressione prolungata, mentre premendolo brevemente esegui la scorciatoia del tasto stesso.

## Macro {#macros}

```json
{
  "id": "open-mail",
  "name": "Open mail",
  "condition": [{ "test": "keyboard", "not": true }],
  "steps": [
    { "type": "open_app", "app": "OPEN_APP:com.google.android.gm" },
    { "type": "tap", "label": "Compose", "timeout": 5000 },
    { "type": "wait", "ms": 500 },
    { "type": "command", "command": "READ_FROM_TOP" }
  ]
}
```

`id` è facoltativo. Gli altri elementi del file possono identificare la macro con questo ID. `condition` è facoltativo. Se lo ometti, la macro si esegue sempre. Il campo facoltativo `app` contiene il nome del pacchetto dell'app in cui si esegue la macro, per esempio `"com.whatsapp"`. Se lo ometti, la macro si esegue in tutte le app. Quando una macro senza `app` contiene in `condition` un test `app` senza negazione e senza `"or"`, il pacchetto di quel test diventa il valore di `app`. Con `"actions": true` la macro compare nel menu **Azioni** degli elementi della sua app o di tutte le app. `actionsCondition` è una condizione facoltativa, come `condition`. Se la specifichi, la macro compare nel menu **Azioni** solo quando la condizione è soddisfatta, per esempio `[{ "test": "focused", "label": "Send", "not": true }]`. Con `"silentStop": true` la macro si interrompe senza un annuncio vocale quando un passaggio non trova il suo elemento o quando scade il tempo di attesa di `wait_until`. Il campo facoltativo `folder` contiene il nome della cartella in cui compare la macro nella schermata **Macro**, tra le cartelle della sua app o di tutte le app, per esempio `"Messages"`. Se ometti `folder`, la macro resta nella cartella della macro che sostituisce. `onConnect` e `onDisconnect` sono facoltativi. La macro si esegue quando si collega o si scollega un'uscita audio. Usa `{ "kind": "any" }`, `"bluetooth"`, `"wired"` oppure `{ "kind": "named", "name": "Pixel Buds" }` per l'uscita con quel nome, senza distinzione tra maiuscole e minuscole.

La tabella elenca i passaggi per `type`.

| Tipo | Campi | Effetto |
| --- | --- | --- |
| `command` | `command` | Esegue un comando |
| `wait` | `ms` | Attende fino a 600000 ms |
| `tap` | `label`, `timeout`, `regex`, `field`, `kind` | Tocca l'elemento il cui testo contiene `label` |
| `tap_position` | `x`, `y` | Tocca lo schermo in `x`, `y`, in pixel a partire dall'angolo in alto a sinistra |
| `touch_hold` | `label`, `hold`, `slide`, `distance`, `timeout`, `regex`, `field`, `kind` | Tocca il centro dell'elemento e tiene premuto per `hold` ms. Poi scorre di `distance` dp nella direzione `slide`, se specificata, e solleva il dito |
| `focus_item` | `label`, `timeout`, `regex`, `field`, `kind` | Sposta il focus di accessibilità sull'elemento |
| `speak_item` | `label`, `timeout`, `regex`, `field`, `kind` | Legge l'elemento |
| `act_item` | `act`, `label`, `times`, `timeout`, `regex`, `field`, `kind` | Esegue un tocco prolungato o uno scorrimento sull'elemento per `times` volte, da 1 a 1000. Il valore di `act` è `"long_press"`, `"scroll_forward"` o `"scroll_backward"`. Uno scorrimento senza `label` scorre l'elenco più grande sullo schermo |
| `speak_text` | `text` | Legge il testo |
| `open_app` | `app` | Apre un'app usando il suo comando **Apri l'app** |
| `type_text` | `text`, `replace` | Digita il testo nel campo con il focus. Con `replace` ne sostituisce il testo |
| `do` | `do`, `text`, `name`, `number` | Esegue l'operazione indicata da `do`. Consulta [Passaggi do](#do-steps) |
| `if` | `condition` | Esegue i passaggi fino al prossimo `else_if`, `else` o `end_if` quando la condizione è soddisfatta |
| `else_if` | `condition` | |
| `else` | | |
| `end_if` | | |
| `repeat` | `count` | Ripete i passaggi fino a `end_repeat`, fino a 1000 volte |
| `repeat_while` | `condition` | Ripete i passaggi fino a `end_repeat` finché la condizione è soddisfatta |
| `end_repeat` | | |
| `exit_loop` | | Esce dal ciclo |
| `stop` | | Interrompe la macro |
| `wait_until` | `condition`, `timeout` | Attende che sia soddisfatta la condizione. La macro si interrompe dopo `timeout` ms, da 500 a 600000, con 10000 come valore predefinito |

Per `tap`, `touch_hold`, `focus_item`, `speak_item` e `act_item`, `timeout` indica quanto attendere l'elemento, da 500 a 60000 ms, con 3000 come valore predefinito. SandFly cerca `label` in qualsiasi punto del testo, della descrizione, del suggerimento, dello stato o del tooltip dell'elemento, senza distinzione tra maiuscole e minuscole. Con `"regex": true` lo interpreta come espressione regolare. `field` limita la ricerca a `"text"`, `"description"`, `"hint"`, `"state"`, `"tooltip"` o `"id"` (l'ID della risorsa). `kind` limita la ricerca agli elementi del tipo indicato, come `kind` nel test `item`. Se lo ometti, la ricerca include tutti i tipi. I valori `x` e `y` di `tap_position` vanno da 0 a 10000. Il passaggio non riesce se la posizione è fuori dallo schermo. Il valore `hold` di `touch_hold` va da 100 a 600000 ms, con 1000 come valore predefinito. Il valore di `slide` è `"up"`, `"down"`, `"left"` o `"right"`. Se lo ometti, il dito si solleva nel punto del tocco. `distance` va da 1 a 1000 dp, con 100 come valore predefinito. Il punto finale dello scorrimento resta entro lo schermo. Il comando **Leggi le coordinate** legge e copia la posizione del centro dell'elemento con il focus. Una macro può avere al massimo 200 passaggi.

Una condizione è un elenco di test. I test sono combinati con «e». Un test con `"or": true` apre un nuovo gruppo combinato con «o». `"not": true` inverte il risultato di un test. Una condizione può contenere fino a 20 test.

| Test | Campi | Soddisfatto quando |
| --- | --- | --- |
| `item` | `label`, `kind`, `regex`, `field` | Un elemento sullo schermo contiene `label` |
| `focused` | `label`, `kind`, `regex`, `field` | L'elemento selezionato o un elemento al suo interno contiene `label`. Con un `label` vuoto e un `kind`, corrisponde a qualsiasi elemento di quel tipo |
| `focus_inside` | `label`, `regex`, `field` | L'elemento selezionato contiene `label` nel proprio testo o si trova all'interno di un elemento che lo contiene. Per esempio, un lettore video può essere individuato tramite il suo ID di risorsa |
| `value` | `name`, `label`, `regex` | Il valore `name` contiene `label`, senza distinzione tra maiuscole e minuscole. Un `label` vuoto corrisponde a qualsiasi valore non vuoto |
| `app` | `package` | L'app della finestra attiva è `package` |
| `keyboard` | | È visibile la tastiera su schermo |
| `locked` | | È visibile la schermata di blocco |

`kind` è facoltativo e accetta `clickable`, `long_clickable`, `editable`, `scrollable`, `adjustable`, `checkable`, `checked`, `selected`, `heading` o `enabled`. Con `clickable`, `long_clickable` e `checked` contano anche gli elementi che si trovano a pochi livelli di distanza dall'elemento con il testo. Con `checked` conta anche un interruttore attivo o una casella di controllo selezionata sulla stessa riga del testo.

### Passaggi do {#do-steps}

Un passaggio `do` esegue l'operazione indicata dal suo campo `do`. I campi `text`, `name` e `number` contengono i dati necessari.

| `do` | Campi | Effetto |
| --- | --- | --- |
| `play_sound` | `text` | Riproduce un suono di SandFly tra `focus`, `actionable`, `click`, `longClick`, `scroll`, `listEnter`, `listExit`, `end`, `enter`, `typo` e `beep` |
| `vibrate` | `number` | Vibra per `number` ms, da 1 a 5000 |
| `play_tone` | `number` | Riproduce un tono di `number` Hz, da 20 a 20000 |
| `copy_text` | `text` | Copia il testo negli appunti |
| `open_link` | `text` | Apre l'indirizzo con uno degli schemi `http`, `https`, `mailto`, `tel`, `sms`, `smsto`, `geo` o `market` |
| `open_settings` | `text` | Apre una pagina delle impostazioni di Android come `wifi`, `bluetooth`, `accessibility` o `battery` |
| `share_text` | `text` | Condivide il testo |
| `set_volume` | `name`, `number` | Imposta a `number` percento il volume di `name`, il cui valore predefinito è `media`. I valori sono `media`, `ring`, `notification`, `alarm`, `call`, `system` e `accessibility` |
| `set_ringer` | `text` | Imposta la modalità della suoneria su `normal`, `vibrate` o `silent` |
| `press_keys` | `text` | Preme i tasti tramite Shizuku. Separali con spazi o virgole, per esempio `"tab enter"` |
| `show_message` | `text` | Mostra il testo in una finestra di dialogo e attende che venga chiusa |
| `set_value` | `name`, `text` | Memorizza il testo come valore di `name` |
| `fetch` | `name`, `text` | Accede all'indirizzo e memorizza la pagina come valore di `name` |
| `translate` | `name`, `text` | Traduce il testo e memorizza la traduzione come valore di `name` |
| `ask_ai` | `name`, `text` | Invia il testo al servizio AI in uso e memorizza la risposta come valore di `name` |
| `device_control` | `name`, `text` | Cambia un'impostazione del dispositivo come `wifi`, `flashlight` o `brightness`. Per un interruttore usa `on`, `off` o `toggle`. Per un cursore usa un numero, una percentuale oppure `+1` o `-1`. Per una scelta usa un'opzione o `next` |
| `media` | `text` | Preme un tasto multimediale tra `playPause`, `play`, `pause`, `next`, `previous`, `stop`, `rewind` e `fastForward` |
| `set_timer` | `number`, `text` | Imposta un timer di `number` secondi con l'etichetta `text` |
| `set_alarm` | `number`, `text` | Imposta una sveglia a `number` minuti dopo la mezzanotte, con l'etichetta `text` |
| `call` | `text` | Chiama il numero |
| `send_message` | `name`, `text` | Apre un SMS con il testo `text` da inviare al numero `name` |
| `open_camera` | `text` | Apre la fotocamera. Usa `video` per un video |

Il nome di un valore è composto da 1 a 64 caratteri tra lettere, cifre, punti, trattini e trattini bassi. Nel testo dei passaggi `do`, `speak_text` e `type_text`, SandFly sostituisce `{name}` con il valore di `name`. A ogni esecuzione sono disponibili `{item}` (l'elemento con il focus), `{clipboard}`, `{time}`, `{date}`, `{battery}`, `{audio}` (le uscite audio collegate) e `{device.wifi}` e simili (lo stato di un'impostazione del dispositivo). Un'esecuzione avviata da `onConnect` o `onDisconnect` dispone anche di `{audio.device}`, `{audio.type}` e `{audio.connected}`. SandFly conserva fino a 200 valori da 10000 caratteri ciascuno.

## Profili dei gesti {#gesture-profiles}

```json
{
  "name": "Reading",
  "swipesBeforeLift": false,
  "gestures": {
    "pref_shortcut_up": "READ_FROM_TOP",
    "pref_shortcut_down": "READ_FROM_CURRENT",
    "pref_shortcut_right_and_down": "MACRO:Open mail"
  }
}
```

Un gesto omesso da `gestures` esegue il comando che eseguirebbe senza il profilo. Il campo facoltativo `swipesBeforeLift` corrisponde a **Riconosci gli scorrimenti prima del sollevamento** per questo profilo. Anche `swipeHoldOnLift`, `heldTouchExplores` e `twoFingerSwipes` sono facoltativi e corrispondono rispettivamente a **Esegui scorrimento e pressione dopo aver sollevato il dito**, **Esplora dopo i gesti eseguiti prima di sollevare il dito** e **Gestisci in SandFly gli scorrimenti con 2 dita** per questo profilo. SandFly ignora i gesti impostati su `"DEFAULT"` o `""`. Il nome **Predefinito** è riservato.

Nella schermata **Gesti**, **Esporta in file** salva lo schema dei gesti in uso come un unico profilo con il nome dello schema e tutti i suoi gesti. Nella stessa schermata, **Importa da file** applica i gesti del primo profilo del file allo schema in uso senza aggiungere un profilo. L'importazione mantiene i comandi dei gesti omessi e ignora `swipesBeforeLift` e gli altri profili.

## Mappe dei tasti {#keymaps}

```json
{
  "name": "My keymap",
  "sandFlyKey": "Insert",
  "sequences": false,
  "arrowsNavigate": false,
  "plainKeys": false,
  "shortcuts": {
    "NEXT": "SandFly+Right",
    "PREVIOUS": "SandFly+Left",
    "READ_FROM_TOP": "SandFly+A"
  }
}
```

Le mappe importate sono mappe personalizzate. Sceglile in **Impostazioni** > **Scorciatoie da tastiera** > **Scegli una mappa dei tasti**. I comandi omessi da `shortcuts` sono privi di scorciatoie nella mappa. Per cambiare poche scorciatoie, parti quindi da una mappa esportata. Ogni comando ha una sola scorciatoia e ogni combinazione può essere assegnata a un solo comando.

I valori di `sandFlyKey` sono `Meta`, `Alt`, `Ctrl+Alt`, `Ctrl+Meta`, `Insert`, `Numpad Insert`, `Sym`, `Right Alt`, `Ctrl`, `Right Shift` e `Fn`. Il valore predefinito è `Meta`. `sequences` stabilisce se le scorciatoie possono essere sequenze. `arrowsNavigate` stabilisce se le frecce e le altre scorciatoie senza il tasto SandFly funzionano fuori dalla modalità navigazione, come in NVDA. Il campo facoltativo `plainKeys`, con valore predefinito `false`, stabilisce se aggiungendo il tasto SandFly a una scorciatoia che normalmente ne è priva la si può eseguire ovunque, anche nei campi di testo, come nella mappa per telefoni con tastiera. Queste tre opzioni sono i valori predefiniti della mappa. L'esportazione salva i valori in uso.

Il campo facoltativo `behavior` contiene le impostazioni di **Comportamento della mappa dei tasti** specifiche della mappa. Per le impostazioni omesse si applicano i **Predefiniti per tutte le mappe dei tasti**. I campi disponibili sono i seguenti.

- `text_fields` corrisponde a **Inizia la modifica dei campi di testo** e accetta `on_reaching`, `on_tab_or_activation` o `on_activation`.
- `keys` corrisponde a **Tasti senza il tasto SandFly** e accetta `browse_mode`, `outside_editing`, `desktop` o `keyboard_phone`.
- `sequences` corrisponde a **Scorciatoie di due tasti in sequenza** e accetta `on` o `off`.
- `presses` corrisponde a **Doppie pressioni e tasti tenuti premuti** e accetta `on` o `off`.

```json
"behavior": { "text_fields": "on_activation", "keys": "desktop" }
```

## Gesti e scorciatoie da tastiera nelle app {#gestures-and-keyboard-shortcuts-in-apps}

```json
{
  "package": "org.telegram.messenger",
  "name": "Telegram",
  "gestures": { "pref_shortcut_up": "MACRO:Open mail" },
  "keys": { "Ctrl+Enter": "UNASSIGNED", "SandFly+M": "READ_FROM_TOP" }
}
```

Ogni elemento rappresenta un'app, identificata dal nome del pacchetto, e sostituisce le assegnazioni di quell'app. In `keys`, le combinazioni senza `SandFly` funzionano senza il tasto SandFly. Per quell'app sono facoltativi `swipeHoldOnLift`, `heldTouchExplores` e `twoFingerSwipes`, come nei profili dei gesti.

## Profili delle impostazioni {#settings-profiles}

```json
{
  "name": "Reading",
  "apps": ["com.amazon.kindle"],
  "web": false,
  "reading": true,
  "editing": false,
  "selection": false,
  "brailleCommands": false,
  "keyboards": ["com.example.keyboard/.KeyboardService"],
  "settings": {
    "pref_vibration": false,
    "pref_soundback": true
  }
}
```

I campi `apps`, `web`, `reading`, `editing`, `selection`, `brailleCommands` e `keyboards` stabiliscono quando usare automaticamente il profilo, rispettivamente nelle app indicate, nei contenuti web, durante la lettura continua, durante la modifica del testo, quando la modalità selezione è attiva, quando sono visualizzati i comandi braille e quando è visibile una delle tastiere indicate. Per le tastiere usa gli ID dei metodi di immissione mostrati nell'elenco delle tastiere del telefono.

`settings` contiene, per chiave, ciascuna impostazione definita dal profilo, con un valore del tipo attualmente indicato nel riferimento del formato dei file. Può essere `true` o `false`, un numero, testo tra virgolette o un elenco di testi. Per un'impostazione salvata come testo, per esempio una scelta in un elenco, passa un valore testuale come `"1.5"` anziché il numero `1.5`. `null` ripristina il valore predefinito dell'impostazione mentre il profilo è in uso. Le impostazioni della tastiera braille e del display braille hanno il nome del loro file prima della chiave, come mostrato nel riferimento, per esempio `"braille_keyboard/key"`.

I profili escludono le chiavi API, SandFly Pro e lo stato del telefono, per esempio quali tutorial sono stati mostrati.

## Dizionari {#dictionaries}

`speechDictionary`, `symbolDictionary` e `brailleDictionary` sono elenchi di voci.

```json
{ "find": "btw", "replace": "by the way", "regex": false, "wholeWord": true, "app": "", "appName": "" }
```

`find` contiene da 1 a 1000 caratteri. `replace` è obbligatorio e contiene fino a 10000 caratteri. Può essere vuoto, nel qual caso il testo viene rimosso. `regex` e `wholeWord` sono facoltativi e hanno come valori predefiniti rispettivamente `false` e `true`. Il dizionario dei simboli esclude entrambi i campi. `app` contiene il nome del pacchetto per una voce da usare in una sola app. Lascialo vuoto per tutte le app. Nel dizionario vocale, `engine` contiene il nome del pacchetto del motore di sintesi vocale con cui usare la voce. Puoi ometterlo o lasciarlo vuoto per tutti i motori. SandFly rifiuta le espressioni regolari che ripetono un gruppo contenente ripetizioni o alternative, come `(a+)+`. Dopo un'importazione il dizionario dei simboli contiene al massimo 500 voci e i dizionari vocale e braille al massimo 5000 ciascuno.

## Caratteri braille personalizzati {#custom-braille-characters}

`brailleCharacters` è un elenco di testi che puoi digitare con celle braille a tua scelta, ciascuno in una tabella braille.

```json
{ "text": ")", "cells": "56-2356", "table": "POLISH" }
```

`text` contiene da 1 a 50 caratteri. `cells` contiene i numeri dei punti di ciascuna cella, da 1 a 8. Separa le celle con trattini, spazi o barre oblique, fino a un massimo di 20 celle. `table` è il nome in codice della tabella braille, per esempio `"POLISH"`, `"POLISH_COMP8"`, `"UEB"` o `"GERMAN"`. Un file esportato da **Caratteri braille personalizzati** mostra i nomi in codice delle tabelle in uso. SandFly conserva al massimo 500 caratteri braille personalizzati.

## Comandi vocali personalizzati {#custom-voice-commands}

```json
{ "phrase": "open mail", "command": "MACRO:Open mail" }
```

`phrase` contiene al massimo 200 caratteri. SandFly conserva al massimo 500 comandi vocali personalizzati.
