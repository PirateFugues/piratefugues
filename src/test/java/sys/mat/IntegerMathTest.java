// code by jph
package sys.mat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IntegerMathTest {
  /** integer division with intuitive handling of negative numbers
   * 
   * for instance:
   * -5/ 7 == 0, but
   * floorDiv(-5, 7) == -1
   * 
   * @param a
   * @param b is positive
   * @return */
  private static int floorDiv(int a, int b) {
    assert 0 < b;
    return 0 <= a ? a / b : (a - b + 1) / b;
  }

  /** mod that behaves like in Matlab. for instance mod(-10, 3) == 2
   * 
   * @param index
   * @param size
   * @return matlab.mod(index, size) */
  private static int floorMod(int index, int size) {
    int value = index % size;
    // if value is below 0, then -size < value && value < 0.
    // For instance: -3%3==0, and -2%3==-2.
    return value < 0 ? size + value : value;
  }

  @Test
  void testFloorDiv() {
    for (int count = -40; count < 40; ++count)
      assertEquals(Math.floorDiv(count, 7), floorDiv(count, 7));
  }

  @Test
  void testFloorMod() {
    for (int count = -40; count < 40; ++count)
      assertEquals(Math.floorMod(count, 7), floorMod(count, 7));
  }

  @Test
  void testPowerOf2() {
    assertTrue(IntegerMath.isPowerOf2(1));
    assertTrue(IntegerMath.isPowerOf2(2));
    assertTrue(IntegerMath.isPowerOf2(4));
    assertTrue(IntegerMath.isPowerOf2(8));
    assertFalse(IntegerMath.isPowerOf2(0));
    assertFalse(IntegerMath.isPowerOf2(3));
    assertFalse(IntegerMath.isPowerOf2(5));
    assertFalse(IntegerMath.isPowerOf2(7));
  }
}
