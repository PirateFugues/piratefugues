// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;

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

  public static JToggleButton getJToggleButton(String imageIcon, String toolTipText) {
    JToggleButton jToggleButton = new JToggleButton(getIcon(imageIcon));
    jToggleButton.setToolTipText(toolTipText);
    return jToggleButton;
  }

  public static JToggleButton getJToggleButton(String imageIcon, String selectedImageIcon, String toolTipText) {
    JToggleButton jToggleButton = new JToggleButton(getIcon(imageIcon));
    FieldsEditorParam.GLOBAL.minHeight(jToggleButton);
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
