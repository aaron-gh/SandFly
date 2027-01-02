## Speech {#speech}

The **Speech** screen in SandFly settings sets the speech engine, voice, rate, pitch and volume, voice profiles, languages, pronunciation, and what stops speech. It has the groups **Voice**, **Languages**, **Pronunciation**, **Stopping speech** and **Other apps**.

Where speech plays, the volume it plays at, audio ducking and **Low-latency audio** are on the **Audio output** screen. See [](#sound). What SandFly says about each item, such as usage hints, punctuation and emoji, is on the **Verbosity** screen. See [](#verbosity).

### Choose a speech engine {#speech-engine}

SandFly uses its own speech engine setting, separate from the Android default engine.

1. Go to **Speech** > **Text-to-speech engine**.
2. Choose an installed engine, or **System default** to use the engine set in Android.

**Language** and **Voice**, below **Text-to-speech engine**, set the language and voice of **SandFly default**:

- **Language**: **Default**, or one of the languages of the engine.
- **Voice**: **Default**, or one of the voices of the engine in the chosen language. Choosing a voice while **Language** is **Default** also sets **Language** to the language of the voice.

Both lists show "Loading" while SandFly starts the engine to list its languages and voices. Choosing another engine sets both to **Default**. With both on **Default**, SandFly speaks in the language set for the engine in Android, or else in the system language. Text in other languages still switches language, and languages with a voice in **Voices by language** use that voice. See [](#speech-voices-by-language).

**Speech** > **System text-to-speech settings** opens the Android text-to-speech settings, where you can install voices and set the system default engine. It isn't shown on TVs.

The **Speech engine** reading control switches between the installed engines when you swipe up or down. It changes the engine of **SandFly default** and sets **Language** and **Voice** to **Default**, so it isn't available while a voice profile is in use. It isn't in the reading controls by default. To add it, go to **Reading controls**. See [](#commands).

Some engines play their audio themselves, such as engines that pass text on to other engines. SandFly detects them and plays their speech the usual way instead of through **Low-latency audio**. Auto TTS, Smart TTS and Easy Voice always speak the usual way.

### Change the speech rate, pitch and volume {#speech-rate}

The sliders in the **Voice** group set the speech of **SandFly default**. They're available only while SandFly is on.

- **Speech rate**: from 10% to 600%. The default is 100%.
- **Speech pitch**: from 20% to 200%. The default is 100%.
- **Speech volume**: from 1 to 100. The default is 100.

**Speech rate step**, below **Speech rate**, sets how much the rate changes at a time with the **Speech rate** sliders of this screen and of voice profiles, the **Speech rate** reading control and the speech rate commands. **10% of the rate**, the default, changes the rate in use by a tenth of it. **1%**, **2%**, **5%**, **10%** and **20%** move to the next multiple of that step, such as from 133% to 135% with **5%**.

**Speech rate boost**, below **Speech rate step**, makes speech 1.25 to 6 times as fast as the speech rate, at the same pitch. The default is **Off**. With **Audio output** > **Low-latency audio** on, SandFly speeds up the engine's audio as it plays it, to at most 6 times the engine's speed. Speech that plays the usual way, such as during a call, while the microphone is in use or with **Low-latency audio** off, is sent to the engine at the speech rate times the boost, up to the engine's highest rate: 400% for Google's speech engine and 600% for other engines.

On Android 11 and later, when the engine of **SandFly default** is Google's speech engine, **Keep Google's newer voice model** asks Google to synthesize at up to twice the normal rate and at normal pitch. SandFly applies the selected rate and pitch during playback. The switch is off by default, so Google receives the selected rate and pitch directly. With the switch on, SandFly plays Google's speech even when **Low-latency audio** is off.

**Reset speech settings**, below **Speech volume**, sets the speech rate, pitch and volume to 100%, turns **Speech rate boost** off and sets the voice in use to **SandFly default**, after a confirmation. It doesn't change voice profiles, voices by language, or the speech engine, language and voice.

While a voice profile is in use, the **Voice profiles** item shows "In use:" and the name of the profile, and these sliders don't change how it sounds. Changing the rate or pitch with commands or reading controls then changes the profile in use. See [](#speech-voice-profiles).

You can also change speech without opening settings:

- The **Speech rate** reading control, which is in the reading controls by default: swipe up or down to change the rate.
- The **Increase speech rate**, **Decrease speech rate**, **Increase speech pitch** and **Decrease speech pitch** commands, for gestures, keyboard shortcuts and menus.
- The **Increase speech volume**, **Decrease speech volume** and **Reset speech rate and pitch** commands, in the **Speech** group of commands, which have default keyboard shortcuts. See [](#appendix-keyboard-shortcuts).

To choose whether speech plays at the accessibility, media, ring or call volume, see [](#sound-speech-volume). To change the speech volume with the volume keys, see [](#buttons-speech-volume).

### Speech before the first unlock {#speech-before-first-unlock}

After the device starts, until you unlock it for the first time, Android runs only the speech engines that support direct boot, such as the engine that came with the device. If **Text-to-speech engine** isn't one of them, SandFly uses another installed engine until the first unlock.

**Speech** > **Before first unlock** sets the speech used until the first unlock:

- **Text-to-speech engine**: one of the engines that can run before the first unlock.
- **Speech rate**: from 10% to 600%.
- **Speech pitch**: from 20% to 200%.
- **Speech volume**: from 1% to 100%.

Each setting starts with **Same as** and the name of the setting on the **Speech** screen, such as **Same as Speech rate**. That is the default, and uses the setting on the **Speech** screen or of the voice profile in use. The other choices apply over the voice profile in use. Voice effects are the same as after the first unlock.

When you unlock the device, SandFly switches to the usual engine, rate, pitch and volume. The speech rate and pitch commands and reading controls change the usual settings, not these.

### Repeat the last phrase slower {#speech-repeat-slower}

The **Repeat last spoken phrase slower** command, in the **Reading** group of commands, says the last spoken phrase again once, slower, in the same voice. The speech rate doesn't change, so the next item is spoken at the usual rate.

**Speech** > **Repeat slower by** sets how much slower: 5%, 10%, 15%, 20%, 25%, 30%, 40% or 50%. The default is 15%.

To use the command, assign it to a gesture or keyboard shortcut, or add it to a menu. See [](#commands).

### Spelling speech rate {#speech-spelling-rate}

**Speech** > **Spelling speech rate**, in the **Voice** group, sets the rate of **Spell last spoken phrase** and **Spell the password field**, as a percentage of the speech rate: 25%, 50%, 60%, 70%, 80%, 90%, 100%, 125%, 150% or 200%. The default is 100%. Reading by character doesn't change.

### Voice profiles {#speech-voice-profiles}

A voice profile is a set of speech settings that you can switch to at once: a speech engine, language, voice, volume, rate, pitch, voice effects, and **Send long text a sentence at a time**. For example, one profile can use another engine for reading long text while **SandFly default** stays fast.

**SandFly default** is always in the list. It uses the settings on the **Speech** screen. While a profile is in use, all speech uses the engine and voice of the profile, so SandFly doesn't switch language or dialect, except for languages that have a voice of their own in **Voices by language**. See [](#speech-voices-by-language).

Voice profiles are also used for emoji, numbers and languages: see [](#speech-emoji), [](#speech-numbers) and [](#speech-voices-by-language).

#### Add a voice profile {#speech-add-voice-profile}

1. Go to **Speech** > **Voice profiles**.
2. Choose **Add voice profile**.
3. Enter a name, or leave the field empty to use the suggested name, such as "Voice profile 1". Choose **OK**.

SandFly opens the settings of the new profile. A new profile starts with the speech volume, rate, pitch, voice effects and **Send long text a sentence at a time** of **SandFly default**, and with its language and voice when the profile uses the same engine.

#### Voice profile settings {#speech-voice-profile-settings}

To change a profile, go to **Speech** > **Voice profiles** and choose the profile.

- **Name**: renames the profile.
- **Text-to-speech engine**: the engine of the profile. An engine that is no longer installed is listed with "not installed".
- **Language** and **Voice**: as on the **Speech** screen, for this profile.
- **Speech volume**, **Speech rate**, **Speech rate boost** and **Speech pitch**: as on the **Speech** screen, for this profile.
- **Play sample**: speaks a sample sentence with the engine, voice, volume, rate, pitch and voice effects set here, in the language of the profile where SandFly has the sentence in it. "Sample not played" means that the engine didn't start or returned an error.
- **Voice effects**: the voice effects of this profile. See [](#voice-effects). Not on watches.
- **Send long text a sentence at a time**: as on the **Speech** screen, for this profile. See [](#speech-pronunciation).
- **Keep Google's newer voice model**: as on the **Speech** screen, for this profile. Shown when the profile's engine is Google's speech engine, on Android 11 and later. Off by default.
- **Keep the engine started**: keeps the engine of this profile running while another engine is in use and the screen is on, so that switching to the profile doesn't wait for the engine to start. Each engine kept started runs as a process of its own. Off by default.
- **Move up** and **Move down**: on watches only. On phones, you move profiles in the list.
- **Delete voice profile**: deletes the profile after you confirm.

#### Switch voice profiles {#speech-switch-voice-profile}

- **Speech** > **Voice profiles** > **Voice profile in use**: choose **SandFly default** or a profile.
- The **Voice profile** reading control: swipe up or down to go through **SandFly default** and the profiles, in the order of the **Voice profiles** screen. It isn't in the reading controls by default. To add it, go to **Reading controls**.
- The **Choose voice profile**, **Next voice profile** and **Previous voice profile** commands, in the **Speech** group of commands.
- Once you have a profile, the **Voice profiles** group of commands has a **Use voice profile** command for **SandFly default** and for each profile, for gestures, keyboard shortcuts and menus.

You can also add a **Voice profile** item to the SandFly menu. See [](#commands).

#### Order, rename and delete voice profiles {#speech-manage-voice-profiles}

On the **Voice profiles** screen:

- To move a profile, touch and hold it and drag it up or down, or use its **Move up** and **Move down** actions. SandFly announces which profile it moved above or below.
- To rename or delete a profile, use its **Rename** and **Delete** actions, or touch and hold the profile to open a menu with them.

**Keep the engine of the previous voice profile started**, on the **Voice profiles** screen, keeps the engine of the profile used before the current one running while the screen is on, so that switching back doesn't wait for the engine to start. It's off by default.

### Emoji voice and rate {#speech-emoji}

Two settings in the **Voice** group change how emoji sound:

- **Emoji voice**: **Same as speech**, the default, or a voice profile to speak emoji with.
- **Emoji speech rate**: the rate of emoji as a percentage of the speech rate, from 50% to 300%. The default is 100%.

They apply whether the speech engine reads the emoji or SandFly replaces them with their names. Whether emoji are read, and how, is set in **Verbosity** > **Emoji**. See [](#verbosity-emoji).

### Number voice {#speech-numbers}

**Speech** > **Number voice** sets a voice profile for numbers written in Western digits, such as "2", "2:30", "1,000.5", "10-20" or "2 PM", in text that is spoken with another voice, such as Bengali or Hindi text with a voice of its own in **Voices by language**. **Same as speech**, the default, speaks numbers with the voice of the text around them.

With a voice profile chosen, each number in text spoken with another voice is spoken as a separate utterance with the voice of the profile. Numbers in text spoken with the voice of the profile stay in the text. A number includes the punctuation between its digits (`:` `.` `,` `-` `/`), a `+` before it, a `%` after it, and AM or PM after it. Digits that are part of a word, such as "mp3", are not numbers. See [](#speech-voices-by-language).

### Command feedback and text editing voice {#speech-command-feedback}

**Speech** > **Voice for command feedback and text editing** sets the voice that says what a command or a text edit did. It covers the answers of commands, such as the time and date, the battery level, the status and the title of the window, and the result of copy, cut and paste. It doesn't cover voice commands, the questions and answers of the AI, or the speech of macros. **SandFly's voice**, the default, says them as always. A voice profile says them in that profile's voice instead. See [](#speech-voice-profiles).

Speech that is off or muted, the speech filter and script rewrites, the pronunciation dictionary, and the speech history apply as to any speech, so **Repeat last spoken phrase** repeats these texts too. A touch, a gesture or a key that stops SandFly's speech stops this voice too, and only what it says. While the profile is reading a notification, SandFly's own voice says the text, so that the notification isn't cut off. The commands that copy, paste or select text don't stop a notification that a voice profile is reading, as other gestures and shortcuts do, so that the notification goes on.

**Read command feedback over SandFly's speech** is available while a voice profile is chosen. With it off, the feedback waits in SandFly's speech queue. With it on, it is said at once, over what SandFly is saying. It's off by default.

**Queue command feedback** sets what happens when you give a command while the answer to a command is still being said, such as the time and date, and then the battery level. On, the default, the new answer waits for the one before it. Off, it replaces the one before it, so you hear the latest answer at once. Only the answer of a command is replaced: the speech and the notifications around it go on. It applies in SandFly's voice and in a voice profile, also with **Read command feedback over SandFly's speech** on, where the new answer stops the one before it in the profile and SandFly's speech isn't cut off. This includes a new answer said in SandFly's voice, as while the profile reads a notification. Notifications have their own setting, **Notifications** > **When another notification is read**.

If the engine of the voice profile doesn't start within 2 seconds, SandFly's own voice says the text. With **Read command feedback over SandFly's speech** on, the text is dropped instead.

### Popups voice {#speech-popups}

**Speech** > **Voice for popups** sets the voice that says popups, the short messages that Android and apps show over the screen for a few seconds, such as "Press back again to exit". **SandFly's voice**, the default, says them as always. A voice profile says them in that profile's voice instead. See [](#speech-voice-profiles).

It works as **Voice for command feedback and text editing** does: speech that is off or muted, the speech filter, the dictionary and the speech history apply, a touch or a gesture that stops SandFly's speech stops this voice too, and notifications read in the same profile go on.

**Read popups over SandFly's speech** is available while a voice profile is chosen. With it off, the popup waits in SandFly's speech queue, after what SandFly is saying and what is queued before it, and what comes after it waits for the popup to end. With it on, the popup still waits for its turn in the queue, but its voice says it over what comes after it, which doesn't wait for it. It's off by default.

**Queue popups** sets what happens when a popup comes while another is being said. On, the default, the new popup waits for the one before it. Off, it replaces the one before it. With **Read popups over SandFly's speech** on, the voice stops saying the old one, also when SandFly's voice says the new popup. Only popups are replaced.

### Keyboard echo voice {#speech-keyboard-echo}

**Speech** > **Voice for keyboard echo** sets the voice that says what you type and delete with the on-screen, physical, braille and handwriting keyboards and with a braille display. **SandFly's voice**, the default, says it as always. A voice profile says it in that profile's voice instead. See [](#speech-voice-profiles). What is said as you type is set in **Typing** > **Keyboard echo**. See [](#typing-keyboard-echo).

The next key interrupts the voice. While the profile is reading a notification, SandFly's own voice says the text.

### Voice effects {#voice-effects}

**Speech** > **Voice effects** sets an 11-band equalizer and compression effects for **SandFly default**. **Voice effects** on the screen of a voice profile sets them for that profile. A new profile starts with the voice effects of **SandFly default**, including the separate effects of each output and Bluetooth device. Voice effects aren't available on watches.

The **Voice effects** screen has:

- **Use voice effects**: turns the equalizer and effects on or off without changing them. On by default.
- **Output**: **All outputs**, **Phone speaker**, **Wired headphones**, **Bluetooth**, then each Bluetooth device by name: those connected now and those with effects kept. The settings below are those of the chosen output or device. The output and device that speech plays on now are marked "in use". The screen opens with the device or output in use if it has separate effects, otherwise **All outputs**.
- **Separate effects for this output**: shown for every choice except **All outputs**. On: the output or device uses its own preset, effects and bands, which start as the ones it used before. Off: an output uses those of **All outputs**, and a Bluetooth device those of **Bluetooth**; its own are kept. Off by default.
- **Preset**: **Flat**, **Clarity**, **Bass boost**, **Bass cut**, **Treble boost**, **Treble cut**, **Warm**, **Reduce harshness**, **Reduce sibilance**, **Small speaker** or **Deep bass**, then your saved presets. A preset sets the bands and the effects. The bands start flat and the effects off. Changing a band or an effect sets **Preset** to **Custom**.
- **Save as preset**: saves the bands and effects as a preset with a name. Saved presets are listed for **SandFly default** and for every voice profile. You can save up to 50 presets.
- **Saved presets**: lists the saved presets, then **Import from file**. Choose a preset for **Rename**, **Delete**, **Export to file**, which saves the preset as a file, or **Share**, which opens the share sheet with the preset as a file. **Import from file** adds the bands and effects of a file saved with **Export to file** or **Share** as a saved preset, with a name that starts as the file name. Deleting a preset doesn't change voice effects set to it.
- **Export to file**: saves the bands and effects of the chosen output or device as a file, to use on another phone or with another voice.
- **Share**: opens the share sheet with the bands and effects of the chosen output or device as a file, to send in a message or an email.
- **Import from file**: replaces the bands and effects of the chosen output or device with those of a file saved with **Export to file** or **Share**. **Use voice effects** and **Separate effects for this output** don't change.

To add a received voice effects file as a saved preset, open the file with SandFly, or share it to SandFly, and choose **Import voice effects preset**. SandFly asks for the preset's name, which starts as the file name, and saves the preset when you choose **OK**. The preset isn't used until you choose it in **Preset**.
- **Bass compression**, **Voice compression** and **Treble compression**: **Off**, **Low**, **Medium** or **High**. Each compresses speech in its range, below 200 Hz, 200 Hz to 4 kHz, or above 4 kHz, and raises its level, so that quiet parts of the range are louder. **Deep bass** uses **Bass compression** at **Medium**.
- **Equalizer**: a slider for each band: 64 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 3 kHz, 4 kHz, 6 kHz, 8 kHz and 16 kHz, each from -12 dB to +12 dB.

When a band boosts or an effect is on, a limiter keeps speech from clipping.

**Phone speaker** includes the earpiece. **Wired headphones** includes USB headphones and headsets. **Bluetooth** includes Bluetooth speakers and hearing aids. A Bluetooth device is told apart by its name, so two devices with the same name share their effects, and renaming a device starts it without its own. A device is listed while it is connected, and stays listed once **Separate effects for this output** has been turned on for it. Effects are kept for up to 50 devices per voice; past that, the device whose effects were changed least recently is dropped, one without separate effects first. Other outputs, such as HDMI and casting, use the effects of **All outputs**. SandFly checks the output when an output is connected or removed, and at most every 2 seconds when speech starts. After a change in Android's output switcher, the first speech can still have the effects of the previous output.

Voice effects apply to speech that SandFly plays through **Audio output** > **Low-latency audio**. With **Low-latency audio** off, they apply as an audio effect on Android 9 and later where the device supports it. Otherwise the **Voice effects** item reads "Needs Audio output > Low-latency audio". Engines that pass text on to other engines apply the effect only if they pass the audio session on as well. See [](#sound).

Reading controls: **Voice effects** turns the voice effects of the voice in use on or off, and each equalizer band has a reading control, such as **Equalizer 1 kHz**. Swipe up or down to change the band by 1 dB. The band reading controls change the bands of the Bluetooth device or output in use if it has separate effects, otherwise those of **All outputs**. They aren't in the reading controls by default. To add them, go to **Reading controls**. The **Use voice effects** command, in the **Speech** group of commands, turns voice effects on or off.

### Languages {#speech-languages}

When an app marks text as another language, SandFly switches the voice to that language. The **Languages** group sets how:

- **Switch language automatically**: switches to the voice of another language for text in that language. On by default.
- **Switch dialect automatically**: switches to another regional form of the language of the voice, such as British English for text marked as British English while the voice speaks US English. On by default.
- **Voices by language**: the languages you read, each with a voice. See [](#speech-voices-by-language).
- **Identify languages from words**: tells apart languages that are written in the same script by their words, for text that apps don't mark. Off by default.

With a change turned off, SandFly reads the text in the voice in use, without pauses around it.

SandFly finds the engine's voice for each language in the background, and keeps it for the next time SandFly starts, until the speech engine is updated. When the engine starts, SandFly finds the voices of the languages in **Voices by language**, the device's languages and the languages of the enabled keyboards, and checks the kept ones again. For another language, the voice is found the first time text in that language is read. Until the voice is found, which can take a few seconds, and for a language the engine has no voice for, the text is read in the voice in use.

With **Switch language automatically** on, SandFly also finds the language of text that apps don't mark from its script, such as Arabic or Greek letters in English text, and from letters that only one of your languages uses. In an app set to its own app language, text the app doesn't mark is read in the app's language unless another language is found in it. Where an app marks text as a language that isn't written in the script of the text, such as Cyrillic text marked as English, SandFly finds the language as for text without a mark. Text in a script that none of your languages is written in is read in the language whose letters it uses, such as Ukrainian for Cyrillic with є, ї or ґ, and otherwise in the language most often written in that script, such as Russian for Cyrillic. **Identify languages from words** uses on-device language identification, for pieces of text of at least 12 letters. Where the words of such a piece aren't identified as one of your languages, the piece is read in the one of your languages whose own letters it uses, if only one is.

The **Switch language automatically** and **Identify languages from words** commands, in the **Speech** group of commands, turn these settings on or off.

#### Voices by language {#speech-voices-by-language}

**Speech** > **Voices by language** lists the languages you add. Each language is spoken with **SandFly default**, using the voice of the engine for that language, or with a voice profile. Use a profile when the default engine has a voice for the language that you don't want to use.

To add a language:

1. Go to **Speech** > **Voices by language**.
2. Choose **Add language**. SandFly lists the languages of all installed engines.
3. Choose the language. SandFly adds it with **SandFly default**.
4. To use a voice profile, choose the language in the list, then choose the profile.

To remove a language, choose it and choose **Remove language**.

When two or more of the listed languages, or a listed language and the language of the voice, share a script, such as English and French in Latin script, the screen shows a list for that script, such as **Latin script**. It sets the language of text in that script when nothing else identifies it.

#### Change the spoken language {#speech-spoken-language}

The **Spoken language** reading control and the **Change spoken language** command change the language of SandFly default speech. While a voice profile is in use, the profile sets the language, and the reading control has no value. A language installed in the engine while SandFly runs is offered by the second use of the reading control or the command a minute or more after it is installed. The reading control isn't in the reading controls by default.

### Pronunciation {#speech-pronunciation}

The **Pronunciation** group has:

- **Use pitch changes**: speaks deleted text at a lower pitch instead of saying "deleted" after it. On by default.
- **Speak letters phonetically when reviewing**: for letters you move over or select by character, and spelled text.
- **Speak letters phonetically when typing**: for keyboard keys and letters you type or delete.
- **Send long text a sentence at a time**: for speech engines that are slow to stop, such as Gryphon, so that a swipe stops long text at once. Many engines pause longer between sentences sent separately, so leave it off if your engine stops quickly. Off by default.
- **Read line breaks as spaces**: reads text without the pauses at its line breaks. Off by default.
- **Use speech dictionary**, **Speech dictionary** and **Symbol dictionary**: see [](#speech-dictionary).

The two phonetic letter settings each have four choices:

- **Off**: says only the letter.
- **After the letter, delayed, like "h, hotel"**: the default. When you move by character, the word follows after a short delay, and moving on before then skips it.
- **After the letter, no delay, like "h hotel"**.
- **Instead of the letter, like "hotel"**.

Phonetic words are in the language chosen with the language switcher, else the system language. A letter that language has none for gets one in the language the letter is spoken in, such as Japanese for kana. Not every language has phonetic words.

### Speech dictionary {#speech-dictionary}

**Speech** > **Speech dictionary** changes how text is spoken in all speech, such as a word said as another word, or a symbol said as a space. Entries apply in order, each to the text that the one before it left. They apply in SandFly settings too, except on the speech, symbol and braille dictionary screens and their dialogs, which are read as written.

To add an entry:

1. Go to **Speech** > **Speech dictionary**.
2. Choose **Add a replacement**.
3. In **Text**, enter the text to find. In **Say as**, enter what to say instead. Leave **Say as** empty to leave the text out.
4. To use the entry in one app only, choose **App: All apps**, then the app.
5. In **Text-to-speech engine: All engines**, choose **All engines**, or the engine the entry is for.
6. Choose **Whole words only**, on by default, to match only whole words, and **Regular expression** to match a regular expression. See [](#speech-regular-expressions).
7. Choose **OK**.

The screen lists **All apps**, then each app that has entries, by name, with the number of entries. Choose one to open its entries. **Add a replacement** on that screen adds an entry for that app, or for **All apps**.

**All apps** and each app have the accessibility actions **Delete**, which deletes their entries after asking, and **Export to file**, which saves only their entries. **All apps** also has **Import from file**. After **Delete** on an app, focus moves to the next app, or to the one before when it was the last.

Choose an entry for **Edit**, **Choose an app** and **Remove**. **Choose an app** limits the entry to one app, or **All apps**. An entry for one app applies while a window of that app is the last window shown. Entries apply in the order they were added, whichever app they are for.

An entry for one text-to-speech engine applies only to text that engine says: as SandFly's engine, as the engine SandFly switches to when an engine fails, or as the engine of a voice profile that says it, such as one chosen in **Voice for command feedback and text editing**, **Emoji voice** or **Voices by language**. For that engine, it replaces the entries for **All engines** that find the same text. Entries for one engine apply after the entries for all engines.

**Import from file** and **Export to file** load and save the entries as a file, with the app and the text-to-speech engine of each entry. See [](#api-item-files).

**Ignore Arabic diacritics and letter forms**, off by default, makes entries without **Regular expression** match Arabic text without its diacritics (tashkeel) and tatweel, with أ, إ, آ and ٱ as ا, and ى as ي. One entry then covers every way the word is written, such as أحمد, احمد and أَحْمَد. The diacritics of the last letter of a match are replaced with it; the text around it keeps its diacritics. The setting is on the **Speech dictionary** screen when SandFly or the device is in Arabic, or when an entry has Arabic text.

To speak text without the entries, such as to hear how the speech engine pronounces a word, turn off **Speech** > **Use speech dictionary**. The entries are kept. The **Turn speech dictionary on or off** command, in the **Speech** category, turns the setting on or off and announces "Speech dictionary on" or "Speech dictionary off". The symbol dictionary still applies while the speech dictionary is off.

The braille dictionary, for braille displays, is in braille settings. See [](#braille).

#### Regular expressions {#speech-regular-expressions}

With **Regular expression** on, the text to find in the speech dictionary and the braille dictionary is a regular expression, as is the item text of macro steps and tests with **Regular expression** on. SandFly uses Java regular expressions, as Android apps do.

| Expression | Matches |
| --- | --- |
| `.` | Any one character. |
| `*` | The character or group before it, any number of times or not at all. |
| `+` | The character or group before it, once or more. |
| `?` | The character or group before it, once or not at all. |
| `{2,4}` | The character or group before it, 2 to 4 times. |
| `[abc]` | One of the characters in the brackets. `[a-z]` is a range. |
| `[^abc]` | One character that isn't in the brackets. |
| `\d` | A digit. |
| `\s` | A space, tab or line break. |
| `\w` | A letter, digit or underscore, in any language. |
| `\b` | The start or end of a word. |
| `^` and `$` | The start and end of the text. |
| `(` and `)` | A group: `(ha)+` matches "ha", "haha" and "hahaha". |

A vertical bar matches what is on either side of it: `cat|dog` matches "cat" or "dog", and `(Send|OK)` either word inside a longer expression. To match one of the characters `.*+?^$|()[]{}\` itself, put a backslash before it: `\.` matches a period and `\?` a question mark.

In the speech and braille dictionaries, a regular expression matches letters only in the case you type. To ignore case, start it with `(?i)`: `(?i)wifi` matches "wifi", "WiFi" and "WIFI", also in other alphabets. Entries without **Regular expression** always ignore case. Macros always ignore case.

**Whole words only** doesn't apply to a regular expression. Put `\b` at the start and end instead: `\bcat\b` matches "cat" but not "category".

In **Say as**, `$1` is the text the first group matched, `$2` the second, and `$0` the whole match. To say a dollar sign, type `\$`; for a backslash, type `\\`. An entry whose replacement names a group that the expression doesn't have changes nothing.

Examples for the speech dictionary:

- `(?i)\bwi-?fi\b`, said as `Wi-Fi`: "wifi", "WiFi" and "wi-fi" are all said the same way.
- `(\d+)%`, said as `$1 percent`: "50%" is said "50 percent".
- `(\d+):(\d\d)`, said as `$1 hours $2`: "10:30" is said "10 hours 30".
- `!{2,}`, said as `!`: "!!!" is said as one exclamation mark.
- `\b\d{6,}\b`, said as `number`: numbers of 6 digits or more are said "number".

In a macro, **Tap item** with the item text `^(Send|Submit)$` and **Regular expression** on taps an item whose whole text is "Send" or "Submit", in any case.

A dictionary entry changes every match in the text. Text longer than 5,000 characters, such as a whole page read at once, isn't searched with regular expressions. Macros search the first 1,000 characters of each text. SandFly refuses an expression that repeats a group with repetition or a vertical bar inside it, such as `(a+)+`, in dictionary entries, imported files and macros.

#### Symbol dictionary {#speech-symbol-dictionary}

**Speech** > **Symbol dictionary** replaces symbols and sequences of symbols, in speech and on a braille display. An entry matches its exact text anywhere, including a period directly after a word, and has no whole-word or regular expression option. Entries apply in order, after the speech dictionary or braille dictionary. You can add up to 500 entries.

Choose **Add a replacement**, enter the **Symbol** and what to **Replace with**, choose the **App** if the entry is for one app, and choose **OK**. Entries are listed by app and have the same **Edit**, **Choose an app**, **Remove**, **Import from file** and **Export to file** options as the speech dictionary.

In speech, entries for punctuation that speech engines don't read aloud, such as a period or comma, don't apply while **Verbosity** > **Speak punctuation and symbols** leaves that punctuation out. With **None**, no entry for a single symbol applies in text, except where **Say symbols that change meaning** keeps the symbol. See [](#verbosity-text).

### Pause and resume speech {#speech-pause}

The **Pause or resume speech** command pauses speech and resumes it. By default, it's a two-finger tap. See [](#appendix-gestures).

When speech resumes:

- With **Audio output** > **Low-latency audio** on, speech stops mid-word and resumes from the same place. SandFly keeps up to 10 seconds of paused speech.
- Otherwise, with engines that report word positions, speech resumes from the word where it stopped.
- With engines that don't report word positions, such as RHVoice and Gryphon, SandFly estimates how far the engine got from how fast it spoke earlier items, and resumes from the start of that sentence or phrase. It can repeat a few words, but doesn't skip any.

SandFly doesn't play the sound and vibration of the item again when speech resumes.

The **Turn speech on or off** command turns all speech off and on.

On a physical keyboard, pressing Ctrl alone pauses speech. Apps don't get Ctrl alone, except the apps in **Keyboard shortcuts** > **Ctrl in apps**. See [](#keyboards-ctrl-in-apps).

### Stop speech {#speech-stop}

The **Stopping speech** group sets what stops speech:

- **Stop speech when touching the screen**: on by default. When off, a gesture that runs a command stops speech, except commands that adjust speech or audio. A double-tap stops speech as the second tap touches the screen. See [](#touch-speech).
- **Interrupt speech when typing**: when a character typed on a physical keyboard stops speech. **Always**, the default, **In edit fields**, or **On keyboard echo**, only when the keyboard echo speaks the character or the word it ends. Not on watches.
- **Interrupt speech on Enter**: Enter on a physical keyboard stops speech. On by default. Not on watches.
- **Cover proximity sensor to stop speech**: covering the proximity sensor stops speech. Off by default. Not shown on TVs or on devices without a proximity sensor.
- **Quiet while recording**: while an app records without headphones connected, SandFly speaks only within 2 seconds of a touch, gesture, key or braille input, and is quiet for other speech, such as notifications, and its sounds, so that they aren't recorded. Vibrations still play. Off by default.

On a physical keyboard, every key except modifier keys, lock keys and the volume keys stops speech, and so do all shortcuts with Ctrl, Alt or Meta. Typed characters and Enter follow the settings above. Space outside an edit field always stops speech.

While another app records from the microphone and during calls, SandFly still speaks what you ask for with a gesture or key, such as the time, the battery level or the window title.

Without headphones, SandFly stops speaking when an app has recorded voice input, such as dictation or a voice assistant, for half a second.

Without headphones, when an app starts recording while you hold a button down with a double tap and hold, such as the voice message button in WhatsApp, SandFly stops speaking and says nothing more, and plays no sounds for what it leaves out, until you touch the screen, make a gesture or press a key again, whatever the **Quiet while recording** setting. Lifting the finger from the button, which locks the recording in WhatsApp, doesn't count.

The screen doesn't time out while SandFly speaks, and the screen timeout starts again when speech ends. On the lock screen, only speech of the focused item and image descriptions keep the screen on, and notification readouts never do. Turning the screen off, with the power key or when it times out, stops speech.

### Speech history {#speech-history}

The **Speech history** command, in the **Reading** group of commands, opens a list of the last 100 texts SandFly spoke, newest first.

- Choose a text for **Copy**, and for **Show all** when the list shortens the text.
- **Clear history**, at the end of the list, removes every text, after you confirm when there is more than one.

The history is kept in memory only, is never saved or logged, and is cleared when SandFly turns off. It doesn't include speech while a password field has focus, or speech while the list is open. Each text is kept to 2,000 characters.

To use the command, assign it to a gesture or keyboard shortcut, or add it to a menu. See [](#commands).

### Let other apps speak {#speech-other-apps}

Apps and scripts can send text to SandFly to speak in your SandFly voice and settings. **Speech** > **Let other apps speak** sets which apps can:

- **Let other apps speak**: turns speech from other apps on or off. Off by default.
- **Play a sound before other apps speak**: plays a sound before each text from another app, so that it can't be mistaken for SandFly speech. Off by default.
- **Apps**: each app that has connected, with a check box to allow it. An app that can speak while the device is locked also has a check box with its name and "while the device is locked". "No app has connected yet." means the list is empty.

The first time an app tries to speak, SandFly shows a notification, "Allow" and the name of the app "to speak through SandFly?", with **Allow** and **Don't allow**. Nothing from the app is spoken until you allow it. Nothing from other apps is spoken while SandFly is off or paused, and apps can't stop or replace SandFly speech.

The keyboard in use can speak without being in the list, and can turn off the SandFly keyboard echo of its own typing.

For developers, see [](#api-speech).

### Speech commands and reading controls {#speech-commands}

The **Speech** group of commands has, among others: **Pause or resume speech**, **Turn speech on or off**, **Increase speech rate**, **Decrease speech rate**, **Increase speech pitch**, **Decrease speech pitch**, **Change spoken language**, **Switch language automatically**, **Identify languages from words**, **Turn speech dictionary on or off**, **Speech on earpiece**, **Choose voice profile**, **Next voice profile**, **Previous voice profile**, **Use voice effects**, **Audio ducking**, **Vibration feedback**, **Increase speech volume**, **Decrease speech volume**, **Reset speech rate and pitch**, **Turn sound feedback (earcons) on or off** and **Open text-to-speech settings**.

The **Reading** group has **Repeat last spoken phrase**, **Repeat last spoken phrase slower**, **Spell last spoken phrase** and **Speech history**.

The speech reading controls are **Speech rate**, **Speech rate boost**, **Spoken language**, **Speech engine**, **Voice profile**, **Voice effects** and the equalizer bands. Only **Speech rate** is in the reading controls by default. The **SandFly audio channel** and **Audio output device** reading controls are described in [](#sound-reading-controls). The **Speech** group of **Reading controls** also has **Speak punctuation and symbols**, **Emoji** and **Speak text formatting** (see [](#verbosity-text)), **Automatic translation** (see [](#translation)) and **Speak only focus moved by the user** (see [](#verbosity-own-speech)).

To assign commands to gestures and keyboard shortcuts, and to add reading controls, see [](#commands).
