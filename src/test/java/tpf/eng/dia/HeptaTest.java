// code by jph
package tpf.eng.dia;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.Serialization;
import eng.Hepta;

class HeptaTest {
  @Test
  void testSimple() throws ClassNotFoundException, IOException {
    for (int type = -9; type <= 9; ++type) {
      Hepta hepta1 = Hepta.fromType(type);
      Hepta hepta2 = Serialization.copy(Hepta.fromType(type));
      assertEquals(hepta1, hepta2);
    }
  }
}
