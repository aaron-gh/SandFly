## 更新、Shizuku 和 root {#updates}

SandFly 从 sandfly.dev 上的 SandFly 构建更新自身；无法访问 sandfly.dev 时，从 GitHub 上的 SandFly 版本更新。更新设置位于设置 > **更新和安装**。

部分功能需要 Android 仅通过 adb（Android 调试桥）授予的权限。SandFly 可通过 Shizuku 获得这些权限；在已 root 的设备上，也可通过 root 获得。root 设置位于设置 > **Shizuku 和 root**。

### 正式版和开发版 {#updates-channels}

SandFly 以两种构建发布：

- 正式版，以版本号命名，如 SandFly 0.6.0。它们位于 [SandFly 版本页面](https://github.com/aaron-gh/SandFly/releases)。
- 开发版，由 SandFly 的每次更改构建。它们比正式版更早获得更改，测试也较少。

每个构建都有构建号，随每次更改递增。设置 > **更新和安装** > **检查更新**显示已安装 SandFly 的版本和构建号，如“版本 0.6.1，构建 1234”。

默认情况下，SandFly 只提供正式版。如需同时获得开发版，开启设置 > **更新和安装** > **开发版**。此后 SandFly 提供较新的构建，无论是开发版还是正式版，并约每小时检查一次更新，而不是每天一次。

### 检查更新 {#updates-check}

1. 前往设置 > **更新和安装**。
2. 选择**检查更新**。

SandFly 显示“正在检查更新”，随后显示以下之一：

- “SandFly 已是最新版本”。
- 对话框 **SandFly 构建** *编号* **可用**，并附新构建的更改。正式版的更改是发行说明；开发版的更改是已安装构建以来的更改。选择**安装**进行安装，或选择**取消**。
- “无法检查更新”，即 sandfly.dev 和 GitHub 都无法访问。稍后再试。

新开发版正在发布期间，检查会等待它并重试，最多一分钟。

### 自动检查更新 {#updates-automatic}

设置 > **更新和安装** > **自动检查更新**默认开启。SandFly 开启期间，它在启动后 30 秒检查新构建，此后每天检查一次；开启**开发版**时每小时检查一次。有新构建时，SandFly 显示通知 **SandFly 有可用更新**，并附更改。每个构建只宣布一次。

此通知需要 SandFly 显示通知的权限。如果 SandFly 的通知关闭，构建在通知开启时宣布。

关闭**自动检查更新**后，只通过**检查更新**检查。

### 自动安装更新 {#updates-auto-install}

设置 > **更新和安装** > **自动安装更新**下载并安装新构建，不显示 **SandFly 有可用更新**通知。它默认关闭。SandFly 开启期间，设备充电、空闲、屏幕关闭且位于不限流量的网络（如 Wi-Fi）上时，它最多每小时检查一次新构建，并在屏幕保持关闭期间安装。**开发版**的适用方式与其他检查相同。

构建只有在 Android 无需安装提示即可安装时，才以此方式安装：在 Android 12 及更高版本上，SandFly 已安装过自身的一次更新之后；或 Shizuku 运行时。否则 SandFly 显示 **SandFly 有可用更新**通知，与自动检查后相同。

### 安装更新 {#updates-install}

1. 点击 **SandFly 有可用更新**通知，或在**检查更新**的对话框中选择**安装**。
2. 首次安装时，Android 打开允许 SandFly 安装应用的设置，SandFly 显示“允许 SandFly 安装应用，然后再次尝试更新”。开启该设置，返回，并重复第 1 步。
3. SandFly 显示“正在下载更新”，并在通知中显示下载进度：百分比，几秒后还有剩余时间，如“40%，还剩 1 分钟 20 秒”。
4. 下载完成后，Android 安装提示打开。选择**更新**或**安装**。在 Android 12 及更高版本上，SandFly 安装过自身的一次更新后，后续更新无需提示即可安装。

Shizuku 运行并允许 SandFly 时，SandFly 通过 Shizuku 安装更新，无需第 2 步和第 4 步。在 Android 拒绝安装或更新未验证开发者应用的情况下，此方式也有效。通过 Shizuku 安装失败时，SandFly 按上述方式安装。

SandFly 以新构建重启，设置保持不变。如果安装提示未打开（如下载期间屏幕关闭），点击通知 **SandFly 更新已下载**。此通知在 10 分钟后消失。

SandFly 从 dl.sandfly.dev 下载适用于设备处理器的 APK，并用 sandfly.dev 列出的 SHA-256 校验和核对；不匹配的下载会被删除。sandfly.dev 没有适用于该设备的 APK 时，SandFly 从 GitHub 下载可在每台设备上运行的 APK。SandFly 只安装以 SandFly 密钥签名的 SandFly 构建。如果下载的是其他内容，SandFly 显示“下载的不是此应用的构建，因此未安装”。连接中断时，SandFly 最多重试五次，并从停止处继续下载。下载仍失败时，SandFly 显示“无法下载更新”。SandFly 重启前再次安装同一构建，会继续下载。

你自行构建的 SandFly 以其他密钥签名。Android 不会在其上安装 SandFly 正式版，反之亦然。安装另一个之前，先卸载其中一个。

手表见 [](#devices-watch-updates)。

### 显示为从 Google Play 安装 {#updates-play-installer}

部分应用（如部分银行应用）会关闭 Android 记录为从 Google Play 以外位置安装的无障碍服务。设置 > **更新和安装** > **显示为从 Google Play 安装**使 Android 将 Google Play 记录为 SandFly 的安装来源，使这类应用保持 SandFly 开启。此设置默认关闭，需要 Shizuku 或 root。Android 将 Google Play 记录为安装来源时，此设置为开启状态，如从 [sandfly.dev/install](https://sandfly.dev/install) 安装并选择了**显示为从 Google Play 安装**之后。

开启此设置时，SandFly 通过 Shizuku 再次安装自身的 APK，并将 Google Play 指定为安装来源。安装期间 SandFly 重启，语音短暂停止。应用及其设置保持不变。改变的只是告知其他应用的安装来源信息。应用仍可能以其他方式发现 SandFly 不是从 Google Play 安装的。

此设置开启期间：

- SandFly 通过 Shizuku 安装更新，使 Google Play 保持为记录的安装来源。如果失败，SandFly 用 Android 安装提示安装更新。
- 如果其他内容记录了其他安装来源（如 Shizuku 未运行时安装的更新），下次 Shizuku 允许 SandFly 时，SandFly 再次记录 Google Play。在此之前，该设置显示“已开启，但 Google Play 尚未记录为安装来源。Shizuku 可用时 SandFly 会设置它。”
- 部分手机上，即使 SandFly 通过 Shizuku 再次安装自身，Android 仍记录其他安装来源。此时该设置显示“已开启，但 SandFly 通过 Shizuku 重新安装自身时，Android 未将 Google Play 记录为安装来源。”SandFly 在下一个构建时再次尝试。

关闭此设置会恢复 SandFly 之前的安装来源记录。

没有 Shizuku 时，此设置不能更改安装来源。其**复制命令**操作复制一条 adb 命令，可在电脑上于含 `sandfly.apk` 的文件夹中完成同一操作：

```
adb install -r -i com.android.vending sandfly.apk
```

如需将安装来源恢复为普通安装记录，运行 `adb install -r sandfly.apk`。

### Shizuku {#updates-shizuku}

[Shizuku](https://shizuku.rikka.app) 是一个以 adb 权限为其他应用运行命令的应用。Shizuku 运行并允许 SandFly 时，SandFly 为自身授予 Android 仅通过 adb 给予的权限，并运行只有 adb 能运行的命令。SandFly 需要 Shizuku 11 版或更高版本。在部分联发科和传音手机上，Shizuku 13.6.0 无法启动 SandFly 的服务，SandFly 此时说“Shizuku couldn't start SandFly's service”（Shizuku 无法启动 SandFly 的服务）；Shizuku 13.5.4 在这些手机上可用。

#### 设置 Shizuku {#updates-shizuku-setup}

1. 按 Shizuku 应用的说明安装并启动 Shizuku。Android 11 及更高版本上，Shizuku 可通过无线调试启动，无需电脑。已 root 的设备上，Shizuku 也可通过 root 启动。
2. 如果 SandFly 关闭，开启它。
3. SandFly 开启期间 Shizuku 运行时，Shizuku 显示允许 SandFly 的对话框。选择允许。

SandFly 只自行请求一次 Shizuku 访问。此后，开启需要 Shizuku 的功能时，Shizuku 对话框打开。如果你选择拒绝 SandFly 且不再询问，在 Shizuku 应用中允许 SandFly。

通过无线调试或 adb 启动的 Shizuku 在设备重启时停止。在 Shizuku 应用中再次启动它。

#### 使用 Shizuku 或 root 的功能 {#updates-shizuku-features}

没有 Shizuku 或 root 时，以下功能不可用或只能有限工作，如其章节所述：

- 设置 > **触摸** > **修复触摸浏览卡住的问题**默认开启。它需要 DUMP 权限，以便在 Android 留下未抬起的触摸时修复触摸浏览。没有此权限时，SandFly 只朗读触摸浏览可能卡住。见 [](#touch)。
- 设置 > **音频输出** > **离开耳边时用扬声器**需要管理通话的权限。需要 Android 12 或更高版本。见 [](#sound)。
- 设置 > **音频输出** > **通话后重置无障碍音频**只能通过 Shizuku 或 root 工作。需要 Android 13 或更高版本。见 [](#sound)。
- 设置 > **音量键** > **屏幕关闭时的音量键快捷键**只能通过 Shizuku 工作，不能通过 root。见 [](#buttons)。
- 设置 > **概览** > **使用 SandFly 概览**通过 Shizuku 或 root 读取系统的最近应用并关闭应用。没有它们时，SandFly 概览、**上一个应用**和**下一个应用**使用 SandFly 启动以来转到前台的应用。Alt+Tab 和在分屏中打开应用也需要 Shizuku 或 root。见 [](#display)。
- SandFly 快速设置面板的开关，如 Wi-Fi、蓝牙、移动数据和飞行模式，以及其亮度、自动旋转、夜灯、额外调暗、颜色和显示大小控件。没有 Shizuku 或 root 时，部分开关改为打开系统设置。见 [](#display)。
- 剪贴板历史记录只有通过 Shizuku 或 root，并开启历史记录**设置**中的**添加在其他应用中复制的内容**时，才添加在其他应用中复制的文本。见 [](#typing)。
- 你浏览 Gboard 按键时，Gboard 只有通过 Shizuku 或 root 才播放自身的按键反馈，如**按键振动**。见 [](#typing)。
- 运行其他无障碍服务的无障碍快捷方式的命令。不使用无障碍按钮的无障碍服务（例如 TalkBack），在 SandFly 获得更改安全设置的权限后，无需 Shizuku 即可开启和关闭。见 [](#commands)。
- **应用磁贴**和**系统磁贴**命令，以及快速设置面板设置中的**添加系统磁贴**。没有 Shizuku 或 root 时，磁贴只有位于系统快捷设置中才有效，**添加系统磁贴**查看系统快捷设置以查找磁贴。见 [](#commands-categories) 和 [](#display-quick-settings)。
- 应用运行时添加的应用快捷方式，以及只有主屏幕应用可打开的快捷方式，只有通过 Shizuku 或 root 才列出。见 [](#gestures-app-shortcuts)。
- 按键或在没有文本框处输入文本的脚本和宏，以及更改上述快速设置控件的宏步骤。见 [](#scripts) 和 [](#macros)。
- 设置 > **通知** > **显示敏感通知内容**。需要 Android 15 或更高版本。见 [](#notifications-sensitive)。
- 设置 > **输入** > **未连接耳机时朗读密码按键**需要更改安全设置的权限。见 [](#typing-password-keys)。
- **重启手机**和**关闭手机**命令。没有 Shizuku 或 root 时，它们打开电源菜单。见 [](#commands-categories)。
- SandFly Pro 远程控制的触摸模式，只有被控手机上有 Shizuku 或 root 时，才将触摸发送到被控手机屏幕，并传送其全部音频和麦克风。见 [](#pro-remote)。
- SandFly Pro 智能体只有通过 Shizuku，才能在没有文本框的应用中输入，并按返回、主屏幕和 Enter 以外的按键。见 [](#pro-agent-limits)。
- 设置 > **更新和安装** > **显示为从 Google Play 安装**。见 [](#updates-play-installer)。
- 设置 > **开发者设置** > **使用 ART 配置文件编译**。见 [](#help-developer)。

SandFly 在 Shizuku 或 root 已允许时启动，会为自身授予你已开启的功能所需的权限。

#### 用 adb 授予权限 {#updates-adb}

没有 Shizuku 时，需要 adb 权限的设置在其说明中显示 adb 命令，其**复制命令**操作将命令复制到剪贴板。在装有 adb 的电脑上运行该命令，设备须已连接并开启 USB 调试或无线调试，然后返回该设置。

命令如下：

- **修复触摸浏览卡住的问题**：

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.DUMP
  ```

- **离开耳边时用扬声器**：

  ```
  adb shell appops set io.github.aaron_gh.sandfly MANAGE_ONGOING_CALLS allow
  ```

- **显示敏感通知内容**：

  ```
  adb shell appops set io.github.aaron_gh.sandfly RECEIVE_SENSITIVE_NOTIFICATIONS allow
  ```

- **未连接耳机时朗读密码按键**、移动 Backtalk Aaron 的无障碍快捷方式（见 [](#getting-started-backtalk)），以及无需 Shizuku 开启和关闭无障碍服务：

  ```
  adb shell pm grant io.github.aaron_gh.sandfly android.permission.WRITE_SECURE_SETTINGS
  ```

**通话后重置无障碍音频**没有 adb 可授予的权限。没有 Shizuku 时，该设置显示一条 adb 命令，用于一次性重置无障碍音频输出，适用于通话后语音在听筒播放时。该命令指明已安装的 APK，因此 SandFly 更新后须再次复制它。

### 用 root 代替 Shizuku {#updates-root}

已 root 的设备上，SandFly 可用 root 代替 Shizuku 运行其命令。开启设置 > **Shizuku 和 root** > **用 root 代替 Shizuku**。此设置默认关闭。

此后 SandFly 通过 `su` 以 shell 用户运行命令，即 adb 和 Shizuku 使用的用户。设备的 root 管理器（如 Magisk 或 KernelSU）显示向 SandFly 授予 root 的对话框。此设置开启期间，需要 Shizuku 的功能使用 root，但**屏幕关闭时的音量键快捷键**除外，它在 root 模式下不显示。`su` 未授予 root 时，概览和分屏朗读“没有 root 权限”。

注意：如果设备上的 `su` 不能以 shell 用户运行命令，SandFly 以 root 运行它们。此时将其他应用的复制内容添加到剪贴板历史记录，以及热点开关，均不能工作。
