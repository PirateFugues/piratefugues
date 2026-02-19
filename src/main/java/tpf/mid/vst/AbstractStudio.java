// code by jph
package tpf.mid.vst;

import javax.swing.ImageIcon;

import ch.alpine.sonata.tri.cho.BalancedChordScore;
import ch.alpine.sonata.tri.cho.ChordScore;

abstract class AbstractStudio extends VirtualStudio {
  AbstractStudio(String string, ImageIcon imageIcon) {
    super(string, imageIcon);
  }

  @Override
  public String getShortDescription() {
    return "all channels as-is";
  }

  @Override
  public String getRemark() {
    return "chords on channel " + getDefaultChannel();
  }

  @Override
  boolean isApproved() {
    return true;
  }

  @Override
  public ChordScore createChordScore() {
    return new BalancedChordScore(1, getDefaultChannel());
  }

  @Override
  public int getDefaultChannel() {
    return 0;
  }

  @Override
  public int channel(int channel) {
    return channel;
  }

  @Override
  VirtualStudioEditor createEditor() {
    return null;
  }

  @Override
  void manifest() {
    // empty by default
  }
}
