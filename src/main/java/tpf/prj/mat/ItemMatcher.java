// code by jph
package tpf.prj.mat;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.mod.ScoreModel;
import tpf.plg.Plugin;

/** base class for searches; handles the limitation of matches per score. */
public abstract class ItemMatcher extends BaseMusedataVisitor {
  public final MatchList matchList = new MatchList();
  // ---
  public int limit = 200;
  public boolean all = true;
  private Tag tag = null;
  private boolean fused;

  private final boolean isBelowLimit() {
    return matchList.collection.size() < limit;
  }

  /** @param scoreEntry
   * @param string
   * @param ticksRange
   * @return if next match from same score will be added */
  protected final boolean reportMatch(ScoreEntry scoreEntry, String string, IntRange ticksRange) {
    return append(new MatchItem(tag, scoreEntry, ticksRange, string));
  }

  /** @param matchItem
   * @return if next match from same score will be added */
  private final boolean append(MatchItem matchItem) {
    if (isBelowLimit() && (all || fused))
      matchList.collection.add(matchItem);
    fused = false;
    return all || fused;
  }

  @Override
  public final void visit(Tag tag) {
    Score score = TagIO.read(tag);
    this.tag = tag;
    fused = true;
    if (isBelowLimit())
      protected_visit(tag, score);
  }

  /** implementation guidelines:
   * 1) make calls to reportMatch()
   * 2) no need to try/catch exceptions
   * 
   * @param tag
   * @param score */
  protected abstract void protected_visit(Tag tag, Score score);

  public final String getTitle() {
    return getClass().getSimpleName() + " " + protected_getTitle();
  }

  /** @param scoreModel to tweak design */
  public Plugin style(ScoreModel scoreModel, MatchItem matchItem) {
    return Plugin.Editor;
  }

  protected abstract String protected_getTitle();
}
