## Sonido, vibración y salida de audio {#sound}

SandFly reproduce un sonido y una vibración para acciones y eventos, como mover el foco, activar un elemento, desplazarse y abrir una ventana. **Sonido y vibración**, en la configuración de SandFly, activa y desactiva los sonidos y las vibraciones, establece su volumen y su fuerza, y contiene los temas de sonido y los sonidos de controles. **Salida de audio** establece dónde se reproducen la voz y los sonidos, a qué volumen, y qué pasa con el resto del audio y con las llamadas mientras SandFly está activado.

Para el motor de voz, las voces, la velocidad de habla, el volumen de la voz y los efectos de voz, consulta [](#speech). Para las teclas de volumen y **Respuesta al cambiar el volumen**, consulta [](#buttons).

### Activar o desactivar los sonidos {#sound-feedback}

El grupo **Sonidos** de **Sonido y vibración** tiene estas opciones:

- **Respuesta de sonido**: reproduce los sonidos de SandFly. Está activada de forma predeterminada. Si la desactivas, las vibraciones se siguen reproduciendo.
- **Volumen de la respuesta**: el volumen de los sonidos, de 5 a 100 por ciento en pasos de 5. El valor predeterminado es 50 por ciento. Activa el control deslizante para ingresar un porcentaje exacto.
- **Temas de sonido**: abre los temas de sonido instalados, los sonidos de controles y el audio 3D. Consulta [](#sound-themes).
- **Los sonidos de diálogos y ventanas emergentes reemplazan Cambio de ventana**: cuando el tema de sonido reproduce **Diálogo abierto**, **Ventana emergente abierta** o **Ventana emergente cerrada** para una ventana nueva, el sonido **Cambio de ventana** no se reproduce para ella. La vibración de **Cambio de ventana** sigue reproduciéndose. Desactivada de forma predeterminada. Consulta [](#sound-themes-event-sounds).

El comando **Activar o desactivar las respuestas de sonido (íconos sonoros)**, del grupo de comandos **Voz**, activa o desactiva **Respuesta de sonido**. Tiene una combinación de teclas predeterminada. Consulta [](#appendix-keyboard-shortcuts).

Para desactivar un solo sonido y mantener el resto, consulta [](#sound-individual).

### Cambiar la vibración {#sound-vibration}

El grupo **Vibración** de **Sonido y vibración** tiene estas opciones. En los dispositivos sin motor de vibración, el grupo no aparece.

- **Vibración**: reproduce las vibraciones de SandFly. Está activada de forma predeterminada. Si la desactivas, los sonidos se siguen reproduciendo.
- **Fuerza de vibración**: la fuerza de las vibraciones, de 1 a 200 por ciento. El valor predeterminado es 100 por ciento. Activa el control deslizante para ingresar un porcentaje exacto. La opción aparece solo en los dispositivos cuyo motor de vibración puede variar la fuerza.
- **Tipo de vibración**: cómo se reproducen las vibraciones. La lista muestra solo los tipos que puede reproducir el motor de vibración, y la opción se oculta cuando hay un solo tipo disponible. Hasta que elijas un tipo, SandFly usa el primero de la lista.
  - **Efectos hápticos**: efectos compuestos, como clics y tics, en Android 11 y versiones posteriores con un motor de vibración compatible.
  - **Pulsos**: vibraciones de fuerza variable, en los motores de vibración que pueden variar la fuerza.
  - **Encendido y apagado**: el motor de vibración se enciende y se apaga a fuerza máxima. Todos los motores de vibración pueden reproducir este tipo.
  - **Clic fuerte**: cada vibración se reproduce como el clic fuerte predefinido de Android, en lugar de su patrón. Las vibraciones desactivadas siguen desactivadas. **Fuerza de vibración** no se aplica. En Android 10 y versiones posteriores.

Si las vibraciones se sienten débiles con **Efectos hápticos**, elige **Pulsos** y aumenta **Fuerza de vibración**.

Las vibraciones de SandFly se reproducen como vibraciones de accesibilidad, así que la intensidad de vibración táctil de la configuración de Android también cambia su fuerza.

El comando **Vibración**, del grupo de comandos **Voz**, activa o desactiva **Vibración**. Consulta [](#commands).

### Sonidos y vibraciones {#sound-events}

Cada sonido tiene su propia vibración, que se reproduce junto con el sonido y también con **Respuesta de sonido** desactivada. Puedes desactivar todos los sonidos y seguir distinguiendo las acciones por la vibración. Algunas vibraciones, como la vibración de anuncio y las del teclado braille, se reproducen sin sonido.

Los sonidos, con los nombres que aparecen en **Sonidos y vibraciones individuales** y en la lista de sonidos de un tema:

| Sonido | Se reproduce cuando |
| --- | --- |
| **Enfoque en un elemento** | El foco se mueve a un elemento. |
| **Enfoque en un elemento accionable** | El foco se mueve a un elemento que puedes activar. |
| **Acciones disponibles** | El foco se mueve a un elemento con acciones propias de su app, como Responder en un mensaje de chat. Consulta [](#sound-actions-available). |
| **Tocar un área vacía** | El dedo toca una parte de la pantalla sin elementos. |
| **Clic** | Se activa un elemento. Las teclas de los teclados en pantalla no reproducen sonido ni vibración de clic. |
| **Mantener presionado** | Se mantiene presionado un elemento. |
| **Arrastre iniciado**, **Elemento arrastrado soltado** y **Arrastre cancelado** | Una app inicia, suelta o cancela un arrastre, con **Verbosidad** > **Anunciar arrastrar y soltar** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. Solo lo informan las apps que usan la función de arrastrar y soltar de Android, en Android 12L y versiones posteriores. No tiene vibración integrada. |
| **Desplazamiento** | Se desplaza una lista. |
| **Progreso cambiado** | Avanza una barra de progreso que sigue SandFly, como la enfocada. Su tono sube con el progreso. Se reproduce como máximo cada 250 ms. No tiene vibración integrada. |
| **Entrar a una lista** y **Salir de una lista** | El foco entra a una lista o sale de ella. |
| **Acción completada o final alcanzado** | Se completa una acción, o el foco llega al final de una lista. |
| **Cambio de ventana** | Se abre una ventana o una pantalla nueva. |
| **Siguiente control de lectura** y **Control de lectura anterior** | Se selecciona otro control de lectura. |
| **Gesto de borde inferior**, **Gesto de borde medio** y **Gesto de borde superior** | Las etapas de un gesto de borde. No en relojes. |
| **Punto de inserción movido** | Moverse por carácter, palabra, línea o párrafo mueve el cursor en un campo de texto que estás editando. |
| **Salto de columna** y **Salto de columna hacia atrás** | Un deslizamiento mueve el foco a un elemento de una fila de abajo o de arriba. |
| **Navegación circular** | Un deslizamiento pasa del último elemento al primero, o del primero al último. Consulta [](#reading-wrap). |
| **Tarea del agente iniciada**, **Tarea del agente completada**, **Pregunta del agente**, **Agente detenido ante una acción sensible** y **Tarea del agente fallida** | El agente de SandFly Pro. Solo en las compilaciones con SandFly Pro. Consulta [](#pro). |
| **Error de ortografía** | Una palabra mal escrita. |
| **Vínculo** | Un vínculo en el texto. |
| **Texto con formato** | Texto con formato, como negrita. |
| **Campo de contraseña** | El foco pasa a un campo de contraseña. Se reproduce con el sonido de foco. No tiene vibración integrada. |
| **Campo obligatorio** | El foco pasa a un campo que la app marca como obligatorio, en Android 16 y versiones posteriores. Se reproduce con el sonido de foco. No tiene vibración integrada. |
| **Emoji** | Después de un emoji, con **Verbosidad** > **Después de los nombres de emojis** establecido en **Reproducir un sonido**. No tiene vibración integrada; un tema de sonido puede darle una. Consulta [](#verbosity-emoji). |
| **Pantalla apagada** y **Pantalla encendida** | La pantalla se apaga o se enciende, en todos los modos de timbre. **Pantalla apagada** se reproduce con **Verbosidad** > **Encendido y apagado de pantalla** > **Pantalla apagada** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. **Pantalla encendida** se reproduce cuando se enciende la pantalla, antes de desbloquear el teléfono. No en relojes. Consulta [](#verbosity-screen-on-off). |
| **Desbloqueo** | Se desbloquea el teléfono, con **Verbosidad** > **Encendido y apagado de pantalla** > **Dispositivo desbloqueado** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. No tiene sonido ni vibración integrados; un tema de sonido puede darle ambos. No en relojes. |
| **Pantalla oculta** y **Pantalla visible** | Se oculta la pantalla o se vuelve a mostrar. Consulta [](#display). |
| **Cargando** | Se está cargando una descripción u otro resultado. |
| **Carga del modelo de IA en el dispositivo** | Se está cargando el modelo de IA en el dispositivo. |
| **Modo de navegación activado** y **Modo de navegación desactivado** | Se activa o se desactiva el modo de navegación, con **Verbosidad** > **Anunciar si el modo de navegación se activa o desactiva** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. Consulta [](#web). |
| **Teclado abierto** y **Teclado cerrado** | Se abre o se cierra un teclado en pantalla, con **Verbosidad** > **Anunciar que el teclado se muestra o se oculta** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. |
| **Notificación de SandFly** | SandFly publica una notificación en un canal de notificaciones sin sonido. |
| **Notificación descartada** y **Todas las notificaciones borradas** | Descartas una notificación, o todas con **Borrar todo** en el panel de notificaciones. Requiere el acceso a las notificaciones para SandFly. Las notificaciones que quita su app o un toque no reproducen nada. No tiene vibración integrada. |
| **Carga completa** | La batería está completamente cargada, con **Verbosidad** > **Anunciar la carga completa** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. Consulta [](#verbosity-announcements). |
| **Carga iniciada** y **Carga detenida** | Se conecta o se desconecta un cargador, con **Verbosidad** > **Anunciar el inicio o el fin de la carga** establecido en **Reproducir sonido** o en **Reproducir sonido y voz**. No tiene vibración integrada. Consulta [](#verbosity-announcements). |
| **Batería baja** | El nivel de batería baja hasta la advertencia de batería baja del teléfono. No tiene vibración integrada. |
| **Tareas rápidas finalizadas** | Las Tareas rápidas terminan porque no se hizo ningún gesto de Tareas rápidas a tiempo. Se reproduce con la vibración de clic. Consulta [](#gestures-quick-tasks). |
| **Menú circular** | Los elementos del menú circular, ocho notas. |
| **Pantalla braille conectada**, **Pantalla braille desconectada**, **Error en el comando braille**, **Desplazamiento braille automático activado**, **Desplazamiento braille automático desactivado** y **Teclado braille calibrado** | Las pantallas braille y el teclado braille. Consulta [](#braille). |
| De **Sonido de control: botón** a **Sonido de control: elemento de árbol** | Los sonidos de controles, uno para cada tipo de control. Consulta [](#sound-control-sounds). |

#### Sonidos de navegación {#sound-navigation-sounds}

SandFly no reproduce ningún sonido cuando un gesto empieza o termina. En cambio, estos sonidos dan una respuesta durante la navegación:

- **Siguiente control de lectura** y **Control de lectura anterior** se reproducen cuando seleccionas otro control de lectura con un gesto, el menú circular, una combinación de teclas o el teclado braille.
- Los sonidos de gesto de borde se reproducen cuando un dedo toca un borde donde empieza un gesto de borde (**Gesto de borde inferior**, un tic grave), cuando el gesto llega a su primera etapa (**Gesto de borde medio**) y cuando llega a su segunda etapa (**Gesto de borde superior**). Deslizar hacia atrás reproduce el sonido de la etapa a la que vuelve el dedo. Levantar el dedo no reproduce nada. Para los gestos de borde, consulta [](#gestures).
- **Salto de columna** se reproduce cuando un deslizamiento hacia adelante mueve el foco a un elemento de una fila debajo del elemento enfocado, y **Salto de columna hacia atrás** cuando un deslizamiento hacia atrás mueve el foco a un elemento de una fila de arriba. Cada elemento de una lista es una fila propia. Los elementos uno al lado del otro, como los íconos de una pantalla principal o las celdas de una tabla, comparten fila. El sonido se reproduce junto con el sonido de foco, y su vibración reemplaza la vibración de foco. No se reproduce cuando el foco pasa a otra ventana.
- **Navegación circular** se reproduce cuando un deslizamiento, o un movimiento por encabezado, vínculo o control, pasa del último elemento al primero o del primero al último, con **Navegación** > **Navegación circular** activada. Se reproduce junto con el sonido de foco en lugar de **Salto de columna**, y su vibración reemplaza la vibración de foco. No se reproduce cuando una página web vuelve al principio por sí sola.

#### Sonido de acciones disponibles {#sound-actions-available}

El sonido **Acciones disponibles** se reproduce en un elemento con acciones propias de su app además de las estándar, como Responder y Reenviar en un mensaje de chat de una app de mensajería. Activar, mantener presionado, desplazar, expandir y otras acciones estándar no cuentan, así que un botón común no reproduce el sonido **Acciones disponibles**. Las teclas de los teclados en pantalla tampoco cuentan. Las acciones están en el control de lectura **Acciones** y en el menú de SandFly.

El sonido no tiene vibración integrada; un tema de sonido puede darle una.

**Verbosidad** > **Acciones disponibles** establece cuándo se reproduce:

- **Reproducir sonido al enfocar**: después del sonido de foco. Es el valor predeterminado. Si el tema le da una vibración, se reproduce en lugar de la vibración de foco.
- **Reproducir sonido después de la voz**: cuando la descripción del elemento se terminó de leer. Si avanzas antes, no se reproduce. Mientras la voz está desactivada o silenciada por un script, se reproduce después del sonido de foco.
- **Voz**: SandFly dice "Acciones disponibles" después del elemento, y el sonido no se reproduce. Consulta [](#verbosity-items).
- **Desactivado**: ninguno de los dos.

#### Tics al desplazarse {#sound-scroll-ticks}

Mientras desplazas una lista con dos dedos, SandFly reproduce un tic suave por cada elemento que pasa, así que un arrastre lento suena con tics lentos y uno rápido, con tics rápidos. En las listas que no informan sus elementos, se reproduce un tic cada 48 dp de desplazamiento. El primer tic se reproduce en cuanto el arrastre llega a la app. El sonido de desplazamiento se reproduce con los tics, como máximo cada 250 ms, y su tono sube desde el principio de la lista hasta el final. Los desplazamientos que hace SandFly solo reproducen el sonido de desplazamiento.

Mientras se reproduce contenido multimedia, los desplazamientos que no hace ningún dedo no reproducen el sonido de desplazamiento. Mientras una app reproduce otro audio, como un mensaje de voz, o graba con el micrófono fuera de una llamada, los desplazamientos que la app hace por su cuenta no reproducen el sonido de desplazamiento; los desplazamientos de los comandos de SandFly sí lo reproducen. Mientras se mantiene presionado con presionar dos veces y mantener un botón que inició una grabación, los desplazamientos no reproducen ningún sonido.

### Desactivar sonidos y vibraciones individuales {#sound-individual}

**Sonido y vibración** > **Sonidos y vibraciones individuales** tiene un interruptor para cada sonido, en **Sonidos**, y para cada vibración, en **Vibraciones**. Todos los interruptores están activados de forma predeterminada. Desactivar un sonido mantiene su vibración, y desactivar una vibración mantiene su sonido. **Respuesta de sonido** y **Vibración** siguen desactivando todos los sonidos o todas las vibraciones a la vez.

Para reproducir un sonido o una vibración antes de cambiar su interruptor:

1. Mueve el foco al interruptor.
2. Abre el menú de acciones.
3. Elige **Escuchar**.

Cambiar un interruptor no reproduce nada.

La lista **Vibraciones** también tiene interruptores para las vibraciones sin sonido: **Anuncio**, **Gesto de borde: deslizar hacia atrás** y las vibraciones del teclado braille, como **Teclado braille: escribir un carácter** y **Teclado braille: nada para borrar**. El interruptor de una vibración también desactiva la vibración que un tema de sonido pone en su lugar.

### Temas de sonido {#sound-themes}

Un tema de sonido es un conjunto de sonidos y vibraciones que reemplazan a los integrados. Cada tema también tiene sus propias opciones **Sonidos y vibraciones de controles**, **Audio 3D** y **Leer igualmente el tipo de control**. Los sonidos integrados son el tema **SandFly**, que no se puede quitar.

**Sonido y vibración** > **Temas de sonido** tiene estas partes:

- **Crear tema nuevo**: crea un tema nuevo. Consulta [](#sound-themes-create).
- **Temas instalados**: cada tema instalado. El tema en uso muestra "En uso" en su resumen. Elige un tema para abrir su configuración. Consulta [](#sound-themes-manage).
- **Instalar un tema**: **Desde un archivo**, **Desde un vínculo**, **Directorio de SandFly** y **De una fuente**. Consulta [](#sound-themes-install).
- **Actualizaciones**: **Actualizar temas de sonido automáticamente**, **Buscar actualizaciones** y las actualizaciones pendientes. Consulta [](#sound-themes-updates).

#### Instalar un tema de sonido {#sound-themes-install}

Un archivo de tema es un archivo ZIP. Para instalar uno, usa alguna de estas opciones:

- **Desde un archivo**: elige un archivo de tema con el selector de archivos del sistema.
- **Desde un vínculo**: ingresa o pega un vínculo a un archivo de tema, o a un repositorio de GitHub que contenga un tema, y elige **Instalar**. Los vínculos deben empezar con `https`.
- **Directorio de SandFly**: temas que subieron usuarios de SandFly. Selecciona un tema y luego **Instalar**, **Reseñas** (consulta [](#scripts-directory-reviews)) o **Informar** para enviarle un motivo al desarrollador de SandFly. **Buscar** encuentra temas por nombre, autor o quien lo subió. **Categoría**, **Ordenar por**, el inicio de sesión, las subidas, las categorías de las subidas, **Tus subidas** y **Notificaciones de reseñas** funcionan igual que para los scripts; consulta [](#scripts-directory).
- **De una fuente**: una lista de repositorios en GitHub, GitLab, Codeberg, Gitea o Bitbucket. Elige **Agregar fuente** e ingresa la dirección de un repositorio, como `github.com/owner/repository`. Elige una fuente para ver sus archivos de tema, y elige un archivo de tema para instalarlo. La lista empieza con el repositorio de temas de SandFly. **Quitar fuente** quita una fuente de la lista; los temas instalados desde ella siguen instalados.
- Abre un archivo de tema con SandFly desde un administrador de archivos o desde las descargas de un navegador, o comparte un archivo de tema o un vínculo con SandFly desde otra app, y elige **Instalar tema de sonido**.

Antes de instalar, SandFly muestra el autor, la descripción, la cantidad de sonidos y vibraciones, la licencia y los archivos que omitió. Elige **Instalar y usar** para instalar el tema y usarlo, o **Instalar** para instalarlo y mantener el tema en uso. Un tema con el mismo nombre que un tema instalado lo reemplaza.

Nota: Los relojes no tienen selector de archivos. En un reloj, instala los temas desde un vínculo. **Directorio de SandFly**, **De una fuente** y las actualizaciones solo están disponibles en teléfonos.

#### Elegir y administrar temas {#sound-themes-manage}

1. Ve a **Sonido y vibración** > **Temas de sonido**.
2. En **Temas instalados**, elige un tema. Se abre su configuración:
   - **Usar este tema**: cambia a ese tema, con su propia configuración de sonidos de controles. No aparece en el tema en uso.
   - **Sonidos y vibraciones de controles**, **Audio 3D** y **Leer igualmente el tipo de control**: la configuración de sonidos de controles del tema. Consulta [](#sound-control-sounds).
   - **Sonidos**: los sonidos del tema. Consulta [](#sound-themes-replace).
   - **Acerca de este tema**: muestra el autor, la descripción, la cantidad de sonidos y vibraciones, la licencia y el sitio web.
   - **Guardar como archivo de tema**: guarda el tema como un archivo ZIP que puedes compartir.
   - **Establecer versión**: establece la versión en el `theme.json` del tema, como `1.2`.
   - **Subir al directorio de SandFly**: sube el tema. Si el tema no tiene versión, primero te pide una. Un tema se identifica por su nombre: la primera cuenta que sube un nombre es su dueña, y cada subida necesita una versión más alta. Se rechaza un tema con los mismos sonidos que un tema que ya está en el directorio, aunque tenga otro nombre.
   - **Quitar**: quita el tema. No está disponible para el tema **SandFly**.

La configuración y los sonidos de un tema que no está en uso se pueden cambiar y escuchar; el tema en uso sigue en uso. El menú de acciones de cada tema de la lista tiene **Usar este tema**, **Sonidos**, **Guardar como archivo de tema** y **Quitar**.

#### Actualizar los temas de sonido {#sound-themes-updates}

Una vez al día, SandFly busca versiones más nuevas de los temas instalados desde el directorio de SandFly o desde una fuente. Un tema es más nuevo cuando la `version` de su `theme.json` es más alta. Para buscar ahora, ve a **Temas de sonido** > **Buscar actualizaciones**.

Con **Actualizar temas de sonido automáticamente** activado, SandFly instala las versiones más nuevas sin preguntar. Un tema en uso sigue en uso, con la configuración de la versión nueva. Con la opción desactivada, las versiones más nuevas aparecen en **Actualizaciones**; selecciona una para abrir el diálogo de instalación. Los temas instalados desde un archivo o un vínculo no se actualizan.

#### Reemplazar sonidos sueltos {#sound-themes-replace}

Puedes reemplazar cualquier sonido de un tema por un archivo de sonido. Para reemplazar sonidos sin instalar un tema, usa el tema **SandFly**.

1. Ve a **Sonido y vibración** > **Temas de sonido**.
2. Elige un tema y luego **Sonidos**.
3. Elige un sonido. El título del diálogo muestra el sonido y su nombre de archivo, como "Clic (tick)".
4. Elige una de estas opciones:
   - **Elegir un archivo de sonido**: abre el selector de archivos. Un sonido puede ocupar hasta 5 MB, en formato WAV, OGG, MP3 o FLAC.
   - **Elegir de una carpeta**: muestra los archivos de sonido y las subcarpetas de una carpeta. La primera vez, se abre el selector de carpetas para elegir la carpeta. Consulta [](#sound-themes-folder).
   - **Cambiar carpeta**: abre el selector de carpetas para elegir otra carpeta para **Elegir de una carpeta**. Aparece después de elegir una carpeta.
   - **Escuchar**: reproduce el sonido.
   - **Sin sonido**: no reproduce ningún sonido para el evento.
   - **Usar el sonido de SandFly**: vuelve al sonido integrado.

El resumen de cada sonido muestra **Sonido de SandFly**, **Sonido del tema** o **Sin sonido**. **Desbloqueo**, que no tiene sonido integrado, muestra **Sin sonido** hasta que eliges un archivo para él. Las mismas acciones están en el menú de acciones de cada sonido, como **Escuchar**, **Establecer sin sonido**, **Usar el sonido de SandFly** y **Elegir un archivo de sonido**. **Usar los sonidos de SandFly para todo** quita todos los sonidos del tema y usa los sonidos integrados.

La lista de sonidos también tiene sonidos que no están en **Sonidos y vibraciones individuales**: **Cambio de volumen**, que se reproduce en cada paso de volumen cuando **Respuesta al cambiar el volumen** está establecido en un tono (consulta [](#buttons)), y los sonidos de escritura del teclado braille, que se reproducen con **Sonidos al escribir** activado en la configuración del teclado braille (consulta [](#braille)).

#### Sonidos para más eventos {#sound-themes-event-sounds}

Debajo de los sonidos integrados, **Sonidos** muestra eventos que no tienen sonido integrado. Solo reproducen un sonido que elijas o que les dé un tema, así que nada cambia hasta que elijas uno. Su resumen muestra **Sin sonido** o **Sonido del tema**. **Sin sonido** quita el sonido. No tienen vibración ni interruptor en **Sonidos y vibraciones individuales**.

- **Escritura**: **Carácter escrito**, **Mayúscula escrita**, **Espacio escrito**, **Línea nueva escrita**, **Carácter escrito en un campo de contraseña** y **Carácter borrado**. Se reproducen con todos los teclados, en pantalla o físicos, excepto el teclado braille, que tiene sus propios sonidos de escritura. Una palabra que reemplaza un teclado, como una corrección o una sugerencia, no reproduce sonido de escritura. Mientras se reproduce **Carácter escrito en un campo de contraseña**, SandFly no dice "viñeta" por cada carácter escrito en un campo de contraseña.
- **Edición de texto**: **Texto borrado**, cuando se borra más de un carácter a la vez; **Texto cortado**, **Texto copiado** y **Texto pegado**, para los comandos **Cortar**, **Copiar** y **Pegar** de SandFly.
- **Desplazamiento por el texto**: **Mover por carácter**, **Mover por palabra**, **Mover por línea** y **Mover por párrafo**. En un campo de texto que se está editando, el sonido se reproduce en lugar de **Punto de inserción movido**.
- **Elemento enfocado**: **Encabezado**, **Texto en negrita** y **Texto en cursiva** (texto con una parte en negrita o en cursiva), **Elemento inhabilitado**, **Marcado** y **No marcado** (casillas de verificación y botones de selección), **Interruptor activado** e **Interruptor desactivado** (interruptores y botones de activación), y **Primer elemento de una lista** y **Último elemento de una lista**. Se reproducen junto con el sonido de foco. **Marcado**, **No marcado**, **Interruptor activado** e **Interruptor desactivado** también se reproducen cuando un clic cambia el estado, y cuando un mosaico de Configuración rápida informa su nuevo estado después del clic. El último elemento de una lista solo cuenta cuando la app indica la cantidad de elementos.
- **Cambios en la pantalla**: **Diálogo abierto**; **Ventana emergente abierta** y **Ventana emergente cerrada**, para menús emergentes, listas desplegables y las opciones de una app en la pantalla principal; **Expandido** y **Contraído**, cuando un clic expande o contrae un elemento; **Progreso completado**, cuando una barra de progreso que SandFly sigue llega al 100%. **Ventana emergente cerrada** solo se reproduce para una ventana emergente que está en una ventana propia. Las ventanas emergentes del teclado en pantalla no reproducen ninguno de los dos. Con **Sonido y vibración** > **Los sonidos de diálogos y ventanas emergentes reemplazan Cambio de ventana** activada, un cambio de ventana para el que se reproduce **Diálogo abierto**, **Ventana emergente abierta** o **Ventana emergente cerrada** no reproduce el sonido **Cambio de ventana**.
- **SandFly**: **SandFly activado** y **SandFly desactivado**, **Voz activada** y **Voz desactivada** (el comando **Activar o desactivar la voz**), **Toque directo activado** y **Toque directo desactivado**, **Traducción automática activada** y **Traducción automática desactivada** (el control de lectura **Traducción automática**), y **Voz traducida**, cuando la traducción automática traduce la voz o una notificación.

#### Elegir sonidos de una carpeta {#sound-themes-folder}

**Elegir de una carpeta** muestra una carpeta del teléfono. Elige un sonido y luego **Elegir de una carpeta**. La primera vez, elige la carpeta en el selector de carpetas.

La lista muestra primero las subcarpetas y luego los archivos de sonido, cada grupo ordenado por nombre. Se muestran hasta 2,000 entradas por carpeta.

- Se reproduce el archivo que tiene el foco de accesibilidad. Mover el foco fuera del archivo lo detiene.
- Elige un archivo para usarlo como sonido.
- Elige una subcarpeta para ver su contenido. **Carpeta superior** o Atrás vuelve a la carpeta de arriba.

Si la carpeta se elimina o SandFly ya no puede leerla, el selector de carpetas se vuelve a abrir.

#### Crear un tema de sonido {#sound-themes-create}

1. Ve a **Sonido y vibración** > **Temas de sonido**.
2. Elige **Crear tema nuevo**.
3. Ingresa un **Nombre**. El nombre debe ser distinto de los nombres de los temas instalados. **Descripción**, **Autor**, **Versión** y **Sitio web** son opcionales.
4. Elige **Aceptar**. El tema se abre en una lista de sus sonidos.
5. Establece **Sonidos y vibraciones de controles**, **Audio 3D** y **Leer igualmente el tipo de control**, y elige un archivo de sonido para cada sonido que quieras reemplazar.
6. Elige **Guardar** para guardar el tema y usarlo, o **Guardar como archivo de tema** para guardarlo como archivo ZIP sin usarlo.

Para salir sin guardar, vuelve atrás y elige **Descartar**. **Seguir editando** vuelve al tema. Si dejas **Sonidos y vibraciones de controles** sin cambiar, se activa cuando el tema guardado tiene sonidos de controles.

#### Archivos de tema {#sound-themes-files}

Un archivo de tema es un archivo ZIP con un archivo `theme.json` y los archivos de sonido, en la misma carpeta. Esa carpeta también puede estar dentro de una carpeta del archivo ZIP, como en el ZIP que GitHub crea de un repositorio, así que un repositorio de GitHub con `theme.json` y los sonidos en la raíz es un tema. Un archivo ZIP de sonidos sin `theme.json` también se instala, con el nombre del archivo.

- Nombra cada archivo de sonido como el sonido que reemplaza, con la extensión de su formato, como `focus.wav` o `tick.ogg`. El diálogo de cada sonido en **Sonidos** muestra su nombre de archivo. Un tema solo necesita los sonidos que cambia.
- Funcionan los archivos WAV, OGG, MP3, FLAC, M4A, AAC y Opus, de hasta 5 MB cada uno y 50 MB para todo el tema. Un archivo que Android no puede reproducir se omite al instalar.
- `theme.json` puede establecer el nombre, el autor, la descripción, la licencia y el sitio web del tema, su configuración de sonidos de controles, los sonidos establecidos sin sonido y las vibraciones. Una vibración puede tener hasta tres formas, para los tres tipos de vibración.
- Los archivos de licencia y de información, como `LICENSE.txt` o `README.md`, se guardan con el tema. Los demás archivos se omiten.

Para el formato completo del archivo, con el nombre de cada sonido y cada vibración, consulta [Temas de sonido](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Sonidos y vibraciones de controles {#sound-control-sounds}

Con los sonidos de controles activados, el foco en un control reproduce un sonido y una vibración según el tipo de control, en lugar del sonido y la vibración de foco, y SandFly no dice el tipo de control, como "botón". Hay sonidos para botones, casillas de verificación (también interruptores y botones de activación), botones de selección, campos de edición, listas desplegables, controles deslizantes, barras de progreso, imágenes, relojes, pestañas, elementos de menú y elementos de lista, y en las páginas web, para vínculos y elementos de árbol.

Para activar los sonidos de controles:

1. Ve a **Sonido y vibración** > **Temas de sonido**.
2. Elige el tema en uso y activa **Sonidos y vibraciones de controles**. Está desactivada de forma predeterminada.

La configuración de cada tema:

- **Sonidos y vibraciones de controles**: reproduce los sonidos y las vibraciones de controles.
- **Audio 3D**: cuándo los sonidos de controles se reproducen desde la posición del control. Consulta [](#sound-3d-audio).
- **Leer igualmente el tipo de control**: dice el tipo de control después de su sonido. Está activada de forma predeterminada en el tema **SandFly**, y desactivada en los demás temas, salvo que el tema la active.

Un elemento que no es un control en sí, como una fila de Configuración, reproduce el sonido del primer control que contiene, como su interruptor, y si no tiene ninguno, el sonido de su tipo de elemento, como un elemento de lista. Las teclas del teclado en pantalla mantienen el sonido de foco. La vibración de un control se reproduce con **Respuesta de sonido** desactivada, así que puedes distinguir los controles por la vibración. Un tipo de control cuyo sonido está desactivado en **Sonidos y vibraciones individuales**, o establecido sin sonido por el tema, reproduce el sonido de foco, y SandFly dice el tipo de control.

Cada tema guarda su propia configuración de sonidos de controles. Al cambiar de tema, también cambia esa configuración.

#### Audio 3D {#sound-3d-audio}

Los sonidos de controles se reproducen desde la posición del control en la pantalla: desde la izquierda para un control a la izquierda, y desde más arriba para un control cerca de la parte superior. Con audio 3D, los sonidos usan mediciones de cómo recibe una cabeza el sonido que llega de cada dirección. Sin audio 3D, solo se mueven entre la izquierda y la derecha.

**Audio 3D** tiene estas opciones:

- **Con auriculares**: el valor predeterminado. El audio 3D se reproduce cuando el audio de SandFly va a auriculares con cable o USB, a un auricular o unos auriculares Bluetooth, o a audífonos. En Android 13 y versiones posteriores, SandFly comprueba dónde se reproduce su audio, así que no cuenta una bocina Bluetooth o un auto conectados que no reproducen el audio de SandFly. En versiones anteriores, cuenta cualquier auricular conectado.
- **Siempre**: audio 3D también en el altavoz del teléfono.
- **Nunca, solo izquierda y derecha**: los sonidos solo se mueven entre la izquierda y la derecha.
- **Con auriculares; si no, en el centro**: audio 3D con auriculares, igual que **Con auriculares**. En el altavoz del teléfono y en otras salidas, los sonidos se reproducen desde el centro, sin moverse entre la izquierda y la derecha.

### Configuración de la salida de audio {#sound-audio-output}

**Salida de audio**, en la configuración de SandFly, tiene estas opciones:

- **Dispositivo de salida de audio**: dónde se reproducen la voz y los sonidos. Consulta [](#sound-output-device).
- **Cambiar la salida con estos dispositivos**: salidas que, mientras están conectadas, mueven el audio de SandFly a otra salida. Consulta [](#sound-speaker-devices).
- **Salida con estos dispositivos**: dónde se reproduce el audio de SandFly mientras una de esas salidas está conectada. Consulta [](#sound-speaker-devices).
- **Altavoz al alejar el teléfono del oído**: pasa las llamadas del auricular al altavoz y viceversa. Consulta [](#sound-calls).
- **Mantener la voz en el teléfono durante la transmisión**: consulta [](#sound-casting).
- **Restablecer el audio de accesibilidad después de las llamadas**: consulta [](#sound-calls).
- **Canal de audio de SandFly**: el volumen al que se reproducen la voz y los sonidos. Consulta [](#sound-speech-volume).
- **Autosilenciado de fondo**: consulta [](#sound-ducking).
- **Nivel de autosilenciado de fondo**: consulta [](#sound-ducking).
- **Mantener activos los dispositivos Bluetooth** y **Nivel de ruido para mantener activo**: consulta [](#sound-bluetooth-keep-awake).
- **Audio de baja latencia**: consulta [](#sound-low-latency).

### Elegir el dispositivo de salida de audio {#sound-output-device}

**Salida de audio** > **Dispositivo de salida de audio** establece dónde se reproducen la voz y los sonidos de SandFly:

- **Predeterminado del sistema**: el valor predeterminado. Android elige la salida.
- **Altavoz del teléfono**: el altavoz del teléfono, también mientras hay auriculares Bluetooth o con cable conectados.
- Un dispositivo conectado, por su nombre, como un dispositivo Bluetooth, con cable, USB o un audífono. La lista muestra los dispositivos conectados en ese momento.

Un dispositivo Bluetooth que elijas recibe el audio a través del enrutamiento de Android, igual que con **Predeterminado del sistema**, así que el dispositivo no pasa al modo de llamada. Si Android envía el audio a otro dispositivo mientras el dispositivo Bluetooth elegido está conectado, el audio se queda en el otro dispositivo. Los dispositivos con cable, USB y los audífonos reciben el audio directamente.

La elección se mantiene cuando los dispositivos se conectan o se desconectan y cuando otras apps empiezan a reproducir. Mientras el dispositivo elegido no está conectado, la opción muestra su nombre con "(desconectado)", y el audio sigue el enrutamiento de Android hasta que el dispositivo se vuelve a conectar. Durante las llamadas telefónicas, y mientras otra app usa el micrófono para una llamada o un asistente de voz, Android elige la salida.

El control de lectura **Dispositivo de salida de audio** cambia la opción al deslizar hacia arriba o hacia abajo. Consulta [](#sound-reading-controls).

### Cambiar la salida con algunos dispositivos {#sound-speaker-devices}

**Salida de audio** > **Cambiar la salida con estos dispositivos** muestra las salidas Bluetooth, con cable y USB conectadas en ese momento y las que se conectaron antes mientras SandFly estaba activado. Mientras un dispositivo que marques está conectado, SandFly reproduce la voz y los sonidos en la salida establecida en **Salida con estos dispositivos**, sin importar cómo esté establecido **Dispositivo de salida de audio**. Por ejemplo, marca una bocina Bluetooth para escuchar la voz en el teléfono mientras la música suena en la bocina, y deja sin marcar tus audífonos inalámbricos para escuchar la voz en ellos.

Los dispositivos aparecen por nombre, así que dos dispositivos con el mismo nombre son una sola opción. Hasta que se conecte un dispositivo, la opción muestra "Todavía no se conectó ningún dispositivo Bluetooth o con cable".

**Salida de audio** > **Salida con estos dispositivos** establece dónde se reproducen la voz y los sonidos mientras un dispositivo marcado está conectado:

- **Altavoz del teléfono**: el valor predeterminado.
- **Auriculares con cable**: auriculares con cable o USB, o un dispositivo de audio USB. Por ejemplo, marca una bocina Bluetooth y elige **Auriculares con cable** para escuchar la voz en auriculares con cable mientras la música suena en la bocina.
- Un dispositivo conectado, por su nombre. La lista muestra los dispositivos conectados en ese momento, excepto los marcados y los que tienen cable.

Mientras la salida elegida no está conectada, la voz y los sonidos se reproducen en el altavoz del teléfono. Un dispositivo Bluetooth que elijas recibe el audio a través del enrutamiento de Android, igual que en **Dispositivo de salida de audio**. La opción no está disponible hasta que se marca un dispositivo en **Cambiar la salida con estos dispositivos**.

### Elegir el canal de audio de SandFly {#sound-speech-volume}

**Salida de audio** > **Canal de audio de SandFly** establece el volumen al que se reproducen la voz y los sonidos de SandFly:

- **Volumen de accesibilidad**: el valor predeterminado.
- **Volumen multimedia**.
- **Volumen del timbre**: la voz se reproduce como un tono de llamada. Se queda en el teléfono mientras el contenido multimedia se transmite a otro dispositivo, puede sonar en el altavoz del teléfono mientras hay auriculares conectados, y no suena mientras el timbre está en silencio.
- **Volumen de llamada, auricular**: la voz se reproduce como una llamada, en el auricular del teléfono cuando no hay auriculares conectados.

Mientras **Dispositivo de salida de audio** envía el audio al altavoz del teléfono o a un dispositivo con cable, USB o un audífono, la voz usa el volumen de accesibilidad.

Mientras la voz no usa el volumen de accesibilidad, Android reproduce los sonidos de accesibilidad de otras apps, como los tonos del dictado por voz, al volumen multimedia.

El control de lectura **Canal de audio de SandFly** cambia entre estos volúmenes, y el control de lectura **Volumen de accesibilidad** cambia el volumen de accesibilidad. Consulta [](#sound-reading-controls).

El comando **Voz en el auricular**, de la categoría de comandos **Voz**, cambia **Canal de audio de SandFly** a **Volumen de llamada, auricular** y vuelve al volumen elegido antes, o a **Volumen de accesibilidad** si no se conoce. SandFly anuncia el volumen al que cambió. El comando no tiene gesto predeterminado; consulta [](#gestures-change). Solo cambia dónde se reproducen la voz y los sonidos de SandFly, no el audio de otras apps.

### Bajar el resto del audio mientras SandFly habla {#sound-ducking}

**Salida de audio** > **Autosilenciado de fondo** baja el volumen del resto del audio, como la música, mientras SandFly habla. Está activado de forma predeterminada. El control de lectura **Autosilenciado de fondo** y el comando **Autosilenciado de fondo**, del grupo de comandos **Voz**, lo activan y lo desactivan.

**Salida de audio** > **Nivel de autosilenciado de fondo** define cuánto se baja el resto del audio:

- **Predeterminado del sistema**, el valor predeterminado: Android baja el resto del audio en una cantidad fija propia. Algunas apps se pausan en su lugar.
- De **Volumen multimedia 90%** a **Volumen multimedia 5%**: mientras se reproduce contenido multimedia y SandFly habla, SandFly baja el volumen multimedia a ese porcentaje de su volumen y lo restablece 0.5 segundos después de que termina la voz. El volumen multimedia se queda al menos en un nivel. Si tú o una app cambian el volumen multimedia mientras está bajado, se mantiene el nuevo volumen. Si SandFly se detiene mientras el volumen está bajado, restablece el volumen la próxima vez que se inicia, salvo que el volumen haya cambiado. Mientras **Canal de audio de SandFly** está en **Volumen multimedia**, se usa el autosilenciado de Android en su lugar, porque bajar el volumen multimedia también bajaría la voz. Consulta [](#sound-speech-volume).

Para mantener el resto del audio en su volumen, desactiva **Autosilenciado de fondo**.

El resto del audio mantiene su volumen mientras la voz de SandFly se reproduce en otra salida, como la voz en el altavoz del teléfono mientras la música suena en una bocina Bluetooth. Consulta [](#sound-output-device) y [](#sound-speaker-devices).

### Audio de baja latencia {#sound-low-latency}

**Salida de audio** > **Audio de baja latencia** reproduce los sonidos y la voz de SandFly por la ruta de audio más rápida del dispositivo, para que empiecen antes. Está activado de forma predeterminada en teléfonos y tablets, y desactivado en relojes. Si la voz o los sonidos se cortan o suenan mal, desactívalo.

- La voz usa la ruta rápida en Android 11 y versiones posteriores. En versiones anteriores, solo la usan los sonidos.
- La voz se reproduce de la forma habitual durante las llamadas, poco después de que una llamada empieza o termina, mientras una app graba con el micrófono, y con los motores de voz que reproducen su propio audio. Mientras suena una llamada, la voz usa la ruta rápida, lo que evita que salga por el auricular del teléfono.
- Para reanudar la voz en mitad de una palabra después de una pausa, hace falta **Audio de baja latencia**. Consulta [](#speech-pause). Con la opción desactivada, los efectos de voz solo funcionan cuando el dispositivo los admite como efecto de audio. Consulta [](#voice-effects).

### Mantener activos los dispositivos Bluetooth {#sound-bluetooth-keep-awake}

Algunos auriculares y bocinas Bluetooth apagan su audio después de un tiempo sin sonido y cortan el principio de la siguiente frase mientras lo vuelven a encender. **Salida de audio** > **Mantener activos los dispositivos Bluetooth** reproduce una pista casi silenciosa mientras la voz de SandFly suena en un dispositivo Bluetooth, para que el dispositivo mantenga su audio encendido:

- **Desactivado**: el valor predeterminado.
- **30 segundos**, **1 minuto**, **5 minutos** o **15 minutos**: la pista se reproduce durante ese tiempo después de la última voz o el último sonido de SandFly. La siguiente voz o el siguiente sonido la vuelven a iniciar.
- **Siempre que esté conectado**: la pista se reproduce todo el tiempo que el audio de SandFly va a un dispositivo Bluetooth conectado.

La pista se reproduce como audio multimedia, al volumen multimedia. Se detiene cuando el contenido multimedia pasa a otra salida, durante las llamadas y mientras una app graba con el micrófono. No baja el resto del audio. SandFly no la cuenta como reproducción multimedia: la condición **Reproducción multimedia** de las reglas, **Mientras se reproduce contenido multimedia** de las notificaciones y las teclas de volumen funcionan como si no existiera. Android y otras apps sí la cuentan como reproducción multimedia, así que, con la pantalla apagada, las teclas de volumen cambian el volumen multimedia mientras se reproduce.

**Salida de audio** > **Nivel de ruido para mantener activo** establece qué reproduce la pista: **Silencio**, el valor predeterminado, o un ruido suave de -90 a -50 dBFS. Algunos dispositivos tratan el audio muy suave como silencio y apagan su audio de todos modos; para ellos, elige un nivel más alto. Empieza con -90 dBFS y elige el nivel siguiente hasta que la voz empiece completa. La opción aparece mientras **Mantener activos los dispositivos Bluetooth** no está en **Desactivado**.

Mientras se reproduce la pista, el teléfono mantiene abierta su conexión de audio con el dispositivo. Los auriculares conectados a dos dispositivos a la vez se quedan con el teléfono y es posible que no cambien al audio del otro dispositivo. La conexión abierta consume más batería en el teléfono y en el dispositivo, sobre todo con **Siempre que esté conectado**.

### Mantener la voz en el teléfono durante la transmisión {#sound-casting}

**Salida de audio** > **Mantener la voz en el teléfono durante la transmisión** evita que la transmisión y la duplicación de pantalla envíen la voz y los sonidos de SandFly a la TV o a la bocina. En ese caso, las grabaciones de pantalla tampoco tienen audio de SandFly. Está desactivada de forma predeterminada. Requiere Android 10 o versiones posteriores.

### Llamadas {#sound-calls}

**Salida de audio** tiene dos opciones para las llamadas.

**Altavoz al alejar el teléfono del oído** pasa una llamada al altavoz cuando alejas el teléfono del oído, y de vuelta al auricular cuando lo vuelves a acercar. Está desactivada de forma predeterminada y requiere Android 12 o versiones posteriores. Solo funciona mientras SandFly está activado y no está en pausa, y solo mueve la llamada entre el auricular y el altavoz: los auriculares Bluetooth y con cable siguen en uso. Una llamada que empieza con el teléfono lejos del oído va al altavoz.

La opción necesita un permiso que Android no les da a los lectores de pantalla. Hasta que se otorga el permiso, el resumen muestra el comando que lo otorga. Para otorgarlo, haz una de estas cosas:

- Con Shizuku en ejecución, activa la opción. SandFly otorga el permiso a través de Shizuku. Consulta [](#updates).
- Ejecuta el comando con adb. Para copiar el comando, abre el menú de acciones en la opción y elige **Copiar comando**. Luego, vuelve a **Salida de audio**. Sin Shizuku, el interruptor no está disponible hasta que se otorga el permiso.

SandFly usa el sensor de proximidad para detectar que el teléfono está junto al oído.

**Restablecer el audio de accesibilidad después de las llamadas** saca el audio de SandFly del auricular cuando Android deja ahí el audio de accesibilidad después de una llamada, como una llamada de una app de mensajería. Está desactivada de forma predeterminada, requiere Android 13 o versiones posteriores, y funciona a través de Shizuku o de root. Al activarla, se le pide a Shizuku que permita SandFly. Sin Shizuku, el resumen muestra un comando de adb que restablece el audio una vez; abre el menú de acciones en la opción y elige **Copiar comando** para copiarlo. El comando no funciona en todos los dispositivos.

### Controles de lectura de sonido y volumen {#sound-reading-controls}

Estos controles de lectura cambian la configuración de sonido y de volumen al deslizar hacia arriba o hacia abajo. Agrégalos en **Controles de lectura**. Consulta [](#commands).

- **Dispositivo de salida de audio**: cambia entre las opciones de **Dispositivo de salida de audio**.
- **Canal de audio de SandFly**: cambia entre las opciones de **Canal de audio de SandFly**.
- **Autosilenciado de fondo**: activa o desactiva **Autosilenciado de fondo**.
- **Volumen de accesibilidad**: sube o baja el volumen de accesibilidad.
- **Volumen multimedia**, **Volumen de llamadas**, **Volumen del timbre**, **Volumen de notificaciones** y **Volumen de alarma**: suben o bajan cada volumen un paso y dicen el volumen nuevo. Para pasar el volumen del timbre o de las notificaciones a silencio, o sacarlo de silencio, hace falta **Acceso a No interrumpir**.
- **Modo de sonido**: pone el timbre en sonido, vibración o silencio. Para activar o desactivar el silencio, hace falta **Acceso a No interrumpir**.

El comando **Activar o desactivar No interrumpir**, de **Acciones del sistema**, activa o desactiva No interrumpir y dice "No interrumpir activado" o "No interrumpir desactivado". No tiene gesto predeterminado. Necesita **Acceso a No interrumpir**; sin ese acceso, SandFly abre la opción que lo otorga. Consulta [](#commands).
