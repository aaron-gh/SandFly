# Archivos de elementos de SandFly

Un archivo de elementos contiene elementos de SandFly: macros, perfiles de gestos, mapas de teclas, gestos y combinaciones de teclas en apps, perfiles de configuración, entradas de diccionario, caracteres braille personalizados y comandos por voz personalizados. Los archivos de elementos se pueden exportar, compartir, editar, escribir a mano o escribir con un chat de IA, e importar en cualquier teléfono con SandFly.

Un archivo de elementos no es un archivo de configuración. Copia de seguridad y restauración > Exportar configuración escribe todas las opciones; un archivo de elementos contiene solo los elementos que tiene.

## Exportar e importar {#export-and-import}

Cada pantalla de elementos tiene Exportar a archivo e Importar desde archivo. Exportar a archivo en una pantalla de lista escribe todos los elementos de la lista; Exportar a archivo en la pantalla de un elemento escribe solo ese elemento.

| Elementos | Pantalla |
| --- | --- |
| Macros | Configuración > Macros |
| Gestos | Configuración > Gestos (exporta la distribución de gestos en uso como un perfil de gestos) |
| Perfiles de gestos | Configuración > Gestos > Perfiles de gestos |
| Gestos en apps | Configuración > Gestos > Gestos en apps |
| Combinaciones de teclas en apps | Configuración > Combinaciones de teclas > Combinaciones de teclas en apps |
| Mapas de teclas | Configuración > Combinaciones de teclas (exporta el mapa de teclas en uso) |
| Perfiles de configuración | Configuración > Perfiles de configuración |
| Diccionario de voz | Configuración > Voz > Diccionario de voz |
| Diccionario de símbolos | Configuración > Voz > Diccionario de símbolos |
| Diccionario braille | Configuración > Braille > Diccionario braille |
| Caracteres braille personalizados | Configuración > Braille > Teclado braille > Caracteres braille personalizados |
| Comandos por voz personalizados | Configuración > Comandos por voz |

Importar desde archivo en cualquiera de estas pantallas importa todo lo que hay en el archivo. Un elemento importado reemplaza al elemento del mismo tipo con el mismo nombre, sin distinguir mayúsculas de minúsculas; los demás elementos se mantienen. Las entradas de diccionario reemplazan a las entradas con el mismo texto que buscar en la misma app. Los caracteres braille personalizados reemplazan a los que tienen el mismo texto en la misma tabla braille. Los comandos por voz personalizados reemplazan a los que tienen la misma frase.

Después de importar, SandFly enumera lo que omitió: comandos, gestos, teclas y opciones desconocidos, entradas sin nombre y expresiones regulares que rechaza.

Copia de seguridad y restauración > Referencia del formato de archivo de exportación escribe este documento seguido de los gestos, comandos, teclas, teclados y opciones del teléfono, con el valor que tiene ahora cada opción. Dale ese archivo a un chat de IA junto con una descripción de los elementos que debe escribir.

## El archivo {#the-file}

Un archivo de elementos es un objeto JSON. `format` es `"sandfly-items"` y `version` es `1`. Cada tipo de elemento es una lista con su propio nombre. Un archivo puede tener cualquiera de las listas, en cualquier orden. Un archivo que se sube al directorio de SandFly también puede tener un texto `description`, que el directorio muestra; al importar se ignora.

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

El texto que hay antes del primer `{` y después del último `}` se ignora, así que una respuesta copiada de un chat de IA con su bloque de código se puede guardar e importar tal cual. Se permiten comentarios que empiezan con `//` o `#`. Un archivo puede tener como máximo 2 MB, con como máximo 1,000 elementos en cada lista.

## Comandos {#commands}

Los gestos, las combinaciones de teclas, los pasos de las macros y los comandos por voz ejecutan comandos. Un comando se escribe como su valor, como `"READ_FROM_TOP"` o `"NEXT"`. La referencia del formato de archivo enumera el valor y el nombre de cada comando del teléfono. `"UNASSIGNED"` no ejecuta nada, para que un gesto o unas teclas no hagan nada en una app o un perfil.

