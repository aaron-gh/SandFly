# Ricevere i tasti che SandFly lascia all'app {#taking-keys-from-sandfly}

Un'app può chiedere a SandFly di lasciarle tutti i tasti o solo alcuni, mentre è in primo piano o anche quando in primo piano c'è un'altra app. SandFly lascia ad Android i tasti richiesti, senza elaborarli. Di conseguenza non viene eseguito alcun comando di SandFly e la voce continua. Un'app può dichiarare questa modalità nel manifest, in base all'activity e a uno stato che imposta, e modificarla durante l'esecuzione.

## Dove arrivano i tasti {#where-the-keys-go}

Android consegna ogni tasto a tutti i servizi di accessibilità che filtrano gli eventi dei tasti. Se nessuno lo gestisce, lo consegna alla finestra con il focus di input. Quando un'app prende un tasto, SandFly smette di gestirlo. Di conseguenza:

*   Quando la tua app è in primo piano, la sua finestra con il focus riceve il tasto, salvo che lo gestisca un altro servizio di accessibilità.
*   Quando la tua app è in secondo piano, il tasto va all'app in primo piano, salvo che lo gestisca un servizio di accessibilità. Per ricevere tasti in secondo piano, la tua app deve avere un proprio servizio di accessibilità che richieda il filtraggio degli eventi dei tasti (`flagRequestFilterKeyEvents` e `canRequestFilterKeyEvents`) e che li gestisca in `onKeyEvent`.

## Cosa può decidere l'utente {#what-the-user-controls}

*   Ogni app che dichiara di voler ricevere l'input da tastiera o dichiara l'autorizzazione indicata più avanti può ricevere i tasti finché l'utente non la deseleziona in **Scorciatoie da tastiera** > **Input da tastiera alle app**. Da quel momento, le dichiarazioni e le richieste della tua app non hanno alcun effetto.
*   I tasti di **Attiva o disattiva l'input da tastiera di SandFly** restano a SandFly. Se li premi mentre la tua app riceve tutti i tasti, la tua app smette di riceverli finché non fa una richiesta, imposta di nuovo il proprio stato o torna in primo piano. Premendo ancora la combinazione, i tasti tornano all'app.
*   Quando il dispositivo è bloccato, solo l'app in primo piano può ricevere i tasti in questo modo.
*   Quando la tua app inizia a ricevere tutti i tasti, SandFly dice «Input da tastiera a» seguito dal nome dell'app. Quando smette, dice «Input da tastiera di SandFly attivato». Quando la tua app riceve solo alcuni tasti, SandFly non fa annunci.
*   I tasti del volume e il tasto di accensione restano a SandFly a meno che la tua app li indichi esplicitamente. Puoi sempre tenere premuti entrambi i tasti del volume per sbloccare il tocco.

## Quali tasti vengono lasciati all'app {#which-keys-apply}

Per ciascuna app, SandFly applica il primo caso valido:

1.  L'ultima richiesta fatta dalla tua app durante l'esecuzione, finché non chiama `reset`.
2.  Le regole dichiarate nel manifest che corrispondono all'activity e allo stato correnti.
3.  Nessun tasto.

I tasti richiesti dalle diverse app si sommano. Basta che una sola app richieda un tasto perché SandFly lo lasci ad Android.

## Dichiarare i tasti nel manifest {#declaring-keys-in-the-manifest}

Aggiungi, nell'elemento `<application>`, un elemento `<meta-data>` che indica una risorsa XML:

```xml
<meta-data
    android:name="io.github.aaron_gh.sandfly.keyboard_input"
    android:resource="@xml/keyboard_input" />
```

In `res/xml/keyboard_input.xml`, ogni elemento `<keys>` all'interno di `<keyboard-input>` definisce una regola:

```xml
<keyboard-input>
    <!-- Every key while RemoteActivity is in front. -->
    <keys activity=".RemoteActivity" />

    <!-- Every key, also while another app is in front, while the state is "connected". -->
    <keys state="connected" background="true" />

    <!-- The arrow keys and Space while GameActivity is in front. -->
    <keys activity=".GameActivity" codes="DPAD_UP DPAD_DOWN DPAD_LEFT DPAD_RIGHT SPACE" />

    <!-- F5 and the volume keys, whatever is in front. -->
    <keys codes="F5 VOLUME_UP VOLUME_DOWN" background="true" />
</keyboard-input>
```

