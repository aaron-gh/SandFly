# Leer texto con SandFly desde otra app

Una app puede pedirle a SandFly que lea un texto en voz alta con la voz de SandFly del usuario, con su motor de voz, velocidad, tono y volumen. Esto sirve para juegos, apps de automatización como Tasker y herramientas de acceso remoto que quieren hablarle a un usuario ciego sin tener un motor de voz propio.

## Lo que controla el usuario {#what-the-user-controls}

SandFly no lee nada de lo que envía tu app hasta que el usuario lo permite:

1.  El usuario activa **Voz** > **Permitir que otras apps lean texto** en SandFly. Está desactivado de forma predeterminada.
2.  La primera vez que tu app le pide a SandFly que lea un texto, SandFly publica una notificación que le pregunta al usuario si quiere permitirla. Hasta que elige **Permitir**, SandFly no lee nada de lo que envía tu app, y las solicitudes no se guardan para después.
3.  Una vez que tu app llamó al servicio o envió una transmisión, aparece en **Voz** > **Permitir que otras apps lean texto**, haya salido o no la notificación. El usuario puede permitirla o bloquearla ahí en cualquier momento.

Incluso con una app permitida:

*   Si el usuario activa **Reproducir un sonido antes de que otras apps lean texto**, SandFly reproduce un sonido breve antes de cada texto de tu app que lee, para que el usuario pueda distinguirlo de lo que SandFly lee por su cuenta.
*   SandFly no lee nada mientras está desactivado o en pausa.
*   SandFly no lee nada mientras el dispositivo está bloqueado, a menos que tu app declare que necesita que se lea su texto con el dispositivo bloqueado y el usuario también lo permita. Consulta [Leer texto con el dispositivo bloqueado](#speaking-while-the-device-is-locked).
*   SandFly lee unos pocos textos seguidos de cada app y después alrededor de uno por segundo. Las solicitudes que superan ese límite se descartan.
*   SandFly lee el texto como texto sin formato, sin estilos.
*   Interrumpir y detener solo afectan a la lectura de otras apps. Tu app nunca puede cortar lo que SandFly lee por su cuenta.

SandFly no le informa a tu app si el usuario la permitió ni si se leyó el texto.

## Permiso {#permission}

Declara el permiso de SandFly en tu manifiesto:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.SPEAK" />
```

SandFly acepta transmisiones solo de apps cuyo manifiesto declara el permiso. Revisa el manifiesto, no si Android otorgó el permiso: Android lo otorga solo si SandFly se instaló antes de que tu app se instalara o se actualizara por última vez.

En Android 11 y versiones posteriores, también haz que SandFly sea visible para tu app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

## Leer texto con el dispositivo bloqueado {#speaking-while-the-device-is-locked}

Una app que necesita que SandFly lea su texto con el dispositivo bloqueado, por ejemplo para leer en voz alta los mensajes nuevos con la pantalla apagada, declara un segundo permiso:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.SPEAK_WHEN_LOCKED" />
```

Declararlo no permite nada por sí solo. Es una decisión aparte de **Permitir**:

1.  Permitir que SandFly lea el texto de tu app no lo permite con el dispositivo bloqueado.
2.  La primera vez que tu app le pide a SandFly que lea un texto con el dispositivo bloqueado, SandFly publica una segunda notificación que pregunta si se permite. **Permitir** requiere desbloquear antes el dispositivo, para que alguien que tenga en la mano un teléfono bloqueado no pueda elegirlo. Hasta que el usuario lo permite, SandFly no lee nada de lo que tu app envía con el dispositivo bloqueado.
3.  El usuario puede activarlo o desactivarlo en cualquier momento con el interruptor **con el dispositivo bloqueado** de la app, en **Voz** > **Permitir que otras apps lean texto**. El interruptor aparece solo para las apps que declaran el permiso.

SandFly nunca lee el texto de las apps que no declaran el permiso mientras el dispositivo está bloqueado. El límite de frecuencia y el sonido se aplican igual que en cualquier otro momento. Un dispositivo con una versión de SandFly anterior a esta función no tiene ese permiso y no lee nada de otras apps mientras está bloqueado.

## Vincularse al servicio {#binding-to-the-service}

El servicio funciona en todas las versiones de Android y es la forma más confiable. Copia `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/speech/ISpeechControl.aidl` en tu app, conservando el paquete `io.github.aaron_gh.sandfly.speech`, y luego vincúlate a él:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.SPEECH_CONTROL").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Una vez conectado:

```kotlin
val speech = ISpeechControl.Stub.asInterface(binder)
// Text, interrupt, rate, pitch, volume.
speech.speak("Level 3", false, 1f, 1f, 1f)
speech.stop()
```

| Método | Qué hace |
| --- | --- |
| `speak(text, interrupt, rate, pitch, volume)` | Lee `text`. `rate` y `pitch` son múltiplos de los del usuario, de 0.25 a 4. `volume` va de 0 a 1. Con `interrupt`, reemplaza lo que SandFly estaba leyendo de otras apps en lugar de esperar a que termine. |
| `stop()` | Detiene la lectura de otras apps. |
| `setTypingSpoken(spoken)` | Para teclados; consulta más abajo. |

Las tres llamadas son unidireccionales, así que retornan de inmediato.

## Teclados {#keyboards}

SandFly lee el texto de la app que es el teclado actual igual que su propio eco de teclado. Esa app no necesita permiso del usuario y no aparece en **Permitir que otras apps lean texto**. No tiene límite de frecuencia ni sonido, su texto se lee también con el dispositivo bloqueado y, con `interrupt`, detiene todo lo que se está leyendo, incluido lo de SandFly. Sin `interrupt`, su texto espera a que termine lo que se está leyendo. Esto se aplica a `speak` y a una transmisión `io.github.aaron_gh.sandfly.action.SPEAK` que envía el teclado actual. `stop()` y `STOP_SPEECH` enviados desde un teclado se tratan igual que los de cualquier otra app.

Un teclado que lee en voz alta lo que se escribe con él llama a `setTypingSpoken(true)` cuando se abre, para que SandFly no lea también esa escritura, y a `setTypingSpoken(false)` cuando deja de leerla. SandFly deja entonces de anunciar los cambios que el teclado en pantalla hace en el campo: texto escrito, borrado y reemplazado, y movimientos del cursor y selecciones. Sigue anunciando su propia navegación y edición de texto, y la escritura y las teclas de cursor de un teclado físico o de una pantalla braille. Cuando el usuario cambia a otro teclado, SandFly vuelve a hacer eco de la escritura; el teclado vuelve a llamar a `setTypingSpoken(true)` la próxima vez que sea el teclado actual.

## Enviar una transmisión {#sending-a-broadcast}

Una transmisión (broadcast) es más sencilla de enviar, por ejemplo desde una app de automatización, pero SandFly tiene que saber qué app la envió. Por eso las transmisiones funcionan solo en Android 14 y versiones posteriores, y solo cuando el remitente comparte su identidad:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.SPEAK")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("text", "Download finished")
    .putExtra("interrupt", false)
val options = BroadcastOptions.makeBasic().setShareIdentityEnabled(true)
context.sendBroadcast(intent, null, options.toBundle())
```

| Acción | Extras |
| --- | --- |
| `io.github.aaron_gh.sandfly.action.SPEAK` | `text` (cadena, obligatorio), `interrupt` (booleano), `rate`, `pitch`, `volume` (números, como en `speak`) |
| `io.github.aaron_gh.sandfly.action.STOP_SPEECH` | Ninguno |

SandFly ignora las transmisiones que no comparten su identidad.

## Scripts {#scripts}

Los scripts de SandFly no necesitan nada de esto. Leen texto con `sf.speak`, como se describe en [Escribir scripts de SandFly](scripting.md).

## Nombres obsoletos {#deprecated-names}

Estos nombres, heredados de Backtalk, están obsoletos:

| Obsoleto | Usa |
| --- | --- |
| `fyi.quin.backtalk.action.SPEECH_CONTROL` | `io.github.aaron_gh.sandfly.action.SPEECH_CONTROL` |
| `fyi.quin.backtalk.speech.ISpeechControl` | `io.github.aaron_gh.sandfly.speech.ISpeechControl` |
| `fyi.quin.backtalk.action.SPEAK` | `io.github.aaron_gh.sandfly.action.SPEAK` |
| `fyi.quin.backtalk.action.STOP_SPEECH` | `io.github.aaron_gh.sandfly.action.STOP_SPEECH` |

La acción obsoleta se vincula con la interfaz obsoleta, así que cambia las dos a la vez.

SandFly 0.8.0 y versiones posteriores siguen aceptando estos nombres de las apps compiladas con ellos, y registran una advertencia con la etiqueta `SandFlyApi` la primera vez que cada app usa uno mientras SandFly está en ejecución. Para ver las advertencias:

```sh
adb logcat -s SandFlyApi
```

Si tu app es una compilación depurable, SandFly también publica una notificación con la lista de los nombres obsoletos que usó.

Los nombres obsoletos se quitarán en una versión futura. SandFly 0.7.0 y versiones anteriores solo aceptan los nombres obsoletos. Para que tu app funcione también con esas versiones, vincúlate primero con la acción nueva y, si `bindService` devuelve false, con la obsoleta.
