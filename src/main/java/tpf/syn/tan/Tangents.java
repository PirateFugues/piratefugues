// code by jph
package tpf.syn.tan;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalar;
import eng.Division;
import eng.Note;

/** Tangents encodes the relative difference between a successive Note pair:
 * location of transition
 * delta in ivory
 * duration of each note
 * 
 * immutable */
public final class Tangents {
  static Tangents createFrom(Division division, int modus, Note prev, Note note) {
    Scalar location = RationalScalar.of(modus, division.measure);
    Scalar ticks_post = RationalScalar.of(note.getTicks(), division.measure);
    if (prev == null)
      return new Tangents(location, ticks_post); //
    Scalar ticks_ante = RationalScalar.of(prev.getTicks(), division.measure);
    return new Tangents(location, note.getTone().ivory().ivory() - prev.getTone().ivory().ivory(), ticks_ante, ticks_post);
  }

  // ---
  private static final int PRIME_1 = 251;
  private static final int PRIME_2 = 4093;
  // ---
  public final Scalar location;
  public final Scalar ticks_post;
  /** difference between adjacent notes, or null if first note is rest */
  public final Integer ivory_delta;
  /** null if first note is rest */
  public final Scalar ticks_ante;
  /** precomputed hashCode() */
  private final int hash;

  private Tangents(Scalar location, Scalar ticks_post) {
    this.location = location;
    this.ticks_post = ticks_post;
    ivory_delta = null;
    ticks_ante = null;
    hash = private_hashCode();
  }

  private Tangents(Scalar location, int ivory_delta, Scalar ticks_ante, Scalar ticks_post) {
    this.location = location;
    this.ticks_post = ticks_post;
    this.ivory_delta = ivory_delta;
    this.ticks_ante = ticks_ante;
    hash = private_hashCode();
  }

  private int private_hashCode() {
    int myInt = 0;
    myInt += location.hashCode();
    myInt += ticks_post.hashCode() * PRIME_1;
    if (ivory_delta != null) {
      myInt += ivory_delta * PRIME_2;
      myInt += ticks_ante.hashCode();
    }
    return myInt;
  }

  @Override
  public boolean equals(Object object) {
    Tangents tangents = (Tangents) object;
    boolean myBoolean = true;
    myBoolean &= location.equals(tangents.location);
    myBoolean &= ticks_post.equals(tangents.ticks_post);
    myBoolean &= ivory_delta == tangents.ivory_delta;
    myBoolean &= ticks_ante == null ? tangents.ticks_ante == null : ticks_ante.equals(tangents.ticks_ante);
    return myBoolean;
  }

  @Override
  public int hashCode() {
    return hash;
  }

  @Override
  public String toString() {
    return "@" + location + " d=" + ivory_delta + " (" + ticks_ante + "," + ticks_post + ")";
  }
}
