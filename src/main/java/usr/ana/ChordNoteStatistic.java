// code by jph
package usr.ana;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.utl.ChordCoverage;
import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.enc.utl.ScoreChords;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.ChromaticAscii;
import ch.alpine.sonata.tri.ChromaticFormat;
import ch.alpine.sonata.tri.ChromaticUnicode;
import ch.alpine.sonata.tri.SheafFormat;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.utl.Normalization;
import sys.dat.BivariateMap;
import sys.mat.Ratio;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.TpfLocal;
import tpf.dat.Musedata;
import tpf.dat.TagIO;
import tpf.eng.mod.ScoreChordsExt;

// TODO TPF make part of analysis
class ChordNoteStatistic {
  static final File root = ExportStatic.INSTANCE.dumpOf(ChordNoteStatistic.class);
  // ---
  final TriadFormat triadFormat;
  final BivariateMap<Triad, Natur, Integer> bivariateMap = new BivariateMap<>(0);
  final Map<Triad, Integer> map = new HashMap<>();

  public ChordNoteStatistic(TriadFormat triadFormat) {
    this.triadFormat = triadFormat;
  }

  void feed(Score score) {
    Normalization.keySignature0(score);
    SortedMap<ScoreEntry, Natur> myNoteMap = new TreeMap<>();
    {
      int voice = 0;
      for (Voice myVoice : score.voices) {
        NavigableMap<Integer, Note> navigableMap = myVoice.getNoteMapAbsolute();
        for (Entry<Integer, Note> myEntry : navigableMap.entrySet()) {
          myNoteMap.put(new ScoreEntry(myEntry.getKey(), voice), Natur.fromPitch(myEntry.getValue().tone().pitch()));
        }
        ++voice;
      }
    }
    // ScoreChords myScoreChords = ScoreChords.instance(myScore);
    Theory theory = Theory.uniform;
    ScoreChords mh = ScoreChords.musthave(theory);
    CoverageBundle myCoverageBundle = new CoverageBundle(ScoreChordsExt.updateCoverage(mh, score));
    ScoreChords in = ScoreChords.instance(theory);
    CoverageBundle myCoverageRestpo = new CoverageBundle(ScoreChordsExt.updateCoverage(in, score));
    for (int myInt : myCoverageBundle.navigableMap.keySet()) {
      Integer myHi = myCoverageRestpo.navigableMap.higherKey(myInt);
      if (myHi != null) {
        int hi = myHi;
        final int upper = myInt + score.measure();
        if (hi <= upper) {
          // hi = Math.min(upper, hi);
          List<ChordCoverage> myList = myCoverageBundle.navigableMap.get(myInt).lastEntry().getValue();
          if (myList.size() != 1) {
            for (ChordCoverage myChordCoverage : myList)
              System.out.println(myChordCoverage.getChord());
            throw new RuntimeException();
          }
          ChordCoverage myChordCoverage = myList.get(0);
          Triad triad = myChordCoverage.getChord().triad();
          map.put(triad, map.containsKey(triad) ? map.get(triad) + 1 : 1);
          for (Entry<ScoreEntry, Natur> myEntry : myNoteMap.subMap(ScoreEntry.ticksMark(myInt), ScoreEntry.ticksMark(hi)).entrySet()) {
            // int ticks = myEntry.getKey().ticks;
            Natur myNatur = myEntry.getValue();
            bivariateMap.put(triad, myNatur, bivariateMap.get(triad, myNatur) + 1);
          }
        }
        // System.out.println(myChord + " " + .size());
      }
    }
  }

