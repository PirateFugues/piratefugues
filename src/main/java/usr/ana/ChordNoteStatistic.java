// code by jph
package usr.ana;

import java.awt.Color;
import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import sys.dat.BivariateMap;
import sys.mat.Ratio;
import tpf.Local;
import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.eng.KeyMode;
import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.Triad;
import tpf.eng.hrm.ChordCoverage;
import tpf.eng.hrm.CoverageBundle;
import tpf.eng.hrm.ScoreChords;
import tpf.eng.hrm.Theory;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.eng.sca.KeySignature;
import tpf.eng.tri.ChromaticAscii;
import tpf.eng.tri.ChromaticFormat;
import tpf.eng.tri.ChromaticUnicode;
import tpf.eng.tri.SheafFormat;
import tpf.eng.tri.TriadFormat;
import tpf.gui.GlobalSwitch;
import tpf.utl.Normalization;

// TODO make part of analysis
class ChordNoteStatistic {
  static final File root = Local.getInstance().dumpOf(ChordNoteStatistic.class);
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
          myNoteMap.put(new ScoreEntry(myEntry.getKey(), voice), Natur.fromPitch(myEntry.getValue().getTone().pitch));
        }
        ++voice;
      }
    }
    // ScoreChords myScoreChords = ScoreChords.instance(myScore);
    Theory theory = Theory.uniform;
    CoverageBundle myCoverageBundle = new CoverageBundle(ScoreChords.musthave(theory).updateCoverage(score));
    CoverageBundle myCoverageRestpo = new CoverageBundle(ScoreChords.instance(theory).updateCoverage(score));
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
          Triad myTriad = myChordCoverage.getChord().triad;
          map.put(myTriad, map.containsKey(myTriad) ? map.get(myTriad) + 1 : 1);
          for (Entry<ScoreEntry, Natur> myEntry : myNoteMap.subMap(ScoreEntry.ticksMark(myInt), ScoreEntry.ticksMark(hi)).entrySet()) {
            // int ticks = myEntry.getKey().ticks;
            Natur myNatur = myEntry.getValue();
            bivariateMap.put(myTriad, myNatur, bivariateMap.get(myTriad, myNatur) + 1);
          }
        }
        // System.out.println(myChord + " " + .size());
      }
    }
  }

  public static File toHtml(List<ChordNoteStatistic> myList) {
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(new File(root, "index.html"))) {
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
      for (Triad myTriad : Triad.values()) {
        boolean myBoolean = true;
        for (ChordNoteStatistic myChordNoteStatistic : myList) {
          myHtmlUtf8.append("<tr>\n");
          if (myBoolean) {
            myHtmlUtf8.append("<th rowspan=" + myList.size() + ">\n");
            myHtmlUtf8.append(myChromaticFormat.format(myTriad));
            // myBoolean = false;
          }
          myHtmlUtf8.append("<th>\n");
          final String myName = myChordNoteStatistic.triadFormat.format(myTriad);
          myHtmlUtf8.append(myName);
          myHtmlUtf8.append("<td>\n");
          final int sum = myChordNoteStatistic.map.containsKey(myTriad) ? myChordNoteStatistic.map.get(myTriad) : 0;
          int max = 0;
          for (Natur myNatur : myTriad.set) {
            max = Math.max(myChordNoteStatistic.bivariateMap.get(myTriad, myNatur), max);
          }
          myHtmlUtf8.append("<small>" + sum + "</small>");
          myStringBuffer.append("{");
          for (Natur myNatur : Natur.values()) {
            int myInt = myChordNoteStatistic.bivariateMap.get(myTriad, myNatur);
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
            boolean mh = myTriad.set.contains(myNatur);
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
            myHtmlUtf8.append(myChromaticFormat.format(myTriad));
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
      return myHtmlUtf8.file;
    }
  }

  public static File separate() {
    ChordNoteStatistic myChordNoteIonian = new ChordNoteStatistic(new SheafFormat(KeySignature.C, KeyMode.Ionian));
    // ChordNoteStatistic myChordNoteAeolian = new ChordNoteStatistic(new SheafFormat(KeySignature.C, KeyMode.Aeolian));
    Musedata.toTagStream(Composer.fromString("Bach").getList()).forEach(myTag -> {
      Score myScore = ScoreIO.read(myTag);
      if (myScore.isKeyModeValid)
        switch (myScore.keyMode) {
        case Ionian:
          myChordNoteIonian.feed(myScore);
          break;
        case Aeolian:
          // myChordNoteAeolian.feed(myScore); // ??? this looks wrong
          break;
        default:
          break;
        }
    });
    return ChordNoteStatistic.toHtml(Arrays.asList(myChordNoteIonian)); // myChordNoteAeolian
  }

  public static File joint() {
    ChordNoteStatistic myChordNoteIonian = new ChordNoteStatistic(new ChromaticFormat(KeySignature.C, new ChromaticAscii()));
    Musedata.toTagStream(Composer.fromString("Bach").getList()).forEach(myTag -> {
      Score myScore = ScoreIO.read(myTag);
      if (myScore.isKeyModeValid)
        myChordNoteIonian.feed(myScore);
    });
    return ChordNoteStatistic.toHtml(Arrays.asList(myChordNoteIonian));
  }

  public static void main(String[] args) {
    // DesktopHelper.open(joint());
    GlobalSwitch.open(joint());
  }
}
