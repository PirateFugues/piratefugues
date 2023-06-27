// code by jph
package tpf.enc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.HomeDirectory;
import eng.enc.md.MusedataReader;
import eng.scr.Score;

class MusedataReaderTest {
  @Test
  void testSimple() throws Exception {
    File file = HomeDirectory.file("Projects/PirateFugues/database/Bach/WellTemperedClavier1/bwv0846_1.md");
    Score score = new MusedataReader().get(file);
    long count = score.allNotes().count();
    assertEquals(544, count);
  }
}
