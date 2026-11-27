// code by jph
package tpf.dat;

import ch.alpine.bridge.math.SI;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.Scalar;

public class TempoDatabase extends TagDatabase {
  private static TempoDatabase instance;

  public static TempoDatabase getInstance() {
    if (instance == null)
      instance = new TempoDatabase();
    return instance;
  }

  private TempoDatabase() {
  }

  public Scalar getTempo(Tag tag, Scalar myFloat) {
    checkHasRequest("get", tag);
    return containsKey(tag) //
        ? SI.PER_MINUTE.equipWithUnit(getFloat(tag, SI.PER_MINUTE.floatValue(myFloat)))
        : myFloat;
  }

  public void setTempo(Tag tag, Scalar myFloat) {
    checkHasRequest("set", tag);
    setProperty(tag, "" + SI.PER_MINUTE.floatValue(myFloat));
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
