// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import eng.gui.ComponentFactory;
import sys.gui.ConfirmDialog;
import tpf.dep.SpinnerLabelOld;
import tpf.eng.mod.ScoreModel;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;
import tpf.syn.var.Variation;

class RepertoireGrid extends PanelGrid {
  RepertoireGrid(ScoreModel scoreModel) {
    super(1);
    this.scoreModel = scoreModel;
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Material", "plugin/icon.material.png", null, firstLabelWidth));
      {
        String toolTip = "material period depth";
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> {
          scoreModel.myScore.period = myType;
          // TODO this too much, but tangents has to be updated
          scoreModel.fireChange(0, scoreModel.myScore.ticks());
        });
        spinnerLabel.setList(Arrays.asList(0, 1, 2)); // setStream(IntStream.rangeClosed(0, 2).boxed());
        // mySpinnerLabel.setValueSafe(myScoreModel.myScore.period);
        scoreModel.metaSubscribers.add(myScore -> spinnerLabel.setValueSafe(myScore.period));
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      {
        // TODO material minimum length should be configurable
        String toolTip = "material minimum length/minimum entropy";
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> {
          // myScoreModel.myScore.period = myType;
          // myScoreModel.fireChange(0, myScoreModel.myScore.ticks());
        });
        spinnerLabel.setEnabled(false);
        spinnerLabel.setList(Arrays.asList(3, 4, 5, 6)); // setStream(IntStream.rangeClosed(3, 6).boxed());
        spinnerLabel.setValueSafe(4);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
      for (Variation variation : Variation.values()) {
        final JToggleButton jToggleButton = LayoutUtils.getJToggleButtonSmall( //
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
      jPanel.add(LayoutUtils.getSeparator());
      {
        JButton jButton = LayoutUtils.getJButton("icon.brn.png");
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
        JButton jButton = LayoutUtils.getJButton("icon.trs.png");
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
