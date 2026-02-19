// code by jph
package tpf.syn.bnd;

import ch.alpine.sonata.PitchRange;
import tpf.eng.mod.ScoreModel;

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
