/*
 * Copyright (C) 2023 Google Inc.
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
package io.github.aaron_gh.sandfly.screenreader.compositor.hint.xr;

import android.content.Context;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.hint.LongClickableHint;

/** Provides usage hints for long-clickable nodes. */
public class LongClickableHintForXR extends LongClickableHint {

  private static final String TAG = "LongClickableHintForXR";

  public LongClickableHintForXR(Context context, GlobalVariables globalVariables) {
    super(context, globalVariables);
  }

  @Override
  protected CharSequence getLongClickGestureHint() {
    return context.getString(R.string.value_single_tap_xr);
  }
}
