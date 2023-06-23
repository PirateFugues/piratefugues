// code by jph
package tpf.prj.cmp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import sys.mat.IntRange;
import tpf.syn.Tower;

public class RatingCorrelation {
  /** [[1], [x, 1], [y, z, 1], ...] */
  private final List<List<Double>> myTriangle = new ArrayList<>();

  public RatingCorrelation(Tower tower) {
    final int size = tower.getFinalListSize();
    final double offset = (size - 1) * 0.5;
    final double scale = Math.sqrt(3) / (Math.sqrt(size) * Math.sqrt(size * size - 1) * 0.5);
    // scale = 1 / scale;
    List<List<Double>> myVector = new ArrayList<>();
    for (RatingResult ratingResult : tower.ratingMap.values()) {
      final Double[] myDouble = new Double[size];
      for (int index : IntRange.positive(size)) { // from best to worst
        int ordinal = ratingResult.mapIndex[index]; // simplify
        myDouble[ordinal] = (index - offset) * scale;
      }
      double sum = 0;
      double var = size == 0 ? 1 : 0;
      for (int count : IntRange.positive(size)) {
        sum += myDouble[count];
        var += myDouble[count] * myDouble[count]; // self correlation
      }
      if (1e-3 < Math.abs(sum) || 1e-3 < Math.abs(var - 1))
        throw new RuntimeException(sum + " " + var);
      // ---
      int ordinal = myVector.size();
      myVector.add(Arrays.asList(myDouble));
      Double[] myEntry = new Double[ordinal + 1];
      for (int count : IntRange.positive(ordinal + 1)) {
        int index = 0;
        myEntry[count] = 0.;
        for (double value : myDouble) { // myVector.get(ordinal)) {
          myEntry[count] += value * myVector.get(count).get(index);
          ++index;
        }
      }
      myTriangle.add(Arrays.asList(myEntry));
    }
    // RatingStatics.log(myTower, myTriangle);
  }

  private double get(int x, int y) {
    return x < y ? myTriangle.get(y).get(x) : myTriangle.get(x).get(y);
  }

  /** @param ordinal of rating
   * @return number on a scale from 0 to 1. a rating is totally independent if value is 0. */
  public double independence(int ordinal) {
    double max = 0;
    for (int index : IntRange.positive(myTriangle.size()))
      if (index != ordinal)
        max = Math.max(max, Math.abs(get(ordinal, index)));
    return 1 - max;
  }

  public String getReport(final int ordinal) {
    StringBuilder stringBuilder = new StringBuilder();
    List<Rating> list = Arrays.asList(Rating.values());
    Collections.sort(list, new Comparator<Rating>() {
      @Override
      public int compare(Rating rating1, Rating rating2) {
        return Double.compare(get(ordinal, rating2.ordinal()), get(ordinal, rating1.ordinal()));
      }
    });
    for (Rating rating : list)
      stringBuilder.append(String.format("%s %.3f\n", rating.toString(), get(ordinal, rating.ordinal())));
    return stringBuilder.toString();
  }
}
