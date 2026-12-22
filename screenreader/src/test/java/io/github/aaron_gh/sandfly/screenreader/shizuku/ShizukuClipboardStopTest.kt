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

import android.content.Context
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import java.lang.reflect.Proxy
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** That copies in other apps stay out of the history once that is turned off. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ShizukuClipboardStopTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  /** What each call of watchClipboard gave the service: a watcher, or "none" for null. */
  private val watched = LinkedBlockingQueue<Any>()

  private val service =
    Proxy.newProxyInstance(
      javaClass.classLoader,
      arrayOf(IShizukuGrants::class.java),
    ) { _, method, arguments ->
      if (method.name == "watchClipboard") watched += arguments[0] ?: "none"
      null
    } as IShizukuGrants

  private val watcher: IClipboardWatcher
    get() = ReflectionHelpers.getStaticField(ShizukuClipboard::class.java, "watcher")

  /** Has the service watch the clipboard, held [holders] times, one of them for the clipboard. */
  private fun watchWith(holders: Int) {
    ReflectionHelpers.setStaticField(ShizukuShell::class.java, "service", service)
    ReflectionHelpers.setStaticField(ShizukuShell::class.java, "holders", holders)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "context", context)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "watching", true)
  }

  @Before
  fun clear() {
    ClipboardHistory.clear(context)
  }

  @After
  fun forgetTheService() {
    ReflectionHelpers.setStaticField(ShizukuShell::class.java, "service", null)
    ReflectionHelpers.setStaticField(ShizukuShell::class.java, "holders", 0)
    ReflectionHelpers.setStaticField(ShizukuClipboard::class.java, "watching", false)
  }

  @Test
  fun aServiceAnotherFeatureHoldsIsToldToStopWatching() {
    watchWith(holders = 2)
    ShizukuClipboard.stop()
    assertEquals("none", watched.poll(5, TimeUnit.SECONDS))
  }

  @Test
  fun aServiceNothingElseHoldsIsStopped() {
    watchWith(holders = 1)
    ShizukuClipboard.stop()
    assertNull(ReflectionHelpers.getStaticField(ShizukuShell::class.java, "service"))
    assertNull(watched.poll(200, TimeUnit.MILLISECONDS))
  }

  @Test
  fun aCopyToldOfAfterStoppingStaysOutOfTheHistory() {
    watchWith(holders = 2)
    watcher.onClipText("copied before")
    ShizukuClipboard.stop()
    watcher.onClipText("copied after")
    assertEquals(listOf("copied before"), ClipboardHistory.entries(context))
  }
}
