// code by jph
package tpf.plg.edt;

import java.util.Map.Entry;
import java.util.Set;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.prj.mat.ItemMatcher;

/** selected range is note with ornament */
public class OrnamentMatcher extends ItemMatcher {
  final Set<Ornament> set;

  public OrnamentMatcher(Set<Ornament> set) {
    this.set = set;
  }

  @Override
  public void protected_visit(Tag tag, Score score) {
    int _voice = 0;
    for (Voice voice : score.voices) {
      for (Entry<Integer, Ornament> entry : voice.shake.entrySet()) {
        int ticks = entry.getKey();
        if (set.contains(entry.getValue())) {
          Note note = voice.getNote(ticks, true);
          if (note != null) {
            String string = "m" + (ticks / score.division.measure);
            reportMatch(new ScoreEntry(ticks, _voice), string, new IntRange(ticks, ticks + note.ticks()));
          }
        }
      }
      ++_voice;
    }
  }

  @Override
  public String protected_getTitle() {
    return set.toString();
  }
}
