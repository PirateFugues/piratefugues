// code by jph
package sys.mat;

import java.util.Arrays;

import junit.framework.TestCase;

public class PermutationsTest extends TestCase {
  public void testSimple() {
    assertEquals(Permutations.get(0), Arrays.asList(Arrays.asList()));
    assertEquals(Permutations.get(1), Arrays.asList(Arrays.asList(0)));
    assertEquals(Permutations.get(2).size(), 2);
    assertEquals(Permutations.get(3).size(), 6);
    assertEquals(Permutations.get(4).size(), 24);
    assertEquals(Permutations.get(5).size(), 120);
  }
}
