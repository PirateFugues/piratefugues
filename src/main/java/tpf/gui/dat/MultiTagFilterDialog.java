// code by jph
package tpf.gui.dat;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;

import tpf.dat.Tag;

public class MultiTagFilterDialog extends AbstractTagFilterDialog {
  boolean hasList = false;

  public MultiTagFilterDialog() {
    jTextField.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent myKeyEvent) {
        switch (myKeyEvent.getKeyCode()) {
        case 10: // enter
          hasList = 0 < defaultListModel.size();
          shutdown();
          break;
        case 27: // esc
          shutdown();
          break;
        default:
          break;
        }
      }

      @Override
      public void keyReleased(KeyEvent myKeyEvent) {
        updateGui();
      }
    });
    // myJTextField.setOpaque(false);
    jList.setCellRenderer(new ListCellRenderer<Tag>() {
      @Override
      public Component getListCellRendererComponent(JList<? extends Tag> jList, Tag tag, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel jLabel = new JLabel();
        jLabel.setText(" " + tag);
        if (isSelected) {
          jLabel.setBackground(jList.getSelectionBackground());
          jLabel.setForeground(jList.getSelectionForeground());
          jLabel.setOpaque(true);
        } else {
          jLabel.setBackground(jList.getBackground());
          jLabel.setForeground(jList.getForeground());
        }
        // myJLabel.setEnabled(myJList.isEnabled());
        jLabel.setFont(jList.getFont());
        return jLabel;
      }
    });
    jList.setEnabled(false);
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent myWindowEvent) {
        // invoked when the user attempts to close the window from the window's system menu.
        shutdown();
      }
    });
  }

  public List<Tag> getSelectedTags() {
    List<Tag> list = new ArrayList<>();
    Enumeration<Tag> enumeration = defaultListModel.elements();
    while (enumeration.hasMoreElements())
      list.add(enumeration.nextElement());
    return list;
  }

  @Override
  protected boolean isActionable() {
    return hasList;
  }

  @Override
  protected void protected_updateGui() {
    jLabel.setText("elements selected: " + defaultListModel.getSize());
  }
}
