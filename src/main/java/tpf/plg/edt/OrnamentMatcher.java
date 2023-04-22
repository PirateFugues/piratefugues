// code by jph
package tpf.plg.edt;

import java.util.Map.Entry;
import java.util.Set;

import tpf.dat.Tag;
import tpf.eng.Note;
import tpf.eng.mus.Ornament;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.gui.TicksRange;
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
            reportMatch(new ScoreEntry(ticks, _voice), string, new TicksRange(ticks, ticks + note.getTicks()));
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
