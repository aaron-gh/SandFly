## Ayuda y comentarios {#help}

**Ayuda y comentarios**, en la configuración de SandFly, tiene:

- **Guía del usuario**: esta guía. No se muestra en los relojes. Consulta [](#getting-started-user-guide).
- **Instructivo de SandFly**: el instructivo interactivo. Consulta [](#help-tutorial).
- **Practica los gestos**: la lección de práctica de gestos del instructivo. Consulta [](#help-tutorial).
- **Práctica de teclado**: activa la práctica de teclado. SandFly dice cada tecla presionada y su comando, y no ejecuta nada. Disponible mientras SandFly está activado; no se muestra en los relojes. Consulta [](#keyboards-practice).
- **Entrenador de gestos**: ejercicios que miden los gestos con los límites que usa SandFly. No se muestra en los relojes ni en los televisores. Consulta [](#gestures-trainer).
- **Enviar comentarios**: informes de problemas y sugerencias para el desarrollador de SandFly, y las respuestas. Consulta [](#help-feedback).
- **Compartir registro**: el registro de SandFly como archivo de texto, para enviarlo con otra app. No se muestra en los relojes. Consulta [](#help-share-log).
- **Historial de versiones**: las notas de cada versión de SandFly. Consulta [](#help-version-history).
- **Política de Privacidad**: la política de privacidad de SandFly. Consulta [](#help-version-history).

Las opciones para desarrolladores y para encontrar problemas están en **Configuración para desarrolladores**. Consulta [](#help-developer).

### Instructivo y práctica de gestos {#help-tutorial}

**Ayuda y comentarios** > **Instructivo de SandFly** abre el instructivo de SandFly en la lección en la que estabas. En un dispositivo con pantalla táctil y teclado físico, primero ofrece **Instructivo de gestos táctiles** e **Instructivo del teclado**. Para conocer las lecciones y cómo funciona el instructivo, consulta [](#getting-started-tutorial).

**Ayuda y comentarios** > **Practica los gestos** abre **Práctica de gestos**, donde cada gesto dice su nombre y el comando que tiene asignado sin ejecutar el comando. Para salir, ve a **Terminar práctica** y actívalo.

Los comandos **Abrir instructivo** y **Practica los gestos** abren las mismas lecciones. **Practica los gestos** no se muestra en los relojes ni en los televisores, que tienen sus propios instructivos. En un televisor sin instructivo, **Instructivo de SandFly** se llama **Ayuda**. Consulta [](#devices).

### Enviar comentarios {#help-feedback}

**Enviar comentarios** envía un informe de un problema o una sugerencia al desarrollador de SandFly, sin necesidad de una cuenta. El desarrollador puede responder, y las respuestas llegan a SandFly. Para abrirlo, ve a **Ayuda y comentarios** > **Enviar comentarios** o elige **Enviar comentarios** en el menú de SandFly.

La pantalla **Enviar comentarios** tiene:

- **Nuevos comentarios**: un informe nuevo.
- **Bandeja de entrada**: los comentarios que enviaste, con el estado de cada informe y las respuestas.
- **Borradores**: los informes que empezaste y no enviaste.

#### Enviar un informe {#help-feedback-send}

1. Ve a **Ayuda y comentarios** > **Enviar comentarios**.
2. Elige **Nuevos comentarios**.
3. Completa el formulario:
   - **Tipo de comentarios**: **Comportamiento incorrecto**, **Cierre inesperado**, **Lento o no responde** o **Sugerencia**. El valor predeterminado es **Comportamiento incorrecto**.
   - **Área**: la parte de SandFly, como **Voz**, **Gestos**, **Pantalla braille** o **Actualizaciones**.
   - **Título**: un resumen breve. Obligatorio.
   - **Aplicación donde sucede**: el nombre de la app, si el problema sucede en una app.
   - **Descripción**: lo que sucede y lo que esperabas. Obligatorio.
   - **Pasos para reproducir**: qué hacer para que suceda el problema. No se muestra en las sugerencias.
   - **Correo electrónico para respuestas**: opcional. Las respuestas llegan a SandFly aunque no ingreses una dirección.
   - **Incluir información del dispositivo**: activada de forma predeterminada. Consulta [](#help-feedback-contents).
   - **Incluir el registro de SandFly**: desactivada de forma predeterminada. Consulta [](#help-feedback-contents).
4. Elige **Enviar**.

SandFly dice "Comentarios enviados." y el informe pasa a la **Bandeja de entrada**. Si no se puede enviar el informe, SandFly dice por qué, como "Comentarios no enviados. Verifica la conexión a Internet.", y el informe queda como borrador.

Lo que escribes se guarda como borrador hasta que lo envías. **Eliminar borrador** lo elimina. La dirección de correo electrónico y los dos interruptores **Incluir** se guardan para el informe siguiente.

#### Qué incluye un informe {#help-feedback-contents}

Un informe siempre incluye los campos que completaste y la versión y el número de compilación de SandFly.

**Incluir información del dispositivo** agrega la versión de Android y el fabricante y el modelo del dispositivo. El interruptor muestra la información que agrega.

**Incluir el registro de SandFly** agrega el registro reciente de SandFly, que ayuda al desarrollador a encontrar la causa de un problema. El registro puede incluir texto de la pantalla. Incluye:

- El registro de SandFly desde el momento en que abriste **Enviar comentarios**, para que el problema que quieres informar siga en él. En pantalla dividida, el registro se lee cuando eliges **Enviar**, para que puedas hacer que suceda el problema primero en la otra app.
- Los últimos gestos que reconoció SandFly, y los últimos intentos en el Entrenador de gestos, con dónde se apoyó y se levantó cada dedo, su tiempo en la pantalla y su mayor área de contacto.
- El último cierre inesperado y la última vez que se desactivó SandFly, y las veces que SandFly dejó de responder un momento.
- Los servicios de accesibilidad activados y las últimas pulsaciones de las teclas de volumen y de Intro.
- Los últimos anuncios, notificaciones, mensajes emergentes y nombres de ventanas que enviaron las apps, con la app que envió cada uno y el principio de su texto.
- Las ventanas que había en la pantalla cada vez que se abrió **Enviar comentarios** desde el menú de SandFly o con su comando, con la cantidad de elementos de las ventanas de las apps, no su texto.
- A dónde se movió el foco después de Atrás, el tiempo que se tardó en comprobar las condiciones de **Mostrar en Acciones solo si** de las macros, lo que reproduce y graba audio, y lo que se escribe desde la ventana emergente de caracteres alternativos de Gboard.
- El uso de batería de SandFly y cómo terminaron los últimos procesos de SandFly.
- Cada activación y cada pulsación prolongada del elemento enfocado, los movimientos por el texto con los controles de lectura, los cambios de texto en los campos de edición y la voz que los siguió, lo que se escribió, las teclas presionadas en los diálogos de combinaciones de teclas, los toques de los menús de borde, los toques que terminaron tarde y lo que hicieron los campos de búsqueda de la configuración.
- Lo que leyó SandFly mientras la pantalla estaba apagada, las notificaciones de llamadas entrantes y los anuncios de quién llama, y cada búsqueda, descarga e instalación de actualizaciones.
- Los registros de los demás procesos de SandFly, como la IA en el dispositivo.

Para informar un problema poco después de que sucede, abre **Enviar comentarios** antes de hacer cualquier otra cosa, para que el registro todavía lo tenga.

#### Respuestas y estado {#help-feedback-inbox}

**Bandeja de entrada** enumera los informes que enviaste, con el estado de cada uno y la cantidad de respuestas que no leíste. El estado es uno de estos:

- **Abierto**.
- **Cerrado, completado**.
- **Cerrado, no previsto**.
- **Cerrado, duplicado**.
- **Eliminado**: el informe ya no está en el servidor de informes.

Elige un informe para abrirlo. Muestra **Estado**, **Tus comentarios** y **Mensajes**, las respuestas del desarrollador y las tuyas, cada una con quién la envió y cuándo. Para responder:

1. Elige **Tu respuesta** y escribe la respuesta.
2. Elige **Enviar respuesta**.

Mientras SandFly está activado, busca respuestas y cambios de estado cada hora y cada vez que abres **Enviar comentarios**. Una respuesta o un cambio de estado muestra una notificación con sonido, que abre el informe. Los informes cerrados se siguen comprobando durante 30 días. Las notificaciones de respuestas están en la categoría de notificaciones **Respuestas a comentarios** de SandFly.

**Quitar de la bandeja de entrada** quita un informe del dispositivo y detiene las comprobaciones. El desarrollador conserva el informe.

#### Informar una respuesta de IA {#help-feedback-ai-response}

El comando **Informar una respuesta de IA** abre un informe nuevo con el último texto que dio un modelo de IA, como la descripción de una imagen o de la pantalla, un resultado del reconocimiento en vivo o el resultado de una tarea del agente. Úsalo para informar una respuesta incorrecta u ofensiva. SandFly solo conserva la última respuesta, hasta que SandFly se detiene. Si no hubo ninguna respuesta de IA, SandFly lo dice. Asigna el comando a un gesto o una tecla en **Comandos**. Consulta [](#commands) y [](#descriptions).

### Compartir registro {#help-share-log}

**Ayuda y comentarios** > **Compartir registro** escribe en un archivo de texto el registro que **Incluir el registro de SandFly** agrega a un informe y abre con él la hoja para compartir de Android. Úsalo para enviar el registro a alguien que no sea el desarrollador de SandFly, como el autor de un script, con una app de mensajería o de correo electrónico. El archivo empieza con la versión y el número de compilación de SandFly, la versión de Android y el dispositivo.

El registro se lee cuando eliges **Compartir registro**, y SandFly dice "Preparando el registro" mientras lo lee. La primera vez, un diálogo indica que el registro puede contener texto de la pantalla y texto escrito; elige **Compartir** para continuar. SandFly solo conserva el archivo de registro más reciente.

### Historial de versiones y política de privacidad {#help-version-history}

**Historial de versiones** abre en el navegador la [página de versiones de SandFly](https://github.com/aaron-gh/SandFly/releases). Tiene las notas de cada versión. **Política de Privacidad** abre la [política de privacidad de SandFly](https://sandfly.dev/privacy). En un reloj sin navegador, SandFly muestra la dirección en su lugar.

### Configuración para desarrolladores {#help-developer}

**Configuración para desarrolladores** tiene opciones para encontrar problemas y para el desarrollo. Algunas escriben el contenido de la pantalla en el registro del sistema, que pueden leer otras apps con acceso al registro. Déjalas desactivadas salvo que las necesites.

- **Código de versión**: la versión de SandFly y su código de versión. En Android 11 y versiones anteriores, la versión se muestra en su lugar debajo del título de la pantalla.
- **Modo de diagnóstico**: desactivado de forma predeterminada. Un toque con cuatro dedos escribe el contenido de la pantalla en el registro del sistema. Mientras el modo está activado, **Mostrar la salida de voz**, **Repetir voces reconocidas**, **Habilitar la depuración de árbol de nodos** y **Habilitar superposición del registro de depuración** funcionan como si estuvieran activadas, y no se pueden cambiar ni ellas ni **Nivel de generación de registros**. SandFly muestra un diálogo de confirmación.
- **Mostrar la salida de voz**: desactivada de forma predeterminada. Muestra en la pantalla el texto que lee SandFly.
- **Controlar gestos en SandFly**: activada de forma predeterminada. SandFly reconoce los gestos por sí mismo en lugar de dejárselo a Android. Muchas funciones de gestos de SandFly la necesitan. Desactiva y vuelve a activar SandFly después de cambiarla. Requiere Android 13 o versiones posteriores. No se muestra en los televisores.
- **Ignorar los límites de memoria de la IA en el dispositivo**: desactivada de forma predeterminada. Enumera todos los modelos de IA en el dispositivo, también los que necesitan más memoria de la que tiene el dispositivo, y carga un modelo sin comprobar la memoria libre. Consulta [](#descriptions).
- **Repetir voces reconocidas**: desactivada de forma predeterminada. SandFly lee el texto que reconoció de un comando por voz. Consulta [](#voice-commands).
- **Habilitar estadísticas de rendimiento**: desactivada de forma predeterminada. SandFly recopila estadísticas de tiempos, que el comando **Imprimir estadísticas de rendimiento** escribe en el registro del sistema. Usa más memoria y energía. SandFly muestra un diálogo de confirmación.
- **Exploración táctil**: activada de forma predeterminada. Si la desactivas, SandFly deja de leer los elementos que tocas y deja de controlar los gestos. SandFly muestra un diálogo de confirmación. No se muestra en los televisores.
- **Habilitar la depuración de árbol de nodos**: desactivada de forma predeterminada. El comando **Imprimir el árbol de nodos** escribe en el registro del sistema el árbol de elementos de la pantalla. Cuando la activas, un diálogo ofrece asignar **Imprimir el árbol de nodos** a presionar tres veces con cuatro dedos. En un televisor, el botón de búsqueda del control remoto imprime el árbol.
- **Habilitar superposición del registro de depuración**: desactivada de forma predeterminada. Muestra el registro de SandFly en la pantalla.
- **Nivel de generación de registros**: cuánto escribe SandFly en el registro del sistema, de **NONE** a **VERBOSE**. El valor predeterminado es **ERROR**. El registro detallado, que puede poner información personal en el registro, requiere confirmación.
- **Filtrar el registro de eventos de accesibilidad**: los tipos de eventos de accesibilidad que SandFly escribe en el registro del sistema.
- **Compilar con el perfil de ART**: compila SandFly con su perfil de ART (Android Runtime) y dice "Se compiló con el perfil de ART" o "No se pudo compilar con el perfil de ART". SandFly también lo hace una vez por cada compilación nueva. Solo se muestra con Shizuku o root. Consulta [](#updates-shizuku).

Para inspeccionar un solo elemento y para copiar los detalles de un elemento o el árbol de la pantalla, usa los comandos que se describen en [](#scripts).
