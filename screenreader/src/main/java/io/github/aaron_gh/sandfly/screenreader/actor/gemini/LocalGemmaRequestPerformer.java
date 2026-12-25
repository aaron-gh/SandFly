/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.VisibleForTesting;
import com.android.volley.RequestQueue;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelStage;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.OnDeviceAiSettings;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.json.JSONObject;

/**
 * Sends Gemini requests to the cloud, to the model on the phone when the user chose on-device AI, or
 * to another AI service the user set up, for the {@link AiUse} of the requests. The choice is read
 * for each request, so changing it needs no restart.
 */
public class LocalGemmaRequestPerformer extends GeminiRestRequestPerformer {

  private final Context context;
  private final SharedPreferences prefs;
  private final LocalGemmaRunner runner;
  private final AiServiceRequestPerformer aiService;
  private final AiUse use;

  /**
   * For descriptions.
   *
   * @param announce speaks why the model on the phone could not answer, such as low memory
   */
  public LocalGemmaRequestPerformer(Context context, Consumer<String> announce) {
    this(context, announce, /* retryWhenBusy= */ true, AiUse.DESCRIPTIONS);
  }

  /**
   * @param announce speaks why the model on the phone could not answer, such as low memory
   * @param retryWhenBusy whether transient busy responses are retried after a pause
   * @param use what the requests are for, which chooses the AI service they go to
   */
  public LocalGemmaRequestPerformer(
      Context context, Consumer<String> announce, boolean retryWhenBusy, AiUse use) {
    super(context, retryWhenBusy);
    this.context = context.getApplicationContext();
    this.use = use;
    this.prefs = SharedPreferencesUtils.getSharedPreferences(context);
    ExecutorService worker =
        Executors.newSingleThreadExecutor(
            runnable -> {
              Thread thread = new Thread(runnable, "on-device-ai");
              thread.setDaemon(true);
              return thread;
            });
    ExecutorService canceller =
        Executors.newSingleThreadExecutor(
            runnable -> {
              Thread thread = new Thread(runnable, "on-device-ai-cancel");
              thread.setDaemon(true);
              return thread;
            });
    Handler mainHandler = new Handler(Looper.getMainLooper());
    this.runner =
        new LocalGemmaRunner(
            () -> LocalModelManager.Companion.get(this.context).llm(this.use),
            () -> LocalModelManager.Companion.get(this.context).currentLlm(this.use),
            worker,
            canceller,
            mainHandler::post,
            announce);
    this.aiService =
        new AiServiceRequestPerformer(this.context, retryWhenBusy, /* queueOverride= */ null, use);
  }

  @VisibleForTesting
  LocalGemmaRequestPerformer(
      Context context,
      AiServiceRequestPerformer aiService,
      RequestQueue queueOverride,
      AiUse use) {
    super(queueOverride, /* retryWhenBusy= */ true);
    this.context = context.getApplicationContext();
    this.use = use;
    this.prefs = SharedPreferencesUtils.getSharedPreferences(this.context);
    this.runner = null;
    this.aiService = aiService;
  }

  /**
   * Sets who is told, on the main thread, when the model on the phone starts loading and when it
   * starts on the prompt, for the request that is running. Null to tell no one.
   */
  public void setStageListener(@Nullable Consumer<ModelStage> listener) {
    runner.setStageListener(listener);
  }

  private boolean useOnDevice() {
    return LocalModelManager.Companion.get(context).answersRequests(use);
  }

  @Override
  public boolean isKeylessInitialized() {
    return useOnDevice() || AiService.isSetUp(prefs, use);
  }

  // The list of models is what every request comes through, the single address included, so this
  // is the one to override; overriding only the single address let requests go to Gemini.
  @Override
  public void performRequest(
      List<String> urls, String apiKey, JSONObject postData, GeminiRestResponseCallback callback) {
    if (useOnDevice()) {
      runner.run(postData, loggingFailures(callback));
    } else if (AiService.isSetUp(prefs, use)) {
      aiService.performRequest(
          AiService.INSTANCE.address(prefs, use),
          AiService.INSTANCE.model(prefs, use),
          AiService.INSTANCE.apiKeys(prefs, use),
          postData,
          loggingFailures(callback));
    } else {
      super.performRequest(urls, apiKey, postData, callback);
    }
  }

  @Override
  public void cancelExistingRequestIfNeeded() {
    runner.cancel();
    aiService.cancel();
    super.cancelExistingRequestIfNeeded();
  }

  @Override
  public void cancelOnTimeout() {
    runner.cancel();
    // An AI service may take up to 60 s on its first attempt; stop retries without dropping it.
    aiService.cancelRetries();
    super.cancelOnTimeout();
  }

  @Override
  public boolean hasPendingTransaction() {
    return runner.getHasPending() || super.hasPendingTransaction();
  }
}
