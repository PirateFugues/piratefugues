// code by jph
package tpf.eng.sca;

import java.util.EnumMap;
import java.util.Map;

import ch.alpine.tensor.ext.Integers;
import tpf.eng.Natur;
import tpf.eng.Tone;
import tpf.eng.dia.Hepta;

/** scale with complete {@link Natur} to {@link Tone} map */
public class DodecatonicScale extends Scale {
  protected static final int size = 12;

  DodecatonicScale(Map<Natur, Tone> myMap) {
    super(myMap);
    Integers.requireEquals(myMap.size(), size);
  }

  public static DodecatonicScale create(ChromaticScale myChromaticScale, Hepta myHepta) {
    Map<Natur, Tone> myMap = new EnumMap<>(myChromaticScale.map);
    myMap.putAll(myHepta.getNaturMap());
    return new DodecatonicScale(myMap);
  }
}
