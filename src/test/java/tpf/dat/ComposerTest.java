// code by jph
package tpf.dat;

import junit.framework.TestCase;

public class ComposerTest extends TestCase {
  public void testSimple() {
    for (Composer composer : Composer.values()) {
      System.out.println(composer);
    }
  }
}
