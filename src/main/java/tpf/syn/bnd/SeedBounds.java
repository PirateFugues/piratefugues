// code by jph
package tpf.syn.bnd;

import ch.alpine.sonata.PitchRange;
import tpf.syn.bld.Seed;
import tpf.syn.bld.SeedSet;

public class SeedBounds extends PitchBounds {
  final SeedSet seedSet;

  public SeedBounds(SeedSet seedSet) {
    this.seedSet = seedSet;
  }

  @Override
  public PitchRange getRange(int voice, int ticks) {
    Seed mySeed = seedSet.get(ticks, voice);
    return mySeed == null ? PitchBounds.completeRange : mySeed.getPitchRange();
  }
}
