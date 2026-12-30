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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.ValueSteps
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Gestures > Gesture profiles: sets of gestures that run other commands while the profile is in
 * use, before gestures in apps, scripts and the Gestures screen. A gesture a profile leaves out
 * runs what it runs without the profile. Each gesture is named by its preference key on the
 * Gestures screen, without a gesture set, and the command by its value. Default, with ID "", is no
 * profile.
 */
object GestureProfiles {

  const val KEY = "pref_gesture_profiles"

  /** The ID of the profile in use, or "" for Default. */
  const val ACTIVE_KEY = "pref_gesture_profile"

  /** Starts the value of the command that changes to a profile. It must never change once released. */
  private const val PREFIX = "GESTURE_PROFILE:"

  /**
   * The value of Default in the list of commands of a profile's gesture: the gesture runs what it
   * runs without the profile. It is never saved.
   */
  const val DEFAULT_VALUE = "GESTURE_PROFILE_DEFAULT"

  /** Starts the key of a gesture's row on a profile's screen. */
  private const val ROW_PREFIX = "gesture_profile_row:"

  private const val SWIPES_BEFORE_LIFT = "swipesBeforeLift"

  private const val SWIPE_HOLD_ON_LIFT = "swipeHoldOnLift"

  private const val HELD_TOUCH_EXPLORES = "heldTouchExplores"

  private const val TWO_FINGER_SWIPES = "twoFingerSwipes"

  /** A gesture profile: its name and what each of its gestures runs. */
  /**
   * A gesture profile. [swipesBeforeLift] is whether swipes run before the finger lifts, and
   * [swipeHoldOnLift] whether its swipe and hold gestures run after the finger lifts, and
   * [heldTouchExplores] whether the rest of the touch explores after its gestures that run before
   * lifting, and [twoFingerSwipes] whether SandFly handles two-finger swipes; null follows Default.
   */
  data class Profile(
    val id: String,
    val name: String,
    val gestures: Map<String, String>,
    val swipesBeforeLift: Boolean? = null,
    val swipeHoldOnLift: Boolean? = null,
    val heldTouchExplores: Boolean? = null,
    val twoFingerSwipes: Boolean? = null,
  )

  @Volatile private var profiles: List<Profile> = emptyList()

  // The gestures of the profile in use, or null for Default.
  @Volatile private var active: Map<String, String>? = null

  // Whether swipe and hold gestures run after the finger lifts in the profile in use, or null when
  // Default decides.
  @Volatile private var activeSwipeHoldOnLift: Boolean? = null

  // Whether the rest of the touch explores after gestures that run before lifting in the profile in
  // use, or null when Default decides.
  @Volatile private var activeHeldTouchExplores: Boolean? = null

  // Whether SandFly handles two-finger swipes in the profile in use, or null when Default decides.
  @Volatile private var activeTwoFingerSwipes: Boolean? = null

  @JvmStatic
  fun load(prefs: SharedPreferences) {
    val read = read(prefs)
    profiles = read
    val id = prefs.getString(ACTIVE_KEY, "").orEmpty()
    val profile = read.firstOrNull { it.id == id }
    active = profile?.gestures
    activeSwipeHoldOnLift = profile?.swipeHoldOnLift
    activeHeldTouchExplores = profile?.heldTouchExplores
    activeTwoFingerSwipes = profile?.twoFingerSwipes
  }

  /**
   * Whether swipe and hold gestures run after the finger lifts in the profile in use, or null when
   * Default's switch decides, also for Default itself.
   */
  @JvmStatic fun activeSwipeHoldOnLift(): Boolean? = activeSwipeHoldOnLift

  /**
   * Whether the rest of the touch explores after gestures that run before lifting in the profile in
   * use, or null when Default's switch decides, also for Default itself.
   */
  @JvmStatic fun activeHeldTouchExplores(): Boolean? = activeHeldTouchExplores

  /**
   * Whether SandFly handles two-finger swipes in the profile in use, or null when Default's switch
   * decides, also for Default itself.
   */
  @JvmStatic fun activeTwoFingerSwipes(): Boolean? = activeTwoFingerSwipes

