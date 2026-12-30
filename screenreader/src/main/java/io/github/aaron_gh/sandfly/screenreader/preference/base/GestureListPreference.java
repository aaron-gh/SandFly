/*
 * Copyright (C) 2020 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.preference.base;

import static io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity.FRAGMENT_ARGS;
import static io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity.FRAGMENT_NAME;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.AttributeSet;
import androidx.annotation.IntDef;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceDialogFragmentCompat;
import androidx.preference.PreferenceFragmentCompat;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteDialogPreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity.SandFlySubSettings;
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableList;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

/**
 * A {@link DialogPreference} which contains a list for all TalkBack supported actions. It works
 * with {@link GesturePreferenceFragmentCompat} to provide a customized dialog for gesture setting.
 *
 * <p><b>Use {@link #createDialogFragment()} to create the dialog fragment.<b/>
 */
public final class GestureListPreference extends AccessibilitySuiteDialogPreference {
  private static final String TAG = "GestureListPreference";

  /** Type of view style for the action list. */
  @IntDef({TYPE_TITLE, TYPE_ACTION_ITEM, TYPE_GROUP})
  @Retention(RetentionPolicy.SOURCE)
  private @interface ActionViewType {}

  /** A category of actions. */
  static final int TYPE_TITLE = 0;

  /** A supported action. */
  static final int TYPE_ACTION_ITEM = 1;

  /**
   * A group of the actions of a category, such as one script's commands in Scripts. The actions
   * after it, up to the next title or group, are in the group.
   */
  static final int TYPE_GROUP = 2;

  // Every item in the page, contains titles and actions.
  private ImmutableList<ActionItem> items;
  private String initialValue;
  // A customized summary which is used when the preference is in disable state
  @Nullable private String summaryWhenDisabled;
  // The gesture's key and command as the Gestures screen defines them, before useKey() points the
  // row at the gesture layout and set in use.
  @Nullable private String baseKey;
  @Nullable private String sandFlyDefault;
  // In a gesture profile: the command that the gesture runs without the profile.
  @Nullable private String commandWithoutProfile;

  public GestureListPreference(Context context, AttributeSet attributeSet) {
    super(context, attributeSet);
    // Change preference title to multi-line style.
    setSingleLineTitle(false);
  }

  /** Creates the preference for [key], which runs [defaultValue]'s command until changed. */
  public GestureListPreference(
      Context context, String key, CharSequence title, String defaultValue) {
    super(context);
    setKey(key);
    setTitle(title);
    setSingleLineTitle(false);
    initialValue = defaultValue;
  }

  /**
   * Shows the list of commands for {@code preference} from {@code fragment}: a dialog where the
   * form factor has one, otherwise a screen of its own.
   */
  public static void showCommandList(
      PreferenceFragmentCompat fragment, GestureListPreference preference) {
    Fragment dialog = preference.createDialogFragment();
    if (dialog instanceof PreferenceDialogFragmentCompat dialogFragment) {
      dialogFragment.setTargetFragment(fragment, 0);
      dialogFragment.show(fragment.getParentFragmentManager(), preference.getKey());
      return;
    }
    Intent intent = new Intent(fragment.getContext(), SandFlySubSettings.class);
    intent.putExtra(FRAGMENT_NAME, GesturePreferenceFragmentCompat.class.getCanonicalName());
    intent.putExtra(
        FRAGMENT_ARGS, GesturePreferenceFragmentCompat.createBundleForFragmentArguments(preference));
    fragment.startActivity(intent);
  }

  @Override
  public CharSequence getSummary() {
    return getCurrentActionText();
  }

  @Override
  protected Object onGetDefaultValue(TypedArray a, int index) {
    initialValue = a.getString(index);
    return initialValue;
  }

  /** Shows the command the preference runs now, after it changed elsewhere. */
  public void refresh() {
    notifyChanged();
  }

  /** Updates the summary of preference to default value. */
  void updateSummaryToDefaultValue() {
    String actionString = GestureShortcutMapping.getActionString(getContext(), initialValue);
    setSummary(actionString);
  }

