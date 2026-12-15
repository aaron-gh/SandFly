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

/** Supported device info for the Canute 360, nine rows of 40 cells, connected by USB. */
public class SupportedDeviceCn extends SupportedDevice {

  @Override
  public String driverCode() {
    return "cn";
  }

  @Override
  public boolean connectSecurely() {
    return false;
  }

  @Override
  public Map<String, Integer> friendlyKeyNames() {
    return new KeyNameMapBuilder()
        .add("Back", R.string.key_cn_Back)
        .add("Menu", R.string.key_cn_Menu)
        .add("Forward", R.string.key_Forward)
        .add("Help", R.string.key_cn_Help)
        .add("Refresh", R.string.key_cn_Refresh)
        .add("Line1", R.string.key_cn_Line1)
        .add("Line2", R.string.key_cn_Line2)
        .add("Line3", R.string.key_cn_Line3)
        .add("Line4", R.string.key_cn_Line4)
        .add("Line5", R.string.key_cn_Line5)
        .add("Line6", R.string.key_cn_Line6)
        .add("Line7", R.string.key_cn_Line7)
        .add("Line8", R.string.key_cn_Line8)
        .add("Line9", R.string.key_cn_Line9)
        .build();
  }

  @Override
  public Set<Pair<Integer, Integer>> vendorProdIds() {
    return ImmutableSet.of(new Pair<>(0x16C0, 0x05E1));
  }

  @Override
  public List<Pattern> nameRegexes() {
    return ImmutableList.of();
  }
}
