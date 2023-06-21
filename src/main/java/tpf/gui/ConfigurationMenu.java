// code by jph
package tpf.gui;

import java.awt.Color;

import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;

import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import sys.gui.ComponentFactory;
import sys.gui.StandardMenu;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.Local;
import tpf.cfg.LocalStatic;
import tpf.utl.ext.Git;
import tpf.utl.ext.LameBatch;
import tpf.utl.ext.Lilypond;
import tpf.utl.ext.Pianoteq;

public class ConfigurationMenu extends StandardMenu {
  public static JButton createJButton() {
    JButton jButton = ComponentFactory.getJButton("icon.swi.png", "configuration menu");
    jButton.setBackground(Color.gray); // only relevant when opaque (?)
    jButton.addActionListener(myActionEvent -> new ConfigurationMenu().southEast(jButton));
    return jButton;
  }

  public static void displayVersions() {
    StringBuilder stringBuilder = new StringBuilder();
    // ---
    stringBuilder.append(Git.version().trim() + '\n');
    stringBuilder.append(Lilypond.version() + '\n');
    stringBuilder.append(Pianoteq.version() + '\n');
    stringBuilder.append(new LameBatch().version() + '\n');
    // ---
    JOptionPane.showMessageDialog(null, //
        stringBuilder, //
        "External software", JOptionPane.INFORMATION_MESSAGE);
  }

  private ConfigurationMenu() {
  }

  @Override
  public void design(JPopupMenu jPopupMenu) {
    {
      JMenuItem jMenuItem = new JMenuItem("resource locator", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, Local.GLOBAL, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("global switches", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, GlobalSwitch.GLOBAL, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    jPopupMenu.add(new JMenuItem("close menu", ComponentFactory.getIcon("icon.nop.gif")));
  }
}
