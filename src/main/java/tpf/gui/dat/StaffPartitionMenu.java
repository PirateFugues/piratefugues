// code by jph
package tpf.gui.dat;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import eng.enc.api.ExportOptions;
import eng.gui.ComponentFactory;
import sys.gui.StandardMenu;

abstract class StaffPartitionMenu extends StandardMenu {
  final ExportOptions myExportOptions;

  StaffPartitionMenu(ExportOptions exportOptions) {
    this.myExportOptions = exportOptions;
  }

  @Override
  protected void design(JPopupMenu jPopupMenu) {
    {
      JMenuItem jMenuItem = new JMenuItem("clefs determine staffs");
      jMenuItem.setIcon(ComponentFactory.getIcon("icon.bn6.png"));
      jMenuItem.addActionListener(myActionEvent -> setString(myExportOptions.partition_clefs));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("channels determine staffs");
      jMenuItem.setIcon(ComponentFactory.getIcon("icon.mdq.png")); // icon.mdp.png
      jMenuItem.addActionListener(myActionEvent -> setString(myExportOptions.partition_channels));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("clefs & channels determine staffs");
      jMenuItem.setIcon(ComponentFactory.getIcon("icon.sce.gif"));
      jMenuItem.addActionListener(myActionEvent -> setString(myExportOptions.partition_default));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("all voices into separate staffs");
      jMenuItem.setIcon(ComponentFactory.getIcon("icon.cnt.gif"));
      jMenuItem.addActionListener(myActionEvent -> setString(myExportOptions.partition_separate));
      jPopupMenu.add(jMenuItem);
    }
  }

  abstract void setString(String string);
}
