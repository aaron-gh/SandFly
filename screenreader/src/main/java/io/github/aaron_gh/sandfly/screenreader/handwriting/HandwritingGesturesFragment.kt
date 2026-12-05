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
package io.github.aaron_gh.sandfly.screenreader.handwriting

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment

/**
 * Typing > Handwriting keyboard gestures: the action of each gesture of the handwriting keyboard,
 * which reads them as it opens.
 */
class HandwritingGesturesFragment : SandFlyBaseFragment(R.xml.handwriting_gestures_preferences) {
  public override fun getTitle(): CharSequence = getText(R.string.title_pref_handwriting_gestures)
}
