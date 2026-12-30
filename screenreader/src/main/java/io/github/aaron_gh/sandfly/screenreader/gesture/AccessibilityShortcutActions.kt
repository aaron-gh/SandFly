package io.github.aaron_gh.sandfly.screenreader.gesture

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityManager
import io.github.aaron_gh.sandfly.screenreader.migration.ComponentLists
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuCommand
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell

/**
 * Actions that run another feature's accessibility shortcut, such as Reading mode or Gemini's
 * Guided Vision, as Android's accessibility button or volume keys would, without the feature taking
 * one of those shortcuts. A feature that is an activity is started; one that is an accessibility
 * service needs Shizuku, which runs the shortcut as the shell user. A service that doesn't ask for
 * the accessibility button is turned on or off by SandFly itself when it may change secure settings.
 */
object AccessibilityShortcutActions {
  private const val TAG = "A11yShortcutActions"

  /** Starts every saved value of these actions. It must never change once released. */
  private const val PREFIX = "ACCESSIBILITY_SHORTCUT:"

  /**
   * Shortcut activities that finish at once unless Android, the system UI, Settings or TalkBack
   * started them. Gemini's Guided Vision checks the caller since late 2026. Android starts them when
   * Shizuku runs the shortcut, so they're never started directly.
   */
  private val ANDROID_ONLY =
    setOf(
      ComponentName(
        "com.google.android.apps.bard",
        "com.google.android.apps.bard.shellapp.VisualInterpreterShortcutActivity",
      )
    )

  /** A feature that has an accessibility shortcut, and the action that runs it. */
  data class Target(val label: String, val value: String)

  /** How running an accessibility shortcut ended. */
  enum class Result {
    RAN,
    FAILED,
    /** It runs only through Shizuku, which isn't running or isn't in this build. */
    NEEDS_SHIZUKU,
    /** Shizuku runs, but didn't start SandFly's service, which runs the shortcut. */
    SHIZUKU_SERVICE_NOT_STARTED,
  }

  /** Returns whether [value] is an action that runs an accessibility shortcut. */
  @JvmStatic fun isAction(value: String?): Boolean = component(value) != null

  private fun component(value: String?): ComponentName? =
    if (value != null && value.startsWith(PREFIX)) {
      ComponentName.unflattenFromString(value.substring(PREFIX.length))
    } else {
      null
    }

  private fun valueOf(component: ComponentName): String = PREFIX + component.flattenToString()

