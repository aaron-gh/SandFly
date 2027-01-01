## Relojes y televisores {#devices}

SandFly funciona en relojes con Wear OS y en Android TV y Google TV. Este capítulo describe en qué se diferencia SandFly en estos dispositivos respecto de los teléfonos. Todo lo demás de esta guía también se aplica a ellos, salvo las funciones que necesitan una pantalla táctil, un teléfono o hardware que el dispositivo no tiene.

### Relojes con Wear OS {#devices-watch}

Los relojes tienen su propia compilación de SandFly, `sandfly-wear.apk`. Tiene la misma configuración que los teléfonos, salvo las opciones de funciones que los relojes no admiten.

#### Instalar SandFly en un reloj {#devices-watch-install}

`sandfly-wear.apk` se instala desde una computadora con adb.

1. Descarga `sandfly-wear.apk` de la [última versión](https://github.com/aaron-gh/SandFly/releases/latest) en la computadora.
2. En el reloj, activa las opciones para desarrolladores y luego activa **Depuración por ADB** y la depuración inalámbrica. Los pasos dependen del reloj. En la mayoría de los relojes, presiona siete veces el número de compilación en la configuración de **Información** para mostrar las opciones para desarrolladores.
3. En la computadora, conéctate al reloj con `adb connect` y la dirección que muestra la opción de depuración inalámbrica del reloj. Algunos relojes primero deben vincularse con `adb pair`.
4. Ejecuta:

   ```
   adb install sandfly-wear.apk
   ```

5. En el reloj, activa SandFly en la configuración de accesibilidad.

Para abrir la configuración de SandFly en un reloj, abre **SandFly** en la lista de apps del reloj. La primera vez que se activa SandFly, abre el instructivo para relojes.

#### Gestos en relojes {#devices-watch-gestures}

Las pantallas de los relojes detectan como máximo dos dedos, así que los gestos con tres o cuatro dedos no están disponibles. Los deslizamientos con dos dedos llegan a la app, donde desplazan el contenido.

Los relojes usan los gestos predeterminados de los teléfonos, salvo estos:

| Gesto | Comando en relojes |
| --- | --- |
| Presionar 2 veces y mantener presionado con 2 dedos | Abrir el menú de SandFly |
| Presionar 3 veces y mantener presionado con 2 dedos | Activar o desactivar la voz |
| Deslizar hacia la izquierda y luego hacia arriba | Repetir la última frase leída |
| Deslizar hacia la derecha y luego hacia arriba | Subir el volumen |
| Deslizar hacia la derecha y luego hacia abajo | Bajar el volumen |
| Deslizar hacia la izquierda y luego hacia abajo | Sin asignar |

Para ver los gestos predeterminados de los teléfonos, consulta [](#appendix-gestures). Para cambiar un gesto, ve a **Gestos**. Consulta [](#gestures).

#### Configuración y funciones en relojes {#devices-watch-settings}

En los relojes:

- Los controles de lectura incluyen **Desplazamiento** y **Volumen de accesibilidad** de forma predeterminada. Consulta [](#reading).
- El menú de SandFly se desplaza, para que se pueda llegar a todos los elementos. **Describir la pantalla** no está en el menú de forma predeterminada. El elemento que desactiva SandFly se llama **Desactivar**. Consulta [](#commands).
- **Nuevas funciones de SandFly** se llama **Novedades**.
- Pausar SandFly no está disponible, y **Reanudar SandFly** no aparece. Consulta [](#pause).
- **Practica los gestos** no aparece en **Ayuda y comentarios** ni en **Gestos**.
- **Guía del usuario**, **Entrenador de gestos**, **Práctica de teclado** y **Compartir registro** no están en **Ayuda y comentarios**, y las pantallas de configuración no tienen el botón **Ayuda**.
- **Historial de versiones** y **Política de Privacidad** muestran la dirección de la página cuando el reloj no tiene navegador.
- Las macros no ofrecen los pasos **Abrir página de configuración**, **Establecer volumen**, **Establecer modo de timbre**, **Presionar teclas**, **Mostrar mensaje**, **Descargar vínculo**, **Traducir texto** y **Compartir texto**. Consulta [](#macros).

Estas funciones no están disponibles en relojes y su configuración no aparece: scripts, marcadores de lugar, los widgets de apps, la cuadrícula de la pantalla, NVDA remoto, el toque directo, **Doble toque toca la pantalla**, el toque en la parte posterior, sacudir, la configuración de gestos de borde y de esquina, los gestos **Mantener presionado y hacer un gesto** y **Tocar y luego deslizar**, el teclado braille, el teclado de escritura a mano, el teclado de SandFly, la IA en el dispositivo, **Usar SandFly como fondo de pantalla**, **Altavoz al alejar el teléfono del oído**, **Restablecer el audio de accesibilidad después de las llamadas**, **Combinaciones de las teclas de volumen con la pantalla apagada** y **Mostrar instrucciones para desactivar SandFly**.

Para las notificaciones en relojes Samsung, consulta [](#notifications).

#### Actualizaciones en relojes {#devices-watch-updates}

Un reloj se actualiza a las nuevas compilaciones para relojes, como se describe en [](#updates). El reloj descarga la actualización por su propia conexión Wi-Fi cuando hay Wi-Fi disponible, no a través del teléfono, y muestra el progreso en una notificación. Si no se abre el aviso de instalación, por ejemplo porque la pantalla se apagó durante la descarga, presiona la notificación **Actualización de SandFly descargada**.

### Android TV {#devices-tv}

El mismo `sandfly.apk` de los teléfonos se instala en Android TV y Google TV.

#### Instalar SandFly en un televisor {#devices-tv-install}

1. En el televisor, activa las opciones para desarrolladores y la depuración por red. Los pasos dependen del televisor.
2. En una computadora de la misma red, conéctate al televisor con `adb connect` y la dirección IP del televisor.
3. Descarga `sandfly.apk` de la [última versión](https://github.com/aaron-gh/SandFly/releases/latest) y ejecuta:

   ```
   adb install sandfly.apk
   ```

4. En el televisor, activa SandFly en la configuración de accesibilidad. En la mayoría de los televisores está en **Configuración** > **Preferencias del dispositivo** > **Accesibilidad**.

En muchos televisores, mantener presionados a la vez Atrás y Abajo en el control remoto durante 3 segundos activa o desactiva SandFly. Es el atajo de accesibilidad del televisor, que también puedes configurar en la configuración del televisor.

Para abrir la configuración de SandFly, elige **Configuración de SandFly** entre las apps de la pantalla principal del televisor.

#### Usar el control remoto {#devices-tv-remote}

En un televisor, el control remoto mueve el foco:

- Los botones de flecha mueven el foco al siguiente elemento hacia arriba, abajo, la izquierda o la derecha.
- Seleccionar activa el elemento enfocado. Cuando el elemento enfocado no se puede activar, seleccionar llega a la app.
- Mantén presionado seleccionar para mantener presionado el elemento enfocado.
- En un control deslizante, seleccionar inicia el modo del control deslizante, y SandFly dice "comenzó Modo del control deslizante". Los botones de flecha cambian el valor. Vuelve a presionar seleccionar para terminar el modo del control deslizante.
- Con **Configuración para desarrolladores** > **Habilitar la depuración de árbol de nodos** activado, el botón de búsqueda escribe el árbol de elementos de la pantalla en el registro del sistema. Consulta [](#help-developer).

SandFly no procesa los botones de flecha ni seleccionar mientras se muestra el teclado en pantalla. Para los teclados físicos, consulta [](#keyboards).

#### Configuración y funciones en televisores {#devices-tv-settings}

En los televisores:

- No aparece la configuración de las funciones que necesitan una pantalla táctil o un teléfono, como **Gestos**, **Practica los gestos**, **Entrenador de gestos**, **Toque directo**, **Cuadrícula de la pantalla**, **Widgets de apps**, **Lectura del estado**, **Usar Recientes de SandFly**, **Usar la lista de notificaciones de SandFly**, **Altavoz al alejar el teléfono del oído** y **Descripciones de imagen y pantalla**. Tampoco aparecen las pantallas de configuración **Menú de SandFly** y **Controles de lectura**.
- Pausar SandFly no está disponible, y **Reanudar SandFly** no aparece. Consulta [](#pause).
- **Ayuda y comentarios** > **Instructivo de SandFly** abre el instructivo para televisores si el televisor tiene uno. Si no, el elemento se llama **Ayuda**.
- **Nuevas funciones de SandFly** no aparece.
- Los televisores a menudo no muestran notificaciones, así que puede que no aparezca la notificación de actualización. Para actualizar, ve a **Actualizaciones e instalación** > **Buscar actualizaciones**. Consulta [](#updates-check).
