// code by jph
package tpf.gui;

import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.JToolBar;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.bridge.swing.SpinnerListener;
import sys.mat.IntRange;

public class ZoomSpinner {
  public static final IntRange zoom_max = new IntRange(0, 7);
  // ---

  private ZoomSpinner(JComponent jToolBar, int zoom, SpinnerListener<Integer> spinnerListener) {
    SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(zoom_max.toList());
    spinnerLabel.addSpinnerListener(spinnerListener);
    spinnerLabel.addToComponentReduced(jToolBar, new Dimension(40, 28), "zoom");
    spinnerLabel.setValue(zoom);
  }

  public static void install(JToolBar jToolBar, int zoom, SpinnerListener<Integer> spinnerListener) {
    new ZoomSpinner(jToolBar, zoom, spinnerListener);
  }
}
