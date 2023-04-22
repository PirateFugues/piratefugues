// code by jph
package tpf.eng;

import java.io.IOException;

import ch.alpine.tensor.ext.Serialization;
import junit.framework.TestCase;

public class IvoryTest extends TestCase {
  public void testSimple() {
    for (int ivory = -49; ivory <= 49; ivory += 7) {
      assertEquals(Ivory.from(ivory + 0).diatone(), Diatone.c);
      assertEquals(Ivory.from(ivory + 1).diatone(), Diatone.d);
    }
  }

  public void testEquals() throws ClassNotFoundException, IOException {
    for (int ivory = -49; ivory <= 49; ++ivory)
      assertEquals(Ivory.from(ivory), Serialization.copy(Ivory.from(ivory)));
    for (int ivory = -49; ivory <= 49; ++ivory)
      assertEquals(Ivory.from(ivory), Ivory.from(ivory));
  }
}
