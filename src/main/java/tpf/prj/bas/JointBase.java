// code by jph
package tpf.prj.bas;

import java.util.HashMap;
import java.util.Map;

import tpf.eng.mus.Joint;
import tpf.eng.mus.ScoreJoint;
import tpf.prj.JointProjection;
import tpf.prj.ScoreImages;

public abstract class JointBase implements ProjectionBase {
  public final Map<Joint, Integer> myBaseJointMap = new HashMap<>();

  abstract JointProjection getJointProjection();

  @Override
  public final void add(ScoreImages myScoreImages) {
    ScoreJoint myScoreJoint = getJointProjection().project(myScoreImages);
    for (Joint myJoint : myScoreJoint.navigableMap.values())
      myBaseJointMap.put(myJoint, myBaseJointMap.containsKey(myJoint) ? myBaseJointMap.get(myJoint) + 1 : 1);
  }
}
