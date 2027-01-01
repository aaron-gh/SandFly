# Escribir scripts de SandFly

Este documento es la referencia de la API de scripts de SandFly, versión 14. Un script es un programa en Lua que cambia cómo funciona SandFly en una app o en todas las apps, o que agrega comandos a SandFly. Para instalar y administrar scripts, o para crear uno sin código en el generador de scripts, consulta el capítulo [Scripts y etiquetas personalizadas](user-guide/en/21-scripts.md) de la guía del usuario de SandFly.

## Descripción general {#overview}

Los scripts se ejecutan en teléfonos y tablets. Los relojes y las TV no ejecutan scripts.

### Lo que puede hacer un script {#what-a-script-can-do}

*   Cambiar elementos sin código, con [reglas](#rules): cambiar la etiqueta de un elemento u ocultarlo, leer una fila como un solo elemento, cambiar el orden de lectura, leer solo algunas partes de un elemento y agregar entradas al menú Acciones de un elemento.
*   Cambiar lo que SandFly lee para un elemento, un anuncio, una notificación o toda la voz, con [hooks de voz](#speech-hooks).
*   Ejecutar código cuando pasa algo: se abre una app, se mueve el foco, cambia un texto, se desplaza una lista, llega una notificación. Consulta [Hooks](#hooks).
*   Agregar [comandos](#commands) que se ejecutan desde un gesto, una combinación de teclas, el menú de SandFly o un control de lectura, [controles de lectura](#navigation) que se mueven entre elementos de un tipo y [controles de lectura con acciones](#reading-controls-with-actions) para el elemento enfocado.
*   Leer la pantalla y actuar sobre ella: buscar elementos, hacer clic, desplazar, escribir, tocar la pantalla, presionar teclas, reconocer el texto de una parte de la pantalla y leer el texto de los [widgets de apps](#widgets).
*   Leer texto en voz alta, reproducir sonidos y tonos, vibrar y mostrar texto en una pantalla braille.
*   Mostrar diálogos y ventanas de pantalla completa, guardar datos y opciones, descargar contenido de internet, traducir texto, ejecutar macros y comandos de SandFly, abrir apps, vínculos y páginas de configuración, y cambiar opciones del dispositivo, como el Wi-Fi o el volumen.

### Lo que no puede hacer un script {#what-a-script-cant-do}

*   Usar algo que su manifiesto no pide. El usuario ve los [permisos](#permissions) antes de instalarlo y puede desactivar cada uno.
*   Cambiar las pantallas de SandFly, como la configuración de SandFly. Consulta [Pantallas de SandFly](#sandfly-screens).
*   Leer o escribir archivos, salvo leer los archivos de su propio paquete y, con el permiso `files`, archivos de texto en el [almacenamiento compartido](#shared-storage). No tiene `io`, `os.execute`, `debug` ni `package`.
*   Llamar a Android o a Java, a menos que tenga el [permiso `java`](#java).
*   Ejecutarse por mucho tiempo: cada llamada a un script tiene 2 segundos. Consulta [Límites](#limits).
*   Ejecutarse mientras SandFly está en pausa, mientras **Desactivar todos los scripts** está activado o mientras la pantalla está apagada, a menos que el usuario lo permita. Consulta [Con la pantalla apagada](#with-the-screen-off).

### Versiones de la API {#api-versions}

Este documento describe la versión 14 de la API de scripts. `sf.apiVersion` da la versión del SandFly en el que se ejecuta un script. Los elementos agregados después de la versión 1 están marcados con la versión que los agregó, como *Versión 2*. Pon en `minApiVersion` del manifiesto la versión más alta marcada en cualquier cosa que use el script. Las versiones 2 a 14 solo agregan cosas a la versión 1; nada de lo que usa un script de la versión 1 cambió, salvo que desde la versión 11, `sf.clipboard.get()` le da a un script para apps específicas lo que copiaron otras apps, como se indica en [Portapapeles](#clipboard), y da `nil` para un clip marcado como sensible sin el permiso `passwords`, y para un clip que no se puede leer, donde antes generaba un error; y que desde la versión 14, una macro sin el permiso `passwords` no recibe el texto de un clip marcado como sensible.

## Escribir tu primer script {#write-your-first-script}

Este script dice "Hello from a script" cuando se abre la app Configuración de Android, y agrega un comando que dice cómo se ejecutó.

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

La tabla `manifest` indica qué es el script, dónde se ejecuta y qué puede hacer. SandFly la lee sin ejecutar el script. El código que la sigue se ejecuta cada vez que se carga el script: agrega una función al hook `onAppEnter` y un controlador para el comando `hello`.

1.  Guarda el script como un archivo de texto llamado `hello.lua` y ponlo en el teléfono, por ejemplo en Descargas.
2.  En la configuración de SandFly, ve a **Scripts** > **Importar script** y elige `hello.lua`.
3.  Revisa el diálogo de instalación y luego selecciona **Instalar**. El script queda activado después de instalarlo.
4.  Abre la app Configuración. SandFly dice "Hello from a script".
5.  En la configuración de SandFly, ve a **Scripts** > **Hello** > **Registro**. El registro tiene la línea que escribió `print`, `Started in com.android.settings`.
6.  En la configuración de SandFly, ve a **Comandos** > **Scripts** y asigna **Hello: Say hello** a un gesto. Abre la app Configuración y haz el gesto. SandFly dice "Hello, run from command".

Para cambiar el script, edita el archivo, aumenta `version` y vuelve a importarlo. Un script con el mismo `id` reemplaza al instalado y conserva sus datos guardados, sus opciones y las decisiones sobre sus permisos.

El resto de este documento es la referencia. [Pruebas y depuración](#testing-and-debugging) describe el registro, los errores y la recarga. [Scripts de ejemplo](#example-scripts) enumera scripts más largos para usar como punto de partida.

## Archivos de scripts {#script-files}

Un script es una de estas cosas:

*   Un archivo `.lua`, de hasta 1 MB. Es el `main.lua` del script.
*   Un archivo `.zip` con un archivo `main.lua`, más todo lo que usa `main.lua`: otros archivos de Lua, sonidos, macros, archivos de datos y traducciones. El zip puede tener hasta 5 MB, hasta 5 MB descomprimido, y contener hasta 200 archivos. `main.lua` puede estar en el nivel superior del zip o en una sola carpeta que contenga todo lo demás. Se omiten los archivos cuyo nombre empieza con `.` y la carpeta `__MACOSX`.

El nombre del archivo tiene que terminar en `.lua` o `.zip`. En un zip, el código llega a los demás archivos con [`require`](#lua-and-files), [`sf.readFile`](#lua-and-files), [`sf.playSound`](#speech-sound-and-vibration) y [`sf.macros.run`](#macros), y SandFly lee las [traducciones](#translations) de la carpeta `locales`.

Para instalar un script, ve a **Scripts** > **Importar script**, o abre o comparte con **Instalar script de SandFly** un archivo `.lua` o `.zip`, o un vínculo `https` a uno. El diálogo de instalación muestra de dónde vino el script, si SandFly lo firmó, sus permisos y sus comandos. **Scripts** > **Script nuevo desde código** instala un `main.lua` escrito en un campo de texto, y lo revisa de la misma forma.

### El entorno de Lua {#the-lua-environment}

Los scripts se ejecutan en [Lua 5.4](https://www.lua.org/manual/5.4/) a través de [LuaJava](https://github.com/gudzpoz/luajava). SandFly solo carga Lua en texto, no Lua compilado. Un script tiene:

*   Las funciones básicas: `assert`, `error`, `ipairs`, `next`, `pairs`, `pcall`, `xpcall`, `print`, `rawequal`, `rawget`, `rawlen`, `rawset`, `select`, `tonumber`, `tostring`, `type`, `getmetatable`, `setmetatable`, `load`, `require`, `collectgarbage`, `_G` y `_VERSION`.
*   Las bibliotecas `string`, `table`, `math`, `utf8` y `coroutine`.
*   `os.time`, `os.clock`, `os.date` y `os.difftime`.
*   `json`, para texto JSON, y `sf`, que se describe en el resto de este documento.

Algunas funcionan de otra forma:

*   `load` acepta texto o una función, nunca Lua compilado, y ejecuta el fragmento en el entorno del script, a menos que le des otro.
*   `setmetatable` rechaza las metatablas con `__gc`.
*   `collectgarbage` solo acepta `'collect'`, `'count'` y `'step'`.
*   `string.dump` no existe, y `string.rep` se niega a crear un texto de más de 8 MB.
*   `pcall` y `xpcall` no pueden capturar los errores que detienen un script que se queda sin tiempo o sin memoria.
*   Las corrutinas que crea el script pueden llamar a funciones que [esperan](#waiting), siempre que el código que las reanuda se ejecute en una tarea.

No hay `io`, `debug`, `package`, `dofile` ni `loadfile`, ni ninguna otra función de `os`.

## El manifiesto {#the-manifest}

`main.lua` tiene que contener `local manifest = { ... }` antes de su código. SandFly lee la tabla sin ejecutar el script, así que solo puede contener valores simples: texto, números, `true`, `false`, `nil` y tablas. No se permiten variables, llamadas a funciones ni `..`. Los comentarios sí.

Una tabla que solo tiene valores enumerados, como `{ 'speech', 'screen' }`, es una lista. Una tabla que solo tiene campos con nombre, como `{ id = 'x' }`, es un registro. Una tabla no puede tener las dos cosas. Una tabla vacía `{}` es una lista vacía.

`sf.manifest()` le da el manifiesto al código del script.

| Campo | Tipo | Significado |
|---|---|---|
| `id` | texto | Obligatorio. Letras minúsculas, dígitos, `.`, `-` y `_`, empezando con una letra o un dígito, hasta 64 caracteres. Un script con el mismo id reemplaza al instalado. |
| `name` | texto | Obligatorio. Se muestra en la lista Scripts y al principio del título de cada diálogo que muestra el script. |
| `author` | texto | Obligatorio. |
| `minApiVersion` | número | Obligatorio. La [versión de la API](#api-versions) más baja con la que funciona el script. |
| `testedApiVersion` | número | Obligatorio. La versión de la API más alta con la que lo probaste. No puede ser menor que `minApiVersion`. SandFly advierte sobre un script probado solo con una versión anterior a la última versión que cambió llamadas existentes; ninguna versión lo hizo desde la 1, así que todavía ningún script recibe esta advertencia. |
| `version` | texto | La versión del script, como `'1.2'`. El valor predeterminado es `'1'`. Las versiones se comparan número por número, así que `'1.10'` es más nueva que `'1.9'`. Auméntala con cada cambio, para que las [actualizaciones](#publish-a-script) lleguen a los usuarios. |
| `description` | texto | Se muestra en la página del script y en el diálogo de instalación. |
| `homepage` | texto | Una dirección `http` o `https`. La página del script tiene **Abrir página principal**. |
| `apps` | texto o lista | Dónde se ejecuta el script. Omítelo para un script que se ejecuta en todas las apps. Consulta [Dónde se ejecuta un script](#where-a-script-runs). |
| `permissions` | lista | Los [permisos](#permissions) que necesita el script. |
| `settings` | lista | [Opciones](#settings) de la página del script. |
| `rules` | lista | [Reglas](#rules) que cambian elementos sin código. |
| `commands` | lista | [Comandos](#commands) que el usuario puede ejecutar. |
| `navigation` | lista | [Controles de lectura](#navigation) que se mueven entre elementos de un tipo. |
| `readingControls` | lista | *Versión 8.* [Controles de lectura con acciones](#reading-controls-with-actions) para el elemento enfocado. |
| `onDemand` | `true` o `false` | *Versión 4.* Carga el script solo para ejecutar uno de sus comandos. Consulta [Scripts que se cargan a pedido](#scripts-loaded-on-demand). |
| `keepLoaded` | `true` o `false` | *Versión 5.* Agrega **Seguir ejecutando con la pantalla apagada** a la página del script. Consulta [Con la pantalla apagada](#with-the-screen-off). |

SandFly ignora los demás campos. Rechaza un manifiesto con campos desconocidos dentro de reglas, consultas, acciones, entradas de navegación o controles de lectura, e indica qué campo está mal.

Si `minApiVersion` es mayor que la versión de la API de este SandFly, el diálogo de instalación, la página del script y el registro indican que algunas partes pueden no funcionar, y el script se puede instalar de todos modos.

### Dónde se ejecuta un script {#where-a-script-runs}

`apps` es un nombre de paquete o una lista. Cada entrada es un nombre de paquete o un registro:

```lua
apps = {
  'com.example.mail',
  { package = 'com.example.chat', activity = '.ConversationActivity' },
  { package = 'com.example.chat', window = 'Settings' },
},
```

*   `activity` limita el script a una pantalla de la app: el nombre completo de la clase de la actividad, o su final. SandFly obtiene la actividad de los cambios de ventana de la app. Hasta que ve uno, por ejemplo justo después de que SandFly se inicia con la app abierta, el script se ejecuta en todas las pantallas de la app.
*   `window` limita el script a las ventanas cuyo título contiene el texto, sin distinguir mayúsculas de minúsculas.

Un script con `apps` se carga cuando una de sus apps pasa al primer plano y se descarga cuando la app sale. Cada carga vuelve a iniciar el script, así que se pierde todo lo que se guardó en variables. Usa [`sf.storage`](#storage) para lo que deba durar. Una entrada sin `activity` ni `window` también carga el script mientras el foco de SandFly está en una ventana de la app que no es la ventana activa, como la ventana de una app de teclado.

Un script sin `apps` se ejecuta en todas las apps y permanece cargado mientras está activado, a menos que se [cargue a pedido](#scripts-loaded-on-demand).

Todos los scripts se descargan mientras SandFly está en pausa, mientras **Desactivar todos los scripts** está activado y mientras la pantalla está apagada, excepto los scripts que siguen en ejecución con la pantalla apagada. Los temporizadores, las solicitudes, los diálogos y las ventanas terminan cuando un script se descarga.

### Pantallas de SandFly {#sandfly-screens}

Los scripts nunca cambian las pantallas de SandFly, para que **Scripts** en la configuración de SandFly siempre funcione, haga lo que haga un script. Mientras una pantalla de SandFly está en primer plano:

*   No se aplican las reglas, los hooks de voz, las acciones, los gestos, las teclas, los elementos de menú ni los controles de lectura de los scripts, y los scripts no reciben eventos de SandFly.
*   Las llamadas que necesitan el permiso `screen`, `actions`, `system` o `dialogs` generan un error, igual que `sf.commands.run`, `sf.macros.run`, `sf.feedback.mute` y `sf.touch.lock`. Estos errores no cuentan para desactivar el script.
*   `sf.speak` no interrumpe, y `sf.speech.stop` no hace nada.

Las [ventanas en una actividad](#windows-in-an-activity) no son pantallas de SandFly.

Un script no puede nombrar a SandFly en `apps`. Los scripts para todas las apps permanecen cargados, así que sus opciones siguen funcionando. Un script con el permiso `java` puede saltarse todo esto.

### Con la pantalla apagada {#with-the-screen-off}

*Versión 5.* Un script con `keepLoaded = true`, como un reloj parlante o unos recordatorios, puede permanecer cargado mientras la pantalla está apagada. El usuario lo activa con **Seguir ejecutando con la pantalla apagada** en la página del script; está desactivado cuando se instala el script, y un script no puede activarlo. Solo los scripts sin `apps` y sin `onDemand` pueden tener `keepLoaded`.

Mientras la pantalla está apagada, funcionan los temporizadores, las solicitudes, `sf.speak` y `onAudioDevice`, y no se ejecutan los hooks de la pantalla, como `onFocus`. Los temporizadores no despiertan el teléfono, así que pueden ejecutarse tarde mientras el teléfono está suspendido.

### Scripts que se cargan a pedido {#scripts-loaded-on-demand}

*Versión 4.* Con `onDemand = true`, un script no usa memoria hasta que se ejecuta uno de sus comandos. SandFly carga el script, ejecuta el comando y descarga el script unos 2 segundos después de que no tenga ningún diálogo ni ventana abiertos, ningún temporizador establecido, nada que esté esperando y ningún [objeto `java.proxy`](#java) pendiente de llamar.

Las variables se pierden cuando el script se descarga, así que usa [`sf.storage`](#storage) para lo que deba durar. Los hooks solo se ejecutan mientras el script está cargado. Un script que se carga a pedido:

*   Necesita al menos un comando, y cada comando solo tiene `id` y `title`. El usuario los asigna en **Comandos**.
*   No puede tener `apps`, `rules`, `navigation`, `readingControls` ni opciones de tipo botón.
*   No puede llamar a `sf.bind` ni a `sf.unbind`.

[examples/wikipedia-search.lua](scripting/examples/wikipedia-search.lua) es un script que se carga a pedido.

### Permisos {#permissions}

Un script solo puede usar los permisos de su manifiesto. El diálogo de instalación los enumera, y el usuario puede desactivar cada uno en la página del script. Al instalar se otorgan todos los permisos del manifiesto; una actualización conserva los permisos que el usuario desactivó y otorga los nuevos después de que el diálogo de instalación los enumera.

Una llamada que necesita un permiso que el script no tiene genera el error "This script needs the *name* permission". Un hook, una regla, una acción o una asignación de comando que necesita uno se omite, y el registro recibe una advertencia por eso.

| Permiso | Qué permite |
|---|---|
| `screen` | Leer la pantalla: `sf.screen`, los métodos de los [elementos](#items) que leen la pantalla, `sf.speech.last()`, el reconocimiento de texto, `sf.chart.explore`, *Versión 13:* `sf.widgets`, y los elementos que reciben los hooks, los comandos y las acciones (sin él son `nil`). Los hooks `onFocus`, `onAnnouncement`, `onTextChange`, `onContentChange`, `onScroll`, `onSelectionChange`, `onClick`, `onLongClick` y `onInputFocus`. Un script para todas las apps también lo necesita para saber qué app está en primer plano: `sf.app()`, `onAppEnter`, `onAppLeave` y `onWindowChange`. Las acciones de reglas que leen el texto de un elemento. |
| `actions` | Actuar sobre la pantalla: las acciones de los elementos, `item:focus()`, `item:setText()`, `item:tap()` y los demás toques, `sf.screen.click`, `sf.touch`, `sf.keys.type`, `sf.keys.press`, las acciones de reglas distintas de leer, y `buttonActions`. |
| `speech` | `sf.speak`, `sf.message`, `sf.speech.stop`, `sf.braille.show`, `sf.feedback.mute`, las reglas que cambian un elemento, `sf.rules`, cambiar la voz desde un hook de voz, y el hook `onSpeech`. |
| `passwords` | El texto de los campos de contraseña, en elementos y eventos, y *Versión 11:* de los clips marcados como sensibles, como una contraseña copiada, en `sf.clipboard`. Sin él, ese texto es `nil`. *Versión 14:* mientras SandFly puede leer un clip así, una macro se detiene en un paso con `{clipboard}` o cuya condición depende de él, no se ejecuta cuando su propia condición depende de él, y espera en **Esperar hasta que** a otro clip. |
| `input` | Los comandos con su propio `gesture`, `keys`, `menu` o `control`, `sf.bind`, `sf.unbind`, `navigation`, `readingControls`, `sf.commands.run`, `sf.keys.passAll`, el hook `onActions` y las acciones en reglas. *Versión 6:* los comandos sin asignaciones propias no necesitan ningún permiso; antes, todos los comandos necesitaban `input`. |
| `network` | `sf.fetch` y `sf.translate`. |
| `clipboard` | `sf.clipboard`. *Versión 11:* un script para apps específicas también recibe lo que copiaron otras apps, mientras una de sus apps está en primer plano. |
| `system` | `sf.system`, `sf.resume`, `sf.device.setVolume`, `sf.device.setRingerMode`, `sf.device.set` y `sf.device.media`. |
| `notifications` | El hook `onNotification`, que recibe las notificaciones de todas las apps. |
| `events` | El hook `onEvent`, que recibe todos los eventos de accesibilidad de todas las apps, incluida la escritura. |
| `dialogs` | `sf.ui`. |
| `files` | *Versión 8.* `sf.files`. Consulta [Almacenamiento compartido](#shared-storage). |
| `java` | El módulo `java` de LuaJava. Consulta [Java](#java). |

Estos no necesitan ningún permiso: los sonidos, los tonos y la vibración, `sf.speech.isSpeaking`, leer la información del dispositivo, el almacenamiento, las opciones, los temporizadores, `sf.text`, `sf.readFile`, `require`, `sf.commands.list`, el registro, JSON y las traducciones, y `sf.app()` en un script con `apps`.

SandFly marca `passwords`, `network`, `clipboard`, `system`, `notifications`, `events`, `dialogs`, `files` y `java` como permisos que solo se deben permitir a scripts de confianza. SandFly rechaza un manifiesto que tiene `navigation` o `readingControls`, o comandos con su propio `gesture`, `keys`, `menu` o `control`, sin `input`.

### Java {#java}

Con el permiso `java`, un script recibe el [módulo `java`](https://luajava.iroiro.party/api.html) de LuaJava: `java.import`, `java.new`, `java.proxy` y los demás. Puede llamar a cualquier clase de Java de SandFly, con todo el acceso que tiene SandFly, en todas las apps, y ningún otro permiso lo limita. Todo lo que `sf` no ofrece necesita este permiso, como guardar una captura de pantalla en un archivo o compartir un archivo con otra app.

Esto incluye el almacenamiento compartido: una vez que el usuario permitió el acceso a todos los archivos para SandFly, para un script con el permiso `files`, el código Java de todos los scripts con el permiso `java` también puede usarlo. Antes de que el usuario lo permita, SandFly enumera esos scripts. Un script que usa el almacenamiento compartido pide `files`, con o sin `java`, porque SandFly abre la opción de Android solo para ese permiso.

```lua
local Build = java.import('android.os.Build')
sf.speak('This is a ' .. Build.MODEL)
```

Las llamadas al script ocupan su estado de Lua, así que un objeto de Java creado con `java.proxy` y llamado desde otro hilo espera hasta que termina la llamada actual del script. No esperes en el script algo que necesite el hilo principal de SandFly. Después de que el script se descarga, llamar a un método de un objeto creado con `java.proxy` no hace nada y da `nil`, 0 o `false`, así que quita todo lo que el script registró en Android antes de que se descargue, por ejemplo en `onAppLeave`.

En un script que se [carga a pedido](#scripts-loaded-on-demand), cada objeto creado con `java.proxy` mantiene cargado el script hasta que termina la primera llamada a uno de sus métodos, o durante 30 segundos, para hasta 100 objetos a la vez. Un objeto de escucha (listener) que permanece registrado necesita un script sin `onDemand`. Una tabla o una función que se pasa directamente a un método de Java no cuenta, así que usa `java.proxy` para esos casos.

## Reglas {#rules}

Una regla cambia un elemento sin ejecutar código. Las reglas son la forma menos costosa de corregir una app, y siguen funcionando mientras el código del script está ocupado. Las reglas que cambian un elemento necesitan el permiso `speech`; las reglas con acciones necesitan `input`.

```lua
rules = {
  { id = 'send_button', label = 'Send' },
  { match = { className = 'ImageView', parentId = 'toolbar' }, hide = true },
  { id = 'row', group = true, hint = 'Double-tap to open' },
},
```

Una regla nombra su elemento con `id`, con `match` o con los dos:

*   `id` es el id de vista del elemento, en la forma corta (`send_button`) o en la completa (`com.example:id/send_button`).
*   `match` es una [consulta](#queries).

`window` limita una regla a las ventanas cuyo título contiene el texto, sin distinguir mayúsculas de minúsculas, y `activity`, a una actividad cuyo nombre de clase termina con el texto. Una regla con `activity` se aplica mientras todavía no se conoce la actividad, como se describe en [Dónde se ejecuta un script](#where-a-script-runs).

Una regla tiene que establecer al menos uno de estos campos:

| Campo | Valor | Efecto |
|---|---|---|
| `label` | texto | El nombre que SandFly lee para el elemento, en lugar del nombre que da la app. |
| `speak` | texto | Todo lo que SandFly lee para el elemento, en lugar de su nombre, su función y su estado. |
| `hide` | `true` o `'all'` | `true` oculta el elemento: al deslizar se salta. `'all'` también oculta los elementos que contiene. Un elemento oculto sigue en la pantalla, así que un script puede hacer clic en él. |
| `silence` | `true` o `'all'` | `true` hace que SandFly no lea los cambios, las selecciones ni los anuncios del elemento, como las actualizaciones de una barra de progreso. `'all'` también silencia los elementos que contiene, como la barra de reproducción de una fila agrupada. Al enfocar el elemento, SandFly lo sigue leyendo. |
| `role` | texto | La función del elemento, como `'button'`. Una función desconocida es un error que enumera las funciones. |
| `state` | texto | El estado del elemento, como `'Selected'`. |
| `hint` | texto | La sugerencia de uso. |
| `heading` | `true` o `false` | Si el elemento es un encabezado. |
| `group` | `true` | Lee el elemento y todo lo que contiene como un solo elemento. Un elemento con su propia descripción o su propio texto se lee con ellos, sin los textos de los elementos que contiene. |
| `readBefore`, `readAfter` | id o consulta | Mueve el elemento en el orden de lectura justo antes o después de otro elemento. Usa uno, no los dos. |
| `activate` | consulta | El elemento interior que se presiona al presionar dos veces, como la parte de una publicación agrupada que la abre. |
| `liftToActivate` | `true` | Activa el elemento cuando el dedo se levanta de él después de tocarlo, como hace **Levantar para activar**, sin importar el valor de esa opción. |
| `longPressAfter` | número | Para un elemento con `liftToActivate`, una cantidad de milisegundos de 100 a 10,000. Mantener el dedo sobre el elemento durante ese tiempo lo mantiene presionado, y levantar el dedo después ya no hace nada más. Los elementos que no se pueden mantener presionados no cambian. |
| `touchToActivate` | `true` | Activa el elemento presionándolo en la pantalla en lugar de enviarle un clic de accesibilidad, para los controles que ignoran ese clic. Requiere Android 11 o versiones posteriores; en las demás, se hace clic en el elemento como de costumbre. |
| `read` | lista | *Versión 6.* Lo que SandFly lee para el elemento en lugar de lo que lee normalmente, como hasta 12 partes unidas con comas. Consulta más abajo. |
| `actions` | lista | Hasta 10 entradas para agregar al menú Acciones del elemento. Consulta [Acciones en reglas](#actions-in-rules). |
| `buttonActions` | `true` | *Versión 6.* Agrega cada botón del elemento a su menú Acciones cuando se abre el menú, con el nombre de su descripción, de su texto o del primer texto que contiene: hasta 20 botones, hasta 8 niveles hacia abajo. Un botón dentro de otro botón queda para el exterior. Necesita `actions` e `input`. |
| `skipButtons` | lista de textos | *Versión 6.* Hasta 20 textos de botones que `buttonActions` omite: un botón cuyo nombre contiene uno de ellos, sin distinguir mayúsculas de minúsculas. |

Cada parte de `read` es una de estas, con `before` y `fromAbove` opcionales:

*   `{ path = { 2, 1 } }`: el elemento en esos números de hijo, contados desde 1, hacia abajo desde el elemento de la regla, contando solo los elementos que se muestran en el orden de lectura, como los enumera **Elementos que contiene** en **Inspeccionar elemento enfocado**. Hasta 12 números.
*   `{ from = query }`: el primer elemento que encuentra la consulta dentro del elemento. `{ from = {} }` es el texto propio del elemento.
*   `before = 'in reply to'` se lee antes de la parte.
*   `fromAbove = true` toma una parte vacía del más cercano de los 4 elementos de arriba en la misma lista que la tenga, como el remitente de un mensaje de chat.

```lua
{ id = 'message_row', read = {
  { from = 'sender', fromAbove = true },
  { from = 'body' },
  { from = 'time', before = 'sent' },
} }
```

Cuando varias reglas coinciden con un elemento, para cada campo gana la primera regla que lo establece; `group`, `liftToActivate` y `touchToActivate` se aplican si cualquier regla los establece. Las reglas de los scripts de una app van antes que las reglas de los scripts para todas las apps, y luego los scripts siguen el orden que se establece con **Ejecutar antes** y **Ejecutar después** en sus páginas. En un script, las reglas de `sf.rules.add` van antes que las reglas del manifiesto.

Un manifiesto puede tener hasta 500 reglas, 100 de ellas con `match`.

### Acciones en reglas {#actions-in-rules}

```lua
{
  id = 'message_row',
  actions = {
    { title = 'Archive', click = 'archive_button' },
    { title = 'Read time', speak = { textOf = 'timestamp' } },
  },
}
```

Cada acción tiene un `title` y uno de estos campos:

| Campo | Valor | Qué hace |
|---|---|---|
| `click`, `longClick` | id o consulta | Hace clic o un clic largo en el elemento. |
| `touchHold` | id o consulta | *Versión 6.* Mantiene un toque sobre el elemento durante un segundo, que se pasa a la app como pasa presionar dos veces y mantener, para los botones que solo actúan con un toque mantenido, como un botón Me gusta que muestra reacciones. |
| `focus` | id o consulta | Mueve el foco de SandFly al elemento. |
| `scrollForward`, `scrollBackward` | id o consulta | Desplaza el elemento. |
| `speak` | texto, o `{ textOf = item }` | Lee el texto, o el texto de un elemento nombrado con un id o una consulta. `textOf` necesita `screen`. |
| `steps` | lista | *Versión 6.* Hasta 10 pasos que se hacen en orden. Consulta más abajo. |

Todos salvo `speak` necesitan el permiso `actions`. *Versión 5:* `first = true` pone la acción antes de las acciones de la app: `{ title = 'Archive', click = 'archive_button', first = true }`. Si no, las acciones del script van después de ellas.

SandFly busca el elemento dentro del elemento para el que es el menú Acciones, y luego en toda la ventana. Cuando el elemento no puede hacer la acción, como el texto de un botón, la hace el elemento más cercano a su alrededor que sí pueda, hasta 6 niveles hacia arriba. Cuando no se encuentra el elemento, SandFly reproduce un sonido y el registro recibe una advertencia. En una lista en la que cada fila tiene el mismo botón, la búsqueda en toda la ventana encuentra el botón de la primera fila, así que ahí usa el [hook `onActions`](#hooks) y busca desde la fila.

*Versión 6.* Cada paso de `steps` es `{ click = item, where = 'item' }`, o `longClick`, `touchHold`, `focus`, `scrollForward` o `scrollBackward` en lugar de `click`. `item` es una consulta, una lista de hasta 6 consultas que se prueban por turno, o `{}` para el elemento de la propia acción. `where = 'item'`, el valor predeterminado, busca el elemento dentro del elemento de la acción; `where = 'screen'` lo busca en cualquier ventana de app, como una entrada del menú que abrió el paso anterior. SandFly cierra primero su menú Acciones, y cada paso espera su elemento hasta 2 segundos. Cuando no se encuentra uno, SandFly presiona Atrás si ya se ejecutó un paso anterior, y reproduce un sonido.

```lua
{ title = 'Add to queue', steps = {
  { longClick = {} },
  { click = { text = 'Add to queue' }, where = 'screen' },
} }
```

*Versión 8.* Un paso también puede ser `{ command = id }`, que ejecuta un comando de SandFly, como `'QUICK_SETTINGS'` o `'BACK'`, como hace [`sf.commands.run`](#run-sandfly-commands), con los permisos que necesita ese comando. El paso que sigue a un comando espera su elemento hasta 3 segundos, porque el comando puede abrir una ventana, como Configuración rápida. Una acción con un comando que `sf.commands.run` no puede ejecutar, una macro o el menú Acciones no hace nada, y el registro recibe una advertencia.

```lua
{ title = 'Hotspot', steps = {
  { command = 'QUICK_SETTINGS' },
  { click = { contentDescription = 'Hotspot' }, where = 'screen' },
  { command = 'BACK' },
} }
```

### Buscar los detalles de un elemento {#find-the-details-of-an-item}

Para escribir una regla o una consulta, necesitas el id, la clase, la función y los textos del elemento. Estos comandos, del grupo **Configuración para desarrolladores** de **Comandos**, los muestran; asígnalos a un gesto o agrégalos al menú de SandFly:

*   **Inspeccionar elemento enfocado** abre la ventana **Detalles del elemento** para el elemento enfocado. Su sección **Elementos que contiene** enumera los elementos que contiene el elemento en el orden de lectura, cada uno con su nivel (1 para los elementos que están directamente en él), su clase, Se puede tocar y sus textos, para poder distinguir un texto de un botón con el mismo texto. Sus **Propiedades** dan los estados, las acciones, la posición en la lista, los límites, la ventana y la profundidad del elemento.
*   **Copiar detalles del elemento** copia los mismos detalles como texto.
*   **Copiar árbol de la pantalla** copia todos los elementos de la ventana, después de unas líneas con la app, la actividad y el título de la ventana: una línea para cada elemento, en orden, cada elemento antes de los elementos que contiene. Una línea tiene el nivel (0 para el elemento superior de la ventana), la clase, el id, la función, los estados, los textos, las acciones con nombre y las reglas de scripts que se aplican, como `level 5: Button; id: send; clickable, focusable; description: Send`. Un elemento pertenece a la línea más cercana que tiene arriba con un nivel menor.

## Consultas {#queries}

Una consulta busca elementos, en reglas, entradas de navegación y código. Es un id como texto o un registro con cualquiera de estos campos; un elemento tiene que coincidir con todos.

| Campo | Coincide con |
|---|---|
| `id` | El id de vista. Un id corto (`send`) coincide con el final del id completo después de `:id/`; un id con `:` tiene que coincidir exactamente. |
| `text` | El texto del elemento, exactamente. |
| `textContains` | Parte del texto o de la descripción del contenido, sin distinguir mayúsculas de minúsculas. |
| `contentDescription` | La descripción del contenido, exactamente. |
| `className` | El final del nombre de la clase, así que `'Button'` coincide con `android.widget.Button`. |
| `role` | La función que sale de la clase del elemento, como `'button'` o `'check_box'`, tal como la da el campo `role` de un elemento. |
| `clickable` | `true` o `false`. |
| `parentId` | El id de vista del elemento padre, corto o completo. |
| `inside` | Una consulta con la que tiene que coincidir uno de los elementos que rodean al elemento: su padre, el padre de su padre, y así sucesivamente. `{ className = 'Button', inside = { textContains = 'play video' } }` coincide con todos los botones de la fila de un video, y no con la fila misma. `inside` no puede contener `inside` ni `has`. *Versión 2:* una lista de hasta 4 consultas, con cada una de las cuales tiene que coincidir uno de los elementos que lo rodean. `{ clickable = true, inside = { { clickable = true }, { id = 'results' } } }` coincide con todos los elementos en los que se puede hacer clic que están dentro de otro de la lista `results`, y no con las filas de la lista. |
| `has` | Una consulta con la que tiene que coincidir uno de los elementos que contiene el elemento, hasta 6 niveles hacia abajo y 60 elementos, primero los más cercanos. `{ parentId = 'results', has = { textContains = 'Subscribe to' } }` coincide con una fila de una lista que contiene un botón Subscribe. `has` no puede contener `has` ni `inside`. *Versión 6:* `hasDepth`, de 1 a 6, limita cuántos niveles hacia abajo busca: con 1, solo los elementos que están directamente en él, para que coincida una fila de una lista y no la tarjeta que contiene la lista. |
| `checkable`, `checked`, `longClickable`, `focusable`, `focused`, `selected`, `enabled`, `editable`, `scrollable`, `visible`, `heading`, `password` | *Versión 2.* `true` o `false`. `{ className = 'CheckBox', checked = false }` coincide con las casillas de verificación sin marcar. |
| `hint`, `stateDescription` | *Versión 6.* La sugerencia o el estado, exactamente. |
| `contains` | *Versión 6.* Parte del texto, la descripción del contenido, la sugerencia, el estado o la información sobre herramientas, sin distinguir mayúsculas de minúsculas, como coincide **Cualquier texto** en una prueba de macro. Con `field`, parte de ese único texto. |
| `matches` | *Versión 6.* Una expresión regular que se encuentra en el texto, la descripción del contenido, la sugerencia, el estado o la información sobre herramientas, sin distinguir mayúsculas de minúsculas, como hace la casilla **Expresión regular** en una prueba de macro. Con `field`, en ese único texto. `{ matches = '^new post$', field = 'contentDescription' }` coincide con un elemento cuya descripción es exactamente "New post". Los grupos repetidos no pueden contener repeticiones ni `\|`, y solo se revisan los primeros 1,000 caracteres de un texto. |
| `field` | *Versión 6.* El único texto en el que buscan `contains` y `matches`, como **Buscar en** en una prueba de macro: `'text'`, `'contentDescription'` (o `'description'`), `'hint'`, `'stateDescription'` (o `'state'`), `'tooltip'` o `'id'`. Un id coincide con y sin su paquete, así que `'^send$'` coincide con `com.example:id/send`. |
| `kind` | *Versión 6.* Un tipo de elemento de macro, o una lista de tipos que el elemento tiene que cumplir todos: `'clickable'`, `'longClickable'`, `'editable'`, `'scrollable'`, `'adjustable'`, `'checkable'`, `'checked'`, `'selected'`, `'heading'` o `'enabled'`. Coinciden igual que en una prueba de macro: `'clickable'` y `'longClickable'` tienen en cuenta un elemento en el que se puede hacer clic hasta 6 niveles más arriba, porque el texto de un botón suele ser un elemento dentro de él; `'scrollable'` tiene en cuenta un elemento con una acción de desplazamiento, y `'adjustable'`, un control deslizante o una barra de progreso. `{ contains = 'new post', field = 'description', kind = 'clickable' }` es la prueba de macro Elemento en pantalla: new post (Descripción), Se puede tocar. |

Los campos de texto coinciden con el texto del elemento sin recortar los espacios, excepto `contains` y `matches`, que sí los recortan. Una consulta en un manifiesto necesita al menos un campo. Las consultas en el código se revisan cuando se usan; un `kind` o un `field` desconocido, o una expresión regular que SandFly no puede usar, genera un error.

## Elementos {#items}

Los hooks, los comandos, las acciones y `sf.screen` dan elementos. Un elemento es una instantánea: sus campos no cambian cuando cambia la pantalla. Llama a `item:refresh()` para obtener una nueva. Un campo que el elemento no tiene es `nil`.

*Versión 10.* Los elementos que reciben `onFocus`, `onActions` y los controles de lectura con acciones obtienen cada campo de SandFly la primera vez que el script lo usa, así que un campo que se usa por primera vez después de `item:refresh()`, o después de que otra llamada diera el mismo elemento, tiene el valor más reciente. `rawget` y `next` en un elemento así solo dan los campos que se usaron hasta ese momento; `pairs` y `json.encode` los dan todos. SandFly conserva los últimos 500 elementos que le dio a un script; un campo que se usa por primera vez después de que se descartó el elemento es `nil`.

| Campo | Valor |
|---|---|
| `text`, `contentDescription`, `hint`, `stateDescription` | Texto. El texto de un campo de contraseña es `nil` sin el permiso `passwords`. |
| `id` | El id de vista completo, como `com.example:id/send`. |
| `className`, `packageName` | Texto. |
| `role` | La función que sale de la clase del elemento, como `'button'`, `'edit_text'` o `'none'`. |
| `windowId`, `childCount` | Números. |
| `bounds` | `{ left, top, right, bottom }`, en píxeles de pantalla. |
| `selectionStart`, `selectionEnd` | La selección en un campo de edición, contada desde 0, o -1. |
| `checkable`, `checked`, `clickable`, `longClickable`, `focusable`, `focused`, `accessibilityFocused`, `selected`, `enabled`, `editable`, `password`, `scrollable`, `visible`, `heading` | `true` o `false`. `focused` es el foco de entrada; `accessibilityFocused` es el foco de SandFly. |
| `actions` | Una lista de `{ id, label }`: las acciones del elemento que tienen una etiqueta o un nombre en `item:perform`. |
| `roleDescription` | *Versión 2.* La función que nombra la propia app, como `"tab"` en una página web. |
| `error` | *Versión 2.* El texto de error de un campo. |
| `tooltip`, `paneTitle`, `containerTitle` | *Versión 2.* Texto. |
| `uniqueId` | *Versión 2.* Un id que no cambia mientras existe el elemento, en Android 13 y versiones posteriores. |
| `multiLine`, `dismissable`, `contentInvalid`, `textSelectable`, `importantForAccessibility`, `screenReaderFocusable` | *Versión 2.* `true` o `false`. |
| `maxTextLength`, `inputType`, `drawingOrder` | *Versión 2.* Números. |
| `liveRegion` | *Versión 2.* `'polite'`, `'assertive'` o `nil`. |
| `range` | *Versión 2.* Para controles deslizantes y barras de progreso: `{ min, max, current, type }`, donde `type` es `'integer'`, `'float'`, `'percent'` o `'indeterminate'`. |
| `collection` | *Versión 2.* Para listas, cuadrículas y tablas: `{ rows, columns, hierarchical }`. |
| `collectionItem` | *Versión 2.* Para filas y celdas: `{ row, column, rowSpan, columnSpan, heading, rowTitle, columnTitle }`. `row` y `column` cuentan desde 1. |

`a == b` es verdadero cuando dos instantáneas son el mismo elemento. `tostring(item)` da su texto, su descripción, su id o su clase, lo primero que tenga.

### Leer alrededor de un elemento {#reading-around-an-item}

Estos necesitan el permiso `screen`.

*   `item:parent()` da el elemento padre, o `nil`.
*   `item:children()` da una lista de los elementos que están directamente en él. `item:child(index)` da uno, desde 1.
*   `item:find(query)` da el primer elemento que coincide con la [consulta](#queries), buscando en el propio elemento y en todo lo que contiene, o `nil`. `item:findAll(query, limit)` da una lista de hasta `limit` elementos, 50 si se omite, como máximo 200.
*   `item:refresh()` da una instantánea nueva, o `nil` si el elemento ya no está.
*   `item:labeledBy()` e `item:labelFor()` *Versión 2* dan el elemento que etiqueta a este, o al que este etiqueta, o `nil`.
*   `item:recognizeText()` *Versión 2* [reconoce el texto](#recognizing-text) de la parte de la pantalla que ocupa el elemento.

### Actuar sobre un elemento {#acting-on-an-item}

Estos necesitan el permiso `actions`. [Esperan](#waiting) el resultado y dan `true` o `false`; donde el script no puede esperar, como en un hook de voz, igual actúan y dan `nil`.

*   `item:click()`, `item:longClick()`, `item:scrollForward()` e `item:scrollBackward()` hacen la acción.
*   `item:showOnScreen()`, `item:expand()`, `item:collapse()` e `item:dismiss()` *Versión 2* hacen la acción.
*   `item:focus()` mueve el foco de SandFly al elemento.
*   `item:setText(text)` reemplaza el texto de un campo de edición.
*   `item:setSelection(start, end)` *Versión 2* selecciona texto en un campo de edición, o mueve el cursor cuando se omite `end`. Las posiciones cuentan desde 0.
*   `item:moveCursor(unit, direction, extend)` *Versión 2* mueve el cursor por `'character'` (el valor predeterminado), `'word'`, `'line'`, `'paragraph'` o `'page'`. `direction` es `'next'` (el valor predeterminado) o `'previous'`; `extend = true` selecciona el texto por el que pasa.
*   `item:setProgress(value)` *Versión 2* pone un control deslizante en un número entre `range.min` y `range.max`.
*   `item:scrollTo(row, column)` *Versión 2* desplaza una lista o una cuadrícula hasta una fila y una columna, contadas desde 1.
*   `item:nextHtmlElement(element, direction)` *Versión 2* se mueve en el contenido web al elemento siguiente o anterior de un tipo, como `'HEADING'`, `'LINK'`, `'BUTTON'`, `'LANDMARK'` o `'TABLE'`.
*   `item:tap()`, `item:doubleTap()` e `item:longPress(ms)` *Versión 2* tocan el centro del elemento en la pantalla, como lo haría un dedo, para los elementos que no tienen acción de clic. `ms` es 1,000 si se omite. Funcionan como [`sf.touch`](#touch-and-keys), y generan un error para un elemento que no tiene un lugar en la pantalla.
*   `item:perform(action, args)` hace una acción por su nombre, por la etiqueta de una acción personalizada (sin distinguir mayúsculas de minúsculas) o por su número:
    *   Sin `args`: `click`, `longClick`, `scrollForward`, `scrollBackward`, `expand`, `collapse`, `dismiss`, `copy`, `cut`, `paste` y `select`. La *Versión 2* agrega `clearSelection`, `focusInput`, `clearFocus`, `showOnScreen`, `scrollUp`, `scrollDown`, `scrollLeft`, `scrollRight`, `pageUp`, `pageDown`, `pageLeft`, `pageRight`, `contextClick`, `imeEnter`, `pressAndHold`, `showTooltip`, `hideTooltip` y `showTextSuggestions`.
    *   *Versión 2*, con `args`: `setText` (`text`), `setSelection` (`start`, `end`), `setProgress` (`value`), `scrollToPosition` (`row`, `column`, desde 1), `nextAtGranularity` y `previousAtGranularity` (`unit`, `extend`), y `nextHtmlElement` y `previousHtmlElement` (`element`).

```lua
local field = sf.screen.find({ className = 'EditText', editable = true })
if field then
  field:setText('Hello')
  field:perform('imeEnter')
end
```

SandFly conserva los 500 elementos que usó por último un script. Usar uno más antiguo genera el error "That item is no longer available".

## Esperar {#waiting}

Algunas llamadas esperan una respuesta: los diálogos, `sf.fetch`, `sf.sleep`, las acciones de los elementos, los toques y las teclas, `sf.commands.run`, `sf.screen.waitFor`, el reconocimiento de texto, `sf.translate`, `sf.speech.last`, `sf.widgets.text`, `sf.device.set`, `sf.system.openApp`, las acciones del sistema, `sf.playSound` y `sf.speak` con `wait`.

Un script solo espera donde SandFly lo ejecuta como una tarea: el archivo principal, los hooks distintos de los cuatro hooks de voz, el propio `onActions`, los comandos, las acciones, los temporizadores, los callbacks de los diálogos y las funciones que se le dan a `sf.run`. Mientras una tarea espera, se ejecutan otras tareas del script. Las corrutinas que crea el script también pueden esperar, dentro de una tarea.

```lua
sf.onCommand('delete', function()
  if sf.ui.confirm('Delete the message?') then
    sf.screen.click('delete_button')
  end
end)
```

Donde el script no puede esperar, como en `onFocus`, que tiene que responder de inmediato:

*   Las acciones de los elementos, los toques, las teclas, `sf.commands.run`, `sf.device.set`, `sf.system.openApp`, las acciones del sistema y `sf.playSound` igual actúan, y dan `nil`.
*   Las demás llamadas que esperan generan el error "This waits for an answer, so call it from an event handler, a command, a timer or sf.run".

Inicia una tarea con `sf.run(function() ... end)` para hacer algo que espere.

## Hooks {#hooks}

Cada hook acepta una función y devuelve una función que vuelve a quitarla. Un script puede agregar varias funciones a un mismo hook.

```lua
local stop = sf.onAppEnter(function(app) print(app.package) end)
stop() -- removes it
```

| Hook | Se llama | Argumentos | Permiso |
|---|---|---|---|
| `sf.onFocus` | Antes de que SandFly lea un elemento enfocado. *Versión 10:* solo para los elementos que acepta un [filtro](#filters-on-items), si se le da uno. | El elemento y el texto que va a leer SandFly. | `screen` |
| `sf.onSpeech` | Antes de que SandFly lea cualquier cosa. | El texto. | `speech` |
| `sf.onNotification` | Antes de que SandFly lea una notificación o un aviso (toast) de cualquier app. | `{ package, toast, title, text, category }` y el texto. `toast` es `true` para un aviso. | `notifications` |
| `sf.onAnnouncement` | Antes de que SandFly lea un anuncio de una app en la que se ejecuta el script. | `{ package, text }` y el texto. | `screen` |
| `sf.onAppEnter`, `sf.onAppLeave` | Cuando el script se carga o se descarga y, en un script para todas las apps, cuando cambia la app en primer plano. | `{ package, activity, window, meta }`, como lo da `sf.app()` sin `label`. | `screen` para los scripts para todas las apps |
| `sf.onWindowChange` | Cuando se abre o cambia una ventana. | `{ package, activity, window, meta }`. | `screen` para los scripts para todas las apps |
| `sf.onTextChange` | Cuando cambia el texto de un campo de edición. | `{ package, node, text, before, from, added, removed, password }`. `before` es el texto antes del cambio; `from` es dónde cambió, desde 0. | `screen` |
| `sf.onContentChange` | 200 milisegundos después de que cambia una parte de la pantalla, una vez por cada app. | `{ package, node, changeTypes }`. | `screen` |
| `sf.onScroll` | *Versión 2.* 150 milisegundos después de que se desplaza una lista o una página, para el último desplazamiento. | `{ package, node, from, to, count, scrollX, scrollY, deltaX, deltaY }`. `from` y `to` son el primer y el último elemento que se muestran, contados desde 1, y `count`, la cantidad de elementos, cuando la app los da. | `screen` |
| `sf.onSelectionChange` | *Versión 2.* Cuando el cursor se mueve o cambia la selección en un texto. | `{ package, node, text, start, end, length, password }`. | `screen` |
| `sf.onClick`, `sf.onLongClick` | *Versión 2.* Cuando se hace clic o un clic largo en un elemento, lo haga quien lo haga. | `{ package, node }`. | `screen` |
| `sf.onInputFocus` | *Versión 2.* Cuando un elemento recibe el foco de entrada, como un campo de edición en el que escribe el teclado. | `{ package, node }`. | `screen` |
| `sf.onEvent` | Para cada evento de accesibilidad de todas las apps. | `{ type, package, className, text, contentDescription, beforeText, password, windowId, time }`, con `changeTypes` para los cambios de contenido y de ventana, y `notification` (como lo recibe `onNotification`) para las notificaciones. `type` es el tipo de evento en camel case con minúscula inicial, como `'viewClicked'` o `'windowStateChanged'`. | `events` |
| `sf.onSettingChange` | Cuando cambia una de las opciones del script, la cambie el usuario o `sf.settings.set`. | La clave y el valor nuevo. | ninguno |
| `sf.onButton` | Cuando el usuario presiona una opción de tipo botón del script. | La clave. | ninguno |
| `sf.onAudioDevice` | *Versión 9.* Unos 1.5 segundos después de que se conecta o se desconecta una salida de audio, como unos auriculares Bluetooth o con cable. No cuentan las salidas conectadas cuando SandFly se inicia, ni una que se desconecta y se vuelve a conectar dentro de ese tiempo. | `{ name, type, connected }`. `type` es `'bluetooth'`, que incluye los audífonos, o `'wired'`, que incluye el audio USB. `connected` es `false` cuando se desconectó. | ninguno |
| `sf.onActions` | Cuando SandFly arma el menú Acciones de un elemento. *Versión 10:* solo para los elementos que acepta un [filtro](#filters-on-items), si se le da uno. | El elemento. Devuelve una lista de `{ title, run }`. | `input` |

`node` es el elemento del que vino el evento, o `nil`. El texto de un campo de contraseña es `nil` sin el permiso `passwords`. Los hooks con `node` reciben eventos solo de las apps en las que se ejecuta el script. Los eventos del propio SandFly nunca llegan a los scripts. SandFly descarta eventos de `onEvent` mientras hay 100 esperando al script.

`onAppEnter` también se ejecuta cuando se carga un script, con la app en primer plano, y `onAppLeave`, cuando se descarga un script con `apps`. En ese caso, `onAppLeave` tiene 250 milisegundos.

`sf.onActions` responde de inmediato y no puede esperar. Cada función `run` se llama con el elemento, como una tarea, así que puede esperar. Las acciones van después de las acciones de la app; *Versión 5:* `first = true` pone una antes de ellas. Para poner todas las acciones de un script antes de las de la app, ponle `first = true` a cada una. El orden es el mismo en el menú Acciones y en el control de lectura **Acciones**. La respuesta tiene que llegar en 50 milisegundos o el menú se abre sin las acciones del script. Para que una lista larga no vaya a Acciones, usa un [control de lectura con acciones](#reading-controls-with-actions).

```lua
-- Needs screen, actions and input.
sf.onActions(function(row)
  local reply = row:find('reply_button')
  if reply then
    return { { title = 'Reply', first = true, run = function() reply:click() end } }
  end
end)
```

### Filtros de elementos {#filters-on-items}

*Versión 10.* `sf.onFocus` y `sf.onActions` aceptan un filtro antes de la función: `sf.onFocus(filter, fn)`. La función solo se llama para los elementos cuyo id acepta el filtro, y SandFly no llama al script para un elemento que no acepta ninguna de las funciones del hook. Sin un filtro, la función se llama para cada elemento, y SandFly llama al script para cada elemento.

| Clave | Valor | Acepta un elemento |
|---|---|---|
| `id` | texto, o una lista de textos | cuyo id es uno de ellos. Un id sin dos puntos se compara con la parte que sigue a `:id/`, como en las reglas. |
| `idContains` | texto, o una lista de textos | cuyo id contiene uno de ellos, distinguiendo mayúsculas de minúsculas. |

Un filtro necesita `id`, `idContains` o los dos, cada uno con hasta 100 textos. No se acepta un elemento sin id, ni ningún elemento sin el permiso `screen`.

```lua
sf.onFocus({ id = 'timestamp' }, function(item, text)
  return { before = 'Sent' }
end)
```

### Hooks de voz {#speech-hooks}

`onFocus`, `onSpeech`, `onNotification` y `onAnnouncement` pueden cambiar lo que lee SandFly. Devuelve:

*   Texto, o `{ speak = text }`, para que lea eso en su lugar.
*   `{ before = text, after = text }` para agregar algo a lo que se lee, unido con espacios.
*   `false` o `{ silent = true }` para que no lea nada.
*   Nada, para no cambiarlo.

```lua
sf.onFocus(function(item, text)
  if item.id and item.id:find(':id/timestamp$') then
    return { before = 'Sent' }
  end
end)
```

Cambiar la voz necesita el permiso `speech`. Cuando varias funciones o scripts cambian la misma lectura, cada uno recibe el texto que dejó el anterior: primero los scripts de una app, y luego en el orden que se establece con **Ejecutar antes** y **Ejecutar después**.

SandFly espera 30 milisegundos por todos los hooks de voz juntos y después lee sin ellos, así que haz que sean rápidos. No pueden [esperar](#waiting). Se ejecutan antes que el resto del trabajo en cola de los scripts, pero no pueden interrumpir el código Lua que ya se está ejecutando: si un script está a mitad de algo más largo, como un comando, SandFly no espera nada. [`sf.text.edit`](#text) aplica las ediciones de los cambios de voz del generador de scripts.

## Comandos {#commands}

Un comando es algo que ejecuta el usuario: con un gesto, unas teclas, el menú de SandFly, un control de lectura o una asignación en **Comandos**. Declara cada comando en el manifiesto y luego contrólalo en el código:

```lua
commands = {
  { id = 'unread', title = 'Next unread', gesture = 'swipeUpThenRight', keys = 'sf+u' },
  { id = 'summary', title = 'Read summary', menu = true },
  { id = 'messages', title = 'Messages', control = true },
  { id = 'search', title = 'Search' },
},
```

| Campo | Significado |
|---|---|
| `id` | Obligatorio. Letras, dígitos, `.`, `-` y `_`, hasta 64 caracteres, único en el script. |
| `title` | Obligatorio. El nombre que ve el usuario en **Comandos**, en el menú de SandFly y en los controles de lectura. |
| `gesture` | Un nombre de gesto o una lista de nombres. Los nombres están en [Gestos](#gestures). |
| `keys` | Teclas, o una lista de ellas. Consulta [Teclas](#keys). |
| `menu` | `true` agrega el comando al menú de SandFly. |
| `control` | `true` lo agrega a los controles de lectura. Deslizar hacia arriba o hacia abajo con el control seleccionado ejecuta el comando con `direction` en `'previous'` o `'next'`. |
| `overKeyboard` | *Versión 7.* `true` permite que el comando se ejecute desde una asignación en **Comandos** mientras se muestra el teclado braille en pantalla, y que sus toques lleguen a la app que está debajo del teclado. Consulta [Sobre el teclado braille](#over-the-braille-keyboard). |

Un comando con `gesture`, `keys`, `menu` o `control` necesita el permiso `input`. *Versión 6:* un comando que solo tiene `id` y `title` no necesita ningún permiso; antes, todos los comandos necesitaban `input`. Un script que hace una tarea cuando se ejecuta su comando, como encender la linterna, enumera solo los permisos de esa tarea. Un manifiesto puede tener hasta 50 comandos.

`sf.onCommand(id, fn)` controla un comando y devuelve una función que quita el controlador. Genera un error para un id que el manifiesto no declara. Un comando no hace nada hasta que tiene un controlador.

```lua
sf.onCommand('unread', function(event)
  -- event.id, event.via, event.direction, event.node
end)
```

La función recibe un registro:

*   `id`: el id del comando.
*   `via`: `'gesture'`, `'keys'`, `'menu'`, `'control'` o `'command'` para una asignación en **Comandos**.
*   `direction`: `'next'` o `'previous'` para un control de lectura; si no, `nil`.
*   `node`: el elemento enfocado o, para el menú de SandFly, el elemento sobre el que se abrió. `nil` sin el permiso `screen`.

Devuelve `false`, antes de esperar cualquier cosa, para que SandFly haga lo que hacen el gesto o las teclas sin el script.

Mientras un script se ejecuta, sus teclas van antes que las de SandFly. Sus gestos van antes que los de SandFly en el orden que el usuario establece en **Gestos** > **Orden de los gestos**: de forma predeterminada, después del perfil de gestos en uso y antes de **Gestos en elementos**, **Gestos en apps** y la pantalla **Gestos**. El gesto asignado a **Activar o desactivar todos los scripts** nunca va a los scripts. Cuando dos scripts toman el mismo gesto o las mismas teclas, primero van los scripts de una app, y luego el orden que se establece con **Ejecutar antes** y **Ejecutar después** en las páginas de los scripts. El usuario puede desactivar cada gesto y cada tecla en la página del script, o asignar otros ahí.

*Versión 4.* Cada comando de un script que está activado aparece en **Comandos** > **Scripts**, con el nombre del script y el título del comando, como **Hello: Say hello**. Desde ahí el usuario lo asigna a un gesto, una combinación de teclas, el menú de SandFly, un menú personalizado, un control de lectura personalizado o los gestos de una app, como con los comandos de SandFly; en ese caso, `event.via` es `'command'`. Estas asignaciones no se muestran en la página del script.

Si un comando se ejecuta mientras su script está desactivado, en una app en la que el script no se ejecuta o en una pantalla de SandFly, SandFly dice "El script no se está ejecutando en esta pantalla".

### Sobre el teclado braille {#over-the-braille-keyboard}

*Versión 7.* Mientras se muestra el teclado braille en pantalla, la entrada braille en pantalla (braille screen input) o el teclado de escritura a mano, un comando asignado en **Comandos** no se ejecuta, y SandFly solo reproduce un sonido, porque una ventana que se abriera sobre el teclado lo taparía. Con `overKeyboard = true`, el comando se ejecuta sobre el teclado braille en pantalla; sobre la entrada braille en pantalla y la escritura a mano sigue sin ejecutarse. Úsalo solo para comandos que no abren ningún diálogo, como presionar un botón. El `gesture` y las `keys` del manifiesto no se retienen de esta forma, con o sin `overKeyboard`.

Un toque de un comando con `overKeyboard`, de `sf.touch` o de `item:tap()`, pasa a través del teclado braille a la app que está debajo, en lugar de escribir un punto, hasta que termina el toque. Solo pasan los toques que hace el propio controlador del comando, también después de que [espera](#waiting); los toques de los hooks, las reglas, los temporizadores y las tareas de `sf.run` que inicia escriben puntos, igual que los toques de otros comandos.

### Teclas {#keys}

Las teclas son una combinación, o dos seguidas separadas por una coma. Una combinación son modificadores y una tecla unidos con `+`:

*   `sf` es el modificador de SandFly. *Versión 2:* las teclas pueden no llevarlo.
*   Los modificadores son `shift`, `ctrl` (o `control`), `alt` y `meta` (o `search`).
*   La tecla es una letra, un dígito o un símbolo (`.` `/` `;` `'` `-` `=` `[` `]` `\` `` ` ``), un nombre de tecla de Android sin `KEYCODE_`, como `space`, `enter`, `tab` o `f5`, o uno de estos: `up`, `down`, `left`, `right`, `backspace`, `delete`, `esc`, `home`, `end`, `pageup`, `pagedown` y `return`.

Ejemplos: `'sf+shift+n'`, `'sf+t, s'`, `'k'`, `'shift+n'`, `'space'`, `'t, s'`. Solo la primera combinación puede tener `sf`. Después de las primeras teclas de dos, SandFly reproduce un sonido y espera 3 segundos la segunda; una segunda tecla que no tiene ningún comando reproduce otro sonido.

*Versión 2.* Las teclas sin `sf` no se aplican mientras un campo de edición tiene el foco de entrada. Para ellas, SandFly espera el comando hasta 30 milisegundos. Si devuelve `false` en ese tiempo, antes de esperar cualquier cosa, las teclas van a la app. Si no, no van, y devolver `false` más tarde no hace nada. Mantener presionadas las teclas vuelve a ejecutar el comando con cada repetición de la tecla. La navegación con las teclas de flecha, mientras está activada, toma las teclas de flecha antes que los scripts.

### Asignar gestos y teclas desde el código {#assign-gestures-and-keys-from-code}

`sf.bind(command, assignment)` agrega un gesto o unas teclas a un comando declarado, y `sf.unbind(command, assignment)` quita uno. `assignment` es `{ gesture = name }` o `{ keys = keys }`. El cambio se conserva y se muestra en la página del script. Necesitan el permiso `input`, y generan un error en un script que se carga a pedido, para un comando no declarado y para un gesto o unas teclas desconocidos.

```lua
sf.bind('unread', { gesture = 'twoFingerSwipeUpThenRight' })
```

## Navegación {#navigation}

```lua
navigation = {
  { title = 'Unread messages', match = { className = 'UnreadRow' } },
  { title = 'Headlines', id = 'headline' },
},
```

Cada entrada se convierte en un control de lectura con su `title`. Deslizar hacia arriba o hacia abajo con ese control seleccionado mueve el foco de SandFly al elemento siguiente o anterior que se muestra en la ventana y que coincide con `id`, con `match` o con los dos, y reproduce un sonido cuando no hay ninguno. La navegación necesita el permiso `input`. Un manifiesto puede tener hasta 20 entradas.

## Controles de lectura con acciones {#reading-controls-with-actions}

*Versión 8.* Un control de lectura con acciones funciona como el control de lectura **Acciones**, con acciones que el script da para el elemento enfocado. Usa uno para mantener separados grupos de acciones, como los controles de reproducción de un mensaje de voz, en lugar de agregarlas todas a Acciones. Declara cada control en el manifiesto y luego da sus acciones en el código:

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

| Campo | Significado |
|---|---|
| `id` | Obligatorio. Letras, dígitos, `.`, `-` y `_`, hasta 64 caracteres, único en el manifiesto. |
| `title` | Obligatorio. El nombre del control de lectura. |

**`sf.onReadingControl(id, fn)`** da las acciones del control `id`, que el manifiesto tiene que declarar. `fn` recibe el elemento enfocado y devuelve una lista de `{ title, run }`, como [`sf.onActions`](#hooks), o `nil`. Una llamada posterior para el mismo `id` reemplaza la función; la función que se devuelve la quita.

*   El control está en los controles de lectura solo mientras se ejecuta el script, y solo cuando el elemento enfocado tiene acciones en él: `fn` devuelve al menos una. Si no hay nada enfocado, no está.
*   Con el control seleccionado, deslizar hacia abajo o hacia arriba lee la acción siguiente o anterior, y presionar dos veces ejecuta la última acción que se leyó. Antes de un deslizamiento, y después de que se mueve el foco, presionar dos veces activa el elemento.
*   `fn` responde de inmediato, no puede esperar y tiene que responder en 50 milisegundos, que los controles de lectura de todos los scripts comparten para un gesto; si no, el control no se ofrece para ese elemento. SandFly conserva su respuesta para un elemento durante 1 segundo, y más tiempo mientras los 50 milisegundos están agotados. Cada función `run` se llama con el elemento, como una tarea, así que puede esperar.
*   El usuario puede desactivar cada control y moverlo en **Controles de lectura**, donde aparece en **Scripts** como "Nombre del script: título". Por lo demás, sigue a los controles de lectura de SandFly y a los controles de lectura personalizados.

Los controles de lectura con acciones necesitan el permiso `input`. Un manifiesto puede tener hasta 20. Requieren Android 11 o versiones posteriores.

## Voz, sonido y vibración {#speech-sound-and-vibration}

**`sf.speak(text, options)`** lee `text` en voz alta. `options` es un registro con cualquiera de estos campos:

*   `interrupt` (booleano, `false` de forma predeterminada): primero detiene lo que SandFly está leyendo. Si no, el texto se pone en cola.
*   `rate` y `pitch` (números de 0.25 a 4, 1 de forma predeterminada): multiplican la velocidad y el tono de voz que estableció el usuario.
*   `language` (texto): una etiqueta de idioma, como `'de'`, para el texto.
*   `wait` (booleano): [espera](#waiting) hasta que se lee el texto y da `true`, o `false` si se interrumpió, se silenció o no se leyó en 2 minutos.

El texto se lee mientras se reproduce contenido multimedia, durante las llamadas, mientras otra app graba con el micrófono y durante el dictado, y no se lee mientras la voz de SandFly está silenciada. Necesita `speech`.

```lua
-- In a command: wait for Done to be said, then play a sound.
sf.speak('Downloading', { interrupt = true })
if sf.speak('Done', { wait = true }) then sf.playSound('end') end
```

**`sf.message(text, options)`** *Versión 2* lee el texto y lo muestra en una pantalla braille conectada. `interrupt` es `true` si se omite. Necesita `speech`.

**`sf.speech.stop()`** *Versión 2* detiene lo que SandFly está leyendo. Necesita `speech`.

**`sf.speech.isSpeaking()`** *Versión 2* indica si SandFly está leyendo.

**`sf.speech.last()`** *Versión 2* [espera](#waiting) y da el texto de lo último que leyó SandFly, o `nil`. Necesita `screen`.

**`sf.braille.show(text)`** *Versión 2* muestra texto en una pantalla braille conectada durante un rato, como SandFly muestra los anuncios, hasta 1,000 caracteres. Necesita `speech`.

**`sf.playSound(name)`** reproduce un sonido de SandFly o un archivo de sonido del paquete del script, como `'sounds/chime.wav'`. Los sonidos de SandFly son `focus`, `actionable`, `click`, `longClick`, `scroll`, `listEnter`, `listExit`, `end`, `enter`, `typo` y `beep`. En una tarea, indica si se reprodujo el sonido; para un archivo, espera hasta que termina de reproducirse.

**`sf.playTone(frequency, ms, options)`** reproduce un tono sinusoidal. `frequency` está en hercios, 440 si se omite; `ms` es 100 si se omite; `options.volume` va de 0 a 1, 0.5 si se omite.

**`sf.playAudio(samples, options)`** reproduce una lista de muestras de -1 a 1, de hasta 10 segundos. `options.sampleRate` va de 8,000 a 48,000, 22,050 si se omite; `options.volume` va de 0 a 1, 1 si se omite.

**`sf.vibrate(pattern)`** vibra durante una cantidad de milisegundos, 50 si se omite, o según una lista de hasta 20 números que alternan vibración y pausa, empezando por la vibración. Cada uno tiene como máximo 2,000 milisegundos, y todos juntos como máximo 5,000.

Los sonidos, los tonos y la vibración no necesitan ningún permiso. Siguen **Respuesta de sonido** y **Vibración** de la configuración de SandFly, y no se reproducen mientras SandFly está en pausa o silenciado. Un script puede reproducir 4 archivos de sonido, tonos y muestras a la vez; los demás se omiten.

**`sf.feedback.mute(what, ms)`** *Versión 6* silencia la voz, los sonidos o la vibración de SandFly durante `ms` milisegundos, como máximo 10,000. `what` es un registro con `speech`, `sounds` y `vibration`, cada uno en `true` para silenciarlo; al menos uno tiene que ser `true`. La lectura en curso se detiene, y lo que SandFly leería, reproduciría o vibraría mientras está silenciado se descarta, no se pone en cola, incluidos `sf.speak` y los sonidos del script. Da un identificador (handle) cuyo `release()` termina el silencio. Necesita `speech`.

**`sf.feedback.unmute()`** *Versión 6* termina un silencio que inició el script.

Un silencio también termina cuando el script se descarga o genera un error, cuando la app en la que empezó sale de la pantalla, y cuando el usuario toca la pantalla, hace un gesto o presiona una tecla; los toques y las teclas del script no lo terminan. Un silencio nuevo, de este script o de otro, reemplaza al anterior. Los scripts no pueden silenciar SandFly en las pantallas de SandFly.

```lua
-- In a command: silence SandFly while the script pages through a list.
local list = sf.screen.find({ scrollable = true })
if list then
  local mute = sf.feedback.mute({ speech = true, sounds = true }, 3000)
  for _ = 1, 5 do list:scrollForward() end
  mute.release()
end
```

## Pantalla {#screen}

Estas funciones necesitan el permiso `screen`. Buscan en la ventana activa y generan un error mientras una pantalla de SandFly está en primer plano.

**`sf.screen.focused()`** da el elemento que tiene el foco de SandFly, o `nil`.

**`sf.screen.inputFocused()`** *Versión 2* da el elemento que tiene el foco de entrada, como el campo de edición en el que escribe el teclado, o `nil`.

**`sf.screen.root()`** da el elemento superior de la ventana activa, o `nil`.

**`sf.screen.find(query)`** da el primer elemento de la ventana activa que coincide con la [consulta](#queries), o `nil`. **`sf.screen.findAll(query, limit)`** da una lista de hasta `limit` elementos, 50 si se omite, como máximo 200. Una búsqueda recorre los elementos en orden, cada uno antes de los elementos que contiene, revisa hasta 3,000 elementos y se detiene cuando la llamada se queda sin [tiempo](#limits).

**`sf.screen.at(x, y)`** *Versión 2* da el elemento más interior que se muestra en un punto de la pantalla, en píxeles, en la ventana superior de ese punto.

**`sf.screen.windows()`** *Versión 2* da una lista de las ventanas en la pantalla, primero la superior. Cada una es `{ id, type, title, layer, active, focused, bounds, root }`. `type` es `'application'`, `'inputMethod'`, `'system'`, `'accessibilityOverlay'`, `'splitScreenDivider'` o `'magnificationOverlay'`, y `root` es el elemento superior de la ventana. `window.root:find(query)` busca en una ventana que no está activa, como el teclado. Las ventanas de SandFly, como el menú de SandFly, no aparecen en la lista.

**`sf.screen.waitFor(query, timeout, interval)`** *Versión 2* [espera](#waiting) hasta que hay en la ventana activa un elemento que coincide con la consulta y lo da, o da `nil` después de `timeout` milisegundos: 5,000 si se omite, como máximo 60,000. Busca cada `interval` milisegundos: 250 si se omite, como mínimo 100.

**`sf.screen.click(query)`** *Versión 2* busca un elemento, o recibe uno, y hace clic en él, o lo presiona si no tiene acción de clic. Indica si funcionó, y da `false` si ningún elemento coincide. También necesita `actions`.

**`sf.screen.recognizeText()`** *Versión 2* [reconoce el texto](#recognizing-text) de toda la pantalla.

**`sf.app()`** da `{ package, label, activity, window, meta }` para la app en primer plano. `label` es el nombre de la app. `activity` es `nil` hasta que SandFly ve que la app cambia de ventana. `window` es el título de la ventana activa. `meta` contiene los meta-data del manifiesto de la app que tienen un valor verdadero o falso, numérico o de texto, como `sf.app().meta['com.example.flag']`. Un script para todas las apps necesita `screen` para usarla.

```lua
sf.run(function()
  local button = sf.screen.waitFor({ text = 'Continue' }, 10000)
  if button then button:click() else sf.speak('No Continue button') end
end)
```

### Reconocimiento de texto {#recognizing-text}

*Versión 2.* `sf.screen.recognizeText()` e `item:recognizeText()` toman una captura de pantalla y reconocen el texto que contiene, en el dispositivo. SandFly usa el reconocedor del sistema de escritura del idioma de la voz y de los idiomas del dispositivo: latino, chino, japonés, coreano, devanagari u otro sistema de escritura, como el cirílico o el árabe, una vez que se descarga el modelo del idioma en **Descripciones de imagen y pantalla** > **Modelos de reconocimiento de texto**. [Esperan](#waiting), necesitan `screen` y Android 11 o versiones posteriores, y dan `{ text, blocks }`. Cada bloque es `{ text, bounds, lines }`, y cada línea, `{ text, bounds }`, en píxeles de pantalla, para que un script pueda presionar una línea con `sf.touch.tap`.

Un script puede reconocer texto dos veces a la vez. Android permite solo unas pocas capturas de pantalla por segundo, así que SandFly vuelve a intentarlo dos veces cuando Android rechaza una, y después genera un error. El reconocimiento también genera un error cuando el elemento no está en la pantalla.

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

## Toques y teclas {#touch-and-keys}

*Versión 2.* Estas funciones necesitan el permiso `actions`. [Esperan](#waiting) el resultado donde pueden, e indican si funcionó.

### Tocar la pantalla {#touch-the-screen}

Tocar la pantalla requiere Android 11 o versiones posteriores. Los puntos están en píxeles de pantalla, 0 o más. Mientras un toque de un script está en curso, los toques en la pantalla pasan a las apps, para que SandFly no tome los toques del script como gestos. En Android 13 y versiones posteriores, un toque empieza cuando no hay ningún dedo en la pantalla, así que el comando de un gesto de mantener, como **Deslizar hacia abajo y luego hacia la izquierda y mantener presionado**, toca después de que se levanta el dedo; si un dedo se queda en la pantalla durante 10 segundos, el toque no se hace y da `false`. Un toque de un comando con `overKeyboard` también pasa a través del teclado braille en pantalla; consulta [Sobre el teclado braille](#over-the-braille-keyboard).

*   `sf.touch.tap(x, y)` presiona un punto.
*   `sf.touch.doubleTap(x, y)` presiona un punto dos veces.
*   `sf.touch.longPress(x, y, ms)` mantiene un toque sobre un punto durante `ms` milisegundos, 1,000 si se omite.
*   `sf.touch.swipe(x1, y1, x2, y2, ms)` mueve un dedo de un punto al otro en `ms` milisegundos, 300 si se omite.
*   `sf.touch.gesture(strokes)` hace hasta 10 trazos a la vez, para gestos con más dedos. Cada trazo es `{ points, start, duration }`: una lista de 1 a 100 puntos `{ x, y }`, que se recorren en `duration` milisegundos (de 1 a 10,000, 50 si se omite), empezando `start` milisegundos después de que comienza el gesto (de 0 a 10,000).

```lua
-- A two-finger swipe up in the middle of a 1080-pixel-wide screen.
sf.touch.gesture({
  { points = { { x = 440, y = 1600 }, { x = 440, y = 800 } }, duration = 300 },
  { points = { { x = 640, y = 1600 }, { x = 640, y = 800 } }, duration = 300 },
})
```

*Versión 6.* `sf.touch.lock(ms)` bloquea la pantalla táctil durante `ms` milisegundos, como máximo 10,000: los toques y los gestos del usuario en la pantalla no hacen nada y no llegan a la app, mientras que los gestos de `sf.touch` del script siguen yendo a la app. Da un identificador cuyo `release()` termina el bloqueo, y `sf.touch.unlock()` termina un bloqueo que inició el script. El bloqueo también termina cuando el script se descarga o genera un error, cuando la app en la que empezó sale de la pantalla, y cuando el usuario presiona las dos teclas de volumen a la vez o ejecuta **Bloquear o desbloquear la pantalla táctil**. Un bloqueo nuevo de un script, de este o de otro, reemplaza al anterior. Los scripts no pueden bloquear la pantalla táctil en las pantallas de SandFly. El bloqueo táctil requiere Android 13 o versiones posteriores y **Controlar gestos en SandFly**; si no, no se bloquea nada.

### Escribir y presionar teclas {#type-and-press-keys}

*   `sf.keys.type(text)` escribe hasta 2,000 caracteres donde está el cursor en el campo de edición que tiene el foco de entrada, reemplazando cualquier selección. En un campo de contraseña, o si no hay ningún campo de edición, escribe a través de Shizuku: los saltos de línea y las tabulaciones se convierten en pulsaciones de Intro y Tab, y los demás caracteres de control se omiten.
*   `sf.keys.press(keys)` presiona teclas a través de Shizuku, una después de otra. `keys` es una lista, o nombres separados por espacios: de 1 a 100 nombres de teclas de Android con o sin `KEYCODE_`, en mayúsculas o minúsculas, como `'enter'`, `'tab'` o `'KEYCODE_MEDIA_PLAY_PAUSE'`, y `up`, `down`, `left`, `right`, `center`, `backspace`, `delete`, `esc`, `return`, `home`, `end`, `pageup`, `pagedown`, `playpause`, `next`, `previous`, `volumeup` y `volumedown`. `home` y `end` mueven el cursor al principio o al final de la línea; para el botón de inicio, usa `sf.system.home()`.

Las teclas y la escritura a través de Shizuku necesitan que Shizuku esté en ejecución con SandFly permitido, como se configura en **Shizuku y root**. Si no, generan un error.

```lua
sf.keys.type('Meeting at 3')
sf.keys.press('enter')
```

### Pasar todas las teclas a la app {#pass-every-key-to-the-app}

*Versión 3.* `sf.keys.passAll(on)` envía todas las teclas a Android y a la app en primer plano, como hace **Activar o desactivar la entrada de teclado de SandFly**: la tecla de SandFly y sus combinaciones, las teclas del modo de navegación, la navegación con las teclas de flecha, el cursor de revisión y las teclas de los scripts, también las de este. Solo siguen funcionando las teclas de **Activar o desactivar la entrada de teclado de SandFly**. `sf.keys.passAll()` o `sf.keys.passAll(true)` lo inicia, y `sf.keys.passAll(false)` lo detiene. Necesita `input`.

Dura mientras el script está cargado: un script con `apps` deja de pasar teclas cuando su app sale, y un script para todas las apps las pasa en todas las apps hasta que deja de hacerlo. Las teclas nunca se pasan en las pantallas de SandFly ni en la pantalla de bloqueo. Las teclas de **Activar o desactivar la entrada de teclado de SandFly** lo detienen hasta que el script vuelve a llamar a `sf.keys.passAll`. SandFly no dice nada cuando un script empieza o deja de pasar teclas, así que avísale al usuario.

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

## Macros {#macros}

*Versión 6.* **`sf.macros.run(file, values, opts)`** ejecuta la macro de un archivo del script, como `'macros/reply.json'`, igual que SandFly ejecuta las macros del usuario. El archivo tiene hasta 1 MB, en el formato de las macros de **Exportar a archivo**, y SandFly ejecuta la primera macro que contiene. Consulta Macros en la [referencia de los archivos de elementos](reference/item-files.md#macros).

*   Detiene la macro que se está ejecutando, si hay alguna, y da `true` de inmediato. Los pasos se ejecutan después de que el script sigue adelante, así que se puede llamar desde cualquier hook.
*   *Versión 8.* Con `opts.ifNoneRunning = true` y una macro en ejecución, deja esa macro en ejecución, no ejecuta nada y da `false`. Úsalo en los hooks que puede provocar un paso, como `sf.onFocus` y `sf.onWindowChange`: sin él, un paso que mueve el foco o abre una ventana ejecuta el hook, que detiene la macro después de ese paso.
*   `values` es un registro de textos que los pasos usan como `{name}`, como `{ text = item.text }`: hasta 200 nombres de letras, dígitos, `.`, `-` y `_`, de hasta 64 caracteres cada uno, con valores de hasta 10,000 caracteres. La macro también tiene los valores que guardaron las macros del script con **Establecer valor**, **Descargar vínculo**, **Traducir texto** y **Preguntar a la IA**.
*   Genera un error en las pantallas de SandFly, para un archivo que no contiene ninguna macro y para una macro que ejecuta **Activar o desactivar todos los scripts** o **Activar o desactivar la entrada de teclado de SandFly**.

El script necesita los permisos de los pasos: `screen` para los pasos y las pruebas que leen la pantalla o usan `{item}` o prueban el valor `item`; `screen` y `actions` para los pasos que presionan, mantienen, enfocan o actúan sobre elementos; `actions` para presionar una posición, escribir texto o presionar teclas; `speech` para leer en voz alta; `input` para ejecutar comandos, con los permisos que necesitan esos comandos, como para [`sf.commands.run`](#run-sandfly-commands); `system` para abrir apps, vínculos, páginas de configuración y la hoja para compartir, establecer el volumen, el modo de timbre o los controles del dispositivo, presionar teclas multimedia, poner temporizadores y alarmas, llamar, enviar mensajes y abrir la cámara; `clipboard` para copiar texto, usar `{clipboard}` o probar el valor `clipboard`; `passwords` para usar o probar un clip marcado como sensible; `dialogs` para mostrar un mensaje; `network` para descargar un vínculo o traducir texto; y `network` y `system` para preguntarle a la IA.

**`sf.macros.stop()`** detiene una macro que inició este script.

El generador de scripts guarda los pasos de cada comando y cada activador en un archivo de `macros/`, y lo ejecuta con `sf.macros.run`. Los activadores, salvo una opción de tipo botón, lo ejecutan con `ifNoneRunning`.

## Ejecutar comandos de SandFly {#run-sandfly-commands}

*Versión 2.* Un script puede ejecutar cualquier comando al que se le puede asignar un gesto o unas teclas en SandFly, como ir al encabezado siguiente, leer desde el principio o cambiar el control de lectura.

**`sf.commands.list()`** da una lista de los comandos, `{ id, title, category }`, en el orden de **Comandos** de la configuración de SandFly. Omite **Activar o desactivar todos los scripts**, **Activar o desactivar la entrada de teclado de SandFly**, **Abrir app** y los comandos de accesos directos de apps, y los comandos de los scripts.

**`sf.commands.run(id)`** ejecuta un comando de la lista, como lo haría su gesto, e indica si se ejecutó. Genera un error para un id que no está en la lista, y en las pantallas de SandFly. Necesita `input`. Estos comandos también necesitan:

*   `system`: los comandos que pausan o silencian SandFly, activan o desactivan las notificaciones leídas en voz alta, actúan sobre el sistema (Atrás, Inicio, apps recientes, app anterior, notificaciones, configuración rápida, capturas de pantalla, pantalla de bloqueo, menú de encendido, reiniciar y apagar, todas las apps, botón de accesibilidad), contestan o terminan una llamada, cambian el volumen, cambian de teclado, usan el micrófono (dictado, comandos por voz), activan o desactivan la ampliación, No interrumpir, la exploración táctil, mantener la pantalla encendida, la pantalla braille, el paso directo o el toque directo, y los comandos de SandFly Pro.
*   `clipboard`: los comandos que copian, cortan, pegan o agregan al portapapeles, copian texto de la pantalla, la última lectura, el árbol de la pantalla o los detalles del elemento, seleccionan la última frase leída, y abren el portapapeles o el historial de voz.

```lua
sf.commands.run('NEXT')          -- Next item
sf.commands.run('READ_FROM_TOP') -- Read from top
```

## Reglas desde el código {#rules-from-code}

Estas funciones necesitan el permiso `speech`.

*   **`sf.rules.add(rule)`** agrega una [regla](#rules), que se revisa como una regla del manifiesto, y da un número para `sf.rules.remove`. Un script puede agregar hasta 200.
*   **`sf.rules.remove(number)`** quita una regla que agregó.
*   **`sf.rules.clear()`** quita todas las reglas que agregó.

Las reglas agregadas duran mientras el script está cargado, y van antes que las reglas del manifiesto.

```lua
local rule = sf.rules.add({ id = 'promo_banner', hide = 'all' })
```

## Almacenamiento {#storage}

`sf.storage` guarda datos mientras el script está instalado, entre cargas y actualizaciones. Los valores son texto, números, `true`, `false` y tablas con ellos. Las claves tienen de 1 a 200 caracteres.

*   **`sf.storage.get(key, fallback)`** da el valor guardado, o `fallback` si no hay ninguno.
*   **`sf.storage.set(key, value)`** guarda un valor. `nil` lo quita. Genera el error "Storage is full" cuando las claves y los valores del script, como texto JSON, superarían los 524,288 caracteres.
*   **`sf.storage.remove(key)`** quita un valor.
*   **`sf.storage.keys()`** da una lista de las claves.
*   **`sf.storage.clear()`** quita todo.

El usuario puede borrarlo con **Borrar datos almacenados** en la página del script.

```lua
local count = sf.storage.get('count', 0) + 1
sf.storage.set('count', count)
```

## Opciones {#settings}

Las opciones están en la pantalla **Configuración** de la página del script.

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

| Campo | Significado |
|---|---|
| `key` | Obligatorio. Letras, dígitos, `.`, `-` y `_`, hasta 64 caracteres, único en el script. |
| `type` | `'switch'` (el valor predeterminado), `'list'`, `'text'`, `'number'`, `'button'` o `'command'` (*Versión 7*). |
| `title` | Obligatorio. |
| `summary` | Texto debajo del título. Una lista muestra en su lugar la opción elegida, y una opción de tipo comando, el comando elegido. |
| `default` | El valor antes de que el usuario lo cambie. Si se omite: `false` para un interruptor, la primera opción para una lista, `''` para texto, 0 para un número y `''` (ningún comando) para una opción de tipo comando. |
| `options` | Para una lista, obligatorio: valores o registros `{ value, label }`. Para una opción de tipo comando, las opciones propias del script, en la misma forma. |

*Versión 7.* Una opción de tipo comando le permite al usuario elegir un comando de SandFly en la lista que se usa para asignar un comando a un gesto o a una pulsación de una tecla de volumen, con sus categorías y su búsqueda. La lista tiene primero las `options` propias de la opción, luego **Sin asignar** y luego los comandos de [`sf.commands.list()`](#run-sandfly-commands). El valor es el id del comando, que acepta [`sf.commands.run`](#run-sandfly-commands), el valor de una de las opciones, o `''` para **Sin asignar**, así que el valor de una opción no puede estar vacío. `sf.commands.run` necesita el permiso `input`, y los permisos que necesitan algunos comandos, como `system`. Un script controla él mismo sus propias opciones, como en este ejemplo:

```lua
local command = sf.settings.get('onUnlock')
if command == 'vibrate' then
  vibrateTime()
elseif command ~= '' then
  sf.commands.run(command)
end
```

Un botón no tiene valor. Al presionarlo se llama a [`sf.onButton`](#hooks) con su clave; mientras el script está desactivado, SandFly muestra "Primero activa el script".

*   **`sf.settings.get(key)`** da el valor de una opción. Genera un error para una clave que el manifiesto no declara, o para un botón.
*   **`sf.settings.all()`** da un registro con todos los valores, por clave.
*   **`sf.settings.set(key, value)`** cambia un valor, de hasta 16,384 caracteres como JSON, y llama a `onSettingChange`.
*   **`sf.settings.setOptions(key, options)`** reemplaza las opciones de una lista: de 1 a 500 opciones, de hasta 16,384 caracteres en total.
*   **`sf.settings.setTitle(key, text)`** y **`sf.settings.setSummary(key, text)`** *Versión 3* cambian el título o el resumen que muestra una opción, como "Slot 1: Rewind, YouTube" en un botón, de hasta 500 caracteres. `nil` vuelve al texto del manifiesto.

## Diálogos y ventanas {#dialogs-and-windows}

Estas funciones necesitan el permiso `dialogs`. El título de cada diálogo y cada ventana empieza con el nombre del script, como "*nombre*: *título*", para que no se confunda con un diálogo de la app o del sistema. Los textos se cortan en 20,000 caracteres.

*   **`sf.ui.alert(message, options)`** muestra un mensaje con un botón Aceptar y espera hasta que se cierra. `options.title` es el título.
*   **`sf.ui.confirm(message, options)`** muestra un mensaje con los botones Aceptar y Cancelar, y da `true` para Aceptar o, si no, `false`. `options` tiene `title`, y `ok` y `cancel`, los textos de los botones.
*   **`sf.ui.prompt(title, options)`** muestra un campo de texto y da el texto escrito, o `nil` si se canceló. `options` tiene `text`, el texto inicial, y `hint`.
*   **`sf.ui.choose(title, choices, options)`** muestra una lista de 1 a 5,000 opciones (500 antes de SandFly 27.0), valores o registros `{ value, label }`, y da el valor elegido, o `nil`. `options.selected` es el valor elegido al principio. Una lista de más de 10 opciones tiene un campo que la filtra.
*   **`sf.ui.text(title, text)`** *Versión 2* muestra un texto que se puede leer por línea, por palabra o por carácter, y seleccionar, y espera hasta que se cierra. Úsalo para resultados demasiado largos para leerlos en voz alta.
*   **`sf.ui.dialog(form)`** muestra un formulario y lo da de inmediato, sin esperar.
*   **`sf.ui.window(form)`** *Versión 2* hace lo mismo en una ventana que ocupa toda la pantalla, para un script que funciona como una app propia, como un bloc de notas. Atrás la cierra.

Todas salvo `dialog` y `window` [esperan](#waiting). *Versión 2:* los diálogos y las ventanas se abren sobre los que ya están abiertos, así que un script puede llamar a `sf.ui.confirm` desde una ventana y la ventana sigue abierta debajo. Puede haber hasta 8 abiertos a la vez; abrir otro cierra el más antiguo. Se cierran cuando el script se descarga, por ejemplo cuando su app sale de la pantalla, así que guarda en [`sf.storage`](#storage) lo que escribió el usuario.

### Ventanas en una actividad {#windows-in-an-activity}

*Versión 8.* Un formulario con `activity = true` se abre en una actividad del script, tanto con `sf.ui.window` como con `sf.ui.dialog`. La actividad tiene su propia entrada en las apps recientes, con el nombre del script. Los vínculos, las opciones de configuración y las apps que abre el script la tapan, y se puede volver a abrir desde las apps recientes.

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

*   Solo se abre por algo que hace el usuario en el script: desde un comando, desde una entrada del menú Acciones que agregó el script o desde una función a la que llama un elemento de un formulario. Antes, el código puede [esperar](#waiting), hasta 60 segundos después de lo último que hizo el usuario. En otros lugares, como en los hooks y los temporizadores, y mientras el dispositivo está bloqueado, la llamada genera un error. Mientras la actividad está en primer plano, el script puede abrir más ventanas en ella desde cualquier lugar.
*   Los demás diálogos y ventanas que abre el script mientras su actividad está en primer plano pertenecen a la actividad, y quedan tapados con ella. Mientras otra app está en primer plano, se abren sobre esa app.
*   Atrás cierra la ventana superior, y la actividad después de la última. Quitar la entrada de las apps recientes las cierra todas. Cada ventana que se cierra llama a su `onClose`.
*   Las ventanas se cierran cuando el script se descarga: cuando se apaga la pantalla, a menos que el script [siga en ejecución](#with-the-screen-off), y cuando SandFly se pausa o se desactiva. Girar el dispositivo no las cierra.
*   Un script con `apps` no puede usarla.

### Formularios {#forms}

Un formulario es `{ title, items, onClose, activity }`. `items` es una lista de 1 a 50 elementos, donde una `row` cuenta como un elemento y cada elemento dentro de ella como uno más; `onClose` se llama con los valores cuando se cierra el formulario; `activity` se describe en [Ventanas en una actividad](#windows-in-an-activity). Cada elemento tiene un `type`, un `id` (único en el formulario; `item1`, `item2`, etc., si se omite) y, por lo general, una `label`. Cualquier elemento puede tener `enabled = false` o `visible = false`.

| Tipo | Otros campos |
|---|---|
| `label` | `label` es el texto. *Versión 2:* `selectable = true` hace que se pueda leer por carácter, palabra y línea, y seleccionar. |
| `heading` | *Versión 2.* Una etiqueta que es un encabezado, para moverse entre las partes de una ventana. |
| `edit` | `value`, `hint`, `number`, `password`, `multiline`, `onChange`. *Versión 2:* `readOnly = true` contiene texto para leer y seleccionar, no para cambiar; `onSubmit` se llama con el texto cuando se presiona Listo o Intro en el teclado en un campo de una sola línea. |
| `switch` | `value`, `onChange`. |
| `list` | `items`, hasta 5,000 valores o `{ value, label }` (500 antes de SandFly 27.0); `value`, el valor elegido; `onChange`. Se puede elegir un elemento. |
| `items` | *Versión 2.* Filas para abrir, como las notas de un bloc de notas: `items`, hasta 5,000 valores o `{ value, label }` (500 antes de SandFly 27.0); `empty`, el texto que se muestra cuando no hay ninguna; y `actions`, nombres de acciones de cada fila, en el menú **Acciones** de SandFly. `onSelect` se llama con el valor de una fila cuando se presiona dos veces, `onLongPress`, cuando se mantiene presionada, y `onAction`, con la acción y el valor de la fila. |
| `slider` | *Versión 2.* `min`, `max` y `step`, 0, 100 y 1 si se omiten, hasta 10,000 pasos; `value`, `min` si se omite; `onChange`. |
| `button` | `onClick`; `close = true` cierra el formulario después. |
| `row` | *Versión 12.* `items`, de 2 a 5 elementos de los tipos `button`, `label`, `edit` y `switch`, que se muestran uno al lado del otro en una fila. Cada uno tiene su propio `id` (*id de la fila*`_1`, *id de la fila*`_2`, etc., si se omite) para `form:get`, `form:set` y `form:focus`, y sus propias funciones. Deslizar los recorre de izquierda a derecha y luego pasa a la fila siguiente. `enabled` y `visible` de la fila se aplican a todos sus elementos. |

Un elemento `list` o `items` más alto que el formulario se desplaza dentro de él.

`onChange` se llama con el valor nuevo y el formulario, `onClick` con el formulario, `onSelect`, `onLongPress` y `onSubmit` con el valor y el formulario, y `onAction` con la acción, el valor y el formulario. Todas se ejecutan como tareas y pueden [esperar](#waiting).

Un formulario tiene estos métodos:

*   `form:get(id)` da el valor de un elemento. `form:values()` da todos los valores, por id.
*   `form:set(id, changes)` cambia un elemento: cualquiera de `value`, `label`, `hint`, `items`, `actions`, `empty`, `min`, `max`, `step`, `enabled` y `visible`.
*   `form:close()` cierra el formulario. `form.closed` es `true` una vez que se cerró.
*   `form:wait()` [espera](#waiting) hasta que se cierra el formulario y da los valores.
*   `form:add(item, options)` *Versión 2* agrega un elemento al final, o después del elemento con el id `options.after`, y da su id. Un formulario no agrega ninguno cuando tendría más de 50 elementos. Después de un elemento de una fila, agrega el elemento después de la fila.
*   `form:remove(id)` *Versión 2* quita un elemento, y una `row` con sus elementos.
*   `form:focus(id)` *Versión 2* mueve el foco de SandFly a un elemento, o a la primera fila de una lista `items`.
*   `form:setTitle(title)` *Versión 2* cambia el título.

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

[examples/notepad.lua](scripting/examples/notepad.lua) es un bloc de notas: una ventana enumera las notas, presionar dos veces una la abre en una ventana propia, y el menú Acciones copia o elimina una.

## Portapapeles {#clipboard}

Estas funciones necesitan el permiso `clipboard`.

*   **`sf.clipboard.get()`** da el texto del portapapeles, o `nil`. Desde Android 10, Android le permite a SandFly leer el portapapeles solo mientras una de sus ventanas tiene el foco o su teclado está en uso, y `get()` da `nil` en los demás casos. *Versión 11:* un script para apps específicas, con una de ellas en primer plano, también recibe el texto de la última copia desde que se iniciaron SandFly o Shizuku, hasta 10,000 caracteres y no si está marcado como sensible, mientras el teléfono está desbloqueado y el historial del portapapeles agrega las copias de otras apps (**Agregar lo que se copie en otras apps** en su **Configuración**, que necesita Shizuku). Justo después de que se presiona el botón Copiar de una app, esto todavía puede ser la copia anterior. *Versión 11:* sin el permiso `passwords`, `get()` da `nil` para un clip marcado como sensible, como una contraseña copiada.
*   **`sf.clipboard.set(text)`** pone texto en el portapapeles y lo agrega al historial del portapapeles. Un texto vacío vacía el portapapeles.
*   **`sf.clipboard.save()`** *Versión 11.* da lo que hay en el portapapeles, para `restore`, sin agregarlo al historial del portapapeles: su texto y su formato HTML, o que está vacío. Con otra app en primer plano, y para un portapapeles vacío, necesita lo que necesita `get()` con otra app en primer plano, y omite el formato de más de 10,000 caracteres. Da `nil` cuando no puede saber qué hay en el portapapeles, y para un clip que es más que un texto, como una imagen, o más largo de lo que da `get()`. Sin el permiso `passwords`, un clip marcado como sensible se obtiene sin su texto; SandFly conserva los 16 más recientes para `restore`.
*   **`sf.clipboard.restore(saved)`** *Versión 11.* vuelve a poner lo que dio `save()`, sin agregarlo al historial del portapapeles, y da `true`. Deja el portapapeles como está y da `false` para `nil`, para un clip marcado como sensible que SandFly ya no conserva, y para un portapapeles vacío cuando no se copió ni se puso nada en él desde `save()`. Cualquier otra cosa genera un error.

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

La compilación de Google Play lee las copias de otras apps a través del complemento de SandFly. Con un complemento anterior, hasta que se actualice, `get()` y `save()` dan `nil` con otra app en primer plano, y el historial del portapapeles agrega el clip que vuelve a poner `restore()`.

## Widgets {#widgets}

*Versión 13.* Estas funciones necesitan el permiso `screen`. Leen los widgets agregados en **Widgets de apps** en la configuración de SandFly, que un script no puede agregar ni quitar. Consulta el capítulo [Explorar y leer la pantalla](user-guide/en/02-reading.md) de la guía del usuario de SandFly.

*   **`sf.widgets.list()`** da una lista de los widgets, en el orden de **Widgets de apps**: `{ id, name, package, available }`. `name` es el nombre que tiene el widget en **Widgets de apps**, `package`, el nombre del paquete de su app, y `available` es `false` cuando el widget no se puede leer ahora, como cuando su app no lo muestra.
*   **`sf.widgets.text(id)`** [espera](#waiting) y da el texto que muestra el widget, una línea por cada texto en el orden de sus vistas, un texto vacío cuando no muestra ninguno, o `nil` cuando no se puede leer. Una lista de un widget da sus primeros 30 elementos. El texto se corta en 3,000 caracteres. Un widget con una lista que carga su app puede tardar hasta 2.5 segundos. Un `id` que no está en `sf.widgets.list()` genera un error.

Un widget muestra lo último que le envió su app, que puede ser más antiguo que lo que muestra la app.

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

Estas funciones necesitan el permiso `system`.

**`sf.system.back()`**, **`home()`**, **`recents()`**, **`notifications()`**, **`quickSettings()`**, **`powerDialog()`**, **`lockScreen()`**, **`takeScreenshot()`** y **`allApps()`** hacen la acción del sistema y, en una tarea, indican si funcionó. `takeScreenshot()` toma la captura de pantalla de Android; la imagen no llega al script.

**`sf.system.openApp(packageName)`** abre una app y, en una tarea, indica si se abrió.

**`sf.system.apps()`** *Versión 2* da una lista de las apps que tienen un ícono en el selector de apps, `{ package, label }`, ordenadas por nombre.

**`sf.system.shizuku()`** *Versión 7* indica si SandFly puede ejecutar comandos a través de Shizuku, sin preguntarle nada al usuario: `'ready'`, `'not running'` o `'not allowed'`. Con **Usar root en lugar de Shizuku** activado, `'ready'` significa que su le dio root a SandFly, y `'not allowed'`, que todavía no lo hizo. La compilación de Google Play sin el complemento de SandFly da `'not running'`. Un script puede usar lo que necesita Shizuku, como `sf.keys.press`, cuando da `'ready'`, y hacer el trabajo de otra forma en los demás casos.

```lua
if sf.system.shizuku() == 'ready' then
  sf.keys.press('enter')
else
  -- Press the app's Send button instead.
end
```

**`sf.system.openUrl(url)`** *Versión 2* abre una dirección `http`, `https`, `mailto`, `tel`, `sms`, `smsto`, `geo` o `market` en la app correspondiente, e indica si una app la abrió.

**`sf.system.share(text, options)`** *Versión 2* abre la hoja para compartir de Android con el texto, e indica si se abrió. `options` tiene `title`, el título de la hoja para compartir, y `subject`.

**`sf.system.openSettings(page, packageName)`** *Versión 2* abre una página de la configuración de Android: `settings` (el valor predeterminado), `wifi`, `bluetooth`, `mobileData`, `airplaneMode`, `nfc`, `location`, `sound`, `display`, `battery`, `batterySaver`, `accessibility`, `apps`, `defaultApps`, `notifications`, `doNotDisturb`, `dateTime`, `language`, `keyboard`, `storage`, `security`, `privacy`, `developer`, `about`, `castScreen` o `hotspot`, o, con un nombre de paquete, `app` o `appNotifications` para una app. Indica si se abrió la página.

**`sf.system.startActivity(intent)`** y **`sf.system.sendBroadcast(intent)`** *Versión 2* envían un intent: `{ action, data, type, package, className, categories, extras }`. Un intent necesita `action` o `className`, y `className` necesita `package`. `extras` contiene texto, números, `true` y `false`. Una transmisión necesita `package`. Ninguno de los dos puede llegar a SandFly. `startActivity` indica si una app lo abrió.

```lua
sf.system.startActivity({
  action = 'android.intent.action.VIEW',
  data = 'https://example.com',
  package = 'com.android.chrome',
})
```

*Versión 6.* Estas funciones pasan por la app que las controla, e indican si una app aceptó la solicitud:

*   **`sf.system.setTimer(seconds, label)`** inicia un temporizador de 1 a 86,400 segundos en la app de reloj, sin abrirla cuando la app lo permite.
*   **`sf.system.setAlarm(hour, minute, label)`** pone una alarma en la app de reloj, sin abrirla cuando la app lo permite.
*   **`sf.system.call(number)`** llama a un número, o abre el marcador con él cuando SandFly no tiene permiso para hacer llamadas.
*   **`sf.system.message(number, text)`** abre la app de mensajes con un mensaje listo para enviar.
*   **`sf.system.camera(video)`** abre la cámara, para un video cuando `video` es `true`.

**`sf.resume()`** reanuda SandFly cuando está en pausa.

## Red {#network}

Estas funciones necesitan el permiso `network`.

**`sf.fetch(url, options)`** [espera](#waiting) una solicitud a una dirección `https` y da la respuesta. `options` tiene cualquiera de estos campos:

*   `method`: `GET` (el valor predeterminado), `POST`, `PUT`, `DELETE`, `HEAD` u `OPTIONS`.
*   `headers`: un registro de nombres y valores de encabezados.
*   `body`: texto, o una tabla, que se envía como JSON con `Content-Type: application/json` a menos que `headers` establezca otro tipo. Hasta 1 MB.
*   `timeout`: milisegundos para conectarse y para leer, 30,000 si se omite, como máximo 60,000.

La respuesta tiene `status`, `statusText`, `ok` (`true` para un estado de 200 a 299), `url`, `headers` (con los nombres en minúsculas; varios valores de un mismo encabezado se unen con `, `), `body` (texto), `response:json()`, que decodifica el cuerpo, y `response:text()`. Una respuesta puede tener 5 MB. Un script puede tener 8 solicitudes en curso a la vez. Un estado como 404 da una respuesta; una conexión que falla genera un error que empieza con "Network error".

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

### Traducir texto {#translating-text}

*Versión 2.* **`sf.translate(text, options)`** [espera](#waiting) y da `{ text, from, to }`, traducido con el servicio elegido en **Traducción** en la configuración de SandFly. `options.from` y `options.to` son etiquetas de idioma, como `'fr'`. Sin `from`, el servicio detecta el idioma; sin `to`, el texto se traduce al idioma que se eligió ahí. Genera un error si el servicio no está configurado o falla. Con la traducción en el dispositivo, espera a que se descarguen los idiomas. Necesita `network`.

## Dispositivo {#device}

*Versión 2.* Leer esta información no necesita ningún permiso.

*   **`sf.device.info()`** da `{ manufacturer, model, androidVersion, sdk, sandflyVersion, screen }`, donde `screen` es `{ width, height, density, orientation }` y `orientation` es `'portrait'` o `'landscape'`.
*   **`sf.device.battery()`** da `{ level, charging, full, plugged }`. `level` es un porcentaje, y `plugged` es `'ac'`, `'usb'`, `'wireless'`, `'dock'` o `nil`.
*   **`sf.device.network()`** da `{ connected, wifi, cellular, ethernet, vpn, metered }`.
*   **`sf.device.volume(stream)`** da `{ level, min, max, muted }` para `'media'` (el valor predeterminado), `'ring'`, `'notification'`, `'alarm'`, `'call'`, `'system'` o `'accessibility'`.
*   **`sf.device.ringerMode()`** da `'normal'`, `'vibrate'` o `'silent'`.

Estas funciones necesitan el permiso `system`:

*   **`sf.device.setVolume(stream, level)`** establece el volumen de un flujo de audio, entre `min` y `max`.
*   **`sf.device.setRingerMode(mode)`** establece el modo de timbre. Android rechaza algunos cambios mientras No interrumpir está activado, y en ese caso la llamada genera un error.
*   **`sf.device.media(key)`** *Versión 6* presiona una tecla multimedia para la app que reproduce contenido: `'playPause'`, `'play'`, `'pause'`, `'next'`, `'previous'`, `'stop'`, `'rewind'` o `'fastForward'`.

### Controles del dispositivo {#device-controls}

*Versión 6.* Estas funciones llegan a los controles del panel de configuración rápida de SandFly por su nombre: `wifi`, `bluetooth`, `mobileData`, `hotspot`, `airplaneMode`, `dataSaver`, `doNotDisturb`, `soundMode`, `flashlight`, `flashlightBrightness`, `location`, `autoRotate`, `batterySaver`, `darkTheme`, `nightLight`, `extraDim`, `colorInversion`, `colorCorrection`, `nfc`, `microphoneAccess`, `cameraAccess`, `brightness`, `adaptiveBrightness`, `screenTimeout`, `fontSize`, `displaySize`, y los volúmenes `mediaVolume`, `callVolume`, `ringVolume`, `notificationVolume`, `alarmVolume`, `accessibilityVolume` y `systemVolume`.

*   **`sf.device.controls()`** da una lista con los nombres de los controles que tiene este dispositivo.
*   **`sf.device.get(name)`** lee uno: `true` o `false` para un interruptor, `{ value, min, max }` para un control deslizante, `{ value, label, options }` para una opción de lista, con `min` y `max` para una opción de lista que también acepta cualquier número entre ellos, o `nil` cuando el dispositivo no lo tiene o no se puede leer.
*   **`sf.device.set(name, value)`** [espera](#waiting) y cambia uno: un interruptor a `true`, `false`, `'on'`, `'off'` o `'toggle'`; un control deslizante a un número, a un porcentaje de su rango, como `'50%'`, o en pasos de `'+1'` o `'-1'`; una opción de lista al valor o a la etiqueta de una opción, o `'next'`. Da `true`, y genera un error con el motivo cuando no se puede cambiar el control, como el Wi-Fi sin Shizuku, o una opción para la que SandFly no tiene permiso, cuando se abre la página de Android correspondiente. Necesita `system`.

`fontSize` también acepta cualquier porcentaje de 25 a 200, o hasta 130 antes de Android 14, como `50` o `'50%'`, incluidos los tamaños por debajo del 85% que ofrece la configuración de Android. `displaySize` es el tamaño de la pantalla como porcentaje de la densidad predeterminada, como lo cambia la opción Tamaño de la pantalla de Android. Acepta cualquier porcentaje desde `min`, que mantiene el lado más corto de la pantalla por debajo de 600 dp, donde las apps cambian a sus diseños para tablet, hasta `max`, que lo mantiene en al menos 320 dp. Establecerlo necesita Shizuku. Algunas apps cambian su diseño con un tamaño menor, así que las reglas que coinciden con una actividad o con los elementos de una lista pueden dejar de coincidir.

```lua
sf.run(function()
  local ok, why = pcall(sf.device.set, 'flashlight', 'toggle')
  if not ok then sf.speak(why) end
end)
```

## Traducciones {#translations}

Pon un archivo JSON para cada idioma en la carpeta `locales` del zip, con la etiqueta de idioma como nombre: `locales/de.json`, `locales/pt-BR.json`. Cada uno asigna a cada texto en inglés su traducción. Un texto con formas de plural se asigna a un registro de formas: `zero`, `one`, `two`, `few`, `many` y `other`, según las que use el idioma.

```json
{
  "Next unread": "Nächste ungelesene",
  "{count} message": { "one": "{count} Nachricht", "other": "{count} Nachrichten" }
}
```

SandFly lee el archivo del idioma del dispositivo y el del idioma sin su región, y gana el archivo más específico. Traduce el nombre y la descripción del script; los títulos, los resúmenes y las etiquetas de las opciones de las opciones del script; las etiquetas, las lecturas, los estados, las sugerencias, los títulos de las acciones y los textos que se leen antes de las partes de las reglas; y los títulos de los comandos y de las entradas de navegación. En el código:

*   **`sf._(text, params)`** da la traducción de `text`, o `text`, con los marcadores `{name}` completados a partir de `params`.
*   **`sf.ngettext(singular, plural, count, params)`** da la forma de plural para `count` en el idioma, con `{count}` y los demás marcadores completados. La traducción se busca por `singular`.
*   **`sf.locale()`** da la etiqueta de idioma del dispositivo, como `'de-DE'`. **`sf.language()`** da la etiqueta para la que se leen las traducciones.

```lua
local n = 3
sf.speak(sf.ngettext('{count} message', '{count} messages', n)) -- '3 messages'
```

## Texto {#text}

*Versión 6.* Estas funciones no necesitan ningún permiso. Las expresiones regulares son expresiones regulares de Java, que se buscan sin distinguir mayúsculas de minúsculas, como en las macros. Los grupos repetidos no pueden contener repeticiones ni `|`. Los textos se cortan en 10,000 caracteres.

*   **`sf.text.replace(text, pattern, with)`** reemplaza cada coincidencia de `pattern`. `with` puede usar `$1` para el primer grupo.
*   **`sf.text.find(text, pattern)`** indica si `pattern` se encuentra en el texto.
*   **`sf.text.edit(text, edits)`** aplica en orden las ediciones de los cambios de voz del generador de scripts, y da `{ text = ... }` con el texto nuevo, `{ silent = true }` cuando no hay que leer nada, o `nil` cuando nada cambió. Un hook de voz devuelve `result.text`, o `false` para `{ silent = true }`. Cada edición es un registro con `op`:
    *   `remove` y `replace`: quitan o reemplazan `find`; con `regex = true`, `find` es una expresión regular y `with` puede usar `$1`.
    *   `removeRepeats`: quita las partes repetidas. Las partes son los fragmentos que hay entre comas.
    *   `removeParts`: quita las partes que contienen `find` (o que coinciden con él, con `regex = true`).
    *   `keepParts`: conserva las primeras `count` partes.
    *   `say`, `before` y `after`: leen `text` en su lugar, antes o después; `{text}` dentro de él es lo que leería SandFly.
    *   `silence`: no leer nada.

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

## Matemáticas y ciencias {#math-and-science}

*Versión 9.* Estas funciones no necesitan ningún permiso, excepto `item:math()`, `item:chart()` y `sf.chart.explore`, que necesitan `screen`. Las matemáticas se pueden escribir en cualquier forma que lea SandFly: LaTeX (con o sin signos `$`, incluidos `\ce{…}` para química y `\SI{…}{…}` para unidades), matemáticas escritas como `x^2/2`, palabras como "x squared over 2", o braille Nemeth en caracteres braille Unicode. Los textos se cortan en 20,000 caracteres.

*   **`sf.math.parse(text)`** da `{ latex = ..., speech = ..., nemeth = ..., ueb = ..., text = ... }`: las matemáticas como LaTeX, como las lee SandFly, en braille Nemeth y UEB, y como texto sin formato con caracteres matemáticos, como `x² + 1`. `nil` para un texto vacío.
*   **`sf.math.latex(text)`**, **`sf.math.speak(text)`**, **`sf.math.nemeth(text)`**, **`sf.math.ueb(text)`** y **`sf.math.text(text)`** dan una de esas formas. `sf.math.speak` da las palabras; no las lee en voz alta.
*   **`sf.math.find(text)`** enumera las partes en LaTeX de un texto, como `$x^2$` en una respuesta de chat: `{ start = ..., stop = ..., latex = ..., speech = ... }`, donde `start` y `stop` son las posiciones de la parte con sus delimitadores, desde 1, como las acepta `string.sub`.
*   **`sf.math.has(text)`** indica si un texto tiene matemáticas: LaTeX, caracteres matemáticos como ² y √, o una ecuación.
*   **`item:math()`** da las matemáticas de un elemento, como `sf.math.parse`: la ecuación MathML en la que está o que contiene, o las matemáticas de su texto. `nil` cuando no tiene.
*   **`sf.science.sequences(text)`** enumera las secuencias de ADN, ARN y proteínas de un texto: `{ kind = 'dna', residues = ..., summary = ..., gc = ... }`, con `kind` `dna`, `rna` o `protein`, las letras sin espacios ni números, lo que lee SandFly al presionar dos veces en **Explorar secuencia**, y el contenido de GC en porcentaje.
*   **`item:chart()`** da el gráfico de un elemento, como lo encuentra **Explorar gráfico**: `{ kind = 'bar', title = ..., x = ..., y = ..., series = { { name = ..., points = { { label = ..., value = ..., text = ... } } } } }`, con `kind` `bar`, `line`, `pie`, `scatter` o `unknown`, y `text`, el valor tal como está escrito, como `45%`. `nil` cuando no tiene. Los gráficos dibujados como imágenes no se leen.
*   **`sf.chart.parse(text)`** da el gráfico de una lista de valores con etiquetas que hay en un texto, como `'Jan: 32, Feb: 40, Mar: 28'`, o `nil`.
*   **`sf.chart.summary(chart)`** da lo que lee SandFly para un gráfico: su tipo, sus puntos, los valores mínimo y máximo y la tendencia.
*   **`sf.chart.explore(chart)`** inicia el explorador de gráficos con un gráfico, como uno que arma un script con los datos de una app, sobre el elemento enfocado. Da `false` cuando ningún elemento tiene el foco.
*   **`sf.science.protein(text)`** da la proteína que codifica la primera secuencia de ADN o ARN de un texto, en códigos de una letra, hasta su primer codón de terminación.

```lua
sf.onFocus(function(item)
  local math = item:math()
  if math then sf.log(math.latex) end
end)

sf.speak(sf.math.speak('\\frac{1}{2}'))   -- one over two
sf.speak(sf.math.nemeth('x squared'))      -- ⠭⠘⠆
```

## Registros, temporizadores, archivos y JSON {#logs-timers-files-and-json}

*   **`print(...)`** y **`sf.log(...)`** escriben sus argumentos, unidos con espacios, en el **Registro** del script en el nivel info. **`sf.log.debug`**, **`sf.log.info`**, **`sf.log.warn`** y **`sf.log.error`** escriben en un nivel. Las tablas sin metatabla se escriben como JSON. Consulta [Pruebas y depuración](#testing-and-debugging).
*   **`sf.setTimeout(fn, ms, ...)`** ejecuta `fn` una vez después de `ms` milisegundos, con los demás argumentos, y **`sf.setInterval(fn, ms, ...)`** la ejecuta cada `ms` milisegundos, como mínimo 10. Las dos dan un número para **`sf.clearTimer(number)`**. Un script puede tener 100 temporizadores a la vez. Los temporizadores se ejecutan como tareas.
*   **`sf.sleep(ms)`** [espera](#waiting) `ms` milisegundos.
*   **`sf.run(fn, ...)`** ejecuta una función como una tarea, para que pueda esperar.
*   **`sf.clock()`** *Versión 2* da una cuenta de milisegundos que solo aumenta, para medir tiempos. `os.time()` y `os.date()` dan la fecha y la hora.
*   **`sf.apiVersion`** es la versión de la API de scripts de este SandFly.
*   **`sf.manifest()`** da el manifiesto del script.

### Lua y archivos {#lua-and-files}

*   **`require(name)`** carga otro archivo de Lua del paquete, una sola vez, y da lo que devuelve: `require('lib.words')` carga `lib/words.lua`. Los nombres son letras, dígitos, `_`, `-` y puntos.
*   **`sf.readFile(path)`** *Versión 2* da el texto de un archivo del paquete, como `'data/words.txt'`, de hasta 1 MB, o `nil` si no existe.
*   **`json.encode(value)`** y **`json.decode(text)`**, también como `sf.json`, convierten entre valores de Lua y texto JSON. Una tabla vacía se codifica como `[]`, una tabla que solo tiene valores enumerados, como una lista, y `json.null` representa `null`. `json.decode` da `nil` para `null`.

### Almacenamiento compartido {#shared-storage}

*Versión 8.* `sf.files` lee y cambia archivos de texto en el almacenamiento compartido, donde están carpetas como Documents y Download. Necesita el permiso `files` y el acceso a todos los archivos para SandFly en la configuración de Android. Sin ese acceso, una llamada genera un error. Si la llamada viene de un comando, de una entrada del menú Acciones que agregó el script o de un elemento de un formulario, SandFly también muestra un diálogo con **Abrir configuración**, que abre la opción de Android. Vuelve a ejecutar el comando después de permitir el acceso.

*   **`sf.files.read(path)`** da el texto de un archivo, de hasta 1 MB, o `nil` si no existe.
*   **`sf.files.write(path, text, options)`** guarda texto en un archivo, en lugar del texto que tenía, y crea las carpetas en las que está. `options.append = true` agrega el texto al final. Un archivo puede tener hasta 1 MB.
*   **`sf.files.list(path)`** da los archivos y las carpetas de una carpeta, por nombre: `{ name, folder, size, modified }`, donde `folder` es `true` para una carpeta, `size` está en bytes y `modified` es una hora como la da `os.time()`. Da `nil` si no existe esa carpeta, y genera un error para más de 2,000 archivos. Sin `path`, enumera la carpeta superior.
*   **`sf.files.delete(path)`** elimina un archivo o una carpeta vacía, e indica si se eliminó.

Una ruta va desde la carpeta superior del almacenamiento compartido, como `'Documents/notes.txt'`, o es una ruta completa, como `'/storage/emulated/0/Documents/notes.txt'` o una en una tarjeta de memoria. La carpeta `Android`, con los archivos de las apps, y todo lo que está fuera del almacenamiento compartido generan un error.

```lua
-- In a command.
sf.files.write('Documents/log.txt', os.date() .. '\n', { append = true })
```

El almacenamiento compartido requiere Android 11 o versiones posteriores. La compilación de SandFly de Google Play no lo tiene.

## Gestos {#gestures}

Estos son los nombres para `gesture` en los comandos y en `sf.bind`. SandFly rechaza un manifiesto que nombra un gesto que no tiene, y `sf.bind` genera un error en ese caso.

`swipeUp`, `swipeDown`, `swipeLeft`, `swipeRight`, `swipeUpThenDown`, `swipeDownThenUp`, `swipeLeftThenRight`, `swipeRightThenLeft`, `swipeUpThenLeft`, `swipeUpThenRight`, `swipeDownThenLeft`, `swipeDownThenRight`, `swipeLeftThenUp`, `swipeLeftThenDown`, `swipeRightThenUp`, `swipeRightThenDown`, `doubleTap`, `doubleTapAndHold`, `twoFingerTap`, `twoFingerDoubleTap`, `twoFingerTripleTap`, `twoFingerTapAndHold`, `twoFingerDoubleTapAndHold`, `twoFingerTripleTapAndHold`, `twoFingerSwipeUp`, `twoFingerSwipeDown`, `twoFingerSwipeLeft`, `twoFingerSwipeRight`, `twoFingerSwipeUpThenLeft`, `twoFingerSwipeUpThenRight`, `twoFingerSwipeDownThenLeft`, `twoFingerSwipeDownThenRight`, `twoFingerSwipeLeftThenUp`, `twoFingerSwipeLeftThenDown`, `twoFingerSwipeRightThenUp`, `twoFingerSwipeRightThenDown`, `twoFingerRotateClockwise`, `twoFingerRotateCounterclockwise`, `threeFingerTap`, `threeFingerDoubleTap`, `threeFingerTripleTap`, `threeFingerQuadrupleTap`, `threeFingerTapAndHold`, `threeFingerDoubleTapAndHold`, `threeFingerTripleTapAndHold`, `threeFingerSwipeUp`, `threeFingerSwipeDown`, `threeFingerSwipeLeft`, `threeFingerSwipeRight`, `fourFingerTap`, `fourFingerDoubleTap`, `fourFingerTripleTap`, `fourFingerDoubleTapAndHold`, `fourFingerSwipeUp`, `fourFingerSwipeDown`, `fourFingerSwipeLeft`, `fourFingerSwipeRight`, `fingerprintSwipeUp`, `fingerprintSwipeDown`, `fingerprintSwipeLeft` y `fingerprintSwipeRight`.

Gestos de SandFly, que SandFly reconoce solo mientras los usa un comando o un script: `tripleTap`, `quadrupleTap`, `edgeSwipeUpFromBottom`, `edgeLongSwipeUpFromBottom`, `edgeSwipeDownFromTopLeft`, `edgeLongSwipeDownFromTopLeft`, `edgeSwipeDownFromTopRight`, `edgeLongSwipeDownFromTopRight`, `edgeSwipeRightFromLeftTop`, `edgeLongSwipeRightFromLeftTop`, `edgeSwipeRightFromLeftBottom`, `edgeLongSwipeRightFromLeftBottom`, `edgeSwipeLeftFromRightTop`, `edgeLongSwipeLeftFromRightTop`, `edgeSwipeLeftFromRightBottom`, `edgeLongSwipeLeftFromRightBottom`, `edgeSwipeUpAlongLeft`, `edgeSwipeDownAlongLeft`, `edgeSwipeUpAlongRight`, `edgeSwipeDownAlongRight`, `edgeSwipeLeftAlongTop`, `edgeSwipeRightAlongTop`, `edgeSwipeLeftAlongBottom`, `edgeSwipeRightAlongBottom`, `cornerTapTopLeft`, `cornerDoubleTapTopLeft`, `cornerTripleTapTopLeft`, `cornerDoubleTapAndHoldTopLeft`, `cornerTripleTapAndHoldTopLeft`, `cornerTapTopRight`, `cornerDoubleTapTopRight`, `cornerTripleTapTopRight`, `cornerDoubleTapAndHoldTopRight`, `cornerTripleTapAndHoldTopRight`, `cornerTapBottomLeft`, `cornerDoubleTapBottomLeft`, `cornerTripleTapBottomLeft`, `cornerDoubleTapAndHoldBottomLeft`, `cornerTripleTapAndHoldBottomLeft`, `cornerTapBottomRight`, `cornerDoubleTapBottomRight`, `cornerTripleTapBottomRight`, `cornerDoubleTapAndHoldBottomRight`, `cornerTripleTapAndHoldBottomRight`, `twoFingerTapThenSwipeUp`, `twoFingerTapThenSwipeDown`, `twoFingerTapThenSwipeLeft`, `twoFingerTapThenSwipeRight`, `twoFingerDoubleTapThenSwipeUp`, `twoFingerDoubleTapThenSwipeDown`, `twoFingerDoubleTapThenSwipeLeft`, `twoFingerDoubleTapThenSwipeRight`, `twoFingerTripleTapThenSwipeUp`, `twoFingerTripleTapThenSwipeDown`, `twoFingerTripleTapThenSwipeLeft`, `twoFingerTripleTapThenSwipeRight`, `threeFingerTapThenSwipeUp`, `threeFingerTapThenSwipeDown`, `threeFingerTapThenSwipeLeft`, `threeFingerTapThenSwipeRight`, `threeFingerDoubleTapThenSwipeUp`, `threeFingerDoubleTapThenSwipeDown`, `threeFingerDoubleTapThenSwipeLeft`, `threeFingerDoubleTapThenSwipeRight`, `threeFingerTripleTapThenSwipeUp`, `threeFingerTripleTapThenSwipeDown`, `threeFingerTripleTapThenSwipeLeft`, `threeFingerTripleTapThenSwipeRight`, `fourFingerTapThenSwipeUp`, `fourFingerTapThenSwipeDown`, `fourFingerTapThenSwipeLeft`, `fourFingerTapThenSwipeRight`, `fourFingerDoubleTapThenSwipeUp`, `fourFingerDoubleTapThenSwipeDown`, `fourFingerDoubleTapThenSwipeLeft`, `fourFingerDoubleTapThenSwipeRight`, `fourFingerTripleTapThenSwipeUp`, `fourFingerTripleTapThenSwipeDown`, `fourFingerTripleTapThenSwipeLeft`, `fourFingerTripleTapThenSwipeRight`, `twoFingerTapThenOneFingerSwipeUp`, `twoFingerTapThenOneFingerSwipeDown`, `twoFingerTapThenOneFingerSwipeLeft`, `twoFingerTapThenOneFingerSwipeRight`, `twoFingerDoubleTapThenOneFingerSwipeUp`, `twoFingerDoubleTapThenOneFingerSwipeDown`, `twoFingerDoubleTapThenOneFingerSwipeLeft`, `twoFingerDoubleTapThenOneFingerSwipeRight`, `twoFingerTripleTapThenOneFingerSwipeUp`, `twoFingerTripleTapThenOneFingerSwipeDown`, `twoFingerTripleTapThenOneFingerSwipeLeft`, `twoFingerTripleTapThenOneFingerSwipeRight`, `twoFingerPinch`, `twoFingerSpread`, `threeFingerPinch`, `threeFingerSpread`, `fourFingerPinch`, `fourFingerSpread`, `twoFingerScrub`, los gestos de mantener `holdThenTap`, `holdThenDoubleTap`, `holdThenTripleTap`, `holdThenSwipeUp`, `holdThenSwipeDown`, `holdThenSwipeLeft`, `holdThenSwipeRight`, `holdThenSwipeUpThenDown`, `holdThenSwipeDownThenUp`, `holdThenSwipeLeftThenRight`, `holdThenSwipeRightThenLeft`, `holdThenSwipeUpThenLeft`, `holdThenSwipeUpThenRight`, `holdThenSwipeDownThenLeft`, `holdThenSwipeDownThenRight`, `holdThenSwipeLeftThenUp`, `holdThenSwipeLeftThenDown`, `holdThenSwipeRightThenUp`, `holdThenSwipeRightThenDown`, `holdThenTwoFingerTap`, `holdThenTwoFingerDoubleTap`, `holdThenTwoFingerTripleTap`, `holdThenTwoFingerSwipeUp`, `holdThenTwoFingerSwipeDown`, `holdThenTwoFingerSwipeLeft`, `holdThenTwoFingerSwipeRight`, `holdThenTwoFingerSwipeUpThenDown`, `holdThenTwoFingerSwipeDownThenUp`, `holdThenTwoFingerSwipeLeftThenRight`, `holdThenTwoFingerSwipeRightThenLeft`, `holdThenTwoFingerSwipeUpThenLeft`, `holdThenTwoFingerSwipeUpThenRight`, `holdThenTwoFingerSwipeDownThenLeft`, `holdThenTwoFingerSwipeDownThenRight`, `holdThenTwoFingerSwipeLeftThenUp`, `holdThenTwoFingerSwipeLeftThenDown`, `holdThenTwoFingerSwipeRightThenUp`, `holdThenTwoFingerSwipeRightThenDown`, `holdThenThreeFingerTap`, `holdThenThreeFingerDoubleTap`, `holdThenThreeFingerTripleTap`, `holdThenThreeFingerSwipeUp`, `holdThenThreeFingerSwipeDown`, `holdThenThreeFingerSwipeLeft`, `holdThenThreeFingerSwipeRight`, `holdThenThreeFingerSwipeUpThenDown`, `holdThenThreeFingerSwipeDownThenUp`, `holdThenThreeFingerSwipeLeftThenRight`, `holdThenThreeFingerSwipeRightThenLeft`, `holdThenThreeFingerSwipeUpThenLeft`, `holdThenThreeFingerSwipeUpThenRight`, `holdThenThreeFingerSwipeDownThenLeft`, `holdThenThreeFingerSwipeDownThenRight`, `holdThenThreeFingerSwipeLeftThenUp`, `holdThenThreeFingerSwipeLeftThenDown`, `holdThenThreeFingerSwipeRightThenUp`, `holdThenThreeFingerSwipeRightThenDown`, `holdThenEdgeSwipeDownFromTop`, `holdThenEdgeSwipeUpFromBottom`, `holdThenEdgeSwipeRightFromLeft`, `holdThenEdgeSwipeLeftFromRight`, `holdThenEdgeSwipeUpAlongLeft`, `holdThenEdgeSwipeDownAlongLeft`, `holdThenEdgeSwipeUpAlongRight`, `holdThenEdgeSwipeDownAlongRight`, `holdThenEdgeSwipeLeftAlongTop`, `holdThenEdgeSwipeRightAlongTop`, `holdThenEdgeSwipeLeftAlongBottom`, `holdThenEdgeSwipeRightAlongBottom`, `holdThenCornerTapTopLeft`, `holdThenCornerDoubleTapTopLeft`, `holdThenCornerTripleTapTopLeft`, `holdThenCornerTapTopRight`, `holdThenCornerDoubleTapTopRight`, `holdThenCornerTripleTapTopRight`, `holdThenCornerTapBottomLeft`, `holdThenCornerDoubleTapBottomLeft`, `holdThenCornerTripleTapBottomLeft`, `holdThenCornerTapBottomRight`, `holdThenCornerDoubleTapBottomRight`, `holdThenCornerTripleTapBottomRight`, `holdThenTwoFingerRotateClockwise`, `holdThenTwoFingerRotateCounterclockwise`, los mismos gestos de mantener con el dedo mantenido en una mitad o en un cuarto de la pantalla, cuyo nombre lleva `holdInTopHalf`, `holdInBottomHalf`, `holdInLeftHalf`, `holdInRightHalf`, `holdInTopLeftQuarter`, `holdInTopRightQuarter`, `holdInBottomLeftQuarter` o `holdInBottomRightQuarter` en lugar de `hold`, como `holdInTopHalfThenSwipeRight`, los gestos de deslizar y mantener `swipeUpAndHold`, `swipeDownAndHold`, `swipeLeftAndHold`, `swipeRightAndHold`, `swipeUpThenDownAndHold`, `swipeDownThenUpAndHold`, `swipeLeftThenRightAndHold`, `swipeRightThenLeftAndHold`, `swipeUpThenLeftAndHold`, `swipeUpThenRightAndHold`, `swipeDownThenLeftAndHold`, `swipeDownThenRightAndHold`, `swipeLeftThenUpAndHold`, `swipeLeftThenDownAndHold`, `swipeRightThenUpAndHold` y `swipeRightThenDownAndHold`, los deslizamientos de tres partes, con nombres que siguen el mismo esquema, como `swipeRightThenUpThenRight` y `swipeUpThenDownThenUp`, y los deslizamientos de dos trazos, como `swipeRightLiftSwipeUp`, `swipeDownLiftSwipeDown`, `swipeUpThenLeftLiftSwipeRight` y `swipeUpLiftSwipeRightThenDown`, que además necesitan que **Tiempo entre deslizamientos de dos trazos** esté configurado. Los deslizamientos a lo largo de un borde que es un menú de borde van al menú, y también los deslizamientos hacia dentro desde ese borde mientras su menú entra desde el borde, con **Deslizar hacia dentro desde el borde** activado.

Los toques en la parte trasera y la sacudida, que SandFly lee del acelerómetro solo mientras los usa un comando o un script cargado: `backDoubleTap`, `backTripleTap`, `backQuadrupleTap` y `shake`.

## Pruebas y depuración {#testing-and-debugging}

### El registro {#the-log}

**Registro**, en la página del script, enumera lo que el script escribió con `print` y `sf.log`, todos los errores y las advertencias de SandFly, primero los más recientes, con la hora y el nivel de cada uno. Conserva las últimas 300 entradas de cada script, de hasta 4,000 caracteres cada una, desde que se inició SandFly. **Copiar registro** lo copia, primero las más antiguas; **Borrar registro** lo vacía.

SandFly también escribe en el registro:

*   "Loaded for *package*" cada vez que se carga el script, en el nivel debug.
*   Una advertencia, una sola vez, por cada hook, regla, acción o asignación que se omite porque falta un permiso, como "onFocus needs the screen permission, so it is not used".
*   Una advertencia por cada acción de regla cuyo elemento no se encuentra y, una sola vez, por cada hook de voz que tarda más que el límite de tiempo de la voz.
*   Una advertencia cuando las versiones de la API del manifiesto no corresponden a este SandFly.

Las entradas del registro llegan al registro del sistema Android, con la etiqueta `SandFlyScript`, solo en el nivel establecido en **Configuración para desarrolladores** > **Nivel de generación de registros**. Pueden contener lo que hay en la pantalla, así que el registro del script siempre las tiene y el registro del sistema no las tiene de forma predeterminada.

### Errores {#errors}

Un error en un hook, un comando, un temporizador o un callback va al registro con el lugar en el que ocurrió, como `onFocus:` o `command unread:`, el mensaje y un seguimiento de la pila (traceback). El script sigue cargado, y los demás hooks siguen funcionando. Un error mientras `main.lua` se ejecuta al cargar el script empieza con `Loading:`, y el script no se carga.

La importación rechaza un script cuyo manifiesto SandFly no puede leer, y muestra el motivo, como "The manifest needs author" o "Unknown rule fields: lable".

SandFly desactiva un script después de 5 errores en un minuto, o después de que se queda sin tiempo 3 veces en 5 minutos, dice "*nombre* se desactivó tras errores repetidos. Consulta su registro en Scripts." y escribe "Turned off after repeated errors" en el registro. También desactiva un script cuando una llamada retiene todos los scripts durante más de 20 segundos, y vuelve a iniciar los demás scripts. Vuelve a activar el script en su página después de corregirlo.

### Recargar un script {#reload-a-script}

*   Vuelve a importar el archivo con **Importar script**. El código nuevo reemplaza al anterior, y se conservan los datos guardados, las opciones y las decisiones sobre los permisos.
*   Cambia el código con **Editar código** en la página del script y selecciona **Guardar**. Se conservan las mismas cosas que con **Importar script**.
*   Desactiva y vuelve a activar el script con **Activar** en su página. El script se vuelve a cargar, y sus variables empiezan de nuevo.
*   Un script con `apps` se vuelve a cargar cada vez que su app pasa al primer plano.

### Consejos {#tips}

*   Antes de probar un script en el que todavía no confías, asigna **Activar o desactivar todos los scripts** a un gesto. Los scripts no pueden tomar el gesto al que está asignado. **Scripts** > **Desactivar todos los scripts** hace lo mismo.
*   Usa **Inspeccionar elemento enfocado**, **Copiar detalles del elemento** y **Copiar árbol de la pantalla** para encontrar los ids y los textos para las consultas. Consulta [Buscar los detalles de un elemento](#find-the-details-of-an-item).
*   Usa `print` con tablas para ver lo que recibe un hook: `sf.onScroll(function(e) print(e) end)` escribe el evento como JSON.
*   Envuelve en `pcall` las llamadas que pueden fallar, como `sf.fetch` y `sf.device.set`.
*   Haz que los hooks de voz sean cortos. Haz las partes lentas en `onAppEnter` o en un temporizador, y guarda los resultados en variables.

## Límites {#limits}

*   Un script tiene 2 segundos para cargar su archivo principal, y 2 segundos para cada llamada que recibe, como un hook o un comando. Los hooks de voz comparten 30 milisegundos. Las funciones de `onActions` y `sf.onReadingControl` tienen 250 milisegundos, y sus acciones solo se usan si responden en 50. Buscar en la pantalla cuenta para ese tiempo, y una búsqueda se detiene cuando se acaba el tiempo.
*   Una tarea que espera no usa su tiempo mientras espera; cada parte entre esperas tiene 2 segundos.
*   Un script puede usar 32 MB de memoria. `string.rep` puede crear textos de hasta 8 MB.
*   SandFly revisa el tiempo y la memoria cada 10,000 instrucciones de Lua, y detiene la llamada con un error que `pcall` no puede capturar. Una sola llamada a una biblioteca, como una búsqueda de patrones en un texto largo con varios `.-` o `.*`, se ejecuta hasta el final, así que usa patrones sencillos en los textos largos.
*   Un manifiesto puede tener hasta 500 reglas, 100 de ellas con `match`, 50 comandos, 20 entradas de navegación y 20 controles de lectura. Una regla puede tener hasta 10 acciones; una acción, hasta 10 pasos, y `read`, hasta 12 partes.
*   Un script puede agregar 200 reglas, tener a la vez 100 temporizadores, 8 solicitudes, 8 diálogos y ventanas, 2 reconocimientos de texto y 4 lecturas de widgets, y guardar 524,288 caracteres en el almacenamiento.
*   El texto para la voz y los diálogos se corta en 20,000 caracteres, el texto braille en 1,000, los mensajes del registro en 4,000 y los textos para `sf.text` en 10,000. Las claves de `sf.storage` tienen de 1 a 200 caracteres; las claves de las opciones y los ids de los comandos, hasta 64.
*   Un archivo `.lua` tiene hasta 1 MB; un archivo `.zip`, hasta 5 MB, 5 MB descomprimido y 200 archivos. `sf.readFile`, `sf.files` y los archivos de macros leen hasta 1 MB.

## Publicar un script {#publish-a-script}

Para compartir un script, súbelo al directorio de SandFly: abre su página en **Scripts** y selecciona **Subir al directorio de SandFly**. La primera cuenta que sube un `id` de manifiesto se convierte en su propietaria, cada subida necesita una `version` mayor, y se rechaza una copia de un script que ya está en el directorio. Al subirlo se quita cualquier línea `-- SandFly signature:`; el desarrollador de SandFly firma los scripts del directorio después de revisarlos, y solo las versiones firmadas actualizan automáticamente las copias instaladas.

También puedes poner el archivo `.lua` o `.zip` en un repositorio público de GitHub, GitLab, Codeberg, Gitea (gitea.com) o Bitbucket. Los usuarios agregan el repositorio, o una rama o una carpeta de él, como fuente de scripts en **Scripts** > **Fuentes de scripts** > **Agregar fuente**:

*   `github.com/owner/repository` o `github.com/owner/repository/tree/main/scripts`
*   `gitlab.com/group/repository` o `gitlab.com/group/subgroup/repository/-/tree/main/scripts`
*   `codeberg.org/owner/repository` o `codeberg.org/owner/repository/src/branch/main/scripts`
*   `gitea.com/owner/repository`, con el mismo formato que para Codeberg
*   `bitbucket.org/workspace/repository` o `bitbucket.org/workspace/repository/src/main/scripts`

Una fuente enumera hasta 200 archivos `.lua` y `.zip` que están directamente en esa carpeta. Un usuario también puede instalar un script desde un vínculo `https` al archivo.

SandFly busca una `version` más nueva de los scripts instalados una vez al día, en la fuente desde la que se instaló el script y con el mismo nombre de archivo. Un script instalado sin una fuente conocida se busca por un archivo con el nombre de su `id`, como `my-script.lua`. Con **Actualizar scripts automáticamente** activado, SandFly instala una versión más nueva sin preguntar cuando tiene el mismo `author`, no necesita permisos nuevos, corresponde a la versión de la API de este SandFly y viene de la fuente del script. Las demás versiones más nuevas aparecen en **Actualizaciones** en la pantalla **Scripts**, y se instalan después del diálogo de instalación, que enumera los permisos nuevos y advierte cuando cambió el autor.

SandFly firma los scripts de su propio repositorio, [aaron-gh/sandfly-scripts](https://github.com/aaron-gh/sandfly-scripts). La firma es la última línea de `main.lua`, empieza con `-- SandFly signature:` y abarca todos los archivos del script. El diálogo de instalación muestra **Firmado por SandFly.** para un script firmado, indica que la firma no coincide para un script firmado que se cambió después de firmarlo, y muestra **No firmado por SandFly.** para los demás scripts. Una versión más nueva del repositorio de SandFly se instala sin preguntar solo si SandFly la firmó.

## El generador de scripts {#the-script-builder}

**Scripts** > **Script nuevo** crea un script sin código, con apps, reglas, controles de lectura, comandos, activadores, cambios de voz, opciones y código Lua. El capítulo [Scripts y etiquetas personalizadas](user-guide/en/21-scripts.md) de la guía del usuario de SandFly lo describe, en **Crear un script**. Para quienes escriben scripts:

*   Un script creado con el generador es un script común. El generador escribe `main.lua` con el manifiesto, una línea de Lua por cada comando, activador y cambio de voz, y el texto de **Código** > **Código Lua** al final. Guarda los pasos de cada comando y cada activador en un archivo de `macros/`, que se ejecuta con [`sf.macros.run`](#macros).
*   El generador agrega al manifiesto los permisos que necesitan sus partes. **Código** > **Permisos adicionales** agrega otros, como `java`. El código Lua se revisa en busca de errores de sintaxis antes de guardarlo.
*   Un cambio que produce un manifiesto que SandFly rechaza, como reglas en un script que se carga a pedido, no se guarda, y SandFly muestra el motivo.
*   **Copiar al generador de scripts**, en la página de un script que no se creó en el generador, crea una copia en el generador, con su manifiesto como partes del generador, su código como código Lua y sus demás archivos.
*   **Exportar script** guarda un script del generador como un archivo `.zip`, que **Importar script** instala y que se puede seguir editando en el generador.
*   **Crear un script con SandFly Pro** y **Cambiar con SandFly Pro** escriben un script del generador a partir de una descripción. Hasta que el usuario selecciona **Aceptar**, el script se ejecuta sin los permisos `network`, `files` y `java`.

## Scripts de ejemplo {#example-scripts}

Los ejemplos están en [docs/scripting/examples](scripting/examples):

*   [example-plugin.lua](scripting/examples/example-plugin.lua): dice el nombre de cada app a la que cambias y cuenta cuántas veces se abre cada app. Muestra `onAppEnter`, `sf.storage` y las opciones de tipo interruptor. Viene con SandFly: **Scripts** > **Agregar el script de ejemplo** lo instala.
*   [notepad.lua](scripting/examples/notepad.lua): un bloc de notas en ventanas de SandFly, que se abre desde el menú de SandFly o con el modificador de SandFly y la N. Muestra `sf.ui.window`, las listas `items` con acciones, `sf.ui.confirm` sobre una ventana y el almacenamiento.
*   [wikipedia-search.lua](scripting/examples/wikipedia-search.lua): busca en Wikipedia y abre el artículo elegido. Muestra un script que se carga a pedido, `sf.ui.prompt`, `sf.fetch` con JSON, `sf.ui.choose` y `sf.system.openUrl`.
*   [talking-clock.lua](scripting/examples/talking-clock.lua): dice la hora cada hora o cada media hora, y con un comando. Muestra `keepLoaded`, las opciones de tipo lista, `onSettingChange` y los temporizadores.
