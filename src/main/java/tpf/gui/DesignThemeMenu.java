// code by jph
package tpf.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.gui.ComponentFactory;
import sys.gui.StandardMenu;

public class DesignThemeMenu extends StandardMenu {
  final Consumer<DesignTheme> consumer;

  public DesignThemeMenu(Consumer<DesignTheme> consumer) {
    this.consumer = consumer;
  }

  @Override
  protected void design(JPopupMenu jPopupMenu) {
    for (DesignTheme designTheme : DesignThemes.values()) {
      JMenuItem jMenuItem = new JMenuItem(designTheme.toString());
      jMenuItem.addActionListener(actionEvent -> consumer.accept(designTheme));
      jMenuItem.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent mouseEvent) {
          consumer.accept(designTheme);
        }
      });
      // ---
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    JMenu jMenu = new JMenu("remove");
    jMenu.setIcon(ComponentFactory.ICON_TRASH);
    for (DesignTheme designTheme : DesignThemes.values()) {
      JMenuItem jMenuItem = new JMenuItem(designTheme.toString());
      jMenuItem.addActionListener(myActionEvent -> DesignThemes.delete(designTheme));
      jMenuItem.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent myMouseEvent) {
          consumer.accept(designTheme);
        }
      });
      jMenu.add(jMenuItem);
    }
    jPopupMenu.add(jMenu);
  }
}
