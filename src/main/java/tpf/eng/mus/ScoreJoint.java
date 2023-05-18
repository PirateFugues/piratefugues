// code by jph
package tpf.eng.mus;

import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import eng.Joint;
import eng.Note;
import eng.Relation;
import tpf.syn.Torrent;

public abstract class ScoreJoint {
  public final NavigableMap<Integer, Joint> navigableMap = new TreeMap<>();

  public final void apply(Function<Stream<Relation>, Joint> function) {
    for (Entry<Integer, Joint> entry : navigableMap.entrySet())
      navigableMap.put(entry.getKey(), //
          function.apply(entry.getValue().stream()));
  }

  /** removes Relation.nada in all Joints */
  public final void reduce() {
    apply(stream -> new Joint(stream.filter(Relation::nonNada)));
  }

  public final void removeEmpty() {
    Set<Integer> set = navigableMap.entrySet().stream() //
        .filter(entry -> entry.getValue().isEmpty()) //
        .map(entry -> entry.getKey()) //
        .collect(Collectors.toSet()); //
    set.stream().forEach(navigableMap::remove);
  }

  // ---
  public static NavigableSet<Integer> getAlts(List<Voice> voices) {
    NavigableSet<Integer> navigableSet = new TreeSet<>();
    for (Voice voice : voices)
      for (Entry<Integer, Torrent> entry : voice) {
        int ticks = entry.getKey();
        for (Note note : entry.getValue().list) {
          navigableSet.add(ticks);
          ticks += note.getTicks();
        }
        navigableSet.add(ticks);
      }
    return navigableSet;
  }
}
