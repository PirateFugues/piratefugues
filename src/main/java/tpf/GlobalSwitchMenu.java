// code by jph
package tpf;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;

import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import sys.OperatingSystem;
import sys.gui.ComponentFactory;
import sys.gui.StandardMenu;
import tpf.utl.ext.Git;
import tpf.utl.ext.LameBatch;
import tpf.utl.ext.Lilypond;
import tpf.utl.ext.Pianoteq;

public class GlobalSwitchMenu extends StandardMenu {
  public static JButton createJButton() {
    JButton jButton = ComponentFactory.getJButton("icon.swi.png", "configuration menu");
    jButton.setBackground(Color.gray); // only relevant when opaque (?)
    jButton.addActionListener(myActionEvent -> new GlobalSwitchMenu().southEast(jButton));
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

  private GlobalSwitchMenu() {
  }

  @Override
  public void design(JPopupMenu jPopupMenu) {
    {
      JMenuItem jMenuItem = new JMenuItem("resource locator", ComponentFactory.getIcon("icon.cogs.png"));
      // Local local = Local.getInstance();
      // jMenuItem.addActionListener(myActionEvent -> new LocalizationDialog(local).showBlocking());
      // if (!local.isConsistent())
      {
        jMenuItem.setBackground(new Color(255, 224, 192));
      }
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("global switches", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.showBlocking(jPopupMenu, null, GlobalSwitch.GLOBAL, ThePirateFugues.RESOURCE_LOCATOR::trySave));
      jPopupMenu.add(jMenuItem);
    }
    if (OperatingSystem.isLinux()) {
      jPopupMenu.addSeparator();
      JMenuItem jMenuItem = new JMenuItem("external software versions", ComponentFactory.getIcon("icon.ver.png"));
      jMenuItem.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent myActionEvent) {
          displayVersions();
        }
      });
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    jPopupMenu.add(new JMenuItem("close menu", ComponentFactory.getIcon("icon.nop.gif")));
  }
}
