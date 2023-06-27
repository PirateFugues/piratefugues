// code by jph
package tpf.prj.bas;

import java.util.HashMap;
import java.util.Map;

import eng.Joint;
import eng.jnt.ScoreJoint;
import eng.prj.bol.ScoreImages;
import tpf.prj.JointProjection;

public abstract class JointBase implements ProjectionBase {
  public final Map<Joint, Integer> baseJointMap = new HashMap<>();

  abstract JointProjection getJointProjection();

  @Override
  public final void add(ScoreImages myScoreImages) {
    ScoreJoint myScoreJoint = getJointProjection().project(myScoreImages);
    for (Joint myJoint : myScoreJoint.navigableMap.values())
      baseJointMap.put(myJoint, baseJointMap.containsKey(myJoint) ? baseJointMap.get(myJoint) + 1 : 1);
  }
}
