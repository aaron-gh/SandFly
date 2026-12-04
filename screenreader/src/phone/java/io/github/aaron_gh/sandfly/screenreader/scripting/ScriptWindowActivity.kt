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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * The windows that scripts open with `activity = true`, in a [ScriptWindowActivity] and task for
 * each script. They belong to the script, not to the activity, so they stay open when Android
 * destroys the activity to free memory. Used on the main thread, except where noted.
 */
object ScriptWindows {
  /** A window. [onClosed] runs once, when it closes. */
  class Page(title: String, val view: View, val onClosed: () -> Unit) {
    var title = title
      internal set
  }

  private class Task(val name: String) {
    val pages = ArrayList<Page>()
    var activity: ScriptWindowActivity? = null
  }

  private val handler = Handler(Looper.getMainLooper())
  private val tasks = HashMap<String, Task>()

  /** The script whose activity is in front, or null. Read on any thread. */
  @Volatile
  var front: String? = null
    private set

  /** The accessibility window IDs of the activities and of the dialogs on them. Read on any thread. */
  @Volatile
  var windowIds: Set<Int> = emptySet()
    private set

  /** Opens [page] on top of the other windows of the script [owner], named [name]. */
  fun open(context: Context, owner: String, name: String, page: Page) {
    val task = tasks.getOrPut(owner) { Task(name) }
    task.pages.add(page)
    if (front == owner) {
      task.activity?.show(page)
      return
    }
    try {
      context.startActivity(intent(context, owner))
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Script activity not started: %s", e)
      closeAll(context, owner)
      return
    }
    // Android can refuse to start it without an error, such as in a pinned app.
    handler.postDelayed({ if (tasks[owner] === task && task.activity == null) closeAll(context, owner) }, START_LIMIT_MS)
  }

  fun setTitle(page: Page, title: String) {
    page.title = title
    tasks.values.firstOrNull { it.pages.lastOrNull() === page }?.activity?.showTitle(title)
  }

  fun close(context: Context, page: Page) {
    val (owner, task) = tasks.entries.firstOrNull { page in it.value.pages } ?: return
    val wasTop = task.pages.last() === page
    task.pages.remove(page)
    val top = task.pages.lastOrNull()
    if (top == null) {
      tasks.remove(owner)
      // The activity can still be in front when the script opens its next window.
      setFront(owner, false)
      finish(context, owner)
    } else if (wasTop) {
      task.activity?.show(top)
    }
    page.onClosed()
  }

  private fun closeAll(context: Context, owner: String) {
    tasks[owner]?.pages?.toList()?.asReversed()?.forEach { close(context, it) }
  }

  /** Closes the activity of the script [owner] and takes it out of the recent apps. */
  private fun finish(context: Context, owner: String) {
    val intent = intent(context, owner)
    context.getSystemService(ActivityManager::class.java)?.appTasks?.forEach { task ->
      try {
        val base = task.taskInfo?.baseIntent
        if (base?.component == intent.component && base?.data == intent.data) task.finishAndRemoveTask()
      } catch (e: IllegalArgumentException) {
        // The task ended meanwhile.
      }
    }
  }

  /** The name of the script [owner] when it has a window for [activity] to show, or null. */
  internal fun attach(owner: String, activity: ScriptWindowActivity): String? =
    tasks[owner]?.let {
      it.activity = activity
      it.name
    }

  internal fun top(owner: String): Page? = tasks[owner]?.pages?.lastOrNull()

  /** Called when [activity] is destroyed: for good when [finished], and else until it is needed. */
  internal fun detach(owner: String, activity: ScriptWindowActivity, finished: Boolean) {
    val task = tasks[owner]?.takeIf { it.activity === activity } ?: return
    task.activity = null
    if (finished) closeAll(activity.applicationContext, owner)
  }

  internal fun setFront(owner: String, inFront: Boolean) {
    if (inFront) front = owner else if (front == owner) front = null
  }

  /** The activity of the script [owner] if it is in front, for dialogs to belong to. */
  internal fun frontActivity(owner: String): ScriptWindowActivity? =
    tasks[owner]?.activity?.takeIf { front == owner && !it.isFinishing }

  /** Keeps the accessibility window ID of the window of [decor] in [windowIds] while it is shown. */
  internal fun track(decor: View) {
    val listener =
      object : View.OnAttachStateChangeListener {
        private var id: Int? = null

        override fun onViewAttachedToWindow(view: View) {
          id = view.createAccessibilityNodeInfo()?.windowId?.takeIf { it >= 0 }?.also { windowIds = windowIds + it }
        }

        override fun onViewDetachedFromWindow(view: View) {
          id?.let { windowIds = windowIds - it }
          id = null
        }
      }
    decor.addOnAttachStateChangeListener(listener)
    if (decor.isAttachedToWindow) listener.onViewAttachedToWindow(decor)
  }

  // The data makes a document, and so an entry in the recent apps, of each script.
  private fun intent(context: Context, owner: String): Intent =
    Intent()
      .setComponent(ComponentName(context, ScriptWindowActivity::class.java))
      .setData(Uri.fromParts(SCHEME, owner, null))
      .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

  private const val TAG = "ScriptWindows"
  private const val SCHEME = "sandfly-script"
  private const val START_LIMIT_MS = 10_000L
}

/**
 * Shows the top window of a script in [ScriptWindows]. Its entry in the recent apps has the name of
 * the script. Started again by Android after the script ended, it closes.
 */
class ScriptWindowActivity : AppCompatActivity() {
  private val owner: String by lazy { intent.data?.schemeSpecificPart.orEmpty() }
  private lateinit var content: LinearLayout
  private lateinit var heading: TextView
  private var shown: ScriptWindows.Page? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val name = ScriptWindows.attach(owner, this)
    if (name == null) {
      finishAndRemoveTask()
      return
    }
    @Suppress("DEPRECATION") setTaskDescription(ActivityManager.TaskDescription(name))
    heading =
      TextView(this).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
        setPadding(dp(16), dp(12), dp(16), dp(4))
        ViewCompat.setAccessibilityHeading(this, true)
      }
    content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    content.addView(heading, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
      val bars =
        insets.getInsets(
          WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout() or
            WindowInsetsCompat.Type.ime()
        )
      view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
      WindowInsetsCompat.CONSUMED
    }
    setContentView(content)
    ScriptWindows.track(window.decorView)
    onBackPressedDispatcher.addCallback(
      this,
      object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
          ScriptWindows.top(owner)?.let { ScriptWindows.close(applicationContext, it) } ?: finishAndRemoveTask()
        }
      },
    )
    ScriptWindows.top(owner)?.let(::show)
  }

  override fun onResume() {
    super.onResume()
    ScriptWindows.setFront(owner, true)
    ScriptWindows.top(owner)?.let(::show)
  }

  override fun onPause() {
    ScriptWindows.setFront(owner, false)
    super.onPause()
  }

  override fun onDestroy() {
    if (::content.isInitialized) content.removeAllViews()
    ScriptWindows.detach(owner, this, isFinishing)
    super.onDestroy()
  }

  internal fun show(page: ScriptWindows.Page) {
    if (shown === page) return
    val previous = shown
    shown = page
    previous?.let { content.removeView(it.view) }
    (page.view.parent as? ViewGroup)?.removeView(page.view)
    showTitle(page.title)
    // The title of the activity announces its first window.
    ViewCompat.setAccessibilityPaneTitle(page.view, page.title.takeIf { previous != null })
    content.addView(page.view, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
  }

  internal fun showTitle(text: String) {
    title = text
    heading.text = text
  }

  private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
