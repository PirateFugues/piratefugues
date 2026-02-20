// code by jph
package tpf.mid.vst;

import ch.alpine.sonata.tri.cho.BalancedChordScore;
import ch.alpine.sonata.tri.cho.ChordScore;
import sys.dat.Manager;
import tpf.cfg.LocalStatic;
import tpf.gui.ComponentFactory;

class DefaultPiano extends VirtualStudio {
  protected final Manager manager;
  int order;

  DefaultPiano(String name, String icon) {
    super(name, ComponentFactory.getIcon("virtualstudio/thumb." + icon + ".png"));
    manager = LocalStatic.INSTANCE.getUserManager(getClass().getCanonicalName() + "." + icon);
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
