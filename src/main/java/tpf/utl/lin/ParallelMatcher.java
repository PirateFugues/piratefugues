// code by jph
package tpf.utl.lin;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import sys.mat.FrequencyMap;
import tpf.dat.Tag;
import tpf.eng.mus.Joint;
import tpf.eng.mus.Link;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;
import tpf.gui.TicksRange;
import tpf.prj.mat.ItemMatcher;

/** parallel perfect intervals
 * 
 * parallel diatonic fifths & octaves/unisons */
public class ParallelMatcher extends ItemMatcher {
  @Override
  protected void protected_visit(Tag myTag, Score myScore) {
    ScoreJoint myScoreJoint = new ScoreJoint1(myScore.voices);
    for (Entry<Integer, Joint> myEntry : myScoreJoint.navigableMap.entrySet()) {
      int ticks = myEntry.getKey();
      Joint myJoint = myEntry.getValue();
      Map<Integer, Long> myMap = FrequencyMap.unsortedLong( //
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
                reportMatch(ScoreEntry.ticksMark(ticks), delta + "+" + interval + "", new TicksRange(ticks - 1, ticks + 1));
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
