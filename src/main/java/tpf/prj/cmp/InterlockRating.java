// code by jph
package tpf.prj.cmp;

import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Set;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint0;
import tpf.syn.Tower;

/** evaluates rhythmical interlock, originally: sum min(#hold, #live) */
class InterlockRating extends SimpleArrayRating {
  InterlockRating(Tower myTower) {
    super(myTower);
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    int myInt = 0;
    ScoreJoint scoreJoint = new ScoreJoint0(scoreArray, 0, scoreArray.ticks());
    Set<Integer> myPrev = new HashSet<>();
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
      Set<Integer> myNext = new HashSet<>();
      int hold = 0;
      int live = 0;
      // by construction joint0 has at least one live
      for (Relation relation : entry.getValue())
        switch (relation.link) {
        case LIVE:
          ++live;
          break;
        case HOLD: {
          int pitch = relation.integer0;
          if (myNext.add(pitch) && !myPrev.contains(pitch)) // prevents one very long note from counting multiple times
            ++hold;
          break;
        }
        default:
          break;
        }
      myPrev = myNext;
      myInt += Math.min(live, hold);
    }
    return myInt;
  }
}
