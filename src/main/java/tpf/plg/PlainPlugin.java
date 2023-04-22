// code by jph
package tpf.plg;

import java.awt.BorderLayout;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

import tpf.gui.row.AbstractRow;
import tpf.gui.win.AbstractFrame;

public abstract class PlainPlugin extends AbstractPlugin {
  public PlainPlugin() {
    JPanel jPanel = new JPanel(new BorderLayout());
    jPanel.add("West", rowPanelHeader.jPanel);
    jPanel.add("Center", rowPanelCenter.jPanel);
    // ---
    jScrollPane = new JScrollPane(jPanel, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    jScrollPane.setBorder(null); // recently added
    jScrollPane.setOpaque(false);
    jViewport = jScrollPane.getViewport();
  }

  @Override
  public int getTicks_unit(int zoom) {
    return 1;
  }

  @Override
  public final int getJComponentWidth() {
    return 0;
  }

  @Override
  public final void notifyActive(AbstractFrame abstractFrame) {
    // final until further notice
  }

  @Override
  public BufferedImage getViewportImage() {
    return getImage(0, rowPanelCenter.jPanel.getWidth());
  }

  public void repaintPluginRows() {
    for (AbstractRow abstractRow : abstractRowList)
      abstractRow.jComponent.repaint();
  }
}
