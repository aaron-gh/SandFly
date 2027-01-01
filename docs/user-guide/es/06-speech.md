## Voz {#speech}

La pantalla **Voz** de la configuración de SandFly establece el motor de voz, la voz, la velocidad, el tono y el volumen, los perfiles de voz, los idiomas, la pronunciación y lo que detiene la voz. Tiene los grupos **Voz**, **Idiomas**, **Pronunciación**, **Detener la voz** y **Otras apps**.

Dónde se reproduce la voz, a qué volumen, el autosilenciado de fondo y **Audio de baja latencia** están en la pantalla **Salida de audio**. Consulta [](#sound). Lo que SandFly dice de cada elemento, como las sugerencias de uso, la puntuación y los emojis, está en la pantalla **Verbosidad**. Consulta [](#verbosity).

### Elegir un motor de voz {#speech-engine}

SandFly usa su propia opción de motor de voz, independiente del motor predeterminado de Android.

1. Ve a **Voz** > **Motor de texto a voz**.
2. Elige un motor instalado, o **Predeterminado del sistema** para usar el motor configurado en Android.

**Idioma** y **Voz**, debajo de **Motor de texto a voz**, establecen el idioma y la voz de **Predeterminado de SandFly**:

- **Idioma**: **Predeterminado**, o uno de los idiomas del motor.
- **Voz**: **Predeterminado**, o una de las voces del motor en el idioma elegido. Si eliges una voz mientras **Idioma** está en **Predeterminado**, **Idioma** también cambia al idioma de esa voz.

Las dos listas muestran "Cargando" mientras SandFly inicia el motor para listar sus idiomas y voces. Al elegir otro motor, las dos vuelven a **Predeterminado**. Con las dos en **Predeterminado**, SandFly habla en el idioma configurado para el motor en Android o, si no hay ninguno, en el idioma del sistema. El texto en otros idiomas igual cambia de idioma, y los idiomas que tienen una voz en **Voces por idioma** usan esa voz. Consulta [](#speech-voices-by-language).

**Voz** > **Configuración de texto a voz del sistema** abre la configuración de texto a voz de Android, donde puedes instalar voces y elegir el motor predeterminado del sistema. No aparece en los televisores.

El control de lectura **Motor de voz** cambia entre los motores instalados cuando deslizas hacia arriba o hacia abajo. Cambia el motor de **Predeterminado de SandFly** y pone **Idioma** y **Voz** en **Predeterminado**, por eso no está disponible mientras hay un perfil de voz en uso. No está en los controles de lectura de forma predeterminada. Para agregarlo, ve a **Controles de lectura**. Consulta [](#commands).

Algunos motores reproducen el audio por su cuenta, como los motores que pasan el texto a otros motores. SandFly los detecta y reproduce su voz de la forma habitual, en lugar de usar **Audio de baja latencia**. Auto TTS, Smart TTS y Easy Voice siempre hablan de la forma habitual.

### Cambiar la velocidad, el tono y el volumen de la voz {#speech-rate}

Los controles deslizantes del grupo **Voz** establecen la voz de **Predeterminado de SandFly**. Solo están disponibles mientras SandFly está activado.

- **Velocidad de habla**: de 10% a 600%. El valor predeterminado es 100%.
- **Tono de voz**: de 20% a 200%. El valor predeterminado es 100%.
- **Volumen de voz**: de 1 a 100. El valor predeterminado es 100.

**Paso de velocidad de habla**, debajo de **Velocidad de habla**, establece cuánto cambia la velocidad cada vez con los controles deslizantes **Velocidad de habla** de esta pantalla y de los perfiles de voz, el control de lectura **Velocidad de habla** y los comandos de velocidad de habla. **10% de la velocidad**, el valor predeterminado, cambia la velocidad en uso en una décima parte. **1%**, **2%**, **5%**, **10%** y **20%** pasan al siguiente múltiplo de ese paso, por ejemplo de 133% a 135% con **5%**.

**Aumento de velocidad de habla**, debajo de **Paso de velocidad de habla**, hace que la voz sea de 1.25 a 6 veces más rápida que la velocidad de habla, con el mismo tono. El valor predeterminado es **Desactivado**. Con **Salida de audio** > **Audio de baja latencia** activado, SandFly acelera el audio del motor mientras lo reproduce, hasta 6 veces la velocidad del motor. La voz que se reproduce de la forma habitual, por ejemplo durante una llamada, mientras se usa el micrófono o con **Audio de baja latencia** desactivado, se envía al motor a la velocidad de habla multiplicada por el aumento, hasta la velocidad más alta del motor: 400% para el motor de voz de Google y 600% para los demás motores.

En Android 11 y versiones posteriores, cuando el motor de **Predeterminado de SandFly** es el motor de voz de Google, **Mantener el modelo de voz más reciente de Google** le pide a Google que sintetice hasta el doble de la velocidad normal y con el tono normal. SandFly aplica la velocidad y el tono elegidos durante la reproducción. El interruptor está desactivado de forma predeterminada, así que Google recibe directamente la velocidad y el tono elegidos. Con el interruptor activado, SandFly reproduce la voz de Google aunque **Audio de baja latencia** esté desactivado.

**Restablecer configuración de habla**, debajo de **Volumen de voz**, pone la velocidad, el tono y el volumen de la voz en 100%, desactiva **Aumento de velocidad de habla** y cambia la voz en uso a **Predeterminado de SandFly**, después de una confirmación. No cambia los perfiles de voz, las voces por idioma ni el motor, el idioma y la voz.

Mientras hay un perfil de voz en uso, el elemento **Perfiles de voz** muestra "En uso:" y el nombre del perfil, y estos controles deslizantes no cambian cómo suena. En ese caso, cambiar la velocidad o el tono con comandos o controles de lectura cambia el perfil en uso. Consulta [](#speech-voice-profiles).

También puedes cambiar la voz sin abrir la configuración:

- El control de lectura **Velocidad de habla**, que está en los controles de lectura de forma predeterminada: desliza hacia arriba o hacia abajo para cambiar la velocidad.
- Los comandos **Aumentar la velocidad de habla**, **Disminuir la velocidad de habla**, **Aumentar el tono de voz** y **Disminuir el tono de voz**, para gestos, combinaciones de teclas y menús.
- Los comandos **Aumentar el volumen de voz**, **Disminuir el volumen de voz** y **Restablecer la velocidad de habla y el tono de voz**, en el grupo de comandos **Voz**, que tienen combinaciones de teclas predeterminadas. Consulta [](#appendix-keyboard-shortcuts).

Para elegir si la voz se reproduce con el volumen de accesibilidad, multimedia, del tono de llamada o de llamada, consulta [](#sound-speech-volume). Para cambiar el volumen de la voz con las teclas de volumen, consulta [](#buttons-speech-volume).

### Voz antes del primer desbloqueo {#speech-before-first-unlock}

Después de que el dispositivo se inicia, y hasta que lo desbloqueas por primera vez, Android solo ejecuta los motores de voz compatibles con el inicio directo, como el motor que vino con el dispositivo. Si **Motor de texto a voz** no es uno de ellos, SandFly usa otro motor instalado hasta el primer desbloqueo.

**Voz** > **Antes del primer desbloqueo** establece la voz que se usa hasta el primer desbloqueo:

- **Motor de texto a voz**: uno de los motores que pueden funcionar antes del primer desbloqueo.
- **Velocidad de habla**: de 10% a 600%.
- **Tono de voz**: de 20% a 200%.
- **Volumen de voz**: de 1% a 100%.

Cada opción empieza con **Igual que** y el nombre de la opción en la pantalla **Voz**, como **Igual que Velocidad de habla**. Ese es el valor predeterminado, y usa la opción de la pantalla **Voz** o la del perfil de voz en uso. Las demás opciones se aplican por encima del perfil de voz en uso. Los efectos de voz son los mismos que después del primer desbloqueo.

Cuando desbloqueas el dispositivo, SandFly vuelve al motor, la velocidad, el tono y el volumen habituales. Los comandos y controles de lectura de velocidad y tono de voz cambian la configuración habitual, no esta.

### Repetir la última frase más lento {#speech-repeat-slower}

El comando **Repetir la última frase leída más lento**, del grupo de comandos **Lectura**, vuelve a decir una vez la última frase leída, más lento y con la misma voz. La velocidad de habla no cambia, así que el siguiente elemento se lee a la velocidad habitual.

**Voz** > **Repetir más lento en** establece cuánto más lento: 5%, 10%, 15%, 20%, 25%, 30%, 40% o 50%. El valor predeterminado es 15%.

Para usar el comando, asígnalo a un gesto o a una combinación de teclas, o agrégalo a un menú. Consulta [](#commands).

### Velocidad de habla al deletrear {#speech-spelling-rate}

**Voz** > **Velocidad de habla al deletrear**, en el grupo **Voz**, establece la velocidad de **Deletrear la última frase leída** y **Deletrear el campo de contraseña**, como porcentaje de la velocidad de habla: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150% o 200%. El valor predeterminado es 100%. La lectura por carácter no cambia.

### Perfiles de voz {#speech-voice-profiles}

Un perfil de voz es un conjunto de opciones de voz al que puedes cambiar de una vez: un motor de voz, idioma, voz, volumen, velocidad, tono, efectos de voz y **Enviar el texto largo de a una oración**. Por ejemplo, un perfil puede usar otro motor para leer textos largos mientras **Predeterminado de SandFly** sigue siendo rápido.

**Predeterminado de SandFly** siempre está en la lista. Usa la configuración de la pantalla **Voz**. Mientras hay un perfil en uso, toda la voz usa el motor y la voz del perfil, así que SandFly no cambia de idioma ni de dialecto, salvo en los idiomas que tienen una voz propia en **Voces por idioma**. Consulta [](#speech-voices-by-language).

Los perfiles de voz también se usan para los emojis, los números y los idiomas: consulta [](#speech-emoji), [](#speech-numbers) y [](#speech-voices-by-language).

#### Agregar un perfil de voz {#speech-add-voice-profile}

1. Ve a **Voz** > **Perfiles de voz**.
2. Elige **Agregar perfil de voz**.
3. Ingresa un nombre, o deja el campo vacío para usar el nombre sugerido, como "Perfil de voz 1". Elige **Aceptar**.

SandFly abre la configuración del perfil nuevo. Un perfil nuevo empieza con el volumen, la velocidad, el tono, los efectos de voz y **Enviar el texto largo de a una oración** de **Predeterminado de SandFly**, y con su idioma y su voz cuando el perfil usa el mismo motor.

#### Configuración de un perfil de voz {#speech-voice-profile-settings}

Para cambiar un perfil, ve a **Voz** > **Perfiles de voz** y elige el perfil.

- **Nombre**: cambia el nombre del perfil.
- **Motor de texto a voz**: el motor del perfil. Un motor que ya no está instalado aparece con "no instalado".
- **Idioma** y **Voz**: igual que en la pantalla **Voz**, para este perfil.
- **Volumen de voz**, **Velocidad de habla**, **Aumento de velocidad de habla** y **Tono de voz**: igual que en la pantalla **Voz**, para este perfil.
- **Reproducir muestra**: lee una oración de muestra con el motor, la voz, el volumen, la velocidad, el tono y los efectos de voz configurados aquí, en el idioma del perfil si SandFly tiene la oración en ese idioma. "No se reprodujo la muestra" significa que el motor no se inició o devolvió un error.
- **Efectos de voz**: los efectos de voz de este perfil. Consulta [](#voice-effects). No disponible en relojes.
- **Enviar el texto largo de a una oración**: igual que en la pantalla **Voz**, para este perfil. Consulta [](#speech-pronunciation).
- **Mantener el modelo de voz más reciente de Google**: igual que en la pantalla **Voz**, para este perfil. Aparece cuando el motor del perfil es el motor de voz de Google, en Android 11 y versiones posteriores. Desactivado de forma predeterminada.
- **Mantener el motor iniciado**: mantiene en funcionamiento el motor de este perfil mientras se usa otro motor y la pantalla está encendida, para que al cambiar al perfil no haya que esperar a que el motor se inicie. Cada motor que se mantiene iniciado funciona como un proceso propio. Desactivado de forma predeterminada.
- **Mover hacia arriba** y **Mover hacia abajo**: solo en relojes. En los teléfonos, los perfiles se mueven en la lista.
- **Borrar perfil de voz**: borra el perfil después de que lo confirmas.

#### Cambiar de perfil de voz {#speech-switch-voice-profile}

- **Voz** > **Perfiles de voz** > **Perfil de voz en uso**: elige **Predeterminado de SandFly** o un perfil.
- El control de lectura **Perfil de voz**: desliza hacia arriba o hacia abajo para recorrer **Predeterminado de SandFly** y los perfiles, en el orden de la pantalla **Perfiles de voz**. No está en los controles de lectura de forma predeterminada. Para agregarlo, ve a **Controles de lectura**.
- Los comandos **Elegir perfil de voz**, **Siguiente perfil de voz** y **Perfil de voz anterior**, del grupo de comandos **Voz**.
- Cuando tienes un perfil, el grupo de comandos **Perfiles de voz** tiene un comando **Usar perfil de voz** para **Predeterminado de SandFly** y para cada perfil, para gestos, combinaciones de teclas y menús.

También puedes agregar un elemento **Perfil de voz** al menú de SandFly. Consulta [](#commands).

#### Ordenar, cambiar el nombre y borrar perfiles de voz {#speech-manage-voice-profiles}

En la pantalla **Perfiles de voz**:

- Para mover un perfil, mantenlo presionado y arrástralo hacia arriba o hacia abajo, o usa sus acciones **Mover hacia arriba** y **Mover hacia abajo**. SandFly anuncia encima o debajo de qué perfil lo movió.
- Para cambiar el nombre de un perfil o borrarlo, usa sus acciones **Cambiar nombre** y **Borrar**, o mantén presionado el perfil para abrir un menú con ellas.

**Mantener iniciado el motor del perfil de voz anterior**, en la pantalla **Perfiles de voz**, mantiene en funcionamiento el motor del perfil que se usó antes del actual mientras la pantalla está encendida, para que al volver a él no haya que esperar a que el motor se inicie. Está desactivado de forma predeterminada.

### Voz y velocidad de los emojis {#speech-emoji}

Dos opciones del grupo **Voz** cambian cómo suenan los emojis:

- **Voz de los emojis**: **Igual que la voz**, el valor predeterminado, o un perfil de voz para leer los emojis.
- **Velocidad de habla de los emojis**: la velocidad de los emojis como porcentaje de la velocidad de habla, de 50% a 300%. El valor predeterminado es 100%.

Se aplican tanto si el motor de voz lee los emojis como si SandFly los reemplaza por sus nombres. Si los emojis se leen, y cómo, se configura en **Verbosidad** > **Emojis**. Consulta [](#verbosity-emoji).

### Voz de los números {#speech-numbers}

**Voz** > **Voz de los números** establece un perfil de voz para los números escritos con cifras occidentales, como "2", "2:30", "1,000.5", "10-20" o "2 PM", dentro de un texto que se lee con otra voz, como un texto en bengalí o hindi que tiene una voz propia en **Voces por idioma**. **Igual que la voz**, el valor predeterminado, lee los números con la voz del texto que los rodea.

Con un perfil de voz elegido, cada número de un texto que se lee con otra voz se lee por separado con la voz del perfil. Los números de un texto que se lee con la voz del perfil se quedan en el texto. Un número incluye la puntuación entre sus cifras (`:` `.` `,` `-` `/`), un `+` antes, un `%` después, y AM o PM después. Las cifras que forman parte de una palabra, como "mp3", no son números. Consulta [](#speech-voices-by-language).

### Voz para los comentarios de comandos y la edición de texto {#speech-command-feedback}

**Voz** > **Voz para los comentarios de comandos y la edición de texto** establece la voz que dice lo que hizo un comando o una edición de texto. Incluye las respuestas de los comandos, como la hora y la fecha, el nivel de batería, el estado y el título de la ventana, y el resultado de copiar, cortar y pegar. No incluye los comandos por voz, las preguntas y respuestas de la IA ni la voz de las macros. **La voz de SandFly**, el valor predeterminado, los dice como siempre. Un perfil de voz los dice con la voz de ese perfil. Consulta [](#speech-voice-profiles).

La voz desactivada o silenciada, el filtro de voz y las reescrituras de los scripts, el diccionario de pronunciación y el historial de voz se aplican como a cualquier otra voz, así que **Repetir la última frase leída** también repite estos textos. Un toque, un gesto o una tecla que detiene la voz de SandFly también detiene esta voz, y solo lo que ella dice. Mientras el perfil lee una notificación, la propia voz de SandFly dice el texto, para que la notificación no se corte. Los comandos que copian, pegan o seleccionan texto no detienen una notificación que está leyendo un perfil de voz, como sí lo hacen otros gestos y combinaciones de teclas, para que la notificación continúe.

**Leer los comentarios de comandos sobre la voz de SandFly** está disponible mientras hay un perfil de voz elegido. Desactivada, la respuesta espera en la cola de voz de SandFly. Activada, se dice de inmediato, por encima de lo que SandFly está diciendo. Está desactivada de forma predeterminada.

**Poner en cola la respuesta de los comandos** establece qué pasa cuando das un comando mientras todavía se dice la respuesta de otro comando, por ejemplo la hora y la fecha y luego el nivel de batería. Activada, el valor predeterminado, la respuesta nueva espera a la anterior. Desactivada, reemplaza a la anterior, así que escuchas la última respuesta de inmediato. Solo se reemplaza la respuesta de un comando: la voz y las notificaciones que la rodean continúan. Se aplica con la voz de SandFly y con un perfil de voz, también con **Leer los comentarios de comandos sobre la voz de SandFly** activada; en ese caso, la respuesta nueva detiene la anterior en el perfil y la voz de SandFly no se corta. Esto incluye una respuesta nueva dicha con la voz de SandFly, como cuando el perfil lee una notificación. Las notificaciones tienen su propia opción, **Notificaciones** > **Cuando se lee otra notificación**.

Si el motor del perfil de voz no se inicia en 2 segundos, la propia voz de SandFly dice el texto. Con **Leer los comentarios de comandos sobre la voz de SandFly** activada, en cambio, el texto se descarta.

### Voz para los mensajes emergentes {#speech-popups}

**Voz** > **Voz para los mensajes emergentes** establece la voz que dice los mensajes emergentes, los mensajes cortos que Android y las apps muestran sobre la pantalla durante unos segundos, como "Presiona Atrás de nuevo para salir". **La voz de SandFly**, el valor predeterminado, los dice como siempre. Un perfil de voz los dice con la voz de ese perfil. Consulta [](#speech-voice-profiles).

Funciona igual que **Voz para los comentarios de comandos y la edición de texto**: se aplican la voz desactivada o silenciada, el filtro de voz, el diccionario y el historial de voz; un toque o un gesto que detiene la voz de SandFly también detiene esta voz, y las notificaciones que lee el mismo perfil continúan.

**Leer los mensajes emergentes sobre la voz de SandFly** está disponible mientras hay un perfil de voz elegido. Desactivada, el mensaje emergente espera en la cola de voz de SandFly, después de lo que SandFly está diciendo y de lo que está en cola antes que él, y lo que viene después espera a que termine el mensaje. Activada, el mensaje igual espera su turno en la cola, pero su voz lo dice por encima de lo que viene después, que no lo espera. Está desactivada de forma predeterminada.

**Poner en cola los mensajes emergentes** establece qué pasa cuando llega un mensaje emergente mientras se dice otro. Activada, el valor predeterminado, el mensaje nuevo espera al anterior. Desactivada, reemplaza al anterior. Con **Leer los mensajes emergentes sobre la voz de SandFly** activada, la voz deja de decir el anterior, también cuando la voz de SandFly dice el nuevo mensaje. Solo se reemplazan los mensajes emergentes.

### Voz para el eco del teclado {#speech-keyboard-echo}

**Voz** > **Voz para el eco del teclado** establece la voz que dice lo que escribes y borras con el teclado en pantalla, el teclado físico, el teclado braille y el de escritura a mano, y con una pantalla braille. **La voz de SandFly**, el valor predeterminado, lo dice como siempre. Un perfil de voz lo dice con la voz de ese perfil. Consulta [](#speech-voice-profiles). Lo que se dice al escribir se configura en **Escritura** > **Eco de teclado**. Consulta [](#typing-keyboard-echo).

La siguiente tecla interrumpe la voz. Mientras el perfil lee una notificación, la propia voz de SandFly dice el texto.

### Efectos de voz {#voice-effects}

**Voz** > **Efectos de voz** establece un ecualizador de 11 bandas y efectos de compresión para **Predeterminado de SandFly**. **Efectos de voz**, en la pantalla de un perfil de voz, los establece para ese perfil. Un perfil nuevo empieza con los efectos de voz de **Predeterminado de SandFly**, incluidos los efectos propios de cada salida y dispositivo Bluetooth. Los efectos de voz no están disponibles en los relojes.

La pantalla **Efectos de voz** tiene:

- **Usar efectos de voz**: activa o desactiva el ecualizador y los efectos sin cambiarlos. Activado de forma predeterminada.
- **Salida**: **Todas las salidas**, **Altavoz del teléfono**, **Auriculares con cable**, **Bluetooth** y luego cada dispositivo Bluetooth por su nombre: los que están conectados ahora y los que tienen efectos guardados. Las opciones de abajo son las de la salida o el dispositivo elegido. La salida y el dispositivo donde se reproduce la voz ahora aparecen como "en uso". La pantalla se abre con el dispositivo o la salida en uso si tiene efectos propios; si no, con **Todas las salidas**.
- **Efectos propios para esta salida**: aparece en todas las opciones menos en **Todas las salidas**. Activado: la salida o el dispositivo usa su propio ajuste, sus efectos y sus bandas, que empiezan como los que usaba antes. Desactivado: una salida usa los de **Todas las salidas**, y un dispositivo Bluetooth los de **Bluetooth**; los propios se conservan. Desactivado de forma predeterminada.
- **Ajuste predeterminado**: **Plano**, **Claridad**, **Refuerzo de graves**, **Reducción de graves**, **Refuerzo de agudos**, **Reducción de agudos**, **Cálido**, **Reducir aspereza**, **Reducir sibilancia**, **Altavoz pequeño** o **Graves profundos**, y luego tus preajustes guardados. Un preajuste establece las bandas y los efectos. Las bandas empiezan planas y los efectos desactivados. Si cambias una banda o un efecto, **Ajuste predeterminado** pasa a **Personalizado**.
- **Guardar como preajuste**: guarda las bandas y los efectos como un preajuste con nombre. Los preajustes guardados aparecen para **Predeterminado de SandFly** y para cada perfil de voz. Puedes guardar hasta 50 preajustes.
- **Preajustes guardados**: muestra los preajustes guardados y luego **Importar desde archivo**. Elige un preajuste para **Cambiar nombre**, **Eliminar** o **Exportar a archivo**, que guarda el preajuste como un archivo. **Importar desde archivo** agrega las bandas y los efectos de un archivo guardado con **Exportar a archivo** como un preajuste guardado, con un nombre que empieza siendo el nombre del archivo. Eliminar un preajuste no cambia los efectos de voz configurados con él.
- **Exportar a archivo**: guarda las bandas y los efectos de la salida o el dispositivo elegido como un archivo, para usarlos en otro teléfono o con otra voz.
- **Importar desde archivo**: reemplaza las bandas y los efectos de la salida o el dispositivo elegido por los de un archivo guardado con **Exportar a archivo**. **Usar efectos de voz** y **Efectos propios para esta salida** no cambian.
- **Compresión de graves**, **Compresión de voz** y **Compresión de agudos**: **Desactivado**, **Bajo**, **Medio** o **Alto**. Cada una comprime la voz en su rango, por debajo de 200 Hz, de 200 Hz a 4 kHz, o por encima de 4 kHz, y sube su nivel, para que las partes suaves del rango suenen más fuerte. **Graves profundos** usa **Compresión de graves** en **Medio**.
- **Ecualizador**: un control deslizante para cada banda: 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz y 16 kHz, cada uno de -12 dB a +12 dB.

Cuando una banda refuerza o un efecto está activado, un limitador evita que la voz se sature.

**Altavoz del teléfono** incluye el auricular. **Auriculares con cable** incluye los auriculares y cascos USB. **Bluetooth** incluye los altavoces y audífonos Bluetooth. Un dispositivo Bluetooth se distingue por su nombre, así que dos dispositivos con el mismo nombre comparten sus efectos, y si cambias el nombre de un dispositivo, empieza sin efectos propios. Un dispositivo aparece en la lista mientras está conectado, y sigue apareciendo una vez que activaste **Efectos propios para esta salida** para él. Se guardan efectos para hasta 50 dispositivos por voz; a partir de ahí, se descarta el dispositivo cuyos efectos se cambiaron hace más tiempo, primero uno sin efectos propios. Las demás salidas, como HDMI y la transmisión, usan los efectos de **Todas las salidas**. SandFly revisa la salida cuando se conecta o se quita una salida, y como mucho cada 2 segundos cuando empieza a hablar. Después de un cambio en el selector de salida de Android, la primera voz puede tener todavía los efectos de la salida anterior.

Los efectos de voz se aplican a la voz que SandFly reproduce con **Salida de audio** > **Audio de baja latencia**. Con **Audio de baja latencia** desactivado, se aplican como efecto de audio en Android 9 y versiones posteriores, si el dispositivo lo admite. Si no, el elemento **Efectos de voz** dice "Requiere Salida de audio > Audio de baja latencia". Los motores que pasan el texto a otros motores solo aplican el efecto si también pasan la sesión de audio. Consulta [](#sound).

Controles de lectura: **Efectos de voz** activa o desactiva los efectos de voz de la voz en uso, y cada banda del ecualizador tiene un control de lectura, como **Ecualizador 1 kHz**. Desliza hacia arriba o hacia abajo para cambiar la banda en 1 dB. Los controles de lectura de las bandas cambian las bandas del dispositivo Bluetooth o de la salida en uso si tiene efectos propios; si no, las de **Todas las salidas**. No están en los controles de lectura de forma predeterminada. Para agregarlos, ve a **Controles de lectura**. El comando **Usar efectos de voz**, del grupo de comandos **Voz**, activa o desactiva los efectos de voz.

### Idiomas {#speech-languages}

Cuando una app marca un texto como de otro idioma, SandFly cambia a la voz de ese idioma. El grupo **Idiomas** establece cómo:

- **Cambiar de idioma automáticamente**: cambia a la voz de otro idioma para el texto en ese idioma. Activado de forma predeterminada.
- **Cambiar de dialecto automáticamente**: cambia a otra variante regional del idioma de la voz, como inglés británico para un texto marcado como inglés británico mientras la voz habla inglés de Estados Unidos. Activado de forma predeterminada.
- **Voces por idioma**: los idiomas que lees, cada uno con una voz. Consulta [](#speech-voices-by-language).
- **Identificar idiomas por las palabras**: distingue por sus palabras los idiomas que se escriben con el mismo sistema de escritura, en el texto que las apps no marcan. Desactivado de forma predeterminada.

Con un cambio desactivado, SandFly lee el texto con la voz en uso, sin pausas alrededor.

SandFly busca en segundo plano la voz del motor para cada idioma y la guarda para la próxima vez que se inicie, hasta que se actualice el motor de voz. Cuando el motor se inicia, SandFly busca las voces de los idiomas de **Voces por idioma**, de los idiomas del dispositivo y de los idiomas de los teclados habilitados, y vuelve a revisar las guardadas. Para otro idioma, la voz se busca la primera vez que se lee un texto en ese idioma. Hasta que se encuentra la voz, lo que puede tardar unos segundos, y para un idioma que el motor no tiene, el texto se lee con la voz en uso.

Con **Cambiar de idioma automáticamente** activado, SandFly también detecta el idioma del texto que las apps no marcan, por su sistema de escritura, como letras árabes o griegas en un texto en inglés, y por letras que solo usa uno de tus idiomas. En una app configurada con su propio idioma, el texto que la app no marca se lee en el idioma de la app, salvo que se detecte otro idioma en él. Cuando una app marca un texto como de un idioma que no se escribe con el sistema de escritura del texto, como un texto en cirílico marcado como inglés, SandFly detecta el idioma como en un texto sin marca. El texto en un sistema de escritura que no usa ninguno de tus idiomas se lee en el idioma cuyas letras usa, como ucraniano para el cirílico con є, ї o ґ, y si no, en el idioma que más se escribe con ese sistema, como ruso para el cirílico. **Identificar idiomas por las palabras** usa la identificación de idiomas en el dispositivo, para fragmentos de texto de al menos 12 letras. Cuando las palabras de un fragmento no se identifican como uno de tus idiomas, el fragmento se lee en el idioma tuyo cuyas letras propias usa, si es solo uno.

Los comandos **Cambiar de idioma automáticamente** e **Identificar idiomas por las palabras**, del grupo de comandos **Voz**, activan o desactivan estas opciones.

#### Voces por idioma {#speech-voices-by-language}

**Voz** > **Voces por idioma** muestra los idiomas que agregas. Cada idioma se lee con **Predeterminado de SandFly**, con la voz del motor para ese idioma, o con un perfil de voz. Usa un perfil cuando el motor predeterminado tiene una voz para el idioma que no quieres usar.

Para agregar un idioma:

1. Ve a **Voz** > **Voces por idioma**.
2. Elige **Agregar idioma**. SandFly muestra los idiomas de todos los motores instalados.
3. Elige el idioma. SandFly lo agrega con **Predeterminado de SandFly**.
4. Para usar un perfil de voz, elige el idioma en la lista y luego el perfil.

Para quitar un idioma, elígelo y elige **Quitar idioma**.

Cuando dos o más de los idiomas de la lista, o un idioma de la lista y el idioma de la voz, comparten un sistema de escritura, como el inglés y el francés en alfabeto latino, la pantalla muestra una lista para ese sistema, como **Sistema de escritura latino**. Establece el idioma del texto escrito con ese sistema cuando no hay otra forma de identificarlo.

#### Cambiar el idioma de voz {#speech-spoken-language}

El control de lectura **Idioma de voz** y el comando **Cambiar el idioma de voz** cambian el idioma de la voz Predeterminado de SandFly. Mientras hay un perfil de voz en uso, el perfil establece el idioma y el control de lectura no tiene valor. Un idioma que se instala en el motor mientras SandFly está funcionando aparece la segunda vez que usas el control de lectura o el comando, un minuto o más después de instalarlo. El control de lectura no está en los controles de lectura de forma predeterminada.

### Pronunciación {#speech-pronunciation}

El grupo **Pronunciación** tiene:

- **Utilizar los cambios de tono**: lee el texto borrado con un tono más bajo en lugar de decir "borrado" después. Activado de forma predeterminada.
- **Deletrear con ejemplos al revisar**: para las letras que recorres o seleccionas por carácter, y el texto que se deletrea.
- **Deletrear con ejemplos al escribir**: para las teclas del teclado y las letras que escribes o borras.
- **Enviar el texto largo de a una oración**: para motores de voz que tardan en detenerse, como Gryphon, para que un deslizamiento detenga el texto largo de inmediato. Muchos motores hacen pausas más largas entre oraciones enviadas por separado, así que déjala desactivada si tu motor se detiene rápido. Desactivada de forma predeterminada.
- **Leer los saltos de línea como espacios**: lee el texto sin las pausas de los saltos de línea. Desactivado de forma predeterminada.
- **Usar el diccionario de voz**, **Diccionario de voz** y **Diccionario de símbolos**: consulta [](#speech-dictionary).

Cada una de las dos opciones de letras con ejemplos tiene cuatro opciones:

- **Desactivado**: dice solo la letra.
- **Después de la letra, con retraso, como "h, hotel"**: el valor predeterminado. Cuando avanzas por carácter, la palabra llega después de una breve pausa, y si sigues avanzando antes, se omite.
- **Después de la letra, sin retraso, como "h hotel"**.
- **En lugar de la letra, como "hotel"**.

Las palabras de ejemplo están en el idioma elegido con el selector de idioma o, si no, en el idioma del sistema. Una letra que no tiene palabra en ese idioma recibe una en el idioma en que se lee la letra, como japonés para el kana. No todos los idiomas tienen palabras de ejemplo.

### Diccionario de voz {#speech-dictionary}

**Voz** > **Diccionario de voz** cambia cómo se lee el texto en toda la voz, por ejemplo una palabra que se dice como otra, o un símbolo que se dice como un espacio. Las entradas se aplican en orden, cada una al texto que dejó la anterior. También se aplican en la configuración de SandFly, salvo en las pantallas de los diccionarios de voz, de símbolos y braille y sus cuadros de diálogo, que se leen tal como están escritos.

Para agregar una entrada:

1. Ve a **Voz** > **Diccionario de voz**.
2. Elige **Agregar un reemplazo**.
3. En **Texto**, ingresa el texto que se busca. En **Pronunciar como**, ingresa lo que se dice en su lugar. Deja **Pronunciar como** vacío para omitir el texto.
4. Para usar la entrada solo en una app, elige **App: Todas las apps** y luego la app.
5. En **Motor de texto a voz: Todos los motores**, elige **Todos los motores**, o el motor para el que es la entrada.
6. Elige **Solo palabras completas**, activado de forma predeterminada, para que coincidan solo palabras completas, y **Expresión regular** para buscar con una expresión regular. Consulta [](#speech-regular-expressions).
7. Elige **Aceptar**.

La pantalla muestra **Todas las apps** y luego cada app que tiene entradas, por su nombre, con la cantidad de entradas. Elige una para abrir sus entradas. **Agregar un reemplazo**, en esa pantalla, agrega una entrada para esa app o para **Todas las apps**.

**Todas las apps** y cada app tienen las acciones de accesibilidad **Eliminar**, que borra sus entradas después de preguntar, y **Exportar a archivo**, que guarda solo sus entradas. **Todas las apps** también tiene **Importar desde archivo**. Después de **Eliminar** en una app, el foco pasa a la app siguiente, o a la anterior cuando era la última.

Elige una entrada para **Editar**, **Elige una aplicación** y **Quitar**. **Elige una aplicación** limita la entrada a una app, o a **Todas las apps**. Una entrada para una app se aplica mientras una ventana de esa app es la última que se mostró. Las entradas se aplican en el orden en que se agregaron, sea cual sea su app.

Una entrada para un motor de texto a voz se aplica solo al texto que dice ese motor: como motor de SandFly, como el motor al que SandFly cambia cuando un motor falla, o como el motor de un perfil de voz que lo dice, como uno elegido en **Voz para los comentarios de comandos y la edición de texto**, **Voz de los emojis** o **Voces por idioma**. Para ese motor, reemplaza las entradas de **Todos los motores** que buscan el mismo texto. Las entradas para un motor se aplican después de las entradas para todos los motores.

**Importar desde archivo** y **Exportar a archivo** cargan y guardan las entradas como un archivo, con la app y el motor de texto a voz de cada entrada. Consulta [](#api-item-files).

**Ignorar los diacríticos y las formas de letras del árabe**, desactivada de forma predeterminada, hace que las entradas sin **Expresión regular** coincidan con texto árabe sin sus diacríticos (tashkeel) ni tatweel, con أ, إ, آ y ٱ como ا, y ى como ي. Así, una entrada cubre todas las formas de escribir la palabra, como أحمد, احمد y أَحْمَد. Los diacríticos de la última letra de una coincidencia se reemplazan con ella; el texto de alrededor conserva sus diacríticos. La opción está en la pantalla **Diccionario de voz** cuando SandFly o el dispositivo están en árabe, o cuando una entrada tiene texto árabe.

Para leer un texto sin las entradas, por ejemplo para escuchar cómo pronuncia una palabra el motor de voz, desactiva **Voz** > **Usar el diccionario de voz**. Las entradas se conservan. El comando **Activar o desactivar el diccionario de voz**, de la categoría **Voz**, activa o desactiva la opción y anuncia "Diccionario de voz activado" o "Diccionario de voz desactivado". El diccionario de símbolos sigue aplicándose mientras el diccionario de voz está desactivado.

El diccionario braille, para pantallas braille, está en la configuración de braille. Consulta [](#braille).

#### Expresiones regulares {#speech-regular-expressions}

Con **Expresión regular** activada, el texto que se busca en el diccionario de voz y en el diccionario braille es una expresión regular, igual que el texto de elemento de los pasos y pruebas de las macros con **Expresión regular** activada. SandFly usa expresiones regulares de Java, como las apps de Android.

| Expresión | Coincide con |
| --- | --- |
| `.` | Un carácter cualquiera. |
| `*` | El carácter o grupo anterior, cualquier cantidad de veces o ninguna. |
| `+` | El carácter o grupo anterior, una vez o más. |
| `?` | El carácter o grupo anterior, una vez o ninguna. |
| `{2,4}` | El carácter o grupo anterior, de 2 a 4 veces. |
| `[abc]` | Uno de los caracteres entre corchetes. `[a-z]` es un rango. |
| `[^abc]` | Un carácter que no está entre los corchetes. |
| `\d` | Una cifra. |
| `\s` | Un espacio, una tabulación o un salto de línea. |
| `\w` | Una letra, cifra o guion bajo, en cualquier idioma. |
| `\b` | El inicio o el final de una palabra. |
| `^` y `$` | El inicio y el final del texto. |
| `(` y `)` | Un grupo: `(ha)+` coincide con "ha", "haha" y "hahaha". |

Una barra vertical coincide con lo que está a cualquiera de sus lados: `cat|dog` coincide con "cat" o "dog", y `(Send|OK)` con cualquiera de las dos palabras dentro de una expresión más larga. Para buscar uno de los caracteres `.*+?^$|()[]{}\` en sí, ponle una barra invertida delante: `\.` coincide con un punto y `\?` con un signo de interrogación.

En los diccionarios de voz y braille, una expresión regular solo coincide con las letras en las mayúsculas o minúsculas que escribes. Para no distinguir mayúsculas y minúsculas, empiézala con `(?i)`: `(?i)wifi` coincide con "wifi", "WiFi" y "WIFI", también en otros alfabetos. Las entradas sin **Expresión regular** nunca distinguen mayúsculas y minúsculas. Las macros nunca las distinguen.

**Solo palabras completas** no se aplica a una expresión regular. En su lugar, pon `\b` al inicio y al final: `\bcat\b` coincide con "cat" pero no con "category".

En **Pronunciar como**, `$1` es el texto que coincidió con el primer grupo, `$2` con el segundo, y `$0` toda la coincidencia. Para decir un signo de dólar, escribe `\$`; para una barra invertida, escribe `\\`. Una entrada cuyo reemplazo nombra un grupo que la expresión no tiene no cambia nada.

Ejemplos para el diccionario de voz:

- `(?i)\bwi-?fi\b`, pronunciado como `Wi-Fi`: "wifi", "WiFi" y "wi-fi" se dicen todos igual.
- `(\d+)%`, pronunciado como `$1 percent`: "50%" se dice "50 percent".
- `(\d+):(\d\d)`, pronunciado como `$1 hours $2`: "10:30" se dice "10 hours 30".
- `!{2,}`, pronunciado como `!`: "!!!" se dice como un solo signo de exclamación.
- `\b\d{6,}\b`, pronunciado como `number`: los números de 6 cifras o más se dicen "number".

En una macro, **Tocar elemento** con el texto de elemento `^(Send|Submit)$` y **Expresión regular** activada toca un elemento cuyo texto completo es "Send" o "Submit", en mayúsculas o minúsculas.

Una entrada del diccionario cambia todas las coincidencias del texto. En los textos de más de 5,000 caracteres, como una página entera leída de una vez, no se busca con expresiones regulares. Las macros buscan en los primeros 1,000 caracteres de cada texto. SandFly rechaza una expresión que repite un grupo que tiene dentro una repetición o una barra vertical, como `(a+)+`, en las entradas del diccionario, los archivos importados y las macros.

#### Diccionario de símbolos {#speech-symbol-dictionary}

**Voz** > **Diccionario de símbolos** reemplaza símbolos y secuencias de símbolos, en la voz y en una pantalla braille. Una entrada coincide con su texto exacto en cualquier lugar, incluido un punto justo después de una palabra, y no tiene la opción de palabras completas ni de expresión regular. Las entradas se aplican en orden, después del diccionario de voz o del diccionario braille. Puedes agregar hasta 500 entradas.

Elige **Agregar un reemplazo**, ingresa el **Símbolo** y con qué **Reemplazar con**, elige la **App** si la entrada es para una sola app, y elige **Aceptar**. Las entradas aparecen por app y tienen las mismas opciones **Editar**, **Elige una aplicación**, **Quitar**, **Importar desde archivo** y **Exportar a archivo** que el diccionario de voz.

En la voz, las entradas para signos de puntuación que los motores de voz no leen en voz alta, como el punto o la coma, no se aplican mientras **Verbosidad** > **Leer signos de puntuación y símbolos** omite esos signos. Con **Ninguna**, no se aplica en el texto ninguna entrada para un solo símbolo, salvo donde **Leer símbolos que cambian el significado** conserva el símbolo. Consulta [](#verbosity-text).

### Pausar y reanudar la voz {#speech-pause}

El comando **Pausar o reanudar la voz** pausa la voz y la reanuda. De forma predeterminada, es presionar una vez con dos dedos. Consulta [](#appendix-gestures).

Cuando la voz se reanuda:

- Con **Salida de audio** > **Audio de baja latencia** activado, la voz se detiene en medio de la palabra y se reanuda desde el mismo lugar. SandFly guarda hasta 10 segundos de voz en pausa.
- Si no, con los motores que informan la posición de las palabras, la voz se reanuda desde la palabra donde se detuvo.
- Con los motores que no informan la posición de las palabras, como RHVoice y Gryphon, SandFly calcula hasta dónde llegó el motor según la rapidez con que leyó los elementos anteriores, y se reanuda desde el inicio de esa oración o frase. Puede repetir algunas palabras, pero no se salta ninguna.

SandFly no vuelve a reproducir el sonido ni la vibración del elemento cuando la voz se reanuda.

El comando **Activar o desactivar la voz** desactiva y activa toda la voz.

En un teclado físico, presionar Ctrl sola pausa la voz. Las apps no reciben Ctrl sola, salvo las apps de **Combinaciones de teclas** > **Ctrl en apps**. Consulta [](#keyboards-ctrl-in-apps).

### Detener la voz {#speech-stop}

El grupo **Detener la voz** establece qué detiene la voz:

- **Detener la voz al tocar la pantalla**: activado de forma predeterminada. Desactivado, un gesto que ejecuta un comando detiene la voz, salvo los comandos que ajustan la voz o el audio. Presionar dos veces detiene la voz cuando el segundo toque llega a la pantalla. Consulta [](#touch-speech).
- **Interrumpir la voz al escribir**: cuándo un carácter escrito en un teclado físico detiene la voz. **Siempre**, el valor predeterminado, **En campos de edición**, o **Con el eco de teclado**, solo cuando el eco de teclado dice el carácter o la palabra que termina. No disponible en relojes.
- **Interrumpir la voz con Intro**: Intro en un teclado físico detiene la voz. Activado de forma predeterminada. No disponible en relojes.
- **Tapar sensor de proximidad para detener voz**: tapar el sensor de proximidad detiene la voz. Desactivado de forma predeterminada. No aparece en los televisores ni en los dispositivos sin sensor de proximidad.
- **Silenciar durante la grabación**: mientras una app graba sin auriculares conectados, SandFly solo habla en los 2 segundos siguientes a un toque, un gesto, una tecla o una entrada braille, y no dice el resto de la voz, como las notificaciones, ni reproduce sus sonidos, para que no queden grabados. Las vibraciones siguen funcionando. Desactivado de forma predeterminada.

En un teclado físico, todas las teclas detienen la voz, salvo las teclas modificadoras, las teclas de bloqueo y las teclas de volumen, y también todas las combinaciones con Ctrl, Alt o Meta. Los caracteres escritos e Intro siguen las opciones de arriba. La barra espaciadora fuera de un campo de edición siempre detiene la voz.

Mientras otra app graba con el micrófono y durante las llamadas, SandFly igual dice lo que pides con un gesto o una tecla, como la hora, el nivel de batería o el título de la ventana.

Sin auriculares, SandFly deja de hablar cuando una app graba entrada de voz, como un dictado o un asistente de voz, durante medio segundo.

Sin auriculares, cuando una app empieza a grabar mientras mantienes presionado un botón con presionar dos veces y mantener, como el botón de mensaje de voz de WhatsApp, SandFly deja de hablar, y no dice nada más ni reproduce sonidos por lo que omite, hasta que vuelves a tocar la pantalla, hacer un gesto o presionar una tecla, sin importar la opción **Silenciar durante la grabación**. Levantar el dedo del botón, que en WhatsApp bloquea la grabación, no cuenta.

La pantalla no se apaga por inactividad mientras SandFly habla, y el tiempo de espera de la pantalla vuelve a empezar cuando termina la voz. En la pantalla de bloqueo, solo la lectura del elemento enfocado y las descripciones de imágenes mantienen la pantalla encendida; la lectura de notificaciones nunca lo hace. Apagar la pantalla, con el botón de encendido o por inactividad, detiene la voz.

### Historial de voz {#speech-history}

El comando **Historial de voz**, del grupo de comandos **Lectura**, abre una lista de los últimos 100 textos que dijo SandFly, primero los más recientes.

- Elige un texto para **Copiar**, y para **Mostrar todo** cuando la lista acorta el texto.
- **Borrar historial**, al final de la lista, quita todos los textos, después de que lo confirmas cuando hay más de uno.

El historial se guarda solo en la memoria, nunca se guarda en un archivo ni en un registro, y se borra cuando SandFly se desactiva. No incluye la voz mientras un campo de contraseña tiene el foco, ni la voz mientras la lista está abierta. Cada texto se guarda hasta 2,000 caracteres.

Para usar el comando, asígnalo a un gesto o a una combinación de teclas, o agrégalo a un menú. Consulta [](#commands).

### Permitir que otras apps lean texto {#speech-other-apps}

Las apps y los scripts pueden enviar texto a SandFly para que lo lea con tu voz y tu configuración de SandFly. **Voz** > **Permitir que otras apps lean texto** establece qué apps pueden hacerlo:

- **Permitir que otras apps lean texto**: activa o desactiva la voz de otras apps. Desactivado de forma predeterminada.
- **Reproducir un sonido antes de que otras apps lean texto**: reproduce un sonido antes de cada texto de otra app, para que no se confunda con la voz de SandFly. Desactivado de forma predeterminada.
- **Apps**: cada app que se conectó, con una casilla de verificación para permitirla. Una app que puede leer texto con el dispositivo bloqueado también tiene una casilla con su nombre y "con el dispositivo bloqueado". "Ninguna app se conectó todavía." significa que la lista está vacía.

La primera vez que una app intenta leer texto, SandFly muestra una notificación, "¿Permitir que" y el nombre de la app "lea texto con SandFly?", con **Permitir** y **No permitir**. No se lee nada de la app hasta que la permites. No se lee nada de otras apps mientras SandFly está desactivado o en pausa, y las apps no pueden detener ni reemplazar la voz de SandFly.

El teclado en uso puede leer texto sin estar en la lista, y puede desactivar el eco de teclado de SandFly para lo que escribe.

Para desarrolladores, consulta [](#api-speech).

### Comandos y controles de lectura de voz {#speech-commands}

El grupo de comandos **Voz** tiene, entre otros: **Pausar o reanudar la voz**, **Activar o desactivar la voz**, **Aumentar la velocidad de habla**, **Disminuir la velocidad de habla**, **Aumentar el tono de voz**, **Disminuir el tono de voz**, **Cambiar el idioma de voz**, **Cambiar de idioma automáticamente**, **Identificar idiomas por las palabras**, **Activar o desactivar el diccionario de voz**, **Voz en el auricular**, **Elegir perfil de voz**, **Siguiente perfil de voz**, **Perfil de voz anterior**, **Usar efectos de voz**, **Autosilenciado de fondo**, **Vibración**, **Aumentar el volumen de voz**, **Disminuir el volumen de voz**, **Restablecer la velocidad de habla y el tono de voz**, **Activar o desactivar las respuestas de sonido (íconos sonoros)** y **Abrir la configuración de texto a voz**.

El grupo **Lectura** tiene **Repetir la última frase leída**, **Repetir la última frase leída más lento**, **Deletrear la última frase leída** e **Historial de voz**.

Los controles de lectura de voz son **Velocidad de habla**, **Aumento de velocidad de habla**, **Idioma de voz**, **Motor de voz**, **Perfil de voz**, **Efectos de voz** y las bandas del ecualizador. Solo **Velocidad de habla** está en los controles de lectura de forma predeterminada. Los controles de lectura **Canal de audio de SandFly** y **Dispositivo de salida de audio** se describen en [](#sound-reading-controls). El grupo **Voz** de **Controles de lectura** también tiene **Leer signos de puntuación y símbolos**, **Emojis** y **Leer el formato del texto** (consulta [](#verbosity-text)), **Traducción automática** (consulta [](#translation)) y **Leer solo el enfoque que mueve el usuario** (consulta [](#verbosity-own-speech)).

Para asignar comandos a gestos y combinaciones de teclas, y para agregar controles de lectura, consulta [](#commands).
