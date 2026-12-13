/*
 * Copyright (C) 2022 Google Inc.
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
package io.github.aaron_gh.sandfly.screenreader.compositor;

import static io.github.aaron_gh.sandfly.utils.Role.ROLE_TEXT_ENTRY_KEY;

import android.content.Context;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch;
import java.util.List;
import java.util.Locale;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Utils class that provides common methods that provide accessibility information by {@link
 * AccessibilityEvent} for compositor event feedback output.
 */
public final class AccessibilityEventFeedbackUtils {

  private static final String TAG = "AccessibilityEventFeedbackUtils";

  private AccessibilityEventFeedbackUtils() {}

  /** Returns the content description by the a11y event. */
  public static CharSequence getEventContentDescription(AccessibilityEvent event, Locale locale) {
    CharSequence eventContentDescription = event.getContentDescription();
    /**
     * Wrap the text with user preferred locale changed using language switcher, with an exception
     * for all talkback created events. As talkback text is always in the system language.
     */
    if (PackageManagerUtils.isSandFlyPackage(event.getPackageName())) {
      return (eventContentDescription == null) ? "" : eventContentDescription;
    }
    // Note: the locale doesn't override any LocaleSpan that is already attached to the
    // description. It marks only the text without one, and speech still finds other languages in
    // that text unless the locale is the one chosen from the language menu (GitHub #404).
    return (eventContentDescription == null)
        ? ""
        : LanguageSwitch.markDefaultLanguage(eventContentDescription, locale);
  }

  /** Returns event aggregate text by the a11y event. */
  public static CharSequence getEventAggregateText(AccessibilityEvent event, Locale locale) {
    CharSequence eventText = AccessibilityEventUtils.getEventAggregateText(event);
    /**
     * Wrap the text with user preferred locale changed using language switcher, with an exception
     * for all talkback created events. As talkback text is always in the system language.
     */
    if (PackageManagerUtils.isSandFlyPackage(event.getPackageName())) {
      return (eventText == null) ? "" : eventText;
    }
    return (eventText == null) ? "" : LanguageSwitch.markDefaultLanguage(eventText, locale);
  }

  /**
   * Returns the content description or event aggregate text by the a11y event. If the content
   * description is empty, it fallbacks to return the event aggregate text.
   */
  public static CharSequence getEventContentDescriptionOrEventAggregateText(
      AccessibilityEvent event, Locale locale) {
    CharSequence contentDescription = getEventContentDescription(event, locale);
    return TextUtils.isEmpty(contentDescription)
        ? getEventAggregateText(event, locale)
        : contentDescription;
  }

  /**
   * Returns the event text by the a11y event. The index in the event text list represents the
   * priority of the text.
   */
  static CharSequence getEventTextFromArrayString(
      AccessibilityEvent event, int index, Locale locale) {
    List<CharSequence> texts = event.getText();
    CharSequence eventText = (texts == null || texts.isEmpty()) ? null : texts.get(index);

    // Wrap the text with user preferred locale changed using language switcher, with an exception
    // for all talkback created events. As talkback text is always in the system language.
    if (PackageManagerUtils.isSandFlyPackage(event.getPackageName())) {
      return (eventText == null) ? "" : eventText;
    }
    return (eventText == null) ? "" : LanguageSwitch.markDefaultLanguage(eventText, locale);
  }

  /**
   * Returns the page index count of a focused pager page, which is left out when container element
   * positions are turned off.
   */
  public static CharSequence getFocusedPagerPageIndexCount(
      @Nullable AccessibilityEvent event, Context context, GlobalVariables globalVariables) {
    if (!globalVariables.getSpeakCollectionInfo()) {
      return "";
    }
    return getPagerIndexCount(event, context, globalVariables);
  }

  /**
   * Returns the page index count. Spoken after a pager scrolls, when Always speak number of list
   * items is on.
   */
  public static CharSequence getPagerIndexCount(
      @Nullable AccessibilityEvent event, Context context, GlobalVariables globalVariables) {
    // Describing the focused node without an event, such as for lift to type.
    if (event == null) {
      return "";
    }
    int fromIndex = event.getFromIndex();
    int itemCount = event.getItemCount();
    if (fromIndex >= 0 && itemCount > 0) {
      // Omit title if page is focused, because page-title will be announced for focus-event.
      CharSequence pageTitle =
          AccessibilityNodeInfoUtils.getSelectedPageTitle(
              AccessibilityEventUtils.sourceCompat(event));
      if (!TextUtils.isEmpty(pageTitle) && !globalVariables.focusIsPage()) {
        return CompositorUtils.joinCharSequences(
            pageTitle,
            context.getString(
                R.string.template_viewpager_index_count_short, fromIndex + 1, itemCount));
      } else {
        return context.getString(R.string.template_viewpager_index_count, fromIndex + 1, itemCount);
      }
    }
    return "";
  }

  /** Whether the event is related to keyboard key. */
  public static boolean isEventRelatedToKeyboardKey(@Nullable AccessibilityEvent event) {
    if (event == null) {
      return false;
    }
    AccessibilityNodeInfo node = AccessibilityEventUtils.getSource(event);
    return node != null
        && node.getWindow() != null
        && node.getWindow().getType() == AccessibilityWindowInfoCompat.TYPE_INPUT_METHOD
        && Role.getRole(node) == ROLE_TEXT_ENTRY_KEY;
  }
}
