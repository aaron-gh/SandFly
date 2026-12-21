# Elegir dónde recibe tu app el toque directo

Con el toque directo, los toques van directamente a tu app en lugar de a la exploración táctil de SandFly. Una app puede tomar el toque directo en toda la pantalla o solo en partes de ella, como el tablero de un juego, mientras la exploración táctil sigue funcionando en el resto de la pantalla. Puede declararlo en su manifiesto, por actividad y por un estado que ella misma establece, y cambiarlo mientras se ejecuta.

## Lo que controla el usuario {#what-the-user-controls}

*   El toque directo se activa para tu app la primera vez que SandFly la detecta, si tu app declara dónde quiere el toque directo o declara el permiso que se describe más abajo. El usuario puede desactivarlo para tu app en cualquier momento en **Tocar** > **Toque directo**, y a partir de ahí nada de lo que tu app declare o pida tiene efecto.
*   SandFly recupera el tacto cuando aparece un diálogo, se abre otra app encima de la tuya, se abren el panel de notificaciones o la configuración rápida, un campo de texto recibe el foco o se apaga la pantalla. El tacto vuelve a las áreas de tu app cuando desaparecen.
*   Las ventanas del sistema, como la barra de estado, se quedan con SandFly. También el teclado, salvo que el usuario active la escritura directa para tu app. La barra de navegación recibe los toques directamente solo cuando el usuario activa **Presionar para activar los botones de la barra de navegación**.
*   SandFly dice "Toque directo activado" cuando las áreas de tu app empiezan a recibir toques, y "Toque directo desactivado" cuando dejan de hacerlo, salvo que el usuario haya desactivado **Leer cuando cambia el toque directo**.

## Qué áreas se aplican {#which-areas-apply}

Mientras tu app está en primer plano, SandFly usa lo primero de esta lista que se aplique:

1.  La última solicitud que hizo tu app mientras se ejecuta, hasta que llama a `reset`.
2.  Las reglas de la declaración de tu manifiesto que coinciden con la actividad y el estado actuales.
3.  Sin toque directo, para una app que tiene una declaración o declara el permiso.
4.  Toda la pantalla, para una app que no tiene ninguna de las dos cosas, como un juego que el usuario activó en la lista **Apps** o uno que declara `dev.nvgt.capability.DIRECT_TOUCH`.

## Declarar áreas en el manifiesto {#declaring-areas-in-the-manifest}

Agrega un elemento `<meta-data>` dentro de tu elemento `<application>` que nombre un recurso XML:

```xml
<meta-data
    android:name="io.github.aaron_gh.sandfly.direct_touch"
    android:resource="@xml/direct_touch" />
```

En `res/xml/direct_touch.xml`, cada elemento dentro de `<direct-touch>` es una regla:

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

