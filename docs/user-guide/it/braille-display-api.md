# Fornire un display braille da un'altra app {#providing-a-braille-display-from-another-app}

Un'app può mettere a disposizione di SandFly un display braille a cui SandFly non può accedere direttamente, come i tasti e le celle integrati in un notetaker braille oppure un display gestito dal software del produttore. SandFly lo usa come un display collegato via Bluetooth o USB. I tasti servono a navigare e digitare, e le celle mostrano il contenuto trasmesso da SandFly.

## Cosa può decidere l'utente {#what-the-user-controls}

Un display può leggere tutto ciò che SandFly mostra, compreso qualsiasi contenuto sullo schermo. I suoi tasti possono fare tutto ciò che fanno quelli di un display braille e possono quindi controllare il dispositivo. SandFly usa solo i display forniti dalle app che l'utente autorizza in SandFly, dopo aver visualizzato un avviso che spiega queste possibilità:

- Quando SandFly trova un'app che può fornire un display e per la quale l'utente non ha ancora risposto, invia una notifica che apre l'avviso.
- Anche l'app può aprire l'avviso direttamente (vedi sotto).
- **Display di altre app**, nelle impostazioni del display braille di SandFly, elenca tutte le app che possono fornire un display. Da qui l'utente può autorizzare ciascuna app o revocarne l'autorizzazione. L'avviso compare anche quando autorizza un'app da questa schermata.

Se il certificato di firma della tua app cambia, l'utente deve autorizzarla di nuovo.

Mentre è in uso un display fornito da un'app, SandFly mostra una notifica che indica il nome dell'app. SandFly non impone limiti al contenuto inviato da un display autorizzato o alla frequenza di invio.

## Il manifest della tua app {#your-apps-manifest}

Dichiara l'autorizzazione, che consente alla tua app soltanto di chiedere di fornire un display, e fornisci un servizio a cui solo SandFly può associarsi:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.BRAILLE_DISPLAY" />

<application>
    <service
        android:name=".DisplayService"
        android:exported="true"
        android:permission="io.github.aaron_gh.sandfly.permission.BIND_BRAILLE_DISPLAY">
        <intent-filter>
            <action android:name="io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY" />
        </intent-filter>
    </service>
