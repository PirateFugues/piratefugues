// code by jph
package sys.gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.Objects;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;

public final class ComponentFactory {
  @Deprecated
  public static final Dimension standard_button = new Dimension(28, 28);

  public static File getIconFile(String string) {
    return new File("get" + File.separator + "img", string);
  }

  /** @param string
   * @return instance of {@link ImageIcon}, even if no image file found, i.e. never null */
  public static ImageIcon getIcon(String string) {
    File file = getIconFile(string);
    if (!file.exists()) {
      System.out.println(file.getAbsoluteFile());
      new RuntimeException("icon missing " + file.toString()).printStackTrace();
      // System.out.println();
    }
    return new ImageIcon(file.toString());
  }

  public static final ImageIcon ICON_TRASH = ComponentFactory.getIcon("icon.trs.png");
  public static final ImageIcon ICON_NULL = ComponentFactory.getIcon("icon.nul.png");

  public static JToolBar getJToolBar(boolean myBoolean) {
    JToolBar jToolBar = new JToolBar();
    jToolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 0));
    jToolBar.setFloatable(false);
    if (myBoolean)
      WindowAncestor.movesBy(jToolBar);
    return jToolBar;
  }

  public static JToggleButton getJToggleButton(String imageIcon, String toolTipText) {
    JToggleButton jToggleButton = new JToggleButton(getIcon(imageIcon));
    jToggleButton.setToolTipText(toolTipText);
    return jToggleButton;
  }

  public static JToggleButton getJToggleButton(String imageIcon, String selectedImageIcon, String toolTipText) {
    JToggleButton jToggleButton = new JToggleButton(getIcon(imageIcon));
    jToggleButton.setPreferredSize(standard_button);
    jToggleButton.setSelectedIcon(getIcon(selectedImageIcon));
    jToggleButton.setBorderPainted(false);
    jToggleButton.setToolTipText(toolTipText);
    jToggleButton.setContentAreaFilled(false);
    return jToggleButton;
  }

  public static JButton getJButton(String string, String toolTipText) {
    JButton jButton = new JButton(getIcon(string));
    jButton.setPreferredSize(new Dimension(28, 28));
    jButton.setBorderPainted(false);
    jButton.setOpaque(false);
    jButton.setToolTipText(toolTipText);
    return jButton;
  }

  public static JLabel getJLabel(String text, String icon, String toolTipText, int width) {
    JLabel jLabel = new JLabel(text, SwingConstants.LEFT);
    if (Objects.nonNull(icon) && !icon.isEmpty())
      jLabel.setIcon(getIcon(icon));
    jLabel.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    jLabel.setToolTipText(toolTipText);
    jLabel.setPreferredSize(new Dimension(width, 28));
    return jLabel;
  }
}
