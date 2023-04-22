// code by jph
package usr.dat;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;

class MidiScoreReaderTest {
  public static void main(String[] args) {
    Tag myTag = Tag.findByTitle("bwv1006_6");
    System.out.println(myTag + " " + myTag.getEncoding());
    ScoreIO.read(myTag);
  }
}
