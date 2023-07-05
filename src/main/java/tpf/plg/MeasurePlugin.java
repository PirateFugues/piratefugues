// code by jph
package tpf.plg;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JToolBar;

import sys.mat.IntRange;
import tpf.eng.sub.MeasureSubscriber;
import tpf.gui.ComponentFactory;
import tpf.gui.row.MeasureRow;

public class MeasurePlugin extends PlainPlugin {
  Collection<MeasureRow> vector = new ArrayList<>();
  MeasureSubscriber measureSubscriber = () -> {
    assignDefault();
    repaintPluginRows();
  };

  @Override
  public void design(JToolBar jToolBar) {
    JButton jButton = new JButton(ComponentFactory.getIcon("icon.aku.png"));
    jButton.addActionListener(actionEvent -> {
      assignDefault();
      repaintPluginRows();
    });
    jToolBar.add(jButton);
  }

  @Override
  public void designRows() {
    List<ButtonGroup> list = new ArrayList<>();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(scoreModel.myScore.voices()))
      list.add(new ButtonGroup());
    // ---
    for (int count : IntRange.positive(12)) {
      MeasureRow measureRow = new MeasureRow(scoreModel, list);
      if (count == 0)
        for (JCheckBox jCheckBox : measureRow.list)
          jCheckBox.setSelected(true);
      vector.add(measureRow);
      addAbstractRow(measureRow);
    }
    assignDefault();
    scoreModel.measureSubscribers.add(measureSubscriber);
  }

  public void assignDefault() {
    int count = 0;
    for (MeasureRow measureRow : vector) {
      measureRow.updateFromDepth(scoreModel.myScore.division.maxDepth - count / 3);
      int voice = 0;
      for (JCheckBox jCheckBox : measureRow.list) {
        if (jCheckBox.isSelected())
          measureRow.overrideMeasureSpice(voice);
        ++voice;
      }
      ++count;
    }
  }

  @Override
  public int getSeparatorWidth() {
    return scoreModel.myScore.voices() * 20;
  }
}
