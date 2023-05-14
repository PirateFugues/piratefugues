// code by jph
package sys.dat;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

class UniqueValueTest  {
  @Test

  void testSimple() throws Exception {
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
