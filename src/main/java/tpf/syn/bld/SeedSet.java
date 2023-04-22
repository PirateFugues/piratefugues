// code by jph
package tpf.syn.bld;

import java.util.Iterator;
import java.util.NavigableMap;
import java.util.TreeMap;

public class SeedSet implements Iterable<Seed> {
  private NavigableMap<Integer, Seed> navigableMap = new TreeMap<>();

  public Seed get(int ticks, int voice) {
    Seed mySeed = navigableMap.get(ticks);
    return mySeed != null && mySeed.scoreEntry.voice() == voice ? mySeed : null;
  }

  public void add(Seed seed) {
    navigableMap.put(seed.scoreEntry.ticks(), seed);
    maintain();
  }

  private void maintain() {
    int ordinal = -1;
    for (Seed seed : this)
      seed.ordinal = ++ordinal;
  }

  public boolean remove(int ticks) {
    boolean myBoolean = navigableMap.containsKey(ticks);
    navigableMap.remove(ticks);
    maintain();
    return myBoolean;
  }

  public void clear() {
    navigableMap.clear();
  }

  public boolean isEmpty() {
    return navigableMap.isEmpty();
  }

  public Seed first() {
    return navigableMap.firstEntry().getValue();
  }

  public Seed last() {
    return navigableMap.lastEntry().getValue();
  }

  public int size() {
    return navigableMap.size();
  }

  @Override
  public Iterator<Seed> iterator() {
    return navigableMap.values().iterator();
  }
}
