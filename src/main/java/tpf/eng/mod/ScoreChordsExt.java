// code by jph
package tpf.eng.mod;

import ch.alpine.sonata.enc.utl.ScoreChords;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreNatur;

public enum ScoreChordsExt {
  ;
  public static ScoreChords updateCoverage(ScoreChords scoreChords, Score score) {
    int ticks_total = score.ticks();
    ScoreNatur scoreNatur = new ScoreNatur(ScoreJoint1.create(score.voices));
    scoreNatur.addFiguredBass(score);
    scoreChords.updateCoverage(score.keySignature, scoreNatur, ticks_total);
    return scoreChords;
  }
}
