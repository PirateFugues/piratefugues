// code by jph
package tpf.plg.mus;

import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JToggleButton;

import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class ActionsGrid extends PanelGrid { // this name is stupid
  ActionsGrid(ScoreModel scoreModel) {
    super(1);
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "number of subsequent notes in a voice to be checked for consistency";
        jPanel.add(ComponentFactory.createJLabel("Extensions", "icon.bra.png", toolTip, ConditionerGrid.extendedLabelWidth));
      }
      {
        JToggleButton jToggleButton = ComponentFactory.createJToggleButton("icon.bra.png", "include suggestions from loaded database in editor");
        jToggleButton.setPreferredSize(new Dimension(28, 28));
        jToggleButton.setFocusable(false);
        jToggleButton.setSelected(scoreModel.conditionerTangentsBundle);
        jToggleButton.addActionListener(myActionEvent -> scoreModel.conditionerTangentsBundle = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
    }
  }
}
