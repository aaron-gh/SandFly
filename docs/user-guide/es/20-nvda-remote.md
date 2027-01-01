## NVDA remoto {#nvda-remote}

NVDA remoto conecta SandFly con NVDA en una computadora con Windows a través de un servidor de retransmisión de NVDA Remote, igual que el Acceso remoto de NVDA y el complemento NVDA Remote. NVDA en la computadora puede controlar el teléfono, o el teléfono puede controlar la computadora. La configuración está en **NVDA remoto**, en la pantalla principal de configuración de SandFly. Los relojes no tienen NVDA remoto.

NVDA remoto funciona entre este teléfono y NVDA. No conecta dos teléfonos; para eso, consulta [](#pro-remote).

### Conectarse a una computadora {#nvda-remote-connect}

1. En la computadora, conecta el Acceso remoto de NVDA o el complemento NVDA Remote a un servidor de retransmisión con una clave. Para controlar el teléfono desde la computadora, elige el modo que controla otra computadora. Para controlar la computadora desde el teléfono, elige el modo que permite que controlen la computadora.
2. En el teléfono, ve a **NVDA remoto**.
3. En **Servidor de retransmisión** y **Puerto**, pon el servidor y el puerto que usa NVDA.
4. En **Clave del canal**, pon la clave que usa NVDA.
5. En **Modo**, elige **La computadora controla este teléfono** o **Este teléfono controla la computadora**.
6. Elige **Conectar**.

SandFly dice "Conectando con NVDA remoto", luego "Conectado con NVDA remoto" cuando está en el canal y "Computadora conectada" cuando NVDA en el otro modo está en el canal. Cuando NVDA sale del canal, SandFly dice "Computadora desconectada". Si no hay clave del canal, SandFly dice "No hay clave de canal. Configura una en la configuración de NVDA remoto" y no se conecta.

Mientras NVDA remoto está en ejecución, una notificación muestra su estado, con **Desconectar**. Para terminar la sesión, elige **Desconectar** en la notificación o en **NVDA remoto**.

Una computadora que ejecuta su propio servidor en NVDA funciona igual: en **Servidor de retransmisión**, pon la dirección de la computadora y, en **Puerto**, el puerto de su servidor.

Cuando el servidor de retransmisión envía un mensaje, SandFly lo lee después de "Mensaje del servidor", una vez por cada mensaje nuevo de ese servidor, o cada vez si el servidor marca el mensaje para mostrarse siempre.

Los comandos **Conectar o desconectar NVDA remoto**, **Conectar con un vínculo de NVDA Remote**, **Cambiar la entrada de NVDA remoto entre el teléfono y la computadora** y **Activar o desactivar las teclas de gestos de NVDA Remote** están en la categoría **SandFly** de **Comandos**. No tienen gestos ni teclas predeterminados. Consulta [](#commands).

### Conectar con un vínculo {#nvda-remote-link}

NVDA puede copiar un vínculo a su conexión, como `nvdaremote://nvdaremote.com:6837?key=abc&mode=follower`, para enviarlo a la persona que se conecta. **Conectar con un vínculo de NVDA Remote** busca un vínculo así en el texto del elemento enfocado, como un mensaje, o si no, en el portapapeles, y se conecta con su servidor de retransmisión, puerto, clave del canal y modo. El vínculo no se guarda: la configuración de **NVDA remoto** se queda como está. Una sesión en curso termina primero. Sin un vínculo válido, SandFly dice "No hay ningún vínculo de NVDA Remote en el elemento enfocado ni en el portapapeles".

Cuando el modo del vínculo permite que la computadora controle este teléfono, SandFly pregunta primero "¿Quieres permitir que" el servidor de retransmisión "controle este teléfono?". **Sí** conecta; **No** no conecta nada. Un vínculo que permite que este teléfono controle la computadora se conecta sin preguntar.

### Configuración de NVDA remoto {#nvda-remote-settings}

- **Conectar**: se conecta con la configuración de abajo. Mientras NVDA remoto está en ejecución, se llama **Desconectar**.
- **Servidor de retransmisión**: el nombre de host o la dirección del servidor de retransmisión. El valor predeterminado es `nvdaremote.com`.
- **Puerto**: el puerto del servidor de retransmisión. El valor predeterminado es 6837.
- **Clave del canal**: la clave del canal, la misma que en NVDA. La clave se guarda solo en este teléfono: la configuración exportada, la sincronización de la configuración y los perfiles de configuración no la incluyen.
- **Modo**: **La computadora controla este teléfono** o **Este teléfono controla la computadora**. El valor predeterminado es **La computadora controla este teléfono**.
- **Perfiles de conexión**: conexiones guardadas, cada una con su propio servidor de retransmisión, puerto, clave del canal y modo. Consulta [](#nvda-remote-profiles).
- **Usar teclas de gestos**: activa o desactiva las teclas de gestos mientras este teléfono controla una computadora. Consulta [](#nvda-remote-gesture-keys).
- **Teclas de gestos**: la tecla que envía cada gesto a la computadora mientras las teclas de gestos están activadas.
- **Conectar cuando se inicie SandFly**: se conecta cuando se inicia SandFly, si hay una clave del canal. Desactivado de forma predeterminada.

Los cambios en la configuración de la conexión se aplican la próxima vez que se conecta NVDA remoto.

### Perfiles de conexión {#nvda-remote-profiles}

Los perfiles de conexión guardan la configuración de varias computadoras o servidores. En **NVDA remoto** > **Perfiles de conexión**, **Agregar perfil de conexión** agrega un perfil con el servidor de retransmisión, el puerto, la clave del canal y el modo de la pantalla **NVDA remoto**. Elige un perfil para cambiar su **Servidor de retransmisión**, **Puerto**, **Clave del canal** y **Modo**, para **Cambiar nombre** o **Eliminar**, o para **Conectar** con él.

Con perfiles de conexión, **Conectar** en la pantalla **NVDA remoto** pregunta qué conexión hacer: **Predeterminado**, la configuración de la pantalla **NVDA remoto**, o un perfil. **Conectar** muestra la conexión elegida la última vez. **Conectar o desconectar NVDA remoto** y **Conectar cuando se inicie SandFly** también la usan. Las claves del canal de los perfiles se guardan solo en este teléfono, igual que la clave del canal de la pantalla **NVDA remoto**: la configuración exportada, la sincronización de la configuración y los perfiles de configuración tienen los perfiles sin sus claves.

### Seguridad {#nvda-remote-security}

SandFly se conecta al servidor de retransmisión con TLS. Si Android confía en el certificado del servidor para su nombre, SandFly se conecta. Si no, SandFly no envía nada y muestra **Certificado no confiable** con la huella digital SHA-256 del certificado. **Confiar y conectar** guarda la huella digital para ese servidor y puerto, y se conecta. Las conexiones siguientes a ese servidor se hacen mientras su certificado tenga la misma huella digital; un certificado distinto vuelve a mostrar el cuadro de diálogo.

El servidor de retransmisión lee lo que transmite: la voz, las teclas y el texto del portapapeles le llegan como texto sin cifrar. Usa un servidor de retransmisión en el que confíes.

Si se pierde la conexión, SandFly dice "Se perdió la conexión con NVDA remoto. Reconectando" y vuelve a conectarse: primero después de hasta 1 segundo, con esperas cada vez más largas de hasta 5 minutos, y enseguida cuando el teléfono cambia de red. Un error del servidor de retransmisión termina la sesión, y SandFly dice "NVDA remoto desconectado. Error del servidor" con el error. Un error que otro cliente envía a través del servidor no la termina.

### La computadora controla este teléfono {#nvda-remote-controlled}

Cuando NVDA envía sus teclas al teléfono, cada tecla funciona como la tecla de un teclado conectado al teléfono. Las combinaciones de teclas de SandFly funcionan con el mapa de teclas elegido en **Combinaciones de teclas**. Las teclas que SandFly no usa van al campo de texto que tiene el foco de entrada:

- En Android 13 y versiones posteriores, todas las teclas excepto Esc van al campo de texto, así que las flechas, Retroceso, Supr, Intro y combinaciones como Ctrl+A funcionan ahí.
- En Android 12 y versiones anteriores, en el campo de texto solo funcionan los caracteres, Retroceso, Supr e Intro.
- Fuera de un campo de texto, Intro activa el elemento que tiene el foco de SandFly.

Las teclas que SandFly no usa van atrás y a la pantalla principal como en un teclado conectado al teléfono:

- Esc y Windows+Retroceso van atrás.
- Alt+Esc y Windows+Intro van a la pantalla principal.
- En Android 13 y versiones posteriores, una app que recibe teclas sin un campo de texto, como una terminal, recibe Esc.

Los caracteres se escriben como en un teclado de EE. UU.

Lo que lee SandFly se envía a NVDA, que lo lee con su propia voz. SandFly también sigue leyendo en el teléfono. El texto del portapapeles que envía NVDA reemplaza el portapapeles del teléfono, y SandFly dice "Portapapeles establecido desde la computadora".

Las teclas de NVDA ejecutan solo algunos comandos de SandFly. Un comando cuenta como ejecutado desde NVDA si lo ejecuta una tecla de NVDA, o si se ejecuta dentro de los 2 segundos posteriores a una tecla de NVDA y nadie tocó el teléfono ni usó sus teclados desde entonces, como un elemento de menú activado con Intro. NVDA puede ejecutar:

- Los comandos de las categorías **Navegación**, **Configuración de navegación**, **Navegación de objetos**, **Revisión de pantalla**, **Deslizamientos en el elemento**, **Activación**, **Desplazamiento**, **Navegación por texto**, **Navegación por elemento**, **Tablas**, **Web**, **Lectura**, **Edición de texto**, **Acciones del sistema**, **Multimedia y volumen** y **Notificaciones**, excepto los que cambian la configuración, agregan etiquetas, traducen, graban audio, inician comandos por voz, bloquean la pantalla, reinician o apagan el teléfono, o abren el botón de accesibilidad, la ampliación o la inversión de color.
- **Pausar o reanudar la voz**.

Todos los demás comandos se rechazan, y SandFly dice "No disponible desde NVDA remoto": los comandos que cambian la configuración de SandFly, los scripts, las macros, los menús personalizados, los perfiles de gestos, de configuración y de voz, los mosaicos de Configuración rápida, los accesos directos de apps y otros comandos que usan Shizuku, las descripciones, el braille, los comandos para desarrolladores, pausar y desactivar SandFly, y los comandos de NVDA remoto. Los scripts no reciben teclas de NVDA.

### Este teléfono controla la computadora {#nvda-remote-controls}

Cuando la computadora está en el canal, la entrada va a la computadora. Las teclas de los teclados conectados al teléfono van a NVDA como teclas de un teclado de Windows, así que funcionan los comandos de teclado de NVDA, con la tecla de NVDA configurada en la computadora. Las teclas del propio teléfono, como las teclas de volumen, Atrás, Inicio y el botón de encendido, se quedan en el teléfono.

Estos comandos, desde gestos, teclas o pantallas braille, envían teclas a la computadora:

| Comando | Teclas |
| --- | --- |
| **Siguiente elemento** | Flecha abajo |
| **Elemento anterior** | Flecha arriba |
| **Siguiente según la configuración de navegación** | Flecha derecha |
| **Anterior según la configuración de navegación** | Flecha izquierda |
| **Próximo contenedor** | Tab |
| **Contenedor anterior** | Mayús+Tab |
| **Activar** | Intro |
| **Mantener presionado** | Aplicaciones |
| **Atrás** | Esc |
| **Inicio** | Windows |
| **Desplazarse hacia adelante** | Av Pág |
| **Desplazarse hacia atrás** | Re Pág |
| **Enfocar el primer elemento en pantalla** | Ctrl+Inicio |
| **Enfocar el último elemento en pantalla** | Ctrl+Fin |
| **Pausar o reanudar la voz** | Ctrl |

Los demás comandos se ejecutan en el teléfono, igual que los comandos que ejecutan los scripts y las macros.

Lo que lee NVDA, lo lee SandFly. Donde NVDA cambia el idioma, SandFly lee esa parte en ese idioma, si el motor de texto a voz tiene una voz para él. El texto que NVDA deletrea se deletrea carácter por carácter. Los pitidos de NVDA, como los de las barras de progreso, se reproducen en el teléfono.

**Cambiar la entrada de NVDA remoto entre el teléfono y la computadora** deja las teclas y los gestos en el teléfono, o los vuelve a enviar a la computadora, y SandFly dice "Entrada al teléfono" o "Entrada a la computadora". Las teclas que estaban presionadas en la computadora se sueltan cuando la entrada pasa al teléfono. La combinación de teclas de un comando de NVDA remoto se queda en el teléfono, y también la tecla de SandFly cuando una de esas combinaciones la usa. En el otro modo, el comando dice "Solo disponible mientras este teléfono controla una computadora".

#### Teclas de gestos {#nvda-remote-gesture-keys}

Con las teclas de gestos activadas, los gestos envían teclas a la computadora, para que se pueda usar NVDA sin teclado. Cada gesto con una tecla en **NVDA remoto** > **Teclas de gestos** envía esa tecla en lugar de ejecutar su comando. Los gestos sin tecla ejecutan sus comandos como antes. De forma predeterminada:

| Gesto | Teclas |
| --- | --- |
| Deslizar hacia la derecha | Flecha derecha |
| Deslizar hacia la izquierda | Flecha izquierda |
| Deslizar hacia arriba | Flecha hacia arriba |
| Deslizar hacia abajo | Flecha hacia abajo |
| Presionar dos veces | Intro |
| Deslizar con dos dedos hacia la derecha | Tab |
| Deslizar con dos dedos hacia la izquierda | Mayús+Tab |
| Presionar con dos dedos | Esc |

Para activar o desactivar las teclas de gestos, ejecuta **Activar o desactivar las teclas de gestos de NVDA Remote**, o elige **Usar teclas de gestos** en **NVDA remoto**. SandFly dice "Teclas de gestos activadas" o "Teclas de gestos desactivadas". Activar las teclas de gestos también envía la entrada a la computadora. Mientras la entrada va al teléfono, los gestos ejecutan sus comandos en el teléfono. Las teclas de gestos se desactivan cuando la computadora sale del canal, cuando se pierde la conexión y cuando NVDA remoto se desconecta.

Un gesto que ejecuta un comando de NVDA remoto siempre lo ejecuta en el teléfono, también con una tecla en **Teclas de gestos**. Para desactivar las teclas de gestos con un gesto, asigna un gesto a **Activar o desactivar las teclas de gestos de NVDA Remote** antes de activarlas. Sin un gesto para un comando de NVDA remoto, las teclas de gestos se quedan desactivadas, y SandFly dice "Primero asigna un gesto a Activar o desactivar las teclas de gestos de NVDA Remote".

**Teclas de gestos** muestra los gestos de las categorías de la pantalla **Gestos**, salvo los toques en la parte posterior, agitar y los gestos del sensor de huellas dactilares. Elige un gesto, luego una tecla y luego las teclas modificadoras que se presionan con ella: **NVDA**, **Ctrl**, **Alt**, **Mayús** y **Windows**. Por ejemplo, **NVDA** con **Flecha hacia abajo** es la lectura continua de NVDA en la distribución de escritorio. **NVDA** se envía como Insertar. Las teclas del teclado numérico se envían como con Bloq Num desactivado, ya que así las usa la distribución de escritorio de NVDA. **Sin asignar** quita la tecla del gesto. **Realizar gesto** abre el gesto que haces, y **Restablecer teclas de gestos** devuelve a los gestos sus teclas predeterminadas. Mientras las teclas de gestos están activadas, los deslizamientos con dos dedos que tienen una tecla se le quitan a la app, también donde **Administrar en SandFly los deslizamientos con 2 dedos** está desactivado.

### Limitaciones {#nvda-remote-limitations}

- NVDA remoto y el control remoto de SandFly Pro no funcionan al mismo tiempo. Durante el control remoto, NVDA remoto no se conecta y SandFly dice "No disponible mientras se ejecuta el control remoto". Cuando empieza el control remoto, NVDA remoto se desconecta.
- El braille no se envía: el texto de la pantalla braille de NVDA no llega al teléfono, y el de SandFly no llega a NVDA.
- Los sonidos y las vibraciones de SandFly no se envían a NVDA. Los archivos de sonido de NVDA, como el sonido del modo exploración, no se reproducen en el teléfono.
- Los toques en la pantalla del teléfono no se envían a la computadora como toques. Los gestos solo envían teclas a través de los comandos anteriores y de las teclas de gestos.
- Pausar la voz en la computadora detiene la voz en el teléfono.
- Ctrl+Alt+Supr desde NVDA no hace nada en el teléfono.
- El teléfono no ejecuta un servidor de retransmisión por sí mismo.
