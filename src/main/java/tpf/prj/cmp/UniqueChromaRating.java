// code by jph
package tpf.prj.cmp;

import java.util.List;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Natur;
import tpf.syn.Tower;

class UniqueChromaRating extends AbstractRating {
  UniqueChromaRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    int value = 0;
    for (Joint joint : evaluationPack.scoreJoint1.navigableMap.values()) {
      List<Integer> list = joint.pitchPostUnsortedList();
      int total = list.size();
      /** punish duplicate Natur */
      value -= total - (int) list.stream().map(Natur::fromPitch).distinct().count(); // original line
      /** punish duplicate pitches */
      // value -= total - (int) myList.stream().distinct().count(); //
    }
    return value;
  }
}
