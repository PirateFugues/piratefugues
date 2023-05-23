// code by jph
package tpf.gui.win;

import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.SwingConstants;

import mid.MidiChannel;
import sys.gui.ComponentFactory;
import sys.gui.SpinnerLabel;

public class MidiChannelSpinner extends SpinnerLabel<MidiChannel> {
  public MidiChannelSpinner() {
    setArray(MidiChannel.values());
    getLabelComponent().setHorizontalAlignment(SwingConstants.LEFT);
    getLabelComponent().setIcon(ComponentFactory.getIcon("icon.mdq_small.png"));
  }

  public void addToComponentReduced(JComponent myJComponent, String myToolTip) {
    addToComponentReduced(myJComponent, new Dimension(42, 28), myToolTip);
  }
}
