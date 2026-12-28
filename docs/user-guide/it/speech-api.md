# Usa la voce di SandFly da un'altra app {#speaking-through-sandfly-from-another-app}

Un'app può chiedere a SandFly di pronunciare un testo con la voce di SandFly dell'utente, usando il suo motore vocale, la sua velocità, il suo tono e il suo volume. Questa funzione è utile per giochi, app di automazione come Tasker e strumenti di accesso remoto che vogliono parlare a un utente cieco senza usare un motore vocale proprio.

## Impostazioni a disposizione dell'utente {#what-the-user-controls}

SandFly legge il testo inviato dalla tua app solo dopo che l'utente l'ha consentito:

1.  L'utente attiva **Voce** > **Lascia parlare le altre app** in SandFly. L'opzione è disattivata per impostazione predefinita.
2.  La prima volta che la tua app chiede di parlare, SandFly mostra una notifica che chiede all'utente se vuole consentirlo. Finché l'utente non sceglie **Consenti**, SandFly omette il testo inviato dalla tua app e scarta le richieste.
3.  Dopo che la tua app ha chiamato il servizio o inviato un broadcast, compare in **Voce** > **Lascia parlare le altre app**, con o senza la notifica. L'utente può consentirla o bloccarla da lì in qualsiasi momento.

Anche per un'app consentita valgono queste regole:

*   Se l'utente attiva **Riproduci un suono prima che le altre app parlino**, SandFly riproduce un breve suono prima di ogni testo della tua app, così l'utente può distinguerlo dalla voce di SandFly.
*   La voce resta silenziosa mentre SandFly è disattivato o in pausa.
*   Mentre il dispositivo è bloccato, SandFly legge il testo solo se la tua app dichiara di parlare a dispositivo bloccato e l'utente lo consente. Consulta [Parla mentre il dispositivo è bloccato](#speaking-while-the-device-is-locked).
*   Ogni app può parlare alcune volte di seguito, poi circa una volta al secondo. Le richieste oltre quel limite vengono scartate.
*   Il testo viene letto come testo semplice, senza formattazione.
*   L'interruzione e l'arresto si applicano solo alla voce delle altre app. La voce di SandFly prosegue.

SandFly non comunica alla tua app se l'utente l'ha consentita o se il testo è stato letto.

## Autorizzazione {#permission}

Dichiara l'autorizzazione di SandFly nel manifest:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.SPEAK" />
```

SandFly accetta broadcast solo dalle app il cui manifest dichiara l'autorizzazione. Controlla che l'autorizzazione sia dichiarata nel manifest. Android la concede solo se SandFly è stato installato prima che la tua app fosse installata o aggiornata l'ultima volta.

Da Android 11 in poi, rendi anche SandFly visibile alla tua app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

## Parla mentre il dispositivo è bloccato {#speaking-while-the-device-is-locked}

Un'app che deve parlare a dispositivo bloccato, per esempio per leggere ad alta voce nuovi messaggi a schermo spento, dichiara una seconda autorizzazione:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.SPEAK_WHEN_LOCKED" />
```

La sola dichiarazione non concede l'accesso. È una scelta separata da **Consenti**:

1.  Il consenso a far parlare la tua app non vale mentre il dispositivo è bloccato.
2.  La prima volta che la tua app chiede di parlare mentre il dispositivo è bloccato, SandFly mostra una seconda notifica per chiedere il consenso. Prima di scegliere **Consenti** è necessario sbloccare il dispositivo, così chi ha in mano un telefono bloccato non può scegliere questa voce. Finché l'utente non dà il consenso, SandFly omette il testo inviato dalla tua app mentre il dispositivo è bloccato.
3.  L'utente può attivare o disattivare questa funzione in qualsiasi momento dall'interruttore dell'app **con il dispositivo bloccato** in **Voce** > **Lascia parlare le altre app**. L'interruttore è presente solo per le app che dichiarano l'autorizzazione.

Le app che non dichiarano l'autorizzazione restano silenziose quando il dispositivo è bloccato. Il limite di frequenza e il suono si applicano come negli altri casi. Se sul dispositivo è installata una versione di SandFly precedente a questa funzione, l'autorizzazione è assente e il testo delle altre app viene omesso mentre il dispositivo è bloccato.

## Collegati al servizio {#binding-to-the-service}

Il servizio funziona su ogni versione di Android ed è il metodo più affidabile. Copia `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/speech/ISpeechControl.aidl` nella tua app, mantenendo il pacchetto `io.github.aaron_gh.sandfly.speech`, poi collegati al servizio:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.SPEECH_CONTROL").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Una volta stabilita la connessione:

```kotlin
val speech = ISpeechControl.Stub.asInterface(binder)
// Text, interrupt, rate, pitch, volume.
speech.speak("Level 3", false, 1f, 1f, 1f)
speech.stop()
```

