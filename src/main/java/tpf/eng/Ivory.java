// code by jph
package tpf.eng;

import java.io.Serializable;

import sys.mat.IntRange;

/** ivory is the index of white on the white keys of the keyboard
 * 
 * immutable */
public final class Ivory implements Serializable {
  private static final int MIDDLE = 64;
  private static final IntRange VALID_RANGE = new IntRange(-64, 64);
  private static final Ivory[] ARRAY = new Ivory[2 * MIDDLE];
  static {
    for (int ivory : VALID_RANGE)
      ARRAY[MIDDLE + ivory] = new Ivory(ivory);
  }

  /** default constructor
   * 
   * @param ivory between -64 and 63
   * @return */
  public static Ivory from(int ivory) {
    return ARRAY[MIDDLE + ivory];
  }

  public static Ivory fromWhite(int white) {
    int octave = Math.floorDiv(white, 12);
    return from(octave * 7 + Diatones.fromWhite(white).ordinal());
  }

  /** Middle C is 0. All C's are {..., -7, 0, 7, ...}. */
  private final int ivory;
  /** ..., -3, -2, -1, 0, 1, 2, 3, ... */
  private final int octave;
  private final Diatone diatone;
  /** pitch of white key that is used for reference for instance c# has white=0, and d& has white=2 */
  private final int white;

  private Ivory(int ivory) {
    this.ivory = ivory;
    diatone = Diatones.fromIvory(ivory);
    octave = Math.floorDiv(ivory, 7);
    white = octave * 12 + diatone.white();
  }

  public Ivory add(int delta) {
    return from(ivory + delta);
  }

  public int ivory() {
    return ivory;
  }

  public int octave() {
    return octave;
  }

  // TODO TPF only used in tests
  public Diatone diatone() {
    return diatone;
  }

  public int white() {
    return white;
  }

  @Override
  public int hashCode() {
    return ivory;
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Ivory) {
      Ivory ivory = (Ivory) object;
      return hashCode() == ivory.ivory;
    }
    return false;
  }
}
