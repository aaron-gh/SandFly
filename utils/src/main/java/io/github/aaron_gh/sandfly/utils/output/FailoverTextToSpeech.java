/*
 * Copyright (C) 2015 The Android Open Source Project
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

import static android.speech.tts.TextToSpeech.LANG_AVAILABLE;
import static android.speech.tts.TextToSpeech.LANG_COUNTRY_AVAILABLE;
import static android.speech.tts.TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE;
import static android.speech.tts.TextToSpeech.QUEUE_ADD;
import static androidx.core.content.ContextCompat.RECEIVER_EXPORTED;
import static androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED;
import static io.github.aaron_gh.sandfly.utils.output.SpeechCacheManager.CACHE_UTTERANCE_ID_PREFIX;
import static java.util.Locale.forLanguageTag;

import android.content.BroadcastReceiver;
import android.content.ComponentCallbacks;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.HandlerThread;
import android.os.LocaleList;
import android.os.Looper;
import android.os.Message;
import android.os.ParcelFileDescriptor;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.os.Process;
import android.os.SystemClock;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructPollfd;
import android.provider.Settings.Secure;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeech.Engine;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.telephony.TelephonyManager;
import android.text.Spannable;
import android.text.TextUtils;
import android.text.style.LocaleSpan;
import android.text.style.TtsSpan;
import android.util.Log;
import android.util.Pair;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import androidx.annotation.RequiresApi;
import androidx.annotation.VisibleForTesting;
import androidx.annotation.WorkerThread;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.utils.AudioModes;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.KeepScreenOn;
import io.github.aaron_gh.sandfly.utils.Logger;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Performance.ChangeLocaleAction;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils.IdentifierSpan;
import io.github.aaron_gh.sandfly.utils.WeakReferenceHandler;
import io.github.aaron_gh.sandfly.utils.broadcast.SameThreadBroadcastReceiver;
import io.github.aaron_gh.sandfly.utils.compat.provider.SettingsCompatUtils.SecureCompatUtils;
import io.github.aaron_gh.sandfly.utils.compat.speech.tts.TextToSpeechCompatUtils;
import io.github.aaron_gh.sandfly.utils.output.SpeechCacheManager.LoadSpeechResultNotifier;
import io.github.aaron_gh.sandfly.utils.output.SpeechCachePlayer.PlaybackStateListener;
import io.github.aaron_gh.sandfly.utils.output.SpeechCachePlayer.SpeechInfo;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceChoice;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.auto.value.AutoValue;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Wrapper for {@link TextToSpeech} that handles fail-over when a specific engine does not work.
 *
 * <p>Does <strong>NOT</strong> implement queuing! Every call to {@link #speak} flushes the global
 * speech queue.
 *
 * <p>This wrapper handles the following:
 *
 * <ul>
 *   <li>Fail-over from a failing TTS to a working one
 *   <li>Splitting utterances into &lt;4k character chunks
 *   <li>Switching to the system TTS when media is unmounted
 *   <li>Utterance-specific pitch and rate changes
 *   <li>Pitch and rate changes relative to the user preference
 * </ul>
 */
@SuppressWarnings("deprecation")
public class FailoverTextToSpeech {
  private static final String TAG = "FailoverTextToSpeech";

  /** The package name for the Google TTS engine. */
  static final String PACKAGE_GOOGLE_TTS = "com.google.android.tts";

  /** Number of times a TTS engine can fail before switching. */
  private static final int MAX_TTS_FAILURES = 3;

  /** Maximum number of TTS error messages to print to the log. */
  private static final int MAX_LOG_MESSAGES = 10;

  public static final String AGGRESSIVE_CHUNK = "AggressiveChunk";

  public static final int VALUE_ON = 1;

  // Some apps have their own rate setting and send the absolute rate
  // Others have rate increase/decrease controls and just send the multiplier
  public static final String RATE_PARAMETER_TYPE = "RateParameterType";
  public static final int MULTIPLIER = 0; // This is the default
  public static final int ABSOLUTE = 1;

  /**
   * Ensure the consecutive manipulation is thread safe. For example, to synthesize file with give
   * locale, we need to invoke {@link TextToSpeech#setLanguage(Locale)} and {@link
   * TextToSpeech#synthesizeToFile(CharSequence, Bundle, File, String)}.
   */
  private final Object ttsLock = new Object();

  /** Removes the speech from the speech cache with the given {@link SpeechInfo}. */
  void removeSpeech(SpeechInfo speechInfo) {
    if (speechCacheManager != null) {
      speechCacheManager.removeSpeech(speechInfo);
    }
  }

  /** Clears the entire in-memory speech cache. */
  void cleanCache() {
    if (speechCacheManager != null) {
      speechCacheManager.cleanCache();
    }
  }

  /**
   * Sets the voice for the TTS engine.
   *
   * @param voice The voice to set.
   */
  public void setVoice(Voice voice) {
    if (isReady()) {
      synchronized (ttsLock) {
        setEngineVoice(voice);
      }
    }
  }

  /**
   * Sets {@code voice} on {@link #tts} and keeps it in {@link #setOnEngine}. Call with {@link
   * #ttsLock}.
   */
  private int setEngineVoice(Voice voice) {
    int status = tts.setVoice(voice);
    if (status == TextToSpeech.SUCCESS) {
      setOnEngine = voice;
    }
    return status;
  }

  /**
   * Sets {@code locale} on {@link #tts} and keeps it in {@link #setOnEngine}. Call with {@link
   * #ttsLock}.
   */
  private int setEngineLanguage(Locale locale) {
    int status = tts.setLanguage(locale);
    if (!isNotAvailableStatus(status)) {
      setOnEngine = locale;
    }
    return status;
  }

  /**
   * Sets the voice or language last set on the engine in use again, after a lookup of languages
   * over another connection to {@code engine}. Some engines, such as Jieshuo+, take the language
   * last set on any connection for all speech, rather than the language sent with each text. Call
   * on the main thread.
   */
  private void setEngineLanguageAgain(String engine) {
    synchronized (ttsLock) {
      @Nullable Object target = setOnEngine;
      if (tts == null || !engine.equals(ttsEngine) || target == null) {
        return;
      }
      try {
        if (target instanceof Voice voice) {
          tts.setVoice(voice);
        } else if (target instanceof Locale locale) {
          tts.setLanguage(locale);
        }
      } catch (RuntimeException e) {
        // The engine may have stopped.
        LogUtils.e(TAG, "Failed to set the language again: %s", e.toString());
      }
    }
  }

  public long getCacheSizeMb() {
    if (speechCacheManager != null) {
      return speechCacheManager.getCacheSizeMb();
    }
    return -1;
  }

  /** Class defining constants used for describing speech parameters. */
  public static final class SpeechParam {
    /** Float parameter for controlling speech volume. Range is {0 ... 2}. */
    public static final String VOLUME = Engine.KEY_PARAM_VOLUME;

    /** Float parameter for controlling speech rate. Range is {0 ... 2}. */
    public static final String RATE = "rate";

    /** Float parameter for controlling speech pitch. Range is {0 ... 2}. */
    public static final String PITCH = "pitch";

    public static final String FALLBACK_LOCALE =
        "com.google.android.tts:EnableEnUsVoiceSelectionFallback";

    private SpeechParam() {}
  }

  /**
   * Constant to flush speech globally. The constant corresponds to the non-public API {@link
   * TextToSpeech#QUEUE_DESTROY}. To avoid a bug, we always need to use {@link
   * TextToSpeech#QUEUE_FLUSH} before using {@link #SPEECH_FLUSH_ALL} -- on Android version M only.
   */
  static final int SPEECH_FLUSH_ALL = 2;

  /**
   * What fraction of the volume seekbar corresponds to a doubling of audio volume.
   *
   * <p>During a phone call, TalkBack speech is redirected from STREAM_MUSIC to STREAM_VOICE_CALL,
   * causing an unexpected change in TalkBack speech volume. During a phone call, we reduce the
   * TalkBack speech volume based on the volume difference between STREAM_MUSIC and
   * STREAM_VOICE_CALL. VOLUME_FRAC_PER_DOUBLING controls the amount of volume reduction per
   * difference of STREAM_MUSIC vs STREAM_VOICE_CALL.
   *
   * <p>On nexus 6, volume doubles every 11% volume seekbar step. On samsung s5, volume doubles
   * every 27% volume step. Setting adjustment too aggressively (too low) causes effective volume to
   * go down when call volume is higher -- the call volume seekbar would work in reverse for
   * TalkBack speech. Setting this adjustment too conservatively (too high) causes the original
   * volume jump to continue, though in lesser degree.
   */
  private static final float VOLUME_FRAC_PER_DOUBLING = 0.25f;

  /**
   * {@link BroadcastReceiver} for determining changes in the media state used for switching the TTS
   * engine.
   */
  private final MediaMountStateMonitor mediaStateMonitor = new MediaMountStateMonitor();

  /** A list of installed TTS engines. */
  private final LinkedList<String> installedTtsEngines = new LinkedList<>();

  private final Context context;
  private final ContentResolver resolver;

  /** The TTS engine. */
  private TextToSpeech tts;

  /** The engine loaded into the current TTS. */
  private String ttsEngine;

  public static final String PREF_TTS_ENGINE_KEY = "pref_tts_engine";
  public static final String PREF_USE_ACCESSIBILITY_STREAM_KEY = "pref_use_accessibility_stream";

  /**
   * The volume speech and sounds use: one of the STREAM_ values below. Before it, the switch above
   * chose between the accessibility volume and the media volume, and it is read while this is
   * unset.
   */
  public static final String PREF_SPEECH_STREAM_KEY = "pref_speech_stream";

  public static final String STREAM_VALUE_ACCESSIBILITY = "accessibility";
  public static final String STREAM_VALUE_MEDIA = "media";
  public static final String STREAM_VALUE_RING = "ring";
  public static final String STREAM_VALUE_CALL = "call";

  /** The setting of the volume the caller of a call is said at, "speech" for the speech volume. */
  public static final String PREF_CALLER_STREAM_KEY = "pref_caller_stream";

  /**
   * The speech parameter that holds the audio usage of one text, when it isn't the one of SandFly's
   * speech. {@link #usageForStream} gives the usages.
   */
  public static final String SPEECH_PARAM_USAGE = "sandfly_audio_usage";

  /** The volumes speech can use, in the order the reading control goes through them. */
  public static final List<String> STREAM_VALUES =
      List.of(STREAM_VALUE_ACCESSIBILITY, STREAM_VALUE_MEDIA, STREAM_VALUE_RING, STREAM_VALUE_CALL);

  /**
   * Set while Backtalk routes its audio to a chosen device, which only accessibility audio follows.
   * Not a user setting.
   */
  public static final String PREF_ROUTE_FORCED_KEY = "pref_audio_route_forced";
  private static final boolean USE_ACCESSIBILITY_STREAM_DEFAULT = true;
  public static final String PREF_SPEAK_IN_PHRASES_KEY = "pref_speak_in_phrases";
  private static final boolean SPEAK_IN_PHRASES_DEFAULT = false;
  private volatile boolean speakInPhrases = SPEAK_IN_PHRASES_DEFAULT;

  /** Plays speech through {@link LowLatencyAudio}, which reaches the speaker sooner. */
  public static final String PREF_LOW_LATENCY_AUDIO_KEY = "pref_low_latency_audio";

  /** Whether the engine of the voice profile used before the current one is kept started. */
  public static final String PREF_KEEP_PREVIOUS_ENGINE_KEY = "pref_keep_previous_voice_engine";

  /** Lets SandFly keep Google's newer synthesis model when changing the rate or pitch. */
  public static final String PREF_GOOGLE_NEWER_VOICE_MODEL_KEY = "pref_google_newer_voice_model";

  private volatile boolean lowLatencyAudio = false;
  private volatile boolean preferNewerGoogleVoiceModel;
  /** {@link VoiceProfiles#GOOGLE_NEWER_MODEL} of the voice profile in use. */
  private volatile boolean profilePrefersNewerGoogleVoiceModel;
  /** The {@link SpeechRateBoost} of the voice in use, 1 for none. */
  private volatile float rateBoost = 1f;

  /**
   * The equalizer values of the voice in use, or null if flat with no effects. See {@link
   * SpeechEqualizer}.
   */
  private volatile SpeechEqualizer.@Nullable Values equalizerValues;

