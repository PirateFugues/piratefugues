// code by jph
package tpf.plg.mus;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JTextArea;

import tpf.eng.mod.ScoreModel;
import tpf.gui.ColorUtil;
import tpf.gui.row.AbstractRow;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.ConditionerReport;

class StatisticsRow extends AbstractRow {
  private JTextArea jTextArea = new JTextArea();

  StatisticsRow(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    jTextArea.setForeground(ColorUtil.GLOBAL.SELECTION.darker());
    jTextArea.setSelectionColor(MusedataRow.selectionRectColor);
    jTextArea.setEditable(false);
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    jTextArea.setOpaque(false);
    jTextArea.getCaret().setVisible(false);
    jComponent.setLayout(new BorderLayout());
    jComponent.add("Center", jTextArea);
    scoreModel.conditionerSubscribers.add(myConditioner -> updateGui(myConditioner));
    updateGui(Conditioner.getInstance()); // TODO TPF this should not be necessary?
  }

  private void updateGui(Conditioner conditioner) {
    jTextArea.setText( //
        new ConditionerReport(conditioner) //
            .asString(scoreModel.myScore.voices(), scoreModel.myScore.division));
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    jTextArea.setFont(new Font(Font.DIALOG, Font.PLAIN, 10 + zoom / 2));
    return 46 + zoom * 2;
  }
}
