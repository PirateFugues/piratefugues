// code by jph
package tpf.syn.sel;

import javax.swing.ImageIcon;

import eng.gui.ComponentFactory;

public enum Selector {
  CONFIG, //
  STATUS, //
  EMOTION, //
  RANDOM; //
  // ---

  public final ImageIcon imageIcon = ComponentFactory.getIcon("selector/icon." + toString().toLowerCase() + ".png");
}
