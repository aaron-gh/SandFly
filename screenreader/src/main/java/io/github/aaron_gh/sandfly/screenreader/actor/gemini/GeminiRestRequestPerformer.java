/*
 * Copyright (C) 2024 The Android Open Source Project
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
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Network;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.BasicNetwork;
import com.android.volley.toolbox.DiskBasedCache;
import com.android.volley.toolbox.HurlStack;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils.GeminiResponse;
import io.github.aaron_gh.sandfly.screenreader.network.NetworkForeground;
import io.github.aaron_gh.sandfly.screenreader.report.AiResponseReport;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableList;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

/** Performs Gemini REST requests. */
public class GeminiRestRequestPerformer {
  private static final String TAG = "GeminiRequest";
  private static final String API_KEY_HEADER = "x-goog-api-key";
  private static final int TIMEOUT_MS = 30_000;

  /**
   * How long a model that has another after it is given before the next is asked instead. Models
   * slow down when they are in high demand, and the lighter model behind usually answers in seconds.
   */
  private static final int TIMEOUT_BEFORE_NEXT_MODEL_MS = 25_000;

  /** The last model gets what is left of this, so the answer comes before the user gives up. */
  private static final int TOTAL_TIMEOUT_MS = 50_000;

  /** The least a model that is asked is given, in milliseconds. */
  private static final int MIN_TIMEOUT_MS = 8_000;

  /** Models that rejected the thinking setting, and are asked without one from then on. */
  private static final Set<String> modelsWithoutThinkingSetting = ConcurrentHashMap.newKeySet();
  // Retrying a request that timed out sends and pays for the same slow request again.
  private static final int MAX_RETRIES = 0;

  /**
   * How long to wait before asking every model again when each answered that it is busy (HTTP 500
   * and above, such as 503 when a model is overloaded), which often passes within seconds.
   */
  private static final long[] BUSY_RETRY_DELAYS_MS = {1_000, 2_000, 4_000, 8_000};

  /** No retry starts later than this after the first request, so the answer comes in time. */
  private static final long RETRY_WINDOW_MS = 20_000;

  interface GeminiRestResponseCallback {
    void onResponse(GeminiResponse response);

    void onFailure(GeminiFailure failure);

    void onCancelled();

    /**
     * Whether the answer's text is passed on as it arrives, through {@link #onChunk}. The request is
     * then streamed; other requests are sent as one.
     */
    default boolean streams() {
      return false;
    }

    /** A piece of the answer's text, on the main thread, before {@link #onResponse}. */
    default void onChunk(String text) {}
  }

  /** Sends a streamed Gemini request; a fake one in tests. */
  interface StreamTransport {
    OnlineAiStream.Cancellable stream(
        String url,
        String apiKey,
        JSONObject body,
        int readTimeoutMs,
        OnlineAiStream.Listener listener);
  }

  private final RequestQueue requestQueue;
  private final StreamTransport streamTransport;
  /** The streamed requests that are running, so that cancelling stops them. */
  private final Set<OnlineAiStream.Cancellable> activeStreams = ConcurrentHashMap.newKeySet();
  private final Handler handler = new Handler(Looper.getMainLooper());
  /** Marks the retries waiting to be sent, so that cancelling drops them. */
  private final Object retryToken = new Object();
  private final Object requestTag = new Object();
  private final AtomicLong cancelGeneration = new AtomicLong();
  private final boolean retryWhenBusy;

  public GeminiRestRequestPerformer(Context context) {
    this(sharedQueue(context), /* retryWhenBusy= */ true);
  }

  public GeminiRestRequestPerformer(Context context, boolean retryWhenBusy) {
    this(sharedQueue(context), retryWhenBusy);
  }

  GeminiRestRequestPerformer(RequestQueue requestQueue) {
    this(requestQueue, /* retryWhenBusy= */ true);
  }

  GeminiRestRequestPerformer(RequestQueue requestQueue, boolean retryWhenBusy) {
    this(requestQueue, retryWhenBusy, OnlineAiStream::streamGemini);
  }

