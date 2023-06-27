// code by jph
package tpf.syn.tan;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.chq.IntegerQ;
import eng.ScoreEntry;
import eng.scr.Score;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.prj.mat.ItemMatcher;

public class TangentsMatcher extends ItemMatcher {
  final Tangents tangents;

  public TangentsMatcher(Tangents tangents) {
    this.tangents = tangents;
  }

  @Override
  public void protected_visit(Tag tag, Score score) {
    Scalar fante = tangents.ticks_ante == null //
        ? RationalScalar.ZERO
        : tangents.ticks_ante.multiply(RealScalar.of(score.measure()));
    Scalar fpost = tangents.ticks_post.multiply(RealScalar.of(score.measure()));
    TangentsScore tangentsScore = new TangentsScore(score);
    if (IntegerQ.of(fante) && IntegerQ.of(fpost)) {
      int ante = Scalars.intValueExact(fante);
      int post = Scalars.intValueExact(fpost);
      for (ScoreEntry scoreEntry : tangentsScore.getTransitLocations(tangents)) {
        IntRange ticksRange = new IntRange(scoreEntry.ticks() - ante, scoreEntry.ticks() + post);
        reportMatch(scoreEntry, "" + scoreEntry.voice(), ticksRange);
      }
    }
  }

  @Override
  public String protected_getTitle() {
    return tangents.toString();
  }
}
