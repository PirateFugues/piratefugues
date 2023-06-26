// code by jph
package tpf.eng.hrm;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import eng.Chord;
import eng.KeySignature;
import eng.Natur;
import eng.Triad;

/** universal compromise among chord theories */
class UniformTheory implements AbstractTheory {
  // input: 0 -> C major
  // musthave=[c, e, g], optional=[c, d, e, f, g], prohibit=[cd, de, fg, ga, a, ab, b]
  @Override
  public Chord major(int pitch) {
    Set<Natur> mySet = new HashSet<>(KeySignature.fromTonic(pitch).diatonicScale().map().keySet());
    mySet.remove(Natur.fromPitch(pitch + 9)); // C major vs. a minor
    mySet.remove(Natur.fromPitch(pitch + 11)); // C major vs. G7
    return new Chord(Triad.major(pitch), mySet);
  }

  // input: 9 -> a minor
  // musthave=[c, e, a], optional=[c, d, e, a, b], prohibit=[cd, de, f, fg, g, ga, ab]
  @Override
  public Chord minor(int pitch) {
    Triad triad = Triad.minor(pitch);
    pitch += 3;
    Set<Natur> mySet = new HashSet<>(KeySignature.fromTonic(pitch).diatonicScale().map().keySet());
    mySet.remove(Natur.fromPitch(pitch + 5)); // ???
    mySet.remove(Natur.fromPitch(pitch + 7)); // C maj vs. a min
    return new Chord(triad, mySet);
  }

  @Override
  public Chord augmented(int pitch) {
    return new Chord(Triad.augmented(pitch));
  }

  // input: 11 -> Bo = "G7"
  @Override
  public Chord diminished(int pitch) {
    Triad triad = Triad.diminished(pitch);
    pitch += 1;
    Set<Natur> mySet = new HashSet<>(KeySignature.fromTonic(pitch).diatonicScale().map().keySet());
    // removing c does more harm than good
    mySet.remove(Natur.fromPitch(pitch + 9)); // very good results
    return new Chord(triad, mySet);
  }

  // input: 0 -> C major
  // musthave=[c, g, a], optional=[c, e, g, a]
  // F6 = d+sept
  @Override
  public Chord majorSixth(int pitch) {
    return new Chord(Triad.majorSixth(pitch), //
        Stream.of(pitch + 0, pitch + 4, pitch + 7, pitch + 9).map(Natur::fromPitch).toList()); // C major vs. a minor, try allow pitch + 3
  }

  // minor sixth would have too much in common with major sixth
  // public static Chord minorSixth(int pitch) {
  // return Chord.createFrom(new Integer[] { pitch + 0, pitch + 7, pitch + 9 }, //
  // Natur.fromPitch(new Integer[] { pitch + 0, pitch + 3, pitch + 7, pitch + 9 })); // C major vs. a minor, try allow pitch + 3
  // }
  // input: 2 -> [d, f, ga, b]
  // musthave=[d, f, ga, b], optional=[d, f, ga, b], prohibit=[c, cd, de, e, fg, g, a, ab]
  @Override
  public Chord diminishedSeventh(int pitch) {
    return new Chord(Triad.diminishedSeventh(pitch));
  }
}
