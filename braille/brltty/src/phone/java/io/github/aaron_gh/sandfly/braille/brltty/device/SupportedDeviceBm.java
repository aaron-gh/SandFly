package io.github.aaron_gh.sandfly.braille.brltty.device;

import android.util.Pair;
import io.github.aaron_gh.sandfly.braille.brltty.KeyNameMapBuilder;
import io.github.aaron_gh.sandfly.braille.brltty.R;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Supported device info for APH Refreshabraille. Secure connections get prematurely closed 50% of
 * the time by the Refreshabraille.
 */
public class SupportedDeviceBm extends SupportedDevice {
  private static final ImmutableList<Pattern> NAME_REGEXES =
      ImmutableList.of(Pattern.compile("Refreshabraille"));
  private static final ImmutableSet<Pair<Integer, Integer>> VENDOR_PROD_IDS =
      ImmutableSet.of(
          // Baum [Refreshabraille 18 (18 cells)]
          new Pair<>(0X0904, 0X3000),
          // Baum [Vario 40 (40 cells)]
          new Pair<>(0X0403, 0XFE70),
          // Baum [PocketVario (24 cells)]
          new Pair<>(0X0403, 0XFE71),
          // Baum [SuperVario 40 (40 cells)]
          new Pair<>(0X0403, 0XFE72),
          // Baum [SuperVario 32 (32 cells)]
          new Pair<>(0X0403, 0XFE73),
          // Baum [SuperVario 64 (64 cells)]
          new Pair<>(0X0403, 0XFE74));

  @Override
  public String driverCode() {
    return "bm";
  }

  @Override
  public boolean connectSecurely() {
    return false;
  }

  @Override
  public Map<String, Integer> friendlyKeyNames() {
    return new KeyNameMapBuilder()
        .dots8()
        .add("Left", R.string.key_JoystickLeft)
        .add("Right", R.string.key_JoystickRight)
        .add("Up", R.string.key_JoystickUp)
        .add("Down", R.string.key_JoystickDown)
        .add("Press", R.string.key_JoystickCenter)
        .routing()
        .add("Display2", R.string.key_APH_AdvanceLeft)
        .add("Display5", R.string.key_APH_AdvanceRight)
        .add("B9", R.string.key_Space)
        .add("B10", R.string.key_Space)
        .build();
  }

  @Override
  public Set<Pair<Integer, Integer>> vendorProdIds() {
    return VENDOR_PROD_IDS;
  }

  @Override
  public List<Pattern> nameRegexes() {
    return NAME_REGEXES;
  }
}
