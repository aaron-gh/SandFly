## Notificaciones {#notifications}

SandFly lee las notificaciones nuevas a medida que llegan, y puede leer las notificaciones del panel cuando lo pides o a una hora establecida. **Notificaciones**, en la configuración de SandFly, establece qué notificaciones lee SandFly, qué dice, con qué voz y cuándo. También activa la lista de notificaciones de SandFly, que puede reemplazar al panel de notificaciones.

Las llamadas entrantes se leen sin importar la configuración de notificaciones. **Verbosidad** > **Anunciar quién llama** establece si se dice quién llama una vez, de dos a cinco veces, de forma repetida mientras suena la llamada, o no se dice. Consulta [](#verbosity-announcements).

### Acceso a las notificaciones {#notifications-access}

Algunas funciones necesitan que SandFly tenga acceso a las notificaciones, que se otorga en la configuración de Android:

- Leer las notificaciones que Android no anuncia a los lectores de pantalla. Consulta [](#notifications-not-announced).
- Leer completas las notificaciones privadas mientras el teléfono está bloqueado.
- **Leer las notificaciones permitidas por No interrumpir**. Sin acceso a las notificaciones, SandFly no lee ninguna notificación mientras No interrumpir está activado con esta opción.
- Detener una notificación cuando se descarta o se quita.
- Los resúmenes de las notificaciones del panel.
- La lista de notificaciones de SandFly.
- Finalizar la llamada en curso de una app, como WhatsApp, con **Finalizar llamada** o **Acción secundaria**. Consulta [](#commands-calls).
- Repetir quién llama en la llamada de una app con **Verbosidad** > **Anunciar quién llama**, y decir quién llama en una llamada telefónica mientras el teléfono está bloqueado, cuando la app de teléfono oculta a quien llama a los lectores de pantalla. Consulta [](#verbosity-announcements).
- **Leer las notificaciones de la pantalla de bloqueo al encender la pantalla**. Consulta [](#notifications-summary).
- **Número de notificaciones**, que se dice al encender la pantalla. Consulta [](#verbosity-screen-on-off).
- **Retroceder** y **Avanzar** en la mayoría de las apps. Sin acceso a las notificaciones, estos comandos envían la tecla multimedia de retroceder o avanzar, que pocas apps aceptan.

Para otorgar el acceso a las notificaciones, selecciona **Activar el acceso a las notificaciones** en la pantalla **Cuándo leer**, **Dejar de leer** o **Resumen y hora**, y activa SandFly en la lista. El elemento aparece solo mientras SandFly no tiene acceso a las notificaciones. SandFly se conecta a las notificaciones solo mientras está activado.

### Activar o desactivar la lectura de notificaciones {#notifications-speech-on-off}

**Notificaciones** > **Leer notificaciones** activa o desactiva la lectura de las notificaciones nuevas. Está activada de forma predeterminada. Las llamadas entrantes se leen aunque esté desactivada, según lo que establezca **Verbosidad** > **Anunciar quién llama**.

También puedes activar o desactivar la lectura de notificaciones con:

- El mosaico de Configuración rápida **Lectura de notificaciones**.
- El comando **Activar o desactivar la lectura de notificaciones**, que puedes asignar a un gesto o a una combinación de teclas. SandFly dice "Lectura de notificaciones activada" o "Lectura de notificaciones desactivada".
- Una app de automatización. Consulta [](#notifications-automation).

### Comandos para las notificaciones {#notifications-commands}

La categoría **Notificaciones** de **Comandos** tiene:

- **Leer notificaciones**: lee las notificaciones del panel, según lo que establezca **Resumen y hora**. Consulta [](#notifications-summary).
- **Leer la última notificación nuevamente**: vuelve a decir la última notificación que leyó SandFly. SandFly dice "No se leyó ninguna notificación" cuando no hay ninguna.
- **Detener la lectura de la notificación**: detiene la notificación que se está leyendo y las que esperan para leerse.
- **Activar o desactivar la lectura de notificaciones**
- **Anuncios de la hora activados o desactivados**: establece **Anunciar la hora cada** en **Desactivado**, o lo devuelve al intervalo que tenía antes, o a 1 hora si no había ninguno. SandFly dice "Anuncios de la hora activados" o "Anuncios de la hora desactivados".

Puedes asignar estos comandos a gestos, combinaciones de teclas y otras entradas. Consulta [](#commands).

Un gesto, una combinación de teclas o una tecla que uses mientras se lee una notificación la detiene, y SandFly dice lo que hace el gesto o la tecla.

### Cambiar lo que se dice {#notifications-reading}

**Notificaciones** > **Lectura de notificaciones** establece qué dice SandFly para una notificación y cómo. En **Contenido de la lectura**:

- **Formato de voz**: el texto que dice SandFly para cada notificación, formado por marcadores: `{app}`, `{title}`, `{text}`, `{content}` (el texto completo), `{bigtext}`, `{subtext}`, `{ticker}`, `{category}` y `{time}`. El valor predeterminado es `{category}, {title}, {text}`.
- **Lectura de notificaciones privadas**: lo que dice SandFly en lugar del contenido de una notificación privada, con los marcadores `{app}`, `{category}` y `{time}`. El valor predeterminado es `{app}`.

En **Texto**:

- **Omitir emojis**: no se leen los emojis de las notificaciones. Está desactivada de forma predeterminada.
- **Leer mayúsculas como palabras**: las palabras en mayúsculas se leen como palabras. Algunos motores de voz las deletrean letra por letra. Está desactivada de forma predeterminada.
- **Leer números largos dígito a dígito**: los números como códigos y números de teléfono se leen de a un dígito. Está desactivada de forma predeterminada. **Los números largos tienen al menos** establece cuántos dígitos debe tener un número para leerse de esta forma, de 3 a 10; el valor predeterminado es 5.
- **Vínculos**: **Leer el enlace completo**, el valor predeterminado, **Leer solo el sitio**, **Leer el texto de abajo** u **Omitir**. **Texto dicho en lugar de un enlace** es el texto para **Leer el texto de abajo**.
- **Saltar notificaciones sin texto**: no se leen las notificaciones sin texto. Está desactivada de forma predeterminada.

En **Longitud**, todas están en **Desactivado** de forma predeterminada:

- **Número máximo de palabras**: lee hasta 5, 10, 15, 20, 30, 50 o 100 palabras.
- **Número máximo de frases**: lee hasta 1, 2, 3 o 5 frases.
- **Número máximo de caracteres**: lee hasta 50, 100, 200, 300, 500 o 1000 caracteres.
- **Detener la lectura después de**: detiene una notificación después de 5 a 60 segundos.

En **Tiempos**:

- **Esperar antes de leer**: espera hasta 10 segundos antes de leer una notificación. Está en **Desactivado** de forma predeterminada.
- **Cuando se lee otra notificación**: qué pasa cuando llega una notificación mientras se lee otra: **Leer después**, el valor predeterminado, **Interrumpir la notificación actual** o **No leer la nueva notificación**.
- **Leer de nuevo hasta que se encienda la pantalla**: vuelve a decir, cada 1 a 30 minutos, las notificaciones que llegaron mientras la pantalla estaba apagada, hasta que se enciende la pantalla. Está en **Desactivado** de forma predeterminada.

Para las opciones de voz de esta pantalla, consulta [](#notifications-voice).

### Voz de las notificaciones {#notifications-voice}

En **Notificaciones** > **Lectura de notificaciones** > **Voz**:

- **Voz**: lee las notificaciones con uno de tus perfiles de voz, con toda su configuración, como otro motor de voz, otra velocidad y otro tono. El valor predeterminado es **La voz de SandFly**.
- **Perfiles de voz**: abre los perfiles de voz, donde los creas y los cambias. Consulta [](#speech-voice-profiles).
- **Leer sobre la voz de SandFly con otra voz**: consulta más abajo. Está desactivada de forma predeterminada.
- **Canal de audio de las notificaciones**: el volumen al que se leen las notificaciones: **Igual que el canal de audio de SandFly**, el valor predeterminado, **Volumen de accesibilidad**, **Volumen multimedia**, **Volumen de notificaciones**, **Volumen del timbre**, **Volumen de alarma** o **Volumen de llamada, auricular**. **Igual que el canal de audio de SandFly** sigue a **Salida de audio** > **Canal de audio de SandFly**. Consulta [](#sound-speech-volume). Con otro volumen, una notificación con la voz de SandFly se lee en una conexión propia con el motor de voz, después de la voz actual, también con **Leer sobre la voz de SandFly con otra voz** activada. Los resúmenes, la hora y el nivel de batería con la voz de las notificaciones se dicen en esa misma conexión, en una sola cola. La lectura de notificaciones no cuenta como audio de otra app: no detiene ni silencia la voz de SandFly, **Mientras se reproduce contenido multimedia** no se le aplica, y al volumen de llamada las teclas de volumen no funcionan como en una llamada. Se reproduce en el dispositivo que usa Android para ese volumen, no en el elegido en **Salida de audio**, y el resto del audio no baja mientras se reproduce. Los volúmenes de notificaciones, del timbre y de alarma siguen el modo silencioso y No interrumpir tal como Android los aplica a ese volumen. El sonido antes de las notificaciones se reproduce al volumen de los sonidos de SandFly.
- **Detectar idioma**: dice cada notificación en el idioma en que está escrita. Necesita **Voz** > **Cambiar de idioma automáticamente**. Consulta [](#speech-languages). Está desactivada de forma predeterminada.
- **Sonido antes de las notificaciones**: reproduce un sonido antes de cada notificación. Está desactivada de forma predeterminada.

Las apps y las reglas pueden tener su propia voz. Consulta [](#notifications-apps) y [](#notifications-rules).

Cómo se leen las notificaciones con voces distintas:

- Una notificación con el perfil de voz con el que habla SandFly se lee después de la voz actual, en la misma cola de voz.
- Una notificación con otra voz también se lee después de la voz actual, para que no hablen dos voces a la vez. Espera hasta 45 segundos. Con **Leer sobre la voz de SandFly con otra voz** activada, se lee de inmediato, por encima de la voz actual.
- **Leer sobre la voz de SandFly con otra voz** no se aplica mientras **Leer solo el enfoque que mueve el usuario** se aplica a la app en primer plano, ni mientras un asistente o una llamada reproducen audio. Consulta [](#verbosity-own-speech).
- Mientras se aplica **Silenciar durante la grabación**, de **Voz**, no se lee ninguna notificación. Consulta [](#speech).
- Cuando llegan juntas notificaciones para voces distintas, cada una espera a la anterior.

Si falla el motor de un perfil de voz, SandFly lee la notificación con su propia voz.

### Apps {#notifications-apps}

**Notificaciones** > **Apps** establece cómo se leen las notificaciones de cada app.

- **Otras apps**: cómo lee SandFly las notificaciones de las apps que no tienen configuración propia: **Leer**, el valor predeterminado, **Solo nombre de la aplicación** o **No leer**.
- **Apps**: las apps del selector de apps, las apps con configuración y las apps del historial, por nombre. Cada una muestra su configuración.

Para una app:

- **Notificaciones**: **Como otras aplicaciones**, el valor predeterminado, **Leer**, **Solo nombre de la aplicación**, **Leer primero** o **No leer**. **Solo nombre de la aplicación** nunca dice lo que dice la notificación. Las notificaciones con **Leer primero** interrumpen la notificación que se está leyendo.
- **Nombre pronunciado**: el nombre que dice SandFly para la app.
- **Tiempo entre las notificaciones de una aplicación**: el tiempo mínimo entre dos notificaciones de la app que se leen. **Como otras aplicaciones** usa la opción de **Repeticiones**.
- **Formato de voz**: un formato de voz para la app. Consulta [](#notifications-reading).
- **Voz**: **Como otras aplicaciones**, **La voz de SandFly** o un perfil de voz, como uno con otro motor de voz.
- **Restablecer**: quita la configuración de la app. Aparece solo en una app con configuración.

### Palabras y reemplazos {#notifications-words}

**Notificaciones** > **Palabras y reemplazos** tiene cuatro listas. Cada elemento puede ser una expresión regular.

- **Leer solo notificaciones que contengan**: cuando la lista tiene palabras, solo se leen las notificaciones que contienen alguna de ellas.
- **No leer notificaciones que contengan**: no se leen las notificaciones que contienen alguna de estas palabras.
- **Leer solo el nombre de la aplicación en notificaciones que contengan**: en las notificaciones que contienen alguna de estas palabras, solo se dice el nombre de la app.
- **Pronunciar de otra forma**: texto que SandFly dice de otra forma, como "jaja" como "riendo". Cada reemplazo tiene **Texto**, **Pronunciar como**, **Solo palabras completas**, activada de forma predeterminada, y **Expresión regular**.

Para agregar una palabra, selecciona **Agregar una palabra** debajo de su lista, ingresa el texto y selecciona **Aceptar**. Para agregar un reemplazo, selecciona **Agregar un reemplazo**. Selecciona un elemento para **Editar** o **Quitar**.

### Tipos de notificaciones {#notifications-kinds}

**Notificaciones** > **Tipos de notificaciones** omite tipos de notificaciones:

- **Saltar reproductores multimedia**: activada de forma predeterminada.
- **Saltar notificaciones en curso**: como la navegación y los temporizadores.
- **Saltar notificaciones de aplicaciones en ejecución**: como una VPN o una grabadora.
- **Saltar notificaciones de progreso**
- **Saltar resúmenes de grupo**: como "3 mensajes nuevos".
- **Saltar notificaciones de baja prioridad**
- **Saltar notificaciones del sistema**

Todas, excepto **Saltar reproductores multimedia**, están desactivadas de forma predeterminada.

### Cuándo leer {#notifications-when}

**Notificaciones** > **Cuándo leer** establece en qué condiciones se leen las notificaciones:

- **Mientras la pantalla está encendida**: activada de forma predeterminada.
- **Mientras la pantalla está apagada**: desactivada de forma predeterminada.
- **Mientras el teléfono está bloqueado**: activada de forma predeterminada.
- **Auriculares**: **Leer con o sin auriculares**, el valor predeterminado, **Solo con auriculares** o **Solo sin auriculares**.
- **Mientras se reproduce contenido multimedia**: **Leer**, el valor predeterminado, **Pausar la reproducción multimedia durante la lectura** o **No leer**.
- **No interrumpir**: **No leer ninguna**, **Leer las notificaciones permitidas por No interrumpir**, el valor predeterminado, o **Leer todo**. **Leer las notificaciones permitidas por No interrumpir** necesita acceso a las notificaciones.
- **Mientras se toca la pantalla**: **Leer de inmediato**, **Leer cuando termine el toque**, el valor predeterminado, o **No leer**. Con **Leer cuando termine el toque**, las notificaciones que llegan mientras tocas la pantalla se leen medio segundo después de que termina el toque, y como máximo 10 segundos después de que llegó la primera.
- **Durante las llamadas**: lee las notificaciones durante las llamadas. Está desactivada de forma predeterminada.
- **No en modo silencioso**: desactivada de forma predeterminada.
- **No en modo vibración**: desactivada de forma predeterminada.
- **No en modo coche**: como con Android Auto, que lee las notificaciones por su cuenta. Está desactivada de forma predeterminada.
- **Horas tranquilas**: no se lee ninguna notificación entre **Inicio** y **Fin**. Está desactivada de forma predeterminada; las horas predeterminadas son 22:00 y 07:00.

### Reglas {#notifications-rules}

**Notificaciones** > **Reglas** cambia cómo se leen las notificaciones en algunas condiciones. Una regla tiene condiciones y acciones: cuando se cumplen sus condiciones, sus acciones se aplican a la notificación. Una regla sin condiciones se aplica a todas las notificaciones. La voz de una regla reemplaza la voz de la app.

Para agregar una regla:

1. Selecciona **Agregar una regla**, ingresa un nombre y selecciona **Aceptar**. O selecciona **Agregar una regla desde una plantilla** y elige una plantilla.
2. En **Cuando**, selecciona **Agregar una condición** y elige una condición.
3. En **Entonces**, selecciona **Agregar una acción** y elige una acción.

Una regla tiene:

- **Nombre**
- **Activada**
- **Condiciones**: **Deben cumplirse todas** o **Debe cumplirse al menos una**.
- **Cuando**: las condiciones. Selecciona una condición para **Editar**, para **Invertir**, es decir, que se cumpla cuando no se cumple, como "La pantalla está apagada" en lugar de "La pantalla está encendida", o para **Quitar**.
- **Entonces**: las acciones. Selecciona una acción para quitarla.
- **Eliminar la regla**

Las condiciones son **Dispositivo Bluetooth**, un dispositivo que eliges o **Cualquier dispositivo**, **Auriculares con cable**, **Red Wi-Fi**, por nombre, **Hora del día**, con **De**, **Hasta** y **Días**, **Pantalla encendida**, **Teléfono bloqueado**, **Notificación de una aplicación**, **Aplicación en primer plano**, **La notificación contiene**, un texto o una expresión regular, **Nivel de batería inferior a**, un porcentaje, **Cargando**, **Horizontal**, **Modo silencio o vibración** y **Reproducción multimedia**. **Dispositivo Bluetooth** necesita el permiso de dispositivos cercanos en Android 12 y versiones posteriores, y **Red Wi-Fi** necesita el permiso de ubicación; SandFly los solicita cuando agregas la condición.

Las acciones son: no leer, leer solo el nombre de la app, leer completa aunque sea privada, usar un formato de voz, leer hasta una cantidad de palabras, leer sin límites de longitud, conservar los emojis, mantener los números juntos, leer primero, leer incluso en horas tranquilas y en otros momentos en que no se leen las notificaciones, y leer con un perfil de voz.

Las plantillas son **Solo con auriculares**, **Silencio por la noche** (de 22:00 a 07:00), **Solo con la pantalla apagada**, **Solo el nombre de la aplicación cuando el teléfono esté bloqueado** y **Corto cuando no se carga** (hasta 15 palabras).

### Repeticiones {#notifications-repeats}

**Notificaciones** > **Repeticiones** se ocupa de las notificaciones que vuelven a llegar y de las apps que publican muchas:

- **Omitir la misma notificación durante**: no se lee una notificación con el mismo texto que otra leída dentro de este tiempo. Las opciones son **Desactivado**, el valor predeterminado, de 10 segundos a 1 hora, y **Hasta que SandFly se reinicie**.
- **Los números cuentan como iguales**: las notificaciones que solo difieren en números, como el porcentaje de una descarga, cuentan como iguales. Está desactivada de forma predeterminada.
- **Tiempo entre las notificaciones de una aplicación**: el tiempo mínimo entre dos notificaciones de una app que se leen, de 5 segundos a 15 minutos. Está en **Desactivado** de forma predeterminada. Cada app puede tener el suyo. Consulta [](#notifications-apps).
- **Omitir el inicio repetido**: omite un inicio que se repite en las notificaciones de una app, como el nombre de un grupo en un chat. Está desactivada de forma predeterminada. **Recordar el inicio durante** establece cuánto tiempo guarda SandFly el inicio: de 30 segundos a 15 minutos, 1 minuto de forma predeterminada.

SandFly también lee una sola vez una notificación cuando una app la vuelve a publicar con el mismo título y el mismo texto dentro de 5 segundos, o publica el mismo texto como resumen de grupo.

### Dejar de leer {#notifications-stop}

**Notificaciones** > **Dejar de leer** establece qué detiene la lectura de una notificación:

- **Agitar para parar**: agita el teléfono. **Intensidad de la sacudida**: **Suave**, **Media**, el valor predeterminado, o **Fuerte**.
- **Pasar la mano para detener**: pasa una mano sobre el sensor de proximidad. **Modo bolsillo**, activado de forma predeterminada, evita que un sensor que ya está cubierto al empezar la lectura, como en un bolsillo, la detenga.
- **Presionar ambas teclas de volumen**
- **Detener al descartar la notificación**: detiene la notificación cuando la descartas. **También al descartarla en un reloj**, activada de forma predeterminada, también la detiene cuando la descartas en un reloj conectado.
- **Detener cuando la aplicación retire la notificación**

Todas, excepto **Modo bolsillo** y **También al descartarla en un reloj**, están desactivadas de forma predeterminada. **Detener al descartar la notificación** y **Detener cuando la aplicación retire la notificación** necesitan acceso a las notificaciones. Estas opciones también se aplican mientras se lee un resumen.

### Resumen y hora {#notifications-summary}

**Notificaciones** > **Resumen y hora** lee las notificaciones del panel y dice la hora a intervalos. En **Resumen**:

- **Activar el acceso a las notificaciones**: los resúmenes lo necesitan. Aparece solo mientras SandFly no tiene acceso a las notificaciones.
- **Leer notificaciones ahora**: lee las notificaciones del panel. Necesita que SandFly esté activado.
- **Leer notificaciones todos los días**: las lee cada día a la **Hora** establecida, 08:00 de forma predeterminada.
- **Leer las notificaciones de la pantalla de bloqueo al encender la pantalla**: cuando la pantalla se enciende mientras el teléfono está bloqueado, lee una vez las notificaciones que muestra la pantalla de bloqueo, en el orden del panel de notificaciones, después del anuncio de pantalla encendida. Cada una se lee como app, título y texto. Se omiten las notificaciones en curso, y se aplican **Apps**, **Palabras y reemplazos**, **Tipos de notificaciones** y **Reglas**. Solo se lee lo que muestra la configuración de la pantalla de bloqueo de Android: nada cuando la pantalla de bloqueo no muestra notificaciones, ninguna notificación silenciosa cuando las oculta, y solo la app de una notificación cuyo contenido oculta, según lo que establezca **Lectura de notificaciones privadas**. No se lee nada cuando no hay notificaciones o cuando primero se desbloquea el teléfono. Un toque, un gesto, desbloquear el teléfono o que se apague la pantalla detienen la lectura. Está desactivada de forma predeterminada.
- **Más recientes primero**: lee primero la notificación más reciente. Está desactivada de forma predeterminada.
- **Tu nombre**: un nombre para el saludo del principio, como "Buenos días. Sam."
- **Pausa entre notificaciones**: de **Desactivado**, el valor predeterminado, a 5 segundos.

Un resumen empieza con un saludo y la cantidad de notificaciones, como "Tienes 5 notificaciones.", y lee cada notificación como app, título y texto. Se omiten los resúmenes de grupo y las notificaciones en curso. Se aplican **Apps**, **Palabras y reemplazos**, **Tipos de notificaciones** y **Reglas**, y las notificaciones que omiten no se cuentan.

En **Anuncios de la hora**:

- **Anunciar la hora cada**: **Desactivado**, el valor predeterminado, 15 minutos, 30 minutos, 1 hora o 3 horas.
- **Activar Alarmas y recordatorios**: abre la opción de Android que permite que SandFly diga la hora exactamente a tiempo. Sin ella, Android puede retrasar los anuncios. Aparece solo mientras **Anunciar la hora cada** no está en **Desactivado** y la opción está desactivada. SandFly también abre esta opción de Android cuando eliges un intervalo para **Anunciar la hora cada** o activas **Leer notificaciones todos los días**, salvo que ya esté activada.
- **Formato de hora**: lo que dice SandFly, con los marcadores `{time}`, `{date}` y `{battery}`, el porcentaje de batería. El valor predeterminado es "Son las {time}".
- **Voz**: **Voz de las notificaciones**, el valor predeterminado, **La voz de SandFly** o un perfil de voz.
- **Horas tranquilas**: la hora no se dice a intervalos desde **Inicio** hasta **Fin**, 22:00 y 07:00 de forma predeterminada. **Fin** puede ser más temprano que **Inicio**, para un período que pasa la medianoche. La hora se sigue diciendo en **Fin**. No afecta a los comandos que dicen la hora. Está desactivada de forma predeterminada.

Los resúmenes se leen con la voz de las notificaciones.

Para que se diga el nivel de batería a intervalos, consulta **Verbosidad** > **Nivel de batería** en [](#verbosity-announcements).

### Historial {#notifications-history}

**Notificaciones** > **Historial** muestra las últimas 100 notificaciones que llegaron desde que se inició SandFly, con la hora en que llegó cada una, si se leyó, por qué no, como "No leída: No interrumpir", y lo que dijo SandFly. El historial se guarda solo en la memoria.

- **Guardar un historial**: activada de forma predeterminada.
- **Borrar el historial**: elimina todas las notificaciones del historial, después de que confirmes cuando hay más de una.

Selecciona una notificación para ver estas acciones, que se muestran con el nombre de su app, como Chat:

- **No leer Chat**: establece la app en **No leer**.
- **Leer solo el nombre de Chat**: establece la app en **Solo nombre de la aplicación**.
- **Leer primero las notificaciones de Chat**: establece la app en **Leer primero**.
- **No leas notificaciones como esta**: agrega a **No leer notificaciones que contengan** una expresión regular que coincide con notificaciones como esa.
- **Copiar**: copia su título y su texto.

Para abrir el historial desde la Configuración rápida del sistema, agrega el mosaico **Historial de notificaciones**. Mientras el teléfono está bloqueado, el mosaico abre el historial después de que desbloqueas.

### Probar la configuración {#notifications-test}

**Notificaciones** > **Enviar una notificación de prueba** publica una notificación de prueba de SandFly después de 5 segundos, para que primero puedas apagar la pantalla o abrir otra app. SandFly la lee con tu configuración de notificaciones. SandFly necesita permiso para mostrar notificaciones.

### Automatización {#notifications-automation}

Las apps de automatización, como Tasker o MacroDroid, pueden controlar la lectura de notificaciones con transmisiones a SandFly. Primero activa **Notificaciones** > **Permitir aplicaciones de automatización**; está desactivada de forma predeterminada, porque cualquier app puede enviarlas. **Notificaciones** > **Automatización** muestra las acciones, cada una con su acción de transmisión: el nombre de paquete de SandFly seguido de una acción como `.action.READ_NOTIFICATIONS`. Selecciona una acción para copiar su acción de transmisión:

- **Activar la lectura de notificaciones**
- **Desactivar la lectura de notificaciones**
- **Activar o desactivar la lectura de notificaciones**
- **Detener la lectura de la notificación**
- **Leer notificaciones**

### Lista de notificaciones de SandFly {#notifications-list}

Con **Notificaciones** > **Usar la lista de notificaciones de SandFly** activada, el comando **Notificaciones** abre una lista de SandFly en lugar del panel de notificaciones del sistema. En algunos teléfonos, como los Samsung con muchas notificaciones, el panel del sistema se vuelve a dibujar tan seguido que moverse por él es lento. Está desactivada de forma predeterminada y necesita acceso a las notificaciones.

En la lista:

- Presiona dos veces una notificación para abrirla.
- Un grupo es un solo elemento. Presiónalo dos veces para mostrar sus notificaciones.
- Cada notificación tiene sus acciones y, cuando la app lo ofrece, un campo de respuesta con **Enviar**.
- Las notificaciones multimedia muestran **Reproduciendo** o **En pausa**, con **Anterior**, **Reproducir** o **Pausa**, y **Siguiente**.
- Una notificación sin texto, como una notificación del clima con un diseño propio, se lee con el texto de su diseño, o si no, con su subtexto, su texto de información o su texto de resumen.
- No aparecen las notificaciones sin título ni texto, que solo se leerían como el nombre de la app y la hora. Las notificaciones multimedia sí aparecen.
- No aparecen las notificaciones que oculta el panel del sistema: las de apps suspendidas, las que oculta No interrumpir y, en los teléfonos Xiaomi, las notificaciones de servicio en primer plano de las apps del sistema de Xiaomi, como Mi Connect.
- El texto de más de unos 160 caracteres se corta. La acción **Mostrar todo** lee el texto completo, y **Mostrar menos** lo vuelve a cortar.
- **Descartar** quita una notificación, y **Borrar todo** quita todas las que se pueden quitar.
- **Configuración rápida** abre la Configuración rápida.

Mientras el teléfono está bloqueado, el comando **Notificaciones** abre el panel del sistema, que oculta lo que elegiste ocultar en la pantalla de bloqueo. El comando **Panel de notificaciones del sistema** siempre abre el panel del sistema. La lista de SandFly se abre como una pantalla propia, así que la app en primer plano se pausa. Algunas apps terminan lo que están haciendo cuando se pausan: la vinculación por depuración inalámbrica en Configuración falla cuando el código de vinculación se ingresa desde la lista de SandFly. En esos casos, usa **Panel de notificaciones del sistema**.

Opciones de la lista:

- **Mostrar las notificaciones de la más reciente a la más antigua, sin grupos**: cada notificación es un elemento propio, de la más reciente a la más antigua, leído como app, hora, título y texto. Está desactivada de forma predeterminada.
- **Excluir los reproductores multimedia de la lista de notificaciones**: omite las notificaciones de reproductores multimedia. El número de notificaciones que se lee al encender la pantalla también las omite. Está desactivada de forma predeterminada.
- **Detalles de las notificaciones**: qué partes de una notificación lee la lista y en qué orden: **Título**, **Texto**, **Nombre de la app**, **Hora** y **Reproduciendo o en pausa**. Cada parte es una casilla de verificación, todas marcadas de forma predeterminada, y tiene las acciones **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final** y **Mover antes de…**.

#### Contenido sensible de las notificaciones {#notifications-sensitive}

A partir de Android 15, Android oculta a las apps con acceso a las notificaciones el texto de las notificaciones que considera sensibles, como las notificaciones con un código de inicio de sesión. Una notificación así tiene como título el nombre de la app y el texto "Se ocultó el contenido sensible de la notificación".

SandFly muestra el texto completo de estas notificaciones a partir de lo que Android les informa a los lectores de pantalla cuando llega una notificación. Eso no funciona con una notificación que llegó mientras el teléfono estaba bloqueado o mientras SandFly estaba desactivado.

**Notificaciones** > **Mostrar el contenido sensible de las notificaciones** permite que SandFly reciba el texto completo de todas las notificaciones. Al activarla, se otorga el permiso de operación de app a través de Shizuku; consulta [](#updates-shizuku). Sin Shizuku, ejecuta con adb el comando que muestra la opción y luego vuelve a abrir la configuración de **Notificaciones**; el menú de acciones de la opción tiene **Copiar comando**. La opción está activada mientras Android lo permita, y no se puede desactivar en SandFly. No aparece en versiones anteriores a Android 15.

### Notificaciones que Android no anuncia {#notifications-not-announced}

Android informa a los lectores de pantalla de una notificación nueva solo cuando la notificación alerta. No se anuncia una notificación que retiene No interrumpir, ni una actualización que una app publica sin volver a alertar, como una app de timbre que reemplaza su última alerta de movimiento. Cuando SandFly tiene acceso a las notificaciones, también recibe estas notificaciones y las lee según la configuración de notificaciones, así que **Cuándo leer** > **No interrumpir** también se les aplica. Se omiten las notificaciones de progreso y las notificaciones en curso.

Mientras el teléfono está bloqueado, Android les da a los lectores de pantalla solo la versión pública de una notificación privada, que muchas apps no tienen. Con acceso a las notificaciones, SandFly lee en cambio la notificación completa, según la configuración de notificaciones, como **Lectura de notificaciones privadas** y **Solo el nombre de la aplicación cuando el teléfono esté bloqueado**.

### Otros comportamientos de las notificaciones {#notifications-other}

- Los avisos breves, los mensajes cortos que muestran las apps en la parte inferior de la pantalla, se leen mientras No interrumpir está activado. La configuración de No interrumpir solo se aplica a las notificaciones.
- En la pantalla de bloqueo y en el panel de notificaciones, SandFly no dice "contraída" en cada notificación. Dice "expandida" cuando expandes una notificación.
- En los teléfonos que muestran el panel de notificaciones cuando llega una notificación emergente, como los teléfonos Vivo, SandFly no dice el nombre del panel durante los 3 segundos posteriores a la llegada de una notificación, salvo que después hayas tocado la pantalla, presionado una tecla, usado una pantalla braille o dado un comando por voz.
- Puedes descartar los avisos de SandFly, como los de una actualización o de gestos cambiados, también en la pantalla de bloqueo. Las notificaciones de SandFly en pausa y de la descarga de un modelo en el dispositivo se mantienen mientras esas acciones continúan.
- En los relojes Samsung, SandFly lee una tarjeta de notificación como app y título, luego el mensaje y luego la hora, también cuando la etiqueta de la tarjeta omite el mensaje. Consulta [](#devices).
- Para que se traduzcan las notificaciones, consulta [](#translation).
