## SandFly Pro {#pro}

SandFly Pro es un complemento de pago que agrega funciones de IA a SandFly:

- El agente de IA: realiza una tarea que dices o escribes en la app en primer plano, como "empieza una partida nueva". Consulta [](#pro-agent).
- Reconocimiento de pantalla: encuentra los botones y otros elementos que una app dibuja sin hacerlos accesibles, y los agrega como elementos que puedes leer, tocar y activar. Consulta [](#pro-screen-recognition).
- Explorar la pantalla y Explorar la imagen: muestran una captura de pantalla, o la imagen del elemento enfocado, con cada cosa en su lugar, para explorarla con el tacto o con deslizamientos y describir cualquiera de ellas en detalle. Consulta [](#pro-explore).
- El agente de scripts: escribe un script de SandFly a partir de una descripción de lo que debe hacer, para que lo revises en el creador de scripts. Consulta [](#pro-scripts).
- SandFly Pro como servicio de IA: descripciones de imágenes y de la pantalla, preguntas, Reconocimiento en vivo y traducción sin una clave de API propia. Consulta [](#pro-ai-service).
- Control remoto: controla otro teléfono que usa SandFly, que no necesita SandFly Pro. Consulta [](#pro-remote).

SandFly Pro necesita conexión a internet. El agente de IA, el reconocimiento de pantalla, Explorar y el agente de scripts necesitan Android 11 o una versión posterior. Cada código tiene un límite de uso mensual. Consulta [](#pro-usage).

La configuración de SandFly Pro está en **SandFly Pro**, después de **Servicios de IA**, en la configuración principal de SandFly. **Servicios de IA** > **SandFly Pro settings** abre la misma pantalla.

### Comprar SandFly Pro {#pro-buy}

1. Ve a **SandFly Pro** y elige **Buy**. La página de compra se abre en el navegador.
2. Elige un nivel y un período, y paga. Para la renovación automática, elígela en la página. Consulta [](#pro-auto-renewal).
3. La página muestra tu código y un vínculo que abre SandFly y activa el código en este dispositivo. También puedes ingresar el código tú mismo. Consulta [](#pro-enter-code).

La página de compra muestra los precios de tu país. **Terms of sale** y **Política de Privacidad**, en **SandFly Pro**, abren las condiciones de venta y la política de privacidad.

#### Niveles {#pro-levels}

La página de compra ofrece tres niveles: **SandFly Pro**, **SandFly Pro (2x)** y **SandFly Pro (4x)**. Todos los niveles tienen las mismas funciones. **SandFly Pro (2x)** tiene el doble del límite de uso mensual de **SandFly Pro**, y **SandFly Pro (4x)**, cuatro veces más.

### Ingresar un código {#pro-enter-code}

1. Ve a **SandFly Pro** > **Enter code**.
2. Escribe o pega el código.
3. Elige **Activar**.

SandFly dice hasta cuándo está activo SandFly Pro en este dispositivo. Si ya hay un código activo, el tiempo que le queda se convierte al nivel del código nuevo, en proporción al precio, y se suma el tiempo del código nuevo. SandFly dice la nueva fecha de finalización. Por ejemplo, 10 días de **SandFly Pro** se convierten en 5 días de **SandFly Pro (2x)**.

Si el código no se puede activar, SandFly dice por qué, por ejemplo:

- No existe ese código: revisa que no tenga errores de escritura.
- El código terminó: **Add time** abre la página que lo renueva.
- El código se canceló, después de un reembolso o por el equipo de soporte.
- El código ya está en uso en la cantidad máxima de dispositivos que permite. Consulta [](#pro-devices).
- Se probaron demasiados códigos desde esta red: espera un minuto y vuelve a intentarlo.

#### Enviar los códigos por correo electrónico {#pro-send-codes}

Si ya no tienes tu código, SandFly Pro puede enviar los códigos comprados con una dirección de correo electrónico a esa dirección:

1. Ve a **SandFly Pro** > **Send codes by email**. El elemento se muestra mientras SandFly Pro no está activo en este dispositivo.
2. Escribe la dirección de correo electrónico del pago.
3. Elige **Enviar**.

El correo enumera cada código comprado con la dirección, con su nivel y su fecha de finalización. No aparecen los códigos que se renovaron con la dirección pero se compraron con otra, ni los códigos cancelados después de un reembolso o por el equipo de soporte. Cada código se envía como máximo una vez cada 10 minutos. También puedes enviar los códigos desde la página https://sandfly.dev/recover.

### Configuración de SandFly Pro {#pro-settings}

**SandFly Pro** tiene estos elementos:

- El estado: **Active until** y una fecha, **Active. Renews on** y una fecha, **Payment failed. Active until** y una fecha, **Ended on** y una fecha, o **Not active**. Mientras SandFly Pro está activo, el estado también dice cuánto del límite de uso mensual se usó.
- **Enter code**: activa un código en este dispositivo.
- **Send codes by email**: envía los códigos comprados con una dirección de correo electrónico a esa dirección. Se muestra mientras SandFly Pro no está activo. Consulta [](#pro-send-codes).
- **Remove this device**: desactiva SandFly Pro en este dispositivo, para que el código se pueda activar en otro. Se muestra mientras hay un código en el dispositivo.
- **Buy**: abre la página de compra. Mientras hay un código en el dispositivo, el elemento es **Renew**, que agrega tiempo a ese código. Mientras el código se renueva automáticamente, el elemento es **Manage subscription**.
- **Turn on automatic renewal**: se muestra para un código que no se renueva automáticamente. Consulta [](#pro-auto-renewal).
- **Automatic screen recognition**, **Recognized items replace the app's items** y **Forget recognized screens**: consulta [](#pro-screen-recognition).
- **Terms of sale** y **Política de Privacidad**.

### Renovación automática {#pro-auto-renewal}

La renovación automática está desactivada, a menos que la elijas. Puedes elegirla al comprar, o después para un código que ya tienes:

1. Ve a **SandFly Pro** y elige **Turn on automatic renewal**. Se abre una página en el navegador.
2. Sigue los pasos de la página.

Mientras el código se renueva automáticamente, el estado dice **Active. Renews on** y la fecha. Para cambiar la tarjeta de pago o cancelar la renovación, elige **Manage subscription**.

SandFly publica una notificación 7 días antes de una renovación, 7 días y 1 día antes de que termine un código, y cuando falla el pago de una renovación. Después de un pago fallido, el estado dice **Payment failed. Active until** y la fecha; antes de esa fecha, actualiza la tarjeta en **Manage subscription**.

### Límite de uso {#pro-usage}

Cada código tiene un límite de uso mensual, que comparten el agente, el agente de scripts, el reconocimiento de pantalla, Explorar y SandFly Pro como servicio de IA. El estado en **SandFly Pro** dice cuánto del límite de este mes se usó. Una vez al mes, cuando se usó el 80 % o más, SandFly dice el porcentaje después de una tarea del agente.

Cuando se alcanza el límite, SandFly dice "Se alcanzó el límite de uso de SandFly Pro de este mes". Las funciones se detienen hasta el mes siguiente.

Crear un script usa mucho más del límite que una tarea del agente. Consulta [](#pro-scripts).

### Usar SandFly Pro en otro dispositivo {#pro-devices}

Un código puede estar activo en una cantidad limitada de dispositivos a la vez. Para pasarlo a otro dispositivo:

1. En el dispositivo en el que ya no usas SandFly Pro, ve a **SandFly Pro** > **Remove this device**.
2. Elige **Quitar**.
3. En el otro dispositivo, ingresa el código. Consulta [](#pro-enter-code).

Si no tienes acceso al dispositivo anterior, envía comentarios en **Ayuda y comentarios** > **Enviar comentarios**, y el equipo de soporte libera sus dispositivos. Consulta [](#help).

Si se encuentra la misma activación en dos dispositivos, por ejemplo, después de copiar la configuración de un teléfono a otro, SandFly desactiva SandFly Pro en este dispositivo y lo dice. Vuelve a ingresar el código en **SandFly Pro**.

### Sincronización de la configuración {#pro-sync}

La sincronización de la configuración mantiene la misma configuración en los dispositivos que accedieron a la misma cuenta de SandFly, en el mismo grupo de sincronización. Cada dispositivo necesita un código de SandFly Pro activo; los dispositivos no necesitan el mismo código, así que una cuenta puede sincronizar más dispositivos de los que permite un código. La sincronización está desactivada hasta que la activas, en cada dispositivo.

1. Ve a **Copia de seguridad y restauración** > **Settings sync**.
2. Elige **Cuenta de SandFly** y accede, si no hay ninguna cuenta en este dispositivo. Consulta [](#sandfly-account).
3. Elige el grupo de sincronización en **Sync group**. Consulta [](#pro-sync-groups).
4. Activa **Sync this device**. Cuando otros dispositivos del grupo ya tienen datos sincronizados, elige **Replace this device's data** para tomarlos, o **Replace synced data** para enviar los de este dispositivo.

SandFly sincroniza después de iniciarse, un minuto después de que cambia una opción, cada 30 minutos y cuando eliges **Sync now**. En **What to sync**, desactiva las partes que este dispositivo no sincroniza: **Configuración**, **Perfiles de gestos**, **Gestures and keyboard shortcuts in apps**, **Macros**, **Controles de lectura**, **Listas de controles de lectura**, **SandFly menu and custom menus**, **Menús de borde**, **Asignaciones de teclas**, **Perfiles de voz**, **Perfiles de configuración**, **Etiquetas personalizadas**, **Scripts**, **Temas de sonido** e **Imagen del fondo de pantalla**. Las claves de API, la licencia de SandFly Pro y el historial del portapapeles nunca se sincronizan.

**Delete synced data** borra del servidor los datos del grupo de sincronización de este dispositivo y desactiva la sincronización en este dispositivo.

#### Grupos de sincronización {#pro-sync-groups}

Los dispositivos solo se sincronizan con los dispositivos del mismo grupo de sincronización. Los datos de cada grupo se guardan por separado. Un dispositivo sin grupo elegido está en **Predeterminado**. Por ejemplo, un Fold y un Nothing Phone en **Predeterminado** mantienen la misma configuración, y un Q25 en un grupo llamado Q25 mantiene la suya.

Para cambiar el grupo:

1. Elige **Sync group**. La lista tiene los grupos de la cuenta y **New sync group**.
2. Elige un grupo y, luego, **Use on this device**. O elige **New sync group**, ingresa un nombre y elige **Aceptar**.

Cuando la sincronización está activada y el grupo tiene datos sincronizados, elige **Replace this device's data** o **Replace synced data**. Un grupo nuevo recibe los datos de este dispositivo.

Para borrar los datos de otro grupo, elígelo en **Sync group** y, luego, elige **Delete synced data**. Una cuenta puede tener 20 grupos de sincronización.

Los datos que se sincronizaron antes de que existieran las cuentas de SandFly pertenecen a su código. La primera cuenta que sincroniza en un dispositivo con ese código se queda con ellos.

#### Cuenta de SandFly {#sandfly-account}

Una cuenta de SandFly es una dirección de correo electrónico y un nombre. La usan la sincronización de la configuración y las subidas al directorio de SandFly. Para acceder:

1. Elige **Cuenta de SandFly**, en la pantalla **Settings sync** o en la pantalla **Directorio de SandFly**.
2. Ingresa tu dirección de correo electrónico. El servidor de SandFly le envía un código. La dirección no se muestra a otras personas.
3. Ingresa el código. Cada acceso necesita un código nuevo.
4. Para una cuenta nueva, ingresa el nombre que se muestra en lo que subes, de 2 a 40 caracteres.

Cuando hay una cuenta en el dispositivo, **Cuenta de SandFly** muestra su nombre y su dirección. Elígela y, luego, **Nombre que se muestra en las subidas** para cambiar el nombre, o **Cerrar sesión** para salir de la cuenta en este dispositivo.

### SandFly Pro como servicio de IA {#pro-ai-service}

Con SandFly Pro activo, puedes elegir **SandFly Pro** en **Servicios de IA** > **Servicio de IA**. Así, SandFly Pro describe imágenes y pantallas, responde preguntas sobre ellas, describe la vista de la cámara en Reconocimiento en vivo y traduce con **Igual que en «Servicios de IA»** en **Traducción** > **Servicio de traducción**, sin clave de API. Cuando activas un código y no hay otro servicio en uso, SandFly usa SandFly Pro. Para los servicios de IA, consulta [](#descriptions-ai-services).

Mientras SandFly Pro es el servicio de IA y no está activo, SandFly dice "SandFly Pro no está activo. Ingresa un código en la configuración de SandFly Pro".

### Agente de IA {#pro-agent}

El agente de IA realiza una tarea en la app en primer plano, mediante toques, deslizamientos, escritura y los elementos de la pantalla. Funciona en apps que no hacen accesibles sus elementos, como los juegos.

#### Iniciar una tarea {#pro-agent-start}

1. Abre la app de la tarea.
2. Ejecuta **Start or stop AI agent task**. SandFly empieza a grabar.
3. Di la tarea, como "empieza una partida nueva". Cuando dejas de hablar, SandFly dice "Se inició el agente".

Para escribir la tarea, ejecuta **Type AI agent task**. En la ventana **AI agent task**, escribe lo que debe hacer el agente y elige **Iniciar**, o elige **Voz** para grabarlo. La misma ventana se abre cuando no se puede empezar a grabar. Mientras una tarea está en curso, **Type AI agent task** dice "Hay una tarea del agente en curso".

Mientras el agente trabaja, SandFly lee lo que informa el agente, reproduce un sonido cuando empieza, pregunta y termina, y lee un resumen al final: "Tarea terminada" o "Tarea no completada".

Los dos comandos están en **Comandos**, donde puedes asignarlos a gestos y teclas, y en el control de lectura **Acciones de IA**. Consulta [](#commands) y [](#descriptions-ai-actions).

#### Responder preguntas y permitir acciones {#pro-agent-questions}

Cuando el agente tiene una pregunta, SandFly la lee y graba tu respuesta. En una tarea escrita, se abre una ventana: escribe la respuesta y elige **Answer**.

Algunas acciones necesitan tu permiso, como los pagos, el envío de mensajes o publicaciones, borrar datos, cambiar la configuración de seguridad, privacidad o accesibilidad, otorgar permisos, instalar apps y hacer llamadas. SandFly muestra **Allow this action?** con **Permitir** y **No permitir**. Cuando no se puede acceder a la comprobación de seguridad, SandFly pregunta por cada acción.

Otras acciones están bloqueadas, como ingresar contraseñas o códigos que no dictaste, desactivar SandFly y las acciones que pide un texto en la pantalla. SandFly dice "La comprobación de seguridad bloqueó una acción del agente" y el motivo. El agente nunca escribe en campos de contraseña.

#### Solicitudes de seguimiento {#pro-agent-follow-up}

Durante 10 minutos después de que termina una tarea, la tarea siguiente continúa la misma conversación, así que puedes pedir más sin repetir lo que hizo el agente. SandFly dice "Se inició el seguimiento". En un seguimiento escrito, la ventana se llama **AI agent follow-up**.

#### Detener el agente {#pro-agent-stop}

Vuelve a ejecutar **Start or stop AI agent task** mientras el agente trabaja. SandFly dice "Se detuvo el agente". Mientras SandFly graba una tarea, el mismo comando termina la grabación.

El agente se detiene solo después de un límite de pasos o de tiempo, y SandFly lo dice.

#### Límites {#pro-agent-limits}

- El agente necesita Android 11 o una versión posterior.
- Las ventanas que bloquean las capturas de pantalla, como algunas apps bancarias, solo envían sus elementos.
- En apps sin campo de texto, como los juegos, escribir necesita Shizuku, igual que las teclas que no son Atrás, Inicio y Enter. Consulta [](#updates-shizuku).

### Reconocimiento de pantalla {#pro-screen-recognition}

El reconocimiento de pantalla envía una captura de una pantalla de la app a SandFly Pro, que encuentra los elementos que la app dibuja sin hacerlos accesibles y etiqueta los elementos que no tienen etiqueta. SandFly agrega esos elementos: SandFly los lee, puedes encontrarlos con el tacto y llegar a ellos con deslizamientos, y presionar dos veces toca la pantalla en la posición del elemento.

Para reconocer una pantalla:

1. Abre la app.
2. Elige **Recognize screen** en el menú de SandFly, o ejecuta el comando **Recognize screen**.

SandFly dice "Reconociendo la pantalla" y, luego, la cantidad de elementos encontrados, como "7 elementos reconocidos", o "No se reconoció ningún elemento". Las pantallas siguientes de la misma app se reconocen a medida que cambian, hasta que pasa al primer plano otra app o la pantalla principal.

Para detener el reconocimiento en la app y quitar los elementos reconocidos, elige **Turn off screen recognition in** y el nombre de la app en el menú de SandFly, o ejecuta **Turn screen recognition on or off in the current app**.

Para que se reconozcan todas las pantallas de una app:

- En la app, elige **Turn on screen recognition in** y el nombre de la app en el menú de SandFly, o ejecuta **Turn screen recognition on or off in the current app**. El mismo elemento lo vuelve a desactivar.
- O ve a **SandFly Pro** > **Automatic screen recognition** y elige las apps. De forma predeterminada no hay ninguna app elegida.

De forma predeterminada, los elementos reconocidos se agregan a los elementos de la app, y las etiquetas de la app se mantienen. Cuando las etiquetas de la app son incorrectas, como nombres que vienen del código de la app, los elementos reconocidos pueden reemplazar los elementos de la app:

- En la app, mientras el reconocimiento de pantalla está activado en ella, elige **Replace the app's items with recognized items in** y el nombre de la app en el menú de SandFly, o ejecuta **Replace the current app's items with recognized items, or add to them**. SandFly dice "Los elementos reconocidos reemplazan los elementos de la app en" y el nombre de la app, y vuelve a reconocer la pantalla. Después, el elemento del menú es **Add recognized items to the app's items in** y el nombre de la app, que vuelve a agregarlos.
- O ve a **SandFly Pro** > **Recognized items replace the app's items** y elige las apps. De forma predeterminada no hay ninguna app elegida.

Cuando los elementos reconocidos reemplazan los elementos de la app, el reconocimiento de pantalla recibe la captura sin los elementos de la app y devuelve todo lo que hay en la ventana de la app. Los deslizamientos, el tacto, **Encabezados**, **Controles** y **Vínculos** en los controles de lectura, el primer y el último elemento de la pantalla, la navegación por ventanas y la lectura desde el principio van entonces solo a los elementos reconocidos. Presionar dos veces sigue tocando la pantalla en la posición del elemento. Cuando se muestran los elementos de una pantalla nueva, el foco pasa al primer elemento reconocido, a menos que el foco esté en un elemento reconocido o en otra ventana, como el teclado. Los elementos de otras ventanas, como la barra de estado, la barra de navegación y el teclado, se mantienen. Cuando no se reconoce nada, se mantienen los elementos de la app.

Los deslizamientos más allá del último elemento reconocido o antes del primero siguen la opción **Navegación** > **Pasar de la barra de estado y la barra de navegación a otras ventanas**. Con la opción activada, pasan a la siguiente ventana de la app, como los deslizamientos más allá del final de una app, y no entran al teclado. Los deslizamientos que salen de la barra de estado o de la barra de navegación pasan a los elementos reconocidos. Con la opción desactivada, que es la predeterminada, los deslizamientos se detienen en el último elemento o vuelven al primero, según **Navegación circular** y **Detenerse en el último elemento antes de volver al principio**.

SandFly guarda las pantallas que reconoció y vuelve a mostrar sus elementos sin una solicitud nueva. **Forget recognized screens**, en **SandFly Pro**, las borra, para que cada pantalla se vuelva a reconocer.

Los tres elementos del menú de SandFly están activados de forma predeterminada y se pueden desactivar en **Menú de SandFly**. Consulta [](#commands).

El reconocimiento de pantalla necesita Android 11 o una versión posterior. En versiones anteriores a Android 14, SandFly no puede tomar una captura de pantalla mientras la pantalla está oculta. Los campos de texto que encuentra el reconocimiento de pantalla se pueden tocar para enfocarlos, pero la edición de texto de SandFly no funciona en ellos.

### Explorar la pantalla y Explorar la imagen {#pro-explore}

Explorar la pantalla toma una captura de pantalla, y Explorar la imagen toma la imagen del elemento enfocado, como una foto. SandFly Pro encuentra las personas, los objetos, el texto y los controles que hay en ella, cada uno con una descripción breve que lo distingue de otros parecidos, como "Mujer con un abrigo rojo, sonriendo". La imagen se abre en una pantalla propia, ajustada a la pantalla, con cada elemento en su lugar en la imagen.

Para explorar:

1. Elige **Explore screen** o **Explore image** en el menú de SandFly, o ejecuta el comando **Explore screen** o **Explore image**. **Explore image** solo está en el menú cuando un elemento tiene el foco.
2. SandFly dice "Buscando elementos" y, luego, la cantidad de elementos, como "12 elementos", o "No se encontró ningún elemento".
3. Mueve un dedo sobre la imagen o desliza para recorrer los elementos. Los elementos que están dentro de otro, como las personas de una foto, van después de él. El tacto encuentra el elemento más pequeño que está bajo el dedo.
4. Presiona dos veces un elemento para obtener una descripción detallada solo de ese elemento. La descripción se abre en un diálogo; **Cerrar** lo cierra. Un elemento que ya se describió no se vuelve a enviar mientras la pantalla está abierta.

**Cerrar** y **Compartir** están en la parte inferior de la pantalla. **Compartir** abre la hoja para compartir de Android con la imagen.

Explorar cuenta para el límite de uso mensual: una vez por los elementos y una vez por cada elemento descrito. Explorar necesita Android 11 o una versión posterior. En versiones anteriores a Android 14, SandFly no puede tomar una captura de pantalla mientras la pantalla está oculta. Las ventanas seguras, como algunas apps bancarias, aparecen en negro en la captura.

Los dos elementos del menú de SandFly están activados de forma predeterminada y se pueden desactivar en **Menú de SandFly**. Consulta [](#commands).

### Crear scripts con SandFly Pro {#pro-scripts}

El agente de scripts escribe un script de SandFly a partir de una descripción y lo prueba en el teléfono. No maneja las apps: usa la pantalla en primer plano y pide cada otra pantalla que necesita, que abres tú.

1. Abre la app del script.
2. Ve a **Scripts** y elige **Crear un script con SandFly Pro**, o ejecuta el comando **Crear un script con SandFly Pro**.
3. Lee el diálogo **Scripts and the usage limit**, que dice cuánto del límite mensual se usó, y elige **Agree and continue**.
4. En **Build a script**, escribe lo que debe hacer el script y en qué app, y elige **Iniciar**. SandFly dice "Creando el script".
5. Cuando aparece la notificación **SandFly Pro is waiting for a screen**, abre la pantalla que pide el agente y, luego, elige **Completada** en la notificación, o vuelve a ejecutar **Crear un script con SandFly Pro**. Cuando el agente pide una prueba, como la de un gesto, la notificación **SandFly Pro is building a script** muestra la solicitud: pruébalo en la app y, luego, elige **Completada**, o elige **Responder** y describe lo que pasó.
6. Para enviarle un mensaje al agente, como para que omita una pantalla o para que se detenga y conserve lo que tiene, elige **Responder** en la notificación.

Mientras se crea el script, la notificación **SandFly Pro is building a script** tiene **Responder** y **Detener**. **Responder** envía un mensaje que el agente lee en su paso siguiente. Si agregaste **Crear un script con SandFly Pro** al menú de SandFly, el elemento del menú es **Stop the SandFly Pro agent** mientras el agente trabaja. Mientras el agente trabaja y no te está esperando, **Crear un script con SandFly Pro** también lo detiene. Cuando el agente termina o se detiene, el script se abre en el creador de scripts en **Escrito por SandFly Pro**, con un resumen y **Aceptar**, **Pedir cambios** y **Descartar**. Hasta que lo aceptas, el script se ejecuta sin los permisos de red y de Java. Cuando el agente no guardó ningún script, SandFly dice "No se guardó ningún script".

Para cambiar un script creado, elige **Cambiar con SandFly Pro** en su página o en el creador de scripts.

Crear un script usa mucho más del límite de uso mensual que una tarea del agente. Un solo script puede usar una gran parte. Cada script tiene su propio límite de gasto: cuando se alcanza, el agente guarda lo que funciona y termina, y el resumen enumera lo que no está hecho. Para los scripts y el creador de scripts, consulta [](#scripts).

### Control remoto {#pro-remote}

El control remoto permite que este teléfono controle otro teléfono que usa SandFly. Solo el teléfono que controla necesita SandFly Pro. Los dos teléfonos necesitan Android 11 o una versión posterior y conexión a internet. La configuración de **Remote control** está en la configuración principal de SandFly, después de **SandFly Pro**. **Remote control settings**, en el menú de SandFly, también la abre. Los teléfonos se conectan a través del servidor de SandFly Pro, que transmite datos cifrados de extremo a extremo: el servidor no puede leerlos. El tiempo con los dos teléfonos conectados cuenta para el límite de uso del teléfono que controla, por minuto; una sesión termina cuando se alcanza el límite.

En el teléfono que se va a controlar:

1. Ve a **Remote control** y elige **Allow remote control**, o ejecuta el comando **Allow remote control**. SandFly dice un código de 12 caracteres, y una notificación lo muestra.
2. Dale el código a la persona que va a controlar el teléfono. **Copy code** lo copia. El código vence después de 10 minutos si nadie se conecta.

En el teléfono que controla:

1. Ve a **Remote control** y elige **Control another phone**, o ejecuta el comando **Remote control**.
2. Escribe el código y elige **Conectar**. Se abre la pantalla de control remoto.

Mientras la pantalla de control remoto está en primer plano, la entrada va al otro teléfono. La sesión empieza en el modo elegido en **Mode when connecting**. Para abrir el menú de control remoto, mantén presionado el botón de bajar volumen, o ejecuta el comando **Remote control**. El menú cambia entre los modos, deja de transmitir comandos y vuelve a transmitirlos, abre **Type on the other phone**, activa y desactiva el micrófono, y desconecta. Mientras el menú está abierto, todo se queda en este teléfono. **Stop passing commands** mantiene los comandos, las teclas y los toques en este teléfono sin salir del modo, para que puedas usar este teléfono, por ejemplo, con **Inicio**; **Pass commands**, o el comando **Pass commands to the other phone**, vuelve a enviarlos. En el modo de pantalla, el mismo elemento es **Stop mirroring the screen** y **Mirror the screen**. **Type on the other phone** empieza con el texto del campo que tiene el foco de entrada en el otro teléfono, y lo cambia mientras escribes. Los comandos **Remote control screen mode**, **Remote control commands mode** y **Remote control touch mode** cambian de modo directamente; sin una sesión, eligen el modo en que empieza la sesión siguiente. Cuando sales de la pantalla de control remoto, la conexión se mantiene: la notificación, el comando **Remote control** y **Open remote control screen** en **Remote control** la vuelven a abrir.

- **Screen mode:** la pantalla de control remoto muestra las ventanas del otro teléfono. Léelas y navega por ellas con tus propios gestos, teclas y comandos. Activar, desplazar, expandir y otras acciones suceden en el otro teléfono, y la pantalla se actualiza a medida que cambia el otro teléfono. **Atrás**, **Inicio**, **Recientes**, **Notificaciones** y los demás comandos del sistema se ejecutan en el otro teléfono. Activar un campo de texto también abre **Type on the other phone**: lo que escribes ahí aparece en el campo mientras escribes. Los vínculos del texto funcionan como en este teléfono. Presionar dos veces y mantener presionado mantiene presionado el elemento en el otro teléfono. Las teclas que no son comandos de SandFly, como las letras, Suprimir y Enter, escriben en el campo del otro teléfono que tiene el foco de entrada. Con **Move focus on the other phone** activado, el foco de SandFly del otro teléfono sigue al tuyo.
- **Commands mode:** cada comando de SandFly, desde un gesto, una tecla o una pantalla braille, se ejecuta en el otro teléfono tal como lo ejecuta su SandFly. Presionar dos veces y mantener presionado ejecuta su comando, **Mantener presionado**, en el otro teléfono. Lo que dice el otro teléfono, sus sonidos y vibraciones, y lo que muestra su pantalla braille se reproducen en este teléfono, con la voz de este teléfono y en la pantalla braille de este teléfono. Las teclas que no son comandos de SandFly escriben en el campo del otro teléfono que tiene el foco de entrada. Pausar y desactivar SandFly se quedan en este teléfono.
- **Touch mode:** cada toque y cada tecla van al otro teléfono en el momento en que se hacen, y su SandFly los interpreta como sus propios gestos, con su propia configuración de gestos. Todo el audio del otro teléfono y sus vibraciones se reproducen en este teléfono. Con **Turn on microphone** en el menú, las apps del otro teléfono graban el micrófono de este teléfono.
  - Con Shizuku o root en el otro teléfono, con SandFly autorizado, los toques llegan al otro teléfono como toques de su pantalla, así que también funcionan el teclado y los gestos de otras apps, y llegan todo su audio, las vibraciones y el micrófono.
  - Sin ellos, el otro teléfono reconoce los gestos de SandFly en tus toques, y un dedo quieto explora la pantalla. Llegan la voz, los sonidos y las vibraciones de su SandFly, y el audio de los contenidos multimedia y los juegos una vez que la persona que tiene el teléfono lo permite en el diálogo que se abre allí. El micrófono no está disponible.

Para terminar la sesión en el teléfono controlado, mantén presionado el botón de bajar volumen durante un segundo y medio, o elige **Stop remote control** en la notificación; el teléfono que controla se desconecta al instante. Durante una sesión, una pulsación corta del botón de bajar volumen en el teléfono controlado baja el volumen un nivel. El bloqueo táctil y pausar o desactivar SandFly no están disponibles en el teléfono controlado durante una sesión, para que el teléfono que controla no pueda dejar a nadie sin acceso. El bloqueo táctil activado antes de la sesión se sigue desbloqueando con los dos botones de volumen. En el teléfono que controla, elige **Desconectar** en el menú de control remoto o en la notificación. El comando **End remote control** termina la sesión desde cualquiera de los dos teléfonos. Una conexión perdida se vuelve a conectar durante hasta 2 minutos. Una sesión termina después de 12 horas.

Configuración del teléfono que controla, en **Remote control** > **Controlling another phone**:

- **Mode when connecting**: el modo en que empieza cada sesión: **Screen mode**, **Commands mode**, que es el predeterminado, o **Touch mode**.
- **Move focus on the other phone** (activado de forma predeterminada): en el modo de pantalla, el foco de SandFly del otro teléfono sigue al tuyo.
- **Compressed audio** (activado de forma predeterminada): el audio del modo táctil se comprime, lo que usa menos datos. Desactivado, envía el audio sin comprimir.
- **Audio buffer**: cuánto audio se guarda para compensar los retrasos de la red: **Automático**, el predeterminado, que se adapta a la red, o de 20 a 250 ms.

Donde el servidor de SandFly Pro lo ofrece, el audio del modo táctil va por UDP, para que un paquete perdido no retrase el audio que viene después, y si no, por la misma conexión que todo lo demás.
