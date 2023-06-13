// code by jph
package tpf.plg.mus;

import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JToggleButton;

import ch.alpine.bridge.swing.SpinnerLabel;
import sys.gui.ComponentFactory;
import tpf.eng.mod.ScoreModel;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

public class SearchGrid extends PanelGrid {
  // final JLabel myJLabelTotal = new JLabel(ComponentFactory.getIcon("icon.box.png")); // the design is flawed , SwingConstants.LEFT
  public SearchGrid(ScoreModel scoreModel) {
    super(1);
    JPanel myJPanel = addPanel();
    {
      {
        final String toolTip = "enable search features for user (typically by middle-click)";
        JToggleButton jToggleButton = LayoutUtils.getJToggleButton();
        jToggleButton.setIcon(ComponentFactory.getIcon("icon.snc.png"));
        jToggleButton.setText("Searches");
        jToggleButton.setToolTipText(toolTip);
        jToggleButton.setPreferredSize(new Dimension(ConditionerGrid.extendedLabelWidth, 28)); // vgap=1
        jToggleButton.setSelected(scoreModel.matcherEnabled);
        jToggleButton.addActionListener(myActionEvent -> scoreModel.matcherEnabled = jToggleButton.isSelected());
        myJPanel.add(jToggleButton);
      }
      {
        JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.ros.png", "max. one result per score");
        jToggleButton.setPreferredSize(new Dimension(28, 28));
        jToggleButton.setFocusable(false);
        jToggleButton.setSelected(scoreModel.matcherUnique);
        jToggleButton.addActionListener(myActionEvent -> scoreModel.matcherUnique = jToggleButton.isSelected());
        myJPanel.add(jToggleButton);
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(ScoreModel.matcherLimits);
        spinnerLabel.addSpinnerListener(type -> scoreModel.matcherLimit = type);
        spinnerLabel.setValue(scoreModel.matcherLimit);
        spinnerLabel.addToComponentReduced(myJPanel, new Dimension(50, 28), "limit search results");
      }
    }
  }
}
