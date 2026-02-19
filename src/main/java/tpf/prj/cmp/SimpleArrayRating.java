// code by jph
package tpf.prj.cmp;

import ch.alpine.sonata.ScoreArray;
import tpf.syn.Tower;

abstract class SimpleArrayRating extends AbstractRating {
  protected SimpleArrayRating(Tower tower) {
    super(tower);
  }

  @Override
  final int evaluate(EvaluationPack evaluationPack) {
    return evaluate(evaluationPack.scoreArray);
  }

  protected abstract int evaluate(ScoreArray scoreArray);
}
