// code by jph
package tpf.prj.bas;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.sonata.hrm.ChordLookup;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.tri.Triad;
import sys.mat.IntRange;
import tpf.syn.mnt.Momentum;

public class MomentumBase implements ProjectionBase {
  // /** relevant for rating */
  // private static final int buckets = 5;
  // private PartitionMap myPartitionMap = new PartitionMap();
  // ---
  @Deprecated
  public static int max_sequence_length = 3; // TODO TPF
  final ChordLookup myChordLookup = new ChordLookup(Theory.uniform); // TODO TPF
  // ---
  public final NavigableMap<Momentum, Integer> myBaseMap = new TreeMap<>();

  @Override
  public void add(ScoreImages myScoreImages) {
    NavigableMap<Integer, Triad> myNavigableMap = myChordLookup.getTriadMap(myScoreImages.scoreArray, false);
    List<Triad> myList = new ArrayList<>(myNavigableMap.values());
    for (int count : IntRange.positive(Math.max(0, myList.size() - max_sequence_length))) {
      Momentum myMomentum = new Momentum(myList.subList(count, count + max_sequence_length));
      myBaseMap.put(myMomentum, myBaseMap.containsKey(myMomentum) ? myBaseMap.get(myMomentum) + 1 : 1);
    }
  }

  public int evaluate(List<Triad> myList) {
    int myInt = 0;
    for (int count : IntRange.positive(Math.max(0, myList.size() - max_sequence_length))) {
      Momentum myMomentum = new Momentum(myList.subList(count, count + max_sequence_length));
      myInt += 0; // TODO TPF myBaseMap.containsKey(myMomentum) ? myPartitionMap.getOrdinal(myBaseMap.get(myMomentum)) : 0;
    }
    return myInt;
  }
}
