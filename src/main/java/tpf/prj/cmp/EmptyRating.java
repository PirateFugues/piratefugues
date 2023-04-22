// code by jph
package tpf.prj.cmp;

import tpf.syn.Tower;

public class EmptyRating extends AbstractRating {
  public EmptyRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    return 0;
  }
}
