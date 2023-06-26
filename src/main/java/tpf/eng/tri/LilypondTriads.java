// code by jph
package tpf.eng.tri;

import eng.DiatoneAlter;

/** chord format displaying absolute pitch */
public class LilypondTriads implements ChromaticTriads {
  public static String of(DiatoneAlter tone) {
    int alter = tone.alter().delta();
    return tone.diatone() + (0 < alter ? "is" : "es").repeat(Math.abs(alter));
  }

  @Override
  public String major(DiatoneAlter tone) {
    return of(tone);
  }

  @Override
  public String minor(DiatoneAlter tone) {
    return of(tone) + ":m";
  }

  @Override
  public String diminished(DiatoneAlter tone) {
    return of(tone) + ":dim";
  }

  @Override
  public String majorSixth(DiatoneAlter tone) {
    return of(tone) + ":6";
  }

  @Override
  public String augmented(DiatoneAlter tone) {
    return of(tone) + ":aug";
  }

  @Override
  public String diminishedSeventh(DiatoneAlter tone) {
    return of(tone) + ":dim7";
  }
}
