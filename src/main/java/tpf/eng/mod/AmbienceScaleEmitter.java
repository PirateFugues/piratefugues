// code by jph
package tpf.eng.mod;

import java.util.HashSet;
import java.util.Set;

import ch.alpine.sonata.DiatoneAlter;
import ch.alpine.sonata.Scale;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.hrm.ScaleEmitter;

/** for match: demands 1 musthave at all times and tolerates any covering */
public class AmbienceScaleEmitter extends ScaleEmitter {
  private boolean isStarted; // initialized in super.constructor by calling finish()
  private int beg; // initialized in super.constructor by calling finish()
  private Set<DiatoneAlter> myTodo; // initialized in super.constructor by calling finish()

  public AmbienceScaleEmitter(Scale myScale) {
    super(myScale);
  }

  @Override
  public Integer digest(int ticks, Set<Tone> mySet) {
    if (sustains(mySet)) {
      if (!isStarted) {
        isStarted = true;
        beg = ticks;
        myTodo.addAll(scale.map().values());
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
    myTodo = new HashSet<>();
    return myInteger;
  }

  /** @param mySet
   * @return true if mySet contains at least one of musthave and is subset of covering */
  private boolean sustains(Set<Tone> mySet) {
    return mySet.stream().map(Tone::diatoneAlter).allMatch(scale::containsExact);
  }
}
