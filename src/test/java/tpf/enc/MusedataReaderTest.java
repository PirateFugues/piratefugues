// code by jph
package tpf.enc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.HomeDirectory;
import ch.alpine.sonata.enc.md.MusedataReader;
import ch.alpine.sonata.scr.Score;

class MusedataReaderTest {
  @Test
  void testSimple() throws Exception {
    Path file = HomeDirectory.Database.resolve("PirateFugues", "Bach/WellTemperedClavier1/bwv0846_1.md");
    Score score = new MusedataReader().get(file);
    long count = score.allNotes().count();
    assertEquals(544, count);
  }
}
