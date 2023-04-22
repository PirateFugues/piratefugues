// code by jph
package tpf.prj.bas;

import java.util.List;
import java.util.NavigableMap;
import java.util.stream.Collectors;

import sys.mat.PartitionMap;
import tpf.syn.trc.TrackingCurve;

public class TrackingBaseSummary {
  public static final int reflength = 5;
  public static final int buckets = 5;
  // ---
  private final TrackingBase myTrackingBase; // not very elegant
  private final PartitionMap myPartitionMap;

  public TrackingBaseSummary(TrackingBase myTrackingBase) {
    this.myTrackingBase = myTrackingBase;
    final NavigableMap<TrackingCurve, Integer> myBaseMap = myTrackingBase.getMap(reflength);
    myPartitionMap = PartitionMap.createFrom(myBaseMap.values(), buckets);
  }

  public int evaluate(TrackingCurve myTrackingCurve) {
    return myTrackingBase.getMap(reflength) //
        .containsKey(myTrackingCurve) ? getOrdinal(myTrackingBase.getMap(reflength).get(myTrackingCurve)) : 0;
  }

  public int getOrdinal(int value) {
    return myPartitionMap.getOrdinal(value);
  }

  public List<Integer> getStats() {
    return TrackingBase.valid_range.stream() //
        .map(maxlength -> myTrackingBase.getMap(maxlength).size()) //
        .boxed() //
        .collect(Collectors.toList());
  }
}
