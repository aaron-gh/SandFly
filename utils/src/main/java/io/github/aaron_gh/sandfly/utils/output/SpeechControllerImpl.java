/*
 * Copyright (C) 2016 Google Inc.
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

import static android.text.Spanned.SPAN_INCLUSIVE_EXCLUSIVE;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_SOURCE_IS_VOLUME_CONTROL;
import static io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils.ALL;
import static io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils.MOST;
import static java.lang.Math.min;
import static java.util.stream.Collectors.toCollection;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.media.AudioRecordingConfiguration;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeech.Engine;
import android.speech.tts.Voice;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;
import android.text.style.TtsSpan;
import android.util.Range;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.ClipboardHistory;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.KeepScreenOn;
import io.github.aaron_gh.sandfly.utils.Logger;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.R;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils.SourceTextSpan;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.braille.BrailleUnicode;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.FailoverTtsListener;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.SpeechParam;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.UtteranceInfoCombo;
import io.github.aaron_gh.sandfly.utils.output.SpeechCacheManager.LoadSpeechResultNotifier;
import io.github.aaron_gh.sandfly.utils.output.SpeechCachePlayer.SpeechInfo;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils.PunctuationVerbosity;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.function.BooleanSupplier;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import org.checkerframework.checker.initialization.qual.UnknownInitialization;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Handles text-to-speech. It should be operated in the thread initializing the instance. */
public class SpeechControllerImpl implements SpeechController {
  /** Feedback type of speaking capital letter. */
  @IntDef({
    CAPITAL_LETTERS_TYPE_SPEAK_CAP,
    CAPITAL_LETTERS_TYPE_PITCH,
    CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK,
  })
  @Retention(RetentionPolicy.SOURCE)
  public @interface CapitalLetterHandlingMethod {}

  public static final int CAPITAL_LETTERS_TYPE_SPEAK_CAP = 1;
  public static final int CAPITAL_LETTERS_TYPE_PITCH = 2;
  public static final int CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK = 3;

  public static final float DEFAULT_SPEECH_PITCH = 1.0f;

  private static final String TAG = "SpeechControllerImpl";

  public interface SpeechFilter {
    @Nullable CharSequence filter(CharSequence text);
  }

  /**
   * Backtalk: marks speech from a script or another app, which sets its own rate and pitch and is
   * said as given, without Backtalk's speech filter.
   */
  public static final String SPEECH_PARAM_FROM_SCRIPT = "backtalk.fromScript";

  private static volatile @Nullable SpeechFilter speechFilter;

  public static void setSpeechFilter(@Nullable SpeechFilter filter) {
    speechFilter = filter;
  }

  // SandFly: the speech dictionary, which says text the user chose differently.
  private static volatile @Nullable SpeechFilter dictionaryFilter;

  public static void setDictionaryFilter(@Nullable SpeechFilter filter) {
    dictionaryFilter = filter;
  }

  /** Changes text that one speech engine is about to say. */
  public interface EngineSpeechFilter {
    /** Returns {@code text} as {@code engine}, a package name, is to say it, or null if unchanged. */
    @Nullable CharSequence filter(CharSequence text, String engine);
  }

  // SandFly: the speech dictionary's entries for one speech engine, applied as the engine that
  // says a fragment gets it, or null when there are none.
  private static volatile @Nullable EngineSpeechFilter engineDictionaryFilter;

  public static void setEngineDictionaryFilter(@Nullable EngineSpeechFilter filter) {
    engineDictionaryFilter = filter;
  }

  /**
   * Returns {@code text} with the speech dictionary's entries for {@code engine}, the speech engine
   * about to say it, applied; or {@code text} itself when none change it or the engine isn't known.
   */
  static CharSequence forEngine(CharSequence text, @Nullable String engine) {
    @Nullable EngineSpeechFilter filter = engineDictionaryFilter;
    if (filter == null || TextUtils.isEmpty(engine) || TextUtils.isEmpty(text)) {
      return text;
    }
    @Nullable CharSequence said = filter.filter(text, engine);
    return said != null ? said : text;
  }

  // SandFly: Read line breaks as spaces.
  private static volatile boolean lineBreaksAsSpaces;

  public static void setLineBreaksAsSpaces(boolean asSpaces) {
    lineBreaksAsSpaces = asSpaces;
  }

  /**
   * SandFly: takes speech to change it before it is spoken, such as Automatic translation, which
   * translates it. Called on the main thread for each utterance, in order.
   */
  public interface SpeechHold {
    /**
     * Returns true when it takes [text], and then calls [release] once, on the main thread: with the
     * text to speak, or with null when the utterance was dropped, such as when newer speech
     * interrupted it. Returns false to let [text] be spoken now.
     */
    boolean hold(CharSequence text, int queueMode, int flags, Consumer<@Nullable CharSequence> release);
  }

  /** Marks speech that a [SpeechHold] has released, so that it isn't held again. */
  public static final String SPEECH_PARAM_RELEASED = "sandfly.released";

  private static volatile @Nullable SpeechHold speechHold;

  public static void setSpeechHold(@Nullable SpeechHold hold) {
    speechHold = hold;
  }

  /** Prefix for utterance IDs. */
  private static final String UTTERANCE_ID_PREFIX = "talkback_";

  /** The number of recently-spoken items to keep in history. */
  private static final int MAX_HISTORY_ITEMS = 10;

  /**
   * The delay, in ms, after which a recently-spoken item will be considered for duplicate removal
   * in the event that a new feedback item has the flag {@link FeedbackItem#FLAG_SKIP_DUPLICATE}.
   * (The delay does not apply to queued items that haven't been spoken yet or to the currently
   * speaking item; these items will always be considered.)
   */
  private static final int SKIP_DUPLICATES_DELAY = 1000;

  /**
   * Assume the time between the Touch explore interaction start event & Pause gesture event is no
   * greater than this value (milli-second).
   */
  private static final long SAVED_FEEDBACK_FOR_PAUSE_TIME = 800;

  /** Reusable map used for passing parameters to the TextToSpeech. */
  private final HashMap<String, String> mSpeechParametersMap = new HashMap<>();

  /**
   * Priority queue of actions to perform before utterances start, ordered by ascending utterance
   * index.
   */
  private final PriorityQueue<UtteranceStartAction> mUtteranceStartActions = new PriorityQueue<>();

  /**
   * Priority queue of actions to perform when utterances are completed, ordered by ascending
   * utterance index.
   */
  private final PriorityQueue<UtteranceCompleteAction> mUtteranceCompleteActions =
      new PriorityQueue<>();

  /** Maps from utterance index to UtteranceRangeStartCallback. */
  private final HashMap<Integer, UtteranceRangeStartCallback> mUtteranceRangeStartCallbacks =
      new HashMap<>();

  /** The list of items to be spoken. */
  private List<FeedbackItem> feedbackQueue = Collections.synchronizedList(new ArrayList<>());

  /** The list for stopping or resuming voice feedback. */
  private ArrayList<FeedbackItem> savedFeedbackQueue;

  // There are two sets of speeches to be backup. When a speech is interrupted, it will be saved to
  // CACHED set. If the interrupt is caused by a pause command, the CACHED speech will be moved to
  // SAVED set. The SAVED set is the only storage for resume purpose. This will ensure 1: The
  // current speaking item won't get lost by interrupt. 2: If the interrupt is not triggered by
  // pause command, any already SAVED speech is free of destroy.
  private ArrayList<FeedbackItem> cachedFeedbackQueue;
  private @Nullable FeedbackItem cachedFeedbackItem;
  private @Nullable FeedbackFragmentsIterator cachedFragmentIterator = null;

  /** Keep the feedbackSavedTime to correlate it to the Pause gesture */
  private long feedbackSavedTime;

  /** The list of recently-spoken items. */
  private final LinkedList<FeedbackItem> mFeedbackHistory = new LinkedList<>();

  /** Talkback speech deliberately saved by a caller of saveLastUtterance() */
  private @Nullable FeedbackItem savedUtterance;

  private final Context mContext;

  /** The SpeechController delegate, used to provide callbacks. */
  private final Delegate mDelegate;

  /** The audio manager, used to query ringer volume. */
  private final AudioManager audioManager;

  /** The feedback controller, used for playing auditory icons and vibration */
  private final FeedbackController feedbackController;

  /** The text-to-speech service, used for speaking. */
  private final FailoverTextToSpeech failoverTts;

  private final boolean removeUnnecessarySpans;

  private boolean shouldHandleTtsCallBackInHandlerThread = true;

  private final boolean catchIndexOutOfBounds;

  /** Listener used for testing. */
  private SpeechControllerListener speechListener;

  private final Set<SpeechController.Observer> observers = new HashSet<>();

  /** An iterator of fragments currently being processed */
  private @Nullable FeedbackFragmentsIterator currentFragmentIterator = null;

  /** An iterator for stopping or resuming voice feedback. */
  private @Nullable FeedbackFragmentsIterator savedFragmentIterator = null;

  /** The item current being spoken, or {@code null} if the TTS is idle. */
  private @Nullable FeedbackItem currentFeedbackItem;

  /** The saved item before initializing the item current being spoken */
  private @Nullable FeedbackItem savedFeedbackItem;

  /** Whether we should request audio focus during speech. */
  private boolean useAudioFocus = false;

  /**
   * Whether speech plays on another output than media, which audio focus would then lower for no
   * reason. Null when unknown.
   */
  private @Nullable BooleanSupplier speechApartFromMedia;

  /**
   * Whether audio focus is held: from when it is granted until it is abandoned or lost. Main thread
   * only.
   */
  private boolean audioFocusHeld = false;

  /**
   * Whether the focus request is in Android's focus stack: from when it is granted until it is
   * abandoned or lost for good. A transient loss leaves it there, and it still has to be abandoned.
   * Main thread only.
   */
  private boolean audioFocusRequested = false;

  /** Lowers the media volume while speaking, when Audio ducking level isn't the system's. */
  private final MediaVolumeDucking mediaVolumeDucking;

  /**
   * How long audio focus is kept after speech ends. Speech that starts again in that time, as when
   * moving to the next item, keeps it, rather than abandoning and requesting it again, which are
   * calls to Android each time. Media stays ducked for up to this long after speech. The media
   * volume lowered by Audio ducking level is set back after this long too.
   */
  private static final long AUDIO_FOCUS_KEEP_MS = 500;

  private final Runnable abandonAudioFocus = this::abandonAudioFocus;

  /** The text-to-speech screen overlay. */
  private TextToSpeechOverlay ttsOverlay;

  /** Whether the speech controller should add utterance callbacks to FullScreenReadActor */
  private boolean injectFullScreenReadCallbacks;

  /** The utterance completed callback for FullScreenReadActor */
  private UtteranceCompleteRunnable fullScreenReadNextCallback;

  private final FailoverTtsListener failoverTtsListener;

  /**
   * The next utterance index; each utterance value will be constructed from this ever-increasing
   * index.
   */
  private int mNextUtteranceIndex = 0;

  /** Whether rate and pitch can change. */
  private boolean mUseIntonation = true;

  /** Whether reading punctuation can change. */
  private boolean mUsePunctuation = false;

  /** The options for the generated text formatting feedback. */
  private int formattingOptions = TextFormattingUtils.OPTION_NONE;

  /** The feedback mode for the generated text formatting feedback. */
  private int formattingFeedbackMode = TextFormattingUtils.FEEDBACK_MODE_NONE;

  private int punctuationVerbosity;

  /** The feedback of capital letter (default is "Cap") */
  @CapitalLetterHandlingMethod private int capLetterFeedback = CAPITAL_LETTERS_TYPE_SPEAK_CAP;

  // What to say for a letter when spelling, if not the letter. See setLetterSpeller.
  private @Nullable Function<CharSequence, @Nullable CharSequence> letterSpeller;

  /** The speech pitch adjustment for capital letters. */
  private static final float CAPITAL_LETTER_PITCH_RATE = 1.8f;

  private static final float CAPITAL_LETTER_PITCH_RATE_UPPER_BOUND = 2.0f;

  /** The speech rate adjustment (default is 1.0). */
  private float speechRate = 1.0f;

  private float speechPitch = DEFAULT_SPEECH_PITCH;

  /** The speech volume adjustment (default is 1.0). */
  private float speechVolume = 1.0f;

  /**
   * The TTS Id for an application, only used for retrieving a specific voice policy among sub
   * applications
   */
  @NonNull private String ttsSubAppId = "";

  /**
   * Whether the controller is currently speaking utterances. Used to check consistency of internal
   * speaking state.
   */
  private boolean mIsSpeaking;

  /** Indicates that we want to switch TTS silently, i.e. don't say "Using XYZ engine". */
  private boolean mSkipNextTTSChangeAnnouncement = false;

  private boolean ttsChangeAnnouncementEnabled = true;

  /** Records pause request */
  private boolean requestPause = false;

  /** Whether voice feedback is mute. */
  private boolean isMuteSpeech = false;

  /** The voice the result of commands is said with, or null for the speech engine. */
  private volatile @Nullable CommandVoice commandVoice;

  /** Sets the voice profile that items flagged {@link FeedbackItem#FLAG_COMMAND_FEEDBACK} use. */
  public void setCommandVoice(@Nullable CommandVoice voice) {
    commandVoice = voice;
  }

  /** The voice the popups are said with, or null for the speech engine. */
  private volatile @Nullable CommandVoice popupVoice;

  /** Sets the voice profile that items flagged {@link FeedbackItem#FLAG_POPUP_FEEDBACK} use. */
  public void setPopupVoice(@Nullable CommandVoice voice) {
    popupVoice = voice;
  }

  /** The voice the caller of an incoming call is said with, or null for the speech engine. */
  private volatile @Nullable CommandVoice callerVoice;

  /** Sets the voice profile that items flagged {@link FeedbackItem#FLAG_CALLER_FEEDBACK} use. */
  public void setCallerVoice(@Nullable CommandVoice voice) {
    callerVoice = voice;
  }

  /** The voice the keyboard echo is said with, or null for the speech engine. */
  private volatile @Nullable CommandVoice keyboardEchoVoice;

  /** Sets the voice profile that items flagged {@link FeedbackItem#FLAG_KEYBOARD_ECHO} use. */
  public void setKeyboardEchoVoice(@Nullable CommandVoice voice) {
    keyboardEchoVoice = voice;
  }

  /** The voice profile that {@code item} is said with, or null for the speech engine. */
  private @Nullable CommandVoice profileVoiceFor(FeedbackItem item) {
    if (item.hasFlag(FeedbackItem.FLAG_CALLER_FEEDBACK)) {
      // The caller has its own voice. Without one, Say caller, which is also command feedback, is
      // said in the command feedback voice, and the rest in SandFly's.
      final CommandVoice caller = callerVoice;
      if (caller != null && caller.isActive()) {
        return caller;
      }
    }
    if (item.hasFlag(FeedbackItem.FLAG_COMMAND_FEEDBACK)) {
      return commandVoice;
    }
    if (item.hasFlag(FeedbackItem.FLAG_POPUP_FEEDBACK)) {
      return popupVoice;
    }
    if (item.hasFlag(FeedbackItem.FLAG_KEYBOARD_ECHO)) {
      // Null without a voice profile, so that the speech engine gets typed characters as directly
      // as other speech.
      final CommandVoice echo = keyboardEchoVoice;
      return echo != null && echo.isActive() ? echo : null;
    }
    return null;
  }

  /** Whether muted speech still plays its earcons and haptics, as when the user turned speech off. */
  private boolean playFeedbackWhileMuted = false;

  /** Records whether should silence speech */
  private boolean shouldSilentSpeech = false;

  /** Records whether should silence speech */
  private boolean sourceIsVolumeControl = false;

  /** The cached inline formatting history for the last speech. */
  @VisibleForTesting @Nullable InlineFormattingHistory cachedInlineFormattingHistory = null;

  public SpeechControllerImpl(
      Context context, Delegate delegate, FeedbackController feedbackController) {
    this(
        context,
        delegate,
        feedbackController,
        new FailoverTextToSpeech(context, /* enableSpeechCache= */ false),
        /* removeUnnecessarySpans= */ false,
        /* catchIndexOutOfBounds= */ false,
        /* ttsSubAppId= */ "");
  }

  public SpeechControllerImpl(
      Context context,
      Delegate delegate,
      FeedbackController feedbackController,
      @NonNull String ttsSubAppId) {
    this(
        context,
        delegate,
        feedbackController,
        new FailoverTextToSpeech(context, /* enableSpeechCache= */ false),
        /* removeUnnecessarySpans= */ false,
        /* catchIndexOutOfBounds= */ false,
        ttsSubAppId);
  }

  public SpeechControllerImpl(
      Context context,
      Delegate delegate,
      FeedbackController feedbackController,
      boolean removeUnnecessarySpans,
      boolean catchIndexOutOfBound,
      @NonNull String ttsSubAppId,
      boolean enableSpeechCache) {
    this(
        context,
        delegate,
        feedbackController,
        new FailoverTextToSpeech(context, enableSpeechCache),
        removeUnnecessarySpans,
        catchIndexOutOfBound,
        ttsSubAppId);
  }

  @VisibleForTesting
  public SpeechControllerImpl(
      Context context,
      Delegate delegate,
      FeedbackController feedbackController,
      FailoverTextToSpeech failOverTts,
      boolean removeUnnecessarySpans) {
    this(
        context,
        delegate,
        feedbackController,
        failOverTts,
        removeUnnecessarySpans,
        /* catchIndexOutOfBounds= */ false,
        /* ttsSubAppId= */ "");
  }

