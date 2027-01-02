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

package io.github.aaron_gh.sandfly.screenreader.preference.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.ViewCompat;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;
import androidx.preference.PreferenceViewHolder;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySeekBarPreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteListPreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteSwitchPreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech;
import io.github.aaron_gh.sandfly.utils.output.SessionEqualizer;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Output;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Preset;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.SavedPreset;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Target;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Values;
import io.github.aaron_gh.sandfly.utils.output.SpeechOutput;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles;
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The voice effects of SandFly default or of one voice profile: a switch, a list of outputs and
 * Bluetooth devices with a switch that gives the chosen one effects of its own, a preset list,
 * buttons that save the bands and effects as a preset and rename, delete, export or import saved
 * presets, Export to file, Share and Import from file, a list per effect, and a slider per equalizer
 * band. The presets, files, effects and bands are those of the chosen output or device, and are
 * hidden while it has none of its own. Saved presets are shared by SandFly default and every voice
 * profile.
 */
public class SpeechEqualizerFragment extends SandFlyBaseFragment {

  /** The ID of the profile whose equalizer to show, or empty for SandFly default. */
  static final String ARG_PROFILE_ID = "profile_id";

  private static final String CUSTOM = "custom";

  // Starts the preset list's value of a saved preset, followed by its name.
  private static final String SAVED_PREFIX = "saved:";

  private static final String STATE_OUTPUT = "output";

  // Starts the output list's value of a Bluetooth device, followed by its name.
  private static final String DEVICE_PREFIX = "device:";

  private SharedPreferences prefs;
  private String id = "";
  private @Nullable ListPreference presetPref;
  private @Nullable AccessibilitySuiteSwitchPreference onPref;
  private @Nullable ListPreference outputPref;
  private @Nullable AccessibilitySuiteSwitchPreference separatePref;
  // The output or Bluetooth device whose effects the screen shows and changes.
  private Target target = Target.of(Output.ALL);
  // The preferences hidden while the output or device has no effects of its own.
  private final List<Preference> outputEffects = new ArrayList<>();
  private @Nullable Preference savedPresetsPref;
  private final List<BandPreference> bands = new ArrayList<>();
  private final List<ListPreference> effects = new ArrayList<>();
  // Set while this screen saves the gains, whose sliders already show them.
  private boolean saving;

