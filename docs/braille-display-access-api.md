# Using the braille display from another app

An app can use the braille display SandFly is connected to with a BRLTTY of its own, such as an app that runs Linux and gives the display to Linux's screen reader. While the app has the display, SandFly's BRLTTY is stopped and SandFly passes the display's raw input and output, so the app's BRLTTY runs the display's own driver and key tables: it gets the display's keys exactly as BRLTTY on a computer does.

## What the user controls

*   An app can use the display only once the user allows it, after a warning that the app receives every key pressed on the display, including what the user types. The first time an app asks, SandFly asks with a notification. An app can also open the warning itself (see below).
*   **Braille display** > **Apps that use the braille display** lists the apps that declare the permission, and the user can allow or stop allowing each one there.
*   While the device is locked, SandFly keeps the display. It lends it again once the device is unlocked.

## Your app's manifest

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.BRAILLE_DISPLAY_ACCESS" />

<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

SandFly checks that your manifest declares the permission, not whether Android granted it: Android grants it only if SandFly was installed before your app was installed or last updated. Calls from an app that doesn't declare it are ignored.

Copy `IBrailleDisplayAccess.aidl` and `IBrailleDisplayAccessClient.aidl` from `braille/brailledisplay/src/phone/aidl/io/github/aaron_gh/sandfly/braille/` into your app, keeping the package `io.github.aaron_gh.sandfly.braille`, and bind to the service:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY_ACCESS").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

To open the warning yourself:

```kotlin
context.startActivity(
  Intent("io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY_ACCESS")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("io.github.aaron_gh.sandfly.extra.PACKAGE", context.packageName)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
```

## Calls

Every call passes your `IBrailleDisplayAccessClient`, which identifies your app's connection. When your process ends, SandFly takes the display back. Calls are one-way and return at once.

| Method | What it does |
| --- | --- |
| `watch(client)` | Reports the connected display to `client` now and whenever it changes. |
| `unwatch(client)` | Stops reporting, and gives the display back if `client` has it. |
| `take(client)` | Asks for the display, now or once one connects, until `release` or `unwatch`. |
| `release(client)` | Gives the display back to SandFly. |
| `write(client, data)` | Sends data to the display while `client` has it: bytes over a Bluetooth serial connection, or one HID output report as Linux hidraw writes it: the report ID first, or 0 for a display without report IDs. |

## Callbacks

| Callback | Meaning |
| --- | --- |
| `onDisplay(bus, hid, driver, name, address, vendorId, productId)` | A display is connected or changed. `bus` is `bluetooth` or `usb`; `hid` says whether SandFly reaches it through HID; `driver` is the code of the BRLTTY braille driver SandFly uses for it, such as `ht`; `address` is the Bluetooth address, or null over USB; `vendorId` and `productId` are its USB IDs, or 0. |
| `onNoDisplay()` | No display is connected. |
| `onTaken(usbDevice, hidDescriptor)` | Your app has the display and SandFly's BRLTTY is stopped. Over USB without HID, `usbDevice` is an open usbfs file descriptor for the device: your BRLTTY uses it as `/dev/bus/usb/...`, and you close it when you no longer have the display. Over HID, `hidDescriptor` is the display's report descriptor. |
| `onReleased()` | SandFly has the display again: your app released it, the display disconnected, another app took it, the device locked, or the user stopped allowing your app. |
| `onData(data)` | Data from the display: bytes over a Bluetooth serial connection, or one HID input report. Every report the display sends comes through, as Linux passes them on `/dev/hidraw`. |

The last app to call `take` has the display.

## Over USB

Your BRLTTY drives the device through the usbfs file descriptor and claims its interfaces, so SandFly's BRLTTY can't open the device until yours has closed it. Call `release` once your BRLTTY has closed the device, also after `onReleased`. SandFly waits up to 2 seconds for it.

If SandFly restarts, the connection reports `onServiceDisconnected`, then `onServiceConnected` when SandFly is back. Call `watch`, and `take` if you want the display, again in `onServiceConnected`.

SandFly versions without this service return false from `bindService`.
