## Comandos por voz {#voice-commands}

Los comandos por voz ejecutan comandos de SandFly a partir de lo que dices: mover el foco, leer, editar texto, abrir apps, activar elementos de la pantalla, llamar a un contacto, enviar un mensaje o describir la pantalla. Un comando por voz puede contener varios comandos, uno tras otro. **Comandos por voz** en la configuración de SandFly activa la IA para los comandos que SandFly no entiende, establece el límite de tiempo de la edición por voz, guarda los comandos por voz que creas y muestra las frases que SandFly no entiende.

Para ver la lista completa de frases, consulta [](#appendix-voice-commands).

### Iniciar un comando por voz {#voice-commands-start}

1. Usa el comando **Iniciar comando por voz**. En el diseño de gestos de SandFly, desliza hacia la derecha y luego hacia arriba. Consulta [](#appendix-gestures).
2. Di el comando.

SandFly muestra **Usa comandos por voz para controlar SandFly** con ejemplos de lo que puedes decir. Elige **Usar comandos por voz** para empezar a grabar. Para que el diálogo no vuelva a aparecer, desmarca **Mostrar siempre este mensaje**.

Los comandos por voz necesitan el permiso del micrófono. SandFly graba con el reconocedor de voz elegido en **Escritura** > **Dictado**. Consulta [](#typing).

Los comandos por voz no están disponibles mientras la pantalla está bloqueada ni durante la configuración del dispositivo. Mientras la pantalla está bloqueada, SandFly lo avisa y nombra el gesto que abre el menú de SandFly.

Para ver la lista de comandos, di "Ayuda" o "¿Qué puedo decir?". SandFly abre **Descripción general de los comandos por voz**.

El comando **Iniciar comando por voz** también está en la categoría **Acciones del sistema**, así que una combinación de teclas o un elemento de menú puede ejecutarlo. Para agregarlo al menú de SandFly, consulta [](#commands-edit-menu).

### Escribir un comando {#voice-commands-typed}

**Escribir un comando en braille** y **Escribir un comando con el teclado**, en el grupo **Acciones del sistema** de **Comandos**, reciben un comando por voz como texto en lugar de voz. Ninguno de los dos tiene gesto ni combinación de teclas de forma predeterminada. El texto se ejecuta igual que las mismas palabras dichas, con la misma respuesta hablada: nombres de comandos, los nombres de las macros, los menús personalizados y los comandos de scripts, los comandos por voz personalizados, los patrones de frases como "llamar a Ana" o "abrir Telegram", las cadenas, y el servicio de IA cuando **Entender los comandos por voz con IA** está activado. Consulta [](#voice-commands-phrases). Los comandos escritos no necesitan el micrófono y no están disponibles mientras la pantalla está bloqueada.

- **Escribir un comando en braille** muestra la superficie braille en toda la pantalla. Consulta [](#braille-commands-command-line).
- **Escribir un comando con el teclado** abre un campo en la parte superior de la pantalla para un teclado físico. SandFly anuncia cada carácter escrito. Retroceso borra el último carácter, Flecha hacia arriba y Flecha hacia abajo van a los comandos más antiguos y más recientes escritos antes, e Intro ejecuta el comando. Esc cierra el campo sin ejecutarlo, y SandFly anuncia "Entrada de comandos cerrada". Mientras el campo está abierto, las teclas no llegan a la app de la pantalla, salvo las teclas que se presionan con la tecla SandFly, Ctrl, Meta o Alt izquierda. Tocar la pantalla, que se abra otra app y que se apague la pantalla cierran el campo.

SandFly conserva los últimos 20 comandos escritos en braille o en un teclado hasta que SandFly se detiene. No se guardan.

### Qué puedes decir {#voice-commands-phrases}

SandFly interpreta lo que dices en este orden:

1. Un comando por voz personalizado, por su frase. Consulta [](#voice-commands-custom).
2. El nombre de cualquier comando, tal como SandFly lo muestra en la pantalla **Comandos**, como "Leer desde la parte superior", "Describir imagen" o "Siguiente encabezado". También cuentan los nombres de tus macros, menús personalizados y comandos de script. El nombre de una app, como "Gmail", abre la app, salvo que un comando tenga ese nombre. Consulta [](#commands-list).
3. Un patrón de frase, como "abre Chrome", "toca Configuración", "llama a Sam" o "escribe hola". Consulta [](#voice-commands-sandfly).
4. Uno de los comandos por voz originales, como "Buscar guardar", "Navegación por palabras", "Hablar más rápido" o "Copiar". Consulta [](#appendix-voice-commands).
5. Con **Entender los comandos por voz con IA** activado, el servicio de IA. Consulta [](#voice-commands-ai).

No importan las mayúsculas ni la puntuación que agrega el reconocedor de voz. Se omiten palabras como "por favor", "puedes", "podrías", "quiero" y "ahora" al inicio, y "por favor", "para mí" y "ahora" al final.

Cuando SandFly no entiende un comando, dice "No se reconoció el comando" y cómo ver la lista de comandos. La tercera vez que no entiende la misma frase, también dice "Se agregó a Frases no entendidas". Consulta [](#voice-commands-not-understood).

#### Apps, elementos y texto {#voice-commands-sandfly}

- **Abrir una app**: "abre", "inicia", "lanza" o "cambia a", y el nombre de la app. SandFly elige la app con ese nombre completo; si no hay, una cuyo nombre empiece así; y si tampoco, una que tenga una de esas palabras en el nombre. Cuando ninguna app coincide, o varias coinciden por igual, SandFly ejecuta el comando con ese nombre, como "abre notificaciones"; si no hay ninguno, el comando por voz no se entiende.
- **Activar un elemento de la pantalla**: "toca", "toca dos veces", "haz clic en", "presiona", "activa" o "selecciona", y el texto del elemento. SandFly activa el primer elemento cuyo texto completo sea ese texto; si no hay, el primer elemento cuyo texto lo contenga. Si no hay ninguno, SandFly dice "No encontrado" y el texto. "Presiona enter" ejecuta **Nueva línea**. "Selecciona" y un texto que tenga el campo de texto enfocado selecciona ese texto. Consulta [](#voice-commands-text).
- **Escribir texto**: "escribe", "teclea" o "introduce", y el texto. SandFly lo escribe en el campo de edición enfocado y lee el texto escrito, salvo en un campo de contraseña.
- **Ejecutar un comando**: "ejecuta" o "haz" y el nombre de un comando, o "ejecuta la macro" y el nombre de una macro, como "ejecuta la macro mañana".
- **Esperar**: "espera", "espera un segundo", o "espera" y una cantidad de segundos, hasta 60. Úsalo entre los comandos de una cadena.

#### Texto en un campo de texto {#voice-commands-text}

Estas frases actúan sobre el texto del campo de texto que tiene el foco de entrada.

- **Mover el cursor**: "siguiente", "anterior", "derecha", "izquierda", "adelante" o "atrás", un número, y "caracteres", "palabras", "oraciones", "líneas" o "párrafos", como "siguiente 3 palabras", "mueve izquierda cinco palabras" o "ve atrás dos líneas". Antes puede ir "mueve", "mueve el cursor" o "ve". SandFly mueve el cursor y lee el texto que recorrió.
- **Inicio y final**: "inicio de", "principio de" o "final de", y "palabra", "oración", "línea", "párrafo" o "texto", como "final de la línea" o "ve al inicio de la oración". "Al inicio" y "al final" son el inicio y el final del texto. SandFly mueve el cursor allí y lee el texto que recorrió. Cuando el cursor ya está al inicio o al final, se mueve al inicio de la unidad anterior o al final de la siguiente.
- **Seleccionar, copiar, cortar o borrar**: "selecciona", "copia", "corta" o "borra", y una de las frases anteriores, como "borra siguiente cinco palabras", "copia anterior 2 oraciones", "selecciona la siguiente línea", "borra la última palabra" o "borra al final de la línea". SandFly dice "Texto que se seleccionó" y el texto seleccionado, "Copiado" y el texto copiado, "Cortar" y el texto cortado, o el texto borrado y "Eliminado". Copiar deja el cursor donde está.
- **Seleccionar, copiar, cortar o borrar un texto**: "selecciona", "copia", "corta" o "borra", y un texto del campo, como "selecciona cocodrilo". SandFly busca el texto más cercano al cursor, sin tener en cuenta las mayúsculas ni la puntuación entre sus palabras, y actúa sobre él. Cuando el campo no tiene ese texto, SandFly dice "No encontrado" y el texto.

El número va del 1 al 20 en palabras, o en cifras; sin número, la frase actúa sobre una unidad, como en "selecciona anterior palabra". La palabra, oración, línea o párrafo donde está el cursor cuenta como la primera, desde el cursor. Las palabras se cuentan sin la puntuación. Una línea termina en un salto de línea. Borrar palabras, oraciones, líneas o párrafos completos también borra el espacio o el salto de línea que quedan. Cuando no queda nada por recorrer, SandFly dice "Inicio del campo" o "Fin del campo".

Los nombres de los comandos van primero: "Palabra siguiente" y "Carácter anterior" ejecutan esos comandos. Consulta [](#voice-commands-phrases).

Cuando ningún campo de texto tiene el foco de entrada, "selecciona" y un texto activa el elemento con ese texto, y las demás frases se interpretan como los comandos por voz originales. "Selecciona" y un texto también activa el elemento cuando el campo de texto enfocado es un campo de contraseña o no tiene ese texto. Para las demás frases, en un campo de contraseña, SandFly dice "No disponible en campos de contraseña".

#### Llamadas y mensajes {#voice-commands-calls}

- **Llamar**: "llama a", "telefonea a" o "marca a", y el nombre de un contacto o un número de teléfono. SandFly dice "Llamando a" y el nombre, y empieza la llamada. La primera vez, SandFly pide el permiso para hacer llamadas telefónicas; di el comando de nuevo después de permitirlo. Sin el permiso, se abre la app de teléfono con el número.
- **Enviar un mensaje**: por ejemplo, "envía un mensaje a Sam diciendo voy en camino", "envía mensaje a Sam voy en camino", "envía un mensaje a Sam por WhatsApp que diga hola" o "envía un mensaje a Sam por Signal diciendo hola". Sin el texto, SandFly dice "Mensaje para" y el nombre, y graba el texto.

Para los nombres de contactos, SandFly necesita el permiso para leer los contactos, y lo pide la primera vez. Cuando varios contactos tienen ese nombre, SandFly dice "Hay varios contactos llamados" y sus nombres completos; di el nombre completo. Cuando ningún contacto lo tiene, SandFly dice "No hay ningún contacto llamado" y el nombre.

Los mensajes van a la app de SMS predeterminada, salvo que nombres una app. Con SMS o WhatsApp, SandFly abre la conversación con el texto, dice "¿Enviar a", el nombre y el texto, y graba la respuesta. Di "sí", "envía", "ok" o "claro", y SandFly presiona **Enviar** y dice "Enviar presionado". Cualquier otra respuesta, o ninguna, deja el mensaje sin enviar en la app, y SandFly dice "Mensaje no enviado". Las demás apps abren su pantalla para compartir con el texto, donde eliges la conversación.

#### Descripciones {#voice-commands-describe}

- **Describir la pantalla**: "describe la pantalla" o "qué hay en la pantalla".
- **Describir la imagen enfocada**: "describe esta imagen", "describe la foto" o "qué hay en esta imagen".
- **Copiar**: "cópialo", "copia eso" o "copia la descripción" copia la descripción del comando anterior o, si no hay, la última frase que dijo SandFly.
- **Enviar**: "envíalo a Sam", "compártelo con Sam" o "envíalo a Sam por WhatsApp" envía como mensaje la descripción del comando anterior o, si no hay, la última frase que dijo SandFly. "Envía la descripción de la imagen a Sam" y "envía la descripción de la pantalla a Sam" describen y envían en un solo comando; SandFly dice "¿Enviar a" y el nombre antes de presionar **Enviar**.

Estos comandos usan los servicios de IA o las descripciones en el dispositivo que configuran **Descripciones de imagen y pantalla** y **Servicios de IA**. Consulta [](#descriptions).

### Encadenar comandos {#voice-commands-chains}

Un comando por voz puede contener varios comandos, unidos por "luego", "y luego", "después", "después de eso" o "a continuación", como "abre Mensajes luego llama a Sam". "Y" también une comandos, cuando cada parte es un comando: "ve a inicio y abre Chrome" son dos comandos, mientras que "toca Sal y pimienta" es uno. SandFly ejecuta los comandos uno tras otro, con una pausa corta después de cada comando que cambia la pantalla.

Cuando un comando falla, por ejemplo porque no encuentra un elemento, SandFly dice por qué y se detiene. Una parte que no es un comando se interpreta como uno de los comandos por voz originales; cuando tampoco lo es, SandFly dice "No entendido" y la parte.

Para detener un comando por voz mientras se ejecuta, inicia otro comando por voz y di "para", "detente", "cancela", "salir" u "olvídalo". Iniciar otro comando por voz también detiene el que se está ejecutando.

### Edición por voz {#voice-commands-editing}

**Iniciar edición por voz**, en la categoría **Edición de texto**, graba comandos por voz para el campo de texto enfocado uno tras otro, sin un gesto para cada comando. No tiene gesto predeterminado. Consulta [](#commands-list).

1. Mueve el foco a un campo de texto.
2. Ejecuta **Iniciar edición por voz**. SandFly dice "Edición por voz activada", y suena un tono cuando empieza la grabación.
3. Di un comando. SandFly lo ejecuta, lee el resultado y vuelve a grabar cuando termina de hablar. El tono vuelve a sonar cuando la grabación empieza después de un comando.

La edición por voz solo ejecuta estos comandos:

- Los comandos de las categorías **Edición de texto** y **Navegación por texto**, por su nombre, como "Seleccionar todo", "Copiar", "Pegar", "Borrar texto", "Final del texto", "Palabra siguiente" o "Carácter anterior". **Dictar** e **Iniciar edición por voz** no se ejecutan. Consulta [](#typing-editing-commands).
- "Escribe", "teclea" o "introduce", y un texto, que SandFly escribe en el cursor y lee.
- "Nueva línea", "nuevo párrafo" o "presiona enter", que ejecutan **Nueva línea**.
- Las frases para el texto de un campo de texto, como "borra siguiente cinco palabras", "final de la línea" o "selecciona cocodrilo". Aquí, "selecciona" y un texto siempre actúa sobre el texto del campo. Consulta [](#voice-commands-text).
- Las frases de edición de texto de los comandos por voz originales, como "Seleccionar", "Finalizar selección", "Borrar", "Cortar" o "Deletrear TEXTO". Aquí deben coincidir con el comando completo. Consulta [](#appendix-voice-commands-text-editing).
- Los comandos por voz personalizados que ejecutan uno de estos comandos o una macro. Consulta [](#voice-commands-custom).
- Cadenas de estos comandos, como "selecciona todo luego corta". Consulta [](#voice-commands-chains).

Todo lo demás no se ejecuta: SandFly dice "No entendido" y lo que dijiste, y vuelve a grabar. El texto que no es un comando no se escribe; di "escribe" antes.

La edición por voz termina, y SandFly dice "Edición por voz desactivada", cuando:

- Vuelves a ejecutar **Iniciar edición por voz**.
- Dices "detener edición", "detener edición por voz", "terminar edición", "terminar edición por voz", "desactivar edición por voz", "iniciar edición por voz", "para", "cancela", "salir" u "olvídalo".
- El foco sale del campo de texto.
- Pasa el tiempo de **Comandos por voz** > **Límite de tiempo de la edición por voz** desde que empezó la edición por voz: 5, 10, 20 o 30 minutos; 10 de forma predeterminada.
- El reconocimiento de voz falla tres veces seguidas, o falta el permiso del micrófono.

La voz se silencia mientras SandFly graba, para que no se grabe. Cuando no dices nada, la grabación vuelve a empezar sin tono. La edición por voz graba con el reconocedor de voz elegido en **Escritura** > **Dictado**, sin corrección con IA. **Dictar**, **Dictar, reproducir o pausar contenido multimedia** e **Iniciar comando por voz** terminan la edición por voz sin decir "Edición por voz desactivada".

### Entender los comandos por voz con IA {#voice-commands-ai}

**Comandos por voz** > **Entender los comandos por voz con IA** envía un comando por voz que SandFly no entiende, o una cadena que no entiende por completo, al servicio de IA en uso, que lo convierte en comandos. SandFly envía lo que dijiste, los nombres de los comandos y los textos de los elementos de la pantalla. Desactivado de forma predeterminada.

El interruptor necesita un servicio de IA configurado en **Servicios de IA**: IA en el dispositivo, SandFly Pro u otro servicio con una clave. Consulta [](#descriptions) y [](#pro). La respuesta de la IA puede ejecutar comandos, activar elementos, abrir apps, escribir texto, esperar, hacer llamadas, enviar mensajes, describir la pantalla o una imagen, copiar o decir una respuesta corta.

### Comandos por voz personalizados {#voice-commands-custom}

Un comando por voz personalizado es una frase que ejecuta un comando. Los comandos por voz personalizados van antes que cualquier otro comando por voz.

1. En la configuración de SandFly, elige **Comandos por voz**.
2. En **Comandos por voz personalizados**, elige **Agregar comando por voz**.
3. Ingresa la frase, de hasta 200 caracteres.
4. Elige una categoría y luego el comando.

Elige un comando por voz personalizado para ver **Cambiar frase**, **Cambiar comando** y **Eliminar**. Dos comandos por voz personalizados no pueden tener la misma frase.

**Exportar a archivo** guarda los comandos por voz personalizados en un archivo, e **Importar desde archivo** los agrega desde uno. Consulta [](#api-item-files).

Un comando por voz personalizado puede ejecutar cualquier comando, incluida una macro o un menú personalizado. Para ejecutar varios pasos con una sola frase, crea una macro y asígnale una frase. Consulta [](#macros).

### Frases no entendidas {#voice-commands-not-understood}

SandFly cuenta los comandos por voz que no entiende. Una frase que no se entiende tres veces aparece en **Comandos por voz** > **Frases no entendidas**, y SandFly dice "Se agregó a Frases no entendidas".

Para convertir una frase de la lista en un comando por voz personalizado:

1. En la configuración de SandFly, elige **Comandos por voz**.
2. En **Frases no entendidas**, elige la frase.
3. Elige **Agregar comando por voz**.
4. Elige una categoría y luego el comando.

La frase sale de la lista. **Eliminar** quita una frase de la lista sin crear un comando por voz.

Las frases se cuentan igual que se comparan los comandos por voz personalizados: no importan las mayúsculas, la puntuación ni palabras como "por favor" al inicio o al final. Solo cuenta un comando por voz completo, no una parte de una cadena. No se cuentan:

- Los comandos por voz dichos mientras un campo de contraseña tiene el foco de entrada.
- Las frases que empiezan con "escribe", "teclea" o "introduce".
- Las frases de más de 200 caracteres.
- Los comandos dichos durante la edición por voz.

Una cuenta se olvida 7 días después de la última vez que no se entendió la frase, y una frase de la lista después de 30 días. SandFly guarda hasta 50 frases. Las frases se quedan en el dispositivo y no están en los archivos de configuración ni en los perfiles de configuración.

**Guardar frases no entendidas** activa y desactiva el conteo. Activado de forma predeterminada. Al desactivarlo se borran las cuentas y la lista.

### Idiomas {#voice-commands-languages}

Los comandos por voz usan el idioma del dispositivo. Las frases de los comandos por voz originales, los patrones de frase y las palabras que unen comandos se traducen con SandFly, y los nombres de los comandos se interpretan en el idioma en que SandFly los muestra. Las frases de [](#appendix-voice-commands) son las de inglés.
