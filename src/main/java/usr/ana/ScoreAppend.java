// code by jph
package usr.ana;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Score;

class ScoreAppend {
  public static void main(String[] args) {
    Score myS1 = ScoreIO.read(Tag.findByTitle("bwv944_1a"));
    Score myS2 = ScoreIO.read(Tag.findByTitle("bwv944_1b"));
    myS1.voices.addAll(myS2.voices);
    // myS1.mySourceTag = new Tag(Musedata.Selfmade, "944concat");
    // ScoreIO.write(myS1);
  }
}
