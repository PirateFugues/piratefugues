// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;

import javax.swing.JPanel;

import sys.gui.ComponentFactory;
import tpf.dep.SpinnerLabelOld;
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
        SpinnerLabelOld<TheoryType> spinnerLabel = new SpinnerLabelOld<>(theoryType -> {
          scoreModel.theoryType = theoryType;
          scoreModel.fireChange(0, scoreModel.myScore.ticks());
        });
        spinnerLabel.setArray(TheoryType.values());
        spinnerLabel.setMenuHover(true);
        spinnerLabel.setValueSafe(scoreModel.theoryType);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(60, 28), "theory type");
      }
    }
  }
}
