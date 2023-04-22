// code by jph
package tpf.eng;

import java.io.IOException;

import ch.alpine.tensor.ext.Serialization;
import junit.framework.TestCase;

public class ToneTest extends TestCase {
  public void testEquals() throws ClassNotFoundException, IOException {
    for (int ivory = -49; ivory <= 49; ++ivory)
      assertEquals(Tone.from(ivory, 0), Serialization.copy(Tone.from(ivory, 0)));
  }
}
