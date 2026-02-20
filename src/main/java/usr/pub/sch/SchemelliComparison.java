// code by jph
package usr.pub.sch;

import java.io.File;
import java.io.IOException;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.scr.Score;
import sys.DesktopHelper;
import sys.mat.IntRange;
import tpf.cfg.ExportStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class SchemelliComparison {
  final Musedata r1 = Musedatas.of("Bach_SchemellisSongs");
  final Musedata r2 = Musedatas.of("Schemelli_Transcriptions");
  final Musedata r3 = Musedatas.of("Schemelli_PianoEdition");

  public SchemelliComparison() throws IOException {
    File myDir = ExportStatic.INSTANCE.dumpOf(getClass());
    File file = new File(myDir, "index.html");
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(file.toPath())) {
      myHtmlUtf8.append("<table border=1>\n");
      for (int bwv : IntRange.closed(439, 507)) {
        Tag t1 = r1.getTagStream().filter(t -> t.title.substring(4, 7).equals("" + bwv)).findFirst().get();
        Tag t2 = r2.getTagStream().filter(t -> t.title.substring(4, 7).equals("" + bwv)).findFirst().get();
        Tag t3 = r3.getTagStream().filter(t -> t.title.substring(4, 7).equals("" + bwv)).findFirst().orElse(null);
        System.out.println(t1 + " " + t2);
        myHtmlUtf8.append("<tr><td>" + bwv + "\n");
        {
          Score s1 = TagIO.read(t1);
          Score s2 = TagIO.read(t2);
          if (s1.keySignature != s2.keySignature) {
            myHtmlUtf8.append("<td>" + s1.keySignature);
            myHtmlUtf8.append("<td>" + s2.keySignature);
          } else
            myHtmlUtf8.append("<td><td>");
          // ---
          if (s1.keyMode() != s2.keyMode()) {
            myHtmlUtf8.append("<td>" + s1.keyMode());
            myHtmlUtf8.append("<td>" + s2.keyMode());
          } else
            myHtmlUtf8.append("<td><td>");
          // ---
          if (!s1.division.equals(s2.division)) {
            myHtmlUtf8.append("<td>" + s1.division);
            myHtmlUtf8.append("<td>" + s2.division);
          } else
            myHtmlUtf8.append("<td><td>");
          if (t3 != null) {
            Score s3 = TagIO.read(t3);
            if (s1.keySignature != s3.keySignature)
              myHtmlUtf8.append("<td>" + s3.keySignature);
            else
              myHtmlUtf8.append("<td>");
            // ---
            if (s1.keyMode() != s3.keyMode())
              myHtmlUtf8.append("<td>" + s3.keyMode());
            else
              myHtmlUtf8.append("<td>");
            // ---
            if (!s1.division.equals(s3.division))
              myHtmlUtf8.append("<td>" + s3.division);
            else
              myHtmlUtf8.append("<td>");
          }
          myHtmlUtf8.append("</tr>\n");
        }
      }
      myHtmlUtf8.append("</table>\n");
    }
    DesktopHelper.open(file.toPath());
  }

  static void main() throws IOException {
    new SchemelliComparison();
  }
}
