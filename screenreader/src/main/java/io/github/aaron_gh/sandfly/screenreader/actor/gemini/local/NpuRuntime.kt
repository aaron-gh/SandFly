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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.local

import android.content.Context
import android.util.Log
import io.github.aaron_gh.sandfly.screenreader.acceleration.Accelerators
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * The libraries through which LiteRT-LM reaches a phone's NPU. They are downloaded on the phones
 * that use them, from the packages that Google and Qualcomm publish on Maven, so that they are
 * neither in SandFly nor loaded on other phones, and checked against the hashes recorded here.
 *
 * - Google Tensor: LiteRT's dispatch library for Tensor.
 * - Snapdragon: LiteRT's dispatch library for Qualcomm, and Qualcomm's QNN runtime for the chip's
 *   Hexagon NPU. The dispatch library refuses a QNN runtime older than the QAIRT SDK it was built
 *   with, which for LiteRT 2.4.1 is QAIRT 2.52.0.
 *
 * [LITERT_VERSION] must match the LiteRT that LiteRT-LM depends on: LiteRT 2.4 loads only dispatch
 * libraries that export `LiteRtDispatchQueryInterface`, which those of 2.3 and older lack.
 */
object NpuRuntime {
  private const val TAG = "NpuRuntime"
  private const val MAX_LIBRARY_BYTES = 40L * 1024 * 1024
  private const val TIMEOUT_MS = 30_000

  private const val LITERT_VERSION = "2.4.1"
  private const val QNN_VERSION = "2.52.0"
  private const val GOOGLE_MAVEN = "https://dl.google.com/android/maven2/com/google/ai/edge/litert"
  private const val TENSOR_AAR =
    "$GOOGLE_MAVEN/litert-npu-runtime-google-tensor/$LITERT_VERSION/" +
      "litert-npu-runtime-google-tensor-$LITERT_VERSION.aar"
  private const val QUALCOMM_AAR =
    "$GOOGLE_MAVEN/litert-npu-runtime-qualcomm/$LITERT_VERSION/" +
      "litert-npu-runtime-qualcomm-$LITERT_VERSION.aar"
  private const val QNN_AAR =
    "https://repo1.maven.org/maven2/com/qualcomm/qti/qnn-runtime/$QNN_VERSION/" +
      "qnn-runtime-$QNN_VERSION.aar"

  /**
   * A library in the 64-bit ARM folder of a package. [preload] marks one that another library
   * opens by its bare name, which Android looks for only in SandFly's own library folder, so
   * [load] loads it from the download folder first.
   */
  private class Library(
    val packageUrl: String,
    val name: String,
    val sha256: String,
    val preload: Boolean = false,
  )

  private val TENSOR =
    listOf(
      Library(
        TENSOR_AAR,
        "libLiteRtDispatch_GoogleTensor.so",
        "c46a85d4362d77d1ce81eec8d990a2597372a30f874b78b1ad2b2d72d2a4874b",
      )
    )

  private val QUALCOMM_COMMON =
    listOf(
      Library(
        QUALCOMM_AAR,
        "libLiteRtDispatch_Qualcomm.so",
        "a5cdbc8da207eae2f9822fe6b19c61a8d26a584dbc71bb7a986b82195887a74e",
      ),
      Library(
        QNN_AAR,
        "libQnnHtp.so",
        "10cefeda0429dd2ebe022d1b7e026ca6b04c2e7245c14d292b1ac93bc2a49a4b",
        preload = true,
      ),
      Library(
        QNN_AAR,
        "libQnnSystem.so",
        "dfad964db348edb8c2f1b5c663029e8a4b3220fe547742de7429a9c172f8c3fd",
        preload = true,
      ),
    )

  /** The libraries for [chip]'s NPU, or empty when SandFly has none for it. */
  private fun librariesFor(chip: String): List<Library> =
    when (chip) {
      Accelerators.TENSOR_G5,
      Accelerators.TENSOR_G6 -> TENSOR
      Accelerators.SNAPDRAGON_8_ELITE ->
        QUALCOMM_COMMON +
          listOf(
            Library(
              QNN_AAR,
              "libQnnHtpV79Stub.so",
              "f0190e56f2069ad27f88b7b4d22482942da1258da9f7a54a568cdb4d4e387ae3",
              preload = true,
            ),
            Library(QNN_AAR, "libQnnHtpV79Skel.so", "3c65767ae10b2638be5e6893f284fd410ae76b0fa53ec617817c2ee3b91261ab"),
          )
      Accelerators.SNAPDRAGON_8_ELITE_GEN_5 ->
        QUALCOMM_COMMON +
          listOf(
            Library(
              QNN_AAR,
              "libQnnHtpV81Stub.so",
              "510c62597b69f10118dff4311cc9f7e36d5069a616ef7bee6d60866544043f3b",
              preload = true,
            ),
            Library(QNN_AAR, "libQnnHtpV81Skel.so", "6779807367876702654a0101933f8a39c05610c37e7ddead2c4928d27de989d6"),
          )
      else -> emptyList()
    }

