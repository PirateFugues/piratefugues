// code by jph
package tpf.prj;

import java.util.Map;
import java.util.Map.Entry;

import tpf.eng.mus.Joint;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint0;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.JointBase;

/** order0 reduced delta. The Order0Raw projection is stricter than Order0Mod. For scores with 4 or
 * more voices, Order0Raw projection should probably disabled and Order0Mod used instead. ORDER0RAW
 * valid implies ORDER0MOD valid */
public class Order0RawProjection extends JointProjection {
  @Override
  public ScoreJoint project(ScoreImages scoreImages, int beg, int end) {
    ScoreJoint scoreJoint = new ScoreJoint0(scoreImages.scoreArray, beg, end);
    scoreJoint.reduce();
    return scoreJoint;
  }

  @Override
  protected final void protected_update(ScoreImages scoreImages, int beg, int end) {
    Map<Joint, Integer> baseJointMap = getJointBase().myBaseJointMap;
    ScoreJoint scoreJoint = project(scoreImages, beg, end);
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet())
      navigableMap.put(entry.getKey(), //
          baseJointMap.containsKey(entry.getValue()) ? baseJointMap.get(entry.getValue()) : 0);
  }

  JointBase getJointBase() {
    return Conditioner.getInstance().getOrder0RawBase();
  }
}
