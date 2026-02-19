// code by jph
package tpf.syn;

import java.util.stream.Stream;

import ch.alpine.sonata.Torrent;
import tpf.plg.Plugin;

@Deprecated
class LinearInlay extends Inlay {
  public LinearInlay(int offset, Stream<Torrent> stream) {
    super(offset, stream);
  }

  @Override
  public Plugin switchTo() {
    return Plugin.Inlay;
  }
  // @Override
  // public boolean incrementSelection(int mouse_ticks, int mouse_delta) {
  // return incrementSelection(-mouse_delta);
  // }
  // @Override
  // public boolean incrementSelection(int mouse_ticks, int mouse_delta) {
  // Entry<Integer, NavigableSet<Relation>> myEntry = myVariations.lowerEntry(mouse_ticks + 1);
  // NavigableSet<Relation> myNavigableSet = myEntry.getValue();
  // int tmp = getSelectedIndex();
  // if (1 < myNavigableSet.size()) {
  // int delta = mouse_ticks - getOffset();
  // Torrent myTorrent = getSelected();
  // Relation myRelation = myTorrent.getRelation0(delta);
  // myRelation = 0 < mouse_delta ? myNavigableSet.lower(myRelation) : myNavigableSet.higher(myRelation);
  // if (myRelation == null) // current installation has rest
  // myRelation = 0 < mouse_delta ? myNavigableSet.last() : myNavigableSet.first();
  // for (@SuppressWarnings("unused")
  // int __ : new IntRange(myFilter.size())) {
  // incrementSelection(mouse_delta);
  // if (myRelation.equals(getSelected().getRelation0(delta)))
  // break;
  // }
  // }
  // return getSelectedIndex() != tmp;
  // }
}
