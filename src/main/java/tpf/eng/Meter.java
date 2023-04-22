// code by jph
package tpf.eng;

import java.util.List;

import sys.mat.Fraction;
import sys.mat.IntegerMath;
import sys.mat.Ratio;
import tpf.ThePirateFugues;

/** the denominator has to be of the form 2^n (requirement also in MIDI)
 * 
 * quarter => implies measure
 * 
 * let q = r * 2 ^ p then m = r * f, where f is any
 * 
 * equation: m / (4 * q) = n / 2 ^ k */
public class Meter extends Ratio {
  public Meter(int quarter, Division division) {
    super(new Fraction(division.measure, 4 * quarter)); // to reproduce old behavior
    // ---
    int index = division.maxDepth;
    if (division.getList().contains(quarter))
      index = division.indexOf(quarter);
    int divider = divider(division.getFactorList().subList(0, index));
    // System.out.println("contains " + myDivision.myList.contains(quarter) + " div " + divider);
    num <<= divider;
    den <<= divider;
    standardize(quarter, division.measure);
  }

  /** @param num
   * @param den */
  public Meter(int num, int den, int quarter, int measure) {
    super(num, den);
    standardize(quarter, measure);
  }

  /** meter as is, i.e. might not be compatible with {@link ThePirateFugues} standard
   *
   * @param num
   * @param den */
  Meter(int num, int den) {
    super(num, den);
  }

  private void standardize(int quarter, int measure) {
    int bas = measure <= quarter * 4 ? 4 : (measure <= quarter * 8 ? 2 : 1);
    if (bas % den == 0) {
      int fac = bas / den;
      num *= fac;
      den *= fac;
    }
  }

  /** @param mySubdivision
   * @return first index of factor !=2, or 0 */
  static int divider(List<Integer> myList) {
    int divider = 0;
    for (int factor : myList)
      if (factor == 2)
        ++divider;
      else
        return divider;
    return 0;
  }

  /** @return true if the denominator is of the form 2^n */
  public boolean isValid() {
    return IntegerMath.isPowerOf2(den);
  }
}
