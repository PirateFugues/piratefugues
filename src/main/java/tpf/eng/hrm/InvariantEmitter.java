// code by jph
package tpf.eng.hrm;

import java.util.Set;

import tpf.eng.Chord;
import tpf.eng.Natur;

abstract class InvariantEmitter extends ChordEmitter {
  private boolean isStarted;
  private int beg;

  InvariantEmitter(Chord chord) {
    super(chord);
  }

  abstract boolean sustains(Set<Natur> set);

  @Override
  public final Integer digest(int ticks, Set<Natur> set) {
    if (sustains(set)) {
      if (!isStarted) {
        isStarted = true;
        beg = ticks;
      }
    } else {
      if (isStarted) {
        isStarted = false;
        return beg;
      }
    }
    return null;
  }

  @Override
  public final Integer finish() {
    Integer myInteger = isStarted ? beg : null;
    isStarted = false;
    beg = -1;
    return myInteger;
  }
}
