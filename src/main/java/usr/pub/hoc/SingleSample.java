// code by jph
package usr.pub.hoc;

import java.io.File;

import tpf.dat.Exports;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.Encoding;

class SingleSample {
  public static void main(String[] args) {
    Musedata myMusedata = Musedatas.of("Hakenberg_SchemelliReview");
    Tag myTag = Tag.from(myMusedata, "sch0450");
    // Tag myTag = Tag.from(myMusedata, "sch0479");
    Score myScore = ScoreIO.read(myTag);
    // Score myClone = Acciaccaturas.replaceAll(myScore);
    File myFile = Exports.withoutUi(Encoding.LILYPOND, myScore, myTag);
    System.out.println(myFile);
  }
}
