// code by jph
package tpf.syn.tan;

import eng.ScoreEntry;
import sys.mat.Fraction;
import tpf.dat.Tag;
import tpf.eng.mus.Score;
import tpf.gui.TicksRange;
import tpf.prj.mat.ItemMatcher;

public class TangentsMatcher extends ItemMatcher {
  final Tangents tangents;

  public TangentsMatcher(Tangents tangents) {
    this.tangents = tangents;
  }

  @Override
  public void protected_visit(Tag tag, Score score) {
    Fraction fante = tangents.ticks_ante == null //
        ? Fraction.ZERO
        : tangents.ticks_ante.times(score.measure());
    Fraction fpost = tangents.ticks_post.times(score.measure());
    TangentsScore tangentsScore = new TangentsScore(score);
    if (fante.isInteger() && fpost.isInteger()) {
      int ante = fante.toInteger();
      int post = fpost.toInteger();
      for (ScoreEntry scoreEntry : tangentsScore.getTransitLocations(tangents)) {
        TicksRange ticksRange = new TicksRange(scoreEntry.ticks() - ante, scoreEntry.ticks() + post);
        reportMatch(scoreEntry, "" + scoreEntry.voice(), ticksRange);
      }
    }
  }

  @Override
  public String protected_getTitle() {
    return tangents.toString();
  }
}
