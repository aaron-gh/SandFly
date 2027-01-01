## Teclados físicos {#keyboards}

Puedes usar SandFly con un teclado Bluetooth o USB, o con el teclado integrado de un teléfono con teclado. SandFly ejecuta comandos con combinaciones de teclas, se mueve con las flechas y con letras sueltas donde tu mapa de teclas las usa, y puede dejar las teclas a la app que usas. Este capítulo describe **Combinaciones de teclas** en la configuración de SandFly y la configuración del teclado físico en **Escritura**. Para ver la combinación predeterminada de cada comando, consulta [](#appendix-keyboard-shortcuts).

Para aprender las combinaciones de teclas paso a paso, usa el instructivo del teclado. Consulta [](#getting-started).

### La tecla de SandFly {#keyboards-sandfly-key}

La mayoría de las combinaciones de teclas usan la tecla de SandFly junto con otras teclas, como tecla de SandFly + Flecha derecha para ir al siguiente elemento. La tecla de SandFly es una tecla, o dos teclas mantenidas a la vez, que eliges para cada mapa de teclas. Puede ser una de estas teclas, según el mapa de teclas:

- **Meta**: la tecla de Windows, junto a la tecla Alt izquierda. En los teclados de Apple, la tecla Comando.
- **Alt**
- **Ctrl + Alt**: las dos teclas mantenidas a la vez.
- **Ctrl + Meta**: las dos teclas mantenidas a la vez.
- **Ctrl**
- **Insertar**: en la mayoría de los teclados, en el grupo de seis teclas que está sobre las flechas.
- **Insertar teclado numérico**: la tecla 0 del teclado numérico, con Bloq Num desactivado.
- **Sym**, **Alt derecha**, **Mayús derecha** y **Fn**: teclas de los teléfonos con teclado. Consulta [](#keyboards-phones).

Insertar, Insertar del teclado numérico, Sym, Alt derecha, Mayús derecha y Fn son teclas que Android no trata como teclas modificadoras. SandFly las toma mientras están presionadas, y no llegan a las apps.

Con Meta como tecla de SandFly, presionar Meta sola una vez abre la lista de todas las apps, como hace Android. Presionar la tecla de SandFly dos veces rápido activa o desactiva el modo de navegación en los mapas de teclas donde esa es su combinación. Consulta [](#keyboards-browse-mode).

Para elegir la tecla de SandFly, consulta [](#keyboards-choose-sandfly-key).

### Mapas de teclas {#keyboards-keymaps}

Un mapa de teclas es un conjunto de combinaciones de teclas. SandFly tiene estos mapas de teclas:

- **Mapa de teclas de SandFly**: el mapa de teclas predeterminado. Su tecla de SandFly es Meta, Insertar o Insertar del teclado numérico; Meta de forma predeterminada.
- **Mapa de teclas de VoiceOver**: los comandos de teclado de VoiceOver en iPhone, con la tecla de SandFly como tecla VO. Su tecla de SandFly es Ctrl + Alt, Insertar o Insertar del teclado numérico; Ctrl + Alt de forma predeterminada. Meta ocupa el lugar de Comando. En el modo de navegación, las teclas sueltas se mueven como lo hace la Navegación rápida de una sola tecla en VoiceOver.
- **Mapa de teclas de NVDA**: la distribución para laptop de NVDA, que no necesita teclado numérico, con la tecla de SandFly como tecla NVDA. Su tecla de SandFly es Insertar, Insertar del teclado numérico o Meta; Insertar de forma predeterminada.
- **Mapa de teclas de JAWS**: las combinaciones de escritorio de JAWS, con sus teclas de laptop para clics y cursores, y con la tecla de SandFly como tecla JAWS. Su tecla de SandFly es Insertar, Insertar del teclado numérico o Meta; Insertar de forma predeterminada.
- **Mapa de teclas de Orca**: la distribución para laptop de Orca, con la tecla de SandFly como modificador de Orca. Su tecla de SandFly es Insertar, Insertar del teclado numérico, Meta o Alt; Insertar de forma predeterminada.
- **Teléfono con teclado**, **Teléfono con teclado, teclas únicas** y **Teléfono con teclado, una mano**: para teléfonos con un teclado integrado que no tiene Ctrl, Meta ni flechas. Consulta [](#keyboards-phones).
- **Mapa de teclas de BlackBerry**: teclas parecidas a las del lector de pantalla de BlackBerry 10, para teléfonos con teclado. El modo BlackBerry lo elige en los teléfonos con teclado. Consulta [](#keyboards-phones) y [](#profiles-blackberry-mode).
- Los mapas de teclas que creas. Consulta [](#keyboards-custom-keymaps).

En los mapas de teclas de NVDA, JAWS y Orca, las flechas y Tab se mueven sin la tecla de SandFly, como en una computadora. Consulta [](#keyboards-desktop). Cómo funcionan las teclas de cada mapa se define en **Comportamiento del mapa de teclas**, que tiene cada mapa de teclas. Consulta [](#keyboards-keymap-behavior).

En un teléfono con teclado, el mapa de teléfono con teclado es el mapa de teclas predeterminado. SandFly cambia un teléfono con teclado del mapa de teclas de SandFly al mapa de teléfono con teclado una sola vez, la primera vez que se inicia en él.

#### Elegir un mapa de teclas {#keyboards-choose-keymap}

1. En la configuración de SandFly, abre **Combinaciones de teclas**.
2. Selecciona **Seleccionar un mapa de teclas**.
3. Elige un mapa de teclas.

SandFly anuncia el mapa de teclas que queda activo. Cada mapa de teclas conserva sus propias combinaciones, su propia tecla de SandFly, su propia configuración de **Comportamiento del mapa de teclas** y su propia configuración de navegación con flechas, así que cambiar de mapa no modifica otro mapa.

#### Elegir la tecla de SandFly {#keyboards-choose-sandfly-key}

1. En la configuración de SandFly, abre **Combinaciones de teclas**.
2. Selecciona **Elegir tecla de SandFly**.
3. Elige una tecla.

**Elegir tecla de SandFly** define la tecla de SandFly del mapa de teclas en uso. Solo muestra las teclas que conservan todas las combinaciones predeterminadas del mapa; un mapa de teclas que creas ofrece todas las teclas de SandFly. Cada combinación predeterminada conserva sus teclas, con la nueva tecla de SandFly en lugar de la anterior. Las combinaciones que cambiaste se guardan por separado para cada tecla de SandFly de un mapa de teclas.

#### Mapas de teclas personalizados {#keyboards-custom-keymaps}

Puedes crear tus propios mapas de teclas. Un mapa nuevo empieza como copia del mapa de teclas en uso, con sus combinaciones, su tecla de SandFly y su configuración de **Comportamiento del mapa de teclas**, como las flechas que se mueven igual que en el mapa de teclas de NVDA.

Para crear un mapa de teclas:

1. Elige el mapa de teclas que quieres copiar. Consulta [](#keyboards-choose-keymap).
2. En **Combinaciones de teclas**, selecciona **Nuevo mapa de teclas**.
3. Escribe un nombre, o deja el campo vacío para usar el nombre que se muestra, como "Copia de Mapa de teclas de NVDA".
4. Selecciona **Aceptar**.

El nuevo mapa de teclas queda en uso. En un mapa copiado del mapa de teclas de SandFly o de VoiceOver, **Teclas sin la tecla de SandFly** tiene el valor **Fuera de campos de texto en edición**: las combinaciones sin la tecla de SandFly funcionan en cualquier lugar, salvo en un campo de texto en edición, donde las teclas van al campo, y esas combinaciones con Ctrl o Alt también funcionan en los campos de texto. Las teclas modificadoras presionadas solas van a la app, salvo Ctrl; consulta [](#keyboards-ctrl-in-apps).

Mientras usas un mapa de teclas que creaste, **Combinaciones de teclas** también tiene:

- **Cambiar el nombre del mapa de teclas**: cambia su nombre.
- **Borrar el mapa de teclas**: lo borra, después de que confirmas. Luego queda en uso el mapa de teclas predeterminado.

#### Exportar e importar mapas de teclas {#keyboards-keymap-files}

- **Exportar a archivo**: guarda el mapa de teclas en uso, con sus combinaciones y su tecla de SandFly, en un archivo que eliges.
- **Importar desde archivo**: agrega un mapa de teclas desde un archivo.
- **Subir al directorio de SandFly**: sube el mapa de teclas en uso, con las macros que ejecutan sus combinaciones.
- **Directorio de SandFly**: mapas de teclas que subieron usuarios de SandFly.

Estas opciones no están disponibles en los relojes. Para subir e instalar, consulta [](#profiles-item-directory). Para el formato del archivo, consulta [](#api-item-files).

#### Restablecer un mapa de teclas {#keyboards-reset-keymap}

**Restablecer el mapa de teclas** devuelve a cada combinación del mapa de teclas en uso sus teclas predeterminadas, a cada flecha su comando predeterminado y a cada opción de **Comportamiento del mapa de teclas** el valor **Predeterminado**. SandFly te pide que confirmes primero. No puedes deshacer el restablecimiento.

### La pantalla Combinaciones de teclas {#keyboards-settings}

**Combinaciones de teclas** en la configuración de SandFly tiene:

- **Buscar**: un campo que queda arriba mientras la lista se desplaza. A medida que escribes, muestra los comandos y las flechas que tienen cada palabra que escribiste en su nombre o en sus teclas, en lugar de la lista de la pantalla, y SandFly dice cuántos encontró. Al elegir uno se abre su combinación. Borra el campo para volver a ver la lista de la pantalla. Consulta [](#getting-started-search).
- **Mapa de teclas**: **Seleccionar un mapa de teclas**, **Elegir tecla de SandFly**, **Restablecer el mapa de teclas**, **Ver combinaciones de teclas del sistema**, **Nuevo mapa de teclas**, **Exportar a archivo**, **Subir al directorio de SandFly**, **Directorio de SandFly**, **Importar desde archivo** y, para los mapas de teclas que creaste, **Cambiar el nombre del mapa de teclas** y **Borrar el mapa de teclas**. **Ver combinaciones de teclas del sistema** abre la lista de las combinaciones de teclas de Android y de la app en uso.
- **Combinaciones de teclas en apps**: combinaciones que ejecutan otros comandos en una app. Consulta [](#keyboards-app-shortcuts).
- **Ctrl en apps**: las apps que reciben Ctrl. Consulta [](#keyboards-ctrl-in-apps).
- **Entrada del teclado para apps**: las apps que piden tomar las teclas. Consulta [](#keyboards-apps-take-keys).
- **Práctica de teclado**: activa la práctica de teclado. Consulta [](#keyboards-practice).
- **Comportamiento del mapa de teclas**: cómo funcionan las teclas del mapa de teclas en uso, y **Valores para todos los mapas de teclas**. Consulta [](#keyboards-keymap-behavior).
- **Navegación con flechas**: el interruptor y el comando de cada flecha. Consulta [](#keyboards-arrow-keys).
- **Búsqueda rápida**: **Tecla de búsqueda rápida** y **Navegación circular**. Consulta [](#keyboards-fast-search).
- Los comandos, por categoría, cada uno con su combinación. Cada categoría se abre y se cierra. Un comando cuya combinación funciona solo en el modo de navegación tiene "en el modo de navegación" después de su nombre, como "Navegar al encabezado siguiente en el modo de navegación".

Puedes cambiar las combinaciones y restablecer el mapa de teclas solo mientras SandFly está activado.

También puedes ver y cambiar la combinación de teclas de un comando en su pantalla, dentro de **Comandos**. Consulta [](#commands).

### Comportamiento del mapa de teclas {#keyboards-keymap-behavior}

Todos los mapas de teclas, los integrados y los que creas, tienen las mismas opciones en **Combinaciones de teclas** > **Comportamiento del mapa de teclas**. Se aplican al mapa de teclas en uso:

- **Empezar a editar campos de texto**: cuándo un campo de texto al que llegas con el teclado recibe el texto escrito y las flechas. Consulta [](#keyboards-text-field-editing).
- **Teclas sin la tecla de SandFly**: dónde funcionan las combinaciones que se presionan sin la tecla de SandFly.
  - **Solo en el modo de navegación**: como en los mapas de teclas de SandFly y de VoiceOver.
  - **Fuera de campos de texto en edición**: en cualquier lugar, salvo en un campo de texto en edición. Las combinaciones con Ctrl o Alt también funcionan en los campos de texto. Como en los mapas copiados de los mapas de teclas de SandFly y de VoiceOver.
  - **Navegación de escritorio**: como en los mapas de teclas de NVDA, JAWS y Orca. Consulta [](#keyboards-desktop).
  - **Teclas de teléfono con teclado físico**: como en los mapas de teléfono con teclado y de BlackBerry. Consulta [](#keyboards-phones).
- **Combinaciones de dos teclas seguidas**: si la tecla de SandFly + R o + O inicia una combinación de dos teclas. Consulta [](#keyboards-sequences). Activada en los mapas de teclas de SandFly y de VoiceOver. Cuando la activas en un mapa de teclas donde la tecla de SandFly + R o + O tiene una combinación, SandFly nombra los comandos que pierden esas teclas y te pide que confirmes.
- **Presionar dos veces y teclas mantenidas**: si las combinaciones pueden ser teclas presionadas dos veces, teclas mantenidas presionadas y teclas modificadoras presionadas solas. Consulta [](#keyboards-presses). Activada en los mapas de teléfono con teclado y de BlackBerry.
- **Valores para todos los mapas de teclas**: las mismas opciones, que cada mapa de teclas toma donde su opción es **Predeterminado**.

Cada opción de un mapa de teclas es **Predeterminado** hasta que eliges un valor. **Predeterminado** toma el valor elegido en **Valores para todos los mapas de teclas**. Donde ese valor es **El predeterminado de cada mapa**, cada mapa de teclas conserva su valor sin cambios, que se muestra después de **Predeterminado**, como "Predeterminado (Al llegar)". Por ejemplo, para que los campos de texto empiecen a editarse al activarlos en todos los mapas de teclas, define **Valores para todos los mapas de teclas** > **Empezar a editar campos de texto** como **Al activarlo**. Un mapa de teclas cuyo valor propio elegiste lo conserva.

En todos los mapas de teclas, una combinación puede ser cualquier conjunto de teclas, con o sin la tecla de SandFly. **Teclas sin la tecla de SandFly** define dónde funcionan las combinaciones sin la tecla de SandFly.

#### Empezar a editar campos de texto {#keyboards-text-field-editing}

**Empezar a editar campos de texto** tiene estos valores:

- **Al llegar**: mover el foco de SandFly a un campo de texto con el teclado le da el foco de entrada, así que puedes escribir en él de inmediato, y las flechas van al campo. En el contenido web, el modo de navegación se desactiva mientras **Navegación** > **Modo de navegación inteligente** está activado. Es el valor predeterminado de los mapas de teclas de SandFly, VoiceOver, NVDA, JAWS y Orca. Mientras la navegación con flechas está activada, funciona como **Al activarlo**.
- **Con Tab o al activarlo**: las flechas, las letras del modo de navegación, como E para el siguiente campo de edición, y otros movimientos leen un campo de texto sin darle el foco de entrada, y siguen de largo. Tab y Mayús + Tab, donde son combinaciones, le dan el foco de entrada al campo de texto al que llegan, y empieza la edición, como en NVDA. Es el valor predeterminado de un mapa de teclas donde Flecha derecha o Flecha izquierda solas, sin la tecla de SandFly, van al elemento siguiente o anterior.
- **Al activarlo**: los movimientos, incluidos Tab y Mayús + Tab, leen un campo de texto y siguen de largo. Es el valor predeterminado de los mapas de teléfono con teclado y de BlackBerry.

Con **Con Tab o al activarlo** y **Al activarlo**:

- Un campo de texto al que se movió el foco de SandFly se lee, y las flechas y las letras siguen de largo, también donde la app ya le dio el foco de entrada.
- Intro, o **Activar**, en ese campo de texto empieza a editarlo y desactiva el modo de navegación. Escribir en él también empieza a editarlo.
- En el contenido web, Esc en el campo de texto en edición deja de editarlo: el modo de navegación se activa, el foco de SandFly se queda en el campo y las teclas se mueven desde ahí. Donde el campo muestra una lista, como sugerencias, Esc va a la página, que cierra la lista; el siguiente Esc deja de editar.

Donde Tab y Mayús + Tab son combinaciones, como en **Navegación de escritorio**, empiezan desde el foco de SandFly cuando el foco de entrada está en otro lugar. En el contenido web, cuando el foco de SandFly y el foco de entrada están en el mismo elemento, Tab y Mayús + Tab van a la página, que mueve el foco de entrada en su propio orden de tabulación. Después del último elemento de una página web, Tab va a los controles del navegador y luego al principio de la página. Al salir de un campo de texto con Tab, el modo de navegación se vuelve a activar en el siguiente elemento del contenido web, mientras **Modo de navegación inteligente** está activado. Donde Tab no es una combinación, va a la app, que mueve el foco de entrada, y el campo de texto al que llega queda en edición.

Los controles cuyas teclas se mueven dentro de ellos, como un control deslizante y, en el contenido web, un grupo de botones de opción, una lista de pestañas, un cuadro de lista, un menú, un árbol, una cuadrícula, un cuadro combinado o un botón de número, reciben las flechas, Inicio, Fin, Re Pág y Av Pág mientras interactúas con ellos: después de activarlos, con Intro, Espacio o **Activar**, o al llegar con Tab donde Tab empieza a editar campos de texto. Mover el foco de SandFly a otro lugar termina la interacción. En el contenido web, Esc también la termina y activa el modo de navegación, salvo que el control esté expandido, como un cuadro combinado abierto, donde Esc va a la página.

### Cambiar una combinación de teclas {#keyboards-change-shortcut}

1. En la configuración de SandFly, abre **Combinaciones de teclas**.
2. Abre la categoría del comando, o escribe su nombre en el campo **Buscar**.
3. Selecciona el comando.
4. Presiona las teclas nuevas.
5. Presiona Intro, o selecciona **Guardar**.

En el cuadro de diálogo:

- Retroceso borra la combinación, así que el comando queda sin ninguna. **Borrar** hace lo mismo.
- Ctrl + Retroceso vuelve a definir la combinación predeterminada, en los mapas de teclas donde **Combinaciones de dos teclas seguidas** está activado.
- Esc, o **Cancelar**, cierra el cuadro de diálogo sin cambios.
- **Grabar Intro, Retroceso y Esc**, desactivado cada vez que se abre el cuadro de diálogo: mientras está activado, estas teclas se graban como parte de la combinación, solas o con otras teclas, como Intro sola en un mapa de teclas que creaste, o Ctrl + Retroceso. En ese caso, selecciona **Guardar**, **Borrar** o **Cancelar**, o presiona Atrás para cerrar el cuadro de diálogo.

Si otro comando tiene esas teclas, SandFly muestra "Asignado actualmente a" y el nombre de ese comando. Al guardar, el cuadro de diálogo **Combinación ya utilizada** pregunta si quieres quitarle las teclas a ese comando; selecciona **Aceptar** para asignarlas al comando que estás cambiando.

La combinación de **Activar o desactivar modo de navegación** también puede ser la tecla de SandFly presionada dos veces: presiónala dos veces en menos de medio segundo. Ctrl + Alt y Ctrl + Meta no se pueden presionar dos veces.

#### Combinaciones de dos teclas seguidas {#keyboards-sequences}

En los mapas de teclas donde **Comportamiento del mapa de teclas** > **Combinaciones de dos teclas seguidas** está activado, de forma predeterminada los mapas de teclas de SandFly y de VoiceOver, una combinación puede ser la tecla de SandFly + R o la tecla de SandFly + O seguida de una tercera tecla, como tecla de SandFly + O y luego H. Presiona la tercera tecla en menos de 3 segundos, con o sin la tecla de SandFly. La tercera tecla no puede ser Esc, Retroceso, Intro ni una tecla modificadora.

Para grabar una combinación así, presiona tecla de SandFly + R o tecla de SandFly + O y luego la tercera tecla.

#### Combinaciones que funcionan solo durante la edición {#keyboards-while-editing}

Selecciona **Solo durante la edición** en el cuadro de diálogo de la combinación para que funcione solo mientras se edita un campo de texto. Esa combinación se presiona sin la tecla de SandFly, y SandFly le quita sus teclas al campo de texto. Fuera de los campos de texto, las teclas funcionan como funcionarían sin la combinación. La combinación se muestra con "durante la edición" después de sus teclas, como "Alt + Espacio durante la edición".

#### Combinaciones que funcionan solo en el modo de navegación {#keyboards-in-browse-mode}

En los mapas de teclas donde **Comportamiento del mapa de teclas** > **Teclas sin la tecla de SandFly** no es **Solo en el modo de navegación**, selecciona **Solo en el modo de navegación** en el cuadro de diálogo de la combinación para que funcione solo en el modo de navegación. Esa combinación es una tecla presionada sin la tecla de SandFly, una vez o mantenida. En el modo de navegación, tiene prioridad sobre una combinación de las mismas teclas sin **Solo en el modo de navegación**, que entonces se ejecuta con la tecla de SandFly más esas teclas. Fuera del modo de navegación, las teclas funcionan como funcionarían sin la combinación. La combinación se muestra con "en el modo de navegación" después de sus teclas, como "B en el modo de navegación" o "B mantenida en el modo de navegación".

#### Presionar dos veces y teclas mantenidas {#keyboards-presses}

En los mapas de teclas donde **Comportamiento del mapa de teclas** > **Presionar dos veces y teclas mantenidas** está activado, de forma predeterminada los mapas de teléfono con teclado y de BlackBerry, una combinación también puede ser:

- Una tecla modificadora presionada sola, como Sym sola o Mayús + Sym. Esa pulsación llega a la app, salvo que tenga una combinación.
- Una tecla, o teclas modificadoras, presionadas dos veces rápido, como Alt dos veces. La primera pulsación va a la app como siempre; la segunda ejecuta la combinación.
- Teclas modificadoras mantenidas solas durante medio segundo, como Alt + Mayús mantenidas.
- Otra tecla mantenida, como K mantenida. Mientras escribes, las teclas mantenidas escriben como siempre.

Para grabarlas, presiona las teclas de la misma forma en el cuadro de diálogo de la combinación. En estos mapas de teclas, el cuadro de diálogo no graba combinaciones de dos teclas seguidas, e Intro presionada una vez guarda la combinación un momento después; Intro presionada dos veces graba Intro dos veces. Retroceso borra la combinación. Con **Grabar Intro, Retroceso y Esc** activado, Intro y Retroceso se graban como cualquier otra tecla.

### Combinaciones de teclas en apps {#keyboards-app-shortcuts}

**Combinaciones de teclas** > **Combinaciones de teclas en apps** define combinaciones de teclas para una app. Tienen prioridad sobre las combinaciones del mapa de teclas mientras se muestra la app. Una combinación definida como **Sin asignar** en una app le deja sus teclas a la app.

1. En **Combinaciones de teclas**, selecciona **Combinaciones de teclas en apps**.
2. Selecciona **Agregar app** y elige la app.
3. En **Combinaciones de teclas**, selecciona **Agregar combinación de teclas**, presiona las teclas y selecciona **Guardar**.
4. Elige una categoría y luego un comando, o elige **Sin asignar**.

**Agregar combinación de teclas** solo está disponible mientras SandFly está activado. Selecciona una combinación para **Elegir comando** o **Quitar**. **Quitar app** quita los gestos y las combinaciones de la app, después de que confirmas cuando hay más de uno.

La misma pantalla tiene los gestos de cada app. Para los gestos en apps, consulta [](#gestures).

**Subir al directorio de SandFly**, en la pantalla de una app, sube sus gestos y sus combinaciones de teclas, con las macros que ejecutan, y **Directorio de SandFly** muestra los que subieron usuarios de SandFly. Consulta [](#profiles-item-directory).

### Buscar una combinación de teclas {#keyboards-shortcut-list}

**Mostrar la lista de combinaciones de teclas** abre una lista de todos los comandos con su combinación, en la que puedes buscar. Su combinación predeterminada es tecla de SandFly + Mayús + / en los mapas de teclas de SandFly, VoiceOver, NVDA, JAWS y Orca; tecla de SandFly + Q en los mapas de teléfono con teclado y de BlackBerry; y Q en los mapas de teléfono con teclado de teclas únicas y de una mano.

El campo **Buscar** de **Combinaciones de teclas** encuentra un comando por su nombre o sus teclas en la configuración. Para ver las combinaciones predeterminadas de cada mapa de teclas, consulta [](#appendix-keyboard-shortcuts).

### Abrir una app escribiendo su nombre {#keyboards-app-search}

**Escribir el nombre de una app en el teclado para abrirla**, en el grupo **Acciones del sistema** de **Comandos**, abre la búsqueda de apps en la parte superior de la pantalla. No tiene combinación predeterminada. Para asignarle una, consulta [](#keyboards-change-shortcut).

Escribe el comienzo del nombre de una app. SandFly anuncia cada letra y la primera app cuyo nombre, o una palabra de él, empieza con esas letras, como "Calendario, 1 de 3". No importan las mayúsculas, los espacios ni los acentos. Una letra que no coincide con ninguna app se descarta, y SandFly anuncia "No hay apps".

- Presiona Flecha abajo o Flecha arriba para ir a la app siguiente o anterior.
- Presiona Retroceso para borrar la última letra.
- Presiona Intro para abrir la app.
- Presiona Esc para cerrar la búsqueda de apps. SandFly anuncia "Búsqueda de apps cerrada".

Mientras la búsqueda de apps está abierta, las teclas no llegan a la app que está en la pantalla. Las teclas presionadas con la tecla de SandFly, Ctrl, Meta o Alt izquierda ejecutan sus combinaciones de teclas. La búsqueda de apps se cierra cuando tocas la pantalla, cuando se abre otra app y cuando se apaga la pantalla.

Para la búsqueda de apps en braille, consulta [](#braille-commands-apps).

Para escribir un comando por voz en el teclado, consulta [](#voice-commands-typed).

### Práctica de teclado {#keyboards-practice}

Mientras la práctica de teclado está activada, SandFly dice cada tecla que presionas y el comando que ejecuta, y no ejecuta nada. Las teclas no llegan a las apps. Úsala para aprender las teclas de un teclado y las combinaciones de tu mapa de teclas.

Las teclas se nombran en el idioma de SandFly, como Espacio, Buscar y Punto. Los nombres de las teclas en la lista de combinaciones de teclas son los mismos. Las letras, los dígitos y las teclas de función se nombran como en el teclado. Una tecla que no tiene nombre en SandFly se dice con su nombre en Android, en inglés.

- Las teclas se dicen como las nombra la lista de combinaciones de teclas, seguidas de su comando, como "Mayús derecha + W, Leer el título de la ventana". Las teclas sin comando se dicen solas.
- Una tecla modificadora se dice cuando la presionas, con el comando de las teclas modificadoras presionadas solas. La tecla de SandFly presionada sola también se dice como tecla de SandFly, como "Mayús derecha, tecla de SandFly, Elemento siguiente".
- Las teclas presionadas dos veces, las teclas mantenidas y la segunda tecla de una combinación de dos teclas seguidas se dicen con su comando, como "Alt dos veces" o "Alt + Mayús mantenidas".
- Mientras la navegación con flechas está activada, las flechas se dicen con sus comandos de navegación con flechas.
- Una tecla mantenida se dice una sola vez.

Para activar la práctica de teclado, selecciona **Combinaciones de teclas** > **Práctica de teclado** o **Ayuda y comentarios** > **Práctica de teclado**, o presiona la combinación de **Activar o desactivar la práctica de teclado**: tecla de SandFly + K en el mapa de teclas de VoiceOver, tecla de SandFly + 1 en los mapas de NVDA y JAWS, tecla de SandFly + H en el mapa de Orca, tecla de SandFly + Mayús + K en los mapas de teléfono con teclado, de teléfono con teclado de teclas únicas y de BlackBerry, y K mantenida en el mapa de teléfono con teclado de una mano. El mapa de teclas de SandFly no tiene combinación predeterminada. SandFly dice "Práctica de teclado activada".

Para desactivarla, vuelve a presionar la combinación, Atrás o Esc. SandFly dice "Práctica de teclado desactivada". La práctica de teclado también se desactiva cuando SandFly se reinicia o se suspende.

**Activar o desactivar la práctica de teclado** está en la categoría **SandFly**, así que también puedes asignarlo a un gesto o agregarlo al menú de SandFly. Las teclas de volumen presionadas sin la tecla de SandFly cambian el volumen como siempre. La lección **Práctica de teclado** del instructivo del teclado es distinta: solo dice combinaciones de teclas, en la pantalla del instructivo. Para abrirla, elige **Contenido** en el instructivo del teclado, o ejecuta **Practicar combinaciones de teclas**, tecla de SandFly + 0 en el mapa de teclas de SandFly.

### Modo de navegación {#keyboards-browse-mode}

En el modo de navegación, las teclas sueltas sin la tecla de SandFly mueven el foco de SandFly, como en un lector de pantalla de computadora: en el mapa de teclas de SandFly, H va al encabezado siguiente, K al vínculo siguiente, B al botón siguiente, D al punto de referencia siguiente y F al control siguiente, y Mayús con la tecla va hacia atrás. Las flechas se mueven por línea y por carácter, y Ctrl con Flecha izquierda o Flecha derecha, por palabra. El modo de navegación funciona en el contenido web y en las apps.

La combinación predeterminada de **Activar o desactivar modo de navegación** es:

| Mapa de teclas | Combinación |
| --- | --- |
| Mapa de teclas de SandFly | Tecla de SandFly presionada dos veces |
| Mapa de teclas de VoiceOver | Tecla de SandFly + Q |
| Mapa de teclas de NVDA | Tecla de SandFly + Espacio |
| Mapa de teclas de JAWS | Tecla de SandFly + Z |
| Mapa de teclas de Orca | Tecla de SandFly + A |
| Teléfono con teclado, teclas únicas | Tecla de SandFly presionada dos veces; tecla de SandFly + Q con Alt como tecla de SandFly |
| Teléfono con teclado, una mano | Tecla de SandFly mantenida |

SandFly dice "Modo de navegación activado" o "Modo de navegación desactivado". Para que reproduzca un sonido en su lugar, define **Verbosidad** > **Anunciar si el modo de navegación se activa o desactiva** como **Reproducir sonido**, o como **Reproducir sonido y voz** para ambos.

En los mapas de teléfono con teclado, los comandos que en otros mapas necesitan el modo de navegación funcionan sin él. En el mapa de teléfono con teclado de teclas únicas, el modo de navegación cambia lo que hacen las letras: B, C, D, I, K, L, R, T, U, V, X y las teclas numéricas del 1 al 6 se mueven como en el modo de navegación del mapa de teclas de SandFly, y H, F, E y G se mueven por encabezado, control, campo de edición y gráfico dentro y fuera del modo de navegación. La tecla de SandFly con una de estas letras ejecuta su combinación fuera del modo de navegación, como tecla de SandFly + B para la parte inferior de la pantalla y tecla de SandFly + K para moverse por el control de lectura. K y Mayús + K en el modo de navegación son **Navegar al vínculo siguiente, segunda tecla** y **Navegar al vínculo anterior, segunda tecla** en **Combinaciones de teclas**. El mapa de teléfono con teclado de una mano tiene las mismas letras, mantenidas en lugar de Mayús + la letra para ir hacia atrás, como B mantenida para el botón anterior; para ejecutar la combinación de una letra fuera del modo de navegación, desactiva el modo de navegación. Consulta [](#keyboards-phones).

Dos opciones de **Navegación** cambian cuándo está activado el modo de navegación:

- **Navegación** > **Modo de navegación inteligente**: desactiva el modo de navegación cuando el foco va a un campo de texto en el contenido web, para que puedas escribir, y lo vuelve a activar cuando el foco va a un elemento que no es un campo de texto. Está activado de forma predeterminada. Donde **Empezar a editar campos de texto** es **Con Tab o al activarlo** o **Al activarlo**, ir a un campo de texto no le da el foco de entrada, así que el modo de navegación sigue activado hasta que activas el campo o, con **Con Tab o al activarlo**, llegas a él con Tab. Consulta [](#keyboards-text-field-editing).
- **Navegación** > **Recordar el modo de navegación en cada aplicación**: mantiene el modo de navegación como lo activaste o desactivaste por última vez en cada app. En una app donde no lo activaste ni lo desactivaste, el modo de navegación está desactivado, salvo que **Modo de navegación inteligente** lo active en el contenido web. Está desactivado de forma predeterminada.

Para la navegación por elementos web, consulta [](#web).

#### Búsqueda rápida {#keyboards-fast-search}

En el modo de navegación, la tecla de búsqueda rápida con una letra o un dígito mueve el foco de SandFly al siguiente elemento que empieza con esa letra o ese dígito. Mayús con las dos teclas va al anterior. No importan las mayúsculas ni los acentos: E encuentra "Email" y "Écran".

Para elegir la tecla, ve a **Combinaciones de teclas** > **Búsqueda rápida** > **Tecla de búsqueda rápida**. Está desactivada de forma predeterminada. La lista tiene Alt, Ctrl y Meta, cada una izquierda o derecha, Sym y Fn, salvo las teclas que forman parte de la tecla de SandFly del mapa de teclas. Si cambias la tecla de SandFly a una que incluye la tecla de búsqueda rápida, la búsqueda rápida queda desactivada en ese mapa de teclas.

La búsqueda rápida no funciona en un campo de texto en el que estás escribiendo. Mientras mantienes presionada la tecla de búsqueda rápida, sus letras y dígitos no ejecutan otras combinaciones.

**Combinaciones de teclas** > **Búsqueda rápida** > **Navegación circular**: cuando ningún elemento después del foco de SandFly empieza con la letra, la búsqueda continúa desde la parte superior de la pantalla, o desde la parte inferior al ir hacia atrás. Está activada de forma predeterminada. Cuando no encuentra ningún elemento, SandFly dice "No encontrado".

### Navegación con flechas {#keyboards-arrow-keys}

Mientras la navegación con flechas está activada, las flechas ejecutan comandos sin la tecla de SandFly: solas, dos presionadas a la vez, o con Ctrl o Alt. Los comandos predeterminados son los de las flechas de VoiceOver en iPhone:

| Teclas | Comando |
| --- | --- |
| Flecha derecha, Flecha izquierda | Elemento siguiente, elemento anterior |
| Flecha abajo, Flecha arriba | Ajustar control de lectura abajo, arriba |
| Flecha izquierda + Flecha derecha a la vez | **Activar o desactivar la navegación con flechas** |
| Flecha arriba + Flecha abajo a la vez | Activar el elemento |
| Flecha arriba + Flecha derecha, Flecha arriba + Flecha izquierda a la vez | Seleccionar control de lectura siguiente, control de lectura anterior |
| Ctrl + Flecha arriba, Ctrl + Flecha abajo | Primer elemento, último elemento de la pantalla |
| Alt + Flecha arriba, Alt + Flecha abajo | Desplazarse hacia atrás, desplazarse hacia adelante |
| Alt + Flecha izquierda, Alt + Flecha derecha | Desplazar hacia la derecha, desplazar hacia la izquierda |

Flecha abajo + Flecha derecha, Flecha abajo + Flecha izquierda, Ctrl + Flecha izquierda y Ctrl + Flecha derecha no tienen comando de forma predeterminada.

Para activar o desactivar la navegación con flechas, presiona Flecha izquierda y Flecha derecha a la vez, o activa o desactiva **Combinaciones de teclas** > **Navegación con flechas** > **Navegación con flechas**. **Activar o desactivar la navegación con flechas** también es un comando que puedes asignar a un gesto. La navegación con flechas está desactivada de forma predeterminada, salvo donde **Comportamiento del mapa de teclas** > **Teclas sin la tecla de SandFly** es **Teclas de teléfono con teclado físico**, como en los mapas de teléfono con teclado, donde está activada para las flechas que envía un trackpad, como el trackpad del Zinwa Q25.

Para cambiar el comando de una flecha:

1. En **Combinaciones de teclas**, abre **Navegación con flechas**.
2. Selecciona las flechas, como "Flecha arriba + Flecha abajo".
3. Elige un comando de la lista, la misma lista que para un gesto.

Una tecla que forma parte de dos teclas presionadas a la vez ejecuta su comando al soltarla, salvo que presiones primero la segunda tecla. Mientras se edita un campo de texto, las flechas solas mueven el cursor; las teclas presionadas a la vez siguen ejecutando sus comandos, y Flecha izquierda + Flecha derecha desactiva la navegación con flechas cuando ambas se mantienen presionadas durante 0,4 segundos.

Mientras la navegación con flechas está activada, ir a un campo de texto lo lee sin darle el foco de entrada, y las flechas siguen de largo, también donde la app ya le dio el foco de entrada al campo, sea cual sea el valor de **Empezar a editar campos de texto**. El campo queda en edición cuando lo activas, por ejemplo con Flecha arriba + Flecha abajo o Intro, o cuando escribes en él. Una pantalla nueva que se abre con el foco de SandFly en un campo de texto con foco de entrada empieza con el campo en edición. En los mapas de teléfono con teclado, en una pantalla nueva donde otro elemento tiene el foco de SandFly, las letras se escriben en el campo de texto con foco de entrada, y las flechas van a él una vez que escribiste. Mientras interactúas con un control, como un control deslizante, las flechas solas van a él. Consulta [](#keyboards-text-field-editing).

Cada mapa de teclas tiene sus propios comandos de flechas y su propio interruptor. En los mapas de teclas cuyas flechas mueven el foco de SandFly, como el mapa de teclas de NVDA, la navegación con flechas está desactivada de forma predeterminada; mientras está activada, las flechas ejecutan sus comandos en su lugar.

### Navegación de escritorio {#keyboards-desktop}

En los mapas de teclas de NVDA, JAWS y Orca, en los mapas copiados de ellos y en los mapas cuyo **Comportamiento del mapa de teclas** > **Teclas sin la tecla de SandFly** es **Navegación de escritorio**:

- Flecha abajo y Flecha arriba van al elemento siguiente y al anterior. Flecha izquierda y Flecha derecha se mueven por carácter, y Ctrl con ellas, por palabra. Ctrl + Inicio y Ctrl + Fin van al primer y al último elemento. Estas combinaciones son las predeterminadas de los mapas de teclas de NVDA, JAWS y Orca.
- Tab y Mayús + Tab van al elemento siguiente o anterior que puede recibir el foco de entrada. En el contenido web, empiezan desde el foco de SandFly cuando es distinto del foco de entrada. Cuando ambos están en el mismo elemento web, la página gestiona Tab y Mayús + Tab en su propio orden de tabulación. Con **Empezar a editar campos de texto** definido como **Al activarlo**, puedes leer un campo de texto, seguir de largo y presionar Intro para editarlo. Consulta [](#keyboards-text-field-editing).
- Intro hace clic en el elemento que tiene el foco de SandFly, salvo que tenga el foco de entrada.
- Esc equivale a Atrás.
- En un campo de texto en edición, estas teclas van al campo de texto.

En el modo de navegación, las letras sueltas se mueven por elemento, como lo hacen la navegación con una sola letra, las teclas de navegación rápida y la navegación estructural en NVDA, JAWS y Orca.

Ctrl + Flecha abajo y Ctrl + Flecha arriba van al párrafo siguiente y al anterior. En el mapa de teclas de NVDA, P y Mayús + P también lo hacen, en el modo de navegación. Son **Navegar al párrafo siguiente, segunda tecla** y **Navegar al párrafo anterior, segunda tecla** en **Combinaciones de teclas**, donde puedes cambiarlas o asignarlas en otros mapas de teclas.

#### Navegación de objetos {#keyboards-object-navigation}

Los comandos de **Navegación de objetos** mueven el foco de SandFly por los elementos tal como la app los organiza, incluidos los contenedores que el foco de SandFly normalmente salta:

- **Ir al objeto contenedor**
- **Ir al primer objeto contenido**
- **Ir al objeto siguiente**
- **Ir al objeto anterior**

Un contenedor sin etiqueta se lee como "Grupo" con su cantidad de elementos.

#### Cursor de revisión {#keyboards-review-cursor}

El cursor de revisión lee el texto de la pantalla por línea, palabra y carácter tal como está dispuesto, de arriba abajo y de izquierda a derecha, sin mover el foco de SandFly. Los elementos que están uno al lado del otro en la pantalla se leen como una sola línea. Los comandos de **Revisión de pantalla** son:

- **Revisar la línea anterior**, **Revisar la línea actual**, **Revisar la línea siguiente**
- **Revisar la palabra anterior**, **Revisar la palabra actual**, **Revisar la palabra siguiente**
- **Revisar el carácter anterior**, **Revisar el carácter actual**, **Revisar el carácter siguiente**
- **Revisar la línea superior**, **Revisar la línea inferior**, **Revisar el inicio de la línea**, **Revisar el final de la línea**
- **Hacer clic en el cursor de revisión**, **Hacer un clic largo en el cursor de revisión**: hacen clic en el elemento que está en el cursor de revisión, o tocan la pantalla en ese lugar.
- **Mover el cursor de revisión al foco de SandFly**, **Mover el foco de SandFly al cursor de revisión**
- **Activar el cursor de revisión**, **Desactivar el cursor de revisión**
- **Reconocer texto en la pantalla**: reconoce el texto de una captura de la pantalla y lo muestra para revisarlo, incluido el texto que las apps no informan. Requiere Android 11 o una versión posterior.

Los comandos de revisión empiezan donde está el foco de SandFly, salvo que el cursor de revisión esté activado. Mientras el cursor de revisión está activado, y mientras se muestra el texto reconocido, estas teclas mueven el cursor de revisión y hacen clic con él en lugar de llegar a la app:

- Flecha arriba y Flecha abajo: línea anterior y siguiente.
- Flecha izquierda y Flecha derecha: carácter anterior y siguiente. Con Ctrl: palabra anterior y siguiente.
- Inicio y Fin: inicio y final de la línea. Con Ctrl: línea superior e inferior.
- Re Pág y Av Pág: línea superior e inferior.
- Intro: clic. Mayús + Intro: clic largo.
- Esc: cierra el texto reconocido.

En el mapa de teclas de JAWS, el cursor de revisión funciona como el cursor de JAWS; en el mapa de Orca, como la revisión plana. Estos comandos tienen combinaciones en los mapas de teclas de NVDA, JAWS y Orca. En otros mapas de teclas, puedes asignarlas en **Combinaciones de teclas**.

### Dejar teclas a las apps {#keyboards-pass-keys}

Algunas apps usan teclas que SandFly también usa. Estos comandos les dejan las teclas a la app:

- **Pasar al sistema**: la siguiente tecla, o teclas presionadas a la vez, que presiones después de la combinación van a la app en lugar de a SandFly. SandFly dice "Se ignorará la siguiente pulsación de tecla".
- **Pasar a esta app las teclas sin la tecla de SandFly**: la app que se muestra recibe todas las teclas presionadas sin la tecla de SandFly, como las flechas y las letras del modo de navegación, hasta que vuelvas a ejecutar el comando en esa app. SandFly dice "Pasando teclas a" o "No se pasan teclas a" y el nombre de la app, y guarda la elección para cada app. Mientras el cursor de revisión está activado, sigue tomando sus teclas.
- **Activar o desactivar la entrada de teclado de SandFly**: todas las teclas van a Android, también las combinaciones con la tecla de SandFly, hasta que vuelvas a presionar la combinación de este comando. SandFly dice "Se desactivó la entrada de teclado de SandFly" o "Se activó la entrada de teclado de SandFly". La entrada de teclado se vuelve a activar cuando SandFly se reinicia.

Las combinaciones predeterminadas son:

| Mapa de teclas | Pasar al sistema | Pasar a esta app las teclas sin la tecla de SandFly | Activar o desactivar la entrada de teclado de SandFly |
| --- | --- | --- | --- |
| Mapa de teclas de SandFly | Tecla de SandFly + Mayús + Esc | Ninguna | Tecla de SandFly + Mayús + K |
| Mapa de teclas de VoiceOver | Ninguna | Ninguna | Tecla de SandFly + Mayús + ; |
| Mapa de teclas de NVDA | Tecla de SandFly + F2 | Tecla de SandFly + Mayús + Espacio | Tecla de SandFly + Mayús + K |
| Mapa de teclas de JAWS | Tecla de SandFly + 3 | Tecla de SandFly + Mayús + Z | Tecla de SandFly + Mayús + K |
| Mapa de teclas de Orca | Tecla de SandFly + Retroceso | Tecla de SandFly + Mayús + A | Tecla de SandFly + Mayús + ; |
| Teléfono con teclado | Tecla de SandFly + P | Tecla de SandFly + Mayús + Q | Tecla de SandFly + Mayús + P |
| Teléfono con teclado, teclas únicas | Tecla de SandFly + P | Mayús + Q | Tecla de SandFly + Mayús + P |
| Teléfono con teclado, una mano | P | Q mantenida | Tecla de SandFly + P |

Estos comandos están en la categoría **Activación**. Un script también puede hacer que SandFly pase todas las teclas a su app; volver a activar la entrada de teclado de SandFly termina eso. Consulta [](#scripts).

#### Ctrl en apps {#keyboards-ctrl-in-apps}

Presionar Ctrl sola pausa la voz, y SandFly no deja que la pulsación y el soltado de Ctrl lleguen a las apps, para que apps como YouTube no muestren su lista de combinaciones de teclas. Las combinaciones con Ctrl, como Ctrl + C, siguen llegando a las apps.

Las apps que necesitan la propia tecla Ctrl, como las apps de escritorio remoto y los escritorios de Linux, pueden recibirla. Ve a **Combinaciones de teclas** > **Ctrl en apps** y marca las apps, o ejecuta en la app el comando **Ctrl en esta app**, que no tiene combinación asignada de forma predeterminada. El comando dice "Ctrl va a la app" o "Ctrl solo pausa la voz", o "No hay ninguna app en primer plano" cuando ninguna app está en primer plano. En esas apps, Ctrl sola sigue pausando la voz. Mientras la entrada de teclado de SandFly está desactivada, Ctrl llega a todas las apps.

#### Apps que toman las teclas {#keyboards-apps-take-keys}

Las apps pueden tomar teclas de SandFly, como las apps de escritorio remoto y las apps que asignan teclas a sus propias acciones. Lo declaran en su manifiesto o lo piden mientras se ejecutan, para todas las teclas o solo para algunas, mientras están en primer plano o también mientras otra app lo está. Las teclas que toma una app van a Android sin que SandFly haga nada con ellas: no se ejecuta ningún comando y la voz no se detiene. Las teclas de volumen se quedan con SandFly, salvo que la app las nombre.

SandFly dice "Entrada del teclado para" y el nombre de la app cuando una app empieza a tomar todas las teclas, y "Se activó la entrada de teclado de SandFly" cuando deja de hacerlo. Mientras el dispositivo está bloqueado, solo una app en primer plano toma las teclas.

- **Activar o desactivar la entrada de teclado de SandFly** se queda con SandFly. Si lo presionas mientras una app toma todas las teclas, recupera las teclas hasta que la app las vuelva a pedir o vuelva al primer plano. Si lo presionas otra vez, se las devuelve a la app.
- **Combinaciones de teclas** > **Entrada del teclado para apps** muestra las apps que piden teclas. Desmarca una app para no darle las teclas.

Para la API, consulta [](#api-keyboard-input).

### Mantener un toque {#keyboards-touch-hold}

**Mantener un toque en el elemento enfocado** apoya un toque en el centro del elemento enfocado, como lo haría un dedo, y lo mantiene durante el tiempo que elijas. Úsalo con los botones que actúan mientras un dedo se queda sobre ellos, como el botón de mensaje de voz de Telegram: la grabación sigue mientras el toque está apoyado, y el mensaje se envía cuando el toque se levanta. **Mantener presionado** no hace esto.

- Mantén presionadas las teclas: el toque se apoya y se queda mientras las mantienes. Al soltar la última tecla de la combinación, como V, se levanta; puedes soltar primero la tecla de SandFly. SandFly no dice nada.
- Presiona y suelta las teclas en menos de medio segundo: el toque se queda apoyado sin las teclas. SandFly dice "Toque mantenido". Para levantarlo, vuelve a presionar la combinación, Atrás o Esc. SandFly dice "Toque levantado".

La combinación predeterminada es tecla de SandFly + V en los mapas de teléfono con teclado, de teclas únicas y de BlackBerry, y V en el mapa de teléfono con teclado de una mano; los demás mapas de teclas no tienen ninguna. Mientras se mantiene un toque, las demás teclas funcionan como siempre, y los toques pasan a la app en toda la pantalla. El toque se levanta después de 10 minutos, cuando el elemento ya no está en la pantalla y cuando SandFly se suspende. Otro toque enviado a la pantalla, como **Activar con un toque**, lo cancela.

El comando está en la categoría **Activación**, así que también puedes asignarlo a un gesto o agregarlo al menú de SandFly; si lo ejecutas así, el toque se queda apoyado hasta que vuelvas a ejecutar el comando o presiones Atrás o Esc. Requiere Android 11 o una versión posterior; en versiones anteriores, y cuando el elemento no está en la pantalla, SandFly dice "No disponible". Cuando ningún elemento tiene el foco, SandFly dice "Ningún elemento tiene el foco".

### Teléfonos con teclado {#keyboards-phones}

Los teléfonos con teclado son teléfonos con un teclado integrado que tiene letras, Mayús, Alt y a menudo Sym, pero no Ctrl, Meta ni flechas: los teléfonos Unihertz Titan, los BlackBerry KEYone, KEY2 y KEY2 LE, y los teléfonos Zinwa como el Q25. SandFly reconoce estos teléfonos y usa en ellos el mapa **Teléfono con teclado**. Puedes elegir cualquier mapa de teclas para teléfonos con teclado en cualquier teléfono.

- **Teléfono con teclado**: las combinaciones más usadas son pulsaciones de teclas que la escritura no usa, y funcionan en cualquier lugar, también en los campos de texto. La tecla de SandFly presionada sola va al elemento siguiente, y Mayús + la tecla de SandFly, al elemento anterior. Intro activa el elemento al que se movió el foco de SandFly. Alt presionada dos veces reproduce o pausa el contenido multimedia y contesta las llamadas. Alt + Mayús mantenidas selecciona el control de lectura siguiente. Las demás combinaciones son la tecla de SandFly con una letra, como tecla de SandFly + J, I y K para los controles de lectura, y T y B para la parte superior e inferior de la pantalla.
- **Mapa de teclas de BlackBerry**: el mapa de teléfono con teclado con teclas parecidas a las del lector de pantalla de BlackBerry 10 para teclado externo, con la tecla de SandFly en lugar de Ctrl. Tecla de SandFly + A lee desde arriba, y tecla de SandFly + Mayús + A, desde el elemento enfocado. Tecla de SandFly + Intro dice el elemento enfocado. Tecla de SandFly + S pausa la voz, y tecla de SandFly + Mayús + S oculta o muestra la pantalla. Tecla de SandFly + . dice el título de la pantalla. Tecla de SandFly + Mayús + T inicia Quick Tasks; consulta [](#gestures-quick-tasks). Las flechas, como las del trackpad del Zinwa Q25, se mueven según la opción de navegación con Derecha e Izquierda, y eligen la opción de navegación siguiente y anterior con Arriba y Abajo. Las combinaciones del mapa de teléfono con teclado que usan esas teclas se mueven: mantener presionado pasa a tecla de SandFly + Mayús + Intro, **Buscar un elemento en la pantalla** a tecla de SandFly + Mayús + Espacio, **Abrir la configuración de SandFly** a tecla de SandFly + Mayús + O y **Describir imagen** a tecla de SandFly + Z.
- **Teléfono con teclado, teclas únicas**: las teclas sueltas ejecutan comandos, como Espacio para el elemento siguiente y Mayús + Espacio para el anterior, H para el encabezado siguiente, y J, L, I y K para los controles de lectura. Las teclas sueltas funcionan fuera de los campos de texto en edición. La tecla de SandFly con cualquiera de estas teclas hace lo mismo en cualquier lugar, también en los campos de texto, así que tecla de SandFly + Espacio sale de un campo de texto. Mayús + Z bloquea o desbloquea los toques. La tecla de SandFly presionada dos veces activa o desactiva el modo de navegación. En el modo de navegación, las letras se mueven por elemento como en el mapa de teclas de SandFly, como B al botón siguiente y K al vínculo siguiente, y la tecla de SandFly con una letra ejecuta su combinación fuera del modo de navegación, como tecla de SandFly + T para la parte superior de la pantalla. Consulta [](#keyboards-browse-mode).
- **Teléfono con teclado, una mano**: para usar el teléfono con una mano. Cada combinación es una sola tecla: presionada, presionada dos veces o mantenida durante medio segundo, nunca dos teclas a la vez. Las teclas son las del mapa de teléfono con teclado de teclas únicas, y una tecla mantenida hace lo que ahí hace Mayús con la tecla, como H para el encabezado siguiente y H mantenida para el anterior, Supr para Atrás y Supr mantenida para Inicio, e Intro mantenida para mantener presionado. Espacio va al elemento siguiente. La tecla de SandFly presionada dos veces va al elemento anterior en cualquier lugar, también en los campos de texto, así que sale de un campo de texto. Con Alt como tecla de SandFly, Espacio mantenida va al elemento anterior en su lugar. La tecla de SandFly mantenida activa o desactiva el modo de navegación. Z mantenida bloquea o desbloquea los toques. Solo **Activar o desactivar la entrada de teclado de SandFly**, tecla de SandFly + P, y los comandos del teclado SandFly en los campos de texto necesitan dos teclas. Las teclas sueltas y las teclas mantenidas funcionan fuera de los campos de texto en edición.

En los cuatro mapas de teclas, y en otros mapas cuyo **Comportamiento del mapa de teclas** > **Teclas sin la tecla de SandFly** es **Teclas de teléfono con teclado físico**:

- Intro, presionada después de que el foco de SandFly se movió a un elemento, activa ese elemento. Después de escribir, Intro va a la app, para que envíe un mensaje. Donde el foco de SandFly está en el campo de texto en edición, Intro va a la app. En un campo de texto al que se movió el foco de SandFly, Intro activa el campo, aunque tenga el foco de entrada.
- Los comandos que en otros mapas de teclas necesitan el modo de navegación funcionan sin él.
- La navegación con flechas está activada de forma predeterminada. En los cuatro mapas de teclas, **Empezar a editar campos de texto** es **Al activarlo** de forma predeterminada. Una pulsación de un trackpad que envía Intro, como en el Zinwa Q25, activa el elemento.
- Con Alt como tecla de SandFly, Alt con una letra escribe su dígito o símbolo en un campo de texto en edición.
- Las combinaciones con Sym, Fn o Ctrl también funcionan en los campos de texto.
- Tecla de SandFly + L bloquea o desbloquea los toques en los mapas de teléfono con teclado y de BlackBerry; Mayús + Z, en el mapa de teléfono con teclado de teclas únicas; y Z mantenida, en el de una mano. Consulta [](#touch).
- Tecla de SandFly + V, y V en el mapa de teléfono con teclado de una mano, mantiene un toque en el elemento enfocado, como el botón de mensaje de voz de una app de mensajería. Consulta [](#keyboards-touch-hold).
- Tecla de SandFly + Y deletrea el campo de contraseña en edición, y tecla de SandFly + C activa o desactiva el modo de edición. Con Alt como tecla de SandFly, son tecla de SandFly + Mayús + Espacio y tecla de SandFly + Mayús + Intro. Consulta [](#keyboards-passwords) y [](#keyboards-editing-mode).

Para ver la lista completa de combinaciones, consulta [](#appendix-keyboard-shortcuts).

#### La tecla de SandFly en los teléfonos con teclado {#keyboards-phone-sandfly-key}

Los mapas de teléfono con teclado y el mapa de teclas de BlackBerry ofrecen Sym, Ctrl, Mayús derecha, Fn, Alt derecha, Alt y Meta como tecla de SandFly. De forma predeterminada, SandFly elige una tecla que la escritura no necesita en el teléfono:

- Ctrl, en los teléfonos Unihertz cuya configuración de teclado hace que la tecla Fn funcione como Ctrl, salvo el Titan 2 Elite.
- Mayús derecha, en el Unihertz Titan 2 Elite, el Zinwa Q25 y los teléfonos BlackBerry con tecla Mayús derecha.
- Sym, en los demás teléfonos con tecla Sym.
- Alt, en los teléfonos sin tecla Sym, como el primer Unihertz Titan.

Con Sym como tecla de SandFly, la capa de símbolos del teclado no está disponible desde Sym. En el Zinwa Q25, la tecla marcada como Sym envía Alt derecha. En el BlackBerry KEY2, Fn es la tecla Speed.

#### Configuración del teclado físico en Escritura {#keyboards-typing-settings}

**Escritura** > **Teclado físico** se muestra mientras hay un teclado físico conectado:

- **Las teclas de letras presionan los botones del teclado numérico**: en los teclados cuyas letras llevan números, como en los teléfonos BlackBerry, Unihertz y Zinwa, donde W, E y R son 1, 2 y 3, las teclas de letras presionan los botones del teclado del PIN de la pantalla de bloqueo, del teclado de llamadas, donde reproducen los tonos del teclado, y de las calculadoras, donde los caracteres Alt de las letras, como + y -, presionan los botones de los operadores. En la pantalla de bloqueo, las teclas de dígitos también presionan los botones del teclado del PIN, e Intro y Retroceso presionan sus botones Intro y Borrar. Una letra o un dígito presionado antes de que aparezca el teclado del PIN lo abre y escribe el dígito, o desbloquea el dispositivo donde no hace falta PIN, como mientras Extend Unlock lo mantiene desbloqueado. No se toman las teclas con un modificador, las teclas de dígitos fuera de la pantalla de bloqueo ni las teclas que se escriben en un campo de texto, como un campo de contraseña de la pantalla de bloqueo. Está activada de forma predeterminada, y solo se muestra en esos teclados.
- **Intro envía mensajes**: en el campo de mensaje de una app de mensajería, como Mensajes, WhatsApp, Telegram, Signal o Slack, con texto escrito, Intro presiona el botón Enviar de la app. Mayús + Intro y Alt + Intro van a la app, que escribe una línea nueva. Donde **Empezar a editar campos de texto** es **Con Tab o al activarlo** o **Al activarlo**, y mientras la navegación con flechas está activada, Intro en un campo de mensaje al que se movió el foco de SandFly activa el campo en lugar de enviar. Funciona con cualquier teclado físico, y está desactivada de forma predeterminada. La tecla Enviar de un teléfono con teclado, como la tecla verde de llamada del Zinwa Q25, presiona el botón Enviar en los mismos campos de mensaje, esté activada o desactivada esta opción. En esas apps también presiona un botón Enviar que se muestra fuera del campo, como el de un mensaje de voz que se está grabando; en otros lugares va al teléfono como siempre.
- **Teclado SandFly**: abre la lista de teclados en la configuración de Android, donde activas el teclado SandFly. Consulta [](#keyboards-sandfly-keyboard).
- **Escritura al mantener presionada una tecla**: lo que escribe una tecla mantenida con el teclado SandFly.
- **Caracteres con doble pulsación**: lo que escribe una tecla presionada dos veces con el teclado SandFly. Consulta [](#keyboards-double-press).
- **Doble espacio escribe un punto**: con el teclado SandFly, Espacio presionado dos veces después de una palabra escribe un punto y un espacio. Desactivada de forma predeterminada.
- **Entrada braille**, **Presiones de teclas braille** y **Teclas braille**: seis teclas escriben celdas braille. **Entrada braille** está desactivada de forma predeterminada. Consulta [](#keyboards-braille-input).
- **Contracciones UEB** y **Abreviaturas**: con el teclado SandFly, Espacio o Intro después de una abreviatura escribe el texto que representa, como today para td. **Contracciones UEB** está desactivada de forma predeterminada. Consulta [](#keyboards-abbreviations).
- **Autocorrección**, **Sugerencias de palabras**, **Sugerencias de palabra siguiente**, **Decir la sugerencia**, **Enter escribe la sugerencia dicha**, **Idioma de la lista de palabras** y **Borrar palabras aprendidas**: correcciones y sugerencias para la palabra que se escribe con el teclado SandFly, y las palabras que probablemente siguen. **Autocorrección**, **Sugerencias de palabras** y **Sugerencias de palabra siguiente** están desactivadas de forma predeterminada. Consulta [](#keyboards-word-suggestions).
- **Idiomas del teclado**: los idiomas entre los que cambia Ctrl + Espacio con el teclado SandFly. Ninguno de forma predeterminada. Consulta [](#keyboards-languages).
- **Decir caracteres de contraseñas**: con el teclado SandFly, en los campos de contraseña, SandFly dice cada carácter que se escribe, se borra o se pasa en lugar de "viñeta". Desactivada de forma predeterminada. Consulta [](#keyboards-passwords).
- **Configuración del teclado físico de Android**: abre la configuración del teclado físico de Android, como la distribución del teclado.

### El teclado SandFly {#keyboards-sandfly-keyboard}

El teclado SandFly es un método de entrada para teclados físicos. No muestra teclas en la pantalla. Las teclas escriben como lo hacen sin él; el teclado SandFly agrega:

- Información exacta sobre si un campo de texto recibe lo que escribes, para que las combinaciones de una sola tecla e Intro en los mapas de teléfono con teclado funcionen en los lugares correctos.
- Teclas mantenidas que escriben el carácter Alt de la tecla o su letra mayúscula.
- Mayús presionada y soltada antes de una tecla, que escribe esa tecla con Mayús, como en los teclados BlackBerry. Volver a presionar y soltar Mayús antes de la tecla lo cancela.
- Pulsaciones dobles que escriben otros caracteres, como G G para ğ, y un punto con Espacio presionado dos veces.
- Abreviaturas, incluidas las contracciones del braille inglés unificado (UEB), como td para today.
- Entrada braille con seis teclas del teclado.
- Búsqueda de emojis y una lista de símbolos.
- Modo de edición, en el que teclas sueltas mueven el cursor y seleccionan, copian, cortan y pegan.
- Autocorrección y sugerencias de palabras.
- Varios idiomas, entre los que se cambia con Ctrl + Espacio.
- Los caracteres de los campos de contraseña, que Android les da a los lectores de pantalla solo como viñetas.

El teclado SandFly no está disponible en relojes ni televisores.

#### Activar el teclado SandFly {#keyboards-turn-on-sandfly-keyboard}

1. Conecta el teclado o usa el teclado integrado de un teléfono con teclado.
2. En la configuración de SandFly, abre **Escritura** > **Teclado físico** > **Teclado SandFly**.
3. Activa **Teclado SandFly** en la lista de teclados.
4. En un campo de texto, cambia al teclado SandFly con el selector de teclados de Android o con el comando **Cambiar de teclado**, que cambia al siguiente teclado activado. **Cambiar de teclado** requiere Android 11 o versiones posteriores.

Mientras usas el teclado SandFly, no se muestra ningún teclado en pantalla.

#### Teclas mantenidas {#keyboards-held-keys}

**Escritura** > **Teclado físico** > **Escritura al mantener presionada una tecla** establece qué escribe una tecla de carácter mantenida presionada con el teclado SandFly:

- **Carácter Alt**: el carácter Alt de la tecla, como en los teclados BlackBerry, o su letra mayúscula si no tiene. Es el valor predeterminado.
- **Letra mayúscula**: su letra mayúscula.
- **Carácter repetido**: el carácter, repetido, como sin el teclado SandFly.

La tecla escribe primero su propio carácter; cuando Android empieza a repetirlo, el teclado SandFly lo reemplaza por el carácter de la tecla mantenida.

#### Pulsaciones dobles {#keyboards-double-press}

**Escritura** > **Teclado físico** > **Caracteres con doble pulsación** enumera teclas y lo que escribe cada una cuando la presionas dos veces con el teclado SandFly, como ğ para G, ö para O o ä para E. **Agregar una tecla** agrega una: ingresa el carácter de la tecla en **Tecla** y de 1 a 16 caracteres en **La doble pulsación escribe**. Selecciona una tecla para **Editar** o **Quitar**. La lista está vacía de forma predeterminada.

La primera pulsación escribe el carácter de la tecla. Una segunda pulsación de la misma tecla en menos de 350 milisegundos, sin otra tecla ni movimiento del cursor entre ellas, la reemplaza por los caracteres de la doble pulsación. Después de una mayúscula, como con Mayús, la doble pulsación escribe la mayúscula, como Ğ. Las teclas que no están en la lista escriben como siempre.

Con **Doble espacio escribe un punto** activado, presionar Espacio dos veces después de una letra o un dígito reemplaza el primer espacio por un punto y un espacio.

Las pulsaciones dobles no se aplican en los campos de contraseña.

#### Entrada braille {#keyboards-braille-input}

Con **Escritura** > **Teclado físico** > **Entrada braille** activada, seis teclas del teclado físico son teclas braille que escriben braille en los campos de texto. En Android 13 y versiones posteriores, esto funciona con cualquier teclado en uso; en Android 12 y versiones anteriores, necesita el teclado SandFly. Las celdas pasan por la tabla braille y el grado del teclado braille, así que el braille contraído funciona como en la pantalla. Consulta [](#braille-keyboard-languages). La entrada braille está desactivada de forma predeterminada.

**Teclas braille** establece qué teclas son los puntos:

- **Distribución Perkins: F D S J K L**, el valor predeterminado: F, D y S son los puntos 1, 2 y 3, y J, K y L son los puntos 4, 5 y 6, como en una máquina Perkins. A y punto y coma son los puntos 7 y 8. Con **Una tecla a la vez**, también se puede escribir con una sola mano con estas teclas.
- **Mano izquierda: Q W E A S D**: Q, W y E son los puntos 1, 2 y 3, y A, S y D son los puntos 4, 5 y 6.
- **Mano derecha: Y U I H J K**: Y, U e I son los puntos 1, 2 y 3, y H, J y K son los puntos 4, 5 y 6.

Las teclas son las de un teclado de EE.UU., sin importar la distribución con la que escriba el teclado.

**Presiones de teclas braille** establece cómo se escribe una celda:

- **Teclas a la vez**, el valor predeterminado: presiona a la vez las teclas de una celda. La celda se escribe cuando sueltas la última.
- **Una tecla a la vez**: cada tecla braille agrega su punto a la celda, y SandFly dice los puntos, como "puntos 1 4". Una tecla presionada de nuevo quita su punto. Espacio escribe la celda; Espacio sin puntos escribe un espacio. Retroceso borra la celda, y SandFly dice "Sin puntos". Los teclados que no registran varias teclas a la vez, como los de algunos teléfonos con teclado, escriben braille de esta forma.

Espacio escribe un espacio, y Retroceso y Supr borran. Intro termina la palabra escrita en braille e inicia una línea nueva en los campos de varias líneas, como los campos de mensaje; en otros campos, como los de búsqueda, hace lo mismo que sin la entrada braille. Con **Intro envía mensajes** activado, Intro en un campo de mensaje envía el mensaje. Las demás teclas terminan la palabra escrita en braille y luego hacen lo que hacen siempre. Las teclas de letras que no son teclas braille escriben su letra. Las teclas con Mayús, Alt, Ctrl u otro modificador van a la app y a SandFly como sin la entrada braille.

**Activar o desactivar la entrada braille**, de la categoría **Edición de texto** de los comandos, activa o desactiva la opción, y SandFly dice "Entrada braille activada" o "Entrada braille desactivada". No tiene combinación predeterminada; asígnala en **Combinaciones de teclas**.

Las celdas y las palabras se leen según **Eco del teclado braille**. Consulta [](#typing-keyboard-echo). La entrada braille se aplica en los campos de texto, no en los campos de número, teléfono y fecha.

#### Abreviaturas {#keyboards-abbreviations}

Con el teclado SandFly, Espacio o Intro después de una abreviatura la reemplaza por el texto que representa, y SandFly dice el texto. Puede haber puntuación en medio: td. seguido de Espacio escribe "today. ".

- **Escritura** > **Teclado físico** > **Contracciones UEB**, desactivada de forma predeterminada: las contracciones del braille inglés unificado, escritas con las letras de sus celdas. Son los signos de palabra alfabéticos, como b para but, c para can y x para it; ch para child, sh para shall, th para this, wh para which, ou para out, st para still y en para enough; y las formas abreviadas, como td para today, abv para above y brl para braille. Una celda de contracción dentro de una forma abreviada se escribe con sus letras: sch para such, shd para should, themvs para themselves. Las contracciones con celdas que no son letras, como puntos 5-6 + n para -ation, no se pueden escribir. Se omiten las formas abreviadas bet, ben y alt, porque son palabras por sí mismas.
- **Escritura** > **Teclado físico** > **Abreviaturas** enumera las abreviaturas que agregas. **Agregar una abreviatura** agrega una: ingresa de 1 a 32 letras en **Abreviatura** y hasta 500 caracteres en una sola línea en **Texto**. Selecciona una para **Editar** o **Quitar**. Tus abreviaturas tienen prioridad sobre las contracciones UEB. Para que una contracción no se expanda, agrégala con ella misma como texto, como st para st.

Una abreviatura escrita en minúsculas se expande tal cual. Una escrita con la primera letra en mayúscula se expande solo al principio de una oración, con mayúscula: B para But. Las abreviaturas escritas en mayúsculas, como TD, se quedan como se escribieron. Una abreviatura solo se expande después de un espacio, unas comillas o un paréntesis de apertura, o al principio del texto, así que e.g. y 4th se quedan como se escribieron. Los signos de palabra y las formas abreviadas admiten 's, 'd, 'll, 're y 've: y'll para you'll, x's para it's.

Para deshacer una expansión, presiona Retroceso justo después. La abreviatura vuelve tal como la escribiste, con el espacio, y SandFly dice "td, expansión deshecha".

Con **Decir la sugerencia** activada, el teclado dice el texto de una abreviatura mientras la escribes. **Autocorrección** deja las abreviaturas como se escribieron. Las abreviaturas no se usan en los campos de contraseña, dirección de correo electrónico, dirección web y número, ni en los campos marcados para no mostrar sugerencias.

Con **Braille** > **Teclado braille** > **Expandir abreviaturas** activado, el teclado braille en pantalla también expande tus abreviaturas, sin las contracciones UEB. Consulta [](#braille-keyboard-abbreviations).

#### Buscar emojis y elegir símbolos {#keyboards-emoji}

**Buscar emojis** y **Elegir un símbolo** abren una lista en el campo de texto que se está editando:

1. Ejecuta **Buscar emojis** o **Elegir un símbolo**. SandFly dice "Búsqueda de emojis" o "Símbolos". Los caracteres que elegiste más recientemente aparecen primero.
2. Escribe palabras del nombre del carácter, como "thumbs up". Cada palabra escrita tiene que ser el principio de una palabra del nombre. Los nombres de los emojis están en el idioma del teléfono.
3. Presiona las teclas de flecha, o Tab y Mayús + Tab, para moverte por las coincidencias. SandFly lee cada coincidencia con su posición, como "1 de 5".
4. Presiona Intro para escribir el carácter.

Alt + Espacio cambia entre la búsqueda de emojis y la lista de símbolos. Retroceso borra la última letra escrita y cierra la lista cuando no hay nada escrito. Atrás o Esc cierra la lista. Si no se está usando el teclado SandFly en un campo de texto, los comandos dicen "Requiere el teclado SandFly en un campo de texto".

En los mapas de teclas de teléfono con teclado, **Buscar emojis** es tecla de SandFly + O, y **Elegir un símbolo** es Alt + Espacio mientras editas. En el Zinwa Q25, Alt + Espacio también abre la lista de símbolos. Donde la tecla de SandFly es Alt, tecla de SandFly + O escribe un carácter en un campo de texto; presiona Alt + Espacio y luego otra vez Alt + Espacio para la búsqueda de emojis. En otros mapas de teclas, puedes asignarlos en **Combinaciones de teclas**, en la categoría **Edición de texto**.

#### Modo de edición {#keyboards-editing-mode}

**Activar o desactivar el modo de edición** activa el modo de edición en el campo de texto que se está editando. SandFly dice "Modo de edición activado". En el modo de edición, teclas sueltas mueven el cursor y editan en lugar de escribir, y SandFly lee los movimientos:

- J y L, o Flecha izquierda y Flecha derecha: carácter anterior y siguiente.
- I y K, o Flecha arriba y Flecha abajo: línea anterior y siguiente.
- U y O: palabra anterior y siguiente.
- Alt + J y Alt + L: principio y final de la línea. Alt + I y Alt + K: principio y final del texto.
- T y B: principio y final del texto.
- Inicio y Fin: principio y final de la línea. Con Ctrl: principio y final del texto.
- Mayús con un movimiento selecciona. S empieza a seleccionar, y SandFly dice "Seleccionando"; vuelve a presionar S para dejar de seleccionar.
- A selecciona todo, C copia, X corta, V pega.
- Z deshace, Mayús + Z rehace.
- R lee la selección, o la línea si no hay nada seleccionado.
- Las teclas de borrado borran.
- Intro, Esc o Atrás desactiva el modo de edición.

Las demás teclas que escriben no hacen nada en el modo de edición. En un campo de contraseña, R dice "No se lee en los campos de contraseña", y C copia sin decir el texto. El modo de edición requiere el teclado SandFly. En los mapas de teclas de teléfono con teclado, su combinación es tecla de SandFly + C, o tecla de SandFly + Mayús + Intro con Alt como tecla de SandFly.

#### Autocorrección y sugerencias de palabras {#keyboards-word-suggestions}

El teclado SandFly puede corregir la palabra que escribes y sugerir palabras para ella. Las dos funciones están desactivadas de forma predeterminada, en **Escritura** > **Teclado físico**:

- **Autocorrección**: cuando escribes Espacio, un signo de puntuación o Intro después de una palabra mal escrita, la corrección la reemplaza, y SandFly la dice, como "recibir, corregido". Las palabras que empiezan con mayúscula en medio de una oración, las palabras con mayúsculas después de la primera letra y las palabras escritas en mayúsculas se quedan como se escribieron. Las palabras bien escritas, como gestos y deslizamientos, se quedan como se escribieron. En inglés, i, im y dont pasan a ser I, I'm y don't.
- **Sugerencias de palabras**: mientras escribes una palabra, Flecha arriba y Flecha abajo recorren las correcciones y las palabras más largas que empiezan con lo que escribiste, como "teclado, 1 de 8" para "tecl". En el Zinwa Q25, el trackpad envía estas teclas. Intro, o un clic del trackpad, escribe la sugerencia con un espacio; Espacio o un signo de puntuación la escribe seguida de ese carácter. Atrás o Esc cierra la lista y deja la palabra como la escribiste. Cualquier otra tecla cierra la lista y hace lo que hace siempre, así que Retroceso borra una letra y una letra se escribe. Mientras no se está escribiendo ninguna palabra, después de Espacio, un signo de puntuación o un movimiento del cursor, Flecha arriba y Flecha abajo se mueven por el texto como siempre.
- **Sugerencias de palabra siguiente**: después de una palabra y un espacio, o al principio de una oración, los comandos **Sugerencia de palabra siguiente**, **Sugerencia de palabra anterior** y **Escribir sugerencia de palabra**, y el control de lectura **Sugerencias de palabras**, recorren las palabras que más probablemente siguen, como "you" después de "thank". **Escribir sugerencia de palabra** escribe la palabra con un espacio. Ahí, Flecha arriba y Flecha abajo siguen moviéndose por el texto. Se aplica mientras **Sugerencias de palabras** está activada y requiere el modelo de contexto del idioma, que viene con el diccionario descargado: configura **Escritura** > **Ortografía** > **Corrector ortográfico** en **Diccionario descargado** y elige **Descargar diccionario**. El modelo de contexto se conserva después de elegir otro corrector ortográfico. Sin él, SandFly dice "Sin sugerencias".

**Decir la sugerencia**: mientras escribes una palabra, el teclado dice, con un tono más bajo, la corrección que escribiría Espacio, como "recibir, corrección", o si no, la primera sugerencia de palabra, como "teclado" para "teclad". Sigue escribiendo para conservar la palabra, presiona Flecha abajo para ver otras sugerencias o Espacio para aceptar la corrección. La siguiente tecla la interrumpe. Elige cuándo se dice:

- **Inmediatamente**: después de cada tecla, justo después del eco de teclado de la tecla, o enseguida si el eco de teclado está desactivado.
- De 0.25 a 3 segundos: cuando dejas de escribir dentro de la palabra durante ese tiempo. El valor predeterminado es 1 segundo.
- **Desactivado**: nunca.

Se aplica mientras **Autocorrección** o **Sugerencias de palabras** está activada.

**Enter escribe la sugerencia dicha**, desactivada de forma predeterminada: después de que se dice una corrección o una sugerencia, Intro la escribe con un espacio, hasta que sigues escribiendo o mueves el cursor. En el Zinwa Q25, un clic del trackpad envía Intro, así que un clic la escribe. Un segundo Intro va a la app, por ejemplo, para enviar un mensaje. Flecha abajo abre entonces la lista en la sugerencia que sigue a la que se dijo. Con la opción desactivada, Intro va a la app como siempre, y la primera Flecha abajo abre la lista en su primera sugerencia, y la primera Flecha arriba, en la última.

Un deslizamiento en el trackpad envía dos o más pulsaciones de flecha; en la lista, las pulsaciones en la misma dirección con menos de 0.1 segundos de diferencia mueven una sola vez.

Para deshacer una corrección, presiona Retroceso justo después. SandFly dice la palabra como la escribiste, como "recivir, corrección deshecha", y esa palabra no se vuelve a corregir nunca.

Las palabras que escribes y eliges suben de posición en las sugerencias. Estas palabras aprendidas, y las palabras cuya corrección deshiciste, se guardan solo en el teléfono, para cada idioma. **Borrar palabras aprendidas** las borra después de que lo confirmas. No se aprende nada en los campos de contraseña ni en los campos que desactivan el aprendizaje, como la navegación privada.

**Idioma de la lista de palabras** establece el idioma de las palabras: **Idioma del sistema**, el valor predeterminado, o uno de estos: inglés (EE.UU.), inglés (Reino Unido), alemán, español, francés, portugués (Brasil), portugués (Portugal), húngaro, turco, ruso, ucraniano y árabe, cada uno con su propio nombre, como Deutsch. Si no hay una lista de palabras para el idioma del sistema, no se corrige ni se sugiere nada hasta que eliges una. Las correcciones tienen en cuenta las teclas de la distribución del teclado: primero se corrige una letra escrita en lugar de la tecla de al lado. También se corrige una letra escrita sin su acento, como fur para für.

**Escritura** > **Ortografía** tiene las opciones del corrector ortográfico, que se aplican al teclado SandFly, a la revisión de texto, al teclado braille y al teclado de escritura a mano, con o sin teclado físico. **Corrector ortográfico** establece qué decide si una palabra está bien escrita: **Corrector ortográfico de Android**, el valor predeterminado, que es el corrector ortográfico elegido en la configuración de Android, como el de Gboard; **Diccionario descargado**, un diccionario Hunspell de 0.5 a 9 MB que descargas en SandFly; o **Desactivado**, en el que solo decide la lista de palabras. La mayoría de los correctores ortográficos de Android aceptan todas las palabras escritas con otro teclado: el de Gboard solo revisa mientras Gboard es el teclado actual, y el de Samsung acepta todas las palabras. SandFly lo comprueba con una palabra inventada y no usa un corrector así; en su lugar decide la lista de palabras. **Idioma del corrector ortográfico** establece el idioma que se revisa: **Idioma de la lista de palabras**, el valor predeterminado, o uno de los idiomas de las listas de palabras, como inglés (Reino Unido) en un teléfono configurado en inglés (EE.UU.). Con **Diccionario descargado**, elige **Descargar diccionario**, que muestra el idioma y el tamaño antes de descargarlo; hasta entonces, no se revisa la ortografía. Con el diccionario viene un modelo de contexto del idioma, de 1 a 2 MB, que ordena las correcciones según la palabra anterior, sea cual sea el corrector ortográfico elegido. **Eliminar diccionario** elimina los dos. Con **Diccionario descargado**, el diccionario también encuentra las palabras mal escritas para el control de lectura **Revisión de texto**, las sugerencias de errores de escritura y el menú de sugerencias, también en el teclado braille, y el teclado de escritura a mano pone primero, entre sus lecturas, una palabra bien escrita; si no, usan el corrector ortográfico de Android o ninguno, como antes. En los demás casos no se descarga nada.

La autocorrección y las sugerencias de palabras no se usan en los campos de contraseña, dirección de correo electrónico, dirección web y número, ni en los campos marcados para no mostrar sugerencias.

El teclado braille tiene sugerencias de palabras de las mismas listas de palabras, con una opción propia; consulta [](#braille-keyboard-suggestions).

Sin teclas de flecha, usa los comandos **Sugerencia de palabra siguiente**, **Sugerencia de palabra anterior** y **Escribir sugerencia de palabra**, de la categoría **Edición de texto**. No tienen combinaciones predeterminadas: asígnalas en **Combinaciones de teclas**, donde **Solo durante la edición** deja las teclas libres para escribir en otros lugares, o asígnalas a gestos. **Escribir sugerencia de palabra** escribe la última sugerencia dicha o la primera sugerencia para la palabra escrita. Con gestos táctiles, agrega el control de lectura **Sugerencias de palabras**, del grupo **Acciones para el elemento seleccionado** de **Controles de lectura**: mientras escribes una palabra, desliza hacia arriba o hacia abajo para recorrer las sugerencias y presiona dos veces para escribir la que dijo SandFly. Está desactivado de forma predeterminada y requiere Android 11 o versiones posteriores.

#### Idiomas del teclado {#keyboards-languages}

Para escribir en más de un idioma con el teclado SandFly, marca dos o más idiomas en **Escritura** > **Teclado físico** > **Idiomas del teclado**. Los idiomas son los de las listas de palabras.

Mientras el teclado SandFly escribe en un campo de texto, Ctrl + Espacio cambia al siguiente de estos idiomas, y Ctrl + Mayús + Espacio, al anterior. SandFly dice el nombre del idioma, como "Español". El idioma pasa a ser el **Idioma de la lista de palabras**, así que la autocorrección y las sugerencias de palabras usan sus palabras, y también el corrector ortográfico mientras **Idioma del corrector ortográfico** está configurado en **Idioma de la lista de palabras**. El eco de teclado de los caracteres y las palabras que escribes y borras se lee con la voz del idioma, cuando el idioma está en **Voz** > **Voces por idioma** y **Cambiar de idioma automáticamente** está activado. Consulta [](#speech-voices-by-language).

En Android 14 y versiones posteriores, el teclado SandFly tiene una entrada para cada uno de estos idiomas en el selector de teclados de Android, y la distribución del teclado físico cambia con el idioma. Un **Idioma de la lista de palabras** que no está marcado cambia al primer idioma marcado. Para un teclado sin distribución propia, Android elige la distribución del idioma, como la de español para Español. Para elegir otra, abre **Escritura** > **Teclado físico** > **Configuración del teclado físico de Android**, selecciona el teclado y elige una distribución para cada idioma del teclado SandFly. Elegir un idioma del teclado SandFly en el selector de teclados de Android también cambia el idioma. En versiones anteriores de Android, la distribución configurada en Android se mantiene igual para todos los idiomas.

Con menos de dos idiomas marcados, con otro teclado en uso y en las apps de **Combinaciones de teclas** > **Ctrl en apps**, Ctrl + Espacio va a la app y a Android como siempre. Una combinación Ctrl + Espacio de tu mapa de teclas tiene prioridad, y donde Ctrl es la tecla de SandFly, Ctrl + Espacio es una combinación con la tecla de SandFly. Los comandos **Siguiente idioma del teclado** e **Idioma del teclado anterior**, de la categoría **Edición de texto**, hacen lo mismo que Ctrl + Espacio y Ctrl + Mayús + Espacio. No tienen combinaciones predeterminadas: asígnalas en **Combinaciones de teclas** o asígnalas a gestos. Funcionan mientras el teclado SandFly es el teclado en uso, también fuera de los campos de texto.

#### Campos de contraseña {#keyboards-passwords}

Android les da a los lectores de pantalla solo viñetas como texto de un campo de contraseña, así que SandFly dice "viñeta" por cada carácter escrito. Cuando el sonido **Carácter escrito en un campo de contraseña** está configurado y los sonidos están activados, se reproduce ese sonido en su lugar, salvo con el teclado braille. Consulta [](#sound-themes-event-sounds). El teclado SandFly lee el texto del campo en el que escribe, y SandFly puede decir los caracteres de dos formas.

**Escritura** > **Teclado físico** > **Decir caracteres de contraseñas**, desactivada de forma predeterminada: en un campo de contraseña que se edita con el teclado SandFly, SandFly dice:

- Cada carácter escrito, como "P mayúscula", "arroba" o "1". Los caracteres se nombran como en los demás campos de texto, y las mayúsculas siguen **Verbosidad** > **Letras mayúsculas**.
- Cada carácter borrado con Retroceso o Supr, como "Se borró a".
- El carácter por el que pasa el cursor con Flecha izquierda o Flecha derecha, el trackpad o el modo de edición.
- Para una tecla mantenida presionada para su carácter Alt, el carácter y el que reemplazó, como "arroba reemplazó a".

El texto pegado o autocompletado, un campo vaciado, una selección y los movimientos de más de un carácter se leen como siempre, con viñetas.

**Deletrear el campo de contraseña**, de la categoría **Edición de texto** de los comandos, deletrea todo el texto del campo de contraseña que se está editando, cada carácter con su posición, como "1 P mayúscula, 2 a, 3 arroba, 4 1". Las mayúsculas siempre se dicen con "mayúscula". Funciona tanto si **Decir caracteres de contraseñas** está activada como si no. En un campo de texto que no es de contraseña, dice "No es un campo de contraseña"; sin el teclado SandFly en un campo de texto, "Requiere el teclado SandFly en un campo de texto". En los mapas de teclas de teléfono con teclado, su combinación es tecla de SandFly + Y, o tecla de SandFly + Mayús + Espacio con Alt como tecla de SandFly. En otros mapas de teclas, asígnalo en **Combinaciones de teclas**. También puedes asignarlo a un gesto o agregarlo al menú de SandFly.

Los caracteres de las contraseñas se leen solo de estas dos formas. No se guardan para **Repetir la última frase leída**, **Deletrear la última frase leída**, **Copiar la última frase leída** ni **Historial de voz**, y SandFly solo registra cuántos caracteres tiene un campo.

Los campos de texto estándar de Android le dan su texto al teclado SandFly, y lo mismo hacen la mayoría de las apps. Cuando una app no da ninguno, SandFly dice "viñeta" como siempre, y **Deletrear el campo de contraseña** dice "Texto del campo de contraseña no disponible".

### Otras opciones del teclado {#keyboards-other-settings}

- **Escritura** > **Eco de teclado** > **Teclado físico** establece qué dice SandFly mientras escribes en un teclado físico. Consulta [](#typing).
- Todas las teclas de un teclado físico detienen la voz, excepto las teclas modificadoras, como Mayús, Bloq Mayús, Bloq Num y Bloq Despl, y las teclas de volumen. **Voz** > **Interrumpir la voz al escribir** establece cuándo los caracteres escritos detienen la voz, y **Voz** > **Interrumpir la voz con Intro**, si Intro la detiene. Ctrl presionada sola pausa o reanuda la voz. Consulta [](#speech-stop).
- Retroceso en un teclado físico reproduce el sonido **Acción completada o final alcanzado** cuando el campo de texto está vacío o el cursor está al principio del texto.
- Si hay un teclado físico conectado la primera vez que se inicia SandFly, se abre el instructivo del teclado en lugar del instructivo de gestos táctiles. Cuando abres el instructivo más tarde con un teclado conectado a un dispositivo con pantalla táctil, SandFly ofrece **Instructivo de gestos táctiles** e **Instructivo del teclado**. Consulta [](#getting-started).
