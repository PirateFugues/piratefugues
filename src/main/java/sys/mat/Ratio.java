// code by jph
package sys.mat;

import java.util.IntSummaryStatistics;
import java.util.Objects;

/** intended to keep track of ratios of the form parts/total */
public class Ratio {
  public int num; // numerator
  public int den; // denominator

  public Ratio() {
  }

  public Ratio(int num, int den) {
    this.num = num;
    this.den = den;
  }

  public Ratio(IntSummaryStatistics intSummaryStatistics) {
    num = (int) intSummaryStatistics.getSum();
    den = (int) intSummaryStatistics.getCount();
  }

  public Ratio(Fraction fraction) {
    num = fraction.num();
    den = fraction.den();
  }

  public Fraction toFraction() {
    return new Fraction(num, den);
  }

  public double toDouble() {
    return num / (double) den;
  }

  /** separator character is '/'
   * whitespace is removed before Integer.parseInt is invoked
   * 
   * @param myString
   * @return */
  public static Ratio parseRatio(String myString) {
    String[] mySplit = myString.split("/");
    return new Ratio(Integer.parseInt(mySplit[0].trim()), Integer.parseInt(mySplit[1].trim()));
  }

  @Override
  public boolean equals(Object myObject) {
    Ratio myRatio = (Ratio) myObject;
    return num == myRatio.num && den == myRatio.den;
  }

  @Override
  public int hashCode() {
    return Objects.hash(num, den);
  }

  @Override
  public String toString() { // used for music meter
    return num + "/" + den;
  }
}
