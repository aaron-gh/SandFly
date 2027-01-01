# Scegli dove la tua app riceve il tocco diretto {#choosing-where-your-app-gets-direct-touch}

Con il tocco diretto, i tocchi raggiungono direttamente la tua app, senza passare per l'esplorazione al tocco di SandFly. Un'app può ricevere il tocco diretto su tutto lo schermo o soltanto in alcune aree, per esempio su una plancia di gioco, mentre sul resto dello schermo rimane attiva l'esplorazione al tocco. Può dichiararlo nel manifest per attività e per uno stato che imposta, e modificarlo durante l'esecuzione.

## Impostazioni a disposizione dell'utente {#what-the-user-controls}

*   Il tocco diretto viene attivato per la tua app la prima volta che SandFly la rileva se l'app dichiara dove vuole il tocco diretto o dichiara l'autorizzazione descritta di seguito. L'utente può disattivarlo per la tua app in qualsiasi momento in **Tocco** > **Tocco diretto**. In quel caso, le dichiarazioni e le richieste della tua app non hanno effetto.
*   SandFly riprende il controllo del tocco quando compare una finestra di dialogo, un'altra app si apre sopra la tua, si aprono l'area notifiche o le impostazioni rapide, un campo di testo riceve il focus di input o lo schermo si spegne. Quando queste condizioni cessano, il tocco diretto torna alle aree della tua app.
*   Le finestre di sistema, come la barra di stato, rimangono sotto il controllo di SandFly. Lo stesso vale per la tastiera, a meno che l'utente non attivi la digitazione diretta per la tua app. La barra di navigazione riceve i tocchi direttamente solo quando l'utente attiva **Tocca per attivare i pulsanti della barra di navigazione**.
*   SandFly dice «Tocco diretto attivato» quando le aree della tua app iniziano a ricevere i tocchi e «Tocco diretto disattivato» quando smettono, a meno che l'utente non abbia disattivato **Annuncia quando cambia il tocco diretto**.

## Aree a cui si applica il tocco diretto {#which-areas-apply}

Mentre la tua app è in primo piano, SandFly usa il primo caso applicabile:

1.  L'ultima richiesta fatta dalla tua app durante l'esecuzione, finché non chiama `reset`.
2.  Le regole nella dichiarazione del manifest che corrispondono all'attività e allo stato correnti.
3.  Nessun tocco diretto, per un'app che contiene una dichiarazione per il tocco diretto o dichiara l'autorizzazione.
4.  L'intero schermo, per un'app priva di entrambe le dichiarazioni, per esempio un gioco che l'utente ha abilitato nell'elenco **App** o un gioco che dichiara `dev.nvgt.capability.DIRECT_TOUCH`.

## Dichiara le aree nel manifest {#declaring-areas-in-the-manifest}

Aggiungi un elemento `<meta-data>` dentro l'elemento `<application>`, indicando una risorsa XML:

```xml
<meta-data
    android:name="io.github.aaron_gh.sandfly.direct_touch"
    android:resource="@xml/direct_touch" />
```

In `res/xml/direct_touch.xml`, ogni elemento dentro `<direct-touch>` è una regola:

```xml
<direct-touch>
    <!-- The whole screen in GameActivity. -->
    <screen activity=".GameActivity" />

    <!-- The board view in MainActivity while the state is "playing". -->
    <area activity=".MainActivity" state="playing" view="@id/board" />

    <!-- The bottom half of the window in MainActivity while the state is "playing". -->
    <area activity=".MainActivity" state="playing" top="50%" />

    <!-- A strip 200 dp tall along the bottom of the window while the state is "racing". -->
    <area state="racing" bottom="100%" height="200dp" />

    <!-- The whole screen in any activity while the state is "racing". -->
    <screen state="racing" />
</direct-touch>
```

