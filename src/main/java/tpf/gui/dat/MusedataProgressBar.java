// code by jph
package tpf.gui.dat;

import java.awt.Container;
import java.awt.GridLayout;
import java.awt.Rectangle;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JProgressBar;

import ch.alpine.bridge.awt.ScreenRectangles;
import eng.gui.ComponentFactory;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.Tag;

/** intended for stand-alone score processing */
public class MusedataProgressBar extends BaseMusedataVisitor {
  private JFrame jFrame = new JFrame();
  JProgressBar jProgressBar = new JProgressBar();
  int count = 0;

  @Override
  public void beforeAll(int total) {
    if (0 < total) {
      Container container = jFrame.getContentPane();
      container.setLayout(new GridLayout(2, 1));
      JLabel jLabel = new JLabel(ComponentFactory.getIcon("cover/pics.md_0.png"));
      container.add(jLabel);
      container.add(jProgressBar);
      jFrame.setUndecorated(true);
      Rectangle rectangle = ScreenRectangles.create().rectangles().stream().findFirst().orElseThrow();
      int width = 300;
      int height = 60;
      jFrame.setTitle("loading...");
      jFrame.setIconImage(ComponentFactory.getIcon("icon32/rating.png").getImage());
      jFrame.setBounds((rectangle.width - width) / 2, (rectangle.height - height) / 2, width, height);
      try {
        // AWTUtilities.setWindowOpaque(jFrame, false);
        // AWTUtilities.setWindowOpacity(jFrame, 0.75f);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
      jFrame.setVisible(true);
      jProgressBar.setMinimum(0);
      jProgressBar.setMaximum(total);
      jProgressBar.setValue(count);
      jProgressBar.setStringPainted(true);
    }
  }

  @Override
  public void visit(Tag tag) {
    jProgressBar.setString(tag.toString());
    jProgressBar.setValue(count);
    jProgressBar.repaint();
    jFrame.repaint();
    ++count;
  }

  @Override
  public void afterAll() {
    new Thread(() -> {
      // System.out.println("dispose called");
      jFrame.setVisible(false);
      // System.out.println("try dispose");
      jFrame.dispose(); // dispose is required, but may still block
      // System.out.println("disposed");
    }).start();
  }
}