  /**
   * Returns the command that the gesture of preference key [gestureKey] runs in the profile in
   * use, or null when it runs what it runs without the profile.
   */
  @JvmStatic
  fun action(gestureKey: String?): String? {
    if (gestureKey == null) return null
    return active?.get(gestureKey)
  }

  /** Whether any profile gives the gesture of preference key [gestureKey] a command. */
  @JvmStatic
  fun usesGesture(gestureKey: String): Boolean = profiles.any { gestureKey in it.gestures }

  /**
   * Whether swipes run before the finger lifts in the profile in use, or null when Default's switch
   * decides, also for Default itself.
   */
  @JvmStatic
  fun activeSwipesBeforeLift(prefs: SharedPreferences): Boolean? {
    val id = prefs.getString(ACTIVE_KEY, "").orEmpty()
    if (id.isEmpty()) return null
    return read(prefs).firstOrNull { it.id == id }?.swipesBeforeLift
  }

  /** Whether there is a profile to change to besides Default. */
  @JvmStatic fun hasProfiles(): Boolean = profiles.isNotEmpty()

  /** The ID of the profile in use, or "" for Default, also when the profile was deleted. */
  @JvmStatic
  fun activeId(prefs: SharedPreferences): String {
    val id = prefs.getString(ACTIVE_KEY, "").orEmpty()
    return if (read(prefs).any { it.id == id }) id else ""
  }

  /**
   * Starts using the profile [id], or Default for "", and returns its name to speak, or null when
   * there is no such profile.
   */
  @JvmStatic
  fun select(context: Context, prefs: SharedPreferences, id: String): String? {
    val all = read(prefs)
    val profile = all.firstOrNull { it.id == id }
    if (id.isNotEmpty() && profile == null) return null
    prefs.edit().putString(ACTIVE_KEY, id).apply()
    // The service reloads it from the preference too, but the next gesture may come first.
    profiles = all
    active = profile?.gestures
    GestureConfiguration.setSwipesBeforeLift(SwipesBeforeLift.isOn(context))
    return profile?.name ?: context.getString(R.string.gesture_profile_default)
  }

  /**
   * The ID of the profile after or before the one in use, with Default first, as [ValueSteps]
   * goes.
   */
  @JvmStatic
  fun adjacentId(prefs: SharedPreferences, next: Boolean): String {
    val ids = listOf("") + read(prefs).map { it.id }
    val index = ids.indexOf(activeId(prefs))
    return ids[ValueSteps.step(index, ids.size, next)]
  }

  /** The IDs and names of Default and each profile, in order. */
  @JvmStatic
  fun choices(context: Context, prefs: SharedPreferences): List<Pair<String, String>> =
    listOf("" to context.getString(R.string.gesture_profile_default)) +
      read(prefs).map { it.id to it.name }

  /** Returns the command that changes to the profile [id], or to Default for "". */
  @JvmStatic fun valueOf(id: String): String = PREFIX + id

  /** Returns whether [value] is a command that changes profile. */
  @JvmStatic fun isAction(value: String?): Boolean = value != null && value.startsWith(PREFIX)

  /** Returns the ID of the profile that the command [value] changes to. */
  @JvmStatic fun idOf(value: String): String = value.removePrefix(PREFIX)

  /**
   * Returns the name of the command [value], or null when it isn't one of these commands or its
   * profile was deleted.
   */
  @JvmStatic
  fun label(context: Context, prefs: SharedPreferences, value: String?): String? =
    profileName(context, prefs, value)?.let {
      context.getString(R.string.shortcut_use_gesture_profile, it)
    }

  /**
   * Returns the name of the profile that the command [value] changes to, or Default, or null when
   * it isn't one of these commands or its profile was deleted.
   */
  @JvmStatic
  fun profileName(context: Context, prefs: SharedPreferences, value: String?): String? {
    if (!isAction(value)) return null
    val id = idOf(value!!)
    return if (id.isEmpty()) context.getString(R.string.gesture_profile_default)
    else read(prefs).firstOrNull { it.id == id }?.name
  }

  /** Returns the key of the row for the gesture of preference key [gestureKey] in profile [id]. */
  @JvmStatic fun rowKey(id: String, gestureKey: String): String = "$ROW_PREFIX$id:$gestureKey"

  /** Returns whether [key] is the key of a gesture's row on a profile's screen. */
  @JvmStatic fun isRowKey(key: String?): Boolean = key != null && key.startsWith(ROW_PREFIX)

