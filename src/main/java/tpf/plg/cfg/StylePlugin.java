// code by jph
package tpf.plg.cfg;

import javax.swing.JPanel;
import javax.swing.JToolBar;

import ch.alpine.bridge.ref.util.PanelFieldsEditor;
import tpf.cfg.GlobalSwitch;
import tpf.plg.PlainPlugin;
import tpf.plg.TitleRow;

public class StylePlugin extends PlainPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    // n.a.
  }

  @Override
  public void designRows() {
    DisplayGrid displayGrid = new DisplayGrid(scoreModel);
    addSeparator("Themes");
    addAbstractRow(new ThemesGrid(scoreModel, displayGrid));
    addSeparator("Layout");
    addAbstractRow(displayGrid);
    addSeparator("Harmony");
    addAbstractRow(new HarmonyGrid(scoreModel));
    addSeparator("Rhythmic feel");
    addAbstractRow(new RhythmGrid(scoreModel.audioModel));
    addSeparator("Effects");
    addAbstractRow(new EffectsGrid(scoreModel));
    {
      PanelFieldsEditor panelFieldsEditor = PanelFieldsEditor.nested(GlobalSwitch.GLOBAL);
      addHeaderCenter(new JPanel(), panelFieldsEditor.getJPanel());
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
