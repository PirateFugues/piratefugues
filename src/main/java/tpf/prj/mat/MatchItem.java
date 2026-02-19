// code by jph
package tpf.prj.mat;

import ch.alpine.sonata.ScoreEntry;
import sys.mat.IntRange;
import tpf.dat.Tag;

/** used as item in the list of {@link MatchDialog} */
public record MatchItem(Tag tag, ScoreEntry scoreEntry, IntRange ticksRange, String string) {
  @Override
  public String toString() {
    return tag.title + (string.isEmpty() ? "" : " " + string);
  }
}
