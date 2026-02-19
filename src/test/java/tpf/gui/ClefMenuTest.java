// code by jph
package tpf.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.Clef;

class ClefMenuTest {
  @Test
  void test() {
    assertEquals(ClefMenu.MAP.size(), Clef.values().length);
    assertThrows(Exception.class, () -> ClefMenu.MAP.clear());
  }
}
