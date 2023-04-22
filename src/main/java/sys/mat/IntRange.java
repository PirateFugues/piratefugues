// code by jph
package sys.mat;

import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class IntRange implements Comparable<IntRange>, Iterable<Integer>, Serializable {
  public static final IntRange COVER_ALL = new IntRange(Integer.MIN_VALUE, Integer.MAX_VALUE);
  // ---
  /** inclusive */
  public final int min;
  /** exclusive */
  public final int max;

  public IntRange(int max) {
    this(0, max);
  }

  public IntRange(int min, int max) {
    assert min <= max;
    if (max < min)
      throw new RuntimeException("min=" + min + " gt max=" + max);
    this.min = min;
    this.max = max;
  }

  /** any subclass has to override create(...)
   * 
   * @param min
   * @param max
   * @return */
  @SuppressWarnings("unchecked")
  protected <T extends IntRange> T create(int min, int max) {
    return (T) new IntRange(min, max);
  }

  public final <T extends IntRange> T withMin(int min) {
    return create(min, max);
  }

  public final <T extends IntRange> T withMax(int max) {
    return create(min, max);
  }

  /** @param value
   * @return min <= value && value < max */
  public final boolean contains(int value) {
    return min <= value //
        && value < max;
  }

  public final int getWidth() {
    return max - min;
  }

  public final boolean isEmpty() {
    return getWidth() == 0;
  }

  public final boolean nonEmpty() {
    return !isEmpty();
  }

  public final int distanceFrom(int value) {
    if (max - 1 < value)
      return value - max + 1;
    if (value < min)
      return min - value;
    return 0;
  }

  /** @param value
   * @return Math.min(Math.max(min, value), max) */
  final int getMinMax(int value) {
    if (value < min)
      return min;
    return max < value ? max : value;
  }

  public final int getMinMax2(int value) {
    if (isEmpty())
      throw new RuntimeException("empty");
    if (value < min)
      return min;
    int last = max - 1;
    return last < value ? last : value;
  }

  public final <Type extends IntRange> Type translate(int delta) {
    return create(min + delta, max + delta);
  }

  public final <Type extends IntRange> Type shear(int delta_min, int delta_max) {
    return create(min + delta_min, max + delta_max);
  }

  public final <Type extends IntRange> Type intersect(IntRange intRange) {
    return intersect(intRange.min, intRange.max);
  }

  public final <Type extends IntRange> Type intersect(int _min, int _max) {
    _min = Math.max(_min, min);
    _max = Math.min(_max, max);
    return _min <= _max ? create(_min, _max) : create(min, min);
  }

  /** @param intRange
   * @return smallest interval covering this and myIntRange */
  public final <Type extends IntRange> Type cover(IntRange intRange) {
    return create(Math.min(min, intRange.min), Math.max(max, intRange.max));
  }

  /** only unions of intervals that overlap constitute a new interval
   * 
   * @param intRange
   * @return */
  public final boolean isUnionable(IntRange intRange) {
    return !intersect(intRange).isEmpty() || min == intRange.max || max == intRange.min;
  }

  public final <Type extends IntRange> Type union(IntRange intRange) {
    if (!isUnionable(intRange))
      throw new RuntimeException(this + " union " + intRange);
    return cover(intRange);
  }

  public SortedSet<Integer> capSet(SortedSet<Integer> mySortedSet) {
    return mySortedSet.subSet(min, max);
  }

  public <Type> SortedMap<Integer, Type> capMap(SortedMap<Integer, Type> sortedMap) {
    return sortedMap.subMap(min, max);
  }

  public IntStream stream() {
    return IntStream.range(min, max);
  }

  /** @return {@link RandomAccess} */
  public List<Integer> toList() {
    return stream().boxed().collect(Collectors.toList());
  }

  @Override
  public final int compareTo(IntRange intRange) {
    int cmp = Integer.compare(min, intRange.min);
    return cmp != 0 ? cmp : Integer.compare(max, intRange.max);
  }

  @Override
  public final Iterator<Integer> iterator() {
    return new Iterator<>() {
      int count = min;

      @Override
      public boolean hasNext() {
        return count < max;
      }

      @Override
      public Integer next() {
        return count++;
      }
    };
  }

  public final Iterable<Integer> reversed() {
    return new Iterable<>() {
      @Override
      public Iterator<Integer> iterator() {
        return new Iterator<>() {
          int count = max;

          @Override
          public boolean hasNext() {
            return min < count;
          }

          @Override
          public Integer next() {
            return --count;
          }
        };
      }
    };
  }

  @Override
  public final String toString() {
    return String.format("[%d,%d)", min, max);
  }

  @Override
  public final boolean equals(Object object) {
    IntRange intRange = (IntRange) object;
    return min == intRange.min && max == intRange.max;
  }

  @Override
  public final int hashCode() {
    return Objects.hash(min, max);
  }

  public IntRange getMaxInclusive() {
    return new IntRange(min, max + 1);
  }
}
