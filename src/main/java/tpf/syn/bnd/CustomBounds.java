// code by jph
package tpf.syn.bnd;

import ch.alpine.sonata.PitchRange;
import tpf.eng.mod.ScoreModel;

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
