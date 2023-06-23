// code by jph
package tpf.gui;

import java.util.Optional;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.tensor.RationalScalar;
import sys.mat.IntRange;
import tpf.dep.Score;

public class MeasureCounter {
  /** number of ticks per measure */
  final int measure;
  /** non-negative */
  int ticks_zero;

  public static MeasureCounter createFor(Score score) {
    return new MeasureCounter(score.division.measure, score.entry());
  }

  public MeasureCounter(int measure, Optional<Integer> entry) {
    this.measure = measure;
    if (entry.isPresent()) {
      ticks_zero = (entry.get() + measure / 2);
      ticks_zero /= measure;
      ticks_zero *= measure;
    } else
      ticks_zero = 0;
  }

  public void shiftBy(int ticks) {
    ticks_zero += ticks;
  }

  public void setTraditional(boolean myBoolean) {
    if (myBoolean)
      shiftBy(-measure);
  }

  public int measureOf(int ticks) {
    return Math.floorDiv(ticks - ticks_zero, measure);
  }

  public int ticksOfMeasure(int count) {
    return count * measure + ticks_zero;
  }

  public String locationString(int ticks) {
    int mea = measureOf(ticks);
    int sub = Math.floorMod(ticks, measure);
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append("measure " + mea);
    if (0 < sub)
      stringBuilder.append(" at " + RationalScalar.of(sub, measure));
    return stringBuilder.toString();
  }

  public String textLocation(int ticks) {
    return "m. " + FriendlyFormat.toHighSchoolString(RationalScalar.of(ticks, measure));
  }

  public String textInterval(IntRange ticksRange) {
    return "from " + textLocation(ticksRange.min()) + " to " + textLocation(ticksRange.max());
  }
}
