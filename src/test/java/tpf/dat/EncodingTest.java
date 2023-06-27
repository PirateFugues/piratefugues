// code by jph
package tpf.dat;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.Test;

import eng.gui.ComponentFactory;
import tpf.enc.Encoding;

class EncodingTest {
  @Test
  void testIcons() {
    for (Encoding encoding : Encoding.values()) {
      ImageIcon imageIcon = ComponentFactory.getIcon("format/icon." + encoding.name().toLowerCase() + ".png");
      // System.out.println(imageIcon.getIconHeight());
    }
  }
}
