## Translation {#translation}

SandFly can translate what it said last, the text of a text field, and, with automatic translation, all speech and notifications in other languages. Translations are made on the phone or by a translation service or AI service that you choose. Settings are in **Translation**.

### Translate the last spoken phrase {#translation-last-phrase}

**Translate last spoken phrase** translates what SandFly said last and reads the translation. With focus in a text field, it translates the text of the field instead, except in password fields.

The command is in the **Reading** category in **Commands** and has no gesture by default. Assign it to a gesture or a key there. See [](#commands).

1. Move focus to an item, or let SandFly read something.
2. Run **Translate last spoken phrase**.

SandFly reads the translation. When the text is already in the target language, SandFly says "Already in" and the language. With **On-device (ML Kit)** and **Detect language**, text with letters in two scripts, such as English text with its role said in Arabic, is translated from the language of the script that has most of its letters. When there is nothing to translate, SandFly says "Nothing to translate".

If you run the command again right after, SandFly translates the same original text again, not the translation, so a language you changed in between takes effect. A translation is kept until the text or the settings change, so running the command again doesn't send the text to the service again.

The translation is added to the speech history, so the commands that repeat, spell and copy the last spoken phrase work on it. Text over 5,000 characters is cut.

### Translate text that you write {#translation-text-field}

**Translate text field** replaces the text of the focused text field with its translation, made by the translation service. When text is selected, only the selection is translated. The command isn't available in password fields.

The command is in the **Text editing** category in **Commands** and has no gesture by default.

1. Write text in a text field. To translate part of it, select that part.
2. Run **Translate text field**.
3. Choose the language from the list. The languages chosen before come first.

SandFly reads the translation. To put the text back as it was, run the command again before you change the text or select any of it.

To always use the same language, choose it in **Translation** > **Translate text fields into**. The default is **Ask every time**. The language of the text is detected; **Translate from** and **Translate into** don't apply.

Text over 5,000 characters isn't translated; select a part of it instead. If the text changes while it is being translated, it isn't replaced.

### Choose the translation service {#translation-service}

1. Go to **Translation** > **Translation service**.
2. Choose what translates.

The list has, in this order:

- **On-device (ML Kit)**: translates on the phone with downloaded languages. The default on phones. Not on watches. See [](#translation-on-device).
- The models that only translate, such as **Hy-MT3 1.8B**, with their size and the memory they need. See [](#translation-on-device-model).
- The downloaded models of On-device AI, such as **Gemma 4 E2B**. See [](#translation-on-device-model).
- **Same as AI services**: what **AI services** uses: the on-device AI model while **Use on-device AI** is on, otherwise the AI service in use, such as SandFly Pro, Gemini or Claude. The default on watches. See [](#descriptions-ai-services).
- The AI services that are set up, such as **Gemini** or **Claude**. After a service, choose its model: **Model in** _service_ **settings**, a model from the list of the service, or **Enter a model name**. SandFly Pro has no model choice. The service translates also while **Use on-device AI** is on.
- **Google Cloud Translation**, **DeepL**, **Microsoft Translator** and **Yandex Translate**: need your API key from the service. For **Yandex Translate**, create an API key of a service account with the `ai.translate.user` role in Yandex Cloud.
- **LibreTranslate**: needs the address of a LibreTranslate server, such as `https://libretranslate.com` or your own server, and an API key if the server needs one.

**Translation service** shows what translates, with the model of an AI service when one is chosen. When you choose a service that needs an API key or an address, SandFly asks for it at once. The settings of the service are then in a category of their own on the **Translation** screen, such as **DeepL settings**:

- The API key item, such as **DeepL API key**: paste the key and choose **Save**. **Get a key** opens the website of the service, where you create a key. To remove the key, clear the field and choose **Save**.
- **Address**, for LibreTranslate: the address of the server. It must start with `https://`.
- **Region**, for Microsoft Translator: the Azure region of your Translator resource, such as `westeurope`. Leave it empty for a global resource (**Global**).
- **Folder ID**, for Yandex Translate: the ID of your folder in Yandex Cloud, sent with each request. Leave it empty if the API key works without it (**Not set**).

A service that isn't ready shows "not set up" after its name. An AI service that is no longer set up shows "not set up", and the service in **AI services** is used. Text that you translate is sent to the service, except with **On-device (ML Kit)**, an on-device model, or **Same as AI services** while on-device AI is on. API keys stay on the phone: exported settings don't include them.

### On-device AI models for translation {#translation-on-device-model}

A model in **Translation service** translates on the phone, with **Use on-device AI** on or off, and needs no other model of On-device AI. It isn't used for **Describe image** or other requests unless it is also the model of On-device AI.

The downloaded models of On-device AI are listed. Download them in **AI services** > **On-device AI**. See [](#descriptions-on-device-download). When the chosen model is deleted, **Translation service** is **Same as AI services**.

**Hy-MT3 1.8B** (1.8 GB, experimental) is a translation model from Tencent for about 100 languages. It needs about 4 GB of memory, and is listed when the phone has enough memory or it is downloaded. When you choose it and it isn't downloaded, SandFly downloads it; on mobile data, SandFly asks first. **Translation service** shows the download progress, and translations use **Same as AI services** until the download finishes. Delete it in **AI services** > **On-device AI** > **Manage models**.

**Hy-MT3 1.8B** is told only the target language. When **Translate from** is **Detect language** and **Translate text in the target language into** sets a language, SandFly identifies the language of the text on the phone, as for **On-device (ML Kit)**, and translates text that is already in the target language into that language. Text longer than 1,500 characters is cut to its first 1,500 characters.

Only one on-device AI model is loaded at a time. When the model for translation is another model than the model of On-device AI, a translation unloads the model of On-device AI and loads the model for translation, and the next request for the model of On-device AI, such as **Describe image**, unloads it again. The model that is loaded stays in memory as **Keep recognition models loaded** sets. See [](#descriptions-model-settings).

### Choose the languages {#translation-languages}

- **Translate from**: **Detect language** (the default) or a language.
- **Translate into**: **Device language** (the default) or a language.
- **Translate text in the target language into**: a second language for text that is already in the target language, or **Don't translate** (the default). For example, an English speaker who reads German and English can choose German here. Shown only while **Translate from** is **Detect language**.
- **Swap languages**: swaps the languages of **Translate from** and **Translate into**, and SandFly says the new pair. Shown only while **Translate from** is a language.

With **On-device (ML Kit)**, the lists show the languages that on-device translation supports. Language detection runs on the phone. With **Yandex Translate**, the lists show the languages that Yandex Translate supports. Bashkir is listed only with **Google Cloud Translation**, **Microsoft Translator**, **Yandex Translate** and an **AI service** that isn't a model on the phone. Abkhaz, Buryat, Chechen, Chuvash, Erzya, Hill Mari, Kabardian, Karachay-Balkar, Komi, Moksha, Nogai, Ossetian, Papiamento, Tuvan, Udmurt and Yakut are listed only with **Yandex Translate** and an **AI service** that isn't a model on the phone. The first time, SandFly may say "Language detection is downloading. Try again in a moment."

### On-device languages {#translation-on-device}

With **On-device (ML Kit)** as the translation service or the automatic translation service, the **On-device (ML Kit) settings** category has these items:

- **On-device languages**: lists the languages and which are downloaded. Choose a language that isn't downloaded to download it, about 30 MB, or a downloaded one to delete it.
- **Download all languages**: downloads every language that isn't downloaded, one at a time, after a dialog with their number and size. While they download, the item shows how many are done, and SandFly announces each quarter while the **Translation** screen is open. The downloads continue after you leave the screen. Choose the item again to stop them.
- **Download languages on Wi-Fi only** (off by default): languages download only on Wi-Fi.

A language that is needed and isn't downloaded is downloaded the first time it is needed, with English, through which other language pairs are translated. SandFly says which languages are downloading.

### Automatic translation {#translation-automatic}

The **Automatic translation** category has these settings:

- **Automatic translation** (off by default): speech in another language than **Translate into** is translated before SandFly reads it, notifications included.
- **Translate notifications** (off by default): translates only notifications, while **Automatic translation** is off.
- **Automatic translation service**: **On-device (ML Kit)**, **Google Cloud Translation**, **DeepL**, **Microsoft Translator**, **Yandex Translate** or **LibreTranslate**. AI models and services aren't offered. The default is the translation service, or **On-device (ML Kit)** when the translation service is an AI model or service.
- **Languages not translated**: languages that SandFly reads as they are, such as languages you understand. None by default.

The last two settings are available while **Automatic translation** or **Translate notifications** is on.

To turn automatic translation on and off without opening settings, use the **Automatic translation** reading control. It is off by default; turn it on in **Reading controls**. The **Automatic translation** command, in the **Reading** category in **Commands**, does the same; it has no gesture by default. See [](#commands).

#### How automatic translation works {#translation-automatic-details}

SandFly identifies the language of each utterance on the phone. Text that is in the target language, in one of **Languages not translated**, or, when **Translate from** is a language, in any other language, is read as it is and isn't sent to a service. Text with fewer than three letters isn't checked, and neither is text marked with a language that isn't translated, such as keyboard keys and phonetic letters.

The sounds and vibrations of an utterance play at once, and the words follow when the translation is ready. A translation that takes longer than 3 seconds, or fails, is replaced by the original text. SandFly keeps recent translations, so moving back to an item doesn't translate it again.

With **On-device (ML Kit)**, a language that isn't downloaded starts to download once SandFly is sure of it. While it downloads, speech is read untranslated, and when it has downloaded, SandFly reads the item you are on again, translated, unless you moved on. A notification waits for the download for up to 30 seconds.

Notifications are translated before they are queued, so they keep their place. A notification read with a voice profile keeps the voice of that profile. Private notifications aren't translated, so their text is never sent to a service. See [](#notifications).

### How translations are read {#translation-speech}

The **Speech** category has these settings:

- **Use a voice for the target language** (on by default): the translation is marked with its language, so SandFly changes the voice as for other text in that language, following the language settings in **Speech**. See [](#speech).
- **Say the original language** (off by default): SandFly says the language of the original text before the translation, such as "From German:".
- **Copy translations to the clipboard** (off by default): each translation is copied to the clipboard.

### Translation error messages {#translation-errors}

When a translation fails, SandFly says why, for example:

- The API key or the LibreTranslate address is missing: "Enter the DeepL API key in Translation settings."
- The service didn't accept the API key, or its usage limit is reached.
- The service can't be reached.
- The service doesn't translate the language.
- "Language not detected".
- Languages for on-device translation are still downloading, or couldn't be downloaded.

For other failures, SandFly says that the service couldn't translate the text, with the message of the service.
