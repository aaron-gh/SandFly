package io.github.aaron_gh.sandfly.screenreader;

import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import java.util.concurrent.ScheduledExecutorService;

/** Stub class. */
public class PeriodicLogSender {
  public PeriodicLogSender(SandFlyAnalytics analytics, long intervalInMinute) {}

  @VisibleForTesting
  public void setScheduler(ScheduledExecutorService scheduler) {}
}
