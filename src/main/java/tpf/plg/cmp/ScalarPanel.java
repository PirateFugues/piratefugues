// code by jph
package tpf.plg.cmp;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

abstract class ScalarPanel {
  private static final int max = 1000;
  public final JProgressBar jProgressBar = new JProgressBar(SwingConstants.HORIZONTAL, 0, max);

  public ScalarPanel(double myDouble) {
    setValueEvent(myDouble);
    jProgressBar.setStringPainted(true);
    jProgressBar.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent myMouseEvent) {
        if (jProgressBar.isEnabled()) {
          int myInt = myMouseEvent.getPoint().x * max / jProgressBar.getSize().width;
          myInt = updateGui(myInt);
          setValueEvent(myInt / (double) max);
        }
      }
    });
    jProgressBar.addMouseMotionListener(new MouseMotionAdapter() {
      @Override
      public void mouseDragged(MouseEvent myMouseEvent) {
        if (jProgressBar.isEnabled()) {
          int myInt = myMouseEvent.getPoint().x * max / jProgressBar.getSize().width;
          myInt = updateGui(myInt);
          setValueEvent(myInt / (double) max);
        }
      }
    });
    jProgressBar.addMouseWheelListener(new MouseWheelListener() {
      @Override
      public void mouseWheelMoved(MouseWheelEvent myMouseWheelEvent) {
        if (jProgressBar.isEnabled()) {
          int myInt = jProgressBar.getValue();
          myInt -= myMouseWheelEvent.getWheelRotation() * max / 100; // one percent change
          myInt = updateGui(myInt);
          setValueEvent(myInt / (double) max);
        }
      }
    });
  }

  public void setEnabled(boolean enabled) {
    // myJProgressBar.setForeground(enabled ? Color.red : Color.lightGray);
    // myJProgressBar.setBackground(enabled ? Color.blue : Color.white);
    jProgressBar.setEnabled(enabled);
    // myJProgressBar.repaint();
  }

  private int updateGui(int myInt) {
    myInt = Math.min(Math.max(0, myInt), max);
    jProgressBar.setValue(myInt);
    jProgressBar.setString(String.format("%d%%", myInt * 100 / max));
    return myInt;
  }

  public void setValueFromExtern(double myDouble) {
    int myInt = (int) Math.floor(myDouble * max);
    myInt = Math.min(Math.max(0, myInt), max);
    updateGui(myInt);
  }

  public abstract void setValueEvent(double myDouble);
}
