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

package com.google.android.accessibility.talkback.actor

import android.accessibilityservice.AccessibilityService
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemActionPerformerTest {
  @Test
  fun screensThatOpenOverTheMenu_closeIt() {
    for (id in
      listOf(
        AccessibilityService.GLOBAL_ACTION_HOME,
        AccessibilityService.GLOBAL_ACTION_RECENTS,
        AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS,
        AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS,
        AccessibilityService.GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS,
        SystemActionPerformer.GLOBAL_ACTION_SYSTEM_NOTIFICATIONS,
        SystemActionPerformer.GLOBAL_ACTION_SYSTEM_QUICK_SETTINGS,
        SystemActionPerformer.GLOBAL_ACTION_SYSTEM_OVERVIEW,
      )) {
      assertTrue("action $id", SystemActionPerformer.opensOtherScreen(id))
    }
  }

  @Test
  fun actionsInTheCurrentScreen_keepTheMenu() {
    for (id in
      listOf(
        AccessibilityService.GLOBAL_ACTION_BACK,
        AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT,
        AccessibilityService.GLOBAL_ACTION_DPAD_UP,
        AccessibilityService.GLOBAL_ACTION_DPAD_CENTER,
        SystemActionPerformer.GLOBAL_ACTION_KEYCODE_HEADSETHOOK,
      )) {
      assertFalse("action $id", SystemActionPerformer.opensOtherScreen(id))
    }
  }
}
