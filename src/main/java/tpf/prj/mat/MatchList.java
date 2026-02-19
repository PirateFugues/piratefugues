// code by jph
package tpf.prj.mat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class MatchList {
  public String title = "untitled";
  public final Collection<MatchItem> collection;

  public MatchList() {
    this(new ArrayList<>());
  }

  public MatchList(Collection<MatchItem> collection) {
    this.collection = collection;
  }

  public String getTitle() {
    return title;
  }

  public boolean isEmpty() {
    return collection.isEmpty();
  }

  // ---
  public static MatchList fromTagPredicate(Predicate<Tag> predicate) {
    return new MatchList( //
        Musedata.toTagStream(Musedatas.allValues()) //
            .filter(predicate) //
            .map(tag -> {
              Score score = TagIO.read(tag);
              IntRange ticksRange = score.getAudibleRange();
              return new MatchItem(tag, ScoreEntry.ticksMark(ticksRange.min()), ticksRange, "");
            }).collect(Collectors.toList()));
  }
}
