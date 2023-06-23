// code by jph
package tpf.syn.ins;

import java.util.HashSet;
import java.util.Set;

import sys.mat.IntRange;

public class PianoSpice extends Spice {
  /** valid input is 0, 1, 2, ... */
  public int nudepth = 2;
  private int column = -1;

  @Override
  public Instruction getInstruction(int ticks, int voice) {
    return ticks == column ? Instruction.REST : Instruction.NONE;
  }

  public void setColumn(int ticks) {
    column = ticks;
  }

  @Override
  public Set<Integer> getExtraTicks() {
    Set<Integer> set = new HashSet<>();
    set.add(column);
    set.add(column + 1);
    for (int count : IntRange.positive(nudepth))
      set.add(column + 2 + count);
    return set;
  }

  @Override
  public void clear() {
    column = -1;
  }
}
