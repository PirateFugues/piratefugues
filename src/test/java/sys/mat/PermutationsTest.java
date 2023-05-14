// code by jph
package sys.mat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class PermutationsTest {
  @Test
  void testSimple() {
    assertEquals(Permutations.get(0), Arrays.asList(Arrays.asList()));
    assertEquals(Permutations.get(1), Arrays.asList(Arrays.asList(0)));
    assertEquals(Permutations.get(2).size(), 2);
    assertEquals(Permutations.get(3).size(), 6);
    assertEquals(Permutations.get(4).size(), 24);
    assertEquals(Permutations.get(5).size(), 120);
  }
}
