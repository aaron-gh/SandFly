package io.github.aaron_gh.sandfly.screenreader;

import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.analytics.TalkBackAnalytics;
import java.util.concurrent.ScheduledExecutorService;

/** Stub class. */
public class PeriodicLogSender {
  public PeriodicLogSender(TalkBackAnalytics analytics, long intervalInMinute) {}

  @VisibleForTesting
  public void setScheduler(ScheduledExecutorService scheduler) {}
}