  /**
   * Creates a fragment to show the available action items for this gesture preference. The style of
   * this fragment is subject to the form factor.
   *
   * <p>The base classes for the {@link GesturePreferenceFragmentCompat} are as follows:
   *
   * <ul>
   *   <li>Handset: {@link androidx.preference.PreferenceDialogFragmentCompat}
   *   <li>Auto: {@link androidx.preference.PreferenceDialogFragmentCompat}
   *   <li>Wear: {@link androidx.preference.PreferenceFragmentCompat}
   * </ul>
   */
  public GesturePreferenceFragmentCompat createDialogFragment() {
    return GesturePreferenceFragmentCompat.create(this);
  }

  /** Returns all commands by category, as {@link Commands} lists them. */
  public ActionItem[] getActionItems() {
    populateActionItems();
    return items.toArray(new ActionItem[items.size()]);
  }

  /** The setter of the preference value. */
  public void setValue(String value) {
    save(getContext(), getKey(), value);
  }

  /**
   * Makes the gesture of preference key {@code key} run the command {@code value}, in its gesture
   * profile for a row of a profile's screen, in Quick Tasks for a row of the Quick Tasks screen, and
   * in its app for a row of an app's screen in Gestures in apps.
   */
  public static void save(Context context, String key, String value) {
    SharedPreferences sharedPreferences = SharedPreferencesUtils.getSharedPreferences(context);
    if (!GestureProfiles.setRowValue(sharedPreferences, key, value)
        && !QuickTasks.setRowValue(context, sharedPreferences, key, value)
        && !AppGestures.setRowValue(context, sharedPreferences, key, value)) {
      sharedPreferences.edit().putString(key, value).apply();
    }
  }

  /** The setter of the summary for disabled case. */
  public void setSummaryWhenDisabled(String summary) {
    summaryWhenDisabled = summary;
  }

  /**
   * Returns the current value of the preference. For example, "READ_FROM_TOP" if the preference is
   * pointed to the action "Read from top".
   */
  public String getCurrentValue() {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(getContext());
    @Nullable String profileValue = GestureProfiles.rowValue(prefs, getKey());
    if (profileValue != null) {
      return profileValue;
    }
    @Nullable String quickTaskValue = QuickTasks.rowValue(getContext(), prefs, getKey());
    if (quickTaskValue != null) {
      return quickTaskValue;
    }
    @Nullable String appValue = AppGestures.rowValue(prefs, getKey());
    if (appValue != null) {
      return appValue;
    }
    String targetValue = prefs.getString(getKey(), initialValue);

    // returns "TALKBACK_BREAKOUT" if targetText is "LOCAL_BREAKOUT"
    if (TextUtils.equals(
        targetValue, getContext().getString(R.string.shortcut_value_local_breakout))) {
      return getContext().getString(R.string.shortcut_value_sandfly_breakout);
    }
    // returns "SHOW_CUSTOM_ACTIONS" if targetText is "EDITING"
    if (TextUtils.equals(targetValue, getContext().getString(R.string.shortcut_value_editing))) {
      return getContext().getString(R.string.shortcut_value_show_custom_actions);
    }

    return targetValue;
  }

  public String getDefaultValue() {
    return initialValue;
  }

  /** Returns the gesture's preference key without a gesture layout or set. */
  public String getBaseKey() {
    return baseKey != null ? baseKey : getKey();
  }

  /**
   * Returns the gesture's preference key without a gesture layout, set or profile, also for a row
   * of a gesture profile's screen, of an app's screen in Gestures in apps or of Quick Tasks.
   */
  public String getGestureKey() {
    String key = getKey();
    @Nullable String rowGesture = GestureProfiles.rowGestureKey(key);
    if (rowGesture == null) {
      rowGesture = AppGestures.rowGestureKey(key);
    }
    if (rowGesture == null) {
      rowGesture = QuickTasks.rowGestureKey(key);
    }
    return TextUtils.isEmpty(rowGesture) ? getBaseKey() : rowGesture;
  }

