// code by jph
package tpf.syn.bld;

import java.util.List;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.scr.Score;
import tpf.eng.mod.ScoreModel;
import tpf.syn.InlayBuffer;

abstract class InlayTask {
  final ScoreModel scoreModel;
  final Score myScore;
  final InlayBuilder inlayBuilder;

  public InlayTask(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    myScore = scoreModel.myScore;
    inlayBuilder = scoreModel.inlayBuilder;
  }

  protected abstract void compute(ScoreArray scoreArray, int ticks, List<Integer> freeAt, List<InlayBuffer> inlayBuffers);
}
