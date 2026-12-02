/*
 * Copyright 2026 SandFly contributors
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

package com.google.android.accessibility.talkback.recognition

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaActionSound
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Size
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.google.android.accessibility.talkback.Feedback
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.TalkBackService
import com.google.android.accessibility.utils.Performance
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.ocr.LanguageTextRecognizer
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Takes one picture with the rear camera and shows it, then runs Describe image on it, so that the
 * description uses the AI service in use and offers follow-up questions as Describe image does.
 *
 * With Framing guidance on, text is recognized in camera frames before the picture is taken, and
 * the screen says which way to move the phone until the text is framed; see [PictureFraming]. The
 * picture is taken once the text is framed and the phone is still, or with the button. The
 * Framing guidance check box turns guidance on or off, also for the picture being taken.
 */
class PictureDescriptionActivity : ComponentActivity() {
  private val handler = Handler(Looper.getMainLooper())
  private val worker = Executors.newSingleThreadExecutor()
  private val shutter = MediaActionSound()
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(this) }
  private val sensors by lazy { getSystemService(SensorManager::class.java) }
  private val recognizer by lazy { LanguageTextRecognizer(this) }
  private var recognizerUsed = false
  private lateinit var picture: ImageView
  private lateinit var retake: Button
  private lateinit var framing: CheckBox
  private var cameraProvider: ProcessCameraProvider? = null
  private var capture: ImageCapture? = null
  private var taken = false
  private var capturing = false
  /** Whether this picture is taken with framing guidance, which the button can interrupt. */
  private var guided = false
  /** Whether the picture was asked for, so that it is taken once. Framing guidance only. */
  private var shot = false
  /** Whether the camera permission was refused, so that resuming does not ask for it again. */
  private var cameraRefused = false
  /** Counts [start] calls, so that the camera opened for an earlier one isn't bound. */
  private var starts = 0

  // Framing guidance, on the main thread unless said otherwise.
  private var analysis: ImageAnalysis? = null
  private var camera: Camera? = null
  private var guiding = false
  /** Changes when guidance stops, so that frames and text of an earlier run are dropped. */
  @Volatile private var generation = 0
  /** Whether a frame is being read for text. Set on the camera thread. */
  private val processing = AtomicBoolean(false)
  private var throttle = InstructionThrottle()
  private var steady = SteadyDetector()
  /** Whether the gyroscope says when the phone moves; without one, the text's position does. */
  private var gyroscopeListener: SensorEventListener? = null
  private var lightListener: SensorEventListener? = null
  private var torchOn = false
  private var textSeen = false
  private var lastText: TextBox? = null
  private val noTextCheck = Runnable {
    if (guiding && !textSeen) LiveRecognition.speak(getString(R.string.picture_framing_no_text), true)
  }

  private val cameraPermission =
    registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        cameraRefused = false
        start()
      } else {
        cameraRefused = true
        stop(R.string.live_recognition_camera_permission)
      }
    }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    title = getString(R.string.title_take_picture_and_describe)
    picture =
      ImageView(this).apply {
        contentDescription = getString(R.string.picture_description_image)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        isFocusable = true
        scaleType = ImageView.ScaleType.FIT_CENTER
      }
    retake =
      Button(this).apply {
        setText(R.string.picture_description_retake)
        isEnabled = false
        setOnClickListener {
          // With framing guidance, the button takes the picture while the camera is open.
          if (!capturing) startOrAsk() else if (guided) capture?.let { captureNow(it) }
        }
      }
    framing =
      CheckBox(this).apply {
        setText(R.string.title_pref_picture_framing_guidance)
        isChecked = PictureFraming.isOn(prefs)
        setOnCheckedChangeListener { _, checked -> setFraming(checked) }
      }
    setContentView(
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        fitsSystemWindows = true
        addView(picture, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        addView(retake)
        addView(framing)
      }
    )
  }

  /**
   * Turns Framing guidance on or off. A picture not taken yet is taken again from the start, with
   * or without guidance.
   */
  private fun setFraming(on: Boolean) {
    if (PictureFraming.isOn(prefs) == on) return
    prefs.edit { putBoolean(PictureFraming.GUIDANCE_PREF, on) }
    if (!capturing || shot) return
    // Delayed pictures and guidance steps of the camera opened before.
    handler.removeCallbacksAndMessages(null)
    capturing = false
    release()
    // The check box state is said first.
    start(interrupt = false)
  }

  override fun onResume() {
    super.onResume()
    // The setting can change in Settings while the screen is in the background.
    framing.isChecked = PictureFraming.isOn(prefs)
    if (taken || capturing || (cameraRefused && !hasCameraPermission())) return
    startOrAsk()
  }

  override fun onPause() {
    handler.removeCallbacksAndMessages(null)
    if (capturing) {
      capturing = false
      showRetake()
    }
    release()
    super.onPause()
  }

  override fun onDestroy() {
    worker.shutdown()
    shutter.release()
    if (recognizerUsed) recognizer.close()
    super.onDestroy()
  }

  private fun hasCameraPermission(): Boolean =
    checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

  private fun startOrAsk() {
    if (hasCameraPermission()) {
      start()
    } else {
      cameraPermission.launch(Manifest.permission.CAMERA)
    }
  }

  private fun start(interrupt: Boolean = true) {
    if (capturing) return
    val token = ++starts
    capturing = true
    taken = false
    guided = false
    shot = false
    retake.isEnabled = false
    val guide = PictureFraming.isOn(prefs)
    retake.setText(
      if (guide) R.string.picture_description_take else R.string.picture_description_retake
    )
    LiveRecognition.speak(
      getString(if (guide) R.string.picture_framing_point else R.string.picture_description_hold_steady),
      interrupt,
    )
    val future = ProcessCameraProvider.getInstance(this)
    future.addListener(
      {
        if (!capturing || token != starts) return@addListener
        try {
          val provider = future.get()
          cameraProvider = provider
          val newCapture = ImageCapture.Builder().build()
          provider.unbindAll()
          if (guide && bindGuided(provider, newCapture)) return@addListener
          provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, newCapture)
          capture = newCapture
          handler.postDelayed({ takePicture(newCapture) }, EXPOSURE_SETTLE_MS)
        } catch (e: Exception) {
          LogUtils.w(TAG, "Camera not opened: %s", e)
          stop(R.string.live_recognition_camera_error)
        }
      },
      ContextCompat.getMainExecutor(this),
    )
  }

  /**
   * Binds [use] with frame analysis for framing guidance and starts guidance. Returns false when
   * the camera can't run both, and the picture is then taken without guidance.
   */
  private fun bindGuided(provider: ProcessCameraProvider, use: ImageCapture): Boolean {
    val token = ++generation
    processing.set(false)
    val newAnalysis = createAnalysis(token)
    val newCamera =
      try {
        provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, use, newAnalysis)
      } catch (e: IllegalArgumentException) {
        LogUtils.w(TAG, "No frame analysis with picture capture: %s", e)
        newAnalysis.clearAnalyzer()
        provider.unbindAll()
        retake.setText(R.string.picture_description_retake)
        LiveRecognition.speak(getString(R.string.picture_description_hold_steady), true)
        return false
      }
    capture = use
    analysis = newAnalysis
    camera = newCamera
    guided = true
    startGuidance(newCamera)
    return true
  }

  /** Frames for framing guidance, a few each second, read for text while [token] is current. */
  private fun createAnalysis(token: Int): ImageAnalysis {
    val newAnalysis =
      ImageAnalysis.Builder()
        .setResolutionSelector(
          ResolutionSelector.Builder()
            .setResolutionStrategy(
              ResolutionStrategy(
                Size(1280, 720),
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
              )
            )
            .build()
        )
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
    var lastFrame = -FRAME_INTERVAL_MS
    newAnalysis.setAnalyzer(worker) { frame ->
      var took = false
      try {
        if (generation != token) return@setAnalyzer
        val now = SystemClock.elapsedRealtime()
        // Frames that come while one is read are dropped.
        if (now - lastFrame < FRAME_INTERVAL_MS || !processing.compareAndSet(false, true)) {
          return@setAnalyzer
        }
        took = true
        lastFrame = now
        val raw = frame.toBitmap()
        // Turned upright, as the screen shows it, so that the text's edges are the screen's.
        val rotation = frame.imageInfo.rotationDegrees
        val bitmap =
          if (rotation == 0) raw
          else
            Bitmap.createBitmap(
                raw,
                0,
                0,
                raw.width,
                raw.height,
                Matrix().apply { postRotate(rotation.toFloat()) },
                true,
              )
              .also { raw.recycle() }
        handler.post { recognize(bitmap, token) }
      } catch (e: Throwable) {
        // Includes OutOfMemoryError, which would otherwise stop the screen reader.
        LogUtils.w(TAG, "Frame not read: %s", e.javaClass.simpleName)
        if (took) processing.set(false)
        handler.post { if (generation == token) guidanceFailed() }
      } finally {
        frame.close()
      }
    }
    return newAnalysis
  }

  private fun startGuidance(newCamera: Camera) {
    guiding = true
    textSeen = false
    lastText = null
    throttle = InstructionThrottle()
    steady = SteadyDetector()
    retake.isEnabled = true
    handler.postDelayed(noTextCheck, NO_TEXT_MS)
    startGyroscope()
    if (PictureFraming.usesTorch(prefs) && newCamera.cameraInfo.hasFlashUnit()) startLight(newCamera)
  }

  /** Reads text in [bitmap], an upright frame, and recycles it. */
  private fun recognize(bitmap: Bitmap, token: Int) {
    val width = bitmap.width
    val height = bitmap.height
    fun done() {
      bitmap.recycle()
      processing.set(false)
    }
    if (generation != token || !guiding) {
      done()
      return
    }
    try {
      recognizerUsed = true
      recognizer
        .process(bitmap, 0)
        .addOnSuccessListener { result ->
          if (generation != token) return@addOnSuccessListener
          val boxes =
            result.textBlocks.mapNotNull { block ->
              block.boundingBox?.let { TextBox(it.left, it.top, it.right, it.bottom) }
            }
          onText(boxes, width, height)
        }
        .addOnFailureListener { e ->
          LogUtils.w(TAG, "Text recognition failed: %s", e.javaClass.simpleName)
          if (generation == token) guidanceFailed()
        }
        .addOnCompleteListener { done() }
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Text recognition failed: %s", e.javaClass.simpleName)
      done()
      guidanceFailed()
    }
  }

  private fun onText(boxes: List<TextBox>, width: Int, height: Int) {
    if (!guiding) return
    val now = SystemClock.elapsedRealtime()
    val text = PictureFraming.union(boxes, width, height)
    val previous = lastText
    lastText = text
    if (gyroscopeListener == null) {
      steady.update(now, text == null || previous == null || PictureFraming.moved(previous, text, width, height))
    }
    if (text == null) return
    textSeen = true
    val instruction = PictureFraming.decide(text, width, height)
    if (instruction == FramingInstruction.HOLD_STILL && steady.isSteady(now)) {
      val use = capture ?: return
      TalkBackService.getInstance()
        ?.feedbackReturner
        ?.returnFeedback(Performance.EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete))
      captureNow(use)
      return
    }
    throttle.next(instruction, now)?.let { LiveRecognition.speak(getString(it.text), true) }
  }

  /** Stops guidance, as text can't be recognized, and takes the picture as without guidance. */
  private fun guidanceFailed() {
    if (!guiding) return
    stopGuidance()
    val use = capture ?: return
    LiveRecognition.speak(getString(R.string.picture_description_hold_steady), true)
    handler.postDelayed({ captureNow(use) }, EXPOSURE_SETTLE_MS)
  }

  /** Takes the picture now, while framing guidance runs or after it failed. */
  private fun captureNow(use: ImageCapture) {
    if (!capturing || shot) return
    shot = true
    stopGuidance()
    retake.isEnabled = false
    takePicture(use)
  }

  /** Says whether the phone moves, from the gyroscope, for taking the picture when it is still. */
  private fun startGyroscope() {
    val manager = sensors ?: return
    val sensor = manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) ?: return
    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          val v = event.values
          if (v.size < 3) return
          steady.update(SystemClock.elapsedRealtime(), PictureFraming.rotating(v[0], v[1], v[2]))
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
      }
    if (manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI, handler)) {
      gyroscopeListener = listener
    }
  }

  /** Turns the torch on once the light sensor reads less than [DARK_LUX]. It stays on until release. */
  private fun startLight(target: Camera) {
    val manager = sensors ?: return
    val sensor = manager.getDefaultSensor(Sensor.TYPE_LIGHT) ?: return
    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          if (!guiding || torchOn || event.values.isEmpty() || event.values[0] >= DARK_LUX) return
          torchOn = true
          target.cameraControl.enableTorch(true)
          stopLight()
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
      }
    if (manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL, handler)) {
      lightListener = listener
    }
  }

  private fun stopLight() {
    lightListener?.let { sensors?.unregisterListener(it) }
    lightListener = null
  }

  /** Stops reading frames and sensors. The torch stays on until [release]. */
  private fun stopGuidance() {
    if (!guiding) return
    guiding = false
    generation++
    handler.removeCallbacks(noTextCheck)
    analysis?.clearAnalyzer()
    gyroscopeListener?.let { sensors?.unregisterListener(it) }
    gyroscopeListener = null
    stopLight()
  }

  private fun takePicture(use: ImageCapture) {
    // Changing Framing guidance no longer starts again.
    shot = true
    shutter.play(MediaActionSound.SHUTTER_CLICK)
    use.takePicture(
      worker,
      object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
          val bitmap =
            try {
              upright(image)
            } catch (e: RuntimeException) {
              LogUtils.w(TAG, "Picture not read: %s", e)
              null
            } finally {
              image.close()
            }
          handler.post {
            if (bitmap == null) stop(R.string.live_recognition_camera_error) else show(bitmap)
          }
        }

        override fun onError(exception: ImageCaptureException) {
          LogUtils.w(TAG, "Picture not taken: %s", exception)
          handler.post { stop(R.string.live_recognition_camera_error) }
        }
      },
    )
  }

  private fun upright(image: ImageProxy): Bitmap {
    val source = image.toBitmap()
    val scale = minOf(1f, MAX_SIDE.toFloat() / maxOf(source.width, source.height))
    val matrix =
      Matrix().apply {
        postScale(scale, scale)
        postRotate(image.imageInfo.rotationDegrees.toFloat())
      }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
  }

  private fun show(bitmap: Bitmap) {
    if (!capturing) return
    capturing = false
    taken = true
    release()
    picture.setImageBitmap(bitmap)
    showRetake()
    // Describe image describes the focused item, once it is on screen and has focus.
    handler.postDelayed(
      {
        picture.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
        handler.postDelayed(
          {
            TalkBackService.getInstance()
              ?.performCommand(getString(R.string.shortcut_value_describe_image))
          },
          DESCRIBE_DELAY_MS,
        )
      },
      DESCRIBE_DELAY_MS,
    )
  }

  private fun stop(message: Int) {
    capturing = false
    release()
    showRetake()
    LiveRecognition.speak(getString(message), true)
  }

  private fun showRetake() {
    retake.setText(R.string.picture_description_retake)
    retake.isEnabled = true
  }

  private fun release() {
    stopGuidance()
    if (torchOn) {
      torchOn = false
      camera?.cameraControl?.enableTorch(false)
    }
    camera = null
    capture?.let { cameraProvider?.unbind(it) }
    capture = null
    analysis?.let { cameraProvider?.unbind(it) }
    analysis = null
  }

  private companion object {
    const val TAG = "PictureDescription"
    const val EXPOSURE_SETTLE_MS = 1500L
    const val DESCRIBE_DELAY_MS = 400L
    const val MAX_SIDE = 1600
    /** At most three frames a second are read for text. */
    const val FRAME_INTERVAL_MS = 333L
    /** How long guidance looks for text before it says that there is none. */
    const val NO_TEXT_MS = 5_000L
    /** The light sensor reading, in lux, below which the torch is turned on. */
    const val DARK_LUX = 10f
  }
}