  /** Returns the command the gesture runs until changed with SandFly's gestures. */
  public String getSandFlyDefault() {
    return sandFlyDefault != null ? sandFlyDefault : initialValue;
  }

  /**
   * Points the row at {@code key}, the gesture's key in the gesture layout and set in use, where it
   * runs {@code defaultValue} until changed.
   */
  public void useKey(String key, String defaultValue) {
    if (baseKey == null) {
      baseKey = getKey();
      sandFlyDefault = initialValue;
    }
    setKey(key);
    initialValue = defaultValue;
    notifyChanged();
  }

  /**
   * In a gesture profile or on an app's screen in Gestures in apps: sets the command that the
   * gesture runs without the profile or outside the app.
   */
  public void setCommandWithoutProfile(String command) {
    commandWithoutProfile = command;
    notifyChanged();
  }

  /**
   * Returns Default, with the command that the gesture runs without the profile, or Not in Quick
   * Tasks on the Quick Tasks screen.
   */
  private String defaultText() {
    Context context = getContext();
    if (QuickTasks.isRowKey(getKey())) {
      return context.getString(R.string.quick_tasks_not_included);
    }
    if (commandWithoutProfile == null) {
      return context.getString(R.string.gesture_profile_default);
    }
    @Nullable String label = Commands.label(context, commandWithoutProfile);
    return context.getString(
        R.string.gesture_profile_default_command,
        (label != null) ? label : context.getString(R.string.shortcut_unassigned));
  }

  /** Returns the text of the action for the current preference value. */
  private String getCurrentActionText() {
    if (!isEnabled() && summaryWhenDisabled != null) {
      return summaryWhenDisabled;
    }
    String value = getCurrentValue();
    if (TextUtils.equals(value, GestureProfiles.DEFAULT_VALUE)) {
      return defaultText();
    }
    if (TextUtils.equals(value, getContext().getString(R.string.shortcut_value_unassigned))) {
      return getContext().getResources().getString(R.string.shortcut_unassigned);
    }
    @Nullable String label = Commands.label(getContext(), value);
    if (label != null) {
      return label;
    }
    LogUtils.w(TAG, "%s - Can't find the value from supported action list.", getTitle());
    return getContext().getResources().getString(R.string.shortcut_unassigned);
  }

  /**
   * Returns the text of the Default row, or null when the preference isn't a row of a gesture
   * profile, of the Quick Tasks screen or of an app's screen and the list has no Default row.
   */
  @Nullable
  String getDefaultRowText() {
    return GestureProfiles.isRowKey(getKey())
            || QuickTasks.isRowKey(getKey())
            || AppGestures.isRowKey(getKey())
        ? defaultText()
        : null;
  }

  private void populateActionItems() {
    items = buildActionItems(getContext(), getDefaultRowText());
  }

  /**
   * Lists the commands by category, as {@link Commands} lists them, after a Default row with {@code
   * defaultRowText} when that isn't null.
   */
  static ImmutableList<ActionItem> buildActionItems(
      Context context, @Nullable String defaultRowText) {
    ImmutableList.Builder<ActionItem> builder = ImmutableList.builder();
    if (defaultRowText != null) {
      builder.add(new ActionItem(defaultRowText, GestureProfiles.DEFAULT_VALUE, TYPE_ACTION_ITEM));
    }
    builder.add(
        new ActionItem(
            context.getResources().getString(R.string.shortcut_unassigned),
            context.getResources().getString(R.string.shortcut_value_unassigned),
            TYPE_ACTION_ITEM));
    for (Commands.Category category : Commands.categories(context)) {
      addCategory(context, builder, category);
    }
    return builder.build();
  }

