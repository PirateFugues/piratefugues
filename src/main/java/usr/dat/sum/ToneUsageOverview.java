// code by jph
package usr.dat.sum;

import java.io.File;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.swing.ImageIcon;

import ch.alpine.bridge.io.HtmlUtf8;
import sys.gui.ComponentFactory;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;
import tpf.eng.Note;
import tpf.eng.Tone;
import tpf.eng.mus.Score;
import tpf.eng.sca.KeySignature;
import tpf.eng.sca.QuintenZirkel;

class DiatonicEntry {
  final Tag myTag;
  final String myString;
  final Map<Tone, Integer> myMap = new HashMap<>();

  DiatonicEntry(Tag myTag, String myString) {
    this.myTag = myTag;
    this.myString = myString;
    for (Tone myTone : QuintenZirkel.tones())
      myMap.put(myTone, 0);
  }

  void increment(Note myNote) {
    Tone myTone = myNote.getTone().getMod12();
    myMap.put(myTone, myMap.get(myTone) + 1);
  }
}

public class ToneUsageOverview extends OverviewHtml {
  Map<KeySignature, List<DiatonicEntry>> myTotal = new EnumMap<>(KeySignature.class);
  Map<KeySignature, List<DiatonicEntry>> myLocal = new EnumMap<>(KeySignature.class);

  static void add(Map<KeySignature, List<DiatonicEntry>> myMap, KeySignature myKeySignature, DiatonicEntry myDiatonicEntry) {
    if (!myMap.containsKey(myKeySignature))
      myMap.put(myKeySignature, new LinkedList<>());
    myMap.get(myKeySignature).add(myDiatonicEntry);
  }

  @Override
  public void visit(Tag myTag) {
    // if (myTag.getFormat().hasDiatonicPrecision())
    try {
      Score myScore = ScoreIO.read(myTag);
      DiatonicEntry myDiatonicEntry = new DiatonicEntry(myTag, myScore.title);
      myScore.allNotes().forEach(myNote -> myDiatonicEntry.increment(myNote));
      // for (Note myNote : myScore.allNotes())
      // myDiatonicEntry.increment(myNote);
      add(myTotal, myScore.keySignature, myDiatonicEntry);
      add(myLocal, myScore.keySignature, myDiatonicEntry);
    } catch (Exception myException) {
      System.out.println(myException);
    }
    List<Tag> myList = myTag.musedata.getTagStream().collect(Collectors.toList());
    if (myTag.equals(myList.get(myList.size() - 1))) {
      dumpMap(myLocal);
      myLocal.clear();
    }
  }

  void dumpMap(Map<KeySignature, List<DiatonicEntry>> myMap) {
    for (Entry<KeySignature, List<DiatonicEntry>> myEntry : myMap.entrySet()) {
      KeySignature myKeySignature = myEntry.getKey();
      append("<h1>" + myKeySignature.toString() + " " + myKeySignature.getAccidentalsUnicode() + "</h1>\n");
      append("<table border=1>\n");
      append("<tr><td>");
      for (Tone myTone : QuintenZirkel.tones())
        append("<td>" + myTone.toIvoryAccidentalUnicode());
      append("</tr>\n");
      for (DiatonicEntry myDiatonicEntry : myEntry.getValue()) {
        append("<tr><td>");
        // FIXME TPF acronym is deprecated
        append("<acronym title='" + myDiatonicEntry.myString.replace('\'', ' ') + "'>" + myDiatonicEntry.myTag + "</acronym>\n");
        for (Tone myTone : QuintenZirkel.tones()) {
          int myInt = myDiatonicEntry.myMap.get(myTone);
          String myString = myKeySignature.diatonicScale().containsTone(myTone) ? " bgcolor='#a0ffa0'>" : ">";
          append("<td" + myString + (0 < myInt ? "" + myInt : ""));
        }
        append("</tr>\n");
      }
      append("</table>\n");
    }
  }

  @Override
  protected void close_protected() {
    String myName = "all.html";
    {
      push(HtmlUtf8.page(new File(getDirectory(), myName)));
      dumpMap(myTotal);
      pop();
    }
    appendln("<hr/>");
    appendln("<a href='" + myName + "' target='main'>All</a>");
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.efb.png");
  }

  @Override
  public String getToolTipText() {
    return "tabulates occurrence diatones";
  }

  public static void main(String[] args) {
    quickTest(new ToneUsageOverview());
  }
}
