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

package io.github.aaron_gh.sandfly.screenreader.overview

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.os.UserHandle
import android.view.accessibility.AccessibilityWindowInfo
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.OpenAppActions
import io.github.aaron_gh.sandfly.screenreader.shizuku.IShizukuGrants
import io.github.aaron_gh.sandfly.screenreader.shizuku.RecentTaskKeys
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * A task of the system's recent tasks, as the overview lists it, or an app of SandFly's own list, which
 * has no task: [RecentApps].
 */
data class RecentTask(
  /** The task's id, or [NO_ID] for an app of SandFly's own list. */
  val id: Int,
  val packageName: String,
  /** The task's first activity, if known. */
  val component: ComponentName?,
  /** The profile the task runs in, such as the work profile. */
  val user: UserHandle,
  /** The app's name, with the work profile's badge for a work app; empty when not read yet. */
  val appLabel: String,
  /** The label the app gave the task, if it gave one that isn't the app's name. */
  val title: String?,
  /** The package of the task's top activity, if known. */
  val topPackage: String? = null,
) {
  /** The app and the task's own label, as the overview and Alt+Tab say it. */
  fun name(context: Context): String {
    val label = appLabel.ifEmpty { RecentApps.label(context, packageName) }
    return title?.let { context.getString(R.string.overview_task_with_title, label, it) } ?: label
  }

  /** Tells the task, or the app without one, from the others. */
  val key: Any
    get() = if (id == NO_ID) packageName else id

  companion object {
    const val NO_ID = -1
  }
}

/**
 * The system's recent tasks, read and changed through SandFly's Shizuku shell service, which has
 * the shell's permissions to list every app's tasks, bring one to the front, remove one and put one
 * in split screen. Without Shizuku, SandFly's own list of apps is used instead: [RecentApps].
 *
 * Callbacks run on the main thread.
 */
object RecentTasks {
  private const val TAG = "RecentTasks"
  private const val MAX_TASKS = 60
  /** How long a split waits for the app it splits beside to come to the front. */
  private const val FRONT_WAIT_MS = 1_500L
  private const val FRONT_POLL_MS = 50L
  /** How long a new split waits for the app to start, and then for the split to show. */
  private const val OPEN_WAIT_MS = 6_000L
  private const val DIVIDER_WAIT_MS = 2_500L
  /** Split commands sent during a window transition can leave a task out of the split. */
  private const val TRANSITION_SETTLE_MS = 700L
  /** The most columns the overview's setting offers. */
  private const val MAX_COLUMNS = 4
  /** UIDs of one user, as in UserHandle.PER_USER_RANGE. */
  private const val PER_USER_RANGE = 100_000

  /** Whether the user has chosen SandFly's overview in place of the system's. */
  @JvmStatic
  fun isEnabled(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_overview_key,
      R.bool.pref_overview_default,
    )

  /** Whether the overview lists the most recent task last. */
  fun isNewestLast(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_overview_newest_last_key,
      R.bool.pref_overview_newest_last_default,
    )

  /** The number of columns of the overview: 1 is a list, more is a grid. */
  fun columns(context: Context): Int =
    SharedPreferencesUtils.getIntFromStringPref(
        SharedPreferencesUtils.getSharedPreferences(context),
        context.resources,
        R.string.pref_overview_columns_key,
        R.string.pref_overview_columns_default,
      )
      .coerceIn(1, MAX_COLUMNS)

  /** Whether the tasks can be read now: Shizuku runs and allows SandFly. */
  @JvmStatic fun isAvailable(context: Context): Boolean = ShizukuShell.isAvailable(context) && ShizukuShell.isAllowed()

  /** Whether SandFly's overview has something to list: the tasks, or SandFly's own list of apps. */
  fun canList(context: Context): Boolean = isAvailable(context) || RecentApps.canSwitch()

  /** Reads the recent tasks, most recent first: [onResult] gets null if they can't be read. */
  fun load(context: Context, onResult: (List<RecentTask>?) -> Unit) {
    val appContext = context.applicationContext
    ShizukuShell.call(appContext, { service -> read(appContext, service) }) { tasks ->
      onResult(tasks?.let { RecentAppSteps.settled(it) })
    }
  }

  /**
   * Brings [task] to the front. A task whose activities have all finished can't be restored, since
   * Android blocks the replay of its first intent as a background start and then removes the task:
   * the task's app is started instead. [context] has to be allowed to start activities, such as an
   * activity in front or the accessibility service. [onDone] gets whether it worked.
   */
  fun open(context: Context, task: RecentTask, onDone: (Boolean) -> Unit = {}) {
    if (task.id == RecentTask.NO_ID) {
      onDone(RecentApps.open(context, task.packageName))
      return
    }
    run(context, "open ${task.id}", { worked -> onDone(worked || startApp(context, task)) }) {
      it.openTask(task.id)
    }
  }

