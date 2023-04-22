// code by jph
package tpf.utl.lin;

import java.util.LinkedList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

public class Bridges {
  public final int type; // for drawing
  public final int delta_ticks;
  public final int delta_ivory;
  // ticks -> { bridge }
  public final NavigableMap<Integer, List<Bridge>> navigableMap = new TreeMap<>();

  public Bridges(int type, int delta_ticks, int delta_ivory) {
    this.type = type;
    this.delta_ticks = delta_ticks;
    this.delta_ivory = delta_ivory;
  }

  public void put(int ticks, Bridge myBridge) {
    if (!navigableMap.containsKey(ticks))
      navigableMap.put(ticks, new LinkedList<>());
    navigableMap.get(ticks).add(myBridge);
  }
}
