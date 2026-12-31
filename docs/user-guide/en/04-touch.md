## Touch {#touch}

**Touch** in SandFly settings sets how touching the screen focuses and activates items, when touch is locked, and which apps get touches directly. Gestures are described in [](#gestures), and reading the screen by touch in [](#reading).

### Focus and activate items {#touch-activation}

By default, touching an item focuses it and SandFly reads it, and a double-tap anywhere on the screen activates the focused item. The settings in this section change that.

#### Focus delay {#touch-focus-delay}

**Touch** > **Focus delay** sets how long the finger rests on an item before SandFly focuses it and reads it, from **No delay** (0.01 seconds) to 2 seconds. The default is 0.1 seconds. A shorter delay makes SandFly speak sooner after you touch the screen. A swipe that starts moving within the delay is still a swipe; with 0.05 seconds or less, a movement of 0.4 mm within the delay already counts. These short delays are never shorter than the time the touch screen takes to report that a swipe's finger has moved, which SandFly learns from the swipes it recognizes; on some phones that is about 0.05 seconds. Choosing a delay shorter than 0.1 seconds turns on **Single-tap to activate** and **Double-tap after a swipe**, after a warning, as a tap focuses the item under the finger at once. Choosing 0.1 seconds or longer again turns off whichever of them it turned on, unless you changed it yourself in the meantime. With **Single-tap to activate** turned off again, a tap only focuses the item under the finger and two quick taps are two taps, so items are activated by another gesture, such as a corner tap; on the keyboard, the typing method applies. Needs Android 13 or later.

**Focus delay** is also a reading control, off by default; see [](#commands).

#### Single-tap to activate {#touch-single-tap}

With **Touch** > **Single-tap to activate** on, a single tap on the focused item activates it. It's off by default. It needs explore by touch, and isn't on TVs.

With a **Focus delay** of 0.1 seconds or longer, the tap first waits **Time between one-finger taps** for a second tap. A tap on another item focuses it, and a double-tap anywhere on the screen runs the double-tap command, as with **Single-tap to activate** off.

With a shorter **Focus delay**, a single tap on or near the focused item runs the double-tap command as the finger lifts. A finger held still there for Android's long-press time runs the double-tap-and-hold command. A second tap within **Time between one-finger taps** does nothing, so a double-tap from habit runs the command once. A tap elsewhere is spoken as the finger lifts, without waiting for a second tap, unless **Double-tap after a swipe** is on. These settings apply only with a **Focus delay** shorter than 0.1 seconds:

- **Single-tap distance**: how far from the focused item a tap still counts: **On the item**, 0.5 cm, 1 cm, 1.5 cm or 2 cm. The default is 0.5 cm. Around an item that covers more than half of the screen, only taps on the item count. A tap on another item within the distance, or on a control inside the focused item, focuses that item. Only an item you focused yourself counts, not one SandFly or the app focused, such as the first item of a new screen, and only while it still shows the same item.
- **Single-tap only within the time between taps**: a tap counts only within **Time between one-finger taps** after the touch before it; a later tap focuses the item under the finger. It's off by default.
- **Double-tap after a swipe**: after a swipe or a command focuses an item, or a one-finger swipe moves within the focused item, such as by word or line, a double-tap anywhere on the screen runs the double-tap command on it. A tap on the item or away from it then waits for a possible second tap before it's explored, so a single tap doesn't activate the item; a finger held still on the item still runs the double-tap-and-hold command. A finger held elsewhere is explored only once it's down longer than a tap, even with a shorter **Focus delay**. This ends when you touch an item. It's off by default, and turns on with a **Focus delay** shorter than 0.1 seconds.
- **Stop waiting for a double-tap after**: ends **Double-tap after a swipe** 1, 2, 3 or 5 seconds after the swipe or command, even if you haven't touched an item. The default is **Off**.

#### Lift to activate {#touch-lift-to-activate}

With lift to activate, lifting the finger after touching an item activates it, as lifting the finger types a key of the on-screen keyboard. **Touch** > **Lift to activate** has three choices:

- **Disabled**: the default.
- **Only on navigation bar**: only the Back, Home and Overview buttons.
- **Entire screen**: every item.

**Lift to activate** is also a reading control, off by default, so you can change it with a swipe up or down; see [](#commands).

#### Cancel a lift activation {#touch-lift-cancel}

While **Lift to activate** is on, there are two ways to lift the finger without activating the item:

- Slide the finger off the bottom of the screen. Lifting in the bottom 3.5 mm of the screen activates nothing, also for keys of the keyboard that type when you lift. SandFly plays a sound and a vibration when the finger reaches the bottom edge.
- Hold the finger on the item. **Touch** > **Hold to cancel** sets how long: **1 second**, **2 seconds**, **3 seconds** or **5 seconds**. After that time on one item, lifting the finger activates nothing, and SandFly plays the same sound and vibration. The default is **Off**. Keys of the keyboard that type when you lift keep their own touch and hold.

#### Tap to activate {#touch-tap-to-activate}

With **Touch** > **Tap to activate** on, a quick tap that lifts before the item under the finger is focused activates that item. While focus has moved in the last 3 seconds, a tap waits for a second tap first, so a double-tap still activates the focused item. It's off by default.

#### Navigation bar buttons {#touch-navigation-bar}

With **Touch** > **Tap to activate navigation bar buttons** on, touches on the navigation bar go straight to Android: a single tap presses a button, and holding Home holds it. It's off by default and needs Android 11 or later. While it's on, **Lift to activate** doesn't apply to the navigation bar.

SandFly doesn't read the buttons as you touch them, but speaks the button that a tap pressed, such as "Back" or "Home". To turn this off, turn off **Touch** > **Speak navigation bar buttons**, which is on by default.

#### Activate with a tap {#touch-activate-with-tap}

Some controls ignore the activation that SandFly sends and react only to a finger on the screen. The **Activate with a tap** command, unassigned by default, taps the middle of the focused item instead. Assign it to a gesture or keyboard shortcut; see [](#gestures). A script can do the same for chosen items whenever they are activated; see [](#scripts). Both need Android 11 or later; otherwise the item is activated as usual.

For apps where activating an item does nothing, turn the app on under **Touch** > **Double tap taps the screen**, or run the **Double tap taps the screen in this app** command, unassigned by default, in the app. Activating an item in that app then taps it. An item that the app gives a named activation action of its own, such as Play on a voice message, and every item in Telegram, is activated with its activation action instead, and tapped only when the app doesn't take it. The command says "Double tap taps the screen on" or "Double tap taps the screen off", or "No app in front" when no app is in front. This also needs Android 11 or later, and isn't on watches or TVs.

#### Swipe on the focused item {#touch-swipe-on-item}

These commands, in the **Swipes on item** category and unassigned by default, send a one-finger swipe to the app, starting at the middle of the focused item:

- **Swipe up on item**, **Swipe down on item**, **Swipe left on item** and **Swipe right on item** swipe in that direction, as for swiping a message to reply to it.
- **Hold then swipe up on item**, **Hold then swipe down on item**, **Hold then swipe left on item** and **Hold then swipe right on item** touch the item, hold the touch for the Android long-press time, and then swipe without lifting. For example, focus the voice message button in WhatsApp and run **Hold then swipe up on item** to record with the recording locked.

**Swipe up on screen**, **Swipe down on screen**, **Swipe left on screen** and **Swipe right on screen**, in the same category, send the same swipe from the middle of the app's part of the screen, whatever has focus. In apps that show one video at a time, such as TikTok, YouTube Shorts and Instagram Reels, **Swipe up on screen** and **Swipe down on screen** go to the next or previous video. To use one-finger swipes for them in such an app, assign them under **Gestures** > **Gestures in apps**; see [](#gestures-in-apps).

The swipe goes half the width or height of the screen, a third after a hold, fast enough for apps to take it as a fling, and stops 5 mm from the edges of the screen. In those video apps, **Swipe up on item** and **Swipe down on item** change the video only with focus on an item of the video, such as its description, not on a tab of the app's tab bars. For the commands on item, SandFly says "No item has focus" when no item has focus, and "Not available" when the item is at the edge of the screen in the direction of the swipe. All of these commands need Android 11 or later.

#### Speech while you touch the screen {#touch-speech}

By default, touching the screen stops speech. To keep speech going until touch focuses an item, turn off **Speech** > **Stopping speech** > **Stop speech when touching the screen**. With the setting off, a gesture that runs a command still stops speech, except commands that adjust speech or audio, such as volume, speech rate, pitch, pause or resume, and selecting or adjusting a reading control that changes speech or audio. A double-tap stops speech as the second tap touches the screen, before the double-tap ends; a double-tap and hold also stops speech then. When a triple-tap runs a command that adjusts speech or audio, a double-tap stops speech only when it ends. With **Touch** > **Single-tap to activate** on and a **Focus delay** shorter than 0.1 seconds, only a double-tap after a swipe stops speech this way. Stopping speech at the second tap needs Android 13 or later and **Developer settings** > **Handle gestures in SandFly**. See [](#speech).

### Lock touch {#touch-lock}

While touch is locked, touches and gestures on the screen do nothing, and nothing reaches the app. Keys, volume key commands, fingerprint gestures, back tap and shake still work. Commands that touch the screen, such as **Activate with a tap**, **Hold a touch on the focused item**, the swipe on item and swipe on screen commands and touches in macros, still reach the app. Touch lock needs Android 13 or later and **Developer settings** > **Handle gestures in SandFly**.

To lock or unlock touch, use the **Lock or unlock touch** command. SandFly says "Touch locked" or "Touch unlocked". Assign the command to a volume key press, a keyboard shortcut or a back tap, so that you can unlock touch without the screen; see [](#buttons) and [](#gestures-back-tap). Pressing both volume keys together always unlocks touch. To lock touch with both volume keys too, assign **Lock or unlock touch** to **Volume up and down together** in **Volume keys**; see [](#buttons-commands).

**Touch** > **Lock touch automatically** locks touch without the command:

- **Never**: the default.
- **When the screen turns on**: each time the screen turns on. Unlock with the command or both volume keys.
- **On the lock screen**: until you unlock the phone.
- **While the proximity sensor is covered**: while the screen is on and something covers the proximity sensor, such as an ear or a pocket.
- **While the proximity sensor is covered during a call**: while the screen is on and something covers the proximity sensor during a call that is answered, dialing or on hold. A ringing call doesn't lock touch. SandFly uses the proximity sensor only during calls. It needs the Phone permission.

SandFly speaks nothing when touch locks automatically.

**Touch** > **Touches while touch is locked** sets what a touch on the locked screen gives: **Nothing**, the default, **Sound** or **Vibration**.

Scripts can also lock touch for up to 10 seconds; see [](#scripts).

### Tap to move focus {#touch-tap-to-move-focus}

While tap to move focus is on, a one-finger tap anywhere on the screen runs the command of a one-finger swipe right, such as **Next item**. After a swipe left, taps run the command of a swipe left, such as **Previous item**, until the next swipe right. A tap moves focus once the time for a second tap has passed, so a double-tap still runs the double-tap command. A finger held on the screen or moved over it still focuses the items under it. Taps on the keyboard type or focus keys as usual.

To turn tap to move focus on or off, use the **Turn tap to move focus on or off** command, in the **SandFly** category. It has no gesture by default. SandFly says "Tap to move focus on" or "Tap to move focus off". **Single-tap to activate** and **Tap to activate** don't apply while it is on. It is off each time SandFly starts. It needs Android 13 or later and **Developer settings** > **Handle gestures in SandFly**.

### Turn explore by touch off {#touch-explore-by-touch-off}

The **Turn explore by touch on or off** command, in the **SandFly** category, turns explore by touch off without a confirmation dialog, and on again. While it is off, SandFly keeps speaking, touches go to the apps as with no screen reader on, and touch gestures do nothing. Keys, volume key commands, fingerprint gestures, back tap and shake still work, so assign the command to a volume key press or a keyboard shortcut to turn explore by touch on again; see [](#buttons). Explore by touch is on again when SandFly turns off and on. The **Explore by touch** setting in **Developer settings** doesn't change. The command isn't on watches or TVs.

### Direct touch {#touch-direct-touch}

Some apps, such as audio games, need touches as they are made, but explore by touch takes the taps and swipes first. With direct touch, SandFly passes touches straight to the apps you choose, while SandFly stays on and keeps speaking. Direct touch needs Android 11 or later and isn't on watches or TVs.

#### Turn on direct touch for an app {#touch-direct-touch-apps}

1. Go to **Touch** > **Direct touch**.
2. Under **Apps**, turn on each app that gets direct touch.

When an app you chose comes to the front, SandFly says "Direct touch on", and when touch returns to SandFly, "Direct touch off".

The **Direct touch** screen has:

- **Direct touch**: turns the feature on or off for all apps. On by default.
- **Speak when direct touch changes**: on by default.
- **Vibrate when direct touch changes**: off by default.
- **Back up settings** and **Restore settings**: save the direct touch settings to a file and load them, such as on another device.
- **Apps**: the apps and on-screen keyboards, each with a check box.

**Search apps**, at the top of the screen, lists the apps whose names, or a later word in them, start with the text you type, each with its check box and actions, in place of the screen's list.

The **Turn direct touch on or off for this app** command adds the app in front to the list or removes it, and turns on **Direct touch** when it turns an app on. Assign it to a volume key press, so that a sighted helper can use an app that doesn't work with SandFly while SandFly keeps speaking, and you can turn direct touch off without touching the screen. With SandFly or the notification shade in front, SandFly says "No app for direct touch".

To turn direct touch off and on again without leaving the app, add the **Direct touch** tile to quick settings.

#### When SandFly takes touch back {#touch-direct-touch-return}

Touch returns to SandFly when a dialog opens, another app opens on top, the notification shade or quick settings cover half of the screen or more, a text field is focused, or the screen turns off. Touch goes back to the app when they're gone. The on-screen keyboard always stays with SandFly, so you can explore it while the rest of the screen has direct touch.

#### Direct typing {#touch-direct-typing}

For an app that draws its own keyboard, turn on direct typing: in the **Apps** list, open the actions of the app and choose **Turn on direct typing**. The keyboard area then gets direct touch too, and the app in the list shows "Direct typing on". **Turn off direct typing** turns it off.

#### Keyboards that speak {#touch-direct-touch-keyboards}

A keyboard that speaks by itself, such as a braille keyboard app, needs touches in every app. Turn it on in the **Apps** list. While it shows, touches on it go straight to it in any app, and the rest of the screen stays with SandFly. A keyboard that draws its keys in an accessibility overlay and has an accessibility service of its own turned on keeps the touch area it sets, without being in the list.

#### Apps that choose where they get direct touch {#touch-direct-touch-areas}

An app can declare that it needs direct touch. SandFly turns on such an app the first time it comes to the front; you can turn it off in the **Apps** list. An app can also take direct touch only on parts of its screen, such as a game board, while explore by touch works on the rest, and can stop direct touch for itself. These apps work only while they are turned on in the **Apps** list. For developers, the interface is described in [](#api-direct-touch).

### Screen grid {#touch-screen-grid}

Some apps, such as games, draw their controls in a way that SandFly can't read, so touch exploration finds nothing on their screens. The screen grid divides the screen into cells that you can explore and tap, and saves named points for each screen of an app. It needs Android 11 or later and isn't on watches or TVs.

#### Use the screen grid {#touch-screen-grid-use}

1. Assign the **Screen grid** command, in the **Activation** category, to a gesture, a keyboard shortcut or a volume key press. It has none by default. See [](#commands-assign).
2. Open the app and run **Screen grid**. SandFly says "Screen grid" and moves focus to the first cell.

- Each cell reads as its row and column, such as "Row 3, column 2", followed by the names of the saved points in it. Explore by touch, or swipe to move cell by cell, left to right and top to bottom.
- Double-tap a cell to close the grid and tap the screen at the centre of the cell, so that you can explore what the app shows next.
- To save a cell as a point of the screen, focus the cell, open the SandFly menu and choose **Name this point**. Enter a name and choose **OK**. SandFly saves the centre of the cell for the screen of the app under the grid. When the centre of the cell is already a point of the screen, its name is filled in and the new name replaces it. **Name this point** is in the SandFly menu only on a cell of the grid. It is also a command in the **Activation** category.
- To close the grid, use the **Back** gesture, press Back or Escape, or run **Screen grid** again. SandFly says "Screen grid closed".

The grid covers the whole screen, including the status bar and the navigation bar. It draws only thin, translucent lines between the cells, so the app stays visible under it and a sighted person can tell you which cell a control is in. The rows, columns and point names are spoken, not shown. The grid closes when another app comes to the front, the screen turns off, a call starts, or SandFly pauses or turns off.

When the on-screen keyboard is shown, **Screen grid** hides it before the grid opens, and **Saved points** hides it before the tap, as Back does. An app can move its controls while the keyboard is shown, so points are saved and tapped with the keyboard hidden. A keyboard window lower than a sixth of the screen, such as a toolbar shown with a hardware keyboard, stays.

#### Tap a saved point {#touch-screen-grid-tap-point}

The **Saved points** command, in the **Activation** category, opens a menu of the saved points of the screen in front. Choose a point to tap the screen there; SandFly says "Tapped" and the name of the point, such as "Tapped Play". While the grid is open, the menu has the points of the screen under the grid, and choosing a point closes the grid before the tap. When the app has no points, SandFly says "No saved points in this app"; when the screen has none, "No saved points".

Each screen of an app, such as its main screen and a chat screen, has its own points. A point saved where SandFly doesn't know the screen, such as an app that was open before SandFly started, is shown on every screen of the app, except where a point of the screen is at the same place. An app that shows all of its screens in one window, such as many games, has one set of points.

A point is kept as a part of the width and the height of the screen, so it is at the same place of the screen after the screen turns or the phone unfolds. An app that places its controls differently on a screen of another shape needs points of its own for that shape.

To tap a point from a macro, add a **Tap at position** step with the position shown for the point in **Saved points**. See [](#macros-steps).

#### Screen grid settings {#touch-screen-grid-settings}

Go to **Screen grid** in SandFly settings:

- **Columns**: 2 to 10. 4 by default.
- **Rows**: 2 to 20. 8 by default.
- **Saved points**: the saved points of each app. See [](#touch-screen-grid-saved-points).

#### Manage saved points {#touch-screen-grid-saved-points}

**Screen grid** > **Saved points** lists the saved points under the name of each app: first the points of every screen, then those of each screen. Each point shows its name, the name of its screen, and its position on this screen in pixels, such as "Main, Tap at 540, 1200". Double-tap a point and choose **Rename** or **Delete**. Both are also in the **Actions** of each point.

Each app keeps up to 100 points, of all its screens together, and points are kept for up to 200 apps; the app that got a point longest ago is removed first. Saved points are included in settings backups, and settings profiles don't change them.

### Fix stuck touch exploration {#touch-stuck}

On some phones, after a touch with several fingers, Android can stop touch exploration for every screen reader until the phone restarts. Swipes and taps still work, but moving a finger over the screen reads nothing.

**Touch** > **Fix stuck touch exploration**, on by default, detects this from exploring touches that find no item. To fix it, SandFly needs the DUMP permission:

- With Shizuku running, SandFly grants the permission when it starts, and when you turn the setting on; the first time, Shizuku shows a request to allow SandFly. See [](#updates).
- Without Shizuku, grant it once with adb. While the permission is missing, the setting shows the command, and its **Copy command** action copies it:

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
```

With the permission, SandFly says "Fixing touch exploration", ends the touches that Android left down, and says "Touch exploration fixed". A touch during the fix goes straight to the app. This works on phones that list these touches in `dumpsys input`, such as Samsung phones.

Without the permission, or on other phones, SandFly can only say that touch exploration may be stuck, and you need to restart the phone. Exploring an area with nothing to read, such as a game, also finds no item, so the warning can be wrong, at most once every 10 minutes.

When the screen turns off during a touch, Android can keep the lifted fingers as down, and then only touch exploration works: gestures and double-taps do nothing. SandFly detects this when the screen turns off during a touch, or when two touches in a row end in touch exploration, and turns explore by touch off and on again. A touch that ends because the next finger goes down, as in fast typing, doesn't count. This doesn't depend on **Fix stuck touch exploration** or the DUMP permission.

### Reset all delay settings {#touch-reset-delays}

**Touch** > **Reset all delay settings** sets these settings back to their defaults, after the **Reset delay settings?** dialog:

- **Touch** > **Single-tap to activate** and **Focus delay**.
- **Display** > **Turn off animations**.
- **Typing** > **Typing method**, **Touch and hold delay when typing**, **Typing focus delay** and **Announce keyboard keys faster**.
- **Navigation** > **Speak items before they scroll into view**.
- Whether the **Focus delay** and **Typing focus delay** reading controls are shown.

See [](#typing) for the typing settings.
