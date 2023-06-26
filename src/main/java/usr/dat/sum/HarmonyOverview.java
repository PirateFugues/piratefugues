//// code by jph
//package usr.dat.sum;
//
//import java.awt.Color;
//import java.io.File;
//import java.util.Collection;
//import java.util.HashSet;
//import java.util.Map.Entry;
//import java.util.NavigableMap;
//import java.util.Set;
//import java.util.SortedMap;
//import java.util.TreeMap;
//import java.util.stream.Collectors;
//
//import javax.swing.ImageIcon;
//
//import ch.alpine.bridge.io.HtmlUtf8;
//import eng.Chord;
//import eng.DiatoneAlter;
//import eng.Hepta;
//import eng.Note;
//import eng.QuintenZirkel;
//import eng.TriadFormat;
//import eng.gui.ComponentFactory;
//import sys.col.HuePalette;
//import tpf.dat.ScoreIO;
//import tpf.dat.Tag;
//import tpf.dep.Score;
//import tpf.eng.hrm.ChordCoverage;
//import tpf.eng.hrm.ScoreChords;
//import tpf.eng.hrm.Theory;
//import tpf.eng.sca.HeptaCoverage;
//import tpf.eng.tri.HarmonicType;
//import tpf.eng.tri.SheafFormat;
//import tpf.gui.MeasureCounter;
//import tpf.utl.Normalization;
//
///** 1) indicates which keys are used
// * 2) tabulates chords per measure in color */
//public class HarmonyOverview extends CommonOverviewHtml {
//  public static final int min = -8;
//  public static final int max = 12;
//  // ---
//  public static String color_dia = "d0d0d0";
//  public static String color_chr = "000000";
//
//  // public static boolean inDiatonic(int keytype) {
//  // return -1 <= keytype && keytype <= 5;
//  // }
//  static String getColor(boolean inDiatonic) {
//    return inDiatonic ? color_dia : color_chr;
//  }
//
//  final boolean normalize;
//
//  public HarmonyOverview(boolean normalize) {
//    this.normalize = normalize;
//  }
//
//  @Override
//  public void visit(Tag tag) {
//    Score myScore = ScoreIO.read(tag);
//    if (myScore.isKeyModeValid) {
//      appendTagScoreLine(tag, myScore);
//      if (normalize)
//        Normalization.keySignature0(myScore);
//      Theory myTheory = Theory.getChromaticTheory(myScore.keySignature);
//      ScoreChords myScoreChordsInstance = ScoreChords.instance(myTheory).updateCoverage(myScore);
//      ScoreChords myScoreChordsAmbience = ScoreChords.ambience(myTheory).updateCoverage(myScore);
//      HeptaCoverage myHeptaCoverage = new HeptaCoverage(myScore);
//      // append("<table style='color: #303030; font-size: 14px; border-collapse: collapse; border-width: 0px; border-style: solid;' border=1>\n");
//      appendln("<table border=1>");
//      printHeaderRow();
//      Collection<NavigableMap<Integer, Note>> myCollection = myScore.voices.stream() //
//          .map(myVoice -> myVoice.getNoteMapAbsolute()) //
//          .collect(Collectors.toList());
//      {
//        MeasureCounter myMeasureCounter = MeasureCounter.createFor(myScore);
//        // myMeasureCounter.setTraditional(true);
//        TriadFormat myChordFormat = SheafFormat.from(myScore);
//        // new TheoryFormat(myScore.myKeySignature, new ChromaticUnicode());
//        HarmonicType myHarmonicType = new HarmonicType(myScore.keySignature, myScore.keyMode());
//        NavigableMap<Integer, Chord> myInstanceMap = new TreeMap<>(); // beg -> end
//        for (ChordCoverage myChordCoverage : myScoreChordsInstance.map.values())
//          for (int ticks : myChordCoverage.navigableMap.keySet())
//            myInstanceMap.put(ticks, myChordCoverage.getChord());
//        NavigableMap<Integer, Chord> myAmbienceMap = new TreeMap<>(); // beg -> end
//        for (ChordCoverage myChordCoverage : myScoreChordsAmbience.map.values())
//          for (int ticks : myChordCoverage.navigableMap.keySet())
//            myAmbienceMap.put(ticks, myChordCoverage.getChord());
//        // ---
//        final int measure = myScore.measure();
//        // ---
//        for (int ticks = 0; ticks < myScore.ticks(); ticks += measure) {
//          appendln("<tr>");
//          appendln("<td>" + myMeasureCounter.measureOf(ticks));
//          // ---
//          Set<DiatoneAlter> myOrdinals = new HashSet<>(); // this must not be TreeSet
//          for (NavigableMap<Integer, Note> myNavigableMap2 : myCollection)
//            for (Entry<Integer, Note> myEntry : myNavigableMap2.subMap(ticks, ticks + measure).entrySet()) {
//              Note myNote = myEntry.getValue();
//              myOrdinals.add(myNote.tone().diatoneAlter());
//            }
//          for (DiatoneAlter diatoneAlter : QuintenZirkel.all()) {
//            if (myOrdinals.contains(diatoneAlter))
//              append("<td bgcolor='#" + getColor(myScore.keySignature.diatonicScale().containsExact(diatoneAlter)) + "'>\u3000"); //
//            else
//              append("<td>");
//            append("</td>");
//          }
//          // ---
//          append(myChordFormat, myHarmonicType, myInstanceMap.subMap(ticks, ticks + measure));
//          append(myChordFormat, myHarmonicType, myAmbienceMap.subMap(ticks, ticks + measure));
//          // ---
//          SortedMap<Integer, Hepta> mySortedMap = myHeptaCoverage.navigableMap.subMap(ticks, ticks + measure);
//          append("<td>");
//          // TODO TPF EASY
//          // for (DiatoneMap myDiatoneMap : mySortedMap.values())
//          // append(myDiatoneMap.toPlausibleString(myScore.myKeySignature.type, true) + " ");
//          // ---
//          append("</tr>");
//        }
//      }
//      printHeaderRow();
//      appendln("</table>");
//    } else {
//      appendln("<h2><s>" + myScore.title + "</s></h2>");
//      appendln("<p>no valid keymode</p>");
//      System.out.println("no KeyMode found " + tag);
//    }
//  }
//
//  private void append(TriadFormat myChordFormat, HarmonicType myHarmonicType, SortedMap<Integer, Chord> myNavigableMap) {
//    append("<td>");
//    appendln("<font color='#404040'>");
//    Chord myPrev = null;
//    for (Entry<Integer, Chord> myEntry : myNavigableMap.entrySet()) {
//      Chord chord = myEntry.getValue();
//      if (myPrev == null || !chord.equals(myPrev)) {
//        Integer myInteger = myHarmonicType.getType(chord.triad);
//        Color myColor = HuePalette.LUMA.getColor(myInteger == null ? 6 : myInteger, 0.4, 1, 1);
//        append(String.format("<span style='background-color: %s'>", HtmlUtf8.color(myColor)));
//        append(myChordFormat.format(chord.triad));
//        appendln("</span>");
//        myPrev = chord;
//      }
//    }
//    appendln("</font>");
//    appendln("</td>");
//  }
//
//  private void printHeaderRow() {
//    append("<tr>");
//    append("<td>");
//    for (DiatoneAlter diatoneAlter : QuintenZirkel.all())
//      append("<td><small>" + diatoneAlter.toStringUnicode() + "</small>");
//    append("<td><small>instance</small>");
//    append("<td><small>ambience</small>");
//    append("<td><small>diatones</small>");
//    appendln("</tr>");
//  }
//
//  @Override
//  protected void close_protected() {
//    appendln("<hr/>");
//    // ---
//    String myString = TheoryList.class.getSimpleName();
//    new TheoryList().toHtml(Theory.uniform, new File(getDirectory(), myString + ".html"));
//    appendln("<a href='" + myString + ".html' target='main'>" + myString + "</a>");
//  }
//
//  @Override
//  public ImageIcon getImageIcon() {
//    return ComponentFactory.getIcon("icon.ccl.gif"); // icon.7.gif
//  }
//
//  @Override
//  public String getToolTipText() {
//    return "lists chords in each measure, normalize=" + normalize;
//  }
//
//  public static void main(String[] args) {
//    quickTest(new HarmonyOverview(true));
//  }
//}
