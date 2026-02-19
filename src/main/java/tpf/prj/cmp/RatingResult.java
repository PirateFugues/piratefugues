// code by jph
package tpf.prj.cmp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.sonata.ScoreArray;
import sys.dat.MapComparator;
import tpf.syn.Tower;

/** holds the numerical information for a single rating category */
public class RatingResult {
  private final Tower tower;
  public final Map<ScoreArray, Integer> mapEval; // final
  // ---
  /** time in ms to compute rating */
  public final long myLong;
  /** collection of ScoreArrays sorted from best to worst */
  public final List<ScoreArray> list;
  public final Map<ScoreArray, Integer> mapOrdinal = new HashMap<>(); // scoreArray -> rating_index
  /** monotonous function rating_index -> [0, ..., n-1]
   * useful for selector */
  public final NavigableMap<Integer, Integer> distribution = new TreeMap<>();
  /** myTower.myFinalList.get(mapIndex[0]) is the scoreArray with the highest ranking */
  public final int[] mapIndex; // rating_index -> tower_index
  // ---
  private final double minDouble;
  private final double maxDouble;
  private final double inverseInterval; // to prevent div by zero
  public int selection_beg = 0; // inclusive
  public int selection_end; // exclusive!
  public final int length;

  public RatingResult(final AbstractRating abstractRating) {
    this.tower = abstractRating.tower;
    long myLong = System.nanoTime();
    mapEval = abstractRating.evaluate();
    this.myLong = (System.nanoTime() - myLong) / 1000000L;
    // ---
    list = new ArrayList<>(mapEval.keySet());
    Collections.sort(list, MapComparator.integerReverse(mapEval));
    length = list.size();
    {
      int count = 0;
      int lastValue = Integer.MAX_VALUE;
      for (ScoreArray myScoreArray : list) {
        int myInt = mapEval.get(myScoreArray);
        mapOrdinal.put(myScoreArray, count);
        if (lastValue != myInt) {
          distribution.put(count, myInt);
          lastValue = myInt;
        }
        // ---
        ++count;
      }
    }
    if (0 == length) {
      minDouble = +1e4;
      maxDouble = -1e4;
    } else {
      maxDouble = distribution.firstEntry().getValue() + 1e-3;
      minDouble = distribution.lastEntry().getValue() - 1e-3;
    }
    inverseInterval = 1.0 / (maxDouble - minDouble);
    // ---
    {
      int count = 0;
      mapIndex = new int[length];
      // if (myMapOrdinal.size() != myTower.myFinalList.size())
      // new RuntimeException("size mismatch " + myMapOrdinal.size() + " != " + myTower.myFinalList.size()).printStackTrace();
      for (ScoreArray myScoreArray : tower.getFinalList()) {
        int myInt = mapOrdinal.get(myScoreArray);
        mapIndex[myInt] = count;
        ++count;
      }
    }
    // ---
    selection_end = length;
  }

  public boolean incrementSelectedIndex(int delta) {
    if (!tower.myFilter.isEmpty()) {
      int selected_index = mapOrdinal.get(tower.getSelectedArray());
      for (int c0 = 0; c0 < length; ++c0) {
        selected_index += length + delta;
        selected_index %= length;
        int tower_index = mapIndex[selected_index];
        if (tower.filtration[tower_index]) {
          tower.selected_index = tower.myFilter.indexOf(list.get(selected_index));
          if (tower.selected_index < 0)
            throw new RuntimeException("tower filtration is not in sync with filter structure");
          return true;
        }
      }
    }
    return false;
  }

  public void update(boolean[] myBoolean) {
    for (int index = 0; index < selection_beg; ++index)
      myBoolean[mapIndex[index]] = false;
    for (int index = selection_end; index < length; ++index)
      myBoolean[mapIndex[index]] = false;
  }

  public void selectAll() {
    selection_beg = 0;
    selection_end = length;
  }

  public int distribution_higherKey(int index) {
    Integer hi = distribution.higherKey(index);
    return hi == null ? length : hi;
  }

  public double getRatio(int value) {
    return (maxDouble - value) * inverseInterval;
  }
}
