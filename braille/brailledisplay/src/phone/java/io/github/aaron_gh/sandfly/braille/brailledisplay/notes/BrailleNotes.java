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
package io.github.aaron_gh.sandfly.braille.brailledisplay.notes;

import android.content.Context;
import android.net.Uri;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Braille notes: text files in the app's storage, and files opened from elsewhere as notes. */
public final class BrailleNotes {

  /** Largest note or opened file, in bytes. */
  static final int MAX_BYTES = 2 * 1024 * 1024;

  private static final int MAX_TITLE_LENGTH = 60;

  /**
   * North American ASCII braille: the character at index n is the cell whose dots are the bits of
   * n, dot 1 the lowest.
   */
  private static final String ASCII_BRAILLE =
      " A1B'K2L@CIF/MSP\"E3H9O6R^DJG>NTQ,*5<-U8V.%[$+X!&;:4\\0Z7(_?W]#Y)=";

  private BrailleNotes() {}

  public static File directory(Context context) {
    File directory = new File(context.getFilesDir(), "braille-notes");
    if (!directory.isDirectory()) {
      directory.mkdirs();
    }
    return directory;
  }

  /** The notes, most recently changed first. */
  public static List<File> list(Context context) {
    File[] files = directory(context).listFiles((dir, name) -> name.endsWith(".txt"));
    List<File> notes = new ArrayList<>(files == null ? List.of() : Arrays.asList(files));
    notes.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
    return notes;
  }

  /** A new empty note. */
  public static File create(Context context) throws IOException {
    long name = System.currentTimeMillis();
    File note = new File(directory(context), name + ".txt");
    while (!note.createNewFile()) {
      name++;
      note = new File(directory(context), name + ".txt");
    }
    return note;
  }

  /** Whether {@code file} is a note, in the notes directory. */
  static boolean isNote(Context context, File file) {
    try {
      return file.getCanonicalFile().getParentFile().equals(directory(context).getCanonicalFile())
          && file.getName().endsWith(".txt");
    } catch (IOException e) {
      return false;
    }
  }

  public static String read(File note) throws IOException {
    try (InputStream in = new FileInputStream(note)) {
      return readText(in);
    }
  }

  /** The file of the bookmarks of a note, beside it. */
  static File bookmarksFile(File note) {
    return new File(note.getParentFile(), note.getName() + ".bookmarks");
  }

  /** The bookmarks of a note: positions in its text. None if it has none or they can't be read. */
  public static List<Integer> readBookmarks(File note) {
    List<Integer> positions = new ArrayList<>();
    File file = bookmarksFile(note);
    if (!file.isFile() || file.length() > 100_000) {
      return positions;
    }
    try {
      for (String line : read(file).split("\n")) {
        String trimmed = line.trim();
        if (!trimmed.isEmpty() && !trimmed.startsWith("@") && positions.size() < 1000) {
          positions.add(Math.max(0, Integer.parseInt(trimmed)));
        }
      }
    } catch (IOException | NumberFormatException e) {
      positions.clear();
    }
    return positions;
  }

  /** Where the cursor was when the note was last left in the braille workspace, or -1. */
  public static int readPosition(File note) {
    File file = bookmarksFile(note);
    if (!file.isFile() || file.length() > 100_000) {
      return -1;
    }
    try {
      for (String line : read(file).split("\n")) {
        if (line.startsWith("@")) {
          return Math.max(0, Integer.parseInt(line.substring(1).trim()));
        }
      }
    } catch (IOException | NumberFormatException e) {
      return -1;
    }
    return -1;
  }

  /**
   * Saves the bookmarks of a note and where its cursor is, beside it; with neither, deletes the
   * file.
   */
  public static void writeBookmarks(File note, List<Integer> positions, int cursor) {
    File file = bookmarksFile(note);
    if (positions.isEmpty() && cursor < 0) {
      file.delete();
      return;
    }
    StringBuilder out = new StringBuilder();
    if (cursor >= 0) {
      out.append('@').append(cursor).append('\n');
    }
    for (int position : positions) {
      out.append(position).append('\n');
    }
    try {
      write(file, out.toString());
    } catch (IOException e) {
      // The note is saved; its bookmarks are lost.
    }
  }

  /** The title of a note, from its first 4 KB, or null if it has no text there. */
  @Nullable
  public static String readTitle(File note) throws IOException {
    try (InputStream in = new FileInputStream(note)) {
      byte[] buffer = new byte[4096];
      int length = 0;
      int read;
      while (length < buffer.length
          && (read = in.read(buffer, length, buffer.length - length)) != -1) {
        length += read;
      }
      return titleOf(new String(buffer, 0, length, StandardCharsets.UTF_8));
    }
  }

  public static void write(File note, String text) throws IOException {
    File temp = new File(note.getParentFile(), note.getName() + ".tmp");
    try (OutputStream out = new FileOutputStream(temp)) {
      out.write(text.getBytes(StandardCharsets.UTF_8));
    }
    if (!temp.renameTo(note)) {
      temp.delete();
      throw new IOException("Can't save " + note);
    }
  }

