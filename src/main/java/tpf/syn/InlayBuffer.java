// code by jph
package tpf.syn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.Torrent;
import sys.mat.IntRange;

public class InlayBuffer implements Iterable<Torrent> {
  private final SortedSet<Torrent> sortedSet = new TreeSet<>();
  public final Map<Attributes, Integer> attributesMap = new TreeMap<>(); // not very elegant

  public void add(Torrent torrent) {
    sortedSet.add(torrent);
  }

  /** flush ensures than no torrent is the start of another torrent.
   * the shorter version of another torrent is removed.
   * flush also builds the attribute map for rendering
   * 
   * @return this */
  public InlayBuffer flushed() {
    List<Torrent> list = new ArrayList<>(sortedSet);
    for (int c0 : IntRange.positive(Math.max(0, list.size() - 1))) {
      Torrent torrent = list.get(c0);
      if (torrent.isStartOf(list.get(c0 + 1)))
        sortedSet.remove(torrent);
    }
    attributesMap.clear();
    for (Torrent torrent : sortedSet)
      attributesMap.put(torrent.attributes, attributesMap.containsKey(torrent.attributes) ? attributesMap.get(torrent.attributes) + 1 : 1);
    return this;
  }

  /** only allowed if inlay is non-empty!
   * 
   * @param offset
   * @return */
  public Inlay toInlay(int offset) {
    return new LinearInlay(offset, sortedSet.stream());
  }

  public Inlay toGranyInlay(int offset) {
    return new EditorInlay(offset, sortedSet.stream());
  }

  public Inlay toInlay(int offset, int index) {
    SortedSet<Torrent> set = new TreeSet<>();
    for (Torrent torrent : sortedSet)
      if (torrent.attributes.getIndex() == index)
        set.add(torrent);
    return set.isEmpty() ? null : new LinearInlay(offset, set.stream());
  }

  public boolean isEmpty() {
    return sortedSet.isEmpty();
  }

  public int upperBoundSize() {
    return sortedSet.size();
  }

  @Override
  public Iterator<Torrent> iterator() {
    return sortedSet.iterator();
  }

  public void addAll(Collection<Torrent> collection) {
    sortedSet.addAll(collection);
  }
}
