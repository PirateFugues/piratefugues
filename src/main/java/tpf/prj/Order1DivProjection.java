// code by jph
package tpf.prj;

import java.util.Map;
import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;

/** order1 reduce mod12 sort */
public class Order1DivProjection extends JointProjection {
  @Override
  public ScoreJoint project(ScoreImages scoreImages, int beg, int end) {
    return Order1DivBase.project1Div(scoreImages, beg, end);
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
      Joint joint = entry.getValue();
      Map<Joint, Integer> divisionJoints = order1DivBase.getListJointMap( //
          division, joint.size());
      Integer myInteger = divisionJoints.get(joint);
      navigableMap.put(array_ticks, myInteger == null ? 0 : myInteger);
    }
  }

  @Override
  public boolean pass(int ticks) {
    return ticks == 0 //
        || super.pass(ticks); // TODO TPF explain this
  }
}
