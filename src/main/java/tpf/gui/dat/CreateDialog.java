// code by jph
package tpf.gui.dat;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.gui.ComponentFactory;
import sys.DesktopHelper;
import sys.gui.WindowAncestor;
import tpf.Manager;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.gui.DecorativePanel;

public class CreateDialog {
  public static final int rows = 3;
  public static final ImageIcon myImageIcon = ComponentFactory.getIcon("icon32/create.png"); // icon.native.png
  public static final ImageIcon iconCreate = ComponentFactory.getIcon("icon.lid.gif");
  public static final ImageIcon iconOpen = ComponentFactory.getIcon("icon.xag.gif");
  // ---
  // ObjProp: several fields + window bounds
  final Manager manager = LocalStatic.getUserManager(getClass());
  final JDialog jDialog;
  MusedataBox musedataBox = new MusedataBox();
  public final JTextField jTextField = new JTextField();
  public final SpinnerLabel<Integer> spinnerVoices = SpinnerLabel.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
  private boolean openOption = true;
  JButton jButton;
  JLabel jLabel = new JLabel(ComponentFactory.getIcon("icon.cau.gif"));
  private boolean buttonPressed = false;

  private Musedata getMusedataSelected() {
    return (Musedata) musedataBox.jComboBox.getSelectedItem();
  }

