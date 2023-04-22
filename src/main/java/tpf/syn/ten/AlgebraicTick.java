// code by jph
package tpf.syn.ten;

import sys.mat.Fraction;
import tpf.eng.Division;

/** fractional location in score
 * the denominator is score.measure
 * for instance 10+1/3 means measure 10 + 1/3 measure */
class AlgebraicTick implements Comparable<AlgebraicTick> {
  /** absolute ticks */
  public final Fraction fraction;
  public final int depth;

  static AlgebraicTick mark(Fraction fraction) {
    return new AlgebraicTick(fraction, -1);
  }

  private AlgebraicTick(Fraction fraction, int depth) {
    this.fraction = fraction;
    this.depth = depth;
  }

  AlgebraicTick(int ticks, Division division) {
    this(new Fraction(ticks, division.measure), division.depthAt(ticks));
  }

  public boolean equalsModMeasure(AlgebraicTick algebraicTick) {
    return fraction.fractionalPart().equals(algebraicTick.fraction.fractionalPart()) && depth == algebraicTick.depth;
  }

  public Fraction getTicks(Division division) {
    return fraction.times(division.measure);
  }

  @Override
  public int compareTo(AlgebraicTick algebraicTick) {
    return fraction.compareTo(algebraicTick.fraction);
  }

  @Override
  public String toString() {
    return fraction.toString() + "@" + depth;
  }
}
