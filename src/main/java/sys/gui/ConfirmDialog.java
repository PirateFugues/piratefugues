// code by jph
package sys.gui;

import java.util.Objects;

import javax.swing.JOptionPane;

public enum ConfirmDialog {
  ;
  public static boolean typeYes(String doWhat) {
    String string = JOptionPane.showInputDialog(null, "type 'yes' to " + doWhat, "");
    return Objects.nonNull(string) //
        && string.equals("yes");
  }
}
