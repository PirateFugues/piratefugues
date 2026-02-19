// code by jph
package tpf.prj.bas;

import java.util.List;
import java.util.stream.Collectors;

import sys.dat.PartitionMap;

public class MomentumBaseSummary {
  /** relevant for rating */
  private static final int buckets = 5;
  private PartitionMap myPartitionMap; // = new PartitionMap();

  public MomentumBaseSummary(MomentumBase myMomentumBase) {
    myPartitionMap = PartitionMap.createFrom(myMomentumBase.myBaseMap.values(), buckets);
  }

  public List<Integer> getStats() {
    return myPartitionMap.navigableMap.keySet().stream().collect(Collectors.toList());
  }
}
