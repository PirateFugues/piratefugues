// code by jph
package tpf.plg;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JPanel;

import sys.gui.WindowAncestor;
import tpf.gui.row.AbstractRow;

public abstract class PanelGrid extends AbstractRow {
  /** encouraged for unified look-and-feel */
  protected static final int firstLabelWidth = 74;
  // ---
  final int rows;
  final int row_height;
  private JPanel jPanelGrid;

  public PanelGrid(int rows) {
    this(rows, 30);
  }

  private PanelGrid(int rows, int row_height) {
    this.rows = rows;
    this.row_height = row_height;
    // ---
    jPanelGrid = new JPanel(new GridLayout(rows, 1));
    jPanelGrid.setOpaque(false);
    jComponent.setLayout(new BorderLayout());
    jComponent.add("Center", jPanelGrid);
    // ---
    WindowAncestor.movesBy(jComponent);
  }

  protected JPanel addPanel() {
    JPanel jPanel = new JPanel();
    FlowLayout flowLayout = new FlowLayout(FlowLayout.LEADING);
    flowLayout.setHgap(1);
    flowLayout.setVgap(1);
    jPanel.setLayout(flowLayout);
    jPanel.setOpaque(false);
    jPanelGrid.add(jPanel);
    return jPanel;
  }

  @Override
  public final int getPreferredRowHeight(int zoom) {
    return rows * row_height;
  }
}
