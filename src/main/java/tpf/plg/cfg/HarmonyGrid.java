// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.gui.ComponentFactory;
import tpf.eng.hrm.TheoryType;
import tpf.eng.mod.ScoreModel;
import tpf.plg.PanelGrid;

class HarmonyGrid extends PanelGrid {
  HarmonyGrid(ScoreModel scoreModel) {
    super(1);
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Method", "icon.men.png", null, firstLabelWidth));
      {
        SpinnerLabel<TheoryType> spinnerLabel = SpinnerLabel.of(TheoryType.values());
        spinnerLabel.addSpinnerListener(theoryType -> {
          scoreModel.theoryType = theoryType;
          scoreModel.fireChange(0, scoreModel.myScore.ticks());
        });
        spinnerLabel.setMenuHover(true);
        spinnerLabel.setValue(scoreModel.theoryType);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(60, 28), "theory type");
      }
    }
  }
}
