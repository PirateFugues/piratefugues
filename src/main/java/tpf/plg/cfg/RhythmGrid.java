// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.Arrays;
import java.util.stream.IntStream;

import javax.swing.JPanel;

import eng.gui.ComponentFactory;
import tpf.dep.SpinnerLabelOld;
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
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.staccatoDepth = myType);
        spinnerLabel.setList(Arrays.asList(0, 1, 2, 3, 4)); // .setStream(IntStream.rangeClosed(0, 4).boxed());
        spinnerLabel.setValueSafe(audioModel.staccatoDepth);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "staccato until depth");
      }
      // ---
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.staccatoLevel = myType);
        spinnerLabel.setStream(IntStream.range(-10, 10 + 1).boxed()); // .setStream(IntStream.rangeClosed(-10, 10).boxed());
        spinnerLabel.setValueSafe(audioModel.staccatoLevel);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(25, 28), "staccato level");
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Swing", "icon.swb.png", "prologation and shortening of notes", firstLabelWidth));
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.swingDepth = myType);
        spinnerLabel.setList(Arrays.asList(0, 1, 2, 3, 4)); // .setStream(IntStream.rangeClosed(0, 4).boxed());
        spinnerLabel.setValueSafe(audioModel.swingDepth);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "swing on depth");
      }
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.swingLevel = myType);
        spinnerLabel.setStream(IntStream.range(-10, 10 + 1).boxed()); // .setStream(IntStream.rangeClosed(-10, 10).boxed());
        spinnerLabel.setValueSafe(audioModel.swingLevel);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(25, 28), "swing level");
      }
      jPanel.add(LayoutUtils.getSeparator());
      jPanel.add(ComponentFactory.getJLabel("Limp", "icon.cru.png", "random tempo variation", firstLabelWidth));
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.limp = myType);
        spinnerLabel.setStream(IntStream.range(0, 10 + 1).boxed()); // .setStream(IntStream.rangeClosed(0, 10).boxed());
        spinnerLabel.setValueSafe(audioModel.limp);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "variation");
      }
    }
  }
}
