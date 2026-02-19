// code by jph
package tpf.prj;

import java.util.Collection;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.prj.bol.TicksProjection;
import sys.mat.IntRange;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;

/** projection supports inlay finder since adding one voice is precisely the task */
public final class Super1SetProjection extends TicksProjection<Collection<Relation>> {
  private static ScoreJoint project(ScoreImages scoreImages, int beg, int end) {
    // the constructor produces joint at _every_ ticks!
    ScoreJoint scoreJoint = new ScoreJoint1(scoreImages.scoreArray, new IntRange(beg, end));
    scoreJoint.apply(Order1DivBase::reduceMod12Sort);
    scoreJoint.removeEmpty(); // necessary since joints are computed in empty regions
    return scoreJoint;
  }

  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    ScoreJoint scoreJoint = project(scoreImages, beg, end);
    Order1DivBase order1DivBase = Conditioner.getInstance().getOrder1DivBase();
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
      int array_ticks = entry.getKey();
      // FIXME TPF double ticks map!? Order1DivProjection Super1SetProjection
      int score_ticks = scoreImages.mapToScoreTicks(array_ticks);
      int division = scoreImages.myScore.division.depthAt(score_ticks);
      Joint myJoint = entry.getValue();
      int voices = myJoint.size() + 1;
      IntRange myIntRange = new IntRange(voices, voices + 1); // exact number of voices
      Collection<Relation> collection = order1DivBase //
          .superStream(division, myIntRange, myJoint) //
          .map(joint -> joint.stripStrict(myJoint).get(0)) //
          .collect(Collectors.toSet());
      // add even if empty
      navigableMap.put(array_ticks, collection);
    }
  }

  @Override
  protected boolean passValue(Collection<Relation> myType) {
    return true;
  }

  @Override
  public int getInteger(int ticks) {
    return navigableMap.get(ticks).size();
  }
}