  /**
   * Returns whether low-latency audio is on when the user hasn't chosen. It's off on watches,
   * whose settings don't have the switch.
   */
  public static boolean lowLatencyAudioDefault(Context context) {
    return !context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_WATCH);
  }

  /** Engines that gave no audio when synthesizing to a file, which speak the usual way. */
  private final Set<String> enginesWithoutFileAudio = ConcurrentHashMap.newKeySet();

  /**
   * Engines that pass speech on to other engines by language: Auto TTS, Smart TTS and Easy Voice.
   * Asked for audio for Low-latency audio, Auto TTS and Smart TTS have the other engine play the
   * speech itself at the media volume, which the detection of engines that play their own audio
   * doesn't always catch; spoken to the usual way, they play it at the speech volume. Easy Voice
   * reported nothing about such speech and said it was not speaking, so the hang check left it
   * seconds after it was chosen. The hang check covers low-latency speech only.
   */
  private static final Set<String> LANGUAGE_SWITCHING_ENGINES =
      Set.of(
          "com.vnspeak.autotts",
          "com.vnspeak.ttsengine.autotts",
          "com.bechir.smarttts",
          "com.sachinbaria.easyvoice");

  /** Whether {@code engine} always speaks the usual way, without Low-latency audio. */
  @VisibleForTesting
  static boolean speaksWithoutLowLatency(@Nullable String engine) {
    return engine != null && LANGUAGE_SWITCHING_ENGINES.contains(engine);
  }

  /**
   * Utterances sent to the engine to synthesize for {@link LowLatencyAudio}, by ID, until the
   * engine finishes with them. The engine's callbacks for these go to their streams, and the streams
   * report the utterance's progress as it plays.
   */
  private final Map<String, LowLatencyAudio.SpeechStream> lowLatencyStreams =
      new ConcurrentHashMap<>();

  private static final int MAX_LOW_LATENCY_STREAMS = 100;

  /**
   * The utterance whose low-latency speech is held, mid-word, since a touch interrupted it, or null.
   * If the pause gesture follows, it stays held until speech resumes, and carries on from exactly
   * where it stopped. Otherwise it is dropped after {@link #HELD_SPEECH_TIMEOUT_MS}.
   */
  private volatile @Nullable String heldUtteranceId;

  /**
   * The player holding {@link #heldUtteranceId}'s speech. Kept, rather than got again, because the
   * player for speech changes with the speech volume setting.
   */
  private volatile @Nullable LowLatencyAudio heldPlayer;

  /** When speech was held, so that the pause is not counted as speaking time. */
  private volatile long heldSinceMs;

  /** How long held speech waits for the pause gesture, as long as saved speech waits for it. */
  private static final long HELD_SPEECH_TIMEOUT_MS = 800;

  private final Runnable dropHeldSpeech = this::dropHeldSpeech;

  /** How many utterances {@link #flattenedTexts} keeps, as a flushed one may never end. */
  private static final int MAX_FLATTENED_TEXTS = 32;

  /**
   * Utterances whose text spans, such as punctuation names, were written into their text for
   * engines that ignore spans, by ID, so that word positions are reported in the text as given.
   */
  private final Map<String, TtsSpanText> flattenedTexts =
      Collections.synchronizedMap(
          new LinkedHashMap<String, TtsSpanText>() {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, TtsSpanText> eldest) {
              return size() > MAX_FLATTENED_TEXTS;
            }
          });

  /**
   * How long speech waits after a phone call ends for the audio mode to leave the call. Until then,
   * Android still plays it on the call's output, such as a Bluetooth headset's call audio, which the
   * headset closes a moment later.
   */
  private static final long CALL_END_WAIT_MS = 3_000;

  /** How often the audio mode is checked while speech waits for it. */
  private static final long CALL_END_POLL_MS = 50;

  /** How long after a phone call was last seen that a call audio mode still belongs to it. */
  private static final long CALL_SEEN_MS = 10_000;

  /** When a phone call was last seen active, or 0. */
  private long phoneCallSeenAt;

  /**
   * Whether speech already waited out the call audio mode in place now, which stayed after the
   * call: some phones keep MODE_IN_CALL with no call. Speech doesn't wait for it again until the
   * mode changes or another call starts.
   */
  private boolean callModeOutlasted;

  /** Speech waiting for the audio mode to leave a phone call that ended, in order. */
  private final List<Runnable> afterCallSpeech = new ArrayList<>();

  /** When the first speech in {@link #afterCallSpeech} started waiting. */
  private long afterCallWaitSince;

  private final Runnable speakAfterCall = this::speakAfterCall;

  /** The text of recent utterances, by ID, to match a resumed utterance with its held speech. */
  private final Map<String, CharSequence> utteranceTexts = recentMap();

  /**
   * How far into its text a resumed utterance's held speech carried on, by utterance ID, for recent
   * utterances. Backtalk resumes with the rest of the text, so word positions in the held speech
   * are reported from there.
   */
  private final Map<String, Integer> resumeOffsets = recentMap();

  /** A map that keeps only the last few entries put in it, since only recent speech can resume. */
  private static <V> Map<String, V> recentMap() {
    return Collections.synchronizedMap(
        new java.util.LinkedHashMap<String, V>(16, 0.75f, false) {
          @Override
          protected boolean removeEldestEntry(Map.Entry<String, V> eldest) {
            return size() > 8;
          }
        });
  }

  /**
   * How long an engine with nothing else to do may say nothing at all about new speech before it
   * counts as hung, with low-latency audio on. A hung engine takes speech and never makes it, for
   * every app, until its process is restarted, so Backtalk moves to another engine rather than
   * going silent. This is shorter than {@link LowLatencyAudio#STALL_MS}, so a hung engine is not
   * taken for a low-latency failure. With the setting off, the engine plays its own speech, and
   * Backtalk leaves it be.
   */
  @VisibleForTesting static final long ENGINE_HANG_MS = 3000;

  /** How long an engine that says it is speaking, perhaps for another app, may say nothing. */
  private static final long ENGINE_BUSY_HANG_MS = 20_000;

  /**
   * How long the main thread waits for the engine to say whether it is speaking about stalled
   * speech, where an engine that doesn't answer counts as not speaking. The hang check doesn't
   * wait, and looks at the answer this long after asking: see {@link #probeRecheckMs}.
   */
  @VisibleForTesting static final long ENGINE_PROBE_WAIT_MS = 300;

  /**
   * Asks engines whether they are speaking. A call into an engine waits until the engine answers,
   * which an engine that is stuck never does, so the main thread doesn't make it. Each engine has
   * at most one unanswered question, and a thread stuck on one is not used for the others.
   */
  private static final ThreadPoolExecutor ENGINE_PROBE =
      new ThreadPoolExecutor(
          /* corePoolSize= */ 0,
          /* maximumPoolSize= */ 4,
          /* keepAliveTime= */ 10,
          TimeUnit.SECONDS,
          new SynchronousQueue<>(),
          runnable -> {
            Thread thread = new Thread(runnable, "TtsEngineProbe");
            thread.setDaemon(true);
            return thread;
          });

  /**
   * Looks up the speech parameters of languages for {@link #localeParams}. Each instance runs at
   * most one lookup for an engine at a time.
   */
  private static final ThreadPoolExecutor LOCALE_LOOKUP =
      new ThreadPoolExecutor(
          /* corePoolSize= */ 0,
          /* maximumPoolSize= */ 2,
          /* keepAliveTime= */ 10,
          TimeUnit.SECONDS,
          new SynchronousQueue<>(),
          runnable -> {
            Thread thread = new Thread(runnable, "TtsLocaleLookup");
            thread.setDaemon(true);
            return thread;
          });

  /** How long a lookup of languages waits for its connection to the engine. */
  private static final long LOCALE_CONNECT_TIMEOUT_MS = 10_000;

  /**
   * The speech parameters of each language text is marked with, sent with its utterances instead
   * of setting the language on the engine on the main thread.
   */
  private final LocaleSpeechParams localeParams;

  /**
   * Whether text marked with a language is spoken with a voice for it: whether its parameters are
   * known, as {@link #speak} finds them. Until they are, the engine speaks it in its own language.
   */
  private final LanguageSwitch.VoiceCheck voiceCheck = this::hasVoiceFor;

  private boolean hasVoiceFor(Locale locale) {
    @Nullable String engine = ttsEngine;
    return engine != null && localeParams.lookup(engine, locale) != null;
  }

  /**
   * How long speech plays the usual way after the audio mode changes, such as when a call starts or
   * ends. Engines can say nothing about the first speech after the mode changes for longer than
   * {@link #ENGINE_HANG_MS}.
   */
  private static final long AUDIO_MODE_SETTLE_MS = 10_000;

  /** The audio mode last seen. */
  private volatile int lastAudioMode;

  /** When the audio mode was last seen to change, or 0 if it hasn't changed. */
  private volatile long audioModeChangedAt;

  /** When speech went to an engine with nothing else to do, or 0 once the engine responded. */
  private volatile long engineQuietSince;

  /** The utterance that {@link #engineQuietSince} waits on. */
  private volatile @Nullable String engineQuietUtteranceId;

  /** Utterances the engine has taken but not yet reported finishing, stopping or failing. */
  private final Set<String> unfinishedUtterances = ConcurrentHashMap.newKeySet();

  /** Speech given to the engine since it last reported on any. */
  private final UnansweredSpeech unansweredSpeech = new UnansweredSpeech();

  /**
   * Speech given to the engine since it last reported on any: when the first of it was given, and
   * how many times speech flushed the queue since. Speech that flushes the queue starts its own
   * wait for the engine, unless the engine has reported on none of {@link
   * #FLUSHES_BEFORE_KEEPING_WAIT} flushes in a row, as when it hangs while the user keeps moving.
   * Even then, the engine counts as hung only once it has also said nothing for as long after the
   * last flush: an engine slow to abort the speech that a flush stops says nothing about the speech
   * after it until it has, which rapid flushes, as when typing fast, keep putting off.
   */
  @VisibleForTesting
  static final class UnansweredSpeech {
    static final int FLUSHES_BEFORE_KEEPING_WAIT = 3;

    private long firstAt;
    private int flushes;
    private long lastFlushAt;

    /**
     * Notes speech given to the engine at {@code now}, which flushes the queue or not. Returns when
     * the wait for the engine runs from after a flush: when the first unanswered speech was given,
     * after enough flushes with no report, else 0 for a new wait.
     */
    synchronized long onSpeech(long now, boolean flush) {
      if (firstAt == 0) {
        firstAt = now;
      }
      if (!flush) {
        return 0;
      }
      flushes++;
      lastFlushAt = now;
      return flushes >= FLUSHES_BEFORE_KEEPING_WAIT ? firstAt : 0;
    }

    /**
     * Returns how long after {@code now} the engine, quiet since {@code quietSince}, counts as
     * hung, or 0 if it does: {@code hangMs} after {@code quietSince}, and {@code hangMs} after the
     * last unanswered flush.
     */
    synchronized long msUntilHang(long now, long quietSince, long hangMs) {
      long wait = hangMs - (now - quietSince);
      if (lastFlushAt != 0) {
        wait = Math.max(wait, hangMs - (now - lastFlushAt));
      }
      return Math.max(0, wait);
    }

    /** Notes that the engine reported on speech, or that the wait for it ended. */
    synchronized void reset() {
      firstAt = 0;
      flushes = 0;
      lastFlushAt = 0;
    }
  }

  private final Runnable checkEngineHang = this::checkEngineHang;

  /** What each low-latency utterance said, to say it again the usual way if it gives no audio. */
  private final Map<String, LowLatencyRequest> lowLatencyRequests = new ConcurrentHashMap<>();

  /**
   * What a low-latency utterance said, and {@link #speechGeneration} when it was given to the
   * engine.
   */
  private record LowLatencyRequest(CharSequence text, Bundle bundle, long generation) {}

  /**
   * How many times SandFly's speech was replaced, by speech that flushes the queue, or stopped. An
   * utterance said again the usual way is dropped if this changed since it was given to the
   * engine, as newer speech took its place.
   */
  private final AtomicLong speechGeneration = new AtomicLong();

  /**
   * Low-latency utterances that the engine makes without playing, by ID. Nothing of them is heard
   * unless Backtalk plays the engine's audio, so one that gives none is said again the usual way.
   */
  private final Set<String> unplayedByEngine = ConcurrentHashMap.newKeySet();

  /**
   * Utterances made into a pipe at the pace of playback, by ID, until the engine's last callback for
   * them. Their speech ends when the engine closes the pipe: the engine can't finish writing a file
   * into a pipe, so it reports an error then.
   */
  private final Set<String> pacedUtterances = ConcurrentHashMap.newKeySet();

  /**
   * The longest text the engine makes without playing it. It makes speech faster than it plays,
   * all of which Backtalk keeps until it is played, so longer text is played by the engine at no
   * volume, which keeps it to the pace of playback.
   */
  private static final int MAX_UNPLAYED_CHARS = 300;

  /**
   * The highest rate, as sent to the engine, at which Google's engine uses its newer voice model,
   * at the normal pitch only. Above it, and at any other pitch, it uses an older one.
   */
  private static final int GOOGLE_NEWER_MODEL_MAX_RATE = 200;

  /** The rate, as sent to the engine, that Google's engine speaks no faster than. */
  static final int GOOGLE_MAX_RATE = 400;

  /** How far ahead of playback the engine makes paced speech. */
  private static final long PACED_AHEAD_MS = 2_000;

  /** How often paced speech checks whether to take more from the engine. */
  private static final long PACE_CHECK_MS = 50;

  private static final int PACED_READ_BYTES = 16_384;

  /** More paced utterances than this waiting for their engine's last callback is never expected. */
  private static final int MAX_PACED_UTTERANCES = 64;

  /** Reads paced speech from the engine, a thread for each utterance being made. */
  private static final ExecutorService PACING_EXECUTOR =
      Executors.newCachedThreadPool(
          runnable -> {
            Thread thread = new Thread(runnable, "SandFlyPacedSpeech");
            thread.setDaemon(true);
            return thread;
          });

  /** Where the engine writes speech that it makes without playing. */
  private static final File DISCARDED_AUDIO = new File("/dev/null");

  /**
   * {@link #DISCARDED_AUDIO} opened for writing, kept open for all speech made without playing, as
   * giving the engine the file opens and checks it each time. Null until needed, or if it can't be
   * opened. Closed on shutdown. Main thread only.
   */
  private @Nullable ParcelFileDescriptor discardedAudioDescriptor;

  /**
   * Low-latency utterances being said again the usual way, by ID. The engine can still report on
   * the silent first try, which must not reach Backtalk as the utterance's progress, or Backtalk
   * would take it as done before it is heard. So the second try has its own ID, {@link
   * #RESPOKEN_ID_PREFIX} and the utterance's, and reports on the first try are dropped.
   */
  private final Set<String> respokenUtterances = ConcurrentHashMap.newKeySet();

  private static final String RESPOKEN_ID_PREFIX = "respoken:";

  /**
   * Low-latency utterances that got no audio in time after the engine started them, waiting for
   * the engine to finish them, by ID. An engine that passes speech on to other engines plays it
   * itself and gives no audio, so such speech was heard and is said again only if the engine gives
   * audio after all, fails, or stops making speech.
   */
  private final Set<String> stalledInEngine = ConcurrentHashMap.newKeySet();

  /** How the engine ended stalled utterances before they were put in {@link #stalledInEngine}. */
  private final Map<String, Pair<StalledEnd, LowLatencyAudio.SpeechStream>> stalledEnds =
      new ConcurrentHashMap<>();

  private enum StalledEnd {
    DONE,
    STOPPED,
    FAILED
  }

  /** How often an engine with a stalled utterance is checked for still making speech. */
  private static final long STALLED_CHECK_MS = LowLatencyAudio.STALL_MS;

  /**
   * The equalizer for speech that the engine plays, or null before it is needed or if Android has
   * none.
   */
  private @Nullable SessionEqualizer sessionEqualizer;

  /** Whether Android could not make {@link #sessionEqualizer}. */
  private boolean sessionEqualizerFailed;

  /**
   * Finds the output speech plays on, for the voice effects of each output. Made last in the
   * constructor, so that its thread and callbacks aren't left running if an earlier step fails.
   */
  private final SpeechOutput.Watcher speechOutput;

  /** Whether any voice has separate effects for an output, so that speech checks the output. */
  private volatile boolean outputEffectsUsed;
  public static final String PREF_SWITCH_LANGUAGES_KEY = "pref_switch_languages";
  public static final String PREF_SWITCH_DIALECTS_KEY = "pref_switch_dialects";
  private static final boolean SWITCH_LANGUAGES_DEFAULT = true;
  private static final boolean SWITCH_DIALECTS_DEFAULT = true;
  private @Nullable String preferredTtsEngine;

  private final OnSharedPreferenceChangeListener preferenceChangeListener =
      (sharedPrefs, key) -> {
        if (EmojiVoice.isKey(key)) {
          // Also a voice profile key, handled below too.
          this.emojiVoice.read(sharedPrefs);
        }
        if (NumberSpeech.isVoiceKey(key)) {
          readNumberVoice(sharedPrefs);
        }
        if (LanguageVoices.isKey(key) || SpeechEqualizer.isKey(key)) {
          readLanguageVoices(sharedPrefs);
        }
        if (BeforeUnlockSpeech.PREF_ENGINE.equals(key)) {
          if (BeforeUnlockSpeech.isBeforeFirstUnlock(FailoverTextToSpeech.this.context)) {
            updateDefaultEngine();
          }
        } else if (PREF_TTS_ENGINE_KEY.equals(key)) {
          preferredTtsEngine = readPreferredEngine(sharedPrefs);
          switchingForSettingsProfile = settingsProfileWriting.getAsBoolean();
          try {
            updateDefaultEngine();
          } finally {
            switchingForSettingsProfile = false;
          }
          updateWarmEngines();
        } else if (PREF_USE_ACCESSIBILITY_STREAM_KEY.equals(key)
            || PREF_SPEECH_STREAM_KEY.equals(key)
            || PREF_ROUTE_FORCED_KEY.equals(key)) {
          applyAudioAttributes();
          outputRouteChanged();
        } else if (CapturePolicy.PREF_KEEP_OFF_CASTS.equals(key)) {
          CapturePolicy.applyToProcess(FailoverTextToSpeech.this.context, sharedPrefs);
          applyAudioAttributes();
          LowLatencyAudio.followMediaAll();
        } else if (PREF_SPEAK_IN_PHRASES_KEY.equals(key)) {
          speakInPhrases = sharedPrefs.getBoolean(key, SPEAK_IN_PHRASES_DEFAULT);
        } else if (PREF_LOW_LATENCY_AUDIO_KEY.equals(key)) {
          boolean wasOn = lowLatencyAudio;
          lowLatencyAudio =
              sharedPrefs.getBoolean(
                  key, lowLatencyAudioDefault(FailoverTextToSpeech.this.context));
          if (wasOn && !lowLatencyAudio) {
            turnOffLowLatencyAudio();
          } else if (!wasOn && lowLatencyAudio) {
            // Turned on again: engines that failed it before get another chance.
            enginesWithoutFileAudio.clear();
          }
        } else if (PREF_GOOGLE_NEWER_VOICE_MODEL_KEY.equals(key)) {
          preferNewerGoogleVoiceModel = sharedPrefs.getBoolean(key, false);
        } else if (SpeechRateBoost.PREF_KEY.equals(key)) {
          rateBoost = SpeechRateBoost.activeBoost(sharedPrefs);
        } else if (PREF_SWITCH_LANGUAGES_KEY.equals(key)
            || PREF_SWITCH_DIALECTS_KEY.equals(key)) {
          readLanguageSwitches(sharedPrefs);
        } else if (SpeechEqualizer.isKey(key)) {
          // Before profile settings, as each profile's equalizer is one of them.
          outputEffectsUsed = SpeechEqualizer.hasSeparateEffects(sharedPrefs);
          readEqualizer(sharedPrefs);
        } else if (VoiceProfiles.isProfileKey(key) || VoiceProfiles.isDefaultVoiceKey(key)) {
          readVoiceProfile(sharedPrefs);
          updateWarmEngines();
          outputEffectsUsed = SpeechEqualizer.hasSeparateEffects(sharedPrefs);
          readEqualizer(sharedPrefs);
        } else if (PREF_KEEP_PREVIOUS_ENGINE_KEY.equals(key)) {
          keepPreviousEngine = sharedPrefs.getBoolean(key, false);
          updateWarmEngines();
        }
      };

  /**
   * Says emoji with the voice profile chosen for them. Set in the constructor; not final, as the
   * preference listener above, a lambda, reads it.
   */
  private EmojiVoice emojiVoice;

  /**
   * Says numbers with the voice profile chosen for them. Set in the constructor; not final, as the
   * preference listener above, a lambda, reads it.
   */
  private ProfileVoice numberVoice;

  /** Reads the voice profile chosen as the number voice. */
  private void readNumberVoice(SharedPreferences prefs) {
    @Nullable VoiceProfile profile = NumberSpeech.readProfile(prefs);
    numberVoice.setProfile(
        profile, profile == null ? null : EmojiVoice.profileEqualizer(prefs, profile.id()));
  }

  /** The voices of languages said with a voice profile of their own, by the profile's ID. */
  private final Map<String, ProfileVoice> languageVoices = new HashMap<>();

  /** Hands over the reports of the emoji, number and language voices as the main engine's are. */
  private final ProfileVoice.Listener profileVoiceListener =
      new ProfileVoice.Listener() {
        @Override
        public void onStart(String utteranceId) {
          mHandler.onUtteranceStarted(utteranceId);
        }

        @Override
        public void onDone(String utteranceId, boolean success) {
          mHandler.onUtteranceCompleted(utteranceId, success);
        }
      };

  /**
   * Reads the languages and their voice profiles, and connects the engine of each profile, so that
   * switching to it doesn't wait for the engine to start.
   */
  private void readLanguageVoices(SharedPreferences prefs) {
    LanguageVoices.read(prefs);
    Set<String> used = new HashSet<>();
    for (VoiceProfile profile : LanguageVoices.profiles()) {
      used.add(profile.id());
      ProfileVoice voice = languageVoices.get(profile.id());
      if (voice == null) {
        voice = new ProfileVoice(context, mHandler, profileVoiceListener, "LanguageVoice");
        languageVoices.put(profile.id(), voice);
      }
      voice.setProfile(profile, EmojiVoice.profileEqualizer(prefs, profile.id()));
      voice.keepConnected();
    }
    languageVoices
        .entrySet()
        .removeIf(
            entry -> {
              if (used.contains(entry.getKey())) {
                return false;
              }
              entry.getValue().shutdown();
              return true;
            });
  }

  /** Stops what the language voices are saying, or waiting to say. */
  private void stopLanguageVoices() {
    for (ProfileVoice voice : languageVoices.values()) {
      voice.stop();
    }
  }

  /**
   * Returns the language voice to say a fragment with {@code params} with, or null for the main
   * engine. The language voice's parameters are removed from {@code params} if it isn't used.
   */
  private @Nullable ProfileVoice languageVoiceFor(Map<String, String> params) {
    @Nullable String id = params.get(LanguageVoices.SPEECH_PARAM_PROFILE);
    if (id == null) {
      return null;
    }
    @Nullable ProfileVoice voice = languageVoices.get(id);
    if (voice != null && voice.isInUse()) {
      return voice;
    }
    removeLanguageVoice(params);
    return null;
  }

  /** Removes the voice profile of a language, and its rate and pitch, from {@code params}. */
  private static void removeLanguageVoice(Map<String, String> params) {
    params.remove(LanguageVoices.SPEECH_PARAM_PROFILE);
    params.remove(LanguageVoices.SPEECH_PARAM_RATE);
    params.remove(LanguageVoices.SPEECH_PARAM_PITCH);
  }

  /** The number of time the current TTS has failed consecutively. */
  private int ttsFailures;

  /** The package name of the preferred TTS engine. */
  private String defaultTtsEngine;

  /** The package name of the system TTS engine. */
  private String systemTtsEngine;

  /** A temporary TTS used for switching engines. */
  private @Nullable TextToSpeech tempTts;

  /** The engine loading into the temporary TTS. */
  private @Nullable String tempTtsEngine;

  private int tempTtsGeneration;

  /** Whether engines started now are for a change of voice profile. */
  private boolean switchingForVoiceProfile;

  /** Whether the engine loading into the temporary TTS is for a change of voice profile. */
  private boolean tempTtsForVoiceProfile;

  /** Whether the engine in use was started for a change of voice profile. */
  private boolean engineForVoiceProfile;

  /** Whether engines started now are for settings written by a settings profile. */
  private boolean switchingForSettingsProfile;

  /** Whether the engine loading into the temporary TTS is for a settings profile. */
  private boolean tempTtsForSettingsProfile;

  /** Whether the engine in use was started for settings written by a settings profile. */
  private boolean engineForSettingsProfile;

  /** Whether the engine in use was restarted, as after a failed request, rather than changed. */
  private boolean engineRestarted;

  /** Whether the settings being written now are a settings profile's. */
  private static volatile BooleanSupplier settingsProfileWriting = () -> false;

  /** How long speech waits for an engine that a change of voice profile starts. */
  private static final long MAX_VOICE_PROFILE_ENGINE_WAIT_MS = 3000;

  /** When speech stops waiting for the engine that a change of voice profile starts. */
  private long voiceProfileEngineWaitEnd;

  /**
   * Engines other than the one in use kept started, so that changing to them doesn't wait for them
   * to start and load their voices: those of the voice profiles with {@link
   * VoiceProfiles#KEEP_STARTED} on, and the engine of the voice profile used before the one in use
   * while the screen is on and {@link #PREF_KEEP_PREVIOUS_ENGINE_KEY} is on. Each engine kept
   * started is a process of its own, and some keep audio output open.
   */
  private final Map<String, TextToSpeech> warmEngines = new HashMap<>();

  /** Whether {@link #PREF_KEEP_PREVIOUS_ENGINE_KEY} is on. */
  private boolean keepPreviousEngine;

  /** The engine used before the one in use, or null. */
  private @Nullable String previousEngine;

  /** Whether the screen is on. Engines are only kept started while it is. */
  private boolean screenOn = true;

  private final BroadcastReceiver screenReceiver =
      new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
          screenOn = Intent.ACTION_SCREEN_ON.equals(intent.getAction());
          updateWarmEngines();
        }
      };

  /** The engines in {@link #warmEngines} that have started. */
  private final Set<String> warmEnginesReady = new HashSet<>();

  /** The voices of the engines in {@link #warmEngines}, listed when they started. */
  private final Map<String, Set<Voice>> warmEngineVoices = new HashMap<>();

  /** The rate adjustment specified in {@link Settings}. */
  private float defaultRate;

  /** The pitch adjustment specified in {@link Settings}. */
  private float defaultPitch;

  private final List<FailoverTtsListener> listeners = new ArrayList<>();

  /** Wake lock for keeping the device unlocked while reading */
  private WakeLock wakeLock;

  private final AudioManager audioManager;
  private final TelephonyManager telephonyManager;

  private boolean shouldHandleTtsCallbackInHandlerThread = true;

  /**
   * A buffer of N most recent utterance ids, used to ensure that a recent utterance's completion
   * handler does not unlock a WakeLock used by the currently speaking utterance.
   */
  private final Deque<String> recentUtteranceIds =
      new ConcurrentLinkedDeque<>(); // may contain nulls

  /** How many times speech was given to {@link #tts}, including empty speech that flushes it. */
  private final AtomicLong engineRequests = new AtomicLong();

  /** {@link #engineRequests} when {@link #tts} was last stopped, or -1. */
  private volatile long engineRequestsAtStop = -1;

  private final @Nullable SpeechCacheManager speechCacheManager;

  public FailoverTextToSpeech(Context context) {
    this(context, /* enableSpeechCache= */ false);
  }

  /**
   * Constructs a {@link FailoverTextToSpeech} instance.
   *
   * @param context the context to use
   * @param enableSpeechCache whether to enable local speech cache
   */
  public FailoverTextToSpeech(Context context, boolean enableSpeechCache) {
    this.context = context;
    localeParams =
        new LocaleSpeechParams(
            this::connectForLocales,
            LOCALE_LOOKUP,
            SystemClock::uptimeMillis,
            SavedLocaleSpeechParams.of(context),
            this::likelyLocales);
    ContextCompat.registerReceiver(
        context, mediaStateMonitor, mediaStateMonitor.getFilter(), RECEIVER_EXPORTED);
    if (enableSpeechCache) {
      HandlerThread handlerThread =
          new HandlerThread("SpeechCacheManager", Process.THREAD_PRIORITY_AUDIO);
      handlerThread.start();
      Looper looper = handlerThread.getLooper();
      speechCacheManager = new SpeechCacheManager(context, looper);
    } else {
      speechCacheManager = null;
    }

    final Uri defaultSynth = Secure.getUriFor(Secure.TTS_DEFAULT_SYNTH);
    final Uri defaultPitch = Secure.getUriFor(Secure.TTS_DEFAULT_PITCH);
    final Uri defaultRate = Secure.getUriFor(Secure.TTS_DEFAULT_RATE);

    resolver = context.getContentResolver();
    resolver.registerContentObserver(defaultSynth, false, mSynthObserver);
    resolver.registerContentObserver(defaultPitch, false, mPitchObserver);
    resolver.registerContentObserver(defaultRate, false, mRateObserver);

    registerGoogleTtsFixCallbacks();

    updateDefaultPitch();
    updateDefaultRate();

    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    emojiVoice = new EmojiVoice(context, mHandler, profileVoiceListener);
    emojiVoice.read(prefs);
    numberVoice = new ProfileVoice(context, mHandler, profileVoiceListener, "NumberVoice");
    readNumberVoice(prefs);
    readLanguageVoices(prefs);
    preferredTtsEngine = readPreferredEngine(prefs);
    speakInPhrases = prefs.getBoolean(PREF_SPEAK_IN_PHRASES_KEY, SPEAK_IN_PHRASES_DEFAULT);
    lowLatencyAudio = prefs.getBoolean(PREF_LOW_LATENCY_AUDIO_KEY, lowLatencyAudioDefault(context));
    preferNewerGoogleVoiceModel = prefs.getBoolean(PREF_GOOGLE_NEWER_VOICE_MODEL_KEY, false);
    readLanguageSwitches(prefs);
    LanguageSwitch.setVoiceCheck(voiceCheck);
    keepPreviousEngine = prefs.getBoolean(PREF_KEEP_PREVIOUS_ENGINE_KEY, false);
    VoiceProfiles.setActive(VoiceProfiles.readActive(prefs));
    VoiceProfiles.setDefaultVoice(VoiceProfiles.readDefaultVoice(prefs));
    readProfileGoogleModel(prefs);
    rateBoost = SpeechRateBoost.activeBoost(prefs);
    readEqualizer(prefs);
    outputEffectsUsed = SpeechEqualizer.hasSeparateEffects(prefs);
    prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener);
    CapturePolicy.applyToProcess(context, prefs);
    PowerManager power = context.getSystemService(PowerManager.class);
    screenOn = power == null || power.isInteractive();
    IntentFilter screenFilter = new IntentFilter(Intent.ACTION_SCREEN_ON);
    screenFilter.addAction(Intent.ACTION_SCREEN_OFF);
    ContextCompat.registerReceiver(context, screenReceiver, screenFilter, RECEIVER_NOT_EXPORTED);

    // Updating the default engine reloads the list of installed engines and
    // the system engine. This also loads the default engine.
    updateDefaultEngine();

    // connect to system services
    initWakeLock(context);
    audioManager = (AudioManager) this.context.getSystemService(Context.AUDIO_SERVICE);
    lastAudioMode = AudioModes.current(audioManager);
    telephonyManager = (TelephonyManager) this.context.getSystemService(Context.TELEPHONY_SERVICE);
    speechOutput =
        new SpeechOutput.Watcher(
            context,
            () -> speechUsage(context),
            () -> outputEffectsUsed,
            mHandler,
            this::readOutputEffects);
  }

  @VisibleForTesting(otherwise = VisibleForTesting.NONE)
  protected @Nullable Looper getSpeechCacheManagerLooper() {
    return speechCacheManager == null ? null : speechCacheManager.getLooper();
  }

  /** Separate function for overriding in unit tests, because WakeLock cannot be mocked. */
  protected void initWakeLock(Context context) {
    wakeLock =
        ((PowerManager) context.getSystemService(Context.POWER_SERVICE))
            .newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK | PowerManager.ON_AFTER_RELEASE, TAG);
  }

  /**
   * Adds a new listener for changes in speaking state.
   *
   * @param listener The listener to add.
   */
  public void addListener(FailoverTtsListener listener) {
    listeners.add(listener);
  }

  /**
   * Removes the given listener.
   *
   * @param listener The listener to remove.
   */
  public void removeListener(FailoverTtsListener listener) {
    listeners.remove(listener);
  }

  /**
   * Whether the text-to-speech engine is ready to speak.
   *
   * @return {@code true} if calling {@link #speak} is expected to succeed.
   */
  public boolean isReady() {
    return (tts != null);
  }

  /**
   * Returns the label for the current text-to-speech engine.
   *
   * @return The localized name of the current engine.
   */
  public @Nullable CharSequence getEngineLabel() {
    return TextToSpeechUtils.getLabelForEngine(context, ttsEngine);
  }

  public static List<String> getInstalledTtsEngines(PackageManager pm) {
    List<String> engines = new ArrayList<>();
    TextToSpeechUtils.reloadInstalledTtsEngines(pm, engines);
    return engines;
  }

  /** Returns the installed engines that can run before the user first unlocks the device. */
  public static List<String> getDirectBootAwareTtsEngines(PackageManager pm) {
    return TextToSpeechUtils.getDirectBootAwareTtsEngines(pm);
  }

  /**
   * Returns the package name of the system's default speech engine, which a voice profile without
   * an engine of its own uses, or null if none is set.
   */
  public static @Nullable String getSystemDefaultEngine(Context context) {
    return TextToSpeechUtils.defaultEngine(context);
  }

  /**
   * Returns the engine SandFly default speaks with: the one chosen if it is installed, else the
   * system's default engine, or null if none is set.
   */
  public static @Nullable String getDefaultVoiceEngine(Context context) {
    String preferred = readPreferredEngine(SharedPreferencesUtils.getSharedPreferences(context));
    if (preferred != null
        && getInstalledTtsEngines(context.getPackageManager()).contains(preferred)) {
      return preferred;
    }
    return getSystemDefaultEngine(context);
  }

  /**
   * Whether {@code engine}, or the system's default engine when it is empty, is Google's speech
   * engine, the only one {@link #PREF_GOOGLE_NEWER_VOICE_MODEL_KEY} applies to.
   */
  public static boolean isGoogleEngine(Context context, @Nullable String engine) {
    String resolved = TextUtils.isEmpty(engine) ? getSystemDefaultEngine(context) : engine;
    return PACKAGE_GOOGLE_TTS.equals(resolved);
  }

  public static String getEngineDisplayName(Context context, String enginePackage) {
    CharSequence label = TextToSpeechUtils.getLabelForEngine(context, enginePackage);
    return (label == null) ? enginePackage : label.toString();
  }

  public static boolean shouldUseAccessibilityStream(Context context) {
    return STREAM_VALUE_ACCESSIBILITY.equals(speechStream(context));
  }

  /** The volume the user chose for speech and sounds, one of {@link #STREAM_VALUES}. */
  public static String chosenSpeechStream(SharedPreferences prefs) {
    String chosen = prefs.getString(PREF_SPEECH_STREAM_KEY, null);
    if (chosen != null && STREAM_VALUES.contains(chosen)) {
      return chosen;
    }
    return prefs.getBoolean(PREF_USE_ACCESSIBILITY_STREAM_KEY, USE_ACCESSIBILITY_STREAM_DEFAULT)
        ? STREAM_VALUE_ACCESSIBILITY
        : STREAM_VALUE_MEDIA;
  }

  /** The volume speech and sounds use now, one of {@link #STREAM_VALUES}. */
  public static String speechStream(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    // Only accessibility audio follows a device that Backtalk routes to. While it routes nowhere,
    // as with the phone speaker chosen and nothing else connected, the user's choice stands.
    if (prefs.getBoolean(PREF_ROUTE_FORCED_KEY, false)) {
      return STREAM_VALUE_ACCESSIBILITY;
    }
    return chosenSpeechStream(prefs);
  }

  /**
   * The audio usage of speech and sounds. The ring volume plays like a ringtone, and the call
   * volume like a call, on the earpiece when no headset is connected.
   */
  public static int speechUsage(Context context) {
    return usageForStream(speechStream(context));
  }

  /** The audio usage of a volume, one of {@link #STREAM_VALUES}; accessibility for any other. */
  public static int usageForStream(@Nullable String stream) {
    if (stream == null) {
      return AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY;
    }
    return switch (stream) {
      case STREAM_VALUE_MEDIA -> AudioAttributes.USAGE_MEDIA;
      case STREAM_VALUE_RING -> AudioAttributes.USAGE_NOTIFICATION_RINGTONE;
      case STREAM_VALUE_CALL -> AudioAttributes.USAGE_VOICE_COMMUNICATION;
      default -> AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY;
    };
  }

  public static int getSpeechAudioStream(Context context) {
    return audioStreamOf(speechStream(context));
  }

  /** The audio stream of a volume, one of {@link #STREAM_VALUES}; accessibility for any other. */
  public static int audioStreamOf(@Nullable String stream) {
    if (stream == null) {
      return AudioManager.STREAM_ACCESSIBILITY;
    }
    return switch (stream) {
      case STREAM_VALUE_MEDIA -> AudioManager.STREAM_MUSIC;
      case STREAM_VALUE_RING -> AudioManager.STREAM_RING;
      case STREAM_VALUE_CALL -> AudioManager.STREAM_VOICE_CALL;
      default -> AudioManager.STREAM_ACCESSIBILITY;
    };
  }

  /**
   * The volume the caller of a call is said at, the accessibility, media or ring one, or null for
   * the speech volume. The call volume is left out: it plays on the earpiece when no headset is
   * connected. During a call, the caller is said at the speech volume.
   */
  public static @Nullable String callerStream(Context context) {
    String chosen =
        SharedPreferencesUtils.getSharedPreferences(context)
            .getString(PREF_CALLER_STREAM_KEY, null);
    if (chosen == null) {
      return null;
    }
    AudioManager audioManager = context.getSystemService(AudioManager.class);
    int mode = audioManager == null ? AudioManager.MODE_NORMAL : AudioModes.current(audioManager);
    return callerStreamFor(chosen, mode);
  }

  /**
   * The volume the caller is said at with Caller audio channel set to {@code chosen} in audio mode
   * {@code audioMode}, or null for the speech volume: only while no call has the audio mode, as
   * while the call rings.
   */
  @VisibleForTesting
  static @Nullable String callerStreamFor(@Nullable String chosen, int audioMode) {
    if (chosen == null || !STREAM_VALUES.contains(chosen) || STREAM_VALUE_CALL.equals(chosen)) {
      return null;
    }
    return audioMode == AudioManager.MODE_NORMAL || audioMode == AudioManager.MODE_RINGTONE
        ? chosen
        : null;
  }

  /** The audio usage a text is said with, if it has one of its own. */
  private static @Nullable Integer usageOf(@Nullable Bundle bundle) {
    return parseUsage(bundle == null ? null : bundle.getString(SPEECH_PARAM_USAGE));
  }

  /** The audio usage a text is said with, if it has one of its own, from the speech params. */
  @VisibleForTesting
  static @Nullable Integer usageOf(@Nullable Map<String, String> params) {
    return parseUsage(params == null ? null : params.get(SPEECH_PARAM_USAGE));
  }

  private static @Nullable Integer parseUsage(@Nullable String usage) {
    if (usage == null) {
      return null;
    }
    try {
      return Integer.valueOf(usage);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /**
   * Speaks with the engine, at the volume of the text if it has one of its own. The engine reads
   * the audio attributes when it is asked to speak, so they are set for this text and back to
   * those of SandFly's speech after it.
   */
  private int engineSpeak(
      CharSequence text, int queueMode, Bundle bundle, @Nullable String utteranceId) {
    engineRequests.incrementAndGet();
    @Nullable Integer usage = usageOf(bundle);
    if (usage == null) {
      return tts.speak(text, queueMode, bundle, utteranceId);
    }
    tts.setAudioAttributes(attributesFor(usage));
    try {
      return tts.speak(text, queueMode, bundle, utteranceId);
    } finally {
      applyAudioAttributes();
    }
  }

  /**
   * Queues no audio in place of line breaks or spaces on their own, which some engines name, such as
   * "line feed". The engine's queue still reports the utterance's start and end, as it would for
   * the text, so speech pauses there as long as before.
   */
  private int engineSilence(int queueMode, Bundle bundle, String utteranceId) {
    engineRequests.incrementAndGet();
    @Nullable Integer usage = usageOf(bundle);
    if (usage == null) {
      return tts.playSilentUtterance(0, queueMode, utteranceId);
    }
    tts.setAudioAttributes(attributesFor(usage));
    try {
      return tts.playSilentUtterance(0, queueMode, utteranceId);
    } finally {
      applyAudioAttributes();
    }
  }

  public static @Nullable String getSelectedEngine(Context context) {
    String preferred = readPreferredEngine(SharedPreferencesUtils.getSharedPreferences(context));
    return (preferred != null)
        ? preferred
        : Secure.getString(context.getContentResolver(), Secure.TTS_DEFAULT_SYNTH);
  }

  private static @Nullable String readPreferredEngine(SharedPreferences prefs) {
    String engine = prefs.getString(PREF_TTS_ENGINE_KEY, "");
    return TextUtils.isEmpty(engine) ? null : engine;
  }

  /**
   * Returns the {@link TextToSpeech} instance that is currently being used as the engine.
   *
   * @return The engine instance.
   */
  @SuppressWarnings("UnusedDeclaration") // Used by analytics
  public TextToSpeech getEngineInstance() {
    return tts;
  }

  /**
   * Sets whether to handle TTS callback in handler thread. If {@code false}, the callback will be
   * handled in binder thread.
   */
  public void setHandleTtsCallbackInHandlerThread(boolean shouldHandleTtsCallbackInHandlerThread) {
    this.shouldHandleTtsCallbackInHandlerThread = shouldHandleTtsCallbackInHandlerThread;
  }

  /**
   * Speak the specified text.
   *
   * @param text The text to speak.
   * @param locale Language of the text.
   * @param pitch The pitch adjustment, in the range [0 ... 1].
   * @param rate The rate adjustment, in the range [0 ... 1].
   * @param params The parameters to pass to the text-to-speech engine.
   * @param customFlags to adapt information such as performance features.
   * @param flushGlobalTtsQueue Whether to flush the global TTS queue.
   * @param eventId {@link EventTypeId}
   */
  public void speak(
      CharSequence text,
      @Nullable Locale locale,
      float pitch,
      float rate,
      Map<String, String> params,
      Map<String, Integer> customFlags,
      int stream,
      float volume,
      boolean preventDeviceSleep,
      boolean flushGlobalTtsQueue,
      EventId eventId) {
    if (!TextUtils.isEmpty(text) && (!afterCallSpeech.isEmpty() || callAudioEnding())) {
      if (afterCallSpeech.isEmpty()) {
        afterCallWaitSince = SystemClock.uptimeMillis();
        mHandler.postDelayed(speakAfterCall, CALL_END_POLL_MS);
      }
      LogUtils.d(
          TAG,
          "Speech %s waits for the ended call's audio",
          params.get(Engine.KEY_PARAM_UTTERANCE_ID));
      // Copies: the speech controller fills the same maps again for each later utterance, which
      // would be spoken under this one's ID otherwise.
      Map<String, String> paramsCopy = new HashMap<>(params);
      Map<String, Integer> flagsCopy = customFlags == null ? null : new HashMap<>(customFlags);
      afterCallSpeech.add(
          () ->
              speakNow(
                  text,
                  locale,
                  pitch,
                  rate,
                  paramsCopy,
                  flagsCopy,
                  stream,
                  volume,
                  preventDeviceSleep,
                  flushGlobalTtsQueue,
                  eventId));
      return;
    }
    speakNow(
        text,
        locale,
        pitch,
        rate,
        params,
        customFlags,
        stream,
        volume,
        preventDeviceSleep,
        flushGlobalTtsQueue,
        eventId);
  }

  private void speakNow(
      CharSequence text,
      @Nullable Locale locale,
      float pitch,
      float rate,
      Map<String, String> params,
      Map<String, Integer> customFlags,
      int stream,
      float volume,
      boolean preventDeviceSleep,
      boolean flushGlobalTtsQueue,
      EventId eventId) {
    String utteranceId = params.get(Engine.KEY_PARAM_UTTERANCE_ID);
    addRecentUtteranceId(utteranceId);

    // Handle empty text immediately.
    if (TextUtils.isEmpty(text)) {
      mHandler.onUtteranceCompleted(params.get(Engine.KEY_PARAM_UTTERANCE_ID), /* success= */ true);
      return;
    }
    // For every voice, the emoji and language voices too. Audio output's routing first, which the
    // output check reads.
    OwnAudio.noteAudio();
    speechOutput.speechStarted();
    BluetoothKeepAwake.noteAudio();

    // Line breaks and spaces on their own, such as a blank line between paragraphs, are silence
    // from the main engine.
    boolean blank = LineBreaks.isBlank(text);
    boolean emoji =
        utteranceId != null && !blank && params.containsKey(EmojiSpeech.SPEECH_PARAM_EMOJI);
    if (emoji && emojiVoice.isInUse()) {
      speakEmoji(
          text,
          locale,
          pitch,
          rate,
          params,
          customFlags,
          stream,
          volume,
          preventDeviceSleep,
          flushGlobalTtsQueue,
          eventId);
      return;
    }
    boolean number =
        utteranceId != null && !blank && params.containsKey(NumberSpeech.SPEECH_PARAM_NUMBER);
    if (number && numberVoice.isInUse()) {
      speakNumber(
          text,
          locale,
          pitch,
          rate,
          params,
          customFlags,
          stream,
          volume,
          preventDeviceSleep,
          flushGlobalTtsQueue,
          eventId);
      return;
    }
    if ((emoji && emojiVoice.isMainVoice()) || (number && numberVoice.isActiveVoice())) {
      // The emoji or number voice is the voice in use: the main engine says the emoji or number
      // in its own language, not the voice of the language of the text around them.
      removeLanguageVoice(params);
      locale = null;
    }
    @Nullable ProfileVoice languageVoice =
        utteranceId == null || blank ? null : languageVoiceFor(params);
    if (languageVoice != null) {
      speakWithLanguageVoice(
          languageVoice,
          text,
          locale,
          pitch,
          rate,
          params,
          customFlags,
          stream,
          volume,
          preventDeviceSleep,
          flushGlobalTtsQueue,
          eventId);
      return;
    }
    if (flushGlobalTtsQueue) {
      // New speech replaces what the emoji, number and language voices are saying.
      emojiVoice.stop();
      numberVoice.stop();
      stopLanguageVoices();
    }
    text = withSpanTextWritten(utteranceId, SpeechControllerImpl.forEngine(text, ttsEngine));

    int result;

    volume *= calculateVolumeAdjustment();

    if (preventDeviceSleep) {
      preventDeviceSleep();
    }

    Exception failureException = null;
    try {
      result =
          trySpeak(
              text,
              locale,
              pitch,
              rate,
              params,
              customFlags,
              stream,
              volume,
              flushGlobalTtsQueue,
              eventId);
    } catch (Exception e) {
      failureException = e;
      result = TextToSpeech.ERROR;
      allowDeviceSleep();
    }

    if (result == TextToSpeech.ERROR) {
      attemptTtsFailover(ttsEngine);
    }

    if ((result != TextToSpeech.SUCCESS) && params.containsKey(Engine.KEY_PARAM_UTTERANCE_ID)) {
      if (failureException != null) {
        LogUtils.w(TAG, "Failed to speak %s due to an exception", text);
        failureException.printStackTrace();
      } else {
        LogUtils.w(TAG, "Failed to speak %s", text);
      }

      mHandler.onUtteranceCompleted(params.get(Engine.KEY_PARAM_UTTERANCE_ID), /* success= */ true);
    }
  }

  /**
   * Returns {@code text} with its {@link android.text.style.TtsSpan} texts, such as punctuation
   * names, written in as words. Engines other than Google's and Samsung's read only the plain text,
   * so they would say the punctuation mark itself, or nothing. Held speech carried on with the rest
   * of its text reports positions from the start of the rest, so the rest's own positions map them.
   */
  private CharSequence withSpanTextWritten(@Nullable String utteranceId, CharSequence text) {
    @Nullable TtsSpanText flattened = TtsSpanText.flatten(text);
    CharSequence said = flattened == null ? text : flattened.getText();
    if (utteranceId != null) {
      if (flattened == null) {
        flattenedTexts.remove(utteranceId);
      } else {
        flattenedTexts.put(utteranceId, flattened);
      }
    }
    return said;
  }

  /**
   * Says an emoji fragment with the emoji voice. The main engine's speech is flushed first if the
   * fragment would flush it. If the emoji voice can't say it, the main engine does, with the same
   * arguments.
   */
  private void speakEmoji(
      CharSequence text,
      @Nullable Locale locale,
      float pitch,
      float rate,
      Map<String, String> params,
      Map<String, Integer> customFlags,
      int stream,
      float volume,
      boolean preventDeviceSleep,
      boolean flushGlobalTtsQueue,
      EventId eventId) {
    String utteranceId = params.get(Engine.KEY_PARAM_UTTERANCE_ID);
    // New speech ends a pause.
    dropHeldSpeech();
    if (flushGlobalTtsQueue) {
      speechGeneration.incrementAndGet();
      numberVoice.stop();
    }
    if (flushGlobalTtsQueue && tts != null) {
      stopLowLatencySpeech();
      try {
        engineRequests.incrementAndGet();
        tts.speak("", SPEECH_FLUSH_ALL, null);
        unfinishedUtterances.clear();
      } catch (Exception e) {
        // Not speaking.
      }
    }
    if (preventDeviceSleep) {
      preventDeviceSleep();
    }
    // Copies: the speech controller fills the same maps again for each later utterance.
    Map<String, String> mainParams = new HashMap<>(params);
    mainParams.remove(EmojiSpeech.SPEECH_PARAM_EMOJI);
    Map<String, Integer> mainFlags =
        customFlags == null ? new HashMap<>() : new HashMap<>(customFlags);
    LogUtils.d(TAG, "Saying %s with the emoji voice", utteranceId);
    // The main engine gets the text as it was, if it says it instead.
    CharSequence said =
        withSpanTextWritten(utteranceId, SpeechControllerImpl.forEngine(text, emojiVoice.engine()));
    emojiVoice.speak(
        utteranceId,
        said,
        EmojiSpeech.rate() * defaultRate,
        defaultPitch,
        usageOf(params),
        () ->
            speakNow(
                text,
                locale,
                pitch,
                rate,
                mainParams,
                mainFlags,
                stream,
                volume,
                preventDeviceSleep,
                /* flushGlobalTtsQueue= */ false,
                eventId));
  }

  /**
   * Says a number fragment with the number voice, at the rate and pitch of the fragment, as for a
   * language voice. The main engine's speech is flushed first if the fragment would flush it. If
   * the number voice can't say it, the main engine does, with the same arguments.
   */
  private void speakNumber(
      CharSequence text,
      @Nullable Locale locale,
      float pitch,
      float rate,
      Map<String, String> params,
      Map<String, Integer> customFlags,
      int stream,
      float volume,
      boolean preventDeviceSleep,
      boolean flushGlobalTtsQueue,
      EventId eventId) {
    String utteranceId = params.get(Engine.KEY_PARAM_UTTERANCE_ID);
    // New speech ends a pause.
    dropHeldSpeech();
    if (flushGlobalTtsQueue) {
      speechGeneration.incrementAndGet();
      emojiVoice.stop();
      stopLanguageVoices();
      if (tts != null) {
        stopLowLatencySpeech();
        try {
          engineRequests.incrementAndGet();
          tts.speak("", SPEECH_FLUSH_ALL, null);
          unfinishedUtterances.clear();
        } catch (Exception e) {
          // Not speaking.
        }
      }
    }
    if (preventDeviceSleep) {
      preventDeviceSleep();
    }
    float rateFactor = parseFloat(params.get(LanguageVoices.SPEECH_PARAM_RATE), 1f);
    float pitchFactor = parseFloat(params.get(LanguageVoices.SPEECH_PARAM_PITCH), 1f);
    // Copies: the speech controller fills the same maps again for each later utterance. The main
    // engine, if it says the number instead, says it as text that isn't a number.
    Map<String, String> mainParams = new HashMap<>(params);
    mainParams.remove(NumberSpeech.SPEECH_PARAM_NUMBER);
    Map<String, Integer> mainFlags =
        customFlags == null ? new HashMap<>() : new HashMap<>(customFlags);
    LogUtils.d(TAG, "Saying %s with the number voice", utteranceId);
    // The main engine gets the text as it was, if it says it instead.
    CharSequence said =
        withSpanTextWritten(utteranceId, SpeechControllerImpl.forEngine(text, numberVoice.engine()));
    numberVoice.speak(
        utteranceId,
        said,
        rateFactor * defaultRate,
        pitchFactor * defaultPitch,
        usageOf(params),
        () ->
            speakNow(
                text,
                locale,
                pitch,
                rate,
                mainParams,
                mainFlags,
                stream,
                volume,
                preventDeviceSleep,
                /* flushGlobalTtsQueue= */ false,
                eventId));
  }

  /**
   * Says a fragment in a language that has a voice profile of its own with that profile's voice.
   * The main engine's speech is flushed first if the fragment would flush it. If the language voice
   * can't say it, the main engine does, with the same arguments.
   */
  private void speakWithLanguageVoice(
      ProfileVoice voice,
      CharSequence text,
      @Nullable Locale locale,
      float pitch,
      float rate,
      Map<String, String> params,
      Map<String, Integer> customFlags,
      int stream,
      float volume,
      boolean preventDeviceSleep,
      boolean flushGlobalTtsQueue,
      EventId eventId) {
    String utteranceId = params.get(Engine.KEY_PARAM_UTTERANCE_ID);
    // New speech ends a pause.
    dropHeldSpeech();
    if (flushGlobalTtsQueue) {
      speechGeneration.incrementAndGet();
      emojiVoice.stop();
      numberVoice.stop();
      if (tts != null) {
        stopLowLatencySpeech();
        try {
          engineRequests.incrementAndGet();
          tts.speak("", SPEECH_FLUSH_ALL, null);
          unfinishedUtterances.clear();
        } catch (Exception e) {
          // Not speaking.
        }
      }
    }
    for (ProfileVoice other : languageVoices.values()) {
      if (other != voice) {
        other.stop();
      }
    }
    if (preventDeviceSleep) {
      preventDeviceSleep();
    }
    float rateFactor = parseFloat(params.get(LanguageVoices.SPEECH_PARAM_RATE), 1f);
    float pitchFactor = parseFloat(params.get(LanguageVoices.SPEECH_PARAM_PITCH), 1f);
    // Copies: the speech controller fills the same maps again for each later utterance.
    Map<String, String> mainParams = new HashMap<>(params);
    mainParams.remove(LanguageVoices.SPEECH_PARAM_PROFILE);
    mainParams.remove(LanguageVoices.SPEECH_PARAM_RATE);
    mainParams.remove(LanguageVoices.SPEECH_PARAM_PITCH);
    Map<String, Integer> mainFlags =
        customFlags == null ? new HashMap<>() : new HashMap<>(customFlags);
    LogUtils.d(TAG, "Saying %s with the voice for %s", utteranceId, locale);
    // The main engine gets the text as it was, if it says it instead.
    CharSequence said =
        withSpanTextWritten(utteranceId, SpeechControllerImpl.forEngine(text, voice.engine()));
    voice.speak(
        utteranceId,
        said,
        rateFactor * defaultRate,
        pitchFactor * defaultPitch,
        usageOf(params),
        () ->
            speakNow(
                text,
                locale,
                pitch,
                rate,
                mainParams,
                mainFlags,
                stream,
                volume,
                preventDeviceSleep,
                /* flushGlobalTtsQueue= */ false,
                eventId));
  }

  private static float parseFloat(@Nullable String value, float defaultValue) {
    if (value == null) {
      return defaultValue;
    }
    try {
      float parsed = Float.parseFloat(value);
      return Float.isNaN(parsed) || parsed <= 0 ? defaultValue : parsed;
    } catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  /**
   * Whether a phone call has ended but the audio mode still belongs to it. The mode is a call's,
   * and the call is over, and it was a phone call: the mode is a phone call's, or a phone call was
   * seen shortly before. A voice call in an app has a call mode with no phone call.
   */
  private boolean callAudioEnding() {
    int mode = AudioModes.current(audioManager);
    if (mode != AudioManager.MODE_IN_CALL && mode != AudioManager.MODE_IN_COMMUNICATION) {
      callModeOutlasted = false;
      return false;
    }
    int callState;
    try {
      callState =
          telephonyManager == null ? TelephonyManager.CALL_STATE_IDLE : telephonyManager.getCallState();
    } catch (SecurityException e) {
      // Without the phone permission, the end of a call can't be told.
      return false;
    }
    long now = SystemClock.uptimeMillis();
    if (callState != TelephonyManager.CALL_STATE_IDLE) {
      phoneCallSeenAt = now;
      callModeOutlasted = false;
      return false;
    }
    if (callModeOutlasted) {
      return false;
    }
    return mode == AudioManager.MODE_IN_CALL
        || (phoneCallSeenAt != 0 && now - phoneCallSeenAt < CALL_SEEN_MS);
  }

  /** Speaks the speech that waited, once the ended call's audio mode is gone or after a while. */
  private void speakAfterCall() {
    long waited = SystemClock.uptimeMillis() - afterCallWaitSince;
    if (inCall() && waited < CALL_END_WAIT_MS) {
      mHandler.postDelayed(speakAfterCall, CALL_END_POLL_MS);
      return;
    }
    if (inCall()) {
      // The mode stayed: it isn't the ended call's, so speech doesn't wait for it again.
      phoneCallSeenAt = 0;
      callModeOutlasted = true;
    }
    LogUtils.d(TAG, "Speaking %d utterances after %d ms for the ended call's audio", afterCallSpeech.size(), waited);
    List<Runnable> waiting = new ArrayList<>(afterCallSpeech);
    afterCallSpeech.clear();
    for (Runnable speech : waiting) {
      speech.run();
    }
  }

  /** Drops speech waiting for an ended call's audio mode. */
  private void dropAfterCallSpeech() {
    afterCallSpeech.clear();
    mHandler.removeCallbacks(speakAfterCall);
  }

  /** Adjust volume if we are in a phone call and speaking with phone audio stream */
  private float calculateVolumeAdjustment() {
    float multiple = 1.0f;

    // Accessibility services will eventually have their own audio stream, making this
    // adjustment unnecessary.
    if (!BuildVersionUtils.isAtLeastN()) {

      // If we are in a phone call...
      // (Phone call state is often reported late, missing the first utterance.)
      if (telephonyManager != null) {
        int callState = telephonyManager.getCallState();
        if (callState != TelephonyManager.CALL_STATE_IDLE) {
          // find audio stream volumes
          if (audioManager != null) {
            int volumeMusic = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (volumeMusic <= 0) {
              return 0.0f;
            }
            int volumeVoice = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);
            int maxVolMusic = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int maxVolVoice = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL);
            float volumeMusicFrac =
                (maxVolMusic <= 0) ? -1.0f : (float) volumeMusic / (float) maxVolMusic;
            float volumeVoiceCallFrac =
                (maxVolVoice <= 0) ? -1.0f : (float) volumeVoice / (float) maxVolVoice;
            // If phone volume is higher than talkback/media volume...
            if (0.0f <= volumeMusicFrac && volumeMusicFrac < volumeVoiceCallFrac) {
              // Reduce effective volume closer to media volume.
              // The UI volume seekbars have an exponential effect on volume,
              // but text-to-speech volume multiple has a linear effect.
              // So take the Nth root of the volume difference to reduce speech
              // volume multiplier exponentially, to match the volume seekbar effect.
              float diff = volumeVoiceCallFrac - volumeMusicFrac;
              float numberDoublingSteps = diff / VOLUME_FRAC_PER_DOUBLING;
              multiple = (float) Math.pow(2.0f, -numberDoublingSteps);
            }
          }
        }
      }
    }
    return multiple;
  }

  /**
   * Keeps the screen on for at most {@link KeepScreenOn#LIMIT_MS}, through the {@link WakeLock} and
   * through {@link KeepScreenOn}, as the wake lock doesn't keep the screen on on some phones.
   */
  private void preventDeviceSleep() {
    // The lock kept from speech just before is still held.
    mHandler.removeCallbacks(releaseWakeLock);
    if (wakeLock != null && !wakeLock.isHeld()) {
      wakeLock.acquire(KeepScreenOn.LIMIT_MS);
    }
    KeepScreenOn.request(KeepScreenOn.SPEECH);
  }

  /**
   * Keeps the screen on while a voice other than this one, such as the command voice, says
   * {@code utteranceId}, until {@link #endScreenHoldForOtherVoice} with the same ID.
   */
  public void holdScreenForOtherVoice(String utteranceId) {
    addRecentUtteranceId(utteranceId);
    preventDeviceSleep();
  }

  /**
   * Ends the hold of {@link #holdScreenForOtherVoice}, unless speech started after it. Can be
   * called on any thread.
   */
  public void endScreenHoldForOtherVoice(String utteranceId) {
    mHandler.post(() -> allowDeviceSleep(utteranceId));
  }

  /**
   * How long the {@link WakeLock} is kept after speech stops or ends, for speech that follows at
   * once, as when moving to the next item. Releasing and acquiring it are calls to Android each.
   */
  private static final long WAKE_LOCK_RELEASE_DELAY_MS = 2000;

  private final Runnable releaseWakeLock = this::releaseWakeLock;

  /** Releases the {@link WakeLock} now, if it is held. */
  private void releaseWakeLock() {
    mHandler.removeCallbacks(releaseWakeLock);
    if (wakeLock != null && wakeLock.isHeld()) {
      try {
        wakeLock.release();
      } catch (RuntimeException unused) {
        // Ignore: already released by timeout.
      }
    }
  }

  /** Releases the {@link WakeLock} and the {@link KeepScreenOn} request of speech. */
  private void allowDeviceSleep() {
    allowDeviceSleep(null);
  }

  private void allowDeviceSleep(@Nullable String completedUtteranceId) {
    boolean isRecent = recentUtteranceIds.contains(completedUtteranceId);
    boolean isLast = Objects.equals(recentUtteranceIds.peekLast(), completedUtteranceId);
    if (completedUtteranceId != null && !isLast && isRecent) {
      return;
    }
    KeepScreenOn.release(KeepScreenOn.SPEECH);
    if (wakeLock != null && wakeLock.isHeld()) {
      // Released later, unless speech starts again first. Posted, as this can be called on a
      // binder thread.
      mHandler.removeCallbacks(releaseWakeLock);
      mHandler.postDelayed(releaseWakeLock, WAKE_LOCK_RELEASE_DELAY_MS);
    }
  }

  private void addRecentUtteranceId(String utteranceId) {
    recentUtteranceIds.add(utteranceId);
    while (recentUtteranceIds.size() > 10) {
      recentUtteranceIds.poll();
    }
  }

  @VisibleForTesting
  public List<String> getRecentUtteranceIds() {
    return Collections.unmodifiableList(new ArrayList<>(recentUtteranceIds));
  }

  /** Stops speech from all applications. No utterance callbacks will be sent. */
  public void stopAll() {
    speechGeneration.incrementAndGet();
    emojiVoice.stop();
    numberVoice.stop();
    stopLanguageVoices();
    dropAfterCallSpeech();
    dropHeldSpeech();
    stopLowLatencySpeech();
    try {
      allowDeviceSleep();
      ensureQueueFlush();
      engineRequests.incrementAndGet();
      tts.speak("", SPEECH_FLUSH_ALL, null);
      unfinishedUtterances.clear();
    } catch (Exception e) {
      // Don't care, we're not speaking.
    }
  }

  /**
   * Stops all speech that originated from TalkBack at once. No utterance callbacks will be sent.
   */
  public void stopFromSandFly() {
    stopFromSandFly(/* holdForPause= */ false);
  }

  /**
   * Stops all speech that originated from TalkBack. No utterance callbacks will be sent.
   *
   * @param holdForPause whether a pause may follow, such as at the start of a touch that may be
   *     the pause gesture. Then low-latency speech playing now is held mid-word instead, and the
   *     engine goes on making it, so that a pause can carry on from where it stopped. Otherwise the
   *     engine stops at once, and has stopped by the time the next speech is given to it.
   */
  public void stopFromSandFly(boolean holdForPause) {
    speechGeneration.incrementAndGet();
    emojiVoice.stop();
    numberVoice.stop();
    stopLanguageVoices();
    dropAfterCallSpeech();
    // Speech held already stays held, for a pause that may still follow.
    if (holdForPause ? holdLowLatencySpeech() : heldUtteranceId != null) {
      // The engine keeps making the held speech, so it can carry on if speech is paused.
      allowDeviceSleep();
      return;
    }
    stopLowLatencySpeech();
    try {
      allowDeviceSleep();
      // Stopping rather than speaking nothing, which flushes as much but queues the empty speech
      // ahead of the next. Then the next speech doesn't stop the engine again.
      if (!engineStoppedAndIdle()) {
        stopEngine();
      }
      unfinishedUtterances.clear();
    } catch (Exception e) {
      // Don't care, we're not speaking.
    }
  }

  /**
   * Stops {@link #tts}'s speech, and notes that it has none until speech is given to it again.
   * Throws what the engine throws.
   */
  private void stopEngine() {
    // Read first: speech given while the engine stops may not be stopped.
    long requests = engineRequests.get();
    tts.stop();
    engineRequestsAtStop = requests;
  }

  /** Whether {@link #tts} was stopped and given no speech since, so stopping it again does nothing. */
  private boolean engineStoppedAndIdle() {
    return engineRequestsAtStop == engineRequests.get();
  }

  /**
   * Unregisters receivers, observers, and shuts down the text-to-speech engine. No calls should be
   * made to this object after calling this method.
   */
  public void shutdown() {
    // The player outlives this engine, so speech it holds or waits for must not block the next.
    releaseLowLatencyAudio();
    releaseSessionEqualizer();
    speechOutput.stop();
    emojiVoice.shutdown();
    numberVoice.shutdown();
    for (ProfileVoice voice : languageVoices.values()) {
      voice.shutdown();
    }
    languageVoices.clear();
    allowDeviceSleep();
    // Now, as the delayed release is removed with the handler's other messages below.
    releaseWakeLock();
    context.unregisterReceiver(mediaStateMonitor);
    context.unregisterReceiver(screenReceiver);
    unregisterGoogleTtsFixCallbacks();
    endVoiceListings();
    LanguageSwitch.clearVoiceCheck(voiceCheck);
    localeParams.shutdown();
    mHandler.removeCallbacksAndMessages(null);

    resolver.unregisterContentObserver(mSynthObserver);
    resolver.unregisterContentObserver(mPitchObserver);
    resolver.unregisterContentObserver(mRateObserver);

    SharedPreferencesUtils.getSharedPreferences(context)
        .unregisterOnSharedPreferenceChangeListener(preferenceChangeListener);

    TextToSpeechUtils.attemptTtsShutdown(tts);
    tts = null;
    closeDiscardedAudio();

    TextToSpeechUtils.attemptTtsShutdown(tempTts);
    tempTts = null;
    for (TextToSpeech warm : warmEngines.values()) {
      TextToSpeechUtils.attemptTtsShutdown(warm);
    }
    warmEngines.clear();
    warmEnginesReady.clear();
    warmEngineVoices.clear();
    if (speechCacheManager != null) {
      speechCacheManager.shutDown();
    }
  }

  /**
   * Primes the TTS engine for the selected voice. This is recommended to minimize latency on first
   * synthesis.
   */
  public void primeTtsEngine() {
    if (tts == null) {
      addListener(
          new FailoverTtsListener() {
            @Override
            public void onTtsInitialized(boolean wasSwitchingEngines, String enginePackageName) {
              primeTtsEngineInternal();
            }

            @Override
            public void onUtteranceRangeStarted(String utteranceId, int start, int end) {}

            @Override
            public void onUtteranceCompleted(String utteranceId, boolean success) {}
          });
    } else {
      primeTtsEngineInternal();
    }
  }

  private void primeTtsEngineInternal() {
    if (tts == null) {
      return;
    }
    try {
      File tempFile = File.createTempFile("tmpsynthesize", null, context.getCacheDir());
      // The engine has its own descriptor for the file once synthesizeToFile returns.
      engineRequests.incrementAndGet();
      tts.synthesizeToFile("1 2 3", null, tempFile, "tmpsynthesize");
      tempFile.delete();
    } catch (IOException e) {
      LogUtils.w(TAG, "Exception during TTS init:", e);
    }
  }

  /**
   * Attempts to speak the specified text.
   *
   * @param text to speak, must be under 3999 chars.
   * @param locale language to speak with. Use default language if it's null.
   * @param pitch to speak text in.
   * @param rate to speak text in.
   * @param params to the TTS.
   * @param customFlags to adapt information such as performance features.
   * @param flushGlobalTtsQueue If the global TTS queue should be flushed.
   * @param eventId event id
   * @return The result of speaking the specified text.
   */
  private int trySpeak(
      CharSequence text,
      @Nullable Locale locale,
      float pitch,
      float rate,
      Map<String, String> params,
      Map<String, Integer> customFlags,
      int stream,
      float volume,
      boolean flushGlobalTtsQueue,
      EventId eventId) {
    if (tts == null) {
      return TextToSpeech.ERROR;
    }

    float effectivePitch = (pitch * defaultPitch);
    float effectiveRate;
    if (customFlags.containsKey(RATE_PARAMETER_TYPE)
        && customFlags.get(RATE_PARAMETER_TYPE) == ABSOLUTE) {
      effectiveRate = rate;
    } else {
      effectiveRate = rate * defaultRate;
    }

    // The boost speeds up speech one way or the other.
    requestRate = effectiveRate * rateBoost;
    synchronized (ttsLock) {
      locale = localeToSpeak(locale);
      String utteranceId = params.get(Engine.KEY_PARAM_UTTERANCE_ID);
      boolean isLocaleAttached = locale != null;
      Locale previousLocale = getUsedLocale();
      boolean changeLocale = false;
      int queueMode = flushGlobalTtsQueue ? SPEECH_FLUSH_ALL : QUEUE_ADD;
      SpeechCacheManager speechCacheManager = usableSpeechCache();
      LocaleSpeechParams.@Nullable Params languageParams = null;
      if (isLocaleAttached
          && speechCacheManager != null
          && speechCacheManager.hasCache(
              utteranceId, text, locale, queueMode, effectivePitch, effectiveRate)) {
        LogUtils.d(TAG, "cached speech available, don't need to change locale");
      } else if (isLocaleAttached) {
        // The engine's language is left as it is. The utterance carries the language's parameters
        // instead, once they are known; until then, or if the engine has no voice for it, it is
        // spoken in the engine's language, as when setting the language failed.
        if (locale.equals(previousLocale)) {
          localeInUse = locale;
        } else {
          languageParams = ttsEngine == null ? null : localeParams.lookup(ttsEngine, locale);
          localeInUse = languageParams != null ? locale : null;
          if (languageParams == null) {
            LogUtils.d(TAG, "Speaking %s without the parameters of %s", utteranceId, locale);
          }
        }
        changeLocale = true;
      }
      int changeLocaleAction = Performance.CHANGE_LOCALE_NONE;
      if (changeLocale) {
        changeLocaleAction = getChangeLocaleAction(previousLocale);
      }
      UtteranceInfoCombo.Builder utteranceInfoCombo =
          UtteranceInfoCombo.builder(text, localeInUse, isLocaleAttached, changeLocaleAction)
              .setFlushGlobalTtsQueue(flushGlobalTtsQueue);

      if ((text instanceof Spannable spannable)) {
        IdentifierSpan[] identifierSpans =
            spannable.getSpans(0, text.length(), IdentifierSpan.class);
        if (identifierSpans.length > 0) {
          utteranceInfoCombo.setIsSeparatorInUtterance(true);
          for (IdentifierSpan identifierSpan : identifierSpans) {
            spannable.removeSpan(identifierSpan);
          }
        }
      }

      if (customFlags.get(AGGRESSIVE_CHUNK) != null
          && customFlags.get(AGGRESSIVE_CHUNK) == VALUE_ON) {
        utteranceInfoCombo.setIsAggressiveChunking(true);
      }
      UtteranceInfoCombo utteranceInfo = utteranceInfoCombo.build();
      for (FailoverTtsListener mListener : listeners) {
        mListener.onBeforeUtteranceRequested(utteranceId, utteranceInfo);
      }
      int result =
          speak(
              text,
              locale,
              languageParams,
              params,
              utteranceId,
              effectivePitch,
              effectiveRate,
              stream,
              volume,
              utteranceInfo,
              eventId);

      if (result != TextToSpeech.SUCCESS) {
        localeInUse = ensureSupportedLocale();
      }

      LogUtils.d(TAG, "Speak call for %s returned %d", utteranceId, result);
      return result;
    }
  }

  @ChangeLocaleAction
  private int getChangeLocaleAction(Locale previousLocale) {
    if (Objects.equals(localeInUse, previousLocale)) {
      return Performance.CHANGE_LOCALE_SAME;
    }
    if (localeInUse == null) {
      return Performance.CHANGE_LOCALE_UNDEFINED;
    }
    if (previousLocale != null
        && Objects.equals(previousLocale.getLanguage(), localeInUse.getLanguage())) {
      return Performance.CHANGE_LOCALE_SAME_LANGUAGE;
    }
    return Performance.CHANGE_LOCALE_DIFFERENT;
  }

  private int speak(
      CharSequence text,
      Locale locale,
      LocaleSpeechParams.@Nullable Params languageParams,
      Map<String, String> params,
      String utteranceId,
      float pitch,
      float rate,
      int stream,
      float volume,
      UtteranceInfoCombo utteranceInfoCombo,
      EventId eventId) {
    Bundle bundle = new Bundle();

    if (params != null) {
      for (String key : params.keySet()) {
        bundle.putString(key, params.get(key));
      }
    }
    if (languageParams != null) {
      // Overrides the language the engine is set to, for this utterance only.
      languageParams.putInto(bundle);
    }

    bundle.putInt(SpeechParam.PITCH, (int) (pitch * 100));
    bundle.putInt(SpeechParam.RATE, (int) (rate * 100));
    bundle.putInt(Engine.KEY_PARAM_STREAM, stream);
    bundle.putFloat(SpeechParam.VOLUME, volume);
    int equalizerSession = equalizerSession();
    if (equalizerSession != 0) {
      // For speech the engine plays: low-latency speech is filtered by its stream.
      bundle.putInt(Engine.KEY_PARAM_SESSION_ID, equalizerSession);
    }
    // When the language in use in not available, TTS will use en-us as the fallback locale.
    bundle.putString(SpeechParam.FALLBACK_LOCALE, "true");

    ensureQueueFlush();

    int queueMode =
        utteranceInfoCombo.flushGlobalTtsQueue() ? SPEECH_FLUSH_ALL : TextToSpeech.QUEUE_ADD;
    if (queueMode != TextToSpeech.QUEUE_ADD) {
      speechGeneration.incrementAndGet();
    }

    // Track latency from event received to feedback queued.
    if (eventId != null && utteranceId != null) {
      Performance.getInstance().onFeedbackQueued(eventId, utteranceId, utteranceInfoCombo);
    }

    if (locale == null) {
      locale = getUsedLocale();
    }

    return speakWithCacheOrTts(utteranceId, text, queueMode, locale, bundle);
  }

  /**
   * Returns the audio session for the engine to play speech on, with the equalizer in use on it, or
   * 0 if the equalizer is flat or off or Android has no effect for it.
   */
  private int equalizerSession() {
    SpeechEqualizer.@Nullable Values values = equalizerValues;
    if (values == null || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.P) {
      return 0;
    }
    if (sessionEqualizer == null && !sessionEqualizerFailed) {
      sessionEqualizer = SessionEqualizer.create(context);
      sessionEqualizerFailed = sessionEqualizer == null;
    }
    @Nullable SessionEqualizer equalizer = sessionEqualizer;
    if (equalizer == null) {
      return 0;
    }
    if (!equalizer.setValues(values)) {
      // Made again for the next speech.
      releaseSessionEqualizer();
      return 0;
    }
    return equalizer.getSessionId();
  }

  /** Frees the equalizer effect for speech the engine plays, until it is needed again. */
  private void releaseSessionEqualizer() {
    if (sessionEqualizer != null) {
      sessionEqualizer.release();
      sessionEqualizer = null;
    }
  }

  /** Finds the output again, as the usage it is found for changed. */
  @SuppressWarnings("ConstantConditions") // Null while the constructor runs.
  private void outputRouteChanged() {
    if (speechOutput != null) {
      speechOutput.routeChanged();
    }
  }

  /** Reads the voice effects of every voice again, for the output speech plays on now. */
  private void readOutputEffects() {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    emojiVoice.read(prefs);
    readNumberVoice(prefs);
    readLanguageVoices(prefs);
    readEqualizer(prefs);
  }

  /** Reads the equalizer in use, and frees its effect if there is none. */
  private void readEqualizer(SharedPreferences prefs) {
    equalizerValues = SpeechEqualizer.inUse(prefs);
    if (equalizerValues == null) {
      releaseSessionEqualizer();
    }
  }

  private static void readLanguageSwitches(SharedPreferences prefs) {
    LanguageSwitch.setSwitches(
        prefs.getBoolean(PREF_SWITCH_LANGUAGES_KEY, SWITCH_LANGUAGES_DEFAULT),
        prefs.getBoolean(PREF_SWITCH_DIALECTS_KEY, SWITCH_DIALECTS_DEFAULT));
  }

  /** Returns the language to speak text marked as {@code locale} in, by the language switches. */
  private static @Nullable Locale localeToSpeak(@Nullable Locale locale) {
    Locale toSpeak = LanguageSwitch.localeToSpeak(locale);
    if (!Objects.equals(toSpeak, locale)) {
      LogUtils.v(TAG, "Speaking text marked as %s in %s", locale, toSpeak);
    }
    return toSpeak;
  }

  /**
   * The language of the chosen voice (see {@link VoiceProfiles#chosenVoice}), once set, or of its
   * language setting until then. Null when it has neither.
   */
  private volatile @Nullable Locale profileVoiceLanguage;

  /**
   * Tells LanguageSwitch the language unmarked text is spoken in: the chosen voice's, while a voice
   * profile is in use or SandFly default has a language or voice chosen, else the one
   * attemptRestorePreferredLocale sets.
   */
  private void updateVoiceLanguage() {
    @Nullable Locale profileLanguage =
        VoiceProfiles.chosenVoice() != null ? profileVoiceLanguage : null;
    LanguageSwitch.setVoiceLanguage(
        profileLanguage != null
            ? profileLanguage
            : (mDefaultLocale != null ? mDefaultLocale : mSystemLocale));
  }

  /** The current engine's voices, for {@link #findVoice}, or null until they're needed. */
  private @Nullable Set<Voice> engineVoices;

  /**
   * When {@link #engineVoices} are listed again for {@link #getVoices}. Use with {@link #ttsLock}.
   */
  private final VoiceRelisting voiceRelisting = new VoiceRelisting();

  /**
   * Says when the voices kept for {@link #getVoices} are old enough to be listed again in the
   * background, so that a voice installed while the engine is in use shows in menus. It keeps more
   * than one listing from running at once, and a listing's voices from replacing voices kept after
   * it started, such as another engine's or a fuller list.
   */
  @VisibleForTesting
  static final class VoiceRelisting {
    /** How old the kept voices can be before they are listed again. */
    static final long RELIST_AFTER_MS = 60_000;

    /** What {@link #start} returns when the voices aren't listed again. */
    static final int NOT_STARTED = 0;

    private long listedAt;
    private boolean old;
    private int generation;
    private int lastListing;
    private int runningListing = NOT_STARTED;
    private int runningGeneration;

    /** Notes that the kept voices were listed at {@code now}. A listing that runs is dropped. */
    void onListed(long now) {
      generation++;
      listedAt = now;
      old = false;
      runningListing = NOT_STARTED;
    }

    /**
     * Notes that the kept voices were cleared or replaced without being listed, so they may be old,
     * as when the engine changes or the voices are cleared to be listed again. A listing that runs
     * is dropped.
     */
    void onReplaced() {
      generation++;
      old = true;
      runningListing = NOT_STARTED;
    }

    /**
     * Returns {@link #NOT_STARTED}, or, when the voices are to be listed again at {@code now}, the
     * listing to give {@link #onEnded}, and notes that it runs.
     */
    int start(long now) {
      if (runningListing != NOT_STARTED || (!old && now - listedAt <= RELIST_AFTER_MS)) {
        return NOT_STARTED;
      }
      runningListing = ++lastListing;
      runningGeneration = generation;
      return runningListing;
    }

    /** Whether {@code listing} runs and the kept voices haven't changed since it started. */
    boolean isCurrent(int listing) {
      return listing == runningListing && runningGeneration == generation;
    }

    /** Notes that {@code listing} didn't start, so that the next ask may start another at once. */
    void cancel(int listing) {
      if (listing == runningListing) {
        runningListing = NOT_STARTED;
      }
    }

    /**
     * Notes that {@code listing} ended at {@code now}, with voices or not, and returns whether its
     * voices are kept. They aren't if another listing runs or the kept voices changed since it
     * started. A listing that failed is tried again only {@link #RELIST_AFTER_MS} later.
     */
    boolean onEnded(int listing, boolean listed, long now) {
      if (listing != runningListing) {
        return false;
      }
      runningListing = NOT_STARTED;
      if (runningGeneration != generation) {
        return false;
      }
      listedAt = now;
      old = false;
      if (listed) {
        generation++;
      }
      return listed;
    }
  }

  /**
   * How long a listing of the voices waits for the engine. An engine that doesn't answer is asked
   * again only {@link VoiceRelisting#RELIST_AFTER_MS} later.
   */
  private static final long VOICE_LISTING_TIMEOUT_MS = 20_000;

  /**
   * How long the engine can leave speech unanswered before the voices aren't listed, as it may have
   * hung.
   */
  private static final long ENGINE_QUIET_FOR_LISTING_MS = 1000;

  /** Lists an engine's voices again, away from the main thread, as the engine can take seconds. */
  private static final ThreadPoolExecutor VOICE_LISTER =
      new ThreadPoolExecutor(
          /* corePoolSize= */ 0,
          /* maximumPoolSize= */ 4,
          /* keepAliveTime= */ 10,
          TimeUnit.SECONDS,
          new SynchronousQueue<>(),
          runnable -> {
            Thread thread = new Thread(runnable, "TtsVoiceLister");
            thread.setDaemon(true);
            return thread;
          });

  /**
   * A voice {@link #findVoice} didn't find even after listing the voices again, so that it isn't
   * listed again for every utterance. Cleared with {@link #engineVoices}, when the engine changes.
   */
  private @Nullable String missingVoice;

  /**
   * The chosen voice, a voice profile's or SandFly default's, that couldn't be set on the engine in
   * use, or null. An engine that has just started may not have loaded its voices yet, so it lists
   * none or refuses the voice, and its default voice is used instead; {@link #retryProfileVoice}
   * sets the voice again until it works.
   */
  private @Nullable String unsetProfileVoice;

  /** How many times {@link #unsetProfileVoice} has been set again. */
  private int profileVoiceRetries;

  /** Times {@link #unsetProfileVoice} is set again: every 250 ms for 2 s, then every second. */
  private static final int PROFILE_VOICE_FAST_RETRIES = 8;

  private static final int PROFILE_VOICE_MAX_RETRIES = 21;

  private final Runnable retryProfileVoice = this::retryProfileVoice;

  /** Stops setting {@link #unsetProfileVoice} again. Call with {@link #ttsLock}. */
  private void clearUnsetProfileVoice() {
    unsetProfileVoice = null;
    profileVoiceRetries = 0;
    mHandler.removeCallbacks(retryProfileVoice);
  }

  /**
   * Whether the engine in use is the one the voice profile, or SandFly default, asks for. After a
   * failover to another engine, the chosen voice isn't that engine's, so setting it again only
   * lists the engine's voices on the main thread each time.
   */
  private boolean isProfileEngineInUse() {
    // The engine set for before the first unlock isn't the profile's, whatever it is.
    return ttsEngine != null && ttsEngine.equals(getTargetEngine()) && beforeUnlockEngine() == null;
  }

  private void scheduleProfileVoiceRetry() {
    mHandler.postDelayed(
        retryProfileVoice, profileVoiceRetries < PROFILE_VOICE_FAST_RETRIES ? 250 : 1000);
  }

  /** Sets the chosen voice again, if it couldn't be set when its engine started. */
  private void retryProfileVoice() {
    @Nullable VoiceChoice chosen = VoiceProfiles.chosenVoice();
    synchronized (ttsLock) {
      if (unsetProfileVoice == null) {
        return;
      }
      if (tts == null
          || chosen == null
          || !unsetProfileVoice.equals(chosen.voice())
          || !isProfileEngineInUse()) {
        clearUnsetProfileVoice();
        return;
      }
      int retries = ++profileVoiceRetries;
      // The engine may have listed its voices before it loaded them all.
      engineVoices = null;
      voiceRelisting.onReplaced();
      partialVoices = null;
      missingVoice = null;
      localeInUse = attemptSetProfileVoice(chosen);
      if (unsetProfileVoice == null) {
        LogUtils.i(TAG, "Chosen voice set after %d retries", retries);
      } else if (profileVoiceRetries >= PROFILE_VOICE_MAX_RETRIES) {
        // Kept, so that it isn't tried again until the engine or chosen voice changes.
        LogUtils.w(TAG, "Gave up setting chosen voice %s", unsetProfileVoice);
      } else {
        scheduleProfileVoiceRetry();
      }
    }
  }

  /** Whether long text is sent a sentence at a time, by the voice profile in use if any. */
  private boolean speaksInPhrases() {
    VoiceProfile profile = VoiceProfiles.active();
    return profile != null ? profile.phrases() : speakInPhrases;
  }

  /**
   * Returns the speech cache, or null if there is none, a voice profile is in use, SandFly default
   * has a language or voice chosen, the equalizer is set or the speech rate is boosted. The cache
   * keeps speech by language, not by voice, so it could play speech made in another voice, and
   * plays it on its own track, which the equalizer doesn't filter and the boost doesn't speed up.
   */
  private @Nullable SpeechCacheManager usableSpeechCache() {
    return VoiceProfiles.chosenVoice() != null || equalizerValues != null || rateBoost > 1f
        ? null
        : speechCacheManager;
  }

  private void readProfileGoogleModel(SharedPreferences prefs) {
    VoiceProfile profile = VoiceProfiles.active();
    profilePrefersNewerGoogleVoiceModel =
        profile != null && VoiceProfiles.keepsGoogleNewerModel(prefs, profile.id());
  }

  /**
   * Reads the voice profile in use and SandFly default's language and voice, and moves to the
   * engine and voice to use if they changed. Changes to the volume, rate and pitch are applied by
   * the speech controller.
   */
  private void readVoiceProfile(SharedPreferences prefs) {
    VoiceProfile previous = VoiceProfiles.active();
    VoiceChoice previousDefault = VoiceProfiles.defaultVoice();
    VoiceProfile profile = VoiceProfiles.readActive(prefs);
    VoiceProfiles.setActive(profile);
    VoiceProfiles.setDefaultVoice(VoiceProfiles.readDefaultVoice(prefs));
    readProfileGoogleModel(prefs);
    rateBoost = SpeechRateBoost.activeBoost(prefs);
    boolean profileChanged =
        profile == null ? previous != null : !profile.sameVoiceAs(previous);
    // SandFly default's language and voice are used only while no profile is.
    boolean defaultVoiceChanged =
        profile == null && !VoiceProfiles.defaultVoice().equals(previousDefault);
    if (!profileChanged && !defaultVoiceChanged) {
      return;
    }
    @Nullable VoiceChoice chosen = VoiceProfiles.chosenVoice();
    if (profileChanged) {
      LogUtils.i(TAG, "Voice profile: %s", profile == null ? "default" : profile.name());
    } else {
      LogUtils.i(TAG, "SandFly default voice: %s", chosen == null ? "engine default" : chosen);
    }
    synchronized (ttsLock) {
      clearUnsetProfileVoice();
    }
    // Until its engine sets its voice.
    profileVoiceLanguage =
        chosen == null || chosen.language().isEmpty()
            ? null
            : LanguageVoices.normalized(Locale.forLanguageTag(chosen.language()));
    updateVoiceLanguage();
    if (chosen != null && speechCacheManager != null) {
      // Speech from the cache was made in the voice in use until now, and speech queued behind it
      // would set its language over the chosen voice.
      notifyInterruptedForSuspendQueue();
      speechCacheManager.stopSpeaking();
    }
    if (profileChanged) {
      cancelEngineSwitchAwayFrom(getTargetEngine());
      // A new engine sets its voice once it starts.
      switchingForVoiceProfile = true;
      try {
        updateDefaultEngine();
      } finally {
        switchingForVoiceProfile = false;
      }
      if (tts != null && isStartingVoiceProfileEngine()) {
        // Speech waits for the new engine, so nothing more is said in the old voice.
        stopFromSandFly();
      }
    }
    if (tts != null && tempTts == null) {
      synchronized (ttsLock) {
        cachedTtsLocale = null;
        unsupportedLocales.clear();
        missingVoice = null;
        if (chosen == null) {
          // SandFly default with no language or voice chosen sets only a language, which can
          // fail, so start from the engine's own voice rather than keep the one chosen before.
          try {
            Voice engineDefault = tts.getDefaultVoice();
            if (engineDefault != null) {
              setEngineVoice(engineDefault);
            }
          } catch (RuntimeException e) {
            // The engine may have stopped.
            LogUtils.e(TAG, "Failed to reset the voice: %s", e.toString());
          }
        }
      }
      localeInUse = ensureSupportedLocale();
    }
  }

  /**
   * Sets the chosen voice, a voice profile's or SandFly default's: the voice, else the language's
   * default voice, else the engine's default voice.
   *
   * @return the voice's language, or null if no voice could be set
   */
  private @Nullable Locale attemptSetProfileVoice(VoiceChoice chosen) {
    @Nullable Locale language = setProfileVoice(chosen);
    if (language != null) {
      // Language detection compares text with the language the chosen voice speaks, not with the
      // engine's or the system's.
      profileVoiceLanguage = LanguageVoices.normalized(language);
      updateVoiceLanguage();
    }
    return language;
  }

  /** Does the work of {@link #attemptSetProfileVoice}. */
  private @Nullable Locale setProfileVoice(VoiceChoice chosen) {
    if (tts == null) {
      return null;
    }
    synchronized (ttsLock) {
      cachedTtsLocale = null;
      unsupportedLocales.clear();
      try {
        // Each step is tried in turn, since a voice the engine lists can still fail to be set,
        // and the engine would otherwise keep the voice it had, such as another profile's.
        Voice voice = findVoice(chosen.voice());
        if (voice != null && setEngineVoice(voice) == TextToSpeech.SUCCESS) {
          LogUtils.i(TAG, "Chosen voice: %s", voice.getName());
          clearUnsetProfileVoice();
          cachedTtsLocale = voice.getLocale();
          return cachedTtsLocale;
        }
        if (!chosen.voice().isEmpty()
            && !chosen.voice().equals(unsetProfileVoice)
            && isProfileEngineInUse()) {
          clearUnsetProfileVoice();
          unsetProfileVoice = chosen.voice();
          scheduleProfileVoiceRetry();
        }
        if (!chosen.language().isEmpty()) {
          Locale language = Locale.forLanguageTag(chosen.language());
          if (!isNotAvailableStatus(setEngineLanguage(language))) {
            LogUtils.i(TAG, "Chosen language: %s", language);
            cachedTtsLocale = language;
            return language;
          }
          LogUtils.w(TAG, "Chosen language %s is not available", language);
        }
        Voice engineDefault = tts.getDefaultVoice();
        if (engineDefault != null && setEngineVoice(engineDefault) == TextToSpeech.SUCCESS) {
          LogUtils.i(TAG, "Chosen voice: engine default %s", engineDefault.getName());
          cachedTtsLocale = engineDefault.getLocale();
          return cachedTtsLocale;
        }
      } catch (RuntimeException e) {
        // The engine may have stopped.
        LogUtils.e(TAG, "Failed to set the chosen voice: %s", e.toString());
      }
    }
    LogUtils.e(TAG, "No voice for %s", chosen);
    return null;
  }

  /**
   * The current engine's voices, kept from the last time they were listed, or null without an
   * engine. Listing them calls the engine, which can take seconds, so menus that ask each time they
   * are shown, such as the reading controls asking whether Language applies, get the kept list.
   * When it is older than {@link VoiceRelisting#RELIST_AFTER_MS}, it is listed again in the
   * background for the next time, so that a voice installed since shows.
   */
  public @Nullable Set<Voice> getVoices() {
    synchronized (ttsLock) {
      if (tts == null) {
        return null;
      }
      if (engineVoices == null) {
        listEngineVoices();
      } else {
        relistVoicesIfOld();
      }
      return engineVoices;
    }
  }

  /**
   * Lists the kept voices again in the background if they are old enough, on the main thread, as
   * making the connection to list them waits for the system. Call with {@link #ttsLock}.
   */
  private void relistVoicesIfOld() {
    String engine = ttsEngine;
    if (engine == null || connectedEngineUnknown) {
      return;
    }
    int listing = voiceRelisting.start(SystemClock.uptimeMillis());
    if (listing != VoiceRelisting.NOT_STARTED) {
      mHandler.post(() -> startVoiceListing(listing, engine));
    }
  }

  /** The listings of the voices that haven't ended. Use on the main thread. */
  private final Set<VoiceListing> voiceListings = new HashSet<>();

  /**
   * Whether Android didn't say which engine a listing's connection reached, so that the voices
   * aren't listed again, as a connection that fell back to another engine would list its voices.
   */
  private volatile boolean connectedEngineUnknown;

  /**
   * The engines with a listing whose connection isn't closed yet, with how many such listings each
   * has. Shared by every instance, as a connection to an engine that doesn't answer outlives the
   * speech it was for. Use with this map.
   */
  private static final Map<String, Integer> BUSY_ENGINES = new HashMap<>();

  private static boolean isEngineBusy(String engine) {
    synchronized (BUSY_ENGINES) {
      return BUSY_ENGINES.containsKey(engine);
    }
  }

  /** Marks {@code engine} busy and returns true, or returns false if it is busy already. */
  private static boolean markEngineBusyIfFree(String engine) {
    synchronized (BUSY_ENGINES) {
      if (BUSY_ENGINES.containsKey(engine)) {
        return false;
      }
      BUSY_ENGINES.put(engine, 1);
      return true;
    }
  }

  private static void onEngineBusy(String engine, boolean busy) {
    synchronized (BUSY_ENGINES) {
      int count = BUSY_ENGINES.getOrDefault(engine, 0) + (busy ? 1 : -1);
      if (count > 0) {
        BUSY_ENGINES.put(engine, count);
      } else {
        BUSY_ENGINES.remove(engine);
      }
    }
  }

  /**
   * Closes the connections of voice listings. Closing one waits for the lock its connection holds
   * while it connects and lists, so a connection to an engine that doesn't answer waits here,
   * rather than holding up {@link TextToSpeechUtils#attemptTtsShutdown}, which closes every
   * engine's connections. Its engine stays busy until then, so it waits on one thread at most.
   */
  private static final ExecutorService VOICE_LISTING_CLOSER =
      Executors.newCachedThreadPool(
          runnable -> {
            Thread thread = new Thread(runnable, "TtsVoiceListingCloser");
            thread.setDaemon(true);
            return thread;
          });

  /**
   * Starts {@code listing} of {@code engine}'s voices, on the main thread, unless the engine
   * changed or the kept voices did since it was asked for, or a listing of the engine hasn't closed
   * its connection yet.
   */
  private void startVoiceListing(int listing, String engine) {
    synchronized (ttsLock) {
      // Android sets up every engine connection of the app in turn, so a connection to an engine
      // that may have hung would hold up the one to an engine replacing it.
      long quietSince = engineQuietSince;
      boolean engineQuiet =
          quietSince != 0 && SystemClock.uptimeMillis() - quietSince > ENGINE_QUIET_FOR_LISTING_MS;
      if (tts == null
          || !engine.equals(ttsEngine)
          || !voiceRelisting.isCurrent(listing)
          || engineQuiet) {
        // The next ask lists the engine in use then.
        voiceRelisting.cancel(listing);
        return;
      }
      if (isEngineBusy(engine)) {
        voiceRelisting.onEnded(listing, /* listed= */ false, SystemClock.uptimeMillis());
        return;
      }
    }
    try {
      voiceListings.add(new VoiceListing(listing, engine));
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "Listing the voices again failed to start: %s", e);
      synchronized (ttsLock) {
        voiceRelisting.onEnded(listing, /* listed= */ false, SystemClock.uptimeMillis());
      }
    }
  }

  /** Ends the listings of the voices, as speech is shut down. */
  private void endVoiceListings() {
    for (VoiceListing listing : new ArrayList<>(voiceListings)) {
      listing.end(/* voices= */ null);
    }
  }

  /** Lists the current engine's voices into {@link #engineVoices}. Call with {@link #ttsLock}. */
  private void listEngineVoices() {
    engineVoices = tts.getVoices();
    voiceRelisting.onListed(SystemClock.uptimeMillis());
    partialVoices = null;
  }

  /**
   * Lists the engine's voices again over a connection of its own, which it closes afterwards on
   * {@link #VOICE_LISTING_CLOSER}. The engine in use takes a lock for each call, so listing on it
   * would hold up speech for as long as the engine takes to list, which can be seconds. The voices
   * are kept if {@link #voiceRelisting} says so when they arrive, within {@link
   * #VOICE_LISTING_TIMEOUT_MS}.
   */
  private final class VoiceListing {
    private final int listing;
    private final String engine;
    private final TextToSpeech connection;
    private final Runnable giveUp = this::giveUp;

    // Read on VOICE_LISTER too, so use with this object.
    private boolean ended;
    private boolean answered;

    /**
     * Starts {@code listing} of {@code engine}'s voices. Call on the main thread.
     *
     * @throws RuntimeException if the connection can't be made, such as when binding is refused
     */
    VoiceListing(int listing, String engine) {
      this.listing = listing;
      this.engine = engine;
      onEngineBusy(engine, /* busy= */ true);
      try {
        // Posted, as a connection that can't bind reports from within its constructor.
        connection =
            new TextToSpeech(context, status -> mHandler.post(() -> onInit(status)), engine);
      } catch (RuntimeException e) {
        onEngineBusy(engine, /* busy= */ false);
        throw e;
      }
      mHandler.postDelayed(giveUp, VOICE_LISTING_TIMEOUT_MS);
    }

    /** Ends the listing without voices once it has waited too long, unless the engine answered. */
    private void giveUp() {
      synchronized (this) {
        if (answered) {
          // Its voices are on their way to end().
          return;
        }
      }
      // The engine isn't listed again until the connection closes, which waits for the engine to
      // answer if it connected. One that never answers isn't listed again until SandFly's process
      // restarts, as each try would keep another thread.
      LogUtils.w(
          TAG,
          "TTS engine %s didn't connect and list its voices in %d ms; not listed again until the"
              + " connection closes",
          engine,
          VOICE_LISTING_TIMEOUT_MS);
      end(/* voices= */ null);
    }

    private void onInit(int status) {
      synchronized (this) {
        if (ended) {
          return;
        }
      }
      // A connection falls back to another engine when it can't reach the one asked for.
      String reached = TextToSpeechCompatUtils.getCurrentEngine(connection);
      if (status == TextToSpeech.SUCCESS && reached == null) {
        connectedEngineUnknown = true;
      }
      if (status != TextToSpeech.SUCCESS || !engine.equals(reached)) {
        LogUtils.w(
            TAG,
            "Listing the voices of %s didn't connect: status %d, engine %s",
            engine,
            status,
            reached);
        end(/* voices= */ null);
        return;
      }
      try {
        VOICE_LISTER.execute(this::list);
      } catch (RejectedExecutionException e) {
        // Every thread waits for an engine.
        end(/* voices= */ null);
      }
    }

    /** Lists the voices on {@link #VOICE_LISTER}, unless the listing has ended. */
    private void list() {
      synchronized (this) {
        if (ended) {
          return;
        }
      }
      @Nullable Set<Voice> voices = null;
      try {
        voices = connection.getVoices();
      } catch (Throwable t) {
        // Also OutOfMemoryError, which would otherwise end the process from this thread.
        LogUtils.w(TAG, "Listing the voices again failed: %s", t);
      }
      synchronized (this) {
        answered = true;
      }
      @Nullable Set<Voice> listed = voices;
      mHandler.post(() -> end(listed));
    }

    /**
     * Ends the listing with {@code voices}, or with none when the engine failed or didn't answer in
     * time, or SandFly's speech stops, and closes the connection.
     */
    void end(@Nullable Set<Voice> voices) {
      synchronized (this) {
        if (ended) {
          return;
        }
        ended = true;
      }
      mHandler.removeCallbacks(giveUp);
      voiceListings.remove(this);
      VOICE_LISTING_CLOSER.execute(
          () -> {
            try {
              connection.shutdown();
            } catch (Throwable t) {
              // Closing anyway.
            } finally {
              onEngineBusy(engine, /* busy= */ false);
            }
          });
      synchronized (ttsLock) {
        // A partial list is noted only from a listing whose result can be kept.
        // An empty list counts as partial, so that it is kept only when the next one is empty too.
        boolean listed =
            voiceRelisting.isCurrent(listing) && voices != null && !isPartialList(voices);
        if (!voiceRelisting.onEnded(listing, listed, SystemClock.uptimeMillis())
            || voices == null) {
          return;
        }
        LogUtils.d(TAG, "Voices listed again: %d", voices.size());
        engineVoices = voices;
        partialVoices = null;
        // A language the engine refused may be one it has since installed and now lists.
        unsupportedLocales.clear();
        Set<String> voiceNames = new HashSet<>();
        for (Voice voice : voices) {
          if (voice != null) {
            voiceNames.add(voice.getName());
          }
        }
        localeParams.onVoicesListed(voiceNames);
        // A missing voice is looked for again only if it has been installed since.
        if (missingVoice != null && findVoice(voices, missingVoice) != null) {
          missingVoice = null;
        }
      }
    }
  }

  /**
   * The names of the voices of a list with fewer voices than the kept ones, listed in the
   * background, or null. Use with {@link #ttsLock}.
   */
  private @Nullable Set<String> partialVoices;

  /**
   * Whether {@code voices}, listed in the background, has fewer voices than the kept ones and isn't
   * kept. An engine that has just started, such as after installing a voice, can list its voices
   * before it loaded them all, so such a list is kept only when the next listing gives the same
   * voices, as when a voice was uninstalled. Voices are compared by name, as installing one changes
   * its features. Call with {@link #ttsLock}.
   */
  private boolean isPartialList(Set<Voice> voices) {
    if (engineVoices == null || voices.size() >= engineVoices.size()) {
      return false;
    }
    Set<String> names = new HashSet<>();
    for (Voice voice : voices) {
      if (voice != null) {
        names.add(voice.getName());
      }
    }
    if (names.equals(partialVoices)) {
      return false;
    }
    partialVoices = names;
    return true;
  }

  /**
   * Returns the current engine's installed voice called {@code name}, or null if it has none. The
   * engine's voices are kept from the last time they were needed, as listing them is slow, and
   * listed again only if the voice isn't there, as it may have been installed since. A voice still
   * missing after that isn't looked for again until the engine changes, or the voices are listed
   * again in the background and have it. Call with {@link #ttsLock}.
   */
  private @Nullable Voice findVoice(String name) {
    if (name.isEmpty() || name.equals(missingVoice)) {
      return null;
    }
    boolean listed = false;
    if (engineVoices == null) {
      listEngineVoices();
      listed = true;
    }
    Voice voice = findVoice(engineVoices, name);
    if (voice == null && !listed) {
      listEngineVoices();
      voice = findVoice(engineVoices, name);
    }
    if (voice == null) {
      LogUtils.w(TAG, "Voice %s is not installed", name);
      missingVoice = name;
    }
    return voice;
  }

  /** Returns the voice called {@code name} in {@code voices}, unless it needs downloading. */
  private static @Nullable Voice findVoice(@Nullable Set<Voice> voices, String name) {
    if (voices != null) {
      for (Voice voice : voices) {
        if (voice != null && name.equals(voice.getName())) {
          Set<String> features = voice.getFeatures();
          boolean installed =
              features == null
                  || !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED);
          return installed ? voice : null;
        }
      }
    }
    return null;
  }

  private Locale getUsedLocale() {
    synchronized (ttsLock) {
      return cachedTtsLocale;
    }
  }

  private final PlaybackStateListener playbackStateListener =
      new PlaybackStateListener() {
        @Override
        public void onStateChanged(@Nullable String utteranceId, int state) {
          if ((state == SpeechCachePlayer.STATE_START)) {
            utteranceProgressCallback.onStart(utteranceId);
          } else if (state == SpeechCachePlayer.STATE_READY) {
            utteranceProgressCallback.onAudioCacheAvailable(utteranceId);
          } else if (state == SpeechCachePlayer.STATE_COMPLETED) {
            // Consume the speeches with queue_MODE_ADD.
            List<SpeakRequest> suspendQueueCopy = new ArrayList<>(suspendQueue);
            suspendQueue.clear();
            for (SpeakRequest speakRequest : suspendQueueCopy) {
              LogUtils.d(TAG, "consume suspend queue speakRequest= %s: ", speakRequest);
              mHandler.post(() -> speakSuspended(speakRequest));
            }
            mHandler.onUtteranceCompleted(utteranceId, /* success= */ true);
          } else if (state == SpeechCachePlayer.STATE_STOPPED) {
            mHandler.onUtteranceCompleted(utteranceId, /* success= */ false);
          }
        }
      };

  private final List<SpeakRequest> suspendQueue = Collections.synchronizedList(new ArrayList<>());

  /**
   * Speaks a request that waited for cached speech, under its own utterance ID, so that its own
   * start and end are reported. One the engine can't take is reported interrupted.
   */
  private void speakSuspended(SpeakRequest request) {
    if (isReady()) {
      // The bundle carries the parameters of a language the engine isn't set to, so the engine's
      // language isn't set here, on the main thread.
      if (ttsSpeak(request.text, request.queueMode, request.bundle, request.utteranceId)
          == TextToSpeech.SUCCESS) {
        return;
      }
    }
    utteranceProgressCallback.onStop(request.utteranceId, true);
  }

  /**
   * Speaks the text with cache if possible, otherwiase fallback to {@link
   * TextToSpeech#speak(CharSequence, int, Bundle, String)}} and drop the suspend queue if needed.
   * If the queue mode is {@link TextToSpeech#QUEUE_ADD} and the cache is speaking, the speech will
   * be added to the {@link #suspendQueue} and speaks until the cache is spoken completed.
   *
   * @param utteranceId the id to know status of the utterance when the callback is called.
   * @param text the text to speak
   * @param queueMode The queue mode to use.
   * @param locale the locale to use
   * @param bundle The bundle to use.
   * @return The result of speaking the text.
   */
  private int speakWithCacheOrTts(
      String utteranceId, CharSequence text, int queueMode, Locale locale, Bundle bundle) {
    if (heldUtteranceId != null) {
      if (resumeHeldSpeech(utteranceId, text)) {
        return TextToSpeech.SUCCESS;
      }
      // New speech ends a pause.
      dropHeldSpeech();
    }
    if (utteranceId != null) {
      utteranceTexts.put(utteranceId, text);
    }
    SpeechCacheManager speechCacheManager = LineBreaks.isBlank(text) ? null : usableSpeechCache();
    if (speechCacheManager == null) {
      return speakInChunks(text, queueMode, bundle, utteranceId, locale);
    }

    if (speechCacheManager.isSpeaking()) {
      if (queueMode == TextToSpeech.QUEUE_ADD) {
        LogUtils.d(TAG, "speakWithCacheOrTts -- speaking cache, play %s later", utteranceId);
        SpeakRequest speakRequest = new SpeakRequest(locale, text, queueMode, bundle, utteranceId);
        suspendQueue.add(speakRequest);
        return TextToSpeech.SUCCESS;
      }
      LogUtils.d(
          TAG,
          "speaking cache, speak %s now and clean queue size %s: ",
          utteranceId,
          suspendQueue.size());
      notifyInterruptedForSuspendQueue();
    }
    if (usageOf(bundle) != null) {
      // Text with an audio usage of its own, such as the caller of a call, isn't played from the
      // cache, whose player has the usage of SandFly's speech. It still stops the cached speech.
      if (queueMode != TextToSpeech.QUEUE_ADD) {
        speechCacheManager.stopSpeaking();
      }
    } else if (speechCacheManager.speakWithSpeechCachePlayer(
        utteranceId, queueMode, text, bundle, playbackStateListener, locale)) {
      engineRequests.incrementAndGet();
      tts.speak("", SPEECH_FLUSH_ALL, null);
      return TextToSpeech.SUCCESS;
    }
    LogUtils.d(TAG, "tts.speak, utteranceId =" + utteranceId);
    return speakInChunks(text, queueMode, bundle, utteranceId, locale);
  }

  /** Marks the utterance ID of one piece of a split utterance. */
  private static final String CHUNK_ID_SEPARATOR = "#chunk";

  /** One queued piece of a split utterance, by its own utterance ID. */
  private record SpeechChunk(String utteranceId, int offset, boolean first, boolean last) {}

  private final Map<String, SpeechChunk> speechChunks = new ConcurrentHashMap<>();

  /** Estimates progress through speech from engines that report no word positions. */
  private final SpeechProgressEstimator progressEstimator = new SpeechProgressEstimator();

  /** The rate of the speech being sent, for {@link #progressEstimator}. */
  private volatile float requestRate = 1f;

  /**
   * Reports an estimate of how far the speaking utterance has got, as a word range, so that paused
   * speech resumes near where it stopped. Does nothing when the engine reports word positions
   * itself, or the speech was sent in pieces, which report their own progress. Call this on the
   * thread that handles utterance callbacks, just before saving the speech to resume.
   */
  public void reportEstimatedProgress() {
    String utteranceId = progressEstimator.currentUtteranceId();
    int offset = progressEstimator.estimateResumeOffset(SystemClock.uptimeMillis());
    // Held speech that resumed is reported from where it resumed, not the start of its text.
    @Nullable Integer resumedAt = utteranceId == null ? null : resumeOffsets.get(utteranceId);
    if (resumedAt != null) {
      offset -= resumedAt;
    }
    if (utteranceId != null && offset > 0) {
      handleUtteranceRangeStarted(utteranceId, offset, offset);
    }
  }

  /**
   * Speaks long text as pieces of a sentence or phrase, so a later utterance can interrupt it
   * quickly. See {@link SpeechChunker}. The pieces report progress as the one original utterance:
   * see {@link #toOriginal}. The {@link #PREF_SPEAK_IN_PHRASES_KEY} setting turns this off. With
   * it off, text of {@link TextToSpeech#getMaxSpeechInputLength()} characters or more is still
   * sent in pieces, as engines reject it. Text can grow past that after {@link
   * FeedbackProcessingUtils#splitLongText}, as when punctuation names are written in.
   */
  private int speakInChunks(
      CharSequence text, int queueMode, Bundle bundle, String utteranceId, Locale locale) {
    Locale chunkLocale = locale == null ? Locale.getDefault() : locale;
    List<Integer> starts =
        utteranceId != null && speaksInPhrases()
            ? SpeechChunker.chunkStarts(text, chunkLocale)
            : SpeechChunker.limitStarts(
                text, chunkLocale, TextToSpeech.getMaxSpeechInputLength() - 1);
    if (starts.size() <= 1) {
      if (utteranceId != null) {
        progressEstimator.onQueued(utteranceId, text, requestRate, ttsEngine);
      }
      return ttsSpeak(text, queueMode, bundle, utteranceId);
    }
    if (utteranceId == null) {
      for (int i = 0; i < starts.size(); i++) {
        int end = i == starts.size() - 1 ? text.length() : starts.get(i + 1);
        int result =
            ttsSpeak(
                text.subSequence(starts.get(i), end), i == 0 ? queueMode : QUEUE_ADD, bundle, null);
        if (result != TextToSpeech.SUCCESS) {
          return result;
        }
      }
      return TextToSpeech.SUCCESS;
    }
    for (int i = 0; i < starts.size(); i++) {
      int start = starts.get(i);
      boolean last = i == starts.size() - 1;
      int end = last ? text.length() : starts.get(i + 1);
      String chunkId = utteranceId + CHUNK_ID_SEPARATOR + i;
      speechChunks.put(chunkId, new SpeechChunk(utteranceId, start, i == 0, last));
      int result =
          ttsSpeak(text.subSequence(start, end), i == 0 ? queueMode : QUEUE_ADD, bundle, chunkId);
      if (result != TextToSpeech.SUCCESS) {
        speechChunks.remove(chunkId);
        if (i == 0) {
          return result;
        }
        // Finish the utterance with the pieces that were queued.
        String previousId = utteranceId + CHUNK_ID_SEPARATOR + (i - 1);
        SpeechChunk previous = speechChunks.get(previousId);
        if (previous != null) {
          speechChunks.put(
              previousId, new SpeechChunk(utteranceId, previous.offset(), previous.first(), true));
        }
        break;
      }
    }
    LogUtils.d(TAG, "speakInChunks: %s in %d pieces", utteranceId, starts.size());
    return TextToSpeech.SUCCESS;
  }

  /**
   * Speaks text with the engine, through {@link LowLatencyAudio} if the setting is on and it can.
   * Then the engine synthesizes the speech and Backtalk plays it, so that it reaches the speaker
   * sooner than the engine's own playback.
   */
  private int ttsSpeak(
      CharSequence text, int queueMode, Bundle bundle, @Nullable String utteranceId) {
    boolean prefersNewerModel =
        VoiceProfiles.isProfileActive()
            ? profilePrefersNewerGoogleVoiceModel
            : preferNewerGoogleVoiceModel;
    boolean useNewerGoogleModel =
        prefersNewerModel && Objects.equals(ttsEngine, PACKAGE_GOOGLE_TTS);
    if (utteranceId != null && LineBreaks.isBlank(text)) {
      if (queueMode != QUEUE_ADD) {
        LowLatencyAudio.stopAllStreams();
      }
      return engineSilence(queueMode, bundle, utteranceId);
    }
    @Nullable LowLatencyAudio player = lowLatencyPlayer(usageOf(bundle), useNewerGoogleModel);
    if (player == null || utteranceId == null || TextUtils.isEmpty(text)) {
      return engineSpeak(text, queueMode, withRateBoost(bundle), utteranceId);
    }
    float boost = rateBoost;
    watchForEngineHang(queueMode, utteranceId);
    if (queueMode != QUEUE_ADD) {
      // The engine flushes its own queue for this queue mode. Every player, since the player for
      // speech changes with the speech volume setting.
      LowLatencyAudio.stopAllStreams();
    }
    // In the newer Google mode, and with the rate boosted, longer speech is made at the pace it
    // plays, since the engine's own playback is slower than SandFly's. See
    // synthesizeAtPlaybackPace.
    boolean madeWithoutPlaying =
        text.length() <= MAX_UNPLAYED_CHARS || useNewerGoogleModel || boost > 1f;
    // The rate and pitch the engine makes the speech at, and how SandFly changes it from there.
    int engineRate = (int) floatParam(bundle, SpeechParam.RATE, 100f);
    int enginePitch = (int) floatParam(bundle, SpeechParam.PITCH, 100f);
    float streamSpeed = 1f;
    float streamPitch = 1f;
    if (useNewerGoogleModel && needsGoogleSpeechAdjustment(bundle)) {
      // The engine is no faster than its own top rate.
      if (engineRate > GOOGLE_NEWER_MODEL_MAX_RATE) {
        streamSpeed =
            (float) Math.min(engineRate, GOOGLE_MAX_RATE) / GOOGLE_NEWER_MODEL_MAX_RATE;
        engineRate = GOOGLE_NEWER_MODEL_MAX_RATE;
      }
      streamPitch = enginePitch / 100f;
      enginePitch = 100;
    }
    streamSpeed = SpeechRateBoost.streamSpeed(streamSpeed, boost);
    LowLatencyAudio.SpeechStream stream =
        player.openStream(
            utteranceId,
            floatParam(bundle, SpeechParam.VOLUME, 1f),
            floatParam(bundle, Engine.KEY_PARAM_PAN, 0f),
            equalizerValues,
            hasLetterOrDigit(text),
            lowLatencyListener,
            streamSpeed,
            streamPitch);
    lowLatencyStreams.put(utteranceId, stream);
    lowLatencyRequests.put(
        utteranceId, new LowLatencyRequest(text, bundle, speechGeneration.get()));
    // A flush makes the engine drop queued pieces without a callback, so their finished streams
    // would stay. They are kept for a while, so that late callbacks are still ignored.
    if (lowLatencyStreams.size() > MAX_LOW_LATENCY_STREAMS) {
      lowLatencyStreams.entrySet().removeIf(
          entry -> {
            if (!entry.getValue().isFinished()) {
              return false;
            }
            lowLatencyRequests.remove(entry.getKey());
            return true;
          });
    }
    int result;
    if (madeWithoutPlaying) {
      // The engine only makes the speech, and Backtalk plays the copy of its audio that Android
      // gives it, so that the audio is played once rather than twice. Volume and pan are Backtalk's
      // to apply.
      Bundle unplayed = new Bundle(bundle);
      unplayed.putFloat(SpeechParam.VOLUME, 1f);
      unplayed.putFloat(Engine.KEY_PARAM_PAN, 0f);
      if (streamSpeed != 1f || streamPitch != 1f) {
        unplayed.putInt(SpeechParam.RATE, engineRate);
        unplayed.putInt(SpeechParam.PITCH, enginePitch);
      }
      if (queueMode != QUEUE_ADD && !engineStoppedAndIdle()) {
        // Making speech has no queue mode: it always waits for the engine's earlier speech. An
        // engine stopped with nothing given to it since, as by the interrupt before this speech,
        // has none.
        stopEngine();
      }
      engineRequests.incrementAndGet();
      // Text with no letters or digits, such as a line break, may have no audio at all, which
      // leaves nothing to say again.
      if (hasLetterOrDigit(text)) {
        unplayedByEngine.add(utteranceId);
      }
      result =
          text.length() > MAX_UNPLAYED_CHARS
                  && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R
              ? synthesizeAtPlaybackPace(text, unplayed, utteranceId, stream)
              : synthesizeToDiscard(text, unplayed, utteranceId);
      if (result != TextToSpeech.SUCCESS) {
        unplayedByEngine.remove(utteranceId);
      }
    } else {
      // The engine speaks as usual but at no volume, and Backtalk plays the copy of its audio.
      Bundle silent = new Bundle(bundle);
      silent.putFloat(SpeechParam.VOLUME, 0f);
      result = engineSpeak(text, queueMode, silent, utteranceId);
    }
    if (result != TextToSpeech.SUCCESS) {
      stream.discard();
      lowLatencyStreams.remove(utteranceId);
      lowLatencyRequests.remove(utteranceId);
      return engineSpeak(text, queueMode, withRateBoost(bundle), utteranceId);
    }
    return result;
  }

  /**
   * {@code bundle} for speech the engine plays itself, with its rate times the speech rate boost,
   * up to the engine's highest rate, since that speech isn't sped up by SandFly.
   */
  private Bundle withRateBoost(Bundle bundle) {
    float boost = rateBoost;
    if (!(boost > 1f) || !bundle.containsKey(SpeechParam.RATE)) {
      return bundle;
    }
    int rate = (int) floatParam(bundle, SpeechParam.RATE, 100f);
    Bundle boosted = new Bundle(bundle);
    boosted.putInt(
        SpeechParam.RATE,
        SpeechRateBoost.engineRate(rate, boost, SpeechRateBoost.maxEngineRate(ttsEngine)));
    return boosted;
  }

  /**
   * Whether SandFly makes this speech with Google's engine at a lower rate or the normal pitch, and
   * changes its speed and pitch itself. Google's engine uses its newer voice model only up to
   * {@link #GOOGLE_NEWER_MODEL_MAX_RATE} and at the normal pitch, and an older one otherwise.
   */
  private static boolean needsGoogleSpeechAdjustment(Bundle bundle) {
    return bundle.containsKey(SpeechParam.RATE)
        && bundle.containsKey(SpeechParam.PITCH)
        && ((int) floatParam(bundle, SpeechParam.RATE, 100f) > GOOGLE_NEWER_MODEL_MAX_RATE
            || (int) floatParam(bundle, SpeechParam.PITCH, 100f) != 100);
  }

  /**
   * Has the engine make speech into a pipe that is read only as fast as {@code stream} plays, and
   * returns the engine's result. The engine waits while the pipe is full, so its copy of the audio,
   * which {@code stream} plays, comes at the pace of playback rather than all at once.
   */
  @RequiresApi(android.os.Build.VERSION_CODES.R)
  private int synthesizeAtPlaybackPace(
      CharSequence text, Bundle params, String utteranceId, LowLatencyAudio.SpeechStream stream) {
    ParcelFileDescriptor[] pipe;
    try {
      pipe = ParcelFileDescriptor.createPipe();
    } catch (IOException e) {
      LogUtils.w(TAG, "Couldn't make a pipe: %s", e.toString());
      return TextToSpeech.ERROR;
    }
    if (pacedUtterances.size() >= MAX_PACED_UTTERANCES) {
      // Only ones whose engine never called back again are left.
      pacedUtterances.clear();
    }
    pacedUtterances.add(utteranceId);
    int result;
    try {
      result = tts.synthesizeToFile(text, params, pipe[1], utteranceId);
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "Couldn't make speech into a pipe: %s", e.toString());
      result = TextToSpeech.ERROR;
    } finally {
      // The engine has its own copy, which it closes when it finishes.
      closeQuietly(pipe[1]);
    }
    if (result != TextToSpeech.SUCCESS) {
      pacedUtterances.remove(utteranceId);
      closeQuietly(pipe[0]);
      return result;
    }
    stream.pace();
    PACING_EXECUTOR.execute(
        () -> {
          if (drainAtPlaybackPace(pipe[0], stream)) {
            mHandler.post(() -> endPacedSpeech(utteranceId));
          }
        });
    return result;
  }

  /**
   * Ends paced speech at the engine's error for writing the end of its file, which a pipe can't
   * take, and returns whether it did. Other errors are handled as usual, once the speech has no
   * sound.
   */
  private boolean endsPacedSpeech(String utteranceId, int errorCode) {
    if (!pacedUtterances.contains(utteranceId)) {
      return false;
    }
    LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
    if (errorCode != TextToSpeech.ERROR_OUTPUT && (stream == null || !stream.hasSound())) {
      pacedUtterances.remove(utteranceId);
      return false;
    }
    endPacedSpeech(utteranceId);
    pacedUtterances.remove(utteranceId);
    return true;
  }

  /**
   * Ends the stream of paced speech whose engine has finished writing, and returns whether {@code
   * utteranceId} is paced speech, whose engine callbacks after this are to be ignored.
   */
  private boolean endPacedSpeech(String utteranceId) {
    if (!pacedUtterances.contains(utteranceId)) {
      return false;
    }
    LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
    if (stream != null && !stream.wasStalledWithoutSound() && !stream.isFinished()) {
      lowLatencyStreams.remove(utteranceId);
      stream.end();
    }
    return true;
  }

  /**
   * Reads and drops what the engine writes into {@code readEnd} while {@code stream} has less than
   * {@link #PACED_AHEAD_MS} to play, until the engine finishes or the stream ends. Closes {@code
   * readEnd}, which ends the engine's speech if it is still writing. Returns whether the engine
   * finished.
   */
  private static boolean drainAtPlaybackPace(
      ParcelFileDescriptor readEnd, LowLatencyAudio.SpeechStream stream) {
    byte[] buffer = new byte[PACED_READ_BYTES];
    StructPollfd poll = new StructPollfd();
    poll.fd = readEnd.getFileDescriptor();
    poll.events = (short) OsConstants.POLLIN;
    StructPollfd[] polls = {poll};
    // Closing the stream closes readEnd.
    try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(readEnd)) {
      while (!stream.isFinished()) {
        if (stream.queuedMs() >= PACED_AHEAD_MS) {
          SystemClock.sleep(PACE_CHECK_MS);
          continue;
        }
        poll.revents = 0;
        if (Os.poll(polls, (int) PACE_CHECK_MS) == 0) {
          continue;
        }
        if (in.read(buffer) < 0) {
          return true;
        }
      }
    } catch (IOException | ErrnoException | RuntimeException e) {
      LogUtils.w(TAG, "Stopped reading paced speech: %s", e.toString());
    }
    return false;
  }

  private static void closeQuietly(ParcelFileDescriptor descriptor) {
    try {
      descriptor.close();
    } catch (IOException | RuntimeException e) {
      // Closed already.
    }
  }

  /** Has the engine make speech into {@link #DISCARDED_AUDIO}, and returns the engine's result. */
  private int synthesizeToDiscard(CharSequence text, Bundle params, String utteranceId) {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
      @Nullable ParcelFileDescriptor descriptor = discardedAudioDescriptor;
      if (descriptor != null && !descriptor.getFileDescriptor().valid()) {
        // Taken by an engine in this process, which gets the same descriptor.
        closeDiscardedAudio();
        descriptor = null;
      }
      if (descriptor == null) {
        try {
          descriptor =
              ParcelFileDescriptor.open(DISCARDED_AUDIO, ParcelFileDescriptor.MODE_WRITE_ONLY);
          discardedAudioDescriptor = descriptor;
        } catch (IOException | RuntimeException e) {
          LogUtils.w(TAG, "Couldn't open %s: %s", DISCARDED_AUDIO, e.toString());
        }
      }
      if (descriptor != null) {
        return tts.synthesizeToFile(text, params, descriptor, utteranceId);
      }
    }
    return tts.synthesizeToFile(text, params, DISCARDED_AUDIO, utteranceId);
  }

  /** Closes {@link #discardedAudioDescriptor}, if open. */
  private void closeDiscardedAudio() {
    @Nullable ParcelFileDescriptor descriptor = discardedAudioDescriptor;
    discardedAudioDescriptor = null;
    if (descriptor != null) {
      try {
        descriptor.close();
      } catch (IOException | RuntimeException e) {
        // Closed already.
      }
    }
  }

  /** Whether {@code text} has a letter or a digit. */
  private static boolean hasLetterOrDigit(CharSequence text) {
    for (int i = 0; i < text.length(); i++) {
      if (Character.isLetterOrDigit(text.charAt(i))) {
        return true;
      }
    }
    return false;
  }

  /** Whether a call rings. */
  private boolean ringing() {
    return AudioModes.current(audioManager) == AudioManager.MODE_RINGTONE;
  }

  /** Whether a phone or voice call has the audio mode. */
  private boolean inCall() {
    int mode = AudioModes.current(audioManager);
    return mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION;
  }

  /**
   * Notes the time if the audio mode changed since it was last seen. A change that happened while
   * Backtalk wasn't looking counts from now.
   */
  private void checkAudioMode() {
    int mode = AudioModes.current(audioManager);
    if (mode != lastAudioMode) {
      boolean callEnded =
          (lastAudioMode == AudioManager.MODE_IN_CALL
                  || lastAudioMode == AudioManager.MODE_IN_COMMUNICATION)
              && mode == AudioManager.MODE_NORMAL;
      lastAudioMode = mode;
      // From Android 12, the player follows mode changes itself.
      if (callEnded && android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
        LowLatencyAudio.remakeTracks();
      }
      audioModeChangedAt = SystemClock.uptimeMillis();
    }
  }

  /** Whether the audio mode changed less than {@link #AUDIO_MODE_SETTLE_MS} ago. */
  private boolean audioModeSettling() {
    checkAudioMode();
    long changedAt = audioModeChangedAt;
    return changedAt != 0 && SystemClock.uptimeMillis() - changedAt < AUDIO_MODE_SETTLE_MS;
  }

  /**
   * The player for speech, or null if speech should play the usual way. {@code usage} is the audio
   * usage of one text with a volume of its own, or null for the speech volume.
   */
  private @Nullable LowLatencyAudio lowLatencyPlayer(
      @Nullable Integer usage, boolean useNewerGoogleModel) {
    // The newer Google mode needs SandFly to play the speech to adjust its rate or pitch.
    if ((!lowLatencyAudio && !useNewerGoogleModel)
        || LowLatencyAudio.isMicrophoneInUse()
        || inCall()
        // The usual way can't leave the earpiece, where Android keeps speech after a call and puts
        // it while a call rings; the player can. The ring starts the settling time, and the
        // player's route is decided only after the first speech of the ring, the caller, started.
        || (audioModeSettling() && !LowLatencyAudio.isAvoidingEarpiece() && !ringing())
        || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R
        || (ttsEngine != null && enginesWithoutFileAudio.contains(ttsEngine))
        || speaksWithoutLowLatency(ttsEngine)) {
      return null;
    }
    return LowLatencyAudio.get(context, speechAttributes(usage));
  }

  private AudioAttributes speechAttributes(@Nullable Integer usage) {
    return new AudioAttributes.Builder()
        .setUsage(usage != null ? usage : speechUsage(context))
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build();
  }

  /** Reads a number parameter, which can be a float or a string. */
  private static float floatParam(Bundle bundle, String key, float defaultValue) {
    Object value = bundle.get(key);
    if (value instanceof Number number) {
      return number.floatValue();
    }
    if (value instanceof String string) {
      try {
        return Float.parseFloat(string);
      } catch (NumberFormatException e) {
        return defaultValue;
      }
    }
    return defaultValue;
  }

  /**
   * Holds the low-latency speech playing now, and returns whether there was any. Speech that is
   * held already stays held.
   */
  private boolean holdLowLatencySpeech() {
    if (heldUtteranceId != null) {
      return true;
    }
    if (!lowLatencyAudio || (lowLatencyStreams.isEmpty() && lowLatencyRequests.isEmpty())) {
      return false;
    }
    // Whichever player has the speech, since the player for speech changes with the speech volume
    // setting. Got without making a player.
    @Nullable LowLatencyAudio player = null;
    @Nullable String head = null;
    for (LowLatencyAudio candidate : LowLatencyAudio.players()) {
      head = candidate.hold();
      if (head != null) {
        player = candidate;
        break;
      }
    }
    if (player == null || head == null) {
      return false;
    }
    heldPlayer = player;
    heldSinceMs = SystemClock.uptimeMillis();
    heldUtteranceId = parentUtteranceId(head);
    mHandler.removeCallbacks(dropHeldSpeech);
    mHandler.postDelayed(dropHeldSpeech, HELD_SPEECH_TIMEOUT_MS);
    LogUtils.d(TAG, "Holding speech of %s", heldUtteranceId);
    return true;
  }

  /**
   * Keeps held speech held until speech resumes, for the pause gesture, and returns whether there is
   * any.
   */
  public boolean keepHeldSpeech() {
    mHandler.removeCallbacks(dropHeldSpeech);
    return heldUtteranceId != null;
  }

  /**
   * Carries on held speech from exactly where it stopped, if {@code utteranceId} is the held
   * utterance and {@code text} is the rest of its text, as Backtalk resumes it. Returns whether it
   * did.
   */
  private boolean resumeHeldSpeech(@Nullable String utteranceId, CharSequence text) {
    @Nullable String held = heldUtteranceId;
    @Nullable CharSequence fullText = held == null ? null : utteranceTexts.get(held);
    if (held == null
        || !held.equals(utteranceId)
        || fullText == null
        || !fullText.toString().endsWith(text.toString())) {
      return false;
    }
    int offset = fullText.length() - text.length();
    // Word positions are reported from the start of the rest of the text, which Backtalk now holds.
    // Pieces are already moved by the offset of any earlier resume.
    @Nullable Integer earlier = resumeOffsets.put(held, offset);
    int moved = offset - (earlier == null ? 0 : earlier);
    for (Map.Entry<String, SpeechChunk> entry : speechChunks.entrySet()) {
      SpeechChunk chunk = entry.getValue();
      if (held.equals(chunk.utteranceId())) {
        entry.setValue(
            new SpeechChunk(held, chunk.offset() - moved, chunk.first(), chunk.last()));
      }
    }
    // The pause is not speaking time, for the speed learned from this utterance.
    progressEstimator.onPaused(held, SystemClock.uptimeMillis() - heldSinceMs);
    mHandler.removeCallbacks(dropHeldSpeech);
    heldUtteranceId = null;
    @Nullable LowLatencyAudio player = heldPlayer;
    heldPlayer = null;
    if (player != null) {
      player.resume();
    }
    LogUtils.d(TAG, "Resuming held speech of %s from %d", held, offset);
    return true;
  }

  /** Drops held speech, and stops the engine making the rest of it. */
  private void dropHeldSpeech() {
    mHandler.removeCallbacks(dropHeldSpeech);
    if (heldUtteranceId == null) {
      return;
    }
    LogUtils.d(TAG, "Dropping held speech of %s", heldUtteranceId);
    heldUtteranceId = null;
    @Nullable LowLatencyAudio player = heldPlayer;
    heldPlayer = null;
    if (player != null) {
      // Stopping its streams ends the hold, even if the player for speech has changed since.
      player.stopStreams();
    }
    stopLowLatencySpeech();
    try {
      // Stopping rather than speaking nothing, which would queue ahead of new speech.
      stopEngine();
      unfinishedUtterances.clear();
    } catch (Exception e) {
      // Not speaking.
    }
  }

  private static String parentUtteranceId(String utteranceId) {
    int separator = utteranceId.indexOf(CHUNK_ID_SEPARATOR);
    return separator < 0 ? utteranceId : utteranceId.substring(0, separator);
  }

  /**
   * Speaks the usual way from now on, rather than through {@link LowLatencyAudio}, until the
   * setting is read again.
   */
  public void speakWithoutLowLatencyAudio() {
    if (lowLatencyAudio) {
      lowLatencyAudio = false;
      turnOffLowLatencyAudio();
    }
  }

  /** Stops the speech playing through {@link LowLatencyAudio}. */
  private void stopLowLatencySpeech() {
    // Speech the engine has finished making may still be playing, until it reports finishing.
    // Every player, since the player for speech changes with the speech volume setting.
    if (!lowLatencyStreams.isEmpty() || !lowLatencyRequests.isEmpty()) {
      LowLatencyAudio.stopAllStreams();
    }
  }

  /**
   * Stops low-latency speech and frees the players, for when the setting is turned off. Speech
   * playing reports that it stopped. Its streams stay in {@link #lowLatencyStreams}, finished, so
   * that the engine's own callbacks for it are ignored rather than reported a second time.
   */
  private void turnOffLowLatencyAudio() {
    dropHeldSpeech();
    stopHangCheck();
    unfinishedUtterances.clear();
    boolean speaking = !lowLatencyStreams.isEmpty();
    LowLatencyAudio.shutdownAll();
    if (speaking && tts != null) {
      try {
        // The engine is still making that speech, at no volume.
        stopEngine();
      } catch (Exception e) {
        // Not speaking.
      }
    }
  }

  /**
   * Stops all low-latency speech and frees the players, for when the engine goes away. Speech that
   * was waiting on the engine must not block the next.
   */
  private void releaseLowLatencyAudio() {
    mHandler.removeCallbacks(dropHeldSpeech);
    heldUtteranceId = null;
    heldPlayer = null;
    lowLatencyStreams.clear();
    lowLatencyRequests.clear();
    unplayedByEngine.clear();
    pacedUtterances.clear();
    respokenUtterances.clear();
    stalledInEngine.clear();
    stalledEnds.clear();
    stopHangCheck();
    unfinishedUtterances.clear();
    LowLatencyAudio.shutdownAll();
  }

  /** How many utterances in a row have ended without the engine giving them audio. */
  private int noAudioInARow = 0;

  /** How many utterances in a row without audio mean that the engine plays its own audio. */
  private static final int NO_AUDIO_IN_A_ROW_LIMIT = 3;

  /** Reports the progress of low-latency speech as it plays, as the engine would. */
  private final LowLatencyAudio.StreamListener lowLatencyListener =
      new LowLatencyAudio.StreamListener() {
        @Override
        public void onStarted(String id) {
          noAudioInARow = 0;
          utteranceProgressCallback.onStart(id);
        }

        @Override
        public void onRange(String id, int start, int end) {
          // Pieces of a split utterance have their starts moved instead.
          @Nullable Integer offset = id.contains(CHUNK_ID_SEPARATOR) ? null : resumeOffsets.get(id);
          if (offset != null) {
            start -= offset;
            end -= offset;
            if (end < 0) {
              return;
            }
          }
          utteranceProgressCallback.onRangeStart(id, start, end, /* frame= */ 0);
        }

        @Override
        public void onFinished(String id, boolean completed) {
          lowLatencyRequests.remove(id);
          unplayedByEngine.remove(id);
          if (completed) {
            utteranceProgressCallback.onDone(id);
          } else {
            utteranceProgressCallback.onStop(id, /* interrupted= */ true);
          }
        }

        @Override
        public void onSilent(String id) {
          // The engine applied the zero volume to its audio itself. Say it the usual way, and
          // speak the usual way with this engine from now on.
          mHandler.post(
              () -> {
                LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(id);
                speakAgainWithoutLowLatency(id, stream, /* engineAtFault= */ true);
              });
        }

        @Override
        public void onHoldFull(String id) {
          // The pause went on too long to keep all the speech. Resuming says it the usual way.
          mHandler.post(FailoverTextToSpeech.this::dropHeldSpeech);
        }

        @Override
        public void onStalled(String id) {
          mHandler.post(() -> onLowLatencyStalled(id));
        }

        @Override
        public void onEngineQuiet(String id) {
          // Any call to the engine unfreezes a frozen engine process, which then goes on making
          // the speech. The answer isn't needed.
          mHandler.post(FailoverTextToSpeech.this::askEngineIfSpeaking);
        }

        @Override
        public void onPlayedByEngine(String id) {
          // It was heard, so it is not said again. This engine speaks the usual way from now on,
          // which also applies the equalizer if the engine passes the audio session on.
          noAudioInARow = 0;
          lowLatencyRequests.remove(id);
          unplayedByEngine.remove(id);
          stopUsingLowLatencyAudio("it plays its own audio");
          utteranceProgressCallback.onDone(id);
        }

        @Override
        public void onPlayerFailed(String id) {
          // Say it the usual way. The player is not used again until it is made again, but the
          // engine is not at fault, so a new player may use low latency with it.
          mHandler.post(
              () ->
                  speakAgainWithoutLowLatency(id, /* stream= */ null, /* engineAtFault= */ false));
        }

        @Override
        public void onNoAudio(String id) {
          // The engine may play its own audio rather than give it to Backtalk, so it was heard
          // already. But an utterance with nothing to say, such as a pause, has no audio either, so
          // only several in a row mean that the engine plays its own. Then speak the usual way
          // with this engine from now on.
          noAudioInARow++;
          if (noAudioInARow >= NO_AUDIO_IN_A_ROW_LIMIT) {
            stopUsingLowLatencyAudio("no audio " + noAudioInARow + " times in a row");
          }
          if (unplayedByEngine.remove(id)) {
            // The engine made it without playing it, so nothing was heard: say it the usual way.
            mHandler.post(
                () ->
                    speakAgainWithoutLowLatency(
                        id, /* stream= */ null, /* engineAtFault= */ false));
            return;
          }
          lowLatencyRequests.remove(id);
          utteranceProgressCallback.onDone(id);
        }
      };

  /**
   * Starts waiting for the engine to respond to {@code utteranceId}, if the engine has nothing else
   * to do first, so it should respond at once.
   */
  private void watchForEngineHang(int queueMode, @Nullable String utteranceId) {
    if (utteranceId == null || !lowLatencyAudio) {
      return;
    }
    boolean idle = queueMode != QUEUE_ADD || unfinishedUtterances.isEmpty();
    long now = SystemClock.uptimeMillis();
    long keptSince = unansweredSpeech.onSpeech(now, queueMode != QUEUE_ADD);
    if (queueMode != QUEUE_ADD) {
      // The engine may never report on the speech this flushes, so the wait for it ends, and the
      // flushing speech starts its own, rather than inheriting how long the flushed speech waited.
      // After several flushes with no report, the wait goes on from the first of them.
      unfinishedUtterances.clear();
      engineQuietSince = keptSince;
      if (keptSince != 0) {
        engineQuietUtteranceId = utteranceId;
        scheduleHangCheck(unansweredSpeech.msUntilHang(now, keptSince, ENGINE_HANG_MS));
      }
    }
    unfinishedUtterances.add(utteranceId);
    if (idle && engineQuietSince == 0) {
      engineQuietUtteranceId = utteranceId;
      engineQuietSince = SystemClock.uptimeMillis();
      scheduleHangCheck(ENGINE_HANG_MS);
    }
  }

  /** Runs {@link #checkEngineHang} once, {@code delayMs} from now. */
  private void scheduleHangCheck(long delayMs) {
    mHandler.removeCallbacks(checkEngineHang);
    mHandler.postDelayed(checkEngineHang, delayMs);
  }

  /** Stops waiting for the engine to respond, as when it changes. */
  private void stopHangCheck() {
    mHandler.removeCallbacks(checkEngineHang);
    engineQuietSince = 0;
    unansweredSpeech.reset();
    hangProbe = null;
  }

  /** The question to the engine of whether it is speaking that {@link #checkEngineHang} waits on. */
  private @Nullable Future<Boolean> hangProbe;

  /** The engine {@link #hangProbe} asks. */
  private @Nullable TextToSpeech hangProbeTts;

  /** When {@link #hangProbe} was asked. */
  private long hangProbeAskedAt;

  /**
   * Returns how long after the engine was asked whether it is speaking, {@code waited} ms ago and
   * not answered yet, {@link #checkEngineHang} looks at the answer again, or 0 if not answering
   * counts as not speaking. An engine busy aborting stopped speech can be slow to answer, so one
   * that hasn't answered in {@link #ENGINE_PROBE_WAIT_MS} is not known to be speaking or not, and
   * is asked again later. One that still hasn't answered {@link #ENGINE_HANG_MS} after that is not
   * speaking.
   */
  @VisibleForTesting
  static long probeRecheckMs(long waited) {
    if (waited < ENGINE_PROBE_WAIT_MS) {
      return ENGINE_PROBE_WAIT_MS - waited;
    }
    long giveUpAt = ENGINE_PROBE_WAIT_MS + ENGINE_HANG_MS;
    return Math.max(0, giveUpAt - waited);
  }

  /**
   * Whether the engine says it is speaking, for {@link #checkEngineHang}, without waiting for the
   * answer on the main thread. Returns null while it isn't known, with the check scheduled again.
   * See {@link #probeRecheckMs}.
   */
  private @Nullable Boolean engineSpeakingForHangCheck(long now) {
    @Nullable Future<Boolean> probe = hangProbe;
    if (probe == null || hangProbeTts != tts) {
      probe = askEngineIfSpeaking();
      if (probe == null) {
        // Other engines that don't answer hold every thread to ask on, so it isn't known.
        hangProbe = null;
        scheduleHangCheck(ENGINE_HANG_MS);
        return null;
      }
      hangProbe = probe;
      hangProbeTts = tts;
      hangProbeAskedAt = now;
    }
    long waited = now - hangProbeAskedAt;
    if (!probe.isDone()) {
      long recheck = probeRecheckMs(waited);
      if (recheck > 0) {
        if (waited >= ENGINE_PROBE_WAIT_MS) {
          LogUtils.w(
              TAG,
              "TTS engine %s didn't say in %d ms whether it is speaking",
              ttsEngine,
              waited);
        }
        scheduleHangCheck(recheck);
        return null;
      }
      LogUtils.w(TAG, "TTS engine %s didn't say in %d ms whether it is speaking", ttsEngine, waited);
      hangProbe = null;
      return false;
    }
    hangProbe = null;
    try {
      // Answered already, so this doesn't wait.
      return probe.get();
    } catch (ExecutionException | CancellationException e) {
      return false;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    }
  }

  /**
   * Whether the engine says it is speaking, for any app. A hung engine, or one that doesn't answer
   * in {@link #ENGINE_PROBE_WAIT_MS}, says it is not. Called on the main thread.
   */
  private boolean isEngineSpeaking() {
    @Nullable Future<Boolean> probe = askEngineIfSpeaking();
    if (probe == null) {
      return false;
    }
    try {
      return probe.get(ENGINE_PROBE_WAIT_MS, TimeUnit.MILLISECONDS);
    } catch (TimeoutException e) {
      LogUtils.w(
          TAG,
          "TTS engine %s didn't say in %d ms whether it is speaking",
          ttsEngine,
          ENGINE_PROBE_WAIT_MS);
      return false;
    } catch (ExecutionException | CancellationException e) {
      return false;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    }
  }

  /** The last question to {@link #engineProbeTts} of whether it is speaking. Main thread only. */
  private @Nullable Future<Boolean> engineProbe;

  private @Nullable TextToSpeech engineProbeTts;

  /**
   * Asks the engine in use on another thread whether it is speaking, unless an earlier question to
   * it is still unanswered, and returns the answer to come. Returns null with no engine, or when
   * other engines hold up every thread. Called on the main thread.
   */
  private @Nullable Future<Boolean> askEngineIfSpeaking() {
    final @Nullable TextToSpeech engine = tts;
    if (engine == null) {
      return null;
    }
    @Nullable Future<Boolean> probe = engineProbe;
    if (probe != null && !probe.isDone() && engineProbeTts == engine) {
      return probe;
    }
    try {
      probe =
          ENGINE_PROBE.submit(
              () -> {
                try {
                  return engine.isSpeaking();
                } catch (Throwable t) {
                  return false;
                }
              });
    } catch (RejectedExecutionException e) {
      return null;
    }
    engineProbe = probe;
    engineProbeTts = engine;
    return probe;
  }

  /** Notes that the engine said something about {@code utteranceId}, so it is not hung. */
  private void engineResponded(String utteranceId, boolean finished) {
    engineQuietSince = 0;
    unansweredSpeech.reset();
    if (finished) {
      unfinishedUtterances.remove(utteranceId);
    }
  }

  /** Moves to another engine if the engine has said nothing about new speech in time. */
  private void checkEngineHang() {
    long since = engineQuietSince;
    if (since == 0 || tts == null || !lowLatencyAudio) {
      engineQuietSince = 0;
      hangProbe = null;
      return;
    }
    long now = SystemClock.uptimeMillis();
    long wait = unansweredSpeech.msUntilHang(now, since, ENGINE_HANG_MS);
    if (wait > 0) {
      scheduleHangCheck(wait);
      return;
    }
    long quiet = now - since;
    if (quiet < ENGINE_BUSY_HANG_MS) {
      @Nullable Boolean speaking = engineSpeakingForHangCheck(now);
      if (speaking == null) {
        // Checked again later.
        return;
      }
      if (speaking) {
        // Another app's speech with the same engine comes first.
        scheduleHangCheck(ENGINE_HANG_MS);
        return;
      }
    }
    checkAudioMode();
    long modeChangedAt = audioModeChangedAt;
    if (quiet < ENGINE_BUSY_HANG_MS
        && modeChangedAt != 0
        && modeChangedAt >= since - AUDIO_MODE_SETTLE_MS) {
      // The audio mode changed while the engine had the speech, such as when a call started, or
      // shortly before.
      scheduleHangCheck(ENGINE_HANG_MS);
      return;
    }
    LogUtils.e(TAG, "TTS engine %s said nothing for %d ms, so it is hung", ttsEngine, quiet);
    leaveHungEngine(engineQuietUtteranceId);
  }

  /** Moves to another engine if {@code engine}, which has not returned from a call, is in use. */
  private void onEngineStuck(EngineTextToSpeech engine) {
    if (engine != tts) {
      return;
    }
    LogUtils.e(TAG, "TTS engine %s doesn't return from a call, so it is hung", ttsEngine);
    // Reported as stopped, so that it holds up nothing.
    engine.dropWaitingSpeech();
    leaveHungEngine(/* hungUtteranceId= */ null);
  }

  private void leaveHungEngine(@Nullable String hungUtteranceId) {
    engineQuietSince = 0;
    unansweredSpeech.reset();
    hangProbe = null;
    unfinishedUtterances.clear();
    boolean lowLatency = hungUtteranceId != null && lowLatencyRequests.containsKey(hungUtteranceId);
    // Speech waiting on the hung engine stops, so that it holds up nothing.
    mHandler.removeCallbacks(dropHeldSpeech);
    heldUtteranceId = null;
    heldPlayer = null;
    lowLatencyStreams.clear();
    LowLatencyAudio.stopAllStreams();
    lowLatencyRequests.clear();
    unplayedByEngine.clear();
    pacedUtterances.clear();
    respokenUtterances.clear();
    stalledInEngine.clear();
    stalledEnds.clear();
    // Restarting the same engine does not help, since its process stays hung.
    ttsFailures = Math.max(ttsFailures, MAX_TTS_FAILURES - 1);
    attemptTtsFailover(ttsEngine);
    if (hungUtteranceId != null && !lowLatency) {
      utteranceProgressCallback.onError(hungUtteranceId);
    }
  }

  /** Speaks the usual way with the current engine from now on. */
  private void stopUsingLowLatencyAudio(String reason) {
    if (ttsEngine != null) {
      enginesWithoutFileAudio.add(ttsEngine);
    }
    // Logged at error level, so that it shows at the default log level: speech slows down from
    // here on, and the reason is needed to tell why.
    LogUtils.e(TAG, "Low-latency playback off for %s: %s", ttsEngine, reason);
  }

  /** Handles a low-latency utterance that got no audio in time. */
  private void onLowLatencyStalled(String id) {
    @Nullable Pair<StalledEnd, LowLatencyAudio.SpeechStream> ended = stalledEnds.remove(id);
    if (ended != null) {
      // The engine finished it already.
      endStalledSpeech(id, ended.second, ended.first);
      return;
    }
    LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(id);
    boolean speaking = isEngineSpeaking();
    if (stream != null && stream.wasStalledWithoutSound() && speaking) {
      // The engine is making it and may be playing it itself, so wait for it to finish.
      stalledInEngine.add(id);
      mHandler.postDelayed(() -> checkStalledInEngine(id), STALLED_CHECK_MS);
      return;
    }
    // Say it the usual way. Only an engine that is idle and still sends nothing is at fault: one
    // saying another app's speech, which shares it, or speech still ahead in its queue, just hasn't
    // come to this yet, and low latency stays on for it.
    speakAgainWithoutLowLatency(id, /* stream= */ null, /* engineAtFault= */ !speaking);
  }

  /** Says a stalled utterance again the usual way if its engine stopped making speech. */
  private void checkStalledInEngine(String id) {
    if (!stalledInEngine.contains(id)) {
      return;
    }
    if (isEngineSpeaking()) {
      mHandler.postDelayed(() -> checkStalledInEngine(id), STALLED_CHECK_MS);
      return;
    }
    stalledInEngine.remove(id);
    speakAgainWithoutLowLatency(id, /* stream= */ null, /* engineAtFault= */ true);
  }

  /**
   * Called on any thread when the engine ends a low-latency utterance that got no audio in time
   * after it started.
   */
  private void onStalledSpeechEnded(
      String id, LowLatencyAudio.SpeechStream stream, StalledEnd end) {
    mHandler.post(
        () -> {
          if (stalledInEngine.remove(id)) {
            endStalledSpeech(id, stream, end);
          } else {
            // Before the stall was handled.
            stalledEnds.put(id, Pair.create(end, stream));
          }
        });
  }

  /** Reports how the engine ended a stalled utterance, or says it again if nothing was heard. */
  private void endStalledSpeech(String id, LowLatencyAudio.SpeechStream stream, StalledEnd end) {
    lowLatencyStreams.remove(id);
    switch (end) {
      case DONE:
        if (stream.hadLateSound()) {
          // A slow engine, whose audio came after the stream was dropped.
          speakAgainWithoutLowLatency(id, /* stream= */ null, /* engineAtFault= */ false);
          return;
        }
        // The engine played it itself.
        lowLatencyListener.onPlayedByEngine(id);
        return;
      case STOPPED:
        lowLatencyRequests.remove(id);
        unplayedByEngine.remove(id);
        utteranceProgressCallback.onStop(id, /* interrupted= */ true);
        return;
      case FAILED:
        speakAgainWithoutLowLatency(id, /* stream= */ null, /* engineAtFault= */ true);
        return;
    }
  }

  /**
   * Says a low-latency utterance that failed again the usual way. If {@code engineAtFault}, the
   * engine speaks the usual way from now on.
   */
  private void speakAgainWithoutLowLatency(
      String utteranceId, LowLatencyAudio.@Nullable SpeechStream stream, boolean engineAtFault) {
    // A stream that stalled has left its player already.
    if (stream != null) {
      stream.discard();
    }
    lowLatencyStreams.remove(utteranceId);
    if (respokenUtterances.contains(utteranceId)) {
      // Said again already, after an earlier piece of its utterance.
      return;
    }
    if (engineAtFault) {
      stopUsingLowLatencyAudio(stream == null ? "no audio in time" : "engine error");
    } else {
      LogUtils.e(TAG, "Low-latency player failed, so %s is said the usual way", utteranceId);
    }
    @Nullable LowLatencyRequest request = lowLatencyRequests.remove(utteranceId);
    if (request == null || tts == null) {
      utteranceProgressCallback.onError(utteranceId);
      return;
    }
    long generation = request.generation();
    if (generation != speechGeneration.get()) {
      dropRespokenSpeech(List.of(utteranceId));
      return;
    }
    List<String> ids = new ArrayList<>();
    List<LowLatencyRequest> requests = new ArrayList<>();
    ids.add(utteranceId);
    requests.add(request);
    // The engine makes the later pieces of a split utterance before this piece's second try, which
    // is faster than they play, then plays the second try over them. So the later pieces that have
    // not started playing are said again the usual way too, after it.
    for (String next = nextPieceId(utteranceId); next != null; next = nextPieceId(next)) {
      LowLatencyAudio.@Nullable SpeechStream nextStream = lowLatencyStreams.get(next);
      @Nullable LowLatencyRequest nextRequest = lowLatencyRequests.get(next);
      if (nextStream == null || nextRequest == null || !nextStream.discardUnplayed()) {
        break;
      }
      lowLatencyStreams.remove(next);
      lowLatencyRequests.remove(next);
      unplayedByEngine.remove(next);
      ids.add(next);
      requests.add(nextRequest);
    }
    if (ids.size() > 1) {
      LogUtils.e(
          TAG, "%d later pieces of %s are said the usual way too", ids.size() - 1, utteranceId);
    }
    respokenUtterances.addAll(ids);
    mHandler.post(
        () -> {
          if (tts == null) {
            for (String id : ids) {
              respokenUtterances.remove(id);
              utteranceProgressCallback.onError(id);
            }
            return;
          }
          if (generation != speechGeneration.get()) {
            dropRespokenSpeech(ids);
            return;
          }
          // The silent first tries may still be in the engine, which would hold up the second tries
          // for as long as they take. Stop them, unless other speech waits in the engine too, which
          // stopping would lose.
          boolean onlyThese = ids.containsAll(unfinishedUtterances);
          if (onlyThese) {
            stopEngine();
            unfinishedUtterances.removeAll(ids);
          }
          for (int i = 0; i < ids.size(); i++) {
            LowLatencyRequest said = requests.get(i);
            engineSpeak(
                said.text(),
                QUEUE_ADD,
                withRateBoost(said.bundle()),
                RESPOKEN_ID_PREFIX + ids.get(i));
          }
        });
  }

  /**
   * Reports low-latency utterances as stopped rather than saying them again, since newer speech
   * flushed them or speech was stopped after they were given to the engine.
   */
  private void dropRespokenSpeech(List<String> ids) {
    LogUtils.d(TAG, "Not saying %s again: speech was replaced or stopped since", ids);
    for (String id : ids) {
      respokenUtterances.remove(id);
      unplayedByEngine.remove(id);
      utteranceProgressCallback.onStop(id, /* interrupted= */ true);
    }
  }

  /**
   * Returns the ID of the piece after {@code pieceId} in its split utterance, or {@code null} if
   * {@code pieceId} is not a piece. See {@link #speakInChunks}.
   */
  @VisibleForTesting
  static @Nullable String nextPieceId(String pieceId) {
    int at = pieceId.lastIndexOf(CHUNK_ID_SEPARATOR);
    if (at < 0) {
      return null;
    }
    int indexAt = at + CHUNK_ID_SEPARATOR.length();
    try {
      return pieceId.substring(0, indexAt) + (Integer.parseInt(pieceId.substring(indexAt)) + 1);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /** Whether {@code utteranceId} is the silent first try of an utterance said again. */
  private boolean isRespokenFirstTry(@Nullable String utteranceId) {
    return utteranceId != null && respokenUtterances.contains(utteranceId);
  }

  /**
   * Returns the ID to report the engine's callback for {@code utteranceId} under: the utterance's
   * own ID for its second try, said the usual way. See {@link #respokenUtterances}.
   */
  private @Nullable String reportedId(@Nullable String utteranceId, boolean finished) {
    if (utteranceId == null || !utteranceId.startsWith(RESPOKEN_ID_PREFIX)) {
      return utteranceId;
    }
    String original = utteranceId.substring(RESPOKEN_ID_PREFIX.length());
    if (finished) {
      respokenUtterances.remove(original);
    }
    return original;
  }

  /**
   * Sends the engine's callbacks for low-latency utterances to their streams, and the rest to
   * {@link #utteranceProgressCallback}.
   */
  private final UtteranceProgressListener lowLatencyRouter =
      new EngineTextToSpeech.ProgressListener() {
        @Override
        public void onStart(String utteranceId) {
          engineResponded(utteranceId, /* finished= */ false);
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ false);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null) {
            stream.engineStarted();
          } else {
            utteranceProgressCallback.onStart(reported);
          }
        }

        @Override
        public void onBeginSynthesis(
            String utteranceId, int sampleRateInHz, int audioFormat, int channelCount) {
          engineResponded(utteranceId, /* finished= */ false);
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ false);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null) {
            stream.begin(sampleRateInHz, audioFormat, channelCount);
          } else {
            utteranceProgressCallback.onBeginSynthesis(
                reported, sampleRateInHz, audioFormat, channelCount);
          }
        }

        @Override
        public void onAudioAvailable(String utteranceId, byte[] audio) {
          engineResponded(utteranceId, /* finished= */ false);
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ false);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null) {
            stream.write(audio);
          }
          utteranceProgressCallback.onAudioAvailable(reported, audio);
        }

        @Override
        public void onRangeStart(String utteranceId, int start, int end, int frame) {
          engineResponded(utteranceId, /* finished= */ false);
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ false);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null) {
            stream.range(start, end, frame);
          } else {
            utteranceProgressCallback.onRangeStart(reported, start, end, frame);
          }
        }

        @Override
        public void onDone(String utteranceId) {
          engineResponded(utteranceId, /* finished= */ true);
          if (endPacedSpeech(utteranceId)) {
            pacedUtterances.remove(utteranceId);
            return;
          }
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ true);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null && stream.wasStalledWithoutSound()) {
            // Kept in lowLatencyStreams until the stall is handled.
            onStalledSpeechEnded(utteranceId, stream, StalledEnd.DONE);
            return;
          }
          stream = lowLatencyStreams.remove(utteranceId);
          if (stream != null) {
            stream.end();
          } else {
            utteranceProgressCallback.onDone(reported);
          }
        }

        @Override
        public void onStop(String utteranceId, boolean interrupted) {
          engineResponded(utteranceId, /* finished= */ true);
          onStopped(utteranceId, interrupted);
        }

        @Override
        public void onDropped(String utteranceId) {
          // The engine hasn't answered, so the wait for it goes on.
          unfinishedUtterances.remove(utteranceId);
          onStopped(utteranceId, /* interrupted= */ false);
        }

        private void onStopped(String utteranceId, boolean interrupted) {
          pacedUtterances.remove(utteranceId);
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ true);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null && stream.wasStalledWithoutSound()) {
            // Kept in lowLatencyStreams until the stall is handled.
            onStalledSpeechEnded(utteranceId, stream, StalledEnd.STOPPED);
            return;
          }
          stream = lowLatencyStreams.remove(utteranceId);
          if (stream != null) {
            stream.stop();
          } else {
            utteranceProgressCallback.onStop(reported, interrupted);
          }
        }

        @Override
        public void onError(String utteranceId) {
          engineResponded(utteranceId, /* finished= */ true);
          if (endsPacedSpeech(utteranceId, TextToSpeech.ERROR_OUTPUT)) {
            return;
          }
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ true);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null && stream.wasStalledWithoutSound()) {
            // Kept in lowLatencyStreams until the stall is handled.
            onStalledSpeechEnded(utteranceId, stream, StalledEnd.FAILED);
            return;
          }
          stream = lowLatencyStreams.remove(utteranceId);
          if (stream != null) {
            // Not for speech that was stopped already, and reported so.
            if (!stream.isFinished()) {
              speakAgainWithoutLowLatency(utteranceId, stream, /* engineAtFault= */ true);
            }
          } else {
            utteranceProgressCallback.onError(reported);
          }
        }

        @Override
        public void onError(String utteranceId, int errorCode) {
          engineResponded(utteranceId, /* finished= */ true);
          if (endsPacedSpeech(utteranceId, errorCode)) {
            return;
          }
          if (isRespokenFirstTry(utteranceId)) {
            return;
          }
          String reported = reportedId(utteranceId, /* finished= */ true);
          LowLatencyAudio.@Nullable SpeechStream stream = lowLatencyStreams.get(utteranceId);
          if (stream != null && stream.wasStalledWithoutSound()) {
            // Kept in lowLatencyStreams until the stall is handled.
            onStalledSpeechEnded(utteranceId, stream, StalledEnd.FAILED);
            return;
          }
          stream = lowLatencyStreams.remove(utteranceId);
          if (stream != null) {
            // Not for speech that was stopped already, and reported so.
            if (!stream.isFinished()) {
              speakAgainWithoutLowLatency(utteranceId, stream, /* engineAtFault= */ true);
            }
          } else {
            utteranceProgressCallback.onError(reported, errorCode);
          }
        }
      };

  /**
   * Returns the piece for a split utterance's progress callback, or {@code null} if {@code
   * utteranceId} is not a piece. A piece of an utterance that already ended, by a stop or an error
   * on another piece, returns a piece with a {@code null} utterance ID, and its callback is dropped.
   */
  private @Nullable SpeechChunk toOriginal(@Nullable String utteranceId) {
    if (utteranceId == null || !utteranceId.contains(CHUNK_ID_SEPARATOR)) {
      return null;
    }
    SpeechChunk chunk = speechChunks.get(utteranceId);
    return chunk != null ? chunk : new SpeechChunk(null, 0, false, false);
  }

  /** Forgets every piece of {@code utteranceId}, once it has ended. */
  private void forgetChunks(String utteranceId) {
    String prefix = utteranceId + CHUNK_ID_SEPARATOR;
    speechChunks.keySet().removeIf(id -> id.startsWith(prefix));
  }

  private void notifyInterruptedForSuspendQueue() {
    List<SpeakRequest> suspendQueueCopy = new ArrayList<>(suspendQueue);
    suspendQueue.clear();
    LogUtils.d(TAG, "notifyInterruptedForSuspendQueue suspendQueueCopy = %s", suspendQueueCopy);
    suspendQueueCopy.forEach(
        speakRequest -> utteranceProgressCallback.onStop(speakRequest.utteranceId, true));
  }

  /**
   * Flushes the TextToSpeech queue for fast speech queueing, needed only on Android M.
   * REFERTO
   */
  private void ensureQueueFlush() {
    if (BuildVersionUtils.isM()) {
      engineRequests.incrementAndGet();
      tts.speak("", TextToSpeech.QUEUE_FLUSH, null, null);
    }
  }

  /**
   * Stops starting another engine if {@code engine} is the one in use, such as when switching to a
   * profile with another engine and back before it has started. Otherwise that engine would take
   * over once it started.
   */
  private void cancelEngineSwitchAwayFrom(@Nullable String engine) {
    if (tempTts == null || engine == null || !engine.equals(ttsEngine)
        || engine.equals(tempTtsEngine)) {
      return;
    }
    LogUtils.i(TAG, "Not switching to TTS engine %s, staying with %s", tempTtsEngine, engine);
    TextToSpeechUtils.attemptTtsShutdown(tempTts);
    tempTts = null;
    tempTtsEngine = null;
    // Its start-up callback is ignored.
    tempTtsGeneration++;
  }

  /**
   * Try to switch the TTS engine.
   *
   * @param engine The package name of the desired TTS engine
   */
  private void setTtsEngine(String engine, boolean resetFailures) {
    if (resetFailures) {
      ttsFailures = 0;
    }

    TextToSpeechUtils.attemptTtsShutdown(tempTts);

    LogUtils.logWithLimit(
        TAG, Log.INFO, ttsFailures, MAX_LOG_MESSAGES, "Switching to TTS engine: %s", engine);

    final int generation = ++tempTtsGeneration;
    tempTtsEngine = engine;
    tempTtsForVoiceProfile = switchingForVoiceProfile;
    tempTtsForSettingsProfile = switchingForSettingsProfile;
    if (switchingForVoiceProfile) {
      voiceProfileEngineWaitEnd = SystemClock.uptimeMillis() + MAX_VOICE_PROFILE_ENGINE_WAIT_MS;
    }
    tempTts =
        new EngineTextToSpeech(
            context,
            status -> mHandler.onTtsInitialized(status, generation),
            engine,
            this::onEngineStuck);
  }

  /**
   * Assumes the current engine has failed and attempts to start the next available engine.
   *
   * @param failedEngine The package name of the engine to switch from.
   */
  private void attemptTtsFailover(String failedEngine) {
    LogUtils.logWithLimit(
        TAG,
        Log.ERROR,
        ttsFailures,
        MAX_LOG_MESSAGES,
        "Attempting TTS failover from %s",
        failedEngine);

    ttsFailures++;

    // If there is only one installed engine, or if the current engine
    // hasn't failed enough times, just restart the current engine.
    if ((installedTtsEngines.size() <= 1) || (ttsFailures < MAX_TTS_FAILURES)) {
      setTtsEngine(failedEngine, false);
      return;
    }

    // Move the engine to the back of the list.
    if (failedEngine != null) {
      installedTtsEngines.remove(failedEngine);
      installedTtsEngines.addLast(failedEngine);
    }

    // Try to use the first available TTS engine.
    final String nextEngine = installedTtsEngines.getFirst();

    setTtsEngine(nextEngine, true);
  }

  /**
   * Handles TTS engine initialization.
   *
   * @param status The status returned by the TTS engine.
   */
  @SuppressWarnings("deprecation")
  private void handleTtsInitialized(int status, int generation) {
    if (generation != tempTtsGeneration) {
      LogUtils.v(TAG, "Ignoring init of an abandoned TTS engine");
      return;
    }
    if (tempTts == null) {
      LogUtils.e(TAG, "Attempted to initialize TTS more than once!");
      return;
    }

    final TextToSpeech tempTts = this.tempTts;
    final String tempTtsEngine = this.tempTtsEngine;

    this.tempTts = null;
    this.tempTtsEngine = null;

    if (status != TextToSpeech.SUCCESS) {
      synchronized (ttsLock) {
        cachedTtsLocale = null;
        unsupportedLocales.clear();
        engineVoices = null;
        voiceRelisting.onReplaced();
        partialVoices = null;
        missingVoice = null;
      }
      attemptTtsFailover(tempTtsEngine);
      return;
    }

    useEngine(
        tempTts, tempTtsEngine, tempTtsForVoiceProfile, tempTtsForSettingsProfile, /* voices= */ null);
  }

  /**
   * Makes a started engine the one in use.
   *
   * @param engine its package, or null to ask the engine
   * @param forVoiceProfile whether it is for a change of voice profile
   * @param voices its voices if already listed, or null
   */
  @SuppressWarnings("deprecation")
  private void useEngine(
      TextToSpeech newTts,
      @Nullable String engine,
      boolean forVoiceProfile,
      boolean forSettingsProfile,
      @Nullable Set<Voice> voices) {
    final Set<Voice> oldVoices;
    synchronized (ttsLock) {
      oldVoices = engineVoices;
      cachedTtsLocale = null;
      setOnEngine = null;
      unsupportedLocales.clear();
      engineVoices = voices;
      if (voices != null) {
        // Voices kept with a started engine are listed again by the first menu a minute later, so
        // that listing them doesn't compete with the engine's first speech.
        voiceRelisting.onListed(SystemClock.uptimeMillis());
      } else {
        voiceRelisting.onReplaced();
      }
      partialVoices = null;
      missingVoice = null;
      clearUnsetProfileVoice();
    }

    final boolean isSwitchingEngines = (tts != null);
    @Nullable String engineBefore = ttsEngine;

    if (isSwitchingEngines) {
      if (ttsEngine != null && !ttsEngine.equals(engine)) {
        previousEngine = ttsEngine;
      }
      retireEngine(tts, ttsEngine, oldVoices, engine);
    }
    // Speech from an engine that is gone never finishes, so it must not hold up the new engine's.
    mHandler.removeCallbacks(dropHeldSpeech);
    heldUtteranceId = null;
    heldPlayer = null;
    lowLatencyStreams.clear();
    lowLatencyRequests.clear();
    unplayedByEngine.clear();
    pacedUtterances.clear();
    respokenUtterances.clear();
    LowLatencyAudio.stopAllStreams();
    stopHangCheck();
    unfinishedUtterances.clear();
    engineRequestsAtStop = -1;

    tts = newTts;
    tts.setOnUtteranceProgressListener(lowLatencyRouter);

    if (engine == null) {
      ttsEngine = TextToSpeechCompatUtils.getCurrentEngine(tts);
    } else {
      ttsEngine = engine;
    }

    updateDefaultLocale();
    if (ttsEngine != null && !forVoiceProfile) {
      // A voice profile's engine speaks no text marked with a language.
      localeParams.prepare(ttsEngine);
    }

    applyAudioAttributes();

    LogUtils.i(TAG, "Switched to TTS engine: %s", engine);

    engineForVoiceProfile = forVoiceProfile;
    engineForSettingsProfile = forSettingsProfile;
    engineRestarted = isSwitchingEngines && ttsEngine != null && ttsEngine.equals(engineBefore);
    for (FailoverTtsListener mListener : listeners) {
      mListener.onTtsInitialized(isSwitchingEngines, engine);
    }
    updateWarmEngines();
  }

  /**
   * Adds a speech to the speech cache.
   *
   * @param text the text to be spoken
   * @param pitch the pitch of the utterance
   * @param rate the speech rate of the utterance
   * @param resultNotifier the callback to notify whether the speech cache is loaded or failed.
   * @param eventId the event id triggering this action, used for logging
   */
  void addSpeech(
      CharSequence text,
      LoadSpeechResultNotifier resultNotifier,
      float pitch,
      float rate,
      @Nullable EventId eventId) {
    if (!isReady()) {
      LogUtils.e(TAG, "addSpeech TTS is not ready: text=" + text);
      resultNotifier.onFinished(
          new SpeechInfo(text, /* utteranceId= */ null, /* locale= */ null, pitch, rate), false);
      return;
    }
    if (speechCacheManager == null) {
      return;
    }
    if (usableSpeechCache() == null) {
      // Nothing is cached while a voice profile is in use or the equalizer is set. Reported as a
      // failure, as when the engine isn't ready, so that it's cached again once the cache is used.
      resultNotifier.onFinished(
          new SpeechInfo(text, /* utteranceId= */ null, /* locale= */ null, pitch, rate), false);
      return;
    }
    Locale locale = null;
    if (text instanceof Spannable spannable) {
      TtsSpan[] ttsSpans = spannable.getSpans(0, text.length(), TtsSpan.class);
      if (ttsSpans.length > 0) {
        resultNotifier.onFinished(null, false);
        return;
      }
      LocaleSpan[] spans = spannable.getSpans(0, text.length(), LocaleSpan.class);
      if (spans.length > 1) {
        return;
      }
      if (spans.length == 1) {
        locale = localeToSpeak(spans[0].getLocale());
      }
    }
    if (locale == null) {
      locale = getUsedLocale();
    }

    Bundle bundle = new Bundle();
    float effectiveRate = rate * defaultRate;
    float effectivePitch = pitch * defaultPitch;
    bundle.putInt(FailoverTextToSpeech.SpeechParam.PITCH, (int) (effectivePitch * 100));
    bundle.putInt(FailoverTextToSpeech.SpeechParam.RATE, (int) (effectiveRate * 100));
    bundle.putFloat(FailoverTextToSpeech.SpeechParam.VOLUME, 1.0f);
    speechCacheManager.addSpeechCache(this, text, locale, resultNotifier, bundle, ttsEngine);
  }

  /**
   * Method that's called by TTS whenever an utterance starts.
   *
   * @param utteranceId The utteranceId from the onUtteranceStarted callback - we expect this to
   *     consist of UTTERANCE_ID_PREFIX followed by the utterance index.
   * @param delay The time in milliseconds elapsed between {@link
   *     UtteranceProgressListener#onStart(String)} invoked and the callback dispatched by {@link
   *     SpeechHandler}.
   */
  private void handleUtteranceStarted(String utteranceId, long delay) {
    for (FailoverTtsListener mListener : listeners) {
      mListener.onUtteranceStarted(utteranceId, delay);
    }
  }

  /**
   * Method that's called by TTS to update the range of utterance being spoken.
   *
   * @param utteranceId The utteranceId from the onUtteranceStarted callback - we expect this to
   *     consist of UTTERANCE_ID_PREFIX followed by the utterance index.
   * @param start The start index of the range in the utterance text.
   * @param end The end index of the range in the utterance text.
   */
  private void handleUtteranceRangeStarted(String utteranceId, int start, int end) {
    @Nullable TtsSpanText flattened = flattenedTexts.get(utteranceId);
    if (flattened != null) {
      int originalStart = flattened.toOriginal(start);
      end = end > start ? flattened.toOriginal(end - 1) + 1 : originalStart;
      start = originalStart;
    }
    for (FailoverTtsListener mListener : listeners) {
      mListener.onUtteranceRangeStarted(utteranceId, start, end);
    }
  }

  /**
   * Method that's called by TTS whenever an utterance is completed. Do common tasks and execute any
   * UtteranceCompleteActions associate with this utterance index (or an earlier index, in case one
   * was accidentally dropped).
   *
   * @param utteranceId The utteranceId from the onUtteranceCompleted callback - we expect this to
   *     consist of UTTERANCE_ID_PREFIX followed by the utterance index.
   * @param success {@code true} if the utterance was spoken successfully.
   */
  private void handleUtteranceCompleted(String utteranceId, boolean success) {
    if (success) {
      ttsFailures = 0;
    }
    allowDeviceSleep(utteranceId);
    flattenedTexts.remove(utteranceId);
    // The time Bluetooth devices are kept awake, and Audio output's routing with the screen off,
    // counts from the end of speech.
    OwnAudio.noteAudio();
    BluetoothKeepAwake.noteAudio();
    for (FailoverTtsListener mListener : listeners) {
      mListener.onUtteranceCompleted(utteranceId, success);
    }
  }

  /**
   * Handles media state changes.
   *
   * @param action The current media state.
   */
  private void handleMediaStateChanged(String action) {
    if (Intent.ACTION_MEDIA_UNMOUNTED.equals(action)) {
      if (!TextUtils.equals(systemTtsEngine, ttsEngine)) {
        // Temporarily switch to the system TTS engine.
        LogUtils.v(TAG, "Saw media unmount");
        setTtsEngine(systemTtsEngine, true);
      }
    }

    if (Intent.ACTION_MEDIA_MOUNTED.equals(action)) {
      final String targetEngine = getTargetEngine();
      if (!TextUtils.equals(targetEngine, ttsEngine)) {
        // Try to switch back to the preferred or default engine.
        LogUtils.v(TAG, "Saw media mount");
        setTtsEngine(targetEngine, true);
      }
    }
  }

  private void applyAudioAttributes() {
    if (tts == null) {
      return;
    }
    tts.setAudioAttributes(attributesFor(speechUsage(context)));
  }

  private AudioAttributes attributesFor(int usage) {
    return CapturePolicy.applyTo(
            new AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .setFlags(AudioAttributes.FLAG_LOW_LATENCY),
            SharedPreferencesUtils.getSharedPreferences(context))
        .build();
  }

  private @Nullable String getTargetEngine() {
    String beforeUnlock = beforeUnlockEngine();
    if (beforeUnlock != null) {
      return beforeUnlock;
    }
    VoiceProfile profile = VoiceProfiles.active();
    return engineToUse(profile != null ? profile.engine() : preferredTtsEngine);
  }

  /**
   * Returns the engine set for before the first unlock if the user hasn't unlocked the device yet
   * and the engine can run, or null.
   */
  private @Nullable String beforeUnlockEngine() {
    if (!BeforeUnlockSpeech.isBeforeFirstUnlock(context)) {
      return null;
    }
    return BeforeUnlockSpeech.engine(
        SharedPreferencesUtils.getSharedPreferences(context),
        /* beforeFirstUnlock= */ true,
        installedTtsEngines);
  }

  /** Returns {@code preferred} if it is installed, otherwise the system's default engine. */
  private @Nullable String engineToUse(@Nullable String preferred) {
    return (preferred != null && installedTtsEngines.contains(preferred))
        ? preferred
        : defaultTtsEngine;
  }

  /**
   * Returns the engines to keep started: those of the voice profiles with {@link
   * VoiceProfiles#KEEP_STARTED} on, and the engine used before the one in use, if keeping it is on,
   * the screen is on, and a voice profile or SandFly default uses it.
   */
  private Set<String> voiceProfileEngines() {
    Set<String> targets = new HashSet<>();
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    List<String> ids = VoiceProfiles.ids(prefs);
    for (String id : ids) {
      if (VoiceProfiles.keepsEngineStarted(prefs, id)) {
        String engine = engineToUse(VoiceProfiles.read(prefs, id).engine());
        if (engine != null) {
          targets.add(engine);
        }
      }
    }
    if (!keepPreviousEngine || !screenOn || previousEngine == null || ids.isEmpty()) {
      return targets;
    }
    boolean used = previousEngine.equals(engineToUse(preferredTtsEngine));
    for (String id : ids) {
      used |= previousEngine.equals(engineToUse(VoiceProfiles.read(prefs, id).engine()));
    }
    if (used) {
      targets.add(previousEngine);
    }
    return targets;
  }

  /**
   * Starts the engine of {@link #voiceProfileEngines} unless it is the one in use, and shuts down
   * the others kept started.
   */
  private void updateWarmEngines() {
    if (tts == null) {
      // The first engine starts on its own.
      return;
    }
    Set<String> targets = voiceProfileEngines();
    targets.remove(ttsEngine);
    targets.remove(tempTtsEngine);
    for (String engine : new ArrayList<>(warmEngines.keySet())) {
      if (!targets.contains(engine)) {
        dropWarmEngine(engine);
      } else if (warmEnginesReady.contains(engine) && !isConnected(warmEngines.get(engine))) {
        // Started again below.
        LogUtils.w(TAG, "TTS engine for voice profiles stopped: %s", engine);
        dropWarmEngine(engine);
      }
    }
    for (String engine : targets) {
      if (!warmEngines.containsKey(engine)) {
        LogUtils.i(TAG, "Starting TTS engine for voice profiles: %s", engine);
        TextToSpeech[] started = new TextToSpeech[1];
        started[0] =
            new EngineTextToSpeech(
                context,
                status -> mHandler.post(() -> handleWarmEngineStarted(engine, started[0], status)),
                engine,
                this::onEngineStuck);
        warmEngines.put(engine, started[0]);
      }
    }
  }

  private void dropWarmEngine(String engine) {
    TextToSpeechUtils.attemptTtsShutdown(warmEngines.remove(engine));
    warmEnginesReady.remove(engine);
    warmEngineVoices.remove(engine);
  }

  /**
   * Whether {@code engine} is still connected. A connection whose engine was stopped, such as by
   * Android, is never made again, and everything sent to it fails.
   */
  private static boolean isConnected(TextToSpeech engine) {
    try {
      // Fails when not connected. It stops only this connection's speech, and it has none.
      return engine.stop() == TextToSpeech.SUCCESS;
    } catch (RuntimeException e) {
      return false;
    }
  }

  private void handleWarmEngineStarted(String engine, TextToSpeech started, int status) {
    if (warmEngines.get(engine) != started) {
      // It was shut down, or replaced, before it started.
      return;
    }
    if (status != TextToSpeech.SUCCESS) {
      LogUtils.w(TAG, "TTS engine for voice profiles failed to start: %s", engine);
      warmEngines.remove(engine);
      TextToSpeechUtils.attemptTtsShutdown(started);
      return;
    }
    warmEnginesReady.add(engine);
    try {
      warmEngineVoices.put(engine, started.getVoices());
    } catch (RuntimeException e) {
      // Listed again when the engine is used.
    }
  }

  /**
   * Moves to {@code engine} at once if it is kept started.
   *
   * @return whether it was
   */
  private boolean useWarmEngine(String engine) {
    if (tts == null || !warmEnginesReady.contains(engine)) {
      return false;
    }
    if (!isConnected(warmEngines.get(engine))) {
      // Started as usual instead, with speech waiting for it.
      LogUtils.w(TAG, "TTS engine for voice profiles stopped: %s", engine);
      dropWarmEngine(engine);
      return false;
    }
    TextToSpeech warm = warmEngines.remove(engine);
    warmEnginesReady.remove(engine);
    Set<Voice> voices = warmEngineVoices.remove(engine);
    if (tempTts != null) {
      // Another engine starting is no longer wanted.
      TextToSpeechUtils.attemptTtsShutdown(tempTts);
      tempTts = null;
      tempTtsEngine = null;
      tempTtsGeneration++;
    }
    ttsFailures = 0;
    LogUtils.i(TAG, "Using started TTS engine: %s", engine);
    useEngine(warm, engine, switchingForVoiceProfile, switchingForSettingsProfile, voices);
    return true;
  }

  /**
   * Shuts down an engine no longer in use, or keeps it started if a voice profile or SandFly
   * default uses it.
   */
  private void retireEngine(
      TextToSpeech retired,
      @Nullable String engine,
      @Nullable Set<Voice> voices,
      @Nullable String newEngine) {
    if (engine == null
        || engine.equals(newEngine)
        || warmEngines.containsKey(engine)
        || !voiceProfileEngines().contains(engine)) {
      TextToSpeechUtils.attemptTtsShutdown(retired);
      return;
    }
    try {
      // Reports on speech it was making would be taken for the new engine's.
      retired.setOnUtteranceProgressListener(null);
      retired.stop();
    } catch (RuntimeException e) {
      TextToSpeechUtils.attemptTtsShutdown(retired);
      return;
    }
    warmEngines.put(engine, retired);
    warmEnginesReady.add(engine);
    warmEngineVoices.put(engine, voices);
  }

  /**
   * Whether speech should wait for an engine being started for a change of voice profile, so that
   * it is said in the profile's voice.
   */
  public boolean isStartingVoiceProfileEngine() {
    return tempTts != null
        && tempTtsForVoiceProfile
        && SystemClock.uptimeMillis() < voiceProfileEngineWaitEnd;
  }

  /** How long speech can still wait for the engine of a change of voice profile, in ms. */
  public long voiceProfileEngineWaitLeft() {
    return Math.max(0, voiceProfileEngineWaitEnd - SystemClock.uptimeMillis());
  }

  /** Whether the engine in use was started for a change of voice profile. */
  public boolean isEngineForVoiceProfile() {
    return engineForVoiceProfile;
  }

  /** Whether the engine in use was started for settings written by a settings profile. */
  public boolean isEngineForSettingsProfile() {
    return engineForSettingsProfile;
  }

  /** Whether the engine in use is the one before it, restarted, as after a failed request. */
  public boolean isEngineRestarted() {
    return engineRestarted;
  }

  /** Sets what tells whether the settings being written now are a settings profile's. */
  public static void setSettingsProfileWriting(BooleanSupplier writing) {
    settingsProfileWriting = writing;
  }

  public void updateDefaultEngine() {
    final ContentResolver resolver = context.getContentResolver();

    // Always refresh the list of available engines, since the user may have
    // installed a new TTS and then switched to it.
    installedTtsEngines.clear();
    systemTtsEngine =
        TextToSpeechUtils.reloadInstalledTtsEngines(
            context.getPackageManager(), installedTtsEngines);

    // This may be null if the user hasn't specified an engine.
    defaultTtsEngine = Secure.getString(resolver, Secure.TTS_DEFAULT_SYNTH);

    switchToTargetEngine();
    // Engines installed by other apps aren't listed until the user unlocks the device after it
    // starts, so the engines kept started can only be started once they are.
    updateWarmEngines();
  }

  /** Switches engines when the target engine changes and it's not the current engine. */
  private void switchToTargetEngine() {
    final String targetEngine = getTargetEngine();
    if (targetEngine != null && targetEngine.equals(tempTtsEngine)) {
      return;
    }
    if (ttsEngine == null || !ttsEngine.equals(targetEngine)) {
      if (installedTtsEngines.contains(targetEngine)) {
        if (!useWarmEngine(targetEngine)) {
          setTtsEngine(targetEngine, true);
        }
      } else if (!installedTtsEngines.isEmpty()) {
        // We'll take whatever TTS we can get.
        setTtsEngine(installedTtsEngines.getFirst(), true);
      }
    }
  }

  /**
   * Loads the default pitch adjustment from {@link Secure#TTS_DEFAULT_PITCH}. This will take effect
   * during the next call to {@link #trySpeak}.
   */
  private void updateDefaultPitch() {
    defaultPitch = (Secure.getInt(resolver, Secure.TTS_DEFAULT_PITCH, 100) / 100.0f);
    for (FailoverTtsListener listener : listeners) {
      listener.onDefaultPitchChanged(defaultPitch);
    }
  }

  /**
   * Loads the default rate adjustment from {@link Secure#TTS_DEFAULT_RATE}. This will take effect
   * during the next call to {@link #trySpeak}.
   */
  private void updateDefaultRate() {
    defaultRate = (Secure.getInt(resolver, Secure.TTS_DEFAULT_RATE, 100) / 100.0f);
    for (FailoverTtsListener listener : listeners) {
      listener.onDefaultRateChanged(defaultRate);
    }
  }

  /** Preferred locale for fallback language. */
  private static final Locale PREFERRED_FALLBACK_LOCALE = Locale.US;

  /** The system's default locale. */
  private Locale mSystemLocale = Locale.getDefault();

  /**
   * The current engine's default locale. This will be {@code null} if the user never specified a
   * preference.
   */
  private @Nullable Locale mDefaultLocale = null;


  // TODO: Replace it with cachedTtsLocale.
  /**
   * Keep the recently in used locale by TTS. Querying current TTS' language is time-consuming, we
   * use this cache variable to save time.
   */
  private @Nullable Locale localeInUse = null;

  /**
   * Caches the locale previously set using {@link TextToSpeech#setLanguage(Locale)}. Since setting
   * the language on a `TextToSpeech` instance can be a time-consuming operation, this cache helps
   * to avoid redundant calls and improve performance.
   */
  private @Nullable Locale cachedTtsLocale;

  /**
   * The {@link Voice} or {@link Locale} last set on {@link #tts}, or null if none was since it
   * started. Guarded by {@code ttsLock}.
   */
  private @Nullable Object setOnEngine;

  /**
   * Locales the engine rejected, with the uptime when it did, so that text marked with a language
   * the engine doesn't have doesn't call {@link TextToSpeech#setLanguage(Locale)} again for each
   * utterance. Cleared with {@link #cachedTtsLocale}; an entry is tried again after {@link
   * #UNSUPPORTED_LOCALE_RETRY_MS}. Guarded by {@code ttsLock}.
   */
  private final Map<Locale, Long> unsupportedLocales = new HashMap<>();

  private static final long UNSUPPORTED_LOCALE_RETRY_MS = 60_000;

  /**
   * Helper method that ensures the text-to-speech engine works even when the user is using the
   * Google TTS and has the system set to a non-embedded language.
   *
   * <p>This method should be called whenever the TTS engine is loaded, the system locale changes,
   * or the default TTS locale changes.
   */
  private @Nullable Locale ensureSupportedLocale() {
    // A voice profile's language and voice, or SandFly default's.
    @Nullable VoiceChoice chosen = VoiceProfiles.chosenVoice();
    if (chosen != null) {
      return attemptSetProfileVoice(chosen);
    }
    if (needsFallbackLocale()) {
      return attemptSetFallbackLanguage();
    } else {
      // We might need to restore the system locale. Or, if we've ever
      // explicitly set the locale, we'll need to work around a bug where
      // there's no way to tell the TTS engine to use whatever it thinks
      // the default language should be.
      return attemptRestorePreferredLocale();
    }
  }

  /** Returns whether we need to attempt to use a fallback language. */
  private boolean needsFallbackLocale() {
    // If the user isn't using Google TTS, or if they set a preferred
    // locale, we do not need to check locale support.
    if (!Objects.equals(ttsEngine, PACKAGE_GOOGLE_TTS) || (mDefaultLocale != null)) {
      return false;
    }

    if (tts == null) {
      return false;
    }

    // Otherwise, the TTS engine will attempt to use the system locale which
    // may not be supported. If the locale is embedded or advertised as
    // available, we're fine.
    final Set<String> features = tts.getFeatures(mSystemLocale);
    return !(((features != null) && features.contains(Engine.KEY_FEATURE_EMBEDDED_SYNTHESIS))
        || !isNotAvailableStatus(tts.isLanguageAvailable(mSystemLocale)));
  }

  /** Attempts to obtain and set a fallback TTS locale. */
  private @Nullable Locale attemptSetFallbackLanguage() {
    final Locale fallbackLocale = getBestAvailableLocale();
    if (fallbackLocale == null) {
      LogUtils.e(TAG, "Failed to find fallback locale");
      return null;
    }
    LogUtils.v(TAG, "Attempt setting fallback TTS locale.");
    LogUtils.v(TAG, "attemptSetFallbackLanguage fallback tts locale.");
    return attemptSetLanguage(fallbackLocale);
  }

  /**
   * Attempts to set a TTS locale.
   *
   * @param locale TTS locale to set.
   * @return {@code true} if successfully set the TTS locale.
   */
  private @Nullable Locale attemptSetLanguage(@Nullable Locale locale) {
    if (locale == null) {
      LogUtils.w(TAG, "Cannot set null locale.");
      return null;
    }
    if (tts == null) {
      LogUtils.e(TAG, "mTts null when setting locale.");
      return null;
    }

    final int status = setTtsLocale(locale);
    if (isNotAvailableStatus(status)) {
      LogUtils.e(TAG, "Failed to set locale to %s", locale);
      return null;
    }

    LogUtils.v(TAG, "attemptSetLanguage- Set locale to %s", locale);
    return locale;
  }

  /**
   * Synthesizes the speech to file with the given locale. If the locale is not set, then it will be
   * {@link #cachedTtsLocale}, the current locale used in {@link TextToSpeech}.
   */
  @WorkerThread
  protected boolean synthesizeToFile(
      final CharSequence text,
      @Nullable Locale textLocale,
      final Bundle params,
      final File file,
      final String utteranceId) {
    if (!isReady()) {
      return false;
    }
    synchronized (ttsLock) {
      Bundle synthesisParams = params;
      if (textLocale != null && !textLocale.equals(getUsedLocale())) {
        // As for speech: the engine's language is left as it is, so that this thread doesn't hold
        // ttsLock while the engine answers. Speech isn't kept in another language than its own,
        // so it is made only once the language's parameters are known.
        LocaleSpeechParams.@Nullable Params languageParams =
            ttsEngine == null ? null : localeParams.lookup(ttsEngine, textLocale);
        if (languageParams == null) {
          return false;
        }
        synthesisParams = new Bundle(params);
        languageParams.putInto(synthesisParams);
      }
      // Use getter to override it in testing.
      engineRequests.incrementAndGet();
      if (getEngineInstance().synthesizeToFile(text, synthesisParams, file, utteranceId)
          == TextToSpeech.SUCCESS) {
        return true;
      }
      return false;
    }
  }

  /**
   * Connects to {@code engine} for {@link #localeParams}, on its lookup thread, or returns null
   * while the engine in use doesn't answer or another connection to the engine is open, as
   * Android sets up an app's engine connections in turn. The engine stays busy until the
   * connection is closed.
   */
  private LocaleSpeechParams.@Nullable Connection connectForLocales(String engine)
      throws Exception {
    long quietSince = engineQuietSince;
    if ((quietSince != 0 && SystemClock.uptimeMillis() - quietSince > ENGINE_QUIET_FOR_LISTING_MS)
        || !markEngineBusyIfFree(engine)) {
      return null;
    }
    TextToSpeech connection = null;
    try {
      CountDownLatch connected = new CountDownLatch(1);
      AtomicInteger initStatus = new AtomicInteger(TextToSpeech.ERROR);
      connection =
          new TextToSpeech(
              context,
              status -> {
                initStatus.set(status);
                connected.countDown();
              },
              engine);
      if (!connected.await(LOCALE_CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
          || initStatus.get() != TextToSpeech.SUCCESS) {
        throw new IllegalStateException("not connected, status " + initStatus.get());
      }
      // A connection falls back to another engine when it can't reach the one asked for.
      String reached = TextToSpeechCompatUtils.getCurrentEngine(connection);
      if (reached != null && !engine.equals(reached)) {
        throw new IllegalStateException("connected to " + reached);
      }
    } catch (Throwable t) {
      closeLocaleConnection(engine, connection);
      throw t;
    }
    TextToSpeech open = connection;
    return new LocaleSpeechParams.Connection() {
      private boolean languageSet;

      @Override
      public LocaleSpeechParams.@Nullable Params resolve(Locale locale) {
        languageSet = true;
        // The same calls as setLanguage on the engine in use, on this connection's own settings.
        if (isNotAvailableStatus(open.setLanguage(locale))) {
          return null;
        }
        return LocaleSpeechParams.Params.of(open.getVoice());
      }

      @Override
      public void close() {
        closeLocaleConnection(engine, open);
        if (languageSet) {
          // On the connection in use, after this one is closed, so that it is set last.
          mHandler.post(() -> setEngineLanguageAgain(engine));
        }
      }
    };
  }

  /**
   * The languages text is likely to be marked with, for {@link #localeParams} to look up when an
   * engine connects: those in Voices by language, the device's languages and the languages of the
   * enabled keyboards, each also without its country. Called on its lookup thread.
   */
  private Collection<Locale> likelyLocales() {
    Set<Locale> locales = new LinkedHashSet<>();
    List<Locale> found = new ArrayList<>();
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    for (String tag : LanguageVoices.languages(prefs)) {
      found.add(Locale.forLanguageTag(tag));
    }
    LocaleList system = Resources.getSystem().getConfiguration().getLocales();
    for (int i = 0; i < system.size(); i++) {
      found.add(system.get(i));
    }
    InputMethodManager keyboards = context.getSystemService(InputMethodManager.class);
    if (keyboards != null) {
      for (InputMethodInfo keyboard : keyboards.getEnabledInputMethodList()) {
        for (InputMethodSubtype subtype :
            keyboards.getEnabledInputMethodSubtypeList(
                keyboard, /* allowsImplicitlyEnabledSubtypes= */ true)) {
          String tag = subtype.getLanguageTag();
          if (!TextUtils.isEmpty(tag)) {
            found.add(Locale.forLanguageTag(tag));
          }
        }
      }
    }
    for (Locale locale : found) {
      if (locale == null || TextUtils.isEmpty(locale.getLanguage())) {
        continue;
      }
      locales.add(locale);
      locales.add(new Locale(locale.getLanguage()));
    }
    return locales;
  }

  /** Closes a connection of {@link #connectForLocales}, and marks its engine not busy. */
  private static void closeLocaleConnection(String engine, @Nullable TextToSpeech connection) {
    try {
      if (connection != null) {
        connection.shutdown();
      }
    } catch (Throwable t) {
      // Closing anyway.
    } finally {
      onEngineBusy(engine, /* busy= */ false);
    }
  }

  private int setTtsLocale(Locale locale) {
    synchronized (ttsLock) {
      if (cachedTtsLocale != null && cachedTtsLocale.equals(locale)) {
        return LANG_AVAILABLE;
      }

      Long rejectedAt = unsupportedLocales.get(locale);
      if (rejectedAt != null
          && SystemClock.uptimeMillis() - rejectedAt < UNSUPPORTED_LOCALE_RETRY_MS) {
        return TextToSpeech.LANG_NOT_SUPPORTED;
      }
      int status = setEngineLanguage(locale);
      LogUtils.d(TAG, "set ttsLocale: %s with status %s", locale, status);
      if (isNotAvailableStatus(status)) {
        unsupportedLocales.put(locale, SystemClock.uptimeMillis());
      } else {
        unsupportedLocales.remove(locale);
        cachedTtsLocale = locale;
      }
      return status;
    }
  }

  /** Dumps the important variables for debugging. */
  public void dump(Logger dumpLogger) {
    dumpLogger.log(" cachedTtsLocale=%s", getUsedLocale());
    dumpLogger.log(" mDefaultLocale=%s", toLanguageTag(mDefaultLocale));
    dumpLogger.log(" mSystemLocale=%s", toLanguageTag(mSystemLocale));
    dumpLogger.log(" getVoice=%s", getTtsVoice());
    if (speechCacheManager != null) {
      speechCacheManager.dumpCachedSpeechInfo(dumpLogger);
    }
  }

  private String toLanguageTag(@Nullable Locale locale) {
    return locale != null ? locale.toLanguageTag() : "null";
  }

  private @Nullable Voice getTtsVoice() {
    return tts != null ? tts.getVoice() : null;
  }

  /**
   * Attempts to obtain a supported TTS locale with preference given to {@link
   * #PREFERRED_FALLBACK_LOCALE}. The resulting locale may not be optimal for the user, but it will
   * likely be enough to understand what's on the screen.
   */
  private @Nullable Locale getBestAvailableLocale() {
    if (tts == null) {
      return null;
    }

    // Always attempt to use the preferred locale first.
    if (tts.isLanguageAvailable(PREFERRED_FALLBACK_LOCALE) >= 0) {
      return PREFERRED_FALLBACK_LOCALE;
    }

    // Since there's no way to query available languages from an engine,
    // we'll need to check every locale supported by the device.
    Locale bestLocale = null;
    int bestScore = -1;

    final Locale[] locales = Locale.getAvailableLocales();
    for (Locale locale : locales) {
      final int status = tts.isLanguageAvailable(locale);
      if (isNotAvailableStatus(status)) {
        continue;
      }

      final int score = compareLocales(mSystemLocale, locale);
      if (score > bestScore) {
        bestLocale = locale;
        bestScore = score;
      }
    }

    return bestLocale;
  }

  /**
   * Attempts to restore the user's preferred TTS locale, if set. Otherwise attempts to restore the
   * system locale.
   */
  private @Nullable Locale attemptRestorePreferredLocale() {
    if (tts == null) {
      return null;
    }
    final Locale preferredLocale = (mDefaultLocale != null ? mDefaultLocale : mSystemLocale);
    try {
      final int status = setTtsLocale(preferredLocale);
      if (!isNotAvailableStatus(status)) {
        LogUtils.i(TAG, "Restored TTS locale to %s", preferredLocale);
        return preferredLocale;
      }
    } catch (Exception e) {
      LogUtils.e(TAG, "Failed to setLanguage(): %s", e.toString());
    }

    LogUtils.e(TAG, "Failed to restore TTS locale to %s", preferredLocale);
    return null;
  }

  /** Handles updating the default locale. */
  private void updateDefaultLocale() {
    final String defaultLocale = TextToSpeechUtils.getDefaultLocaleForEngine(resolver, ttsEngine);
    mDefaultLocale = !TextUtils.isEmpty(defaultLocale) ? forLanguageTag(defaultLocale) : null;
    updateVoiceLanguage();

    // The default locale changed, which may mean we can restore the user's
    // preferred locale.
    localeInUse = ensureSupportedLocale();
  }

  /** Handles updating the system locale. */
  private void onConfigurationChanged(Configuration newConfig) {
    final Locale newLocale = newConfig.locale;
    if (newLocale.equals(mSystemLocale)) {
      return;
    }

    mSystemLocale = newLocale;
    updateVoiceLanguage();

    // The system locale changed, which may mean we need to override the
    // current TTS locale.
    localeInUse = ensureSupportedLocale();
  }

  /** Registers the configuration change callback. */
  private void registerGoogleTtsFixCallbacks() {
    final Uri defaultLocaleUri = Secure.getUriFor(SecureCompatUtils.TTS_DEFAULT_LOCALE);
    resolver.registerContentObserver(defaultLocaleUri, false, mLocaleObserver);
    context.registerComponentCallbacks(mComponentCallbacks);
  }

  /** Unregisters the configuration change callback. */
  private void unregisterGoogleTtsFixCallbacks() {
    resolver.unregisterContentObserver(mLocaleObserver);
    context.unregisterComponentCallbacks(mComponentCallbacks);
  }

  /**
   * Compares a locale against a primary locale. Returns higher values for closer matches. A return
   * value of 3 indicates that the locale is an exact match for the primary locale's language,
   * country, and variant.
   *
   * @param primary The primary locale for comparison.
   * @param other The other locale to compare against the primary locale.
   * @return A value indicating how well the other locale matches the primary locale. Higher is
   *     better.
   */
  private static int compareLocales(Locale primary, Locale other) {
    final String lang = primary.getLanguage();
    if ((lang == null) || !lang.equals(other.getLanguage())) {
      return 0;
    }

    final String country = primary.getCountry();
    if ((country == null) || !country.equals(other.getCountry())) {
      return 1;
    }

    final String variant = primary.getVariant();
    if ((variant == null) || !variant.equals(other.getVariant())) {
      return 2;
    }

    return 3;
  }

  /**
   * Returns {@code true} if the specified status indicates that the language is available.
   *
   * @param status A language availability code, as returned from {@link
   *     TextToSpeech#isLanguageAvailable}.
   * @return {@code true} if the status indicates that the language is available.
   */
  private static boolean isNotAvailableStatus(int status) {
    return (status != LANG_AVAILABLE)
        && (status != LANG_COUNTRY_AVAILABLE)
        && (status != LANG_COUNTRY_VAR_AVAILABLE);
  }

  private final SpeechHandler mHandler = new SpeechHandler(this);

  /** Handles changes to the default TTS engine. */
  private final ContentObserver mSynthObserver =
      new ContentObserver(mHandler) {
        @Override
        public void onChange(boolean selfChange) {
          updateDefaultEngine();
        }
      };

  private final ContentObserver mPitchObserver =
      new ContentObserver(mHandler) {
        @Override
        public void onChange(boolean selfChange) {
          updateDefaultPitch();
        }
      };

  private final ContentObserver mRateObserver =
      new ContentObserver(mHandler) {
        @Override
        public void onChange(boolean selfChange) {
          updateDefaultRate();
        }
      };

  /** Callbacks used to observe changes to the TTS locale. */
  private final ContentObserver mLocaleObserver =
      new ContentObserver(mHandler) {
        @Override
        public void onChange(boolean selfChange) {
          updateDefaultLocale();
        }
      };

  /**
   * A callback for speech progress of {@link TextToSpeech} and {@link SpeechCacheManager}.
   *
   * <p><strong>Note: </strong> By default, the callback is invoked in TTS thread and we hand over
   * the message to handler thread for processing. In some special cases when we want to handle the
   * callback in TTS thread, call {@link #setHandleTtsCallbackInHandlerThread(boolean)}.
   */
  private class UtteranceProgressCallback extends UtteranceProgressListener {
    private @Nullable String lastUpdatedUtteranceId = null;

    private void updatePerformanceMetrics(String utteranceId, boolean localCache) {
      // Update performance for this utterance, only if we did not recently update
      // for the same utterance.
      if (utteranceId != null && !utteranceId.equals(lastUpdatedUtteranceId)) {
        Performance.getInstance().onFeedbackOutput(utteranceId, localCache);
      }
      lastUpdatedUtteranceId = utteranceId;
    }

    @Override
    public void onStart(String utteranceId) {
      progressEstimator.onStarted(utteranceId, SystemClock.uptimeMillis());
      if (utteranceId.startsWith(CACHE_UTTERANCE_ID_PREFIX)) {
        return;
      }
      SpeechChunk chunk = toOriginal(utteranceId);
      if (chunk != null) {
        if (chunk.utteranceId() == null) {
          return;
        }
        if (!chunk.first()) {
          // A later piece starting to play is progress through the utterance. Report it as a
          // range, so pausing resumes from this piece with engines that report no word ranges.
          if (shouldHandleTtsCallbackInHandlerThread) {
            mHandler.onUtteranceRangeStarted(chunk.utteranceId(), chunk.offset(), chunk.offset());
          } else {
            FailoverTextToSpeech.this.handleUtteranceRangeStarted(
                chunk.utteranceId(), chunk.offset(), chunk.offset());
          }
          return;
        }
        utteranceId = chunk.utteranceId();
      }
      Performance.getInstance().onFeedbackReady(utteranceId);
      if (shouldHandleTtsCallbackInHandlerThread) {
        mHandler.onUtteranceStarted(utteranceId);
      } else {
        FailoverTextToSpeech.this.handleUtteranceStarted(utteranceId, /* delay= */ 0);
      }
    }

    @Override
    public void onAudioAvailable(String utteranceId, byte[] audio) {
      SpeechChunk chunk = toOriginal(utteranceId);
      if (chunk != null) {
        if (chunk.utteranceId() == null) {
          return;
        }
        utteranceId = chunk.utteranceId();
      }
      // onAudioAvailable() is usually called many times per utterance,
      // once for each audio chunk.
      updatePerformanceMetrics(utteranceId, /* localCache= */ false);
    }

    void onAudioCacheAvailable(String utteranceId) {
      // onAudioAvailable() is usually called many times per utterance,
      // once for each audio chunk.
      updatePerformanceMetrics(utteranceId, /* localCache= */ true);
    }

    @Override
    public void onRangeStart(String utteranceId, int start, int end, int frame) {
      progressEstimator.onRange(utteranceId);
      SpeechChunk chunk = toOriginal(utteranceId);
      if (chunk != null) {
        if (chunk.utteranceId() == null) {
          return;
        }
        utteranceId = chunk.utteranceId();
        start += chunk.offset();
        end += chunk.offset();
      }
      Performance.getInstance().onFeedbackRangeStarted(utteranceId);
      if (shouldHandleTtsCallbackInHandlerThread) {
        mHandler.onUtteranceRangeStarted(utteranceId, start, end);
      } else {
        FailoverTextToSpeech.this.handleUtteranceRangeStarted(utteranceId, start, end);
      }
    }

    @Override
    public void onStop(String utteranceId, boolean interrupted) {
      progressEstimator.onFinished(utteranceId, SystemClock.uptimeMillis(), /* completed= */ false);
      SpeechChunk chunk = toOriginal(utteranceId);
      if (chunk != null) {
        if (chunk.utteranceId() == null) {
          return;
        }
        utteranceId = chunk.utteranceId();
        forgetChunks(utteranceId);
      }
      if (speechCacheManager != null && speechCacheManager.handleOnStop(utteranceId, interrupted)) {
        return;
      }
      reportUtteranceCompleted(utteranceId, /* success= */ !interrupted);
    }

    @Override
    public void onError(String utteranceId) {
      progressEstimator.onFinished(utteranceId, SystemClock.uptimeMillis(), /* completed= */ false);
      SpeechChunk chunk = toOriginal(utteranceId);
      if (chunk != null) {
        if (chunk.utteranceId() == null) {
          return;
        }
        utteranceId = chunk.utteranceId();
        forgetChunks(utteranceId);
      }
      if (speechCacheManager != null && speechCacheManager.handleOnError(utteranceId)) {
        return;
      }
      reportUtteranceCompleted(utteranceId, /* success= */ false);
    }

    @Override
    public void onDone(String utteranceId) {
      progressEstimator.onFinished(utteranceId, SystemClock.uptimeMillis(), /* completed= */ true);
      SpeechChunk chunk = toOriginal(utteranceId);
      if (chunk != null) {
        speechChunks.remove(utteranceId);
        if (chunk.utteranceId() == null || !chunk.last()) {
          return;
        }
        utteranceId = chunk.utteranceId();
        forgetChunks(utteranceId);
      }
      if (speechCacheManager != null && speechCacheManager.handleOnDone(utteranceId)) {
        return;
      }
      reportUtteranceCompleted(utteranceId, /* success= */ true);
    }

    /**
     * Hands the end of an utterance over to the handler thread, as its start is, since the speech
     * controller starts the next utterance from it and is not safe to use from two threads.
     */
    private void reportUtteranceCompleted(String utteranceId, boolean success) {
      if (shouldHandleTtsCallbackInHandlerThread) {
        mHandler.onUtteranceCompleted(utteranceId, success);
      } else {
        handleUtteranceCompleted(utteranceId, success);
      }
    }
  }

  private final UtteranceProgressCallback utteranceProgressCallback =
      new UtteranceProgressCallback();

  /** Callbacks used to observe configuration changes. */
  private final ComponentCallbacks mComponentCallbacks =
      new ComponentCallbacks() {
        @Override
        public void onLowMemory() {
          // Do nothing.
        }

        @Override
        public void onConfigurationChanged(Configuration newConfig) {
          FailoverTextToSpeech.this.onConfigurationChanged(newConfig);
        }
      };

  /** {@link BroadcastReceiver} for detecting media mount and unmount. */
  private class MediaMountStateMonitor extends SameThreadBroadcastReceiver {
    private final IntentFilter mMediaIntentFilter;

    public MediaMountStateMonitor() {
      mMediaIntentFilter = new IntentFilter();
      mMediaIntentFilter.addAction(Intent.ACTION_MEDIA_MOUNTED);
      mMediaIntentFilter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
      mMediaIntentFilter.addDataScheme("file");
    }

    public IntentFilter getFilter() {
      return mMediaIntentFilter;
    }

    @Override
    public void onReceiveIntent(Intent intent) {
      final String action = intent.getAction();

      mHandler.onMediaStateChanged(action);
    }
  }

  /** Handler used to return to the main thread from the TTS thread. */
  private static class SpeechHandler extends WeakReferenceHandler<FailoverTextToSpeech> {
    /** Hand-off engine initialized. */
    private static final int MSG_INITIALIZED = 1;

    /** Hand-off utterance started. */
    private static final int MSG_UTTERANCE_STARTED = 2;

    /** Hand-off utterance completed. */
    private static final int MSG_UTTERANCE_COMPLETED = 3;

    /** Hand-off media state changes. */
    private static final int MSG_MEDIA_STATE_CHANGED = 4;

    /** Hand-off a range of utterance started. */
    private static final int MSG_UTTERANCE_RANGE_STARTED = 5;

    public SpeechHandler(FailoverTextToSpeech parent) {
      super(parent);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void handleMessage(Message msg, FailoverTextToSpeech parent) {
      switch (msg.what) {
        case MSG_INITIALIZED -> parent.handleTtsInitialized(msg.arg1, msg.arg2);
        case MSG_UTTERANCE_STARTED -> {
          long sandflyDelay = SystemClock.uptimeMillis() - msg.getWhen();
          parent.handleUtteranceStarted((String) msg.obj, sandflyDelay);
        }
        case MSG_UTTERANCE_COMPLETED -> {
          Pair<String, Boolean> data = (Pair<String, Boolean>) msg.obj;
          parent.handleUtteranceCompleted(
              /* utteranceId= */ data.first, /* success= */ data.second);
        }
        case MSG_MEDIA_STATE_CHANGED -> parent.handleMediaStateChanged((String) msg.obj);
        case MSG_UTTERANCE_RANGE_STARTED ->
            parent.handleUtteranceRangeStarted((String) msg.obj, msg.arg1, msg.arg2);
        default -> {}
      }
    }

    public void onTtsInitialized(int status, int generation) {
      obtainMessage(MSG_INITIALIZED, status, generation).sendToTarget();
    }

    public void onUtteranceStarted(String utteranceId) {
      obtainMessage(MSG_UTTERANCE_STARTED, utteranceId).sendToTarget();
    }

    public void onUtteranceRangeStarted(String utteranceId, int start, int end) {
      obtainMessage(MSG_UTTERANCE_RANGE_STARTED, start, end, utteranceId).sendToTarget();
    }

    public void onUtteranceCompleted(String utteranceId, boolean success) {
      obtainMessage(MSG_UTTERANCE_COMPLETED, Pair.create(utteranceId, success)).sendToTarget();
    }

    public void onMediaStateChanged(String action) {
      obtainMessage(MSG_MEDIA_STATE_CHANGED, action).sendToTarget();
    }
  }

  /** Listener for TTS events. */
  public interface FailoverTtsListener {
    /** Called after the class has initialized with a tts engine. */
    default void onTtsInitialized(boolean wasSwitchingEngines, String enginePackageName) {}

    /** Called before an utterance is sent to the TTS engine. */
    default void onBeforeUtteranceRequested(
        String utteranceId, UtteranceInfoCombo utteranceInfoCombo) {}

    /*
     * Called before an utterance starts speaking.
     */
    default void onUtteranceStarted(String utteranceId) {}

    /**
     * Called before an utterance starts speaking.
     *
     * @param delay The time (in milliseconds) elapsed between {@link
     *     UtteranceProgressListener#onStart(String)} invoked and the callback dispatched by {@link
     *     SpeechHandler}.
     */
    default void onUtteranceStarted(String utteranceId, long delay) {
      onUtteranceStarted(utteranceId);
    }

    /*
     * Called before speaking the range of an utterance.
     */
    void onUtteranceRangeStarted(String utteranceId, int start, int end);

    /*
     * Called after an utterance has completed speaking.
     */
    void onUtteranceCompleted(String utteranceId, boolean success);

    /** Called when the default pitch changes. */
    default void onDefaultPitchChanged(float pitch) {}

    /** Called when the default rate changes. */
    default void onDefaultRateChanged(float rate) {}
  }

  /** Details of the utterance that is sent to the TTS engine. */
  @AutoValue
  public abstract static class UtteranceInfoCombo {
    public abstract CharSequence text();

    public abstract @Nullable Locale locale();

    public abstract boolean isLocaleAttached();

    public abstract boolean isSeparatorInUtterance();

    public abstract boolean isAggressiveChunking();

    public abstract boolean flushGlobalTtsQueue();

    @ChangeLocaleAction
    public abstract int changeLocaleAction();

    public static Builder builder(
        CharSequence text, @Nullable Locale locale, boolean isLocaleAttached) {
      return builder(text, locale, isLocaleAttached, Performance.CHANGE_LOCALE_NONE);
    }

    public static Builder builder(
        CharSequence text,
        @Nullable Locale locale,
        boolean isLocaleAttached,
        @ChangeLocaleAction int changeLocaleAction) {
      return new AutoValue_FailoverTextToSpeech_UtteranceInfoCombo.Builder()
          .setText(text)
          .setLocale(locale)
          .setIsLocaleAttached(isLocaleAttached)
          .setIsSeparatorInUtterance(false)
          .setIsAggressiveChunking(false)
          .setFlushGlobalTtsQueue(true)
          .setChangeLocaleAction(changeLocaleAction);
    }

    /** Builders of the utterance info combo. */
    @AutoValue.Builder
    public abstract static class Builder {
      public abstract Builder setText(CharSequence text);

      public abstract Builder setLocale(@Nullable Locale locale);

      public abstract Builder setIsLocaleAttached(boolean value);

      public abstract Builder setIsSeparatorInUtterance(boolean value);

      public abstract Builder setIsAggressiveChunking(boolean value);

      public abstract Builder setFlushGlobalTtsQueue(boolean value);

      public abstract Builder setChangeLocaleAction(@ChangeLocaleAction int changeLocaleAction);

      public abstract UtteranceInfoCombo build();
    }
  }

  /** Details of the utterance that is sent to the TTS engine. */
  public record SpeakRequest(
      Locale locale, CharSequence text, int queueMode, Bundle bundle, String utteranceId) {}

}