  /**
   * Makes a note from a file: a BRF file becomes Unicode braille, which the braille display shows
   * as its cells. Returns null if the file can't be read or is too large.
   */
  @Nullable
  static File importFile(Context context, Uri uri, @Nullable String name) {
    String text;
    try (InputStream in = context.getContentResolver().openInputStream(uri)) {
      if (in == null) {
        return null;
      }
      text = readText(in);
    } catch (IOException | SecurityException | IllegalArgumentException e) {
      return null;
    }
    if (name != null && name.toLowerCase(Locale.ROOT).endsWith(".brf")) {
      text = brfToUnicode(reflowBrf(text));
    }
    try {
      File note = create(context);
      write(note, text);
      return note;
    } catch (IOException e) {
      return null;
    }
  }

  /** Reads UTF-8 text of at most {@link #MAX_BYTES}. */
  private static String readText(InputStream in) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    byte[] buffer = new byte[8192];
    int read;
    while ((read = in.read(buffer)) != -1) {
      if (bytes.size() + read > MAX_BYTES) {
        throw new IOException("File too large");
      }
      bytes.write(buffer, 0, read);
    }
    return bytes.toString(StandardCharsets.UTF_8.name());
  }

  /** The title of a note: its first line that isn't blank, or null. */
  @Nullable
  public static String titleOf(String text) {
    for (String line : text.split("\n", 50)) {
      String trimmed = line.trim();
      if (!trimmed.isEmpty()) {
        return trimmed.length() > MAX_TITLE_LENGTH
            ? trimmed.substring(0, MAX_TITLE_LENGTH)
            : trimmed;
      }
    }
    return null;
  }

  /**
   * Makes a BRF file from the cells of each paragraph: lines of at most {@code width} cells, broken
   * after a blank cell where one fits, and a form feed after every {@code height} lines, or none
   * when it is 0. Dots 7 and 8
   * are left out, as ASCII braille has six dots.
   */
  @VisibleForTesting
  static String brfOf(List<byte[]> paragraphs, int width, int height) {
    StringBuilder out = new StringBuilder();
    int line = 0;
    for (byte[] cells : paragraphs) {
      List<String> rows = new ArrayList<>();
      int start = 0;
      do {
        int end = Math.min(start + width, cells.length);
        if (end < cells.length) {
          int blank = -1;
          for (int i = end; i > start; i--) {
            if ((cells[i] & 0x3F) == 0) {
              blank = i;
              break;
            }
          }
          if (blank > start) {
            end = blank;
          }
        }
        StringBuilder row = new StringBuilder(end - start);
        for (int i = start; i < end; i++) {
          row.append(ASCII_BRAILLE.charAt(cells[i] & 0x3F));
        }
        rows.add(row.toString().stripTrailing());
        start = end;
        while (start < cells.length && (cells[start] & 0x3F) == 0) {
          start++;
        }
      } while (start < cells.length);
      for (String row : rows) {
        if (height > 0 && line == height) {
          out.append('\f');
          line = 0;
        }
        out.append(row).append("\r\n");
        line++;
      }
    }
    return out.toString();
  }

  /**
   * Joins the lines of a BRF file that were broken only to fit its line length, so that the text
   * wraps to the cells of the braille display instead. The line length is that of the longest line.
   * A line stays apart from the next when it fills less than half the line length, when the next one
   * is blank or starts with a space, such as an indented paragraph, a centred heading or a list, or
   * when the first word of the next line would have fitted on it. Page breaks are dropped, so that a paragraph goes on across them.
   */
  @VisibleForTesting
  static String reflowBrf(String brf) {
    // A page break follows the end of the last line of its page; a paragraph can go on after it.
    String[] lines =
        brf.replace("\r", "").replace("\n\f", "\n").replace('\f', '\n').split("\n", -1);
    int width = 0;
    for (String line : lines) {
      width = Math.max(width, line.stripTrailing().length());
    }
    StringBuilder out = new StringBuilder(brf.length());
    for (int i = 0; i < lines.length; i++) {
      String line = lines[i].stripTrailing();
      out.append(line);
      if (i + 1 == lines.length) {
        break;
      }
      String next = lines[i + 1];
      boolean join =
          line.length() * 2 >= width
              && !next.isBlank()
              && next.charAt(0) != ' '
              && line.length() + 1 + firstWordLength(next) > width;
      out.append(join ? ' ' : '\n');
    }
    return out.toString();
  }

  private static int firstWordLength(String line) {
    int end = line.indexOf(' ');
    return end < 0 ? line.length() : end;
  }

  /** Converts North American ASCII braille, as in a BRF file, to Unicode braille. */
  @VisibleForTesting
  static String brfToUnicode(String brf) {
    StringBuilder out = new StringBuilder(brf.length());
    for (int i = 0; i < brf.length(); i++) {
      char c = brf.charAt(i);
      if (c == '\f') {
        // A new page starts on a new line.
        out.append('\n');
        continue;
      }
      if (c == '\r') {
        continue;
      }
      if (c == ' ' || c == '\n') {
        // Spaces stay spaces, so that words and lines are found as in any text.
        out.append(c);
        continue;
      }
      if (c >= 'a' && c <= 'z') {
        c = Character.toUpperCase(c);
      } else if (c == '`') {
        c = '@';
      } else if (c == '{') {
        c = '[';
      } else if (c == '|') {
        c = '\\';
      } else if (c == '}') {
        c = ']';
      } else if (c == '~') {
        c = '^';
      }
      int dots = ASCII_BRAILLE.indexOf(c);
      out.append(dots >= 0 ? (char) (0x2800 + dots) : c);
    }
    return out.toString();
  }
}
