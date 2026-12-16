## Physical keyboards {#keyboards}

You can use SandFly with a Bluetooth or USB keyboard, or with the built-in keyboard of a keyboard phone. SandFly runs commands from keyboard shortcuts, moves with the arrow keys and single letters where your keymap uses them, and can leave keys to the app you use. This chapter describes **Keyboard shortcuts** in SandFly settings and the physical keyboard settings in **Typing**. For the default shortcut of each command, see [](#appendix-keyboard-shortcuts).

To learn the keyboard shortcuts step by step, use the keyboard tutorial. See [](#getting-started).

### The SandFly key {#keyboards-sandfly-key}

Most keyboard shortcuts use the SandFly key with other keys, such as SandFly key + Right Arrow to move to the next item. The SandFly key is a key, or two keys held together, that you choose for each keymap. It can be one of these keys, depending on the keymap:

- **Meta**: the Windows key, next to the left Alt key. On Apple keyboards, the Command key.
- **Alt**
- **Ctrl + Alt**: both keys held together.
- **Ctrl + Meta**: both keys held together.
- **Ctrl**
- **Insert**: on most keyboards, in the group of six keys above the arrow keys.
- **Numpad Insert**: the 0 key of the number pad, with Num Lock off.
- **Sym**, **Right Alt**, **Right Shift** and **Fn**: keys of keyboard phones. See [](#keyboards-phones).

Insert, Numpad Insert, Sym, Right Alt, Right Shift and Fn are keys that Android doesn't treat as modifier keys. SandFly takes them while they are held, and they don't reach apps.

With Meta as the SandFly key, pressing Meta alone once opens the list of all apps, as Android does. Pressing the SandFly key twice quickly turns browse mode on or off in keymaps where that is the shortcut for it. See [](#keyboards-browse-mode).

To choose the SandFly key, see [](#keyboards-choose-sandfly-key).

### Keymaps {#keyboards-keymaps}

A keymap is a set of keyboard shortcuts. SandFly has these keymaps:

- **SandFly keymap**: the default keymap. Its SandFly key is Meta, Insert or Numpad Insert, Meta by default.
- **VoiceOver keymap**: the keyboard commands of VoiceOver on iPhone, with the SandFly key as the VO key. Its SandFly key is Ctrl + Alt, Insert or Numpad Insert, Ctrl + Alt by default. Meta takes the place of Command. In browse mode, single keys move as single-key Quick Nav does in VoiceOver.
- **NVDA keymap**: the laptop layout of NVDA, which needs no number pad, with the SandFly key as the NVDA key. Its SandFly key is Insert, Numpad Insert or Meta, Insert by default.
- **JAWS keymap**: the desktop keystrokes of JAWS, with its laptop keys for clicks and cursors, with the SandFly key as the JAWS key. Its SandFly key is Insert, Numpad Insert or Meta, Insert by default.
- **Orca keymap**: the laptop layout of Orca, with the SandFly key as the Orca modifier. Its SandFly key is Insert, Numpad Insert, Meta or Alt, Insert by default.
- **Keyboard phone keymap**, **Keyboard phone single-key keymap** and **Keyboard phone one-handed keymap**: for phones with a built-in keyboard that has no Ctrl, Meta or arrow keys. See [](#keyboards-phones).
- **BlackBerry keymap**: keys similar to those of the BlackBerry 10 Screen Reader, for keyboard phones. BlackBerry mode chooses it on keyboard phones. See [](#keyboards-phones) and [](#profiles-blackberry-mode).
- Keymaps that you make. See [](#keyboards-custom-keymaps).

In the NVDA, JAWS and Orca keymaps, the arrow keys and Tab move without the SandFly key, as on a computer. See [](#keyboards-desktop). How the keys of each keymap work is set in **Keymap behavior**, which every keymap has. See [](#keyboards-keymap-behavior).

On a keyboard phone, the keyboard phone keymap is the default keymap. SandFly switches a keyboard phone from the SandFly keymap to the keyboard phone keymap once, the first time it starts on it.

#### Choose a keymap {#keyboards-choose-keymap}

1. In SandFly settings, open **Keyboard shortcuts**.
2. Select **Choose a keymap**.
3. Choose a keymap.

SandFly announces the keymap that is now active. Each keymap keeps its own shortcuts, its own SandFly key, its own **Keymap behavior** settings and its own arrow key navigation settings, so changing keymaps doesn't change another keymap.

#### Choose the SandFly key {#keyboards-choose-sandfly-key}

1. In SandFly settings, open **Keyboard shortcuts**.
2. Select **Choose SandFly key**.
3. Choose a key.

**Choose SandFly key** sets the SandFly key of the keymap in use. It lists only the keys that keep every default shortcut of the keymap; a keymap that you make offers every SandFly key. Each default shortcut keeps its keys, with the new SandFly key in place of the old one. Shortcuts that you changed are kept separately for each SandFly key of a keymap.

#### Custom keymaps {#keyboards-custom-keymaps}

You can make keymaps of your own. A new keymap starts as a copy of the keymap in use, with its shortcuts, its SandFly key and its **Keymap behavior** settings, such as arrow keys that move as in the NVDA keymap.

To make a keymap:

1. Choose the keymap to copy. See [](#keyboards-choose-keymap).
2. In **Keyboard shortcuts**, select **New keymap**.
3. Enter a name, or leave the field empty to use the name shown, such as "Copy of NVDA keymap".
4. Select **OK**.

The new keymap is then in use. In a keymap copied from the SandFly or VoiceOver keymap, **Keys without the SandFly key** is **Outside text fields being edited**: shortcuts without the SandFly key work anywhere except in a text field being edited, where the keys go to the text field, and such shortcuts with Ctrl or Alt work in text fields too. Modifier keys pressed on their own go to the app, except Ctrl; see [](#keyboards-ctrl-in-apps).

While a keymap that you made is in use, **Keyboard shortcuts** also has:

- **Rename keymap**: changes its name.
- **Delete keymap**: deletes it, after you confirm. The default keymap is then in use.

#### Export and import keymaps {#keyboards-keymap-files}

- **Export to file**: saves the keymap in use, with its shortcuts and SandFly key, to a file that you choose.
- **Import from file**: adds a keymap from a file.
- **Upload to the SandFly directory**: uploads the keymap in use, with the macros its shortcuts run.
- **SandFly directory**: keymaps that SandFly users uploaded.

These aren't available on watches. For uploads and installs, see [](#profiles-item-directory). For the file format, see [](#api-item-files).

#### Reset a keymap {#keyboards-reset-keymap}

**Reset the keymap** gives every shortcut of the keymap in use its default keys again, every arrow key its default command, and every setting in **Keymap behavior** the value **Default**. SandFly asks you to confirm first. You can't undo a reset.

### The Keyboard shortcuts screen {#keyboards-settings}

**Keyboard shortcuts** in SandFly settings has:

- **Search**: a field that stays at the top while the list scrolls. As you type, it lists the commands and arrow keys that have each word you typed in their names or their keys, in place of the screen's list, and SandFly says how many it found. Choosing one opens its shortcut. Clear the field to see the screen's list again. See [](#getting-started-search).
- **Keymap**: **Choose a keymap**, **Choose SandFly key**, **Reset the keymap**, **View system keyboard shortcuts**, **New keymap**, **Export to file**, **Upload to the SandFly directory**, **SandFly directory**, **Import from file**, and for keymaps that you made, **Rename keymap** and **Delete keymap**. **View system keyboard shortcuts** opens the list of the keyboard shortcuts of Android and the app in use.
- **Keyboard shortcuts in apps**: shortcuts that run other commands in one app. See [](#keyboards-app-shortcuts).
- **Ctrl in apps**: the apps that get Ctrl. See [](#keyboards-ctrl-in-apps).
- **Keyboard input to apps**: the apps that ask to take keys. See [](#keyboards-apps-take-keys).
- **Keyboard practice**: turns keyboard practice on. See [](#keyboards-practice).
- **Keymap behavior**: how the keys of the keymap in use work, and **Defaults for all keymaps**. See [](#keyboards-keymap-behavior).
- **Arrow key navigation**: the switch and the command of each arrow key. See [](#keyboards-arrow-keys).
- **Fast search**: **Fast search key** and **Wrap around**. See [](#keyboards-fast-search).
- The commands, by category, each with its shortcut. Each category opens and closes. A command whose shortcut works only in browse mode has "in browse mode" after its name, such as "Navigate to next heading in browse mode".

You can change shortcuts and reset the keymap only while SandFly is on.

You can also see and change the keyboard shortcut of a command on its screen in **Commands**. See [](#commands).

### Keymap behavior {#keyboards-keymap-behavior}

Every keymap, built-in or one that you make, has the same settings in **Keyboard shortcuts** > **Keymap behavior**. They apply to the keymap in use:

- **Start editing text fields**: when a text field that you reach with the keyboard takes typed text and the arrow keys. See [](#keyboards-text-field-editing).
- **Keys without the SandFly key**: where shortcuts pressed without the SandFly key work.
  - **Only in browse mode**: as in the SandFly and VoiceOver keymaps.
  - **Outside text fields being edited**: anywhere except in a text field being edited. Shortcuts with Ctrl or Alt work in text fields too. As in keymaps copied from the SandFly and VoiceOver keymaps.
  - **Desktop navigation**: as in the NVDA, JAWS and Orca keymaps. See [](#keyboards-desktop).
  - **Keyboard phone keys**: as in the keyboard phone and BlackBerry keymaps. See [](#keyboards-phones).
- **Shortcuts of two keys in a row**: whether the SandFly key + R or + O starts a shortcut of two keys. See [](#keyboards-sequences). On in the SandFly and VoiceOver keymaps. When you turn it on in a keymap where the SandFly key + R or + O has a shortcut, SandFly names the commands that lose those keys and asks you to confirm.
- **Double presses and held keys**: whether shortcuts can be keys pressed twice, keys held down and modifier keys pressed on their own. See [](#keyboards-presses). On in the keyboard phone and BlackBerry keymaps.
- **Defaults for all keymaps**: the same settings, which every keymap takes where its setting is **Default**.

Each setting of a keymap is **Default** until you choose a value. **Default** takes the value chosen in **Defaults for all keymaps**. Where that is **Each keymap's default**, each keymap keeps the value it has without changes, shown after **Default**, such as "Default (On reaching)". For example, to make text fields start editing on activation in every keymap, set **Defaults for all keymaps** > **Start editing text fields** to **On activation**. A keymap whose own value you chose keeps it.

In every keymap, a shortcut can be any keys, with or without the SandFly key. **Keys without the SandFly key** sets where shortcuts without the SandFly key work.

#### Start editing text fields {#keyboards-text-field-editing}

**Start editing text fields** has these values:

- **On reaching**: moving SandFly focus to a text field with the keyboard gives it input focus, so you can type into it at once, and the arrow keys go to it. In web content, browse mode turns off while **Navigation** > **Smart browse mode** is on. This is the default of the SandFly, VoiceOver, NVDA, JAWS and Orca keymaps. While arrow key navigation is on, it works as **On activation**.
- **On Tab or activation**: the arrow keys, the browse mode letters, such as E for the next edit field, and other moves read a text field without giving it input focus, and move on past it. Tab and Shift + Tab, where they are shortcuts, give the text field they reach input focus, and editing starts, as in NVDA. This is the default of a keymap where Right Arrow or Left Arrow alone, without the SandFly key, moves to the next or previous item.
- **On activation**: moves, Tab and Shift + Tab included, read a text field and move on past it. This is the default of the keyboard phone and BlackBerry keymaps.

With **On Tab or activation** and **On activation**:

- A text field that SandFly focus moved to is read, and the arrow keys and letters move on past it, also where the app already gave it input focus.
- Enter, or **Activate**, on that text field starts editing it, and turns browse mode off. Typing into it starts editing it too.
- In web content, Escape in the text field being edited stops editing it: browse mode turns on, SandFly focus stays on the field, and the keys move from there. Where the field shows a list, such as suggestions, Escape goes to the page, which closes the list; the next Escape stops editing.

Where Tab and Shift + Tab are shortcuts, as in **Desktop navigation**, they start from SandFly focus when input focus is elsewhere. In web content, when SandFly focus and input focus are on the same item, Tab and Shift + Tab go to the page, which moves input focus in its own tab order. After the last item of a web page, Tab moves to the controls of the browser, then to the top of the page. Leaving a text field with Tab turns browse mode on again at the next item in web content, while **Smart browse mode** is on. Where Tab isn't a shortcut, it goes to the app, which moves input focus, and the text field it reaches is being edited.

Controls whose keys move within them, such as a slider, and in web content a radio group, tab list, list box, menu, tree, grid, combo box or spin button, get the arrow keys, Home, End, Page Up and Page Down while you interact with them: after you activate them, with Enter, Space or **Activate**, or reach them with Tab where Tab starts editing text fields. Moving SandFly focus away ends the interaction. In web content, Escape ends it too, and turns browse mode on, unless the control is expanded, as an open combo box is, where Escape goes to the page.

### Change a keyboard shortcut {#keyboards-change-shortcut}

1. In SandFly settings, open **Keyboard shortcuts**.
2. Open the category of the command, or type its name in the **Search** field.
3. Select the command.
4. Press the new keys.
5. Press Enter, or select **Save**.

In the dialog:

- Backspace clears the shortcut, so the command has none. **Clear** does the same.
- Ctrl + Backspace sets the default shortcut again, in keymaps where **Shortcuts of two keys in a row** is on.
- Escape, or **Cancel**, closes the dialog without a change.
- **Record Enter, Backspace and Escape**, off each time the dialog opens: while it is on, these keys are recorded as part of the shortcut, alone or with other keys, such as Enter alone in a keymap that you made, or Ctrl + Backspace. Select **Save**, **Clear** or **Cancel** instead, or press Back to close the dialog.

If another command has the keys, SandFly shows "Currently assigned to" and the name of that command. When you save, the **Key already in use** dialog asks whether to take the keys from that command; select **OK** to assign them to the command you are changing.

The shortcut for **Turn browse mode on or off** can also be the SandFly key pressed twice: press it twice within half a second. Ctrl + Alt and Ctrl + Meta can't be pressed twice.

#### Shortcuts of two keys in a row {#keyboards-sequences}

In keymaps where **Keymap behavior** > **Shortcuts of two keys in a row** is on, by default the SandFly and VoiceOver keymaps, a shortcut can be the SandFly key + R or the SandFly key + O followed by a third key, such as SandFly key + O, then H. Press the third key within 3 seconds, with or without the SandFly key. The third key can't be Escape, Backspace, Enter or a modifier key.

To record such a shortcut, press SandFly key + R or SandFly key + O, then the third key.

#### Shortcuts that work only while editing {#keyboards-while-editing}

Select **Only while editing** in the shortcut dialog for a shortcut that works only while a text field is being edited. Such a shortcut is pressed without the SandFly key, and SandFly takes its keys from the text field. Outside text fields, the keys work as they would without the shortcut. The shortcut is shown with "while editing" after its keys, such as "Alt + Space while editing".

#### Shortcuts that work only in browse mode {#keyboards-in-browse-mode}

In keymaps where **Keymap behavior** > **Keys without the SandFly key** isn't **Only in browse mode**, select **Only in browse mode** in the shortcut dialog for a shortcut that works only in browse mode. Such a shortcut is a key pressed without the SandFly key, once or held down. In browse mode, it comes before a shortcut of the same keys without **Only in browse mode**, which the SandFly key with the keys then runs. Outside browse mode, the keys work as they would without the shortcut. The shortcut is shown with "in browse mode" after its keys, such as "B in browse mode" or "B held in browse mode".

#### Double presses and held keys {#keyboards-presses}

In keymaps where **Keymap behavior** > **Double presses and held keys** is on, by default the keyboard phone and BlackBerry keymaps, a shortcut can also be:

- A modifier key pressed on its own, such as Sym alone or Shift + Sym. Such a press reaches the app unless it has a shortcut.
- A key, or modifier keys, pressed twice quickly, such as Alt twice. The first press goes to the app as usual; the second runs the shortcut.
- Modifier keys held down on their own for half a second, such as Alt + Shift held.
- Another key held down, such as K held. While you type, held keys type as usual.

To record these, press the keys the same way in the shortcut dialog. In these keymaps, the dialog doesn't record shortcuts of two keys in a row, and Enter pressed once saves the shortcut a moment later; Enter pressed twice records Enter twice. Backspace clears the shortcut. With **Record Enter, Backspace and Escape** on, Enter and Backspace are recorded like other keys.

### Keyboard shortcuts in apps {#keyboards-app-shortcuts}

**Keyboard shortcuts** > **Keyboard shortcuts in apps** sets keyboard shortcuts for one app. They come before the shortcuts of the keymap while the app is shown. A shortcut set to **Unassigned** in an app leaves its keys to the app.

1. In **Keyboard shortcuts**, select **Keyboard shortcuts in apps**.
2. Select **Add app**, and choose the app.
3. Under **Keyboard shortcuts**, select **Add keyboard shortcut**, press the keys, and select **Save**.
4. Choose a category, then a command, or choose **Unassigned**.

**Add keyboard shortcut** is available only while SandFly is on. Select a shortcut for **Choose command** or **Remove**. **Remove app** removes the gestures and shortcuts of the app, after you confirm when there is more than one.

The same screen has the gestures of each app. For gestures in apps, see [](#gestures).

**Upload to the SandFly directory** on the screen of an app uploads its gestures and keyboard shortcuts, with the macros they run, and **SandFly directory** lists those that SandFly users uploaded. See [](#profiles-item-directory).

### Find a keyboard shortcut {#keyboards-shortcut-list}

**Show keyboard shortcuts list** opens a list of every command and its shortcut, which you can search. Its default shortcut is SandFly key + Shift + / in the SandFly, VoiceOver, NVDA, JAWS and Orca keymaps, SandFly key + Q in the keyboard phone and BlackBerry keymaps, and Q in the keyboard phone single-key and one-handed keymaps.

The **Search** field of **Keyboard shortcuts** finds a command by its name or keys in settings. For the default shortcuts of every keymap, see [](#appendix-keyboard-shortcuts).

### Open an app by typing its name {#keyboards-app-search}

**Type an app's name on the keyboard to open it**, in the **System actions** group of **Commands**, opens app search at the top of the screen. It has no default shortcut. To assign one, see [](#keyboards-change-shortcut).

Type the start of the name of an app. SandFly announces each letter and the first app whose name, or a word of it, starts with the letters, such as "Calendar, 1 of 3". Case, spaces and accents don't count. A letter that matches no app is dropped, and SandFly announces "No apps".

- Press Down Arrow or Up Arrow for the next or previous app.
- Press Backspace to delete the last letter.
- Press Enter to open the app.
- Press Escape to close app search. SandFly announces "App search closed".

While app search is open, keys don't reach the app on the screen. Keys pressed with the SandFly key, Ctrl, Meta or Left Alt run their keyboard shortcuts. App search closes when you touch the screen, when another app opens and when the screen turns off.

For app search in braille, see [](#braille-commands-apps).

### Keyboard practice {#keyboards-practice}

While keyboard practice is on, SandFly says each key that you press and the command that it runs, and runs nothing. Keys don't reach apps. Use it to learn the keys of a keyboard and the shortcuts of your keymap.

Keys are named in the language of SandFly, such as Space, Search and Period. The names of the keys in the list of keyboard shortcuts are the same. Letters, digits and function keys are named as on the keyboard. A key without a name in SandFly is said with its name in Android, in English.

- Keys are said as the keyboard shortcuts list names them, followed by their command, such as "Right Shift + W, Speak window title". Keys without a command are said alone.
- A modifier key is said when you press it, with the command of the modifier keys pressed alone. The SandFly key pressed alone is also said as the SandFly key, such as "Right Shift, SandFly key, Next item".
- Keys pressed twice, keys held down and the second key of a shortcut of two keys in a row are said with their command, such as "Alt twice" or "Alt + Shift held".
- While arrow key navigation is on, the arrow keys are said with their arrow key navigation commands.
- A key held down is said once.

To turn keyboard practice on, select **Keyboard shortcuts** > **Keyboard practice** or **Help & feedback** > **Keyboard practice**, or press the shortcut of **Turn keyboard practice on or off**: SandFly key + K in the VoiceOver keymap, SandFly key + 1 in the NVDA and JAWS keymaps, SandFly key + H in the Orca keymap, and SandFly key + Shift + K in the keyboard phone keymaps. The SandFly keymap has no default shortcut. SandFly says "Keyboard practice on".

To turn it off, press the shortcut again, Back or Escape. SandFly says "Keyboard practice off". Keyboard practice also turns off when SandFly restarts or is suspended.

**Turn keyboard practice on or off** is in the **SandFly** category, so you can also assign it to a gesture or add it to the SandFly menu. Volume keys pressed without the SandFly key change the volume as usual. The **Keyboard practice** lesson of the keyboard tutorial is different: it says only keyboard shortcuts, on the tutorial screen. To open it, choose **Contents** in the keyboard tutorial, or run **Practice keyboard shortcuts**, SandFly key + 0 in the SandFly keymap.

### Browse mode {#keyboards-browse-mode}

In browse mode, single keys without the SandFly key move SandFly focus, as on a computer screen reader: in the SandFly keymap, H moves to the next heading, K to the next link, B to the next button, D to the next landmark and F to the next control, and Shift with the key moves back. The arrow keys move by line and character, and Ctrl with the Left or Right Arrow by word. Browse mode works in web content and in apps.

The default shortcut of **Turn browse mode on or off** is:

| Keymap | Shortcut |
| --- | --- |
| SandFly keymap | SandFly key pressed twice |
| VoiceOver keymap | SandFly key + Q |
| NVDA keymap | SandFly key + Space |
| JAWS keymap | SandFly key + Z |
| Orca keymap | SandFly key + A |
| Keyboard phone single-key keymap | SandFly key pressed twice; SandFly key + Q with Alt as the SandFly key |
| Keyboard phone one-handed keymap | SandFly key held |

SandFly plays a sound and says "Browse mode on" or "Browse mode off". To turn off the announcements and keep the sounds, turn off **Verbosity** > **Announce browse mode on or off**.

In the keyboard phone keymaps, the commands that need browse mode in other keymaps work without it. In the keyboard phone single-key keymap, browse mode changes what letters do: B, C, D, I, K, L, R, T, U, V, X and the number keys 1 to 6 move as in browse mode of the SandFly keymap, and H, F, E and G move by heading, control, edit field and graphic in and outside browse mode. The SandFly key with one of these letters runs its shortcut outside browse mode, such as SandFly key + B for the bottom of the screen and SandFly key + K to move by the reading control. K and Shift + K in browse mode are **Navigate to next link, second key** and **Navigate to previous link, second key** in **Keyboard shortcuts**. The keyboard phone one-handed keymap has the same letters, held down instead of Shift + the letter to move back, such as B held for the previous button; to run a letter's shortcut outside browse mode, turn browse mode off. See [](#keyboards-phones).

Two settings in **Navigation** change when browse mode is on:

- **Navigation** > **Smart browse mode**: turns browse mode off when focus moves to a text field in web content, so that you can type, and on again when focus moves to an item that isn't a text field. It's on by default. Where **Start editing text fields** is **On Tab or activation** or **On activation**, moving to a text field doesn't give it input focus, so browse mode stays on until you activate the field or, with **On Tab or activation**, reach it with Tab. See [](#keyboards-text-field-editing).
- **Navigation** > **Remember browse mode in each app**: keeps browse mode as you last turned it on or off in each app. In an app where you haven't turned it on or off, browse mode is off, unless **Smart browse mode** turns it on in web content. It's off by default.

For navigation by web elements, see [](#web).

#### Fast search {#keyboards-fast-search}

In browse mode, the fast search key with a letter or digit moves SandFly focus to the next item that starts with that letter or digit. Shift with both keys moves to the previous one. Case and accents don't matter: E finds "Email" and "Écran".

To choose the key, go to **Keyboard shortcuts** > **Fast search** > **Fast search key**. It's Off by default. The list has Alt, Ctrl, Meta, each of them left or right, Sym and Fn, except keys that are part of the SandFly key of the keymap. If you change the SandFly key to one that includes the fast search key, fast search is off for that keymap.

Fast search doesn't work in a text field you are typing in. While the fast search key is held, its letters and digits don't run other shortcuts.

**Keyboard shortcuts** > **Fast search** > **Wrap around**: when no item after SandFly focus starts with the letter, the search continues from the top of the screen, or from the bottom when moving back. It's on by default. When no item is found, SandFly says "Not found".

### Arrow key navigation {#keyboards-arrow-keys}

While arrow key navigation is on, the arrow keys run commands without the SandFly key: alone, two pressed together, or with Ctrl or Alt. The default commands are those of the arrow keys in VoiceOver on iPhone:

| Keys | Command |
| --- | --- |
| Right Arrow, Left Arrow | Next item, previous item |
| Down Arrow, Up Arrow | Adjust reading control down, up |
| Left Arrow + Right Arrow together | **Turn arrow key navigation on or off** |
| Up Arrow + Down Arrow together | Activate the item |
| Up Arrow + Right Arrow, Up Arrow + Left Arrow together | Select next reading control, previous reading control |
| Ctrl + Up Arrow, Ctrl + Down Arrow | First item, last item on screen |
| Alt + Up Arrow, Alt + Down Arrow | Scroll back, scroll forward |
| Alt + Left Arrow, Alt + Right Arrow | Scroll right, scroll left |

Down Arrow + Right Arrow, Down Arrow + Left Arrow, Ctrl + Left Arrow and Ctrl + Right Arrow have no command by default.

To turn arrow key navigation on or off, press Left Arrow and Right Arrow together, or turn on or off **Keyboard shortcuts** > **Arrow key navigation** > **Arrow key navigation**. **Turn arrow key navigation on or off** is also a command that you can assign to a gesture. Arrow key navigation is off by default, except where **Keymap behavior** > **Keys without the SandFly key** is **Keyboard phone keys**, as in the keyboard phone keymaps, where it is on for the arrow keys that a trackpad sends, such as the trackpad of the Zinwa Q25.

To change the command of an arrow key:

1. In **Keyboard shortcuts**, open **Arrow key navigation**.
2. Select the arrow keys, such as "Arrow Up + Arrow Down".
3. Choose a command from the list, the same list as for a gesture.

A key that is part of two keys pressed together runs its command when you release it, unless you press the second key first. While a text field is being edited, single arrow keys move the cursor; keys pressed together still run their commands, and Left Arrow + Right Arrow turns arrow key navigation off once both are held for 0.4 seconds.

While arrow key navigation is on, moving to a text field reads it without giving it input focus, and the arrow keys move on past it, also where the app already gave the field input focus, whatever **Start editing text fields** is. The field is being edited once you activate it, such as with Up Arrow + Down Arrow or Enter, or type into it. A new screen that opens with SandFly focus on a text field with input focus starts with the field being edited. In the keyboard phone keymaps, on a new screen where another item has SandFly focus, letters type into the text field with input focus, and the arrow keys go to it once you have typed. While you interact with a control, such as a slider, single arrow keys go to it. See [](#keyboards-text-field-editing).

Each keymap has its own arrow key commands and its own switch. In keymaps whose arrow keys move SandFly focus, such as the NVDA keymap, arrow key navigation is off by default; while it is on, the arrow keys run its commands instead.

### Desktop navigation {#keyboards-desktop}

In the NVDA, JAWS and Orca keymaps, in keymaps copied from them, and in keymaps whose **Keymap behavior** > **Keys without the SandFly key** is **Desktop navigation**:

- Down Arrow and Up Arrow move to the next and previous item. Left Arrow and Right Arrow move by character, and Ctrl with them by word. Ctrl + Home and Ctrl + End move to the first and last item. These shortcuts are the defaults of the NVDA, JAWS and Orca keymaps.
- Tab and Shift + Tab go to the next or previous item that can take input focus. In web content, they start from SandFly focus when it differs from input focus. When both are on the same web item, the page handles Tab and Shift + Tab in its own tab order. With **Start editing text fields** set to **On activation**, you can read past a text field and press Enter to edit it. See [](#keyboards-text-field-editing).
- Enter clicks the item with SandFly focus, unless it has input focus.
- Escape is Back.
- In a text field being edited, these keys go to the text field.

In browse mode, single letters move by element, as single letter navigation, quick navigation keys and structural navigation do in NVDA, JAWS and Orca.

Ctrl + Down Arrow and Ctrl + Up Arrow move to the next and previous paragraph. In the NVDA keymap, P and Shift + P also do, in browse mode. They are **Navigate to next paragraph, second key** and **Navigate to previous paragraph, second key** in **Keyboard shortcuts**, where you can change them or assign them in other keymaps.

#### Object navigation {#keyboards-object-navigation}

The **Object navigation** commands move SandFly focus through the items as the app arranges them, including containers that SandFly focus otherwise skips:

- **Move to containing object**
- **Move to first contained object**
- **Move to next object**
- **Move to previous object**

A container without a label is read as "Group" with its number of items.

#### Review cursor {#keyboards-review-cursor}

The review cursor reads the text on screen by line, word and character as it is laid out, top to bottom and left to right, without moving SandFly focus. Items side by side on screen are read as one line. The **Screen review** commands are:

- **Review previous line**, **Review current line**, **Review next line**
- **Review previous word**, **Review current word**, **Review next word**
- **Review previous character**, **Review current character**, **Review next character**
- **Review top line**, **Review bottom line**, **Review start of line**, **Review end of line**
- **Click at review cursor**, **Long click at review cursor**: click the item at the review cursor, or tap the screen there.
- **Move review cursor to SandFly focus**, **Move SandFly focus to review cursor**
- **Turn on review cursor**, **Turn off review cursor**
- **Recognize text on screen**: recognizes the text in a screenshot of the screen and shows it to review, including text that apps don't report. It needs Android 11 or later.

Review commands start where SandFly focus is, unless the review cursor is on. While the review cursor is on, and while recognized text is shown, these keys move and click the review cursor instead of reaching the app:

- Up Arrow and Down Arrow: previous and next line.
- Left Arrow and Right Arrow: previous and next character. With Ctrl: previous and next word.
- Home and End: start and end of the line. With Ctrl: top and bottom line.
- Page Up and Page Down: top and bottom line.
- Enter: click. Shift + Enter: long click.
- Escape: closes recognized text.

In the JAWS keymap, the review cursor works as the JAWS cursor; in the Orca keymap, as flat review. These commands have shortcuts in the NVDA, JAWS and Orca keymaps. In other keymaps, you can assign them in **Keyboard shortcuts**.

### Leave keys to apps {#keyboards-pass-keys}

Some apps use keys that SandFly also uses. These commands leave keys to the app:

- **Pass through to system**: the next key, or keys pressed together, that you press after the shortcut go to the app instead of SandFly. SandFly says "Ignoring next key press".
- **Pass keys without the SandFly key to this app**: the app shown gets every key pressed without the SandFly key, such as the arrow keys and the browse mode letters, until you run the command again in that app. SandFly says "Passing keys to" or "Not passing keys to" and the name of the app, and keeps the choice for each app. While the review cursor is on, it still takes its keys.
- **Turn SandFly keyboard input on or off**: every key goes to Android, shortcuts with the SandFly key too, until you press the shortcut of this command again. SandFly says "SandFly keyboard input off" or "SandFly keyboard input on". Keyboard input is on again when SandFly restarts.

The default shortcuts are:

| Keymap | Pass through to system | Pass keys without the SandFly key to this app | Turn SandFly keyboard input on or off |
| --- | --- | --- | --- |
| SandFly keymap | SandFly key + Shift + Escape | None | SandFly key + Shift + K |
| VoiceOver keymap | None | None | SandFly key + Shift + ; |
| NVDA keymap | SandFly key + F2 | SandFly key + Shift + Space | SandFly key + Shift + K |
| JAWS keymap | SandFly key + 3 | SandFly key + Shift + Z | SandFly key + Shift + K |
| Orca keymap | SandFly key + Backspace | SandFly key + Shift + A | SandFly key + Shift + ; |
| Keyboard phone keymap | SandFly key + P | SandFly key + Shift + Q | SandFly key + Shift + P |
| Keyboard phone single-key keymap | SandFly key + P | Shift + Q | SandFly key + Shift + P |
| Keyboard phone one-handed keymap | P | Q held | SandFly key + P |

These commands are in the **Activation** category. A script can also have SandFly pass every key to its app; turning SandFly keyboard input on again ends that. See [](#scripts).

#### Ctrl in apps {#keyboards-ctrl-in-apps}

Pressing Ctrl alone pauses speech, and SandFly keeps the press and release of Ctrl from apps, so that apps such as YouTube don't show their list of keyboard shortcuts. Shortcuts with Ctrl, such as Ctrl + C, still reach apps.

Apps that need Ctrl itself, such as remote desktop apps and Linux desktops, can get it. Go to **Keyboard shortcuts** > **Ctrl in apps** and check the apps, or run the **Ctrl in this app** command, unassigned by default, in the app. The command says "Ctrl goes to the app" or "Ctrl pauses speech only", or "No app in front" when no app is in front. In these apps, Ctrl alone still pauses speech. While SandFly keyboard input is off, Ctrl reaches every app.

#### Apps that take keys {#keyboards-apps-take-keys}

Apps can take keys from SandFly, such as remote desktop apps and apps that map keys to their own actions. They declare this in their manifest or ask for it while they run, for every key or only some, while they are in front or also while another app is. Keys an app takes go to Android without SandFly doing anything with them: no command runs and speech doesn't stop. The volume keys stay with SandFly unless the app names them.

SandFly says "Keyboard input to" and the name of the app when an app starts taking every key, and "SandFly keyboard input on" when it stops. While the device is locked, only an app in front takes keys.

- **Turn SandFly keyboard input on or off** stays with SandFly. Pressed while an app takes every key, it takes the keys back until the app asks again or comes to the front again. Pressed again, it gives them back to the app.
- **Keyboard shortcuts** > **Keyboard input to apps** lists the apps that ask for keys. Uncheck an app to keep keys from it.

For the API, see [](#api-keyboard-input).

### Hold a touch {#keyboards-touch-hold}

**Hold a touch on the focused item** puts a touch down on the middle of the focused item, as a finger would, and holds it down for as long as you choose. Use it for buttons that act while a finger stays on them, such as the voice message button of Telegram: recording runs while the touch is down, and the message is sent when the touch lifts. **Touch and hold** doesn't do this.

- Hold the keys down: the touch goes down and stays down while you hold them. Releasing the last key of the shortcut, such as V, lifts it; the SandFly key can be released first. SandFly says nothing.
- Press and release the keys within half a second: the touch stays down without the keys. SandFly says "Touch held". To lift it, press the shortcut again, Back or Escape. SandFly says "Touch lifted".

The default shortcut is SandFly key + V in the keyboard phone, single-key and BlackBerry keymaps, and V in the keyboard phone one-handed keymap; other keymaps have none. While a touch is held, other keys work as usual, and touch is passed through to the app over the whole screen. The touch lifts after 10 minutes, when the item is no longer on the screen, and when SandFly is suspended. Another touch sent to the screen, such as **Activate with a tap**, cancels it.

The command is in the **Activation** category, so you can also assign it to a gesture or add it to the SandFly menu; run that way, the touch stays down until you run the command again or press Back or Escape. It needs Android 11 or later; before that, and when the item isn't on the screen, SandFly says "Not available". When no item has focus, SandFly says "No item has focus".

### Keyboard phones {#keyboards-phones}

Keyboard phones are phones with a built-in keyboard that has letters, Shift, Alt and often Sym, but no Ctrl, Meta or arrow keys: the Unihertz Titan phones, the BlackBerry KEYone, KEY2 and KEY2 LE, and Zinwa phones such as the Q25. SandFly recognizes these phones and uses the **Keyboard phone keymap** on them. You can choose any keymap for keyboard phones on any phone.

- **Keyboard phone keymap**: the most used shortcuts are presses of keys that typing doesn't use, and work anywhere, text fields too. The SandFly key pressed alone moves to the next item, and Shift + the SandFly key to the previous item. Enter activates the item that SandFly focus moved to. Alt pressed twice plays or pauses media and answers calls. Alt + Shift held selects the next reading control. The other shortcuts are the SandFly key with a letter, such as SandFly key + J, I and K for reading controls, and T and B for the top and bottom of the screen.
- **BlackBerry keymap**: the keyboard phone keymap with keys similar to those of the BlackBerry 10 Screen Reader for an external keyboard, with the SandFly key in place of Ctrl. SandFly key + A reads from the top, and SandFly key + Shift + A from the focused item. SandFly key + Enter speaks the focused item. SandFly key + S pauses speech, and SandFly key + Shift + S hides or shows the screen. SandFly key + . says the title of the screen. SandFly key + Shift + T starts Quick Tasks; see [](#gestures-quick-tasks). The arrow keys, such as those of the Zinwa Q25 trackpad, move by the navigation setting with Right and Left, and choose the next and previous navigation setting with Up and Down. Shortcuts of the keyboard phone keymap on those keys move: long press to SandFly key + Shift + Enter, **Search on screen** to SandFly key + Shift + Space, **Open SandFly settings** to SandFly key + Shift + O, and **Describe image** to SandFly key + Z.
- **Keyboard phone single-key keymap**: single keys run commands, such as Space for the next item and Shift + Space for the previous item, H for the next heading, and J, L, I and K for reading controls. Single keys work outside text fields being edited. The SandFly key with any of these keys does the same anywhere, text fields too, so SandFly key + Space moves out of a text field. Shift + Z locks or unlocks touch. The SandFly key pressed twice turns browse mode on or off. In browse mode, letters move by element as in the SandFly keymap, such as B to the next button and K to the next link, and the SandFly key with a letter runs its shortcut outside browse mode, such as SandFly key + T for the top of the screen. See [](#keyboards-browse-mode).
- **Keyboard phone one-handed keymap**: for using the phone with one hand. Every shortcut is one key: pressed, pressed twice or held down for half a second, never two keys together. The keys are those of the keyboard phone single-key keymap, and a key held down does what Shift with the key does there, such as H for the next heading and H held for the previous heading, Del for Back and Del held for Home, and Enter held for a long press. Space moves to the next item. The SandFly key pressed twice moves to the previous item anywhere, text fields too, so it moves out of a text field. With Alt as the SandFly key, Space held moves to the previous item instead. The SandFly key held turns browse mode on or off. Z held locks or unlocks touch. Only **Turn SandFly keyboard input on or off**, SandFly key + P, and the SandFly keyboard commands in text fields need two keys. Single keys and keys held work outside text fields being edited.

In all four keymaps, and in other keymaps whose **Keymap behavior** > **Keys without the SandFly key** is **Keyboard phone keys**:

- Enter, pressed after SandFly focus moved to an item, activates that item. After you type, Enter goes to the app, so that it sends a message. Where SandFly focus is on the text field being edited, Enter goes to the app. On a text field that SandFly focus moved to, Enter activates the field, even where it has input focus.
- The commands that need browse mode in other keymaps work without it.
- Arrow key navigation is on by default. In the four keymaps, **Start editing text fields** is **On activation** by default. A press of a trackpad that sends Enter, such as on the Zinwa Q25, activates the item.
- With Alt as the SandFly key, Alt with a letter types its digit or symbol in a text field being edited.
- Shortcuts with Sym, Fn or Ctrl work in text fields too.
- SandFly key + L locks or unlocks touch in the keyboard phone and BlackBerry keymaps, Shift + Z in the keyboard phone single-key keymap, and Z held in the keyboard phone one-handed keymap. See [](#touch).
- SandFly key + V, and V in the keyboard phone one-handed keymap, holds a touch on the focused item, such as the voice message button of a messaging app. See [](#keyboards-touch-hold).
- SandFly key + Y spells the password field being edited, and SandFly key + C turns editing mode on or off. With Alt as the SandFly key, these are SandFly key + Shift + Space and SandFly key + Shift + Enter. See [](#keyboards-passwords) and [](#keyboards-editing-mode).

For the full list of shortcuts, see [](#appendix-keyboard-shortcuts).

#### The SandFly key on keyboard phones {#keyboards-phone-sandfly-key}

The keyboard phone keymaps and the BlackBerry keymap offer Sym, Ctrl, Right Shift, Fn, Right Alt, Alt and Meta as the SandFly key. By default, SandFly chooses a key that typing doesn't need on the phone:

- Ctrl, on Unihertz phones whose keyboard settings set the Fn key to work as Ctrl, except the Titan 2 Elite.
- Right Shift, on the Unihertz Titan 2 Elite, the Zinwa Q25 and BlackBerry phones with a right Shift key.
- Sym, on other phones with a Sym key.
- Alt, on phones without a Sym key, such as the first Unihertz Titan.

With Sym as the SandFly key, the symbol layer of the keyboard isn't available from Sym. On the Zinwa Q25, the key labelled Sym sends Right Alt. On the BlackBerry KEY2, Fn is the Speed key.

#### Physical keyboard settings in Typing {#keyboards-typing-settings}

**Typing** > **Physical keyboard** is shown while a physical keyboard is connected:

- **Letter keys press keypad buttons**: on keyboards whose letters carry numbers, as on BlackBerry, Unihertz and Zinwa phones where W, E and R are 1, 2 and 3, letter keys press the buttons of the lock screen PIN pad, the call keypad, where they play the keypad tones, and calculators, where the Alt characters of letters, such as + and -, press the operator buttons. On the lock screen, digit keys also press the PIN pad buttons, and Enter and Backspace press its Enter and Delete buttons. A letter or digit pressed before the PIN pad shows opens it and types the digit, or unlocks the device where no PIN is needed, as while Extend Unlock keeps it unlocked. Keys with a modifier, digit keys outside the lock screen, and keys typed into a text field, such as a lock screen password field, aren't taken. It's on by default, and shown only for such keyboards.
- **Enter sends messages**: in the message field of a messaging app, such as Messages, WhatsApp, Telegram, Signal or Slack, with text in it, Enter presses the Send button of the app. Shift + Enter and Alt + Enter go to the app, which types a new line. Where **Start editing text fields** is **On Tab or activation** or **On activation**, and while arrow key navigation is on, Enter on a message field that SandFly focus moved to activates the field instead of sending. It works with any physical keyboard, and is off by default. The Send key of a keyboard phone, such as the green call key of the Zinwa Q25, presses the Send button in the same message fields whether this setting is on or off. In those apps it also presses a Send button shown outside the field, such as the one for a voice message being recorded; elsewhere it goes to the phone as usual.
- **SandFly keyboard**: opens the list of keyboards in Android settings, where you turn on the SandFly keyboard. See [](#keyboards-sandfly-keyboard).
- **Held keys type**: what a key held down types with the SandFly keyboard.
- **Double-press characters**: what a key pressed twice types with the SandFly keyboard. See [](#keyboards-double-press).
- **Double space types a period**: with the SandFly keyboard, Space pressed twice after a word types a period and a space. Off by default.
- **Braille input**, **Braille key presses** and **Braille keys**: with the SandFly keyboard, six keys type braille cells. **Braille input** is off by default. See [](#keyboards-braille-input).
- **UEB contractions** and **Abbreviations**: with the SandFly keyboard, Space or Enter after an abbreviation types the text it stands for, such as today for td. **UEB contractions** is off by default. See [](#keyboards-abbreviations).
- **Auto-correct**, **Word suggestions**, **Next word suggestions**, **Speak suggestion**, **Enter types the spoken suggestion**, **Word list language** and **Delete learned words**: corrections and suggestions for the word being typed with the SandFly keyboard, and the words likely to come next. **Auto-correct**, **Word suggestions** and **Next word suggestions** are off by default. See [](#keyboards-word-suggestions).
- **Keyboard languages**: the languages that Ctrl + Space switches between with the SandFly keyboard. None by default. See [](#keyboards-languages).
- **Speak password characters**: with the SandFly keyboard, in password fields, SandFly says each character typed, deleted or passed over instead of "bullet". Off by default. See [](#keyboards-passwords).
- **Android physical keyboard settings**: opens the physical keyboard settings of Android, such as the keyboard layout.

### The SandFly keyboard {#keyboards-sandfly-keyboard}

The SandFly keyboard is an input method for physical keyboards. It shows no keys on the screen. Keys type as they do without it; the SandFly keyboard adds:

- Exact information about whether a text field takes what you type, so that single-key shortcuts and Enter in the keyboard phone keymaps work in the right places.
- Held keys that type the Alt character of the key or its capital letter.
- Shift pressed and released before a key, which types that key with Shift, as on BlackBerry keyboards. Shift pressed and released again before the key cancels it.
- Double presses that type other characters, such as G G for ğ, and a period for Space pressed twice.
- Abbreviations, including the Unified English Braille contractions, such as td for today.
- Braille input with six keys of the keyboard.
- Emoji search and a symbol list.
- Editing mode, in which single keys move the cursor and select, copy, cut and paste.
- Auto-correct and word suggestions.
- Several languages, which Ctrl + Space switches between.
- The characters of password fields, which Android gives screen readers only as bullets.

The SandFly keyboard isn't available on watches and TVs.

#### Turn on the SandFly keyboard {#keyboards-turn-on-sandfly-keyboard}

1. Connect the keyboard, or use the built-in keyboard of a keyboard phone.
2. In SandFly settings, open **Typing** > **Physical keyboard** > **SandFly keyboard**.
3. Turn on **SandFly keyboard** in the list of keyboards.
4. In a text field, switch to the SandFly keyboard with the keyboard switcher of Android, or with the **Switch keyboard** command, which switches to the next keyboard that is turned on. **Switch keyboard** needs Android 11 or later.

While the SandFly keyboard is in use, no on-screen keyboard shows.

#### Held keys {#keyboards-held-keys}

**Typing** > **Physical keyboard** > **Held keys type** sets what a printing key held down types with the SandFly keyboard:

- **Alt character**: the Alt character of the key, as on BlackBerry keyboards, or its capital letter where it has none. This is the default.
- **Capital letter**: its capital letter.
- **Repeated character**: the character, repeated, as without the SandFly keyboard.

The key types its own character first; when Android starts to repeat it, the SandFly keyboard puts the held character in its place.

#### Double presses {#keyboards-double-press}

**Typing** > **Physical keyboard** > **Double-press characters** lists keys and what each types when pressed twice with the SandFly keyboard, such as ğ for G, ö for O or ä for E. **Add a key** adds one: enter the character of the key in **Key**, and 1 to 16 characters in **Double press types**. Select a key for **Edit** or **Remove**. The list is empty by default.

The first press types the character of the key. A second press of the same key within 350 milliseconds, with no other key or cursor move between, puts the double-press characters in its place. After a capital, such as with Shift, the double press types the capital, such as Ğ. Keys not in the list type as usual.

With **Double space types a period** on, Space pressed twice after a letter or digit puts a period and a space in place of the first space.

Double presses don't apply in password fields.

#### Braille input {#keyboards-braille-input}

With **Typing** > **Physical keyboard** > **Braille input** on, six keys of the physical keyboard are braille keys, and the SandFly keyboard types braille with them. The cells go through the braille table and grade of the braille keyboard, so contracted braille works as on the screen. See [](#braille-keyboard-languages). Braille input is off by default.

**Braille keys** sets which keys are the dots:

- **Perkins layout: F D S J K L**, the default: F, D and S are dots 1, 2 and 3, and J, K and L are dots 4, 5 and 6, as on a Perkins brailler. A and semicolon are dots 7 and 8. With **One key at a time**, one hand can type with these keys too.
- **Left hand: Q W E A S D**: Q, W and E are dots 1, 2 and 3, and A, S and D are dots 4, 5 and 6.
- **Right hand: Y U I H J K**: Y, U and I are dots 1, 2 and 3, and H, J and K are dots 4, 5 and 6.

The keys are those of a US keyboard, whatever layout the keyboard types.

**Braille key presses** sets how a cell is typed:

- **Keys together**, the default: press the keys of a cell together. The cell is typed when the last of them is released.
- **One key at a time**: each braille key adds its dot to the cell, and SandFly says the dots, such as "dots 1 4". A key pressed again takes its dot away. Space types the cell; Space with no dots types a space. Backspace clears the cell, and SandFly says "No dots". Keyboards that don't register several keys at once, as on some keyboard phones, type braille this way.

Space types a space, and Backspace and Delete delete. Enter finishes the word typed in braille and starts a new line in fields with several lines, such as message fields; in other fields, such as search fields, it does what it does without braille input. With **Enter sends messages** on, Enter in a message field sends the message. Other keys finish the word typed in braille and then do what they do. Letter keys that aren't braille keys type their letters. Keys with Shift, Alt, Ctrl or another modifier go to the app and SandFly as without braille input.

**Turn braille input on or off**, in the **Text editing** category of commands, turns the setting on or off, and SandFly says "Braille input on" or "Braille input off". It has no default shortcut; assign it in **Keyboard shortcuts**.

Cells and words are spoken as **Braille keyboard echo** sets. See [](#typing-keyboard-echo). Braille input applies in text fields, not in number, phone and date fields.

#### Abbreviations {#keyboards-abbreviations}

With the SandFly keyboard, Space or Enter after an abbreviation puts the text it stands for in its place, and SandFly says the text. Punctuation can come between: td. followed by Space types "today. ".

- **Typing** > **Physical keyboard** > **UEB contractions**, off by default: the Unified English Braille contractions, typed with the letters of their cells. These are the alphabetic wordsigns, such as b for but, c for can and x for it; ch for child, sh for shall, th for this, wh for which, ou for out, st for still and en for enough; and the shortforms, such as td for today, abv for above and brl for braille. A contraction cell within a shortform is typed as its letters: sch for such, shd for should, themvs for themselves. Contractions with cells that aren't letters, such as dots 5-6 + n for -ation, can't be typed. The shortforms bet, ben and alt are left out, as they are words of their own.
- **Typing** > **Physical keyboard** > **Abbreviations** lists abbreviations you add. **Add an abbreviation** adds one: enter 1 to 32 letters in **Abbreviation**, and up to 500 characters on one line in **Text**. Select one for **Edit** or **Remove**. Your abbreviations come before the UEB contractions. To keep a contraction from expanding, add it with itself as its text, such as st for st.

An abbreviation typed in lowercase expands as it is. One typed with a capital first letter expands only at the start of a sentence, with a capital: B for But. Abbreviations typed in capitals, such as TD, stay as typed. An abbreviation expands only after a space, an opening quote or bracket, or at the start of the text, so e.g. and 4th stay as typed. Wordsigns and shortforms take 's, 'd, 'll, 're and 've: y'll for you'll, x's for it's.

To undo an expansion, press Backspace straight after it. The abbreviation comes back as typed, with the space, and SandFly says "td, expansion undone".

With **Speak suggestion** on, the keyboard says the text of an abbreviation while you type it. **Auto-correct** leaves abbreviations as typed. Abbreviations aren't used in password, email address, web address and number fields, nor in fields marked for no suggestions.

#### Search emoji and choose symbols {#keyboards-emoji}

**Search emoji** and **Choose a symbol** open a list in the text field being edited:

1. Run **Search emoji** or **Choose a symbol**. SandFly says "Emoji search" or "Symbols". The characters you chose most recently come first.
2. Type words of the name of the character, such as "thumbs up". Each typed word must start a word of the name. Emoji names are in the language of your phone.
3. Press the arrow keys, or Tab and Shift + Tab, to move through the matches. SandFly reads each match with its position, such as "1 of 5".
4. Press Enter to type the character.

Alt + Space switches between emoji search and the symbol list. Backspace deletes the last letter typed, and closes the list when nothing is typed. Back or Escape closes the list. If the SandFly keyboard isn't in use in a text field, the commands say "Needs the SandFly keyboard in a text field".

In the keyboard phone keymaps, **Search emoji** is SandFly key + O, and **Choose a symbol** is Alt + Space while editing. On the Zinwa Q25, Alt + Space opens the symbol list too. Where the SandFly key is Alt, SandFly key + O types a character in a text field; press Alt + Space, then Alt + Space again for emoji search. In other keymaps, you can assign them in **Keyboard shortcuts**, in the **Text editing** category.

#### Editing mode {#keyboards-editing-mode}

**Turn editing mode on or off** turns on editing mode in the text field being edited. SandFly says "Editing mode on". In editing mode, single keys move the cursor and edit instead of typing, and SandFly reads the moves:

- J and L, or Left Arrow and Right Arrow: previous and next character.
- I and K, or Up Arrow and Down Arrow: previous and next line.
- U and O: previous and next word.
- Alt + J and Alt + L: start and end of the line. Alt + I and Alt + K: start and end of the text.
- T and B: start and end of the text.
- Home and End: start and end of the line. With Ctrl: start and end of the text.
- Shift with a move selects. S starts selecting, and SandFly says "Selecting"; press S again to stop.
- A selects all, C copies, X cuts, V pastes.
- Z undoes, Shift + Z redoes.
- R reads the selection, or the line if nothing is selected.
- Delete keys delete.
- Enter, Escape or Back turns editing mode off.

Other keys that type do nothing in editing mode. In a password field, R says "Not read in password fields", and C copies without saying the text. Editing mode needs the SandFly keyboard. In the keyboard phone keymaps, its shortcut is SandFly key + C, or SandFly key + Shift + Enter with Alt as the SandFly key.

#### Auto-correct and word suggestions {#keyboards-word-suggestions}

The SandFly keyboard can correct the word you type and suggest words for it. Both are off by default, in **Typing** > **Physical keyboard**:

- **Auto-correct**: when you type Space, punctuation or Enter after a misspelled word, the correction goes in its place, and SandFly says it, such as "receive, corrected". Words that start with a capital in the middle of a sentence, words with capitals after the first letter, and words typed in capitals are left as typed. Words spelled right, such as gestures and swipes, are left as typed. English i, im and dont become I, I'm and don't.
- **Word suggestions**: while you type a word, Up Arrow and Down Arrow go through corrections and longer words that start with what you typed, such as "keyboard, 1 of 8" for "keyb". On the Zinwa Q25, the trackpad sends these keys. Enter, or a trackpad click, types the suggestion with a space; Space or punctuation types it followed by that character. Back or Escape closes the list and keeps the word as typed. Any other key closes the list and does what it does, so Backspace deletes a letter and a letter types. While no word is being typed, after Space, punctuation or a cursor move, Up Arrow and Down Arrow move in the text as before.
- **Next word suggestions**: after a word and a space, or at the start of a sentence, the commands **Next word suggestion**, **Previous word suggestion** and **Type word suggestion**, and the **Word suggestions** reading control, go through the words most likely to come next, such as "you" after "thank". **Type word suggestion** types the word with a space. Up Arrow and Down Arrow still move in the text there. It applies while **Word suggestions** is on, and needs the context model of the language, which comes with the downloaded dictionary: set **Typing** > **Spelling** > **Spell checker** to **Downloaded dictionary** and choose **Download dictionary**. The context model stays after you choose another spell checker. Without it, SandFly says "No suggestions".

**Speak suggestion**: while you type a word, the keyboard says, at a lower pitch, the correction that Space would type, such as "receive, correction", or else the first word suggestion, such as "keyboard" for "keyboa". Type on to keep the word, press Down Arrow for other suggestions, or Space to take the correction. The next key stops it. Choose when it is said:

- **Immediately**: after each key, right after the keyboard echo of the key, or at once with keyboard echo off.
- 0.25 to 3 seconds: when you stop typing within the word for that long. 1 second is the default.
- **Off**: never.

It applies while **Auto-correct** or **Word suggestions** is on.

**Enter types the spoken suggestion**, off by default: after a correction or suggestion is spoken, Enter types it with a space, until you type on or move the cursor. On the Zinwa Q25, a trackpad click sends Enter, so a click types it. A second Enter goes to the app, such as to send a message. Down Arrow then opens the list at the suggestion after the one spoken. With the switch off, Enter goes to the app as before, and the first Down Arrow opens the list at its first suggestion, the first Up Arrow at its last.

A trackpad swipe sends two or more arrow presses; in the list, presses in the same direction less than 0.1 seconds apart move once.

To undo a correction, press Backspace straight after it. SandFly says the word as you typed it, such as "recieve, correction undone", and the word is never corrected again.

Words you type and choose rank higher in suggestions. These learned words, and the words whose correction you undid, are kept on the phone only, for each language. **Delete learned words** deletes them after you confirm. Nothing is learned in password fields or in fields that turn off learning, such as private browsing.

**Word list language** sets the language of the words: **System language**, the default, or one of English (US), English (UK), German, Spanish, French, Portuguese (Brazil), Portuguese (Portugal), Hungarian, Turkish, Russian, Ukrainian and Arabic, each listed by its own name, such as Deutsch. Without a word list for the system language, nothing is corrected or suggested until you choose one. Corrections take the keys of your keyboard layout into account: a letter typed for the key next to it is corrected first. A letter typed without its accent, such as fur for für, is corrected too.

**Typing** > **Spelling** has the spell checker settings, which apply to the SandFly keyboard, proofreading, the braille keyboard and the handwriting keyboard, with or without a physical keyboard. **Spell checker** sets what decides whether a word is spelled right: **Android spell checker**, the default, which is the spell checker chosen in Android's settings, such as Gboard's; **Downloaded dictionary**, a Hunspell dictionary of 0.5 to 9 MB that you download in SandFly; or **Off**, where only the word list decides. Most Android spell checkers accept every word typed with another keyboard: Gboard's checks only while Gboard is the current keyboard, and Samsung's accepts every word. SandFly checks this with a made-up word and doesn't use such a checker; the word list decides instead. **Spell checker language** sets the language checked: **Word list language**, the default, or one of the word list languages, such as English (UK) on a phone set to English (US). With **Downloaded dictionary**, choose **Download dictionary**, which shows the language and size before it downloads; until then, spelling isn't checked. With the dictionary comes a context model of the language, 1 to 2 MB, which ranks corrections by the word before them, whichever spell checker is chosen. **Delete dictionary** deletes both. With **Downloaded dictionary**, the dictionary also finds misspelled words for the **Proofread** reading control, typo hints and the suggestions menu, also in the braille keyboard, and the handwriting keyboard puts a word spelled right first among its readings; otherwise they use Android's spell checker or none, as before. Nothing is downloaded otherwise.

Auto-correct and word suggestions aren't used in password, email address, web address and number fields, nor in fields marked for no suggestions.

The braille keyboard has word suggestions from the same word lists, with a setting of its own; see [](#braille-keyboard-suggestions).

Without arrow keys, use the commands **Next word suggestion**, **Previous word suggestion** and **Type word suggestion**, in the **Text editing** category. They have no default shortcuts: assign them in **Keyboard shortcuts**, where **Only while editing** keeps the keys for typing elsewhere, or assign them to gestures. **Type word suggestion** types the suggestion said last, or the first suggestion for the word typed. With touch, add the **Word suggestions** reading control, in the **Actions for current item** group of **Reading controls**: while a word is typed, swipe up or down to go through the suggestions, and double-tap to type the one SandFly said. It is off by default and needs Android 11 or later.

#### Keyboard languages {#keyboards-languages}

To type in more than one language with the SandFly keyboard, check two or more languages in **Typing** > **Physical keyboard** > **Keyboard languages**. The languages are those of the word lists.

While the SandFly keyboard types in a text field, Ctrl + Space switches to the next of these languages, and Ctrl + Shift + Space to the previous one. SandFly says the name of the language, such as "Español". The language becomes the **Word list language**, so auto-correct and word suggestions use its words, and so does the spell checker while **Spell checker language** is **Word list language**.

On Android 14 and later, the SandFly keyboard has one entry for each of these languages in the keyboard switcher of Android, and the physical keyboard layout changes with the language. A **Word list language** that isn't checked changes to the first language checked. For a keyboard without a layout of its own, Android chooses the layout of the language, such as Spanish for Español. To choose another, open **Typing** > **Physical keyboard** > **Android physical keyboard settings**, select the keyboard, and choose a layout for each language of the SandFly keyboard. Choosing a language of the SandFly keyboard in the keyboard switcher of Android changes the language too. On earlier versions of Android, the layout set in Android settings stays the same for every language.

With fewer than two languages checked, with another keyboard in use, and in the apps in **Keyboard shortcuts** > **Ctrl in apps**, Ctrl + Space goes to the app and Android as before. A shortcut of Ctrl + Space in your keymap comes first, and where Ctrl is the SandFly key, Ctrl + Space is a SandFly key shortcut. The commands **Next keyboard language** and **Previous keyboard language**, in the **Text editing** category, do the same as Ctrl + Space and Ctrl + Shift + Space. They have no default shortcuts: assign them in **Keyboard shortcuts**, or assign them to gestures. They work while the SandFly keyboard is the keyboard in use, also outside text fields.

#### Password fields {#keyboards-passwords}

Android gives screen readers only bullets for the text of a password field, so SandFly says "bullet" for each character. The SandFly keyboard reads the text of the field it types into, and SandFly can say the characters in two ways.

**Typing** > **Physical keyboard** > **Speak password characters**, off by default: in a password field being edited with the SandFly keyboard, SandFly says:

- Each character typed, such as "capital P", "at" or "1". Characters are named as in other text fields, and capital letters follow **Verbosity** > **Capital letters**.
- Each character deleted with Backspace or Delete, such as "a deleted".
- The character the cursor passes over with Left Arrow or Right Arrow, the trackpad or editing mode.
- For a key held down for its Alt character, the character and the one it replaced, such as "at replaced a".

Text pasted or filled in, a cleared field, a selection and moves over more than one character are spoken as before, with bullets.

**Spell the password field**, in the **Text editing** category of commands, spells the whole text of the password field being edited, each character with its position, such as "1 capital P, 2 a, 3 at, 4 1". Capital letters are always said as "capital". It works whether **Speak password characters** is on or off. In a text field that isn't a password field, it says "Not a password field"; without the SandFly keyboard in a text field, "Needs the SandFly keyboard in a text field". In the keyboard phone keymaps, its shortcut is SandFly key + Y, or SandFly key + Shift + Space with Alt as the SandFly key. In other keymaps, assign it in **Keyboard shortcuts**. You can also assign it to a gesture or add it to the SandFly menu.

Password characters are spoken only in these two ways. They aren't kept for **Repeat last spoken phrase**, **Spell last spoken phrase**, **Copy last spoken phrase** or **Speech history**, and SandFly logs only how many characters a field has.

Standard Android text fields give the SandFly keyboard their text, and so do most apps. Where an app gives none, SandFly says "bullet" as before, and **Spell the password field** says "Password field text not available".

### Other keyboard settings {#keyboards-other-settings}

- **Typing** > **Keyboard echo** > **Physical keyboard** sets what SandFly says as you type on a physical keyboard. See [](#typing).
- Every key on a physical keyboard stops speech, except modifier keys such as Shift, Caps Lock, Num Lock, Scroll Lock and the volume keys. **Speech** > **Interrupt speech when typing** sets when typed characters stop speech, and **Speech** > **Interrupt speech on Enter** whether Enter does. Ctrl pressed alone pauses or resumes speech. See [](#speech-stop).
- With a physical keyboard connected the first time SandFly starts, the keyboard tutorial opens instead of the touch tutorial. When you open the tutorial later with a keyboard connected to a device with a touch screen, SandFly offers **Touch tutorial** and **Keyboard tutorial**. See [](#getting-started).

### NVDA Remote {#keyboards-nvda-remote}

NVDA Remote connects SandFly to NVDA on a Windows computer through an NVDA Remote relay server, the same way as NVDA's Remote Access and the NVDA Remote add-on. NVDA on the computer can control the phone, or the phone can control the computer. The settings are in **NVDA Remote** in the main SandFly settings.

NVDA Remote works between this phone and NVDA. It doesn't connect two phones; for that, see [](#pro-remote).

#### Connect to a computer {#keyboards-nvda-remote-connect}

1. On the computer, connect NVDA's Remote Access or the NVDA Remote add-on to a relay server with a key. To control the phone from the computer, choose the mode that controls another computer. To control the computer from the phone, choose the mode that allows the computer to be controlled.
2. On the phone, go to **NVDA Remote**.
3. Set **Relay server** and **Port** to the server and port that NVDA uses.
4. Set **Channel key** to the key that NVDA uses.
5. Set **Mode** to **Computer controls this phone** or **This phone controls the computer**.
6. Choose **Connect**.

SandFly says "Connected to NVDA Remote", and "Computer connected" when NVDA is in the channel. While NVDA Remote runs, a notification shows its state, with **Disconnect**. To end the session, choose **Disconnect** in the notification or in **NVDA Remote**.

A computer that runs its own server in NVDA works the same way: set **Relay server** to the address of the computer and **Port** to the port of its server.

The commands **Connect or disconnect NVDA Remote** and **Switch NVDA Remote input between phone and computer** are in the **SandFly** category in **Commands**. They have no gestures or keys by default. See [](#commands).

#### NVDA Remote settings {#keyboards-nvda-remote-settings}

- **Connect**: connects with the settings below. While NVDA Remote runs, it is **Disconnect**.
- **Relay server**: the host name or address of the relay server. The default is `nvdaremote.com`.
- **Port**: the port of the relay server. The default is 6837.
- **Channel key**: the key of the channel, the same as in NVDA. The key is kept on this phone only: exported settings, settings sync and settings profiles leave it out.
- **Mode**: **Computer controls this phone** or **This phone controls the computer**.
- **Connect when SandFly starts**: connects when SandFly starts, with a channel key set.

Changes apply the next time NVDA Remote connects.

#### Security {#keyboards-nvda-remote-security}

SandFly connects to the relay server with TLS. When Android trusts the certificate of the server for its name, SandFly connects. Otherwise SandFly sends nothing and shows **Untrusted certificate** with the SHA-256 fingerprint of the certificate. **Trust and connect** keeps the fingerprint for that server and port and connects. Later connections to that server connect while its certificate has the same fingerprint; a different certificate shows the dialog again.

The relay server reads what it passes on: speech, keys and clipboard text reach it as plain text. Use a relay server that you trust.

When the connection drops, SandFly connects again, after 1 second at first and up to 5 minutes later, and at once when the phone changes networks. An error from the relay server ends the session. An error that another client sends through the server doesn't.

#### The computer controls this phone {#keyboards-nvda-remote-controlled}

When NVDA sends its keys to the phone, each key works as a key of a keyboard on the phone. SandFly keyboard shortcuts work with the keymap chosen in **Keyboard shortcuts**. Keys that SandFly doesn't use go to the text field with input focus:

- On Android 13 and later, every key goes to the text field, so arrow keys, Backspace, Delete, Enter and shortcuts such as Ctrl+A work there.
- On Android 12 and earlier, only characters, Backspace, Delete and Enter work in the text field.
- Outside a text field, Enter activates the item with SandFly focus, and Escape goes back.

Characters are typed as on a US keyboard.

What SandFly speaks is sent to NVDA, which speaks it with its own voice. SandFly still speaks on the phone too. Clipboard text that NVDA sends replaces the clipboard of the phone, and SandFly says "Clipboard set from the computer".

Keys from NVDA run only some SandFly commands. A command counts as run from NVDA when a key from NVDA runs it, or when it runs within 2 seconds of a key from NVDA and nobody touched the phone or used its keyboards since, such as a menu item activated with Enter. NVDA can run:

- The commands in the categories **Navigation**, **Navigation setting**, **Object navigation**, **Screen review**, **Swipes on item**, **Activation**, **Scrolling**, **Navigate by text**, **Navigate by element**, **Tables**, **Web**, **Reading**, **Text editing**, **System actions**, **Media and volume** and **Notifications**, except the commands in them that change settings, translate, record audio, start voice commands, lock the screen, restart or power off the phone, or open the accessibility button, magnification or color inversion.
- **Pause or resume speech**.

Every other command is refused, and SandFly says "Not available from NVDA Remote": the commands that change SandFly settings, scripts, macros, custom menus, gesture, settings and voice profiles, Quick Settings tiles, app shortcuts and other commands that use Shizuku, descriptions, braille, developer commands, pausing and turning off SandFly, and the NVDA Remote commands. Scripts don't get keys from NVDA.

#### This phone controls the computer {#keyboards-nvda-remote-controls}

When the computer is in the channel, input goes to the computer. The keys of keyboards connected to the phone go to NVDA as the keys of a Windows keyboard, so NVDA keyboard commands work, with the NVDA key set on the computer. The keys of the phone itself, such as the volume keys, Back, Home and the power key, stay on the phone.

These commands, from gestures, keys or braille displays, send keys to the computer:

| Command | Keys |
| --- | --- |
| **Next item** | Down Arrow |
| **Previous item** | Up Arrow |
| **Next by navigation setting** | Right Arrow |
| **Previous by navigation setting** | Left Arrow |
| **Next container** | Tab |
| **Previous container** | Shift+Tab |
| **Activate** | Enter |
| **Touch and hold** | Applications |
| **Back** | Escape |
| **Home** | Windows |
| **Scroll forward** | Page Down |
| **Scroll back** | Page Up |
| **Focus on first item on screen** | Ctrl+Home |
| **Focus on last item on screen** | Ctrl+End |
| **Pause or resume speech** | Ctrl |

Other commands run on the phone, and so do commands that scripts and macros run.

What NVDA speaks, SandFly speaks. Where NVDA changes the language, SandFly speaks that part in that language, when the text-to-speech engine has a voice for it. Text that NVDA spells is spelled a character at a time. NVDA's beeps, such as those of progress bars, play on the phone.

**Switch NVDA Remote input between phone and computer** keeps keys and gestures on the phone, or sends them to the computer again. Keys held down on the computer are released when input switches to the phone. The keyboard shortcut of an NVDA Remote command stays on the phone, and so does the SandFly key when one of those shortcuts uses it.

#### Limitations {#keyboards-nvda-remote-limitations}

- NVDA Remote and SandFly Pro remote control don't run at once. NVDA Remote doesn't connect during remote control, and disconnects when remote control starts.
- Braille isn't sent: NVDA's braille display text doesn't reach the phone, and SandFly's doesn't reach NVDA.
- SandFly's sounds and vibrations aren't sent to NVDA. NVDA's sound files, such as the sound of browse mode, don't play on the phone.
- Touches on the screen of the phone aren't sent to the computer.
- Pausing speech on the computer stops speech on the phone.
- Ctrl+Alt+Delete from NVDA does nothing on the phone.
- The phone doesn't run a relay server itself.
