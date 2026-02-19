// code by jph
package tpf.gui;

import java.util.List;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Dynamic;
import sys.gui.EnumMenu;

public abstract class DynamicMenu extends EnumMenu<Dynamic> {
  @Override
  protected List<Dynamic> getList() {
    return List.of(Dynamic.values());
  }

  @Override
  protected String getString(Dynamic dynamics) {
    return dynamics.string;
  }

  @Override
  protected ImageIcon getImageIcon(Dynamic dynamics) {
    return DynamicIcon.MAP.get(dynamics).imageIcon;
  }
}
