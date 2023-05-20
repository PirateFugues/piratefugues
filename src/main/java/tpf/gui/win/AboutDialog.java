// code by jph
package tpf.gui.win;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import sys.BuildInfo;
import sys.Manager;
import sys.gui.ComponentFactory;
import sys.gui.WindowAncestor;
import tpf.Local;
import tpf.LocalStatics;
import tpf.ThePirateFugues;
import tpf.gui.DecorativePanel;

public class AboutDialog {
  // ObjProp: window bounds
  final Manager manager = Local.getInstance().getUserManager(getClass());
  JDialog jDialog;

  public AboutDialog() {
    jDialog = new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/info.png").getImage());
    jDialog.setResizable(false);
    jDialog.setTitle("About " + ThePirateFugues.class.getSimpleName());
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    Container container = DecorativePanel.create(new BorderLayout());
    jDialog.setContentPane(container);
    container.setBackground(Color.white);
    WindowAncestor.movesBy(container);
    container.add("North", new JLabel(ComponentFactory.getIcon("cover/splash_blue.jpg")));
    {
      MeerkatLabel meerkatLabel = new MeerkatLabel();
      Dimension dimension = meerkatLabel.jLabel.getPreferredSize();
      dimension.width += 20;
      meerkatLabel.jLabel.setPreferredSize(dimension);
      container.add("West", meerkatLabel.jLabel);
    }
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append(LocalStatics.getCredits() + '\n');
    stringBuilder.append(LocalStatics.getLink() + '\n');
    stringBuilder.append("package timestamp: " + BuildInfo.INSTANCE.getTimestamp()); // + "\n"
    JTextArea jTextArea = new JTextArea();
    jTextArea.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
    jTextArea.setOpaque(false);
    jTextArea.setEditable(false);
    jTextArea.setText(stringBuilder.toString());
    container.add("Center", jTextArea);
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent myWindowEvent) {
        shutdown();
      }
    });
    jDialog.setBounds( //
        manager.getInteger("Bounds.x", 300), //
        manager.getInteger("Bounds.y", 300), //
        486, 356);
    // System.out.println("insets1 " + myJDialog.getSize());
  }

  private void shutdown() {
    Rectangle rectangle = jDialog.getBounds();
    manager.setProperty("Bounds.x", rectangle.x);
    manager.setProperty("Bounds.y", rectangle.y);
    manager.manifest();
    jDialog.setVisible(false);
    jDialog.dispose();
  }

  public void showBlocking() {
    // System.out.println("insets1 " + myJDialog.getInsets());
    jDialog.setVisible(true);
    // System.out.println("insets2 " + myJDialog.getInsets());
  }
}
