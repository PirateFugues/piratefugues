// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.util.List;

import javax.swing.JComponent;

import ch.alpine.bridge.swing.SpinnerListener;
import sys.gui.SpinnerLabel;
import tpf.plg.Plugin;

public class PluginSpinner {
  public PluginSpinner(JComponent myJToolBar, List<Plugin> list, Plugin plugin, SpinnerListener<Plugin> spinnerListener) {
    final SpinnerLabel<Plugin> spinnerLabel = new SpinnerLabel<>();
    spinnerLabel.addSpinnerListener(spinnerListener);
    spinnerLabel.setList(list);
    spinnerLabel.addToComponentReduced(myJToolBar, new Dimension(50, 28), "plugin");
    spinnerLabel.setValueSafe(plugin);
  }
}
