// code by jph
package mid.rec;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StaticHelperTest {
  @Test
  void testSimple() {
    String string = StaticHelper.format(new byte[] { 0, 3, 0xa, (byte) 0xff });
    assertEquals(string, "00 03 0a ff");
  }
}
