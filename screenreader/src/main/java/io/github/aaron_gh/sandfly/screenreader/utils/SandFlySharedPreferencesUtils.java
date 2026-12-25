package io.github.aaron_gh.sandfly.screenreader.utils;

import org.checkerframework.checker.nullness.qual.Nullable;

/** Utility methods for interacting with {@link SharedPreferences} objects in TalkBack. */
public final class SandFlySharedPreferencesUtils {
  private static final String TAG = "SandFlySharedPreferencesUtils";

  private static final String PREFIX_CONCATENATOR = "|";

  public static String getKeyForKeyComboCode(@Nullable String keyPrefix, String key) {
    return getPrefixedKey(keyPrefix, key) + PREFIX_CONCATENATOR + "key_combo_code";
  }

  // TODO: b/370662049 - Remove `isBrowseModeFlagElabned` when deprecating the classic keymap.
  public static String getKeyForTriggerModifierUsed(
      @Nullable String keyPrefix, String key, boolean isBrowseModeFlagElabned) {
    return isBrowseModeFlagElabned
        ? getPrefixedKey(keyPrefix, key) + PREFIX_CONCATENATOR + "trigger_modifier_used"
        : getPrefixedKey(keyPrefix, key) + PREFIX_CONCATENATOR + "always_use_trigger_modifier";
  }

  private static String getPrefixedKey(@Nullable String keyPrefix, String key) {
    if (keyPrefix == null) {
      return key;
    } else {
      return keyPrefix + PREFIX_CONCATENATOR + key;
    }
  }

  private SandFlySharedPreferencesUtils() {}
}
