// code by jph
package tpf.dat;

import tpf.enc.Encoding;
import tpf.eng.mus.Score;

public class TempoDatabase extends TagDatabase {
  private static TempoDatabase instance;

  public static TempoDatabase getInstance() {
    if (instance == null)
      instance = new TempoDatabase();
    return instance;
  }

  private TempoDatabase() {
  }

  public float getTempo(Tag tag, float myFloat) {
    checkHasRequest("get", tag);
    return containsKey(tag) ? getFloat(tag, myFloat) : myFloat;
  }

  public void setTempo(Tag tag, float myFloat) {
    checkHasRequest("set", tag);
    setProperty(tag, "" + myFloat);
  }

  @Override
  protected boolean hasRequest(Encoding encoding) {
    return encoding.hasTempoDatabaseRequest();
  }

  @Override
  protected void queryAction(Tag tag, Score score) {
    score.bpm = getTempo(tag, score.bpm == null ? Score.bpm_fallback : score.bpm);
  }

  @Override
  public void failAction(Score score) {
    if (score.bpm == null)
      score.bpm = Score.bpm_fallback;
  }
}
