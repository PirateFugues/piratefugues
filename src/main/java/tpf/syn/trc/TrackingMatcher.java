// code by jph
package tpf.syn.trc;

import java.util.List;
import java.util.NavigableMap;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Normalization;
import ch.alpine.sonata.utl.ScoreOps;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;

public class TrackingMatcher extends ItemMatcher {
  final TrackingCurve trackingCurve;
  final List<Tone> list;
  final int tracking_length;

  /** @param trackingCurve normalized with tonic is at 0, for instance use TrackingCurve::normalizeCurve */
  public TrackingMatcher(TrackingCurve trackingCurve, int tracking_length) {
    this.trackingCurve = trackingCurve;
    this.list = trackingCurve.toTones(KeySignature.C.dodecatonicScale());
    this.tracking_length = tracking_length;
  }

  @Override
  protected void protected_visit(Tag tag, Score score) {
    Normalization.keySignature0(score);
    ScoreArray scoreArray = ScoreOps.create(score);
    NavigableMap<ScoreEntry, TrackingCurve> navigableMap = TrackingUtils.project(scoreArray, tracking_length);
    navigableMap.entrySet().stream() //
        .filter(myEntry -> myEntry.getValue().equals(trackingCurve)) //
        .map(myEntry -> myEntry.getKey()) //
        .forEach(scoreEntry -> {
          int ticks = scoreEntry.ticks();
          int voice = scoreEntry.voice();
          int start = scoreArray.ticksOfNoteBack(voice, ticks, list.size() - 1);
          reportMatch(new ScoreEntry(start, voice), "" + voice, new IntRange( //
              start, ticks + scoreArray.getDuration(voice, ticks, 1)));
        });
  }

  @Override
  public Plugin style(ScoreModel scoreModel, MatchItem matchItem) {
    ScoreEntry scoreEntry = matchItem.scoreEntry();
    scoreModel.myScore.voices.get(scoreEntry.voice()).motif.put(scoreEntry.ticks(), list.size());
    return Plugin.Tower;
  }

  @Override
  protected String protected_getTitle() {
    return list.toString();
  }
}
