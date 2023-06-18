// code by jph
package tpf.gui.dat;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JComponent;
import javax.swing.JPanel;

import ch.alpine.bridge.awt.LazyMouse;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dep.SpinnerLabelOld;

public abstract class SplitTagSelector implements TagSelector {
  MusedataBox musedataBox = new MusedataBox();
  public SpinnerLabelOld<Tag> spinnerLabel = new SpinnerLabelOld<>() {
    // @Override
    // public String stringFormat(Tag tag) {
    // return tag == null ? "" : tag.title;
    // }
  };
  private JPanel jPanel = new JPanel(new GridLayout(2, 1));

  public SplitTagSelector(boolean myBoolean) {
    jPanel.setOpaque(false);
    jPanel.setPreferredSize(new Dimension(MusedataBox.width + 20, 28 * 2));
    musedataBox.jComboBox.addActionListener(myActionEvent -> rebuildSpinner());
    jPanel.add(musedataBox.jComboBox);
    new LazyMouse(myMouseEvent -> {
      if (!spinnerLabel.isOverArrows(myMouseEvent.getPoint())) {
        TagFilterDialog tagFilterDialog = new TagFilterDialog();
        tagFilterDialog.setFilterText(((Musedata) musedataBox.jComboBox.getSelectedItem()).toString());
        tagFilterDialog.setSelectedTag(getSelectedTag()); // line added recently
        if (tagFilterDialog.showBlocking()) {
          Tag tag = tagFilterDialog.getSelectedTag();
          setSelectedTag(tag);
          if (myBoolean)
            selectionPerformed(tag);
        }
      }
    }).addListenersTo(spinnerLabel.getLabelComponent());
    spinnerLabel.setMenuEnabled(false);
    jPanel.add(spinnerLabel.getLabelComponent());
  }

  void rebuildSpinner() {
    Musedata musedata = (Musedata) musedataBox.jComboBox.getSelectedItem();
    List<Tag> list = musedata.getTagStream().collect(Collectors.toList());
    spinnerLabel.setList(list);
    if (!list.isEmpty())
      spinnerLabel.setValue(list.get(0));
  }

  public JComponent getJComponent() {
    return jPanel;
  }

  public void rebuildIndex() {
    // TODO TPF !?
  }

  public void setEnabled(boolean myBoolean) {
    musedataBox.jComboBox.setEnabled(myBoolean);
    spinnerLabel.setEnabled(myBoolean);
  }

  @Override
  public Musedata getSelectedMusedata() {
    return (Musedata) musedataBox.jComboBox.getSelectedItem();
  }

  @Override
  public Tag getSelectedTag() {
    return spinnerLabel.getValue();
  }

  @Override
  public void setSelectedTag(Tag tag) {
    if (tag != null) {
      musedataBox.jComboBox.setSelectedItem(tag.musedata);
      spinnerLabel.setValueSafe(tag);
    }
  }
}
