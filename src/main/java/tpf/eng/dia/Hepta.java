// code by jph
package tpf.eng.dia;

import java.io.Serializable;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import sys.GlobalAssert;
import sys.mat.IntRange;
import tpf.eng.Diatone;
import tpf.eng.Natur;
import tpf.eng.Tone;
import tpf.eng.sca.QuintenZirkel;

/** prototype for a diatonic scale
 * each of the 7 white keys {c, d, e, f, g, a, b} is assigned an accidental
 * 
 * instances are created only once, i.e. immutable; subsequent requests are passed by reference.
 * 
 * there is a theoretical maximum of about
 * 5 ^ 7 = 78125
 * but during a typical runtime not more than 1000 different instances are requested. */
public final class Hepta implements Serializable {
  /** 14 is also possible */
  private static final IntRange type_range = new IntRange(-12, 12).getMaxInclusive();
  private static final Map<HeptaVector, Hepta> MAP = new HashMap<>();

  public static Hepta fromType(int type) {
    GlobalAssert.of(type_range.contains(type));
    return from(new HeptaVector(type));
  }

  public static Hepta from(Collection<Tone> collection) {
    return from(new HeptaVector(collection));
  }

  /** inverse function of toString()
   * 
   * @param string
   * @return */
  public static Hepta from(String string) {
    try {
      HeptaVector heptaVector = HeptaVector.fromString(string);
      return from(heptaVector);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    return null;
  }

  private static Hepta from(HeptaVector heptaVector) {
    Objects.requireNonNull(heptaVector);
    if (!MAP.containsKey(heptaVector)) {
      Hepta hepta = new Hepta(heptaVector);
      MAP.put(heptaVector, hepta);
    }
    return MAP.get(heptaVector);
  }

  // ---
  private final HeptaVector heptaVector;
  private final List<Integer> typeCandidate = new LinkedList<>();

  private Hepta(HeptaVector heptaVector) {
    this.heptaVector = heptaVector;
    // ---
    int cmp = 256; // 4 * 7 = 28 should be enough
    for (int type : type_range) {
      int dst = new HeptaVector(type).distance(heptaVector);
      if (dst < cmp) {
        typeCandidate.clear();
        cmp = dst;
      }
      if (dst == cmp)
        typeCandidate.add(type);
    }
  }

  /** @param diatone encodes ivory
   * @param alter absolute alteration, value from -2, -1, 0, 1, 2
   * @return */
  public Hepta withModified(Diatone diatone, int alter) {
    return Hepta.from(heptaVector.withModified(diatone, alter));
  }

  /** @return true if Hepta is close to any unique standard scale */
  public boolean isTypeCandidateUnique() {
    return typeCandidate.size() == 1;
  }

  /** @param typeref
   * @return type of standard scale that is close, if ambiguous, return closest type candidate to typeref */
  public int getType(final int typeref) {
    int type = 0;
    int min = 100; // difference can be at most ~24
    Iterator<Integer> myIterator = typeCandidate.iterator();
    while (myIterator.hasNext()) {
      int tmp = myIterator.next();
      int cmp = Math.abs(tmp - typeref);
      if (cmp <= min) {
        type = tmp;
        min = cmp;
      }
    }
    return type;
  }

  /** @return not necessarily a map of size 7, if a certain natur is occupied twice (!) */
  public Map<Natur, Tone> getNaturMap() {
    Map<Natur, Tone> myMap = new EnumMap<>(Natur.class);
    for (Tone myTone : heptaVector.getTones())
      myMap.put(Natur.fromPitch(myTone.pitch), myTone);
    return myMap;
  }

  public Hepta diatonicTranspose(int delta) {
    return from(heptaVector.getTones().stream() //
        .map(myTone -> QuintenZirkel.byOrdinal(QuintenZirkel.ordinalOf(myTone) + delta)) //
        .collect(Collectors.toSet()));
  }

  public boolean containsTone(Tone tone) {
    return heptaVector.containsTone(tone);
  }

  public boolean containsPitch(int pitch) {
    return heptaVector.containsPitch(pitch);
  }

  public Set<Natur> getNaturSet() {
    return heptaVector.getNaturSet();
  }

  public Tone getTone(int ivory) {
    return heptaVector.getTone(ivory);
  }

  /** Example:
   * Hepta.fromType(0).withModified(Diatone.e, -1)
   * 
   * @return true if intervals are only 1 or 2 semi-tones apart */
  public boolean isTraditional() {
    List<Tone> myList = heptaVector.getTones();
    Tone myPrev = myList.get(6).transposeByOctaves(-1);
    Iterator<Tone> myIterator = myList.iterator();
    while (myIterator.hasNext()) {
      Tone myNext = myIterator.next();
      final int delta = myNext.pitch - myPrev.pitch;
      if (delta < 1 || 2 < delta)
        return false;
      myPrev = myNext;
    }
    return true;
  }

  /** Example:
   * Hepta.from("##..x#.")
   * 
   * @return true if pitch sequence is strictly increasing */
  public boolean isMonotonous() {
    List<Tone> myList = heptaVector.getTones();
    Tone myPrev = myList.get(6).transposeByOctaves(-1);
    Iterator<Tone> myIterator = myList.iterator();
    while (myIterator.hasNext()) {
      Tone myNext = myIterator.next();
      final int delta = myNext.pitch - myPrev.pitch;
      if (delta < 1)
        return false;
      myPrev = myNext;
    }
    return true;
  }

  public String toInfoString() {
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append(toString() + '\n');
    stringBuilder.append(" closeToType=" + typeCandidate + "\n");
    stringBuilder.append(" monotonous =" + isMonotonous() + "\n");
    stringBuilder.append(" traditional=" + isTraditional() + "\n");
    return stringBuilder.toString();
  }

  @Override
  public String toString() {
    return heptaVector.toString(); // used in file formats
  }

  @Override
  public int hashCode() {
    return heptaVector.hashCode();
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Hepta) {
      Hepta hepta = (Hepta) object;
      return hashCode() == hepta.hashCode();
    }
    return false;
  }
}
