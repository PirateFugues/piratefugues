// code by jph
package tpf.prj.bas;

import java.util.Map.Entry;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalar;
import eng.Joint;
import eng.ScoreEntry;
import tpf.dat.Tag;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.ScoreJoint;
import tpf.gui.TicksRange;
import tpf.prj.JointProjection;
import tpf.prj.Order1DivProjection;
import tpf.prj.ScoreImages;
import tpf.prj.mat.ItemMatcher;
import tpf.utl.Normalization;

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
    ScoreJoint scoreJoint = jointProjection.project(new ScoreImages(score, ScoreArrays.create(score), null));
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
        TicksRange ticksRange = new TicksRange(ante, post);
        int division = score.division.depthAt(ticks);
        Scalar fraction = RationalScalar.of(score.division.modMeasure(entry.getKey()), score.measure());
        String string = "@" + division + " " + fraction + " " + ticks;
        reportMatch(ScoreEntry.ticksMark(ticks), string, ticksRange);
      }
  }

  @Override
  protected String protected_getTitle() {
    return jointProjection.getClass().getSimpleName() + " " + myJoint.getList();
  }
}
