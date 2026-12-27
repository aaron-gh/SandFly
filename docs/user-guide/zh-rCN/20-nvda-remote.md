## NVDA 远程访问 {#nvda-remote}

NVDA 远程访问通过 NVDA 远程访问的中继服务器，把 SandFly 连接到 Windows 电脑上的 NVDA，方式与 NVDA 的远程访问和 NVDA Remote 插件相同。电脑上的 NVDA 可以控制手机，手机也可以控制电脑。设置位于 SandFly 主设置 > **NVDA 远程访问**。手表上没有 NVDA 远程访问。

NVDA 远程访问在这部手机与 NVDA 之间工作。它不连接两部手机；连接两部手机见 [](#pro-remote)。

### 连接电脑 {#nvda-remote-connect}

1. 在电脑上，用一个密钥把 NVDA 的远程访问或 NVDA Remote 插件连接到中继服务器。要从电脑控制手机，选择控制另一台电脑的模式。要从手机控制电脑，选择允许电脑被控制的模式。
2. 在手机上进入设置 > **NVDA 远程访问**。
3. 将**中继服务器**和**端口**设为 NVDA 使用的服务器和端口。
4. 将**密钥**设为 NVDA 使用的密钥。
5. 将**模式**设为**电脑控制这部手机**或**这部手机控制电脑**。
6. 选择**连接**。

SandFly 先说 “Connecting to NVDA Remote”（正在连接 NVDA 远程访问）。进入频道后，说 “Connected to NVDA Remote”（已连接到 NVDA 远程访问）。另一模式的 NVDA 进入频道时，说 “Computer connected”（电脑已连接）。NVDA 离开频道时，SandFly 说 “Computer disconnected”（电脑已断开）。没有密钥时，SandFly 说 “No channel key. Set one in NVDA Remote settings”（没有密钥。请在 NVDA 远程访问设置中设置），并且不连接。

NVDA 远程访问运行期间，一条通知显示其状态，并提供**断开连接**。要结束会话，选择通知中的**断开连接**，或设置 > **NVDA 远程访问** 中的**断开连接**。

在 NVDA 中运行自己服务器的电脑，工作方式相同：将**中继服务器**设为电脑的地址，将**端口**设为其服务器的端口。

中继服务器发送消息时，SandFly 在 “Server message”（服务器消息）之后朗读它。同一服务器的每条新消息朗读一次；服务器标记为每次显示的消息，每次都朗读。

**连接或断开 NVDA 远程访问**和**在手机和电脑之间切换 NVDA 远程访问输入**命令位于设置 > **命令** > **SandFly** 类别。它们默认未分配手势或按键。见 [](#commands)。

### NVDA 远程访问设置 {#nvda-remote-settings}

- **连接**：用下面的设置连接。NVDA 远程访问运行期间，它变为**断开连接**。
- **中继服务器**：中继服务器的主机名或地址。默认为 `nvdaremote.com`。国内用户可换用国内中继服务器，如 `nr.nvdacn.com`、`nr.viyf.org`。
- **端口**：中继服务器的端口。默认为 6837。
- **密钥**：与 NVDA 中相同。密钥只保存在这部手机上：导出的设置、设置同步和设置配置都不包含它。
- **模式**：**电脑控制这部手机**或**这部手机控制电脑**。默认为**电脑控制这部手机**。
- **SandFly 启动时连接**：设置了密钥时，在 SandFly 启动时连接。默认关闭。

更改在 NVDA 远程访问下次连接时生效。

### 安全 {#nvda-remote-security}

SandFly 用 TLS 连接中继服务器。Android 信任服务器证书与其名称时，SandFly 连接。否则，SandFly 不发送任何内容，并显示**不受信任的证书**和证书的 SHA-256 指纹。**信任并连接**保存该服务器和端口的指纹，并连接。此后连接该服务器时，证书指纹相同即可连接；证书不同则再次显示对话框。

中继服务器能读取它转发的内容：语音、按键和剪贴板文本以明文到达服务器。请使用可信的中继服务器。

连接中断时，SandFly 说 “NVDA Remote connection lost. Reconnecting”（NVDA 远程访问连接已断开。正在重新连接），并再次连接：起初最多等待 1 秒，之后等待时间逐渐延长，最长 5 分钟；手机切换网络时立即连接。中继服务器的错误结束会话，SandFly 说 “NVDA Remote disconnected. Server error”（NVDA 远程访问已断开连接。服务器错误）和该错误。另一客户端经服务器发送的错误不结束会话。

### 电脑控制这部手机 {#nvda-remote-controlled}

NVDA 向手机发送按键时，每个按键的作用与手机键盘的按键相同。SandFly 键盘快捷键使用设置 > **键盘快捷键**中选择的按键映射。SandFly 不使用的按键发送给有输入焦点的文本框：

- Android 13 及更高版本上，除 Escape 外的每个按键都发送给文本框。因此，方向键、Backspace、Delete、Enter 和 Ctrl+A 等快捷键可在文本框中使用。
- Android 12 及更早版本上，文本框中只有字符、Backspace、Delete 和 Enter 可用。
- 不在文本框中时，Enter 激活有 SandFly 焦点的项目。

SandFly 不使用的按键，像连接到手机的键盘一样，执行返回和回到主屏幕：

- Escape 和 Windows+Backspace 返回。
- Alt+Escape 和 Windows+Enter 回到主屏幕。
- Android 13 及更高版本上，不用文本框接收按键的应用，例如终端，改为接收 Escape。

字符按美式键盘输入。

SandFly 朗读的内容发送给 NVDA，NVDA 用自己的声音朗读。SandFly 在手机上仍朗读。NVDA 发送的剪贴板文本替换手机剪贴板，SandFly 说 “Clipboard set from the computer”（剪贴板已由电脑设置）。

来自 NVDA 的按键只能运行部分 SandFly 命令。以下情况算作命令由 NVDA 运行：NVDA 的按键运行它；或它在 NVDA 按键后 2 秒内运行，且此后无人触摸手机或使用手机键盘，例如用 Enter 激活菜单项目。NVDA 可以运行：

- **导航**、**导航设置**、**对象导航**、**屏幕查看**、**在项目上滑动**、**激活**、**滚动**、**按文本导航**、**按元素导航**、**表格**、**网页**、**朗读**、**文本编辑**、**系统操作**、**媒体和音量**和**通知**类别中的命令；其中更改设置、添加标签、翻译、录制音频、启动语音指令、锁屏、重启或关闭手机，或打开无障碍按钮、放大或颜色反转的命令除外。
- **暂停或继续播报语音**。

其他每个命令都被拒绝，SandFly 说 “Not available from NVDA Remote”（无法通过 NVDA 远程访问使用）：更改 SandFly 设置的命令、脚本、宏、自定义菜单、手势配置、设置配置和语音配置、快速设置磁贴、应用快捷方式和其他使用 Shizuku 的命令、描述、盲文、开发者命令、暂停和关闭 SandFly，以及 NVDA 远程访问命令。脚本不接收来自 NVDA 的按键。

### 这部手机控制电脑 {#nvda-remote-controls}

电脑在频道中时，输入发送给电脑。连接到手机的键盘按键，作为 Windows 键盘按键发送给 NVDA。因此，NVDA 键盘命令可用，NVDA 键在电脑上设置。手机本身的按键，例如音量键、返回、主屏幕和电源键，留在手机上。

以下命令通过手势、按键或盲文显示屏运行时，向电脑发送按键：

| 命令 | 按键 |
| --- | --- |
| **下一项** | Down Arrow |
| **上一项** | Up Arrow |
| **按导航设置前往下一项** | Right Arrow |
| **按导航设置前往上一项** | Left Arrow |
| **下一个容器** | Tab |
| **上一个容器** | Shift+Tab |
| **激活** | Enter |
| **长按** | Applications |
| **返回** | Escape |
| **主屏幕** | Windows |
| **向前滚动** | Page Down |
| **向后滚动** | Page Up |
| **将焦点移至屏幕上的第一个项目** | Ctrl+Home |
| **将焦点移至屏幕上的最后一个项目** | Ctrl+End |
| **暂停或继续播报语音** | Ctrl |

其他命令在手机上运行。脚本和宏运行的命令也在手机上运行。

NVDA 朗读的内容，SandFly 也朗读。NVDA 切换语言处，文字转语音引擎有该语言的声音时，SandFly 用该语言朗读该部分。NVDA 拼读的文本逐字符拼读。NVDA 的提示音，例如进度条的提示音，在手机上播放。

**在手机和电脑之间切换 NVDA 远程访问输入**把按键和手势留在手机上，或再次发送给电脑。SandFly 说 “Input to the phone”（输入发送到手机）或 “Input to the computer”（输入发送到电脑）。输入切换到手机时，电脑上按住的按键被释放。NVDA 远程访问命令的键盘快捷键留在手机上；其中一个快捷键使用 SandFly 键时，SandFly 键也留在手机上。在另一模式下，该命令说 “Only available while this phone controls a computer”（仅在这部手机控制电脑时可用）。

### 限制 {#nvda-remote-limitations}

- NVDA 远程访问与 SandFly Pro 远程控制不同时运行。远程控制期间，NVDA 远程访问不连接，SandFly 说 “Not available while remote control runs”（远程控制运行期间不可用）。远程控制开始时，NVDA 远程访问断开。
- 盲文不发送：NVDA 的盲文显示屏文本不到达手机，SandFly 的也不到达 NVDA。
- SandFly 的声音和振动不发送给 NVDA。NVDA 的声音文件，例如浏览模式的声音，不在手机上播放。
- 手机屏幕上的触摸不发送给电脑。
- 在电脑上暂停语音，会停止手机上的语音。
- 来自 NVDA 的 Ctrl+Alt+Delete 在手机上不起作用。
- 手机本身不运行中继服务器。