</application>
```

SandFly usa solo i servizi che richiedono `BIND_BRAILLE_DISPLAY` delle app il cui manifest dichiara `BRAILLE_DISPLAY`. Verifica la dichiarazione nel manifest indipendentemente dal fatto che Android abbia concesso l'autorizzazione. Android la concede solo se SandFly era già installato al momento dell'installazione o dell'ultimo aggiornamento della tua app.

Da Android 11 in poi, rendi inoltre SandFly visibile alla tua app affinché possa raggiungerlo:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

SandFly si associa al tuo servizio quando l'utente autorizza l'app e resta associato durante l'esecuzione, così la tua app continua a funzionare insieme a SandFly. Se il servizio si arresta, SandFly si associa di nuovo. SandFly cerca i display all'avvio, quando un'app viene installata o aggiornata e quando l'utente autorizza un'app o ne revoca l'autorizzazione.

Per chiedere subito l'autorizzazione all'utente, puoi aprire l'avviso direttamente senza attendere la notifica di SandFly:

```kotlin
context.startActivity(
  Intent("io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("io.github.aaron_gh.sandfly.extra.PACKAGE", context.packageName)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
```

Se la tua app è già autorizzata, questo codice non ha effetto. Per chiedere a SandFly di cercare nuovamente i display, per esempio quando diventa disponibile l'hardware della tua app, invia:

```kotlin
context.sendBroadcast(
  Intent("io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED").setPackage("io.github.aaron_gh.sandfly"))
```

## L'interfaccia {#the-interface}

Copia `braille/brailledisplay/src/phone/aidl/io/github/aaron_gh/sandfly/braille/IBrailleDisplay.aidl` e `IBrailleDisplayHost.aidl` nella tua app, mantenendo il pacchetto `io.github.aaron_gh.sandfly.braille`. Il tuo servizio restituisce un `IBrailleDisplay` e SandFly gli fornisce un `IBrailleDisplayHost` da chiamare:

```kotlin
class DisplayService : Service() {
  private var host: IBrailleDisplayHost? = null

  private val display =
    object : IBrailleDisplay.Stub() {
      override fun onHostConnected(host: IBrailleDisplayHost) {
        this@DisplayService.host = host
        // When your hardware is ready: its name and number of text cells.
        host.start("Example display", 40)
      }

      override fun showCells(cells: ByteArray) {
        // Show cells on the hardware.
      }
    }

  override fun onBind(intent: Intent): IBinder = display
}
```

| Metodo di `IBrailleDisplayHost` | Funzione |
| --- | --- |
| `start(name, cellCount)` | Il display è pronto con il nome e il numero di celle di testo indicati, fino a 1000. Usa 0 per un display dotato di soli tasti. Richiama il metodo se cambia uno dei due valori. |
| `stop()` | Il display non è più utilizzabile, per esempio perché l'hardware si è scollegato. Chiama `start` quando torna disponibile. |
| `brailleKeys(dots, space)` | Indica i tasti braille premuti insieme. I bit da 0 a 7 corrispondono rispettivamente ai punti da 1 a 8. Il secondo parametro indica se è stata premuta anche la barra spaziatrice. I tasti eseguono lo stesso comando che eseguirebbero su qualsiasi altro display braille. Se non corrispondono a un comando, immettono testo. Invia `brailleKeys(0, true)` per la sola barra spaziatrice. |
| `command(name, argument)` | Esegue un comando del display braille associato a uno degli altri tasti. `name` è il nome di un comando di SandFly in `BrailleInputEvent` senza il prefisso `CMD_`, per esempio `NAV_ITEM_NEXT`, `NAV_PAN_DOWN`, `ACTIVATE_CURRENT` o `GLOBAL_BACK`. Per `ROUTE`, `argument` è l'indice della cella a partire da 0. Negli altri casi vale 0. |

`showCells(cells)` fornisce al display il contenuto da mostrare, con un byte per cella e la stessa disposizione dei bit di `brailleKeys`.

Tutte queste chiamate sono unidirezionali e restituiscono immediatamente il controllo.

## Un display alla volta {#one-display-at-a-time}

SandFly usa un display alla volta, dando priorità ai display collegati via Bluetooth o USB. Quando se ne collega uno, i display delle app restano in attesa. Quello eventualmente in uso cede il posto e torna attivo quando il display prioritario si scollega. Se più app autorizzate avviano un display, SandFly usa il primo e gli altri attendono che si fermi.

## Nomi deprecati {#deprecated-names}

I seguenti nomi, provenienti da Backtalk, sono deprecati:

| Nome deprecato | Nome da usare |
| --- | --- |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.braille.IBrailleDisplay` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplay` |
| `fyi.quin.backtalk.braille.IBrailleDisplayHost` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplayHost` |
| `fyi.quin.backtalk.action.ASK_BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.extra.PACKAGE` | `io.github.aaron_gh.sandfly.extra.PACKAGE` |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAYS_CHANGED` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED` |

SandFly si associa a un servizio che dichiara l'azione deprecata tramite le interfacce deprecate. Cambia quindi l'azione e le due interfacce insieme. Se un servizio dichiara entrambe le azioni, SandFly si associa tramite le nuove interfacce. Per `BRAILLE_DISPLAYS_CHANGED`, l'avviso riporta il nome della tua app solo da Android 14 in poi, quando il broadcast condivide la propria identità.

Da SandFly 0.8.0 in poi, le app compilate per usare questi nomi possono ancora farlo. SandFly registra un avviso con il tag `SandFlyApi` la prima volta che ciascuna app usa uno di questi nomi durante l'esecuzione di SandFly. Per vedere gli avvisi:

```sh
adb logcat -s SandFlyApi
```

Se la tua app è una build con debug abilitato, SandFly mostra anche una notifica che elenca i nomi deprecati usati dall'app.

I nomi deprecati saranno rimossi in una versione successiva. SandFly 0.7.0 e precedenti accettano solo i nomi deprecati. Per supportare anche queste versioni, dichiara entrambe le azioni e in `onBind` restituisci l'interfaccia corrispondente all'azione dell'intent.
