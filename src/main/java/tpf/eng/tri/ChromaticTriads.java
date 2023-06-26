// code by jph
package tpf.eng.tri;

import eng.DiatoneAlter;

public interface ChromaticTriads {
  String major(DiatoneAlter tone);

  String minor(DiatoneAlter tone);

  String diminished(DiatoneAlter tone);

  String majorSixth(DiatoneAlter tone);

  String augmented(DiatoneAlter tone);

  String diminishedSeventh(DiatoneAlter tone);
}
