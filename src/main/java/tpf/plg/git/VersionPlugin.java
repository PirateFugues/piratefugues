// code by jph
package tpf.plg.git;

import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import ch.alpine.bridge.ref.FieldsEditorParam;
import sys.gui.ComponentFactory;
import tpf.eng.mod.GitTagModel;
import tpf.plg.PlainPlugin;
import tpf.plg.TitleRow;

public class VersionPlugin extends PlainPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    if (scoreModel instanceof GitTagModel) {
      GitTagModel gitTagModel = (GitTagModel) scoreModel;
      {
        JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.ste.png", "auto-save tower insertions"); // icon.tre.gif
        FieldsEditorParam.GLOBAL.minHeight(jToggleButton);
        jToggleButton.setSelected(gitTagModel.saveTowerActions);
        jToggleButton.addActionListener(myActionEvent -> gitTagModel.saveTowerActions = jToggleButton.isSelected());
        jToolBar.add(jToggleButton);
      }
    }
  }

  @Override
  public void designRows() {
    addAbstractRow(new TitleRow("Timings"));
    addAbstractRow(new TimingGrid(scoreModel));
    // ---
    if (scoreModel instanceof GitTagModel) {
      GitTagModel gitTagModel = (GitTagModel) scoreModel;
      addAbstractRow(new TitleRow("Version history"));
      try {
        addAbstractRow(new VersionRow(gitTagModel));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
  }

  @Override
  public int getSeparatorWidth() {
    return 0;
  }
}
