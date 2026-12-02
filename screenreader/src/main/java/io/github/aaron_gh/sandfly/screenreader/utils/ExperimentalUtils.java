package io.github.aaron_gh.sandfly.screenreader.utils;

/** Reader class for build-time experimental flags. */
public final class ExperimentalUtils {

  public static boolean isExperimental() {
    return false;
  }

  public static int getAdditionalSandFlyServiceFlags() {
    // No flags in stable.
    return 0;
  }
}