  GeminiRestRequestPerformer(
      RequestQueue requestQueue, boolean retryWhenBusy, StreamTransport streamTransport) {
    this.requestQueue = requestQueue;
    this.retryWhenBusy = retryWhenBusy;
    this.streamTransport = streamTransport;
  }

  private static @Nullable RequestQueue sharedQueue;

  /** The cache directory that Volley.newRequestQueue uses. */
  private static final String VOLLEY_CACHE_DIR = "volley";

  /**
   * The one request queue for AI requests. Each queue starts five threads that run until it is
   * stopped, and performers are made at every service start. Built as Volley.newRequestQueue
   * builds it, with each request run through {@link NetworkForeground}.
   */
  static synchronized RequestQueue sharedQueue(Context context) {
    if (sharedQueue == null) {
      BasicNetwork basic = new BasicNetwork(new HurlStack());
      Network network =
          request -> {
            NetworkForeground.Lease lease = NetworkForeground.acquire();
            try {
              return basic.performRequest(request);
            } finally {
              lease.release();
            }
          };
      File cache = new File(context.getApplicationContext().getCacheDir(), VOLLEY_CACHE_DIR);
      sharedQueue = new RequestQueue(new DiskBasedCache(cache), network);
      sharedQueue.start();
    }
    return sharedQueue;
  }

  public boolean isKeylessInitialized() {
    return false;
  }

  /**
   * Performs an HTTP POST request to the given URL with the specified message body. The API key, if
   * not empty, goes in a header rather than the URL, because Volley and the system log URLs.
   */
  public void performRequest(
      String url,
      String apiKey,
      JSONObject postData,
      GeminiRestResponseCallback unloggedCallback) {
    performRequest(ImmutableList.of(url), apiKey, postData, unloggedCallback);
  }

  /**
   * Asks the first of [urls], one per model. When a model is busy or its usage limit is reached,
   * the next is asked at once; when every model is busy, all are asked again after a pause.
   */
  public void performRequest(
      List<String> urls,
      String apiKey,
      JSONObject postData,
      GeminiRestResponseCallback unloggedCallback) {
    // Callers that pass no URLs rely on another service, which can stop being set up meanwhile,
    // such as a SandFly Pro code that was revoked during live recognition.
    if (urls.isEmpty()) {
      loggingFailures(unloggedCallback).onFailure(GeminiFailure.other("No AI service is set up"));
      return;
    }
    List<String> parsedKeys = GeminiApiKey.INSTANCE.parseKeys(apiKey);
    List<String> allKeys = parsedKeys.isEmpty() ? ImmutableList.of("") : parsedKeys;
    List<String> initialKeys =
        allKeys.get(0).isEmpty()
            ? allKeys
            : ApiKeyPool.availableKeys(
                AiProvider.GEMINI.getId(), allKeys, modelOf(urls.get(0)));
    send(
        urls,
        allKeys,
        initialKeys,
        0,
        postData,
        loggingFailures(unloggedCallback),
        0,
        0,
        SystemClock.uptimeMillis(),
        cancelGeneration.get(),
        /* sawBusy= */ false);
  }

