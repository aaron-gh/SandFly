# Providing a braille display from another app

An app can give SandFly a braille display that SandFly can't reach on its own, such as the built-in keys and cells of a braille notetaker, or a display behind its maker's own software. SandFly then works with it as it does with a display connected through Bluetooth or USB: the keys navigate and type, and the cells show what SandFly shows.

## What the user controls

A display can read everything SandFly shows, which can be anything on the screen, and its keys can do anything that a braille display's keys can, so it can control the device. SandFly only uses displays from apps that the user allows in SandFly, after a warning that says so:

- When SandFly finds an app that can be a display and the user hasn't answered for it yet, it asks with a notification, which opens the warning.
- An app can also open the warning itself (see below).
- **Displays from other apps** in SandFly's braille display settings lists every app that can be a display, and the user can allow or stop allowing each one there. Allowing one there shows the warning too.

If the signing certificate of your app changes, the user has to allow the app again.

While a display from an app is in use, SandFly shows a notification that says which app it is. SandFly doesn't limit what an allowed display sends or how quickly.

## Your app's manifest

Declare the permission, which only lets your app ask to be a display, and provide a service that only SandFly can bind:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.BRAILLE_DISPLAY" />

<application>
    <service
        android:name=".DisplayService"
        android:exported="true"
        android:permission="io.github.aaron_gh.sandfly.permission.BIND_BRAILLE_DISPLAY">
        <intent-filter>
            <action android:name="io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY" />
        </intent-filter>
    </service>
</application>
```

SandFly uses only services that require `BIND_BRAILLE_DISPLAY`, from apps whose manifest declares `BRAILLE_DISPLAY`. It checks the manifest, not whether Android granted the permission: Android grants it only if SandFly was installed before your app was installed or last updated.

On Android 11 and later, also make SandFly visible to your app, so that you can reach it:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

SandFly binds your service once the user allows your app, and keeps it bound while it's running, so your app keeps running while SandFly does; it binds it again if it stops. SandFly looks for displays when it starts, when an app is installed or updated, and when the user allows or stops allowing one.

To ask the user straight away, rather than waiting for the notification from SandFly, open the warning:

```kotlin
context.startActivity(
  Intent("io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("io.github.aaron_gh.sandfly.extra.PACKAGE", context.packageName)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
```

It does nothing if your app is allowed already. To have SandFly look for displays again, such as after your app's hardware appears, send:

```kotlin
context.sendBroadcast(
  Intent("io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED").setPackage("io.github.aaron_gh.sandfly"))
```

## The interface

Copy `braille/brailledisplay/src/phone/aidl/io/github/aaron_gh/sandfly/braille/IBrailleDisplay.aidl` and `IBrailleDisplayHost.aidl` into your app, keeping the package `io.github.aaron_gh.sandfly.braille`. Your service returns an `IBrailleDisplay`, and SandFly gives it an `IBrailleDisplayHost` to call:

```kotlin
class DisplayService : Service() {
  private var host: IBrailleDisplayHost? = null

  private val display =
    object : IBrailleDisplay.Stub() {
      override fun onHostConnected(host: IBrailleDisplayHost) {
        this@DisplayService.host = host
        // When your hardware is ready: its name and number of text cells.
        host.start("Example display", 40)
      }

      override fun showCells(cells: ByteArray) {
        // Show cells on the hardware.
      }
    }

  override fun onBind(intent: Intent): IBinder = display
}
```

| `IBrailleDisplayHost` method | What it does |
| --- | --- |
| `start(name, cellCount)` | The display is ready, with this name and number of text cells, at most 1000. Use 0 for a display that only has keys. Call it again if either changes. |
| `stop()` | The display can't be used any more, for example because its hardware went away. Call `start` when it's back. |
| `brailleKeys(dots, space)` | Braille keys pressed together, with bit 0 for dot 1 up to bit 7 for dot 8, and whether the space bar was one of them. They run the same command as on any other braille display, and otherwise type. Send `brailleKeys(0, true)` for the space bar alone. |
| `command(name, argument)` | Runs a braille display command for one of your other keys. `name` is the name of a command in SandFly's `BrailleInputEvent` without its `CMD_` prefix, such as `NAV_ITEM_NEXT`, `NAV_PAN_DOWN`, `ACTIVATE_CURRENT` or `GLOBAL_BACK`. For `ROUTE`, `argument` is the cell, counting from 0; otherwise it's 0. |

`showCells(cells)` gives your display what to show, one byte per cell, with the same bits as `brailleKeys`.

All of these calls are one-way, so they return at once.

## One display at a time

SandFly uses one display at a time. A display connected through Bluetooth or USB comes first: while one is connected, displays from apps wait, and one that is in use steps aside when it connects and comes back when it disconnects. If several allowed apps start a display, SandFly uses the first, and the others wait until it stops.

## Deprecated names

These names, from Backtalk, are deprecated:

| Deprecated | Use |
| --- | --- |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.braille.IBrailleDisplay` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplay` |
| `fyi.quin.backtalk.braille.IBrailleDisplayHost` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplayHost` |
| `fyi.quin.backtalk.action.ASK_BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.extra.PACKAGE` | `io.github.aaron_gh.sandfly.extra.PACKAGE` |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAYS_CHANGED` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED` |

SandFly binds a service with the deprecated action through the deprecated interfaces, so change the action and both interfaces together. A service with both actions is bound through the new interfaces. For `BRAILLE_DISPLAYS_CHANGED`, the warning names your app only on Android 14 and later, when the broadcast shares its identity.

SandFly 0.8.0 and later still take these names from apps built against them, and log a warning with the tag `SandFlyApi` the first time each app uses one while SandFly runs. To see the warnings:

```sh
adb logcat -s SandFlyApi
```

If your app is a debuggable build, SandFly also posts a notification that lists the deprecated names it used.

The deprecated names will be removed in a later release. SandFly 0.7.0 and earlier take only the deprecated names. To work with those too, declare both actions, and in `onBind` return the interface that matches the action of the intent.
