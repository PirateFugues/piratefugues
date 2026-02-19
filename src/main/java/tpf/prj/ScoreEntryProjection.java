// code by jph
package tpf.prj;

import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ScoreImages;

public abstract class ScoreEntryProjection<Type> extends Projection {
  public final NavigableMap<ScoreEntry, Type> navigableMap = new TreeMap<>();

  @Override
  public final void update(ScoreImages scoreImages) {
    navigableMap.clear();
    // ---
    protected_update(scoreImages, 0, scoreImages.scoreArray.ticks());
  }

  @Override
  public final void update(ScoreImages scoreImages, int beg, int end) {
    getSortedMap(beg, end).clear();
    final int max = scoreImages.scoreArray.ticks();
    navigableMap.tailMap(ScoreEntry.ticksMark(max)).clear();
    // ---
    protected_update(scoreImages, beg, end);
  }

  public final SortedMap<ScoreEntry, Type> getSortedMap(int beg, int end) {
    return navigableMap.subMap(ScoreEntry.ticksMark(beg), ScoreEntry.ticksMark(end));
  }

  @Override
  public boolean pass() {
    return true; // TODO TPF and also below
  }

  @Override
  public boolean pass(int ticks) {
    return true;
  }

  protected abstract void protected_update(ScoreImages scoreImages, int beg, int end);

  public abstract int getInteger(ScoreEntry scoreEntry);
}
