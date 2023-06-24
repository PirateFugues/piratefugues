package tpf.dep;

import java.util.Map.Entry;

import org.junit.jupiter.api.Test;

import eng.Torrent;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

class RepertoireTest {
  @Test
  void test() {
    Score score = ScoreIO.read(Tag.findByTitle("scoremotif"));
    Repertoire repertoire = score.getRepertoire();
    repertoire.print();
    repertoire.factor(score.voices.get(0));
    for (Entry<Integer, Torrent> myEntry : score.voices.get(0).navigableMap.entrySet()) {
      Torrent myTorrent = myEntry.getValue();
      System.out.println(myEntry.getKey() + "\t" + myTorrent.attributes.getIndex() + "\t" + myTorrent.list);
    }
  }
}
