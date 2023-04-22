// code by jph
package tpf.eng.tri;

import java.util.HashMap;
import java.util.Map;

import tpf.eng.Harmony;
import tpf.eng.KeyMode;
import tpf.eng.Triad;
import tpf.eng.sca.KeySignature;

public class HarmonicType {
  private final Map<Triad, Integer> map = new HashMap<>();

  public HarmonicType(KeySignature keySignature, KeyMode keyMode) {
    for (Harmony harmony : Harmony.values()) {
      final int type = harmony.type();
      final int value = type;
      int pitch = keySignature.tonic() + keyMode.tonic + harmony.tonic();
      put(Triad.major(pitch), value);
      put(Triad.minor(pitch), value);
      put(Triad.diminished(pitch), value);
      put(Triad.majorSixth(pitch), value);
    }
    for (int type : new int[] { -1, 0, 1 }) {
      int pitch = keySignature.tonic() + keyMode.tonic + type * 7;
      put(Triad.diminishedSeventh(pitch), type); // why uppercase!?
    }
    for (int type : new int[] { -1, 0, 1, 2 }) {
      int pitch = keySignature.tonic() + keyMode.tonic + type * 7;
      put(Triad.augmented(pitch), type);
    }
  }

  private void put(Triad triad, int myInt) {
    if (map.containsKey(triad))
      throw new RuntimeException("duplicate triad");
    map.put(triad, myInt);
  }

  public Integer getType(Triad myTriad) {
    return map.get(myTriad);
  }
}
