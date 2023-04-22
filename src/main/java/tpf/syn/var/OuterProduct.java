// code by jph
package tpf.syn.var;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** iterator over list of items (by reference, i.e. items are not cloned) */
class OuterProduct<Type> implements Iterator<List<Type>>, Iterable<List<Type>> {
  final List<List<Type>> list;
  final OuterProductInteger outerProductInteger;

  public OuterProduct(List<List<Type>> list) {
    this.list = list;
    int[] myInt = new int[list.size()];
    int count = 0;
    for (List<Type> bucket : list) {
      myInt[count] = bucket.size();
      ++count;
    }
    outerProductInteger = new OuterProductInteger(myInt, true);
  }

  @Override
  public boolean hasNext() {
    return outerProductInteger.hasNext();
  }

  @Override
  public List<Type> next() {
    outerProductInteger.next(); // first evil
    List<Type> myList = new ArrayList<>();
    int count = 0;
    for (List<Type> myBucket : this.list) {
      myList.add(myBucket.get(outerProductInteger.myInteger[count])); // second evil
      ++count;
    }
    return myList;
  }

  @Override
  public void remove() {
    // n.a.
  }

  @Override
  public Iterator<List<Type>> iterator() {
    return this;
  }
}
