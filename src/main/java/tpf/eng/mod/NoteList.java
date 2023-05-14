// code by jph
package tpf.eng.mod;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

import ch.alpine.tensor.ext.Integers;
import tpf.eng.Note;

class NoteList implements Iterable<NoteEntry> {
  private List<NoteEntry> list = new LinkedList<>();
  public NavigableSet<Integer> navigableSet = new TreeSet<>();

  public void addEntry(int prev_ticks, Note prev_note, int next_ticks, Note next_note) {
    list.add(new NoteEntry(prev_ticks, prev_note, next_ticks, next_note));
    navigableSet.add(prev_ticks);
    navigableSet.add(prev_ticks + prev_note.getTicks());
  }

  void assertConsistent() {
    int ticks = 0;
    for (NoteEntry noteEntry : this) {
      Integers.requireLessEquals(ticks, noteEntry.next_ticks);
      ticks = noteEntry.next_ticks + noteEntry.next_note.getTicks();
    }
  }

  @Override
  public Iterator<NoteEntry> iterator() {
    return list.iterator();
  }
}
