// code by jph
package tpf.prj.bas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import sys.mat.IntRange;
import tpf.eng.mus.ScoreArray;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;
import tpf.prj.ScoreImages;
import tpf.syn.trc.TrackingCurve;
import tpf.syn.trc.TrackingUtils;

/** maxlength -> map.size()
 * 3 -> 7392
 * 4 -> 41913
 * 5 -> 121882
 * 6 -> 229028
 * 7 -> 335344 */
public class TrackingBase implements ProjectionBase {
  /** between 3 ... 6 */
  // TODO TPF 3 is almost "useless"?
  public static final IntRange valid_range = new IntRange(3, 6).getMaxInclusive();
  public static final List<Integer> valid_rangeL = Arrays.asList(3, 4, 5, 6);
  private final List<NavigableMap<TrackingCurve, Integer>> myBaseMapList = new ArrayList<>();

  public TrackingBase() {
    for (@SuppressWarnings("unused")
    int length : valid_range)
      myBaseMapList.add(new TreeMap<>());
  }

  public NavigableMap<TrackingCurve, Integer> getMap(int maxlength) {
    return myBaseMapList.get(maxlength - valid_range.min);
  }

  @Override
  public void add(ScoreImages myScoreImages) {
    ScoreArray myScoreArray = myScoreImages.scoreArray;
    ScoreJoint myScoreJoint = new ScoreJoint1(myScoreArray, 0, myScoreArray.ticks());
    for (int length : valid_range) {
      NavigableMap<TrackingCurve, Integer> myBaseMap = getMap(length);
      NavigableMap<ScoreEntry, TrackingCurve> myNavigableMap = TrackingUtils.project(myScoreJoint, myScoreArray.voices(), length);
      for (TrackingCurve myTrackingCurve : myNavigableMap.values())
        myBaseMap.put(myTrackingCurve, Optional.ofNullable(myBaseMap.get(myTrackingCurve)).orElse(0) + 1);
    }
  }

  public boolean isAccepted(ScoreArray myScoreArray, int tail, Set<ScoreEntry> myIgnore) {
    final int length = 5; // TODO not final
    NavigableMap<TrackingCurve, Integer> myBaseMap = getMap(length);
    NavigableMap<ScoreEntry, TrackingCurve> myNavigableMap = TrackingUtils.project(myScoreArray, length);
    for (Entry<ScoreEntry, TrackingCurve> myTrackEntry : myNavigableMap.tailMap(ScoreEntry.ticksMark(tail)).entrySet())
      if (!myIgnore.contains(myTrackEntry.getKey()) && //
          !myBaseMap.containsKey(myTrackEntry.getValue()))
        return false;
    return true;
  }
}
