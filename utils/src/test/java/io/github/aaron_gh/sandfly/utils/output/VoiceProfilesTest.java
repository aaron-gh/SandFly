/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.utils.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceChoice;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import org.junit.After;
import org.junit.Test;

public class VoiceProfilesTest {
  private static final String DEFAULT = "Backtalk default";
  private static final IntFunction<String> NUMBERED = number -> "Profile " + number;

  private final FakePrefs prefs = new FakePrefs();

  @After
  public void noProfileInUse() {
    VoiceProfiles.setActive(null);
    VoiceProfiles.setDefaultVoice(VoiceChoice.ENGINE_DEFAULT);
  }

  private void moveReadingControl() {
    VoiceProfiles.moveReadingControl(
        prefs, "done", "shared", "voice", "selected", "OLD_VALUE", "NEW_VALUE");
  }

  private static final SpeechEqualizer.Target ALL =
      SpeechEqualizer.Target.of(SpeechEqualizer.Output.ALL);

  /** Saves {@code gains} for All outputs of profile {@code id}, keeping its effects. */
  private void saveGains(String id, int[] gains) {
    SpeechEqualizer.save(
        prefs,
        id,
        new SpeechEqualizer.Values(gains, SpeechEqualizer.readValues(prefs, id).effects()),
        ALL);
  }

  /** The gains of All outputs of profile {@code id}. */
  private int[] gains(String id) {
    return SpeechEqualizer.readValues(prefs, id).gains();
  }

  @Test
  public void readingControlKeepsBothForAnyoneWithAProfile() {
    create("Reading", "com.example.eloquence");
    prefs.values.put("shared", true);
    prefs.values.put("selected", "OLD_VALUE");

    moveReadingControl();

    assertEquals(true, prefs.values.get("voice"));
    assertEquals(true, prefs.values.get("shared"));
    assertEquals("NEW_VALUE", prefs.values.get("selected"));
    assertEquals(true, prefs.values.get("done"));
  }

  @Test
  public void readingControlKeepsAnotherSelectedControl() {
    create("Reading", "com.example.eloquence");
    prefs.values.put("shared", true);
    prefs.values.put("selected", "SPEECH_RATE");

    moveReadingControl();

    assertEquals(true, prefs.values.get("voice"));
    assertEquals("SPEECH_RATE", prefs.values.get("selected"));
  }

  @Test
  public void readingControlStaysSpeechEngineWithNoProfile() {
    prefs.values.put("shared", true);
    prefs.values.put("selected", "OLD_VALUE");

    moveReadingControl();

    assertEquals(true, prefs.values.get("shared"));
    assertNull(prefs.values.get("voice"));
    assertEquals("OLD_VALUE", prefs.values.get("selected"));
    assertEquals(true, prefs.values.get("done"));
  }

  @Test
  public void readingControlOffStaysOff() {
    create("Reading", "com.example.eloquence");
    prefs.values.put("shared", false);

    moveReadingControl();

    assertNull(prefs.values.get("voice"));
    assertEquals(false, prefs.values.get("shared"));
  }

  @Test
  public void readingControlMovesOnlyOnce() {
    prefs.values.put("shared", true);
    moveReadingControl();
    create("Reading", "com.example.eloquence");

    moveReadingControl();

    assertEquals(true, prefs.values.get("shared"));
    assertNull(prefs.values.get("voice"));
  }

  @Test
  public void readingControlSurvivesDamagedSettings() {
    create("Reading", "com.example.eloquence");
    prefs.values.put("shared", "yes");

    moveReadingControl();

    assertEquals("yes", prefs.values.get("shared"));
    assertNull(prefs.values.get("voice"));
    assertEquals(true, prefs.values.get("done"));
  }

  @Test
  public void defaultIsInUseWithNoProfiles() {
    assertTrue(VoiceProfiles.ids(prefs).isEmpty());
    assertEquals("", VoiceProfiles.activeId(prefs));
    assertNull(VoiceProfiles.readActive(prefs));
  }

  @Test
  public void createdProfilesKeepTheirSettingsAndOrder() {
    String first = create("Reading", "com.example.eloquence");
    String second = create("Fast", "com.google.android.tts");
    assertEquals(Arrays.asList(first, second), VoiceProfiles.ids(prefs));

    VoiceProfile profile = VoiceProfiles.read(prefs, second);
    assertEquals("Fast", profile.name());
    assertEquals("com.google.android.tts", profile.engine());
    assertEquals("", profile.language());
    assertEquals("", profile.voice());
    assertEquals(80, profile.volume());
    assertEquals(1.5f, profile.rate(), 0f);
    assertEquals(0.9f, profile.pitch(), 0f);
    assertTrue(profile.phrases());
  }

