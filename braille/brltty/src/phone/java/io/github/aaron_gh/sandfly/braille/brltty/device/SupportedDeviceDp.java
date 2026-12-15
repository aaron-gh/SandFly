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
 * Supported device info for the Dot Pad: a pin graphic area and a braille text line. It connects
 * by USB or by its Bluetooth LE serial service.
 */
public class SupportedDeviceDp extends SupportedDevice {
  private static final ImmutableList<Pattern> NAME_REGEXES =
      ImmutableList.of(Pattern.compile("DotPad", Pattern.CASE_INSENSITIVE));

  @Override
  public String driverCode() {
    return "dp";
  }

  @Override
  public boolean connectSecurely() {
    return false;
  }

  @Override
  public Map<String, Integer> friendlyKeyNames() {
    return new KeyNameMapBuilder()
        .dots8()
        .routing()
        .add("Space", R.string.key_Space)
        .add("LeftShift", R.string.key_focus_LeftShift)
        .add("RightShift", R.string.key_focus_RightShift)
        .add("LeftControl", R.string.key_dp_LeftControl)
        .add("RightControl", R.string.key_dp_RightControl)
        .add("PanLeft", R.string.key_pan_left)
        .add("PanRight", R.string.key_pan_right)
        .add("NavLeft", R.string.key_dp_NavLeft)
        .add("NavRight", R.string.key_dp_NavRight)
        .add("NavUp", R.string.key_dp_NavUp)
        .add("NavDown", R.string.key_dp_NavDown)
        .add("NavCenter", R.string.key_dp_NavCenter)
        .add("LeftPrev", R.string.key_dp_LeftPrev)
        .add("LeftNext", R.string.key_dp_LeftNext)
        .add("RightPrev", R.string.key_dp_RightPrev)
        .add("RightNext", R.string.key_dp_RightNext)
        .add("F1", R.string.key_F1)
        .add("F2", R.string.key_F2)
        .add("F3", R.string.key_F3)
        .add("F4", R.string.key_F4)
        .build();
  }

  @Override
  public Set<Pair<Integer, Integer>> vendorProdIds() {
    return ImmutableSet.of(new Pair<>(0x0403, 0x6010));
  }

  @Override
  public List<Pattern> nameRegexes() {
    return NAME_REGEXES;
  }
}
