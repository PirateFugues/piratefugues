// code by jph
package tpf.syn.trc;

import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Stack;
import java.util.TreeMap;
import java.util.stream.IntStream;

import sys.mat.IntRange;
import tpf.eng.mus.Joint;
import tpf.eng.mus.Relation;
import tpf.eng.mus.ScoreArray;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;

public class TrackingUtils {
  /** @param scoreArray construct if necessary see {@link TrackingRating}
   * @param max_sequence_length
   * @return */
  public static NavigableMap<ScoreEntry, TrackingCurve> project(ScoreArray scoreArray, final int max_sequence_length) {
    return project( //
        new ScoreJoint1(scoreArray, 0, scoreArray.ticks()), //
        scoreArray.voices(), max_sequence_length);
  }

  // TODO TPF a bit too complicated much simpler algorithm is on voice.flatMap
  public static NavigableMap<ScoreEntry, TrackingCurve> project(ScoreJoint scoreJoint, int voices, final int max_sequence_length) {
    final int maxinterrupt = 3 * (max_sequence_length - 1); // magic constant
    NavigableMap<ScoreEntry, TrackingCurve> navigableMap = new TreeMap<>();
    for (int voice : new IntRange(voices)) {
      List<Integer> list = new LinkedList<>(); // contains absolute pitch
      Stack<Integer> hold = new Stack<>(); // aggregates interruptions
      boolean isDirty = false;
      for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
        int ticks = entry.getKey();
        Joint joint = entry.getValue();
        Relation relation = joint.get(voice);
        switch (relation.link) {
        case HOLD:
          if (!hold.isEmpty())
            hold.push(hold.pop() + 1);
          break;
        case NADA:
        case KILL:
          list.clear();
          hold.clear();
          break;
        case LIVE:
          list.add(relation.integer0);
          hold.push(0);
          isDirty = true;
          break;
        case JUMP:
          list.add(relation.integer0 + relation.integer1);
          hold.push(0);
          isDirty = true;
          break;
        }
        int cumsum = hold.stream().reduce(Integer::sum).orElse(0);
        // if (myHold.size() != myList.size())
        // System.out.println(" "+myHold.size()+" "+myList.size());
        if (maxinterrupt < cumsum) {
          list.remove(0);
          hold.remove(0);
        }
        if (isDirty && 1 < list.size()) {
          navigableMap.put(new ScoreEntry(ticks, voice), new TrackingCurve(list));
          if (list.size() == max_sequence_length) {
            list.remove(0);
            hold.remove(0);
          }
        }
        isDirty = false;
      }
    }
    return navigableMap;
  }

  /** @param scoreArray for instance myScoreModel.mySnapshot.myScoreArray
   * @param ticks_offset
   * @return */
  public static ScoreArray getPrelude(final ScoreArray scoreArray, final int ticks_offset) {
    synchronized (scoreArray) {
      final int voices = scoreArray.voices();
      int ticks_start = IntStream.range(0, voices) //
          .map(voice -> scoreArray.ticksOfNoteBack(voice, ticks_offset, 7)) // max length tracking curve - 1
          .min().orElse(0);
      return scoreArray.extract(ticks_start, ticks_offset);
    }
  }
}
