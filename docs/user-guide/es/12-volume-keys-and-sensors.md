## Teclas de volumen y sensores {#buttons}

**Teclas de volumen** en la configuración de SandFly define qué hacen las teclas de volumen mientras SandFly está activado: ajustar controles deslizantes, mover el cursor, moverse por el texto, ejecutar comandos y la respuesta a los cambios de volumen. La última sección de este capítulo enumera las funciones que usan los sensores del teléfono.

### Teclas de volumen y volumen de la voz {#buttons-speech-volume}

Para cambiar el volumen de la voz desde cualquier pantalla, mantén un dedo en la pantalla y presiona subir volumen o bajar volumen. Si en cambio mantienes presionada la tecla, puede ejecutarse un comando; consulta [](#buttons-commands). Las teclas de volumen también cambian el volumen de la voz durante la lectura continua. El volumen de la voz y las demás opciones de volumen se describen en [](#sound).

Presionar ambas teclas de volumen a la vez desbloquea la pantalla táctil mientras está bloqueada; consulta [](#touch-lock). En otro caso, ejecuta el comando de **Subir y bajar volumen a la vez**, si tiene uno; consulta [](#buttons-commands). Mantener presionadas ambas teclas para el atajo de accesibilidad de Android no ejecuta ningún comando de SandFly.

### Ajustar controles deslizantes y mover el cursor {#buttons-sliders-cursor}

- **Las teclas de volumen ajustan los controles deslizantes**: cuando un control deslizante tiene el foco, subir volumen y bajar volumen cambian su valor en lugar del volumen, y SandFly lee el valor nuevo. Mantén presionada una tecla para seguir cambiando el valor. Desactivada de forma predeterminada.
- **Las teclas de volumen mueven el cursor**: cuando un campo de texto tiene el foco, subir volumen mueve el cursor un carácter hacia atrás y bajar volumen lo mueve hacia adelante, y SandFly lee el carácter. Desactivada de forma predeterminada.
- **Las teclas de volumen recorren el texto**: mientras el control de lectura es **Caracteres**, **Palabras**, **Líneas**, **Oraciones** o **Párrafos**, subir volumen va al carácter, la palabra, la línea, la oración o el párrafo anterior y bajar volumen al siguiente, como deslizar hacia arriba y hacia abajo con ese control de lectura. En un campo de texto, esto mueve el cursor. Lo mismo se aplica mientras recorres el texto de un elemento según la configuración de navegación, como con **Siguiente según la configuración de navegación** en un teclado. Con cualquier otro control de lectura, las teclas de volumen cambian el volumen. Desactivada de forma predeterminada.

Cuando un control deslizante tiene el foco, **Las teclas de volumen ajustan los controles deslizantes** va primero; en un campo de texto, **Las teclas de volumen recorren el texto** va antes que **Las teclas de volumen mueven el cursor**.

Cuando una tecla también tiene un comando para una de sus presiones (consulta [](#buttons-commands)), sus presiones ejecutan sus comandos, y una presión que no ejecuta ningún comando ajusta el control deslizante, recorre el texto o mueve el cursor cuando termina, en lugar de cambiar el volumen.

Cuando el foco está en cualquier otra cosa, o la pantalla está apagada, las teclas de volumen cambian el volumen como siempre. Con un dedo en la pantalla o durante la lectura continua, siguen cambiando el volumen de la voz.

### Ejecutar comandos con las teclas de volumen {#buttons-commands}

Cada tecla de volumen puede ejecutar un comando con una doble presión, una triple presión, una presión prolongada y una presión prolongada con un dedo en la pantalla: **Doble presión de subir volumen**, **Triple presión de subir volumen**, **Presión prolongada de subir volumen**, **Doble presión de bajar volumen**, **Triple presión de bajar volumen**, **Presión prolongada de bajar volumen**, **Presión prolongada de subir volumen mientras tocas la pantalla** y **Presión prolongada de bajar volumen mientras tocas la pantalla**. Ninguna tiene un comando asignado de forma predeterminada.

Para asignar un comando a una presión:

1. Ve a **Teclas de volumen**.
2. Elige la presión, como **Doble presión de bajar volumen**.
3. Elige un comando de la lista, que es la misma que la de los gestos. Consulta [](#commands).

Una tecla sin comando para ninguna presión cambia el volumen de inmediato, como siempre. Cuando una tecla tiene un comando de doble o triple presión, una presión simple cambia el volumen 0.3 segundos después de soltar la tecla, si no sigue otra presión. Cuando una tecla tiene un comando de presión prolongada, mantenerla presionada ejecuta el comando en lugar de cambiar el volumen una y otra vez.

**Duración de la pulsación prolongada de la tecla de volumen** define cuánto tiempo mantienes presionada una tecla para su presión prolongada: **Predeterminado del sistema**, o de 0.3 a 1 segundo.

**Presión prolongada de subir volumen mientras tocas la pantalla** y **Presión prolongada de bajar volumen mientras tocas la pantalla** ejecutan sus comandos cuando mantienes un dedo en la pantalla y mantienes presionada la tecla de volumen, como **Aumentar la velocidad de habla** y **Disminuir la velocidad de habla**. El comando se ejecuta una vez por cada presión prolongada. Una presión más corta cambia el volumen de la voz, como con un dedo en la pantalla. Después del comando, levantar el dedo no activa ni escribe nada. Durante una llamada, solo se ejecutan con **Comandos de las teclas de volumen durante las llamadas** activado.

**Subir y bajar volumen a la vez** ejecuta su comando, como **Bloquear o desbloquear la pantalla táctil**, cuando presionas ambas teclas de volumen con menos de un cuarto de segundo de diferencia y sueltas una de ellas antes de un segundo. No tiene un comando asignado de forma predeterminada. Mientras la pantalla táctil está bloqueada, ambas teclas la desbloquean en su lugar. Mantener presionadas ambas teclas más tiempo, como para el atajo de accesibilidad de Android, no ejecuta nada. La presión de la primera tecla va adonde iría por sí sola: si esa tecla no tiene comando, cambia el volumen un paso. Solo se ejecuta mientras la pantalla está encendida o la pantalla de bloqueo se muestra en una pantalla siempre activa, y no mientras SandFly está en pausa, durante una llamada, durante la lectura continua ni con un dedo en la pantalla.

Las presiones no ejecutan comandos, y las teclas cambian el volumen como siempre, en estos casos:

- Mientras la pantalla está apagada, salvo que la pantalla de bloqueo se muestre en una pantalla siempre activa o que **Combinaciones de las teclas de volumen con la pantalla apagada** esté activado. Consulta [](#buttons-screen-off).
- Durante una llamada telefónica, o mientras una app reproduce audio de una llamada, salvo que **Comandos de las teclas de volumen durante las llamadas** esté activado.
- Mientras un asistente de voz como Gemini habla con el volumen del asistente, que solo Android puede cambiar.
- Mientras hay un dedo en la pantalla, salvo las presiones prolongadas mientras tocas la pantalla, o durante la lectura continua.
- Mientras se muestra la app Shortcut Menu, o una app marcada en **Ignorar las teclas de volumen en apps**. Consulta [](#buttons-ignored-apps).

**Comandos de las teclas de volumen durante las llamadas**: durante una llamada telefónica, o mientras una app como WhatsApp o Telegram reproduce audio de una llamada, las presiones dobles, triples y prolongadas ejecutan sus comandos. Las presiones simples, y una presión que no forma ningún comando, cambian el volumen de la llamada, 0.3 segundos después de soltar la tecla cuando esta tiene un comando de doble o triple presión. **Presionar subir volumen** y **Presionar bajar volumen** no se ejecutan durante las llamadas. Una tecla sin comando de doble, triple o presión prolongada cambia el volumen de la llamada de inmediato. Desactivado de forma predeterminada. Mientras la pantalla está apagada durante una llamada, como cuando tienes el teléfono en el oído, las teclas cambian el volumen como siempre.

En la mayoría de los teléfonos, mientras suena una llamada, Android usa cada presión de una tecla de volumen para silenciar el timbre, y la presión no llega a SandFly. Para contestar una llamada, asigna **Contestar llamada** a un gesto; consulta [](#commands-assign). En los teléfonos donde las presiones llegan a SandFly, mientras suena una llamada solo ejecuta comandos una tecla de volumen que tenga asignado **Contestar llamada**, **Finalizar llamada** o **Decir quién llama** a alguna de sus presiones.

#### Comandos con la pantalla bloqueada {#buttons-commands-locked}

La categoría **Cuando la pantalla está bloqueada** de la pantalla **Teclas de volumen** tiene un segundo conjunto de presiones: **Presionar subir volumen**, **Doble presión de subir volumen**, **Triple presión de subir volumen**, **Presión prolongada de subir volumen**, las mismas para bajar volumen, y **Subir y bajar volumen a la vez**. Mientras se muestra la pantalla de bloqueo, una presión con un comando ahí ejecuta ese comando; una presión sin comando ahí ejecuta su comando de las presiones anteriores. La primera presión de una tecla decide qué conjunto se aplica, hasta que terminan sus presiones. Ninguna tiene un comando asignado de forma predeterminada, así que las teclas de volumen funcionan igual con la pantalla bloqueada y desbloqueada hasta que asignes uno. **Presionar subir volumen** y **Presionar bajar volumen** solo aparecen con **SandFly procesa todas las pulsaciones de las teclas de volumen** activado. Con **Combinaciones de las teclas de volumen con la pantalla apagada** activado, las presiones con la pantalla apagada también usan este conjunto, salvo **Subir y bajar volumen a la vez**, que no se ejecuta con la pantalla apagada. Mientras la pantalla táctil está bloqueada, ambas teclas de volumen la desbloquean en lugar de ejecutar **Subir y bajar volumen a la vez**. Los casos anteriores, en los que las presiones no ejecutan comandos, también se aplican a este conjunto.

### Evitar que las presiones de las teclas de volumen lleguen a Android {#buttons-take-all}

- **SandFly procesa todas las pulsaciones de las teclas de volumen**: mientras la pantalla está encendida, todas las presiones de las teclas de volumen van a SandFly. Las presiones con un comando lo ejecutan, y las demás presiones, incluido mantener presionada una tecla, no cambian ningún volumen. Mientras esta opción está activada, aparecen **Presionar subir volumen** y **Presionar bajar volumen**, que ejecutan un comando con una presión simple. Desactivada de forma predeterminada.
- **Ocultar el panel de volumen**: mientras la pantalla está encendida, las presiones sin comando cambian el volumen sin mostrar el panel de volumen de Android. Desactivada de forma predeterminada. Con ambas opciones activadas, las presiones sin comando no cambian ningún volumen.

Ambas opciones dejan las teclas a Android mientras la pantalla está apagada, durante una llamada telefónica o mientras una app reproduce audio de una llamada, mientras un asistente de voz habla con el volumen del asistente, mientras suena una llamada, mientras SandFly está en pausa y cuando se mantienen presionadas ambas teclas de volumen. Ajustar controles deslizantes, mover el cursor y cambiar el volumen de la voz con un dedo en la pantalla siguen funcionando.

### Ignorar las teclas de volumen en apps {#buttons-ignored-apps}

**Ignorar las teclas de volumen en apps** enumera las apps, cada una con una casilla de verificación. Mientras una app marcada está en primer plano, SandFly deja a Android todas las presiones y liberaciones de las teclas de volumen. Las presiones no ejecutan comandos, no cambian el volumen de la voz, ni siquiera con un dedo en la pantalla, y no ajustan controles deslizantes, no recorren el texto ni mueven el cursor. **SandFly procesa todas las pulsaciones de las teclas de volumen** y **Ocultar el panel de volumen** no se aplican. Úsala con apps que usan las teclas de volumen por su cuenta, como otro lector de pantalla. Presionar ambas teclas de volumen sigue desbloqueando la pantalla táctil mientras está bloqueada (consulta [](#touch-lock)), y **Presión de tecla de volumen para reanudar** sigue reanudando SandFly mientras está en pausa (consulta [](#pause-resume)). De forma predeterminada no hay ninguna app marcada.

### Combinaciones de las teclas de volumen con la pantalla apagada {#buttons-screen-off}

Con **Combinaciones de las teclas de volumen con la pantalla apagada** activado, las presiones de las teclas de volumen que tienen comandos los ejecutan mientras la pantalla está apagada, con los comandos de **Cuando la pantalla está bloqueada** donde estén asignados; consulta [](#buttons-commands-locked). Las presiones sin comando cambian el volumen. La opción requiere Shizuku y no se muestra cuando SandFly usa root en lugar de Shizuku ni en los relojes; consulta [](#updates-shizuku). La primera vez que la activas, Shizuku muestra una solicitud para permitir SandFly. Está desactivada de forma predeterminada.

### Tecla de silencio {#buttons-mute-key}

En los teléfonos con tecla de silencio, como el Zinwa Q25, **Teclas de volumen** tiene dos opciones más:

- **Mantener presionada la tecla de silencio para dictar en campos de texto**: cuando un campo de texto tiene el foco de entrada, hay un teclado en pantalla o conectado y no hay ninguna llamada activa, mantener presionada la tecla de silencio ejecuta **Dictar**: la grabación empieza al presionar la tecla y se detiene al soltarla, y SandFly escribe el texto. Presionar la tecla durante un dictado en un campo de texto detiene ese dictado. Activada de forma predeterminada. Consulta [](#typing-dictate).
- **Presionar la tecla de silencio**: el comando que ejecuta una presión de la tecla de silencio en cualquier otro lugar. La lista es la misma que la de los gestos. No tiene un comando asignado de forma predeterminada.

Cuando ninguna de las dos opciones toma una presión, esta va al mapa de teclas, donde la tecla de silencio puede ser una combinación de teclas por sí sola en los mapas de teclas de teléfonos con teclado y en los mapas de teclas personalizados (consulta [](#keyboards-keymaps)), y después a Android.

### Volumen de la voz mientras SandFly habla {#buttons-samsung}

Fuera de la lectura continua, y sin ningún dedo en la pantalla, las teclas de volumen cambian el mismo volumen mientras SandFly habla que cuando está en silencio, como el volumen multimedia.

Para que cambien el volumen de la voz mientras SandFly habla, activa **Las teclas de volumen cambian el volumen de la voz mientras habla**. Las presiones que se siguen con menos de un segundo de diferencia cambian el mismo volumen. Desactivada de forma predeterminada.

Los teléfonos Samsung, y algunos otros, cambian el volumen de la voz cuando presionas una tecla de volumen mientras SandFly habla, y durante un segundo después. SandFly evita que esas presiones lleguen a Android y cambia el volumen multimedia en su lugar, o el volumen del timbre donde One UI lo usa. Con la opción activada, lo hace solo después de que termina la voz. Mientras una app reproduce contenido multimedia y SandFly tiene acceso a las notificaciones, o mientras un asistente de voz habla con el volumen del asistente, las presiones van a Android y cambian el volumen de esa app. En una app de cámara, las presiones van a la app, que con ellas toma una foto o empieza a grabar. Una presión de una tecla de volumen que tiene un comando en **Teclas de volumen** sigue ejecutando el comando en todas las apps.

### Respuesta al cambiar el volumen {#buttons-feedback}

**Respuesta al cambiar el volumen** define qué reproduce SandFly cuando cambia un volumen:

- **Desactivado**.
- **Tono**: un tono corto en cada paso de volumen, con el volumen que se está cambiando.
- **Voz**: el nivel nuevo y el volumen que cambió, como "60 por ciento, volumen de música", después del último paso. Esta es la opción predeterminada. Cuando el mismo volumen vuelve a cambiar en menos de 3 segundos, solo se dice el nivel, como "50 por ciento". El nombre se vuelve a decir para otro volumen o después de una pausa.
- **Tono y voz**.

Con tono, **Silenciar el tono durante la reproducción multimedia** desactiva el tono mientras una app reproduce contenido multimedia. Con voz, **Silenciar la voz durante la reproducción multimedia** desactiva el anuncio mientras una app reproduce contenido multimedia, e **Interrumpir la voz para anunciar el volumen** detiene la voz que se está reproduciendo para anunciar el volumen. Los dos interruptores de contenido multimedia están desactivados de forma predeterminada, e **Interrumpir la voz para anunciar el volumen** está activado.

Con voz, **Decir los cambios de volumen con la pantalla bloqueada** anuncia el volumen mientras se muestra la pantalla de bloqueo. Si está desactivada, los cambios de volumen en la pantalla de bloqueo no se anuncian; el tono sigue sonando si está elegido. Activada de forma predeterminada.

Con voz, **Cambiar el volumen de la voz sin anunciarlo mientras SandFly lee** omite el anuncio cuando las teclas de volumen cambian el volumen de la voz mientras SandFly habla o tiene voz en cola, así que la voz continúa con el volumen nuevo. Las presiones que se siguen con menos de un segundo de diferencia cuentan como una sola serie, que se mantiene en silencio después de que termina la voz. El tono se sigue reproduciendo si lo elegiste. Se anuncian las presiones con un dedo en la pantalla, las presiones mientras SandFly está en silencio y los cambios desde el panel de volumen o desde apps. Fuera de la lectura continua, las teclas solo cambian el volumen de la voz mientras SandFly habla con **Las teclas de volumen cambian el volumen de la voz mientras habla** activado. Desactivado de forma predeterminada.

Los cambios de volumen que hace SandFly, como con un comando de volumen, no tienen respuesta. Los que hacen otras apps sí. Durante una llamada telefónica, y mientras suena una llamada, no hay tono ni anuncio. No hay tono durante una llamada de una app ni mientras SandFly está en pausa.

### Sensores {#buttons-sensors}

Estas funciones usan los sensores del teléfono. Cada una se configura en la pantalla que se indica aquí.

- **Presionar la parte posterior**: dos, tres o cuatro toques en la parte posterior del teléfono ejecutan comandos. **Gestos** > **Presionar la parte posterior**; consulta [](#gestures-back-tap).
- **Agitar**: agitar el teléfono ejecuta un comando. **Gestos** > **Agitar**; consulta [](#gestures-shake).
- **Tapar sensor de proximidad para detener voz**: tapar el sensor de proximidad detiene la voz. Desactivada de forma predeterminada. **Voz** > **Tapar sensor de proximidad para detener voz**; consulta [](#speech-stop).
- **Bloquear la pantalla táctil automáticamente** > **Mientras el sensor de proximidad está tapado**: la pantalla táctil se bloquea mientras algo tapa el sensor de proximidad. **Mientras el sensor de proximidad esté cubierto durante una llamada** hace lo mismo solo durante las llamadas. Consulta [](#touch-lock).
- **Agitar para parar** y **Pasar la mano para detener**: agitar el teléfono, o pasar una mano sobre el sensor de proximidad, detiene la lectura de una notificación. **Notificaciones** > **Detener la lectura**; consulta [](#notifications-stop).
- **Altavoz al alejar el teléfono del oído**: una llamada pasa al altavoz cuando alejas el teléfono del oído, y vuelve al auricular cuando lo acercas. **Salida de audio** > **Altavoz al alejar el teléfono del oído**. Requiere Android 12 o versiones posteriores. Consulta [](#sound-calls).