| Elemento | Qué da |
| --- | --- |
| `<screen>` | Toda la pantalla. |
| `<area>` con `view` | La vista con ese ID de recurso, esté donde esté en la pantalla, mientras se muestra. Escribe `@id/board`, `board` o `com.example.game:id/board`. |
| `<area>` con bordes | Una parte de la ventana de tu app, como se describe en [Áreas de la ventana](#areas-of-the-window). |

Cada regla puede tener estas condiciones. Una regla sin alguna de ellas se aplica en todas las actividades o en todos los estados.

| Atributo | Coincide con |
| --- | --- |
| `activity` | La actividad en primer plano, como la escribe el manifiesto: `.GameActivity`, `GameActivity` o `com.example.game.GameActivity`. `*` coincide con cualquier actividad. |
| `state` | El último estado que tu app estableció con `setState`. Una regla con un estado no coincide hasta que tu app establece ese estado. |

### Áreas de la ventana {#areas-of-the-window}

Un `<area>` sin `view` acepta estos atributos, todos opcionales:

| Atributo | Significado |
| --- | --- |
| `left`, `right` | Distancia desde el borde izquierdo de la ventana. |
| `top`, `bottom` | Distancia desde el borde superior de la ventana. |
| `width`, `height` | Tamaño, para un área que tiene un solo borde en ese eje, o ninguno. |

Cada valor es una fracción del ancho o del alto de la ventana, como `30%` o `0.3`, un tamaño en dp, como `48dp` o `48dip`, o un tamaño en píxeles, como `120px`. Las fracciones de más del 100% cuentan como 100%. Una regla con un valor negativo, o con un valor que no es ninguno de estos, se omite.

Cada borde se mide desde la esquina superior izquierda de la ventana, no desde el lado opuesto, y un borde que se omite es el propio borde de la ventana:

| Declaración | Área |
| --- | --- |
| `top="30%"` | Desde el 30% de la altura hasta abajo. |
| `bottom="30%"` | El 30% superior. |
| `left="30%" right="70%"` | El 40% central del ancho, con toda la altura. |
| `bottom="100%" height="200dp"` | Una franja de 200 dp de alto a lo largo del borde inferior. |
| `left="100%" width="80dp"` | Nada: el área empieza en el borde derecho. Usa `right="100%" width="80dp"` para una franja a lo largo del lado derecho. |
| `width="150px" height="150px"` | Un cuadrado de 150 píxeles en la esquina superior izquierda. |

Con un borde a cada lado de un eje, `width` o `height` se ignora. Las medidas son desde la ventana de tu app, que puede empezar debajo de la barra de estado, no desde la pantalla. Las áreas se recortan en los bordes de la ventana. Los dp se ajustan a la densidad de la pantalla y los píxeles no, así que los píxeles solo sirven para un tamaño de pantalla conocido.

Cuando coinciden a la vez reglas para toda la pantalla y para áreas, se aplica toda la pantalla. Si no, las áreas que coinciden se suman. SandFly lee hasta 64 reglas y omite los elementos que no conoce.

Un `<direct-touch />` vacío no da toque directo hasta que tu app lo pide.

SandFly sabe qué actividad está en primer plano cuando la actividad se abre. Si SandFly se inicia mientras una de tus actividades ya está abierta, las reglas que nombran una actividad se aplican a partir de la siguiente actividad que se abra. SandFly vuelve a leer la declaración cuando se actualiza tu app.

## Pedir el toque directo mientras se ejecuta tu app {#asking-while-your-app-runs}

Declara el permiso en tu manifiesto:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.DIRECT_TOUCH" />
```

SandFly revisa que tu manifiesto declare el permiso, no si Android lo otorgó: Android lo otorga solo si SandFly se instaló antes de que tu app se instalara o se actualizara por última vez.

En Android 11 y versiones posteriores, también haz que SandFly sea visible para tu app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

Copia `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/directtouch/IDirectTouch.aidl` en tu app, conservando el paquete `io.github.aaron_gh.sandfly.directtouch`, y vincúlate al servicio:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.DIRECT_TOUCH").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Cada llamada pasa un binder de cliente: cualquier `Binder` que tu app cree una vez y conserve mientras su proceso esté en ejecución. Cuando el proceso termina, SandFly descarta la solicitud y el estado de tu app.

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

| Método | Qué hace |
| --- | --- |
| `requestScreen(client)` | Toque directo en toda la pantalla. |
| `requestAreas(client, areas, viewIds)` | Toque directo en `areas`, rectángulos en píxeles de pantalla, y en las vistas con los IDs de recurso de `viewIds`. Un nombre solo, como `joystick`, es una vista de tu paquete. Cualquiera de los dos arreglos puede estar vacío. Hasta 32 de cada uno. |
| `stop(client)` | Sin toque directo para tu app, aunque el usuario lo haya activado o el manifiesto lo declare, hasta que tu app haga otra solicitud o llame a `reset`. |
| `reset(client)` | Descarta la solicitud, para que vuelva a aplicarse la declaración del manifiesto. |
| `setState(client, state)` | Establece el estado con el que coinciden las reglas de la declaración. `null` o una cadena vacía lo borran. |

Los IDs de vista y los estados de más de 256 caracteres se ignoran, igual que los valores de atributos de esa longitud en la declaración del manifiesto.

Cada solicitud reemplaza a la anterior. Las llamadas son unidireccionales y retornan de inmediato. Se aplican solo mientras tu app está en primer plano; una solicitud hecha en segundo plano se aplica cuando tu app pasa al primer plano. Las áreas se limitan a la ventana de tu app. Los rectángulos en píxeles de pantalla no siguen tu diseño, así que vuelve a enviarlos cuando cambie, o usa IDs de vista, que SandFly vuelve a buscar cuando cambia tu contenido.

Si SandFly se reinicia, la conexión informa `onServiceDisconnected` y luego `onServiceConnected` cuando SandFly vuelve. Envía de nuevo tu solicitud y tu estado en `onServiceConnected`.

## Teclados en una superposición de accesibilidad {#keyboards-in-an-accessibility-overlay}

Un teclado que tiene un servicio de accesibilidad propio y dibuja sus teclas en una superposición de accesibilidad establece por su cuenta la región de paso de la exploración táctil (touch exploration pass-through region) para esa superposición. Android guarda una sola región para todos los servicios de accesibilidad, así que cualquier región que estableciera SandFly reemplazaría la región del teclado. Mientras un teclado así es el teclado predeterminado, su servicio de accesibilidad está activado y su superposición está en la pantalla, SandFly agrega los límites de la superposición a cada región de paso que establece, por ejemplo para el toque directo o para la barra de navegación. Una función de SandFly que toma toda la región de paso por un momento, como el menú circular, la sigue recibiendo sola, y el bloqueo táctil la sigue borrando.

Para saber si el SandFly instalado hace esto, lee el meta-data `io.github.aaron_gh.sandfly.keeps_keyboard_region` de su servicio de toque directo. No necesita ningún permiso, solo el elemento `<queries>` de más arriba:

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

SandFly 0.7.0 y versiones anteriores no tienen ese meta-data y pueden reemplazar la región del teclado.

## Nombres obsoletos {#deprecated-names}

Estos nombres están obsoletos:

| Obsoleto | Usa |
| --- | --- |
| `fyi.quin.backtalk.direct_touch` | `io.github.aaron_gh.sandfly.direct_touch` |
| `fyi.quin.backtalk.action.DIRECT_TOUCH` | `io.github.aaron_gh.sandfly.action.DIRECT_TOUCH` |
| `fyi.quin.backtalk.directtouch.IDirectTouch` | `io.github.aaron_gh.sandfly.directtouch.IDirectTouch` |

La acción obsoleta se vincula con la interfaz obsoleta, así que cambia las dos a la vez. Un manifiesto con las dos claves de meta-data se lee con la nueva.

SandFly 0.8.0 y versiones posteriores siguen aceptando estos nombres de las apps compiladas con ellos, y registran una advertencia con la etiqueta `SandFlyApi` la primera vez que cada app usa uno mientras SandFly está en ejecución. Para ver las advertencias:

```sh
adb logcat -s SandFlyApi
```

Si tu app es una compilación depurable, SandFly también publica una notificación con la lista de los nombres obsoletos que usó.

Los nombres obsoletos se quitarán en una versión futura. SandFly 0.7.0 y versiones anteriores solo aceptan los nombres obsoletos. Para que tu app funcione también con esas versiones, vincúlate primero con la acción nueva y, si `bindService` devuelve false, con la obsoleta.
