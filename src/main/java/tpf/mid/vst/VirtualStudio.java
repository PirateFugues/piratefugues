// code by jph
package tpf.mid.vst;

import java.awt.Dimension;
import java.util.Collections;
import java.util.Set;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.tri.cho.ChordScore;
import sys.img.ImageConvert;

public abstract class VirtualStudio {
  public static final Dimension iconDimension = new Dimension(52, 28);
  // ---
  private final String string;
  final ImageIcon imageIcon;
  final ImageIcon lightIcon;
  // MidiDevice.Info myMidiDeviceInfoAutoCloseable = null; // set via switchMidiDeviceInfoReceiver so that previous receiver can be closed
  /** so far, all organs use channel 1 for all nrpn register commands */
  public int nrpn_channel = 1;

  public VirtualStudio(String string, ImageIcon imageIcon) {
    this.string = string;
    this.imageIcon = imageIcon;
    lightIcon = new ImageIcon(ImageConvert.modifHSV(imageIcon.getImage(), 0.5, 1), "light icon");
    // ImageConvert.reduceIntensity(myImageIcon, 0.7);
  }

  public abstract String getShortDescription();

  public abstract String getRemark();

  abstract boolean isApproved();

  public abstract ChordScore createChordScore();

  public abstract int getDefaultChannel();

  public Set<Integer> getNrpnFor(int channel, Dynamic dynamics) {
    return Collections.emptySet();
  }

  public void sendAllNrpnOff() {
    // empty by default
  }

  /** @param channel between 0 and 15
   * @return */
  public abstract int channel(int channel);

  abstract VirtualStudioEditor createEditor();

  abstract void manifest();

  @Override
  public final String toString() {
    return string;
  }
}
