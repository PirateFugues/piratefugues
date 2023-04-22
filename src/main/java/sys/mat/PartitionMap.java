// code by jph
package sys.mat;

import java.util.Collection;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

public class PartitionMap {
  /** @param collection of integers to partition
   * @param size number of buckets
   * @return */
  public static PartitionMap createFrom(Collection<Integer> collection, int size) {
    NavigableMap<Integer, Integer> navigableMap = FrequencyMap.sortedInt(collection.stream());
    // ---
    assert (!navigableMap.containsKey(0));
    int count = 0;
    int thres = 0;
    int bucket = 0;
    PartitionMap partitionMap = new PartitionMap();
    partitionMap.collection_size = collection.size();
    for (Entry<Integer, Integer> myEntry : navigableMap.entrySet()) {
      count += myEntry.getValue();
      if (thres < count) {
        partitionMap.navigableMap.put(myEntry.getKey(), ++bucket);
        thres = collection.size() * bucket / size;
      }
    }
    return partitionMap;
  }

  // ---
  public final NavigableMap<Integer, Integer> navigableMap = new TreeMap<>();
  private int collection_size; // just for info

  public PartitionMap() {
    navigableMap.put(0, 0); // entry guarantees getOrdinal(0)==0
  }

  /** @param myInt geq 0
   * @return */
  public int getOrdinal(int myInt) {
    return navigableMap.lowerEntry(myInt + 1).getValue();
  }

  @Override
  public String toString() {
    // the value set is 0, 1, 2, 3, ...
    // int count = 0;
    // for (int myInt : myNavigableMap.values()) {
    // if (myInt != count)
    // throw new RuntimeException("blub");
    // ++count;
    // }
    return "[" + collection_size + "] -> " + navigableMap.keySet().toString();
  }

  public int getCollectionSize() {
    return collection_size;
  }
}
