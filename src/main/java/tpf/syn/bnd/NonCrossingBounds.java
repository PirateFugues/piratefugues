// code by jph
package tpf.syn.bnd;

import ch.alpine.sonata.PitchRange;
import tpf.eng.mod.ScoreModel;
import tpf.prj.StaticProjection;
import tpf.prj.bas.Condition;
import tpf.syn.bld.ConditionBuilder;

public class NonCrossingBounds extends PitchBounds {
  final ScoreModel scoreModel;
  final ConditionBuilder conditionBuilder;

  public NonCrossingBounds(ScoreModel scoreModel, ConditionBuilder conditionBuilder) {
    this.scoreModel = scoreModel;
    this.conditionBuilder = conditionBuilder;
  }

  @Override
  public PitchRange getRange(int voice, int ticks) {
    if (conditionBuilder.conditionSet.contains(Condition.Crossing))
      return StaticProjection.getNonCrossing(scoreModel.snapshot.scoreArray, scoreModel.projectionAttributes, voice, ticks);
    return completeRange;
  }
}
