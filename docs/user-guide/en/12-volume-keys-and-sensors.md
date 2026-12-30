## Volume keys and sensors {#buttons}

**Volume keys** in SandFly settings sets what the volume keys do while SandFly is on: adjust sliders, move the cursor, move through text, run commands, and the feedback for volume changes. The last section of this chapter lists the features that use the sensors of the phone.

### Volume keys and speech volume {#buttons-speech-volume}

To change the speech volume from any screen, hold one finger on the screen and press volume up or volume down. Holding the key instead can run a command; see [](#buttons-commands). The volume keys also change the speech volume during continuous reading. Speech volume and the other volume settings are described in [](#sound).

Pressing both volume keys together unlocks touch while touch is locked; see [](#touch-lock). Otherwise it runs the command of **Volume up and down together**, if it has one; see [](#buttons-commands). Holding both keys for the accessibility shortcut of Android runs no SandFly command.

### Adjust sliders and move the cursor {#buttons-sliders-cursor}

- **Volume keys adjust sliders**: when a slider has focus, volume up and volume down change its value instead of the volume, and SandFly speaks the new value. Hold a key to keep changing the value. Off by default.
- **Volume keys move the cursor**: when a text field has focus, volume up moves the cursor back a character and volume down moves it on, and SandFly speaks the character. Off by default.
- **Volume keys move through text**: while the reading control is **Characters**, **Words**, **Lines**, **Sentences** or **Paragraphs**, volume up moves to the previous character, word, line, sentence or paragraph and volume down to the next, as swiping up and down does with that reading control. In a text field, this moves the cursor. The same applies while you move through the text of an item by the navigation setting, such as with **Next by navigation setting** on a keyboard. With any other reading control, the volume keys change the volume. Off by default.

When a slider has focus, **Volume keys adjust sliders** comes first; in a text field, **Volume keys move through text** comes before **Volume keys move the cursor**.

When a key also has a command for one of its presses (see [](#buttons-commands)), its presses run their commands, and a press that runs no command adjusts the slider, moves through text or moves the cursor once it ends, in place of changing the volume.

When focus is on anything else, or the screen is off, the volume keys change the volume as usual. With a finger on the screen or during continuous reading, they still change the speech volume.

### Run commands with the volume keys {#buttons-commands}

Each volume key can run a command for a double press, a triple press, a long press and a long press with a finger on the screen: **Volume up double press**, **Volume up triple press**, **Volume up long press**, **Volume down double press**, **Volume down triple press**, **Volume down long press**, **Volume up long press while touching the screen** and **Volume down long press while touching the screen**. All are unassigned by default.

To assign a command to a press:

1. Go to **Volume keys**.
2. Choose the press, such as **Volume down double press**.
3. Choose a command from the list, which is the same as for gestures. See [](#commands).

A key with no command for any press changes the volume at once, as usual. When a key has a double or triple press command, a single press changes the volume 0.3 seconds after you release the key, once no further press follows. When a key has a long press command, holding it runs the command instead of changing the volume repeatedly.

**Volume key long press duration** sets how long you hold a key for its long press: **System default**, or from 0.3 to 1 second.

**Volume up long press while touching the screen** and **Volume down long press while touching the screen** run their commands when you hold one finger on the screen and hold the volume key, such as **Increase speech rate** and **Decrease speech rate**. The command runs once for each long press. A shorter press changes the speech volume, as with a finger on the screen. After the command, lifting the finger activates nothing and types nothing. During a call, they run only with **Volume key commands during calls** on.

**Volume up and down together** runs its command, such as **Lock or unlock touch**, when you press both volume keys within a quarter of a second of each other and release one of them within a second. Unassigned by default. While touch is locked, both keys unlock touch instead. Holding both keys longer, such as for the accessibility shortcut of Android, runs nothing. The first key's press goes where it would go alone: with no command for that key, it changes the volume one step. It runs only while the screen is on or the lock screen shows on an always-on display, and not while SandFly is paused, during a call, during continuous reading, or with a finger on the screen.

The presses don't run commands, and the keys change the volume as usual, in these cases:

- While the screen is off, unless the lock screen shows on an always-on display, or **Volume key shortcuts with the screen off** is on. See [](#buttons-screen-off).
- During a phone call, or while an app plays call audio, unless **Volume key commands during calls** is on.
- While a voice assistant such as Gemini speaks on the assistant volume, which only Android can change.
- While a finger is on the screen, except for the long presses while touching the screen, or during continuous reading.
- While the Shortcut Menu app is shown, or an app checked in **Ignore volume keys in apps**. See [](#buttons-ignored-apps).

**Volume key commands during calls**: during a phone call, or while an app such as WhatsApp or Telegram plays call audio, double, triple and long presses run their commands. Single presses, and a press that makes up no command, change the call volume, 0.3 seconds after you release the key when it has a double or triple press command. **Volume up press** and **Volume down press** don't run during calls. A key with no double, triple or long press command changes the call volume at once. Off by default. While the screen is off during a call, such as with the phone at your ear, the keys change the volume as usual.

On most phones, while a phone call rings, Android uses each volume key press to silence the ringer, and the press doesn't reach SandFly. To answer a phone call, assign **Answer call** to a gesture; see [](#commands-assign). On phones where the presses reach SandFly, only a volume key with the **Answer call**, **End call** or **Say caller** command assigned to one of its presses runs commands while a phone call rings.

#### Commands while the screen is locked {#buttons-commands-locked}

The category **When the screen is locked** on the **Volume keys** screen has a second set of presses: **Volume up press**, **Volume up double press**, **Volume up triple press**, **Volume up long press**, the same for volume down, and **Volume up and down together**. While the lock screen shows, a press with a command there runs that command; a press that is unassigned there runs its command from the presses above. The first press of a key decides which set applies, until its presses end. All are unassigned by default, so the volume keys work the same locked and unlocked until you assign one. **Volume up press** and **Volume down press** appear only with **SandFly handles every volume key press** on. With **Volume key shortcuts with the screen off** on, presses with the display off use this set too, except **Volume up and down together**, which doesn't run with the display off. While touch is locked, both volume keys unlock touch instead of running **Volume up and down together**. The cases above, in which presses run no commands, apply to this set as well.

### Keep volume key presses from Android {#buttons-take-all}

- **SandFly handles every volume key press**: while the screen is on, every volume key press goes to SandFly. Presses with a command run it, and other presses, including holding a key, change no volume. While this setting is on, **Volume up press** and **Volume down press** appear, and run a command for a single press. Off by default.
- **Hide volume panel**: while the screen is on, presses with no command change the volume without showing the volume panel of Android. Off by default. With both settings on, presses with no command change no volume.

Both settings leave the keys to Android while the screen is off, during a phone call or while an app plays call audio, while a voice assistant speaks on the assistant volume, while a call rings, while SandFly is paused, and when both volume keys are held. Slider adjustment, cursor movement and speech volume with a finger on the screen still work.

### Ignore volume keys in apps {#buttons-ignored-apps}

**Ignore volume keys in apps** lists the apps, each with a check box. While a checked app is in front, SandFly leaves every volume key press and release to Android. The presses run no commands, don't change the speech volume, even with a finger on the screen, and don't adjust sliders, move through text or move the cursor. **SandFly handles every volume key press** and **Hide volume panel** don't apply. Use it for apps that use the volume keys themselves, such as another screen reader. Pressing both volume keys still unlocks touch while touch is locked (see [](#touch-lock)), and **Volume key press to resume** still resumes SandFly while it is paused (see [](#pause-resume)). No apps are checked by default.

### Volume key shortcuts with the screen off {#buttons-screen-off}

With **Volume key shortcuts with the screen off** on, the volume key presses that have commands run them while the display is off, with the commands of **When the screen is locked** where those are assigned; see [](#buttons-commands-locked). Presses without a command change the volume. The setting needs Shizuku, and isn't shown when SandFly uses root instead of Shizuku or on watches; see [](#updates-shizuku). The first time you turn it on, Shizuku shows a request to allow SandFly. It's off by default.

### Mute key {#buttons-mute-key}

On phones with a mute key, such as the Zinwa Q25, **Volume keys** has two more settings:

- **Hold mute key to dictate in text fields**: when a text field has input focus, a keyboard is shown or connected, and no call is active, holding the mute key runs **Dictate**: recording starts when you press the key, and stops when you release it, and SandFly types the text. Pressing the key during a dictation into a text field stops that dictation. On by default. See [](#typing-dictate).
- **Mute key press**: the command that a press of the mute key runs everywhere else. The list is the same as for gestures. Unassigned by default.

When neither setting takes a press, it goes to the keymap, where the mute key can be a keyboard shortcut of its own in the keyboard phone keymaps and in custom keymaps (see [](#keyboards-keymaps)), and then to Android.

### Speech volume while SandFly speaks {#buttons-samsung}

Outside continuous reading, and with no finger on the screen, the volume keys change the same volume while SandFly speaks as when it is silent, such as the media volume.

To have them change the speech volume while SandFly speaks, turn on **Volume keys change speech volume while speaking**. Presses that follow each other within a second change the same volume. Off by default.

Samsung phones, and some other phones, change the speech volume when you press a volume key while SandFly speaks, and for a second after. SandFly keeps these presses from Android and changes the media volume instead, or the ring volume where One UI uses it. With the setting on, it does this only after speech ends. While an app plays media and SandFly has notification access, or while a voice assistant speaks on the assistant volume, the presses go to Android and change that app's volume. In a camera app, the presses go to the app, which takes a photo or starts recording with them. A volume key press that has a command in **Volume keys** still runs the command in every app.

### Volume change feedback {#buttons-feedback}

**Volume change feedback** sets what SandFly plays when a volume changes:

- **Off**.
- **Tone**: a short tone on each volume step, at the volume being changed.
- **Speech**: the new level and the volume that changed, such as "60 percent, Music volume", after the last step. This is the default. When the same volume changes again within 3 seconds, only the level is said, such as "50 percent". The name is said again for another volume or after a pause.
- **Tone and speech**.

With a tone, **Silence tone during media playback** turns off the tone while an app plays media. With speech, **Silence speech during media playback** turns off the announcement while an app plays media, and **Interrupt speech to announce the volume** stops the speech that is playing to announce the volume. The two media switches are off by default, and **Interrupt speech to announce the volume** is on.

With speech, **Speak volume changes while the screen is locked** announces the volume while the lock screen shows. When it's off, volume changes on the lock screen aren't announced; the tone still plays if chosen. On by default.

With speech, **Change speech volume silently while speaking** leaves out the announcement when the volume keys change the speech volume while SandFly speaks or has speech queued, so speech continues at the new volume. Presses that follow each other within a second count as one series, which stays silent after speech ends. The tone still plays if chosen. Presses while a finger is on the screen, presses while SandFly is silent, and changes from the volume panel or apps are announced. Outside continuous reading, the keys change the speech volume while SandFly speaks only with **Volume keys change speech volume while speaking** on. Off by default.

Volume changes that SandFly makes, such as with a volume command, get no feedback. Volume changes that other apps make do. During a phone call, and while a call rings, there's no tone and no announcement. There's no tone during an app call or while SandFly is paused.

### Sensors {#buttons-sensors}

These features use the sensors of the phone. Each is set on the screen named here.

- **Back tap**: two, three or four taps on the back of the phone run commands. **Gestures** > **Back tap**; see [](#gestures-back-tap).
- **Shake**: shaking the phone runs a command. **Gestures** > **Shake**; see [](#gestures-shake).
- **Cover proximity sensor to stop speech**: covering the proximity sensor stops speech. Off by default. **Speech** > **Cover proximity sensor to stop speech**; see [](#speech-stop).
- **Lock touch automatically** > **While the proximity sensor is covered**: touch is locked while something covers the proximity sensor. **While the proximity sensor is covered during a call** does the same only during calls. See [](#touch-lock).
- **Shake to stop** and **Wave to stop**: shaking the phone, or moving a hand over the proximity sensor, stops the reading of a notification. **Notifications** > **Stop reading**; see [](#notifications-stop).
- **Speaker when away from your ear**: a call moves to the speaker when you take the phone away from your ear, and back to the earpiece when you hold it up. **Audio output** > **Speaker when away from your ear**. It needs Android 12 or later. See [](#sound-calls).
