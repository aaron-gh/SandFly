## 入门 {#getting-started}

SandFly 是 Android 上的屏幕阅读器。它通过语音合成朗读屏幕内容，播放提示音和振动，并改变触摸手势的工作方式，使你无需看屏幕即可使用设备。SandFly 还可在盲文显示屏上显示屏幕内容，并接受屏幕盲文键盘或实体键盘的输入。

### 设备和 Android 版本 {#getting-started-devices}

SandFly 可在以下设备上运行：

- 运行 Android 8 或更高版本的手机和平板电脑。
- Wear OS 手表。见 [](#devices-watch)。
- Android TV 和 Google TV。见 [](#devices-tv)。

部分功能需要更高版本的 Android，部分需要 Shizuku 或 root。二者可为 SandFly 提供 Android 仅通过 adb 授予的权限。介绍此类功能的小节会注明。见 [](#updates-shizuku)。SandFly Pro 是提供 AI 功能的订阅服务。见 [](#pro)。

### 安装 SandFly {#getting-started-install}

SandFly 以 APK 文件形式发布在 [SandFly 发布页面](https://github.com/aaron-gh/SandFly/releases/latest)。`sandfly.apk` 用于手机、平板电脑和电视，`sandfly-wear.apk` 用于手表。

开发版和 0.8.0 之后的正式版还为每种处理器类型（ABI）提供一个较小的 APK：`sandfly-arm64-v8a.apk`、`sandfly-armeabi-v7a.apk` 和 `sandfly-x86_64.apk`，手表版则在相同名称前加 `sandfly-wear-`。大多数手机使用 arm64-v8a。其他 ABI 的 APK 无法安装。

在手机或平板电脑上安装 SandFly：

1. 在手机浏览器中打开[最新版本](https://github.com/aaron-gh/SandFly/releases/latest)。
2. 下载 `sandfly.apk`。
3. 打开下载的文件。
4. 如 Android 询问，允许浏览器或文件管理器安装应用，然后返回并再次打开该文件。
5. 选择**安装**。

SandFly 作为独立应用安装，有独立的设置，可与设备上的其他屏幕阅读器并存。此后，SandFly 自行安装更新。见 [](#updates)。

注意：在 Android 13 及更高版本上，Android 可能阻止经浏览器或文件管理器安装的无障碍服务。如无法在无障碍设置中开启 SandFly，请在 Android 设置中打开 SandFly 的应用信息，打开**更多**菜单，选择**允许受限设置**。部分手机上，这些项目的名称可能不同。

#### 从电脑安装 {#getting-started-install-computer}

[sandfly.dev/install](https://sandfly.dev/install) 页面可通过 USB 线从电脑的 Chrome 或 Edge 安装 SandFly，也可通过 USB OTG 转接头从另一部 Android 手机的 Chrome 安装。手机须开启**开发者选项**中的 **USB 调试**；页面列出了操作步骤。页面包含以下选项：

- **Install SandFly**（安装 SandFly），可选 **Stable release**（正式版）或 **Development build**（开发版）。默认开启。
- **Remove a newer installed version**（移除已安装的较新版本）：由开发版换回正式版时需要。此选项会删除 SandFly 的设置和已下载文件；如需保留设置，请先导出。见 [](#profiles-export)。
- **Grant adb permissions**（授予 adb 权限）：授予 Android 仅通过 adb 提供的权限，例如更改安全设置。默认开启。见 [](#updates-adb)。
- **Turn on SandFly and turn off other screen readers**（开启 SandFly 并关闭其他屏幕阅读器）。
- **Appear installed from Google Play**（显示为从 Google Play 安装）。见 [](#updates-play-installer)。
- **Volume keys shortcut**（音量键快捷方式）：**Unchanged**（不更改，默认）、**SandFly**，或 **Shortcut Menu**。Shortcut Menu 是用于开关屏幕阅读器的菜单，选择它将安装 Shortcut Menu。
- 安装完成后 **Turn off USB debugging**（关闭 USB 调试）和 **Turn off Developer options**（关闭开发者选项）。默认开启。

选择 **Connect and install**（连接并安装），然后在手机上允许 USB 调试。

### 开启 SandFly {#getting-started-turn-on}

开启 SandFly 前，先关闭其他屏幕阅读器。两个屏幕阅读器同时开启时，二者都会朗读屏幕并处理手势。

1. 打开 Android 的**设置**应用。
2. 进入**无障碍**。部分手机上，SandFly 位于**已安装的应用**或**已下载的应用**等子菜单中。
3. 选择 **SandFly**。
4. 打开开关，然后确认。

SandFly 朗读“SandFly on”（SandFly 已开启）。首次开启时，SandFly 打开手势布局对话框和教程。见 [](#getting-started-first-start)。

#### 用无障碍快捷方式开关 SandFly {#getting-started-shortcut}

Android 可通过无障碍快捷方式开关 SandFly，例如按住两个音量键数秒，或使用无障碍按钮。设置方法：在 Android 设置中进入**设置** > **无障碍** > **SandFly**，为 SandFly 开启快捷方式。可用快捷方式取决于 Android 版本和手机。

### 第一次开启时会发生什么 {#getting-started-first-start}

SandFly 首次开启时，依次打开以下屏幕：

1. **选择手势**对话框（在带触摸屏的设备上）。见 [](#getting-started-gesture-layout)。
2. SandFly 教程。见 [](#getting-started-tutorial)。

如曾使用旧版 SandFly，打开的不是教程，而是介绍本次更新新功能的页面。见 [](#getting-started-new-features)。

如已安装 Backtalk Aaron，SandFly 先复制其设置和自定义标签。见 [](#getting-started-backtalk)。

#### 选择手势布局 {#getting-started-gesture-layout}

**选择手势**对话框有两个按钮：

- **SandFly 手势**：SandFly 的默认手势。双指滑动交给应用，由应用滚动。
- **VoiceOver 手势**：与 iPhone 上的 VoiceOver 相同。双指滑动运行 SandFly 命令，例如从屏幕顶部开始朗读。

未作选择即关闭对话框，将选用 SandFly 手势。如按主屏幕键离开对话框，下次启动 SandFly 时对话框再次打开。作出选择后打开教程，教程教授所选布局的手势。

日后如需更改布局，进入**手势** > **手势布局**。见 [](#gestures)。

#### SandFly 教程 {#getting-started-tutorial}

SandFly 教程通过可在屏幕上练习的课程教授基本手势。教程在 SandFly 首次开启时打开。日后打开教程，进入**帮助和反馈** > **SandFly 教程**，或使用**打开教程**命令。

教程共五章、16 节课：

- **基础知识**：欢迎、触摸浏览、在项目之间移动、激活项目、暂停语音。
- **阅读**：朗读控件、标题、连续朗读。
- **控件和文本**：滚动列表、滑块、操作、输入。
- **导航**：返回、主屏幕和通知、SandFly 菜单、实用命令。
- **练习**：手势练习。

每节课先给出一条指示，待你用自己的手势完成后再给出下一条。指示是课程名称之后的第一个项目。SandFly 朗读每条指示，其他音频播放时亦然；25 秒内无手势或触摸时，重复指示，最多三次。指示中提到的手势，是手势设置中分配给各操作的手势。如某操作未分配手势，该步骤会说明，**跳过步骤**可跳过该步骤继续。

一节课完成后，SandFly 朗读开始下一课的手势，并将焦点移至**下一课**，其后为课程名称。最后一课有**完成教程**。

课程中，本会离开教程的手势（如返回、主屏幕、最近使用的应用和通知）不会离开教程。SandFly 朗读该手势原本的作用。关闭语音和暂停 SandFly 亦然。返回键仍可关闭键盘和菜单。选择其他课程或离开教程，使用**目录**：目录列出全部课程，标明已完成课程，并可打开任意一节。**目录**中的**关闭教程**关闭教程。

教程仅在 SandFly 首次启动时自行打开。再次打开时，从上次所在的课程开始；该课已完成时，从下一课开始。

在**手势练习**中，每个手势朗读其名称和所分配的命令，不运行该命令。移到下一个项目、移到上一个项目和激活仍有效，以便到达**结束练习**。直接打开本课，使用**帮助和反馈** > **练习手势**，或**手势**屏幕顶部的**练习手势**。

注意：教程仅接收 SandFly 可识别的手势。如**开发者设置**中的**在 SandFly 中处理手势**已关闭，由 Android 识别手势，Android 导航手势可能离开教程。滑块和操作两课需要**朗读控件** > **自动切换朗读控件**，此设置默认开启。

#### 键盘教程 {#getting-started-keyboard-tutorial}

在带实体键盘、无触摸屏的设备上，SandFly 首次开启时打开 **SandFly 键盘教程**。该教程以 15 节课教授按键映射的键盘快捷键，包括**键盘快捷键列表**、网页**浏览模式**和**键盘练习**。设备同时有触摸屏和实体键盘时，**SandFly 教程**打开对话框，其中包含**触摸教程**和**键盘教程**。见 [](#keyboards)。

手表和电视有各自的教程。见 [](#devices)。

#### 新功能页面 {#getting-started-new-features}

包含新功能的更新后，SandFly 在下次启动时打开介绍新功能的页面。再次阅读时，在 SandFly 设置主屏幕顶部选择 **SandFly 中的新功能**。

### 基本手势 {#getting-started-basics}

以下为 SandFly 布局的手势。VoiceOver 布局中，部分手势的分配不同。全部默认手势见 [](#appendix-gestures)。更改手势见 [](#gestures)。

- **触摸浏览**：用一根手指在屏幕上移动，SandFly 朗读手指下方的项目。
- **移到下一项或上一项**：向右滑动或向左滑动。
- **激活项**：在屏幕任意位置双击。双击并长按可触摸并按住该项目。
- **滚动**：双指向上或向下滑动。滑过屏幕上的最后一个项目时，SandFly 也滚动列表。
- **停止语音**：双指单击。再次双指单击可继续。三指双击开关语音。
- **朗读控件**：三指向下滑动，或双指在屏幕上顺时针转动，选择下一个朗读控件，例如**字词**、**标题**或**语速**。三指向上滑动，或双指逆时针旋转，选择上一个朗读控件。然后向下或向上滑动，按所选项目移动，或更改所选设置。见 [](#reading)。
- **SandFly 菜单**：三指单击，先上后右，或先下后右。见 [](#commands)。
- **返回**：先下后左，或双指来回滑动。
- **主屏幕**：先上后左，或从底部边缘上滑。
- **最近用过的应用**：先左后上。
- **通知**：先右后下。
- **屏幕搜索**：先左后下。

SandFly 的朗读方式，以及文本、列表和网页的浏览方法，见 [](#reading) 和 [](#web)。

### 打开 SandFly 设置 {#getting-started-settings}

打开 SandFly 设置，可用以下任一方法：

- 在设备应用列表中打开 **SandFly**。无论 SandFly 是否开启，应用图标打开的都是设置，因此可在开启 SandFly 前更改设置。
- 在 SandFly 菜单中选择 **SandFly 设置**。
- 在 Android 设置中，进入**无障碍** > **SandFly** > **设置**。

设置主屏幕列出各个设置屏幕：语音、详细程度、提示音和振动、音频输出、触摸、手势、键盘快捷键、音量键、命令、朗读控件、SandFly 菜单、自定义菜单、宏、语音指令、导航、输入、盲文、显示、通知、翻译、图片和屏幕描述、AI 服务、SandFly Pro、远程控制、NVDA 远程访问、脚本、自定义标签、位置标记、屏幕网格、快速设置、概览、暂停和关闭、设置配置、备份和恢复、更新和安装、Shizuku 和 root、帮助和反馈、开发者设置。部分屏幕在手表和电视上不显示，在缺少某功能所需硬件的设备上亦不显示。

**Shizuku 和 root** 之后的 **Android 无障碍设置**打开 Android 设置中的**无障碍**。返回可回到 SandFly 设置。

#### 搜索设置 {#getting-started-search}

设置主屏幕顶部的**搜索**框可查找各设置屏幕上的设置和命令。列表滚动时，搜索框保持在原位。

1. 双击**搜索**，输入一个或多个词。
2. 选择一个结果。

输入时，搜索框下方列表显示结果，代替设置屏幕，SandFly 朗读结果数量。键盘上的**搜索**键关闭键盘。清空搜索框可再次显示设置屏幕。

结果的标题或描述包含输入的每个词，词内包含亦算。大小写和重音符号忽略不计。标题匹配程度最高的结果排在前面，顺序为：与输入完全相同的标题、以输入开头的标题、每个词均为完整词的标题、每个词均位于某个词内部的标题，其后为描述中包含这些词的结果。四个或更多字母的词，存在一个拼写错误时亦可找到，例如字母写错、缺字母、多字母或字母顺序颠倒（八个或更多字母的词可有两个错误）；此类结果排在最后。每个结果显示标题，以及通向该结果的屏幕和类别，例如**语音** > **停止语音**。选择设置将打开其所在屏幕并聚焦该设置；选择命令将在**命令**中打开该命令。返回设置主屏幕时，焦点位于所选结果。

**手势**、**键盘快捷键**、**命令**、各手势的命令列表，以及菜单的**添加命令**列表，均有各自的**搜索**框，工作方式相同。在**手势**和**键盘快捷键**中，搜索框按名称或所分配的命令查找手势或快捷键。

### 用户指南 {#getting-started-user-guide}

本指南由 SandFly 设置中的**帮助和反馈** > **用户指南**打开。指南以目录开头，正文链接通向其所指小节。指南以 SandFly 的语言显示；尚未译为该语言的章节以英文显示。

大多数 SandFly 设置屏幕的应用栏中有**帮助**，位于屏幕标题之后。**帮助**打开本指南中介绍该屏幕的小节。小节内通向其他小节的链接打开相应小节，**返回目录**打开整个指南。

### 从 Backtalk Aaron 迁移 {#getting-started-backtalk}

SandFly 取代 Backtalk Aaron，后者不再更新。Backtalk Aaron 的最后版本将 SandFly 作为更新提供，通知或对话框为 **Backtalk Aaron 现已更名为 SandFly**。

1. 在 Backtalk Aaron 中，点击更新通知，或选择**检查更新**，然后选择**安装**。
2. SandFly 安装在 Backtalk Aaron 旁边，Android 无障碍设置随之打开。
3. 开启 SandFly。SandFly 复制 Backtalk Aaron 的设置和自定义标签，Backtalk Aaron 随即自行关闭。
4. 点击通知**复制自 Backtalk Aaron 的设置**，卸载 Backtalk Aaron。

SandFly 接收正式版。如需同时接收开发版，开启**更新和安装** > **开发版**。见 [](#updates-channels)。

本机 AI 模型不予复制，须在 SandFly 中重新下载。见 [](#descriptions)。如曾使用盲文键盘，须为 SandFly 再次开启。见 [](#braille)。

如使用无障碍快捷方式，开启 SandFly 前先授予 SandFly 更改安全设置的权限。此后，SandFly 将无障碍快捷方式和盲文键盘由 Backtalk Aaron 移至自身。在电脑上运行：

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

无此权限时，在 Android 无障碍设置中为 SandFly 重新设置快捷方式。

使用由 Backtalk 导出的设置文件，见 [](#profiles)。
