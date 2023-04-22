// code by jph
package tpf.gui;

import java.util.Arrays;
import java.util.List;

import javax.swing.ImageIcon;

import tpf.eng.mod.ClefBoundsModel;
import tpf.eng.mus.Clef;

public abstract class ClefMenu extends EnumMenu<Clef> {
  final ClefBoundsModel clefBoundsModel;

  public ClefMenu(ClefBoundsModel clefBoundsModel) {
    this.clefBoundsModel = clefBoundsModel;
  }

  @Override
  protected List<Clef> getList() {
    return Arrays.asList(Clef.values());
  }

  @Override
  protected ImageIcon getImageIcon(Clef clef) {
    return clef.myImageIcon;
  }

  @Override
  protected String getString(Clef clef) {
    return clef.toString() + " " + clefBoundsModel.getPitchRange(clef); // can drop if necessary
  }
}
