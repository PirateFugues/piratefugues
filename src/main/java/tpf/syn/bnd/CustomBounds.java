// code by jph
package tpf.syn.bnd;

import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.PitchRange;

public class CustomBounds extends PitchBounds {
  final ScoreModel scoreModel;

  public CustomBounds(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
  }

  @Override
  public PitchRange getRange(int voice, int ticks) {
    return scoreModel.voiceModelList.get(voice).pitchRange;
  }
}
