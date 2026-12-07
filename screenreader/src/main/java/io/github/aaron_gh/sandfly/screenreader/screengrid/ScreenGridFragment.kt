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

package io.github.aaron_gh.sandfly.screenreader.screengrid

import android.content.Context
import android.text.InputType
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.libraries.utils.device.ScreenUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.RowAction
import io.github.aaron_gh.sandfly.screenreader.placemarkers.PlaceMarkerNames
import io.github.aaron_gh.sandfly.screenreader.preference.base.AdvancedSettingFragment

/** Screen grid settings: the columns and rows of the grid, and the saved points. */
class ScreenGridFragment :
  AdvancedSettingFragment(R.xml.screen_grid_preferences, R.string.screen_grid_title)

/**
 * The saved points of the screen grid, by app, each with the name of its screen, when it has one,
 * and its position as a Tap at position step of a macro on this screen, to rename or delete it.
 * Points of every screen come first, then those of each screen together.
 */
class ScreenGridPointsFragment : NotificationCodeFragment(R.string.saved_points_title) {

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val apps =
      ScreenGridPoints.apps(context)
        .map { (packageName, points) -> Triple(packageName, PlaceMarkerNames.appName(context, packageName), points) }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.second })
    if (apps.isEmpty()) {
      screen.addPreference(
        Preference(context).apply {
          setTitle(R.string.saved_points_empty)
          isPersistent = false
          isSelectable = false
          isIconSpaceReserved = false
        }
      )
      return
    }
    val size = ScreenUtils.getRealScreenSize(context)
    for ((packageName, appName, points) in apps) {
      val category =
        PreferenceCategory(context).also {
          it.key = "app_$packageName"
          it.title = appName
          it.isIconSpaceReserved = false
          screen.addPreference(it)
        }
      val ordered =
        points.withIndex().sortedWith(
          compareBy(nullsFirst(String.CASE_INSENSITIVE_ORDER)) { it.value.screen?.let(PlaceMarkerNames::activityName) }
        )
      for ((index, point) in ordered) {
        val rename = { rename(context, packageName, index, point.name) }
        val delete = { delete(context, packageName, index) }
        val renameLabel = getString(R.string.voice_profile_rename)
        val deleteLabel = getString(R.string.confirm_delete)
        val position =
          getString(
            R.string.macro_step_tap_position_value,
            point.pixelX(size.x).toInt(),
            point.pixelY(size.y).toInt(),
          )
        val screenName = PlaceMarkerNames.activityName(point.screen)
        val summary =
          if (screenName == null) position
          else getString(R.string.quick_settings_cell_with_item, screenName, position)
        val row =
          category.action(
            point.name,
            summary,
            listOf(RowAction(renameLabel, rename), RowAction(deleteLabel, delete)),
          ) {
            choose(point.name, listOf(renameLabel, deleteLabel)) { if (it == 0) rename() else delete() }
          }
        // Rows are kept by their place, so that focus stays on the row of a deleted point.
        row.key = "point_${packageName}_$index"
      }
    }
  }

  private fun rename(context: Context, packageName: String, index: Int, name: String) {
    askText(getString(R.string.voice_profile_rename), text = name, inputType = InputType.TYPE_CLASS_TEXT) { text, _, _ ->
      if (text.isNotBlank()) {
        ScreenGridPoints.rename(context, packageName, index, text)
        rebuild()
      }
      null
    }
  }

  private fun delete(context: Context, packageName: String, index: Int) {
    ScreenGridPoints.remove(context, packageName, index)
    rebuild()
  }
}
