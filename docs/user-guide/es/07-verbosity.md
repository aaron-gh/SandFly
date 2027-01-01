## Verbosidad {#verbosity}

La pantalla **Verbosidad** de la configuración de SandFly establece lo que SandFly dice sobre los elementos, el texto y los símbolos, las tablas y los cambios en la pantalla, y lo que omite en las apps que hablan por sí mismas. Tiene los grupos **Elementos**, **Texto y símbolos**, **Tablas**, **Anuncios** y **Apps con voz propia**.

La forma de pronunciar el texto, como las letras fonéticas y el diccionario de voz, está en la pantalla **Voz**. Consulta [](#speech). El eco de teclado está en la pantalla **Escritura**. Consulta [](#typing).

El comando **Verbosidad** abre esta pantalla. También puedes agregar un elemento **Verbosidad** al menú de SandFly. Consulta [](#commands).

### Elementos {#verbosity-items}

El grupo **Elementos** establece lo que SandFly dice sobre cada elemento:

- **Leer sugerencias de uso**: después de describir un elemento, dice cómo usarlo, como "Presiona dos veces para activar". Activada de forma predeterminada.
- **Enunciar el tipo de elemento**: dice el tipo de un elemento, como "Botón" o "Casilla de verificación". Activada de forma predeterminada.
- **Decir el tipo de elemento sin pausa**: une el nombre y el tipo de un elemento con un espacio en lugar de una pausa. Desactivada de forma predeterminada.
- **Tipos de elementos que se enuncian**: los tipos que dice **Enunciar el tipo de elemento**, como **Botón**, **Vínculo**, **Encabezado** y **Pestaña**. El tipo de un elemento cuyo tipo está desmarcado no se dice; su nombre, su estado y su sugerencia de uso sí. **Otros tipos** es para los tipos que las apps les dan a los elementos y que no están en la lista. Todos los tipos están marcados de forma predeterminada. Disponible mientras **Enunciar el tipo de elemento** está activada.
- **Acciones disponibles**: para un elemento con acciones de su app, como Responder en un mensaje de chat: **Reproducir sonido al enfocar**, el valor predeterminado, **Reproducir sonido después de la voz**, **Voz** o **Desactivado**. **Voz** dice "Acciones disponibles" después del elemento, sin el sonido. Con **Reproducir sonido al enfocar** o **Reproducir sonido después de la voz**, "Acciones disponibles" también se dice cuando el sonido no se reproduce: con **Respuesta de sonido** desactivada, con el sonido desactivado en **Sonidos y vibraciones individuales** o cuando el tema de sonido no tiene un archivo para él. Funciona con **Leer sugerencias de uso** activada o desactivada; con las sugerencias de uso activadas, la sugerencia solo indica entonces el gesto que muestra las acciones, como "Usa Presionar con 2 dedos para ver las acciones". Consulta [](#sound-actions-available).
- **Decir el punto de inserción**: dice dónde está el cursor cuando un campo de texto recibe el foco de entrada o se activa: "Punto de inserción al principio", "Punto de inserción al final" o "Punto de inserción antes de" la palabra o el carácter siguiente. En un campo de contraseña, en su lugar se dice el número de carácter, como "Punto de inserción en el carácter 3 de 8". Desactivada de forma predeterminada.
- **Decir información de listas**: dice las posiciones y los detalles de las listas. Activada de forma predeterminada.
- **Decir información de cuadrículas y tablas**: dice las filas y las columnas de las cuadrículas, las tablas y los paginadores organizados en filas y columnas, como una carpeta en una pantalla principal. Activada de forma predeterminada. Las opciones de **Tablas** solo se aplican mientras está activada. Consulta [](#verbosity-tables).
- **Orden de los detalles de los elementos**: el orden del nombre, la descripción, el tipo y el estado de un elemento. Consulta [](#verbosity-item-order).
- **Leer los IDs de elementos**: dice el ID de los botones que no tienen etiqueta. Desactivada de forma predeterminada.
- **Decir solo el dígito en las teclas del teclado de marcado**: lee las teclas del teclado de marcación de las apps Teléfono de Samsung y de Google, también durante las llamadas, solo como el dígito, como "2" para una tecla con la etiqueta "2 ABC". Desactivada de forma predeterminada.

#### Cambiar el orden de los detalles de los elementos {#verbosity-item-order}

**Verbosidad** > **Orden de los detalles de los elementos** enumera **Estado**, **Nombre**, **Descripción** y **Tipo** en el orden en que SandFly los dice. El orden predeterminado es **Estado, nombre, descripción, tipo**.

Para mover un detalle, haz una de estas acciones:

- Mantén presionado el detalle y luego arrástralo hacia arriba o hacia abajo. Con SandFly activado, presiona dos veces y mantén presionado el detalle, y luego arrástralo.
- Usa las acciones **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final** y **Mover antes de…** del detalle. **Mover antes de…** enumera los demás detalles y mueve el detalle justo antes del que elijas.

SandFly anuncia la posición del detalle cuando lo tomas, lo mueves y lo sueltas.

El orden también se aplica a las filas cuya casilla de verificación o interruptor no tiene texto propio, que SandFly lee como un solo control con el texto de la fila como nombre, y a los botones y las pestañas cuya etiqueta es un elemento aparte dentro de ellos.

**Descripción** es el texto de esa fila, ese botón o esa pestaña que viene después del primer texto, como el resumen debajo del título de una fila de configuración; el primer texto es el nombre. Por ejemplo, con **Nombre, estado, descripción, tipo**, un interruptor de la configuración se lee con su título, su estado, su resumen y luego "interruptor". Los demás elementos, y los elementos de las páginas web, se leen con la descripción como parte del nombre.

### Texto y símbolos {#verbosity-text}

El grupo **Texto y símbolos** establece cómo se leen el texto, la puntuación, las mayúsculas y los emojis:

- **Leer signos de puntuación y símbolos**: **Todos** dice cada signo de puntuación y cada símbolo. **La mayoría** dice la mayoría de los símbolos, como & y @, pero deja la puntuación común, como las comas y los apóstrofos, al motor de voz. **Algunos**, el valor predeterminado, deja la puntuación y los símbolos al motor de voz. **Ninguno** omite la puntuación y los símbolos en la voz, salvo un carácter que se lee solo, como al moverte por carácter. Los apóstrofos y los guiones dentro de las palabras, los separadores dentro de los números y la puntuación que termina una palabra se dejan al motor de voz. **Más información**, en la lista, abre una página web sobre los niveles de puntuación.
- **Leer símbolos que cambian el significado**, que se muestra mientras **Leer signos de puntuación y símbolos** está en **Ninguno**: deja estos al motor de voz: un signo más o menos justo antes de un número, los signos de grado, porcentaje, por mil y moneda, y + − × ÷ = < > entre números. Desactivada de forma predeterminada.
- **Leer LaTeX como matemáticas**: lee como matemáticas el LaTeX que hay en el texto, como `$x^2$` como "x al cuadrado". Activada de forma predeterminada. Consulta [](#reading-math).
- **Letras mayúsculas**: lo que hace SandFly con una letra mayúscula: **No hacer nada**, **Di "mayúscula"**, el valor predeterminado, **Cambiar el tono** o **Reproducir sonido**. Con cualquier opción que no sea **Di "mayúscula"**, SandFly envía al motor de voz en minúscula una letra mayúscula que se lee sola. **Deletrear la última frase leída** le da el tono o el sonido a cada letra mayúscula que deletrea, y no a las demás letras.
- **Emojis**, **Contar emojis repetidos** y **Después de los nombres de emojis**: consulta [](#verbosity-emoji).
- **Contar símbolos repetidos**: cuántas veces se tiene que repetir un símbolo para que SandFly diga la cantidad en lugar de cada símbolo: **Desactivado**, **2 o más**, **3 o más**, **4 o más**, el valor predeterminado, o **5 o más**.
- **Leer el formato del texto** y **Opciones de formato de texto**: consulta [](#verbosity-text-formatting).

El control de lectura **Leer signos de puntuación y símbolos** y la combinación de teclas **Nivel de puntuación del ciclo** cambian el nivel de puntuación. Para reemplazar símbolos por tus propias palabras, usa **Voz** > **Diccionario de símbolos**. Consulta [](#speech-symbol-dictionary).

#### Emojis {#verbosity-emoji}

Algunos motores de voz leen mal los emojis, usan nombres propios o no los leen. **Verbosidad** > **Emojis** elige cómo los lee SandFly:

- **Los lee el motor de voz**: el valor predeterminado. El motor de voz recibe los emojis tal como son.
- **Los lee SandFly**: reemplaza cada emoji por su nombre de Unicode CLDR, en el idioma en que se lee el texto: el idioma que marca la app, que detecta SandFly o que eliges en SandFly, si el motor de voz tiene una voz para ese idioma; si no, el idioma del motor de voz. Un tono de piel, una familia, una bandera o una tecla es un solo emoji con un solo nombre. Los emojis para los que SandFly no tiene nombre se dejan al motor de voz, y los emojis sin nombre en el idioma se leen en inglés.
- **Ninguno**: omite los emojis, salvo en un texto que solo tiene emojis, como un botón de reacción, que sí se nombra.

Hay dos opciones más que dependen de **Emojis**:

- **Contar emojis repetidos**: con **Los lee SandFly**, dice una sola vez, con la cantidad, un emoji repetido seguido, como "3 cara sonriente". Elige **Desactivado**, el valor predeterminado, o de **2 o más** a **6 o más**.
- **Después de los nombres de emojis**: lo que sigue a cada emoji. No está disponible con **Ninguno**.
  - **Nada**: el valor predeterminado.
  - **Decir «emoji»**: dice "emoji" antes de cada emoji, como "emoji cara sonriente".
  - **Reproducir un sonido**: reproduce el sonido **Emoji** después de cada emoji, o una sola vez después de varios emojis seguidos. Los emojis se leen entonces como frases separadas del texto que los rodea. Un tema de sonido puede reemplazar el sonido, y **Sonidos y vibraciones individuales** puede desactivarlo. Consulta [](#sound-events).

Con **Los lee SandFly**, al moverte por carácter, un emoji completo se nombra una sola vez, y al moverte por palabra, te detienes en los emojis. Con **Ninguno**, al moverte por palabra se omiten los emojis. Copiar o deletrear la última frase leída da los emojis, no sus nombres.

El control de lectura **Emojis** y el comando **Emojis** cambian esta opción. La voz y la velocidad de los emojis se establecen en **Voz**. Consulta [](#speech-emoji).

#### Formato del texto {#verbosity-text-formatting}

**Verbosidad** > **Leer el formato del texto** anuncia los cambios de formato del texto, como la negrita y la cursiva, mientras SandFly lee texto. Está desactivada de forma predeterminada.

**Verbosidad** > **Opciones de formato de texto** está disponible mientras **Leer el formato del texto** está activada. Tiene:

- **Estilo del anuncio**: **Voz y sonido**, el valor predeterminado, **Solo voz** o **Solo sonido**. Con voz, SandFly dice anuncios como "inicio de negrita, título, fin de negrita".
- **Anuncios de formato de texto**: el formato que se anuncia. **Negrita**, **Cursiva**, **Subrayado**, **Tachado**, **Nombre del color del texto**, **Tamaño del texto** y **Familia de fuentes** están activados de forma predeterminada. **Valor hexadecimal del color del texto** está desactivado de forma predeterminada.

El control de lectura y el comando **Leer el formato del texto** activan o desactivan la opción. El comando **Describir el formato del texto**, del grupo **Lectura** de los comandos, describe el formato del texto enfocado.

### Tablas {#verbosity-tables}

El grupo **Tablas** solo se aplica mientras **Decir información de cuadrículas y tablas** está activada:

- **Leer números de fila y columna**: dice los números de fila y columna de las celdas de las tablas. Activada de forma predeterminada. Desactívala para escuchar solo los encabezados con nombre.
- **Leer encabezados de columna**: **Después de los datos de la celda**, el valor predeterminado, dice el contenido de una celda y luego sus encabezados o números de fila y columna. **Antes de los datos de la celda** dice primero los encabezados o los números, con "Encabezado de la columna" o "Encabezado de la fila" en una celda de encabezado. Se aplica tanto a las cuadrículas como a las tablas, así que un elemento de una cuadrícula de fotos dice primero su fila y su columna. **No leer** omite los encabezados de columna y dice los números de columna solo mientras **Leer números de fila y columna** está activada.

### Anuncios {#verbosity-announcements}

El grupo **Anuncios** establece lo que SandFly dice cuando algo cambia:

- **Nombres de ventanas**: cuándo SandFly dice el nombre de una ventana. **Siempre** lo dice cuando se abre una ventana y cuando el foco pasa a ella desde otra ventana, antes del primer elemento. **Siempre, interrumpido por el primer elemento**, el valor predeterminado, hace lo mismo, pero el primer elemento enfocado en una ventana nueva interrumpe el nombre. **Solo cuando se abre una ventana** no lo dice cuando el foco pasa a una ventana. **Nunca** no dice ningún nombre de ventana.
- **Nombres de ventanas solo al cambiar de aplicación**: el nombre de una ventana no se dice cuando la ventana es de la misma app que el último nombre de ventana, como al moverte entre las pantallas de una misma app.
- **Leer siempre la cantidad de elementos de la lista**: dice qué elementos se muestran después de cada desplazamiento. Desactivada de forma predeterminada. Con la opción desactivada, SandFly no dice ninguna posición de la lista cuando una lista se desplaza.
- **Leer los elementos nuevos de las listas**: las listas cuyos elementos nuevos lee SandFly a medida que se agregan. Consulta [](#reading-new-list-items).
- **Anunciar la carga completa**: una vez, cuando la batería está llena mientras el cargador está conectado, **Reproducir sonido** reproduce el sonido **Carga completa** y **Voz** dice "Batería cargada por completo". **Desactivado** de forma predeterminada.
- **Anunciar el inicio o el fin de la carga**: cuando se conecta o se desconecta un cargador, **Reproducir sonido** reproduce el sonido **Carga iniciada** o **Carga detenida**, y **Voz**, el valor predeterminado, dice "Carga iniciada" o "Carga detenida" y el nivel de batería. Durante una llamada no se reproduce ni se dice nada.
- **Nivel de batería**: dice el nivel de batería, se esté cargando o no, cada vez que llega a un múltiplo de 5% o de 10%, cada 15 minutos, 30 minutos o una hora, o, con **En los niveles elegidos**, cada vez que llega a uno de los niveles elegidos en **Niveles de batería que se anuncian**. No se dice nada mientras la pantalla está apagada: un nivel alcanzado o un intervalo terminado mientras estaba apagada se dice cuando se enciende la pantalla. Desactivada de forma predeterminada.
- **Niveles de batería que se anuncian**: se muestra mientras **Nivel de batería** está en **En los niveles elegidos**. Los niveles, de 5% a 95% en pasos de 5%, en los que se dice el nivel de batería, tanto al bajar como al cargar. No hay ninguno elegido de forma predeterminada.
- **Voz del nivel de batería**: la voz de **Nivel de batería**: **Voz de las notificaciones**, **La voz de SandFly**, el valor predeterminado, o un perfil de voz. Consulta [](#notifications-voice).
- **Anunciar quién llama**: cuántas veces dice SandFly quién llama cuando empieza a sonar una llamada telefónica o la llamada de una app, como una llamada de WhatsApp. **Una vez**, el valor predeterminado, lo dice cuando llega la notificación de la llamada. **Dos veces**, **Tres veces**, **Cuatro veces** y **Cinco veces** lo dicen esa cantidad de veces en total, incluida la notificación de la llamada. **Repetir mientras suena** lo vuelve a decir mientras suena la llamada. Las repeticiones son cada 5 segundos, después de la voz que se esté leyendo, y se detienen cuando la llamada se contesta, se rechaza o termina. En las llamadas de apps, las repeticiones requieren que SandFly tenga acceso a las notificaciones. Consulta [](#notifications-access). **Desactivado** no lee la notificación de la llamada, y el comando **Decir quién llama** dice quién llama cuando lo pides. Consulta [](#commands-calls).
- **Voz de quién llama**: la voz que dice quién llama: **La voz de SandFly**, el valor predeterminado, o un perfil de voz. Se aplica al anuncio cuando llega la notificación de la llamada, a las repeticiones mientras suena la llamada y al comando **Decir quién llama**. Se aplican la voz desactivada o silenciada, el filtro de voz, el diccionario y el historial de voz. Con **La voz de SandFly**, mientras el perfil está leyendo una notificación y cuando es el perfil con el que habla SandFly, **Decir quién llama** se dice con la voz configurada en **Voz** > **Voz para los comentarios de comandos y la edición de texto**, y el anuncio y las repeticiones, con la voz de SandFly. **Canal de audio de quién llama** se aplica con todas las voces. Consulta [](#speech-voice-profiles) y [](#speech-command-feedback).
- **Canal de audio de quién llama**: el volumen con el que se dice quién llama, con la voz de SandFly y con un perfil de voz: **Igual que el canal de audio de SandFly**, el valor predeterminado, o el volumen de accesibilidad, multimedia o del tono. Con el volumen del tono, escuchas quién llama tan fuerte como el tono de llamada, aunque la voz esté baja; Android puede silenciarlo mientras el teléfono está en silencio o en vibración. También se aplica cuando la voz de SandFly dice quién llama en lugar del perfil, como cuando el perfil está leyendo una notificación o no se inicia a tiempo. Durante una llamada, incluidos **Decir quién llama** y una notificación de llamada que llega durante una llamada, quién llama se dice en **Canal de audio de SandFly**.
- **Anunciar la duración de la llamada**: cuando termina una llamada telefónica, dice cuánto duró, desde que se contestó o se marcó. Las llamadas que no se contestaron no se anuncian. Desactivada de forma predeterminada.
- **Anunciar que el teclado se muestra o se oculta**: **Reproducir sonido** reproduce los sonidos **Teclado abierto** y **Teclado cerrado**; **Voz**, el valor predeterminado, dice "Mostrando" y el nombre del teclado, o "Teclado oculto".
- **Mostrar el teclado interrumpe la voz**: "Mostrando" y el nombre del teclado interrumpen la voz que se esté leyendo, como la descripción del campo de texto que acabas de presionar dos veces, en lugar de decirse después. "Teclado oculto" no cambia. Disponible con **Anunciar que el teclado se muestra o se oculta** en **Voz** o en **Reproducir sonido y voz**. Desactivada de forma predeterminada.
- **Anunciar arrastrar y soltar**: cuando una app inicia, suelta o cancela un arrastre, **Reproducir sonido** reproduce el sonido **Arrastre iniciado**, **Elemento arrastrado soltado** o **Arrastre cancelado**, y **Voz**, el valor predeterminado, dice "Se inició el arrastre", "Se dejó el elemento arrastrado" o "Se canceló el arrastre". Solo lo informan las apps que usan la función de arrastrar y soltar de Android, en Android 12L y versiones posteriores.
- **Anunciar si el modo de navegación se activa o desactiva**: cuando el modo de navegación se activa o se desactiva, por **Modo de navegación inteligente**, por **Activar o desactivar modo de navegación** y cuando Esc deja de editar un campo de texto o de usar un control en contenido web. **Reproducir sonido** reproduce los sonidos **Modo de navegación activado** y **Modo de navegación desactivado**; **Voz**, el valor predeterminado, dice "Modo de navegación activado" y "Modo de navegación desactivado". Consulta [](#keyboards-browse-mode).
- **Encendido y apagado de pantalla**: lo que dice SandFly cuando la pantalla se apaga o se enciende y cuando se desbloquea el teléfono. Consulta [](#verbosity-screen-on-off).
- **Formato de hora**: **Usa el formato de hora del dispositivo**, el valor predeterminado, **12 horas** o **24 horas**, para la hora que dice SandFly.
- **Incluir los segundos en la hora**: desactivada de forma predeterminada.
- **Incluir los segundos al encenderse la pantalla**: con **Incluir los segundos en la hora** activada, incluye los segundos en la hora que se dice cuando se enciende la pantalla. Activada de forma predeterminada.
- **Lectura del estado**: los elementos del comando **Leer estado**. Consulta [](#verbosity-status-readout).

**Anunciar la carga completa**, **Anunciar el inicio o el fin de la carga**, **Anunciar que el teclado se muestra o se oculta**, **Anunciar arrastrar y soltar** y **Anunciar si el modo de navegación se activa o desactiva** también tienen **Reproducir sonido y voz**, que reproduce el sonido y dice el anuncio. Con **Reproducir sonido**, el anuncio también se dice cuando su sonido no se reproduce: con **Respuesta de sonido** desactivada, con el sonido desactivado en **Sonidos y vibraciones individuales** o cuando el tema de sonido no tiene un archivo para él.

En **Pronunciar la fecha y la hora actuales**, las opciones del comando con ese nombre:

- **Texto antes de la hora** y **Texto después de la hora**: texto que SandFly dice antes y después de la hora y la fecha, como "Son las". Vacías de forma predeterminada.
- **Sonido**: el sonido que se reproduce con la hora y la fecha: **Ninguno**, el valor predeterminado, o uno de los sonidos de **Sonido y vibración** > **Sonidos y vibraciones individuales**. Al elegir un sonido, se reproduce. Se aplican el tema de sonido y el interruptor del sonido en esa pantalla.

#### Encendido y apagado de pantalla {#verbosity-screen-on-off}

**Verbosidad** > **Encendido y apagado de pantalla** tiene tres grupos: **Cuando se apaga la pantalla**, **Cuando se enciende la pantalla** y **Cuando se desbloquea el teléfono**. En un teléfono plegable con tapa, activar la pantalla exterior cuenta como encender la pantalla, y abrir el teléfono justo después no lo vuelve a decir. Cada grupo tiene los mismos elementos, salvo los primeros y **Widgets de apps**:

- **Pantalla apagada**: solo en **Cuando se apaga la pantalla**. **Reproducir sonido** reproduce el sonido **Pantalla apagada**; **Voz**, el valor predeterminado, dice "Pantalla apagada".
- **Modo de timbre**: solo en **Cuando se apaga la pantalla**. Dice cuando el timbre está en vibración o en silencio. Activada de forma predeterminada.
- **Dispositivo desbloqueado**: solo en **Cuando se desbloquea el teléfono**. **Reproducir sonido** reproduce el sonido **Desbloqueo**, que solo proporciona un tema de sonido; **Voz**, el valor predeterminado, dice "Se desbloqueó el dispositivo".
- **Hora**: activada de forma predeterminada cuando se enciende la pantalla y desactivada en los otros dos.
- **Número de notificaciones**: activada de forma predeterminada cuando se enciende la pantalla y desactivada en los otros dos.
- **Batería**: **Desactivado**, el valor predeterminado, **Siempre** o **Solo mientras se carga**.
- **Batería baja**: dice el nivel de batería cuando está por debajo de un nivel: **Desactivado**, el valor predeterminado, o **Menos del 10%**, **Menos del 15%**, **Menos del 20%**, **Menos del 30%** o **Menos del 50%**.
- **Pantalla oculta**: solo cuando la pantalla está oculta. Desactivada de forma predeterminada. Consulta [](#display).
- **Wi-Fi**: nombre de la red e intensidad de la señal. Desactivada de forma predeterminada.
- **Red móvil**: operador, tipo de red e intensidad de la señal. Desactivada de forma predeterminada.
- **Timbre y No interrumpir**: solo cuando el timbre no está configurado para sonar o No interrumpir está activado. Desactivada de forma predeterminada.
- **Modo avión**: solo cuando el modo avión está activado. Desactivada de forma predeterminada.
- **Widgets de apps**: solo en **Cuando se enciende la pantalla**, después de los demás elementos, también en la pantalla de bloqueo. Lee los widgets elegidos en **Verbosidad** > **Lectura del estado** > **Widgets en Lectura del estado**, cada uno con su nombre, con el texto que le dio su app por última vez; SandFly no puede hacer que la app lo actualice. Cuando un widget tiene una lista que carga su app, los widgets se leen después del resto del anuncio, en un plazo de 2.5 segundos. Desactivada de forma predeterminada. Consulta [](#reading-app-widgets).

**Pantalla apagada** y **Dispositivo desbloqueado** también tienen **Reproducir sonido y voz**, que reproduce el sonido y dice "Pantalla apagada" o "Se desbloqueó el dispositivo". Con **Reproducir sonido** en **Pantalla apagada** o **Dispositivo desbloqueado**, "Pantalla apagada" o "Se desbloqueó el dispositivo" también se dice cuando el sonido no se reproduce: con **Respuesta de sonido** desactivada, con el sonido desactivado en **Sonidos y vibraciones individuales** o cuando el tema de sonido no tiene un archivo para él.

**Enunciar durante la reproducción de contenido multimedia**, encima de los grupos, lee los anuncios de apagado de la pantalla y de desbloqueo mientras se reproduce contenido multimedia. Desactivada de forma predeterminada. El anuncio de encendido de la pantalla siempre se lee durante la reproducción de contenido multimedia.

#### Lectura del estado {#verbosity-status-readout}

**Verbosidad** > **Lectura del estado** enumera los elementos que dice el comando **Leer estado**, en orden: **Hora**, **Día de la semana**, **Fecha**, **Número de semana**, **Batería**, **Wi-Fi**, **Red móvil**, **Red de datos**, **Timbre y No interrumpir**, **Modo avión**, **Pantalla oculta** y **Widgets de apps**. **Día de la semana**, **Fecha**, **Número de semana**, **Red de datos** y **Widgets de apps** están desactivados de forma predeterminada; los demás están activados. **Número de semana** sigue las reglas de semanas del idioma y la región del dispositivo, como las semanas ISO en la mayor parte de Europa. **Red de datos** nombra la red por la que Android envía datos, como "Datos por red móvil" mientras también hay Wi-Fi conectado; a través de una VPN, la red que está debajo. Los elementos en su estado habitual, como el timbre cuando suena, se omiten.

**Widgets de apps** lee los widgets agregados en **Widgets de apps** en la configuración de SandFly, cada uno con su nombre, como "Autobús: 12:05". Mientras está activado, o mientras está activado **Widgets de apps** en **Encendido y apagado de pantalla** > **Cuando se enciende la pantalla**, **Widgets en Lectura del estado**, justo después, elige cuáles de ellos leen ambos; todos están elegidos hasta que lo cambies. **Leer estado** espera a los widgets, hasta 2.5 segundos para los widgets con listas que carga su app. Consulta [](#reading-app-widgets).

- Para desactivar o activar un elemento, elígelo.
- Para cambiar el orden, usa las acciones **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final** y **Mover antes de…** de un elemento. **Mover antes de…** enumera los demás elementos y mueve el elemento justo antes del que elijas.

**Lectura del estado** no se muestra en los televisores.

### Apps con voz propia {#verbosity-own-speech}

Algunas apps y teclados hablan por sí mismos, como un asistente que lee su respuesta mientras mueve el foco de accesibilidad a cada parte nueva del texto, o un teclado que lee sus teclas. El grupo **Apps con voz propia** omite la voz de SandFly en ellos, para que el mismo texto no se lea dos veces. Solo se omite la voz: el foco se sigue moviendo, y los sonidos y las vibraciones se siguen reproduciendo. Las pantallas de SandFly siempre se leen.

- **Leer solo el enfoque que mueve el usuario**: **Desactivado**, el valor predeterminado, **En todas las apps** o **En las apps elegidas**. Mientras se aplica, SandFly lee el foco que mueves con toques, gestos, teclas, una pantalla braille, comandos o macros. No lee el foco que mueve la app o un script, los anuncios, los cambios de regiones activas, los nombres de ventanas ni los anuncios de cambio de ventana. El foco que mueve SandFly después de que cambia una ventana, después de un desplazamiento o para seguir el foco de entrada cuenta como movido por la app.
- **Apps elegidas**: las apps de **En las apps elegidas**. Disponible solo mientras **Leer solo el enfoque que mueve el usuario** está en **En las apps elegidas**. Elige **Agregar app** para agregar una, y elige una app para quitarla.
- **Leer solo el enfoque que mueve el usuario mientras un asistente o una llamada reproduce audio**: hace lo mismo en todas las apps mientras otra app reproduce audio como asistente o llamada, y mientras se muestra una ventana de asistente, como Gemini sobre una app o sobre la pantalla de bloqueo. Una pantalla de la app de asistente predeterminada, como Gemini en la app de Google, cuenta sobre la pantalla de bloqueo, y con el teléfono desbloqueado solo mientras es la ventana activa y una app graba audio. En ese caso también se omiten las lecturas de encendido de la pantalla y de desbloqueo, y la voz se detiene cuando se abre una ventana de asistente. El foco que mueves se sigue leyendo. Desactivada de forma predeterminada.
- **Teclados con voz propia**: mientras se muestra un teclado de esta lista, SandFly no lee sus teclas, el texto escrito o borrado ni el movimiento del cursor en el campo de edición. Los gestos y los comandos siguen funcionando, y el movimiento por el texto con los controles de lectura se sigue leyendo. Elige **Agregar teclado** para agregar uno.

SandFly nunca lee los anuncios, los cambios de regiones activas, los cambios de ventana, los mensajes emergentes ni las notificaciones de com.oplus.viewtalk, un servicio de accesibilidad de los teléfonos realme y OPPO que envía descripciones de imágenes como "Image may contain…".

El control de lectura **Leer solo el enfoque que mueve el usuario** cambia la primera opción. Su comando desactiva la opción, o la vuelve a activar con **En las apps elegidas** cuando hay apps elegidas y con **En todas las apps** si no. El control de lectura no está en los controles de lectura de forma predeterminada. Consulta [](#commands).
