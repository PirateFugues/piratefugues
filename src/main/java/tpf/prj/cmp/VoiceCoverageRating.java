// code by jph
package tpf.prj.cmp;

import ch.alpine.sonata.ScoreArray;
import sys.mat.IntRange;
import tpf.syn.Tower;

/** counts the number of ticks that are occupied with notes */
public class VoiceCoverageRating extends SimpleArrayRating {
  VoiceCoverageRating(Tower tower) {
    super(tower);
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    // int myInt = 0;
    // for (int voice : new IntRange(myScoreArray.voices()))
    // for (int ticks : new IntRange(myScoreArray.ticks()))
    // myInt += myScoreArray.getPitch(voice, ticks) == null ? 0 : 1;
    return static_evaluate(scoreArray);
  }

  public static int static_evaluate(ScoreArray scoreArray) {
    int myInt = 0;
    for (int voice : IntRange.positive(scoreArray.voices()))
      for (int ticks : IntRange.positive(scoreArray.ticks()))
        myInt += scoreArray.getPitch(voice, ticks) == null ? 0 : 1;
    return myInt;
  }
}
