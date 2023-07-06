// code by jph
package tpf.plg.cfg;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import mid.MidiCh;
import mid.MidiInstrument;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class VoiceGrid extends PanelGrid {
  VoiceGrid(VoiceModel voiceModel) {
    super(1);
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("" + voiceModel.getIndex(), null, null, firstLabelWidth));
      {
        SpinnerLabel<MidiCh> spinnerLabel = SpinnerLabel.of(MidiCh.class);
        spinnerLabel.setValue(MidiCh.fromOrdinalSafe(voiceModel.voice.channel));
        spinnerLabel.addSpinnerListener(mc -> voiceModel.voice.channel = mc.ordinal());
        spinnerLabel.addToComponent(jPanel, "midi channel");
      }
      {
        SpinnerLabel<MidiInstrument> spinnerLabel = SpinnerLabel.of(MidiInstrument.class);
        spinnerLabel.setValue(voiceModel.voice.midiInstrument);
        spinnerLabel.addSpinnerListener(mi -> voiceModel.voice.midiInstrument = mi);
        spinnerLabel.addToComponent(jPanel, "midi instrument");
      }
    }
  }
}
