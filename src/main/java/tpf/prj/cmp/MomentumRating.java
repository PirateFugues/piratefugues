// code by jph
package tpf.prj.cmp;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.hrm.ChordLookup;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.tri.Triad;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.MomentumBase;
import tpf.syn.Tower;

public class MomentumRating extends SimpleArrayRating {
  final MomentumBase momentumBase;
  final ChordLookup chordLookup = new ChordLookup(Theory.uniform);
  final List<Triad> myPre;

  public MomentumRating(Tower tower) {
    super(tower);
    momentumBase = Conditioner.getInstance().getMomentumBase();
    int ticks_start = Math.max(0, tower.ticks_offset - 2 * myScore.measure());
    ScoreArray myPrelude = tower.stackBuilder.scoreModel.snapshot.scoreArray.extract(ticks_start, tower.ticks_offset);
    myPre = chordLookup.getTriadMap(myPrelude, false).values().stream().collect(Collectors.toList());
    // System.out.println(myPre);
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    NavigableMap<Integer, Triad> navigableMap = chordLookup.getTriadMap(scoreArray, false);
    List<Triad> list = new ArrayList<>(myPre);
    for (Triad triad : navigableMap.values())
      if (list.isEmpty() || !list.get(list.size() - 1).equals(triad))
        list.add(triad);
    return momentumBase.evaluate(list);
  }
}
