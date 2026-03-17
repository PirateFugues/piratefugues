// code by jph
package tpf.enc;

import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.sonata.enc.Encoding;
import tpf.gui.ComponentFactory;

class EncodingTest {
  @ParameterizedTest
  @EnumSource
  void testLower(Encoding encoding) {
    assertTrue(encoding.extensions().stream().allMatch(s -> s.equals(s.toLowerCase())));
  }
  
  @Test
  void testIcons() {
    for (Encoding encoding : Encoding.values()) {
      ImageIcon imageIcon = ComponentFactory.getIcon("format/icon." + encoding.name().toLowerCase() + ".png");
      // System.out.println(imageIcon.getIconHeight());
    }
  }
}
