## Braille {#braille}

SandFly has an on-screen braille keyboard for typing in six-dot or eight-dot braille, braille commands that run SandFly commands from braille cells typed on the screen, and support for refreshable braille displays connected through Bluetooth or USB, or provided by another app.

To open the braille settings, go to **Braille** in SandFly settings. The screen has:

- **Braille display**: see [](#braille-displays).
- **Braille keyboard**: see [](#braille-keyboard). If the device can't track five or more fingers at once, the item is unavailable, with the summary "Your device doesn’t support braille keyboard", unless a braille display is connected.
- **Braille notes**: see [](#braille-notes).
- **Braille commands**: see [](#braille-commands).
- **Braille dictionary** and **Symbol dictionary**: see [](#braille-dictionaries).

Keyboard echo for the braille keyboard and for braille displays is set in **Typing** > **Keyboard echo**. See [](#typing).

### Braille keyboard {#braille-keyboard}

The braille keyboard is an input method, **SandFly braille keyboard**, that covers the screen with six or eight dots. You type a braille cell by touching its dots at the same time, and you use swipes to add spaces, delete, move the cursor and more.

#### Set up the braille keyboard {#braille-keyboard-set-up}

1. Go to **Braille** > **Braille keyboard** > **Set up braille keyboard**.
2. On Android 13 and later, choose **Turn on**. On earlier versions, choose **Settings**, and turn on **SandFly braille keyboard** in the Android keyboard settings.
3. Open a text field. In the keyboard, choose the button that switches keyboards, usually in the bottom-right corner, and choose **SandFly braille keyboard**.

Once the keyboard is turned on, the first item is **How to use braille keyboard**, which shows step 3.

The **Switch to braille keyboard** command, in the **Braille** group of **Commands**, changes to the braille keyboard from any keyboard. On Android 13 and later, it turns on the braille keyboard first if it is off. By default, a two-finger double-tap and hold runs it. It requires Android 11 or later. See [](#commands).

The first time the keyboard opens, a tutorial starts. To open the keyboard without it, choose **Skip tutorial** on the first page.

#### Hold the device {#braille-keyboard-hold}

You can type in five ways, set in **Braille** > **Braille keyboard** > **Layout**:

- **Adapt to how you hold the device**: SandFly uses screen-away mode while you hold the device up with the screen facing away from you, and tabletop mode while it lies flat. This is the default on phones.
- **Screen-away mode**: hold the device with the screen away from you, and type with the fingers of both hands on the back edges.
- **Tabletop mode**: lay the device flat on a table in front of you. This is the default on tablets.
- **Slate and stylus mode**: hold the device upright with the screen facing you, or lay it flat. The dots are in two columns down the screen: 4, 5 and 6 on the left and 1, 2 and 3 on the right, from top to bottom, as a cell is written with a slate and stylus. With eight-dot braille, dot 8 is under dot 6 and dot 7 under dot 3.
- **Reverse slate and stylus mode**: as slate and stylus mode, with 1, 2 and 3 on the left and 4, 5 and 6 on the right, as a cell is read.

In the slate and stylus modes, the dots stay where they are drawn on the screen as displayed: they don't turn with the device, calibration and dot tracking don't move them, and swipes go the way they look on the screen. Cells are built one dot at a time, and the keyboard uses the one-handed gestures; see [](#braille-keyboard-type).

SandFly keeps the dots under your fingers whichever way you hold the device, with auto-rotate on or off. See [](#braille-keyboard-orientation).

#### Type braille {#braille-keyboard-type}

Touch the dots of a cell at the same time, then lift your fingers. SandFly types the character and reads it, as set in **Typing** > **Keyboard echo** > **Braille keyboard**.

With **Braille** > **Braille keyboard** > **Include all pressed dots** on, each dot that you touch is part of the cell, even if you lift it before you touch the other dots. It's on by default.

With **Braille** > **Braille keyboard** > **Separate overlapping chords** on, you can put down the next cell before every finger of the cell before it has lifted: a finger that goes down after a finger of the cell lifted starts the next cell, and the cell before is typed when its last finger lifts. While **Include all pressed dots** is on, only a finger on a dot that a lifted finger of the cell used starts the next cell; other fingers still join the cell. Cells whose fingers are all down at the same moment become one cell. It's on by default.

With **Braille** > **Braille keyboard** > **Build cells one dot at a time** on, a touch adds its dots to the cell instead of typing it, and SandFly says the dots, such as "dots 1 4". Touching a dot again takes it away. Swipe right, the default space gesture, to type the cell; with no dots, it types a space. Swipe left, the default delete gesture, to clear the cell; SandFly says "No dots". Any other gesture types the cell before it acts. It's off by default. With a slate and stylus mode, cells are always built this way.

With a slate and stylus mode, or **Build cells one dot at a time** on, the keyboard uses **Braille** > **Braille keyboard** > **One-handed gestures** in place of its other gestures, as only one hand is on the screen. They start as the default swipes of one, two and three fingers. Four-finger swipes up, down, right and left switch to the next braille table, switch to the next braille mode, start or stop dictation and search emoji. The other actions of gestures with held dots, such as moving by word or line, selecting, cutting, copying and pasting, are unassigned: assign them on the **One-handed gestures** screen, which takes swipes of up to four fingers.

The braille keyboard has its own gestures. The most common, with the default gestures:

| Gesture | Action |
| --- | --- |
| Swipe right | Add a space |
| Swipe left | Delete |
| Swipe up | Move the cursor backward |
| Swipe down | Move the cursor forward |
| Two-finger swipe right | Add a new line |
| Two-finger swipe left | Delete a word |
| Two-finger swipe up | Submit text |
| Two-finger swipe down | Hide keyboard |
| Three-finger swipe up | Help and other options |
| Three-finger swipe down | Switch to next keyboard |
| Three-finger swipe right or left | Switch to next or previous granularity |

Gestures that start with held dots, such as holding dot 4, 5 or 6 and swiping up or down, move by line, word or character and select text. Holding dot 4 and swiping with three fingers cuts, copies, pastes or selects all, and holding dot 4 and swiping right starts or stops dictation; see [](#braille-keyboard-dictate). Holding dots 4, 5 and 6 and swiping runs these actions:

| Gesture | Action |
| --- | --- |
| Hold dots 4, 5 and 6, swipe up | Lock or unlock orientation |
| Hold dots 4, 5 and 6, swipe down | Switch to next braille table |
| Hold dots 4, 5 and 6, swipe right | Search emoji |
| Hold dots 4, 5 and 6, swipe left | Next braille mode |

Holding dots 5 and 6 and swiping moves through the autocomplete suggestions of the app, or word suggestions; see [](#braille-keyboard-suggestions).

Each gesture with held dots also works with the matching dots of the other hand, such as dots 1, 2 and 3 for dots 4, 5 and 6. A swipe counts when it goes up to about 35 degrees off the horizontal or vertical.

One to three dots count as held when they stay down, with no finger added or lifted, for the time set in **Braille** > **Braille keyboard** > **Dot hold delay**, from 250 ms to 1500 ms. Held dots vibrate and type nothing. With a shorter delay, gestures with held dots start sooner, but a dot that you press for longer than the delay is held instead of typed. The default, **System default**, is the **Touch & hold delay** of Android's accessibility settings.

**Braille** > **Braille keyboard** > **Minimum swipe distance** sets how far a finger must move for a swipe, from 3 mm to 15 mm. The default is 5 mm. A finger that moves 5 mm or less, and isn't a swipe, types its dot. With a shorter distance, short quick movements are swipes instead of dots. With a longer distance, a finger that moves more than 5 mm but less than the distance types nothing.

**Braille** > **Braille keyboard** > **Swipe sensitivity**, from 1 to 9, sets how slow and how far off straight a swipe can be. At the default, 5, a swipe is faster than 45 mm per second and goes up to about 35 degrees off the horizontal or vertical. Higher values take slower and more diagonal movements as swipes; lower values need faster and straighter ones. Both settings also apply to braille commands.

The three-finger swipe up opens **Braille keyboard options**: **Switch to next language**, **Switch to** contracted or uncontracted **braille**, **Update dot positions**, **Place dots one at a time**, **Review gestures**, **Open tutorial** and **Settings**.

In fields with no action of their own or a send action, such as the message fields of Telegram, WhatsApp and Messages, Submit text presses the send button next to the field, and, with **Keep the keyboard open after sending** on, the braille keyboard stays open for the next message. In other fields, or when there is no send button, Submit text carries out the action of the field, such as search or next, or presses Enter, and hides the braille keyboard, so that focus can move on.

When you swipe to another control before the braille keyboard opens, SandFly moves focus back to the text field before each command, so cursor movement and editing apply to the text field.

#### Change the braille keyboard gestures {#braille-keyboard-gestures}

1. Go to **Braille** > **Braille keyboard** > **Gestures**.
2. Choose a group: **Basic controls**, **Cursor movement**, **Text selection and editing** or **Proofreading**.
3. Choose an action, then choose **Change gesture**, **Reset to default** or **Remove gesture**.
4. For **Change gesture**, the braille keyboard opens. Perform the new gesture, then perform it again to confirm. To cancel, swipe down with two fingers.
5. A dialog offers the mirrored gesture for the action too. Choose **Use mirrored gesture** or **Skip**.

A swipe from a dot, such as **Swipe right from dot 4**, is a one-finger swipe that starts where a tap types that dot. To give one to an action, choose the action, then **Swipe from a dot**, then the direction, such as **Swipe right**, and the dot, such as **Swipe right from dot 4**. If the gesture runs another action or command, SandFly asks whether to replace it. Swipes from a dot have no action until you give them one. A swipe from a dot that has an action runs it instead of the swipe alone; the swipe alone keeps its action from the other dots. This also applies to the one-handed gestures and in braille commands.

If the gesture runs another action, SandFly announces the action; perform the gesture again to replace it. **Reset all gestures** gives every action its default gesture back, and takes the SandFly commands off the gestures.

Any swipe of one to four fingers, swipe from a dot, or swipe of one to three fingers while holding dots of the other hand, can also run any SandFly command, on the braille keyboard and on braille commands. Give a command a gesture in either place:

- **Braille** > **Braille keyboard** > **Gestures** > **SandFly commands**: choose **Add command**, choose the command, then perform the gesture twice. Choose a command in the list to change its gesture, give it a swipe from a dot, change its command, or remove it.
- **Commands** > a command > **Braille gestures**: choose **Add braille gesture** and perform the gesture on braille commands, which open for it. See [](#commands).

A gesture given a command no longer runs the braille keyboard action it had. With a slate layout or **Build cells one dot at a time** on, the one-handed gestures have commands of their own.

#### Update dot positions {#braille-keyboard-dot-positions}

SandFly places the dots where your fingers land when you update the dot positions. The positions are saved for each layout.

- Hold six fingers on the screen (eight with eight-dot braille) for 2 seconds.
- Or choose **Update dot positions** in **Braille keyboard options**, and follow the steps for each hand.
- Or choose **Place dots one at a time** in **Braille keyboard options**. SandFly announces "Place dot 1". Hold one finger where dot 1 goes until SandFly announces the next dot, then do the same for each dot up to dot 6, or dot 8 with eight-dot braille. A place too close to a dot placed before is refused, and SandFly announces the same dot again. After the last dot, the new positions are used and saved. Swipe to cancel; the dots keep their positions. If the dots aren't in braille order, such as dot 4 above dot 1 where the layout has it beside dot 1, the dots keep their positions. This isn't available with the slate layouts.
- With **Braille** > **Braille keyboard** > **Update dot positions with one hand, then the other** on, hold three fingers of one hand on the screen for at least 0.4 seconds, then put down the three fingers of the other hand and keep all six still for 0.65 seconds. Either hand can go first. With eight-dot braille, use four fingers of each hand. Six fingers that land together, or that lift sooner, type a cell. This works only while **Include all pressed dots** is off, which isn't the default. The setting is on by default.

With **Braille** > **Braille keyboard** > **Update dot positions while typing** on, each typed cell moves the dots a little toward where your fingers land, so the dots follow hands that shift while you type. The positions are saved and used the next time. The setting is on by default.

- A touch moves the dots only when it is clearly closer to its own dot than to any other. When a finger has shifted far enough to type the wrong dot, update the dot positions instead.
- The dots don't move off the screen, closer together than one dot width, or into an order that changes their dot numbers.
- Only typed cells move the dots. Gestures, holds and the tutorial don't.

#### Dots that follow how you hold the device {#braille-keyboard-orientation}

SandFly records how you last held the device up, the whole time the screen is on, as auto-rotate does.

- In screen-away mode, the dots follow how you hold the device.
- In tabletop mode, laying the device flat keeps the side that you held it up with, even from before the keyboard opened, and turning it on the table turns the dots with it.
- On a phone, the dots turn when the charging port moves to your other side. After a quarter turn in between, SandFly announces "Charging port toward you" or "Charging port away from you".
- On a tablet or an unfolded foldable, the dots turn by quarter turns, including upside down.

SandFly announces where the charging port is when the mode changes and after each turn, such as "Tabletop mode, charging port on the left".

To keep the dots facing the way they are, hold dots 4, 5 and 6 and swipe up. SandFly announces "Orientation locked". Do the same again to unlock. There is a lock for each screen size and mode, so you can lock a foldable one way when it's folded and another way when it's unfolded.

You can also set the locks in **Braille** > **Braille keyboard** > **Orientation lock in screen-away mode** and **Orientation lock in tabletop mode**: **Unlocked**, or the side of the charging port, such as **Charging port on the left**. On a phone, the port can be on the left or right; on a tablet, also pointing down or up in screen-away mode, and toward or away from you in tabletop mode. A tablet whose natural orientation is landscape lists screen rotations instead, such as **Screen rotation 90°**. The settings change the locks for the screen size in use, folded or unfolded, and the gesture changes the same locks.

When you lay a phone flat after holding it up, SandFly assumes that it faced you, unless you typed on it in screen-away mode. A tablet or an unfolded foldable held in portrait is assumed to face you, and one held sideways is assumed to face away, as when typing screen away. If you hold or stand a tablet facing you, turn off **Braille** > **Braille keyboard** > **Tablet held up faces away**. A tablet held up any way round then uses the tabletop layout facing you, with your thumbs on the bottom edge. The setting is on by default, and is also a reading control, in the **Display** group of **Reading controls**.

Limitations:

- A phone opened flat, which hasn't been held up since the screen came on, follows the screen rotation, and with auto-rotate off expects the charging port on the left. Turning it on the table, or locking the orientation, corrects this.
- A phone held up screen away and laid flat without typing is assumed to face you. Locking the orientation corrects this.
- Turns on the table require a game rotation vector sensor. Devices without one still follow how they are held up.
- Recording how the device is held keeps the accelerometer running while the screen is on.

#### Ignored edges {#braille-keyboard-ignored-edges}

To keep the hands that hold the device from typing, set a width for each edge of the braille keyboard in the **Ignored edges** group of **Braille** > **Braille keyboard**: **Top edge**, **Bottom edge**, **Left edge** and **Right edge**, from **Off** to 3 cm. A finger that goes down within that distance of the edge is ignored until it lifts, even if it moves inward: it types no dots, makes no gesture, and doesn't count toward the fingers of a gesture, a hold or an update of the dot positions. The other fingers type as usual. All four are off by default.

The edges are named as you hold the device, as the swipes are: the top edge is the one that a swipe up moves toward.

- In screen-away mode, the left edge is on your left as you hold the device, which is the right side of the screen seen from the front.
- In tabletop mode, the bottom edge is the one nearest you.
- In the slate and stylus modes, the edges are those of the screen as displayed.
- When the dots turn with the device, the edges turn with them.

Widths that together cover the whole width or the whole height of the keyboard aren't applied.

#### Braille languages {#braille-keyboard-languages}

- **Languages**: the braille tables that the keyboard and braille displays can use. Choose **Add a language** to add one. Japanese braille needs a dictionary of about 15 MB, which SandFly downloads when you add the language. **Romanian** is 6-dot uncontracted braille: dots 46 capital letter, dots 56 capital word, dots 3456 number sign, dots 2356 parentheses, and UEB signs for operators; **Romanian 8-dot Computer Braille** uses one 8-dot cell per character. **Indonesian** follows the Indonesian standard, with Tusing as its contracted braille: dot 6 capital letter, dots 3456 number sign, dot 2 thousands separator and dots 46 decimal comma. **Afrikaans** follows the Unified Braille Code of South Africa: uncontracted braille is UEB grade 1, and contracted braille has the Afrikaans contractions. **Georgian** is 6-dot uncontracted braille with dots 3456 number sign. **Add a language** > **Unicode Braille**, at the end of the list, has **Unicode Braille** and **Unicode 8-dot Braille**, which type each cell as its Unicode braille character, such as ⠞ for dots 2, 3, 4 and 5; a space is the blank braille cell U+2800, which SandFly speaks as "blank braille cell". They are for typing only and aren't choices for **Preferred reading language** on braille displays.
- **Preferred typing language**: the table that the keyboard starts with.
- **Preferred braille grade**: **Contracted braille** or **Uncontracted braille**. The default is uncontracted.

To change to the next language while you type, hold dots 4, 5 and 6 and swipe down. SandFly turns contracted braille on or off as it was when you last used that language, and announces the language and the grade. Speech changes to your first voice profile in that language, if you have one, and back to **SandFly default** when the new language has none. Unicode braille keeps the voice in use. See [](#speech). Keyboard echo of the characters that you type and delete is read in the voice of the table's language, when the language is in **Speech** > **Voices by language** and **Switch language automatically** is on. See [](#speech-voices-by-language).

**Braille** > **Braille keyboard** > **Languages** > **Imported tables** lists liblouis braille tables that you imported from files, and the files they include. Each table is a language of the braille keyboard and braille displays.

1. Choose **Import from file**.
2. Select the table, a `.ctb`, `.utb` or `.tbl` file, together with the `.cti`, `.uti` and `.dis` files that it includes and that aren't bundled liblouis tables.

SandFly compiles each table with liblouis before it imports the files, and imports none of them if a table includes a file that is missing or doesn't compile. A new imported table is added to **Languages**. To add it again after you remove it, choose **Add a language** > **Imported tables**. Importing a file with the name of an imported file replaces it. A file can be at most 4 MB, and there can be at most 30 tables, 200 files and 32 MB in all. A table that liblouis takes longer than 2 minutes to compile isn't imported. A large table can take a minute or more to compile the first time the braille keyboard or a braille display uses it after SandFly starts. To delete a table or file, choose it, then **Delete**.

The table is named by its `#-display-name:` line, or else by its file name without the extension. A table with `#+dots: 8` uses the eight-dot keyboard, one with `#+contraction: full` or `#+contraction: partial` is typed as contracted braille, and one with `#+language:` changes the voice and keyboard language as other tables do. Imported tables aren't part of settings backups.

#### Custom braille characters {#braille-keyboard-custom-characters}

**Braille** > **Braille keyboard** > **Custom braille characters** lists characters or texts typed with braille cells that you choose, each for one braille table. An entry takes precedence over the rules of the table, on the braille keyboard and on a braille display, for typing and for the braille shown.

1. Choose **Add character**.
2. Enter the **Character or text**.
3. Enter the **Dots** of each cell, with cells separated by hyphens, such as `2356` or `456-2356`.
4. Choose the **Braille table**.

Entering a character again for the same table replaces the earlier entry. Rules of the table that cover more cells, such as contractions, and rules for characters within numbers, can still take precedence. **Export to file** and **Import from file** save and read the list as an item file; see [](#api-item-files).

#### Search emoji {#braille-keyboard-emoji}

1. Hold dots 4, 5 and 6 and swipe right.
2. Type words of the emoji name in uncontracted braille of the keyboard language. SandFly reads each character and the first emoji whose name contains every word, with the number of matches. A character that leaves no emoji is dropped.
3. Swipe down or up for the next or previous emoji. Swipe right for a space between words, and left to delete.
4. Swipe right with two fingers to insert the emoji. The search stays open for another.

Any other gesture closes the search. The names are the Unicode CLDR names in the language of the braille table, or in English where CLDR has none. Skin tone variants aren't offered, and a search finds at most 100 emoji.

#### Dictate {#braille-keyboard-dictate}

1. Hold dot 4 and swipe right. A chime plays, and recording starts.
2. Speak.
3. Hold dot 4 and swipe right again. A second chime plays, and SandFly types the text at the cursor, after the braille typed so far.

The braille keyboard stays open. Dictation uses the settings in **Typing** > **Dictation**; see [](#typing-dictate). To change the gesture, go to **Braille** > **Braille keyboard** > **Gestures** > **Basic controls** > **Dictate**.

#### Autocomplete suggestions {#braille-keyboard-suggestions}

Some apps show suggestions for the text that you type, such as contacts filtered by the name typed in the recipient field of Messages, the dropdown list of a field, or autofill and datalist suggestions on web pages. The braille keyboard covers them, so it has gestures for them:

| Gesture | Action |
| --- | --- |
| Hold dots 5 and 6, swipe down | Next autocomplete suggestion |
| Hold dots 5 and 6, swipe up | Previous autocomplete suggestion |
| Hold dots 5 and 6, swipe right | Choose autocomplete suggestion |

The next and previous gestures read the suggestion. At the first or last suggestion, SandFly reads it again. **Choose autocomplete suggestion** types the braille typed so far into the field, clicks the suggestion that you moved to, or the first one, and reads it. With no suggestions, SandFly announces "No autocomplete suggestions". Holding dots 2 and 3 works the same.

With **Braille** > **Braille keyboard** > **Word suggestions** on, the same gestures go through word suggestions where the app shows no autocomplete suggestions: corrections and longer words for the word you type, such as "keyboard" for "keyb", from the word lists of the SandFly keyboard. **Choose autocomplete suggestion** types the braille typed so far into the field, puts the word suggestion that you moved to, or the first one, in place of the word, followed by a space, and reads it. Where the app shows autocomplete suggestions, the gestures go through those. **Word suggestions** is off by default.

With **Braille** > **Braille keyboard** > **Next word suggestions** also on, after a word and a space, or at the start of a sentence, the gestures go through the words most likely to come next, such as "you" after "thank", and **Choose autocomplete suggestion** types the word with a space after it. It needs the context model of the language, which comes with the downloaded dictionary: set **Typing** > **Spelling** > **Spell checker** to **Downloaded dictionary** and choose **Download dictionary**. **Next word suggestions** is off by default.

Word suggestions use the word list of the braille typing language, or the **Word list language** where it is the same language, such as English (UK) with Unified English Braille. Braille typing languages without a word list have no word suggestions. The spell checker settings in **Typing** > **Spelling** apply. Word suggestions aren't used in password, email address, web address and number fields, nor in fields marked for no suggestions. See [](#keyboards-word-suggestions).

When the number of suggestions changes while you type, SandFly announces it, such as "3 autocomplete suggestions". To turn this off, turn off **Braille** > **Braille keyboard** > **Announce autocomplete suggestions**. It's on by default.

SandFly takes as suggestions a popup window over the app, such as a dropdown list, or else the first list after the text field in its window. Only the suggestions on the screen can be reached; the number announced can include ones further down the list. To change the gestures, go to **Braille** > **Braille keyboard** > **Gestures** > **Basic controls**.

#### Abbreviations {#braille-keyboard-abbreviations}

With **Braille** > **Braille keyboard** > **Expand abbreviations** on, a space or new line typed after an abbreviation puts the text it stands for in its place, and SandFly says the text. The abbreviation is compared with the text that the braille was translated to, not with the cells, so it works in uncontracted and contracted braille with any braille table. Punctuation can come between: almt. followed by a space types the text followed by ". ". **Expand abbreviations** is off by default.

To undo an expansion, swipe left, the default delete gesture, straight after it. The abbreviation comes back as typed, with the space or new line, and SandFly says "almt, expansion undone". **Submit text** leaves an abbreviation at the end of the text as typed.

**Braille** > **Braille keyboard** > **Abbreviations** opens the list of abbreviations of the SandFly keyboard, also in **Typing** > **Physical keyboard** > **Abbreviations**: the abbreviations that you add there work with both keyboards. They expand as on the SandFly keyboard, including the rules for capitals; see [](#keyboards-abbreviations). The UEB contractions of the SandFly keyboard aren't used, as the braille tables have their own. Abbreviations aren't used in password, email address, web address and number fields, nor in fields marked for no suggestions.

#### Other braille keyboard settings {#braille-keyboard-settings}

In **Braille** > **Braille keyboard**:

- **Swap left and right dots**: dots 1, 2 and 3 trade places with dots 4, 5 and 6. Off by default.
- **Swap top and bottom dots**: dot 1 trades places with dot 3, and dot 4 with dot 6. Off by default. You can turn on both swaps.
- **Typing sounds**: plays a sound for each character, and a sound each for space, delete and new line, at the SandFly sound volume. A sound theme can replace them. Off by default. See [](#sound).
- **Say "Submitting text"**: announces "Submitting text" when you submit text with a two-finger swipe up. On by default.
- **Keep the keyboard open after sending**: the braille keyboard stays open after Submit text presses the send button next to the field. Off, it hides after every Submit text. Off by default.
- **Announce autocomplete suggestions**: announces the number of autocomplete suggestions of the app when it changes. On by default. See [](#braille-keyboard-suggestions).
- **Word suggestions**: the autocomplete suggestion gestures go through corrections and longer words for the word typed where the app shows no suggestions. Off by default. See [](#braille-keyboard-suggestions).
- **Next word suggestions**: with **Word suggestions** on, the gestures go through the words likely to come next after a word and a space. Off by default. See [](#braille-keyboard-suggestions).
- **Expand abbreviations**: a space or new line after an abbreviation of **Abbreviations** puts the text it stands for in its place. Off by default. See [](#braille-keyboard-abbreviations).
- **Abbreviations**: the abbreviations and the text each stands for, the same list as in **Typing** > **Physical keyboard**. See [](#braille-keyboard-abbreviations).
- **Return to the previous keyboard**: when you hide the braille keyboard with **Hide keyboard**, or leave its text field, SandFly changes back to the keyboard you used before it. **Switch to next keyboard** changes back to it too. Submit text, turning the screen off and rotating the screen don't change the keyboard. Open the braille keyboard again with **Switch to braille keyboard**. It doesn't apply while a braille display is connected. Off by default.
- **Capitalize sentences**: types the first letter of a sentence as a capital, at the start of a field, after a new line, and after a full stop, question mark or exclamation mark followed by a space. It doesn't change password, email address, web address or number fields. Off by default.

The braille keyboard uses the same vibration effects as the rest of SandFly. Submitting text vibrates as closing or switching the keyboard does. Deleting a character has a vibration of its own. Deleting in an empty field plays a soft vibration that fades out.

While the braille keyboard is shown, gestures run only commands that open no window, such as navigation, reading controls and **Dictate**, so that no window opens over the keyboard. Braille commands still open over it. See [](#braille-commands).

### Braille commands {#braille-commands}

Braille commands let you run SandFly commands by typing braille cells on the screen, as on the braille keyboard. From braille commands you can also search for an app by name, find text on the screen, and type in text fields. Braille commands require Android 11 or later, and aren't available on watches.

#### Use braille commands {#braille-commands-use}

To show braille commands, do one of the following:

- Run the **Braille commands** command, in the **Braille** group of **Commands**. It has no gesture by default. See [](#commands).
- On the braille keyboard, hold dots 4, 5 and 6 and swipe left.

A chime plays, and SandFly announces "Braille commands", with the name of the braille command profile in use. The dots cover the screen, laid out as on the braille keyboard. Type a cell to run its command. For a cell without a command, SandFly announces "No command for" and the dots.

Braille commands stay open after each command, until you swipe down with two fingers or the screen turns off. They don't show over the lock screen.

A command that opens a menu or dialog of SandFly over braille commands closes them, unless **Keep braille commands open over SandFly menus and dialogs** is on, in **Braille** > **Braille commands**. With it on, braille commands go back on top of the menu or dialog, such as the SandFly menu or a description result, and cells and swipes that move to the next or previous item or activate work on its items. Touches go to braille commands, not to the menu or dialog. Braille commands don't go on top of the circle menu, which is used by touch. When the menu or dialog closes, braille commands stay as they were. The setting is off by default.

Hold dots 4, 5 and 6 and swipe left to change to the next mode: from braille commands to app search, then to typing when a text field is being edited, otherwise back to braille commands.

On Android 13 and later, the dots stay on the screen for typing. When a text field takes input, such as after you activate it with dots 3 6, SandFly announces "Typing", and cells type in the field with the braille table and grade of the braille keyboard. The gestures are those of the braille keyboard, and gestures given SandFly commands run them; see [](#braille-keyboard-gestures). When the field no longer takes input, braille commands show again. Other on-screen keyboards stay hidden while the dots show, and the keyboard in use doesn't change.

On Android 12 and earlier, typing changes to the braille keyboard, and braille commands show again when it closes.

In braille commands, swipe right and left move to the next and previous item, swipe up and down move by the reading control, three-finger swipes right and left choose the reading control, and the three-finger swipe up opens the SandFly menu, following the braille keyboard gestures for space, delete, the cursor, granularity and options.

The default cells are the Space chords of a braille display without Space, so a cell runs what Space with the same dots runs on a display. See [](#braille-displays-commands). The default cells are:

| Cell | Command |
| --- | --- |
| Dot 1 | **Previous item** |
| Dot 4 | **Next item** |
| Dots 1 2 | **Back** |
| Dots 1 6 | **Find previous text** |
| Dots 2 3 | **Previous reading control** |
| Dots 2 5 | **Find next text** |
| Dots 2 6 | **Move reading control down or forward** |
| Dots 3 4 | **Screen search** |
| Dots 3 5 | **Move reading control up or backward** |
| Dots 3 6 | **Activate** |
| Dots 4 5 | **Press Tab** |
| Dots 5 6 | **Next reading control** |
| Dots 1 2 3 | **Focus on first item on screen** |
| Dots 1 2 4 | **Find text** |
| Dots 1 2 5 | **Home** |
| Dots 1 3 4 | **Open SandFly menu** |
| Dots 1 3 5 | **Scroll forward** |
| Dots 1 5 6 | **Play or pause media** |
| Dots 2 3 4 | **Turn speech on or off** |
| Dots 2 4 5 | **Press Shift+Tab** |
| Dots 2 4 6 | **Scroll back** |
| Dots 3 5 6 | **Touch and hold** |
| Dots 4 5 6 | **Focus on last item on screen** |
| Dots 1 2 3 4 | **All apps** |
| Dots 1 2 3 5 | **Overview** |
| Dots 1 2 5 6 | **Previous window** |
| Dots 1 3 4 5 | **Notifications** |
| Dots 2 3 4 5 | **Next window** |
| Dots 1 2 3 4 5 | **Quick Settings** |

**Find text**, **Find next text**, **Find previous text** and **Activate** use cells that run nothing on a braille display.

#### Search for an app {#braille-commands-apps}

In app search, type the name of an app in uncontracted braille of the braille keyboard language. SandFly announces the first app whose name, or a word of it, starts with the letters, such as "Calendar, 1 of 3". A cell that matches no app is dropped, and SandFly announces "No apps".

- Swipe down or up for the next or previous app.
- Swipe left to delete the last cell, and swipe left with two fingers to clear.
- Swipe up with two fingers to open the app, or swipe up with three fingers to open it in split screen. When you entered app search from braille commands, braille commands show again over the app.
- Swipe right to list the app's shortcuts, which touching and holding its icon on the home screen shows, such as a new message. SandFly announces the first shortcut, such as "Compose, 1 of 3", or "No shortcuts". Swipe down or up for the next or previous shortcut, swipe up with two fingers to open it, and swipe left to go back to the app. Typing a cell also goes back to the app search. Shortcuts that an app adds while it runs are listed as for the **App shortcuts** commands; see [](#gestures-app-shortcuts).
- Hold dots 4, 5 and 6 and swipe down to change to the next braille keyboard language, as on the braille keyboard. The cells typed so far are cleared.
- Swipe down with two fingers to close.

App search closes after 15 seconds without a touch. To open app search directly, run **Type an app's name in braille to open it**, in the **System actions** group of **Commands**. To type the name of an app on a physical keyboard, see [](#keyboards-app-search).

#### Find text on the screen {#braille-commands-find}

**Find text**, **Find next text** and **Find previous text** are in the **Braille** group of **Commands**, and have braille cells by default.

1. Run **Find text**. SandFly announces "Type text to find".
2. Type the text in uncontracted braille. Swipe right for a space, swipe left to delete, and swipe left with two fingers to clear. Hold dots 4, 5 and 6 and swipe down to change to the next braille keyboard language, which clears the text typed so far.
3. Swipe up or right with two fingers. Focus moves to the next item that contains the text.

**Find text** goes on from the top of the screen when it reaches the bottom, and SandFly announces "Wrapped". **Find next text** and **Find previous text** look for the same text again, after or before the focused item, without wrapping. When no text has been found yet, they start as **Find text** does. Swipe down with two fingers to leave without finding. SandFly keeps the text until braille commands close.

#### Type a command {#braille-commands-command-line}

**Type a command in braille**, in the **System actions** group of **Commands**, runs a voice command typed in braille. It has no gesture by default, and you can give it a braille cell. See [](#braille-commands-cells).

1. Run **Type a command in braille**. SandFly announces "Type a command".
2. Type the command in uncontracted braille, such as "call Anna" or the name of a macro. Swipe right for a space, swipe left to delete, and swipe left with two fingers to clear. Hold dots 4, 5 and 6 and swipe down to change to the next braille keyboard language, which clears the text typed so far.
3. Swipe up or right with two fingers. The command runs as the same words said as a voice command do. See [](#voice-commands-typed).

Swipe up with one finger for the command typed before, and again for older ones, and swipe down for newer ones. SandFly keeps the last 20 commands typed in braille or on a keyboard until SandFly stops.

Swipe down with two fingers to close without running a command, and SandFly announces "Command entry closed". When you started from braille commands, braille commands show again instead, also after the command runs. The command line closes after 15 seconds without a touch.

#### Change the cells {#braille-commands-cells}

Go to **Braille** > **Braille commands**. The screen lists each cell with its command, such as "Dots 1 2 5: Home".

- To add a cell, choose **Add braille command**, choose a group and a command, then type the cell. SandFly shows the dots to type it on.
- To change a cell, choose it, then **Choose command**, **Change braille cell** or **Remove**.
- If the cell already runs another command, a dialog offers to use it for the new command instead. Choose **Replace**.
- **Reset to default**, shown after you change the cells, gives the cells their defaults back.

You can also give a command a cell from its own screen in **Commands**, in its **Braille cells** section. See [](#commands).

#### Braille commands in apps and profiles {#braille-commands-profiles}

A cell runs the command of the braille command profile in use, otherwise the command that the app in front gives it, otherwise the default command.

- **Braille commands in apps**: choose **Add app**, choose an app, then add cells as for the defaults. In an app, **Unassigned** stops a cell running its default command. **Remove app** removes the app and its cells, after you confirm when it has more than one cell.
- **Braille command profiles**: choose **Add braille command profile**, enter a name, then add cells. In a profile, choose **Rename** or **Delete braille command profile**.
- **Braille command profile in use**: shown when there is a profile. Choose **Default** or a profile.

The commands **Choose braille command profile**, **Next braille command profile** and **Previous braille command profile** are in the **Braille** group of **Commands**, and each profile has a **Use braille command profile** command in the **Braille command profiles** group. You can give them gestures, keys or braille cells. See [](#commands).

### Braille displays {#braille-displays}

SandFly shows text on refreshable braille displays and takes commands and typing from their keys. It supports displays connected through Bluetooth or USB, and displays provided by other apps.

On Android 13 and later, what you type on the display goes into the focused text field with any keyboard in use, and connecting a display doesn't change the keyboard. On Android 12 and earlier, typing on the display needs the braille keyboard, and SandFly changes to it when a display connects.

#### Connect a braille display {#braille-displays-connect}

1. Go to **Braille** > **Braille display**.
2. Turn on **Use braille display**. If SandFly needs a permission, such as Nearby devices, or Bluetooth is off, a banner at the top shows what to do.
3. Turn on Bluetooth on the display, or connect it with a USB cable.
4. Under **Devices**, choose the display, then choose **Connect**. If the display isn't listed, choose **Look for new device**.

A display in the list is **Active** when connected, **Saved, available** or **Available** when it can connect, or **Saved** when it is out of range. Choose a saved display to **Disconnect** or **Forget** it. With **Auto-connect** on, saved displays connect when nearby. It's on by default.

On Android 15 and later, SandFly also connects to displays that use the HID braille standard, over Bluetooth or USB. The list shows every Bluetooth device that offers HID, so other HID devices, such as keyboards, can appear in it; connecting checks that the device is a braille display. A USB device that SandFly doesn't know, but that could be a HID braille display, connects when it is plugged in while **Use braille display** is on and no display is connected; Android asks to allow SandFly to use it. Keyboards and mice aren't tried.

EuroBraille displays are supported, including the b.note, b.note 2, b.book and b.book 2, with their keypads and navigation keys.

#### Multi-line braille displays {#braille-displays-multi-line}

SandFly uses every row of a display with several rows of cells.

- **Canute 360** (USB) and displays with several rows that use the HID braille standard, such as the Monarch: the top row is the braille line. The rows under it show the rest of the item, then the items after it on the screen, each starting on a new row. Panning moves by a page. When the rest of the item is shown, panning down moves to the first item that the page doesn't show in full. On a Canute, the key to the left of a row moves to the item on that row; the key of the top row activates the item. Back and Forward pan, Menu activates, Menu with Back or Forward moves to the previous or next item, and Refresh with Back or Forward moves to the top or bottom of the page. Help opens braille display help, and Help with Back, Menu or Forward goes back, goes to the Home screen or opens the SandFly menu. The cursor doesn't blink on a Canute, since its rows refresh slowly.
- **Dot Pad** (USB or Bluetooth): the braille text line is the braille line. **Dot Pad graphic area** sets what the pin area above it shows: **Text**, the rest of the item and the items after it in 7 rows of braille, or **Picture of focused item**, a tactile picture of the focused item taken from the screen. A Dot Pad connects over Bluetooth without pairing. Its panning keys pan. Of its four function keys, F1 and F4 move to the previous and next item, F2 and F3 pan, F1 with F4 activates, and F2 with F3 goes back.

**Show following items on multi-line displays** turns off the items after the focused one, so that the other rows show only the rest of the item. On by default.

Limitations: the pictures are made from the screen by contrast alone, so photos show as outlines and shapes. A Dot Pad without a braille text line uses its pin area as rows of text. Routing keys on rows other than the top row work only where the display reports them.

#### Braille display settings {#braille-displays-settings}

In **Braille** > **Braille display**, the **Languages and commands** group has:

- **Languages**: the braille tables in use, shared with the braille keyboard. See [](#braille-keyboard-languages).
- **Preferred reading language** and **Preferred typing language**: the tables for text shown on the display and for typing on it. While you type in Unicode braille, the display shows the text of the field in the reading language.
- **Secondary braille table**: a second table, from **Languages**, for characters that the table of the reading language doesn't define, such as Chinese characters in English text. The other letters of the same script in a word with such a character, such as an accented Greek word, are shown in it too. Text fields, typing and the braille keyboard use the reading and typing languages alone. **None** by default.
- **Preferred braille grade**: **Contracted braille** or **Uncontracted braille**.
- **Show the word at the cursor uncontracted**: in contracted braille, shows the word at the cursor of a text field in uncontracted braille. Off by default.
- **Math braille code**: **Nemeth** or **UEB technical**, for equations and LaTeX on the display. **Nemeth** by default when the device language is English (United States), else **UEB technical**. See [](#reading-math). To move through an equation with the keys of the display, see [](#reading-math-explore).
- **Show LaTeX as math**: shows LaTeX in items that aren't text fields as math braille, Nemeth between the opening and closing Nemeth Code indicators. On by default; off shows the LaTeX characters.
- **Show styled letters as plain letters**: shows letters and digits styled with Unicode characters, such as mathematical bold, italic, script or double-struck letters (𝐁, 𝑥, ℝ), fullwidth letters, circled letters and ligatures such as ﬁ, as the plain letters. Braille tables have no cells for these characters. On by default. Text fields show their text as it is.
- **Braille display commands**: the keys of each command. See [](#braille-displays-keys).
- **Braille elements**: the abbreviations that the display shows for elements on the screen, such as "btn" for a button or "lnk" for a link.
- **Practice braille display commands**: with a display connected, press a key to hear its command.

The **General** group has:

- **Auto-connect**: see [](#braille-displays-connect).
- **Hide the on-screen keyboard**: keeps other on-screen keyboards hidden while a braille display is connected. On Android 12 and earlier, the braille keyboard still shows its strip, since typing on the display goes into text fields through it. Off by default.
- **Show speech on the braille display**: the display shows what SandFly speaks instead of the focused item, also while speech is turned off. Speech queued within 2 seconds is added to what is shown; other speech replaces it. Text fields still show their text while you type in them. The command **Turn speech on the braille display on or off**, in the **Braille** group of **Commands**, turns it on and off. Off by default.
- **Braille follows**: what the braille focus, the item that the display shows, moves with. See [](#braille-displays-object-navigation).
- **Turn off speech while a braille display is connected**: SandFly speech turns off when a display connects, and on again when it disconnects, unless you turned speech on meanwhile. Off by default.
- **Lock touch while a braille display is connected**: touch locks when a display connects and unlocks when it disconnects, on Android 13 and later; see [](#touch-lock). The **Lock or unlock touch** command and both volume keys unlock it until the display connects again. Off by default.
- **Build cells one dot at a time**: each press of dot keys adds its dots to a cell, or takes them away when pressed again, and SandFly says the dots, such as "Dots 1 4". Space types the cell. Dot 7 clears a cell being built; with no dots, dot 7 deletes and dot 8 presses Enter as usual. Space with dots runs its command as usual. Off by default.
- **Speak the character at the routing key**: in a text field, a routing key speaks the character that it moves the cursor to. Off by default; password fields are never spoken.
- **Item overview**: see [](#braille-displays-item-overview).
- **Show following items on multi-line displays** and **Dot Pad graphic area**: see [](#braille-displays-multi-line).
- **Auto-scroll**: advances the display at a set speed. Press Space with dots 1, 2, 4, 5 and 6 to turn it on or off, and dot 4 or dot 1 to make the duration longer or shorter. **Automatically adjust display duration** changes the duration with the length of the text, and **Default display duration** sets it.
- **Displays from other apps**: see [](#braille-displays-other-apps).
- **Apps that use the braille display**: see [](#braille-display-for-apps).
- **Advanced settings**: **Reverse pan up and pan down buttons**, **Show braille output on screen**, **Message duration** (**Short**, **Medium**, **Long** or **Until dismissed**, which keeps a message on the display until you press a key), **Cursor blinks every** (from **Never** to 2 seconds; the default is 0.75 seconds), **Status cell** (see [](#braille-displays-status-cell)), **Word wrap**, on by default, which ends a line before a word that doesn't fit, and when off fills the display, with the rest of the word on the next line (text fields always keep words whole), **Cursor dots** (**Dots 7 and 8**, **Dot 8** or **All dots**), **Review cursor dots**, the same choices for the review cursor when **Braille follows** is **Review cursor** (**All dots** by default), **Show cursor on non-editable items** (on by default), **Show device messages**, which shows messages such as notifications and incoming calls on the display, and **Save device messages**, which keeps a list of them to open with Space and dots 1, 3, 4, 5 and 6.

The **Navigate to braille display settings** command, in the **Braille** group of **Commands**, opens these settings. The keyboard shortcuts **Switch between contracted (grade 2) and uncontracted (grade 1)** and **Show or hide on-screen braille for connected braille displays** change the braille grade and **Show braille output on screen** from a physical keyboard. See [](#appendix-keyboard-shortcuts).

#### Item overview {#braille-displays-item-overview}

**Item overview** shows the focused item and the items after it on the braille line, each in the number of cells that you choose, from **6 cells per item** to **20 cells per item**, with a blank cell between items. Panning moves to the previous or next item. A routing key on another item moves focus to it; held, it touches and holds the item. Text fields and messages show as usual. Multi-line displays show the following items on their rows instead. **Turn item overview on or off**, in the **Braille settings** group of braille display commands, turns it on with the last number of cells; it has no keys until you assign them. Off by default.

#### Status cell {#braille-displays-status-cell}

**Status cell**, in **Advanced settings**, shows the state of SandFly in one cell: **Left end** or **Right end** of the braille line, which then has one cell less for text. On a display with status cells, SandFly uses the first status cell instead. On a multi-line display, the status cell is on the first row. Its dots:

| Dot | Meaning |
| --- | --- |
| 1 | More text before: panning back shows more of the item |
| 4 | More text after: panning forward shows more of the item |
| 2 | Browse mode is on |
| 5 | Contracted braille |
| 7 | SandFly speech is off |
| 8 | Control, Alt or Shift is on for the next key |

The routing key of the status cell speaks what its dots mean.

**Split braille**, in **Advanced settings**, shows other text on part of the display while the rest shows the screen: **Speech**, what SandFly speaks, or **Live Caption**, the end of Live Caption's captions as they change. It takes the right half of the braille line, after a cell with dots 4 5 6 8, or the last row of a multi-line display. A routing key on it shows the next part of the text, and after the end, its start. Off by default.

#### Braille focus and object navigation {#braille-displays-object-navigation}

The object navigation commands move through the items as the app arranges them, including containers that SandFly focus otherwise skips: **Move to previous object** (Space with dots 1 7), **Move to next object** (Space with dots 4 7), **Move to containing object** (Space with dots 3 7) and **Move to first contained object** (Space with dots 6 7). A container without text shows as "Group" with its number of items.

**Braille follows**, in **Braille display** settings, sets what the braille focus moves with:

- **SandFly focus**, the default: the display shows SandFly focus, and the object navigation commands move SandFly focus.
- **Review cursor**: the display shows the line of the review cursor, with the cursor on its character; see [](#keyboards-review-cursor). Previous and next item or line move it by line, Space with dots 2 and 5 by word, Space with dots 3 and 6 by character, and Space with dots 1 2 3 and 4 5 6 to the top and bottom. A routing key moves it to that character, and dot 8 clicks there. Panning past the end of the line goes on to the next line. When SandFly focus moves, the review cursor starts again there. Text fields still show their text while you type in them.
- **Object navigation**: the object navigation commands move the braille focus without moving SandFly focus. When SandFly focus moves, the braille focus moves to it.
- **Nothing**: the braille focus moves only with braille display commands. It starts where SandFly focus is; touch, gestures and speech commands move SandFly focus without changing the display. **Previous item**, **Next item**, panning past an item and routing keys on other items move the braille focus.

While the braille focus is apart from SandFly focus, dot 8 activates the item that the display shows, and **Touch and hold current item** touches and holds it. **Move SandFly focus to braille focus** and **Move braille focus to SandFly focus**, in the **Object navigation** group of braille display commands, have no keys until you assign them.

#### Braille workspace {#braille-workspace}

The braille workspace has notes, a calculator, device messages, speech history, the clipboard, the time and battery, a timer and stopwatch, the items on the screen, Live Caption's captions, and apps, on the braille display alone. While it is open, the display shows the workspace and its keys work in it; the screen, touch gestures and speech work as usual. Space with dots 7 and 8 opens and closes it, from anywhere.

The workspace opens on a menu: **Notes**, **Calculator**, **Device messages**, **Speech history**, **Clipboard**, **Time and battery**, **Timer and stopwatch**, **Items on screen**, **Live Caption**, **Apps** and **Close the braille workspace**. In the menu and its lists:

- Space with dot 4 and Space with dot 1 move to the next and previous item. Panning moves through a long item, such as a message, and then to the next or previous item; Space with dots 1 2 3 and Space with dots 4 5 6 move to the first and last item.
- A letter moves to the next item that starts with it.
- Dot 8 or a routing key chooses the item. Space with dots 1 2 or dot 7 goes back.
- On a multi-line display, the first row shows the current item and each row under it the next item. A routing key on a row chooses the item on that row.

**Notes** lists **New note** and the braille notes, the same notes as in **Braille** > **Braille notes** (see [](#braille-notes)). A note opens for editing:

- Dots type as in a text field, in your typing language, contracted or not. Dot 7 deletes, and dot 8 starts a new line.
- Space with dot 3 or dot 6, dot 2 or dot 5, and dots 1 3 or dots 4 6 move the cursor by character, word or line, which is spoken. Space with dots 1 2 3 and Space with dots 4 5 6 move to the beginning and end. Routing keys move the cursor.
- Space with dots 1 2 4 finds text: type it and press dot 8. Space with dots 2 5 and Space with dots 1 6 find it again after and before the cursor.
- Space with dots 1 4 copies the note, or its selected text, and Space with dots 1 2 3 6 pastes.
- Space with dots 1 2 4 5 6 turns auto-scroll on, which pans through the note and stops at its end; any key stops it.
- Space with dots 1 3 5 6 undoes the last change, such as the last word typed or a deletion, and Space with dots 2 3 4 6 redoes it.
- A long note shows one page at a time, of about 1,000 characters, broken at the end of a line; SandFly says "Page 2 of 12" when another page shows. Panning past the end or the start of a page goes on to the next or previous page, and Space with dots 1 3 5 and Space with dots 2 4 6 move a page forward and back.
- Space with dots 1 3 4 opens the note menu: **Add bookmark** (or **Remove bookmark** on a line with one), **Bookmarks**, which lists them by page and line to move to, **Go to page**, which lists the pages by their first line, and **Delete note**, which asks for **Keep the note** or **Delete the note**. Bookmarks move with the text as you edit it.
- On a multi-line display, the note fills every row, and panning moves by the rows shown.
- A note opens where its cursor was when you last left it, or at its start when it is long and new to the workspace.
- Space with dots 1 2 saves the note and goes back to the list. A note left empty is deleted.

**Calculator** works out the line you type when you press dot 8, such as `12*4+3`, and shows and speaks the result after an equals sign: `+`, `-`, `*` or `x`, `/`, `^` for powers, `%`, `!`, parentheses, fractions, square roots, π and e. When **Math braille code** is **Nemeth**, you type the calculation in Nemeth Code, and the line and its result show in Nemeth; comparison signs need a space on each side. Calculations stay until the workspace closes.

**Device messages** lists the device messages of the last hour, most recent first, when **Save device messages** is on. Messages that arrive while the workspace is open show on the display when **Show device messages** is on; a key dismisses them.

**Speech history** lists the last 100 things SandFly spoke, most recent first, apart from password fields. What the workspace speaks while the list shows isn't added.

**Clipboard** lists the clipboard history, most recent first; choosing an entry copies it again, to paste into a note with Space with dots 1 2 3 6.

**Time and battery** shows the time, the date and the battery level.

**Timer and stopwatch** has **Set a timer**: type the minutes, such as 5, 1.5 or 90/60, and press dot 8. While the timer runs, the list shows the time left, counting down each second, **Pause the timer** (or **Resume the timer**) and **Cancel the timer**. When it ends, SandFly says "Timer done" and shows it on the display, also with the workspace closed. **Start the stopwatch**, **Stop the stopwatch**, **Resume the stopwatch** and **Reset the stopwatch** time something; the list shows the stopwatch's time, counting up each second. Both keep running while the workspace is closed.

**Items on screen** lists the items of the screen in reading order, from the item with focus. Choosing one closes the workspace and moves focus to it.

**Live Caption** shows the captions of Android's Live Caption as they change: the end of the captions that fits the display, on every row of a multi-line display. Turn on Live Caption in Android's settings, or with the Live Caption button under the volume controls. The captions aren't spoken. Space with dots 1 2 or dot 7 goes back.

**Pin the time**, in **Time and battery**, and **Pin the timer** and **Pin the stopwatch**, in **Timer and stopwatch**, keep that time at the **Left end** or **Right end** of the braille line, with a blank cell between it and the text, also while the workspace is closed, until you choose **Unpin** or SandFly stops. One time is pinned at a time, and it updates as it changes; the timer shows only while it is set. A routing key over the pinned time pauses or resumes the timer or the stopwatch, or says the time and date. On a multi-line display, it is on the first row, as is the status cell.

**Apps** lists the apps. Choosing one closes the workspace and opens the app on the screen.

The workspace speaks each item it shows. Closing it, or disconnecting the display, saves the note being edited.

#### Braille display commands {#braille-displays-commands}

Commands run from Space with dots, which can include dots 7 and 8. The commands are the same on every display with a braille keyboard. Dots without Space type in text fields. Outside text fields:

- Dot 7 deletes, and dot 8 presses Enter or activates the item.
- In browse mode, a letter moves to the next element of its type, such as dots 1 2 5 for the next heading. With dot 7 it moves to the previous one.

The default commands are:

| Keys | Command |
| --- | --- |
| Space with dot 1 | **Previous item** |
| Space with dot 2 | **Previous word** |
| Space with dot 3 | **Previous character** |
| Space with dot 4 | **Next item** |
| Space with dot 5 | **Next word** |
| Space with dot 6 | **Next character** |
| Space with dots 1 2 | **Go back** |
| Space with dots 1 3 | **Previous line** |
| Space with dots 1 4 | **Copy text** |
| Space with dots 1 5 | **Stop reading** |
| Space with dots 2 3 | **Previous reading control** |
| Space with dots 2 4 | **Switch to the next typing language** |
| Space with dots 2 6 | **Move navigation focus forward or adjust reading control up** |
| Space with dots 3 4 | **Open screen search** |
| Space with dots 3 5 | **Move navigation focus backward or adjust reading control down** |
| Space with dots 4 5 | **Press Tab** |
| Space with dots 4 6 | **Next line** |
| Space with dots 5 6 | **Next reading control** |
| Space with dots 1 2 3 | **Top of page or beginning of text** |
| Space with dots 1 2 5 | **Go home** |
| Space with dots 1 2 6 | **Previous row** |
| Space with dots 1 3 4 | **Open SandFly menu** |
| Space with dots 1 3 5 | **Scroll forward** |
| Space with dots 1 3 6 | **Cut text** |
| Space with dots 1 4 5 | **Delete a word** |
| Space with dots 1 4 6 | **Switch to next keyboard** |
| Space with dots 1 5 6 | **Play or pause media** |
| Space with dots 2 3 4 | **Turn SandFly speech on or off** |
| Space with dots 2 3 5 | **Select previous character** |
| Space with dots 2 3 6 | **Previous column** |
| Space with dots 2 4 5 | **Press Shift+Tab** |
| Space with dots 2 4 6 | **Scroll backward** |
| Space with dots 2 5 6 | **Select next character** |
| Space with dots 3 4 5 | **Next row** |
| Space with dots 3 4 6 | **Next column** |
| Space with dots 3 5 6 | **Touch and hold current item** |
| Space with dots 4 5 6 | **Bottom of page or end of text** |
| Space with dots 1 2 3 4 | **Open all apps** |
| Space with dots 1 2 3 5 | **Open recent apps** |
| Space with dots 1 2 3 6 | **Paste text** |
| Space with dots 1 2 4 5 | **Switch between contracted and uncontracted** |
| Space with dots 1 2 4 6 | **Open braille display settings** |
| Space with dots 1 2 5 6 | **Previous window** |
| Space with dots 1 3 4 5 | **Open notifications** |
| Space with dots 1 3 4 6 | **Enter or exit browse mode** |
| Space with dots 1 3 5 6 | **Switch to the next reading language** |
| Space with dots 1 4 5 6 | **Open braille display commands** |
| Space with dots 2 3 4 5 | **Next window** |
| Space with dots 2 3 4 6 | **Open SandFly settings** |
| Space with dots 2 3 5 6 | **Select all text** |
| Space with dots 2 4 5 6 | **Select from cursor to end of text box** |
| Space with dots 3 4 5 6 | **Select from cursor to beginning of text box** |
| Space with dots 1 2 3 4 5 | **Open Quick Settings** |
| Space with dots 1 2 3 4 6 | **Edit custom label** |
| Space with dots 1 2 3 5 6 | **Select previous word** |
| Space with dots 1 2 4 5 6 | **Turn auto-scroll on or off** |
| Space with dots 1 3 4 5 6 | **Show recent device messages** |
| Space with dots 2 3 4 5 6 | **Select next word** |
| Space with dots 1 2 3 4 5 6 | **Turn off braille display** |
| Space with dots 7 8 | **Open or close the braille workspace** |
| Space with dots 1 7 | **Move to previous object** |
| Space with dots 4 7 | **Move to next object** |
| Space with dots 3 7 | **Move to containing object** |
| Space with dots 6 7 | **Move to first contained object** |

Space with dots 4 5 presses Tab, and Space with dots 2 4 5 presses Shift+Tab. See [](#commands-keyboard-keys) for the other keys, and for Control, Alt and Shift. Space with dots 1 6, 2 5, 3 6 and 1 2 4 run nothing until you assign them a command.

In contracted braille, a word is translated when you type Space. **Translate typed braille now**, in the **Text editing** group, translates what you typed so far without typing Space. It has no keys until you assign them.

**Lock or unlock braille display keys**, in the **Basic controls** group, locks the keys of the display, so that they run nothing until you run the command again, for example while you carry the display. The keys unlock when the display connects again. The command has no keys until you assign them.

To change the keys of any command, see [](#braille-displays-keys).

#### Choose the keys of a command {#braille-displays-keys}

1. Connect the display.
2. Go to **Braille** > **Braille display** > **Braille display commands**.
3. Choose a group, then a command.
4. Choose **Change keys**, and press the new keys on the display: one of its keys, Space with dots, or on EuroBraille displays, Backspace with dots.

If the keys already run another command, a dialog offers to move them to the new command; the other command then has no keys. Each Space chord, and each key or set of keys of the display, such as a rocker bar or a joystick direction, is a key of its own, so giving it another command leaves the other keys of its command as they are. **Reset** gives a command its default keys back, and **Reset all keys** does so for every command.

**SandFly commands** lists the commands that gestures run, such as **Open SandFly menu**, **Notifications** or **Read from top**, by group, so that you can give each one display keys. **Macros** and **Scripts** list their groups first, such as each folder of macros and each app. Commands without keys on the connected display are listed with "No keys".

Panning and routing keys can't be changed, except right joystick left and right on EuroBraille displays, and navigation pad left and right on the Orbit Reader and Orbit Writer. Keys without Space still type their dots in text fields. Enter and dot 8 alone start a new line in fields with several lines, such as message fields; in other fields, such as search fields, they press Enter.

On EuroBraille displays, Backspace with dots runs nothing until you assign it a command. The cursor routing keys move the cursor and activate items. Pressing the right joystick activates, and left and right on it pan. On the left joystick, left and right move by character, and up and down by word.

On Papenmeier BRAILLEX displays with switches, such as the EL and Elba models, connected through USB, the left and right switches set what the bar does while a switch is pushed to the rear or the front. With both switches in the centre, or both pushed away from it, the bar keeps its usual commands.

| Switch | Bar up and down 1 | Bar up and down 2 | Bar left and right 1 | Bar left and right 2 |
| --- | --- | --- | --- | --- |
| Left switch rear | **Move navigation focus backward or adjust reading control down** and forward | **Previous reading control** and **Next reading control** | Previous and next heading | Previous and next control |
| Left switch front | **Open screen search** and **Show recent device messages** | **Open braille display commands** and **Open braille display settings** | **Previous character** and **Next character** | **Previous word** and **Next word** |
| Right switch rear | **Previous line** and **Next line** | **Scroll backward** and **Scroll forward** | **Previous window** and **Next window** | **Top of page or beginning of text** and **Bottom of page or end of text** |
| Right switch front | **Press Up arrow** and **Press Down arrow** | **Press Page Up** and **Press Page Down** | **Press Left arrow** and **Press Right arrow** | **Press Home** and **Press End** |

Each bar position with a switch is a key of its own in **Braille display commands**, such as "BarUp1+LeftSwitchRear".

On the Orbit Reader and Orbit Writer, the center of the navigation pad activates, left and right pan, and up and down move by line. Each of the five keys can be assigned apart from the other keys of its command.

#### Displays from other apps {#braille-displays-other-apps}

An app can provide SandFly with a braille display that SandFly can't connect to on its own, such as the built-in keys and cells of a braille notetaker. SandFly uses it as a connected display. A display with keys and no cells works too.

SandFly uses a display from an app only after you allow it. When SandFly finds such an app, it shows the dialog "Allow" (app) "to be a braille display for SandFly?", with a warning that the app will be able to read everything shown in braille and control the device. Choose **Allow** or **Don't allow**. **Braille** > **Braille display** > **Displays from other apps** lists these apps, to allow or stop allowing each one. While SandFly uses one, a notification shows which app it is.

A display connected through Bluetooth or USB comes first. SandFly uses a display from an app only while no other display is connected.

**Mirror the display in use**, at the top of **Displays from other apps**, shows the cells of the display in use on every other display from an app at the same time, and their keys work too. Each shows as many cells as it has; panning follows the display in use. Off by default. SandFly connects one display through Bluetooth or USB at a time.

For developers, the API is described in [](#api-braille-display).

#### Apps that use the braille display {#braille-display-for-apps}

An app can use the connected braille display with a BRLTTY of its own, such as LinDeck, which gives the display to the screen reader of its Linux desktop. While the app has the display, SandFly doesn't use it, and the app receives the display's keys as BRLTTY on a computer does, with the key bindings of its own screen reader.

SandFly lends the display to an app only after you allow it. The first time an app asks, SandFly shows the notification "Allow" (app) "to use your braille display?". It opens a warning that the app will receive every key pressed on the display, including what you type. Choose **Allow** or **Don't allow**. **Braille** > **Braille display** > **Apps that use the braille display** lists these apps, to allow or stop allowing each one.

SandFly takes the display back when the app gives it back or stops, and while the device is locked.

For developers, the API is described in [Using the braille display from another app](https://github.com/aaron-gh/SandFly/blob/master/docs/braille-display-access-api.md).

### Braille notes {#braille-notes}

Braille notes are text notes kept in SandFly, to write and read with a braille display or the braille keyboard. Go to **Braille** > **Braille notes** in SandFly settings, or run **Open braille notes**: a SandFly command in the **Braille** group of **Commands**, and a braille display command in the **Basic controls** group. Both have no gesture or keys until you assign them.

- **New note** opens an empty note.
- **Open a file** makes a note from a text file or a BRF file of up to 2 MB. A BRF file shows on the braille display as its cells, without translation. Its lines are joined where they were broken only to fit its line length, so that the text wraps to the cells of your display; paragraphs, blank lines and indented lines stay as they are, and page breaks are dropped.
- Each note is listed by its first line, with the time it last changed.

A note is a text field, saved when you leave it. A note left empty is deleted. The **More options** menu has **Share**, which sends the text to another app, **Share as BRF**, which sends it as a BRF file in the reading language and braille grade of the braille display, and **Delete**. **Share as BRF** asks for **Cells per line** and **Lines per page** (0 for no page breaks), 40 and 25 the first time, then the numbers you chose last; lines break between words.

### Braille dictionary and symbol dictionary {#braille-dictionaries}

**Braille** > **Braille dictionary** changes text on a braille display, such as a symbol into a word, or text left off the display. Its entries are separate from the speech dictionary, which changes how text is spoken.

1. Choose **Add a replacement**.
2. Enter the **Text** and, in **Say as**, what to show instead. Leave **Say as** empty to leave the text off the display.
3. To use the entry in one app only, choose **All apps** under **App**, then the app.
4. Choose **Whole words only** or **Regular expression** if needed. See [](#speech-regular-expressions).
5. Choose **OK**.

Entries apply in order. As in the speech dictionary, the screen lists **All apps** and each app that has entries, with the number of entries. Choose one to open its entries. Text being typed and the speech, symbol and braille dictionary screens are shown as they are. **Export to file** and **Import from file** save and read the list.

**Braille** > **Symbol dictionary** opens the same list as **Speech** > **Symbol dictionary**: symbols or sequences of symbols to replace in speech and on a braille display, such as a period replaced by a space. An entry matches its exact text anywhere, including directly after a word, and applies after the braille dictionary. See [](#speech).
