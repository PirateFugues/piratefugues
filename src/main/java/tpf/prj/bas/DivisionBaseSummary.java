// code by jph
package tpf.prj.bas;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.sonata.Joint;
import sys.dat.PartitionMap;

public class DivisionBaseSummary {
  /** division -> [ number of voices in joint -> (partition: frequency -> ordinal) ]
   * used for statistics, and voice1div render */
  private final NavigableMap<DivTuple, PartitionMap> myPartitionMapList = new TreeMap<>();
  DivisionBase myDivisionBase;

  public DivisionBaseSummary(DivisionBase myDivisionBase) {
    this.myDivisionBase = myDivisionBase;
    final int partitions = myDivisionBase.getNumberOfPartitions();
    for (Entry<DivTuple, Map<Joint, Integer>> myDivEntry : myDivisionBase.myDivisionList.entrySet()) {
      DivTuple myDivTuple = myDivEntry.getKey();
      Map<Joint, Integer> myJointMap = myDivEntry.getValue();
      Map<Integer, List<Integer>> myMap = new HashMap<>();
      for (Entry<Joint, Integer> myEntry : myJointMap.entrySet()) {
        int voices = myEntry.getKey().size();
        if (!myMap.containsKey(voices))
          myMap.put(voices, new LinkedList<>());
        myMap.get(voices).add(myEntry.getValue());
      }
      myPartitionMapList.put(myDivTuple, PartitionMap.createFrom(myJointMap.values(), partitions));
    }
  }

  public PartitionMap getPartitionMap(int division_in, int voice) {
    int division = myDivisionBase.routeDivision(division_in);
    DivTuple myDivTuple = new DivTuple(division, voice);
    if (!myPartitionMapList.containsKey(myDivTuple))
      return new PartitionMap();
    return myPartitionMapList.get(myDivTuple);
  }

  public int getMaxDivision(int voice) {
    return myPartitionMapList.keySet().stream() //
        .filter(myDivTuple -> myDivTuple.getVoice() == voice) //
        .mapToInt(DivTuple::getDivision) //
        .max().orElse(0);
  }
}