  /**
   * Returns the command that the gesture of row [key] runs in its profile, [DEFAULT_VALUE] when the
   * profile leaves it out, or null when [key] isn't a row's key or the profile was deleted.
   */
  @JvmStatic
  fun rowValue(prefs: SharedPreferences, key: String?): String? {
    val (id, gestureKey) = parseRowKey(key) ?: return null
    val profile = read(prefs).firstOrNull { it.id == id } ?: return null
    return profile.gestures[gestureKey] ?: DEFAULT_VALUE
  }

  /**
   * Makes the gesture of row [key] run [value] in its profile, or what it runs without the profile
   * for [DEFAULT_VALUE]. Returns false when [key] isn't a row's key.
   */
  @JvmStatic
  fun setRowValue(prefs: SharedPreferences, key: String?, value: String): Boolean {
    val (id, gestureKey) = parseRowKey(key) ?: return false
    write(
      prefs,
      read(prefs).map {
        if (it.id != id) it
        else if (value == DEFAULT_VALUE) it.copy(gestures = it.gestures - gestureKey)
        else it.copy(gestures = it.gestures + (gestureKey to value))
      },
    )
    return true
  }

  /**
   * Returns the preference key of the gesture of row [key] of a profile's screen, or null when
   * [key] isn't a row's key.
   */
  @JvmStatic fun rowGestureKey(key: String?): String? = parseRowKey(key)?.second

  private fun parseRowKey(key: String?): Pair<String, String>? {
    if (!isRowKey(key)) return null
    val rest = key!!.removePrefix(ROW_PREFIX)
    val colon = rest.indexOf(':')
    if (colon <= 0 || colon == rest.length - 1) return null
    return rest.substring(0, colon) to rest.substring(colon + 1)
  }

  /** Returns a new profile's ID. */
  fun newId(): String = UUID.randomUUID().toString()

  @JvmStatic
  fun read(prefs: SharedPreferences): List<Profile> = fromJson(prefs.getString(KEY, null))

  @JvmStatic
  fun write(prefs: SharedPreferences, profiles: List<Profile>) {
    prefs.edit().putString(KEY, toJson(profiles)).apply()
  }

  fun fromJson(json: String?): List<Profile> {
    if (json.isNullOrEmpty()) return emptyList()
    return try {
      val array = JSONArray(json)
      (0 until array.length()).mapNotNull { index ->
        val profile = array.optJSONObject(index) ?: return@mapNotNull null
        val id = profile.optString("id")
        if (id.isEmpty()) return@mapNotNull null
        val gestures = profile.optJSONObject("gestures") ?: JSONObject()
        Profile(
          id,
          profile.optString("name", id),
          gestures.keys().asSequence().associateWith { gestures.getString(it) },
          if (profile.has(SWIPES_BEFORE_LIFT)) profile.optBoolean(SWIPES_BEFORE_LIFT) else null,
          if (profile.has(SWIPE_HOLD_ON_LIFT)) profile.optBoolean(SWIPE_HOLD_ON_LIFT) else null,
          if (profile.has(HELD_TOUCH_EXPLORES)) profile.optBoolean(HELD_TOUCH_EXPLORES) else null,
          if (profile.has(TWO_FINGER_SWIPES)) profile.optBoolean(TWO_FINGER_SWIPES) else null,
        )
      }
    } catch (e: JSONException) {
      emptyList()
    }
  }

  fun toJson(profiles: List<Profile>): String {
    val array = JSONArray()
    for (profile in profiles) {
      val gestures = JSONObject()
      profile.gestures.forEach { (key, value) -> gestures.put(key, value) }
      val json =
        JSONObject().put("id", profile.id).put("name", profile.name).put("gestures", gestures)
      profile.swipesBeforeLift?.let { json.put(SWIPES_BEFORE_LIFT, it) }
      profile.swipeHoldOnLift?.let { json.put(SWIPE_HOLD_ON_LIFT, it) }
      profile.heldTouchExplores?.let { json.put(HELD_TOUCH_EXPLORES, it) }
      profile.twoFingerSwipes?.let { json.put(TWO_FINGER_SWIPES, it) }
      array.put(json)
    }
    return array.toString()
  }
}