  public static File toHtml(List<ChordNoteStatistic> myList) throws IOException {
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(new File(root, "index.html").toPath())) {
      myHtmlUtf8.append("<table border=1>\n");
      ChromaticFormat myChromaticFormat = new ChromaticFormat(KeySignature.C, new ChromaticUnicode());
      myHtmlUtf8.append("<tr><td><td><td>");
      for (Natur myNatur : Natur.values())
        myHtmlUtf8.append("<th>" + myNatur);
      myHtmlUtf8.append("<td></tr>\n");
      StringBuilder myNameBuffer = new StringBuilder();
      StringBuilder myStringBuffer = new StringBuilder();
      myStringBuffer.append("{");
      myNameBuffer.append("{");
      for (Triad triad : Triad.values()) {
        boolean myBoolean = true;
        for (ChordNoteStatistic myChordNoteStatistic : myList) {
          myHtmlUtf8.append("<tr>\n");
          if (myBoolean) {
            myHtmlUtf8.append("<th rowspan=" + myList.size() + ">\n");
            myHtmlUtf8.append(myChromaticFormat.format(triad));
            // myBoolean = false;
          }
          myHtmlUtf8.append("<th>\n");
          final String myName = myChordNoteStatistic.triadFormat.format(triad);
          myHtmlUtf8.append(myName);
          myHtmlUtf8.append("<td>\n");
          final int sum = myChordNoteStatistic.map.containsKey(triad) ? myChordNoteStatistic.map.get(triad) : 0;
          int max = 0;
          for (Natur myNatur : triad.set()) {
            max = Math.max(myChordNoteStatistic.bivariateMap.get(triad, myNatur), max);
          }
          myHtmlUtf8.append("<small>" + sum + "</small>");
          myStringBuffer.append("{");
          for (Natur natur : Natur.values()) {
            int myInt = myChordNoteStatistic.bivariateMap.get(triad, natur);
            Ratio myRatio = new Ratio(myInt, Math.max(1, max + 1));
            int prc = (int) (myRatio.toDouble() * 100);
            myStringBuffer.append(prc + ", ");
            // ---
            Color myColor = new Color(255, 192, 192);
            // boolean cv = myChord.covering.contains(myNatur);
            // if (cv)
            // myColor = new Color(192, 255, 192);
            if (prc <= 20)
              myColor = new Color(255, 192, 192);
            boolean mh = triad.set().contains(natur);
            if (mh)
              myColor = Color.green;
            myHtmlUtf8.append("<td bgcolor='" + HtmlUtf8.color(myColor) + "'>");
            if (0 < prc)
              myHtmlUtf8.append("" + prc);
          }
          myStringBuffer.append("}, // " + myName + " (" + sum + ")\n");
          myNameBuffer.append("\"" + myName + "\", ");
          if (myBoolean) {
            myHtmlUtf8.append("<th rowspan=" + myList.size() + ">\n");
            myHtmlUtf8.append(myChromaticFormat.format(triad));
            myBoolean = false;
          }
          myHtmlUtf8.append("</tr>\n");
        }
      }
      myHtmlUtf8.append("</table>\n");
      myStringBuffer.append("}\n");
      myNameBuffer.append("}\n");
      System.out.println(myStringBuffer);
      System.out.println(myNameBuffer);
      return myHtmlUtf8.file();
    }
  }

  public static File separate() throws IOException {
    ChordNoteStatistic myChordNoteIonian = new ChordNoteStatistic(new SheafFormat(KeySignature.C, KeyMode.IONIAN));
    // ChordNoteStatistic myChordNoteAeolian = new ChordNoteStatistic(new SheafFormat(KeySignature.C, KeyMode.Aeolian));
    Musedata.toTagStream(TpfLocal.INSTANCE.composers.fromString("Bach").getList()).forEach(tag -> {
      Score myScore = TagIO.read(tag);
      if (myScore.isKeyModeValid)
        switch (myScore.keyMode()) {
        case IONIAN:
          myChordNoteIonian.feed(myScore);
          break;
        case AEOLIAN:
          // myChordNoteAeolian.feed(myScore); // ??? this looks wrong
          break;
        default:
          break;
        }
    });
    return ChordNoteStatistic.toHtml(List.of(myChordNoteIonian)); // myChordNoteAeolian
  }

  public static File joint() throws IOException {
    ChordNoteStatistic myChordNoteIonian = new ChordNoteStatistic(new ChromaticFormat(KeySignature.C, new ChromaticAscii()));
    Musedata.toTagStream(TpfLocal.INSTANCE.composers.fromString("Bach").getList()).forEach(tag -> {
      Score myScore = TagIO.read(tag);
      if (myScore.isKeyModeValid)
        myChordNoteIonian.feed(myScore);
    });
    return ChordNoteStatistic.toHtml(List.of(myChordNoteIonian));
  }

  static void main() throws IOException {
    // DesktopHelper.open(joint());
    GlobalSwitch.open(joint());
  }
}
