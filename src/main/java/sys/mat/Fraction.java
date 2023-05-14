// code by jph
package sys.mat;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.chq.IntegerQ;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Floor;
import ch.alpine.tensor.sca.Round;

/** integer fraction in normal form non-degenerate, i.e. denominator != 0 immutable */
@Deprecated
public class Fraction implements Comparable<Fraction> {
  public static final Fraction ZERO = new Fraction(0, 1);
  public static final Fraction ONE = new Fraction(1, 1);

  public static Fraction reciprocal(int den) {
    return new Fraction(1, den);
  }

  public static Fraction parseFraction(String string) {
    // return new Fraction((RationalScalar) Scalars.fromString(string));
    String[] split = string.split("/");
    return new Fraction( //
        Integer.parseInt(split[0].trim()), //
        Integer.parseInt(split[1].trim()));
  }

  // ---
  private final RationalScalar rationalScalar;

  /** @param num
   * @param den has to be non-zero
   * @throws {@link ArithmeticException} if den is zero */
  public Fraction(final int num, final int den) {
    rationalScalar = (RationalScalar) RationalScalar.of(num, den);
  }

  private Fraction(RationalScalar rationalScalar) {
    this.rationalScalar = rationalScalar;
  }

  public Fraction negate() {
    return new Fraction(rationalScalar.negate());
  }

  /** uses gcd of the denominators (better only in special cases than the straight forward formula)
   * 
   * @param fraction
   * @return */
  public Fraction add(Fraction fraction) {
    return new Fraction((RationalScalar) rationalScalar.add(fraction.rationalScalar));
  }

  public Fraction sub(Fraction fraction) {
    return add(fraction.negate());
  }

  /** multiplication using crossover of factors to minimize risk of overflow
   * 
   * @param fraction
   * @return */
  public Fraction mul(Fraction fraction) {
    return new Fraction((RationalScalar) rationalScalar.multiply(fraction.rationalScalar));
  }

  public Fraction times(int value) {
    return mul(new Fraction(value, 1));
  }

  public Fraction div(Fraction fraction) {
    return mul(fraction.reciprocal());
  }

  public final Fraction reciprocal() {
    return new Fraction(rationalScalar.reciprocal());
  }

  /** @return fraction between 0<= and <1 */
  public Fraction fractionalPart() {
    return new Fraction(Math.floorMod(num(), den()), den());
  }

  public int ceiling() {
    return Scalars.intValueExact(Ceiling.FUNCTION.apply(rationalScalar));
  }

  public int floor() {
    return Scalars.intValueExact(Floor.FUNCTION.apply(rationalScalar));
  }

  public int round() {
    return Scalars.intValueExact(Round.FUNCTION.apply(rationalScalar));
  }

  public double doubleValue() {
    return rationalScalar.number().doubleValue();
  }

  /** @return true if den == 1 */
  public boolean isInteger() {
    return IntegerQ.of(rationalScalar);
  }

  /** call only if isInteger() returns true otherwise an exception is thrown
   * 
   * @return num */
  public int toInteger() {
    if (!isInteger()) // assert den == 1
      throw new RuntimeException(this + " is no integer");
    return num();
  }

  /** @return -18+4/7 for display, not parsing */
  public String toHighSchoolString() {
    final int floor = floor();
    if (floor == 0)
      return isInteger() ? "" + num() : toString();
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append(floor);
    Fraction fraction = fractionalPart();
    if (!fraction.equals(ZERO))
      stringBuilder.append("+" + fraction);
    return stringBuilder.toString();
  }

  @Override
  public int compareTo(Fraction fraction) {
    return Scalars.compare(rationalScalar, fraction.rationalScalar);
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Fraction) {
      Fraction fraction = (Fraction) object;
      return rationalScalar.equals(fraction.rationalScalar);
    }
    return false;
  }

  @Override
  public int hashCode() {
    return rationalScalar.hashCode();
  }

  @Override
  public String toString() {
    return num() + "/" + den();
  }

  public int num() {
    return rationalScalar.numerator().intValueExact();
  }

  public int den() {
    return rationalScalar.denominator().intValueExact();
  }
}
