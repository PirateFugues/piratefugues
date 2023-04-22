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
      public Component getListCellRendererComponent(JList<? extends Tag> myJList, Tag myTag, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel myJLabel = new JLabel();
        // myJLabel.setText(" " + myTag.myMusedata + " " + myTag.myTitle);
        myJLabel.setText(" " + myTag);
        if (isSelected) {
          myJLabel.setBackground(myJList.getSelectionBackground());
          myJLabel.setForeground(myJList.getSelectionForeground());
          myJLabel.setOpaque(true);
        } else {
          myJLabel.setBackground(myJList.getBackground());
          myJLabel.setForeground(myJList.getForeground());
        }
        // myJLabel.setEnabled(myJList.isEnabled());
        myJLabel.setFont(myJList.getFont());
        return myJLabel;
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

  public static void main(String[] args) {
    MultiTagFilterDialog multiTagFilterDialog = new MultiTagFilterDialog();
    if (multiTagFilterDialog.showBlocking())
      System.out.println("finished with=" + multiTagFilterDialog.getSelectedTags());
  }
}
