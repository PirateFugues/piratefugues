// code by jph
package sys.gui;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import sys.OperatingSystem;

/** WindowAncestor equips a {@link JComponent} with a {@link MouseListener} that allows the used to
 * drag the window, by dragging on the component.
 * 
 * if the operating system is Linux the listener will not be added since the effect can be achieved
 * with alt+drag */
public enum WindowAncestor {
  ;
  public static void movesBy(final Container container) {
//    if (OperatingSystem.isLinux())
//      return;
    container.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent mouseEvent) {
        container.setCursor(new Cursor(Cursor.MOVE_CURSOR));
      }

      @Override
      public void mouseReleased(MouseEvent mouseEvent) {
        container.setCursor(Cursor.getDefaultCursor());
      }
    });
    container.addMouseMotionListener(new MouseMotionListener() {
      boolean drag = false;
      int mouse_x;
      int mouse_y;

      @Override
      public void mouseMoved(MouseEvent mouseEvent) {
        drag = false;
      }

      @Override
      public void mouseDragged(MouseEvent mouseEvent) {
        if (!drag) {
          mouse_x = mouseEvent.getXOnScreen();
          mouse_y = mouseEvent.getYOnScreen();
          drag = true;
        } else {
          Window myWindow = SwingUtilities.getWindowAncestor(container);
          Rectangle myRectangle = myWindow.getBounds();
          myRectangle.x += mouseEvent.getXOnScreen() - mouse_x;
          myRectangle.y += mouseEvent.getYOnScreen() - mouse_y;
          mouse_x = mouseEvent.getXOnScreen();
          mouse_y = mouseEvent.getYOnScreen();
          myWindow.setBounds(myRectangle);
        }
      }
    });
  }
}
