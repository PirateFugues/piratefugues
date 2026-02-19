// code by jph
package tpf.gui;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Stem;

class OrnamentIconTest {
  @Test
  void test() {
    OrnamentIcon ornamentIcon = new OrnamentIcon(Ornament.ACCENT);
    ornamentIcon.getLightIcon(Stem.DN);
  }
}
