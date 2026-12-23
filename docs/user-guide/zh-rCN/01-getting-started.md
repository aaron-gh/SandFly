## 入门 {#getting-started}

SandFly 是 Android 上的屏幕阅读器。它用语音合成朗读屏幕上的内容，播放提示音和振动，并改变触摸手势的工作方式，让你不用看屏幕也能使用设备。SandFly 还能在盲文显示屏上显示屏幕内容，并接受屏幕上盲文键盘或实体键盘的输入。

### 设备和 Android 版本 {#getting-started-devices}

SandFly 可运行在：

- Android 8 或更高版本的手机和平板电脑上。
- Wear OS 手表上。见 [](#devices-watch)。
- Android TV 和 Google TV 上。见 [](#devices-tv)。

有些功能需要更高版本的 Android，有些需要 Shizuku 或 root，它们能给 SandFly 提供 Android 只通过 adb 才授予的权限。介绍这些功能的小节会注明。见 [](#updates-shizuku)。SandFly Pro 是增加 AI 功能的订阅服务。见 [](#pro)。

### 安装 SandFly {#getting-started-install}

SandFly 以 APK 文件形式发布在 [SandFly 发布页面](https://github.com/aaron-gh/SandFly/releases/latest)。`sandfly.apk` 用于手机、平板电脑和电视，`sandfly-wear.apk` 用于手表。

在手机或平板电脑上安装 SandFly：

1. 在手机上用浏览器打开[最新版本](https://github.com/aaron-gh/SandFly/releases/latest)。
2. 下载 `sandfly.apk`。
3. 打开下载的文件。
4. 如果 Android 询问，允许浏览器或文件管理器安装应用，然后返回并再次打开该文件。
5. 选择**安装**。

SandFly 作为独立应用安装，有自己的设置，与设备上的其他屏幕阅读器并存。此后，SandFly 会自行安装更新。见 [](#updates)。

注意：在 Android 13 及更高版本上，Android 可能阻止通过浏览器或文件管理器安装的无障碍服务。如果在无障碍设置中无法开启 SandFly，请在 Android 设置中打开 SandFly 的应用信息，打开**更多**菜单，选择**允许受限设置**。在某些手机上，这些项目的名称可能不同。

#### 从电脑安装 {#getting-started-install-computer}

[sandfly.dev/install](https://sandfly.dev/install) 页面可以通过 USB 线，从电脑上的 Chrome 或 Edge 安装 SandFly，也可以通过 USB OTG 转接头，从另一部 Android 手机上的 Chrome 安装。手机上需要开启**开发者选项**中的 **USB 调试**；该页面列出了步骤。页面上有这些选项：

- **Install SandFly**（安装 SandFly），可选 **Stable release**（正式版）或 **Development build**（开发版）。默认开启。
- **Remove a newer installed version**（移除已安装的较新版本）：从开发版换回正式版时需要。它会删除 SandFly 的设置和已下载的文件；如需保留设置，请先导出。见 [](#profiles-export)。
- **Grant adb permissions**（授予 adb 权限）：授予 Android 只通过 adb 才给的权限，例如更改安全设置。默认开启。见 [](#updates-adb)。
- **Turn on SandFly and turn off other screen readers**（开启 SandFly 并关闭其他屏幕阅读器）。
- **Appear installed from Google Play**（显示为从 Google Play 安装）。见 [](#updates-play-installer)。
- **Volume keys shortcut**（音量键快捷方式）：**Unchanged**（不更改，默认）、**SandFly**，或 **Shortcut Menu**。Shortcut Menu 是一个用来开关屏幕阅读器的菜单，选它会安装 Shortcut Menu。
- 安装完成后 **Turn off USB debugging**（关闭 USB 调试）和 **Turn off Developer options**（关闭开发者选项）。默认开启。

选择 **Connect and install**（连接并安装），然后在手机上允许 USB 调试。

### 开启 SandFly {#getting-started-turn-on}

开启 SandFly 之前，先关闭其他屏幕阅读器。两个屏幕阅读器同时开启时，都会朗读屏幕，也都会处理手势。

1. 打开 Android 的**设置**应用。
2. 进入**无障碍**。在某些手机上，SandFly 在**已安装的应用**或**已下载的应用**等子菜单中。
3. 选择 **SandFly**。
4. 打开开关，然后确认。

SandFly 会说“SandFly on”（SandFly 已开启）。第一次开启时，SandFly 会打开手势布局对话框和教程。见 [](#getting-started-first-start)。

#### 用无障碍快捷方式开关 SandFly {#getting-started-shortcut}

Android 可以用无障碍快捷方式开关 SandFly，例如按住两个音量键几秒钟，或使用无障碍按钮。要设置快捷方式，请在 Android 设置中进入**设置** > **无障碍** > **SandFly**，为 SandFly 开启快捷方式。可用哪些快捷方式，取决于 Android 版本和手机。

### 第一次开启时会发生什么 {#getting-started-first-start}

SandFly 第一次开启时，会依次打开这些屏幕：

1. **选择手势**对话框（在带触摸屏的设备上）。见 [](#getting-started-gesture-layout)。
2. SandFly 教程。见 [](#getting-started-tutorial)。

如果你用过旧版 SandFly，SandFly 打开的不是教程，而是介绍本次更新新功能的页面。见 [](#getting-started-new-features)。

如果已安装 Backtalk Aaron，SandFly 会先复制它的设置和自定义标签。见 [](#getting-started-backtalk)。

#### 选择手势布局 {#getting-started-gesture-layout}

**选择手势**对话框有两个按钮：

- **SandFly 手势**：SandFly 的默认手势。双指滑动会交给应用，由应用滚动。
- **VoiceOver 手势**：与 iPhone 上 VoiceOver 相同的手势。双指滑动运行 SandFly 命令，例如从屏幕顶部开始朗读。

不做选择就关闭对话框，会选用 SandFly 手势。如果你按主屏幕键离开对话框，下次 SandFly 启动时它会再次打开。选择之后打开教程，教程会教所选布局的手势。

以后要更改布局，进入**手势** > **手势布局**。见 [](#gestures)。

#### SandFly 教程 {#getting-started-tutorial}

SandFly 教程用可以在屏幕上练习的课程教基本手势。它在 SandFly 第一次开启时打开。以后要打开它，进入**帮助和反馈** > **SandFly 教程**，或使用**打开教程**命令。

教程有五章共 16 节课：

- **基础知识**：欢迎、触摸浏览、在项之间移动、激活项、暂停语音。
- **阅读**：朗读控件、标题、连续朗读。
- **控件和文本**：滚动列表、滑块、操作、输入。
- **导航**：返回、主屏幕和通知、SandFly 菜单、实用命令。
- **练习**：手势练习。

每节课给出一条指示，等你用自己的手势完成之后，再给出下一条。指示是课程名称之后的第一项。SandFly 会朗读每条指示，即使其他音频正在播放也会朗读；如果 25 秒内没有手势或触摸，它会重复指示，最多重复三次。指示中提到的手势，是你的手势设置中分配给每个操作的手势。如果某个操作没有手势，这一步会说明这一点，**跳过步骤**可以跳过它继续。

一节课完成后，SandFly 会说出开始下一课的手势，并把焦点移到**下一课**，后面跟着课程名称。最后一课有**完成教程**。

在课程中，本会离开教程的手势——例如返回、主屏幕、最近使用的应用和通知——不会离开教程。SandFly 会说出该手势原本会做什么。关闭语音和暂停 SandFly 也是如此。返回键仍可关闭键盘和菜单。要选择其他课程或离开教程，使用**目录**：它列出所有课程，说明哪些已完成，并可打开任意一节。**目录**中的**关闭教程**会关闭教程。

教程只在 SandFly 第一次启动时自行打开。再次打开时，它从你上次所在的课程开始；如果那节课已完成，就从下一课开始。

在**手势练习**中，每个手势会说出自己的名称和分配给它的命令，而不运行该命令。移到下一项、上一项和激活仍然有效，这样你能到达**结束练习**。要直接打开这节课，使用**帮助和反馈** > **练习手势**，或**手势**屏幕顶部的**练习手势**。

注意：教程只接收 SandFly 能识别的手势。如果**开发者设置**中的**在 SandFly 中处理手势**已关闭，Android 会识别手势，Android 的导航手势就可能离开教程。滑块和操作这两节课需要**朗读控件** > **自动切换朗读控件**，它默认开启。

#### 键盘教程 {#getting-started-keyboard-tutorial}

在带实体键盘、没有触摸屏的设备上，SandFly 第一次开启时打开的是 **SandFly 键盘教程**。它用 15 节课教你的键位映射的键盘快捷键，包括**键盘快捷键列表**、网页的**浏览模式**和**键盘练习**。设备同时有触摸屏和实体键盘时，**SandFly 教程**会打开一个对话框，包含**触控教程**和**键盘教程**。见 [](#keyboards)。

手表和电视有各自的教程。见 [](#devices)。

#### 新功能页面 {#getting-started-new-features}

增加了新功能的更新之后，SandFly 下次启动时会打开介绍新功能的页面。要再次阅读，在 SandFly 设置主屏幕顶部选择 **SandFly 中的新功能**。

### 基本手势 {#getting-started-basics}

下面是 SandFly 布局的手势。VoiceOver 布局对其中一些手势的分配不同。全部默认手势见 [](#appendix-gestures)。要更改手势，见 [](#gestures)。

- **触摸浏览**：用一根手指在屏幕上移动。SandFly 朗读你手指下方的项。
- **移到下一项或上一项**：向右滑动或向左滑动。
- **激活项**：在屏幕任意位置双击。双击并按住可触摸并按住该项。
- **滚动**：双指向下或向上滑动。当你滑过屏幕上的最后一项时，SandFly 也会滚动列表。
- **停止语音**：双指单击。再双指单击一次可继续。三指双击可关闭和开启语音。
- **朗读控件**：三指向下滑动，或双指在屏幕上顺时针转动，选择下一个朗读控件，例如**字词**、**标题**或**语速**。三指向上滑动，或双指逆时针转动，选择上一个。然后向下或向上滑动，按所选的项移动，或更改所选的设置。见 [](#reading)。
- **SandFly 菜单**：三指单击，先向上再向右滑动，或先向下再向右滑动。见 [](#commands)。
- **返回**：先向下再向左滑动，或双指来回擦动。
- **主屏幕**：先向上再向左滑动，或从底部边缘向上滑动。
- **最近使用的应用**：先向左再向上滑动。
- **通知**：先向右再向下滑动。
- **屏幕搜索**：先向左再向下滑动。

SandFly 如何朗读、如何浏览文本、列表和网页，见 [](#reading) 和 [](#web)。

### 打开 SandFly 设置 {#getting-started-settings}

要打开 SandFly 设置，用以下任一方法：

- 在设备的应用列表中打开 **SandFly**。无论 SandFly 是否开启，应用图标打开的都是设置，所以你可以在开启 SandFly 之前更改设置。
- 在 SandFly 菜单中选择 **SandFly 设置**。
- 在 Android 设置中，进入**无障碍** > **SandFly** > **设置**。

设置主屏幕列出各个设置屏幕：语音、详细程度、提示音和振动、音频输出、触摸、手势、键盘快捷键、音量键、命令、朗读控件、SandFly 菜单、自定义菜单、宏、语音指令、导航、输入、盲文、显示、通知、翻译、图片和屏幕描述、AI 服务、SandFly Pro、远程控制、NVDA Remote、脚本、自定义标签、位置标记、屏幕网格、快速设置、概览、暂停和关闭、设置配置、备份和恢复、更新和安装、Shizuku 和 root、帮助和反馈、开发者设置。有些屏幕在手表和电视上不显示，在缺少某功能所需硬件的设备上也不显示。

**Shizuku 和 root** 后面的 **Android 无障碍设置**，打开 Android 设置中的**无障碍**。返回可回到 SandFly 设置。

#### 搜索设置 {#getting-started-search}

设置主屏幕顶部的**搜索**框可以查找每个设置屏幕上的设置和命令。列表滚动时，它保持在原位。

1. 双击**搜索**，输入一个或多个词。
2. 选择一个结果。

输入时，搜索框下方的列表显示结果，代替设置屏幕，SandFly 会说出找到多少个。键盘上的**搜索**键关闭键盘。清空搜索框可再次看到设置屏幕。

结果的标题或描述中包含你输入的每个词，词内包含也算。大小写和重音符号会被忽略。标题匹配得最好的结果排在前面：你输入的标题、以它开头的标题、每个词都是完整词的标题、每个词都在某个词内部的标题，然后是描述中有这些词的结果。四个或更多字母的词，有一个拼写错误也能找到，例如字母写错、缺字母、多字母或字母顺序颠倒（八个或更多字母的词可有两个错误）；这类结果排在最后。每个结果显示其标题，以及通向它的屏幕和类别，例如**语音** > **停止语音**。选择一个设置，会打开它的屏幕并聚焦该设置。选择一个命令，会在**命令**中打开它。返回设置主屏幕时，焦点在你选择的结果上。

**手势**、**键盘快捷键**、**命令**、某个手势的命令列表，以及菜单的**添加命令**列表，都有自己的**搜索**框，工作方式相同。在**手势**和**键盘快捷键**中，它按名称或按分配的命令查找手势或快捷键。

### 用户指南 {#getting-started-user-guide}

本指南从 SandFly 设置中的**帮助和反馈** > **用户指南**打开。它以目录开头，正文中的链接通向它们所指的小节。指南以 SandFly 的语言显示。尚未翻译成该语言的章节以英文显示。

大多数 SandFly 设置屏幕在应用栏中有**帮助**，位于屏幕标题之后。**帮助**打开本指南中介绍该屏幕的小节。小节中通向其他小节的链接打开那些小节，**返回目录**打开整个指南。

### 从 Backtalk Aaron 迁移 {#getting-started-backtalk}

SandFly 取代 Backtalk Aaron，后者不再更新。Backtalk Aaron 的最后一个版本会把 SandFly 作为更新提供，通知或对话框为 **Backtalk Aaron 现已更名为 SandFly**。

1. 在 Backtalk Aaron 中，点击更新通知，或选择**检查更新**，然后选择**安装**。
2. SandFly 安装在 Backtalk Aaron 旁边，Android 无障碍设置随之打开。
3. 开启 SandFly。SandFly 复制 Backtalk Aaron 的设置和自定义标签，Backtalk Aaron 随即关闭自身。
4. 点击通知**复制自 Backtalk Aaron 的设置**，卸载 Backtalk Aaron。

SandFly 接收正式版。要同时接收开发版，开启**更新和安装** > **开发版**。见 [](#updates-channels)。

本机 AI 模型不会被复制。在 SandFly 中重新下载它们。见 [](#descriptions)。如果你用过盲文键盘，为 SandFly 再次开启它。见 [](#braille)。

如果你使用无障碍快捷方式，在开启 SandFly 之前，先授予 SandFly 更改安全设置的权限。SandFly 随后会把无障碍快捷方式和盲文键盘从 Backtalk Aaron 移到自身。在电脑上运行：

```
adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
```

没有这个权限，就在 Android 无障碍设置中为 SandFly 重新设置快捷方式。

要使用从 Backtalk 导出的设置文件，见 [](#profiles)。
