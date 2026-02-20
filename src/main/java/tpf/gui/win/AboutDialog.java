// code by jph
package tpf.gui.win;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Window;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.WindowBounds;
import tpf.ThePirateFugues;
import tpf.cfg.LocalStatic;
import tpf.gui.ComponentFactory;

public class AboutDialog extends JDialog {
  public AboutDialog(Window owner) {
    super(owner, ModalityType.APPLICATION_MODAL);
    setIconImage(ComponentFactory.getIcon("icon32/info.png").getImage());
    setResizable(false);
    setTitle("About " + ThePirateFugues.class.getSimpleName());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    Container container = new JPanel(new BorderLayout());
    setContentPane(container);
    container.add(BorderLayout.NORTH, new JLabel(ComponentFactory.getIcon("cover/splash_blue.jpg")));
    {
      container.add(BorderLayout.WEST, new MeerkatLabel());
    }
    {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append(LocalStatic.getCredits() + '\n');
      stringBuilder.append(LocalStatic.getYears() + '\n');
      stringBuilder.append(LocalStatic.getLink() + '\n');
      JTextArea jTextArea = new JTextArea(stringBuilder.toString());
      jTextArea.setEditable(false);
      container.add(BorderLayout.CENTER, jTextArea);
    }
    WindowBounds.persistent(this, LocalStatic.INSTANCE.resourceLocator.properties(getClass()));
    setSize(new Dimension(486, 356));
  }

  public AboutDialog() {
    this(null);
  }
}
