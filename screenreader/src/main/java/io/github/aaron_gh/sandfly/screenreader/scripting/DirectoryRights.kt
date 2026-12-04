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

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.screenreader.R

/** The agreement before every upload to the SandFly directory. */
object DirectoryRights {
  /** Runs [upload] once the person agrees that they have the right to distribute what they upload. */
  fun confirm(fragment: Fragment, upload: () -> Unit) {
    if (!fragment.isAdded) return
    AlertDialog.Builder(fragment.requireContext())
      .setTitle(R.string.directory_upload)
      .setMessage(R.string.directory_rights_message)
      .setPositiveButton(R.string.directory_rights_agree) { _, _ -> upload() }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }
}
