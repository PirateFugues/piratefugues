// code by jph
package tpf.eng.tri;

import eng.DiatoneAlter;

/** identical names as in {@link MusicXmlChords} */
public enum EnglishChords implements ChromaticTriads {
  INSTANCE;

  // ---
  @Override
  public String major(DiatoneAlter tone) {
    return ChromaticUnicode.of(tone) + " major";
  }

  @Override
  public String minor(DiatoneAlter tone) {
    return ChromaticUnicode.of(tone) + " minor";
  }

  @Override
  public String diminished(DiatoneAlter tone) {
    return ChromaticUnicode.of(tone) + " diminished";
  }

  @Override
  public String majorSixth(DiatoneAlter tone) {
    return ChromaticUnicode.of(tone) + " major-sixth";
  }

  @Override
  public String augmented(DiatoneAlter tone) {
    return ChromaticUnicode.of(tone) + " augmented";
  }

  @Override
  public String diminishedSeventh(DiatoneAlter tone) {
    return ChromaticUnicode.of(tone) + " diminished-seventh";
  }
}
