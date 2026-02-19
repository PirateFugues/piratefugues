// code by jph
package tpf.syn.var;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import sys.dat.OuterProduct;

class OuterProductTest {
  @Test
  void testSimple() {
    List<List<String>> list = new ArrayList<>();
    list.add(List.of("c0 4", "d0 1"));
    list.add(List.of("a0 2", "b0 2", "f0 2"));
    for (List<String> myL : new OuterProduct<>(list))
      System.out.println(myL);
  }
}
