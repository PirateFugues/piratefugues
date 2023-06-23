// code by jph
package tpf.plg.cfg;

import javax.swing.JLabel;
import javax.swing.JPanel;

import sys.mat.IntRange;
import tpf.plg.PanelGrid;

public class TestGrid extends PanelGrid {
  public TestGrid(int rows) {
    super(rows);
    for (int count : IntRange.positive(rows)) {
      JPanel jPanel = addPanel();
      jPanel.add(new JLabel("" + count));
    }
  }
}
