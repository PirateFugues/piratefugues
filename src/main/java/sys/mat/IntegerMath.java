// code by jph
// http://stackoverflow.com/questions/3305059/how-do-you-calculate-log-base-2-in-java-for-integers
package sys.mat;

import java.util.Collection;

public enum IntegerMath {
  ;
  /** @param n
   * @return true for n == 1, 2, 4, 8, etc. */
  public static boolean isPowerOf2(int n) {
    return 0 < n && 0 == (n & (n - 1));
  }

  /** Euclid's algorithm
   * 
   * @param a
   * @param b
   * @return greatest common divider of a and b. */
  public static int gcd(int a, int b) {
    return b == 0 ? a : gcd(b, a % b);
  }

  public static int lcm(int a, int b) {
    return a * (b / gcd(a, b)); // to avoid overflow
  }

  /** @param collection non-empty
   * @return greatest common divider of all integers in collection */
  public static int gcd(Collection<Integer> collection) {
    return collection.stream().reduce(IntegerMath::gcd).orElse(null);
  }

  /** @param collection non-empty
   * @return least common multiple of all integers in collection */
  public static int lcm(Collection<Integer> collection) {
    return collection.stream().reduce(IntegerMath::lcm).orElse(null);
  }

  /** integer division equivalent to double division followed by ceil
   * 
   * for instance:
   * 5/ 7 == 0, but
   * ceilDiv( 5, 7) == 1, since ceil(5./ 7.) == 1
   * 
   * @param a
   * @param b is positive
   * @return */
  public static int ceilDiv(int a, int b) {
    return Math.floorDiv(a + b - 1, b);
  }

  /** method is faster than (int)Math.floor(x)
   * 
   * @param x
   * @return */
  public static int floor(double x) {
    int xi = (int) x;
    return x < xi ? xi - 1 : xi;
  }

  public static int divideExact(int num, int den) {
    if (num % den != 0)
      throw new RuntimeException(num + " " + den);
    return num / den;
  }

  /** @param ofs
   * @param mod
   * @param min
   * @return minimal s with s ==_mod ofs && min <= s */
  public static int findMin(int ofs, int mod, int min) {
    int value = ofs - Math.floorDiv(ofs - min, mod) * mod;
    if (value < min || min + mod <= value)
      throw new RuntimeException();
    return value;
  }
}
