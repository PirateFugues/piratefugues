// code by jph
package usr.pub.hoc;

import java.io.File;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.scr.Score;
import tpf.dat.Exports;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

class SingleSample {
  public static void main(String[] args) {
    Musedata myMusedata = Musedatas.of("Hakenberg_SchemelliReview");
    Tag tag = Tag.from(myMusedata, "sch0450");
    Score score = TagIO.read(tag);
    // Score myClone = Acciaccaturas.replaceAll(myScore);
    File myFile = Exports.withoutUi(Encoding.LILYPOND_PDF, score, tag);
    System.out.println(myFile);
  }
}
