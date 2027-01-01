## Escribir y editar texto {#typing}

SandFly lee el teclado en pantalla mientras lo exploras, escribe la tecla que está bajo tu dedo y lee lo que escribes. También puedes dictar texto, escribirlo a mano en la pantalla o escribir en braille. Este capítulo describe la configuración de **Escritura**, la escritura en el teclado en pantalla, el movimiento del cursor, la selección y copia de texto, el historial del portapapeles, la edición por partes, el dictado y el teclado de escritura a mano.

El teclado braille se describe en [](#braille), y los teclados físicos y el método de entrada del teclado SandFly, en [](#keyboards).

### Configuración de escritura {#typing-settings}

Para abrir la configuración de escritura, ve a **Escritura** en la configuración de SandFly. La pantalla tiene:

- **Eco de teclado**: lo que SandFly lee mientras escribes con cada tipo de teclado. Consulta [](#typing-keyboard-echo).
- **Doble toque mueve el cursor al principio o al final**. Consulta [](#typing-double-tap-cursor).
- **Teclado en pantalla**: **Método de escritura** (con **Escritura en el teclado de PIN**), **Métodos de escritura para alternar**, **Deslizar de tecla en tecla con todos los métodos de escritura**, **Retraso en la acción de mantener presionado al escribir**, **Mantener las teclas presionadas después del retraso de mantener presionado**, **Retraso del foco de escritura**, **Anunciar las teclas del teclado más rápido**, **Sonidos al escribir** y **Decir las teclas de contraseñas sin auriculares**. Consulta [](#typing-on-screen-keyboard).
- **Teclado físico**: solo se muestra mientras hay un teclado físico conectado. Consulta [](#typing-physical-keyboard).
- **Ortografía**: **Corrector ortográfico**, **Idioma del corrector ortográfico** y **Descargar diccionario** o **Eliminar diccionario**. Consulta [](#keyboards-word-suggestions).
- **Otras formas de escribir**: **Dictado**, **Teclado de escritura a mano**, **Espera tras escribir** y **Gestos del teclado de escritura a mano**. Consulta [](#typing-dictation) y [](#typing-handwriting).

### Escribir en el teclado en pantalla {#typing-on-screen-keyboard}

Toca el teclado y desliza el dedo sobre las teclas. SandFly lee cada tecla que está bajo tu dedo. La forma en que se escribe una tecla depende del método de escritura.

#### Elegir un método de escritura {#typing-method}

1. Ve a **Escritura** > **Método de escritura**.
2. Elige uno de los métodos:
   - **Mantener presionada una tecla y presionar dos veces**: levanta el dedo y luego presiona dos veces en cualquier lugar para escribir la última tecla que leyó SandFly.
   - **Mantener presionada una letra y levantar el dedo. Presionar dos veces para ver otras teclas.**: al levantar el dedo se escribe una tecla de letra. Las demás teclas, como Borrar o Intro, necesitan presionar dos veces. Esta es la opción predeterminada.
   - **Mantener presionada una tecla y levantar el dedo**: al levantar el dedo se escribe cualquier tecla. Este método tiene el menor retraso.
   - **Mantener presionada una tecla y levantar el dedo. Presionar dos veces para Intro, Listo o Enviar.**: al levantar el dedo se escribe cualquier tecla, salvo la que envía o confirma, como Intro, Listo, Enviar, Buscar o Ir, que necesita presionar dos veces. SandFly reconoce esta tecla en Gboard. En otros teclados, todas las teclas se escriben al levantar el dedo.
   - **Presionar una tecla para escribirla o mantener presionada una tecla y levantar el dedo**: un toque rápido en una tecla la escribe de inmediato, así que las letras dobles rápidas se escriben dos veces. Mantener un dedo en el teclado explora las teclas, y al levantarlo se escribe la tecla que está bajo el dedo. Este método está disponible en Android 13 y versiones posteriores.
   - **Presionar una tecla o levantar el dedo sobre ella para escribirla, sin gestos en el teclado**: un toque que empieza en el teclado nunca es un gesto, así que SandFly lee la tecla que está bajo tu dedo en cuanto toca la pantalla, sin esperar el **Retraso del foco de escritura**. Al levantar el dedo se escribe la tecla, así que un toque también la escribe. El toque dividido sigue escribiendo. Los deslizamientos y los toques dobles que empiezan en el teclado no hacen nada. Este método está disponible en Android 13 y versiones posteriores.
   - **Presionar una tecla o levantar el dedo sobre ella para escribirla, sin la exploración táctil en el teclado**: el teclado recibe los toques directamente, como con SandFly desactivado. Un toque en una tecla la escribe, y también levantar el dedo sobre una tecla después de deslizarlo hasta ella. Las teclas que están bajo tu dedo no se leen; los caracteres escritos se leen según **Escritura** > **Eco de teclado**, y **Escritura** > **Sonidos al escribir** reproduce un sonido por cada uno (consulta [](#typing-sounds)). Los gestos y la exploración táctil funcionan en el resto de la pantalla. Los teclados de SandFly mantienen la exploración táctil. Este método está disponible en Android 11 y versiones posteriores.

Con cualquier método también puedes usar el toque dividido: mantén un dedo en una tecla y toca la pantalla con otro dedo para escribirla.

**Escritura** > **Método de escritura** > **Escritura en el teclado de PIN** define cómo se escriben las teclas de un teclado de PIN que no forma parte del teclado, como el de la pantalla de bloqueo:

- **Igual que en el teclado**: al levantar el dedo se escribe una tecla, salvo con el método de escritura **Mantener presionada una tecla y presionar dos veces**, en el que una tecla necesita presionar dos veces. Esta es la opción predeterminada.
- **Levantar para escribir**: al levantar el dedo se escribe una tecla, sea cual sea el método de escritura.
- **Presionar dos veces**: una tecla necesita presionar dos veces, sea cual sea el método de escritura.

Algunos teclados basados en versiones anteriores del teclado de código abierto de Android, como HeliBoard y OpenBoard, escriben por su cuenta la tecla que está bajo tu dedo al levantarlo, sea cual sea el método de escritura. Con estos teclados, SandFly no vuelve a escribir la tecla al levantar el dedo.

En Android 13 y versiones posteriores, elegir **Mantener presionada una tecla y levantar el dedo**, **Mantener presionada una tecla y levantar el dedo. Presionar dos veces para Intro, Listo o Enviar.** o **Presionar una tecla para escribirla o mantener presionada una tecla y levantar el dedo** establece el **Retraso del foco de escritura** en 0.15 segundos. Consulta [](#typing-focus-delay).

#### Cambiar de método de escritura {#typing-method-switch}

**Escritura** > **Métodos de escritura para alternar** elige los métodos de escritura que ofrecen el comando **Menú de métodos de escritura** y el control de lectura **Método de escritura**, en el orden de **Escritura** > **Método de escritura**. Todos los métodos están incluidos de forma predeterminada.

- **Menú de métodos de escritura**, en el grupo **Edición de texto** de **Comandos**, abre un menú con estos métodos, con ", en uso" después del método en uso. Elegir uno establece **Escritura** > **Método de escritura**, y SandFly dice su nombre. No tiene gesto hasta que le asignes uno.
- El control de lectura **Método de escritura**, desactivado de forma predeterminada, establece el método siguiente o el anterior de estos métodos con un deslizamiento hacia arriba o hacia abajo, y SandFly dice su nombre. Con menos de dos métodos, SandFly dice "Solo hay un método de escritura para alternar" o "No hay métodos de escritura para alternar" y la opción no cambia. Agrégalo en **Controles de lectura**; consulta [](#commands). Los comandos **Método de escritura: valor siguiente** y **Método de escritura: valor anterior**, en **Valores de configuración**, hacen lo mismo sin seleccionar el control de lectura.

#### Mantener presionada una tecla {#typing-touch-and-hold}

**Escritura** > **Retraso en la acción de mantener presionado al escribir** define cuánto tiempo mantienes el dedo en una tecla antes de que SandFly la mantenga presionada, por ejemplo para abrir los caracteres alternativos de una tecla. Las opciones son **Desactivado** y 0.5, 1, 2, 3 y 5 segundos; el valor predeterminado es 3 segundos. Con **Desactivado**, una tecla mantenida nunca se mantiene presionada, y al levantar el dedo se escribe. La opción no está disponible con el método de escritura **Mantener presionada una tecla y presionar dos veces**.

Con **Escritura** > **Mantener las teclas presionadas después del retraso de mantener presionado** activado, SandFly presiona la tecla al final del retraso y pasa el resto del toque al teclado, como lo hace presionar dos veces y mantener presionado. El teclado maneja entonces el toque como una presión prolongada propia, como una tecla Borrar que se repite mientras la mantienes presionada. Esto se aplica con los métodos de levantar para escribir, en todos los teclados salvo Gboard y Pixelboard: en ellos, las teclas se mantienen presionadas, lo que abre la ventana emergente de caracteres alternativos. No tiene efecto mientras **Retraso en la acción de mantener presionado al escribir** está en **Desactivado**. Está desactivada de forma predeterminada.

#### Caracteres alternativos en Gboard {#typing-gboard-alternatives}

Cuando mantienes presionada una tecla en Gboard, SandFly la mantiene presionada después del retraso de mantener presionado, y Gboard abre una ventana emergente de caracteres alternativos. SandFly lee el carácter seleccionado, como "Coma", en cuanto se abre la ventana emergente. Desliza el dedo hacia los demás caracteres para escucharlos, y levántalo para escribir el que tienes debajo.

Gboard 18.8 y versiones posteriores reciben los toques a través de la exploración táctil de Android, como los demás teclados. Con versiones anteriores de Gboard, y de Pixelboard, que se basa en Gboard, SandFly explora por su cuenta los toques en el teclado en Android 11 y versiones posteriores. Mientras está abierta la ventana emergente de estas versiones, tu dedo selecciona uno de sus caracteres esté donde esté, el más cercano cuando el dedo está fuera de la ventana emergente, y al levantarlo se escribe ese carácter y se cierra la ventana. Cuando tu dedo sale del teclado sin ninguna ventana emergente abierta, la exploración táctil se encarga del resto de la pantalla, y levantar el dedo ahí no escribe nada. Esto no se aplica con el método de escritura **Mantener presionada una tecla y presionar dos veces**.

#### Vibración de las teclas de Gboard {#typing-gboard-vibration}

Gboard 18.8 y versiones posteriores reproducen la respuesta de las teclas que se configure en Gboard, como **Vibrar al presionar las teclas**.

Las versiones de Gboard y Pixelboard anteriores a la 18.8 solo reproducen la respuesta de las teclas cuando una tecla recibe eventos de desplazamiento del puntero (hover), que no envía un toque que SandFly explora por su cuenta. Cuando Shizuku o root están configurados para SandFly, SandFly envía estos eventos al teclado, para que reproduzca la respuesta definida en su propia configuración. Sin Shizuku ni root, estas versiones no reproducen ninguna respuesta de las teclas mientras SandFly explora el teclado. No hay ninguna opción para esto. Para configurar Shizuku o root, consulta [](#updates).

#### Cambiar el retraso del foco de escritura {#typing-focus-delay}

**Escritura** > **Retraso del foco de escritura** define qué tan pronto SandFly lee una tecla después de que tocas el teclado: **Sin retraso (0.01 segundos)**, 0.025, 0.05, 0.1, 0.15, 0.2, 0.25 o 0.3 segundos. El valor predeterminado es 0.3 segundos. Un retraso más corto lee las teclas antes. Mientras una tecla tiene el foco, un deslizamiento que empieza a moverse después del retraso es exploración táctil, así que los retrasos más cortos son para escribir sin deslizamientos. La opción está disponible en Android 13 y versiones posteriores.

También puedes cambiar el retraso mientras escribes con el control de lectura **Retraso del foco de escritura**, en el grupo **Tocar** de **Controles de lectura**. Consulta [](#commands).

#### Anunciar las teclas del teclado más rápido {#typing-faster-keys}

**Escritura** > **Anunciar las teclas del teclado más rápido** prepara por adelantado la voz de las teclas del teclado, para reducir el retraso antes de que se lea una tecla. Está desactivada de forma predeterminada y solo está disponible cuando Google Text-to-Speech es el motor de voz.

#### Sonidos al escribir {#typing-sounds}

Con **Escritura** > **Sonidos al escribir** activado, SandFly reproduce un sonido por cada carácter que escribes o borras mientras se muestra un teclado en pantalla, con todos los métodos de escritura: los sonidos de escritura del teclado braille para un carácter, un espacio, una línea nueva y un carácter borrado. Es útil con **Presionar una tecla o levantar el dedo sobre ella para escribirla, sin la exploración táctil en el teclado**, donde SandFly no lee las teclas que están bajo tu dedo. Una palabra que reemplaza el teclado, como una corrección o una sugerencia, no reproduce ningún sonido. Los sonidos se reproducen mientras la respuesta de sonido está activada, con el volumen de los sonidos de SandFly, y un tema de sonido puede reemplazarlos. Un sonido que el tema le da a **Carácter escrito** o a otro sonido de escritura de **Sonidos para más eventos** se reproduce en su lugar (consulta [](#sound-themes-event-sounds)). El teclado braille tiene su propia opción **Sonidos al escribir**. Está desactivada de forma predeterminada. No está en los relojes.

#### Decir las teclas de contraseñas sin auriculares {#typing-password-keys}

En un campo de contraseña, el teclado AOSP y otros teclados basados en él nombran todas las teclas "Punto" mientras no hay auriculares conectados, así que SandFly dice "Punto" por cada tecla que exploras. **Escritura** > **Decir las teclas de contraseñas sin auriculares** activa la opción de Android que hace que estos teclados nombren las teclas, como lo hacen con auriculares, también por el altavoz del teléfono. Al desactivarla, la opción de Android vuelve a desactivarse. Los teclados que no leen la opción de Android no se ven afectados. Está desactivada de forma predeterminada.

La opción necesita el permiso para cambiar la configuración segura. Con Shizuku en ejecución, activar el interruptor concede el permiso. Sin Shizuku, el interruptor no está disponible, y su descripción tiene el comando adb que concede el permiso. Consulta [](#updates-adb).

#### Deslizamientos y el teclado {#typing-swipes-keyboard}

Los deslizamientos desde una app, la barra de estado o la barra de navegación nunca mueven el foco al teclado. Con cualquier método de escritura salvo **Mantener presionada una tecla y presionar dos veces**, un deslizamiento mientras el foco está en una tecla continúa en la app, desde el campo de texto en el que escribes. Con el método de presionar dos veces, los deslizamientos recorren las teclas. Con **Escritura** > **Deslizar de tecla en tecla con todos los métodos de escritura** activado, los deslizamientos recorren las teclas con todos los métodos de escritura. Está desactivado de forma predeterminada. Los deslizamientos desde dentro del teclado pueden seguir saliendo de él. Un deslizamiento desde un elemento de una lista del teclado, como una sugerencia de palabra o un emoji, recorre la lista con todos los métodos de escritura.

### Eco de teclado {#typing-keyboard-echo}

El eco de teclado define lo que SandFly lee mientras escribes. Cada tipo de teclado tiene su propia opción.

1. Ve a **Escritura** > **Eco de teclado**.
2. Elige un teclado: **Teclado en pantalla**, **Teclado físico**, **Teclado braille**, **Pantalla braille** o **Teclado de escritura a mano**.
3. Elige **Ninguno**, **Caracteres**, **Palabras** o **Caracteres y palabras**. El valor predeterminado de cada uno es **Caracteres y palabras**.

El eco de palabras lee la palabra completa tal como está en el campo, hasta el último espacio. Las palabras con apóstrofos o guiones, como "don't", son una sola palabra, y una dirección web o de correo electrónico es una sola palabra. Cuando un teclado agrega a la vez una palabra, su puntuación y un espacio, como hace el teclado braille en braille contraído, SandFly lee la palabra.

Cada opción de eco también es un control de lectura, un elemento del menú de SandFly y un comando del grupo de comandos **Voz**: **Eco del teclado en pantalla**, **Eco del teclado físico**, **Eco del teclado braille**, **Eco de la pantalla braille** y **Eco del teclado de escritura a mano**. Los controles de lectura y los elementos del menú están desactivados de forma predeterminada. Para agregarlos, ve a **Controles de lectura** o **Menú de SandFly** y actívalos en el grupo **Eco de teclado**. Consulta [](#commands).

La combinación de teclas **Cambiar el eco de teclado** cambia **Teclado físico** a la opción siguiente. Consulta [](#appendix-keyboard-shortcuts).

**Voz** > **Voz para el eco del teclado** define el perfil de voz que usa el eco de teclado. Consulta [](#speech-keyboard-echo).

### Mover el cursor {#typing-move-cursor}

Cuando el foco está en un campo de texto, los controles de lectura **Caracteres**, **Palabras**, **Líneas**, **Oraciones** y **Párrafos** mueven el cursor por el texto, y SandFly lee el texto por el que pasa. Con los gestos predeterminados:

1. Desliza hacia arriba y luego hacia abajo, o hacia abajo y luego hacia arriba, para elegir un control de lectura. También puedes deslizar con tres dedos hacia arriba o hacia abajo.
2. Desliza hacia abajo para mover el cursor hacia adelante, o hacia arriba para moverlo hacia atrás.

Los comandos **Inicio del texto** y **Final del texto** del grupo **Navegación por texto** de **Comandos** mueven el cursor al inicio o al final del texto. **Mover el cursor al principio** y **Mover el cursor al final** de las acciones de un campo de texto hacen lo mismo. Consulta [](#typing-editing-actions).

Para ver los gestos predeterminados, consulta [](#appendix-gestures). Para los controles de lectura, consulta [](#commands).

#### Presionar dos veces para mover el cursor al inicio o al final {#typing-double-tap-cursor}

Con **Escritura** > **Doble toque mueve el cursor al principio o al final** activado, presionar dos veces en el campo de texto en el que escribes mueve el cursor:

- Cuando el cursor no está al inicio, presionar dos veces lo mueve al inicio del texto, y SandFly anuncia "Principio del campo".
- Cuando el cursor está al inicio, presionar dos veces lo mueve al final, y SandFly anuncia "Final del campo".

El comando **Activar** hace lo mismo cuando se ejecuta desde otro gesto, una combinación de teclas, un comando por voz, una pantalla braille o un script.

Con el control de lectura **Acciones** seleccionado, esto funciona mientras la acción elegida es **Activar**; si hay otra acción elegida, se ejecuta esa.

En cualquier otro control, o en un campo de texto sin foco de entrada y sin teclado en pantalla, presionar dos veces activa el elemento como siempre. La opción está desactivada de forma predeterminada y está disponible en Android 13 y versiones posteriores.

### Seleccionar, copiar, cortar y pegar {#typing-select-copy-paste}

#### Seleccionar texto {#typing-select-text}

1. Mueve el cursor adonde empieza la selección.
2. Ejecuta **Iniciar o finalizar el modo de selección**. SandFly anuncia "Se activó el modo de selección".
3. Mueve el cursor con un control de lectura, como **Caracteres** o **Palabras**. Se selecciona el texto por el que pasa el cursor.
4. Vuelve a ejecutar **Iniciar o finalizar el modo de selección** para finalizar el modo de selección.

En el mapa de teclas de NVDA, **Iniciar o finalizar el modo de selección** es tecla SandFly + F9. En el mapa de teclas de SandFly, es tecla SandFly + Mayúsculas + S.

**Seleccionar todo** selecciona todo el texto del campo, y **Borrar selección** quita la selección.

**Inicio del texto** y **Final del texto** también van al inicio o al final del texto de un elemento enfocado que no es un campo de texto, como un mensaje, o si no, del campo de texto con el foco de entrada o del primero de la pantalla. En el modo de selección, seleccionan el texto hasta ahí.

El modo de selección también funciona en texto que no está en un campo de texto, como un mensaje o una página web, y entre elementos. SandFly mantiene esta selección por su cuenta: solo se selecciona el texto por el que pasa el cursor, y al ir a otro elemento empieza otro intervalo ahí. **Copiar** copia entonces todos los intervalos, uno por línea.

#### Copiar, cortar y pegar {#typing-copy-cut-paste}

- **Copiar** copia el texto seleccionado, o el texto del elemento enfocado.
- **Agregar al portapapeles** agrega el texto seleccionado, o el texto del elemento enfocado, al final del texto del portapapeles, en una línea nueva.
- **Cortar** corta el texto seleccionado en un campo de texto.
- **Pegar** pega el portapapeles en el campo de texto, en la posición del cursor.

De forma predeterminada, presionar dos veces con tres dedos y mantener presionado ejecuta **Cortar**, y presionar tres veces con tres dedos y mantener presionado ejecuta **Pegar**. Puedes asignar un gesto a cualquiera de estos comandos. Consulta [](#appendix-gestures) y [](#commands).

#### Acciones de edición y menú de edición {#typing-editing-actions}

Cuando el foco está en un campo de texto, el control de lectura **Acciones** y el elemento **Acciones** del menú de SandFly incluyen acciones de edición: **Mover el cursor al principio**, **Mover el cursor al final**, **Cortar**, **Copiar**, **Pegar**, **Seleccionar todo**, **Edición por partes**, **Insertar matemáticas** e **Iniciar o finalizar el modo de selección**, que es **Finalizar modo de selección** mientras el modo de selección está activado. **Edición por partes** e **Insertar matemáticas** no se ofrecen en los campos de contraseña.

El comando **Menú de edición** abre un menú con **Historial del portapapeles**, **Copiar**, **Agregar al portapapeles**, **Cortar**, **Pegar**, **Borrar texto**, **Seleccionar todo** e **Iniciar o finalizar el modo de selección**.

#### Otros comandos de edición de texto {#typing-editing-commands}

El grupo **Edición de texto** de **Comandos** también tiene:

- **Enviar texto**: presiona la tecla del teclado que envía o confirma el texto, como Enviar, Buscar o Listo.
- **Nueva línea**: hace lo mismo que Intro. En un campo de texto de varias líneas, escribe una línea nueva en la posición del cursor y SandFly dice "Nueva línea". En un campo de texto de una línea, realiza la acción del campo, como Buscar o Siguiente, o si no, hace lo mismo que **Enviar texto**. Por voz, también "nuevo párrafo" o "presionar intro".
- **Borrar texto**: borra todo el texto del campo de texto.
- **Copiar hasta el inicio del documento** y **Copiar hasta el final del documento**: copian el texto desde el cursor hasta el inicio o el final del texto del campo de texto, sin los espacios ni los saltos de línea de sus extremos. Con texto seleccionado, desde el inicio o el final de la selección.
- **Borrar hasta el inicio del documento** y **Borrar hasta el final del documento**: borran el texto desde el cursor hasta el inicio o el final del texto del campo de texto, y SandFly dice el texto borrado. Solo funcionan en el campo en el que se escribe; en otro campo, o en uno sin cursor, SandFly dice "No hay cursor en este campo". Estos cuatro comandos no funcionan en los campos de contraseña, y si ya estás al inicio o al final, SandFly dice "Principio del campo" o "Final del campo". Los comandos por voz "copiar hasta el inicio" y "borrar hasta el final" hacen lo mismo. Consulta [](#voice-commands-editing).
- **Recuento de caracteres**: lee la longitud del texto, como "12 caracteres, 3 palabras". En un campo de contraseña, solo se cuentan los caracteres. Con texto seleccionado, SandFly también dice cuántos caracteres están seleccionados, como "120 caracteres, 20 palabras, 5 seleccionados".
- **Recuento de caracteres del elemento enfocado**: lee la longitud del texto del elemento enfocado, como un mensaje de una lista, igual que **Recuento de caracteres**. Un elemento sin texto propio, como una fila de una lista, cuenta los textos de los elementos que contiene. En un campo de texto, o en una tecla del teclado, cuenta el campo de texto. Sin ningún elemento enfocado, SandFly dice "Ningún elemento tiene el foco". Para agregarlo al menú de SandFly, consulta [](#commands-edit-menu).
- **Leer campo de texto**: lee todo el texto del campo de texto, o "Vacío" y la sugerencia cuando no tiene texto.
- **Traducir campo de texto**: reemplaza el texto del campo de texto, o el texto seleccionado, por su traducción. Consulta [](#translation-text-field).
- **Sugerencias gramaticales/ortográficas**: abre las sugerencias para el error de escritura que está en el cursor. El control de lectura **Revisión de texto** se mueve entre los errores. **Escritura** > **Ortografía** define qué corrector ortográfico los encuentra; consulta [](#keyboards-word-suggestions).
- **Dictar**: consulta [](#typing-dictate).
- **Iniciar edición por voz**: graba comandos por voz para el campo de texto, uno tras otro. Consulta [](#voice-commands-editing).
- **Cambiar de teclado**: cambia al teclado siguiente. Se omiten los métodos de entrada de escritura por voz, como Escritura por voz de Google. Disponible en Android 11 y versiones posteriores.
- **Teclado anterior**: cambia al teclado anterior al actual, en el sentido contrario a **Cambiar de teclado**. Disponible en Android 11 y versiones posteriores.
- **Buscar emojis**, **Elegir un símbolo**, **Activar o desactivar el modo de edición**, **Deletrear el campo de contraseña**, **Activar o desactivar la entrada braille**, **Sugerencia de palabra siguiente**, **Sugerencia de palabra anterior**, **Escribir sugerencia de palabra**, **Siguiente idioma del teclado** e **Idioma del teclado anterior**: comandos del teclado SandFly. Consulta [](#keyboards).

Ninguno de estos comandos tiene un gesto de forma predeterminada. Para asignarle un gesto a uno, consulta [](#commands).

#### Comandos con el foco fuera de un campo de texto {#typing-editing-no-field}

Cuando el foco no está en un campo de texto, **Pegar**, **Cortar**, **Borrar texto**, **Nueva línea**, **Copiar hasta el inicio del documento**, **Copiar hasta el final del documento**, **Borrar hasta el inicio del documento**, **Borrar hasta el final del documento**, **Recuento de caracteres**, **Leer campo de texto** y **Dictar** actúan sobre el campo de texto con el foco de entrada, o si no, sobre el primer campo de texto de la ventana actual en orden de lectura. El foco no se mueve. Si no hay ningún campo de texto en la pantalla, SandFly dice "No editable".

### Historial del portapapeles {#typing-clipboard-history}

SandFly guarda un historial de los textos copiados, del más reciente al más antiguo: hasta 50 textos, salvo que **Configuración** del historial indique otra cosa. Cada texto se guarda hasta 200,000 caracteres, y el historial hasta 1,000,000 de caracteres en total: los textos más antiguos que superan ese límite se quitan. **Agregar al portapapeles** también se detiene en 200,000 caracteres. El historial guarda los textos que copia SandFly y los que copian otras apps mientras una ventana de SandFly tiene el foco. Android no permite que las apps lean el portapapeles en segundo plano, así que con Shizuku o root, el interruptor **Agregar lo que se copie en otras apps** de la **Configuración** del historial agrega todos los textos que copian otras apps. El historial se guarda aparte de la configuración y no se incluye en una copia de seguridad de la configuración.

Para abrir el historial, ejecuta **Historial del portapapeles**, desde los comandos de **Edición de texto** o desde el **Menú de edición**. El historial se abre sobre la pantalla actual.

- El campo de búsqueda de la parte superior muestra solo los textos que contienen lo que escribes en él, sin distinguir mayúsculas de minúsculas, y SandFly lee cuántos encontró. Borra el campo para volver a ver todos los textos. Durante una búsqueda, **Seleccionar** y **Exportar a archivo** usan los textos encontrados, y **Borrar historial** no se muestra.
- Presiona dos veces un texto para pegarlo en el campo de texto desde el que se abrió el historial. Cuando el historial se abrió sin un campo de texto, presionar dos veces abre las acciones del texto.
- Presiona dos veces y mantén presionado un texto para abrir sus acciones: **Pegar**, **Copiar** de nuevo, **Agregar al portapapeles**, **Editar** su texto, **Exportar a archivo** o **Quitar**. Las acciones también están en las **Acciones** de cada texto.
- **Seleccionar** muestra los textos como casillas de verificación. Presiona dos veces los textos para marcarlos y luego elige **Quitar** o **Exportar a archivo** para los textos marcados. Con más de un texto marcado, **Quitar** te pide confirmar primero.
- **Exportar a archivo** guarda todo el historial como un archivo de texto. Los textos se separan con una línea de tres guiones entre líneas en blanco.
- **Borrar historial** quita todos los textos, después de que confirmas cuando hay más de uno.
- **Configuración** define **Máximo de textos**, de 1 a 5000, y **Días que se conservan**. Los textos copiados hace más de esa cantidad de días se borran, aunque el historial tenga menos textos que el máximo. Volver a copiar un texto reinicia sus días. Deja **Días que se conservan** vacío para guardar los textos hasta que se quiten. Con Shizuku o root, **Configuración** también tiene **Agregar lo que se copie en otras apps**. **Guardar** aplica los cambios.

Para pegar sin abrir el historial, agrega el control de lectura **Historial del portapapeles**, del grupo **Acciones para el elemento seleccionado** de **Controles de lectura**. En un campo de texto, desliza hacia arriba o hacia abajo para recorrer los textos del historial, y presiona dos veces para pegar el último texto que leyó SandFly. El control de lectura está desactivado de forma predeterminada. Consulta [](#commands).

### Copiar texto de la pantalla {#typing-copy-from-screen}

Estos comandos están en el grupo **Edición de texto** de **Comandos**:

- **Copiar la última frase leída**: copia el último texto que leyó SandFly. De forma predeterminada, lo ejecuta presionar tres veces con tres dedos.
- **Agregar la última frase dicha al portapapeles**: agrega el último texto que leyó SandFly al final del texto del portapapeles, en una línea nueva, como hace **Agregar al portapapeles**.
- **Seleccionar la última frase palabra por palabra**: abre una lista de las palabras de la última frase, para marcar las palabras que quieres copiar.
- **Copiar texto de la pantalla**: abre una lista del texto de la pantalla, dividido en direcciones y números, caracteres, palabras o párrafos, para marcar las partes que quieres copiar. Consulta [](#reading-copy-text).
- **Copia continua**: mueve el foco desde el elemento enfocado por todos los elementos que le siguen, sin voz, desplazando listas y páginas por el camino, y reúne el texto de cada elemento. SandFly dice "Copiando" al empezar y reproduce el sonido de desplazamiento en cada desplazamiento. Toca la pantalla, presiona una tecla o ejecuta otro comando para detenerla; el título de la ventana empieza entonces con "Copia detenida". Al final, los textos se muestran cada uno con una casilla de verificación; marca los que quieres copiar y elige **Guardar**. El título muestra cuántos textos están marcados, y **Guardar**, la cantidad de caracteres que copia. **La casilla cambia** define qué cambia una casilla de verificación: **Este elemento**, **Este elemento y todos los siguientes** o **Todos los elementos de este tipo**, los elementos con el mismo tipo de control e ID de vista en la app, como los mensajes de un chat. **Seleccionar más** cierra la ventana y sigue reuniendo desde el elemento posterior al último texto, como hace el comando; la ventana muestra entonces los textos de ambas veces, con los anteriores marcados como estaban. La copia continua se detiene después de 2,000 elementos o 10 minutos.

En estas listas, las acciones **Iniciar selección** y **Finalizar selección** de un elemento marcan todos los elementos entre dos elementos. Presionar dos veces y mantener presionado un elemento hace lo mismo.

### Edición por partes {#typing-granular-editing}

La edición por partes abre el texto del campo de texto enfocado, o de cualquier elemento enfocado con texto, en una pantalla propia, dividido en partes. Para abrirla, elige **Edición por partes** en las acciones de un campo de texto, o ejecuta el comando **Edición por partes** del grupo **Edición de texto** de **Comandos**. Los campos de contraseña no se pueden abrir.

- **Dividir por** elige las partes: **Caracteres**, **Palabras**, **Oraciones**, **Líneas** o **Párrafos**. El valor predeterminado es **Palabras**, y SandFly recuerda tu última elección.
- Presiona dos veces una parte para editarla. Si la dejas vacía, se borra.
- Las acciones de una parte son **Seleccionar**, **Insertar antes**, **Insertar después** y **Borrar**. Presiona dos veces y mantén presionada una parte para abrirlas en un diálogo. **Iniciar selección** y **Finalizar selección** seleccionan todas las partes entre dos partes.
- Los espacios, las tabulaciones y los saltos de línea entre partes son partes propias, como "2 espacios" o "Nueva línea", y una línea en blanco se lee como "Línea en blanco". Un espacio entre dos palabras u oraciones, y una línea en blanco entre dos párrafos, no son partes propias; se borran junto con la parte anterior.
- **Copiar** copia las partes seleccionadas, o todo el texto cuando no hay ninguna parte seleccionada.
- **Más** tiene **Deshacer**, **Rehacer**, **Buscar**, **Buscar siguiente**, **Buscar anterior**, **Reemplazar**, **Agregar texto al final**, **Seleccionar todo**, **Borrar selección**, **Cortar selección** y **Eliminar selección**. **Reemplazar** reemplaza todas las coincidencias, sin distinguir mayúsculas de minúsculas.
- **Guardar** vuelve a escribir el texto en el campo de texto y cierra la pantalla. Si el campo de texto ya no está, el texto se copia en su lugar.
- Atrás abre un diálogo para guardar o descartar los cambios.

El texto que no está en un campo de texto, como un mensaje, se puede editar y copiar, pero no guardar.

### Insertar matemáticas {#typing-math}

**Insertar matemáticas** escribe matemáticas en el campo de texto enfocado, como LaTeX u otro formato, sin necesidad de saber LaTeX. Elige **Insertar matemáticas** en las acciones de un campo de texto, o usa el comando **Insertar matemáticas** del grupo **Edición de texto** de **Comandos**. El texto seleccionado en el campo se abre para editarlo, y se reemplaza.

Escribe las matemáticas en el campo **Matemáticas**, escritas, dictadas o en braille, en cualquiera de estas formas:

- **Palabras**: "x squared plus 2 x plus 1 equals 0", "a over b", "x to the power of n", "x sub 1", "square root of x", "cube root of 8", "absolute value of x", "f of x", "sine of x", "natural log of x", "sum from i equals 1 to n of i squared", "integral from 0 to 1 of x d x", "limit as x approaches 0 of …", "plus or minus", "is less than or equal to", "pi", "infinity", nombres de letras griegas como "theta", y "capital delta".
- **Palabras de ciencias**: unidades después de un número, como "9.8 meters per second squared" o "9.8 m/s^2"; "vector v", "bold v", "unit vector i" o "i hat", "cross" y "dot" entre vectores, y "magnitude of v". El símbolo de una unidad de una sola letra, como m, necesita un espacio después del número: "2 m" es 2 metros, "2m" es 2 por m.
- **Símbolos**: `x^2 + 1`, `(x+1)/2`, `sqrt(x)`, `x_1`, `<=`, `>=`, `!=`, `+-`, `->` y caracteres matemáticos como ² y √.
- **LaTeX**, incluido `\ce{…}` para química y `\SI{…}{…}` para unidades.
- **Braille Nemeth**: activa **Escribir en braille Nemeth** y escribe en el teclado braille de SandFly, que en este campo escribe celdas braille sea cual sea su tabla braille. Los signos de comparación, como el igual, necesitan un espacio a cada lado.

**sobre** y `/` toman el único elemento de cada lado: "1 over 2 x" es la mitad de x. Para partes más largas, usa paréntesis, que no se escriben cuando encierran todo un numerador, denominador, exponente o raíz, o "fraction … over … end fraction". **to the power of**, **sub**, **square root of** y **absolute value of** toman un elemento, o todo hasta **end power**, **end sub**, **end root** o **end absolute value**.

**Lectura** muestra cómo SandFly lee las matemáticas, y **Texto que se insertará**, el texto que escribe **Insertar**. **Escribir como** elige la forma: **LaTeX entre signos $**, la predeterminada, **LaTeX entre signos $$**, **LaTeX entre \( y \)**, **LaTeX sin delimitadores**, **Texto sin formato**, como x² + √2, **Braille Nemeth** o **Braille UEB**. SandFly recuerda tu última elección.

**Insertar** escribe el texto en la posición del cursor del campo de texto y cierra la pantalla. Si el campo de texto ya no está, el texto se copia en su lugar. **Copiar** lo copia. Si se abre cuando el foco no está en un campo de texto, la pantalla no tiene **Insertar**.

### Dictado {#typing-dictation}

#### Dictar en un campo de texto {#typing-dictate}

El comando **Dictar** escribe lo que dices en el campo de texto enfocado, en la posición del cursor. Cuando el foco no está en un campo de texto, escribe en el campo de texto con el foco de entrada, o si no, en el primer campo de texto de la ventana actual en orden de lectura, como hace **Pegar**; consulta [](#typing-editing-no-field). En un campo de texto sin foco de entrada, el texto va en la posición del cursor del campo, o al inicio de su texto cuando no tiene cursor.

1. Mueve el foco a un campo de texto, o a cualquier elemento de una pantalla con un campo de texto.
2. Ejecuta **Dictar**. Suena un timbre y empieza la grabación. La voz se silencia mientras SandFly graba.
3. Habla. La grabación continúa durante las pausas.
4. Vuelve a ejecutar **Dictar**. Suena un segundo timbre y SandFly escribe el texto.

La grabación se detiene sola después de 15 minutos, o después de un tiempo de silencio que tú defines. Consulta [](#typing-dictation-settings).

De forma predeterminada, presionar dos veces con dos dedos ejecuta **Dictar, reproducir o pausar contenido multimedia**. Inicia **Dictar** cuando un campo de texto tiene el foco de entrada, hay un teclado en pantalla o conectado y no hay ninguna llamada activa; detiene un dictado que se está grabando; en los demás casos, reproduce o pausa el contenido multimedia. Para ver los gestos predeterminados, consulta [](#appendix-gestures).

En el teclado braille, mantén presionado el punto 4 y desliza hacia la derecha para iniciar y detener **Dictar**. Consulta [](#braille-keyboard-dictate).

En los teléfonos con tecla de silencio, como el Zinwa Q25, mantén presionada la tecla de silencio en un campo de texto para dictar: la grabación empieza al presionar la tecla y se detiene al soltarla. La opción es **Teclas de volumen** > **Mantener presionada la tecla de silencio para dictar en campos de texto**, activada de forma predeterminada. Consulta [](#buttons-mute-key).

#### Elegir cómo se reconoce la voz {#typing-speech-recognition}

Ve a **Escritura** > **Dictado** > **Reconocimiento de voz** y elige una de las siguientes opciones:

- **Automático**: la opción predeterminada. SandFly usa el reconocimiento de voz de Google en el dispositivo cuando está instalado y tiene el idioma del teléfono; si no, Rambler, cuando hay una clave de API de Gemini y Rambler admite el idioma; si no, GigaAM, para ruso cuando hay un modelo de GigaAM descargado o agregado como archivo de modelo; si no, Parakeet, para sus idiomas cuando hay un modelo de Parakeet descargado; si no, Whisper, cuando hay un modelo descargado; si no, el reconocimiento de voz de Android. La pantalla muestra cuál está en uso, como "Automático: Rambler".
- **Reconocimiento de voz de Google en el dispositivo**: el reconocedor de la app Speech Recognition & Synthesis, con sus paquetes de idiomas sin conexión, en el idioma del teléfono. En Android 13 y versiones posteriores, agrega puntuación y mayúsculas mientras **Puntuación automática** está activada. Cuando el idioma del teléfono no tiene paquete de idioma, la fila **Descargar** (idioma) **para el reconocimiento en el dispositivo** abre la pantalla de descarga de Speech Recognition & Synthesis.
- **Rambler (Gemini API)**: el modelo Gemini 3.5 Transcribe, mediante la clave de API de Gemini configurada en Servicios de IA. Quita las muletillas, resuelve las autocorrecciones y da formato a la puntuación, los números y las listas. Consulta [](#descriptions) para la clave de API de Gemini.
- **Whisper**: reconocimiento en el teléfono, con un modelo de Whisper descargado. Consulta [](#typing-whisper-models).
- **GigaAM (ruso)**: reconocimiento del ruso en el teléfono, con un modelo de GigaAM descargado o un archivo de modelo de GigaAM. El dictado en otros idiomas usa la siguiente opción del orden de **Automático**. Consulta [](#typing-gigaam-models).
- **Parakeet (25 idiomas)**: reconocimiento de 25 idiomas europeos en el teléfono, con un modelo de Parakeet descargado. Solo se muestra en teléfonos con un procesador ARM de 64 bits y 6 GB de memoria o más. Parakeet detecta cuál de sus idiomas se habla. Se usa cuando el idioma del teclado o del teléfono es uno de sus idiomas; el dictado en otros idiomas usa la siguiente opción del orden de **Automático**. Consulta [](#typing-parakeet-models).
- **Reconocimiento de voz de Android**: el servicio de reconocimiento de voz elegido en la configuración de Android.

Una opción que no se puede usar recurre al mismo orden que **Automático**. El reconocimiento de voz de Android vuelve a empezar después de cada pausa hasta que detienes el dictado, y puede reproducir su sonido de inicio cada vez. El reconocimiento de voz de Google en el dispositivo, y el reconocimiento de voz de Android cuando el servicio elegido en la configuración de Android es el de Google, continúan durante las pausas en Android 13 y versiones posteriores, y vuelven a empezar cada cinco minutos; en versiones anteriores, vuelven a empezar después de cada pausa. Si el reconocedor termina una y otra vez de inmediato sin ningún texto, el dictado se detiene. Si Rambler no responde, la grabación se transcribe en el teléfono: el ruso con GigaAM cuando hay un modelo de GigaAM descargado; si no, con Parakeet para sus idiomas cuando hay un modelo de Parakeet descargado; si no, con Whisper cuando hay un modelo descargado.

**Dictar** reconoce el idioma del teclado, como el idioma elegido en Gboard, cuando es distinto del idioma del teléfono. Con **Idiomas de dictado** elegidos, no se usa un idioma del teclado que no esté entre ellos: **Dictar** reconoce el idioma del teléfono o, cuando tampoco está entre ellos y solo hay uno elegido, ese idioma. El reconocimiento de voz de Google en el dispositivo necesita entonces un paquete de idioma para el idioma del teclado; sin él, se usa la siguiente forma de reconocer la voz del orden de **Automático**. Con dos o más **Idiomas de dictado** elegidos, el reconocimiento de voz de Google en el dispositivo alterna entre ese idioma y los demás idiomas elegidos que tienen un paquete de idioma, en Android 14 y versiones posteriores. Los comandos por voz y las demás entradas por voz usan el idioma del teléfono.

Con **Transcripción en directo de Rambler** activada, SandFly transmite la grabación mientras hablas y recibe el texto obtenido hasta el momento cada vez que haces una pausa, así que el texto se escribe antes después de que terminas. Si la transmisión falla, SandFly envía toda la grabación cuando terminas. Está activada de forma predeterminada y solo se muestra cuando hay una clave de API de Gemini.

Nota: Con Rambler, la grabación se envía a Google. Con una clave de API de Gemini del nivel gratuito, Google puede usar el audio y el texto para mejorar sus productos; con una clave del nivel de pago, no lo hace.

#### Modelos de Whisper {#typing-whisper-models}

Whisper reconoce la voz en el teléfono, así que la grabación se queda en el teléfono. **Escritura** > **Dictado** > **Modelos de Whisper** muestra los modelos que puedes descargar:

- **Whisper Tiny** (32 MB), **Whisper Base** (60 MB), **Whisper Small** (190 MB) y **Whisper Large v3 Turbo** (574 MB): modelos multilingües. Un modelo más grande es más preciso y más lento.
- **FUTO Tiny**, **FUTO Base** y **FUTO Small**, y versiones solo en inglés de cada uno: modelos de FUTO.

Para usar un modelo:

1. Elige un modelo. SandFly lo descarga, después de una confirmación si usas datos móviles.
2. Para cambiar a otro modelo descargado, elígelo y luego elige **Usar**. Para quitar un modelo, elígelo y luego elige **Eliminar**.

Se usa el primer modelo que descargas. Whisper reconoce el idioma que se describe en [](#typing-speech-recognition). Con dos o más **Idiomas de dictado** elegidos, un modelo multilingüe detecta cuál de ellos se habla y reconoce ese idioma. Los modelos solo en inglés reconocen el inglés.

**Archivo de modelo** agrega un modelo de Whisper propio en formato whisper.cpp, como uno entrenado para un idioma, desde los archivos del teléfono, de hasta 4 GB. Una vez agregado, puedes usarlo, reemplazarlo con **Elegir otro archivo** o eliminarlo. Un archivo que no es un modelo de whisper.cpp se rechaza.

**Procesador**, que solo se muestra en teléfonos con una GPU Adreno y un controlador OpenCL, elige si Whisper se ejecuta en la **CPU** o en la **GPU**. Si Whisper no puede ejecutarse en la GPU, se ejecuta en la CPU.

#### Modelos de GigaAM {#typing-gigaam-models}

GigaAM, de Sber, reconoce el ruso en el teléfono, con puntuación, mayúsculas y números en cifras, así que la grabación se queda en el teléfono. **Escritura** > **Dictado** > **Modelos de GigaAM (ruso)** muestra los modelos que puedes descargar:

- **GigaAM v4 (8-bit)** (263 MB): la versión más reciente, que también reconoce palabras en inglés.
- **GigaAM v3 (8-bit)** (249 MB): más preciso que la versión de 4 bits.
- **GigaAM v3 (4-bit)** (154 MB): más pequeño, y en ocasiones le falta una mayúscula.

Descarga, cambia y elimina los modelos igual que los modelos de Whisper. Se usa el primer modelo que descargas. GigaAM se ejecuta en la CPU y transcribe las grabaciones largas en partes de hasta 20 segundos, divididas en las pausas.

**Archivo de modelo** agrega un modelo propio de GigaAM v3 o v4 en el formato GGUF de CrispASR, como otra cuantización o una versión sin puntuación, desde los archivos del teléfono, de hasta 4 GB. Una vez agregado, puedes usarlo, reemplazarlo con **Elegir otro archivo** o eliminarlo. Se rechaza un archivo que GigaAM no puede cargar.

#### Modelos de Parakeet {#typing-parakeet-models}

Parakeet TDT v3, de NVIDIA, reconoce la voz en el teléfono en 25 idiomas europeos, con puntuación y mayúsculas, así que la grabación se queda en el teléfono. Detecta el idioma hablado, así que puedes dictar en cualquiera de sus idiomas sin cambiar el idioma del teclado. Los idiomas son búlgaro, croata, checo, danés, neerlandés, inglés, estonio, finlandés, francés, alemán, griego, húngaro, italiano, letón, lituano, maltés, polaco, portugués, rumano, ruso, eslovaco, esloveno, español, sueco y ucraniano.

Parakeet necesita un teléfono con un procesador ARM de 64 bits y 6 GB de memoria o más. En otros teléfonos, la opción y los modelos de Parakeet no se muestran, y **Automático** no usa Parakeet.

**Escritura** > **Dictado** > **Modelos de Parakeet (25 idiomas)** muestra **Parakeet TDT 0.6B v3 (8-bit)** (671 MB). Descárgalo y elimínalo igual que los modelos de Whisper. Parakeet se ejecuta en la CPU y transcribe las grabaciones largas en partes de hasta 20 segundos, divididas en las pausas.

#### Corregir el dictado con IA {#typing-dictation-correction}

Con **Escritura** > **Dictado** > **Corregir el dictado con IA** activado, SandFly envía el texto del reconocimiento de voz de Google en el dispositivo, GigaAM, Parakeet, Whisper o Android a un servicio de IA antes de escribirlo, con hasta 300 caracteres del texto anterior al cursor. El servicio quita las muletillas, los tartamudeos y los comienzos fallidos, resuelve las autocorrecciones ("dos, no, tres" se convierte en "tres"), agrega puntuación y mayúsculas, corrige las palabras mal oídas y da formato a los números, las fechas y las listas. Está activado de forma predeterminada. El texto de Rambler no se vuelve a enviar, así que las **Instrucciones de corrección** no se aplican a él, y el dictado en un campo de contraseña no se envía.

- **Servicio de IA para el dictado**: **Igual que en «Servicios de IA»** (la opción predeterminada), cualquier servicio de IA que esté configurado, o **IA en el dispositivo** cuando su modelo está descargado. Con IA en el dispositivo, todo el dictado se queda en el teléfono. Consulta [](#descriptions).
- **Instrucciones de corrección**: las instrucciones que recibe el servicio de IA, como un idioma o un estilo. El campo empieza con las instrucciones integradas. Si lo guardas sin cambios o vacío, se mantienen las instrucciones integradas. Las instrucciones reemplazan a las integradas; les siguen el texto anterior al cursor, después de "Text already in the field before the cursor, for context only:", y la voz reconocida, después de "Recognized speech:", cada uno entre comillas triples ("""). Unas instrucciones que se refieren al texto con otras marcas, como etiquetas, deben referirse a estas en su lugar.
- **Idiomas de dictado**: los idiomas en los que dictas. Se envían a Rambler y al servicio de IA que corrige el dictado, para que la voz se escriba en su propio idioma y sistema de escritura; limitan el idioma del teclado que reconoce **Dictar** (consulta [](#typing-dictation)), con dos o más elegidos, Whisper detecta cuál de ellos se habla (consulta [](#typing-whisper-models)), y en Android 14 y versiones posteriores, el reconocimiento de voz de Google en el dispositivo alterna entre los que tienen un paquete de idioma mientras hablas, para que puedas mezclarlos en un mismo dictado. De forma predeterminada no hay ninguno: el idioma se detecta. Si Rambler no admite uno de los idiomas elegidos, detecta el idioma. Los comandos por voz no usan esta opción.

Si el servicio no responde en 20 segundos (60 segundos para IA en el dispositivo), o devuelve un texto mucho más largo que lo hablado, SandFly escribe el texto tal como se reconoció. Ejecutar **Dictar** antes de que responda el servicio hace lo mismo de inmediato.

#### Otras opciones de dictado {#typing-dictation-settings}

En **Escritura** > **Dictado**:

- **Puntuación automática**: el reconocimiento de voz de Google agrega puntuación y mayúsculas. Activada de forma predeterminada. Se muestra en Android 13 o versiones posteriores con el reconocimiento de voz de Google instalado.
- **Bloquear palabras ofensivas**: el reconocimiento de voz de Google oculta las palabras ofensivas. Activada de forma predeterminada. Se muestra junto con **Puntuación automática**.
- **Detener automáticamente tras un silencio**: detiene la grabación después de 1, 2, 3, 5, 10, 15 o 30 segundos, o 1 minuto, sin voz. El valor predeterminado es **Desactivado**.
- **Leer el texto dictado**: lee el texto después de que SandFly lo escribe, salvo en los campos de contraseña. Activada de forma predeterminada.
- **Mantener cargados los modelos de reconocimiento**: cuánto tiempo permanecen en memoria después de usarse un modelo de Whisper, GigaAM o Parakeet y el modelo de IA en el dispositivo: **Descargar después del uso** (la opción predeterminada), 5, 15 o 30 minutos, o **Hasta que SandFly se detenga**. Un modelo cargado empieza antes y usa memoria.
- **Servidor de descarga de modelos**: desde dónde se descargan los modelos, **Hugging Face** (la opción predeterminada) o **hf-mirror.com**.

### Teclado de escritura a mano {#typing-handwriting}

La escritura a mano de SandFly es un teclado que escribe lo que trazas en la pantalla con un dedo. Está disponible en teléfonos y tablets con Android 11 o versiones posteriores. El teclado ocupa toda la pantalla y, mientras SandFly está activado, los toques sobre él van directamente al teclado en lugar de pasar por la exploración táctil.

#### Activar el teclado de escritura a mano {#typing-handwriting-turn-on}

1. Ve a **Escritura** > **Teclado de escritura a mano**. Se abre la configuración de teclados de Android.
2. Activa **Escritura a mano de SandFly**.
3. En un campo de texto, elige **Escritura a mano de SandFly** como teclado, por ejemplo con el comando **Cambiar de teclado** o con el selector de teclados de Android.

La primera vez que se abre el teclado, un instructivo te guía para escribir una letra, una palabra y cada gesto, y avanza cuando haces cada paso. Durante el instructivo no se escribe nada en el campo. Para terminarlo antes, desliza con tres dedos hacia abajo. Para volver a abrirlo, toca con tres dedos.

La escritura a mano se reconoce en el teléfono con Google ML Kit, en el idioma del teléfono. La primera vez, SandFly muestra un diálogo para descargar el modelo de reconocimiento, de unos 20 MB, y anuncia cuando terminó la descarga.

#### Escribir con el teclado de escritura a mano {#typing-handwriting-write}

Escribe una letra, varias letras o una palabra completa en cualquier parte de la pantalla. Los trazos que se siguen dentro del tiempo de espera forman una sola escritura, que luego se escribe y se lee. Los puntos, como el de la i, cuentan como trazos.

**Escritura** > **Espera tras escribir** define la espera, de 0.2 a 1 segundo; el valor predeterminado es 0.6 segundos. Una espera más corta escribe antes, pero cada trazo de una letra de varios trazos, como la H, debe empezar dentro de ella. La opción también se aplica a los comandos **Escribir la letra de un control de lectura** y **Escribir el nombre de una app para abrirla**. Consulta [](#commands).

Un dedo escribe. Los gestos con dos a cuatro dedos ejecutan acciones. Estos son los gestos predeterminados; para cambiarlos, consulta [](#typing-handwriting-gestures).

| Gesto | Acción |
| --- | --- |
| Deslizar con dos dedos hacia la derecha | Escribir un espacio |
| Deslizar con dos dedos hacia la izquierda | Borrar el carácter anterior al cursor |
| Deslizar con dos dedos hacia abajo | Nueva línea, o la acción del campo, como Enviar, Buscar o Listo |
| Deslizar con dos dedos hacia arriba | Reemplazar lo último escrito por la siguiente interpretación de la misma longitud, como "h" en lugar de "H" |
| Tocar con dos dedos | Leer el texto anterior al cursor |
| Deslizar con tres dedos hacia abajo | Ocultar el teclado |
| Deslizar con tres dedos hacia la derecha o hacia la izquierda | Cambiar al teclado siguiente o anterior (Android 9 y versiones posteriores) |
| Tocar con tres dedos | Abrir el instructivo |

**Escritura** > **Eco de teclado** > **Teclado de escritura a mano** define lo que lee el teclado mientras escribes: cada escritura, cada palabra cuando la termina un espacio o una línea nueva, ambas cosas o nada. Los caracteres borrados y las interpretaciones que reemplazan lo último escrito se leen sea cual sea el eco. En los campos de texto de SandFly, el texto anterior al cursor no se lee, y un borrado solo se lee como "Borrado".

Mientras se muestra el teclado de escritura a mano, solo se ejecutan los comandos que no abren ninguna ventana, como la navegación y los controles de lectura, también cuando los ejecutan gestos del teclado de escritura a mano.

#### Cambiar los gestos del teclado de escritura a mano {#typing-handwriting-gestures}

**Escritura** > **Gestos del teclado de escritura a mano** define lo que ejecuta cada gesto: un toque, presionar dos veces o presionar tres veces, o un deslizamiento hacia arriba, hacia abajo, hacia la izquierda o hacia la derecha, con dos, tres o cuatro dedos. Elige una acción del teclado, o **Comando de SandFly** y luego un comando de las listas de comandos de SandFly. Los gestos que no están en la tabla anterior tienen **Ninguna acción** de forma predeterminada. El teclado lee los gestos cuando se abre.

Cuando presionar dos veces o presionar tres veces tiene una acción, un toque con la misma cantidad de dedos espera el toque siguiente antes de ejecutar su acción.

Las acciones son:

- **Escribir un espacio**, **Borrar el carácter anterior al cursor**, **Nueva línea o acción del campo** y **Siguiente interpretación de lo último escrito**.
- **Leer el texto anterior al cursor** y **Leer todo el texto**.
- **Ir al carácter siguiente**, **Ir al carácter anterior**, **Ir a la palabra siguiente**, **Ir a la palabra anterior**, **Ir a la frase siguiente**, **Ir a la frase anterior**, **Ir al párrafo siguiente** e **Ir al párrafo anterior**. SandFly lee el carácter, la palabra, la frase o el párrafo por el que pasa, o "Principio del campo" o "Final del campo". Un párrafo termina en un salto de línea.
- **Ir al principio del texto** e **Ir al final del texto**.
- **Activar o desactivar el modo de selección**. Mientras el modo de selección está activado, los movimientos del cursor seleccionan texto, y SandFly lee el texto seleccionado o deseleccionado. Escribir, borrar, cortar, copiar y pegar desactivan el modo de selección.
- **Seleccionar todo**, que también activa el modo de selección, **Cortar**, **Copiar**, **Pegar** y **Seleccionar todo y borrar**. Cortar y copiar guardan el texto en el historial del portapapeles. Consulta [](#typing-clipboard-history).
- **Abrir el instructivo**, **Ocultar el teclado**, **Siguiente teclado** y **Teclado anterior**.

Un gesto con un comando de SandFly lo ejecuta como lo hace un gesto de SandFly, si el comando no abre ninguna ventana. Los comandos de controles de lectura actúan sobre el campo de texto, como con otros teclados: por ejemplo, asigna a dos gestos **Mover el control de lectura hacia abajo o hacia adelante** y **Mover el control de lectura hacia arriba o hacia atrás** para moverte por caracteres, palabras, líneas o párrafos, y elige el control de lectura con **Siguiente control de lectura** y **Control de lectura anterior**. Un comando también puede recibir un gesto del teclado de escritura a mano en **Comandos** > un comando > **Gestos del teclado de escritura a mano**. Consulta [](#commands).

El instructivo enseña los gestos predeterminados. En los campos de texto de SandFly, de las acciones solo se ejecutan **Seleccionar todo**, **Cortar**, **Copiar**, **Pegar** y **Seleccionar todo y borrar**, y no se lee nada.

### Teclados físicos {#typing-physical-keyboard}

Mientras hay un teclado físico conectado, el grupo **Teclado físico** de **Escritura** tiene **Las teclas de letras presionan los botones del teclado numérico**, **Intro envía mensajes**, **Teclado SandFly**, **Escritura al mantener presionada una tecla**, **Caracteres con doble pulsación**, **Doble espacio escribe un punto**, **Entrada braille**, **Presiones de teclas braille**, **Teclas braille**, **Contracciones UEB**, **Abreviaturas**, **Autocorrección**, **Sugerencias de palabras**, **Sugerencias de palabra siguiente**, **Decir la sugerencia**, **Enter escribe la sugerencia dicha**, **Idioma de la lista de palabras**, **Idiomas del teclado**, **Borrar palabras aprendidas**, **Decir caracteres de contraseñas** y **Configuración del teclado físico de Android**. Estas opciones se describen en [](#keyboards).

El grupo **Ortografía** de **Escritura** tiene **Corrector ortográfico**, **Idioma del corrector ortográfico** y **Descargar diccionario** o **Eliminar diccionario**, para el teclado SandFly, la revisión de texto, el teclado braille y el teclado de escritura a mano, con o sin un teclado físico. Se describen en [](#keyboards-word-suggestions).
