// code by jph
package sys.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Icon;
import javax.swing.JLabel;

public class ActionLabel {
  public final JLabel jLabel;

  public ActionLabel(String iconString0, final String iconString1, String string, String link) {
    Icon icon0 = ComponentFactory.getIcon(iconString0);
    Icon icon1 = ComponentFactory.getIcon(iconString1);
    jLabel = new JLabel(icon0);
    jLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseExited(MouseEvent mouseEvent) {
        jLabel.setIcon(icon0);
        // myJLabel.setCursor(Cursor.getDefaultCursor());
      }

      @Override
      public void mouseEntered(MouseEvent mouseEvent) {
        jLabel.setIcon(icon1);
        // myJLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
      }
    });
    jLabel.setToolTipText(string);
    // see where this has effect
    // new LazyMouse(myMouseEvent -> DesktopHelper.browse(myLink)).addListenersTo(myJLabel);
  }
}
