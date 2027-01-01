## Scripts y etiquetas personalizadas {#scripts}

Un script cambia cómo funciona SandFly en una app o en todas las apps, o agrega comandos a SandFly. Un script puede cambiar la etiqueta de los elementos u ocultarlos, cambiar lo que dice SandFly, agregar acciones, gestos y combinaciones de teclas, y ejecutar pasos cuando pasa algo en la pantalla. Puedes instalar scripts que escriben otras personas, o crear los tuyos en el generador de scripts sin escribir código.

Una etiqueta personalizada es un nombre que le das a un elemento que no tiene nombre, o que tiene uno incorrecto, como un botón sin etiqueta.

Los scripts solo se ejecutan en teléfonos y tablets. En relojes y TV, SandFly dice "Los scripts no están disponibles en este dispositivo".

Para escribir scripts en Lua, consulta [](#api-scripting).

### Scripts {#scripts-overview}

**Scripts**, en la configuración de SandFly, enumera los scripts instalados en dos grupos:

- **Scripts de apps**: scripts que se ejecutan en las apps que indican.
- **Complementos globales**: scripts que se ejecutan en todas las apps.

Cada script muestra si está activado, dónde se ejecuta y su versión. Selecciona un script para abrir su página. Consulta [](#scripts-manage).

La pantalla **Scripts** también tiene:

- **Desactivar todos los scripts**: detiene todos los scripts. Los scripts siguen instalados y mantienen sus propios interruptores.
- **Script nuevo**: crea un script en el generador de scripts. Consulta [](#scripts-builder).
- **Script nuevo desde código**: instala un script que ingresas como código. Consulta [](#scripts-code).
- **Crear un script con SandFly Pro**: SandFly Pro escribe un script a partir de tu descripción. Consulta [](#scripts-builder-pro).
- **Importar script**: instala un archivo de script. Consulta [](#scripts-install).
- **Directorio de SandFly**: scripts que subieron los usuarios de SandFly. Consulta [](#scripts-directory).
- **Fuentes de scripts**: enumera los lugares donde encontrar scripts. Consulta [](#scripts-sources).
- **Actualizar scripts automáticamente** y **Buscar actualizaciones**. Consulta [](#scripts-updates).
- **Agregar el script de ejemplo**: instala un script que dice el nombre de cada app a la que cambias, como script para empezar. Se muestra hasta que lo instalas.

Los scripts no cambian las pantallas de SandFly, como la configuración de SandFly. Los scripts se detienen mientras la pantalla está apagada, salvo los scripts a los que permites seguir ejecutándose, y mientras SandFly está en pausa.

### Instalar un script {#scripts-install}

Un script es un archivo `.lua` de hasta 1 MB, o un archivo `.zip` de hasta 5 MB que contiene un archivo `main.lua`.

Para instalar un archivo de script:

1. Ve a **Scripts** > **Importar script**.
2. Elige el archivo `.lua` o `.zip`.
3. Revisa el diálogo de instalación y, luego, selecciona **Instalar**. Consulta [](#scripts-install-dialog).

También puedes abrir o compartir un archivo de script, o un vínculo `https` a uno, con **Instalar script de SandFly**, por ejemplo, desde una app de mensajería, un administrador de archivos o las descargas de un navegador. Para un vínculo que envía otra app, SandFly muestra la dirección y descarga el script solo después de que seleccionas **Descargar**. Un vínculo a un repositorio completo no funciona: abre el script en el repositorio y, luego, comparte su vínculo.

#### Buscar scripts en las fuentes de scripts {#scripts-sources}

Una fuente de scripts es un repositorio público de scripts en GitHub, GitLab, Codeberg, Gitea o Bitbucket. **Scripts** > **Fuentes de scripts** enumera las fuentes. El repositorio de scripts de SandFly está en la lista de forma predeterminada.

Para agregar una fuente:

1. Ve a **Scripts** > **Fuentes de scripts** > **Agregar fuente**.
2. Ingresa la dirección del repositorio, o de una rama o carpeta dentro de él, como `github.com/owner/repository`.
3. Selecciona **Agregar**.

Selecciona una fuente para ver la lista de sus scripts. Selecciona un script para descargarlo y abrir el diálogo de instalación. Si no se puede cargar la lista, selecciona **Reintentar**. **Quitar fuente** quita la fuente de la lista; los scripts instalados desde ella siguen instalados.

#### Directorio de SandFly {#scripts-directory}

El directorio de SandFly contiene scripts, temas de sonido y elementos de SandFly, como macros, que suben los usuarios de SandFly; para los elementos, consulta [](#profiles-item-directory). **Scripts** > **Directorio de SandFly** enumera sus scripts, con su versión, si SandFly los firmó, quién los subió, su categoría, su calificación y su descripción. **Buscar** encuentra scripts por nombre, autor o persona que los subió. **Categoría** enumera los scripts de una categoría, o los que no tienen ninguna. **Ordenar por** ordena la lista: **Nombre, de la A a la Z**, **Nombre, de la Z a la A**, **Agregados más recientemente**, **Actualizados recientemente**, **Mejor calificados** o **Más descargados**; el orden se aplica a todas las listas del directorio. **Mostrar más** carga los 50 siguientes.

Selecciona un script y, luego:

- **Instalar**: descarga el script y abre el diálogo de instalación.
- **Reseñas**: enumera sus reseñas; consulta [](#scripts-directory-reviews).
- **Informar**: envía un motivo al desarrollador de SandFly, como malware o contenido que no corresponde al directorio.

Para subir un script, abre su página en **Scripts** y selecciona **Subir al directorio de SandFly**. Las subidas necesitan una cuenta de SandFly; si no accediste a ninguna, SandFly te pide que accedas primero. Consulta [](#sandfly-account).

Antes de cada subida, SandFly muestra un mensaje sobre el derecho de distribución. Solo sube contenido que creaste o que tienes permiso para compartir. Para subirlo, selecciona **Aceptar y subir**. Una subida con archivos que SandFly tiene registrados como no pertenecientes a quien sube, como los sonidos de otro lector de pantalla, se rechaza, y se añade una advertencia a la cuenta.

Un script se identifica por el `id` de su manifiesto. La primera cuenta que sube un `id` es su dueña; solo esa cuenta puede subir versiones más recientes. Cada subida necesita un `version` mayor que el de las versiones anteriores. Se rechazan las subidas iguales a un script que ya está en el directorio, aunque tengan otro `id` u otro nombre.

Después de subir un elemento sin categoría, selecciona **Elegir categoría** para que aparezca en una. El desarrollador de SandFly mantiene la lista de categorías y puede pasar una subida a otra categoría. Una versión nueva conserva la categoría de la anterior.

En **Subidas**, **Cuenta de SandFly** permite acceder, cambiar el nombre que se muestra en las subidas o salir de la cuenta. **Tus subidas** enumera lo que subiste, con su categoría, sus descargas y su calificación; selecciona uno y, luego, **Reseñas** para leer sus reseñas, **Categoría** para cambiar su categoría o **Eliminar** para borrarlo del directorio. Las copias instaladas siguen instaladas. **Notificaciones de reseñas** enumera las notificaciones de la cuenta con la que accediste; consulta [](#scripts-directory-reviews).

El desarrollador de SandFly puede firmar scripts del directorio, retirar subidas e impedir que algunas cuentas suban contenido. Una cuenta bloqueada sigue funcionando para la sincronización de la configuración. Una versión nueva de un script no está firmada hasta que la firma el desarrollador de SandFly. Consulta [](#scripts-updates).

Cuando el desarrollador de SandFly elimina, restaura, firma o quita la firma de tu subida, recibes un correo electrónico en la dirección de tu cuenta de SandFly. **Tus subidas** muestra el motivo de una eliminación.

#### Reseñas en el directorio de SandFly {#scripts-directory-reviews}

Todos los scripts, temas de sonido y elementos del directorio de SandFly se pueden calificar de 1 a 5 estrellas y reseñar. Las listas muestran la calificación promedio y la cantidad de reseñas de cada subida. **Reseñas** enumera las reseñas de una subida, de la más reciente a la más antigua, cada una con su calificación, su autor, su fecha, la versión reseñada y la respuesta de quien la subió.

- **Escribir una reseña**: elige una **Valoración** e ingresa un **Texto de la reseña**, que puede quedar vacío. Las reseñas necesitan una cuenta de SandFly; se permite una reseña por cuenta y por subida. No se puede escribir una reseña de tus propias subidas. Una vez escrita, **Tu reseña** aparece primero.
- Selecciona una reseña para abrirla. Vuelve a seleccionar la reseña para ver **Editar reseña** y **Eliminar reseña** (si es tuya), **Responder** (si subiste el elemento) o **Informar**. En **Respuesta**, quien subió el elemento edita o borra su respuesta, y las demás personas la informan.
- Se conserva cada edición. **Versiones de la reseña** y **Versiones de la respuesta** enumeran todas las versiones de una reseña o una respuesta, con su fecha y su calificación; las versiones que escribió el desarrollador de SandFly dicen **editada por SandFly**.
- Borrar tu reseña o tu respuesta también borra sus versiones anteriores. La respuesta de una reseña borrada se borra con ella.

El desarrollador de SandFly puede editar y borrar reseñas y respuestas, y borrar sus versiones anteriores. Una reseña o respuesta que borró SandFly se muestra a su autor como **Retirado por SandFly**, con el motivo, y no se puede editar ni volver a escribir.

**Notificaciones de reseñas**, en **Subidas**, enumera:

- las reseñas nuevas y editadas de tus subidas;
- las respuestas nuevas y editadas a tus reseñas;
- los cambios que el desarrollador de SandFly hizo en tus reseñas y respuestas, con el motivo.

Selecciona una notificación para abrir la reseña. Mientras SandFly está activado y hay una cuenta en el dispositivo, SandFly busca notificaciones nuevas cada hora y muestra cada una como una notificación de Android en el canal **Directorio de SandFly**; más de 5 a la vez se muestran como una sola. Las notificaciones de antes de que se accediera a la cuenta en este teléfono aparecen en la lista, pero no se muestran. Abrir **Notificaciones de reseñas** las marca como leídas.

#### Revisar un script antes de instalarlo {#scripts-install-dialog}

Antes de que SandFly instale un script, el diálogo de instalación muestra:

- De dónde viene el script: un archivo, un vínculo, una fuente de scripts, el directorio de SandFly o **Incluido con SandFly.**
- Si SandFly firmó el script. SandFly firma los scripts de su propio repositorio y los scripts del directorio de SandFly que revisó el desarrollador de SandFly. Un script firmado muestra **Firmado por SandFly.** sin importar de dónde venga. Los demás scripts muestran **No firmado por SandFly.** Un script firmado que se cambió después de firmarlo muestra que la firma no coincide. El autor que figura en un script es lo que puso quien lo escribió; solo la firma muestra que un script viene de SandFly.
- **Puede hacer lo siguiente:** los permisos que necesita el script. Los permisos marcados con "Permitir solo para scripts de confianza" le dan al script acceso a datos sensibles o a todo SandFly. Consulta [](#scripts-permissions).
- **Agrega lo siguiente:** los comandos que agrega el script, con sus gestos, teclas, elementos del menú de SandFly y controles de lectura.

Si el script se creó para otra versión de SandFly, el diálogo dice que algunas partes podrían no funcionar, y el botón es **Instalar igual**.

Importar un script que ya está instalado lo actualiza y conserva sus datos y su configuración. El diálogo dice qué versión reemplaza, enumera los permisos nuevos y avisa cuando la versión nueva tiene otro autor.

### Actualizar scripts {#scripts-updates}

Con **Actualizar scripts automáticamente** activado, SandFly busca versiones más recientes de los scripts instalados en sus fuentes una vez al día. Para buscarlas ahora, ve a **Scripts** > **Buscar actualizaciones**.

Con **Actualizar scripts automáticamente** activado, SandFly instala una versión más reciente sin preguntar cuando tiene el mismo autor, no necesita permisos nuevos, está creada para esta versión de SandFly y viene de la fuente del script. Una versión más reciente del repositorio de SandFly o del directorio de SandFly se instala sin preguntar solo si SandFly la firmó, y en ese caso puede tener otro autor.

Los scripts instalados desde el repositorio de SandFly se actualizan desde el directorio de SandFly una vez que este tiene un script firmado por SandFly con el mismo ID. Ahí, otras personas mantienen los scripts que publicó SandFly. **Actualizar scripts automáticamente** está activado de forma predeterminada.

Las demás versiones más recientes aparecen en **Actualizaciones**, en la pantalla **Scripts**. Selecciona una para abrir el diálogo de instalación.

### Administrar un script instalado {#scripts-manage}

Ve a **Scripts** y selecciona el script. Su página tiene:

- **Activar**: activa o desactiva el script.
- **Seguir ejecutando con la pantalla apagada**: mantiene el script en ejecución mientras la pantalla está apagada, como en un reloj parlante. Solo se muestra en los scripts que lo ofrecen, y está desactivado cuando instalas el script.
- El nombre, la descripción, la versión y el autor del script, y dónde se ejecuta.
- **Ver código**: muestra el archivo `main.lua` del script, con su manifiesto. Consulta [](#scripts-code).
- **Editar código**: cambia el código del script. No se muestra en los scripts creados en el generador de scripts. Consulta [](#scripts-code).
- **Editar en el generador de scripts**, en un script creado en el generador de scripts, o **Copiar al generador de scripts** en los demás scripts. Consulta [](#scripts-builder-manage).
- **Cambiar con SandFly Pro**: se muestra en un script creado en el generador de scripts, con SandFly Pro. Consulta [](#scripts-builder-pro).
- **Compartir**: envía el archivo del script a otra app a través de la hoja para compartir de Android: un archivo `.lua`, o un archivo `.zip` en un script de varios archivos. El archivo se instala con **Importar script**.
- **Compatibilidad**: se muestra cuando el script se creó para otra versión de SandFly.
- **Abrir página principal**: abre la página web del script, después de que confirmas la dirección.
- **Configuración**: la configuración del script, si tiene. Una opción de comando abre la lista de comandos que se usa para los gestos, con su búsqueda y con las opciones propias del script primero.
- **Permisos**: un interruptor para cada permiso que necesita el script. Consulta [](#scripts-permissions).
- **Comandos**: los comandos del script y sus gestos y teclas. Consulta [](#scripts-commands).
- **Ejecutar antes** y **Ejecutar después**: el orden de los scripts que cambian la misma voz. Los scripts de apps se ejecutan primero.
- **Registro**: la salida y los errores del script desde que se inició SandFly. Consulta [](#scripts-log).
- **Borrar datos almacenados**: borra los datos que guardó el script, después de que lo confirmas.
- **Quitar**: borra el script, con su código, sus datos y su configuración, después de que lo confirmas.

#### Ver y editar el código de un script {#scripts-code}

**Ver código**, en la página de un script, muestra su archivo `main.lua`, con el manifiesto al principio, como texto que puedes leer por línea, palabra y carácter, y seleccionar.

**Editar código**, en la página de un script que no se creó en el generador de scripts, abre el mismo archivo en un campo de texto. **Guardar** revisa el código como **Importar script** revisa un archivo de script y reemplaza el código del script instalado. El script conserva su interruptor, sus permisos, gestos, teclas, configuración y datos almacenados, y vuelve a ejecutarse con el código nuevo. El `id` del manifiesto debe quedar igual. Si el código pide permisos que el script no pedía, el diálogo de instalación los enumera primero. Consulta [](#scripts-install-dialog). Los demás archivos de un script que vino en un archivo `.zip` quedan como están.

**Script nuevo desde código**, en la pantalla **Scripts**, abre un campo de texto vacío. Ingresa un archivo `main.lua` completo, con `local manifest = { ... }` antes del código, y selecciona **Guardar**. SandFly revisa el código como revisa un archivo de script y muestra el diálogo de instalación. Un manifiesto con el `id` de un script instalado actualiza ese script.

Si el código no se puede instalar, **No se guardó el script** muestra el motivo, y el código sigue abierto para cambiarlo. Si vuelves atrás con cambios sin guardar, se abre **¿Descartar los cambios?**: elige **Descartar** o **Seguir editando**.

Con **Actualizar scripts automáticamente** activado, una versión más reciente de la fuente del script reemplaza el código que cambiaste con **Editar código**. Consulta [](#scripts-updates).

Para escribir scripts, consulta [](#api-scripting).

#### Permisos de los scripts {#scripts-permissions}

Un script solo puede usar los permisos que tiene en su lista. En la página de un script, en **Permisos**, puedes desactivar cada permiso. Desactivar uno detiene las partes del script que lo necesitan.

Los permisos son:

- **Leer la pantalla**
- **Hacer clic, desplazarse, escribir y mover el foco**
- **Recibir y cambiar la voz de SandFly**
- **Leer campos de contraseña**: esto también abarca las contraseñas copiadas que una app marca como sensibles. Sin él, las macros de un script se detienen en un paso que usa `{clipboard}` o que comprueba el portapapeles cuando SandFly encuentra ahí una contraseña así. Para un script creado en el generador de scripts, agrega el permiso en **Código** > **Permisos adicionales**.
- **Agregar gestos, teclas, elementos de menú y controles de lectura, y ejecutar los comandos de SandFly**
- **Usar Internet**
- **Leer y cambiar el portapapeles**
- **Ir atrás o a la pantalla principal, abrir notificaciones, ver la lista de apps, abrir apps, la configuración y vínculos, enviar intents a apps, cambiar el volumen, el modo de timbre y la configuración del dispositivo, como Wi-Fi y la linterna, controlar contenido multimedia, establecer temporizadores y alarmas, e iniciar llamadas y mensajes**
- **Leer y cambiar las notificaciones habladas**
- **Ver toda la actividad en todas las apps, incluido lo que se escribe**
- **Mostrar diálogos sobre cualquier app**: un script también puede abrir ventanas propias, con el nombre del script en las apps recientes.
- **Leer, cambiar y borrar archivos en el almacenamiento compartido**: la primera vez que usas una parte del script que lo necesita, un diálogo dice "Este script necesita acceso a todos los archivos para SandFly". Selecciona **Abrir configuración** y, luego, activa el acceso a todos los archivos para SandFly en la configuración de Android. Los scripts que ejecutan código Java también reciben este acceso, y el diálogo los enumera. Las carpetas de las apps quedan excluidas. Requiere Android 11 o una versión posterior.
- **Ejecutar código Java con todo el acceso de SandFly, en todas las apps**: ningún otro permiso limita a un script con este permiso.

Permite los permisos de internet, el portapapeles, las contraseñas, las acciones del sistema, las notificaciones, toda la actividad, los diálogos, el almacenamiento compartido y el código Java solo a scripts de personas en las que confías.

#### Comandos de los scripts {#scripts-commands}

Un script puede agregar comandos, que puedes ejecutar con un gesto, una combinación de teclas, el menú de SandFly o los controles de lectura. Los comandos de los scripts instalados también están en el grupo **Scripts** de **Comandos**, donde puedes asignarlos como los demás comandos. Consulta [](#commands). Las listas de comandos, como la lista de un gesto, **Gestos en apps**, las combinaciones de teclas, los menús, las macros y los comandos por voz, muestran los scripts en **Scripts**, cada uno con sus propios comandos. En otros lugares, como en el comando que ejecuta un gesto y en los resultados de búsqueda, un comando de script se llama "Nombre del script: comando".

Un script también puede agregar controles de lectura que enumeran acciones para el elemento enfocado, como los controles de reproducción de un mensaje de voz. **Controles de lectura** los enumera en **Scripts**, donde puedes agregarlos, quitarlos y moverlos. Consulta [](#commands-reading-control-groups).

Para cambiar los gestos y las teclas de un comando de script:

1. Ve a **Scripts**, selecciona el script y, luego, selecciona el comando en **Comandos**.
2. Elige una de estas opciones:
   - Un gesto o una tecla de la lista: **Desactivar** mantiene el comando de SandFly de ese gesto o esa tecla. **Quitar** lo quita del comando.
   - **Realizar gesto o presionar teclas**: asigna el próximo gesto que haces, o las teclas que presionas con el modificador de SandFly.
   - **Elegir gesto**: enumera los gestos.
   - **Escribir teclas**: ingresa teclas como `sf+shift+n`, `sf+t`, `s` o `shift+n`.
   - **Restablecer valores predeterminados**: recupera los gestos y las teclas del script. Se muestra después de que los cambias.

Mientras un script se ejecuta, sus teclas van antes que las de SandFly, y sus gestos van antes que los de SandFly según el orden de **Gestos** > **Orden de los gestos**; consulta [](#gestures-order). Algunos scripts se cargan solo para ejecutar un comando; sus comandos solo están en **Comandos**. Si ejecutas un comando de un script que no se está ejecutando en la pantalla actual, SandFly dice "El script no se está ejecutando en esta pantalla".

#### Registro y errores de los scripts {#scripts-log}

**Registro**, en la página de un script, enumera la salida y los errores del script desde que se inició SandFly, con la hora de cada entrada. **Copiar registro** lo copia, por ejemplo, para enviárselo al autor del script. **Borrar registro** lo vacía.

Un script que tiene errores repetidos se desactiva, y SandFly dice "<nombre> se desactivó después de errores repetidos. Consulta su registro en Scripts".

### Desactivar los scripts {#scripts-turn-off}

- Para desactivar un script, desactiva **Activar** en su página.
- Para desactivar todos los scripts, activa **Scripts** > **Desactivar todos los scripts**. Cada script conserva su propio interruptor para cuando vuelvas a activar los scripts.

El comando **Activar o desactivar todos los scripts**, en el grupo de comandos **SandFly**, hace lo mismo que **Desactivar todos los scripts**, y dice "Scripts desactivados" o "Scripts activados". Úsalo si un script te impide usar una app. Consulta [](#commands).

### Crear un script {#scripts-builder}

El generador de scripts crea un script sin código. Para empezar uno:

1. Ve a **Scripts** > **Script nuevo**.
2. Ingresa un nombre y, luego, selecciona **Aceptar**.

Se abre el generador de scripts. Cada cambio se guarda y se aplica al instante. Las partes del script están en grupos en su pantalla:

- **Nombre**: el nombre del script.
- **Apps**: las apps en las que se ejecuta el script. Si no hay ninguna, se ejecuta en **Todas las apps**. **Agregar app** agrega una app; cada app se puede limitar con **Solo en la actividad** o **Solo en la ventana**.
- **Reglas**: cambian elementos. Consulta [](#scripts-builder-rules).
- **Controles de lectura**: controles de lectura que se mueven entre elementos de un tipo. **Agregar control de lectura** agrega uno, con el elemento al que se mueve.
- **Comandos**: pasos que se ejecutan desde un gesto, teclas, el menú de SandFly o un control de lectura. Consulta [](#scripts-builder-commands).
- **Activadores**: pasos que se ejecutan solos. Consulta [](#scripts-builder-triggers).
- **Cambios de voz**: cambian lo que dice SandFly. Consulta [](#scripts-builder-speech).
- **Configuración**, **Información** y **Código**. Consulta [](#scripts-builder-settings).
- **Script**: **Exportar script** y **Duplicar script**. Consulta [](#scripts-builder-manage).

**Página del script** abre la página del script, con su interruptor, sus permisos y su registro. Una parte que no está terminada dice lo que necesita, como "Sin usar: establece el elemento", y queda fuera del script hasta que se termina.

#### Reglas {#scripts-builder-rules}

Una regla indica un elemento y lo cambia. Selecciona **Agregar regla** para agregar una.

**Elemento** indica los elementos a los que se aplica la regla, con las mismas pruebas que una macro: texto con **Buscar en** y **Expresión regular**, tipos de elemento, **Texto exacto**, **ID de recurso**, **ID de recurso del superior**, **Nombre de clase**, **Función**, **Estados**, **Dentro de un elemento** y **Contiene un elemento**. Consulta [](#macros). **Usar el elemento inspeccionado** los completa a partir del último elemento que se mostró con **Inspeccionar elemento enfocado** o **Copiar detalles del elemento**. Consulta [](#scripts-inspect).

**Cambios** establece lo que la regla le hace al elemento:

- **Etiqueta**, **Decir en su lugar**, **Sugerencia de uso**, **Estado**, **Función** y **Encabezado**.
- **Ocultar**: **Ocultar el elemento** u **Ocultar el elemento y los elementos que contiene**.
- **Silenciar cambios**: hace que SandFly no lea los cambios del elemento, ni tampoco los de los elementos que contiene.
- **Leer como un solo elemento**: lee el elemento y los elementos que contiene como un solo elemento.
- **Orden de lectura**: **Leer antes de un elemento** o **Leer después de un elemento**.
- **Presionar dos veces activa** otro elemento, **Levantar para activar**, **Mantener presionado tras (ms)** y **Tocar en la pantalla para activar**.
- **Cambiar voz**: quita, reemplaza o reordena lo que dice SandFly para el elemento. Consulta [](#scripts-builder-speech).
- **Organizar lo que se lee**: elige las partes que lee SandFly para el elemento, en orden. **Agregar una parte** agrega un texto del elemento, su propio texto o un elemento que contiene.

**Acciones** agrega entradas al menú Acciones del elemento. **Agregar acción** elige **Qué hace**: **Tocar un elemento**, **Mantener presionado un elemento**, **Mover el foco a un elemento**, **Desplazar un elemento hacia adelante**, **Desplazar un elemento hacia atrás**, **Decir texto** o **Decir el texto de un elemento**, y si va antes o después de las acciones de la app. **Botones internos como acciones** convierte los botones que contiene el elemento en sus acciones, con **Botones que se omiten**.

Para grabar una acción:

1. En **Acciones**, selecciona **Grabar una acción**. Se abre la app del script.
2. Presiona o mantén presionado el elemento que indica la regla y, luego, cada elemento que viene después, como las entradas de un menú que se abre, con SandFly o con el tacto. Los comandos de **Acciones del sistema** que ejecutas con un gesto, teclas o el menú de SandFly, como **Configuración rápida**, **Notificaciones**, **Atrás** e **Inicio**, también son pasos.
3. Abre la notificación **Grabando una acción**.
4. Selecciona **Guardar** o **Volver a grabar**.

No se graban las pulsaciones ni los comandos anteriores a la pulsación en el elemento de la regla; cuando no se presionó el elemento de la regla, la grabación termina con **No se grabaron pasos**. Cuando el elemento de la regla está en la pantalla y no se puede presionar, como un ícono de la barra de estado, la grabación empieza en su lugar con el primer comando o la primera pulsación. Tampoco se graban las pulsaciones en SandFly, en la IU del sistema ni en la app de la pantalla principal, a menos que el elemento de la regla esté en alguna de ellas, y nunca se graba la pulsación en la notificación **Grabando una acción**. Las pulsaciones en la IU del sistema se graban después de un comando que abre el panel de notificaciones o la Configuración rápida, así que una acción puede abrir la Configuración rápida y presionar un mosaico. Se graban las pulsaciones en otras apps, como la hoja para compartir. No se graba una pulsación en un elemento sin ID ni etiqueta, porque la acción no podría volver a encontrar ese elemento; en ese caso, los pasos grabados terminan con una nota. No se conservan los comandos que abren el panel de notificaciones, la Configuración rápida, las apps recientes o todas las apps al final de la grabación, porque son la forma de terminarla, ni **Atrás** si se ejecuta justo antes de que termine la grabación. Antes de que empiece la grabación, los comandos que se ejecutan en pantallas de SandFly, como **Inicio** para salir de SandFly, no la inician, salvo los que abren el panel de notificaciones o la Configuración rápida. No se graban **Reiniciar teléfono**, **Apagar teléfono** ni las acciones del sistema que abren una ventana de SandFly.

Cuando se ejecuta una acción, cada paso espera hasta 2 segundos su elemento, y un paso que viene después de un comando, hasta 3 segundos. Un paso que presiona un elemento que está dentro del elemento de la regla busca en toda la pantalla una vez que el elemento de la regla ya no está, como después de un paso que abrió otra pantalla. Cuando un paso no encuentra ningún elemento, la acción se detiene y reproduce un sonido, Atrás cierra lo que abrieron los pasos anteriores, y el registro del script indica el paso.

Cuando la regla indica el elemento que inspeccionaste, el grupo **Elemento inspeccionado** tiene **Leer como un solo elemento, con sus botones como acciones** y **Elige qué se lee**, que enumera las partes que SandFly lee para el elemento: las partes que no están marcadas se quitan de todos los elementos similares. **Regla para** elige si la regla indica **Cada fila como la que lo contiene** o **Cada elemento como el elemento inspeccionado**.

**Duplicar regla** copia la regla en el mismo script, **Copiar regla a un script** la copia a otro script creado y **Eliminar regla** la quita.

#### Comandos {#scripts-builder-commands}

**Agregar comando** agrega un comando con un título. En la pantalla de un comando:

- **Pasos**: los pasos que ejecuta el comando, creados en el mismo editor que los pasos de una macro. Consulta [](#macros).
- **Gestos y combinación de teclas**: asigna el comando en este teléfono. Consulta [](#scripts-commands).
- **Valores predeterminados al compartir**: el gesto, las teclas, **En el menú de SandFly** y **Como control de lectura** que tiene el comando donde se instala el script. **Realizar gesto**, al principio de la lista de **Gesto**, elige el gesto que haces; consulta [](#gestures-perform).
- **Cambiar nombre** y **Eliminar**.

#### Activadores {#scripts-builder-triggers}

**Agregar activador** agrega pasos que se ejecutan solos:

- **Cuando el foco se mueve a un elemento**
- **Cuando se abre la app** y **Cuando se cierra la app**
- **Cuando cambia una ventana**
- **Cuando un anuncio contiene un texto** y **Cuando una notificación contiene un texto**
- **Cuando cambia el texto**, **Cuando cambia la pantalla**, **Cuando se desplaza una lista**, **Cuando se mueve el cursor**, **Cuando se toca un elemento**, **Cuando se mantiene presionado un elemento** y **Cuando un campo de edición recibe el foco de entrada**, para cualquier elemento o para uno
- **Cada cierta cantidad de minutos** y **Todos los días a una hora**
- **Cuando se presiona un botón de configuración**
- **Cuando se conecta un dispositivo de audio** y **Cuando se desconecta un dispositivo de audio**, con **Nombre del dispositivo**, un texto que contiene el nombre del dispositivo, o vacío para cualquier dispositivo. Los pasos tienen los valores `{audio.device}`, `{audio.type}` y `{audio.connected}`, como en [](#macros-audio-devices).

Los activadores por tiempo y los de dispositivos de audio solo se ejecutan mientras el script se ejecuta. Para que se ejecuten con la pantalla apagada, activa **Seguir ejecutando con la pantalla apagada** en **Información** y, luego, en la página del script.

Un activador no se ejecuta mientras se ejecuta una macro, como un comando cuyo primer paso abrió una ventana o movió el foco. Un comando o un botón de configuración detiene la macro que se está ejecutando.

#### Cambios de voz {#scripts-builder-speech}

**Agregar cambio de voz** cambia lo que dice SandFly. **Voz que cambia** elige **Voz de un elemento**, **Notificaciones**, opcionalmente de una sola **App**, **Anuncios** o **Toda la voz**, con **Contiene texto (vacío: cualquiera)**.

**Ediciones** aplica estos cambios en orden: **Quitar texto**, **Reemplazar texto**, **Quitar partes repetidas**, **Quitar partes que contienen un texto**, **Mantener las primeras partes**, **Decir en su lugar**, **Decir antes**, **Decir después** y **No decir nada**. Las partes son los fragmentos que hay entre comas. En **Decir en su lugar**, **Decir antes** y **Decir después**, `{text}` es lo que diría SandFly. **Vista previa en el elemento inspeccionado** muestra el resultado para el último elemento que inspeccionaste.

#### Configuración, Información y Código {#scripts-builder-settings}

- **Configuración** > **Agregar opción de configuración**: agrega un **Interruptor**, una **Lista**, un **Texto**, un **Número**, un **Botón** o un **Comando** a la página del script. Los pasos usan el valor de una opción, y un botón ejecuta un activador. Un comando permite que el usuario elija un comando de SandFly como para un gesto, con las opciones propias de la opción primero; **Código Lua** puede ejecutarlo con `sf.commands.run`.
- **Información**: **Descripción**, **Versión**, **Página principal**, **Cargar solo para ejecutar un comando** y **Seguir ejecutando con la pantalla apagada**.
- **Código**: **Código Lua** que se agrega al final del script, que SandFly revisa en busca de errores antes de guardarlo, y **Permisos adicionales** que necesita el código.

#### Exportar, duplicar y copiar scripts {#scripts-builder-manage}

- **Exportar script**, en el generador de scripts, guarda el script como archivo `.zip`. **Importar script** lo instala, y se puede seguir cambiando en el generador de scripts.
- **Duplicar script** crea una copia del script.
- **Copiar al generador de scripts**, en la página de un script que no se creó en el generador de scripts, crea una copia que puedes cambiar en el generador de scripts.
- **Editar en el generador de scripts**, en la página de un script creado, lo abre en el generador de scripts.

#### Crear un script con SandFly Pro {#scripts-builder-pro}

Con SandFly Pro, **Crear un script con SandFly Pro**, en la pantalla **Scripts**, escribe un script a partir de tu descripción de lo que debe hacer. **Cambiar con SandFly Pro**, en la página de un script creado y en el generador de scripts, cambia un script. SandFly Pro lee la pantalla en primer plano y prueba el script. En su notificación, SandFly Pro muestra solicitudes para abrir otras pantallas o para probar partes del script; selecciona ahí **Completada** o **Responder** cuando lo hayas hecho.

Luego, el script se abre en el generador de scripts en **Escrito por SandFly Pro**, con un resumen, **Aceptar**, **Pedir cambios** y **Descartar**. Hasta que lo aceptas, el script se ejecuta sin los permisos de internet, almacenamiento compartido y código Java. Crear un script usa mucho más del límite de uso mensual de SandFly Pro que otras tareas. Consulta [](#pro-scripts).

### Inspeccionar elementos {#scripts-inspect}

Estos comandos muestran los detalles que usan los scripts y las macros para indicar los elementos. Están en el grupo de comandos **Configuración para desarrolladores**, sin asignar de forma predeterminada, y se pueden agregar al menú de SandFly. Consulta [](#commands).

- **Inspeccionar elemento enfocado**: abre la ventana **Detalles del elemento** para el elemento que tiene el foco, con **Textos**, **Tipos de elemento**, **Elementos que contiene**, **Detalles para scripts**, **Propiedades** y **App**. Presiona dos veces una línea para copiar su valor. **Copiar todo** copia todos los detalles. **Agregar una regla para este elemento** agrega una regla para el elemento a un script creado, o a un script nuevo para su app, y lo abre.
- **Copiar detalles del elemento**: copia los mismos detalles como texto y dice "Se copiaron los detalles del elemento".
- **Copiar árbol de la pantalla**: copia todos los elementos de la pantalla como texto, una línea por elemento, y dice cuántos elementos copió.

SandFly dice "Ningún elemento tiene el foco" cuando no hay ningún elemento para inspeccionar.

### Etiquetas personalizadas {#scripts-labels}

Una etiqueta personalizada reemplaza el nombre de un elemento, como un botón sin etiqueta en una app. SandFly lee la etiqueta cada vez que lee el elemento. Puedes etiquetar elementos que tienen un ID de recurso en la app, y controles sin etiqueta que no lo tienen.

La etiqueta de un control sin ID de recurso se guarda según la posición del control: la ruta desde el elemento más cercano por encima de él que tiene un ID de recurso, o desde la parte superior de la ventana, con el tipo de cada elemento del camino y su lugar entre los elementos del mismo tipo. El diálogo **Agregar etiqueta** muestra esta posición. SandFly lee una etiqueta así solo mientras el control no tiene texto propio. La etiqueta deja de leerse cuando la app cambia los elementos que hay entre el control y ese elemento, y se lee para otro control cuando la app agrega o quita elementos del mismo tipo antes del control, o muestra otro control en la misma posición. Los controles de las páginas web no se pueden etiquetar de esta forma.

#### Agregar o editar una etiqueta {#scripts-labels-add}

1. Mueve el foco al elemento.
2. Ejecuta el comando **Agregar o editar etiquetas**, en el grupo de comandos **Activación**. Consulta [](#commands).
3. En el diálogo **Agregar etiqueta** o **Editar etiqueta**, ingresa la etiqueta y, luego, selecciona **Aceptar**.

Para quitar una etiqueta, ejecuta **Agregar o editar etiquetas** en el elemento y, luego, selecciona **Eliminar etiqueta**. SandFly dice "No se puede etiquetar" cuando el elemento no se puede etiquetar.

Para etiquetar elementos desde el menú de SandFly, activa **Agregar o editar etiquetas** en **Menú de SandFly**. Está desactivado de forma predeterminada. Entonces, el menú de SandFly tiene **Etiquetas** para los elementos que se pueden etiquetar. Cuando el foco está en un elemento sin etiqueta, SandFly dice que hay etiquetas disponibles.

#### Administrar las etiquetas personalizadas {#scripts-labels-manage}

**Etiquetas personalizadas**, en la configuración de SandFly, enumera las apps que tienen etiquetas personalizadas. Selecciona una app para ver la lista de sus etiquetas, con la hora del último cambio de cada una. Selecciona una etiqueta para editarla o quitarla.

#### Exportar e importar etiquetas personalizadas {#scripts-labels-export}

**Copia de seguridad y restauración** > **Exportar configuración** incluye las etiquetas personalizadas. Consulta [](#profiles-export). Para compartir solo las etiquetas, expórtalas a un archivo.

- **Exportar etiquetas personalizadas**: guarda todas las etiquetas personalizadas en un archivo y abre la hoja para compartir de Android, donde eliges dónde enviarlo o guardarlo. SandFly dice "No hay nada para exportar. No agregaste ninguna etiqueta" cuando no hay ninguna.
- **Importar etiquetas personalizadas**: lee un archivo de etiquetas. En el diálogo **Importar etiquetas personalizadas a SandFly**, elige **Anular** para reemplazar tus etiquetas por las del archivo cuando las dos etiquetan el mismo elemento, u **Omitir** para conservar las tuyas.
- **Revertir etiquetas importadas**: borra las etiquetas importadas y recupera las etiquetas que reemplazó la importación. Se muestra después de una importación.
