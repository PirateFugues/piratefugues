// code by jph
package tpf.eng.sca;

import java.util.IntSummaryStatistics;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

import eng.ChromaticScale;
import eng.Hepta;
import eng.Natur;
import eng.QuintenZirkel;
import eng.Scale;
import eng.Tone;
import tpf.dep.Score;

public class Heptas {
//  public static ChromaticScale cover(final int type, Hepta myHepta) {
//    IntSummaryStatistics myIntSummaryStatistics = myHepta.getNaturMap().values().stream() //
//        .collect(Collectors.summarizingInt(QuintenZirkel::ordinalOf));
//    int bias = 4;
//    if (type + bias + 5 < myIntSummaryStatistics.getMax())
//      bias = 5;
//    int delta = myIntSummaryStatistics.getMin() - type + 6 - bias;
//    if (delta < 0)
//      bias = Math.max(0, bias + delta);
//    return new ChromaticScale(type, bias);
//  }

//  /** @param myHepta1
//   * @param myHepta2
//   * @return scale with 7 to 12 tones */
//  @Deprecated
//  static Scale blend(Hepta myHepta1, Hepta myHepta2) {
//    Map<Natur, Tone> myMap = myHepta1.getNaturMap();
//    for (Entry<Natur, Tone> myEntry : myHepta2.getNaturMap().entrySet()) {
//      Natur myNatur = myEntry.getKey();
//      if (myMap.containsKey(myNatur)) {
//        if (!myMap.get(myNatur).equals(myEntry.getValue()))
//          return null;
//      } else
//        myMap.put(myNatur, myEntry.getValue());
//    }
//    return new Scale(myMap);
//  }

//  public static NavigableMap<Integer, ChromaticScale> getCoverMap(Score myScore) {
//    NavigableMap<Integer, ChromaticScale> myNavigableMap = new TreeMap<>();
//    updateCoverMap(myScore, myNavigableMap);
//    return myNavigableMap;
//  }
//
//  public static void updateCoverMap(Score myScore, NavigableMap<Integer, ChromaticScale> myNavigableMap) {
//    myNavigableMap.clear();
//    int type = myScore.keySignature.type();
//    myNavigableMap.put(-1, myScore.keySignature.chromaticScale());
//    for (Entry<Integer, Hepta> myEntry : myScore.hepta.entrySet()) {
//      Hepta myHepta = myEntry.getValue();
//      myNavigableMap.put(myEntry.getKey(), Heptas.cover(type, myHepta));
//    }
//  }
}
