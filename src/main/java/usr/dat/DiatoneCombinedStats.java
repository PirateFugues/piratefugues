// code by jph
package usr.dat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;

import sys.dat.BivariateMap;
import sys.mat.MapComparator;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.Overview;
import tpf.eng.KeyMode;
import tpf.eng.Triad;
import tpf.eng.dia.ChromaticHeptaAscii;
import tpf.eng.dia.Hepta;
import tpf.eng.dia.HeptaCoverage;
import tpf.eng.dia.HeptaFormat;
import tpf.eng.hrm.CoverageBundle;
import tpf.eng.hrm.ScoreChords;
import tpf.eng.hrm.TheoryType;
import tpf.eng.mus.Score;
import tpf.eng.sca.KeySignature;
import tpf.eng.tri.ChromaticAscii;
import tpf.eng.tri.ChromaticFormat;
import tpf.eng.tri.TriadFormat;
import tpf.eng.tri.VerbatimFormat;
import tpf.gui.TicksRange;

@Deprecated
class DiatoneStats {
  final int ref;
  BivariateMap<Hepta, Hepta, Integer> myTransition = new BivariateMap<>(0);
  BivariateMap<Hepta, Triad, Integer> myChordCount = new BivariateMap<>(0);

  public DiatoneStats(int ref) {
    this.ref = ref;
  }

  void printoutTrasit() {
    HeptaFormat myHeptaFormat = new ChromaticHeptaAscii(ref);
    for (Hepta myHeptaPrev : myTransition.keySet()) {
      Map<Hepta, Integer> mySubMap = myTransition.getRowMap(myHeptaPrev);
      int sum = mySubMap.values().stream().mapToInt(i -> i).sum();
      System.out.println("====\t" + myHeptaPrev + "\t" + myHeptaFormat.format(myHeptaPrev) + "\t{ " + sum);
      List<Hepta> myList = new ArrayList<>(mySubMap.keySet());
      Collections.sort(myList, MapComparator.integerReverse(mySubMap));
      for (Hepta myHeptaNext : myList) {
        System.out.println(" \\-> \t" + myHeptaNext + "\t" + myHeptaFormat.format(myHeptaNext) + "\t" + mySubMap.get(myHeptaNext));
      }
      System.out.println();
    }
  }

  void printoutChord() {
    HeptaFormat myHeptaFormat = new ChromaticHeptaAscii(ref);
    TriadFormat myTriadFormat1 = new ChromaticFormat(KeySignature.C, new ChromaticAscii());
    TriadFormat myTriadFormat2 = new VerbatimFormat(KeySignature.C);
    // ---
    Map<Hepta, Integer> myMap = new HashMap<>();
    myChordCount.keySet().forEach(key -> myMap.put(key, myChordCount.getRowMap(key).values().stream().mapToInt(v -> v).sum()));
    // ---
    List<Hepta> myDiatoneMaps = new ArrayList<>(myChordCount.keySet());
    Collections.sort(myDiatoneMaps, MapComparator.integerReverse(myMap));
    for (Hepta myHepta : myDiatoneMaps) {
      System.out.println(myHepta + "\t" + myHeptaFormat.format(myHepta) + "\t" + myMap.get(myHepta));
      Map<Triad, Integer> mySubMap = myChordCount.getRowMap(myHepta);
      List<Triad> myList = new ArrayList<>(mySubMap.keySet());
      Collections.sort(myList, MapComparator.integerReverse(mySubMap));
      for (Triad myString : myList) {
        System.out.print("\t" + myTriadFormat1.format(myString));
        System.out.print("\t" + myTriadFormat2.format(myString));
        System.out.println("\t" + mySubMap.get(myString));
      }
    }
  }
}

public class DiatoneCombinedStats extends Overview {
  BivariateMap<KeySignature, KeyMode, DiatoneStats> map = new BivariateMap<>(null);
  Map<KeyMode, DiatoneStats> spec = new HashMap<>();

