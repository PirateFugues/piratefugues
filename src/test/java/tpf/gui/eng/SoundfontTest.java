// code by jph
package tpf.gui.eng;

import java.io.File;

import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;

class SoundfontTest {
  public static void load() {
    try {
      Synthesizer synth = MidiSystem.getSynthesizer();
      synth.open();
      Soundbank sbDefault = synth.getDefaultSoundbank();
      synth.unloadAllInstruments(sbDefault);
      File file = new File("/home/datahaki/Downloads/SGM-V2.01.sf2"); // or maybe Wonderful.dls
      try {
        Soundbank sbDeluxe = MidiSystem.getSoundbank(file);
        synth.loadAllInstruments(sbDeluxe);
      } catch (Exception e) {
        e.printStackTrace();
      }
      System.out.println("done.");
    } catch (MidiUnavailableException e1) {
      e1.printStackTrace();
    }
  }
}
