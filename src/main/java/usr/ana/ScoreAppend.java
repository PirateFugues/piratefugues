// code by jph
package usr.ana;

import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
import tpf.dat.TagIO;

class ScoreAppend {
  public static void main(String[] args) {
    Score myS1 = TagIO.read(Tag.findByTitle("bwv944_1a"));
    Score myS2 = TagIO.read(Tag.findByTitle("bwv944_1b"));
    myS1.voices.addAll(myS2.voices);
    // myS1.mySourceTag = new Tag(Musedata.Selfmade, "944concat");
    // ScoreIO.write(myS1);
  }
}
