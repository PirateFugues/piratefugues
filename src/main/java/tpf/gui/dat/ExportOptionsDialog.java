// code by jph
package tpf.gui.dat;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import sys.Manager;
import sys.gui.ComponentFactory;
import sys.gui.WindowAncestor;
import tpf.Local;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;
import tpf.enc.ExportParam;
import tpf.eng.mus.Score;
import tpf.gui.DecorativePanel;

public class ExportOptionsDialog {
  static final int rows = 7;
  // ---
  // ObjProp: window bounds
  final Manager manager = Local.getInstance().getUserManager(getClass());
  final JDialog jDialog;
  final ExportOptions myExportOptions;
  JPanel jPaneW = new JPanel(new GridLayout(rows, 1));
  JPanel jPanel = new JPanel(new GridLayout(rows, 1));
  JPanel jPaneE = new JPanel(new GridLayout(rows, 1));
  final JTextField jTextFieldPartition;
  final JCheckBox jCheckBoxPartial;
  final JCheckBox jCheckBoxColor;
  final JCheckBox jCheckBoxIndex;
  final JCheckBox jCheckBoxChord;
  final JCheckBox jCheckBoxLyric;
  // final SpinnerLabel<Integer> mySpinnerLabel;
  /** true if the user has acknowledged, false when dialog was cancelled by user */
  public volatile boolean accepted = false;

