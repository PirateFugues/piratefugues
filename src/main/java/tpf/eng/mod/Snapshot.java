// code by jph
package tpf.eng.mod;

import ch.alpine.sonata.ScoreArray;

/** typically the snapshot holds the information of the score at the last time no tower was installed */
public class Snapshot {
  public final ScoreArray scoreArray;

  public Snapshot(ScoreArray myScoreArray) {
    this.scoreArray = myScoreArray;
  }

  public boolean hasFreeAt(int ticks) {
    return ticks < scoreArray.ticks() ? scoreArray.hasFreeAt(ticks) : false;
  }
}
