package tpf.eng.mus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import eng.Ornament;

class OrnamentTest {
  @Test
  void test() {
    assertEquals(Ornament.Accent.imageIconHi.getIconWidth(), 32);
  }
}
