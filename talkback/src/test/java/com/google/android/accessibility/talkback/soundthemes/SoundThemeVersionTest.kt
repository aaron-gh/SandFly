package com.google.android.accessibility.talkback.soundthemes

import android.content.Context
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** A theme's version, which the SandFly directory and theme updates compare. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SoundThemeVersionTest {
  private fun parse(json: String) = SoundThemeManifest.parse(json, emptySet(), "Fallback")

  @Test
  fun versionIsReadAsText() {
    assertEquals("1.2", parse("""{"name": "Rain", "version": "1.2"}""").version)
    assertEquals("2", parse("""{"name": "Rain", "version": 2}""").version)
    assertNull(parse("""{"name": "Rain"}""").version)
    assertNull(parse("""{"name": "Rain", "version": "  "}""").version)
  }

  @Test
  fun versionIsWritten() {
    val manifest = SoundThemeManifest(name = "Rain", version = "3.1")
    assertEquals("3.1", parse(manifest.toJson()).version)
  }

  @Test
  fun originsAreKeptAndForgotten() {
    val context: Context = RuntimeEnvironment.getApplication()
    SoundThemeOrigins.set(context, "rain", "sandfly-directory\nabc", null)
    SoundThemeOrigins.set(context, "wind", "https://github.com/a/b\nwind.zip", "sha1")
    assertEquals(SoundThemeOrigins.Origin("sandfly-directory\nabc", null), SoundThemeOrigins.get(context, "rain"))
    assertEquals("sha1", SoundThemeOrigins.get(context, "wind")?.tag)
    SoundThemeOrigins.remove(context, "rain")
    assertNull(SoundThemeOrigins.get(context, "rain"))
    assertEquals(setOf("wind"), SoundThemeOrigins.all(context).keys)
  }
}
