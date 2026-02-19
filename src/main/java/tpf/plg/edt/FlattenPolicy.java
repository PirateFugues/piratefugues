// code by jph
package tpf.plg.edt;

import java.util.function.Consumer;

import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.UniformFlatten;
import tpf.eng.mod.ScoreModel;

public enum FlattenPolicy {
  none, //
  uniform, //
  factor, //
  mutual, //
  shreds; //
  // ---

  public Consumer<Voice> getPolicy(ScoreModel scoreModel) {
    switch (this) {
    case none:
      return myVoice -> {
        // empty by default
      };
    case uniform:
      return new UniformFlatten();
    case factor:
      return new FactorFlatten(scoreModel.repertoire);
    case mutual:
      return new MutualFlatten();
    case shreds:
      return new ShredsFlatten();
    }
    return null;
  }
}
