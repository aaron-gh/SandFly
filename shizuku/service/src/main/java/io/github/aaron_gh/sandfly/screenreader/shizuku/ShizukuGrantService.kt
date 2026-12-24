/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader.shizuku

import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.wifi.WifiManager
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Binder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.InputEvent
import android.view.MotionEvent
import io.github.aaron_gh.sandfly.screenreader.audio.AccessibilityAudioOutput
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyPresses
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executor
import java.util.concurrent.TimeUnit
import java.util.function.Supplier
import kotlin.system.exitProcess

/**
 * Shizuku's user service: it runs in a process of its own as the shell user, as adb would, and
 * runs only the commands in [ShellGrant], for a package name that it checks, and in
 * [ShizukuCommand], with an argument that it checks.
 *
 * Shizuku gives it a [Context] of the package that started it, SandFly or the SandFly add-on,
 * from which it makes one of the shell's, for the calls to Android that have no shell command.
 * Android's own shell commands use hidden APIs in the same kind of process, so they are open to it
 * too.
 */
class ShizukuGrantService(private val context: Context?) : IShizukuGrants.Stub() {

  /** For Shizuku versions that don't give user services a context. */
  constructor() : this(null)

  init {
    restoreVolumeKeys()
  }

  override fun destroy() {
    remote.release()
    exitProcess(0)
  }

  /** A context that names the shell's package, for services that check it against the user ID. */
  @android.annotation.SuppressLint("NewApi")
  private fun shellNamedContext(): Context? {
    val base = context ?: return null
    return object : ContextWrapper(base) {
      override fun getPackageName(): String = SHELL_PACKAGE

      override fun getOpPackageName(): String = SHELL_PACKAGE

      override fun getAttributionSource(): android.content.AttributionSource =
        android.content.AttributionSource.Builder(android.os.Process.myUid())
          .setPackageName(SHELL_PACKAGE)
          .build()
    }
  }

  private val remote = RemoteShell { shellNamedContext() }

  override fun injectMotion(event: MotionEvent?): String? {
    if (event == null) return "No event"
    // Through a touch screen of its own when it can, which touch exploration sees.
    if (remote.touch(event)) return null
    event.source = InputDevice.SOURCE_TOUCHSCREEN
    return inject(event)
  }

  override fun injectKey(event: android.view.KeyEvent?): String? {
    if (event == null) return "No event"
    return inject(event)
  }

  private fun inject(event: InputEvent): String? =
    try {
      val injected =
        inputManager().let { (manager, inject) -> inject.invoke(manager, event, INJECT_ASYNC) }
      if (injected == false) "Not injected" else null
    } catch (e: InvocationTargetException) {
      e.targetException.toString()
    } catch (e: Throwable) {
      e.toString()
    }

  override fun watchVibrations(watcher: IVibrationWatcher?): String? =
    remote.watchVibrations(watcher)

  override fun captureAudio(excludeUid: Int): ParcelFileDescriptor? =
    remote.captureAudio(excludeUid)

  override fun stopAudioCapture() = remote.stopAudioCapture()

  override fun injectMicrophone(pcm: ParcelFileDescriptor?): String? = remote.injectMicrophone(pcm)

  private var screenOffVolumeKeys: ScreenOffVolumeKeyCapture? = null

  @Synchronized
  override fun watchScreenOffVolumeKeys(
    commands: Array<out String?>?,
    timings: LongArray?,
    speechUsage: Int,
    listener: IVolumeKeyCommandListener?,
  ): String? {
    val appContext = context ?: return "Shizuku did not provide an app context"
    if (listener == null || commands?.size != 8 ||
      timings?.size != 4 || timings.any { it !in 1L..5000L }
    ) {
      return "Invalid volume key configuration"
    }
    return try {
      screenOffVolumeKeys?.close()
      screenOffVolumeKeys = null
      fun keys(start: Int) = VolumeKeyPresses.KeyCommands(
        single = commands[start], double = commands[start + 1],
        triple = commands[start + 2], long = commands[start + 3],
      )
      screenOffVolumeKeys = ScreenOffVolumeKeyCapture(
        appContext,
        listener,
        keys(0),
        keys(4),
        VolumeKeyPresses.Timeouts(timings[0], timings[1], timings[2], timings[3]),
        speechUsage,
      ).also { it.start() }
      null
    } catch (failure: Exception) {
      failure.toString()
    }
  }

  @Synchronized
  override fun stopScreenOffVolumeKeys(listener: IVolumeKeyCommandListener?) {
    val capture = screenOffVolumeKeys ?: return
    if (listener != null && capture.isWatching(listener)) {
      capture.close()
      screenOffVolumeKeys = null
    }
  }

  override fun grant(grant: Int, packageName: String?): String? {
    val which = ShellGrant.entries.getOrNull(grant) ?: return "Unknown permission $grant"
    if (packageName == null || !PACKAGE_NAME.matches(packageName)) {
      return "Bad package name $packageName"
    }
    return exec(which.name, which.shellCommand(packageName))
  }

