/*
 * Copyright (C) 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader;

import android.app.Application;
import android.os.Build;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderCommands;
import io.github.aaron_gh.sandfly.screenreader.apinames.DeprecatedApiNotification;
import io.github.aaron_gh.sandfly.screenreader.braille.BrailleDisplayCommands;
import io.github.aaron_gh.sandfly.screenreader.report.CrashLog;
import io.github.aaron_gh.sandfly.screenreader.report.ProblemReportSender;
import io.github.aaron_gh.sandfly.screenreader.migration.SettingsImporter;
import io.github.aaron_gh.sandfly.screenreader.network.NetworkForeground;
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher;
import io.github.aaron_gh.sandfly.screenreader.training.PageConfigMapperImpl;
import io.github.aaron_gh.sandfly.screenreader.training.SandFlyDisabledWarmingDialogImpl;
import io.github.aaron_gh.sandfly.screenreader.training.TrainingConfigMapperImpl;
import io.github.aaron_gh.sandfly.screenreader.training.TrainingSectionLoggerImpl;
import io.github.aaron_gh.sandfly.screenreader.training.content.TutorialContentSupplierImpl;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingActivityInterfaceInjector;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.content.TutorialContentInterfaceInjector;
import io.github.aaron_gh.sandfly.screenreader.userguide.SettingsGuideSections;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.mlkit.MlKitHelper;
import io.github.aaron_gh.sandfly.utils.preference.SettingsHelp;

/** A top level Application for TalkBack. */
public class SandFlyApplication extends Application {

  @Override
  public void onCreate() {
    super.onCreate();
    CrashLog.install(this);

    // Before anything loads the preferences, so settings from the old app ID are not overwritten.
    // Only Backtalk's main process imports them, not the notification reply's.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P
        || getPackageName().equals(Application.getProcessName())) {
      SettingsImporter.importIfNeeded(this);
    }
    // Its service runs in the main process, which makes the requests that need it.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        && getPackageName().equals(Application.getProcessName())) {
      NetworkForeground.initialize(this);
    }
    DeprecatedApiNotification.install(this);
    MlKitHelper.initialize(this);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        && Application.getProcessName().endsWith(":mlkit")) {
      // So that a problem report includes the log of ML Kit's process.
      ProblemReportSender.rememberProcess(this, "mlkit");
    }

    FormFactorUtils.initialize(this);
    PackageNameProvider.initialize(this);
    TrainingActivityInterfaceInjector.initialize(
        new TrainingConfigMapperImpl(),
        new PageConfigMapperImpl(),
        TrainingSectionLoggerImpl::new,
        SandFlyDisabledWarmingDialogImpl::new);
    TutorialContentInterfaceInjector.initialize(new TutorialContentSupplierImpl());
    ScreenReaderCommands.Provider.set(BrailleDisplayCommands.INSTANCE);
    // The Help action of settings screens opens their section of the user guide.
    SettingsHelp.setProvider(SettingsGuideSections.INSTANCE);
    // Settings screens opened by commands stack on a settings screen in front.
    SettingsScreenLauncher.install(this);
    // The screen reader runs in the main process, whose screens it tracks.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P
        || getPackageName().equals(Application.getProcessName())) {
      LeftTaskRemover.install(this);
    }
  }
}
