// code by jph
package tpf.prj;

import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.jnt.JointDecomposition;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import sys.mat.IntRange;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;

/** fails for any joint1 that is not a subset of a joint1 in the database */
public class ContainsProjection extends BooleanProjection {
  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    ScoreJoint scoreJoint = Order1DivBase.project1Div(scoreImages, beg, end);
    Order1DivBase order1DivBase = Conditioner.getInstance().getOrder1DivBase();
    int max = scoreImages.scoreArray.voices();
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
      int array_ticks = entry.getKey();
      int score_ticks = scoreImages.mapToScoreTicks(array_ticks);
      int division = scoreImages.myScore.division.depthAt(score_ticks);
      Joint joint = entry.getValue();
      int voices = joint.size();
      JointDecomposition jointDecomposition = new JointDecomposition(joint);
      boolean myBoolean = order1DivBase.superStreamRinging(division, new IntRange(voices, max + 1), jointDecomposition).findAny().isPresent();
      if (!myBoolean)
        addViolationAt(array_ticks);
    }
  }

  @Override
  public char getChar() {
    return 'c';
  }

  @Override
  public boolean isMeaningful() {
    return !Conditioner.getInstance().isEmpty();
  }
}
