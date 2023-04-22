// code by jph
package mid;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.Sequence;

public interface MidiOutput {
  /** @param sequence
   * @throws Exception */
  void startSequence(Sequence sequence) throws Exception;

  /** @return */
  boolean isRunning();

  /** @return */
  long getTickPosition();

  /** @param bpm */
  void setTempoInBPM(float bpm);

  /**
   * 
   */
  void stopSequencers();

  /** @param midiMessage
   * @param ticks */
  void send(MidiMessage midiMessage, long ticks);
}
