// code by jph
package usr.gui;

import ch.alpine.bridge.swing.LookAndFeels;
import tpf.gui.dat.CreateDialog;
import tpf.gui.win.AboutDialog;

public class DialogTest {
  public static void createDialog() {
    CreateDialog myCreateDialog = new CreateDialog("Some test");
    // myCreateDialog.setTitle(" asdlkjhb ed", true);
    myCreateDialog.setVoices(2, false);
    if (myCreateDialog.showBlocking()) {
      myCreateDialog.touchEmpty();
      System.out.println("ok");
    } else {
      System.out.println("abort");
    }
  }

  public static void main(String[] args) {
    LookAndFeels.LIGHT.updateComponentTreeUI();
    new AboutDialog().setVisible(true);
  }
}
