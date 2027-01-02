## Scripts and custom labels {#scripts}

A script changes how SandFly works in one app or in every app, or adds commands to SandFly. A script can relabel or hide items, change what SandFly says, add actions, gestures and keyboard shortcuts, and run steps when something happens on screen. You can install scripts that other people write, or make your own in the script builder without writing code.

A custom label is a name that you give to an item that has no name, or a wrong one, such as an unlabeled button.

Scripts run on phones and tablets only. On watches and TVs, SandFly says "Scripts are not available on this device".

To write scripts in Lua, see [](#api-scripting).

### Scripts {#scripts-overview}

**Scripts** in SandFly settings lists the installed scripts in two groups:

- **App scripts**: scripts that run in the apps they name.
- **Global plugins**: scripts that run in every app.

Each script shows whether it is on, where it runs and its version. Select a script to open its page. See [](#scripts-manage).

The **Scripts** screen also has:

- **Turn off all scripts**: stops all scripts. Scripts stay installed and keep their own switches.
- **New script**: makes a script in the script builder. See [](#scripts-builder).
- **New script from code**: installs a script that you enter as code. See [](#scripts-code).
- **Build a script with SandFly Pro**: SandFly Pro writes a script from your description. See [](#scripts-builder-pro).
- **Import script**: installs a script file. See [](#scripts-install).
- **SandFly directory**: scripts that SandFly users uploaded. See [](#scripts-directory).
- **Script sources**: lists the places to find scripts. See [](#scripts-sources).
- **Update scripts automatically** and **Check for updates**. See [](#scripts-updates).
- **Add the example script**: installs a script that says the name of each app you switch to, as a script to start from. It is shown until you install it.

Scripts don't change the screens of SandFly, such as SandFly settings. Scripts stop while the screen is off, except scripts that you allow to keep running, and while SandFly is paused.

### Install a script {#scripts-install}

A script is a `.lua` file of up to 1 MB, or a `.zip` file of up to 5 MB with a `main.lua` file in it.

To install a script file:

1. Go to **Scripts** > **Import script**.
2. Choose the `.lua` or `.zip` file.
3. Review the install dialog, then select **Install**. See [](#scripts-install-dialog).

You can also open or share a script file, or an `https` link to one, with **Install SandFly script**, such as from a messaging app, a file manager or the downloads of a browser. For a link that another app sends, SandFly shows the address and downloads the script only after you select **Download**. A link to a whole repository doesn't work: open the script in the repository, then share its link.

#### Find scripts in script sources {#scripts-sources}

A script source is a public repository of scripts on GitHub, GitLab, Codeberg, Gitea or Bitbucket. **Scripts** > **Script sources** lists the sources. The SandFly scripts repository is in the list by default.

To add a source:

1. Go to **Scripts** > **Script sources** > **Add source**.
2. Enter the address of the repository, or of a branch or folder in it, such as `github.com/owner/repository`.
3. Select **Add**.

Select a source to list its scripts. Select a script to download it and open the install dialog. If the list can't be loaded, select **Try again**. **Remove source** removes the source from the list; scripts installed from it stay installed.

#### SandFly directory {#scripts-directory}

The SandFly directory holds scripts, sound themes and SandFly items such as macros that SandFly users upload; for items, see [](#profiles-item-directory). **Scripts** > **SandFly directory** lists its scripts, with their version, whether SandFly signed them, who uploaded them, their category, their rating and their description. **Search** finds scripts by name, author or uploader. **Category** lists the scripts of one category, or those without one. **Sort by** orders the list: **Name, A to Z**, **Name, Z to A**, **Newest added**, **Recently updated**, **Highest rated** or **Most downloaded**; the order applies to every list in the directory. **Show more** loads the next 50.

Select a script, then:

- **Install**: downloads the script and opens the install dialog.
- **Reviews**: lists its reviews; see [](#scripts-directory-reviews).
- **Report**: sends a reason to SandFly's developer, such as malware or content that doesn't belong in the directory.

To upload a script, open its page under **Scripts** and select **Upload to the SandFly directory**. Uploads need a SandFly account; without one signed in, SandFly asks you to sign in first. See [](#sandfly-account).

Before every upload, SandFly shows a message about the right to distribute. Only upload content that you made, or that you have permission to share. To upload, select **Agree and upload**. An upload that contains files SandFly lists as not owned by uploaders, such as the sounds of another screen reader, is refused, and a warning is added to the account.

A script is identified by the `id` in its manifest. The first account to upload an `id` owns it; only that account can upload newer versions. Each upload needs a higher `version` than the versions before it. Uploads that are the same as a script already in the directory are refused, even with another `id` or name.

After uploading an item without a category, select **Choose category** to list it under one. SandFly's developer keeps the list of categories, and can move an upload to another category. A new version keeps the category of the one before it.

Under **Uploads**, **SandFly account** signs in, changes the name shown on uploads or signs out. **Your uploads** lists what you uploaded, with its category, downloads and rating; select one, then **Reviews** to read its reviews, **Category** to change its category, or **Delete** to delete it from the directory. Installed copies stay installed. **Review notifications** lists the notifications of the account signed in; see [](#scripts-directory-reviews).

SandFly's developer can sign scripts in the directory, remove uploads and ban accounts from uploading. A banned account still works for Settings sync. A new version of a script is not signed until SandFly's developer signs it. See [](#scripts-updates).

When SandFly's developer deletes, restores, signs or unsigns your upload, you get an email at the address of your SandFly account. **Your uploads** shows the reason for a deletion.

#### Reviews in the SandFly directory {#scripts-directory-reviews}

Every script, sound theme and item in the SandFly directory can be rated from 1 to 5 stars and reviewed. The lists show each upload's average rating and number of reviews. **Reviews** lists the reviews of an upload, newest first, each with its rating, author, date, the version reviewed and the uploader's response.

- **Write a review**: choose a **Rating** and enter a **Review text**, which can be empty. Reviews need a SandFly account; one review per account and upload. Your own uploads can't be reviewed. Once written, **Your review** is listed first.
- Select a review to open it. Select the review again for **Edit review** and **Delete review** (your own), **Respond** (the uploader of the item), or **Report**. Under **Response**, the uploader edits or deletes their response, and others report it.
- Every edit is kept. **Review revisions** and **Response revisions** list every version of a review or response, with its date and rating; versions SandFly's developer wrote say **edited by SandFly**.
- Deleting your review or response deletes its earlier versions too. A deleted review's response is deleted with it.

SandFly's developer can edit and delete reviews and responses, and delete their earlier versions. A review or response deleted by SandFly is shown to its author as **Removed by SandFly** with the reason, and can't be edited or written again.

**Review notifications**, under **Uploads**, lists:

- new and edited reviews of your uploads;
- new and edited responses to your reviews;
- changes SandFly's developer made to your reviews and responses, with the reason.

Select a notification to open the review. While SandFly is on and an account is signed in, SandFly checks for new notifications every hour and shows each as an Android notification in the **SandFly directory** channel; more than 5 at once are shown as one. Notifications from before the account signed in on this phone are listed but not shown. Opening **Review notifications** marks them read.

#### Review a script before installing {#scripts-install-dialog}

Before SandFly installs a script, the install dialog shows:

- Where the script came from: a file, a link, a script source, the SandFly directory, or **Included with SandFly.**
- Whether SandFly signed the script. SandFly signs the scripts in its own repository, and the scripts in the SandFly directory that SandFly's developer checked. A signed script shows **Signed by SandFly.** wherever it came from. Other scripts show **Not signed by SandFly.** A signed script that was changed after signing shows that the signature doesn't match. The author named in a script is whatever its writer put there; only the signature shows that a script comes from SandFly.
- **It can:** the permissions that the script needs. Permissions marked "Allow only for trusted scripts" give the script access to sensitive data or to all of SandFly. See [](#scripts-permissions).
- **It adds:** the commands the script adds, with their gestures, keys, SandFly menu items and reading controls.

If the script was made for a different version of SandFly, the dialog says that parts may not work, and the button is **Install anyway**.

Importing a script that is already installed updates it, and keeps its data and settings. The dialog says which version it replaces, lists new permissions, and warns when the new version has a different author.

### Update scripts {#scripts-updates}

With **Update scripts automatically** on, SandFly checks the installed scripts for newer versions in their sources once a day. To check now, go to **Scripts** > **Check for updates**.

With **Update scripts automatically** on, SandFly installs a newer version without asking when it has the same author, needs no new permissions, is made for this version of SandFly, and comes from the source of the script. A newer version from the SandFly repository or the SandFly directory installs without asking only if SandFly signed it, and then may have another author.

Scripts installed from the SandFly repository update from the SandFly directory once it has a script with the same ID that SandFly signed. The scripts SandFly published are maintained there by other people. **Update scripts automatically** is on by default.

Other newer versions are listed under **Updates** on the **Scripts** screen. Select one to open the install dialog.

### Manage an installed script {#scripts-manage}

Go to **Scripts** and select the script. Its page has:

- **Turn on**: turns the script on or off.
- **Keep running with the screen off**: keeps the script running while the screen is off, such as for a talking clock. It is shown only for scripts that offer it, and is off when you install the script.
- The name, description, version and author of the script, and where it runs.
- **View code**: shows the `main.lua` file of the script, with its manifest. See [](#scripts-code).
- **Edit code**: changes the code of the script. It is not shown for scripts made in the script builder. See [](#scripts-code).
- **Edit in script builder**, for a script made in the script builder, or **Copy to script builder** for other scripts. See [](#scripts-builder-manage).
- **Change with SandFly Pro**: shown for a script made in the script builder, with SandFly Pro. See [](#scripts-builder-pro).
- **Share**: sends the script file to another app through the Android share sheet: a `.lua` file, or a `.zip` file for a script of several files. The file installs with **Import script**.
- **Compatibility**: shown when the script was made for a different version of SandFly.
- **Open homepage**: opens the web page of the script, after you confirm the address.
- **Settings**: the settings of the script, if it has any. A command setting opens the list of commands used for gestures, with its search, and with the script's own choices first.
- **Permissions**: a switch for each permission that the script needs. See [](#scripts-permissions).
- **Commands**: the commands of the script and their gestures and keys. See [](#scripts-commands).
- **Run earlier** and **Run later**: the order of scripts that change the same speech. App scripts run first.
- **Log**: the output and errors of the script since SandFly started. See [](#scripts-log).
- **Clear stored data**: deletes the data that the script saved, after you confirm.
- **Remove**: deletes the script, with its code, data and settings, after you confirm.

#### View and edit the code of a script {#scripts-code}

**View code**, on the page of a script, shows its `main.lua` file, with the manifest at the start, as text that you can read by line, word and character, and select.

**Edit code**, on the page of a script that wasn't made in the script builder, opens the same file in a text field. **Save** checks the code as **Import script** checks a script file and replaces the code of the installed script. The script keeps its switch, permissions, gestures, keys, settings and stored data, and runs again with the new code. The `id` in the manifest must stay the same. If the code requests permissions that the script didn't, the install dialog lists them first. See [](#scripts-install-dialog). The other files of a script from a `.zip` file stay as they are.

**New script from code**, on the **Scripts** screen, opens an empty text field. Enter a whole `main.lua` file, with `local manifest = { ... }` before the code, and select **Save**. SandFly checks the code as it checks a script file and shows the install dialog. A manifest with the `id` of an installed script updates that script.

If the code can't be installed, **Script not saved** shows the reason, and the code stays open to change. If you go back with changes that aren't saved, **Discard changes?** opens: choose **Discard** or **Keep editing**.

With **Update scripts automatically** on, a newer version from the source of the script replaces code changed with **Edit code**. See [](#scripts-updates).

To write scripts, see [](#api-scripting).

#### Script permissions {#scripts-permissions}

A script can use only the permissions listed in it. On the page of a script, under **Permissions**, you can turn off each permission. Turning one off stops the parts of the script that need it.

The permissions are:

- **Read the screen**
- **Click, scroll, type and move focus**
- **Hear and change SandFly's speech**
- **Read password fields**: this also covers copied passwords that an app marks as sensitive. Without it, the macros of a script, and your macros that a script runs, stop at a step that uses `{clipboard}` or tests the clipboard when SandFly finds such a password there. For a script made in the script builder, add the permission under **Code** > **Extra permissions**.
- **Add gestures, keys, menu items and reading controls, and run SandFly's commands**
- **Use the internet**
- **Read and change the clipboard**
- **Go back or home, open notifications, list and open apps, settings and links, send intents to apps, change the volume, ringer mode and device settings such as Wi-Fi and the flashlight, control media, set timers and alarms, and start calls and messages**
- **Read and change spoken notifications**
- **See all activity in every app, including typing**
- **Show dialogs over any app**: a script can also open windows of its own, with the name of the script in the recent apps.
- **Read, change and delete files in shared storage**: the first time that you use a part of the script that needs it, a dialog says "This script needs All files access for SandFly." Select **Open settings**, then turn on All files access for SandFly in Android settings. Scripts that run Java code get this access too, and the dialog lists them. The folders of apps are left out. Requires Android 11 or later.
- **Run Java code with all of SandFly's access, in every app**: no other permission limits a script with this permission.

Allow the permissions for the internet, the clipboard, passwords, system actions, notifications, all activity, dialogs, shared storage and Java code only for scripts from people you trust.

#### Script commands {#scripts-commands}

A script can add commands, which you can run with a gesture, keyboard shortcut, the SandFly menu or reading controls. The commands of installed scripts are also in the **Scripts** group of **Commands**, where you can assign them like other commands. See [](#commands). Lists of commands, such as the list for a gesture, **Gestures in apps**, keyboard shortcuts, menus, macros and voice commands, show the scripts under **Scripts**, each with its own commands. Elsewhere, such as in the command a gesture runs and in search results, a script command is named "Script name: command".

A script can also add reading controls that list actions for the focused item, such as playback controls for a voice message. **Reading controls** lists them under **Scripts**, where you can add, remove and move them. See [](#commands-reading-control-groups).

To change the gestures and keys of a script command:

1. Go to **Scripts**, select the script, then select the command under **Commands**.
2. Choose one of these:
   - A gesture or key in the list: **Turn off** keeps the SandFly command of that gesture or key. **Remove** removes it from the command.
   - **Perform gesture or keys**: assigns the next gesture you make, or the keys you press with the SandFly modifier.
   - **Choose gesture**: lists the gestures.
   - **Type keys**: enter keys such as `sf+shift+n`, `sf+t`, `s` or `shift+n`.
   - **Restore defaults**: brings back the gestures and keys of the script. Shown after you change them.

While a script runs, its keys come before those of SandFly, and its gestures come before those of SandFly in the order of **Gestures** > **Gesture order**; see [](#gestures-order). Some scripts load only to run a command; their commands are in **Commands** only. If you run a command of a script that isn't running on the current screen, SandFly says "Script not running on this screen".

#### Script log and errors {#scripts-log}

**Log**, on the page of a script, lists the output and errors of the script since SandFly started, with the time of each entry. **Copy log** copies it, such as to send it to the author of the script. **Clear log** empties it.

A script that has repeated errors is turned off, and SandFly says "<name> turned off after repeated errors. See its log in Scripts."

### Turn scripts off {#scripts-turn-off}

- To turn off one script, turn off **Turn on** on its page.
- To turn off all scripts, turn on **Scripts** > **Turn off all scripts**. Each script keeps its own switch for when you turn scripts on again.

The **Turn all scripts on or off** command, in the **SandFly** group of commands, does the same as **Turn off all scripts**, and says "Scripts off" or "Scripts on". Use it if a script stops you from using an app. See [](#commands).

### Build a script {#scripts-builder}

The script builder makes a script without code. To start one:

1. Go to **Scripts** > **New script**.
2. Enter a name, then select **OK**.

The script builder opens. Each change is saved and applies at once. The parts of the script are in groups on its screen:

- **Name**: the name of the script.
- **Apps**: the apps the script runs in. With none, it runs in **All apps**. **Add app** adds an app; each app can be limited with **Only in activity** or **Only in window**.
- **Rules**: change items. See [](#scripts-builder-rules).
- **Reading controls**: reading controls that move between items of a kind. **Add reading control** adds one, with the item it moves to.
- **Commands**: steps that run from a gesture, keys, the SandFly menu or a reading control. See [](#scripts-builder-commands).
- **Triggers**: steps that run by themselves. See [](#scripts-builder-triggers).
- **Speech changes**: change what SandFly says. See [](#scripts-builder-speech).
- **Settings**, **About** and **Code**. See [](#scripts-builder-settings).
- **Script**: **Export script** and **Duplicate script**. See [](#scripts-builder-manage).

**Script page** opens the page of the script, with its switch, permissions and log. A part that isn't finished says what it needs, such as "Not used: set the item", and is left out of the script until it is finished.

#### Rules {#scripts-builder-rules}

A rule names an item and changes it. Select **Add rule** to add one.

**Item** names the items the rule applies to, with the same tests as a macro: text with **Match in** and **Regular expression**, item types, **Exact text**, **Resource ID**, **Parent resource ID**, **Class name**, **Role**, **States**, **Inside an item** and **Has an item inside**. See [](#macros). **Use the inspected item** fills these in from the item last shown with **Inspect focused item** or **Copy item details**. See [](#scripts-inspect).

**Changes** sets what the rule does to the item:

- **Label**, **Speak instead**, **Usage hint**, **State**, **Role** and **Heading**.
- **Hide**: **Hide the item**, or **Hide the item and the items inside**.
- **Silence changes**: stops SandFly from reading changes of the item, or of the items inside it too.
- **Read as one item**: reads the item and the items inside it as one item.
- **Reading order**: **Read before an item** or **Read after an item**.
- **Double-tap activates** another item, **Lift to activate**, **Long press after (ms)** and **Tap on screen to activate**.
- **Change speech**: removes, replaces or reorders what SandFly says for the item. See [](#scripts-builder-speech).
- **Arrange what is read**: chooses the parts SandFly reads for the item, in order. **Add a part** adds a text of the item, its own text, or an item inside it.

**Actions** adds entries to the Actions menu of the item. **Add action** chooses **What it does**: **Click an item**, **Long-click an item**, **Move focus to an item**, **Scroll an item forward**, **Scroll an item backward**, **Speak text** or **Speak the text of an item**, and whether it comes before or after the actions of the app. **Buttons inside as actions** makes the buttons inside the item its actions, with **Buttons to leave out**.

To record an action:

1. Under **Actions**, select **Record an action**. The app of the script opens.
2. Press or long-press the item the rule names, then each item after it, such as entries of a menu that opens, with SandFly or by touch. Commands of **System actions** that you run with a gesture, keys or the SandFly menu, such as **Quick Settings**, **Notifications**, **Back** and **Home**, are steps too.
3. Open the **Recording an action** notification.
4. Select **Save**, or **Record again**.

Presses and commands before the press on the item of the rule aren't recorded; when the item of the rule wasn't pressed, the recording ends with **No steps recorded**. When the item of the rule is on screen and can't be pressed, such as a status bar icon, the recording starts with the first command or press instead. Presses in SandFly, System UI and the home app aren't recorded either, unless the item of the rule is in one of them, and the press on the **Recording an action** notification is never recorded. Presses in System UI are recorded after a command that opens the notification shade or Quick Settings, so an action can open Quick Settings and press a tile. Presses in other apps, such as the share sheet, are recorded. A press on an item without an ID or a label isn't recorded, as the action can't find that item again; the recorded steps then end with a note. Commands that open the notification shade, Quick Settings, recent apps or all apps at the end of the recording aren't kept, as they are how the recording is ended, nor **Back** run just before the recording ends. Before the recording starts, commands run on SandFly screens, such as **Home** to leave SandFly, don't start it, other than those that open the notification shade or Quick Settings. **Restart phone**, **Power off phone** and the system actions that open a SandFly window aren't recorded.

When an action runs, each step waits up to 2 seconds for its item, and a step after a command up to 3 seconds. A step that presses an item inside the item of the rule looks on the whole screen once the item of the rule is gone, as after a step that opened another screen. When a step finds no item, the action stops and plays a sound, Back closes what the steps before it opened, and the log of the script names the step.

When the rule names the item you inspected, the **Inspected item** group has **Read as one item, with its buttons as actions** and **Choose what is read**, which lists the parts that SandFly reads for the item: unchecked parts are removed from every item like it. **Rule for** chooses whether the rule names **Each row like the one it is in** or **Each item like the inspected one**.

**Duplicate rule** copies the rule in the same script, **Copy rule to script** copies it to another built script, and **Delete rule** removes it.

#### Commands {#scripts-builder-commands}

**Add command** adds a command with a title. On the screen of a command:

- **Steps**: the steps the command runs, made in the same editor as the steps of a macro. See [](#macros).
- **Gestures and keyboard shortcut**: assigns the command on this phone. See [](#scripts-commands).
- **Defaults when shared**: the gesture, keys, **In the SandFly menu** and **As a reading control** that the command has where the script is installed. **Perform gesture**, at the top of the list of **Gesture**, chooses the gesture you make; see [](#gestures-perform).
- **Rename** and **Delete**.

#### Triggers {#scripts-builder-triggers}

**Add trigger** adds steps that run by themselves:

- **When focus moves to an item**
- **When the app opens** and **When the app closes**
- **When a window changes**
- **When an announcement has a text** and **When a notification has a text**
- **When text changes**, **When the screen changes**, **When a list scrolls**, **When the cursor moves**, **When an item is clicked**, **When an item is long-clicked** and **When an edit field gets input focus**, for any item or one item
- **Every number of minutes** and **Every day at a time**
- **When a button setting is pressed**
- **When an audio device connects** and **When an audio device disconnects**, with **Device name**, a text that the name of the device has, or empty for any device. The steps have the values `{audio.device}`, `{audio.type}` and `{audio.connected}`, as in [](#macros-audio-devices).

Timed triggers and audio device triggers run only while the script runs. To run them with the screen off, turn on **Keep running with the screen off** in **About**, then on the page of the script.

A trigger doesn't run while a macro runs, such as a command whose first step opened a window or moved focus. A command or a button setting stops the macro that runs.

#### Speech changes {#scripts-builder-speech}

**Add speech change** changes what SandFly says. **Speech it changes** chooses **Speech for an item**, **Notifications**, optionally of one **App**, **Announcements** or **All speech**, with **Has text (empty: any)**.

**Edits** applies these changes in order: **Remove text**, **Replace text**, **Remove repeated parts**, **Remove parts that have a text**, **Keep the first parts**, **Say instead**, **Say before**, **Say after** and **Say nothing**. Parts are the pieces between commas. In **Say instead**, **Say before** and **Say after**, `{text}` is what SandFly would say. **Preview on the inspected item** shows the result for the item you inspected last.

#### Settings, About and Code {#scripts-builder-settings}

- **Settings** > **Add setting**: adds a **Switch**, **List**, **Text**, **Number**, **Button** or **Command** to the page of the script. Steps use the value of a setting, and a button runs a trigger. A command lets the user choose a SandFly command as for a gesture, with the setting's own options first; **Lua code** can run it with `sf.commands.run`.
- **About**: **Description**, **Version**, **Homepage**, **Load only to run a command** and **Keep running with the screen off**.
- **Code**: **Lua code** added to the end of the script, which SandFly checks for errors before it saves it, and **Extra permissions** that the code needs.

#### Export, duplicate and copy scripts {#scripts-builder-manage}

- **Export script**, in the script builder, saves the script as a `.zip` file. **Import script** installs it, and it can still be changed in the script builder.
- **Duplicate script** makes a copy of the script.
- **Copy to script builder**, on the page of a script that wasn't made in the script builder, makes a copy that you can change in the script builder.
- **Edit in script builder**, on the page of a built script, opens it in the script builder.

#### Build a script with SandFly Pro {#scripts-builder-pro}

With SandFly Pro, **Build a script with SandFly Pro**, on the **Scripts** screen, writes a script from your description of what it should do. **Change with SandFly Pro**, on the page of a built script and in the script builder, changes a script. SandFly Pro reads the screen in front and tests the script. In its notification, SandFly Pro shows requests to open other screens or to try parts of the script; select **Done** or **Reply** there when you have done so.

The script then opens in the script builder under **Written by SandFly Pro**, with a summary, **Accept**, **Ask for changes** and **Discard**. Until you accept it, the script runs without the internet, shared storage and Java code permissions. Building a script uses much more of the monthly usage limit of SandFly Pro than other tasks. See [](#pro-scripts).

### Inspect items {#scripts-inspect}

These commands show the details that scripts and macros use to name items. They are in the **Developer settings** group of commands, unassigned by default, and can be added to the SandFly menu. See [](#commands).

- **Inspect focused item**: opens the **Item details** window for the item with focus, with **Texts**, **Item types**, **Items inside**, **Script details**, **Properties** and **App**. Double-tap a line to copy its value. **Copy all** copies all details. **Add a rule for this item** adds a rule for the item to a built script, or to a new script for its app, and opens it.
- **Copy item details**: copies the same details as text, and says "Copied item details".
- **Copy screen tree**: copies all items on screen as text, one line for each item, and says how many items it copied.

SandFly says "No item has focus" when there is no item to inspect.

### Custom labels {#scripts-labels}

A custom label replaces the name of an item, such as an unlabeled button in an app. SandFly reads the label each time it reads the item. You can label items that have a resource ID in the app, and unlabeled controls without one.

A label for a control without a resource ID is kept by the position of the control: the path from the nearest item above it that has a resource ID, or from the top of the window, with the type of each item on the way and its place among items of the same type. The **Add label** dialog shows this position. SandFly reads such a label only while the control has no text of its own. The label is no longer read when the app changes the items between the control and that item, and is read for another control when the app adds or removes items of the same type before the control, or shows another control at the same position. Controls in web pages can't be labeled this way.

#### Add or edit a label {#scripts-labels-add}

1. Move focus to the item.
2. Run the **Add or edit labels** command, in the **Activation** group of commands. See [](#commands).
3. In the **Add label** or **Edit label** dialog, enter the label, then select **OK**.

To remove a label, run **Add or edit labels** on the item, then select **Remove label**. SandFly says "Cannot label" when the item can't be labeled.

To label items from the SandFly menu, turn on **Add or edit labels** in **SandFly menu**. It is off by default. The SandFly menu then has **Labels** for items that can be labeled. When focus is on an unlabeled item, SandFly says that labels are available.

#### Manage custom labels {#scripts-labels-manage}

**Custom labels**, in SandFly settings, lists the apps that have custom labels. Select an app to list its labels, with the time each was last changed. Select a label to edit or remove it.

#### Export and import custom labels {#scripts-labels-export}

**Back up and restore** > **Export settings** includes custom labels. See [](#profiles-export). To share only the labels, export them to a file.

- **Export custom labels**: saves all custom labels to a file and opens the Android share sheet, where you choose where to send or save it. SandFly says "Nothing to export. You have not added any labels" when there are none.
- **Import custom labels**: reads a labels file. In the **Import custom labels to SandFly** dialog, choose **Override** to replace your labels with those in the file when both label the same item, or **Skip** to keep yours.
- **Revert imported labels**: deletes the imported labels and brings back the labels that the import replaced. It is shown after an import.
