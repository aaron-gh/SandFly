## Tacto {#touch}

**Tocar** en la configuración de SandFly define cómo tocar la pantalla enfoca y activa elementos, cuándo se bloquea la pantalla táctil y qué apps reciben los toques directamente. Los gestos se describen en [](#gestures), y la lectura de la pantalla con el tacto en [](#reading).

### Enfocar y activar elementos {#touch-activation}

De forma predeterminada, tocar un elemento lo enfoca y SandFly lo lee, y presionar dos veces en cualquier parte de la pantalla activa el elemento enfocado. Las opciones de esta sección cambian eso.

#### Retraso del foco {#touch-focus-delay}

**Tocar** > **Retraso del foco** define cuánto tiempo descansa el dedo sobre un elemento antes de que SandFly lo enfoque y lo lea, desde **Sin retraso** (0.01 segundos) hasta 2 segundos. El valor predeterminado es 0.1 segundos. Un retraso más corto hace que SandFly hable antes después de que tocas la pantalla. Un deslizamiento que empieza a moverse dentro del retraso sigue siendo un deslizamiento; con 0.05 segundos o menos, ya cuenta un movimiento de 0.4 mm dentro del retraso. Estos retrasos cortos nunca son más cortos que el tiempo que tarda la pantalla táctil en informar que el dedo de un deslizamiento se movió, que SandFly aprende de los deslizamientos que reconoce; en algunos teléfonos es de unos 0.05 segundos. Elegir un retraso menor de 0.1 segundos activa **Presionar una vez para activar** y **Presionar dos veces después de deslizar**, después de una advertencia, ya que un toque enfoca de inmediato el elemento que está debajo del dedo. Volver a elegir 0.1 segundos o más desactiva la que haya activado, salvo que la hayas cambiado tú mientras tanto. Con **Presionar una vez para activar** desactivada de nuevo, un toque solo enfoca el elemento que está debajo del dedo y dos toques rápidos son dos toques, así que los elementos se activan con otro gesto, como un toque en una esquina; en el teclado, se aplica el método de escritura. Requiere Android 13 o versiones posteriores.

**Retraso del foco** también es un control de lectura, desactivado de forma predeterminada; consulta [](#commands).

#### Presionar una vez para activar {#touch-single-tap}

Con **Tocar** > **Presionar una vez para activar** activada, un solo toque sobre el elemento enfocado lo activa. Está desactivada de forma predeterminada. Necesita la exploración táctil y no está disponible en TV.

Con un **Retraso del foco** de 0.1 segundos o más, el toque espera primero el **Tiempo entre toques con un dedo** por un segundo toque. Un toque sobre otro elemento lo enfoca, y presionar dos veces en cualquier lugar de la pantalla ejecuta el comando de presionar dos veces, como con **Presionar una vez para activar** desactivada.

Con un **Retraso del foco** más corto, un solo toque sobre el elemento enfocado o cerca de él ejecuta el comando de presionar dos veces al levantar el dedo. Un dedo que se queda quieto ahí durante el tiempo de pulsación larga de Android ejecuta el comando de presionar dos veces y mantener presionado. Un segundo toque dentro del **Tiempo entre toques con un dedo** no hace nada, así que presionar dos veces por costumbre ejecuta el comando una sola vez. Un toque en otro lugar se lee al levantar el dedo, sin esperar un segundo toque, salvo que **Presionar dos veces después de deslizar** esté activada. Estos ajustes solo se aplican con un **Retraso del foco** de menos de 0.1 segundos:

- **Distancia de presionar una vez**: a qué distancia del elemento enfocado todavía cuenta un toque: **En el elemento**, 0.5 cm, 1 cm, 1.5 cm o 2 cm. El valor predeterminado es 0.5 cm. Alrededor de un elemento que cubre más de la mitad de la pantalla, solo cuentan los toques sobre el elemento. Un toque en otro elemento dentro de la distancia, o en un control dentro del elemento enfocado, enfoca ese elemento. Solo cuenta un elemento que enfocaste tú, no uno que enfocó SandFly o la app, como el primer elemento de una pantalla nueva, y solo mientras sigue mostrando el mismo elemento.
- **Presionar una vez solo dentro del tiempo entre toques**: un toque cuenta solo dentro del **Tiempo entre toques con un dedo** después del toque anterior; un toque posterior enfoca el elemento que está debajo del dedo. Está desactivada de forma predeterminada.
- **Presionar dos veces después de deslizar**: después de que un deslizamiento o un comando enfoca un elemento, o de que un deslizamiento con un dedo se mueve dentro del elemento enfocado, como por palabra o por línea, presionar dos veces en cualquier parte de la pantalla ejecuta sobre él el comando de presionar dos veces. Entonces, un toque sobre el elemento o lejos de él espera un posible segundo toque antes de explorarse, así que un solo toque no activa el elemento; un dedo que se mantiene quieto sobre el elemento sigue ejecutando el comando de presionar dos veces y mantener presionado. Un dedo que se mantiene en otro lugar se explora solo cuando lleva apoyado más tiempo que un toque, incluso con un **Retraso del foco** más corto. Esto termina cuando tocas un elemento. Está desactivada de forma predeterminada y se activa con un **Retraso del foco** menor de 0.1 segundos.
- **Dejar de esperar presionar dos veces después de**: termina **Presionar dos veces después de deslizar** 1, 2, 3 o 5 segundos después del deslizamiento o del comando, aunque no hayas tocado un elemento. El valor predeterminado es **Desactivado**.

#### Levantar para activar {#touch-lift-to-activate}

Con levantar para activar, levantar el dedo después de tocar un elemento lo activa, igual que levantar el dedo escribe una tecla del teclado en pantalla. **Tocar** > **Levantar para activar** tiene tres opciones:

- **Inhabilitado**: el valor predeterminado.
- **Solo en la barra de navegación**: solo los botones Atrás, Inicio y Vista general.
- **Toda la pantalla**: todos los elementos.

**Levantar para activar** también es un control de lectura, desactivado de forma predeterminada, así que puedes cambiarlo deslizando hacia arriba o hacia abajo; consulta [](#commands).

#### Cancelar una activación al levantar {#touch-lift-cancel}

Mientras **Levantar para activar** está activado, hay dos formas de levantar el dedo sin activar el elemento:

- Desliza el dedo fuera de la parte inferior de la pantalla. Levantar el dedo en los 3.5 mm inferiores de la pantalla no activa nada, también con las teclas del teclado que escriben al levantar el dedo. SandFly reproduce un sonido y una vibración cuando el dedo llega al borde inferior.
- Mantén el dedo sobre el elemento. **Tocar** > **Mantener para cancelar** define cuánto tiempo: **1 segundo**, **2 segundos**, **3 segundos** o **5 segundos**. Después de ese tiempo sobre un elemento, levantar el dedo no activa nada, y SandFly reproduce el mismo sonido y la misma vibración. El valor predeterminado es **Desactivado**. Las teclas del teclado que escriben al levantar el dedo conservan su propia acción de mantener presionado.

#### Presionar para activar {#touch-tap-to-activate}

Con **Tocar** > **Presionar para activar** activada, un toque rápido que levanta el dedo antes de que se enfoque el elemento que está debajo activa ese elemento. Si el foco se movió en los últimos 3 segundos, un toque primero espera un segundo toque, así que presionar dos veces sigue activando el elemento enfocado. Está desactivada de forma predeterminada.

#### Botones de la barra de navegación {#touch-navigation-bar}

Con **Tocar** > **Presionar para activar los botones de la barra de navegación** activada, los toques en la barra de navegación van directamente a Android: un solo toque presiona un botón, y mantener presionado Inicio lo mantiene presionado. Está desactivada de forma predeterminada y requiere Android 11 o versiones posteriores. Mientras está activada, **Levantar para activar** no se aplica a la barra de navegación.

SandFly no lee los botones mientras los tocas, pero dice el botón que presionó un toque, como "Atrás" o "Inicio". Para desactivar esto, desactiva **Tocar** > **Leer botones de la barra de navegación**, que está activada de forma predeterminada.

#### Activar con un toque {#touch-activate-with-tap}

Algunos controles ignoran la activación que envía SandFly y solo reaccionan a un dedo en la pantalla. El comando **Activar con un toque**, sin asignar de forma predeterminada, toca en cambio el centro del elemento enfocado. Asígnalo a un gesto o a una combinación de teclas; consulta [](#gestures). Un script puede hacer lo mismo con los elementos que elijas cada vez que se activan; consulta [](#scripts). Ambos requieren Android 11 o versiones posteriores; si no, el elemento se activa como siempre.

Para las apps en las que activar un elemento no hace nada, activa la app en **Tocar** > **Doble toque toca la pantalla**, o ejecuta en la app el comando **Doble toque toca la pantalla en esta app**, sin asignar de forma predeterminada. Así, activar un elemento en esa app lo toca. Un elemento al que la app le da una acción de activación propia con nombre, como Reproducir en un mensaje de voz de Telegram, se activa con esa acción, y se toca solo cuando la app no la acepta. El comando dice "Doble toque toca la pantalla activado" o "Doble toque toca la pantalla desactivado", o "No hay ninguna app en primer plano" cuando no hay ninguna app en primer plano. Esto también requiere Android 11 o versiones posteriores, y no está disponible en relojes ni en TV.

#### Deslizar sobre el elemento enfocado {#touch-swipe-on-item}

Estos comandos, de la categoría **Deslizamientos en el elemento** y sin asignar de forma predeterminada, envían a la app un deslizamiento con un dedo que empieza en el centro del elemento enfocado:

- **Deslizar hacia arriba sobre el elemento**, **Deslizar hacia abajo sobre el elemento**, **Deslizar hacia la izquierda sobre el elemento** y **Deslizar hacia la derecha sobre el elemento** deslizan en esa dirección, como para deslizar un mensaje y responderlo.
- **Mantener y deslizar hacia arriba sobre el elemento**, **Mantener y deslizar hacia abajo sobre el elemento**, **Mantener y deslizar a la izquierda sobre el elemento** y **Mantener y deslizar a la derecha sobre el elemento** tocan el elemento, mantienen el toque durante el tiempo de pulsación larga de Android y luego deslizan sin levantar el dedo. Por ejemplo, enfoca el botón de mensaje de voz en WhatsApp y ejecuta **Mantener y deslizar hacia arriba sobre el elemento** para grabar con la grabación bloqueada.

**Deslizar hacia arriba en la pantalla**, **Deslizar hacia abajo en la pantalla**, **Deslizar hacia la izquierda en la pantalla** y **Deslizar hacia la derecha en la pantalla**, de la misma categoría, envían el mismo deslizamiento desde el centro de la parte de la pantalla que ocupa la app, tenga el foco lo que tenga. En las apps que muestran un video a la vez, como TikTok, YouTube Shorts e Instagram Reels, **Deslizar hacia arriba en la pantalla** y **Deslizar hacia abajo en la pantalla** van al video siguiente o anterior. Para usar deslizamientos con un dedo para ellos en una app así, asígnalos en **Gestos** > **Gestos en apps**; consulta [](#gestures-in-apps).

El deslizamiento recorre la mitad del ancho o del alto de la pantalla, un tercio después de mantener presionado, lo bastante rápido para que las apps lo tomen como un deslizamiento rápido, y se detiene a 5 mm de los bordes de la pantalla. En esas apps de video, **Deslizar hacia arriba sobre el elemento** y **Deslizar hacia abajo sobre el elemento** cambian el video solo con el foco en un elemento del video, como su descripción, no en una pestaña de las barras de pestañas de la app. En los comandos sobre el elemento, SandFly dice "Ningún elemento tiene el foco" cuando ningún elemento tiene el foco, y "No disponible" cuando el elemento está en el borde de la pantalla en la dirección del deslizamiento. Todos estos comandos requieren Android 11 o versiones posteriores.

#### La voz mientras tocas la pantalla {#touch-speech}

De forma predeterminada, tocar la pantalla detiene la voz. Para que la voz siga hasta que el toque enfoque un elemento, desactiva **Voz** > **Detener la voz** > **Detener la voz al tocar la pantalla**. Con la opción desactivada, un gesto que ejecuta un comando sigue deteniendo la voz, salvo los comandos que ajustan la voz o el audio, como el volumen, la velocidad de habla, el tono, pausar o reanudar, y seleccionar o ajustar un control de lectura que cambia la voz o el audio. Presionar dos veces detiene la voz cuando el segundo toque llega a la pantalla, antes de que termine el gesto; presionar dos veces y mantener presionado también detiene la voz en ese momento. Cuando presionar tres veces ejecuta un comando que ajusta la voz o el audio, presionar dos veces detiene la voz solo cuando termina. Con **Tocar** > **Presionar una vez para activar** activada y un **Retraso del foco** de menos de 0.1 segundos, solo presionar dos veces después de deslizar detiene la voz de esta forma. Detener la voz en el segundo toque requiere Android 13 o versiones posteriores y **Configuración para desarrolladores** > **Controlar gestos en SandFly**. Consulta [](#speech).

### Bloquear la pantalla táctil {#touch-lock}

Mientras la pantalla táctil está bloqueada, los toques y los gestos en la pantalla no hacen nada y nada llega a la app. Las teclas, los comandos de las teclas de volumen, los gestos en el sensor de huellas, el toque en la parte posterior y sacudir siguen funcionando. Los comandos que tocan la pantalla, como **Activar con un toque**, **Mantener un toque en el elemento enfocado**, los comandos de deslizar sobre el elemento y en la pantalla, y los toques de las macros, siguen llegando a la app. El bloqueo táctil requiere Android 13 o versiones posteriores y **Configuración para desarrolladores** > **Controlar gestos en SandFly**.

Para bloquear o desbloquear la pantalla táctil, usa el comando **Bloquear o desbloquear la pantalla táctil**. SandFly dice "Pantalla táctil bloqueada" o "Pantalla táctil desbloqueada". Asigna el comando a una pulsación de una tecla de volumen, a una combinación de teclas o a un toque en la parte posterior, para poder desbloquear la pantalla táctil sin usar la pantalla; consulta [](#buttons) y [](#gestures-back-tap). Presionar las dos teclas de volumen a la vez siempre desbloquea la pantalla táctil. Para bloquearla también con las dos teclas de volumen, asigna **Bloquear o desbloquear la pantalla táctil** a **Subir y bajar volumen a la vez** en **Teclas de volumen**; consulta [](#buttons-commands).

**Tocar** > **Bloquear la pantalla táctil automáticamente** bloquea la pantalla táctil sin el comando:

- **Nunca**: el valor predeterminado.
- **Al encenderse la pantalla**: cada vez que se enciende la pantalla. Desbloquéala con el comando o con las dos teclas de volumen.
- **En la pantalla de bloqueo**: hasta que desbloqueas el teléfono.
- **Mientras el sensor de proximidad está tapado**: mientras la pantalla está encendida y algo cubre el sensor de proximidad, como una oreja o un bolsillo.
- **Mientras el sensor de proximidad esté cubierto durante una llamada**: mientras la pantalla está encendida y algo cubre el sensor de proximidad durante una llamada contestada, en marcación o en espera. Una llamada que está sonando no bloquea la pantalla táctil. SandFly usa el sensor de proximidad solo durante las llamadas. Requiere el permiso de Teléfono.

SandFly no dice nada cuando la pantalla táctil se bloquea automáticamente.

**Tocar** > **Toques con la pantalla táctil bloqueada** define qué produce un toque en la pantalla bloqueada: **Nada**, el valor predeterminado, **Sonido** o **Vibración**.

Los scripts también pueden bloquear la pantalla táctil hasta por 10 segundos; consulta [](#scripts).

### Presionar para mover el foco {#touch-tap-to-move-focus}

Mientras presionar para mover el foco está activado, un toque con un dedo en cualquier parte de la pantalla ejecuta el comando de deslizar con un dedo hacia la derecha, como **Elemento siguiente**. Después de deslizar hacia la izquierda, los toques ejecutan el comando de deslizar hacia la izquierda, como **Elemento anterior**, hasta el próximo deslizamiento hacia la derecha. Un toque mueve el foco cuando ya pasó el tiempo para un segundo toque, así que presionar dos veces sigue ejecutando el comando de presionar dos veces. Un dedo que se mantiene en la pantalla o que se mueve sobre ella sigue enfocando los elementos que tiene debajo. Los toques en el teclado escriben o enfocan teclas como siempre.

Para activar o desactivar presionar para mover el foco, usa el comando **Activar o desactivar presionar para mover el foco**, de la categoría **SandFly**. No tiene gesto de forma predeterminada. SandFly dice "Tocar para mover el foco activado" o "Tocar para mover el foco desactivado". **Presionar una vez para activar** y **Presionar para activar** no se aplican mientras está activado. Se desactiva cada vez que se inicia SandFly. Requiere Android 13 o versiones posteriores y **Configuración para desarrolladores** > **Controlar gestos en SandFly**.

### Desactivar la exploración táctil {#touch-explore-by-touch-off}

El comando **Activar o desactivar Exploración táctil**, de la categoría **SandFly**, desactiva la exploración táctil sin un diálogo de confirmación, y la vuelve a activar. Mientras está desactivada, SandFly sigue hablando, los toques van a las apps como si no hubiera ningún lector de pantalla activado, y los gestos táctiles no hacen nada. Las teclas, los comandos de las teclas de volumen, los gestos en el sensor de huellas, el toque en la parte posterior y sacudir siguen funcionando, así que asigna el comando a una pulsación de una tecla de volumen o a una combinación de teclas para volver a activar la exploración táctil; consulta [](#buttons). La exploración táctil se vuelve a activar cuando SandFly se desactiva y se activa. La opción **Exploración táctil** de **Configuración para desarrolladores** no cambia. El comando no está disponible en relojes ni en TV.

### Toque directo {#touch-direct-touch}

Algunas apps, como los juegos de audio, necesitan los toques tal como se hacen, pero la exploración táctil toma primero los toques y los deslizamientos. Con el toque directo, SandFly pasa los toques directamente a las apps que elijas, mientras SandFly sigue activado y hablando. El toque directo requiere Android 11 o versiones posteriores y no está disponible en relojes ni en TV.

#### Activar el toque directo para una app {#touch-direct-touch-apps}

1. Ve a **Tocar** > **Toque directo**.
2. En **Apps**, activa cada app que recibe toque directo.

Cuando una app que elegiste pasa a primer plano, SandFly dice "Toque directo activado", y cuando el tacto vuelve a SandFly, "Toque directo desactivado".

La pantalla **Toque directo** tiene:

- **Toque directo**: activa o desactiva la función para todas las apps. Activada de forma predeterminada.
- **Leer cuando cambia el toque directo**: activada de forma predeterminada.
- **Vibrar cuando cambia el toque directo**: desactivada de forma predeterminada.
- **Crear copia de seguridad** y **Restaurar configuración**: guardan la configuración del toque directo en un archivo y la cargan, por ejemplo en otro dispositivo.
- **Apps**: las apps y los teclados en pantalla, cada uno con una casilla de verificación.

**Buscar apps**, en la parte superior de la pantalla, lista las apps cuyo nombre, o una palabra posterior del nombre, empieza con el texto que escribes, cada una con su casilla de verificación y sus acciones, en lugar de la lista de la pantalla.

El comando **Activar o desactivar el toque directo en esta aplicación** agrega a la lista la app que está en primer plano o la quita, y activa **Toque directo** cuando activa una app. Asígnalo a una pulsación de una tecla de volumen, para que una persona que ve pueda usar una app que no funciona con SandFly mientras SandFly sigue hablando, y para que puedas desactivar el toque directo sin tocar la pantalla. Con SandFly o el panel de notificaciones en primer plano, SandFly dice "No hay ninguna app para el toque directo".

Para desactivar y volver a activar el toque directo sin salir de la app, agrega el mosaico **Toque directo** a la configuración rápida.

#### Cuándo SandFly recupera el tacto {#touch-direct-touch-return}

El tacto vuelve a SandFly cuando se abre un diálogo, se abre otra app encima, el panel de notificaciones o la configuración rápida cubren la mitad de la pantalla o más, se enfoca un campo de texto o se apaga la pantalla. El tacto vuelve a la app cuando ya no están. El teclado en pantalla siempre se queda con SandFly, así que puedes explorarlo mientras el resto de la pantalla tiene toque directo.

#### Escritura directa {#touch-direct-typing}

Para una app que dibuja su propio teclado, activa la escritura directa: en la lista **Apps**, abre las acciones de la app y elige **Activar la escritura directa**. Así, el área del teclado también recibe toque directo, y la app en la lista muestra "Escritura directa activada". **Desactivar la escritura directa** la desactiva.

#### Teclados que hablan {#touch-direct-touch-keyboards}

Un teclado que habla por sí mismo, como una app de teclado braille, necesita los toques en todas las apps. Actívalo en la lista **Apps**. Mientras se muestra, los toques sobre él van directamente a él en cualquier app, y el resto de la pantalla se queda con SandFly. Un teclado que dibuja sus teclas en una superposición de accesibilidad y tiene activado un servicio de accesibilidad propio conserva el área táctil que define, sin estar en la lista.

#### Apps que eligen dónde reciben toque directo {#touch-direct-touch-areas}

Una app puede declarar que necesita toque directo. SandFly activa esa app la primera vez que pasa a primer plano; puedes desactivarla en la lista **Apps**. Una app también puede tomar el toque directo solo en partes de su pantalla, como el tablero de un juego, mientras la exploración táctil funciona en el resto, y puede detener el toque directo para sí misma. Estas apps funcionan solo mientras están activadas en la lista **Apps**. Para desarrolladores, la interfaz se describe en [](#api-direct-touch).

### Cuadrícula de la pantalla {#touch-screen-grid}

Algunas apps, como los juegos, dibujan sus controles de una forma que SandFly no puede leer, así que la exploración táctil no encuentra nada en sus pantallas. La cuadrícula de la pantalla divide la pantalla en celdas que puedes explorar y tocar, y guarda puntos con nombre para cada pantalla de una app. Requiere Android 11 o versiones posteriores y no está disponible en relojes ni en TV.

#### Usar la cuadrícula de la pantalla {#touch-screen-grid-use}

1. Asigna el comando **Cuadrícula de la pantalla**, de la categoría **Activación**, a un gesto, a una combinación de teclas o a una pulsación de una tecla de volumen. No tiene ninguno de forma predeterminada. Consulta [](#commands-assign).
2. Abre la app y ejecuta **Cuadrícula de la pantalla**. SandFly dice "Cuadrícula de la pantalla" y mueve el foco a la primera celda.

- Cada celda se lee como su fila y su columna, como "Fila 3, columna 2", seguidas de los nombres de los puntos guardados que hay en ella. Explora con el tacto, o desliza para moverte celda por celda, de izquierda a derecha y de arriba abajo.
- Presiona dos veces una celda para cerrar la cuadrícula y tocar la pantalla en el centro de la celda, para que puedas explorar lo que muestra la app después.
- Para guardar una celda como punto de la pantalla, enfoca la celda, abre el menú de SandFly y elige **Asignar nombre a este punto**. Escribe un nombre y elige **Aceptar**. SandFly guarda el centro de la celda para la pantalla de la app que está debajo de la cuadrícula. Cuando el centro de la celda ya es un punto de la pantalla, su nombre aparece completado y el nombre nuevo lo reemplaza. **Asignar nombre a este punto** está en el menú de SandFly solo sobre una celda de la cuadrícula. También es un comando de la categoría **Activación**.
- Para cerrar la cuadrícula, usa el gesto **Atrás**, presiona Atrás o Escape, o ejecuta **Cuadrícula de la pantalla** de nuevo. SandFly dice "Se cerró la cuadrícula de la pantalla".

La cuadrícula cubre toda la pantalla, incluidas la barra de estado y la barra de navegación. Solo dibuja líneas finas y translúcidas entre las celdas, así que la app sigue visible debajo y una persona que ve puede decirte en qué celda está un control. Las filas, las columnas y los nombres de los puntos se leen, no se muestran. La cuadrícula se cierra cuando otra app pasa a primer plano, se apaga la pantalla, empieza una llamada, o SandFly se pausa o se desactiva.

Cuando se muestra el teclado en pantalla, **Cuadrícula de la pantalla** lo oculta antes de que se abra la cuadrícula, y **Puntos guardados** lo oculta antes del toque, como hace Atrás. Una app puede mover sus controles mientras se muestra el teclado, así que los puntos se guardan y se tocan con el teclado oculto. Una ventana de teclado que ocupa menos de un sexto de la pantalla, como una barra de herramientas que se muestra con un teclado físico, se queda.

#### Tocar un punto guardado {#touch-screen-grid-tap-point}

El comando **Puntos guardados**, de la categoría **Activación**, abre un menú con los puntos guardados de la pantalla que está en primer plano. Elige un punto para tocar la pantalla ahí; SandFly dice "Tocado" y el nombre del punto, como "Tocado Reproducir". Mientras la cuadrícula está abierta, el menú tiene los puntos de la pantalla que está debajo de la cuadrícula, y elegir un punto cierra la cuadrícula antes del toque. Cuando la app no tiene puntos, SandFly dice "No hay puntos guardados en esta app"; cuando la pantalla no tiene ninguno, "No hay puntos guardados".

Cada pantalla de una app, como su pantalla principal y una pantalla de chat, tiene sus propios puntos. Un punto guardado donde SandFly no conoce la pantalla, como en una app que estaba abierta antes de que se iniciara SandFly, se muestra en todas las pantallas de la app, salvo donde un punto de la pantalla está en el mismo lugar. Una app que muestra todas sus pantallas en una sola ventana, como muchos juegos, tiene un solo conjunto de puntos.

Un punto se guarda como una proporción del ancho y del alto de la pantalla, así que queda en el mismo lugar de la pantalla después de que la pantalla gira o el teléfono se despliega. Una app que coloca sus controles de forma distinta en una pantalla de otra forma necesita sus propios puntos para esa forma.

Para tocar un punto desde una macro, agrega un paso **Tocar en una posición** con la posición que se muestra para el punto en **Puntos guardados**. Consulta [](#macros-steps).

#### Configuración de la cuadrícula de la pantalla {#touch-screen-grid-settings}

Ve a **Cuadrícula de la pantalla** en la configuración de SandFly:

- **Columnas**: de 2 a 10. 4 de forma predeterminada.
- **Filas**: de 2 a 20. 8 de forma predeterminada.
- **Puntos guardados**: los puntos guardados de cada app. Consulta [](#touch-screen-grid-saved-points).

#### Administrar los puntos guardados {#touch-screen-grid-saved-points}

**Cuadrícula de la pantalla** > **Puntos guardados** lista los puntos guardados bajo el nombre de cada app: primero los puntos de todas las pantallas y luego los de cada pantalla. Cada punto muestra su nombre, el nombre de su pantalla y su posición en esta pantalla en píxeles, como "Principal, Tocar en 540, 1200". Presiona dos veces un punto y elige **Cambiar nombre** o **Eliminar**. Ambas opciones también están en las **Acciones** de cada punto.

Cada app conserva hasta 100 puntos, de todas sus pantallas juntas, y se conservan puntos de hasta 200 apps; primero se quita la app que recibió un punto hace más tiempo. Los puntos guardados se incluyen en las copias de seguridad de la configuración, y los perfiles de configuración no los cambian.

### Corregir la exploración táctil bloqueada {#touch-stuck}

En algunos teléfonos, después de un toque con varios dedos, Android puede detener la exploración táctil para todos los lectores de pantalla hasta que se reinicia el teléfono. Los deslizamientos y los toques siguen funcionando, pero mover un dedo sobre la pantalla no lee nada.

**Tocar** > **Corregir la exploración táctil bloqueada**, activada de forma predeterminada, detecta esto a partir de los toques de exploración que no encuentran ningún elemento. Para corregirlo, SandFly necesita el permiso DUMP:

- Con Shizuku en ejecución, SandFly otorga el permiso cuando se inicia y cuando activas la opción; la primera vez, Shizuku muestra una solicitud para permitir SandFly. Consulta [](#updates).
- Sin Shizuku, otórgalo una vez con adb. Mientras falta el permiso, la opción muestra el comando, y su acción **Copiar comando** lo copia:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

Con el permiso, SandFly dice "Corrigiendo la exploración táctil", termina los toques que Android dejó apoyados y dice "Se corrigió la exploración táctil". Un toque durante la corrección va directamente a la app. Esto funciona en los teléfonos que listan estos toques en `dumpsys input`, como los teléfonos Samsung.

Sin el permiso, o en otros teléfonos, SandFly solo puede decir que la exploración táctil podría estar bloqueada, y tienes que reiniciar el teléfono. Explorar un área sin nada que leer, como un juego, tampoco encuentra ningún elemento, así que la advertencia puede ser incorrecta, como máximo una vez cada 10 minutos.

Cuando la pantalla se apaga durante un toque, Android puede mantener como apoyados los dedos que ya se levantaron, y entonces solo funciona la exploración táctil: los gestos y presionar dos veces no hacen nada. SandFly detecta esto cuando la pantalla se apaga durante un toque, o cuando dos toques seguidos terminan en exploración táctil, y desactiva y vuelve a activar la exploración táctil. Un toque que termina porque se apoya el dedo siguiente, como al escribir rápido, no cuenta. Esto no depende de **Corregir la exploración táctil bloqueada** ni del permiso DUMP.

### Restablecer toda la configuración de retraso {#touch-reset-delays}

**Tocar** > **Restablecer todos los parámetros de configuración de retraso** vuelve estas opciones a sus valores predeterminados, después del diálogo **¿Quieres restablecer la configuración de retraso?**:

- **Tocar** > **Presionar una vez para activar** y **Retraso del foco**.
- **Pantalla** > **Desactivar animaciones**.
- **Escritura** > **Método de escritura**, **Retraso en la acción de mantener presionado al escribir**, **Retraso del foco de escritura** y **Anunciar las teclas del teclado más rápido**.
- **Navegación** > **Leer los elementos antes de que se desplacen a la vista**.
- Si se muestran los controles de lectura **Retraso del foco** y **Retraso del foco de escritura**.

Consulta [](#typing) para ver la configuración de escritura.
