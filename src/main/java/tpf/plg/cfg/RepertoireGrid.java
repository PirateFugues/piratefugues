// code by jph
package tpf.plg.cfg;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import ch.alpine.bridge.swing.SpinnerLabel;
import sys.gui.ConfirmDialog;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;
import tpf.syn.var.Variation;

class RepertoireGrid extends PanelGrid {
  RepertoireGrid(ScoreModel scoreModel) {
    super(1);
    this.scoreModel = scoreModel;
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Material", "plugin/icon.material.png", null, firstLabelWidth));
      {
        String toolTip = "material period depth";
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2);
        spinnerLabel.addSpinnerListener(myType -> {
          scoreModel.myScore.period = myType;
          // TODO TPF this too much, but tangents has to be updated
          scoreModel.fireChange(0, scoreModel.myScore.ticks());
        });
        // mySpinnerLabel.setValueSafe(myScoreModel.myScore.period);
        scoreModel.metaSubscribers.add(myScore -> spinnerLabel.setValue(myScore.period));
        spinnerLabel.addToComponent(jPanel, toolTip);
      }
      {
        // TODO TPF material minimum length should be configurable
        String toolTip = "material minimum length/minimum entropy";
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(3, 4, 5, 6);
        spinnerLabel.addSpinnerListener(myType -> {
          // myScoreModel.myScore.period = myType;
          // myScoreModel.fireChange(0, myScoreModel.myScore.ticks());
        });
        spinnerLabel.setEnabled(false);
        spinnerLabel.setValue(4);
        spinnerLabel.addToComponent(jPanel, toolTip);
      }
      jPanel.add(ComponentFactory.createSeparator());
      for (Variation variation : Variation.values()) {
        final JToggleButton jToggleButton = ComponentFactory.createJToggleButtonSmall( //
            variation.imageIcon, variation.toString().toLowerCase() + " variation");
        jToggleButton.setSelected(scoreModel.inlayBuilder.variationSet.contains(variation));
        jToggleButton.addActionListener(actionEvent -> {
          if (jToggleButton.isSelected())
            scoreModel.inlayBuilder.variationSet.add(variation);
          else
            scoreModel.inlayBuilder.variationSet.remove(variation);
          scoreModel.inlayBuilder.resetAll();
          scoreModel.requestTickedRepaint();
        });
        jPanel.add(jToggleButton);
      }
      jPanel.add(ComponentFactory.createSeparator());
      {
        JButton jButton = ComponentFactory.createJButton("icon.brn.png");
        jButton.setToolTipText("auto extract motifs");
        jButton.addActionListener(myActionEvent -> {
          // MotifExtraction.repertoire(myTagModel.myScore);
        });
        // myJMenuItem.setEnabled(myTagModel.myScore.myMaterials.isEmpty());
        jButton.setEnabled(false);
        // myJPopupMenu.add(myJMenuItem);
        jPanel.add(jButton);
      }
      // ---
      {
        JButton jButton = ComponentFactory.createJButton("icon.trs.png");
        jButton.setToolTipText("empty repertoire [?]");
        jButton.addActionListener(myActionEvent -> {
          if (ConfirmDialog.typeYes("clear repertoire")) {
            scoreModel.myScore.clearMotifs();
            scoreModel.fireChange(0, 0);
            // myScoreModel.flagRepertoireUpdate();
            // myScoreModel.updateGui();
          }
        });
        // myJMenuItem.setEnabled(!myTagModel.myScore.myMaterials.isEmpty());
        jPanel.add(jButton);
      }
      // myJPopupMenu.addSeparator();
    }
  }
}
