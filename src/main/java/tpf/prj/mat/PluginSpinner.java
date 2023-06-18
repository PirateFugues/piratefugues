// code by jph
package tpf.prj.mat;

import java.awt.Dimension;
import java.util.List;

import javax.swing.JComponent;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.bridge.swing.SpinnerListener;
import tpf.plg.Plugin;

public class PluginSpinner {
  public PluginSpinner(JComponent myJToolBar, List<Plugin> list, Plugin plugin, SpinnerListener<Plugin> spinnerListener) {
    SpinnerLabel<Plugin> spinnerLabel = SpinnerLabel.of(list);
    spinnerLabel.addSpinnerListener(spinnerListener);
    spinnerLabel.addToComponentReduced(myJToolBar, new Dimension(50, 28), "plugin");
    spinnerLabel.setValue(plugin);
  }
}
