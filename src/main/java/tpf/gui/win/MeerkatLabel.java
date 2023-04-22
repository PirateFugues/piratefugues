// code by jph
package tpf.gui.win;

import javax.swing.JLabel;

import sys.gui.ComponentFactory;

public class MeerkatLabel {
  public final JLabel jLabel = new JLabel();

  public MeerkatLabel() {
    jLabel.setIcon(ComponentFactory.getIcon("cover/meerkat.png"));
  }
}