  @VisibleForTesting
  public SpeechControllerImpl(
      Context context,
      Delegate delegate,
      FeedbackController feedbackController,
      FailoverTextToSpeech failOverTts,
      boolean removeUnnecessarySpans,
      @NonNull String ttsSubAppId) {
    this(
        context,
        delegate,
        feedbackController,
        failOverTts,
        removeUnnecessarySpans,
        /* catchIndexOutOfBounds= */ false,
        ttsSubAppId);
  }

  private SpeechControllerImpl(
      Context context,
      Delegate delegate,
      FeedbackController feedbackController,
      FailoverTextToSpeech failOverTts,
      boolean removeUnnecessarySpans,
      boolean catchIndexOutOfBounds,
      @NonNull String ttsSubAppId) {
    mContext = context;
    mDelegate = delegate;
    this.ttsSubAppId = ttsSubAppId;

    FormFactorUtils.initialize(mContext);
    audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
    mediaVolumeDucking = MediaVolumeDucking.create(mContext, audioManager);

    failoverTts = failOverTts;
    failoverTtsListener = createFailoverTtsListener();
    failoverTts.addListener(failoverTtsListener);

    this.feedbackController = feedbackController;
    injectFullScreenReadCallbacks = false;
    this.removeUnnecessarySpans = removeUnnecessarySpans;
    this.catchIndexOutOfBounds = catchIndexOutOfBounds;
  }

  private FailoverTtsListener createFailoverTtsListener() {

    return new FailoverTextToSpeech.FailoverTtsListener() {
      @Override
      public void onBeforeUtteranceRequested(
          String utteranceId, UtteranceInfoCombo utteranceInfoCombo) {
        // Do nothing.
      }

      @Override
      public void onTtsInitialized(boolean wasSwitchingEngines, String enginePackageName) {
        SpeechControllerImpl.this.onTtsInitialized(wasSwitchingEngines);
      }

      @Override
      public void onUtteranceStarted(String utteranceId) {
        SpeechControllerImpl.this.onFragmentStarted(utteranceId);
      }

      @Override
      public void onUtteranceRangeStarted(String utteranceId, int start, int end) {
        SpeechControllerImpl.this.onFragmentRangeStarted(utteranceId, start, end);
      }

      @Override
      public void onUtteranceCompleted(String utteranceId, boolean success) {
        // Utterances from FailoverTts are considered fragments in SpeechControllerImpl
        SpeechControllerImpl.this.onFragmentCompleted(
            utteranceId, success, /* advance= */ true, /* notifyObserver= */ true);
      }

      @Override
      public void onDefaultPitchChanged(float pitch) {
        for (SpeechController.Observer observer : observers) {
          observer.onDefaultPitchChanged(pitch);
        }
      }

      @Override
      public void onDefaultRateChanged(float rate) {
        for (SpeechController.Observer observer : observers) {
          observer.onDefaultRateChanged(rate);
        }
      }
    };
  }

  @Override
  public void setTTSChangeAnnouncementEnabled(boolean enabled) {
    ttsChangeAnnouncementEnabled = enabled;
  }

  /**
   * @return {@code true} if the speech controller is currently speaking.
   */
  @Override
  public boolean isSpeaking() {
    return mIsSpeaking;
  }

  /** The screen-off count of {@link KeepScreenOn} when the phone was last seen unlocked, or -1. */
  private volatile int unlockedAtScreenOffCount = -1;

  /**
   * Whether the keyguard is showing. Once it isn't, it isn't asked again until the screen turns
   * off, so that speech doesn't ask Android each time.
   */
  private boolean isDeviceLocked() {
    int screenOffCount = KeepScreenOn.screenOffCount();
    if (unlockedAtScreenOffCount == screenOffCount) {
      return false;
    }
    boolean locked = ScreenMonitor.isDeviceLocked(mContext);
    if (!locked) {
      unlockedAtScreenOffCount = screenOffCount;
    }
    return locked;
  }

  /** The item being spoken, or null when nothing is. Main thread only. */
  public @Nullable FeedbackItem getSpokenItem() {
    return mIsSpeaking ? currentFeedbackItem : null;
  }

  @Override
  public boolean readyToPause() {
    // Speech is still playing when the pause gesture did not start a new touch interaction, for
    // example right after a swipe. Then pause the current speech, not an older saved copy.
    if (currentFeedbackItem != null) {
      return true;
    }
    long delta = SystemClock.uptimeMillis() - feedbackSavedTime;
    return cachedFeedbackItem != null && delta <= SAVED_FEEDBACK_FOR_PAUSE_TIME;
  }

  @Override
  public void addObserver(@UnknownInitialization(Observer.class) Observer observer) {
    observers.add(observer);
  }

  @Override
  public void removeObserver(SpeechController.Observer observer) {
    observers.remove(observer);
  }

  /** Sets the check of whether speech plays on another output than media. */
  public void setSpeechApartFromMedia(@Nullable BooleanSupplier speechApartFromMedia) {
    this.speechApartFromMedia = speechApartFromMedia;
  }

  public void setUseAudioFocus(boolean useAudioFocus) {
    this.useAudioFocus = useAudioFocus;
    if (!this.useAudioFocus) {
      LogUtils.v(TAG, "Abandon Audio Focus.");
      mHandler.removeCallbacks(abandonAudioFocus);
      mediaVolumeDucking.restore();
      audioFocusHeld = false;
      audioFocusRequested = false;
      if (BuildVersionUtils.isAtLeastO()) {
        audioManager.abandonAudioFocusRequest(mAudioFocusRequest);
      } else {
        audioManager.abandonAudioFocus(mAudioFocusListener);
      }
    }
  }

  /**
   * Sets the percentage of the media volume kept while speaking, or {@link
   * MediaVolumeDucking#SYSTEM} for Android's ducking. A media volume lowered now is set back.
   */
  public void setAudioDuckingPercent(int percent) {
    if (!mediaVolumeDucking.setPercent(percent)) {
      return;
    }
    if (mediaVolumeDucking.isEnabled() && audioFocusRequested) {
      // Audio focus would duck media as well.
      abandonAudioFocus();
    }
  }

  /** Sets what is told each media volume that Audio ducking level is about to set. */
  public void setBeforeMediaVolumeChange(@Nullable IntConsumer beforeChange) {
    mediaVolumeDucking.setBeforeChange(beforeChange);
  }

  /**
   * Sets back a media volume that Audio ducking level left lowered when SandFly stopped before
   * speech ended, unless it changed since.
   */
  public void restoreLoweredMediaVolume() {
    mediaVolumeDucking.restoreSaved();
  }

  /**
   * Abandons audio focus, if the request is in the focus stack, held or lost for a time, and sets
   * back the media volume lowered while speaking.
   */
  private void abandonAudioFocus() {
    mHandler.removeCallbacks(abandonAudioFocus);
    mediaVolumeDucking.restore();
    if (!audioFocusRequested) {
      return;
    }
    audioFocusHeld = false;
    audioFocusRequested = false;
    if (BuildVersionUtils.isAtLeastO()) {
      audioManager.abandonAudioFocusRequest(mAudioFocusRequest);
    } else {
      audioManager.abandonAudioFocus(mAudioFocusListener);
    }
  }

  public void setUseIntonation(boolean useIntonation) {
    mUseIntonation = useIntonation;
  }

  public void setFormattingOptions(int options) {
    this.formattingOptions = options;
  }

  public void setFormattingFeedbackMode(int feedbackMode) {
    this.formattingFeedbackMode = feedbackMode;
  }

  public void setUsePunctuation(boolean usePunctuation) {
    mUsePunctuation = usePunctuation;
  }

  public void setPunctuationVerbosity(@PunctuationVerbosity int punctuationVerbosity) {
    this.punctuationVerbosity = punctuationVerbosity;
    SpeechCleanupUtils.setPunctuationVerbosity(punctuationVerbosity);
    // TalkBack handles speaking punctuation if Speak punctuation verbosity preference is All or
    // Most except Some. At None, makeSpeakablePunctuation leaves punctuation out.
    mUsePunctuation = punctuationVerbosity == ALL || punctuationVerbosity == MOST;
  }

  public void setCapLetterFeedback(@CapitalLetterHandlingMethod int capLetterFeedback) {
    this.capLetterFeedback = capLetterFeedback;
  }

  public void setSpeechPitch(float speechPitch) {
    if (this.speechPitch != speechPitch) {
      this.speechPitch = speechPitch;
      for (SpeechController.Observer observer : observers) {
        observer.onSpeechPitchChanged(speechPitch);
      }
    }
  }

  public void setSpeechRate(float speechRate) {
    if (this.speechRate != speechRate) {
      this.speechRate = speechRate;
      for (SpeechController.Observer observer : observers) {
        observer.onSpeechRateChanged(speechRate);
      }
    }
  }

  @VisibleForTesting
  public float getSpeechRate() {
    return speechRate;
  }

  public void setSpeechVolume(float speechVolume) {
    this.speechVolume = speechVolume;
  }

  /**
   * @return {@code true} if the speech controller has feedback queued up to speak
   */
  private boolean isSpeechQueued() {
    return !feedbackQueue.isEmpty();
  }

  @Override
  public boolean isSpeakingOrSpeechQueued() {
    return isSpeaking() || isSpeechQueued();
  }

  /** Read-only limited interface for reading speech state from parent SpeechController. */
  public class State {
    public boolean isSpeaking() {
      return SpeechControllerImpl.this.isSpeaking();
    }

    /** Whether speech is playing or waiting in the queue. */
    public boolean isSpeakingOrQueued() {
      return SpeechControllerImpl.this.isSpeakingOrSpeechQueued();
    }

    /**
     * In addition to check any feedback items are queued or spoken by {@link
     * #isSpeakingOrSpeechQueued()}, this method excludes the feedback items which are tagged with
     * {@code FeedbackItem#FLAG_SOURCE_IS_VOLUME_CONTROL}. That is used to identify the items
     * generated by Volume control UI.
     */
    public boolean isSpeakingOrQueuedAndNotSourceIsVolumeAnnouncement() {
      return !sourceIsVolumeControl && SpeechControllerImpl.this.isSpeakingOrSpeechQueued();
    }

    public @Nullable Set<Voice> getVoices() {
      return SpeechControllerImpl.this.getVoices();
    }

    public @Nullable Set<Locale> getLanguages() {
      return getLanguages("");
    }

    public @Nullable Set<Locale> getLanguages(@NonNull String ttsSubAppId) {
      return SpeechControllerImpl.this.getLanguages(ttsSubAppId);
    }
  }

  /** Read-only interface for reading speech state. */
  public final State state = new State();

  @Override
  public void setSpeechListener(SpeechControllerListener speechListener) {
    this.speechListener = speechListener;
  }

  /** Speaks the usual way from now on, rather than through low-latency audio. */
  public void speakWithoutLowLatencyAudio() {
    failoverTts.speakWithoutLowLatencyAudio();
  }

  @Override
  public void setHandleTtsCallbackInHandlerThread(boolean shouldHandleTtsCallBackInHandlerThread) {
    this.shouldHandleTtsCallBackInHandlerThread = shouldHandleTtsCallBackInHandlerThread;
    failoverTts.setHandleTtsCallbackInHandlerThread(shouldHandleTtsCallBackInHandlerThread);
  }

  /**
   * Sets whether the SpeechControllerImpl should inject utterance completed callbacks for advancing
   * continuous reading.
   */
  @Override
  public void setShouldInjectAutoReadingCallbacks(
      boolean shouldInject, UtteranceCompleteRunnable nextItemCallback) {
    fullScreenReadNextCallback = shouldInject ? nextItemCallback : null;
    injectFullScreenReadCallbacks = shouldInject;

    if (!shouldInject) {
      removeUtteranceCompleteAction(nextItemCallback);
    }
  }

  /**
   * Forces a reload of the user's preferred TTS engine, if it is available and the current TTS
   * engine is not the preferred engine.
   *
   * @param quiet suppresses the "Using XYZ engine" message if the TTS engine changes
   */
  public void updateTtsEngine(boolean quiet) {
    mSkipNextTTSChangeAnnouncement = quiet;
    failoverTts.updateDefaultEngine();
  }

  /**
   * Gets the {@link FailoverTextToSpeech} instance that is serving as a text-to-speech service.
   *
   * @return The text-to-speech service.
   */
  @Override
  public FailoverTextToSpeech getFailoverTts() {
    return failoverTts;
  }

  @Override
  public boolean isTtsReady() {
    return failoverTts.isReady();
  }

  @Override
  public void setVoice(Voice voice) {
    failoverTts.setVoice(voice);
  }

  @Override
  public @Nullable Voice getVoice() {
    try {
      if (failoverTts.isReady()) {
        return failoverTts.getEngineInstance().getVoice();
      }

      LogUtils.w(TAG, "Attempted to get voice before TTS was initialized.");
      return null;
    } catch (RuntimeException e) {
      LogUtils.e(TAG, "TTS client crashed while getting voice.");
      e.printStackTrace();
      return null;
    }
  }

  @Override
  public @Nullable Set<Voice> getVoices() {
    try {
      if (failoverTts.isReady()) {
        @Nullable Set<Voice> voices = failoverTts.getVoices();
        // A copy, since callers may change it.
        return voices == null ? null : new HashSet<>(voices);
      }

      LogUtils.w(TAG, "Attempted to get voices before TTS was initialized.");
      return null;
    } catch (Exception e) {
      LogUtils.e(TAG, "TTS client crashed while generating language menu items");
      e.printStackTrace();
      return null;
    }
  }

  @Override
  public @Nullable Set<Voice> getVoices(@NonNull String ttsSubAppId) {
    Set<Voice> voices = getVoices();
    if (voices == null) {
      return null;
    }
    return voices.stream()
        .filter(voice -> voice.getFeatures().contains(ttsSubAppId))
        .collect(toCollection(HashSet::new));
  }

  @Override
  public @Nullable Voice getDefaultVoiceForS2S() {
    try {
      if (failoverTts.isReady()) {
        return failoverTts.getEngineInstance().getDefaultVoice();
      }

      LogUtils.w(TAG, "Attempted to get voices before TTS was initialized.");
      return null;
    } catch (RuntimeException e) {
      LogUtils.e(TAG, "TTS client crashed while getting voices");
      e.printStackTrace();
      return null;
    }
  }

  private @Nullable Set<Locale> getLanguages(@NonNull String ttsSubAppId) {
    Set<Voice> voices = getVoices();
    if (voices == null) {
      return null;
    }

    // If caller specified a ttsSubAppId, we should filter the voices by that id. If no voice is
    // found, return null.
    if (!ttsSubAppId.isEmpty()) {
      if (voices.stream().noneMatch(voice -> voice.getFeatures().contains(ttsSubAppId))) {
        return null;
      }
    }

    // Using Set because there are many duplicate Voice in TextToSpeech.getVoices().
    Set<Locale> languagesAvailable = new HashSet<>();

    for (Voice voice : voices) {
      Set<String> features = voice.getFeatures();
      // Filtering the installed voices to add to the menu
      if ((features != null)
          && !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
          && !voice.isNetworkConnectionRequired()) {
        languagesAvailable.add(voice.getLocale());
      }
    }

    return languagesAvailable;
  }

  /** Repeats the last spoken utterance. */
  public boolean repeatLastUtterance() {
    return repeatUtterance(getLastUtterance());
  }

  /**
   * Repeats the last spoken phrase once at {@code rateMultiple} times the rate it was said at, in
   * the same voice. It stays the last phrase in the history, and repeating it again says it at the
   * usual rate.
   */
  public boolean repeatLastUtteranceSlower(float rateMultiple) {
    return repeatUtterance(getLastUtterance(), rateMultiple);
  }

  /** Copies saved talkback speech to clipboard. */
  public boolean copySavedUtteranceToClipboard(EventId eventId) {
    return copyUtteranceToClipboard(savedUtterance, eventId);
  }

  /** Copies the last phrase spoken by TalkBack to clipboard */
  public boolean copyLastUtteranceToClipboard(EventId eventId) {
    return copyUtteranceToClipboard(getLastUtterance(), eventId);
  }

  /**
   * The text of the last phrase spoken as Copy last spoken phrase copies it, or null when there is
   * none.
   */
  public @Nullable CharSequence getLastUtteranceCopyableText() {
    return copyableText(getLastUtterance());
  }

  /**
   * The text of {@code item} as it was on screen, such as emoji, not the words speech used: the
   * text before the script speech filter, the dictionary and other speech processing, when the
   * item kept it.
   */
  @VisibleForTesting
  static @Nullable CharSequence copyableText(@Nullable FeedbackItem item) {
    if (item == null) {
      return null;
    }
    @Nullable CharSequence source = item.getTextBeforeProcessing();
    if (source == null) {
      source = item.getAggregateText();
    }
    return EmojiSpeech.restoreOriginalText(SpannableUtils.getCopyableText(source));
  }

  /** Copies a phrase spoken by TalkBack to clipboard */
  public boolean copyUtteranceToClipboard(FeedbackItem item, EventId eventId) {
    CharSequence copyableText = copyableText(item);

    if (TextUtils.isEmpty(copyableText)) {
      return false;
    }

    final ClipboardManager clipboard =
        (ClipboardManager) mContext.getSystemService(Context.CLIPBOARD_SERVICE);
    ClipData clip = ClipData.newPlainText(null, copyableText);
    clipboard.setPrimaryClip(clip);
    ClipboardHistory.record(mContext, copyableText);

    // Verify that we actually have the utterance on the clipboard
    if (FeatureSupport.supportReadClipboard()) {
      clip = clipboard.getPrimaryClip();
    }
    if (clip != null && clip.getItemCount() > 0 && clip.getItemAt(0).getText() != null) {
      speak(
          mContext.getString(
              R.string.template_text_copied, clip.getItemAt(0).getText().toString()) /* text */,
          QUEUE_MODE_INTERRUPT /* queue mode */,
          // Kept out of the history, so the copied phrase stays the last spoken phrase.
          FeedbackItem.FLAG_NO_HISTORY
              | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
              | FeedbackItem.FLAG_COMMAND_FEEDBACK /* flags */,
          null /* speech params */,
          eventId);
      return true;
    } else {
      return false;
    }
  }

