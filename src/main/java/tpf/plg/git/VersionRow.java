// code by jph
package tpf.plg.git;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.HashSet;
import java.util.Set;

import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import eng.gui.ComponentFactory;
import tpf.dat.Tag;
import tpf.eng.mod.GitTagModel;
import tpf.eng.sub.SaveSubscriber;
import tpf.gui.row.AbstractRow;

class VersionRow extends AbstractRow implements SaveSubscriber {
  final DefaultListModel<String> defaultListModel = new DefaultListModel<>();
  final JList<String> jList = new JList<>(defaultListModel);
  final Set<String> set = new HashSet<>();
  final GitTagModel gitTagModel;

  VersionRow(GitTagModel gitTagModel) throws Exception {
    this.gitTagModel = gitTagModel;
    jComponent.setLayout(new BorderLayout());
    jComponent.add("Center", jList);
    jList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
    jList.setOpaque(false);
    jList.setCellRenderer(new ListCellRenderer<String>() {
      final ImageIcon mySet1 = ComponentFactory.getIcon("icon.bbb.png");
      final ImageIcon mySet0 = ComponentFactory.ICON_NULL;

      @Override
      public Component getListCellRendererComponent(JList<? extends String> jList, String string, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel jLabel = new JLabel();
        jLabel.setText(string);
        jLabel.setIcon(set.contains(string) ? mySet1 : mySet0);
        if (isSelected) {
          jLabel.setBackground(jList.getSelectionBackground());
          jLabel.setForeground(jList.getSelectionForeground());
          jLabel.setOpaque(true);
        } else {
          jLabel.setBackground(jList.getBackground());
          jLabel.setForeground(jList.getForeground());
        }
        jLabel.setEnabled(jList.isEnabled());
        jLabel.setFont(jList.getFont());
        // myJLabel.setOpaque(true);
        // myJLabel.setOpaque(false);
        return jLabel;
      }
    });
    jList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    updateGui();
    jList.addListSelectionListener(new ListSelectionListener() {
      @Override
      public void valueChanged(ListSelectionEvent listSelectionEvent) {
        String string = jList.getSelectedValue();
        if (string != null && gitTagModel.canEditTorrents()) {
          try {
            // System.out.println(" TPF valueChanged: " + myString);
            String current = gitTagModel.git.revParse();
            // System.out.println("current == " + current);
            if (!string.equals(current)) {
              gitTagModel.gitManifest();
              // ---
              // System.out.println("checkout " + myString);
              // ---
              gitTagModel.checkout(string);
              // ScoreIO.read(myFile)
              updateGui();
            }
          } catch (Exception myException) {
            myException.printStackTrace();
          }
        }
      }
    });
    jList.addKeyListener(gitTagModel.keyListener);
    gitTagModel.saveSubscribers.add(this);
  }

  protected void updateGui() {
    defaultListModel.removeAllElements();
    set.clear();
    try {
      set.addAll(gitTagModel.git.revList());
      gitTagModel.git.myManager_execute.forEach(defaultListModel::addElement);
      String current = gitTagModel.git.revParse();
      int index = gitTagModel.git.myManager_execute.indexOf(current);
      if (0 <= index) {
        jList.ensureIndexIsVisible(index);
        jList.setSelectedIndex(index);
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    if (abstractPlugin != null && abstractPlugin.abstractFrame != null)
      abstractPlugin.abstractFrame.validateSize();
  }

  @Override
  public void save(Tag tag) {
    updateGui();
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    jList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11 + zoom));
    return gitTagModel.git.myManager_execute.size() * (16 + zoom);
    // return Math.min(Math.max(10, myTagModel.myGit.myManager.myExecute.size()), 35) * 17;
  }
}
