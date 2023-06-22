// code by jph
package tpf.dat.cad;

import java.util.List;
import java.util.function.BiConsumer;

enum StaticHelper {
  ;
  /** @param biConsumer is invoked on all consecutive pairs
   * @param list */
  public static <T> void fold(BiConsumer<T, T> biConsumer, List<T> list) {
    if (!list.isEmpty()) {
      T prev = list.get(0);
      for (T next : list.subList(1, list.size()))
        biConsumer.accept(prev, prev = next); // bad style
    }
  }
}
