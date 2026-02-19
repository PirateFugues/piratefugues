// code by jph
package tpf.mid.vst;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.Sequence;

import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.seq.MidiSequence;
import ch.alpine.sonata.seq.PostponedSequence;

public enum MidiCompiler {
  ;
  public static Sequence play(Score score, int beg, int end) {
    try {
      MidiSequence midiSequence = new PostponedSequence(score, score.extract(beg, end).voices);
      return midiSequence.getSequence();
    } catch (InvalidMidiDataException e) {
      e.printStackTrace();
    }
    return null;
  }

  public static Sequence play(Score score) {
    return play(score, score.entry().orElse(0), score.ticks());
  }
}
