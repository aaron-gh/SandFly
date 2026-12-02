package io.github.aaron_gh.sandfly.utils;

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.DiagnosticOverlayUtils.DiagnosticType;

/** Interface for appending logs to controller */
public interface DiagnosticOverlayController {

  /**
   * Receives and appends the category of {@link DiagnosticType} and related debugging objects
   * {@code args}
   */
  void appendLog(@DiagnosticType Integer diagnosticInfo, AccessibilityNodeInfoCompat node);

  void appendLog(@DiagnosticType Integer diagnosticInfo, AccessibilityNode node);

  /** Whether the reasons that nodes don't take focus are being collected. */
  default boolean collectsNodes() {
    return true;
  }
}
