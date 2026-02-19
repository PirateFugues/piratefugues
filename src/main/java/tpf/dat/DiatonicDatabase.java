// code by jph
package tpf.dat;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.scr.Score;

public class DiatonicDatabase extends TagDatabase {
  private static DiatonicDatabase instance;

  public static DiatonicDatabase getInstance() {
    if (instance == null)
      instance = new DiatonicDatabase();
    return instance;
  }

  private DiatonicDatabase() {
  }

  public boolean getDiatonicPrecision(Tag tag) {
    checkHasRequest("get", tag);
    return containsKey(tag) ? getBoolean(tag, false) : false;
  }

  public void setDiatonicPrecision(Tag tag, boolean myBoolean) {
    checkHasRequest("get", tag);
    setProperty(tag, "" + myBoolean);
  }

  @Override
  protected boolean hasRequest(Encoding encoding) {
    return !encoding.hasDiatonicPrecision();
  }

  @Override
  protected void queryAction(Tag tag, Score score) {
    score.hasDiatonicPrecision = getDiatonicPrecision(tag);
  }

  @Override
  public void failAction(Score score) {
    score.hasDiatonicPrecision = false;
  }
}
