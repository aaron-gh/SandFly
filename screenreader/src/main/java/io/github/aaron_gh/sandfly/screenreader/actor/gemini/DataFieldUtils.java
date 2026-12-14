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


import android.graphics.Bitmap;
import android.graphics.Bitmap.CompressFormat;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Pair;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.auto.value.AutoValue;
import com.google.common.collect.ImmutableList;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Utility methods for generating/parsing the data of Gemini requests and responses. */
public class DataFieldUtils {

  private static final String TAG = "GeminiDataFieldUtils";

  private static final String CANDIDATES = "candidates";
  private static final String FINISH_REASON = "finishReason";
  private static final String CONTENT = "content";
  private static final String PARTS = "parts";
  private static final String TEXT = "text";
  private static final String SAFETY_RATINGS = "safetyRatings";
  private static final String SAFETY_SETTINGS = "safetySettings";
  private static final String GENERATION_CONFIG = "generationConfig";
  private static final String PROMPT_FEEDBACK = "promptFeedback";
  private static final String BLOCK_REASON = "blockReason";
  private static final String CATEGORY = "category";
  private static final String PROBABILITY = "probability";
  private static final String THRESHOLD = "threshold";
  private static final String CONTENTS = "contents";
  private static final String INLINE_DATA = "inlineData";
  private static final String MIME_TYPE = "mimeType";
  private static final String IMAGE_JPEG = "image/jpeg";
  private static final String DATA = "data";
  private static final String HARASSMENT_CATEGORY = "HARM_CATEGORY_HARASSMENT";
  private static final String HATE_SPEECH_CATEGORY = "HARM_CATEGORY_HATE_SPEECH";
  private static final String SEXUALLY_EXPLICIT_CATEGORY = "HARM_CATEGORY_SEXUALLY_EXPLICIT";
  private static final String DANGEROUS_CONTENT = "HARM_CATEGORY_DANGEROUS_CONTENT";
  private static final String ROLE = "role";
  private static final String USER = "user";

  private static final String HARM_PROBABILITY_LOW = "LOW";
  private static final String HARM_PROBABILITY_MEDIUM = "MEDIUM";
  private static final String HARM_PROBABILITY_HIGH = "HIGH";

  static final String FINISH_REASON_UNSPECIFIED = "FINISH_REASON_UNSPECIFIED";
  static final String FINISH_REASON_STOP = "STOP";

  private DataFieldUtils() {}

  public static JSONArray createSafetySettingsJson(
      String safetyThresholdHarassment,
      String safetyThresholdHateSpeech,
      String safetyThresholdSexuallyExplicit,
      String safetyThresholdDangerousContent)
      throws JSONException {
    return new JSONArray()
        .put(
            0,
            new JSONObject()
                .put(CATEGORY, HARASSMENT_CATEGORY)
                .put(THRESHOLD, safetyThresholdHarassment))
        .put(
            1,
            new JSONObject()
                .put(CATEGORY, HATE_SPEECH_CATEGORY)
                .put(THRESHOLD, safetyThresholdHateSpeech))
        .put(
            2,
            new JSONObject()
                .put(CATEGORY, SEXUALLY_EXPLICIT_CATEGORY)
                .put(THRESHOLD, safetyThresholdSexuallyExplicit))
        .put(
            3,
            new JSONObject()
                .put(CATEGORY, DANGEROUS_CONTENT)
                .put(THRESHOLD, safetyThresholdDangerousContent));
  }

  /**
   * Compresses a {@link Bitmap} to a base64 representation encoded as a string. It returns an empty
   * string if compression fails.
   */
  public static String encodeImage(Bitmap image) {
    byte[] byteArrayOutputStream = encodeImageToByteArray(image);
    if (byteArrayOutputStream == null) {
      return "";
    }
    return Base64.encodeToString(byteArrayOutputStream, Base64.NO_WRAP);
  }

  /**
   * Compresses a {@link Bitmap} to a base64 representation encoded as a byte array. It returns null
   * if compression fails.
   */
  public static byte[] encodeImageToByteArray(Bitmap image) {
    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
    if (!image.compress(CompressFormat.JPEG, 80, byteArrayOutputStream)) {
      LogUtils.e(TAG, "Bitmap compression failed!");
      return null;
    }
    return byteArrayOutputStream.toByteArray();
  }

