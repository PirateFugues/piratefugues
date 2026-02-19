// code by jph
package tpf.utl.fac;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;

public class TorrentEntry extends ScoreEntry {
  final Torrent torrent;

  public TorrentEntry(int ticks, int voice, Torrent torrent) {
    super(ticks, voice);
    this.torrent = torrent;
  }

  @Override
  public String toString() {
    return super.toString() + " " + (torrent == null ? null : torrent.list);
  }
}
