// code by jph
package tpf.utl.fac;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import ch.alpine.sonata.Torrent;

class StringBeacon extends StringAbstract {
  public Map<StringAbstract, Set<Integer>> myMap = new HashMap<>(); // Integer = note occurrance in resp. Abstract
  public int mySize = 0; // increments during factoring, afterwards: final number of notes in beacon

  public StringBeacon(int ticks, int voice, Torrent myTorrent) {
    super(ticks, voice, myTorrent);
  }

  // return beacon string
  // or null if expression is already gone
  public String beacon(int code_size) {
    if (torrent.list.size() < code_size)
      return null;
    return string.substring(0, code_size - 1); // xyz.
  }

  public void manifest(int code_size, StringAbstract myAbstract, int note) {
    if (!myMap.containsKey(myAbstract))
      myMap.put(myAbstract, new HashSet<>());
    myMap.get(myAbstract).add(note);
    for (int c0 = note; c0 < note + code_size; ++c0)
      myAbstract.reserved[c0] = true;
  }

  public boolean canExtend(int code_size) {
    return code_size <= reserved.length && !reserved[code_size - 1] && mySize == code_size - 1;
  }
}
