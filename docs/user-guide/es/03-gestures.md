## Gestos {#gestures}

SandFly ejecuta un comando por cada gesto que haces en la pantalla táctil: deslizamientos, toques, deslizamientos desde los bordes de la pantalla, giros con dos dedos y más. Casi todos los gestos pueden ejecutar cualquier comando, y puedes cambiarlos en **Gestos**. Este capítulo describe los tipos de gestos, las opciones de la pantalla **Gestos**, los gestos en apps concretas y los perfiles de gestos.

Los comandos que ejecuta cada gesto de forma predeterminada aparecen en [](#appendix-gestures). Los comandos se describen en [](#commands).

### Cómo reconoce SandFly los gestos {#gestures-recognition}

Un toque que se queda en la pantalla o se mueve despacio es exploración táctil: SandFly lee el elemento que está bajo el dedo. Un toque que se mueve rápido, o que presiona y levanta, es un gesto. Consulta [](#reading) para la exploración táctil.

En Android 13 y versiones posteriores, SandFly reconoce los gestos por su cuenta. Muchos gestos de este capítulo lo necesitan: el rotor, los gestos de borde, los gestos de esquina, el frotamiento, pellizcar y separar, deslizar y mantener, los deslizamientos de tres partes, los deslizamientos de dos trazos, presionar y luego deslizar, los gestos de mantener, los gestos en ángulo con dos dedos, presionar tres y cuatro veces con un dedo, presionar cuatro veces con tres dedos, presionar dos veces con dos dedos arriba y abajo de la pantalla y los toques con cuatro dedos en la mitad superior o inferior de la pantalla. Las opciones de tiempo de la pantalla **Gestos** también lo necesitan. Los gestos con dos o más dedos requieren Android 11 o versiones posteriores.

El reconocimiento por SandFly se controla con **Configuración para desarrolladores** > **Controlar gestos en SandFly**, que está activado de forma predeterminada. Si lo desactivas, Android reconoce los gestos, y los gestos y las opciones anteriores no están disponibles. Desactiva SandFly y vuelve a activarlo después de cambiar esta opción.

### Toques {#gestures-taps}

- **Un dedo**: presionar dos veces activa el elemento enfocado, y presionar dos veces y mantener presionado lo mantiene presionado; consulta **Presionar dos veces y mantener presionado** en [](#gestures-timing). Estos gestos no se pueden cambiar. **Presionar 3 veces** y **Presionar cuatro veces**, en la categoría **1 dedo**, no hacen nada de forma predeterminada y funcionan en cualquier parte de la pantalla. No están en los relojes.
- **Dos, tres y cuatro dedos**: presionar una, dos y tres veces con cada cantidad de dedos, y presionar dos veces y mantener presionado. Dos y tres dedos también tienen presionar tres veces y mantener presionado, y tres dedos tienen mantener presionado y presionar cuatro veces.
- **Dos dedos arriba y abajo**: **Presionar 2 veces con 2 dedos, arriba y abajo** es un gesto aparte. Mientras tenga un comando, presionar dos veces con dos dedos, con un dedo en el tercio superior de la pantalla y el otro en el tercio inferior, lo ejecuta en lugar de **Presionar 2 veces con 2 dedos**. Arriba y abajo son los extremos del dispositivo en posición vertical: en un teléfono, el extremo del auricular y el del puerto de carga, también con la pantalla girada.
- **Cuatro dedos en la mitad de la pantalla**: **Presionar con 4 dedos en la mitad superior** y **Presionar con 4 dedos en la mitad inferior** son gestos aparte. Mientras uno de ellos tenga un comando, presionar con cuatro dedos con los cuatro en esa mitad lo ejecuta en lugar de **Presionar con 4 dedos**. Presionar con cuatro dedos con dedos en las dos mitades es **Presionar con 4 dedos**.

Un toque con dos, tres o cuatro dedos ejecuta su comando al levantar los dedos, salvo que tenga un comando un gesto más largo que empieza con los mismos toques, como un toque más, mantener presionado o presionar y luego deslizar. En ese caso, SandFly espera el siguiente toque. Si algún dedo se mueve durante un toque con varios dedos, el toque deja de ser un toque. Presionar cuatro veces con tres dedos siempre se ejecuta de inmediato.

Presionar dos veces con un dedo se ejecuta al levantar el dedo, salvo que **Presionar 3 veces** o **Presionar cuatro veces** tenga un comando. En ese caso, SandFly espera otro toque, y presionar dos veces activa después de esa espera. Presionar tres veces solo espera mientras **Presionar cuatro veces** tiene un comando. En una esquina con un gesto de esquina, los toques son toques de esquina; consulta [](#gestures-corners).

**Tiempo entre toques con un dedo** establece cuánto espera SandFly otro toque con un dedo. Consulta [](#gestures-timing).

### Deslizamientos {#gestures-swipes}

Un deslizamiento mueve uno o más dedos rápido por la pantalla en una dirección. Deslizar con un dedo hacia la izquierda y hacia la derecha mueve al elemento anterior y al siguiente, y deslizar hacia arriba y hacia abajo cambia el valor del control de lectura actual. Consulta [](#reading).

Los deslizamientos con dos dedos desplazan la app o ejecutan comandos de SandFly; consulta [](#gestures-two-finger-swipes). Los deslizamientos con tres y cuatro dedos ejecutan comandos de SandFly.

#### Gestos de ida y vuelta y en ángulo {#gestures-two-direction}

Un gesto de ida y vuelta desliza en un sentido y regresa sin levantar el dedo, como **Deslizar hacia arriba y luego hacia abajo**. Un gesto en ángulo desliza en un sentido y luego gira en ángulo recto, como **Deslizar hacia abajo y luego hacia la derecha**. Están en las categorías **1 dedo hacia adelante y hacia atrás** y **1 dedo en ángulo** de la pantalla **Gestos**.

**2 dedos en ángulo** tiene ocho gestos en ángulo con dos dedos, como **Deslizar 2 dedos hacia arriba y luego hacia la derecha**. No hacen nada de forma predeterminada, solo funcionan mientras **Administrar en SandFly los deslizamientos con 2 dedos** está activado y se ocultan mientras está desactivado. Dos dedos que van en un sentido y regresan son el frotamiento, así que no hay gestos de ida y vuelta con dos dedos.

**Reconocer deslizamientos antes de levantar el dedo** desactiva y oculta los gestos de ida y vuelta y en ángulo con un dedo y los gestos en ángulo con dos dedos. Consulta [](#gestures-swipes-before-lift).

#### Deslizamientos de tres partes {#gestures-three-part}

Un deslizamiento de tres partes mueve un dedo en tres direcciones sin levantarlo, y cada parte gira respecto de la anterior, como **Deslizar hacia la derecha, hacia arriba y luego hacia la derecha** o **Deslizar hacia arriba, hacia abajo y luego hacia arriba**. Los 36 gestos están en la categoría **Deslizamientos de tres partes** de la pantalla **Gestos**. No hacen nada de forma predeterminada, y un deslizamiento de tres partes sin comando no se reconoce. Cada parte necesita la longitud de una parte de un gesto en ángulo. **Reconocer deslizamientos antes de levantar el dedo** los desactiva y los oculta. No están en los relojes.

#### Deslizar y mantener {#gestures-swipe-and-hold}

Cada deslizamiento con un dedo, de ida y vuelta y en ángulo tiene una versión que termina con el dedo apoyado en la pantalla, como **Deslizar hacia la derecha y mantener presionado** o **Deslizar hacia la izquierda y luego hacia arriba y mantener presionado**. Desliza y deja el dedo quieto: el comando se ejecuta cuando termina el tiempo de retención, antes de que levantes el dedo. Si levantas antes, se hace el deslizamiento común. Después de que se ejecuta el comando, con **Explorar después de gestos que se ejecutan antes de levantar** activado, mover el mismo dedo explora la pantalla, por ejemplo la app que abrió el comando, y con **Levantar para activar** levantar el dedo activa el elemento que está debajo; si el comando abrió el menú circular, el dedo se mueve en el menú.

**Ejecutar deslizar y mantener después de levantar** ejecuta el comando cuando levantas el dedo después del tiempo de retención, y el dedo no explora nada antes de levantarse. Mover el dedo después del tiempo de retención no cambia el gesto. El interruptor está en la pantalla **Gestos**, y en cada perfil de gestos, cada app de **Gestos en apps** y cada regla de **Gestos en elementos**, donde empieza con el valor de la pantalla **Gestos**. Un gesto de deslizar y mantener sigue el interruptor del perfil, la app o la regla que le da su comando; para un comando de la pantalla **Gestos** o de un script, decide el perfil de gestos en uso. Está desactivado de forma predeterminada.

**Explorar después de gestos que se ejecutan antes de levantar** se aplica a todo gesto, salvo un deslizamiento, que ejecuta su comando mientras el dedo sigue apoyado, como deslizar y mantener o presionar dos veces y mantener presionado con **Comando asignado**. Si está activado, mover el dedo después de que se ejecuta el comando explora la pantalla. Un deslizamiento que se ejecuta antes de levantar, como con **Reconocer deslizamientos antes de levantar el dedo**, nunca explora con el resto del toque. Si está desactivado, el resto del toque no hace nada hasta que levantas el dedo. Si el comando abrió el menú circular, el dedo se mueve en el menú en ambos casos. El interruptor está en las mismas pantallas que **Ejecutar deslizar y mantener después de levantar** y sigue el mismo orden. Está activado de forma predeterminada.

Una pausa más corta que el tiempo de retención donde gira un deslizamiento en ángulo o de ida y vuelta sigue siendo parte de ese deslizamiento. Una pausa más larga es el deslizar y mantener de la primera dirección, si este tiene un comando.

Estos 16 gestos están al final de las categorías **1 dedo**, **1 dedo hacia adelante y hacia atrás** y **1 dedo en ángulo**, y no hacen nada de forma predeterminada. Un gesto de deslizar y mantener sin comando no se reconoce, así que los deslizamientos funcionan como antes hasta que le asignes uno. **Tiempo de retención después de deslizar** establece la retención; consulta [](#gestures-timing). No están en los relojes.

#### Deslizamientos de dos trazos {#gestures-two-stroke}

Un deslizamiento de dos trazos son dos deslizamientos con un dedo, levantando el dedo entre uno y otro, como **Deslizar hacia la derecha, levantar y deslizar hacia arriba**. Cada deslizamiento puede ser en una dirección, de ida y vuelta o en ángulo, como **Deslizar hacia arriba y luego hacia la izquierda, levantar y deslizar hacia la derecha** o **Deslizar hacia arriba, levantar, deslizar hacia la derecha y luego hacia abajo**, lo que da 256 gestos, incluido el mismo deslizamiento dos veces. No hacen nada de forma predeterminada. En la pantalla **Gestos**, los 16 formados por deslizamientos en una dirección están en la categoría **Deslizamientos de dos trazos**; los que empiezan con un deslizamiento en una dirección y terminan con uno de ida y vuelta o en ángulo están en **Dos trazos que terminan con ida y vuelta o ángulo**, y los demás están en una categoría por cada primer deslizamiento, como **Dos trazos: Deslizar hacia arriba y luego hacia la izquierda**.

Solo funcionan mientras **Tiempo entre deslizamientos de dos trazos** tiene un valor; consulta [](#gestures-timing). Mientras está en **Desactivado**, las categorías de deslizamientos de dos trazos se ocultan. El segundo deslizamiento debe empezar dentro de ese tiempo después de que se levanta el primero. Después de un deslizamiento, SandFly espera un segundo deslizamiento solo cuando tiene un comando un deslizamiento de dos trazos que empieza con ese deslizamiento, en el diseño de gestos, el perfil de gestos en uso o los gestos de la app; los demás deslizamientos se ejecutan de inmediato. Si pasa el tiempo, o si el siguiente toque es un toque, exploración táctil o un gesto con más dedos, el primer deslizamiento se ejecuta como un deslizamiento común.

Un deslizamiento de dos trazos que empieza con un deslizamiento de ida y vuelta o en ángulo no hace que ningún deslizamiento en una dirección espere un segundo deslizamiento, así que puedes poner comandos en los deslizamientos de dos trazos mientras los deslizamientos en una dirección se ejecutan de inmediato. Un deslizamiento de ida y vuelta o en ángulo que forma parte de un deslizamiento de dos trazos con comando se reconoce aunque no tenga comando propio. **Reconocer deslizamientos antes de levantar el dedo** desactiva y oculta los deslizamientos de dos trazos con un deslizamiento de ida y vuelta o en ángulo. No están en los relojes.

### Rotor {#gestures-rotor}

Gira dos dedos en la pantalla como una perilla para elegir un control de lectura: en sentido horario para el siguiente control de lectura y en sentido antihorario para el anterior. Luego desliza hacia arriba o hacia abajo para cambiar su valor. Los controles de lectura se describen en [](#commands).

Cada paso del giro mueve un control de lectura, así que puedes seguir girando para avanzar más. **Gestos** > **Giro del rotor por paso**, en **2 dedos**, establece el paso entre 15 y 60 grados. El valor predeterminado es 30 grados, la doceava parte de una vuelta. Elige un paso mayor si a menudo te pasas del control de lectura que quieres. Desplazar con dos dedos no gira el rotor.

Puedes asignar otros comandos a **Girar en el sentido de las agujas del reloj con 2 dedos** y **Girar en el sentido contrario a las agujas del reloj con 2 dedos**.

### Frotar, pellizcar y separar {#gestures-scrub-pinch-spread}

Para frotar, mueve dos dedos rápido por la pantalla en un sentido y de regreso, con trazos de un centímetro aproximadamente. De forma predeterminada, el frotamiento va hacia atrás. Dos dedos que se mueven en un solo sentido siguen desplazando. Mientras todavía es posible un frotamiento, un desplazamiento lateral con dos dedos puede esperar hasta medio segundo aproximadamente antes de empezar.

**Pellizcar con 2 dedos**, **Separar 2 dedos** y los mismos gestos con 3 y 4 dedos no hacen nada de forma predeterminada. Un pellizco o una separación cuenta cuando los dedos se acercan o se alejan de su centro medio centímetro aproximadamente, sin moverse juntos ni girar mucho. Mientras pellizcar o separar con dos dedos tiene un comando, un movimiento con dos dedos que pellizca más de lo que se desplaza espera antes de llegar a la app, así que es posible que las apps que hacen zoom con dos dedos no lo hagan hasta que ambos gestos estén en **Sin asignar**.

Frotar, pellizcar y separar no están en los relojes.

### Gestos de borde {#gestures-edges}

Los gestos de borde empiezan en el borde mismo de la pantalla, como en la barra de navegación por gestos o en la barra de estado. Están en la categoría **Bordes** de la pantalla **Gestos** y no están en los relojes. **Usar los gestos de navegación de Android** los desactiva y los oculta; consulta [](#gestures-android-navigation).

#### Deslizar hacia dentro desde un borde {#gestures-edges-slide-in}

Desliza un dedo hacia dentro desde un borde:

- **Deslizar hacia arriba desde el borde inferior**: después de 1 cm aproximadamente, SandFly reproduce un clic como de botón de inicio. Levanta el dedo ahí para ir a la pantalla principal. Sigue deslizando unos 4 cm más hasta un segundo clic y levanta el dedo ahí para **Deslizar más hacia arriba desde el borde inferior**, que abre las apps recientes.
- **Deslizar hacia abajo desde la parte superior izquierda** abre las notificaciones, y **Deslizar hacia abajo desde la parte superior derecha** abre la configuración rápida, después del mismo primer clic. **Deslizamiento largo hacia abajo desde la parte superior izquierda** y **Deslizamiento largo hacia abajo desde la parte superior derecha**, en el segundo clic, no hacen nada de forma predeterminada.
- Hacia la derecha desde el borde izquierdo y hacia la izquierda desde el borde derecho. La mitad superior y la mitad inferior de cada borde lateral son gestos aparte, cada uno con un deslizamiento corto y uno largo, como **Deslizar hacia la derecha desde el borde izquierdo, mitad superior**. No hacen nada de forma predeterminada.

Solo hacen clic los deslizamientos que tienen un comando. Un deslizamiento sin comando en el primer clic sigue siendo un deslizamiento común hasta el segundo clic; un deslizamiento largo sin comando no tiene segundo clic. Si levantas antes del primer clic, se hace un deslizamiento común.

Volver del segundo clic al primero reproduce un toque corto, y volver al borde reproduce dos; levantar el dedo en el borde cancela el gesto. Tocar el borde, el primer clic y el segundo clic reproducen cada uno un sonido que sube en cada etapa. Los sonidos y las vibraciones se pueden desactivar en **Sonidos y vibraciones individuales**; consulta [](#sound).

Un deslizamiento que empieza lejos del borde, o que tarda más de medio segundo aproximadamente en llegar al primer clic, es un deslizamiento común o exploración táctil. Un dedo que se queda en el borde 0.2 segundos inicia la exploración táctil.

En una esquina, la dirección del deslizamiento elige el gesto. Un deslizamiento que corresponde a dos gestos usa el borde superior o inferior, y un deslizamiento hacia dentro va antes que un deslizamiento a lo largo de un borde.

#### Deslizar a lo largo de un borde {#gestures-edges-slide-along}

También puedes deslizar un dedo a lo largo de un borde: hacia arriba o hacia abajo por el borde izquierdo o derecho, o hacia la izquierda o la derecha por el borde superior o inferior, como **Deslizar hacia arriba a lo largo del borde izquierdo**. Empieza en el borde mismo y mantén el dedo cerca de él. El comando se ejecuta cuando levantas el dedo después de deslizar la distancia hasta el primer clic. Estos gestos no hacen nada de forma predeterminada y no reproducen sonidos ni vibraciones de borde.

#### Desplazar a lo largo de un borde {#gestures-edges-scroll}

Para desplazar apps con un dedo a lo largo de un borde, activa **Desplazar con un dedo a lo largo del borde izquierdo**, **Desplazar con un dedo a lo largo del borde derecho**, **Desplazar con un dedo a lo largo del borde superior** o **Desplazar con un dedo a lo largo del borde inferior** en **Bordes**. Todos están desactivados de forma predeterminada. Así, deslizar a lo largo de ese borde mueve el contenido de la app con el dedo, como lo hace deslizar con dos dedos: hacia arriba y hacia abajo por los bordes izquierdo y derecho, hacia la izquierda y la derecha por los bordes superior e inferior.

Mientras un borde desplaza, no se usan los gestos que deslizan a lo largo de él. Los deslizamientos hacia dentro desde el borde siguen siendo gestos, igual que los deslizamientos hacia arriba y hacia abajo desde las esquinas.

#### Menús de borde {#gestures-edge-menus}

Cada uno de los bordes izquierdo, derecho, superior e inferior puede ser un menú de comandos. Para configurar un menú de borde:

1. Ve a **Gestos** > **Bordes** > **Menú del borde izquierdo**, **Menú del borde derecho**, **Menú del borde superior** o **Menú del borde inferior**.
2. Activa **Usar el borde izquierdo como menú**, o el interruptor de ese borde.
3. Elige **Agregar comando** y elige un comando de la misma lista que para los gestos. No aparecen los comandos que ya están en el menú. La lista sigue abierta, así que puedes elegir más comandos; regresa cuando termines. Un menú tiene hasta 20 comandos.

Cada comando tiene **Cambiar comando**, **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final**, **Mover antes de…** y **Quitar**. **Mover antes de…** muestra los demás elementos del menú y mueve el comando justo antes del que elijas. Después de mover, SandFly anuncia la nueva posición, como "Posición 1 de 15".

Para usar el menú, empieza en el borde mismo y desliza a lo largo de él: hacia arriba o hacia abajo por los bordes izquierdo y derecho, hacia la izquierda o la derecha por los bordes superior e inferior. Los comandos dividen la longitud del borde en partes iguales, desde arriba o desde la izquierda, así que cada comando siempre está en el mismo lugar. SandFly dice el nombre de cada comando con un tic cuando el dedo llega a él, y levantar el dedo ejecuta el comando que está debajo. Los comandos que cambian un perfil o abren una app empiezan con el nombre, como "Español, perfil de voz" o "Gmail", y los comandos de listas web omiten "Mostrar", como "Lista de vínculos". Alejarse del borde más de tres veces el ancho del borde, y al menos 1.5 cm, dice "Cancelar", y levantar el dedo ahí no ejecuta nada; volver al borde regresa a los comandos.

Los menús de los bordes izquierdo y derecho empiezan lejos de las esquinas, que pertenecen a los bordes superior e inferior. Los menús de los bordes superior e inferior empiezan en cualquier punto a lo largo de ellos, incluidas las esquinas.

Mientras un borde es un menú, no se usan los gestos que deslizan a lo largo de él ni el desplazamiento a lo largo de él. Los deslizamientos hacia dentro desde ese borde siguen siendo gestos, salvo que el menú vaya hacia dentro desde el borde, como se describe más abajo. Un deslizamiento que empieza en el teclado no es un menú, así que las teclas del borde escriben como siempre, también con un menú del borde inferior.

Para deslizar hacia dentro desde el borde, activa **Deslizar hacia dentro desde el borde** en la misma pantalla; se puede cambiar mientras el borde es un menú. Cada borde tiene su propio interruptor, desactivado de forma predeterminada. Empieza en el borde mismo y desliza hacia dentro, hacia el centro de la pantalla. El menú empieza a la distancia del primer clic, y los comandos dividen en partes iguales el resto del ancho, o del alto en los bordes superior e inferior, desde la distancia del primer clic hasta el otro borde de la pantalla, así que cada comando siempre está en el mismo lugar. Deslizar de regreso hacia el borde recorre los comandos hacia atrás. Moverse de lado más de tres veces el ancho del borde, y al menos 1.5 cm, dice "Cancelar", y levantar el dedo ahí no ejecuta nada; volver regresa a los comandos. El menú reemplaza entonces los deslizamientos hacia dentro desde ese borde, también desde sus esquinas, y los gestos y scripts que los usan, como Inicio y Recientes desde el borde inferior o el panel de notificaciones desde el borde superior. En una esquina, un deslizamiento hacia dentro desde el borde lateral con un gesto va antes que un menú a lo largo del borde superior o inferior. Los gestos que deslizan a lo largo del borde y el desplazamiento a lo largo de él vuelven a funcionar. Con el desplazamiento a lo largo de ese borde activado, un deslizamiento hacia dentro que al principio se desvía a lo largo del borde desplaza.

#### Dividir un menú de borde lateral en mitades {#gestures-edge-menu-halves}

Los menús de los bordes izquierdo y derecho se pueden dividir en una mitad superior y una mitad inferior, cada una con sus propios comandos:

1. Ve a **Gestos** > **Bordes** > **Menú del borde izquierdo** o **Menú del borde derecho**.
2. Activa **Dividir en mitad superior e inferior**. Se puede cambiar mientras el borde es un menú.

La pantalla muestra entonces **Mitad superior** y **Mitad inferior**, cada una con sus comandos y submenús, **Agregar comando** y **Agregar submenú**. Los comandos que tenía el menú pasan a la mitad superior. Cada mitad tiene hasta 20 elementos. Si desactivas el interruptor, se conserva la mitad inferior y solo se usa la mitad superior.

Con **Deslizar hacia dentro desde el borde** activado, deslizar hacia dentro desde la mitad superior del borde recorre los comandos de la mitad superior, y deslizar desde la mitad inferior recorre los de la mitad inferior. Deslizar hacia dentro desde una mitad sin comandos es un gesto de borde, como **Deslizar hacia la derecha desde el borde izquierdo, mitad inferior**. Con **Deslizar hacia dentro desde el borde** desactivado, los comandos de la mitad superior dividen en partes iguales la mitad superior del borde, y los de la mitad inferior la mitad inferior; deslizar a lo largo del borde pasa de una mitad a la otra.

**Agregar al menú de borde** en la pantalla de un comando muestra las mitades por separado, como **Menú del borde izquierdo** > **Mitad superior**. Un submenú abierto desde cualquiera de las mitades, o desde el otro borde, usa todo el borde hasta que el borde vuelve a su propio menú.

#### Submenús de borde {#gestures-edge-submenus}

Un menú de borde puede tener submenús, y un submenú puede tener comandos y más submenús. Elige **Agregar submenú** en la pantalla del menú y escribe un nombre. Un submenú tiene hasta 20 elementos y es uno de los 20 elementos del menú que lo contiene. Cada submenú tiene **Abrir**, las mismas acciones para mover que un comando, **Cambiar nombre** y **Eliminar**. La pantalla de un submenú tiene **Abrir en el otro borde**, desactivado de forma predeterminada, **Agregar comando**, **Agregar submenú**, **Cambiar nombre** y **Eliminar**.

SandFly dice un submenú con "menú" después de su nombre, como "Menú Multimedia". Levantar el dedo sobre él lo abre:

- Con **Abrir en el otro borde** desactivado, los elementos del submenú reemplazan los elementos del mismo borde.
- Con **Abrir en el otro borde** activado, los elementos del submenú van en el borde opuesto: derecho para izquierdo, inferior para superior, y al revés. Ese borde los muestra aunque no sea un menú. El borde en el que se eligió el submenú conserva sus elementos.

SandFly dice entonces el submenú y su borde, como "Menú Multimedia, borde derecho". Los elementos dividen el borde como lo hacen los comandos del menú, y van a lo largo del borde o hacia dentro desde él, igual que el menú desde el que se abrió el submenú. Levantar el dedo sobre un comando lo ejecuta, y los dos bordes vuelven a sus propios menús. Levantar el dedo donde SandFly dice "Cancelar" devuelve ese borde al menú anterior y dice su nombre. Cualquier otro toque, como un deslizamiento o la exploración táctil, cierra todos los submenús abiertos. Un submenú sin comandos se omite del menú.

#### Opciones de bordes {#gestures-edge-settings}

En **Bordes**, en la pantalla **Gestos**:

- **Ancho del borde**: a qué distancia del borde puede empezar un toque, de 0.2 a 2 cm. El valor predeterminado es 0.5 cm.
- **Distancia al primer clic**: cuánto deslizas hacia dentro desde el borde, o a lo largo de él, hasta el primer clic, de 0.5 a 2 cm. El valor predeterminado es 1 cm.
- **Distancia del primer al segundo clic**: cuánto sigues deslizando hasta el segundo clic, de 1 a 5 cm. El valor predeterminado es 4 cm.
- **Decir el comando en cada clic**: en cada clic de un deslizamiento hacia dentro desde un borde, SandFly dice el comando que se ejecuta si levantas el dedo ahí, como "Inicio". Desactivado de forma predeterminada.

### Gestos de esquina {#gestures-corners}

Cada esquina de la pantalla tiene cinco gestos con un dedo, en **Esquinas**: presionar una vez, dos veces y tres veces, presionar dos veces y mantener presionado, y presionar tres veces y mantener presionado, como **Doble toque en la esquina superior izquierda**. No hacen nada de forma predeterminada. **Usar los gestos de navegación de Android** los desactiva y los oculta; consulta [](#gestures-android-navigation).

Una esquina sin comando asignado funciona como siempre. En una esquina con un comando asignado, los toques que SandFly no usa son toques comunes: presionar dos veces sigue activando. Presionar dos veces espera un tercer toque solo mientras la esquina tiene un comando para presionar tres veces. Un toque que se mueve, que agrega un dedo o que se queda apoyado sin un gesto de mantener es un toque común, así que los deslizamientos y los gestos de borde desde la esquina siguen funcionando. Los gestos de esquina no empiezan en el teclado.

- **Tamaño de las esquinas**: el tamaño del cuadrado de cada esquina, de 0.5 a 2 cm. El valor predeterminado es **Igual que la anchura del borde**, que es de al menos 0.5 cm.
- **Límite de tiempo del toque en esquinas**: cuánto puede quedarse apoyado un toque en una esquina antes de contar como mantener, de 0.15 a 0.5 segundos. El valor predeterminado es **Predeterminado del sistema**. Un toque cuyo gesto de mantener tiene un comando pasa a ser ese gesto después de **Tiempo para mantener presionado** si ese tiempo es más corto.

No están en los relojes.

### Presionar y luego deslizar {#gestures-tap-then-swipe}

La categoría **Tocar y luego deslizar** tiene gestos que presionan una, dos o tres veces con dos, tres o cuatro dedos y luego deslizan con la misma cantidad de dedos, como **Presionar 2 veces y luego deslizar hacia arriba con 2 dedos**, en las categorías **2 dedos**, **3 dedos** y **4 dedos** que contiene. Su categoría **Presionar con 2 dedos, deslizar con 1** tiene gestos que presionan con dos dedos y luego deslizan con un dedo, como **Presionar con 2 dedos y luego deslizar hacia arriba con 1 dedo**. No hacen nada de forma predeterminada.

El deslizamiento es el toque que sigue al último toque y debe empezar dentro de 0.25 segundos. Mientras uno de estos gestos tiene un comando, los toques con los que empieza esperan el deslizamiento. No están en los relojes.

### Gestos de mantener {#gestures-hold}

Un gesto de mantener es un dedo apoyado en la pantalla mientras otros dedos presionan o deslizan, como **Mantener y deslizar 1 dedo hacia la derecha**. El dedo apoyado se queda abajo, así que el gesto se puede repetir: mantén un dedo, desliza hacia la derecha con otro y vuelve a deslizar hacia la derecha. La categoría **Mantener presionado y hacer un gesto** tiene estos gestos en sus categorías **1 dedo**, **2 dedos**, **3 dedos**, **Bordes** y **Esquinas**:

- Con 1, 2 o 3 dedos: presionar una, dos y tres veces, los deslizamientos hacia arriba, hacia abajo, hacia la izquierda y hacia la derecha, y los deslizamientos de ida y vuelta y en ángulo, como **Mantener y deslizar 2 dedos hacia arriba y luego a la izquierda**.
- Con 2 dedos: **Mantener y girar 2 dedos en sentido horario** y **Mantener y girar 2 dedos en sentido antihorario**. Los dos dedos giran uno alrededor del otro, como en el rotor. El primer paso llega después de un giro de 20 grados, y cada paso siguiente después de **Giro del rotor por paso**, mientras los dedos siguen apoyados.
- Bordes: un deslizamiento hacia dentro desde cada borde y un deslizamiento a lo largo de cada borde, como **Mantener y deslizar hacia arriba desde el borde inferior** y **Mantener y deslizar hacia abajo por el borde derecho**. El deslizamiento empieza dentro de la zona del borde; consulta [](#gestures-edge-settings).
- Esquinas: presionar una, dos y tres veces en cada esquina, como **Mantener y tocar la esquina superior izquierda**. El tamaño de la esquina es el de los gestos de esquina.

No hacen nada de forma predeterminada. SandFly los reconoce solo mientras uno de ellos tiene un comando, y solo cuando el dedo apoyado lleva abajo, lejos del teclado y sin deslizar, el **Tiempo entre toques con un dedo** más 0.05 segundos, 0.3 segundos de forma predeterminada, antes de que se apoye el siguiente dedo. El gesto se ejecuta cuando se levantan sus dedos. Mientras los otros dedos están apoyados, y después de que se ejecuta un gesto hasta que el dedo apoyado se mueve 1 cm aproximadamente, el dedo apoyado no mueve el foco de accesibilidad, y levantarlo no activa nada.

Cada uno de estos gestos también puede tener un comando para cuando el dedo se mantiene en una mitad o un cuarto de la pantalla, en las categorías **Mantener en la mitad superior y hacer un gesto**, **Mantener en la mitad inferior y hacer un gesto**, **Mantener en la mitad izquierda y hacer un gesto**, **Mantener en la mitad derecha y hacer un gesto**, **Mantener en el cuarto superior izquierdo y hacer un gesto**, **Mantener en el cuarto superior derecho y hacer un gesto**, **Mantener en el cuarto inferior izquierdo y hacer un gesto** y **Mantener en el cuarto inferior derecho y hacer un gesto**, como **Mantener en la mitad superior y deslizar 1 dedo hacia la derecha**. Decide dónde está el dedo apoyado cuando se apoyan los otros dedos. Primero se ejecuta el comando de su cuarto; si no hay, el de su mitad superior o inferior, luego el de su mitad izquierda o derecha y, por último, el comando de **Mantener presionado y hacer un gesto**.

Un toque con un dedo es un toque dividido, que activa el elemento que está bajo el dedo apoyado, salvo que **Mantener y presionar con 1 dedo** tenga un comando. No están en los relojes.

Para practicar los gestos de mantener, usa los grupos **Mantener presionado y hacer un gesto** y **Mantener en una mitad o un cuarto y hacer un gesto** del entrenador de gestos, o **Probar el gesto** en la lista de comandos de un gesto de mantener. Consulta [](#gestures-trainer).

### Presionar la parte posterior {#gestures-back-tap}

Presiona la parte posterior del teléfono dos, tres o cuatro veces con un dedo para ejecutar **Presionar 2 veces la parte posterior**, **Presionar 3 veces la parte posterior** o **Presionar 4 veces la parte posterior**, en **Presionar la parte posterior** en la pantalla **Gestos**. No hacen nada de forma predeterminada. SandFly detecta los toques con el acelerómetro, solo mientras la pantalla está encendida, SandFly no está en pausa y un toque en la parte posterior tiene un comando o un script en ejecución lo usa. Los toques mientras tocas la pantalla no cuentan.

**Sensibilidad al presionar la parte posterior** establece la fuerza que necesita un toque: **Bajo** necesita los toques más fuertes, **Alto** los más suaves. El valor predeterminado es **Medio**. Súbela si no se detectan los toques, y bájala si los toques en la parte posterior se ejecutan cuando apoyas o llevas el teléfono. Es una sola opción para todos los toques en la parte posterior, y también aparece en la categoría **Presionar la parte posterior** de cada perfil de gestos y en la pantalla de una app en **Gestos en apps** o de una regla en **Gestos en elementos** que tenga un toque en la parte posterior.

Los toques esperan otro toque solo mientras un gesto con más toques tiene un comando o un script en ejecución lo usa: presionar dos veces se ejecuta antes cuando **Presionar 3 veces la parte posterior** y **Presionar 4 veces la parte posterior** no tienen comando. Presionar la parte posterior no está en los relojes ni en los televisores. Los toques en la parte posterior siguen funcionando mientras la pantalla táctil está bloqueada; consulta [](#touch).

### Agitar {#gestures-shake}

Agita el teléfono rápido hacia un lado y otro para ejecutar **Agitar**, en **Agitar** en la pantalla **Gestos**. No hace nada de forma predeterminada. Agitar son al menos dos movimientos en cada sentido en unos dos tercios de segundo. Si sigues agitando, **Agitar** se ejecuta una vez; la siguiente sacudida cuenta después de que el teléfono queda quieto un momento. SandFly detecta las sacudidas con el acelerómetro, solo mientras la pantalla está encendida, SandFly no está en pausa y **Agitar** tiene un comando o un script en ejecución lo usa.

**Sensibilidad al agitar** establece con cuánta fuerza hay que agitar el teléfono: **Bajo** necesita las sacudidas más fuertes, **Alto** las más suaves. El valor predeterminado es **Medio**. Es una sola opción para todas las sacudidas, y también aparece en la categoría **Agitar** de cada perfil de gestos y en la pantalla de una app en **Gestos en apps** o de una regla en **Gestos en elementos** que tenga **Agitar**.

Agitar no está en los relojes ni en los televisores, y funciona mientras la pantalla táctil está bloqueada.

### Gestos del sensor de huellas dactilares {#gestures-fingerprint}

En los teléfonos cuyo sensor de huellas dactilares informa deslizamientos, la categoría **Gestos del sensor de huellas dactilares** tiene **Deslizar hacia arriba en el sensor**, **Deslizar hacia abajo en el sensor**, **Deslizar hacia la izquierda en el sensor** y **Deslizar hacia la derecha en el sensor**. En otros teléfonos, la categoría está oculta. Los perfiles de gestos no cambian los gestos del sensor de huellas dactilares.

### La pantalla Gestos {#gestures-screen}

**Gestos**, en la configuración de SandFly, tiene, de arriba abajo:

- **Buscar**: un campo que se queda arriba mientras la lista se desplaza. A medida que escribes, en lugar de la lista de la pantalla muestra los gestos que tienen cada palabra que escribiste en su nombre o en los comandos que ejecutan, y SandFly dice cuántos encontró. Elegir un gesto abre su lista de comandos. Borra el campo para volver a ver la lista de la pantalla. Consulta [](#getting-started-search).
- **Realizar gesto**: abre la lista de comandos del gesto que hagas. Consulta [](#gestures-perform).
- **Practica los gestos**: abre una página donde SandFly dice qué hace cada gesto que haces. Consulta [](#gestures-practice).
- **Entrenador de gestos**: consulta [](#gestures-trainer).
- **Restablecer la configuración de gestos**: consulta [](#gestures-reset).
- **Exportar a archivo** e **Importar desde archivo**: consulta [](#gestures-files).
- **Diseño de gestos** y **Administrar en SandFly los deslizamientos con 2 dedos**: consulta [](#gestures-layout) y [](#gestures-two-finger-swipes).
- Las opciones de tiempo: consulta [](#gestures-timing).
- **Reconocer deslizamientos antes de levantar el dedo**: consulta [](#gestures-swipes-before-lift).
- **Usar los gestos de navegación de Android**: consulta [](#gestures-android-navigation).
- **Reflejar gestos en idiomas de derecha a izquierda**: consulta [](#gestures-mirror-rtl).
- **Gestos en apps**, **Gestos en elementos**, **Perfiles de gestos**, **Orden de los gestos**, **Tareas rápidas** y **Accesos directos de apps**: consulta [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) y [](#gestures-app-shortcuts).
- Las categorías de gestos: **1 dedo**, **1 dedo hacia adelante y hacia atrás**, **1 dedo en ángulo**, **Bordes**, **Esquinas**, **2 dedos**, **2 dedos en ángulo**, **3 dedos**, **4 dedos**, **Tocar y luego deslizar** (con **2 dedos**, **3 dedos**, **4 dedos** y **Presionar con 2 dedos, deslizar con 1** dentro), **Mantener presionado y hacer un gesto** y una categoría **Mantener en … y hacer un gesto** por cada mitad y cuarto de la pantalla (cada una con **1 dedo**, **2 dedos**, **3 dedos**, **Bordes** y **Esquinas** dentro), **Gestos del sensor de huellas dactilares**, **Presionar la parte posterior**, **Agitar**, **Deslizamientos de tres partes**, **Deslizamientos de dos trazos**, **Dos trazos que terminan con ida y vuelta o ángulo** y una categoría **Dos trazos:** por cada deslizamiento de ida y vuelta y en ángulo.

Las categorías aparecen contraídas cada vez que se abre la pantalla. Activa una categoría para expandirla. Cada gesto de una categoría muestra el comando que ejecuta. Al volver de la lista de comandos de un gesto, también de una abierta con **Realizar gesto**, la categoría del gesto está expandida y el foco está en el gesto. Al volver a los gestos que encontró **Buscar**, el foco está en el gesto que elegiste.

En un reloj, la pantalla también tiene **Reservar gestos para Vibration Watch**; consulta [](#devices).

#### Elegir un gesto haciéndolo {#gestures-perform}

**Realizar gesto** elige un gesto haciéndolo, en lugar de buscarlo en una lista. Está al principio de:

- **Elegir gesto** y **Elegir gesto de Tareas rápidas** en la pantalla de un comando en **Comandos**. SandFly pregunta entonces si quieres asignar el gesto o reemplazar el comando que ejecuta. Consulta [](#commands-assign).
- **Elegir gesto** en la pantalla de una regla en **Gestos en elementos**. Se abre entonces la lista de categorías de comandos, con el nombre del gesto como título. Consulta [](#gestures-on-items).
- La pantalla **Gestos**, la pantalla de un perfil de gestos, la pantalla de una app en **Gestos en apps** y **Gestos** > **Tareas rápidas**. Se abre entonces la lista de comandos del gesto.
- **Gesto** en **Valores predeterminados al compartir**, en la pantalla de un comando de un script creado. SandFly pregunta entonces si quieres que sea el gesto predeterminado. Consulta [](#scripts-builder-commands).

Después de elegir **Realizar gesto**, se abre el cuadro de diálogo **Realizar gesto**. Haz el gesto. Su comando no se ejecuta.

Un gesto que no está en la lista tampoco ejecuta su comando. SandFly dice "No se puede asignar" y el nombre del gesto, y espera el siguiente gesto. Presionar dos veces activa como siempre, para que puedas activar **Cancelar**. El cuadro de diálogo se cierra después de 10 segundos sin un gesto, y SandFly dice "Ningún gesto en 10 segundos". También se cierra con **Cancelar**, el botón Atrás, otra ventana delante o al apagarse la pantalla.

Mientras el cuadro de diálogo está abierto, SandFly reconoce todos los gestos de la lista, también los que no tienen comando, como los gestos de borde, los pellizcos, deslizar y mantener, los toques en la parte posterior y agitar. **Presionar con 4 dedos en la mitad superior**, **Presionar con 4 dedos en la mitad inferior** y **Presionar 2 veces con 2 dedos, arriba y abajo** solo se reconocen mientras tienen un comando; si no, son presionar con cuatro dedos y presionar dos veces con dos dedos. Los deslizamientos con dos dedos, mientras desplazan en la app, no se pueden hacer aquí; elígelos en la lista. Los gestos del sensor de huellas dactilares solo se reconocen mientras uno de ellos tiene un comando. En un borde que es un menú de borde, se abre el menú y no se elige nada.

**Realizar gesto** solo está disponible mientras SandFly está activado.

#### Diseño de gestos {#gestures-layout}

**Diseño de gestos** elige los gestos con los que parte la pantalla **Gestos**:

- **Gestos de SandFly**: los gestos predeterminados de SandFly.
- **Gestos de VoiceOver**: los gestos de VoiceOver en iPhone, como presionar con dos dedos para pausar la voz, presionar dos veces con dos dedos para **Dictar, reproducir o pausar contenido multimedia**, deslizar con tres dedos para desplazar y presionar con tres dedos para **Decir la posición**. Los gestos que VoiceOver no tiene están en **Sin asignar**, y puedes asignarlos.
- **Gestos de BlackBerry**: gestos parecidos a los del lector de pantalla de BlackBerry 10 (BlackBerry 10 OS 10.3). No todos los gestos son iguales. Deslizar hacia la derecha y hacia la izquierda mueve según la opción de navegación, y deslizar hacia arriba y hacia abajo elige la opción de navegación siguiente y anterior, como caracteres, palabras o líneas. Deslizar hacia abajo y luego hacia la izquierda pausa la voz, deslizar hacia abajo y luego hacia la derecha inicia las Tareas rápidas, deslizar hacia abajo y luego hacia arriba dice la hora y la fecha, y deslizar hacia arriba y luego hacia abajo dice el estado. Presionar con dos dedos dice el título de la pantalla, presionar dos veces con dos dedos es **Dictar, reproducir o pausar contenido multimedia**, que contesta y finaliza llamadas, y presionar dos veces y mantener presionado con dos dedos finaliza una llamada. Deslizar con dos dedos hacia arriba y hacia abajo desplaza hacia atrás y hacia adelante, y deslizar con dos dedos hacia abajo y luego hacia la izquierda activa o desactiva la voz. Deslizar con tres dedos hacia abajo lee desde el principio, y deslizar con tres dedos hacia la derecha y hacia la izquierda desplaza hacia la izquierda y hacia la derecha. **Deslizar hacia abajo desde la parte superior izquierda** y **Deslizar hacia abajo desde la parte superior derecha** abren la configuración rápida, y los deslizamientos largos abren las notificaciones. Los gestos que el lector de pantalla de BlackBerry 10 no tiene están en **Sin asignar**, y puedes asignarlos. Consulta [](#gestures-quick-tasks). Es probable que estos gestos no te resulten familiares si no usaste BlackBerry 10, así que al elegirlos se abre el cuadro de diálogo **¿Usar los gestos de BlackBerry?**; selecciona **Usar** para confirmar. No están en el cuadro de diálogo **Elegir gestos**.

La primera vez que se inicia SandFly, se abre el cuadro de diálogo **Elegir gestos**, donde eliges **Gestos de SandFly** o **Gestos de VoiceOver**. Cada diseño conserva sus propios cambios, así que al volver a uno se restauran los gestos como los dejaste. Elegir un diseño activa **Administrar en SandFly los deslizamientos con 2 dedos** para **Gestos de VoiceOver** y **Gestos de BlackBerry**, y lo desactiva para **Gestos de SandFly**. Con **Gestos de VoiceOver** y **Gestos de BlackBerry**, **Inicio** en la pantalla de bloqueo envía un deslizamiento hacia arriba, que desbloquea el teléfono o muestra el PIN, el patrón o la contraseña. Los gestos en apps y los perfiles de gestos se aplican a todos los diseños.

#### Tareas rápidas {#gestures-quick-tasks}

**Tareas rápidas** es parecido al modo Tareas rápidas del lector de pantalla de BlackBerry 10. SandFly dice "Tareas rápidas" y, durante 3 segundos, los gestos de **Gestos** > **Tareas rápidas** ejecutan los comandos configurados ahí. De forma predeterminada, estos gestos ejecutan estos comandos:

| Gesto | Comando |
| --- | --- |
| Deslizar hacia arriba, deslizar hacia abajo | Subir el volumen, bajar el volumen |
| Deslizar hacia la derecha, deslizar hacia la izquierda | Aumentar la velocidad de habla, disminuir la velocidad de habla |
| Deslizar con dos dedos hacia arriba | Repetir la última frase dicha |
| Deslizar con dos dedos hacia abajo | Deletrear la última frase dicha |
| Presionar con dos dedos | Ocultar o mostrar la pantalla |

Cada uno de estos gestos da otros 3 segundos. Cualquier otro gesto termina las Tareas rápidas y ejecuta su propio comando. Cuando se acaba el tiempo, SandFly reproduce el sonido **Tareas rápidas finalizadas** y el teléfono vibra. En el diseño de BlackBerry, Tareas rápidas es deslizar hacia abajo y luego hacia la derecha. En otros diseños, asígnalo en la pantalla **Gestos**; está en **SandFly** en la pantalla **Comandos**.

**Gestos** > **Tareas rápidas** muestra los gestos en las categorías de la pantalla **Gestos**, salvo los toques en la parte posterior, agitar y los gestos del sensor de huellas dactilares. Los deslizamientos con dos dedos y los gestos de **2 dedos en ángulo** aparecen también con **Administrar en SandFly los deslizamientos con 2 dedos** desactivado. Activa un gesto para elegir su comando en Tareas rápidas, o usa **Realizar gesto** al principio de la pantalla; consulta [](#gestures-perform). **No está en Tareas rápidas**, al principio de la lista, saca el gesto de Tareas rápidas. **Sin asignar** hace que no haga nada mientras las Tareas rápidas están activadas. **Restablecer Tareas rápidas** vuelve a poner los gestos predeterminados. Para elegir los gestos de Tareas rápidas de un comando, usa el grupo **Tareas rápidas** del comando en la pantalla **Comandos**; consulta [](#commands-assign). Mientras están activadas las Tareas rápidas con un deslizamiento con dos dedos o un gesto en ángulo con dos dedos, SandFly toma los deslizamientos con dos dedos, también con **Administrar en SandFly los deslizamientos con 2 dedos** desactivado; un deslizamiento con dos dedos que no es una de las Tareas rápidas las termina, como los demás gestos. Consulta [](#gestures-two-finger-swipes).

#### Administrar en SandFly los deslizamientos con 2 dedos {#gestures-two-finger-swipes}

Con **Administrar en SandFly los deslizamientos con 2 dedos** desactivado, los deslizamientos con dos dedos van a la app, que se desplaza con ellos, y los cuatro deslizamientos con dos dedos de la pantalla **Gestos** muestran "no se puede personalizar", salvo mientras están activadas las Tareas rápidas con un deslizamiento con dos dedos; consulta [](#gestures-quick-tasks). Si está activado, los deslizamientos con dos dedos ejecutan los comandos que tienen asignados, y los gestos de **2 dedos en ángulo** están disponibles. En las páginas de la pantalla principal, **Desplazar hacia la izquierda** y **Desplazar hacia la derecha** envían un deslizamiento rápido con un dedo a la app de inicio, que cambia de página más rápido. Esta opción requiere Android 11 o versiones posteriores.

Cada perfil de gestos, cada app de **Gestos en apps** y cada regla de **Gestos en elementos** también tiene **Administrar en SandFly los deslizamientos con 2 dedos**, que empieza con el valor de la pantalla **Gestos**. SandFly decide al empezar cada toque: decide el primero, en el orden de **Orden de los gestos**, entre el perfil de gestos en uso, una regla cuya condición cumple el elemento enfocado y la app que se muestra, que tenga el interruptor con el valor contrario al de la pantalla **Gestos**; consulta [](#gestures-order). La pantalla de un perfil, una app o una regla muestra los deslizamientos con dos dedos y los gestos de **2 dedos en ángulo** mientras su interruptor está activado. Estos interruptores requieren el reconocimiento de gestos por SandFly; consulta [](#gestures-recognition). Con el reconocimiento de gestos de Android, el interruptor de la pantalla **Gestos** se aplica en todas partes.

En la pantalla de bloqueo y en la pantalla principal, los comandos de desplazamiento envían deslizamientos, sin importar el gesto que los ejecute. El gesto de **Desplazar hacia arriba** envía un deslizamiento hacia arriba, que desbloquea el teléfono o muestra el PIN, el patrón o la contraseña, o abre la lista de apps. En la pantalla principal, el gesto de **Desplazar hacia abajo** envía un deslizamiento hacia abajo, que abre el panel de notificaciones donde la app de inicio lo permite, y **Desplazar hacia la izquierda** y **Desplazar hacia la derecha** envían un deslizamiento por la pantalla cuando ya no quedan páginas hacia donde desplazar, como la página a la izquierda de la primera página en One UI Home. **Desplazarse hacia adelante** y **Desplazarse hacia atrás** en un deslizamiento recto hacen lo mismo que el comando de desplazamiento de la dirección de ese deslizamiento, como **Desplazar hacia arriba** para deslizar con tres dedos hacia arriba en el diseño de gestos de VoiceOver. Las listas de la app de inicio, como su lista de apps, su lista de widgets y su configuración, se desplazan como en otras apps, igual que una lista en la pantalla de bloqueo, como las notificaciones, hasta que llega a su final.

#### Opciones de tiempo {#gestures-timing}

- **Tiempo entre toques con un dedo**: cuánto espera SandFly otro toque antes de decidir que terminó un gesto de toque con un dedo, de 0.1 a 2 segundos. El valor predeterminado es 0.25 segundos. Con un tiempo más corto, presionar dos veces con un dedo responde más rápido, pero un doble toque lento puede contar como dos toques. Con un tiempo más largo, dos toques sobre un elemento dentro de ese tiempo lo activan, y los toques en esquinas y los toques simples con varios dedos esperan más. Con un tiempo mayor que 0.3 segundos, un toque simple enfoca el elemento que está bajo el dedo 0.25 segundos después de levantarlo, y un segundo toque dentro del tiempo sigue activando ese elemento. Los toques con dos o más dedos siempre permiten al menos 0.25 segundos entre toques.
- **Toque más largo con un dedo**: cuánto puede quedarse apoyado el dedo en cada toque de presionar dos veces, presionar tres veces o presionar dos veces y mantener presionado con un dedo: **Predeterminado del sistema**, 0.15, 0.2 o 0.25 segundos. El valor predeterminado, **Predeterminado del sistema**, es el tiempo de espera de toque de Android, 0.1 segundos en la mayoría de los teléfonos. Un toque que se queda apoyado más tiempo no es un toque, así que presionar dos veces con él no hace nada. Elige un tiempo más largo si el entrenador de gestos dice que el dedo se queda apoyado demasiado tiempo en un toque. Con un tiempo más largo, un dedo quieto inicia la exploración táctil solo después de ese tiempo, salvo en el teclado.
- **Tiempo de retención después de deslizar**: cuánto descansa el dedo después de un deslizamiento para un gesto de deslizar y mantener, de 0.1 a 0.5 segundos. El valor predeterminado es 0.25 segundos. Consulta [](#gestures-swipe-and-hold).
- **Ejecutar deslizar y mantener después de levantar**: los gestos de deslizar y mantener se ejecutan cuando se levanta el dedo, en lugar de cuando termina el tiempo de retención. Desactivado de forma predeterminada. Consulta [](#gestures-swipe-and-hold).
- **Explorar después de gestos que se ejecutan antes de levantar**: mover el dedo después de un gesto que se ejecuta antes de levantar explora la pantalla. Activado de forma predeterminada. Consulta [](#gestures-swipe-and-hold).
- **Tiempo para mantener presionado**: cuánto se queda apoyado el último toque de un gesto de mantener presionado antes de que se ejecute el gesto, como presionar dos veces y mantener presionado con un dedo, que mantiene presionado el elemento enfocado, **Presionar 2 veces y mantener presionado con 2 dedos** o presionar dos veces y mantener presionado en una esquina, de 0.2 a 2 segundos. El valor predeterminado, **Predeterminado del sistema**, es el tiempo de mantener presionado de Android. Mantener presionado con 2, 3 o 4 dedos dura al menos 0.25, 0.35 o 0.45 segundos. Mantener 2 dedos durante 5 segundos para desactivar SandFly no cambia.
- **Presionar dos veces y mantener presionado**: qué hace presionar dos veces y mantener presionado con un dedo. **Mantener presionado y arrastrar**, el valor predeterminado, mantiene un toque sobre el elemento enfocado mientras el dedo siga apoyado, así que mover el dedo arrastra el elemento. **Comando asignado** ejecuta el comando del gesto, **Mantener presionado**, que hace una pulsación larga sobre el elemento sin arrastrar. Mientras el control remoto pasa la entrada al otro teléfono en el modo de comandos o de pantalla, presionar dos veces y mantener presionado siempre ejecuta el comando.
- **Tiempo de inicio del gesto**: cuánto puede tardar un deslizamiento con un dedo en recorrer su primer centímetro, u 8.5 mm en los relojes, antes de que el toque pase a ser exploración táctil, de 0.15 a 2 segundos. El valor predeterminado es 0.15 segundos. Elige un tiempo más largo si los deslizamientos lentos inician la exploración táctil.
- **Tiempo entre deslizamientos de dos trazos**: cuánto tiempo después de un deslizamiento puede empezar el segundo deslizamiento de un deslizamiento de dos trazos: **Desactivado**, 0.25, 0.5, 1, 1.5 o 2 segundos. El valor predeterminado es **Desactivado**, que desactiva los deslizamientos de dos trazos y oculta sus categorías. Consulta [](#gestures-two-stroke).

Estas opciones requieren el reconocimiento de gestos por SandFly; consulta [](#gestures-recognition). **Tiempo de retención después de deslizar**, **Ejecutar deslizar y mantener después de levantar**, **Explorar después de gestos que se ejecutan antes de levantar**, **Tiempo para mantener presionado**, **Presionar dos veces y mantener presionado** y **Tiempo entre deslizamientos de dos trazos** no están en los relojes.

#### Reconocer deslizamientos antes de levantar el dedo {#gestures-swipes-before-lift}

Con **Reconocer deslizamientos antes de levantar el dedo** activado, un deslizamiento con un dedo ejecuta su comando cuando el dedo se movió 1 cm, antes de que lo levantes. Los gestos de ida y vuelta y en ángulo empiezan como un deslizamiento simple, así que esta opción desactiva y oculta las categorías **1 dedo hacia adelante y hacia atrás**, **1 dedo en ángulo**, **Deslizamientos de tres partes** y **2 dedos en ángulo**, y las categorías de deslizamientos de dos trazos con deslizamientos de ida y vuelta y en ángulo. Un deslizamiento sigue esperando a que levantes el dedo cuando el deslizar y mantener de su dirección tiene un comando, o cuando todavía es posible un gesto de borde. Está desactivado de forma predeterminada.

Si está desactivado, un deslizamiento también se ejecuta antes de levantar cuando ningún gesto que empieza en su dirección tiene un comando: ningún gesto de ida y vuelta o en ángulo, ningún deslizar y mantener de ninguno de ellos y ningún deslizamiento de tres partes. Con **Gestos de SandFly**, los gestos de ida y vuelta tienen comandos; con **Gestos de VoiceOver**, ninguno de estos gestos los tiene.

Cada perfil de gestos puede activar o desactivar esta opción para sí mismo; consulta [](#gestures-profiles). No está en los relojes.

#### Usar los gestos de navegación de Android {#gestures-android-navigation}

Con **Usar los gestos de navegación de Android** activado, los toques que empiezan en las zonas de navegación por gestos de Android, en los bordes inferior, izquierdo y derecho de la pantalla, van a Android sin exploración táctil. Los gestos de navegación de Android funcionan entonces en todas las apps, incluido SandFly: desliza hacia arriba desde abajo para **Inicio**, desliza hacia arriba desde abajo y mantén para **Apps recientes**, y desliza hacia dentro desde el borde izquierdo o derecho para **Atrás**. Un toque en estas zonas puede activar lo que está bajo el dedo sin enfocarlo antes. Android establece el tamaño de las zonas.

La opción desactiva y oculta las categorías **Bordes** y **Esquinas**, y los grupos de bordes y esquinas del entrenador de gestos. Se aplica sin importar el modo de navegación que use Android; con la navegación de tres botones, los toques en la barra de navegación van a Android sin exploración táctil. Está desactivada de forma predeterminada. Requiere Android 11 o versiones posteriores. No está en los relojes ni en los televisores.

#### Reflejar gestos en idiomas de derecha a izquierda {#gestures-mirror-rtl}

Con un idioma que se escribe de derecha a izquierda, como el hebreo o el árabe, SandFly refleja los gestos como se refleja la pantalla: deslizar hacia la izquierda ejecuta el comando de **Deslizar hacia la derecha** de la pantalla **Gestos**, deslizar hacia la derecha ejecuta el de **Deslizar hacia la izquierda**, y lo mismo se aplica a deslizar hacia la izquierda y luego hacia la derecha, deslizar hacia la derecha y luego hacia la izquierda, y el deslizar y mantener de cada uno. Deslizar hacia la izquierda entonces aumenta un valor y desplaza hacia adelante; consulta [](#reading-controls). Desactiva **Gestos** > **Reflejar gestos en idiomas de derecha a izquierda** para que cada gesto ejecute su propio comando, como con los idiomas de izquierda a derecha. Está activada de forma predeterminada y no cambia nada con los idiomas de izquierda a derecha. No está en los televisores.

### Cambiar lo que hace un gesto {#gestures-change}

1. Ve a **Gestos**.
2. Activa la categoría del gesto, como **3 dedos**, para expandirla.
3. Activa el gesto. Se abre una lista de comandos.
4. Elige un comando. **Sin asignar** hace que el gesto no haga nada.

El campo **Buscar** de arriba busca comandos por nombre o por categoría; elegir uno lo asigna. La lista empieza con **Probar el gesto** y **Sin asignar**, seguidos de las categorías de comandos. **Probar el gesto** abre el entrenador de gestos en el ejercicio del gesto; Atrás vuelve a la lista. Solo aparece en los gestos que tienen un ejercicio en el entrenador con la configuración en uso; consulta [](#gestures-trainer). Las listas de comandos de los perfiles de gestos, de las apps de **Gestos en apps**, de **Tareas rápidas** y de las reglas de **Gestos en elementos** también empiezan con **Probar el gesto**. Cada categoría aparece contraída al abrir la lista, salvo la que tiene el comando que ejecuta ahora el gesto, que aparece expandida con el foco en ese comando. Para buscar un gesto por el comando que ejecuta, usa **Buscar** arriba de la pantalla **Gestos**.

También puedes darle un gesto a un comando desde la pantalla **Comandos**; consulta [](#commands).

### Restablecer los gestos {#gestures-reset}

**Gestos** > **Restablecer la configuración de gestos** vuelve a poner cada gesto del diseño de gestos en uso en su comando predeterminado, después del cuadro de diálogo **¿Quieres restablecer los gestos?**. Elige **Restablecer** para confirmar. Los gestos en apps, los perfiles de gestos y las demás opciones de la pantalla no cambian.

### Exportar e importar gestos {#gestures-files}

**Gestos** > **Exportar a archivo** guarda cada gesto del diseño de gestos en uso en un archivo de elementos, como un perfil de gestos con el nombre del diseño, como **Gestos de SandFly**. Cada gesto del archivo tiene su comando, así que el archivo se puede compartir o importar como perfil en **Gestos** > **Perfiles de gestos**.

**Gestos** > **Importar desde archivo** abre el cuadro de diálogo **¿Quieres reemplazar los gestos?**. Elige **Importar desde archivo** y luego elige el archivo. Los gestos del primer perfil de gestos del archivo reemplazan los del diseño de gestos en uso. Los gestos que el archivo omite, o que pone en **Predeterminado**, no cambian. Los demás perfiles de gestos del archivo no se importan; los demás elementos, como las macros, sí. Consulta [](#profiles-item-files).

### Gestos en apps {#gestures-in-apps}

Un gesto o una combinación de teclas puede ejecutar otro comando en una app, mientras esa app está en primer plano. En el panel de notificaciones, la configuración rápida y la pantalla de bloqueo, se aplican los gestos de la app IU del sistema. La ampliación y otras ventanas de la IU del sistema sobre una app que no reciben entrada dejan esa app en primer plano.

Para agregar gestos para una app:

1. Ve a **Gestos** > **Gestos en apps**.
2. Elige **Agregar app** y elige la app.
3. Cambia los gestos que quieras, como en la pantalla **Gestos**. Los gestos están en las categorías de la pantalla **Gestos**, contraídas cada vez que se abre la pantalla. **Realizar gesto**, al principio de la pantalla de la app, abre la lista de comandos del gesto que hagas; consulta [](#gestures-perform).

Cada gesto en la pantalla de la app está en **Predeterminado** al principio, y ejecuta su comando de la pantalla **Gestos**. Un gesto con un comando ejecuta ese comando en la app; **Sin asignar** hace que no haga nada en la app. La lista de comandos tiene **Predeterminado** primero, que saca el gesto de la app. La pantalla de la app también tiene **Ejecutar deslizar y mantener después de levantar** y **Explorar después de gestos que se ejecutan antes de levantar** para sus gestos, consulta [](#gestures-swipe-and-hold), y **Administrar en SandFly los deslizamientos con 2 dedos** para la app, consulta [](#gestures-two-finger-swipes). En **Combinaciones de teclas**, **Agregar combinación de teclas** graba teclas para la app de la misma manera; consulta [](#keyboards). **Quitar app** quita todos los gestos y combinaciones de teclas de la app, después de que lo confirmes cuando hay más de uno.

El comando **Gestos de esta app** abre la pantalla de la app que está en primer plano, para que puedas agregar un gesto mientras usas la app.

La categoría **Macros** de la pantalla de una app muestra las macros que se ejecutan solo en esa app; consulta [](#macros). **Agregar macro** pide un nombre, crea una macro que se ejecuta solo en la app, agrega la app a **Gestos en apps** y abre la pantalla de la macro. Cada macro abre su pantalla y muestra los gestos y las combinaciones de teclas que la ejecutan mientras la app está en primer plano: los de la pantalla de la app, y los definidos en otros lugares que la app no cambia. Define los gestos de una macro en **Gestos y combinación de teclas** en la pantalla de la macro; consulta [](#commands-assign). **Quitar app** no borra las macros de la app.

**Exportar a archivo** e **Importar desde archivo** guardan los gestos de las apps en un archivo y los vuelven a leer; consulta [](#api-item-files). **Directorio de SandFly** muestra los gestos y las combinaciones de teclas de apps que subieron los usuarios de SandFly; en la pantalla de una app, los de esa app. **Subir al directorio de SandFly**, en la pantalla de una app, sube sus gestos y combinaciones de teclas, con las macros que ejecutan. Consulta [](#profiles-item-directory). De forma predeterminada, los perfiles de gestos, los scripts y los gestos en elementos van antes que los gestos en apps; consulta [](#gestures-order).

### Gestos en elementos {#gestures-on-items}

Un gesto puede ejecutar otro comando mientras el elemento enfocado cumple una condición, como un botón con un ID de recurso, los elementos de una lista en una app o los elementos del panel de notificaciones. Cada regla de **Gestos** > **Gestos en elementos** tiene una condición, **Se aplica cuando**, y gestos que ejecutan otros comandos mientras se cumple. Un gesto que no está en ninguna regla del elemento enfocado ejecuta lo que ejecuta en la app o en la pantalla **Gestos**. De forma predeterminada, los perfiles de gestos y los scripts van antes que las reglas; consulta [](#gestures-order).

Para agregar una regla para un elemento:

1. Mueve el foco al elemento.
2. Ejecuta el comando **Gestos para este elemento**, o abre el menú de SandFly y elige **Gestos para este elemento**. Está desactivado en el menú de SandFly de forma predeterminada; consulta [](#commands-edit-menu).
3. Se abre la pantalla de la regla, con el nombre de la descripción, el texto o el ID de recurso del elemento. Si una regla tiene la misma condición, se abre su pantalla en lugar de una nueva.
4. En **Gestos**, elige **Agregar gesto** y luego una categoría de la pantalla **Gestos** y un gesto de ella, o elige **Realizar gesto** y haz el gesto. Consulta [](#gestures-perform).
5. Elige una categoría de comandos y luego un comando. **Sin asignar** hace que el gesto no haga nada sobre el elemento. **Probar el gesto**, al principio, abre el entrenador de gestos en el ejercicio del gesto; Atrás vuelve a la lista.

La condición de la nueva regla tiene estas pruebas:

- **Aplicación en primer plano**, con la app del elemento, cuando el elemento está en una ventana de app. Los elementos del panel de notificaciones, la barra de estado y la barra de navegación están en ventanas de la IU del sistema y no reciben esta prueba.
- **Elemento enfocado**, con el ID de recurso del elemento como expresión regular que solo coincide con ese ID. Un elemento sin ID de recurso recibe su descripción, o si no su texto, en lugar del ID.
- **El foco está dentro de un elemento**, con el ID de recurso de la lista en la que está el elemento, cuando está en una lista con ID de recurso.

Para agregar una regla sin un elemento, ve a **Gestos** > **Gestos en elementos**, elige **Agregar regla** y escribe un nombre, o deja el nombre sugerido. Luego elige **Se aplica cuando** y agrega pruebas.

La pantalla de una regla tiene:

- **Se aplica cuando**: la condición. Sus pruebas pueden ser **Elemento enfocado**, **El foco está dentro de un elemento**, **Aplicación en primer plano**, **Teclado visible** y **Pantalla bloqueada**, y se agregan y cambian como en las macros. Consulta [](#macros-conditions). Una regla sin pruebas no se aplica en ningún lugar.
- **Cambiar nombre**, **Mover hacia arriba**, **Mover hacia abajo** y **Eliminar regla**.
- **Ejecutar deslizar y mantener después de levantar** y **Explorar después de gestos que se ejecutan antes de levantar** para los gestos de la regla. Consulta [](#gestures-swipe-and-hold).
- **Administrar en SandFly los deslizamientos con 2 dedos** mientras se cumple la condición. Consulta [](#gestures-two-finger-swipes).
- **Gestos**: **Agregar gesto**, y cada gesto de la regla con su comando. Activa un gesto para **Elegir comando** y **Quitar**.

Puede haber hasta 100 reglas. Cuando más de una regla del elemento enfocado tiene un gesto, decide la regla que está más arriba en la lista. Para encontrar los ID de recurso de un elemento y de los elementos que lo rodean, usa **Inspeccionar elemento enfocado**; consulta [](#macros-inspect). Para limitar una regla de un botón de la barra de navegación a la barra de navegación, agrega **El foco está dentro de un elemento** con el ID de recurso de la barra, en **Buscar en** > **ID de recurso**.

### Perfiles de gestos {#gestures-profiles}

Un perfil de gestos es un conjunto de gestos que ejecutan otros comandos mientras el perfil está en uso. **Predeterminado** es ningún perfil.

SandFly trae tres perfiles de gestos, **Navegación por texto**, **Navegación de objetos** y **Controles de lectura**, salvo en relojes y televisores. Puedes cambiarlos o eliminarlos; SandFly no vuelve a agregar los eliminados. Los tres tienen **Reconocer deslizamientos antes de levantar el dedo** desactivado.

| Gesto | Navegación por texto | Navegación de objetos | Controles de lectura |
| --- | --- | --- | --- |
| Deslizar hacia la derecha o hacia la izquierda | Carácter siguiente o anterior | Mover al primer objeto contenido o al objeto contenedor | Mover el control de lectura hacia abajo o hacia adelante, o hacia arriba o hacia atrás |
| Deslizar hacia abajo o hacia arriba | Línea siguiente o anterior | Mover al objeto siguiente o anterior | Control de lectura siguiente o anterior |
| Deslizar hacia la derecha y luego hacia la izquierda, o hacia la izquierda y luego hacia la derecha | Palabra siguiente o anterior | Predeterminado | Predeterminado |
| Deslizar hacia la derecha y luego hacia abajo, o hacia la izquierda y luego hacia arriba | Párrafo siguiente o anterior | Predeterminado | Predeterminado |
| Deslizar hacia arriba y luego hacia abajo, o hacia abajo y luego hacia arriba | Principio o final del texto | Predeterminado | Predeterminado |
| Deslizar hacia arriba y luego hacia la derecha | Iniciar o finalizar el modo de selección | Predeterminado | Predeterminado |
| Deslizar hacia la derecha y luego hacia arriba | Copiar | Predeterminado | Predeterminado |
| Deslizar hacia la izquierda y luego hacia abajo | Usar el perfil de gestos Predeterminado | Usar el perfil de gestos Predeterminado | Usar el perfil de gestos Predeterminado |

Con **Controles de lectura**, desliza hacia abajo o hacia arriba para seleccionar un control de lectura, como **Caracteres** o **Velocidad de habla**, y luego desliza hacia la derecha o hacia la izquierda para moverte con él o cambiarlo. Deslizar hacia la derecha aumenta un valor y deslizar hacia la izquierda lo disminuye; consulta [](#reading-controls). Para moverte por elemento en este perfil, agrega **Navegación predeterminada** a los controles de lectura; consulta [](#reading-kinds).

En un perfil de gestos, los comandos que mueven por carácter, palabra, línea, oración o párrafo se quedan en el elemento enfocado: después del principio o el final de su texto, cada deslizamiento reproduce el sonido **Acción completada o final alcanzado**. Para ir a otro elemento, usa otro perfil de gestos o toca la pantalla. El texto que SandFly no puede recorrer pasa al elemento siguiente o anterior, como con los controles de lectura.

Para agregar un perfil de gestos:

1. Ve a **Gestos** > **Perfiles de gestos**.
2. Elige **Agregar perfil de gestos** y escribe un nombre, o deja el nombre sugerido.
3. Abre el perfil y cambia los gestos que quieras, como en la pantalla **Gestos**. **Realizar gesto**, al principio de la pantalla del perfil, abre la lista de comandos del gesto que hagas; consulta [](#gestures-perform).

Cada gesto de un perfil está en **Predeterminado** al principio, y ejecuta lo que ejecuta sin el perfil: su comando en la pantalla **Gestos**, en **Gestos en apps**, en **Gestos en elementos** o en un script. Un gesto con un comando ejecuta ese comando, de forma predeterminada antes que los scripts, los gestos en elementos y los gestos en apps; consulta [](#gestures-order). La lista de comandos tiene **Predeterminado** primero.

La pantalla **Perfiles de gestos** también tiene **Importar desde archivo**, **Exportar a archivo**, que guarda todos los perfiles, y **Directorio de SandFly**, con los perfiles de gestos que subieron los usuarios de SandFly. Consulta [](#profiles-item-files). La pantalla de un perfil también tiene **Cambiar nombre**, **Mover hacia arriba**, **Mover hacia abajo**, **Exportar a archivo**, **Subir al directorio de SandFly** y **Borrar perfil de gestos**, y sus propios interruptores **Reconocer deslizamientos antes de levantar el dedo**, **Ejecutar deslizar y mantener después de levantar**, **Explorar después de gestos que se ejecutan antes de levantar** y **Administrar en SandFly los deslizamientos con 2 dedos**, que siguen a la pantalla **Gestos** hasta que los cambies.

Para cambiar el perfil en uso:

- **Gestos** > **Perfiles de gestos** > **Perfil de gestos en uso**.
- El elemento **Perfil de gestos** del menú de SandFly y el control de lectura **Perfil de gestos**, que aparecen mientras existe un perfil. El control de lectura está desactivado de forma predeterminada.
- Los comandos **Elegir perfil de gestos**, **Perfil de gestos siguiente** y **Perfil de gestos anterior**, y **Usar el perfil de gestos** para cada perfil y para **Predeterminado**. Puedes asignarlos a gestos, incluidos los gestos de un perfil, y a combinaciones de teclas.

SandFly dice el nombre del perfil cuando cambia. Siguiente y anterior recorren **Predeterminado** y luego los perfiles en el orden de la pantalla **Perfiles de gestos**. Los perfiles no cambian los gestos del sensor de huellas dactilares ni las combinaciones de teclas. Los perfiles de configuración, que cambian otras opciones, se describen en [](#profiles).

### Orden de los gestos {#gestures-order}

Cuando más de uno entre el perfil de gestos en uso, un script en ejecución, **Gestos en elementos** y **Gestos en apps** le da un comando a un gesto, lo ejecuta el primero de ellos en **Gestos** > **Orden de los gestos**. La pantalla **Gestos** va después de todos ellos. El orden predeterminado es **Perfiles de gestos**, **Scripts**, **Gestos en elementos**, **Gestos en apps**.

Cada elemento tiene **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final** y **Mover antes de…**, y se puede arrastrar. El gesto asignado a **Activar o desactivar todos los scripts** no se les da a los scripts.

### Lista de gestos {#gestures-list}

El comando **Lista de gestos** abre una lista de los gestos que ejecutan un comando, por las categorías de la pantalla **Gestos**, cada uno con su comando, como "Deslizar hacia arriba y luego hacia la derecha: Leer desde el principio". Con un perfil de gestos en uso, los gestos del perfil reemplazan los de la pantalla **Gestos**, y el título de la lista nombra el perfil. El comando **Lista de gestos de esta aplicación** muestra solo los gestos de la app en primer plano en **Gestos en apps**, incluidos los gestos en **Sin asignar**; si la app no tiene ninguno, SandFly dice "No hay gestos en esta app". Activa un gesto en cualquiera de las dos listas para cerrar la lista y ejecutar su comando en la app. Los dos comandos están en la categoría **SandFly** y no tienen gesto de forma predeterminada.

### Accesos directos de apps {#gestures-app-shortcuts}

La categoría de comandos **Accesos directos de apps** muestra los accesos directos que aparecen al mantener presionado el ícono de una app en la pantalla principal, como un mensaje nuevo, y los accesos directos que agregas en la pantalla **Accesos directos de apps**. Los accesos directos que una app agrega mientras se ejecuta, como las conversaciones recientes, y los que solo puede abrir la app de la pantalla principal aparecen solo a partir de Android 12, con Shizuku iniciado mediante adb o la depuración inalámbrica, o con root. Una lista de comandos los lee cada vez que se abre. Puedes asignarlos a gestos, menús de borde y combinaciones de teclas.

Para agregar un acceso directo que una app crea para la pantalla principal, como un contacto o una macro de otra app:

1. Ve a **Gestos** > **Accesos directos de apps**.
2. Elige **Agregar acceso directo de app** y elige el tipo de acceso directo.
3. Completa la pantalla que abre la app.

El acceso directo se agrega a la lista, donde puedes cambiarle el nombre o eliminarlo. Consulta [](#commands) para ver los comandos que abren apps y accesos directos.

### Practicar los gestos {#gestures-practice}

**Gestos** > **Practica los gestos** abre una página donde puedes probar cualquier gesto. SandFly dice qué hace el gesto en lugar de ejecutarlo. El comando **Practica los gestos** abre la misma página.

### Entrenador de gestos {#gestures-trainer}

**Gestos** > **Entrenador de gestos** y **Ayuda y comentarios** > **Entrenador de gestos** miden los gestos según los límites que usa SandFly con tu configuración. Requiere Android 13 o versiones posteriores y no está en los relojes ni en los televisores.

1. Elige un grupo, como **Un dedo**, **Menús de borde** o **Presionar la parte posterior**.
2. Lee la descripción del gesto y elige **Iniciar**.
3. Haz el gesto 3 veces. Se dice el resultado de cada intento.

Mientras se toman los intentos, cada toque es un intento, y los gestos no ejecutan comandos. Un toque que Android cancela antes de levantarse, como hace Android con un toque que toma por la palma de la mano, no es un gesto, y el resultado del intento lo indica. Después del último intento, la pantalla muestra las mediciones de cada intento, qué cambiar y las opciones que cambian los límites, con un botón para cada una. **Repetir** vuelve a tomar los intentos, **Siguiente ejercicio** pasa al gesto siguiente y **Contenido** muestra los ejercicios del grupo.

**Estadísticas**, en los resultados y en la lista de grupos, muestra los intentos hechos desde que se abrió el entrenador, por tipo de gesto y cantidad de dedos: la cantidad de intentos y de intentos reconocidos, y el tiempo más corto, el mediano y el más largo desde que se apoya el primer dedo hasta que se levanta el último. En los gestos de varios toques, como presionar dos veces, también da el tiempo de cada toque. Las estadísticas se borran cuando se cierra el entrenador.

**Mantener presionado y hacer un gesto** tiene un ejercicio por cada gesto de mantener, con el dedo apoyado en cualquier lugar. **Mantener en una mitad o un cuarto y hacer un gesto** tiene un ejercicio por cada mitad y cuarto de la pantalla: un toque con un dedo mientras el dedo se mantiene ahí. **Probar el gesto** en un gesto de mantener en una mitad o un cuarto abre ese grupo con el gesto en lugar del toque de su mitad o cuarto. En el entrenador, SandFly reconoce el gesto de mantener del ejercicio sin un comando. Los resultados indican cuándo los otros dedos se apoyaron demasiado pronto después del dedo apoyado, cuándo el dedo apoyado se levantó antes de que terminaran los otros dedos y cuándo estaba en otra mitad u otro cuarto.

Un grupo omite los gestos que tu configuración desactiva, e indica qué opción. El grupo **Menús de borde** practica los menús de los bordes izquierdo y derecho. Un borde sin menú de borde se practica con elementos de muestra, que no ejecutan comandos. Un menú de borde con **Deslizar hacia dentro desde el borde** activado se practica deslizando hacia dentro desde el borde, y **Deslizamientos desde los bordes** omite los deslizamientos hacia dentro desde ese borde.
