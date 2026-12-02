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
package com.google.android.accessibility.hunspell

import java.io.Closeable
import java.io.File

/** A Hunspell dictionary in UTF-8, for checking the spelling of words. Thread-safe. */
class Hunspell private constructor(private var pointer: Long) : Closeable {

  /** Whether [word] is spelled right. False once closed. */
  @Synchronized
  fun spell(word: String): Boolean {
    if (pointer == 0L || word.isEmpty() || word.length > MAX_WORD_LENGTH) return false
    return nativeSpell(pointer, word.toByteArray(Charsets.UTF_8))
  }

  @Synchronized
  override fun close() {
    if (pointer != 0L) nativeClose(pointer)
    pointer = 0L
  }

  companion object {
    /** Hunspell leaves longer words unchecked. */
    private const val MAX_WORD_LENGTH = 100

    private val loaded: Boolean by lazy {
      try {
        System.loadLibrary("sandfly_hunspell")
        true
      } catch (e: Throwable) {
        false
      }
    }

    /** Opens the dictionary of [aff] and [dic], or returns null if it can't. */
    fun open(aff: File, dic: File): Hunspell? {
      if (!loaded || !aff.isFile || !dic.isFile) return null
      val pointer = nativeOpen(aff.absolutePath, dic.absolutePath)
      return if (pointer == 0L) null else Hunspell(pointer)
    }

    @JvmStatic private external fun nativeOpen(aff: String, dic: String): Long

    @JvmStatic private external fun nativeSpell(pointer: Long, utf8: ByteArray): Boolean

    @JvmStatic private external fun nativeClose(pointer: Long)
  }
}