  // Export to file and Share write the effects of the chosen output or device, or of a saved
  // preset; Import
  // from file replaces them, or adds a saved preset. Registered while the screen is created.
  private final VoiceEffectsFileLauncher files =
      new VoiceEffectsFileLauncher(this, () -> id, () -> target, this::askToSaveImportedPreset);

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_speech_equalizer);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    Context context = requireContext();
    prefs = SharedPreferencesUtils.getSharedPreferences(context);
    Bundle args = getArguments();
    id = (args == null) ? "" : args.getString(ARG_PROFILE_ID, "");
    // SandFly's settings are in device protected storage; see VoiceProfileFragment.
    getPreferenceManager().setStorageDeviceProtected();
    PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
    setPreferenceScreen(screen);
    if (!id.isEmpty() && !VoiceProfiles.ids(prefs).contains(id)) {
      return;
    }

    // Bound to the setting itself, so the service sees each change.
    onPref = new AccessibilitySuiteSwitchPreference(context);
    onPref.setKey(SpeechEqualizer.onKey(id));
    onPref.setDefaultValue(true);
    onPref.setTitle(R.string.title_pref_speech_equalizer_on);
    onPref.setIconSpaceReserved(false);
    screen.addPreference(onPref);

    target =
        SpeechEqualizer.effectsTarget(
            prefs, id, SpeechOutput.current(), SpeechOutput.currentDevice());
    if (savedInstanceState != null) {
      Target saved = targetOf(savedInstanceState.getString(STATE_OUTPUT));
      if (saved != null) {
        target = saved;
      }
    }
    outputPref = new AccessibilitySuiteListPreference(context);
    outputPref.setKey("speech_equalizer_output");
    outputPref.setPersistent(false);
    outputPref.setTitle(R.string.title_pref_speech_equalizer_output);
    outputPref.setDialogTitle(R.string.title_pref_speech_equalizer_output);
    outputPref.setIconSpaceReserved(false);
    outputPref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          Target chosen = targetOf((String) newValue);
          if (chosen != null) {
            target = chosen;
            update();
          }
          return false;
        });
    screen.addPreference(outputPref);

    separatePref = new AccessibilitySuiteSwitchPreference(context);
    separatePref.setKey("speech_equalizer_output_separate");
    separatePref.setPersistent(false);
    separatePref.setTitle(R.string.title_pref_speech_equalizer_output_separate);
    separatePref.setIconSpaceReserved(false);
    separatePref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          if (target.getOutput() != Output.ALL) {
            SpeechEqualizer.setSeparate(prefs, id, target, (Boolean) newValue);
            update();
          }
          return false;
        });
    screen.addPreference(separatePref);

    presetPref = new AccessibilitySuiteListPreference(context);
    presetPref.setKey("speech_equalizer_preset");
    presetPref.setPersistent(false);
    presetPref.setTitle(R.string.title_pref_speech_equalizer_preset);
    presetPref.setDialogTitle(R.string.title_pref_speech_equalizer_preset);
    presetPref.setIconSpaceReserved(false);
    presetPref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          String value = (String) newValue;
          Preset preset = SpeechEqualizer.presetFor(value);
          Values values = null;
          if (preset != null) {
            values = preset.equalizerValues();
          } else if (value.startsWith(SAVED_PREFIX)) {
            SavedPreset saved =
                SpeechEqualizer.savedPresetNamed(
                    SpeechEqualizer.readPresets(prefs), value.substring(SAVED_PREFIX.length()));
            if (saved != null) {
              values = saved.getValues();
            }
          }
          if (values != null) {
            SpeechEqualizer.save(prefs, id, values, target);
            update();
          }
          return false;
        });
    screen.addPreference(presetPref);
    outputEffects.add(presetPref);

    Preference savePresetPref = new AccessibilitySuitePreference(context);
    savePresetPref.setKey("speech_equalizer_save_preset");
    savePresetPref.setPersistent(false);
    savePresetPref.setTitle(R.string.title_pref_speech_equalizer_save_preset);
    savePresetPref.setIconSpaceReserved(false);
    savePresetPref.setOnPreferenceClickListener(
        preference -> {
          askToSavePreset();
          return true;
        });
    screen.addPreference(savePresetPref);
    outputEffects.add(savePresetPref);

    savedPresetsPref = new AccessibilitySuitePreference(context);
    savedPresetsPref.setKey("speech_equalizer_saved_presets");
    savedPresetsPref.setPersistent(false);
    savedPresetsPref.setTitle(R.string.title_pref_speech_equalizer_saved_presets);
    savedPresetsPref.setIconSpaceReserved(false);
    savedPresetsPref.setOnPreferenceClickListener(
        preference -> {
          showSavedPresets();
          return true;
        });
    screen.addPreference(savedPresetsPref);

    if (ItemFileLauncher.isAvailable()) {
      Preference exportPref = new AccessibilitySuitePreference(context);
      exportPref.setKey("speech_equalizer_export");
      exportPref.setPersistent(false);
      exportPref.setTitle(R.string.item_file_export);
      exportPref.setIconSpaceReserved(false);
      exportPref.setOnPreferenceClickListener(
          preference -> {
            files.export(
                getString(R.string.title_pref_speech_equalizer)
                    + " - "
                    + targetName(requireContext(), target),
                SpeechEqualizer.readValues(prefs, id, target));
            return true;
          });
      screen.addPreference(exportPref);
      outputEffects.add(exportPref);

      Preference sharePref = new AccessibilitySuitePreference(context);
      sharePref.setKey("speech_equalizer_share");
      sharePref.setPersistent(false);
      sharePref.setTitle(R.string.script_share);
      sharePref.setIconSpaceReserved(false);
      sharePref.setOnPreferenceClickListener(
          preference -> {
            files.share(
                getString(R.string.title_pref_speech_equalizer)
                    + " - "
                    + targetName(requireContext(), target),
                SpeechEqualizer.readValues(prefs, id, target));
            return true;
          });
      screen.addPreference(sharePref);
      outputEffects.add(sharePref);

      Preference importPref = new AccessibilitySuitePreference(context);
      importPref.setKey("speech_equalizer_import");
      importPref.setPersistent(false);
      importPref.setTitle(R.string.item_file_import);
      importPref.setIconSpaceReserved(false);
      importPref.setOnPreferenceClickListener(
          preference -> {
            files.importFile();
            return true;
          });
      screen.addPreference(importPref);
      outputEffects.add(importPref);
    }

    int[] effectTitles = {
      R.string.title_pref_speech_effect_bass_compression,
      R.string.title_pref_speech_effect_voice_compression,
      R.string.title_pref_speech_effect_treble_compression
    };
    CharSequence[] levelNames = {
      context.getString(R.string.speech_equalizer_off),
      context.getString(R.string.speech_effect_low),
      context.getString(R.string.speech_effect_medium),
      context.getString(R.string.speech_effect_high)
    };
    CharSequence[] levelValues = new CharSequence[SpeechEqualizer.MAX_EFFECT_LEVEL + 1];
    for (int level = 0; level < levelValues.length; level++) {
      levelValues[level] = String.valueOf(level);
    }
    for (int i = 0; i < SpeechEqualizer.EFFECTS; i++) {
      int effect = i;
      ListPreference list = new AccessibilitySuiteListPreference(context);
      list.setKey("speech_effect_" + i);
      list.setPersistent(false);
      list.setTitle(effectTitles[i]);
      list.setDialogTitle(effectTitles[i]);
      list.setEntries(levelNames);
      list.setEntryValues(levelValues);
      list.setSummary("%s");
      list.setIconSpaceReserved(false);
      list.setOnPreferenceChangeListener(
          (preference, newValue) -> {
            Values before = SpeechEqualizer.readValues(prefs, id, target);
            int[] levels = before.effects();
            levels[effect] = Integer.parseInt((String) newValue);
            Values after = new Values(before.gains(), levels);
            saving = true;
            try {
              SpeechEqualizer.save(prefs, id, after, target);
            } finally {
              saving = false;
            }
            updatePreset(after);
            return true;
          });
      screen.addPreference(list);
      effects.add(list);
      outputEffects.add(list);
    }

    PreferenceCategory bandsCategory = new PreferenceCategory(context);
    bandsCategory.setKey("speech_equalizer_bands");
    bandsCategory.setTitle(R.string.title_pref_speech_equalizer_bands);
    bandsCategory.setIconSpaceReserved(false);
    screen.addPreference(bandsCategory);
    outputEffects.add(bandsCategory);
    for (int i = 0; i < SpeechEqualizer.BANDS; i++) {
      int band = i;
      BandPreference bar = new BandPreference(context);
      bar.setKey("speech_equalizer_band_" + i);
      bar.setPersistent(false);
      bar.setTitle(frequencyName(context, SpeechEqualizer.FREQUENCIES[i]));
      bar.setMin(-SpeechEqualizer.MAX_GAIN_DB);
      bar.setMax(SpeechEqualizer.MAX_GAIN_DB);
      bar.setShowSeekBarValue(true);
      bar.setIconSpaceReserved(false);
      bar.setOnPreferenceChangeListener(
          (preference, newValue) -> {
            Values before = SpeechEqualizer.readValues(prefs, id, target);
            int[] gains = before.gains();
            gains[band] = (Integer) newValue;
            Values after = new Values(gains, before.effects());
            saving = true;
            try {
              SpeechEqualizer.save(prefs, id, after, target);
            } finally {
              saving = false;
            }
            bar.describe((Integer) newValue);
            updatePreset(after);
            return true;
          });
      bandsCategory.addPreference(bar);
      bands.add(bar);
    }
  }

  // The Equalizer reading controls change the gains and the switch while the screen is open, and
  // presets are saved, renamed and deleted from this screen.
  private final OnSharedPreferenceChangeListener prefsListener =
      (sharedPrefs, key) -> {
        if (!saving
            && (TextUtils.equals(key, SpeechEqualizer.key(id, target.getOutput()))
                || TextUtils.equals(key, SpeechEqualizer.devicesKey(id))
                || (target.getOutput() != Output.ALL
                    && TextUtils.equals(
                        key, SpeechEqualizer.separateKey(id, target.getOutput())))
                || TextUtils.equals(key, SpeechEqualizer.onKey(id))
                || TextUtils.equals(key, SpeechEqualizer.PREF_PRESETS))) {
          update();
        }
      };

  @Override
  public void onSaveInstanceState(@NonNull Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString(STATE_OUTPUT, valueOf(target));
  }

  /** The output list's value for {@code target}. */
  private static String valueOf(Target target) {
    String device = target.getDevice();
    return (device == null) ? target.getOutput().name() : DEVICE_PREFIX + device;
  }

  /** The output or device of the output list's {@code value}, or null. */
  private static @Nullable Target targetOf(@Nullable String value) {
    if (value == null) {
      return null;
    }
    if (value.startsWith(DEVICE_PREFIX)) {
      String name = value.substring(DEVICE_PREFIX.length());
      return name.isEmpty() ? null : Target.device(name);
    }
    for (Output each : Output.values()) {
      if (each.name().equals(value)) {
        return Target.of(each);
      }
    }
    return null;
  }

  private static String outputName(Context context, Output output) {
    int resId =
        switch (output) {
          case ALL -> R.string.speech_equalizer_output_all;
          case SPEAKER -> R.string.speech_equalizer_output_speaker;
          case WIRED -> R.string.speech_equalizer_output_wired;
          case BLUETOOTH -> R.string.speech_equalizer_output_bluetooth;
        };
    return context.getString(resId);
  }

  /** The name of {@code target}: its Bluetooth device's, or its output's. */
  private static String targetName(Context context, Target target) {
    String device = target.getDevice();
    return (device == null) ? outputName(context, target.getOutput()) : device;
  }

  /**
   * Lists the outputs, then the Bluetooth devices connected now or with effects kept, the ones
   * speech plays on now marked as in use, shows the separate switch for one output or device, and
   * hides its effects while it has none of its own.
   */
  private void updateOutput() {
    if (outputPref == null || separatePref == null) {
      return;
    }
    Context context = requireContext();
    Output current = SpeechOutput.current();
    String currentDevice = SpeechOutput.currentDevice();
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> values = new ArrayList<>();
    for (Output each : Output.values()) {
      String name = outputName(context, each);
      entries.add(
          (each != Output.ALL && each == current)
              ? context.getString(R.string.speech_equalizer_output_in_use, name)
              : name);
      values.add(each.name());
    }
    // Sorted without regard to case, but names that differ only in case are listed apart, as
    // their effects are kept apart.
    TreeSet<String> devices =
        new TreeSet<>(
            String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder()));
    devices.addAll(SpeechEqualizer.deviceNames(prefs, id));
    devices.addAll(SpeechOutput.connectedBluetoothNames(context));
    if (target.getDevice() != null) {
      devices.add(target.getDevice());
    }
    for (String device : devices) {
      entries.add(
          (current == Output.BLUETOOTH && device.equals(currentDevice))
              ? context.getString(R.string.speech_equalizer_output_in_use, device)
              : device);
      values.add(DEVICE_PREFIX + device);
    }
    outputPref.setEntries(entries.toArray(new CharSequence[0]));
    outputPref.setEntryValues(values.toArray(new CharSequence[0]));
    outputPref.setValue(valueOf(target));
    outputPref.setSummary("%s");
    boolean separate = SpeechEqualizer.isSeparate(prefs, id, target);
    separatePref.setVisible(target.getOutput() != Output.ALL);
    separatePref.setChecked(separate);
    boolean shown = target.getOutput() == Output.ALL || separate;
    for (Preference preference : outputEffects) {
      preference.setVisible(shown);
    }
  }

  /** Marks the output in use again when speech moves to another output. */
  private final Runnable outputListener =
      () -> {
        if (isResumed()) {
          updateOutput();
        }
      };

  @Override
  public void onResume() {
    super.onResume();
    prefs.registerOnSharedPreferenceChangeListener(prefsListener);
    SpeechOutput.addListener(outputListener);
    // Speech checks the output only while an output has separate effects.
    SpeechOutput.recheckAll();
    update();
  }

  @Override
  public void onPause() {
    super.onPause();
    prefs.unregisterOnSharedPreferenceChangeListener(prefsListener);
    SpeechOutput.removeListener(outputListener);
  }

  private void update() {
    if (onPref != null) {
      onPref.setChecked(SpeechEqualizer.isOn(prefs, id));
    }
    updateOutput();
    Values values = SpeechEqualizer.readValues(prefs, id, target);
    int[] gains = values.gains();
    for (int i = 0; i < bands.size(); i++) {
      bands.get(i).setValue(gains[i]);
      bands.get(i).describe(gains[i]);
    }
    int[] levels = values.effects();
    for (int i = 0; i < effects.size(); i++) {
      effects.get(i).setValue(String.valueOf(levels[i]));
    }
    updatePreset(values);
  }

  /**
   * Lists the presets, then the saved presets, and Custom as well while the bands and effects are
   * no preset's.
   */
  private void updatePreset(Values equalizer) {
    if (presetPref == null) {
      return;
    }
    Context context = requireContext();
    List<SavedPreset> saved = SpeechEqualizer.readPresets(prefs);
    if (savedPresetsPref != null) {
      // Hidden with the presets while the output uses the effects of all outputs. Shown without
      // saved presets for Import from file.
      savedPresetsPref.setVisible(
          (!saved.isEmpty() || ItemFileLauncher.isAvailable())
              && (target.getOutput() == Output.ALL
                  || SpeechEqualizer.isSeparate(prefs, id, target)));
    }
    Preset current = SpeechEqualizer.presetOf(equalizer);
    SavedPreset currentSaved =
        (current == null) ? SpeechEqualizer.savedPresetOf(saved, equalizer) : null;
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> values = new ArrayList<>();
    for (Preset preset : Preset.values()) {
      entries.add(presetName(context, preset));
      values.add(preset.getValue());
    }
    for (SavedPreset preset : saved) {
      entries.add(preset.getName());
      values.add(SAVED_PREFIX + preset.getName());
    }
    String value;
    if (current != null) {
      value = current.getValue();
    } else if (currentSaved != null) {
      value = SAVED_PREFIX + currentSaved.getName();
    } else {
      entries.add(context.getString(R.string.speech_equalizer_custom));
      values.add(CUSTOM);
      value = CUSTOM;
    }
    presetPref.setEntries(entries.toArray(new CharSequence[0]));
    presetPref.setEntryValues(values.toArray(new CharSequence[0]));
    presetPref.setValue(value);
    presetPref.setSummary("%s");
  }

  /** Asks for a name, and saves the bands and effects as a preset with it. */
  private void askToSavePreset() {
    if (showIfPresetsFull(R.string.title_pref_speech_equalizer_save_preset)) {
      return;
    }
    askForPresetName(
        requireContext(),
        prefs,
        R.string.title_pref_speech_equalizer_save_preset,
        /* name= */ null,
        /* except= */ null,
        name -> {
          if (SpeechEqualizer.addPreset(
              prefs, name, SpeechEqualizer.readValues(prefs, id, target))) {
            announce(getString(R.string.speech_equalizer_preset_saved, name));
          }
        });
  }

  /**
   * Shows that no more presets can be saved, in a dialog titled {@code titleResId}, if so, and says
   * whether it did.
   */
  private boolean showIfPresetsFull(int titleResId) {
    if (SpeechEqualizer.readPresets(prefs).size() < SpeechEqualizer.MAX_SAVED_PRESETS) {
      return false;
    }
    new AlertDialog.Builder(requireContext())
        .setTitle(titleResId)
        .setMessage(R.string.speech_equalizer_presets_full)
        .setPositiveButton(android.R.string.ok, null)
        .show();
    return true;
  }

  /**
   * Lists the saved presets, to rename, delete or export one, followed by Import from file, which
   * adds one.
   */
  private void showSavedPresets() {
    List<SavedPreset> saved = SpeechEqualizer.readPresets(prefs);
    boolean withFiles = ItemFileLauncher.isAvailable();
    if (saved.isEmpty() && !withFiles) {
      return;
    }
    CharSequence[] items = new CharSequence[saved.size() + (withFiles ? 1 : 0)];
    for (int i = 0; i < saved.size(); i++) {
      items[i] = saved.get(i).getName();
    }
    if (withFiles) {
      items[saved.size()] = getString(R.string.item_file_import);
    }
    new AlertDialog.Builder(requireContext())
        .setTitle(R.string.title_pref_speech_equalizer_saved_presets)
        .setItems(
            items,
            (dialog, which) -> {
              if (which < saved.size()) {
                showPresetActions(saved.get(which).getName());
              } else if (!showIfPresetsFull(R.string.item_file_import)) {
                files.importPreset();
              }
            })
        .setNegativeButton(android.R.string.cancel, null)
        .show();
  }

  /** Offers Rename, Delete, Export to file and Share for the saved preset called {@code name}. */
  private void showPresetActions(String name) {
    List<CharSequence> actions = new ArrayList<>();
    actions.add(getString(R.string.speech_equalizer_preset_rename));
    actions.add(getString(R.string.speech_equalizer_preset_delete));
    if (ItemFileLauncher.isAvailable()) {
      actions.add(getString(R.string.item_file_export));
      actions.add(getString(R.string.script_share));
    }
    new AlertDialog.Builder(requireContext())
        .setTitle(name)
        .setItems(
            actions.toArray(new CharSequence[0]),
            (dialog, which) -> {
              if (which == 0) {
                askForPresetName(
                    requireContext(),
                    prefs,
                    R.string.speech_equalizer_preset_rename,
                    name,
                    /* except= */ name,
                    newName -> SpeechEqualizer.renamePreset(prefs, name, newName));
              } else if (which == 1) {
                confirmDeletePreset(name);
              } else {
                SavedPreset preset =
                    SpeechEqualizer.savedPresetNamed(SpeechEqualizer.readPresets(prefs), name);
                if (preset == null) {
                  return;
                }
                if (which == 2) {
                  files.export(name, preset.getValues());
                } else {
                  files.share(name, preset.getValues());
                }
              }
            })
        .setNegativeButton(android.R.string.cancel, null)
        .show();
  }

  /**
   * Asks for a name, starting with {@code name}, made from the file's name, and saves {@code
   * values}, read from a file, as a preset with it.
   */
  private void askToSaveImportedPreset(String name, Values values) {
    if (showIfPresetsFull(R.string.item_file_import)) {
      return;
    }
    askForPresetName(
        requireContext(),
        prefs,
        R.string.item_file_import,
        name.isEmpty() ? null : name,
        /* except= */ null,
        entered -> {
          if (SpeechEqualizer.addPreset(prefs, entered, values)) {
            announce(getString(R.string.speech_equalizer_preset_saved, entered));
          }
        });
  }

  private void confirmDeletePreset(String name) {
    new AlertDialog.Builder(requireContext())
        .setMessage(getString(R.string.speech_equalizer_preset_delete_confirm, name))
        .setPositiveButton(
            R.string.speech_equalizer_preset_delete,
            (dialog, which) -> {
              SpeechEqualizer.deletePreset(prefs, name);
              announce(getString(R.string.speech_equalizer_preset_deleted, name));
            })
        .setNegativeButton(android.R.string.cancel, null)
        .show();
  }

  /** Receives a name from {@link #askForPresetName}, never blank and never another preset's. */
  interface PresetNameListener {
    void onName(String name);
  }

  /**
   * Asks for the name of a preset, starting with {@code name}, or empty if null. OK can't be
   * pressed while the name is blank, a saved preset's other than {@code except}'s, a built-in
   * one's or Custom, and the field says when it is taken. Returns the dialog, which is shown.
   */
  static AlertDialog askForPresetName(
      Context context,
      SharedPreferences prefs,
      int titleResId,
      @Nullable String name,
      @Nullable String except,
      PresetNameListener listener) {
    EditText field = new KeyboardSafeEditText(context);
    field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    field.setSingleLine(true);
    field.setFilters(
        new InputFilter[] {new InputFilter.LengthFilter(SpeechEqualizer.MAX_PRESET_NAME_LENGTH)});
    field.setHint(R.string.speech_equalizer_preset_name);
    if (name != null) {
      field.setText(name);
      field.setSelection(field.length());
    }
    AlertDialog dialog =
        new AlertDialog.Builder(context)
            .setTitle(titleResId)
            .setView(VoiceProfilesFragment.padded(context, field))
            .setPositiveButton(
                android.R.string.ok,
                (shown, which) -> {
                  String entered = SpeechEqualizer.cleanPresetName(field.getText().toString());
                  if (!entered.isEmpty() && !isPresetNameTaken(context, prefs, entered, except)) {
                    listener.onName(entered);
                  }
                })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    Button ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
    Runnable check =
        () -> {
          String entered = SpeechEqualizer.cleanPresetName(field.getText().toString());
          boolean taken = !entered.isEmpty() && isPresetNameTaken(context, prefs, entered, except);
          ok.setEnabled(!entered.isEmpty() && !taken);
          field.setError(
              taken
                  ? context.getString(R.string.speech_equalizer_preset_name_taken, entered)
                  : null);
        };
    check.run();
    field.addTextChangedListener(
        new TextWatcher() {
          @Override
          public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

          @Override
          public void onTextChanged(CharSequence text, int start, int before, int count) {}

          @Override
          public void afterTextChanged(Editable text) {
            check.run();
          }
        });
    field.requestFocus();
    return dialog;
  }

  /**
   * Whether {@code name} is a saved preset's other than {@code except}'s, a built-in preset's or
   * Custom, ignoring case.
   */
  private static boolean isPresetNameTaken(
      Context context, SharedPreferences prefs, String name, @Nullable String except) {
    if (SpeechEqualizer.isPresetNameTaken(SpeechEqualizer.readPresets(prefs), name, except)) {
      return true;
    }
    if (name.equalsIgnoreCase(context.getString(R.string.speech_equalizer_custom))) {
      return true;
    }
    for (Preset preset : Preset.values()) {
      if (name.equalsIgnoreCase(presetName(context, preset))) {
        return true;
      }
    }
    return false;
  }

  private void announce(String text) {
    View view = getView();
    if (view != null) {
      view.announceForAccessibility(text);
    }
  }

  /**
   * What the equalizer of profile {@code profileId}, or of SandFly default if empty, is set to for
   * the output speech plays on, for the screen that opens it.
   */
  static String summary(Context context, SharedPreferences prefs, String profileId) {
    if (!SessionEqualizer.isAvailable()
        && !prefs.getBoolean(
            FailoverTextToSpeech.PREF_LOW_LATENCY_AUDIO_KEY,
            FailoverTextToSpeech.lowLatencyAudioDefault(context))) {
      return context.getString(R.string.summary_speech_equalizer_needs_low_latency);
    }
    if (!SpeechEqualizer.isOn(prefs, profileId)) {
      return context.getString(R.string.speech_equalizer_off);
    }
    Values values =
        SpeechEqualizer.readValues(
            prefs,
            profileId,
            SpeechEqualizer.effectsTarget(
                prefs, profileId, SpeechOutput.current(), SpeechOutput.currentDevice()));
    Preset preset = SpeechEqualizer.presetOf(values);
    if (preset != null) {
      return presetName(context, preset);
    }
    SavedPreset saved = SpeechEqualizer.savedPresetOf(SpeechEqualizer.readPresets(prefs), values);
    return (saved == null) ? context.getString(R.string.speech_equalizer_custom) : saved.getName();
  }

  static String presetName(Context context, Preset preset) {
    int resId =
        switch (preset) {
          case FLAT -> R.string.speech_equalizer_flat;
          case CLARITY -> R.string.speech_equalizer_clarity;
          case BASS_BOOST -> R.string.speech_equalizer_bass_boost;
          case BASS_CUT -> R.string.speech_equalizer_bass_cut;
          case TREBLE_BOOST -> R.string.speech_equalizer_treble_boost;
          case TREBLE_CUT -> R.string.speech_equalizer_treble_cut;
          case WARM -> R.string.speech_equalizer_warm;
          case REDUCE_HARSHNESS -> R.string.speech_equalizer_reduce_harshness;
          case REDUCE_SIBILANCE -> R.string.speech_equalizer_reduce_sibilance;
          case SMALL_SPEAKER -> R.string.speech_equalizer_small_speaker;
          case DEEP_BASS -> R.string.speech_equalizer_deep_bass;
        };
    return context.getString(resId);
  }

  private static String frequencyName(Context context, int hz) {
    NumberFormat format = NumberFormat.getInstance();
    return (hz >= 1000)
        ? context.getString(R.string.speech_equalizer_band_khz, format.format(hz / 1000.0))
        : context.getString(R.string.speech_equalizer_band_hz, format.format(hz));
  }

  /** A band's slider, which says its gain in dB. */
  private static final class BandPreference extends AccessibilitySeekBarPreference {
    private @Nullable SeekBar seekBar;

    BandPreference(@NonNull Context context) {
      super(context);
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
      super.onBindViewHolder(holder);
      seekBar = (SeekBar) holder.findViewById(androidx.preference.R.id.seekbar);
      describe(getValue());
    }

    void describe(int gain) {
      if (seekBar == null) {
        return;
      }
      String number =
          (gain > 0 ? "+" : "") + NumberFormat.getIntegerInstance().format(gain);
      ViewCompat.setStateDescription(
          seekBar, getContext().getString(R.string.speech_equalizer_gain_db, number));
    }
  }

  /** Opens the equalizer of profile {@code profileId}, or of SandFly default if empty. */
  static void setUp(Preference preference, String profileId) {
    preference.setFragment(SpeechEqualizerFragment.class.getName());
    preference.getExtras().putString(ARG_PROFILE_ID, profileId);
  }
}
