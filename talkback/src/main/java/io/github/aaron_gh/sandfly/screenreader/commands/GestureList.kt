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

package com.google.android.accessibility.talkback.commands

/** What the List gestures and List gestures in this app commands show. */
object GestureList {

  /**
   * A gesture of the Gestures screen: [baseKey], its key without gesture layout or set, its name,
   * and [value], the command it runs.
   */
  data class Gesture(val baseKey: String, val name: CharSequence, val value: String)

  /** A category of the Gestures screen, such as One finger, with its gestures. */
  data class Section(val title: CharSequence, val gestures: List<Gesture>)

  /**
   * The gestures of [sections] that run a command, with [profile], the gestures of the gesture
   * profile in use by base key, before the commands of the Gestures screen. Gestures that run no
   * command, [unassigned], and sections left without gestures are left out.
   */
  fun inUse(
    sections: List<Section>,
    profile: Map<String, String>?,
    unassigned: String,
  ): List<Section> =
    sections.mapNotNull { section ->
      val gestures =
        section.gestures.mapNotNull { gesture ->
          val value = profile?.get(gesture.baseKey) ?: gesture.value
          if (value.isEmpty() || value == unassigned) null else gesture.copy(value = value)
        }
      if (gestures.isEmpty()) null else Section(section.title, gestures)
    }

  /**
   * The gestures of [sections] that [app], the gestures of an app by base key, gives a command of
   * its own, also one set to run no command, in the order of [sections].
   */
  fun inApp(sections: List<Section>, app: Map<String, String>): List<Section> =
    sections.mapNotNull { section ->
      val gestures =
        section.gestures.mapNotNull { gesture ->
          app[gesture.baseKey]?.let { gesture.copy(value = it) }
        }
      if (gestures.isEmpty()) null else Section(section.title, gestures)
    }
}
