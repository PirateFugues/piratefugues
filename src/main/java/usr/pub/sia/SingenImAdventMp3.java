// code by jph
package usr.pub.sia;

import java.io.File;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.FileNameJoin;
import sys.dat.CharsetGerman;
import sys.io.FileUtils;
import tpf.dat.Exports;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

enum SingenImAdventMp3 {
  ;
  static final File root = new File("/media/datahaki/data/djtascha_de/singen-im-advent-3");

  public static void mp3Copy(Tag tag) {
    File myDir = Exports.getFormatFile(Encoding.MIDI, tag.title);
    File mySrc = new File(myDir, tag.title + ".mp3");
    Score myScore = TagIO.read(tag);
    final String title = tag.title.substring(5) + "-" + FriendlyFormat.safeFileTitle(CharsetGerman.to7bit(myScore.title.replace(' ', '_')));
    File myDst = FileNameJoin.of(root, "mp3", title + ".mp3");
    try {
      boolean write = FileUtils.copyFileIfDifferent(mySrc, myDst);
      if (write)
        System.out.println(myDst);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  public static void trDump(Tag tag) {
    Score myScore = TagIO.read(tag);
    System.out.print("<tr>");
    final String title = tag.title.substring(5) + "-" + FriendlyFormat.safeFileTitle(CharsetGerman.to7bit(myScore.title.replace(' ', '_')));
    System.out.print("<td><a href='mp3/" + title + ".mp3'>mp3</a>");
    System.out.print("<td>" + tag.title.substring(5));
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
