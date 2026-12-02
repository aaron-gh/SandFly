/*
 * Copyright (C) 2024 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.training;

import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.screenreader.analytics.TalkBackAnalytics;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingActivityInterfaceInjector.TrainingSectionLogger;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingConfig;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingMetricStore;

// TODO: Move specific handset logging logic in TrainingActivity#logEnterPages to
//  TrainingSectionLoggerImpl in overlay/handset.
/**
 * A logger for {@link TalkBackAnalytics.TrainingSectionId} events in an activity session on
 * Handset.
 */
public class TrainingSectionLoggerImpl implements TrainingSectionLogger {

  public TrainingSectionLoggerImpl(TrainingMetricStore trainingMetricStore) {}

  @Override
  public void logEnterSection(TrainingConfig config, @Nullable PageConfig pageConfig) {}
}
