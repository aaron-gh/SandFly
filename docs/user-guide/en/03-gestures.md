## Gestures {#gestures}

SandFly runs a command for each gesture you make on the touch screen: swipes, taps, slides from the edges of the screen, two-finger turns and more. Most gestures can run any command, and you can change them in **Gestures**. This chapter describes the kinds of gestures, the settings on the **Gestures** screen, gestures in single apps and gesture profiles.

The commands that each gesture runs by default are listed in [](#appendix-gestures). The commands themselves are described in [](#commands).

### How SandFly recognizes gestures {#gestures-recognition}

A touch that rests on the screen or moves slowly is touch exploration: SandFly reads the item under the finger. A touch that moves quickly, or taps, is a gesture. See [](#reading) for touch exploration.

On Android 13 and later, SandFly recognizes gestures itself. Many gestures in this chapter need this: the rotor, edge gestures, corner gestures, the scrub, pinch and spread, swipe and hold, three-part swipes, two-stroke swipes, tap then swipe, hold gestures, two-finger angle gestures, the one-finger triple-tap and quadruple-tap, the quadruple-tap with three fingers, the two-finger double-tap at the top and bottom of the screen and the four-finger taps on the top or bottom half of the screen. The timing settings on the **Gestures** screen need it too. Gestures with two or more fingers need Android 11 or later.

Recognition by SandFly is controlled by **Developer settings** > **Handle gestures in SandFly**, which is on by default. When you turn it off, Android recognizes gestures, and the gestures and settings above are not available. Turn SandFly off and on again after you change this setting.

### Taps {#gestures-taps}

- **One finger**: double-tap activates the focused item, and double-tap and hold touches and holds it; see **Double-tap and hold** in [](#gestures-timing). These gestures can't be changed. **Triple-tap** and **Quadruple-tap**, in the **1 finger** category, do nothing by default and work anywhere on the screen. They aren't on watches.
- **Two, three and four fingers**: a tap, double-tap and triple-tap with each number of fingers, and double-tap and hold. Two and three fingers also have triple-tap and hold, and three fingers have tap and hold and a quadruple-tap.
- **Two fingers at the top and bottom**: **Double-tap with 2 fingers, top and bottom** is a separate gesture. While it has a command, a two-finger double-tap with one finger in the top third of the screen and the other in the bottom third runs it instead of **Double-tap with 2 fingers**. Top and bottom are the ends of the device held upright: on a phone, the earpiece end and the charging port end, also when the screen is turned sideways.
- **Four fingers on half of the screen**: **Tap with 4 fingers on top half** and **Tap with 4 fingers on bottom half** are separate gestures. While one of them has a command, a four-finger tap with all four fingers on that half runs it instead of **Tap with 4 fingers**. A four-finger tap with fingers on both halves is **Tap with 4 fingers**.

A tap with two, three or four fingers runs its command as the fingers lift, unless a longer gesture that starts with the same taps has a command, such as a further tap, a tap and hold, or a tap then swipe. Then SandFly waits for the next tap. When any finger moves during a multi-finger tap, the touch is no longer a tap. A quadruple-tap with three fingers always runs at once.

A one-finger double-tap runs as the finger lifts, unless **Triple-tap** or **Quadruple-tap** has a command. Then SandFly waits for a further tap, and a double-tap activates after that wait. A triple-tap waits only while **Quadruple-tap** has a command. In a corner with a corner gesture, taps are corner taps; see [](#gestures-corners).

**Time between one-finger taps** sets how long SandFly waits for a further one-finger tap. See [](#gestures-timing).

### Swipes {#gestures-swipes}

A swipe moves one or more fingers quickly across the screen in one direction. One-finger swipes left and right move to the previous and next item, and swipes up and down change the value of the current reading control. See [](#reading).

Two-finger swipes either scroll the app or run SandFly commands; see [](#gestures-two-finger-swipes). Three- and four-finger swipes run SandFly commands.

#### Back-and-forth and angle gestures {#gestures-two-direction}

A back-and-forth gesture swipes one way and back without lifting the finger, such as **Swipe up then down**. An angle gesture swipes one way and then turns at a right angle, such as **Swipe down then right**. They are in the **1 finger back-and-forth** and **1 finger angle** categories of the **Gestures** screen.

**2 finger angle** has eight angle gestures with two fingers, such as **Swipe up then right with 2 fingers**. They do nothing by default, work only while **Handle two-finger swipes in SandFly** is on, and are hidden while it is off. Two fingers moved one way and back are the scrub, so there are no two-finger back-and-forth gestures.

**Recognize swipes before lifting** turns off and hides the one-finger back-and-forth and angle gestures and the two-finger angle gestures. See [](#gestures-swipes-before-lift).

#### Three-part swipes {#gestures-three-part}

A three-part swipe moves one finger in three directions without lifting it, each part turning from the one before, such as **Swipe right, up, then right** or **Swipe up, down, then up**. The 36 gestures are in the **Three-part swipes** category of the **Gestures** screen. They do nothing by default, and a three-part swipe without a command isn't recognized. Each part needs the length of a part of an angle gesture. **Recognize swipes before lifting** turns off and hides them. Not on watches.

#### Swipe and hold {#gestures-swipe-and-hold}

Each one-finger swipe, back-and-forth swipe and angle swipe has a version that ends with the finger resting on the screen, such as **Swipe right and hold** or **Swipe left then up and hold**. Swipe, then keep the finger still: the command runs when the hold time ends, before you lift the finger. Lifting sooner makes the ordinary swipe. After the command runs, with **Explore after gestures that run before lifting** on, moving the same finger explores the screen, such as the app the command opened, and with **Lift to activate** lifting activates the item under it; when the command opened the circle menu, the finger moves in the menu instead.

**Run swipe and hold after lifting** runs the command when you lift the finger after the hold time instead, and the finger explores nothing before it lifts. Moving the finger after the hold time doesn't change the gesture. The switch is on the **Gestures** screen, and on each gesture profile, each app in **Gestures in apps** and each rule of **Gestures on items**, where it starts as the **Gestures** screen has it. A swipe and hold follows the switch of the profile, app or rule that gives it its command; for a command from the **Gestures** screen or a script, the gesture profile in use decides. It is off by default.

**Explore after gestures that run before lifting** applies to every gesture other than a swipe that runs its command while the finger is still down, such as a swipe and hold or a double-tap and hold set to **Assigned command**. With it on, moving the finger after the command runs explores the screen. A swipe that runs before you lift, such as with **Recognize swipes before lifting**, never explores with the rest of the touch. With it off, the rest of the touch does nothing until you lift the finger. When the command opened the circle menu, the finger moves in the menu either way. The switch is on the same screens as **Run swipe and hold after lifting** and follows the same order. It's on by default.

A pause shorter than the hold time where an angle or back-and-forth swipe turns stays part of that swipe. A longer pause is the swipe and hold of the first direction, when that has a command.

These 16 gestures are at the end of the **1 finger**, **1 finger back-and-forth** and **1 finger angle** categories and do nothing by default. A swipe and hold without a command isn't recognized, so swipes work as before until you assign one. **Hold time after a swipe** sets the rest; see [](#gestures-timing). Not on watches.

#### Two-stroke swipes {#gestures-two-stroke}

A two-stroke swipe is two one-finger swipes with the finger lifted between them, such as **Swipe right, lift, then swipe up**. Either swipe can be a one-direction, back-and-forth or angle swipe, such as **Swipe up then left, lift, then swipe right** or **Swipe up, lift, then swipe right then down**, which makes 256 gestures, including the same swipe twice. They do nothing by default. On the **Gestures** screen, the 16 made of one-direction swipes are in the **Two-stroke swipes** category, those that start with a one-direction swipe and end with a back-and-forth or angle swipe are in **Two-stroke swipes ending with back-and-forth or angle**, and the others are in a category for each first swipe, such as **Two-stroke swipes starting with Swipe up then left**.

They work only while **Time between two-stroke swipes** is set; see [](#gestures-timing). While it's **Off**, the two-stroke swipe categories are hidden. The second swipe must start within that time after the first lifts. After a swipe, SandFly waits for a second swipe only when a two-stroke swipe that starts with that swipe has a command, in the gesture layout, the gesture profile in use or the gestures of the app; other swipes run at once. When the time passes, or the next touch is a tap, touch exploration or a gesture with more fingers, the first swipe runs as an ordinary swipe.

A two-stroke swipe that starts with a back-and-forth or angle swipe makes no one-direction swipe wait for a second swipe, so commands can go on two-stroke swipes while one-direction swipes run at once. A back-and-forth or angle swipe in a two-stroke swipe with a command is recognized even when it has no command of its own. **Recognize swipes before lifting** turns off and hides the two-stroke swipes with a back-and-forth or angle swipe. Not on watches.

### Rotor {#gestures-rotor}

Turn two fingers on the screen like a dial to choose a reading control: clockwise for the next reading control and counterclockwise for the previous one. Then swipe up or down to change its value. Reading controls are described in [](#commands).

Each step of the turn moves one reading control, so you can keep turning to move further. **Gestures** > **Rotor turn per step**, under **2 fingers**, sets the step from 15 to 60 degrees. The default is 30 degrees, a twelfth of a turn. Choose a larger step if you often move past the reading control you want. Scrolling with two fingers doesn't turn the rotor.

You can assign other commands to **Rotate clockwise with 2 fingers** and **Rotate counterclockwise with 2 fingers**.

### Scrub, pinch and spread {#gestures-scrub-pinch-spread}

To scrub, move two fingers quickly one way across the screen and back, each stroke about a centimeter long. By default, the scrub goes back. Two fingers moved one way only still scroll. While a scrub is still possible, a sideways scroll with two fingers can wait up to about half a second before it starts.

**Pinch with 2 fingers**, **Spread with 2 fingers** and the same gestures with 3 and 4 fingers do nothing by default. A pinch or spread counts once the fingers have moved about half a centimeter toward or away from their middle, without moving together or turning much. While a two-finger pinch or spread has a command, a two-finger movement that pinches more than it moves waits before it reaches the app, so apps that zoom with two fingers may not zoom until both are set to **Unassigned**.

The scrub, pinch and spread aren't on watches.

### Edge gestures {#gestures-edges}

Edge gestures start at the very edge of the screen, such as on the gesture navigation bar or the status bar. They are in the **Edges** category of the **Gestures** screen and aren't on watches. **Use Android navigation gestures** turns them off and hides them; see [](#gestures-android-navigation).

#### Slide in from an edge {#gestures-edges-slide-in}

Slide one finger in from an edge:

- **Swipe up from the bottom edge**: after about 1 cm, SandFly plays a click like a home button. Lift there to go to the home screen. Keep sliding about 4 cm more to a second click, and lift there for **Long swipe up from the bottom edge**, which opens the recent apps.
- **Swipe down from the top left** opens notifications and **Swipe down from the top right** opens quick settings, after the same first click. **Long swipe down from the top left** and **Long swipe down from the top right**, at the second click, do nothing by default.
- Right from the left edge and left from the right edge. The top half and bottom half of each side edge are separate gestures, each with a short and a long swipe, such as **Swipe right from the left edge, top half**. They do nothing by default.

Only slides that have a command click. A slide without a command at the first click stays an ordinary swipe until the second click; a long swipe without a command has no second click. Lifting before the first click makes an ordinary swipe.

Sliding back from the second click to the first plays one short tap, and sliding back to the edge plays two; lifting at the edge cancels the gesture. Touching the edge, the first click and the second click each play a sound that rises with each stage. The sounds and vibrations can be turned off in **Individual sounds and vibrations**; see [](#sound).

A slide that starts away from the edge, or that takes longer than about half a second to reach the first click, is an ordinary swipe or touch exploration. A finger that rests at the edge for 0.2 seconds starts touch exploration.

In a corner, the direction of the slide chooses the gesture. A slide that fits two gestures uses the top or bottom edge, and a slide in comes before a slide along an edge.

#### Slide along an edge {#gestures-edges-slide-along}

You can also slide one finger along an edge: up or down the left or right edge, or left or right along the top or bottom edge, such as **Swipe up along the left edge**. Start at the very edge and keep the finger near it. The command runs when you lift after sliding the distance to the first click. These gestures do nothing by default and play no edge sounds or vibrations.

#### Scroll along an edge {#gestures-edges-scroll}

To scroll apps with one finger along an edge, turn on **Scroll with one finger along the left edge**, **Scroll with one finger along the right edge**, **Scroll with one finger along the top edge** or **Scroll with one finger along the bottom edge** under **Edges**. All are off by default. A slide along that edge then moves the content of the app with the finger, as a two-finger slide does: up and down along the left and right edges, left and right along the top and bottom edges.

While an edge scrolls, the gestures that slide along it are not used. Slides in from the edge stay gestures, and so do slides up and down from the corners.

#### Edge menus {#gestures-edge-menus}

The left, right, top and bottom edges can each be a menu of commands. To set up an edge menu:

1. Go to **Gestures** > **Edges** > **Left edge menu**, **Right edge menu**, **Top edge menu** or **Bottom edge menu**.
2. Turn on **Use the left edge as a menu**, or the switch of that edge.
3. Choose **Add command**, and choose a command from the same list as for gestures. Commands already in the menu aren't listed. The list stays open, so you can choose more commands; go back when you are done. A menu has up to 20 commands.

Each command has **Change command**, **Move up**, **Move down**, **Move to top**, **Move to bottom**, **Move before…** and **Remove**. **Move before…** lists the other items of the menu and moves the command right before the one you choose. After a move, SandFly announces the new position, such as "Position 1 of 15".

To use the menu, start at the very edge and slide along it: up or down the left and right edges, left or right along the top and bottom edges. The commands divide the length of the edge equally, from the top or from the left, so each command is always at the same place. SandFly speaks the name of each command with a tick when the finger reaches it, and lifting runs the command under the finger. Commands that change a profile or open an app start with the name, such as "Spanish, voice profile" or "Gmail", and the web list commands leave out "Show", such as "Links list". Moving in from the edge more than three times the edge width, and at least 1.5 cm, speaks "Cancel", and lifting there runs nothing; moving back to the edge returns to the commands.

The menus of the left and right edges start away from the corners, which belong to the top and bottom edges. The menus of the top and bottom edges start anywhere along them, including the corners.

While an edge is a menu, the gestures that slide along it and scrolling along it are not used. Slides in from that edge stay gestures, unless the menu goes in from the edge, as described below. A slide that starts on the keyboard is not a menu, so the keys at the edge type as usual, also for a bottom edge menu.

To slide in from the edge instead, turn on **Slide in from the edge** on the same screen; it can be changed while the edge is a menu. Each edge has its own switch, off by default. Start at the very edge and slide in toward the middle of the screen. The menu starts at the distance to the first click, and the commands divide the rest of the width, or of the height for the top and bottom edges, equally, from the distance to the first click to the other edge of the screen, so each command is always at the same place. Sliding back toward the edge goes back through the commands. Moving across the slide more than three times the edge width, and at least 1.5 cm, speaks "Cancel", and lifting there runs nothing; moving back returns to the commands. The menu then replaces the slides in from that edge, including from its corners, and the gestures and scripts that use them, such as Home and Overview from the bottom edge or the notification shade from the top edge. In a corner, a slide in from the side edge with a gesture comes before a menu along the top or bottom edge. The gestures that slide along the edge and scrolling along it work again. With scrolling along that edge on, a slide in that drifts along the edge early on scrolls instead.

#### Split a side edge menu into halves {#gestures-edge-menu-halves}

The left and right edge menus can be split into a top half and a bottom half, each with its own commands:

1. Go to **Gestures** > **Edges** > **Left edge menu** or **Right edge menu**.
2. Turn on **Split into top and bottom halves**. It can be changed while the edge is a menu.

The screen then shows **Top half** and **Bottom half**, each with its commands and submenus, **Add command** and **Add submenu**. The commands that the menu had before go in the top half. Each half holds up to 20 items. Turning the switch off keeps the bottom half, and only the top half is used.

With **Slide in from the edge** on, a slide in from the top half of the edge goes through the commands of the top half, and a slide in from the bottom half through those of the bottom half. A slide in from a half without commands is an edge gesture, such as **Swipe right from the left edge, bottom half**. With **Slide in from the edge** off, the commands of the top half divide the top half of the edge equally, and those of the bottom half the bottom half; sliding along the edge goes from one half to the other.

**Add to edge menu** on the screen of a command lists the halves separately, such as **Left edge menu** > **Top half**. A submenu opened from either half, or from the other edge, uses the whole edge until the edge returns to its own menu.

#### Edge submenus {#gestures-edge-submenus}

An edge menu can hold submenus, and a submenu can hold commands and more submenus. Choose **Add submenu** on the menu's screen and type a name. A submenu holds up to 20 items and is one of the 20 items of the menu that holds it. Each submenu has **Open**, the same move actions as a command, **Rename** and **Delete**. A submenu's screen has **Open on the other edge**, off by default, **Add command**, **Add submenu**, **Rename** and **Delete**.

SandFly speaks a submenu with "menu" after its name, such as "Media menu". Lifting on it opens it:

- With **Open on the other edge** off, the submenu's items replace the items on the same edge.
- With **Open on the other edge** on, the submenu's items go on the opposite edge: right for left, bottom for top, and the other way round. That edge shows them also when it is not a menu. The edge the submenu was chosen on keeps its items.

SandFly then speaks the submenu and its edge, such as "Media menu, right edge". The items divide the edge as the menu's own commands do, and go along the edge or in from it as the menu the submenu was opened from does. Lifting on a command runs it, and both edges return to their own menus. Lifting where SandFly says "Cancel" returns that edge to the menu before and speaks its name. Any other touch, such as a swipe or touch exploration, closes all open submenus. A submenu without commands is left out of the menu.

#### Edge settings {#gestures-edge-settings}

Under **Edges** on the **Gestures** screen:

- **Edge width**: how far from the edge a touch can start, from 0.2 to 2 cm. The default is 0.5 cm.
- **Distance to first click**: how far you slide in from the edge, or along it, to the first click, from 0.5 to 2 cm. The default is 1 cm.
- **Distance from first to second click**: how far you slide on to the second click, from 1 to 5 cm. The default is 4 cm.
- **Speak command at each click**: at each click of a slide in from an edge, SandFly speaks the command that lifting there runs, such as "Home". Off by default.

### Corner gestures {#gestures-corners}

Each corner of the screen has five one-finger gestures, under **Corners**: tap, double-tap, triple-tap, double-tap and hold, and triple-tap and hold, such as **Double-tap top left corner**. They do nothing by default. **Use Android navigation gestures** turns them off and hides them; see [](#gestures-android-navigation).

A corner with no command assigned works as usual. In a corner with a command assigned, taps that SandFly doesn't use are ordinary taps: a double-tap still activates. A double-tap waits for a third tap only while the corner has a triple-tap command. A touch that moves, adds a finger, or rests without a hold gesture is an ordinary touch, so swipes and edge gestures from the corner still work. Corner gestures don't start on the keyboard.

- **Corner size**: the size of the square at each corner, from 0.5 to 2 cm. The default is **Same as edge width**, which is at least 0.5 cm.
- **Corner tap time limit**: how long a tap in a corner can stay down before it counts as a hold, from 0.15 to 0.5 seconds. The default is **System default**. A tap whose hold gesture has a command is that hold after **Tap and hold time** when that is shorter.

Not on watches.

### Tap, then swipe {#gestures-tap-then-swipe}

The **Tap, then swipe** category has gestures that tap once, twice or three times with two, three or four fingers and then swipe with as many fingers, such as **Double-tap, then swipe up with 2 fingers**, in the **2 fingers**, **3 fingers** and **4 fingers** categories inside it. Its **2-finger tap, 1-finger swipe** category has gestures that tap with two fingers and then swipe with one finger, such as **Tap with 2 fingers, then swipe up with 1 finger**. They do nothing by default.

The swipe is the next touch after the last tap and must start within 0.25 seconds of it. While one of these gestures has a command, the taps it starts with wait for the swipe. Not on watches.

### Hold gestures {#gestures-hold}

A hold gesture is one finger held on the screen while other fingers tap or swipe, such as **Hold, then swipe right with 1 finger**. The held finger stays down, so the gesture can be repeated: hold one finger, swipe right with another, and swipe right again. The **Hold, then gesture** category has these gestures in its **1 finger**, **2 fingers**, **3 fingers**, **Edges** and **Corners** categories:

- With 1, 2 or 3 fingers: tap, double-tap and triple-tap, the swipes up, down, left and right, and the back-and-forth and angle swipes, such as **Hold, then swipe up then left with 2 fingers**.
- With 2 fingers: **Hold, then rotate clockwise with 2 fingers** and **Hold, then rotate counterclockwise with 2 fingers**. The two fingers turn around each other, as for the rotor. The first step comes after a turn of 20 degrees, and each further step after **Rotor turn per step**, while the fingers stay down.
- Edges: a swipe in from each edge, and a swipe along each edge, such as **Hold, then swipe up from the bottom edge** and **Hold, then swipe down along the right edge**. The swipe starts within the edge zone; see [](#gestures-edge-settings).
- Corners: a tap, double-tap and triple-tap in each corner, such as **Hold, then tap top left corner**. The corner size is that of corner gestures.

They do nothing by default. SandFly recognizes them only while one of them has a command, and only when the held finger has been down, away from the keyboard and without a swipe, for **Time between one-finger taps** plus 0.05 seconds, 0.3 seconds by default, before the next finger lands. The gesture runs when its fingers lift. While the other fingers are down, and after a gesture runs until the held finger moves about 1 cm, the held finger doesn't move accessibility focus, and lifting it activates nothing.

Each of these gestures can also have a command for the finger held in one half or quarter of the screen, in the categories **Hold in top half, then gesture**, **Hold in bottom half, then gesture**, **Hold in left half, then gesture**, **Hold in right half, then gesture**, **Hold in top left quarter, then gesture**, **Hold in top right quarter, then gesture**, **Hold in bottom left quarter, then gesture** and **Hold in bottom right quarter, then gesture**, such as **Hold in top half, then swipe right with 1 finger**. Where the held finger is when the other fingers land decides. The command of its quarter runs first; without one, the command of its top or bottom half, then of its left or right half, then the command of **Hold, then gesture**.

A tap with one finger is a split tap, which activates the item under the held finger, unless **Hold, then tap with 1 finger** has a command. Not on watches.

To practise hold gestures, use the **Hold, then gesture** and **Hold in a half or quarter, then gesture** groups of the gesture trainer, or **Try gesture** in the list of commands of a hold gesture. See [](#gestures-trainer).

### Back tap {#gestures-back-tap}

Tap the back of the phone two, three or four times with a finger to run **Double tap on back**, **Triple tap on back** or **Quadruple tap on back**, under **Back tap** on the **Gestures** screen. They do nothing by default. SandFly detects the taps with the accelerometer, only while the screen is on, SandFly isn't paused and a back tap has a command or a running script uses it. Taps while you touch the screen don't count.

**Back tap sensitivity** sets how hard a tap must be: **Low** needs the hardest taps, **High** the lightest. The default is **Medium**. Raise it if taps are missed, and lower it if back taps run when you put the phone down or carry it. It is one setting for all back taps, also shown in the **Back tap** category of each gesture profile, and on the screen of an app in **Gestures in apps** or of a rule in **Gestures on items** that has a back tap.

Taps wait for a following tap only while a gesture with more taps has a command or a running script uses it: a double tap runs sooner when **Triple tap on back** and **Quadruple tap on back** have no command. Back tap isn't on watches or TVs. Back taps still work while touch is locked; see [](#touch).

### Shake {#gestures-shake}

Shake the phone quickly back and forth to run **Shake**, under **Shake** on the **Gestures** screen. It does nothing by default. A shake is at least two swings each way within about two thirds of a second. Shaking that goes on runs **Shake** once; the next shake counts after the phone has been still for a moment. SandFly detects shakes with the accelerometer, only while the screen is on, SandFly isn't paused and **Shake** has a command or a running script uses it.

**Shake sensitivity** sets how hard the phone must be shaken: **Low** needs the hardest shakes, **High** the lightest. The default is **Medium**. It is one setting for all shakes, also shown in the **Shake** category of each gesture profile, and on the screen of an app in **Gestures in apps** or of a rule in **Gestures on items** that has **Shake**.

Shake isn't on watches or TVs, and works while touch is locked.

### Fingerprint gestures {#gestures-fingerprint}

On phones whose fingerprint sensor reports swipes, the **Fingerprint gestures** category has **Swipe up on fingerprint sensor**, **Swipe down on fingerprint sensor**, **Swipe left on fingerprint sensor** and **Swipe right on fingerprint sensor**. The category is hidden on other phones. Gesture profiles don't change fingerprint gestures.

### The Gestures screen {#gestures-screen}

**Gestures** in SandFly settings has, from the top:

- **Search**: a field that stays at the top while the list scrolls. As you type, it lists the gestures that have each word you typed in their names or in the commands they run, in place of the screen's list, and SandFly says how many it found. Choosing a gesture opens its list of commands. Clear the field to see the screen's list again. See [](#getting-started-search).
- **Perform gesture**: opens the list of commands of the gesture you make. See [](#gestures-perform).
- **Practice gestures**: opens a page where SandFly says what each gesture you make does. See [](#gestures-practice).
- **Gesture trainer**: see [](#gestures-trainer).
- **Reset gesture settings**: see [](#gestures-reset).
- **Export to file** and **Import from file**: see [](#gestures-files).
- **Gesture layout** and **Handle two-finger swipes in SandFly**: see [](#gestures-layout) and [](#gestures-two-finger-swipes).
- The timing settings: see [](#gestures-timing).
- **Recognize swipes before lifting**: see [](#gestures-swipes-before-lift).
- **Use Android navigation gestures**: see [](#gestures-android-navigation).
- **Mirror gestures in right-to-left languages**: see [](#gestures-mirror-rtl).
- **Gestures in apps**, **Gestures on items**, **Gesture profiles**, **Gesture order**, **Quick Tasks** and **App shortcuts**: see [](#gestures-in-apps), [](#gestures-on-items), [](#gestures-profiles), [](#gestures-order), [](#gestures-quick-tasks) and [](#gestures-app-shortcuts).
- The gesture categories: **1 finger**, **1 finger back-and-forth**, **1 finger angle**, **Edges**, **Corners**, **2 fingers**, **2 finger angle**, **3 fingers**, **4 fingers**, **Tap, then swipe** (with **2 fingers**, **3 fingers**, **4 fingers** and **2-finger tap, 1-finger swipe** inside it), **Hold, then gesture** and a **Hold in …, then gesture** category for each half and quarter of the screen (each with **1 finger**, **2 fingers**, **3 fingers**, **Edges** and **Corners** inside it), **Fingerprint gestures**, **Back tap**, **Shake**, **Three-part swipes**, **Two-stroke swipes**, **Two-stroke swipes ending with back-and-forth or angle** and a **Two-stroke swipes starting with** category for each back-and-forth and angle swipe.

The categories are collapsed each time the screen opens. Activate a category to expand it. Each gesture in a category shows the command it runs. On return from a gesture's list of commands, also one opened with **Perform gesture**, the gesture's category is expanded and focus is on the gesture. On return to the gestures that **Search** found, focus is on the gesture you chose.

On a watch, the screen also has **Reserve gestures for Vibration Watch**; see [](#devices).

#### Choose a gesture by performing it {#gestures-perform}

**Perform gesture** chooses a gesture by making it, instead of finding it in a list. It is at the top of:

- **Choose gesture** and **Choose Quick Tasks gesture** on the screen of a command in **Commands**. SandFly then asks to assign the gesture, or to replace the command it runs. See [](#commands-assign).
- **Choose gesture** on the screen of a rule in **Gestures on items**. The list of command categories then opens, with the name of the gesture as its title. See [](#gestures-on-items).
- The **Gestures** screen, the screen of a gesture profile, the screen of an app in **Gestures in apps** and **Gestures** > **Quick Tasks**. The list of commands of the gesture then opens.
- **Gesture** under **Defaults when shared** on the screen of a command of a built script. SandFly then asks to make it the default gesture. See [](#scripts-builder-commands).

After you choose **Perform gesture**, the **Perform gesture** dialog opens. Make the gesture. Its command doesn't run.

A gesture that isn't in the list doesn't run its command either. SandFly says "Can't assign" and the name of the gesture, and waits for the next gesture. A double-tap activates as usual, so that you can activate **Cancel**. The dialog closes after 10 seconds without a gesture, and SandFly says "No gesture in 10 seconds". It also closes with **Cancel**, the Back button, another window in front of it or the screen turning off.

While the dialog is open, SandFly recognizes every gesture of the list, also those without a command, such as edge gestures, pinches, swipe and hold, back taps and the shake. **Tap with 4 fingers on top half**, **Tap with 4 fingers on bottom half** and **Double-tap with 2 fingers, top and bottom** are recognized only while they have a command; otherwise they are a four-finger tap and a two-finger double-tap. Two-finger swipes while they scroll in the app can't be made here; choose them in the list. Fingerprint gestures are recognized only while one of them has a command. On an edge that is an edge menu, the menu opens and nothing is chosen.

**Perform gesture** is available only while SandFly is on.

#### Gesture layout {#gestures-layout}

**Gesture layout** chooses the gestures that the **Gestures** screen starts from:

- **SandFly gestures**: the default gestures of SandFly.
- **VoiceOver gestures**: the gestures of VoiceOver on iPhone, such as a two-finger tap to pause speech, a two-finger double-tap for **Dictate, play or pause media**, three-finger swipes to scroll and a three-finger tap for **Speak position**. Gestures that VoiceOver doesn't have are **Unassigned**, and you can assign them.
- **BlackBerry gestures**: gestures similar to those of the BlackBerry 10 Screen Reader (BlackBerry 10 OS 10.3). Not every gesture is the same. Swipe right and left move by the navigation setting, and swipe up and down choose the next and previous navigation setting, such as characters, words or lines. Swipe down then left pauses speech, swipe down then right starts Quick Tasks, swipe down then up says the time and date, and swipe up then down says the status. A two-finger tap says the title of the screen, a two-finger double-tap is **Dictate, play or pause media**, which answers and ends calls, and a two-finger double-tap and hold ends a call. Two-finger swipe up and down scroll back and forward, and two-finger swipe down then left turns speech on or off. A three-finger swipe down reads from the top, and three-finger swipe right and left scroll left and right. **Swipe down from the top left** and **Swipe down from the top right** open quick settings, and the long swipes open notifications. Gestures that the BlackBerry 10 Screen Reader doesn't have are **Unassigned**, and you can assign them. See [](#gestures-quick-tasks). These gestures are likely to be unfamiliar if you haven't used BlackBerry 10, so choosing them opens the **Use BlackBerry gestures?** dialog; select **Use** to confirm. They aren't in the **Choose gestures** dialog.

The first time SandFly starts, it opens the **Choose gestures** dialog, where you choose **SandFly gestures** or **VoiceOver gestures**. Each layout keeps its own changes, so switching back restores the gestures as you set them. Choosing a layout turns **Handle two-finger swipes in SandFly** on for **VoiceOver gestures** and **BlackBerry gestures**, and off for **SandFly gestures**. With **VoiceOver gestures** and **BlackBerry gestures**, **Home** on the lock screen sends a swipe up, which unlocks the phone or shows the PIN, pattern or password. Gestures in apps and gesture profiles apply to every layout.

#### Quick Tasks {#gestures-quick-tasks}

**Quick Tasks** is similar to Quick Tasks mode of the BlackBerry 10 Screen Reader. SandFly says "Quick Tasks", and for 3 seconds the gestures of **Gestures** > **Quick Tasks** run the commands set there. By default, these gestures run these commands:

| Gesture | Command |
| --- | --- |
| Swipe up, swipe down | Increase volume, decrease volume |
| Swipe right, swipe left | Increase speech rate, decrease speech rate |
| Two-finger swipe up | Repeat last spoken phrase |
| Two-finger swipe down | Spell last spoken phrase |
| Two-finger tap | Hide or show screen |

Each of these gestures gives another 3 seconds. Any other gesture ends Quick Tasks and runs its own command. When the time runs out, SandFly plays the **Quick Tasks ended** sound and the phone vibrates. In the BlackBerry layout, Quick Tasks is swipe down then right. In other layouts, assign it on the **Gestures** screen; it's under **SandFly** on the **Commands** screen.

**Gestures** > **Quick Tasks** lists the gestures in the categories of the **Gestures** screen, except back taps, shake and fingerprint gestures. The two-finger swipes and the **2 finger angle** gestures are listed also with **Handle two-finger swipes in SandFly** off. Activate a gesture to choose its command in Quick Tasks, or use **Perform gesture** at the top of the screen; see [](#gestures-perform). **Not in Quick Tasks**, at the top of the list, takes the gesture out of Quick Tasks. **Unassigned** makes it do nothing while Quick Tasks are on. **Reset Quick Tasks** sets the default gestures back. To choose the Quick Tasks gestures of one command, use the **Quick Tasks** group of the command on the **Commands** screen; see [](#commands-assign). While Quick Tasks with a two-finger swipe or a 2 finger angle gesture are on, SandFly takes two-finger swipes, also with **Handle two-finger swipes in SandFly** off; a two-finger swipe that isn't one of the Quick Tasks ends them, as other gestures do. See [](#gestures-two-finger-swipes).

#### Handle two-finger swipes in SandFly {#gestures-two-finger-swipes}

With **Handle two-finger swipes in SandFly** off, two-finger swipes go to the app, which scrolls with them, and the four two-finger swipes on the **Gestures** screen show "not customizable", except while Quick Tasks with a two-finger swipe are on; see [](#gestures-quick-tasks). With it on, two-finger swipes run the commands assigned to them, and the **2 finger angle** gestures are available. On the pages of the home screen, **Scroll left** and **Scroll right** send a one-finger fling to the home app, which moves the page faster. This setting needs Android 11 or later.

Each gesture profile, each app in **Gestures in apps** and each rule of **Gestures on items** also has **Handle two-finger swipes in SandFly**, which starts as the **Gestures** screen has it. SandFly decides as each touch starts: the first of the gesture profile in use, a rule whose condition the focused item meets and the app shown, in the order of **Gesture order**, whose switch is set the other way from the **Gestures** screen decides; see [](#gestures-order). The screen of a profile, app or rule lists the two-finger swipes and the **2 finger angle** gestures while its switch is on. These switches need gesture recognition by SandFly; see [](#gestures-recognition). With Android's gesture recognition, the switch on the **Gestures** screen applies everywhere.

On the lock screen and the home screen, the scroll commands send swipes, whatever gesture runs them. The gesture for **Scroll up** sends a swipe up, which unlocks the phone or shows the PIN, pattern or password, or opens the apps list. On the home screen, the gesture for **Scroll down** sends a swipe down, which opens the notification panel where the home app does that, and **Scroll left** and **Scroll right** send a swipe across the screen where no page is left to scroll to, such as the page to the left of the first page in One UI Home. **Scroll forward** and **Scroll back** on a straight swipe do the same as the scroll command for the direction of that swipe, such as **Scroll up** for the three-finger swipe up of the VoiceOver gesture layout. Lists in the home app, such as its apps list, widget list and settings, scroll as in other apps, and so does a list on the lock screen, such as the notifications, until it reaches its end.

#### Timing settings {#gestures-timing}

- **Time between one-finger taps**: how long SandFly waits for a further tap before it decides that a one-finger tap gesture is finished, from 0.1 to 2 seconds. The default is 0.25 seconds. A shorter time makes one-finger double-taps respond faster, but a slow double-tap can then count as two taps. With a longer time, two taps on an item within that time activate it, and corner taps and multi-finger single taps wait longer. With a time longer than 0.3 seconds, a single tap focuses the item under the finger 0.25 seconds after the finger lifts, and a second tap within the time still activates that item. Taps with two or more fingers always allow at least 0.25 seconds between taps.
- **Longest one-finger tap**: how long the finger can stay down on each tap of a one-finger double-tap, triple-tap or double-tap and hold: **System default**, 0.15, 0.2 or 0.25 seconds. The default, **System default**, is Android's tap timeout, 0.1 seconds on most phones, for each tap before the last; the last tap can stay down until the **Tap and hold time**. A tap that stays down longer is no tap, so a double-tap with it does nothing. Choose a longer time if the gesture trainer says the finger stays down too long on a tap. With a longer time, a finger held still starts touch exploration only after that time, except on the keyboard.
- **Hold time after a swipe**: how long the finger rests after a swipe for a swipe and hold gesture, from 0.1 to 0.5 seconds. The default is 0.25 seconds. See [](#gestures-swipe-and-hold).
- **Run swipe and hold after lifting**: swipe and hold gestures run when the finger lifts instead of when the hold time ends. Off by default. See [](#gestures-swipe-and-hold).
- **Explore after gestures that run before lifting**: moving the finger after a gesture runs before the lift explores the screen. On by default. See [](#gestures-swipe-and-hold).
- **Tap and hold time**: how long the last tap of a tap and hold gesture, such as the one-finger double-tap and hold that touches and holds the focused item, **Double-tap and hold with 2 fingers** or a double-tap and hold in a corner, stays down before the gesture runs, from 0.2 to 2 seconds. The default, **System default**, is Android's touch and hold delay. Holds with 2, 3 or 4 fingers last at least 0.25, 0.35 or 0.45 seconds. Holding 2 fingers for 5 seconds to turn SandFly off isn't changed.
- **Double-tap and hold**: what a one-finger double-tap and hold does. **Long press and drag**, the default, holds a touch on the focused item for as long as the finger stays down, so moving the finger drags the item. **Assigned command** runs the gesture's command, **Touch and hold**, which long-presses the item without a drag. While remote control passes input to the other phone in commands or screen mode, a double-tap and hold always runs the command.
- **Gesture start time**: how long a one-finger swipe can take to move its first centimeter, or 8.5 mm on watches, before the touch becomes touch exploration, from 0.15 to 2 seconds. The default is 0.15 seconds. Choose a longer time if slow swipes start touch exploration.
- **Time between two-stroke swipes**: how long after a swipe the second swipe of a two-stroke swipe can start: **Off**, 0.25, 0.5, 1, 1.5 or 2 seconds. The default is **Off**, which turns two-stroke swipes off and hides their categories. See [](#gestures-two-stroke).

These settings need gesture recognition by SandFly; see [](#gestures-recognition). **Hold time after a swipe**, **Run swipe and hold after lifting**, **Explore after gestures that run before lifting**, **Tap and hold time**, **Double-tap and hold** and **Time between two-stroke swipes** aren't on watches.

#### Recognize swipes before lifting {#gestures-swipes-before-lift}

With **Recognize swipes before lifting** on, a one-finger swipe runs its command once the finger has moved 1 cm, before you lift it. Back-and-forth and angle gestures start like a single swipe, so this setting turns off and hides the **1 finger back-and-forth**, **1 finger angle**, **Three-part swipes** and **2 finger angle** categories and the two-stroke swipe categories with back-and-forth and angle swipes. A swipe still waits for the lift when the swipe and hold of its direction has a command, or when an edge gesture is still possible. It's off by default.

With it off, a swipe also runs before the lift when no gesture that starts in its direction has a command: no back-and-forth or angle gesture, no swipe and hold of either, and no three-part swipe. With **SandFly gestures**, the back-and-forth gestures have commands; with **VoiceOver gestures**, none of these gestures do.

Each gesture profile can turn this setting on or off for itself; see [](#gestures-profiles). Not on watches.

#### Use Android navigation gestures {#gestures-android-navigation}

With **Use Android navigation gestures** on, touches that start in Android's gesture navigation areas at the bottom, left and right edges of the screen go to Android without touch exploration. Android's navigation gestures then work in every app, SandFly included: swipe up from the bottom for **Home**, swipe up from the bottom and hold for **Recent apps**, and swipe in from the left or right edge for **Back**. A tap in these areas can activate what is under the finger without focusing it first. Android sets the size of the areas.

The setting turns off and hides the **Edges** and **Corners** categories, and the edge and corner groups of the gesture trainer. It applies whatever navigation mode Android uses; with three-button navigation, taps on the navigation bar go to Android without touch exploration. It's off by default. Needs Android 11 or later. Not on watches or TVs.

#### Mirror gestures in right-to-left languages {#gestures-mirror-rtl}

With a right-to-left language, such as Hebrew or Arabic, SandFly mirrors gestures as the screen is mirrored: swipe left runs the command of **Swipe right** on the **Gestures** screen, swipe right runs that of **Swipe left**, and the same applies to swipe left then right, swipe right then left, and the swipe and hold of each. Swipe left then increases a value and scrolls forward; see [](#reading-controls). Turn off **Gestures** > **Mirror gestures in right-to-left languages** to have each gesture run its own command, as with left-to-right languages. It's on by default and changes nothing with left-to-right languages. Not on TVs.

### Change what a gesture does {#gestures-change}

1. Go to **Gestures**.
2. Activate the category of the gesture, such as **3 fingers**, to expand it.
3. Activate the gesture. A list of commands opens.
4. Choose a command. **Unassigned** makes the gesture do nothing.

The **Search** field at the top finds commands by name or category; choosing one assigns it. The list starts with **Try gesture** and **Unassigned**, followed by the categories of commands. **Try gesture** opens the gesture trainer at the exercise of the gesture; Back returns to the list. It's shown only for gestures that the trainer has an exercise for with the settings in use; see [](#gestures-trainer). The lists of commands of gesture profiles, of apps in **Gestures in apps**, of **Quick Tasks** and of rules of **Gestures on items** start with **Try gesture** too. Each category is collapsed when the list opens, except the one with the command that the gesture runs now, which is expanded with focus on that command. To find a gesture by the command it runs, use **Search** at the top of the **Gestures** screen.

You can also give a command a gesture from the **Commands** screen; see [](#commands).

### Reset gestures {#gestures-reset}

**Gestures** > **Reset gesture settings** sets every gesture of the gesture layout in use back to its default command, after the **Reset gestures?** dialog. Choose **Reset** to confirm. Gestures in apps, gesture profiles and the other settings on the screen don't change.

### Export and import gestures {#gestures-files}

**Gestures** > **Export to file** saves every gesture of the gesture layout in use to an item file, as a gesture profile named after the layout, such as **SandFly gestures**. Every gesture in the file has its command, so the file can be shared, or imported on **Gestures** > **Gesture profiles** as a profile.

**Gestures** > **Import from file** opens the **Replace gestures?** dialog. Choose **Import from file**, then choose the file. The gestures of the first gesture profile in the file replace those of the gesture layout in use. Gestures that the file leaves out, or sets to **Default**, don't change. Other gesture profiles in the file aren't imported; other items, such as macros, are. See [](#profiles-item-files).

### Gestures in apps {#gestures-in-apps}

A gesture or keyboard shortcut can run a different command in one app, while that app is in front. In the notification shade, quick settings and the lock screen, the gestures of the System UI app apply. Magnification and other System UI windows over an app that take no input leave that app in front.

To add gestures for an app:

1. Go to **Gestures** > **Gestures in apps**.
2. Choose **Add app**, and choose the app.
3. Change the gestures you want, as on the **Gestures** screen. The gestures are in the categories of the **Gestures** screen, collapsed each time the screen opens. **Perform gesture**, at the top of the screen of the app, opens the list of commands of the gesture you make; see [](#gestures-perform).

Each gesture on the screen of the app is **Default** at first, and runs its command on the **Gestures** screen. A gesture set to a command runs that command in the app; **Unassigned** makes it do nothing in the app. The list of commands has **Default** first, which takes the gesture out of the app. The screen of the app also has **Run swipe and hold after lifting** and **Explore after gestures that run before lifting** for its gestures, see [](#gestures-swipe-and-hold), and **Handle two-finger swipes in SandFly** for the app, see [](#gestures-two-finger-swipes). Under **Keyboard shortcuts**, **Add keyboard shortcut** records keys for the app in the same way; see [](#keyboards). **Remove app** removes all the gestures and keyboard shortcuts of the app, after you confirm when there is more than one.

The **Gestures for this app** command opens the screen of the app in front, so you can add a gesture while you use the app.

The **Macros** category of the screen of an app lists the macros that run only in that app; see [](#macros). **Add macro** asks for a name, makes a macro that runs only in the app, adds the app to **Gestures in apps** and opens the screen of the macro. Each macro opens its screen, and shows the gestures and keyboard shortcuts that run it while the app is in front: those of the screen of the app, and those set elsewhere that the app doesn't change. Set the gestures of a macro in **Gestures and keyboard shortcut** on the screen of the macro; see [](#commands-assign). **Remove app** doesn't delete the macros of the app.

**Export to file** and **Import from file** save the gestures of apps to a file and read them back; see [](#api-item-files). **SandFly directory** lists the gestures and keyboard shortcuts of apps that SandFly users uploaded; on the screen of an app, those for that app. **Upload to the SandFly directory** on the screen of an app uploads its gestures and keyboard shortcuts, with the macros they run. See [](#profiles-item-directory). By default, gesture profiles, scripts and gestures on items come before gestures in apps; see [](#gestures-order).

### Gestures on items {#gestures-on-items}

A gesture can run a different command while the focused item meets a condition, such as a button with a resource ID, the items of a list in one app or the items of the notification shade. Each rule of **Gestures** > **Gestures on items** has a condition, **Applies when**, and gestures that run other commands while it is met. A gesture that no rule for the focused item has runs what it runs in the app or on the **Gestures** screen. By default, gesture profiles and scripts come before rules; see [](#gestures-order).

To add a rule for an item:

1. Move focus to the item.
2. Run the **Gestures for this item** command, or open the SandFly menu and choose **Gestures for this item**. It is off in the SandFly menu by default; see [](#commands-edit-menu).
3. The screen of the rule opens, named after the description, text or resource ID of the item. If a rule has the same condition, its screen opens instead of a new one.
4. Under **Gestures**, choose **Add gesture**, then choose a category of the **Gestures** screen and a gesture in it, or choose **Perform gesture** and make the gesture. See [](#gestures-perform).
5. Choose a category of commands, then a command. **Unassigned** makes the gesture do nothing on the item. **Try gesture**, at the top, opens the gesture trainer at the exercise of the gesture; Back returns to the list.

The condition of the new rule has these tests:

- **App in front**, with the app of the item, when the item is in an app window. Items of the notification shade, the status bar and the navigation bar are in System UI windows and get no such test.
- **Focused item**, with the resource ID of the item as a regular expression that matches only that ID. An item without a resource ID gets its description, or else its text, in place of the ID.
- **Focus is inside an item**, with the resource ID of the list the item is in, when it is in a list with a resource ID.

To add a rule without an item, go to **Gestures** > **Gestures on items**, choose **Add rule**, and type a name, or leave the suggested name. Then choose **Applies when** and add tests.

The screen of a rule has:

- **Applies when**: the condition. Its tests can be **Focused item**, **Focus is inside an item**, **App in front**, **Keyboard shown** and **Screen locked**, and are added and changed as in macros. See [](#macros-conditions). A rule without tests applies nowhere.
- **Rename**, **Move up**, **Move down** and **Delete rule**.
- **Run swipe and hold after lifting** and **Explore after gestures that run before lifting** for the gestures of the rule. See [](#gestures-swipe-and-hold).
- **Handle two-finger swipes in SandFly** while the condition is met. See [](#gestures-two-finger-swipes).
- **Gestures**: **Add gesture**, and each gesture of the rule with its command. Activate a gesture for **Choose command** and **Remove**.

There can be up to 100 rules. When more than one rule for the focused item has a gesture, the rule higher in the list decides. To find the resource IDs of an item and of the items around it, use **Inspect focused item**; see [](#macros-inspect). To limit a rule for a button of the navigation bar to the navigation bar, add **Focus is inside an item** with the resource ID of the bar, in **Match in** > **Resource ID**.

### Gesture profiles {#gestures-profiles}

A gesture profile is a set of gestures that run other commands while the profile is in use. **Default** is no profile.

SandFly comes with three gesture profiles, **Navigate by text**, **Object navigation** and **Reading controls**, except on watches and TVs. You can change or delete them; SandFly doesn't add deleted ones again. All three have **Recognize swipes before lifting** turned off.

| Gesture | Navigate by text | Object navigation | Reading controls |
| --- | --- | --- | --- |
| Swipe right or left | Next or previous character | Move to first contained object, or to containing object | Move reading control down or forward, or up or backward |
| Swipe down or up | Next or previous line | Move to next or previous object | Next or previous reading control |
| Swipe right then left, or left then right | Next or previous word | Default | Default |
| Swipe right then down, or left then up | Next or previous paragraph | Default | Default |
| Swipe up then down, or down then up | Start or end of text | Default | Default |
| Swipe up then right | Start or end selection mode | Default | Default |
| Swipe right then up | Copy | Default | Default |
| Swipe left then down | Use gesture profile Default | Use gesture profile Default | Use gesture profile Default |

With **Reading controls**, swipe down or up to select a reading control, such as **Characters** or **Speech rate**, then swipe right or left to move by it or change it. A swipe right increases a value and a swipe left decreases it; see [](#reading-controls). To move by item in this profile, add **Default navigation** to the reading controls; see [](#reading-kinds).

In a gesture profile, the commands that move by character, word, line, sentence or paragraph stay in the focused item: past the start or end of its text, each swipe plays the **Action done or end reached** sound. To move to another item, use another gesture profile or touch the screen. Text that SandFly can't move through goes on to the next or previous item, as with the reading controls.

To add a gesture profile:

1. Go to **Gestures** > **Gesture profiles**.
2. Choose **Add gesture profile**, and type a name, or leave the suggested name.
3. Open the profile, and change the gestures you want, as on the **Gestures** screen. **Perform gesture**, at the top of the screen of the profile, opens the list of commands of the gesture you make; see [](#gestures-perform).

Each gesture in a profile is **Default** at first, and runs what it runs without the profile: its command on the **Gestures** screen, in **Gestures in apps**, in **Gestures on items** or in a script. A gesture set to a command runs that command, by default before scripts, gestures on items and gestures in apps; see [](#gestures-order). The list of commands has **Default** first.

The **Gesture profiles** screen also has **Import from file**, **Export to file**, which saves all profiles, and **SandFly directory**, with gesture profiles that SandFly users uploaded. See [](#profiles-item-files). The screen of a profile also has **Rename**, **Move up**, **Move down**, **Export to file**, **Upload to the SandFly directory** and **Delete gesture profile**, and its own **Recognize swipes before lifting**, **Run swipe and hold after lifting**, **Explore after gestures that run before lifting** and **Handle two-finger swipes in SandFly** switches, which follow the **Gestures** screen until you change them.

To change the profile in use:

- **Gestures** > **Gesture profiles** > **Gesture profile in use**.
- The **Gesture profile** item in the SandFly menu and the **Gesture profile** reading control, shown while a profile exists. The reading control is off by default.
- The **Choose gesture profile**, **Next gesture profile** and **Previous gesture profile** commands, and **Use gesture profile** for each profile and **Default**. You can assign them to gestures, including gestures in a profile, and to keyboard shortcuts.

SandFly speaks the name of the profile when it changes. Next and previous go through **Default** and then the profiles in the order of the **Gesture profiles** screen. Profiles don't change fingerprint gestures or keyboard shortcuts. Settings profiles, which change other settings, are described in [](#profiles).

### Gesture order {#gestures-order}

When more than one of the gesture profile in use, a running script, **Gestures on items** and **Gestures in apps** gives a gesture a command, the first of them in **Gestures** > **Gesture order** runs it. The **Gestures** screen comes after all of them. The default order is **Gesture profiles**, **Scripts**, **Gestures on items**, **Gestures in apps**.

Each item has **Move up**, **Move down**, **Move to top**, **Move to bottom** and **Move before…**, and can be dragged. The gesture assigned to **Turn all scripts on or off** isn't given to scripts.

### List gestures {#gestures-list}

The **List gestures** command opens a list of the gestures that run a command, by the categories of the **Gestures** screen, each with its command, such as "Swipe up then right: Read from top". With a gesture profile in use, the gestures of the profile replace those of the **Gestures** screen, and the title of the list names the profile. The **List gestures in this app** command lists only the gestures of the app in front in **Gestures in apps**, including gestures set to **Unassigned**; when the app has none, SandFly says "No gestures in this app". Activate a gesture in either list to close the list and run its command in the app. Both commands are in the **SandFly** category and have no gesture by default.

### App shortcuts {#gestures-app-shortcuts}

The **App shortcuts** category of commands lists the shortcuts that touching and holding an app icon on the home screen shows, such as a new message, and the shortcuts you add on the **App shortcuts** screen. Shortcuts that an app adds while it runs, such as recent conversations, and shortcuts that only the home screen app may open are listed only from Android 12, with Shizuku started through adb or wireless debugging, or with root. A command list reads them each time it opens. You can assign them to gestures, edge menus and keyboard shortcuts.

To add a shortcut that an app makes for the home screen, such as a contact or a macro of another app:

1. Go to **Gestures** > **App shortcuts**.
2. Choose **Add app shortcut**, and choose the kind of shortcut.
3. Complete the screen that the app opens.

The shortcut is added to the list, where you can rename or delete it. See [](#commands) for the commands that open apps and shortcuts.

### Practice gestures {#gestures-practice}

**Gestures** > **Practice gestures** opens a page where you can try any gesture. SandFly says what the gesture does instead of running it. The **Practice gestures** command opens the same page.

### Gesture trainer {#gestures-trainer}

**Gestures** > **Gesture trainer** and **Help & feedback** > **Gesture trainer** measure gestures against the limits SandFly uses with your settings. It needs Android 13 or later, and isn't on watches or TVs.

1. Choose a group, such as **One finger**, **Edge menus** or **Back tap**.
2. Read the description of the gesture, and choose **Start**.
3. Make the gesture 3 times. The result of each try is spoken.

While the tries are taken, each touch is a try, and gestures run no commands. A touch that Android cancels before it lifts, as Android does for a touch it takes for a palm, is no gesture, and the result of the try says so. After the last try, the screen lists the measurements of each try, what to change, and the settings that change the limits, with a button for each. **Repeat** takes the tries again, **Next exercise** goes to the next gesture, and **Contents** lists the exercises of the group.

**Statistics**, on the results and the list of groups, lists the tries made since the trainer opened, by kind of gesture and number of fingers: the number of tries and recognized tries, and the shortest, median and longest time from the first finger landing to the last lifting. For gestures of several touches, such as a double tap, it also gives the time of each touch. The statistics are cleared when the trainer closes.

**Hold, then gesture** has an exercise for each hold gesture with the finger held anywhere. **Hold in a half or quarter, then gesture** has one exercise for each half and quarter of the screen: a tap with one finger while the finger is held there. **Try gesture** for a hold gesture in a half or quarter opens that group with the gesture in place of the tap for its half or quarter. In the trainer, SandFly recognizes the hold gesture of the exercise without a command. The results say when the other fingers landed too soon after the held finger, when the held finger lifted before the other fingers finished, and when it was in another half or quarter.

A group leaves out gestures that your settings turn off, and says which setting. The **Edge menus** group practises the left and right edge menus. An edge without an edge menu is practised with sample items, which run no commands. An edge menu with **Slide in from the edge** on is practised by sliding in from the edge, and **Swipes from the edges** leaves out the swipes in from that edge.
