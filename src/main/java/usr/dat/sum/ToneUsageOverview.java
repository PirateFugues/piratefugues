//// code by jph
//package usr.dat.sum;
//
//import java.io.File;
//import java.util.EnumMap;
//import java.util.HashMap;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//import java.util.stream.Collectors;
//
//import javax.swing.ImageIcon;
//
//import ch.alpine.bridge.io.HtmlUtf8;
//import eng.DiatoneAlter;
//import eng.KeySignature;
//import eng.Note;
//import eng.QuintenZirkel;
//import eng.gui.ComponentFactory;
//import tpf.dat.ScoreIO;
//import tpf.dat.Tag;
//import tpf.dat.sum.OverviewHtml;
//import tpf.dep.Score;
//
//class DiatonicEntry {
//  final Tag tag;
//  final String myString;
//  final Map<DiatoneAlter, Integer> map = new HashMap<>();
//
//  DiatonicEntry(Tag tag, String myString) {
//    this.tag = tag;
//    this.myString = myString;
//    for (DiatoneAlter myTone : QuintenZirkel.all())
//      map.put(myTone, 0);
//  }
//
//  void increment(Note myNote) {
//    DiatoneAlter myTone = myNote.tone().diatoneAlter();
//    map.put(myTone, map.get(myTone) + 1);
//  }
//}
//
//public class ToneUsageOverview extends OverviewHtml {
//  Map<KeySignature, List<DiatonicEntry>> myTotal = new EnumMap<>(KeySignature.class);
//  Map<KeySignature, List<DiatonicEntry>> myLocal = new EnumMap<>(KeySignature.class);
//
//  static void add(Map<KeySignature, List<DiatonicEntry>> myMap, KeySignature keySignature, DiatonicEntry diatonicEntry) {
//    if (!myMap.containsKey(keySignature))
//      myMap.put(keySignature, new LinkedList<>());
//    myMap.get(keySignature).add(diatonicEntry);
//  }
//
//  @Override
//  public void visit(Tag tag) {
//    try {
//      Score score = ScoreIO.read(tag);
//      DiatonicEntry diatonicEntry = new DiatonicEntry(tag, score.title);
//      score.allNotes().forEach(myNote -> diatonicEntry.increment(myNote));
//      // for (Note myNote : myScore.allNotes())
//      // myDiatonicEntry.increment(myNote);
//      add(myTotal, score.keySignature, diatonicEntry);
//      add(myLocal, score.keySignature, diatonicEntry);
//    } catch (Exception exception) {
//      System.out.println(exception);
//    }
//    List<Tag> myList = tag.musedata.getTagStream().collect(Collectors.toList());
//    if (tag.equals(myList.get(myList.size() - 1))) {
//      dumpMap(myLocal);
//      myLocal.clear();
//    }
//  }
//
//  void dumpMap(Map<KeySignature, List<DiatonicEntry>> myMap) {
//    for (Entry<KeySignature, List<DiatonicEntry>> myEntry : myMap.entrySet()) {
//      KeySignature keySignature = myEntry.getKey();
//      append("<h1>" + keySignature.toString() + " " + keySignature.getAccidentalsUnicode() + "</h1>\n");
//      append("<table border=1>\n");
//      append("<tr><td>");
//      for (DiatoneAlter myTone : QuintenZirkel.all())
//        append("<td>" + myTone.toStringUnicode());
//      append("</tr>\n");
//      for (DiatonicEntry myDiatonicEntry : myEntry.getValue()) {
//        append("<tr><td>");
//        // FIXME TPF acronym is deprecated
//        append("<acronym title='" + myDiatonicEntry.myString.replace('\'', ' ') + "'>" + myDiatonicEntry.tag + "</acronym>\n");
//        for (DiatoneAlter myTone : QuintenZirkel.all()) {
//          int myInt = myDiatonicEntry.map.get(myTone);
//          String myString = keySignature.diatonicScale().contains(myTone) ? " bgcolor='#a0ffa0'>" : ">";
//          append("<td" + myString + (0 < myInt ? "" + myInt : ""));
//        }
//        append("</tr>\n");
//      }
//      append("</table>\n");
//    }
//  }
//
//  @Override
//  protected void close_protected() {
//    String myName = "all.html";
//    {
//      push(HtmlUtf8.page(new File(getDirectory(), myName)));
//      dumpMap(myTotal);
//      pop();
//    }
//    appendln("<hr/>");
//    appendln("<a href='" + myName + "' target='main'>All</a>");
//  }
//
//  @Override
//  public ImageIcon getImageIcon() {
//    return ComponentFactory.getIcon("icon.efb.png");
//  }
//
//  @Override
//  public String getToolTipText() {
//    return "tabulates occurrence diatones";
//  }
//
//  public static void main(String[] args) {
//    quickTest(new ToneUsageOverview());
//  }
//}
