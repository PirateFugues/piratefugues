// code by jph
package tpf.syn.ten;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import ch.alpine.sonata.AlgebraicTick;
import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.ChordTranslator;
import ch.alpine.sonata.tri.IntrinsicFormat;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import tpf.dat.cad.CadenceStatic;

public class TensionRegion {
  final Score myScore;
  final int beg;
  final int end;
  final AlgebraicTick alg_beg;
  final AlgebraicTick alg_end;
  final TriadFormat triadFormat;
  /** ticks -> {V, I, SD6, ... } in SheafFormat = permitted
   * ticks -> {i} when i is specified in score.chord
   * () -> all chords are permitted
   * ticks -> {} */
  // TODO TPF ticks : so far we permit any!!! this has to be wrong
  Map<Integer, Set<String>> superset = new HashMap<>();

  /** @param score
   * @param beg
   * @param end exclusive
   * @param myBoolean determines if musthave (true), or covering (false) */
  public TensionRegion(Score score, int beg, int end, boolean myBoolean) {
    this.myScore = score;
    this.beg = beg;
    this.end = end;
    alg_beg = new AlgebraicTick(beg, score.division);
    alg_end = new AlgebraicTick(end, score.division);
    triadFormat = TensionScore.from(score); // I, V, ... depending on keySign and keyMode
    // ---
    ScoreJoint scoreJoint = ScoreJoint1.create(score.voices); // not too elegant
    scoreJoint.navigableMap.put(-1, Joint.empty());
    for (int ticks = beg; ticks < end; ++ticks) {
      Entry<Integer, Joint> entry = scoreJoint.navigableMap.lowerEntry(ticks + 1);
      // collect pitches
      Set<Natur> set = entry.getValue().pitchPostUnsorted().map(Natur::fromPitch).collect(Collectors.toSet());
      if (!set.isEmpty()) {
        Set<String> collection = new HashSet<>();
        // (TODO TPF this should use SM.getTheory?)
        for (Chord chord : myBoolean ? Theory.uniform.getMusthave(set) : Theory.uniform.getCovering(set))
          collection.add(triadFormat.format(chord.triad()));
        superset.put(ticks, collection);
      }
    }
    {
      // demand user specified chords
      ChordTranslator chordTranslator = new ChordTranslator(IntrinsicFormat.ABSOLUTE, triadFormat);
      for (Entry<Integer, Triad> entry : score.triad.subMap(beg, end).entrySet())
        superset.put(entry.getKey(), Collections.singleton(chordTranslator.translate(entry.getValue().toString())));
    }
  }

  public void getResults(TensionBundle tensionBundle, TensionReceiver tensionReceiver) {
    if (superset.isEmpty()) // search is not meaningful, since inSuperset() always returns true
      return;
    // long myLong = System.nanoTime();
    Set<Integer> set = myScore.triad.subMap(beg, end).keySet(); // The set's iterator returns the keys in ascending order.
    // if no chords are specified by user, either one of the candidates can be the anchor
    for (int ticks : set.isEmpty() ? superset.keySet() : Collections.singleton(set.iterator().next())) {
      AlgebraicTick alg_cue = new AlgebraicTick(ticks, myScore.division);
      // System.out.println((0 <= alg_cue.compareTo(alg_beg)) + " " + (0 <= alg_end.compareTo(alg_cue)));
      tensionBundle.getWith(myScore.keyMode()).forEach(myTensionScore -> {
        /** try all possible chords */
        for (String string : superset.get(ticks)) {
          /** all matches in tensionScore */
          for (TensionBridge tensionBridge : myTensionScore.getSolutions(alg_beg, alg_cue, alg_end, string, myScore.division)) {
            boolean myBoolean = true;
            /** confirm permitted coverage */
            for (Entry<Integer, String> entry : tensionBridge.map.entrySet())
              myBoolean &= inSuperset(entry.getKey(), entry.getValue());
            /** confirm required coverage */
            myBoolean &= tensionBridge.map.keySet().containsAll(set);
            if (myBoolean)
              tensionReceiver.found(myTensionScore, tensionBridge);
          }
        }
      });
    }
    // myLong = System.nanoTime() - myLong;
    // myLong /= 1e6;
    // System.out.println("tension " + myLong + " ms");
  }

  public TensionInlay getInlay(TensionBundle tensionBundle) {
    Map<Triad, Integer> total = CadenceStatic.getDatabase().of(myScore.keyMode()).myTotal(); // reference
    ChordTranslator chordReverse = new ChordTranslator(triadFormat, IntrinsicFormat.ABSOLUTE);
    TensionInlay tensionInlay = new TensionInlay(myScore, beg, end);
    TensionReceiver tensionReceiver = new TensionReceiver() {
      @Override
      public void found(TensionScore tensionScore, TensionBridge tensionBridge) {
        // TODO TPF not a really good criteria
        int compare = tensionBridge.map.values().stream() //
            .mapToInt(total::get) //
            .min().orElse(0);
        tensionInlay.add(TensionMap.from(tensionBridge.map, chordReverse, tensionScore.getTitle(), compare));
      }
    };
    getResults(tensionBundle, tensionReceiver);
    return tensionInlay.compile();
  }

  void printSuperset() {
    superset.entrySet().forEach(System.out::println);
  }

  private boolean inSuperset(int ticks, String myString) {
    // if (!superset.containsKey(ticks)) {
    // printSuperset();
    // throw new RuntimeException("map " + superset.keySet() + " not prepared for ticks " + ticks);
    // }
    return !superset.containsKey(ticks) || superset.get(ticks).contains(myString);
  }
}
