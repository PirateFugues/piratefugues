// code by jph
package tpf.enc;

import java.util.EnumSet;
import java.util.Set;

import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;

public enum ExportParam {
  PARTITION, //
  PARTIAL, //
  COLOR, //
  INDEX, //
  LYRIC, //
  CHORD, //
  ;

  // ---
  public static Set<ExportParam> getRelevant(Score score, Set<ExportParam> set) {
    set = EnumSet.copyOf(set);
    if (score.voices() <= 1)
      set.remove(PARTITION);
    // ---
    {
      final int measure = score.measure();
      if (score.entry().orElse(0) % measure == 0 && score.ticks() % measure == 0)
        set.remove(PARTIAL);
    }
    // ---
    if (score.triad.isEmpty())
      set.remove(CHORD);
    {
      boolean myBoolean = false;
      for (Voice myVoice : score.voices)
        myBoolean |= !myVoice.motif.isEmpty();
      if (!myBoolean) {
        set.remove(INDEX);
        set.remove(COLOR);
      }
    }
    {
      boolean myBoolean = !score.text.isEmpty();
      for (Voice myVoice : score.voices)
        myBoolean |= !myVoice.lyric.isEmpty();
      if (!myBoolean)
        set.remove(LYRIC);
    }
    return set;
  }
}
