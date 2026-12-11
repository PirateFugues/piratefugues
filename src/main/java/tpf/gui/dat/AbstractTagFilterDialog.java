// code by jph
package tpf.gui.dat;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.DefaultListModel;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import sys.dat.Manager;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.gui.ComponentFactory;
import tpf.gui.DecorativePanel;
import tpf.gui.win.WindowBoundsOld;

/** base class for {@link TagFilterDialog} and {@link MultiTagFilterDialog} */
abstract class AbstractTagFilterDialog {
  public static final String default_title = "type part of tagname";
  private static final int LIMIT = 300;
  // ---
  final Manager manager = LocalStatic.INSTANCE.getUserManager(getClass());
  JDialog jDialog;
  JPanel container = DecorativePanel.create(new BorderLayout());
  final JPanel jPanel = new JPanel(new BorderLayout());
  JTextField jTextField = new JTextField();
  DefaultListModel<Tag> defaultListModel = new DefaultListModel<>();
  JList<Tag> jList = new JList<>(defaultListModel);
  JLabel jLabelHidden = new JLabel("", SwingConstants.CENTER);
  JLabel jLabel = new JLabel();

  protected AbstractTagFilterDialog() {
    jDialog = new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL);
    jDialog.setTitle(default_title);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/tagfinder.png").getImage());
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jDialog.setContentPane(container);
    // ---
    jPanel.setOpaque(false);
    // ---
    jTextField.setPreferredSize(new Dimension(100, 28));
    jPanel.add("North", jTextField);
    // ---
    {
      jDialog.setContentPane(container);
      JLabel jLabel = new JLabel(ComponentFactory.getIcon("cover/library.jpg"));
      container.add("East", jLabel);
    }
    jList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    jList.setOpaque(false);
    jList.addKeyListener(new KeyAdapter() {
      @Override
      public void keyReleased(KeyEvent keyEvent) {
        switch (keyEvent.getKeyCode()) {
        case KeyEvent.VK_ENTER:
          shutdown();
          break;
        case KeyEvent.VK_ESCAPE:
          jList.clearSelection(); // setSelectedIndices(new int[] {});
          jTextField.requestFocusInWindow();
          break;
        }
      }
    });
    JScrollPane jScrollPane = new JScrollPane(jList, //
        ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    jScrollPane.setOpaque(false);
    jScrollPane.getViewport().setOpaque(false);
    // myJScrollPane.setBorder(null);
    jPanel.add("Center", jScrollPane);
    jPanel.add("South", jLabelHidden);
    container.add("Center", jPanel);
    {
      jLabel.setPreferredSize(new Dimension(400, 28));
      // myJLabel.setBackground(Color.white);
      // myJLabel.setOpaque(false);
      container.add("South", jLabel);
    }
    WindowBoundsOld.persistent(jDialog, LocalStatic.INSTANCE.resourceLocator.sub(getClass().getSimpleName()).properties(WindowBoundsOld.class));
  }

  public final String getFilterText() {
    return jTextField.getText();
  }

  public final void setFilterText(String string) {
    jTextField.setText(string);
    jTextField.setSelectionStart(0);
    jTextField.setSelectionEnd(string.length());
    updateGui();
  }

  protected final void updateGui() {
    String string = jTextField.getText().toLowerCase();
    if (!string.isEmpty()) {
      defaultListModel.removeAllElements();
      Musedata.toTagStream(Musedatas.allValues()) //
          .filter(tag -> 0 <= tag.toString().toLowerCase().indexOf(string)) //
          .limit(LIMIT) //
          .forEach(defaultListModel::addElement);
      int count = defaultListModel.getSize();
      jLabelHidden.setText(count < LIMIT ? "" : "... some matches not listed ...");
      protected_updateGui();
    }
  }

  protected void protected_updateGui() {
    // empty by default
  }

  public final boolean showBlocking() {
    jDialog.setVisible(true);
    return isActionable();
  }

  protected abstract boolean isActionable();

  protected final void shutdown() {
    Rectangle rectangle = jDialog.getBounds();
    manager.setProperty("Bounds.x", rectangle.x);
    manager.setProperty("Bounds.y", rectangle.y);
    manager.manifest();
    jDialog.setVisible(false);
    jDialog.dispose();
  }
}
