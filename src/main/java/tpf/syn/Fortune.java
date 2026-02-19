// code by jph
package tpf.syn;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;

public class Fortune {
  final KeySignature keySignature;
  final List<Set<Integer>> list;
  final Contrapunct template;
  final Collection<Contrapunct> vector;
  private Stack<Integer> stack = new Stack<>();

  public Fortune(KeySignature keySignature, List<Set<Integer>> list, Contrapunct template, Collection<Contrapunct> collection) {
    this.keySignature = keySignature;
    this.list = list;
    this.template = template;
    this.vector = collection;
    outerProduct(0);
  }

  private void outerProduct(int index) {
    if (index < list.size()) {
      for (Integer myInteger : list.get(index)) {
        stack.push(myInteger);
        outerProduct(index + 1);
        stack.pop();
      }
    } else {
      Contrapunct contrapunct = template.createCopy();
      int count = 0;
      for (Integer myInteger : stack) {
        if (myInteger == null) // holding note
          contrapunct.list.get(count).last().setTicks(contrapunct.list.get(count).last().ticks() + 1);
        else
          contrapunct.list.get(count).list.add(new Note(keySignature.dodecatonicScale().getTone(myInteger), 1));
        ++count;
      }
      vector.add(contrapunct);
    }
  }
}
