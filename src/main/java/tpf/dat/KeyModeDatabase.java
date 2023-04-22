// code by jph
package tpf.dat;

import java.util.Objects;

import tpf.enc.Encoding;
import tpf.eng.KeyMode;
import tpf.eng.mus.Score;

public class KeyModeDatabase extends TagDatabase {
  public static final KeyModeDatabase INSTANCE = new KeyModeDatabase();

  // ---
  private KeyModeDatabase() {
  }

  public KeyMode getKeyMode(Tag tag, boolean check) {
    if (check)
      checkHasRequest("get", tag);
    if (containsKey(tag))
      try {
        return KeyMode.valueOf(getString(tag, null)); // null is not harmful since above assert: instance.containsKey(myTag)
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    return null;
  }

  public void setKeyMode(Tag tag, KeyMode keyMode) {
    checkHasRequest("set", tag);
    setProperty(tag, keyMode.toString());
  }

  @Override
  protected boolean hasRequest(Encoding encoding) {
    return encoding.hasKeyModeDatabaseRequest();
  }

  @Override
  protected void queryAction(Tag tag, Score score) {
    score.keyMode = getKeyMode(tag, true);
    score.isKeyModeValid = Objects.nonNull(score.keyMode);
    if (!score.isKeyModeValid)
      score.keyMode = KeyMode.Lydian; // unrealistic on purpose
  }

  @Override
  protected void failAction(Score score) {
    score.isKeyModeValid = false;
  }
}
