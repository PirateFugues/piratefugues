// code by jph
package tpf.eng.tri;

import tpf.eng.Tone;

public interface ChromaticTriads {
  String major(Tone tone);

  String minor(Tone tone);

  String diminished(Tone tone);

  String majorSixth(Tone tone);

  String augmented(Tone tone);

  String diminishedSeventh(Tone tone);
}