| Attributo | Significato |
| --- | --- |
| `codes` | I tasti, separati da spazi o virgole. Usa i nomi di `KeyEvent` con o senza `KEYCODE_`, per esempio `F1` o `KEYCODE_F1`, oppure i codici numerici. Se ometti `codes`, la regola vale per tutti i tasti eccetto quelli del volume e il tasto di accensione. Se un nome o un numero non corrisponde a un codice tasto, SandFly ignora l'intera regola. |
| `activity` | L'activity in primo piano, scritta come nel manifest, per esempio `.RemoteActivity`, `RemoteActivity` o `com.example.remote.RemoteActivity`. `*` corrisponde a qualsiasi activity. |
| `state` | L'ultimo stato impostato dalla tua app con `setState`. Una regola che specifica uno stato vale soltanto da quando la tua app imposta quello stato. |
| `background` | Con `true`, la regola vale anche quando la tua app è in secondo piano. Una regola con `activity` vale solo quando la tua app è in primo piano. SandFly ignora tutta la regola se il valore è diverso da `true` o `false`. |

Una regola senza `activity` o `state` vale per qualsiasi activity o stato, rispettivamente. Le regole applicabili si sommano. SandFly legge fino a 64 regole, con un massimo di 256 tasti per regola, e ignora gli elementi che non riconosce.

Un elemento `<keyboard-input />` vuoto lascia tutti i tasti a SandFly finché la tua app non ne richiede qualcuno.

SandFly rileva quale activity è in primo piano quando l'activity si apre. Se SandFly si avvia mentre una delle tue activity è già aperta, le regole che indicano un'activity si applicano a partire dalla prossima activity che si apre. SandFly rilegge la dichiarazione quando aggiorni la tua app.

## Richiedere i tasti durante l'esecuzione {#asking-while-your-app-runs}

Dichiara l'autorizzazione nel manifest:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.KEYBOARD_INPUT" />
```

SandFly verifica la dichiarazione dell'autorizzazione nel manifest indipendentemente dal fatto che Android l'abbia concessa. Android la concede solo se SandFly era già installato al momento dell'installazione o dell'ultimo aggiornamento della tua app.

Da Android 11 in poi, rendi inoltre SandFly visibile alla tua app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

Copia `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/keyboardinput/IKeyboardInput.aidl` nella tua app, mantenendo il pacchetto `io.github.aaron_gh.sandfly.keyboardinput`, e associati al servizio:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.KEYBOARD_INPUT").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Ogni chiamata passa un binder client, cioè un oggetto `Binder` qualsiasi che la tua app crea una sola volta e conserva per tutta la durata del proprio processo. Quando il processo termina, SandFly elimina la richiesta e lo stato della tua app.

```kotlin
val client = Binder()
val keyboardInput = IKeyboardInput.Stub.asInterface(service)

// Every key, also while another app is in front.
keyboardInput.requestAllKeys(client, true)

// F1 to F4 while your app is in front.
keyboardInput.requestKeys(
  client,
  intArrayOf(KeyEvent.KEYCODE_F1, KeyEvent.KEYCODE_F2, KeyEvent.KEYCODE_F3, KeyEvent.KEYCODE_F4),
  false,
)

// No keys, whatever the manifest declares, until the next request.
keyboardInput.stop(client)

// Back to what the manifest declares.
keyboardInput.reset(client)

// The state that the manifest's rules match.
keyboardInput.setState(client, "connected")
keyboardInput.setState(client, null)
```

| Metodo | Funzione |
| --- | --- |
| `requestAllKeys(client, background)` | Richiede tutti i tasti eccetto quelli del volume e il tasto di accensione. Con `background` impostato a true, vale anche quando la tua app è in secondo piano. |
| `requestKeys(client, keyCodes, background)` | Richiede i tasti con i codici in `keyCodes`, fino a 256, compresi quelli del volume e il tasto di accensione se sono elencati. I numeri che non corrispondono a codici tasto vengono ignorati. Con `background` impostato a true, vale anche quando la tua app è in secondo piano. |
| `stop(client)` | La tua app smette di ricevere i tasti, anche se il manifest li dichiara, finché non fa un'altra richiesta o chiama `reset`. |
| `reset(client)` | Elimina la richiesta, così torna a valere la dichiarazione nel manifest. |
| `setState(client, state)` | Imposta lo stato a cui devono corrispondere le regole del manifest. `null` o una stringa vuota lo cancella. Gli stati con più di 256 caratteri vengono ignorati. |

Ogni richiesta sostituisce la precedente. Le chiamate sono unidirezionali e restituiscono immediatamente il controllo. Una richiesta senza `background` vale solo mentre la tua app è in primo piano. Se la fai dal secondo piano, entra in vigore quando la tua app passa in primo piano.

Gli eventi di un tasto seguono quello della pressione iniziale. Se la tua app inizia o smette di richiedere un tasto mentre è premuto, le ripetizioni e il rilascio continuano ad arrivare dove è arrivata la pressione iniziale.

Se SandFly si riavvia, la connessione segnala `onServiceDisconnected` e poi `onServiceConnected` quando SandFly torna disponibile. Invia di nuovo la richiesta e lo stato in `onServiceConnected`.

SandFly 0.8.0 e precedenti non offrono il servizio di input da tastiera. `bindService` restituisce false.
