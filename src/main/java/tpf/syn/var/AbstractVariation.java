// code by jph
package tpf.syn.var;

import java.util.stream.Stream;

import tpf.syn.Torrent;

/** this is a class in order to produce the class tree */
interface AbstractVariation {
  /** produces a collection of one or more variations of myTorrent
   * 
   * @param myTorrent
   * @return */
  Stream<Torrent> vary(Torrent torrent);
}
