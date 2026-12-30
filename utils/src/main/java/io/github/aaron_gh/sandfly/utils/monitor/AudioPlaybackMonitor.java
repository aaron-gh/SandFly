/*
 * Copyright (C) 2017 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.utils.monitor;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioManager.AudioPlaybackCallback;
import android.media.AudioPlaybackConfiguration;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Monitors usage of AudioPlayback. */
public class AudioPlaybackMonitor {

  /** Interface for AudioPlayback */
  public interface AudioPlaybackStateChangedListener {
    void onAudioPlaybackActivated(List<AudioPlaybackConfiguration> configs);
  }

  /**
   * Brief explanation for why a given sound is playing.
   *
   * <p>This is essentially a type-safe wrapper around AudioAttribute's usage enum for the values
   * most relevant to Android Accessibility.
   */
  public enum PlaybackSource {
    USAGE_ASSISTANCE_NAVIGATION_GUIDANCE(
        AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE, "Navigation Guidance"),
    USAGE_MEDIA(AudioAttributes.USAGE_MEDIA, "Usage Media"),
    USAGE_GAME(AudioAttributes.USAGE_GAME, "Usage Game"),
    USAGE_ASSISTANT(AudioAttributes.USAGE_ASSISTANT, "Usage Assistant"),
    USAGE_ALARM(AudioAttributes.USAGE_ALARM, "Usage Alarm");

    private final int id;
    private final String name;

    PlaybackSource(int id, String name) {
      this.id = id;
      this.name = name;
    }

    public int getId() {
      return id;
    }

    public String getName() {
      return name;
    }
  }

  private final @Nullable Context context;
  private @Nullable AudioManager audioManager;
  private final @Nullable AudioPlaybackCallback audioPlaybackCallback;

  private @Nullable AudioPlaybackStateChangedListener listener;
  private boolean isPlaying = false;

  public AudioPlaybackMonitor(Context context) {
    this.context = context;
    if (BuildVersionUtils.isAtLeastO()) {
      audioPlaybackCallback =
          new AudioPlaybackCallback() {
            @Override
            public void onPlaybackConfigChanged(List<AudioPlaybackConfiguration> configs) {
              super.onPlaybackConfigChanged(configs);
              onConfigs(configs);
            }
          };
    } else {
      audioPlaybackCallback = null;
    }
  }

  /** The players SandFly's own engine connections play are left out, as in {@link OwnPlayback}. */
  private void onConfigs(List<AudioPlaybackConfiguration> configs) {
    List<AudioPlaybackConfiguration> filteredConfigs =
        extractsAudioPlaybackSources(OwnPlayback.others(configs));
    final boolean isPlaying = !filteredConfigs.isEmpty();
    if (listener != null && !this.isPlaying && isPlaying) {
      listener.onAudioPlaybackActivated(filteredConfigs);
    }
    this.isPlaying = isPlaying;
  }

  /** Checks the players again once SandFly's own playback of a usage no longer counts. */
  private final Runnable ownPlaybackEnded = this::checkPlayersAgain;

  private void checkPlayersAgain() {
    @Nullable AudioManager audioManagerNow = getAudioManager();
    if (audioPlaybackCallback != null && audioManagerNow != null) {
      onConfigs(audioManagerNow.getActivePlaybackConfigurations());
    }
  }

  private @Nullable AudioManager getAudioManager() {
    if ((audioManager == null) && (context != null)) {
      audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }
    return audioManager;
  }

  public boolean isAudioPlaybackActive() {
    if (audioPlaybackCallback != null) {
      return isPlaying;
    } else {
      return false;
    }
  }

  public boolean isPlaybackSourceActive(PlaybackSource source) {
    if (!BuildVersionUtils.isAtLeastO() || source == null) {
      return false;
    }
    @Nullable AudioManager audioManagerNow = getAudioManager();
    if (audioManagerNow == null) {
      return false;
    }
    List<AudioPlaybackConfiguration> configs =
        OwnPlayback.others(audioManagerNow.getActivePlaybackConfigurations());
    for (AudioPlaybackConfiguration config : configs) {
      if (config.getAudioAttributes().getUsage() == source.getId()) {
        return true;
      }
    }
    return false;
  }

