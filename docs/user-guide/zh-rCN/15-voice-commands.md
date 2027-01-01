## 语音指令 {#voice-commands}

语音指令通过说话运行 SandFly 命令：移动焦点、朗读、编辑文本、打开应用、激活屏幕上的项目、给联系人打电话、发送消息，或描述屏幕。一条语音指令可包含多个命令，依次运行。SandFly 设置中的**语音指令**可为 SandFly 不理解的命令开启 AI、设定语音编辑的时间上限、保存你创建的语音指令，并列出 SandFly 不理解的短语。

全部短语列表见 [](#appendix-voice-commands)。

### 启动语音指令 {#voice-commands-start}

1. 使用**启动语音指令**命令。在 SandFly 手势布局中，先右后上。见 [](#appendix-gestures)。
2. 说出命令。

SandFly 显示**使用语音指令控制 SandFly**，并给出可说的示例。选择**使用语音指令**开始录音。不再显示此对话框：取消勾选**始终显示此消息**。

语音指令需要麦克风权限。SandFly 使用设置 > **输入** > **听写**中选择的语音识别器录音。见 [](#typing)。

屏幕锁定时或设备设置期间，语音指令不可用。屏幕锁定时，SandFly 会说明这一点，并说出打开 SandFly 菜单的手势。

列出命令：说 “Help”（帮助）或 “What can I say”（我可以说什么）。SandFly 打开**语音指令概览**。

**启动语音指令**命令也在**系统操作**类别中，因此可用键盘快捷键或菜单项运行。把它添加到 SandFly 菜单见 [](#commands-edit-menu)。

### 输入命令 {#voice-commands-typed}

**命令**的**系统操作**组中的**用盲文输入命令**和**用键盘输入命令**以文本而不是语音接收语音指令。两者默认都没有手势或键盘快捷键。文本与说出相同词语时一样运行，语音反馈也相同：命令名称，宏、自定义菜单和脚本命令的名称，自定义语音指令，“call Anna”或“open Telegram”等短语模式，命令链，以及**用 AI 理解语音指令**开启时的 AI 服务。见 [](#voice-commands-phrases)。输入的命令不需要麦克风，屏幕锁定时不可用。

- **用盲文输入命令**在整个屏幕上显示盲文界面。见 [](#braille-commands-command-line)。
- **用键盘输入命令**在屏幕顶部打开一个供实体键盘输入的框。SandFly 播报输入的每个字符。Backspace 删除最后一个字符，上箭头和下箭头调出之前输入的较早和较新的命令，Enter 运行命令。Escape 关闭该框而不运行命令，SandFly 播报“Command entry closed”（命令输入已关闭）。该框打开期间，按键不发送到屏幕上的应用，与 SandFly 键、Ctrl、Meta 或左 Alt 一起按下的按键除外。触摸屏幕、打开另一个应用或屏幕关闭时，该框关闭。

SandFly 保留最近 20 条用盲文或键盘输入的命令，直至 SandFly 停止。这些命令不保存。

### 可以说什么 {#voice-commands-phrases}

SandFly 按以下顺序理解所说内容：

1. 自定义语音指令，按其短语匹配。见 [](#voice-commands-custom)。
2. 任一命令的名称，即 SandFly 在**命令**屏幕上显示的名称，例如 “Read from top”（从顶部开始朗读）、“Describe image”（描述图片）或 “Next heading”（下一个标题）。宏、自定义菜单和脚本命令的名称也算。应用名称（例如 “Gmail”）打开该应用，除非有命令同名。见 [](#commands-list)。
3. 短语模式，例如 “open Chrome”（打开 Chrome）、“tap Settings”（点击设置）、“call Sam”（给 Sam 打电话）或 “type hello”（输入 hello）。见 [](#voice-commands-sandfly)。
4. 原有语音指令之一，例如 “Find save”（查找保存）、“Words navigation”（按字词导航）、“Speak faster”（语速加快）或 “Copy”（复制）。见 [](#appendix-voice-commands)。
5. 开启**用 AI 理解语音指令**时，交给 AI 服务。见 [](#voice-commands-ai)。

大小写和语音识别器添加的标点不影响识别。开头如 “please”、“can you”、“could you”、“I want to”、“now”等词，以及结尾的 “please”、“for me”、“now”，会被忽略。

SandFly 不理解一条命令时，会说 “Can't recognize this command”（无法识别此命令），并说明如何获取命令列表。同一短语第三次不被理解时，还会说 “Added to Phrases not understood”（已添加到未理解的短语）。见 [](#voice-commands-not-understood)。

#### 应用、项目和文本 {#voice-commands-sandfly}

- **打开应用程序**：说 “open”、“launch”、“start”或 “switch to”，再加应用名称。SandFly 先选名称完全相同的应用；没有时，选名称以该词开头的应用；再没有时，选名称中包含该词的应用。没有应用匹配，或多个应用同样匹配时，SandFly 运行同名命令，例如 “open notifications”（打开通知）；没有同名命令时，该语音指令不被理解。
- **激活屏幕上的项目**：说 “tap”、“double tap”、“click”、“press”、“activate”或 “select”，再加项目文本。SandFly 激活第一个全文与该文本相同的项目；没有时，激活第一个文本包含该文本的项目。没有这样的项目时，SandFly 说 “Not found”（未找到）和该文本。“Press enter”（按回车）改为运行**换行**。“Select”加聚焦文本框中有的文本，改为选中该文本。见 [](#voice-commands-text)。
- **输入文字**：说 “type”、“write”或 “enter”，再加文本。SandFly 在聚焦的编辑框中输入，并朗读输入的文本；密码框除外。
- **运行命令**：说 “run”或 “do”加命令名称；或说 “run the”加宏名称再加 “macro”，例如 “run the morning macro”（运行 morning 宏）。
- **等待**：说 “wait”、“wait a second”，或 “wait”加秒数，最多 60 秒。用于命令链中两个命令之间。

#### 文本框中的文本 {#voice-commands-text}

这些短语作用于有输入焦点的文本框中的文本。

- **移动光标**：说 “next”、“previous”、“right”、“left”、“forward”或 “back”，加数字，再加 “characters”、“words”、“sentences”、“lines”或 “paragraphs”，例如 “next 3 words”（后 3 个词）、“move left five words”（向左移五个词）或 “go back two lines”（回退两行）。前面可加 “move”、“move cursor”或 “go”。SandFly 移动光标，并朗读经过的文本。
- **开头和结尾**：说 “start of”、“beginning of”或 “end of”，再加 “word”、“sentence”、“line”、“paragraph”或 “text”，例如 “end of line”（行尾）或 “go to the start of the sentence”（转到句首）。“To start”和 “to end”是文本开头和文本结尾。SandFly 把光标移到那里，并朗读经过的文本。光标已在开头或结尾时，移到上一个的开头或下一个的结尾。
- **选择、复制、剪切或删除**：说 “select”、“copy”、“cut”或 “delete”，再加上述短语之一，例如 “delete next five words”（删除后五个词）、“copy previous 2 sentences”（复制前 2 句）、“select the next line”（选择下一行）、“delete last word”（删除上一个词）或 “delete to end of line”（删除到行尾）。SandFly 说 “Selected text”（已选文本）和所选文本、“copied”（已复制）和复制的文本、“cut”（已剪切）和剪切的文本，或删除的文本加 “deleted”（已删除）。复制后光标位置不变。
- **选择、复制、剪切或删除某段文本**：说 “select”、“copy”、“cut”或 “delete”，再加文本框中的一段文本，例如 “select crocodile”（选择 crocodile）。SandFly 查找离光标最近的该文本，不计大小写，也不计词间标点，并对其操作。文本框中没有该文本时，SandFly 说 “Not found”（未找到）和该文本。

数字可用英文词表示 1 至 20，也可用数字；不说数字时，作用于一个，例如 “select previous word”（选择上一个词）。光标所在的词、句、行或段，从光标处算作第一个。数词时不计标点。一行到换行处结束。删除整词、整句、整行或整段时，也删除它们留下的空格或换行。没有可移动的内容时，SandFly 说 “Beginning of field”（文本框开头）或 “End of field”（文本框结尾）。

命令名称优先：“Next word”（下一个字词）和 “Previous character”（上一个字符）运行相应命令。见 [](#voice-commands-phrases)。

没有文本框有输入焦点时，“select”加文本激活带该文本的项目，其他短语按原有语音指令理解。聚焦文本框是密码框或其中没有该文本时，“select”加文本也激活该项目。其他短语在密码框中时，SandFly 说 “Not available in password fields”（密码框中不可用）。

#### 通话和消息 {#voice-commands-calls}

- **拨打电话**：说 “call”、“phone”、“ring”或 “dial”，再加联系人名称或电话号码。SandFly 说 “Calling”（正在呼叫）和名称，并开始通话。首次使用时，SandFly 请求拨打电话的权限；允许后再次说出命令。没有权限时，电话应用打开并显示号码。
- **发送消息**：例如 “message Sam saying I'm on my way”、“text Sam I'm on my way”、“send a message to Sam on WhatsApp saying hello”或 “tell Sam on Signal hello”。不说消息文本时，SandFly 说 “Message to”（发消息给）和名称，并录制文本。

使用联系人名称时，SandFly 需要读取联系人的权限，首次使用时会请求。多个联系人同名时，SandFly 说 “More than one contact named”（有多个联系人名为……）和他们的全名；请说全名。没有联系人同名时，SandFly 说 “No contact named”（没有联系人名为……）和该名称。

未说应用名称时，消息发往默认短信应用。使用短信或 WhatsApp 时，SandFly 打开带文本的对话，说 “Send to”（发送给）、名称和文本，并录制回答。说 “yes”、“send”、“OK”或 “sure”，SandFly 按下**发送**并说 “Send pressed”（已按下发送）。回答其他内容或不回答，消息留在应用中未发送，SandFly 说 “Message not sent”（消息未发送）。其他应用打开带文本的分享屏幕，在此处选择对话。

#### 描述 {#voice-commands-describe}

- **描述屏幕**：说 “describe the screen”或 “what's on the screen”。
- **描述聚焦的图片**：说 “describe this image”、“describe the photo”或 “what's in this picture”。
- **复制**：说 “copy it”、“copy that”或 “copy the description”，复制上一条命令的描述；没有时，复制 SandFly 上次朗读的短语。
- **发送**：说 “send it to Sam”、“share it with Sam”或 “send it to Sam on WhatsApp”，把上一条命令的描述作为消息发送；没有时，发送 SandFly 上次朗读的短语。“Send the image description to Sam”和 “send the screen description to Sam”在一条命令中完成描述和发送；SandFly 在按下**发送**前说 “Send to”（发送给）和名称。

这些命令使用设置 > **图片和屏幕描述**和设置 > **AI 服务**所设置的 AI 服务或端侧描述。见 [](#descriptions)。

### 命令链 {#voice-commands-chains}

一条语音指令可包含多个命令，用 “then”、“and then”、“after that”或 “afterwards”连接，例如 “open Messages then call Sam”。每部分都是命令时，“and”也可连接命令：“go home and open Chrome”是两个命令，而 “tap Salt and pepper”是一个。SandFly 依次运行命令，每个改变屏幕的命令后短暂停顿。

命令失败时（例如未找到项目），SandFly 说明原因并停止。不是命令的部分按原有语音指令理解；也不是原有语音指令时，SandFly 说 “Not understood”（未理解）和该部分。

命令链运行期间要停止它：启动另一条语音指令并说 “stop”、“cancel”、“quit”或 “never mind”。启动另一条语音指令也会停止正在运行的命令链。

### 语音编辑 {#voice-commands-editing}

**开始语音编辑**在**文本编辑**类别中，可连续录制针对聚焦文本框的语音指令，无需每条命令都做手势。它默认没有手势。见 [](#commands-list)。

1. 把焦点移到文本框。
2. 运行**开始语音编辑**。SandFly 说 “Voice editing on”（语音编辑已开启），开始录音时播放提示音。
3. 说出命令。SandFly 运行它、朗读结果，并在语音结束后再次录音。一条命令后开始录音时，提示音再次播放。

语音编辑仅运行以下命令：

- **文本编辑**和**按文本导航**类别中的命令，按名称说出，例如 “Select all”、“Copy”、“Paste”、“Clear text”、“End of text”、“Next word”或 “Previous character”。**听写**和**开始语音编辑**不运行。见 [](#typing-editing-commands)。
- “Type”、“write”或 “enter”加文本，SandFly 在光标处输入并朗读。
- “New line”、“new paragraph”或 “press enter”，运行**换行**。
- 文本框文本的短语，例如 “delete next five words”、“end of line”或 “select crocodile”。此处 “select”加文本始终作用于文本框中的文本。见 [](#voice-commands-text)。
- 原有语音指令中的文本编辑短语，例如 “Select”、“Finish selection”、“Delete”、“Cut”或 “Spell TEXT”。此处按整条命令匹配。见 [](#appendix-voice-commands-text-editing)。
- 运行上述命令之一或宏的自定义语音指令。见 [](#voice-commands-custom)。
- 上述命令组成的命令链，例如 “select all then cut”。见 [](#voice-commands-chains)。

其他内容不运行：SandFly 说 “Not understood”（未理解）和所说内容，并再次录音。不是命令的文本不会输入；请在其前说 “type”。

以下情况语音编辑结束，SandFly 说 “Voice editing off”（语音编辑已关闭）：

- 再次运行**开始语音编辑**。
- 说 “stop editing”、“stop voice editing”、“end editing”、“end voice editing”、“voice editing off”、“start voice editing”、“stop”、“cancel”、“quit”或 “never mind”。
- 焦点离开文本框。
- 自语音编辑开始起，设置 > **语音指令** > **语音编辑时间上限**已过：可选 5、10、20 或 30 分钟，默认为 10 分钟。
- 语音识别连续失败三次，或缺少麦克风权限。

SandFly 录音时语音静音，以免录入。什么都不说时，重新开始录音，不播放提示音。语音编辑使用设置 > **输入** > **听写**中选择的语音识别器录音，不使用 AI 纠正。**听写**、**听写、播放或暂停媒体**和**启动语音指令**会结束语音编辑，不说 “Voice editing off”。

### 用 AI 理解语音指令 {#voice-commands-ai}

设置 > **语音指令** > **用 AI 理解语音指令**把 SandFly 不理解的语音指令，或未完全理解的命令链，发送给正在使用的 AI 服务，由它转换为命令。SandFly 发送所说内容、命令名称和屏幕上项目的文本。默认关闭。

此开关需要在设置 > **AI 服务**中设置 AI 服务：端侧 AI、SandFly Pro，或其他带密钥的服务。见 [](#descriptions) 和 [](#pro)。AI 的回答可运行命令、激活项目、打开应用、输入文本、等待、打电话、发送消息、描述屏幕或图片、复制，或朗读简短回答。

### 自定义语音指令 {#voice-commands-custom}

自定义语音指令是用一个短语运行一个命令。自定义语音指令优先于其他所有语音指令。

1. 在 SandFly 设置中选择**语音指令**。
2. 在**自定义语音指令**下选择**添加语音指令**。
3. 输入短语，最多 200 个字符。
4. 选择类别，再选择命令。

选择一条自定义语音指令，可**更改短语**、**更改命令**和**删除**。两条自定义语音指令不能有相同短语。

**导出到文件**把自定义语音指令保存到文件，**从文件导入**从文件添加。见 [](#api-item-files)。

自定义语音指令可运行任一命令，包括宏或自定义菜单。用一个短语运行多个步骤：创建宏，并为宏设置短语。见 [](#macros)。

### 未理解的短语 {#voice-commands-not-understood}

SandFly 统计它不理解的语音指令。不被理解三次的短语列在设置 > **语音指令** > **未理解的短语**下，SandFly 说 “Added to Phrases not understood”（已添加到未理解的短语）。

把列出的短语设为自定义语音指令：

1. 在 SandFly 设置中选择**语音指令**。
2. 在**未理解的短语**下选择该短语。
3. 选择**添加语音指令**。
4. 选择类别，再选择命令。

该短语离开列表。**删除**把短语从列表中移除，不创建语音指令。

短语计数方式与自定义语音指令匹配方式相同：大小写、标点，以及开头或结尾如 “please”等词不影响。仅整条语音指令计数，命令链的一部分不计数。不计数的情况：

- 密码框有输入焦点时说的语音指令。
- 以 “type”、“write”或 “enter”开头的短语。
- 长于 200 个字符的短语。
- 语音编辑期间说的命令。

短语上次不被理解 7 天后，计数被忘记；列出的短语在 30 天后被忘记。SandFly 最多保留 50 个短语。短语保存在设备上，不在设置文件或设置配置中。

**保存未理解的短语**开启或关闭计数。默认开启。关闭它会删除计数和列表。

### 语言 {#voice-commands-languages}

语音指令使用设备语言。原有语音指令的短语、短语模式和连接词随 SandFly 翻译，命令名称按 SandFly 显示它们的语言朗读。[](#appendix-voice-commands) 中的短语是英文短语。
