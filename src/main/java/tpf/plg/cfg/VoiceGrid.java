// code by jph
package tpf.plg.cfg;

import javax.swing.JButton;
import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.midkit.MidiInstrument;
import ch.alpine.midkit.gui.InstrumentMenu;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class VoiceGrid extends PanelGrid {
  VoiceGrid(VoiceModel voiceModel) {
    super(1);
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("" + voiceModel.getIndex(), null, null, firstLabelWidth));
      SpinnerLabel<MidiInstrument> spinnerLabel = SpinnerLabel.of(MidiInstrument.class);
      {
        spinnerLabel.setValue(voiceModel.voice.midiInstrument);
        spinnerLabel.addSpinnerListener(mi -> voiceModel.voice.midiInstrument = mi);
        spinnerLabel.addToComponent(jPanel, "midi instrument");
      }
      JButton jButton = ComponentFactory.createJButton("icon.bea.png");
      jButton.addActionListener(actionEvent -> {
        new InstrumentMenu() {
          @Override
          public void spun(MidiInstrument midiInstrument) {
            spinnerLabel.setValue(voiceModel.voice.midiInstrument = midiInstrument);
          }
        }.south(jButton);
      });
      jPanel.add(jButton);
    }
  }
}
