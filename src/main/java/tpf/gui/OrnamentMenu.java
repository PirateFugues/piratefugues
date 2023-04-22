// code by jph
package tpf.gui;

import java.util.Arrays;
import java.util.List;

import javax.swing.ImageIcon;

import tpf.eng.mus.Ornament;

public abstract class OrnamentMenu extends EnumMenu<Ornament> {
  @Override
  protected List<Ornament> getList() {
    return Arrays.asList(Ornament.values());
  }

  @Override
  protected ImageIcon getImageIcon(Ornament ornament) {
    return ornament.imageIconHi;
  }
}
