// code by jph
package tpf.plg.cfg;

import javax.swing.JToolBar;

import tpf.HcSvntDracones;
import tpf.eng.mod.VoiceModel;
import tpf.gui.GlobalInfoMenu;
import tpf.plg.PlainPlugin;
import tpf.plg.TitleRow;

public class ConfigPlugin extends PlainPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    if (!HcSvntDracones.hasRoot()) {
      jToolBar.add(GlobalInfoMenu.createJButton());
    }
  }

  @Override
  public void designRows() {
    addSeparator("Title & Comment");
    addAbstractRow(new TitleGrid(scoreModel));
    addSeparator("Key Signature & Mode");
    addAbstractRow(new KeyGrid(scoreModel));
    addSeparator("Measure & Division");
    addAbstractRow(new MeasureGrid(scoreModel));
    addSeparator("Repertoire");
    addAbstractRow(new RepertoireGrid(scoreModel));
    addSeparator("Tempo & Ritardando");
    addAbstractRow(new TempoGrid(scoreModel));
    addSeparator("Playback");
    addAbstractRow(new PlaybackGrid(scoreModel));
    addSeparator("Instruments");
    for (VoiceModel voiceModel : scoreModel.voiceModelList) {
      addAbstractRow(new VoiceGrid(voiceModel));
    }
    if (!HcSvntDracones.hasRoot()) {
      addSeparator("Instrument");
      addAbstractRow(new VirtualStudioGrid());
    }
  }

  public void addSeparator(String string) {
    addAbstractRow(new TitleRow(string));
  }

  @Override
  public int getSeparatorWidth() {
    return 0;
  }
}
