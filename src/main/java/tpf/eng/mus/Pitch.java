// code by jph
package tpf.eng.mus;

import java.io.Serializable;

/** immutable */
public class Pitch implements Serializable {
  private static final int middle = 64;
  private static final Pitch[] array0 = new Pitch[middle * 2];
  private static final Pitch[] array1 = new Pitch[middle * 2];
  static {
    for (int pitch = -middle; pitch < middle; ++pitch) {
      array0[middle + pitch] = new Pitch(pitch, false);
      array1[middle + pitch] = new Pitch(pitch, true);
    }
  }

  public static Pitch from(int pitch, boolean hits) {
    return hits ? array1[middle + pitch] : array0[middle + pitch];
  }

  // ---
  private final int pitch;
  private final boolean hits;
  private final int uniqueId; // value also used for comparison/ordering

  private Pitch(int pitch, boolean hits) {
    this.pitch = pitch;
    this.hits = hits;
    uniqueId = -pitch * 2 + (hits ? 1 : 0);
  }

  /** @param _pitch
   * @return true if myPitch != null and both pitch values match */
  public boolean equalsPitch(Pitch _pitch) {
    return _pitch != null && pitch() == _pitch.pitch();
  }

  public Pitch withHits(boolean hits) {
    return from(pitch(), hits);
  }

  public Pitch withPitch(int pitch) {
    return from(pitch, isHits());
  }

  public int toCompareInt() {
    return uniqueId;
  }

  @Override
  public String toString() {
    return pitch() + (isHits() ? "." : "");
  }

  @Override
  public int hashCode() {
    return uniqueId;
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Pitch) {
      Pitch pitch = (Pitch) object;
      return uniqueId == pitch.uniqueId;
    }
    return false;
  }

  public int pitch() {
    return pitch;
  }

  public boolean isHits() {
    return hits;
  }
}
