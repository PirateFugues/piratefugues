// code by jph
package tpf.eng.tri;

import eng.DiatoneAlter;

/** inspired by Lilypond format and documentation
 * used in gui */
abstract class ChromaticText implements ChromaticTriads {
  @Override
  public String major(DiatoneAlter tone) {
    return getString(tone);
  }

  @Override
  public String minor(DiatoneAlter tone) {
    return getString(tone) + 'm';
  }

  @Override
  public String diminished(DiatoneAlter tone) {
    // TODO TPF offer alternative G7 instead of Bo
    return getString(tone) + oChar();
  }

  @Override
  public String majorSixth(DiatoneAlter tone) {
    return getString(tone) + six(); // major sixth
  }

  @Override
  public String augmented(DiatoneAlter tone) {
    return getString(tone) + '+';
  }

  @Override
  public String diminishedSeventh(DiatoneAlter tone) {
    return getString(tone) + oChar() + "" + seven();
  }

  abstract String getString(DiatoneAlter tone);

  abstract char oChar();

  abstract char six();

  abstract char seven();
}
