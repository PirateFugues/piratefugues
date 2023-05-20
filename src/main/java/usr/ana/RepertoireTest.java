// code by jph
package usr.ana;

import java.util.Map.Entry;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Repertoire;
import tpf.eng.mus.Score;
import tpf.syn.Torrent;

public enum RepertoireTest {
  ;
  public static void main(String[] args) {
    Score myScore = ScoreIO.read(Tag.findByTitle("scoremotif"));
    Repertoire myRepertoire = myScore.getRepertoire();
    myRepertoire.print();
    myRepertoire.factor(myScore.voices.get(0));
    for (Entry<Integer, Torrent> myEntry : myScore.voices.get(0).navigableMap.entrySet()) {
      Torrent myTorrent = myEntry.getValue();
      System.out.println(myEntry.getKey() + "\t" + myTorrent.attributes.getIndex() + "\t" + myTorrent.list);
    }
  }
}
