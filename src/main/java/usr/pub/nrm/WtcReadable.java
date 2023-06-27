// code by jph
package usr.pub.nrm;

import java.io.File;

import eng.enc.Encoding;
import eng.scr.Score;
import tpf.dat.Exports;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

public class WtcReadable {
  public static void main(String[] args) {
    Musedata myMusedata = Musedatas.of("User_WtcReadable");
    System.out.println(myMusedata);
    for (Tag tag : myMusedata.getTagList()) {
      System.out.println(tag);
      Score myScore = ScoreIO.read(tag);
      File myDir = Exports.withoutUi(Encoding.LILYPOND, myScore, tag);
      System.out.println(myDir);
    }
  }
}
