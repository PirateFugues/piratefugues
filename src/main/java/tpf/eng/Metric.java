// code by jph
package tpf.eng;

import java.util.Arrays;
import java.util.List;

import tpf.eng.mus.Score;

public enum Metric {
  ;
  public static final List<Integer> quartersList = Arrays.asList( //
      1, 2, 3, 4, 6, 8, 12, 16, 24, 28, 30, 32, 48);
  public static final int measureMax = 192;
  public static final List<Integer> measuresList = Arrays.asList( //
      2, 3, 4, 5, 6, 8, 9, 10, 12, 16, 18, 20, 24, 30, 32, 36, 40, 48, 64, 72, 96, 112, 128, 144, measureMax);

  public static boolean canStretch(Score score, int factor) {
    return measuresList.contains(score.measure() * factor) //
        && quartersList.contains(score.quarter * factor);
  }

  public static String friendlyTime(double myDouble) {
    int seconds = (int) Math.ceil(myDouble);
    return String.format("%2d:%02d", seconds / 60, seconds % 60);
  }
}
