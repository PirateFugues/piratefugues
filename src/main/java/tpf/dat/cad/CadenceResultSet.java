// code by jph
package tpf.dat.cad;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.alpine.sonata.tri.Triad;

public class CadenceResultSet { // TODO TPF class design is extremely crappy
  private final Map<List<Triad>, Integer> map = new HashMap<>();

  public void addAll(Collection<List<Triad>> collection) {
    collection.forEach(this::add);
  }

  public void add(List<Triad> list) {
    if (!list.isEmpty())
      map.put(list, map.containsKey(list) ? map.get(list) + 1 : 1);
  }

  /** @return list sorted from most occurring cadence to least occurring */
  public List<List<Triad>> getLists() {
    List<List<Triad>> list = new ArrayList<>(map.keySet());
    Comparator<List<Triad>> comparator = new Comparator<>() {
      @Override
      public int compare(List<Triad> list1, List<Triad> list2) {
        int cmp = Integer.compare(map.get(list2), map.get(list1)); // reverse; highest occurence first
        if (cmp != 0)
          return cmp;
        return Integer.compare(list1.size(), list2.size()); // shortest list first
      }
    };
    Collections.sort(list, comparator);
    return list;
  }

  public void put(List<Triad> list, int myInt) {
    map.put(list, myInt);
  }

  public int get(List<Triad> list) {
    return map.get(list);
  }
}
