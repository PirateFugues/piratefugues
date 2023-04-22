// code by jph
package tpf.gui;

import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.JToolBar;

import ch.alpine.bridge.swing.SpinnerListener;
import sys.gui.SpinnerLabel;
import sys.mat.IntRange;

public class ZoomSpinner {
  public static final IntRange zoom_max = new IntRange(0, 7);
  // ---

  private ZoomSpinner(JComponent jToolBar, int zoom, SpinnerListener<Integer> spinnerListener) {
    final SpinnerLabel<Integer> spinnerLabel = new SpinnerLabel<>();
    spinnerLabel.addSpinnerListener(spinnerListener);
    spinnerLabel.setList(zoom_max.toList());
    spinnerLabel.addToComponentReduced(jToolBar, new Dimension(20, 28), "zoom");
    spinnerLabel.setValueSafe(zoom);
  }

  public static void install(JToolBar jToolBar, int zoom, SpinnerListener<Integer> spinnerListener) {
    new ZoomSpinner(jToolBar, zoom, spinnerListener);
  }
}
