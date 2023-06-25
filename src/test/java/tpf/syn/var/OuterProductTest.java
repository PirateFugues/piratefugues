package tpf.syn.var;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import tmp.OuterProduct;

class OuterProductTest {
  @Test
  void testSimple() {
    List<List<String>> list = new ArrayList<>();
    list.add(Arrays.asList(new String[] { "c0 4", "d0 1" }));
    list.add(Arrays.asList(new String[] { "a0 2", "b0 2", "f0 2" }));
    for (List<String> myL : new OuterProduct<>(list))
      System.out.println(myL);
  }
}
