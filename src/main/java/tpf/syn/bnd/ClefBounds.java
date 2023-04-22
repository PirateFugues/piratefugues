// code by jph
package tpf.syn.bnd;

import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.PitchRange;

public class ClefBounds extends PitchBounds {
  private final ScoreModel scoreModel;

  public ClefBounds(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
  }

  @Override
  public PitchRange getRange(int voice, int ticks) {
    return scoreModel.clefBoundsModel.getPitchRange(scoreModel.myScore.voices.get(voice).clef);
  }
}
