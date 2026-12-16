package io.github.aaron_gh.sandfly.screenreader.braille;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityService.SoftKeyboardController;
import android.annotation.SuppressLint;
import android.text.TextUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.KeyboardUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;

/** Utility class for TalkBack functions related to braille functions interaction. */
public class SandFlyForBrailleUtils {

  /** Enables the braille keyboard on Android 13 and later. Returns whether it was enabled. */
  @CanIgnoreReturnValue
  @SuppressLint("NewApi")
  public static boolean setBrailleKeyboardEnabled(AccessibilityService service) {
    if (!FeatureSupport.supportEnableDisableIme()) {
      return false;
    }
    String id =
        KeyboardUtils.getImeId(
            service,
            AccessibilityServiceCompatUtils.Constants.BRAILLE_KEYBOARD,
            /* enabledOnly= */ false);
    if (TextUtils.isEmpty(id)) {
      return false;
    }
    return service.getSoftKeyboardController().setInputMethodEnabled(id, /* enabled= */ true)
        == SoftKeyboardController.ENABLE_IME_SUCCESS;
  }

  /**
   * Returns the ID of the braille keyboard if it is enabled, enabling it first on Android 13 and
   * later, or an empty string.
   */
  public static String enabledBrailleKeyboardId(AccessibilityService service) {
    String id =
        KeyboardUtils.getImeId(
            service,
            AccessibilityServiceCompatUtils.Constants.BRAILLE_KEYBOARD,
            /* enabledOnly= */ true);
    if (TextUtils.isEmpty(id) && setBrailleKeyboardEnabled(service)) {
      id =
          KeyboardUtils.getImeId(
              service,
              AccessibilityServiceCompatUtils.Constants.BRAILLE_KEYBOARD,
              /* enabledOnly= */ false);
    }
    return id;
  }
}
