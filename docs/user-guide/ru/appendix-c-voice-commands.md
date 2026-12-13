## Голосовые команды {#appendix-voice-commands}

Это английские фразы, которые SandFly принимает как голосовые команды. Слова заглавными буквами обозначают то, что вы говорите на их месте, например имя или текст. Слова в скобках необязательны, а косая черта разделяет слова, которые могут заменять друг друга: "describe (the/this) image" — это "describe image", "describe the image" или "describe this image". Регистр и пунктуация, которую добавляет распознаватель речи, не важны. О том, как начать голосовую команду, соединять команды и делать свои фразы, см. [](#voice-commands).

Кроме этих фраз, можно сказать название любой команды в том виде, как его показывает экран **Команды**, например "Read from top", "Next item" или "Describe image", в том числе названия макросов, пользовательских меню и команд скриптов. Название приложения открывает приложение, если только у команды нет такого названия. Пользовательские голосовые команды идут раньше всех фраз здесь. См. [](#voice-commands-phrases).

Некоторые фразы находятся в любом месте сказанного: они помечены «фраза с». Например, "go to the top" содержит "top" и перемещает к первому объекту.

### Навигация {#appendix-voice-commands-navigation}

| Скажите | Что происходит |
| --- | --- |
| "Next heading" | Переходит к следующему заголовку. |
| "Next control" | Переходит к следующему элементу управления. |
| "Next link" | Переходит к следующей ссылке. |
| "Next landmark" | Переходит к следующему ориентиру на веб-странице. |
| Фраза с "first" или "top" | Переходит к первому объекту на экране. |
| Фраза с "last" или "bottom" | Переходит к последнему объекту на экране. |
| "Find TEXT", "search for TEXT" или "search TEXT" | Переходит к первому объекту на экране, в котором есть текст. |
| "Find" | Переходит к следующему объекту, в котором есть текст последнего поиска. |
| "Screen search" или "search on screen" | Открывает поиск по экрану. |
| "Actions", "custom actions" или "action" | Открывает меню **Действия** объекта в фокусе. |

### Элементы управления чтением {#appendix-voice-commands-reading-controls}

| Скажите | Что происходит |
| --- | --- |
| "Characters navigation", "navigation by characters", "characters granularity" или "read by characters" | Выбирает элемент управления чтением **Символы**. |
| "Words navigation", "navigation by words", "words granularity" или "read by words" | Выбирает элемент управления чтением **Слова**. |
| "Lines navigation", "navigation by lines", "lines granularity" или "read by lines" | Выбирает элемент управления чтением **Строки**. |
| "Paragraphs navigation", "navigation by paragraphs", "paragraphs granularity" или "read by paragraphs" | Выбирает элемент управления чтением **Абзацы**. |
| "Headings navigation", "navigation by headings", "headings granularity" или "read by headings" | Выбирает элемент управления чтением **Заголовки**. |
| "Controls navigation", "navigation by controls", "controls granularity" или "read by controls" | Выбирает элемент управления чтением **Управление**. |
| "Landmarks navigation", "navigation by landmarks", "landmarks granularity" или "read by landmarks" | Выбирает элемент управления чтением **Ориентиры**. |
| "Windows navigation", "navigation by windows", "windows granularity" или "read by windows" | Выбирает элемент управления чтением **Окна**. |
| "Default navigation", "navigation by default", "default granularity" или "read by default" | Выбирает **Навигация по умолчанию**. |

### Чтение {#appendix-voice-commands-reading}

| Скажите | Что происходит |
| --- | --- |
| "Read from top" | Читает экран с начала. |
| "Read from focused item" или "read from cursor" | Читает экран с объекта в фокусе. |
| "Copy last spoken phrase" | Копирует последнюю фразу, которую произнёс SandFly. |

### Редактирование текста {#appendix-voice-commands-text-editing}

Эти фразы действуют на поле редактирования в фокусе.

| Скажите | Что происходит |
| --- | --- |
| "Type TEXT", "write TEXT", "enter TEXT", "input TEXT", "dictate TEXT" или "spell TEXT" | Вводит текст. |
| "New line", "new paragraph" или "press enter" | Вводит новую строку в текстовом поле из нескольких строк или выполняет действие поля из одной строки. |
| "Select all" | Выделяет весь текст. |
| "Select", "start select", "start selection" или "start selection mode" | Включает режим выделения. |
| "Finish select", "finish selection", "finish selection mode" или "end select" | Выключает режим выделения. |
| Фраза с "copy" | Копирует выделенный текст. Когда в фокусе текстовое поле, см. [](#appendix-voice-commands-text). |
| Фраза с "cut" | Вырезает выделенный текст. Когда в фокусе текстовое поле, см. [](#appendix-voice-commands-text). |
| Фраза с "paste" | Вставляет буфер обмена. |
| Фраза с "delete" | Удаляет выделенный текст. Когда в фокусе текстовое поле, см. [](#appendix-voice-commands-text). |

### Текст в текстовом поле {#appendix-voice-commands-text}

Эти фразы действуют на текст текстового поля с фокусом ввода. UNITS — это число и "characters", "words", "sentences", "lines" или "paragraphs", например "3 words" или "five words", либо одно из них без числа, например "word". Число — от 1 до 20 словами или цифрами. "Character", "letter" и "letters" тоже работают. UNIT — это "word", "sentence", "line", "paragraph" или "text"; "field", "text field" и "document" — тоже текст. О том, как фразы считают и что SandFly говорит, см. [](#voice-commands-text).

| Скажите | Что происходит |
| --- | --- |
| "Next UNITS", "to (the) next UNITS", "right (by) UNITS" или "forward (by) UNITS" | Перемещает курсор вперёд на эти единицы. |
| "Previous UNITS", "to (the) previous UNITS", "last UNITS", "left (by) UNITS", "back (by) UNITS" или "backward (by) UNITS" | Перемещает курсор назад на эти единицы. |
| "(To) (the) start of (the) UNIT" или "(to) (the) beginning of (the) UNIT" | Перемещает курсор в начало единицы. |
| "(To) (the) end of (the) UNIT" | Перемещает курсор в конец единицы. |
| "To (the) start" или "to (the) beginning" | Перемещает курсор в начало текста. |
| "To (the) end" | Перемещает курсор в конец текста. |
| "Move (the) (cursor)" или "go" и одна из фраз выше | Перемещает курсор, например "move cursor left 3 words" или "go to the end of the line". |
| "Select" или "highlight" и одна из фраз выше | Выделяет текст от курсора, например "select next 2 words". |
| "Copy" и одна из фраз выше | Копирует текст от курсора, например "copy previous sentence". |
| "Cut" и одна из фраз выше | Вырезает текст от курсора, например "cut to end of paragraph". |
| "Delete", "remove" или "erase" и одна из фраз выше | Удаляет текст от курсора, например "delete last 5 words". |
| "Select TEXT" или "highlight TEXT" | Выделяет текст в поле. Без него активирует объект на экране с этим текстом. |
| "Copy TEXT" | Копирует текст в поле. |
| "Cut TEXT" | Вырезает текст в поле. |
| "Delete TEXT", "remove TEXT" или "erase TEXT" | Удаляет текст в поле. |

### Речь {#appendix-voice-commands-speech}

| Скажите | Что происходит |
| --- | --- |
| Фраза с "faster", например "speak faster", или "increase speech rate" | Повышает скорость речи. |
| Фраза с "slower", например "speak slower", или "decrease speech rate" | Снижает скорость речи. |
| Фраза с "language" или "languages" | Открывает список языков озвучивания. |

### Система {#appendix-voice-commands-system}

| Скажите | Что происходит |
| --- | --- |
| Фраза с "home" или "desktop" | Переходит на главный экран. |
| "Back" или "go back" | Переходит назад. |
| Фраза с "notification" или "notifications" | Открывает уведомления. |
| "Quick Settings" или "quick setting" | Открывает быстрые настройки. |
| Фраза с "apps", но без "recent" и "recents" | Открывает все приложения на устройствах, где это поддерживается. |
| "Recent apps" или фраза с "overview", "recent" или "recents" | Открывает недавние приложения. |
| Фраза с "assistant" | Открывает голосового помощника устройства. |

### SandFly {#appendix-voice-commands-sandfly}

| Скажите | Что происходит |
| --- | --- |
| "SandFly settings", "SandFly setting", "TalkBack settings" или "TalkBack setting" | Открывает настройки SandFly. |
| "Hide screen" или фраза с "dim" или "darken" | Скрывает экран. |
| "Show screen", "brighten screen", "restore screen" или "cancel hide screen" | Снова показывает экран. |
| "Label TEXT" | Даёт объекту в фокусе персональный ярлык. SandFly сообщает «Ярлык сохранён». |
| Фраза с "help" или со "what" и "say", например "What can I say" | Открывает **Обзор голосовых команд**. |
| "Cancel", "never mind", "nevermind" или "shut up" либо фраза с "stop", "quit", "quiet" или "pause" | Останавливает выполняющуюся голосовую команду. |

### Приложения, объекты и команды {#appendix-voice-commands-apps}

| Скажите | Что происходит |
| --- | --- |
| "Open APP", "launch APP", "start APP" или "switch to APP" | Открывает приложение. |
| "Tap ITEM", "tap on ITEM", "double tap (on) ITEM", "click (on) ITEM", "press ITEM", "activate ITEM" или "select ITEM" | Активирует объект на экране с этим текстом. "Select ITEM" выделяет текст в текстовом поле в фокусе, когда в нём есть этот текст. |
| "Run COMMAND" или "do COMMAND" | Выполняет команду, макрос или команду скрипта с этим названием. |
| "Run (the) NAME macro" или "run (the) macro NAME" | Выполняет макрос. |
| "Wait" или "wait (a) second" | Ждёт 1 секунду. |
| "Wait NUMBER seconds" или "wait NUMBER second" | Ждёт это число секунд, до 60. |

### Звонки и сообщения {#appendix-voice-commands-calls}

NAME — это имя контакта или номер телефона. APP — название приложения для сообщений, например WhatsApp. Без приложения или с "SMS", "text", "text message" или "messages" сообщение уходит в приложение SMS по умолчанию. В приложении SMS и в WhatsApp SandFly пишет сообщение контакту и затем просит подтверждения, прежде чем отправить. Другие приложения получают только текст, а беседу вы выбираете в приложении.

| Скажите | Что происходит |
| --- | --- |
| "Call NAME", "phone NAME", "ring NAME", "dial NAME" или "make a call to NAME" | Звонит контакту или на номер. |
| "Message NAME saying TEXT", "text NAME saying TEXT", "send (a) message to NAME saying TEXT", "send (a) message to NAME that says TEXT" или "send NAME (a) message saying TEXT" | Пишет сообщение. |
| "Message NAME TEXT", "text NAME TEXT" или "send (a) message to NAME TEXT" | Пишет сообщение контакту, названному в начале. |
| "Message NAME on APP saying TEXT", "send (a) message to NAME on APP saying TEXT", "send (a) message to NAME on APP that says TEXT", "send (a/an) APP message to NAME saying TEXT", "send (a/an) APP message to NAME that says TEXT" или "tell NAME on APP TEXT" | Пишет сообщение в приложении. |
| "Send (a/an) APP message to NAME" | Записывает текст, затем пишет сообщение в приложении. |
| "Answer call", "End call" или "Say caller" | Выполняет команду с этим названием: отвечает на звонящий вызов, отклоняет его или завершает текущий разговор либо называет звонящего по звонящему вызову. |

SandFly говорит "Send to NAME: TEXT?" или "Send to NAME?" для описания. Скажите "yes", "yeah", "yep", "send", "send it", "OK", "okay", "sure" или "do it", чтобы нажать **Отправить**. Любой другой ответ оставляет сообщение неотправленным, и SandFly сообщает «Сообщение не отправлено».

### Описания {#appendix-voice-commands-descriptions}

| Скажите | Что происходит |
| --- | --- |
| "Describe (the) screen", "describe what's on (the) screen", "what's on (the/my) screen" или "what is on (the/my) screen" | Читает описание экрана. |
| "Describe (the/this) image", "describe (the/this) picture", "describe (the/this) photo", "what's in (the/this) image", "what's in (the/this) picture" или "what's in (the/this) photo" | Читает описание изображения в фокусе. |
| "Copy it", "copy that", "copy the description", "copy what you (just) said", "copy (the) last spoken (phrase)", "copy (the) last phrase" или "copy (the) last thing said" | Копирует описание из предыдущей команды или, если его нет, последнюю фразу, которую произнёс SandFly. |
| "Send it to NAME", "send that to NAME", "send the description to NAME", "share it with NAME" или "send it to NAME on APP" | Отправляет описание из предыдущей команды или, если его нет, последнюю фразу, которую произнёс SandFly, сообщением. |
| "Send (the/an) image description to NAME", "send (a) description of (the/this) image to NAME", "send (the/a) picture description to NAME", "send (a) description of (the/this) picture to NAME" или "send (a/the) photo description to NAME" | Описывает изображение в фокусе и отправляет описание сообщением. |
| "Send (the/a) screen description to NAME" или "send (a) description of (the) screen to NAME" | Описывает экран и отправляет описание сообщением. |

### Цепочки и другие слова {#appendix-voice-commands-chains}

| Скажите | Что происходит |
| --- | --- |
| "then", "and then", "after that" или "afterwards" между командами | Выполняет команды одну за другой, например "open Messages then call Sam". |
| "and" между командами | Выполняет команды одну за другой, когда каждая часть — команда, например "go home and open Chrome". |
| "please", "can you", "could you", "would you", "I want to", "I'd like to" или "now" в начале | Опускается. |
| "please", "for me" или "now" в конце | Опускается. |