  @Override
  public void visit(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    if (myScore.keySignature.equals(KeySignature.C))
      if (myScore.isKeyModeValid) {
        KeySignature myKeySignature = myScore.keySignature;
        KeyMode myKeyMode = myScore.keyMode;
        HeptaCoverage myHeptaCoverage = new HeptaCoverage(myScore);
        ScoreChords myScoreChords = ScoreChords.instance(TheoryType.uniform.getTheory(myScore.keySignature, myScore.keyMode)).updateCoverage(myScore);
        CoverageBundle myCoverageBundle = new CoverageBundle(myScoreChords);
        {
          NavigableMap<Integer, Triad> myNavigableMap = myCoverageBundle.projectOnsets();
          if (!spec.containsKey(myKeyMode))
            spec.put(myKeyMode, new DiatoneStats(0));
          final DiatoneStats myDiatoneStats = spec.get(myKeyMode);
          // ---
          Hepta myPrev = null;
          for (Entry<Integer, Hepta> myEntry : myHeptaCoverage.navigableMap.entrySet()) {
            Hepta myEntryValue = myEntry.getValue().diatonicTranspose(-myKeySignature.type());
            if (myPrev != null)
              myDiatoneStats.myTransition.incr(myPrev, myEntryValue);
            int ticks = myEntry.getKey();
            TicksRange myTicksRange = myHeptaCoverage.getTicksRange(ticks);
            for (Entry<Integer, Triad> mySubEntry : myNavigableMap.subMap(myTicksRange.min, myTicksRange.max).entrySet()) {
              Triad myString = mySubEntry.getValue();
              myDiatoneStats.myChordCount.incr(myEntryValue, myString);
            }
            myPrev = myEntryValue;
          }
        }
        {
          // TriadFormat myTriadFormat = new ChromaticFormat(myKeySignature, new ChromaticAscii());
          NavigableMap<Integer, Triad> myNavigableMap = myCoverageBundle.projectOnsets();
          if (!map.containsKey(myKeySignature, myKeyMode))
            map.put(myKeySignature, myKeyMode, new DiatoneStats(myKeySignature.type()));
          final DiatoneStats myDiatoneStats = map.get(myKeySignature, myKeyMode);
          // ---
          Hepta myPrev = null;
          for (Entry<Integer, Hepta> myEntry : myHeptaCoverage.navigableMap.entrySet()) {
            Hepta myEntryValue = myEntry.getValue();
            if (myPrev != null)
              myDiatoneStats.myTransition.incr(myPrev, myEntryValue);
            int ticks = myEntry.getKey();
            TicksRange myTicksRange = myHeptaCoverage.getTicksRange(ticks);
            for (Entry<Integer, Triad> mySubEntry : myNavigableMap.subMap(myTicksRange.min, myTicksRange.max).entrySet()) {
              Triad myString = mySubEntry.getValue();
              myDiatoneStats.myChordCount.incr(myEntryValue, myString);
            }
            myPrev = myEntryValue;
          }
        }
      }
  }

  @Override
  protected void close() {
    // for (BiEntry<KeySignature, KeyMode, DiatoneStats> myBiEntry : map.entrySet()) {
    // System.out.println(myBiEntry.myP1 + " " + myBiEntry.myP2 + "=============================");
    // DiatoneStats myDiatoneStats = myBiEntry.myValue;
    // // myDiatoneStats.printoutChord();
    // myDiatoneStats.printoutTrasit();
    // }
    // DiatoneStats myDiatoneStats = map.get(KeySignature.C, KeyMode.Ionian);
    DiatoneStats myDiatoneStats = spec.get(KeyMode.Ionian);
    myDiatoneStats.printoutChord();
    // myDiatoneStats.printoutTrasit();
  }

  public static void main(String[] args) {
    quickTest(new DiatoneCombinedStats());
  }
}
