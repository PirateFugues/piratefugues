// code by jph
package tpf.utl.fac;

import java.util.HashMap;
import java.util.Map;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.TorrentEncoder;
import sys.mat.IntRange;

/** only used by {@link MotifExtraction} */
class StringAbstract extends TorrentEntry {
  public final String string; // (attention: last note is not encoded)
  public final boolean[] reserved;

  public StringAbstract(int ticks, int voice, Torrent torrent) {
    super(ticks, voice, torrent);
    int size = torrent.list.size();
    string = TorrentEncoder.encodeIvoryDelta(torrent, true, true);
    reserved = new boolean[size]; // false by default
  }

  public boolean isFree(int code_size, int note) {
    boolean free = true;
    for (int c0 = note; c0 < note + code_size; ++c0)
      free &= !reserved[c0];
    return free;
  }

  public void manifest(int code_size, StringBeacon beacon) {
    String myCode = beacon.beacon(code_size); // must not return null
    int note; // this has NOT ticks as unit!!!
    int last = 0;
    if (this == beacon)
      last = code_size;
    while (0 <= (note = string.indexOf(myCode, last))) {
      if (isFree(code_size, note))
        beacon.manifest(code_size, this, note);
      ++last;
    }
  }

  public boolean takes(int code_size, StringBeacon beacon, int note) {
    return note == string.indexOf(beacon.beacon(code_size), note) && !reserved[note + code_size - 1];
  }

  // this used to be sorted, but we found no difference
  public Map<Integer, Integer> segmentation() {
    Map<Integer, Integer> map = new HashMap<>();
    boolean hasBegin = false;
    int begin = 0;
    for (int c0 : IntRange.positive(reserved.length)) {
      if (reserved[c0] && hasBegin) {
        map.put(begin, c0);
        hasBegin = false;
      }
      if (!reserved[c0] && !hasBegin) {
        begin = c0;
        hasBegin = true;
      }
    }
    if (hasBegin)
      map.put(begin, reserved.length);
    return map;
  }
}
