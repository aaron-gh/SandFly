package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;

/** An item on the screen after the focused one, shown on the other rows of a multi-line display. */
public final class FollowingItem {
  private final CharSequence text;
  @Nullable private final AccessibilityNodeInfoCompat node;

  public FollowingItem(CharSequence text, @Nullable AccessibilityNodeInfoCompat node) {
    this.text = text;
    this.node = node;
  }

  public CharSequence text() {
    return text;
  }

  @Nullable
  public AccessibilityNodeInfoCompat node() {
    return node;
  }
}
