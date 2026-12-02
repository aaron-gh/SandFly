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

package com.google.android.accessibility.talkback.shizuku

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.SystemClock
import android.util.Log
import android.view.Display
import android.view.MotionEvent
import android.view.Surface
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * A touch screen made through /dev/uhid, which the shell user may open, for touches from another
 * phone under remote control. Its touches come in through Android's input reader like the real
 * screen's, so the accessibility input filter and the screen reader's touch exploration see them;
 * touches injected with injectInputEvent go past the filter, straight to apps.
 *
 * A HID multi-touch digitizer of [MAX_CONTACTS] contacts, positions 0 to [MAX_POSITION] across the
 * display in its natural orientation. The kernel's hid-multitouch driver turns its reports into
 * multi-touch events. The device goes when touch mode ends, with the audio recording, or after [IDLE_MS] without touches.
 */
internal class VirtualTouchscreen private constructor(
  private val context: Context?,
  // Kept for the device's life: once collected, it closes the descriptor that the streams share,
  // and the kernel removes the touch screen.
  private val file: java.io.RandomAccessFile,
) {
  private val output = FileOutputStream(file.fd)
  private val input = FileInputStream(file.fd)
  @Volatile private var closed = false
  @Volatile private var lastUse = SystemClock.uptimeMillis()
  private val reader = Thread({ readLoop() }, "VirtualTouchscreen").apply { isDaemon = true }

  /** Sends the contacts of [event], given in the display's current orientation, as a report. */
  @Synchronized
  fun send(event: MotionEvent) {
    lastUse = SystemClock.uptimeMillis()
    val display = context?.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY)
    val size = android.graphics.Point()
    @Suppress("DEPRECATION") display?.getRealSize(size)
    val width = size.x.coerceAtLeast(1).toFloat()
    val height = size.y.coerceAtLeast(1).toFloat()
    val rotation = display?.rotation ?: Surface.ROTATION_0
    val action = event.actionMasked
    val lifting =
      when (action) {
        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> -1
        MotionEvent.ACTION_POINTER_UP -> event.actionIndex
        else -> Int.MIN_VALUE
      }
    val report = ByteBuffer.allocate(REPORT_SIZE).order(ByteOrder.LITTLE_ENDIAN)
    report.put(REPORT_TOUCH.toByte())
    val count = minOf(event.pointerCount, MAX_CONTACTS)
    for (slot in 0 until MAX_CONTACTS) {
      if (slot >= count) {
        report.put(ByteArray(CONTACT_SIZE))
        continue
      }
      val down = lifting != -1 && lifting != slot
      val x = (event.getX(slot) / width).coerceIn(0f, 1f)
      val y = (event.getY(slot) / height).coerceIn(0f, 1f)
      // From the current orientation to the touch screen's natural one, as the input reader
      // rotates the other way.
      val (nx, ny) =
        when (rotation) {
          Surface.ROTATION_90 -> (1 - y) to x
          Surface.ROTATION_180 -> (1 - x) to (1 - y)
          Surface.ROTATION_270 -> y to (1 - x)
          else -> x to y
        }
      report.put((if (down) 1 else 0).toByte())
      report.put((event.getPointerId(slot) and 0x7F).toByte())
      report.putShort((nx * MAX_POSITION).toInt().toShort())
      report.putShort((ny * MAX_POSITION).toInt().toShort())
    }
    report.put(count.toByte())
    write(event(UHID_INPUT2).putShort(REPORT_SIZE.toShort()).put(report.array()))
  }

  private fun readLoop() {
    val buffer = ByteArray(EVENT_SIZE)
    try {
      while (!closed) {
        val read = input.read(buffer)
        if (read < 4) {
          if (read < 0) return
          continue
        }
        val event = ByteBuffer.wrap(buffer, 0, read).order(ByteOrder.LITTLE_ENDIAN)
        when (event.int) {
          // The driver asks for a feature report, such as the most contacts.
          UHID_GET_REPORT -> {
            val id = event.int
            val number = event.get().toInt() and 0xFF
            val reply = event(UHID_GET_REPORT_REPLY).putInt(id)
            if (number == REPORT_MAX_CONTACTS) {
              reply.putShort(0).putShort(2).put(REPORT_MAX_CONTACTS.toByte()).put(MAX_CONTACTS.toByte())
            } else {
              reply.putShort(EIO).putShort(0)
            }
            write(reply)
          }
          UHID_SET_REPORT -> write(event(UHID_SET_REPORT_REPLY).putInt(event.int).putShort(0))
        }
      }
    } catch (e: IOException) {
      // Closed.
    }
  }

  @Synchronized
  private fun write(event: ByteBuffer) {
    if (closed) return
    output.write(event.array())
  }

  val idle: Boolean
    get() = SystemClock.uptimeMillis() - lastUse > IDLE_MS

  @Synchronized
  fun close() {
    if (closed) return
    try {
      write(event(UHID_DESTROY))
    } catch (e: IOException) {}
    closed = true
    try {
      file.close()
    } catch (e: IOException) {}
  }

  companion object {
    private const val TAG = "VirtualTouchscreen"
    const val MAX_CONTACTS = 10
    private const val MAX_POSITION = 32767
    const val IDLE_MS = 30 * 60_000L
    private const val UHID_DESTROY = 1
    private const val UHID_GET_REPORT = 9
    private const val UHID_GET_REPORT_REPLY = 10
    private const val UHID_CREATE2 = 11
    private const val UHID_INPUT2 = 12
    private const val UHID_SET_REPORT = 13
    private const val UHID_SET_REPORT_REPLY = 14
    private const val BUS_VIRTUAL = 0x06
    private const val EIO: Short = 5
    private const val REPORT_TOUCH = 1
    private const val REPORT_MAX_CONTACTS = 2
    private const val CONTACT_SIZE = 6
    private const val REPORT_SIZE = 1 + MAX_CONTACTS * CONTACT_SIZE + 1
    // struct uhid_event: a 32-bit type and the largest request, uhid_create2_req.
    private const val EVENT_SIZE = 4 + 128 + 64 + 64 + 2 + 2 + 4 + 4 + 4 + 4 + 4096

    private fun event(type: Int): ByteBuffer =
      ByteBuffer.allocate(EVENT_SIZE).order(ByteOrder.LITTLE_ENDIAN).putInt(type)

    /** The HID report descriptor: a touch screen of [MAX_CONTACTS] fingers. */
    private fun descriptor(): ByteArray {
      val d = java.io.ByteArrayOutputStream()
      fun b(vararg bytes: Int) = bytes.forEach { d.write(it) }
      b(0x05, 0x0D) // Usage Page (Digitizer)
      b(0x09, 0x04) // Usage (Touch Screen)
      b(0xA1, 0x01) // Collection (Application)
      b(0x85, REPORT_TOUCH) // Report ID
      repeat(MAX_CONTACTS) {
        b(0x05, 0x0D) // Usage Page (Digitizer)
        b(0x09, 0x22) // Usage (Finger)
        b(0xA1, 0x02) // Collection (Logical)
        b(0x09, 0x42) // Usage (Tip Switch)
        b(0x15, 0x00, 0x25, 0x01, 0x75, 0x01, 0x95, 0x01, 0x81, 0x02)
        b(0x75, 0x07, 0x95, 0x01, 0x81, 0x03) // Padding
        b(0x09, 0x51) // Usage (Contact Identifier)
        b(0x15, 0x00, 0x25, 0x7F, 0x75, 0x08, 0x95, 0x01, 0x81, 0x02)
        b(0x05, 0x01) // Usage Page (Generic Desktop)
        b(0x15, 0x00, 0x26, 0xFF, 0x7F) // Logical 0 to 32767
        b(0x75, 0x10, 0x95, 0x01)
        b(0x09, 0x30, 0x81, 0x02) // X
        b(0x09, 0x31, 0x81, 0x02) // Y
        b(0xC0) // End Collection
      }
      b(0x05, 0x0D) // Usage Page (Digitizer)
      b(0x09, 0x54) // Usage (Contact Count)
      b(0x15, 0x00, 0x25, MAX_CONTACTS, 0x75, 0x08, 0x95, 0x01, 0x81, 0x02)
      b(0x85, REPORT_MAX_CONTACTS) // Report ID
      b(0x09, 0x55) // Usage (Contact Count Maximum)
      b(0x15, 0x00, 0x25, MAX_CONTACTS, 0x75, 0x08, 0x95, 0x01, 0xB1, 0x02) // Feature
      b(0xC0) // End Collection
      return d.toByteArray()
    }

    /** Makes the touch screen, or returns null when /dev/uhid can't be used. */
    fun create(context: Context?): VirtualTouchscreen? =
      try {
        // One descriptor, read and written: the device belongs to the descriptor that made it.
        val file = java.io.RandomAccessFile("/dev/uhid", "rw")
        val screen = VirtualTouchscreen(context, file)
        val rd = descriptor()
        val create = event(UHID_CREATE2)
        create.put(fixed("SandFly remote control touch screen", 128))
        create.put(fixed("sandfly/remote", 64))
        create.put(fixed("", 64))
        create.putShort(rd.size.toShort())
        create.putShort(BUS_VIRTUAL.toShort())
        create.putInt(0x18D1) // vendor
        create.putInt(0x5346) // product
        create.putInt(1) // version
        create.putInt(0) // country
        create.put(rd)
        screen.write(create)
        screen.reader.start()
        Log.i(TAG, "Made a touch screen for remote control")
        screen
      } catch (e: Exception) {
        Log.w(TAG, "No touch screen through /dev/uhid: $e")
        null
      }

    private fun fixed(text: String, size: Int): ByteArray =
      text.toByteArray(Charsets.UTF_8).copyOf(size).also { it[size - 1] = 0 }
  }
}
