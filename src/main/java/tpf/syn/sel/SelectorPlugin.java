// code by jph
package tpf.syn.sel;

import javax.swing.ButtonGroup;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import tpf.plg.PlainPlugin;

public class SelectorPlugin extends PlainPlugin {
  @Override
  public int getSeparatorWidth() {
    return 0;
  }

  @Override
  public void design(JToolBar jToolBar) {
    ButtonGroup buttonGroup = new ButtonGroup();
    for (Selector selector : Selector.values()) {
      JToggleButton jToggleButton = new JToggleButton(selector.imageIcon);
      jToggleButton.setToolTipText(selector.toString().toLowerCase() + " weights");
      jToggleButton.setSelected(selector.equals(scoreModel.selectorModel.activeSelector));
      jToggleButton.addActionListener(myActionEvent -> scoreModel.selectorModel.setActive(selector));
      buttonGroup.add(jToggleButton);
      jToolBar.add(jToggleButton);
    }
  }

  @Override
  public void designRows() {
    EmotionRow emotionRow = new EmotionRow();
    scoreModel.selectorModel.selectorSubscribers.add(emotionRow.selectorSubscriber);
    addAbstractRow(emotionRow);
  }
}
