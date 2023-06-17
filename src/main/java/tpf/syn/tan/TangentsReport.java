// code by jph
package tpf.syn.tan;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.alpine.tensor.Scalars;

class TransitCount {
  final Tangents tangents;
  final int count;

  public TransitCount(Tangents tangents, int count) {
    this.tangents = tangents;
    this.count = count;
  }

  @Override
  public String toString() {
    return tangents.toString() + " " + count;
  }
}

public class TangentsReport {
  public final Map<Tangents, Long> map;
  public final List<TransitCount> list;

  public TangentsReport(TangentsBundle tangentsBundle) {
    map = tangentsBundle.collection.stream() //
        .flatMap(tangentsScore -> tangentsScore.map.entrySet().stream()) //
        .collect(Collectors.groupingBy(d -> d.getKey(), Collectors.counting()));
    list = map.entrySet().stream() //
        .map(e -> new TransitCount(e.getKey(), e.getValue().intValue())).collect(Collectors.toList());
  }

  public void toHtml() {
    Comparator<TransitCount> comparator = new Comparator<>() {
      @Override
      public int compare(TransitCount o1, TransitCount o2) {
        int cmp = Scalars.compare(o1.tangents.location, o2.tangents.location);
        if (cmp != 0)
          return cmp;
        return -Integer.compare(o1.count, o2.count);
      }
    };
    // myMap.entrySet().stream() //
    // .filter(e -> e.getKey().ivory_delta != null && e.getKey().ivory_delta == 0) //
    // .sorted(myComparator2).forEach(System.out::println);
    // TimSort
    list.stream() //
        .filter(tc -> tc.tangents.ivory_delta != null && tc.tangents.ivory_delta == 1) //
        .sorted(comparator) //
        .forEach(System.out::println);
  }
}
