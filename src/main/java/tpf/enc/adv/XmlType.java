// code by jph
package tpf.enc.adv;

import sys.mat.Fraction;

/** valid xml note types are specifier at
 * 
 * <a href="http://www.musicxml.com/for-developers/musicxml-dtd/note-elements/">link</a> */
enum XmlType {
  _128th(new Fraction(1, 128), 5), //
  _64th(new Fraction(1, 64), 4), //
  _32nd(new Fraction(1, 32), 3), //
  /** semiquaver */
  _16th(new Fraction(1, 16), 2),
  /** quaver */
  _eighth(new Fraction(1, 8), 1),
  /** crochet */
  _quarter(new Fraction(1, 4), 0),
  /** minim */
  _half(new Fraction(1, 2), 0),
  /** semibreve */
  _whole(new Fraction(1, 1), 0),
  /** A double whole note (American), breve (international), or double note is a note lasting two times as long as a whole note. */
  _breve(new Fraction(2, 1), 0),
  /** A longa or (American) quadruple/sextuple whole note is a musical note that could be either twice or three times as long as a breve. */
  _long(new Fraction(4, 1), 0), //
  _maxima(new Fraction(8, 1), 0); // supported by ly
  // ---

  public final Fraction fraction;
  final int beams;

  private XmlType(Fraction fraction, int beams) {
    this.fraction = fraction;
    this.beams = beams;
  }

  public boolean isAvailable(int quarter, Fraction multiplier) {
    return multiplier.mul(fraction.mul(new Fraction(4 * quarter, 1))).den() == 1;
  }

  public int duration(int quarter, Fraction multiplier) {
    if (!isAvailable(quarter, multiplier))
      throw new RuntimeException();
    return multiplier.mul(fraction.mul(new Fraction(4 * quarter, 1))).num();
  }

  @Override
  public String toString() {
    return name().substring(1);
  }

  public String toLyString() {
    if (fraction.num() == 1)
      return "" + fraction.den();
    switch (fraction.num()) {
    case 4:
      return "\\longa";
    default:
      return '\\' + toString();
    }
  }

  public static XmlType from(String string) {
    return XmlType.valueOf("_" + string);
  }
}
