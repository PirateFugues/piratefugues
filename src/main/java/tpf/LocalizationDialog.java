// code by jph
package tpf;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.ScreenRectangle;
import sys.Manager;
import sys.gui.ActionLabel;
import sys.gui.ComponentFactory;
import sys.gui.FileField;
import sys.gui.WindowAncestor;
import tpf.gui.DecorativePanel;

public class LocalizationDialog {
  static final int content_height = 500;
  static final int line_height = 24;
  // ---
  final Local local;
  Manager manager = new Manager(getClass());
  JDialog jDialog;
  Map<LocalItem, FileField> map = new EnumMap<>(LocalItem.class);

  public LocalizationDialog(Local local) {
    this.local = local;
    jDialog = new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/cogs.png").getImage());
    jDialog.setResizable(false);
    jDialog.setTitle("Configuration " + Local.properties);
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    JPanel container = DecorativePanel.create(new BorderLayout());
    jDialog.setContentPane(container);
    WindowAncestor.movesBy(container);
    final int rows = LocalItem.configurable.size() + 1;
    {
      int text_height = content_height / rows - line_height;
      JPanel jPanelGrid = new JPanel(new GridLayout(rows, 1, 0, 0));
      jPanelGrid.setOpaque(false);
      for (LocalItem localItem : LocalItem.configurable) {
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.setOpaque(false);
        {
          String myIconString = localItem.getIconString();
          JLabel jLabel = new JLabel(localItem.toString(), localItem.getImageIcon(), SwingConstants.LEFT);
          String myWeblink = localItem.getWeblink();
          if (!myWeblink.isEmpty()) {
            ActionLabel actionLabel = new ActionLabel(myIconString, myIconString, myWeblink, myWeblink);
            jLabel = actionLabel.jLabel;
          }
          jLabel.setText(localItem.toString());
          jLabel.setHorizontalAlignment(SwingConstants.LEFT);
          jLabel.setPreferredSize(new Dimension(100, line_height));
          jPanel.add("West", jLabel);
        }
        {
          FileField fileField = new FileField(localItem.getFileFilter());
          fileField.jTextField.setToolTipText(localItem.getToolTipText());
          fileField.setFile(local.getFile(localItem));
          map.put(localItem, fileField);
          jPanel.add("Center", fileField.jTextField);
        }
        {
          JTextArea jTextArea = new JTextArea(localItem.getDescription());
          jTextArea.setEditable(false);
          // myJTextArea.setFocusable(false);
          jTextArea.setWrapStyleWord(true);
          jTextArea.setLineWrap(true);
          jTextArea.setOpaque(false);
          jTextArea.setPreferredSize(new Dimension(400, text_height));
          jPanel.add("South", jTextArea);
        }
        // ---
        jPanelGrid.add(jPanel);
      }
      {
        JPanel jToolBar = new JPanel();
        jToolBar.setOpaque(false);
        jToolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 50, 0));
        {
          JButton jButton = ComponentFactory.getJButton("icon.fsv.png", "update and save valid entries to disk");
          jButton.setPreferredSize(new Dimension(90, 28));
          jButton.setMargin(new Insets(0, 0, 0, 0));
          jButton.setText("Save");
          jButton.setFocusable(false);
          jButton.addActionListener(myActionEvent -> manifest());
          jToolBar.add(jButton);
        }
        jPanelGrid.add(jToolBar);
      }
      container.add("Center", jPanelGrid);
    }
    {
      container.add("West", new JLabel(ComponentFactory.getIcon("cover/pillar_west.gif")));
      container.add("East", new JLabel(ComponentFactory.getIcon("cover/pillar_east.gif")));
    }
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent myWindowEvent) {
        shutdown();
      }
    });
    Rectangle myRectangle = new Rectangle( //
        manager.getInteger("Bounds.x", 300), //
        manager.getInteger("Bounds.y", 300), //
        960, content_height + 26);
    jDialog.setBounds(new ScreenRectangle().allVisible(myRectangle));
  }

  private void manifest() {
    for (LocalItem localItem : LocalItem.configurable) {
      FileField fileField = map.get(localItem);
      if (fileField.isValid()) {
        String string = fileField.getManagerString();
        local.setItem(localItem, string);
      }
    }
    local.manifest();
    shutdown();
  }

  private void shutdown() {
    Rectangle rectangle = jDialog.getBounds();
    manager.setProperty("Bounds.x", rectangle.x);
    manager.setProperty("Bounds.y", rectangle.y);
    manager.manifest();
    jDialog.setVisible(false);
    jDialog.dispose();
  }

  public void showBlocking() {
    jDialog.setVisible(true);
  }
}
