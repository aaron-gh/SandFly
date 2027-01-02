## Type and edit text {#typing}

SandFly reads the on-screen keyboard as you explore it, types the key under your finger, and reads what you type. You can also dictate text, write it by hand on the screen, or type in braille. This chapter describes the **Typing** settings, typing on the on-screen keyboard, moving the cursor, selecting and copying text, the clipboard history, granular editing, dictation and the handwriting keyboard.

The braille keyboard is described in [](#braille), and physical keyboards and the SandFly keyboard input method in [](#keyboards).

### Typing settings {#typing-settings}

To open the typing settings, go to **Typing** in SandFly settings. The screen has:

- **Keyboard echo**: what SandFly reads as you type with each kind of keyboard. See [](#typing-keyboard-echo).
- **Double-tap moves cursor to start or end**. See [](#typing-double-tap-cursor).
- **On-screen keyboard**: **Typing method** (with **PIN pad typing**), **Typing methods to switch between**, **Swipe from key to key with every typing method**, **Touch and hold delay when typing**, **Hold keys down after the touch and hold delay**, **Typing focus delay**, **Announce keyboard keys faster**, **Typing sounds** and **Speak password keys without headphones**. See [](#typing-on-screen-keyboard).
- **Physical keyboard**: shown only while a physical keyboard is connected. See [](#typing-physical-keyboard).
- **Spelling**: **Spell checker**, **Spell checker language**, and **Download dictionary** or **Delete dictionary**. See [](#keyboards-word-suggestions).
- **Other ways to type**: **Dictation**, **Handwriting keyboard**, **Wait after writing** and **Handwriting keyboard gestures**. See [](#typing-dictation) and [](#typing-handwriting).

### Type on the on-screen keyboard {#typing-on-screen-keyboard}

Touch the keyboard and slide your finger over the keys. SandFly reads each key under your finger. How a key is typed depends on the typing method.

#### Choose a typing method {#typing-method}

1. Go to **Typing** > **Typing method**.
2. Choose one of the methods:
   - **Hold finger to select any key, then double-tap**: lift your finger, then double-tap anywhere to type the key that SandFly read last.
   - **Hold finger to select letter key, then lift. Double-tap for other keys.**: lifting your finger types a letter key. Other keys, such as Delete or Enter, need a double-tap. This is the default.
   - **Hold finger to select any key, then lift**: lifting your finger types any key. This method has the lowest delay.
   - **Hold finger to select any key, then lift. Double-tap for Enter, Done, or Send.**: lifting your finger types any key except the key that sends or submits, such as Enter, Done, Send, Search or Go, which needs a double-tap. SandFly recognizes this key in Gboard. In other keyboards, every key types when you lift your finger.
   - **Tap any key to type it, or hold finger to select any key, then lift**: a quick tap on a key types it at once, so quick double letters type twice. Holding a finger on the keyboard explores the keys, and lifting types the key under the finger. This method is available on Android 13 and later.
   - **Tap or lift on any key to type it, without gestures on the keyboard**: a touch that starts on the keyboard is never a gesture, so SandFly reads the key under your finger as soon as it touches the screen, without waiting for **Typing focus delay**. Lifting your finger types the key, so a tap types it too. Split-tap still types. Swipes and double-taps that start on the keyboard do nothing. This method is available on Android 13 and later.
   - **Tap or lift on any key to type it, without touch exploration on the keyboard**: the keyboard gets touches directly, as with SandFly off. A tap on a key types it, and so does lifting your finger on a key after sliding to it. Keys under your finger aren't read; typed characters are spoken as set in **Typing** > **Keyboard echo**, and **Typing** > **Typing sounds** plays a sound for each (see [](#typing-sounds)). Gestures and touch exploration work on the rest of the screen. SandFly's own keyboards keep touch exploration. This method is available on Android 11 and later.

With any method, you can also use split-tap: hold one finger on a key, and tap the screen with another finger to type it.

**Typing** > **Typing method** > **PIN pad typing** sets how the keys of a PIN pad outside the keyboard are typed, such as the PIN pad of the lock screen:

- **Same as keyboard**: lifting your finger types a key, except with the typing method **Hold finger to select any key, then double-tap**, where a key needs a double-tap. This is the default.
- **Lift to type**: lifting your finger types a key, whatever the typing method.
- **Double-tap**: a key needs a double-tap, whatever the typing method.

Some keyboards built on older versions of Android's open-source keyboard, such as HeliBoard and OpenBoard, type the key under your finger themselves when you lift it, whatever the typing method. With these keyboards, SandFly doesn't type the key again on lift.

On Android 13 and later, choosing **Hold finger to select any key, then lift**, **Hold finger to select any key, then lift. Double-tap for Enter, Done, or Send.** or **Tap any key to type it, or hold finger to select any key, then lift** sets **Typing focus delay** to 0.15 seconds. See [](#typing-focus-delay).

#### Switch typing methods {#typing-method-switch}

**Typing** > **Typing methods to switch between** chooses the typing methods that the **Typing method menu** command and the **Typing method** reading control offer, in the order of **Typing** > **Typing method**. All methods are included by default.

- **Typing method menu**, in the **Text editing** group of **Commands**, opens a menu of these methods, with ", in use" after the method in use. Choosing one sets **Typing** > **Typing method**, and SandFly says its name. It has no gesture until you assign one.
- The **Typing method** reading control, off by default, sets the next or previous of these methods with a swipe up or down, and SandFly says its name. With fewer than two methods, SandFly says "Only one typing method to switch between" or "No typing methods to switch between" and the setting stays. Add it in **Reading controls**; see [](#commands). The **Typing method: next value** and **Typing method: previous value** commands, in **Setting values**, do the same without selecting the reading control.

#### Touch and hold a key {#typing-touch-and-hold}

**Typing** > **Touch and hold delay when typing** sets how long you keep your finger on a key before SandFly long-presses it, for example to open the alternative characters of a key. The choices are **Off** and 0.5, 1, 2, 3 and 5 seconds; the default is 3 seconds. With **Off**, a held key is never long-pressed, and lifting types it. The setting isn't available with the typing method **Hold finger to select any key, then double-tap**.

With **Typing** > **Hold keys down after the touch and hold delay** on, SandFly presses the key down at the end of the delay and passes the rest of the touch to the keyboard, as a double-tap and hold does. The keyboard then handles the touch as a long press of its own, such as a Delete key that repeats while held. This applies with the lift-to-type methods, on all keyboards except Gboard and Pixelboard: their keys are long-pressed, which opens the popup of alternative characters. It has no effect while **Touch and hold delay when typing** is **Off**. It's off by default.

#### Alternative characters in Gboard {#typing-gboard-alternatives}

When you hold a key in Gboard, SandFly long-presses it after the touch and hold delay, and Gboard opens a popup of alternative characters. SandFly reads the selected character, such as "Comma", as soon as the popup opens. Slide your finger to the other characters to hear them, and lift your finger to type the one you're on.

Gboard 18.8 and later receive touches through Android touch exploration, as other keyboards do. With earlier versions of Gboard, and of Pixelboard, which is built from Gboard, SandFly explores touches on the keyboard by itself on Android 11 and later. While the popup of these versions is open, your finger selects one of its characters wherever it is, the nearest one when your finger is outside the popup, and lifting types it and closes the popup. When your finger leaves the keyboard with no popup open, touch exploration takes over for the rest of the screen, and lifting your finger there types nothing. This doesn't apply with the typing method **Hold finger to select any key, then double-tap**.

#### Gboard key vibration {#typing-gboard-vibration}

Gboard 18.8 and later play the key feedback set in Gboard settings, such as **Vibrate on keypress**.

Gboard and Pixelboard versions before 18.8 play key feedback only when a key receives hover events, which a touch that SandFly explores by itself doesn't send. When Shizuku or root is set up for SandFly, SandFly sends these hover events to the keyboard, so that it plays the feedback set in its own settings. Without Shizuku or root, these versions play no key feedback while SandFly explores the keyboard. There is no setting for this. To set up Shizuku or root, see [](#updates).

#### Change the typing focus delay {#typing-focus-delay}

**Typing** > **Typing focus delay** sets how soon SandFly reads a key after you touch the keyboard: **No delay (0.01 seconds)**, 0.025, 0.05, 0.1, 0.15, 0.2, 0.25 or 0.3 seconds. The default is 0.3 seconds. A shorter delay reads keys sooner. While a key has focus, a swipe that starts moving after the delay is touch exploration instead, so the shortest delays are for typing without swipes. The setting is available on Android 13 and later.

You can also change the delay while you type with the **Typing focus delay** reading control, in the **Touch** group of **Reading controls**. See [](#commands).

#### Announce keyboard keys faster {#typing-faster-keys}

**Typing** > **Announce keyboard keys faster** prepares the speech of the keyboard keys in advance, to reduce the delay before a key is read. It's off by default, and is available only when Google Text-to-Speech is the speech engine.

#### Typing sounds {#typing-sounds}

With **Typing** > **Typing sounds** on, SandFly plays a sound for each character that you type or delete while an on-screen keyboard is shown, with every typing method: the braille keyboard's typing sounds for a character, a space, a new line and a deleted character. This is useful with **Tap or lift on any key to type it, without touch exploration on the keyboard**, where SandFly doesn't read the keys under your finger. A word that the keyboard replaces, such as a correction or a suggestion, plays no sound. The sounds play while sound feedback is on, at the SandFly sound volume, and a sound theme can replace them. A sound that the theme gives **Character typed** or another typing sound in **Sounds for more events** plays in its place (see [](#sound-themes-event-sounds)). The braille keyboard has its own **Typing sounds** setting. It's off by default. Not on watches.

#### Speak password keys without headphones {#typing-password-keys}

In a password field, the AOSP keyboard and other keyboards built on it name every key "Dot" while no headphones are connected, so SandFly says "Dot" for each key that you explore. **Typing** > **Speak password keys without headphones** turns on the Android setting that makes these keyboards name the keys, as they do with headphones, also through the phone speaker. Turning it off sets the Android setting off again. Keyboards that don't read the Android setting aren't affected. It's off by default.

The setting needs the permission to change secure settings. With Shizuku running, turning the switch on grants it. Without Shizuku, the switch is unavailable, and its description has the adb command that grants the permission. See [](#updates-adb).

#### Swipes and the keyboard {#typing-swipes-keyboard}

Swipes from an app, the status bar or the navigation bar never move focus into the keyboard. With any typing method except **Hold finger to select any key, then double-tap**, a swipe while focus is on a key goes on in the app, from the text field that you are typing in. With the double-tap method, swipes move through the keys. With **Typing** > **Swipe from key to key with every typing method** on, swipes move through the keys with every typing method. It is off by default. Swipes from inside the keyboard can still leave it. A swipe from an item of a list in the keyboard, such as a word suggestion or an emoji, moves through the list with every typing method.

### Keyboard echo {#typing-keyboard-echo}

Keyboard echo sets what SandFly reads as you type. Each kind of keyboard has its own setting.

1. Go to **Typing** > **Keyboard echo**.
2. Choose a keyboard: **On-screen keyboard**, **Physical keyboard**, **Braille keyboard**, **Braille display** or **Handwriting keyboard**.
3. Choose **None**, **Characters**, **Words** or **Characters and words**. The default for each is **Characters and words**.

Word echo reads the whole word as it is in the field, back to the last space. Words with apostrophes or hyphens, such as "don't", are one word, and a web or email address is one word. When a keyboard adds a word, its punctuation and a space at once, as the braille keyboard does in contracted braille, SandFly reads the word.

Each echo setting is also a reading control, a SandFly menu item and a command in the **Speech** group of commands: **On-screen keyboard echo**, **Physical keyboard echo**, **Braille keyboard echo**, **Braille display echo** and **Handwriting keyboard echo**. The reading controls and menu items are off by default. To add them, go to **Reading controls** or **SandFly menu** and turn them on in the **Keyboard echo** group. See [](#commands).

The **Cycle typing echo** keyboard shortcut changes **Physical keyboard** to the next choice. See [](#appendix-keyboard-shortcuts).

**Speech** > **Voice for keyboard echo** sets the voice profile that keyboard echo uses. See [](#speech-keyboard-echo).

### Move the cursor {#typing-move-cursor}

When focus is on a text field, the reading controls **Characters**, **Words**, **Lines**, **Sentences** and **Paragraphs** move the cursor through the text, and SandFly reads the text it passes. With the default gestures:

1. Swipe up then down, or down then up, to choose a reading control. You can also swipe up or down with three fingers.
2. Swipe down to move the cursor forward, or swipe up to move it back.

The commands **Start of text** and **End of text** in the **Navigate by text** group of **Commands** move the cursor to the start or end of the text. **Move cursor to beginning** and **Move cursor to end** in the actions of a text field do the same. See [](#typing-editing-actions).

For the default gestures, see [](#appendix-gestures). For reading controls, see [](#commands).

#### Double-tap to move the cursor to the start or end {#typing-double-tap-cursor}

With **Typing** > **Double-tap moves cursor to start or end** on, a double-tap on the text field that you are typing in moves the cursor:

- When the cursor isn't at the start, a double-tap moves it to the start of the text, and SandFly announces "Beginning of field".
- When the cursor is at the start, a double-tap moves it to the end, and SandFly announces "End of field".

The **Activate** command does the same when it runs from another gesture, a keyboard shortcut, a voice command, a braille display or a script.

With the **Actions** reading control selected, this works while the chosen action is **Activate**; another chosen action runs instead.

In any other control, or in a text field without input focus and a shown keyboard, a double-tap activates the item as usual. The setting is off by default, and is available on Android 13 and later.

### Select, copy, cut and paste {#typing-select-copy-paste}

#### Select text {#typing-select-text}

1. Move the cursor to where the selection starts.
2. Run **Start or end selection mode**. SandFly announces "Selection mode on".
3. Move the cursor with a reading control, such as **Characters** or **Words**. The text that the cursor passes is selected.
4. Run **Start or end selection mode** again to end selection mode.

In the NVDA keymap, **Start or end selection mode** is SandFly key + F9. In the SandFly keymap, it is SandFly key + Shift + S.

**Select all** selects all the text in the field, and **Clear selection** removes the selection.

**Start of text** and **End of text** also move to the start or end of the text of a focused item that isn't a text field, such as a message, or else of the text field with input focus or the first one on the screen. In selection mode, they select the text up to there.

Selection mode also works in text that isn't in a text field, such as a message or a web page, and across items. SandFly keeps this selection itself: only the text that the cursor passes is selected, and moving to another item starts another range there. **Copy** then copies all the ranges, one range to a line.

#### Copy, cut and paste {#typing-copy-cut-paste}

- **Copy** copies the selected text, or the text of the focused item.
- **Add to clipboard** adds the selected text, or the text of the focused item, to the end of the text on the clipboard, on a new line.
- **Cut** cuts the selected text in a text field.
- **Paste** pastes the clipboard into the text field at the cursor.

By default, a three-finger double-tap and hold runs **Cut**, and a three-finger triple-tap and hold runs **Paste**. You can give any of these commands a gesture. See [](#appendix-gestures) and [](#commands).

#### Editing actions and the editing menu {#typing-editing-actions}

When focus is on a text field, the **Actions** reading control and the **Actions** item of the SandFly menu include editing actions: **Move cursor to beginning**, **Move cursor to end**, **Cut**, **Copy**, **Paste**, **Select all**, **Granular editing**, **Insert math** and **Start or end selection mode**, which is **End selection mode** while selection mode is on. **Granular editing** and **Insert math** aren't offered in password fields.

The **Editing menu** command opens a menu of **Clipboard history**, **Copy**, **Add to clipboard**, **Cut**, **Paste**, **Clear text**, **Select all** and **Start or end selection mode**.

#### Other text editing commands {#typing-editing-commands}

The **Text editing** group of **Commands** also has:

- **Submit text**: presses the key that sends or submits the text in the keyboard, such as Send, Search or Done.
- **New line**: does what Enter does. In a text field of several lines, it types a new line at the cursor and SandFly says "New line". In a text field of one line, it performs the action of the field, such as Search or Next, or else does what **Submit text** does. By voice, also "new paragraph" or "press enter".
- **Clear text**: deletes all the text in the text field.
- **Copy to start of document** and **Copy to end of document**: copy the text from the cursor to the start or the end of the text in the text field, without the spaces and new lines at its ends. With text selected, from the start or the end of the selection.
- **Delete to start of document** and **Delete to end of document**: delete the text from the cursor to the start or the end of the text in the text field, and SandFly says the text deleted. They work only in the field being typed in; in another field, or one without a cursor, SandFly says "No cursor in this field". These four commands don't work in password fields, and at the start or end already SandFly says "Beginning of field" or "End of field". The voice commands "copy to the start" and "delete to the end" do the same. See [](#voice-commands-editing).
- **Character count**: reads the length of the text, such as "12 characters, 3 words". In a password field, only the characters are counted. With text selected, SandFly also says how many characters are selected, such as "120 characters, 20 words, 5 selected".
- **Character count of focused item**: reads the length of the text of the focused item, such as a message in a list, as **Character count** does. An item without text of its own, such as a row of a list, counts the texts of the items in it. On a text field, or on a key of the keyboard, it counts the text field. With no focused item, SandFly says "No item has focus". To add it to the SandFly menu, see [](#commands-edit-menu).
- **Read text field**: reads the whole text of the text field, or "Empty" and the hint when it has no text.
- **Translate text field**: replaces the text of the text field, or the selected text, with its translation. See [](#translation-text-field).
- **Correct text field with AI**: replaces the text of the text field, or the selected text, with the text with its spelling, grammar and punctuation corrected, in the language of the text. See [](#typing-correct-text-field).
- **Spelling / grammar suggestions**: opens the suggestions for the typo at the cursor. The **Proofread** reading control moves between typos. **Typing** > **Spelling** sets which spell checker finds them; see [](#keyboards-word-suggestions).
- **Dictate**: see [](#typing-dictate).
- **Start voice editing**: records voice commands for the text field one after another. See [](#voice-commands-editing).
- **Switch keyboard**: changes to the next keyboard. Voice typing input methods, such as Google voice typing, are skipped. Available on Android 11 and later.
- **Previous keyboard**: changes to the keyboard before the current one, the other way through the keyboards from **Switch keyboard**. Available on Android 11 and later.
- **Search emoji**, **Choose a symbol**, **Turn editing mode on or off**, **Spell the password field**, **Turn braille input on or off**, **Next word suggestion**, **Previous word suggestion**, **Type word suggestion**, **Next keyboard language** and **Previous keyboard language**: commands of the SandFly keyboard. See [](#keyboards).

None of these commands has a gesture by default. To give one a gesture, see [](#commands).

#### Commands with focus outside a text field {#typing-editing-no-field}

When focus isn't on a text field, **Paste**, **Cut**, **Clear text**, **New line**, **Copy to start of document**, **Copy to end of document**, **Delete to start of document**, **Delete to end of document**, **Character count**, **Read text field** and **Dictate** act on the text field with input focus, or else on the first text field of the current window in reading order. Focus doesn't move. With no text field on the screen, SandFly says "Not editable".

### Clipboard history {#typing-clipboard-history}

SandFly keeps a history of the texts copied, newest first: up to 50 texts, unless **Settings** in the history is set otherwise. Each text is kept up to 200,000 characters, and the history up to 1,000,000 characters in all: older texts past that are removed. **Add to clipboard** also stops at 200,000 characters. The history holds the texts that SandFly copies, and the texts that other apps copy while a window of SandFly has focus. Android doesn't let apps read the clipboard in the background, so with Shizuku or root, the switch **Add copies from other apps** in **Settings** of the history adds every text that other apps copy. The history is kept apart from the settings and isn't included in a settings backup.

To open the history, run **Clipboard history**, from the **Text editing** commands or the **Editing menu**. The history opens over the current screen.

- The search field at the top lists only the texts that contain what is typed in it, ignoring case, and SandFly reads how many are found. Clear the field to list every text again. During a search, **Select** and **Export to file** use the texts found, and **Clear history** isn't shown.
- Double-tap a text to paste it into the text field that the history was opened from. When the history was opened without a text field, double-tap opens the actions of the text.
- Double-tap and hold a text to open its actions: **Paste**, **Copy** it again, **Add to clipboard**, **Edit** its text, **Export to file**, or **Remove** it. The actions are also in the **Actions** of each text.
- **Select** shows the texts as check boxes. Double-tap texts to check them, then choose **Remove** or **Export to file** for the checked texts. With more than one text checked, **Remove** asks you to confirm first.
- **Export to file** saves the whole history as a text file. Several texts are separated by a line of three hyphens between blank lines.
- **Clear history** removes all the texts, after you confirm when there is more than one.
- **Settings** sets **Maximum texts**, from 1 to 5000, and **Days kept**. Texts copied more than that many days ago are deleted, even when the history holds fewer texts than the maximum. Copying a text again starts its days again. Leave **Days kept** empty to keep texts until they are removed. With Shizuku or root, **Settings** also has **Add copies from other apps**. **Save** applies the changes.

To paste without opening the history, add the **Clipboard history** reading control, in the **Actions for current item** group of **Reading controls**. In a text field, swipe up or down to go through the texts in the history, and double-tap to paste the text that SandFly read last. The reading control is off by default. See [](#commands).

### Copy text from the screen {#typing-copy-from-screen}

These commands are in the **Text editing** group of **Commands**:

- **Copy last spoken phrase**: copies the last text that SandFly read. By default, a three-finger triple-tap runs it.
- **Add last spoken phrase to clipboard**: adds the last text that SandFly read to the end of the text on the clipboard, on a new line, as **Add to clipboard** does.
- **Select last spoken phrase word by word**: opens a list of the words of the last phrase, to check the words to copy.
- **Copy text from screen**: opens a list of the text on the screen, split into addresses and numbers, characters, words or paragraphs, to check the parts to copy. See [](#reading-copy-text).
- **Continuous copy**: moves focus from the focused item through every item after it, without speech, scrolling lists and pages on the way, and collects the text of each item. SandFly says "Copying" at the start and plays the scroll sound for each scroll. Touch the screen, press a key or run another command to stop; the window title then starts with "Copy stopped". At the end, the texts are shown with a check box each; check the ones to copy and choose **Save**. The title shows how many texts are checked, and **Save** the number of characters it copies. **Check box changes** sets what a check box changes: **This item**, **This item and all below**, or **All items of this type**, the items of the same control type and view ID in the app, such as the messages of a chat. **Select more** closes the window and goes on collecting from the item after the last text, as the command does; the window then shows the texts of both, the earlier ones checked as they were. Continuous copy stops after 2,000 items or 10 minutes.

In these lists, the actions **Start selection** and **End selection** of an item check every item between two items. Double-tapping and holding an item does the same.

### Granular editing {#typing-granular-editing}

Granular editing opens the text of the focused text field, or of any focused item with text, in a screen of its own, split into pieces. To open it, choose **Granular editing** in the actions of a text field, or run the **Granular editing** command from the **Text editing** group of **Commands**. Password fields can't be opened.

- **Split by** chooses the pieces: **Characters**, **Words**, **Sentences**, **Lines** or **Paragraphs**. The default is **Words**, and SandFly keeps your last choice.
- Double-tap a piece to edit it. Leaving it empty deletes it.
- The actions of a piece are **Select**, **Insert before**, **Insert after** and **Delete**. Double-tap and hold a piece to open them in a dialog. **Start selection** and **End selection** select every piece between two pieces.
- Spaces, tabs and line breaks between pieces are pieces of their own, such as "2 spaces" or "New line", and a blank line is read as "Blank line". One space between two words or sentences, and one blank line between two paragraphs, aren't pieces of their own; they are deleted with the piece before them.
- **Copy** copies the selected pieces, or all the text when no piece is selected.
- **More** has **Undo**, **Redo**, **Find**, **Find next**, **Find previous**, **Replace**, **Add text at end**, **Select all**, **Clear selection**, **Cut selected** and **Delete selected**. **Replace** replaces all matches, ignoring case.
- **Save** writes the text back to the text field and closes the screen. If the text field is gone, the text is copied instead.
- Back opens a dialog to save or discard the changes.

Text that isn't in a text field, such as a message, can be edited and copied but not saved.

### Insert math {#typing-math}

**Insert math** writes math into the focused text field, as LaTeX or another form, without knowing LaTeX. Choose **Insert math** in the actions of a text field, or use the **Insert math** command from the **Text editing** group of **Commands**. Text selected in the field opens for editing, and is replaced.

Write the math in the **Math** field, typed, dictated or brailled, in any of these forms:

- **Words**: "x squared plus 2 x plus 1 equals 0", "a over b", "x to the power of n", "x sub 1", "square root of x", "cube root of 8", "absolute value of x", "f of x", "sine of x", "natural log of x", "sum from i equals 1 to n of i squared", "integral from 0 to 1 of x d x", "limit as x approaches 0 of …", "plus or minus", "is less than or equal to", "pi", "infinity", Greek letter names such as "theta", and "capital delta".
- **Science words**: units after a number, such as "9.8 meters per second squared" or "9.8 m/s^2"; "vector v", "bold v", "unit vector i" or "i hat", "cross" and "dot" between vectors, and "magnitude of v". A one-letter unit symbol, such as m, needs a space after the number: "2 m" is 2 meters, "2m" is 2 times m.
- **Symbols**: `x^2 + 1`, `(x+1)/2`, `sqrt(x)`, `x_1`, `<=`, `>=`, `!=`, `+-`, `->`, and math characters such as ² and √.
- **LaTeX**, including `\ce{…}` for chemistry and `\SI{…}{…}` for units.
- **Nemeth braille**: turn on **Type Nemeth braille** and type on the SandFly braille keyboard, which types braille cells in this field whatever its braille table. Comparison signs such as equals need a space on each side.

**over** and `/` take the single item on each side: "1 over 2 x" is a half of x. For longer parts, use brackets, which aren't written when they hold a whole numerator, denominator, exponent or root, or "fraction … over … end fraction". **to the power of**, **sub**, **square root of** and **absolute value of** take one item, or everything up to **end power**, **end sub**, **end root** or **end absolute value**.

**Spoken** shows how SandFly reads the math, and **Text to insert** the text that **Insert** writes. **Write as** chooses the form: **LaTeX between $ signs**, the default, **LaTeX between $$ signs**, **LaTeX between \( and \)**, **LaTeX without delimiters**, **Plain text**, such as x² + √2, **Nemeth braille** or **UEB braille**. SandFly keeps your last choice.

**Insert** writes the text at the cursor of the text field and closes the screen. If the text field is gone, the text is copied instead. **Copy** copies it. Opened when focus isn't on a text field, the screen has no **Insert**.

### Dictation {#typing-dictation}

#### Dictate into a text field {#typing-dictate}

The **Dictate** command types what you say into the focused text field, at the cursor. When focus isn't on a text field, it types into the text field with input focus, or else into the first text field of the current window in reading order, as **Paste** does; see [](#typing-editing-no-field). In a text field without input focus, the text goes at the cursor of the field, or at the start of its text when it has none.

1. Move focus to a text field, or to any item of a screen with a text field.
2. Run **Dictate**. A chime plays, and recording starts. Speech is silenced while SandFly records.
3. Speak. Recording goes on through pauses.
4. Run **Dictate** again. A second chime plays, and SandFly types the text.

Recording stops by itself after 15 minutes, or after a time of silence that you set. See [](#typing-dictation-settings).

By default, a two-finger double-tap runs **Dictate, play or pause media**. It starts **Dictate** when a text field has input focus, a keyboard is shown or connected, and no call is active; it stops a dictation that is recording; otherwise it plays or pauses media. For the default gestures, see [](#appendix-gestures).

On the braille keyboard, hold dot 4 and swipe right to start and stop **Dictate**. See [](#braille-keyboard-dictate).

On phones with a mute key, such as the Zinwa Q25, hold the mute key in a text field to dictate: recording starts when you press the key and stops when you release it. The setting is **Volume keys** > **Hold mute key to dictate in text fields**, on by default. See [](#buttons-mute-key).

#### Choose how speech is recognized {#typing-speech-recognition}

Go to **Typing** > **Dictation** > **Speech recognition**, and choose one of the following:

- **Automatic**: the default. SandFly uses Google on-device speech recognition when it is installed and has the language of the phone; otherwise Rambler, when there is a Gemini API key and Rambler supports the language; otherwise GigaAM, for Russian when a GigaAM model is downloaded or added as a model file; otherwise Parakeet, for its languages when a Parakeet model is downloaded; otherwise TinyASR, for its languages when a TinyASR model is downloaded; otherwise Whisper, when a model is downloaded; otherwise Android speech recognition. The screen shows which one is in use, such as "Automatic: Rambler".
- **Google on-device speech recognition**: the recognizer of the Speech Recognition & Synthesis app, with its offline language packs, in the language of the phone. On Android 13 and later, it adds punctuation and capital letters while **Automatic punctuation** is on. When the language of the phone has no language pack, the row **Download** (language) **for on-device recognition** opens the download screen of Speech Recognition & Synthesis.
- **Rambler (Gemini API)**: the Gemini 3.5 Transcribe model, through the Gemini API key set in AI services. It removes filler words, resolves self-corrections, and formats punctuation, numbers and lists. See [](#descriptions) for the Gemini API key.
- **Whisper**: recognition on the phone, with a downloaded Whisper model. See [](#typing-whisper-models).
- **GigaAM (Russian)**: recognition of Russian on the phone, with a downloaded GigaAM model or a GigaAM model file. Dictation in other languages uses the next way in the **Automatic** order. See [](#typing-gigaam-models).
- **Parakeet (25 languages)**: recognition of 25 European languages on the phone, with a downloaded Parakeet model. Shown only on phones with a 64-bit ARM processor and 6 GB of memory or more. Parakeet detects which of its languages is spoken. It is used when the language of the keyboard or phone is one of its languages; dictation in other languages uses the next way in the **Automatic** order. See [](#typing-parakeet-models).
- **TinyASR**: recognition on the phone with a downloaded TinyASR model, in the language of the keyboard or phone when the model has it. Dictation in other languages uses the next way in the **Automatic** order. Shown only on phones with a 64-bit processor. See [](#typing-tinyasr-models).
- **Android speech recognition**: the speech recognition service chosen in Android settings.

A choice that can't be used falls back to the same order as **Automatic**. Android speech recognition starts again after each pause until you stop dictation, and can play its start sound each time. Google on-device speech recognition, and Android speech recognition when Google's service is the one chosen in Android settings, go on through pauses on Android 13 and later, and start again every five minutes; on earlier versions they start again after each pause. If the recognizer keeps ending at once without any text, dictation stops. If Rambler doesn't respond, the recording is transcribed on the phone: Russian with GigaAM when a GigaAM model is downloaded, otherwise with Parakeet for its languages when a Parakeet model is downloaded, otherwise with TinyASR for its languages when a TinyASR model is downloaded, otherwise with Whisper when a model is downloaded.

**Dictate** recognizes the language of the keyboard, such as the language chosen in Gboard, when it differs from the language of the phone. With **Dictation languages** chosen, a keyboard language that isn't one of them is not used: **Dictate** recognizes the language of the phone, or, when that isn't one of them either and only one is chosen, that language. Google on-device speech recognition then needs a language pack for the language of the keyboard; without one, the next way of recognizing speech in the **Automatic** order is used. With two or more **Dictation languages** chosen, Google on-device speech recognition switches between that language and the other chosen languages that have a language pack, on Android 14 and later. Voice commands and other voice input use the language of the phone.

With **Rambler live transcription** on, SandFly streams the recording while you speak, and receives the text so far each time you pause, so the text is typed sooner after you stop. If the stream fails, SandFly sends the whole recording when you stop. It's on by default, and shown only when there is a Gemini API key.

Note: The recording is sent to Google with Rambler. With a free-tier Gemini API key, Google may use the audio and text to improve its products; with a paid-tier key, it doesn't.

#### Whisper models {#typing-whisper-models}

Whisper recognizes speech on the phone, so the recording stays on the phone. **Typing** > **Dictation** > **Whisper models** lists the models to download:

- **Whisper Tiny** (32 MB), **Whisper Base** (60 MB), **Whisper Small** (190 MB) and **Whisper Large v3 Turbo** (574 MB): multilingual models. A larger model is more accurate and slower.
- **FUTO Tiny**, **FUTO Base** and **FUTO Small**, and English-only versions of each: models from FUTO.

To use a model:

1. Choose a model. SandFly downloads it, after a confirmation on mobile data.
2. To change to another downloaded model, choose it, then choose **Use**. To remove a model, choose it, then choose **Delete**.

The first model that you download is used. Whisper recognizes the language described in [](#typing-speech-recognition). With two or more **Dictation languages** chosen, a multilingual model detects which of them is spoken and recognizes that language instead. English-only models recognize English.

**Model file** adds a Whisper model of your own in the whisper.cpp format, such as one trained for a language, from the files on the phone, up to 4 GB. Once added, you can use it, replace it with **Choose another file**, or delete it. A file that isn't a whisper.cpp model is refused.

**Processor**, shown only on phones with an Adreno GPU and an OpenCL driver, chooses whether Whisper runs on the **CPU** or the **GPU**. If Whisper can't run on the GPU, it runs on the CPU.

#### GigaAM models {#typing-gigaam-models}

GigaAM by Sber recognizes Russian on the phone, with punctuation, capital letters and numbers as digits, so the recording stays on the phone. **Typing** > **Dictation** > **GigaAM models (Russian)** lists the models to download:

- **GigaAM v4 (8-bit)** (263 MB): the newest version, which also recognizes English words.
- **GigaAM v3 (8-bit)** (249 MB): more accurate than the 4-bit version.
- **GigaAM v3 (4-bit)** (154 MB): smaller, with an occasional missing capital letter.

Download, change and delete models as with Whisper models. The first model that you download is used. GigaAM runs on the CPU and transcribes long recordings in parts of up to 20 seconds, split at pauses.

**Model file** adds a GigaAM v3 or v4 model of your own in the GGUF format of CrispASR, such as another quantization or a version without punctuation, from the files on the phone, up to 4 GB. Once added, you can use it, replace it with **Choose another file**, or delete it. A file that GigaAM can't load is refused.

#### Parakeet models {#typing-parakeet-models}

Parakeet TDT v3 by NVIDIA recognizes speech on the phone in 25 European languages, with punctuation and capital letters, so the recording stays on the phone. It detects the spoken language, so you can dictate in any of its languages without changing the keyboard language. The languages are Bulgarian, Croatian, Czech, Danish, Dutch, English, Estonian, Finnish, French, German, Greek, Hungarian, Italian, Latvian, Lithuanian, Maltese, Polish, Portuguese, Romanian, Russian, Slovak, Slovenian, Spanish, Swedish and Ukrainian.

Parakeet needs a phone with a 64-bit ARM processor and 6 GB of memory or more. On other phones, the Parakeet choice and models aren't shown, and **Automatic** doesn't use Parakeet.

**Typing** > **Dictation** > **Parakeet models (25 languages)** lists **Parakeet TDT 0.6B v3 (8-bit)** (671 MB). Download and delete it as with Whisper models. Parakeet runs on the CPU and transcribes long recordings in parts of up to 20 seconds, split at pauses.

#### TinyASR models {#typing-tinyasr-models}

**Typing** > **Dictation** > **TinyASR models** lists 38 models of 30 to 40 MB, each for one language or a group of languages, such as **TinyASR (English + Persian)**. Download and delete them as with Whisper models. TinyASR runs on the CPU.

#### Correct dictation with AI {#typing-dictation-correction}

With **Typing** > **Dictation** > **Correct dictation with AI** on, SandFly sends the text from Google on-device, GigaAM, Parakeet, TinyASR, Whisper or Android speech recognition to an AI service before typing it, with up to 300 characters of the text before the cursor. The service removes filler words, stutters and false starts, resolves self-corrections ("two, no, three" becomes "three"), adds punctuation and capital letters, corrects misheard words, and formats numbers, dates and lists. It's on by default. Text from Rambler isn't sent again, so the **Correction prompt** doesn't apply to it, and dictation into a password field isn't sent.

- **AI service for dictation**: **Same as AI services** (the default), any AI service that is set up, or **On-device AI** when its model is downloaded. With On-device AI, all of dictation stays on the phone. **Correct text field with AI** uses this service too. See [](#descriptions).
- **Correction prompt**: the instructions that the AI service receives, such as a language or style. The field starts with the built-in prompt. Saving it unchanged or empty keeps the built-in prompt. The prompt replaces the built-in one; it is followed by the text before the cursor, after "Text already in the field before the cursor, for context only:", and the recognized speech, after "Recognized speech:", each between triple quotes ("""). A prompt that refers to the text by other markers, such as tags, needs to refer to these instead.
- **Dictation languages**: the languages you dictate in. They are sent to Rambler and to the AI service that corrects dictation, so that speech is written in its own language and script, they limit the keyboard language that **Dictate** recognizes (see [](#typing-dictation)), with two or more chosen, Whisper detects which of them is spoken (see [](#typing-whisper-models)), and on Android 14 and later, Google on-device speech recognition switches among those that have a language pack while you speak, so that you can mix them in one dictation. None by default: the language is detected. If Rambler doesn't support one of the chosen languages, it detects the language. Voice commands don't use this setting.

If the service doesn't respond within 20 seconds (60 seconds for On-device AI), or returns text much longer than the speech, SandFly types the text as recognized. Running **Dictate** before the service responds does the same at once.

#### Correct text field with AI {#typing-correct-text-field}

The **Correct text field with AI** command sends the text of the text field, or the selected text, to the service chosen in **Typing** > **Dictation** > **AI service for dictation**, and replaces it with the text with its spelling, grammar and punctuation corrected. The text stays in its language, and its meaning and wording are kept. The setting applies whether **Correct dictation with AI** is on or off. With On-device AI, the text stays on the phone.

1. Move focus to a text field, or select the text to correct in it.
2. Run **Correct text field with AI**. Progress tones play while the service works.
3. SandFly replaces the text and says "Text corrected", or says "No corrections".

Run the command again, before the text changes and with nothing selected, to put back the text from before the correction. The command has no gesture until you assign one, including a braille keyboard gesture; see [](#braille-keyboard-gestures).

Up to 5,000 characters are sent at a time. Password fields aren't sent. Without an AI service set up, SandFly says "No AI service is in use". If the service doesn't respond within 60 seconds (120 seconds for On-device AI), or returns text much longer than the text sent, the text stays as it was and SandFly says "Text not corrected". If the text of the field changes before the service responds, it isn't replaced.

#### Other dictation settings {#typing-dictation-settings}

In **Typing** > **Dictation**:

- **Automatic punctuation**: Google speech recognition adds punctuation and capital letters. On by default. Shown on Android 13 or later with Google speech recognition installed.
- **Block offensive words**: Google speech recognition and Android speech recognition mask offensive words. On by default. Shown on Android 13 or later.
- **Auto stop after silence**: stops recording after 1, 2, 3, 5, 10, 15 or 30 seconds, or 1 minute, without speech. The default is **Off**.
- **Speak dictated text**: reads the text after SandFly types it, except in password fields. On by default.
- **Convert spoken punctuation**: in the text from Whisper, GigaAM and Parakeet, spoken punctuation is typed as the marks, such as "comma" as a comma and "new line" as a line break, with a capital letter after the end of a sentence. On by default. It works in the language that **Dictate** recognizes (see [](#typing-speech-recognition)) for English, Dutch, French, German, Italian, Polish, Portuguese, Russian, Spanish, Turkish and Ukrainian. In English, the words are "comma", "period", "full stop", "question mark", "exclamation mark", "exclamation point", "colon", "semicolon", "new line", "new paragraph", "open parenthesis" and "close parenthesis". A word used otherwise, such as "period" in "a period of time", stays a word. It doesn't apply to text that **Correct dictation with AI** corrects, as the AI service converts spoken punctuation itself, or to Google and Android speech recognition.
- **Keep recognition models loaded**: how long a Whisper, GigaAM, Parakeet or TinyASR model and the On-device AI model stay in memory after use: **Unload after use** (the default), 5, 15 or 30 minutes, or **Until SandFly stops**. A loaded model starts sooner and uses memory.
- **Model download server**: where models are downloaded from, **Hugging Face** (the default) or **hf-mirror.com**.

### Handwriting keyboard {#typing-handwriting}

SandFly handwriting is a keyboard that types what you write on the screen with one finger. It is available on phones and tablets with Android 11 or later. The keyboard fills the screen, and while SandFly is on, touches on it go straight to it instead of through touch exploration.

#### Turn on the handwriting keyboard {#typing-handwriting-turn-on}

1. Go to **Typing** > **Handwriting keyboard**. Android keyboard settings open.
2. Turn on **SandFly handwriting**.
3. In a text field, choose **SandFly handwriting** as the keyboard, such as with the **Switch keyboard** command or the keyboard switcher of Android.

The first time the keyboard opens, a tutorial goes through writing a letter, a word and each gesture, and goes on when you do each step. Nothing is typed into the field during the tutorial. To end it early, swipe down with three fingers. To open it again, tap with three fingers.

Handwriting is recognized on the phone by Google ML Kit, in the language of the phone. The first time, SandFly shows a dialog to download the recognition model, about 20 MB, and announces when it has downloaded.

#### Write with the handwriting keyboard {#typing-handwriting-write}

Write a letter, several letters or a whole word anywhere on the screen. Strokes that follow each other within the wait time are one piece of writing, which is then typed and read. Dots, such as on an i, count as strokes.

**Typing** > **Wait after writing** sets the wait, from 0.2 to 1 second; the default is 0.6 seconds. A shorter wait types sooner, but each stroke of a letter with several strokes, such as H, must start within it. The setting also applies to the commands **Write the letter of a reading control** and **Write an app's name to open it**. See [](#commands).

One finger writes. Gestures with two to four fingers run actions. These are the default gestures; to change them, see [](#typing-handwriting-gestures).

| Gesture | Action |
| --- | --- |
| Two-finger swipe right | Type a space |
| Two-finger swipe left | Delete the character before the cursor |
| Two-finger swipe down | New line, or the action of the field, such as Send, Search or Done |
| Two-finger swipe up | Replace the last writing with the next reading of the same length, such as "h" for "H" |
| Two-finger tap | Read the text before the cursor |
| Three-finger swipe down | Hide the keyboard |
| Three-finger swipe right or left | Change to the next or previous keyboard (Android 9 and later) |
| Three-finger tap | Open the tutorial |

**Typing** > **Keyboard echo** > **Handwriting keyboard** sets what the keyboard reads as you type: each piece of writing, each word when a space or new line ends it, both, or nothing. Deleted characters and the readings that replace the last writing are read whatever the echo. In text fields of SandFly, the text before the cursor isn't read, and a deletion is read only as "Deleted".

While the handwriting keyboard is shown, only commands that open no window run, such as navigation and reading controls, also when gestures of the handwriting keyboard run them.

#### Change the handwriting keyboard gestures {#typing-handwriting-gestures}

**Typing** > **Handwriting keyboard gestures** sets what each gesture runs: a tap, double-tap or triple-tap, or a swipe up, down, left or right, with two, three or four fingers. Choose an action of the keyboard, or **SandFly command**, then a command in the lists of SandFly commands. Gestures that aren't in the table above have **No action** by default. The keyboard reads the gestures when it opens.

When a double-tap or triple-tap has an action, a tap with as many fingers waits for the next tap before its action runs.

The actions are:

- **Type a space**, **Delete the character before the cursor**, **New line or field action** and **Next reading of the last writing**.
- **Read the text before the cursor** and **Read all text**.
- **Move to the next character**, **Move to the previous character**, **Move to the next word**, **Move to the previous word**, **Move to the next sentence**, **Move to the previous sentence**, **Move to the next paragraph** and **Move to the previous paragraph**. SandFly reads the character, word, sentence or paragraph passed, or "Beginning of field" or "End of field". A paragraph ends at a line break.
- **Move to the start of the text** and **Move to the end of the text**.
- **Turn selection mode on or off**. While selection mode is on, cursor moves select text, and SandFly reads the text selected or unselected. Typing, deleting, cut, copy and paste turn selection mode off.
- **Select all**, which also turns selection mode on, **Cut**, **Copy**, **Paste** and **Select all and delete**. Cut and copy put the text in the clipboard history. See [](#typing-clipboard-history).
- **Open the tutorial**, **Hide the keyboard**, **Next keyboard** and **Previous keyboard**.

A gesture given a SandFly command runs it as a SandFly gesture does, if the command opens no window. The reading control commands act on the text field, as with other keyboards: for example, give two gestures **Move reading control down or forward** and **Move reading control up or backward** to move by characters, words, lines or paragraphs, and choose the reading control with **Next reading control** and **Previous reading control**. A command can also get a handwriting keyboard gesture in **Commands** > a command > **Handwriting keyboard gestures**. See [](#commands).

The tutorial teaches the default gestures. In text fields of SandFly, of the actions only **Select all**, **Cut**, **Copy**, **Paste** and **Select all and delete** run, and nothing is read.

### Physical keyboards {#typing-physical-keyboard}

While a physical keyboard is connected, the **Physical keyboard** group of **Typing** has **Letter keys press keypad buttons**, **Enter sends messages**, **SandFly keyboard**, **Held keys type**, **Double-press characters**, **Double space types a period**, **Braille input**, **Braille key presses**, **Braille keys**, **UEB contractions**, **Abbreviations**, **Auto-correct**, **Word suggestions**, **Next word suggestions**, **Speak suggestion**, **Enter types the spoken suggestion**, **Word list language**, **Keyboard languages**, **Delete learned words**, **Speak password characters** and **Android physical keyboard settings**. These settings are described in [](#keyboards).

The **Spelling** group of **Typing** has **Spell checker**, **Spell checker language**, and **Download dictionary** or **Delete dictionary**, for the SandFly keyboard, proofreading, the braille keyboard and the handwriting keyboard, with or without a physical keyboard. They are described in [](#keyboards-word-suggestions).
