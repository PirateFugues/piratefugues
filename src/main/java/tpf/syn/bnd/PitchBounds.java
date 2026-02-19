// code by jph
package tpf.syn.bnd;

import ch.alpine.sonata.PitchRange;

public abstract class PitchBounds {
  public static final PitchRange completeRange = new PitchRange(-48, 48 + 1);

  /** @param voice
   * @param ticks
   * @return allowed {@link PitchRange} in voice at ticks */
  public abstract PitchRange getRange(int voice, int ticks);
}
