// code by jph
package tpf.eng.hrm;

import tpf.eng.Chord;

interface AbstractTheory {
  Chord major(int pitch);

  Chord minor(int pitch);

  Chord augmented(int pitch);

  Chord diminished(int pitch);

  Chord majorSixth(int pitch);

  Chord diminishedSeventh(int pitch);
}
