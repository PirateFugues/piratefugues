// code by jph
package tpf.dep;

import java.util.Map.Entry;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.Repertoire;
import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
import tpf.dat.TagIO;

class RepertoireTest {
  @Test
  void test() {
    Score score = TagIO.read(Tag.findByTitle("scoremotif"));
    Repertoire repertoire = score.getRepertoire();
    repertoire.print();
    repertoire.factor(score.voices.get(0));
    for (Entry<Integer, Torrent> entry : score.voices.get(0).navigableMap.entrySet()) {
      Torrent myTorrent = entry.getValue();
      System.out.println(entry.getKey() + "\t" + myTorrent.attributes.getIndex() + "\t" + myTorrent.list);
    }
  }
}
