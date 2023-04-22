// code by jph
package mid.rmi;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.Sequence;

import mid.MidiOutput;

/** VoidMidiOutput ignores all MidiOutput */
enum EmptyMidiOutput implements MidiOutput {
  INSTANCE;
  // ---
  @Override
  public void startSequence(Sequence sequence) {
    // do nothing
  }

  @Override
  public boolean isRunning() {
    return false;
  }

  @Override
  public long getTickPosition() {
    return 0;
  }

  @Override
  public void setTempoInBPM(float myFloat) {
    // do nothing
  }

  @Override
  public void stopSequencers() {
    // do nothing
  }

  @Override
  public void send(MidiMessage midiMessage, long timestamp_us) {
    // do nothing
  }
}
