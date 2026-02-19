// code by jph
package tpf.eng.mod;

import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;

import ch.alpine.sonata.enc.utl.ChordCoverage;
import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.tri.Chord;

public abstract class AdjacencyProjection { // TODO TPF only used in CadenceSheaf
  public void run(CoverageBundle coverageBundle) {
    // ticks -> map (chord_end, ChordCoverage)
    int last = 0;
    for (Entry<Integer, NavigableMap<Integer, List<ChordCoverage>>> myEntry : coverageBundle.navigableMap.entrySet()) {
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

  public abstract void add(int ticks, Chord chord);

  public abstract void separator(int last, int ticks);
}
