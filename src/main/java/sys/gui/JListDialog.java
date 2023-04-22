package sys.gui;

import java.awt.BorderLayout;
import java.awt.Dialog.ModalityType;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;

public class JListDialog<T> {
  JDialog jDialog;
  DefaultListModel<T> listModel = new DefaultListModel<>();

  public JListDialog() {
    jDialog = new JDialog(null, "", ModalityType.APPLICATION_MODAL);
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    JList<T> jList = new JList<>(listModel);
    jList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    JPanel jPanel = new JPanel(new BorderLayout());
    JScrollPane jScrollPane = new JScrollPane(jList, ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    jPanel.add("Center", jScrollPane);
    JToolBar jToolBar = ComponentFactory.getJToolBar(false);
    JButton jButton = new JButton("ok");
    jButton.addActionListener(myActionEvent -> {
      System.out.println("exit");
      jDialog.dispose();
      // ---
    });
    jToolBar.add(jButton);
    jPanel.add("South", jToolBar);
    jDialog.setContentPane(jPanel);
    // ---
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        System.out.println("closing"); // cancel
      }

      @Override
      public void windowClosed(WindowEvent e) {
        System.out.println("closed");
      }
    });
  }

  void setVisible() {
    jDialog.setVisible(true);
  }

  public static void main(String[] args) {
    JListDialog<Integer> jListDialog = new JListDialog<>();
    jListDialog.listModel.add(0, 3);
    jListDialog.listModel.add(1, 8);
    jListDialog.listModel.add(2, 20);
    jListDialog.jDialog.setBounds(100, 100, 400, 300);
    jListDialog.setVisible();
  }
}