  // Compresses images for AI requests off the main thread, one at a time. The thread ends when it
  // has nothing to do.
  private static final ThreadPoolExecutor IMAGE_ENCODER = createImageEncoder();

  private static ThreadPoolExecutor createImageEncoder() {
    ThreadPoolExecutor executor =
        new ThreadPoolExecutor(
            1,
            1,
            30,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(8),
            runnable -> {
              Thread thread = new Thread(runnable, "AI image encoder");
              thread.setDaemon(true);
              return thread;
            });
    executor.allowCoreThreadTimeOut(true);
    return executor;
  }

  /**
   * Compresses {@code image} as {@link #encodeImageToByteArray} does, on a background thread, and
   * then gives the bytes, or null when there is no image or compression fails, to {@code then} on
   * the main thread. With {@code recycle}, the image belongs to this call and is recycled after
   * compression. Otherwise a copy is compressed, so that the caller may recycle the image at once.
   */
  public static void encodeImageInBackground(
      @Nullable Bitmap image, boolean recycle, Consumer<byte @Nullable []> then) {
    encodeImageInBackground(image, recycle, /* keyOf= */ null, (bytes, key) -> then.accept(bytes));
  }

  /**
   * {@link #encodeImageInBackground(Bitmap, boolean, Consumer)}, which also gives {@code then} the
   * key that {@code keyOf} makes of the image on the background thread before compression, or null
   * without {@code keyOf} or when it fails.
   */
  public static void encodeImageInBackground(
      @Nullable Bitmap image,
      boolean recycle,
      @Nullable Function<Bitmap, @Nullable String> keyOf,
      BiConsumer<byte @Nullable [], @Nullable String> then) {
    Handler main = new Handler(Looper.getMainLooper());
    @Nullable Bitmap source = image;
    if (image != null && !recycle) {
      source =
          image.isRecycled()
              ? null
              : image.copy(
                  image.getConfig() == null ? Bitmap.Config.ARGB_8888 : image.getConfig(),
                  /* isMutable= */ false);
    }
    if (source == null) {
      main.post(() -> then.accept(null, null));
      return;
    }
    Bitmap toEncode = source;
    try {
      IMAGE_ENCODER.execute(
          () -> {
            byte @Nullable [] bytes = null;
            @Nullable String key = null;
            // An OutOfMemoryError while compressing would otherwise stop SandFly.
            try {
              if (!toEncode.isRecycled()) {
                if (keyOf != null) {
                  key = keyOf.apply(toEncode);
                }
                bytes = encodeImageToByteArray(toEncode);
              }
            } catch (Throwable e) {
              LogUtils.e(TAG, "Bitmap compression failed: %s", e);
            } finally {
              if (!toEncode.isRecycled()) {
                toEncode.recycle();
              }
            }
            byte @Nullable [] result = bytes;
            @Nullable String resultKey = key;
            main.post(() -> then.accept(result, resultKey));
          });
    } catch (RejectedExecutionException e) {
      LogUtils.e(TAG, "Too many images waiting for compression");
      toEncode.recycle();
      main.post(() -> then.accept(null, null));
    }
  }

  /** Creates a JSON object for the data body of a Gemini request. */
  public static JSONObject createPostDataJson(
      String command, String encodedImage, JSONArray safetySettings) throws JSONException {
    JSONObject prompt = new JSONObject();
    prompt.put(TEXT, command);

    JSONArray parts =
        new JSONArray()
            .put(0, prompt)
            .put(
                1,
                new JSONObject()
                    .put(
                        INLINE_DATA,
                        new JSONObject().put(MIME_TYPE, IMAGE_JPEG).put(DATA, encodedImage)));

    JSONObject postData = new JSONObject();
    postData.put(
        CONTENTS, new JSONArray().put(0, new JSONObject().put(ROLE, USER).put(PARTS, parts)));
    postData.put(SAFETY_SETTINGS, safetySettings);
    postData.put(GENERATION_CONFIG, createGenerationConfig(/* temperature= */ 0.0));
    LogUtils.v(TAG, "Message Body JSONArray parts:%s", parts);
    LogUtils.v(TAG, "Message Body JSONArray safetySettings:%s", safetySettings);

    return postData;
  }

