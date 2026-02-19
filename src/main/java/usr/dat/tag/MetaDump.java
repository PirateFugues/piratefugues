// code by jph
package usr.dat.tag;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.scr.Score;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.cfg.TpfLocal;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.Overview;
import tpf.gui.dat.MusedataProgressBar;

class MetaDump extends Overview {
  HtmlUtf8 htmlUtf8;

  @Override
  public void beforeAll(int total) {
    try {
      htmlUtf8 = HtmlUtf8.page(new File(LocalStatic.dumpOf(getClass()), "index.html").toPath());
    } catch (IOException e) {
      e.printStackTrace();
    }
    htmlUtf8.append("<table border=1>\n");
  }

  @Override
  public void visit(Tag tag) {
    htmlUtf8.append("<tr>");
    htmlUtf8.append("<td><b>" + tag.title + "</b>");
    htmlUtf8.append("<td><small>" + tag.musedata + "</small>");
    htmlUtf8.append("<td><small>" + tag.getEncoding().toString().toLowerCase() + "</small>");
    try {
      Score myScore = TagIO.read(tag);
      htmlUtf8.append("<td>" + myScore.title);
      htmlUtf8.append("<td>" + myScore.comment);
      htmlUtf8.append("<td>" + myScore.process);
      htmlUtf8.append("<td>" + myScore.voices());
      htmlUtf8.append("<td>" + myScore.keySignature);
    } catch (Exception exception) {
      exception.printStackTrace();
      htmlUtf8.append("<td bgcolor='#ffa0a0'>" + exception.getMessage());
    }
    htmlUtf8.append("</tr>\n");
  }

  @Override
  public void close() {
    htmlUtf8.close();
  }

  @Override
  protected void openAction() {
    GlobalSwitch.open(htmlUtf8.file());
  }

  public static void main(String[] args) {
    Overview overview = new MetaDump();
    overview.setOpenWhenDone();
    // ---
    SortedMap<String, Tag> sortedMap = new TreeMap<>();
    Musedata.toTagStream(TpfLocal.INSTANCE.composers.fromString("Bach").getList()).forEach(tag -> {
      final String key = tag.title;
      if (sortedMap.containsKey(key)) {
        String string = "duplicate " + tag.toString() + " " + sortedMap.get(key);
        // throw new RuntimeException(myString);
        System.out.println(string);
      }
      sortedMap.put(key, tag);
    });
    TagIterator.over(sortedMap.values(), List.of(overview, new MusedataProgressBar()));
  }
}
