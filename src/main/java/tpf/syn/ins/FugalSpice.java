// code by jph
package tpf.syn.ins;

import java.util.Set;

import tpf.syn.bld.FugalBuilder;

public class FugalSpice extends Spice {
  final FugalBuilder fugalBuilder;

  public FugalSpice(FugalBuilder fugalBuilder) {
    this.fugalBuilder = fugalBuilder;
  }

  @Override
  public Instruction getInstruction(int ticks, int voice) {
    return Instruction.NONE;
  }

  @Override
  public Set<Integer> getExtraTicks() {
    return fugalBuilder.getExtraTicks();
  }

  @Override
  public void clear() {
    // n.a.
  }
}
