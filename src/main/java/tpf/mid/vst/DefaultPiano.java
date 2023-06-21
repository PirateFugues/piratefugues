// code by jph
package tpf.mid.vst;

import eng.gui.ComponentFactory;
import tpf.Manager;
import tpf.cfg.LocalStatic;
import tpf.mid.cho.BalancedChordScore;
import tpf.mid.cho.ChordScore;

class DefaultPiano extends VirtualStudio {
  protected final Manager manager;
  int order;

  DefaultPiano(String myName, String myIcon) {
    super(myName, ComponentFactory.getIcon("virtualstudio/thumb." + myIcon + ".png"));
    manager = LocalStatic.getUserManager(getClass().getCanonicalName() + "." + myIcon);
    order = manager.getInteger("order", 1);
  }

  @Override
  public String getShortDescription() {
    return "chord polyphony: " + order;
  }

  @Override
  public String getRemark() {
    return "";
  }

  @Override
  boolean isApproved() {
    return true;
  }

  @Override
  public ChordScore createChordScore() {
    return new BalancedChordScore(order, getDefaultChannel());
  }

  @Override
  public final int getDefaultChannel() {
    return 0;
  }

  @Override
  public int channel(int channel) {
    return getDefaultChannel();
  }

  @Override
  public VirtualStudioEditor createEditor() {
    return new DefaultPianoEditor(this, 0);
  }

  @Override
  public void manifest() {
    // System.out.println("manifest " + myFile);
    manager.setProperty("order", order);
    manager.manifest();
  }
}
