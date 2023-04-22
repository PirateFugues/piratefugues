// code by jph
package sys.mat;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;

public enum MapOperations {
  ;
  public static <T> void translate(Map<Integer, T> mySrc, int offset, Map<Integer, T> myDst) {
    for (Entry<Integer, T> myEntry : mySrc.entrySet())
      myDst.put(myEntry.getKey() + offset, myEntry.getValue());
  }

  public static <T> void translate(Map<Integer, T> myMap, int offset) {
    Map<Integer, T> myBuffer = new HashMap<>(myMap);
    myMap.clear();
    translate(myBuffer, offset, myMap);
  }

  public static <T> void scaleMap(NavigableMap<Integer, T> navigableMap, int factor) {
    Map<Integer, T> map = new HashMap<>();
    for (Entry<Integer, T> entry : navigableMap.entrySet())
      map.put(factor * entry.getKey(), entry.getValue());
    navigableMap.clear();
    navigableMap.putAll(map);
  }

  public static <T> void scaleMapSafe(NavigableMap<Integer, T> navigableMap, int div) {
    Map<Integer, T> map = new HashMap<>();
    for (Entry<Integer, T> entry : navigableMap.entrySet())
      map.put(Math.floorDiv(entry.getKey(), div), entry.getValue());
    navigableMap.clear();
    navigableMap.putAll(map);
  }
}