  private void send(
      List<String> urls,
      List<String> allKeys,
      List<String> keysForModel,
      int keyIndex,
      JSONObject postData,
      GeminiRestResponseCallback callback,
      int model,
      int round,
      long firstAt,
      long gen,
      boolean sawBusy) {
    if (gen != cancelGeneration.get()) {
      return;
    }
    String apiKey = keysForModel.get(keyIndex);
    String url = urls.get(model);
    String modelName = modelOf(url);
    boolean thinkingSetting = !modelsWithoutThinkingSetting.contains(modelName);
    JSONObject body = postData;
    if (thinkingSetting) {
      try {
        body = withLeastThinking(postData, modelName);
      } catch (JSONException e) {
        thinkingSetting = false;
      }
    }
    boolean sentThinkingSetting = thinkingSetting && body != postData;
    if (callback.streams()) {
      sendStreaming(
          urls,
          allKeys,
          keysForModel,
          keyIndex,
          url,
          modelName,
          apiKey,
          postData,
          body,
          sentThinkingSetting,
          callback,
          model,
          round,
          firstAt,
          gen,
          sawBusy);
      return;
    }
    JsonObjectRequest stringRequest =
        new JsonObjectRequest(
            Request.Method.POST,
            url,
            body,
            response -> {
              if (gen != cancelGeneration.get()) {
                return;
              }
              try {
                GeminiResponse result = DataFieldUtils.parseGeminiResponse(response);
                ApiKeyPool.noteSuccess(AiProvider.GEMINI.getId(), apiKey);
                callback.onResponse(result);
              } catch (JSONException e) {
                callback.onFailure(GeminiFailure.other("Could not read the answer: " + e));
              }
            },
            error -> {
              if (gen != cancelGeneration.get()) {
                return;
              }
              handleFailure(
                  urls,
                  allKeys,
                  keysForModel,
                  keyIndex,
                  modelName,
                  apiKey,
                  postData,
                  sentThinkingSetting,
                  GeminiFailure.fromVolleyError(error),
                  error.networkResponse == null ? null : error.networkResponse.headers,
                  callback,
                  model,
                  round,
                  firstAt,
                  gen,
                  sawBusy);
            }) {
          @Override
          public Map<String, String> getHeaders() throws AuthFailureError {
            if (TextUtils.isEmpty(apiKey)) {
              return super.getHeaders();
            }
            Map<String, String> headers = new HashMap<>(super.getHeaders());
            headers.put(API_KEY_HEADER, apiKey);
            return headers;
          }
        };

    stringRequest.setTag(requestTag);
    stringRequest.setRetryPolicy(
        new DefaultRetryPolicy(
            timeoutMs(model + 1 < urls.size(), Math.max(0L, SystemClock.uptimeMillis() - firstAt)),
            MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    requestQueue.add(stringRequest);
  }

  /**
   * Streams the request to the model at {@code url}. A failure before any text arrived is handled as
   * one of a request sent as one; after text arrived, the request isn't sent again.
   */
  private void sendStreaming(
      List<String> urls,
      List<String> allKeys,
      List<String> keysForModel,
      int keyIndex,
      String url,
      String modelName,
      String apiKey,
      JSONObject postData,
      JSONObject body,
      boolean sentThinkingSetting,
      GeminiRestResponseCallback callback,
      int model,
      int round,
      long firstAt,
      long gen,
      boolean sawBusy) {
    int readTimeoutMs =
        timeoutMs(model + 1 < urls.size(), Math.max(0L, SystemClock.uptimeMillis() - firstAt));
    OnlineAiStream.Cancellable[] call = new OnlineAiStream.Cancellable[1];
    OnlineAiStream.Listener listener =
        new OnlineAiStream.Listener() {
          @Override
          public void onChunk(String delta) {
            handler.post(
                () -> {
                  if (gen == cancelGeneration.get()) {
                    callback.onChunk(delta);
                  }
                });
          }

          @Override
          public void onComplete(GeminiResponse response) {
            handler.post(
                () -> {
                  activeStreams.remove(call[0]);
                  if (gen == cancelGeneration.get()) {
                    ApiKeyPool.noteSuccess(AiProvider.GEMINI.getId(), apiKey);
                    callback.onResponse(response);
                  }
                });
          }

          @Override
          public void onFailure(
              GeminiFailure failure,
              @Nullable Map<String, String> headers,
              boolean emittedAnyChunk) {
            handler.post(
                () -> {
                  activeStreams.remove(call[0]);
                  if (gen != cancelGeneration.get()) {
                    return;
                  }
                  if (emittedAnyChunk) {
                    callback.onFailure(failure);
                    return;
                  }
                  handleFailure(
                      urls,
                      allKeys,
                      keysForModel,
                      keyIndex,
                      modelName,
                      apiKey,
                      postData,
                      sentThinkingSetting,
                      failure,
                      headers,
                      callback,
                      model,
                      round,
                      firstAt,
                      gen,
                      sawBusy);
                });
          }
        };
    call[0] = streamTransport.stream(url, apiKey, body, readTimeoutMs, listener);
    activeStreams.add(call[0]);
  }

  /**
   * Asks the next model, asks again after a pause, or reports {@code failure}, as for a request
   * that got no answer from the model at {@code urls[model]}.
   */
  private void handleFailure(
      List<String> urls,
      List<String> allKeys,
      List<String> keysForModel,
      int keyIndex,
      String modelName,
      String apiKey,
      JSONObject postData,
      boolean sentThinkingSetting,
      GeminiFailure failure,
      @Nullable Map<String, String> headers,
      GeminiRestResponseCallback callback,
      int model,
      int round,
      long firstAt,
      long gen,
      boolean sawBusy) {
    long now = SystemClock.uptimeMillis();
    GeminiFailure.Kind kind = failure.getKind();
    if (sentThinkingSetting && rejectedThinkingSetting(failure)) {
      LogUtils.w(
          TAG,
          "%s, asking again without the thinking setting: %s",
          modelName,
          failure.getLogMessage());
      modelsWithoutThinkingSetting.add(modelName);
      send(urls, allKeys, keysForModel, keyIndex, postData, callback, model, round, firstAt, gen, sawBusy);
      return;
    }
    boolean rotateKey =
        ApiKeyPool.onFailure(
            AiProvider.GEMINI.getId(), apiKey, modelName, failure, allKeys.size());
    if (rotateKey && keyIndex + 1 < keysForModel.size()) {
      LogUtils.w(
          TAG, "%s, quota reached, trying next API key: %s", modelName, failure.getLogMessage());
      send(
          urls,
          allKeys,
          keysForModel,
          keyIndex + 1,
          postData,
          callback,
          model,
          round,
          firstAt,
          gen,
          sawBusy);
      return;
    }
    boolean busy = kind == GeminiFailure.Kind.BUSY;
    boolean nextSawBusy = sawBusy || busy;
    boolean another =
        busy || kind == GeminiFailure.Kind.QUOTA || kind == GeminiFailure.Kind.TIMEOUT;
    if (another && model + 1 < urls.size() && now - firstAt < RETRY_WINDOW_MS) {
      LogUtils.w(TAG, "%s, asking the next model: %s", modelName, failure.getLogMessage());
      String nextModelName = modelOf(urls.get(model + 1));
      List<String> nextKeys =
          allKeys.get(0).isEmpty()
              ? allKeys
              : ApiKeyPool.availableKeys(AiProvider.GEMINI.getId(), allKeys, nextModelName);
      send(urls, allKeys, nextKeys, 0, postData, callback, model + 1, round, firstAt, gen, nextSawBusy);
      return;
    }
    boolean hasRetryAfter = headers != null && GeminiFailure.hasRetryAfter(headers);
    boolean retryable =
        busy || (kind == GeminiFailure.Kind.QUOTA && (nextSawBusy || hasRetryAfter));
    long retryAfterMs = headers == null ? 0L : GeminiFailure.parseRetryAfterMs(headers);
    long delayMs = busyRetryDelayMs(round, retryAfterMs);
    long elapsedMs = Math.max(0L, now - firstAt);
    if (retryWhenBusy
        && retryable
        && round < BUSY_RETRY_DELAYS_MS.length
        && elapsedMs + delayMs <= RETRY_WINDOW_MS) {
      LogUtils.w(
          TAG, "Gemini is busy, asking again in %d ms: %s", delayMs, failure.getLogMessage());
      handler.postAtTime(
          () -> {
            if (gen == cancelGeneration.get()) {
              List<String> retryKeys =
                  allKeys.get(0).isEmpty()
                      ? allKeys
                      : ApiKeyPool.availableKeys(
                          AiProvider.GEMINI.getId(), allKeys, modelOf(urls.get(0)));
              send(urls, allKeys, retryKeys, 0, postData, callback, 0, round + 1, firstAt, gen, false);
            }
          },
          retryToken,
          now + delayMs);
      return;
    }
    callback.onFailure(failure);
  }

  /** Delay before retrying after a busy response in [round], respecting any `Retry-After`. */
  static long busyRetryDelayMs(int round, long retryAfterMs) {
    if (round < 0 || round >= BUSY_RETRY_DELAYS_MS.length) {
      return Math.max(0L, retryAfterMs);
    }
    return Math.max(BUSY_RETRY_DELAYS_MS[round], Math.max(0L, retryAfterMs));
  }

  /**
   * How long to wait for a model, [elapsedMs] after the first request: a model with another after
   * it gets [TIMEOUT_BEFORE_NEXT_MODEL_MS], and the last gets what is left of [TOTAL_TIMEOUT_MS].
   */
  static int timeoutMs(boolean anotherModelAfter, long elapsedMs) {
    int cap = anotherModelAfter ? TIMEOUT_BEFORE_NEXT_MODEL_MS : TIMEOUT_MS;
    if (elapsedMs <= 0) {
      return cap;
    }
    return (int) Math.max(MIN_TIMEOUT_MS, Math.min(cap, TOTAL_TIMEOUT_MS - elapsedMs));
  }

  /**
   * Returns a copy of [postData] asking [model] to think as little as it can, which is most of the
   * time a thinking model takes, or [postData] itself for a model that doesn't think. Gemini 2.5
   * takes a thinking budget, which 0 turns off; Gemini 3 and later, and the -latest names, take a
   * thinking level, whose least is minimal.
   */
  public static JSONObject withLeastThinking(JSONObject postData, String model) throws JSONException {
    JSONObject thinkingConfig;
    if (model.startsWith("gemini-2.5")) {
      thinkingConfig = new JSONObject().put("thinkingBudget", 0);
    } else if (model.startsWith("gemini-1") || model.startsWith("gemini-2.0")) {
      return postData;
    } else {
      thinkingConfig = new JSONObject().put("thinkingLevel", "minimal");
    }
    JSONObject copy = new JSONObject(postData.toString());
    JSONObject generationConfig = copy.optJSONObject("generationConfig");
    if (generationConfig == null) {
      generationConfig = new JSONObject();
      copy.put("generationConfig", generationConfig);
    }
    generationConfig.put("thinkingConfig", thinkingConfig);
    return copy;
  }

  /** Whether the model refused the request because of its thinking setting. */
  static boolean rejectedThinkingSetting(GeminiFailure failure) {
    return failure.getStatusCode() == 400
        && failure.getMessage().toLowerCase(Locale.ROOT).contains("thinking");
  }

  /**
   * Wraps the callback so that each failure is logged at error level, which is logged at every log
   * output level, and each answer is kept for Report AI response. Every request to an AI model goes
   * through it: Gemini, an AI service and the on-device model.
   */
  static GeminiRestResponseCallback loggingFailures(GeminiRestResponseCallback callback) {
    return new GeminiRestResponseCallback() {
      @Override
      public boolean streams() {
        return callback.streams();
      }

      @Override
      public void onChunk(String text) {
        callback.onChunk(text);
      }

      @Override
      public void onResponse(GeminiResponse response) {
        AiResponseReport.record(response.text());
        callback.onResponse(response);
      }

      @Override
      public void onFailure(GeminiFailure failure) {
        LogUtils.e(TAG, "Gemini request failed: %s", failure.getLogMessage());
        callback.onFailure(failure);
      }

      @Override
      public void onCancelled() {
        callback.onCancelled();
      }
    };
  }

  /** The model in a request [url], for the log. */
  private static String modelOf(String url) {
    int start = url.lastIndexOf('/') + 1;
    int end = url.indexOf(':', start);
    return end > start ? url.substring(start, end) : url;
  }

  /** Cancels any in-flight request and drops retries waiting to be sent. */
  public void cancelExistingRequestIfNeeded() {
    cancelGeminiRequests();
  }

  /** Cancels any in-flight Gemini request and pending retries when the actor's timeout expires. */
  public void cancelOnTimeout() {
    cancelGeminiRequests();
  }

  private void cancelGeminiRequests() {
    cancelGeneration.incrementAndGet();
    handler.removeCallbacksAndMessages(retryToken);
    requestQueue.cancelAll(requestTag);
    for (OnlineAiStream.Cancellable call : activeStreams) {
      call.cancel();
    }
    activeStreams.clear();
  }

  public boolean hasPendingTransaction() {
    return false;
  }
}