  /**
   * Returns the features with an accessibility shortcut, other than SandFly, by name. Accessibility
   * services are left out where this build can't use Shizuku, which runs their shortcuts.
   */
  @JvmStatic
  fun targets(context: Context): List<Target> {
    val packageManager = context.packageManager
    val activities =
      packageManager.queryIntentActivities(shortcutIntent(), /* flags= */ 0).map {
        Target(
          it.loadLabel(packageManager).toString(),
          valueOf(ComponentName(it.activityInfo.packageName, it.activityInfo.name)),
        )
      }
    val services =
      services(context).takeIf { ShizukuShell.isAvailable(context) }.orEmpty().map {
        Target(
          it.resolveInfo.loadLabel(packageManager).toString(),
          valueOf(ComponentName.unflattenFromString(it.id) ?: return@map null),
        )
      }
    return (activities + services.filterNotNull())
      .filterNot { component(it.value)?.packageName == context.packageName }
      .distinctBy { it.value }
      .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, Target::label).thenBy(Target::value))
  }

  private fun service(context: Context, component: ComponentName): AccessibilityServiceInfo? =
    services(context).firstOrNull { ComponentName.unflattenFromString(it.id) == component }

  private fun services(context: Context): List<AccessibilityServiceInfo> =
    context.getSystemService(AccessibilityManager::class.java)?.installedAccessibilityServiceList.orEmpty()

  /** Returns the feature's name, or null when [value] isn't one of these actions. */
  @JvmStatic
  fun label(context: Context, value: String?): String? {
    val component = component(value) ?: return null
    val packageManager = context.packageManager
    service(context, component)?.let {
      return it.resolveInfo.loadLabel(packageManager).toString()
    }
    return try {
      packageManager.getActivityInfo(component, /* flags= */ 0).loadLabel(packageManager).toString()
    } catch (e: Exception) {
      component.flattenToShortString()
    }
  }

  /**
   * Runs the accessibility shortcut of the action saved as [value]. [onDone] gets how it ended, at
   * once for an activity or a service turned on or off by SandFly itself, or when Shizuku has run
   * it.
   */
  @JvmStatic
  fun run(context: Context, value: String, onDone: (Result) -> Unit) {
    val component = component(value)
    if (component == null) {
      onDone(Result.FAILED)
      return
    }
    val service = service(context, component)
    if (service != null) {
      // A service that asks for the accessibility button is opened by its shortcut, from Android 11.
      val opens =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
          service.flags and AccessibilityServiceInfo.FLAG_REQUEST_ACCESSIBILITY_BUTTON != 0 &&
          service.resolveInfo.serviceInfo.applicationInfo.targetSdkVersion > Build.VERSION_CODES.Q
      if (!opens && turnOnOrOff(context, component)) {
        onDone(Result.RAN)
        return
      }
      val argument = component.flattenToString() + if (opens) ShizukuCommand.BUTTON else ""
      Log.i(TAG, "Accessibility service shortcut $argument through Shizuku")
      ShizukuShell.runFor(
        context,
        ShizukuCommand.ACCESSIBILITY_SHORTCUT,
        argument,
        logged(argument, onDone),
      )
      return
    }
    if (component in ANDROID_ONLY) {
      Log.i(TAG, "Accessibility shortcut activity $component through Shizuku")
      ShizukuShell.runFor(
        context,
        ShizukuCommand.START_SHORTCUT_ACTIVITY,
        component.flattenToString(),
        logged(component.flattenToString(), onDone),
      )
      return
    }
    Log.i(TAG, "Starting accessibility shortcut activity ${describe(context, component)}")
    try {
      context.startActivity(
        shortcutIntent().setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
      onDone(Result.RAN)
    } catch (e: ActivityNotFoundException) {
      Log.w(TAG, "No accessibility shortcut activity $component", e)
      onDone(Result.FAILED)
    } catch (e: SecurityException) {
      // Activities that only Android starts can be started as the shell user.
      Log.w(TAG, "Accessibility shortcut activity $component refused, trying Shizuku: $e")
      ShizukuShell.runFor(
        context,
        ShizukuCommand.START_SHORTCUT_ACTIVITY,
        component.flattenToString(),
        logged(component.flattenToString(), onDone),
      )
    }
  }

  private fun logged(target: String, onDone: (Result) -> Unit): (ShizukuShell.Outcome) -> Unit = { outcome ->
    Log.i(TAG, "Shizuku accessibility shortcut $target: $outcome")
    onDone(
      when (outcome) {
        ShizukuShell.Outcome.RAN -> Result.RAN
        ShizukuShell.Outcome.FAILED -> Result.FAILED
        ShizukuShell.Outcome.NOT_RUNNING -> Result.NEEDS_SHIZUKU
        // In root mode, su started nothing: not a matter of Shizuku.
        ShizukuShell.Outcome.NOT_STARTED ->
          if (ShizukuShell.usesRoot()) Result.FAILED else Result.SHIZUKU_SERVICE_NOT_STARTED
      }
    )
  }

  /**
   * Turns the accessibility service [component] on or off as Android's settings do, by writing the
   * enabled services, when SandFly may change secure settings: granted with adb, or by SandFly
   * through Shizuku before. Returns false when it can't, and Shizuku runs the shortcut instead.
   * SandFly's own service is never changed here.
   */
  private fun turnOnOrOff(context: Context, component: ComponentName): Boolean {
    if (component.packageName == context.packageName ||
      !ShizukuGrants.Grant.WRITE_SECURE_SETTINGS.isGranted(context)
    ) {
      return false
    }
    val resolver = context.contentResolver
    val name = component.flattenToString()
    return try {
      val enabled = Settings.Secure.getString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
      val without = ComponentLists.remove(enabled, name)
      if (without != null) {
        Log.i(TAG, "Turning off accessibility service $name")
        Settings.Secure.putString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, without)
      } else {
        Log.i(TAG, "Turning on accessibility service $name")
        val added = (enabled.orEmpty().split(':').filter { it.isNotEmpty() } + name).joinToString(":")
        val written = Settings.Secure.putString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, added)
        // On already while SandFly runs; set as Android's settings set it.
        if (written) Settings.Secure.putInt(resolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        written
      }
    } catch (e: RuntimeException) {
      // SecurityException if the permission was taken back.
      Log.w(TAG, "Could not turn accessibility service $name on or off: $e")
      false
    }
  }

  /** Describes the activity for the log: whether it's exported and enabled, and its permission. */
  private fun describe(context: Context, component: ComponentName): String =
    try {
      val packageManager = context.packageManager
      val info =
        packageManager.getActivityInfo(component, PackageManager.MATCH_DISABLED_COMPONENTS)
      val setting = packageManager.getComponentEnabledSetting(component)
      "$component exported ${info.exported} enabled ${info.enabled} setting $setting " +
        "permission ${info.permission}"
    } catch (e: Exception) {
      "$component ($e)"
    }

  private fun shortcutIntent(): Intent =
    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_ACCESSIBILITY_SHORTCUT_TARGET)
}
