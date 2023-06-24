// code by jph
package tpf.eng.mus;

import java.util.Map;
import java.util.stream.Collectors;

import eng.Joint;
import eng.ScoreArray;
import sys.mat.IntRange;

public class ScoreJoint0 extends ScoreJoint {
  public ScoreJoint0(ScoreArray scoreArray, int beg, int end) {
    this(scoreArray, beg, end, IntRange.positive(scoreArray.voices()));
  }

  public ScoreJoint0(ScoreArray scoreArray, int beg, int end, IntRange myIntRange) {
    for (int ticks : scoreArray.getHits(beg, end, myIntRange))
      navigableMap.put(ticks, new Joint(myIntRange.stream() //
          .mapToObj(voice -> scoreArray.getRelation0(voice, ticks))));
  }

  /** reduce first before calling getPitchMap
   * 
   * @return */
  public Map<Integer, Integer> getPitchMap() {
    // TODO TPF this is simply the frequency/occurrence of all pitches
    return navigableMap.values().stream() //
        .flatMap(Joint::stream) //
        .collect(Collectors.groupingBy( //
            myRelation -> myRelation.integer0, //
            Collectors.reducing(0, e -> 1, Integer::sum)));
  }
}
