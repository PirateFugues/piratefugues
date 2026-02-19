// code by jph
package tpf.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.sonata.Stem;

class StemIconTest {
  @ParameterizedTest
  @EnumSource
  void test(Stem stem) {
    assertNotNull(StemIcon.MAP.get(stem));
  }

  @Test
  void testFailNull() {
    ImageIcon imageIcon = StemIcon.MAP.get(null);
    System.out.println(imageIcon);
  }
}
