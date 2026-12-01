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

package com.google.android.accessibility.talkback.soundthemes

import org.robolectric.RuntimeEnvironment
import android.content.Context
import com.google.android.accessibility.talkback.individualfeedback.FeedbackItem
import com.google.android.accessibility.talkback.R
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ThemeGeneratorTest {
  private val focus = FeedbackItem("focus", R.string.individual_sound_focus)
  private val tick = FeedbackItem("tick", R.string.individual_sound_tick)

  /** A stereo 16-bit WAV: [silence] seconds of near silence, then a decaying tone. */
  private fun wav(rate: Int, silence: Double, seconds: Double, extraChunk: Boolean = false): ByteArray {
    val frames = (rate * seconds).toInt()
    val data = ByteBuffer.allocate(frames * 4).order(ByteOrder.LITTLE_ENDIAN)
    for (i in 0 until frames) {
      val t = i.toDouble() / rate
      val v = if (t < silence) 0.0005 * sin(t * 977) else sin(2 * PI * 800 * t) * exp(-(t - silence) * 25)
      val s = (v * 20000).toInt().toShort()
      data.putShort(s).putShort(s)
    }
    val list = if (extraChunk) 12 else 0
    val out = ByteBuffer.allocate(44 + list + frames * 4).order(ByteOrder.LITTLE_ENDIAN)
    out.put("RIFF".toByteArray()).putInt(36 + list + frames * 4).put("WAVE".toByteArray())
    out.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(2).putInt(rate).putInt(rate * 4).putShort(4).putShort(16)
    if (extraChunk) out.put("LIST".toByteArray()).putInt(4).put("INFO".toByteArray())
    out.put("data".toByteArray()).putInt(frames * 4).put(data.array())
    return out.array()
  }

  @Test
  fun readsStereoWavAsMono() {
    val pcm = GeneratedAudio.readWav(wav(48000, 0.1, 0.5, extraChunk = true))
    assertNotNull(pcm)
    assertEquals(48000, pcm!!.rate)
    assertEquals(24000, pcm.samples.size)
  }

  @Test
  fun rejectsFilesThatAreNotPcmWav() {
    assertNull(GeneratedAudio.readWav(ByteArray(0)))
    assertNull(GeneratedAudio.readWav("ID3 not a wave file at all".toByteArray()))
    val bad = wav(48000, 0.0, 0.1)
    // 0 channels.
    ByteBuffer.wrap(bad).order(ByteOrder.LITTLE_ENDIAN).putShort(22, 0)
    assertNull(GeneratedAudio.readWav(bad))
    val slow = wav(48000, 0.0, 0.1)
    // A sample rate too low to be real.
    ByteBuffer.wrap(slow).order(ByteOrder.LITTLE_ENDIAN).putInt(24, 10)
    assertNull(GeneratedAudio.readWav(slow))
  }

  @Test
  fun trimCutsSilenceLengthAndSetsPeak() {
    val pcm = GeneratedAudio.readWav(wav(48000, 0.3, 1.0))!!
    val cut = GeneratedAudio.trim(pcm, maxSeconds = 0.12, peakDb = -6.0)!!
    assertTrue(cut.seconds <= 0.12 + 1e-9)
    // The sound starts within the first few milliseconds.
    val firstLoud = cut.samples.indexOfFirst { abs(it) > 0.05f }
    assertTrue("onset at $firstLoud", firstLoud in 0..(48000 * 0.005).toInt())
    assertEquals(-6.0, GeneratedAudio.peakDb(cut), 0.1)
    // Faded out at the end.
    assertTrue(abs(cut.samples.last()) < 0.01f)
  }

  @Test
  fun trimEndsWhereTheSoundDiesAway() {
    val pcm = GeneratedAudio.readWav(wav(48000, 0.0, 1.0))!!
    // exp(-25 t) is 45 dB down after about 0.21 s.
    val cut = GeneratedAudio.trim(pcm, maxSeconds = 1.0, peakDb = -6.0)!!
    assertTrue("length ${cut.seconds}", cut.seconds in 0.18..0.26)
  }

  @Test
  fun silenceIsNotASound() {
    val silent = GeneratedAudio.Pcm(FloatArray(4800), 48000)
    assertNull(GeneratedAudio.trim(silent, 0.1, -6.0))
  }

  @Test
  fun writtenWavReadsBack() {
    val pcm = GeneratedAudio.readWav(wav(44100, 0.0, 0.2))!!
    val again = GeneratedAudio.readWav(GeneratedAudio.writeWav(pcm))!!
    assertEquals(44100, again.rate)
    assertEquals(pcm.samples.size, again.samples.size)
    for (i in pcm.samples.indices step 97) assertEquals(pcm.samples[i], again.samples[i], 0.001f)
  }

  @Test
  fun planIsParsedFromAnswerWithCodeBlock() {
    val answer =
      """
      ```json
      {"name": "Wood", "description": "Soft wood.", "style": "dry room",
       "sounds": {"focus": "One tap on a small block", "unknown": "ignored"}}
      ```
      """.trimIndent()
    val plan = ThemeGenerator.parsePlan(answer, listOf(focus, tick), "soft wood")!!
    assertEquals("Wood", plan.name)
    assertEquals("dry room", plan.style)
    assertEquals("One tap on a small block", plan.sounds["focus"]!!.prompt)
    // A sound left out gets a prompt from its name; unknown sounds are dropped.
    assertTrue(plan.sounds["tick"]!!.prompt.contains("tick"))
    assertEquals(setOf("focus", "tick"), plan.sounds.keys)
  }

  @Test
  fun planWithoutSoundsIsRefused() {
    assertNull(ThemeGenerator.parsePlan("no json here", listOf(focus), "x"))
    assertNull(ThemeGenerator.parsePlan("""{"name": "x", "style": "y"}""", listOf(focus), "x"))
  }

  @Test
  fun changeKeepsOrSetsLength() {
    val old = ThemeGenerator.Sound("tap", 0.2)
    assertEquals(ThemeGenerator.Sound("knock", 0.2), ThemeGenerator.parseChange("""{"prompt": "knock", "max_seconds": null}""", old))
    assertEquals(ThemeGenerator.Sound("knock", 3.0), ThemeGenerator.parseChange("""{"prompt": "knock", "max_seconds": 9}""", old))
    assertNull(ThemeGenerator.parseChange("""{"prompt": ""}""", old))
  }

  @Test
  fun planIsKeptWithTheTheme() {
    val context = RuntimeEnvironment.getApplication() as Context
    val directory = File(context.cacheDir, "generated").apply { deleteRecursively() }
    val theme = SoundTheme("generated", SoundThemeManifest(name = "Generated"), directory)
    val plan =
      ThemeGenerator.Plan("Generated", "d", "dry", linkedMapOf("focus" to ThemeGenerator.Sound("tap"), "tick" to ThemeGenerator.Sound("click", 0.5)))
    ThemeGenerator.savePlan(theme, plan)
    assertEquals(plan, ThemeGenerator.plan(theme))
    assertTrue(File(directory, "NOTICE.txt").readText().contains("focus: tap"))
  }

  @Test
  fun requestedLengthLeavesRoomAndStaysInRange() {
    assertEquals(0.5, ThemeGenerator.requestSeconds(0.06), 1e-9)
    assertEquals(1.1, ThemeGenerator.requestSeconds(0.8), 1e-9)
    assertEquals(30.0, ThemeGenerator.requestSeconds(60.0), 1e-9)
  }

  @Test
  fun shapeComesFromSandFlysOwnSound() {
    val context = RuntimeEnvironment.getApplication() as Context
    val shape = ThemeGenerator.shape(context, focus)
    // SandFly's focus sound is 0.06 s at -6 dB.
    assertEquals(0.12, shape.maxSeconds, 0.01)
    assertEquals(-6.0, shape.peakDb, 0.5)
  }

  @Test
  fun everyThemeSoundIsInAGroupOnce() {
    val keys = ThemeGenerator.groups().flatMap { group -> group.items.map { it.key } }
    assertEquals(keys.size, keys.toSet().size)
    assertTrue(ThemeGenerator.DEFAULT_SOUNDS.all { it in keys })
  }
}
