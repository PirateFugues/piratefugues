// code by jph
package tpf.eng.hrm;

import eng.Natur;
import eng.tri.Chord;

interface AbstractTheory {
  Chord major(Natur pitch);

  Chord minor(Natur pitch);

  Chord augmented(Natur pitch);

  Chord diminished(Natur pitch);

  Chord majorSixth(Natur pitch);

  Chord diminishedSeventh(Natur pitch);
}
