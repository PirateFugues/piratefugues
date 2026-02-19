// code by jph
package tpf.prj.cmp;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.scr.Score;
import tpf.syn.Tower;

/** base class for all tower rating functions */
abstract class AbstractRating {
  protected final Tower tower;
  protected final Score myScore;

  protected AbstractRating(Tower tower) {
    this.tower = tower;
    myScore = tower.stackBuilder.scoreModel.myScore;
  }

  final Map<ScoreArray, Integer> evaluate() {
    try { // in case evaluate() screws up
      return tower.getFinalList().stream() //
          .parallel() //
          .collect(Collectors.toMap(Function.identity(), //
              scoreArray -> evaluate(new EvaluationPack(scoreArray, tower))));
      // return myTower.myEvaluationPacks.stream() //
      // .parallel() //
      // .collect(Collectors.toMap(myEvaluationPack -> myEvaluationPack.myScoreArray, //
      // myEvaluationPack -> evaluate(myEvaluationPack)));
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return tower.getFinalList().stream() //
        .collect(Collectors.toMap(Function.identity(), scoreArray -> 0));
    // return myTower.myEvaluationPacks.stream() //
    // .collect(Collectors.toMap(myEvaluationPack -> myEvaluationPack.myScoreArray, myEvaluationPack -> 0));
  }

  /** ratings are computed as integers */
  abstract int evaluate(EvaluationPack evaluationPack);
}
