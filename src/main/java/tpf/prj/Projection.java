// code by jph
package tpf.prj;

import tpf.eng.mus.PitchRange;
import tpf.prj.bas.Condition;

public abstract class Projection {
  /** ScoreModel is only required for {@link PitchingProjection} for access to {@link PitchRange},
   * and also {@link BoundingProjection},
   * but in the future all configurable parameters are handed via this mechanism. */
  protected ProjectionAttributes projectionAttributes = null;

  /** @param projectionAttributes */
  public void setAttributes(ProjectionAttributes projectionAttributes) {
    this.projectionAttributes = projectionAttributes;
  }

  /** when projection instance is used on different scores
   * use of this function helps to avoid errors
   * 
   * @param scoreImages */
  public abstract void update(ScoreImages scoreImages);

  /** @param scoreImages
   * @param beg is first index in myScoreImages.myScoreArray,
   * for instance myScoreImages.myScoreArray.getInteger(beg) is meaningful
   * @param end */
  public abstract void update(ScoreImages scoreImages, int beg, int end);

  public abstract boolean pass();

  public abstract boolean pass(int ticks);

  /** code style is bad but the success of method is guaranteed in static Condition code
   * 
   * @return */
  public final Condition getCondition() {
    final int length = "Projection".length();
    String string = getClass().getSimpleName();
    return Condition.valueOf(string.substring(0, string.length() - length)); // remove "Projection" from name
  }
}
