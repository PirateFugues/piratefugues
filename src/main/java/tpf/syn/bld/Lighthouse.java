// code by jph
package tpf.syn.bld;

import java.util.Set;

import ch.alpine.sonata.ScoreArray;
import tpf.syn.Tower;

/** lightweight Tower */
class Lighthouse {
  public final int ticks_offset;
  public final ScoreArray scoreArrayCopy;
  public final Set<ScoreArray> set;
  public final boolean canStack;
  public final StringBuilder process;

  public Lighthouse(int ticks_offset, ScoreArray scoreArrayCopy, Set<ScoreArray> set, boolean canStack, StringBuilder process) {
    this.ticks_offset = ticks_offset;
    this.scoreArrayCopy = scoreArrayCopy;
    this.set = set;
    this.canStack = canStack;
    this.process = process;
  }

  public Tower towerUpgrade(StackBuilder stackBuilder) {
    Tower tower = new Tower(stackBuilder, ticks_offset, scoreArrayCopy, set, canStack);
    tower.process = process;
    return tower;
  }

  @Override
  public String toString() {
    return "Lighthouse at " + ticks_offset + " canStack " + canStack + " size " + set.size() + "\n" + scoreArrayCopy.toString();
  }
}
