// code by jph
package tpf.plg;

import javax.swing.JToolBar;

import tpf.eng.mod.VoiceModel;
import tpf.gui.row.IvoryMacroRow;
import tpf.gui.row.SelectionRow;

public class MacroPlugin extends SheetPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    // n.a.
  }

  @Override
  public final void designRows() {
    addAbstractRow(new SelectionRow(scoreModel.audioModel));
    for (VoiceModel voiceModel : scoreModel.voiceModelList)
      addAbstractRow(new IvoryMacroRow(voiceModel));
    registerAudioSubscriber();
  }

  @Override
  public final int getJComponentWidth() {
    return (scoreModel.myScore.measures() + scoreModel.displayConfiguration.blank) * scoreModel.myScore.measure() * getTicks_unit();
  }

  @Override
  public int getSeparatorWidth() {
    return 0;
  }

  @Override
  public int getTicks_unit(int zoom) {
    return scoreModel.myScore.measure() < 32 ? zoom + 2 : zoom + 1;
  }
}
