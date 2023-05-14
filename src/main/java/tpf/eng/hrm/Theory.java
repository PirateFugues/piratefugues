// code by jph
package tpf.eng.hrm;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import ch.alpine.tensor.ext.Integers;
import tpf.eng.Chord;
import tpf.eng.Harmony;
import tpf.eng.Natur;
import tpf.eng.Triad;
import tpf.eng.sca.KeySignature;

/** chords other than covered by Theory are:
 * 
 * 1) efa, ceb 2) cefa, cef / cgb cegb 3) cde fga gab 4) cdb efg 5) def cab 6) fab */
public class Theory implements Iterable<Chord> {
  /** when in doubt */
  public static final Theory uniform = new Theory(new UniformTheory());
  private static final Map<KeySignature, Theory> chromatic = new HashMap<>();
  static {
    for (KeySignature key : KeySignature.values())
      chromatic.put(key, new Theory(new ChromaticTheory(key)));
  }

  public static Theory getChromaticTheory(KeySignature keySignature) {
    return chromatic.get(keySignature);
  }

  // ---
  private Collection<Chord> collection = new LinkedHashSet<>();
  private Map<Triad, Chord> map = new HashMap<>();

  public Theory(AbstractTheory abstractTheory) {
    for (Harmony harmony : Harmony.values()) {
      add(abstractTheory.major(harmony.tonic()));
      add(abstractTheory.minor(harmony.tonic()));
      add(abstractTheory.diminished(harmony.tonic()));
      add(abstractTheory.majorSixth(harmony.tonic()));
    }
    for (int type : new int[] { -1, 0, 1 }) // TODO TPF these iterators should be provided by
      add(abstractTheory.diminishedSeventh(type * 7));
    for (int type : new int[] { -1, 0, 1, 2 })
      add(abstractTheory.augmented(type * 7));
    Integers.requireEquals(collection.size(), Triad.values().length);
  }

  /** @param triad
   * @return non-null */
  public Chord getChord(Triad triad) {
    Chord chord = map.get(triad);
    Objects.requireNonNull(chord);
    return chord;
  }

  private void add(Chord chord) {
    Objects.requireNonNull(chord);
    collection.add(chord);
    map.put(chord.triad, chord);
    if (collection.size() != map.size())
      throw new RuntimeException("chords are not unique");
  }

  public Collection<Chord> getMusthave(Collection<Natur> set) { // function only used once
    return collection.stream().filter(myChord -> myChord.triad.set.containsAll(set)).collect(Collectors.toList());
  }

  public Collection<Chord> getCovering(Collection<Natur> set) { // function only used once
    return collection.stream().filter(myChord -> myChord.covering.containsAll(set)).collect(Collectors.toList());
  }

  @Override
  public Iterator<Chord> iterator() {
    return collection.iterator();
  }

  public int size() {
    return collection.size();
  }
}
