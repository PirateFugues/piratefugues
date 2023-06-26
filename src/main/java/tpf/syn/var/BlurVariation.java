//// code by jph
//package tpf.syn.var;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collection;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Stream;
//
//import eng.Note;
//import eng.Scale;
//import eng.Torrent;
//import tmp.OuterProduct;
//
//abstract class BlurVariation extends ScalarVariation {
//  BlurVariation(Scale scale) {
//    super(scale);
//  }
//
//  abstract Map<Integer, List<Integer>> getBlurMap();
//
//  private final List<Integer> getBlur(int delta) {
//    Map<Integer, List<Integer>> map = getBlurMap();
//    if (map.containsKey(delta))
//      return map.get(delta);
//    return Arrays.asList(delta);
//  }
//
//  @Override
//  public final Stream<Torrent> vary(Torrent torrent) {
//    Collection<Torrent> collection = new LinkedList<>();
//    List<List<Integer>> list = new ArrayList<>();
//    int prev_index = 0;
//    int first = 0;
//    boolean myBoolean = true;
//    int count = 0;
//    int[] ticks = new int[torrent.list.size()];
//    for (Note myNote : torrent) {
//      int index = scale.indexOf(myNote.tone().pitch());
//      if (myBoolean)
//        first = index;
//      else
//        list.add(getBlur(index - prev_index));
//      ticks[count] = myNote.getTicks();
//      ++count;
//      myBoolean = false;
//      prev_index = index;
//    }
//    for (List<Integer> delta : new OuterProduct<>(list)) {
//      Torrent clone = new Torrent(torrent.attributes);
//      clone.list.add(torrent.list.get(0).clone()); // wtf
//      prev_index = first;
//      count = 1;
//      for (int myInt : delta) {
//        prev_index += myInt;
//        clone.list.add(new Note(scale.getToneFromIndex(prev_index), ticks[count]));
//        ++count;
//      }
//      collection.add(clone);
//    }
//    return collection.stream();
//  }
//}