  /** Saves most recent talkback speech. */
  public void saveLastUtterance() {
    savedUtterance = getLastUtterance();
  }

  /** Returns the saved utterance if any. */
  public @Nullable FeedbackItem getSavedUtterance() {
    return savedUtterance;
  }

  /** Returns {@code true} if SpeechControllerImpl should interrupt speech */
  public boolean getShouldSilentSpeech() {
    return shouldSilentSpeech;
  }

  public void setSilenceSpeech(boolean shouldSlientSpeech) {
    this.shouldSilentSpeech = shouldSlientSpeech;
  }

  /** Returns the last spoken utterance. */
  public @Nullable FeedbackItem getLastUtterance() {
    if (mFeedbackHistory.isEmpty()) {
      return null;
    }
    return mFeedbackHistory.getLast();
  }

  /** Re-speaks saved talkback speech. */
  public boolean repeatSavedUtterance() {
    return repeatUtterance(savedUtterance);
  }

  /** Repeats the provided utterance. */
  public boolean repeatUtterance(@Nullable FeedbackItem item) {
    return repeatUtterance(item, /* rateMultiple= */ 1f);
  }

  /** Repeats the provided utterance at {@code rateMultiple} times the rate it was said at. */
  private boolean repeatUtterance(@Nullable FeedbackItem item, float rateMultiple) {
    if (item == null) {
      return false;
    }
    /*
     * We copy and speak the last item with history enabled.
     * This guarantees that it is consistently the last item in the history.
     * Otherwise the window title will be spoken when the context menu closes
     * and if the user invokes this action again, it will repeat the window title.
     */
    final FeedbackItem newItem = new FeedbackItem(item);
    newItem.addFlag(
        FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
    // Not dropped as a duplicate of the phrase it repeats.
    newItem.removeFlag(FeedbackItem.FLAG_SKIP_DUPLICATE);
    newItem.setRateMultiple(rateMultiple);
    speak(
        /* item= */ newItem,
        /* queueMode= */ QUEUE_MODE_BIT_FLUSH_ALL,
        /* startAction= */ null,
        /* rangeStartCallback= */ null,
        /* completedAction= */ null);
    return true;
  }

  /**
   * Sets what to say for a letter when spelling, such as its phonetic word, or {@code null} to say
   * the letter. The function returns {@code null} for a character to say it as usual.
   */
  public void setLetterSpeller(@Nullable Function<CharSequence, @Nullable CharSequence> speller) {
    letterSpeller = speller;
  }

  /** Spells the last spoken utterance at {@code rateMultiple} times the speech rate. */
  public boolean spellLastUtterance(float rateMultiple) {
    FeedbackItem last = getLastUtterance();
    return (last == null) ? false : spellUtterance(last, rateMultiple);
  }

  /** Spells the saved speech at {@code rateMultiple} times the speech rate. */
  public boolean spellSavedUtterance(float rateMultiple) {
    return (savedUtterance == null) ? false : spellUtterance(savedUtterance, rateMultiple);
  }

  /** Spells the given utterance at {@code rateMultiple} times the speech rate. */
  public boolean spellUtterance(FeedbackItem utterance, float rateMultiple) {
    // Spell what was on screen, such as emoji, not the words speech used for it.
    CharSequence text = EmojiSpeech.restoreOriginalText(utterance.getAggregateText());
    /*
     * We spell the utterance then append a copy of the original utterance to the history.
     * This guarantees that it is consistently the last item in the history.
     * Otherwise the window title will be spoken when the context menu closes
     * and if the user invokes this action again, it will spell the window title.
     */
    boolean result = spellUtterance(text, rateMultiple);
    final FeedbackItem newUtterance = new FeedbackItem(utterance);
    while (mFeedbackHistory.size() >= MAX_HISTORY_ITEMS) {
      mFeedbackHistory.remove(mFeedbackHistory.peek());
    }
    mFeedbackHistory.addLast(newUtterance);
    return result;
  }

  /** Spells the text at {@code rateMultiple} times the speech rate. */
  public boolean spellUtterance(CharSequence text, float rateMultiple) {
    if (TextUtils.isEmpty(text)) {
      return false;
    }

    // Each capital letter is marked and said apart, so that only it has the pitch or sound for
    // capital letters, not all the spelled text after a capital letter at its start.
    final boolean markCapitals =
        capLetterFeedback == CAPITAL_LETTERS_TYPE_PITCH
            || capLetterFeedback == CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK;
    final SpannableStringBuilder builder = new SpannableStringBuilder();
    for (int i = 0; i < text.length(); i++) {
      // An emoji, which may be many characters, is spelled as one, by its name.
      int emojiEnd = EmojiSpeech.emojiEnd(mContext, text, i);
      if (emojiEnd > i) {
        StringBuilderUtils.appendWithSeparator(builder, text.subSequence(i, emojiEnd));
        i = emojiEnd - 1;
        continue;
      }
      // A character outside the BMP is spelled whole, not as its two surrogates. The symbol names
      // cover BMP characters only.
      final int codePoint = Character.codePointAt(text, i);
      final int charCount = Character.charCount(codePoint);
      final String character = new String(Character.toChars(codePoint));
      final String cleanedChar =
          (charCount == 1)
              ? SpeechCleanupUtils.getCleanValueFor(mContext, text.charAt(i))
              : character;
      i += charCount - 1;
      @Nullable CharSequence spelledLetter =
          (letterSpeller == null) ? null : letterSpeller.apply(character);

      CharSequence spelled = (spelledLetter == null) ? cleanedChar : spelledLetter;
      if (markCapitals && Character.isUpperCase(codePoint) && !CapitalLetterSpan.covers(spelled)) {
        SpannableString marked = new SpannableString(spelled);
        marked.setSpan(
            new CapitalLetterSpan(), 0, marked.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spelled = marked;
      }
      StringBuilderUtils.appendWithSeparator(builder, spelled);
    }
    SpeakOptions options = SpeakOptions.create();
    options.mQueueMode = QUEUE_MODE_BIT_INTERRUPT | QUEUE_MODE_BIT_UNINTERRUPTIBLE_BY_NEW_SPEECH;
    options.mFlags =
        FeedbackItem.FLAG_NO_HISTORY
            | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
            | FeedbackItem.FLAG_CAPITAL_LETTERS_APART;
    options.mUtteranceGroup = UTTERANCE_GROUP_DEFAULT;
    options.mRateMultiple = rateMultiple;
    speak(builder, /* eventId= */ null, options);
    return true;
  }

  /** Speaks the name of the currently active TTS engine. */
  private void speakCurrentEngine() {
    final CharSequence engineLabel = failoverTts.getEngineLabel();
    if (TextUtils.isEmpty(engineLabel)) {
      return;
    }

    final String text = mContext.getString(R.string.template_current_tts_engine, engineLabel);

    EventId eventId = EVENT_ID_UNTRACKED; // Not tracking performance for TTS initialization.
    speak(
        text,
        null,
        null,
        0,
        FeedbackItem.FLAG_NO_HISTORY
            | FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE
            | FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE,
        UTTERANCE_GROUP_DEFAULT,
        null,
        null,
        eventId);
  }

  /**
   * @see #speak(CharSequence, Set, Set, int, int, int, Bundle, Bundle, UtteranceStartRunnable,
   *     UtteranceRangeStartCallback, UtteranceCompleteRunnable, EventId)
   */
  @Override
  public void speak(
      CharSequence text,
      int queueMode,
      int flags,
      @Nullable Bundle speechParams,
      @Nullable EventId eventId) {
    speak(text, null, null, queueMode, flags, UTTERANCE_GROUP_DEFAULT, speechParams, null, eventId);
  }

  /**
   * @see #speak(CharSequence, Set, Set, int, int, int, Bundle, Bundle, UtteranceStartRunnable,
   *     UtteranceRangeStartCallback, UtteranceCompleteRunnable, EventId)
   */
  @Override
  public void speak(
      CharSequence text,
      int queueMode,
      int flags,
      @Nullable Bundle speechParams,
      @Nullable UtteranceStartRunnable startingAction,
      @Nullable UtteranceRangeStartCallback rangeStartCallback,
      @Nullable UtteranceCompleteRunnable completedAction,
      EventId eventId) {
    speak(
        text,
        null,
        null,
        queueMode,
        flags,
        UTTERANCE_GROUP_DEFAULT,
        speechParams,
        null,
        startingAction,
        rangeStartCallback,
        completedAction,
        eventId);
  }

  /**
   * @see #speak(CharSequence, Set, Set, int, int, int, Bundle, Bundle, UtteranceStartRunnable,
   *     UtteranceRangeStartCallback, UtteranceCompleteRunnable, EventId)
   */
  @Override
  public void speak(
      CharSequence text,
      @Nullable Set<Integer> earcons,
      @Nullable Set<Integer> haptics,
      int queueMode,
      int flags,
      int uttranceGroup,
      @Nullable Bundle speechParams,
      @Nullable Bundle nonSpeechParams,
      @Nullable EventId eventId) {
    speak(
        text,
        earcons,
        haptics,
        queueMode,
        flags,
        uttranceGroup,
        speechParams,
        nonSpeechParams,
        null,
        null,
        null,
        eventId);
  }

  /**
   * @see #speak(CharSequence, Set, Set, int, int, int, Bundle, Bundle, UtteranceStartRunnable,
   *     UtteranceRangeStartCallback, UtteranceCompleteRunnable, EventId)
   */
  @Override
  public void speak(CharSequence text, @Nullable EventId eventId, @Nullable SpeakOptions options) {
    if (options == null) {
      options = SpeakOptions.create();
    }
    speak(
        text,
        options.mEarcons,
        options.mHaptics,
        options.mQueueMode,
        options.mFlags,
        options.mUtteranceGroup,
        options.mSpeechParams,
        options.mNonSpeechParams,
        options.mStartingAction,
        options.mRangeStartCallback,
        options.mCompletedAction,
        options.mRateMultiple,
        eventId);
  }

  @Override
  public void addSpeech(
      CharSequence text,
      LoadSpeechResultNotifier resultNotifier,
      @Nullable Bundle speechParams,
      @Nullable EventId eventId) {
    final HashMap<String, String> params = new HashMap<>();

    // Add all custom speech parameters.
    if (speechParams != null) {
      for (String key : speechParams.keySet()) {
        params.put(key, String.valueOf(speechParams.get(key)));
      }
    }

    float pitch =
        speechPitch * (mUseIntonation ? parseFloatParam(params, SpeechParam.PITCH, 1) : 1);
    final float rate =
        speechRate * (mUseIntonation ? parseFloatParam(params, SpeechParam.RATE, 1) : 1);

    failoverTts.addSpeech(text, resultNotifier, pitch, rate, eventId);
  }

  @Override
  public void removeSpeech(SpeechInfo speechInfo) {
    failoverTts.removeSpeech(speechInfo);
  }

  @Override
  public void cleanCache() {
    failoverTts.cleanCache();
  }

  @Override
  public long getCacheSizeMb() {
    return failoverTts.getCacheSizeMb();
  }

  /** Toggle the voice feedback flag with additional state change notification. */
  @Override
  public void toggleVoiceFeedback() {
    if (isMuteSpeech) {
      // Un-mute the speech, then speak the state.
      isMuteSpeech = false;
      playFeedbackWhileMuted = false;
      speak(
          mContext.getString(R.string.function_on),
          QUEUE_MODE_BIT_UNINTERRUPTIBLE_BY_NEW_SPEECH,
          FeedbackItem.FLAG_FORCE_FEEDBACK_ALL,
          /* speechParams= */ null,
          EVENT_ID_UNTRACKED);
    } else {
      // Speak the state before mute the speech feedback.
      speak(
          mContext.getString(R.string.function_off),
          QUEUE_MODE_BIT_UNINTERRUPTIBLE_BY_NEW_SPEECH,
          FeedbackItem.FLAG_FORCE_FEEDBACK_ALL,
          /* speechParams= */ null,
          EVENT_ID_UNTRACKED);
      isMuteSpeech = true;
      playFeedbackWhileMuted = true;
    }
  }

  @Override
  public boolean isMute() {
    return isMuteSpeech;
  }

  @Override
  public void setMute(boolean mute) {
    isMuteSpeech = mute;
    playFeedbackWhileMuted = false;
  }

  /**
   * Cleans up and speaks an <code>utterance</code>. The <code>queueMode</code> determines whether
   * the speech will interrupt or wait on queued speech events.
   *
   * <p>This method does nothing if the text to speak is empty. See {@link
   * TextUtils#isEmpty(CharSequence)} for implementation.
   *
   * <p>See {@link SpeechCleanupUtils#cleanUp} for text clean-up implementation.
   *
   * @param text The text to speak.
   * @param earcons The set of earcon IDs to play.
   * @param haptics The set of vibration patterns to play.
   * @param queueMode The queue mode to use for speaking. One of:
   *     <ul>
   *       <li>{@link #QUEUE_MODE_INTERRUPT}
   *       <li>{@link #QUEUE_MODE_QUEUE}
   *       <li>{@link #QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH}
   *       <li>{@link #QUEUE_MODE_CAN_IGNORE_INTERRUPTS}
   *       <li>{@link #QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS}
   *       <li>{@link #QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH}
   *     </ul>
   *
   * @param flags Bit mask of speaking flags. Use {@code 0} for no flags, or a combination of the
   *     flags defined in {@link FeedbackItem}
   * @param speechParams Speaking parameters. Not all parameters are supported by all engines. One
   *     of:
   *     <ul>
   *       <li>{@link SpeechParam#PITCH}
   *       <li>{@link SpeechParam#RATE}
   *       <li>{@link SpeechParam#VOLUME}
   *     </ul>
   *
   * @param nonSpeechParams Non-Speech parameters. Optional, but can include {@link
   *     Utterance#KEY_METADATA_EARCON_RATE} and {@link Utterance#KEY_METADATA_EARCON_VOLUME}
   * @param startAction The action to run before this utterance starts.
   * @param rangeStartCallback The callback to update the range of utterance being spoken.
   * @param completedAction The action to run after this utterance has been spoken.
   */
  @Override
  public void speak(
      CharSequence text,
      @Nullable Set<Integer> earcons,
      @Nullable Set<Integer> haptics,
      int queueMode,
      int flags,
      int utteranceGroup,
      @Nullable Bundle speechParams,
      @Nullable Bundle nonSpeechParams,
      @Nullable UtteranceStartRunnable startAction,
      @Nullable UtteranceRangeStartCallback rangeStartCallback,
      @Nullable UtteranceCompleteRunnable completedAction,
      @Nullable EventId eventId) {
    speak(
        text,
        earcons,
        haptics,
        queueMode,
        flags,
        utteranceGroup,
        speechParams,
        nonSpeechParams,
        startAction,
        rangeStartCallback,
        completedAction,
        /* rateMultiple= */ 1f,
        eventId);
  }

  /** Speaks {@code text} at {@code rateMultiple} times the speech rate. */
  private void speak(
      CharSequence text,
      @Nullable Set<Integer> earcons,
      @Nullable Set<Integer> haptics,
      int queueMode,
      int flags,
      int utteranceGroup,
      @Nullable Bundle speechParams,
      @Nullable Bundle nonSpeechParams,
      @Nullable UtteranceStartRunnable startAction,
      @Nullable UtteranceRangeStartCallback rangeStartCallback,
      @Nullable UtteranceCompleteRunnable completedAction,
      float rateMultiple,
      @Nullable EventId eventId) {

    OutputMirror.speech(text, queueMode, flags);
    if (isMuteSpeech) {
      LogUtils.v(TAG, "Voice feedback is off.");
      // The sounds and vibrations of the utterance still play, like those that come without
      // speech, such as touching empty space.
      if (playFeedbackWhileMuted) {
        playEarconsAndHaptics(earcons, haptics, nonSpeechParams, eventId);
      }
      return;
    }

    if (OutputMute.isSpeechMuted()) {
      // Dropped, as with voice feedback off. Its sounds and vibrations play unless muted too.
      LogUtils.v(TAG, "Speech muted by a script.");
      playEarconsAndHaptics(earcons, haptics, nonSpeechParams, eventId);
      return;
    }

    // Kept for Copy last spoken phrase. A copy, as the caller may change its text afterwards.
    final @Nullable CharSequence textBeforeProcessing =
        TextUtils.isEmpty(text)
            ? null
            : (text instanceof String) ? text : new SpannableString(text);

    @Nullable SpeechFilter filter = speechFilter;
    boolean fromScript = speechParams != null && speechParams.containsKey(SPEECH_PARAM_FROM_SCRIPT);
    boolean released = speechParams != null && speechParams.containsKey(SPEECH_PARAM_RELEASED);
    // Speech a hold released has been through the filter and the dictionary already.
    if (filter != null && !fromScript && !released && !TextUtils.isEmpty(text)) {
      @Nullable CharSequence filtered = filter.filter(text);
      if (filtered != null) {
        text = filtered;
      }
    }

    @Nullable SpeechFilter dictionary = dictionaryFilter;
    if (dictionary != null && !released && !TextUtils.isEmpty(text)) {
      @Nullable CharSequence said = dictionary.filter(text);
      if (said != null) {
        text = said;
      }
    }

    @Nullable SpeechHold hold = speechHold;
    if (hold != null && !fromScript && !released && !TextUtils.isEmpty(text)) {
      @Nullable Bundle heldParams = speechParams;
      boolean held =
          hold.hold(
              text,
              queueMode,
              flags,
              heldText -> {
                if (heldText == null) {
                  if (completedAction != null) {
                    completedAction.run(STATUS_INTERRUPTED);
                  }
                  return;
                }
                Bundle releasedParams = heldParams == null ? new Bundle() : new Bundle(heldParams);
                releasedParams.putBoolean(SPEECH_PARAM_RELEASED, true);
                // The sounds and vibrations played when the utterance was held.
                speak(
                    heldText,
                    /* earcons= */ null,
                    /* haptics= */ null,
                    queueMode,
                    flags,
                    utteranceGroup,
                    releasedParams,
                    nonSpeechParams,
                    startAction,
                    rangeStartCallback,
                    completedAction,
                    eventId);
              });
      if (held) {
        // Sounds and vibrations confirm a gesture at once, rather than after the translation.
        playEarconsAndHaptics(earcons, haptics, nonSpeechParams, eventId);
        return;
      }
    }

    if (TextUtils.isEmpty(text)
        && (earcons == null || earcons.isEmpty())
        && (haptics == null || haptics.isEmpty())) {
      // don't process request with empty feedback
      if ((flags & FeedbackItem.FLAG_ADVANCE_CONTINUOUS_READING) != 0) {
        tryNotifyFullScreenReaderCallback();
      }
      return;
    }

    text = replaceSpanByContentDescription(text);
    text = replaceBrailleSymbolByDescription(mContext, text);
    text = EmojiSpeech.process(mContext, text);
    if (!TextUtils.isEmpty(text)) {
      @Nullable CharSequence visible = InvisibleCharacters.strip(text);
      if (visible != null) {
        text = visible;
      }
    }
    // Before the text is split into utterances at its line breaks.
    if (lineBreaksAsSpaces && !TextUtils.isEmpty(text)) {
      @Nullable CharSequence spaced = LineBreaks.toSpaces(text);
      if (spaced != null) {
        text = spaced;
      }
    }
    final FeedbackItem pendingItem =
        FeedbackProcessingUtils.generateFeedbackItemFromInput(
            mContext,
            text,
            mUsePunctuation,
            cachedInlineFormattingHistory,
            formattingOptions,
            formattingFeedbackMode,
            removeUnnecessarySpans,
            earcons,
            haptics,
            flags,
            utteranceGroup,
            speechParams,
            nonSpeechParams,
            eventId);
    pendingItem.setTextBeforeProcessing(textBeforeProcessing);
    pendingItem.setRateMultiple(rateMultiple);
    updateInlineFormattingHistory(text, flags);
    makeSpeakablePunctuation(pendingItem);
    speak(pendingItem, queueMode, startAction, rangeStartCallback, completedAction);
  }

  private void makeSpeakablePunctuation(FeedbackItem item) {
    if (punctuationVerbosity == SpeechCleanupUtils.NONE) {
      hidePunctuation(item);
      return;
    }
    if (!mUsePunctuation) {
      return;
    }
    for (FeedbackFragment originalFragment : item.getFragments()) {
      CharSequence sourceText = originalFragment.getText();
      if (TextUtils.isEmpty(sourceText)) {
        continue;
      }
      SpannableStringBuilder builder = new SpannableStringBuilder(sourceText);
      // An exception list to keep the range of each span within the source text. It could help to
      // check any conflict spans for the scanned punctuation.
      List<Range<Integer>> rangeList = new ArrayList<>();
      // Adding the exception cases of reading punctuation.
      // 1. Identifier Span
      // 2. TtsSpan
      // 3. Other span which would conflict to the punctuation should be added into the list
      /* Don't use java.util.stream.Stream in accessibility/utils until it's supported.
      Stream.of(
              ((Spanned) sourceText)
                  .getSpans(0, sourceText.length(), SpannableUtils.IdentifierSpan.class),
              ((Spanned) sourceText).getSpans(0, sourceText.length(), TtsSpan.class))
          .flatMap(Stream::of)
          .forEach(
              s ->
                  rangeList.add(
                      new Range<Integer>(builder.getSpanStart(s), builder.getSpanEnd(s))));
       */
      List<Object> spans = new ArrayList<>();
      Collections.addAll(
          spans,
          ((Spanned) sourceText)
              .getSpans(0, sourceText.length(), SpannableUtils.IdentifierSpan.class));
      Collections.addAll(
          spans, ((Spanned) sourceText).getSpans(0, sourceText.length(), TtsSpan.class));
      for (Object span : spans) {
        rangeList.add(new Range<Integer>(builder.getSpanStart(span), builder.getSpanEnd(span)));
      }

      boolean fragmentChanged = false;
      Locale locale = originalFragment.getLocale();
      Context configurationContext = mContext;
      if (locale != null) {
        // When the fragment's locale is specified, we need to get the punctuation symbol according
        // the this locale, instead of the system's one.
        Configuration configuration = new Configuration(mContext.getResources().getConfiguration());
        configuration.setLocale(locale);
        configurationContext = mContext.createConfigurationContext(configuration);
      }
      // Traverse the entire text and locate for each symbol, which has a punctuation name and is
      // not conflict with existing exception list, then add a tts span with the punctuation name.
      for (int i = 0; i < sourceText.length(); i++) {
        char ch = sourceText.charAt(i);
        @Nullable String cleanValue =
            SpeechCleanupUtils.characterToName(configurationContext, ch, punctuationVerbosity);
        if (cleanValue != null) {
          /* Don't use java.util.stream.Stream in accessibility/utils until it's supported.
          int x = i;
          Optional<Range<Integer>> match =
              rangeList.stream().filter(range -> range.contains(x)).findFirst();
          if (!match.isPresent()) {
            fragmentChanged = true;
            builder.setSpan(
                new TtsSpan.TextBuilder(cleanValue).build(), i, i + 1, SPAN_INCLUSIVE_EXCLUSIVE);
          }
           */
          fragmentChanged |= checkAndInsertSpanForPunctuation(builder, rangeList, i, cleanValue);
        }
      }
      if (fragmentChanged) {
        originalFragment.setText(builder);
      }
    }
  }

  /**
   * Puts a space in place of each punctuation mark and symbol for the engine, unless the utterance
   * is a single character, which is still said.
   */
  private static void hidePunctuation(FeedbackItem item) {
    if (SpeechCleanupUtils.isSingleCharacter(item.getAggregateText())) {
      return;
    }
    for (FeedbackFragment fragment : item.getFragments()) {
      @Nullable CharSequence hidden = SpeechCleanupUtils.withPunctuationHidden(fragment.getText());
      if (hidden != null) {
        fragment.setText(hidden);
      }
    }
  }

  /**
   * Verify if the location of punctuation has conflict to any exception spans.
   *
   * @return true if no conflict and adds a tts span for the mapped term.
   */
  private boolean checkAndInsertSpanForPunctuation(
      SpannableStringBuilder builder,
      List<Range<Integer>> rangeList,
      int index,
      @Nullable String cleanValue) {
    if (cleanValue == null) {
      return false;
    }
    for (Range<Integer> range : rangeList) {
      if (range.contains(index)) {
        return false;
      }
    }
    builder.setSpan(
        new TtsSpan.TextBuilder(cleanValue).build(), index, index + 1, SPAN_INCLUSIVE_EXCLUSIVE);
    return true;
  }

  /** Find and replace any ReplacementSpan, whose content description is not null, with TTS span. */
  private static CharSequence replaceSpanByContentDescription(CharSequence text) {
    if (!FeatureSupport.supportContentDescriptionInReplacementSpan()
        || TextUtils.isEmpty(text)
        || !(text instanceof Spanned)) {
      return text;
    }
    ReplacementSpan[] replacementSpans =
        ((Spanned) text).getSpans(0, text.length(), ReplacementSpan.class);
    if (replacementSpans == null || replacementSpans.length == 0) {
      return text;
    }
    SpannableStringBuilder spannable = new SpannableStringBuilder(text);
    for (ReplacementSpan span : replacementSpans) {
      CharSequence replacementText = span.getContentDescription();
      if (replacementText == null) {
        continue;
      }
      LogUtils.v(TAG, "Replace ReplacementSpan by content description: %s", replacementText);
      int spanToReplaceStart = spannable.getSpanStart(span);
      int spanToReplaceEnd = spannable.getSpanEnd(span);
      int spanToReplaceFlags = spannable.getSpanFlags(span);
      spannable.removeSpan(span);
      spannable.setSpan(
          new TtsSpan.TextBuilder(replacementText.toString()).build(),
          spanToReplaceStart,
          spanToReplaceEnd,
          spanToReplaceFlags);
    }
    return spannable;
  }

  @VisibleForTesting
  static CharSequence replaceBrailleSymbolByDescription(Context context, CharSequence text) {
    SpannableStringBuilder spannable = new SpannableStringBuilder(text);
    for (int index = 0; index < spannable.length(); index++) {
      char ch = spannable.charAt(index);
      if (BrailleUnicode.isBraille(ch)) {
        String dots = BrailleUnicode.toDotNumbersString(ch);
        if (dots.isEmpty()) {
          // U+2800 BRAILLE PATTERN BLANK has no dots to name.
          String blank = context.getString(R.string.symbol_braille_blank) + " ";
          spannable.replace(index, index + 1, blank);
          index += blank.length() - 1;
          continue;
        }
        String dotsPattern =
            context.getResources().getQuantityString(R.plurals.dots, dots.length(), dots);
        SpannableStringBuilder sb = new SpannableStringBuilder();
        String braillePattern = context.getString(R.string.symbol_braille, dotsPattern);
        sb.append(braillePattern);
        sb.append(" ");
        sb.setSpan(
            new TtsSpan.VerbatimBuilder().setVerbatim(dots).build(),
            braillePattern.indexOf(dots),
            braillePattern.indexOf(dots) + dots.length(),
            SPAN_INCLUSIVE_EXCLUSIVE);
        spannable.replace(index, index + 1, sb);
      }
    }
    return spannable;
  }

  private void speak(
      FeedbackItem item,
      int queueMode,
      @Nullable UtteranceStartRunnable startAction,
      @Nullable UtteranceRangeStartCallback rangeStartCallback,
      @Nullable UtteranceCompleteRunnable completedAction) {

    // If this FeedbackItem is flagged as NO_SPEECH, ignore speech and
    // immediately process earcons and haptics without disrupting the speech
    // queue.
    // TODO: Consider refactoring non-speech feedback out of
    // this class entirely.
    if (item.hasFlag(FeedbackItem.FLAG_NO_SPEECH)) {
      for (FeedbackFragment fragment : item.getFragments()) {
        playEarconsFromFragment(fragment, item.getEventId());
        playHapticsFromFragment(fragment, item.getEventId());
      }
      if (item.hasFlag(FeedbackItem.FLAG_ADVANCE_CONTINUOUS_READING)) {
        tryNotifyFullScreenReaderCallback();
      }
      return;
    }

    int[] expectedUtteranceId = new int[1];
    expectedUtteranceId[0] = -1;
    if (item.hasFlag(FeedbackItem.FLAG_SKIP_DUPLICATE)
        && hasItemOnQueueOrSpeaking(item, expectedUtteranceId)) {
      Iterator<UtteranceCompleteAction> iterator = mUtteranceCompleteActions.iterator();
      while (iterator.hasNext()) {
        UtteranceCompleteAction utteranceCompleteAction = iterator.next();
        if (utteranceCompleteAction.utteranceIndex == peekNextUtteranceId()) {
          if (expectedUtteranceId[0] != -1) {
            utteranceCompleteAction.utteranceIndex = expectedUtteranceId[0];
          } else {
            iterator.remove();
          }
        }
      }
      return;
    }

    item.setFlushGlobalTtsQueue(
        SpeechController.hasQueueModeFlagSet(queueMode, QUEUE_MODE_BIT_INTERRUPT));
    item.setUninterruptibleByNewSpeech(
        SpeechController.hasQueueModeFlagSet(
            queueMode, QUEUE_MODE_BIT_UNINTERRUPTIBLE_BY_NEW_SPEECH));
    item.setCanIgnoreInterrupts(
        SpeechController.hasQueueModeFlagSet(queueMode, QUEUE_MODE_BIT_CAN_IGNORE_INTERRUPTS));
    item.setGloballyUninterruptible(
        SpeechController.hasQueueModeFlagSet(queueMode, QUEUE_MODE_BIT_GLOBALLY_UNINTERRUPTED));
    item.setStartAction(startAction);
    item.setRangeStartCallback(rangeStartCallback);
    item.setCompletedAction(completedAction);

    boolean currentFeedbackInterrupted = false;
    if (shouldClearQueue(item, queueMode)) {
      FeedbackItemFilter filter = getFeedbackItemFilter(item, queueMode);
      // Call onUtteranceComplete on each queue item to be cleared.
      ListIterator<FeedbackItem> iterator = feedbackQueue.listIterator(0);
      while (iterator.hasNext()) {
        FeedbackItem currentItem = iterator.next();
        if (filter.accept(currentItem)) {
          iterator.remove();
          notifyItemInterrupted(currentItem);
        }
      }

      if (currentFeedbackItem != null && filter.accept(currentFeedbackItem)) {
        // Always flush if current item interrupted.
        item.setFlushGlobalTtsQueue(true);
        if (currentFeedbackItem.hasFlag(FeedbackItem.FLAG_COMMAND_FEEDBACK)
            || currentFeedbackItem.hasFlag(FeedbackItem.FLAG_POPUP_FEEDBACK)
            || currentFeedbackItem.hasFlag(FeedbackItem.FLAG_CALLER_FEEDBACK)
            || currentFeedbackItem.hasFlag(FeedbackItem.FLAG_KEYBOARD_ECHO)) {
          stopCommandVoice(/* includingOverSpeech= */ false);
        }
        notifyItemInterrupted(currentFeedbackItem);
        currentFeedbackInterrupted = true;
      }
    }

    Performance.getInstance().onFeedbackComposed(item.getEventId(), item.getFirstSpokenText());
    feedbackQueue.add(item);
    if (speechListener != null) {
      speechListener.onUtteranceQueued(item);
    }

    // If TTS isn't ready, this should be the only item in the queue.
    if (!failoverTts.isReady()) {
      LogUtils.e(
          TAG, "TTS is not ready. Attempted to speak before TTS was initialized. Item: " + item);
      return;
    }

    if ((currentFeedbackItem == null) || currentFeedbackInterrupted) {
      currentFragmentIterator = null;
      if (currentFeedbackInterrupted) {
        // Items that resist new speech can be ahead of this one. The first to be spoken stops the
        // interrupted item, which the engine would otherwise say to its end.
        stopEngineWithNextItem();
      }
      speakNextItem();
    } else {
      LogUtils.v(
          TAG, "Queued speech item, waiting for \"%s\"", currentFeedbackItem.getUtteranceId());
    }
  }

  /** Makes the next item of the queue stop what the engine is saying. */
  private void stopEngineWithNextItem() {
    // The queue can be cleared from another thread.
    final List<FeedbackItem> queue = feedbackQueue;
    synchronized (queue) {
      if (!queue.isEmpty()) {
        queue.get(0).setFlushGlobalTtsQueue(true);
      }
    }
  }

  private void tryNotifyFullScreenReaderCallback() {
    if (injectFullScreenReadCallbacks && fullScreenReadNextCallback != null) {
      if (shouldHandleTtsCallBackInHandlerThread) {
        mHandler.post(
            new Runnable() {
              @Override
              public void run() {
                if (fullScreenReadNextCallback != null) {
                  fullScreenReadNextCallback.run(SpeechController.STATUS_NOT_SPOKEN);
                }
              }
            });
      } else {
        fullScreenReadNextCallback.run(SpeechController.STATUS_NOT_SPOKEN);
      }
    }
  }

  private boolean shouldClearQueue(FeedbackItem item, int queueMode) {
    // QUEUE_MODE_BIT_INTERRUPT, QUEUE_MODE_BIT_FLUSH_ALL, QUEUE_MODE_BIT_CAN_IGNORE_INTERRUPTS and
    // QUEUE_MODE_BIT_UNINTERRUPTIBLE_BY_NEW_SPEECH will clear the queue.
    if (SpeechController.hasQueueModeFlagSet(queueMode, QUEUE_MODE_BIT_INTERRUPT)) {
      return true;
    }

    // If there is utterance group different from SpeechControllerImpl.UTTERANCE_GROUP_DEFAULT
    // and flag FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP items
    // from same UTTERANCE_GRPOUP would be cleared from queue
    if (item.getUtteranceGroup() != UTTERANCE_GROUP_DEFAULT
        && item.hasFlag(FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP)) {
      return true;
    }

    // If there is utterance group different from SpeechControllerImpl.UTTERANCE_GROUP_DEFAULT
    // and flag FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP
    // currently speaking item would be interrupted if it has the same utterance group
    if (item.getUtteranceGroup() != UTTERANCE_GROUP_DEFAULT
        && item.hasFlag(FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP)) {
      return true;
    }

    return false;
  }

  private FeedbackItemFilter getFeedbackItemFilter(FeedbackItem item, int queueMode) {
    FeedbackItemFilter filter = new FeedbackItemFilter();
    if (SpeechController.hasQueueModeFlagSet(queueMode, QUEUE_MODE_BIT_INTERRUPT)) {
      filter.addFeedbackItemPredicate(new FeedbackItemInterruptiblePredicate());
      // SandFly: notifications resist new speech, so that an app's own speech doesn't cut them
      // off. Speech that follows a gesture or key the user made after a notification was handed
      // to speech does, as the user has moved on.
      if (RecentUserInput.isRecent()) {
        filter.addFeedbackItemPredicate(new NotificationBeforeUserInputPredicate());
      }
    }

    if (item.getUtteranceGroup() != UTTERANCE_GROUP_DEFAULT
        && item.hasFlag(FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP)) {
      FeedbackItemPredicate notCurrentItemPredicate =
          new FeedbackItemEqualSamplePredicate(currentFeedbackItem, false);
      FeedbackItemPredicate sameUtteranceGroupPredicate =
          new FeedbackItemUtteranceGroupPredicate(item.getUtteranceGroup());
      FeedbackItemPredicate clearQueuePredicate =
          new FeedbackItemConjunctionPredicateSet(
              notCurrentItemPredicate, sameUtteranceGroupPredicate);
      filter.addFeedbackItemPredicate(clearQueuePredicate);
    }

    if (item.getUtteranceGroup() != UTTERANCE_GROUP_DEFAULT
        && item.hasFlag(FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP)) {
      FeedbackItemPredicate currentItemPredicate =
          new FeedbackItemEqualSamplePredicate(currentFeedbackItem, true);
      FeedbackItemPredicate sameUtteranceGroupPredicate =
          new FeedbackItemUtteranceGroupPredicate(item.getUtteranceGroup());
      FeedbackItemPredicate clearQueuePredicate =
          new FeedbackItemConjunctionPredicateSet(
              currentItemPredicate, sameUtteranceGroupPredicate);
      filter.addFeedbackItemPredicate(clearQueuePredicate);
    }

    return filter;
  }

  private void notifyItemInterrupted(FeedbackItem item) {
    if (item == null) {
      LogUtils.w(TAG, "notifyItemInterrupted: FeedbackItem is null");
      return;
    }

    final UtteranceCompleteRunnable queuedItemCompletedAction = item.getCompletedAction();
    if (queuedItemCompletedAction != null) {
      queuedItemCompletedAction.run(STATUS_INTERRUPTED);
    }
  }

  /**
   * @param item : The item which is about to read.
   * @param expectedUtteranceId : When duplicate happens, this will return the expected utterance
   *     index, or keep unchanged when the associated hint should be dropped.
   * @return whether there is any speech item reading or pending to ready which is duplicate to the
   *     new item.
   */
  private boolean hasItemOnQueueOrSpeaking(FeedbackItem item, int[] expectedUtteranceId) {
    int accumulatedUtterance;
    if (currentFeedbackItem == null) {
      accumulatedUtterance = peekNextUtteranceId();
    } else {
      String utteranceId = currentFeedbackItem.getUtteranceId();
      if (utteranceId.startsWith(UTTERANCE_ID_PREFIX)) {
        accumulatedUtterance =
            Integer.parseInt(utteranceId.substring(UTTERANCE_ID_PREFIX.length()));
      } else {
        LogUtils.e(TAG, "Bad utterance ID: %s", utteranceId);
        return false;
      }
    }
    if (item == null) {
      return false;
    }

    if (feedbackTextEquals(item, currentFeedbackItem)) {
      expectedUtteranceId[0] = accumulatedUtterance;
      return true;
    }

    for (FeedbackItem queuedItem : feedbackQueue) {
      accumulatedUtterance++;
      if (feedbackTextEquals(item, queuedItem)) {
        expectedUtteranceId[0] = accumulatedUtterance;
        return true;
      }
    }

    long currentTime = item.getCreationTime();
    for (FeedbackItem recentItem : mFeedbackHistory) {
      if (currentTime - recentItem.getCreationTime() < SKIP_DUPLICATES_DELAY) {
        if (feedbackTextEquals(item, recentItem)) {
          return true;
        }
      }
    }

    return false;
  }

  /**
   * Compares feedback fragments based on their text only. Ignores other parameters such as earcons
   * and interruptibility.
   */
  private boolean feedbackTextEquals(@Nullable FeedbackItem item1, @Nullable FeedbackItem item2) {
    if (item1 == null || item2 == null) {
      return false;
    }

    List<FeedbackFragment> fragments1 = item1.getFragments();
    List<FeedbackFragment> fragments2 = item2.getFragments();

    if (fragments1.size() != fragments2.size()) {
      return false;
    }

    int size = fragments1.size();
    for (int i = 0; i < size; i++) {
      FeedbackFragment fragment1 = fragments1.get(i);
      FeedbackFragment fragment2 = fragments2.get(i);

      if (fragment1 != null
          && fragment2 != null
          && !TextUtils.equals(fragment1.getText(), fragment2.getText())) {
        return false;
      }

      if ((fragment1 == null && fragment2 != null) || (fragment1 != null && fragment2 == null)) {
        return false;
      }
    }

    return true;
  }

  /**
   * Add a new action that will be run before the given utterance index starts.
   *
   * @param index The index of the utterance that should starts after this action is executed.
   * @param runnable The code to execute.
   */
  @Override
  public void addUtteranceStartAction(int index, UtteranceStartRunnable runnable) {
    final UtteranceStartAction action = new UtteranceStartAction(index, runnable);
    mUtteranceStartActions.add(action);
  }

  @Override
  public void setUtteranceRangeStartCallback(
      int utteranceId, UtteranceRangeStartCallback callback) {
    mUtteranceRangeStartCallbacks.put(utteranceId, callback);
  }

  @Override
  public void addUtteranceCompleteAction(
      int index, @UtteranceGroup int utteranceGroup, UtteranceCompleteRunnable runnable) {
    final UtteranceCompleteAction action =
        new UtteranceCompleteAction(index, utteranceGroup, runnable);
    mUtteranceCompleteActions.add(action);
  }

  /**
   * Removes all instances of the specified runnable from the utterance complete action list.
   *
   * @param runnable The runnable to remove.
   */
  public void removeUtteranceCompleteAction(UtteranceCompleteRunnable runnable) {
    final Iterator<UtteranceCompleteAction> i = mUtteranceCompleteActions.iterator();

    while (i.hasNext()) {
      final UtteranceCompleteAction action = i.next();
      if (action.runnable == runnable) {
        i.remove();
      }
    }
  }

  @Override
  public void clearHintUtteranceCompleteAction() {
    final Iterator<UtteranceCompleteAction> iterator = mUtteranceCompleteActions.iterator();

    while (iterator.hasNext()) {
      final UtteranceCompleteAction action = iterator.next();
      if (action.utteranceGroup == UTTERANCE_GROUP_CONTENT_HINTS) {
        iterator.remove();
      }
    }
  }

  @Override
  public void interrupt(boolean stopTtsSpeechCompletely) {
    interrupt(stopTtsSpeechCompletely, true /* notifyObserver */);
  }

  @Override
  public void interrupt(boolean stopTtsSpeechCompletely, boolean notifyObserver) {
    interrupt(
        stopTtsSpeechCompletely, notifyObserver, true /* interruptItemsThatCanIgnoreInterrupts */);
  }

  @Override
  public void interrupt(
      boolean stopTtsSpeechCompletely,
      boolean notifyObserver,
      boolean interruptItemsThatCanIgnoreInterrupts) {
    interrupt(
        stopTtsSpeechCompletely,
        notifyObserver,
        interruptItemsThatCanIgnoreInterrupts,
        /* holdForPause= */ false);
  }

  /**
   * Interrupts SandFly's speech as {@link #interrupt(boolean)} does, but holds low-latency speech
   * mid-word rather than stopping the engine, for a pause that may follow, such as at the start of
   * a touch that may be the pause gesture, or for the pause gesture itself.
   */
  public void interruptHoldingForPause() {
    interrupt(
        /* stopTtsSpeechCompletely= */ false,
        /* notifyObserver= */ true,
        /* interruptItemsThatCanIgnoreInterrupts= */ true,
        /* holdForPause= */ true);
  }

  private void interrupt(
      boolean stopTtsSpeechCompletely,
      boolean notifyObserver,
      boolean interruptItemsThatCanIgnoreInterrupts,
      boolean holdForPause) {
    if (mHandler.getLooper().isCurrentThread()) {
      interruptFromHandlerThread(
          stopTtsSpeechCompletely,
          notifyObserver,
          interruptItemsThatCanIgnoreInterrupts,
          holdForPause);
    } else {
      mHandler.post(
          () ->
              interruptFromHandlerThread(
                  stopTtsSpeechCompletely,
                  notifyObserver,
                  interruptItemsThatCanIgnoreInterrupts,
                  holdForPause));
    }
  }

  private void interruptFromHandlerThread(
      boolean stopTtsSpeechCompletely,
      boolean notifyObserver,
      boolean interruptItemsThatCanIgnoreInterrupts,
      boolean holdForPause) {
    if (!interruptItemsThatCanIgnoreInterrupts) {
      if (!clearCurrentAndQueuedUtterancesThatDontIgnoreInterrupts(notifyObserver)) {
        // If there are speech items that are not removed from the speech queue, or the currently
        // speaking speech should not be interrupted, then TTS should not be stopped.
        return;
      }
    } else {
      // Clear all current and queued utterances.
      clearCurrentAndQueuedUtterances(notifyObserver);
    }
    LogUtils.v(TAG, "interruptInternal, stopTtsSpeechCompletely=" + stopTtsSpeechCompletely);
    // Only once speech stops: an interruption that leaves the current speech going isn't one.
    OutputMirror.speechInterrupted();

    clearUtteranceRangeStartCallbacks();
    // The interrupted utterances don't start.
    mUtteranceStartActions.clear();
    // Clear and post all remaining completion actions.
    clearUtteranceCompletionActions(true);

    // What the user stopped or interrupted stops the command voice too, speech said over included.
    stopCommandVoice(/* includingOverSpeech= */ true);
    if (stopTtsSpeechCompletely) {
      // Stop all TTS audios.
      failoverTts.stopAll();
    } else {
      // Stop TTS audio from TalkBack.
      failoverTts.stopFromSandFly(holdForPause);
    }
  }

  /**
   * Backtalk: stops the speech in {@code utteranceGroup}, whether queued or speaking, and leaves
   * all other speech as it is, so that speech another app asked for can be stopped without
   * stopping Backtalk's own.
   */
  public void stopUtteranceGroup(@UtteranceGroup int utteranceGroup) {
    if (!mHandler.getLooper().isCurrentThread()) {
      mHandler.post(() -> stopUtteranceGroup(utteranceGroup));
      return;
    }
    ListIterator<FeedbackItem> iterator = feedbackQueue.listIterator(0);
    while (iterator.hasNext()) {
      FeedbackItem item = iterator.next();
      if (item.getUtteranceGroup() == utteranceGroup) {
        iterator.remove();
        notifyItemInterrupted(item);
      }
    }
    if (currentFeedbackItem == null || currentFeedbackItem.getUtteranceGroup() != utteranceGroup) {
      return;
    }
    stopCurrentItem();
  }

  /**
   * Stops the one item whose completed action is {@code completedAction}, waiting or being spoken,
   * and goes on with the rest of the queue. The action gets {@link #STATUS_INTERRUPTED}.
   */
  public void stopItem(UtteranceCompleteRunnable completedAction) {
    if (!mHandler.getLooper().isCurrentThread()) {
      mHandler.post(() -> stopItem(completedAction));
      return;
    }
    ListIterator<FeedbackItem> iterator = feedbackQueue.listIterator(0);
    while (iterator.hasNext()) {
      FeedbackItem item = iterator.next();
      if (item.getCompletedAction() == completedAction) {
        iterator.remove();
        notifyItemInterrupted(item);
        return;
      }
    }
    if (currentFeedbackItem != null && currentFeedbackItem.getCompletedAction() == completedAction) {
      stopCurrentItem();
    }
  }

  /** Stops the item being spoken and starts the next. */
  private void stopCurrentItem() {
    notifyItemInterrupted(currentFeedbackItem);
    currentFragmentIterator = null;
    // Stopped before the next item starts, which would otherwise queue behind it.
    stopCommandVoice(/* includingOverSpeech= */ false);
    failoverTts.stopFromSandFly();
    if (!feedbackQueue.isEmpty()) {
      speakNextItem();
    } else {
      final String utteranceId = currentFeedbackItem.getUtteranceId();
      onFragmentCompleted(
          utteranceId, /* success= */ false, /* advance= */ true, /* notifyObserver= */ true);
      currentFeedbackItem = null;
    }
  }

  @NonNull
  public String getTtsSubAppId() {
    return ttsSubAppId;
  }

  public void setTtsSubAppId(@NonNull String ttsSubAppId) {
    this.ttsSubAppId = ttsSubAppId;
  }

  /** Check the last request status and then stop or resume utterance. */
  public void pauseOrResumeUtterance(boolean doPause) {
    if (doPause) {
      // Stopped as an interrupt stops it, speech said over SandFly's speech included.
      stopCommandVoice(/* includingOverSpeech= */ true);
      if (currentFeedbackItem != null) {
        // Save and clear the current speech, as an interrupt at touch start would have.
        clearCurrentAndQueuedUtterances(/* notifyObserver= */ true);
      }
      savedFeedbackQueue = new ArrayList<>(cachedFeedbackQueue);
      savedFeedbackItem = cachedFeedbackItem;
      savedFragmentIterator =
          cachedFragmentIterator != null ? cachedFragmentIterator.deepCopy() : null;
      pause();
    } else {
      resume();
    }
    cachedFeedbackItem = null;
  }

  @Override
  public boolean isContinuousReadingPaused() {
    return (requestPause
        && savedFeedbackItem != null
        && savedFeedbackItem.hasFlag(FeedbackItem.FLAG_ADVANCE_CONTINUOUS_READING));
  }

  @Override
  public void ignorePause() {
    if (savedFeedbackQueue != null && requestPause) {
      resetSavedFeedbackInfo();
    }
  }

  @Override
  public void pause() {
    if (FormFactorUtils.isAndroidXr() && !requestPause) {
      failoverTts.stopFromSandFly(/* holdForPause= */ true);
    }
    long delta = SystemClock.uptimeMillis() - feedbackSavedTime;
    // The savedFeedbackQueue was copied for the last interrupted speech content. If the delta
    // time between this pause method invoked and the last speech interruption is too long, we can
    // determine the saved feedback is outdated.
    if (savedFeedbackQueue != null && delta <= SAVED_FEEDBACK_FOR_PAUSE_TIME) {
      currentFeedbackItem = null;
      requestPause = true;
      failoverTts.stopFromSandFly(/* holdForPause= */ true);
      // Low-latency speech held at the touch stays held, to carry on mid-word when resumed.
      failoverTts.keepHeldSpeech();
    }
  }

  @Override
  public void resume() {
    if (savedFeedbackQueue != null && requestPause) {
      loadSavedFeedbackInfo();
      resetSavedFeedbackInfo();
      handleSpeechStarting();
      resumeNextItemInternal();
      processNextFragmentInternal();
    }
    requestPause = false;
  }

  /** Stops speech and shuts down this controller. */
  @Override
  public void shutdown() {
    interrupt(false /* stopTtsSpeechCompletely */);
    abandonAudioFocus();

    failoverTts.shutdown();

    setOverlayEnabled(false);
  }

  /** Returns the next utterance identifier. */
  @Override
  public int peekNextUtteranceId() {
    return mNextUtteranceIndex;
  }

  /** Returns the next utterance identifier and increments the utterance value. */
  private int getNextUtteranceId() {
    return mNextUtteranceIndex++;
  }

  /**
   * Sets the speech overlay to be used.
   *
   * @param newOverlay The overlay to use.
   */
  public void setOverlay(@Nullable TextToSpeechOverlay newOverlay) {
    if (ttsOverlay == null) {
      ttsOverlay = newOverlay;
    }
  }

  // TODO: Look into removing the need to set the overlay before setting the overlay
  // enabled.
  public void setOverlayEnabled(boolean enabled) {
    if (enabled && ttsOverlay == null) {
      ttsOverlay = new TextToSpeechSimpleOverlay(mContext);
    } else if (!enabled && ttsOverlay != null) {
      ttsOverlay.hide();
      ttsOverlay = null;
    }
  }

  public TextToSpeechOverlay getTtsOverlay() {
    return ttsOverlay;
  }

  /**
   * Returns {@code true} if speech should be silenced. Does not prevent haptic or auditory feedback
   * from occurring. The controller will run utterance completion actions immediately for silenced
   * utterances.
   *
   * <p>Silences speech in the following cases if not forced feedback:
   *
   * <ul>
   *   <li>Speech recognition is active and the user is not using a headset
   *   <li>Mic is recording and the user is not using a headset
   *   <li>Audio is playing
   *   <li>Phone call is active
   * </ul>
   */
  @SuppressWarnings("deprecation")
  private boolean shouldSilenceSpeech(FeedbackItem item) {
    // TODO: remove the legacy flag when all items are updated with the new flags
    if (item.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK)) {
      return false;
    }
    if (shouldSilentSpeech) {
      LogUtils.v(TAG, "SilenceSpeechByFlag");
      return true;
    }
    if (shouldSilenceSpeechWhenSsbActive(item)) {
      LogUtils.v(TAG, "SilenceSpeechWhenSsbActive");
      return true;
    }
    if (mDelegate.isHeldRecordingQuiet()) {
      LogUtils.v(TAG, "SilenceSpeechWhenRecordingHeld");
      return true;
    }
    if (shouldSilenceSpeechWhenMicrophoneActive(item)) {
      LogUtils.v(TAG, "SilenceSpeechWhenMicrophoneActive");
      return true;
    }
    if (shouldSilenceSpeechWhenAudioPlaybackActive(item)) {
      LogUtils.v(TAG, "SilenceSpeechWhenAudioPlaybackActive");
      return true;
    }
    if (shouldSilenceSpeechWhenPhoneCallActive(item)) {
      LogUtils.v(TAG, "SilenceSpeechWhenPhoneCallActive");
      return true;
    }
    return false;
  }

  /**
   * Returns {@code true} if the earcons of {@code item} are left out with its speech, which an
   * app's recording would pick up: during a held recording, or while Quiet while recording leaves
   * the speech out. Speech left out for other reasons, such as voice input, keeps its earcons.
   */
  @SuppressWarnings("deprecation")
  private boolean shouldSilenceEarconsWhileRecording(FeedbackItem item) {
    if (item.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK)) {
      return false;
    }
    if (mDelegate.isHeldRecordingQuiet()) {
      return true;
    }
    return shouldSilenceSpeechWhenMicrophoneActive(item) && mDelegate.isRecordingQuiet();
  }

