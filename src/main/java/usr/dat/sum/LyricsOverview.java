// code by jph
package usr.dat.sum;

import java.util.Arrays;
import java.util.Collections;
import java.util.NavigableMap;

import javax.swing.ImageIcon;

import sys.gui.ComponentFactory;
import sys.io.XmlWriter;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;
import tpf.eng.mus.LyricsFormatter;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.gui.dat.MusedataProgressBar;

public class LyricsOverview extends CommonOverviewHtml {
  @Override
  public void visit(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    appendTagScoreLine(myTag, myScore);
    for (Voice myVoice : myScore.voices)
      flushText(myVoice.lyric);
    flushText(myScore.text);
  }

  void flushText(NavigableMap<Integer, String> myNavigableMap) {
    LyricsFormatter myLyricsFormatter = new LyricsFormatter(myNavigableMap, true);
    for (int pass : new IntRange(myLyricsFormatter.max_pass)) {
      appendln("<p>");
      appendln("<b>" + pass + "</b> ");
      myLyricsFormatter.getStream(pass).forEach(myLyricString -> appendln(XmlWriter.convertChars(myLyricString.myString)));
      appendln("</p>");
    }
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.abc.gif");
  }

  public static void main(String[] args) {
    // quickTest(new LyricsOverview());
    OverviewHtml myOverviewHtml = new LyricsOverview();
    myOverviewHtml.setOpenWhenDone();
    MusedataIterator.over(Collections.singleton(Musedata.of("Bach_SchemellisSongs")), // Bach_Cantatas Haendel_Ariodant Haendel_Clori
        Arrays.asList(myOverviewHtml, new MusedataProgressBar()));
  }
}