  /** Starts [task]'s app at its home screen activity in the task's profile. */
  private fun startApp(context: Context, task: RecentTask): Boolean {
    val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return false
    return try {
      val activities = launcherApps.getActivityList(task.packageName, task.user)
      val activity =
        activities.firstOrNull { it.componentName == task.component } ?: activities.firstOrNull()
      if (activity == null) {
        LogUtils.w(TAG, "%s has no home screen activity", task.packageName)
        return false
      }
      launcherApps.startMainActivity(activity.componentName, task.user, null, null)
      true
    } catch (e: RuntimeException) {
      // SecurityException for a profile SandFly can't reach, ActivityNotFoundException for an app
      // removed since the list was read.
      LogUtils.w(TAG, "start of %s failed: %s", task.packageName, e)
      false
    }
  }

  /** Removes [task] from the recent tasks, which stops its app if it has no other task. */
  fun close(context: Context, task: RecentTask, onDone: (Boolean) -> Unit = {}) {
    run(context, "close ${task.id}", onDone) { it.closeTask(task.id) }
  }

  /**
   * Shows [task] in split screen beside [front], the task the user was in: [front] comes to the
   * front first, since the split takes the task in front as its other half.
   */
  fun split(context: Context, front: RecentTask, task: RecentTask, onDone: (Boolean) -> Unit = {}) {
    val appContext = context.applicationContext
    run(context, "split ${task.id} beside ${front.id}", onDone) { service ->
      splitBeside(appContext, service, front, task)
    }
  }

