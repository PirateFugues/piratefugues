// code bu jph
package tpf.prj.cmp;

import java.util.List;
import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.jnt.ScoreJoint;
import sys.dat.TwoLists;
import tpf.syn.Tower;

/** rewards small symmetric difference between pitch before list and pitch after list
 * if relations live or kill exists in the joint switches to another distance formula */
class TogetherRating extends AbstractRating {
  TogetherRating(Tower tower) {
    super(tower);
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    int myInt = 0;
    ScoreJoint scoreJoint = evaluationPack.scoreJoint1; // new ScoreJoint1(myScoreArray, 0, myScoreArray.ticks);
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
      Joint myJoint = entry.getValue();
      boolean live = false;
      boolean kill = false;
      for (Relation relation : myJoint) {
        live |= relation.link.equals(Link.LIVE);
        kill |= relation.link.equals(Link.KILL);
      }
      final List<Integer> ante = myJoint.pitchAnteSorted();
      final List<Integer> post = myJoint.pitchPostSorted();
      final int delta;
      if (live && kill)
        delta = TwoLists.directionalDistanceMin(ante, post);
      else if (live)
        delta = TwoLists.directionalDistance(ante, post);
      else if (kill)
        delta = TwoLists.directionalDistance(post, ante);
      else
        delta = TwoLists.symmetricDistance(ante, post);
      // ---
      // Integer myInteger = myScoreJoint.myNavigableMap.higherKey(myEntry.getKey());
      // myInteger = myInteger == null ? myScoreArray.ticks : myInteger;
      myInt -= delta; // * (myInteger - myEntry.getKey());
    }
    return myInt;
  }
}