  /** Returns {@code true} if speech should be silenced if audio is playing. */
  @SuppressWarnings("deprecation")
  private boolean shouldSilenceSpeechWhenAudioPlaybackActive(FeedbackItem item) {
    return !item.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE)
        && mDelegate.isAudioPlaybackActive();
  }

  /** Returns {@code true} if speech should be silenced if microphone is recording. */
  @SuppressWarnings("deprecation")
  private boolean shouldSilenceSpeechWhenMicrophoneActive(FeedbackItem item) {
    return !item.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE)
        && mDelegate.isMicrophoneActiveAndHeadphoneOff();
  }

  /** Returns {@code true} if speech should be silenced during speech recognition/dictation. */
  @SuppressWarnings("deprecation")
  private boolean shouldSilenceSpeechWhenSsbActive(FeedbackItem item) {
    return !item.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_SSB_ACTIVE)
        && mDelegate.isSsbActive();
  }

  /** Returns {@code true} if speech should be silenced during phone call. */
  @SuppressWarnings("deprecation")
  private boolean shouldSilenceSpeechWhenPhoneCallActive(FeedbackItem item) {
    return !item.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE)
        && mDelegate.isPhoneCallActive();
  }

  /**
   * Sends the specified item to the text-to-speech engine. Manages internal speech controller
   * state.
   *
   * <p>This method should only be called by {@link #speakNextItem()}.
   *
   * @param item The item to speak.
   */
  @SuppressLint("InlinedApi")
  private void speakNextItemInternal(FeedbackItem item) {
    final int utteranceIndex = getNextUtteranceId();
    final String utteranceId = UTTERANCE_ID_PREFIX + utteranceIndex;
    item.setUtteranceId(utteranceId);
    currentFragmentIterator =
        new FeedbackFragmentsIterator(item.getFragments().iterator(), utteranceId);

    final UtteranceStartRunnable startAction = item.getStartAction();
    if (startAction != null) {
      addUtteranceStartAction(utteranceIndex, startAction);
    }

    final UtteranceRangeStartCallback rangeStartCallback = item.getRangeStartCallback();
    if (rangeStartCallback != null) {
      setUtteranceRangeStartCallback(utteranceIndex, rangeStartCallback);
    }

    final UtteranceCompleteRunnable completedAction = item.getCompletedAction();
    final int utteranceGroup = item.getUtteranceGroup();
    if (completedAction != null) {
      addUtteranceCompleteAction(utteranceIndex, utteranceGroup, completedAction);
    }

    if (injectFullScreenReadCallbacks
        && item.hasFlag(FeedbackItem.FLAG_ADVANCE_CONTINUOUS_READING)) {
      addUtteranceCompleteAction(utteranceIndex, utteranceGroup, fullScreenReadNextCallback);
    }

    if ((item != null) && !item.hasFlag(FeedbackItem.FLAG_NO_HISTORY)) {
      while (mFeedbackHistory.size() >= MAX_HISTORY_ITEMS) {
        mFeedbackHistory.remove(mFeedbackHistory.peek());
      }
      mFeedbackHistory.addLast(item);
      SpeechHistory.record(item);
    }

    if (speechListener != null) {
      speechListener.onUtteranceStarted(item);
    }

    processNextFragmentInternal();
  }

  // Resumes the speech for continuous reading.
  private void resumeNextItemInternal() {
    FeedbackItem item = currentFeedbackItem;
    if (item == null
        || !injectFullScreenReadCallbacks
        || !item.hasFlag(FeedbackItem.FLAG_ADVANCE_CONTINUOUS_READING)) {
      return;
    }
    final int utteranceGroup = item.getUtteranceGroup();
    final String utteranceId = item.getUtteranceId();
    final int utteranceIndex =
        Integer.parseInt(utteranceId.substring(UTTERANCE_ID_PREFIX.length()));
    addUtteranceCompleteAction(utteranceIndex, utteranceGroup, fullScreenReadNextCallback);
  }

  private boolean processNextFragmentInternal() {
    // Use local variable because currentFragmentIterator could be null by race condition.
    FeedbackFragmentsIterator iterator = currentFragmentIterator;
    if (iterator == null) {
      return false;
    }
    // Use local variable because mCurrentFeedbackItem could be null by race condition.
    // See b/307482287 for more details.
    FeedbackItem feedbackItem = currentFeedbackItem;
    if (feedbackItem == null) {
      // TODO: Probably due to asynchronous overlap of onFragmentCompleted() calling
      // processNextFragmentInternal(), and clearCurrentAndQueuedUtterances() setting
      // mCurrentFeedbackItem to null.
      return false;
    }

    FeedbackFragment fragment = iterator.next();
    if (fragment == null) {
      return false;
    }

    EventId eventId = feedbackItem.getEventId();
    // The rest of a fragment, such as when paused speech resumes, played its earcons and haptics
    // when it started, so they are not played again.
    if (!iterator.nextIsContinuation()) {
      if (shouldSilenceEarconsWhileRecording(feedbackItem)) {
        playEarconVibrationsFromFragment(fragment, eventId);
      } else {
        playEarconsFromFragment(fragment, eventId);
      }
      playHapticsFromFragment(fragment, eventId);
    }

    // Reuse the global instance of speech parameters.
    final HashMap<String, String> params = mSpeechParametersMap;
    params.clear();

    // Add all custom speech parameters.
    final Bundle speechParams = fragment.getSpeechParams();
    for (String key : speechParams.keySet()) {
      params.put(key, String.valueOf(speechParams.get(key)));
    }

    // Add sub application identifier if it is set
    if (!ttsSubAppId.isEmpty()) {
      params.put("com.google.android.tts:SubapplicationIdentifierId", ttsSubAppId);
      LogUtils.v(
          TAG,
          "Bundle contains the following sub application identifier: %s",
          params.get("com.google.android.tts:SubapplicationIdentifierId"));
    }

    final float volume = speechVolume * parseFloatParam(params, SpeechParam.VOLUME, 1);

    // Utterance ID, stream, and volume override item params.
    // The caller of a call can have a volume of its own, in SandFly's voice and in its fallback.
    final @Nullable String callerStream =
        feedbackItem.hasFlag(FeedbackItem.FLAG_CALLER_FEEDBACK)
            ? FailoverTextToSpeech.callerStream(mContext)
            : null;
    final int stream =
        callerStream == null
            ? FailoverTextToSpeech.getSpeechAudioStream(mContext)
            : FailoverTextToSpeech.audioStreamOf(callerStream);
    // The volume of the caller goes with the text to whichever voice says it.
    final @Nullable Integer callerUsage =
        callerStream == null ? null : FailoverTextToSpeech.usageForStream(callerStream);
    params.put(Engine.KEY_PARAM_UTTERANCE_ID, feedbackItem.getUtteranceId());
    params.put(Engine.KEY_PARAM_STREAM, String.valueOf(stream));
    if (callerStream != null) {
      params.put(
          FailoverTextToSpeech.SPEECH_PARAM_USAGE,
          String.valueOf(FailoverTextToSpeech.usageForStream(callerStream)));
    }
    params.put(Engine.KEY_PARAM_VOLUME, String.valueOf(volume));
    HashMap<String, Integer> customFlags = new HashMap<>();

    if (feedbackItem.hasFlag(FeedbackItem.FLAG_CHUNKING_APPLIED)) {
      customFlags.put(FailoverTextToSpeech.AGGRESSIVE_CHUNK, FailoverTextToSpeech.VALUE_ON);
    }

    if (feedbackItem.hasFlag(FeedbackItem.FLAG_RATE_IS_ABSOLUTE)) {
      customFlags.put(FailoverTextToSpeech.RATE_PARAMETER_TYPE, FailoverTextToSpeech.ABSOLUTE);
    }

    boolean applyParams = mUseIntonation || params.containsKey(SPEECH_PARAM_FROM_SCRIPT);
    float pitch = speechPitch * (applyParams ? parseFloatParam(params, SpeechParam.PITCH, 1) : 1);
    float rate = speechRate * (applyParams ? parseFloatParam(params, SpeechParam.RATE, 1) : 1);
    // A phrase repeated slower; a language profile below gets the slower rate as well.
    rate *= feedbackItem.getRateMultiple();
    if (params.containsKey(EmojiSpeech.SPEECH_PARAM_EMOJI)) {
      // The emoji speech rate applies whether or not intonation is on.
      rate = EmojiSpeech.rateFor(rate);
    }
    CharSequence text;

    final boolean shouldSilenceFragment = shouldSilenceSpeech(feedbackItem);
    if (shouldSilenceFragment || TextUtils.isEmpty(fragment.getText())) {
      text = null;
    } else {
      text = fragment.getText();
    }
    final Locale locale = fragment.getLocale();

    final boolean preventDeviceSleep =
        text != null
            && SpeechScreenHold.keepsScreenOn(
                feedbackItem.getFlags(),
                feedbackItem.getUtteranceGroup(),
                KeepScreenOn.isScreenOn(),
                this::isDeviceLocked);

    // for capital letter, or a phonetic word said in place of one
    if (text != null
        && ((text.length() == 1 && Character.isUpperCase(text.charAt(0)))
            || CapitalLetterSpan.covers(text)
            || CapitalLetterSpan.leads(text))) {
      switch (capLetterFeedback) {
        case CAPITAL_LETTERS_TYPE_SPEAK_CAP -> {
          // To resolve the limitation of [length == 1]. "Say capital" is handled by compositor
          // variable.
        }
        case CAPITAL_LETTERS_TYPE_PITCH ->
            pitch = min(pitch * CAPITAL_LETTER_PITCH_RATE, CAPITAL_LETTER_PITCH_RATE_UPPER_BOUND);
        case CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK -> {
          // TODO: The raw resource of sound feedback is required for capital letter.
          // The window change sound stands in here, so its vibration would feel like a new window.
          if (feedbackController != null) {
            feedbackController.playAuditoryWithoutHaptic(R.raw.window_state, eventId);
          }
        }
        default -> {}
      }
      if (capLetterFeedback != CAPITAL_LETTERS_TYPE_SPEAK_CAP) {
        // Some engines say "capital" for a capital letter on its own (#549). In lower case it has
        // only the pitch or sound chosen here.
        @Nullable CharSequence lowered = CapitalLetterSpan.withLoneCapitalLowercased(text, locale);
        if (lowered != null) {
          text = lowered;
        }
      }
    }

    // Text in a language with a voice profile of its own is said with that profile's rate and
    // pitch, changed as this fragment's are.
    VoiceProfiles.@Nullable VoiceProfile languageProfile =
        text == null ? null : LanguageVoices.profileFor(locale);
    // A number said with the number voice is changed as this fragment is, too.
    if (languageProfile != null
        || (text != null && params.containsKey(NumberSpeech.SPEECH_PARAM_NUMBER))) {
      if (languageProfile != null) {
        params.put(LanguageVoices.SPEECH_PARAM_PROFILE, languageProfile.id());
      }
      params.put(LanguageVoices.SPEECH_PARAM_RATE, String.valueOf(rate / Math.max(speechRate, 0.1f)));
      params.put(
          LanguageVoices.SPEECH_PARAM_PITCH, String.valueOf(pitch / Math.max(speechPitch, 0.1f)));
    }

    final String logText = (text == null) ? null : String.format("\"%s\"", text.toString());
    LogUtils.v(
        TAG,
        "Speaking fragment text=%s, utteranceId=%s, TtsSpan=%s, locale=%s, event=%s",
        logText,
        feedbackItem.getUtteranceId(),
        SpannableUtils.spansToStringForLogging(text, TtsSpan.class),
        locale,
        eventId);

    if (text != null && feedbackItem.hasFlag(FeedbackItem.FLAG_FORCE_FEEDBACK)) {
      mDelegate.onSpeakingForcedFeedback();
    }

    sourceIsVolumeControl = feedbackItem.hasFlag(FLAG_SOURCE_IS_VOLUME_CONTROL);
    @Nullable CommandVoice profileVoice = text == null ? null : profileVoiceFor(feedbackItem);
    if (profileVoice != null) {
      // If the voice can't say it soon enough, SandFly's own voice says it, as it would have.
      final CharSequence commandText = text;
      final HashMap<String, String> commandParams = new HashMap<>(params);
      final float commandPitch = pitch;
      final float commandRate = rate;
      if (speakInCommandVoice(
          profileVoice,
          feedbackItem.getUtteranceId(),
          commandText,
          feedbackItem.shouldFlushGlobalTtsQueue(),
          // Only the result of a command or a popup, each in its own group: pasted and cut text
          // interrupt their own group too, but must not stop what the voice says of another.
          replacesEarlierText(
              feedbackItem.getUtteranceGroup(),
              feedbackItem.hasFlag(
                  FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP)),
          feedbackItem.getUtteranceGroup(),
          preventDeviceSleep,
          callerUsage,
          // Deleted text, and capital letters with Change pitch, differ from typed text in pitch.
          feedbackItem.hasFlag(FeedbackItem.FLAG_KEYBOARD_ECHO)
              ? pitch / Math.max(speechPitch, 0.1f)
              : 1f,
          () ->
              failoverTts.speak(
                  commandText,
                  locale,
                  commandPitch,
                  commandRate,
                  commandParams,
                  customFlags,
                  stream,
                  volume,
                  preventDeviceSleep,
                  /* flush= */ false,
                  eventId))) {
        displayInOverlay(text, eventId);
        return true;
      }
    }
    // It's okay if the utterance is empty, the fail-over TTS will
    // immediately call the fragment completion listener. This process is
    // important for things like continuous reading.
    failoverTts.speak(
        text,
        locale,
        pitch,
        rate,
        params,
        customFlags,
        stream,
        volume,
        preventDeviceSleep,
        feedbackItem.shouldFlushGlobalTtsQueue(),
        eventId);

    displayInOverlay(text, eventId);

    return true;
  }

  private void displayInOverlay(@Nullable CharSequence text, @Nullable EventId eventId) {
    if (ttsOverlay != null) {
      if (eventId != null) {
        ttsOverlay.displayText(text, eventId.getEventSubtype());
      } else {
        ttsOverlay.displayText(text);
      }
    }
  }

  /**
   * Whether an item of {@code utteranceGroup} that interrupts its group replaces the texts that a
   * voice profile is saying of the same group, said over SandFly's speech: the result of a command
   * and a popup do. Pasted and cut text interrupt their own group too, but must not stop what the
   * voice says of another group.
   */
  @VisibleForTesting
  static boolean replacesEarlierText(int utteranceGroup, boolean interruptsItsGroup) {
    return interruptsItsGroup
        && (utteranceGroup == UTTERANCE_GROUP_POPUPS
            || utteranceGroup == UTTERANCE_GROUP_COMMAND_FEEDBACK);
  }

  /**
   * Says a fragment in the command voice, if there is one, and tells the controller when it ends,
   * as the speech engine would. Speech that is said over SandFly's speech ends at once, so that it
   * doesn't hold back the speech after it.
   *
   * @param flush whether the item interrupts what SandFly is saying, as it does when the speech
   *     engine says it
   * @param replacesEarlier whether the item replaces the one before it of its utterance group (a
   *     popup or the result of a command). Said over SandFly's speech, the one before it has
   *     ended in the speech queue already, so the voice stops what it says of that group
   * @param group the utterance group of the item, so that the voice stops only the texts of that
   *     group
   * @param holdScreen whether the screen is kept on while the voice says it, as SandFly's voice
   *     would; not for speech said over SandFly's speech, which ends at once in the queue
   * @param usage the audio usage the voice plays the fragment with, such as the volume of the
   *     caller of a call, or null for the one of SandFly's speech
   * @param pitch the pitch of the fragment, as a multiple of the voice profile's
   * @param fallback says the fragment in SandFly's voice, when the command voice can't
   * @return false if there is no command voice or it isn't active, so the speech engine says the
   *     fragment
   */
  private boolean speakInCommandVoice(
      @Nullable CommandVoice voice,
      String utteranceId,
      CharSequence text,
      boolean flush,
      boolean replacesEarlier,
      int group,
      boolean holdScreen,
      @Nullable Integer usage,
      float pitch,
      Runnable fallback) {
    if (voice == null) {
      return false;
    }
    final boolean over = voice.isOverSpeech();
    final boolean holds = holdScreen && !over;
    if (over && replacesEarlier && !utteranceId.equals(replacedEarlierUtteranceId)) {
      // Said over SandFly's speech, the item before it has ended in the speech queue already, so
      // there is nothing there for the group to interrupt: the voice stops what it says of it.
      // Once per item: its later fragments must not stop its earlier ones. Also when SandFly's
      // voice says this item, as while the voice profile reads a notification.
      replacedEarlierUtteranceId = utteranceId;
      voice.stopGroup(group, /* includingOverSpeech= */ true);
    }
    if (!voice.isActive()) {
      return false;
    }
    if (flush) {
      // The speech engine would have stopped what SandFly is saying, and its emoji and language
      // voices, before saying this: the old speech must not play on under the command voice.
      failoverTts.stopFromSandFly();
    }
    if (holds) {
      failoverTts.holdScreenForOtherVoice(utteranceId);
    }
    voice.say(
        // The fallback gets the text as it was, for the entries of SandFly's engine.
        forEngine(text, voice.engine()),
        group,
        usage,
        pitch,
        new CommandVoice.Callback() {
          @Override
          public void onStart() {
            if (!over) {
              mHandler.post(() -> onFragmentStarted(utteranceId));
            }
          }

          @Override
          public void onDone(boolean spoken) {
            if (holds) {
              failoverTts.endScreenHoldForOtherVoice(utteranceId);
            }
            if (!over) {
              mHandler.post(
                  () ->
                      onFragmentCompleted(
                          utteranceId, spoken, /* advance= */ true, /* notifyObserver= */ false));
            }
          }

          @Override
          public void onUnavailable() {
            // In the speech queue, SandFly's voice says it and ends the item, as for any text. Text
            // said over SandFly's speech has ended already, so it is dropped. Not if the item was
            // interrupted meanwhile: the old text must not follow the speech that replaced it.
            if (holds) {
              failoverTts.endScreenHoldForOtherVoice(utteranceId);
            }
            if (!over) {
              mHandler.post(
                  () -> {
                    if (currentFeedbackItem != null
                        && utteranceId.equals(currentFeedbackItem.getUtteranceId())) {
                      fallback.run();
                    }
                  });
            }
          }
        });
    if (over) {
      mHandler.post(() -> onFragmentStarted(utteranceId));
      mHandler.post(
          () ->
              onFragmentCompleted(
                  utteranceId, /* success= */ true, /* advance= */ true, /* notifyObserver= */ false));
    }
    return true;
  }

  /** The utterance ID of the last popup or command result that stopped the ones before it. */
  private @Nullable String replacedEarlierUtteranceId;

  /** Stops the command voice, if it is saying something. */
  private void stopCommandVoice(boolean includingOverSpeech) {
    final CommandVoice command = commandVoice;
    if (command != null) {
      command.stop(includingOverSpeech);
    }
    final CommandVoice popup = popupVoice;
    if (popup != null) {
      popup.stop(includingOverSpeech);
    }
    final CommandVoice caller = callerVoice;
    if (caller != null) {
      caller.stop(includingOverSpeech);
    }
    final CommandVoice echo = keyboardEchoVoice;
    if (echo != null) {
      echo.stop(includingOverSpeech);
    }
  }

  private void playEarconsAndHaptics(
      @Nullable Set<Integer> earcons,
      @Nullable Set<Integer> haptics,
      @Nullable Bundle nonSpeechParams,
      @Nullable EventId eventId) {
    if (earcons != null) {
      playEarcons(earcons, nonSpeechParams == null ? Bundle.EMPTY : nonSpeechParams, eventId);
    }
    if (haptics != null && feedbackController != null) {
      for (int keyResId : haptics) {
        feedbackController.playHaptic(keyResId, eventId);
      }
    }
  }

  /**
   * Plays all earcons stored in a {@link FeedbackFragment}.
   *
   * @param fragment The fragment to process
   */
  private void playEarconsFromFragment(FeedbackFragment fragment, @Nullable EventId eventId) {
    playEarcons(fragment.getEarcons(), fragment.getNonSpeechParams(), eventId);
  }

  /** Plays the vibrations of the earcons of {@code fragment}, whose sounds are left out. */
  private void playEarconVibrationsFromFragment(
      FeedbackFragment fragment, @Nullable EventId eventId) {
    if (feedbackController == null
        || !fragment.getNonSpeechParams().getBoolean(Utterance.KEY_METADATA_EARCON_VIBRATES, true)) {
      return;
    }
    for (int keyResId : fragment.getEarcons()) {
      feedbackController.playSoundVibration(keyResId, eventId);
    }
  }

  private void playEarcons(
      Set<Integer> earcons, Bundle nonSpeechParams, @Nullable EventId eventId) {
    final float earconRate = nonSpeechParams.getFloat(Utterance.KEY_METADATA_EARCON_RATE, 1.0f);
    final float earconVolume = nonSpeechParams.getFloat(Utterance.KEY_METADATA_EARCON_VOLUME, 1.0f);
    final float earconX = nonSpeechParams.getFloat(Utterance.KEY_METADATA_EARCON_X, -1.0f);
    final float earconY = nonSpeechParams.getFloat(Utterance.KEY_METADATA_EARCON_Y, -1.0f);
    final boolean earconVibrates =
        nonSpeechParams.getBoolean(Utterance.KEY_METADATA_EARCON_VIBRATES, true);

    if (feedbackController != null) {
      for (int keyResId : earcons) {
        if (earconVibrates) {
          feedbackController.playAuditory(
              keyResId, earconRate, earconVolume, earconX, earconY, eventId);
        } else {
          feedbackController.playAuditoryWithoutHaptic(
              keyResId, earconRate, earconVolume, earconX, earconY, eventId);
        }
      }
    }
  }

  /**
   * Produces all haptic feedback stored in a {@link FeedbackFragment}.
   *
   * @param fragment The fragment to process
   */
  private void playHapticsFromFragment(FeedbackFragment fragment, @Nullable EventId eventId) {
    if (feedbackController != null) {
      for (int keyResId : fragment.getHaptics()) {
        feedbackController.playHaptic(keyResId, eventId);
      }
    }
  }

  /**
   * @return The utterance ID, or -1 if the ID is invalid.
   */
  private static int parseUtteranceId(String utteranceId) {
    // Check for bad utterance ID. This should never happen.
    if (!utteranceId.startsWith(UTTERANCE_ID_PREFIX)) {
      LogUtils.e(TAG, "Bad utterance ID: %s", utteranceId);
      return -1;
    }

    try {
      return Integer.parseInt(utteranceId.substring(UTTERANCE_ID_PREFIX.length()));
    } catch (NumberFormatException e) {
      e.printStackTrace();
      return -1;
    }
  }

  /**
   * Called when transitioning from an idle state to a speaking state, e.g. the queue was empty,
   * there was no current speech, a speech item was added to the queue, and {@link #resume()} is
   * called when status is {@link #STATUS_PAUSE} .
   *
   * @see #handleSpeechCompleted(int status)
   */
  private void handleSpeechStarting() {
    for (SpeechController.Observer observer : observers) {
      observer.onSpeechStarting();
    }

    // Focus kept from the speech just before is held still, unless another app took it, which
    // the focus listener notes.
    mHandler.removeCallbacks(abandonAudioFocus);
    boolean useAudioFocus =
        this.useAudioFocus && !audioFocusHeld && !mediaVolumeDucking.isLowered();
    if (useAudioFocus) {
      List<AudioRecordingConfiguration> recordConfigurations =
          audioManager.getActiveRecordingConfigurations();
      if (!recordConfigurations.isEmpty()) {
        useAudioFocus = false;
      }
    }
    // An assistant such as Gemini stops its answer for good when it loses focus, even when it
    // could duck, so speech plays alongside it instead.
    if (useAudioFocus && isAssistantPlaying()) {
      useAudioFocus = false;
    }
    // Media on another output, such as a Bluetooth speaker while Audio output keeps speech on the
    // phone speaker, keeps its volume.
    if (useAudioFocus
        && speechApartFromMedia != null
        && speechApartFromMedia.getAsBoolean()) {
      LogUtils.v(TAG, "Speech plays apart from media, no audio focus.");
      useAudioFocus = false;
    }

    // Speech on the media volume would be lowered with it; Android's ducking lowers only other
    // audio.
    if (useAudioFocus
        && mediaVolumeDucking.isEnabled()
        && FailoverTextToSpeech.getSpeechAudioStream(mContext) != AudioManager.STREAM_MUSIC) {
      mediaVolumeDucking.lower();
      useAudioFocus = false;
    }

    if (useAudioFocus) {
      LogUtils.v(TAG, "Request Audio Focus.");
      int result;
      if (BuildVersionUtils.isAtLeastO()) {
        result = audioManager.requestAudioFocus(mAudioFocusRequest);
      } else {
        result =
            audioManager.requestAudioFocus(
                mAudioFocusListener,
                DEFAULT_STREAM,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
      }
      audioFocusHeld = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
      if (audioFocusHeld) {
        audioFocusRequested = true;
      }
    }

    if (mIsSpeaking) {
      LogUtils.e(TAG, "Started speech while already speaking!");
    }

    mIsSpeaking = true;
  }

  /** Returns whether an app is playing assistant audio, such as Gemini speaking an answer. */
  private boolean isAssistantPlaying() {
    for (AudioPlaybackConfiguration config : audioManager.getActivePlaybackConfigurations()) {
      if (config.getAudioAttributes().getUsage() == AudioAttributes.USAGE_ASSISTANT) {
        return true;
      }
    }
    return false;
  }

  /**
   * Called when transitioning from a speaking state to an idle/pause state, e.g. all queued
   * utterances have been spoken, the last utterance has completed and {@link #pause()} is called
   * when {@link #isSpeaking()} is {@code true}
   *
   * @see #handleSpeechStarting()
   */
  private void handleSpeechCompleted(int status) {
    if (!mIsSpeaking) {
      // Speech already completed, such as when an interrupt completes the current item and the
      // engine then reports that it stopped. Audio focus was released then, and observers told,
      // except that a pause that stopped the speech is only known now.
      if (status == STATUS_PAUSE) {
        for (SpeechController.Observer observer : observers) {
          observer.onSpeechPaused();
        }
      }
      return;
    }

    for (SpeechController.Observer observer : observers) {
      if (status == STATUS_PAUSE) {
        observer.onSpeechPaused();

      } else if (status != STATUS_ERROR_DONT_NOTIFY_OBSERVER) {
        observer.onSpeechCompleted();
      }
    }

    if (audioFocusRequested || mediaVolumeDucking.isLowered()) {
      // Kept for speech that starts again shortly.
      mHandler.removeCallbacks(abandonAudioFocus);
      mHandler.postDelayed(abandonAudioFocus, AUDIO_FOCUS_KEEP_MS);
    }

    mIsSpeaking = false;
  }

  /**
   * Clears the speech queue and completes the current speech item, if any.
   *
   * @param notifyObserver Whether to notify the observer about the completion of the current {@link
   *     FeedbackItem}
   */
  private void clearCurrentAndQueuedUtterances(boolean notifyObserver) {
    // We should save some of the feedback information to provide Pause / Resume feedback.
    // Because clearCurrentAndQueuedUtterances() clears all feedback
    // before recognizing the single tap with two fingers gesture.
    saveCurrentFeedbackInfo();

    // TODO: We need to traverse the items in feedbackQueue to keep
    //  item#isGloballyUninterruptible without introducing the issue of checkForComodification in
    //  this clear method.

    feedbackQueue.clear();
    currentFragmentIterator = null;

    if (currentFeedbackItem != null) {
      final String utteranceId = currentFeedbackItem.getUtteranceId();
      onFragmentCompleted(utteranceId, /* success= */ false, /* advance= */ true, notifyObserver);
      currentFeedbackItem = null;
    }
  }

  /**
   * Removes speech items from the speech queue and completes the current speech item if the speech
   * items are in queue modes other than QUEUE_MODE_CAN_IGNORE_INTERRUPTS or
   * QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS or
   * QUEUE_MODE_GLOBALLY_UNINTERRUPTED.
   *
   * @param notifyObserver Whether to notify the observer about the completion of the current {@link
   *     FeedbackItem}
   * @return {@code true} if speech has been cleared from the speech queue and the currently
   *     speaking speech has been interrupted
   */
  private boolean clearCurrentAndQueuedUtterancesThatDontIgnoreInterrupts(boolean notifyObserver) {

    ListIterator<FeedbackItem> iterator = feedbackQueue.listIterator(0);
    while (iterator.hasNext()) {
      FeedbackItem currentItem = iterator.next();
      if (currentItem.isGloballyUninterruptible()) {
        continue;
      }
      if (!currentItem.canIgnoreInterrupts()) {
        iterator.remove();
        notifyItemInterrupted(currentItem);
      }
    }

    boolean currentFeedbackInterrupted = false;
    if (currentFeedbackItem != null
        && !currentFeedbackItem.isGloballyUninterruptible()
        && !currentFeedbackItem.canIgnoreInterrupts()) {
      notifyItemInterrupted(currentFeedbackItem);
      currentFeedbackInterrupted = true;
    }

    if ((currentFeedbackItem == null) || currentFeedbackInterrupted) {
      currentFragmentIterator = null;
      if (!feedbackQueue.isEmpty()) {
        speakNextItem();
      } else if (currentFeedbackItem != null) {
        final String utteranceId = currentFeedbackItem.getUtteranceId();
        onFragmentCompleted(utteranceId, false /* success */, true /* advance */, notifyObserver);
        currentFeedbackItem = null;
        return true;
      }
    } else {
      LogUtils.v(
          TAG, "Queued speech item, waiting for \"%s\"", currentFeedbackItem.getUtteranceId());
    }
    return false;
  }

  private void clearUtteranceRangeStartCallbacks() {
    mUtteranceRangeStartCallbacks.clear();
  }

  /**
   * Clears (and optionally posts) all pending completion actions.
   *
   * @param execute {@code true} to post actions to the handler.
   */
  private void clearUtteranceCompletionActions(boolean execute) {
    if (!execute) {
      mUtteranceCompleteActions.clear();
      return;
    }

    UtteranceCompleteAction action;
    while ((action = mUtteranceCompleteActions.poll()) != null) {
      UtteranceCompleteRunnable runnable = action.runnable;
      if (runnable != null) {
        runUtteranceCompleteRunnable(runnable, STATUS_INTERRUPTED);
      }
    }

    // Don't call handleSpeechCompleted(int status), it will be called by the TTS when
    // it stops the current current utterance.
  }

  /** Save the current feedback and the contents of the feedback queue. */
  private void saveCurrentFeedbackInfo() {
    // Engines that report no word positions get an estimate, so the saved speech resumes near where
    // it stopped.
    if (failoverTts != null) {
      failoverTts.reportEstimatedProgress();
    }
    feedbackSavedTime = SystemClock.uptimeMillis();
    cachedFeedbackQueue = new ArrayList<>(feedbackQueue);
    cachedFeedbackItem = currentFeedbackItem;
    cachedFragmentIterator =
        currentFragmentIterator != null ? currentFragmentIterator.deepCopy() : null;
  }

  /** Load the saved feedback and the contents of the feedback queue. */
  private void loadSavedFeedbackInfo() {
    if (savedFeedbackQueue == null || savedFragmentIterator == null) {
      return;
    }
    feedbackQueue = savedFeedbackQueue;
    savedFeedbackQueue = null;
    currentFeedbackItem = savedFeedbackItem;
    currentFragmentIterator = savedFragmentIterator;
    savedFragmentIterator = null;
  }

  /** Reset the saved feedback and the contents of the feedback queue. */
  private void resetSavedFeedbackInfo() {
    requestPause = false;
    savedFragmentIterator = null;
    savedFeedbackItem = null;
    cachedFragmentIterator = null;
    cachedFeedbackItem = null;
    if (savedFeedbackQueue != null) {
      savedFeedbackQueue.clear();
    }
    if (cachedFeedbackQueue != null) {
      cachedFeedbackQueue.clear();
    }
  }

  private void onFragmentStarted(String utteranceId) {
    final int utteranceIndex = SpeechControllerImpl.parseUtteranceId(utteranceId);
    onUtteranceStarted(utteranceIndex);
  }

  private void onFragmentRangeStarted(String utteranceId, int start, int end) {
    int offset = 0;
    if (currentFragmentIterator != null) {
      currentFragmentIterator.onFragmentRangeStarted(utteranceId, start, end);
      offset = currentFragmentIterator.getFeedbackItemOffset();
    }
    final int utteranceIndex = SpeechControllerImpl.parseUtteranceId(utteranceId);
    onUtteranceRangeStarted(utteranceIndex, start + offset, end + offset);
  }

  /**
   * Handles completion of a {@link FeedbackFragment}.
   *
   * <p>
   *
   * @param utteranceId The ID of the {@link FeedbackItem} the fragment belongs to.
   * @param success Whether the fragment was spoken successfully.
   * @param advance Whether to advance to the next queue item.
   * @param notifyObserver Whether to notify the Observer about the completion of the {@link
   *     FeedbackFragment}. This parameter is ignored if the corresponding {@link FeedbackFragment}
   *     completed successfully, or it was interrupted by another {@link FeedbackFragment}.
   */
  private void onFragmentCompleted(
      String utteranceId, boolean success, boolean advance, boolean notifyObserver) {
    if (currentFragmentIterator != null) {
      currentFragmentIterator.onFragmentCompleted(utteranceId, success);
    }

    final int utteranceIndex = SpeechControllerImpl.parseUtteranceId(utteranceId);
    final boolean interrupted =
        (currentFeedbackItem != null) && !currentFeedbackItem.getUtteranceId().equals(utteranceId);

    final int status;
    if (interrupted) {
      status = STATUS_INTERRUPTED;
    } else if (requestPause
        && savedFeedbackItem != null
        && utteranceId.equals(savedFeedbackItem.getUtteranceId())) {
      status = STATUS_PAUSE;
    } else if (success) {
      status = STATUS_SPOKEN;
    } else if (!notifyObserver) {
      status = STATUS_ERROR_DONT_NOTIFY_OBSERVER;
    } else {
      status = STATUS_ERROR;
    }

    // Process the next fragment for this FeedbackItem if applicable.
    if ((status != STATUS_SPOKEN) || !processNextFragmentInternal()) {
      // If speaking resulted in an error, was ultimately interrupted, or
      // there are no additional fragments to speak as part of the current
      // FeedbackItem, finish processing of this utterance.
      try {
        onUtteranceCompleted(utteranceIndex, status, interrupted, advance);
      } catch (IndexOutOfBoundsException e) {
        if (!catchIndexOutOfBounds) {
          throw new IndexOutOfBoundsException(
              String.format(
                  "shouldHandleTtsCallBackInHandlerThread=%s , original message=%s",
                  shouldHandleTtsCallBackInHandlerThread, e.getMessage()));
        }
      }
    }
  }

  /**
   * Handles the start of an {@link Utterance}/{@link FeedbackItem}.
   *
   * @param utteranceIndex The ID of the utterance that starts.
   */
  private void onUtteranceStarted(int utteranceIndex) {
    GestureSpeechTiming.onSpeechStarted();
    UtteranceStartAction action;
    while (((action = mUtteranceStartActions.peek()) != null)
        && (action.utteranceIndex <= utteranceIndex)) {
      mUtteranceStartActions.remove(action);
      final UtteranceStartRunnable runnable = action.runnable;
      if (runnable != null) {
        if (shouldHandleTtsCallBackInHandlerThread) {
          mHandler.post(
              new Runnable() {
                @Override
                public void run() {
                  runnable.run();
                }
              });
        } else {
          runnable.run();
        }
      }
    }
  }

  private void onUtteranceRangeStarted(int utteranceIndex, final int start, final int end) {
    final UtteranceRangeStartCallback callback = mUtteranceRangeStartCallbacks.get(utteranceIndex);
    if (callback != null) {
      if (shouldHandleTtsCallBackInHandlerThread) {
        mHandler.post(
            new Runnable() {
              @Override
              public void run() {
                callback.onUtteranceRangeStarted(start, end);
              }
            });
      } else {
        callback.onUtteranceRangeStarted(start, end);
      }
    }
  }

  /**
   * Handles the completion of an {@link Utterance}/{@link FeedbackItem}.
   *
   * @param utteranceIndex The ID of the utterance that has completed.
   * @param status One of {@link SpeechControllerImpl#STATUS_ERROR}, {@link
   *     SpeechControllerImpl#STATUS_INTERRUPTED}, or {@link SpeechControllerImpl#STATUS_SPOKEN}
   * @param interrupted {@code true} if the utterance was interrupted, {@code false} otherwise
   * @param advance Whether to advance to the next queue item.
   */
  private void onUtteranceCompleted(
      int utteranceIndex, int status, boolean interrupted, boolean advance) {
    sourceIsVolumeControl = false;
    UtteranceCompleteAction action;
    while (((action = mUtteranceCompleteActions.peek()) != null)
        && (action.utteranceIndex <= utteranceIndex)) {
      mUtteranceCompleteActions.remove(action);
      UtteranceCompleteRunnable runnable = action.runnable;
      if (runnable != null) {
        runUtteranceCompleteRunnable(runnable, status);
      }
    }
    // An utterance that ended before it started, such as one silenced or interrupted first, never
    // starts: its start action would otherwise run when a later utterance starts.
    UtteranceStartAction startAction;
    while (((startAction = mUtteranceStartActions.peek()) != null)
        && (startAction.utteranceIndex <= utteranceIndex)) {
      mUtteranceStartActions.remove(startAction);
    }

    mUtteranceRangeStartCallbacks.remove(utteranceIndex);

    if (speechListener != null) {
      speechListener.onUtteranceCompleted(utteranceIndex, status);
    }

    if (interrupted) {
      // We finished an utterance, but we weren't expecting to see a
      // completion. This means we interrupted a previous utterance and
      // can safely ignore this callback.
      LogUtils.v(
          TAG,
          "Interrupted %d with %s",
          utteranceIndex,
          (currentFeedbackItem == null) ? null : currentFeedbackItem.getUtteranceId());
      return;
    }

    if (advance && !speakNextItem()) {
      handleSpeechCompleted(status);
    }
  }

  private void onTtsInitialized(boolean wasSwitchingEngines) {
    mDelegate.onTtsReady();
    // The previous engine may not have shut down correctly, so make sure to
    // clear the "current" speech item.
    mHandler.removeCallbacks(speakAfterVoiceProfileEngineWait);
    boolean itemEnded = false;
    if (currentFeedbackItem != null) {
      onFragmentCompleted(
          currentFeedbackItem.getUtteranceId(),
          false /* success */,
          false /* advance */,
          true /* notifyObserver */);
      currentFeedbackItem = null;
      itemEnded = true;
    }

    // A change of voice profile speaks the profile's name, which the engine's would cover. A
    // settings profile changes the engine as quietly as its voice profile.
    if (wasSwitchingEngines
        && ttsChangeAnnouncementEnabled
        && !mSkipNextTTSChangeAnnouncement
        && !failoverTts.isEngineForVoiceProfile()
        && !failoverTts.isEngineForSettingsProfile()
        && !failoverTts.isEngineRestarted()) {
      speakCurrentEngine();
    } else if (!feedbackQueue.isEmpty()) {
      speakNextItem();
    }
    if (itemEnded && currentFeedbackItem == null && feedbackQueue.isEmpty()) {
      // The item ended without advancing and nothing follows it: speech has ended, so speaking
      // state and audio focus are released.
      handleSpeechCompleted(STATUS_INTERRUPTED);
    }
    mSkipNextTTSChangeAnnouncement = false;
  }

  private void runUtteranceCompleteRunnable(
      @NonNull UtteranceCompleteRunnable runnable, int status) {
    CompletionRunner runner = new CompletionRunner(runnable, status);
    if (shouldHandleTtsCallBackInHandlerThread) {
      mHandler.post(runner);
    } else {
      runner.run();
    }
  }

  /**
   * Removes and speaks the next {@link FeedbackItem} in the queue, interrupting the current
   * utterance if necessary.
   *
   * @return {@code false} if there are no more queued speech items.
   */
  private boolean speakNextItem() {
    if (!feedbackQueue.isEmpty() && failoverTts.isStartingVoiceProfileEngine()) {
      // Speech waits for a voice profile's engine to start, to be said in the profile's voice.
      currentFeedbackItem = null;
      mHandler.removeCallbacks(speakAfterVoiceProfileEngineWait);
      mHandler.postDelayed(
          speakAfterVoiceProfileEngineWait, failoverTts.voiceProfileEngineWaitLeft() + 1);
      return false;
    }
    final FeedbackItem previousItem = currentFeedbackItem;
    final FeedbackItem nextItem;
    // The queue can be cleared from another thread between the emptiness check and the removal.
    final List<FeedbackItem> queue = feedbackQueue;
    synchronized (queue) {
      nextItem = queue.isEmpty() ? null : queue.remove(0);
    }

    currentFeedbackItem = nextItem;

    if (nextItem == null) {
      LogUtils.v(TAG, "No next item, stopping speech queue");
      return false;
    }

    if (previousItem == null && !shouldSilenceSpeech(nextItem)) {
      handleSpeechStarting();
    }
    speakNextItemInternal(nextItem);
    return true;
  }

  // Version of dump that allows passing in languages. Needed for tts configured sub applications.
  public void dump(Logger dumpLogger, Set<Locale> languages) {
    dumpLogger.log("Speech Controller");
    dumpLanguages(dumpLogger, languages);
    dumpLogger.log(toString());
    dumpLogger.log("");
  }

  // Dump supported languages from TTS voices.
  private void dumpLanguages(Logger dumpLogger, Set<Locale> languages) {
    dumpLogger.log(" supported languages=%s\n", languages);
    getFailoverTts().dump(dumpLogger);
  }

  @Override
  public String toString() {
    return "SpeechControllerImpl{"
        + "formattingOptions:"
        + formattingOptions
        + ", formattingFeedbackMode:"
        + formattingFeedbackMode
        + ", cachedInlineFormattingHistory:"
        + cachedInlineFormattingHistory
        + "}";
  }

  @Override
  public void primeTtsEngine() {
    getFailoverTts().primeTtsEngine();
  }

  /**
   * Attempts to parse a float value from a {@link HashMap} of strings.
   *
   * @param params The map to obtain the value from.
   * @param key The key that the value is assigned to.
   * @param defaultValue The default value.
   * @return The parsed float value, or the default value on failure.
   */
  private static float parseFloatParam(
      HashMap<String, String> params, String key, float defaultValue) {
    final String value = params.get(key);

    if (value == null) {
      return defaultValue;
    }

    try {
      return Float.parseFloat(value);
    } catch (NumberFormatException e) {
      LogUtils.e(TAG, "value '%s' is not a string", value);
    }

    return defaultValue;
  }

  /**
   * The TTS callbacks should be invoked via the thread of this handler by default, otherwise it
   * will be via the binder thread.
   */
  private final Handler mHandler = new Handler();

  private final Runnable speakAfterVoiceProfileEngineWait = this::speakAfterVoiceProfileEngineWait;

  /** Speaks the queue in the old engine if a voice profile's engine takes too long to start. */
  private void speakAfterVoiceProfileEngineWait() {
    if (currentFeedbackItem == null && failoverTts.isReady()) {
      speakNextItem();
    }
  }

  private final AudioManager.OnAudioFocusChangeListener mAudioFocusListener =
      new AudioManager.OnAudioFocusChangeListener() {
        @Override
        public void onAudioFocusChange(int focusChange) {
          LogUtils.d(TAG, "Saw audio focus change: %d", focusChange);
          // Called on the main thread.
          if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
            // Requested again when speech next starts.
            audioFocusHeld = false;
            audioFocusRequested = false;
          } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
              || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            // Requested again when speech next starts. The request stays in the focus stack, so
            // it is still abandoned when speech ends.
            audioFocusHeld = false;
          } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN && audioFocusRequested) {
            audioFocusHeld = true;
          }
        }
      };

  private final @Nullable AudioFocusRequest mAudioFocusRequest =
      BuildVersionUtils.isAtLeastO()
          ? new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
              .setOnAudioFocusChangeListener(mAudioFocusListener, mHandler)
              // Without this the system lowers the speech volume when another app requests focus
              // that may duck; speech should keep playing at full volume.
              .setWillPauseWhenDucked(true)
              .setAudioAttributes(
                  new AudioAttributes.Builder()
                      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                      .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                      .build())
              .build()
          : null;

  /** An action that should be performed before a particular utterance index starts. */
  private static class UtteranceStartAction implements Comparable<UtteranceStartAction> {
    public UtteranceStartAction(int utteranceIndex, UtteranceStartRunnable runnable) {
      this.utteranceIndex = utteranceIndex;
      this.runnable = runnable;
    }

    /** The maximum utterance index that can be spoken before this action should be performed. */
    public int utteranceIndex;

    /** The action to execute. */
    public UtteranceStartRunnable runnable;

    @Override
    public int compareTo(@NonNull UtteranceStartAction another) {
      return (utteranceIndex - another.utteranceIndex);
    }
  }

  /** An action that should be performed after a particular utterance index completes. */
  private static class UtteranceCompleteAction implements Comparable<UtteranceCompleteAction> {
    public UtteranceCompleteAction(
        int utteranceIndex,
        @UtteranceGroup int utteranceGroup,
        UtteranceCompleteRunnable runnable) {
      this.utteranceIndex = utteranceIndex;
      this.runnable = runnable;
      this.utteranceGroup = utteranceGroup;
    }

    /** The minimum utterance index that must complete before this action should be performed. */
    public int utteranceIndex;

    /** The action to execute. */
    public UtteranceCompleteRunnable runnable;

    /** The group of the utterance. */
    @UtteranceGroup public int utteranceGroup = UTTERANCE_GROUP_DEFAULT;

    @Override
    public int compareTo(@NonNull UtteranceCompleteAction another) {
      return (utteranceIndex - another.utteranceIndex);
    }
  }

  private interface FeedbackItemPredicate {
    public boolean accept(FeedbackItem item);
  }

  private static class FeedbackItemDisjunctionPredicateSet implements FeedbackItemPredicate {
    private FeedbackItemPredicate mPredicate1;
    private FeedbackItemPredicate mPredicate2;

    public FeedbackItemDisjunctionPredicateSet(
        FeedbackItemPredicate predicate1, FeedbackItemPredicate predicate2) {
      mPredicate1 = predicate1;
      mPredicate2 = predicate2;
    }

    @Override
    public boolean accept(FeedbackItem item) {
      return mPredicate1.accept(item) || mPredicate2.accept(item);
    }
  }

  private static class FeedbackItemConjunctionPredicateSet implements FeedbackItemPredicate {
    private FeedbackItemPredicate mPredicate1;
    private FeedbackItemPredicate mPredicate2;

    public FeedbackItemConjunctionPredicateSet(
        FeedbackItemPredicate predicate1, FeedbackItemPredicate predicate2) {
      mPredicate1 = predicate1;
      mPredicate2 = predicate2;
    }

    @Override
    public boolean accept(FeedbackItem item) {
      return mPredicate1.accept(item) && mPredicate2.accept(item);
    }
  }

  /** Accepts notifications handed to speech before the user's latest gesture or key. */
  private static class NotificationBeforeUserInputPredicate implements FeedbackItemPredicate {
    @Override
    public boolean accept(FeedbackItem item) {
      if (item == null || item.getUtteranceGroup() != UTTERANCE_GROUP_NOTIFICATIONS) {
        return false;
      }
      // Items are stamped with the wall clock.
      long age = System.currentTimeMillis() - item.getCreationTime();
      return RecentUserInput.isRecentAfter(SystemClock.uptimeMillis() - age);
    }
  }

  private static class FeedbackItemInterruptiblePredicate implements FeedbackItemPredicate {
    @Override
    public boolean accept(FeedbackItem item) {
      if (item == null) {
        return false;
      }

      return item.isInterruptibleByNewSpeech();
    }
  }

  private static class FeedbackItemEqualSamplePredicate implements FeedbackItemPredicate {

    private final @Nullable FeedbackItem mSample;
    private final boolean mEqual;

    public FeedbackItemEqualSamplePredicate(@Nullable FeedbackItem sample, boolean equal) {
      mSample = sample;
      mEqual = equal;
    }

    @Override
    public boolean accept(FeedbackItem item) {
      if (mEqual) {
        return mSample == item;
      }

      return mSample != item;
    }
  }

  private static class FeedbackItemUtteranceGroupPredicate implements FeedbackItemPredicate {

    private int mUtteranceGroup;

    public FeedbackItemUtteranceGroupPredicate(int utteranceGroup) {
      mUtteranceGroup = utteranceGroup;
    }

    @Override
    public boolean accept(FeedbackItem item) {
      if (item == null) {
        return false;
      }

      return item.getUtteranceGroup() == mUtteranceGroup;
    }
  }

  private static class FeedbackItemFilter {

    private FeedbackItemPredicate mPredicate;

    public void addFeedbackItemPredicate(FeedbackItemPredicate predicate) {
      if (predicate == null) {
        return;
      }

      if (mPredicate == null) {
        mPredicate = predicate;
      } else {
        mPredicate = new FeedbackItemDisjunctionPredicateSet(mPredicate, predicate);
      }
    }

    public boolean accept(FeedbackItem item) {
      return mPredicate != null && mPredicate.accept(item);
    }
  }

  /** Updates the history of inline feedback. */
  private void updateInlineFormattingHistory(CharSequence text, int flags) {
    if (formattingFeedbackMode == TextFormattingUtils.FEEDBACK_MODE_NONE) {
      cachedInlineFormattingHistory = null;
      return;
    }
    if ((flags & FeedbackItem.FLAG_INLINE_FORMATTING) != 0) {
      cachedInlineFormattingHistory = new InlineFormattingHistory(text);
    }
  }

  /** Clears the history of inline feedback. */
  public void clearInlineFormattingHistory() {
    cachedInlineFormattingHistory = null;
  }

  /**
   * The history of inline feedback.
   *
   * <p>The history is used to cache the last source text in previous speech.
   */
  public static class InlineFormattingHistory {
    protected CharSequence lastSourceText;

    public InlineFormattingHistory(CharSequence sourceText) {
      if (TextUtils.isEmpty(sourceText)) {
        lastSourceText = null;
        return;
      }
      SpannableString spannable = new SpannableString(sourceText);
      SourceTextSpan[] spans = spannable.getSpans(0, sourceText.length(), SourceTextSpan.class);
      if (spans.length == 0) {
        lastSourceText = null;
        return;
      }
      lastSourceText =
          sourceText.subSequence(
              spannable.getSpanStart(spans[spans.length - 1]),
              spannable.getSpanEnd(spans[spans.length - 1]));
    }

    /** Returns the last source text. */
    public CharSequence getLastSourceText() {
      return lastSourceText;
    }

    @Override
    public String toString() {
      return "InlineFormattingHistory{LastSourceText:" + lastSourceText + "}";
    }
  }
}
