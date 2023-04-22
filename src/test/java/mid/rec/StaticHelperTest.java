// code by jph
package mid.rec;

import junit.framework.TestCase;

public class StaticHelperTest extends TestCase {
  public void testSimple() {
    String string = StaticHelper.format(new byte[] { 0, 3, 0xa, (byte) 0xff });
    assertEquals(string, "00 03 0a ff");
  }
}
