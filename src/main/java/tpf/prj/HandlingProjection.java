// code by jph
package tpf.prj;

import java.util.List;
import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint0;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import sys.mat.IntRange;

/** ensures that score can be played with two hands, each covering an interval of Joint.interval (usually 12)
 * does not depend on myTicks */
public class HandlingProjection extends BooleanProjection {
  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    ScoreArray scoreArray = scoreImages.scoreArray;
    final int voices = scoreArray.voices();
    List<IntRange> rangeList = projectionAttributes.getVoicePartition(voices);
    final int handling_threshold = projectionAttributes.handling_threshold;
    for (IntRange intRange : rangeList)
      if (2 < intRange.getWidth()) {
        ScoreJoint scoreJoint = new ScoreJoint0(scoreImages.scoreArray, beg, end, intRange);
        scoreJoint.reduce();
        for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
          List<Integer> list = entry.getValue().pitchPostSorted();
          int size = list.size();
          if (2 < size) {
            int lo = list.get(0);
            int hi = list.get(size - 1);
            int min = hi - lo; // assignment not relevant
            for (int split = 1; split < size; ++split) {
              // simply dynamic programming
              int cmp = Math.max(list.get(split - 1) - lo, hi - list.get(split));
              min = Math.min(min, cmp);
            }
            if (handling_threshold < min)
              addViolationAt(entry.getKey());
          }
        }
      }
  }

  @Override
  public char getChar() {
    return 'm';
  }
}
