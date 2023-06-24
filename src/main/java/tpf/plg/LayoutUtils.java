// code by jph
package tpf.plg;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import eng.gui.ComponentFactory;

public enum LayoutUtils {
  ;
  public static Component getSeparator() {
    return new JLabel("   ");
  }

  public static JToggleButton getJToggleButton() {
    JToggleButton jToggleButton = new JToggleButton();
    jToggleButton.setFocusable(false);
    jToggleButton.setHorizontalAlignment(SwingConstants.LEFT);
    jToggleButton.setMargin(new Insets(0, 0, 0, 0));
    jToggleButton.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    return jToggleButton;
  }

  public static JButton getJButton(String string) {
    return getJButton(ComponentFactory.getIcon(string));
  }

  public static JButton getJButton(ImageIcon imageIcon) {
    JButton jButton = new JButton(imageIcon);
    jButton.setFocusable(false);
    jButton.setMargin(new Insets(0, 0, 0, 0));
    jButton.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    jButton.setPreferredSize(new Dimension(28, 28));
    return jButton;
  }

  public static JToggleButton getJToggleButtonSmall(Icon icon, String toolTip) {
    final JToggleButton jToggleButton = new JToggleButton(icon);
    jToggleButton.setFocusable(false);
    jToggleButton.setPreferredSize(new Dimension(28, 28));
    jToggleButton.setToolTipText(toolTip);
    return jToggleButton;
  }
}
