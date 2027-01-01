## Braille {#braille}

SandFly tiene un teclado braille en pantalla para escribir en braille de seis u ocho puntos, comandos braille que ejecutan comandos de SandFly a partir de celdas braille escritas en la pantalla, y compatibilidad con pantallas braille conectadas por Bluetooth o USB, o que ofrece otra app.

Para abrir la configuración de braille, ve a **Braille** en la configuración de SandFly. La pantalla tiene:

- **Pantalla braille**: consulta [](#braille-displays).
- **Teclado braille**: consulta [](#braille-keyboard). Si el dispositivo no puede detectar cinco o más dedos a la vez, el elemento no está disponible y muestra el resumen "Tu dispositivo no admite teclado braille", salvo que haya una pantalla braille conectada.
- **Notas braille**: consulta [](#braille-notes).
- **Comandos braille**: consulta [](#braille-commands).
- **Diccionario braille** y **Diccionario de símbolos**: consulta [](#braille-dictionaries).

El eco de teclado para el teclado braille y para las pantallas braille se configura en **Escritura** > **Eco de teclado**. Consulta [](#typing).

### Teclado braille {#braille-keyboard}

El teclado braille es un método de entrada, **Teclado braille de SandFly**, que cubre la pantalla con seis u ocho puntos. Escribes una celda braille tocando sus puntos al mismo tiempo, y usas deslizamientos para agregar espacios, borrar, mover el cursor y más.

#### Configurar el teclado braille {#braille-keyboard-set-up}

1. Ve a **Braille** > **Teclado braille** > **Configurar el teclado braille**.
2. En Android 13 y versiones posteriores, elige **Activar**. En versiones anteriores, elige **Configuración** y activa **Teclado braille de SandFly** en la configuración de teclados de Android.
3. Abre un campo de texto. En el teclado, elige el botón para cambiar de teclado, que suele estar en la esquina inferior derecha, y elige **Teclado braille de SandFly**.

Una vez que el teclado está activado, el primer elemento es **Cómo usar el teclado braille**, que muestra el paso 3.

El comando **Cambiar a teclado braille**, en el grupo **Braille** de **Comandos**, cambia al teclado braille desde cualquier teclado. En Android 13 y versiones posteriores, primero activa el teclado braille si está desactivado. De forma predeterminada, lo ejecuta presionar dos veces y mantener presionado con dos dedos. Requiere Android 11 o versiones posteriores. Consulta [](#commands).

La primera vez que se abre el teclado, empieza un instructivo. Para abrir el teclado sin él, elige **Omitir tutorial** en la primera página.

#### Sostener el dispositivo {#braille-keyboard-hold}

Puedes escribir de cinco formas, que se configuran en **Braille** > **Teclado braille** > **Diseño**:

- **Adaptar a cómo sostienes el dispositivo**: SandFly usa el modo de pantalla alejada mientras sostienes el dispositivo en alto con la pantalla hacia el otro lado, y el modo de mesa mientras está apoyado en horizontal. Es la opción predeterminada en los teléfonos.
- **Modo de pantalla alejada**: sostén el dispositivo con la pantalla hacia el otro lado y escribe con los dedos de ambas manos en los bordes de atrás.
- **Modo de mesa**: apoya el dispositivo en horizontal sobre una mesa, delante de ti. Es la opción predeterminada en las tablets.
- **Modo pauta y punzón**: sostén el dispositivo en vertical con la pantalla hacia ti, o apóyalo en horizontal. Los puntos están en dos columnas a lo largo de la pantalla: 4, 5 y 6 a la izquierda y 1, 2 y 3 a la derecha, de arriba abajo, tal como se escribe una celda con pauta y punzón. En braille de ocho puntos, el punto 8 está debajo del punto 6 y el punto 7 debajo del punto 3.
- **Modo pauta y punzón invertido**: igual que el modo pauta y punzón, con 1, 2 y 3 a la izquierda y 4, 5 y 6 a la derecha, tal como se lee una celda.

En los modos de pauta y punzón, los puntos se quedan donde se dibujan en la pantalla tal como se ve: no giran con el dispositivo, la calibración y el seguimiento de los puntos no los mueven, y los deslizamientos van en la dirección que se ve en la pantalla. Las celdas se forman punto a punto, y el teclado usa los gestos con una mano; consulta [](#braille-keyboard-type).

SandFly mantiene los puntos bajo tus dedos de cualquier forma que sostengas el dispositivo, con la rotación automática activada o desactivada. Consulta [](#braille-keyboard-orientation).

#### Escribir en braille {#braille-keyboard-type}

Toca los puntos de una celda al mismo tiempo y luego levanta los dedos. SandFly escribe el carácter y lo lee, según lo configurado en **Escritura** > **Eco de teclado** > **Teclado braille**.

Con **Braille** > **Teclado braille** > **Incluir todos los puntos presionados** activado, cada punto que tocas forma parte de la celda, aunque lo levantes antes de tocar los demás. Está activado de forma predeterminada.

Con **Braille** > **Teclado braille** > **Separar combinaciones de puntos superpuestas** activado, puedes apoyar la celda siguiente antes de que se levanten todos los dedos de la anterior: un dedo que baja después de que se levantó un dedo de la celda empieza la celda siguiente, y la celda anterior se escribe cuando se levanta su último dedo. Mientras **Incluir todos los puntos presionados** está activado, solo un dedo en un punto que usó un dedo ya levantado de la celda empieza la celda siguiente; los demás dedos se suman a la celda. Las celdas cuyos dedos están todos apoyados en el mismo momento se convierten en una sola celda. Está activado de forma predeterminada.

Con **Braille** > **Teclado braille** > **Formar celdas punto a punto** activado, un toque agrega sus puntos a la celda en lugar de escribirla, y SandFly dice los puntos, como "puntos 1 4". Tocar un punto otra vez lo quita. Desliza hacia la derecha, el gesto predeterminado de espacio, para escribir la celda; sin puntos, escribe un espacio. Desliza hacia la izquierda, el gesto predeterminado de borrar, para vaciar la celda; SandFly dice "Sin puntos". Cualquier otro gesto escribe la celda antes de actuar. Está desactivado de forma predeterminada. Con un modo de pauta y punzón, las celdas siempre se forman así.

Con un modo de pauta y punzón, o con **Formar celdas punto a punto** activado, el teclado usa **Braille** > **Teclado braille** > **Gestos con una mano** en lugar de sus otros gestos, ya que solo hay una mano en la pantalla. Empiezan siendo los deslizamientos predeterminados de uno, dos y tres dedos. Los deslizamientos con cuatro dedos hacia arriba, hacia abajo, hacia la derecha y hacia la izquierda cambian a la siguiente tabla braille, cambian al siguiente modo braille, inician o detienen el dictado y buscan emojis. Las demás acciones de los gestos con puntos mantenidos, como moverse por palabra o línea, seleccionar, cortar, copiar y pegar, no están asignadas: asígnalas en la pantalla **Gestos con una mano**, que acepta deslizamientos de hasta cuatro dedos.

El teclado braille tiene sus propios gestos. Los más comunes, con los gestos predeterminados:

| Gesto | Acción |
| --- | --- |
| Deslizar hacia la derecha | Agregar un espacio |
| Deslizar hacia la izquierda | Borrar |
| Deslizar hacia arriba | Mover el cursor hacia atrás |
| Deslizar hacia abajo | Mover el cursor hacia adelante |
| Deslizar con dos dedos hacia la derecha | Agregar una línea nueva |
| Deslizar con dos dedos hacia la izquierda | Borrar una palabra |
| Deslizar con dos dedos hacia arriba | Enviar texto |
| Deslizar con dos dedos hacia abajo | Ocultar el teclado |
| Deslizar con tres dedos hacia arriba | Ayuda y otras opciones |
| Deslizar con tres dedos hacia abajo | Cambiar al siguiente teclado |
| Deslizar con tres dedos hacia la derecha o hacia la izquierda | Cambiar al nivel de detalle siguiente o anterior |

Los gestos que empiezan con puntos mantenidos, como mantener el punto 4, 5 o 6 y deslizar hacia arriba o hacia abajo, mueven por línea, palabra o carácter y seleccionan texto. Mantener el punto 4 y deslizar con tres dedos corta, copia, pega o selecciona todo, y mantener el punto 4 y deslizar hacia la derecha inicia o detiene el dictado; consulta [](#braille-keyboard-dictate). Mantener los puntos 4, 5 y 6 y deslizar ejecuta estas acciones:

| Gesto | Acción |
| --- | --- |
| Mantener los puntos 4, 5 y 6, deslizar hacia arriba | Bloquear o desbloquear la orientación |
| Mantener los puntos 4, 5 y 6, deslizar hacia abajo | Cambiar a la siguiente tabla braille |
| Mantener los puntos 4, 5 y 6, deslizar hacia la derecha | Buscar emojis |
| Mantener los puntos 4, 5 y 6, deslizar hacia la izquierda | Siguiente modo braille |

Mantener los puntos 5 y 6 y deslizar recorre las sugerencias de autocompletado de la app, o las sugerencias de palabras; consulta [](#braille-keyboard-suggestions).

Cada gesto con puntos mantenidos también funciona con los puntos equivalentes de la otra mano, como los puntos 1, 2 y 3 en lugar de los puntos 4, 5 y 6. Un deslizamiento cuenta si se desvía hasta unos 35 grados de la horizontal o la vertical.

De uno a tres puntos cuentan como mantenidos cuando se quedan apoyados, sin que se agregue ni se levante ningún dedo, durante el tiempo configurado en **Braille** > **Teclado braille** > **Retraso de mantener presionados los puntos**, de 250 ms a 1500 ms. Los puntos mantenidos vibran y no escriben nada. Con un retraso más corto, los gestos con puntos mantenidos empiezan antes, pero un punto que presionas durante más tiempo que el retraso se mantiene en lugar de escribirse. El valor predeterminado, **Predeterminado del sistema**, es el **Retraso de mantener presionado** de la configuración de accesibilidad de Android.

El deslizamiento con tres dedos hacia arriba abre **Opciones del teclado braille**: **Cambiar al próximo idioma**, **Cambiar al teclado braille** contraído o no contraído, **Actualizar la posición de los puntos**, **Revisar gestos**, **Abrir instructivo** y **Configuración**.

En los campos que no tienen una acción propia o que tienen una acción de enviar, como los campos de mensaje de Telegram, WhatsApp y Mensajes, Enviar texto presiona el botón de enviar que está junto al campo y, con **Mantener el teclado abierto después de enviar** activado, el teclado braille se queda abierto para el siguiente mensaje. En otros campos, o cuando no hay botón de enviar, Enviar texto realiza la acción del campo, como buscar o siguiente, o presiona Intro, y oculta el teclado braille para que el foco pueda avanzar.

Cuando deslizas hacia otro control antes de que se abra el teclado braille, SandFly devuelve el foco al campo de texto antes de cada comando, así que el movimiento del cursor y la edición se aplican al campo de texto.

#### Cambiar los gestos del teclado braille {#braille-keyboard-gestures}

1. Ve a **Braille** > **Teclado braille** > **Gestos**.
2. Elige un grupo: **Controles básicos**, **Movimiento del cursor**, **Selección y edición de texto** o **Revisión de texto**.
3. Elige una acción y luego **Cambiar gesto**, **Restablecer valores predeterminados** o **Quitar gesto**.
4. Con **Cambiar gesto**, se abre el teclado braille. Haz el gesto nuevo y vuelve a hacerlo para confirmar. Para cancelar, desliza con dos dedos hacia abajo.
5. Un diálogo ofrece también el gesto reflejado para la acción. Elige **Usar gesto duplicado** u **Omitir**.

Un deslizamiento desde un punto, como **Deslizar hacia la derecha desde el punto 4**, es un deslizamiento con un dedo que empieza donde un toque escribe ese punto. Para asignarle uno a una acción, elige la acción, luego **Deslizar desde un punto**, luego la dirección, como **Deslizar hacia la derecha**, y el punto, como **Deslizar hacia la derecha desde el punto 4**. Si el gesto ejecuta otra acción u otro comando, SandFly pregunta si se reemplaza. Los deslizamientos desde un punto no tienen ninguna acción hasta que les asignes una. Un deslizamiento desde un punto que tiene una acción la ejecuta en lugar del deslizamiento solo; el deslizamiento solo conserva su acción desde los demás puntos. Esto también se aplica a los gestos con una mano y en los comandos braille.

Si el gesto ya ejecuta otra acción, SandFly anuncia esa acción; vuelve a hacer el gesto para reemplazarla. **Restablecer todos los gestos** devuelve a cada acción su gesto predeterminado y quita los comandos de SandFly de los gestos.

Cualquier deslizamiento con uno a cuatro dedos, deslizamiento desde un punto o deslizamiento con uno a tres dedos mientras mantienes puntos de la otra mano también puede ejecutar cualquier comando de SandFly, en el teclado braille y en los comandos braille. Asigna un gesto a un comando en cualquiera de estos lugares:

- **Braille** > **Teclado braille** > **Gestos** > **Comandos de SandFly**: elige **Agregar comando**, elige el comando y luego haz el gesto dos veces. Elige un comando de la lista para cambiar su gesto, asignarle un deslizamiento desde un punto, cambiar su comando o quitarlo.
- **Comandos** > un comando > **Gestos braille**: elige **Agregar gesto braille** y haz el gesto en los comandos braille, que se abren para eso. Consulta [](#commands).

Un gesto con un comando ya no ejecuta la acción del teclado braille que tenía. Con un diseño de pauta o con **Formar celdas punto a punto** activado, los gestos con una mano tienen sus propios comandos.

#### Actualizar la posición de los puntos {#braille-keyboard-dot-positions}

Al actualizar la posición de los puntos, SandFly los coloca donde se apoyan tus dedos. Las posiciones se guardan para cada diseño.

- Mantén seis dedos sobre la pantalla (ocho con braille de ocho puntos) durante 2 segundos.
- O elige **Actualizar la posición de los puntos** en **Opciones del teclado braille** y sigue los pasos para cada mano.
- Con **Braille** > **Teclado braille** > **Actualizar la posición de los puntos con una mano y luego con la otra** activado, mantén tres dedos de una mano sobre la pantalla durante al menos 0.4 segundos, luego apoya los tres dedos de la otra mano y deja los seis quietos durante 0.65 segundos. Puedes empezar con cualquiera de las dos manos. Con braille de ocho puntos, usa cuatro dedos de cada mano. Seis dedos que se apoyan juntos, o que se levantan antes, escriben una celda. Esto solo funciona mientras **Incluir todos los puntos presionados** está desactivado, que no es lo predeterminado. La opción está activada de forma predeterminada.

Con **Braille** > **Teclado braille** > **Actualizar la posición de los puntos al escribir** activado, cada celda escrita mueve un poco los puntos hacia donde se apoyan tus dedos, así los puntos siguen a las manos que se desplazan mientras escribes. Las posiciones se guardan y se usan la próxima vez. La opción está activada de forma predeterminada.

- Un toque mueve los puntos solo cuando está claramente más cerca de su propio punto que de cualquier otro. Cuando un dedo se desplazó lo suficiente como para escribir el punto equivocado, actualiza la posición de los puntos.
- Los puntos no salen de la pantalla, no quedan a menos de un punto de distancia entre sí y no cambian de orden de forma que cambien sus números.
- Solo las celdas escritas mueven los puntos. Los gestos, los toques mantenidos y el instructivo no.

#### Puntos que siguen la forma en que sostienes el dispositivo {#braille-keyboard-orientation}

SandFly registra cómo sostuviste el dispositivo en alto la última vez, todo el tiempo que la pantalla está encendida, igual que la rotación automática.

- En el modo de pantalla alejada, los puntos siguen la forma en que sostienes el dispositivo.
- En el modo de mesa, al apoyar el dispositivo en horizontal se conserva el lado con el que lo sostenías en alto, incluso desde antes de que se abriera el teclado, y al girarlo sobre la mesa los puntos giran con él.
- En un teléfono, los puntos giran cuando el puerto de carga pasa a tu otro lado. Después de un cuarto de giro intermedio, SandFly anuncia "Puerto de carga hacia ti" o "Puerto de carga en dirección contraria a ti".
- En una tablet o un plegable abierto, los puntos giran por cuartos de giro, incluso al revés.

SandFly anuncia dónde está el puerto de carga cuando cambia el modo y después de cada giro, como "Modo sobre la mesa, puerto de carga a la izquierda".

Para que los puntos se queden orientados como están, mantén los puntos 4, 5 y 6 y desliza hacia arriba. SandFly anuncia "Orientación bloqueada". Haz lo mismo otra vez para desbloquear. Hay un bloqueo para cada tamaño de pantalla y modo, así que puedes bloquear un plegable de una forma cuando está cerrado y de otra cuando está abierto.

También puedes configurar los bloqueos en **Braille** > **Teclado braille** > **Bloqueo de orientación en el modo de pantalla alejada** y **Bloqueo de orientación en el modo de mesa**: **Desbloqueada**, o el lado del puerto de carga, como **Puerto de carga a la izquierda**. En un teléfono, el puerto puede estar a la izquierda o a la derecha; en una tablet, también hacia abajo o hacia arriba en el modo de pantalla alejada, y hacia ti o en dirección contraria en el modo de mesa. Una tablet cuya orientación natural es horizontal muestra rotaciones de pantalla en su lugar, como **Rotación de pantalla 90°**. Estas opciones cambian los bloqueos del tamaño de pantalla en uso, cerrado o abierto, y el gesto cambia los mismos bloqueos.

Cuando apoyas un teléfono en horizontal después de sostenerlo en alto, SandFly supone que la pantalla estaba hacia ti, salvo que hayas escrito en el modo de pantalla alejada. Se supone que una tablet o un plegable abierto sostenido en vertical tiene la pantalla hacia ti, y que uno sostenido de costado la tiene hacia el otro lado, como al escribir con la pantalla alejada. Si sostienes o apoyas de pie una tablet con la pantalla hacia ti, desactiva **Braille** > **Teclado braille** > **Pantalla de la tablet en posición vertical orientada en dirección contraria a ti**. Así, una tablet sostenida en alto en cualquier posición usa el diseño de mesa con la pantalla hacia ti, con los pulgares en el borde inferior. La opción está activada de forma predeterminada y también es un control de lectura, en el grupo **Pantalla** de **Controles de lectura**.

Limitaciones:

- Un teléfono que se abre apoyado en horizontal, y que no se sostuvo en alto desde que se encendió la pantalla, sigue la rotación de la pantalla y, con la rotación automática desactivada, espera el puerto de carga a la izquierda. Girarlo sobre la mesa, o bloquear la orientación, lo corrige.
- Se supone que un teléfono sostenido en alto con la pantalla alejada y apoyado en horizontal sin escribir tiene la pantalla hacia ti. Bloquear la orientación lo corrige.
- Los giros sobre la mesa requieren un sensor de vector de rotación de juego. Los dispositivos sin ese sensor siguen la forma en que se sostienen en alto.
- Registrar cómo se sostiene el dispositivo mantiene el acelerómetro en funcionamiento mientras la pantalla está encendida.

#### Bordes ignorados {#braille-keyboard-ignored-edges}

Para que las manos que sostienen el dispositivo no escriban, configura un ancho para cada borde del teclado braille en el grupo **Bordes ignorados** de **Braille** > **Teclado braille**: **Borde superior**, **Borde inferior**, **Borde izquierdo** y **Borde derecho**, desde **Desactivado** hasta 3 cm. Un dedo que se apoya dentro de esa distancia del borde se ignora hasta que se levanta, aunque se mueva hacia adentro: no escribe puntos, no hace ningún gesto y no cuenta entre los dedos de un gesto, un toque mantenido o una actualización de la posición de los puntos. Los demás dedos escriben como siempre. Los cuatro están desactivados de forma predeterminada.

Los bordes se nombran según cómo sostienes el dispositivo, igual que los deslizamientos: el borde superior es aquel hacia el que va un deslizamiento hacia arriba.

- En el modo de pantalla alejada, el borde izquierdo está a tu izquierda tal como sostienes el dispositivo, que es el lado derecho de la pantalla visto de frente.
- En el modo de mesa, el borde inferior es el más cercano a ti.
- En los modos de pauta y punzón, los bordes son los de la pantalla tal como se ve.
- Cuando los puntos giran con el dispositivo, los bordes giran con ellos.

No se aplican los anchos que, sumados, cubren todo el ancho o toda la altura del teclado.

#### Idiomas de braille {#braille-keyboard-languages}

- **Idiomas**: las tablas braille que pueden usar el teclado y las pantallas braille. Elige **Agregar un idioma** para agregar una. El braille japonés necesita un diccionario de unos 15 MB, que SandFly descarga cuando agregas el idioma. **Rumano** es braille no contraído de 6 puntos: puntos 46 para mayúscula, puntos 56 para palabra en mayúsculas, puntos 3456 para signo de número, puntos 2356 para paréntesis, y signos UEB para los operadores; **Braille para PC rumano de 8 puntos** usa una celda de 8 puntos por carácter. **Indonesio** sigue el estándar indonesio, con Tusing como braille contraído: punto 6 para mayúscula, puntos 3456 para signo de número, punto 2 para separador de miles y puntos 46 para coma decimal. **Afrikáans** sigue el Código Braille Unificado de Sudáfrica: el braille no contraído es UEB de grado 1, y el braille contraído tiene las contracciones del afrikáans. **Georgiano** es braille no contraído de 6 puntos con puntos 3456 para signo de número. **Agregar un idioma** > **Braille Unicode**, al final de la lista, tiene **Braille Unicode** y **Braille Unicode de 8 puntos**, que escriben cada celda como su carácter braille Unicode, como ⠞ para los puntos 2, 3, 4 y 5; un espacio es la celda braille vacía U+2800, que SandFly lee como "celda braille vacía". Son solo para escribir y no se pueden elegir en **Idioma de lectura preferido** en las pantallas braille.
- **Idioma de escritura preferido**: la tabla con la que empieza el teclado.
- **Grado de braille preferido**: **Braille contraído** o **Braille no contraído**. El predeterminado es no contraído.

Para cambiar al siguiente idioma mientras escribes, mantén los puntos 4, 5 y 6 y desliza hacia abajo. SandFly activa o desactiva el braille contraído según como estaba la última vez que usaste ese idioma, y anuncia el idioma y el grado. La voz cambia a tu primer perfil de voz en ese idioma, si tienes uno, y vuelve a **Predeterminado de SandFly** cuando el nuevo idioma no tiene ninguno. El braille Unicode mantiene la voz en uso. Consulta [](#speech). El eco de teclado de los caracteres que escribes y borras se lee con la voz del idioma de la tabla, cuando el idioma está en **Voz** > **Voces por idioma** y **Cambiar de idioma automáticamente** está activado. Consulta [](#speech-voices-by-language).

**Braille** > **Teclado braille** > **Idiomas** > **Tablas importadas** muestra las tablas braille de liblouis que importaste desde archivos, y los archivos que incluyen. Cada tabla es un idioma del teclado braille y de las pantallas braille.

1. Elige **Importar desde archivo**.
2. Selecciona la tabla, un archivo `.ctb`, `.utb` o `.tbl`, junto con los archivos `.cti`, `.uti` y `.dis` que incluye y que no son tablas de liblouis incluidas en la app.

SandFly compila cada tabla con liblouis antes de importar los archivos, y no importa ninguno si una tabla incluye un archivo que falta o que no compila. Una tabla importada nueva se agrega a **Idiomas**. Para volver a agregarla después de quitarla, elige **Agregar un idioma** > **Tablas importadas**. Importar un archivo con el nombre de un archivo importado lo reemplaza. Un archivo puede tener como máximo 4 MB, y puede haber como máximo 30 tablas, 200 archivos y 32 MB en total. No se importa una tabla que liblouis tarda más de 2 minutos en compilar. Una tabla grande puede tardar un minuto o más en compilarse la primera vez que la usa el teclado braille o una pantalla braille después de que se inicia SandFly. Para borrar una tabla o un archivo, elígelo y luego **Eliminar**.

La tabla toma el nombre de su línea `#-display-name:` o, si no la tiene, el nombre del archivo sin la extensión. Una tabla con `#+dots: 8` usa el teclado de ocho puntos, una con `#+contraction: full` o `#+contraction: partial` se escribe como braille contraído, y una con `#+language:` cambia la voz y el idioma del teclado como las demás tablas. Las tablas importadas no forman parte de las copias de seguridad de la configuración.

#### Caracteres braille personalizados {#braille-keyboard-custom-characters}

**Braille** > **Teclado braille** > **Caracteres braille personalizados** muestra caracteres o textos que se escriben con las celdas braille que eliges, cada uno para una tabla braille. Una entrada tiene prioridad sobre las reglas de la tabla, en el teclado braille y en una pantalla braille, tanto para escribir como para el braille que se muestra.

1. Elige **Agregar carácter**.
2. Ingresa el **Carácter o texto**.
3. Ingresa los **Puntos** de cada celda, con las celdas separadas por guiones, como `2356` o `456-2356`.
4. Elige la **Tabla braille**.

Volver a ingresar un carácter para la misma tabla reemplaza la entrada anterior. Las reglas de la tabla que abarcan más celdas, como las contracciones, y las reglas para caracteres dentro de números todavía pueden tener prioridad. **Exportar a archivo** e **Importar desde archivo** guardan y leen la lista como un archivo de elementos; consulta [](#api-item-files).

#### Buscar emojis {#braille-keyboard-emoji}

1. Mantén los puntos 4, 5 y 6 y desliza hacia la derecha.
2. Escribe palabras del nombre del emoji en braille no contraído del idioma del teclado. SandFly lee cada carácter y el primer emoji cuyo nombre contiene todas las palabras, con la cantidad de coincidencias. Un carácter que no deja ningún emoji se descarta.
3. Desliza hacia abajo o hacia arriba para ir al emoji siguiente o anterior. Desliza hacia la derecha para poner un espacio entre palabras, y hacia la izquierda para borrar.
4. Desliza con dos dedos hacia la derecha para insertar el emoji. La búsqueda queda abierta para otro.

Cualquier otro gesto cierra la búsqueda. Los nombres son los nombres de Unicode CLDR en el idioma de la tabla braille, o en inglés cuando CLDR no tiene ninguno. No se ofrecen variantes de tono de piel, y una búsqueda encuentra como máximo 100 emojis.

#### Dictar {#braille-keyboard-dictate}

1. Mantén el punto 4 y desliza hacia la derecha. Suena un tono y empieza la grabación.
2. Habla.
3. Mantén el punto 4 y vuelve a deslizar hacia la derecha. Suena un segundo tono y SandFly escribe el texto en el cursor, después del braille escrito hasta ese momento.

El teclado braille se queda abierto. El dictado usa la configuración de **Escritura** > **Dictado**; consulta [](#typing-dictate). Para cambiar el gesto, ve a **Braille** > **Teclado braille** > **Gestos** > **Controles básicos** > **Dictar**.

#### Sugerencias de autocompletado {#braille-keyboard-suggestions}

Algunas apps muestran sugerencias para el texto que escribes, como los contactos filtrados por el nombre escrito en el campo de destinatario de Mensajes, la lista desplegable de un campo, o las sugerencias de autocompletar y de datalist en las páginas web. El teclado braille las tapa, así que tiene gestos para ellas:

| Gesto | Acción |
| --- | --- |
| Mantener los puntos 5 y 6, deslizar hacia abajo | Siguiente sugerencia de autocompletado |
| Mantener los puntos 5 y 6, deslizar hacia arriba | Sugerencia de autocompletado anterior |
| Mantener los puntos 5 y 6, deslizar hacia la derecha | Elegir sugerencia de autocompletado |

Los gestos de siguiente y anterior leen la sugerencia. En la primera o la última sugerencia, SandFly la vuelve a leer. **Elegir sugerencia de autocompletado** escribe en el campo el braille escrito hasta ese momento, hace clic en la sugerencia a la que te moviste, o en la primera, y la lee. Si no hay sugerencias, SandFly anuncia "No hay sugerencias de autocompletado". Mantener los puntos 2 y 3 funciona igual.

Con **Braille** > **Teclado braille** > **Sugerencias de palabras** activado, los mismos gestos recorren sugerencias de palabras donde la app no muestra sugerencias de autocompletado: correcciones y palabras más largas para la palabra que escribes, como "teclado" para "tecl", tomadas de las listas de palabras del teclado de SandFly. **Elegir sugerencia de autocompletado** escribe en el campo el braille escrito hasta ese momento, pone la sugerencia de palabra a la que te moviste, o la primera, en lugar de la palabra, seguida de un espacio, y la lee. Donde la app muestra sugerencias de autocompletado, los gestos recorren esas. **Sugerencias de palabras** está desactivado de forma predeterminada.

Con **Braille** > **Teclado braille** > **Sugerencias de palabra siguiente** también activado, después de una palabra y un espacio, o al inicio de una oración, los gestos recorren las palabras que tienen más probabilidad de venir después, como "gracias" después de "muchas", y **Elegir sugerencia de autocompletado** escribe la palabra con un espacio después. Necesita el modelo de contexto del idioma, que viene con el diccionario descargado: configura **Escritura** > **Ortografía** > **Corrector ortográfico** en **Diccionario descargado** y elige **Descargar diccionario**. **Sugerencias de palabra siguiente** está desactivado de forma predeterminada.

Las sugerencias de palabras usan la lista de palabras del idioma de escritura en braille, o el **Idioma de la lista de palabras** cuando es el mismo idioma, como inglés (Reino Unido) con braille inglés unificado. Los idiomas de escritura en braille sin lista de palabras no tienen sugerencias de palabras. Se aplica la configuración del corrector ortográfico de **Escritura** > **Ortografía**. Las sugerencias de palabras no se usan en campos de contraseña, dirección de correo electrónico, dirección web ni números, ni en los campos marcados para no mostrar sugerencias. Consulta [](#keyboards-word-suggestions).

Cuando la cantidad de sugerencias cambia mientras escribes, SandFly la anuncia, como "3 sugerencias de autocompletado". Para desactivarlo, desactiva **Braille** > **Teclado braille** > **Anunciar sugerencias de autocompletado**. Está activado de forma predeterminada.

SandFly toma como sugerencias una ventana emergente sobre la app, como una lista desplegable, o si no, la primera lista que hay después del campo de texto en su ventana. Solo se puede llegar a las sugerencias que están en la pantalla; la cantidad anunciada puede incluir algunas que están más abajo en la lista. Para cambiar los gestos, ve a **Braille** > **Teclado braille** > **Gestos** > **Controles básicos**.

#### Abreviaturas {#braille-keyboard-abbreviations}

Con **Braille** > **Teclado braille** > **Expandir abreviaturas** activado, un espacio o una línea nueva escritos después de una abreviatura ponen en su lugar el texto que representa, y SandFly dice el texto. La abreviatura se compara con el texto al que se tradujo el braille, no con las celdas, así que funciona en braille no contraído y contraído con cualquier tabla braille. Puede haber puntuación en medio: almt. seguido de un espacio escribe el texto seguido de ". ". **Expandir abreviaturas** está desactivado de forma predeterminada.

Para deshacer una expansión, desliza hacia la izquierda, el gesto predeterminado para borrar, justo después. La abreviatura vuelve tal como se escribió, con el espacio o la línea nueva, y SandFly dice "almt, expansión deshecha". **Enviar texto** deja como se escribió una abreviatura al final del texto.

**Braille** > **Teclado braille** > **Abreviaturas** abre la lista de abreviaturas del teclado SandFly, que también está en **Escritura** > **Teclado físico** > **Abreviaturas**: las abreviaturas que agregas ahí funcionan con los dos teclados. Se expanden como en el teclado SandFly, incluidas las reglas para las mayúsculas; consulta [](#keyboards-abbreviations). No se usan las contracciones UEB del teclado SandFly, ya que las tablas braille tienen las suyas. Las abreviaturas no se usan en campos de contraseña, dirección de correo electrónico, dirección web ni números, ni en los campos marcados para no mostrar sugerencias.

#### Otras opciones del teclado braille {#braille-keyboard-settings}

En **Braille** > **Teclado braille**:

- **Intercambiar los puntos de la izquierda y la derecha**: los puntos 1, 2 y 3 cambian de lugar con los puntos 4, 5 y 6. Desactivado de forma predeterminada.
- **Intercambiar los puntos superiores e inferiores**: el punto 1 cambia de lugar con el punto 3, y el punto 4 con el punto 6. Desactivado de forma predeterminada. Puedes activar los dos intercambios.
- **Sonidos al escribir**: reproduce un sonido para cada carácter, y un sonido para el espacio, otro para borrar y otro para la línea nueva, con el volumen de sonido de SandFly. Un tema de sonido puede reemplazarlos. Desactivado de forma predeterminada. Consulta [](#sound).
- **Decir "Enviando texto"**: anuncia "Enviando texto" cuando envías texto con un deslizamiento con dos dedos hacia arriba. Activado de forma predeterminada.
- **Mantener el teclado abierto después de enviar**: el teclado braille se queda abierto después de que Enviar texto presiona el botón de enviar junto al campo. Si está desactivado, el teclado se oculta después de cada Enviar texto. Desactivado de forma predeterminada.
- **Anunciar sugerencias de autocompletado**: anuncia la cantidad de sugerencias de autocompletado de la app cuando cambia. Activado de forma predeterminada. Consulta [](#braille-keyboard-suggestions).
- **Sugerencias de palabras**: los gestos de sugerencias de autocompletado recorren correcciones y palabras más largas para la palabra escrita donde la app no muestra sugerencias. Desactivado de forma predeterminada. Consulta [](#braille-keyboard-suggestions).
- **Sugerencias de palabra siguiente**: con **Sugerencias de palabras** activado, los gestos recorren las palabras que probablemente vengan después de una palabra y un espacio. Desactivado de forma predeterminada. Consulta [](#braille-keyboard-suggestions).
- **Expandir abreviaturas**: un espacio o una línea nueva después de una abreviatura de **Abreviaturas** ponen en su lugar el texto que representa. Desactivado de forma predeterminada. Consulta [](#braille-keyboard-abbreviations).
- **Abreviaturas**: las abreviaturas y el texto que representa cada una, la misma lista que en **Escritura** > **Teclado físico**. Consulta [](#braille-keyboard-abbreviations).
- **Volver al teclado anterior**: cuando ocultas el teclado braille con **Ocultar teclado**, o sales de su campo de texto, SandFly vuelve al teclado que usabas antes. **Cambiar al siguiente teclado** también vuelve a ese teclado. Enviar texto, apagar la pantalla y girar la pantalla no cambian el teclado. Vuelve a abrir el teclado braille con **Cambiar a teclado braille**. No se aplica mientras hay una pantalla braille conectada. Desactivado de forma predeterminada.
- **Poner mayúscula al inicio de las frases**: escribe en mayúscula la primera letra de una oración, al inicio de un campo, después de una línea nueva y después de un punto, un signo de interrogación o un signo de exclamación seguido de un espacio. No cambia los campos de contraseña, dirección de correo electrónico, dirección web ni números. Desactivado de forma predeterminada.

El teclado braille usa los mismos efectos de vibración que el resto de SandFly. Enviar texto vibra igual que cerrar o cambiar el teclado. Borrar un carácter tiene una vibración propia. Borrar en un campo vacío produce una vibración suave que se desvanece.

Mientras se muestra el teclado braille, los gestos solo ejecutan comandos que no abren ninguna ventana, como la navegación, los controles de lectura y **Dictar**, para que no se abra ninguna ventana sobre el teclado. Los comandos braille sí se abren sobre él. Consulta [](#braille-commands).

### Comandos braille {#braille-commands}

Los comandos braille te permiten ejecutar comandos de SandFly escribiendo celdas braille en la pantalla, igual que en el teclado braille. Desde los comandos braille también puedes buscar una app por su nombre, buscar texto en la pantalla y escribir en campos de texto. Los comandos braille requieren Android 11 o versiones posteriores y no están disponibles en los relojes.

#### Usar los comandos braille {#braille-commands-use}

Para mostrar los comandos braille, haz una de estas acciones:

- Ejecuta el comando **Comandos braille**, en el grupo **Braille** de **Comandos**. No tiene gesto predeterminado. Consulta [](#commands).
- En el teclado braille, mantén los puntos 4, 5 y 6 y desliza hacia la izquierda.

Suena un tono y SandFly anuncia "Comandos braille", con el nombre del perfil de comandos braille en uso. Los puntos cubren la pantalla, distribuidos como en el teclado braille. Escribe una celda para ejecutar su comando. Para una celda sin comando, SandFly anuncia "No hay ningún comando para" y los puntos.

Los comandos braille se quedan abiertos después de cada comando, hasta que deslizas con dos dedos hacia abajo o se apaga la pantalla. Un comando que abre un menú o un diálogo de SandFly sobre ellos los cierra. No se muestran sobre la pantalla de bloqueo.

Mantén los puntos 4, 5 y 6 y desliza hacia la izquierda para cambiar al siguiente modo: de los comandos braille a la búsqueda de apps, luego a la escritura cuando se está editando un campo de texto o, si no, de vuelta a los comandos braille.

En Android 13 y versiones posteriores, los puntos se quedan en la pantalla para escribir. Cuando un campo de texto acepta entrada, como después de activarlo con los puntos 3 6, SandFly anuncia "Escritura", y las celdas escriben en el campo con la tabla braille y el grado del teclado braille. Los gestos son los del teclado braille, y los gestos con comandos de SandFly los ejecutan; consulta [](#braille-keyboard-gestures). Cuando el campo deja de aceptar entrada, los comandos braille vuelven a aparecer. Los demás teclados en pantalla se quedan ocultos mientras se muestran los puntos, y el teclado en uso no cambia.

En Android 12 y versiones anteriores, la escritura cambia al teclado braille, y los comandos braille vuelven a aparecer cuando se cierra.

En los comandos braille, deslizar hacia la derecha y hacia la izquierda va al elemento siguiente y al anterior, deslizar hacia arriba y hacia abajo se mueve con el control de lectura, deslizar con tres dedos hacia la derecha y hacia la izquierda elige el control de lectura, y deslizar con tres dedos hacia arriba abre el menú de SandFly, según los gestos del teclado braille para espacio, borrar, el cursor, el nivel de detalle y las opciones.

Las celdas predeterminadas son las combinaciones con Espacio de una pantalla braille sin Espacio, así que una celda ejecuta lo mismo que Espacio con los mismos puntos en una pantalla. Consulta [](#braille-displays-commands). Las celdas predeterminadas son:

| Celda | Comando |
| --- | --- |
| Punto 1 | **Elemento anterior** |
| Punto 4 | **Siguiente elemento** |
| Puntos 1 2 | **Atrás** |
| Puntos 1 6 | **Buscar texto anterior** |
| Puntos 2 3 | **Control de lectura anterior** |
| Puntos 2 5 | **Buscar texto siguiente** |
| Puntos 2 6 | **Mover el control de lectura hacia abajo o hacia adelante** |
| Puntos 3 4 | **Búsqueda directa** |
| Puntos 3 5 | **Mover el control de lectura hacia arriba o hacia atrás** |
| Puntos 3 6 | **Activar** |
| Puntos 4 5 | **Presionar Tab** |
| Puntos 5 6 | **Siguiente control de lectura** |
| Puntos 1 2 3 | **Enfocar el primer elemento en pantalla** |
| Puntos 1 2 4 | **Buscar texto** |
| Puntos 1 2 5 | **Inicio** |
| Puntos 1 3 4 | **Abrir el menú de SandFly** |
| Puntos 1 3 5 | **Desplazarse hacia adelante** |
| Puntos 1 5 6 | **Reproducir o pausar contenido** |
| Puntos 2 3 4 | **Activar o desactivar la voz** |
| Puntos 2 4 5 | **Presionar Mayús+Tab** |
| Puntos 2 4 6 | **Desplazarse hacia atrás** |
| Puntos 3 5 6 | **Mantener presionado** |
| Puntos 4 5 6 | **Enfocar el último elemento en pantalla** |
| Puntos 1 2 3 4 | **Todas las apps** |
| Puntos 1 2 3 5 | **Recientes** |
| Puntos 1 2 5 6 | **Ventana anterior** |
| Puntos 1 3 4 5 | **Notificaciones** |
| Puntos 2 3 4 5 | **Siguiente ventana** |
| Puntos 1 2 3 4 5 | **Configuración rápida** |

**Buscar texto**, **Buscar texto siguiente**, **Buscar texto anterior** y **Activar** usan celdas que no ejecutan nada en una pantalla braille.

#### Buscar una app {#braille-commands-apps}

En la búsqueda de apps, escribe el nombre de una app en braille no contraído del idioma del teclado braille. SandFly anuncia la primera app cuyo nombre, o una palabra del nombre, empieza con esas letras, como "Calendario, 1 de 3". Una celda que no coincide con ninguna app se descarta, y SandFly anuncia "No hay apps".

- Desliza hacia abajo o hacia arriba para ir a la app siguiente o anterior.
- Desliza hacia la izquierda para borrar la última celda, y desliza con dos dedos hacia la izquierda para borrar todo.
- Desliza con dos dedos hacia arriba para abrir la app, o desliza con tres dedos hacia arriba para abrirla en pantalla dividida. Si entraste a la búsqueda de apps desde los comandos braille, los comandos braille vuelven a aparecer sobre la app.
- Desliza hacia la derecha para ver los accesos directos de la app, los que muestra mantener presionado su ícono en la pantalla principal, como un mensaje nuevo. SandFly anuncia el primer acceso directo, como "Redactar, 1 de 3", o "No hay accesos directos". Desliza hacia abajo o hacia arriba para ir al acceso directo siguiente o anterior, desliza con dos dedos hacia arriba para abrirlo y desliza hacia la izquierda para volver a la app. Escribir una celda también vuelve a la búsqueda de apps. Los accesos directos que una app agrega mientras se ejecuta aparecen como en los comandos de **Accesos directos de apps**; consulta [](#gestures-app-shortcuts).
- Mantén los puntos 4, 5 y 6 y desliza hacia abajo para cambiar al siguiente idioma del teclado braille, igual que en el teclado braille. Se borran las celdas escritas hasta ese momento.
- Desliza con dos dedos hacia abajo para cerrar.

La búsqueda de apps se cierra después de 15 segundos sin ningún toque. Para abrir la búsqueda de apps directamente, ejecuta **Escribir el nombre de una app en braille para abrirla**, en el grupo **Acciones del sistema** de **Comandos**. Para escribir el nombre de una app en un teclado físico, consulta [](#keyboards-app-search).

#### Buscar texto en la pantalla {#braille-commands-find}

**Buscar texto**, **Buscar texto siguiente** y **Buscar texto anterior** están en el grupo **Braille** de **Comandos**, y tienen celdas braille de forma predeterminada.

1. Ejecuta **Buscar texto**. SandFly anuncia "Escribe el texto que quieres buscar".
2. Escribe el texto en braille no contraído. Desliza hacia la derecha para un espacio, hacia la izquierda para borrar, y con dos dedos hacia la izquierda para borrar todo. Mantén los puntos 4, 5 y 6 y desliza hacia abajo para cambiar al siguiente idioma del teclado braille, lo que borra el texto escrito hasta ese momento.
3. Desliza con dos dedos hacia arriba o hacia la derecha. El foco se mueve al siguiente elemento que contiene el texto.

**Buscar texto** sigue desde la parte superior de la pantalla cuando llega al final, y SandFly anuncia "Desde el principio". **Buscar texto siguiente** y **Buscar texto anterior** vuelven a buscar el mismo texto, después o antes del elemento enfocado, sin volver a empezar. Cuando todavía no se encontró ningún texto, empiezan igual que **Buscar texto**. Desliza con dos dedos hacia abajo para salir sin buscar. SandFly conserva el texto hasta que se cierran los comandos braille.

#### Escribir un comando {#braille-commands-command-line}

**Escribir un comando en braille**, en el grupo **Acciones del sistema** de **Comandos**, ejecuta un comando por voz escrito en braille. No tiene gesto predeterminado, y puedes asignarle una celda braille. Consulta [](#braille-commands-cells).

1. Ejecuta **Escribir un comando en braille**. SandFly anuncia "Escribe un comando".
2. Escribe el comando en braille no contraído, como "llamar a Ana" o el nombre de una macro. Desliza hacia la derecha para un espacio, hacia la izquierda para borrar, y con dos dedos hacia la izquierda para borrar todo. Mantén los puntos 4, 5 y 6 y desliza hacia abajo para cambiar al siguiente idioma del teclado braille, lo que borra el texto escrito hasta ese momento.
3. Desliza con dos dedos hacia arriba o hacia la derecha. El comando se ejecuta igual que las mismas palabras dichas como comando por voz. Consulta [](#voice-commands-typed).

Desliza con un dedo hacia arriba para el comando escrito antes, y otra vez para los más antiguos, y desliza hacia abajo para los más recientes. SandFly conserva los últimos 20 comandos escritos en braille o en un teclado hasta que SandFly se detiene.

Desliza con dos dedos hacia abajo para cerrar sin ejecutar un comando, y SandFly anuncia "Entrada de comandos cerrada". Si empezaste desde los comandos braille, los comandos braille vuelven a aparecer en su lugar, también después de que se ejecuta el comando. La línea de comandos se cierra después de 15 segundos sin ningún toque.

#### Cambiar las celdas {#braille-commands-cells}

Ve a **Braille** > **Comandos braille**. La pantalla muestra cada celda con su comando, como "Puntos 1 2 5: Inicio".

- Para agregar una celda, elige **Agregar comando braille**, elige un grupo y un comando, y luego escribe la celda. SandFly muestra los puntos con los que escribirla.
- Para cambiar una celda, elígela y luego **Elegir comando**, **Cambiar celda braille** o **Quitar**.
- Si la celda ya ejecuta otro comando, un diálogo ofrece usarla para el comando nuevo. Elige **Reemplazar**.
- **Restablecer valores predeterminados**, que aparece después de cambiar las celdas, devuelve las celdas a sus valores predeterminados.

También puedes asignarle una celda a un comando desde su propia pantalla en **Comandos**, en la sección **Celdas braille**. Consulta [](#commands).

#### Comandos braille en apps y perfiles {#braille-commands-profiles}

Una celda ejecuta el comando del perfil de comandos braille en uso; si no tiene, el comando que le da la app en primer plano; y si tampoco, el comando predeterminado.

- **Comandos braille en aplicaciones**: elige **Agregar app**, elige una app y luego agrega celdas igual que para las predeterminadas. En una app, **Sin asignar** hace que una celda no ejecute su comando predeterminado. **Quitar app** quita la app y sus celdas, después de que lo confirmes si tiene más de una celda.
- **Perfiles de comandos braille**: elige **Agregar perfil de comandos braille**, ingresa un nombre y luego agrega celdas. En un perfil, elige **Cambiar nombre** o **Borrar perfil de comandos braille**.
- **Perfil de comandos braille en uso**: aparece cuando hay un perfil. Elige **Predeterminado** o un perfil.

Los comandos **Elegir perfil de comandos braille**, **Siguiente perfil de comandos braille** y **Perfil de comandos braille anterior** están en el grupo **Braille** de **Comandos**, y cada perfil tiene un comando **Usar el perfil de comandos braille** en el grupo **Perfiles de comandos braille**. Puedes asignarles gestos, teclas o celdas braille. Consulta [](#commands).

### Pantallas braille {#braille-displays}

SandFly muestra texto en pantallas braille y recibe comandos y escritura desde sus teclas. Es compatible con pantallas conectadas por Bluetooth o USB, y con pantallas que ofrecen otras apps.

En Android 13 y versiones posteriores, lo que escribes en la pantalla braille va al campo de texto enfocado con cualquier teclado en uso, y conectar una pantalla braille no cambia el teclado. En Android 12 y versiones anteriores, escribir en la pantalla braille necesita el teclado braille, y SandFly cambia a él cuando se conecta una pantalla braille.

#### Conectar una pantalla braille {#braille-displays-connect}

1. Ve a **Braille** > **Pantalla braille**.
2. Activa **Usar la pantalla braille**. Si SandFly necesita un permiso, como Dispositivos cercanos, o si el Bluetooth está desactivado, un banner en la parte superior indica qué hacer.
3. Activa el Bluetooth en la pantalla braille, o conéctala con un cable USB.
4. En **Dispositivos**, elige la pantalla braille y luego **Conectar**. Si no aparece en la lista, elige **Buscar un dispositivo nuevo**.

Una pantalla braille de la lista aparece como **Activo** cuando está conectada, **Guardado, disponible** o **Disponible** cuando se puede conectar, o **Guardado** cuando está fuera de alcance. Elige una pantalla guardada para **Desconectar** u **Olvidar** la pantalla. Con **Conectar automáticamente** activado, las pantallas guardadas se conectan cuando están cerca. Está activado de forma predeterminada.

En Android 15 y versiones posteriores, SandFly también se conecta a las pantallas que usan el estándar braille HID, por Bluetooth o USB. La lista muestra todos los dispositivos Bluetooth que ofrecen HID, así que pueden aparecer otros dispositivos HID, como teclados; al conectarse, SandFly comprueba que el dispositivo sea una pantalla braille. Un dispositivo USB que SandFly no conoce, pero que podría ser una pantalla braille HID, se conecta cuando se enchufa mientras **Usar la pantalla braille** está activado y no hay ninguna pantalla braille conectada; Android pide permitir que SandFly lo use. No se prueban los teclados ni los ratones.

Las pantallas EuroBraille son compatibles, incluidas b.note, b.note 2, b.book y b.book 2, con sus teclados y teclas de navegación.

#### Pantallas braille de varias líneas {#braille-displays-multi-line}

SandFly usa todas las filas de una pantalla braille con varias filas de celdas.

- **Canute 360** (USB) y las pantallas con varias filas que usan el estándar braille HID, como la Monarch: la fila superior es la línea braille. Las filas de abajo muestran el resto del elemento y luego los elementos que siguen en la pantalla, cada uno en una fila nueva. El desplazamiento avanza de a una página. Cuando se muestra el resto del elemento, desplazar hacia abajo mueve al primer elemento que la página no muestra completo. En una Canute, la tecla a la izquierda de una fila mueve al elemento de esa fila; la tecla de la fila superior activa el elemento. Back y Forward desplazan, Menu activa, Menu con Back o Forward mueve al elemento anterior o siguiente, y Refresh con Back o Forward mueve al principio o al final de la página. Help abre la ayuda de la pantalla braille, y Help con Back, Menu o Forward vuelve atrás, va a la pantalla principal o abre el menú de SandFly. El cursor no parpadea en una Canute, porque sus filas se actualizan lentamente.
- **Dot Pad** (USB o Bluetooth): la línea de texto braille es la línea braille. **Área gráfica de Dot Pad** configura lo que muestra el área de pines de arriba: **Texto**, el resto del elemento y los elementos que siguen, en 7 filas de braille, o **Imagen del elemento enfocado**, una imagen táctil del elemento enfocado tomada de la pantalla. Una Dot Pad se conecta por Bluetooth sin vincularse. Sus teclas de desplazamiento desplazan. De sus cuatro teclas de función, F1 y F4 mueven al elemento anterior y siguiente, F2 y F3 desplazan, F1 con F4 activa, y F2 con F3 vuelve atrás.

**Mostrar los elementos siguientes en pantallas de varias líneas** desactiva los elementos que siguen al enfocado, para que las demás filas muestren solo el resto del elemento. Activado de forma predeterminada.

Limitaciones: las imágenes se crean a partir de la pantalla solo por contraste, así que las fotos se ven como contornos y formas. Una Dot Pad sin línea de texto braille usa su área de pines como filas de texto. Las teclas de enrutamiento de las filas que no son la superior solo funcionan cuando la pantalla braille las informa.

#### Configuración de la pantalla braille {#braille-displays-settings}

En **Braille** > **Pantalla braille**, el grupo **Idiomas y comandos** tiene:

- **Idiomas**: las tablas braille en uso, compartidas con el teclado braille. Consulta [](#braille-keyboard-languages).
- **Idioma de lectura preferido** e **Idioma de escritura preferido**: las tablas para el texto que se muestra en la pantalla braille y para escribir en ella. Mientras escribes en braille Unicode, la pantalla braille muestra el texto del campo en el idioma de lectura.
- **Tabla braille secundaria**: una segunda tabla, de **Idiomas**, para los caracteres que la tabla del idioma de lectura no define, como los caracteres chinos en un texto en inglés. Las demás letras de la misma escritura en una palabra con uno de esos caracteres, como una palabra griega con acento, también se muestran con ella. Los campos de texto, la escritura y el teclado braille usan solo los idiomas de lectura y escritura. **Ninguna** de forma predeterminada.
- **Grado de braille preferido**: **Braille contraído** o **Braille no contraído**.
- **Mostrar sin contraer la palabra del cursor**: en braille contraído, muestra en braille no contraído la palabra del cursor de un campo de texto. Desactivado de forma predeterminada.
- **Código braille matemático**: **Nemeth** o **UEB técnico**, para las ecuaciones y el LaTeX en la pantalla braille. **Nemeth** de forma predeterminada cuando el idioma del dispositivo es inglés (Estados Unidos); si no, **UEB técnico**. Consulta [](#reading-math). Para recorrer una ecuación con las teclas de la pantalla braille, consulta [](#reading-math-explore).
- **Mostrar LaTeX como matemáticas**: muestra el LaTeX de los elementos que no son campos de texto como braille matemático, en Nemeth entre los indicadores de apertura y cierre del código Nemeth. Activado de forma predeterminada; desactivado, muestra los caracteres de LaTeX.
- **Mostrar las letras con estilo como letras simples**: muestra como letras simples las letras y los dígitos con estilo de caracteres Unicode, como las letras matemáticas en negrita, cursiva, caligráficas o de doble trazo (𝐁, 𝑥, ℝ), las letras de ancho completo, las letras en círculo y las ligaduras como ﬁ. Las tablas braille no tienen celdas para estos caracteres. Activado de forma predeterminada. Los campos de texto muestran su texto tal como es.
- **Comandos de la pantalla braille**: las teclas de cada comando. Consulta [](#braille-displays-keys).
- **Elementos de braille**: las abreviaturas que muestra la pantalla braille para los elementos de la pantalla, como "btn" para un botón o "lnk" para un vínculo.
- **Practicar comandos de la pantalla braille**: con una pantalla braille conectada, presiona una tecla para escuchar su comando.

El grupo **General** tiene:

- **Conectar automáticamente**: consulta [](#braille-displays-connect).
- **Ocultar el teclado en pantalla**: mantiene ocultos los demás teclados en pantalla mientras hay una pantalla braille conectada. En Android 12 y versiones anteriores, el teclado braille sigue mostrando su franja, porque lo que escribes en la pantalla braille llega a los campos de texto a través de él. Desactivado de forma predeterminada.
- **Mostrar la voz en la pantalla braille**: la pantalla braille muestra lo que dice SandFly en lugar del elemento enfocado, también mientras la voz está desactivada. La voz que se pone en cola en menos de 2 segundos se agrega a lo que se muestra; el resto de la voz lo reemplaza. Los campos de texto siguen mostrando su texto mientras escribes en ellos. El comando **Activar o desactivar Mostrar la voz en la pantalla braille**, en el grupo **Braille** de **Comandos**, lo activa y lo desactiva. Desactivado de forma predeterminada.
- **El braille sigue a**: con qué se mueve el foco braille, el elemento que muestra la pantalla braille. Consulta [](#braille-displays-object-navigation).
- **Desactivar la voz mientras hay una pantalla braille conectada**: la voz de SandFly se desactiva cuando se conecta una pantalla braille, y se vuelve a activar cuando se desconecta, salvo que hayas activado la voz mientras tanto. Desactivado de forma predeterminada.
- **Bloquear la pantalla táctil mientras hay una pantalla braille conectada**: la pantalla táctil se bloquea cuando se conecta una pantalla braille y se desbloquea cuando se desconecta, en Android 13 y versiones posteriores; consulta [](#touch-lock). El comando **Bloquear o desbloquear la pantalla táctil** y las dos teclas de volumen la desbloquean hasta que la pantalla braille se vuelve a conectar. Desactivado de forma predeterminada.
- **Formar celdas punto a punto**: cada vez que presionas teclas de puntos, sus puntos se agregan a una celda, o se quitan cuando se vuelven a presionar, y SandFly dice los puntos, como "Puntos 1 4". Espacio escribe la celda. El punto 7 borra una celda que se está formando; sin puntos, el punto 7 borra y el punto 8 presiona Intro como siempre. Espacio con puntos ejecuta su comando como siempre. Desactivado de forma predeterminada.
- **Decir el carácter de la tecla de enrutamiento**: en un campo de texto, una tecla de enrutamiento dice el carácter al que mueve el cursor. Desactivado de forma predeterminada; los campos de contraseña nunca se dicen.
- **Vista general de elementos**: consulta [](#braille-displays-item-overview).
- **Mostrar los elementos siguientes en pantallas de varias líneas** y **Área gráfica de Dot Pad**: consulta [](#braille-displays-multi-line).
- **Desplazamiento automático**: avanza la pantalla braille a una velocidad configurada. Presiona Espacio con los puntos 1, 2, 4, 5 y 6 para activarlo o desactivarlo, y el punto 4 o el punto 1 para que la duración sea más larga o más corta. **Ajuste automático de la duración en pantalla** cambia la duración según la longitud del texto, y **Duración en pantalla predeterminada** la configura.
- **Pantallas de otras aplicaciones**: consulta [](#braille-displays-other-apps).
- **Apps que usan la pantalla braille**: consulta [](#braille-display-for-apps).
- **Configuración avanzada**: **Invertir los botones de desplazar hacia arriba y hacia abajo**, **Texto en braille en pantalla**, **Duración del mensaje** (**Corto**, **Medio**, **Largo** o **Hasta descartarlo**, que deja un mensaje en la pantalla braille hasta que presionas una tecla), **El cursor parpadea cada** (de **Nunca** a 2 segundos; el valor predeterminado es 0.75 segundos), **Celda de estado** (consulta [](#braille-displays-status-cell)), **Ajuste de línea**, activado de forma predeterminada, que termina una línea antes de una palabra que no cabe y, si está desactivado, llena la pantalla braille, con el resto de la palabra en la línea siguiente (los campos de texto siempre mantienen las palabras enteras), **Puntos del cursor** (**Puntos 7 y 8**, **Punto 8** o **Todos los puntos**), **Puntos del cursor de revisión**, las mismas opciones para el cursor de revisión cuando **El braille sigue a** está en **Cursor de revisión** (**Todos los puntos** de forma predeterminada), **Mostrar el cursor en elementos no editables** (activado de forma predeterminada), **Mostrar mensajes del dispositivo**, que muestra en la pantalla braille mensajes como las notificaciones y las llamadas entrantes, y **Guardar mensajes del dispositivo**, que guarda una lista de ellos que se abre con Espacio y los puntos 1, 3, 4, 5 y 6.

El comando **Navegar a la conf. de pantalla braille**, en el grupo **Braille** de **Comandos**, abre esta configuración. Las combinaciones de teclas **Cambiar entre contraído (grado 2) y no contraído (grado 1)** y **Ocultar o mostrar braille en pantalla para pantallas braille** cambian el grado de braille y **Texto en braille en pantalla** desde un teclado físico. Consulta [](#appendix-keyboard-shortcuts).

#### Vista general de elementos {#braille-displays-item-overview}

**Vista general de elementos** muestra el elemento enfocado y los elementos que le siguen en la línea braille, cada uno en la cantidad de celdas que elijas, de **6 celdas por elemento** a **20 celdas por elemento**, con una celda en blanco entre los elementos. El desplazamiento va al elemento anterior o siguiente. Una tecla de enrutamiento sobre otro elemento mueve el foco a él; mantenida presionada, mantiene presionado el elemento. Los campos de texto y los mensajes se muestran como siempre. Las pantallas de varias líneas muestran en su lugar los elementos siguientes en sus filas. **Activar o desactivar la vista general de elementos**, en el grupo **Configuración de braille** de los comandos de la pantalla braille, la activa con la última cantidad de celdas; no tiene teclas hasta que se las asignes. Desactivada de forma predeterminada.

#### Celda de estado {#braille-displays-status-cell}

**Celda de estado**, en **Configuración avanzada**, muestra el estado de SandFly en una celda: **Extremo izquierdo** o **Extremo derecho** de la línea braille, que entonces tiene una celda menos para el texto. En una pantalla braille con celdas de estado, SandFly usa la primera celda de estado en su lugar. En una pantalla de varias líneas, la celda de estado está en la primera fila. Sus puntos:

| Punto | Significado |
| --- | --- |
| 1 | Más texto antes: desplazar hacia atrás muestra más del elemento |
| 4 | Más texto después: desplazar hacia adelante muestra más del elemento |
| 2 | El modo de navegación está activado |
| 5 | Braille contraído |
| 7 | La voz de SandFly está desactivada |
| 8 | Control, Alt o Mayús está activado para la siguiente tecla |

La tecla de enrutamiento de la celda de estado dice lo que significan sus puntos.

**Braille dividido**, en **Configuración avanzada**, muestra otro texto en una parte de la pantalla braille mientras el resto muestra la pantalla: **Voz**, lo que dice SandFly, o **Subtitulado instantáneo**, el final de los subtítulos de Subtitulado instantáneo a medida que cambian. Ocupa la mitad derecha de la línea braille, después de una celda con los puntos 4 5 6 8, o la última fila de una pantalla de varias líneas. Una tecla de enrutamiento sobre esa parte muestra la siguiente parte del texto y, después del final, su principio. Desactivado de forma predeterminada.

#### Foco braille y navegación de objetos {#braille-displays-object-navigation}

Los comandos de navegación de objetos recorren los elementos tal como los organiza la app, incluidos los contenedores que el foco de SandFly omite en otros casos: **Ir al objeto anterior** (Espacio con los puntos 1 7), **Ir al objeto siguiente** (Espacio con los puntos 4 7), **Ir al objeto contenedor** (Espacio con los puntos 3 7) e **Ir al primer objeto contenido** (Espacio con los puntos 6 7). Un contenedor sin texto se muestra como "Grupo" con su cantidad de elementos.

**El braille sigue a**, en la configuración de **Pantalla braille**, define con qué se mueve el foco braille:

- **Foco de SandFly**, el valor predeterminado: la pantalla braille muestra el foco de SandFly, y los comandos de navegación de objetos mueven el foco de SandFly.
- **Cursor de revisión**: la pantalla braille muestra la línea del cursor de revisión, con el cursor en su carácter; consulta [](#keyboards-review-cursor). Elemento o línea anterior y siguiente lo mueven por línea, Espacio con los puntos 2 y 5 por palabra, Espacio con los puntos 3 y 6 por carácter, y Espacio con los puntos 1 2 3 y 4 5 6 al principio y al final. Una tecla de enrutamiento lo mueve a ese carácter, y el punto 8 hace clic ahí. Desplazar más allá del final de la línea sigue en la línea siguiente. Cuando el foco de SandFly se mueve, el cursor de revisión vuelve a empezar ahí. Los campos de texto siguen mostrando su texto mientras escribes en ellos.
- **Navegación de objetos**: los comandos de navegación de objetos mueven el foco braille sin mover el foco de SandFly. Cuando el foco de SandFly se mueve, el foco braille se mueve a él.
- **Nada**: el foco braille se mueve solo con los comandos de la pantalla braille. Empieza donde está el foco de SandFly; el tacto, los gestos y los comandos de voz mueven el foco de SandFly sin cambiar la pantalla braille. **Elemento anterior**, **Siguiente elemento**, desplazar más allá de un elemento y las teclas de enrutamiento sobre otros elementos mueven el foco braille.

Mientras el foco braille está separado del foco de SandFly, el punto 8 activa el elemento que muestra la pantalla braille, y **Mantener presionado el elemento actual** lo mantiene presionado. **Mover el foco de SandFly al foco braille** y **Mover el foco braille al foco de SandFly**, en el grupo **Navegación de objetos** de los comandos de la pantalla braille, no tienen teclas hasta que se las asignes.

#### Espacio de trabajo braille {#braille-workspace}

El espacio de trabajo braille tiene notas, una calculadora, los mensajes del dispositivo, el historial de voz, el portapapeles, la hora y la batería, un temporizador y un cronómetro, los elementos de la pantalla, los subtítulos de Subtitulado instantáneo y las apps, solo en la pantalla braille. Mientras está abierto, la pantalla braille muestra el espacio de trabajo y sus teclas funcionan en él; la pantalla, los gestos táctiles y la voz funcionan como siempre. Espacio con los puntos 7 y 8 lo abre y lo cierra, desde cualquier lugar.

El espacio de trabajo se abre en un menú: **Notas**, **Calculadora**, **Mensajes del dispositivo**, **Historial de voz**, **Portapapeles**, **Hora y batería**, **Temporizador y cronómetro**, **Elementos en pantalla**, **Subtitulado instantáneo**, **Apps** y **Cerrar el espacio de trabajo braille**. En el menú y sus listas:

- Espacio con el punto 4 y Espacio con el punto 1 van al elemento siguiente y al anterior. El desplazamiento recorre un elemento largo, como un mensaje, y luego va al elemento siguiente o anterior; Espacio con los puntos 1 2 3 y Espacio con los puntos 4 5 6 van al primer y al último elemento.
- Una letra va al siguiente elemento que empieza con ella.
- El punto 8 o una tecla de enrutamiento elige el elemento. Espacio con los puntos 1 2 o el punto 7 vuelve atrás.
- En una pantalla de varias líneas, la primera fila muestra el elemento actual y cada fila de abajo el elemento siguiente. Una tecla de enrutamiento sobre una fila elige el elemento de esa fila.

**Notas** muestra **Nota nueva** y las notas braille, las mismas notas que en **Braille** > **Notas braille** (consulta [](#braille-notes)). Una nota se abre para editarla:

- Los puntos escriben como en un campo de texto, en tu idioma de escritura, contraído o no. El punto 7 borra, y el punto 8 empieza una línea nueva.
- Espacio con el punto 3 o el punto 6, el punto 2 o el punto 5, y los puntos 1 3 o los puntos 4 6 mueven el cursor por carácter, palabra o línea, que se dice. Espacio con los puntos 1 2 3 y Espacio con los puntos 4 5 6 van al principio y al final. Las teclas de enrutamiento mueven el cursor.
- Espacio con los puntos 1 2 4 busca texto: escríbelo y presiona el punto 8. Espacio con los puntos 2 5 y Espacio con los puntos 1 6 lo vuelven a buscar después y antes del cursor.
- Espacio con los puntos 1 4 copia la nota, o su texto seleccionado, y Espacio con los puntos 1 2 3 6 pega.
- Espacio con los puntos 1 2 4 5 6 activa el desplazamiento automático, que recorre la nota y se detiene al final; cualquier tecla lo detiene.
- Espacio con los puntos 1 3 5 6 deshace el último cambio, como la última palabra escrita o un borrado, y Espacio con los puntos 2 3 4 6 lo rehace.
- Una nota larga se muestra una página a la vez, de unos 1,000 caracteres, cortada al final de una línea; SandFly dice "Página 2 de 12" cuando se muestra otra página. Desplazar más allá del final o del principio de una página sigue en la página siguiente o anterior, y Espacio con los puntos 1 3 5 y Espacio con los puntos 2 4 6 avanzan y retroceden una página.
- Espacio con los puntos 1 3 4 abre el menú de la nota: **Agregar marcador** (o **Quitar marcador** en una línea que tiene uno), **Marcadores**, que los muestra por página y línea para ir a ellos, **Ir a la página**, que muestra las páginas por su primera línea, y **Borrar nota**, que pide **Conservar la nota** o **Borrar la nota**. Los marcadores se mueven con el texto a medida que lo editas.
- En una pantalla de varias líneas, la nota llena todas las filas, y el desplazamiento avanza por las filas mostradas.
- Una nota se abre donde estaba su cursor la última vez que saliste de ella, o en su principio cuando es larga y nueva en el espacio de trabajo.
- Espacio con los puntos 1 2 guarda la nota y vuelve a la lista. Una nota que se deja vacía se elimina.

**Calculadora** calcula la línea que escribes cuando presionas el punto 8, como `12*4+3`, y muestra y dice el resultado después de un signo igual: `+`, `-`, `*` o `x`, `/`, `^` para las potencias, `%`, `!`, paréntesis, fracciones, raíces cuadradas, π y e. Cuando **Código braille matemático** está en **Nemeth**, escribes el cálculo en código Nemeth, y la línea y su resultado se muestran en Nemeth; los signos de comparación necesitan un espacio a cada lado. Los cálculos se conservan hasta que se cierra el espacio de trabajo.

**Mensajes del dispositivo** muestra los mensajes del dispositivo de la última hora, del más reciente al más antiguo, cuando **Guardar mensajes del dispositivo** está activado. Los mensajes que llegan mientras el espacio de trabajo está abierto se muestran en la pantalla braille cuando **Mostrar mensajes del dispositivo** está activado; una tecla los descarta.

**Historial de voz** muestra las últimas 100 cosas que dijo SandFly, de la más reciente a la más antigua, salvo los campos de contraseña. Lo que dice el espacio de trabajo mientras se muestra la lista no se agrega.

**Portapapeles** muestra el historial del portapapeles, del más reciente al más antiguo; elegir una entrada la vuelve a copiar, para pegarla en una nota con Espacio con los puntos 1 2 3 6.

**Hora y batería** muestra la hora, la fecha y el nivel de batería.

**Temporizador y cronómetro** tiene **Configurar un temporizador**: escribe los minutos, como 5, 1.5 o 90/60, y presiona el punto 8. Mientras el temporizador está en marcha, la lista muestra el tiempo restante, con una cuenta regresiva cada segundo, **Pausar el temporizador** (o **Reanudar el temporizador**) y **Cancelar el temporizador**. Cuando termina, SandFly dice "Temporizador finalizado" y lo muestra en la pantalla braille, también con el espacio de trabajo cerrado. **Iniciar el cronómetro**, **Detener el cronómetro**, **Reanudar el cronómetro** y **Restablecer el cronómetro** miden el tiempo de algo; la lista muestra el tiempo del cronómetro, que avanza cada segundo. Los dos siguen en marcha mientras el espacio de trabajo está cerrado.

**Elementos en pantalla** muestra los elementos de la pantalla en orden de lectura, a partir del elemento enfocado. Elegir uno cierra el espacio de trabajo y mueve el foco a él.

**Subtitulado instantáneo** muestra los subtítulos de Subtitulado instantáneo de Android a medida que cambian: el final de los subtítulos que cabe en la pantalla braille, en todas las filas de una pantalla de varias líneas. Activa Subtitulado instantáneo en la configuración de Android, o con el botón de Subtitulado instantáneo debajo de los controles de volumen. Los subtítulos no se dicen. Espacio con los puntos 1 2 o el punto 7 vuelve atrás.

**Fijar la hora**, en **Hora y batería**, y **Fijar el temporizador** y **Fijar el cronómetro**, en **Temporizador y cronómetro**, mantienen ese tiempo en el **Extremo izquierdo** o el **Extremo derecho** de la línea braille, con una celda en blanco entre él y el texto, también mientras el espacio de trabajo está cerrado, hasta que eliges **Dejar de fijar** o SandFly se detiene. Se fija un solo tiempo a la vez, y se actualiza a medida que cambia; el temporizador se muestra solo mientras está configurado. Una tecla de enrutamiento sobre el tiempo fijado pausa o reanuda el temporizador o el cronómetro, o dice la hora y la fecha. En una pantalla de varias líneas, está en la primera fila, igual que la celda de estado.

**Apps** muestra las apps. Elegir una cierra el espacio de trabajo y abre la app en la pantalla.

El espacio de trabajo dice cada elemento que muestra. Cerrarlo, o desconectar la pantalla braille, guarda la nota que se está editando.

#### Comandos de la pantalla braille {#braille-displays-commands}

Los comandos se ejecutan con Espacio y puntos, que pueden incluir los puntos 7 y 8. Los comandos son los mismos en todas las pantallas braille con teclado braille. Los puntos sin Espacio escriben en los campos de texto. Fuera de los campos de texto:

- El punto 7 borra, y el punto 8 presiona Intro o activa el elemento.
- En el modo de navegación, una letra va al siguiente elemento de su tipo, como los puntos 1 2 5 para el siguiente encabezado. Con el punto 7, va al anterior.

Los comandos predeterminados son:

| Teclas | Comando |
| --- | --- |
| Espacio con el punto 1 | **Elemento anterior** |
| Espacio con el punto 2 | **Palabra anterior** |
| Espacio con el punto 3 | **Carácter anterior** |
| Espacio con el punto 4 | **Siguiente elemento** |
| Espacio con el punto 5 | **Palabra siguiente** |
| Espacio con el punto 6 | **Carácter siguiente** |
| Espacio con los puntos 1 2 | **Atrás** |
| Espacio con los puntos 1 3 | **Línea anterior** |
| Espacio con los puntos 1 4 | **Copiar texto** |
| Espacio con los puntos 1 5 | **Dejar de leer** |
| Espacio con los puntos 2 3 | **Control de lectura anterior** |
| Espacio con los puntos 2 4 | **Cambiar al siguiente idioma de escritura** |
| Espacio con los puntos 2 6 | **Mover el enfoque de navegación hacia delante o ajustar el control de lectura hacia arriba** |
| Espacio con los puntos 3 4 | **Abrir búsqueda directa** |
| Espacio con los puntos 3 5 | **Mover el enfoque de navegación hacia atrás o ajustar el control de lectura hacia abajo** |
| Espacio con los puntos 4 5 | **Presionar Tab** |
| Espacio con los puntos 4 6 | **Línea siguiente** |
| Espacio con los puntos 5 6 | **Siguiente control de lectura** |
| Espacio con los puntos 1 2 3 | **Parte superior de la página o principio del texto** |
| Espacio con los puntos 1 2 5 | **Ir a la página de inicio** |
| Espacio con los puntos 1 2 6 | **Fila anterior** |
| Espacio con los puntos 1 3 4 | **Abrir menú de SandFly** |
| Espacio con los puntos 1 3 5 | **Desplazarse hacia adelante** |
| Espacio con los puntos 1 3 6 | **Cortar texto** |
| Espacio con los puntos 1 4 5 | **Borrar una palabra** |
| Espacio con los puntos 1 4 6 | **Cambiar al siguiente teclado** |
| Espacio con los puntos 1 5 6 | **Reproducir o detener contenido multimedia** |
| Espacio con los puntos 2 3 4 | **Activar o desactivar la voz de SandFly** |
| Espacio con los puntos 2 3 5 | **Seleccionar el carácter anterior** |
| Espacio con los puntos 2 3 6 | **Columna anterior** |
| Espacio con los puntos 2 4 5 | **Presionar Mayús+Tab** |
| Espacio con los puntos 2 4 6 | **Desplazarse hacia atrás** |
| Espacio con los puntos 2 5 6 | **Seleccionar el carácter siguiente** |
| Espacio con los puntos 3 4 5 | **Fila siguiente** |
| Espacio con los puntos 3 4 6 | **Columna siguiente** |
| Espacio con los puntos 3 5 6 | **Mantener presionado el elemento actual** |
| Espacio con los puntos 4 5 6 | **Parte inferior de la página o final del texto** |
| Espacio con los puntos 1 2 3 4 | **Abrir todas las apps** |
| Espacio con los puntos 1 2 3 5 | **Abrir apps recientes** |
| Espacio con los puntos 1 2 3 6 | **Pegar texto** |
| Espacio con los puntos 1 2 4 5 | **Cambiar entre modo contraído y sin contraer** |
| Espacio con los puntos 1 2 4 6 | **Abrir la configuración de la pantalla braille** |
| Espacio con los puntos 1 2 5 6 | **Ventana anterior** |
| Espacio con los puntos 1 3 4 5 | **Abrir notificaciones** |
| Espacio con los puntos 1 3 4 6 | **Ingresar al modo de navegación o salir de él** |
| Espacio con los puntos 1 3 5 6 | **Cambiar al siguiente idioma de lectura** |
| Espacio con los puntos 1 4 5 6 | **Abrir los comandos de la pantalla braille** |
| Espacio con los puntos 2 3 4 5 | **Siguiente ventana** |
| Espacio con los puntos 2 3 4 6 | **Abrir la configuración de SandFly** |
| Espacio con los puntos 2 3 5 6 | **Seleccionar todo el texto** |
| Espacio con los puntos 2 4 5 6 | **Seleccionar del cursor al final del cuadro de texto** |
| Espacio con los puntos 3 4 5 6 | **Seleccionar del cursor al comienzo del cuadro de texto** |
| Espacio con los puntos 1 2 3 4 5 | **Abrir la Configuración rápida** |
| Espacio con los puntos 1 2 3 4 6 | **Editar etiqueta personalizada** |
| Espacio con los puntos 1 2 3 5 6 | **Seleccionar la palabra anterior** |
| Espacio con los puntos 1 2 4 5 6 | **Activar o desactivar el desplazamiento automático** |
| Espacio con los puntos 1 3 4 5 6 | **Mostrar mensajes recientes del dispositivo** |
| Espacio con los puntos 2 3 4 5 6 | **Seleccionar la palabra siguiente** |
| Espacio con los puntos 1 2 3 4 5 6 | **Desactivar la pantalla braille** |
| Espacio con los puntos 7 8 | **Abrir o cerrar el espacio de trabajo braille** |
| Espacio con los puntos 1 7 | **Ir al objeto anterior** |
| Espacio con los puntos 4 7 | **Ir al objeto siguiente** |
| Espacio con los puntos 3 7 | **Ir al objeto contenedor** |
| Espacio con los puntos 6 7 | **Ir al primer objeto contenido** |

Espacio con los puntos 4 5 presiona Tab, y Espacio con los puntos 2 4 5 presiona Mayús+Tab. Consulta [](#commands-keyboard-keys) para las demás teclas, y para Control, Alt y Mayús. Espacio con los puntos 1 6, 2 5, 3 6 y 1 2 4 no ejecutan nada hasta que les asignas un comando.

En braille contraído, una palabra se traduce cuando escribes Espacio. **Traducir ahora el braille escrito**, en el grupo **Edición de texto**, traduce lo que escribiste hasta ese momento sin escribir Espacio. No tiene teclas hasta que se las asignes.

**Bloquear o desbloquear las teclas de la pantalla braille**, en el grupo **Controles básicos**, bloquea las teclas de la pantalla braille, para que no ejecuten nada hasta que vuelvas a ejecutar el comando, por ejemplo mientras llevas la pantalla braille. Las teclas se desbloquean cuando la pantalla braille se vuelve a conectar. El comando no tiene teclas hasta que se las asignes.

Para cambiar las teclas de cualquier comando, consulta [](#braille-displays-keys).

#### Elegir las teclas de un comando {#braille-displays-keys}

1. Conecta la pantalla braille.
2. Ve a **Braille** > **Pantalla braille** > **Comandos de la pantalla braille**.
3. Elige un grupo y luego un comando.
4. Elige **Cambiar teclas** y presiona las teclas nuevas en la pantalla braille: una de sus teclas, Espacio con puntos o, en las pantallas EuroBraille, Retroceso con puntos.

Si las teclas ya ejecutan otro comando, un diálogo ofrece moverlas al comando nuevo; el otro comando queda sin teclas. Cada combinación con Espacio, y cada tecla o conjunto de teclas de la pantalla braille, como una barra basculante o una dirección de una palanca, es una tecla propia, así que asignarle otro comando deja como están las demás teclas de su comando. **Restablecer** devuelve a un comando sus teclas predeterminadas, y **Restablecer todas las teclas** lo hace con todos los comandos.

**Comandos de SandFly** muestra los comandos que ejecutan los gestos, como **Abrir el menú de SandFly**, **Notificaciones** o **Leer desde la parte superior**, por grupo, para que puedas asignar teclas de la pantalla braille a cada uno. **Macros** y **Scripts** muestran primero sus grupos, como cada carpeta de macros y cada app. Los comandos sin teclas en la pantalla braille conectada aparecen con "Sin teclas".

Las teclas de desplazamiento y de enrutamiento no se pueden cambiar, salvo la palanca derecha hacia la izquierda y hacia la derecha en las pantallas EuroBraille, y el pad de navegación hacia la izquierda y hacia la derecha en Orbit Reader y Orbit Writer. Las teclas sin Espacio siguen escribiendo sus puntos en los campos de texto. Intro y el punto 8 solo empiezan una línea nueva en los campos de varias líneas, como los campos de mensaje; en otros campos, como los de búsqueda, presionan Intro.

En las pantallas EuroBraille, Retroceso con puntos no ejecuta nada hasta que le asignas un comando. Las teclas de enrutamiento del cursor mueven el cursor y activan elementos. Presionar la palanca derecha activa, y moverla hacia la izquierda y hacia la derecha desplaza. En la palanca izquierda, la izquierda y la derecha mueven por carácter, y arriba y abajo, por palabra.

En las pantallas Papenmeier BRAILLEX con interruptores, como los modelos EL y Elba, conectadas por USB, los interruptores izquierdo y derecho definen lo que hace la barra mientras un interruptor está empujado hacia atrás o hacia adelante. Con los dos interruptores en el centro, o los dos empujados fuera de él, la barra mantiene sus comandos habituales.

| Interruptor | Barra arriba y abajo 1 | Barra arriba y abajo 2 | Barra izquierda y derecha 1 | Barra izquierda y derecha 2 |
| --- | --- | --- | --- | --- |
| Interruptor izquierdo hacia atrás | **Mover el enfoque de navegación hacia atrás o ajustar el control de lectura hacia abajo** y hacia delante | **Control de lectura anterior** y **Siguiente control de lectura** | Encabezado anterior y siguiente | Control anterior y siguiente |
| Interruptor izquierdo hacia adelante | **Abrir búsqueda directa** y **Mostrar mensajes recientes del dispositivo** | **Abrir los comandos de la pantalla braille** y **Abrir la configuración de la pantalla braille** | **Carácter anterior** y **Carácter siguiente** | **Palabra anterior** y **Palabra siguiente** |
| Interruptor derecho hacia atrás | **Línea anterior** y **Línea siguiente** | **Desplazarse hacia atrás** y **Desplazarse hacia adelante** | **Ventana anterior** y **Siguiente ventana** | **Parte superior de la página o principio del texto** y **Parte inferior de la página o final del texto** |
| Interruptor derecho hacia adelante | **Presionar Flecha hacia arriba** y **Presionar Flecha hacia abajo** | **Presionar Re Pág** y **Presionar Av Pág** | **Presionar Flecha hacia la izquierda** y **Presionar Flecha hacia la derecha** | **Presionar Inicio** y **Presionar Fin** |

Cada posición de la barra con un interruptor es una tecla propia en **Comandos de la pantalla braille**, como "BarUp1+LeftSwitchRear".

En Orbit Reader y Orbit Writer, el centro del pad de navegación activa, la izquierda y la derecha desplazan, y arriba y abajo mueven por línea. Cada una de las cinco teclas se puede asignar por separado de las demás teclas de su comando.

#### Pantallas de otras apps {#braille-displays-other-apps}

Una app puede darle a SandFly una pantalla braille a la que SandFly no puede conectarse por su cuenta, como las teclas y celdas integradas de un anotador braille. SandFly la usa como una pantalla conectada. También funciona una pantalla con teclas y sin celdas.

SandFly usa una pantalla braille de una app solo después de que lo permites. Cuando SandFly encuentra una de esas apps, muestra el diálogo "¿Permitir que" (app) "sea una pantalla braille para SandFly?", con la advertencia de que la app podrá leer todo lo que se muestra en braille y controlar el dispositivo. Elige **Permitir** o **No permitir**. **Braille** > **Pantalla braille** > **Pantallas de otras aplicaciones** muestra estas apps, para permitir o dejar de permitir cada una. Mientras SandFly usa una, una notificación indica qué app es.

Una pantalla braille conectada por Bluetooth o USB tiene prioridad. SandFly usa una pantalla braille de una app solo mientras no hay otra pantalla conectada.

**Reflejar la pantalla en uso**, al principio de **Pantallas de otras aplicaciones**, muestra las celdas de la pantalla braille en uso en todas las demás pantallas braille de apps al mismo tiempo, y sus teclas también funcionan. Cada una muestra tantas celdas como tiene; el desplazamiento sigue a la pantalla en uso. Desactivado de forma predeterminada. SandFly conecta una sola pantalla braille por Bluetooth o USB a la vez.

Para desarrolladores, la API se describe en [](#api-braille-display).

#### Apps que usan la pantalla braille {#braille-display-for-apps}

Una app puede usar la pantalla braille conectada con su propio BRLTTY, como LinDeck, que le da la pantalla braille al lector de pantalla de su escritorio Linux. Mientras la app tiene la pantalla braille, SandFly no la usa, y la app recibe las teclas de la pantalla braille igual que BRLTTY en una computadora, con las asignaciones de teclas de su propio lector de pantalla.

SandFly le presta la pantalla braille a una app solo después de que lo permites. La primera vez que una app la pide, SandFly muestra la notificación "¿Permitir que" (app) "use tu pantalla braille?". Abre una advertencia de que la app recibirá todas las teclas que se presionen en la pantalla braille, incluido lo que escribes. Elige **Permitir** o **No permitir**. **Braille** > **Pantalla braille** > **Apps que usan la pantalla braille** muestra estas apps, para permitir o dejar de permitir cada una.

SandFly recupera la pantalla braille cuando la app la devuelve o se detiene, y mientras el dispositivo está bloqueado.

Para desarrolladores, la API se describe en [Usar la pantalla braille desde otra app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Notas braille {#braille-notes}

Las notas braille son notas de texto guardadas en SandFly, para escribirlas y leerlas con una pantalla braille o el teclado braille. Ve a **Braille** > **Notas braille** en la configuración de SandFly, o ejecuta **Abrir las notas braille**: un comando de SandFly del grupo **Braille** de **Comandos**, y un comando de la pantalla braille del grupo **Controles básicos**. Ninguno de los dos tiene gesto ni teclas hasta que se los asignes.

- **Nota nueva** abre una nota vacía.
- **Abrir un archivo** crea una nota a partir de un archivo de texto o un archivo BRF de hasta 2 MB. Un archivo BRF se muestra en la pantalla braille con sus celdas, sin traducción. Sus líneas se unen donde se cortaron solo para ajustarse a su longitud de línea, para que el texto se ajuste a las celdas de tu pantalla braille; los párrafos, las líneas en blanco y las líneas con sangría se quedan como están, y se quitan los saltos de página.
- Cada nota aparece en la lista por su primera línea, con la hora en que cambió por última vez.

Una nota es un campo de texto, que se guarda cuando sales de él. Una nota que se deja vacía se elimina. El menú **Más opciones** tiene **Compartir**, que envía el texto a otra app, **Compartir como BRF**, que lo envía como un archivo BRF en el idioma de lectura y el grado de braille de la pantalla braille, y **Borrar**. **Compartir como BRF** pide **Celdas por línea** y **Líneas por página** (0 para no tener saltos de página), 40 y 25 la primera vez, y luego los números que elegiste la última vez; las líneas se cortan entre palabras.

### Diccionario braille y diccionario de símbolos {#braille-dictionaries}

**Braille** > **Diccionario braille** cambia el texto en una pantalla braille, como un símbolo por una palabra, o deja texto fuera de la pantalla braille. Sus entradas son independientes del diccionario de voz, que cambia cómo se lee el texto en voz alta.

1. Elige **Agregar un reemplazo**.
2. Ingresa el **Texto** y, en **Pronunciar como**, lo que se debe mostrar en su lugar. Deja **Pronunciar como** vacío para dejar el texto fuera de la pantalla braille.
3. Para usar la entrada solo en una app, elige **Todas las apps** en **App** y luego la app.
4. Elige **Solo palabras completas** o **Expresión regular** si hace falta. Consulta [](#speech-regular-expressions).
5. Elige **Aceptar**.

Las entradas se aplican en orden. Igual que en el diccionario de voz, la pantalla muestra **Todas las apps** y cada app que tiene entradas, con la cantidad de entradas. Elige una para abrir sus entradas. El texto que se está escribiendo y las pantallas de los diccionarios de voz, de símbolos y braille se muestran tal como son. **Exportar a archivo** e **Importar desde archivo** guardan y leen la lista.

**Braille** > **Diccionario de símbolos** abre la misma lista que **Voz** > **Diccionario de símbolos**: símbolos o secuencias de símbolos que se reemplazan en la voz y en una pantalla braille, como un punto reemplazado por un espacio. Una entrada coincide con su texto exacto en cualquier lugar, incluso justo después de una palabra, y se aplica después del diccionario braille. Consulta [](#speech).
