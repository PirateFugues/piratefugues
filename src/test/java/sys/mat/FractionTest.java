// code by jph
package sys.mat;

import junit.framework.TestCase;

public class FractionTest extends TestCase {
  public void testSimple() {
    Fraction fraction1 = Fraction.parseFraction(" 3   /   71  ");
    Fraction fraction2 = Fraction.parseFraction(" 6   /   142  ");
    assertEquals(fraction1, fraction2);
  }
}
