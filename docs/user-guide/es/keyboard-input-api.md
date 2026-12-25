# Tomar teclas de SandFly

Una app puede tomar teclas de SandFly: todas o solo algunas, mientras está en primer plano o también mientras otra app lo está. SandFly deja pasar a Android las teclas que toma una app sin hacer nada con ellas, así que no se ejecuta ningún comando de SandFly y la voz no se detiene. Una app puede declararlo en su manifiesto, por actividad y por un estado que ella misma establece, y cambiarlo mientras se ejecuta.

## Adónde van las teclas {#where-the-keys-go}

Android le da cada tecla a todos los servicios de accesibilidad que filtran teclas y luego, si ninguno la controla, a la ventana que tiene el foco de entrada. Tomar una tecla de SandFly significa que SandFly no la controla. Entonces:

*   Mientras tu app está en primer plano, la recibe su ventana enfocada, a menos que otro servicio de accesibilidad la controle.
*   Mientras tu app no está en primer plano, la tecla va a la app que está en primer plano, a menos que un servicio de accesibilidad la controle. Para recibir teclas en segundo plano, tu app necesita un servicio de accesibilidad propio que solicite el filtrado de teclas (`flagRequestFilterKeyEvents` y `canRequestFilterKeyEvents`) y controle las teclas en `onKeyEvent`.

## Lo que controla el usuario {#what-the-user-controls}

*   Toda app que declara entrada de teclado o declara el permiso que se describe más abajo puede tomar teclas, hasta que el usuario la desmarca en **Combinaciones de teclas** > **Entrada del teclado para apps**. A partir de ahí, nada de lo que tu app declare o pida tiene efecto.
*   Las teclas de **Activar o desactivar la entrada de teclado de SandFly** se quedan con SandFly. Si se presionan mientras tu app toma todas las teclas, tu app deja de tomar teclas hasta que hace una solicitud o vuelve a establecer su estado, o hasta que vuelve al primer plano. Si se presionan otra vez, le devuelven las teclas.
*   Mientras el dispositivo está bloqueado, solo una app en primer plano toma teclas.
*   SandFly dice "Entrada del teclado para" y el nombre de tu app cuando tu app empieza a tomar todas las teclas, y "Se activó la entrada de teclado de SandFly" cuando deja de hacerlo. Si tu app toma solo algunas teclas, SandFly no dice nada.
*   Las teclas de volumen y el botón de encendido se quedan con SandFly, salvo que tu app los nombre. Mantener presionadas las dos teclas de volumen para desactivar el bloqueo táctil siempre funciona.

## Qué teclas se aplican {#which-keys-apply}

Para cada app, SandFly usa lo primero de esta lista que se aplique:

1.  La última solicitud que hizo tu app mientras se ejecuta, hasta que llama a `reset`.
2.  Las reglas de la declaración de tu manifiesto que coinciden con la actividad y el estado actuales.
3.  Ninguna tecla.

Las teclas de todas las apps se suman: una tecla va a Android cuando cualquier app la toma.

## Declarar teclas en el manifiesto {#declaring-keys-in-the-manifest}

Agrega un elemento `<meta-data>` dentro de tu elemento `<application>` que nombre un recurso XML:

```xml
<meta-data
    android:name="io.github.aaron_gh.sandfly.keyboard_input"
    android:resource="@xml/keyboard_input" />
```

En `res/xml/keyboard_input.xml`, cada elemento `<keys>` dentro de `<keyboard-input>` es una regla:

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

| Atributo | Significado |
| --- | --- |
| `codes` | Las teclas, separadas por espacios o comas: nombres como los escribe `KeyEvent`, con o sin `KEYCODE_`, como `F1` o `KEYCODE_F1`, o números. Sin `codes`, todas las teclas excepto las teclas de volumen y el botón de encendido. Un nombre o número que no es un código de tecla hace que se omita la regla. |
| `activity` | La actividad en primer plano, como la escribe el manifiesto: `.RemoteActivity`, `RemoteActivity` o `com.example.remote.RemoteActivity`. `*` coincide con cualquier actividad. |
| `state` | El último estado que tu app estableció con `setState`. Una regla con un estado no coincide hasta que tu app establece ese estado. |
| `background` | `true`: la regla se aplica también mientras tu app no está en primer plano. Una regla con `activity` se aplica solo mientras tu app está en primer plano. Cualquier valor distinto de `true` o `false` hace que se omita la regla. |

Una regla sin `activity` o sin `state` se aplica en todas las actividades o en todos los estados. Las reglas que coinciden se suman. SandFly lee hasta 64 reglas, con hasta 256 teclas cada una, y omite los elementos que no conoce.

Un `<keyboard-input />` vacío no toma ninguna tecla hasta que tu app las pide.

SandFly sabe qué actividad está en primer plano cuando la actividad se abre. Si SandFly se inicia mientras una de tus actividades ya está abierta, las reglas que nombran una actividad se aplican a partir de la siguiente actividad que se abra. SandFly vuelve a leer la declaración cuando se actualiza tu app.

## Pedir teclas mientras se ejecuta tu app {#asking-while-your-app-runs}

Declara el permiso en tu manifiesto:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.KEYBOARD_INPUT" />
```

SandFly revisa que tu manifiesto declare el permiso, no si Android lo otorgó: Android lo otorga solo si SandFly se instaló antes de que tu app se instalara o se actualizara por última vez.

En Android 11 y versiones posteriores, también haz que SandFly sea visible para tu app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

Copia `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/keyboardinput/IKeyboardInput.aidl` en tu app, conservando el paquete `io.github.aaron_gh.sandfly.keyboardinput`, y vincúlate al servicio:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.KEYBOARD_INPUT").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Cada llamada pasa un binder de cliente: cualquier `Binder` que tu app cree una vez y conserve mientras su proceso esté en ejecución. Cuando el proceso termina, SandFly descarta la solicitud y el estado de tu app.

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

| Método | Qué hace |
| --- | --- |
| `requestAllKeys(client, background)` | Todas las teclas excepto las teclas de volumen y el botón de encendido. Con `background` en true, también mientras tu app no está en primer plano. |
| `requestKeys(client, keyCodes, background)` | Las teclas con los códigos de tecla de `keyCodes`, hasta 256, incluidas las teclas de volumen y el botón de encendido si están en la lista. Los números que no son códigos de tecla se ignoran. Con `background` en true, también mientras tu app no está en primer plano. |
| `stop(client)` | Ninguna tecla para tu app, aunque el manifiesto las declare, hasta que tu app haga otra solicitud o llame a `reset`. |
| `reset(client)` | Descarta la solicitud, para que vuelva a aplicarse la declaración del manifiesto. |
| `setState(client, state)` | Establece el estado con el que coinciden las reglas de la declaración. `null` o una cadena vacía lo borran. Los estados de más de 256 caracteres se ignoran. |

Cada solicitud reemplaza a la anterior. Las llamadas son unidireccionales y retornan de inmediato. Una solicitud sin `background` se aplica solo mientras tu app está en primer plano; si se hace en segundo plano, se aplica cuando tu app pasa al primer plano.

Una tecla va adonde fue su pulsación: si tu app empieza o deja de tomar una tecla mientras está presionada, sus repeticiones y su liberación siguen yendo adonde fue la pulsación.

Si SandFly se reinicia, la conexión informa `onServiceDisconnected` y luego `onServiceConnected` cuando SandFly vuelve. Envía de nuevo tu solicitud y tu estado en `onServiceConnected`.

SandFly 0.8.0 y versiones anteriores no tienen el servicio de entrada de teclado: `bindService` devuelve false.
