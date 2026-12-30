/*
 * Copyright (C) 2012 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.monitor;

import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_SOURCE_IS_VOLUME_CONTROL;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Message;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.util.SparseIntArray;
import android.util.SparseLongArray;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Part;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action;
import io.github.aaron_gh.sandfly.screenreader.Pipeline.FeedbackReturner;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.report.VolumeKeyLog;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.WeakReferenceHandler;
import io.github.aaron_gh.sandfly.utils.broadcast.SameThreadBroadcastReceiver;
import io.github.aaron_gh.sandfly.utils.compat.media.AudioManagerCompatUtils;
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Listens for and responds to volume changes. */
public class VolumeMonitor extends SameThreadBroadcastReceiver {

  private static final String TAG = "VolumeMonitor";

  @VisibleForTesting
  static final Duration RELEASE_CONTROL_TIMEOUT_MS_DEFAULT = Duration.ofMillis(600);

  @VisibleForTesting static final Duration RELEASE_CONTROL_TIMEOUT_MS_WEAR = Duration.ofMillis(600);

  /** An interface for listening the changed volume. */
  public interface VolumeChangedListener {
    /** Invoked when the volume has been changed. */
    void onVolumeChanged(int type, int value, int prevValue, int percent);
  }

  private static final SparseIntArray STREAM_NAMES = new SparseIntArray();

  static {
    STREAM_NAMES.put(AudioManager.STREAM_VOICE_CALL, R.string.value_stream_voice_call);
    STREAM_NAMES.put(AudioManager.STREAM_SYSTEM, R.string.value_stream_system);
    STREAM_NAMES.put(AudioManager.STREAM_RING, R.string.value_stream_ring);
    STREAM_NAMES.put(AudioManager.STREAM_MUSIC, R.string.value_stream_music);
    STREAM_NAMES.put(AudioManager.STREAM_ALARM, R.string.value_stream_alarm);
    STREAM_NAMES.put(AudioManager.STREAM_NOTIFICATION, R.string.value_stream_notification);
    STREAM_NAMES.put(AudioManager.STREAM_DTMF, R.string.value_stream_dtmf);
    STREAM_NAMES.put(AudioManager.STREAM_ACCESSIBILITY, R.string.value_stream_accessibility);
  }

  /** The number of times to speak the accessibility volume control hint. */
  private static final int A11Y_VOLUME_CONTROL_HINT_TIMES = 3;

  /** Volumes SandFly sets, by stream, which are not announced for a moment. */
  private final SparseIntArray selfAdjustments = new SparseIntArray(10);

  /** When SandFly's own volume changes stop being ignored, by stream. */
  private final SparseLongArray selfAdjustedUntil = new SparseLongArray(10);

  /** When the volumes in {@link #selfAdjustments} stop being ignored, by stream. */
  private final SparseLongArray selfAdjustmentValueUntil = new SparseLongArray(10);

  private static final long SELF_ADJUSTMENT_MS = 1000;

  private final Context context;
  private final FeedbackReturner pipeline;
  private final AudioManager audioManager;
  private final CallStateMonitor callStateMonitor;

  private int cachedAccessibilityStreamVolume = -1;
  private int cachedAccessibilityStreamMaxVolume = -1;

  /** The stream type currently being controlled. */
  private int currentStream = -1;

  /**
   * Performance optimization for checking whether we should hint how to control a11y volume as
   * getA11yVolumeControlHintTimes() reads from storage and can be time consuming.
   */
  private boolean hintA11yVolumeControl = true;

  private final List<VolumeChangedListener> listeners = new ArrayList<>();

  private @Nullable VolumeChangeFeedback volumeChangeFeedback;

  /** Whether the last change is to be announced. */
  private boolean announceChange;

  /** Creates and initializes a new volume monitor. */
  public VolumeMonitor(
      FeedbackReturner pipeline, Context context, CallStateMonitor callStateMonitor) {
    if (pipeline == null) {
      throw new IllegalStateException();
    }
    this.context = context;
    this.pipeline = pipeline;

    // TODO: See if many objects use the same system services and get them once
    audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    this.callStateMonitor = callStateMonitor;
    this.hintA11yVolumeControl = FeatureSupport.hasAccessibilityAudioStream(context);
  }

  /** Sets the feedback that gets each volume change SandFly did not make. */
  public void setVolumeChangeFeedback(@Nullable VolumeChangeFeedback volumeChangeFeedback) {
    this.volumeChangeFeedback = volumeChangeFeedback;
  }

