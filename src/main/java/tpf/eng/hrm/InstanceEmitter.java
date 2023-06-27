// code by jph
package tpf.eng.hrm;

import java.util.Set;

import eng.Natur;
import eng.tri.Chord;

/** for match: demands all musthave and tolerates any covering
 * musthave <= set <= covering */
class InstanceEmitter extends InvariantEmitter {
  InstanceEmitter(Chord chord) {
    super(chord);
  }

  @Override
  boolean sustains(Set<Natur> set) {
    return set.containsAll(chord.triad().set()) && chord.covering().containsAll(set);
  }
}
