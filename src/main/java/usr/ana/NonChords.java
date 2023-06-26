//// code by jph
//package usr.ana;
//
//import java.io.File;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.EnumSet;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//import ch.alpine.bridge.io.HtmlUtf8;
//import eng.Joint;
//import eng.KeyMode;
//import eng.Link;
//import eng.Natur;
//import sys.mat.MapComparator;
//import tpf.cfg.LocalStatic;
//import tpf.cfg.TpfLocal;
//import tpf.dat.Musedata;
//import tpf.dat.ScoreIO;
//import tpf.dep.Score;
//import tpf.eng.hrm.CoverageBundle;
//import tpf.eng.hrm.ScoreChords;
//import tpf.eng.hrm.Theory;
//import tpf.eng.mus.ScoreArrays;
//import tpf.eng.mus.ScoreJoint;
//import tpf.eng.mus.ScoreJoint0;
//import tpf.utl.Normalization;
//
//// ??? integrate in knowledge base
//class NonChords {
//  final Map<Set<Natur>, Integer> myMap = new HashMap<>();
//
//  void feed(Score myScore) {
//    // System.out.println(myScore.title);
//    Normalization.keySignature0(myScore);
//    ScoreJoint myScoreJoint = new ScoreJoint0(ScoreArrays.create(myScore), 0, myScore.ticks()); // new ScoreJoint1(myScore.myVoices, 0, myScore.ticks());
//    CoverageBundle myCoverageBundle = new CoverageBundle(ScoreChords.instance(Theory.getChromaticTheory(myScore.keySignature)).updateCoverage(myScore));
//    for (Entry<Integer, Joint> myEntry : myScoreJoint.navigableMap.entrySet()) {
//      int ticks = myEntry.getKey();
//      // System.out.println(ticks);
//      if (myCoverageBundle.isCoveredAt(ticks) == null) {
//        Joint myJoint = myEntry.getValue();
//        Set<Natur> mySetH = EnumSet.copyOf(Natur.fromPitch(myJoint.pitchPostUnsortedList()).collect(Collectors.toSet()));
//        Set<Natur> mySetL = EnumSet.copyOf(Natur.fromPitch(myJoint.getInteger0Set(Link.LIVE)).collect(Collectors.toSet()));
//        if (mySetL.equals(mySetH) && 1 < mySetL.size()) {
//          // System.out.println(ticks + "\t" + mySetL);
//          myMap.put(mySetL, myMap.containsKey(mySetL) ? myMap.get(mySetL) + 1 : 1);
//        }
//      }
//    }
//  }
//
//  void printout() {
//    List<Set<Natur>> myList = new ArrayList<>(myMap.keySet());
//    Collections.sort(myList, MapComparator.integer(myMap));
//    Collections.reverse(myList);
//    for (Set<Natur> mySet : myList) {
//      int myInt = myMap.get(mySet);
//      System.out.println(mySet + "\t" + myInt);
//    }
//  }
//
//  void printFile(KeyMode myKeyMode) {
//    List<Set<Natur>> myList = new ArrayList<>(myMap.keySet());
//    Collections.sort(myList, MapComparator.integer(myMap));
//    Collections.reverse(myList);
//    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(LocalStatic.dumpOf(getClass()), myKeyMode.toString() + ".html"))) {
//      htmlUtf8.append("<table>\n");
//      for (Set<Natur> mySet : myList) {
//        int myInt = myMap.get(mySet);
//        System.out.println(mySet + "\t" + myInt);
//        htmlUtf8.append("<tr><td>" + mySet + "<td>" + myInt + "\n");
//      }
//      htmlUtf8.append("</table>\n");
//    }
//  }
//
//  public static void main(String[] args) {
//    KeyMode keyMode = KeyMode.Ionian;
//    NonChords nonChords = new NonChords();
//    // Score myScore = ScoreIO.read(Tag.findByTitle("bwv0874_2"));
//    for (Musedata musedata : TpfLocal.INSTANCE.composers.fromString("Bach").getList())
//      musedata.getTagStream().forEach(tag -> {
//        Score score = ScoreIO.read(tag);
//        if (score.isKeyModeValid && score.keyMode().equals(keyMode))
//          nonChords.feed(score);
//      });
//    nonChords.printFile(keyMode);
//    // myGeneralHarmony.myPrevMap.printout();
//    // new ChordsChromaticHtml(myGeneralHarmony);
//    // new ChromaticChordsHtml(myGeneralHarmony);
//  }
//}
