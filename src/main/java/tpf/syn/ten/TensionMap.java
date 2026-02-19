// code by jph
package tpf.syn.ten;

import java.util.HashMap;
import java.util.Map;

import ch.alpine.sonata.tri.ChordTranslator;
import ch.alpine.sonata.tri.Triad;

public class TensionMap implements Comparable<TensionMap> {
  public static TensionMap from(Map<Integer, String> map, ChordTranslator chordTranslator, String string, int compare) {
    TensionMap tensionMap = new TensionMap();
    // FIXME TPF
    // for (Entry<Integer, String> myEntry : myMap.entrySet())
    // myTensionMap.myMap.put(myEntry.getKey(), myChordTranslator.translate(myEntry.getValue()));
    tensionMap.string = string;
    tensionMap.compare = compare;
    return tensionMap;
  }

  // ---
  /** absolute insertions for chord map of specific score */
  public final Map<Integer, Triad> map = new HashMap<>(); // does not have to be sorted
  /** description */
  public String string = "";
  public int compare;

  @Override
  public int compareTo(TensionMap tensionMap) {
    return Integer.compare(compare, tensionMap.compare);
  }
}
