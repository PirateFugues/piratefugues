// code by jph
package tpf.prj.cmp;

import eng.ScoreArray;
import sys.mat.IntRange;
import sys.mat.Ratio;
import tpf.syn.Tower;

/** The pitch level corresponds to the average of the pitches in a {@link ScoreArray}.
 * When only a few voices are assigned the pitch level rating influences the outcome more than {@link PitchrangeRating}. */
class PitchlevelRating extends SimpleArrayRating {
  PitchlevelRating(Tower tower) {
    super(tower);
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    Ratio ratio = new Ratio();
    for (int voice : IntRange.positive(scoreArray.voices()))
      for (int ticks : IntRange.positive(scoreArray.ticks())) {
        Integer myInteger = scoreArray.getInteger(voice, ticks);
        if (myInteger != null) {
          ratio.num += myInteger;
          ++ratio.den;
        }
      }
    return ratio.den == 0 ? 0 : (int) Math.round(3 * ratio.toDouble()); // magic constant 3 increases resolution
  }
}
