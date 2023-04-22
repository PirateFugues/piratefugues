package tpf.syn.var;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import junit.framework.TestCase;

public class OuterProductTest extends TestCase {
  public void testSimple() {
    List<List<String>> myList = new ArrayList<>();
    myList.add(Arrays.asList(new String[] { "c0 4", "d0 1" }));
    myList.add(Arrays.asList(new String[] { "a0 2", "b0 2", "f0 2" }));
    for (List<String> myL : new OuterProduct<>(myList))
      System.out.println(myL);
  }
}
