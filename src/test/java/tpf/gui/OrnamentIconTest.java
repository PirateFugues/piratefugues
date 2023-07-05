package tpf.gui;

import org.junit.jupiter.api.Test;

import eng.Ornament;
import eng.Stem;

class OrnamentIconTest {
  @Test
  void test() {
    OrnamentIcon ornamentIcon = new OrnamentIcon(Ornament.ACCENT);
    ornamentIcon.getLightIcon(Stem.DN);
  }
}
