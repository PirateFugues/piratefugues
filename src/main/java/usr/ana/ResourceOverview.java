// code by jph
package usr.ana;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;

import javax.swing.ImageIcon;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.lyr.LyricsFormatter;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.can.Canon;
import tpf.dat.sum.OverviewHtml;
import tpf.gui.ComponentFactory;
import tpf.gui.dat.MusedataProgressBar;

public class ResourceOverview extends OverviewHtml {
  // ??? class is a big piece of work but luxury, lilypond pages should be buffered somewhere
  File myDataDirectory;
  int count;

  @Override
  protected void enter_protected(Musedata musedata) {
    myDataDirectory = new File(getDirectory(), musedata.toString());
    myDataDirectory.mkdir();
    count = 0;
  }

  @Override
  public void visit(Tag tag) {
    Score score = TagIO.read(tag);
    appendln("<h2>" + score.title + "</h2>");
    appendln("<table border=0><tr>");
    appendln("<th>" + tag.title);
    // appendln("<td>" + myScore.comment);
    // appendln("<td>" + myScore.process);
    // appendln("<th>" + myScore.myKeySignature.type + "=" + myScore.myKeySignature);
    appendln("<th>" + score.keyMode());
    // appendln("<td>" + "v=" + myScore.voices());
    appendln("<td>");
    try {
      File myFile = new File(myDataDirectory, tag.title + "." + Encoding.MIDI.extension());
      ScoreIO.write(myFile.toPath(), score);
      appendln("<a href='" + tag.musedata + "/" + myFile.getName() + "'>midi</a>");
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    appendln("</table>&nbsp;");
    System.out.println(getDirectory());
    if (count < 2)
      try {
        ++count;
        LilypondPreviewImage myLilypondPreview = new LilypondPreviewImage(tag.title, score, new LilypondParam());
        File myFile = myLilypondPreview.moveTo(myDataDirectory);
        // appendln(myDataDirectory.toString());
        appendln("<img src='" + tag.musedata + "/" + myFile.getName() + "'>");
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    for (Voice myVoice : score.voices)
      flushText(myVoice.lyric);
    // flushText(myScore.text);
    // {
    // LyricsFormatter myScoreLyrics = new LyricsFormatter(myScore.text, true);
    // for (int pass = 0; pass < myScoreLyrics.max_pass; ++pass) {
    // appendln("<p>");
    // appendln("<b>" + pass + "</b> ");
    // myScoreLyrics.getStream(pass).forEach(ls -> appendln(MusicXmlWriter.replaceLtGt(ls.myString)));
    // appendln("</p>");
    // }
    // }
  }

  void flushText(NavigableMap<Integer, String> myNavigableMap) {
    LyricsFormatter myLyricsFormatter = new LyricsFormatter(myNavigableMap, true);
    for (int pass : IntRange.positive(myLyricsFormatter.max_pass)) {
      appendln("<p>");
      // appendln("<b>" + pass + "</b> ");
      myLyricsFormatter.getStream(pass).forEach(ls -> appendln(FriendlyFormat.convertChars(ls.string)));
      appendln("</p>");
    }
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.ntp.gif");
  }

  @Override
  public String getToolTipText() {
    return "midi, lyrics, and lilypond fusion";
  }

  public static void exportJans() {
    OverviewHtml myOverviewHtml = new ResourceOverview();
    myOverviewHtml.setOpenWhenDone();
    Set<Musedata> mySet = Collections.singleton(Musedatas.of("Bach_SchemellisSongs"));
    mySet = new Canon("ScriptHakenberg").musedataSet;
    MusedataIterator.over(mySet, //
        List.of(myOverviewHtml, new MusedataProgressBar()));
  }

  public static void main(String[] args) {
    // quickTest(new ResourceOverview());
    exportJans();
  }
}
