// code by jph
package tpf.eng.mus;

import javax.swing.ImageIcon;

import sys.gui.ComponentFactory;

public enum Stem {
  UP(+1), //
  DN(-1); //
  // "no stem" is not an option (if desired have to revert to other filter)

  public final int signature;
  public final ImageIcon imageIcon = ComponentFactory.getIcon("icon.arr." + toString().toLowerCase() + ".gif");

  private Stem(final int signature) {
    this.signature = signature;
  }

  public Stem toggle() {
    return equals(UP) ? DN : UP;
  }

  public static Stem fromSignature(int signature) {
    return signature == 1 ? UP : DN;
  }
}
