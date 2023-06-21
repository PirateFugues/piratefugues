// code by jph
package tpf.syn.sel;

import java.io.File;

import javax.swing.ImageIcon;

import eng.gui.ComponentFactory;

public enum Selector {
  CONFIG, //
  STATUS, //
  EMOTION, //
  RANDOM; //
  // ---

  public final ImageIcon imageIcon = ComponentFactory.getIcon("selector" + File.separator + "icon." + toString().toLowerCase() + ".png");
}
