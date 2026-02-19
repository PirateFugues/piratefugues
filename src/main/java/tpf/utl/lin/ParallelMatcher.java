// code by jph
package tpf.utl.lin;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.red.Tally;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.prj.mat.ItemMatcher;

/** parallel perfect intervals
 * 
 * parallel diatonic fifths & octaves/unisons */
public class ParallelMatcher extends ItemMatcher {
  @Override
  protected void protected_visit(Tag tag, Score myScore) {
    ScoreJoint myScoreJoint = ScoreJoint1.create(myScore.voices);
    for (Entry<Integer, Joint> myEntry : myScoreJoint.navigableMap.entrySet()) {
      int ticks = myEntry.getKey();
      Joint myJoint = myEntry.getValue();
      Map<Integer, Long> myMap = Tally.of( //
          myJoint.stream() //
              .filter(myRelation -> myRelation.link.equals(Link.JUMP)) //
              .map(myRelation -> myRelation.integer1));
      for (Entry<Integer, Long> jump : myMap.entrySet()) {
        if (1 < jump.getValue()) {
          int interval = jump.getKey();
          List<Integer> myList = myJoint.stream() //
              .filter(myRelation -> //
              myRelation.link.equals(Link.JUMP) && //
                  myRelation.integer1 == interval) //
              .map(myRelation -> myRelation.integer0) //
              .collect(Collectors.toList());
          int count = 0;
          for (int prev : myList) {
            ++count;
            for (int next : myList.subList(count, myList.size())) {
              int delta = prev - next;
              boolean myBoolean = false;
              myBoolean |= Math.floorMod(delta, 12) == 0;
              myBoolean |= Math.floorMod(delta, 12) == 7;
              if (myBoolean) {
                reportMatch(ScoreEntry.ticksMark(ticks), delta + "+" + interval + "", new IntRange(ticks - 1, ticks + 1));
                break;
              }
            }
          }
        }
      }
      // ---
    }
  }

  @Override
  protected String protected_getTitle() {
    return "";
  }
}