  override fun run(command: Int, argument: String?): String? {
    val which = ShizukuCommand.entries.getOrNull(command) ?: return "Unknown command $command"
    if (which == ShizukuCommand.ACCESSIBILITY_SHORTCUT) {
      return if (argument == null) "No accessibility service" else performAccessibilityShortcut(argument)
    }
    if (which == ShizukuCommand.START_SHORTCUT_ACTIVITY) {
      return if (argument == null) "No accessibility shortcut" else startShortcutActivity(argument)
    }
    if (which == ShizukuCommand.RESET_ACCESSIBILITY_AUDIO) {
      return AccessibilityAudioOutput.reset()
    }
    if (which == ShizukuCommand.HOTSPOT) {
      return when (argument) {
        ShizukuCommand.ON -> setHotspot(true)
        ShizukuCommand.OFF -> setHotspot(false)
        else -> "Bad argument $argument for ${which.name}"
      }
    }
    val shellCommand =
      argument?.let { which.shellCommand(it) } ?: return "Bad argument $argument for ${which.name}"
    return exec(which.name, shellCommand)
  }

  override fun state(command: Int): Int =
    when (ShizukuCommand.entries.getOrNull(command)) {
      ShizukuCommand.HOTSPOT ->
        try {
          val wifi = shellContext()?.getSystemService(WifiManager::class.java)
          when (wifi?.javaClass?.getMethod("isWifiApEnabled")?.invoke(wifi)) {
            true -> 1
            false -> 0
            else -> -1
          }
        } catch (e: Exception) {
          -1
        }
      else -> -1
    }

  /** A context of the shell's package, whose user ID this process has. */
  private fun shellContext(): Context? = context?.createPackageContext(SHELL_PACKAGE, 0)

  /**
   * LauncherApps as the shell, which may use shortcuts as a launcher. Null as root: Android refuses
   * the shell's package from another user ID.
   */
  private fun launcherApps(): LauncherApps? =
    if (runsAsRoot()) null else shellContext()?.getSystemService(LauncherApps::class.java)

  override fun runsAsRoot(): Boolean = android.os.Process.myUid() % PER_USER_RANGE != SHELL_APP_ID

  override fun appShortcuts(): Bundle? {
    val query =
      LauncherApps.ShortcutQuery()
        .setQueryFlags(
          LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
        )
    val shortcuts = launcherApps()?.getShortcuts(query, android.os.Process.myUserHandle()) ?: return null
    return Bundle().apply {
      for (shortcut in shortcuts) {
        val label = shortcut.shortLabel ?: shortcut.longLabel ?: continue
        if (shortcut.isEnabled) putString("${shortcut.`package`}/${shortcut.id}", label.toString())
      }
    }
  }