  /** constructor blocks until dialog is closed
   * 
   * @param exportOptions
   * @param myWindow
   * @param string */
  public ExportOptionsDialog(ExportOptions exportOptions, Set<ExportParam> set, String string) {
    this.myExportOptions = exportOptions;
    jDialog = new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/stylist.png").getImage());
    jDialog.setResizable(false);
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jDialog.setTitle(getClass().getSimpleName());
    // ---
    {
      boolean isEnabled = set.contains(ExportParam.PARTITION);
      JLabel jLabel = new JLabel(" staff partition ");
      jLabel.setEnabled(isEnabled);
      jPaneW.add(jLabel);
      jTextFieldPartition = new JTextField();
      jTextFieldPartition.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
      jTextFieldPartition.setEnabled(isEnabled);
      jTextFieldPartition.addActionListener(myActionEvent -> done());
      if (exportOptions.partition == null) {
        jLabel.setEnabled(false);
        jTextFieldPartition.setEditable(false);
        jTextFieldPartition.setEnabled(false);
      } else {
        jTextFieldPartition.setText(exportOptions.partition);
        jTextFieldPartition.setCaretPosition(exportOptions.partition.length());
      }
      jPanel.add(jTextFieldPartition);
      // ---
      JButton jButton = new JButton(ComponentFactory.getIcon("icon.mmp.gif"));
      jButton.setEnabled(isEnabled);
      jButton.setToolTipText("restore default");
      jButton.setFocusable(false);
      jButton.setPreferredSize(new Dimension(28, 28));
      // myJButton.addActionListener(myActionEvent -> myJTextFieldPartition.setText(myExportOptions.partition_default));
      jButton.addActionListener(myActionEvent -> {
        new StaffPartitionMenu(exportOptions) {
          @Override
          void setString(String myString) {
            jTextFieldPartition.setText(myString);
            jTextFieldPartition.setCaretPosition(myString.length());
          }
        }.south(jButton);
      });
      jPaneE.add(jButton);
    }
    // ---
    jCheckBoxPartial = new JCheckBox("allow partial", exportOptions.partial);
    jCheckBoxPartial.setEnabled(set.contains(ExportParam.PARTIAL));
    jCheckBoxPartial.setOpaque(false);
    addRow("icon.par.png", jCheckBoxPartial);
    // ---
    jCheckBoxColor = new JCheckBox("color materials", exportOptions.color);
    jCheckBoxColor.setEnabled(set.contains(ExportParam.COLOR));
    jCheckBoxColor.setOpaque(false);
    addRow("icon.pal.png", jCheckBoxColor);
    // ---
    jCheckBoxIndex = new JCheckBox("index materials", exportOptions.index);
    jCheckBoxIndex.setEnabled(set.contains(ExportParam.INDEX));
    jCheckBoxIndex.setOpaque(false);
    addRow("icon.cnt.gif", jCheckBoxIndex);
    // ---
    jCheckBoxChord = new JCheckBox("with chords", exportOptions.chord);
    jCheckBoxChord.setEnabled(set.contains(ExportParam.CHORD));
    jCheckBoxChord.setOpaque(false);
    addRow("icon.crd.png", jCheckBoxChord);
    // ---
    jCheckBoxLyric = new JCheckBox("with lyrics", exportOptions.lyric);
    jCheckBoxLyric.setEnabled(set.contains(ExportParam.LYRIC));
    jCheckBoxLyric.setOpaque(false);
    addRow("icon.txt.gif", jCheckBoxLyric);
    // ---
    addRow("icon.nul.png", new JLabel("\u3000"));
    // ---
    JPanel controls = new JPanel();
    controls.setOpaque(false);
    controls.setLayout(new BorderLayout());
    jPaneW.setOpaque(false);
    controls.add("West", jPaneW);
    jPanel.setOpaque(false);
    controls.add("Center", jPanel);
    jPaneE.setOpaque(false);
    controls.add("East", jPaneE);
    // ---
    JToolBar jToolBar;
    jToolBar = ComponentFactory.getJToolBar(true);
    jToolBar.setLayout(new FlowLayout(FlowLayout.CENTER, 3, 5));
    jToolBar.add(new JLabel(string));
    controls.add("North", jToolBar);
    // ---
    jToolBar = ComponentFactory.getJToolBar(true);
    jToolBar.setOpaque(false);
    jToolBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 3, 0));
    JButton myJButton = new JButton("ok", ComponentFactory.getIcon("icon.ok-.png")); // changed from "export" -> "ok"
    myJButton.addActionListener(myActionEvent -> done());
    jToolBar.add(myJButton);
    controls.add("South", jToolBar);
    // ---
    jDialog.setContentPane(DecorativePanel.create(new BorderLayout()));
    Container container = jDialog.getContentPane();
    WindowAncestor.movesBy(container);
    {
      JLabel jLabel = new JLabel(ComponentFactory.getIcon("cover/publish.jpg"));
      container.add("West", jLabel);
    }
    container.add("Center", controls);
    jDialog.setBounds( //
        manager.getInteger("Bounds.x", 400), //
        manager.getInteger("Bounds.y", 400), //
        211 + 250 + 30, 92 + rows * 28); // 92+7*28 ==260
    jDialog.setVisible(true);
  }

  private void done() {
    myExportOptions.partial = jCheckBoxPartial.isSelected();
    myExportOptions.color = jCheckBoxColor.isSelected();
    myExportOptions.index = jCheckBoxIndex.isSelected();
    myExportOptions.partition = jTextFieldPartition.getText();
    myExportOptions.chord = jCheckBoxChord.isSelected();
    myExportOptions.lyric = jCheckBoxLyric.isSelected();
    // myExportOptions.blank = mySpinnerLabel.getValue();
    accepted = true;
    Rectangle myRectangle = jDialog.getBounds();
    manager.setProperty("Bounds.x", "" + myRectangle.x);
    manager.setProperty("Bounds.y", "" + myRectangle.y);
    manager.manifest();
    jDialog.setVisible(false);
    jDialog.dispose();
  }

  private void addRow(String string, JComponent jComponent) {
    addRow(new JLabel(ComponentFactory.getIcon(string)), jComponent, new JLabel());
  }

  private void addRow(JLabel jLabel, JComponent jComponent, JComponent myEast) {
    jPaneW.add(jLabel);
    jPanel.add(jComponent);
    jPaneE.add(myEast);
  }

  public static void main(String[] args) {
    Tag myTag = Tag.findByTitle("bwv0601");
    Score myScore = ScoreIO.read(myTag);
    new ExportOptionsDialog(new ExportOptions(myScore), Encoding.MUSIC_XML.getExportParams(), "demo of dialog");
  }
}