  public void addVolumeChangedListener(VolumeChangedListener listener) {
    listeners.add(listener);
  }

  public void removeVolumeChangedListener(VolumeChangedListener listener) {
    listeners.remove(listener);
  }

  public void clearVolumeChangedListener() {
    listeners.clear();
  }

  private void notifyVolumeChangedListener(int type, int value, int prevValue, int percent) {
    for (VolumeChangedListener listener : listeners) {
      listener.onVolumeChanged(type, value, prevValue, percent);
    }
  }

  public IntentFilter getFilter() {
    final IntentFilter intentFilter = new IntentFilter();
    intentFilter.addAction(AudioManagerCompatUtils.VOLUME_CHANGED_ACTION);
    intentFilter.addAction(AudioManagerCompatUtils.STREAM_MUTE_CHANGED_ACTION);
    return intentFilter;
  }

  /**
   * Keeps changes of {@code streamType} for a moment from being announced, because SandFly is
   * making one and has said the new volume already. Android can report one change more than once,
   * for the streams that share a volume.
   */
  public void ignoreSelfAdjustment(int streamType) {
    selfAdjustedUntil.put(streamType, SystemClock.uptimeMillis() + SELF_ADJUSTMENT_MS);
  }

  /**
   * Keeps changes of {@code streamType} to {@code volume} for a moment from being announced or
   * getting Volume change feedback, because SandFly sets that volume itself, as Audio ducking level
   * does while speaking. A change to another volume, such as one the user makes meanwhile, is
   * announced as usual. Android can report one change more than once, for the streams that share a
   * volume.
   */
  public void ignoreSelfAdjustment(int streamType, int volume) {
    selfAdjustments.put(streamType, volume);
    selfAdjustmentValueUntil.put(streamType, SystemClock.uptimeMillis() + SELF_ADJUSTMENT_MS);
  }

  private boolean isSelfAdjusted(int streamType, int volume) {
    return selfAdjustments.indexOfKey(streamType) >= 0
        && selfAdjustments.get(streamType) == volume
        && SystemClock.uptimeMillis() < selfAdjustmentValueUntil.get(streamType, 0);
  }

  /**
   * Called after volume changes. Handles acquiring control of the current stream and providing
   * feedback.
   *
   * @param streamType The stream type constant.
   * @param volume The current volume.
   * @param prevVolume The previous volume.
   */
  private void internalOnVolumeChanged(int streamType, int volume, int prevVolume) {
    if (isSelfAdjusted(streamType, volume)
        || SystemClock.uptimeMillis() < selfAdjustedUntil.get(streamType, 0)) {
      // Ignore self-adjustments.
      return;
    }

    if (volumeChangeFeedback != null) {
      boolean announce =
          volumeChangeFeedback.onVolumeChanged(streamType, volume, prevVolume, isPhoneBusy());
      if (volume != prevVolume) {
        announceChange = announce;
      }
    }

    if (FeatureSupport.hasAccessibilityAudioStream(context)
        && streamType == AudioManager.STREAM_ACCESSIBILITY) {
      if (getCachedAccessibilityStreamVolume() != volume) {
        cacheAccessibilityStreamVolume();
        SharedPreferencesUtils.putIntPref(
            SharedPreferencesUtils.getSharedPreferences(context),
            context.getResources(),
            R.string.pref_a11y_volume_key,
            volume);
      }
    }

    notifyVolumeChangedListener(streamType, volume, prevVolume, getStreamVolume(streamType));

    if (currentStream < 0) {
      // If the current stream hasn't been set, acquire control.
      currentStream = streamType;
      AudioManagerCompatUtils.forceVolumeControlStream(audioManager, currentStream);
      handler.onControlAcquired(streamType);
      return;
    }

    if (volume == prevVolume) {
      // Ignore ADJUST_SAME if we've already acquired control.
      return;
    }

    handler.releaseControlDelayed();
  }

