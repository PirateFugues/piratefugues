// code by jph
package tpf.syn.tan;

import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;

import ch.alpine.sonata.Division;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.UniformFlatten;

public class TangentsVoice {
  public final Voice voice;
  public final NavigableMap<Integer, Tangents> navigableMap = new TreeMap<>(); // this is obsolete for most applications

  public TangentsVoice(Division division, Voice template) {
    // myVoice = myTemplate;
    voice = UniformFlatten.of(template);
    voice.clef = template.clef;
    // ---
    for (Entry<Integer, Torrent> entry : voice) {
      int ticks = entry.getKey();
      Note prev = null;
      for (Note note : entry.getValue()) {
        Tangents tangents = Tangents.createFrom(division, division.modMeasure(ticks), prev, note);
        navigableMap.put(ticks, tangents);
        prev = note;
        ticks += note.ticks();
      }
    }
  }

  public Tangents getLowerTransit(int ticks) {
    return navigableMap.lowerEntry(ticks).getValue();
  }

  public NavigableSet<Integer> extendables() {
    NavigableSet<Integer> navigableSet = new TreeSet<>();
    for (Entry<Integer, Torrent> entry : voice.navigableMap.entrySet())
      navigableSet.add(entry.getKey() + entry.getValue().ticks());
    return navigableSet;
  }
}
