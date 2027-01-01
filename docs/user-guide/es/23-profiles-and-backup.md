## Perfiles de configuración y copias de seguridad {#profiles}

Un perfil de configuración es un conjunto de opciones con nombre que SandFly usa en lugar de tu configuración mientras el perfil está en uso, en todas partes o solo en algunas apps y situaciones. **Copia de seguridad y restauración** guarda toda la configuración de SandFly en un archivo y la restaura desde un archivo. Los archivos de elementos contienen un solo tipo de elemento, como macros o perfiles de gestos, para compartirlos o pasarlos a otro teléfono.

Para los perfiles de gestos, que solo cambian los gestos, consulta [](#gestures). Para los perfiles de voz, consulta [](#speech).

### Perfiles de configuración {#profiles-settings-profiles}

Un perfil de configuración contiene solo las opciones que se cambiaron en él. Todas las demás opciones quedan como están sin perfiles. **Perfiles de configuración**, en la configuración de SandFly, muestra la lista de perfiles y marca con **En uso** los que están en uso.

Un perfil se puede usar de dos maneras:

- **Usar ahora** usa el perfil en todas partes, hasta que lo detienes. Solo se puede usar un perfil a la vez de esta manera. Consulta [](#profiles-use).
- **Usar automáticamente** y **Aplicaciones** usan el perfil en el contenido web, durante la lectura continua, mientras editas texto, en el modo de selección, mientras se muestran los comandos braille, en las apps que elijas o mientras se muestra un teclado que elijas. Consulta [](#profiles-automatic).

Un perfil puede contener la configuración principal de SandFly, la configuración del teclado braille y la de la pantalla braille, incluidos los gestos, las combinaciones de teclas, los perfiles de gestos y el perfil de gestos en uso. Un perfil no contiene claves de API, la licencia de SandFly Pro, la hora de la última búsqueda de actualizaciones, los scripts instalados y su configuración, los borradores de temas de sonido ni el estado de este teléfono, como qué instructivos y cuadros de diálogo ya se mostraron.

### Modo BlackBerry {#profiles-blackberry-mode}

**Modo BlackBerry**, al final de **Perfiles de configuración**, hace que SandFly funcione de forma parecida al lector de pantalla de BlackBerry 10. Es probable que sus gestos, teclas y sonidos no te resulten conocidos si no usaste BlackBerry 10. Al activarlo se abre el cuadro de diálogo **¿Activar el modo BlackBerry?**; selecciona **Activar** para confirmar. La primera vez, SandFly crea un perfil de configuración, **Modo BlackBerry**, y lo usa en ese momento. El perfil configura:

- **Gestos** > **Diseño de gestos** en **Gestos de BlackBerry**, con **Administrar en SandFly los deslizamientos con 2 dedos** activado. Consulta [](#gestures-layout).
- En los teléfonos con teclado, el **Mapa de teclas de BlackBerry**. Consulta [](#keyboards-phones).
- El tema de sonido **BlackBerry**, que SandFly instala. El tema tiene sonidos de SandFly, no de BlackBerry 10: ningún sonido cuando se mueve el foco, y sonidos para los cambios de pantalla, los clics, el desplazamiento, el final de una lista, los errores y cuando el teclado se muestra o se oculta. **Sonidos y vibraciones de controles** está desactivado. Consulta [](#sound).
- Sin sugerencias de uso, sin posiciones en listas y cuadrículas, sin anuncios de acciones disponibles ni de teclado mostrado u oculto. Los tipos de control se siguen diciendo, y los cambios de tono están activados.

Todas las demás opciones quedan como están. Para cambiar lo que configura el modo BlackBerry, cambia la configuración del perfil **Modo BlackBerry**; consulta [](#profiles-change-settings). Al desactivar el modo BlackBerry se deja de usar el perfil, y al volver a activarlo se usa el perfil con tus cambios. Para empezar de nuevo desde los valores predeterminados, elimina el perfil. **Activar o desactivar el modo BlackBerry**, en **SandFly** de la pantalla **Comandos**, hace lo mismo desde un gesto o una tecla, y también abre el cuadro de diálogo antes de activarlo.

El modo BlackBerry se usa en todas partes, igual que un perfil con **Usar ahora**, así que reemplaza a otro perfil que se esté usando de esa manera.

### Agregar un perfil de configuración {#profiles-add}

1. Ve a **Perfiles de configuración** > **Nuevo perfil de configuración**.
2. Escribe un nombre, o deja el campo vacío para usar el nombre sugerido, como "Perfil 2".
3. Selecciona **Aceptar**.

El perfil nuevo todavía no configura nada. Para agregarle opciones, consulta [](#profiles-change-settings).

### Cambiar la configuración de un perfil {#profiles-change-settings}

1. Ve a **Perfiles de configuración** y selecciona el perfil.
2. Selecciona **Cambiar configuración**.

SandFly dice "Los cambios van a <nombre>" y abre la configuración de SandFly con el perfil aplicado. Cada opción que cambies se guarda en el perfil. Cuando vuelves a la pantalla del perfil o a **Perfiles de configuración**, o abres otra app, SandFly dice "Cambios guardados en <nombre>".

Una opción que cambias mientras un perfil en uso la configura, como la velocidad de habla cambiada con los controles de lectura, también se guarda en ese perfil. Las demás opciones que cambies se aplican sin perfiles.

Para ver la configuración de un perfil, ve a la pantalla del perfil. **Configuración de este perfil** muestra cada opción con su título y su ubicación en la configuración de SandFly. Para quitar una opción del perfil, selecciónala y luego selecciona **Quitar**. La opción vuelve a tener su valor sin el perfil.

### Usar un perfil ahora {#profiles-use}

1. Ve a **Perfiles de configuración** y selecciona el perfil.
2. Selecciona **Usar ahora**.

El perfil se usa en todas partes, incluida la configuración de SandFly. Para dejar de usarlo, selecciona **Dejar de usar** en la misma pantalla.

Estos comandos, del grupo de comandos **SandFly**, eligen el perfil que se usa en todas partes. No están asignados de forma predeterminada. Consulta [](#commands).

- **Elegir perfil de configuración**: abre un menú con **Ningún perfil de configuración** y los perfiles.
- **Perfil de configuración siguiente** y **Perfil de configuración anterior**: recorren los perfiles y **Ningún perfil de configuración**.

SandFly dice el nombre del perfil, como "Perfil de lectura", o "Ningún perfil de configuración".

### Usar un perfil automáticamente {#profiles-automatic}

En la pantalla de un perfil:

- **Usar automáticamente** > **Contenido web**: usa el perfil mientras el foco está en el contenido web.
- **Usar automáticamente** > **Lectura continua**: usa el perfil durante la lectura continua, como Leer desde la parte superior.
- **Usar automáticamente** > **Edición de texto**: usa el perfil mientras el foco está en un campo de edición, o en el teclado que escribe en él.
- **Usar automáticamente** > **Modo de selección de texto**: usa el perfil mientras el modo de selección está activado. Consulta [](#typing-select-text).
- **Usar automáticamente** > **Comandos braille**: usa el perfil mientras se muestran los comandos braille en la pantalla, incluidas la búsqueda de apps y **Buscar texto** iniciadas desde ellos. Se detiene cuando se cierran los comandos braille, también cuando se cierran para el teclado braille. Requiere Android 11 o versiones posteriores. Consulta [](#braille-commands).
- **Aplicaciones** > **Agregar aplicación**: usa el perfil mientras se muestra la app que elijas. Para quitar una app, selecciónala y luego selecciona **Quitar**.
- **Teclados** > **Agregar teclado**: usa el perfil mientras se muestra el teclado que elijas. La lista tiene los teclados activados en la configuración de Android. Para quitar un teclado, selecciónalo y luego selecciona **Quitar**.

Los perfiles que se usan automáticamente no se usan en la configuración de SandFly, para que la configuración de SandFly muestre tus opciones sin ellos. Tampoco se usan mientras SandFly está desactivado.

#### Cuando varios perfiles configuran la misma opción {#profiles-order}

Puede haber varios perfiles en uso a la vez. Cuando configuran la misma opción, gana el perfil usado con **Usar ahora** y, después, el perfil que está más arriba en la lista de **Perfiles de configuración**. Para cambiar el orden, usa **Mover hacia arriba** y **Mover hacia abajo** en la pantalla de un perfil.

### Cambiar el nombre, mover o eliminar un perfil {#profiles-manage}

La pantalla de un perfil también tiene:

- **Cambiar nombre**: cambia el nombre del perfil.
- **Mover hacia arriba** y **Mover hacia abajo**: mueven el perfil en la lista.
- **Exportar a archivo**: guarda el perfil en un archivo de elementos. Consulta [](#profiles-item-files).
- **Eliminar**: elimina el perfil, después de que lo confirmas.

### Hacer una copia de seguridad y restaurar la configuración {#profiles-backup}

**Copia de seguridad y restauración** guarda toda la configuración de SandFly y tu propio contenido en un archivo, y los reemplaza por los de un archivo, por ejemplo, para configurar otro teléfono de la misma manera. **Exportar configuración**, **Importar configuración** y **Referencia del formato de archivo de exportación** no están en los relojes.

En las versiones con SandFly Pro, **Copia de seguridad y restauración** también tiene **Sincronización de la configuración**, que mantiene la misma configuración en varios dispositivos. Consulta [](#pro-sync).

#### Exportar la configuración {#profiles-export}

1. Ve a **Copia de seguridad y restauración** > **Exportar configuración**.
2. Elige dónde guardar el archivo. El nombre sugerido es `sandfly-settings.zip`.

SandFly dice "Se exportó la configuración. No se incluyen las claves de API".

El archivo .zip contiene toda la configuración de SandFly y además:

- Las etiquetas personalizadas.
- Los perfiles de configuración. Las opciones se guardan como están sin perfiles, y los perfiles por separado.
- Los scripts instalados.
- Los temas de sonido y los sonidos que cambiaste en el tema Backtalk.
- La imagen del fondo de pantalla.

No incluye:

- Las claves de API, para que puedas compartir o sincronizar el archivo.
- La licencia de SandFly Pro. En otro teléfono, activa SandFly Pro como un dispositivo aparte. Consulta [](#pro).
- La hora de la última búsqueda de actualizaciones.
- Los modelos de IA y de reconocimiento de voz descargados, los registros y los informes de problemas.
- Los borradores de temas de sonido.
- El inicio de sesión de la cuenta de SandFly.
- Los marcadores de posición. Consulta [](#reading-place-markers-manage).
- La clave de canal de NVDA remoto y los certificados de retransmisión de confianza en este teléfono. Consulta [](#nvda-remote-settings).

#### Importar la configuración {#profiles-import}

1. Ve a **Copia de seguridad y restauración** > **Importar configuración**.
2. Elige el archivo de configuración.

La configuración del archivo reemplaza tu configuración, y SandFly dice "Configuraciones importadas". Las opciones que el archivo no contiene y las claves de API de este teléfono quedan como están. Los perfiles de configuración en uso se vuelven a aplicar sobre la configuración importada.

Las etiquetas personalizadas, los perfiles de configuración, los scripts y los temas de sonido del archivo se agregan. Cada uno reemplaza al de este teléfono que tenga el mismo elemento, nombre o ID; los demás se quedan. La imagen del fondo de pantalla del archivo reemplaza la de este teléfono.

**Importar configuración** también lee un archivo de configuración con la extensión .json, exportado por una versión anterior de SandFly, y un archivo de configuración exportado desde Backtalk. Las opciones de un archivo de Backtalk reemplazan las de SandFly, y las opciones que solo tiene SandFly quedan como están.

Si SandFly dice "Este archivo no es un archivo de configuración SandFly o Backtalk, o no se pudo leer", el archivo no es un archivo de configuración o está dañado, un archivo .json pesa más de 5 MB, o un archivo .zip pesa más de 300 MB descomprimido. No se cambia nada.

### Archivos de elementos {#profiles-item-files}

Un archivo de elementos contiene elementos de SandFly de uno o más tipos, sin otras opciones. Puedes exportar elementos, compartirlos, editarlos, escribirlos a mano o con un chat de IA, e importarlos en cualquier teléfono con SandFly. Un archivo de elementos no es un archivo de configuración: **Importar configuración** no lo lee, e **Importar desde archivo** no lee un archivo de configuración.

Cada una de estas pantallas tiene **Exportar a archivo** e **Importar desde archivo**:

| Elementos | Pantalla |
| --- | --- |
| Macros | **Macros** |
| Gestos | **Gestos** (exporta el diseño de gestos en uso como perfil de gestos) |
| Perfiles de gestos | **Gestos** > **Perfiles de gestos** |
| Gestos en apps | **Gestos** > **Gestos en apps** |
| Combinaciones de teclas en apps | **Combinaciones de teclas** > **Combinaciones de teclas en apps** |
| Mapas de teclas | **Combinaciones de teclas** (exporta el mapa de teclas en uso) |
| Perfiles de configuración | **Perfiles de configuración** |
| Diccionario de voz | **Voz** > **Diccionario de voz** |
| Diccionario de símbolos | **Voz** > **Diccionario de símbolos** |
| Diccionario braille | **Braille** > **Diccionario braille** |
| Caracteres braille personalizados | **Braille** > **Teclado braille** > **Caracteres braille personalizados** |
| Comandos por voz personalizados | **Comandos por voz** |

Los archivos de elementos no están disponibles en los relojes.

#### Exportar elementos a un archivo {#profiles-item-export}

1. Ve a la pantalla de los elementos.
2. Selecciona **Exportar a archivo**.
3. Elige dónde guardar el archivo.

**Exportar a archivo** en una pantalla de lista guarda todos los elementos de la lista. En la pantalla de un solo elemento, como un perfil de configuración, guarda ese elemento. SandFly dice "Exportado" o "No se pudo exportar".

#### Importar elementos desde un archivo {#profiles-item-import}

1. Ve a cualquiera de las pantallas de la tabla de [](#profiles-item-files).
2. Selecciona **Importar desde archivo**.
3. Elige el archivo de elementos.

SandFly importa todos los elementos del archivo, sin importar desde qué pantalla lo importes, excepto en la pantalla **Gestos**, donde un perfil de gestos cambia los gestos del diseño en uso; consulta [](#gestures-files). SandFly dice lo que importó, por ejemplo: "Importado: 2 macros, 1 perfil de gestos". Un elemento importado reemplaza al elemento del mismo tipo con el mismo nombre, sin distinguir mayúsculas de minúsculas. Los demás elementos se quedan. Las entradas de diccionario reemplazan a las entradas con el mismo texto a buscar en la misma app y el mismo motor de texto a voz. Cuando una de esas entradas tiene otro reemplazo, SandFly pregunta primero: **Reemplazar** importa las entradas del archivo en su lugar, y **Conservar existentes** conserva las entradas de este teléfono e importa solo las demás entradas. Los caracteres braille personalizados reemplazan a los que tienen el mismo texto en la misma tabla braille. Los comandos por voz personalizados reemplazan a los que tienen la misma frase. Los mapas de teclas importados siempre son mapas de teclas personalizados.

Después de importar, SandFly muestra lo que dejó fuera, como comandos, gestos, teclas y opciones desconocidos, y las expresiones regulares que rechaza. Si el archivo es un archivo de configuración, SandFly dice "Este es un archivo de configuración. Impórtalo con Copia de seguridad y restauración > Importar configuración". Los archivos de elementos son texto UTF-8; SandFly no importa un archivo con otra codificación, y dice "Este archivo no es texto UTF-8 y no se importó". Los mensajes sobre un archivo que no se importó, o sobre elementos que se dejaron fuera, se muestran en un diálogo.

#### Compartir elementos en el directorio de SandFly {#profiles-item-directory}

Las macros, los perfiles de gestos, los mapas de teclas y los gestos y las combinaciones de teclas de una app se pueden subir al directorio de SandFly, donde otros usuarios de SandFly los encuentran y los instalan. Para subir elementos necesitas una cuenta de SandFly; consulta [](#sandfly-account).

Para subir un elemento:

1. Abre su pantalla: una macro, un perfil de gestos, una app en **Gestos en apps** o **Combinaciones de teclas en apps**, o **Combinaciones de teclas** con el mapa de teclas en uso.
2. Selecciona **Subir al directorio de SandFly**.
3. Escribe una **Descripción**, o déjala vacía, y selecciona **Aceptar**.
4. Lee el mensaje sobre el derecho de distribución y luego selecciona **Aceptar y subir**.

Una subida incluye las macros que ejecuta el elemento y las macros que ejecutan esas macros. Las subidas de cada cuenta se identifican por tipo y nombre, y las de una app, por su paquete. Si subes otra vez el mismo nombre o la misma app, se crea la versión siguiente de tu subida, numerada 1, 2, etc. Se rechaza una subida que es igual a su última versión. Otras personas pueden subir elementos con los mismos nombres; cada uno es un elemento distinto.

Para instalar un elemento, selecciona **Directorio de SandFly** en la pantalla **Macros**, **Perfiles de gestos**, **Gestos en apps** o **Combinaciones de teclas en apps**, o en **Mapa de teclas** de la pantalla **Combinaciones de teclas**. En la pantalla de una app, **Directorio de SandFly** muestra las subidas para esa app. Selecciona un elemento y luego **Instalar**, **Reseñas** o **Informar**. Al instalar, se importan el elemento y sus macros igual que con **Importar desde archivo**. Cuando reemplaza elementos de este teléfono con los mismos nombres, SandFly los muestra y te pregunta primero; elige **Sustituir** para instalar.

Los elementos instalados desde el directorio y los elementos que subiste muestran su versión en la lista. Cuando se sube una versión más nueva, el elemento aparece en **Actualizaciones**, al principio de la lista. Selecciónalo y elige **Instalar** para actualizarlo. Los elementos instalados no se actualizan automáticamente.

**Buscar**, **Categoría**, **Ordenar por**, **Mostrar más**, **Cuenta de SandFly**, **Tus subidas** y **Notificaciones de reseñas** funcionan igual que para los scripts; consulta [](#scripts-directory). Para las reseñas, consulta [](#scripts-directory-reviews).

#### Escribir un archivo de elementos {#profiles-item-reference}

**Copia de seguridad y restauración** > **Referencia del formato de archivo de exportación** guarda un documento, `sandfly-file-format.md`, que describe los archivos de elementos, seguido de los gestos, comandos y opciones de este teléfono, con el valor que tiene ahora cada opción. Para que un chat de IA escriba elementos por ti, dale este archivo con una descripción de los elementos, guarda la respuesta como archivo e impórtala con **Importar desde archivo**.

El formato se describe en [](#api-item-files).