  @Test
  public void newIdsAreNeverReused() {
    String first = create("One", "e");
    String second = create("Two", "e");
    VoiceProfiles.delete(prefs, second);
    String third = create("Three", "e");
    assertFalse(third.equals(second) || third.equals(first));
  }

  @Test
  public void deletingTheProfileInUseGoesBackToTheDefault() {
    String id = create("Reading", "e");
    prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, id).apply();
    assertEquals(id, VoiceProfiles.readActive(prefs).id());

    VoiceProfiles.delete(prefs, id);
    assertTrue(VoiceProfiles.ids(prefs).isEmpty());
    assertNull(VoiceProfiles.readActive(prefs));
    assertNull(prefs.values.get(VoiceProfiles.key(id, VoiceProfiles.NAME)));
  }

  @Test
  public void googleNewerModelIsOffUntilSetAndDeletedWithTheProfile() {
    String id = create("Google", "com.google.android.tts");
    assertFalse(VoiceProfiles.keepsGoogleNewerModel(prefs, id));
    String key = VoiceProfiles.key(id, VoiceProfiles.GOOGLE_NEWER_MODEL);
    assertTrue(VoiceProfiles.isProfileKey(key));
    prefs.edit().putBoolean(key, true).apply();
    assertTrue(VoiceProfiles.keepsGoogleNewerModel(prefs, id));

    VoiceProfiles.delete(prefs, id);
    assertFalse(prefs.values.containsKey(key));
  }

  @Test
  public void adjacentProfilesWrapAroundThroughTheDefault() {
    assertEquals("", VoiceProfiles.adjacentId(prefs, /* isNext= */ true));

    String one = create("One", "e");
    String two = create("Two", "e");
    assertEquals(one, VoiceProfiles.adjacentId(prefs, /* isNext= */ true));
    assertEquals(two, VoiceProfiles.adjacentId(prefs, /* isNext= */ false));

    prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, two).apply();
    assertEquals("", VoiceProfiles.adjacentId(prefs, /* isNext= */ true));
    assertEquals(one, VoiceProfiles.adjacentId(prefs, /* isNext= */ false));
  }

  @Test
  public void orderKeepsEveryProfileOnce() {
    String one = create("One", "e");
    String two = create("Two", "e");
    String three = create("Three", "e");
    VoiceProfiles.setOrder(prefs, Arrays.asList(three, "99", one, three));
    assertEquals(Arrays.asList(three, one, two), VoiceProfiles.ids(prefs));
  }

  @Test
  public void damagedSettingsGiveDefaultsInsteadOfCrashing() {
    String id = create("Reading", "e");
    prefs.values.put(VoiceProfiles.key(id, VoiceProfiles.NAME), Boolean.TRUE);
    prefs.values.put(VoiceProfiles.key(id, VoiceProfiles.PHRASES), "yes");
    prefs.values.put(VoiceProfiles.key(id, VoiceProfiles.RATE), "NaN");
    prefs.values.put(VoiceProfiles.key(id, VoiceProfiles.PITCH), "0");
    prefs.values.put(VoiceProfiles.key(id, VoiceProfiles.VOLUME), "5000");
    prefs.values.put(VoiceProfiles.PREF_ACTIVE, 7);

    VoiceProfile profile = VoiceProfiles.read(prefs, id);
    assertEquals("", profile.name());
    assertFalse(profile.phrases());
    assertEquals(1f, profile.rate(), 0f);
    assertEquals(0.2f, profile.pitch(), 0f);
    assertEquals(100, profile.volume());
    assertEquals("", VoiceProfiles.activeId(prefs));
  }

  @Test
  public void blankNamesAreNeverSaved() {
    String id = create("Reading", "e");
    assertFalse(VoiceProfiles.rename(prefs, id, "", DEFAULT));
    assertFalse(VoiceProfiles.rename(prefs, id, "   ", DEFAULT));
    assertEquals("Reading", VoiceProfiles.read(prefs, id).name());
    assertTrue(VoiceProfiles.rename(prefs, id, "  Books ", DEFAULT));
    assertEquals("Books", VoiceProfiles.read(prefs, id).name());
  }

  @Test
  public void blankNamesGetNumberedNamesNoOtherProfileHas() {
    String blank = create("Reading", "e");
    create("Profile 1", "e");
    String otherBlank = create("Fast", "e");
    create("Profile 3", "e");
    prefs.values.put(VoiceProfiles.key(blank, VoiceProfiles.NAME), "");
    prefs.values.put(VoiceProfiles.key(otherBlank, VoiceProfiles.NAME), " ");

    Map<String, String> names = VoiceProfiles.names(prefs, DEFAULT, NUMBERED);
    assertEquals("Profile 2", names.get(blank));
    assertEquals("Profile 4", names.get(otherBlank));
    assertEquals("Profile 5", VoiceProfiles.unusedName(prefs, DEFAULT, NUMBERED));

    // Reading names doesn't save them; saveNames does.
    assertEquals("", VoiceProfiles.read(prefs, blank).name());
    VoiceProfiles.saveNames(prefs, DEFAULT, NUMBERED);
    assertEquals("Profile 2", VoiceProfiles.read(prefs, blank).name());
    assertEquals("Profile 4", VoiceProfiles.read(prefs, otherBlank).name());
  }

  @Test
  public void namesTakenByAnotherProfileOrTheDefaultAreRefused() {
    String reading = create("Reading", "e");
    String fast = create("Fast", "e");
    assertTrue(VoiceProfiles.isNameTaken(prefs, fast, " reading ", DEFAULT));
    assertTrue(VoiceProfiles.isNameTaken(prefs, "", "READING", DEFAULT));
    assertTrue(VoiceProfiles.isNameTaken(prefs, fast, "backtalk default", DEFAULT));
    assertFalse(VoiceProfiles.isNameTaken(prefs, reading, "Reading", DEFAULT));
    assertFalse(VoiceProfiles.isNameTaken(prefs, "", "Books", DEFAULT));

    assertFalse(VoiceProfiles.rename(prefs, fast, "Reading", DEFAULT));
    assertFalse(VoiceProfiles.rename(prefs, fast, "Backtalk Default", DEFAULT));
    assertEquals("Fast", VoiceProfiles.read(prefs, fast).name());
    assertTrue(VoiceProfiles.rename(prefs, reading, "READING", DEFAULT));
    assertEquals("READING", VoiceProfiles.read(prefs, reading).name());
  }

  @Test
  public void duplicateNamesGiveTheLowerProfileANameOfItsOwn() {
    String first = create("Reading", "e");
    String second = create("Fast", "e");
    String third = create("Calm", "e");
    prefs.values.put(VoiceProfiles.key(second, VoiceProfiles.NAME), "reading ");
    prefs.values.put(VoiceProfiles.key(third, VoiceProfiles.NAME), DEFAULT);

    Map<String, String> names = VoiceProfiles.names(prefs, DEFAULT, NUMBERED);
    assertEquals("Reading", names.get(first));
    assertEquals("Profile 1", names.get(second));
    assertEquals("Profile 2", names.get(third));
    VoiceProfiles.saveNames(prefs, DEFAULT, NUMBERED);
    assertEquals("Reading", VoiceProfiles.read(prefs, first).name());
    assertEquals("Profile 1", VoiceProfiles.read(prefs, second).name());
    assertEquals("Profile 2", VoiceProfiles.read(prefs, third).name());
  }

  @Test
  public void duplicateIdsCountOnce() {
    String first = create("Reading", "e");
    String second = create("Fast", "e");
    prefs.values.put(VoiceProfiles.PREF_IDS, first + "," + second + "," + first);
    assertEquals(Arrays.asList(first, second), VoiceProfiles.ids(prefs));

    VoiceProfiles.delete(prefs, first);
    assertEquals(Arrays.asList(second), VoiceProfiles.ids(prefs));
    assertEquals(second, prefs.values.get(VoiceProfiles.PREF_IDS));
  }

  @Test
  public void longNamesAreCut() {
    String id = create("x".repeat(500), "e");
    assertEquals(VoiceProfiles.MAX_NAME_LENGTH, VoiceProfiles.read(prefs, id).name().length());
  }

  @Test
  public void aMissingProfileInUseMeansTheDefault() {
    prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, "7").apply();
    assertEquals("", VoiceProfiles.activeId(prefs));
  }

  @Test
  public void allProfileSettingsAreProfileKeys() {
    assertTrue(VoiceProfiles.isProfileKey(VoiceProfiles.PREF_ACTIVE));
    assertTrue(VoiceProfiles.isProfileKey(VoiceProfiles.PREF_IDS));
    assertTrue(VoiceProfiles.isProfileKey(VoiceProfiles.key("1", VoiceProfiles.RATE)));
    assertFalse(VoiceProfiles.isProfileKey("pref_tts_engine"));
    assertFalse(VoiceProfiles.isProfileKey("pref_voice_profile_menu_setting_key"));
    assertFalse(VoiceProfiles.isProfileKey(null));
  }

  @Test
  public void aProfileInUseNeverSwitchesLanguage() {
    LanguageSwitch.setSwitches(true, true);
    assertEquals(Locale.GERMANY, LanguageSwitch.localeToSpeak(Locale.GERMANY));
    VoiceProfiles.setActive(VoiceProfiles.read(prefs, create("Reading", "e")));
    assertNull(LanguageSwitch.localeToSpeak(Locale.GERMANY));
    LanguageSwitch.setChosenLanguage(Locale.FRANCE);
    assertNull(LanguageSwitch.localeToSpeak(null));
    LanguageSwitch.setChosenLanguage(null);
  }

  @Test
  public void sameVoiceComparesEngineLanguageAndVoice() {
    VoiceProfile profile = new VoiceProfile("1", "A", "e", "en-GB", "v", 100, 1f, 1f, false);
    assertTrue(
        profile.sameVoiceAs(new VoiceProfile("2", "B", "e", "en-GB", "v", 50, 2f, 2f, true)));
    assertFalse(
        profile.sameVoiceAs(new VoiceProfile("1", "A", "e", "en-GB", "w", 100, 1f, 1f, false)));
    assertFalse(profile.sameVoiceAs(null));
  }

  @Test
  public void equalizerOffKeepsGainsAndFiltersNothing() {
    int[] gains = SpeechEqualizer.Preset.CLARITY.gains();
    saveGains("", gains);
    assertTrue(Arrays.equals(gains, SpeechEqualizer.inUse(prefs).gains()));

    SpeechEqualizer.setOn(prefs, "", false);

    assertNull(SpeechEqualizer.inUse(prefs));
    assertTrue(Arrays.equals(gains, gains("")));
  }

  @Test
  public void equalizerInUseIsTheActiveProfiles() {
    String id = create("Reading", "com.example.eloquence");
    saveGains(id, SpeechEqualizer.Preset.BASS_CUT.gains());
    assertNull(SpeechEqualizer.inUse(prefs));

    prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, id).apply();

    assertTrue(
        Arrays.equals(SpeechEqualizer.Preset.BASS_CUT.gains(), SpeechEqualizer.inUse(prefs).gains()));
    assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.onKey(id)));
    assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.PREF_DEFAULT_ON));
  }

  @Test
  public void gainsAndEffectsAreSavedApart() {
    int[] effects = {2, 0, 1};
    SpeechEqualizer.save(
        prefs,
        "",
        new SpeechEqualizer.Values(SpeechEqualizer.Preset.CLARITY.gains(), effects),
        ALL);
    SpeechEqualizer.changeGain(prefs, "", 0, 1, ALL);

    assertTrue(Arrays.equals(effects, SpeechEqualizer.readValues(prefs, "").effects()));
    int[] gains = SpeechEqualizer.Preset.CLARITY.gains();
    gains[0]++;
    assertTrue(Arrays.equals(gains, gains("")));
  }

  @Test
  public void effectsAloneFilterSpeech() {
    SpeechEqualizer.save(
        prefs,
        "",
        new SpeechEqualizer.Values(new int[SpeechEqualizer.BANDS], new int[] {0, 1, 0}),
        ALL);
    assertTrue(Arrays.equals(new int[] {0, 1, 0}, SpeechEqualizer.inUse(prefs).effects()));
  }

  @Test
  public void equalizerGainStepsStopAtTheLimit() {
    for (int i = 0; i < 20; i++) {
      SpeechEqualizer.changeGain(prefs, "", 5, 1, ALL);
    }
    assertEquals(SpeechEqualizer.MAX_GAIN_DB, gains("")[5]);
    assertEquals(SpeechEqualizer.MAX_GAIN_DB - 1, SpeechEqualizer.changeGain(prefs, "", 5, -1, ALL));
  }

  @Test
  public void deletingAProfileRemovesItsEqualizer() {
    String id = create("Reading", "com.example.eloquence");
    SpeechEqualizer.setOn(prefs, id, false);

    VoiceProfiles.delete(prefs, id);

    assertFalse(prefs.values.containsKey(SpeechEqualizer.key(id)));
    assertFalse(prefs.values.containsKey(SpeechEqualizer.onKey(id)));
  }

  @Test
  public void outputsUseTheEffectsOfAllOutputsUntilSeparate() {
    SpeechEqualizer.Output speaker = SpeechEqualizer.Output.SPEAKER;
    SpeechEqualizer.save(prefs, "", SpeechEqualizer.Preset.DEEP_BASS.equalizerValues());
    assertEquals(
        SpeechEqualizer.Preset.DEEP_BASS.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", speaker));

    SpeechEqualizer.setSeparate(prefs, "", speaker, true);
    // Separate effects start as those of all outputs.
    assertEquals(
        SpeechEqualizer.Preset.DEEP_BASS.equalizerValues(),
        SpeechEqualizer.readValues(prefs, "", speaker));
    SpeechEqualizer.save(prefs, "", SpeechEqualizer.Preset.SMALL_SPEAKER.equalizerValues(), speaker);

    assertEquals(
        SpeechEqualizer.Preset.SMALL_SPEAKER.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", speaker));
    assertEquals(
        SpeechEqualizer.Preset.DEEP_BASS.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", SpeechEqualizer.Output.BLUETOOTH));
    assertEquals(
        SpeechEqualizer.Preset.DEEP_BASS.equalizerValues(), SpeechEqualizer.readValues(prefs, ""));

    // Off keeps the output's own effects for later.
    SpeechEqualizer.setSeparate(prefs, "", speaker, false);
    assertEquals(
        SpeechEqualizer.Preset.DEEP_BASS.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", speaker));
    SpeechEqualizer.setSeparate(prefs, "", speaker, true);
    assertEquals(
        SpeechEqualizer.Preset.SMALL_SPEAKER.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", speaker));

    // Use voice effects turns every output's effects off.
    SpeechEqualizer.setOn(prefs, "", false);
    assertNull(SpeechEqualizer.inUse(prefs, "", speaker));
  }

  @Test
  public void outputEffectsAreKeysOfTheirVoice() {
    String id = create("Reading", "com.example.eloquence");
    for (SpeechEqualizer.Output output : SpeechEqualizer.Output.values()) {
      assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.key("", output)));
      assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.key(id, output)));
      assertTrue(VoiceProfiles.isProfileKey(SpeechEqualizer.key(id, output)));
      if (output != SpeechEqualizer.Output.ALL) {
        assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.separateKey("", output)));
        assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.separateKey(id, output)));
        assertTrue(VoiceProfiles.isProfileKey(SpeechEqualizer.separateKey(id, output)));
      }
    }
    assertFalse(SpeechEqualizer.isKey(SpeechEqualizer.PREF_PRESETS));
    assertFalse(SpeechEqualizer.isKey("pref_speech_equalizer_screen"));
  }

  @Test
  public void newProfilesGetAndDeletedProfilesLoseOutputEffects() {
    SpeechEqualizer.Output wired = SpeechEqualizer.Output.WIRED;
    SpeechEqualizer.setSeparate(prefs, "", wired, true);
    SpeechEqualizer.save(prefs, "", SpeechEqualizer.Preset.WARM.equalizerValues(), wired);
    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Car"), true);
    String id = create("Reading", "com.example.eloquence");

    SpeechEqualizer.copyOutputs(prefs, "", id);

    assertTrue(SpeechEqualizer.isSeparate(prefs, id, wired));
    assertEquals(
        SpeechEqualizer.Preset.WARM.equalizerValues(), SpeechEqualizer.inUse(prefs, id, wired));
    assertTrue(SpeechEqualizer.isSeparate(prefs, id, SpeechEqualizer.Target.device("Car")));
    assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.devicesKey(id)));
    assertTrue(SpeechEqualizer.isKey(SpeechEqualizer.devicesKey("")));

    VoiceProfiles.delete(prefs, id);

    for (String key : prefs.values.keySet()) {
      assertFalse(key, key.startsWith(VoiceProfiles.PREF_PREFIX + "_" + id + "_"));
    }
  }

  @Test
  public void bandStepsChangeTheChosenOutput() {
    SpeechEqualizer.Output bluetooth = SpeechEqualizer.Output.BLUETOOTH;
    SpeechEqualizer.setSeparate(prefs, "", bluetooth, true);
    SpeechEqualizer.changeGain(prefs, "", 0, 3, SpeechEqualizer.Target.of(bluetooth));
    assertEquals(3, SpeechEqualizer.readValues(prefs, "", bluetooth).gains()[0]);
    assertEquals(0, gains("")[0]);
    assertEquals(
        bluetooth, SpeechEqualizer.effectsOutput(prefs, "", bluetooth));
    assertEquals(
        SpeechEqualizer.Output.ALL,
        SpeechEqualizer.effectsOutput(prefs, "", SpeechEqualizer.Output.SPEAKER));
  }

  @Test
  public void separateEffectsAreFoundInAnyVoice() {
    assertFalse(SpeechEqualizer.hasSeparateEffects(prefs));
    String id = create("Reading", "com.example.eloquence");
    SpeechEqualizer.setSeparate(prefs, id, SpeechEqualizer.Output.WIRED, true);
    assertTrue(SpeechEqualizer.hasSeparateEffects(prefs));
    SpeechEqualizer.setSeparate(prefs, id, SpeechEqualizer.Output.WIRED, false);
    assertFalse(SpeechEqualizer.hasSeparateEffects(prefs));

    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Car"), true);
    assertTrue(SpeechEqualizer.hasSeparateEffects(prefs));
  }

  @Test
  public void devicesPastTheLimitDropTheLeastRecentlyChanged() {
    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Everyday"), true);
    for (int i = 1; i < SpeechEqualizer.MAX_DEVICES; i++) {
      SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Device " + i), true);
    }
    // Changed again, so no longer the least recently changed.
    SpeechEqualizer.save(
        prefs,
        "",
        SpeechEqualizer.Preset.WARM.equalizerValues(),
        SpeechEqualizer.Target.device("Everyday"));
    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("New"), true);

    java.util.List<String> names = SpeechEqualizer.deviceNames(prefs, "");
    assertEquals(SpeechEqualizer.MAX_DEVICES, names.size());
    assertTrue(names.contains("Everyday"));
    assertTrue(names.contains("New"));
    assertFalse(names.contains("Device 1"));
  }

  @Test
  public void devicesPastTheLimitDropOnesWithoutSeparateEffectsFirst() {
    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Oldest"), true);
    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Unused"), true);
    SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Unused"), false);
    for (int i = 2; i < SpeechEqualizer.MAX_DEVICES + 1; i++) {
      SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Device " + i), true);
    }

    java.util.List<String> names = SpeechEqualizer.deviceNames(prefs, "");
    assertEquals(SpeechEqualizer.MAX_DEVICES, names.size());
    assertTrue(names.contains("Oldest"));
    assertFalse(names.contains("Unused"));
  }

  @Test
  public void longBluetoothNamesKeepEffects() {
    StringBuilder name = new StringBuilder();
    while (name.length() < SpeechEqualizer.MAX_DEVICE_NAME_LENGTH) {
      name.append('a');
    }
    SpeechEqualizer.Target device = SpeechEqualizer.Target.device(name.toString());
    SpeechEqualizer.setSeparate(prefs, "", device, true);
    assertTrue(SpeechEqualizer.isSeparate(prefs, "", device));
  }

  @Test
  public void bluetoothDevicesUseBluetoothEffectsUntilSeparate() {
    SpeechEqualizer.Output bluetooth = SpeechEqualizer.Output.BLUETOOTH;
    SpeechEqualizer.Target headphones = SpeechEqualizer.Target.device("Headphones");
    SpeechEqualizer.save(prefs, "", SpeechEqualizer.Preset.DEEP_BASS.equalizerValues());
    SpeechEqualizer.setSeparate(prefs, "", bluetooth, true);
    SpeechEqualizer.save(prefs, "", SpeechEqualizer.Preset.WARM.equalizerValues(), bluetooth);
    assertEquals(
        SpeechEqualizer.Preset.WARM.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", bluetooth, "Headphones"));

    SpeechEqualizer.setSeparate(prefs, "", headphones, true);
    // Separate effects start as those the device used.
    assertEquals(
        SpeechEqualizer.Preset.WARM.equalizerValues(),
        SpeechEqualizer.readValues(prefs, "", headphones));
    SpeechEqualizer.save(prefs, "", SpeechEqualizer.Preset.SMALL_SPEAKER.equalizerValues(), headphones);

    assertEquals(
        SpeechEqualizer.Preset.SMALL_SPEAKER.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", bluetooth, "Headphones"));
    assertEquals(
        SpeechEqualizer.Preset.WARM.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", bluetooth, "Car"));
    assertEquals(
        SpeechEqualizer.Preset.WARM.equalizerValues(), SpeechEqualizer.inUse(prefs, "", bluetooth));
    // A device name only counts on Bluetooth.
    assertEquals(
        SpeechEqualizer.Preset.DEEP_BASS.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", SpeechEqualizer.Output.SPEAKER, "Headphones"));
    assertEquals(Arrays.asList("Headphones"), SpeechEqualizer.deviceNames(prefs, ""));

    SpeechEqualizer.changeGain(prefs, "", 0, 1, headphones);
    assertEquals(
        SpeechEqualizer.Preset.SMALL_SPEAKER.gains()[0] + 1,
        SpeechEqualizer.readValues(prefs, "", headphones).gains()[0]);

    // Off keeps the device's own effects for later.
    SpeechEqualizer.setSeparate(prefs, "", headphones, false);
    assertEquals(
        SpeechEqualizer.Preset.WARM.equalizerValues(),
        SpeechEqualizer.inUse(prefs, "", bluetooth, "Headphones"));
    SpeechEqualizer.setSeparate(prefs, "", headphones, true);
    assertEquals(
        SpeechEqualizer.Preset.SMALL_SPEAKER.gains()[0] + 1,
        SpeechEqualizer.inUse(prefs, "", bluetooth, "Headphones").gains()[0]);
    assertEquals(
        headphones, SpeechEqualizer.effectsTarget(prefs, "", bluetooth, "Headphones"));
  }

  @Test
  public void deviceEffectsAreKeptForAtMostFiftyDevices() {
    for (int i = 0; i <= SpeechEqualizer.MAX_DEVICES; i++) {
      SpeechEqualizer.setSeparate(prefs, "", SpeechEqualizer.Target.device("Device " + i), true);
    }
    assertEquals(SpeechEqualizer.MAX_DEVICES, SpeechEqualizer.deviceNames(prefs, "").size());
    // The first device went.
    assertFalse(SpeechEqualizer.deviceNames(prefs, "").contains("Device 0"));
    assertTrue(
        SpeechEqualizer.isSeparate(
            prefs, "", SpeechEqualizer.Target.device("Device " + SpeechEqualizer.MAX_DEVICES)));
  }

  @Test
  public void damagedDeviceEffectsAreIgnored() {
    prefs.values.put(SpeechEqualizer.devicesKey(""), "not json");
    assertTrue(SpeechEqualizer.deviceNames(prefs, "").isEmpty());
    prefs.values.put(
        SpeechEqualizer.devicesKey(""),
        "[{\"name\":\"\"},{\"name\":\"A\",\"separate\":true},{\"name\":\"A\"},3]");
    assertEquals(Arrays.asList("A"), SpeechEqualizer.deviceNames(prefs, ""));
    assertTrue(SpeechEqualizer.isSeparate(prefs, "", SpeechEqualizer.Target.device("A")));
    // Separate without saved effects uses those of Bluetooth.
    assertNull(
        SpeechEqualizer.inUse(prefs, "", SpeechEqualizer.Output.BLUETOOTH, "A"));
  }

  @Test
  public void defaultVoiceIsSetOnlyWhenChosen() {
    assertNull(VoiceProfiles.voiceToSet(null, VoiceChoice.ENGINE_DEFAULT));
    VoiceChoice language = new VoiceChoice("fr-FR", "");
    assertEquals(language, VoiceProfiles.voiceToSet(null, language));
    VoiceChoice voice = new VoiceChoice("en-GB", "en-gb-x-gba-local");
    assertEquals(voice, VoiceProfiles.voiceToSet(null, voice));
  }

  @Test
  public void profileVoiceIsSetOverTheDefaultVoice() {
    VoiceProfile profile = VoiceProfiles.read(prefs, create("Reading", "com.example.eloquence"));
    VoiceChoice defaultVoice = new VoiceChoice("en-GB", "en-gb-x-gba-local");
    // A profile with the engine's default language and voice sets them too.
    assertEquals(VoiceChoice.ENGINE_DEFAULT, VoiceProfiles.voiceToSet(profile, defaultVoice));
    prefs.values.put(VoiceProfiles.key(profile.id(), VoiceProfiles.LANGUAGE), "de-DE");
    assertEquals(
        new VoiceChoice("de-DE", ""),
        VoiceProfiles.voiceToSet(VoiceProfiles.read(prefs, profile.id()), defaultVoice));
  }

  @Test
  public void chosenVoiceFollowsTheProfileInUseAndTheDefaultVoice() {
    assertNull(VoiceProfiles.chosenVoice());
    VoiceChoice defaultVoice = new VoiceChoice("en-GB", "");
    VoiceProfiles.setDefaultVoice(defaultVoice);
    assertEquals(defaultVoice, VoiceProfiles.chosenVoice());
    VoiceProfile profile = VoiceProfiles.read(prefs, create("Reading", "com.example.eloquence"));
    VoiceProfiles.setActive(profile);
    assertEquals(VoiceChoice.ENGINE_DEFAULT, VoiceProfiles.chosenVoice());
  }

  @Test
  public void readsTheDefaultVoice() {
    assertEquals(VoiceChoice.ENGINE_DEFAULT, VoiceProfiles.readDefaultVoice(prefs));
    prefs.values.put(VoiceProfiles.PREF_DEFAULT_LANGUAGE, "en-GB");
    prefs.values.put(VoiceProfiles.PREF_DEFAULT_VOICE, "en-gb-x-gba-local");
    assertEquals(
        new VoiceChoice("en-GB", "en-gb-x-gba-local"), VoiceProfiles.readDefaultVoice(prefs));
    // A damaged setting.
    prefs.values.put(VoiceProfiles.PREF_DEFAULT_VOICE, 3);
    assertEquals(new VoiceChoice("en-GB", ""), VoiceProfiles.readDefaultVoice(prefs));
  }

  @Test
  public void changingTheDefaultEngineResetsTheDefaultVoice() {
    prefs.values.put(VoiceProfiles.PREF_DEFAULT_LANGUAGE, "en-GB");
    prefs.values.put(VoiceProfiles.PREF_DEFAULT_VOICE, "en-gb-x-gba-local");

    VoiceProfiles.saveDefaultEngine(prefs, "com.example.eloquence");

    assertEquals("com.example.eloquence", prefs.values.get(FailoverTextToSpeech.PREF_TTS_ENGINE_KEY));
    assertEquals(VoiceChoice.ENGINE_DEFAULT, VoiceProfiles.readDefaultVoice(prefs));
  }

  @Test
  public void defaultVoiceKeysAreNotProfileKeys() {
    assertTrue(VoiceProfiles.isDefaultVoiceKey(VoiceProfiles.PREF_DEFAULT_LANGUAGE));
    assertTrue(VoiceProfiles.isDefaultVoiceKey(VoiceProfiles.PREF_DEFAULT_VOICE));
    assertFalse(VoiceProfiles.isDefaultVoiceKey(FailoverTextToSpeech.PREF_TTS_ENGINE_KEY));
    assertFalse(VoiceProfiles.isDefaultVoiceKey(null));
    assertFalse(VoiceProfiles.isProfileKey(VoiceProfiles.PREF_DEFAULT_LANGUAGE));
    assertFalse(VoiceProfiles.isProfileKey(VoiceProfiles.PREF_DEFAULT_VOICE));
  }

  private String create(String name, String engine) {
    return VoiceProfiles.create(prefs, name, engine, "80", "1.5", "0.9", true, "", true);
  }

  /** Settings in memory, saved at once. */
  private static final class FakePrefs implements SharedPreferences {
    final Map<String, Object> values = new HashMap<>();

    @Override
    public Map<String, ?> getAll() {
      return values;
    }

    @Override
    public String getString(String key, String defValue) {
      Object value = values.get(key);
      return value == null ? defValue : (String) value;
    }

    @Override
    public Set<String> getStringSet(String key, Set<String> defValues) {
      throw new UnsupportedOperationException();
    }

    @Override
    public int getInt(String key, int defValue) {
      throw new UnsupportedOperationException();
    }

    @Override
    public long getLong(String key, long defValue) {
      throw new UnsupportedOperationException();
    }

    @Override
    public float getFloat(String key, float defValue) {
      throw new UnsupportedOperationException();
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
      Object value = values.get(key);
      return value == null ? defValue : (Boolean) value;
    }

    @Override
    public boolean contains(String key) {
      return values.containsKey(key);
    }

    @Override
    public Editor edit() {
      return new Editor() {
        @Override
        public Editor putString(String key, String value) {
          values.put(key, value);
          return this;
        }

        @Override
        public Editor putStringSet(String key, Set<String> value) {
          throw new UnsupportedOperationException();
        }

        @Override
        public Editor putInt(String key, int value) {
          throw new UnsupportedOperationException();
        }

        @Override
        public Editor putLong(String key, long value) {
          throw new UnsupportedOperationException();
        }

        @Override
        public Editor putFloat(String key, float value) {
          throw new UnsupportedOperationException();
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
          values.put(key, value);
          return this;
        }

        @Override
        public Editor remove(String key) {
          values.remove(key);
          return this;
        }

        @Override
        public Editor clear() {
          values.clear();
          return this;
        }

        @Override
        public boolean commit() {
          return true;
        }

        @Override
        public void apply() {}
      };
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
  }
}