  /** The packages of the app windows on screen, one entry per window: split screen has two. */
  fun frontPackages(service: AccessibilityService): List<String> =
    AccessibilityServiceCompatUtils.getWindows(service)
      .orEmpty()
      .filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }
      .mapNotNull { it.root?.packageName?.toString() }

  /** The package of the default launcher, if one is set. */
  fun homePackage(context: Context): String? =
    context.packageManager
      .resolveActivity(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
        PackageManager.MATCH_DEFAULT_ONLY,
      )
      ?.activityInfo
      ?.packageName

  /**
   * The task after those on screen, leaving out [excludedPackages]: the task that the system's
   * overview switches to when Recents is performed twice. [front] has an entry per app window on
   * screen, as [frontPackages] returns: a task matches a window of its first or top activity's
   * package, once. Empty [front] means the windows are unknown, so the first task is taken to be
   * on screen.
   */
  internal fun previousTask(
    tasks: List<RecentTask>,
    front: List<String>,
    excludedPackages: Set<String>,
  ): RecentTask? {
    val candidates = tasks.filter { it.packageName !in excludedPackages }
    if (front.isEmpty()) return candidates.getOrNull(1)
    val windows = front.toMutableList()
    for (task in candidates) {
      val onScreen =
        windows.remove(task.packageName) || (task.topPackage != null && windows.remove(task.topPackage))
      if (!onScreen) return task
    }
    return null
  }

  /**
   * The position of the last of the first tasks that are on screen, or -1 when the first task isn't
   * on screen, as on the home screen. [front] is as for [previousTask], and when empty the first
   * task is taken to be on screen.
   */
  internal fun frontIndex(tasks: List<RecentTask>, front: List<String>): Int {
    if (front.isEmpty()) return 0
    val windows = front.toMutableList()
    var last = -1
    for ((position, task) in tasks.withIndex()) {
      val onScreen =
        windows.remove(task.packageName) || (task.topPackage != null && windows.remove(task.topPackage))
      if (!onScreen) break
      last = position
    }
    return last
  }

  private fun hasWindow(service: AccessibilityService, packageName: String): Boolean =
    AccessibilityServiceCompatUtils.getWindows(service).orEmpty().any {
      it.type == AccessibilityWindowInfo.TYPE_APPLICATION &&
        it.root?.packageName?.toString() == packageName
    }

  private fun splitBeside(
    context: Context,
    service: IShizukuGrants,
    front: RecentTask,
    task: RecentTask,
  ): String? {
    service.openTask(front.id)?.let { return it }
    val deadline = SystemClock.uptimeMillis() + FRONT_WAIT_MS
    while (SystemClock.uptimeMillis() < deadline) {
      val tasks = read(context, service, includeOverview = true)
      if (tasks?.firstOrNull()?.id == front.id) break
      Thread.sleep(FRONT_POLL_MS)
    }
    Thread.sleep(TRANSITION_SETTLE_MS)
    return service.splitTask(task.id)
  }

  /**
   * Opens [app], then brings the most recent other app back to the front and puts [app] in split
   * screen beside it. Moving the other app instead can lose its task if [app] starts another
   * activity as the split forms. [onDone] gets whether the split screen divider showed.
   */
  fun openBeside(
    service: AccessibilityService,
    app: OpenAppActions.App,
    onDone: (Boolean) -> Unit,
  ) {
    val packageName = OpenAppActions.packageName(app.value)
    if (packageName == null) {
      onDone(false)
      return
    }
    ShizukuShell.call(
      service.applicationContext,
      { shell ->
        val other = read(service, shell)?.firstOrNull { it.packageName != packageName }
        if (other == null) return@call false
        // A split left in the background would take the new app into its own pair.
        shell.exitSplit(other.id)?.let { LogUtils.d(TAG, "exit split: %s", it) }
        Thread.sleep(TRANSITION_SETTLE_MS)
        if (!OpenAppActions.open(service, app.value)) return@call false
        // A task whose app hasn't drawn a window yet can't join the split.
        val openDeadline = SystemClock.uptimeMillis() + OPEN_WAIT_MS
        while (!hasWindow(service, packageName)) {
          if (SystemClock.uptimeMillis() >= openDeadline) return@call false
          Thread.sleep(FRONT_POLL_MS)
        }
        Thread.sleep(TRANSITION_SETTLE_MS)
        val opened =
          read(service, shell, includeOverview = true)?.firstOrNull { it.packageName == packageName }
            ?: return@call false
        val error = splitBeside(service, shell, other, opened)
        if (error != null) {
          LogUtils.w(TAG, "split of %s failed: %s", app.label, error)
          return@call false
        }
        val dividerDeadline = SystemClock.uptimeMillis() + DIVIDER_WAIT_MS
        while (!SplitScreen.isShown(service)) {
          if (SystemClock.uptimeMillis() >= dividerDeadline) return@call false
          Thread.sleep(FRONT_POLL_MS)
        }
        true
      },
    ) { worked ->
      onDone(worked == true)
    }
  }

  private fun run(
    context: Context,
    what: String,
    onDone: (Boolean) -> Unit,
    work: (IShizukuGrants) -> String?,
  ) {
    ShizukuShell.call(
      context.applicationContext,
      { service ->
        val error = work(service)
        if (error != null) {
          LogUtils.w(TAG, "%s failed: %s", what, error)
        }
        error == null
      },
    ) { worked ->
      onDone(worked == true)
    }
  }

  /**
   * The tasks [service] reports, without SandFly's overview itself, which is in front while it's
   * open, unless [includeOverview].
   */
  private fun read(
    context: Context,
    service: IShizukuGrants,
    includeOverview: Boolean = false,
  ): List<RecentTask>? {
    val bundle: Bundle = service.recentTasks(MAX_TASKS) ?: return null
    val ids = bundle.getIntArray(RecentTaskKeys.IDS) ?: return null
    val users = bundle.getIntArray(RecentTaskKeys.USERS)
    val packages = bundle.getStringArray(RecentTaskKeys.PACKAGES)
    val bases = bundle.getStringArray(RecentTaskKeys.BASE_ACTIVITIES)
    val tops = bundle.getStringArray(RecentTaskKeys.TOP_ACTIVITIES)
    val appLabels = bundle.getStringArray(RecentTaskKeys.APP_LABELS)
    val titles = bundle.getStringArray(RecentTaskKeys.TITLES)
    val activityLabels = bundle.getStringArray(RecentTaskKeys.ACTIVITY_LABELS)
    val overview = OverviewActivity::class.java.name
    val myUser = Process.myUid() / PER_USER_RANGE
    val packageManager = context.packageManager
    val tasks = ArrayList<RecentTask>()
    /** Each task's activity name, for telling apart tasks of one app that have no label. */
    val activityNames = ArrayList<String?>()
    for (index in ids.indices) {
      val packageName = packages?.getOrNull(index).orEmpty()
      if (packageName.isEmpty()) continue
      val activities = listOf(bases?.getOrNull(index), tops?.getOrNull(index))
      if (!includeOverview && activities.any { it?.substringAfter('/') == overview }) {
        continue
      }
      var label: CharSequence = appLabels?.getOrNull(index)?.takeIf { it.isNotBlank() } ?: packageName
      val user = users?.getOrNull(index) ?: myUser
      if (user != myUser) {
        label = packageManager.getUserBadgedLabel(label, UserHandle.getUserHandleForUid(user * PER_USER_RANGE))
      }
      val title =
        titles?.getOrNull(index)?.trim()?.takeIf {
          it.isNotEmpty() && !it.equals(label.toString(), ignoreCase = true) &&
            !it.equals(appLabels?.getOrNull(index), ignoreCase = true)
        }
      tasks +=
        RecentTask(
          id = ids[index],
          packageName = packageName,
          component = bases?.getOrNull(index)?.let { ComponentName.unflattenFromString(it) },
          user = UserHandle.getUserHandleForUid(user * PER_USER_RANGE),
          appLabel = label.toString(),
          title = title,
          topPackage = tops?.getOrNull(index)?.substringBefore('/')?.takeIf { it.isNotEmpty() },
        )
      activityNames += activityLabels?.getOrNull(index)?.trim()?.takeIf { it.isNotEmpty() }
    }
    val counts = tasks.groupingBy { it.appLabel }.eachCount()
    return tasks.mapIndexed { index, task ->
      val activity = activityNames[index]
      if (
        task.title == null &&
          counts.getValue(task.appLabel) > 1 &&
          activity != null &&
          !activity.equals(task.appLabel, ignoreCase = true)
      ) {
        task.copy(title = activity)
      } else {
        task
      }
    }
  }
}
