// code by jph
package tpf.eng.mus;

import java.util.Map.Entry;

import eng.Dynamics;
import eng.FiguredBass;
import eng.Note;
import eng.Ornament;
import eng.Torrent;
import eng.Voice;

public class VoiceBuffer {
  private Voice voice = new Voice();
  private int myTicks = -1; // no connection to previous instance
  private Note noteTie = null;

  public void put(Note note, boolean tie, int ticks) throws RuntimeException {
    if (noteTie == null)
      put(note, ticks);
    else { // tie
      if (myTicks != ticks)
        throw new RuntimeException("tie out of sync: " + myTicks + " vs. " + ticks + " (delta=" + (ticks - myTicks) + ")");
      if (!noteTie.getTone().equals(note.getTone()))
        throw new RuntimeException("tie pitch mismatch: " + noteTie.getTone() + " vs. " + note.getTone());
      Entry<Integer, Torrent> myEntry = voice.navigableMap.lowerEntry(ticks + 1);
      myEntry.getValue().last().setTicks(myEntry.getValue().last().getTicks() + note.getTicks());
      myTicks += note.getTicks();
    }
    noteTie = tie ? note : null;
  }

  /** not necessarily on note beginning when reading general files.
   * for instance, a fermata might be postponed to a location after the note onset.
   * 
   * @param ornament
   * @param ticks */
  public void shake(int ticks, Ornament ornament) {
    // Note myNote = myVoice.getNote(ticks, true);
    // if (myNote == null)
    // System.out.println("shake::warning, no note over " + ticks+" "+myOrnament);
    if (myTicks <= ticks)
      System.out.println("shake::warning, no note over " + ticks + " " + ornament);
    voice.shake.put(ticks, ornament);
  }

  public void press(int ticks, Dynamics dynamics) {
    // Note myNote = myVoice.getNote(ticks, true);
    // if (myNote == null)
    // System.out.println("press::warning, no note over " + ticks);
    if (myTicks <= ticks)
      System.out.println("press::warning, no note over " + ticks + " " + dynamics);
    voice.press.put(ticks, dynamics);
  }

  public void lyric(String string, int ticks) {
    if (!string.isEmpty()) {
      Note myNote = voice.getNote(ticks, true);
      if (myNote == null)
        // if (myTicks <= ticks)
        System.out.println("lyric::warning, no note over " + ticks + " [" + string + "]");
      voice.lyric.put(ticks, string);
    }
  }

  public void fbass(int ticks, FiguredBass figuredBass) {
    voice.fbass.put(ticks, figuredBass);
  }

  private void put(Note note, int ticks) {
    final int prev = myTicks;
    if (prev < ticks) {
      voice.navigableMap.put(ticks, new Torrent());
      myTicks = ticks;
    } else //
    if (ticks < prev)
      throw new RuntimeException("note overlap, insert " + note + " at " + ticks + " but voice ends at " + prev);
    Entry<Integer, Torrent> myEntry = voice.navigableMap.lowerEntry(ticks + 1);
    myEntry.getValue().list.add(note);
    myTicks += note.getTicks();
  }

  public boolean canAppendAt(int ticks) {
    return myTicks <= ticks;
  }

  public void untie() {
    noteTie = null;
  }

  public boolean isEmpty() {
    return voice.navigableMap.isEmpty();
  }

  public Voice getVoice() {
    return voice;
  }
}
