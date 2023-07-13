// code by jph
package tpf.dat.can;

import java.awt.Font;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.TreeMap;

import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import ch.alpine.bridge.swing.SpinnerMenu;
import sys.gui.StandardMenu;

public abstract class CanonMenu extends StandardMenu {
  private final Map<Canon, JMenuItem> map = new HashMap<>();

  @Override
  protected void design(JPopupMenu jPopupMenu) {
    Map<String, List<JMenuItem>> mapList = new TreeMap<>();
    for (Canon canon : Canon.allValues()) {
      JMenuItem jMenuItem = new JMenuItem(canon.toString() + " (" + canon.musedataSet.size() + ")");
      jMenuItem.addActionListener(myActionEvent -> action(canon));
      map.put(canon, jMenuItem);
      String key = canon.getPrefix();
      if (!mapList.containsKey(key))
        mapList.put(key, new LinkedList<>());
      mapList.get(key).add(jMenuItem);
    }
    // ---
    Font font = new Font(Font.DIALOG, Font.ITALIC, 12);
    for (Entry<String, List<JMenuItem>> entry : mapList.entrySet()) {
      List<JMenuItem> list = entry.getValue();
      if (1 == list.size()) {
        jPopupMenu.add(list.get(0));
      } else {
        JMenu jMenu = new JMenu(entry.getKey() + "...");
        jMenu.setFont(font);
        // myJMenu.setForeground(new Color(96, 96, 96));
        list.forEach(jMenu::add);
        jPopupMenu.add(jMenu);
      }
    }
  }

  public void south(JComponent jComponent, Canon canon) {
    JPopupMenu jPopupMenu = designShow();
    if (Objects.nonNull(canon))
      SpinnerMenu.setBackgroundHighlight(map.get(canon));
    // south(myJComponent);
    jPopupMenu.show(jComponent, 0, jComponent.getSize().height);
  }

  /** method to override
   * 
   * @param myVirtualStudio */
  public abstract void action(Canon canon);
}
