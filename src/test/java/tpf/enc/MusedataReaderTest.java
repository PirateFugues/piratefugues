// code by jph
package tpf.enc;

import java.io.File;

import ch.alpine.tensor.ext.HomeDirectory;
import junit.framework.TestCase;
import tpf.eng.mus.Score;

public class MusedataReaderTest extends TestCase {
  public void testSimple() throws Exception {
    File file = HomeDirectory.file("PirateFugues/Database/Bach/WellTemperedClavier1/bwv0846_1.md");
    Score score = new MusedataReader().get(file);
    long count = score.allNotes().count();
    assertEquals(544, count);
  }
}
