// code by jph
package usr.pub.nrm;

import java.io.File;

import tpf.dat.Exports;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;

public class WtcReadable {
  public static void main(String[] args) {
    Musedata myMusedata = Musedata.of("User_WtcReadable");
    System.out.println(myMusedata);
    for (Tag myTag : myMusedata.getTagList()) {
      System.out.println(myTag);
      Score myScore = ScoreIO.read(myTag);
      File myDir = Exports.withoutUi(Encoding.LILYPOND, myScore, myTag);
      System.out.println(myDir);
    }
  }
}
