// code by jph
package tpf.prj.cmp;

import java.util.Collection;
import java.util.Map.Entry;
import java.util.NavigableMap;

import ch.alpine.sonata.Relation;
import ch.alpine.sonata.prj.bol.ScoreImages;
import tpf.prj.Super1SetProjection;
import tpf.syn.Tower;

/** rating is too slow */
class Super1SetRating extends AbstractRating {
  protected Super1SetRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    ScoreImages scoreImages = evaluationPack.scoreImages;
    Super1SetProjection super1SetProjection = new Super1SetProjection();
    final int total = scoreImages.scoreArray.ticks();
    super1SetProjection.update(scoreImages, 0, total);
    NavigableMap<Integer, Collection<Relation>> navigableMap = super1SetProjection.navigableMap;
    int myInt = 0;
    for (Entry<Integer, Collection<Relation>> entry : navigableMap.entrySet()) {
      // final int ticks = myEntry.getKey();
      // int higher = Optional.ofNullable(myNavigableMap.higherKey(ticks)).orElse(total);
      myInt += entry.getValue().size(); // TODO TPF not the optional formula
    }
    return myInt;
  }
}
