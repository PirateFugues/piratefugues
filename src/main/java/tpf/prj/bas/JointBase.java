// code by jph
package tpf.prj.bas;

import java.util.HashMap;
import java.util.Map;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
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
