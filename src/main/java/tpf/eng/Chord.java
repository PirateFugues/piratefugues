// code by jph
package tpf.eng;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import sys.GlobalAssert;

public class Chord implements Serializable {
  public final Triad triad;
  /** set of Natur perceived as "compatible" with myTriad */
  public final Set<Natur> covering;

  public Chord(Triad triad, Collection<Natur> collection) {
    this.triad = triad;
    covering = Collections.unmodifiableSet(EnumSet.copyOf(collection));
    // ---
    GlobalAssert.of(covering.containsAll(triad.set)); // "chord is not covered"
  }

  public Chord(Triad myTriad) {
    this(myTriad, myTriad.set);
  }

  /** deprecated */
  public boolean hasUnisonFrom(Chord chord) {
    for (Natur natur : triad.set)
      if (chord.triad.set.contains(natur))
        return true;
    return false;
  }

  /** deprecated */
  public boolean hasSemitoneFrom(Chord chord) {
    for (Natur natur : triad.set)
      if (chord.triad.set.contains(natur.ascend(1)) || chord.triad.set.contains(natur.ascend(-1)))
        return true;
    return false;
  }

  @Override
  public String toString() {
    Set<Natur> cov = EnumSet.copyOf(covering);
    cov.removeAll(triad.set);
    return triad.toString() + " + " + cov;
  }

  @Override
  public boolean equals(Object object) {
    Chord chord = (Chord) object;
    return triad.equals(chord.triad) //
        && covering.equals(chord.covering);
  }

  @Override
  public int hashCode() {
    return triad.hashCode() + covering.hashCode();
  }
}
