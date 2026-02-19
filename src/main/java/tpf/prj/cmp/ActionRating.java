// code by jph
package tpf.prj.cmp;

import ch.alpine.sonata.Joint;
import tpf.syn.Tower;

/** parameters: counts hits and introduction of rests */
class ActionRating extends AbstractRating {
  static final int[] weight = new int[] { //
      // ---
      0, // nada
      0, // hold
      2, // live
      1, // kill
      2, // jump
  };

  ActionRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    return evaluationPack.scoreJoint1.navigableMap.values().stream() //
        .flatMap(Joint::stream) //
        .mapToInt(relation -> weight[relation.link.ordinal()]) //
        .sum();
  }
}
