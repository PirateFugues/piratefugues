// code by jph
package tpf.prj.mat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import eng.ScoreEntry;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;

public class MatchList {
  public String title = "untitled";
  public final Collection<MatchItem> myVector;

  public MatchList() {
    this(new ArrayList<>());
  }

  public MatchList(Collection<MatchItem> myCollection) {
    myVector = myCollection;
  }

  public String getTitle() {
    return title;
  }

  public boolean isEmpty() {
    return myVector.isEmpty();
  }

  // ---
  public static MatchList fromTagPredicate(Predicate<Tag> myPredicate) {
    return new MatchList( //
        Musedata.toTagStream(Musedatas.allValues()) //
            .filter(myPredicate) //
            .map(myTag -> {
              Score myScore = ScoreIO.read(myTag);
              IntRange myTicksRange = myScore.getAudibleRange();
              return new MatchItem(myTag, ScoreEntry.ticksMark(myTicksRange.min()), myTicksRange, "");
            }).collect(Collectors.toList()));
  }
}
