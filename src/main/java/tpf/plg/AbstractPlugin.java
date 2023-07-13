// code by jph
package tpf.plg;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;
import java.util.NavigableSet;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.JViewport;

import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.gui.row.AbstractRow;
import tpf.gui.row.SelectionRow;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.RowPanel;
import tpf.plg.edt.EditorPlugin;

/** derive from {@link PlainPlugin} or {@link ScrollablePlugin}; don't derive from {@link AbstractPlugin} */
public abstract class AbstractPlugin {
  /** button switches to this plugin and indicates if user can switch to another plugin */
  public final JToggleButton jToggleButtonPlugin = new JToggleButton(getPlugin().imageIcon);
  public final JToolBar jToolBar = ComponentFactory.createJToolBar();
  /** texture */
  private BufferedImage bufferedImage = null;
  public final RowPanel rowPanelHeader = new RowPanel();
  public final RowPanel rowPanelCenter = new RowPanel();
  public final List<AbstractRow> abstractRowList = new LinkedList<>();
  // ---
  public AbstractFrame abstractFrame; // final
  public ScoreModel scoreModel; // final
  public JScrollPane jScrollPane; // final
  public JViewport jViewport; // final

  public AbstractPlugin() {
    jToggleButtonPlugin.setPreferredSize(new Dimension(22, 28));
    jToggleButtonPlugin.setToolTipText(getPlugin() + " plugin");
    jToggleButtonPlugin.setBorderPainted(false);
    jToggleButtonPlugin.setOpaque(false);
    jToggleButtonPlugin.addActionListener(actionEvent -> abstractFrame.setPlugin(getPlugin()));
    // jToolBar.setBackground(Colors.selection);
  }

  private Dimension rowPanelCenter_getSize;

  public Dimension initSizeBasedOnZoom(int zoom) {
    int separator = getSeparatorWidth();
    int total = 0;
    int max = 0;
    for (AbstractRow abstractRow : abstractRowList) {
      abstractRow.jComponent_getLocation_y = total;
      Dimension dimension;
      int height = abstractRow.getPreferredRowHeight(zoom);
      total += height;
      dimension = new Dimension(separator, height);
      abstractRow.jPanel.setPreferredSize(dimension);
      abstractRow.jPanel.setMinimumSize(dimension);
      int width = getJComponentWidth();
      dimension = new Dimension(width, height);
      max = Math.max(max, getJComponentWidth());
      // System.out.println(myDimension);
      abstractRow.jComponent.setPreferredSize(dimension);
      abstractRow.jComponent.setMinimumSize(dimension);
    }
    return rowPanelCenter_getSize = new Dimension(max, total);
  }

  protected void addAbstractRow(AbstractRow abstractRow) {
    abstractRow.abstractPlugin = this;
    abstractRow.scoreModel = scoreModel;
    abstractRow.jComponent.addKeyListener(abstractFrame.keyListener);
    abstractRow.jComponent.addKeyListener(scoreModel.keyListener);
    // myAbstractRow.myJComponent.addKeyListener(myAbstractFrame);
    // ---
    addHeaderCenter(abstractRow.jPanel, abstractRow.jComponent);
    abstractRowList.add(abstractRow);
  }

  protected void addHeaderCenter(JComponent jPanel1, JComponent jPanel2) {
    rowPanelHeader.append(jPanel1);
    rowPanelCenter.append(jPanel2);
  }

  /** @param bufferedImage as texture */
  public void setBufferedImage(BufferedImage bufferedImage) {
    this.bufferedImage = bufferedImage;
    for (AbstractRow abstractRow : abstractRowList)
      abstractRow.jComponent.repaint();
  }

  /** @return texture image */
  public BufferedImage getBufferedImage() {
    return bufferedImage;
  }

  public abstract void notifyActive(AbstractFrame abstractFrame);

  public abstract void design(JToolBar jToolBar);

  public abstract void designRows();

  public abstract int getJComponentWidth();

  public int addToHeight() {
    return 0;
  }

  /** {@link EditorPlugin} and {@link TowerPlugin} use this to add menu items to the {@link SelectionRow}
   * 
   * @param myJPopupMenu
   * @param beg
   * @param end */
  public void completePopupMenu(JPopupMenu jPopupMenu, final int beg, final int end) {
    // empty by design
  }

  public final void revalidate() {
    abstractFrame.setZoom(abstractFrame.zoom); // probably because of scroll bar
  }

  public final IntRange getTicksRange() {
    if (abstractFrame.jDialog.isVisible()) {
      int ticks_unit = getTicks_unit();
      Rectangle rectangle = jViewport.getViewRect();
      return new IntRange(rectangle.x / ticks_unit, //
          (rectangle.x + rectangle.width + ticks_unit - 1) / ticks_unit);
    }
    return new IntRange(0, scoreModel.ticksWithBlank());
  }

  /** @param navigableSet may also be null
   * @return */
  public final IntRange getTicksRange(NavigableSet<Integer> navigableSet) {
    IntRange ticksRange = getTicksRange();
    Integer ticks_lower = navigableSet.lower(ticksRange.min() + 1);
    return ticks_lower != null ? ticksRange.withMin(ticks_lower) : ticksRange;
  }

  public final Rectangle jViewport_getViewRect() {
    if (abstractFrame.jDialog.isVisible())
      return jViewport.getViewRect();
    // System.out.println("offscreen rendering 2");
    return new Rectangle(new Point(), rowPanelCenter_getSize);
  }

  public abstract int getSeparatorWidth();

  public final Plugin getPlugin() {
    String string = getClass().getSimpleName();
    return Plugin.valueOf(string.substring(0, string.length() - 6));
  }

  public final int getTicks_unit() {
    return getTicks_unit(zoom());
  }

  public abstract int getTicks_unit(int zoom);

  public final JDialog getDialog() {
    return abstractFrame.jDialog;
  }

  public final int zoom() {
    return abstractFrame.zoom;
  }

  public abstract BufferedImage getViewportImage();

  public final BufferedImage getImage(int pix, int width) {
    Dimension dimension = initSizeBasedOnZoom(abstractFrame.zoom);
    BufferedImage bufferedImage = new BufferedImage(width, dimension.height, BufferedImage.TYPE_INT_RGB); // BufferedImage.TYPE_BYTE_GRAY
    int piy = 0;
    for (AbstractRow abstractRow : abstractRowList) {
      Dimension preferredSize = abstractRow.jComponent.getPreferredSize();
      Graphics2D graphics = bufferedImage.getSubimage(0, piy, width, preferredSize.height).createGraphics();
      graphics.translate(-pix, 0);
      try { // some components ought not to be drawn, for example ConditionerRow
        abstractRow.paintGraphics2D(graphics);
      } catch (RuntimeException runtimeException) {
        System.out.println(runtimeException.getMessage());
      }
      piy += preferredSize.height;
      graphics.dispose();
    }
    return bufferedImage;
  }

  /** @param ticks
   * @return true if viewport adjustment was necessary */
  public void ensureVisible(int ticks) {
    // empty by design
  }

  public void notifySelected() {
    // empty by design
  }

  public final void completeDesign() {
    design(jToolBar);
    designRows();
  }
}
