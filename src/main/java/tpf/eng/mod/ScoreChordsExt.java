package tpf.eng.mod;

import tpf.dep.Score;
import tpf.eng.mus.ScoreJoint1;
import tpf.eng.mus.ScoreNatur;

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
