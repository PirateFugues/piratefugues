// code by jph
package tpf.syn.ten;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import ch.alpine.sonata.AlgebraicTick;
import ch.alpine.sonata.Division;
import ch.alpine.sonata.enc.utl.ChordCoverage;
import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.enc.utl.ScoreChords;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.SheafFormat;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.chq.IntegerQ;
import tpf.eng.mod.ScoreChordsExt;

public class TensionScore {
  final Score myScore;
  NavigableMap<AlgebraicTick, String> navigableMap = new TreeMap<>();
  /** contains all labels from SheafFormat of score */
  Map<String, NavigableSet<AlgebraicTick>> map = new HashMap<>();

  public TensionScore(Score score) {
    this.myScore = score;
    TriadFormat triadFormat = TensionScore.from(score); // I, IV, V, ...
    triadFormat.labels().forEach(myString -> map.put(myString, new TreeSet<>()));
    // ---
    // instance is strict: demands all musthave and tolerates any covering
    // that way for now, we don't get bullshit results
    // TODO TPF (this is not enough, since onset is typically before??!)
    ScoreChords in = ScoreChords.instance(Theory.uniform);
    ScoreChords scoreChords = ScoreChordsExt.updateCoverage(in, score);
    CoverageBundle coverageBundle = new CoverageBundle(scoreChords);
    // BEGIN: algorithm that projects _onsets_ of _winning_ chords
    for (Entry<Integer, NavigableMap<Integer, List<ChordCoverage>>> entry : coverageBundle.navigableMap.entrySet()) {
      Entry<Integer, List<ChordCoverage>> last = entry.getValue().lastEntry(); // chord that sustains longest
      List<ChordCoverage> list = last.getValue();
      if (list.size() == 1) { // chord is unique
        ChordCoverage chordCoverage = list.get(0);
        int ticks = entry.getKey();
        put(ticks, triadFormat.format(chordCoverage.getChord().triad()));
      }
    }
    // END: algorithm that extracts winning chords
  }

  /** helps to build consistent data structure,
   * only called from constructor
   * 
   * @param ticks
   * @param string */
  private void put(int ticks, String string) {
    AlgebraicTick algebraicTick = new AlgebraicTick(ticks, myScore.division);
    navigableMap.put(algebraicTick, string);
    map.get(string).add(algebraicTick);
  }

  /** @param string
   * @param cue
   * @return AlgebraicTick in this TensionScore with myString as chord */
  private Stream<AlgebraicTick> getWith(String string, AlgebraicTick cue) {
    return map.get(string).stream().filter(match -> match.equalsModMeasure(cue));
  }

  /** @param beg
   * @param cue
   * @param end
   * @param string in sheafFormat
   * @param division
   * @return */
  Collection<TensionBridge> getSolutions(AlgebraicTick beg, AlgebraicTick cue, AlgebraicTick end, String string, Division division) {
    Collection<TensionBridge> collection = new LinkedList<>();
    getWith(string, cue).forEach(match -> {
      Scalar _beg = match.fraction.add(beg.fraction.subtract(cue.fraction));
      Scalar _end = match.fraction.add(end.fraction.subtract(cue.fraction));
      boolean myBoolean = true;
      // Map<Integer, String> myTensionMap = new HashMap<>();
      // requirement: all entries have equivalent AlgebraicTick in myDivision
      // then add string at absolute position
      TensionBridge tensionBridge = new TensionBridge(_beg.multiply(RealScalar.of(myScore.measure())), _end.multiply(RealScalar.of(myScore.measure())));
      for (Entry<AlgebraicTick, String> entry : navigableMap.subMap(AlgebraicTick.mark(_beg), AlgebraicTick.mark(_end)).entrySet()) {
        AlgebraicTick algebraicTick = entry.getKey();
        Scalar pos = algebraicTick.fraction.add(cue.fraction.subtract(match.fraction));
        Scalar fraction = pos.multiply(RealScalar.of(division.measure));
        myBoolean &= IntegerQ.of(fraction);
        if (myBoolean) {
          int ticks = Scalars.intValueExact(fraction);
          myBoolean &= division.depthAt(ticks) == algebraicTick.depth;
          tensionBridge.map.put(ticks, entry.getValue());
        } else
          break;
      }
      if (myBoolean)
        collection.add(tensionBridge);
    });
    return collection;
  }

  public String getTitle() {
    return myScore.title + ", " + myScore.comment;
  }

  public static SheafFormat from(Score score) {
    return new SheafFormat(score.keySignature, score.keyMode());
  }
}
