// code by jph
package tpf.eng.sca;

import java.util.EnumMap;
import java.util.Map;

import eng.KeySignature;
import eng.Natur;
import eng.Scale;
import eng.Tone;
import eng.Triad;

/** helps to transpose triad notes while remaining within the triad */
public class TriadScale extends Scale {
  public static TriadScale createFrom(Triad triad, KeySignature keySignature) {
    Map<Natur, Tone> map = new EnumMap<>(Natur.class);
    for (Natur natur : triad.set)
      map.put(natur, keySignature.chromaticScale().getTone(natur.ordinal()));
    return new TriadScale(map);
  }

  private TriadScale(Map<Natur, Tone> map) {
    super(map);
  }
}
