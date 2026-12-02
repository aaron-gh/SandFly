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

import android.app.Activity
import android.view.View
import androidx.appcompat.app.AlertDialog
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HideOwnWindowTest {
  @Test
  fun hiddenWindow_staysVisibleToInputAndAccessibility() {
    val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
    activity.setTheme(androidx.appcompat.R.style.Theme_AppCompat)
    val dialog = AlertDialog.Builder(activity).setTitle("Menu").setMessage("Item").create()
    dialog.show()

    DimScreenActor.hideOwnWindow(dialog.window)

    val window = dialog.window!!
    // A window with alpha 0 gets no input focus and no touches.
    assertEquals(1f, window.attributes.alpha)
    // Accessibility skips views with alpha 0.
    assertEquals(1f, window.decorView.alpha)
    assertEquals(View.LAYER_TYPE_HARDWARE, window.decorView.layerType)
  }
}
