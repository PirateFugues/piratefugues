// code by jph
package tpf.mid.seq;

import javax.sound.midi.Sequence;

import mid.put.rmi.RuntimeMidiPut;
import tpf.dep.Score;

public enum MidiCompiler {
  ;
  public static void playMidiSequence(MidiSequence midiSequence) {
    try {
      Sequence sequence = MidiSequence.createFrom(midiSequence);
      RuntimeMidiPut.INSTANCE.getMidiPut().startSequence(sequence);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  public static void play(Score score) {
    play(score, score.entry().orElse(0), score.ticks());
  }

  public static void play(Score score, int beg, int end) {
    playMidiSequence(getMidiSequence(score, beg, end));
  }

  private static MidiSequence getMidiSequence(Score score, int beg, int end) {
    return new PostponedSequence(score, score.extract(beg, end).voices);
  }
}
