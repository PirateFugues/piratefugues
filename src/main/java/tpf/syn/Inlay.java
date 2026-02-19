// code by jph
package tpf.syn;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.Torrent;
import sys.mat.IntRange;
import tpf.plg.Plugin;

public abstract class Inlay {
  public final int total_ticks;
  public final List<Torrent> finalList;
  /** absolute ticks */
  public final NavigableMap<Integer, NavigableSet<Relation>> variations = new TreeMap<>();
  public final NavigableMap<Integer, Integer> pitchFilter = new TreeMap<>();
  protected final List<Torrent> myFilter = new ArrayList<>();
  private int selected_index = 0;
  int max = Integer.MAX_VALUE;

  Inlay(int ticks_offset, Stream<Torrent> stream) {
    finalList = stream.sorted().distinct().collect(Collectors.toList());
    if (finalList.isEmpty())
      throw new RuntimeException("inlay empty");
    Set<Integer> set = new HashSet<>(); // absolute ticks
    // mySet.add(offset);
    int total = 0;
    for (Torrent torrent : finalList) {
      set.addAll(torrent.getNoteMapAbsolute(ticks_offset).keySet());
      // int ticks = 0;
      // for (Note myNote : myTorrent) {
      // mySet.add(ticks_offset + ticks);
      // ticks += myNote.ticks;
      // }
      total = Math.max(torrent.ticks(), total);
    }
    total_ticks = total;
    for (int ticks : set)
      variations.put(ticks, new TreeSet<>());
    myFilter.addAll(finalList);
    updateVariations();
  }

  public void setMaxLength(int max) {
    this.max = max;
  }

  public Torrent getSelected() {
    return myFilter.get(selected_index).cloneUntil(max);
  }

  /** @param mouse_ticks absolute position of inlay in score
   * @param mouse_delta
   * @return */
  // public abstract boolean incrementSelection(int mouse_ticks, int mouse_delta);
  // @Override
  public final boolean incrementSelection(int mouse_ticks, int mouse_delta) {
    final Entry<Integer, NavigableSet<Relation>> entry = variations.lowerEntry(mouse_ticks + 1);
    NavigableSet<Relation> navigableSet = entry.getValue();
    int tmp = getSelectedIndex();
    if (1 < navigableSet.size()) {
      int delta = entry.getKey() - getOffset();
      Torrent torrent = getSelected();
      Relation relation = torrent.getRelation0(delta);
      relation = 0 < mouse_delta ? navigableSet.lower(relation) : navigableSet.higher(relation);
      if (relation == null) // current installation has rest
        relation = 0 < mouse_delta ? navigableSet.last() : navigableSet.first();
      for (@SuppressWarnings("unused")
      int __ : IntRange.positive(myFilter.size())) {
        incrementSelectionLinear(mouse_delta);
        if (relation.equals(getSelected().getRelation0(delta)))
          break;
      }
    }
    return getSelectedIndex() != tmp;
  }

  /** override in order to go back before installing Inlay
   * 
   * @return */
  public abstract Plugin switchTo();

  private void updateVariations() {
    int offset = getOffset();
    for (NavigableSet<Relation> navigableSet : variations.values())
      navigableSet.clear();
    for (Torrent torrent : myFilter) {
      int ticks = offset;
      for (Note note : torrent) {
        variations.get(ticks).add(Relation.live(note.tone().pitch()));
        for (NavigableSet<Relation> set : variations.subMap(ticks + 1, ticks + note.ticks()).values())
          set.add(Relation.hold(note.tone().pitch()));
        ticks += note.ticks();
      }
      for (NavigableSet<Relation> set : variations.tailMap(ticks).values())
        set.add(Relation.nada); // per set only add once
    }
  }

  public int getOffset() {
    return variations.firstKey();
  }

  public int getVariationsSize(int ticks) {
    return variations.lowerEntry(ticks + 1).getValue().size();
  }

  public boolean filterToggle(int mouse_ticks) {
    int ticks = variations.lowerKey(mouse_ticks + 1);
    boolean myBoolean = pitchFilter.containsKey(ticks);
    if (!myBoolean) {
      Torrent torrent = getSelected();
      Note note = torrent.getNote(ticks - getOffset(), false);
      if (note != null) {
        pitchFilter.put(ticks, note.tone().pitch());
        myBoolean = true;
      }
    } else
      pitchFilter.remove(ticks);
    if (myBoolean)
      updateFilter();
    return myBoolean;
  }

  private void updateFilter() {
    Torrent torrentSelected = getSelected(); // used to restore selected tower after filter build
    myFilter.clear();
    for (Torrent torrent : finalList) {
      boolean myBoolean = true;
      for (Entry<Integer, Integer> entry : pitchFilter.entrySet()) {
        Note note = torrent.getNote(entry.getKey() - getOffset(), false);
        myBoolean &= note == null || note.tone().pitch() == entry.getValue();
      }
      if (myBoolean)
        myFilter.add(torrent);
    }
    updateVariations();
    selected_index = myFilter.contains(torrentSelected) ? myFilter.indexOf(torrentSelected) : 0;
  }

  public int getFilter_size() {
    return myFilter.size();
  }

  public int getSelectedIndex() {
    return selected_index;
  }

  public final boolean incrementSelectionLinear(int mouse_delta) {
    int tmp = selected_index;
    selected_index += mouse_delta + getFilter_size();
    selected_index %= getFilter_size();
    return selected_index != tmp;
  }

  public String getTitle() {
    return getSelectedIndex() + "/" + getFilter_size();
  }
}
