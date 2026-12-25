## Primeros pasos {#getting-started}

SandFly es un lector de pantalla para Android. Lee lo que hay en la pantalla con texto a voz, reproduce sonidos y vibraciones, y cambia cómo funcionan los gestos táctiles, para que puedas usar el dispositivo sin ver la pantalla. SandFly también puede mostrar la pantalla en una pantalla braille y recibir entrada de un teclado braille en pantalla o de un teclado físico.

### Dispositivos y versiones de Android {#getting-started-devices}

SandFly funciona en:

- Teléfonos y tablets con Android 8 o versiones posteriores.
- Relojes con Wear OS. Consulta [](#devices-watch).
- Android TV y Google TV. Consulta [](#devices-tv).

Algunas funciones necesitan una versión posterior de Android, y otras necesitan Shizuku o root, que le dan a SandFly permisos que Android otorga solo mediante adb. Las secciones que describen esas funciones lo indican. Consulta [](#updates-shizuku). SandFly Pro es una suscripción que agrega funciones de IA. Consulta [](#pro).

### Instalar SandFly {#getting-started-install}

SandFly se publica como archivo APK en la [página de versiones de SandFly](https://github.com/aaron-gh/SandFly/releases/latest). `sandfly.apk` es para teléfonos, tablets y TV, y `sandfly-wear.apk` es para relojes.

Las compilaciones de desarrollo y las versiones posteriores a la 0.8.0 también tienen un APK más pequeño para cada tipo de procesador (ABI): `sandfly-arm64-v8a.apk`, `sandfly-armeabi-v7a.apk` y `sandfly-x86_64.apk`, y `sandfly-wear-` seguido de los mismos nombres para relojes. La mayoría de los teléfonos usan arm64-v8a. Un APK para otra ABI no se instala.

Para instalar SandFly en un teléfono o una tablet:

1. En el teléfono, abre la [última versión](https://github.com/aaron-gh/SandFly/releases/latest) en un navegador.
2. Descarga `sandfly.apk`.
3. Abre el archivo descargado.
4. Si Android lo pide, permite que el navegador o el administrador de archivos instale apps; luego vuelve atrás y abre el archivo de nuevo.
5. Elige **Instalar**.

SandFly se instala como una app aparte, con su propia configuración, junto a cualquier otro lector de pantalla del dispositivo. Después, SandFly instala sus propias actualizaciones. Consulta [](#updates).

Nota: En Android 13 y versiones posteriores, Android puede bloquear los servicios de accesibilidad que se instalaron desde un navegador o un administrador de archivos. Si no se puede activar SandFly en la configuración de accesibilidad, abre la información de la app de SandFly en la configuración de Android, abre el menú **Más** y elige **Permitir configuración restringida**. Los nombres de estos elementos pueden ser distintos en algunos teléfonos.

#### Instalar desde una computadora {#getting-started-install-computer}

La página [sandfly.dev/install](https://sandfly.dev/install) instala SandFly mediante un cable USB desde Chrome o Edge en una computadora, o desde Chrome en otro teléfono Android con un adaptador USB OTG. Necesita **Depuración por USB** activada en **Opciones para desarrolladores** del teléfono; la página indica los pasos. La página está en el idioma del navegador; para usar otro, elígelo en **Idioma** y selecciona **Cambiar idioma**. La página tiene estas opciones:

- **Instalar SandFly**, con **Versión estable** o **Compilación de desarrollo**. Activada de forma predeterminada.
- **Quitar una versión instalada más reciente**: necesaria para cambiar de una compilación de desarrollo a la versión estable. Borra la configuración y los archivos descargados de SandFly; para conservar la configuración, expórtala antes. Consulta [](#profiles-export).
- **Otorgar permisos de adb**: otorga los permisos que Android da solo mediante adb, como cambiar la configuración segura. Activada de forma predeterminada. Consulta [](#updates-adb).
- **Activar SandFly y desactivar otros lectores de pantalla**.
- **Aparecer como instalado desde Google Play**. Consulta [](#updates-play-installer).
- **Atajo de las teclas de volumen**: **Sin cambios**, el valor predeterminado, **SandFly** o **Shortcut Menu**, que instala Shortcut Menu, un menú que activa y desactiva lectores de pantalla.
- **Desactivar la depuración por USB** y **Desactivar las opciones para desarrolladores** cuando termina la instalación. Activadas de forma predeterminada.

Elige **Conectar e instalar** y luego permite la depuración por USB en el teléfono.

### Activar SandFly {#getting-started-turn-on}

Desactiva cualquier otro lector de pantalla antes de activar SandFly. Si dos lectores de pantalla están activados al mismo tiempo, los dos leen la pantalla y los dos procesan los gestos.

1. Abre la app **Configuración** de Android.
2. Ve a **Accesibilidad**. En algunos teléfonos, SandFly está en una subsección como **Apps instaladas** o **Apps descargadas**.
3. Elige **SandFly**.
4. Activa el interruptor y confirma.

SandFly dice "SandFly activado". La primera vez, SandFly abre el diálogo de diseño de gestos y el instructivo. Consulta [](#getting-started-first-start).

#### Activar y desactivar SandFly con el atajo de accesibilidad {#getting-started-shortcut}

Android puede activar y desactivar SandFly con un atajo de accesibilidad, como mantener presionadas las dos teclas de volumen durante unos segundos, o con el botón de accesibilidad. Para configurar uno, ve a **Configuración** > **Accesibilidad** > **SandFly** en la configuración de Android y activa el atajo de SandFly. Los atajos disponibles dependen de la versión de Android y del teléfono.

### Qué pasa la primera vez {#getting-started-first-start}

La primera vez que se activa SandFly, abre estas pantallas en orden:

1. El diálogo **Elegir gestos**, en un dispositivo con pantalla táctil. Consulta [](#getting-started-gesture-layout).
2. El instructivo de SandFly. Consulta [](#getting-started-tutorial).

Si usabas una versión anterior de SandFly, SandFly abre las páginas sobre las nuevas funciones de la actualización en lugar del instructivo. Consulta [](#getting-started-new-features).

Si Backtalk Aaron está instalado, SandFly primero copia su configuración y sus etiquetas personalizadas. Consulta [](#getting-started-backtalk).

#### Elegir un diseño de gestos {#getting-started-gesture-layout}

El diálogo **Elegir gestos** tiene dos botones:

- **Gestos de SandFly**: los gestos predeterminados de SandFly. Los deslizamientos con dos dedos van a la app, donde desplazan.
- **Gestos de VoiceOver**: gestos que coinciden con VoiceOver en iPhone. Los deslizamientos con dos dedos ejecutan comandos de SandFly, como leer desde la parte superior de la pantalla.

Si cierras el diálogo sin elegir, se seleccionan los gestos de SandFly. Si sales del diálogo con Inicio, se vuelve a abrir la próxima vez que se inicie SandFly. El instructivo se abre después de la elección y enseña los gestos del diseño que elegiste.

Para cambiar el diseño más adelante, ve a **Gestos** > **Diseño de gestos**. Consulta [](#gestures).

#### El instructivo de SandFly {#getting-started-tutorial}

El instructivo de SandFly enseña los gestos básicos con lecciones que practicas en la pantalla. Se abre la primera vez que se activa SandFly. Para abrirlo más adelante, ve a **Ayuda y comentarios** > **Instructivo de SandFly**, o usa el comando **Abrir instructivo**.

El instructivo tiene 16 lecciones en cinco capítulos:

- **Conceptos básicos**: Bienvenida, Explorar con el tacto, Moverse entre elementos, Activar elementos, Pausar la voz.
- **Lectura**: Controles de lectura, Encabezados, Lectura continua.
- **Controles y texto**: Desplazarse por listas, Controles deslizantes, Acciones, Escribir.
- **Moverse**: Atrás, Inicio y notificaciones, Menú de SandFly, Comandos útiles.
- **Práctica**: Práctica de gestos.

Cada lección da una instrucción, espera a que la hagas con tus propios gestos y luego da la siguiente. La instrucción es el primer elemento después del nombre de la lección. SandFly lee cada instrucción, también mientras se reproduce otro audio, y la repite después de 25 segundos sin un gesto ni un toque, hasta tres veces. Las instrucciones nombran los gestos que están asignados a cada acción en tu configuración de gestos. Si una acción no tiene gesto, el paso lo indica, y **Saltar paso** continúa sin ella.

Cuando terminas una lección, SandFly dice qué gesto inicia la lección siguiente y mueve el foco a **Siguiente lección**, seguido del nombre de la lección. La última lección tiene **Finalizar instructivo**.

En una lección, los gestos que saldrían del instructivo, como Atrás, Inicio, apps recientes y notificaciones, no salen de él. SandFly dice lo que habría hecho el gesto. Desactivar la voz y pausar SandFly funcionan igual. Atrás sigue cerrando el teclado y los menús. Para elegir otra lección o salir del instructivo, usa **Contenido**, que lista las lecciones, dice cuáles terminaste y abre cualquiera de ellas. **Cerrar instructivo** en **Contenido** cierra el instructivo.

El instructivo se abre solo únicamente la primera vez que se inicia SandFly. Si lo abres de nuevo, empieza en la lección en la que estabas, o en la siguiente si ya terminaste esa.

En **Práctica de gestos**, cada gesto dice su nombre y el comando que tiene asignado, sin ejecutar el comando. Moverse al elemento siguiente y anterior y activar siguen funcionando, para que puedas llegar a **Terminar práctica**. Para abrir esta lección directamente, usa **Ayuda y comentarios** > **Practica los gestos**, o **Practica los gestos** en la parte superior de la pantalla **Gestos**.

Nota: El instructivo solo acepta gestos que reconoce SandFly. Si **Controlar gestos en SandFly** está desactivado en **Configuración para desarrolladores**, Android reconoce los gestos, y los gestos de navegación de Android pueden salir del instructivo. Las lecciones sobre controles deslizantes y acciones necesitan **Controles de lectura** > **Cambiar el control de lectura automáticamente**, que está activado de forma predeterminada.

#### Instructivo de teclado {#getting-started-keyboard-tutorial}

En un dispositivo con teclado físico y sin pantalla táctil, SandFly abre la primera vez el **Instructivo de teclado de SandFly**. Enseña las combinaciones de teclas de tu mapa de teclas en 15 lecciones, entre ellas **Lista de combinaciones de teclas**, **Modo de navegación** para páginas web y **Práctica de teclado**. Cuando un dispositivo tiene pantalla táctil y teclado físico, **Instructivo de SandFly** abre un diálogo con **Instructivo de gestos táctiles** e **Instructivo del teclado**. Consulta [](#keyboards).

Los relojes y los TV tienen sus propios instructivos. Consulta [](#devices).

#### Páginas de nuevas funciones {#getting-started-new-features}

Después de una actualización que agrega funciones, SandFly abre páginas que las describen la próxima vez que se inicia. Para volver a leerlas, elige **Nuevas funciones de SandFly** en la parte superior de la pantalla principal de configuración de SandFly.

### Gestos básicos {#getting-started-basics}

Estos son los gestos del diseño de SandFly. El diseño de VoiceOver asigna algunos de forma distinta. Para ver todos los gestos predeterminados, consulta [](#appendix-gestures). Para cambiar un gesto, consulta [](#gestures).

- **Exploración táctil**: Mueve un dedo por la pantalla. SandFly lee el elemento que está debajo del dedo.
- **Ir al elemento siguiente o anterior**: Desliza hacia la derecha o hacia la izquierda.
- **Activar el elemento**: Presiona dos veces en cualquier parte de la pantalla. Presiona dos veces y mantén presionado para mantener presionado el elemento.
- **Desplazamiento**: Desliza con dos dedos hacia arriba o hacia abajo. SandFly también desplaza una lista cuando deslizas más allá del último elemento de la pantalla.
- **Detener la voz**: Presiona con dos dedos. Presiona con dos dedos de nuevo para continuar. Presionar dos veces con tres dedos desactiva y activa la voz.
- **Controles de lectura**: Desliza con tres dedos hacia abajo, o gira dos dedos en sentido horario sobre la pantalla, para elegir el control de lectura siguiente, como **Palabras**, **Encabezados** o **Velocidad de habla**. Desliza con tres dedos hacia arriba, o gira dos dedos en sentido antihorario, para el anterior. Luego desliza hacia abajo o hacia arriba para moverte por el elemento elegido o cambiar la opción elegida. Consulta [](#reading).
- **Menú de SandFly**: Presiona con tres dedos, desliza hacia arriba y luego a la derecha, o desliza hacia abajo y luego a la derecha. Consulta [](#commands).
- **Atrás**: Desliza hacia abajo y luego a la izquierda, o frota hacia un lado y otro con dos dedos.
- **Inicio**: Desliza hacia arriba y luego a la izquierda, o desliza hacia arriba desde el borde inferior.
- **Apps recientes**: Desliza hacia la izquierda y luego hacia arriba.
- **Notificaciones**: Desliza hacia la derecha y luego hacia abajo.
- **Buscar en la pantalla**: Desliza hacia la izquierda y luego hacia abajo.

Para saber cómo lee SandFly y cómo moverte por texto, listas y páginas web, consulta [](#reading) y [](#web).

### Abrir la configuración de SandFly {#getting-started-settings}

Para abrir la configuración de SandFly, haz una de estas acciones:

- Abre **SandFly** en la lista de apps del dispositivo. El ícono de la app abre la configuración tanto si SandFly está activado como desactivado, así que puedes cambiar la configuración antes de activar SandFly.
- Elige **Configuración de SandFly** en el menú de SandFly.
- En la configuración de Android, ve a **Accesibilidad** > **SandFly** > **Configuración**.

La pantalla principal de configuración lista las pantallas de configuración: Voz, Verbosidad, Sonido y vibración, Salida de audio, Tacto, Gestos, Combinaciones de teclas, Teclas de volumen, Comandos, Controles de lectura, Menú de SandFly, Menús personalizados, Macros, Comandos por voz, Navegación, Escritura, Braille, Pantalla, Notificaciones, Traducción, Descripciones de imagen y pantalla, Servicios de IA, SandFly Pro, Control remoto, NVDA remoto, Scripts, Etiquetas personalizadas, Marcadores de posición, Cuadrícula de pantalla, Configuración rápida, Vista general, Pausar y desactivar, Perfiles de configuración, Copia de seguridad y restablecimiento, Actualizaciones e instalación, Shizuku y root, Ayuda y comentarios y Configuración para desarrolladores. Algunas pantallas no se muestran en relojes y TV, ni en dispositivos que no tienen el hardware que necesita una función.

**Configuración de accesibilidad de Android**, después de **Shizuku y root**, abre **Accesibilidad** en la configuración de Android. Atrás vuelve a la configuración de SandFly.

#### Buscar en la configuración {#getting-started-search}

El campo **Buscar** en la parte superior de la pantalla principal de configuración encuentra opciones y comandos en todas las pantallas de configuración. Se queda en su lugar mientras se desplaza la lista.

1. Presiona dos veces **Buscar** y escribe una o más palabras.
2. Elige un resultado.

Mientras escribes, la lista debajo del campo muestra los resultados en lugar de las pantallas de configuración, y SandFly dice cuántos encontró. La tecla **Buscar** del teclado cierra el teclado. Borra el campo para ver de nuevo las pantallas de configuración.

Un resultado tiene todas las palabras que escribiste en su título o descripción, también dentro de una palabra. Se ignoran las mayúsculas y los acentos. Primero aparecen los resultados cuyos títulos coinciden mejor: el título que escribiste, los títulos que empiezan con él, los títulos con cada palabra como palabra completa, luego los títulos con cada palabra dentro de una palabra y, por último, los resultados con las palabras en su descripción. Las palabras de cuatro letras o más también se encuentran con un error de escritura, como una letra equivocada, que falta, que sobra o que está cambiada de lugar (dos en palabras de ocho letras o más); estos resultados aparecen al final. Cada resultado muestra su título y las pantallas y categorías que llevan a él, como **Voz** > **Detener la voz**. Elegir una opción abre su pantalla con la opción enfocada. Elegir un comando lo abre en **Comandos**. Al volver a la pantalla principal de configuración, el foco está en el resultado que elegiste.

**Gestos**, **Combinaciones de teclas**, **Comandos**, la lista de comandos de un gesto y las listas **Agregar comando** de los menús tienen su propio campo **Buscar**, que funciona de la misma manera. En **Gestos** y **Combinaciones de teclas**, encuentra un gesto o una combinación por su nombre o por el comando que tiene asignado.

### La guía del usuario {#getting-started-user-guide}

Esta guía se abre desde **Ayuda y comentarios** > **Guía del usuario** en la configuración de SandFly. Empieza con una tabla de contenido, y los vínculos del texto van a las secciones que nombran. La guía se muestra en el idioma de SandFly. Los capítulos que no están traducidos a ese idioma se muestran en inglés.

La mayoría de las pantallas de configuración de SandFly tienen **Ayuda** en la barra de la app, después del título de la pantalla. **Ayuda** abre la sección de esta guía sobre esa pantalla. Los vínculos de la sección a otras secciones abren esas secciones, y **Volver al contenido** abre la guía completa.

### Pasar de Backtalk Aaron {#getting-started-backtalk}

SandFly reemplaza a Backtalk Aaron, que ya no recibe actualizaciones. La última compilación de Backtalk Aaron ofrece SandFly como actualización, con la notificación o el diálogo **Backtalk Aaron ahora es SandFly**.

1. En Backtalk Aaron, presiona la notificación de actualización, o elige **Buscar actualizaciones** y luego **Instalar**.
2. SandFly se instala junto a Backtalk Aaron y se abre la configuración de accesibilidad de Android.
3. Activa SandFly. SandFly copia la configuración y las etiquetas personalizadas de Backtalk Aaron, y Backtalk Aaron se desactiva solo.
4. Presiona la notificación **Se copió la configuración de Backtalk Aaron** para desinstalar Backtalk Aaron.

SandFly recibe versiones estables. Para recibir también compilaciones de desarrollo, activa **Actualizaciones e instalación** > **Compilaciones de desarrollo**. Consulta [](#updates-channels).

Los modelos de IA en el dispositivo no se copian. Descárgalos de nuevo en SandFly. Consulta [](#descriptions). Si usabas el teclado braille, actívalo de nuevo para SandFly. Consulta [](#braille).

Si usas un atajo de accesibilidad, dale a SandFly permiso para cambiar la configuración segura antes de activarlo. Así, SandFly pasa los atajos de accesibilidad y el teclado braille de Backtalk Aaron a sí mismo. Desde una computadora, ejecuta:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

Sin este permiso, vuelve a configurar el atajo para SandFly en la configuración de accesibilidad de Android.

Para usar un archivo de configuración exportado desde Backtalk, consulta [](#profiles).
