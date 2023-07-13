// code by jph
package tpf.gui.win;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JComponent;
import javax.swing.JPanel;

public final class RowPanel {
  public final JPanel jPanel = new JPanel(new GridBagLayout());
  private final GridBagConstraints gridBagConstraints = new GridBagConstraints();

  public RowPanel() {
    gridBagConstraints.fill = GridBagConstraints.HORIZONTAL;
    gridBagConstraints.weightx = 1;
    jPanel.setOpaque(false);
  }

  public void append(JComponent jComponent) {
    ++gridBagConstraints.gridy; // initially -1
    jPanel.add(jComponent, gridBagConstraints);
    jPanel.repaint();
  }
}
