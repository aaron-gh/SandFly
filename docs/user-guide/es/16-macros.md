## Macros {#macros}

Una macro es una lista de pasos con nombre que SandFly ejecuta uno tras otro: comandos, toques en elementos, texto escrito, esperas, y pasos que revisan la pantalla y repiten u omiten otros pasos. Cada macro es un comando, así que un gesto, una combinación de teclas, un elemento de menú, un comando por voz o un acceso directo en la pantalla principal pueden ejecutarla.

Las macros se crean en **Macros** en la configuración de SandFly, agregando pasos o grabando lo que haces. En los relojes, las macros no ofrecen los pasos que necesitan la compilación para teléfonos; consulta [](#devices-watch-settings). Para los scripts, que pueden hacer más que las macros, consulta [](#scripts).

### Crear una macro {#macros-add}

1. En la configuración de SandFly, elige **Macros**.
2. Elige **Agregar macro** y escribe un nombre. SandFly abre la pantalla de la macro nueva.
3. Elige **Agregar paso**, luego el tipo de paso, y completa lo que hace. Consulta [](#macros-steps).
4. Repite el paso 3 para cada paso.
5. Para probar la macro, elige **Ejecutar ahora**.
6. Para ejecutarla con un gesto o una combinación de teclas, elige **Gestos y combinación de teclas**. Consulta [](#commands-assign).

Para crear los pasos haciéndolos, consulta [](#macros-record).

Para crear una macro que solo se ejecute en la app que está en primer plano, abre el menú de SandFly y elige **Agregar macro para esta app**, o ejecuta el comando del mismo nombre. SandFly abre la lista de macros de esa app en **Macros** y pide el nombre de la macro nueva. El elemento no se muestra en la pantalla de bloqueo ni mientras SandFly está en primer plano. **Agregar macro**, en la categoría **Macros** de la pantalla de una app en **Gestos** > **Gestos en apps**, hace lo mismo para esa app; consulta [](#gestures-in-apps).

### La pantalla Macros {#macros-screen}

La pantalla **Macros** tiene:

- **Agregar macro**: crea una macro para todas las apps.
- **Agregar carpeta**: crea una carpeta para macros y la abre. Consulta [](#macros-folders).
- **Agregar app**: elige una app y abre la lista de sus macros, donde **Agregar macro** crea una macro que solo se ejecuta en esa app.
- **Importar desde archivo** y **Exportar a archivo**: leen macros de un archivo, o guardan todas las macros en uno. En la lista de una app, **Exportar a archivo** guarda las macros de esa app. Consulta [](#api-item-files).
- **Directorio de SandFly**: macros que subieron usuarios de SandFly. Consulta [](#profiles-item-directory).
- **Mostrar como**: muestra las carpetas, las apps y las macros de las pantallas de Macros como **Lista** o **Cuadrícula**. Lista de forma predeterminada. En una cuadrícula, son celdas; los encabezados y las acciones ocupan todo el ancho de la pantalla.
- **Columnas**: mientras **Mostrar como** es **Cuadrícula**, la cantidad de celdas por fila: **Automática**, o de 2 a 6. **Automática**, el valor predeterminado, da dos, o tres en pantallas de al menos 600 dp de ancho.
- **Carpetas**: las carpetas de las macros para todas las apps, con la cantidad de macros de cada una.
- **Todas las apps**: las macros para todas las apps que no están en una carpeta.
- **Apps**: cada app que tiene macros, con la cantidad de sus macros. Elige una app para abrir su lista.

La lista de una app tiene **Agregar macro**, **Agregar carpeta**, **Exportar a archivo**, las carpetas de las macros de esa app y sus macros que no están en una carpeta.

Cada macro de una lista tiene las acciones de accesibilidad **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final** y **Mover antes de…**, que la mueven en esa lista. **Mover antes de…** muestra las demás macros de la lista y mueve la macro justo antes de la que elijas. Una macro movida queda justo antes o después de la macro que pasa, también en el menú **Acciones**, el menú de su carpeta y la categoría **Macros** de **Comandos**.

Las macros también se guardan en las copias de seguridad de la configuración. Consulta [](#profiles).

#### Carpetas {#macros-folders}

Las carpetas ordenan las macros de una lista. Las macros para todas las apps y las macros de cada app tienen sus propias carpetas. Los gestos, las combinaciones de teclas, los comandos por voz, los menús y los accesos directos en la pantalla principal ejecutan igual que antes una macro que está en una carpeta. Una carpeta también es un comando, que abre un menú con las macros que contiene. Consulta [](#macros-folder-command).

Para poner una macro en una carpeta, elige **Carpeta** en la pantalla de la macro y luego la carpeta. **Sin carpeta** saca la macro de su carpeta, y **Agregar carpeta** crea una carpeta y pone la macro en ella. Cambiar la **App** de una macro la saca de su carpeta.

La pantalla de una carpeta tiene:

- **Agregar macro**: crea una macro en la carpeta.
- **Exportar a archivo**: guarda las macros de la carpeta. Consulta [](#api-item-files).
- **Gestos y combinación de teclas**: los gestos, la combinación de teclas y los menús que abren el menú de la carpeta. Consulta [](#macros-folder-command).
- **Mostrar el menú como**: muestra el menú de la carpeta como **Lista** o **Cuadrícula**. Mientras es **Cuadrícula**, **Columnas** aparece a continuación y define la cantidad de columnas. Consulta [](#commands-menu-grid).
- **Cambiar nombre**: cambia el nombre de la carpeta. Si le pones el nombre de otra carpeta de la lista, sus macros pasan a esa carpeta; se quitan los gestos, las teclas y los menús de la carpeta renombrada.
- **Eliminar carpeta**: elimina la carpeta, después de que confirmas. Sus macros no se eliminan; salen de la carpeta. Se quitan los gestos, las teclas y los menús que abren la carpeta.
- Las macros de la carpeta.

Las carpetas se guardan en los archivos de elementos, en las copias de seguridad de la configuración y en la sincronización de la configuración. Una macro importada desde un archivo sin carpeta se queda en la carpeta de la macro que reemplaza. Lo que se sube al directorio de SandFly no incluye carpetas.

#### Ejecutar una macro desde una carpeta {#macros-folder-command}

Cada carpeta es un comando de la categoría **Macros**: **Carpeta de macros** y el nombre de la carpeta y, en las carpetas de una app, el nombre de la app a continuación. El comando abre un menú con las macros de la carpeta, en el orden que tienen en la pantalla de la carpeta. Elegir una macro la ejecuta. Una carpeta sin macros dice "No hay elementos en el menú".

Para asignar un gesto o una combinación de teclas a una carpeta:

1. En la configuración de SandFly, elige **Macros** y luego la carpeta. Para una carpeta de una app, elige primero la app.
2. Elige **Gestos y combinación de teclas**.
3. Elige **Agregar gesto**, o elige **Combinación de teclas**. Consulta [](#commands-assign).

En la misma pantalla, **Agregar al menú de SandFly** y **Agregar al menú de borde** agregan la carpeta a un menú. En el menú de SandFly y en los menús personalizados, una carpeta es un submenú con sus macros. Una carpeta también está en la categoría **Macros** de **Comandos**, y en la de las listas de comandos de los menús, de los controles de lectura personalizados y de los comandos por voz.

El menú lista las macros de la carpeta al abrirse, así que incluye las macros que se agregan a la carpeta después. Cambiar el nombre de la carpeta conserva sus gestos, teclas y menús.

### La pantalla de una macro {#macros-macro-screen}

La pantalla de una macro tiene:

- **Ejecutar ahora**: ejecuta la macro. Cuando SandFly está desactivado, muestra "SandFly está desactivado".
- **Agregar paso**: agrega un paso. Debajo, SandFly muestra dónde va el paso: **Al final**, **Al principio** o después de un paso. Un paso nuevo va después del último paso que agregaste, para que los pasos que agregas después de **Si** o de una repetición queden dentro de su bloque.
- **Grabar pasos**: graba pasos donde los agrega **Agregar paso**. Consulta [](#macros-record).
- **Ejecutar solo cuando**: una condición que se debe cumplir para que la macro se ejecute. **Siempre** de forma predeterminada. Cuando no se cumple la condición, la macro no hace nada, y **Ejecutar ahora** dice "No se ejecutó la macro. Ejecutar solo cuando: no se cumple". Consulta [](#macros-conditions).
- **App**: la app en la que se ejecuta la macro, o **Todas las apps**, el valor predeterminado. Una macro con una app solo se ejecuta mientras esa app está en primer plano; en otro lugar, **Ejecutar ahora** dice "No se ejecutó la macro. Solo se ejecuta en" y el nombre de la app.
- **Carpeta**: la carpeta en la que aparece la macro, o **Sin carpeta**. Consulta [](#macros-folders).
- **Ejecutar al conectarse un dispositivo de audio** y **Ejecutar al desconectarse un dispositivo de audio**: ejecutan la macro cuando se conecta o se desconecta un dispositivo de audio: **Cualquier dispositivo**, **Dispositivo Bluetooth**, **Auriculares con cable**, que incluye los dispositivos de audio USB, o un dispositivo por su nombre. La lista nombra los dispositivos conectados ahora y los que se conectaron antes. **Desactivado** de forma predeterminada. Consulta [](#macros-audio-devices).
- **Mostrar en Acciones**: lista la macro en el menú **Acciones** y en el control de lectura **Acciones** de cada elemento de su app, o de todas las apps con **Todas las apps**, después de las acciones de la app. Elegirla ahí ejecuta la macro. Desactivada de forma predeterminada.
- **Mostrar en Acciones solo si**: se muestra con **Mostrar en Acciones** activada. Una condición que se debe cumplir para que el elemento enfocado liste la macro. Con una condición, la macro cuenta como una acción del elemento para **Cambiar el control de lectura automáticamente**, así que se selecciona el control de lectura **Acciones** sobre él; sin condición, no.
- **Detener sin aviso si No encontrado o Tiempo agotado**: la macro se detiene sin decir nada cuando no se encuentra el elemento de un paso o cuando se agota el tiempo de un paso **Esperar hasta que**. Desactivada de forma predeterminada.
- **Pasos**: los pasos en orden. Los pasos que están dentro de un **Si** o de una repetición aparecen con sangría.
- **Gestos y combinación de teclas**: los gestos, las teclas de flecha, las celdas braille y la combinación de teclas que ejecutan la macro.
- **Agregar a la pantalla principal**: agrega un acceso directo en la pantalla principal que ejecuta la macro en la pantalla desde la que lo abres. Cambiar el nombre de la macro cambia el del acceso directo; eliminar la macro lo inhabilita. No todos los launchers admiten accesos directos.
- **Cambiar nombre**, **Exportar a archivo**, **Subir al directorio de SandFly** y **Eliminar macro**. Lo que se sube incluye las macros que ejecuta la macro. Consulta [](#profiles-item-directory).

Elige un paso para estas acciones, que también son acciones de accesibilidad del paso: **Editar**, **Agregar paso después de**, **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final**, **Mover antes de…** y **Eliminar**. **Mover antes de…** lista los demás pasos y mueve el paso justo antes del que elijas. Eliminar un **Si** o una repetición también elimina sus pasos **Si no, si**, **Si no** y de fin, y conserva los pasos que contiene. Una macro tiene como máximo 200 pasos.

Cuando los bloques de una macro no coinciden, como un **Si** sin **Fin del si**, la pantalla muestra el paso y el problema en **Pasos**, y la macro no se ejecuta.

### Pasos {#macros-steps}

**Agregar paso** ofrece estos pasos:

- **Ejecutar comando**: ejecuta cualquier comando excepto una macro. Elige una categoría y luego el comando.
- **Tocar elemento**: activa el primer elemento de la pantalla cuyo texto o descripción contiene un texto, sin distinguir mayúsculas de minúsculas. Primero va un elemento cuyo texto completo es ese texto. SandFly espera a que aparezca el elemento, 3 segundos de forma predeterminada, según **Segundos de espera del elemento**.
- **Tocar en una posición**: toca la pantalla en una X y una Y en píxeles desde la esquina superior izquierda. Requiere Android 11 o versiones posteriores.
- **Mantener presionado el elemento**: toca el centro de un elemento durante **Segundos de presión**, 1 segundo de forma predeterminada, y luego levanta el dedo en el mismo lugar, o lo desliza hacia arriba, abajo, la izquierda o la derecha una distancia en dp antes de levantarlo. Para botones que actúan mientras se mantienen presionados, como el botón de mensaje de voz de una app de chat. Requiere Android 11 o versiones posteriores.
- **Enfocar elemento**: encuentra un elemento como **Tocar elemento** y le mueve el foco de accesibilidad, lo que hace que se lea.
- **Decir elemento**: encuentra un elemento como **Tocar elemento** y lee su nombre sin mover el foco.
- **Mantener presionado o desplazar un elemento**: mantiene presionado un elemento, o lo desplaza hacia adelante o hacia atrás, una cantidad de veces. Para un elemento que no puede hacerlo, SandFly usa el elemento más cercano a su alrededor que sí puede, como una barra de búsqueda. Un desplazamiento sin texto de elemento desplaza la lista más grande de la pantalla.
- **Decir texto**: lee un texto.
- **Escribir texto**: escribe un texto en el campo de edición enfocado, en el cursor. Con **Reemplazar texto del campo**, el texto reemplaza el texto del campo.
- **Abrir app**: abre una app.
- **Más pasos**: pasos que actúan fuera de la pantalla. Consulta [](#macros-more-steps).
- **Esperar**: espera una cantidad de segundos, hasta 600.
- **Esperar hasta que**: espera hasta que se cumple una condición. **Segundos de espera** es 10 de forma predeterminada; la macro se detiene cuando se agota el tiempo.
- **Si**, **Si no, si**, **Si no** y **Fin del si**: ejecutan los pasos de la primera rama cuya condición se cumple. Consulta [](#macros-if).
- **Repetir**, **Repetir mientras**, **Fin de repetir** y **Salir del bucle**: ejecutan pasos más de una vez. Consulta [](#macros-repeat).
- **Detener macro**: detiene la macro.

Cuando falla un paso, SandFly dice "Se detuvo la macro. Falló:" y el paso, y la macro se detiene. Cuando no se encuentra el elemento de un paso, SandFly dice "Se detuvo la macro. No se encontró:" y el texto del elemento. Un paso **Esperar hasta que** que se queda sin tiempo dice "Se detuvo la macro. Tiempo agotado:" y el paso. Con **Detener sin aviso si No encontrado o Tiempo agotado** activada, la macro se detiene sin decir nada en estos dos casos.

#### Encontrar elementos {#macros-find-items}

Los pasos y las pruebas que encuentran un elemento tienen estos campos:

- **Texto del elemento**: el texto que se busca.
- **Expresión regular**: lee **Texto del elemento** como una expresión regular, que coincide en cualquier parte del texto sin distinguir mayúsculas de minúsculas. Los grupos repetidos no pueden contener repeticiones ni `|`, como `(a+)+`. Consulta [](#speech-regular-expressions).
- **Buscar en**: dónde buscar. **Cualquier texto**, el valor predeterminado, o solo **Texto**, **Descripción**, **Sugerencia**, **Estado**, **Información sobre la herramienta** o **ID de recurso**. Un ID de recurso coincide con su paquete o sin él, así que `send` coincide con `com.example:id/send`.
- **Tipo de elemento**, excepto en **El foco está dentro de un elemento**: **Cualquier tipo**, el valor predeterminado, o solo los elementos que son **Se puede tocar**, **Se puede mantener presionado**, **Editable**, **Desplazable**, **Ajustable**, **Marcable**, **Marcado**, **Seleccionado**, **Encabezado** o **Activado**. Con **Se puede tocar**, **Tocar elemento** toca un botón y no un encabezado con el mismo texto. Las pruebas piden el tipo de elemento después del texto.

Para ver qué tiene un elemento en cada campo y de qué tipos es, usa **Inspeccionar elemento enfocado**. Consulta [](#macros-inspect).

#### Más pasos {#macros-more-steps}

- **Reproducir sonido**: reproduce uno de los sonidos de SandFly.
- **Vibrar** y **Reproducir tono**.
- **Copiar texto**: copia un texto al portapapeles.
- **Abrir vínculo**: abre una dirección.
- **Abrir página de configuración**: abre una página de la configuración de Android, como Wi-Fi, Bluetooth o Batería.
- **Compartir texto**: abre la pantalla para compartir con un texto.
- **Establecer volumen**: establece en porcentaje el volumen de un flujo de audio, como multimedia, tono de llamada o accesibilidad.
- **Establecer modo de timbre**: normal, vibración o silencio.
- **Configuración del dispositivo**: cambia un control del panel de configuración rápida de SandFly, como Wi-Fi, la linterna, No interrumpir o el brillo: **Activar**, **Desactivar** o **Activar o desactivar** para un interruptor; un número, un porcentaje como 50%, o +1 o -1 para un control deslizante; una opción, o la siguiente, para una elección. Consulta [](#display).
- **Tecla multimedia**: **Reproducir o pausar**, **Reproducir**, **Pausar**, **Siguiente**, **Anterior**, **Detener**, **Retroceder** o **Avanzar**.
- **Establecer temporizador**: una cantidad de segundos, hasta 86,400, con una etiqueta opcional.
- **Establecer alarma**: una hora como 08:30, con una etiqueta opcional.
- **Llamar**: llama a un número de teléfono.
- **Enviar mensaje**: escribe un mensaje a un número de teléfono.
- **Abrir cámara**: para una foto o un video.
- **Presionar teclas**: presiona teclas, como `tab enter`. Requiere Shizuku. Consulta [](#updates-shizuku).
- **Mostrar mensaje**: muestra un diálogo con un texto y espera hasta que lo cierras.
- **Establecer valor**: guarda un texto como un valor con nombre.
- **Descargar vínculo**: guarda como valor el texto de una dirección https.
- **Traducir texto**: traduce un texto al idioma del dispositivo y lo guarda como valor. Consulta [](#translation).
- **Preguntar a la IA**: envía un texto, como `Summarize this: {clipboard}`, al servicio de IA en uso y guarda la respuesta como valor. Solo texto, sin captura de pantalla. Con SandFly Pro, la solicitud cuenta para el límite mensual. Cuando no hay ningún servicio de IA o la solicitud falla, la macro se detiene. Consulta [](#descriptions-ai-services).

Los nombres de los valores usan letras, dígitos, puntos, guiones y guiones bajos. Los valores se conservan entre ejecuciones, para todas tus macros juntas.

Los textos de **Decir texto**, **Escribir texto** y los pasos anteriores pueden contener valores como `{name}`, y estos valores que tiene toda ejecución: `{item}`, el texto del elemento enfocado; `{clipboard}`; `{time}`; `{date}`; `{battery}`, el nivel de batería; `{audio}`, los nombres de los dispositivos de audio conectados, como auriculares Bluetooth, separados por comas; y `{device.wifi}` y similares, el estado de una configuración del dispositivo.

Para agregar un valor a un texto, elige **Insertar valor** debajo del campo de texto y luego el valor. Los valores que guardan tus pasos aparecen primero. SandFly escribe el nombre del valor en el cursor, entre llaves. Un texto puede tener hasta 10,000 caracteres, y un valor también.

### Condiciones {#macros-conditions}

Una condición es una lista de pruebas. **Si**, **Si no, si**, **Repetir mientras**, **Esperar hasta que**, **Ejecutar solo cuando** y **Mostrar en Acciones solo si** tienen una cada uno. Elige el paso, o la opción, para abrir su condición.

La pantalla de condición tiene **Agregar prueba** y **Pruebas**, y para **Esperar hasta que**, **Segundos de espera**. Una condición sin pruebas siempre se cumple.

Las pruebas son:

- **Elemento en pantalla**: un elemento de la pantalla con un texto, y de un tipo de elemento si eliges uno. Consulta [](#macros-find-items).
- **Elemento enfocado**: el elemento con el foco de accesibilidad, o los elementos que contiene, tienen un texto, un tipo de elemento o ambos. El texto es opcional.
- **El foco está dentro de un elemento**: el elemento enfocado está dentro de un elemento con un texto, o es uno, como un reproductor de video que se encuentra por su ID de recurso.
- **Aplicación en primer plano**: una app está en primer plano.
- **Teclado visible**: se muestra el teclado en pantalla.
- **Pantalla bloqueada**: se muestra la pantalla de bloqueo.
- **Valor**: un valor contiene un texto o, con **contiene** vacío, tiene un valor asignado. El nombre también puede ser uno de los valores que tiene toda ejecución, sin llaves, como `battery`, `audio` o `device.bluetooth`; una configuración del dispositivo que es un interruptor vale `on` u `off`, así que `device.bluetooth` indica si Bluetooth está activado, no si hay un dispositivo conectado. `audio` tiene un valor mientras hay un dispositivo de audio conectado. Con **Expresión regular**, el texto es una expresión regular, que se busca en cualquier parte del valor sin distinguir mayúsculas de minúsculas. Consulta [](#speech-regular-expressions).

Cuando una condición tiene pruebas, **Agregar prueba** primero pregunta **Unir con y** o **Unir con o**. Elige una prueba para estas acciones:

- **Editar**.
- **Cambiar a**: invierte la prueba, como **Teclado oculto**, **Pantalla desbloqueada**, **Sin elemento en pantalla** o **Aplicación no en primer plano**.
- **Unir con y** o **Unir con o**, para las pruebas después de la primera.
- **Mover hacia arriba**, **Mover hacia abajo**, **Mover al principio**, **Mover al final**, **Mover antes de…** y **Eliminar**.

"Y" va antes que "o": la condición se cumple cuando se cumplen todas las pruebas de uno de los grupos que separa "o". Una condición tiene como máximo 20 pruebas.

#### Si {#macros-if}

**Agregar paso** > **Si** pide una prueba y agrega **Si** con su **Fin del si**. Los pasos que agregas a continuación van entre los dos. **Si no, si** agrega otra rama con una condición, y **Si no**, una rama para cuando no se cumple ninguna condición anterior. Un **Si no, si** o **Si no** agregado justo después de **Fin del si** va antes de él.

#### Repetir {#macros-repeat}

- **Repetir**: ejecuta los pasos hasta **Fin de repetir** una cantidad de veces, de 1 a 1,000.
- **Repetir mientras**: ejecuta los pasos hasta **Fin de repetir** mientras se cumple una condición, hasta 1,000 veces en una ejecución de la macro. Después de 1,000 veces, SandFly dice "Se detuvo la macro. Se repitió 1000 veces:" y el paso, y la macro se detiene. Cuando un paso con un elemento falla dentro de **Repetir mientras** y la condición ya no se cumple, la repetición termina y la macro continúa después de **Fin de repetir**.
- **Salir del bucle**: continúa después del **Fin de repetir** de la repetición en la que está.

**Agregar paso** agrega una repetición con su **Fin de repetir**, y los pasos que agregas a continuación van dentro de ella.

Para desplazar una lista hasta que aparezca un elemento y luego abrirlo:

1. Agrega **Repetir mientras** con la prueba **Elemento en pantalla**, el texto del elemento y **Cambiar a** para que diga **Sin elemento en pantalla**.
2. Agrega **Mantener presionado o desplazar un elemento**, **Desplazarse hacia adelante**, sin texto de elemento.
3. Después de **Fin de repetir**, agrega **Tocar elemento** con el texto del elemento.

### Grabar una macro {#macros-record}

SandFly puede grabar los pasos de una macro mientras los haces en las apps.

Para grabar una macro nueva:

1. Ve a la pantalla donde empieza la macro.
2. Usa el comando **Grabar una macro**, de la categoría **Macros**. Primero asígnalo a un gesto o agrégalo al menú de SandFly. Consulta [](#commands-assign) y [](#commands-edit-menu).
3. SandFly crea una macro con el nombre "Grabada" y la fecha y la hora, y muestra la notificación **Grabando pasos de la macro**.
4. Haz los pasos.
5. Para detener la grabación, usa de nuevo **Grabar una macro**, usa **Detener macro** o abre la notificación. SandFly abre la macro y lista los pasos grabados.
6. Elige **Guardar** para agregar los pasos, **Volver a grabar** para empezar de nuevo, o **Cancelar**. **Cancelar** elimina la macro.

Para grabar pasos en una macro existente, elige **Grabar pasos** en su pantalla. SandFly vuelve a la app que estaba abierta antes de la configuración, o abre la app de la macro, y graba. Los pasos van donde **Agregar paso** agrega un paso.

SandFly graba las pulsaciones y las pulsaciones largas en elementos, con el tacto o con SandFly, los desplazamientos, el texto escrito, las apps abiertas desde el launcher y los comandos **Atrás**, **Inicio**, **Recientes**, **Notificaciones**, **Configuración rápida**, **Todas las apps**, **Seleccionar todo**, **Copiar**, **Cortar** y **Pegar**. Si al final se usa un comando de notificaciones, de configuración rápida, de recientes o de todas las apps para detener la grabación, no se incluye. No se graba el texto escrito en campos de contraseña ni las pantallas de SandFly.

Los pasos grabados también contienen lo que implican las acciones:

- Los desplazamientos en una lista seguidos de una pulsación en un elemento de ella se convierten en un **Repetir mientras** que desplaza hasta que el elemento está en la pantalla, y luego la pulsación.
- Una acción, o una serie de acciones, hecha varias veces seguidas se convierte en un **Repetir**, o en un **Repetir mientras** el primer elemento presionado esté en la pantalla cuando ya no estaba después de la última vez.
- Una pulsación que activa o desactiva un interruptor o una casilla de verificación solo se ejecuta cuando está desactivado o activado.
- Una pulsación en el launcher que abrió una app se convierte en **Abrir app**.
- Cuando la primera acción ocurre en la app que estaba en primer plano al principio, la macro primero abre esa app si no está en primer plano.

Los pasos grabados encuentran los elementos por su texto completo, como expresión regular. Edita los pasos después para que encuentren los elementos por una parte del texto.

### Ejecutar una macro {#macros-run}

- Un gesto, una combinación de teclas, una tecla de flecha o una celda braille que tenga asignada. Consulta [](#commands-assign).
- Un elemento de menú: agrega la macro al menú de SandFly, a un menú personalizado o a un control de lectura personalizado desde la categoría **Macros**. Consulta [](#commands).
- El menú o el control de lectura **Acciones**, con **Mostrar en Acciones** activada.
- Un acceso directo en la pantalla principal, con **Agregar a la pantalla principal**.
- Un comando por voz: di el nombre de la macro, o "ejecutar la macro" y el nombre. Un comando por voz personalizado también puede ejecutarla. Consulta [](#voice-commands).
- Un dispositivo de audio que se conecta o se desconecta, con **Ejecutar al conectarse un dispositivo de audio** o **Ejecutar al desconectarse un dispositivo de audio**. Consulta [](#macros-audio-devices).
- **Ejecutar ahora** en la pantalla de la macro.

En la categoría **Macros** de las listas de comandos, como cuando agregas un gesto, una combinación de teclas o teclas de pantalla braille, las macros aparecen por carpeta y por app, en este orden:

- Cada carpeta de las macros para todas las apps, con el nombre **Carpeta de macros** y el nombre de la carpeta.
- **Todas las apps**: las macros para todas las apps que no están en una carpeta.
- Para cada app: cada una de sus carpetas, con el nombre **Carpeta de macros**, el nombre de la carpeta y el nombre de la app, y luego la app, con sus macros que no están en una carpeta.
- **Macros**: los comandos de las carpetas, **Detener macro** y **Grabar una macro**.

Iniciar una macro detiene la macro que se está ejecutando. El comando **Detener macro** detiene la macro en ejecución. Eliminar una macro la quita de los gestos, las teclas y los menús que la ejecutan.

### Ejecutar una macro cuando se conecta un dispositivo de audio {#macros-audio-devices}

Para ejecutar una macro cuando se conectan unos auriculares, como una con un paso **Decir texto** que dice `{battery}` y un paso que ejecuta el comando **Leer notificaciones**:

1. Abre la macro.
2. Elige **Ejecutar al conectarse un dispositivo de audio**.
3. Elige **Cualquier dispositivo**, **Dispositivo Bluetooth**, **Auriculares con cable** o el nombre del dispositivo.

La macro se ejecuta unos 1.5 segundos después de que se conecta el dispositivo, con la pantalla encendida o apagada, y también mientras el teléfono está bloqueado. Un dispositivo que se desconecta y se vuelve a conectar dentro de ese tiempo no la ejecuta. No se ejecuta para los dispositivos que están conectados cuando se inicia SandFly, mientras SandFly está en pausa ni mientras se ejecuta otra macro. **Ejecutar solo cuando** y **App** se siguen aplicando. Cuando un dispositivo ejecuta varias macros, se ejecutan una tras otra.

Una ejecución que empieza de esta forma tiene estos valores: `{audio.device}`, el nombre del dispositivo; `{audio.type}`, `bluetooth` o `wired`; y `{audio.connected}`, `on` cuando se conectó y `off` cuando se desconectó.

### Inspeccionar elementos para las macros {#macros-inspect}

**Inspeccionar elemento enfocado**, un comando de la categoría **Configuración para desarrolladores**, abre **Detalles del elemento** para el elemento enfocado. La ventana tiene estos encabezados:

- **Textos**: el texto, la descripción, la sugerencia y el estado del elemento, con los nombres que usa **Buscar en**.
- **Tipos de elemento**: los tipos de elemento que es el elemento, como **Se puede tocar** o **Encabezado**.
- **Elementos que contiene**: los textos de los elementos que contiene.
- **Detalles para scripts**: el ID de recurso, la función, la clase y otros detalles que usan los scripts.
- **Propiedades**: los estados, como marcado, enfocable o contraseña; las acciones, con las etiquetas que les da la app; la fila y la columna en una lista o una tabla; los límites en la pantalla; el tipo y el título de la ventana; la cantidad de elementos que contiene directamente; y la profundidad, la cantidad de elementos dentro de los que está el elemento.
- **App**: la app, la actividad y la ventana.

Activa una línea para copiar su valor. **Copiar todo** copia todos los detalles como texto. En las compilaciones con scripts, **Agregar una regla para este elemento** abre el creador de scripts con el elemento. Consulta [](#scripts).

**Copiar detalles del elemento** copia los mismos detalles sin abrir la ventana, y dice "Se copiaron los detalles del elemento". **Copiar árbol de la pantalla** copia como texto todos los elementos de la pantalla, una línea por elemento con su clase, ID, función, estados y textos, para escribir scripts.

**Inspeccionar elemento enfocado**, **Copiar detalles del elemento** y **Copiar árbol de la pantalla** se pueden agregar al menú de SandFly; están desactivados de forma predeterminada. Para inspeccionar un elemento, mueve el foco a él y luego abre el menú de SandFly y elige **Inspeccionar elemento enfocado**: la ventana muestra el elemento que tenía el foco antes del menú.