  /**
   * Whether another app plays a voice message or other audio that isn't media and goes on with no
   * input: audio with the usage of a call, which messaging apps use for voice messages played on
   * the earpiece, or with no usage, which a player has when the app sets none. Players that are
   * paused or stopped don't count. Accessibility audio, such as SandFly's own speech and sounds,
   * and short sounds, such as notifications and touch sounds, don't count either.
   */
  public boolean isVoicePlaybackActive() {
    if (!BuildVersionUtils.isAtLeastO()) {
      return false;
    }
    @Nullable AudioManager audioManagerNow = getAudioManager();
    if (audioManagerNow == null) {
      return false;
    }
    List<AudioPlaybackConfiguration> configs =
        OwnPlayback.others(audioManagerNow.getActivePlaybackConfigurations());
    for (AudioPlaybackConfiguration config : configs) {
      if (isVoicePlayback(config.getAudioAttributes().getUsage(), config.toString())) {
        return true;
      }
    }
    return false;
  }

  /** The player state in {@link AudioPlaybackConfiguration#toString}, which has no public getter. */
  private static final Pattern PLAYER_STATE = Pattern.compile("state:(\\w+)");

  /**
   * Whether a player of {@code usage}, described by {@code description}, its {@link
   * AudioPlaybackConfiguration#toString}, plays audio that {@link #isVoicePlaybackActive} counts. A
   * player whose state isn't in its description counts as playing.
   */
  @VisibleForTesting
  static boolean isVoicePlayback(int usage, @Nullable String description) {
    if (usage != AudioAttributes.USAGE_VOICE_COMMUNICATION
        && usage != AudioAttributes.USAGE_UNKNOWN) {
      return false;
    }
    if (description == null) {
      return true;
    }
    Matcher state = PLAYER_STATE.matcher(description);
    return !state.find() || "started".equals(state.group(1));
  }

  public void onResumeInfrastructure() {
    if (audioPlaybackCallback != null) {
      isPlaying = false;
      @Nullable AudioManager audioManagerNow = getAudioManager();
      if (audioManagerNow == null) {
        return;
      }
      audioManagerNow.registerAudioPlaybackCallback(audioPlaybackCallback, null);
      OwnPlayback.addListener(ownPlaybackEnded);
    }
  }

  public void onSuspendInfrastructure() {
    if (audioPlaybackCallback != null) {
      OwnPlayback.removeListener(ownPlaybackEnded);
      @Nullable AudioManager audioManagerNow = getAudioManager();
      if (audioManagerNow == null) {
        return;
      }
      audioManagerNow.unregisterAudioPlaybackCallback(audioPlaybackCallback);
    }
  }

  public void setAudioPlaybackStateChangedListener(AudioPlaybackStateChangedListener listener) {
    this.listener = listener;
  }

  /** Returns status summary for logging only. */
  public String getStatusSummary() {
    if (!BuildVersionUtils.isAtLeastO()) {
      return "";
    }
    String result = "";
    result += "[";
    for (PlaybackSource source : PlaybackSource.values()) {
      result += source.getName() + " status: ";
      result += (isPlaybackSourceActive(source) ? "active" : "inactive");
      result += ";";
    }
    result += "]";
    return result;
  }

  /** Returns the activated audio playback sources that are desired. */
  private static List<AudioPlaybackConfiguration> extractsAudioPlaybackSources(
      List<AudioPlaybackConfiguration> configs) {
    // Collects the audio playback sources.
    List<AudioPlaybackConfiguration> list = new ArrayList<>();
    for (PlaybackSource source : PlaybackSource.values()) {
      int sourceId = source.getId();
      for (AudioPlaybackConfiguration config : configs) {
        if (sourceId == config.getAudioAttributes().getUsage()) {
          list.add(config);
        }
      }
    }
    return list;
  }
}
