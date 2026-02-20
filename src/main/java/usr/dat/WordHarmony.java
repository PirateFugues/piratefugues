// code by jph
package usr.dat;

import java.io.File;
import java.io.IOException;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.scr.Score;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.Overview;

// intention is to make musical dictionary: which words occur on which "chords"
class WordHarmony extends Overview {
  File myRoot = ExportStatic.INSTANCE.dumpOf(getClass());
  HtmlUtf8 myHtmlUtf8;

  public WordHarmony() throws IOException {
    myHtmlUtf8 = HtmlUtf8.page(new File(myRoot, "wordharmony.html").toPath());
  }

  @Override
  public void beforeAll(int total) {
    myHtmlUtf8.append("<table>\n");
  }

  @Override
  public void visit(Tag tag) {
    Score myScore = TagIO.read(tag);
    if (!myScore.text.isEmpty()) {
      // text might contain HTML control characters!
      myHtmlUtf8.append("<tr><td>" + tag + "<td>" + myScore.text + "</tr>\n");
    }
  }

  @Override
  public void close() {
    myHtmlUtf8.close();
  }

  @Override
  public void openAction() {
    GlobalSwitch.open(myHtmlUtf8.file());
  }
}
