package io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.DisplayerInterface;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleKeyBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class MirroringDisplayerTest {

  private static final class FakeDisplay implements DisplayerInterface {
    final BrailleDisplayProperties properties;
    final List<byte[]> written = new ArrayList<>();

    FakeDisplay(int cells) {
      properties =
          new BrailleDisplayProperties(
              "fake", cells, 0, new BrailleKeyBinding[0], Collections.emptyMap());
    }

    @Override
    public BrailleDisplayProperties getDeviceProperties() {
      return properties;
    }

    @Override
    public boolean isDisplayReady() {
      return true;
    }

    @Override
    public void writeBrailleDots(byte[] cells) {
      written.add(cells);
    }
  }

  @Test
  public void mirrorsShowTheCellsThatFit() {
    FakeDisplay primary = new FakeDisplay(4);
    FakeDisplay smaller = new FakeDisplay(2);
    FakeDisplay larger = new FakeDisplay(6);
    MirroringDisplayer displayer = new MirroringDisplayer(primary);
    displayer.addMirror(smaller);
    displayer.addMirror(larger);
    displayer.writeBrailleDots(new byte[] {1, 2, 3, 4});
    assertArrayEquals(new byte[] {1, 2, 3, 4}, primary.written.get(0));
    assertArrayEquals(new byte[] {1, 2}, smaller.written.get(0));
    assertArrayEquals(new byte[] {1, 2, 3, 4, 0, 0}, larger.written.get(0));
    assertEquals(4, displayer.getDeviceProperties().getNumTextCells());
  }

  @Test
  public void addedMirrorShowsTheCurrentCells() {
    FakeDisplay primary = new FakeDisplay(3);
    MirroringDisplayer displayer = new MirroringDisplayer(primary);
    displayer.writeBrailleDots(new byte[] {7, 8, 9});
    FakeDisplay mirror = new FakeDisplay(3);
    displayer.addMirror(mirror);
    assertArrayEquals(new byte[] {7, 8, 9}, mirror.written.get(0));
    displayer.removeMirror(mirror);
    displayer.writeBrailleDots(new byte[] {1, 1, 1});
    assertEquals(1, mirror.written.size());
  }
}
