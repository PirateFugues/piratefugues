// code by jph
package tpf.gui.win;

import java.awt.Dialog.ModalityType;

import org.junit.jupiter.api.Test;

import ch.alpine.bridge.swing.LookAndFeels;

class AboutDialogTest {
  @Test
  void test() throws InterruptedException {
    LookAndFeels.LIGHT.updateComponentTreeUI();
    AboutDialog aboutDialog = new AboutDialog();
    aboutDialog.setModalityType(ModalityType.MODELESS);
    aboutDialog.setVisible(true);
    Thread.sleep(500);
    aboutDialog.dispose();
  }
}
