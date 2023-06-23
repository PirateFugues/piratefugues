// code by jph
package usr.ana;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.NavigableMap;
import java.util.Set;

import javax.swing.ImageIcon;

import eng.Voice;
import eng.gui.ComponentFactory;
import sys.io.XmlWriter;
import sys.mat.IntRange;
import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;
import tpf.dep.Score;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;
import tpf.enc.MidiFormat;
import tpf.eng.mus.LyricsFormatter;
import tpf.gui.dat.MusedataProgressBar;

public class ResourceOverview extends OverviewHtml {
  // ??? class is a big piece of work but luxury, lilypond pages should be buffered somewhere
  File myDataDirectory;
  int count;

  @Override
  protected void enter_protected(Musedata myMusedata) {
    myDataDirectory = new File(getDirectory(), myMusedata.toString());
    myDataDirectory.mkdir();
    count = 0;
  }

  @Override
  public void visit(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    appendln("<h2>" + myScore.title + "</h2>");
    appendln("<table border=0><tr>");
    appendln("<th>" + myTag.title);
    // appendln("<td>" + myScore.comment);
    // appendln("<td>" + myScore.process);
    // appendln("<th>" + myScore.myKeySignature.type + "=" + myScore.myKeySignature);
    appendln("<th>" + myScore.keyMode);
    // appendln("<td>" + "v=" + myScore.voices());
    appendln("<td>");
    try {
      File myFile = new File(myDataDirectory, myTag.title + "." + Encoding.MIDI.appendix);
      MidiFormat.putFile(myFile, myScore, ExportOptions.natural(myScore));
      appendln("<a href='" + myTag.musedata + "/" + myFile.getName() + "'>midi</a>");
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    appendln("</table>&nbsp;");
    System.out.println(getDirectory());
    if (count < 2)
      try {
        ++count;
        LilypondPreviewImage myLilypondPreview = new LilypondPreviewImage(myTag.title, myScore, ExportOptions.natural(myScore));
        File myFile = myLilypondPreview.moveTo(myDataDirectory);
        // appendln(myDataDirectory.toString());
        appendln("<img src='" + myTag.musedata + "/" + myFile.getName() + "'>");
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    for (Voice myVoice : myScore.voices)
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
      myLyricsFormatter.getStream(pass).forEach(ls -> appendln(XmlWriter.convertChars(ls.myString)));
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
        Arrays.asList(myOverviewHtml, new MusedataProgressBar()));
  }

  public static void main(String[] args) {
    // quickTest(new ResourceOverview());
    exportJans();
  }
}
