// code by jph
package tpf.eng;

import junit.framework.TestCase;

public class DiatoneTest extends TestCase {
  public void testSimple() {
    assertEquals(Diatone.b, Diatones.fromWhite(11 + 12));
    assertEquals(Diatone.b, Diatones.fromIvory(-1));
  }
}
