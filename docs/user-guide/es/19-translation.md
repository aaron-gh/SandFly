## Traducción {#translation}

SandFly puede traducir lo último que dijo, el texto de un campo de texto y, con la traducción automática, toda la voz y las notificaciones en otros idiomas. Las traducciones se hacen en el teléfono o con un servicio de traducción o de IA que tú eliges. La configuración está en **Traducción**.

### Traducir la última frase dicha {#translation-last-phrase}

**Traducir la última frase dicha** traduce lo último que dijo SandFly y lee la traducción. Con el foco en un campo de texto, traduce el texto del campo, excepto en los campos de contraseña.

El comando está en la categoría **Lectura** de **Comandos** y no tiene gesto predeterminado. Asígnale un gesto o una tecla ahí. Consulta [](#commands).

1. Mueve el foco a un elemento o deja que SandFly lea algo.
2. Ejecuta **Traducir la última frase dicha**.

SandFly lee la traducción. Si el texto ya está en el idioma de destino, SandFly dice "Ya está en" y el idioma. Con **En el dispositivo (ML Kit)** y **Detectar idioma**, el texto con letras de dos sistemas de escritura, como un texto en inglés con su función dicha en árabe, se traduce desde el idioma del sistema de escritura que tiene la mayoría de las letras. Si no hay nada que traducir, SandFly dice "Nada que traducir".

Si vuelves a ejecutar el comando enseguida, SandFly traduce otra vez el mismo texto original, no la traducción, así que se aplica un idioma que hayas cambiado entretanto. Una traducción se guarda hasta que cambian el texto o la configuración, así que ejecutar el comando de nuevo no vuelve a enviar el texto al servicio.

La traducción se agrega al historial de voz, así que los comandos que repiten, deletrean y copian la última frase dicha funcionan con ella. El texto de más de 5000 caracteres se corta.

### Traducir el texto que escribes {#translation-text-field}

**Traducir campo de texto** reemplaza el texto del campo de texto enfocado por su traducción, hecha por el servicio de traducción. Si hay texto seleccionado, solo se traduce la selección. El comando no está disponible en los campos de contraseña.

El comando está en la categoría **Edición de texto** de **Comandos** y no tiene gesto predeterminado.

1. Escribe texto en un campo de texto. Para traducir solo una parte, selecciónala.
2. Ejecuta **Traducir campo de texto**.
3. Elige el idioma de la lista. Los idiomas elegidos antes aparecen primero.

SandFly lee la traducción. Para dejar el texto como estaba, vuelve a ejecutar el comando antes de cambiar el texto o seleccionar una parte.

Para usar siempre el mismo idioma, elígelo en **Traducción** > **Traducir campos de texto a**. El valor predeterminado es **Preguntar siempre**. El idioma del texto se detecta; **Traducir de** y **Traducir a** no se aplican.

El texto de más de 5000 caracteres no se traduce; en ese caso, selecciona una parte. Si el texto cambia mientras se traduce, no se reemplaza.

### Elegir el servicio de traducción {#translation-service}

1. Ve a **Traducción** > **Servicio de traducción**.
2. Elige qué traduce.

La lista tiene, en este orden:

- **En el dispositivo (ML Kit)**: traduce en el teléfono con idiomas descargados. Es el valor predeterminado en los teléfonos. No está en los relojes. Consulta [](#translation-on-device).
- Los modelos que solo traducen, como **Hy-MT3 1.8B**, con su tamaño y la memoria que necesitan. Consulta [](#translation-on-device-model).
- Los modelos descargados de IA en el dispositivo, como **Gemma 4 E2B**. Consulta [](#translation-on-device-model).
- **Igual que en «Servicios de IA»**: lo que usa **Servicios de IA**: el modelo de IA en el dispositivo mientras **Usar IA en el dispositivo** está activado y, si no, el servicio de IA en uso, como SandFly Pro, Gemini o Claude. Es el valor predeterminado en los relojes. Consulta [](#descriptions-ai-services).
- Los servicios de IA configurados, como **Gemini** o **Claude**. Después de un servicio, elige su modelo: **Modelo de la configuración de** _servicio_, un modelo de la lista del servicio o **Ingresa un nombre de modelo**. SandFly Pro no permite elegir el modelo. El servicio traduce también mientras **Usar IA en el dispositivo** está activado.
- **Google Cloud Translation**, **DeepL** y **Microsoft Translator**: necesitan tu clave de API del servicio.
- **LibreTranslate**: necesita la dirección de un servidor de LibreTranslate, como `https://libretranslate.com` o tu propio servidor, y una clave de API si el servidor la pide.

**Servicio de traducción** muestra qué traduce, con el modelo del servicio de IA cuando se eligió uno. Cuando eliges un servicio que necesita una clave de API o una dirección, SandFly la pide en ese momento. La configuración del servicio queda entonces en una categoría propia de la pantalla **Traducción**, como **Configuración de DeepL**:

- El elemento de la clave de API, como **Clave API de DeepL**: pega la clave y elige **Guardar**. **Obtener una clave** abre el sitio web del servicio, donde creas una clave. Para quitar la clave, borra el campo y elige **Guardar**.
- **Dirección**, para LibreTranslate: la dirección del servidor. Debe empezar con `https://`.
- **Región**, para Microsoft Translator: la región de Azure de tu recurso de Translator, como `westeurope`. Déjala vacía para un recurso global (**Global**).

Un servicio que no está listo muestra "sin configurar" después de su nombre. Un servicio de IA que ya no está configurado muestra "sin configurar", y se usa el servicio de **Servicios de IA**. El texto que traduces se envía al servicio, excepto con **En el dispositivo (ML Kit)**, con un modelo en el dispositivo o con **Igual que en «Servicios de IA»** mientras la IA en el dispositivo está activada. Las claves de API se quedan en el teléfono: la configuración exportada no las incluye.

### Modelos de IA en el dispositivo para traducir {#translation-on-device-model}

Un modelo elegido en **Servicio de traducción** traduce en el teléfono, con **Usar IA en el dispositivo** activado o desactivado, y no necesita ningún otro modelo de IA en el dispositivo. No se usa para **Describir imagen** ni para otras solicitudes, a menos que también sea el modelo de IA en el dispositivo.

Se muestran los modelos descargados de IA en el dispositivo. Descárgalos en **Servicios de IA** > **IA en el dispositivo**. Consulta [](#descriptions-on-device-download). Si se elimina el modelo elegido, **Servicio de traducción** pasa a **Igual que en «Servicios de IA»**.

**Hy-MT3 1.8B** (1.8 GB, experimental) es un modelo de traducción de Tencent para unos 100 idiomas. Necesita unos 4 GB de memoria y aparece en la lista si el teléfono tiene memoria suficiente o si ya está descargado. Si lo eliges y no está descargado, SandFly lo descarga; con datos móviles, SandFly pregunta primero. **Servicio de traducción** muestra el progreso de la descarga, y las traducciones usan **Igual que en «Servicios de IA»** hasta que termina. Elimínalo en **Servicios de IA** > **IA en el dispositivo** > **Administrar modelos**.

A **Hy-MT3 1.8B** solo se le indica el idioma de destino. Cuando **Traducir de** es **Detectar idioma** y **Traducir texto ya en el idioma de destino a** tiene un idioma, SandFly identifica el idioma del texto en el teléfono, igual que con **En el dispositivo (ML Kit)**, y traduce a ese idioma el texto que ya está en el idioma de destino. El texto de más de 1500 caracteres se corta a sus primeros 1500 caracteres.

Solo se carga un modelo de IA en el dispositivo a la vez. Si el modelo para traducir es distinto del modelo de IA en el dispositivo, una traducción descarga de la memoria el modelo de IA en el dispositivo y carga el modelo para traducir, y la siguiente solicitud al modelo de IA en el dispositivo, como **Describir imagen**, vuelve a descargarlo de la memoria. El modelo cargado se queda en memoria según **Mantener cargados los modelos de reconocimiento**. Consulta [](#descriptions-model-settings).

### Elegir los idiomas {#translation-languages}

- **Traducir de**: **Detectar idioma** (predeterminado) o un idioma.
- **Traducir a**: **Idioma del dispositivo** (predeterminado) o un idioma.
- **Traducir texto ya en el idioma de destino a**: un segundo idioma para el texto que ya está en el idioma de destino, o **No traducir** (predeterminado). Por ejemplo, una persona que habla inglés y lee alemán e inglés puede elegir alemán aquí. Solo aparece mientras **Traducir de** es **Detectar idioma**.
- **Intercambiar idiomas**: intercambia los idiomas de **Traducir de** y **Traducir a**, y SandFly dice el par nuevo. Solo aparece mientras **Traducir de** es un idioma.

Con **En el dispositivo (ML Kit)**, las listas muestran los idiomas que admite la traducción en el dispositivo. La detección del idioma se hace en el teléfono. El baskir aparece solo con **Google Cloud Translation**, **Microsoft Translator** y un **Servicio de IA** que no sea un modelo del teléfono. La primera vez, SandFly puede decir "La detección de idioma se está descargando. Vuelve a intentarlo en un momento."

### Idiomas en el dispositivo {#translation-on-device}

Con **En el dispositivo (ML Kit)** como servicio de traducción o como servicio de traducción automática, la categoría **Configuración de En el dispositivo (ML Kit)** tiene estos elementos:

- **Idiomas en el dispositivo**: muestra los idiomas y cuáles están descargados. Elige un idioma que no esté descargado para descargarlo, unos 30 MB, o uno descargado para eliminarlo.
- **Descargar todos los idiomas**: descarga todos los idiomas que no están descargados, de a uno, después de un cuadro de diálogo con su cantidad y tamaño. Durante la descarga, el elemento muestra cuántos se completaron, y SandFly anuncia cada cuarto del total mientras la pantalla **Traducción** está abierta. Las descargas siguen aunque salgas de la pantalla. Vuelve a elegir el elemento para detenerlas.
- **Descargar idiomas solo con Wi-Fi** (desactivado de forma predeterminada): los idiomas se descargan solo con Wi-Fi.

Un idioma que se necesita y no está descargado se descarga la primera vez que hace falta, junto con el inglés, a través del cual se traducen los demás pares de idiomas. SandFly dice qué idiomas se están descargando.

### Traducción automática {#translation-automatic}

La categoría **Traducción automática** tiene estas opciones:

- **Traducción automática** (desactivada de forma predeterminada): la voz en un idioma distinto de **Traducir a** se traduce antes de que SandFly la lea, incluidas las notificaciones.
- **Traducir notificaciones** (desactivada de forma predeterminada): traduce solo las notificaciones, mientras **Traducción automática** está desactivada.
- **Servicio de traducción automática**: **En el dispositivo (ML Kit)**, **Google Cloud Translation**, **DeepL**, **Microsoft Translator** o **LibreTranslate**. No se ofrecen modelos ni servicios de IA. El valor predeterminado es el servicio de traducción, o **En el dispositivo (ML Kit)** si el servicio de traducción es un modelo o servicio de IA.
- **Idiomas sin traducir**: idiomas que SandFly lee tal como están, como los idiomas que entiendes. Ninguno de forma predeterminada.

Las dos últimas opciones están disponibles mientras **Traducción automática** o **Traducir notificaciones** está activada.

Para activar y desactivar la traducción automática sin abrir la configuración, usa el control de lectura **Traducción automática**. Está desactivado de forma predeterminada; actívalo en **Controles de lectura**. El comando **Traducción automática**, en la categoría **Lectura** de **Comandos**, hace lo mismo; no tiene gesto predeterminado. Consulta [](#commands).

#### Cómo funciona la traducción automática {#translation-automatic-details}

SandFly identifica en el teléfono el idioma de cada enunciado. El texto que está en el idioma de destino, en uno de los **Idiomas sin traducir** o, cuando **Traducir de** es un idioma, en cualquier otro idioma, se lee tal como está y no se envía a ningún servicio. No se revisa el texto de menos de tres letras ni el texto marcado con un idioma que no se traduce, como las teclas del teclado y las letras fonéticas.

Los sonidos y las vibraciones de un enunciado se reproducen enseguida, y las palabras siguen cuando la traducción está lista. Una traducción que tarda más de 3 segundos, o que falla, se reemplaza por el texto original. SandFly guarda las traducciones recientes, así que volver a un elemento no lo traduce de nuevo.

Con **En el dispositivo (ML Kit)**, un idioma que no está descargado empieza a descargarse cuando SandFly está seguro de cuál es. Mientras se descarga, la voz se lee sin traducir y, cuando termina la descarga, SandFly vuelve a leer traducido el elemento en el que estás, a menos que te hayas movido. Una notificación espera la descarga hasta 30 segundos.

Las notificaciones se traducen antes de entrar en la cola, así que conservan su lugar. Una notificación leída con un perfil de voz conserva la voz de ese perfil. Las notificaciones privadas no se traducen, así que su texto nunca se envía a un servicio. Consulta [](#notifications).

### Cómo se leen las traducciones {#translation-speech}

La categoría **Voz** tiene estas opciones:

- **Usar una voz del idioma de destino** (activada de forma predeterminada): la traducción se marca con su idioma, así que SandFly cambia la voz como con cualquier otro texto en ese idioma, según la configuración de idiomas de **Voz**. Consulta [](#speech).
- **Decir el idioma original** (desactivada de forma predeterminada): SandFly dice el idioma del texto original antes de la traducción, por ejemplo, "Del alemán:".
- **Copiar traducciones en el portapapeles** (desactivada de forma predeterminada): cada traducción se copia en el portapapeles.

### Mensajes de error de traducción {#translation-errors}

Cuando una traducción falla, SandFly dice por qué, por ejemplo:

- Falta la clave de API o la dirección de LibreTranslate: "Ingresa la clave de API de DeepL en la configuración de Traducción."
- El servicio no aceptó la clave de API o se alcanzó su límite de uso.
- No se puede conectar con el servicio.
- El servicio no traduce el idioma.
- "Idioma no detectado".
- Los idiomas para la traducción en el dispositivo todavía se están descargando o no se pudieron descargar.

Para otros errores, SandFly dice que el servicio no pudo traducir el texto, junto con el mensaje del servicio.
