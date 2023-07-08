// code by jph
package tpf.gui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.Objects;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;

import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.alg.ConstantArray;
import ch.alpine.tensor.ext.Cache;
import ch.alpine.tensor.ext.ResourceData;
import ch.alpine.tensor.io.ImageFormat;

public enum ComponentFactory {
  ;
  private static final Cache<String, ImageIcon> CACHE = Cache.of(ComponentFactory::loadIcon, 100);

  /** @param string
   * @return instance of {@link ImageIcon}, even if no image file found, i.e. never null */
  private static ImageIcon loadIcon(String string) {
    try {
      return new ImageIcon(ResourceData.bufferedImage("/tpf/img/" + string));
    } catch (Exception exception) {
      System.err.println("icon missing " + string);
    }
    return new ImageIcon(ImageFormat.of(ConstantArray.of(RealScalar.of(255), 16, 16, 4)));
  }

  public static ImageIcon getIcon(String string) {
    return CACHE.apply(string);
  }

  public static final ImageIcon ICON_TRASH = ComponentFactory.getIcon("icon.trs.png");
  public static final ImageIcon ICON_NULL = ComponentFactory.getIcon("icon.nul.png");

  public static JToolBar createJToolBar() {
    JToolBar jToolBar = new JToolBar();
    jToolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 0));
    jToolBar.setFloatable(false);
    return jToolBar;
  }

  // ---
  public static JToggleButton createJToggleButton(String imageIcon, String toolTipText) {
    JToggleButton jToggleButton = new JToggleButton(getIcon(imageIcon));
    jToggleButton.setToolTipText(toolTipText);
    return jToggleButton;
  }

  public static JToggleButton createJToggleButton(String imageIcon, String selectedImageIcon, String toolTipText) {
    JToggleButton jToggleButton = new JToggleButton(getIcon(imageIcon));
    FieldsEditorParam.GLOBAL.minExtension(jToggleButton);
    jToggleButton.setSelectedIcon(getIcon(selectedImageIcon));
    jToggleButton.setBorderPainted(false);
    jToggleButton.setToolTipText(toolTipText);
    jToggleButton.setContentAreaFilled(false);
    return jToggleButton;
  }

  public static JToggleButton createJToggleButtonSmall(Icon icon, String toolTip) {
    final JToggleButton jToggleButton = new JToggleButton(icon);
    jToggleButton.setFocusable(false);
    jToggleButton.setPreferredSize(new Dimension(28, 28));
    jToggleButton.setToolTipText(toolTip);
    return jToggleButton;
  }

  public static JToggleButton createJToggleButton() {
    JToggleButton jToggleButton = new JToggleButton();
    jToggleButton.setFocusable(false);
    jToggleButton.setHorizontalAlignment(SwingConstants.LEFT);
    jToggleButton.setMargin(new Insets(0, 0, 0, 0));
    jToggleButton.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    return jToggleButton;
  }

  // ---
  public static JButton createJButton(String string, String toolTipText) {
    JButton jButton = new JButton(getIcon(string));
    jButton.setPreferredSize(new Dimension(28, 28));
    jButton.setBorderPainted(false);
    jButton.setOpaque(false);
    jButton.setToolTipText(toolTipText);
    return jButton;
  }

  public static JButton createJButton(String string) {
    return ComponentFactory.getJButton(getIcon(string));
  }

  public static JButton getJButton(ImageIcon imageIcon) {
    JButton jButton = new JButton(imageIcon);
    jButton.setFocusable(false);
    jButton.setMargin(new Insets(0, 0, 0, 0));
    jButton.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    jButton.setPreferredSize(new Dimension(28, 28));
    return jButton;
  }

  // ---
  public static JLabel createJLabel(String text, String icon, String toolTipText, int width) {
    JLabel jLabel = new JLabel(text, SwingConstants.LEFT);
    if (Objects.nonNull(icon) && !icon.isEmpty())
      jLabel.setIcon(getIcon(icon));
    jLabel.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    jLabel.setToolTipText(toolTipText);
    jLabel.setPreferredSize(new Dimension(width, 28));
    return jLabel;
  }

  public static Component createSeparator() {
    return new JLabel("   ");
  }

  public static final ImageIcon icon_cancel = getIcon("icon.nop.gif");
}
