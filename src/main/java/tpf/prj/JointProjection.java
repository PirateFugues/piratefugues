// code by jph
package tpf.prj;

import eng.jnt.ScoreJoint;
import eng.prj.bol.ScoreImages;
import eng.prj.bol.TicksProjection;

public abstract class JointProjection extends TicksProjection<Integer> {
  public abstract ScoreJoint project(ScoreImages scoreImages, int beg, int end);

  public final ScoreJoint project(ScoreImages scoreImages) {
    return project(scoreImages, 0, scoreImages.scoreArray.ticks());
  }

  @Override
  public final boolean passValue(Integer myType) {
    return 0 < myType;
  }

  @Override
  public final int getInteger(int ticks) {
    return navigableMap.get(ticks);
  }
}
