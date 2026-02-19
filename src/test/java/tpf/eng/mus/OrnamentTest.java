// code by jph
package tpf.eng.mus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.Ornament;
import tpf.gui.OrnamentIcon;

class OrnamentTest {
  @Test
  void test() {
    assertEquals(OrnamentIcon.MAP.get(Ornament.ACCENT).imageIconHi.getIconWidth(), 32);
  }
}
