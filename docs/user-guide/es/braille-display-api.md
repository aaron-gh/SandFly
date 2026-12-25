# Ofrecer una pantalla braille desde otra app

Una app puede darle a SandFly una pantalla braille a la que SandFly no puede conectarse por su cuenta, como las teclas y celdas integradas de un anotador braille, o una pantalla a la que solo se llega con el software de su fabricante. SandFly la usa igual que una pantalla conectada por Bluetooth o USB: las teclas sirven para navegar y escribir, y las celdas muestran lo que muestra SandFly.

## Lo que controla el usuario {#what-the-user-controls}

Una pantalla puede leer todo lo que muestra SandFly, que puede ser cualquier cosa que haya en la pantalla del dispositivo, y sus teclas pueden hacer todo lo que hacen las teclas de una pantalla braille, así que puede controlar el dispositivo. SandFly solo usa pantallas de apps que el usuario permite en SandFly, después de una advertencia que lo explica:

- Cuando SandFly encuentra una app que puede ser una pantalla y el usuario todavía no respondió por ella, se lo pregunta con una notificación que abre la advertencia.
- Una app también puede abrir la advertencia por su cuenta (consulta más abajo).
- **Pantallas de otras aplicaciones**, en la configuración de pantallas braille de SandFly, muestra todas las apps que pueden ser una pantalla, y el usuario puede permitir o dejar de permitir cada una ahí. Permitir una desde ahí también muestra la advertencia.

Si cambia el certificado de firma de tu app, el usuario tiene que volver a permitirla.

Mientras SandFly usa una pantalla de una app, muestra una notificación que indica qué app es. SandFly no limita lo que envía una pantalla permitida ni con qué rapidez.

## El manifiesto de tu app {#your-apps-manifest}

Declara el permiso, que solo le permite a tu app pedir ser una pantalla, y ofrece un servicio al que solo SandFly pueda vincularse:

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

SandFly solo usa servicios que requieren `BIND_BRAILLE_DISPLAY`, de apps cuyo manifiesto declara `BRAILLE_DISPLAY`. Revisa el manifiesto, no si Android otorgó el permiso: Android lo otorga solo si SandFly se instaló antes de que tu app se instalara o se actualizara por última vez.

En Android 11 y versiones posteriores, también haz que SandFly sea visible para tu app, para que puedas comunicarte con él:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

SandFly se vincula a tu servicio una vez que el usuario permite tu app y mantiene el vínculo mientras está en ejecución, así que tu app sigue en ejecución mientras SandFly lo esté; si el servicio se detiene, SandFly vuelve a vincularse. SandFly busca pantallas cuando se inicia, cuando se instala o actualiza una app, y cuando el usuario permite o deja de permitir una.

Para preguntarle al usuario de inmediato, en lugar de esperar la notificación de SandFly, abre la advertencia:

```kotlin
context.startActivity(
  Intent("io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("io.github.aaron_gh.sandfly.extra.PACKAGE", context.packageName)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
```

No hace nada si tu app ya está permitida. Para que SandFly vuelva a buscar pantallas, por ejemplo cuando aparece el hardware de tu app, envía:

```kotlin
context.sendBroadcast(
  Intent("io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED").setPackage("io.github.aaron_gh.sandfly"))
```

## La interfaz {#the-interface}

Copia `braille/brailledisplay/src/phone/aidl/io/github/aaron_gh/sandfly/braille/IBrailleDisplay.aidl` y `IBrailleDisplayHost.aidl` en tu app, conservando el paquete `io.github.aaron_gh.sandfly.braille`. Tu servicio devuelve un `IBrailleDisplay`, y SandFly le da un `IBrailleDisplayHost` para que lo llame:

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

| Método de `IBrailleDisplayHost` | Qué hace |
| --- | --- |
| `start(name, cellCount)` | La pantalla está lista, con este nombre y esta cantidad de celdas de texto, como máximo 1000. Usa 0 para una pantalla que solo tiene teclas. Vuelve a llamarlo si cambia cualquiera de los dos. |
| `stop()` | La pantalla ya no se puede usar, por ejemplo porque su hardware desapareció. Llama a `start` cuando vuelva. |
| `brailleKeys(dots, space)` | Teclas braille presionadas juntas, con el bit 0 para el punto 1 hasta el bit 7 para el punto 8, e indica si la barra espaciadora era una de ellas. Ejecutan el mismo comando que en cualquier otra pantalla braille y, si no hay ninguno, escriben. Envía `brailleKeys(0, true)` para la barra espaciadora sola. |
| `command(name, argument)` | Ejecuta un comando de pantalla braille para una de tus otras teclas. `name` es el nombre de un comando de `BrailleInputEvent` de SandFly sin el prefijo `CMD_`, como `NAV_ITEM_NEXT`, `NAV_PAN_DOWN`, `ACTIVATE_CURRENT` o `GLOBAL_BACK`. Para `ROUTE`, `argument` es la celda, contando desde 0; en los demás casos es 0. |

`showCells(cells)` le da a tu pantalla lo que debe mostrar, un byte por celda, con los mismos bits que `brailleKeys`.

Todas estas llamadas son unidireccionales, así que retornan de inmediato.

## Una pantalla a la vez {#one-display-at-a-time}

SandFly usa una pantalla a la vez. Una pantalla conectada por Bluetooth o USB tiene prioridad: mientras hay una conectada, las pantallas de apps esperan, y la que está en uso se hace a un lado cuando esa pantalla se conecta y vuelve cuando se desconecta. Si varias apps permitidas inician una pantalla, SandFly usa la primera, y las demás esperan hasta que se detenga.

## Nombres obsoletos {#deprecated-names}

Estos nombres, heredados de Backtalk, están obsoletos:

| Obsoleto | Usa |
| --- | --- |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.braille.IBrailleDisplay` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplay` |
| `fyi.quin.backtalk.braille.IBrailleDisplayHost` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplayHost` |
| `fyi.quin.backtalk.action.ASK_BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.extra.PACKAGE` | `io.github.aaron_gh.sandfly.extra.PACKAGE` |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAYS_CHANGED` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED` |

SandFly se vincula a un servicio con la acción obsoleta a través de las interfaces obsoletas, así que cambia la acción y las dos interfaces a la vez. Un servicio con las dos acciones se vincula a través de las interfaces nuevas. Para `BRAILLE_DISPLAYS_CHANGED`, la advertencia nombra tu app solo en Android 14 y versiones posteriores, cuando la transmisión comparte su identidad.

SandFly 0.8.0 y versiones posteriores siguen aceptando estos nombres de las apps compiladas con ellos, y registran una advertencia con la etiqueta `SandFlyApi` la primera vez que cada app usa uno mientras SandFly está en ejecución. Para ver las advertencias:

```sh
adb logcat -s SandFlyApi
```

Si tu app es una compilación depurable, SandFly también publica una notificación con la lista de los nombres obsoletos que usó.

Los nombres obsoletos se quitarán en una versión futura. SandFly 0.7.0 y versiones anteriores solo aceptan los nombres obsoletos. Para que tu app funcione también con esas versiones, declara las dos acciones y, en `onBind`, devuelve la interfaz que corresponde a la acción del intent.
