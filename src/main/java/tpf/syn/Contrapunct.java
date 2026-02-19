// code by jph
package tpf.syn;

import java.util.ArrayList;
import java.util.List;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.Torrent;
import sys.mat.IntRange;

public class Contrapunct {
  public List<Torrent> list = new ArrayList<>();

  /** @param size number of empty torrents
   * @param attributes of torrents
   * @return */
  public static Contrapunct empty(int size, Attributes attributes) {
    Contrapunct contrapunct = new Contrapunct();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(size))
      contrapunct.list.add(new Torrent(attributes));
    return contrapunct;
  }

  /** @return list of cloned torrents */
  Contrapunct createCopy() {
    Contrapunct contrapunct = new Contrapunct();
    for (Torrent torrent : list)
      contrapunct.list.add(torrent.cloneTorrent());
    return contrapunct;
  }
}
