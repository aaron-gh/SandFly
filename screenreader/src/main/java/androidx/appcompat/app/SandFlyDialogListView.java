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

package androidx.appcompat.app;

import android.content.Context;
import android.util.AttributeSet;
import androidx.annotation.Nullable;

/**
 * The list of SandFly's list dialogs (res/layout/abc_select_dialog_material.xml replaces
 * AppCompat's). It is in this package because {@link AlertController}, which casts the list to
 * {@link AlertController.RecycleListView}, is package-private.
 *
 * <p>Outside touch mode, such as with a hardware keyboard, a ListView keeps a selected row: the
 * checked row, or the first. Each layout puts that row back on screen, which undoes a scroll by
 * the screen reader. After its first layout this list drops that selection, keeping the rows where
 * they are. Arrow keys select a row again.
 */
public class SandFlyDialogListView extends AlertController.RecycleListView {

  private boolean laidOut;

  public SandFlyDialogListView(Context context) {
    super(context);
  }

  public SandFlyDialogListView(Context context, @Nullable AttributeSet attrs) {
    super(context, attrs);
  }

  @Override
  protected void onAttachedToWindow() {
    super.onAttachedToWindow();
    laidOut = false;
  }

  @Override
  protected void onLayout(boolean changed, int l, int t, int r, int b) {
    super.onLayout(changed, l, t, r, b);
    if (laidOut) {
      return;
    }
    laidOut = true;
    post(
        () -> {
          if (isAttachedToWindow()
              && !isInTouchMode()
              && getSelectedItemPosition() != INVALID_POSITION) {
            // Entering touch mode clears the selection and lays out again from the first row shown.
            onTouchModeChanged(true);
          }
        });
  }
}
