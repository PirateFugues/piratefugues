// code by jph
package tpf.dat;

import java.util.Optional;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.scr.Score;

public class KeyModeDatabase extends TagDatabase {
  public static final KeyModeDatabase INSTANCE = new KeyModeDatabase();

  // ---
  private KeyModeDatabase() {
  }

  public Optional<KeyMode> getKeyMode(Tag tag, boolean check) {
    if (check)
      checkHasRequest("get", tag);
    if (containsKey(tag))
      try {
        return Optional.of(KeyMode.valueOf(getString(tag, null))); // null is not harmful since above assert: instance.containsKey(tag)
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    return Optional.empty();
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
    getKeyMode(tag, true).ifPresent(score::setKeyMode);
    // FIXME
    // score.isKeyModeValid = Objects.nonNull(score.keyMode());
    // if (!score.isKeyModeValid)
    // score.keyMode = KeyMode.Lydian; // unrealistic on purpose
  }

  @Override
  protected void failAction(Score score) {
    score.isKeyModeValid = false;
  }
}
