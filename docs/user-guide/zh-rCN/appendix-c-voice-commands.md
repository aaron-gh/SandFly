## 语音指令 {#appendix-voice-commands}

这些是 SandFly 接受为语音指令的英文短语。大写词代表在其位置说出的内容，如名称或文本。括号中的词可选，斜杠分隔可互相代替的词：“describe (the/this) image”即“describe image”、“describe the image”或“describe this image”。大小写和语音识别器添加的标点不影响识别。启动语音指令、串联命令和自制短语的方法见 [](#voice-commands)。

除这些短语外，你还可以说**命令**页面显示的任何命令名称，如“Read from top”、“Next item”或“Describe image”，包括宏、自定义菜单和脚本命令的名称。说应用名称可打开该应用，但命令同名时除外。自定义语音指令优先于此处每个短语。见 [](#voice-commands-phrases)。

部分短语可在你所说内容的任何位置找到：它们标为“含……的短语”。例如，“go to the top”含“top”，会移到第一个项目。

### 导航 {#appendix-voice-commands-navigation}

| 说 | 结果 |
| --- | --- |
| "Next heading" | 移到下一个标题。 |
| "Next control" | 移到下一个控件。 |
| "Next link" | 移到下一个链接。 |
| "Next landmark" | 移到网页上的下一个地标。 |
| 含 "first" 或 "top" 的短语 | 移到屏幕上的第一个项目。 |
| 含 "last" 或 "bottom" 的短语 | 移到屏幕上的最后一个项目。 |
| "Find TEXT"，或 "search for TEXT" 或 "search TEXT" | 移到屏幕上第一个包含该文本的项目。 |
| "Find" | 移到下一个包含上次搜索文本的项目。 |
| "Screen search"，或 "search on screen" | 打开屏幕搜索。 |
| "Actions"，或 "custom actions" 或 "action" | 打开聚焦项目的**操作**菜单。 |

### 朗读控件 {#appendix-voice-commands-reading-controls}

| 说 | 结果 |
| --- | --- |
| "Characters navigation"，或 "navigation by characters"、"characters granularity" 或 "read by characters" | 选择**字符**朗读控件。 |
| "Words navigation"，或 "navigation by words"、"words granularity" 或 "read by words" | 选择**字词**朗读控件。 |
| "Lines navigation"，或 "navigation by lines"、"lines granularity" 或 "read by lines" | 选择**行**朗读控件。 |
| "Paragraphs navigation"，或 "navigation by paragraphs"、"paragraphs granularity" 或 "read by paragraphs" | 选择**段落**朗读控件。 |
| "Headings navigation"，或 "navigation by headings"、"headings granularity" 或 "read by headings" | 选择**标题**朗读控件。 |
| "Controls navigation"，或 "navigation by controls"、"controls granularity" 或 "read by controls" | 选择**控件**朗读控件。 |
| "Landmarks navigation"，或 "navigation by landmarks"、"landmarks granularity" 或 "read by landmarks" | 选择**地标**朗读控件。 |
| "Windows navigation"，或 "navigation by windows"、"windows granularity" 或 "read by windows" | 选择**窗口**朗读控件。 |
| "Default navigation"，或 "navigation by default"、"default granularity" 或 "read by default" | 选择**默认导航**。 |

### 朗读 {#appendix-voice-commands-reading}

| 说 | 结果 |
| --- | --- |
| "Read from top" | 从顶部朗读屏幕。 |
| "Read from focused item"，或 "read from cursor" | 从聚焦的项目朗读屏幕。 |
| "Copy last spoken phrase" | 复制 SandFly 最后朗读的短语。 |

### 文本编辑 {#appendix-voice-commands-text-editing}

这些短语作用于聚焦的编辑字段。

| 说 | 结果 |
| --- | --- |
| "Type TEXT"，或 "write TEXT"、"enter TEXT"、"input TEXT"、"dictate TEXT" 或 "spell TEXT" | 输入文本。 |
| "New line"，或 "new paragraph" 或 "press enter" | 在多行文本字段中输入新行，或执行单行字段的操作。 |
| "Select all" | 选择全部文本。 |
| "Select"，或 "start select"、"start selection" 或 "start selection mode" | 启动选择模式。 |
| "Finish select"，或 "finish selection"、"finish selection mode" 或 "end select" | 结束选择模式。 |
| 含 "copy" 的短语 | 复制所选文本。文本字段聚焦时见 [](#appendix-voice-commands-text)。 |
| 含 "cut" 的短语 | 剪切所选文本。文本字段聚焦时见 [](#appendix-voice-commands-text)。 |
| 含 "paste" 的短语 | 粘贴剪贴板内容。 |
| 含 "delete" 的短语 | 删除所选文本。文本字段聚焦时见 [](#appendix-voice-commands-text)。 |

### 文本字段中的文本 {#appendix-voice-commands-text}

这些短语作用于有输入焦点的文本字段中的文本。UNITS 是数字加“characters”、“words”、“sentences”、“lines”或“paragraphs”，如“3 words”或“five words”，或其中之一单独出现，如“word”。数字以英文单词表示时为 1 至 20，也可用数字。“Character”、“letter”和“letters”也有效。UNIT 是“word”、“sentence”、“line”、“paragraph”或“text”；“field”、“text field”和“document”也指文本。这些短语如何计数以及 SandFly 朗读什么，见 [](#voice-commands-text)。

| 说 | 结果 |
| --- | --- |
| "(To) (the) next UNITS"，或 "right (by) UNITS" 或 "forward (by) UNITS" | 将光标向前移过这些单位。 |
| "(To) (the) previous UNITS"，或 "(the) last UNITS"、"left (by) UNITS"、"back (by) UNITS" 或 "backward (by) UNITS" | 将光标向后移过这些单位。 |
| "(To) (the) start of (the) UNIT"，或 "(to) (the) beginning of (the) UNIT" | 将光标移到该单位的开头。 |
| "(To) (the) end of (the) UNIT" | 将光标移到该单位的末尾。 |
| "To (the) start"，或 "to (the) beginning" | 将光标移到文本开头。 |
| "To (the) end" | 将光标移到文本末尾。 |
| "Move (the) (cursor)" 或 "go"，加上述短语之一 | 移动光标，如“move cursor left 3 words”或“go to the end of the line”。 |
| "Select" 或 "highlight"，加上述短语之一 | 从光标处选择文本，如“select next 2 words”。 |
| "Copy" 加上述短语之一 | 从光标处复制文本，如“copy previous sentence”。 |
| "Cut" 加上述短语之一 | 从光标处剪切文本，如“cut to end of paragraph”。 |
| "Delete"，或 "remove" 或 "erase"，加上述短语之一 | 从光标处删除文本，如“delete last 5 words”。 |
| "Select TEXT"，或 "highlight TEXT" | 选择字段中的文本。字段中没有该文本时，激活屏幕上有该文本的项目。 |
| "Copy TEXT" | 复制字段中的文本。 |
| "Cut TEXT" | 剪切字段中的文本。 |
| "Delete TEXT"，或 "remove TEXT" 或 "erase TEXT" | 删除字段中的文本。 |

### 语音 {#appendix-voice-commands-speech}

| 说 | 结果 |
| --- | --- |
| 含 "faster" 的短语，如 "speak faster"，或 "increase speech rate" | 提高语速。 |
| 含 "slower" 的短语，如 "speak slower"，或 "decrease speech rate" | 降低语速。 |
| 含 "language" 或 "languages" 的短语 | 打开朗读语言列表。 |

### 系统 {#appendix-voice-commands-system}

| 说 | 结果 |
| --- | --- |
| 含 "home" 或 "desktop" 的短语 | 前往主屏幕。 |
| "Back"，或 "go back" | 返回。 |
| 含 "notification" 或 "notifications" 的短语 | 打开通知。 |
| "Quick Settings"，或 "quick setting" | 打开快捷设置。 |
| 含 "apps" 且不含 "recent" 或 "recents" 的短语 | 在支持的设备上打开所有应用。 |
| "Recent apps"，或含 "overview"、"recent" 或 "recents" 的短语 | 打开最近应用。 |
| 含 "assistant" 的短语 | 打开设备的语音助手。 |

### SandFly {#appendix-voice-commands-sandfly}

| 说 | 结果 |
| --- | --- |
| "SandFly settings"，或 "SandFly setting"、"TalkBack settings" 或 "TalkBack setting" | 打开 SandFly 设置。 |
| "Hide screen"，或含 "dim" 或 "darken" 的短语 | 隐藏屏幕。 |
| "Show screen"，或 "brighten screen"、"restore screen" 或 "cancel hide screen" | 再次显示屏幕。 |
| "Label TEXT" | 为聚焦的项目设置自定义标签。SandFly 朗读“标签已保存”。 |
| 含 "help" 的短语，或含 "what" 和 "say" 的短语，如 "What can I say" | 打开**语音指令概览**。 |
| "Cancel"、"never mind"、"nevermind" 或 "shut up"，或含 "stop"、"quit"、"quiet" 或 "pause" 的短语 | 停止正在运行的语音指令。 |

### 应用、项目和命令 {#appendix-voice-commands-apps}

| 说 | 结果 |
| --- | --- |
| "Open APP"，或 "launch APP"、"start APP" 或 "switch to APP" | 打开应用。 |
| "Tap ITEM"，或 "tap on ITEM"、"double tap (on) ITEM"、"click (on) ITEM"、"press ITEM"、"activate ITEM" 或 "select ITEM" | 激活屏幕上有该文本的项目。聚焦的文本字段中有该文本时，“Select ITEM”选择字段中的文本。 |
| "Run COMMAND"，或 "do COMMAND" | 运行该名称的命令、宏或脚本命令。 |
| "Run (the) NAME macro"，或 "run (the) macro NAME" | 运行宏。 |
| "Wait"，或 "wait (a) second" | 等待 1 秒。 |
| "Wait NUMBER seconds"，或 "wait NUMBER second" | 等待相应秒数，最多 60 秒。 |

### 通话和消息 {#appendix-voice-commands-calls}

NAME 是联系人名称或电话号码。APP 是消息应用的名称，如 WhatsApp。没有应用，或使用“SMS”、“text”、“text message”或“messages”时，消息发送到默认短信应用。在短信应用和 WhatsApp 中，SandFly 将消息写给联系人，然后在发送前请求确认。其他应用只收到文本，你在应用中选择对话。

| 说 | 结果 |
| --- | --- |
| "Call NAME"，或 "phone NAME"、"ring NAME"、"dial NAME" 或 "make a call to NAME" | 拨打联系人或号码。 |
| "Message NAME saying TEXT"，或 "text NAME saying TEXT"、"send (a) message to NAME saying TEXT"、"send (a) message to NAME that says TEXT" 或 "send NAME (a) message saying TEXT" | 编写消息。 |
| "Message NAME TEXT"，或 "text NAME TEXT" 或 "send (a) message to NAME TEXT" | 将消息写给开头命名的联系人。 |
| "Message NAME on APP saying TEXT"，或 "send (a) message to NAME on APP saying TEXT"、"send (a) message to NAME on APP that says TEXT"、"send (a/an) APP message to NAME saying TEXT"、"send (a/an) APP message to NAME that says TEXT" 或 "tell NAME on APP TEXT" | 在应用中编写消息。 |
| "Send (a/an) APP message to NAME" | 录制文本，然后在应用中编写消息。 |
| "Answer call"、"End call" 或 "Say caller" | 运行该名称的命令：接听来电、拒绝来电或结束进行中的通话，或朗读来电者。 |

SandFly 朗读“Send to NAME: TEXT?”，描述类则朗读“Send to NAME?”。说“yes”、“yeah”、“yep”、“send”、“send it”、“OK”、“okay”、“sure”或“do it”可按**发送**。其他回答使消息不发送，SandFly 朗读“Message not sent”。

### 描述 {#appendix-voice-commands-descriptions}

| 说 | 结果 |
| --- | --- |
| "Describe (the) screen"，或 "describe what's on (the) screen"、"what's on (the/my) screen" 或 "what is on (the/my) screen" | 朗读屏幕描述。 |
| "Describe (the/this) image"，或 "describe (the/this) picture"、"describe (the/this) photo"、"what's in (the/this) image"、"what's in (the/this) picture" 或 "what's in (the/this) photo" | 朗读聚焦图片的描述。 |
| "Copy it"，或 "copy that"、"copy the description"、"copy what you (just) said"、"copy (the) last spoken (phrase)"、"copy (the) last phrase" 或 "copy (the) last thing said" | 复制前一个命令的描述；没有时复制 SandFly 最后朗读的短语。 |
| "Send it to NAME"，或 "send that to NAME"、"send the description to NAME"、"share it with NAME" 或 "send it to NAME on APP" | 将前一个命令的描述作为消息发送；没有时发送 SandFly 最后朗读的短语。 |
| "Send (the/an) image description to NAME"，或 "send (a) description of (the/this) image to NAME"、"send (the/a) picture description to NAME"、"send (a) description of (the/this) picture to NAME" 或 "send (a/the) photo description to NAME" | 描述聚焦的图片并将描述作为消息发送。 |
| "Send (the/a) screen description to NAME"，或 "send (a) description of (the) screen to NAME" | 描述屏幕并将描述作为消息发送。 |

### 串联和其他词 {#appendix-voice-commands-chains}

| 说 | 结果 |
| --- | --- |
| 命令之间的 "then"，或 "and then"、"after that" 或 "afterwards" | 依次运行命令，如“open Messages then call Sam”。 |
| 命令之间的 "and" | 每部分都是命令时依次运行，如“go home and open Chrome”。 |
| 开头的 "please"、"can you"、"could you"、"would you"、"I want to"、"I'd like to" 或 "now" | 省略。 |
| 末尾的 "please"、"for me" 或 "now" | 省略。 |
