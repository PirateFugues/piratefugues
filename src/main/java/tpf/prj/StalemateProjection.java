// code by jph
package tpf.prj;

import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.prj.bol.ScoreImages;
import sys.mat.IntRange;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;

/** checks if transition per voice can be swapped */
public class StalemateProjection extends ScoreEntryProjection<Boolean> {
  // TODO TPF this is redundant to exchangeProjection
  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    IntRange intRange = new IntRange(beg, end);
    Order1DivBase order1DivBase = Conditioner.getInstance().getOrder1DivBase();
    ScoreJoint scoreJoint = new ScoreJoint1(scoreImages.scoreArray, intRange);
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
      int ticks = entry.getKey();
      int division = scoreImages.myScore.division.depthAt( //
          scoreImages.mapToScoreTicks(ticks));
      Joint joint = entry.getValue();
      for (int voice : IntRange.positive(joint.size()))
        if (joint.get(voice).nonNada()) {
          Joint mySub = Order1DivBase.reduceMod12SortJoint(joint.drop(voice));
          int voices = mySub.size() + 1; // this should be constant inside this loop
          boolean myBoolean = !order1DivBase.isContained(division, new IntRange(voices, voices + 1), mySub);
          if (myBoolean) {
            ScoreEntry scoreEntry = new ScoreEntry(ticks, voice);
            navigableMap.put(scoreEntry, false);
          }
        }
    }
  }

  @Override
  public int getInteger(ScoreEntry scoreEntry) {
    throw new RuntimeException();
  }
}
