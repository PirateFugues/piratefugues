// code by jph
package tpf.gui;

import java.util.List;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Ornament;
import sys.gui.EnumMenu;

public abstract class OrnamentMenu extends EnumMenu<Ornament> {
  @Override
  protected List<Ornament> getList() {
    return List.of(Ornament.values());
  }

  @Override
  protected ImageIcon getImageIcon(Ornament ornament) {
    return OrnamentIcon.MAP.get(ornament).imageIconHi;
  }
}
