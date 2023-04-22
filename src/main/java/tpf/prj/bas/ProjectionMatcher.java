// code by jph
package tpf.prj.bas;

import java.util.NavigableSet;

import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreArray;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreJoint;
import tpf.gui.TicksRange;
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
  protected void protected_visit(Tag myTag, Score myScore) {
    BooleanProjection myBooleanProjection = (BooleanProjection) myCondition.getProjection();
    myBooleanProjection.update(new ScoreImages(myScore, ScoreArray.create(myScore), null));
    NavigableSet<Integer> myNavigableSet = null;
    for (int ticks : myBooleanProjection.navigableMap.keySet()) {
      if (myNavigableSet == null)
        myNavigableSet = ScoreJoint.getAlts(myScore.voices);
      reportMatch(ScoreEntry.ticksMark(ticks), "", new TicksRange(ticks, myNavigableSet.higher(ticks)));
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
