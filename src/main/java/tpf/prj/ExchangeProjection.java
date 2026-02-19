// code by jph
package tpf.prj;

import java.util.Collection;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.prj.bol.ScoreImages;
import sys.mat.IntRange;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;

/** for now: exchange non-nada relations
 * 
 * future: also provide relations for rests */
public class ExchangeProjection extends ScoreEntryProjection<Collection<Relation>> {
  @Override
  protected void protected_update(ScoreImages scoreImages, int beg, int end) {
    IntRange intRange = new IntRange(beg, end);
    ScoreJoint scoreJoint = new ScoreJoint1(scoreImages.scoreArray, intRange);
    Order1DivBase order1DivBase = Conditioner.getInstance().getOrder1DivBase();
    for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
      int ticks = entry.getKey();
      int division = scoreImages.myScore.division.depthAt( //
          scoreImages.mapToScoreTicks(ticks));
      Joint myJoint = entry.getValue();
      for (int voice : IntRange.positive(myJoint.size()))
        if (myJoint.get(voice).nonNada()) {
          ScoreEntry scoreEntry = new ScoreEntry(ticks, voice);
          Joint mySub = Order1DivBase.reduceMod12SortJoint(myJoint.drop(voice));
          int voices = mySub.size() + 1;
          Collection<Relation> collection = order1DivBase //
              .superStream(division, new IntRange(voices, voices + 1), mySub) //
              .map(joint -> joint.stripStrict(mySub).get(0)) //
              .collect(Collectors.toSet());
          if (!collection.isEmpty())
            navigableMap.put(scoreEntry, collection);
        }
    }
  }

  @Override
  public int getInteger(ScoreEntry scoreEntry) {
    return navigableMap.containsKey(scoreEntry) ? navigableMap.get(scoreEntry).size() : 0;
  }
}
