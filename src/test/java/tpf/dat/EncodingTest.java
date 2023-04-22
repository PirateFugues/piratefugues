// code by jph
package tpf.dat;

import java.io.File;

import javax.swing.ImageIcon;

import junit.framework.TestCase;
import sys.gui.ComponentFactory;
import tpf.enc.Encoding;

public class EncodingTest extends TestCase {
  public void testSimple() {
    File file = new File("/home/datahaki/ThePirateFugues/Project/get/img/format");
    for (File f : file.listFiles()) {
      // ---
    }
  }

  public void testIcons() {
    for (Encoding encoding : Encoding.values()) {
      ImageIcon imageIcon = ComponentFactory.getIcon("format" + File.separator + "icon." + encoding.name().toLowerCase() + ".png");
      // System.out.println(imageIcon.getIconHeight());
    }
  }
}