Un comando Abrir app es `"OPEN_APP:"` seguido del nombre de paquete de la app, como `"OPEN_APP:com.google.android.gm"`, o del componente que enumera la referencia del formato de archivo. La app tiene que estar instalada cuando se importa el archivo.

El comando de una macro es `"MACRO:"` seguido del `id` de la macro en el archivo, o de su nombre: `"MACRO:Open mail"`. El comando de un perfil de gestos es `"GESTURE_PROFILE:"` seguido de su `id` o su nombre; `"GESTURE_PROFILE:"` solo cambia a Predeterminado. Los archivos exportados usan IDs e incluyen las macros que ejecutan sus elementos.

## Gestos {#gestures}

Un gesto se escribe como su clave, como `"pref_shortcut_up"` para Deslizar hacia arriba. La referencia del formato de archivo enumera la clave y el nombre de cada gesto.

## Combinaciones de teclas {#keyboard-shortcuts}

Una combinación de teclas se escribe como sus teclas unidas con `+`, como `"SandFly+Shift+Right"` o `"Ctrl+Alt+H"`. `SandFly` es la tecla de SandFly del mapa de teclas. Los modificadores son `Shift`, `Ctrl`, `Alt`, `Meta`, `Sym` y `Fn`. Una tecla es una letra, un dígito o un nombre: `Left`, `Right`, `Up`, `Down`, `Center`, `Enter`, `Space`, `Backspace`, `Delete`, `Escape`, `Tab`, `PageUp`, `PageDown`, `Home`, `End`, `Insert`, `Menu`, `Grave`, `Minus`, `Equals`, `LeftBracket`, `RightBracket`, `Backslash`, `Semicolon`, `Apostrophe`, `Comma`, `Period`, `Slash`, o el nombre que Android le da a la tecla sin `KEYCODE_`, como `F5` o `Numpad_5`. Los nombres no distinguen mayúsculas de minúsculas.

Una combinación que solo funciona mientras se edita un campo de texto termina con `while editing`, como `"Ctrl+B while editing"`, y una que solo funciona en el modo de navegación termina con `in browse mode`, como `"B in browse mode"`.

Una secuencia, como en el mapa de teclas de SandFly, tiene sus primeras teclas, una coma y la segunda tecla: `"SandFly+O, H"`. La tecla de SandFly presionada dos veces es `"SandFly twice"`.

El mapa de teléfono con teclado también acepta pulsaciones. Las teclas modificadoras presionadas solas terminan con `alone`: `"SandFly alone"`, `"SandFly+Shift alone"`. Una tecla o unas teclas modificadoras presionadas dos veces seguidas terminan con `twice`: `"Enter twice"`, `"Alt alone twice"`. Las teclas mantenidas presionadas terminan con `held`: teclas modificadoras solas, `"Alt+Shift held"`, o una tecla, `"K held"`, que fuera de la escritura ejecuta su combinación cuando se mantiene presionada y la combinación propia de la tecla cuando se presiona brevemente.

## Macros {#macros}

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

`id` es opcional; los demás elementos del archivo pueden nombrar la macro con él. `condition` es opcional; sin ella, la macro siempre se ejecuta. `app` es opcional: el nombre de paquete de la app en la que se ejecuta la macro, como `"com.whatsapp"`; sin él, la macro se ejecuta en todas las apps. Una macro sin `app` cuya `condition` tiene una prueba `app` que no está invertida, y ningún `"or"`, recibe el paquete de esa prueba como su `app`. `"actions": true` muestra la macro en el menú Acciones de los elementos de su app, o de todas las apps. `actionsCondition` es opcional, una condición como `condition`: con ella, la macro aparece en el menú Acciones solo mientras se cumple la condición, como `[{ "test": "focused", "label": "Send", "not": true }]`. `"silentStop": true` detiene la macro sin decir nada cuando no se encuentra el elemento de un paso o cuando se agota el tiempo de espera de un `wait_until`. `folder` es opcional: el nombre de la carpeta en la que aparece la macro en la pantalla **Macros**, entre las carpetas de su app o de todas las apps, como `"Messages"`. Una macro sin `folder` se queda en la carpeta de la macro que reemplaza. `onConnect` y `onDisconnect` son opcionales: la macro se ejecuta cuando se conecta o se desconecta una salida de audio, `{ "kind": "any" }`, `"bluetooth"`, `"wired"`, o `{ "kind": "named", "name": "Pixel Buds" }` para la salida con ese nombre, sin distinguir mayúsculas de minúsculas.

