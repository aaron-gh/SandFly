## Páginas web y elementos {#web}

El contenido web es una página en un navegador, como Chrome, o una vista web dentro de una app. SandFly lee el contenido web con los mismos gestos que las demás pantallas y agrega formas de moverse por elemento: por encabezado, vínculo, punto de referencia, control de formulario, lista o tabla. Estos movimientos por elemento también funcionan en las apps.

Para moverte por elemento, usar los controles de lectura y la lectura continua, consulta [](#reading). Las combinaciones de teclas para páginas web, incluidas las de una sola tecla del modo de navegación, se describen en [](#keyboards).

### Leer una página web {#web-read}

- Desliza hacia la derecha o hacia la izquierda para ir al elemento siguiente o anterior de la página. Si deslizas más allá del último elemento de la página, pasas a los elementos que siguen al contenido web, como la barra de herramientas del navegador.
- Toca la pantalla para leer el elemento que está bajo tu dedo.
- Para leer toda la página, usa **Leer desde la parte superior** o **Leer a partir del elemento enfocado**. Consulta [](#reading-continuous).

SandFly toma los elementos siguientes y anteriores de los elementos de la página, en el orden de la página, y le pide el elemento siguiente a la página solo cuando hace falta, para no saltar elementos de una página que se acaba de abrir.

Cuando el foco pasa a un elemento fuera de la parte visible de la página, SandFly lo desplaza hasta que se vea.

Cuando desplazas una página tú mismo, con dos dedos o con un comando de desplazamiento, y el elemento enfocado sale de la vista, SandFly mueve el foco al primer elemento visible, o al último elemento visible cuando desplazas hacia atrás. Cuando una página cambia o se vuelve a cargar y el elemento enfocado desaparece, SandFly enfoca el elemento que ahora ocupa su lugar.

Cómo se leen algunos elementos:

- Un punto de referencia, como navegación o principal, se lee por su tipo y su nombre, no con todo su contenido.
- Las casillas de verificación y los botones de selección se leen con sus etiquetas.
- Cuando una página mueve el foco a un elemento como una publicación, como hace Mastodon con las teclas J y K, SandFly lee el texto de sus vínculos, como el autor, la hora y los hashtags, pero no sus botones. Los espacios entre vínculos no se leen.
- Una ecuación en MathML es un solo elemento y se lee como matemáticas, por ejemplo: "x al cuadrado más 1 es igual a 0, matemáticas". Para moverte por sus partes, usa **Explorar matemáticas**. Consulta [](#reading-math).
- Un gráfico cuyos puntos tienen etiquetas con sus valores, como los gráficos de Highcharts, se puede leer punto por punto con **Explorar gráfico**. Consulta [](#reading-charts).

Nota: Algunos motores de voz, como Gryphon, solo se detienen entre los fragmentos de texto que reciben. Si la voz del elemento siguiente empieza tarde después de deslizar para salir de un párrafo largo, activa **Voz** > **Enviar el texto largo de a una oración**. Consulta [](#speech-pronunciation).

### Moverse por elemento {#web-elements}

Para moverte por un tipo de elemento, selecciona su control de lectura y luego desliza hacia abajo para ir al siguiente o hacia arriba para ir al anterior. Cuando no hay más elementos de ese tipo, SandFly lee, por ejemplo, "No hay más encabezados".

Estos controles de lectura están activados de forma predeterminada:

- **Encabezados**: encabezados de cualquier nivel.
- **Vínculos**: vínculos.
- **Controles**: elementos que puedes usar, como botones, casillas de verificación y campos de texto.

Puedes agregar estos controles de lectura en la pantalla **Controles de lectura**, en **Navegación por elementos** y **Niveles de encabezado**:

- **Puntos de referencia**: puntos de referencia, como "principal" o "navegación".
- **Botones**
- **Casillas de verificación**
- **Botones de selección**
- **Editar campos**
- **Cuadros combinados**: cuadros combinados, como los menús desplegables.
- **Elementos enfocables**: elementos que pueden recibir el foco de entrada.
- **Imágenes y videos**
- **Listas**
- **Elementos de listas**
- **Tablas**
- **Vínculos visitados**: vínculos a páginas que abriste.
- **Vínculos sin visitar**: vínculos a páginas que no abriste.
- **Encabezado 1** a **Encabezado 6**: encabezados de un solo nivel.

Para agregar un control de lectura, consulta [](#commands). Para seleccionar controles de lectura, consulta [](#reading-controls).

También puedes moverte por elemento sin cambiar el control de lectura: asigna gestos a los comandos de la categoría **Navegación por elemento**, como **Siguiente encabezado**, **Encabezado anterior** y **Encabezado 1 siguiente**. Consulta [](#gestures). En un teclado físico, cada elemento tiene una combinación de teclas; consulta [](#keyboards).

El comando **Navegación**, que puedes agregar al menú de SandFly, muestra una lista de tipos de navegación para elegir, como caracteres, encabezados o puntos de referencia. Cuando está en el menú de SandFly, **Editar opciones de navegación**, debajo de él en la pantalla **Menú de SandFly**, elige qué tipos muestra. Consulta [](#commands).

#### Elementos en las apps {#web-elements-in-apps}

Cada control de lectura, gesto y combinación de teclas de elementos también funciona en las apps, así que un mismo conjunto de comandos sirve para moverse por páginas web y por apps. En las apps, los elementos son:

| Elemento | En las apps |
| --- | --- |
| Encabezados, y Encabezado 1 a Encabezado 6 | Elementos que la app marca como encabezados. Las apps no informan el nivel de los encabezados, así que cada nivel recorre todos los encabezados. |
| Vínculos | Vínculos dentro del texto. |
| Controles | Botones, casillas de verificación, interruptores, campos de texto, controles deslizantes y otros elementos que puedes usar. |
| Puntos de referencia | Barras de herramientas, barras de pestañas, barras de navegación y barras de búsqueda, paneles con título y contenedores con título. |
| Botones | Botones, botones de imagen y botones de acción flotantes. |
| Casillas de verificación | Casillas de verificación, interruptores y botones de activación. |
| Botones de selección | Botones de selección. |
| Editar campos | Campos de texto. |
| Cuadros combinados | Listas desplegables. |
| Elementos enfocables | Elementos que pueden recibir el foco de entrada. |
| Imágenes y videos | Imágenes, incluidas las que puedes activar. |
| Listas | Listas y colecciones que no son tablas. |
| Elementos de listas | Filas de la lista que tiene el foco. Consulta [](#reading-lists-tables). |
| Tablas | Tablas y cuadrículas con filas y columnas. |
| Vínculos visitados | Ninguno. Las apps no informan los vínculos visitados, así que SandFly lee "No hay más vínculos visitados". |
| Vínculos sin visitar | Todos los vínculos. |

Cuando el elemento siguiente está fuera de la pantalla, SandFly desplaza la lista en la que está, hasta 10 veces.

**Controles de lectura** > **Enlaces y Controles solo en contenido web**, desactivado de forma predeterminada, quita los controles de lectura **Vínculos** y **Controles** de la lista fuera del contenido web. Los gestos y las combinaciones de teclas siguen funcionando en todas partes.

Cuando el reconocimiento de pantalla de SandFly Pro agrega los elementos de una app que no los informa, esos elementos se leen, se encuentran al tocarlos y se recorren igual que los elementos de la app. Consulta [](#pro).

### Tablas en páginas web {#web-tables}

En una página web, el control de lectura **Tablas** pasa de una tabla a otra. Dentro de una tabla, los controles de lectura **Filas y columnas**, **Fila** y **Columna** se mueven entre celdas, igual que en las apps. Consulta [](#reading-tables).

Un teclado físico tiene más comandos para tablas, en la categoría **Tablas**, como ir al inicio o al final de una fila, una columna o una tabla, y leer el encabezado de la fila o de la columna. Consulta [](#keyboards).

### Acciones en páginas web {#web-actions}

Con **Controles de lectura** > **Cambiar el control de lectura automáticamente** activado, SandFly selecciona el control de lectura **Acciones** cuando el foco pasa a un elemento que tiene acciones. En las páginas web, SandFly solo lo selecciona en elementos que tienen acciones propias, no en texto ni en vínculos dentro del texto, para que un control de lectura que seleccionaste, como **Encabezados**, siga seleccionado mientras lees. En el siguiente elemento sin acciones, SandFly vuelve a seleccionar el control de lectura anterior. Cuando **Acciones** se seleccionó automáticamente y no tiene nada para el elemento enfocado, deslizar hacia arriba o hacia abajo usa el control de lectura al que reemplazó.

### Modo de navegación {#web-browse-mode}

El modo de navegación cambia lo que hacen las teclas de un teclado físico y los comandos de una pantalla braille. Con el modo de navegación activado, las teclas individuales se mueven por elemento, como H para el encabezado siguiente, en lugar de enviarse a la página. Con el modo de navegación desactivado, las teclas se envían a la página, para escribir en campos de texto y para los controles que usan las teclas de flecha. SandFly dice "Modo de navegación activado" o "Modo de navegación desactivado" cuando cambia. **Verbosidad** > **Anunciar si el modo de navegación se activa o desactiva** se puede poner en **Reproducir sonido** para reproducir un sonido en su lugar, en **Reproducir sonido y voz** para ambos, o en **Desactivado**.

Para activar o desactivar el modo de navegación, usa el comando **Activar o desactivar modo de navegación**, de la categoría **Web**, que puedes asignar a un gesto. Cada mapa de teclas también tiene una combinación de teclas para este comando. Consulta [](#keyboards).

En el modo de navegación, la tecla de búsqueda rápida junto con una letra o un dígito va al elemento siguiente que empieza con esa letra o ese dígito. **Combinaciones de teclas** > **Búsqueda rápida** > **Tecla de búsqueda rápida** elige la tecla; está desactivada de forma predeterminada. Consulta [](#keyboards-fast-search).

Estas opciones están en la pantalla **Navegación**:

- **Modo de navegación inteligente**: activa o desactiva el modo de navegación según el elemento enfocado. Activado de forma predeterminada. SandFly activa el modo de navegación cuando el foco pasa a un elemento del contenido web, y lo desactiva en los campos de texto y en los controles que usan las teclas de flecha, como controles deslizantes, cuadros de lista, barras de menú, menús, vistas de árbol, cuadrículas, cuadros combinados y botones de número. Cuando un comando de teclado mueve el foco de SandFly a uno de estos elementos, el foco de entrada también se mueve ahí. Si **Combinaciones de teclas** > **Comportamiento del mapa de teclas** > **Empezar a editar campos de texto** está en **Con Tab o al activarlo** o en **Al activarlo**, o mientras la navegación con teclas de flecha está activada, un campo de texto al que llegas con el teclado no recibe el foco de entrada, y el modo de navegación sigue activado hasta que activas el campo o escribes en él; consulta [](#keyboards-text-field-editing). Cuando tú mismo desactivas el modo de navegación en el contenido web, mover el foco dentro del contenido web no lo vuelve a activar. El modo de navegación también se desactiva cuando el foco de entrada pasa a un campo de texto o a un control deslizante en una app.
- **Recordar el modo de navegación en cada aplicación**: SandFly mantiene el modo de navegación tal como lo activaste o desactivaste por última vez en cada app. En una app donde no lo activaste ni lo desactivaste, el modo de navegación está desactivado, salvo que **Modo de navegación inteligente** lo active en el contenido web. Desactivado de forma predeterminada.

### Listas de elementos y direcciones {#web-lists}

Con un teclado físico, estos comandos, de la categoría **Web**, muestran listas de los elementos de la página:

- **Mostrar lista de encabezados**
- **Mostrar lista de puntos de referencia**
- **Mostrar lista de vínculos**
- **Mostrar lista de controles**
- **Mostrar lista de tablas**

Cada uno abre la búsqueda directa con la lista de un tipo de elemento. Selecciona un elemento para mover el foco a él. Fuera del contenido web, la lista de vínculos incluye cada vínculo del texto de un elemento, como los vínculos de un mensaje de chat, identificado por su texto. Al seleccionar uno, el foco pasa al elemento y se abre el vínculo. Un elemento cuyo texto completo es un solo vínculo aparece como el elemento. Con un teclado físico conectado, la búsqueda directa también tiene los botones **Todos**, **Encabezados**, **Puntos de referencia**, **Vínculos**, **Controles** y **Tablas**, que muestran un solo tipo de elemento. Consulta [](#reading-search).

**Leer URL** lee la dirección del vínculo enfocado, y **URL de la página de lectura** lee la dirección de la página. Ambos son comandos de teclado. Consulta [](#keyboards).

Para encontrar las direcciones web, las direcciones de correo electrónico y los números de teléfono escritos en el texto de un elemento, usa el control de lectura **Direcciones y números**. Consulta [](#reading-addresses).

### Opciones para el contenido web {#web-settings}

- **Navegación** > **Modo de navegación inteligente** y **Recordar el modo de navegación en cada aplicación**: consulta [](#web-browse-mode).
- **Controles de lectura** > **Enlaces y Controles solo en contenido web**: consulta [](#web-elements-in-apps).
- **Controles de lectura** > **Cambiar el control de lectura automáticamente**: consulta [](#web-actions).
- Un perfil de configuración se puede usar automáticamente mientras el foco está en el contenido web, por ejemplo, para usar otra velocidad de habla en las páginas web. Consulta [](#profiles).