  override fun appShortcutIntent(packageName: String?, id: String?): PendingIntent? =
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || packageName == null || id == null) null
    else launcherApps()?.getShortcutIntent(packageName, id, null, android.os.Process.myUserHandle())

  private var tethering: Any? = null

  /**
   * A TetheringManager that calls as the shell. Android's own would name SandFly's package, which
   * the tethering service refuses from the shell's user ID, so this one gets a context that names
   * the shell's package.
   */
  private fun tetheringManager(): Any? {
    tethering?.let { return it }
    val base = context ?: return null
    val shell =
      object : ContextWrapper(base) {
        override fun getPackageName(): String = SHELL_PACKAGE

        override fun getOpPackageName(): String = SHELL_PACKAGE
      }
    val binder =
      Class.forName("android.os.ServiceManager")
        .getMethod("getService", String::class.java)
        .invoke(null, TETHERING_SERVICE) as? IBinder ?: return null
    return Class.forName("android.net.TetheringManager")
      .getDeclaredConstructor(Context::class.java, Supplier::class.java)
      .apply { isAccessible = true }
      .newInstance(shell, Supplier { binder })
      .also { tethering = it }
  }

  /**
   * Starts or stops Wi-Fi tethering through TetheringManager, as the system's Hotspot tile does.
   * Returns null if it worked, or what went wrong.
   */
  private fun setHotspot(on: Boolean): String? =
    try {
      val tethering = tetheringManager() ?: return "No tethering service"
      val manager = tethering.javaClass
      if (!on) {
        manager.getMethod("stopTethering", Int::class.javaPrimitiveType).invoke(tethering, TETHERING_WIFI)
        null
      } else {
        val callbackClass = Class.forName("android.net.TetheringManager\$StartTetheringCallback")
        val done = CountDownLatch(1)
        var error: String? = null
        val callback =
          Proxy.newProxyInstance(callbackClass.classLoader, arrayOf(callbackClass)) { proxy, method, args ->
            when (method.name) {
              "onTetheringStarted" -> done.countDown()
              "onTetheringFailed" -> {
                error = "Tethering failed with error ${args?.getOrNull(0)}"
                done.countDown()
              }
              "hashCode" -> return@newProxyInstance System.identityHashCode(proxy)
              "equals" -> return@newProxyInstance proxy === args?.getOrNull(0)
              "toString" -> return@newProxyInstance "StartTetheringCallback"
            }
            null
          }
        manager
          .getMethod("startTethering", Int::class.javaPrimitiveType, Executor::class.java, callbackClass)
          .invoke(tethering, TETHERING_WIFI, Executor { it.run() }, callback)
        if (done.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)) error else "Hotspot timed out"
      }
    } catch (e: InvocationTargetException) {
      e.targetException.toString()
    } catch (e: Exception) {
      e.toString()
    }

  /** IActivityTaskManager, which runs the system's tasks: hidden, so called by reflection. */
  private var taskManagerCache: Any? = null

  private fun taskManager(): Any {
    taskManagerCache?.let { return it }
    val binder =
      Class.forName("android.os.ServiceManager")
        .getMethod("getService", String::class.java)
        .invoke(null, ACTIVITY_TASK_SERVICE) as? IBinder ?: error("No activity task service")
    return (Class.forName("android.app.IActivityTaskManager\$Stub")
      .getMethod("asInterface", IBinder::class.java)
      .invoke(null, binder) ?: error("No activity task manager"))
      .also { taskManagerCache = it }
  }

  override fun recentTasks(max: Int): Bundle? =
    try {
      val manager = taskManager()
      // The tasks of the caller's user and its profiles, as the launcher's overview shows them.
      val userId = Binder.getCallingUid() / PER_USER_RANGE
      val slice =
        manager.javaClass
          .getMethod(
            "getRecentTasks",
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
          )
          .invoke(manager, max.coerceIn(1, MAX_TASKS), RECENT_IGNORE_UNAVAILABLE, userId)
      val tasks =
        (slice?.javaClass?.getMethod("getList")?.invoke(slice) as? List<*>).orEmpty()
          .filterIsInstance<ActivityManager.RecentTaskInfo>()
      val packageManager = shellContext()?.packageManager
      val labels = HashMap<String, String>()
      fun appLabel(packageName: String): String =
        labels.getOrPut(packageName) {
          try {
            packageManager?.let { pm ->
              pm.getApplicationInfo(packageName, PackageManager.MATCH_UNINSTALLED_PACKAGES)
                .loadLabel(pm)
                .toString()
            } ?: packageName
          } catch (e: Exception) {
            packageName
          }
        }
      val ids = IntArray(tasks.size)
      val users = IntArray(tasks.size)
      val packages = arrayOfNulls<String>(tasks.size)
      val bases = arrayOfNulls<String>(tasks.size)
      val tops = arrayOfNulls<String>(tasks.size)
      val appLabels = arrayOfNulls<String>(tasks.size)
      val titles = arrayOfNulls<String>(tasks.size)
      val activityLabels = arrayOfNulls<String>(tasks.size)
      tasks.forEachIndexed { index, task ->
        // Annotated non-null, but read from a parcel that can hold null.
        val baseIntent: Intent? = task.baseIntent
        val base = task.baseActivity ?: baseIntent?.component ?: task.origActivity
        val packageName = base?.packageName ?: baseIntent?.`package` ?: ""
        ids[index] =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) task.taskId
          else @Suppress("DEPRECATION") task.persistentId
        users[index] = hiddenInt(task, "userId", userId)
        packages[index] = packageName
        bases[index] = base?.flattenToString() ?: ""
        tops[index] = task.topActivity?.flattenToString() ?: ""
        appLabels[index] = if (packageName.isEmpty()) "" else appLabel(packageName)
        titles[index] = task.taskDescription?.label?.take(MAX_TITLE_LENGTH) ?: ""
        activityLabels[index] =
          (task.topActivity ?: base)?.let { activity ->
            try {
              packageManager?.let { pm -> pm.getActivityInfo(activity, 0).loadLabel(pm).toString() }
            } catch (e: Exception) {
              null
            }
          } ?: ""
      }
      Bundle().apply {
        putIntArray(RecentTaskKeys.IDS, ids)
        putIntArray(RecentTaskKeys.USERS, users)
        putStringArray(RecentTaskKeys.PACKAGES, packages)
        putStringArray(RecentTaskKeys.BASE_ACTIVITIES, bases)
        putStringArray(RecentTaskKeys.TOP_ACTIVITIES, tops)
        putStringArray(RecentTaskKeys.APP_LABELS, appLabels)
        putStringArray(RecentTaskKeys.TITLES, titles)
        putStringArray(RecentTaskKeys.ACTIVITY_LABELS, activityLabels)
      }
    } catch (e: Throwable) {
      null
    }

  override fun openTask(taskId: Int): String? =
    try {
      val manager = taskManager()
      val result =
        manager.javaClass
          .getMethod("startActivityFromRecents", Int::class.javaPrimitiveType, Bundle::class.java)
          .invoke(manager, taskId, null) as? Int
      // ActivityManager's START_ codes: errors are negative, and 100 and up mean nothing started,
      // such as START_ABORTED when a task without activities replays its first intent as its app
      // and Android blocks that as a background start.
      if (result != null && (result < 0 || result >= START_SWITCHES_CANCELED)) {
        "Start from recents failed with $result"
      } else {
        null
      }
    } catch (e: InvocationTargetException) {
      e.targetException.toString()
    } catch (e: Throwable) {
      e.toString()
    }

  override fun closeTask(taskId: Int): String? =
    try {
      val manager = taskManager()
      val removed =
        manager.javaClass
          .getMethod("removeTask", Int::class.javaPrimitiveType)
          .invoke(manager, taskId) as? Boolean
      if (removed == false) "No task $taskId" else null
    } catch (e: InvocationTargetException) {
      e.targetException.toString()
    } catch (e: Throwable) {
      e.toString()
    }

  /**
   * Has SystemUI's window manager shell put the task in split screen, in the bottom or right half,
   * beside the task in front, which takes the other half.
   */
  override fun splitTask(taskId: Int): String? =
    wmShellSplit("moveToSideStage", taskId.toString(), SPLIT_POSITION_BOTTOM_OR_RIGHT.toString())

  override fun exitSplit(taskId: Int): String? = wmShellSplit("exitSplitScreen", taskId.toString())

  private fun wmShellSplit(vararg arguments: String): String? {
    val result =
      shell(listOf("dumpsys", "activity", "service", SYSTEM_UI_SERVICE, "WMShell", "splitscreen") + arguments, null)
    // The shell prints its help when it doesn't know a command or its arguments.
    return when {
      result.first != 0 -> result.second.ifEmpty { "Split screen failed" }
      result.second.contains("Error", ignoreCase = true) ||
        result.second.contains("help", ignoreCase = true) -> result.second
      else -> null
    }
  }

  override fun injectHover(
    action: Int,
    downTime: Long,
    x: Float,
    y: Float,
    waitForFinish: Boolean,
  ): String? {
    if (
      action != MotionEvent.ACTION_HOVER_ENTER &&
        action != MotionEvent.ACTION_HOVER_MOVE &&
        action != MotionEvent.ACTION_HOVER_EXIT
    ) {
      return "Not a hover action: $action"
    }
    val properties =
      MotionEvent.PointerProperties().apply {
        id = 0
        toolType = MotionEvent.TOOL_TYPE_FINGER
      }
    val coords =
      MotionEvent.PointerCoords().apply {
        this.x = x
        this.y = y
      }
    // No device: an event of the touch screen's own would start a new stream of its events in the
    // accessibility input filter, which would end the touch in progress.
    val event =
      MotionEvent.obtain(
        downTime,
        SystemClock.uptimeMillis(),
        action,
        1,
        arrayOf(properties),
        arrayOf(coords),
        0,
        0,
        1f,
        1f,
        NO_DEVICE,
        0,
        InputDevice.SOURCE_TOUCHSCREEN,
        0,
      )
    return try {
      val mode = if (waitForFinish) INJECT_WAIT_FOR_FINISH else INJECT_ASYNC
      val injected = inputManager().let { (manager, inject) -> inject.invoke(manager, event, mode) }
      if (injected == false) "Not injected" else null
    } catch (e: InvocationTargetException) {
      e.targetException.toString()
    } catch (e: Throwable) {
      e.toString()
    } finally {
      event.recycle()
    }
  }

  private var inputManager: Pair<Any, Method>? = null

  /** InputManagerGlobal, or InputManager before Android 14, and its injectInputEvent. */
  private fun inputManager(): Pair<Any, Method> =
    inputManager
      ?: run {
        val type =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Class.forName("android.hardware.input.InputManagerGlobal")
          } else {
            InputManager::class.java
          }
        val manager = type.getMethod("getInstance").invoke(null)!!
        val inject =
          type.getMethod("injectInputEvent", InputEvent::class.java, Int::class.javaPrimitiveType)
        (manager to inject).also { inputManager = it }
      }

  private fun hiddenInt(target: Any, field: String, default: Int): Int =
    try {
      target.javaClass.getField(field).getInt(target)
    } catch (e: Exception) {
      default
    }

  private var clipboard: ClipboardManager? = null
  private var clipListener: ClipboardManager.OnPrimaryClipChangedListener? = null
  @Volatile private var clipWatcher: IClipboardWatcher? = null
  // Whether the shell has been shown a clip, which tells that Android doesn't refuse it every clip.
  @Volatile private var shownClip = false

  override fun watchClipboard(watcher: IClipboardWatcher?) {
    // Only the shell user owns the shell's package. Under any other user ID, root under Shizuku or
    // su, the clipboard service refuses the read and clears the clipboard.
    if (watcher != null && android.os.Process.myUid() % PER_USER_RANGE != SHELL_APP_ID) return
    synchronized(this) {
      clipWatcher = watcher
      val manager = shellClipboard() ?: return
      val listener = clipListener
      if (watcher != null && listener == null) {
        val added = ClipboardManager.OnPrimaryClipChangedListener { onClipChanged() }
        manager.addPrimaryClipChangedListener(added)
        clipListener = added
      } else if (watcher == null && listener != null) {
        manager.removePrimaryClipChangedListener(listener)
        clipListener = null
      }
    }
  }

  /**
   * Tells the watcher what the clipboard holds. Anything thrown is caught, errors such as too
   * little memory for a long clip too: uncaught on this thread, it would end the service, and every
   * Shizuku feature with it.
   */
  private fun onClipChanged() {
    val watcher = clipWatcher ?: return
    try {
      tellClip(watcher)
    } catch (e: Throwable) {
      runCatching {
        // SandFly would go on taking the clip before for what the clipboard holds: tell it that
        // this isn't known, unless it has stopped.
        if (watcher.asBinder().isBinderAlive) watcher.onClipUnread(false) else watchClipboard(null)
      }
    }
  }

  /**
   * Tells the watcher the new clip's text, for the clipboard history, and then what the clipboard
   * holds, or that it isn't known. The shell may read the clipboard in the background.
   */
  private fun tellClip(watcher: IClipboardWatcher) {
    val unlockedBefore = isUnlocked()
    // The description says what was copied without reading it, which would show Android's
    // "pasted from your clipboard" message: passwords and pictures aren't read at all.
    val description = clipboard?.primaryClipDescription
    if (description == null) {
      // Android gives no description for an empty clipboard, and when it refuses the shell: on a
      // locked device or without the app-op. A phone maker's limit is taken to refuse the shell
      // every clip, which shownClip rules out, and might not cover hasPrimaryClip, which is asked
      // too. Unlocked before and after, the device was unlocked for the read too.
      val empty =
        shownClip &&
          unlockedBefore &&
          isUnlocked() &&
          shellMayRead() &&
          clipboard?.hasPrimaryClip() == false
      if (empty) watcher.onClipCleared() else watcher.onClipUnread(false)
      return
    }
    shownClip = true
    if (
      description.extras?.getBoolean(EXTRA_IS_SENSITIVE) == true ||
        !description.hasMimeType("text/*")
    ) {
      watcher.onClipUnread(description.extras?.getBoolean(EXTRA_UNRECORDED) == true)
      return
    }
    val clip = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
    // The marks of the clip read, which may have replaced the one described meanwhile.
    val extras = clip?.description?.extras
    val unrecorded = extras?.getBoolean(EXTRA_UNRECORDED) == true
    if (clip == null || extras?.getBoolean(EXTRA_IS_SENSITIVE) == true) {
      watcher.onClipUnread(unrecorded)
      return
    }
    // Read, so the watcher learns of it even without text, to leave Android's message unsaid.
    val item = clip.getItemAt(0)
    val text = item.text?.toString()
    val html = item.htmlText
    val cut = text?.take(MAX_CLIP_LENGTH)
    // A clip SandFly put back for a script stays out of the history.
    if (!unrecorded) watcher.onClipText(cut?.takeUnless { it.isBlank() })
    if (unrecorded && text.isNullOrEmpty() && html == null && clip.itemCount == 1) {
      // An empty text SandFly put, as it empties the clipboard that way before Android 9.
      watcher.onClipCleared()
    } else {
      // HTML cut short would be broken, and the text alone can still be put back, unless the clip
      // has more than the text: more items, a link to content, an intent or an intent sender.
      watcher.onClip(
        cut,
        html?.takeIf { it.length <= MAX_CLIP_LENGTH },
        (text?.length ?: 0) <= MAX_CLIP_LENGTH &&
          clip.itemCount == 1 &&
          item.uri == null &&
          item.intent == null &&
          (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM ||
            item.intentSender == null),
        unrecorded,
      )
    }
  }

  /** Whether the shell's read_clipboard app-op lets it read the clipboard. */
  private fun shellMayRead(): Boolean {
    val appOps = context?.getSystemService(AppOpsManager::class.java)
    val uid = android.os.Process.myUid()
    return appOps?.checkOpNoThrow(OP_READ_CLIPBOARD, uid, SHELL_PACKAGE) ==
      AppOpsManager.MODE_ALLOWED
  }

  /** False when it can't be told, so that the clip is still read then. */
  private fun isUnlocked(): Boolean =
    try {
      context?.getSystemService(KeyguardManager::class.java)?.isDeviceLocked == false
    } catch (e: RuntimeException) {
      false
    }

  /**
   * A ClipboardManager that calls as the shell, which may read the clipboard in the background.
   * Android's own would name SandFly's package, which the clipboard service refuses from the
   * shell's user ID. Its listeners run on a thread of their own.
   */
  private fun shellClipboard(): ClipboardManager? {
    clipboard?.let { return it }
    val base = context ?: return null
    val shell =
      object : ContextWrapper(base) {
        override fun getPackageName(): String = SHELL_PACKAGE
        override fun getOpPackageName(): String = SHELL_PACKAGE
      }
    return try {
      val thread = HandlerThread("clipboard").apply { start() }
      ClipboardManager::class.java
        .getDeclaredConstructor(Context::class.java, Handler::class.java)
        .apply { isAccessible = true }
        .newInstance(shell, Handler(thread.looper))
        .also { clipboard = it }
    } catch (e: Exception) {
      null
    }
  }

  override fun install(
    apks: Array<ParcelFileDescriptor>?,
    sizes: LongArray?,
    packageName: String?,
    installer: String?,
  ): String? {
    if (apks == null || sizes == null || apks.size != sizes.size || apks.isEmpty()) {
      return "No APKs to install"
    }
    if (packageName == null || !PACKAGE_NAME.matches(packageName)) {
      return "Bad package name $packageName"
    }
    if (installer == null || !PACKAGE_NAME.matches(installer)) {
      return "Bad installer $installer"
    }
    // No -p (inherit from the installed package): the caller gives the complete APKs, and
    // inheriting fails a version upgrade because the inherited files are the old version's.
    // Only for SandFly's own user: pm installs for every user by default, which would add SandFly
    // to a work profile, private space and other users.
    val user = (Binder.getCallingUid() / PER_USER_RANGE).toString()
    val create = shell(listOf("pm", "install-create", "-r", "--user", user, "-i", installer), null)
    val session =
      SESSION_ID.find(create.second)?.groupValues?.get(1)
        ?: return "No install session: ${create.second}"
    try {
      apks.forEachIndexed { index, apk ->
        ParcelFileDescriptor.AutoCloseInputStream(apk).use { input ->
          val write =
            shell(
              listOf("pm", "install-write", "-S", sizes[index].toString(), session, "apk$index", "-"),
              input,
            )
          if (write.first != 0) {
            shell(listOf("pm", "install-abandon", session), null)
            return "Writing apk$index failed: ${write.second}"
          }
        }
      }
      val commit = shell(listOf("pm", "install-commit", session), null)
      return if (commit.first == 0) null else commit.second.ifEmpty { "Install failed" }
    } catch (e: Exception) {
      shell(listOf("pm", "install-abandon", session), null)
      return e.toString()
    }
  }

  /**
   * Runs the accessibility shortcut of the service in [argument], as Android's own shortcuts do: it
   * turns the service on or off, or opens one that asks for the accessibility button, first turning
   * it on if it's off.
   *
   * Turning a service on or off is a change to the enabled services. Opening one is only possible
   * through a shortcut that has the service, since Android tells only those services that their
   * button was pressed; see [runAsShortcut].
   */
  private fun performAccessibilityShortcut(argument: String): String? {
    restoreVolumeKeys()
    val button = argument.endsWith(ShizukuCommand.BUTTON)
    val target = argument.removeSuffix(ShizukuCommand.BUTTON)
    val component = ComponentName.unflattenFromString(target)
    if (!ShizukuCommand.isComponent(target) || component == null) {
      return "Bad accessibility service $target"
    }
    if (!button) {
      return setServiceEnabled(component, !enabledServices().contains(component))
    }
    return runAsShortcut(component, service = true)
  }

  /**
   * Starts the accessibility shortcut activity in [argument] as Android's own shortcuts do. Some,
   * such as Samsung's, need a permission that only Android's shortcuts have, so the activity is
   * started with `am start` only where Android has no shortcut call.
   */
  private fun startShortcutActivity(argument: String): String? {
    restoreVolumeKeys()
    val component = ComponentName.unflattenFromString(argument)
    if (!ShizukuCommand.isComponent(argument) || component == null) {
      return "Bad accessibility shortcut $argument"
    }
    val error = runAsShortcut(component, service = false)
    if (error != NO_SHORTCUT_CALL) return error
    val command = ShizukuCommand.START_SHORTCUT_ACTIVITY.shellCommand(argument) ?: return error
    return exec(ShizukuCommand.START_SHORTCUT_ACTIVITY.name, command)
  }

  /**
   * Runs [component], an accessibility service or a shortcut activity, through one of Android's
   * accessibility shortcuts. A [service] that is off is turned on first.
   *
   * Some Android versions, such as Samsung's, ignore the target named in the call and show a
   * chooser when a shortcut has more than one target, so only a shortcut with [component] as its
   * one target is used. One of the user's shortcuts is used if it is one; otherwise the volume keys
   * shortcut is set to [component] alone for the moment it takes, and set back as it was.
   */
  private fun runAsShortcut(component: ComponentName, service: Boolean): String? {
    val target = component.flattenToString()
    val manager =
      try {
        val binder =
          Class.forName("android.os.ServiceManager")
            .getMethod("getService", String::class.java)
            .invoke(null, "accessibility")
        Class.forName("android.view.accessibility.IAccessibilityManager\$Stub")
          .getMethod("asInterface", IBinder::class.java)
          .invoke(null, binder)
      } catch (e: ReflectiveOperationException) {
        return e.toString()
      } ?: return "No accessibility manager"
    val userId = android.os.Process.myUid() / PER_USER_RANGE
    val methods = manager.javaClass.methods
    // Android 15 and later name the display and the kind of shortcut.
    val performNew = methods.firstOrNull { it.name == "performAccessibilityShortcut" && it.parameterCount == 3 }
    val performOld = methods.firstOrNull { it.name == "performAccessibilityShortcut" && it.parameterCount == 1 }
    if (performNew == null && performOld == null) return NO_SHORTCUT_CALL
    // Before Android 15, a shortcut can be run only as the volume keys shortcut.
    val kinds =
      if (performNew != null) listOf(HARDWARE_SHORTCUT, SOFTWARE_SHORTCUT, GESTURE_SHORTCUT)
      else listOf(OLD_KEY_SHORTCUT)
    val volumeKeys = kinds.first()
    fun perform(kind: Int) {
      if (performNew != null) performNew.invoke(manager, 0, kind, target)
      else performOld?.invoke(manager, target)
    }
    fun isOnlyTarget(kind: Int): Boolean =
      try {
        val get = methods.firstOrNull { it.name == "getAccessibilityShortcutTargets" }
        val targets =
          when (get?.parameterCount) {
            2 -> get.invoke(manager, kind, userId)
            1 -> get.invoke(manager, kind)
            else -> null
          } as? List<*>
        targets?.size == 1 && ComponentName.unflattenFromString(targets[0].toString()) == component
      } catch (e: ReflectiveOperationException) {
        false
      }
    fun isConnected(): Boolean =
      try {
        val get = methods.firstOrNull { it.name == "getEnabledAccessibilityServiceList" && it.parameterCount == 2 }
        val result = get?.invoke(manager, ALL_FEEDBACK, userId)
        val list = result as? List<*> ?: result?.javaClass?.getMethod("getList")?.invoke(result) as? List<*>
        list.orEmpty().any {
          val id = (it as? android.accessibilityservice.AccessibilityServiceInfo)?.id
          id != null && ComponentName.unflattenFromString(id) == component
        }
      } catch (e: ReflectiveOperationException) {
        false
      }
    fun waitFor(condition: () -> Boolean): Boolean {
      repeat(WAIT_STEPS) {
        if (condition()) return true
        Thread.sleep(WAIT_STEP_MS)
      }
      return condition()
    }

    try {
      if (service && !isConnected()) {
        setServiceEnabled(component, true)?.let { return it }
        if (!waitFor { isConnected() }) return "$target didn't start"
      }
      kinds.firstOrNull { isOnlyTarget(it) }?.let {
        perform(it)
        return null
      }
      val old = volumeKeysSetting()
      // Kept until the shortcut is set back, so that it's set back even if this process is stopped.
      try {
        File(VOLUME_KEYS_BACKUP).writeText(old ?: NO_SETTING)
      } catch (e: IOException) {
        return e.toString()
      }
      try {
        exec("settings", listOf("settings", "put", "secure", VOLUME_KEYS_SETTING, target))?.let { return it }
        // Otherwise the shortcut would run the user's own targets.
        if (!waitFor { isOnlyTarget(volumeKeys) }) return "The volume keys shortcut didn't change"
        // Android runs the shortcut on its main thread, before it reads the shortcut set back.
        perform(volumeKeys)
        return null
      } finally {
        restoreVolumeKeys()
      }
    } catch (e: ReflectiveOperationException) {
      return e.toString()
    }
  }

  /** Sets the volume keys shortcut back as it was, if a shortcut run was stopped before it could. */
  private fun restoreVolumeKeys() {
    val backup = File(VOLUME_KEYS_BACKUP)
    val old =
      try {
        if (!backup.exists()) return
        backup.readText()
      } catch (e: IOException) {
        return
      }
    val restored =
      if (old == NO_SETTING) {
        exec("settings", listOf("settings", "delete", "secure", VOLUME_KEYS_SETTING))
      } else {
        exec("settings", listOf("settings", "put", "secure", VOLUME_KEYS_SETTING, old))
      }
    if (restored == null) backup.delete()
  }

  private fun volumeKeysSetting(): String? =
    shell(listOf("settings", "get", "secure", VOLUME_KEYS_SETTING), null).second.takeUnless {
      it == "null"
    }

  private fun enabledServicesSetting(): String =
    shell(listOf("settings", "get", "secure", ENABLED_SERVICES_SETTING), null).second.takeUnless {
      it == "null"
    }.orEmpty()

  private fun enabledServices(): List<ComponentName> =
    enabledServicesSetting().split(':').mapNotNull { ComponentName.unflattenFromString(it) }

  /** Turns the accessibility service [component] on or off, as Android's settings do. */
  private fun setServiceEnabled(component: ComponentName, on: Boolean): String? {
    val others =
      enabledServicesSetting().split(':').filter {
        it.isNotEmpty() && ComponentName.unflattenFromString(it) != component
      }
    val services = if (on) others + component.flattenToString() else others
    exec("settings", listOf("settings", "put", "secure", ENABLED_SERVICES_SETTING, services.joinToString(":")))
      ?.let { return it }
    return if (on) exec("settings", listOf("settings", "put", "secure", "accessibility_enabled", "1")) else null
  }

  private fun exec(name: String, command: List<String>): String? {
    val result = shell(command, null)
    return if (result.first == 0) null else result.second.ifEmpty { "$name failed" }
  }

  /** Runs a shell command, feeding [stdin] to it if given, and returns its exit code and output. */
  private fun shell(command: List<String>, stdin: InputStream?): Pair<Int, String> =
    try {
      val process = ProcessBuilder(command).redirectErrorStream(true).start()
      stdin?.use { it.copyTo(process.outputStream) }
      process.outputStream.close()
      if (!process.waitFor(INSTALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        -1 to "Timed out"
      } else {
        process.exitValue() to process.inputStream.bufferedReader().use { it.readText() }.trim()
      }
    } catch (e: Exception) {
      -1 to e.toString()
    }

  private companion object {
    val PACKAGE_NAME = Regex("""[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+""")
    val SESSION_ID = Regex("""\[(\d+)\]""")
    const val TIMEOUT_SECONDS = 10L
    /** UIDs of one user, as in UserHandle.PER_USER_RANGE. */
    const val PER_USER_RANGE = 100_000
    /** Installing is slower than a setting change, so it gets longer than the other commands. */
    const val INSTALL_TIMEOUT_SECONDS = 120L
    const val SHELL_PACKAGE = "com.android.shell"
    /** Process.SHELL_UID, the shell user's app ID. */
    const val SHELL_APP_ID = 2000
    /** The setting with the volume keys shortcut's targets, separated by colons. */
    const val VOLUME_KEYS_SETTING = "accessibility_shortcut_target_service"
    /** UserShortcutType.HARDWARE, the volume keys shortcut, from Android 15. */
    const val HARDWARE_SHORTCUT = 2
    /** UserShortcutType.SOFTWARE, the accessibility button. */
    const val SOFTWARE_SHORTCUT = 1
    /** UserShortcutType.GESTURE, the accessibility gesture of gesture navigation. */
    const val GESTURE_SHORTCUT = 32
    const val ENABLED_SERVICES_SETTING = "enabled_accessibility_services"
    /** The volume keys shortcut as it was while a shortcut run has changed it. */
    const val VOLUME_KEYS_BACKUP = "/data/local/tmp/sandfly-volume-keys-shortcut"
    /** What [runAsShortcut] returns where Android has no call to run a shortcut. */
    const val NO_SHORTCUT_CALL = "No accessibility shortcut call"
    /** Written to [VOLUME_KEYS_BACKUP] when the shortcut had no setting. */
    const val NO_SETTING = "\u0000"
    /** AccessibilityManager.ACCESSIBILITY_SHORTCUT_KEY, the volume keys shortcut, before Android 15. */
    const val OLD_KEY_SHORTCUT = 1
    /** AccessibilityServiceInfo.FEEDBACK_ALL_MASK. */
    const val ALL_FEEDBACK = -1
    const val WAIT_STEPS = 30
    const val WAIT_STEP_MS = 100L
    /** ClipDescription.EXTRA_IS_SENSITIVE, from Android 13, set on clips such as passwords. */
    const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

    /** ClipboardHistory.EXTRA_UNRECORDED, on clips SandFly put back without the history. */
    const val EXTRA_UNRECORDED = "io.github.aaron_gh.sandfly.extra.UNRECORDED"

    /** AppOpsManager.OPSTR_READ_CLIPBOARD, which isn't public. */
    const val OP_READ_CLIPBOARD = "android:read_clipboard"
    /** The clipboard history keeps no more of a text than this. */
    const val MAX_CLIP_LENGTH = 10_000
    /** Context.TETHERING_SERVICE, which isn't public. */
    const val TETHERING_SERVICE = "tethering"
    /** TetheringManager.TETHERING_WIFI. */
    const val TETHERING_WIFI = 0
    /** Context.ACTIVITY_TASK_SERVICE, which isn't public. */
    const val ACTIVITY_TASK_SERVICE = "activity_task"
    /** ActivityManager.RECENT_IGNORE_UNAVAILABLE. */
    const val RECENT_IGNORE_UNAVAILABLE = 2
    /** More than the system keeps. */
    const val MAX_TASKS = 100
    const val MAX_TITLE_LENGTH = 200
    const val SYSTEM_UI_SERVICE = "com.android.systemui/.SystemUIService"
    /** SplitScreenConstants.SPLIT_POSITION_BOTTOM_OR_RIGHT. */
    const val SPLIT_POSITION_BOTTOM_OR_RIGHT = 1
    /** ActivityManager.START_SWITCHES_CANCELED, the first code of a start that didn't happen. */
    const val START_SWITCHES_CANCELED = 100
    /** InputManager.INJECT_INPUT_EVENT_MODE_ASYNC. */
    const val INJECT_ASYNC = 0
    /** InputManager.INJECT_INPUT_EVENT_MODE_WAIT_FOR_FINISH. */
    const val INJECT_WAIT_FOR_FINISH = 2
    /** The device ID of an event from no input device. */
    const val NO_DEVICE = -1
  }
}
