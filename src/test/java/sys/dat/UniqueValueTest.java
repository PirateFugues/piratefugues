// code by jph
package sys.dat;

import junit.framework.TestCase;

public class UniqueValueTest extends TestCase {
  public void testSimple() throws Exception {
    UniqueValue<Integer> uniqueValue = new UniqueValue<>();
    uniqueValue.set(3);
    uniqueValue.set(3);
    uniqueValue.set(3);
    try {
      uniqueValue.set(5);
      fail();
    } catch (Exception exception) {
      // ---
    }
  }
}