  /** The folder that holds [chip]'s libraries, for LiteRT-LM's NPU backend. */
  fun directory(context: Context, chip: String) =
    File(context.filesDir, "npu-$chip-$LITERT_VERSION-$QNN_VERSION")

  /**
   * Downloads the libraries for [chip] that aren't on the phone yet, and returns their folder.
   * Blocks, so call it off the main thread.
   */
  @Synchronized
  @Throws(IOException::class)
  fun ensure(context: Context, chip: String): File {
    val libraries = librariesFor(chip)
    if (libraries.isEmpty()) throw IOException("No NPU libraries for $chip")
    val dir = directory(context, chip)
    deleteOtherVersions(context, dir)
    dir.mkdirs()
    libraries
      .filter { !File(dir, it.name).isFile }
      .groupBy { it.packageUrl }
      .forEach { (url, missing) -> extract(url, missing, dir) }
    return dir
  }

  /**
   * Loads the libraries for [chip] that are opened by bare name, from the folder that [ensure]
   * returned, into this process, so that LiteRT-LM's NPU backend finds them. Call it in the process
   * that runs the model, before the model loads.
   */
  @Throws(IOException::class)
  fun load(dir: File, chip: String) {
    for (library in librariesFor(chip).filter { it.preload }) {
      try {
        System.load(File(dir, library.name).path)
      } catch (e: UnsatisfiedLinkError) {
        throw IOException("Could not load ${library.name}: ${e.message}", e)
      }
    }
  }

  /** Deletes the folders of other chips and versions, such as those from before an update. */
  private fun deleteOtherVersions(context: Context, keep: File) {
    context.filesDir
      .listFiles { file -> file.isDirectory && file.name.startsWith("npu-") && file != keep }
      ?.forEach {
        if (it.deleteRecursively()) Log.i(TAG, "Deleted ${it.name}")
      }
  }

  /** Reads the package at [url] once, saving [libraries] from it into [dir]. */
  private fun extract(url: String, libraries: List<Library>, dir: File) {
    val wanted = libraries.associateBy { "jni/arm64-v8a/${it.name}" }.toMutableMap()
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
      connection.connectTimeout = TIMEOUT_MS
      connection.readTimeout = TIMEOUT_MS
      if (connection.responseCode != HttpURLConnection.HTTP_OK) {
        throw IOException("HTTP ${connection.responseCode} for $url")
      }
      ZipInputStream(connection.inputStream).use { zip ->
        while (wanted.isNotEmpty()) {
          val entry = zip.nextEntry ?: break
          val library = wanted.remove(entry.name) ?: continue
          save(zip, library, dir)
        }
      }
    } finally {
      connection.disconnect()
    }
    if (wanted.isNotEmpty()) throw IOException("Missing from $url: ${wanted.keys}")
  }

  private fun save(zip: ZipInputStream, library: Library, dir: File) {
    val part = File(dir, "${library.name}.part")
    try {
      val digest = MessageDigest.getInstance("SHA-256")
      var total = 0L
      part.outputStream().use { output ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
          val read = zip.read(buffer)
          if (read < 0) break
          total += read
          if (total > MAX_LIBRARY_BYTES) throw IOException("${library.name} is too large")
          digest.update(buffer, 0, read)
          output.write(buffer, 0, read)
        }
      }
      val hash = digest.digest().joinToString("") { "%02x".format(it) }
      if (hash != library.sha256) throw IOException("${library.name} doesn't match its hash")
      if (ModelFiles.moveIntoPlace(part, File(dir, library.name)) != null) {
        throw IOException("Could not save ${library.name}")
      }
      Log.i(TAG, "Installed ${library.name}")
    } finally {
      part.delete()
    }
  }
}
