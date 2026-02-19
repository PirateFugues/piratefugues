// code by jph
package tpf.prj.bas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import ch.alpine.sonata.Joint;
import sys.dat.PartitionMap;
import sys.mat.IntRange;

public class JointBaseSummary {
  private static final int partitions = 5;
  static final int voices_threshold = 7; // not elegant
  /** number of voices in joint -> (partition: frequency -> ordinal) */
  final List<PartitionMap> myPartitionMapList = new ArrayList<>();

  public JointBaseSummary(JointBase myJointBase) {
    Map<Joint, Integer> myBaseJointMap = myJointBase.baseJointMap;
    // ---
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(voices_threshold))
      myPartitionMapList.add(new PartitionMap());
    // only partition info
    Map<Integer, List<Integer>> myMap = new HashMap<>();
    for (Entry<Joint, Integer> myEntry : myBaseJointMap.entrySet()) {
      int voices = myEntry.getKey().size();
      if (!myMap.containsKey(voices))
        myMap.put(voices, new LinkedList<>());
      myMap.get(voices).add(myEntry.getValue());
    }
    for (Entry<Integer, List<Integer>> myEntry : myMap.entrySet()) {
      int voice = myEntry.getKey();
      if (voice < myPartitionMapList.size())
        myPartitionMapList.set(voice, PartitionMap.createFrom(myEntry.getValue(), partitions));
    }
  }

  public int myPartitionMapList_get_getOrdinal(int voice, int value) {
    return voice < myPartitionMapList.size() ? myPartitionMapList.get(voice).getOrdinal(value) : 0;
  }
}
