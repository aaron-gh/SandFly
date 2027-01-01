## Pantalla, recientes y configuración rápida {#display}

**Pantalla**, en la configuración de SandFly, controla el indicador de enfoque, las animaciones de la pantalla, el brillo de la pantalla mientras SandFly está desactivado y el fondo de pantalla de SandFly. Este capítulo también trata cómo ocultar la pantalla, el brillo de la pantalla, la vista de apps recientes de SandFly (**Recientes**), la pantalla dividida y el panel de configuración rápida de SandFly (**Configuración rápida**).

### Cambiar el indicador de enfoque {#display-focus-indicator}

El indicador de enfoque es el borde que SandFly dibuja alrededor del elemento que tiene el foco de accesibilidad. Sus opciones están en **Pantalla** > **Indicador de enfoque**, en Android 12 y versiones posteriores:

- **Mostrar el indicador de enfoque**: dibuja el borde. Activado de forma predeterminada.
- **Bordes anchos**: dibuja un borde más ancho.
- **Color**: el color del borde: **Predeterminado**, **Rojo**, **Naranja**, **Amarillo**, **Verde**, **Azul** o **Gris**.

El comando **Mostrar el indicador de enfoque**, del grupo de comandos **SandFly**, activa o desactiva el indicador de enfoque. Consulta [](#commands).

### Desactivar las animaciones {#display-animations}

**Pantalla** > **Desactivar animaciones** desactiva las animaciones de las ventanas en todo el teléfono, para que SandFly lea antes las pantallas nuevas. Está activado de forma predeterminada. SandFly desactiva las animaciones en Android 13 y versiones posteriores, y las deja como estaban cuando desactivas la opción o desactivas SandFly.

### Ocultar la pantalla {#display-hide-screen}

Ocultar pantalla pone la pantalla en negro, incluida la barra de navegación, para que las personas cerca de ti no vean lo que hay en ella. SandFly y las apps siguen funcionando como siempre.

Para ocultar la pantalla:

1. Abre el menú de SandFly. Consulta [](#commands).
2. Selecciona **Ocultar o mostrar la pantalla**.
3. En el cuadro de diálogo **¿Quieres ocultar la pantalla?**, selecciona **Aceptar**.

SandFly dice "Pantalla oculta" y reproduce un sonido. Para volver a mostrar la pantalla, selecciona otra vez **Ocultar o mostrar la pantalla** en el menú de SandFly. SandFly dice "Mostrando pantalla".

También puedes ocultar y mostrar la pantalla con:

- El comando **Ocultar o mostrar la pantalla**, del grupo de comandos **SandFly**, que puedes asignar a un gesto o a una combinación de teclas. Consulta [](#commands).
- El control de lectura **Ocultar pantalla**, desactivado de forma predeterminada. Actívalo en **Controles de lectura** y luego desliza hacia arriba o hacia abajo para ocultar o mostrar la pantalla.

Para que el cuadro de diálogo no se abra cada vez, desactiva **Mostrar esta advertencia siempre** en el cuadro de diálogo. A partir de entonces, SandFly solo dice "Pantalla oculta", sin las instrucciones para volver a mostrar la pantalla.

Mientras la pantalla está oculta, SandFly pone la pantalla en su brillo más bajo.

Nota: La pantalla sigue oculta después de que SandFly se reinicia, salvo cuando SandFly se desactivó menos de 10 segundos después de ocultar la pantalla: en el inicio siguiente, SandFly desactiva Ocultar pantalla y dice "Ocultar pantalla está desactivado. SandFly se desactivó justo después de ocultar la pantalla.". Ocultar pantalla no está disponible mientras el teléfono está bloqueado. Antes de Android 14, las descripciones de imágenes no están disponibles mientras la pantalla está oculta.

Para cambiar los sonidos que se reproducen al ocultar y mostrar la pantalla, consulta [](#sound). Para que SandFly diga "Pantalla oculta" cuando se enciende la pantalla, consulta [](#verbosity).

### Mantener la pantalla encendida {#display-keep-screen-on}

El comando **Mantener la pantalla encendida o permitir que se apague**, del grupo de comandos **SandFly**, evita que la pantalla se apague cuando se cumple el tiempo de espera de la pantalla de Android, y vuelve a activar ese tiempo de espera. SandFly dice "Pantalla siempre encendida" o "Tiempo de espera de la pantalla permitido". Asigna el comando a un gesto, a una combinación de teclas, a una pulsación de una tecla de volumen, a Quick Tasks o al menú de SandFly; consulta [](#commands).

Mientras la pantalla se mantiene encendida, el botón de encendido sigue apagando la pantalla. En la pantalla de bloqueo, la pantalla se apaga como siempre; después de desbloquear el dispositivo, la pantalla vuelve a mantenerse encendida hasta que ejecutas el comando otra vez, pausas SandFly o desactivas SandFly. No hace falta ningún permiso.

### Cambiar el brillo de la pantalla {#display-brightness}

El control de lectura **Brillo** cambia el brillo de la pantalla del sistema, incluso mientras la pantalla está oculta. Está activado de forma predeterminada en **Controles de lectura**.

1. Desliza hacia arriba o hacia abajo para elegir el control de lectura, hasta que SandFly diga "Brillo". Consulta [](#reading).
2. Desliza hacia arriba para aumentar el brillo de la pantalla, o hacia abajo para bajarlo.

Cada paso cambia el brillo en un 10 por ciento del control deslizante de brillo del sistema, y SandFly dice el nuevo nivel, por ejemplo: "Brillo 40 por ciento.". SandFly necesita el permiso **Modificar la configuración del sistema** para cambiar el brillo, y la primera vez abre la pantalla de Android para permitirlo. Mientras el brillo automático está activado, SandFly dice "Desactiva el brillo automático para cambiar el brillo.".

Cuando el brillo está por debajo del 10 por ciento, SandFly lo sube al desactivar o pausar SandFly, para que se pueda ver la pantalla, y lo restablece cuando SandFly vuelve a funcionar. El nivel al que lo sube es el que tenía la pantalla antes de que el control de lectura **Brillo** o el control deslizante de brillo de la configuración rápida de SandFly lo bajara por última vez, o si no, la mitad del control deslizante de brillo del sistema. Si cambias el brillo mientras SandFly está desactivado, SandFly deja tu nivel. Para mantener el brillo como está, desactiva **Pantalla** > **Subir el brillo mientras SandFly está desactivado o en pausa**. Está activado de forma predeterminada. No cambia nada mientras el brillo automático está activado, ni sin el permiso **Modificar la configuración del sistema**.

### Usar SandFly como fondo de pantalla {#display-wallpaper}

Algunos teléfonos, como los de Vivo, detienen SandFly en segundo plano aunque esté excluido de la optimización de batería. Android mantiene en ejecución el fondo de pantalla actual y lo reinicia si se detiene. SandFly tiene un fondo de pantalla animado que se ejecuta dentro de SandFly, así que en estos teléfonos SandFly sigue en ejecución mientras es el fondo de pantalla.

1. Ve a **Pantalla** > **Usar SandFly como fondo de pantalla**.
2. En la pantalla de fondos de pantalla de Android que se abre, establece el fondo de pantalla.

Mientras SandFly es el fondo de pantalla, la opción dice "SandFly es el fondo de pantalla". El fondo de pantalla es negro. Para mostrar una imagen, ve a **Pantalla** > **Imagen del fondo de pantalla** y elige una imagen. SandFly dice "Se estableció la imagen de fondo" o "No se puede usar esta imagen".

Estas opciones solo están en teléfonos y tablets.

### Recientes de SandFly {#display-overview}

Recientes de SandFly muestra las apps recientes en una columna o una cuadrícula que SandFly lee en orden. Se abre en lugar de la vista de recientes del sistema cuando activas **Recientes** > **Usar Recientes de SandFly**. La opción está desactivada de forma predeterminada.

Con Shizuku o root, Recientes de SandFly muestra las apps recientes del sistema. Consulta [](#updates). Sin ellos, muestra las últimas 20 apps que pasaron al frente desde que se inició SandFly, y abre la app que elijas. Las apps que no tienen ícono en la pantalla principal no están en esta lista, y una app del perfil de trabajo se abre en el perfil personal. SandFly guarda la lista en el dispositivo, solo en memoria, y la borra cuando desactivas SandFly. Mientras haya menos de dos apps en la lista, se abre la vista de recientes del sistema, y SandFly dice "Shizuku no se está ejecutando" o "Shizuku no permite SandFly". En la pantalla de bloqueo, se abre la vista de recientes del sistema.

Las demás opciones de **Recientes** son:

- **Aplicación más reciente abajo**: muestra la app más reciente al final y abre la lista desplazada hasta el final. Desactivado de forma predeterminada.
- **Columnas**: 1 muestra una lista. 2, 3 o 4 muestran una cuadrícula con esa cantidad de columnas. El valor predeterminado es 1.

Estas opciones no están en los televisores.

#### Usar Recientes {#display-overview-use}

Con **Usar Recientes de SandFly** activado, el comando **Recientes**, de **Acciones del sistema**, abre Recientes de SandFly en lugar de la vista de recientes del sistema. Recientes de SandFly también se abre sobre la vista de recientes del sistema cuando la abres con el gesto de navegación o con el botón Recientes.

En Recientes:

- Presiona dos veces una app para cambiar a ella.
- Abre el menú Acciones de una app para usar **Cerrar**, **Pantalla dividida** e **Información de la app**. **Pantalla dividida** muestra la app en pantalla dividida junto a la app desde la que se abrió Recientes. **Información de la app** abre la página de información de la app de Android.
- En un teclado físico, presiona Suprimir para cerrar la app enfocada.
- **Cerrar todo**, abajo a la izquierda, cierra todas las apps recientes.
- **Recientes del sistema**, abajo a la derecha, abre la vista de recientes del sistema.

**Cerrar**, **Pantalla dividida**, la tecla Suprimir y **Cerrar todo** necesitan Shizuku o root.

Ejecuta el comando **Recientes** otra vez mientras Recientes está abierto para cambiar a la app anterior. El comando **Recientes del sistema** abre la vista de recientes del sistema aunque **Usar Recientes de SandFly** esté activado.

#### Cambiar entre apps recientes {#display-switch-apps}

Estos comandos están en **Acciones del sistema** y no están asignados de forma predeterminada. Consulta [](#commands).

- **Aplicación anterior**: abre la app que usaste antes de la actual. Ejecútalo otra vez para retroceder más. SandFly dice el nombre de cada app y "No hay aplicación anterior" al final de la lista.
- **Aplicación siguiente**: avanza otra vez, después de **Aplicación anterior**. SandFly dice "No hay aplicación siguiente" en la app más reciente.
- **Ir a la última aplicación usada**: cambia a la app que usaste antes de la actual. Ejecútalo otra vez para volver.

El orden de las apps se mantiene hasta que vas a la pantalla principal o abres una app de otra forma. Entonces, la app que está al frente pasa a ser la más reciente.

Sin Shizuku ni root, los comandos usan la lista de apps que se describe en [](#display-overview). Cuando esa lista no tiene una app anterior, por ejemplo, después de que se inicia SandFly, **Aplicación anterior** e **Ir a la última aplicación usada** abren la vista de recientes del sistema y cambian ahí a la app anterior.

**Aplicación anterior** se llamaba **Aplicación más antigua** en algunas versiones, y **Aplicación siguiente** se llamaba **Aplicación más reciente**. Los gestos, las combinaciones de teclas y los comandos por voz que usan esos nombres siguen funcionando.

Con **Usar Recientes de SandFly** activado y Shizuku en ejecución, Alt+Tab en un teclado físico cambia de app sin abrir ninguna ventana:

1. Mantén presionada Alt y presiona Tab. SandFly dice el nombre de la app anterior a la actual.
2. Presiona Tab otra vez para ir a apps más antiguas, o Mayús+Tab para volver.
3. Suelta Alt para cambiar a la app que dijo SandFly. Para quedarte en la app actual, presiona Escape antes de soltar Alt.

Alt+Tab no está disponible cuando Alt es la tecla SandFly. Consulta [](#keyboards).

Las pantallas de SandFly, como la configuración de SandFly, salen de las apps recientes cuando vas a la pantalla principal después de usar otra app. En muchos teléfonos, **Cerrar todo** en las apps recientes del sistema termina todas las apps que cierra, lo que terminaría SandFly hasta que Android lo vuelva a iniciar. Una pantalla de SandFly que fue la última app usada se queda, al igual que las ventanas que abren los scripts y las pantallas para editar texto, como una respuesta a una notificación. No en relojes ni televisores.

#### Pantalla dividida {#display-split-screen}

Para abrir dos apps en pantalla dividida, usa **Pantalla dividida** en el menú Acciones de una app en Recientes de SandFly. Consulta [](#display-overview-use).

Mientras se muestra la pantalla dividida, el menú de SandFly tiene un elemento **Pantalla dividida**, con **Ir al divisor** y las acciones del divisor, como sus tamaños e intercambiar las apps. El comando **Pantalla dividida**, de **Acciones del sistema**, abre el mismo menú y dice "No está en pantalla dividida" cuando no se muestra ninguna pantalla dividida. En pantalla dividida, la tecla Atrás y las teclas que escribes van a la app en la que moviste el foco por última vez.

### Panel de configuración rápida de SandFly {#display-quick-settings}

El panel de configuración rápida de SandFly es una cuadrícula de interruptores, controles deslizantes y botones que tú eliges y ordenas. Se abre en lugar de la configuración rápida del sistema cuando activas **Configuración rápida** > **Usar la configuración rápida de SandFly**. La opción está desactivada de forma predeterminada.

#### Usar el panel de configuración rápida {#display-quick-settings-use}

El comando **Configuración rápida**, de **Acciones del sistema**, abre el panel. El botón **Configuración rápida** de la lista de notificaciones de SandFly también lo abre. Consulta [](#notifications). En la pantalla de bloqueo, se abre la configuración rápida del sistema.

En el panel:

- SandFly dice la fila y la columna de cada elemento, su nombre y su estado, por ejemplo, a qué está conectado el Wi-Fi.
- Presiona dos veces un interruptor para activarlo o desactivarlo. Presiona dos veces un elemento con pocos valores, como **Modo de sonido** o **Tiempo de espera de la pantalla**, para pasar al valor siguiente.
- Desliza hacia arriba o hacia abajo sobre un control deslizante, como **Brillo** o **Volumen multimedia**, para moverlo un paso.
- Presiona dos veces y mantén presionado un elemento, o usa su acción **Abrir configuración**, para abrir su configuración de Android.
- **Editar** abre la pantalla para elegir los elementos. Consulta [](#display-quick-settings-edit).
- **Configuración rápida del sistema** abre la configuración rápida del sistema.

El comando **Configuración rápida del sistema** abre la configuración rápida del sistema aunque **Usar la configuración rápida de SandFly** esté activado.

Android solo deja que el sistema y el shell cambien algunas opciones. Con Shizuku en ejecución, SandFly activa y desactiva por sí mismo el Wi-Fi, el Bluetooth, los datos móviles, el hotspot, el modo avión, la ubicación, la NFC, el ahorro de batería, el tema oscuro, el ahorro de datos y el acceso al micrófono y a la cámara, y se otorga los permisos que necesita para los demás controles. Sin Shizuku, estos interruptores abren su configuración de Android. Consulta [](#updates).

SandFly activa los mosaicos de apps y del sistema en la configuración rápida del sistema: la abre, activa el mosaico, la cierra sin leerla y luego dice el nuevo estado del mosaico. Sin Shizuku, un mosaico solo funciona si está en la configuración rápida del sistema, y SandFly dice "<nombre> no está en la configuración rápida del sistema" cuando no encuentra el mosaico. Con Shizuku en ejecución, SandFly primero agrega un mosaico de app a la configuración rápida del sistema cuando no está ahí, y lo activa a través de Shizuku cuando no lo encuentra ahí.

#### Elegir qué muestra el panel {#display-quick-settings-edit}

Ve a **Configuración rápida** > **Panel de configuración rápida**, o selecciona **Editar** en el panel. La pantalla muestra los elementos del panel, cada uno con su fila y su columna.

- **Agregar control**: muestra los controles de SandFly que no están en el panel: Wi-Fi, Bluetooth, datos móviles, hotspot, modo avión, ahorro de datos, No interrumpir, modo de sonido, linterna, brillo de la linterna, ubicación, girar automáticamente, ahorro de batería, tema oscuro, Luz nocturna, Atenuación extra, inversión de colores, corrección de colores, NFC, acceso al micrófono, acceso a la cámara, brillo, brillo automático, tiempo de espera de la pantalla, tamaño de fuente, tamaño de la pantalla, multimedia, salida multimedia, los volúmenes multimedia, de llamada, de tono, de notificaciones, de alarma, de accesibilidad y del sistema, próxima alarma, batería, Configuración y menú de encendido. Los controles que el teléfono no tiene no aparecen.
- **Agregar mosaico de aplicación**: muestra los mosaicos de configuración rápida que ofrecen las apps instaladas.
- **Agregar mosaico del sistema**: muestra los mosaicos de la configuración rápida del sistema. Un mosaico del sistema para el que SandFly tiene un control, como Hotspot, se agrega como ese control. Con Shizuku en ejecución, SandFly se otorga DUMP y el acceso a los datos de uso y lee la lista del sistema; si no, revisa la configuración rápida del sistema, lo que tarda unos segundos.
- **Columnas**: la cantidad de columnas de la cuadrícula, de 1 a 4. El valor predeterminado es 2.

Para mover o quitar un elemento, presiónalo dos veces o usa sus acciones:

- **Mover**: muestra las celdas de la cuadrícula. El elemento ocupa la celda que elijas, y los elementos que están en medio se mueven una celda para hacerle lugar. SandFly dice cuántos elementos se movieron.
- **Quitar**: quita el elemento del panel.

De forma predeterminada, el panel tiene Wi-Fi, Bluetooth, datos móviles, modo avión, No interrumpir, modo de sonido, linterna, ubicación, girar automáticamente, ahorro de batería, brillo, volumen multimedia, volumen de tono, volumen de accesibilidad, multimedia y batería.
