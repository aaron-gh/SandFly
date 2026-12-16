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

package io.github.aaron_gh.sandfly.utils

import android.accessibilityservice.AccessibilityService
import android.util.SparseArray
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowAccessibilityService
import org.robolectric.shadows.ShadowAccessibilityWindowInfo

/**
 * While an app launches slowly, its windows can be closing or still starting, and reading them
 * throws. The helpers return nothing instead.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
  sdk = [34],
  shadows =
    [
      SplashScreenStabilityTest.ThrowingServiceShadow::class,
      SplashScreenStabilityTest.ThrowingWindowShadow::class,
    ],
)
class SplashScreenStabilityTest {

  class TestService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent) {}

    override fun onInterrupt() {}
  }

  @Implements(AccessibilityService::class)
  class ThrowingServiceShadow : ShadowAccessibilityService() {
    @Implementation
    override fun getWindows(): MutableList<AccessibilityWindowInfo> {
      if (throwOnWindows) throw SecurityException("window list restricted during transition")
      return super.getWindows()
    }

    @Implementation
    override fun getWindowsOnAllDisplays(): SparseArray<MutableList<AccessibilityWindowInfo>> {
      if (throwOnWindows) throw IllegalStateException("service connection invalidated")
      return super.getWindowsOnAllDisplays()
    }

    @Implementation
    override fun getRootInActiveWindow(): AccessibilityNodeInfo? {
      if (throwOnRoot) throw IllegalStateException("active window root unavailable")
      return super.getRootInActiveWindow()
    }

    companion object {
      var throwOnWindows = false
      var throwOnRoot = false
    }
  }

  @Implements(AccessibilityWindowInfo::class)
  class ThrowingWindowShadow : ShadowAccessibilityWindowInfo() {
    @Implementation
    override fun getRoot(): AccessibilityNodeInfo? {
      if (throwOnWindowAccess) throw IllegalStateException("window closing")
      return super.getRoot()
    }

    @Implementation
    override fun getAnchor(): AccessibilityNodeInfo? {
      if (throwOnWindowAccess) throw IllegalStateException("window recycled")
      return super.getAnchor()
    }

    companion object {
      var throwOnWindowAccess = false
    }
  }

  private lateinit var service: TestService

  @Before
  fun setUp() {
    service = Robolectric.setupService(TestService::class.java)
  }

  @After
  fun tearDown() {
    ThrowingServiceShadow.throwOnWindows = false
    ThrowingServiceShadow.throwOnRoot = false
    ThrowingWindowShadow.throwOnWindowAccess = false
  }

  @Test
  fun serviceHelpersReturnNothingWhenWindowReadsThrow() {
    ThrowingServiceShadow.throwOnWindows = true
    ThrowingServiceShadow.throwOnRoot = true

    assertTrue(AccessibilityServiceCompatUtils.getWindows(service).isEmpty())
    assertEquals(0, AccessibilityServiceCompatUtils.getWindowsOnAllDisplays(service).size())
    assertNull(AccessibilityServiceCompatUtils.getRootInActiveWindow(service))
    assertNull(AccessibilityServiceCompatUtils.getActiveWidow(service))
    assertNull(AccessibilityServiceCompatUtils.getActiveWindowPackageName(service))
  }

  @Test
  fun windowHelpersReturnNothingWhenRootAndAnchorThrow() {
    ThrowingWindowShadow.throwOnWindowAccess = true
    val window = AccessibilityWindowInfo.obtain()

    assertNull(AccessibilityWindowInfoUtils.getRoot(window))
    assertNull(AccessibilityWindowInfoUtils.getRootWithoutPrefetch(window))
    assertNull(AccessibilityWindowInfoUtils.getAnchor(window))
    assertNotNull(AccessibilityWindowInfoUtils.toStringShort(window))
  }

  @Test
  fun rootWithoutPrefetchIsTheWindowsRoot() {
    val window = AccessibilityWindowInfo.obtain()
    val root = AccessibilityNodeInfo.obtain()
    root.packageName = "com.example.app"
    Shadow.extract<ShadowAccessibilityWindowInfo>(window).setRoot(root)

    assertEquals(
      "com.example.app",
      AccessibilityWindowInfoUtils.getRootWithoutPrefetch(window)?.packageName,
    )
    assertNull(AccessibilityWindowInfoUtils.getRootWithoutPrefetch(null))
  }

  @Test
  fun eventHelpersReturnNothingForAnEventWithoutASource() {
    val unsealed = AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)

    assertNull(AccessibilityEventUtils.getSource(unsealed))
    assertEquals(
      AccessibilityWindowInfoUtils.WINDOW_ID_NONE,
      AccessibilityEventUtils.getWindowId(unsealed),
    )
    assertEquals(
      AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE,
      AccessibilityEventUtils.getWindowType(unsealed),
    )
    assertFalse(AccessibilityEventUtils.hasSourceNode(unsealed))
  }
}
