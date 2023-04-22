// code by jph
package tpf.utl.lin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import sys.dat.BivariateMap;
import tpf.eng.Note;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;

public class IvoryProgression {
  public static final List<Integer> empty = Arrays.asList(new Integer[] {});
  public static final List<Integer> unison = Arrays.asList(0);
  public static final List<Integer> sekunde_dn = Arrays.asList(-1);
  public static final List<Integer> sekunde_up = Arrays.asList(1);
  public static final List<Integer> sekunde_bi = Arrays.asList(-1, 1);
  public static final List<Integer> terz_dn = Arrays.asList(-2);
  public static final List<Integer> terz_up = Arrays.asList(2);
  public static final List<Integer> terz_bi = Arrays.asList(-2, 2);
  public static final List<Integer> quarte_dn = Arrays.asList(-3);
  public static final List<Integer> quarte_up = Arrays.asList(3);
  public static final List<Integer> quarte_bi = Arrays.asList(-3, 3);
  public static final List<Integer> quinte_dn = Arrays.asList(-4);
  public static final List<Integer> quinte_up = Arrays.asList(4);
  public static final List<Integer> quinte_bi = Arrays.asList(-4, 4);
  public static final List<List<Integer>> default_list = new ArrayList<>() {
    {
      add(empty);
      add(unison);
      add(sekunde_dn);
      add(sekunde_up);
      add(sekunde_bi);
      add(terz_dn);
      add(terz_up);
      add(terz_bi);
      add(quarte_dn);
      add(quarte_up);
      add(quarte_bi);
      add(quinte_dn);
      add(quinte_up);
      add(quinte_bi);
    }
  };
  // ---
  private List<Integer> deltaIvory = empty;
  private List<Integer> deltaTicks = empty;
  public List<Bridges> myBridgesList = new LinkedList<>();
  // ticks -> (ivory -> voice)
  final SortedMap<ScoreEntry, Integer> ivoryMap = new TreeMap<>();
  final BivariateMap<Integer, Integer, Integer> bivariateMap = new BivariateMap<>(null);
  final List<NavigableMap<Integer, Note>> absolute = new ArrayList<>();

  public void setDeltaIvoryList(List<Integer> myList) {
    deltaIvory = myList;
  }

  public List<Integer> getDeltaIvoryList() {
    return deltaIvory;
  }

  // ---
  public void setDeltaTicksList(List<Integer> myList) {
    deltaTicks = myList;
  }

  public void update(Score myScore) {
    // --- build lookup table
    ivoryMap.clear();
    bivariateMap.clear();
    absolute.clear();
    {
      for (Voice myVoice : myScore.voices) {
        int voice = absolute.size();
        NavigableMap<Integer, Note> myNavigableMap = myVoice.getNoteMapAbsolute();
        for (Entry<Integer, Note> myEntry : myNavigableMap.entrySet()) {
          final int ticks = myEntry.getKey();
          final int ivory = myEntry.getValue().getTone().ivory().ivory();
          ivoryMap.put(new ScoreEntry(ticks, voice), ivory);
          if (!bivariateMap.containsKey(ticks, ivory))
            bivariateMap.put(ticks, ivory, voice);
        }
        absolute.add(myNavigableMap);
      }
    }
    // ---
    all(); // design is temporary
  }

  List<Bridges> all() {
    myBridgesList.clear();
    int type = 0;
    for (final int delta_ticks : deltaTicks) {
      for (final int delta_ivory : deltaIvory)
        myBridgesList.add(getBridges(type, delta_ticks, delta_ivory));
      ++type;
    }
    return myBridgesList;
  }

  Bridges getBridges(final int type, final int delta_ticks, final int delta_ivory) {
    Bridges myBridges = new Bridges(type, delta_ticks, delta_ivory);
    Set<ScoreEntry> myBlock = new HashSet<>();
    for (Entry<ScoreEntry, Integer> myEntry : ivoryMap.entrySet()) {
      int ticks = myEntry.getKey().ticks();
      int voice = myEntry.getKey().voice();
      int ivory = myEntry.getValue();
      if (myBlock.add(new ScoreEntry(ticks, ivory)))
        if (bivariateMap.containsKey(ticks + delta_ticks, ivory + delta_ivory)) { // detected onset of mono progression
          Bridge myBridge = new Bridge(ticks, voice, ivory);
          myBridges.put(ticks, myBridge);
          while (bivariateMap.containsKey(ticks + delta_ticks, ivory + delta_ivory)) {
            ticks += delta_ticks;
            ivory += delta_ivory;
            // ---
            myBridge.list.add(bivariateMap.get(ticks, ivory)); // voiceOf
            myBlock.add(new ScoreEntry(ticks, ivory));
            // System.out.println(myBlock);
          }
          myBridge.consolidatesAt(ticks);
          if (myBridge.inSingleVoice()) {
            int size = absolute.get(voice).subMap(myEntry.getKey().ticks(), ticks + 1).size();
            // System.out.println(size + " " + myBridge.myList.size());
            myBridge.isTrivial = size == myBridge.list.size();
            if (size < myBridge.list.size())
              throw new RuntimeException("cannot be!");
          }
        }
    }
    return myBridges;
  }
}
