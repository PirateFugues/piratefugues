// code by jph
package usr.dat.jrp;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.Division;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.PathName;
import sys.DesktopHelper;
import tpf.cfg.ExportStatic;

public class JosquinListing {
  final HtmlUtf8 myHtmlUtf8;
  final JosquinProject myJosquinProject = new JosquinProject();

  public JosquinListing() throws IOException {
    myHtmlUtf8 = HtmlUtf8.page(new File(ExportStatic.INSTANCE.dumpOf(getClass()), "index.html").toPath());
  }

  void accept(List<Score> myList) {
    String color = myList.size() == 1 ? "#c0ffc0" : "#ffa0a0";
    myHtmlUtf8.append("<td bgcolor=" + color + ">\n");
    myHtmlUtf8.append(myList.size());
    myHtmlUtf8.append("<td>\n");
    myHtmlUtf8.append("<table border=1>\n");
    myHtmlUtf8.append("<tr>\n");
    myHtmlUtf8.append("<th>#m\n");
    myHtmlUtf8.append("<th>q,m\n");
    myHtmlUtf8.append("<th>division\n");
    myHtmlUtf8.append("<th>key,mode\n");
    myHtmlUtf8.append("<th>tempo\n");
    myHtmlUtf8.append("<th>clefs\n");
    myHtmlUtf8.append("<th>title\n");
    myHtmlUtf8.append("<th>comment\n");
    for (Score myScore : myList) {
      myHtmlUtf8.append("<tr>\n");
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append(myScore.measures());
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append(myScore.quarter + "," + myScore.measure() + "," + myScore.getMeter());
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append(Division.toPlainString(myScore.division.getList()));
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append(myScore.keySignature.toStringUnicode() + " " + myScore.keyMode());
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append("" + myScore.bpm);
      // ---
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append("" + myScore.voices.stream().map(v -> v.clef).map(c -> c.toString().toLowerCase()).collect(Collectors.toList()));
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append(myScore.title);
      myHtmlUtf8.append("<td>\n");
      myHtmlUtf8.append(myScore.comment);
      myHtmlUtf8.append("</tr>\n");
    }
    myHtmlUtf8.append("</table>\n");
  }

  void append(File myFile) {
    PathName pathName = PathName.of(myFile.toPath());
    // Filename myFilename = new Filename(myFile);
    System.out.println(myFile);
    myHtmlUtf8.append("<tr>\n");
    myHtmlUtf8.append("<td>\n");
    myHtmlUtf8.append(pathName.title());
    JosquinSplit myJosquinSplit = new JosquinSplit(this::accept);
    myJosquinSplit.processXml(myFile);
    myHtmlUtf8.append("</tr>\n");
  }

  void run() {
    myHtmlUtf8.append("<table>\n");
    myJosquinProject.streamMscoreXmlFiles().forEach(this::append);
    myHtmlUtf8.append("</table>\n");
    myHtmlUtf8.close();
    DesktopHelper.open(myHtmlUtf8.path);
  }

  static void main() throws IOException {
    JosquinListing myJosquinListing = new JosquinListing();
    myJosquinListing.myJosquinProject.limit = 50;
    myJosquinListing.run();
  }
}
