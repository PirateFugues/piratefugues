// code by jph
package tpf.eng.hrm;

import java.io.Serializable;
import java.util.Set;

import tpf.eng.Chord;
import tpf.eng.Natur;

abstract class ChordEmitter implements Serializable {
  protected final Chord chord;

  public ChordEmitter(Chord chord) {
    this.chord = chord;
    finish(); // mandatory call to initialize state variables
  }

  final Chord getChord() {
    return chord;
  }

  abstract Integer digest(int ticks, Set<Natur> set);

  /** finishes the current feed and resets {@link ChordEmitter}
   * 
   * @return what digest would return at this point of feed */
  abstract Integer finish();
}
