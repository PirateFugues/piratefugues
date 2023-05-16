// code by jph
package tpf.eng;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import eng.Diatone;
import eng.Diatones;

class DiatoneTest {
  @Test
  void testSimple() {
    assertEquals(Diatone.b, Diatones.fromWhite(11 + 12));
    assertEquals(Diatone.b, Diatones.fromIvory(-1));
  }
}
