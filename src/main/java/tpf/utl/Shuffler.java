// code by jph
package tpf.utl;

import java.util.ArrayList;
import java.util.List;

import eng.Voice;
import sys.mat.IntPermutations;
import tpf.dep.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.prj.BooleanProjection;
import tpf.prj.CrossingProjection;
import tpf.prj.ProjectionAttributes;
import tpf.prj.ScoreImages;

/** determines permutation of voices with the smallest crossing */
public enum Shuffler {
  ;
  private static final int IntPermutations_max = 6;

  public static int arrange(Score score, List<Integer> myResult) {
    int ticks = score.ticks();
    int voices = score.voices();
    int cmp = Integer.MAX_VALUE;
    int index = 0;
    if (voices < IntPermutations_max) {
      int count = 0;
      for (List<Integer> list : IntPermutations.get(voices)) {
        List<Voice> myVoices = new ArrayList<>();
        for (int myInt : list)
          myVoices.add(score.voices.get(myInt));
        ScoreImages scoreImages = new ScoreImages(score, ScoreArrays.create(myVoices, ticks), null);
        BooleanProjection booleanProjection = new CrossingProjection();
        booleanProjection.setAttributes(new ProjectionAttributes());
        booleanProjection.update(scoreImages);
        int value = booleanProjection.navigableMap.size();
        if (myResult != null)
          myResult.add(value);
        if (value < cmp) {
          cmp = value;
          index = count;
        }
        ++count;
      }
    }
    return index;
  }

  public static boolean arrange(Score score) {
    boolean myBoolean = false;
    int voices = score.voices();
    if (voices < IntPermutations_max) {
      int index = arrange(score, null);
      myBoolean = 0 < index;
      if (myBoolean) {
        List<Voice> myVoices = new ArrayList<>();
        for (int myInt : IntPermutations.get(voices).get(index))
          myVoices.add(score.voices.get(myInt));
        score.voices = myVoices;
        score.process.append("/permute");
      }
    }
    return myBoolean;
  }
}
