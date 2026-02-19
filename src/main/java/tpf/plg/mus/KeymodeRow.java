// code by jph
package tpf.plg.mus;

import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JToggleButton;

import ch.alpine.sonata.KeyMode;
import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.gui.row.AbstractRow;
import tpf.prj.bas.Conditioner;

class KeymodeRow extends AbstractRow {
  Map<KeyMode, JToggleButton> map = new EnumMap<>(KeyMode.class);

  KeymodeRow(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    jComponent.setLayout(new GridLayout(1, 12));
    for (KeyMode keyMode : KeyMode.values()) {
      JToggleButton jToggleButton = new JToggleButton(keyMode.getShortName());
      jToggleButton.setSelected(scoreModel.keyModeSet.contains(keyMode));
      jToggleButton.addActionListener(myActionEvent -> {
        if (jToggleButton.isSelected())
          scoreModel.keyModeSet.add(keyMode);
        else
          scoreModel.keyModeSet.remove(keyMode);
      });
      jToggleButton.setToolTipText("include scores in " + keyMode.toString() + " mode");
      jToggleButton.setFocusable(false);
      jToggleButton.setMargin(new Insets(0, 0, 0, 0));
      jComponent.add(jToggleButton);
      map.put(keyMode, jToggleButton);
    }
    // ---
    scoreModel.conditionerSubscribers.add(new ConditionerSubscriber() {
      @Override
      public void onStarted() {
        map.values().forEach(myJToggleButton -> myJToggleButton.setEnabled(false));
      }

      @Override
      public void onLoaded(Conditioner myConditioner) {
        map.values().forEach(myJToggleButton -> myJToggleButton.setEnabled(myConditioner.isEmpty()));
      }
    });
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 22 + zoom;
  }
}
