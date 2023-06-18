// code by jph
package tpf.dep;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.col.Colors;
import sys.gui.StandardMenu;

class SpinnerMenu<Type> extends StandardMenu {
  final Map<Type, JMenuItem> map = new LinkedHashMap<>();
  final SpinnerLabelOld<Type> spinnerLabel;
  final boolean hover;

  SpinnerMenu(SpinnerLabelOld<Type> mySpinnerLabel, boolean hover) {
    this.spinnerLabel = mySpinnerLabel;
    this.hover = hover;
  }

  @Override
  protected void design(JPopupMenu myJPopupMenu) {
    for (Type myType : spinnerLabel.myList) {
      JMenuItem myJMenuItem = new JMenuItem(myType.toString());
      if (hover)
        myJMenuItem.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent myMouseEvent) {
            setValue(myType);
          }
        });
      myJMenuItem.addActionListener(myActionEvent -> {
        if (!myType.equals(spinnerLabel.getValue())) // invoke only when different
          setValue(myType);
      });
      map.put(myType, myJMenuItem);
      myJPopupMenu.add(myJMenuItem);
    }
  }

  private void setValue(Type myType) {
    spinnerLabel.setValueSafe(myType);
    spinnerLabel.reportToAll();
  }

  public void showRight(JLabel myJLabel) {
    JPopupMenu myJPopupMenu = designShow();
    // ---
    Type myType = spinnerLabel.getValue();
    if (myType != null) {
      int delta = 2;
      map.get(myType).setBackground(Colors.activeItem); // Colors.gold
      for (Entry<Type, JMenuItem> myEntry : map.entrySet()) {
        delta += myEntry.getValue().getPreferredSize().height;
        if (myEntry.getKey().equals(myType)) {
          delta -= myEntry.getValue().getPreferredSize().height / 2;
          break;
        }
      }
      Dimension myDimension = myJLabel.getSize();
      myJPopupMenu.show(myJLabel, myDimension.width, myDimension.height / 2 - delta);
    }
  }
}
