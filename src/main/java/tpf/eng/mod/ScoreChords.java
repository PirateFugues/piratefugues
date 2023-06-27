// code by jph
package tpf.eng.mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import ch.alpine.tensor.ext.Integers;
import eng.KeySignature;
import eng.hrm.AmbienceEmitter;
import eng.hrm.InstanceEmitter;
import eng.hrm.MusthaveEmitter;
import eng.hrm.Theory;
import eng.tri.Chord;
import eng.tri.Triad;
import tpf.eng.mus.ScoreNatur;

public class ScoreChords {
  public final Map<Chord, ChordCoverage> map = new HashMap<>();

  // ---
  public static ScoreChords ambience(Theory theory) {
    ScoreChords scoreChords = new ScoreChords();
    for (Chord chord : theory)
      scoreChords.map.put(chord, new ChordCoverage(new AmbienceEmitter(chord)));
    Integers.requireEquals(scoreChords.map.size(), Triad.values().length);
    return scoreChords;
  }

  public static ScoreChords instance(Theory theory) {
    ScoreChords scoreChords = new ScoreChords();
    for (Chord chord : theory)
      scoreChords.map.put(chord, new ChordCoverage(new InstanceEmitter(chord))); // TODO TPF this is better done with ChordLookup
    return scoreChords;
  }

  public static ScoreChords musthave(Theory theory) {
    ScoreChords scoreChords = new ScoreChords();
    for (Chord chord : theory)
      scoreChords.map.put(chord, new ChordCoverage(new MusthaveEmitter(chord)));
    return scoreChords;
  }

  public void updateCoverage(KeySignature keySignature, ScoreNatur scoreNatur, int ticks_total) {
    for (ChordCoverage chordCoverage : map.values())
      chordCoverage.updateMap(keySignature, scoreNatur, ticks_total);
  }

  public int numel() {
    int myInt = 0;
    for (ChordCoverage chordCoverage : map.values())
      myInt += chordCoverage.navigableMap.size();
    return myInt;
  }

  public boolean isCovering(int ticks, Chord chord) {
    return Objects.nonNull(map.get(chord).coveringEntry(ticks));
  }
}