  /**
   * Called after audio stream muted. Handles current stream and providing feedback. Currently, it
   * works with STREAM_MUSIC only.
   *
   * @param streamType The stream type constant.
   * @param mutedState The current muted state.
   */
  private void internalOnStreamMuted(int streamType, boolean mutedState) {
    if (streamType != AudioManager.STREAM_MUSIC) {
      return;
    }

    if (!shouldAnnounceStream(streamType)) {
      handler.post(this::releaseControl);
      return;
    }

    // Checked first, as the announcement of the volume records that its name was said.
    String text;
    if (mutedState) {
      VolumeNames.shared.forget();
      text = context.getString(R.string.template_stream_muted_set, getStreamName(streamType));
    } else {
      text = getAnnouncementForStreamType(R.string.template_stream_volume_set, streamType);
    }
    speakWithCompletion(text, streamType, utteranceCompleteRunnable, EVENT_ID_UNTRACKED);
  }

  private void internalSpeakA11yVolumeControlHint() {
    if (!hintA11yVolumeControl) {
      return;
    }

    int a11yVolumeControlHintTimes = getA11yVolumeControlHintTimes();
    if (a11yVolumeControlHintTimes >= A11Y_VOLUME_CONTROL_HINT_TIMES) {
      hintA11yVolumeControl = false;
      return;
    }

    if ((callStateMonitor != null)
        && (callStateMonitor.getCurrentCallState() != TelephonyManager.CALL_STATE_IDLE)) {
      // If the phone is busy, don't speak anything.
      return;
    }

    increaseAndStoreA11yVolumeControlHintTimes(a11yVolumeControlHintTimes);
    // Let's speak the hint even if audio playback is active because the hint is only spoken for
    // 3 times, we don't want users to miss it.
    Speech.Builder speechBuilder =
        Speech.builder()
            .setAction(Action.SPEAK)
            // Set text to space string, otherwise the hint will not be spoken until next speak.
            .setText(" ")
            .setHintSpeakOptions(
                SpeakOptions.create()
                    .setFlags(
                        FeedbackItem.FLAG_NO_HISTORY
                            | FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE))
            .setHint(context.getString(R.string.hint_a11y_volume_control));
    Part.Builder part = Feedback.Part.builder().setSpeech(speechBuilder.build());
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, part);
  }

  private int getA11yVolumeControlHintTimes() {
    int times =
        SharedPreferencesUtils.getSharedPreferences(context)
            .getInt(
                context.getResources().getString(R.string.pref_a11y_volume_control_hint_times), 0);
    if (times >= A11Y_VOLUME_CONTROL_HINT_TIMES) {
      hintA11yVolumeControl = false;
    }
    return times;
  }

  private void increaseAndStoreA11yVolumeControlHintTimes(int times) {
    times++;
    SharedPreferencesUtils.putIntPref(
        SharedPreferencesUtils.getSharedPreferences(context),
        context.getResources(),
        R.string.pref_a11y_volume_control_hint_times,
        times);
    if (times >= A11Y_VOLUME_CONTROL_HINT_TIMES) {
      hintA11yVolumeControl = false;
    }
  }

  public void cacheAccessibilityStreamVolume() {
    cachedAccessibilityStreamVolume =
        audioManager.getStreamVolume(AudioManager.STREAM_ACCESSIBILITY);
    cachedAccessibilityStreamMaxVolume =
        audioManager.getStreamMaxVolume(AudioManager.STREAM_ACCESSIBILITY);
  }

  public int getCachedAccessibilityStreamVolume() {
    return cachedAccessibilityStreamVolume;
  }

  public int getCachedAccessibilityMaxVolume() {
    return cachedAccessibilityStreamMaxVolume;
  }

  /**
   * Called after control of a particular volume stream has been acquired and the audio stream has
   * had a chance to quiet down.
   *
   * @param streamType The stream type over which control has been acquired.
   */
  private void internalOnControlAcquired(int streamType) {
    LogUtils.v(TAG, "Acquired control of stream %d", streamType);
    handler.releaseControlDelayed();
  }

  /**
   * Returns the volume announcement text for the specified stream.
   *
   * @param streamType The stream to announce.
   * @return The volume announcement text for the stream.
   */
  private String getAnnouncementForStreamType(int templateResId, int streamType) {
    // The ringer has special cases for silent and vibrate.
    if (streamType == AudioManager.STREAM_RING) {
      switch (audioManager.getRingerMode()) {
        case AudioManager.RINGER_MODE_VIBRATE -> {
          VolumeNames.shared.forget();
          return context.getString(R.string.value_ringer_vibrate);
        }
        case AudioManager.RINGER_MODE_SILENT -> {
          VolumeNames.shared.forget();
          return context.getString(R.string.value_ringer_silent);
        }
        default -> {}
      }
    }

    final String streamName = getStreamName(streamType);
    final int volume = getStreamVolume(streamType);

    // Consecutive announcements of one volume say its name only first.
    return VolumeNames.announcement(
        context, streamType, volume, context.getString(templateResId, streamName, volume));
  }

  /**
   * Called after adjustments have been made and the user has not taken any action for a certain
   * duration. Announces the current volume and releases control of the stream.
   */
  private void internalOnReleaseControl() {
    handler.clearReleaseControl();

    final int streamType = currentStream;
    if (streamType < 0) {
      // Already released!
      return;
    }

    LogUtils.v(TAG, "Released control of stream %d", currentStream);

    final boolean announce = announceChange;
    announceChange = false;
    if (!announce) {
      handler.post(this::releaseControl);
      return;
    }

    final String text =
        getAnnouncementForStreamType(R.string.template_stream_volume_set, streamType);

    EventId eventId = EVENT_ID_UNTRACKED; // Delayed feedback occurs after normal feedback.
    speakWithCompletion(text, streamType, utteranceCompleteRunnable, eventId);
  }

  /** Releases control of the stream. */
  public void releaseControl() {
    currentStream = -1;
    AudioManagerCompatUtils.forceVolumeControlStream(audioManager, -1);
  }

  /**
   * Returns whether a stream type should be announced.
   *
   * @param streamType The stream type.
   * @return True if the stream should be announced.
   */
  private boolean shouldAnnounceStream(int streamType) {
    return switch (streamType) {
      case AudioManager.STREAM_MUSIC ->
          // Only announce music stream if it's not being used.
          !BluetoothKeepAwake.isMusicActive(audioManager);
      default ->
          // Announce all other streams by default. The VOICE_CALL and
          // RING streams are handled by checking the telephony state in
          // speakWithCompletion().
          true;
    };
  }

  /**
   * Speaks text with a completion action, or just runs the completion action if the volume monitor
   * should be quiet.
   *
   * @param text The text to speak.
   * @param streamType The type of stream.
   * @param completedAction The action to run after speaking.
   */
  private void speakWithCompletion(
      String text,
      int streamType,
      SpeechController.UtteranceCompleteRunnable completedAction,
      EventId eventId) {
    if (isPhoneBusy()) {
      // If the phone is busy, don't speak anything.
      handler.post(this::releaseControl);
      return;
    }

    SpeechController.SpeakOptions speakOptions =
        SpeechController.SpeakOptions.create()
            .setQueueMode(
                volumeChangeFeedback == null || volumeChangeFeedback.getInterruptsSpeech()
                    ? SpeechController.QUEUE_MODE_INTERRUPT
                    : SpeechController.QUEUE_MODE_QUEUE)
            .setFlags(
                FLAG_SOURCE_IS_VOLUME_CONTROL | FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE)
            .setUtteranceGroup(SpeechController.UTTERANCE_GROUP_DEFAULT)
            .setCompletedAction(completedAction);
    Speech.Builder speechBuilder =
        Speech.builder().setAction(Action.SPEAK).setText(text).setOptions(speakOptions);

    // Let's speak the hint even if audio playback is active because the hint is only spoken for
    // 3 times, we don't want users to miss it.
    if (hintA11yVolumeControl) {
      int a11yVolumeControlHintTimes = getA11yVolumeControlHintTimes();
      if ((a11yVolumeControlHintTimes < A11Y_VOLUME_CONTROL_HINT_TIMES)
          && (streamType != SpeechController.DEFAULT_STREAM)) {
        increaseAndStoreA11yVolumeControlHintTimes(a11yVolumeControlHintTimes);
        speechBuilder
            .setHintSpeakOptions(
                SpeakOptions.create()
                    .setFlags(
                        FeedbackItem.FLAG_NO_HISTORY
                            | FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE))
            .setHint(context.getString(R.string.hint_a11y_volume_control));
      }
    }

    Feedback.Part.Builder part = Feedback.Part.builder().setSpeech(speechBuilder.build());
    pipeline.returnFeedback(eventId, part);
  }

  /**
   * Whether a phone call rings or goes on. The audio mode covers SandFly without the phone
   * permission, and the volume changes Android reports before the call state.
   */
  private boolean isPhoneBusy() {
    if ((callStateMonitor != null)
        && (callStateMonitor.getCurrentCallState() != TelephonyManager.CALL_STATE_IDLE)) {
      return true;
    }
    return audioManager != null && VolumeToneGateKt.isPhoneCallAudioMode(audioManager.getMode());
  }

  /**
   * Returns the localized stream name for a given stream type constant.
   *
   * @param streamType A stream type constant.
   * @return The localized stream name.
   */
  @VisibleForTesting
  String getStreamName(int streamType) {
    if (FormFactorUtils.isAndroidTv()) {
      // On TV, there is a single unified stream, therefore omit the stream name.
      return "";
    }

    final int resId = STREAM_NAMES.get(streamType);
    if (resId <= 0) {
      return "";
    }

    return context.getString(resId);
  }

  @Override
  public void onReceiveIntent(Intent intent) {
    final String action = intent.getAction();

    if (AudioManagerCompatUtils.VOLUME_CHANGED_ACTION.equals(action)) {
      final int type = intent.getIntExtra(AudioManagerCompatUtils.EXTRA_VOLUME_STREAM_TYPE, -1);
      // if there is a valid stream type alias, use it for the volume change, otherwise
      // use the stream type.
      final int typeAlias =
          intent.getIntExtra(AudioManagerCompatUtils.EXTRA_VOLUME_STREAM_TYPE_ALIAS, type);
      final int value = intent.getIntExtra(AudioManagerCompatUtils.EXTRA_VOLUME_STREAM_VALUE, -1);
      final int prevValue =
          intent.getIntExtra(AudioManagerCompatUtils.EXTRA_PREV_VOLUME_STREAM_VALUE, -1);

      if (typeAlias < 0 || value < 0 || prevValue < 0) {
        return;
      }
      // Android reports a change once for each stream of the alias group; logged once.
      if (type == typeAlias && value != prevValue) {
        VolumeKeyLog.note(
            "Volume of " + VolumeKeyLog.streamName(type) + " changed from " + prevValue + " to "
                + value);
      }
      if (VolumeToneGateKt.isLinkedVolumeReport(type, typeAlias)) {
        // A call ringing switches the dial tones volume to the call volume, reported as a change
        // of the call volume that no user made.
        return;
      }

      handler.onVolumeChanged(typeAlias, value, prevValue);
    } else if (AudioManagerCompatUtils.STREAM_MUTE_CHANGED_ACTION.equals(action)) {
      final int type = intent.getIntExtra(AudioManagerCompatUtils.EXTRA_VOLUME_STREAM_TYPE, -1);
      final boolean state =
          intent.getBooleanExtra(AudioManagerCompatUtils.EXTRA_STREAM_VOLUME_MUTED, false);
      handler.onStreamMuted(type, state);
    }
  }

  /**
   * Returns the stream volume as a percentage of maximum volume.
   *
   * @param streamType A stream type constant.
   * @return The stream volume as a percentage.
   */
  @SuppressLint("NewApi")
  private int getStreamVolume(int streamType) {
    int minVolume = 0;
    // For some stream types other than defined in
    // https://developer.android.com/reference/android/media/AudioManager#getStreamMinVolume(int),
    // AudioManager will trap the getStreamMinVolume.
    if (STREAM_NAMES.get(streamType) > 0) {
      minVolume = audioManager.getStreamMinVolume(streamType);
    }
    final int totalVolume = audioManager.getStreamMaxVolume(streamType) - minVolume;
    final int currentVolume = audioManager.getStreamVolume(streamType) - minVolume;

    if (totalVolume != 0) {
      int result = (int) Math.round(100f * currentVolume / totalVolume);
      if (result < 0) {
        result = 0;
      } else if (result > 100) {
        result = 100;
      }
      return result;
    }
    LogUtils.e(TAG, "Volume of stream-type:%d incorrect", streamType);
    return 0;
  }

  private final VolumeHandler handler = new VolumeHandler(this);

  /**
   * Runnable that hides the volume overlay. Used as a completion action for the "volume set"
   * utterance.
   */
  private final SpeechController.UtteranceCompleteRunnable utteranceCompleteRunnable =
      new SpeechController.UtteranceCompleteRunnable() {
        @Override
        public void run(int status) {
          releaseControl();
        }
      };

  /** This is to check data of Feedback of Pipeline for test purpose. */
  @VisibleForTesting
  SpeechController.UtteranceCompleteRunnable getUtteranceCompleteRunnable() {
    return utteranceCompleteRunnable;
  }

  public void onVolumeKeyPressed() {
    handler.volumeButtonHintDelayed();
  }

  /**
   * Handler class for the volume monitor. Transfers volume broadcasts to the service thread.
   * Maintains timeout actions, including volume control acquisition and release.
   */
  private static class VolumeHandler extends WeakReferenceHandler<VolumeMonitor> {
    /** Timeout in milliseconds before the volume control disappears. */
    private final Duration releaseControlTimeoutMs;

    /** Timeout in milliseconds before the audio channel is available. */
    private static final Duration ACQUIRED_CONTROL_TIMEOUT_MS = Duration.ofMillis(200);

    private static final int MSG_VOLUME_CHANGED = 1;
    private static final int MSG_CONTROL = 2;
    private static final int MSG_RELEASE_CONTROL = 3;
    private static final int MSG_STREAM_MUTED = 4;
    private static final int MSG_VOLUME_BUTTON_HINT = 5;

    public VolumeHandler(VolumeMonitor parent) {
      super(parent);
      releaseControlTimeoutMs =
          FormFactorUtils.isAndroidWear()
              ? RELEASE_CONTROL_TIMEOUT_MS_WEAR
              : RELEASE_CONTROL_TIMEOUT_MS_DEFAULT;
    }

    @Override
    public void handleMessage(Message msg, VolumeMonitor parent) {
      switch (msg.what) {
        case MSG_VOLUME_CHANGED -> {
          final Integer type = (Integer) msg.obj;
          final int value = msg.arg1;
          final int prevValue = msg.arg2;

          parent.internalOnVolumeChanged(type, value, prevValue);
        }
        case MSG_CONTROL -> {
          final int streamType = msg.arg1;

          parent.internalOnControlAcquired(streamType);
        }
        case MSG_RELEASE_CONTROL -> parent.internalOnReleaseControl();
        case MSG_STREAM_MUTED -> {
          // We only support STREAM_MUSIC on TV now.
          final int streamType = msg.arg1;
          final boolean mutedState = (boolean) msg.obj;

          removeMessages(MSG_VOLUME_BUTTON_HINT);
          parent.internalOnStreamMuted(streamType, mutedState);
        }
        case MSG_VOLUME_BUTTON_HINT -> parent.internalSpeakA11yVolumeControlHint();
        default -> {}
      }
    }

    /**
     * Starts the volume control release timeout.
     *
     * @see #internalOnReleaseControl
     */
    public void releaseControlDelayed() {
      clearReleaseControl();

      final Message msg = obtainMessage(MSG_RELEASE_CONTROL);
      sendMessageDelayed(msg, releaseControlTimeoutMs.toMillis());
    }

    public void volumeButtonHintDelayed() {
      removeMessages(MSG_VOLUME_BUTTON_HINT);
      final Message msg = obtainMessage(MSG_VOLUME_BUTTON_HINT);
      sendMessageDelayed(msg, releaseControlTimeoutMs.toMillis());
    }

    /** Clears the volume control release timeout. */
    public void clearReleaseControl() {
      removeMessages(MSG_CONTROL);
      removeMessages(MSG_RELEASE_CONTROL);
      // When we announce the volume change, the a11y volume control hint will be in the volume
      // value announcement.
      removeMessages(MSG_VOLUME_BUTTON_HINT);
    }

    /**
     * Starts the volume control acquisition timeout.
     *
     * @param type The stream type.
     * @see #internalOnControlAcquired
     */
    public void onControlAcquired(int type) {
      removeMessages(MSG_CONTROL);
      removeMessages(MSG_RELEASE_CONTROL);

      // There is a small delay before we can speak.
      final Message msg = obtainMessage(MSG_CONTROL, type, 0);
      sendMessageDelayed(msg, ACQUIRED_CONTROL_TIMEOUT_MS.toMillis());
    }

    /**
     * Transfers volume changed broadcasts to the handler thread.
     *
     * @param type The stream type.
     * @param value The current volume index.
     * @param prevValue The previous volume index.
     */
    public void onVolumeChanged(int type, int value, int prevValue) {
      obtainMessage(MSG_VOLUME_CHANGED, value, prevValue, type).sendToTarget();
    }

    /**
     * Transfers volume mute broadcasts to the handler thread.
     *
     * @param type the stream type
     * @param mutedState the current mute state
     */
    public void onStreamMuted(int type, boolean mutedState) {
      obtainMessage(MSG_STREAM_MUTED, type, /*non-sense argument holder*/ 0, mutedState)
          .sendToTarget();
    }
  }
}
