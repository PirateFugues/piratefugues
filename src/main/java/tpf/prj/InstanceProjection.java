// code by jph
package tpf.prj;

import ch.alpine.sonata.Natur;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.Triad;
import sys.mat.IntRange;

/** evaluates if all pitches are in score.chord coverage */
public class InstanceProjection extends BooleanProjection {
  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    for (int ticks : new IntRange(beg, end)) {
      final int score_ticks = scoreImages.mapToScoreTicks(ticks);
      Triad triad = scoreImages.myScore.triad.get(score_ticks);
      if (triad != null) {
        Chord chord = Theory.uniform.getChord(triad);
        boolean myBoolean = true;
        for (int voice : IntRange.positive(scoreImages.scoreArray.voices())) {
          Integer myInteger = scoreImages.scoreArray.getInteger(voice, ticks);
          if (myInteger != null)
            myBoolean &= chord.covering().contains(Natur.fromPitch(myInteger));
        }
        if (!myBoolean)
          addViolationAt(ticks);
      }
    }
  }

  @Override
  public char getChar() {
    return '\u00A2'; // i 0129= 01D0= 020B= 0457=
  }
}
