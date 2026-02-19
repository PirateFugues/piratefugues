// code by jph
package tpf.syn.sel;

import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import ch.alpine.tensor.pdf.RandomChoice;
import sys.mat.IntRange;
import tpf.prj.cmp.Rating;
import tpf.prj.cmp.RatingResult;
import tpf.syn.Tower;

/** complete collection of ScoreArrays in tower are considered
 * based on rating distribution and configurable weight */
abstract class ParetoSelector extends WeightedSelector {
  // @Override
  // public final int getFavorite(Tower myTower) {
  // int size = myTower.getFinalListSize();
  // int[] myInt = new int[size];
  // for (Entry<Rating, RatingResult> myEntry : myTower.myRatingMap.entrySet()) {
  // double weight = myWeights.get(myEntry.getKey());
  // RatingResult myRatingResult = myEntry.getValue();
  // for (int index : new IntRange(size)) { // from best to worst
  // int ordinal = myRatingResult.mapIndex[index]; // simplify
  // myInt[ordinal] += Math.round(myRatingResult.myDistribution.lower(index + 1) * weight * 1000);
  // }
  // }
  // // optimize simultaneously build the list by reusing the array myInt
  // int min = Integer.MAX_VALUE;
  // // Arrays.stream(myInt).min();
  // for (int index : new IntRange(size))
  // if (myInt[index] < min)
  // min = myInt[index];
  // List<Integer> myList = new ArrayList<>();
  // for (int index : new IntRange(size))
  // if (myInt[index] == min)
  // myList.add(index);
  // return myList.get(Manager.random.nextInt(myList.size()));
  // }
  @Override
  public final int getFavorite(Tower tower) {
    int size = tower.getFinalListSize();
    int[] myInt = new int[size];
    for (Entry<Rating, RatingResult> entry : tower.ratingMap.entrySet()) {
      double weight = weights.get(entry.getKey());
      RatingResult ratingResult = entry.getValue();
      for (int index : IntRange.positive(size)) { // from best to worst
        int ordinal = ratingResult.mapIndex[index]; // simplify
        myInt[ordinal] += Math.round(ratingResult.distribution.lowerKey(index + 1) * weight * 1000);
      }
    }
    // optimize simultaneously build the list by reusing the array myInt
    int min = Arrays.stream(myInt).min().orElse(Integer.MAX_VALUE);
    // FIXME TPF this produces empty lists quite frequently !?
    List<Integer> list = IntRange.positive(size).stream() //
        .filter(index -> myInt[index] == min) //
        .boxed() //
        .collect(Collectors.toList());
    return RandomChoice.of(list);
  }
}
