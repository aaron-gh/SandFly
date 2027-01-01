## Actualizaciones, Shizuku y root {#updates}

SandFly se actualiza a sí mismo con las compilaciones de SandFly de sandfly.dev, o con las versiones de SandFly de GitHub cuando no se puede acceder a sandfly.dev. Las opciones de las actualizaciones están en **Actualizaciones e instalación**.

Algunas funciones necesitan permisos que Android solo otorga a través de adb, Android Debug Bridge. SandFly puede obtenerlos a través de Shizuku, o a través de root en un dispositivo rooteado. La opción de root está en **Shizuku y root**.

### Versiones estables y compilaciones de desarrollo {#updates-channels}

SandFly se publica en dos tipos de compilaciones:

- Versiones estables, con nombre de versión, como SandFly 0.6.0. Están en la [página de versiones de SandFly](https://github.com/aaron-gh/SandFly/releases).
- Compilaciones de desarrollo, que se crean a partir de cada cambio de SandFly. Reciben los cambios antes que las versiones estables y se prueban menos.

Cada compilación tiene un número de compilación, que aumenta con cada cambio. **Actualizaciones e instalación** > **Buscar actualizaciones** muestra la versión y el número de compilación del SandFly instalado, como "Versión 0.6.1, compilación 1234".

De forma predeterminada, SandFly solo ofrece versiones estables. Para recibir también compilaciones de desarrollo, activa **Actualizaciones e instalación** > **Compilaciones de desarrollo**. Entonces SandFly ofrece la compilación más nueva, sea una compilación de desarrollo o una versión estable, y busca actualizaciones más o menos una vez por hora en lugar de una vez por día.

### Buscar actualizaciones {#updates-check}

1. Ve a **Actualizaciones e instalación**.
2. Elige **Buscar actualizaciones**.

SandFly muestra "Buscando actualizaciones" y luego una de estas opciones:

- "SandFly está actualizado".
- Un diálogo **La compilación** _número_ **de SandFly está disponible**, con los cambios de la compilación nueva. En una versión estable, los cambios son las notas de la versión. En una compilación de desarrollo, son los cambios desde la compilación instalada. Elige **Instalar** para instalarla o **Cancelar**.
- "No se pudieron buscar actualizaciones", cuando no se puede acceder ni a sandfly.dev ni a GitHub. Vuelve a intentarlo más tarde.

Mientras se publica una compilación de desarrollo nueva, la búsqueda la espera y vuelve a intentarlo durante un minuto como máximo.

### Búsqueda automática de actualizaciones {#updates-automatic}

**Actualizaciones e instalación** > **Buscar actualizaciones automáticamente** está activada de forma predeterminada. Mientras SandFly está activado, busca una compilación nueva 30 segundos después de iniciarse y luego una vez por día, o una vez por hora con **Compilaciones de desarrollo** activada. Cuando hay una compilación nueva disponible, SandFly muestra la notificación **Actualización de SandFly disponible**, con los cambios. Cada compilación se anuncia una sola vez.

La notificación requiere que SandFly tenga permiso para mostrar notificaciones. Si las notificaciones de SandFly están desactivadas, la compilación se anuncia cuando se activan.

Desactiva **Buscar actualizaciones automáticamente** para buscar solo con **Buscar actualizaciones**.

### Instalar actualizaciones automáticamente {#updates-auto-install}

**Actualizaciones e instalación** > **Instalar actualizaciones automáticamente** descarga e instala las compilaciones nuevas sin la notificación **Actualización de SandFly disponible**. Está desactivada de forma predeterminada. Mientras SandFly está activado, busca una compilación nueva como máximo una vez por hora mientras el dispositivo se está cargando y está inactivo, con la pantalla apagada y en una red sin límite de datos, como Wi-Fi, y la instala mientras la pantalla sigue apagada. **Compilaciones de desarrollo** se aplica igual que en las demás búsquedas.

Una compilación solo se instala de esta forma cuando Android la instala sin el aviso de instalación: en Android 12 y versiones posteriores, después de que SandFly instaló una de sus propias actualizaciones, o con Shizuku en ejecución. Si no, SandFly muestra la notificación **Actualización de SandFly disponible**, como después de una búsqueda automática.

### Instalar una actualización {#updates-install}

1. Presiona la notificación **Actualización de SandFly disponible**, o elige **Instalar** en el diálogo de **Buscar actualizaciones**.
2. La primera vez, Android abre la opción que permite que SandFly instale apps, y SandFly muestra "Permite que SandFly instale apps y vuelve a intentar la actualización". Activa la opción, vuelve atrás y repite el paso 1.
3. SandFly muestra "Descargando actualización" y el progreso de la descarga en una notificación: el porcentaje y, después de unos segundos, el tiempo restante, como "40%, quedan 1 minuto y 20 segundos".
4. Cuando termina la descarga, se abre el aviso de instalación de Android. Elige **Actualizar** o **Instalar**. En Android 12 y versiones posteriores, una vez que SandFly instaló una de sus propias actualizaciones, las actualizaciones siguientes se instalan sin el aviso.

Con Shizuku en ejecución y con SandFly permitido, SandFly instala la actualización a través de Shizuku, sin los pasos 2 y 4. Esto también funciona donde Android se niega a instalar o actualizar apps de desarrolladores no verificados. Si la instalación a través de Shizuku falla, SandFly instala como se describe arriba.

SandFly se reinicia con la compilación nueva y con la misma configuración. Si el aviso de instalación no se abre, como cuando la pantalla se apagó durante la descarga, presiona la notificación **Actualización de SandFly descargada**. La notificación desaparece después de 10 minutos.

SandFly descarga de dl.sandfly.dev el APK para el procesador del dispositivo y lo comprueba con la suma de verificación SHA-256 que indica sandfly.dev; una descarga que no coincide se borra. Cuando sandfly.dev no tiene un APK para el dispositivo, SandFly descarga de GitHub el APK que funciona en todos los dispositivos. SandFly solo instala compilaciones de SandFly firmadas con la clave de SandFly. Si la descarga es otra cosa, SandFly muestra "La descarga no es una compilación de esta app, por lo que no se instaló". Cuando se corta la conexión, SandFly vuelve a intentarlo hasta cinco veces y continúa la descarga donde se detuvo. Si la descarga sigue fallando, SandFly muestra "No se pudo descargar la actualización". Si vuelves a instalar la misma compilación antes de que SandFly se reinicie, la descarga continúa.

Una compilación de SandFly que creas tú mismo se firma con otra clave. Android no instala una versión de SandFly sobre ella, ni al revés. Desinstala una antes de instalar la otra.

En un reloj, consulta [](#devices-watch-updates).

### Aparecer como instalado desde Google Play {#updates-play-installer}

Algunas apps, como algunas apps de bancos, desactivan los servicios de accesibilidad que Android registra como instalados desde un lugar que no sea Google Play. **Actualizaciones e instalación** > **Aparecer como instalado desde Google Play** hace que Android registre Google Play como el instalador de SandFly, para que esas apps mantengan SandFly activado. La opción está desactivada de forma predeterminada y requiere Shizuku o root. Está activada cuando Android registra Google Play como instalador, como después de instalar desde [sandfly.dev/install](https://sandfly.dev/install) con **Aparecer como instalado desde Google Play** seleccionado.

Cuando activas la opción, SandFly vuelve a instalar su propio APK a través de Shizuku, con Google Play como instalador. SandFly se reinicia durante la instalación, así que la voz se detiene un momento. La app y su configuración no cambian. Solo cambia lo que se les dice a las demás apps sobre el instalador. Una app puede averiguar de otras formas que SandFly no se instaló desde Google Play.

Mientras la opción está activada:

- SandFly instala las actualizaciones a través de Shizuku, para que Google Play siga registrado como instalador. Si eso falla, SandFly instala la actualización con el aviso de instalación de Android.
- Si algo registra otro instalador, como una actualización instalada mientras Shizuku no estaba en ejecución, SandFly vuelve a registrar Google Play la próxima vez que Shizuku permita SandFly. Hasta entonces, la opción muestra "Activado, pero Google Play aún no está registrado como instalador. SandFly lo establece cuando Shizuku está disponible."
- En algunos teléfonos, Android registra otro instalador incluso después de que SandFly se vuelve a instalar a través de Shizuku. La opción muestra entonces "Activado, pero Android no registró Google Play como instalador cuando SandFly se reinstaló a través de Shizuku." SandFly lo vuelve a intentar con la compilación siguiente.

Al desactivar la opción, se registra el instalador que tenía SandFly antes.

Sin Shizuku, la opción no puede cambiar el instalador. Su acción **Copiar comando** copia un comando de adb que hace lo mismo desde una computadora, en la carpeta que tiene `sandfly.apk`:

```
adb install -r -i com.android.vending sandfly.apk
```

Para volver a registrar el instalador como una instalación normal, ejecuta `adb install -r sandfly.apk`.

### Shizuku {#updates-shizuku}

[Shizuku](https://shizuku.rikka.app) es una app que ejecuta comandos para otras apps con los permisos de adb. Con Shizuku en ejecución y con SandFly permitido, SandFly se otorga a sí mismo permisos que Android solo da a través de adb, y ejecuta comandos que solo adb puede ejecutar. SandFly requiere Shizuku 11 o versiones posteriores. Shizuku 13.6.0 no puede iniciar el servicio de SandFly en algunos teléfonos MediaTek y Transsion, y SandFly dice entonces "Shizuku no pudo iniciar el servicio de SandFly"; Shizuku 13.5.4 funciona en ellos.

#### Configurar Shizuku {#updates-shizuku-setup}

1. Instala Shizuku e inícialo como se indica en la app de Shizuku. En Android 11 y versiones posteriores, Shizuku se puede iniciar con la depuración inalámbrica, sin computadora. En un dispositivo rooteado, Shizuku también se puede iniciar con root.
2. Activa SandFly, si está desactivado.
3. Cuando Shizuku está en ejecución mientras SandFly está activado, Shizuku muestra un diálogo para permitir SandFly. Elige permitirlo.

SandFly solicita acceso a Shizuku por sí solo una sola vez. Después, el diálogo de Shizuku se abre cuando activas una función que necesita Shizuku. Si elegiste denegar SandFly y no volver a preguntar, permite SandFly en la app de Shizuku.

Shizuku iniciado con la depuración inalámbrica o con adb se detiene cuando se reinicia el dispositivo. Vuelve a iniciarlo en la app de Shizuku.

#### Funciones que usan Shizuku o root {#updates-shizuku-features}

Sin Shizuku ni root, estas funciones no están disponibles o funcionan de forma limitada, como se describe en sus capítulos:

- **Tocar** > **Corregir la exploración táctil bloqueada**, activada de forma predeterminada, necesita el permiso DUMP para corregir la exploración táctil cuando Android deja un toque apoyado. Sin él, SandFly solo dice que la exploración táctil puede estar bloqueada. Consulta [](#touch).
- **Salida de audio** > **Altavoz al alejar el teléfono del oído** necesita permiso para administrar llamadas. Requiere Android 12 o versiones posteriores. Consulta [](#sound).
- **Salida de audio** > **Restablecer el audio de accesibilidad después de las llamadas** solo funciona a través de Shizuku o root. Requiere Android 13 o versiones posteriores. Consulta [](#sound).
- **Teclas de volumen** > **Combinaciones de las teclas de volumen con la pantalla apagada** solo funciona a través de Shizuku, no de root. Consulta [](#buttons).
- **Recientes** > **Usar Recientes de SandFly** lee las apps recientes del sistema, y cierra apps, a través de Shizuku o root. Sin ellos, Recientes de SandFly, **Aplicación anterior** y **Aplicación siguiente** usan las apps que pasaron a primer plano desde que se inició SandFly. Alt+Tab y abrir apps en pantalla dividida también necesitan Shizuku o root. Consulta [](#display).
- Los interruptores del panel de configuración rápida de SandFly, como Wi-Fi, Bluetooth, datos móviles y modo avión, y sus controles de brillo, rotación automática, luz nocturna, atenuación adicional, color y tamaño de la pantalla. Sin Shizuku ni root, algunos interruptores abren la configuración del sistema en su lugar. Consulta [](#display).
- El historial del portapapeles agrega el texto copiado en otras apps solo a través de Shizuku o root, con **Agregar lo que se copie en otras apps** en la **Configuración** del historial. Consulta [](#typing).
- Gboard reproduce su propia respuesta de las teclas, como **Vibrar al presionar las teclas**, mientras exploras sus teclas, solo a través de Shizuku o root. Consulta [](#typing).
- Los comandos que ejecutan el atajo de accesibilidad de otro servicio de accesibilidad. Un servicio de accesibilidad que no usa el botón de accesibilidad, como TalkBack, se activa y se desactiva sin Shizuku una vez que SandFly tiene el permiso para cambiar la configuración segura. Consulta [](#commands).
- Los comandos **Mosaicos de aplicaciones** y **Mosaicos del sistema**, y **Agregar mosaico del sistema** en la configuración del panel de configuración rápida. Sin Shizuku ni root, un mosaico solo funciona si está en la configuración rápida del sistema, y **Agregar mosaico del sistema** busca los mosaicos en la configuración rápida del sistema. Consulta [](#commands-categories) y [](#display-quick-settings).
- Los accesos directos de app que una app agrega mientras se ejecuta, y los accesos directos que solo puede abrir la app de la pantalla principal, se enumeran solo a través de Shizuku o root. Consulta [](#gestures-app-shortcuts).
- Los scripts y las macros que presionan teclas, o que escriben texto donde no hay un campo de texto, y los pasos de macro que cambian los controles de configuración rápida enumerados arriba. Consulta [](#scripts) y [](#macros).
- **Notificaciones** > **Mostrar el contenido sensible de las notificaciones**. Requiere Android 15 o versiones posteriores. Consulta [](#notifications-sensitive).
- **Escritura** > **Decir las teclas de contraseñas sin auriculares** necesita el permiso para cambiar la configuración segura. Consulta [](#typing-password-keys).
- Los comandos **Reiniciar teléfono** y **Apagar teléfono**. Sin Shizuku ni root, abren el menú de encendido. Consulta [](#commands-categories).
- El modo táctil del control remoto de SandFly Pro envía toques a la pantalla del teléfono controlado, con todo su audio y el micrófono, solo con Shizuku o root en ese teléfono. Consulta [](#pro-remote).
- El agente de SandFly Pro escribe en apps sin campo de texto, y presiona teclas que no sean Atrás, Inicio e Intro, solo a través de Shizuku. Consulta [](#pro-agent-limits).
- **Actualizaciones e instalación** > **Aparecer como instalado desde Google Play**. Consulta [](#updates-play-installer).
- **Configuración para desarrolladores** > **Compilar con el perfil de ART**. Consulta [](#help-developer).

Cuando SandFly se inicia con Shizuku o root permitidos, se otorga a sí mismo los permisos que necesitan las funciones que activaste.

#### Otorgar permisos con adb {#updates-adb}

Sin Shizuku, una opción que necesita un permiso de adb muestra el comando de adb en su descripción, y su acción **Copiar comando** copia el comando al portapapeles. Ejecuta el comando desde una computadora con adb, con el dispositivo conectado y la depuración por USB o la depuración inalámbrica activada, y luego vuelve a la opción.

Los comandos son:

- Para **Corregir la exploración táctil bloqueada**:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
  ```

- Para **Altavoz al alejar el teléfono del oído**:

  ```
  adb shell appops set io.github.aaron_gh.sandfly MANAGE_ONGOING_CALLS allow
  ```

- Para **Mostrar el contenido sensible de las notificaciones**:

  ```
  adb shell appops set io.github.aaron_gh.sandfly RECEIVE_SENSITIVE_NOTIFICATIONS allow
  ```

- Para **Decir las teclas de contraseñas sin auriculares**, para pasar los atajos de accesibilidad de Backtalk Aaron, consulta [](#getting-started-backtalk), y para activar y desactivar servicios de accesibilidad sin Shizuku:

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
  ```

**Restablecer el audio de accesibilidad después de las llamadas** no tiene ningún permiso que adb pueda otorgar. Sin Shizuku, la opción muestra un comando de adb que restablece una vez la salida de audio de accesibilidad, para cuando la voz se reproduce en el auricular después de una llamada. El comando nombra el APK instalado, así que vuelve a copiarlo después de que SandFly se actualice.

### Usar root en lugar de Shizuku {#updates-root}

En un dispositivo rooteado, SandFly puede ejecutar sus comandos con root en lugar de Shizuku. Activa **Shizuku y root** > **Usar root en lugar de Shizuku**. La opción está desactivada de forma predeterminada.

SandFly ejecuta entonces los comandos a través de `su`, como el usuario shell, el usuario que usan adb y Shizuku. El administrador de root del dispositivo, como Magisk o KernelSU, muestra un diálogo para otorgarle root a SandFly. Las funciones que necesitan Shizuku usan root mientras la opción está activada, excepto **Combinaciones de las teclas de volumen con la pantalla apagada**, que no se muestra en el modo root. Cuando `su` no otorga root, Recientes y la pantalla dividida dicen "Sin acceso root".

Nota: Si `su` no puede ejecutar comandos como el usuario shell en el dispositivo, SandFly los ejecuta como root. En ese caso, no funcionan agregar al historial del portapapeles lo que se copia en otras apps ni el interruptor del hotspot.
