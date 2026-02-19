// code by jph
package tpf.prj.cmp;

import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.PitchFlow;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import tpf.syn.Tower;

/** counts similar rhythmic patterns as well as interval jumps
 * in recent history: 1 (= division 0) and 1/2 (= division 1) measure ago
 * note: looks back independent of the width of the tower */
class BacksymRating extends AbstractRating {
  final int into;
  final ScoreArray myPrelude;
  final int width;

  BacksymRating(Tower tower) {
    super(tower);
    // ---
    into = Math.min(myScore.measure() + 1, tower.ticks_offset); // includes joint1 relation of 1 measure ago
    myPrelude = tower.stackBuilder.scoreModel.snapshot.scoreArray.extract(tower.ticks_offset - into, tower.ticks_offset);
    width = tower.getTotalTicks();
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    ScoreArray scoreArray = evaluationPack.scoreArray;
    ScoreArray concat = myPrelude.concat(scoreArray);
    ScoreJoint scoreJoint = new ScoreJoint1(concat, 0, myPrelude.ticks() + width);
    scoreJoint.reduce();
    int myInt = 0;
    List<Integer> list = myScore.division.getList();
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.tailMap(into).entrySet())
      for (int back : list.subList(0, Math.min(2, list.size())))
        // for all look back intervals (typically measure and half measure)
        if (scoreJoint.navigableMap.containsKey(entry.getKey() - back)) { // if something exists
          Joint joint = scoreJoint.navigableMap.get(entry.getKey() - back).reducedCopy();
          for (Relation relation : entry.getValue()) {
            Link link = relation.link;
            Iterator<Relation> iterator = joint.iterator();
            while (iterator.hasNext()) {
              Relation myPast = iterator.next();
              if (link.equals(Link.JUMP) && myPast.link.equals(Link.JUMP) && PitchFlow.isIdentical(relation.integer1, myPast.integer1)) {
                myInt += 2;
                iterator.remove();
                break;
              }
            }
            iterator = joint.iterator();
            while (iterator.hasNext()) {
              Relation myPast = iterator.next();
              if (link.equals(myPast.link)) {
                ++myInt;
                iterator.remove();
                break;
              }
            }
          }
        }
    return myInt;
  }
}
