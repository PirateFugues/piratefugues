// code by jph
package tpf.plg.cfg;

import java.util.stream.IntStream;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import tpf.eng.mod.AdvAudioModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class RhythmGrid extends PanelGrid {
  public RhythmGrid(AdvAudioModel audioModel) {
    super(2);
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Staccato", "icon.app.gif", "shortens notes by a factor", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4);
        spinnerLabel.addSpinnerListener(myType -> audioModel.staccatoDepth = myType);
        spinnerLabel.setValue(audioModel.staccatoDepth);
        spinnerLabel.addToComponent(jPanel, "staccato until depth");
      }
      // ---
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-10, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.staccatoLevel = myType);
        spinnerLabel.setValue(audioModel.staccatoLevel);
        spinnerLabel.addToComponent(jPanel, "staccato level");
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Swing", "icon.swb.png", "prologation and shortening of notes", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4);
        spinnerLabel.addSpinnerListener(myType -> audioModel.swingDepth = myType);
        spinnerLabel.setValue(audioModel.swingDepth);
        spinnerLabel.addToComponent(jPanel, "swing on depth");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-10, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.swingLevel = myType);
        spinnerLabel.setValue(audioModel.swingLevel);
        spinnerLabel.addToComponent(jPanel, "swing level");
      }
    }
  }
}
