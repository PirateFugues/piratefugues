// code by jph
package tpf.eng.sca;

import java.util.Collection;
import java.util.IntSummaryStatistics;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.ext.Integers;
import eng.KeySignature;
import eng.Natur;
import eng.Note;
import eng.QuintenZirkel;
import eng.Tone;
import tpf.dep.Score;

public class Transpose {
  /** potentially unsafe since tones are not checked
   * 
   * @param keySignature
   * @return */
  public static Transpose keySignature0(KeySignature keySignature) {
    return new Transpose(-keySignature.tonic(), -keySignature.type());
  }

  /** @param pitch_delta is the shift
   * @param index_now typically corresponds to KeySignature.type, but theoretical values <-7 or >7 are also allowed
   * @param collection typically ScoreOps.getTones(myScore)
   * @return */
  public static List<Transpose> getValid(final int pitch_delta, final int index_now, Collection<Tone> collection) {
//    IntSummaryStatistics intSummaryStatistics = collection.stream().collect(Collectors.summarizingInt(QuintenZirkel::ordinalOf));
//    List<Transpose> list = new LinkedList<>();
//    for (int index_delta = -15; index_delta <= 19; ++index_delta)
//      if (-7 <= index_now + index_delta && index_now + index_delta <= 7 && //
//          Natur.mod12(index_delta * 7 - pitch_delta) == 0) {
//        int min = intSummaryStatistics.getMin() + index_delta;
//        int max = intSummaryStatistics.getMax() + index_delta;
//        if (-15 <= min && max <= 19)
//          list.add(new Transpose(pitch_delta, index_delta)); // -15 and 19 are magic const derived from Quintenzirkel
//      }
//    return list;
    return List.of();
  }

  // ---
  final int pitch_delta;
  final int index_delta;

  Transpose(int pitch_delta, int index_delta) {
    this.pitch_delta = pitch_delta;
    this.index_delta = index_delta;
    // ---
    Integers.requireEquals(0, Natur.mod12(index_delta * 7 - pitch_delta));
  }

  Tone apply(Tone tone) {
//    Tone next = QuintenZirkel.byOrdinal(QuintenZirkel.ordinalOf(tone) + index_delta);
//    int delta = Scalars.intValueExact(RationalScalar.of(pitch_delta - (next.pitch() - tone.pitch()), 12));
//    return next.transposeByOctaves(delta);
    return tone;
  }

  void noteInstance(Note note) {
    note.setTone(apply(note.tone()));
  }

  public KeySignature keySignature(KeySignature keySignature) {
    return KeySignature.fromType(keySignature.type() + index_delta);
  }

  public void scoreInstance(Score score) {
    score.keySignature = keySignature(score.keySignature);
    score.allNotes().forEach(this::noteInstance);
    score.triad.entrySet().stream() //
        .forEach(entry -> score.triad.put(entry.getKey(), entry.getValue().transposed(pitch_delta)));
  }

  public String getDescription(KeySignature keySignature) {
    return keySignature.toStringUnicode() + " \u2192 " + keySignature(keySignature).toStringUnicode();
  }
}
