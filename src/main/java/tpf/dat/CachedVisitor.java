// code by jph
package tpf.dat;

import java.util.HashMap;
import java.util.Map;

import tpf.cfg.GlobalSwitch;
import tpf.dep.Score;

public abstract class CachedVisitor extends BaseMusedataVisitor {
  private static final Map<Tag, Score> MAP = new HashMap<>();
  // TODO TPF cache
  // Cache<Tag, Score> cache= Cache.of(ScoreIO::read, 300);

  static synchronized Score load(Tag tag) {
    if (GlobalSwitch.GLOBAL.cacheMuseScores) {
      if (!MAP.containsKey(tag))
        MAP.put(tag, ScoreIO.read(tag));
      return MAP.get(tag);
    }
    // ---
    MAP.clear();
    return ScoreIO.read(tag);
  }

  @Override
  public final void visit(Tag tag) {
    visitScore(tag, load(tag));
  }

  public abstract void visitScore(Tag tag, Score score);
}
