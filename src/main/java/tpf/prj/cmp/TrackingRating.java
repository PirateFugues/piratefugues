// code by jph
package tpf.prj.cmp;

import java.util.Map.Entry;
import java.util.NavigableMap;

import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import sys.mat.IntRange;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.TrackingBaseSummary;
import tpf.syn.Tower;
import tpf.syn.trc.TrackingCurve;
import tpf.syn.trc.TrackingUtils;

/** four successive notes in each voice are checked for their frequency in the database */
class TrackingRating extends SimpleArrayRating {
  final ScoreArray prelude;
  final TrackingBaseSummary trackingBaseSummary = Conditioner.getInstance().getSummary().myTrackingBaseSummary;
  final int tracking_length;

  TrackingRating(Tower tower) {
    super(tower);
    // ---
    prelude = TrackingUtils.getPrelude(tower.stackBuilder.scoreModel.snapshot.scoreArray, tower.ticks_offset);
    tracking_length = tower.stackBuilder.scoreModel.projectionAttributes.tracking_maxlength;
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    ScoreArray concat = prelude.concat(scoreArray);
    NavigableMap<ScoreEntry, TrackingCurve> navigableMap = TrackingUtils.project(concat, tracking_length);
    int myInt = 0;
    for (Entry<ScoreEntry, TrackingCurve> entry : navigableMap.subMap( //
        ScoreEntry.ticksMark(prelude.ticks()), //
        ScoreEntry.ticksMark(concat.ticks())).entrySet()) {
      ScoreEntry myScoreEntry = entry.getKey();
      int duration = concat.getDuration(myScoreEntry.voice(), myScoreEntry.ticks(), 1);
      myInt += evaluateCurve(entry.getValue(), duration);
    }
    // collect curves that overlap with tower
    for (int voice : IntRange.positive(concat.voices())) {
      Pitch myPitch = concat.getPitch(voice, prelude.ticks());
      if (myPitch != null && myPitch.isHits() == false) {
        int back = concat.getDuration(voice, prelude.ticks(), -1);
        int ticks = prelude.ticks() + back;
        // System.out.println("HERE " + voice + " " + ticks);
        ScoreEntry myKey = new ScoreEntry(ticks, voice);
        if (navigableMap.containsKey(myKey)) {
          int overlap = concat.getDuration(voice, prelude.ticks(), 1);
          // System.out.println("MATCH " + myKey + " overlap " + duration);
          myInt += evaluateCurve(navigableMap.get(myKey), overlap);
        }
      }
    }
    return myInt;
  }

  // overlap is not yet constrained... need more experience to find out if permissible.
  private int evaluateCurve(TrackingCurve trackingCurve, int overlap) {
    return trackingBaseSummary.evaluate(trackingCurve);
  }
}
