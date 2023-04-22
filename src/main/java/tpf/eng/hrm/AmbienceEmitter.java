// code by jph
package tpf.eng.hrm;

import java.util.EnumSet;
import java.util.Set;

import tpf.eng.Chord;
import tpf.eng.Natur;

/** for match: demands 1 musthave at all times and tolerates any covering */
class AmbienceEmitter extends ChordEmitter {
  private boolean isStarted; // initialized in super.constructor by calling finish()
  private int beg; // initialized in super.constructor by calling finish()
  private Set<Natur> myTodo; // initialized in super.constructor by calling finish()

  AmbienceEmitter(Chord myChord) {
    super(myChord);
  }

  @Override
  public Integer digest(int ticks, Set<Natur> mySet) {
    if (sustains(mySet)) {
      if (!isStarted) {
        isStarted = true;
        beg = ticks;
        myTodo.addAll(chord.triad.set);
      }
      myTodo.removeAll(mySet);
    } else {
      if (isStarted) {
        isStarted = false;
        if (myTodo.isEmpty())
          return beg;
      }
    }
    return null;
  }

  @Override
  public Integer finish() {
    Integer myInteger = isStarted && myTodo.isEmpty() ? beg : null;
    isStarted = false;
    beg = -1;
    myTodo = EnumSet.noneOf(Natur.class);
    return myInteger;
  }

  /** @param mySet
   * @return true if mySet contains at least one of musthave and is subset of covering */
  private boolean sustains(Set<Natur> mySet) {
    for (Natur myNatur : mySet)
      if (chord.triad.set.contains(myNatur))
        return chord.covering.containsAll(mySet);
    return false;
  }
}
