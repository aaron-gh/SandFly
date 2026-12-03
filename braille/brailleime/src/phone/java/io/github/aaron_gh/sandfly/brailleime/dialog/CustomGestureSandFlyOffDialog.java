package io.github.aaron_gh.sandfly.brailleime.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.ContextThemeWrapper;
import io.github.aaron_gh.sandfly.brailleime.R;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;

/** Custom braille keyboard when TalkBack is off dialog. */
public class CustomGestureSandFlyOffDialog extends CommonDialog {

  /** A callback to notify its client. */
  public interface ButtonClickListener {
    void onLaunchSettings();
  }

  private final Context context;
  private final ButtonClickListener callback;

  public CustomGestureSandFlyOffDialog(Context context, ButtonClickListener callback) {
    this.context = context;
    this.callback = callback;
  }

  @Override
  protected Dialog makeDialog() {
    A11yAlertDialogWrapper.Builder dialogBuilder =
        A11yAlertDialogWrapper.materialDialogBuilder(
                new ContextThemeWrapper(context, R.style.A11yAlertDialogCustomViewTheme))
            .setTitle(R.string.sandfly_off_custom_gestures_dialog_title)
            .setMessage(R.string.sandfly_off_custom_gestures_dialog_message)
            .setPositiveButton(
                R.string.sandfly_off_custom_gestures_dialog_positive_button,
                (dialogInterface, i) -> callback.onLaunchSettings())
            .setNegativeButton(android.R.string.cancel, null);
    return dialogBuilder.create().getDialog();
  }
}
