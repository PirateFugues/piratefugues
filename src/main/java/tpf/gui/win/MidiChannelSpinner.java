// code by jph
package tpf.gui.win;

import java.awt.Dimension;

import javax.swing.JComponent;

import ch.alpine.bridge.swing.SpinnerLabel;
import mid.MidiChannel;

public class MidiChannelSpinner {
  public final SpinnerLabel<MidiChannel> spinnerLabel = SpinnerLabel.of(MidiChannel.values());

  public MidiChannelSpinner() {
    spinnerLabel.setValue(MidiChannel.ch0);
    // setArray(MidiChannel.values());
    // getLabelComponent().setHorizontalAlignment(SwingConstants.LEFT);
    // getLabelComponent().setIcon(ComponentFactory.getIcon("icon.mdq_small.png"));
  }

  public void addToComponentReduced(JComponent myJComponent, String myToolTip) {
    spinnerLabel.addToComponentReduced(myJComponent, new Dimension(42, 28), myToolTip);
  }
}