  /** @param string is title of window */
  public CreateDialog(String string) {
    jDialog = new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL);
    jDialog.setIconImage(myImageIcon.getImage());
    jDialog.setResizable(false);
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jDialog.setTitle(string);
    jDialog.setContentPane(DecorativePanel.create(new BorderLayout()));
    Container container = jDialog.getContentPane();
    container.add("North", new JLabel(ComponentFactory.getIcon("cover/create.jpg")));
    // ---
    ActionListener actionListener = actionEvent -> {
      buttonPressed = true;
      manager.setProperty("Musedata", getMusedataSelected().toString());
      manager.setProperty("Title", jTextField.getText());
      manager.setProperty("Voices", "" + spinnerVoices.getValue());
      Rectangle myRectangle = jDialog.getBounds();
      manager.setProperty("Bounds.x", "" + myRectangle.x);
      manager.setProperty("Bounds.y", "" + myRectangle.y);
      manager.manifest();
      jDialog.setVisible(false);
      jDialog.dispose();
    };
    {
      JPanel control = new JPanel(new BorderLayout());
      control.setOpaque(false);
      JPanel jPanef = new JPanel(new GridLayout(rows, 1, 0, 1));
      jPanef.setOpaque(false);
      JPanel jPanel = new JPanel(new GridLayout(rows, 1, 0, 1));
      jPanel.setOpaque(false);
      // ---
      {
        jPanef.add(new JLabel(" directory "));
        // ComponentFactory.getIcon("icon.fld.gif"),
        // SwingConstants.CENTER)
        Musedata musedata = Musedata.of(manager.getString("Musedata", ""));
        if (musedata != null)
          musedataBox.jComboBox.setSelectedItem(musedata);
        musedataBox.jComboBox.addActionListener(myActionEvent -> updateGui());
        JPanel jPaneS = new JPanel(new BorderLayout());
        jPaneS.add("Center", musedataBox.jComboBox);
        {
          JButton jButton = new JButton(ComponentFactory.getIcon("icon.fld.gif"));
          jButton.setPreferredSize(new Dimension(28, 28));
          jButton.addActionListener(myActionEvent -> DesktopHelper.open(getMusedataSelected().directory));
          jPaneS.add("East", jButton);
        }
        jPanel.add(jPaneS);
      }
      // ---
      {
        jPanef.add(new JLabel(" tag name "));
        jTextField.setText(manager.getString("Title", ""));
        jTextField.addKeyListener(new KeyAdapter() {
          @Override
          public void keyReleased(KeyEvent myKeyEvent) {
            updateGui();
          }
        });
        jTextField.addActionListener(actionListener);
        jPanel.add(jTextField);
      }
      // ---
      {
        jPanef.add(new JLabel(" voices "));
        // spinnerVoices.setList(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13)); // setStream(IntStream.rangeClosed(1, 13).boxed());
        // spinnerVoices.setValueSafe(manager.getInteger("Voices", 3));
        spinnerVoices.setValue(3);
        JToolBar myJToolBar = ComponentFactory.createJToolBar();
        myJToolBar.setOpaque(false);
        spinnerVoices.addToComponent(myJToolBar, new Dimension(25, 28), "number of voices");
        jPanel.add(myJToolBar);
      }
      // ---
      control.add("Center", jPanel);
      control.add("West", jPanef);
      container.add("Center", control);
    }
    {
      JPanel jPanel = new JPanel(new GridLayout(2, 1));
      jPanel.setOpaque(false);
      {
        JToolBar jToolBar = ComponentFactory.createJToolBar();
        WindowAncestor.movesBy(jToolBar);
        jToolBar.setOpaque(false);
        jLabel.setEnabled(false);
        jLabel.setHorizontalAlignment(SwingConstants.LEFT);
        jToolBar.add(jLabel);
        // ---
        jPanel.add(jToolBar);
      }
      {
        JToolBar jToolBar = ComponentFactory.createJToolBar();
        WindowAncestor.movesBy(jToolBar);
        jToolBar.setOpaque(false);
        jToolBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 3, 0));
        jButton = new JButton("create", ComponentFactory.getIcon("icon.ok-.png"));
        jButton.setHorizontalAlignment(SwingConstants.LEFT);
        jButton.setPreferredSize(new Dimension(80, 28));
        jButton.addActionListener(actionListener);
        jToolBar.add(jButton);
        // ---
        jPanel.add(jToolBar);
      }
      container.add("South", jPanel);
    }
    // ---
    // myJDialog.setLocationRelativeTo(null);
    jDialog.setBounds( //
        manager.getInteger("Bounds.x", 400), //
        manager.getInteger("Bounds.y", 400), //
        320, 240 + rows * 30 + 30 + 30 + 36);
    updateGui();
    jTextField.requestFocus();
  }

  public void setMusedata(Musedata musedata, boolean myBoolean) {
    musedataBox.jComboBox.setSelectedItem(musedata);
    musedataBox.jComboBox.setEnabled(myBoolean);
  }

  public void setTitle(String string, boolean myBoolean) {
    jTextField.setText(string);
    jTextField.setSelectionStart(0);
    jTextField.setSelectionEnd(string.length());
    jTextField.setEnabled(myBoolean);
    updateGui();
  }

  private boolean voicesEnabled = true;

  public void setVoices(int voices, boolean myBoolean) {
    spinnerVoices.setValue(voices);
    spinnerVoices.setEnabled(myBoolean);
    voicesEnabled = myBoolean;
  }

  public void setOpenOption(boolean openOption) {
    this.openOption = openOption;
  }

  private CreateInfo getCreateInfo() {
    return new CreateInfo(getMusedataSelected(), jTextField.getText(), spinnerVoices.getValue());
  }

  private void updateGui() {
    CreateInfo createInfo = getCreateInfo();
    jButton.setEnabled(createInfo.isValid());
    boolean exists = createInfo.exists();
    spinnerVoices.setEnabled(voicesEnabled && !exists);
    jButton.setEnabled(!exists || openOption);
    jButton.setText(exists ? "open" : "create");
    jButton.setIcon(exists ? iconOpen : iconCreate);
    if (exists)
      jLabel.setVisible(false);
    else {
      Tag myTag = createInfo.findByTitle();
      jLabel.setVisible(myTag != null);
      jLabel.setText(myTag != null ? "title matches " + myTag.toString() : null);
    }
    Tag myTag = createInfo.getTag();
    jButton.setToolTipText(exists ? "resource " + myTag.file.toString() + " exists" : createInfo.toString());
  }

  /** @return true, unless dialog was [x]-closed */
  public boolean showBlocking() {
    jDialog.setVisible(true); // blocking
    return buttonPressed;
  }

  /** typically called after user made the selection and clicked the action button
   * 
   * @return Tag that points to selected resource */
  public Tag touchEmpty() {
    return getCreateInfo().createIfNotExists();
  }

  /** typically called after user made the selection and clicked the action button
   * 
   * @return Tag that points to selected resource */
  public Tag touchScore(Score score) {
    return getCreateInfo().createIfNotExists(score);
  }
}
