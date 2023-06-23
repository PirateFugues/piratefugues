// code by jph
package tpf.syn.bld;

import sys.mat.IntRange;
import tpf.syn.PitchOptions;

/** immutable
 * 
 * edited 2013.02.27 and then left alone until 2014.12.27 */
public class TowerEvent {
  public final IntRange ticksRange;
  public final PitchOptions pitchOptions;
  private final int size;

  public TowerEvent(IntRange ticksRange, PitchOptions pitchOptions, int size) {
    this.ticksRange = ticksRange;
    this.pitchOptions = pitchOptions;
    this.size = size;
  }

  public int size() {
    return size;
  }

  @Override
  public String toString() {
    return String.format("TowerEvent beg=%d end=%d size=%d", ticksRange.min(), ticksRange.max(), size);
  }
}
