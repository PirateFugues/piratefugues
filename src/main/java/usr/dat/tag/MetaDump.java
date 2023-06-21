// code by jph
package usr.dat.tag;

import java.io.File;
import java.util.Arrays;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.Overview;
import tpf.dep.Score;
import tpf.gui.dat.MusedataProgressBar;

class MetaDump extends Overview {
  HtmlUtf8 htmlUtf8;

  @Override
  public void start(int total) {
    htmlUtf8 = HtmlUtf8.page(new File(LocalStatic.dumpOf(getClass()), "index.html"));
    htmlUtf8.append("<table border=1>\n");
  }

  @Override
  public void visit(Tag tag) {
    htmlUtf8.append("<tr>");
    htmlUtf8.append("<td><b>" + tag.title + "</b>");
    htmlUtf8.append("<td><small>" + tag.musedata + "</small>");
    htmlUtf8.append("<td><small>" + tag.getEncoding().toString().toLowerCase() + "</small>");
    try {
      Score myScore = ScoreIO.read(tag);
      htmlUtf8.append("<td>" + myScore.title);
      htmlUtf8.append("<td>" + myScore.comment);
      htmlUtf8.append("<td>" + myScore.process);
      htmlUtf8.append("<td>" + myScore.voices());
      htmlUtf8.append("<td>" + myScore.keySignature);
    } catch (Exception myException) {
      myException.printStackTrace();
      htmlUtf8.append("<td bgcolor='#ffa0a0'>" + myException.getMessage());
    }
    htmlUtf8.append("</tr>\n");
  }

  @Override
  public void close() {
    htmlUtf8.close();
  }

  @Override
  protected void openAction() {
    GlobalSwitch.open(htmlUtf8.file);
  }

  public static void main(String[] args) {
    Overview overview = new MetaDump();
    overview.setOpenWhenDone();
    // ---
    SortedMap<String, Tag> sortedMap = new TreeMap<>();
    Musedata.toTagStream(Composers.fromString("Bach").getList()).forEach(myTag -> {
      final String key = myTag.title;
      if (sortedMap.containsKey(key)) {
        String string = "duplicate " + myTag.toString() + " " + sortedMap.get(key);
        // throw new RuntimeException(myString);
        System.out.println(string);
      }
      sortedMap.put(key, myTag);
    });
    TagIterator.over(sortedMap.values(), Arrays.asList(overview, new MusedataProgressBar()));
  }
}
