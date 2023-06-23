// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.stream.IntStream;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.gui.ComponentFactory;
import tpf.eng.mod.AudioModel;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

class RhythmGrid extends PanelGrid {
  RhythmGrid(AudioModel audioModel) {
    super(2);
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Staccato", "icon.app.gif", "shortens notes by a factor", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4);
        spinnerLabel.addSpinnerListener(myType -> audioModel.staccatoDepth = myType);
        spinnerLabel.setValue(audioModel.staccatoDepth);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "staccato until depth");
      }
      // ---
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-10, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.staccatoLevel = myType);
        spinnerLabel.setValue(audioModel.staccatoLevel);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(25, 28), "staccato level");
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Swing", "icon.swb.png", "prologation and shortening of notes", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4);
        spinnerLabel.addSpinnerListener(myType -> audioModel.swingDepth = myType);
        spinnerLabel.setValue(audioModel.swingDepth);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "swing on depth");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-10, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.swingLevel = myType);
        spinnerLabel.setValue(audioModel.swingLevel);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(25, 28), "swing level");
      }
      jPanel.add(LayoutUtils.getSeparator());
      jPanel.add(ComponentFactory.getJLabel("Limp", "icon.cru.png", "random tempo variation", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.range(0, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.limp = myType);
        spinnerLabel.setValue(audioModel.limp);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "variation");
      }
    }
  }
}
