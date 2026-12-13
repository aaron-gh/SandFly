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

package io.github.aaron_gh.sandfly.screenreader.report

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.report.ProblemReportFragment.Companion.missingFieldsMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProblemReportMissingFieldsTest {
  @Test
  fun namesTheMissingField() {
    assertEquals(R.string.problem_report_missing_title, missingFieldsMessage(true, false))
    assertEquals(R.string.problem_report_missing_description, missingFieldsMessage(false, true))
    assertEquals(R.string.problem_report_missing_fields, missingFieldsMessage(true, true))
    assertNull(missingFieldsMessage(false, false))
  }
}
