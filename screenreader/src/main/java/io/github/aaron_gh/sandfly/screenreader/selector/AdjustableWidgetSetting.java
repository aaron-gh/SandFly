package io.github.aaron_gh.sandfly.screenreader.selector;

import static io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor.NUMBER_PICKER_FILTER_FOR_ADJUST;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.ADJUSTABLE_WIDGET;

import android.content.Context;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.ContextualSetting;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;

/** Contextual setting for adjustable widgets, like a TimePicker or SeekBar. */
public class AdjustableWidgetSetting implements ContextualSetting {

  @Override
  public Setting getSetting() {
    return ADJUSTABLE_WIDGET;
  }

  @Override
  public boolean isNodeSupportSetting(Context context, AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return false;
    }

    AccessibilityNodeInfoCompat adjustableNode =
        AccessibilityNodeInfoUtils.getMatchingAncestor(node, NUMBER_PICKER_FILTER_FOR_ADJUST);

    return (Role.getRole(node) == Role.ROLE_SEEK_CONTROL) || (adjustableNode != null);
  }
}
