// code by jph
package tpf.plg.cfg;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.sonata.hrm.TheoryType;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class HarmonyGrid extends PanelGrid {
  HarmonyGrid(ScoreModel scoreModel) {
    super(1);
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Method", "icon.men.png", null, firstLabelWidth));
      {
        SpinnerLabel<TheoryType> spinnerLabel = SpinnerLabel.of(TheoryType.values());
        spinnerLabel.addSpinnerListener(theoryType -> {
          scoreModel.theoryType = theoryType;
          scoreModel.fireChange(0, scoreModel.myScore.ticks());
        });
        spinnerLabel.setMenuHover(true);
        spinnerLabel.setValue(scoreModel.theoryType);
        spinnerLabel.addToComponent(jPanel, "theory type");
      }
    }
  }
}
