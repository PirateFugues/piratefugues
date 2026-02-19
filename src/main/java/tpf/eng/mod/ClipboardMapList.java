// code by jph
package tpf.eng.mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ch.alpine.sonata.ClipboardMap;

public class ClipboardMapList<Type> {
  private final List<ClipboardMap<Type>> list = new ArrayList<>();

  public void setContent(int beg, Stream<Map<Integer, Type>> myStream) {
    list.clear();
    myStream.forEach(myMap -> {
      ClipboardMap<Type> myClipboardMap = new ClipboardMap<>();
      myClipboardMap.setContent(beg, myMap);
      list.add(myClipboardMap);
    });
  }

  public void getContent(int beg, Stream<Map<Integer, Type>> myStream) {
    Iterator<ClipboardMap<Type>> myIterator = list.iterator();
    myStream.limit(list.size()).forEach(myMap -> myIterator.next().getContent(beg, myMap));
  }
}
