// code by jph
package tpf.plg;

import java.awt.Dimension;
import java.awt.FontMetrics;

import javax.swing.JTextField;
import javax.swing.JToolBar;

import tpf.gui.row.ScoreMacroRow;

public class PublicPlugin extends PlainPlugin { //
  @Override
  public void design(JToolBar jToolBar) {
    {
      String string = scoreModel.myScore.process.toString();
      JTextField jTextFieldProcess = new JTextField(string);
      jTextFieldProcess.setEditable(false);
      FontMetrics fontMetrics = jTextFieldProcess.getFontMetrics(jTextFieldProcess.getFont());
      if (!jTextFieldProcess.getText().isEmpty()) {
        int width = fontMetrics.stringWidth(string);
        jTextFieldProcess.setPreferredSize(new Dimension(width + 10, 28));
        jToolBar.add(jTextFieldProcess);
      }
    }
    jToolBar.addSeparator();
  }

  @Override
  public void designRows() {
    addAbstractRow(new ScoreMacroRow(scoreModel));
  }

  @Override
  public int getSeparatorWidth() {
    return 0;
  }
  // @Override
  // public int getTicks_unit(int zoom) {
  // // redundant with macroPlugin
  // return (int) ScoreMacroRow.getTicks_unit(myAbstractFrame.zoom); // myScoreModel.myScore.measure() < 32 ? zoom + 2 : zoom + 1; // alibi
  // }
}
