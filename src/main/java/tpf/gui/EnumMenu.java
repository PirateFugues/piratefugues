// code by jph
package tpf.gui;

import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.col.Colors;
import sys.gui.StandardMenu;

public abstract class EnumMenu<Type extends Comparable<Type>> extends StandardMenu {
  private NavigableMap<Type, JMenuItem> map = new TreeMap<>();
  protected boolean hover = false;

  @Override
  protected final void design(JPopupMenu jPopupMenu) {
    for (Type type : getList()) {
      JMenuItem jMenuItem = new JMenuItem(getString(type), getImageIcon(type));
      jMenuItem.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent mouseEvent) {
          if (hover)
            action(type);
        }
      });
      jMenuItem.addActionListener(actionEvent -> action(type));
      map.put(type, jMenuItem);
      jPopupMenu.add(jMenuItem);
    }
  }

  protected abstract List<Type> getList();

  /** override if description other than verbatim myType is required
   * 
   * @param type
   * @return myType, or description of myType */
  protected String getString(Type type) {
    return type.toString();
  }

  protected abstract ImageIcon getImageIcon(Type type);

  /** method to override
   * 
   * @param myClef */
  public abstract void action(Type type);

  public final void showRight(JComponent jComponent, Rectangle rectangle, Type type) {
    JPopupMenu jPopupMenu = designShow();
    int delta = 2;
    map.get(type).setBackground(Colors.activeItem);
    for (Entry<Type, JMenuItem> entry : map.headMap(type, true).entrySet()) {
      delta += entry.getValue().getPreferredSize().height;
      if (entry.getKey().equals(type)) {
        delta -= entry.getValue().getPreferredSize().height / 2;
        // break;
      }
    }
    jPopupMenu.show(jComponent, rectangle.x + rectangle.width, rectangle.y + rectangle.height / 2 - delta);
  }
}