Pasos, según `type`:

| Tipo | Campos | Qué hace |
| --- | --- | --- |
| `command` | `command` | Ejecuta un comando |
| `wait` | `ms` | Espera, hasta 600000 ms |
| `tap` | `label`, `timeout`, `regex`, `field`, `kind` | Presiona el elemento cuyo texto contiene `label` |
| `tap_position` | `x`, `y` | Presiona la pantalla en `x`, `y`, en píxeles desde la esquina superior izquierda |
| `touch_hold` | `label`, `hold`, `slide`, `distance`, `timeout`, `regex`, `field`, `kind` | Toca el centro del elemento y lo mantiene durante `hold` ms; luego desliza `distance` dp hacia `slide`, si está definido, y levanta el dedo |
| `focus_item` | `label`, `timeout`, `regex`, `field`, `kind` | Mueve el foco de accesibilidad al elemento |
| `speak_item` | `label`, `timeout`, `regex`, `field`, `kind` | Lee el elemento |
| `act_item` | `act`, `label`, `times`, `timeout`, `regex`, `field`, `kind` | Mantiene presionado o desplaza el elemento `times` veces, de 1 a 1000: `act` es `"long_press"`, `"scroll_forward"` o `"scroll_backward"`. Un desplazamiento sin `label` desplaza la lista más grande de la pantalla |
| `speak_text` | `text` | Lee el texto |
| `open_app` | `app` | Abre una app: su comando Abrir app |
| `type_text` | `text`, `replace` | Escribe el texto en el campo enfocado; `replace` reemplaza su texto |
| `do` | `do`, `text`, `name`, `number` | Hace lo que nombra `do`; consulta [Pasos de tipo do](#do-steps) |
| `if` | `condition` | Ejecuta los pasos hasta el siguiente `else_if`, `else` o `end_if` cuando se cumple la condición |
| `else_if` | `condition` | |
| `else` | | |
| `end_if` | | |
| `repeat` | `count` | Repite los pasos hasta `end_repeat`, hasta 1000 veces |
| `repeat_while` | `condition` | Repite los pasos hasta `end_repeat` mientras se cumple la condición |
| `end_repeat` | | |
| `exit_loop` | | Sale de la repetición |
| `stop` | | Detiene la macro |
| `wait_until` | `condition`, `timeout` | Espera hasta que se cumple la condición; la macro se detiene después de `timeout` ms, de 500 a 600000; 10000 de forma predeterminada |

`timeout` de `tap`, `touch_hold`, `focus_item`, `speak_item` y `act_item` es cuánto tiempo se espera el elemento, de 500 a 60000 ms; 3000 de forma predeterminada. `label` se busca en cualquier parte del texto, la descripción, la sugerencia, el estado o la información sobre herramientas del elemento, sin distinguir mayúsculas de minúsculas. Con `"regex": true` es una expresión regular. `field` limita la búsqueda a `"text"`, `"description"`, `"hint"`, `"state"`, `"tooltip"` o `"id"` (el ID de recurso). `kind` la limita a elementos de ese tipo, igual que `kind` de la prueba `item`; sin él, cualquier tipo. `x` e `y` de `tap_position` van de 0 a 10000; el paso falla cuando la posición está fuera de la pantalla. `hold` de `touch_hold` va de 100 a 600000 ms; 1000 de forma predeterminada. `slide` es `"up"`, `"down"`, `"left"` o `"right"`; sin él, el dedo se levanta donde está. `distance` va de 1 a 1000 dp; 100 de forma predeterminada; el final del deslizamiento se mantiene dentro de la pantalla. El comando Decir coordenadas dice y copia la posición del centro del elemento enfocado. Una macro tiene como máximo 200 pasos.

Una condición es una lista de pruebas. Las pruebas se unen con "y"; una prueba con `"or": true` empieza un grupo nuevo unido con "o". `"not": true` invierte una prueba. Una condición tiene como máximo 20 pruebas.

| Prueba | Campos | Se cumple cuando |
| --- | --- | --- |
| `item` | `label`, `kind`, `regex`, `field` | Un elemento de la pantalla contiene `label` |
| `focused` | `label`, `kind`, `regex`, `field` | El elemento enfocado, o un elemento dentro de él, contiene `label`; un `label` vacío con un `kind` coincide con cualquier elemento de ese tipo |
| `focus_inside` | `label`, `regex`, `field` | El elemento enfocado es, o está dentro de, un elemento cuyo propio texto contiene `label`, como un reproductor de video que se encuentra por su ID de recurso |
| `value` | `name`, `label`, `regex` | El valor `name` contiene `label`, sin distinguir mayúsculas de minúsculas; un `label` vacío coincide con cualquier valor que no esté vacío |
| `app` | `package` | La app de la ventana activa es `package` |
| `keyboard` | | Se muestra el teclado en pantalla |
| `locked` | | Se muestra la pantalla de bloqueo |

`kind` es opcional: `clickable`, `long_clickable`, `editable`, `scrollable`, `adjustable`, `checkable`, `checked`, `selected`, `heading` o `enabled`. `clickable`, `long_clickable` y `checked` también tienen en cuenta un elemento unos pocos niveles alrededor del que tiene el texto; `checked` también tiene en cuenta un interruptor o una casilla de verificación marcados en la fila en la que está el texto.

### Pasos de tipo do {#do-steps}

Un paso `do` hace lo que nombra su campo `do`. `text`, `name` y `number` contienen lo que necesita:

| `do` | Campos | Qué hace |
| --- | --- | --- |
| `play_sound` | `text` | Reproduce un sonido de SandFly: `focus`, `actionable`, `click`, `longClick`, `scroll`, `listEnter`, `listExit`, `end`, `enter`, `typo` o `beep` |
| `vibrate` | `number` | Vibra durante `number` ms, de 1 a 5000 |
| `play_tone` | `number` | Reproduce un tono de `number` Hz, de 20 a 20000 |
| `copy_text` | `text` | Copia el texto al portapapeles |
| `open_link` | `text` | Abre la dirección; `http`, `https`, `mailto`, `tel`, `sms`, `smsto`, `geo` o `market` |
| `open_settings` | `text` | Abre una página de la configuración de Android, como `wifi`, `bluetooth`, `accessibility` o `battery` |
| `share_text` | `text` | Comparte el texto |
| `set_volume` | `name`, `number` | Establece el volumen de `name`, `media` de forma predeterminada, en `number` por ciento: `media`, `ring`, `notification`, `alarm`, `call`, `system` o `accessibility` |
| `set_ringer` | `text` | Establece el modo de timbre: `normal`, `vibrate` o `silent` |
| `press_keys` | `text` | Presiona teclas, separadas por espacios o comas, como `"tab enter"`, a través de Shizuku |
| `show_message` | `text` | Muestra el texto en un diálogo y espera hasta que se cierre |
| `set_value` | `name`, `text` | Guarda el texto como el valor `name` |
| `fetch` | `name`, `text` | Descarga la dirección y guarda la página como el valor `name` |
| `translate` | `name`, `text` | Traduce el texto y guarda la traducción como el valor `name` |
| `ask_ai` | `name`, `text` | Envía el texto al servicio de IA en uso y guarda la respuesta como el valor `name` |
| `device_control` | `name`, `text` | Cambia una opción del dispositivo, como `wifi`, `flashlight` o `brightness`. Un interruptor acepta `on`, `off` o `toggle`; un control deslizante, un número, un porcentaje o `+1` o `-1`; una opción de lista, una de sus opciones o `next` |
| `media` | `text` | Presiona una tecla multimedia: `playPause`, `play`, `pause`, `next`, `previous`, `stop`, `rewind` o `fastForward` |
| `set_timer` | `number`, `text` | Pone un temporizador de `number` segundos, con la etiqueta `text` |
| `set_alarm` | `number`, `text` | Pone una alarma a `number` minutos después de la medianoche, con la etiqueta `text` |
| `call` | `text` | Llama al número |
| `send_message` | `name`, `text` | Abre un mensaje de texto con `text` para el número `name`, listo para enviar |
| `open_camera` | `text` | Abre la cámara, para un video con `video` |

Un nombre de valor tiene de 1 a 64 letras, dígitos, puntos, guiones o guiones bajos. En el texto de los pasos `do`, `speak_text` y `type_text`, `{name}` se reemplaza por el valor `name`. Valores que tiene cada ejecución: `{item}` (el elemento enfocado), `{clipboard}`, `{time}`, `{date}`, `{battery}`, `{audio}` (las salidas de audio conectadas) y `{device.wifi}` y similares (el estado de una opción del dispositivo). Una ejecución iniciada por `onConnect` o `onDisconnect` también tiene `{audio.device}`, `{audio.type}` y `{audio.connected}`. Se guardan hasta 200 valores, de 10000 caracteres cada uno.

## Perfiles de gestos {#gesture-profiles}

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

Un gesto que no está en `gestures` ejecuta lo que ejecuta sin el perfil. `swipesBeforeLift` es opcional: Reconocer deslizamientos antes de levantar el dedo en este perfil. `swipeHoldOnLift` y `heldTouchExplores` también son opcionales: Ejecutar deslizar y mantener después de levantar y Explorar después de gestos que se ejecutan antes de levantar en este perfil. Un gesto con el valor `"DEFAULT"` o `""` se omite. El nombre Predeterminado está reservado.

Exportar a archivo en la pantalla Gestos escribe la distribución de gestos en uso como un perfil de gestos, con el nombre de la distribución y con todos los gestos. Importar desde archivo en la pantalla Gestos les da los gestos del primer perfil de gestos del archivo a la distribución de gestos en uso, en lugar de agregar un perfil; los gestos que no están conservan sus comandos, y `swipesBeforeLift` y los demás perfiles no se leen.

## Mapas de teclas {#keymaps}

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

Un mapa de teclas importado es un mapa de teclas personalizado; selecciónalo en Configuración > Combinaciones de teclas > Seleccionar un mapa de teclas. Los comandos que no están en `shortcuts` no tienen combinación de teclas en él, así que empieza desde un mapa de teclas exportado para cambiar unas pocas combinaciones. Cada comando tiene una combinación, y dos comandos no pueden tener las mismas teclas.

`sandFlyKey` es `Meta`, `Alt`, `Ctrl+Alt`, `Ctrl+Meta`, `Insert`, `Numpad Insert`, `Sym`, `Right Alt`, `Ctrl`, `Right Shift` o `Fn`; `Meta` de forma predeterminada. `sequences` indica si las combinaciones pueden ser secuencias. `arrowsNavigate` indica si las teclas de flecha y otras combinaciones sin la tecla de SandFly funcionan fuera del modo de navegación, como en NVDA. `plainKeys` es opcional, `false` de forma predeterminada: indica si la tecla de SandFly junto con una combinación que no la lleva ejecuta esa combinación en cualquier lugar, también en los campos de texto, como en el mapa de teléfono con teclado. Estos tres son los valores predeterminados del mapa de teclas; al exportar se escriben los valores en uso.

`behavior` es opcional: las opciones de **Comportamiento del mapa de teclas** que el mapa de teclas tiene propias. Las opciones que no están toman **Valores para todos los mapas de teclas**. Sus campos son:

- `text_fields`: **Empezar a editar campos de texto**, `on_reaching`, `on_tab_or_activation` u `on_activation`.
- `keys`: **Teclas sin la tecla de SandFly**, `browse_mode`, `outside_editing`, `desktop` o `keyboard_phone`.
- `sequences`: **Combinaciones de dos teclas seguidas**, `on` u `off`.
- `presses`: **Presionar dos veces y teclas mantenidas**, `on` u `off`.

```json
"behavior": { "text_fields": "on_activation", "keys": "desktop" }
```

## Gestos y combinaciones de teclas en apps {#gestures-and-keyboard-shortcuts-in-apps}

```json
{
  "package": "org.telegram.messenger",
  "name": "Telegram",
  "gestures": { "pref_shortcut_up": "MACRO:Open mail" },
  "keys": { "Ctrl+Enter": "UNASSIGNED", "SandFly+M": "READ_FROM_TOP" }
}
```

Cada elemento es una app, identificada por su nombre de paquete, y reemplaza lo que tenía esa app. En `keys`, las teclas sin `SandFly` funcionan sin la tecla de SandFly. `swipeHoldOnLift` y `heldTouchExplores` son opcionales, como en los perfiles de gestos, para esa app.

## Perfiles de configuración {#settings-profiles}

```json
{
  "name": "Reading",
  "apps": ["com.amazon.kindle"],
  "web": false,
  "reading": true,
  "editing": false,
  "selection": false,
  "keyboards": ["com.example.keyboard/.KeyboardService"],
  "settings": {
    "pref_vibration": false,
    "pref_soundback": true
  }
}
```

`apps`, `web`, `reading`, `editing`, `selection` y `keyboards` indican cuándo se usa el perfil sin que se haya elegido: en esas apps, en contenido web, durante la lectura continua, mientras se edita texto, mientras el modo de selección está activado y mientras se muestra uno de esos teclados. Los teclados son IDs de método de entrada, como los muestra la lista de teclados de este teléfono.

`settings` contiene cada opción que establece el perfil, por su clave, con un valor del tipo que la referencia del formato de archivo muestra para ella en ese momento: `true` o `false`, un número, texto entre comillas o una lista de textos. Una opción que se guarda como texto, como una opción de una lista, acepta texto: `"1.5"`, no `1.5`. `null` devuelve una opción a su valor predeterminado mientras se usa el perfil. Las opciones del teclado braille y de la pantalla braille llevan su archivo antes de la clave, como las muestra la referencia: `"braille_keyboard/key"`.

Las claves de API, SandFly Pro y el estado del teléfono, como qué instructivos ya se mostraron, no pueden estar en un perfil.

## Diccionarios {#dictionaries}

`speechDictionary`, `symbolDictionary` y `brailleDictionary` son listas de entradas:

```json
{ "find": "btw", "replace": "by the way", "regex": false, "wholeWord": true, "app": "", "appName": "" }
```

`find` tiene de 1 a 1000 caracteres. `replace` es obligatorio, tiene como máximo 10000 caracteres y puede estar vacío, lo que quita el texto. `regex` y `wholeWord` son opcionales, `false` y `true` de forma predeterminada, y el diccionario de símbolos no tiene ninguno de los dos. `app` es un nombre de paquete, para una entrada que se usa en una sola app; vacío para todas las apps. En el diccionario de voz, `engine` es el nombre de paquete de un motor de texto a voz, para una entrada que se usa solo con ese motor; si falta o está vacío, para todos los motores. Se rechazan las expresiones regulares que repiten un grupo que tiene dentro una repetición o alternativas, como `(a+)+`. El diccionario de símbolos tiene como máximo 500 entradas, y los diccionarios de voz y braille, como máximo 5000 después de una importación.

## Caracteres braille personalizados {#custom-braille-characters}

`brailleCharacters` es una lista de textos que se escriben con las celdas braille que elijas, cada uno en una tabla braille:

```json
{ "text": ")", "cells": "56-2356", "table": "POLISH" }
```

`text` tiene de 1 a 50 caracteres. `cells` son los números de los puntos de cada celda, de 1 a 8, con las celdas separadas por guiones, espacios o barras; como máximo 20 celdas. `table` es el nombre en clave de la tabla braille, como `"POLISH"`, `"POLISH_COMP8"`, `"UEB"` o `"GERMAN"`; un archivo exportado desde Caracteres braille personalizados muestra los nombres en clave de las tablas en uso. Se guardan como máximo 500 caracteres braille personalizados.

## Comandos por voz personalizados {#custom-voice-commands}

```json
{ "phrase": "open mail", "command": "MACRO:Open mail" }
```

`phrase` tiene como máximo 200 caracteres. Se guardan como máximo 500 comandos por voz personalizados.
