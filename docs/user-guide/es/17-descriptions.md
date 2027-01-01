## Descripciones de imagen y pantalla {#descriptions}

SandFly puede describir la imagen enfocada, toda la pantalla y lo que ve la cámara trasera, y responder preguntas sobre ellas. Las descripciones vienen de uno de estos:

- Un servicio de IA, como Gemini, Claude u OpenAI, con tu propia clave de API. Consulta [](#descriptions-ai-services).
- SandFly Pro, sin clave de API. Consulta [](#pro).
- Un modelo que se ejecuta en el teléfono, sin enviar nada por la red. Consulta [](#descriptions-on-device).

El texto de las imágenes se reconoce en el teléfono y no necesita ninguno de ellos.

Las opciones de las descripciones están en dos pantallas: **Descripciones de imagen y pantalla** activa las descripciones y abre el Reconocimiento en vivo; **Servicios de IA** elige qué crea las descripciones. Las descripciones requieren un teléfono o una tablet: no están disponibles en relojes ni televisores.

### Configurar las descripciones de imagen y pantalla {#descriptions-set-up}

1. Configura un servicio de IA, SandFly Pro o la IA en el dispositivo. Consulta [](#descriptions-set-up-service), [](#pro) o [](#descriptions-on-device-download).
2. Ve a **Descripciones de imagen y pantalla** y activa **Descripciones de imágenes detalladas**.
3. Lee el diálogo sobre qué se envía y a quién, y luego elige **Activar**.

Si ejecutas **Describir imagen** mientras **Descripciones de imágenes detalladas** está desactivada, SandFly muestra el diálogo **¿Quieres obtener las descripciones detalladas de imágenes?**. **Activar** activa la opción y describe la imagen; **No, gracias** la deja desactivada, y SandFly solo lee el texto de la imagen.

La primera vez que ejecutas **Describir la pantalla**, SandFly muestra el diálogo **Descripción de la pantalla** sobre la captura de pantalla que se envía. Elige **Activar** para describir la pantalla.

### Opciones de Descripciones de imagen y pantalla {#descriptions-settings}

**Descripciones de imagen y pantalla** tiene estas opciones:

- **Descripciones de imágenes detalladas** (desactivada de forma predeterminada): **Describir imagen** envía la imagen enfocada al servicio de IA para descripciones, o al modelo en el dispositivo, para obtener una descripción completa.
- **Servicio de IA para descripciones**: el servicio de IA y el modelo que describen imágenes y pantallas, responden preguntas sobre ellas y describen lo que ve la cámara en el Reconocimiento en vivo. Consulta [](#descriptions-service-per-use).
- **Guardar descripciones** (activada de forma predeterminada): SandFly guarda en el teléfono las descripciones que obtienen **Describir imagen** y **Describir la pantalla**, y vuelve a dar una descripción guardada para la misma imagen o pantalla sin enviar una solicitud. Consulta [](#descriptions-describe-image).
- **Eliminar descripciones guardadas**: elimina todas las descripciones guardadas.
- **Descripciones automáticas de texto en imágenes**: SandFly lee el texto de una imagen cuando el foco pasa a ella. Elige **Todas las imágenes**, **Solo imágenes sin etiqueta** (el valor predeterminado) o **No describir imágenes**. El texto se reconoce en el teléfono.
- **Sistema de escritura para reconocimiento de texto**: el sistema de escritura que lee el reconocimiento de texto en el teléfono para los idiomas sin modelo de reconocimiento de texto: **Automática** (el valor predeterminado), **Latina**, **Devanagari**, **China**, **Japonesa** o **Coreana**. Consulta [](#descriptions-text-models).
- **Modelos de reconocimiento de texto**: descarga y elimina los modelos de reconocimiento de texto de los idiomas escritos en cirílico, árabe, hebreo, griego, tailandés y otros sistemas de escritura. Consulta [](#descriptions-text-models). No está en los relojes.
- **Reconocimiento en vivo**: abre la pantalla del Reconocimiento en vivo. Consulta [](#descriptions-live-recognition). Solo en dispositivos con cámara.
- **Tomar una foto y describirla** > **Guía de encuadre** (desactivada de forma predeterminada) y **Encender la linterna con poca luz** (desactivada de forma predeterminada): consulta [](#descriptions-take-picture-framing). Solo en dispositivos con cámara.

### Modelos de reconocimiento de texto {#descriptions-text-models}

El reconocimiento de texto en el teléfono lee letras latinas, chino, japonés, coreano y devanagari. El chino, el japonés, el coreano o el devanagari se lee cuando el idioma de la voz o un idioma del teléfono se escribe en él. Cuando todos ellos se escriben con letras latinas, lo elige el primer idioma de **Voz** > **Voces por idioma** o de un teclado habilitado que se escribe en uno de estos cuatro sistemas, como el nepalí para el devanagari. Las letras latinas se leen con cada uno de ellos. Para leer uno de estos sistemas de escritura sin importar los idiomas, elígelo en **Descripciones de imagen y pantalla** > **Sistema de escritura para reconocimiento de texto**; **Automática** (el valor predeterminado) lo elige a partir de los idiomas. Para otros sistemas de escritura, usa un modelo del idioma, que primero tienes que descargar. Hay modelos para:

- Cirílico: ruso, ucraniano, bielorruso, búlgaro, serbio, macedonio, kazajo, kirguís, tayiko, mongol, tártaro, y uzbeko y azerbaiyano en cirílico. Los demás idiomas escritos en cirílico usan el modelo del ruso.
- Escritura árabe: árabe, persa, urdu, pastún, sindi y uigur.
- Escritura hebrea: hebreo e ídish.
- Sistemas de escritura del sur y el sudeste de Asia: bengalí, asamés, panyabí, guyaratí, oriya, tamil, telugu, canarés, malayalam, cingalés, tailandés, lao, jemer, birmano, tibetano, dzongkha y divehi.
- Otros sistemas de escritura: griego, armenio, georgiano, amárico, tigriña, siríaco, cheroqui e inuktitut.

SandFly usa el modelo del idioma de la voz, o del primer idioma del teléfono, que se escribe en uno de estos sistemas, también cuando **Sistema de escritura para reconocimiento de texto** está configurado en un sistema de escritura. Sin el modelo, solo se leen las letras latinas, o el sistema elegido en **Sistema de escritura para reconocimiento de texto**, y SandFly dice una vez que el modelo no está descargado.

1. Ve a **Descripciones de imagen y pantalla** > **Modelos de reconocimiento de texto**.
2. Elige el idioma. Debajo se muestra el tamaño de su modelo. El modelo se descarga, junto con el modelo de las letras latinas la primera vez, para que se lea el texto en ambos. Con datos móviles, primero se abre un diálogo de confirmación con el tamaño.

Para detener una descarga, vuelve a elegir el idioma. Para eliminar un modelo, elige un idioma descargado y luego **Eliminar**. El modelo de las letras latinas se elimina con el último idioma.

Los modelos vienen del proyecto Tesseract OCR y los lee Tesseract en el teléfono. El reconocimiento es más lento que en los demás sistemas de escritura.

### Describir una imagen {#descriptions-describe-image}

1. Mueve el foco a una imagen.
2. Ejecuta **Describir imagen**. Está en el menú de SandFly, y puedes asignarlo a un gesto o una tecla. Consulta [](#descriptions-commands).

SandFly abre la ventana **Descripción de imagen** con la descripción y el texto encontrado en la imagen. En la ventana puedes copiar la descripción, calificarla y hacer preguntas sobre la imagen. Consulta [](#descriptions-questions).

Cuando no se puede crear una descripción detallada, SandFly lee el texto de la imagen y dice por qué, por ejemplo: "No se puede obtener una descripción de imagen más detallada" con el motivo, o "Conéctate a Internet para obtener una descripción más detallada de la imagen."

Para que la descripción se lea en voz alta sin la ventana, ejecuta **Decir la descripción de la imagen** en su lugar.

Con un servicio de IA o SandFly Pro, **Describir imagen**, **Decir la descripción de la imagen**, **Describir la pantalla** y **Decir la descripción de la pantalla** leen la descripción oración por oración a medida que llega. La ventana se abre con el primer texto y se completa a medida que llega el resto; el texto y los íconos reconocidos en el teléfono se agregan al final. Un deslizamiento o un comando que detiene la voz detiene el resto de las oraciones, pero la ventana recibe la descripción completa, y la descripción completa se guarda. Las respuestas a preguntas, el Reconocimiento en vivo y la IA en el dispositivo dan la respuesta completa de una vez.

Con **Guardar descripciones** activada, SandFly guarda cada descripción en el teléfono. Cuando vuelves a ejecutar **Describir imagen**, **Decir la descripción de la imagen**, **Describir la pantalla** o **Decir la descripción de la pantalla** sobre exactamente la misma imagen o pantalla, SandFly muestra o dice enseguida la descripción guardada, sin enviar una solicitud al servicio de IA, a SandFly Pro ni al modelo en el dispositivo. Una imagen cuenta como la misma solo cuando todos los píxeles son iguales, así que la misma foto mostrada con otro tamaño, o una pantalla en la que cambió algo que no sea la barra de estado y la barra de navegación, recibe una descripción nueva. Una descripción guardada solo se da mientras **Idioma de las respuestas de IA** es el mismo que cuando se creó.

Para obtener una descripción nueva en lugar de una guardada, vuelve a ejecutar el comando en menos de 2 minutos. La descripción nueva reemplaza a la guardada. SandFly guarda hasta 2,000 descripciones; cuando hay más, elimina primero las que menos se usaron. Las preguntas sobre una imagen o la pantalla siempre se envían.

### Describir la pantalla {#descriptions-describe-screen}

Ejecuta **Describir la pantalla**. SandFly toma una captura de pantalla, la envía con los elementos de la pantalla y abre la ventana **Descripción de la pantalla** con una descripción de la pantalla. En la ventana puedes hacer preguntas sobre la pantalla. Consulta [](#descriptions-questions).

Para que la descripción se lea en voz alta sin la ventana, ejecuta **Decir la descripción de la pantalla** en su lugar.

**Describir la pantalla** solo está disponible en los idiomas del teléfono que admite. No se pueden tomar capturas de las ventanas seguras, como las de algunas apps de bancos.

### Leer el texto de una imagen o de la pantalla {#descriptions-read-text}

**Leer texto en la imagen** lee el texto del elemento enfocado, y **Leer texto en la pantalla**, el texto de toda la pantalla. SandFly toma una captura de pantalla, reconoce el texto en el teléfono y lo lee de arriba abajo. El texto en cirílico, árabe, hebreo, griego, tailandés y otros sistemas de escritura necesita el modelo del idioma. Consulta [](#descriptions-text-models).

El servicio de IA para descripciones, SandFly Pro o el modelo en el dispositivo transcribe la captura en su lugar:

- cuando no se reconoce ningún texto en el teléfono
- primero, cuando el idioma de la voz, el idioma de SandFly o el idioma del teléfono se escribe en un sistema de escritura que no se reconoce en el teléfono: un sistema con un modelo que no está descargado, como el árabe antes de descargar su modelo, o un sistema sin modelo

SandFly reproduce sonidos de progreso hasta que se lee el texto. La captura solo se envía después de que aceptaste enviar imágenes, para **Leer texto en la imagen**, o capturas de pantalla, para **Leer texto en la pantalla**: activa **Descripciones de imágenes detalladas** o elige **Activar** en el diálogo **Descripción de la pantalla**. Consulta [](#descriptions-set-up). Con la IA en el dispositivo, no se envía nada. Cuando no hay texto, o ninguno de ellos puede transcribirlo, SandFly dice "No se encontró texto".

Los dos comandos requieren Android 11 o versiones posteriores. No se pueden tomar capturas de las ventanas seguras, como las de algunas apps de bancos.

### Leer subtítulos {#descriptions-subtitles}

**Leer subtítulos** activa o desactiva la lectura de subtítulos. Mientras está activada, SandFly toma una captura de pantalla más o menos una vez por segundo, reconoce en el teléfono el texto del tercio inferior de la pantalla y lee las líneas que no estaban en la captura anterior. El texto que es igual al anterior, o que solo difiere en unas pocas letras, no se vuelve a leer. Las líneas sin letras, como el tiempo de un video, no se leen.

**Leer subtítulos del elemento enfocado** hace lo mismo en el elemento enfocado, como un reproductor de video que no ocupa toda la pantalla. Primero mueve el foco al elemento.

SandFly dice "Lectura de subtítulos activada" y "Lectura de subtítulos desactivada". La lectura de subtítulos se detiene cuando vuelves a ejecutar cualquiera de los dos comandos, cuando otra app pasa a primer plano o cuando se apaga la pantalla. Con **Traducción automática** activada, los subtítulos se traducen. Consulta [](#translation-automatic).

El texto se reconoce como en **Leer texto en la pantalla**, sin el servicio de IA. Los dos comandos requieren Android 11 o versiones posteriores. Las apps que bloquean las capturas de pantalla, como algunas apps de video en streaming, no muestran texto. En Android 14 y versiones posteriores, SandFly dice "Esta app bloquea las capturas de pantalla, por lo que no se pueden leer sus subtítulos" cuando la lectura de subtítulos empieza en una app así o cuando una de sus pantallas pasa a primer plano.

### Hacer preguntas sobre una imagen o la pantalla {#descriptions-questions}

Las preguntas van al mismo servicio de IA o modelo en el dispositivo que la descripción.

En la ventana **Descripción de imagen** o **Descripción de la pantalla**:

- **Preguntar por voz** graba una pregunta con el reconocedor de voz elegido en **Escritura** > **Dictado**, la envía y lee la respuesta. **Dejar de escuchar** termina la grabación. Consulta [](#typing).
- **Escribe una pregunta** abre un campo de texto. Escribe la pregunta y elige **Preguntar**.

Cada respuesta se queda en la ventana, así que puedes hacer más preguntas sobre la misma imagen o pantalla.

Para preguntar sin abrir antes una descripción, ejecuta **Preguntar sobre la imagen** o **Preguntar sobre la pantalla**:

1. Mueve el foco a una imagen, para **Preguntar sobre la imagen**.
2. Ejecuta el comando. SandFly toma una captura de la imagen o de la pantalla y empieza a grabar.
3. Di la pregunta. La grabación se detiene después de una pausa en la voz, o cuando vuelves a ejecutar el comando.

SandFly envía la pregunta y lee la respuesta. Cuando no se puede empezar a grabar, se abre un campo de texto en su lugar: escribe la pregunta y elige **Preguntar**. Hasta que aceptes enviar capturas de pantalla al servicio de IA, estos comandos ejecutan **Describir imagen** o **Describir la pantalla** en su lugar, que muestran el diálogo para aceptarlo.

### Comandos de las descripciones {#descriptions-commands}

Estos comandos están en la categoría **Descripciones de imagen y pantalla** de **Comandos**, donde puedes asignarlos a gestos y teclas y agregarlos al menú de SandFly. Consulta [](#commands).

- **Tomar una foto y describirla**: toma una foto con la cámara trasera y la describe. Consulta [](#descriptions-take-picture).
- **Describir imagen**, **Decir la descripción de la imagen** y **Preguntar sobre la imagen**: describen la imagen enfocada en una ventana, la describen en voz alta o responden una pregunta hablada sobre ella.
- **Describir la pantalla**, **Decir la descripción de la pantalla** y **Preguntar sobre la pantalla**: lo mismo para toda la pantalla.
- **Leer texto en la imagen** y **Leer texto en la pantalla**: leen el texto del elemento enfocado o de toda la pantalla. Consulta [](#descriptions-read-text).
- **Leer subtítulos** y **Leer subtítulos del elemento enfocado**: activan o desactivan la lectura de subtítulos. Consulta [](#descriptions-subtitles).
- **Compartir imagen del elemento enfocado** y **Compartir captura de pantalla**: toman una captura del elemento enfocado o de toda la pantalla y abren con ella la hoja para compartir de Android, para enviarla a otra app. Requieren Android 11 o versiones posteriores. Las ventanas seguras se ven negras en la captura.
- **Guardar captura de pantalla del elemento enfocado**: guarda una captura de pantalla del elemento enfocado como imagen PNG en Pictures/Screenshots, donde la galería la muestra con las demás capturas de pantalla. SandFly dice "Captura de pantalla guardada" o "Error en la captura de pantalla". Requiere Android 11 o versiones posteriores. En Android 14 y versiones posteriores, SandFly dice "Esta app bloquea las capturas de pantalla" en lugar de guardar la imagen de una ventana segura; antes de Android 14, las ventanas seguras se ven negras en la imagen.
- **Informar una respuesta de IA**: abre un informe de problemas con el último texto que dio un modelo de IA, como una descripción o una respuesta. Consulta [](#help).

Con SandFly Pro, la categoría también tiene los comandos de SandFly Pro: los comandos de reconocimiento de pantalla, **Explorar pantalla**, **Explorar imagen**, **Escribir tarea del agente de IA**, **Crear un script con SandFly Pro** y los comandos del control remoto. **Iniciar o detener tarea del agente de IA** está en la categoría **SandFly**. Consulta [](#pro).

La categoría **Reconocimiento en vivo** tiene un comando para cada modo del Reconocimiento en vivo, como **Reconocimiento en directo: Escenas**, y **Detener el reconocimiento en directo**. Consulta [](#descriptions-live-recognition).

Para conocer los gestos y las combinaciones de teclas predeterminados, consulta [](#appendix-gestures) y [](#appendix-keyboard-shortcuts).

#### Control de lectura Acciones de IA {#descriptions-ai-actions}

El control de lectura **Acciones de IA** ejecuta **Describir la pantalla**, **Decir la descripción de la pantalla**, **Preguntar sobre la pantalla**, **Describir imagen**, **Decir la descripción de la imagen**, **Preguntar sobre la imagen**, **Leer texto en la imagen**, **Leer texto en la pantalla**, **Compartir imagen del elemento enfocado** y **Compartir captura de pantalla**, y con SandFly Pro, **Explorar pantalla**, **Explorar imagen**, **Iniciar o detener tarea del agente de IA** y **Escribir tarea del agente de IA**. Requiere Android 11 o versiones posteriores.

1. Elige el control de lectura **Acciones de IA**.
2. Desliza hacia arriba o hacia abajo para elegir una acción.
3. Presiona dos veces para ejecutarla.

Presionar dos veces ejecuta la acción que anunció el control de lectura, hasta que se mueve el foco. **Acciones de IA incluidas**, en **Controles de lectura**, elige qué acciones ofrece el control de lectura; todas están incluidas de forma predeterminada. Las acciones que no están disponibles se omiten. Para conocer los controles de lectura, consulta [](#commands).

### Tomar una foto y describirla {#descriptions-take-picture}

**Tomar una foto y describirla** abre una pantalla que toma una foto con la cámara trasera y la describe como **Describir imagen**, con la misma ventana para preguntas. Solo está disponible en dispositivos con cámara.

1. Ejecuta **Tomar una foto y describirla**. SandFly dice "Mantén el teléfono firme" y toma la foto.
2. Lee la descripción y, si lo necesitas, haz preguntas sobre la foto.
3. Para tomar otra, elige **Tomar otra foto**.

La primera vez, SandFly pide el permiso de la cámara.

#### Guía de encuadre {#descriptions-take-picture-framing}

Con **Guía de encuadre** activada, en **Descripciones de imagen y pantalla** > **Tomar una foto y describirla**, SandFly busca el texto en la imagen de la cámara antes de tomar la foto y dice cómo mover el teléfono:

1. Ejecuta **Tomar una foto y describirla**. SandFly dice "Apunta la cámara al texto".
2. Sigue las instrucciones: "Mueve a la izquierda", "Mueve a la derecha", "Mueve hacia arriba", "Mueve hacia abajo", "Acerca el teléfono", "Aleja el teléfono" o "No te muevas". Arriba y abajo van hacia la parte superior y la parte inferior de la pantalla. Una instrucción se dice cuando cambia, como máximo cada 1.5 segundos.
3. Cuando el texto está encuadrado y el teléfono estuvo quieto más o menos un segundo, SandFly reproduce un sonido y toma la foto.

**Tomar foto** toma la foto en cualquier momento. Cuando no se encuentra texto en 5 segundos, SandFly dice "No se encontró texto" una vez; la foto entonces solo se toma con **Tomar foto**, o cuando se encuentra y se encuadra el texto.

La casilla **Guía de encuadre**, debajo del botón de la pantalla Tomar una foto y describirla, activa o desactiva la opción. Cuando cambia antes de tomar la foto, la cámara se vuelve a iniciar con guía o sin ella, y SandFly dice "Apunta la cámara al texto" o "Mantén el teléfono firme".

La guía usa el texto que el reconocimiento de texto encuentra en el teléfono, unos cuantos fotogramas por segundo; no se envía nada hasta que se describe la foto. No puede ver los bordes de una página ni el texto que está completamente fuera de la imagen. Cuando el reconocimiento de texto no está disponible, SandFly dice "Mantén el teléfono firme" y toma la foto como sin guía.

**Encender la linterna con poca luz** funciona con **Guía de encuadre** activada: cuando el sensor de luz mide menos de 10 lux, SandFly enciende la linterna. La linterna se apaga cuando se toma la foto o cuando sales de la pantalla.

### Servicios de IA {#descriptions-ai-services}

**Servicios de IA**, en la configuración principal de SandFly, elige qué describe las imágenes y las pantallas y responde preguntas sobre ellas. El mismo servicio lo usan el Reconocimiento en vivo, la traducción con **Igual que en «Servicios de IA»** y otras funciones que usan IA. Las descripciones y la traducción pueden usar cada una otro servicio; consulta [](#descriptions-service-per-use).

La pantalla tiene estos elementos:

- **Servicio de IA**: el servicio en uso. Solo enumera los servicios configurados y **Ninguno**.
- Un elemento de configuración para cada servicio: **Configuración de SandFly Pro**, **Configuración de Gemini**, **Configuración de Claude**, **Configuración de OpenAI (ChatGPT)**, **Configuración de Mistral**, **Configuración de Groq**, **Configuración de OpenRouter**, **Configuración de Ollama Cloud**, **Configuración de Qwen**, **Configuración de Zhipu GLM**, **Configuración de Baichuan**, **Configuración de DeepSeek**, **Configuración de Kimi**, **Configuración de Hunyuan**, **Configuración de SiliconFlow** y **Configuración de Otro servicio**. El elemento del servicio en uso dice **En uso**; el elemento de un servicio que no está configurado dice **No configurado**. **Configuración de SandFly Pro** está en las compilaciones con SandFly Pro y abre la pantalla de SandFly Pro. Consulta [](#pro).
- **Idioma de las respuestas de IA**: el idioma de las descripciones, las respuestas a preguntas, los resultados del Reconocimiento en vivo, las respuestas a los comandos por voz y los mensajes del agente de SandFly Pro. **Idioma del dispositivo** (el valor predeterminado); **Idioma de la pregunta o del texto**, el idioma de la pregunta o, en una descripción sin pregunta, el del texto de la pantalla o de la imagen, y el idioma del dispositivo cuando no hay texto; o un idioma de la lista. Un modelo en el dispositivo que no admite el idioma responde en inglés, con traducción en el teléfono. La traducción usa su propio idioma de destino; consulta [](#translation).
- **IA en el dispositivo**: consulta [](#descriptions-on-device).
- **Mantener cargados los modelos de reconocimiento** y **Servidor de descarga de modelos**: consulta [](#descriptions-model-settings).

#### Configurar un servicio {#descriptions-set-up-service}

1. Ve a **Servicios de IA** y abre la configuración de un servicio, como **Configuración de Claude**.
2. En **Otro servicio**, elige **Dirección** e ingresa la dirección de un servicio con una API de chat compatible con OpenAI y entrada de imágenes. La dirección tiene que empezar con `https://`.
3. Elige el elemento de la clave de API, como **Clave API de Claude**. Elige **Obtener una clave** para abrir el sitio web del servicio y crear una clave, cuando el servicio lo ofrece. Cada elemento de clave de API acepta varias claves, una por cuadro. **Pegar claves** agrega las claves del portapapeles, una por línea, cada una en su propio cuadro. Cuando una clave llega a su límite de uso, SandFly usa la clave siguiente; una clave que llegó a su límite diario se vuelve a usar después de la medianoche, hora del Pacífico. Los límites se aplican a cada proyecto de un servicio, así que las claves del mismo proyecto comparten un límite. Los términos de algunos servicios no permiten usar más claves o cuentas para superar sus límites. Elige **Guardar**.
4. Elige el elemento del modelo, como **Modelo de Claude**. SandFly obtiene la lista de modelos de tu clave. Elige un modelo, o elige **Ingresa un nombre de modelo** y escríbelo. Cuando no se puede obtener la lista, SandFly muestra por qué y abre un campo para el nombre del modelo.

El campo **Buscar modelos**, encima de la lista, aquí y en **Configuración de Gemini**, muestra solo los modelos cuyo nombre o ID contiene todas las palabras que escribes, y SandFly dice cuántos encontró. **Automático**, **Ninguno** e **Ingresa un nombre de modelo** solo aparecen mientras el campo está vacío.

La lista solo muestra los modelos que responden solicitudes de chat y, cuando el servicio indica qué modelos aceptan imágenes, los que aceptan imágenes. No se enumeran los modelos de voz, transcripción, generación de imágenes, embeddings ni moderación. El modelo en uso siempre aparece. Para usar un modelo que no aparece, elige **Ingresa un nombre de modelo**.

Un servicio está configurado cuando tiene una dirección, una clave de API y un modelo. Si no hay otro servicio en uso, SandFly usa un servicio en cuanto está configurado. Para quitar una clave, vacía su cuadro y elige **Guardar**. Cuando el servicio en uso pierde su clave o su modelo, SandFly usa el siguiente servicio configurado, o **Ninguno**.

Las claves de API se quedan en el teléfono: la configuración exportada no las incluye. Consulta [](#profiles).

#### Elegir el servicio de IA {#descriptions-choose-service}

1. Ve a **Servicios de IA** > **Servicio de IA**.
2. Elige un servicio, o **Ninguno** para desactivar las descripciones con IA.

Cuando no hay ningún servicio configurado, SandFly dice "No hay ningún servicio de IA configurado. Configura uno en su configuración, abajo."

El control de lectura **Servicio de IA**, desactivado de forma predeterminada, cambia la misma opción. Desliza hacia arriba o hacia abajo para cambiar entre los servicios configurados; SandFly dice el nombre del servicio. **Ninguno** y SandFly Pro sin licencia no están en él. Con menos de dos servicios configurados, SandFly dice "Solo hay un servicio de IA configurado" o "No hay ningún servicio de IA configurado", y la opción no cambia. Agrégalo en **Controles de lectura**; consulta [](#commands). Los comandos **Servicio de IA: valor siguiente** y **Servicio de IA: valor anterior**, de **Valores de configuración**, hacen lo mismo sin seleccionar el control de lectura.

#### Servicio de IA para descripciones y traducción {#descriptions-service-per-use}

Las descripciones y la traducción pueden usar cada una un servicio distinto del de **Servicios de IA** > **Servicio de IA**, como Gemini para las descripciones y DeepSeek para la traducción:

1. Ve a **Descripciones de imagen y pantalla** > **Servicio de IA para descripciones**. Para la traducción, elige el servicio en **Traducción** > **Servicio de traducción**; consulta [](#translation-service).
2. Elige **Igual que en «Servicios de IA»** (el valor predeterminado) o un servicio configurado.
3. Para un servicio, elige su modelo: **Modelo de la configuración de** _servicio_, un modelo de la lista del servicio o **Ingresa un nombre de modelo**. SandFly Pro no permite elegir el modelo.

Cuando el servicio elegido deja de estar configurado, la opción muestra "no configurado", y se usa el servicio de **Servicios de IA**. Mientras **Usar IA en el dispositivo** está activada, se usa el modelo en el dispositivo para las descripciones, y para la traducción con **Igual que en «Servicios de IA»**. Las demás funciones, como los comandos por voz con IA, usan el servicio de **Servicios de IA**. El control de lectura **Servicio de IA** solo cambia el servicio de **Servicios de IA**.

#### Configuración de Gemini {#descriptions-gemini}

**Configuración de Gemini** tiene tres elementos:

- **Clave de API de Gemini**: la clave de Google AI Studio. **Obtener una clave** abre la página que la crea.
- **Modelo Gemini**: **Automático** (el valor predeterminado) usa Gemini Flash, y el **Modelo de respaldo de Gemini** cuando Flash está ocupado. Puedes elegir otro modelo de la lista que Google da para tu clave; SandFly le pregunta al **Modelo de respaldo de Gemini** cuando ese modelo está ocupado o tarda demasiado. La lista solo muestra los modelos Gemini que describen imágenes, y el modelo en uso.
- **Modelo de respaldo de Gemini**: **Automático** (el valor predeterminado) usa Gemini Flash-Lite cuando el **Modelo Gemini** está ocupado, alcanza un límite de uso o tarda demasiado. Elige **Ninguno** para detenerse después del **Modelo Gemini**, o elige otro modelo de la lista que Google da para tu clave.

En el nivel gratuito de la API de Gemini, Google puede guardar lo que recibe y usarlo para mejorar sus productos.

#### Qué se envía {#descriptions-privacy}

Las imágenes, las capturas de pantalla y las preguntas que envías van al servicio en uso. Antes de que la primera imagen vaya a un servicio, SandFly muestra un diálogo con la dirección del servicio, como api.anthropic.com; se aplican sus propias condiciones y su política de privacidad. Con **Usar IA en el dispositivo** activada, no se envía nada.

### IA en el dispositivo {#descriptions-on-device}

La IA en el dispositivo describe imágenes y pantallas con un modelo de visión en el teléfono, sin clave de API y sin enviar nada por la red después de la descarga. Es más lenta que un servicio de IA y usa más batería. Requiere un teléfono con un procesador ARM de 64 bits y memoria suficiente para el modelo, y no está disponible en los relojes.

Mientras **Usar IA en el dispositivo** está activada, **Describir imagen**, **Describir la pantalla**, las preguntas, el Reconocimiento en vivo y la traducción con **Igual que en «Servicios de IA»** usan el modelo del teléfono en lugar del servicio de IA. **Descripciones de imágenes detalladas** también tiene que estar activada. La traducción puede usar otro modelo descargado, también mientras **Usar IA en el dispositivo** está desactivada; consulta [](#translation-on-device-model).

#### Descargar un modelo {#descriptions-on-device-download}

1. Ve a **Servicios de IA** > **IA en el dispositivo**.
2. Elige **Modelo** y luego un modelo. La lista muestra el tamaño de cada modelo, la memoria que necesita y una nota breve, y marca los modelos que están **descargado** o son **experimental**. Solo enumera los modelos para los que el teléfono tiene memoria suficiente, y los que ya están descargados.
3. Elige **Descargar modelo**, que muestra el tamaño de la descarga. Con datos móviles, SandFly pregunta primero.
4. Cuando termine la descarga, activa **Usar IA en el dispositivo**.

**Gemma 4 E2B** es el modelo recomendado, y el predeterminado en los teléfonos con memoria suficiente para él. En los demás teléfonos, el predeterminado es el modelo más grande que entra. Es posible que los modelos experimentales no funcionen bien.

Los modelos que solo traducen, como **Hy-MT3 1.8B**, no están en esta lista. Elígelos en **Traducción** > **Servicio de traducción**. Consulta [](#translation-on-device-model).

**LFM3-VL 2B** reemplaza a **LFM2.5-VL 1.6B** y **LFM2.5-VL 3B**, que ya no están en la lista. Cuando uno de ellos es el modelo elegido, **Modelo** muestra **LFM3-VL 2B**, y el modelo LFM2.5-VL descargado describe las imágenes hasta que se descarga **LFM3-VL 2B**. Entonces SandFly elimina el modelo LFM2.5-VL. **LFM3-VL 2B** necesita unos 6 GB de memoria. En un teléfono con menos, un **LFM2.5-VL 1.6B** descargado sigue en uso hasta que lo eliminas en **Administrar modelos**; sin él, el predeterminado es el modelo más grande que entra, como **Qwen2-VL 2B** en un teléfono con 4 GB y **LLaVA-OneVision 0.5B** en un teléfono con 3 GB.

**LFM2.5-VL 450M** (0.4 GB) sigue en la lista como un modelo más pequeño junto a **LFM3-VL 2B**. Descargar **LFM3-VL 2B** no lo elimina.

Algunos modelos solo admiten algunos idiomas. Por ejemplo, los modelos **SmolVLM2** solo admiten inglés, y **LFM3-VL 2B** no admite neerlandés. Cuando el modelo no admite el idioma del teléfono y el idioma está descargado en **Traducción** > **Idiomas en el dispositivo**, SandFly traduce en el teléfono las preguntas al inglés y las respuestas al idioma del teléfono, para **Describir imagen**, **Describir la pantalla**, las preguntas y el Reconocimiento en vivo. Sin el idioma descargado, las preguntas y las respuestas van al modelo sin traducir. Consulta [](#translation-on-device).

Mientras se descarga el modelo, el elemento muestra cuánto avanzó y el tiempo restante, y SandFly anuncia cada cuarto de la descarga y "Se descargó el modelo" al final. Una notificación muestra el progreso. Presiona el elemento para detenerla; la descarga continúa donde se detuvo cuando la vuelves a iniciar. SandFly comprueba el archivo descargado y lo elimina si no coincide con el modelo.

Para usar un archivo que descargaste tú, elige **Usar un archivo de modelo del almacenamiento** y elige un archivo `.litertlm` de Gemma 4. SandFly dice "Se instaló el modelo" o que el archivo no es un modelo compatible.

#### Opciones de la IA en el dispositivo {#descriptions-on-device-settings}

- **Usar IA en el dispositivo** (desactivada de forma predeterminada): describe con el modelo del teléfono. Disponible cuando hay un modelo descargado.
- **Modelo**: el modelo que se usa.
- **Descargar modelo**: descarga el modelo elegido. Se muestra hasta que se descarga.
- **Administrar modelos**: enumera los modelos descargados y las descargas sin terminar, con el almacenamiento que usan. Elige uno y **Eliminar** para liberar su almacenamiento.
- **Usar un archivo de modelo del almacenamiento**: instala un archivo de modelo del almacenamiento.
- **Tiempo límite para respuestas**: cuánto espera SandFly una respuesta, de 1 a 10 minutos. El valor predeterminado es 3 minutos. **Describir la pantalla** tarda más que **Describir imagen**.
- **Descripciones de pantalla más breves** (desactivada de forma predeterminada): **Describir la pantalla** pide menos detalles, así que la respuesta llega antes.
- **Procesador**: **CPU**, **GPU** o **NPU**. Solo se muestra en los teléfonos en los que el modelo puede ejecutarse en la GPU o en la NPU. Con **NPU**, SandFly usa el modelo creado para esa NPU, y **Modelo** no se puede cambiar.

Mientras el modelo se carga y trabaja, SandFly reproduce un sonido que se repite. Puedes desactivar estos sonidos en **Sonido y vibración** > **Sonidos y vibraciones individuales**. Consulta [](#sound).

#### Memoria {#descriptions-on-device-memory}

El modelo se carga con la primera solicitud y se ejecuta en su propio proceso. Antes de cargar un modelo, SandFly comprueba que el teléfono tenga memoria libre suficiente y, si no la tiene, dice "No hay suficiente memoria libre" con el nombre del modelo. Si Android detiene el modelo por falta de memoria, SandFly lo dice. En los dos casos, cierra algunas apps o elige un modelo más pequeño.

**Ignorar los límites de memoria de la IA en el dispositivo**, en **Configuración para desarrolladores**, enumera todos los modelos, permite elegir cualquiera que esté descargado y lo carga sin comprobar la memoria libre.

### Opciones de los modelos {#descriptions-model-settings}

Estas dos opciones están en **Servicios de IA** y en **Escritura** > **Dictado**, y se aplican a los modelos de IA en el dispositivo y a los modelos de reconocimiento de voz del dictado:

- **Mantener cargados los modelos de reconocimiento**: cuánto tiempo se quedan los modelos en la memoria después de usarlos: **Descargar después del uso** (el valor predeterminado), **5 minutos**, **15 minutos**, **30 minutos** o **Hasta que SandFly se detenga**. El modelo de IA en el dispositivo siempre se queda cargado al menos 2 minutos después de una solicitud. Con **Hasta que SandFly se detenga**, el modelo de IA en el dispositivo se carga cuando se inicia SandFly.
- **Servidor de descarga de modelos**: **Hugging Face** (el valor predeterminado) o **hf-mirror.com**, para los lugares donde no se puede acceder a Hugging Face.

### Reconocimiento en vivo {#descriptions-live-recognition}

La pantalla **Reconocimiento en vivo** describe lo que ve la cámara trasera. Ábrela desde **Descripciones de imagen y pantalla** > **Reconocimiento en vivo**, o con el control de lectura o los comandos de **Reconocimiento en vivo**. No está disponible en dispositivos sin cámara, en relojes ni en televisores.

Cada modo se activa y se desactiva por separado, con una casilla en la pantalla:

- **Escenas**: describe lo que ve la cámara.
- **Texto**: lee el texto que hay en la imagen de la cámara. El texto se reconoce en el teléfono.
- **Señalar y leer**: lee el texto que está en la punta del dedo en la imagen de la cámara. Elige **Leer arriba de la punta del dedo** (el valor predeterminado) o **Leer debajo de la punta del dedo**.
- **Detección de personas**: describe a las personas que hay en la imagen de la cámara.
- **Detección de puertas**: describe las puertas que hay en la imagen de la cámara.
- **Preguntar**: responde una pregunta o una solicitud sobre cada imagen nueva de la cámara, como "¿Está encendida la luz?" o "Avísame cuando veas una señal de parada de autobús". Consulta [](#descriptions-live-recognition-ask).
- **Detección de colores**: nombra los colores del centro de la imagen de la cámara, como "azul oscuro", "gris claro" o "rojo y blanco", o dice "colores mezclados" cuando ningún color cubre lo suficiente. Un color se dice cuando cambia y se mantuvo más o menos medio segundo. Claro y oscuro dependen de la luz y de la exposición automática de la cámara. Los colores se reconocen en el teléfono.
- **Nivel de luz**: lee el nivel de luz del sensor de luz: **Oscuro**, **Luz tenue**, **Luz normal**, **Luz brillante** o **Luz muy brillante**. No usa la cámara.
- **Tono del nivel de luz**: reproduce un tono continuo cuya altura sube con el brillo de la imagen de la cámara trasera, desde 200 Hz en la oscuridad hasta 1600 Hz con luz del sol. El tono se reproduce con el volumen de los sonidos de SandFly y se detiene cuando se desactiva el modo o cuando sales de la pantalla.

La línea de estado dice **Cámara activada** o **Cámara desactivada**. SandFly pide el permiso de la cámara la primera vez que un modo lo necesita.

En los dispositivos con flash, después de los modos hay dos casillas. Consulta [](#descriptions-live-recognition-torch).

Las descripciones pueden ser incorrectas. No confíes en ellas para desplazarte con seguridad. Las personas y las puertas se describen solo a partir de la imagen, sin distancias.

#### Usar el Reconocimiento en vivo {#descriptions-live-recognition-use}

1. Elige el control de lectura **Reconocimiento en vivo**. Requiere Android 11 o versiones posteriores.
2. Desliza hacia arriba o hacia abajo para elegir un modo. SandFly dice el modo y si está activado.
3. Presiona dos veces para activar o desactivar el modo. Si la pantalla del Reconocimiento en vivo no está abierta, se abre.

Mientras la pantalla está abierta:

- Presionar con dos dedos: detiene la voz y lee el resultado siguiente.
- Frotar con dos dedos: desactiva todos los modos y cierra la pantalla.

Los resultados se leen con la voz de SandFly, también mientras se reproduce otro audio. Solo **Dictar pregunta** usa el micrófono. Salir de la pantalla, bloquear el teléfono, pausar SandFly o desactivar todos los modos apaga la cámara.

#### Linterna {#descriptions-live-recognition-torch}

La pantalla del Reconocimiento en vivo tiene dos casillas para la linterna de la cámara trasera. Solo están en los dispositivos con flash.

- **Linterna**: enciende o apaga la linterna mientras la cámara está activada. No se puede marcar mientras la cámara está desactivada. La linterna se queda como está hasta que se desactiva la cámara o hasta que se activa **Nivel de luz** o **Tono del nivel de luz**.
- **Encender la linterna con poca luz** (desactivada de forma predeterminada): mientras la cámara está activada, SandFly enciende la linterna cuando el sensor de luz mide menos de 10 lux, y la apaga cuando la medición llega a 50 lux. SandFly dice "Linterna, activada" o "Linterna, desactivada" cuando lo hace. Elegir **Linterna** a mano detiene esto hasta que se desactiva la cámara. La linterna no se enciende sola mientras **Nivel de luz** o **Tono del nivel de luz** está activado, ya que la luz de la linterna cambia lo que miden, y activar uno de ellos apaga la linterna.

La linterna se apaga con la cámara: cuando sales de la pantalla, se bloquea el teléfono, SandFly se pausa o se detiene, o se desactivan todos los modos que usan la cámara.

#### Preguntar {#descriptions-live-recognition-ask}

Mientras **Preguntar** está activado, la pantalla del Reconocimiento en vivo muestra un campo **Pregunta** debajo, con dos botones:

- **Establecer pregunta**: convierte el texto del campo en la pregunta. **Listo** en el teclado hace lo mismo.
- **Dictar pregunta**: graba la pregunta con el dictado de SandFly, que se detiene después de una pausa en la voz, y la establece. **Detener dictado** detiene la grabación. La primera vez, SandFly pide el permiso del micrófono.

La pregunta se envía con cada imagen de la cámara, con la misma frecuencia que **Escenas**, y se lee la respuesta. La misma respuesta no se vuelve a leer durante 30 segundos, y no se lee nada cuando la imagen no responde la pregunta. Los resultados no se leen mientras se graba la pregunta. Una pregunta nueva se aplica enseguida y se mantiene hasta que se cambia, también después de cerrar la pantalla. Vaciar el campo y elegir **Establecer pregunta** quita la pregunta.

Cuando se activa **Preguntar**, SandFly dice la pregunta, o **No hay ninguna pregunta establecida**. Sin pregunta, **Preguntar** no envía nada.

#### Qué describe la imagen de la cámara {#descriptions-live-recognition-ai}

**Escenas**, **Señalar y leer**, **Detección de personas**, **Detección de puertas** y **Preguntar** usan lo mismo que **Describir imagen**:

- Con **Usar IA en el dispositivo** activada, el modelo del teléfono. Nada sale del teléfono.
- Si no, el servicio de IA en uso, como SandFly Pro o Claude, que recibe una imagen de la cámara cada pocos segundos.
- Con Gemini como servicio de IA, la API de Gemini Live, que recibe una imagen de la cámara cada pocos segundos. SandFly lee el texto de la respuesta.

Antes de que la primera imagen de la cámara vaya a un servicio, SandFly muestra el diálogo **¿Enviar imágenes de la cámara a Gemini?**, o en los demás servicios, **¿Enviar imágenes de la cámara a** y la dirección del servicio, como api.anthropic.com. Elige **Enviar imágenes**. Una clave de API rechazada, un límite de uso agotado o fallas repetidas desactivan los modos que usan IA, y SandFly lo dice.

### Mensajes de error {#descriptions-errors}

Cuando falla una descripción o una respuesta, SandFly dice qué falló, por ejemplo:

- El servicio no aceptó la clave de API. Comprueba la clave en **Servicios de IA**.
- Se alcanzó el límite de uso del servicio o de la clave de API.
- El servicio está ocupado o tardó demasiado en responder.
- No hay conexión a Internet.
- "No hay ningún servicio de IA en uso. Configura uno o elígelo en la configuración de Servicios de IA."

En los demás errores, SandFly dice el código de error y la primera oración del mensaje del servicio, en inglés.
