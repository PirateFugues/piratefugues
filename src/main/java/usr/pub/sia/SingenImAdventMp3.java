// code by jph
package usr.pub.sia;

import java.io.File;

import sys.dat.CharsetGerman;
import sys.io.FileUtils;
import tpf.dat.Exports;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.Encoding;

enum SingenImAdventMp3 {
  ;
  static final File root = new File("/media/datahaki/data/djtascha_de/singen-im-advent-3");

  public static void mp3Copy(Tag myTag) {
    File myDir = Exports.getFormatFile(Encoding.MIDI, myTag.title);
    File mySrc = new File(myDir, myTag.title + ".mp3");
    Score myScore = ScoreIO.read(myTag);
    final String title = myTag.title.substring(5) + "-" + ScoreIO.reduce(CharsetGerman.to7bit(myScore.title.replace(' ', '_')));
    File myDst = new File(root, "mp3" + File.separator + title + ".mp3");
    try {
      boolean write = FileUtils.copyFileIfDifferent(mySrc, myDst);
      if (write)
        System.out.println(myDst);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  public static void trDump(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    System.out.print("<tr>");
    final String title = myTag.title.substring(5) + "-" + ScoreIO.reduce(CharsetGerman.to7bit(myScore.title.replace(' ', '_')));
    System.out.print("<td><a href='mp3/" + title + ".mp3'>mp3</a>");
    System.out.print("<td>" + myTag.title.substring(5));
    System.out.print("<td>" + CharsetGerman.toHtml(myScore.title));
    System.out.print("<td><audio controls><source src='mp3/" + title + ".mp3' type='audio/mpeg' /></audio>");
    System.out.print("<td>" + CharsetGerman.toHtml(myScore.comment));
    System.out.println("</tr>");
  }

  public static void main(String[] args) {
    Musedata myMusedata = Musedatas.of("Misc_SingenImAdvent3");
    myMusedata.getTagStream().forEach(SingenImAdventMp3::mp3Copy);
    myMusedata.getTagStream().forEach(SingenImAdventMp3::trDump);
  }
}
