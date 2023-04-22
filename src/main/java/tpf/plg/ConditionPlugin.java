// code by jph
package tpf.plg;

import java.awt.Dimension;
import java.util.Set;

import javax.swing.ImageIcon;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import sys.col.ImageConvert;
import tpf.plg.inl.InlayPlugin;
import tpf.prj.bas.Condition;
import tpf.syn.bld.ConditionBuilder;

public abstract class ConditionPlugin extends ScorePlugin {
  protected static final Dimension dimension = new Dimension(24, 28);

  public abstract ConditionBuilder getConditionBuilder();

  @Override
  public final void design(JToolBar jToolBar) {
    if (!(this instanceof InlayPlugin)) {
      appendNoteEditorSpinner();
      jToolBar.addSeparator();
    }
    {
      final Set<Condition> conditionSet = getConditionBuilder().conditionSet;
      Set<Condition> useless = getConditionBuilder().getUseless();
      for (Condition condition : Condition.values())
        if (!useless.contains(condition)) {
          final JToggleButton jToggleButton = new JToggleButton();
          try {
            jToggleButton.setIcon(new ImageIcon(ImageConvert.modifHSV( //
                condition.imageIcon.getImage(), 0.25, 1), "light icon"));
          } catch (Exception exception) {
            exception.printStackTrace();
          }
          jToggleButton.setSelectedIcon(condition.imageIcon);
          jToggleButton.setPreferredSize(dimension);
          jToggleButton.setToolTipText(condition + " condition");
          jToggleButton.setSelected(conditionSet.contains(condition));
          jToggleButton.addActionListener(myActionEvent -> {
            if (jToggleButton.isSelected())
              conditionSet.add(condition);
            else
              conditionSet.remove(condition);
            getConditionBuilder().conditionSetChanged(condition);
            scoreModel.requestTickedRepaint();
          });
          jToolBar.add(jToggleButton);
        }
    }
    jToolBar.addSeparator();
    // ---
    addStandardRows(getConditionBuilder());
    // ---
    designOptions();
    registerAudioSubscriber();
  }

  @Override
  public final void designRows() {
    // block override
  }

  @Override
  public final int getJComponentWidth() {
    return (scoreModel.myScore.measures() + scoreModel.displayConfiguration.blank) * scoreModel.myScore.measure() * getTicks_unit();
  }

  protected abstract void designOptions();
}
