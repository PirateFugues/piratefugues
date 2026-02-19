// code by jph
package tpf.prj.bas;

import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Normalization;
import ch.alpine.sonata.utl.ScoreOps;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.prj.JointProjection;
import tpf.prj.Order1DivProjection;
import tpf.prj.mat.ItemMatcher;

public class JointMatcher extends ItemMatcher {
  final JointProjection jointProjection;
  final Joint myJoint;

  public JointMatcher(JointProjection jointProjection, Joint joint) {
    this.jointProjection = jointProjection;
    this.myJoint = joint;
  }

  @Override
  public void protected_visit(Tag tag, Score score) {
    Normalization.keySignature0(score);
    ScoreJoint scoreJoint = jointProjection.project(new ScoreImages(score, ScoreOps.create(score), null));
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet())
      if (entry.getValue().equals(myJoint)) {
        int ticks = entry.getKey();
        // ---
        int ante = ticks;
        int post = ticks + 1;
        Integer hi = scoreJoint.navigableMap.higherKey(ticks);
        if (hi != null)
          post = hi;
        if (jointProjection instanceof Order1DivProjection) {
          Integer lo = scoreJoint.navigableMap.lowerKey(ticks);
          if (lo != null)
            ante = lo;
        }
        // ---
        IntRange ticksRange = new IntRange(ante, post);
        int division = score.division.depthAt(ticks);
        Scalar fraction = Rational.of(score.division.modMeasure(entry.getKey()), score.measure());
        String string = "@" + division + " " + fraction + " " + ticks;
        reportMatch(ScoreEntry.ticksMark(ticks), string, ticksRange);
      }
  }

  @Override
  protected String protected_getTitle() {
    return jointProjection.getClass().getSimpleName() + " " + myJoint.getList();
  }
}