  /** Creates a JSON object for the data body of a Gemini request with text only. */
  public static JSONObject createTextPostDataJson(String command, JSONArray safetySettings)
      throws JSONException {
    JSONArray parts = new JSONArray().put(0, new JSONObject().put(TEXT, command));
    JSONObject postData = new JSONObject();
    postData.put(
        CONTENTS, new JSONArray().put(0, new JSONObject().put(ROLE, USER).put(PARTS, parts)));
    postData.put(SAFETY_SETTINGS, safetySettings);
    postData.put(GENERATION_CONFIG, createGenerationConfig(/* temperature= */ 0.0));
    return postData;
  }

  private static JSONObject createGenerationConfig(double temperature) throws JSONException {
    return new JSONObject().put("temperature", temperature).put("topP", 0.85).put("topK", 1);
  }

  public static GeminiResponse parseGeminiResponse(JSONObject response) throws JSONException {
    GeminiResponse.Builder resultBuilder = GeminiResponse.builder();
    List<Pair<String, String>> safetyReasons = new ArrayList<>();
    if (response.has(CANDIDATES) && response.getJSONArray(CANDIDATES).length() > 0) {
      JSONArray candidates = response.getJSONArray(CANDIDATES);
      JSONObject scanObject = candidates.getJSONObject(0);
      resultBuilder.setFinishReason(scanObject.getString(FINISH_REASON));
      if (scanObject.has(CONTENT)) {
        resultBuilder.setText(
            scanObject.getJSONObject(CONTENT).getJSONArray(PARTS).getJSONObject(0).getString(TEXT));
      }
      if (scanObject.has(SAFETY_RATINGS)) {
        parseSafetyReason(scanObject.getJSONArray(SAFETY_RATINGS), safetyReasons);
      }
    }
    resultBuilder.setSafetyRatings(ImmutableList.copyOf(safetyReasons));
    if (response.has(PROMPT_FEEDBACK)) {
      JSONObject promptFeedback = response.getJSONObject(PROMPT_FEEDBACK);
      if (promptFeedback.has(BLOCK_REASON)) {
        resultBuilder.setBlockReason(promptFeedback.getString(BLOCK_REASON));
      }
    }

    return resultBuilder.build();
  }

  private static void matchProbability(
      String category, String probability, List<Pair<String, String>> safetyReasons) {
    switch (probability) {
      case HARM_PROBABILITY_LOW, HARM_PROBABILITY_MEDIUM, HARM_PROBABILITY_HIGH ->
          safetyReasons.add(new Pair<>(category, probability));
      default -> {}
    }
  }

  private static void parseSafetyReason(
      JSONArray safetyRatings, List<Pair<String, String>> safetyReasons) throws JSONException {
    for (int j = 0; j < safetyRatings.length(); j++) {
      JSONObject safetyRating = safetyRatings.getJSONObject(j);
      if (safetyRating.has(CATEGORY) && safetyRating.has(PROBABILITY)) {
        matchProbability(
            safetyRating.getString(CATEGORY), safetyRating.getString(PROBABILITY), safetyReasons);
      }
    }
  }

  /** Class holding the parsed response from Gemini service. */
  @AutoValue
  public abstract static class GeminiResponse {
    abstract @Nullable String text();

    abstract @Nullable String finishReason();

    abstract @Nullable String blockReason();

    abstract ImmutableList<Pair<String, String>> safetyRatings();

    static Builder builder() {
      return new AutoValue_DataFieldUtils_GeminiResponse.Builder()
          .setSafetyRatings(ImmutableList.of());
    }

    @AutoValue.Builder
    abstract static class Builder {

      abstract Builder setText(String value);

      abstract Builder setFinishReason(String value);

      abstract Builder setBlockReason(String value);

      abstract Builder setSafetyRatings(ImmutableList<Pair<String, String>> value);

      abstract GeminiResponse build();
    }
  }
}
