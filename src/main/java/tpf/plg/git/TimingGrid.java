// code by jph
package tpf.plg.git;

import java.awt.Dimension;
import java.util.TimerTask;

import javax.swing.JLabel;
import javax.swing.JPanel;

import sys.DurationChop;
import sys.gui.ComponentFactory;
import tpf.eng.mod.ScoreModel;
import tpf.plg.PanelGrid;

class TimingGrid extends PanelGrid {
  TimingGrid(ScoreModel scoreModel) {
    super(1);
    JLabel jLabelEditing = new JLabel(ComponentFactory.getIcon("icon.ntp.gif"));
    JLabel jLabelPlayback = new JLabel(ComponentFactory.getIcon("icon.ply.png"));
    JLabel jLabelCompute = new JLabel(ComponentFactory.getIcon("icon.rub.gif"));
    {
      JPanel jPanel = addPanel();
      // ---
      jLabelEditing.setToolTipText("total editing time");
      jLabelEditing.setPreferredSize(new Dimension(80, 28));
      jPanel.add(jLabelEditing);
      // ---
      jLabelPlayback.setToolTipText("total playback time");
      jLabelPlayback.setPreferredSize(new Dimension(80, 28));
      jPanel.add(jLabelPlayback);
      // ---
      jLabelCompute.setToolTipText("total computing time");
      jLabelCompute.setPreferredSize(new Dimension(80, 28));
      jPanel.add(jLabelCompute);
    }
    // ---
    scoreModel.timer.schedule(new TimerTask() {
      @Override
      public void run() {
        jLabelEditing.setText(DurationChop.fromMillis(scoreModel.durationTracker.millis).toHMS());
        jLabelPlayback.setText(DurationChop.fromMillis(scoreModel.playbackScheduler.millisPlayback).toHMS());
        jLabelCompute.setText(DurationChop.fromMillis(scoreModel.towerBuilder.millis).toHMS());
      }
    }, 0, 1000);
  }
}