| Elemento | Area risultante |
| --- | --- |
| `<screen>` | L'intero schermo. |
| `<area>` con `view` | La vista con quell'ID di risorsa, ovunque si trovi sullo schermo mentre è visibile. Scrivi `@id/board`, `board` o `com.example.game:id/board`. |
| `<area>` con bordi | Parte della finestra della tua app, descritta in [Aree della finestra](#areas-of-the-window). |

Ogni regola può avere queste condizioni. Una regola priva di una condizione si applica a tutte le attività o a tutti gli stati.

| Attributo | Corrispondenza |
| --- | --- |
| `activity` | L'attività in primo piano, scritta come nel manifest: `.GameActivity`, `GameActivity` o `com.example.game.GameActivity`. `*` corrisponde a qualsiasi attività. |
| `state` | L'ultimo stato impostato dalla tua app con `setState`. Una regola con uno stato si applica solo dopo che la tua app ha impostato quello stato. |

### Aree della finestra {#areas-of-the-window}

Un elemento `<area>` senza `view` accetta questi attributi, tutti facoltativi:

| Attributo | Significato |
| --- | --- |
| `left`, `right` | Distanza dal bordo sinistro della finestra. |
| `top`, `bottom` | Distanza dal bordo superiore della finestra. |
| `width`, `height` | Dimensione di un'area che su quell'asse ha un solo bordo indicato o nessuno. |

Ogni valore è una frazione della larghezza o dell'altezza della finestra, per esempio `30%` o `0.3`, una dimensione in dp, per esempio `48dp` o `48dip`, o una dimensione in pixel, per esempio `120px`. Le frazioni superiori a 100% vengono trattate come 100%. SandFly salta le regole che contengono valori negativi o valori fuori da questi formati.

Misura ogni bordo a partire dall'angolo superiore sinistro della finestra. Se ometti un bordo, vale quello della finestra:

| Dichiarazione | Area |
| --- | --- |
| `top="30%"` | Dal 30% dell'altezza, misurato dall'alto, fino in fondo. |
| `bottom="30%"` | Il 30% superiore. |
| `left="30%" right="70%"` | Il 40% centrale della larghezza, per tutta l'altezza. |
| `bottom="100%" height="200dp"` | Una striscia alta 200 dp lungo il fondo. |
| `left="100%" width="80dp"` | Nessuna area, perché inizia sul bordo destro. Usa `right="100%" width="80dp"` per una striscia lungo il lato destro. |
| `width="150px" height="150px"` | Un quadrato di 150 pixel nell'angolo superiore sinistro. |

Se indichi entrambi i bordi di un asse, SandFly ignora `width` o `height`. Le misure si riferiscono alla finestra della tua app, che può iniziare sotto la barra di stato. SandFly ritaglia le aree sui bordi della finestra. I dp si adattano alla densità del display, mentre i pixel sono fissi e sono adatti solo se conosci le dimensioni dello schermo.

Se corrispondono sia regole per l'intero schermo sia regole per singole aree, si applica il tocco diretto all'intero schermo. Altrimenti, le aree corrispondenti si sommano. SandFly legge fino a 64 regole e salta gli elementi sconosciuti.

Un elemento `<direct-touch />` vuoto lascia il tocco diretto disattivato finché la tua app non lo richiede.

SandFly rileva quale attività è in primo piano quando l'attività si apre. Se SandFly si avvia mentre una delle tue attività è già aperta, le regole che indicano un'attività si applicano dalla prossima attività che si apre. SandFly rilegge la dichiarazione quando la tua app viene aggiornata.

## Richiedi il tocco diretto mentre la tua app è in esecuzione {#asking-while-your-app-runs}

Dichiara l'autorizzazione nel manifest:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.DIRECT_TOUCH" />
```

SandFly controlla che l'autorizzazione sia dichiarata nel manifest. Android la concede solo se SandFly è stato installato prima che la tua app fosse installata o aggiornata l'ultima volta.

Da Android 11 in poi, rendi anche SandFly visibile alla tua app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

Copia `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/directtouch/IDirectTouch.aidl` nella tua app, mantenendo il pacchetto `io.github.aaron_gh.sandfly.directtouch`, e collegati al servizio:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.DIRECT_TOUCH").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

A ogni chiamata, passa un binder client, cioè un oggetto `Binder` che la tua app crea una volta e conserva per tutta la durata del suo processo. Quando il processo termina, SandFly scarta la richiesta e lo stato della tua app.

```kotlin
val client = Binder()
val directTouch = IDirectTouch.Stub.asInterface(service)

// The whole screen.
directTouch.requestScreen(client)

// The top half of the screen, and the joystick view wherever it is.
val board = Rect(0, 0, screenWidth, screenHeight / 2)
directTouch.requestAreas(client, arrayOf(board), arrayOf("joystick"))

// No direct touch, whatever the manifest declares, until the next request.
directTouch.stop(client)

// Back to what the manifest declares.
directTouch.reset(client)

// The state that the manifest's rules match.
directTouch.setState(client, "playing")
directTouch.setState(client, null)
```

| Metodo | Funzione |
| --- | --- |
| `requestScreen(client)` | Tocco diretto su tutto lo schermo. |
| `requestAreas(client, areas, viewIds)` | Tocco diretto in `areas`, rettangoli in pixel dello schermo, e sulle viste con gli ID di risorsa in `viewIds`. Un nome senza prefisso, come `joystick`, indica una vista nel tuo pacchetto. Ciascun array accetta da 0 a 32 elementi. |
| `stop(client)` | Disattiva il tocco diretto per la tua app, anche quando l'utente l'ha attivato o il manifest lo dichiara, finché la tua app non fa un'altra richiesta o chiama `reset`. |
| `reset(client)` | Rimuove la richiesta, così torna a valere la dichiarazione del manifest. |
| `setState(client, state)` | Imposta lo stato a cui devono corrispondere le regole della dichiarazione. `null` o una stringa vuota lo cancella. |

SandFly ignora gli ID delle viste e gli stati di oltre 256 caratteri, oltre ai valori degli attributi della dichiarazione del manifest che superano quella lunghezza.

Ogni richiesta sostituisce la precedente. Le chiamate sono unidirezionali e ritornano subito. Si applicano soltanto mentre la tua app è in primo piano. Una richiesta fatta in secondo piano si applica quando la tua app torna in primo piano. Le aree si limitano alla finestra della tua app. Quando cambia il layout, i rettangoli restano alle coordinate di schermo iniziali. Inviali di nuovo o usa gli ID delle viste, che SandFly cerca di nuovo quando cambiano i contenuti.

Se SandFly si riavvia, la connessione segnala `onServiceDisconnected` e, quando SandFly torna in esecuzione, `onServiceConnected`. Invia nuovamente la richiesta e lo stato in `onServiceConnected`.

## Tastiere in una sovrapposizione di accessibilità {#keyboards-in-an-accessibility-overlay}

Una tastiera dotata di un servizio di accessibilità proprio che disegna i tasti in una sovrapposizione di accessibilità imposta per quella sovrapposizione la regione in cui i tocchi passano direttamente alla tastiera senza attivare l'esplorazione al tocco. Android mantiene una sola regione per tutti i servizi di accessibilità, quindi una regione impostata da SandFly sostituirebbe quella della tastiera. Mentre una tastiera di questo tipo è quella predefinita, il suo servizio di accessibilità è attivo e la sua sovrapposizione è sullo schermo, SandFly aggiunge i limiti della sovrapposizione a ogni regione di passaggio che imposta, per esempio per il tocco diretto o per la barra di navigazione. Una funzione di SandFly che occupa per un momento tutta la regione di passaggio, per esempio il menu circolare, continua ad averla in esclusiva. Il blocco del tocco continua a cancellare la regione.

Per verificare se la versione di SandFly installata si comporta così, leggi i metadati `io.github.aaron_gh.sandfly.keeps_keyboard_region` del servizio di tocco diretto. Basta l'elemento `<queries>` indicato sopra:

```kotlin
val keepsKeyboardRegion =
  context.packageManager
    .queryIntentServices(
      Intent("io.github.aaron_gh.sandfly.action.DIRECT_TOUCH").setPackage("io.github.aaron_gh.sandfly"),
      PackageManager.GET_META_DATA,
    )
    .firstOrNull()
    ?.serviceInfo
    ?.metaData
    ?.getBoolean("io.github.aaron_gh.sandfly.keeps_keyboard_region") == true
```

SandFly 0.7.0 e precedenti sono privi di questi metadati e possono sostituire la regione della tastiera.

## Nomi deprecati {#deprecated-names}

Questi nomi sono deprecati:

| Deprecato | Usa |
| --- | --- |
| `fyi.quin.backtalk.direct_touch` | `io.github.aaron_gh.sandfly.direct_touch` |
| `fyi.quin.backtalk.action.DIRECT_TOUCH` | `io.github.aaron_gh.sandfly.action.DIRECT_TOUCH` |
| `fyi.quin.backtalk.directtouch.IDirectTouch` | `io.github.aaron_gh.sandfly.directtouch.IDirectTouch` |

L'azione deprecata si collega all'interfaccia deprecata, quindi aggiornale insieme. Se il manifest contiene entrambe le chiavi dei metadati, SandFly legge quella nuova.

SandFly 0.8.0 e successivi accettano ancora questi nomi dalle app sviluppate per usarli e registrano un avviso con il tag `SandFlyApi` la prima volta che ciascuna app usa uno di questi nomi mentre SandFly è in esecuzione. Per vedere gli avvisi:

```sh
adb logcat -s SandFlyApi
```

Se la tua app è una build con debug abilitato, SandFly pubblica anche una notifica che elenca i nomi deprecati che ha usato.

I nomi deprecati verranno rimossi in una versione successiva. SandFly 0.7.0 e precedenti accettano solo i nomi deprecati. Per funzionare anche con queste versioni, prova a collegarti prima con la nuova azione e poi con quella deprecata se `bindService` restituisce false.
