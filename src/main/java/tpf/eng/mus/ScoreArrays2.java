package tpf.eng.mus;

import eng.ScoreArray;
import eng.jnt.ScoreArrays;
import tpf.dep.Score;

public enum ScoreArrays2 {
  ;
  /** @param score
   * @return */
  public static ScoreArray create(Score score) {
    return ScoreArrays.create(score.voices, score.ticks());
  }
}
