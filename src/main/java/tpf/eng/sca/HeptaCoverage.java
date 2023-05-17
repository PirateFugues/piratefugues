// code by jph
package tpf.eng.sca;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

import eng.Diatone;
import eng.Hepta;
import eng.Note;
import eng.Tone;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreOps;
import tpf.gui.TicksRange;

public class HeptaCoverage {
  private TicksRange scoreRange;
  public final NavigableMap<Integer, Hepta> navigableMap = new TreeMap<>();
  public final Map<ScoreEntry, Note> disrupt = new HashMap<>();
  /** traverse in reverse until incompatible note is found
   * ScoreEntry marks end of note, not onset. */
  final NavigableMap<ScoreEntry, Note> alter = new TreeMap<>();

  public HeptaCoverage(Score score) {
    {
      int entry = score.entry().orElse(0);
      scoreRange = new TicksRange(entry, score.ticks());
    }
    // ---
    Map<Diatone, Tone> myMap = new EnumMap<>(Diatone.class); // local info
    for (Entry<ScoreEntry, Note> entry : ScoreOps.getNoteEntries(score).entrySet()) { // over all notes
      final int ticks = entry.getKey().ticks();
      final Note myNote = entry.getValue();
      Tone myTone = myNote.getTone();
      myMap.put(myTone.diatone, myTone);
      if (myMap.size() == 7) {
        Hepta myHepta = Hepta.from(myMap.values());
        Entry<Integer, Hepta> myLowerEntry = navigableMap.lowerEntry(ticks + 1);
        if (myLowerEntry == null || !myLowerEntry.getValue().equals(myHepta)) {
          navigableMap.put(ticks, myHepta);
          disrupt.put(entry.getKey(), myNote);
        }
      }
      alter.put(new ScoreEntry(ticks + myNote.getTicks(), entry.getKey().voice()), myNote);
    }
  }

  public Hepta estimateDiatones(int ticks) {
    Entry<Integer, Hepta> entry = navigableMap.lowerEntry(ticks + 1);
    if (entry != null)
      return entry.getValue();
    entry = navigableMap.higherEntry(ticks - 1);
    return entry == null //
        ? null
        : entry.getValue();
  }

  public TicksRange getTicksRange(int ticks) {
    return new TicksRange( //
        Optional.ofNullable(navigableMap.lowerKey(ticks + 1)).orElse(scoreRange.min), //
        Optional.ofNullable(navigableMap.higherKey(ticks)).orElse(scoreRange.max));
  }

  public TicksRange getTicksRangeMax(int ticks) {
    int min = ticks;
    Entry<Integer, Hepta> myLowerEntry = navigableMap.lowerEntry(ticks + 1);
    Hepta hepta = myLowerEntry.getValue();
    ScoreEntry seed = ScoreEntry.ticksMark(ticks + 1);
    while (true) {
      Entry<ScoreEntry, Note> entry = alter.lowerEntry(seed);
      if (entry == null)
        break;
      final int end = entry.getKey().ticks();
      if (!hepta.containsTone(entry.getValue().getTone())) {
        min = end;
        break;
      }
      min = Math.min(min, end - entry.getValue().getTicks()); // advance to note onset
      seed = entry.getKey();
    }
    return new TicksRange(min, Optional.ofNullable(navigableMap.higherKey(ticks)).orElse(scoreRange.max));
  }
}
