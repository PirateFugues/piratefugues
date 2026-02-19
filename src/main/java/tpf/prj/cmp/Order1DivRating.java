// code by jph
package tpf.prj.cmp;

import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;

import ch.alpine.sonata.prj.bol.ScoreImages;
import tpf.prj.JointProjection;
import tpf.prj.Order1DivProjection;
import tpf.prj.bas.Conditioner;
import tpf.syn.Tower;

/** rating uses the simple formula max(frequency, 3)*duration for each order1 joint
 * a partition map is usually of the form [0, 1, 2, 3, 4, ...], thus is not necessary */
class Order1DivRating extends AbstractRating {
  final int partitions = Conditioner.getInstance().getOrder1DivBase().getNumberOfPartitions();

  Order1DivRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    ScoreImages scoreImages = evaluationPack.scoreImages;
    JointProjection jointProjection = new Order1DivProjection();
    final int total = scoreImages.scoreArray.ticks();
    jointProjection.update(scoreImages, 0, total);
    NavigableMap<Integer, Integer> navigableMap = jointProjection.navigableMap;
    int myInt = 0;
    for (Entry<Integer, Integer> entry : navigableMap.entrySet()) {
      final int ticks = entry.getKey();
      int higher = Optional.ofNullable(navigableMap.higherKey(ticks)).orElse(total);
      myInt += Math.min(entry.getValue(), partitions) * (higher - ticks); // not sure what is the point here
    }
    return myInt;
  }
}
