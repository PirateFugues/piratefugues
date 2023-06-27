package tpf.eng.mod;

import eng.enc.utl.ScoreChords;
import eng.jnt.ScoreJoint1;
import eng.scr.Score;
import eng.utl.ScoreNatur;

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
