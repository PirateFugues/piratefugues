// code by jph
package tpf.prj.cmp;

import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Set;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import tpf.prj.JointProjection;
import tpf.prj.bas.Condition;
import tpf.syn.Tower;

class ConditionHistory {
  static final int maxmeasures = 48;
  // ---
  private final Condition condition;
  final Set<Joint> mySet;
  final int delta;

  ConditionHistory(Condition condition, int delta, Tower tower) {
    this.condition = condition;
    Score score = tower.stackBuilder.scoreModel.myScore;
    ScoreJoint scoreJoint = getJointProjection().project( //
        ScoreImages.create(score, tower.stackBuilder.scoreModel.snapshot.scoreArray, 0), 0, tower.ticks_offset);
    mySet = new HashSet<>(scoreJoint.navigableMap.tailMap(tower.ticks_offset - score.measure() * maxmeasures).values());
    this.delta = delta;
  }

  JointProjection getJointProjection() {
    return (JointProjection) condition.getProjection();
  }
}

/** rewards if joints in ScoreArray are new in the score as well as new in the ScoreArray
 * joints are created using both order0mod and order1div
 * limits the amount of how much to look back */
class UniquenessRating extends SimpleArrayRating {
  final ConditionHistory[] conditionHistorys;

  UniquenessRating(Tower tower) {
    super(tower);
    // ---
    conditionHistorys = new ConditionHistory[] { //
        // ---
        // new ConditionHistory(Condition.Order0Mod, 1, myTower), //
        new ConditionHistory(Condition.Order1Div, 2, tower), //
    };
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    int myInt = 0;
    for (ConditionHistory conditionHistory : conditionHistorys) {
      ScoreJoint scoreJoint = conditionHistory.getJointProjection().project(ScoreImages.create(myScore, scoreArray, tower.ticks_offset), 0, scoreArray.ticks());
      Set<Joint> set = new HashSet<>();
      for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
        Joint joint = entry.getValue(); // no account for ticks
        if (conditionHistory.mySet.contains(joint))
          myInt -= conditionHistory.delta;
        if (set.contains(joint))
          myInt -= conditionHistory.delta;
        else
          set.add(joint);
      }
    }
    return myInt;
  }
}
