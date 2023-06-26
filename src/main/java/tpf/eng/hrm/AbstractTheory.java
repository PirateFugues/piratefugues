// code by jph
package tpf.eng.hrm;

import eng.Chord;
import eng.Natur;

interface AbstractTheory {
  Chord major(Natur pitch);

  Chord minor(Natur pitch);

  Chord augmented(Natur pitch);

  Chord diminished(Natur pitch);

  Chord majorSixth(Natur pitch);

  Chord diminishedSeventh(Natur pitch);
}
