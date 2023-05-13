// code by jph
package tpf.eng.hrm;

import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;

import tpf.eng.Chord;

abstract class AdjacencyProjection { // TODO TPF only used in CadenceSheaf
  public void run(CoverageBundle myCoverageBundle) {
    // ticks -> map (chord_end, ChordCoverage)
    int last = 0;
    for (Entry<Integer, NavigableMap<Integer, List<ChordCoverage>>> myEntry : myCoverageBundle.navigableMap.entrySet()) {
      int ticks = myEntry.getKey();
      if (last < ticks)
        separator(last, ticks);
      NavigableMap<Integer, List<ChordCoverage>> myNavigableMap = myEntry.getValue();
      for (List<ChordCoverage> myList : myNavigableMap.values()) {
        if (myList.size() != 1)
          System.out.println("adjacency dilemma " + myList.size());
        ChordCoverage myChordCoverage = myList.get(0);
        add(ticks, myChordCoverage.getChord()); //
      }
      last = myEntry.getValue().lastKey();
    }
  }

  public abstract void add(int ticks, Chord myChord);

  public abstract void separator(int last, int ticks);
}
