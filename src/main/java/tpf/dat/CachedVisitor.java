// code by jph
package tpf.dat;

import java.util.HashMap;
import java.util.Map;

import tpf.eng.mus.Score;
import tpf.gui.GlobalSwitch;

public abstract class CachedVisitor implements MusedataVisitor {
  private static final Map<Tag, Score> map = new HashMap<>();

  static synchronized Score load(Tag tag) {
    if (GlobalSwitch.cacheMuseScores.isSelected()) {
      if (!map.containsKey(tag))
        map.put(tag, ScoreIO.read(tag));
      return map.get(tag);
    }
    // ---
    map.clear();
    return ScoreIO.read(tag);
  }

  @Override
  public final void visit(Tag tag) {
    visitScore(tag, load(tag));
  }

  public abstract void visitScore(Tag tag, Score score);
}