  /**
   * Adds the title of {@code category}, then its commands, after the title of their group in a
   * category with groups, such as Scripts.
   */
  private static void addCategory(
      Context context, ImmutableList.Builder<ActionItem> builder, Commands.Category category) {
    builder.add(new ActionItem(context.getString(category.getTitleRes()), TYPE_TITLE));
    List<Commands.GroupCommands> groups = category.getGroups();
    if (groups.isEmpty()) {
      for (Commands.Command command : category.getCommands()) {
        builder.add(new ActionItem(command.getLabel(), command.getValue(), TYPE_ACTION_ITEM));
      }
      return;
    }
    for (Commands.GroupCommands group : groups) {
      builder.add(new ActionItem(group.getGroup().getTitle(), TYPE_GROUP));
      for (Commands.Command command : group.getCommands()) {
        builder.add(
            new ActionItem(
                command.getLabelInGroup(),
                command.getValue(),
                TYPE_ACTION_ITEM,
                command.getLabel()));
      }
    }
  }

  /**
   * Lists the choices of a script's command setting: the script's own choices, given by {@code
   * choiceLabels} and {@code choiceValues}, then Unassigned, with an empty value, then the commands
   * of {@code categories}.
   */
  public static ImmutableList<ActionItem> buildCommandSettingItems(
      Context context,
      String[] choiceLabels,
      String[] choiceValues,
      List<Commands.Category> categories) {
    ImmutableList.Builder<ActionItem> builder = ImmutableList.builder();
    for (int i = 0; i < Math.min(choiceLabels.length, choiceValues.length); i++) {
      builder.add(new ActionItem(choiceLabels[i], choiceValues[i], TYPE_ACTION_ITEM));
    }
    builder.add(
        new ActionItem(
            context.getString(R.string.shortcut_unassigned), /* value= */ "", TYPE_ACTION_ITEM));
    for (Commands.Category category : categories) {
      addCategory(context, builder, category);
    }
    return builder.build();
  }

  /**
   * Represents a TalkBack action item. It implements {@link Parcelable} to pass the value by
   * arguments of a fragment.
   */
  public static final class ActionItem implements Parcelable {
    public static final Parcelable.Creator<ActionItem> CREATOR =
        new Parcelable.Creator<ActionItem>() {
          @Override
          public ActionItem createFromParcel(Parcel in) {
            String text = in.readString();
            String value = in.readString();
            int viewType = in.readInt();
            String fullText = in.readString();
            return new ActionItem(text, value, viewType, fullText);
          }

          @Override
          public ActionItem[] newArray(int size) {
            return new ActionItem[size];
          }
        };

    private static final String ACTION_NO_VALUE = "";
    final String text;
    final String value;
    @ActionViewType final int viewType;

    // The name of the action outside its group, such as "Script name: command", for search.
    final String fullText;

    ActionItem(String text, @ActionViewType int viewType) {
      this(text, ACTION_NO_VALUE, viewType);
    }

    ActionItem(String text, String value, @ActionViewType int viewType) {
      this(text, value, viewType, text);
    }

    ActionItem(String text, String value, @ActionViewType int viewType, String fullText) {
      this.text = text;
      this.value = value;
      this.viewType = viewType;
      this.fullText = fullText;
    }

    @Override
    public int describeContents() {
      return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
      dest.writeString(text);
      dest.writeString(value);
      dest.writeInt(viewType);
      dest.writeString(fullText);
    }

    private static ImmutableList<ActionItem> createItemsFromArray(String[] texts, String[] values) {
      if (texts.length != values.length) {
        LogUtils.e(TAG, "createItemsFromArray : Length doesn't match.");
        return ImmutableList.of();
      }

      if (texts.length == 0) {
        LogUtils.e(TAG, "createItemsFromArray : Empty array");
        return ImmutableList.of();
      }

      ImmutableList.Builder<ActionItem> listBuilder = ImmutableList.builder();
      for (int i = 0; i < texts.length; ++i) {
        listBuilder.add(new ActionItem(texts[i], values[i], TYPE_ACTION_ITEM));
      }
      return listBuilder.build();
    }

    @Override
    public String toString() {
      return "ActionItem={ "
          + StringBuilderUtils.joinFields(
              StringBuilderUtils.optionalText("title", text),
              StringBuilderUtils.optionalText("value", value),
              StringBuilderUtils.optionalInt("viewType", viewType, /* defaultValue= */ -1))
          + "}";
    }
  }
}
