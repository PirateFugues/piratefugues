package tpf.dep;

import java.util.Map.Entry;

import org.junit.jupiter.api.Test;

import eng.Torrent;
import eng.scr.Repertoire;
import eng.scr.Score;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

class RepertoireTest {
  @Test
  void test() {
    Score score = ScoreIO.read(Tag.findByTitle("scoremotif"));
    Repertoire repertoire = score.getRepertoire();
    repertoire.print();
    repertoire.factor(score.voices.get(0));
    for (Entry<Integer, Torrent> entry : score.voices.get(0).navigableMap.entrySet()) {
      Torrent myTorrent = entry.getValue();
      System.out.println(entry.getKey() + "\t" + myTorrent.attributes.getIndex() + "\t" + myTorrent.list);
    }
  }
}
