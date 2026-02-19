// code by jph
package usr.dat.sum;

import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;

import javax.swing.ImageIcon;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.lyr.LyricsFormatter;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.MusedataIterator;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.OverviewHtml;
import tpf.gui.ComponentFactory;
import tpf.gui.dat.MusedataProgressBar;

public class LyricsOverview extends CommonOverviewHtml {
  @Override
  public void visit(Tag tag) {
    Score score = TagIO.read(tag);
    appendTagScoreLine(tag, score);
    for (Voice myVoice : score.voices)
      flushText(myVoice.lyric);
    flushText(score.text);
  }

  void flushText(NavigableMap<Integer, String> navigableMap) {
    LyricsFormatter myLyricsFormatter = new LyricsFormatter(navigableMap, true);
    for (int pass : IntRange.positive(myLyricsFormatter.max_pass)) {
      appendln("<p>");
      appendln("<b>" + pass + "</b> ");
      myLyricsFormatter.getStream(pass).forEach(myLyricString -> appendln(FriendlyFormat.convertChars(myLyricString.string)));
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
    MusedataIterator.over(Collections.singleton(Musedatas.of("Bach_SchemellisSongs")), // Bach_Cantatas Haendel_Ariodant Haendel_Clori
        List.of(myOverviewHtml, new MusedataProgressBar()));
  }
}
