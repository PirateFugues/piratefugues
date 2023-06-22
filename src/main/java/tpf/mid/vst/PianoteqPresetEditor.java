// code by jph
package tpf.mid.vst;

import java.awt.Dimension;
import java.util.Vector;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JToolBar;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.gui.ComponentFactory;
import tpf.utl.ext.Pianoteq;

public class PianoteqPresetEditor extends DefaultPianoEditor {
  public PianoteqPresetEditor(PianoteqPreset pianoteqPreset) {
    super(pianoteqPreset, 1);
  }

  @Override
  protected void protected_insert(JPanel jPanel) {
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      jToolBar.setOpaque(false);
      jToolBar.add(ComponentFactory.getJLabel("Batch", "icon.ptq.png", "preset for batch command", 70));
      {
        JComboBox<String> jComboBox = new JComboBox<>(new Vector<>(Pianoteq.getPresets()));
        jComboBox.setMaximumRowCount(20);
        jComboBox.setPreferredSize(new Dimension(250, 28));
        try {
          jComboBox.setSelectedItem(getPianoteqPreset().preset);
        } catch (Exception exception) {
          exception.printStackTrace();
        }
        jComboBox.addActionListener(actionEvent -> getPianoteqPreset().preset = (String) jComboBox.getSelectedItem());
        jToolBar.add(jComboBox);
      }
      jToolBar.addSeparator();
      {
        jToolBar.add(ComponentFactory.getJLabel("", "icon.fqs.png", "sampling rate", 16));
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(41000, 48000);
        spinnerLabel.addSpinnerListener(myType -> getPianoteqPreset().rate = myType);
        spinnerLabel.setValue(getPianoteqPreset().rate);
        spinnerLabel.addToComponentReduced(jToolBar, new Dimension(55, 28), "sampling rate");
      }
      jPanel.add(jToolBar);
    }
    // {
    // String myToolTip = "parameters for wav to mp3 conversion";
    // JToolBar myJToolBar = ComponentFactory.getJToolBar(true);
    // myJToolBar.setOpaque(false);
    // myJToolBar.add(ComponentFactory.getJLabel("Lame", "icon.lam.png", myToolTip, 70));
    // JTextField myJTextField = new JTextField();
    // myJTextField.setToolTipText(myToolTip);
    // myJTextField.setPreferredSize(new Dimension(100, 28));
    // myJTextField.setText(getPianoteqPreset().myLame);
    // myJTextField.addFocusListener(new FocusAdapter() {
    // @Override
    // public void focusLost(FocusEvent myFocusEvent) {
    // getPianoteqPreset().myLame = myJTextField.getText();
    // }
    // });
    // myJToolBar.add(myJTextField);
    // myJPanel.add(myJToolBar);
    // }
  }

  PianoteqPreset getPianoteqPreset() {
    return (PianoteqPreset) virtualStudio;
  }
}
