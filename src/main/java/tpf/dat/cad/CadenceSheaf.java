// code by jph
package tpf.dat.cad;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.enc.utl.ScoreChords;
import ch.alpine.sonata.hrm.HarmonicSequence;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.SheafFormat;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadTransition;
import ch.alpine.tensor.ext.Lists;
import sys.dat.BivariateMap;
import sys.dat.MapComparator;
import tpf.eng.mod.HarmonicProjection;
import tpf.eng.mod.ScoreChordsExt;

/** class stores sequences of chords and statistics about the collection */
public class CadenceSheaf implements Serializable {
  public static final int maxlength = 20; // TODO TPF this is trouble
  // ---
  private final Collection<HarmonicSequence> collection = new LinkedList<>();
  private final BivariateMap<Triad, Triad, Integer> bivariateMap = new BivariateMap<>(0);
  private final Map<TriadTransition, Integer> transitionMap = new HashMap<>();
  private final Map<Triad, Integer> myTotal = new HashMap<>();
  private final SheafFormat sheafFormat; // accounts for KeyMode

  public Map<TriadTransition, Integer> transitionMap() {
    return transitionMap;
  }

  public SheafFormat sheafFormat() {
    return sheafFormat;
  }

  public Map<Triad, Integer> myTotal() {
    return myTotal;
  }

  public BivariateMap<Triad, Triad, Integer> bivariateMap() {
    return bivariateMap;
  }

  CadenceSheaf(KeyMode myKeyMode) {
    for (Triad triad : Triad.values())
      myTotal.put(triad, 0);
    sheafFormat = new SheafFormat(KeySignature.C, myKeyMode);
  }

  void feed(Score score) {
    if (score.keySignature.tonic() != 0)
      throw new RuntimeException(score.keySignature.toString()); // assert that score is normalized
    // ---
    Theory myTheory = Theory.uniform;
    ScoreChords scoreChords = ScoreChords.ambience(myTheory);
    CoverageBundle myCoverageBundle = new CoverageBundle(ScoreChordsExt.updateCoverage(scoreChords, score));
    // TODO TPF once position in incorp. AdjacencyProjection can be replaced by other method
    HarmonicProjection harmonicProjection = new HarmonicProjection(myCoverageBundle);
    collection.addAll(harmonicProjection.list);
    // ---
    for (HarmonicSequence myHarmonicSequence : harmonicProjection.list)
      for (Triad myEntry : myHarmonicSequence.list)
        myTotal.put(myEntry, myTotal.get(myEntry) + 1);
    // ---
    for (HarmonicSequence harmonicSequence : harmonicProjection.list)
      CadenceSheaf.fold(this::feedPair, harmonicSequence.list);
  }

  private void feedPair(Triad myPrev, Triad myNext) {
    bivariateMap.put(myPrev, myNext, bivariateMap.get(myPrev, myNext) + 1);
    {
      TriadTransition myTriadTransition = TriadTransition.getRepresentative(new TriadTransition(myPrev, myNext));
      transitionMap.put(myTriadTransition, transitionMap.containsKey(myTriadTransition) ? transitionMap.get(myTriadTransition) + 1 : 1);
    }
  }

  public List<Triad> labelList() {
    List<Triad> list = Triad.all();
    Collections.sort(list, MapComparator.integerReverse(myTotal));
    return list;
  }

  public CadenceResultSet stepFrom(Triad myBeg) {
    CadenceResultSet cadenceResultSet = new CadenceResultSet();
    for (Entry<Triad, Integer> entry : bivariateMap.getRowMap(myBeg).entrySet())
      cadenceResultSet.put(List.of(myBeg, entry.getKey()), entry.getValue());
    return cadenceResultSet;
  }

  public CadenceResultSet stepTo(Triad myEnd) {
    CadenceResultSet cadenceResultSet = new CadenceResultSet();
    for (Entry<Triad, Integer> myEntry : bivariateMap.getColumnMap(myEnd).entrySet())
      cadenceResultSet.put(List.of(myEntry.getKey(), myEnd), myEntry.getValue());
    return cadenceResultSet;
  }

  public CadenceResultSet fromTo(Triad myBeg, Triad myEnd, int maxLength) {
    CadenceResultSet cadenceResultSet = new CadenceResultSet();
    for (HarmonicSequence myHarmonicSequence : collection)
      cadenceResultSet.addAll(myHarmonicSequence.fromTo(myBeg, myEnd, maxLength));
    return cadenceResultSet;
  }

  /** @param biConsumer is invoked on all consecutive pairs
   * @param list */
  public static <T> void fold(BiConsumer<T, T> biConsumer, List<T> list) {
    if (!list.isEmpty()) {
      T prev = list.get(0);
      for (T next : Lists.rest(list))
        biConsumer.accept(prev, prev = next); // bad style
    }
  }
}
