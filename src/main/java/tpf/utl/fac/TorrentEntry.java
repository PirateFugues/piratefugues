// code by jph
package tpf.utl.fac;

import tpf.eng.mus.ScoreEntry;
import tpf.syn.Torrent;

public class TorrentEntry extends ScoreEntry {
  final Torrent myTorrent;

  public TorrentEntry(int ticks, int voice, Torrent myTorrent) {
    super(ticks, voice);
    this.myTorrent = myTorrent;
  }

  @Override
  public String toString() {
    return super.toString() + " " + (myTorrent == null ? null : myTorrent.list);
  }
}
