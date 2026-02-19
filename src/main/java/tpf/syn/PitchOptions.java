// code by jph
package tpf.syn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import sys.mat.IntRange;

public class PitchOptions {
  public final int total_ticks;
  /** useful for browsing and display. the format is (voices, ticks, Set<Relation>) */
  private final List<List<NavigableSet<Relation>>> variations = new ArrayList<>(); // scoreEntry map does not help here

  public PitchOptions(ScoreArray scoreArrayCopy, Collection<ScoreArray> filter, int total_ticks) {
    this.total_ticks = total_ticks;
    final int voices = scoreArrayCopy.voices();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(voices)) {
      List<NavigableSet<Relation>> list = new ArrayList<>();
      variations.add(list);
      for (@SuppressWarnings("unused")
      int count : IntRange.positive(total_ticks))
        list.add(new TreeSet<>());
    }
    // ---
    for (ScoreArray scoreArray : filter)
      for (int voice : IntRange.positive(voices))
        for (int count : IntRange.positive(total_ticks)) {
          // myFilter.stream().map(sa -> sa.getRelation0(voice, count)).collect(Collectors.toSet());
          variations.get(voice).get(count).add(scoreArray.getRelation0(voice, count));
        }
    for (int voice : IntRange.positive(voices))
      for (int count : IntRange.positive(total_ticks))
        if (variations.get(voice).get(count).size() == 1) {
          Relation myRelation = scoreArrayCopy.getRelation0(voice, count);
          if (variations.get(voice).get(count).iterator().next().equals(myRelation))
            variations.get(voice).get(count).clear();
        }
  }

  public NavigableSet<Relation> getVariations(int voice, int count) {
    List<NavigableSet<Relation>> list = variations.get(voice);
    return count < list.size() ? variations.get(voice).get(count) : Collections.emptyNavigableSet();
  }

  public int getVariationsSize(int voice, int count) {
    return getVariations(voice, count).size();
  }
}
