// code by jph
package tpf.eng.tri;

import tpf.eng.Tone;

/** identical names as in {@link MusicXmlChords} */
public enum EnglishChords implements ChromaticTriads {
  INSTANCE;

  // ---
  @Override
  public String major(Tone tone) {
    return ChromaticUnicode.of(tone) + " major";
  }

  @Override
  public String minor(Tone tone) {
    return ChromaticUnicode.of(tone) + " minor";
  }

  @Override
  public String diminished(Tone tone) {
    return ChromaticUnicode.of(tone) + " diminished";
  }

  @Override
  public String majorSixth(Tone tone) {
    return ChromaticUnicode.of(tone) + " major-sixth";
  }

  @Override
  public String augmented(Tone tone) {
    return ChromaticUnicode.of(tone) + " augmented";
  }

  @Override
  public String diminishedSeventh(Tone tone) {
    return ChromaticUnicode.of(tone) + " diminished-seventh";
  }
}
