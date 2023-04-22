// code by jph
package sys.mat;

public enum LongMath {
  ;
  /** Euclid's algorithm
   * 
   * @param a
   * @param b
   * @return greatest common divider of a and b. */
  public static long gcd(long a, long b) {
    return b == 0 //
        ? a
        : gcd(b, a % b);
  }
}
