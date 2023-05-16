// code by jph
package tpf.eng;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.Serialization;
import eng.Diatone;
import eng.Ivory;

class IvoryTest {
  @Test
  void testSimple() {
    for (int ivory = -49; ivory <= 49; ivory += 7) {
      assertEquals(Ivory.from(ivory + 0).diatone(), Diatone.c);
      assertEquals(Ivory.from(ivory + 1).diatone(), Diatone.d);
    }
  }

  @Test
  void testEquals() throws ClassNotFoundException, IOException {
    for (int ivory = -49; ivory <= 49; ++ivory)
      assertEquals(Ivory.from(ivory), Serialization.copy(Ivory.from(ivory)));
    for (int ivory = -49; ivory <= 49; ++ivory)
      assertEquals(Ivory.from(ivory), Ivory.from(ivory));
  }
}
