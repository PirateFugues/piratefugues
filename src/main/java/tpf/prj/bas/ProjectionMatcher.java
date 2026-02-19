// code by jph
package tpf.prj.bas;

import java.util.NavigableSet;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.ScoreArrays;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreOps;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.plg.Plugin;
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
    myBooleanProjection.update(new ScoreImages(score, ScoreOps.create(score), null));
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
