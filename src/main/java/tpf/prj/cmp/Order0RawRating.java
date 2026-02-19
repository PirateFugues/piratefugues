// code by jph
package tpf.prj.cmp;

import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;

import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
import tpf.prj.JointProjection;
import tpf.prj.Order0RawProjection;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.JointBaseSummary;
import tpf.syn.Tower;

/** rewards zero order joints that are frequent in the database */
class Order0RawRating extends AbstractRating {
  private final JointBaseSummary jointBaseSummary = Conditioner.getInstance().getSummary().myOrder0RawBaseSummary;

  Order0RawRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    ScoreImages scoreImages = evaluationPack.scoreImages;
    JointProjection jointProjection = new Order0RawProjection();
    jointProjection.update(scoreImages, 0, scoreImages.scoreArray.ticks());
    NavigableMap<Integer, Integer> navigableMap = jointProjection.navigableMap;
    ScoreJoint scoreJoint = jointProjection.project(scoreImages);
    int myInt = 0;
    for (Entry<Integer, Integer> entry : navigableMap.entrySet()) { // for all joints
      final int ticks = entry.getKey();
      int voices = scoreJoint.navigableMap.get(ticks).size();
      int higher = Optional.ofNullable(navigableMap.higherKey(entry.getKey())).orElse(scoreImages.scoreArray.ticks());
      myInt += jointBaseSummary.myPartitionMapList_get_getOrdinal(voices, entry.getValue()) * (higher - ticks);
    }
    return myInt;
  }
}
