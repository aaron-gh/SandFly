## Sound, vibration and audio output {#sound}

SandFly plays a sound and a vibration for actions and events, such as moving focus, activating an item, scrolling and opening a window. **Sound and vibration** in SandFly settings turns sounds and vibrations on and off, sets their volume and strength, and holds sound themes and control sounds. **Audio output** sets where speech and sounds play, at which volume, and what happens to other audio and to calls while SandFly is on.

For the speech engine, voices, speech rate, speech volume and voice effects, see [](#speech). For the volume keys and **Volume change feedback**, see [](#buttons).

### Turn sounds on or off {#sound-feedback}

The **Sounds** group of **Sound and vibration** has these settings:

- **Sound feedback**: plays the SandFly sounds. On by default. With it off, vibrations still play.
- **Sound feedback volume**: the volume of the sounds, from 5 to 100 percent in steps of 5. The default is 50 percent. Activate the slider to enter an exact percentage.
- **Sound themes**: opens the installed sound themes, control sounds and 3D audio. See [](#sound-themes).
- **Dialog and pop-up sounds replace Window change**: when the sound theme plays **Dialog opened**, **Pop-up opened** or **Pop-up closed** for a new window, the **Window change** sound doesn't play for it. The **Window change** vibration still plays. Off by default. See [](#sound-themes-event-sounds).

The **Turn sound feedback (earcons) on or off** command, in the **Speech** group of commands, turns **Sound feedback** on or off. It has a default keyboard shortcut. See [](#appendix-keyboard-shortcuts).

To turn off a single sound and keep the rest, see [](#sound-individual).

### Change vibration {#sound-vibration}

The **Vibration** group of **Sound and vibration** has these settings. On devices without a vibrator, the group isn't shown.

- **Vibration feedback**: plays the SandFly vibrations. On by default. With it off, sounds still play.
- **Vibration strength**: how strong vibrations are, from 1 to 200 percent. The default is 100 percent. Activate the slider to enter an exact percentage. The setting is shown only on devices whose vibrator can vary its strength.
- **Vibration type**: how vibrations are played. The list shows only the types the vibrator can play, and the setting is hidden when only one type is available. Until you choose a type, SandFly uses the first one in the list.
  - **Haptic effects**: composed effects such as clicks and ticks, on Android 11 and later with a vibrator that supports them.
  - **Pulses**: vibrations of varying strength, on vibrators that can vary their strength.
  - **On and off**: the vibrator turns on and off at full strength. Every vibrator can play this type.
  - **Heavy click**: every vibration plays as the predefined Android heavy click, in place of its pattern. Vibrations that are off stay off. **Vibration strength** doesn't apply. On Android 10 and later.

If vibrations feel weak with **Haptic effects**, choose **Pulses** and raise **Vibration strength**.

SandFly vibrations play as accessibility vibrations, so the touch feedback vibration intensity in Android settings also changes their strength.

The **Vibration feedback** command, in the **Speech** group of commands, turns **Vibration feedback** on or off. See [](#commands).

### Sounds and vibrations {#sound-events}

Every sound has a vibration of its own, which plays with the sound and also plays with **Sound feedback** off. You can turn off all sounds and still tell actions apart by vibration. A few vibrations, such as the announcement vibration and the braille keyboard vibrations, play without a sound.

The sounds, by the names shown in **Individual sounds and vibrations** and in the sound list of a theme:

| Sound | Plays for |
| --- | --- |
| **Focus on an item** | Focus moves to an item. |
| **Focus on an actionable item** | Focus moves to an item that you can activate. |
| **Actions available** | Focus moves to an item with actions of its app, such as Reply on a chat message. See [](#sound-actions-available). |
| **Touching an empty area** | Your finger touches a part of the screen with no item. |
| **Click** | An item is activated. Keys of on-screen keyboards play no click sound or vibration. |
| **Long press** | An item is touched and held. |
| **Drag started**, **Dragged item dropped** and **Drag cancelled** | An app starts, drops or cancels a drag, with **Verbosity** > **Announce drag and drop** set to **Play sound** or **Play sound and speak**. Only apps that use Android's drag and drop report it, on Android 12L and later. No built-in vibration. |
| **Scroll** | A list scrolls. |
| **Progress changed** | A progress bar that SandFly follows, such as the focused one, moves on. Its pitch rises with the progress. It plays at most every 250 ms. No built-in vibration. |
| **Entering a list** and **Leaving a list** | Focus moves into or out of a list. |
| **Action done or end reached** | An action completes, or focus reaches the end of a list. |
| **Window change** | A new window or screen opens. |
| **Next reading control** and **Previous reading control** | Another reading control is selected. |
| **Edge gesture bottom**, **Edge gesture middle** and **Edge gesture top** | The stages of an edge gesture. Not on watches. |
| **Insertion point moved** | Moving by character, word, line or paragraph moves the cursor in a text field that you edit. |
| **Column wrap** and **Column wrap back** | A swipe moves focus to an item on a row below or above. |
| **Wrap around** | A swipe goes past the last item to the first, or past the first item to the last. See [](#reading-wrap). |
| **Agent task started**, **Agent task complete**, **Agent question**, **Agent stopped at a sensitive action** and **Agent task failed** | The SandFly Pro agent. Only in builds with SandFly Pro. See [](#pro). |
| **Spelling error** | A misspelled word. |
| **Link** | A link in text. |
| **Formatted text** | Formatted text, such as bold. |
| **Password field** | Focus moves to a password field. It plays with the focus sound. No built-in vibration. |
| **Required field** | Focus moves to a field that the app marks as required, on Android 16 and later. It plays with the focus sound. No built-in vibration. |
| **Emoji** | After an emoji, with **Verbosity** > **After emoji names** set to **Play a sound**. No built-in vibration; a sound theme can give it one. See [](#verbosity-emoji). |
| **Screen off** and **Screen on** | The screen turns off or on, in every ringer mode. **Screen off** plays with **Verbosity** > **Screen on and off** > **Screen off** set to **Play sound** or **Play sound and speak**. **Screen on** plays when the screen turns on, before the phone is unlocked. Not on watches. See [](#verbosity-screen-on-off). |
| **Unlock** | The phone is unlocked, with **Verbosity** > **Screen on and off** > **Device unlocked** set to **Play sound** or **Play sound and speak**. No built-in sound or vibration; a sound theme can give it both. Not on watches. |
| **Screen hidden** and **Screen shown** | The screen is hidden, or shown again. See [](#display). |
| **Loading** | A description or other result is loading. |
| **On-device AI model loading** | The on-device AI model is loading. |
| **Browse mode on** and **Browse mode off** | Browse mode turns on or off, with **Verbosity** > **Announce browse mode on or off** set to **Play sound** or **Play sound and speak**. See [](#web). |
| **Keyboard opened** and **Keyboard closed** | An on-screen keyboard opens or closes, with **Verbosity** > **Announce keyboard shown or hidden** set to **Play sound** or **Play sound and speak**. |
| **SandFly notification** | SandFly posts a notification on a notification channel without a sound. |
| **Notification dismissed** and **All notifications cleared** | You dismiss a notification, or all of them with **Clear all** in the notification shade. Needs notification access for SandFly. Notifications that their app or a tap removes play nothing. No built-in vibration. |
| **Full charge** | The battery is fully charged, with **Verbosity** > **Announce full charge** set to **Play sound** or **Play sound and speak**. See [](#verbosity-announcements). |
| **Charging started** and **Charging stopped** | A charger is connected or disconnected, with **Verbosity** > **Announce charging started or stopped** set to **Play sound** or **Play sound and speak**. No built-in vibration. See [](#verbosity-announcements). |
| **Battery low** | The battery level falls to the low battery warning of the phone. No built-in vibration. |
| **Quick Tasks ended** | Quick Tasks end because no Quick Tasks gesture was made in time. It plays with the click vibration. See [](#gestures-quick-tasks). |
| **Circle menu** | The items of the circle menu, eight notes. |
| **Braille display connected**, **Braille display disconnected**, **Braille command failed**, **Braille auto scroll on**, **Braille auto scroll off** and **Braille keyboard calibrated** | Braille displays and the braille keyboard. See [](#braille). |
| **Control sound: button** to **Control sound: tree item** | Control sounds, one for each kind of control. See [](#sound-control-sounds). |

#### Navigation sounds {#sound-navigation-sounds}

SandFly plays no sound when a gesture starts or ends. These sounds give feedback during navigation instead:

- **Next reading control** and **Previous reading control** play when you select another reading control with a gesture, the circle menu, a keyboard shortcut or the braille keyboard.
- The edge gesture sounds play when a finger touches an edge where an edge gesture starts (**Edge gesture bottom**, a low tick), when the gesture reaches its first stage (**Edge gesture middle**), and when it reaches its second stage (**Edge gesture top**). Sliding back plays the sound of the stage the finger returns to. Lifting the finger plays nothing. For edge gestures, see [](#gestures).
- **Column wrap** plays when a swipe forward moves focus to an item on a row below the focused item, and **Column wrap back** when a swipe back moves focus to an item on a row above. Each list item is a row of its own. Items side by side, such as icons on a home screen or cells of a table, share a row. The sound plays with the focus sound, and its vibration replaces the focus vibration. It doesn't play when focus moves to another window.
- **Wrap around** plays when a swipe, or a move by heading, link or control, goes past the last item to the first or past the first item to the last, with **Navigation** > **Wrap around** on. It plays with the focus sound in place of **Column wrap**, and its vibration replaces the focus vibration. It doesn't play when a web page wraps by itself.

#### Actions available sound {#sound-actions-available}

The **Actions available** sound plays for an item with actions of its app beyond the standard ones, such as Reply and Forward on a chat message in a messaging app. Activating, long pressing, scrolling, expanding and other standard actions don't count, so an ordinary button plays no **Actions available** sound. Keys of on-screen keyboards don't count either. The actions are in the **Actions** reading control and in the SandFly menu.

The sound has no built-in vibration; a sound theme can give it one.

**Verbosity** > **Actions available** sets when it plays:

- **Play sound on focus**: after the focus sound. The default. A vibration that the theme gives it plays in place of the focus vibration.
- **Play sound after speech**: once the description of the item has been spoken to the end. If you move on before then, it doesn't play. While speech is off or muted by a script, it plays after the focus sound.
- **Speak**: SandFly says "Actions available" after the item, and the sound doesn't play. See [](#verbosity-items).
- **Off**: neither.

#### Ticks while scrolling {#sound-scroll-ticks}

While you scroll a list with two fingers, SandFly plays a light tick for each item that scrolls past, so a slow drag ticks slowly and a fast drag ticks quickly. In lists that don't report their items, a tick plays for every 48 dp of scrolling. The first tick plays as soon as the drag reaches the app. The scroll sound plays with the ticks, at most every 250 ms, and its pitch rises from the top of the list to the bottom. Scrolls that SandFly makes itself play the scroll sound only.

While media plays, scrolls that no finger makes play no scroll sound. While an app plays other audio, such as a voice message, or records from the microphone outside a call, scrolls that the app makes by itself play no scroll sound; scrolls of SandFly commands still play it. While a button that started a recording is held down with a double tap and hold, scrolls play no sound.

### Turn off individual sounds and vibrations {#sound-individual}

**Sound and vibration** > **Individual sounds and vibrations** has a switch for each sound, under **Sounds**, and for each vibration, under **Vibrations**. All switches are on by default. Turning off a sound keeps its vibration, and turning off a vibration keeps its sound. **Sound feedback** and **Vibration feedback** still turn off all sounds or all vibrations at once.

To play a sound or vibration before you change its switch:

1. Move focus to the switch.
2. Open the actions menu.
3. Choose **Preview**.

Changing a switch plays nothing.

The **Vibrations** list also has switches for vibrations without a sound: **Announcement**, **Edge gesture slide back**, and the braille keyboard vibrations, such as **Braille keyboard: typing a character** and **Braille keyboard: nothing to delete**. The switch of a vibration also turns off the vibration that a sound theme puts in its place.

### Sound themes {#sound-themes}

A sound theme is a set of sounds and vibrations that replace the built-in ones. Each theme also has its own **Control sounds and vibrations**, **3D audio** and **Still say the kind of control** settings. The built-in sounds are the **SandFly** theme, which can't be removed.

**Sound and vibration** > **Sound themes** has these parts:

- **Create new theme**: makes a new theme. See [](#sound-themes-create).
- **Installed themes**: each installed theme. The theme in use shows "In use" in its summary. Choose a theme to open its settings. See [](#sound-themes-manage).
- **Install a theme**: **From a file**, **From a link**, **SandFly directory** and **From a source**. See [](#sound-themes-install).
- **Updates**: **Update sound themes automatically**, **Check for updates**, and the updates that wait. See [](#sound-themes-updates).

#### Install a sound theme {#sound-themes-install}

A theme file is a ZIP file. To install one, use one of these:

- **From a file**: choose a theme file with the system file picker.
- **From a link**: enter or paste a link to a theme file, or to a GitHub repository with a theme in it, and choose **Install**. Links must start with `https`.
- **SandFly directory**: themes that SandFly users uploaded. Select a theme, then **Install**, **Reviews** (see [](#scripts-directory-reviews)), or **Report** to send a reason to SandFly's developer. **Search** finds themes by name, author or uploader. **Category**, **Sort by**, signing in, uploads, categories of uploads, **Your uploads** and **Review notifications** work as for scripts; see [](#scripts-directory).
- **From a source**: a list of repositories on GitHub, GitLab, Codeberg, Gitea or Bitbucket. Choose **Add source** and enter the address of a repository, such as `github.com/owner/repository`. Choose a source to list its theme files, and choose a theme file to install it. The list starts with the SandFly themes repository. **Remove source** removes a source from the list; themes installed from it stay installed.
- Open a theme file with SandFly from a file manager or the downloads of a browser, or share a theme file or a link with SandFly from another app, and choose **Install sound theme**.

Before installing, SandFly shows the author, the description, the number of sounds and vibrations, the license and any files it left out. Choose **Install and use** to install the theme and use it, or **Install** to install it and keep the theme in use. A theme with the same name as an installed theme replaces it.

Note: Watches have no file picker. On a watch, install themes from a link. **SandFly directory**, **From a source** and updates are available on phones only.

#### Choose and manage themes {#sound-themes-manage}

1. Go to **Sound and vibration** > **Sound themes**.
2. Under **Installed themes**, choose a theme. Its settings open:
   - **Use this theme**: switches to the theme, with its own control sound settings. Not shown for the theme in use.
   - **Control sounds and vibrations**, **3D audio** and **Still say the kind of control**: the control sound settings of the theme. See [](#sound-control-sounds).
   - **Sounds**: the sounds of the theme. See [](#sound-themes-replace).
   - **About this theme**: shows the author, the description, the number of sounds and vibrations, the license and the website.
   - **Save as a theme file**: saves the theme as a ZIP file that you can share.
   - **Set version**: sets the version in the theme's `theme.json`, such as `1.2`.
   - **Upload to the SandFly directory**: uploads the theme. A theme without a version asks for one first. A theme is identified by its name: the first account to upload a name owns it, and each upload needs a higher version. A theme with the same sounds as a theme already in the directory is refused, even with another name.
   - **Remove**: removes the theme. Not available for the **SandFly** theme.

The settings and sounds of a theme that isn't in use can be changed and previewed; the theme in use stays in use. The actions menu of each theme in the list has **Use this theme**, **Sounds**, **Save as a theme file** and **Remove**.

#### Update sound themes {#sound-themes-updates}

SandFly checks themes installed from the SandFly directory or from a source for newer versions once a day. A theme is newer when the `version` in its `theme.json` is higher. To check now, go to **Sound themes** > **Check for updates**.

With **Update sound themes automatically** on, SandFly installs newer versions without asking. A theme in use stays in use, with the settings of the new version. With it off, newer versions are listed under **Updates**; select one to open the install dialog. Themes installed from a file or a link aren't updated.

#### Replace single sounds {#sound-themes-replace}

You can replace any sound of a theme with a sound file. To replace sounds without installing a theme, use the **SandFly** theme.

1. Go to **Sound and vibration** > **Sound themes**.
2. Choose a theme, then **Sounds**.
3. Choose a sound. The dialog title shows the sound and its file name, such as "Click (tick)".
4. Choose one of these:
   - **Choose a sound file**: opens the file picker. A sound can be up to 5 MB, in WAV, OGG, MP3 or FLAC format.
   - **Choose from folder**: lists the sound files and subfolders of a folder. The first time, the folder picker opens to choose the folder. See [](#sound-themes-folder).
   - **Change folder**: opens the folder picker to choose another folder for **Choose from folder**. Shown after a folder is chosen.
   - **Preview**: plays the sound.
   - **No sound**: plays no sound for the event.
   - **Use SandFly's sound**: goes back to the built-in sound.

The summary of each sound shows **SandFly's sound**, **Theme sound** or **No sound**. **Unlock**, which has no built-in sound, shows **No sound** until you choose a file for it. The same actions are in the actions menu of each sound, as **Preview**, **Set to no sound**, **Use SandFly's sound** and **Choose a sound file**. **Use SandFly's sounds for all** removes every sound of the theme and uses the built-in sounds.

The sound list also has sounds that **Individual sounds and vibrations** doesn't: **Volume change**, which plays for each volume step when **Volume change feedback** is set to a tone (see [](#buttons)), and the braille keyboard typing sounds, which play with **Typing sounds** on in the braille keyboard settings (see [](#braille)).

#### Sounds for more events {#sound-themes-event-sounds}

Below the built-in sounds, **Sounds** lists events that have no built-in sound. They play only a sound that you choose or that a theme gives them, so nothing changes until you choose one. Their summary shows **No sound** or **Theme sound**. **No sound** removes the sound. They have no vibration and no switch in **Individual sounds and vibrations**.

- **Typing**: **Character typed**, **Capital letter typed**, **Space typed**, **New line typed**, **Character typed in a password field** and **Character deleted**. They play for every keyboard, on-screen or physical, except the braille keyboard, which has its own typing sounds. A word that a keyboard replaces, such as a correction or a suggestion, plays no typing sound. While **Character typed in a password field** plays, SandFly doesn't say "bullet" for each character typed in a password field.
- **Text editing**: **Text deleted**, for more than one character deleted at once; **Text cut**, **Text copied** and **Text pasted**, for the **Cut**, **Copy** and **Paste** commands of SandFly.
- **Moving through text**: **Move by character**, **Move by word**, **Move by line** and **Move by paragraph**. In a text field being edited, the sound plays in place of **Insertion point moved**.
- **Focused item**: **Heading**, **Bold text** and **Italic text** (text with a bold or italic part), **Disabled item**, **Checked** and **Not checked** (checkboxes and radio buttons), **Switch on** and **Switch off** (switches and toggle buttons), and **First item in a list** and **Last item in a list**. They play with the focus sound. **Checked**, **Not checked**, **Switch on** and **Switch off** also play when a click changes the state, and when a quick settings tile reports its new state after the click. The last item of a list counts only when the app gives the number of items.
- **Screen changes**: **Dialog opened**; **Pop-up opened** and **Pop-up closed**, for pop-up menus, drop-down lists and the options of an app on the home screen; **Expanded** and **Collapsed**, when a click expands or collapses an item; **Progress complete**, when a progress bar that SandFly follows reaches 100%. **Pop-up closed** plays only for a pop-up in a window of its own. Pop-ups of the on-screen keyboard play neither. With **Sound and vibration** > **Dialog and pop-up sounds replace Window change** on, a window change for which **Dialog opened**, **Pop-up opened** or **Pop-up closed** plays doesn't play the **Window change** sound.
- **SandFly**: **SandFly on** and **SandFly off**, **Speech on** and **Speech off** (the **Turn speech on or off** command), **Direct touch on** and **Direct touch off**, **Automatic translation on** and **Automatic translation off** (the **Automatic translation** reading control), and **Speech translated**, when automatic translation translates speech or a notification.

#### Choose sounds from a folder {#sound-themes-folder}

**Choose from folder** lists one folder on the phone. Choose a sound, then **Choose from folder**. The first time, choose the folder in the folder picker.

The list shows subfolders first, then sound files, each sorted by name. Up to 2,000 entries are listed per folder.

- The file in accessibility focus plays. Moving focus off the file stops it.
- Choose a file to use it for the sound.
- Choose a subfolder to list it. **Parent folder** or Back returns to the folder above.

If the folder is removed or SandFly can no longer read it, the folder picker opens again.

#### Create a sound theme {#sound-themes-create}

1. Go to **Sound and vibration** > **Sound themes**.
2. Choose **Create new theme**.
3. Enter a **Name**. A name must be different from the names of installed themes. **Description**, **Author**, **Version** and **Website** are optional.
4. Choose **OK**. The theme opens in a list of its sounds.
5. Set **Control sounds and vibrations**, **3D audio** and **Still say the kind of control**, and choose a sound file for each sound you want to replace.
6. Choose **Save** to save the theme and use it, or **Save as a theme file** to save it as a ZIP file without using it.

To leave without saving, go back and choose **Discard**. **Keep editing** returns to the theme. If you leave **Control sounds and vibrations** unchanged, it is turned on when the saved theme has control sounds.

#### Theme files {#sound-themes-files}

A theme file is a ZIP file with a `theme.json` file and the sound files, in the same folder. The folder can also be inside one folder of the ZIP file, as in a ZIP file that GitHub makes of a repository, so a GitHub repository with `theme.json` and the sounds at the top is a theme. A ZIP file of sounds without `theme.json` also installs, with the name of the file.

- Name each sound file after the sound it replaces, with the extension of its format, such as `focus.wav` or `tick.ogg`. The dialog of each sound in **Sounds** shows its file name. A theme needs only the sounds it changes.
- WAV, OGG, MP3, FLAC, M4A, AAC and Opus files work, up to 5 MB each and 50 MB for the theme. A file Android can't play is left out at installation.
- `theme.json` can set the name, author, description, license and website of the theme, its control sound settings, sounds set to no sound, and vibrations. A vibration can have up to three forms, for the three vibration types.
- License and readme files, such as `LICENSE.txt` or `README.md`, are kept with the theme. Other files are left out.

For the complete file format, with every sound and vibration name, see [Sound themes](https://github.com/aaron-gh/SandFly/blob/master/themes.md).

### Control sounds and vibrations {#sound-control-sounds}

With control sounds on, focus on a control plays a sound and a vibration for its kind of control in place of the focus sound and vibration, and SandFly doesn't say the kind of control, such as "button". There are sounds for buttons, checkboxes (also switches and toggle buttons), radio buttons, edit fields, drop-down lists, sliders, progress bars, images, clocks, tabs, menu items and list items, and on web pages, links and tree items.

To turn on control sounds:

1. Go to **Sound and vibration** > **Sound themes**.
2. Choose the theme in use, then turn on **Control sounds and vibrations**. It's off by default.

The settings of each theme:

- **Control sounds and vibrations**: plays control sounds and vibrations.
- **3D audio**: when control sounds play from the position of the control. See [](#sound-3d-audio).
- **Still say the kind of control**: says the kind of control after its sound. On by default for the **SandFly** theme, off for other themes unless the theme sets it.

An item that isn't a control itself, such as a row in Settings, plays the sound of the first control in it, such as its switch, and otherwise the sound of its kind of item, such as a list item. Keys of the on-screen keyboard keep the focus sound. A control vibration plays with **Sound feedback** off, so you can tell controls apart by vibration. A kind of control whose sound is turned off in **Individual sounds and vibrations**, or set to no sound by the theme, plays the focus sound, and SandFly says the kind of control.

Each theme keeps its own control sound settings. Switching themes switches them.

#### 3D audio {#sound-3d-audio}

Control sounds play from the position of the control on the screen: from the left for a control on the left, and from higher up for a control near the top. With 3D audio, the sounds use measurements of how a head receives sound from each direction. Without it, they move only between left and right.

**3D audio** has these options:

- **With headphones**: the default. 3D audio plays when SandFly audio goes to wired or USB headphones, a Bluetooth headset or headphones, or hearing aids. On Android 13 and later, SandFly checks where its audio plays, so a connected Bluetooth speaker or car that doesn't play SandFly audio doesn't count. On earlier versions, any connected headphones count.
- **Always**: 3D audio also on the phone speaker.
- **Never, only left and right**: the sounds move only between left and right.
- **With headphones, centred otherwise**: 3D audio with headphones, as **With headphones**. On the phone speaker and other outputs, the sounds play from the centre, without moving between left and right.

### Audio output settings {#sound-audio-output}

**Audio output** in SandFly settings has these settings:

- **Audio output device**: where speech and sounds play. See [](#sound-output-device).
- **Change output with these devices**: outputs that move SandFly audio to another output while connected. See [](#sound-speaker-devices).
- **Output with these devices**: where SandFly audio plays while one of those outputs is connected. See [](#sound-speaker-devices).
- **Speaker when away from your ear**: switches calls between the earpiece and the speaker. See [](#sound-calls).
- **Keep speech on the phone while casting**: see [](#sound-casting).
- **Reset accessibility audio after calls**: see [](#sound-calls).
- **SandFly audio channel**: the volume that speech and sounds play at. See [](#sound-speech-volume).
- **Audio ducking**: see [](#sound-ducking).
- **Audio ducking level**: see [](#sound-ducking).
- **Keep Bluetooth devices awake** and **Keep-awake noise level**: see [](#sound-bluetooth-keep-awake).
- **Low-latency audio**: see [](#sound-low-latency).

### Choose the audio output device {#sound-output-device}

**Audio output** > **Audio output device** sets where SandFly speech and sounds play:

- **System default**: the default. Android chooses the output.
- **Phone speaker**: the phone speaker, also while Bluetooth or wired headphones are connected.
- A connected device by name, such as a Bluetooth, wired, USB or hearing aid device. The list shows the devices connected now.

A Bluetooth device that you choose receives audio through Android routing, as with **System default**, so the device doesn't switch to call mode. If Android routes audio to another device while the chosen Bluetooth device is connected, the audio stays on the other device. Wired, USB and hearing aid devices receive audio directly.

The choice stays when devices connect or disconnect and when other apps start playing. While the chosen device isn't connected, the setting shows its name with "(disconnected)", and audio follows Android routing until the device connects again. During phone calls, and while another app uses the microphone for a call or a voice assistant, Android chooses the output.

The **Audio output device** reading control changes the setting with a swipe up or down. See [](#sound-reading-controls).

### Change the output with some devices {#sound-speaker-devices}

**Audio output** > **Change output with these devices** lists the Bluetooth, wired and USB outputs connected now and those connected before while SandFly was on. While a device that you check is connected, SandFly plays speech and sounds on the output set in **Output with these devices**, whatever **Audio output device** is set to. For example, check a Bluetooth speaker to have speech on the phone while music plays on the speaker, and leave your earbuds unchecked to have speech in them.

Devices are listed by name, so two devices with the same name are one choice. Until a device has been connected, the setting shows "No Bluetooth or wired devices connected yet".

**Audio output** > **Output with these devices** sets where speech and sounds play while a checked device is connected:

- **Phone speaker**: the default.
- **Wired headphones**: wired or USB headphones or a USB audio device. For example, check a Bluetooth speaker and choose **Wired headphones** to have speech in wired earphones while music plays on the speaker.
- A connected device by name. The list shows the devices connected now, except the checked ones and wired ones.

While the chosen output isn't connected, speech and sounds play on the phone speaker. A Bluetooth device that you choose receives audio through Android routing, as in **Audio output device**. The setting is unavailable until a device is checked in **Change output with these devices**.

### Choose the SandFly audio channel {#sound-speech-volume}

**Audio output** > **SandFly audio channel** sets the volume that speech and SandFly sounds play at:

- **Accessibility volume**: the default.
- **Media volume**.
- **Ring volume**: speech plays as a ringtone. It stays on the phone while media is cast to another device, can play on the phone speaker while headphones are connected, and is silent while the ringer is silent.
- **Call volume, earpiece**: speech plays as a call, on the earpiece when no headset is connected.

While **Audio output device** sends audio to the phone speaker or to a wired, USB or hearing aid device, speech uses the accessibility volume.

While speech doesn't use the accessibility volume, Android plays the accessibility sounds of other apps, such as the tones of voice typing, at the media volume.

The **SandFly audio channel** reading control switches between these volumes, and the **Accessibility volume** reading control changes the accessibility volume. See [](#sound-reading-controls).

The **Speech on earpiece** command, in the **Speech** category of commands, switches **SandFly audio channel** to **Call volume, earpiece**, and back to the volume chosen before, or to **Accessibility volume** if that is unknown. SandFly announces the volume it switched to. The command has no gesture by default; see [](#gestures-change). It changes only where SandFly speech and sounds play, not the audio of other apps.

### Lower other audio while SandFly speaks {#sound-ducking}

**Audio output** > **Audio ducking** lowers the volume of other audio, such as music, while SandFly speaks. It's on by default. The **Audio ducking** reading control and the **Audio ducking** command, in the **Speech** group of commands, turn it on and off.

**Audio output** > **Audio ducking level** sets how far other audio is lowered:

- **System default**, the default: Android lowers other audio by its own fixed amount. Some apps pause instead.
- **Media volume 90%** to **Media volume 5%**: while media plays and SandFly speaks, SandFly lowers the media volume to that percentage of its volume, and sets it back 0.5 seconds after speech ends. The media volume stays at least one step. If you or an app change the media volume while it is lowered, the new volume stays. If SandFly stops while the volume is lowered, it sets the volume back the next time it starts, unless the volume changed. While **SandFly audio channel** is **Media volume**, Android's ducking is used instead, because lowering the media volume would lower speech too. See [](#sound-speech-volume).

To keep other audio at its volume, turn off **Audio ducking**.

Other audio keeps its volume while SandFly speech plays on another output, such as speech on the phone speaker while music plays on a Bluetooth speaker. See [](#sound-output-device) and [](#sound-speaker-devices).

### Low-latency audio {#sound-low-latency}

**Audio output** > **Low-latency audio** plays SandFly sounds and speech through the fastest audio path of the device, so they start sooner. It's on by default on phones and tablets and off by default on watches. If speech or sounds break up or sound wrong, turn it off.

- Speech uses the fast path on Android 11 and later. On earlier versions, only sounds use it.
- Speech plays the usual way during calls, shortly after a call starts or ends, while an app records with the microphone, and with speech engines that play their own audio. While a call rings, speech uses the fast path, which keeps it off the earpiece.
- Resuming speech mid-word after a pause needs **Low-latency audio**. See [](#speech-pause). With it off, voice effects work only where the device supports them as an audio effect. See [](#voice-effects).
- With it off, SandFly plays silence as accessibility audio for 1 second after each sound and speech, 2 seconds while a keyboard is shown, as the low-latency track does, so that the audio output doesn't go to standby between swipes. On some phones, an output waking from standby makes sounds vary in loudness and cuts off the end of short speech. The silence isn't played during calls, while an app records with the microphone, on watches, with a **SandFly audio channel** other than **Accessibility volume**, or while **Audio output device** sends audio to the phone speaker or to a wired, USB or hearing aid device, whose own track keeps the output awake. While the **Keep Bluetooth devices awake** track plays, it takes the place of the silence.

### Keep Bluetooth devices awake {#sound-bluetooth-keep-awake}

Some Bluetooth headphones and speakers turn off their audio after a time without sound and cut off the start of the next speech while it turns on again. **Audio output** > **Keep Bluetooth devices awake** plays a near-silent track while SandFly speech plays on a Bluetooth device, so the device keeps its audio on:

- **Off**: the default.
- **30 seconds**, **1 minute**, **5 minutes** or **15 minutes**: the track plays for that time after the last SandFly speech or sound. The next speech or sound starts it again.
- **Always while connected**: the track plays the whole time SandFly audio goes to a connected Bluetooth device.

The track plays as media audio, at the media volume. It stops when media moves to another output, during calls and while an app records with the microphone. It doesn't lower other audio. SandFly doesn't count it as media playing: the **Media playing** condition of rules, **While media plays** for notifications and volume keys work as without it. Android and other apps count it as media playing, so with the screen off, volume keys change the media volume while it plays.

**Audio output** > **Keep-awake noise level** sets what the track plays: **Silent**, the default, or quiet noise at -90 to -50 dBFS. Some devices treat very quiet audio as silence and turn off their audio anyway; for those, choose a higher level. Start at -90 dBFS and choose the next level until speech starts in full. The setting is shown while **Keep Bluetooth devices awake** isn't **Off**.

While the track plays, the phone keeps its audio connection to the device open. Headphones connected to two devices at once stay with the phone and may not switch to audio from the other device. The open connection uses more battery on the phone and the device, most of all with **Always while connected**.

### Keep speech on the phone while casting {#sound-casting}

**Audio output** > **Keep speech on the phone while casting** stops screen casting and screen mirroring from sending SandFly speech and sounds to the TV or speaker. Screen recordings then have no SandFly audio either. It's off by default. Requires Android 10 or later.

### Calls {#sound-calls}

**Audio output** has two settings for calls.

**Speaker when away from your ear** switches a call to the speaker when you take the phone away from your ear, and back to the earpiece when you hold it up again. It's off by default and requires Android 12 or later. It works only while SandFly is on and not paused, and only moves the call between the earpiece and the speaker: Bluetooth and wired headsets stay in use. A call that starts with the phone away from your ear goes to the speaker.

The setting needs a permission that Android doesn't give to screen readers. Until the permission is granted, the summary shows the command that grants it. To grant it, do one of these:

- With Shizuku running, turn on the setting. SandFly grants the permission through Shizuku. See [](#updates).
- Run the command with adb. To copy the command, open the actions menu on the setting and choose **Copy command**. Then return to **Audio output**. Without Shizuku, the switch is unavailable until the permission is granted.

SandFly uses the proximity sensor to detect the phone at your ear.

**Reset accessibility audio after calls** moves SandFly audio back from the earpiece when Android leaves accessibility audio on the earpiece after a call, such as a call in a messaging app. It's off by default, requires Android 13 or later, and runs through Shizuku or root. Turning it on asks Shizuku to allow SandFly. Without Shizuku, the summary shows an adb command that resets the audio once; open the actions menu on the setting and choose **Copy command** to copy it. The command doesn't work on every device.

### Reading controls for sound and volume {#sound-reading-controls}

These reading controls change sound and volume settings with a swipe up or down. Add them in **Reading controls**. See [](#commands).

- **Audio output device**: switches between the choices of **Audio output device**.
- **SandFly audio channel**: switches between the choices of **SandFly audio channel**.
- **Audio ducking**: turns **Audio ducking** on or off.
- **Accessibility volume**: raises or lowers the accessibility volume.
- **Media volume**, **Call volume**, **Ring volume**, **Notification volume** and **Alarm volume**: raise or lower each volume one step and say the new volume. Changing the ring or notification volume to or from silent needs **Do Not Disturb access**.
- **Sound mode**: sets the ringer to sound, vibrate or mute. Turning mute on or off needs **Do Not Disturb access**.

The **Turn Do Not Disturb on or off** command, in **System actions**, turns Do Not Disturb on or off and says "Do Not Disturb on" or "Do Not Disturb off". It has no gesture by default. It needs **Do Not Disturb access**; without it, SandFly opens the setting that grants it. See [](#commands).
