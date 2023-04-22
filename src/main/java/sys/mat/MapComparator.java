// code by jph
package sys.mat;

import java.util.Comparator;
import java.util.Map;

public enum MapComparator {
  ;
  public static <T> Comparator<T> integer(final Map<T, Integer> myMap) {
    return new Comparator<>() {
      @Override
      public int compare(T myType1, T myType2) {
        return Integer.compare(myMap.get(myType1), myMap.get(myType2));
      }
    };
  }

  public static <T> Comparator<T> integerReverse(final Map<T, Integer> myMap) {
    return new Comparator<>() {
      @Override
      public int compare(T myType1, T myType2) {
        if (!myMap.containsKey(myType1))
          throw new RuntimeException("!contained " + myType1);
        if (!myMap.containsKey(myType2))
          throw new RuntimeException("!contained " + myType2);
        return Integer.compare(myMap.get(myType2), myMap.get(myType1));
      }
    };
  }

  public static <T> Comparator<T> doubleReverse(final Map<T, Double> myMap) {
    return new Comparator<>() {
      @Override
      public int compare(T myType1, T myType2) {
        return Double.compare(myMap.get(myType2), myMap.get(myType1));
      }
    };
  }
}
