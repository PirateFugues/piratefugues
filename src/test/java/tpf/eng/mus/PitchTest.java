// code by jph
package tpf.eng.mus;

import java.io.IOException;

import ch.alpine.tensor.ext.Serialization;
import junit.framework.TestCase;

public class PitchTest extends TestCase {
  public void testSimple() throws ClassNotFoundException, IOException {
    Pitch pitch1 = Pitch.from(7, true);
    Pitch pitch2 = Serialization.copy(Pitch.from(7, true));
    assertEquals(pitch1, pitch2);
  }
}
