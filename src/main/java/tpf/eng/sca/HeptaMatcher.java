// code by jph
package tpf.eng.sca;

import java.util.Map.Entry;

import eng.Hepta;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.gui.TicksRange;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;

public class HeptaMatcher extends ItemMatcher {
  final Hepta hepta;

  public HeptaMatcher(Hepta hepta) {
    this.hepta = hepta;
  }

  @Override
  protected void protected_visit(Tag tag, Score myScore) {
    HeptaCoverage myHeptaCoverage = new HeptaCoverage(myScore);
    for (Entry<Integer, Hepta> myEntry : myHeptaCoverage.navigableMap.entrySet())
      if (myEntry.getValue().equals(hepta)) {
        final int ticks = myEntry.getKey();
        TicksRange myTicksRange = myHeptaCoverage.getTicksRangeMax(ticks);
        reportMatch(ScoreEntry.ticksMark(ticks), "" + myTicksRange.getWidth(), myTicksRange);
      }
  }

  @Override
  public Plugin style(ScoreModel myScoreModel, MatchItem myMatchItem) {
    return Plugin.Tower;
  }

  @Override
  protected String protected_getTitle() {
    return hepta.toString();
  }
}