| Metodo | Funzione |
| --- | --- |
| `speak(text, interrupt, rate, pitch, volume)` | Legge `text`. `rate` e `pitch` sono multipli della velocità e del tono dell'utente, da 0,25 a 4. `volume` va da 0 a 1. Con `interrupt`, sostituisce ciò che altre app stavano dicendo senza attendere che finiscano. |
| `stop()` | Interrompe ciò che stanno dicendo le altre app. |
| `setTypingSpoken(spoken)` | Per le tastiere, consulta la sezione seguente. |

Tutte e tre le chiamate sono unidirezionali e ritornano subito.

## Tastiere {#keyboards}

L'app che funge da tastiera in uso parla come l'eco della tastiera di SandFly. Può parlare senza consenso dell'utente e non è elencata in **Lascia parlare le altre app**. Parla senza limiti di frequenza, senza suono e anche mentre il dispositivo è bloccato. Con `interrupt` interrompe tutta la voce, compresa quella di SandFly. Senza `interrupt`, aspetta che termini la riproduzione vocale in corso. Questo vale per `speak` e per un broadcast `io.github.aaron_gh.sandfly.action.SPEAK` proveniente dalla tastiera in uso. `stop()` e `STOP_SPEECH` provenienti da una tastiera vengono gestiti come quelli di qualsiasi altra app.

Una tastiera che legge ciò che digiti chiama `setTypingSpoken(true)` quando si apre, così SandFly non legge a sua volta la digitazione, e `setTypingSpoken(false)` quando smette di leggerla. SandFly omette quindi ciò che direbbe sulle modifiche al campo apportate dalla tastiera sullo schermo: testo digitato, cancellato e sostituito, spostamenti del cursore e selezioni. Continua a leggere le proprie azioni di navigazione e modifica del testo e la digitazione e i tasti del cursore su una tastiera fisica o un display braille. Quando l'utente passa a un'altra tastiera, SandFly torna a leggere la digitazione. La tastiera chiama di nuovo `setTypingSpoken(true)` la prossima volta che diventa la tastiera in uso.

## Invia un broadcast {#sending-a-broadcast}

Un broadcast è più semplice da inviare, per esempio da un'app di automazione, ma SandFly deve sapere quale app l'ha inviato. Perciò i broadcast funzionano solo da Android 14 in poi e soltanto quando il mittente condivide la propria identità:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.SPEAK")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("text", "Download finished")
    .putExtra("interrupt", false)
val options = BroadcastOptions.makeBasic().setShareIdentityEnabled(true)
context.sendBroadcast(intent, null, options.toBundle())
```

| Azione | Parametri extra |
| --- | --- |
| `io.github.aaron_gh.sandfly.action.SPEAK` | `text` (stringa, obbligatorio), `interrupt` (booleano), `rate`, `pitch`, `volume` (numeri, come per `speak`) |
| `io.github.aaron_gh.sandfly.action.STOP_SPEECH` | Nessuno |

SandFly ignora i broadcast privi dell'identità del mittente.

## Script {#scripts}

Per gli script di SandFly puoi usare direttamente `sf.speak`, come descritto in [Scrivi script per SandFly](scripting.md).

## Nomi deprecati {#deprecated-names}

Questi nomi, provenienti da Backtalk, sono deprecati:

| Deprecato | Usa |
| --- | --- |
| `fyi.quin.backtalk.action.SPEECH_CONTROL` | `io.github.aaron_gh.sandfly.action.SPEECH_CONTROL` |
| `fyi.quin.backtalk.speech.ISpeechControl` | `io.github.aaron_gh.sandfly.speech.ISpeechControl` |
| `fyi.quin.backtalk.action.SPEAK` | `io.github.aaron_gh.sandfly.action.SPEAK` |
| `fyi.quin.backtalk.action.STOP_SPEECH` | `io.github.aaron_gh.sandfly.action.STOP_SPEECH` |

L'azione deprecata si collega all'interfaccia deprecata, quindi aggiornale insieme.

SandFly 0.8.0 e successivi accettano ancora questi nomi dalle app sviluppate per usarli e registrano un avviso con il tag `SandFlyApi` la prima volta che ciascuna app usa uno di questi nomi mentre SandFly è in esecuzione. Per vedere gli avvisi:

```sh
adb logcat -s SandFlyApi
```

Se la tua app è una build con debug abilitato, SandFly pubblica anche una notifica che elenca i nomi deprecati che ha usato.

I nomi deprecati verranno rimossi in una versione successiva. SandFly 0.7.0 e precedenti accettano solo i nomi deprecati. Per funzionare anche con queste versioni, prova a collegarti prima con la nuova azione e poi con quella deprecata se `bindService` restituisce false.
