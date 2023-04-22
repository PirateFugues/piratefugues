// code by jph
package tpf.utl;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class Distribution {
  public NavigableMap<Double, Integer> navigableMap = new TreeMap<>();
  private long sum = 0;

  public static Distribution createFrom(Map<Integer, Long> map) {
    Distribution distribution = new Distribution();
    long total = map.values().stream().mapToLong(myLong -> myLong).sum();
    new TreeMap<>(map).entrySet().stream().forEach(myEntry -> {
      distribution.navigableMap.put(distribution.sum / (double) total, myEntry.getKey());
      distribution.sum += myEntry.getValue();
    });
    if (distribution.sum != total)
      throw new RuntimeException("sum != total " + distribution.sum + " " + total);
    return distribution;
  }
}
