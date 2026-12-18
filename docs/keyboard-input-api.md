# Taking keys from SandFly

An app can take keys from SandFly: every key or only some, while it is in front or also while another app is. SandFly leaves the keys an app takes to Android without doing anything with them, so no SandFly command runs and speech doesn't stop. An app can declare this in its manifest, by activity and by a state it sets, and change it while it runs.

## Where the keys go

Android gives each key to every accessibility service that filters keys, and then, if none of them handles it, to the window with input focus. Taking a key from SandFly means SandFly doesn't handle it. Then:

*   While your app is in front, its focused window gets the key, unless another accessibility service handles it.
*   While your app isn't in front, the key goes to the app in front, unless an accessibility service handles it. To get keys in the background, your app needs an accessibility service of its own that requests key filtering (`flagRequestFilterKeyEvents` and `canRequestFilterKeyEvents`) and handles the keys in `onKeyEvent`.

## What the user controls

*   Every app that declares keyboard input or declares the permission below can take keys, until the user unchecks it in **Keyboard shortcuts** > **Keyboard input to apps**. Nothing your app declares or asks for has any effect then.
*   The keys of **Turn SandFly keyboard input on or off** stay with SandFly. Pressed while your app takes every key, they stop your app from taking any key until it makes a request or sets its state again, or comes to the front again. Pressed again, they give the keys back.
*   While the device is locked, only an app in front takes keys.
*   SandFly says "Keyboard input to" and your app's name when your app starts taking every key, and "SandFly keyboard input on" when it stops. Taking some keys says nothing.
*   The volume keys and the Power key stay with SandFly unless your app names them. Holding both volume keys to unlock touch always works.

## Which keys apply

For each app, SandFly uses the first of these that applies:

1.  The last request your app made while it runs, until it calls `reset`.
2.  The rules in your manifest declaration that match the current activity and state.
3.  No keys.

The keys of every app add up: a key goes to Android when any app takes it.

## Declaring keys in the manifest

Add a `<meta-data>` element inside your `<application>` element that names an XML resource:

```xml
<meta-data
    android:name="io.github.aaron_gh.sandfly.keyboard_input"
    android:resource="@xml/keyboard_input" />
```

In `res/xml/keyboard_input.xml`, each `<keys>` element inside `<keyboard-input>` is a rule:

```xml
<keyboard-input>
    <!-- Every key while RemoteActivity is in front. -->
    <keys activity=".RemoteActivity" />

    <!-- Every key, also while another app is in front, while the state is "connected". -->
    <keys state="connected" background="true" />

    <!-- The arrow keys and Space while GameActivity is in front. -->
    <keys activity=".GameActivity" codes="DPAD_UP DPAD_DOWN DPAD_LEFT DPAD_RIGHT SPACE" />

    <!-- F5 and the volume keys, whatever is in front. -->
    <keys codes="F5 VOLUME_UP VOLUME_DOWN" background="true" />
</keyboard-input>
```

| Attribute | Meaning |
| --- | --- |
| `codes` | The keys, separated by spaces or commas: names as `KeyEvent` writes them, with or without `KEYCODE_`, such as `F1` or `KEYCODE_F1`, or numbers. Without `codes`, every key except the volume keys and the Power key. A name or number that isn't a key code skips the rule. |
| `activity` | The activity in front, as the manifest writes it: `.RemoteActivity`, `RemoteActivity` or `com.example.remote.RemoteActivity`. `*` matches any activity. |
| `state` | The state your app last set with `setState`. A rule with a state doesn't match until your app sets that state. |
| `background` | `true`: the rule applies also while your app isn't in front. A rule with an `activity` applies only while your app is in front. Any value other than `true` or `false` skips the rule. |

A rule without `activity` or `state` applies in every activity or every state. Matching rules add up. SandFly reads up to 64 rules, up to 256 keys in each, and skips elements it doesn't know.

An empty `<keyboard-input />` takes no keys until your app asks for them.

SandFly learns which activity is in front when the activity opens. If SandFly starts while one of your activities is already open, rules that name an activity apply from the next activity that opens. SandFly reads the declaration again when your app is updated.

## Asking while your app runs

Declare the permission in your manifest:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.KEYBOARD_INPUT" />
```

SandFly checks that your manifest declares the permission, not whether Android granted it: Android grants it only if SandFly was installed before your app was installed or last updated.

On Android 11 and later, also make SandFly visible to your app:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

Copy `screenreader/src/main/aidl/io/github/aaron_gh/sandfly/keyboardinput/IKeyboardInput.aidl` into your app, keeping the package `io.github.aaron_gh.sandfly.keyboardinput`, and bind to the service:

```kotlin
val intent =
  Intent("io.github.aaron_gh.sandfly.action.KEYBOARD_INPUT").setPackage("io.github.aaron_gh.sandfly")
context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
```

Every call passes a client binder: any `Binder` your app creates once and keeps for as long as its process runs. When the process ends, SandFly drops your app's request and state.

```kotlin
val client = Binder()
val keyboardInput = IKeyboardInput.Stub.asInterface(service)

// Every key, also while another app is in front.
keyboardInput.requestAllKeys(client, true)

// F1 to F4 while your app is in front.
keyboardInput.requestKeys(
  client,
  intArrayOf(KeyEvent.KEYCODE_F1, KeyEvent.KEYCODE_F2, KeyEvent.KEYCODE_F3, KeyEvent.KEYCODE_F4),
  false,
)

// No keys, whatever the manifest declares, until the next request.
keyboardInput.stop(client)

// Back to what the manifest declares.
keyboardInput.reset(client)

// The state that the manifest's rules match.
keyboardInput.setState(client, "connected")
keyboardInput.setState(client, null)
```

| Method | What it does |
| --- | --- |
| `requestAllKeys(client, background)` | Every key except the volume keys and the Power key. With `background` true, also while your app isn't in front. |
| `requestKeys(client, keyCodes, background)` | The keys with the key codes in `keyCodes`, up to 256, the volume keys and the Power key too when listed. Numbers that aren't key codes are ignored. With `background` true, also while your app isn't in front. |
| `stop(client)` | No keys for your app, even when the manifest declares them, until your app makes another request or calls `reset`. |
| `reset(client)` | Drops the request, so that the manifest declaration applies again. |
| `setState(client, state)` | Sets the state that the declaration's rules match. `null` or an empty string clears it. States longer than 256 characters are ignored. |

Each request replaces the one before it. Calls are one-way and return at once. A request without `background` applies only while your app is in front; made in the background, it applies when your app comes to the front.

A key goes where its press went: when your app starts or stops taking a key while it is held down, its repeats and release still go where the press went.

If SandFly restarts, the connection reports `onServiceDisconnected`, then `onServiceConnected` when SandFly is back. Send your request and state again in `onServiceConnected`.

SandFly 0.8.0 and earlier have no keyboard input service: `bindService` returns false.
