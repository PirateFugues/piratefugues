// code by jph
package tpf.syn.ten;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
import tpf.prj.mat.ItemMatcher;

public class TensionMatcher extends ItemMatcher implements TensionReceiver { // ??? not sure what is the status
  final TensionRegion tensionRegion;

  public TensionMatcher(TensionRegion tensionRegion) {
    this.tensionRegion = tensionRegion;
  }

  @Override
  protected void protected_visit(Tag tag, Score score) {
    if (score.hasKeyMode(tensionRegion.myScore.keyMode())) {
      TensionBundle tensionBundle = new TensionBundle();
      tensionBundle.feed(score);
      // ---
      tensionRegion.getResults(tensionBundle, this);
    }
  }

  @Override
  protected String protected_getTitle() {
    return "protected_getTitle__unknown";
  }

  @Override
  public void found(TensionScore tensionScore, TensionBridge tensionBridge) {
    reportMatch(ScoreEntry.ticksMark(tensionBridge.ticksRange.min()), "?", tensionBridge.ticksRange);
  }
}
