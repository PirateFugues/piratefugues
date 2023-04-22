// code by jph
package tpf.eng.tri;

import tpf.eng.Tone;

/** inspired by Lilypond format and documentation
 * used in gui */
abstract class ChromaticText implements ChromaticTriads {
  @Override
  public String major(Tone tone) {
    return getString(tone);
  }

  @Override
  public String minor(Tone tone) {
    return getString(tone) + 'm';
  }

  @Override
  public String diminished(Tone tone) {
    // TODO offer alternative G7 instead of Bo
    return getString(tone) + oChar();
  }

  @Override
  public String majorSixth(Tone tone) {
    return getString(tone) + six(); // major sixth
  }

  @Override
  public String augmented(Tone tone) {
    return getString(tone) + '+';
  }

  @Override
  public String diminishedSeventh(Tone tone) {
    return getString(tone) + oChar() + "" + seven();
  }

  abstract String getString(Tone tone);

  abstract char oChar();

  abstract char six();

  abstract char seven();
}
