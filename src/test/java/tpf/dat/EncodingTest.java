// code by jph
package tpf.dat;

import java.io.File;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.Test;

import sys.gui.ComponentFactory;
import tpf.enc.Encoding;

class EncodingTest {
  @Test
  void testSimple() {
    File file = new File("/home/datahaki/ThePirateFugues/Project/get/img/format");
    for (File f : file.listFiles()) {
      // ---
    }
  }

  @Test
  void testIcons() {
    for (Encoding encoding : Encoding.values()) {
      ImageIcon imageIcon = ComponentFactory.getIcon("format" + File.separator + "icon." + encoding.name().toLowerCase() + ".png");
      // System.out.println(imageIcon.getIconHeight());
    }
  }
}
