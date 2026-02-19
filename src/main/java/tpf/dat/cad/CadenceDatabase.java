// code by jph
package tpf.dat.cad;

import java.io.Serializable;
import java.util.EnumMap;
import java.util.Map;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.scr.Score;

public class CadenceDatabase implements Serializable {
  /** complete map of {@link KeyMode}s */
  final Map<KeyMode, CadenceSheaf> map = new EnumMap<>(KeyMode.class);

  CadenceDatabase() {
    for (KeyMode keyMode : KeyMode.values())
      map.put(keyMode, new CadenceSheaf(keyMode));
  }

  boolean feed(Score score) {
    boolean myBoolean = score.isKeyModeValid;
    if (myBoolean)
      of(score.keyMode()).feed(score);
    return myBoolean;
  }

  public CadenceSheaf of(KeyMode keyMode) {
    return map.get(keyMode);
  }
}
