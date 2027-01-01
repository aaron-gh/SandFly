## Explorar y leer la pantalla {#reading}

SandFly lee el elemento que tiene el foco de SandFly. Mueves el foco al tocar la pantalla, al deslizar, con un teclado o con una pantalla braille, y SandFly lee cada elemento al que se mueve. Este capítulo describe cómo moverte por la pantalla, leer el texto por partes, leer de forma continua y desplazarte, y enumera la configuración de la pantalla **Navegación**.

Los gestos de este capítulo son los del diseño de gestos predeterminado, **Gestos de SandFly**. Si **Gestos** > **Diseño de gestos** está en **Gestos de VoiceOver**, algunos gestos son distintos. Para ver todos los gestos predeterminados, consulta [](#appendix-gestures). Para cambiar los gestos, consulta [](#gestures).

### Foco de SandFly {#reading-focus}

El foco de SandFly es el elemento que SandFly lee y sobre el que actúa. Un rectángulo en la pantalla muestra dónde está; para cambiar su aspecto, consulta [](#display).

El foco de SandFly es distinto del foco de entrada, que es el elemento que recibe lo que escribes con un teclado. Los campos de texto, y algunos contenidos web, pueden tener el foco de entrada mientras el foco de SandFly está en otro lugar.

Un elemento puede ser un botón, una línea de texto, una fila de una lista, una imagen o cualquier otra cosa que muestre una app. Las apps deciden cómo se dividen sus pantallas en elementos. Cuando un elemento contiene otro texto, SandFly lo lee todo como un solo elemento, salvo que **Navegación** > **Enfocar por separado el texto dentro de los elementos** tenga una opción distinta de **Desactivado**. Los botones sin etiqueta dentro de un elemento se omiten, salvo que **Navegación** > **Enfocar los botones sin etiqueta dentro de los elementos** esté activado. Consulta [](#reading-navigation-settings).

Un elemento más alto que la pantalla, que contiene encabezados y no tiene texto, estado ni acciones propios, como una respuesta larga en ChatGPT, se lee como un documento: sus encabezados y párrafos reciben el foco en el orden en que están en el elemento. Activar un párrafo activa el elemento.

### Exploración táctil {#reading-explore}

Toca la pantalla y mueve el dedo. SandFly enfoca y lee el elemento que está debajo del dedo. Cuando el dedo pasa por una parte vacía de la pantalla, SandFly reproduce un sonido.

Después de que tocas la pantalla, SandFly espera un momento para distinguir un gesto de un toque antes de enfocar el elemento que está debajo del dedo. Para cambiar esta espera, ve a **Tocar** > **Retraso del foco**. El valor predeterminado es 0.1 segundos. La configuración táctil se describe en [](#touch).

- Tocar entre los íconos de la pantalla principal no lee la página, como "Pantalla principal 1 de 2". Deslizar sí llega a ella.
- Una ventana de pantalla en pantalla, como un video que se reproduce sobre la pantalla principal, es un solo elemento, que lleva el nombre de la app y "pantalla en pantalla". Los controles de la ventana son acciones de ese elemento. Al tocar se sigue llegando a cada control.

### Moverse entre elementos {#reading-move}

- Para ir al elemento siguiente, desliza hacia la derecha.
- Para ir al elemento anterior, desliza hacia la izquierda.

Los elementos se leen en el orden que les da la app, que suele ser de arriba a la izquierda hacia abajo a la derecha. Cuando el elemento siguiente de una lista está fuera de la pantalla, SandFly desplaza la lista. Consulta [](#reading-scroll).

Los deslizamientos no entran en la barra de estado ni en la barra de navegación. Llegas a ellas al tocar o con el control de lectura **Ventanas**. Los deslizamientos desde la app no entran en el teclado en pantalla; consulta [](#typing).

Al final de la pantalla, un deslizamiento más allá del último elemento se detiene ahí y reproduce un sonido. El siguiente deslizamiento va al primer elemento. Para cambiar esto, consulta [](#reading-wrap).

Estos comandos van a los extremos de la pantalla. No tienen gesto de forma predeterminada:

- **Enfocar el primer elemento en pantalla**
- **Enfocar el último elemento en pantalla**

Para asignar un gesto o una combinación de teclas a un comando, consulta [](#commands).

#### Navegación circular {#reading-wrap}

Con **Navegación** > **Navegación circular** activada, que es la opción predeterminada, un deslizamiento más allá del último elemento va al primero, y un deslizamiento antes del primero va al último. El elemento se lee con el sonido de **Navegación circular**. Consulta [](#sound-navigation-sounds).

- **Navegación** > **Detenerse en el último elemento antes de volver al principio**: el primer deslizamiento más allá del último o del primer elemento se detiene ahí con el sonido de final, y solo el siguiente deslizamiento da la vuelta. Activada de forma predeterminada. No tiene efecto mientras **Navegación circular** está desactivada.
- Con **Navegación circular** desactivada, cada deslizamiento o presión de tecla más allá del primer o el último elemento vuelve a leer el elemento con el sonido de final. Moverse por encabezado, vínculo o control en las apps también se detiene en los extremos. Las páginas web pueden seguir dando la vuelta por su cuenta.

**Navegación circular** también es un control de lectura, que puedes agregar en la pantalla **Controles de lectura** para activar o desactivar la navegación circular deslizando hacia arriba o hacia abajo. Consulta [](#reading-controls).

**Navegación** > **Navegación circular en los controles de lectura** define si los controles de lectura que recorren una lista de valores, como **Motor de voz**, **Dispositivo de salida de audio**, **Acciones**, **Direcciones y números** o **Modo de sonido**, pasan del último valor al primero. Cuando está desactivada, deslizar más allá del primer o el último valor vuelve a leer el valor con el sonido de final. Hasta que la cambies, sigue a **Navegación circular**, de modo que los elementos y los valores pueden dar la vuelta de forma distinta una vez que la configures.

### Activar un elemento {#reading-activate}

- Para activar el elemento enfocado, presiona dos veces en cualquier parte de la pantalla. Es el comando **Activar**.
- Para mantener presionado el elemento enfocado, como lo hace una presión prolongada, presiona dos veces y mantén presionado. Es el comando **Mantener presionado**.

Presionar dos veces y mantener presionado mantiene un toque sobre el elemento mientras el dedo siga apoyado. **Mantener presionado** ejecutado desde otro gesto, una tecla o un menú hace un clic largo en el elemento, salvo en un elemento de la app de inicio, donde mantiene un toque sobre el elemento durante el tiempo de una presión prolongada, para que las acciones rápidas de la app sigan abiertas.

Cuando está seleccionado el control de lectura **Acciones**, presionar dos veces realiza la acción elegida en él. Consulta [](#reading-controls).

Con **Escritura** > **Doble toque mueve el cursor al principio o al final** activado, presionar dos veces el campo de texto en el que escribes mueve el cursor al principio o al final del texto. Consulta [](#typing-double-tap-cursor).

**Activar** hace lo mismo que presionar dos veces en todos estos casos, sin importar si lo ejecuta un gesto, una combinación de teclas, un comando por voz, una pantalla braille o un script.

**Activar con un toque**, un comando sin gesto predeterminado, toca el centro del elemento enfocado en la pantalla, para los elementos que solo responden a un dedo sobre la pantalla. Requiere Android 11 o versiones posteriores; si no, el elemento se activa como siempre.

Para activar elementos al levantar el dedo o con un solo toque, consulta [](#touch).

### Controles de lectura {#reading-controls}

Un control de lectura define qué hace deslizar hacia arriba o hacia abajo. La mayoría de los controles de lectura se mueven por un tipo de elemento o de fragmento de texto, como **Encabezados** o **Palabras**. Otros cambian una opción, como **Velocidad de habla**.

- Para seleccionar el siguiente control de lectura, desliza hacia abajo y luego hacia arriba, desliza con tres dedos hacia la derecha o hacia abajo, o gira dos dedos en sentido horario.
- Para seleccionar el control de lectura anterior, desliza hacia arriba y luego hacia abajo, desliza con tres dedos hacia la izquierda o hacia arriba, o gira dos dedos en sentido antihorario.
- Para seleccionar el primer control de lectura de la lista en uso, asigna un gesto o una combinación de teclas a **Primer control de lectura**. No tiene ninguno de forma predeterminada.
- Para moverte con el control de lectura seleccionado, desliza hacia abajo para avanzar y hacia arriba para retroceder. Son los comandos **Mover el control de lectura hacia abajo o hacia adelante** y **Mover el control de lectura hacia arriba o hacia atrás**.
- Con el perfil de gestos **Controles de lectura**, deslizar hacia abajo y hacia arriba selecciona el control de lectura siguiente y el anterior, y deslizar hacia la derecha y hacia la izquierda se mueve con él. Consulta [](#gestures-profiles).
- En los controles de lectura que cambian un valor, como **Ajustar control deslizante**, **Ajustar valor** y **Velocidad de habla**, la dirección del deslizamiento define el cambio, sin importar cuál de los dos comandos ejecute el deslizamiento: deslizar hacia arriba o hacia la derecha aumenta el valor, y deslizar hacia abajo o hacia la izquierda lo disminuye. Esto se aplica a los deslizamientos rectos con uno a cuatro dedos. Con un idioma que se escribe de derecha a izquierda, deslizar hacia la izquierda aumenta el valor y deslizar hacia la derecha lo disminuye, salvo que **Gestos** > **Reflejar gestos en idiomas de derecha a izquierda** esté desactivado. Con otros gestos, combinaciones de teclas y comandos de pantalla braille, **Mover el control de lectura hacia arriba o hacia atrás** aumenta el valor y **Mover el control de lectura hacia abajo o hacia adelante** lo disminuye.
- El control de lectura **Desplazamiento** también sigue la dirección de un deslizamiento recto: deslizar hacia arriba o hacia la derecha desplaza hacia adelante, y deslizar hacia abajo o hacia la izquierda desplaza hacia atrás. Con un idioma que se escribe de derecha a izquierda, deslizar hacia la izquierda desplaza hacia adelante y deslizar hacia la derecha desplaza hacia atrás, salvo que **Reflejar gestos en idiomas de derecha a izquierda** esté desactivado. Con otros gestos, combinaciones de teclas y comandos de pantalla braille, **Mover el control de lectura hacia arriba o hacia atrás** desplaza hacia adelante y **Mover el control de lectura hacia abajo o hacia adelante** desplaza hacia atrás.

SandFly lee el nombre de cada control de lectura al seleccionarlo. Deslizar hacia la derecha y hacia la izquierda se mueve por elemento, sea cual sea el control de lectura seleccionado, salvo con **Filas y columnas** en una tabla.

Los controles de lectura que solo corresponden a algunos elementos, como **Acciones** en un elemento con acciones o **Filas y columnas** en una tabla, aparecen en la lista solo donde se aplican. **Controles de lectura** > **Cambiar el control de lectura automáticamente**, activada de forma predeterminada, selecciona ese tipo de control de lectura cuando el foco pasa a un elemento que lo usa, como **Acciones**, **Ajustar control deslizante**, **Ajustar valor** o **Revisión de texto**, y vuelve a seleccionar el control de lectura anterior cuando el foco se va. Desactívala para conservar el control de lectura que seleccionaste. En las tablas, **Filas y columnas** se selecciona así solo con **Navegación** > **Cambiar a navegación de tablas en las tablas** activada.

La pantalla **Controles de lectura** define qué controles de lectura están en la lista y en qué orden. También tiene listas de controles de lectura, controles de lectura personalizados y las letras de **Escribir la letra de un control de lectura**, un comando que selecciona un control de lectura por la letra que escribes en la pantalla, como H para **Encabezados**. Se describen en [](#commands).

De forma predeterminada, la lista tiene estos controles de lectura de navegación: **Caracteres**, **Palabras**, **Líneas**, **Párrafos**, **Encabezados**, **Vínculos**, **Controles**, **Búsqueda directa** y, en las tablas, **Filas y columnas**. Puedes agregar los demás en la pantalla **Controles de lectura**.

#### Leer el texto por partes {#reading-text}

Estos controles de lectura recorren el texto del elemento enfocado y luego pasan al elemento siguiente o anterior:

- **Caracteres**: un carácter a la vez.
- **Palabras**: una palabra a la vez.
- **Líneas**: una línea a la vez.
- **Oraciones**: una oración a la vez. Una oración termina en un signo de puntuación de fin de oración, incluidos los chinos 。！？, y al final de una línea. En las páginas web, una oración que continúa en otro elemento, como un vínculo dentro de ella, se lee por partes. No está en la lista de forma predeterminada ni está disponible en el modo de selección. Los comandos **Oración siguiente** y **Oración anterior**, de la categoría **Navegación por texto**, se mueven por oración sin el control de lectura.
- **Párrafos**: un párrafo a la vez.

En un campo de texto que se está editando, estos controles de lectura mueven el cursor, y los deslizamientos se quedan en el campo. Para editar texto, consulta [](#typing). Los gestos de un perfil de gestos, como **Navegación por texto**, también se quedan en el texto del elemento enfocado. Consulta [](#gestures-profiles).

SandFly también recorre el texto que una app dibuja por su cuenta y que no deja recorrer a los lectores de pantalla, como los mensajes de Telegram. En ese texto, una línea termina en un salto de línea.

#### Moverse por tipo de elemento {#reading-kinds}

Estos controles de lectura van al elemento siguiente o anterior de un tipo. Desliza hacia abajo para ir al siguiente y hacia arriba para ir al anterior.

- **Navegación predeterminada**: un elemento a la vez, como al deslizar hacia la derecha y hacia la izquierda. No está en la lista de forma predeterminada.
- **Encabezados**, **Vínculos** y **Controles**: encabezados, vínculos y elementos que puedes usar, como botones y campos de texto. Funcionan en las apps y en las páginas web. Con **Vínculos**, deslizar hacia abajo desde un elemento que tiene vínculos va a su primer vínculo antes que a los elementos que le siguen.
- **Ventanas**: otras ventanas de la pantalla, como los controles de volumen o la barra de navegación. No está en la lista de forma predeterminada.
- **Contenedores**: sale del contenedor actual al siguiente o al anterior. Los contenedores son listas, cuadrículas, vistas desplazables, barras de herramientas, barras de pestañas, barras de navegación, barras de búsqueda y paneles. Una barra dentro de otra, como una barra de búsqueda en una barra de herramientas, cuenta como una sola. Retroceder va al inicio del contenedor anterior, salvo en las páginas web. No está en la lista de forma predeterminada.
- **Navegación vertical**: el elemento de abajo o de arriba. Consulta [](#reading-vertical).
- **Marcadores**: los elementos que marcaste en la pantalla. Consulta [](#reading-place-markers). No está en la lista de forma predeterminada.
- **Búsqueda directa**: los resultados de la última búsqueda en la pantalla. Consulta [](#reading-search).
- **Desplazamiento**: desplaza la lista hacia adelante cuando deslizas hacia arriba o hacia la derecha, y hacia atrás cuando deslizas hacia abajo o hacia la izquierda. Cuando una lista no responde al desplazamiento, SandFly le envía un deslizamiento. No está en la lista de forma predeterminada.

Los controles de lectura de **Navegación por elementos** y **Niveles de encabezado** en la pantalla **Controles de lectura**, como **Puntos de referencia**, **Botones**, **Editar campos**, **Listas** y **Tablas**, se mueven por los elementos de las páginas web y también funcionan en las apps. Consulta [](#web).

**Controles de lectura** > **Enlaces y Controles solo en contenido web**, desactivada de forma predeterminada, quita **Vínculos** y **Controles** de la lista fuera del contenido web. Los gestos y las combinaciones de teclas para ir al vínculo o al control siguiente o anterior siguen funcionando en todas partes.

#### Moverse por texto o por elemento sin un control de lectura {#reading-navigation-commands}

Puedes asignar un gesto o una combinación de teclas para ir al carácter, la palabra, la línea, el párrafo, el encabezado, el vínculo, el control, el punto de referencia, el botón, la casilla de verificación, el botón de opción, el campo de edición, el cuadro combinado, el elemento enfocable, el gráfico, la lista, el elemento de lista, la tabla, el vínculo visitado, el vínculo no visitado o el encabezado de un nivel determinado, siguiente o anterior. Estos movimientos no cambian el control de lectura seleccionado. En la lista de comandos de un gesto, están en **Navegación por texto** y **Navegación por elemento**. Consulta [](#gestures).

### Controles deslizantes {#reading-sliders}

**Ajustar control deslizante** mueve un control deslizante un paso a la vez, con un deslizamiento, una combinación de teclas, un comando de pantalla braille o las teclas de volumen con **Las teclas de volumen ajustan los controles deslizantes** activada. La pantalla **Navegación** tiene estas opciones en **Controles deslizantes**:

- **Paso del control deslizante**: **Como lo define la app** (la opción predeterminada; un control deslizante estándar de Android se mueve un 5% de su rango), **1%** o **Paso más pequeño del rango**: 1 en un control deslizante de números enteros y 1% en los demás. **1%** y **Paso más pequeño del rango** se aplican a los controles deslizantes cuyo valor SandFly puede definir; los demás usan el paso de la app.
- **Omitir pasos que no cambian el valor**: después de un paso que deja igual el valor leído, SandFly da más pasos en la misma dirección hasta que el valor cambia, el control deslizante llega al final de su rango o se dan 200 pasos. Un toque o un cambio de foco lo detiene. Desactivada de forma predeterminada.

**Ingresar valor**, en las acciones de un control deslizante cuyo valor SandFly puede definir, abre un campo para un valor entre el mínimo y el máximo que se muestran. En un control deslizante que se lee como porcentaje, como un control de volumen que se lee como 30%, el campo muestra ese porcentaje y acepta un porcentaje de 0 a 100, como 30 o 12.5.

### Leer de forma continua {#reading-continuous}

SandFly puede leer todos los elementos, uno tras otro, y desplazar las listas por el camino:

- **Leer desde la parte superior**: lee desde el primer elemento de la pantalla.
- **Leer a partir del elemento enfocado**: lee desde el elemento enfocado. Está en el menú de SandFly de forma predeterminada.
- **Leer a partir del elemento enfocado por control de lectura**: lee desde el elemento enfocado y luego solo los elementos del control de lectura seleccionado, como cada encabezado o cada vínculo. Un control de lectura que no se mueve entre elementos de un tipo lee todos los elementos.

Estos comandos están en la categoría de comandos **Lectura** y no tienen gesto de forma predeterminada. Puedes ejecutarlos desde el menú de SandFly, que se abre al presionar con tres dedos, o asignarlos a un gesto o a una combinación de teclas. Consulta [](#commands).

Mientras SandFly lee de forma continua:

- Desliza hacia la derecha o hacia la izquierda para saltar al elemento siguiente o volver al anterior. La lectura continúa desde ahí.
- Presiona las teclas de volumen para cambiar el volumen de la voz.
- Para dejar de leer, toca la pantalla o usa otro gesto.

La primera vez que inicias la lectura continua, SandFly muestra **Cómo funciona el modo lectura continua**. Para mostrarlo cada vez, selecciona **Mostrar siempre este mensaje**.

SandFly mantiene la pantalla encendida mientras lee. Consulta [](#speech-stop).

### Desplazarse {#reading-scroll}

Deslizar hacia la derecha y hacia la izquierda desplaza las listas por sí solo cuando el elemento siguiente está fuera de la pantalla. También puedes desplazarte tú:

- Para desplazarte hacia adelante, desliza hacia la derecha y luego hacia la izquierda. Es **Desplazarse hacia adelante**.
- Para desplazarte hacia atrás, desliza hacia la izquierda y luego hacia la derecha. Es **Desplazarse hacia atrás**. En la parte superior de una lista, **Desplazarse hacia atrás** tira de la lista hacia abajo, lo que la actualiza en la mayoría de las apps. Tirar requiere Android 13 o versiones posteriores.
- Para desplazar la app directamente, arrastra dos dedos por la pantalla, como arrastrarías un dedo sin SandFly.

En el diseño de gestos predeterminado, los deslizamientos con dos dedos llegan a la app y la desplazan. Con **Gestos** > **Administrar en SandFly los deslizamientos con 2 dedos** activada, como en el diseño de gestos de VoiceOver, los deslizamientos con dos dedos ejecutan comandos: de forma predeterminada **Desplazar hacia arriba**, **Desplazar hacia abajo**, **Desplazar hacia la izquierda** y **Desplazar hacia la derecha**, que mueven el contenido en la dirección del deslizamiento. Cambian los controles deslizantes y los selectores de números, fechas y horas solo cuando estos tienen el foco. Donde ningún elemento de la pantalla se desplaza hacia los lados, **Desplazar hacia la izquierda** y **Desplazar hacia la derecha** envían un deslizamiento con un dedo al paginador que rodea al elemento enfocado, como las pestañas de carpetas de Solid Explorer. Estos cuatro comandos requieren Android 11 o versiones posteriores y no están en los relojes.

En una vista de PDF que no ofrece acciones de desplazamiento, como el visor de PDF de Google Drive y otras apps que usan la biblioteca de visor de PDF de Android, **Desplazarse hacia adelante**, **Desplazarse hacia atrás**, **Desplazar hacia arriba**, **Desplazar hacia abajo**, **Desplazar hacia la izquierda** y **Desplazar hacia la derecha** envían en su lugar un deslizamiento con un dedo sobre la vista de PDF: hacia arriba para **Desplazarse hacia adelante** y **Desplazar hacia arriba**, hacia abajo para **Desplazarse hacia atrás** y **Desplazar hacia abajo**, y hacia la izquierda o la derecha para **Desplazar hacia la izquierda** y **Desplazar hacia la derecha**. El deslizamiento recorre la mayor parte de la vista, así que el documento se mueve casi una pantalla. Requiere Android 13 o versiones posteriores.

Cuando una lista que se desplaza hacia arriba y hacia abajo no se mueve con **Desplazarse hacia adelante** o **Desplazarse hacia atrás**, SandFly envía en su lugar un deslizamiento hacia arriba o hacia abajo sobre la lista, como lo hace el control de lectura **Desplazamiento**. Esto no se hace en la pantalla principal ni en la pantalla de bloqueo, y requiere Android 13 o versiones posteriores.

En un teléfono, si un desplazamiento con dos dedos saca de la vista el elemento enfocado, SandFly puede mover el foco a un elemento visible de la misma lista. Cuando ejecutas **Desplazarse hacia adelante** o **Desplazarse hacia atrás** desde un elemento de una lista, el foco se mueve con la lista.

Cuando nada en la pantalla se puede desplazar en esa dirección, como al final de una lista, **Desplazarse hacia adelante**, **Desplazarse hacia atrás** y estos cuatro comandos reproducen el sonido **Acción completada o final alcanzado**. En la parte superior de una lista, **Desplazarse hacia atrás** y **Desplazar hacia abajo** tiran de la lista hacia abajo, sin sonido. Desde una pantalla braille, **Desplazarse hacia adelante** y **Desplazarse hacia atrás** reproducen en su lugar el sonido **Error en el comando braille**.

Estos comandos, de la categoría **Desplazamiento**, no tienen gesto de forma predeterminada:

- **Desplazarse al principio** y **Desplazarse al final** desplazan la lista que tiene el foco hasta su inicio o su final, una página a la vez, y luego enfocan su primer o su último elemento. Un toque, un gesto o una tecla los detiene. No están en los relojes.
- **Actualizar** desplaza la lista hasta arriba y tira de ella hacia abajo. Requiere Android 13 o versiones posteriores.
- **Acercar** y **Alejar** separan o juntan dos dedos sobre el elemento enfocado, o sobre el centro de la pantalla si no hay foco, como en los mapas, las fotos y algunas pantallas principales. Los dedos se mueven a lo largo del lado más largo del elemento, separados al menos 3 cm y dentro de la pantalla. Requieren Android 11 o versiones posteriores.

Mientras te desplazas con dos dedos, SandFly reproduce el sonido de desplazamiento y una vibración suave por cada elemento que pasa. El tono del sonido de desplazamiento sube desde el principio de la lista hasta el final. Los desplazamientos que hace SandFly para llegar al elemento siguiente no tienen sonido. Para la configuración de sonido y vibración, consulta [](#sound).

#### Desplazamiento al deslizar {#reading-scroll-swipes}

Estas opciones de la pantalla **Navegación** cambian cómo los deslizamientos desplazan las listas:

- **Desplazar por adelantado hasta el elemento siguiente**: cuando el elemento enfocado es el último de una lista en la pantalla, SandFly desplaza la lista hacia adelante mientras lee el elemento, hasta que el elemento siguiente está en la pantalla, para que el siguiente deslizamiento no espere un desplazamiento. El foco se queda en el elemento y el desplazamiento no tiene sonido. Después de retroceder, SandFly desplaza hacia atrás. No desplaza por adelantado en campos de texto, en contenido web ni durante la lectura continua, y se detiene cuando tocas la pantalla, presionas una tecla o cambia una ventana. Activada de forma predeterminada.
- **Decir el elemento siguiente al desplazar**: cuando un deslizamiento tiene que desplazar una lista para llegar al elemento siguiente, SandFly enfoca y lee el elemento en cuanto aparece en la pantalla, mientras la lista todavía se mueve. En el borde de una vista desplazable de Android, SandFly puede seguir en cuanto confirma que el desplazamiento llegó al final. Desactívala para esperar a que la lista se frene. Activada de forma predeterminada.
- **Leer los elementos antes de que se desplacen a la vista**: cuando un deslizamiento va a un elemento que solo está en parte en la pantalla, SandFly lo lee de inmediato, incluidas las partes que todavía están más allá del borde de la lista, en lugar de esperar a que la lista se desplace. Desactivada de forma predeterminada, porque algunas apps guardan texto oculto fuera de un elemento en lugar de ocultarlo, y ese texto se lee.

### Listas y tablas {#reading-lists-tables}

Cuando el foco entra en una lista o sale de ella, SandFly lee información de la lista, como la posición del elemento. **Verbosidad** > **Decir información de listas**, **Decir información de cuadrículas y tablas** y **Leer siempre la cantidad de elementos de la lista** definen qué se lee. Consulta [](#verbosity).

El control de lectura **Elementos de listas** y los gestos y combinaciones de teclas de elementos de lista van al elemento siguiente o anterior de la lista que tiene el foco. Pasan por encima de los botones y otras partes que hay dentro de cada elemento, como el botón Compartir de una publicación, y desplazan la lista cuando el elemento siguiente está fuera de la pantalla. Después del último elemento, pasan a la lista siguiente. Fuera de una lista, van al siguiente elemento de lista de la pantalla.

#### Navegar por tablas {#reading-tables}

En una tabla, el control de lectura **Filas y columnas** se mueve por celda:

- Desliza hacia abajo o hacia arriba para ir a la fila siguiente o anterior.
- Desliza hacia la derecha o hacia la izquierda para ir a la columna siguiente o anterior.

Mientras **Filas y columnas** está seleccionado, deslizar hacia la derecha y hacia la izquierda siempre se mueve por columna, sin importar lo que les asigne un perfil de gestos, un gesto de app o un script. Cuando el foco sale de la tabla, SandFly vuelve a seleccionar el control de lectura anterior.

Los controles de lectura **Fila** y **Columna** se mueven solo por fila o solo por columna al deslizar hacia abajo y hacia arriba. No están en la lista de forma predeterminada. **Fila siguiente**, **Fila anterior**, **Columna siguiente** y **Columna anterior** también son comandos, de la categoría **Tablas**, que puedes asignar a gestos.

**Navegación** > **Cambiar a navegación de tablas en las tablas**, desactivada de forma predeterminada, selecciona **Filas y columnas** cuando el foco entra en una tabla.

Los controles de lectura de tablas aparecen en la lista solo en las tablas. En Hojas de cálculo de Google, SandFly trata la cuadrícula de celdas como una tabla, así que los controles de lectura y los comandos de tablas se mueven entre celdas, y las acciones de una celda incluyen **Editar celda** e **Insertar fórmula**.

Si SandFly lee los números de fila y columna y los encabezados de columna con cada celda lo definen **Verbosidad** > **Leer números de fila y columna** y **Leer encabezados de columna**. Consulta [](#verbosity). Los comandos de teclado que leen los encabezados de fila y de columna se describen en [](#keyboards).

#### Leer los elementos nuevos de una lista {#reading-new-list-items}

SandFly puede leer los elementos que una app agrega a una lista mientras haces otra cosa, como los mensajes, regalos y nuevas personas en el chat de una transmisión en vivo de TikTok.

1. Mueve el foco a un elemento de la lista.
2. Abre el menú de SandFly y elige **Leer los elementos nuevos de esta lista**.

A partir de ahí, SandFly lee cada elemento que se agrega a esa lista siempre que su app la muestre, también después de reiniciar la app o el teléfono. Para dejar de hacerlo, elige **Dejar de leer los elementos nuevos de esta lista** en el menú de SandFly sobre un elemento de la lista.

El elemento está en el menú de SandFly solo cuando el elemento enfocado está en una lista o es una lista. Para quitarlo del menú, quítalo en **Menú de SandFly**. Consulta [](#commands-edit-menu).

El comando **Leer los elementos nuevos de esta lista**, de la categoría **Lectura**, hace lo mismo con la lista del elemento enfocado: activa la lectura de los elementos nuevos de la lista, o la desactiva si ya se leen. Fuera de una lista, dice **No está en una lista**. No tiene gesto ni combinación de teclas de forma predeterminada.

- Los elementos nuevos se leen después de la voz en curso, uno a la vez y como máximo dos por segundo. Cuando llegan más de los que SandFly puede leer, se omiten los más antiguos en espera, para que esperen como máximo cinco.
- Mover el foco u otra voz que provoques detiene el elemento que se está leyendo; el siguiente elemento nuevo se lee después.
- SandFly compara las filas de la pantalla con las filas anteriores. Funcionan tanto las listas que agregan elementos al final como las que los agregan arriba. Un elemento cuyo texto cambia, como un contador de regalos, no se vuelve a leer.
- No se leen las filas que aparecen porque desplazas la lista.

**Verbosidad** > **Leer los elementos nuevos de las listas** enumera las listas cuyos elementos nuevos se leen, con el nombre de la app de cada una. Presiona dos veces una lista y elige **Quitar**, o usa **Quitar** en sus **Acciones**, para dejar de leer sus elementos nuevos. **Quitar todas las listas**, al final, quita todas las listas.

#### Seguir el elemento enfocado {#reading-monitor-item}

El comando **Activar o desactivar el seguimiento del elemento enfocado**, de la categoría **Lectura**, sigue el elemento enfocado, como una barra de progreso o un texto de estado. SandFly anuncia **Seguimiento del elemento activado**, y a partir de ahí lee el texto de ese elemento cada vez que cambia, también después de que el foco pasa a otros elementos. Vuelve a ejecutar el comando para detenerlo; SandFly anuncia **Seguimiento del elemento desactivado**. No tiene gesto ni combinación de teclas de forma predeterminada; consulta [](#gestures-change).

- SandFly lee el texto, la descripción del contenido y la descripción del estado del elemento y de los elementos que contiene, como el porcentaje de una barra de progreso.
- Un cambio se lee después de la voz en curso, como máximo dos por segundo. Cuando el texto vuelve a cambiar antes de leerse, solo se lee el texto más reciente.
- Se sigue un elemento a la vez. Cuando el elemento o su ventana ya no están en la pantalla, el seguimiento se detiene y SandFly anuncia **Se quitó el elemento en seguimiento. Seguimiento del elemento desactivado**. El seguimiento también se detiene cuando SandFly se pausa.
- Sin un elemento enfocado, el comando dice **Ningún elemento está enfocado**.

### Ventanas, contenedores y elementos de abajo {#reading-windows}

- Para ir a la ventana siguiente, desliza con cuatro dedos hacia abajo. Para ir a la ventana anterior, desliza con cuatro dedos hacia arriba. Son **Siguiente ventana** y **Ventana anterior**.
- Para ir al contenedor siguiente, desliza con cuatro dedos hacia la derecha. Para ir al contenedor anterior, desliza con cuatro dedos hacia la izquierda. Son **Próximo contenedor** y **Contenedor anterior**, que se detienen en los mismos contenedores que el control de lectura **Contenedores**.

**Navegación** > **Pasar de la barra de estado y la barra de navegación a otras ventanas**, desactivada de forma predeterminada: cuando el foco está en la barra de estado o en la barra de navegación, por ejemplo después de tocarla, deslizar más allá del primer o el último elemento de la barra pasa a la app. Cuando está desactivada, los deslizamientos dan la vuelta dentro de la barra.

#### Navegación vertical {#reading-vertical}

El control de lectura **Navegación vertical** va al elemento de abajo cuando deslizas hacia abajo y al de arriba cuando deslizas hacia arriba. Pasa por encima de los demás elementos de la misma fila, como los botones junto al título de un video o el nombre de un archivo, y se queda en la columna del elemento enfocado: desde una tecla de un teclado numérico, va a la tecla de abajo o de arriba. En una lista, se queda en la lista y la desplaza una página cuando no hay ninguna fila abajo o arriba en la pantalla. Al final de la lista, o fuera de una lista, va al elemento de abajo o de arriba en la pantalla, y reproduce el sonido de final cuando no hay ninguno.

Los comandos **Ir al elemento de abajo** e **Ir al elemento de arriba** hacen los mismos movimientos desde un gesto o una combinación de teclas, sin el control de lectura. **Ir al elemento de la izquierda** e **Ir al elemento de la derecha** van al elemento más cercano de la pantalla en esa dirección. Ninguno tiene gesto de forma predeterminada.

#### Marcadores {#reading-place-markers}

Un marcador señala un elemento de una pantalla al que quieres volver, como un encabezado de una página web, el campo de mensaje de un chat o un mensaje. Cada pantalla de una app tiene sus propios marcadores, numerados del 1 al 10. Una pantalla es una actividad de la app, así que en algunas apps, como WhatsApp, todos los chats comparten un mismo conjunto de 10 marcadores. En una página web de un navegador, cada página tiene los suyos.

Los comandos están en la categoría **Marcadores**. Ninguno tiene gesto ni combinación de teclas de forma predeterminada.

- **Colocar marcador** marca el elemento enfocado con el primer número libre. Cuando los 10 están en uso, mueve el marcador que usaste hace más tiempo y dice en qué elemento estaba. En un elemento que ya tiene un marcador, dice su número.
- **Colocar el marcador 1** a **Colocar el marcador 10** marcan el elemento enfocado con ese número. Un marcador que tenía ese número pasa a este elemento, y un elemento que tenía otro marcador recibe el número nuevo.
- **Ir al marcador 1** a **Ir al marcador 10** van al marcador con ese número.
- **Marcador siguiente** y **Marcador anterior** van al marcador siguiente o anterior de la pantalla. En una lista, desplazan hasta un marcador más abajo o más arriba cuando la lista numera sus filas.
- **Volver desde el marcador** vuelve al elemento en el que estabas antes de saltar a un marcador. Consulta [](#reading-place-markers-return).
- **Eliminar marcador** elimina el marcador del elemento enfocado, y **Eliminar todos los marcadores de esta pantalla** elimina los marcadores de la pantalla.
- **Administrar marcadores** enumera los marcadores de todas las pantallas, para eliminarlos. Consulta [](#reading-place-markers-manage).

El control de lectura **Marcadores** va al marcador siguiente cuando deslizas hacia abajo y al anterior cuando deslizas hacia arriba, en el orden de la pantalla, y reproduce el sonido de final cuando no hay otro. Actívalo en **Controles de lectura**.

Los marcadores se conservan cuando se reinicia la app o el teléfono. SandFly vuelve a encontrar el elemento de un marcador por su lugar en la pantalla y su texto, así que lo encuentra después de girar la pantalla o desplegar el teléfono, y después de que una página web vuelve a cargarse, siempre que el elemento y los elementos de alrededor sean los mismos. Cuando el elemento está en una lista y no está en la pantalla, SandFly desplaza la lista hasta él. Una lista que puede saltar a una fila salta a la fila en la que estaba el elemento. Si no, SandFly desplaza una página a la vez, con un sonido suave por cada página, hasta 10 páginas desde donde estaba la lista: hacia la fila del elemento cuando la lista numera sus filas, y hacia arriba y luego hacia abajo cuando no lo hace. SandFly no pasa páginas hacia una fila a más de 10 páginas de distancia, y no desplaza nada si la fila está más allá del final de la lista. Toca la pantalla o presiona una tecla para detenerlo. Cuando el elemento no está, SandFly dice que no encontró el marcador, devuelve la lista a donde estaba y deja el marcador y el foco como estaban. El foco solo pasa a un elemento con el que coincide un único nodo: un mensaje con el mismo texto en otro chat no se toma por el marcado, y cuando dos elementos coinciden por igual, no se enfoca ninguno.

Los marcadores guardan el texto de los elementos que marcan, pero no lo que se escribe en los campos de texto ni nada de los campos de contraseña. No se incluyen en las copias de seguridad de la configuración ni en los perfiles de configuración, y no se pueden usar mientras el teléfono está bloqueado. Justo después de que SandFly se inicia, la pantalla de una app solo se conoce cuando la app cambia de ventana, y en un navegador una página solo se conoce cuando la barra de direcciones muestra su dirección. Hasta entonces, SandFly dice **Pantalla desconocida** cuando colocas o eliminas un marcador.

#### Administrar los marcadores {#reading-place-markers-manage}

**Marcadores**, en la configuración de SandFly, enumera las pantallas que tienen marcadores. El comando **Administrar marcadores**, de la categoría **Marcadores**, abre la misma lista con la pantalla en la que se ejecutó al principio, con el nombre **Esta pantalla**. Le siguen las demás pantallas, empezando por la que se usó más recientemente. Cada pantalla muestra el nombre de su app, el nombre de la pantalla y su cantidad de marcadores. El nombre de la pantalla es el título de su ventana, o de la página en un navegador, cuando se colocó en ella el último marcador. Sin título, es el nombre de la pantalla de la app, como **Conversación**, o **Página** en un navegador.

- Presiona dos veces una pantalla para ver sus marcadores, con el número y el texto de cada uno. Un marcador en un elemento sin texto muestra su función, como **Botón**.
- Presiona dos veces un marcador y elige **Eliminar marcador** para eliminarlo. **Eliminar marcador** también está en las **Acciones** de cada marcador.
- **Eliminar todos los marcadores de esta pantalla** elimina los marcadores de una pantalla, después de que confirmas si tiene más de uno. Está al final de los marcadores de la pantalla y en las **Acciones** de cada pantalla de la lista.
- **Eliminar todos los marcadores**, al final de la lista, elimina los marcadores de todas las pantallas después de que confirmas.

La lista no se puede abrir mientras el teléfono está bloqueado.

#### Volver desde un marcador {#reading-place-markers-return}

**Volver desde el marcador**, de la categoría **Marcadores**, vuelve al elemento en el que estabas cuando saltaste a un marcador con **Ir al marcador**, **Marcador siguiente**, **Marcador anterior** o el control de lectura **Marcadores**: la posición a la que volver.

- Saltar del marcador a otro conserva la posición a la que volver, así que **Volver desde el marcador** te lleva de vuelta a donde empezaste.
- Al volver, el elemento que dejas pasa a ser la posición a la que volver, así que ejecutar el comando otra vez te lleva de vuelta al marcador.
- Hay una sola posición a la que volver, en la pantalla del último salto. En otra pantalla, SandFly dice **No hay ninguna posición a la que volver en esta pantalla**.
- SandFly encuentra la posición a la que volver como un marcador, desplazando una lista hasta ella. Cuando no está, SandFly dice **No se encontró la posición a la que volver** y deja el foco donde está.

La posición a la que volver no se guarda y se olvida cuando SandFly se desactiva.

### Foco cuando cambia la pantalla {#reading-screen-changes}

Cuando se abre una ventana, o vuelves a una pantalla, SandFly mueve el foco a ella: al elemento en el que estabas, al campo de texto con el cursor o al primer elemento. Esto también se aplica a los menús y diálogos de SandFly.

Después de activar un elemento de una lista, como una carpeta en un administrador de archivos o una página de Configuración, y volver, el foco regresa a ese elemento cuando la lista lo vuelve a mostrar en menos de dos segundos. También funciona en apps que cambian la lista sin abrir una ventana nueva.

Para dejar el foco donde está, desactiva **Navegación** > **Mover el foco a ventanas nuevas**. SandFly lee entonces solo el nombre de la ventana, y el siguiente deslizamiento va al primer elemento. El foco sigue al foco de entrada solo cuando mueves el foco de entrada con una tecla, como una flecha o Tab. En los televisores, el foco siempre pasa a las ventanas nuevas.

Cuando desaparece el elemento enfocado, como un anuncio que se contrae o una fila de lista que se quita, SandFly enfoca el elemento que ahora está en su lugar y la lectura sigue desde ahí.

### Buscar en la pantalla {#reading-search}

La búsqueda directa encuentra elementos de la pantalla por su texto.

1. Desliza hacia la izquierda y luego hacia abajo. Es el comando **Búsqueda directa**, de la categoría **SandFly**.
2. Escribe una palabra en el campo de búsqueda. SandFly enumera los elementos que coinciden y lee la cantidad de coincidencias.
3. Presiona dos veces un resultado para mover el foco a él.

La ventana de búsqueda también tiene **Pantalla siguiente** y **Pantalla anterior**, que desplazan la pantalla que está detrás para buscar en más partes de una lista, **Borrar texto** y **Cerrar búsqueda**.

Después de una búsqueda, el control de lectura **Búsqueda directa** se mueve entre los resultados: desliza hacia abajo para ir al resultado siguiente y hacia arriba para ir al anterior. La búsqueda directa no está disponible en los relojes.

### Direcciones y números {#reading-addresses}

El control de lectura **Direcciones y números** enumera las direcciones web, las direcciones de correo electrónico, los números de teléfono y los códigos de 4 a 8 dígitos que hay en el texto del elemento enfocado, también cuando la app no los convierte en vínculos, como en un mensaje de chat o en una notificación con un código de un solo uso.

1. En la pantalla **Controles de lectura**, agrega **Direcciones y números**. Está desactivado de forma predeterminada.
2. Enfoca el elemento y selecciona **Direcciones y números**.
3. Desliza hacia arriba o hacia abajo hasta que SandFly lea la dirección o el número que quieres.
4. Presiona dos veces. Una dirección web se abre, una dirección de correo electrónico abre un correo nuevo, un número de teléfono se abre en la app de teléfono (**Llamar al** seguido del número) y un código se copia (**Copiar** seguido del código).

**Direcciones y números** también es un elemento del menú de SandFly y un comando, de la categoría **Activación**. **Controles de lectura** > **Direcciones y números incluidos** activa o desactiva cada tipo: **Direcciones web**, **Direcciones de correo electrónico**, **Números de teléfono** y **Códigos**.

Los números de teléfono los encuentra el clasificador de texto de Android, que también encuentra fechas, horas, domicilios y números de vuelo. Los dígitos que forman parte de alguno de ellos, y los dígitos unidos a una palabra, un nombre de usuario, una hora o un importe, no se enumeran como códigos. Otros números de 4 a 8 dígitos, como un año en un titular, sí se enumeran como códigos. El texto se lee cuando deslizas en el control de lectura o abres el menú de SandFly, lo que puede tardar hasta un segundo. En Android 8, y cuando el clasificador de texto no responde en un segundo, solo se enumeran las direcciones web y de correo electrónico.

### Matemáticas {#reading-math}

SandFly lee matemáticas en cualquier app:

- **Ecuaciones en páginas web**: MathML en Chrome, WebView y las apps que muestran páginas web, incluidas las páginas con MathJax y KaTeX. Una ecuación es un solo elemento, se lee como matemáticas y le sigue "matemáticas", por ejemplo: "x al cuadrado más 1 igual a 0, matemáticas".
- **LaTeX en el texto**: LaTeX entre signos `$`, signos `$$`, `\(` y `\)`, o `\[` y `\]`, o en un entorno como `\begin{equation}`, en el texto de cualquier elemento, como una respuesta de un chat de IA. **Verbosidad** > **Leer LaTeX como matemáticas** lo desactiva. Al moverte por carácter en un campo de texto, se leen los caracteres.

También se lee la notación científica:

- **Química**, a partir de `\ce{…}` de LaTeX: "2 H 2 más O 2 produce 2 H 2 O", cargas como "S O 4 2 menos", estados como "acuoso", y la flecha de equilibrio.
- **Unidades** después de los números, a partir de `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}`, o de texto escrito como 9.8 m/s²: "9.8 metros por segundo al cuadrado".
- **Vectores**: letras en negrita ("v en negrita"), flechas ("vector v"), sombreros ("i sombrero"), "punto" y "cruz" entre vectores, y "magnitud de" entre barras.
- **Física**: derivadas, como "la derivada de y con respecto a x" y "la segunda derivada parcial de f con respecto a x", `\dv`, `\pdv`, `\abs`, `\norm` y `\braket` del paquete physics, la notación de Dirac ("bra psi", "ket psi") y los núclidos ("C 14, número atómico 6").
- **Biología**: secuencias de ADN, ARN y proteínas en el texto, de 12 bases o 20 aminoácidos o más. Consulta [](#reading-math-explore).

Las partes cortas se leen en forma breve, como "x al cuadrado", "a sobre b" y "raíz cuadrada de x". Una parte más larga termina con "fin de fracción", "fin de raíz", "fin de potencia", "fin de subíndice" o "fin de valor absoluto". Una matriz se lee fila por fila, por ejemplo: "la matriz de 2 por 2; fila 1; a, b; fila 2; c, d"; en una matriz más grande, o con entradas más largas, se dice la columna de cada entrada. Una función definida por casos se lee como "2 casos; caso 1; x si x mayor o igual que 0; caso 2; …". En una pantalla braille, las ecuaciones y el LaTeX se muestran en el **Código braille matemático**. Una pantalla braille tiene una sola línea, así que una matriz se muestra fila tras fila, cada fila entre corchetes ampliados; en UEB, las filas se separan con los puntos 4-5-6 y un espacio. Consulta [](#braille-displays-settings).

#### Explorar matemáticas {#reading-math-explore}

**Explorar matemáticas** se mueve por las partes de la ecuación del elemento enfocado, como lo hace MathCAT en NVDA. Elige **Matemáticas y ciencias** > **Explorar matemáticas** en el menú de SandFly, o usa el comando **Explorar matemáticas** del grupo **Lectura** de **Comandos**. SandFly dice "Explorador de matemáticas" y la primera parte.

- Desliza hacia la derecha o hacia la izquierda: la parte siguiente o anterior del mismo nivel, como el término siguiente de una suma. Después de la última parte de una fracción, una raíz u otra parte, el explorador sale de ella y sigue, por ejemplo: "fuera de numerador, en denominador, 2".
- Desliza hacia abajo: entra en la parte actual, por ejemplo: "en numerador, x más 1". En un número o un nombre de varios caracteres, como 365 o sin, se entra carácter por carácter.
- Desliza hacia arriba: vuelve a salir a la parte que la rodea.
- Presiona dos veces: lee la ecuación completa.

Al entrar en una parte, se lee con su lugar: "en numerador", "en denominador", "en base", "en exponente", "en subíndice", "en radicando", "en índice", "en límite inferior", "en límite superior", "en abajo" o "en arriba", y "en fila" y "en columna" en una matriz. En cualquiera de los dos extremos de la ecuación, SandFly dice "inicio de la fórmula" o "fin de la fórmula"; en una parte que no tiene nada adentro, "acercado al máximo"; y en la ecuación completa, "alejado al máximo". Cualquier otro gesto, o mover el foco a otro elemento, cierra el explorador.

En una pantalla braille, la ecuación completa se muestra en el **Código braille matemático** mientras exploras, con los puntos 7 y 8 debajo de la primera y la última celda de la parte actual.

Con un teclado físico, como con MathCAT en NVDA:

- Flecha derecha y Flecha izquierda: la parte siguiente o anterior.
- Flecha abajo: entra en la parte actual. Flecha arriba: vuelve a salir.
- Inicio y Fin: la primera o la última parte del mismo nivel.
- Intro: dónde está la parte, por ejemplo: "en numerador, x".
- Espacio: vuelve a leer la parte actual.
- Mayús+Espacio: lo mismo que presionar dos veces.
- Escape: cierra el explorador.

Solo se usan estas teclas sin Ctrl, Alt ni la tecla de SandFly; las combinaciones de teclas funcionan como siempre. Con una pantalla braille:

- Elemento siguiente y elemento anterior: la parte siguiente o anterior.
- Línea siguiente y línea anterior: entra en la parte actual o vuelve a salir.
- Principio y final: la primera o la última parte del mismo nivel.
- Activar (punto 8 de forma predeterminada): lo mismo que presionar dos veces.
- Presión prolongada (Espacio con los puntos 3 5 6 de forma predeterminada): dónde está la parte.
- Una tecla de enrutamiento: va a la parte de la ecuación que está debajo de ella.
- Atrás: cierra el explorador.

Al desplazar, te mueves a lo largo de la ecuación. Cualquier otro gesto, tecla o comando de la pantalla cierra el explorador y luego hace lo que hace siempre. Las mismas teclas y comandos se mueven por los gráficos y las secuencias, cuyo punto o codón actual se muestra en palabras en la pantalla.

En un elemento con una secuencia de ADN, ARN o proteína y sin matemáticas, **Matemáticas y ciencias** tiene **Explorar secuencia**: deslizar hacia la derecha o hacia la izquierda mueve codón por codón, por ejemplo: "codón 1, A T G, metionina", o aminoácido por aminoácido en una proteína; deslizar hacia abajo entra en un codón base por base, y presionar dos veces dice el tipo, la longitud, la cantidad de codones y el contenido de GC.

En un elemento con texto, el explorador lee el LaTeX que contiene o, si no hay, las partes del texto con símbolos matemáticos, como x² + 2x + 1 = 0, sin las palabras que las rodean.

#### Copiar matemáticas {#reading-math-copy}

**Matemáticas y ciencias**, en el menú de SandFly, también tiene **Copiar como LaTeX**, **Copiar como braille Nemeth** y **Copiar como texto sin formato**, como x² + √2. El elemento **Matemáticas y ciencias** aparece cuando el elemento enfocado tiene matemáticas o una secuencia. Para escribir matemáticas, consulta [](#typing-math).

### Gráficos {#reading-charts}

**Explorar gráfico** se mueve por los datos de un gráfico. Elige **Matemáticas y ciencias** > **Explorar gráfico** en el menú de SandFly, o usa el comando **Explorar gráfico** del grupo **Lectura** de **Comandos**. SandFly encuentra los datos en:

- una tabla de números, con las etiquetas en la primera columna y una serie en cada columna de números;
- un gráfico cuyas barras, puntos o porciones están etiquetados con sus valores, como los etiquetan en las páginas web las bibliotecas de gráficos accesibles, como Highcharts;
- una lista de valores etiquetados en un texto, como "Ene: 32, Feb: 40, Mar: 28";
- la descripción de un elemento cuyo nombre indica que es un gráfico, con valores en una lista como "Despierto 19%, REM 6%, Ligero 50%, Profundo 23%", como en Samsung Health;
- un gráfico dibujado como imagen, o un elemento de una app cuya descripción empieza con "Chart" o cuyo ID de recurso indica que es un gráfico, sin datos en su descripción: lo lee el servicio de IA para descripciones de imágenes, cuando responde la IA en el dispositivo o cuando **Describir imagen** puede enviarle imágenes. SandFly reproduce los tonos de progreso mientras espera.

SandFly dice "Explorador de gráficos" y lo que muestra el gráfico: su tipo, el título, la cantidad de barras, puntos o porciones, los valores mínimo y máximo con sus etiquetas, y si los valores son ascendentes, descendentes o no tienen una tendencia clara; en un gráfico circular, la porción más grande y su porcentaje. Luego:

- Desliza hacia la derecha o hacia la izquierda: el punto siguiente o anterior, como "Feb, 40", con un tono cuya altura sube con el valor, desde 220 Hz para el valor mínimo del gráfico hasta 1760 Hz para el máximo. En un gráfico de líneas, le sigue el cambio respecto del punto anterior, como "sube 8"; en un gráfico circular, el porcentaje de la porción, como "25 por ciento".
- Desliza hacia abajo o hacia arriba: la serie siguiente o anterior, en el mismo punto, como "serie 2 de 3, Osaka".
- Presiona dos veces: reproduce la serie como tonos, uno por cada punto, como un gráfico de audio.

Cualquier otro gesto, o mover el foco a otro elemento, cierra el explorador. El elemento **Matemáticas y ciencias** ofrece **Explorar gráfico** cuando el elemento enfocado tiene datos de un gráfico, es una imagen cuyo nombre indica que es un gráfico, como "Gráfico de barras de ventas", o es un gráfico de una app, como "Chart, Blood oxygen"; el comando lo intenta con cualquier imagen.

### Copiar texto de la pantalla {#reading-copy-text}

**Copiar texto de la pantalla**, un comando de la categoría **Edición de texto** sin gesto predeterminado, abre una ventana con el texto de la pantalla como una lista de casillas de verificación.

La ventana enumera el texto de la pantalla. Cuando la pantalla tiene una lista o una página que se desplaza, **Desplazar hacia arriba**, encima de la lista, y **Desplazar hacia abajo**, debajo de ella, desplazan esa lista una página más allá del texto enumerado hasta el momento y agregan el texto de esa página. SandFly anuncia "Se agregaron" y la cantidad de partes agregadas. Las partes marcadas siguen marcadas. Cuando la lista está en su principio o en su final, SandFly dice "No hay más texto". Al cerrarse la ventana, la lista vuelve a desplazarse a donde estaba.

1. Ejecuta **Copiar texto de la pantalla**.
2. En **Nivel de detalle**, elige cómo se divide el texto: **Direcciones y números**, **Caracteres**, **Palabras** o **Párrafos**. Al principio está seleccionado **Palabras**.
3. Marca las partes que quieres. Para marcar un rango, presiona dos veces y mantén presionada la primera parte y luego la última, o usa las acciones **Iniciar selección** y **Finalizar selección**. **Seleccionar todo** marca todas las partes.
4. Selecciona **Copiar**. Las partes marcadas se copian en orden: las palabras con un espacio entre ellas, los caracteres sin nada entre ellos, los párrafos con una línea en blanco entre ellos, y las direcciones y los números, uno por línea.

**Direcciones y números** enumera todas las direcciones web, direcciones de correo electrónico, números de teléfono y códigos de la pantalla tal como están escritos, para que puedas copiar un número de teléfono en lugar de llamarlo. Aparece solo cuando la pantalla tiene alguno, y enumera todos los tipos, sin importar cómo esté configurado **Direcciones y números incluidos**. Buscarlos puede hacer que la ventana tarde hasta un segundo más en abrirse.

La ventana tiene como máximo 1,000 partes; cuando el texto es más largo, lee "Lista recortada a" y la cantidad de partes. Para conocer otras formas de copiar texto, consulta [](#typing).

### Leer widgets de apps {#reading-app-widgets}

**Widgets de apps**, en la configuración de SandFly, agrega widgets de otras apps, como un pronóstico del clima, las próximas salidas desde una parada o el progreso de una descarga, para que SandFly lea su texto sin ir a la pantalla principal. Los widgets no se muestran en la pantalla.

- **Agregar widget** enumera las apps que tienen widgets y luego los widgets de la app que elijas. La primera vez, Android pregunta si se permite que SandFly cree widgets y acceda a sus datos. Un widget con configuración, como la ciudad de un widget del clima, la abre antes de agregarse.
- Cada widget lleva el nombre de su app y del widget, como "Clima: Pronóstico". Tiene las acciones **Mostrar texto**, que muestra su texto en un diálogo, **Configuración del widget**, para los widgets cuya configuración se puede cambiar después de agregarlos, **Cambiar nombre** y **Quitar**. Elegir un widget enumera las mismas acciones.
- "Widget no disponible" debajo de un widget significa que su app no lo muestra ahora. Un widget cuya app se desinstala sale de la lista.

Cada widget tiene un comando **Leer widget**, como **Leer widget: Clima: Pronóstico**, en la categoría **Widgets de apps**, sin gesto ni combinación de teclas hasta que le asignes uno. Lee el texto que muestra el widget, en el orden de las vistas del widget, como "Parada A, 12:05, Línea 4", y la descripción de los íconos sin texto. Una lista de un widget se lee hasta sus primeros 30 elementos. Un widget con una lista que carga su app puede tardar hasta 2.5 segundos. Cuando el widget no muestra texto, SandFly dice "No hay texto en el widget"; cuando no se puede leer, "Widget no disponible".

Para agregar widgets a **Leer estado**, activa **Widgets de apps** en **Verbosidad** > **Lectura del estado**. Consulta [](#verbosity-status-readout).

Los scripts leen los widgets con `sf.widgets`. Consulta [](#api-scripting).

Un widget muestra lo último que le envió su app; una app que actualiza su widget solo de vez en cuando también muestra ahí información más antigua. **Widgets de apps** no aparece en relojes ni televisores.

### Configuración de navegación {#reading-navigation-settings}

La pantalla **Navegación** de la configuración de SandFly tiene estas opciones:

- **Navegación circular**: al deslizar más allá del último elemento, vas al primero, y más allá del primero, al último. Activada de forma predeterminada. Consulta [](#reading-wrap).
- **Detenerse en el último elemento antes de volver al principio**: el primer deslizamiento más allá del final se detiene ahí; el siguiente vuelve al principio. Activada de forma predeterminada.
- **Navegación circular en los controles de lectura**: los valores de los controles de lectura pasan del último al primero. Sigue a **Navegación circular** hasta que la cambias.
- **Pasar de la barra de estado y la barra de navegación a otras ventanas**: al deslizar más allá del final de una barra del sistema, entras en la app. Desactivada de forma predeterminada. Consulta [](#reading-windows).
- **Mover el foco a ventanas nuevas**: el foco pasa a las ventanas que se abren. Activada de forma predeterminada. Consulta [](#reading-screen-changes).
- **Leer los elementos antes de que se desplacen a la vista**: los elementos que están en parte fuera de la pantalla se leen antes de que la lista se desplace. Desactivada de forma predeterminada. Consulta [](#reading-scroll-swipes).
- **Desplazar por adelantado hasta el elemento siguiente**: las listas se desplazan por adelantado mientras se lee el último elemento de la pantalla. Activada de forma predeterminada.
- **Decir el elemento siguiente al desplazar**: el elemento siguiente se lee en cuanto aparece en la pantalla. Activada de forma predeterminada.
- **Enfocar por separado el texto dentro de los elementos**: qué texto y qué estados dentro de un elemento reciben un foco propio, para que puedas llegar a ellos deslizando y tocando. Activar una parte del texto dentro de un elemento activa el elemento. El comando **Enfocar por separado el texto dentro de los elementos**, de la categoría **Navegación**, recorre las opciones y lee la elegida.
  - **Desactivado**, el valor predeterminado: el elemento se lee como un todo.
  - **Solo el texto que no está en la etiqueta del elemento**: una parte del texto o un estado recibe un foco propio solo cuando el elemento no lo dice ya, como cuando la app le da al elemento una etiqueta que omite texto que se muestra en él. Al comparar, no se tienen en cuenta las mayúsculas, la puntuación ni los espacios. El elemento conserva su foco.
  - **Siempre**: cada parte del texto y cada estado recibe un foco propio. El elemento en sí conserva el foco solo cuando tiene texto, un estado o acciones propios.
- **Enfocar los botones sin etiqueta dentro de los elementos**: un botón sin etiqueta dentro de otro elemento, como una imagen sin etiqueta que una app convirtió en botón dentro de una fila en la que se puede hacer clic, recibe un foco propio, para que puedas llegar a él deslizando y tocando. Se lee como los demás botones sin etiqueta y se le puede dar una etiqueta personalizada; consulta [](#scripts-labels). Desactivada de forma predeterminada. Los botones con etiqueta dentro de los elementos siempre reciben un foco propio.
- **Cambiar a navegación de tablas en las tablas**: se selecciona **Filas y columnas** cuando el foco entra en una tabla. Desactivada de forma predeterminada. Consulta [](#reading-tables).
- **Modo de navegación inteligente** y **Recordar el modo de navegación en cada aplicación**: consulta [](#web).
- **Paso del control deslizante** y **Omitir pasos que no cambian el valor**, en **Controles deslizantes**: consulta [](#reading-sliders).
- **Leer las citas de respuesta de Telegram con el mensaje**, en **Apps**: consulta [](#reading-telegram).

#### Telegram {#reading-telegram}

En Telegram y en las apps basadas en él, como Nekogram:

- Con **Navegación** > **Leer las citas de respuesta de Telegram con el mensaje** activada, que es el valor predeterminado, SandFly lee la cita del mensaje al que responde un mensaje junto con el mensaje, después de la hora, como "en respuesta a", el remitente y el texto. La cita no recibe un foco propio; **Ir al mensaje citado**, en las acciones del mensaje, muestra el mensaje citado. Desactiva la opción para que la cita sea un elemento propio; en ese caso no se ofrece **Ir al mensaje citado**.
- El botón Compartir que está junto a cada mensaje de un canal no se enfoca cuando deslizas o tocas la pantalla. Está en las acciones del mensaje, con el nombre que le da Telegram, como **Compartir**.
