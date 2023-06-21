// code by jph
package usr.pub.sch;

import java.io.File;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import eng.Voice;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mus.LyricsFormatter;

class SchemelliSongsSetup {
  final Musedata myDest = Musedatas.of("User_SchemellisSongs"); // Misc_SchemellisSongs
  Map<Tag, Tag> myMap = new TreeMap<>();

  SchemelliSongsSetup() {
    Musedata myMusedata = Musedatas.of("Bach_SchemellisSongs");
    myMusedata.getTagStream().forEach(key -> myMap.put(key, Tag.from(myDest, "tow" + key.title.substring(3))));
  }

  public void keyWritesValue() {
    for (Entry<Tag, Tag> myEntry : myMap.entrySet()) {
      Tag key = myEntry.getKey();
      final Score myScoreA = ScoreIO.read(myEntry.getKey());
      if (myEntry.getValue() == null) {
        myScoreA.voices.add(1, new Voice());
        myScoreA.voices.add(1, new Voice());
        ScoreIO.write(new File(myDest.directory, "tow" + key.title.substring(3) + ".nvm"), myScoreA);
      } //
      else {
        Tag myTag = myEntry.getValue();
        Score myScoreB = ScoreIO.read(myTag);
        myScoreB.title = myScoreA.title;
        myScoreB.keyMode = myScoreA.keyMode;
        boolean eqlen = myScoreA.ticks() == myScoreB.ticks();
        if (eqlen) {
          myScoreB.voices.get(0).lyric.clear();
          myScoreB.voices.get(0).lyric.putAll(myScoreA.voices.get(0).lyric);
          myScoreB.voices.get(0).channel = 2;
          myScoreB.voices.get(1).channel = 1;
          myScoreB.voices.get(2).channel = 1;
          myScoreB.voices.get(3).channel = 0;
          ScoreIO.write(myTag.file, myScoreB);
          System.out.println(myTag);
        }
      }
    }
  }

  public File toHtml() {
    File root = LocalStatic.dumpOf(getClass());
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(new File(root, "index.htm"))) {
      myHtmlUtf8.append("<table>");
      for (Entry<Tag, Tag> myEntry : myMap.entrySet()) {
        Score myScoreA = ScoreIO.read(myEntry.getKey());
        myHtmlUtf8.append("<tr>");
        myHtmlUtf8.append("<td>" + myEntry.getKey().title);
        if (myEntry.getValue() != null) {
          Score myScoreB = ScoreIO.read(myEntry.getValue());
          myHtmlUtf8.append("<td>" + myScoreA.title + "<br/>" + myScoreB.title);
          myHtmlUtf8.append("<td>" + myScoreA.comment + "<br/>" + myScoreB.comment);
          myHtmlUtf8.append("<td>" + myScoreA.voices() + "<br/>" + myScoreB.voices());
          myHtmlUtf8.append("<td>" + myScoreA.keySignature + "<br/>" + myScoreB.keySignature);
          myHtmlUtf8.append("<td>" + myScoreA.keyMode + "<br/>" + myScoreB.keyMode);
          myHtmlUtf8.append("<td>" + myScoreA.division + "<br/>" + myScoreB.division);
          myHtmlUtf8.append("<td>" + myScoreA.ticks() + "<br/>" + myScoreB.ticks());
          myHtmlUtf8.append("<td>" + myScoreA.allNotes().count() + "<br/>" + myScoreB.allNotes().count());
          LyricsFormatter myLyricsFormatterA = new LyricsFormatter(myScoreA.voices.get(0).lyric, true);
          LyricsFormatter myLyricsFormatterB = new LyricsFormatter(myScoreB.voices.get(0).lyric, true);
          myHtmlUtf8.append("<td>" + myLyricsFormatterA.list.equals(myLyricsFormatterB.list));
          myHtmlUtf8.append("\n");
        }
      }
      myHtmlUtf8.append("</table>");
      return myHtmlUtf8.file;
    }
  }

  public static void main(String[] args) {
    SchemelliSongsSetup mySchemellisSongs = new SchemelliSongsSetup();
    // mySchemellisSongs.keyWritesValue();
    GlobalSwitch.open(mySchemellisSongs.toHtml());
  }
}
