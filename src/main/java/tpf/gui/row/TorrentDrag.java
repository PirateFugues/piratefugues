// code by jph
package tpf.gui.row;

import java.util.Map.Entry;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import sys.mat.IntRange;

class TorrentDrag {
  final Torrent torrent;
  // ---
  private int instanceKey;
  private final int delta;
  private final IntRange intRangeInit;

  TorrentDrag(Torrent torrent, int ticks, int mouse_ticks) {
    this.torrent = torrent;
    instanceKey = ticks;
    delta = mouse_ticks - ticks;
    intRangeInit = getIntRange();
  }

  IntRange getIntRangeCover() {
    return getIntRange().cover(intRangeInit);
  }

  private IntRange getIntRange() {
    return new IntRange(instanceKey, instanceKey + torrent.ticks());
  }

  boolean handleEvent(int mouse_ticks, Voice voice) {
    final int mouse_shift = Math.max(0, mouse_ticks - delta);
    if (mouse_shift != instanceKey) { // instance goes to another location in time
      voice.navigableMap.remove(instanceKey);
      // ---
      IntRange intRange = getIntRange();
      Integer myHi = voice.navigableMap.higherKey(mouse_shift);
      Entry<Integer, Torrent> myLE = voice.navigableMap.lowerEntry(mouse_shift);
      boolean flag_change = true;
      flag_change &= myHi == null || mouse_shift + torrent.ticks() <= myHi;
      flag_change &= myLE == null || myLE.getKey() + myLE.getValue().ticks() <= mouse_shift;
      flag_change &= voice.navigableMap.get(mouse_shift) == null; // why?
      if (flag_change)
        instanceKey = mouse_shift;
      // the next line is required because of the "remove" above
      voice.navigableMap.put(instanceKey, torrent);
      // ---
      if (flag_change)
        voice.translate(intRange.min(), intRange.max(), instanceKey);
      return flag_change;
    }
    return false;
  }
}
