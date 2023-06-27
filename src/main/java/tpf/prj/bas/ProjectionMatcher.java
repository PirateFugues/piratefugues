// code by jph
package tpf.prj.bas;

import java.util.NavigableSet;

import eng.ScoreEntry;
import eng.jnt.ScoreArrays;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.ScoreArrays2;
import tpf.plg.Plugin;
import tpf.prj.BooleanProjection;
import tpf.prj.ScoreImages;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;

public class ProjectionMatcher extends ItemMatcher {
  final Condition myCondition;

  public ProjectionMatcher(Condition myCondition) {
    this.myCondition = myCondition;
  }

  @Override
  protected void protected_visit(Tag tag, Score score) {
    BooleanProjection myBooleanProjection = (BooleanProjection) myCondition.getProjection();
    myBooleanProjection.update(new ScoreImages(score, ScoreArrays2.create(score), null));
    NavigableSet<Integer> myNavigableSet = null;
    for (int ticks : myBooleanProjection.navigableMap.keySet()) {
      if (myNavigableSet == null)
        myNavigableSet = ScoreArrays.getAlts(score.voices);
      reportMatch(ScoreEntry.ticksMark(ticks), "", new IntRange(ticks, myNavigableSet.higher(ticks)));
    }
  }

  @Override
  public Plugin style(ScoreModel myScoreModel, MatchItem myMatchItem) {
    switch (myCondition) {
    case Crossing: // ??? only for piano pieces
    case Handling:
      // case Bounding:
    case Instance:
      return Plugin.Tower;
    default:
      break;
    }
    return super.style(myScoreModel, myMatchItem);
  }

  @Override
  protected String protected_getTitle() {
    return myCondition.toString();
  }
}
