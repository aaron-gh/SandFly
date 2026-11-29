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

package com.google.android.accessibility.utils.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.android.accessibility.utils.Performance.EventId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Issue #325: Copy last spoken phrase copies the text before speech processing. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CopyableTextTest {
  private static FeedbackItem item(String spoken) {
    FeedbackItem item = new FeedbackItem((EventId) null);
    item.addFragment(new FeedbackFragment(spoken, null));
    return item;
  }

  @Test
  public void textBeforeProcessing_isCopied() {
    FeedbackItem item = item("Note: first second");
    item.setTextBeforeProcessing("first\nsecond");
    assertEquals("first\nsecond", SpeechControllerImpl.copyableText(item).toString());
  }

  @Test
  public void withoutTextBeforeProcessing_spokenTextIsCopied() {
    assertEquals("spoken", SpeechControllerImpl.copyableText(item("spoken")).toString());
  }

  @Test
  public void copy_keepsTextBeforeProcessing() {
    FeedbackItem item = item("spoken");
    item.setTextBeforeProcessing("shown");
    assertEquals("shown", new FeedbackItem(item).getTextBeforeProcessing().toString());
  }

  @Test
  public void removeFlag_clearsOnlyThatFlag() {
    FeedbackItem item = item("spoken");
    item.addFlag(FeedbackItem.FLAG_SKIP_DUPLICATE | FeedbackItem.FLAG_NO_HISTORY);
    FeedbackItem copy = new FeedbackItem(item);
    copy.removeFlag(FeedbackItem.FLAG_SKIP_DUPLICATE);
    assertFalse(copy.hasFlag(FeedbackItem.FLAG_SKIP_DUPLICATE));
    assertTrue(copy.hasFlag(FeedbackItem.FLAG_NO_HISTORY));
    assertTrue(item.hasFlag(FeedbackItem.FLAG_SKIP_DUPLICATE));
  }
}
