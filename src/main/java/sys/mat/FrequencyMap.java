// code by jph
package sys.mat;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum FrequencyMap {
  ;
  /** fast
   * 
   * @param stream
   * @return */
  public static <T> Map<T, Long> unsortedLong(Stream<T> stream) {
    return stream.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
  }

  /** fast
   * 
   * @param stream
   * @return */
  public static <T> NavigableMap<T, Long> sortedLong(Stream<T> stream) {
    return new TreeMap<>(unsortedLong(stream));
  }

  // slow
  static <T> NavigableMap<T, Integer> sortedInt(Stream<T> stream) {
    return stream.collect(Collectors.groupingBy( //
        Function.identity(), //
        () -> new TreeMap<>(), //
        Collectors.reducing(0, myInt -> 1, Integer::sum)));
  }
}
