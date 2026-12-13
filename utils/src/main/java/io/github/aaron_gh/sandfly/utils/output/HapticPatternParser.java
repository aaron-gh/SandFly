package io.github.aaron_gh.sandfly.utils.output;

import static com.google.common.primitives.Ints.indexOf;

import android.annotation.TargetApi;
import android.os.Build.VERSION_CODES;
import android.os.VibrationEffect;
import android.os.VibrationEffect.Composition;
import android.os.Vibrator;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.IntPredicate;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.base.Function;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Handles parsing a resource array defining a haptic pattern.
 *
 * <p>Each array contains up to three definitions: a "fallback" haptic using createWaveform(), an
 * optional "amplitude" haptic using createWaveform() with amplitudes, and a "premium" haptic using
 * VibrationEffect.Composition.
 *
 * <p>The Vibration type setting ({@link #setType}) can rule out the premium haptic, or both the
 * premium and the amplitude haptic, or play Android's predefined heavy click in place of every
 * pattern.
 *
 * <p>The fallback comes first. The amplitude haptic follows a sentinel value of -9998, and the
 * premium follows a sentinel value of -9999. If there is no sentinel, the array is assumed to be a
 * fallback only.
 *
 * <p>The fallback array uses the same array format passed to {@link
 * VibrationEffect#createWaveform(long[], int)}: alternating off and on times in ms, starting with
 * off.
 *
 * <p>The amplitude array is pairs of a time in ms and an amplitude from 0 (off) to 255, for devices
 * that can vary the strength of a vibration but cannot play the premium haptic.
 *
 * <p>The premium array consists of three elements per entry:
 *
 * <p>
 *
 * <ol>
 *   <li>Primitive ID constant See {@link android.os.VibrationEffect.Composition#addPrimitive(int)}
 *   <li>Scale (between 0-255)
 *   <li>delay (in ms)
 * </ol>
 */
public class HapticPatternParser {
  private static final String TAG = "HapticPatternParser";

  private static final int SENTINEL_SEPARATOR = -9999;
  private static final int AMPLITUDE_SEPARATOR = -9998;
  private static final float SCALE_MAX = 255f;

  private final Function<long[], VibrationEffect> waveformCreator;
  private final @Nullable BiFunction<long[], int[], VibrationEffect> amplitudeWaveformCreator;
  private final IntPredicate isPrimitiveSupported;
  private float strength = 1f;
  private boolean playsPrimitives = true;
  private boolean playsAmplitudes = true;
  private boolean playsHeavyClick = false;

  /** Vibration type: primitives where the vibrator has them. Also the default. */
  public static final String TYPE_EFFECTS = "effects";

  /** Vibration type: the amplitude form, never primitives. */
  public static final String TYPE_PULSES = "pulses";

  /** Vibration type: on and off times only. */
  public static final String TYPE_ON_OFF = "on_off";

  /**
   * Vibration type: Android's predefined {@link VibrationEffect#EFFECT_HEAVY_CLICK} in place of
   * every pattern, from Android 10. Vibration strength doesn't change it.
   */
  public static final String TYPE_HEAVY_CLICK = "heavy_click";

  /** The primitives SandFly's own patterns use. */
  private static final int[] PATTERN_PRIMITIVES = {
    Composition.PRIMITIVE_CLICK,
    Composition.PRIMITIVE_QUICK_RISE,
    Composition.PRIMITIVE_SLOW_RISE,
    Composition.PRIMITIVE_QUICK_FALL,
    Composition.PRIMITIVE_TICK,
  };

  /** Creates a new parser, using the given vibrator to determine compatibility. */
  public HapticPatternParser(Vibrator vibrator) {
    this(
        pattern -> VibrationEffect.createWaveform(pattern, /* repeat= */ -1),
        vibrator.hasAmplitudeControl()
            ? (timings, amplitudes) ->
                VibrationEffect.createWaveform(timings, amplitudes, /* repeat= */ -1)
            : null,
        vibrator::areAllPrimitivesSupported);
  }

  @VisibleForTesting
  public HapticPatternParser(
      Function<long[], VibrationEffect> waveformCreator, IntPredicate isPrimitiveSupported) {
    this(waveformCreator, /* amplitudeWaveformCreator= */ null, isPrimitiveSupported);
  }

  /**
   * @param amplitudeWaveformCreator creates a waveform from times and amplitudes, or null if the
   *     device cannot vary the strength of a vibration
   */
  @VisibleForTesting
  public HapticPatternParser(
      Function<long[], VibrationEffect> waveformCreator,
      @Nullable BiFunction<long[], int[], VibrationEffect> amplitudeWaveformCreator,
      IntPredicate isPrimitiveSupported) {
    this.waveformCreator = waveformCreator;
    this.amplitudeWaveformCreator = amplitudeWaveformCreator;
    this.isPrimitiveSupported = isPrimitiveSupported;
  }

  /** The strongest strength {@link #setStrength} takes, twice the strength in the pattern. */
  public static final float MAX_STRENGTH = 2f;

  /**
   * Sets how strong vibrations are, from 0 to {@link #MAX_STRENGTH} of their strength in the
   * pattern. Below 1, plain on and off patterns play at that share of full strength on vibrators
   * that can vary it. Above 1, amplitudes rise to at most full strength and the pulses of the
   * amplitude form last that much longer.
   */
  public void setStrength(float strength) {
    this.strength = Math.max(0f, Math.min(MAX_STRENGTH, strength));
  }

  /**
   * Sets the Vibration type: {@link #TYPE_EFFECTS} (or null), {@link #TYPE_PULSES}, {@link
   * #TYPE_ON_OFF} or {@link #TYPE_HEAVY_CLICK}. A pattern without the form for the type plays the
   * next simpler form it has. Before Android 10, {@link #TYPE_HEAVY_CLICK} plays as {@link
   * #TYPE_EFFECTS}.
   */
  public void setType(@Nullable String type) {
    playsHeavyClick = TYPE_HEAVY_CLICK.equals(type) && BuildVersionUtils.isAtLeastQ();
    playsPrimitives = !TYPE_PULSES.equals(type) && !TYPE_ON_OFF.equals(type);
    playsAmplitudes = !TYPE_ON_OFF.equals(type);
  }

  /**
   * The Vibration types [vibrator] can play, most detailed first, then {@link #TYPE_HEAVY_CLICK}.
   */
  public static List<String> availableTypes(@Nullable Vibrator vibrator) {
    List<String> types = new ArrayList<>();
    if (vibrator == null || !vibrator.hasVibrator()) {
      return types;
    }
    if (BuildVersionUtils.isAtLeastR() && hasPatternPrimitives(vibrator)) {
      types.add(TYPE_EFFECTS);
    }
    if (vibrator.hasAmplitudeControl()) {
      types.add(TYPE_PULSES);
    }
    types.add(TYPE_ON_OFF);
    if (BuildVersionUtils.isAtLeastQ()) {
      types.add(TYPE_HEAVY_CLICK);
    }
    return types;
  }

  @TargetApi(VERSION_CODES.R)
  private static boolean hasPatternPrimitives(Vibrator vibrator) {
    return vibrator.areAllPrimitivesSupported(PATTERN_PRIMITIVES);
  }

  /**
   * Parses the given pattern definition and returns an appropriate effect depending on the device
   * capabilities.
   *
   * <p>See the {@link HapticPatternParser} class docs for the definition spec.
   */
  public VibrationEffect parse(int[] pattern) {
    if (playsHeavyClick) {
      return heavyClick();
    }
    int splitIndex = indexOf(pattern, SENTINEL_SEPARATOR);
    if (playsPrimitives && splitIndex >= 0 && BuildVersionUtils.isAtLeastR()) {
      @Nullable VibrationEffect effect = parseComposition(pattern, splitIndex + 1);
      if (effect == null) {
        LogUtils.v(TAG, "Haptic primitive unsupported on this device");
      } else {
        return effect;
      }
    }

    int fallbackEnd = splitIndex >= 0 ? splitIndex : pattern.length;
    int amplitudeIndex = indexOf(pattern, AMPLITUDE_SEPARATOR);
    if (amplitudeIndex >= 0 && amplitudeIndex < fallbackEnd) {
      if (playsAmplitudes && amplitudeWaveformCreator != null) {
        return parseAmplitudes(pattern, amplitudeIndex + 1, fallbackEnd);
      }
      fallbackEnd = amplitudeIndex;
    }

    return parseFallback(pattern, fallbackEnd);
  }

  @TargetApi(VERSION_CODES.Q)
  private static VibrationEffect heavyClick() {
    return VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK);
  }

  /**
   * Convert the pattern into a VibrationEffect or return null if this device is unable to handle
   * any of the primitives found in the pattern.
   */
  @TargetApi(VERSION_CODES.R)
  @Nullable
  private VibrationEffect parseComposition(int[] pattern, int splitIndex) {
    Composition effect = VibrationEffect.startComposition();
    for (int i = splitIndex; i < pattern.length; i += 3) {
      int primitive = pattern[i];
      if (!isPrimitiveSupported.test(primitive)) {
        return null;
      }

      effect.addPrimitive(
          primitive, Math.min(1f, (float) pattern[i + 1] / SCALE_MAX * strength), pattern[i + 2]);
    }

    return effect.compose();
  }

  private VibrationEffect parseAmplitudes(int[] pattern, int start, int end) {
    int count = (end - start) / 2;
    long[] timings = new long[count];
    int[] amplitudes = new int[count];
    for (int i = 0; i < count; i++) {
      int amplitude = pattern[start + 2 * i + 1];
      timings[i] =
          strength > 1f && amplitude > 0
              ? Math.round(pattern[start + 2 * i] * strength)
              : pattern[start + 2 * i];
      amplitudes[i] = scaled(amplitude);
    }
    return amplitudeWaveformCreator.apply(timings, amplitudes);
  }

  /**
   * An amplitude at the strength set, which stays on, however weak, if it was on, and is at most
   * full strength.
   */
  private int scaled(int amplitude) {
    return amplitude <= 0
        ? amplitude
        : Math.max(1, Math.min((int) SCALE_MAX, Math.round(amplitude * strength)));
  }

  private VibrationEffect parseFallback(int[] patternDefinition, int patternLength) {
    final long[] pattern = new long[patternLength];
    for (int i = 0; i < patternLength; i++) {
      pattern[i] = patternDefinition[i];
    }

    if (strength < 1f && amplitudeWaveformCreator != null) {
      // The pattern alternates off and on times, starting with off.
      int[] amplitudes = new int[patternLength];
      for (int i = 1; i < patternLength; i += 2) {
        amplitudes[i] = scaled((int) SCALE_MAX);
      }
      return amplitudeWaveformCreator.apply(pattern, amplitudes);
    }
    return waveformCreator.apply(pattern);
  }
}
