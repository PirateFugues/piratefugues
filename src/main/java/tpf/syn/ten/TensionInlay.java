// code by jph
package tpf.syn.ten;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

import ch.alpine.sonata.scr.Score;
import sys.dat.BivariateMap;
import sys.dat.MapComparator;

public class TensionInlay {
  public final int beg;
  public final int end;
  Set<Map<Integer, String>> set = new HashSet<>();
  private final List<TensionMap> list = new LinkedList<>();
  private int index = 0;
  // ---
  final TensionMap myCopy = new TensionMap();
  BivariateMap<Integer, String, Integer> bivariateMap = new BivariateMap<>(0);
  public Map<Integer, List<String>> maj = new HashMap<>();

  public TensionInlay(Score score, int beg, int end) {
    myCopy.map.putAll(score.triad.subMap(beg, end));
    this.beg = beg;
    this.end = end;
  }

  public void increment(Score score, int delta) {
    index = Math.floorMod(index + delta, list.size());
    score.triad.subMap(beg, end).clear();
    score.triad.putAll(list.get(index).map);
  }

  public void restore(Score score) {
    score.triad.subMap(beg, end).clear();
    score.triad.putAll(myCopy.map);
  }

  public String getIndexString() {
    return index + "(" + list.size() + ") " + list.get(index).string;
  }

  public void add(TensionMap myTensionMap) {
    // FIXME TPF
    // if (mySet.add(myTensionMap.myMap))
    // {
    // myList.add(myTensionMap);
    // for (Entry<Integer, String> myEntry : myTensionMap.myMap.entrySet())
    // myBivariateMap.put(myEntry.getKey(), myEntry.getValue(), myBivariateMap.get(myEntry.getKey(), myEntry.getValue()) + 1);
    // }
  }

  /** @return null if empty */
  public TensionInlay compile() {
    // remove submaps
    NavigableMap<Integer, Set<TensionMap>> navigableMap = new TreeMap<>();
    for (TensionMap tensionMap : list) {
      int key = tensionMap.map.size();
      if (!navigableMap.containsKey(key))
        navigableMap.put(key, new HashSet<>());
      navigableMap.get(key).add(tensionMap);
    }
    // ---
    // System.out.println("prev " + myList.size());
    list.clear();
    for (Entry<Integer, Set<TensionMap>> entry : navigableMap.entrySet()) {
      Iterator<TensionMap> iterator = entry.getValue().iterator();
      while (iterator.hasNext()) {
        TensionMap tensionMap = iterator.next();
        boolean removed = false;
        for (Set<TensionMap> set : navigableMap.tailMap(entry.getKey() + 1).values()) {
          for (TensionMap mySuper : set)
            if (mySuper.map.entrySet().containsAll(tensionMap.map.entrySet())) {
              // System.out.println("found");
              iterator.remove();
              removed = true;
              break;
            }
          if (removed)
            break;
        }
      }
      list.addAll(entry.getValue());
    }
    // ---
    // System.out.println("next " + myList.size());
    // ---
    for (int ticks : bivariateMap.keySet()) {
      Map<String, Integer> row = bivariateMap.getRowMap(ticks);
      List<String> list = new ArrayList<>(row.keySet());
      Collections.sort(list, MapComparator.integer(row));
      maj.put(ticks, list);
    }
    Collections.sort(list);
    Collections.reverse(list);
    return list.isEmpty() ? null : this;
  }
}
