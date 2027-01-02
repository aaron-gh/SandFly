## Explore and read the screen {#reading}

SandFly reads the item that has SandFly focus. You move focus by touching the screen, by swiping, with a keyboard or a braille display, and SandFly reads each item it moves to. This chapter describes how to move through the screen, read text in pieces, read continuously and scroll, and lists the settings on the **Navigation** screen.

The gestures in this chapter are those of the default gesture layout, **SandFly gestures**. With **Gestures** > **Gesture layout** set to **VoiceOver gestures**, some gestures differ. For every default gesture, see [](#appendix-gestures). To change gestures, see [](#gestures).

### SandFly focus {#reading-focus}

SandFly focus is the item that SandFly reads and acts on. A rectangle on the screen shows where it is; to change how it looks, see [](#display).

SandFly focus is separate from input focus, the item that receives typing from a keyboard. Text fields, and some web content, can have input focus while SandFly focus is elsewhere.

An item can be a button, a line of text, a list row, a picture or anything else an app shows. Apps decide how their screens are divided into items. When an item contains other text, SandFly reads it all as one item, unless **Navigation** > **Focus text inside items separately** is set to a choice other than **Off**. Buttons without a label inside an item are skipped unless **Navigation** > **Focus unlabeled buttons inside items** is on. See [](#reading-navigation-settings).

An item that is taller than the screen, holds headings, and has no text, state or actions of its own, such as a long answer in ChatGPT, is read as a document: its headings and paragraphs get focus in the order they are in the item. Activating a paragraph activates the item.

### Explore by touch {#reading-explore}

Touch the screen and move your finger. SandFly focuses and reads the item under your finger. When your finger moves over an empty part of the screen, SandFly plays a sound.

SandFly waits a short time after you touch the screen, to tell a gesture from a touch, before it focuses the item under your finger. To change this wait, go to **Touch** > **Focus delay**. The default is 0.1 seconds. Touch settings are described in [](#touch).

- Touching between the icons of the home screen doesn't read the page, such as "Home screen 1 of 2". Swiping still reaches it.
- A picture-in-picture window, such as a video that plays over the home screen, is one item, named after the app and "picture in picture". The controls in the window are actions of that item. Touch still reaches each control.

### Move between items {#reading-move}

- To move to the next item, swipe right.
- To move to the previous item, swipe left.

Items are read in the order the app gives them, which is usually from the top left to the bottom right. When the next item is off screen in a list, SandFly scrolls the list. See [](#reading-scroll).

Swipes don't move into the status bar or the navigation bar. You reach them by touch, or with the **Windows** reading control. Swipes from the app don't move into the on-screen keyboard; see [](#typing).

At the end of the screen, a swipe past the last item stops there and plays a sound. The next swipe goes to the first item. To change this, see [](#reading-wrap).

These commands move to the ends of the screen. They have no gesture by default:

- **Focus on first item on screen**
- **Focus on last item on screen**

To assign a gesture or keyboard shortcut to a command, see [](#commands).

#### Wrap around {#reading-wrap}

With **Navigation** > **Wrap around** on, which is the default, a swipe past the last item goes to the first item, and a swipe past the first item goes to the last. The item is read with the **Wrap around** sound. See [](#sound-navigation-sounds).

- **Navigation** > **Stop at the last item before wrapping**: The first swipe past the last or first item stops there with the end sound, and only the next swipe wraps. On by default. It has no effect while **Wrap around** is off.
- With **Wrap around** off, each swipe or key press past the first or last item reads the item again with the end sound. Moving by heading, link or control in apps stops at the ends too. Web pages can still wrap by themselves.

**Wrap around** is also a reading control, which you can add on the **Reading controls** screen to turn wrapping on or off with a swipe up or down. See [](#reading-controls).

**Navigation** > **Wrap around in reading controls** sets whether reading controls that go through a list of values, such as **Speech engine**, **Audio output device**, **Actions**, **Addresses and numbers** or **Sound mode**, go around from the last value to the first. When it is off, swiping past the first or last value reads the value again with the end sound. Until you change it, it follows **Wrap around**, so that items and values can wrap differently once you set it.

### Activate an item {#reading-activate}

- To activate the focused item, double-tap anywhere on the screen. This is the **Activate** command.
- To touch and hold the focused item, as a long press does, double-tap and hold. This is the **Touch and hold** command.

Double-tap and hold holds a touch on the item for as long as your finger stays down. **Touch and hold** run from another gesture, a key or a menu long clicks the item instead, except on an item of the home app, where it holds a touch on the item for the long-press time, so that the app's quick actions stay open.

When the **Actions** reading control is selected, a double-tap performs the action chosen in it. See [](#reading-controls).

With **Typing** > **Double-tap moves cursor to start or end** on, a double-tap on the text field that you are typing in moves the cursor to the start or end of the text. See [](#typing-double-tap-cursor).

**Activate** does what a double-tap does in all of these cases, whichever gesture, keyboard shortcut, voice command, braille display or script runs it.

**Activate with a tap**, a command with no gesture by default, taps the middle of the focused item on the screen, for items that respond only to a finger on the screen. It needs Android 11 or later; otherwise the item is activated as usual.

To activate items by lifting your finger or with a single tap, see [](#touch).

### Reading controls {#reading-controls}

A reading control sets what a swipe up or swipe down does. Most reading controls move by a kind of item or piece of text, such as **Headings** or **Words**. Others change a setting, such as **Speech rate**.

- To select the next reading control, swipe down then up, swipe right or down with three fingers, or rotate clockwise with two fingers.
- To select the previous reading control, swipe up then down, swipe left or up with three fingers, or rotate counterclockwise with two fingers.
- To select the first reading control of the list in use, assign a gesture or keyboard shortcut to **First reading control**. It has none by default.
- To move by the selected reading control, swipe down to go forward and swipe up to go back. These are the **Move reading control down or forward** and **Move reading control up or backward** commands.
- With the **Reading controls** gesture profile, swipe down and up select the next and previous reading control, and swipe right and left move by it. See [](#gestures-profiles).
- On reading controls that change a value, such as **Adjust slider**, **Adjust value** and **Speech rate**, the direction of the swipe sets the change, whichever of the two commands the swipe runs: a swipe up or right increases the value, a swipe down or left decreases it. This applies to straight swipes with one to four fingers. With a right-to-left language, a swipe left increases the value and a swipe right decreases it, unless **Gestures** > **Mirror gestures in right-to-left languages** is off. With other gestures, keyboard shortcuts and braille display commands, **Move reading control up or backward** increases the value and **Move reading control down or forward** decreases it.
- The **Scroll** reading control also follows the direction of a straight swipe: a swipe up or right scrolls forward, a swipe down or left scrolls back. With a right-to-left language, a swipe left scrolls forward and a swipe right scrolls back, unless **Mirror gestures in right-to-left languages** is off. With other gestures, keyboard shortcuts and braille display commands, **Move reading control up or backward** scrolls forward and **Move reading control down or forward** scrolls back.

SandFly reads the name of each reading control as you select it. Swiping right and left moves by item, whichever reading control is selected, except with **Rows and columns** in a table.

Reading controls that go only with some items, such as **Actions** on an item with actions or **Rows and columns** in a table, appear in the list only where they apply. **Reading controls** > **Change reading control automatically**, on by default, selects such a reading control when focus moves onto an item that uses it, such as **Actions**, **Adjust slider**, **Adjust value** or **Proofread**, and selects the earlier reading control again when focus moves away. Turn it off to keep the reading control you selected. In tables, **Rows and columns** is selected this way only with **Navigation** > **Switch to table navigation in tables** on.

The **Reading controls** screen sets which reading controls are in the list and in what order. It also has reading control lists, custom reading controls and the letters for **Write the letter of a reading control**, a command that selects a reading control by the letter you write on the screen, such as H for **Headings**. These are described in [](#commands).

By default, the list has these navigation reading controls: **Characters**, **Words**, **Lines**, **Paragraphs**, **Headings**, **Links**, **Controls**, **Screen search** and, in tables, **Rows and columns**. You can add the others on the **Reading controls** screen.

#### Read text in pieces {#reading-text}

These reading controls move through the text of the focused item, and then on to the next or previous item:

- **Characters**: one character at a time. A letter and the marks after it, such as കി or कि, are one character. With **Navigation** > **Stop on each mark in Indic scripts** on, the letter and each mark after it, such as a vowel sign, virama, anusvara, visarga or candrabindu, are characters of their own in Devanagari, Bengali, Gurmukhi, Gujarati, Odia, Tamil, Telugu, Kannada, Malayalam and Sinhala. A nukta stays with its letter. This works in text fields, also in selection mode, in the text of apps and on web pages. Off by default.
- **Words**: one word at a time.
- **Lines**: one line at a time.
- **Sentences**: one sentence at a time. A sentence ends at sentence punctuation, including Chinese 。！？, and at the end of a line. On web pages, a sentence that continues into another item, such as a link inside it, is read in parts. Not in the list by default, and not available in selection mode. The commands **Next sentence** and **Previous sentence**, in the **Navigate by text** category, move by sentence without the reading control.
- **Paragraphs**: one paragraph at a time.

In a text field that is being edited, these reading controls move the cursor, and swipes stay in the field. For editing text, see [](#typing). The gestures of a gesture profile, such as **Navigate by text**, stay in the focused item's text too. See [](#gestures-profiles).

SandFly also moves through text that an app draws itself and doesn't let screen readers move through, such as messages in Telegram. In that text, a line ends at a line break.

#### Move by kind of item {#reading-kinds}

These reading controls move to the next or previous item of one kind. Swipe down for the next one and swipe up for the previous one.

- **Default navigation**: one item at a time, as swiping right and left does. Not in the list by default.
- **Headings**, **Links** and **Controls**: headings, links, and items that you can use, such as buttons and text fields. These work in apps and on web pages. With **Links**, a swipe down from an item that has links moves to its first link before the items after it.
- **Windows**: other windows on the screen, such as the volume controls or the navigation bar. Not in the list by default.
- **Containers**: out of the current container to the next or previous one. Containers are lists, grids, scroll views, toolbars, tab bars, navigation bars, search bars and panes. A bar inside a bar, such as a search bar in a toolbar, counts as one. Going back moves to the start of the previous container, except on web pages. Not in the list by default.
- **Vertical navigation**: the item below or above. See [](#reading-vertical).
- **Place markers**: the items you marked on the screen. See [](#reading-place-markers). Not in the list by default.
- **Screen search**: the results of the last screen search. See [](#reading-search).
- **Scroll**: scrolls the list forward when you swipe up or right and back when you swipe down or left. When a list doesn't respond to scrolling, SandFly sends a swipe to the list instead. Not in the list by default.

The reading controls under **Element navigation** and **Heading levels** on the **Reading controls** screen, such as **Landmarks**, **Buttons**, **Edit fields**, **Lists** and **Tables**, move by the elements of web pages, and also work in apps. See [](#web).

**Reading controls** > **Links and Controls only in web content**, off by default, leaves **Links** and **Controls** out of the list outside web content. Gestures and keyboard shortcuts for the next or previous link or control still work everywhere.

#### Move by text or element without a reading control {#reading-navigation-commands}

You can assign a gesture or keyboard shortcut to move to the next or previous character, word, line, paragraph, heading, link, control, landmark, button, checkbox, radio button, edit field, combo box, focusable item, graphic, list, list item, table, visited link, unvisited link, or heading of a given level. These moves don't change the selected reading control. In the list of commands for a gesture, they are under **Navigate by text** and **Navigate by element**. See [](#gestures).

### Sliders {#reading-sliders}

**Adjust slider** moves a slider one step at a time, by swipe, keyboard shortcut, braille display command, or the volume keys with **Volume keys adjust sliders** on. The **Navigation** screen has these settings under **Sliders**:

- **Slider step**: **As the app sets it** (the default; a standard Android slider moves by 5% of its range), **1%**, or **Smallest step of the range**: 1 on a slider of whole numbers, 1% on other sliders. **1%** and **Smallest step of the range** apply to sliders whose value SandFly can set; other sliders use the app's step.
- **Skip steps that don't change the value**: after a step that leaves the spoken value the same, SandFly takes further steps in the same direction until the value changes, the slider reaches the end of its range, or 200 steps are taken. A touch or a focus change stops it. Off by default.

**Enter value**, in the actions of a slider whose value SandFly can set, opens a field for a value between the lowest and highest values shown. On a slider that is spoken as a percentage, such as a volume slider spoken as 30%, the field shows that percentage and takes a percentage from 0 to 100, such as 30 or 12.5.

### Read continuously {#reading-continuous}

SandFly can read every item, one after another, and scroll lists on the way:

- **Read from top**: reads from the first item on the screen.
- **Read from focused item**: reads from the focused item. It is in the SandFly menu by default.
- **Read from focused item by reading control**: reads from the focused item, and then only the items of the selected reading control, such as each heading or each link. A reading control that doesn't move between items of one kind reads every item.

These commands are in the **Reading** category of commands and have no gesture by default. You can run them from the SandFly menu, which a tap with three fingers opens, or assign them to a gesture or a keyboard shortcut. See [](#commands).

While SandFly reads continuously:

- Swipe right or left to skip to the next item or go back to the previous one. Reading goes on from there.
- Press the volume keys to change the speech volume.
- To stop reading, touch the screen or use another gesture.

The first time you start continuous reading, SandFly shows **How continuous reading works**. To show it each time, select **Always show this message**.

SandFly keeps the screen on while it reads. See [](#speech-stop).

### Scroll {#reading-scroll}

Swiping right and left scrolls lists by itself when the next item is off screen. You can also scroll yourself:

- To scroll forward, swipe right then left. This is **Scroll forward**.
- To scroll back, swipe left then right. This is **Scroll back**. At the top of a list, **Scroll back** pulls the list down, which refreshes it in most apps. Pulling needs Android 13 or later.
- To scroll the app directly, drag two fingers on the screen, as you would drag one finger without SandFly.

In the default gesture layout, two-finger swipes go to the app and scroll it. With **Gestures** > **Handle two-finger swipes in SandFly** on, as in the VoiceOver gesture layout, two-finger swipes run commands instead: by default **Scroll up**, **Scroll down**, **Scroll left** and **Scroll right**, which move the content in the direction of the swipe. They change sliders, number pickers, date pickers and time pickers only when these have focus. Where no item on the screen scrolls sideways, **Scroll left** and **Scroll right** send a one-finger swipe to the pager around the focused item, such as the folder tabs in Solid Explorer, or, when nothing in a pager has focus, to the only pager on the screen. These four commands need Android 11 or later, and aren't on watches.

In a PDF view that offers no scroll actions, such as the PDF viewer of Google Drive and other apps that use the Android PDF viewer library, **Scroll forward**, **Scroll back**, **Scroll up**, **Scroll down**, **Scroll left** and **Scroll right** send a one-finger swipe over the PDF view instead: up for **Scroll forward** and **Scroll up**, down for **Scroll back** and **Scroll down**, and left or right for **Scroll left** and **Scroll right**. The swipe goes over most of the view, so the document moves by most of a screen. This needs Android 13 or later.

When a list that scrolls up and down doesn't move for **Scroll forward** or **Scroll back**, SandFly sends a swipe up or down over the list instead, as the **Scroll** reading control does. This isn't done on the home screen or the lock screen, and needs Android 13 or later.

On a phone, if a two-finger scroll moves the focused item out of view, SandFly can move focus to a visible item in the same list. When you run **Scroll forward** or **Scroll back** from a list item, focus moves with the list.

When nothing on the screen can scroll that way, such as at the end of a list, **Scroll forward**, **Scroll back** and these four commands play the **Action done or end reached** sound. At the top of a list, **Scroll back** and **Scroll down** pull the list down instead, with no sound. From a braille display, **Scroll forward** and **Scroll back** play the **Braille command failed** sound instead.

These commands, in the **Scrolling** category, have no gesture by default:

- **Scroll to top** and **Scroll to bottom** scroll the list that has focus to its start or end, a page at a time, and then focus its first or last item. A touch, gesture or key stops them. Not on watches.
- **Refresh** scrolls the list to its top and pulls it down. It needs Android 13 or later.
- **Zoom in** and **Zoom out** spread two fingers apart or pinch them together on the focused item, or on the middle of the screen without focus, as on maps, photos and some home screens. The fingers move along the longer side of the item, at least 3 cm apart and within the screen. They need Android 11 or later.

While you scroll with two fingers, SandFly plays the scroll sound and a light vibration for each item that scrolls past. The pitch of the scroll sound rises from the top of the list to the bottom. Scrolls that SandFly makes to reach the next item make no sound. For sound and vibration settings, see [](#sound).

#### Scrolling during swipes {#reading-scroll-swipes}

These settings on the **Navigation** screen change how swipes scroll lists:

- **Scroll ahead to the next item**: When the focused item is the last item of a list on the screen, SandFly scrolls the list forward while it reads the item, until the next item is on the screen, so that the next swipe doesn't wait for a scroll. Focus stays on the item, and the scroll makes no sound. After a move back, SandFly scrolls back instead. It doesn't scroll ahead in text fields, in web content or during continuous reading, and stops when you touch the screen, press a key or a window changes. On by default.
- **Speak the next item while scrolling**: When a swipe has to scroll a list to reach the next item, SandFly focuses and reads the item as soon as it comes on the screen, while the list is still moving. At the edge of an Android scroll view, SandFly can move on as soon as it confirms that scrolling has reached the end. Turn it off to wait until the list slows down. On by default.
- **Speak items before they scroll into view**: When a swipe moves to an item that is only partly on the screen, SandFly reads it at once, including the parts still past the edge of the list, instead of waiting for the list to scroll. Off by default, because some apps keep hidden text outside an item instead of hiding it, and that text is then read.

### Lists and tables {#reading-lists-tables}

When focus enters or leaves a list, SandFly reads list information, such as the position of the item. **Verbosity** > **Speak list information**, **Speak grid and table information** and **Always speak number of list items** set what is read. See [](#verbosity).

The **List items** reading control and the list item gestures and keyboard shortcuts move to the next or previous item of the list that has focus. They pass over the buttons and other parts inside each item, such as the Share button of a post, and scroll the list when the next item is off screen. After the last item, they go on to the next list. Outside a list, they move to the next list item on the screen.

#### Navigate tables {#reading-tables}

In a table, the **Rows and columns** reading control moves by cell:

- Swipe down or up to move to the next or previous row.
- Swipe right or left to move to the next or previous column.

While **Rows and columns** is selected, swipe right and swipe left always move by column, whatever a gesture profile, an app gesture or a script assigns to them. When focus leaves the table, SandFly selects the earlier reading control again.

The **Row** and **Column** reading controls move only by row or only by column with swipes down and up. They aren't in the list by default. **Next row**, **Previous row**, **Next column** and **Previous column** are also commands, in the **Tables** category, that you can assign to gestures.

**Navigation** > **Switch to table navigation in tables**, off by default, selects **Rows and columns** when focus enters a table.

The table reading controls appear in the list only in tables. In Google Sheets, SandFly treats the grid of cells as a table, so the table reading controls and commands move between cells, and the actions of a cell include **Edit cell** and **Insert formula**.

Whether SandFly reads row and column numbers and column headers with each cell is set by **Verbosity** > **Speak row and column numbers** and **Read column headers**. See [](#verbosity). Keyboard commands that read the row and column headers are described in [](#keyboards).

#### Read new items in a list {#reading-new-list-items}

SandFly can read the items an app adds to a list while you do something else, such as the messages, gifts and joins in the chat of a TikTok live stream.

1. Move focus to an item in the list.
2. Open the SandFly menu and choose **Read new items in this list**.

SandFly then reads each item added to that list whenever its app shows the list, also after the app or the phone restarts. To stop, choose **Stop reading new items in this list** in the SandFly menu on an item in the list.

The item is in the SandFly menu only when the focused item is in a list or is a list. To leave it out of the menu, remove it in **SandFly menu**. See [](#commands-edit-menu).

The **Read new items in this list** command, in the **Reading** category, does the same for the list of the focused item: it turns reading the new items of the list on, or off when they are read. Outside a list, it says **Not in a list**. It has no gesture or keyboard shortcut by default.

- New items are read after the speech in progress, one at a time and at most two a second. When more arrive than SandFly can read, the oldest waiting are left out, so that at most five wait.
- Moving focus or other speech that you cause stops the item being read; the next new item is read after it.
- SandFly compares the rows on the screen with the rows before. Lists that add items at the end and lists that add them at the top both work. An item whose text changes, such as a gift counter, isn't read again.
- Rows that appear because you scroll the list aren't read.

**Verbosity** > **Read new items in lists** lists the lists whose new items are read, with the name of the app of each. Double-tap a list and choose **Remove**, or use **Remove** in its **Actions**, to stop reading its new items. **Remove all lists**, at the end, removes every list.

#### Monitor the focused item {#reading-monitor-item}

The **Turn monitoring of the focused item on or off** command, in the **Reading** category, monitors the focused item, such as a progress bar or a status text. SandFly announces **Item monitoring on**, and from then on reads the text of that item each time it changes, also after focus moves to other items. Run the command again to stop; SandFly announces **Item monitoring off**. It has no gesture or keyboard shortcut by default; see [](#gestures-change).

- SandFly reads the text, content description and state description of the item and of the items in it, such as the percent of a progress bar.
- A change is read after the speech in progress, at most two a second. When the text changes again before it is read, only the newest text is read.
- One item is monitored at a time. When the item or its window is no longer on the screen, monitoring stops and SandFly announces **Monitored item removed. Item monitoring off**. Monitoring also stops when SandFly pauses.
- Without a focused item, the command says **No item has focus**.

### Windows, containers and items below {#reading-windows}

- To move to the next window, swipe down with four fingers. To move to the previous window, swipe up with four fingers. These are **Next window** and **Previous window**.
- To move to the next container, swipe right with four fingers. To move to the previous container, swipe left with four fingers. These are **Next container** and **Previous container**, which stop at the same containers as the **Containers** reading control.

**Navigation** > **Move from the status bar and navigation bar to other windows**, off by default: When focus is in the status bar or the navigation bar, such as after you touch it, swiping past the first or last item of the bar moves into the app. When off, swipes go around the bar.

#### Vertical navigation {#reading-vertical}

The **Vertical navigation** reading control moves to the item below when you swipe down and the item above when you swipe up. It passes over the other items of the same row, such as the buttons beside the title of a video or the name of a file, and stays in the column of the focused item: from a key on a keypad, it moves to the key below or above. In a list, it stays in the list, and scrolls the list a page when there is no row below or above on the screen. At the end of the list, or outside a list, it moves to the item below or above on the screen, and plays the end sound when there is none.

The **Move to item below** and **Move to item above** commands make the same moves from a gesture or keyboard shortcut, without the reading control. **Move to item on the left** and **Move to item on the right** move to the nearest item on the screen in that direction. None of them has a gesture by default.

#### Place markers {#reading-place-markers}

A place marker marks an item on a screen that you want to come back to, such as a heading on a web page, the message field of a chat, or one message. Each screen of an app has its own markers, numbered 1 to 10. A screen is an app's activity, so in some apps, such as WhatsApp, all chats share one set of 10 markers. On a web page in a browser, each page has its own.

The commands are in the **Place markers** category. None has a gesture or keyboard shortcut by default.

- **Set marker** marks the focused item with the first free number. When all 10 are used, it moves the marker you used longest ago and says which item it was on. On an item that already has a marker, it says its number.
- **Set marker 1** to **Set marker 10** mark the focused item with that number. A marker that had the number moves to this item, and an item that had another marker gets the new number.
- **Go to marker 1** to **Go to marker 10** move to the marker with that number.
- **Next marker** and **Previous marker** move to the next or previous marker on the screen. In a list, they scroll to a marker further down or up when the list numbers its rows.
- **Return from marker** moves back to the item you were on before you jumped to a marker. See [](#reading-place-markers-return).
- **Delete marker** deletes the marker of the focused item, and **Delete all markers on this screen** deletes the screen's markers.
- **Manage place markers** lists the markers of every screen, to delete them. See [](#reading-place-markers-manage).

The **Place markers** reading control moves to the next marker when you swipe down and the previous one when you swipe up, in the order of the screen, and plays the end sound when there is no other. Turn it on in **Reading controls**.

Markers are kept when the app or the phone restarts. SandFly finds a marker's item again by its place on the screen and its text, so it is found after the screen turns or the phone unfolds, and after a web page loads again, as long as the item and the items around it are the same. When the item is in a list and isn't on the screen, SandFly scrolls the list to it. A list that can jump to a row jumps to the row the item was at. Otherwise SandFly scrolls a page at a time, playing a quiet sound for each page, at most 10 pages from where the list was: toward the item's row when the list numbers its rows, and up and then down when it doesn't. SandFly doesn't page toward a row more than 10 pages away, and doesn't scroll at all for a row past the end of the list. Touch the screen or press a key to stop. When the item isn't there, SandFly says that the marker isn't found, takes the list back to where it was, and leaves the marker and focus as they were. Focus moves only to an item that one node matches: a message with the same text in another chat isn't taken for the marked one, and when two items match equally, neither is focused.

Markers keep the text of the items they mark, but not what is typed in text fields or anything of password fields. They aren't included in settings backups or settings profiles, and can't be used while the phone is locked. Right after SandFly starts, an app's screen is known only once the app changes windows, and in a browser a page is known only when the address bar shows its address. Until then, SandFly says **Screen unknown** when you set or delete a marker.

#### Manage place markers {#reading-place-markers-manage}

**Place markers**, in SandFly settings, lists the screens that have markers. The **Manage place markers** command, in the **Place markers** category, opens the same list with the screen it was run on first, named **This screen**. The other screens follow, the one used most recently first. Each screen shows the name of its app, the name of the screen and its number of markers. The name of the screen is the title of its window, or of the page in a browser, when a marker was last set on it. Without a title, it is the name of the app's screen, such as **Conversation**, or **Page** in a browser.

- Double-tap a screen to list its markers, with the number and the text of each. A marker on an item without text shows its role, such as **Button**.
- Double-tap a marker and choose **Delete marker** to delete it. **Delete marker** is also in the **Actions** of each marker.
- **Delete all markers on this screen** deletes the markers of a screen, after you confirm when it has more than one. It is at the end of the screen's markers and in the **Actions** of each screen in the list.
- **Delete all markers**, at the end of the list, deletes the markers of every screen after you confirm.

The list can't be opened while the phone is locked.

#### Return from marker {#reading-place-markers-return}

**Return from marker**, in the **Place markers** category, moves back to the item you were on when you jumped to a marker with **Go to marker**, **Next marker**, **Previous marker** or the **Place markers** reading control: the position to return to.

- Jumping on from the marker to another keeps the position to return to, so **Return from marker** takes you back to where you started.
- Returning makes the item you leave the position to return to, so running the command again takes you back to the marker.
- There is one position to return to, on the screen of the last jump. On another screen, SandFly says **No position to return to on this screen**.
- SandFly finds the position to return to like a marker, scrolling a list to it. When it isn't there, SandFly says **Position to return to not found** and leaves focus where it is.

The position to return to isn't saved, and is forgotten when SandFly turns off.

### Focus when the screen changes {#reading-screen-changes}

When a window opens, or you go back to a screen, SandFly moves focus into it: to the item you were on, to the text field with the cursor, or to the first item. This also applies to SandFly menus and dialogs.

After you activate an item in a list, such as a folder in a file manager or a page in Settings, and go back, focus returns to that item when the list shows it again within two seconds. This also works in apps that change the list without opening a new window.

To leave focus where it is, turn off **Navigation** > **Move focus to new windows**. SandFly then reads only the name of the window, and the next swipe moves to the first item. Focus follows input focus only when you move input focus with a key, such as an arrow key or Tab. On TVs, focus always moves to new windows.

When the focused item disappears, such as an ad that collapses or a list row that is removed, SandFly focuses the item now at its place and reading goes on from there.

### Search the screen {#reading-search}

Screen search finds items on the screen by their text.

1. Swipe left then down. This is the **Screen search** command, in the **SandFly** category.
2. Type a word in the search field. SandFly lists the matching items and reads the number of matches.
3. Double-tap a result to move focus to it.

The search window also has **Next screen** and **Previous screen**, which scroll the screen behind it to search more of a list, **Clear input** and **Close search**.

After a search, the **Screen search** reading control moves between the results: swipe down for the next result and swipe up for the previous one. Screen search isn't on watches.

### Addresses and numbers {#reading-addresses}

The **Addresses and numbers** reading control lists the web addresses, email addresses, phone numbers and codes of 4 to 8 digits in the text of the focused item, also when the app doesn't make them links, such as in a chat message or in a notification with a one-time code.

1. On the **Reading controls** screen, add **Addresses and numbers**. It is off by default.
2. Focus the item, and select **Addresses and numbers**.
3. Swipe up or down until SandFly reads the address or number you want.
4. Double-tap. A web address opens, an email address opens a new email, a phone number opens in the phone app (**Call** and the number), and a code is copied (**Copy** and the code).

**Addresses and numbers** is also an item of the SandFly menu and a command, in the **Activation** category. **Reading controls** > **Addresses and numbers to include** turns each kind on or off: **Web addresses**, **Email addresses**, **Phone numbers** and **Codes**.

Phone numbers are found by the text classifier of Android, which also finds dates, times, street addresses and flight numbers. Digits in any of these, and digits joined to a word, a user name, a time or an amount, aren't listed as codes. Other numbers of 4 to 8 digits, such as a year in a headline, are listed as codes. The text is read when you swipe the reading control or open the SandFly menu, which can take up to a second. On Android 8, and when the text classifier doesn't answer within a second, only web and email addresses are listed.

### Math {#reading-math}

SandFly reads math in any app:

- **Equations on web pages**: MathML in Chrome, WebView and apps that show web pages, including MathJax and KaTeX pages. An equation is one item, read as math and followed by "math", such as "x squared plus 1 equals 0, math".
- **LaTeX in text**: LaTeX between `$` signs, `$$` signs, `\(` and `\)`, or `\[` and `\]`, or in an environment such as `\begin{equation}`, in the text of any item, such as an AI chat answer. **Verbosity** > **Read LaTeX as math** turns this off. Moving by character in a text field reads the characters.

Science notation is read too:

- **Chemistry**, from LaTeX's `\ce{…}`: "2 H 2 plus O 2 yields 2 H 2 O", charges such as "S O 4 2 minus", states such as "aqueous", and the equilibrium arrow.
- **Units** after numbers, from `\SI{…}{…}`, `\qty`, `\si`, `\unit`, `\mathrm{m/s^2}`, or typed text such as 9.8 m/s²: "9.8 meters per second squared".
- **Vectors**: bold letters ("bold v"), arrows ("vector v"), hats ("i hat"), "dot" and "cross" between vectors, and "magnitude of" between bars.
- **Physics**: derivatives, such as "the derivative of y with respect to x" and "the second partial derivative of f with respect to x", the physics package's `\dv`, `\pdv`, `\abs`, `\norm` and `\braket`, Dirac notation ("bra psi", "ket psi"), and nuclides ("C 14, atomic number 6").
- **Biology**: DNA, RNA and protein sequences in text, of 12 bases or 20 amino acids or more. See [](#reading-math-explore).

Short parts are read in short forms, such as "x squared", "a over b" and "square root of x". A longer part ends with "end fraction", "end root", "end power", "end sub" or "end absolute value". A matrix is read row by row, such as "the 2 by 2 matrix; row 1; a, b; row 2; c, d"; a larger matrix, or one with longer entries, says the column of each entry. A function defined by cases is read as "2 cases; case 1; x if x is greater than or equal to 0; case 2; …". On a braille display, equations and LaTeX are shown in the **Math braille code**. A braille display has one line, so a matrix is shown row after row, each row between enlarged brackets; in UEB, rows are separated by dots 4-5-6 and a space. See [](#braille-displays-settings).

#### Explore math {#reading-math-explore}

**Explore math** moves through the parts of the equation in the focused item, as MathCAT does in NVDA. Choose **Math and science** > **Explore math** in the SandFly menu, or use the **Explore math** command from the **Reading** group of **Commands**. SandFly says "Math explorer" and the first part.

- Swipe right or left: the next or previous part on the same level, such as the next term of a sum. Past the last part of a fraction, root or other part, the explorer moves out of it and on, such as "out of numerator, in denominator, 2".
- Swipe down: into the current part, such as "in numerator, x plus 1". A number or name of several characters, such as 365 or sin, is entered character by character.
- Swipe up: back out to the part around it.
- Double-tap: reads the whole equation.

A part is read with its place when you move into it: "in numerator", "in denominator", "in base", "in exponent", "in subscript", "in radicand", "in index", "in lower limit", "in upper limit", "in below" or "in above", and "in row" and "in column" in a matrix. At either end of the equation, SandFly says "start of math" or "end of math"; at a part with nothing inside it, "zoomed in all the way"; and at the whole equation, "zoomed out all the way". Any other gesture, or moving focus to another item, ends the explorer.

On a braille display, the whole equation is shown in the **Math braille code** while you explore, with dots 7 and 8 under the first and last cells of the current part.

With a physical keyboard, as with MathCAT in NVDA:

- Right Arrow and Left Arrow: the next or previous part.
- Down Arrow: into the current part. Up Arrow: back out.
- Home and End: the first or last part on the same level.
- Enter: where the part is, such as "in numerator, x".
- Space: reads the current part again.
- Shift+Space: what double-tap does.
- Escape: ends the explorer.

Only these keys without Ctrl, Alt or the SandFly key are taken; keyboard shortcuts work as before. With a braille display:

- Next item and previous item: the next or previous part.
- Next line and previous line: into the current part, or back out.
- Top and bottom: the first or last part on the same level.
- Activate (dot 8 by default): what double-tap does.
- Long press (Space with dots 3 5 6 by default): where the part is.
- A routing key: moves to the part of the equation under it.
- Back: ends the explorer.

Panning moves along the equation. Any other gesture, key or display command ends the explorer and then does what it does. The same keys and commands move through charts and sequences, whose current point or codon is shown on the display in words.

On an item with a DNA, RNA or protein sequence and no math, **Math and science** has **Explore sequence**: swipe right or left moves codon by codon, such as "codon 1, A T G, methionine", or amino acid by amino acid in a protein; swipe down moves into a codon base by base, and double-tap gives the kind, the length, the number of codons and the GC content.

In an item with text, the explorer reads the LaTeX in it, or else the parts of the text with math symbols, such as x² + 2x + 1 = 0, without the words around them.

#### Copy math {#reading-math-copy}

**Math and science** in the SandFly menu also has **Copy as LaTeX**, **Copy as Nemeth braille** and **Copy as plain text**, such as x² + √2. The **Math and science** item appears when the focused item has math or a sequence. To write math, see [](#typing-math).

### Charts {#reading-charts}

**Explore chart** moves through the data of a chart. Choose **Math and science** > **Explore chart** in the SandFly menu, or use the **Explore chart** command from the **Reading** group of **Commands**. SandFly finds the data in:

- a table of numbers, with labels in the first column and a series in each column of numbers;
- a chart whose bars, points or slices are labelled with their values, as accessible chart libraries such as Highcharts label them on web pages;
- a list of labelled values in text, such as "Jan: 32, Feb: 40, Mar: 28";
- the description of an item named as a chart, with values in a list such as "Awake 19%, REM 6%, Light 50%, Deep 23%", as in Samsung Health;
- a chart drawn as an image, or an item of an app whose description begins with "Chart" or whose resource ID names a chart, with no data in its description: read by the AI service for image descriptions, when on-device AI answers or **Describe image** may send images to it. SandFly plays the progress tones while it waits.

SandFly says "Chart explorer" and what the chart shows: its kind, title, the number of bars, points or slices, the lowest and highest values with their labels, and whether the values are rising, falling or show no clear trend; for a pie chart, the largest slice and its share. Then:

- Swipe right or left: the next or previous point, such as "Feb, 40", with a tone whose pitch rises with the value, from 220 Hz for the lowest value of the chart to 1760 Hz for the highest. On a line chart, the change from the point before follows, such as "up 8"; on a pie chart, the slice's share, such as "25 percent".
- Swipe down or up: the next or previous series, at the same point, such as "series 2 of 3, Osaka".
- Double-tap: plays the series as tones, one for each point, as an audio graph.

Any other gesture, or moving focus to another item, ends the explorer. The **Math and science** item offers **Explore chart** when the focused item has chart data, is an image named as a chart, such as "Bar chart of sales", or is a chart of an app, such as "Chart, Blood oxygen"; the command tries any image.

### Copy text from screen {#reading-copy-text}

**Copy text from screen**, a command in the **Text editing** category with no gesture by default, opens a window with the text on the screen as a list of check boxes.

The window lists the text on the screen. When the screen has a list or page that scrolls, **Scroll up** above the list and **Scroll down** below it scroll that list a page past the text listed so far and add the text of that page. SandFly announces "Added" and the number of pieces added. Checked pieces stay checked. When the list is at its start or end, SandFly says "No more text". The list scrolls back to where it was when the window closes.

1. Run **Copy text from screen**.
2. Under **Granularity**, choose how the text is divided: **Addresses and numbers**, **Characters**, **Words** or **Paragraphs**. **Words** is selected first.
3. Check the pieces you want. To check a range, double-tap and hold the first piece and then the last, or use the **Start selection** and **End selection** actions. **Select all** checks every piece.
4. Select **Copy**. The checked pieces are copied in order: words with a space between them, characters with nothing between them, paragraphs with a blank line between them, and addresses and numbers one per line.

**Addresses and numbers** lists every web address, email address, phone number and code on the screen as written, so that you can copy a phone number instead of calling it. It appears only when the screen has any, and lists every kind, whatever **Addresses and numbers to include** is set to. Finding them can make the window take up to a second longer to open.

The window holds at most 1,000 pieces; when the text is longer, it reads "List cut off at" and the number of pieces. For other ways to copy text, see [](#typing).

### Read app widgets {#reading-app-widgets}

**App widgets**, in SandFly settings, adds widgets of other apps, such as a weather forecast, the next departures from a stop or the progress of a download, so that SandFly reads their text without going to the home screen. The widgets aren't shown on the screen.

- **Add widget** lists the apps that have widgets, then the widgets of the app you choose. The first time, Android asks whether to allow SandFly to create widgets and access their data. A widget with settings, such as the city of a weather widget, opens them before it is added.
- Each widget is named after its app and the widget, such as "Weather: Forecast". It has the actions **Show text**, which shows its text in a dialog, **Widget settings**, for widgets whose settings can be changed after they are added, **Rename** and **Remove**. Choosing a widget lists the same actions.
- "Widget not available" under a widget means that its app doesn't show it now. A widget whose app is uninstalled leaves the list.

Each widget has a **Read widget** command, such as **Read widget: Weather: Forecast**, in the **App widgets** category, without a gesture or keyboard shortcut until you assign one. It reads the text the widget shows, in the order of the widget's views, such as "Stop A, 12:05, Line 4", and the description of icons without text. A list in a widget is read up to its first 30 items. A widget with a list that its app loads can take up to 2.5 seconds. When the widget shows no text, SandFly says "No text in widget"; when it can't be read, "Widget not available".

To add widgets to **Speak status**, turn on **App widgets** in **Verbosity** > **Status readout**. See [](#verbosity-status-readout).

Scripts read widgets with `sf.widgets`. See [](#api-scripting).

A widget shows what its app sent last; an app that updates its widget only now and then shows older information there too. **App widgets** isn't shown on watches and TVs.

### Navigation settings {#reading-navigation-settings}

The **Navigation** screen in SandFly settings has these settings:

- **Wrap around**: Swiping past the last item goes to the first, and past the first goes to the last. On by default. See [](#reading-wrap).
- **Stop at the last item before wrapping**: The first swipe past the end stops there; the next one wraps. On by default.
- **Wrap around in reading controls**: Values of reading controls go around from the last to the first. Follows **Wrap around** until you change it.
- **Move from the status bar and navigation bar to other windows**: Swipes past the end of a system bar move into the app. Off by default. See [](#reading-windows).
- **Move focus to new windows**: Focus moves into windows that open. On by default. See [](#reading-screen-changes).
- **Speak items before they scroll into view**: Items partly off screen are read before the list scrolls. Off by default. See [](#reading-scroll-swipes).
- **Scroll ahead to the next item**: Lists scroll ahead while the last item on the screen is read. On by default.
- **Speak the next item while scrolling**: The next item is read as soon as it comes on the screen. On by default.
- **Focus text inside items separately**: which text and states inside an item get focus of their own, so that you can reach them by swiping and by touch. Activating a piece of text inside an item activates the item. The command **Focus text inside items separately**, in the **Navigation** category, goes through the choices and reads the one chosen.
  - **Off**, the default: the item is read as one.
  - **Only text not in the item's label**: a piece of text or a state gets focus of its own only when the item doesn't already say it, as when the app gives the item a label that leaves out text shown in it. Case, punctuation and spacing are ignored when comparing. The item keeps its focus.
  - **Always**: each piece of text and each state gets focus of its own. The item itself keeps focus only when it has text, a state or actions of its own.
- **Focus unlabeled buttons inside items**: a button without a label inside another item, such as an unlabeled image that an app made clickable inside a clickable row, gets focus of its own, so that you can reach it by swiping and by touch. It is read like other unlabeled buttons, and can be given a custom label; see [](#scripts-labels). Off by default. Buttons with a label inside items always get focus of their own.
- **Switch to table navigation in tables**: **Rows and columns** is selected when focus enters a table. Off by default. See [](#reading-tables).
- **Smart browse mode** and **Remember browse mode in each app**: See [](#web).
- **Stop on each mark in Indic scripts**: Moving by character stops on a letter and on each vowel sign, virama or other mark after it. Off by default. See [](#reading-text).
- **Slider step** and **Skip steps that don't change the value**, under **Sliders**: See [](#reading-sliders).
- **Read Telegram reply quotes with the message**, under **Apps**: See [](#reading-telegram).

#### Telegram {#reading-telegram}

In Telegram and apps built from it, such as Nekogram:

- With **Navigation** > **Read Telegram reply quotes with the message** on, which is the default, SandFly reads the quote of the message that a message replies to with the message, after the time, as "replying to" the sender and the text. The quote isn't focused on its own; **Go to quoted message**, in the actions of the message, shows the quoted message. Turn the setting off to have the quote as an item of its own; **Go to quoted message** isn't offered then.
- The Share button beside each message in a channel isn't focused when you swipe or touch the screen. It is in the actions of the message, under the name Telegram gives it, such as **Share**.
