// code by jph
package tpf.mid.vst;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.col.Colors;
import sys.gui.ComponentFactory;
import sys.gui.StandardMenu;
import sys.mat.IntRange;

public abstract class VirtualStudioMenu extends StandardMenu {
  static ImageIcon symphIcon = ComponentFactory.getIcon("virtualstudio/thumb.symphony.png");
  static ImageIcon hauptIcon = ComponentFactory.getIcon("virtualstudio/thumb.hauptwerk.png");
  private Map<VirtualStudio, JMenuItem> map = new HashMap<>();

  @Override
  public void design(JPopupMenu jPopupMenu) {
    // ---
    final JMenu jMenuSymph = new JMenu("Orchestras");
    jMenuSymph.setIcon(symphIcon);
    // ---
    final List<JMenu> list = new ArrayList<>();
    for (int channels : new IntRange(7)) { // 0 1 ... 6
      JMenu jMenu = new JMenu("Hauptwerk (" + channels + " channel" + (1 == channels ? "" : "s") + ")");
      jMenu.setIcon(hauptIcon);
      list.add(jMenu);
    }
    for (VirtualStudio virtualStudio : VirtualStudios.values()) {
      if (virtualStudio instanceof HauptwerkOrgan) {
        HauptwerkOrgan hauptwerkOrgan = (HauptwerkOrgan) virtualStudio;
        final int channels = hauptwerkOrgan.effectiveChannels();
        JMenuItem jMenuItem = append(list.get(channels), virtualStudio);
        if (virtualStudio.isApproved())
          jMenuItem.setForeground(VirtualStudioChooser.approvedColor);
      } else //
      if (virtualStudio instanceof AbstractStudio) {
        append(jMenuSymph, virtualStudio);
      } else {
        /** pianos */
        append(jPopupMenu, virtualStudio);
      }
    }
    /** orchestras */
    if (0 < jMenuSymph.getItemCount())
      jPopupMenu.add(jMenuSymph);
    /** hauptwerk */
    list.stream().filter(jMenu -> 0 < jMenu.getItemCount()).forEach(jPopupMenu::add);
  }

  private JMenuItem append(JComponent jComponent, VirtualStudio virtualStudio) {
    JMenuItem jMenuItem = new JMenuItem(virtualStudio.toString(), virtualStudio.imageIcon);
    String remark = virtualStudio.getRemark();
    jMenuItem.setToolTipText(virtualStudio.getShortDescription() + (remark.isEmpty() ? "" : '\u3000' + remark));
    jMenuItem.addActionListener(actionEvent -> action(virtualStudio));
    map.put(virtualStudio, jMenuItem);
    jComponent.add(jMenuItem);
    return jMenuItem;
  }

  public void south(JComponent jComponent, VirtualStudio virtualStudio) {
    JPopupMenu jPopupMenu = designShow();
    if (virtualStudio != null)
      map.get(virtualStudio).setBackground(Colors.activeItem);
    // south(myJComponent);
    jPopupMenu.show(jComponent, 0, jComponent.getSize().height);
  }

  /** method to override
   * 
   * @param virtualStudio */
  public abstract void action(VirtualStudio virtualStudio);
}
