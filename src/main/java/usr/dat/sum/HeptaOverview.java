//// code by jph
//package usr.dat.sum;
//
//import java.io.File;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.EnumMap;
//import java.util.HashMap;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//
//import javax.swing.ImageIcon;
//
//import ch.alpine.bridge.io.HtmlUtf8;
//import eng.Hepta;
//import eng.KeyMode;
//import eng.KeySignature;
//import eng.Tone;
//import eng.gui.ComponentFactory;
//import sys.dat.BivariateMap;
//import sys.mat.IntRange;
//import sys.mat.MapComparator;
//import tpf.dat.ScoreIO;
//import tpf.dat.Tag;
//import tpf.dep.Score;
//import tpf.eng.sca.ChromaticHeptaUnicode;
//import tpf.eng.sca.HeptaCoverage;
//import tpf.eng.sca.HeptaFormat;
//import tpf.utl.Normalization;
//
//class HeptaStats {
//  BivariateMap<Hepta, Hepta, Integer> myTransition = new BivariateMap<>(0);
//  List<Tag> myList = new LinkedList<>();
//  Map<Hepta, Integer> myTotal = new HashMap<>();
//
//  public boolean isEmpty() {
//    return myTotal.isEmpty();
//  }
//}
//
//public class HeptaOverview extends CommonOverviewHtml {
//  private static final String thick_dash = "\u2043";
//  // ---
//  final boolean normalize;
//  Map<KeyMode, HeptaStats> myStats = new EnumMap<>(KeyMode.class);
//
//  public HeptaOverview(boolean normalize) {
//    this.normalize = normalize;
//    // ---
//    for (KeyMode myKeyMode : KeyMode.values())
//      myStats.put(myKeyMode, new HeptaStats());
//  }
//
//  @Override
//  public void visit(Tag tag) {
//    Score score = ScoreIO.read(tag);
//    appendTagScoreLine(tag, score);
//    // ---
//    if (normalize)
//      Normalization.keySignature0(score);
//    // ---
//    int total = new IntRange(score.entry().orElse(null), score.ticks()).getWidth();
//    HeptaCoverage heptaCoverage = new HeptaCoverage(score);
//    Map<Hepta, Integer> map = new HashMap<>();
//    Hepta myPrev = null;
//    for (Entry<Integer, Hepta> entry : heptaCoverage.navigableMap.entrySet()) {
//      final int ticks = entry.getKey();
//      Hepta hepta = entry.getValue();
//      IntRange ticksRange = heptaCoverage.getTicksRangeMax(ticks);
//      // reportMatch(ScoreEntry.ticksMark(ticks), "" + myTicksRange.getWidth(), myTicksRange);
//      int width = ticksRange.getWidth();
//      map.put(hepta, map.containsKey(hepta) ? map.get(hepta) + width : width);
//      if (myPrev != null) {
//        HeptaStats heptaStats = myStats.get(score.keyMode());
//        heptaStats.myTransition.incr(myPrev, hepta);
//      }
//      myPrev = hepta;
//    }
//    // ---
//    tabulate(score.keySignature, map, total);
//    // ---
//    if (normalize && score.isKeyModeValid) {
//      HeptaStats heptaStats = myStats.get(score.keyMode());
//      heptaStats.myList.add(tag);
//      Map<Hepta, Integer> myTotal = heptaStats.myTotal;
//      for (Entry<Hepta, Integer> myEntry : map.entrySet()) {
//        Hepta hepta = myEntry.getKey();
//        int incr = Math.floorDiv(myEntry.getValue() * 100, total);
//        myTotal.put(hepta, myTotal.containsKey(hepta) ? myTotal.get(hepta) + incr : incr);
//      }
//    }
//  }
//
//  @Override
//  protected void close_protected() {
//    if (normalize) {
//      appendln("<hr/>");
//      // ---
//      appendln("<h4>Collections</h4>");
//      for (KeyMode keyMode : KeyMode.values()) {
//        HeptaStats heptaStats = myStats.get(keyMode);
//        if (!heptaStats.isEmpty()) {
//          String myString = "summary_" + keyMode + ".html";
//          appendln("<a href='" + myString + "' target='main'>" + keyMode + "</a><br/>\n");
//          // ---
//          push(HtmlUtf8.page(new File(getDirectory(), myString)));
//          tabulate(KeySignature.C, myStats.get(keyMode).myTotal, 100);
//          for (Tag tag : heptaStats.myList)
//            appendln("" + tag + "<br/>");
//          pop();
//        }
//      }
//      // ---
//      appendln("<h4>Transitions</h4>");
//      // TODO TPF to do !
//    }
//  }
//
//  private void tabulate(KeySignature keySignature, Map<Hepta, Integer> myMap, int total) {
//    List<Hepta> list = new ArrayList<>(myMap.keySet());
//    Collections.sort(list, MapComparator.integerReverse(myMap));
//    HeptaFormat heptaFormat = new ChromaticHeptaUnicode(keySignature.type());
//    append("<table border=1>\n");
//    for (Hepta myHepta : list) {
//      int myInt = Math.floorDiv(myMap.get(myHepta) * 100, total);
//      if (0 < myInt) { // omit "noise"
//        append("<tr>\n");
//        append("<td>");
//        append("" + myInt); // + "%"
//        append("<td>");
//        append(toUnicode(myHepta));
//        append("<td>");
//        append(heptaFormat.format(myHepta));
//        append("<td>");
//        if (!myHepta.isTraditional())
//          append("!");
//        append("<td>");
//        append(myHepta.getNaturMap().size());
//        append("</tr>\n");
//      }
//    }
//    append("</table>\n");
//  }
//
//  @Override
//  public ImageIcon getImageIcon() {
//    return ComponentFactory.getIcon("icon.7.gif");
//  }
//
//  @Override
//  public String getToolTipText() {
//    return "use of adapted diatonic scales, normalize=" + normalize;
//  }
//
//  public static String toUnicode(Hepta myHepta) {
//    StringBuilder myStringBuilder = new StringBuilder();
//    for (int ivory : IntRange.positive(7)) {
//      Tone myTone = myHepta.getTone(ivory);
//      myStringBuilder.append(myTone.alter == 0 ? thick_dash : myTone.getAccidentalUnicode());
//    }
//    return myStringBuilder.toString();
//  }
//
//  public static void main(String[] args) {
//    quickTest(new HeptaOverview(true));
//  }
//}
