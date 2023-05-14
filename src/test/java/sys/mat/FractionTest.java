// code by jph
package sys.mat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FractionTest {
  @Test
  void testSimple() {
    Fraction fraction1 = Fraction.parseFraction(" 3   /   71  ");
    Fraction fraction2 = Fraction.parseFraction(" 6   /   142  ");
    assertEquals(fraction1, fraction2);
  }
}
