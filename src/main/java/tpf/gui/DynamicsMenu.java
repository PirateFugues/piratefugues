// code by jph
package tpf.gui;

import java.util.Arrays;
import java.util.List;

import javax.swing.ImageIcon;

import eng.Dynamics;
import sys.gui.EnumMenu;

public abstract class DynamicsMenu extends EnumMenu<Dynamics> {
  @Override
  protected List<Dynamics> getList() {
    return Arrays.asList(Dynamics.values());
  }

  @Override
  protected String getString(Dynamics dynamics) {
    return dynamics.string;
  }

  @Override
  protected ImageIcon getImageIcon(Dynamics dynamics) {
    return DynamicsIcon.MAP.get(dynamics).imageIcon;
  }
}
