// code by jph
package tpf.plg.mus;

import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.JToggleButton;

import ch.alpine.sonata.Harmony;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.gui.row.AbstractRow;
import tpf.prj.bas.Conditioner;

class HarmonyRow extends AbstractRow {
  Map<Harmony, JToggleButton> map = new EnumMap<>(Harmony.class);

  HarmonyRow(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    jComponent.setLayout(new GridLayout(1, 12));
    for (int type : new IntRange(-6, 6)) { // = -6; type < 6; ++type
      Harmony harmony = Harmony.fromType(type);
      JToggleButton jToggleButton = new JToggleButton("" + type);
      jToggleButton.setSelected(scoreModel.harmonySet.contains(harmony));
      jToggleButton.addActionListener(myActionEvent -> {
        if (jToggleButton.isSelected())
          scoreModel.harmonySet.add(harmony);
        else
          scoreModel.harmonySet.remove(harmony);
        // updateConditionerSet();
        if (scoreModel.harmonySet.size() == Harmony.values().length) {
          JOptionPane.showMessageDialog(null, //
              "You are about to compose\n\u300012 tone music.", //
              "Congratulations!", JOptionPane.INFORMATION_MESSAGE);
        }
      });
      jToggleButton.setFocusable(false);
      jToggleButton.setToolTipText("include scores transposed to " + harmony);
      jToggleButton.setMargin(new Insets(0, 0, 0, 0));
      jComponent.add(jToggleButton);
      map.put(harmony, jToggleButton);
    }
    // ---
    scoreModel.conditionerSubscribers.add(new ConditionerSubscriber() {
      @Override
      public void onStarted() {
        map.values().forEach(jToggleButton -> jToggleButton.setEnabled(false));
      }

      @Override
      public void onLoaded(Conditioner conditioner) {
        map.values().forEach(jToggleButton -> jToggleButton.setEnabled(conditioner.isEmpty()));
      }
    });
  }

  // private void updateConditionerSet() {
  // Conditioner.getInstance().myTransposeCollection.clear();
  // for (Harmony myHarmony : myScoreModel.myHarmonySet)
  // Conditioner.getInstance().myTransposeCollection.add(myHarmony.tonic);
  // System.out.println(Conditioner.getInstance().myTransposeCollection);
  // }
  @Override
  public int getPreferredRowHeight(int zoom) {
    return 22 + zoom;
  }
}
