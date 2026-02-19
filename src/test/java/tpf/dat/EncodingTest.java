// code by jph
package tpf.dat;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.enc.Encoding;
import tpf.gui.ComponentFactory;

class EncodingTest {
  @Test
  void testIcons() {
    for (Encoding encoding : Encoding.values()) {
      ImageIcon imageIcon = ComponentFactory.getIcon("format/icon." + encoding.name().toLowerCase() + ".png");
      // System.out.println(imageIcon.getIconHeight());
    }
  }
}
