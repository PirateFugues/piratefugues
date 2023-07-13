package tpf.cfg;

import java.util.Optional;
import java.util.function.Predicate;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;

import mid.MidiDevices;
import mid.put.DirectMidiPut;
import mid.put.EmptyMidiPut;
import mid.put.MidiPut;
import mid.put.MidiPutPredicate;
import tpf.dat.Composers;

public enum TpfLocal {
  INSTANCE;

  public final Composers composers = new Composers(GlobalSwitch.GLOBAL.getDataRoots());
  private MidiPut midiPut;

  private TpfLocal() {
    Predicate<Info> predicate = GlobalSwitch.GLOBAL.midiPutSelection.getPredicate();
    Optional<Info> optional = MidiDevices.getList(MidiPutPredicate.INSTANCE, 100).stream().filter(predicate).findFirst();
    if (optional.isPresent())
      try {
        MidiDevice midiDevice = MidiSystem.getMidiDevice(optional.orElseThrow());
        midiPut = DirectMidiPut.of(midiDevice);
      } catch (Exception e) {
        System.err.println("fail midi put");
        e.printStackTrace();
        midiPut = EmptyMidiPut.INSTANCE;
      }
    else
      midiPut = EmptyMidiPut.INSTANCE;
  }

  public void shutdownMidiPut() {
    try {
      midiPut.stopSequencers();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    try {
      midiPut.close();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    midiPut = EmptyMidiPut.INSTANCE;
  }

  public MidiPut getMidiPut() {
    return midiPut;
  }
}
