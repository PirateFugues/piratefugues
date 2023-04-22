// code by jph
package tpf.syn.ins;

import java.util.Collections;
import java.util.Set;

public abstract class Spice {
  /** signal to transfer instructions from gui buffer into computation domain.
   * Implemented by {@link BeatSpice}, and {@link VoiceSpice}. */
  public void stageUpdate() {
    // empty by default
  }

  public abstract Instruction getInstruction(int ticks, int voice);

  public abstract void clear();

  public Set<Integer> getExtraTicks() {
    return Collections.emptySet();
  }
}
