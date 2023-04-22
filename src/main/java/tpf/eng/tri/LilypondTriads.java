// code by jph
package tpf.eng.tri;

import tpf.eng.Tone;

/** chord format displaying absolute pitch */
public class LilypondTriads implements ChromaticTriads {
  public static String of(Tone tone) {
    int alter = tone.alter;
    return tone.diatone + (0 < alter ? "is" : "es").repeat(Math.abs(alter));
  }

  @Override
  public String major(Tone tone) {
    return of(tone);
  }

  @Override
  public String minor(Tone tone) {
    return of(tone) + ":m";
  }

  @Override
  public String diminished(Tone tone) {
    return of(tone) + ":dim";
  }

  @Override
  public String majorSixth(Tone tone) {
    return of(tone) + ":6";
  }

  @Override
  public String augmented(Tone tone) {
    return of(tone) + ":aug";
  }

  @Override
  public String diminishedSeventh(Tone tone) {
    return of(tone) + ":dim7";
  }
}
