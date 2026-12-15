// code by jph
package usr.pub.sch;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.bridge.midi.MidiInstrument;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.lyr.LyricsFormatter;
import ch.alpine.sonata.scr.Score;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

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
      final Score scoreA = TagIO.read(myEntry.getKey());
      if (myEntry.getValue() == null) {
        scoreA.voices.add(1, new Voice());
        scoreA.voices.add(1, new Voice());
        ScoreIO.write(new File(myDest.directory, "tow" + key.title.substring(3) + ".nvm").toPath(), scoreA);
      } //
      else {
        Tag tag = myEntry.getValue();
        Score scoreB = TagIO.read(tag);
        scoreB.title = scoreA.title;
        scoreB.setKeyMode(scoreA.keyMode());
        boolean eqlen = scoreA.ticks() == scoreB.ticks();
        if (eqlen) {
          scoreB.voices.get(0).lyric.clear();
          scoreB.voices.get(0).lyric.putAll(scoreA.voices.get(0).lyric);
          scoreB.voices.get(0).midiInstrument = MidiInstrument.FRENCH_HORN;
          scoreB.voices.get(1).midiInstrument = MidiInstrument.GRAND_PIANO;
          scoreB.voices.get(2).midiInstrument = MidiInstrument.GRAND_PIANO;
          scoreB.voices.get(3).midiInstrument = MidiInstrument.CHURCH_ORGAN;
          ScoreIO.write(tag.file.toPath(), scoreB);
          System.out.println(tag);
        }
      }
    }
  }

  public File toHtml() throws IOException {
    File root = ExportStatic.INSTANCE.dumpOf(getClass());
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(new File(root, "index.htm").toPath())) {
      myHtmlUtf8.append("<table>");
      for (Entry<Tag, Tag> myEntry : myMap.entrySet()) {
        Score myScoreA = TagIO.read(myEntry.getKey());
        myHtmlUtf8.append("<tr>");
        myHtmlUtf8.append("<td>" + myEntry.getKey().title);
        if (myEntry.getValue() != null) {
          Score myScoreB = TagIO.read(myEntry.getValue());
          myHtmlUtf8.append("<td>" + myScoreA.title + "<br/>" + myScoreB.title);
          myHtmlUtf8.append("<td>" + myScoreA.comment + "<br/>" + myScoreB.comment);
          myHtmlUtf8.append("<td>" + myScoreA.voices() + "<br/>" + myScoreB.voices());
          myHtmlUtf8.append("<td>" + myScoreA.keySignature + "<br/>" + myScoreB.keySignature);
          myHtmlUtf8.append("<td>" + myScoreA.keyMode() + "<br/>" + myScoreB.keyMode());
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
      return myHtmlUtf8.file();
    }
  }

  static void main() throws IOException {
    SchemelliSongsSetup mySchemellisSongs = new SchemelliSongsSetup();
    // mySchemellisSongs.keyWritesValue();
    GlobalSwitch.open(mySchemellisSongs.toHtml());
  }
}
