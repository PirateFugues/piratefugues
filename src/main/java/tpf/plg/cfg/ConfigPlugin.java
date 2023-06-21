// code by jph
package tpf.plg.cfg;

import javax.swing.JToolBar;

import tpf.HcSvntDracones;
import tpf.gui.ConfigurationMenu;
import tpf.gui.GlobalInfoMenu;
import tpf.plg.PlainPlugin;
import tpf.plg.TitleRow;

public class ConfigPlugin extends PlainPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    if (!HcSvntDracones.hasRoot()) {
      jToolBar.add(GlobalInfoMenu.createJButton());
      jToolBar.add(ConfigurationMenu.createJButton());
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
