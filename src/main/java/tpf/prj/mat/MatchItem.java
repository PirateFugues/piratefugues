// code by jph
package tpf.prj.mat;

import tpf.dat.Tag;
import tpf.eng.mus.ScoreEntry;
import tpf.gui.TicksRange;

/** used as item in the list of {@link MatchDialog} */
public class MatchItem {
  final Tag myTag;
  public final ScoreEntry myScoreEntry;
  public final TicksRange myTicksRange; // not so powerful, but ok until more functionality is required
  final String myString;

  public MatchItem(Tag myTag, ScoreEntry myScoreEntry, TicksRange myTicksRange, String myString) {
    this.myTag = myTag;
    this.myScoreEntry = myScoreEntry;
    this.myTicksRange = myTicksRange;
    this.myString = myString;
  }

  @Override
  public String toString() {
    return myTag.title + (myString.isEmpty() ? "" : " " + myString);
  }
}
